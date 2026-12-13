/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : TopologyNodeRepository
 * @CreatedOn   : 11-28-2026
 * @UpdatedOn   : 11-28-2026
 *
 * @Type        : Interface
 * @Layer       : Repository
 * @Module      : Modules / Engineering / Topology
 * @Package     : dz.sh.hyflo.modules.engineering.topology.infrastructure.persistence.repository
 *
 * @Description : Declares the module-owned repository for TopologyNode.
 */

package dz.sh.hyflo.modules.engineering.topology.infrastructure.persistence.repository;

import dz.sh.hyflo.modules.engineering.topology.domain.model.TopologyNode;
import org.springframework.data.repository.Repository;

public interface TopologyNodeRepository extends Repository<TopologyNode, Long> {
    boolean existsById(Long id);

    java.util.Optional<TopologyNode> findById(Long id);

    TopologyNode save(TopologyNode row);

    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("""
            select x from TopologyNode x where x.id = :id
            """)
    java.util.Optional<TopologyNode> lockForManagement(long id);

    @org.springframework.data.jpa.repository.Query("""
            select x from TopologyNode x where exists (select c.id from TopologyConnection c where c.pipelineSystem.id = :parent
            and (c.fromTopologyNode = x or c.toTopologyNode = x))
            and x.id > :cursor order by x.id
            """)
    java.util.List<TopologyNode> managementPage(long parent, long cursor, org.springframework.data.domain.Pageable page);
}
