/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : PipelineSystemFacilityRepository
 * @CreatedOn   : 11-28-2026
 * @UpdatedOn   : 12-06-2026
 *
 * @Type        : Interface
 * @Layer       : Repository
 * @Module      : Modules / Engineering / Topology
 * @Package     : dz.sh.hyflo.modules.engineering.topology.infrastructure.persistence.repository
 *
 * @Description : Declares the module-owned repository for PipelineSystemFacility.
 */

package dz.sh.hyflo.modules.engineering.topology.infrastructure.persistence.repository;

import java.util.List;

import dz.sh.hyflo.modules.engineering.topology.domain.model.PipelineSystemFacility;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

public interface PipelineSystemFacilityRepository extends Repository<PipelineSystemFacility, Long> {
    @Query("select link.facilityId from PipelineSystemFacility link where link.pipelineSystem.id = :systemId")
    List<Long> findFacilityIds(@Param("systemId") long systemId);

    @Query("select distinct link.facilityId from PipelineSystemFacility link where link.pipelineSystem.id in :systemIds")
    List<Long> findFacilityIdsForSystems(@Param("systemIds") List<Long> systemIds);

    @Query("select distinct link.pipelineSystem.id as systemId, link.facilityId as facilityId "
            + "from PipelineSystemFacility link where link.pipelineSystem.id in :systemIds")
    List<SystemFacilityMembership> findSystemFacilityMembership(@Param("systemIds") List<Long> systemIds);

    interface SystemFacilityMembership {
        Long getSystemId();
        Long getFacilityId();
    }

    java.util.Optional<PipelineSystemFacility> findById(Long id);

    PipelineSystemFacility save(PipelineSystemFacility row);

    @org.springframework.data.jpa.repository.Query("""
            select x from PipelineSystemFacility x where x.pipelineSystem.id = :parent
            and x.id > :cursor order by x.id
            """)
    java.util.List<PipelineSystemFacility> managementPage(long parent, long cursor, org.springframework.data.domain.Pageable page);

    /** Facility-oriented cursor: recorded links only, not inferred operational scope. */
    @Query("""
            select x from PipelineSystemFacility x where x.facilityId = :facilityId
            and x.id > :cursor order by x.id
            """)
    java.util.List<PipelineSystemFacility> facilityManagementPage(
            @Param("facilityId") long facilityId, @Param("cursor") long cursor,
            org.springframework.data.domain.Pageable page);

    void delete(PipelineSystemFacility link);
}
