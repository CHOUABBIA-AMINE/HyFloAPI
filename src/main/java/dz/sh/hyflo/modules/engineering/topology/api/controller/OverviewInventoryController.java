/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : OverviewInventoryController
 * @CreatedOn   : 12-06-2026
 * @UpdatedOn   : 12-15-2026
 *
 * @Type        : Class
 * @Layer       : REST Controller
 * @Module      : Modules / Engineering / Topology
 * @Package     : dz.sh.hyflo.modules.engineering.topology.api.controller
 *
 * @Description : Serves scoped Overview inventory under live company authorization.
 */

package dz.sh.hyflo.modules.engineering.topology.api.controller;

import java.util.UUID;
import java.util.function.Supplier;

import dz.sh.hyflo.modules.engineering.topology.api.response.OverviewInventoryResponse;
import dz.sh.hyflo.modules.engineering.topology.application.service.OverviewInventoryService;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class OverviewInventoryController {

    private final OverviewInventoryService inventory;

    public OverviewInventoryController(OverviewInventoryService inventory) {
        this.inventory = inventory;
    }

    @GetMapping("/v1/overview/inventory")
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = OverviewInventoryResponse.class)))
    public ResponseEntity<?> inventory(@AuthenticationPrincipal CurrentIdentity principal,
            @RequestParam(name = "scopeId", required = false) String scopeId) {
        return respond(() -> {
            var result = inventory.inventory(principal, scopeId);
            return new OverviewInventoryResponse(result.scopeId(), result.asOfDate(), result.pipelineSystems(),
                    result.pipelines(), result.stations(), result.pumpingStations(), result.compressionStations(),
                    result.inletTerminals(), result.outletTerminals(), OverviewInventoryResponse.products(result));
        }, false);
    }

    @GetMapping("/v1/workspace/overview/inventory")
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = OverviewInventoryResponse.WorkspaceInventoryPage.class)))
    public ResponseEntity<?> workspaceInventory(@AuthenticationPrincipal CurrentIdentity principal,
            @RequestParam(name = "afterId", required = false) String afterId) {
        return respond(() -> OverviewInventoryResponse.workspace(inventory.workspaceInventory(principal, afterId)), true);
    }

    private static ResponseEntity<?> respond(Supplier<?> read, boolean acceptsCursor) {
        try {
            return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(read.get());
        } catch (AuthenticationException unauthenticated) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).header("WWW-Authenticate", "Bearer")
                    .cacheControl(CacheControl.noStore()).contentType(MediaType.APPLICATION_PROBLEM_JSON)
                    .body(AuthenticationProblems.problem(HttpStatus.UNAUTHORIZED, UUID.randomUUID().toString()));
        } catch (AccessDeniedException denied) {
            return problem(HttpStatus.FORBIDDEN);
        } catch (IllegalArgumentException invalid) {
            if (!acceptsCursor) throw invalid;
            return problem(HttpStatus.BAD_REQUEST);
        } catch (DataAccessException | TransactionException | IllegalStateException unavailable) {
            return problem(HttpStatus.SERVICE_UNAVAILABLE);
        }
    }

    private static ResponseEntity<?> problem(HttpStatus status) {
        return ResponseEntity.status(status).cacheControl(CacheControl.noStore())
                .contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .body(AuthenticationProblems.problem(status, UUID.randomUUID().toString()));
    }
}
