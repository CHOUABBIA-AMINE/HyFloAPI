/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : NetworkReadService
 * @CreatedOn   : 12-06-2026
 * @UpdatedOn   : 12-16-2026
 *
 * @Type        : Class
 * @Layer       : Application Service
 * @Module      : Modules / Engineering / Topology
 * @Package     : dz.sh.hyflo.modules.engineering.topology.application.service
 *
 * @Description : Coordinates current Network reads and published system references.
 */

package dz.sh.hyflo.modules.engineering.topology.application.service;

import java.math.BigDecimal;
import dz.sh.hyflo.modules.engineering.assets.application.service.FacilityNetworkReadService.CatalogLabel;
import dz.sh.hyflo.modules.engineering.assets.application.service.FacilityNetworkReadService.FacilityInformation;
import dz.sh.hyflo.modules.engineering.assets.application.service.FacilityNetworkReadService.Composition;
import dz.sh.hyflo.modules.engineering.topology.domain.model.Pipeline;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import dz.sh.hyflo.modules.engineering.assets.application.service.FacilityNetworkReadService;
import dz.sh.hyflo.modules.engineering.assets.application.service.FacilityNetworkReadService.FacilityItem;
import dz.sh.hyflo.modules.engineering.topology.domain.model.TopologyReachPlacement;
import dz.sh.hyflo.modules.engineering.topology.infrastructure.persistence.repository.TopologyReachPlacementRepository;
import dz.sh.hyflo.modules.engineering.topology.infrastructure.persistence.repository.CoordinateRepository;
import dz.sh.hyflo.modules.engineering.topology.infrastructure.persistence.repository.PipelineRepository;
import dz.sh.hyflo.modules.engineering.topology.infrastructure.persistence.repository.PipelineRepository.PipelineSummary;
import dz.sh.hyflo.modules.engineering.topology.infrastructure.persistence.repository.PipelineRepository.SchematicPipeline;
import dz.sh.hyflo.modules.engineering.topology.infrastructure.persistence.repository.PipelineSegmentRepository;
import dz.sh.hyflo.modules.engineering.topology.infrastructure.persistence.repository.PipelineSystemFacilityRepository;
import dz.sh.hyflo.modules.engineering.topology.infrastructure.persistence.repository.TopologyConnectionRepository;
import dz.sh.hyflo.modules.engineering.topology.infrastructure.persistence.repository.TopologyConnectionRepository.GraphConnection;
import dz.sh.hyflo.modules.engineering.topology.infrastructure.persistence.repository.TopologyRevisionRepository;
import dz.sh.hyflo.modules.foundation.identity.application.service.AuthenticationService;
import dz.sh.hyflo.modules.foundation.identity.application.service.CapabilityManifest;
import dz.sh.hyflo.modules.engineering.topology.infrastructure.persistence.repository.PipelineSystemRepository;
import dz.sh.hyflo.modules.foundation.identity.application.service.OperatingScopeQueryService;
import dz.sh.hyflo.modules.foundation.identity.application.service.SessionAuthenticationService.CurrentIdentity;
import dz.sh.hyflo.modules.foundation.organization.application.service.OrganizationUnitScopeService;
import dz.sh.hyflo.modules.foundation.reference.application.service.LocationService;
import dz.sh.hyflo.modules.foundation.reference.application.service.LocationService.LocationCoordinates;
import dz.sh.hyflo.modules.foundation.reference.application.service.GeographicMapPointService;
import dz.sh.hyflo.modules.engineering.assets.application.service.FacilityClassificationService.Classification;
import dz.sh.hyflo.modules.engineering.assets.application.service.FacilityClassificationService.SymbolRef;
import dz.sh.hyflo.modules.foundation.reference.application.service.ProductService;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
public class NetworkReadService {

    private static final int SYSTEM_BATCH_SIZE = 500;
    private static final int GRAPH_LIMIT = 500;
    private static final int ASSET_LIMIT = 50;
    private static final int PIPELINE_PAGE_LIMIT = 50;
    private static final int ROUTE_SEGMENT_LIMIT = 500;
    private static final int ROUTE_POINT_LIMIT = 10_000;
    private static final String ASSET_PREFIX = "facility:";

    private final OperatingScopeQueryService scopes;
    private final PipelineSystemRepository systems;
    private final OrganizationUnitScopeService organization;
    private final TopologyConnectionRepository connections;
    private final TopologyRevisionRepository revisions;
    private final PipelineSystemFacilityRepository systemFacilities;
    private final PipelineRepository pipelines;
    private final PipelineSegmentRepository segments;
    private final CoordinateRepository coordinates;
    private final FacilityNetworkReadService facilities;
    private final LocationService locations;
    private final ProductService products;
    private final AuthenticationService authentication;
    private final GeographicMapPointService mapPoints;
    private final OverviewInventoryService inventory;
    private final TopologyReachPlacementRepository placements;

    public NetworkReadService(OperatingScopeQueryService scopes, PipelineSystemRepository systems,
            OrganizationUnitScopeService organization, TopologyConnectionRepository connections,
            TopologyRevisionRepository revisions, PipelineSystemFacilityRepository systemFacilities,
            PipelineRepository pipelines, PipelineSegmentRepository segments, CoordinateRepository coordinates,
            FacilityNetworkReadService facilities, LocationService locations, ProductService products,
            AuthenticationService authentication, GeographicMapPointService mapPoints, OverviewInventoryService inventory,
            TopologyReachPlacementRepository placements) {
        this.placements = placements;
        this.scopes = scopes;
        this.systems = systems;
        this.organization = organization;
        this.connections = connections;
        this.revisions = revisions;
        this.systemFacilities = systemFacilities;
        this.pipelines = pipelines;
        this.segments = segments;
        this.coordinates = coordinates;
        this.facilities = facilities;
        this.locations = locations;
        this.products = products;
        this.authentication = authentication;
        this.mapPoints = mapPoints;
        this.inventory = inventory;
    }

    public Graph graph(CurrentIdentity principal, String scopeId) {
        var read = authorize(principal, scopeId);
        var rows = graphRows(read, null);
        var visible = currentFacilityItems(graphFacilityIds(rows), read);
        return buildGraph(context(read, scopeId), rows, visible);
    }

    public Schematic schematic(CurrentIdentity principal, String scopeId, String pipelineId) {
        var read = authorize(principal, scopeId);
        SchematicPipeline selected = pipelineId == null ? null
                : pipelines.findCurrentSchematicPipeline(read.systemId(), read.owners(), read.date(),
                        protectedId(pipelineId)).orElseThrow(NetworkReadService::denied);
        return schematic(read, scopeId, selected);
    }

