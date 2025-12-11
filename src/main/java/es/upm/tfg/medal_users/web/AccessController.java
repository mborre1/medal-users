package es.upm.tfg.medal_users.web;

import es.upm.tfg.medal_users.model.*;
import es.upm.tfg.medal_users.repo.ProvisioningTaskRepo;
import es.upm.tfg.medal_users.service.ProvisioningService;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping
@Validated
public class AccessController {

    private final ProvisioningService provisioningService;
    private final ProvisioningTaskRepo taskRepo;

    public AccessController(ProvisioningService provisioningService, ProvisioningTaskRepo taskRepo) {
        this.provisioningService = provisioningService;
        this.taskRepo = taskRepo;
    }

    public static class AccessRequest {
        @NotNull public Long userId;
        @NotNull public ServiceTarget target;
        public String payload; // opcional
    }

    @PostMapping("/accesos/grant")
    public ResponseEntity<ProvisioningTask> grant(@RequestBody @Validated AccessRequest req) {
        ProvisioningTask t = provisioningService.enqueueGrant(req.userId, req.target, req.payload);
        return ResponseEntity.ok(t);
    }

    @PostMapping("/accesos/revoke")
    public ResponseEntity<ProvisioningTask> revoke(@RequestBody @Validated AccessRequest req) {
        ProvisioningTask t = provisioningService.enqueueRevoke(req.userId, req.target, req.payload);
        return ResponseEntity.ok(t);
    }

    @GetMapping("/tareas")
    public List<ProvisioningTask> listTasks() {
        return taskRepo.findAll();
    }
}
