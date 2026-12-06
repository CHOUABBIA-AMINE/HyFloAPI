/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : PipelineRepository
 * @CreatedOn   : 11-28-2026
 * @UpdatedOn   : 12-06-2026
 *
 * @Type        : Interface
 * @Layer       : Repository
 * @Module      : Modules / Engineering / Topology
 * @Package     : dz.sh.hyflo.modules.engineering.topology.infrastructure.persistence.repository
 *
 * @Description : Declares the module-owned repository for Pipeline.
 */

package dz.sh.hyflo.modules.engineering.topology.infrastructure.persistence.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import dz.sh.hyflo.modules.engineering.topology.domain.model.Pipeline;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

public interface PipelineRepository extends Repository<Pipeline, Long> {
    boolean existsById(Long id);

    @Query("""
            select distinct p.id as id, p.departureFacilityId as departureId, p.arrivalFacilityId as arrivalId
            from Pipeline p
            where p.pipelineSystem.id = :systemId and p.ownerOrganizationUnitId in :owners
              and (p.retirementDate is null or p.retirementDate > :date)
              and (p.decommissioningDate is null or p.decommissioningDate > :date)
            """)
    List<InventoryPipeline> findCurrentInventory(@Param("systemId") long systemId,
            @Param("owners") Set<Long> owners, @Param("date") LocalDate date);

    interface InventoryPipeline {
        Long getId();
        Long getDepartureId();
        Long getArrivalId();
    }
}