    private Schematic schematic(ScopeRead read, String scopeId, SchematicPipeline selected) {
        var rows = graphRows(read, selected == null ? null : selected.getId());
        var endpointPipelines = selected == null
                ? pipelines.findCurrentSchematicEndpoints(read.systemId(), read.owners(), read.date(),
                        PageRequest.of(0, GRAPH_LIMIT + 1))
                : List.of(selected);
        if (endpointPipelines.size() > GRAPH_LIMIT) {
            throw new IllegalStateException("Network endpoint declarations exceed the supported size");
        }

        var candidateIds = graphFacilityIds(rows);
        for (var pipeline : endpointPipelines) {
            addId(candidateIds, pipeline.getDepartureId());
            addId(candidateIds, pipeline.getArrivalId());
        }
        var visible = currentFacilityItems(candidateIds, read);
        var graph = buildGraph(context(read, scopeId), rows, visible);
        var nodes = graph.nodes().stream().sorted(Comparator.comparingLong(Node::id)).toList();
        var referenced = new TreeSet<Long>();
        for (var node : nodes) {
            addId(referenced, node.facilityId());
        }

        var attachments = new ArrayList<EndpointAttachment>();
        for (var pipeline : endpointPipelines) {
            addEndpoint(attachments, referenced, visible, pipeline, pipeline.getDepartureId(), "DEPARTURE");
            addEndpoint(attachments, referenced, visible, pipeline, pipeline.getArrivalId(), "ARRIVAL");
        }
        var referencedFacilities = referenced.stream().map(visible::get).toList();
        var typeCodes = referencedFacilities.stream().map(FacilityItem::facilityTypeCode).distinct().sorted().toList();
        Map<String, Classification> classifications = new HashMap<>();
        for (int i = 0; i < typeCodes.size(); i += ASSET_LIMIT) {
            classifications.putAll(facilities.recordedClassifications(
                    Set.copyOf(typeCodes.subList(i, Math.min(i + ASSET_LIMIT, typeCodes.size()))), "en"));
        }
        var symbols = referencedFacilities.stream().map(facility -> new SchematicFacility(facility,
                classifications.getOrDefault(facility.facilityTypeCode(),
                        Classification.unclassified(facility.facilityTypeCode())).markerKind())).toList();
        return new Schematic(graph.context(), selected == null ? null : pipelineItem(selected), nodes,
                graph.connections(), List.copyOf(attachments), symbols);
    }

    private List<GraphConnection> graphRows(ScopeRead read, Long pipelineId) {
        var page = PageRequest.of(0, GRAPH_LIMIT + 1);
        var rows = pipelineId == null
                ? connections.findGraphConnections(read.systemId(), read.owners(), read.date(), page)
                : connections.findPipelineGraphConnections(read.systemId(), read.owners(), read.date(), pipelineId, page);
        if (rows.size() > GRAPH_LIMIT) {
            throw new IllegalStateException("Network graph exceeds the supported size");
        }
        return rows;
    }

    private static Set<Long> graphFacilityIds(List<GraphConnection> rows) {
        Set<Long> candidateIds = new HashSet<>();
        for (var row : rows) {
            addId(candidateIds, row.getFromFacilityId());
            addId(candidateIds, row.getToFacilityId());
        }
        return candidateIds;
    }

    private static Graph buildGraph(Context context, List<GraphConnection> rows, Map<Long, FacilityItem> visible) {
        var nodes = new LinkedHashMap<Long, Node>();
        var edges = new ArrayList<Connection>();
        for (var row : rows) {
            if (!canShow(row.getFromFacilityId(), visible.keySet()) || !canShow(row.getToFacilityId(), visible.keySet())) {
                continue;
            }
            nodes.putIfAbsent(row.getFromNodeId(), new Node(row.getFromNodeId(), row.getFromNodeCode(),
                    row.getFromNodeLabel(), row.getFromFacilityId(), symbolRef(visible, row.getFromFacilityId())));
            nodes.putIfAbsent(row.getToNodeId(), new Node(row.getToNodeId(), row.getToNodeCode(),
                    row.getToNodeLabel(), row.getToFacilityId(), symbolRef(visible, row.getToFacilityId())));
            edges.add(new Connection(row.getConnectionId(), row.getCode(), row.getFromNodeId(),
                    row.getToNodeId(), row.getConnectionTypeCode(), row.getFlowDirectionCode(), row.getPipelineId(),
                    row.getSegmentId()));
        }
        return new Graph(context, List.copyOf(nodes.values()), List.copyOf(edges));
    }

    private static SymbolRef symbolRef(Map<Long, FacilityItem> visible, Long id) {
        var facility = id == null ? null : visible.get(id);
        return facility == null ? null : facility.graphicalSymbolRef();
    }

    private static void addEndpoint(List<EndpointAttachment> attachments, Set<Long> referenced,
            Map<Long, FacilityItem> visible, SchematicPipeline pipeline, Long facilityId, String role) {
        if (facilityId != null && visible.containsKey(facilityId)) {
            referenced.add(facilityId);
            attachments.add(new EndpointAttachment(pipelineItem(pipeline), facilityId, role));
        }
    }

    public AssetPage assets(CurrentIdentity principal, String scopeId, String query, String afterId) {
        var read = authorize(principal, scopeId);
        String term = query == null ? "" : query.strip();
        if (term.length() > 100) {
            throw invalidSearch();
        }
        term = term.toLowerCase(Locale.ROOT);
        long after = afterId == null ? 0 : positiveId(afterId);
        var candidates = new ArrayList<>(facilityMembership(read).tailSet(after, false));
        var items = new ArrayList<FacilityItem>();
        for (int i = 0; i < candidates.size(); i += FacilityNetworkReadService.BATCH_SIZE) {
            var batch = facilities.currentFacilities(candidates.subList(i,
                    Math.min(i + FacilityNetworkReadService.BATCH_SIZE, candidates.size())), read.owners(), read.date());
            for (var item : batch) {
                if (matches(item, term)) {
                    if (items.size() == ASSET_LIMIT) {
                        return new AssetPage(context(read, scopeId), locatedAssets(items),
                                items.getLast().id());
                    }
                    items.add(item);
                }
            }
        }
        return new AssetPage(context(read, scopeId), locatedAssets(items), null);
    }

    public AssetDetail asset(CurrentIdentity principal, String scopeId, String assetId) {
        var read = authorize(principal, scopeId);
        long id = facilityId(assetId);
        if (!facilityMembership(read).contains(id)) {
            throw denied();
        }
        var result = facilities.currentFacilities(List.of(id), read.owners(), read.date())
                .stream().findFirst().orElseThrow(NetworkReadService::denied);
        return new AssetDetail(context(read, scopeId), locatedAssets(List.of(result)).getFirst());
    }

