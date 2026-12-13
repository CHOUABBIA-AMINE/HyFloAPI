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
import java.util.List;
import java.util.Set;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.repository.Repository;

public interface TopologyRevisionRepository extends Repository<TopologyRevision, Long> {
    Optional<TopologyRevision> findById(Long id);

    Optional<TopologyRevision> findFirstByPipelineSystem_IdAndPublishedAtLessThanEqualOrderByPublishedAtDescRevisionNumberDescIdDesc(
            long systemId, Instant now);

    @Query("""
            select r.pipelineSystem.id as systemId, r.id as id, r.revisionNumber as revisionNumber,
                r.publishedAt as publishedAt
            from TopologyRevision r
            where r.pipelineSystem.id in :systemIds and r.publishedAt <= :now
              and not exists (select n.id from TopologyRevision n
                where n.pipelineSystem.id = r.pipelineSystem.id and n.publishedAt <= :now
                  and (n.publishedAt > r.publishedAt
                    or (n.publishedAt = r.publishedAt and n.revisionNumber > r.revisionNumber)
                    or (n.publishedAt = r.publishedAt and n.revisionNumber = r.revisionNumber and n.id > r.id)))
            """)
    List<PublishedRevision> findLatestPublishedForSystems(@Param("systemIds") Set<Long> systemIds,
            @Param("now") Instant now);

    interface PublishedRevision {
        Long getSystemId();
        Long getId();
        int getRevisionNumber();
        Instant getPublishedAt();
    }

    boolean existsByPipelineSystemId(long systemId);
}
