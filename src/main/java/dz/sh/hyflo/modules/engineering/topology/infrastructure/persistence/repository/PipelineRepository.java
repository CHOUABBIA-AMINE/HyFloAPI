/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : PipelineRepository
 * @CreatedOn   : 11-28-2026
 * @UpdatedOn   : 12-15-2026
 *
 * @Type        : Interface
 * @Layer       : Repository
 * @Module      : Modules / Engineering / Topology
 * @Package     : dz.sh.hyflo.modules.engineering.topology.infrastructure.persistence.repository
 *
 * @Description : Declares the module-owned repository for Pipeline.
 */

package dz.sh.hyflo.modules.engineering.topology.infrastructure.persistence.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import dz.sh.hyflo.modules.engineering.topology.domain.model.Pipeline;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

public interface PipelineRepository extends Repository<Pipeline, Long> {
    boolean existsById(Long id);

    String CURRENT_PIPELINES = """
            from Pipeline p
            where p.pipelineSystem.id = :systemId and p.ownerOrganizationUnitId in :owners
              and (p.retirementDate is null or p.retirementDate > :date)
              and (p.decommissioningDate is null or p.decommissioningDate > :date)
            """;

    @Query("""
            select distinct p.id as id, p.departureFacilityId as departureId, p.arrivalFacilityId as arrivalId
            """ + CURRENT_PIPELINES)
    List<InventoryPipeline> findCurrentInventory(@Param("systemId") long systemId,
            @Param("owners") Set<Long> owners, @Param("date") LocalDate date);

    @Query("""
            select p.id as id, p.code as code, p.name as label
            """ + CURRENT_PIPELINES + " and p.id > :afterId order by p.id")
    List<PipelineSummary> findCurrentNetworkPage(@Param("systemId") long systemId, @Param("owners") Set<Long> owners,
            @Param("date") LocalDate date, @Param("afterId") long afterId, Pageable page);

    @Query("""
            select p.id as id, p.code as code, p.name as label
            """ + CURRENT_PIPELINES + " and p.id = :pipelineId")
    Optional<PipelineSummary> findCurrentNetworkPipeline(@Param("systemId") long systemId,
            @Param("owners") Set<Long> owners, @Param("date") LocalDate date, @Param("pipelineId") long pipelineId);

    String SCHEMATIC_PIPELINE = """
            select p.id as id, p.code as code, p.name as label,
                p.departureFacilityId as departureId, p.arrivalFacilityId as arrivalId
            """;

    @Query(SCHEMATIC_PIPELINE + CURRENT_PIPELINES + " and p.id = :pipelineId")
    Optional<SchematicPipeline> findCurrentSchematicPipeline(@Param("systemId") long systemId,
            @Param("owners") Set<Long> owners, @Param("date") LocalDate date, @Param("pipelineId") long pipelineId);

    @Query(SCHEMATIC_PIPELINE + CURRENT_PIPELINES
            + " and (p.departureFacilityId is not null or p.arrivalFacilityId is not null) order by p.id")
    List<SchematicPipeline> findCurrentSchematicEndpoints(@Param("systemId") long systemId,
            @Param("owners") Set<Long> owners, @Param("date") LocalDate date, Pageable page);

    @Query("""
            select distinct p.id as id, p.departureFacilityId as departureId, p.arrivalFacilityId as arrivalId
            from Pipeline p
            where p.pipelineSystem.id in :systemIds and p.ownerOrganizationUnitId in :owners
              and (p.retirementDate is null or p.retirementDate > :date)
              and (p.decommissioningDate is null or p.decommissioningDate > :date)
            """)
    List<InventoryPipeline> findCurrentInventoryForSystems(@Param("systemIds") List<Long> systemIds,
            @Param("owners") Set<Long> owners, @Param("date") LocalDate date);

