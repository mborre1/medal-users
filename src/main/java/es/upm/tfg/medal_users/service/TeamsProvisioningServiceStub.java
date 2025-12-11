package es.upm.tfg.medal_users.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class TeamsProvisioningServiceStub implements TeamsProvisioningService {

    private static final Logger log = LoggerFactory.getLogger(TeamsProvisioningServiceStub.class);

    @Override
    public boolean ping() {
        log.info("[TEAMS-STUB] ping() llamado -> devolviendo true sin acceder a ningún servicio real.");
        return true;
    }

    @Override
    public void grantAccess(String upmEmail) {
        log.info("[TEAMS-STUB] grantAccess() llamado para usuario {}. "
                + "No se realiza ninguna operación real sobre Teams.", upmEmail);
    }

    @Override
    public void revokeAccess(String upmEmail) {
        log.info("[TEAMS-STUB] revokeAccess() llamado para usuario {}. "
                + "No se realiza ninguna operación real sobre Teams.", upmEmail);
    }
}
