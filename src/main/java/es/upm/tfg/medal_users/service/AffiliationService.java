package es.upm.tfg.medal_users.service;

import es.upm.tfg.medal_users.model.Affiliation;
import es.upm.tfg.medal_users.repo.AffiliationRepo;
import es.upm.tfg.medal_users.repo.ServiceAssignmentRepo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class AffiliationService {

    private final AffiliationRepo affiliationRepo;
    private final ProvisioningService provisioningService;
    private final ServiceAssignmentRepo assignmentRepo;

    public AffiliationService(AffiliationRepo affiliationRepo,
                              ProvisioningService provisioningService,
                              ServiceAssignmentRepo assignmentRepo) {
        this.affiliationRepo = affiliationRepo;
        this.provisioningService = provisioningService;
        this.assignmentRepo = assignmentRepo;
    }

    /**
     * Marca:
     * - endDate == hoy && estado ACTIVA -> PENDIENTE_BAJA y encola REVOKE para servicios asignados.
     * - endDate <  hoy -> CADUCADA y encola REVOKE para servicios asignados (si quedara algo).
     */
    @Transactional
    public Map<String, Integer> processDailyAffiliationStatus(LocalDate today) {
        int pendientes = 0;
        int caducadas = 0;

        // endDate == hoy -> PENDIENTE_BAJA
        List<Affiliation> endingToday = affiliationRepo.findByEndDate(today);
        for (Affiliation a : endingToday) {
            if ("ACTIVA".equalsIgnoreCase(a.getEstado())) {
                a.setEstado("PENDIENTE_BAJA");
                pendientes++;

                Long uid = a.getUser().getId();
                assignmentRepo.findByUserIdAndGrantedTrue(uid).forEach(ass ->
                    provisioningService.enqueueRevoke(uid, ass.getTarget(), null)
                );
            }
        }

        // endDate < hoy -> CADUCADA
        List<Affiliation> past = affiliationRepo.findByEndDateBefore(today);
        for (Affiliation a : past) {
            if (!"CADUCADA".equalsIgnoreCase(a.getEstado())) {
                a.setEstado("CADUCADA");
                caducadas++;

                Long uid = a.getUser().getId();
                assignmentRepo.findByUserIdAndGrantedTrue(uid).forEach(ass ->
                    provisioningService.enqueueRevoke(uid, ass.getTarget(), null)
                );
            }
        }

        affiliationRepo.flush();

        Map<String, Integer> res = new HashMap<>();
        res.put("marcadas_pendiente_baja", pendientes);
        res.put("marcadas_caducada", caducadas);
        return res;
    }
}
