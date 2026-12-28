/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : PipelineSegmentRepository
 * @CreatedOn   : 11-28-2026
 * @UpdatedOn   : 11-28-2026
 *
 * @Type        : Interface
 * @Layer       : Repository
 * @Module      : Modules / Engineering / Topology
 * @Package     : dz.sh.hyflo.modules.engineering.topology.infrastructure.persistence.repository
 *
 * @Description : Declares the module-owned repository for PipelineSegment.
 */

package dz.sh.hyflo.modules.engineering.topology.infrastructure.persistence.repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import dz.sh.hyflo.modules.engineering.topology.domain.model.PipelineSegment;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

public interface PipelineSegmentRepository extends Repository<PipelineSegment, Long> {
    boolean existsById(Long id);

    @Query("""
            select s.id from PipelineSegment s join s.pipeline p join p.pipelineSystem sys
            where s.id in :ids and p.ownerOrganizationUnitId in :owners
              and sys.ownerOrganizationUnitId in :owners
              and (s.managerOrganizationUnitId is null or s.managerOrganizationUnitId in :owners)
            """)
    List<Long> findAdmittedPlacementIds(@Param("ids") Set<Long> ids, @Param("owners") Set<Long> owners);

    @Query("""
            select distinct s.departureFacilityId as departureId, s.arrivalFacilityId as arrivalId
            from PipelineSegment s
            where s.pipeline.id = :pipelineId
              and (s.retirementDate is null or s.retirementDate > :date)
              and (s.decommissioningDate is null or s.decommissioningDate > :date)
              and (s.departureFacilityId is not null or s.arrivalFacilityId is not null)
            """)
    List<FocusEndpoints> findCurrentFocusEndpoints(@Param("pipelineId") long pipelineId,
            @Param("date") LocalDate date);

    interface FocusEndpoints {
        Long getDepartureId();
        Long getArrivalId();
    }

    @Query("""
            select distinct sys.id as systemId, s.departureFacilityId as departureId, s.arrivalFacilityId as arrivalId
            from PipelineSegment s join s.pipeline p join p.pipelineSystem sys
            where sys.id in :systemIds and sys.ownerOrganizationUnitId in :owners
              and (sys.retirementDate is null or sys.retirementDate > :date)
              and p.ownerOrganizationUnitId in :owners
              and (p.retirementDate is null or p.retirementDate > :date)
              and (p.decommissioningDate is null or p.decommissioningDate > :date)
              and (s.retirementDate is null or s.retirementDate > :date)
              and (s.decommissioningDate is null or s.decommissioningDate > :date)
              and (s.departureFacilityId is not null or s.arrivalFacilityId is not null)
            """)
    List<SystemSegmentEndpoints> findCurrentSystemEndpoints(@Param("systemIds") List<Long> systemIds,
            @Param("owners") Set<Long> owners, @Param("date") LocalDate date);

    interface SystemSegmentEndpoints extends FocusEndpoints {
        Long getSystemId();
    }

    String ROUTE_FILTER = """
            where s.pipeline.id = :pipelineId
              and (s.retirementDate is null or s.retirementDate > :date)
              and (s.decommissioningDate is null or s.decommissioningDate > :date)
            order by s.startPointKm, s.endPointKm, s.id
            """;

    @Query("""
            select s.id as id, s.code as code, s.name as label, s.startPointKm as startChainageKm,
                s.endPointKm as endChainageKm
            from PipelineSegment s
            """ + ROUTE_FILTER)
    List<RouteSegmentRow> findCurrentRouteSegments(@Param("pipelineId") long pipelineId,
            @Param("date") LocalDate date, Pageable page);

    interface RouteSegmentRow {
        Long getId();
        String getCode();
        String getLabel();
        BigDecimal getStartChainageKm();
        BigDecimal getEndChainageKm();
    }

    @Query("""
            select s.id as id, s.code as code, s.name as label, s.startPointKm as startChainageKm,
                s.endPointKm as endChainageKm, s.lengthKm as lengthKm, s.outsideDiameterMm as outsideDiameterMm,
                s.wallThicknessMm as wallThicknessMm, s.roughnessMm as roughnessMm,
                s.terrainType as terrainType, s.installationDate as installationDate,
                s.commissioningDate as commissioningDate, s.departureFacilityId as departureFacilityId,
                s.arrivalFacilityId as arrivalFacilityId, status.code as statusCode,
                status.nameEn as statusNameEn, status.nameFr as statusNameFr, status.nameAr as statusNameAr
            from PipelineSegment s join s.operationalStatus status
            """ + ROUTE_FILTER)
    List<WorkspaceSegmentRow> findCurrentWorkspaceSegments(@Param("pipelineId") long pipelineId,
            @Param("date") LocalDate date, Pageable page);

    interface WorkspaceSegmentRow extends RouteSegmentRow {
        BigDecimal getLengthKm();
        BigDecimal getOutsideDiameterMm();
        BigDecimal getWallThicknessMm();
        BigDecimal getRoughnessMm();
        String getTerrainType();
        LocalDate getInstallationDate();
        LocalDate getCommissioningDate();
        Long getDepartureFacilityId();
        Long getArrivalFacilityId();
        String getStatusCode();
        String getStatusNameEn();
        String getStatusNameFr();
        String getStatusNameAr();
    }

    java.util.Optional<PipelineSegment> findById(Long id);

    PipelineSegment save(PipelineSegment row);

    @org.springframework.data.jpa.repository.Query("""
            select x from PipelineSegment x where x.pipeline.id = :parent
            and (lower(x.code) like :prefix escape '!' or
                 lower(x.name) like :prefix escape '!')
            and x.id > :cursor order by x.id
            """)
    java.util.List<PipelineSegment> managementPage(long parent, long cursor, String prefix, org.springframework.data.domain.Pageable page);

    boolean existsByPipelineIdAndEndPointKmGreaterThan(long pipelineId, java.math.BigDecimal length);

    @org.springframework.data.jpa.repository.Query("""
            select count(x) > 0 from PipelineSegment x where x.pipeline.id = :parent and x.id <> :excluded
            and (x.retirementDate is null or x.retirementDate > :day)
            and (x.decommissioningDate is null or x.decommissioningDate > :day)
            and x.startPointKm < :finish and x.endPointKm > :start
            """)
    boolean overlaps(long parent, long excluded, java.time.LocalDate day, java.math.BigDecimal start,
            java.math.BigDecimal finish);

    @org.springframework.data.jpa.repository.Query("""
            select count(x) > 0 from PipelineSegment x where x.pipeline.pipelineSystem.id = :systemId
            and (x.departureFacilityId = :facility or x.arrivalFacilityId = :facility)
            """)
    boolean usesFacility(long systemId, long facility);

    @org.springframework.data.jpa.repository.Query("select x.id from PipelineSegment x where x.pipeline.id=:parent and x.id>:cursor order by x.id")
    java.util.List<Long> placementIds(long parent, long cursor, org.springframework.data.domain.Pageable page);

    boolean existsByManagerOrganizationUnitId(long id);
}