    private List<AssetItem> locatedAssets(List<FacilityItem> items) {
        var ids = items.stream().map(FacilityItem::locationId)
                .filter(id -> id != null && id > 0).collect(Collectors.toSet());
        var coordinatesById = locations.recordedCoordinates(ids);
        return items.stream().map(item -> new AssetItem(item,
                item.locationId() == null ? null : coordinatesById.get(item.locationId()))).toList();
    }

    public PipelinePage pipelines(CurrentIdentity principal, String scopeId, String afterId) {
        var read = authorize(principal, scopeId);
        long after = afterId == null ? 0 : positiveId(afterId);
        var rows = pipelines.findCurrentNetworkPage(read.systemId(), read.owners(), read.date(), after,
                PageRequest.of(0, PIPELINE_PAGE_LIMIT + 1));
        boolean hasMore = rows.size() > PIPELINE_PAGE_LIMIT;
        var items = rows.stream().limit(PIPELINE_PAGE_LIMIT).map(NetworkReadService::pipelineItem).toList();
        return new PipelinePage(context(read, scopeId), items, hasMore ? items.getLast().id() : null);
    }

    public RouteGeometry geometry(CurrentIdentity principal, String scopeId, String pipelineId) {
        var read = authorize(principal, scopeId);
        long id = protectedId(pipelineId);
        var pipeline = pipelines.findCurrentNetworkPipeline(read.systemId(), read.owners(), read.date(), id)
                .map(NetworkReadService::pipelineItem).orElseThrow(NetworkReadService::denied);
        return new RouteGeometry(context(read, scopeId), pipeline, routeSegments(id, read.date()));
    }

    private List<RouteSegment> routeSegments(long id, LocalDate date) {
        return routeSegments(segments.findCurrentRouteSegments(id, date, PageRequest.of(0, ROUTE_SEGMENT_LIMIT + 1)));
    }

    private List<RouteSegment> routeSegments(List<? extends PipelineSegmentRepository.RouteSegmentRow> rows) {
        if (rows.size() > ROUTE_SEGMENT_LIMIT) {
            throw new IllegalStateException("Network route exceeds the supported segment count");
        }
        if (rows.isEmpty()) {
            return List.of();
        }

        var segmentIds = rows.stream().map(PipelineSegmentRepository.RouteSegmentRow::getId).toList();
        var points = coordinates.findRoutePoints(segmentIds, PageRequest.of(0, ROUTE_POINT_LIMIT + 1));
        if (points.size() > ROUTE_POINT_LIMIT) {
            throw new IllegalStateException("Network route exceeds the supported point count");
        }
        var bySegment = new HashMap<Long, List<RoutePoint>>();
        for (var point : points) {
            bySegment.computeIfAbsent(point.getSegmentId(), ignored -> new ArrayList<>())
                    .add(new RoutePoint(point.getPointSequence(), point.getLatitudeDeg(), point.getLongitudeDeg(),
                            point.getChainageKm(), point.getElevationM()));
        }
        return rows.stream().map(row -> new RouteSegment(row.getId(), row.getCode(), row.getLabel(),
                row.getStartChainageKm(), row.getEndChainageKm(),
                List.copyOf(bySegment.getOrDefault(row.getId(), List.of())))).toList();
    }

    public SharedMapFocus sharedMapFocus(CurrentIdentity principal, String assetId) {
        var read = authorizeSharedMap(principal);
        if (assetId != null && assetId.startsWith(ASSET_PREFIX)) {
            long id = facilityId(assetId);
            if (facilities.currentFacilities(List.of(id), read.owners(), read.date()).isEmpty()) {
                throw denied();
            }
            return new SharedMapFocus(assetId, List.of(id));
        }
        if (assetId == null || !assetId.startsWith("pipeline:")) throw denied();
        long id = protectedId(assetId.substring("pipeline:".length()));
        var pipeline = pipelines.findCompanyFocusPipeline(read.owners(), read.date(), id)
                .orElseThrow(NetworkReadService::denied);
        var candidates = new TreeSet<Long>();
        addId(candidates, pipeline.getDepartureId());
        addId(candidates, pipeline.getArrivalId());
        for (var endpoints : segments.findCurrentFocusEndpoints(id, read.date())) {
            addId(candidates, endpoints.getDepartureId());
            addId(candidates, endpoints.getArrivalId());
        }
        for (var endpoints : connections.findCompanyFocusEndpoints(read.owners(), read.date(), id)) {
            addId(candidates, endpoints.getFromFacilityId());
            addId(candidates, endpoints.getToFacilityId());
        }
        var admitted = currentFacilityItems(candidates, read.owners(), read.date());
        return new SharedMapFocus(assetId, candidates.stream().filter(admitted::containsKey).toList());
    }

    public record SharedMapFocus(String assetId, List<Long> facilityIds) {}

    public SharedMapInventory sharedMapInventory(CurrentIdentity principal) {
        var read = authorizeSharedMap(principal);
        var totals = inventory.companyTotals(read.owners(), read.date());
        return new SharedMapInventory(read.date(), totals.pipelineSystems(), totals.pipelines(), totals.stations(),
                totals.pumpingStations(), totals.compressionStations());
    }

    public record SharedMapInventory(LocalDate asOfDate, long pipelineSystems, long pipelines,
            long stations, long pumpingStations, long compressionStations) {}

    public SharedMapPipelinePage sharedMapPipelines(CurrentIdentity principal, String afterId) {
        var read = authorizeSharedMap(principal);
        long after = afterId == null ? 0 : positiveId(afterId);
        var rows = pipelines.findSharedMapPage(read.owners(), read.date(), after,
                PageRequest.of(0, PIPELINE_PAGE_LIMIT + 1));
        var visible = rows.stream().limit(PIPELINE_PAGE_LIMIT).toList();
        var ids = visible.stream().map(row -> row.getProductId())
                .filter(id -> id != null && id > 0).collect(Collectors.toSet());
        var codes = products.activeCodes(ids);
        var items = visible.stream().map(row -> new SharedMapPipelineItem(row.getId(), row.getCode(), row.getLabel(),
                row.getPipelineTypeCode(), row.getProductId() == null || row.getProductId() <= 0
                        ? null : codes.get(row.getProductId()), row.getOperationalStatusCode())).toList();
        return new SharedMapPipelinePage(items, rows.size() > PIPELINE_PAGE_LIMIT ? items.getLast().id() : null);
    }

    public SharedMapGeometry sharedMapGeometry(CurrentIdentity principal, String pipelineId) {
        var read = authorizeSharedMap(principal);
        long id = protectedId(pipelineId);
        if (pipelines.findCompanyNetworkPipeline(read.owners(), read.date(), id).isEmpty()) {
            throw denied();
        }

        var route = routeSegments(id, read.date());
        List<RouteSegment> drawable = route.stream().anyMatch(segment -> !segment.points().isEmpty()) ? route : List.of();
        return new SharedMapGeometry(id, drawable);
    }

