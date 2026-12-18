/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : NetworkReadResponse
 * @CreatedOn   : 12-06-2026
 * @UpdatedOn   : 12-16-2026
 *
 * @Type        : Class
 * @Layer       : API Response
 * @Module      : Modules / Engineering / Topology
 * @Package     : dz.sh.hyflo.modules.engineering.topology.api.response
 *
 * @Description : Defines the Network graph, facility, pipeline and route geometry responses.
 */

package dz.sh.hyflo.modules.engineering.topology.api.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

import dz.sh.hyflo.modules.engineering.assets.application.service.FacilityClassificationService.SymbolRef;
import dz.sh.hyflo.modules.engineering.assets.application.service.FacilityNetworkReadService.CatalogLabel;
import dz.sh.hyflo.modules.engineering.assets.application.service.FacilityNetworkReadService.FacilityItem;
import dz.sh.hyflo.modules.engineering.topology.application.service.NetworkReadService;
import dz.sh.hyflo.modules.foundation.reference.application.service.GeographicMapPointService;
import dz.sh.hyflo.modules.foundation.identity.application.service.OperatingScopeQueryService;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;

import static io.swagger.v3.oas.annotations.media.Schema.RequiredMode.REQUIRED;

public final class NetworkReadResponse {

    private NetworkReadResponse() {}

    public record Revision(String revisionId, int revisionNumber, Instant publishedAt) {}
    public record GraphicalSymbolReference(@Schema(requiredMode = REQUIRED) String symbolId, @Schema(requiredMode = REQUIRED) String version) {}

    private static GraphicalSymbolReference symbol(SymbolRef ref) {
        return ref == null ? null : new GraphicalSymbolReference(ref.symbolId(), ref.version());
    }

    public record Node(String nodeId, String code, String label, String assetId, @JsonInclude(JsonInclude.Include.ALWAYS) @Schema(requiredMode = REQUIRED, nullable = true) GraphicalSymbolReference graphicalSymbolRef) {}
    public record Connection(String connectionId, String code, String fromNodeId, String toNodeId,
            String connectionTypeCode, String flowDirectionCode) {}
    public record AssetLocation(double latitudeDeg, double longitudeDeg) {}
    public record Asset(String assetId, String code, String label, String facilityTypeCode, AssetLocation location,
            @JsonInclude(JsonInclude.Include.ALWAYS) @Schema(requiredMode = REQUIRED, nullable = true) GraphicalSymbolReference graphicalSymbolRef) {}
    public record Graph(String scopeId, LocalDate asOfDate, Revision latestPublishedRevision, String source,
            List<Node> nodes, List<Connection> connections) {}
    public record SchematicConnection(String connectionId, String code, String fromNodeId, String toNodeId,
            String connectionTypeCode, String flowDirectionCode, String pipelineId,
            @JsonInclude(JsonInclude.Include.ALWAYS) @Schema(requiredMode = REQUIRED, nullable = true) String segmentId) {}
    public record EndpointAttachment(String pipelineId, String pipelineCode, String pipelineLabel,
            String assetId, String role) {}
    public record SchematicFacility(String assetId, String code, String label, String facilityTypeCode,
            @Schema(requiredMode = REQUIRED, allowableValues = {"compressor", "pump", "station", "terminal", "other"}) String markerKind,
            @JsonInclude(JsonInclude.Include.ALWAYS) @Schema(requiredMode = REQUIRED, nullable = true) GraphicalSymbolReference graphicalSymbolRef) {}
    public record Schematic(String scopeId, LocalDate asOfDate, Revision latestPublishedRevision, String source,
            PipelineItem pipeline, List<Node> nodes, List<SchematicConnection> connections,
            List<EndpointAttachment> endpointAttachments, List<SchematicFacility> facilities) {}
    public record AssetPage(String scopeId, LocalDate asOfDate, Revision latestPublishedRevision,
            List<Asset> items, String nextAfterId) {}
    public record AssetDetail(String scopeId, LocalDate asOfDate, Revision latestPublishedRevision, Asset asset) {}

