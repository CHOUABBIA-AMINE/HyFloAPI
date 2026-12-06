/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : TopologyRevisionRepository
 * @CreatedOn   : 11-28-2026
 * @UpdatedOn   : 12-06-2026
 *
 * @Type        : Interface
 * @Layer       : Repository
 * @Module      : Modules / Engineering / Topology
 * @Package     : dz.sh.hyflo.modules.engineering.topology.infrastructure.persistence.repository
 *
 * @Description : Declares the module-owned repository for TopologyRevision.
 */

package dz.sh.hyflo.modules.engineering.topology.infrastructure.persistence.repository;

import dz.sh.hyflo.modules.engineering.topology.domain.model.TopologyRevision;
import java.time.Instant;
import java.util.Optional;
import org.springframework.data.repository.Repository;

public interface TopologyRevisionRepository extends Repository<TopologyRevision, Long> {
    Optional<TopologyRevision> findById(Long id);

    Optional<TopologyRevision> findFirstByPipelineSystem_IdAndPublishedAtLessThanEqualOrderByPublishedAtDescRevisionNumberDescIdDesc(
            long systemId, Instant now);
}
