/**
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 * @Name        : FacilityPhysicalConfigurationRepository
 * @CreatedOn   : 12-26-2026
 * @UpdatedOn   : 12-26-2026
 * @Type        : Interface
 * @Layer       : Repository
 * @Module      : Modules / Engineering / Assets
 * @Package     : dz.sh.hyflo.modules.engineering.assets.infrastructure.persistence.repository
 * @Description : Declares facility-scoped physical configuration root persistence.
 */
package dz.sh.hyflo.modules.engineering.assets.infrastructure.persistence.repository;

import dz.sh.hyflo.modules.engineering.assets.domain.model.FacilityPhysicalConfiguration;
import java.util.Optional;
import org.springframework.data.repository.Repository;

public interface FacilityPhysicalConfigurationRepository
        extends Repository<FacilityPhysicalConfiguration, Long> {

    // Authorize the Facility before lookup; writers must hold its lock before lookup.
    Optional<FacilityPhysicalConfiguration> findByFacilityId(long facilityId);

    FacilityPhysicalConfiguration save(FacilityPhysicalConfiguration configuration);

    // Flush the transaction's pending changes before reading the managed root version.
    void flush();
}
