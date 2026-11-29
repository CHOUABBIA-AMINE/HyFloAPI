/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : PlanTargetRepository
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Interface
 * @Layer       : Repository
 * @Module      : Modules / Operation / Planning
 * @Package     : dz.sh.hyflo.modules.operation.planning.infrastructure.persistence.repository
 *
 * @Description : Declares the module-owned repository for PlanTarget.
 */

package dz.sh.hyflo.modules.operation.planning.infrastructure.persistence.repository;

import dz.sh.hyflo.modules.operation.planning.domain.model.PlanTarget;
import org.springframework.data.repository.Repository;

public interface PlanTargetRepository extends Repository<PlanTarget, Long> {
}