    public GeographicMapPointService.PublishedPage sharedMapPlaces(CurrentIdentity principal, String afterId, String language) {
        authorizeSharedMap(principal);
        return mapPoints.published(afterId, mapLanguage(language));
    }

    public SharedMapFacilityPage sharedMapFacilities(CurrentIdentity principal, String afterId, String language) {
        var read = authorizeSharedMap(principal);
        String requestedLanguage = mapLanguage(language);
        long after = afterId == null ? 0 : positiveId(afterId);
        var page = facilities.currentCompanyMapFacilities(read.owners(), read.date(), after);
        return new SharedMapFacilityPage(classifiedMapFacilities(page.items(), requestedLanguage), page.nextAfterId());
    }

    private static String mapLanguage(String language) {
        if (language == null) return "en";
        if (!Set.of("en", "fr", "ar").contains(language)) throw new IllegalArgumentException("Invalid map language");
        return language;
    }

    private List<SharedMapFacilityItem> classifiedMapFacilities(List<FacilityItem> items, String language) {
        var typeCodes = items.stream().map(FacilityItem::facilityTypeCode).collect(Collectors.toSet());
        var classification = facilities.recordedClassifications(typeCodes, language);
        var facilityIds = items.stream().map(FacilityItem::id).collect(Collectors.toSet());
        var byFacility = facilities.recordedProductIds(facilityIds);
        var productIds = byFacility.values().stream().flatMap(Set::stream)
                .filter(id -> id != null && id > 0).collect(Collectors.toSet());
        var codes = products.activeCodes(productIds);
        return locatedAssets(items).stream().map(asset -> {
            var productCodes = byFacility.getOrDefault(asset.facility().id(), Set.of()).stream()
                    .filter(id -> id != null && id > 0).map(codes::get)
                    .filter(code -> code != null).distinct().sorted().toList();
            String typeCode = asset.facility().facilityTypeCode();
            return new SharedMapFacilityItem(asset.facility(), asset.location(), productCodes,
                    classification.getOrDefault(typeCode, Classification.unclassified(typeCode)));
        }).toList();
    }

    private CompanyRead authorizeSharedMap(CurrentIdentity principal) {
        var profile = authentication.ownProfile(principal);
        if (!"HUMAN".equals(profile.userTypeCode())) throw denied();

        Instant now = Instant.now();
        LocalDate date = LocalDate.ofInstant(now, ZoneOffset.UTC);
        var owners = organization.eligibleOperatingOwnerIds(profile.companyId(), date);
        if (owners.isEmpty()) throw denied();
        return new CompanyRead(owners, date, now);
    }

    public record SharedMapPipelineItem(long id, String code, String label, String pipelineTypeCode, String productCode,
            String operationalStatusCode) {}
    public record SharedMapPipelinePage(List<SharedMapPipelineItem> items, Long nextAfterId) {}
    public record SharedMapGeometry(long pipelineId, List<RouteSegment> segments) {}
    public record SharedMapFacilityItem(FacilityItem facility, LocationCoordinates location, List<String> productCodes,
            Classification classification) {}
    public record SharedMapFacilityPage(List<SharedMapFacilityItem> items, Long nextAfterId) {}

    public OperatingScopeQueryService.WorkspaceContextPage workspaceContexts(CurrentIdentity principal, String afterId) {
        return scopes.workspaceContexts(principal, CapabilityManifest.NETWORK_READ, Instant.now(), afterId);
    }

    public WorkspaceRouteGeometry workspaceGeometry(CurrentIdentity principal, String pipelineId, String language) {
        var match = findWorkspacePipeline(principal, pipelineId);
        var read = match.admission();
        var item = match.pipeline();
        String locale = mapLanguage(language);
        var type = item.getPipelineType();
        var status = item.getOperationalStatus();
        Long product = item.getPipelineSystem().getProductId();
        var information = new PipelineInformation(
                CatalogLabel.localized(type.getCode(), type.getNameEn(), type.getNameFr(), type.getNameAr(), locale),
                CatalogLabel.localized(status.getCode(), status.getNameEn(), status.getNameFr(), status.getNameAr(), locale),
                product == null ? null : products.activeCodes(Set.of(product)).get(product),
                item.getLengthKm(), item.getNominalDiameter(), item.getNominalThickness(), item.getNominalRoughness(),
                item.getNominalConstructionMaterial(), item.getDesignMaxPressureBarAbsolute(), item.getDesignMinPressureBarAbsolute(),
                item.getOperatingMaxPressureBarAbsolute(), item.getOperatingMinPressureBarAbsolute(),
                item.getDesignCapacity(), item.getOperatingCapacity(), item.getInstallationDate(), item.getCommissioningDate(),
                item.getDecommissioningDate(), item.getRetirementDate());
        long system = item.getPipelineSystem().getId();
        var rows = segments.findCurrentWorkspaceSegments(read.id(), read.date(), PageRequest.of(0, ROUTE_SEGMENT_LIMIT + 1));
        var route = routeSegments(rows);
        var candidateIds = new HashSet<Long>();
        for (var row : rows) {
            addId(candidateIds, row.getDepartureFacilityId());
            addId(candidateIds, row.getArrivalFacilityId());
        }
        var scope = new ScopeRead(system, read.owners(), read.date(), read.now());
        if (!candidateIds.isEmpty()) {
            candidateIds.retainAll(facilityMembership(scope));
        }
        var visible = currentFacilityItems(candidateIds, scope);
        var locationIds = visible.values().stream().map(FacilityItem::locationId)
                .filter(id -> id != null && id > 0).distinct().sorted().toList();
        var localityLabels = new HashMap<Long, String>();
        for (int start = 0; start < locationIds.size(); start += LocationService.LOCATION_BATCH_LIMIT) {
            var batch = locationIds.subList(start, Math.min(start + LocationService.LOCATION_BATCH_LIMIT, locationIds.size()));
            localityLabels.putAll(locations.recordedLocalityLabels(Set.copyOf(batch), locale));
        }
        var details = rows.stream().map(row -> new SegmentDetail(row.getId(), row.getLengthKm(),
                row.getStartChainageKm(), row.getEndChainageKm(), row.getOutsideDiameterMm(), row.getWallThicknessMm(),
                row.getRoughnessMm(), CatalogLabel.localized(row.getStatusCode(), row.getStatusNameEn(),
                        row.getStatusNameFr(), row.getStatusNameAr(), locale),
                row.getTerrainType(), row.getInstallationDate(), row.getCommissioningDate(),
                segmentFacility(visible.get(row.getDepartureFacilityId()), localityLabels),
                segmentFacility(visible.get(row.getArrivalFacilityId()), localityLabels))).toList();
        return new WorkspaceRouteGeometry(read.date(), new CompanyPipelineItem(item.getId(), item.getCode(), item.getName(), system),
                route, workspaceContexts(read), information, details);
    }

