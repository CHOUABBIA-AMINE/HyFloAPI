/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : FacilityPartyRepository
 * @CreatedOn   : 11-28-2026
 * @UpdatedOn   : 11-28-2026
 *
 * @Type        : Interface
 * @Layer       : Repository
 * @Module      : Modules / Engineering / Assets
 * @Package     : dz.sh.hyflo.modules.engineering.assets.infrastructure.persistence.repository
 *
 * @Description : Declares the module-owned repository for FacilityParty.
 */

package dz.sh.hyflo.modules.engineering.assets.infrastructure.persistence.repository;

import dz.sh.hyflo.modules.engineering.assets.domain.model.FacilityParty;
import org.springframework.data.repository.Repository;

public interface FacilityPartyRepository extends Repository<FacilityParty, Long> {

    FacilityParty save(FacilityParty link);
    void delete(FacilityParty link);
    java.util.List<FacilityParty> findByFacilityIdAndIdGreaterThanOrderById(long facilityId, long afterId,
            org.springframework.data.domain.Pageable page);

    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    java.util.Optional<FacilityParty> findByFacilityIdAndId(long facilityId, long id);
}
