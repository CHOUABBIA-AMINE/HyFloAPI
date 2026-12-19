/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : TrustedTelemetryReadingRepository
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Interface
 * @Layer       : Repository
 * @Module      : Modules / Operation / Telemetry
 * @Package     : dz.sh.hyflo.modules.operation.telemetry.infrastructure.persistence.repository
 *
 * @Description : Declares the module-owned repository for TrustedTelemetryReading.
 */

package dz.sh.hyflo.modules.operation.telemetry.infrastructure.persistence.repository;

import dz.sh.hyflo.modules.operation.telemetry.domain.model.TrustedTelemetryReading;
import java.util.Optional;
import org.springframework.data.repository.Repository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.domain.Pageable;
import jakarta.persistence.LockModeType;

public interface TrustedTelemetryReadingRepository extends Repository<TrustedTelemetryReading, Long> {
    Optional<TrustedTelemetryReading> findById(Long id);
    TrustedTelemetryReading save(TrustedTelemetryReading reading);
    java.util.List<TrustedTelemetryReading> findByTelemetryReadingIdOrderById(long reading, Pageable page);
}
