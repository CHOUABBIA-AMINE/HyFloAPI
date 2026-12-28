/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : PartyRepository
 * @CreatedOn   : 11-28-2026
 * @UpdatedOn   : 11-28-2026
 *
 * @Type        : Interface
 * @Layer       : Repository
 * @Module      : Modules / Engineering / Party
 * @Package     : dz.sh.hyflo.modules.engineering.party.infrastructure.persistence.repository
 *
 * @Description : Declares the module-owned repository for Party.
 */

package dz.sh.hyflo.modules.engineering.party.infrastructure.persistence.repository;

import dz.sh.hyflo.modules.engineering.party.domain.model.Party;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;

public interface PartyRepository extends Repository<Party, Long> {
    Party save(Party row);

    Optional<Party> findById(long id);

    @Query("""
            select p from Party p join fetch p.partyType join fetch p.partyStatus
            where p.id > :afterId and (lower(p.code) like :prefix escape '!' or lower(p.legalName) like :prefix escape '!')
            order by p.id
            """)
    List<Party> search(long afterId, String prefix, Pageable page);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Party p where p.id = :id")
    Optional<Party> lockForParty(long id);

    @Query("select p from Party p where p.id in :ids")
    List<Party> findRegisterParties(@org.springframework.data.repository.query.Param("ids") java.util.Set<Long> ids);

}
