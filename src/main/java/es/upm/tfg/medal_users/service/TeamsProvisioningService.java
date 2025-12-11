package es.upm.tfg.medal_users.service;

public interface TeamsProvisioningService {

    /**
     * Comprueba conectividad con el “mundo Teams”.
     * En stub siempre devolverá true.
     */
    boolean ping();

    /**
     * Concede acceso a Teams al usuario indicado.
     * En el futuro será: añadirlo a un grupo de Azure AD / Teams, etc.
     */
    void grantAccess(String upmEmail);

    /**
     * Revoca acceso a Teams al usuario indicado.
     */
    void revokeAccess(String upmEmail);
}
