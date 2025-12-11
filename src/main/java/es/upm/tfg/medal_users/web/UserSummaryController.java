package es.upm.tfg.medal_users.web;

import es.upm.tfg.medal_users.repo.AffiliationRepo;
import es.upm.tfg.medal_users.repo.ProvisioningTaskRepo;
import es.upm.tfg.medal_users.repo.ServiceAssignmentRepo;
import es.upm.tfg.medal_users.repo.UserRepo;
import es.upm.tfg.medal_users.web.dto.AffiliationDto;
import es.upm.tfg.medal_users.web.dto.ServiceAssignmentDto;
import es.upm.tfg.medal_users.web.dto.TaskDto;
import es.upm.tfg.medal_users.web.dto.UserDetailDto;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/usuarios")
public class UserSummaryController {

    private final UserRepo userRepo;
    private final AffiliationRepo affiliationRepo;
    private final ServiceAssignmentRepo assignmentRepo;
    private final ProvisioningTaskRepo taskRepo;

    public UserSummaryController(UserRepo userRepo,
                                 AffiliationRepo affiliationRepo,
                                 ServiceAssignmentRepo assignmentRepo,
                                 ProvisioningTaskRepo taskRepo) {
        this.userRepo = userRepo;
        this.affiliationRepo = affiliationRepo;
        this.assignmentRepo = assignmentRepo;
        this.taskRepo = taskRepo;
    }

    @GetMapping("/{id}/resumen")
    public ResponseEntity<?> summary(@PathVariable Long id) {
        var user = userRepo.findById(id).orElse(null);
        if (user == null) {
            return ResponseEntity.notFound().build();
        }

        var userDto = new UserDetailDto.UserBasicDto(
                user.getId(),
                user.getNombre(),
                user.getEmail(),
                user.getDocId()
        );

        var affs = affiliationRepo.findByUserId(id).stream()
                .map(a -> new AffiliationDto(
                        a.getId(),
                        a.getUser().getId(),
                        a.getTipo(),
                        a.getStartDate(),
                        a.getEndDate(),
                        a.getEstado()
                ))
                .toList();

        var assigns = assignmentRepo.findByUserIdAndGrantedTrue(id).stream()
                .map(a -> new ServiceAssignmentDto(
                        a.getId(),
                        id,
                        a.getTarget(),
                        a.isGranted(),
                        a.getCreatedAt(),
                        a.getUpdatedAt()
                ))
                .toList();

        var tasks = taskRepo.findTop20ByUserIdOrderByCreatedAtDesc(id).stream()
                .map(t -> new TaskDto(
                        t.getId(),
                        t.getTarget(),
                        t.getOperation(),
                        t.getStatus(),
                        t.getErrorMessage(),
                        t.getCreatedAt(),
                        t.getUpdatedAt()
                ))
                .toList();

        return ResponseEntity.ok(new UserDetailDto(userDto, affs, assigns, tasks));
    }
}
