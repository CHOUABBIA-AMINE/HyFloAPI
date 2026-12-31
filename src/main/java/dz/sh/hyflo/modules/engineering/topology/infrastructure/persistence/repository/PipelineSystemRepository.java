/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : PipelineSystemRepository
 * @CreatedOn   : 11-28-2026
 * @UpdatedOn   : 12-15-2026
 *
 * @Type        : Interface
 * @Layer       : Repository
 * @Module      : Modules / Engineering / Topology
 * @Package     : dz.sh.hyflo.modules.engineering.topology.infrastructure.persistence.repository
 *
 * @Description : Declares the module-owned repository for PipelineSystem.
 */

package dz.sh.hyflo.modules.engineering.topology.infrastructure.persistence.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import dz.sh.hyflo.modules.engineering.topology.domain.model.PipelineSystem;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

public interface PipelineSystemRepository extends Repository<PipelineSystem, Long> {
    boolean existsById(Long id);

    String CURRENT_INVENTORY_SYSTEMS = " from PipelineSystem s where s.ownerOrganizationUnitId in :ownerIds "
            + "and (s.retirementDate is null or s.retirementDate > :date)";

    @Query("select count(distinct s.id)" + CURRENT_INVENTORY_SYSTEMS)
    long countCurrentInventorySystems(@Param("ownerIds") Set<Long> ownerIds, @Param("date") LocalDate date);

    interface ProductInventoryCount {
        Long getProductId();
        long getAssetCount();
    }

    @Query("select s.productId as productId, count(s.id) as assetCount" + CURRENT_INVENTORY_SYSTEMS
            + " and (:systemId is null or s.id = :systemId) group by s.productId")
    List<ProductInventoryCount> countInventoryByProduct(@Param("ownerIds") Set<Long> ownerIds,
            @Param("date") LocalDate date, @Param("systemId") Long systemId);

    @Query("select s.id" + CURRENT_INVENTORY_SYSTEMS + " and s.id > :afterId order by s.id")
    List<Long> findCurrentInventorySystemIds(@Param("ownerIds") Set<Long> ownerIds,
            @Param("date") LocalDate date, @Param("afterId") long afterId, Pageable page);

    @Query("select s from PipelineSystem s where s.ownerOrganizationUnitId in :ownerIds "
            + "and (s.retirementDate is null or s.retirementDate > :date) and s.id > :afterId order by s.id")
    List<PipelineSystem> findOperatingScopes(@Param("ownerIds") Set<Long> ownerIds,
            @Param("date") LocalDate date, @Param("afterId") long afterId, Pageable page);

    @Query("select s from PipelineSystem s where s.ownerOrganizationUnitId in :ownerIds and s.id in :systemIds "
            + "and (s.retirementDate is null or s.retirementDate > :date) and s.id > :afterId order by s.id")
    List<PipelineSystem> findRestrictedOperatingScopes(@Param("ownerIds") Set<Long> ownerIds,
            @Param("systemIds") Set<Long> systemIds, @Param("date") LocalDate date, @Param("afterId") long afterId, Pageable page);

    @Query("select s from PipelineSystem s where s.ownerOrganizationUnitId in :ownerIds "
            + "and (s.retirementDate is null or s.retirementDate > :date) and s.id = :systemId")
    Optional<PipelineSystem> findOperatingScope(@Param("ownerIds") Set<Long> ownerIds,
            @Param("date") LocalDate date, @Param("systemId") long systemId);

    java.util.Optional<PipelineSystem> findById(Long id);

    PipelineSystem save(PipelineSystem row);

    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("""
            select x from PipelineSystem x where x.id = :id
            """)
    java.util.Optional<PipelineSystem> lockForManagement(long id);

    @org.springframework.data.jpa.repository.Query("""
            select x from PipelineSystem x where x.ownerOrganizationUnitId in :owners
            and (lower(x.code) like :prefix escape '!' or
                 lower(x.nameAr) like :prefix escape '!' or
                 lower(x.nameFr) like :prefix escape '!' or
                 lower(x.nameEn) like :prefix escape '!')
            and x.id > :cursor order by x.id
            """)
    java.util.List<PipelineSystem> managementPage(java.util.Set<Long> owners, long cursor, String prefix, org.springframework.data.domain.Pageable page);

    // Call only after resolving the authorized, nonempty owner scope.
    // The caller supplies an escaped LIKE pattern and allowlisted stable sorting.
    String REGISTER_PREDICATES = """
            from PipelineSystem x
            where x.ownerOrganizationUnitId in :owners
              and (:ownerId is null or x.ownerOrganizationUnitId = :ownerId)
              and (:productId is null or x.productId = :productId)
              and (:systemTypeId is null or x.pipelineSystemType.id = :systemTypeId)
              and (:statusId is null or x.operationalStatus.id = :statusId)
              and (lower(x.code) like :pattern escape '!'
                   or lower(x.nameAr) like :pattern escape '!'
                   or lower(x.nameFr) like :pattern escape '!'
                   or lower(x.nameEn) like :pattern escape '!')
            """;

    @org.springframework.data.jpa.repository.EntityGraph(attributePaths = {"pipelineSystemType", "operationalStatus"})
    @Query(value = "select x " + REGISTER_PREDICATES,
            countQuery = "select count(x.id) " + REGISTER_PREDICATES)
    Page<PipelineSystem> registerPage(
            @Param("owners") Set<Long> owners,
            @Param("ownerId") Long ownerId,
            @Param("productId") Long productId,
            @Param("systemTypeId") Long systemTypeId,
            @Param("statusId") Long statusId,
            @Param("pattern") String pattern,
            Pageable page);

    boolean existsByOwnerOrganizationUnitId(long id);
}
