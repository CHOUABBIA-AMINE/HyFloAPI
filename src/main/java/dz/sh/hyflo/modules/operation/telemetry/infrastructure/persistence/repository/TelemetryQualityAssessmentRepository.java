/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : TelemetryQualityAssessmentRepository
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Interface
 * @Layer       : Repository
 * @Module      : Modules / Operation / Telemetry
 * @Package     : dz.sh.hyflo.modules.operation.telemetry.infrastructure.persistence.repository
 *
 * @Description : Declares the module-owned repository for TelemetryQualityAssessment.
 */

package dz.sh.hyflo.modules.operation.telemetry.infrastructure.persistence.repository;

import dz.sh.hyflo.modules.operation.telemetry.domain.model.TelemetryQualityAssessment;
import org.springframework.data.repository.Repository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.domain.Pageable;
import jakarta.persistence.LockModeType;

public interface TelemetryQualityAssessmentRepository extends Repository<TelemetryQualityAssessment, Long> {
    TelemetryQualityAssessment save(TelemetryQualityAssessment assessment);
    java.util.List<TelemetryQualityAssessment> findByTelemetryReadingIdOrderById(long reading, Pageable page);
}
