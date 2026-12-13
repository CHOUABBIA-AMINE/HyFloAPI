/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : OperationalStatusRepository
 * @CreatedOn   : 11-28-2026
 * @UpdatedOn   : 11-28-2026
 *
 * @Type        : Interface
 * @Layer       : Repository
 * @Module      : Modules / Engineering / Topology
 * @Package     : dz.sh.hyflo.modules.engineering.topology.infrastructure.persistence.repository
 *
 * @Description : Declares the module-owned repository for OperationalStatus.
 */

package dz.sh.hyflo.modules.engineering.topology.infrastructure.persistence.repository;

import dz.sh.hyflo.modules.engineering.topology.domain.model.OperationalStatus;
import org.springframework.data.repository.Repository;

public interface OperationalStatusRepository extends Repository<OperationalStatus, Long> {

    java.util.Optional<OperationalStatus> findById(Long id);

    java.util.List<OperationalStatus> findByActiveTrueAndIdGreaterThanOrderById(long after, org.springframework.data.domain.Pageable page);

    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("""
            select x from OperationalStatus x where x.id = :id
            """)
    java.util.Optional<OperationalStatus> lockForManagement(long id);
}
