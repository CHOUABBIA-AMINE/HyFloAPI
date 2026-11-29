/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : ReportParameterValueRepository
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Interface
 * @Layer       : Repository
 * @Module      : Modules / Operation / Reporting
 * @Package     : dz.sh.hyflo.modules.operation.reporting.infrastructure.persistence.repository
 *
 * @Description : Declares the module-owned repository for ReportParameterValue.
 */

package dz.sh.hyflo.modules.operation.reporting.infrastructure.persistence.repository;

import dz.sh.hyflo.modules.operation.reporting.domain.model.ReportParameterValue;
import org.springframework.data.repository.Repository;

public interface ReportParameterValueRepository extends Repository<ReportParameterValue, Long> {
}
