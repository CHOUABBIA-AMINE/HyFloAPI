/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : PlanStatusRepository
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Interface
 * @Layer       : Repository
 * @Module      : Modules / Operation / Planning
 * @Package     : dz.sh.hyflo.modules.operation.planning.infrastructure.persistence.repository
 *
 * @Description : Declares the module-owned repository for PlanStatus.
 */

package dz.sh.hyflo.modules.operation.planning.infrastructure.persistence.repository;

import dz.sh.hyflo.modules.operation.planning.domain.model.PlanStatus;
import org.springframework.data.repository.Repository;

public interface PlanStatusRepository extends Repository<PlanStatus, Long> {
}
