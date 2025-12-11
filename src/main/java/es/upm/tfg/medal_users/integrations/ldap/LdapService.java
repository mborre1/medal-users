package es.upm.tfg.medal_users.integrations.ldap;

import es.upm.tfg.medal_users.service.LdapProvisioningService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ldap.core.AttributesMapper;
import org.springframework.ldap.core.LdapTemplate;
import org.springframework.ldap.filter.EqualsFilter;
import org.springframework.stereotype.Service;

import javax.naming.NamingEnumeration;
import javax.naming.directory.Attributes;
import java.util.List;
import java.util.Map;

@Service
public class LdapService {

    private static final Logger log = LoggerFactory.getLogger(LdapService.class);

    private final LdapTemplate ldap;
    private final LdapProvisioningService provisioning;

    public LdapService(LdapTemplate ldap,
                       LdapProvisioningService provisioning) {
        this.ldap = ldap;
        this.provisioning = provisioning;
    }

    /** PING de desarrollo: comprueba solo que la config LDAP básica está cargada. */
    public boolean ping() {
        boolean ok = provisioning.ping();
        log.info("[LDAP] ping (stub configuración) -> {}", ok);
        return ok;
    }

    /** PING REAL contra el servidor LDAP (lo usaremos más adelante). */
    public boolean pingReal() {
        try {
            var res = ldap.search("", "(objectClass=*)",
                    (AttributesMapper<Integer>) attrs -> 1);
            return !res.isEmpty();
        } catch (Exception e) {
            log.warn("[LDAP] pingReal falló", e);
            return false;
        }
    }

    /** Busca un usuario por uid y devuelve atributos básicos. */
    public List<Map<String, Object>> findByUid(String uid) {
        EqualsFilter filter = new EqualsFilter("uid", uid);
        return ldap.search("ou=Gitlab", filter.encode(),
                (AttributesMapper<Map<String, Object>>) LdapService::attrsToMap);
    }

    private static Map<String, Object> attrsToMap(Attributes attrs)
            throws javax.naming.NamingException {
        java.util.HashMap<String, Object> m = new java.util.HashMap<>();
        NamingEnumeration<String> ids = attrs.getIDs();
        while (ids.hasMore()) {
            String id = ids.next();
            var val = attrs.get(id);
            m.put(id, val != null ? val.get() : null);
        }
        return m;
    }
}
