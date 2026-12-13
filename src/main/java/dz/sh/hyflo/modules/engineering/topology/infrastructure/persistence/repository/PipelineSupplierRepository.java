/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : PipelineSupplierRepository
 * @CreatedOn   : 11-28-2026
 * @UpdatedOn   : 11-28-2026
 *
 * @Type        : Interface
 * @Layer       : Repository
 * @Module      : Modules / Engineering / Topology
 * @Package     : dz.sh.hyflo.modules.engineering.topology.infrastructure.persistence.repository
 *
 * @Description : Declares the module-owned repository for PipelineSupplier.
 */

package dz.sh.hyflo.modules.engineering.topology.infrastructure.persistence.repository;

import dz.sh.hyflo.modules.engineering.topology.domain.model.PipelineSupplier;
import org.springframework.data.repository.Repository;

public interface PipelineSupplierRepository extends Repository<PipelineSupplier, Long> {

    java.util.Optional<PipelineSupplier> findById(Long id);

    PipelineSupplier save(PipelineSupplier row);

    @org.springframework.data.jpa.repository.Query("""
            select x from PipelineSupplier x where x.pipeline.id = :parent
            and x.id > :cursor order by x.id
            """)
    java.util.List<PipelineSupplier> managementPage(long parent, long cursor, org.springframework.data.domain.Pageable page);
}