    public record PipelineItem(String pipelineId, String code, String label) {}
    public record PipelinePage(String scopeId, LocalDate asOfDate, Revision latestPublishedRevision,
            List<PipelineItem> items, String nextAfterId) {}
    public record RoutePoint(int sequence, BigDecimal latitudeDeg, BigDecimal longitudeDeg,
            BigDecimal chainageKm, BigDecimal elevationM) {}
    public record RouteSegment(String segmentId, String code, String label, BigDecimal startChainageKm,
            BigDecimal endChainageKm, List<RoutePoint> points) {}
    public record RouteGeometry(String scopeId, LocalDate asOfDate, Revision latestPublishedRevision, PipelineItem pipeline,
            String source, String horizontalReference, String elevationReference, List<RouteSegment> segments) {}

    public record SharedMapFocus(@Schema(requiredMode = REQUIRED) String assetId,
            @ArraySchema(arraySchema = @Schema(requiredMode = REQUIRED), schema = @Schema(type = "string"))
            List<String> facilityIds) {}

    public static SharedMapFocus sharedMapFocus(NetworkReadService.SharedMapFocus result) {
        return new SharedMapFocus(result.assetId(), result.facilityIds().stream()
                .map(NetworkReadResponse::assetId).toList());
    }

    public record SharedMapInventory(@Schema(requiredMode = REQUIRED) LocalDate asOfDate,
            @Schema(requiredMode = REQUIRED, minimum = "0") long pipelineSystems,
            @Schema(requiredMode = REQUIRED, minimum = "0") long pipelines,
            @Schema(requiredMode = REQUIRED, minimum = "0") long stations,
            @Schema(requiredMode = REQUIRED, minimum = "0") long pumpingStations,
            @Schema(requiredMode = REQUIRED, minimum = "0") long compressionStations) {}

    public static SharedMapInventory sharedMapInventory(NetworkReadService.SharedMapInventory result) {
        return new SharedMapInventory(result.asOfDate(), result.pipelineSystems(), result.pipelines(), result.stations(),
                result.pumpingStations(), result.compressionStations());
    }

    public record SharedMapPipeline(String pipelineId, @Schema(requiredMode = Schema.RequiredMode.REQUIRED) String code,
            String label, String pipelineTypeCode, String productCode,
            @Schema(requiredMode = Schema.RequiredMode.REQUIRED) String operationalStatusCode) {}
    public record SharedMapPipelinePage(List<SharedMapPipeline> items, String nextAfterId) {}
    public record SharedMapPoint(BigDecimal latitudeDeg, BigDecimal longitudeDeg) {}
    public record SharedMapSegment(List<SharedMapPoint> points) {}
    public record SharedMapGeometry(String pipelineId, String horizontalReference, List<SharedMapSegment> segments) {}
    public record FacilityCategoryLabel(@Schema(requiredMode = REQUIRED) String code, @Schema(requiredMode = REQUIRED) String label) {}
    @JsonInclude(JsonInclude.Include.ALWAYS)
    public record SharedMapFacility(String assetId, @Schema(requiredMode = REQUIRED) String code,
            String label, AssetLocation location, String facilityTypeCode, List<String> productCodes,
            @Schema(requiredMode = REQUIRED) String facilityTypeLabel,
            @Schema(requiredMode = REQUIRED, nullable = true) FacilityCategoryLabel facilityCategory,
            @Schema(requiredMode = REQUIRED) boolean station, @Schema(requiredMode = REQUIRED) boolean terminal,
            @Schema(requiredMode = REQUIRED) String markerKind,
            @JsonInclude(JsonInclude.Include.ALWAYS) @Schema(requiredMode = REQUIRED, nullable = true) GraphicalSymbolReference graphicalSymbolRef) {}
    public record SharedMapFacilityPage(@ArraySchema(maxItems = 50, arraySchema = @Schema(requiredMode = REQUIRED))
            List<SharedMapFacility> items, @Schema(nullable = true) String nextAfterId) {}
    public record MapPlaceLocation(@Schema(requiredMode = REQUIRED) double latitudeDeg,
            @Schema(requiredMode = REQUIRED) double longitudeDeg) {}
    public record SharedMapPlace(@Schema(requiredMode = REQUIRED) String pointId,
            @Schema(requiredMode = REQUIRED, allowableValues = {"CITY", "INTEREST_ZONE"}) String kind,
            @Schema(requiredMode = REQUIRED) String label, @Schema(requiredMode = REQUIRED) MapPlaceLocation location,
            @Schema(requiredMode = REQUIRED, minimum = "0", maximum = "100") int priority) {}
    @JsonInclude(JsonInclude.Include.ALWAYS)
    public record SharedMapPlaces(@ArraySchema(maxItems = 50, arraySchema = @Schema(requiredMode = REQUIRED))
            List<SharedMapPlace> items,
            @Schema(nullable = true) String nextAfterId) {}

