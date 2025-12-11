package es.upm.tfg.medal_users.web;

import es.upm.tfg.medal_users.model.ServiceAssignment;
import es.upm.tfg.medal_users.model.ServiceTarget;
import es.upm.tfg.medal_users.repo.ServiceAssignmentRepo;
import es.upm.tfg.medal_users.repo.UserRepo;
import es.upm.tfg.medal_users.service.ProvisioningService;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/accesos")
@Validated
public class AssignmentController {

    public static class AssignRequest {
        @NotNull public Long userId;
        @NotNull public ServiceTarget target;
        public String payload; // opcional
    }

    private final ServiceAssignmentRepo assignmentRepo;
    private final UserRepo userRepo;
    private final ProvisioningService provisioning;

    public AssignmentController(ServiceAssignmentRepo assignmentRepo, UserRepo userRepo, ProvisioningService provisioning) {
        this.assignmentRepo = assignmentRepo;
        this.userRepo = userRepo;
        this.provisioning = provisioning;
    }

    @PostMapping("/assign")
    public ResponseEntity<?> assign(@RequestBody @Validated AssignRequest req) {
        var user = userRepo.findById(req.userId).orElse(null);
        if (user == null) return ResponseEntity.badRequest().body("userId no existe: " + req.userId);

        var existing = assignmentRepo.findByUserIdAndTarget(req.userId, req.target).orElse(null);
        if (existing == null) {
            existing = new ServiceAssignment();
            existing.setUser(user);
            existing.setTarget(req.target);
            existing.setGranted(false);
        }
        if (!existing.isGranted()) {
            provisioning.enqueueGrant(req.userId, req.target, req.payload);
        }
        assignmentRepo.save(existing);
        return ResponseEntity.ok(existing);
    }

    @PostMapping("/unassign")
    public ResponseEntity<?> unassign(@RequestBody @Validated AssignRequest req) {
        var existing = assignmentRepo.findByUserIdAndTarget(req.userId, req.target).orElse(null);
        if (existing == null || !existing.isGranted()) return ResponseEntity.ok().build();
        provisioning.enqueueRevoke(req.userId, req.target, null);
        assignmentRepo.save(existing);
        return ResponseEntity.ok(existing);
    }

    /**  Lista SOLO del usuario (evita ambigüedad) */
    @GetMapping("/assignments/{userId}")
    public List<ServiceAssignment> listByUser(@PathVariable Long userId) {
        return assignmentRepo.findByUserIdAndGrantedTrue(userId);
    }

    /** (Opcional) Lista global con otra ruta para no chocar */
    @GetMapping("/assignments-all")
    public List<ServiceAssignment> listAll() {
        return assignmentRepo.findAll();
    }
}
