/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : TelemetryAuthorizationService
 * @CreatedOn   : 12-19-2026
 * @UpdatedOn   : 12-19-2026
 *
 * @Type        : Class
 * @Layer       : Service
 * @Module      : Modules / Foundation / Identity
 * @Package     : dz.sh.hyflo.modules.foundation.identity.application.service
 *
 * @Description : Enforces human telemetry capability and operating scope.
 */

package dz.sh.hyflo.modules.foundation.identity.application.service;

import dz.sh.hyflo.modules.foundation.identity.application.service.SessionAuthenticationService.CurrentIdentity;
import dz.sh.hyflo.modules.foundation.identity.domain.model.UserType;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(propagation = Propagation.MANDATORY)
public class TelemetryAuthorizationService {
    private final EffectiveAuthorizationService authorization;
    private final AuthenticationService authentication;
    private final UserAdministrationService users;
    private final OperatingScopeQueryService scopes;

    public record Actor(long id, String name, Long employeeId) {}
    public static boolean writePermission(String code) {
        return CapabilityManifest.TELEMETRY_CONFIGURE.equals(code) || CapabilityManifest.TELEMETRY_CAPTURE.equals(code)
                || CapabilityManifest.TELEMETRY_QUALIFY.equals(code);
    }
    static boolean permission(String code) {
        return CapabilityManifest.TELEMETRY_READ.equals(code) || writePermission(code);
    }
    private static AccessDeniedException denied() { return new AccessDeniedException("Access denied"); }

    public void scope(CurrentIdentity principal, long company, long system) {
        var selected = scopes.requireScope(principal, "pipeline-system:" + system, CapabilityManifest.NETWORK_READ);
        if (selected.companyId() != company || selected.pipelineSystemId() != system) throw denied();
    }
    public void read(CurrentIdentity principal, long company, long system, String capability) {
        if (!permission(capability)) throw denied();
        var profile = authentication.ownProfile(principal);
        if (!UserType.HUMAN_CODE.equals(profile.userTypeCode()) || profile.companyId() != company) throw denied();
        authorization.requireCompanyPermission(principal, company, capability);
        scope(principal, company, system);
    }
    public void points(CurrentIdentity principal, long company, long system) {
        var profile = authentication.ownProfile(principal);
        if (!UserType.HUMAN_CODE.equals(profile.userTypeCode()) || profile.companyId() != company) throw denied();
        if (authorization.ownPermissions(principal, company).permissionCodes().stream().noneMatch(TelemetryAuthorizationService::permission))
            throw denied();
        scope(principal, company, system);
    }
    public Actor write(CurrentIdentity principal, long company, long system, String capability) {
        var actor = users.requireTelemetryWriter(principal, company, capability);
        scope(principal, company, system);
        return actor;
    }
}
