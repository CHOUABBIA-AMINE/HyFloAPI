/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : PartyStatusRepository
 * @CreatedOn   : 11-28-2026
 * @UpdatedOn   : 11-28-2026
 *
 * @Type        : Interface
 * @Layer       : Repository
 * @Module      : Modules / Engineering / Party
 * @Package     : dz.sh.hyflo.modules.engineering.party.infrastructure.persistence.repository
 *
 * @Description : Declares the module-owned repository for PartyStatus.
 */

package dz.sh.hyflo.modules.engineering.party.infrastructure.persistence.repository;

import dz.sh.hyflo.modules.engineering.party.domain.model.PartyStatus;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;

public interface PartyStatusRepository extends Repository<PartyStatus, Long> {
    List<PartyStatus> findByActiveTrueAndIdGreaterThanOrderById(long afterId, Pageable page);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from PartyStatus p where p.id = :id")
    Optional<PartyStatus> lockForParty(long id);
}
