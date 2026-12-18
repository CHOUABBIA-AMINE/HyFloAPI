/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : TopologyReachPlacementRepository
 * @CreatedOn   : 12-18-2026
 * @UpdatedOn   : 12-18-2026
 *
 * @Type        : Interface
 * @Layer       : Repository
 * @Module      : Modules / Engineering / Topology
 * @Package     : dz.sh.hyflo.modules.engineering.topology.infrastructure.persistence.repository
 *
 * @Description : Reads admitted placement versions.
 */

package dz.sh.hyflo.modules.engineering.topology.infrastructure.persistence.repository;

import dz.sh.hyflo.modules.engineering.topology.domain.model.TopologyReachPlacement;
import java.util.List;
import java.util.Set;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

public interface TopologyReachPlacementRepository extends Repository<TopologyReachPlacement, Long> {
    // Never fall back to older measurements if the newest binding is invalid.
    @Query("""
            select r from TopologyReachPlacement r
            join fetch r.topologyConnection c
            join fetch c.pipelineSegment s
            join fetch s.pipeline p
            join fetch c.fromTopologyNode
            join fetch c.toTopologyNode
            where c.id in :ids and r.companyId = :company
              and c.pipelineSystem.id = :system and p.pipelineSystem.id = :system
              and p.ownerOrganizationUnitId in :owners
              and r.sourceVersion = (select max(v.sourceVersion) from TopologyReachPlacement v
                                     where v.topologyConnection = c)
            order by c.id
            """)
    List<TopologyReachPlacement> current(@Param("company") long company, @Param("system") long system,
            @Param("owners") Set<Long> owners, @Param("ids") Set<Long> ids);
}