    public static SharedMapPlaces sharedMapPlaces(GeographicMapPointService.PublishedPage result) {
        return new SharedMapPlaces(result.items().stream().map(point -> new SharedMapPlace(point.pointId(),
                point.kind(), point.label(), new MapPlaceLocation(point.location().latitudeDeg(),
                point.location().longitudeDeg()), point.priority())).toList(), result.nextAfterId());
    }

    public static SharedMapPipelinePage sharedMapPipelines(NetworkReadService.SharedMapPipelinePage result) {
        return new SharedMapPipelinePage(result.items().stream()
                .map(item -> new SharedMapPipeline(Long.toString(item.id()), item.code(), item.label(),
                        item.pipelineTypeCode(), item.productCode(), item.operationalStatusCode())).toList(),
                result.nextAfterId() == null ? null : Long.toString(result.nextAfterId()));
    }

    public static SharedMapGeometry sharedMapGeometry(NetworkReadService.SharedMapGeometry result) {
        return new SharedMapGeometry(Long.toString(result.pipelineId()), null, result.segments().stream()
                .map(segment -> new SharedMapSegment(segment.points().stream()
                        .map(point -> new SharedMapPoint(point.latitudeDeg(), point.longitudeDeg())).toList())).toList());
    }

    public static SharedMapFacilityPage sharedMapFacilities(NetworkReadService.SharedMapFacilityPage result) {
        return new SharedMapFacilityPage(result.items().stream().map(item -> {
            var location = item.location();
            var classification = item.classification();
            var category = classification.category();
            return new SharedMapFacility(assetId(item.facility().id()), item.facility().code(), item.facility().label(),
                    location == null ? null : new AssetLocation(location.latitudeDeg(), location.longitudeDeg()),
                    item.facility().facilityTypeCode(), item.productCodes(), classification.typeLabel(),
                    category == null ? null : new FacilityCategoryLabel(category.code(), category.label()),
                    classification.station(), classification.terminal(), classification.markerKind(), symbol(item.facility().graphicalSymbolRef()));
        }).toList(), result.nextAfterId() == null ? null : Long.toString(result.nextAfterId()));
    }

    public record WorkspaceContext(@Schema(requiredMode = REQUIRED) String contextId,
            @Schema(requiredMode = REQUIRED) String label) {}
    public record WorkspaceContextPage(@Schema(requiredMode = REQUIRED) List<WorkspaceContext> items,
            @Schema(nullable = true) String nextAfterId) {}
    public record WorkspaceRouteGeometry(@Schema(requiredMode = REQUIRED) LocalDate asOfDate,
            @Schema(requiredMode = REQUIRED) CompanyPipelineItem pipeline, @Schema(requiredMode = REQUIRED) String source,
            @Schema(nullable = true) String horizontalReference, @Schema(nullable = true) String elevationReference,
            @Schema(requiredMode = REQUIRED) List<RouteSegment> segments,
            @Schema(requiredMode = REQUIRED) List<SystemContext> systemContexts,
            @Schema(requiredMode = REQUIRED) PipelineInformation information,
            @Schema(requiredMode = REQUIRED) List<SegmentDetail> segmentDetails) {}

    public record SegmentFacilityReference(@Schema(requiredMode = REQUIRED) String assetId,
            @Schema(requiredMode = REQUIRED) String code, @Schema(requiredMode = REQUIRED) String label,
            @JsonInclude(JsonInclude.Include.ALWAYS) @Schema(requiredMode = REQUIRED, nullable = true) GraphicalSymbolReference graphicalSymbolRef,
            @JsonInclude(JsonInclude.Include.ALWAYS) @Schema(requiredMode = REQUIRED, nullable = true,
                    description = "Localized name of the endpoint's recorded eligible locality") String localityLabel) {}

