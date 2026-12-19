/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : TelemetryReadingRepository
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Interface
 * @Layer       : Repository
 * @Module      : Modules / Operation / Telemetry
 * @Package     : dz.sh.hyflo.modules.operation.telemetry.infrastructure.persistence.repository
 *
 * @Description : Declares the module-owned repository for TelemetryReading.
 */

package dz.sh.hyflo.modules.operation.telemetry.infrastructure.persistence.repository;

import dz.sh.hyflo.modules.operation.telemetry.domain.model.TelemetryReading;
import org.springframework.data.repository.Repository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.domain.Pageable;
import jakarta.persistence.LockModeType;

public interface TelemetryReadingRepository extends Repository<TelemetryReading, Long> {
    TelemetryReading save(TelemetryReading reading);
    String MANUAL_SCOPE = " r.telemetryPointBinding.targetTypeCode='PIPELINE_SYSTEM' and r.telemetryPointBinding.topologyRevisionId is null and r.telemetryPointBinding.targetId=:system and r.telemetryPointBinding.dataSource.ownerOrganizationUnitId=:company and r.telemetryPointBinding.dataSource.externalSystemId is null and r.telemetryPointBinding.dataSource.readingSourceNature.code='MANUAL' and r.telemetryPointBinding.telemetryPoint.valueType='NUMERIC' and r.numericValue is not null and r.telemetryIngestionBatch is null and r.sourceTelemetryReading is null and r.recordedByActorId is not null";
    @Query("select r from TelemetryReading r where" + MANUAL_SCOPE + " and r.id=:id")
    java.util.Optional<TelemetryReading> selected(long id, long system, long company);
    @Query("select r from TelemetryReading r where" + MANUAL_SCOPE + " and r.id>:after and (:point is null or r.telemetryPointBinding.telemetryPoint.id=:point) order by r.id")
    java.util.List<TelemetryReading> observations(long system, long company, long after, Long point, Pageable page);
    @Query("select r from TelemetryReading r where r.telemetryPointBinding.id=:binding and r.correlationId=:submission order by r.id")
    java.util.List<TelemetryReading> replay(long binding, String submission, Pageable page);
}
