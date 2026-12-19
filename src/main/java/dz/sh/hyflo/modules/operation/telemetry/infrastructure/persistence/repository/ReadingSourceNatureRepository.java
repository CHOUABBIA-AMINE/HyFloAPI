/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : ReadingSourceNatureRepository
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Interface
 * @Layer       : Repository
 * @Module      : Modules / Operation / Telemetry
 * @Package     : dz.sh.hyflo.modules.operation.telemetry.infrastructure.persistence.repository
 *
 * @Description : Declares the module-owned repository for ReadingSourceNature.
 */

package dz.sh.hyflo.modules.operation.telemetry.infrastructure.persistence.repository;

import dz.sh.hyflo.modules.operation.telemetry.domain.model.ReadingSourceNature;
import org.springframework.data.repository.Repository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.domain.Pageable;
import jakarta.persistence.LockModeType;

public interface ReadingSourceNatureRepository extends Repository<ReadingSourceNature, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select n from ReadingSourceNature n where n.id=:id")
    java.util.Optional<ReadingSourceNature> lockSelected(long id);
    java.util.List<ReadingSourceNature> findByCodeAndActiveTrueAndIdGreaterThanOrderById(String code, long after, Pageable page);
}
