/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : LocalityRepository
 * @CreatedOn   : 11-25-2026
 * @UpdatedOn   : 11-25-2026
 *
 * @Type        : Interface
 * @Layer       : Repository
 * @Module      : Modules / Foundation / Reference
 * @Package     : dz.sh.hyflo.modules.foundation.reference.infrastructure.persistence.repository
 *
 * @Description : Declares the module-owned persistence repository for Locality.
 */

package dz.sh.hyflo.modules.foundation.reference.infrastructure.persistence.repository;

import dz.sh.hyflo.modules.foundation.reference.domain.model.Locality;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.Repository;

public interface LocalityRepository extends Repository<Locality, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            select l from Locality l
            join fetch l.district d join fetch d.state s join fetch s.country c
            where l.id = :id and l.active = true and d.active = true and s.active = true
              and c.active = true and c.code = 'DZA'
            """)
    Optional<Locality> findEligibleForPublication(long id);

    @Query("""
            select l from Locality l join fetch l.district d join fetch d.state s join fetch s.country c
            where l.active = true and d.active = true and s.active = true and c.active = true
              and l.id > :afterId and (:countryId is null or c.id = :countryId) order by l.id
            """)
    List<Locality> eligibleForParty(long afterId, Long countryId, Pageable page);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            select l from Locality l join fetch l.district d join fetch d.state s join fetch s.country c
            where l.id = :id and l.active = true and d.active = true and s.active = true and c.active = true
            """)
    Optional<Locality> lockForParty(long id);

    @Query("""
            select l from Locality l join fetch l.district d join fetch d.state s join fetch s.country c
            where l.active = true and d.active = true and s.active = true and c.active = true
              and l.id > :afterId and (:selectedId is null or l.id = :selectedId)
              and (:districtId is null or d.id = :districtId)
              and (lower(l.code) like :prefix escape '!'
                  or lower(l.nameAr) like :prefix escape '!'
                  or lower(l.nameFr) like :prefix escape '!'
                  or lower(l.nameEn) like :prefix escape '!')
            order by l.id
            """)
    List<Locality> eligibleGeography(long afterId, Long selectedId, Long districtId, String prefix, Pageable page);
}
