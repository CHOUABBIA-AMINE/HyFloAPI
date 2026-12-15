/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : CountryRepository
 * @CreatedOn   : 11-25-2026
 * @UpdatedOn   : 11-25-2026
 *
 * @Type        : Interface
 * @Layer       : Repository
 * @Module      : Modules / Foundation / Reference
 * @Package     : dz.sh.hyflo.modules.foundation.reference.infrastructure.persistence.repository
 *
 * @Description : Declares the module-owned persistence repository for Country.
 */

package dz.sh.hyflo.modules.foundation.reference.infrastructure.persistence.repository;

import dz.sh.hyflo.modules.foundation.reference.domain.model.Country;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;

public interface CountryRepository extends Repository<Country, Long> {
    List<Country> findByActiveTrueAndIdGreaterThanOrderById(long afterId, Pageable page);

    boolean existsByIdAndActiveTrue(long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Country p where p.id = :id")
    Optional<Country> lockForParty(long id);

    @Query("""
            select c from Country c
            where c.active = true
              and c.id > :afterId and (:selectedId is null or c.id = :selectedId)
              and (lower(c.code) like :prefix escape '!'
                  or lower(c.nameAr) like :prefix escape '!'
                  or lower(c.nameFr) like :prefix escape '!'
                  or lower(c.nameEn) like :prefix escape '!')
            order by c.id
            """)
    List<Country> eligibleGeography(long afterId, Long selectedId, String prefix, Pageable page);
}
