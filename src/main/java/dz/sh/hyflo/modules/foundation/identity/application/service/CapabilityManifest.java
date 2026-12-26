/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : CapabilityManifest
 * @CreatedOn   : 11-25-2026
 * @UpdatedOn   : 12-16-2026
 *
 * @Type        : Class
 * @Layer       : Service
 * @Module      : Foundation / Identity
 * @Package     : dz.sh.hyflo.modules.foundation.identity.application.service
 *
 * @Description : CapabilityManifest for controlled capability reconciliation.
 */

package dz.sh.hyflo.modules.foundation.identity.application.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Comparator;
import java.util.HexFormat;
import java.util.List;
import java.util.Objects;

/** Reviewed executable capabilities, not customer role configuration. */
public final class CapabilityManifest {
    public static final String ID = "hyflo-identity-capabilities-v24";
    public static final String ORGANIZATION_READ = "organization.read";
    public static final String ORGANIZATION_MANAGE = "organization.manage";
    public static final String FACILITY_READ = "facility.read";
    public static final String EQUIPMENT_READ = "equipment.read";
    public static final String EQUIPMENT_MANAGE = "equipment.manage";
    public static final String EQUIPMENT_INSTALLATION_MANAGE = "equipment-installation.manage";
    public static final String TOPOLOGY_READ = "topology.read";
    public static final String FACILITY_MANAGE = "facility.manage";
    public static final String TOPOLOGY_MANAGE = "topology.manage";
    public static final String PARTY_READ = "platform-party.read";
    public static final String PARTY_MANAGE = "platform-party.manage";
    public static final String POSITION_READ = "platform-position.read";
    public static final String POSITION_MANAGE = "platform-position.manage";
    public static final String MONITORING_CONFIGURE = "monitoring.configure";
    public static final String MONITORING_EVALUATE = "monitoring.evaluate";
    public static final String TELEMETRY_READ = "telemetry.read";
    public static final String TELEMETRY_CONFIGURE = "telemetry.configure";
    public static final String TELEMETRY_CAPTURE = "telemetry.capture";
    public static final String TELEMETRY_QUALIFY = "telemetry.qualify";
    public static final String ALARM_READ = "alarm.read";
    public static final String ALARM_ACKNOWLEDGE = "alarm.acknowledge";
    public static final String NETWORK_READ = "network.read";
    public static final String OVERVIEW_INVENTORY_READ = "overview-inventory.read";
    public static final String NETWORK_GLOBAL_READ = "network.global-read";
    public static final String OVERVIEW_INVENTORY_GLOBAL_READ = "overview-inventory.global-read";
    private static final List<Entry> ENTRIES = List.of(
            entry("user.read"), entry("user-employee.read"), entry("user-employee.associate"),
            entry("user.create"), entry("user.activate"), entry("user.suspend"), entry("user.reactivate"),
            entry("user.disable"), entry("credential.initialize"), entry("credential.reset"),
            entry("login-session.revoke"), entry("role.read"), entry("permission.read"),
            entry("user-role-grant.read"), entry("user-role-grant.assign"), entry("user-role-grant.revoke"),
            entry("identity-catalog.read"), entry(OperatingScopeQueryService.READ),
            entry(ORGANIZATION_READ), entry(ORGANIZATION_MANAGE), entry(POSITION_READ), entry(POSITION_MANAGE),
            entry(FACILITY_READ), entry(FACILITY_MANAGE),
            entry(TOPOLOGY_READ), entry(TOPOLOGY_MANAGE),
            entry(EQUIPMENT_READ), entry(EQUIPMENT_MANAGE), entry(EQUIPMENT_INSTALLATION_MANAGE),
            entry(PARTY_READ), entry(PARTY_MANAGE),
            entry(MONITORING_CONFIGURE), entry(MONITORING_EVALUATE), entry(TELEMETRY_READ), entry(TELEMETRY_CONFIGURE), entry(TELEMETRY_CAPTURE), entry(TELEMETRY_QUALIFY), entry(ALARM_READ), entry(ALARM_ACKNOWLEDGE), entry(OVERVIEW_INVENTORY_READ), entry(NETWORK_READ), entry(NETWORK_GLOBAL_READ), entry(OVERVIEW_INVENTORY_GLOBAL_READ), entry(SecurityHistoryService.COMPANY_READ), entry(PlatformAuthorizationService.SECURITY_HISTORY_READ), entry(PlatformAuthorizationService.ROLE_READ),
            entry(PlatformAuthorizationService.ROLE_CREATE), entry(PlatformAuthorizationService.CAPABILITY_RECONCILE),
            entry(PlatformAuthorizationService.PERMISSION_READ), entry(PlatformAuthorizationService.PERMISSION_ASSOCIATE),
            entry(PlatformAuthorizationService.PERMISSION_REMOVE), entry(PlatformAuthorizationService.ROLE_RENAME),
            entry(PlatformAuthorizationService.ROLE_RETIRE), entry(PlatformAuthorizationService.GRANT_READ),
            entry(PlatformAuthorizationService.GRANT_ASSIGN), entry(PlatformAuthorizationService.GRANT_REVOKE),
            entry(PlatformAuthorizationService.GROUP_READ),
            entry(PlatformAuthorizationService.GROUP_CREATE),
            entry(PlatformAuthorizationService.GROUP_RENAME),
            entry(PlatformAuthorizationService.GROUP_RETIRE),
            entry(PlatformAuthorizationService.MEMBERSHIP_READ),
            entry(PlatformAuthorizationService.MEMBERSHIP_ASSIGN),
            entry(PlatformAuthorizationService.MEMBERSHIP_REVOKE),
            entry(PlatformAuthorizationService.GROUP_GRANT_READ), entry(PlatformAuthorizationService.GROUP_GRANT_ASSIGN), entry(PlatformAuthorizationService.GROUP_GRANT_REVOKE),
            entry(PlatformAuthorizationService.ACCOUNT_SUSPEND), entry(PlatformAuthorizationService.ACCOUNT_REACTIVATE), entry(PlatformAuthorizationService.ACCOUNT_DISABLE), entry(PlatformAuthorizationService.ACCOUNT_RESET), entry(PlatformAuthorizationService.ACCOUNT_SESSIONS_REVOKE),
            entry(PlatformAuthorizationService.FACILITY_CLASSIFICATION_READ),
            entry(PlatformAuthorizationService.FACILITY_CLASSIFICATION_CONFIGURE),
            entry(PlatformAuthorizationService.MAP_PLACE_READ),
            entry(PlatformAuthorizationService.MAP_PLACE_CONFIGURE),
            entry(PlatformAuthorizationService.GRAPHICAL_SYMBOL_READ),
            entry(PlatformAuthorizationService.GRAPHICAL_SYMBOL_CONFIGURE),
            entry(PlatformAuthorizationService.FACILITY_TYPE_CREATE))
            .stream().sorted(Comparator.comparing(Entry::permissionCode)).toList();
    private static final String DIGEST = calculateDigest();

