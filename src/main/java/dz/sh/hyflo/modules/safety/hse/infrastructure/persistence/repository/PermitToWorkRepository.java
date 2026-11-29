/**
 *
 * @Project     : HyFloAPI
 * @Product     : Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : PermitToWorkRepository
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Interface
 * @Layer       : Repository
 * @Module      : Modules / Safety / Hse
 * @Package     : dz.sh.hyflo.modules.safety.hse.infrastructure.persistence.repository
 *
 * @Description : Declares the owner repository for PermitToWork.
 */

package dz.sh.hyflo.modules.safety.hse.infrastructure.persistence.repository;

import dz.sh.hyflo.modules.safety.hse.domain.model.PermitToWork;
import org.springframework.data.repository.Repository;

public interface PermitToWorkRepository extends Repository<PermitToWork, Long> {
}
