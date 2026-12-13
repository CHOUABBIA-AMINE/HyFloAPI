/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : CoordinateRepository
 * @CreatedOn   : 11-28-2026
 * @UpdatedOn   : 11-28-2026
 *
 * @Type        : Interface
 * @Layer       : Repository
 * @Module      : Modules / Engineering / Topology
 * @Package     : dz.sh.hyflo.modules.engineering.topology.infrastructure.persistence.repository
 *
 * @Description : Declares the module-owned repository for Coordinate.
 */

package dz.sh.hyflo.modules.engineering.topology.infrastructure.persistence.repository;

import java.math.BigDecimal;
import java.util.List;

import dz.sh.hyflo.modules.engineering.topology.domain.model.Coordinate;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

public interface CoordinateRepository extends Repository<Coordinate, Long> {

    @Query("""
            select c.pipelineSegment.id as segmentId, c.sequence as pointSequence, c.latitude as latitudeDeg,
                c.longitude as longitudeDeg, c.chainageKm as chainageKm, c.elevationM as elevationM
            from Coordinate c
            where c.pipelineSegment.id in :segmentIds
            order by c.pipelineSegment.id, c.sequence
            """)
    List<RoutePointRow> findRoutePoints(@Param("segmentIds") List<Long> segmentIds, Pageable page);

    interface RoutePointRow {
        Long getSegmentId();
        int getPointSequence();
        BigDecimal getLatitudeDeg();
        BigDecimal getLongitudeDeg();
        BigDecimal getChainageKm();
        BigDecimal getElevationM();
    }

    java.util.Optional<Coordinate> findById(Long id);

    Coordinate save(Coordinate row);

    @org.springframework.data.jpa.repository.Query("""
            select x from Coordinate x where x.pipelineSegment.id = :parent
            and x.sequence > :cursor order by x.sequence
            """)
    java.util.List<Coordinate> managementPage(long parent, int cursor, org.springframework.data.domain.Pageable page);

    @org.springframework.data.jpa.repository.Query("""
            select count(x) > 0 from Coordinate x where x.pipelineSegment.id = :parent
            and (x.chainageKm < :start or x.chainageKm > :finish)
            """)
    boolean outside(long parent, java.math.BigDecimal start, java.math.BigDecimal finish);

    @org.springframework.data.jpa.repository.Query("""
            select count(x) > 0 from Coordinate x where x.pipelineSegment.id = :parent
            and ((x.sequence < :position and x.chainageKm > :km) or (x.sequence > :position and x.chainageKm < :km))
            """)
    boolean outOfOrder(long parent, int position, java.math.BigDecimal km);
}
