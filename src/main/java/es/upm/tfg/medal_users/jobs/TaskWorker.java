package es.upm.tfg.medal_users.jobs;

import es.upm.tfg.medal_users.service.ProvisioningService;
import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class TaskWorker {

    private static final Logger log = LoggerFactory.getLogger(TaskWorker.class);
    private final ProvisioningService provisioningService;

    public TaskWorker(ProvisioningService provisioningService) {
        this.provisioningService = provisioningService;
    }

    // Cada 5 segundos intenta procesar pendientes
    @Scheduled(fixedDelay = 5000)
    public void tick() {
        int n = provisioningService.processPendingBatch();
        if (n > 0) log.info("[TaskWorker] procesadas {} tareas", n);
    }
}
