/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : FacilityRepository
 * @CreatedOn   : 11-28-2026
 * @UpdatedOn   : 12-16-2026
 *
 * @Type        : Interface
 * @Layer       : Repository
 * @Module      : Modules / Engineering / Assets
 * @Package     : dz.sh.hyflo.modules.engineering.assets.infrastructure.persistence.repository
 *
 * @Description : Declares the module-owned repository for Facility.
 */

package dz.sh.hyflo.modules.engineering.assets.infrastructure.persistence.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import dz.sh.hyflo.modules.engineering.assets.domain.model.Facility;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

public interface FacilityRepository extends Repository<Facility, Long> {
    boolean existsById(Long id);

    @Query("""
            select f.id as id, f.ownerOrganizationUnitId as ownerId, t.code as typeCode,
                   f.retirementDate as retirementDate, f.decommissioningDate as decommissioningDate,
                   t.active as typeActive, t.station as station, t.terminal as terminal,
                   c.code as categoryCode, c.active as categoryActive
            from Facility f join f.facilityType t left join t.facilityCategory c
            where f.id in :ids
            """)
    List<InventoryFacility> findInventoryReferences(@Param("ids") List<Long> ids);

    @Query("""
            select t.code as typeCode, count(distinct f.id) as total
            from Facility f join f.facilityType t join t.facilityCategory c
            where f.ownerOrganizationUnitId in :owners
              and (f.retirementDate is null or f.retirementDate > :date)
              and (f.decommissioningDate is null or f.decommissioningDate > :date)
              and t.active = true and c.active = true
              and c.code = 'TRANSPORT' and t.station = true
            group by t.code
            """)
    List<StationTypeCount> countCurrentCompanyStationsByType(@Param("owners") Set<Long> owners, @Param("date") LocalDate date);

    interface StationTypeCount {
        String getTypeCode();
        long getTotal();
    }

    @Query("""
            select f.id as id, f.code as code, f.name as label, f.facilityType.code as typeCode,
                   f.locationId as locationId
            from Facility f
            where f.id in :ids and f.ownerOrganizationUnitId in :owners
              and (f.retirementDate is null or f.retirementDate > :date)
              and (f.decommissioningDate is null or f.decommissioningDate > :date)
            order by f.id
            """)
    List<NetworkFacility> findCurrentNetworkFacilities(@Param("ids") List<Long> ids,
            @Param("owners") Set<Long> owners, @Param("date") LocalDate date);

    @Query("""
            select f.id as id, f.code as code, f.name as label, f.facilityType.code as typeCode,
                   f.locationId as locationId
            from Facility f
            where f.ownerOrganizationUnitId in :owners and f.id > :afterId
              and (f.retirementDate is null or f.retirementDate > :date)
              and (f.decommissioningDate is null or f.decommissioningDate > :date)
            order by f.id
            """)
    List<NetworkFacility> findCurrentCompanyMapFacilities(@Param("owners") Set<Long> owners,
            @Param("date") LocalDate date, @Param("afterId") long afterId, Pageable pageable);

    interface NetworkFacility {
        Long getId();
        String getCode();
        String getLabel();
        String getTypeCode();
        Long getLocationId();
    }

    interface InventoryFacility {
        Long getId();
        Long getOwnerId();
        String getTypeCode();
        LocalDate getRetirementDate();
        LocalDate getDecommissioningDate();
        Boolean getTypeActive();
        Boolean getStation();
        Boolean getTerminal();
        String getCategoryCode();
        Boolean getCategoryActive();
    }

    @Query("""
            select f from Facility f where f.id = :id and f.ownerOrganizationUnitId in :owners
              and (f.retirementDate is null or f.retirementDate > :date)
              and (f.decommissioningDate is null or f.decommissioningDate > :date)
            """)
    Optional<Facility> findCurrentWorkspaceFacility(long id, Set<Long> owners, LocalDate date);

    @Query("""
            select f from Facility f join fetch f.facilityType t left join fetch t.graphicalSymbol join fetch f.assetStatus
            where f.parentFacility.id = :id and f.ownerOrganizationUnitId in :owners and f.id > :afterId
              and (f.retirementDate is null or f.retirementDate > :date)
              and (f.decommissioningDate is null or f.decommissioningDate > :date)
              and (f.installationDate is null or f.installationDate <= :date)
            order by f.id
            """)
    List<Facility> findCurrentChildren(long id, Set<Long> owners, LocalDate date, long afterId,
            Pageable page);

