/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : MonitoringAlertCandidateRepository
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Interface
 * @Layer       : Repository
 * @Module      : Modules / Operation / Monitoring
 * @Package     : dz.sh.hyflo.modules.operation.monitoring.infrastructure.persistence.repository
 *
 * @Description : Declares the module-owned repository for MonitoringAlertCandidate.
 */

package dz.sh.hyflo.modules.operation.monitoring.infrastructure.persistence.repository;

import dz.sh.hyflo.modules.operation.monitoring.domain.model.MonitoringAlertCandidate;
import org.springframework.data.repository.Repository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.Lock;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Pageable;
import java.util.List;
import java.util.Optional;
import java.time.Instant;

public interface MonitoringAlertCandidateRepository extends Repository<MonitoringAlertCandidate, Long> {
    MonitoringAlertCandidate save(MonitoringAlertCandidate candidate);
    List<MonitoringAlertCandidate> findByMonitoringEvaluationIdOrderById(long evaluation,Pageable page);

    @Query("""
            select c from MonitoringAlertCandidate c
            join c.monitoringEvaluation e join e.monitoringThreshold t join t.monitoringRule r
            where r.ownerCompanyId=:company and r.targetId=:system and r.targetTypeCode='PIPELINE_SYSTEM'
              and r.telemetryPointBindingId is not null and c.candidateCode like 'R10.%' and c.id>:after
            order by c.id
            """)
    List<MonitoringAlertCandidate> scopedAlarmCandidates(long company,long system,long after,Pageable page);
    @Query("""
            select c from MonitoringAlertCandidate c
            join c.monitoringEvaluation e join e.monitoringThreshold t join t.monitoringRule r
            where r.ownerCompanyId=:company and r.targetId=:system and r.targetTypeCode='PIPELINE_SYSTEM'
              and r.telemetryPointBindingId is not null and c.candidateCode like 'R10.%' and c.id=:id
            """)
    Optional<MonitoringAlertCandidate> scopedAlarmCandidate(long company,long system,long id);

}