    private static SegmentFacility segmentFacility(FacilityItem facility, Map<Long, String> localityLabels) {
        return facility == null ? null : new SegmentFacility(facility,
                facility.locationId() == null ? null : localityLabels.get(facility.locationId()));
    }

    public record ReachPlacement(long pipelineId, long connectionId, long segmentId,
            long fromNodeId, long toNodeId, BigDecimal startKm, BigDecimal endKm,
            Long parentConnectionId, BigDecimal parentTieKm, BigDecimal entryKm, BigDecimal exitKm,
            boolean cumulative, int orientation, long sourceVersion, Instant recordedAt) {}

    public record WorkspacePlacements(Context context, long companyId, long pipelineId, List<ReachPlacement> placements) {}

    public WorkspacePlacements workspacePlacements(CurrentIdentity principal, String pipelineId) {
        var match = findWorkspacePipeline(principal, pipelineId);
        var read = match.admission();
        long system = match.pipeline().getPipelineSystem().getId();
        var scope = new ScopeRead(system, read.owners(), read.date(), read.now());
        // A parent can belong to another eligible pipeline in the same admitted system.
        var rows = graphRows(scope, null);
        var graph = buildGraph(context(scope, "pipeline-system:" + system), rows,
                currentFacilityItems(graphFacilityIds(rows), scope));
        var eligible = graph.connections().stream()
                .filter(edge -> edge.segmentId() != null && edge.pipelineId() != null)
                .collect(Collectors.toMap(Connection::id, edge -> edge));
        var active = new HashMap<Long, TopologyReachPlacement>();
        if (!eligible.isEmpty()) {
            var bindings = placements.current(read.companyId(), system, read.owners(), eligible.keySet());
            var ids = bindings.stream().map(b -> b.getTopologyConnection().getPipelineSegment().getId()).distinct().toList();
            var surveys = placementSurveys(ids);
            for (var binding : bindings) {
                var connection = binding.getTopologyConnection();
                var edge = eligible.get(connection.getId());
                if (edge != null && edge.segmentId().equals(connection.getPipelineSegment().getId())
                        && edge.pipelineId().equals(connection.getPipelineSegment().getPipeline().getId())
                        && edge.fromNodeId() == connection.getFromTopologyNode().getId()
                        && edge.toNodeId() == connection.getToTopologyNode().getId()
                        && binding.matches(read.companyId(), surveys.getOrDefault(edge.segmentId(), List.of()))) {
                    active.put(binding.getId(), binding);
                }
            }
        }
        var result = new TreeMap<Long, ReachPlacement>();
        for (var binding : active.values()) {
            if (binding.getTopologyConnection().getPipelineSegment().getPipeline().getId() != read.id()) continue;
            appendCompleteChain(binding, active, result);
        }
        return new WorkspacePlacements(graph.context(), read.companyId(), read.id(), List.copyOf(result.values()));
    }

    private Map<Long, List<TopologyReachPlacement.Sample>> placementSurveys(List<Long> ids) {
        if (ids.isEmpty()) return Map.of();
        if (ids.size() > ROUTE_SEGMENT_LIMIT) throw new IllegalStateException("Placement segment limit exceeded");
        var points = coordinates.findRoutePoints(ids, PageRequest.of(0, ROUTE_POINT_LIMIT + 1));
        if (points.size() > ROUTE_POINT_LIMIT) throw new IllegalStateException("Placement point limit exceeded");
        var surveys = new HashMap<Long, List<TopologyReachPlacement.Sample>>();
        for (var point : points) {
            surveys.computeIfAbsent(point.getSegmentId(), ignored -> new ArrayList<>())
                    .add(new TopologyReachPlacement.Sample(point.getPointSequence(), point.getLatitudeDeg(),
                            point.getLongitudeDeg(), point.getChainageKm(), point.getElevationM()));
        }
        return surveys;
    }

    private static void appendCompleteChain(TopologyReachPlacement current, Map<Long, TopologyReachPlacement> active,
            Map<Long, ReachPlacement> result) {
        var chain = new HashMap<Long, ReachPlacement>();
        while (current != null) {
            var connection = current.getTopologyConnection();
            if (result.containsKey(connection.getId())) break;
            var segment = connection.getPipelineSegment();
            var reference = current.getTopologyReachPlacement();
            var parent = reference == null ? null : active.get(reference.getId());
            if (chain.containsKey(connection.getId()) || !current.attachesTo(parent)) return;
            chain.put(connection.getId(), new ReachPlacement(segment.getPipeline().getId(), connection.getId(),
                    segment.getId(), connection.getFromTopologyNode().getId(), connection.getToTopologyNode().getId(),
                    segment.getStartPointKm(), segment.getEndPointKm(),
                    parent == null ? null : parent.getTopologyConnection().getId(), current.getParentTieKm(),
                    current.getEntryKm(), current.getExitKm(), current.isCumulative(), current.getOrientation(),
                    current.getSourceVersion(), current.getRecordedAt()));
            current = parent;
        }
        // Only publish a chain after reaching an explicit root or an already verified ancestor.
        result.putAll(chain);
    }

    public Schematic workspaceSchematic(CurrentIdentity principal, String pipelineId) {
        var match = findWorkspacePipeline(principal, pipelineId);
        var read = match.admission();
        long system = match.pipeline().getPipelineSystem().getId();
        var selected = pipelines.findCurrentSchematicPipeline(system, read.owners(), read.date(), read.id())
                .orElseThrow(NetworkReadService::denied);
        return schematic(new ScopeRead(system, read.owners(), read.date(), read.now()), "pipeline-system:" + system, selected);
    }

    public WorkspaceAssetDetail workspaceAsset(CurrentIdentity principal, String assetId, String language) {
        var match = findWorkspaceFacility(principal, assetId);
        var read = match.admission();
        var item = new CompanyAssetItem(locatedAssets(List.of(match.item())).getFirst(), read.systems().stream().sorted().toList());
        var info = facilities.workspaceInformation(read.id(), read.owners(), read.date(), mapLanguage(language));
        var productIds = facilities.recordedProductIds(Set.of(read.id())).getOrDefault(read.id(), Set.of());
        var productCodes = products.activeCodes(productIds).values().stream().distinct().sorted().toList();
        return new WorkspaceAssetDetail(read.date(), item, workspaceContexts(read), info, productCodes);
    }

