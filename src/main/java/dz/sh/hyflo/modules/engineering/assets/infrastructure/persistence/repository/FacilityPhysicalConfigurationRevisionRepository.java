/**
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 * @Name        : FacilityPhysicalConfigurationRevisionRepository
 * @CreatedOn   : 12-26-2026
 * @UpdatedOn   : 12-26-2026
 * @Type        : Interface
 * @Layer       : Repository
 * @Module      : Modules / Engineering / Assets
 * @Package     : dz.sh.hyflo.modules.engineering.assets.infrastructure.persistence.repository
 * @Description : Immutable configuration revision and graph persistence.
 */
package dz.sh.hyflo.modules.engineering.assets.infrastructure.persistence.repository;

import dz.sh.hyflo.modules.engineering.assets.domain.model.FacilityPhysicalConfigurationRevision;
import dz.sh.hyflo.modules.engineering.assets.domain.model.FacilityConfigurationMember;
import dz.sh.hyflo.modules.engineering.assets.domain.model.FacilityHydraulicConnection;
import dz.sh.hyflo.modules.engineering.assets.domain.model.FacilityMechanicalCoupling;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;

public interface FacilityPhysicalConfigurationRevisionRepository
        extends Repository<FacilityPhysicalConfigurationRevision, Long> {

    FacilityPhysicalConfigurationRevision save(FacilityPhysicalConfigurationRevision revision);

    Optional<FacilityPhysicalConfigurationRevision> findByConfigurationIdAndRevisionNumber(
            long configurationId, long revisionNumber);

    Optional<FacilityPhysicalConfigurationRevision> findByIdAndConfigurationId(
            long id, long configurationId);

    // Authorize the entire requested history before exposing a page or cursor.
    List<FacilityPhysicalConfigurationRevision> findByConfigurationIdAndIdGreaterThanOrderById(
            long configurationId, long afterId, Pageable page);

    @Query("""
            select distinct m.equipmentInstallation.equipment.id
            from FacilityConfigurationMember m
            where m.facilityPhysicalConfigurationRevision.configuration.id = :configurationId
            order by m.equipmentInstallation.equipment.id
            """)
    List<Long> findHistoricalEquipmentIds(long configurationId);

    @Query("""
            select m from FacilityConfigurationMember m
            where m.facilityPhysicalConfigurationRevision.id = :revisionId
            order by m.id
            """)
    List<FacilityConfigurationMember> findMembers(long revisionId);

    @Query("""
            select h from FacilityHydraulicConnection h
            where h.sourceMember.facilityPhysicalConfigurationRevision.id = :revisionId
            order by h.id
            """)
    List<FacilityHydraulicConnection> findHydraulicConnections(long revisionId);

    @Query("""
            select c from FacilityMechanicalCoupling c
            where c.driverMember.facilityPhysicalConfigurationRevision.id = :revisionId
            order by c.id
            """)
    List<FacilityMechanicalCoupling> findMechanicalCouplings(long revisionId);

    // Caller must hold the Facility lock before checking a removal dependency.
    @Query("""
            select case when count(m) > 0 then true else false end
            from FacilityConfigurationMember m
            join m.facilityPhysicalConfigurationRevision r
            join r.configuration c
            where c.facility.id = :facilityId
              and r.revisionNumber = c.currentRevisionNumber
              and m.equipmentInstallation.id = :installationId
            """)
    boolean existsCurrentInstallationMember(long facilityId, long installationId);
}
