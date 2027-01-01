/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : EquipmentInstallationRepository
 * @CreatedOn   : 11-28-2026
 * @UpdatedOn   : 11-28-2026
 *
 * @Type        : Interface
 * @Layer       : Repository
 * @Module      : Modules / Engineering / Assets
 * @Package     : dz.sh.hyflo.modules.engineering.assets.infrastructure.persistence.repository
 *
 * @Description : Declares the module-owned repository for EquipmentInstallation.
 */

package dz.sh.hyflo.modules.engineering.assets.infrastructure.persistence.repository;

import dz.sh.hyflo.modules.engineering.assets.domain.model.EquipmentInstallation;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;

public interface EquipmentInstallationRepository extends Repository<EquipmentInstallation, Long> {

    @Query("""
            select i from EquipmentInstallation i join fetch i.equipment e
            join fetch e.equipmentModel m join fetch m.equipmentType join fetch e.assetStatus
            where i.facility.id = :id and e.ownerOrganizationUnitId in :owners and i.id > :afterId
              and i.installationDate <= :date and (i.removalDate is null or i.removalDate > :date)
              and (e.retirementDate is null or e.retirementDate > :date)
              and (e.decommissioningDate is null or e.decommissioningDate > :date)
            order by i.id
            """)
    List<EquipmentInstallation> findCurrentFacilityInstallations(long id, Set<Long> owners, LocalDate date,
            long afterId, Pageable page);

    // Management composition: do not filter by owner here. The application must
    // authorize every returned installation before disclosing the page or cursor.
    @Query("""
            select i from EquipmentInstallation i join fetch i.equipment e
            join fetch e.equipmentModel m join fetch m.equipmentType join fetch e.assetStatus
            where i.facility.id = :id and i.id > :afterId
              and i.installationDate <= :date and (i.removalDate is null or i.removalDate > :date)
            order by i.id
            """)
    List<EquipmentInstallation> findFacilityCompositionInstallations(long id, LocalDate date,
            long afterId, Pageable page);

    @Query("""
            select case when count(i) > 0 then true else false end
            from EquipmentInstallation i join i.equipment e
            where i.facility.id = :id and i.installationDate <= :date
              and (i.removalDate is null or i.removalDate > :date)
              and (e.ownerOrganizationUnitId is null or e.ownerOrganizationUnitId not in :owners)
            """)
    boolean existsFacilityCompositionOutsideOwnerScope(long id, LocalDate date, java.util.Collection<Long> owners);

    EquipmentInstallation save(EquipmentInstallation row);
    java.util.Optional<EquipmentInstallation> findByIdAndEquipmentId(long id, long equipment);
    java.util.List<EquipmentInstallation> findByEquipmentIdAndIdGreaterThanOrderById(long equipment, long after, org.springframework.data.domain.Pageable page);
    java.util.List<EquipmentInstallation> findByEquipmentIdOrderByInstallationDate(long equipment);
    java.util.List<EquipmentInstallation> findByFacilityIdAndIdGreaterThanOrderById(long facility, long after, org.springframework.data.domain.Pageable page);
    java.util.List<EquipmentInstallation> findByPipelineSegmentIdInAndIdGreaterThanOrderById(java.util.Collection<Long> segments, long after, org.springframework.data.domain.Pageable page);
    // Discovery returns identities only; callers must authorize and lock Equipment
    // roots in ascending order before acquiring the Facility lock.
    @Query("""
            select distinct i.equipment.id from EquipmentInstallation i
            where i.facility.id = :facilityId and i.id in :installationIds
            order by i.equipment.id
            """)
    List<Long> findConfigurationEquipmentIds(long facilityId, Set<Long> installationIds);

    // Re-read effective membership after locks. Do not filter by owner: the
    // application must reject the entire request if any member is unauthorized.
    @Query("""
            select i from EquipmentInstallation i join fetch i.equipment
            where i.facility.id = :facilityId and i.id in :installationIds
              and i.installationDate <= :date
              and (i.removalDate is null or i.removalDate > :date)
            order by i.id
            """)
    List<EquipmentInstallation> findEffectiveConfigurationInstallations(
            long facilityId, Set<Long> installationIds, LocalDate date);
    // Register enrichment only: callers must first authorize the Equipment page
    // and independently establish the admitted Facility owner scope. This query
    // must not be used to infer UNINSTALLED from an absent visible Facility.
    @Query("""
            select i from EquipmentInstallation i join fetch i.equipment e
            join fetch i.facility f
            where e.id in :equipmentIds and e.ownerOrganizationUnitId in :equipmentOwners
              and f.ownerOrganizationUnitId in :facilityOwners
              and i.installationDate <= :date
              and (i.removalDate is null or i.removalDate > :date)
            order by e.id, i.id
            """)
    List<EquipmentInstallation> findRegisterFacilityInstallations(
            Set<Long> equipmentIds, Set<Long> equipmentOwners,
            Set<Long> facilityOwners, LocalDate date);

    // Preflight the entire admitted Equipment owner scope, not just a returned page.
    @Query("""
            select case when count(i) > 0 then true else false end
            from EquipmentInstallation i join i.equipment e join i.facility f
            where e.ownerOrganizationUnitId in :owners
              and (:openEnded = true or i.installationDate <= :date)
              and (i.removalDate is null or i.removalDate > :date)
              and (f.ownerOrganizationUnitId is null or f.ownerOrganizationUnitId not in :owners)
            """)
    boolean existsRegisterFacilityOutsideScope(Set<Long> owners, LocalDate date, boolean openEnded);

    @Query("""
            select distinct i.pipelineSegmentId from EquipmentInstallation i
            where i.equipment.ownerOrganizationUnitId in :owners
              and i.pipelineSegmentId is not null and i.pipelineSegmentId > :afterId
              and (:openEnded = true or i.installationDate <= :date)
              and (i.removalDate is null or i.removalDate > :date)
            order by i.pipelineSegmentId
            """)
    List<Long> findRegisterPlacementSegmentIds(Set<Long> owners, LocalDate date,
            boolean openEnded, long afterId, Pageable page);

}
