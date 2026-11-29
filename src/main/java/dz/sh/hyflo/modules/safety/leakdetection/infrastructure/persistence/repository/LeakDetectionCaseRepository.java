/**
 *
 * @Project     : HyFloAPI
 * @Product     : Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : LeakDetectionCaseRepository
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Interface
 * @Layer       : Repository
 * @Module      : Modules / Safety / Leakdetection
 * @Package     : dz.sh.hyflo.modules.safety.leakdetection.infrastructure.persistence.repository
 *
 * @Description : Declares the owner repository for LeakDetectionCase.
 */

package dz.sh.hyflo.modules.safety.leakdetection.infrastructure.persistence.repository;

import dz.sh.hyflo.modules.safety.leakdetection.domain.model.LeakDetectionCase;
import org.springframework.data.repository.Repository;

public interface LeakDetectionCaseRepository extends Repository<LeakDetectionCase, Long> {
}
