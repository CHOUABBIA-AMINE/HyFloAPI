/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : FacilityRepository
 * @CreatedOn   : 11-28-2026
 * @UpdatedOn   : 12-06-2026
 *
 * @Type        : Interface
 * @Layer       : Repository
 * @Module      : Modules / Engineering / Assets
 * @Package     : dz.sh.hyflo.modules.engineering.assets.infrastructure.persistence.repository
 *
 * @Description : Declares the module-owned repository for Facility.
 */

package dz.sh.hyflo.modules.engineering.assets.infrastructure.persistence.repository;

import java.time.LocalDate;
import java.util.List;

import dz.sh.hyflo.modules.engineering.assets.domain.model.Facility;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

public interface FacilityRepository extends Repository<Facility, Long> {
    boolean existsById(Long id);

    @Query("""
            select f.id as id, f.ownerOrganizationUnitId as ownerId, f.facilityType.code as typeCode,
                   f.retirementDate as retirementDate, f.decommissioningDate as decommissioningDate
            from Facility f
            where f.id in :ids
            """)
    List<InventoryFacility> findInventoryReferences(@Param("ids") List<Long> ids);

    interface InventoryFacility {
        Long getId();
        Long getOwnerId();
        String getTypeCode();
        LocalDate getRetirementDate();
        LocalDate getDecommissioningDate();
    }
}
