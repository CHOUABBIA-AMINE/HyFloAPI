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
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;

public interface PartyRoleAssignmentRepository extends Repository<PartyRoleAssignment, Long> {
    PartyRoleAssignment save(PartyRoleAssignment row);

    List<PartyRoleAssignment> findByPartyIdAndIdGreaterThanOrderById(long partyId, long afterId, Pageable page);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<PartyRoleAssignment> findByPartyIdAndId(long partyId, long id);

    @Query("""
            select a.id from PartyRoleAssignment a
            where a.party.id = :partyId and a.partyRole.id = :roleId
              and (:until is null or a.validFrom < :until) and (a.validTo is null or a.validTo > :startDate)
            """)
    List<Long> overlapping(long partyId, long roleId, java.time.LocalDate startDate, java.time.LocalDate until, Pageable page);
}
