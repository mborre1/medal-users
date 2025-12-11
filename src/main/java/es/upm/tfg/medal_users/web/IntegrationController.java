package es.upm.tfg.medal_users.web;

import es.upm.tfg.medal_users.integrations.ldap.LdapService;
import es.upm.tfg.medal_users.model.ServiceTarget;
import es.upm.tfg.medal_users.service.GitlabProvisioningService;
import es.upm.tfg.medal_users.service.LdapProvisioningService;
import es.upm.tfg.medal_users.service.ProvisioningService;
import es.upm.tfg.medal_users.service.VpnProvisioningService;
import es.upm.tfg.medal_users.service.TeamsProvisioningService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/integrations")
public class IntegrationController {

    private final LdapService ldap;
    private final LdapProvisioningService ldapProvisioningService;
    private final ProvisioningService provisioningService;
    private final GitlabProvisioningService gitlabProvisioningService;
    private final VpnProvisioningService vpnProvisioningService;
    private final TeamsProvisioningService teamsProvisioningService;

    public IntegrationController(LdapService ldap,
                                 LdapProvisioningService ldapProvisioningService,
                                 ProvisioningService provisioningService,
                                 GitlabProvisioningService gitlabProvisioningService,
                                 VpnProvisioningService vpnProvisioningService,
                                 TeamsProvisioningService teamsProvisioningService) {
        this.ldap = ldap;
        this.ldapProvisioningService = ldapProvisioningService;
        this.provisioningService = provisioningService;
        this.gitlabProvisioningService = gitlabProvisioningService;
        this.vpnProvisioningService = vpnProvisioningService;
        this.teamsProvisioningService = teamsProvisioningService;
    }

    // --- LDAP ---

    @GetMapping("/ldap/ping")
    public Map<String, Boolean> ping() {
        return Map.of("ok", ldap.ping());
    }

    @GetMapping("/ldap/ping-real")
    public Map<String, Boolean> pingReal() {
        return Map.of("ok", ldap.pingReal());
    }

    @GetMapping("/ldap/user/{uid}")
    public ResponseEntity<?> user(@PathVariable String uid) {
        var res = ldap.findByUid(uid);
        return res.isEmpty() ? ResponseEntity.notFound().build() : ResponseEntity.ok(res);
    }

    @PostMapping("/ldap/users")
    public ResponseEntity<?> createLdapUser(@RequestBody Map<String, Object> body) {
        var u = new LdapProvisioningService.NewLdapUser(
                (String) body.get("cn"),
                (String) body.get("givenName"),
                (String) body.get("sn"),
                (String) body.get("uid"),
                body.get("uidNumber") != null
                        ? Integer.valueOf(String.valueOf(body.get("uidNumber")))
                        : null,
                (String) body.get("mail"),
                (String) body.get("password")
        );
        ldapProvisioningService.createUser(u);
        return ResponseEntity.ok(Map.of("created", true));
    }

    @DeleteMapping("/ldap/users/{cn}")
    public ResponseEntity<?> deleteLdapUser(@PathVariable String cn) {
        ldapProvisioningService.revokeByCn(cn);
        return ResponseEntity.ok(Map.of("deleted", true));
    }

    // --- GITLAB ---

    @GetMapping("/gitlab/ping")
    public Map<String, Boolean> gitlabPing() {
        return Map.of("ok", gitlabProvisioningService.ping());
    }

    // --- VPN (stub directo) ---

    @GetMapping("/vpn/ping")
    public Map<String, Boolean> vpnPing() {
        return Map.of("ok", vpnProvisioningService.ping());
    }

    @PostMapping("/vpn/grant")
    public ResponseEntity<?> grantVpn(@RequestBody Map<String, String> body) {
        String username = body.get("username"); // login en Medal o similar
        vpnProvisioningService.grantAccess(username);
        return ResponseEntity.ok(Map.of("granted", true));
    }

    @PostMapping("/vpn/revoke")
    public ResponseEntity<?> revokeVpn(@RequestBody Map<String, String> body) {
        String username = body.get("username");
        vpnProvisioningService.revokeAccess(username);
        return ResponseEntity.ok(Map.of("revoked", true));
    }

    // --- TEAMS (stub directo) ---

    @GetMapping("/teams/ping")
    public Map<String, Boolean> teamsPing() {
        return Map.of("ok", teamsProvisioningService.ping());
    }

    @PostMapping("/teams/grant")
    public ResponseEntity<?> grantTeams(@RequestBody Map<String, String> body) {
        String upmEmail = body.get("upmEmail"); // correo UPM usado en M365
        teamsProvisioningService.grantAccess(upmEmail);
        return ResponseEntity.ok(Map.of("granted", true));
    }

    @PostMapping("/teams/revoke")
    public ResponseEntity<?> revokeTeams(@RequestBody Map<String, String> body) {
        String upmEmail = body.get("upmEmail");
        teamsProvisioningService.revokeAccess(upmEmail);
        return ResponseEntity.ok(Map.of("revoked", true));
    }

    // --- PROVISIONING: encolar tareas para probar el batch ---

    @PostMapping("/provisioning/enqueue/vpn/grant")
    public Map<String, Object> enqueueVpnGrant(@RequestBody Map<String, Long> body) {
        Long userId = body.get("userId");
        provisioningService.enqueueGrant(userId, ServiceTarget.VPN_MEDAL, null);
        return Map.of("enqueued", true, "target", "VPN_MEDAL", "op", "GRANT", "userId", userId);
    }

    @PostMapping("/provisioning/enqueue/vpn/revoke")
    public Map<String, Object> enqueueVpnRevoke(@RequestBody Map<String, Long> body) {
        Long userId = body.get("userId");
        provisioningService.enqueueRevoke(userId, ServiceTarget.VPN_MEDAL, null);
        return Map.of("enqueued", true, "target", "VPN_MEDAL", "op", "REVOKE", "userId", userId);
    }

    @PostMapping("/provisioning/enqueue/teams/grant")
    public Map<String, Object> enqueueTeamsGrant(@RequestBody Map<String, Long> body) {
        Long userId = body.get("userId");
        provisioningService.enqueueGrant(userId, ServiceTarget.TEAMS, null);
        return Map.of("enqueued", true, "target", "TEAMS", "op", "GRANT", "userId", userId);
    }

    @PostMapping("/provisioning/enqueue/teams/revoke")
    public Map<String, Object> enqueueTeamsRevoke(@RequestBody Map<String, Long> body) {
        Long userId = body.get("userId");
        provisioningService.enqueueRevoke(userId, ServiceTarget.TEAMS, null);
        return Map.of("enqueued", true, "target", "TEAMS", "op", "REVOKE", "userId", userId);
    }

    // --- PROVISIONING BATCH ---

    @PostMapping("/provisioning/run-batch")
    public Map<String, Object> runProvisioningBatch() {
        int processed = provisioningService.processPendingBatch();
        return Map.of("processed", processed);
    }
}
