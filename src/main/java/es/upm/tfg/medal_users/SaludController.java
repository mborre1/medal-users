package es.upm.tfg.medal_users;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class SaludController {
    @GetMapping("/salud")
    public String salud() {
        return "ok";
    }
}