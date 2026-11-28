/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : PartyRoleAssignmentRepository
 * @CreatedOn   : 11-28-2026
 * @UpdatedOn   : 11-28-2026
 *
 * @Type        : Interface
 * @Layer       : Repository
 * @Module      : Modules / Engineering / Party
 * @Package     : dz.sh.hyflo.modules.engineering.party.infrastructure.persistence.repository
 *
 * @Description : Declares the module-owned repository for PartyRoleAssignment.
 */

package dz.sh.hyflo.modules.engineering.party.infrastructure.persistence.repository;

import dz.sh.hyflo.modules.engineering.party.domain.model.PartyRoleAssignment;
import org.springframework.data.repository.Repository;

public interface PartyRoleAssignmentRepository extends Repository<PartyRoleAssignment, Long> {
}
