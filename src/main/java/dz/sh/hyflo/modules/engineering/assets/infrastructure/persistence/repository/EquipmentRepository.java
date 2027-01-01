/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : EquipmentRepository
 * @CreatedOn   : 11-28-2026
 * @UpdatedOn   : 11-28-2026
 *
 * @Type        : Interface
 * @Layer       : Repository
 * @Module      : Modules / Engineering / Assets
 * @Package     : dz.sh.hyflo.modules.engineering.assets.infrastructure.persistence.repository
 *
 * @Description : Declares the module-owned repository for Equipment.
 */

package dz.sh.hyflo.modules.engineering.assets.infrastructure.persistence.repository;

import dz.sh.hyflo.modules.engineering.assets.domain.model.Equipment;
import org.springframework.data.repository.Repository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Set;

public interface EquipmentRepository extends Repository<Equipment, Long> {
    boolean existsById(Long id);

    java.util.Optional<Equipment> findById(Long id);
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select t from Equipment t where t.id = :id")
    java.util.Optional<Equipment> lockForEquipment(long id);
    Equipment save(Equipment row);
    @org.springframework.data.jpa.repository.Query("""
            select x from Equipment x where x.ownerOrganizationUnitId in :owners and x.id > :cursor
            and (lower(x.code) like :prefix escape '!' or lower(x.name) like :prefix escape '!') order by x.id
            """)
    java.util.List<Equipment> directory(java.util.Set<Long> owners, long cursor, String prefix, org.springframework.data.domain.Pageable page);

    boolean existsByOwnerOrganizationUnitId(long id);
    // Caller must resolve nonempty authorized owner scope, escape the search
    // pattern, and supply allowlisted sorting with an ID tie-breaker.
    String REGISTER_PREDICATES = """
            from Equipment x join x.equipmentModel m
            where x.ownerOrganizationUnitId in :owners
              and (:ownerId is null or x.ownerOrganizationUnitId = :ownerId)
              and (:typeId is null or m.equipmentType.id = :typeId)
              and (:modelId is null or m.id = :modelId)
              and (:manufacturerId is null or m.manufacturerPartyId = :manufacturerId)
              and (:statusId is null or x.assetStatus.id = :statusId)
              and (lower(x.code) like :pattern escape '!'
                   or lower(x.name) like :pattern escape '!'
                   or lower(x.serialNumber) like :pattern escape '!'
                   or lower(m.code) like :pattern escape '!'
                   or lower(m.name) like :pattern escape '!'
                   or lower(m.modelNumber) like :pattern escape '!'
                   or lower(m.equipmentType.code) like :pattern escape '!'
                   or lower(m.equipmentType.nameAr) like :pattern escape '!'
                   or lower(m.equipmentType.nameFr) like :pattern escape '!'
                   or lower(m.equipmentType.nameEn) like :pattern escape '!')
            """;

    @org.springframework.data.jpa.repository.EntityGraph(attributePaths = {"equipmentModel", "equipmentModel.equipmentType", "assetStatus"})
    @Query(value = "select x " + REGISTER_PREDICATES,
            countQuery = "select count(x.id) " + REGISTER_PREDICATES)
    Page<Equipment> registerPage(
            @Param("owners") Set<Long> owners,
            @Param("ownerId") Long ownerId,
            @Param("typeId") Long typeId,
            @Param("modelId") Long modelId,
            @Param("manufacturerId") Long manufacturerId,
            @Param("statusId") Long statusId,
            @Param("pattern") String pattern,
            Pageable page);

    // A proposed facility-only placement has no removal date. Its interval
    // overlaps any recorded placement whose removal is later than the start
    // (or absent), including future and segment-only placements.
    String OPEN_ENDED_INSTALLATION_PREDICATES = """
              and (x.manufacturingDate is null or x.manufacturingDate <= :availableFrom)
              and x.decommissioningDate is null and x.retirementDate is null
              and not exists (
                  select i.id from EquipmentInstallation i
                  where i.equipment.id = x.id
                    and (i.removalDate is null or i.removalDate > :availableFrom))
            """;

    @org.springframework.data.jpa.repository.EntityGraph(attributePaths = {"equipmentModel", "equipmentModel.equipmentType", "assetStatus"})
    @Query(value = "select x " + REGISTER_PREDICATES + OPEN_ENDED_INSTALLATION_PREDICATES,
            countQuery = "select count(x.id) " + REGISTER_PREDICATES + OPEN_ENDED_INSTALLATION_PREDICATES)
    Page<Equipment> registerPageForOpenEndedInstallation(
            @Param("owners") Set<Long> owners,
            @Param("ownerId") Long ownerId,
            @Param("typeId") Long typeId,
            @Param("modelId") Long modelId,
            @Param("manufacturerId") Long manufacturerId,
            @Param("statusId") Long statusId,
            @Param("pattern") String pattern,
            @Param("availableFrom") java.time.LocalDate availableFrom,
            Pageable page);

    // Installation-dependent filters require complete placement visibility,
    // established by the application before invoking this query. A segment-only
    // placement counts as installed, even when no Facility is associated.
    String INSTALLATION_PREDICATES = """
              and (:facilityId is null or exists (
                  select i.id from EquipmentInstallation i
                  where i.equipment.id = x.id and i.facility.id = :facilityId
                    and i.installationDate <= :asOf
                    and (i.removalDate is null or i.removalDate > :asOf)))
              and (:installationState is null
                  or (:installationState = 'INSTALLED' and exists (
                      select i.id from EquipmentInstallation i
                      where i.equipment.id = x.id and i.installationDate <= :asOf
                        and (i.removalDate is null or i.removalDate > :asOf)))
                  or (:installationState = 'UNINSTALLED' and not exists (
                      select i.id from EquipmentInstallation i
                      where i.equipment.id = x.id and i.installationDate <= :asOf
                        and (i.removalDate is null or i.removalDate > :asOf))))
            """;

    @org.springframework.data.jpa.repository.EntityGraph(attributePaths = {"equipmentModel", "equipmentModel.equipmentType", "assetStatus"})
    @Query(value = "select x " + REGISTER_PREDICATES + INSTALLATION_PREDICATES,
            countQuery = "select count(x.id) " + REGISTER_PREDICATES + INSTALLATION_PREDICATES)
    Page<Equipment> registerPageByInstallation(
            @Param("owners") Set<Long> owners,
            @Param("ownerId") Long ownerId,
            @Param("typeId") Long typeId,
            @Param("modelId") Long modelId,
            @Param("manufacturerId") Long manufacturerId,
            @Param("statusId") Long statusId,
            @Param("pattern") String pattern,
            @Param("facilityId") Long facilityId,
            @Param("installationState") String installationState,
            @Param("asOf") java.time.LocalDate asOf,
            Pageable page);
}
