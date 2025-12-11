package es.upm.tfg.medal_users.web;

import es.upm.tfg.medal_users.model.User;
import es.upm.tfg.medal_users.repo.UserRepo;
import es.upm.tfg.medal_users.web.dto.UserDto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static es.upm.tfg.medal_users.web.Mapper.toDto;

@RestController
@RequestMapping("/usuarios")
@Validated
public class UserController {

    private final UserRepo userRepo;

    public UserController(UserRepo userRepo) {
        this.userRepo = userRepo;
    }

    // ✅ ÚNICA clase interna para el payload de creación
    public static class CreateUserRequest {
        @NotBlank
        public String nombre;

        @Email
        @NotBlank
        public String email;

        @NotBlank
        public String docId;
    }

    @PostMapping
    public ResponseEntity<UserDto> create(@Valid @RequestBody CreateUserRequest req) {
        User u = new User();
        u.setNombre(req.nombre);
        u.setEmail(req.email);
        u.setDocId(req.docId);
        u.setActivo(true);

        User saved = userRepo.save(u);
        return ResponseEntity.ok(toDto(saved));
    }

    @GetMapping
    public List<UserDto> list() {
        return userRepo.findAll()
                .stream()
                .map(u -> toDto(u)) // evita importar Mapper entero
                .toList();
    }
}
