/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : ReportDefinitionRevisionRepository
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Interface
 * @Layer       : Repository
 * @Module      : Modules / Operation / Reporting
 * @Package     : dz.sh.hyflo.modules.operation.reporting.infrastructure.persistence.repository
 *
 * @Description : Declares the module-owned repository for ReportDefinitionRevision.
 */

package dz.sh.hyflo.modules.operation.reporting.infrastructure.persistence.repository;

import dz.sh.hyflo.modules.operation.reporting.domain.model.ReportDefinitionRevision;
import org.springframework.data.repository.Repository;

public interface ReportDefinitionRevisionRepository extends Repository<ReportDefinitionRevision, Long> {
}