    public WorkspaceComposition workspaceComposition(CurrentIdentity principal, String assetId, String language,
            String afterFacilityId, String afterInstallationId) {
        var read = findWorkspaceFacility(principal, assetId).admission();
        var result = facilities.workspaceComposition(read.id(), read.owners(), read.date(), mapLanguage(language),
                afterFacilityId == null ? 0 : positiveId(afterFacilityId),
                afterInstallationId == null ? 0 : positiveId(afterInstallationId));
        return new WorkspaceComposition("facility:" + read.id(), read.date(), result);
    }

    @Transactional(readOnly = true, propagation = Propagation.MANDATORY)
    public AssetAdmission admitWorkspacePipeline(CurrentIdentity principal, String pipelineId) {
        return findWorkspacePipeline(principal, pipelineId).admission();
    }

    @Transactional(readOnly = true, propagation = Propagation.MANDATORY)
    public AssetAdmission admitWorkspaceFacility(CurrentIdentity principal, String assetId) {
        return findWorkspaceFacility(principal, assetId).admission();
    }

    private WorkspacePipelineMatch findWorkspacePipeline(CurrentIdentity principal, String pipelineId) {
        long id = protectedId(pipelineId);
        Instant now = Instant.now();
        LocalDate date = LocalDate.ofInstant(now, ZoneOffset.UTC);
        var matches = new ArrayList<WorkspacePipelineMatch>(1);
        scopes.forEachNetworkWorkspaceSystem(principal, now, context -> {
            var owner = context.owner();
            var row = pipelines.findCurrentWorkspacePipeline(context.systemId(), owner.ownerIds(), date, id);
            if (row.isPresent()) {
                if (!matches.isEmpty()) throw denied();
                matches.add(new WorkspacePipelineMatch(row.get(), new AssetAdmission(id, owner.companyId(),
                        owner.ownerIds(), Set.of(context.systemId()), date, now)));
            }
        });
        if (matches.isEmpty()) throw denied();
        return matches.getFirst();
    }

    private WorkspaceFacilityMatch findWorkspaceFacility(CurrentIdentity principal, String assetId) {
        long id = facilityId(assetId);
        Instant now = Instant.now();
        LocalDate date = LocalDate.ofInstant(now, ZoneOffset.UTC);
        var matches = new ArrayList<FacilityCandidate>(1);
        scopes.forEachNetworkWorkspaceSystem(principal, now, context -> {
            var owner = context.owner();
            var read = new ScopeRead(context.systemId(), owner.ownerIds(), date, now);
            if (!facilityMembership(read).contains(id)) return;
            var match = matches.isEmpty() ? null : matches.getFirst();
            if (match != null && match.owner().companyId() == owner.companyId()) {
                match.systemIds().add(context.systemId());
                return;
            }
            var item = facilities.currentFacilities(List.of(id), owner.ownerIds(), date).stream().findFirst();
            if (item.isEmpty()) return;
            if (match != null) throw denied();
            var systemIds = new TreeSet<Long>();
            systemIds.add(context.systemId());
            matches.add(new FacilityCandidate(item.get(), owner, systemIds));
        });
        if (matches.isEmpty()) throw denied();
        var match = matches.getFirst();
        var read = new AssetAdmission(id, match.owner().companyId(), match.owner().ownerIds(), match.systemIds(), date, now);
        return new WorkspaceFacilityMatch(match.item(), read);
    }

    private List<SystemContext> workspaceContexts(AssetAdmission read) {
        return systemContexts(new CompanyRead(read.owners(), read.date(), read.now()), read.systems());
    }

    public record AssetAdmission(long id, long companyId, Set<Long> owners, Set<Long> systems, LocalDate date, Instant now) {
        public AssetAdmission {
            owners = Set.copyOf(owners);
            systems = Set.copyOf(systems);
        }
    }
    private record WorkspacePipelineMatch(Pipeline pipeline, AssetAdmission admission) {}
    private record FacilityCandidate(FacilityItem item, OperatingScopeQueryService.WorkspaceOwner owner, Set<Long> systemIds) {}
    private record WorkspaceFacilityMatch(FacilityItem item, AssetAdmission admission) {}
    public record PipelineInformation(CatalogLabel pipelineType, CatalogLabel operationalStatus, String productCode,
            BigDecimal lengthKm, String nominalDiameter, String nominalThickness, String nominalRoughness,
            String nominalConstructionMaterial, BigDecimal designMaxPressureBarAbsolute, BigDecimal designMinPressureBarAbsolute,
            BigDecimal operatingMaxPressureBarAbsolute, BigDecimal operatingMinPressureBarAbsolute,
            BigDecimal designCapacity, BigDecimal operatingCapacity, LocalDate installationDate, LocalDate commissioningDate,
            LocalDate decommissioningDate, LocalDate retirementDate) {}
    public record SegmentFacility(FacilityItem facility, String localityLabel) {}
    public record SegmentDetail(long segmentId, BigDecimal lengthKm, BigDecimal startChainageKm,
            BigDecimal endChainageKm, BigDecimal outsideDiameterMm, BigDecimal wallThicknessMm, BigDecimal roughnessMm,
            CatalogLabel operationalStatus, String terrainType, LocalDate installationDate, LocalDate commissioningDate,
            SegmentFacility departureFacility, SegmentFacility arrivalFacility) {}
    public record WorkspaceRouteGeometry(LocalDate asOfDate, CompanyPipelineItem pipeline,
            List<RouteSegment> segments, List<SystemContext> systemContexts, PipelineInformation information,
            List<SegmentDetail> segmentDetails) {}
    public record WorkspaceAssetDetail(LocalDate asOfDate, CompanyAssetItem asset, List<SystemContext> systemContexts,
            FacilityInformation information, List<String> productCodes) {}
    public record WorkspaceComposition(String assetId, LocalDate asOfDate, Composition composition) {}

    public CompanyPipelinePage companyPipelines(CurrentIdentity principal, String scopeId, String afterId) {
        var read = authorizeCompany(principal, scopeId);
        long after = afterId == null ? 0 : positiveId(afterId);
        var rows = pipelines.findCompanyNetworkPage(read.owners(), read.date(), after,
                PageRequest.of(0, PIPELINE_PAGE_LIMIT + 1));
        var items = rows.stream().limit(PIPELINE_PAGE_LIMIT).map(NetworkReadService::companyPipelineItem).toList();
        var contexts = systemContexts(read, items.stream().map(CompanyPipelineItem::systemId).collect(Collectors.toSet()));
        return new CompanyPipelinePage(scopeId, read.date(), items,
                rows.size() > PIPELINE_PAGE_LIMIT ? items.getLast().id() : null, contexts);
    }

