/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : NetworkReadService
 * @CreatedOn   : 12-06-2026
 * @UpdatedOn   : 12-06-2026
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
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

import dz.sh.hyflo.modules.engineering.assets.application.service.FacilityNetworkReadService;
import dz.sh.hyflo.modules.engineering.assets.application.service.FacilityNetworkReadService.FacilityItem;
import dz.sh.hyflo.modules.engineering.topology.infrastructure.persistence.repository.CoordinateRepository;
import dz.sh.hyflo.modules.engineering.topology.infrastructure.persistence.repository.PipelineRepository;
import dz.sh.hyflo.modules.engineering.topology.infrastructure.persistence.repository.PipelineRepository.PipelineSummary;
import dz.sh.hyflo.modules.engineering.topology.infrastructure.persistence.repository.PipelineSegmentRepository;
import dz.sh.hyflo.modules.engineering.topology.infrastructure.persistence.repository.PipelineSystemFacilityRepository;
import dz.sh.hyflo.modules.engineering.topology.infrastructure.persistence.repository.TopologyConnectionRepository;
import dz.sh.hyflo.modules.engineering.topology.infrastructure.persistence.repository.TopologyRevisionRepository;
import dz.sh.hyflo.modules.foundation.identity.application.service.CapabilityManifest;
import dz.sh.hyflo.modules.foundation.identity.application.service.EffectiveAuthorizationService;
import dz.sh.hyflo.modules.foundation.identity.application.service.OperatingScopeQueryService;
import dz.sh.hyflo.modules.foundation.identity.application.service.SessionAuthenticationService.CurrentIdentity;
import dz.sh.hyflo.modules.foundation.organization.application.service.OrganizationUnitScopeService;
import dz.sh.hyflo.modules.foundation.reference.application.service.LocationService;
import dz.sh.hyflo.modules.foundation.reference.application.service.LocationService.LocationCoordinates;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
public class NetworkReadService {

    private static final int GRAPH_LIMIT = 500;
    private static final int ASSET_LIMIT = 50;
    private static final int PIPELINE_PAGE_LIMIT = 50;
    private static final int ROUTE_SEGMENT_LIMIT = 500;
    private static final int ROUTE_POINT_LIMIT = 10_000;
    private static final String ASSET_PREFIX = "facility:";

    private final OperatingScopeQueryService scopes;
    private final EffectiveAuthorizationService authorization;
    private final OrganizationUnitScopeService organization;
    private final TopologyConnectionRepository connections;
    private final TopologyRevisionRepository revisions;
    private final PipelineSystemFacilityRepository systemFacilities;
    private final PipelineRepository pipelines;
    private final PipelineSegmentRepository segments;
    private final CoordinateRepository coordinates;
    private final FacilityNetworkReadService facilities;
    private final LocationService locations;

    public NetworkReadService(OperatingScopeQueryService scopes, EffectiveAuthorizationService authorization,
            OrganizationUnitScopeService organization, TopologyConnectionRepository connections,
            TopologyRevisionRepository revisions, PipelineSystemFacilityRepository systemFacilities,
            PipelineRepository pipelines, PipelineSegmentRepository segments, CoordinateRepository coordinates,
            FacilityNetworkReadService facilities, LocationService locations) {
        this.scopes = scopes;
        this.authorization = authorization;
        this.organization = organization;
        this.connections = connections;
        this.revisions = revisions;
        this.systemFacilities = systemFacilities;
        this.pipelines = pipelines;
        this.segments = segments;
        this.coordinates = coordinates;
        this.facilities = facilities;
        this.locations = locations;
    }

    public Graph graph(CurrentIdentity principal, String scopeId) {
        var read = authorize(principal, scopeId);
        var rows = connections.findGraphConnections(read.systemId(), read.owners(), read.date(),
                PageRequest.of(0, GRAPH_LIMIT + 1));
        if (rows.size() > GRAPH_LIMIT) {
            throw new IllegalStateException("Network graph exceeds the supported size");
        }

        Set<Long> candidateIds = new HashSet<>();
        for (var row : rows) {
            addId(candidateIds, row.getFromFacilityId());
            addId(candidateIds, row.getToFacilityId());
        }
        var visible = visibleFacilities(candidateIds, read);
        var nodes = new LinkedHashMap<Long, Node>();
        var edges = new ArrayList<Connection>();
        for (var row : rows) {
            if (!canShow(row.getFromFacilityId(), visible) || !canShow(row.getToFacilityId(), visible)) {
                continue;
            }
            nodes.putIfAbsent(row.getFromNodeId(), new Node(row.getFromNodeId(), row.getFromNodeCode(),
                    row.getFromNodeLabel(), row.getFromFacilityId()));
            nodes.putIfAbsent(row.getToNodeId(), new Node(row.getToNodeId(), row.getToNodeCode(),
                    row.getToNodeLabel(), row.getToFacilityId()));
            edges.add(new Connection(row.getConnectionId(), row.getCode(), row.getFromNodeId(),
                    row.getToNodeId(), row.getConnectionTypeCode(), row.getFlowDirectionCode()));
        }
        return new Graph(context(read, scopeId), List.copyOf(nodes.values()), List.copyOf(edges));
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
        var rows = segments.findCurrentRouteSegments(id, read.date(), PageRequest.of(0, ROUTE_SEGMENT_LIMIT + 1));
        if (rows.size() > ROUTE_SEGMENT_LIMIT) {
            throw new IllegalStateException("Network route exceeds the supported segment count");
        }
        if (rows.isEmpty()) {
            return new RouteGeometry(context(read, scopeId), pipeline, List.of());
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
        var route = rows.stream().map(row -> new RouteSegment(row.getId(), row.getCode(), row.getLabel(),
                row.getStartChainageKm(), row.getEndChainageKm(),
                List.copyOf(bySegment.getOrDefault(row.getId(), List.of())))).toList();
        return new RouteGeometry(context(read, scopeId), pipeline, route);
    }

    private static PipelineItem pipelineItem(PipelineSummary row) {
        return new PipelineItem(row.getId(), row.getCode(), row.getLabel());
    }

    private ScopeRead authorize(CurrentIdentity principal, String scopeId) {
        var scope = scopes.requireScope(principal, scopeId);
        authorization.requireCompanyPermission(principal, scope.companyId(), CapabilityManifest.NETWORK_READ);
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
        for (var endpoints : connections.findFacilityEndpoints(read.systemId(), read.owners(), read.date())) {
            addId(ids, endpoints.getFromFacilityId());
            addId(ids, endpoints.getToFacilityId());
        }
        return ids;
    }

    private Set<Long> visibleFacilities(Set<Long> candidateIds, ScopeRead read) {
        var ids = new ArrayList<>(candidateIds);
        Set<Long> visible = new HashSet<>();
        for (int i = 0; i < ids.size(); i += FacilityNetworkReadService.BATCH_SIZE) {
            var batch = ids.subList(i, Math.min(i + FacilityNetworkReadService.BATCH_SIZE, ids.size()));
            for (var facility : facilities.currentFacilities(batch, read.owners(), read.date())) {
                visible.add(facility.id());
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
    public record Node(long id, String code, String label, Long facilityId) {}
    public record Connection(long id, String code, long fromNodeId, long toNodeId,
            String connectionTypeCode, String flowDirectionCode) {}
    public record Graph(Context context, List<Node> nodes, List<Connection> connections) {}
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
