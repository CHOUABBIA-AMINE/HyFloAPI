/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : GraphicalSymbolController
 * @CreatedOn   : 12-16-2026
 * @UpdatedOn   : 12-16-2026
 *
 * @Type        : Class
 * @Layer       : REST Controller
 * @Module      : Modules / Engineering / Assets
 * @Package     : dz.sh.hyflo.modules.engineering.assets.api.controller
 *
 * @Description : Publishes the admitted visual and secured administrative graphical symbol routes.
 */

package dz.sh.hyflo.modules.engineering.assets.api.controller;

import dz.sh.hyflo.modules.engineering.assets.api.request.GraphicalSymbolRequest.*;
import dz.sh.hyflo.modules.engineering.assets.api.response.GraphicalSymbolResponse;
import dz.sh.hyflo.modules.engineering.assets.application.service.GraphicalSymbolService;
import dz.sh.hyflo.modules.foundation.identity.application.service.SessionAuthenticationService.CurrentIdentity;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v1")
public class GraphicalSymbolController {
    private final GraphicalSymbolService symbols;

    public GraphicalSymbolController(GraphicalSymbolService symbols) { this.symbols = symbols; }

    @GetMapping("/graphical-symbols")
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = GraphicalSymbolResponse.VisualPage.class)))
    public ResponseEntity<?> visual(@AuthenticationPrincipal CurrentIdentity principal,
            @RequestParam(name = "afterId", required = false) String afterId) {
        return FacilityClassificationController.respond(HttpStatus.OK, () -> GraphicalSymbolResponse.visual(symbols.visual(principal, afterId)));
    }

    @GetMapping("/platform/facility-classification/symbols")
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = GraphicalSymbolResponse.AdministrativePage.class)))
    public ResponseEntity<?> administrative(@AuthenticationPrincipal CurrentIdentity principal,
            @RequestParam(name = "afterId", required = false) String afterId) {
        return FacilityClassificationController.respond(HttpStatus.OK, () -> GraphicalSymbolResponse.administrative(symbols.administrative(principal, afterId)));
    }

    @PostMapping("/platform/facility-classification/symbols")
    @ApiResponse(responseCode = "201", content = @Content(schema = @Schema(implementation = GraphicalSymbolResponse.Administrative.class)))
    public ResponseEntity<?> create(@AuthenticationPrincipal CurrentIdentity principal, @RequestBody Create request) {
        return FacilityClassificationController.respond(HttpStatus.CREATED, () -> GraphicalSymbolResponse.administrative(
                symbols.create(principal, request.code(), request.nameAr(), request.nameFr(), request.nameEn(), request.svgContent())));
    }

    @PutMapping("/platform/facility-classification/symbols/{symbolId}")
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = GraphicalSymbolResponse.Administrative.class)))
    public ResponseEntity<?> amend(@AuthenticationPrincipal CurrentIdentity principal, @PathVariable("symbolId") String symbolId,
            @RequestBody Amend request) {
        return FacilityClassificationController.respond(HttpStatus.OK, () -> GraphicalSymbolResponse.administrative(
                symbols.amend(principal, symbolId, request.expectedVersion(), request.nameAr(), request.nameFr(), request.nameEn(), request.svgContent())));
    }

    @PostMapping("/platform/facility-classification/symbols/{symbolId}/retire")
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = GraphicalSymbolResponse.Administrative.class)))
    public ResponseEntity<?> retire(@AuthenticationPrincipal CurrentIdentity principal, @PathVariable("symbolId") String symbolId,
            @RequestBody Retire request) {
        return FacilityClassificationController.respond(HttpStatus.OK, () -> GraphicalSymbolResponse.administrative(
                symbols.retire(principal, symbolId, request.expectedVersion())));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<?> malformed() { return FacilityClassificationController.problem(HttpStatus.BAD_REQUEST); }
}