    public CompanyRouteGeometry companyGeometry(CurrentIdentity principal, String scopeId, String pipelineId) {
        var read = authorizeCompany(principal, scopeId);
        long id = protectedId(pipelineId);
        var pipeline = pipelines.findCompanyNetworkPipeline(read.owners(), read.date(), id)
                .map(NetworkReadService::companyPipelineItem).orElseThrow(NetworkReadService::denied);
        return new CompanyRouteGeometry(scopeId, read.date(), pipeline, routeSegments(id, read.date()),
                systemContexts(read, Set.of(pipeline.systemId())));
    }

    public CompanyAssetPage companyAssets(CurrentIdentity principal, String scopeId, String query, String afterId) {
        var read = authorizeCompany(principal, scopeId);
        String term = query == null ? "" : query.strip();
        if (term.length() > 100) throw invalidSearch();
        term = term.toLowerCase(Locale.ROOT);
        long after = afterId == null ? 0 : positiveId(afterId);
        var membership = companyFacilityMembership(read);
        var candidates = new ArrayList<>(membership.tailMap(after, false).keySet());
        var items = new ArrayList<FacilityItem>();
        for (int i = 0; i < candidates.size(); i += FacilityNetworkReadService.BATCH_SIZE) {
            var batch = facilities.currentFacilities(candidates.subList(i,
                    Math.min(i + FacilityNetworkReadService.BATCH_SIZE, candidates.size())), read.owners(), read.date());
            for (var item : batch) {
                if (!matches(item, term)) continue;
                if (items.size() == ASSET_LIMIT) {
                    return companyAssetPage(scopeId, read, membership, items, items.getLast().id());
                }
                items.add(item);
            }
        }
        return companyAssetPage(scopeId, read, membership, items, null);
    }

    private CompanyAssetPage companyAssetPage(String scopeId, CompanyRead read,
            Map<Long, TreeSet<Long>> membership, List<FacilityItem> items, Long cursor) {
        var located = locatedAssets(items).stream().map(item -> new CompanyAssetItem(item,
                List.copyOf(membership.get(item.facility().id())))).toList();
        var represented = located.stream().flatMap(item -> item.systemIds().stream()).collect(Collectors.toSet());
        return new CompanyAssetPage(scopeId, read.date(), located, cursor, systemContexts(read, represented));
    }

    public CompanyAssetDetail companyAsset(CurrentIdentity principal, String scopeId, String assetId) {
        var read = authorizeCompany(principal, scopeId);
        long id = facilityId(assetId);
        var membership = companyFacilityMembership(read).get(id);
        if (membership == null) throw denied();
        var result = facilities.currentFacilities(List.of(id), read.owners(), read.date())
                .stream().findFirst().orElseThrow(NetworkReadService::denied);
        return new CompanyAssetDetail(scopeId, read.date(),
                new CompanyAssetItem(locatedAssets(List.of(result)).getFirst(), List.copyOf(membership)),
                systemContexts(read, membership));
    }

    private TreeMap<Long, TreeSet<Long>> companyFacilityMembership(CompanyRead read) {
        var membership = new TreeMap<Long, TreeSet<Long>>();
        long after = 0;
        var page = PageRequest.of(0, SYSTEM_BATCH_SIZE);
        while (true) {
            var ids = systems.findCurrentInventorySystemIds(read.owners(), read.date(), after, page);
            if (ids.isEmpty()) break;
            for (var link : systemFacilities.findSystemFacilityMembership(ids)) {
                addMembership(membership, link.getFacilityId(), link.getSystemId());
            }
            for (var pipeline : pipelines.findSystemInventoryEndpoints(ids, read.owners(), read.date())) {
                addMembership(membership, pipeline.getDepartureId(), pipeline.getSystemId());
                addMembership(membership, pipeline.getArrivalId(), pipeline.getSystemId());
            }
            for (var endpoint : segments.findCurrentSystemEndpoints(ids, read.owners(), read.date())) {
                addMembership(membership, endpoint.getDepartureId(), endpoint.getSystemId());
                addMembership(membership, endpoint.getArrivalId(), endpoint.getSystemId());
            }
            for (var connection : connections.findSystemFacilityEndpoints(ids, read.owners(), read.date())) {
                addMembership(membership, connection.getFromFacilityId(), connection.getSystemId());
                addMembership(membership, connection.getToFacilityId(), connection.getSystemId());
            }
            if (ids.size() < SYSTEM_BATCH_SIZE) break;
            after = ids.getLast();
        }
        return membership;
    }

    private static void addMembership(Map<Long, TreeSet<Long>> membership, Long facilityId, Long systemId) {
        if (facilityId != null) membership.computeIfAbsent(facilityId, ignored -> new TreeSet<>()).add(systemId);
    }

    private List<SystemContext> systemContexts(CompanyRead read, Set<Long> represented) {
        var ids = new ArrayList<>(new TreeSet<>(represented));
        var result = new ArrayList<SystemContext>();
        for (int offset = 0; offset < ids.size(); offset += SYSTEM_BATCH_SIZE) {
            var batch = new HashSet<>(ids.subList(offset, Math.min(offset + SYSTEM_BATCH_SIZE, ids.size())));
            var records = systems.findRestrictedOperatingScopes(read.owners(), batch, read.date(), 0,
                    PageRequest.of(0, SYSTEM_BATCH_SIZE));
            if (records.size() != batch.size()) throw new IllegalStateException("Incomplete network system context");
            var latest = new HashMap<Long, Revision>();
            for (var row : revisions.findLatestPublishedForSystems(batch, read.now())) {
                if (latest.put(row.getSystemId(), new Revision(row.getId(), row.getRevisionNumber(),
                        row.getPublishedAt())) != null) throw new IllegalStateException("Ambiguous network revision");
            }
            for (var record : records) {
                String label = Stream.of(record.getNameEn(), record.getNameFr(), record.getNameAr())
                        .filter(name -> name != null && !name.isBlank()).findFirst().orElse(record.getCode());
                result.add(new SystemContext(record.getId(), label, latest.get(record.getId())));
            }
        }
        return List.copyOf(result);
    }

    private CompanyRead authorizeCompany(CurrentIdentity principal, String scopeId) {
        long company = scopes.requireCompanyScope(principal, scopeId, CapabilityManifest.NETWORK_READ);
        Instant now = Instant.now();
        LocalDate date = LocalDate.ofInstant(now, ZoneOffset.UTC);
        var owners = organization.eligibleOperatingOwnerIds(company, date);
        if (owners.isEmpty()) throw denied();
        return new CompanyRead(owners, date, now);
    }

    private static CompanyPipelineItem companyPipelineItem(PipelineRepository.CompanyPipelineSummary row) {
        return new CompanyPipelineItem(row.getId(), row.getCode(), row.getLabel(), row.getSystemId());
    }