    @JsonInclude(JsonInclude.Include.ALWAYS)
    @Schema(name = "WorkspaceSegmentDetail")
    public record SegmentDetail(
            @Schema(requiredMode = REQUIRED) String segmentId,
            @Schema(requiredMode = REQUIRED, description = "Recorded length in kilometres, exact decimal") String lengthKm,
            @Schema(requiredMode = REQUIRED, description = "Recorded start PK in kilometres, exact decimal") String startChainageKm,
            @Schema(requiredMode = REQUIRED, description = "Recorded end PK in kilometres, exact decimal") String endChainageKm,
            @Schema(requiredMode = REQUIRED, description = "Outside diameter in millimetres, exact decimal") String outsideDiameterMm,
            @Schema(requiredMode = REQUIRED, description = "Wall thickness in millimetres, exact decimal") String wallThicknessMm,
            @Schema(requiredMode = REQUIRED, nullable = true, description = "Roughness in millimetres, exact decimal") String roughnessMm,
            @Schema(requiredMode = REQUIRED) CatalogValue operationalStatus,
            @Schema(requiredMode = REQUIRED, nullable = true) String terrainType,
            @Schema(requiredMode = REQUIRED, nullable = true) LocalDate installationDate,
            @Schema(requiredMode = REQUIRED, nullable = true) LocalDate commissioningDate,
            @Schema(requiredMode = REQUIRED, nullable = true) SegmentFacilityReference departureFacility,
            @Schema(requiredMode = REQUIRED, nullable = true) SegmentFacilityReference arrivalFacility) {}
    public record WorkspaceAssetDetail(@Schema(requiredMode = REQUIRED) LocalDate asOfDate,
            @Schema(requiredMode = REQUIRED) CompanyAsset asset,
            @Schema(requiredMode = REQUIRED) List<SystemContext> systemContexts,
            @Schema(requiredMode = REQUIRED) FacilityInformation information) {}

    public record CatalogValue(
            @Schema(requiredMode = REQUIRED) String code,
            @Schema(requiredMode = REQUIRED) String label) {}

    public record PipelineInformation(
            @Schema(requiredMode = REQUIRED) CatalogValue pipelineType,
            @Schema(requiredMode = REQUIRED) CatalogValue operationalStatus,
            @Schema(requiredMode = REQUIRED, nullable = true) String productCode,
            @Schema(requiredMode = REQUIRED, nullable = true) BigDecimal lengthKm,
            @Schema(requiredMode = REQUIRED, nullable = true) String nominalDiameter,
            @Schema(requiredMode = REQUIRED, nullable = true) String nominalThickness,
            @Schema(requiredMode = REQUIRED, nullable = true) String nominalRoughness,
            @Schema(requiredMode = REQUIRED, nullable = true) String nominalConstructionMaterial,
            @Schema(requiredMode = REQUIRED, nullable = true) BigDecimal designMaxPressureBarAbsolute,
            @Schema(requiredMode = REQUIRED, nullable = true) BigDecimal designMinPressureBarAbsolute,
            @Schema(requiredMode = REQUIRED, nullable = true) BigDecimal operatingMaxPressureBarAbsolute,
            @Schema(requiredMode = REQUIRED, nullable = true) BigDecimal operatingMinPressureBarAbsolute,
            @Schema(requiredMode = REQUIRED, nullable = true) BigDecimal designCapacity,
            @Schema(requiredMode = REQUIRED, nullable = true) BigDecimal operatingCapacity,
            @Schema(requiredMode = REQUIRED) String capacityUnitCode,
            @Schema(requiredMode = REQUIRED, nullable = true) LocalDate installationDate,
            @Schema(requiredMode = REQUIRED, nullable = true) LocalDate commissioningDate,
            @JsonInclude(JsonInclude.Include.ALWAYS) @Schema(requiredMode = REQUIRED, nullable = true, type = "string", format = "date") LocalDate decommissioningDate,
            @JsonInclude(JsonInclude.Include.ALWAYS) @Schema(requiredMode = REQUIRED, nullable = true, type = "string", format = "date") LocalDate retirementDate) {}

    public record FacilityInformation(
            @Schema(requiredMode = REQUIRED) String facilityTypeLabel,
            @Schema(requiredMode = REQUIRED, nullable = true) CatalogValue facilityCategory,
            @Schema(requiredMode = REQUIRED) boolean station,
            @Schema(requiredMode = REQUIRED) String markerKind,
            @Schema(requiredMode = REQUIRED) CatalogValue assetStatus,
            @Schema(requiredMode = REQUIRED) List<String> productCodes,
            @Schema(requiredMode = REQUIRED, nullable = true) BigDecimal nominalCapacity,
            @Schema(requiredMode = REQUIRED) String capacityUnitCode,
            @Schema(requiredMode = REQUIRED, nullable = true) LocalDate installationDate,
            @Schema(requiredMode = REQUIRED, nullable = true) LocalDate commissioningDate,
            @JsonInclude(JsonInclude.Include.ALWAYS) @Schema(requiredMode = REQUIRED, nullable = true) GraphicalSymbolReference graphicalSymbolRef) {}

