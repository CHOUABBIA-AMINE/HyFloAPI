/**
 *
 * @Project     : HyFloAPI
 * @Product     : Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : IncidentResponseActionRepository
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Interface
 * @Layer       : Repository
 * @Module      : Modules / Safety / Incident
 * @Package     : dz.sh.hyflo.modules.safety.incident.infrastructure.persistence.repository
 *
 * @Description : Declares the owner repository for IncidentResponseAction.
 */

package dz.sh.hyflo.modules.safety.incident.infrastructure.persistence.repository;

import dz.sh.hyflo.modules.safety.incident.domain.model.IncidentResponseAction;
import org.springframework.data.repository.Repository;

public interface IncidentResponseActionRepository extends Repository<IncidentResponseAction, Long> {
}
