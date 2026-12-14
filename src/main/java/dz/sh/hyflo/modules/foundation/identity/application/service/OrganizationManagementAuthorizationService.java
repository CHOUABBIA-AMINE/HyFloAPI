/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : OrganizationManagementAuthorizationService
 * @CreatedOn   : 12-11-2026
 * @UpdatedOn   : 12-11-2026
 *
 * @Type        : Class
 * @Layer       : Application Service
 * @Module      : Modules / Foundation / Identity
 * @Package     : dz.sh.hyflo.modules.foundation.identity.application.service
 *
 * @Description : Authorizes Organization use cases using live scalar Identity contracts.
 */

package dz.sh.hyflo.modules.foundation.identity.application.service;

import dz.sh.hyflo.modules.foundation.identity.application.service.SessionAuthenticationService.CurrentIdentity;
import dz.sh.hyflo.modules.foundation.identity.domain.model.UserType;
import dz.sh.hyflo.modules.foundation.identity.infrastructure.persistence.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(propagation = Propagation.MANDATORY)
public class OrganizationManagementAuthorizationService {
    private final EffectiveAuthorizationService company;
    private final AuthenticationService authentication;
    private final PlatformAuthorizationService platform;
    private final UserAdministrationService users;
    private final UserRepository accounts;

    public record Actor(long id, String name) {}

    public void readCompany(CurrentIdentity principal, long companyId) {
        requireHuman(principal, companyId, CapabilityManifest.ORGANIZATION_READ);
    }

    public void readPersonalDetails(CurrentIdentity principal, long companyId) {
        requireHuman(principal, companyId, CapabilityManifest.ORGANIZATION_MANAGE);
    }

    private void requireHuman(CurrentIdentity principal, long companyId, String permission) {
        if (!UserType.HUMAN_CODE.equals(authentication.ownProfile(principal).userTypeCode())) {
            throw new AccessDeniedException("Access denied");
        }
        company.requireCompanyPermission(principal, companyId, permission);
    }

    public Actor writeCompany(CurrentIdentity principal, long companyId) {
        return users.requireOrganizationManager(principal, companyId);
    }

    public void readPositions(CurrentIdentity principal) {
        platform.requireRead(principal, CapabilityManifest.POSITION_READ);
    }

    public Actor writePositions(CurrentIdentity principal) {
        var actor = platform.requireWrite(principal, CapabilityManifest.POSITION_MANAGE);
        return new Actor(actor.getId(), actor.getUsername());
    }

    public boolean isLinked(long lockedEmployeeId) {
        return accounts.countLinkedEmployee(lockedEmployeeId) > 0;
    }
}
