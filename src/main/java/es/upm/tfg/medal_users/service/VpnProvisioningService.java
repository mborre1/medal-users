package es.upm.tfg.medal_users.service;

public interface VpnProvisioningService {

    /**
     * Comprueba conectividad con "el mundo VPN" (stub: siempre true).
     */
    boolean ping();

    /**
     * Concede acceso a la VPN al usuario indicado.
     * En el stub sólo hará logging.
     */
    void grantAccess(String username);

    /**
     * Revoca acceso a la VPN al usuario indicado.
     */
    void revokeAccess(String username);
}
