/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : ValidationStatusRepository
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Interface
 * @Layer       : Repository
 * @Module      : Modules / Operation / Telemetry
 * @Package     : dz.sh.hyflo.modules.operation.telemetry.infrastructure.persistence.repository
 *
 * @Description : Declares the module-owned repository for ValidationStatus.
 */

package dz.sh.hyflo.modules.operation.telemetry.infrastructure.persistence.repository;

import dz.sh.hyflo.modules.operation.telemetry.domain.model.ValidationStatus;
import org.springframework.data.repository.Repository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.domain.Pageable;
import jakarta.persistence.LockModeType;

public interface ValidationStatusRepository extends Repository<ValidationStatus, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from ValidationStatus s where s.id=:id")
    java.util.Optional<ValidationStatus> lockSelected(long id);
    java.util.List<ValidationStatus> findByCodeInAndActiveTrueAndIdGreaterThanOrderById(java.util.Collection<String> codes, long after, Pageable page);
}
