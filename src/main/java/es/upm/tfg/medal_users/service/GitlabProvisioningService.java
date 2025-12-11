package es.upm.tfg.medal_users.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * Conector GitLab (stub seguro).
 * - Lee la config de application.yml (gitlab.base-url, gitlab.token, gitlab.default-namespace).
 * - Métodos ping/grant/revoke sólo registran en logs por ahora (no tocan GitLab real).
 * - Incluye el record NewGitlabUser para tipar las llamadas.
 */
@Service
public class GitlabProvisioningService {

    private static final Logger log = LoggerFactory.getLogger(GitlabProvisioningService.class);

    @Value("${gitlab.base-url:}")          private String baseUrl;
    @Value("${gitlab.token:}")             private String token;
    @Value("${gitlab.default-namespace:}") private String defaultNamespace;

    // DTO interno para crear usuarios GitLab
    public static record NewGitlabUser(
            String username,  // normalmente el login (ej: lmasa)
            String name,      // nombre visible
            String email      // email
    ) {}

    /** Comprobación “dummy”: solo valida que hay URL y token configurados. */
    public boolean ping() {
        boolean ok = notBlank(baseUrl) && notBlank(token);
        log.info("[GitLab] ping -> baseUrl={}, tokenSet? {}, defaultNamespace={}",
                baseUrl, notBlank(token), defaultNamespace);
        return ok;
    }

    /** Alta simulada de usuario GitLab. Más adelante llamará a la API REST real. */
    public void createUser(NewGitlabUser u) {
        log.info("[GitLab] CREATE USER (simulado) username='{}', name='{}', email='{}'",
                u.username(), u.name(), u.email());
        // TODO: cuando tengamos token/URL real:
        //  - llamar a POST /users en la API de GitLab
    }

    /** Baja/desactivación simulada de usuario GitLab. */
    public void deactivateUser(String usernameOrEmail) {
        log.info("[GitLab] DEACTIVATE USER (simulado) usernameOrEmail='{}'", usernameOrEmail);
        // TODO: llamar a la API de GitLab para bloquear/eliminar al usuario
    }

    private static boolean notBlank(String s) {
        return s != null && !s.isBlank();
    }
}
