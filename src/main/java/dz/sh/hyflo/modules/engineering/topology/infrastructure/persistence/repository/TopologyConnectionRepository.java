/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : TopologyConnectionRepository
 * @CreatedOn   : 11-28-2026
 * @UpdatedOn   : 12-06-2026
 *
 * @Type        : Interface
 * @Layer       : Repository
 * @Module      : Modules / Engineering / Topology
 * @Package     : dz.sh.hyflo.modules.engineering.topology.infrastructure.persistence.repository
 *
 * @Description : Declares the module-owned repository for TopologyConnection.
 */

package dz.sh.hyflo.modules.engineering.topology.infrastructure.persistence.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import dz.sh.hyflo.modules.engineering.topology.domain.model.TopologyConnection;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

public interface TopologyConnectionRepository extends Repository<TopologyConnection, Long> {

    String ELIGIBLE = """
            from TopologyConnection c
            join c.fromTopologyNode origin
            join c.toTopologyNode destination
            left join c.pipelineSegment segment
            left join segment.pipeline pipeline
            left join pipeline.pipelineSystem linkedSystem
            where c.pipelineSystem.id = :systemId
              and (segment.id is null or (linkedSystem.id = :systemId
                and pipeline.ownerOrganizationUnitId in :owners
                and (pipeline.retirementDate is null or pipeline.retirementDate > :date)
                and (pipeline.decommissioningDate is null or pipeline.decommissioningDate > :date)))
            """;

    String GRAPH_PROJECTION = """
            select c.id as connectionId, c.code as code, c.connectionType.code as connectionTypeCode,
                c.flowDirection.code as flowDirectionCode,
                origin.id as fromNodeId, origin.code as fromNodeCode, origin.name as fromNodeLabel,
                origin.facilityId as fromFacilityId,
                destination.id as toNodeId, destination.code as toNodeCode, destination.name as toNodeLabel,
                destination.facilityId as toFacilityId, pipeline.id as pipelineId,
                case when segment.id is not null
                    and (segment.retirementDate is null or segment.retirementDate > :date)
                    and (segment.decommissioningDate is null or segment.decommissioningDate > :date)
                    then segment.id else null end as segmentId
            """;

    @Query(GRAPH_PROJECTION + ELIGIBLE + " order by c.id")
    List<GraphConnection> findGraphConnections(@Param("systemId") long systemId,
            @Param("owners") Set<Long> owners, @Param("date") LocalDate date, Pageable page);

    @Query(GRAPH_PROJECTION + ELIGIBLE + " and pipeline.id = :pipelineId order by c.id")
    List<GraphConnection> findPipelineGraphConnections(@Param("systemId") long systemId,
            @Param("owners") Set<Long> owners, @Param("date") LocalDate date,
            @Param("pipelineId") long pipelineId, Pageable page);

    @Query("""
            select distinct origin.facilityId as fromFacilityId, destination.facilityId as toFacilityId
            """ + ELIGIBLE + " and (origin.facilityId is not null or destination.facilityId is not null)")
    List<FacilityEndpoints> findFacilityEndpoints(@Param("systemId") long systemId,
            @Param("owners") Set<Long> owners, @Param("date") LocalDate date);

    @Query("""
            select distinct c.pipelineSystem.id as systemId, origin.facilityId as fromFacilityId,
                destination.facilityId as toFacilityId
            from TopologyConnection c
            join c.fromTopologyNode origin
            join c.toTopologyNode destination
            left join c.pipelineSegment segment
            left join segment.pipeline pipeline
            left join pipeline.pipelineSystem linkedSystem
            where c.pipelineSystem.id in :systemIds
              and (segment.id is null or (linkedSystem.id = c.pipelineSystem.id
                and pipeline.ownerOrganizationUnitId in :owners
                and (pipeline.retirementDate is null or pipeline.retirementDate > :date)
                and (pipeline.decommissioningDate is null or pipeline.decommissioningDate > :date)))
              and (origin.facilityId is not null or destination.facilityId is not null)
            """)
    List<SystemFacilityEndpoints> findSystemFacilityEndpoints(@Param("systemIds") List<Long> systemIds,
            @Param("owners") Set<Long> owners, @Param("date") LocalDate date);

    String COMPANY_ATTRIBUTED_CONNECTIONS = """
            from TopologyConnection c
            join c.pipelineSegment segment
            join segment.pipeline pipeline
            where c.pipelineSystem.id = pipeline.pipelineSystem.id
              and pipeline.id in (select p.id
            """ + PipelineRepository.COMPANY_CURRENT_PIPELINES + ")";