    private CapabilityManifest() {}

    public static List<Entry> entries() { return ENTRIES; }
    public static String digest() { return DIGEST; }

    public static boolean supports(dz.sh.hyflo.modules.foundation.identity.domain.model.Permission permission) {
        return ENTRIES.stream().anyMatch(e -> e.permissionCode().equals(permission.getCode())
                && e.permissionLabel().equals(permission.getDisplayName())
                && e.resourceCode().equals(permission.getResourceType().getCode())
                && e.resourceLabel().equals(permission.getResourceType().getDisplayName())
                && e.actionCode().equals(permission.getAction().getCode())
                && e.actionLabel().equals(permission.getAction().getDisplayName()));
    }

    public record Entry(String resourceCode, String actionCode, String permissionCode,
            String resourceLabel, String actionLabel, String permissionLabel) {
        public Entry {
            if (!validPart(resourceCode) || !validPart(actionCode)
                    || !Objects.equals(resourceCode + "." + actionCode, permissionCode)
                    || permissionCode.length() > 120
                    || !validLabel(resourceLabel) || !validLabel(actionLabel) || !validLabel(permissionLabel))
                throw new IllegalArgumentException("Invalid capability manifest definition");
        }

        private String canonical() {
            return String.join("\t", resourceCode, actionCode, permissionCode,
                    resourceLabel, actionLabel, permissionLabel) + "\n";
        }
    }

    private static Entry entry(String code) {
        String[] parts = code.split("\\.", -1);
        if (parts.length != 2) throw new IllegalArgumentException("Invalid capability code");
        return new Entry(parts[0], parts[1], code, label(parts[0]), label(parts[1]),
                label(parts[0]) + " / " + label(parts[1]));
    }

    private static String label(String code) {
        String words = code.replace('-', ' ');
        return Character.toUpperCase(words.charAt(0)) + words.substring(1);
    }

    private static boolean validPart(String value) {
        return value != null && value.matches("[a-z0-9_-]{1,64}");
    }

    private static boolean validLabel(String value) {
        return value != null && !value.isBlank() && value.length() <= 120
                && value.chars().noneMatch(Character::isISOControl);
    }

    private static String calculateDigest() {
        if (ENTRIES.stream().map(Entry::permissionCode).distinct().count() != ENTRIES.size())
            throw new IllegalStateException("Duplicate manifest capability");
        // Code is the exact resource/action pair, so uniqueness covers both.
        var resources = new java.util.HashMap<String, String>();
        var actions = new java.util.HashMap<String, String>();
        for (Entry e : ENTRIES) {
            if (!resources.computeIfAbsent(e.resourceCode(), key -> e.resourceLabel()).equals(e.resourceLabel())
                    || !actions.computeIfAbsent(e.actionCode(), key -> e.actionLabel()).equals(e.actionLabel()))
                throw new IllegalStateException("Inconsistent manifest labels");
        }
        try {
            var digest = MessageDigest.getInstance("SHA-256");
            for (Entry e : ENTRIES) digest.update(e.canonical().getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest.digest());
        } catch (NoSuchAlgorithmException impossible) {
            throw new IllegalStateException("SHA-256 unavailable", impossible);
        }
    }
}
