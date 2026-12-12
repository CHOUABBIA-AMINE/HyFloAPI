/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : FacilityManagementAuthorizationService
 * @CreatedOn   : 12-12-2026
 * @UpdatedOn   : 12-12-2026
 *
 * @Type        : Class
 * @Layer       : Application Service
 * @Module      : Modules / Foundation / Identity
 * @Package     : dz.sh.hyflo.modules.foundation.identity.application.service
 *
 * @Description : Checks live company-wide facility access.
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
public class FacilityManagementAuthorizationService {
    private final EffectiveAuthorizationService company;
    private final AuthenticationService authentication;
    private final UserAdministrationService users;

    public record Actor(long id, String name) {}

    public void read(CurrentIdentity principal, long companyId) {
        var profile = authentication.ownProfile(principal);
        if (!UserType.HUMAN_CODE.equals(profile.userTypeCode()) || profile.companyId() != companyId)
            throw new AccessDeniedException("Access denied");
        company.requireCompanyPermission(principal, companyId, CapabilityManifest.FACILITY_READ);
    }

    public Actor write(CurrentIdentity principal, long companyId) {
        return users.requireFacilityManager(principal, companyId);
    }
}
