/**
 *
 * @Project     : HyFloAPI
 * @Product     : Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : RiskMatrixVersionRepository
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Interface
 * @Layer       : Repository
 * @Module      : Modules / Intelligence / Risk
 * @Package     : dz.sh.hyflo.modules.intelligence.risk.infrastructure.persistence.repository
 *
 * @Description : Declares the module-owned typed repository.
 */

package dz.sh.hyflo.modules.intelligence.risk.infrastructure.persistence.repository;

import dz.sh.hyflo.modules.intelligence.risk.domain.model.RiskMatrixVersion;
import org.springframework.data.repository.Repository;

public interface RiskMatrixVersionRepository extends Repository<RiskMatrixVersion, Long> {
}