    public record ChildFacility(
            @Schema(requiredMode = REQUIRED) String assetId,
            @Schema(requiredMode = REQUIRED) String code,
            @Schema(requiredMode = REQUIRED) String label,
            @Schema(requiredMode = REQUIRED) CatalogValue facilityType,
            @Schema(requiredMode = REQUIRED) CatalogValue assetStatus,
            @JsonInclude(JsonInclude.Include.ALWAYS) @Schema(requiredMode = REQUIRED, nullable = true) GraphicalSymbolReference graphicalSymbolRef) {}

    public record InstalledEquipment(
            @Schema(requiredMode = REQUIRED) String installationId,
            @Schema(requiredMode = REQUIRED) String equipmentId,
            @Schema(requiredMode = REQUIRED) String code,
            @Schema(requiredMode = REQUIRED) String label,
            @Schema(requiredMode = REQUIRED) CatalogValue equipmentType,
            @Schema(requiredMode = REQUIRED) String modelCode,
            @Schema(requiredMode = REQUIRED) String modelLabel,
            @Schema(requiredMode = REQUIRED) CatalogValue assetStatus,
            @Schema(requiredMode = REQUIRED) LocalDate installationDate,
            @Schema(requiredMode = REQUIRED, nullable = true) LocalDate commissioningDate) {}

    public record ChildFacilityPage(@ArraySchema(maxItems = 50, arraySchema = @Schema(requiredMode = REQUIRED))
            List<ChildFacility> items, @Schema(requiredMode = REQUIRED, nullable = true) String nextAfterId) {}
    public record InstalledEquipmentPage(@ArraySchema(maxItems = 50, arraySchema = @Schema(requiredMode = REQUIRED))
            List<InstalledEquipment> items, @Schema(requiredMode = REQUIRED, nullable = true) String nextAfterId) {}

    public record WorkspaceComposition(
            @Schema(requiredMode = REQUIRED) String assetId,
            @Schema(requiredMode = REQUIRED) LocalDate asOfDate,
            @Schema(requiredMode = REQUIRED) ChildFacilityPage children,
            @Schema(requiredMode = REQUIRED) InstalledEquipmentPage equipment) {}

    public static WorkspaceContextPage workspaceContexts(OperatingScopeQueryService.WorkspaceContextPage result) {
        return new WorkspaceContextPage(result.items().stream()
                .map(item -> new WorkspaceContext(item.contextId(), item.label())).toList(), result.nextAfterId());
    }

    public static WorkspaceRouteGeometry workspaceGeometry(NetworkReadService.WorkspaceRouteGeometry result) {
        var info = result.information();
        var body = new PipelineInformation(catalog(info.pipelineType()), catalog(info.operationalStatus()),
                info.productCode(), info.lengthKm(), info.nominalDiameter(), info.nominalThickness(),
                info.nominalRoughness(), info.nominalConstructionMaterial(), info.designMaxPressureBarAbsolute(),
                info.designMinPressureBarAbsolute(), info.operatingMaxPressureBarAbsolute(),
                info.operatingMinPressureBarAbsolute(), info.designCapacity(), info.operatingCapacity(),
                "CUBIC_METRE_PER_HOUR", info.installationDate(), info.commissioningDate(),
                info.decommissioningDate(), info.retirementDate());
        return new WorkspaceRouteGeometry(result.asOfDate(), companyPipeline(result.pipeline()), "CURRENT_RECORDS",
                null, null, routeSegments(result.segments()), contexts(result.systemContexts()), body,
                result.segmentDetails().stream().map(NetworkReadResponse::segmentDetail).toList());
    }

    private static SegmentDetail segmentDetail(NetworkReadService.SegmentDetail detail) {
        return new SegmentDetail(Long.toString(detail.segmentId()), detail.lengthKm().toPlainString(),
                detail.startChainageKm().toPlainString(), detail.endChainageKm().toPlainString(),
                detail.outsideDiameterMm().toPlainString(), detail.wallThicknessMm().toPlainString(),
                detail.roughnessMm() == null ? null : detail.roughnessMm().toPlainString(),
                catalog(detail.operationalStatus()), detail.terrainType(), detail.installationDate(),
                detail.commissioningDate(), segmentFacility(detail.departureFacility()), segmentFacility(detail.arrivalFacility()));
    }

