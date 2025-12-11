package es.upm.tfg.medal_users.web;

import es.upm.tfg.medal_users.service.AffiliationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Map;

@RestController
@RequestMapping("/jobs")
public class JobController {

    private final AffiliationService affiliationService;
    private static final ZoneId ZONE = ZoneId.of("Europe/Madrid");

    public JobController(AffiliationService affiliationService) {
        this.affiliationService = affiliationService;
    }

    // Ejecuta el job manualmente para "hoy"
    @PostMapping("/affiliations/daily")
    public ResponseEntity<Map<String, Integer>> runDailyNow() {
        LocalDate hoy = LocalDate.now(ZONE);
        Map<String, Integer> res = affiliationService.processDailyAffiliationStatus(hoy);
        return ResponseEntity.ok(res);
    }
}
