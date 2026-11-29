/**
 *
 * @Project     : HyFloAPI
 * @Product     : Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : HseClassificationRepository
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Interface
 * @Layer       : Repository
 * @Module      : Modules / Safety / Hse
 * @Package     : dz.sh.hyflo.modules.safety.hse.infrastructure.persistence.repository
 *
 * @Description : Declares the owner repository for HseClassification.
 */

package dz.sh.hyflo.modules.safety.hse.infrastructure.persistence.repository;

import dz.sh.hyflo.modules.safety.hse.domain.model.HseClassification;
import org.springframework.data.repository.Repository;

public interface HseClassificationRepository extends Repository<HseClassification, Long> {
}
