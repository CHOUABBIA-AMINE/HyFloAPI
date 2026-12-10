/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : GeographicMapPointRepository
 * @CreatedOn   : 12-10-2026
 * @UpdatedOn   : 12-10-2026
 *
 * @Type        : Interface
 * @Layer       : Repository
 * @Module      : Modules / Foundation / Reference
 * @Package     : dz.sh.hyflo.modules.foundation.reference.infrastructure.persistence.repository
 *
 * @Description : Defines bounded geographic publication queries and write locks.
 */

package dz.sh.hyflo.modules.foundation.reference.infrastructure.persistence.repository;

import dz.sh.hyflo.modules.foundation.reference.domain.model.GeographicMapPoint;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;

public interface GeographicMapPointRepository extends Repository<GeographicMapPoint, Long> {
    @Query("""
            select point from GeographicMapPoint point
            join fetch point.location loc left join fetch loc.locality
            where point.id > :afterId order by point.id
            """)
    List<GeographicMapPoint> findAdminPage(long afterId, Pageable page);

    @Query("""
            select point from GeographicMapPoint point join fetch point.location loc
            left join fetch loc.locality l left join fetch l.district d
            left join fetch d.state s left join fetch s.country c
            where point.id > :afterId and point.state = 'PUBLISHED'
              and ((point.kind = 'CITY' and point.locality.id = l.id)
                   or (point.kind = 'INTEREST_ZONE' and point.locality is null))
              and (l is null or (l.active = true and d.active = true and s.active = true
                   and c.active = true and c.code = 'DZA'))
              and loc.latitude between -90 and 90 and loc.longitude between -180 and 180
            order by point.id
            """)
    List<GeographicMapPoint> findPublishedPage(long afterId, Pageable page);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select point from GeographicMapPoint point where point.id = :id")
    Optional<GeographicMapPoint> findForUpdate(long id);

    GeographicMapPoint save(GeographicMapPoint point);
}
