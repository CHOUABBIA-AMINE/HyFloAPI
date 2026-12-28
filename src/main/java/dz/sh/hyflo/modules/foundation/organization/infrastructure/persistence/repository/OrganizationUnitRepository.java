/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : OrganizationUnitRepository
 * @CreatedOn   : 11-24-2026
 * @UpdatedOn   : 11-25-2026
 *
 * @Type        : Interface
 * @Layer       : Repository
 * @Module      : Modules / Foundation / Organization
 * @Package     : dz.sh.hyflo.modules.foundation.organization.infrastructure.persistence.repository
 *
 * @Description : Reads the authoritative type code of an organization unit.
 */

package dz.sh.hyflo.modules.foundation.organization.infrastructure.persistence.repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import dz.sh.hyflo.modules.foundation.organization.domain.model.OrganizationUnit;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

public interface OrganizationUnitRepository extends Repository<OrganizationUnit, Long> {
    long count();

    OrganizationUnit save(OrganizationUnit entity);

    @Query("select u.organizationUnitType.code from OrganizationUnit u where u.id = :id")
    Optional<String> findTypeCodeById(@Param("id") long id);

    @Lock(LockModeType.PESSIMISTIC_READ)
    @Query("select u from OrganizationUnit u join fetch u.organizationUnitType join fetch u.organizationUnitStatus where u.id = :id")
    Optional<OrganizationUnit> findForInitialization(@Param("id") long id);

    @Query("select u from OrganizationUnit u join fetch u.organizationUnitType join fetch u.organizationUnitStatus where u.id = :id")
    Optional<OrganizationUnit> findForEligibility(@Param("id") long id);

    @Query("select u from OrganizationUnit u join fetch u.organizationUnitType join fetch u.organizationUnitStatus "
            + "where u.organizationUnit.id in :parentIds")
    List<OrganizationUnit> findChildrenForEligibility(@Param("parentIds") Set<Long> parentIds);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select u from OrganizationUnit u where u.id = :id")
    Optional<OrganizationUnit> lockById(long id);

    @Query("""
        select u from OrganizationUnit u where u.id in :ids and u.id > :after
        and (lower(u.code) like :prefix escape '!' or lower(u.nameAr) like :prefix escape '!'
          or lower(u.nameFr) like :prefix escape '!' or lower(u.nameEn) like :prefix escape '!')
        order by u.id
        """)
    List<OrganizationUnit> managementPage(Set<Long> ids, long after, String prefix, Pageable page);

    @Query("select u from OrganizationUnit u where u.organizationUnit.id in :parents")
    List<OrganizationUnit> structuralChildren(Set<Long> parents);

    boolean existsByOrganizationUnit_Id(long id);

    // Scalar read after the unit lock, even if eligibility traversal already loaded the entity.
    @Query("""
        select u.id from OrganizationUnit u where u.id = :id and u.organizationUnitType.active = true
          and u.organizationUnitStatus.code = 'ACTIVE' and u.validFrom <= :day
          and (u.validTo is null or u.validTo > :day)
        """)
    Optional<Long> currentEligibleId(long id, java.time.LocalDate day);

    @Query("select u from OrganizationUnit u where u.id in :ids")
    List<OrganizationUnit> findRegisterUnits(@Param("ids") Set<Long> ids);

}