    @Query("""
            select distinct c.fromTopologyNode.facilityId as fromFacilityId,
                c.toTopologyNode.facilityId as toFacilityId
            """ + COMPANY_ATTRIBUTED_CONNECTIONS + """
              and pipeline.id = :pipelineId
              and (segment.retirementDate is null or segment.retirementDate > :date)
              and (segment.decommissioningDate is null or segment.decommissioningDate > :date)
              and (c.fromTopologyNode.facilityId is not null or c.toTopologyNode.facilityId is not null)
            """)
    List<FacilityEndpoints> findCompanyFocusEndpoints(@Param("owners") Set<Long> owners,
            @Param("date") LocalDate date, @Param("pipelineId") long pipelineId);

    @Query("select distinct c.fromTopologyNode.facilityId " + COMPANY_ATTRIBUTED_CONNECTIONS
            + " and c.fromTopologyNode.facilityId > :afterId order by c.fromTopologyNode.facilityId")
    List<Long> findCompanyAttributedOriginFacilityIds(@Param("owners") Set<Long> owners,
            @Param("date") LocalDate date, @Param("afterId") long afterId, Pageable page);

    @Query("select distinct c.toTopologyNode.facilityId " + COMPANY_ATTRIBUTED_CONNECTIONS
            + " and c.toTopologyNode.facilityId > :afterId order by c.toTopologyNode.facilityId")
    List<Long> findCompanyAttributedDestinationFacilityIds(@Param("owners") Set<Long> owners,
            @Param("date") LocalDate date, @Param("afterId") long afterId, Pageable page);

    interface SystemFacilityEndpoints extends FacilityEndpoints {
        Long getSystemId();
    }

    interface FacilityEndpoints {
        Long getFromFacilityId();
        Long getToFacilityId();
    }

    interface GraphConnection extends FacilityEndpoints {
        Long getConnectionId();
        Long getPipelineId();
        Long getSegmentId();
        String getCode();
        String getConnectionTypeCode();
        String getFlowDirectionCode();
        Long getFromNodeId();
        String getFromNodeCode();
        String getFromNodeLabel();
        Long getToNodeId();
        String getToNodeCode();
        String getToNodeLabel();
    }

    java.util.Optional<TopologyConnection> findById(Long id);

    TopologyConnection save(TopologyConnection row);

    @org.springframework.data.jpa.repository.Query("""
            select x from TopologyConnection x where x.pipelineSystem.id = :parent
            and x.id > :cursor order by x.id
            """)
    java.util.List<TopologyConnection> managementPage(long parent, long cursor, org.springframework.data.domain.Pageable page);

    @org.springframework.data.jpa.repository.Query("""
            select count(x) > 0 from TopologyConnection x where x.pipelineSystem.id = :systemId
            and (x.fromTopologyNode.facilityId = :facility or x.toTopologyNode.facilityId = :facility)
            """)
    boolean usesFacility(long systemId, long facility);

    @org.springframework.data.jpa.repository.Query("""
            select count(x) > 0 from TopologyConnection x where x.pipelineSystem.id = :systemId
            and (x.fromTopologyNode.id = :node or x.toTopologyNode.id = :node)
            """)
    boolean usesNode(long systemId, long node);

    @org.springframework.data.jpa.repository.Query("""
            select count(x) > 0 from TopologyConnection x where x.pipelineSystem.id <> :systemId
            and (x.fromTopologyNode.id = :node or x.toTopologyNode.id = :node)
            """)
    boolean sharesNode(long systemId, long node);

    @org.springframework.data.jpa.repository.Query("""
            select count(x) > 0 from TopologyConnection x where x.pipelineSegment.id = :segment
            and (x.pipelineSystem.id <> :systemId or x.fromTopologyNode.facilityId <> :departure
            or x.toTopologyNode.facilityId <> :arrival)
            """)
    boolean incompatible(long systemId, long segment, Long departure, Long arrival);

    @Query("""
            select count(c) > 0 from TopologyConnection c
            join c.pipelineSegment segment join segment.pipeline pipeline
            where c.pipelineSystem.id = :systemId
              and (c.fromTopologyNode.id = :node or c.toTopologyNode.id = :node)
              and (pipeline.pipelineSystem.id <> :systemId or pipeline.ownerOrganizationUnitId not in :owners)
            """)
    boolean hasUnscopedAttribution(long systemId, long node, Set<Long> owners);
}
