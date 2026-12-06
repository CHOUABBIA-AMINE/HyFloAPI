/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : NetworkReadResponse
 * @CreatedOn   : 12-06-2026
 * @UpdatedOn   : 12-06-2026
 *
 * @Type        : Class
 * @Layer       : API Response
 * @Module      : Modules / Engineering / Topology
 * @Package     : dz.sh.hyflo.modules.engineering.topology.api.response
 *
 * @Description : Defines the Network graph and facility response shapes.
 */

package dz.sh.hyflo.modules.engineering.topology.api.response;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

import dz.sh.hyflo.modules.engineering.assets.application.service.FacilityNetworkReadService.FacilityItem;
import dz.sh.hyflo.modules.engineering.topology.application.service.NetworkReadService;

public final class NetworkReadResponse {

    private NetworkReadResponse() {}

    public record Revision(String revisionId, int revisionNumber, Instant publishedAt) {}
    public record Node(String nodeId, String code, String label, String assetId) {}
    public record Connection(String connectionId, String code, String fromNodeId, String toNodeId,
            String connectionTypeCode, String flowDirectionCode) {}
    public record Asset(String assetId, String code, String label, String facilityTypeCode) {}
    public record Graph(String scopeId, LocalDate asOfDate, Revision latestPublishedRevision, String source,
            List<Node> nodes, List<Connection> connections) {}
    public record AssetPage(String scopeId, LocalDate asOfDate, Revision latestPublishedRevision,
            List<Asset> items, String nextAfterId) {}
    public record AssetDetail(String scopeId, LocalDate asOfDate, Revision latestPublishedRevision, Asset asset) {}

    public static Graph graph(NetworkReadService.Graph result) {
        var context = result.context();
        return new Graph(context.scopeId(), context.asOfDate(), revision(context), "CURRENT_RECORDS",
                result.nodes().stream().map(node -> new Node(Long.toString(node.id()), node.code(), node.label(),
                        node.facilityId() == null ? null : assetId(node.facilityId()))).toList(),
                result.connections().stream().map(edge -> new Connection(Long.toString(edge.id()), edge.code(),
                        Long.toString(edge.fromNodeId()), Long.toString(edge.toNodeId()), edge.connectionTypeCode(),
                        edge.flowDirectionCode())).toList());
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

    private static Revision revision(NetworkReadService.Context context) {
        var revision = context.latestPublishedRevision();
        return revision == null ? null : new Revision(Long.toString(revision.id()), revision.number(),
                revision.publishedAt());
    }

    private static Asset asset(FacilityItem item) {
        return new Asset(assetId(item.id()), item.code(), item.label(), item.facilityTypeCode());
    }

    private static String assetId(long id) {
        return "facility:" + id;
    }
}
