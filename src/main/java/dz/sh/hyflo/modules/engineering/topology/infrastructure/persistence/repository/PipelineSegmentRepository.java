/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : PipelineSegmentRepository
 * @CreatedOn   : 11-28-2026
 * @UpdatedOn   : 11-28-2026
 *
 * @Type        : Interface
 * @Layer       : Repository
 * @Module      : Modules / Engineering / Topology
 * @Package     : dz.sh.hyflo.modules.engineering.topology.infrastructure.persistence.repository
 *
 * @Description : Declares the module-owned repository for PipelineSegment.
 */

package dz.sh.hyflo.modules.engineering.topology.infrastructure.persistence.repository;

import dz.sh.hyflo.modules.engineering.topology.domain.model.PipelineSegment;
import org.springframework.data.repository.Repository;

public interface PipelineSegmentRepository extends Repository<PipelineSegment, Long> {
    boolean existsById(Long id);
}