    String COMPANY_CURRENT_PIPELINES = """
            from Pipeline p join p.pipelineSystem s
            where s.ownerOrganizationUnitId in :owners
              and (s.retirementDate is null or s.retirementDate > :date)
              and p.ownerOrganizationUnitId in :owners
              and (p.retirementDate is null or p.retirementDate > :date)
              and (p.decommissioningDate is null or p.decommissioningDate > :date)
            """;

    @Query("""
            select p.id as id, p.code as code, p.name as label, s.id as systemId
            """ + COMPANY_CURRENT_PIPELINES + " and p.id > :afterId order by p.id")
    List<CompanyPipelineSummary> findCompanyNetworkPage(@Param("owners") Set<Long> owners,
            @Param("date") LocalDate date, @Param("afterId") long afterId, Pageable page);

    @Query("""
            select p.id as id, p.code as code, p.name as label, s.id as systemId
            """ + COMPANY_CURRENT_PIPELINES + " and p.id = :pipelineId")
    Optional<CompanyPipelineSummary> findCompanyNetworkPipeline(@Param("owners") Set<Long> owners,
            @Param("date") LocalDate date, @Param("pipelineId") long pipelineId);

    @Query("""
            select p.id as id, p.departureFacilityId as departureId, p.arrivalFacilityId as arrivalId
            """ + COMPANY_CURRENT_PIPELINES + " and p.id = :pipelineId")
    Optional<InventoryPipeline> findCompanyFocusPipeline(@Param("owners") Set<Long> owners,
            @Param("date") LocalDate date, @Param("pipelineId") long pipelineId);

    @Query("select s.productId as productId, count(p.id) as assetCount " + COMPANY_CURRENT_PIPELINES
            + " and (:systemId is null or s.id = :systemId) group by s.productId")
    List<PipelineSystemRepository.ProductInventoryCount> countCompanyInventoryByProduct(@Param("owners") Set<Long> owners,
            @Param("date") LocalDate date, @Param("systemId") Long systemId);

    @Query("select count(distinct p.id) " + COMPANY_CURRENT_PIPELINES)
    long countCurrentCompanyPipelines(@Param("owners") Set<Long> owners, @Param("date") LocalDate date);

    @Query("select distinct p.departureFacilityId " + COMPANY_CURRENT_PIPELINES
            + " and p.departureFacilityId > :afterId order by p.departureFacilityId")
    List<Long> findCompanyDepartureFacilityIds(@Param("owners") Set<Long> owners,
            @Param("date") LocalDate date, @Param("afterId") long afterId, Pageable page);

    @Query("select distinct p.arrivalFacilityId " + COMPANY_CURRENT_PIPELINES
            + " and p.arrivalFacilityId > :afterId order by p.arrivalFacilityId")
    List<Long> findCompanyArrivalFacilityIds(@Param("owners") Set<Long> owners,
            @Param("date") LocalDate date, @Param("afterId") long afterId, Pageable page);

    @Query("""
            select distinct s.id as systemId, p.departureFacilityId as departureId, p.arrivalFacilityId as arrivalId
            """ + COMPANY_CURRENT_PIPELINES + " and s.id in :systemIds")
    List<SystemInventoryEndpoints> findSystemInventoryEndpoints(@Param("systemIds") List<Long> systemIds,
            @Param("owners") Set<Long> owners, @Param("date") LocalDate date);

    @Query("""
            select p.id as id, p.code as code, p.name as label, p.pipelineType.code as pipelineTypeCode,
                s.productId as productId, p.operationalStatus.code as operationalStatusCode
            """ + COMPANY_CURRENT_PIPELINES + " and p.id > :afterId order by p.id")
    List<SharedMapPipelineSummary> findSharedMapPage(@Param("owners") Set<Long> owners,
            @Param("date") LocalDate date, @Param("afterId") long afterId, Pageable page);

    interface SharedMapPipelineSummary {
        Long getId();
        String getCode();
        String getLabel();
        String getPipelineTypeCode();
        Long getProductId();
        String getOperationalStatusCode();
    }

    interface CompanyPipelineSummary extends PipelineSummary {
        Long getSystemId();
    }

