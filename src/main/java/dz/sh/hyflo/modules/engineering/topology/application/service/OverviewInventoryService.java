/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : OverviewInventoryService
 * @CreatedOn   : 12-06-2026
 * @UpdatedOn   : 12-15-2026
 *
 * @Type        : Class
 * @Layer       : Application Service
 * @Module      : Modules / Engineering / Topology
 * @Package     : dz.sh.hyflo.modules.engineering.topology.application.service
 *
 * @Description : Aggregates current inventory for an authorized pipeline system or company.
 */

package dz.sh.hyflo.modules.engineering.topology.application.service;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.HashSet;
import java.util.HashMap;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Set;

import dz.sh.hyflo.modules.engineering.assets.application.service.FacilityInventoryService;
import dz.sh.hyflo.modules.engineering.assets.application.service.FacilityInventoryService.InventoryClassification;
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

    private final OperatingScopeQueryService scopes;
    private final PipelineSystemRepository systems;
    private final OrganizationUnitScopeService organization;
    private final PipelineRepository pipelines;
    private final PipelineSystemFacilityRepository systemFacilities;
    private final FacilityInventoryService facilities;
    private final TopologyProductReferences productReferences;

    public OverviewInventoryService(OperatingScopeQueryService scopes, PipelineSystemRepository systems,
            OrganizationUnitScopeService organization, PipelineRepository pipelines,
            PipelineSystemFacilityRepository systemFacilities, FacilityInventoryService facilities,
            TopologyProductReferences productReferences) {
        this.scopes = scopes;
        this.systems = systems;
        this.organization = organization;
        this.pipelines = pipelines;
        this.systemFacilities = systemFacilities;
        this.facilities = facilities;
        this.productReferences = productReferences;
    }

    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public Inventory inventory(CurrentIdentity principal, String scopeId) {
        LocalDate date = LocalDate.now(ZoneOffset.UTC);
        if (scopeId != null && scopeId.startsWith("company:")) {
            long companyId = scopes.requireCompanyScope(principal, scopeId, CapabilityManifest.OVERVIEW_INVENTORY_READ);
            return inventory(scopeId, date, eligibleOwners(companyId, date), null);
        }
        var scope = scopes.requireScope(principal, scopeId, CapabilityManifest.OVERVIEW_INVENTORY_READ);
        return inventory(scopeId, date, eligibleOwners(scope.companyId(), date), scope.pipelineSystemId());
    }

    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public WorkspaceInventoryPage workspaceInventory(CurrentIdentity principal, String afterId) {
        Instant now = Instant.now();
        LocalDate date = LocalDate.ofInstant(now, ZoneOffset.UTC);
        var page = scopes.workspaceContexts(principal, CapabilityManifest.OVERVIEW_INVENTORY_READ, now, afterId);
        var items = page.items().stream().map(context -> new WorkspaceInventoryBlock(context.label(),
                inventory(context.contextId(), date, context.owner().ownerIds(), context.systemId()))).toList();
        return new WorkspaceInventoryPage(items, page.nextAfterId());
    }

    private Inventory inventory(String scopeId, LocalDate date, Set<Long> owners, Long systemId) {
        var totals = new InventoryAccumulator();
        if (systemId == null) {
            long afterId = 0;
            var page = PageRequest.of(0, SYSTEM_BATCH_SIZE);
            while (true) {
                List<Long> ids = systems.findCurrentInventorySystemIds(owners, date, afterId, page);
                if (ids.isEmpty()) break;
                totals.addPipelines(pipelines.findCurrentInventoryForSystems(ids, owners, date));
                totals.facilityIds.addAll(systemFacilities.findFacilityIdsForSystems(ids));
                if (ids.size() < SYSTEM_BATCH_SIZE) break;
                afterId = ids.getLast();
            }
        } else {
            totals.addPipelines(pipelines.findCurrentInventory(systemId, owners, date));
            totals.facilityIds.addAll(systemFacilities.findFacilityIds(systemId));
        }
        totals.facilityIds.addAll(totals.departures);
        totals.facilityIds.addAll(totals.arrivals);

        var classifications = facilities.currentClassifications(totals.facilityIds, owners, date);
        var counts = systemId == null ? companyTotals(owners, date)
                : new CompanyTotals(1, totals.pipelineIds.size(),
                        classifications.values().stream().filter(InventoryClassification::pumpingStation).count(),
                        classifications.values().stream().filter(InventoryClassification::compressionStation).count());
        long inlets = totals.departures.stream().map(classifications::get).filter(Objects::nonNull)
                .filter(InventoryClassification::terminal).count();
        long outlets = totals.arrivals.stream().map(classifications::get).filter(Objects::nonNull)
                .filter(InventoryClassification::terminal).count();
        return new Inventory(scopeId, date, counts.pipelineSystems(), counts.pipelines(), counts.stations(),
                counts.pumpingStations(), counts.compressionStations(), inlets, outlets, productCounts(owners, date, systemId));
    }

    private List<ProductCount> productCounts(Set<Long> owners, LocalDate date, Long systemId) {
        var counts = new HashMap<Long, long[]>();
        for (var row : systems.countInventoryByProduct(owners, date, systemId))
            counts.computeIfAbsent(row.getProductId(), ignored -> new long[2])[0] = row.getAssetCount();
        for (var row : pipelines.countCompanyInventoryByProduct(owners, date, systemId))
            counts.computeIfAbsent(row.getProductId(), ignored -> new long[2])[1] = row.getAssetCount();
        var references = productReferences.resolve(counts.keySet());
        return counts.entrySet().stream().map(entry -> {
            var id = entry.getKey();
            var product = id == null ? null : references.get(id);
            return new ProductCount(id, product == null ? null : product.code(),
                    product == null ? null : product.ar(), product == null ? null : product.fr(),
                    product == null ? null : product.en(), entry.getValue()[0], entry.getValue()[1]);
        }).sorted(Comparator.comparing(ProductCount::productCode, Comparator.nullsLast(Comparator.naturalOrder()))
                .thenComparing(ProductCount::productId, Comparator.nullsLast(Comparator.naturalOrder()))).toList();
    }

    public record ProductCount(Long productId, String productCode, String nameAr, String nameFr, String nameEn,
            long pipelineSystems, long pipelines) {}

    // Internal Topology calculation. Caller must have admitted owners within its current read transaction.
    CompanyTotals companyTotals(Set<Long> owners, LocalDate date) {
        if (owners.isEmpty()) throw new AccessDeniedException("Access denied");
        var stations = facilities.countCurrentCompanyStations(owners, date);
        return new CompanyTotals(systems.countCurrentInventorySystems(owners, date),
                pipelines.countCurrentCompanyPipelines(owners, date),
                stations.pumpingStations(), stations.compressionStations());
    }

    record CompanyTotals(long pipelineSystems, long pipelines, long pumpingStations, long compressionStations) {
        long stations() { return pumpingStations + compressionStations; }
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

    public record WorkspaceInventoryBlock(String label, Inventory inventory) {}
    public record WorkspaceInventoryPage(List<WorkspaceInventoryBlock> items, String nextAfterId) {}

    public record Inventory(String scopeId, LocalDate asOfDate, long pipelineSystems, long pipelines,
            long stations, long pumpingStations, long compressionStations, long inletTerminals, long outletTerminals,
            List<ProductCount> productCounts) {}
}
