/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : PipelineTypeRepository
 * @CreatedOn   : 11-28-2026
 * @UpdatedOn   : 11-28-2026
 *
 * @Type        : Interface
 * @Layer       : Repository
 * @Module      : Modules / Engineering / Topology
 * @Package     : dz.sh.hyflo.modules.engineering.topology.infrastructure.persistence.repository
 *
 * @Description : Declares the module-owned repository for PipelineType.
 */

package dz.sh.hyflo.modules.engineering.topology.infrastructure.persistence.repository;

import dz.sh.hyflo.modules.engineering.topology.domain.model.PipelineType;
import org.springframework.data.repository.Repository;

public interface PipelineTypeRepository extends Repository<PipelineType, Long> {

    java.util.Optional<PipelineType> findById(Long id);

    java.util.List<PipelineType> findByActiveTrueAndIdGreaterThanOrderById(long after, org.springframework.data.domain.Pageable page);

    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("""
            select x from PipelineType x where x.id = :id
            """)
    java.util.Optional<PipelineType> lockForManagement(long id);
}
