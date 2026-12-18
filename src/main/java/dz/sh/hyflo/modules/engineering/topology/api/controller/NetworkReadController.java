/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : NetworkReadController
 * @CreatedOn   : 12-06-2026
 * @UpdatedOn   : 12-15-2026
 *
 * @Type        : Class
 * @Layer       : REST Controller
 * @Module      : Modules / Engineering / Topology
 * @Package     : dz.sh.hyflo.modules.engineering.topology.api.controller
 *
 * @Description : Exposes authorized Network graph, facility, pipeline and route geometry reads.
 */

package dz.sh.hyflo.modules.engineering.topology.api.controller;

import java.util.UUID;
import java.util.function.Supplier;

import dz.sh.hyflo.modules.engineering.topology.api.response.NetworkReadResponse;
import dz.sh.hyflo.modules.engineering.topology.application.service.NetworkReadService;
import dz.sh.hyflo.modules.foundation.identity.application.service.SessionAuthenticationService.CurrentIdentity;
import dz.sh.hyflo.platform.exception.AuthenticationProblems;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.springframework.dao.DataAccessException;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.TransactionException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class NetworkReadController {

    private final NetworkReadService network;

    public NetworkReadController(NetworkReadService network) {
        this.network = network;
    }

    @GetMapping("/v1/network/graph")
    public ResponseEntity<?> graph(@AuthenticationPrincipal CurrentIdentity principal,
            @RequestParam(name = "scopeId", required = false) String scopeId) {
        return respond(() -> NetworkReadResponse.graph(network.graph(principal, scopeId)));
    }

    @GetMapping("/v1/network/schematic")
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = NetworkReadResponse.Schematic.class)))
    public ResponseEntity<?> schematic(@AuthenticationPrincipal CurrentIdentity principal,
            @RequestParam(name = "scopeId", required = false) String scopeId,
            @RequestParam(name = "pipelineId", required = false) String pipelineId) {
        return respond(() -> NetworkReadResponse.schematic(network.schematic(principal, scopeId, pipelineId)));
    }

    @GetMapping("/v1/network/assets")
    public ResponseEntity<?> assets(@AuthenticationPrincipal CurrentIdentity principal,
            @RequestParam(name = "scopeId", required = false) String scopeId,
            @RequestParam(name = "q", required = false) String query,
            @RequestParam(name = "afterId", required = false) String afterId) {
        return respond(() -> companyScope(scopeId)
                ? NetworkReadResponse.companyPage(network.companyAssets(principal, scopeId, query, afterId))
                : NetworkReadResponse.page(network.assets(principal, scopeId, query, afterId)));
    }

    @GetMapping("/v1/network/assets/{assetId}")
    public ResponseEntity<?> asset(@AuthenticationPrincipal CurrentIdentity principal,
            @RequestParam(name = "scopeId", required = false) String scopeId, @PathVariable("assetId") String assetId) {
        return respond(() -> companyScope(scopeId)
                ? NetworkReadResponse.companyDetail(network.companyAsset(principal, scopeId, assetId))
                : NetworkReadResponse.detail(network.asset(principal, scopeId, assetId)));
    }

    @GetMapping("/v1/network/pipelines")
    public ResponseEntity<?> pipelines(@AuthenticationPrincipal CurrentIdentity principal,
            @RequestParam(name = "scopeId", required = false) String scopeId,
            @RequestParam(name = "afterId", required = false) String afterId) {
        return respond(() -> companyScope(scopeId)
                ? NetworkReadResponse.companyPipelines(network.companyPipelines(principal, scopeId, afterId))
                : NetworkReadResponse.pipelines(network.pipelines(principal, scopeId, afterId)));
    }

    @GetMapping("/v1/network/pipelines/{pipelineId}/geometry")
    public ResponseEntity<?> geometry(@AuthenticationPrincipal CurrentIdentity principal,
            @RequestParam(name = "scopeId", required = false) String scopeId,
            @PathVariable("pipelineId") String pipelineId) {
        return respond(() -> companyScope(scopeId)
                ? NetworkReadResponse.companyGeometry(network.companyGeometry(principal, scopeId, pipelineId))
                : NetworkReadResponse.geometry(network.geometry(principal, scopeId, pipelineId)));
    }

    @GetMapping("/v1/network/map/focus/{assetId}")
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = NetworkReadResponse.SharedMapFocus.class)))
    public ResponseEntity<?> sharedMapFocus(@AuthenticationPrincipal CurrentIdentity principal,
            @PathVariable("assetId") String assetId) {
        return respond(() -> NetworkReadResponse.sharedMapFocus(network.sharedMapFocus(principal, assetId)));
    }

    @GetMapping("/v1/network/map/inventory")
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = NetworkReadResponse.SharedMapInventory.class)))
    public ResponseEntity<?> sharedMapInventory(@AuthenticationPrincipal CurrentIdentity principal) {
        return respond(() -> NetworkReadResponse.sharedMapInventory(network.sharedMapInventory(principal)));
    }

    @GetMapping("/v1/network/map/pipelines")
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = NetworkReadResponse.SharedMapPipelinePage.class)))
    public ResponseEntity<?> sharedMapPipelines(@AuthenticationPrincipal CurrentIdentity principal,
            @RequestParam(name = "afterId", required = false) String afterId) {
        return respond(() -> NetworkReadResponse.sharedMapPipelines(network.sharedMapPipelines(principal, afterId)));
    }

    @GetMapping("/v1/network/map/pipelines/{pipelineId}/geometry")
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = NetworkReadResponse.SharedMapGeometry.class)))
    public ResponseEntity<?> sharedMapGeometry(@AuthenticationPrincipal CurrentIdentity principal,
            @PathVariable("pipelineId") String pipelineId) {
        return respond(() -> NetworkReadResponse.sharedMapGeometry(network.sharedMapGeometry(principal, pipelineId)));
    }

    @GetMapping("/v1/network/map/facilities")
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = NetworkReadResponse.SharedMapFacilityPage.class)))
    public ResponseEntity<?> sharedMapFacilities(@AuthenticationPrincipal CurrentIdentity principal,
            @RequestParam(name = "afterId", required = false) String afterId,
            @RequestParam(name = "language", required = false) String language) {
        return respond(() -> NetworkReadResponse.sharedMapFacilities(network.sharedMapFacilities(principal, afterId, language)));
    }

    @GetMapping("/v1/network/map/places")
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = NetworkReadResponse.SharedMapPlaces.class)))
    public ResponseEntity<?> sharedMapPlaces(@AuthenticationPrincipal CurrentIdentity principal,
            @RequestParam(name = "afterId", required = false) String afterId,
            @RequestParam(name = "language", required = false) String language) {
        return respond(() -> NetworkReadResponse.sharedMapPlaces(network.sharedMapPlaces(principal, afterId, language)));
    }

    @GetMapping("/v1/workspace/network/contexts")
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = NetworkReadResponse.WorkspaceContextPage.class)))
    public ResponseEntity<?> workspaceContexts(@AuthenticationPrincipal CurrentIdentity principal,
            @RequestParam(name = "afterId", required = false) String afterId) {
        return respond(() -> NetworkReadResponse.workspaceContexts(network.workspaceContexts(principal, afterId)));
    }

    @GetMapping("/v1/workspace/network/pipelines/{pipelineId}/geometry")
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = NetworkReadResponse.WorkspaceRouteGeometry.class)))
    public ResponseEntity<?> workspaceGeometry(@AuthenticationPrincipal CurrentIdentity principal,
            @PathVariable("pipelineId") String pipelineId,
            @RequestParam(name = "language", required = false) String language) {
        return respond(() -> NetworkReadResponse.workspaceGeometry(network.workspaceGeometry(principal, pipelineId, language)));
    }

    @GetMapping("/v1/workspace/network/assets/{assetId}")
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = NetworkReadResponse.WorkspaceAssetDetail.class)))
    public ResponseEntity<?> workspaceAsset(@AuthenticationPrincipal CurrentIdentity principal,
            @PathVariable("assetId") String assetId,
            @RequestParam(name = "language", required = false) String language) {
        return respond(() -> NetworkReadResponse.workspaceAsset(network.workspaceAsset(principal, assetId, language)));
    }

    @GetMapping("/v1/workspace/network/pipelines/{pipelineId}/placements")
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = NetworkReadResponse.WorkspacePlacements.class)))
    public ResponseEntity<?> workspacePlacements(@AuthenticationPrincipal CurrentIdentity principal,
            @PathVariable("pipelineId") String pipelineId) {
        return respond(() -> NetworkReadResponse.placements(network.workspacePlacements(principal, pipelineId)));
    }

    @GetMapping("/v1/workspace/network/pipelines/{pipelineId}/schematic")
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = NetworkReadResponse.Schematic.class)))
    public ResponseEntity<?> workspaceSchematic(@AuthenticationPrincipal CurrentIdentity principal,
            @PathVariable("pipelineId") String pipelineId) {
        return respond(() -> NetworkReadResponse.schematic(network.workspaceSchematic(principal, pipelineId)));
    }

    @GetMapping("/v1/workspace/network/assets/{assetId}/composition")
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = NetworkReadResponse.WorkspaceComposition.class)))
    public ResponseEntity<?> workspaceComposition(@AuthenticationPrincipal CurrentIdentity principal,
            @PathVariable("assetId") String assetId,
            @RequestParam(name = "language", required = false) String language,
            @RequestParam(name = "afterFacilityId", required = false) String afterFacilityId,
            @RequestParam(name = "afterInstallationId", required = false) String afterInstallationId) {
        return respond(() -> NetworkReadResponse.workspaceComposition(
                network.workspaceComposition(principal, assetId, language, afterFacilityId, afterInstallationId)));
    }

    private static boolean companyScope(String scopeId) {
        return scopeId != null && scopeId.startsWith("company:");
    }

    private static ResponseEntity<?> respond(Supplier<?> read) {
        try {
            return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(read.get());
        } catch (AuthenticationException unauthenticated) {
            return problem(HttpStatus.UNAUTHORIZED);
        } catch (AccessDeniedException denied) {
            return problem(HttpStatus.FORBIDDEN);
        } catch (IllegalArgumentException invalid) {
            return problem(HttpStatus.BAD_REQUEST);
        } catch (DataAccessException | TransactionException | IllegalStateException unavailable) {
            return problem(HttpStatus.SERVICE_UNAVAILABLE);
        }
    }

    private static ResponseEntity<?> problem(HttpStatus status) {
        var response = ResponseEntity.status(status).cacheControl(CacheControl.noStore())
                .contentType(MediaType.APPLICATION_PROBLEM_JSON);
        if (status == HttpStatus.UNAUTHORIZED) {
            response.header("WWW-Authenticate", "Bearer");
        }
        return response.body(AuthenticationProblems.problem(status, UUID.randomUUID().toString()));
    }
}
