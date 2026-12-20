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
}
