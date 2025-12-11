package es.upm.tfg.medal_users.web;

import es.upm.tfg.medal_users.repo.ServiceAssignmentRepo;
import es.upm.tfg.medal_users.repo.UserRepo;
import es.upm.tfg.medal_users.web.dto.UserSummaryDto;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/users")
public class UserListController {

    private final UserRepo userRepo;
    private final ServiceAssignmentRepo assignmentRepo;

    public UserListController(UserRepo userRepo,
                              ServiceAssignmentRepo assignmentRepo) {
        this.userRepo = userRepo;
        this.assignmentRepo = assignmentRepo;
    }

    // ------------------------------------------------------------
    // GET /users
    // Devuelve la tabla de usuarios del dashboard
    // ------------------------------------------------------------
    @GetMapping
    public List<UserSummaryDto> listUsers() {
        return userRepo.findAll().stream().map(u -> {

            // contar servicios activos usando el método que SÍ existe en el repo
            int activos = assignmentRepo
                    .findByUserIdAndGrantedTrue(u.getId())
                    .size();

            // De momento dejamos tipoAfiliacion y fechaFinAfiliacion a null.
            String tipoAfiliacion = null;
            String fechaFin = null;

            return new UserSummaryDto(
                    u.getId(),
                    u.getNombre(),
                    u.getEmail(),
                    tipoAfiliacion,
                    fechaFin,
                    activos
            );

        }).toList();
    }
}
