package es.upm.tfg.medal_users.web;

import es.upm.tfg.medal_users.model.ProvisioningTask;
import es.upm.tfg.medal_users.model.ServiceAssignment;
import es.upm.tfg.medal_users.model.ServiceTarget;
import es.upm.tfg.medal_users.model.TaskStatus;
import es.upm.tfg.medal_users.model.TaskType;
import es.upm.tfg.medal_users.repo.ServiceAssignmentRepo;
import es.upm.tfg.medal_users.repo.UserRepo;
import es.upm.tfg.medal_users.service.ProvisioningService;
import es.upm.tfg.medal_users.web.dto.ServiceAssignmentDto;
import es.upm.tfg.medal_users.web.dto.TaskDto;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Controlador para gestionar los servicios asignados a un usuario:
 * - Ver qué servicios tiene un usuario
 * - Solicitar alta/baja de un servicio (crea ProvisioningTask)
 */
@RestController
@RequestMapping("/users")
public class UserServicesController {

    private final UserRepo userRepo;
    private final ServiceAssignmentRepo assignmentRepo;
    private final ProvisioningService provisioningService;

    public UserServicesController(UserRepo userRepo,
                                  ServiceAssignmentRepo assignmentRepo,
                                  ProvisioningService provisioningService) {
        this.userRepo = userRepo;
        this.assignmentRepo = assignmentRepo;
        this.provisioningService = provisioningService;
    }

    // ------------------------------------------------------------
    // GET /users/{userId}/services
    // Devuelve el estado de TODOS los ServiceTarget para ese usuario
    // (aunque no tengan asignación, aparecerán con granted=false)
    // ------------------------------------------------------------
    @GetMapping("/{userId}/services")
    public ResponseEntity<List<ServiceAssignmentDto>> getUserServices(@PathVariable Long userId) {

        var user = userRepo.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no existe: " + userId));

        List<ServiceAssignmentDto> result = new ArrayList<>();

        for (ServiceTarget target : ServiceTarget.values()) {
            ServiceAssignment ass = assignmentRepo
                    .findByUserIdAndTarget(user.getId(), target)
                    .orElse(null);

            Long assId = ass != null ? ass.getId() : null;
            boolean granted = ass != null && ass.isGranted();
            var createdAt = ass != null ? ass.getCreatedAt() : null;
            var updatedAt = ass != null ? ass.getUpdatedAt() : null;

            result.add(new ServiceAssignmentDto(
                    assId,
                    user.getId(),
                    target,
                    granted,
                    createdAt,
                    updatedAt
            ));
        }

        return ResponseEntity.ok(result);
    }

    // ------------------------------------------------------------
    // POST /users/{userId}/services/{target}
    // Solicita ALTA de un servicio para el usuario (GRANT):
    // crea una ProvisioningTask en estado PENDING
    // ------------------------------------------------------------
    @PostMapping("/{userId}/services/{target}")
    public ResponseEntity<TaskDto> grantService(@PathVariable Long userId,
                                                @PathVariable ServiceTarget target) {

        // Verificamos que el usuario existe (para devolver 400 si no)
        if (userRepo.findById(userId).isEmpty()) {
            return ResponseEntity.badRequest().build();
        }

        ProvisioningTask t = provisioningService.enqueueGrant(userId, target, null);

        TaskDto dto = new TaskDto(
                t.getId(),
                t.getTarget(),
                t.getOperation(),
                t.getStatus(),
                t.getErrorMessage(),
                t.getCreatedAt(),
                t.getUpdatedAt()
        );

        return ResponseEntity.ok(dto);
    }

    // ------------------------------------------------------------
    // DELETE /users/{userId}/services/{target}
    // Solicita BAJA de un servicio para el usuario (REVOKE)
    // ------------------------------------------------------------
    @DeleteMapping("/{userId}/services/{target}")
    public ResponseEntity<TaskDto> revokeService(@PathVariable Long userId,
                                                 @PathVariable ServiceTarget target) {

        if (userRepo.findById(userId).isEmpty()) {
            return ResponseEntity.badRequest().build();
        }

        ProvisioningTask t = provisioningService.enqueueRevoke(userId, target, null);

        TaskDto dto = new TaskDto(
                t.getId(),
                t.getTarget(),
                t.getOperation(),
                t.getStatus(),
                t.getErrorMessage(),
                t.getCreatedAt(),
                t.getUpdatedAt()
        );

        return ResponseEntity.ok(dto);
    }
}
