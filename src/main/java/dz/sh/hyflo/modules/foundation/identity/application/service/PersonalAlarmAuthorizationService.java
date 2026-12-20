/**
 * @Project : HyFloAPI
 * @Product : Hydrocarbon Flow Management Platform
 * @Author : OpenAI Codex
 * @Owner : SONATRACH / TRC : Digitalization Initiative
 * @Name : PersonalAlarmAuthorizationService
 * @CreatedOn : 12-20-2026
 * @UpdatedOn : 12-20-2026
 *
 * @Type        : Class
 * @Layer       : Service
 * @Module      : Modules / Foundation / Identity
 * @Package     : dz.sh.hyflo.modules.foundation.identity.application.service
 *
 * @Description : R11 personal alarm authorization service contract.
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
public class PersonalAlarmAuthorizationService {
    private final EffectiveAuthorizationService authorization;
    private final AuthenticationService authentication;
    private final OperatingScopeQueryService scopes;
    private final UserAdministrationService users;
    public record Actor(long id,String name) {}
    private static AccessDeniedException denied() { return new AccessDeniedException("Access denied"); }
    public void read(CurrentIdentity principal,long company,long system) {
        var profile=authentication.ownProfile(principal);
        if (!UserType.HUMAN_CODE.equals(profile.userTypeCode()) || profile.companyId()!=company) throw denied();
        authorization.requireCompanyPermission(principal,company,CapabilityManifest.ALARM_READ);
        authorization.requireCompanyPermission(principal,company,CapabilityManifest.TELEMETRY_READ);
        var scope=scopes.requireScope(principal,"pipeline-system:"+system,CapabilityManifest.NETWORK_READ);
        if (scope.companyId()!=company || scope.pipelineSystemId()!=system) throw denied();
    }
    public boolean canAcknowledge(CurrentIdentity principal,long company,long system) {
        read(principal,company,system);
        return authorization.ownPermissions(principal,company).permissionCodes().contains(CapabilityManifest.ALARM_ACKNOWLEDGE);
    }
    public Actor write(CurrentIdentity principal,long company,long system) {
        var actor=users.requireAlarmAcknowledger(principal,company);
        read(principal,company,system);
        return actor;
    }
}
