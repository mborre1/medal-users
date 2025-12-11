package es.upm.tfg.medal_users.web;

import es.upm.tfg.medal_users.model.Affiliation;
import es.upm.tfg.medal_users.model.User;
import es.upm.tfg.medal_users.repo.AffiliationRepo;
import es.upm.tfg.medal_users.repo.UserRepo;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import es.upm.tfg.medal_users.web.dto.AffiliationDto;
import static es.upm.tfg.medal_users.web.Mapper.toDto;
import java.util.Objects;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/afiliaciones")
@Validated
public class AffiliationController {

    private final AffiliationRepo affiliationRepo;
    private final UserRepo userRepo;

    public AffiliationController(AffiliationRepo affiliationRepo, UserRepo userRepo) {
        this.affiliationRepo = affiliationRepo;
        this.userRepo = userRepo;
    }

    public static class CreateAffiliationRequest {
    @jakarta.validation.constraints.NotNull
    public Long userId;

    @jakarta.validation.constraints.NotBlank
    public String tipo;

    @jakarta.validation.constraints.NotNull
    public java.time.LocalDate startDate;

    @jakarta.validation.constraints.NotNull
    public java.time.LocalDate endDate;
}


    @PostMapping
    public ResponseEntity<?> create(@Valid @RequestBody CreateAffiliationRequest req) {
        if (req.startDate.isAfter(req.endDate)) {
            return ResponseEntity.badRequest().body("startDate no puede ser posterior a endDate");
        }
        Long userId = Objects.requireNonNull(req.userId, "userId no puede ser nulo");
        User user = userRepo.findById(userId).orElse(null);
        if (user == null) {
            return ResponseEntity.badRequest().body("userId no existe: " + userId);
        }
        Affiliation a = new Affiliation();
        a.setUser(user);
        a.setTipo(req.tipo);
        a.setStartDate(req.startDate);
        a.setEndDate(req.endDate);
        a.setEstado("ACTIVA");

        Affiliation saved = affiliationRepo.save(a);
        return ResponseEntity.ok(toDto(saved));
    }

   @GetMapping
public List<AffiliationDto> list() {
    return affiliationRepo.findAll()
            .stream()
            .map(Mapper::toDto) // <-- ANTES: .map(toDto)
            .collect(java.util.stream.Collectors.toList());
}
}
