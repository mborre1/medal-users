package es.upm.tfg.medal_users.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class VpnProvisioningServiceStub implements VpnProvisioningService {

    private static final Logger log = LoggerFactory.getLogger(VpnProvisioningServiceStub.class);

    @Override
    public boolean ping() {
        log.info("[VPN-STUB] ping() llamado -> devolviendo true sin acceder a ningún sistema real.");
        return true;
    }

    @Override
    public void grantAccess(String username) {
        log.info("[VPN-STUB] grantAccess() llamado para usuario {}. "
                + "No se realiza ninguna operación real sobre la VPN.", username);
    }

    @Override
    public void revokeAccess(String username) {
        log.info("[VPN-STUB] revokeAccess() llamado para usuario {}. "
                + "No se realiza ninguna operación real sobre la VPN.", username);
    }
}
