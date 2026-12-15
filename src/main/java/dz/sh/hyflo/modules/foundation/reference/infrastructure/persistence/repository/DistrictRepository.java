/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : DistrictRepository
 * @CreatedOn   : 11-25-2026
 * @UpdatedOn   : 11-25-2026
 *
 * @Type        : Interface
 * @Layer       : Repository
 * @Module      : Modules / Foundation / Reference
 * @Package     : dz.sh.hyflo.modules.foundation.reference.infrastructure.persistence.repository
 *
 * @Description : Declares the module-owned persistence repository for District.
 */

package dz.sh.hyflo.modules.foundation.reference.infrastructure.persistence.repository;

import dz.sh.hyflo.modules.foundation.reference.domain.model.District;
import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import java.util.Optional;
import org.springframework.data.repository.Repository;

public interface DistrictRepository extends Repository<District, Long> {

    @Query("""
            select d from District d join fetch d.state s join fetch s.country c
            where d.active = true and s.active = true and c.active = true
              and d.id > :afterId and (:selectedId is null or d.id = :selectedId)
              and (:stateId is null or s.id = :stateId)
              and (lower(d.code) like :prefix escape '!'
                  or lower(d.nameAr) like :prefix escape '!'
                  or lower(d.nameFr) like :prefix escape '!'
                  or lower(d.nameEn) like :prefix escape '!')
            order by d.id
            """)
    List<District> eligibleGeography(long afterId, Long selectedId, Long stateId, String prefix, Pageable page);

    @Query("select d.state.id from District d where d.id = :id")
    Optional<Long> geographyStateId(long id);
}
