package es.upm.tfg.medal_users.jobs;

import es.upm.tfg.medal_users.repo.AffiliationRepo;
import es.upm.tfg.medal_users.repo.ServiceAssignmentRepo;
import es.upm.tfg.medal_users.repo.UserRepo;
import es.upm.tfg.medal_users.service.ProvisioningService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/**
 * Job que revisa afiliaciones caducadas y encola tareas de REVOKE
 * para todos los servicios activos de esos usuarios.
 *
 * No desactiva directamente nada: solo crea ProvisioningTask.
 * El TaskWorker se encarga luego de procesarlas.
 */
@Component
public class AffiliationExpiryJob {

    private static final Logger log = LoggerFactory.getLogger(AffiliationExpiryJob.class);

    private final UserRepo userRepo;
    private final AffiliationRepo affiliationRepo;
    private final ServiceAssignmentRepo assignmentRepo;
    private final ProvisioningService provisioningService;

    public AffiliationExpiryJob(UserRepo userRepo,
                                AffiliationRepo affiliationRepo,
                                ServiceAssignmentRepo assignmentRepo,
                                ProvisioningService provisioningService) {
        this.userRepo = userRepo;
        this.affiliationRepo = affiliationRepo;
        this.assignmentRepo = assignmentRepo;
        this.provisioningService = provisioningService;
    }

    /**
     * Revisa usuarios cada hora.
     * Puedes ajustar la expresión cron si quieres otra frecuencia.
     *
     * Formato cron Spring: second minute hour day-of-month month day-of-week
     * "0 0 * * * *" = en el minuto 0 de cada hora.
     */
    @Scheduled(cron = "0 0 * * * *")
    public void enqueueRevokesForExpiredAffiliations() {

        LocalDate today = LocalDate.now();
        int usersChecked = 0;
        int revokesEnqueued = 0;

        var users = userRepo.findAll();

        for (var user : users) {
            usersChecked++;

            var affs = affiliationRepo.findByUserId(user.getId());
            if (affs.isEmpty()) {
                continue;
            }

            // Estrategia sencilla: usamos la última afiliación de la lista
            // (si más adelante quieres, se puede ordenar por fecha inicio).
            var lastAff = affs.get(affs.size() - 1);
            var endDate = lastAff.getEndDate();

            if (endDate == null) {
                continue; // afiliación sin fecha fin -> no caduca automáticamente
            }

            if (!endDate.isBefore(today)) {
                continue; // aún no ha caducado
            }

            // Si llegamos aquí: afiliación caducada → revocar servicios activos
            var activeAssignments = assignmentRepo.findByUserIdAndGrantedTrue(user.getId());

            if (activeAssignments.isEmpty()) {
                continue;
            }

            log.info("[ExpiryJob] Usuario {} (id={}) tiene afiliación caducada (fin={}), revocando {} servicios...",
                    user.getNombre(), user.getId(), endDate, activeAssignments.size());

            activeAssignments.forEach(ass -> {
                provisioningService.enqueueRevoke(user.getId(), ass.getTarget(), null);
            });

            revokesEnqueued += activeAssignments.size();
        }

        if (revokesEnqueued > 0) {
            log.info("[ExpiryJob] Revisados {} usuarios, encoladas {} tareas REVOKE por afiliaciones caducadas",
                    usersChecked, revokesEnqueued);
        } else {
            log.debug("[ExpiryJob] Revisados {} usuarios, ninguna afiliación caducada con servicios activos", usersChecked);
        }
    }
}
