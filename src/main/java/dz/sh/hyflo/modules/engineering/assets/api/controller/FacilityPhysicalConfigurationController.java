/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : FacilityPhysicalConfigurationController
 * @CreatedOn   : 12-26-2026
 * @UpdatedOn   : 12-26-2026
 *
 * @Type        : Class
 * @Layer       : Controller
 * @Module      : Modules / Engineering / Assets
 * @Package     : dz.sh.hyflo.modules.engineering.assets.api.controller
 *
 * @Description : Exposes authorized facility physical configuration operations.
 */

package dz.sh.hyflo.modules.engineering.assets.api.controller;

import static dz.sh.hyflo.modules.engineering.assets.api.mapper.FacilityPhysicalConfigurationMapper.*;
import static dz.sh.hyflo.modules.engineering.assets.api.controller.FacilityManagementController.reply;

import dz.sh.hyflo.modules.engineering.assets.api.request.FacilityPhysicalConfigurationRequests.Replacement;
import dz.sh.hyflo.modules.engineering.assets.api.response.FacilityPhysicalConfigurationResponses.Snapshot;
import dz.sh.hyflo.modules.engineering.assets.api.response.FacilityPhysicalConfigurationResponses.Page;
import dz.sh.hyflo.modules.engineering.assets.application.service.FacilityPhysicalConfigurationService;
import dz.sh.hyflo.modules.engineering.assets.application.service.FacilityPhysicalConfigurationService.Scope;
import dz.sh.hyflo.modules.foundation.identity.application.service.SessionAuthenticationService.CurrentIdentity;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v1/facilities/{facilityId}/configuration")
@RequiredArgsConstructor
public class FacilityPhysicalConfigurationController {
    private final FacilityPhysicalConfigurationService service;

    @GetMapping
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = Snapshot.class)))
    public ResponseEntity<?> current(
            @AuthenticationPrincipal CurrentIdentity principal,
            @RequestParam("companyId") String companyId,
            @PathVariable("facilityId") String facilityId) {
        return reply(HttpStatus.OK, () -> response(service.current(
                new Scope(principal, id(companyId)), id(facilityId))));
    }

    @PutMapping
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = Snapshot.class)))
    public ResponseEntity<?> replace(
            @AuthenticationPrincipal CurrentIdentity principal,
            @RequestParam("companyId") String companyId,
            @PathVariable("facilityId") String facilityId,
            @Valid @RequestBody Replacement request) {
        return reply(HttpStatus.OK, () -> response(service.replace(
                new Scope(principal, id(companyId)), id(facilityId), command(request))));
    }

    @GetMapping("/revisions")
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = Page.class)))
    public ResponseEntity<?> history(
            @AuthenticationPrincipal CurrentIdentity principal,
            @RequestParam("companyId") String companyId,
            @PathVariable("facilityId") String facilityId,
            @RequestParam(name = "afterId", defaultValue = "0") String afterId,
            @RequestParam(name = "limit", defaultValue = "100") int limit) {
        return reply(HttpStatus.OK, () -> response(service.history(
                new Scope(principal, id(companyId)), id(facilityId), cursor(afterId), limit)));
    }

    @GetMapping("/revisions/{revisionId}")
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = Snapshot.class)))
    public ResponseEntity<?> revision(
            @AuthenticationPrincipal CurrentIdentity principal,
            @RequestParam("companyId") String companyId,
            @PathVariable("facilityId") String facilityId,
            @PathVariable("revisionId") String revisionId) {
        return reply(HttpStatus.OK, () -> response(service.revision(
                new Scope(principal, id(companyId)), id(facilityId), id(revisionId))));
    }

    @ExceptionHandler({org.springframework.web.bind.MethodArgumentNotValidException.class,
            org.springframework.http.converter.HttpMessageNotReadableException.class,
            org.springframework.web.bind.MissingServletRequestParameterException.class,
            org.springframework.web.method.annotation.MethodArgumentTypeMismatchException.class})
    public ResponseEntity<?> invalidRequest(Exception error) {
        return FacilityManagementController.problem(HttpStatus.BAD_REQUEST);
    }
}
