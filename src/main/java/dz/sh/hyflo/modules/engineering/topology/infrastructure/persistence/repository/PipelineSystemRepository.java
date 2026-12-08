/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : PipelineSystemRepository
 * @CreatedOn   : 11-28-2026
 * @UpdatedOn   : 11-28-2026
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
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

public interface PipelineSystemRepository extends Repository<PipelineSystem, Long> {
    boolean existsById(Long id);

    @Query("select s.id from PipelineSystem s where s.ownerOrganizationUnitId in :ownerIds "
            + "and (s.retirementDate is null or s.retirementDate > :date) and s.id > :afterId order by s.id")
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
}
