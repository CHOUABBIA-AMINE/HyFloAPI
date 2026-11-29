/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : NominationRepository
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Interface
 * @Layer       : Repository
 * @Module      : Modules / Operation / Planning
 * @Package     : dz.sh.hyflo.modules.operation.planning.infrastructure.persistence.repository
 *
 * @Description : Declares the module-owned repository for Nomination.
 */

package dz.sh.hyflo.modules.operation.planning.infrastructure.persistence.repository;

import dz.sh.hyflo.modules.operation.planning.domain.model.Nomination;
import java.util.Optional;
import org.springframework.data.repository.Repository;

public interface NominationRepository extends Repository<Nomination, Long> {
    Optional<Nomination> findById(Long id);
}
