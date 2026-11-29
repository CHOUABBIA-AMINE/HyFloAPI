/**
 *
 * @Project     : HyFloAPI
 * @Product     : Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : IntegrityRecommendationRepository
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Interface
 * @Layer       : Repository
 * @Module      : Modules / Safety / Integrity
 * @Package     : dz.sh.hyflo.modules.safety.integrity.infrastructure.persistence.repository
 *
 * @Description : Declares the owner repository for IntegrityRecommendation.
 */

package dz.sh.hyflo.modules.safety.integrity.infrastructure.persistence.repository;

import dz.sh.hyflo.modules.safety.integrity.domain.model.IntegrityRecommendation;
import org.springframework.data.repository.Repository;

public interface IntegrityRecommendationRepository extends Repository<IntegrityRecommendation, Long> {
}
