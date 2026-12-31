/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : OverviewInventoryResponse
 * @CreatedOn   : 12-06-2026
 * @UpdatedOn   : 12-15-2026
 *
 * @Type        : Record
 * @Layer       : API Response
 * @Module      : Modules / Engineering / Topology
 * @Package     : dz.sh.hyflo.modules.engineering.topology.api.response
 *
 * @Description : Carries scoped inventory totals and the inventory date.
 */

package dz.sh.hyflo.modules.engineering.topology.api.response;

import java.time.LocalDate;
import java.util.List;

import dz.sh.hyflo.modules.engineering.topology.application.service.OverviewInventoryService;
import io.swagger.v3.oas.annotations.media.Schema;

import static io.swagger.v3.oas.annotations.media.Schema.RequiredMode.REQUIRED;

public record OverviewInventoryResponse(@Schema(requiredMode = REQUIRED) String scopeId,
        @Schema(requiredMode = REQUIRED) LocalDate asOfDate,
        @Schema(requiredMode = REQUIRED, minimum = "0") long pipelineSystems,
        @Schema(requiredMode = REQUIRED, minimum = "0") long pipelines,
        @Schema(requiredMode = REQUIRED, minimum = "0") long stations,
        @Schema(requiredMode = REQUIRED, minimum = "0") long pumpingStations,
        @Schema(requiredMode = REQUIRED, minimum = "0") long compressionStations,
        @Schema(requiredMode = REQUIRED, minimum = "0") long inletTerminals,
        @Schema(requiredMode = REQUIRED, minimum = "0") long outletTerminals,
        @Schema(requiredMode = REQUIRED) List<ProductCount> productCounts) {

    public record ProductCount(@Schema(nullable = true) String productId,
            @Schema(nullable = true) String productCode, @Schema(nullable = true) String nameAr,
            @Schema(nullable = true) String nameFr, @Schema(nullable = true) String nameEn,
            @Schema(requiredMode = REQUIRED, minimum = "0") long pipelineSystems,
            @Schema(requiredMode = REQUIRED, minimum = "0") long pipelines) {}

    public static List<ProductCount> products(OverviewInventoryService.Inventory inventory) {
        return inventory.productCounts().stream().map(row -> new ProductCount(
                row.productId() == null ? null : row.productId().toString(), row.productCode(),
                row.nameAr(), row.nameFr(), row.nameEn(), row.pipelineSystems(), row.pipelines())).toList();
    }

    public record WorkspaceInventoryBlock(@Schema(requiredMode = REQUIRED) String contextId,
            @Schema(requiredMode = REQUIRED) String label, @Schema(requiredMode = REQUIRED) LocalDate asOfDate,
            @Schema(requiredMode = REQUIRED, minimum = "0") long pipelineSystems,
            @Schema(requiredMode = REQUIRED, minimum = "0") long pipelines,
            @Schema(requiredMode = REQUIRED, minimum = "0") long stations,
            @Schema(requiredMode = REQUIRED, minimum = "0") long pumpingStations,
            @Schema(requiredMode = REQUIRED, minimum = "0") long compressionStations,
            @Schema(requiredMode = REQUIRED, minimum = "0") long inletTerminals,
            @Schema(requiredMode = REQUIRED, minimum = "0") long outletTerminals,
            @Schema(requiredMode = REQUIRED) List<ProductCount> productCounts) {}
    public record WorkspaceInventoryPage(@Schema(requiredMode = REQUIRED) List<WorkspaceInventoryBlock> items,
            @Schema(nullable = true) String nextAfterId) {}

    public static WorkspaceInventoryPage workspace(OverviewInventoryService.WorkspaceInventoryPage result) {
        return new WorkspaceInventoryPage(result.items().stream().map(block -> {
            var inventory = block.inventory();
            return new WorkspaceInventoryBlock(inventory.scopeId(), block.label(), inventory.asOfDate(),
                    inventory.pipelineSystems(), inventory.pipelines(), inventory.stations(),
                    inventory.pumpingStations(), inventory.compressionStations(), inventory.inletTerminals(), inventory.outletTerminals(), products(inventory));
        }).toList(), result.nextAfterId());
    }
}
