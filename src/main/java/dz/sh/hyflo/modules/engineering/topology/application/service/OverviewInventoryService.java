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
 * @Description : Aggregates current inventory for an authorized pipeline system or company.
 */

package dz.sh.hyflo.modules.engineering.topology.application.service;

import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import dz.sh.hyflo.modules.engineering.assets.application.service.FacilityInventoryService;
import dz.sh.hyflo.modules.engineering.topology.infrastructure.persistence.repository.PipelineRepository;
import dz.sh.hyflo.modules.engineering.topology.infrastructure.persistence.repository.PipelineSystemFacilityRepository;
import dz.sh.hyflo.modules.foundation.identity.application.service.CapabilityManifest;
import dz.sh.hyflo.modules.engineering.topology.infrastructure.persistence.repository.PipelineSystemRepository;
import dz.sh.hyflo.modules.foundation.identity.application.service.OperatingScopeQueryService;
import dz.sh.hyflo.modules.foundation.identity.application.service.SessionAuthenticationService.CurrentIdentity;
import dz.sh.hyflo.modules.foundation.organization.application.service.OrganizationUnitScopeService;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OverviewInventoryService {

    private static final int SYSTEM_BATCH_SIZE = 500;
    private static final String STATION = "STATION";
    private static final String TERMINAL = "TERMINAL";

    private final OperatingScopeQueryService scopes;
    private final PipelineSystemRepository systems;
    private final OrganizationUnitScopeService organization;
    private final PipelineRepository pipelines;
    private final PipelineSystemFacilityRepository systemFacilities;
    private final FacilityInventoryService facilities;

    public OverviewInventoryService(OperatingScopeQueryService scopes, PipelineSystemRepository systems,
            OrganizationUnitScopeService organization, PipelineRepository pipelines,
            PipelineSystemFacilityRepository systemFacilities, FacilityInventoryService facilities) {
        this.scopes = scopes;
        this.systems = systems;
        this.organization = organization;
        this.pipelines = pipelines;
        this.systemFacilities = systemFacilities;
        this.facilities = facilities;
    }

    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public Inventory inventory(CurrentIdentity principal, String scopeId) {
        LocalDate date = LocalDate.now(ZoneOffset.UTC);
        var totals = new InventoryAccumulator();
        long systemCount;
        Set<Long> owners;
        if (scopeId != null && scopeId.startsWith("company:")) {
            long companyId = scopes.requireCompanyScope(principal, scopeId, CapabilityManifest.OVERVIEW_INVENTORY_READ);
            owners = eligibleOwners(companyId, date);
            systemCount = 0;
            long afterId = 0;
            var page = PageRequest.of(0, SYSTEM_BATCH_SIZE);
            while (true) {
                List<Long> ids = systems.findCurrentInventorySystemIds(owners, date, afterId, page);
                if (ids.isEmpty()) break;
                totals.addPipelines(pipelines.findCurrentInventoryForSystems(ids, owners, date));
                totals.facilityIds.addAll(systemFacilities.findFacilityIdsForSystems(ids));
                systemCount += ids.size();
                if (ids.size() < SYSTEM_BATCH_SIZE) break;
                afterId = ids.getLast();
            }
        } else {
            var scope = scopes.requireScope(principal, scopeId, CapabilityManifest.OVERVIEW_INVENTORY_READ);
            owners = eligibleOwners(scope.companyId(), date);
            systemCount = 1;
            totals.addPipelines(pipelines.findCurrentInventory(scope.pipelineSystemId(), owners, date));
            totals.facilityIds.addAll(systemFacilities.findFacilityIds(scope.pipelineSystemId()));
        }
        totals.facilityIds.addAll(totals.departures);
        totals.facilityIds.addAll(totals.arrivals);

        var typeCodes = facilities.currentTypeCodes(totals.facilityIds, owners, date);
        long stations = typeCodes.values().stream().filter(STATION::equals).count();
        long inlets = totals.departures.stream().map(typeCodes::get).filter(TERMINAL::equals).count();
        long outlets = totals.arrivals.stream().map(typeCodes::get).filter(TERMINAL::equals).count();
        return new Inventory(scopeId, date, systemCount, totals.pipelineIds.size(), stations, inlets, outlets);
    }

    private Set<Long> eligibleOwners(long companyId, LocalDate date) {
        Set<Long> owners = organization.eligibleOperatingOwnerIds(companyId, date);
        if (owners.isEmpty()) throw new AccessDeniedException("Access denied");
        return owners;
    }

    private static final class InventoryAccumulator {
        private final Set<Long> pipelineIds = new HashSet<>();
        private final Set<Long> departures = new HashSet<>();
        private final Set<Long> arrivals = new HashSet<>();
        private final Set<Long> facilityIds = new HashSet<>();

        private void addPipelines(List<PipelineRepository.InventoryPipeline> rows) {
            for (var row : rows) {
                pipelineIds.add(row.getId());
                if (row.getDepartureId() != null) departures.add(row.getDepartureId());
                if (row.getArrivalId() != null) arrivals.add(row.getArrivalId());
            }
        }
    }

    public record Inventory(String scopeId, LocalDate asOfDate, long pipelineSystems, long pipelines,
            long stations, long inletTerminals, long outletTerminals) {}
}
