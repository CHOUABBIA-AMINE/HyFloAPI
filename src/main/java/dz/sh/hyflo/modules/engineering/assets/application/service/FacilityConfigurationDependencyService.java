/**
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 * @Name        : FacilityConfigurationDependencyService
 * @CreatedOn   : 12-26-2026
 * @UpdatedOn   : 12-26-2026
 * @Type        : Class
 * @Layer       : Application
 * @Module      : Modules / Engineering / Assets
 * @Package     : dz.sh.hyflo.modules.engineering.assets.application.service
 * @Description : Protects current configuration members against installation removal.
 */
package dz.sh.hyflo.modules.engineering.assets.application.service;

import dz.sh.hyflo.modules.engineering.assets.infrastructure.persistence.repository.FacilityPhysicalConfigurationRevisionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(propagation = Propagation.MANDATORY)
public class FacilityConfigurationDependencyService {
    private final FacilityPhysicalConfigurationRevisionRepository revisions;

    /**
     * Caller must hold the Equipment and Facility locks, recheck authorization,
     * and invoke this guard before mutating the installation in the same transaction.
     * Historical membership does not block removal.
     */
    public void checkRemoval(long facilityId, long installationId) {
        if (facilityId <= 0 || installationId <= 0) {
            throw new IllegalArgumentException("Invalid installation reference");
        }
        if (revisions.existsCurrentInstallationMember(facilityId, installationId)) {
            throw new IllegalStateException("Installation configuration dependency conflict");
        }
    }
}
