/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : TopologyOperatingScopeService
 * @CreatedOn   : 12-05-2026
 * @UpdatedOn   : 12-05-2026
 *
 * @Type        : Class
 * @Layer       : Application Service
 * @Module      : Modules / Engineering / Topology
 * @Package     : dz.sh.hyflo.modules.engineering.topology.application.service
 *
 * @Description : Reads pipeline systems within authorized organization owners.
 */

package dz.sh.hyflo.modules.engineering.topology.application.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Stream;

import dz.sh.hyflo.modules.engineering.topology.domain.model.PipelineSystem;
import dz.sh.hyflo.modules.engineering.topology.infrastructure.persistence.repository.PipelineSystemRepository;
import dz.sh.hyflo.modules.foundation.identity.application.service.OperatingScopeQueryService.ScopeDirectory;
import dz.sh.hyflo.modules.foundation.identity.application.service.OperatingScopeQueryService.SystemScope;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true, propagation = Propagation.MANDATORY)
public class TopologyOperatingScopeService implements ScopeDirectory {
    private final PipelineSystemRepository systems;
    private final dz.sh.hyflo.modules.foundation.organization.application.service.OrganizationUnitScopeService organization;

    public TopologyOperatingScopeService(PipelineSystemRepository systems, dz.sh.hyflo.modules.foundation.organization.application.service.OrganizationUnitScopeService organization) {
        this.systems = systems;
        this.organization = organization;
    }

    @Override
    public List<SystemScope> listForOwners(Set<Long> ownerIds, LocalDate date, long afterId, int limit) {
        if (ownerIds.isEmpty()) return List.of();
        return systems.findOperatingScopes(ownerIds, date, afterId, PageRequest.of(0, limit))
                .stream().map(TopologyOperatingScopeService::scope).toList();
    }

    @Override
    public List<SystemScope> listRestricted(Set<Long> ownerIds, Set<Long> systemIds, LocalDate date, long afterId, int limit) {
        if (ownerIds.isEmpty() || systemIds.isEmpty()) return List.of();
        return systems.findRestrictedOperatingScopes(ownerIds, systemIds, date, afterId, PageRequest.of(0, limit))
                .stream().map(TopologyOperatingScopeService::scope).toList();
    }

    @Override
    public Optional<SystemScope> findForOwners(Set<Long> ownerIds, LocalDate date, long systemId) {
        if (ownerIds.isEmpty()) return Optional.empty();
        return systems.findOperatingScope(ownerIds, date, systemId).map(TopologyOperatingScopeService::scope);
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public void lockTelemetrySystem(long company, long system) {
        var day = LocalDate.now(java.time.ZoneOffset.UTC);
        var row = systems.lockForManagement(system).orElseThrow(() -> new org.springframework.security.access.AccessDeniedException("Access denied"));
        long owner = row.getOwnerOrganizationUnitId();
        if (!organization.eligibleOperatingOwnerIds(company, day).contains(owner)
                || !organization.lockFacilityUnit(company, owner, day)
                || row.getRetirementDate() != null && !row.getRetirementDate().isAfter(day))
            throw new org.springframework.security.access.AccessDeniedException("Access denied");
    }

    private static SystemScope scope(PipelineSystem system) {
        String label = Stream.of(system.getNameEn(), system.getNameFr(), system.getNameAr())
                .filter(name -> name != null && !name.isBlank()).findFirst().orElse(system.getCode());
        return new SystemScope(system.getId(), system.getOwnerOrganizationUnitId(), label);
    }
}
