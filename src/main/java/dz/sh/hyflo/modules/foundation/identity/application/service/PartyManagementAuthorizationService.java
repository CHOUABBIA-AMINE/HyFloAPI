/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : PartyManagementAuthorizationService
 * @CreatedOn   : 12-12-2026
 * @UpdatedOn   : 12-12-2026
 *
 * @Type        : Class
 * @Layer       : Application Service
 * @Module      : Modules / Foundation / Identity
 * @Package     : dz.sh.hyflo.modules.foundation.identity.application.service
 *
 * @Description : Checks live platform authority for Party operations.
 */

package dz.sh.hyflo.modules.foundation.identity.application.service;

import dz.sh.hyflo.modules.foundation.identity.application.service.SessionAuthenticationService.CurrentIdentity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(propagation = Propagation.MANDATORY)
public class PartyManagementAuthorizationService {
    private final PlatformAuthorizationService platform;

    public record Actor(long id, String name) {}

    public void read(CurrentIdentity principal) {
        platform.requireRead(principal, CapabilityManifest.PARTY_READ);
    }

    public Actor write(CurrentIdentity principal) {
        var actor = platform.requireWrite(principal, CapabilityManifest.PARTY_MANAGE);
        return new Actor(actor.getId(), actor.getUsername());
    }
}
