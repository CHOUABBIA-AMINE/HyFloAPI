/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : TelemetryPointBindingRepository
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Interface
 * @Layer       : Repository
 * @Module      : Modules / Operation / Telemetry
 * @Package     : dz.sh.hyflo.modules.operation.telemetry.infrastructure.persistence.repository
 *
 * @Description : Declares the module-owned repository for TelemetryPointBinding.
 */

package dz.sh.hyflo.modules.operation.telemetry.infrastructure.persistence.repository;

import dz.sh.hyflo.modules.operation.telemetry.domain.model.TelemetryPointBinding;
import org.springframework.data.repository.Repository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.domain.Pageable;
import jakarta.persistence.LockModeType;

public interface TelemetryPointBindingRepository extends Repository<TelemetryPointBinding, Long> {
    TelemetryPointBinding save(TelemetryPointBinding binding);
    @Query("select b from TelemetryPointBinding b where b.telemetryPoint.id=:point and b.id=:id and b.targetTypeCode='PIPELINE_SYSTEM' and b.topologyRevisionId is null and b.targetId=:system and b.dataSource.ownerOrganizationUnitId=:company and b.dataSource.externalSystemId is null and b.dataSource.readingSourceNature.code='MANUAL' and b.telemetryPoint.valueType='NUMERIC'")
    java.util.Optional<TelemetryPointBinding> selected(long point, long id, long system, long company);
    @Query("select b from TelemetryPointBinding b where b.telemetryPoint.id=:point and b.effectiveFrom<=:at and (b.effectiveTo is null or b.effectiveTo>:at) order by b.id")
    java.util.List<TelemetryPointBinding> effective(long point, java.time.Instant at, Pageable page);
    @Query("select b from TelemetryPointBinding b where b.targetTypeCode='PIPELINE_SYSTEM' and b.topologyRevisionId is null and b.targetId=:system and b.dataSource.ownerOrganizationUnitId=:company and b.dataSource.externalSystemId is null and b.dataSource.readingSourceNature.code='MANUAL' and b.telemetryPoint.valueType='NUMERIC' and b.effectiveFrom<=:at and (b.effectiveTo is null or b.effectiveTo>:at) and b.telemetryPoint.id>:after order by b.telemetryPoint.id,b.id")
    java.util.List<TelemetryPointBinding> currentPoints(long system, long company, java.time.Instant at, long after, Pageable page);
    @Query("select count(b) from TelemetryPointBinding b where b.telemetryPoint.id=:point and b.targetTypeCode='PIPELINE_SYSTEM' and b.topologyRevisionId is null and b.targetId=:system and b.dataSource.ownerOrganizationUnitId=:company and b.dataSource.externalSystemId is null and b.dataSource.readingSourceNature.code='MANUAL' and b.telemetryPoint.valueType='NUMERIC'")
    long admittedPoint(long point, long system, long company);
}
