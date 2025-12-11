package es.upm.tfg.medal_users.web;

import es.upm.tfg.medal_users.model.ServiceTarget;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/services")
public class ServiceCatalogController {

    @GetMapping
    public List<Map<String, Object>> listServices() {
        return List.of(
                Map.of(
                        "id", ServiceTarget.LDAP.name(),
                        "label", "LDAP (GitLab)",
                        "category", "Identidad",
                        "description", "Identidad base en LDAP para sincronización con GitLab"
                ),
                Map.of(
                        "id", ServiceTarget.GITLAB.name(),
                        "label", "GitLab",
                        "category", "Repositorios",
                        "description", "Acceso al repositorio GitLab del laboratorio"
                ),
                Map.of(
                        "id", ServiceTarget.VPN_MEDAL.name(),
                        "label", "VPN Medal",
                        "category", "Acceso",
                        "description", "Acceso remoto seguro a los recursos internos del laboratorio"
                ),
                Map.of(
                        "id", ServiceTarget.IRIS.name(),
                        "label", "Servidor IRIS",
                        "category", "Computación",
                        "description", "Acceso SSH al servidor de cálculo IRIS"
                ),
                Map.of(
                        "id", ServiceTarget.EOLO.name(),
                        "label", "Servidor EOLO",
                        "category", "Computación",
                        "description", "Acceso SSH al servidor EOLO"
                )
        );
    }
}
