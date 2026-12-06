/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : OverviewInventoryService
 * @CreatedOn   : 12-06-2026
 * @UpdatedOn   : 12-06-2026
 *
 * @Type        : Class
 * @Layer       : Application Service
 * @Module      : Modules / Engineering / Topology
 * @Package     : dz.sh.hyflo.modules.engineering.topology.application.service
 *
 * @Description : Aggregates current inventory for an authorized pipeline system.
 */

package dz.sh.hyflo.modules.engineering.topology.application.service;

import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.HashSet;
import java.util.Set;

import dz.sh.hyflo.modules.engineering.assets.application.service.FacilityInventoryService;
import dz.sh.hyflo.modules.engineering.topology.infrastructure.persistence.repository.PipelineRepository;
import dz.sh.hyflo.modules.engineering.topology.infrastructure.persistence.repository.PipelineSystemFacilityRepository;
import dz.sh.hyflo.modules.foundation.identity.application.service.CapabilityManifest;
import dz.sh.hyflo.modules.foundation.identity.application.service.EffectiveAuthorizationService;
import dz.sh.hyflo.modules.foundation.identity.application.service.OperatingScopeQueryService;
import dz.sh.hyflo.modules.foundation.identity.application.service.SessionAuthenticationService.CurrentIdentity;
import dz.sh.hyflo.modules.foundation.organization.application.service.OrganizationUnitScopeService;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OverviewInventoryService {

    private static final String STATION = "STATION";
    private static final String TERMINAL = "TERMINAL";

    private final OperatingScopeQueryService scopes;
    private final EffectiveAuthorizationService authorization;
    private final OrganizationUnitScopeService organization;
    private final PipelineRepository pipelines;
    private final PipelineSystemFacilityRepository systemFacilities;
    private final FacilityInventoryService facilities;

    public OverviewInventoryService(OperatingScopeQueryService scopes, EffectiveAuthorizationService authorization,
            OrganizationUnitScopeService organization, PipelineRepository pipelines,
            PipelineSystemFacilityRepository systemFacilities, FacilityInventoryService facilities) {
        this.scopes = scopes;
        this.authorization = authorization;
        this.organization = organization;
        this.pipelines = pipelines;
        this.systemFacilities = systemFacilities;
        this.facilities = facilities;
    }

    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public Inventory inventory(CurrentIdentity principal, String scopeId) {
        LocalDate date = LocalDate.now(ZoneOffset.UTC);
        var scope = scopes.requireScope(principal, scopeId);
        authorization.requireCompanyPermission(principal, scope.companyId(), CapabilityManifest.OVERVIEW_INVENTORY_READ);
        Set<Long> owners = organization.eligibleOperatingOwnerIds(scope.companyId(), date);
        if (owners.isEmpty()) {
            throw new AccessDeniedException("Access denied");
        }

        var pipelineRows = pipelines.findCurrentInventory(scope.pipelineSystemId(), owners, date);
        Set<Long> departures = new HashSet<>();
        Set<Long> arrivals = new HashSet<>();
        for (var row : pipelineRows) {
            if (row.getDepartureId() != null) {
                departures.add(row.getDepartureId());
            }
            if (row.getArrivalId() != null) {
                arrivals.add(row.getArrivalId());
            }
        }
        Set<Long> facilityIds = new HashSet<>(systemFacilities.findFacilityIds(scope.pipelineSystemId()));
        facilityIds.addAll(departures);
        facilityIds.addAll(arrivals);

        var typeCodes = facilities.currentTypeCodes(facilityIds, owners, date);
        long stations = typeCodes.values().stream().filter(STATION::equals).count();
        long inlets = departures.stream().map(typeCodes::get).filter(TERMINAL::equals).count();
        long outlets = arrivals.stream().map(typeCodes::get).filter(TERMINAL::equals).count();
        return new Inventory(scopeId, date, 1, pipelineRows.size(), stations, inlets, outlets);
    }

    public record Inventory(String scopeId, LocalDate asOfDate, long pipelineSystems, long pipelines,
            long stations, long inletTerminals, long outletTerminals) {}
}
