/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : StateRepository
 * @CreatedOn   : 11-25-2026
 * @UpdatedOn   : 11-25-2026
 *
 * @Type        : Interface
 * @Layer       : Repository
 * @Module      : Modules / Foundation / Reference
 * @Package     : dz.sh.hyflo.modules.foundation.reference.infrastructure.persistence.repository
 *
 * @Description : Declares the module-owned persistence repository for State.
 */

package dz.sh.hyflo.modules.foundation.reference.infrastructure.persistence.repository;

import dz.sh.hyflo.modules.foundation.reference.domain.model.State;
import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;

public interface StateRepository extends Repository<State, Long> {

    @Query("""
            select s from State s join fetch s.country c
            where s.active = true and c.active = true
              and s.id > :afterId and (:selectedId is null or s.id = :selectedId)
              and (lower(s.code) like :prefix escape '!'
                  or lower(s.nameAr) like :prefix escape '!'
                  or lower(s.nameFr) like :prefix escape '!'
                  or lower(s.nameEn) like :prefix escape '!')
            order by s.id
            """)
    List<State> eligibleGeography(long afterId, Long selectedId, String prefix, Pageable page);
}
