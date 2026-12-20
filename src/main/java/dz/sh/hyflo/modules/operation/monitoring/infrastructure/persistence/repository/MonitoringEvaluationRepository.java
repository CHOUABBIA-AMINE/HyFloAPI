/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : MonitoringEvaluationRepository
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Interface
 * @Layer       : Repository
 * @Module      : Modules / Operation / Monitoring
 * @Package     : dz.sh.hyflo.modules.operation.monitoring.infrastructure.persistence.repository
 *
 * @Description : Declares the module-owned repository for MonitoringEvaluation.
 */

package dz.sh.hyflo.modules.operation.monitoring.infrastructure.persistence.repository;

import dz.sh.hyflo.modules.operation.monitoring.domain.model.MonitoringEvaluation;
import org.springframework.data.repository.Repository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.Lock;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Pageable;
import java.util.List;
import java.util.Optional;
import java.time.Instant;

public interface MonitoringEvaluationRepository extends Repository<MonitoringEvaluation, Long> {
    MonitoringEvaluation save(MonitoringEvaluation evaluation);
    @Query("select e from MonitoringEvaluation e where e.monitoringThreshold.monitoringRule.id=:rule and e.trustedTelemetryReadingId=:trusted and e.planRevisionId is null order by e.id")
    List<MonitoringEvaluation> replay(long rule,long trusted,Pageable page);
}
