/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : LocationRepository
 * @CreatedOn   : 11-25-2026
 * @UpdatedOn   : 11-25-2026
 *
 * @Type        : Interface
 * @Layer       : Repository
 * @Module      : Modules / Foundation / Reference
 * @Package     : dz.sh.hyflo.modules.foundation.reference.infrastructure.persistence.repository
 *
 * @Description : Declares the module-owned persistence repository for Location.
 */

package dz.sh.hyflo.modules.foundation.reference.infrastructure.persistence.repository;

import java.util.List;
import java.util.Set;

import dz.sh.hyflo.modules.foundation.reference.domain.model.Location;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

public interface LocationRepository extends Repository<Location, Long> {

    @Query("""
            select location.id as id, location.latitude as latitudeDeg, location.longitude as longitudeDeg
            from Location location
            where location.id in :ids
            """)
    List<CoordinateRow> findCoordinates(@Param("ids") Set<Long> ids);

    interface CoordinateRow {
        Long getId();
        Double getLatitudeDeg();
        Double getLongitudeDeg();
    }

    // Resolve only recorded locality links in the eligible Reference hierarchy.
    @Query("""
            select l.id as id, town.nameEn as nameEn, town.nameFr as nameFr, town.nameAr as nameAr
            from Location l join l.locality town
            join town.district d join d.state s join s.country c
            where l.id in :ids and town.active = true and d.active = true
              and s.active = true and c.active = true
            """)
    List<LocalityLabelRow> findLocalityLabels(@Param("ids") Set<Long> ids);

    interface LocalityLabelRow {
        Long getId();
        String getNameEn();
        String getNameFr();
        String getNameAr();
    }

    Location save(Location location);
    java.util.Optional<Location> findById(long id);

    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            select l from Location l where l.id = :id
              and not exists (select g.id from GeographicMapPoint g where g.location = l)
            """)
    java.util.Optional<Location> lockShareable(long id);
}
