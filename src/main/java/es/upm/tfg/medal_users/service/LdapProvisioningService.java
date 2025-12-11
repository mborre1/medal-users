package es.upm.tfg.medal_users.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * Conector LDAP (stub seguro).
 * - Lee la config de application.yml (ldap.url, ldap.base, ldap.userDn, ldap.password).
 * - Métodos ping/grant/revoke sólo registran en logs por ahora (no tocan LDAP real).
 * - Incluye el record NewLdapUser para que compile cualquier llamada que lo use.
 */
@Service
public class LdapProvisioningService {

    private static final Logger log = LoggerFactory.getLogger(LdapProvisioningService.class);

    @Value("${ldap.url}")          private String url;       // p.ej. ldap://10.0.0.10:389  (cuando toque)
    @Value("${ldap.base}")         private String base;      // p.ej. dc=medal,dc=ctb,dc=upm,dc=es
    @Value("${ldap.bindDn}")       private String userDn;    // p.ej. cn=admin,dc=...
    @Value("${ldap.bindPassword}") private String password;

    // === Tipado para llamadas futuras (y para que compile ahora) ===
    public static record NewLdapUser(
            String cn,          // "Laura Masa"
            String givenName,   // "Laura"
            String sn,          // "Masa"
            String uid,         // "lmasa"
            Integer uidNumber,  // 12345 (si lo gestionamos)
            String mail,        // "lmasa@..."
            String rawPassword  // en claro (cuando activemos alta real, se hashea)
    ) {}

    /** Comprobación “dummy”: sólo valida que hay propiedades cargadas. */
    public boolean ping() {
        boolean ok = notBlank(url) && notBlank(base);
        log.info("[LDAP] ping -> url={}, base={}, userDn set? {}", url, base, notBlank(userDn));
        return ok;
    }

    /** Alta simulada: solo log. Más adelante haremos bind/modify/add reales. */
    public void grantUser(NewLdapUser u) {
        log.info("[LDAP] GRANT (simulado) cn='{}', uid='{}', mail='{}'", u.cn(), u.uid(), u.mail());
        // TODO: cuando tengamos credenciales: crear entrada inetOrgPerson + posixAccount
    }

    /** Baja simulada por CN (RDN). */
    public void revokeByCn(String cn) {
        log.info("[LDAP] REVOKE (simulado) cn='{}'", cn);
        // TODO: cuando tengamos credenciales: unbind(borrar) entrada
    }

    /** Alias para compatibilidad con controladores que llamen a createUser */
    public void createUser(NewLdapUser u) {
        grantUser(u);
    }

    private static boolean notBlank(String s) { return s != null && !s.isBlank(); }
}
