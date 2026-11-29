/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : MonitoringOutcomeRepository
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Interface
 * @Layer       : Repository
 * @Module      : Modules / Operation / Monitoring
 * @Package     : dz.sh.hyflo.modules.operation.monitoring.infrastructure.persistence.repository
 *
 * @Description : Declares the module-owned repository for MonitoringOutcome.
 */

package dz.sh.hyflo.modules.operation.monitoring.infrastructure.persistence.repository;

import dz.sh.hyflo.modules.operation.monitoring.domain.model.MonitoringOutcome;
import org.springframework.data.repository.Repository;

public interface MonitoringOutcomeRepository extends Repository<MonitoringOutcome, Long> {
}
