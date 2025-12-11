package es.upm.tfg.medal_users.jobs;

import es.upm.tfg.medal_users.service.AffiliationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Map;

@Component
public class DailyJobs {

    private static final Logger log = LoggerFactory.getLogger(DailyJobs.class);
    private static final ZoneId ZONE = ZoneId.of("Europe/Madrid");

    private final AffiliationService affiliationService;

    public DailyJobs(AffiliationService affiliationService) {
        this.affiliationService = affiliationService;
    }

    // Todos los días a las 02:00 Europe/Madrid
    @Scheduled(cron = "0 0 2 * * *", zone = "Europe/Madrid")
    public void runDaily() {
        LocalDate hoy = LocalDate.now(ZONE);
        Map<String, Integer> res = affiliationService.processDailyAffiliationStatus(hoy);
        log.info("[DailyJobs] {} -> {}", hoy, res);
    }
}
