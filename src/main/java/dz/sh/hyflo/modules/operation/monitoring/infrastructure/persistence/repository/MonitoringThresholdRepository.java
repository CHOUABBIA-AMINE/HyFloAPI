/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : MonitoringThresholdRepository
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Interface
 * @Layer       : Repository
 * @Module      : Modules / Operation / Monitoring
 * @Package     : dz.sh.hyflo.modules.operation.monitoring.infrastructure.persistence.repository
 *
 * @Description : Declares the module-owned repository for MonitoringThreshold.
 */

package dz.sh.hyflo.modules.operation.monitoring.infrastructure.persistence.repository;

import dz.sh.hyflo.modules.operation.monitoring.domain.model.MonitoringThreshold;
import org.springframework.data.repository.Repository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.Lock;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Pageable;
import java.util.List;
import java.util.Optional;
import java.time.Instant;

public interface MonitoringThresholdRepository extends Repository<MonitoringThreshold, Long> {
    MonitoringThreshold save(MonitoringThreshold threshold);
    List<MonitoringThreshold> findByMonitoringRuleIdOrderByRevisionNumberDesc(long rule, Pageable page);
    List<MonitoringThreshold> findByMonitoringRuleIdAndIdGreaterThanOrderById(long rule,long after,Pageable page);
    @Query("select t from MonitoringThreshold t where t.monitoringRule.id=:rule and t.validFrom<=:at and (t.validTo is null or t.validTo>:at) order by t.id")
    List<MonitoringThreshold> effective(long rule,Instant at,Pageable page);
}
