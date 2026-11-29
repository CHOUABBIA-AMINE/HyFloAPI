/**
 *
 * @Project     : HyFloAPI
 * @Product     : Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : IncidentClassificationRepository
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Interface
 * @Layer       : Repository
 * @Module      : Modules / Safety / Incident
 * @Package     : dz.sh.hyflo.modules.safety.incident.infrastructure.persistence.repository
 *
 * @Description : Declares the owner repository for IncidentClassification.
 */

package dz.sh.hyflo.modules.safety.incident.infrastructure.persistence.repository;

import dz.sh.hyflo.modules.safety.incident.domain.model.IncidentClassification;
import org.springframework.data.repository.Repository;

public interface IncidentClassificationRepository extends Repository<IncidentClassification, Long> {
}
