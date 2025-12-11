package es.upm.tfg.medal_users.service;

import es.upm.tfg.medal_users.model.ProvisioningTask;
import es.upm.tfg.medal_users.model.ServiceAssignment;
import es.upm.tfg.medal_users.model.ServiceTarget;
import es.upm.tfg.medal_users.model.TaskStatus;
import es.upm.tfg.medal_users.model.TaskType;
import es.upm.tfg.medal_users.repo.ProvisioningTaskRepo;
import es.upm.tfg.medal_users.repo.ServiceAssignmentRepo;
import es.upm.tfg.medal_users.repo.UserRepo;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProvisioningService {

    private static final Logger log = LoggerFactory.getLogger(ProvisioningService.class);

    private final ProvisioningTaskRepo taskRepo;
    private final UserRepo userRepo;
    private final ServiceAssignmentRepo assignmentRepo;

    // Conectores externos
    private final LdapProvisioningService ldapProvisioningService;
    private final GitlabProvisioningService gitlabProvisioningService;
    private final VpnProvisioningService vpnProvisioningService;
    private final TeamsProvisioningService teamsProvisioningService;

    public ProvisioningService(ProvisioningTaskRepo taskRepo,
                               UserRepo userRepo,
                               ServiceAssignmentRepo assignmentRepo,
                               LdapProvisioningService ldapProvisioningService,
                               GitlabProvisioningService gitlabProvisioningService,
                               VpnProvisioningService vpnProvisioningService,
                               TeamsProvisioningService teamsProvisioningService) {
        this.taskRepo = taskRepo;
        this.userRepo = userRepo;
        this.assignmentRepo = assignmentRepo;
        this.ldapProvisioningService = ldapProvisioningService;
        this.gitlabProvisioningService = gitlabProvisioningService;
        this.vpnProvisioningService = vpnProvisioningService;
        this.teamsProvisioningService = teamsProvisioningService;
    }

    public ProvisioningTask enqueueGrant(Long userId, ServiceTarget target, String payload) {
        return enqueue(userId, target, TaskType.GRANT, payload);
    }

    public ProvisioningTask enqueueRevoke(Long userId, ServiceTarget target, String payload) {
        return enqueue(userId, target, TaskType.REVOKE, payload);
    }

    private ProvisioningTask enqueue(Long userId, ServiceTarget target, TaskType op, String payload) {
        ProvisioningTask t = new ProvisioningTask();
        t.setUserId(userId);
        t.setTarget(target);
        t.setOperation(op);
        t.setPayload(payload);
        t.setStatus(TaskStatus.PENDING);
        return taskRepo.save(t);
    }

    /** Procesa hasta 10 tareas PENDING. */
    @Transactional
    public int processPendingBatch() {

        List<ProvisioningTask> pending =
                taskRepo.findTop10ByStatusOrderByCreatedAtAsc(TaskStatus.PENDING);

        int done = 0;

        for (ProvisioningTask t : pending) {
            try {
                t.setStatus(TaskStatus.RUNNING);
                taskRepo.save(t);

                // Obtener el usuario una sola vez
                var user = userRepo.findById(t.getUserId())
                        .orElseThrow(() -> new IllegalStateException("Usuario no existe: " + t.getUserId()));

                log.info("[SIM] {} {} for user {} (task {})",
                        t.getOperation(), t.getTarget(), t.getUserId(), t.getId());

                // ----- INTEGRACIÓN LDAP (stub) -----
                if (t.getTarget() == ServiceTarget.LDAP) {
                    switch (t.getOperation()) {
                        case GRANT -> {
                            // Mapea usando los campos que SÍ existen
                            String cn        = user.getNombre();    // nombre completo
                            String givenName = user.getNombre();    // de momento igual
                            String sn        = user.getNombre();    // de momento igual
                            String uid       = user.getDocId();     // usamos docId como uid (stub)
                            Integer uidNum   = null;                // sin uidNumber real
                            String mail      = user.getEmail();
                            String password  = "changeme";          // contraseña dummy

                            var newUser = new LdapProvisioningService.NewLdapUser(
                                    cn, givenName, sn, uid, uidNum, mail, password
                            );

                            ldapProvisioningService.createUser(newUser);  // ahora solo loguea
                        }

                        case REVOKE -> {
                            ldapProvisioningService.revokeByCn(user.getNombre());
                        }

                        case CHECK -> {
                            // más adelante implementaremos comprobación real
                        }
                    }
                }

                // ----- INTEGRACIÓN GITLAB (stub) -----
                if (t.getTarget() == ServiceTarget.GITLAB) {
                    switch (t.getOperation()) {
                        case GRANT -> {
                            String username = user.getDocId();   // de momento usamos docId como username
                            String name     = user.getNombre();
                            String email    = user.getEmail();

                            var newUser = new GitlabProvisioningService.NewGitlabUser(
                                    username, name, email
                            );

                            gitlabProvisioningService.createUser(newUser);  // solo loguea por ahora
                        }

                        case REVOKE -> {
                            // Para revocar, usamos username o email
                            String usernameOrEmail = user.getDocId() != null
                                    ? user.getDocId()
                                    : user.getEmail();

                            gitlabProvisioningService.deactivateUser(usernameOrEmail);
                        }

                        case CHECK -> {
                            // En el futuro: consulta a la API de GitLab para verificar el estado
                        }
                    }
                }

                // ----- INTEGRACIÓN VPN (stub) -----
                if (t.getTarget() == ServiceTarget.VPN_MEDAL) {
                    switch (t.getOperation()) {
                        case GRANT -> {
                            String username = user.getDocId() != null
                                    ? user.getDocId()
                                    : user.getEmail();
                            vpnProvisioningService.grantAccess(username);
                        }
                        case REVOKE -> {
                            String username = user.getDocId() != null
                                    ? user.getDocId()
                                    : user.getEmail();
                            vpnProvisioningService.revokeAccess(username);
                        }
                        case CHECK -> {
                            // si quieres más adelante, puedes implementar una comprobación real
                        }
                    }
                }

                // ----- INTEGRACIÓN TEAMS (stub) -----
                if (t.getTarget() == ServiceTarget.TEAMS) {   // asegúrate de tener TEAMS en el enum
                    switch (t.getOperation()) {
                        case GRANT -> {
                            // asumimos que user.getEmail() es el correo UPM usado en M365
                            String upmEmail = user.getEmail();
                            teamsProvisioningService.grantAccess(upmEmail);
                        }
                        case REVOKE -> {
                            String upmEmail = user.getEmail();
                            teamsProvisioningService.revokeAccess(upmEmail);
                        }
                        case CHECK -> {
                            // en el futuro podrías consultar si está en el Team/grupo correcto
                        }
                    }
                }

                // ----- Actualiza ServiceAssignment -----
                ServiceAssignment ass = assignmentRepo
                        .findByUserIdAndTarget(t.getUserId(), t.getTarget())
                        .orElse(null);

                switch (t.getOperation()) {
                    case GRANT -> {
                        if (ass == null) {
                            ass = new ServiceAssignment();
                            ass.setUser(user);
                            ass.setTarget(t.getTarget());
                        }
                        ass.setGranted(true);
                        assignmentRepo.save(ass);
                    }

                    case REVOKE -> {
                        if (ass != null) {
                            ass.setGranted(false);
                            assignmentRepo.save(ass);
                        }
                    }

                    case CHECK -> {
                        // por ahora no hacemos nada
                    }
                }

                t.setStatus(TaskStatus.DONE);
                t.setErrorMessage(null);
                taskRepo.save(t);
                done++;

            } catch (Exception ex) {
                t.setAttempts(t.getAttempts() + 1);
                t.setErrorMessage(ex.getMessage());
                t.setStatus(t.getAttempts() >= 3 ? TaskStatus.FAILED : TaskStatus.PENDING);
                taskRepo.save(t);
                log.warn("Task {} failed attempt {}: {}", t.getId(), t.getAttempts(), ex.getMessage());
            }
        }

        return done;
    }
}