    private record CompanyRead(Set<Long> owners, LocalDate date, Instant now) {}
    public record SystemContext(long systemId, String label, Revision latestPublishedRevision) {}
    public record CompanyPipelineItem(long id, String code, String label, long systemId) {}
    public record CompanyAssetItem(AssetItem asset, List<Long> systemIds) {}
    public record CompanyPipelinePage(String scopeId, LocalDate asOfDate, List<CompanyPipelineItem> items,
            Long nextAfterId, List<SystemContext> systemContexts) {}
    public record CompanyAssetPage(String scopeId, LocalDate asOfDate, List<CompanyAssetItem> items,
            Long nextAfterId, List<SystemContext> systemContexts) {}
    public record CompanyAssetDetail(String scopeId, LocalDate asOfDate, CompanyAssetItem asset,
            List<SystemContext> systemContexts) {}
    public record CompanyRouteGeometry(String scopeId, LocalDate asOfDate, CompanyPipelineItem pipeline,
            List<RouteSegment> segments, List<SystemContext> systemContexts) {}

    private static PipelineItem pipelineItem(PipelineSummary row) {
        return new PipelineItem(row.getId(), row.getCode(), row.getLabel());
    }

    private ScopeRead authorize(CurrentIdentity principal, String scopeId) {
        var scope = scopes.requireScope(principal, scopeId, CapabilityManifest.NETWORK_READ);
        Instant now = Instant.now();
        LocalDate date = LocalDate.ofInstant(now, ZoneOffset.UTC);
        var owners = organization.eligibleOperatingOwnerIds(scope.companyId(), date);
        if (owners.isEmpty()) {
            throw denied();
        }
        return new ScopeRead(scope.pipelineSystemId(), owners, date, now);
    }

    private Context context(ScopeRead read, String scopeId) {
        var revision = revisions
                .findFirstByPipelineSystem_IdAndPublishedAtLessThanEqualOrderByPublishedAtDescRevisionNumberDescIdDesc(
                        read.systemId(), read.now())
                .map(row -> new Revision(row.getId(), row.getRevisionNumber(), row.getPublishedAt()))
                .orElse(null);
        return new Context(scopeId, read.date(), revision);
    }

    private TreeSet<Long> facilityMembership(ScopeRead read) {
        var ids = new TreeSet<>(systemFacilities.findFacilityIds(read.systemId()));
        for (var pipeline : pipelines.findCurrentInventory(read.systemId(), read.owners(), read.date())) {
            addId(ids, pipeline.getDepartureId());
            addId(ids, pipeline.getArrivalId());
        }
        for (var endpoint : segments.findCurrentSystemEndpoints(List.of(read.systemId()), read.owners(), read.date())) {
            addId(ids, endpoint.getDepartureId());
            addId(ids, endpoint.getArrivalId());
        }
        for (var endpoints : connections.findFacilityEndpoints(read.systemId(), read.owners(), read.date())) {
            addId(ids, endpoints.getFromFacilityId());
            addId(ids, endpoints.getToFacilityId());
        }
        return ids;
    }

    private Map<Long, FacilityItem> currentFacilityItems(Set<Long> candidateIds, ScopeRead read) {
        return currentFacilityItems(candidateIds, read.owners(), read.date());
    }

    private Map<Long, FacilityItem> currentFacilityItems(Set<Long> candidateIds, Set<Long> owners, LocalDate date) {
        var ids = new ArrayList<>(candidateIds);
        Map<Long, FacilityItem> visible = new HashMap<>();
        for (int i = 0; i < ids.size(); i += FacilityNetworkReadService.BATCH_SIZE) {
            var batch = ids.subList(i, Math.min(i + FacilityNetworkReadService.BATCH_SIZE, ids.size()));
            for (var facility : facilities.currentFacilities(batch, owners, date)) {
                visible.put(facility.id(), facility);
            }
        }
        return visible;
    }

    private static void addId(Set<Long> ids, Long id) {
        if (id != null) {
            ids.add(id);
        }
    }

    private static boolean canShow(Long facilityId, Set<Long> visible) {
        return facilityId == null || visible.contains(facilityId);
    }

    private static boolean matches(FacilityItem item, String term) {
        return item.code().toLowerCase(Locale.ROOT).contains(term)
                || item.label().toLowerCase(Locale.ROOT).contains(term);
    }

    private static long facilityId(String assetId) {
        if (assetId == null || !assetId.startsWith(ASSET_PREFIX)) {
            throw denied();
        }
        return protectedId(assetId.substring(ASSET_PREFIX.length()));
    }

    private static long protectedId(String value) {
        try {
            return positiveId(value);
        } catch (IllegalArgumentException invalid) {
            throw denied();
        }
    }

    private static long positiveId(String value) {
        if (value == null || !value.matches("[1-9][0-9]{0,18}")) {
            throw invalidSearch();
        }
        try {
            return Long.parseLong(value);
        } catch (NumberFormatException invalid) {
            throw invalidSearch();
        }
    }

    private static IllegalArgumentException invalidSearch() {
        return new IllegalArgumentException("Invalid network search");
    }

    private static AccessDeniedException denied() {
        return new AccessDeniedException("Access denied");
    }

    private record ScopeRead(long systemId, Set<Long> owners, LocalDate date, Instant now) {}
    public record Context(String scopeId, LocalDate asOfDate, Revision latestPublishedRevision) {}
    public record Revision(long id, int number, Instant publishedAt) {}
    public record Node(long id, String code, String label, Long facilityId, SymbolRef graphicalSymbolRef) {}
    public record Connection(long id, String code, long fromNodeId, long toNodeId,
            String connectionTypeCode, String flowDirectionCode, Long pipelineId, Long segmentId) {}
    public record Graph(Context context, List<Node> nodes, List<Connection> connections) {}
    public record EndpointAttachment(PipelineItem pipeline, long facilityId, String role) {}
    public record SchematicFacility(FacilityItem facility, String markerKind) {}
    public record Schematic(Context context, PipelineItem pipeline, List<Node> nodes, List<Connection> connections,
            List<EndpointAttachment> endpointAttachments, List<SchematicFacility> facilities) {}
    public record AssetItem(FacilityItem facility, LocationCoordinates location) {}
    public record AssetPage(Context context, List<AssetItem> items, Long nextAfterId) {}
    public record AssetDetail(Context context, AssetItem asset) {}
    public record PipelineItem(long id, String code, String label) {}
    public record PipelinePage(Context context, List<PipelineItem> items, Long nextAfterId) {}
    public record RoutePoint(int sequence, BigDecimal latitudeDeg, BigDecimal longitudeDeg,
            BigDecimal chainageKm, BigDecimal elevationM) {}
    public record RouteSegment(long id, String code, String label, BigDecimal startChainageKm,
            BigDecimal endChainageKm, List<RoutePoint> points) {}
    public record RouteGeometry(Context context, PipelineItem pipeline, List<RouteSegment> segments) {}
}
