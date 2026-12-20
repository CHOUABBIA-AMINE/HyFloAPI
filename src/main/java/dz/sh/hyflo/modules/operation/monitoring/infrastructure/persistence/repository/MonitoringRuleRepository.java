/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : MonitoringRuleRepository
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Interface
 * @Layer       : Repository
 * @Module      : Modules / Operation / Monitoring
 * @Package     : dz.sh.hyflo.modules.operation.monitoring.infrastructure.persistence.repository
 *
 * @Description : Declares the module-owned repository for MonitoringRule.
 */

package dz.sh.hyflo.modules.operation.monitoring.infrastructure.persistence.repository;

import dz.sh.hyflo.modules.operation.monitoring.domain.model.MonitoringRule;
import org.springframework.data.repository.Repository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.Lock;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Pageable;
import java.util.List;
import java.util.Optional;
import java.time.Instant;

public interface MonitoringRuleRepository extends Repository<MonitoringRule, Long> {
    MonitoringRule save(MonitoringRule rule);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select r from MonitoringRule r where r.id=:id and r.ownerCompanyId=:company and r.targetId=:system and r.targetTypeCode='PIPELINE_SYSTEM' and r.telemetryPointBindingId is not null")
    Optional<MonitoringRule> lockScoped(long id,long company,long system);
    @Query("select r from MonitoringRule r where r.id=:id and r.ownerCompanyId=:company and r.targetId=:system and r.targetTypeCode='PIPELINE_SYSTEM' and r.telemetryPointBindingId is not null")
    Optional<MonitoringRule> findScoped(long id,long company,long system);
    @Query("select r from MonitoringRule r where r.ownerCompanyId=:company and r.targetId=:system and r.targetTypeCode='PIPELINE_SYSTEM' and r.telemetryPointBindingId is not null and r.id>:after order by r.id")
    List<MonitoringRule> scoped(long company,long system,long after,Pageable page);
}
