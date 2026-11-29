/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : ReportRunRepository
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Interface
 * @Layer       : Repository
 * @Module      : Modules / Operation / Reporting
 * @Package     : dz.sh.hyflo.modules.operation.reporting.infrastructure.persistence.repository
 *
 * @Description : Declares the module-owned repository for ReportRun.
 */

package dz.sh.hyflo.modules.operation.reporting.infrastructure.persistence.repository;

import dz.sh.hyflo.modules.operation.reporting.domain.model.ReportRun;
import org.springframework.data.repository.Repository;

public interface ReportRunRepository extends Repository<ReportRun, Long> {
}