    // Recorded composition is independent of the operational effective-date projection.
    @Query("""
            select f from Facility f join fetch f.facilityType t left join fetch t.graphicalSymbol
            left join fetch t.facilityCategory join fetch f.assetStatus
            where f.parentFacility.id = :parentId and f.ownerOrganizationUnitId in :owners
              and f.id > :afterId
            order by f.id
            """)
    List<Facility> managementChildrenPage(@Param("parentId") long parentId,
            @Param("owners") Set<Long> owners, @Param("afterId") long afterId, Pageable page);

    Facility save(Facility facility);
    @Query("select f from Facility f join fetch f.facilityType t left join fetch t.graphicalSymbol left join fetch t.facilityCategory join fetch f.assetStatus where f.id = :id")
    Optional<Facility> findById(long id);
    boolean existsByParentFacilityIdAndOwnerOrganizationUnitIdNotIn(long parentId, Set<Long> owners);

    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @Query("select f from Facility f where f.id = :id")
    Optional<Facility> lockFacility(long id);

    @Query("""
            select f from Facility f join fetch f.facilityType t left join fetch t.graphicalSymbol left join fetch t.facilityCategory join fetch f.assetStatus
            where f.ownerOrganizationUnitId in :owners and f.id > :afterId
            and (lower(f.code) like :prefix escape '!' or lower(f.name) like :prefix escape '!')
            order by f.id
            """)
    List<Facility> managementPage(Set<Long> owners, long afterId, String prefix, Pageable page);

    // Call only with a resolved, nonempty authorized owner scope.
    // The caller supplies an escaped LIKE pattern and allowlisted stable sorting.
    String REGISTER_PREDICATES = """
            from Facility f
            where f.ownerOrganizationUnitId in :owners
              and (:ownerId is null or f.ownerOrganizationUnitId = :ownerId)
              and (:managerId is null or f.managerOrganizationUnitId = :managerId)
              and (:facilityTypeId is null or f.facilityType.id = :facilityTypeId)
              and (:statusId is null or f.assetStatus.id = :statusId)
              and (lower(f.code) like :pattern escape '!'
                   or lower(f.name) like :pattern escape '!')
            """;

    @org.springframework.data.jpa.repository.EntityGraph(attributePaths = {"facilityType", "assetStatus"})
    @Query(value = "select f " + REGISTER_PREDICATES,
            countQuery = "select count(f.id) " + REGISTER_PREDICATES)
    Page<Facility> registerPage(
            @Param("owners") Set<Long> owners,
            @Param("ownerId") Long ownerId,
            @Param("managerId") Long managerId,
            @Param("facilityTypeId") Long facilityTypeId,
            @Param("statusId") Long statusId,
            @Param("pattern") String pattern,
            Pageable page);

    // Owner-approved W17-A.1/B03 read-only Reference locality membership contract.
    // No cross-module entity association; only the recorded scalar Location ID is correlated.
    String REGISTER_LOCALITY_PREDICATES = REGISTER_PREDICATES + """
            and exists (select l.id from Location l join l.locality town
                join town.district d join d.state s join s.country c
                where l.id = f.locationId and town.id = :localityId
                  and town.active = true and d.active = true
                  and s.active = true and c.active = true)
            """;

    @org.springframework.data.jpa.repository.EntityGraph(attributePaths = {"facilityType", "assetStatus"})
    @Query(value = "select f " + REGISTER_LOCALITY_PREDICATES,
            countQuery = "select count(f.id) " + REGISTER_LOCALITY_PREDICATES)
    Page<Facility> registerPageByLocality(
            @Param("owners") Set<Long> owners,
            @Param("ownerId") Long ownerId,
            @Param("managerId") Long managerId,
            @Param("facilityTypeId") Long facilityTypeId,
            @Param("statusId") Long statusId,
            @Param("pattern") String pattern,
            @Param("localityId") Long localityId,
            Pageable page);

    boolean existsByOwnerOrganizationUnitIdOrManagerOrganizationUnitId(long owner, long manager);
}