    private static SegmentFacilityReference segmentFacility(NetworkReadService.SegmentFacility endpoint) {
        if (endpoint == null) return null;
        var facility = endpoint.facility();
        return new SegmentFacilityReference(assetId(facility.id()), facility.code(), facility.label(),
                symbol(facility.graphicalSymbolRef()), endpoint.localityLabel());
    }

    public static WorkspaceAssetDetail workspaceAsset(NetworkReadService.WorkspaceAssetDetail result) {
        var info = result.information();
        var classification = info.classification();
        var category = classification.category();
        var body = new FacilityInformation(classification.typeLabel(),
                category == null ? null : new CatalogValue(category.code(), category.label()), classification.station(),
                classification.markerKind(), catalog(info.assetStatus()), result.productCodes(), info.nominalCapacity(),
                "CUBIC_METRE_PER_HOUR", info.installationDate(), info.commissioningDate(), symbol(classification.graphicalSymbolRef()));
        return new WorkspaceAssetDetail(result.asOfDate(), companyAsset(result.asset()), contexts(result.systemContexts()), body);
    }

    public static WorkspaceComposition workspaceComposition(NetworkReadService.WorkspaceComposition result) {
        var children = result.composition().children();
        var equipment = result.composition().equipment();
        return new WorkspaceComposition(result.assetId(), result.asOfDate(),
                new ChildFacilityPage(children.items().stream().map(child -> new ChildFacility(child.assetId(),
                        child.code(), child.label(), catalog(child.facilityType()), catalog(child.assetStatus()), symbol(child.graphicalSymbolRef()))).toList(),
                        children.nextAfterId()),
                new InstalledEquipmentPage(equipment.items().stream().map(item -> new InstalledEquipment(
                        item.installationId(), item.equipmentId(), item.code(), item.label(), catalog(item.equipmentType()),
                        item.modelCode(), item.modelLabel(), catalog(item.assetStatus()), item.installationDate(),
                        item.commissioningDate())).toList(), equipment.nextAfterId()));
    }

    private static CatalogValue catalog(CatalogLabel value) {
        return new CatalogValue(value.code(), value.label());
    }

    public record SystemContext(@Schema(requiredMode = REQUIRED) String scopeId,
            @Schema(requiredMode = REQUIRED) String label, @Schema(nullable = true) Revision latestPublishedRevision) {}
    public record CompanyPipelineItem(@Schema(requiredMode = REQUIRED) String pipelineId,
            @Schema(requiredMode = REQUIRED) String code, @Schema(requiredMode = REQUIRED) String label,
            @Schema(requiredMode = REQUIRED) String systemScopeId) {}
    public record CompanyAsset(@Schema(requiredMode = REQUIRED) String assetId,
            @Schema(requiredMode = REQUIRED) String code, @Schema(requiredMode = REQUIRED) String label,
            @Schema(requiredMode = REQUIRED) String facilityTypeCode, @Schema(nullable = true) AssetLocation location,
            @Schema(requiredMode = REQUIRED) List<String> systemScopeIds,
            @JsonInclude(JsonInclude.Include.ALWAYS) @Schema(requiredMode = REQUIRED, nullable = true) GraphicalSymbolReference graphicalSymbolRef) {}
    public record CompanyPipelinePage(String scopeId, LocalDate asOfDate, Revision latestPublishedRevision,
            List<CompanyPipelineItem> items, String nextAfterId, List<SystemContext> systemContexts) {}
    public record CompanyAssetPage(String scopeId, LocalDate asOfDate, Revision latestPublishedRevision,
            List<CompanyAsset> items, String nextAfterId, List<SystemContext> systemContexts) {}
    public record CompanyAssetDetail(String scopeId, LocalDate asOfDate, Revision latestPublishedRevision,
            CompanyAsset asset, List<SystemContext> systemContexts) {}
    public record CompanyRouteGeometry(String scopeId, LocalDate asOfDate, Revision latestPublishedRevision,
            CompanyPipelineItem pipeline, String source, String horizontalReference, String elevationReference,
            List<RouteSegment> segments, List<SystemContext> systemContexts) {}

    public static CompanyPipelinePage companyPipelines(NetworkReadService.CompanyPipelinePage result) {
        return new CompanyPipelinePage(result.scopeId(), result.asOfDate(), null,
                result.items().stream().map(NetworkReadResponse::companyPipeline).toList(),
                result.nextAfterId() == null ? null : Long.toString(result.nextAfterId()), contexts(result.systemContexts()));
    }

