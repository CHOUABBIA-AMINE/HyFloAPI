/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : MapConfigurationAuthorizationService
 * @CreatedOn   : 12-10-2026
 * @UpdatedOn   : 12-10-2026
 *
 * @Type        : Class
 * @Layer       : Application Service
 * @Module      : Modules / Foundation / Identity
 * @Package     : dz.sh.hyflo.modules.foundation.identity.application.service
 *
 * @Description : Provides live operation-specific authorization and scalar audit attribution.
 */

package dz.sh.hyflo.modules.foundation.identity.application.service;

import static dz.sh.hyflo.modules.foundation.identity.application.service.PlatformAuthorizationService.FACILITY_CLASSIFICATION_CONFIGURE;
import static dz.sh.hyflo.modules.foundation.identity.application.service.PlatformAuthorizationService.FACILITY_CLASSIFICATION_READ;
import static dz.sh.hyflo.modules.foundation.identity.application.service.PlatformAuthorizationService.MAP_PLACE_CONFIGURE;
import static dz.sh.hyflo.modules.foundation.identity.application.service.PlatformAuthorizationService.MAP_PLACE_READ;

import dz.sh.hyflo.modules.foundation.identity.application.service.SessionAuthenticationService.CurrentIdentity;
import dz.sh.hyflo.modules.foundation.identity.domain.model.UserType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MapConfigurationAuthorizationService {
    private final PlatformAuthorizationService platform;
    private final AuthenticationService authentication;

    public MapConfigurationAuthorizationService(PlatformAuthorizationService platform, AuthenticationService authentication) {
        this.platform = platform;
        this.authentication = authentication;
    }

    @Transactional(propagation = Propagation.MANDATORY, readOnly = true)
    public void requireRead(CurrentIdentity principal, String permission) {
        if (!FACILITY_CLASSIFICATION_READ.equals(permission) && !MAP_PLACE_READ.equals(permission)) {
            throw new AccessDeniedException("Access denied");
        }
        platform.requireRead(principal, permission);
        if (!UserType.HUMAN_CODE.equals(authentication.ownProfile(principal).userTypeCode())) {
            throw new AccessDeniedException("Access denied");
        }
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public Actor requireWrite(CurrentIdentity principal, String permission) {
        if (!FACILITY_CLASSIFICATION_CONFIGURE.equals(permission) && !MAP_PLACE_CONFIGURE.equals(permission)) {
            throw new AccessDeniedException("Access denied");
        }
        var actor = platform.requireWrite(principal, permission);
        return new Actor(actor.getId(), actor.getUsername());
    }

    public record Actor(long id, String username) {}
}
