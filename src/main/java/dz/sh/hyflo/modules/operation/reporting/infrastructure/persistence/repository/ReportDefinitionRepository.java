/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : ReportDefinitionRepository
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Interface
 * @Layer       : Repository
 * @Module      : Modules / Operation / Reporting
 * @Package     : dz.sh.hyflo.modules.operation.reporting.infrastructure.persistence.repository
 *
 * @Description : Declares the module-owned repository for ReportDefinition.
 */

package dz.sh.hyflo.modules.operation.reporting.infrastructure.persistence.repository;

import dz.sh.hyflo.modules.operation.reporting.domain.model.ReportDefinition;
import org.springframework.data.repository.Repository;

public interface ReportDefinitionRepository extends Repository<ReportDefinition, Long> {
}
