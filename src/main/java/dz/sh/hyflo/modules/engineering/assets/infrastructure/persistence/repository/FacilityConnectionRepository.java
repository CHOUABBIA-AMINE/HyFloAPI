/**
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 * @Name        : FacilityConnectionRepository
 * @CreatedOn   : 12-25-2026
 * @UpdatedOn   : 12-25-2026
 * @Type        : Interface
 * @Layer       : Repository
 * @Module      : Modules / Engineering / Assets
 * @Package     : dz.sh.hyflo.modules.engineering.assets.infrastructure.persistence.repository
 * @Description : Declares persistence operations for unordered Facility connections.
 */
package dz.sh.hyflo.modules.engineering.assets.infrastructure.persistence.repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import dz.sh.hyflo.modules.engineering.assets.domain.model.FacilityConnection;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

public interface FacilityConnectionRepository extends Repository<FacilityConnection, Long> {

    // Check the entire relationship set before returning any page or cursor.
    @Query("""
            select case when count(c) > 0 then true else false end
            from FacilityConnection c
            where (c.firstFacility.id = :facilityId or c.secondFacility.id = :facilityId)
              and (c.firstFacility.ownerOrganizationUnitId not in :owners
                   or c.secondFacility.ownerOrganizationUnitId not in :owners
                   or c.firstFacility.ownerOrganizationUnitId is null
                   or c.secondFacility.ownerOrganizationUnitId is null)
            """)
    boolean existsOutsideOwnerScope(@Param("facilityId") long facilityId,
            @Param("owners") Set<Long> owners);

    @Query("""
            select c from FacilityConnection c
            join fetch c.firstFacility a join fetch c.secondFacility b
            where (a.id = :facilityId or b.id = :facilityId) and c.id > :afterId
            order by c.id
            """)
    List<FacilityConnection> findPage(@Param("facilityId") long facilityId,
            @Param("afterId") long afterId, Pageable page);

    boolean existsByFirstFacilityIdAndSecondFacilityId(long firstFacilityId, long secondFacilityId);

    @Query("""
            select c from FacilityConnection c
            where c.id = :connectionId
              and (c.firstFacility.id = :facilityId or c.secondFacility.id = :facilityId)
            """)
    Optional<FacilityConnection> findForEndpoint(@Param("facilityId") long facilityId,
            @Param("connectionId") long connectionId);

    // Acquire only after locking both Facility endpoints in ascending ID order.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            select c from FacilityConnection c
            where c.id = :connectionId
              and (c.firstFacility.id = :facilityId or c.secondFacility.id = :facilityId)
            """)
    Optional<FacilityConnection> lockForEndpoint(@Param("facilityId") long facilityId,
            @Param("connectionId") long connectionId);

    FacilityConnection save(FacilityConnection connection);

    void delete(FacilityConnection connection);
}