    public static CompanyAssetPage companyPage(NetworkReadService.CompanyAssetPage result) {
        return new CompanyAssetPage(result.scopeId(), result.asOfDate(), null,
                result.items().stream().map(NetworkReadResponse::companyAsset).toList(),
                result.nextAfterId() == null ? null : Long.toString(result.nextAfterId()), contexts(result.systemContexts()));
    }

    public static CompanyAssetDetail companyDetail(NetworkReadService.CompanyAssetDetail result) {
        return new CompanyAssetDetail(result.scopeId(), result.asOfDate(), null, companyAsset(result.asset()),
                contexts(result.systemContexts()));
    }

    public static CompanyRouteGeometry companyGeometry(NetworkReadService.CompanyRouteGeometry result) {
        return new CompanyRouteGeometry(result.scopeId(), result.asOfDate(), null, companyPipeline(result.pipeline()),
                "CURRENT_RECORDS", null, null, routeSegments(result.segments()), contexts(result.systemContexts()));
    }

    private static CompanyPipelineItem companyPipeline(NetworkReadService.CompanyPipelineItem item) {
        return new CompanyPipelineItem(Long.toString(item.id()), item.code(), item.label(), systemScopeId(item.systemId()));
    }

    private static CompanyAsset companyAsset(NetworkReadService.CompanyAssetItem item) {
        var base = asset(item.asset());
        return new CompanyAsset(base.assetId(), base.code(), base.label(), base.facilityTypeCode(), base.location(),
                item.systemIds().stream().map(NetworkReadResponse::systemScopeId).toList(), base.graphicalSymbolRef());
    }

    private static List<SystemContext> contexts(List<NetworkReadService.SystemContext> contexts) {
        return contexts.stream().map(item -> new SystemContext(systemScopeId(item.systemId()), item.label(),
                revisionValue(item.latestPublishedRevision()))).toList();
    }

    private static String systemScopeId(long id) {
        return "pipeline-system:" + id;
    }

    public static Graph graph(NetworkReadService.Graph result) {
        var context = result.context();
        return new Graph(context.scopeId(), context.asOfDate(), revision(context), "CURRENT_RECORDS",
                result.nodes().stream().map(NetworkReadResponse::node).toList(),
                result.connections().stream().map(edge -> new Connection(Long.toString(edge.id()), edge.code(),
                        Long.toString(edge.fromNodeId()), Long.toString(edge.toNodeId()), edge.connectionTypeCode(),
                        edge.flowDirectionCode())).toList());
    }

    public record WorkspacePlacements(String companyId, String systemScopeId, String pipelineId, LocalDate asOfDate,
            Revision publishedRevision, @Schema(requiredMode = REQUIRED) List<ReachPlacement> placements) {}

    @JsonInclude(JsonInclude.Include.ALWAYS)
    public record ReachPlacement(String pipelineId, String connectionId, String segmentId, String fromNodeId,
            String toNodeId, String startChainageKm, String endChainageKm, boolean root,
            @Schema(nullable = true) String parentConnectionId, @Schema(nullable = true) String junctionNodeId,
            @Schema(nullable = true) String parentTieKm, String entryKm, String exitKm,
            @Schema(allowableValues = {"LOCAL", "CUMULATIVE"}) String chainageBasis,
            @Schema(description = "Signed orientation relative to parent or root axis") int orientation,
            String sourceVersion, Instant recordedAt) {}

    public static WorkspacePlacements placements(NetworkReadService.WorkspacePlacements result) {
        var context = result.context();
        return new WorkspacePlacements(Long.toString(result.companyId()), context.scopeId(),
                Long.toString(result.pipelineId()), context.asOfDate(), revision(context),
                result.placements().stream().map(row -> {
                    boolean root = row.parentConnectionId() == null;
                    return new ReachPlacement(Long.toString(row.pipelineId()), Long.toString(row.connectionId()),
                            Long.toString(row.segmentId()), Long.toString(row.fromNodeId()), Long.toString(row.toNodeId()),
                            row.startKm().toPlainString(), row.endKm().toPlainString(), root,
                            root ? null : row.parentConnectionId().toString(), root ? null : Long.toString(row.fromNodeId()),
                            root ? null : row.parentTieKm().toPlainString(), row.entryKm().toPlainString(),
                            row.exitKm().toPlainString(), row.cumulative() ? "CUMULATIVE" : "LOCAL",
                            row.orientation(), Long.toString(row.sourceVersion()), row.recordedAt());
                }).toList());
    }

