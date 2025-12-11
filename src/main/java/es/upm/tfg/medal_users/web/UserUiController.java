package es.upm.tfg.medal_users.web;

import es.upm.tfg.medal_users.model.ServiceTarget;
import es.upm.tfg.medal_users.model.User;
import es.upm.tfg.medal_users.repo.AffiliationRepo;
import es.upm.tfg.medal_users.repo.ProvisioningTaskRepo;
import es.upm.tfg.medal_users.repo.ServiceAssignmentRepo;
import es.upm.tfg.medal_users.repo.UserRepo;
import es.upm.tfg.medal_users.web.dto.AffiliationDto;
import es.upm.tfg.medal_users.web.dto.ServiceAssignmentDto;
import es.upm.tfg.medal_users.web.dto.TaskDto;
import es.upm.tfg.medal_users.web.dto.UserSummaryDto;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/ui/users")
public class UserUiController {

    private final UserRepo userRepo;
    private final ServiceAssignmentRepo assignmentRepo;
    private final AffiliationRepo affiliationRepo;
    private final ProvisioningTaskRepo taskRepo;

    public UserUiController(UserRepo userRepo,
                            ServiceAssignmentRepo assignmentRepo,
                            AffiliationRepo affiliationRepo,
                            ProvisioningTaskRepo taskRepo) {
        this.userRepo = userRepo;
        this.assignmentRepo = assignmentRepo;
        this.affiliationRepo = affiliationRepo;
        this.taskRepo = taskRepo;
    }

    // ------------------------------------------------------------
    // GET /ui/users
    // Lista de usuarios para el dashboard
    // ------------------------------------------------------------
    @GetMapping
    public String listUsers(Model model) {

        List<UserSummaryDto> users = userRepo.findAll().stream().map(u -> {
            int activos = assignmentRepo
                    .findByUserIdAndGrantedTrue(u.getId())
                    .size();

            return new UserSummaryDto(
                    u.getId(),
                    u.getNombre(),
                    u.getEmail(),
                    null,        // tipoAfiliacion (lo rellenamos si queremos más adelante)
                    null,        // fechaFinAfiliacion
                    activos
            );
        }).toList();

        model.addAttribute("users", users);
        return "users"; // templates/users.html
    }

    // ------------------------------------------------------------
    // GET /ui/users/new
    // Formulario para crear un nuevo usuario
    // ------------------------------------------------------------
    @GetMapping("/new")
    public String newUserForm(Model model) {
        model.addAttribute("user", new User());
        return "user-new"; // templates/user-new.html
    }

    // ------------------------------------------------------------
    // POST /ui/users
    // Procesa el formulario de alta de usuario
    // ------------------------------------------------------------
    @PostMapping
    public String createUser(
            @RequestParam String nombre,
            @RequestParam String email,
            @RequestParam String docId
    ) {
        User u = new User();
        u.setNombre(nombre);
        u.setEmail(email);
        u.setDocId(docId);
        userRepo.save(u);

        // Tras guardar, volvemos a la lista
        return "redirect:/ui/users";
    }

    // ------------------------------------------------------------
    // GET /ui/users/{id}
    // Detalle de usuario: datos, afiliaciones, servicios y tareas
    // ------------------------------------------------------------
    @GetMapping("/{id}")
    public String userDetail(@PathVariable Long id, Model model) {

        var user = userRepo.findById(id).orElse(null);
        if (user == null) {
            return "user-not-found";
        }

        // Datos básicos
        model.addAttribute("user", user);

        // Afiliaciones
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
        model.addAttribute("affiliations", affs);

        // Servicios: UNO por cada ServiceTarget, aunque no haya fila en BD
        List<ServiceAssignmentDto> assignments = new ArrayList<>();
        for (ServiceTarget target : ServiceTarget.values()) {
            var assOpt = assignmentRepo.findByUserIdAndTarget(id, target);
            var ass = assOpt.orElse(null);

            Long assId = ass != null ? ass.getId() : null;
            boolean granted = ass != null && ass.isGranted();
            var createdAt = ass != null ? ass.getCreatedAt() : null;
            var updatedAt = ass != null ? ass.getUpdatedAt() : null;

            assignments.add(new ServiceAssignmentDto(
                    assId,
                    id,
                    target,
                    granted,
                    createdAt,
                    updatedAt
            ));
        }
        model.addAttribute("assignments", assignments);

        // Tareas recientes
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
        model.addAttribute("tasks", tasks);

        return "user-detail";
    }
}
