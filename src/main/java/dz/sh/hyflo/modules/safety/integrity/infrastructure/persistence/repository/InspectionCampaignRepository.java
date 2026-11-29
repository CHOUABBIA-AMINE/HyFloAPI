/**
 *
 * @Project     : HyFloAPI
 * @Product     : Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : InspectionCampaignRepository
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Interface
 * @Layer       : Repository
 * @Module      : Modules / Safety / Integrity
 * @Package     : dz.sh.hyflo.modules.safety.integrity.infrastructure.persistence.repository
 *
 * @Description : Declares the owner repository for InspectionCampaign.
 */

package dz.sh.hyflo.modules.safety.integrity.infrastructure.persistence.repository;

import dz.sh.hyflo.modules.safety.integrity.domain.model.InspectionCampaign;
import org.springframework.data.repository.Repository;

public interface InspectionCampaignRepository extends Repository<InspectionCampaign, Long> {
}