    public static Schematic schematic(NetworkReadService.Schematic result) {
        var context = result.context();
        return new Schematic(context.scopeId(), context.asOfDate(), revision(context), "CURRENT_RECORDS",
                result.pipeline() == null ? null : pipeline(result.pipeline()),
                result.nodes().stream().map(NetworkReadResponse::node).toList(),
                result.connections().stream().map(edge -> new SchematicConnection(Long.toString(edge.id()), edge.code(),
                        Long.toString(edge.fromNodeId()), Long.toString(edge.toNodeId()), edge.connectionTypeCode(),
                        edge.flowDirectionCode(), edge.pipelineId() == null ? null : Long.toString(edge.pipelineId()),
                        edge.segmentId() == null ? null : Long.toString(edge.segmentId()))).toList(),
                result.endpointAttachments().stream().map(attachment -> new EndpointAttachment(
                        Long.toString(attachment.pipeline().id()), attachment.pipeline().code(),
                        attachment.pipeline().label(), assetId(attachment.facilityId()), attachment.role())).toList(),
                result.facilities().stream().map(symbol -> {
                    var facility = symbol.facility();
                    return new SchematicFacility(assetId(facility.id()), facility.code(), facility.label(),
                            facility.facilityTypeCode(), symbol.markerKind(), symbol(facility.graphicalSymbolRef()));
                }).toList());
    }

    private static Node node(NetworkReadService.Node node) {
        return new Node(Long.toString(node.id()), node.code(), node.label(),
                node.facilityId() == null ? null : assetId(node.facilityId()), symbol(node.graphicalSymbolRef()));
    }

    public static AssetPage page(NetworkReadService.AssetPage result) {
        var context = result.context();
        return new AssetPage(context.scopeId(), context.asOfDate(), revision(context),
                result.items().stream().map(NetworkReadResponse::asset).toList(),
                result.nextAfterId() == null ? null : Long.toString(result.nextAfterId()));
    }

    public static AssetDetail detail(NetworkReadService.AssetDetail result) {
        var context = result.context();
        return new AssetDetail(context.scopeId(), context.asOfDate(), revision(context), asset(result.asset()));
    }

    public static PipelinePage pipelines(NetworkReadService.PipelinePage result) {
        var context = result.context();
        return new PipelinePage(context.scopeId(), context.asOfDate(), revision(context),
                result.items().stream().map(NetworkReadResponse::pipeline).toList(),
                result.nextAfterId() == null ? null : Long.toString(result.nextAfterId()));
    }

    public static RouteGeometry geometry(NetworkReadService.RouteGeometry result) {
        var context = result.context();
        return new RouteGeometry(context.scopeId(), context.asOfDate(), revision(context), pipeline(result.pipeline()),
                "CURRENT_RECORDS", null, null, routeSegments(result.segments()));
    }

    private static List<RouteSegment> routeSegments(List<NetworkReadService.RouteSegment> segments) {
        return segments.stream().map(segment -> new RouteSegment(Long.toString(segment.id()),
                segment.code(), segment.label(), segment.startChainageKm(), segment.endChainageKm(),
                segment.points().stream().map(point -> new RoutePoint(point.sequence(), point.latitudeDeg(),
                        point.longitudeDeg(), point.chainageKm(), point.elevationM())).toList())).toList();

    }

    private static PipelineItem pipeline(NetworkReadService.PipelineItem item) {
        return new PipelineItem(Long.toString(item.id()), item.code(), item.label());
    }

    private static Revision revision(NetworkReadService.Context context) {
        return revisionValue(context.latestPublishedRevision());
    }

    private static Revision revisionValue(NetworkReadService.Revision revision) {
        return revision == null ? null : new Revision(Long.toString(revision.id()), revision.number(),
                revision.publishedAt());
    }

    private static Asset asset(NetworkReadService.AssetItem item) {
        var facility = item.facility();
        var location = item.location();
        return new Asset(assetId(facility.id()), facility.code(), facility.label(), facility.facilityTypeCode(),
                location == null ? null : new AssetLocation(location.latitudeDeg(), location.longitudeDeg()), symbol(facility.graphicalSymbolRef()));
    }

    private static String assetId(long id) {
        return "facility:" + id;
    }
}