    interface SystemInventoryEndpoints {
        Long getSystemId();
        Long getDepartureId();
        Long getArrivalId();
    }

    interface PipelineSummary {
        Long getId();
        String getCode();
        String getLabel();
    }

    interface SchematicPipeline extends PipelineSummary {
        Long getDepartureId();
        Long getArrivalId();
    }

    interface InventoryPipeline {
        Long getId();
        Long getDepartureId();
        Long getArrivalId();
    }

    @Query("select p " + CURRENT_PIPELINES + " and p.id = :pipelineId")
    Optional<Pipeline> findCurrentWorkspacePipeline(long systemId, Set<Long> owners, LocalDate date, long pipelineId);


    java.util.Optional<Pipeline> findById(Long id);

    Pipeline save(Pipeline row);

    @org.springframework.data.jpa.repository.Query("""
            select x from Pipeline x where x.pipelineSystem.id = :parent and x.ownerOrganizationUnitId in :owners
            and (lower(x.code) like :prefix escape '!' or
                 lower(x.name) like :prefix escape '!')
            and x.id > :cursor order by x.id
            """)
    java.util.List<Pipeline> managementPage(long parent, java.util.Set<Long> owners, long cursor, String prefix,
            org.springframework.data.domain.Pageable page);

    // The caller must resolve a nonempty authorized owner scope and supply
    // an escaped LIKE pattern and allowlisted sorting with an ID tie-breaker.
    String REGISTER_PREDICATES = """
            from Pipeline x join x.pipelineSystem s
            where x.ownerOrganizationUnitId in :owners
              and s.ownerOrganizationUnitId in :owners
              and (:systemId is null or s.id = :systemId)
              and (:ownerId is null or x.ownerOrganizationUnitId = :ownerId)
              and (:productId is null or s.productId = :productId)
              and (:pipelineTypeId is null or x.pipelineType.id = :pipelineTypeId)
              and (:statusId is null or x.operationalStatus.id = :statusId)
              and (lower(x.code) like :pattern escape '!'
                   or lower(x.name) like :pattern escape '!')
            """;

    @org.springframework.data.jpa.repository.EntityGraph(attributePaths = {"pipelineSystem", "pipelineType", "operationalStatus"})
    @Query(value = "select x " + REGISTER_PREDICATES,
            countQuery = "select count(x.id) " + REGISTER_PREDICATES)
    Page<Pipeline> registerPage(
            @Param("owners") Set<Long> owners,
            @Param("systemId") Long systemId,
            @Param("ownerId") Long ownerId,
            @Param("productId") Long productId,
            @Param("pipelineTypeId") Long pipelineTypeId,
            @Param("statusId") Long statusId,
            @Param("pattern") String pattern,
            Pageable page);

    // Independent owner detail has the same company ownership boundary as the register,
    // deliberately without operational lifecycle or network-membership filtering.
    @Query("""
            select p from Pipeline p join p.pipelineSystem s
            where p.id = :pipelineId and p.ownerOrganizationUnitId in :owners
              and s.ownerOrganizationUnitId in :owners
            """)
    Optional<Pipeline> findOwnerDetail(@Param("pipelineId") long pipelineId, @Param("owners") Set<Long> owners);

    boolean existsByPipelineSystemIdAndOwnerOrganizationUnitIdNotIn(long systemId, java.util.Set<Long> owners);

    @org.springframework.data.jpa.repository.Query("""
            select count(x) > 0 from Pipeline x where x.pipelineSystem.id = :systemId
            and (x.departureFacilityId = :facility or x.arrivalFacilityId = :facility)
            """)
    boolean usesFacility(long systemId, long facility);

    @org.springframework.data.jpa.repository.Query("select x.id from Pipeline x where x.pipelineSystem.id=:parent and x.id>:cursor order by x.id")
    java.util.List<Long> placementIds(long parent, long cursor, org.springframework.data.domain.Pageable page);

    boolean existsByOwnerOrganizationUnitId(long id);
}
