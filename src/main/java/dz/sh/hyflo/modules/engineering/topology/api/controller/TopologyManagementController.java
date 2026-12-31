/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : TopologyManagementController
 * @CreatedOn   : 12-13-2026
 * @UpdatedOn   : 12-13-2026
 *
 * @Type        : Class
 * @Layer       : Controller
 * @Module      : Modules / Engineering / Topology
 * @Package     : dz.sh.hyflo.modules.engineering.topology.api.controller
 *
 * @Description : Serves company-scoped system, pipeline, segment and relationship workflows.
 */

package dz.sh.hyflo.modules.engineering.topology.api.controller;

import static dz.sh.hyflo.modules.engineering.topology.api.mapper.TopologyManagementMapper.*;


import dz.sh.hyflo.kernel.pagination.RegisterPageQuery;
import dz.sh.hyflo.platform.web.RegisterPageResponse;
import dz.sh.hyflo.modules.engineering.topology.api.request.TopologyManagementRequests.*;
import dz.sh.hyflo.modules.engineering.topology.api.response.TopologyManagementResponses.*;
import dz.sh.hyflo.modules.engineering.topology.application.service.TopologyManagementService;
import dz.sh.hyflo.modules.engineering.topology.application.service.TopologyManagementService.Revision;
import dz.sh.hyflo.modules.engineering.topology.application.service.TopologyManagementService.Scope;
import dz.sh.hyflo.modules.foundation.identity.application.service.SessionAuthenticationService.CurrentIdentity;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import java.util.Locale;
import java.util.UUID;
import java.util.function.Supplier;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v1")
@RequiredArgsConstructor
public class TopologyManagementController {
    private final TopologyManagementService service;

    @GetMapping(path = "/topology/systems", params = "!page")
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(oneOf = {SystemPage.class, SystemRegisterPage.class})))
    public ResponseEntity<?> systemPage(
            @AuthenticationPrincipal CurrentIdentity principal,
            @RequestParam("companyId") String companyId,
            @RequestParam(name = "afterId", defaultValue = "0") String afterId,
            @RequestParam(name = "search", required = false) String search,
            @RequestParam org.springframework.util.MultiValueMap<String, String> parameters,
            Locale locale) {
        return reply(HttpStatus.OK, () -> {
            validateRegisterParameters(parameters, java.util.Set.of("companyId", "afterId", "search"), true);
            return response(service.systemPage(new Scope(principal, id(companyId)), cursor(afterId), search, locale));
        });
    }

    @GetMapping(path = "/topology/systems", params = "page")
    @io.swagger.v3.oas.annotations.Operation(summary = "List authorized pipeline systems with page pagination")
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(oneOf = {SystemPage.class, SystemRegisterPage.class})))
    public ResponseEntity<?> systemRegister(
            @AuthenticationPrincipal CurrentIdentity principal,
            @RequestParam("companyId") String companyId,
            @io.swagger.v3.oas.annotations.Parameter(required = false, description = "Selects page mode; omit for legacy cursor mode")
            @RequestParam(name = "page", required = false) Integer page,
            @RequestParam(name = "size", defaultValue = "25") int size,
            @RequestParam(name = "search", required = false) String search,
            @RequestParam(name = "sort", defaultValue = "code,asc") String sort,
            @RequestParam(name = "ownerId", required = false) String ownerId,
            @RequestParam(name = "productId", required = false) String productId,
            @RequestParam(name = "systemTypeId", required = false) String systemTypeId,
            @RequestParam(name = "statusId", required = false) String statusId,
            @RequestParam org.springframework.util.MultiValueMap<String, String> parameters,
            Locale locale) {
        return reply(HttpStatus.OK, () -> {
            validateRegisterParameters(parameters, java.util.Set.of("companyId", "page", "size",
                    "search", "sort", "ownerId", "productId", "systemTypeId", "statusId"), false);
            // Binding is optional in the merged GET contract, but this page-mode handler requires a value.
            if (page == null) throw new IllegalArgumentException("Page is required in page mode.");
            return RegisterPageResponse.from(service.systemRegister(new Scope(principal, id(companyId)),
                    registerQuery(page, size, search, sort),
                    new TopologyManagementService.SystemRegisterFilters(optional(ownerId), optional(productId),
                            optional(systemTypeId), optional(statusId)), locale),
                    dz.sh.hyflo.modules.engineering.topology.api.mapper.TopologyManagementMapper::response);
        });
    }

    @GetMapping("/topology/pipelines")
    @io.swagger.v3.oas.annotations.Operation(summary = "List authorized pipelines independently of system selection")
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = PipelineRegisterPage.class)))
    public ResponseEntity<?> pipelineRegister(
            @AuthenticationPrincipal CurrentIdentity principal,
            @RequestParam("companyId") String companyId,
            @RequestParam("page") int page,
            @RequestParam(name = "size", defaultValue = "25") int size,
            @RequestParam(name = "search", required = false) String search,
            @RequestParam(name = "sort", defaultValue = "code,asc") String sort,
            @RequestParam(name = "systemId", required = false) String systemId,
            @RequestParam(name = "ownerId", required = false) String ownerId,
            @RequestParam(name = "productId", required = false) String productId,
            @RequestParam(name = "pipelineTypeId", required = false) String pipelineTypeId,
            @RequestParam(name = "statusId", required = false) String statusId,
            @RequestParam org.springframework.util.MultiValueMap<String, String> parameters,
            Locale locale) {
        return reply(HttpStatus.OK, () -> {
            validateRegisterParameters(parameters, java.util.Set.of("companyId", "page", "size",
                    "search", "sort", "systemId", "ownerId", "productId", "pipelineTypeId", "statusId"), false);
            return RegisterPageResponse.from(service.pipelineRegister(new Scope(principal, id(companyId)),
                    registerQuery(page, size, search, sort),
                    new TopologyManagementService.PipelineRegisterFilters(optional(systemId), optional(ownerId),
                            optional(productId), optional(pipelineTypeId), optional(statusId)), locale),
                    dz.sh.hyflo.modules.engineering.topology.api.mapper.TopologyManagementMapper::response);
        });
    }

    private static RegisterPageQuery registerQuery(int page, int size, String search, String sort) {
        String[] parts = sort.split(",", -1);
        if (parts.length != 2 || parts[0].isBlank()) {
            throw new IllegalArgumentException("Expected sort=field,asc|desc");
        }
        return new RegisterPageQuery(page, size, search, parts[0],
                RegisterPageQuery.SortDirection.valueOf(parts[1].strip().toUpperCase(Locale.ROOT)));
    }

    private static void validateRegisterParameters(org.springframework.util.MultiValueMap<String, String> parameters,
            java.util.Set<String> allowed, boolean cursorMode) {
        parameters.forEach((key, values) -> {
            if (!allowed.contains(key) || values.size() != 1 || (values.getFirst().isBlank() && !(cursorMode && key.equals("search")))) {
                throw new IllegalArgumentException("Invalid register parameter");
            }
        });
    }

    @GetMapping("/topology/systems/{systemId}")
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = SystemDetail.class)))
    public ResponseEntity<?> systemDetail(
            @AuthenticationPrincipal CurrentIdentity principal,
            @RequestParam("companyId") String companyId,
            @PathVariable("systemId") String systemId,
            Locale locale) {
        return reply(HttpStatus.OK, () -> response(service.systemDetail(
                new Scope(principal, id(companyId)), id(systemId), locale)));
    }

    @PostMapping(path = "/topology/systems", consumes = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponse(responseCode = "201", content = @Content(schema = @Schema(implementation = CommandResult.class)))
    public ResponseEntity<?> systemCreate(
            @AuthenticationPrincipal CurrentIdentity principal,
            @RequestParam("companyId") String companyId,
            @Valid @RequestBody SystemCreate request) {
        return reply(HttpStatus.CREATED, () -> response(service.systemCreate(
                new Scope(principal, id(companyId)), command(request), request.reason().strip())));
    }

    @PutMapping(path = "/topology/systems/{systemId}/profile", consumes = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = CommandResult.class)))
    public ResponseEntity<?> systemProfile(
            @AuthenticationPrincipal CurrentIdentity principal,
            @RequestParam("companyId") String companyId,
            @PathVariable("systemId") String systemId,
            @Valid @RequestBody SystemProfile request) {
        return reply(HttpStatus.OK, () -> response(service.systemProfile(
                new Scope(principal, id(companyId)), id(systemId), command(request),
                new Revision(cursor(request.expectedVersion()), request.reason().strip()))));
    }

    @PutMapping(path = "/topology/systems/{systemId}/ownership", consumes = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = CommandResult.class)))
    public ResponseEntity<?> systemOwnership(
            @AuthenticationPrincipal CurrentIdentity principal,
            @RequestParam("companyId") String companyId,
            @PathVariable("systemId") String systemId,
            @Valid @RequestBody Ownership request) {
        return reply(HttpStatus.OK, () -> response(service.systemOwnership(
                new Scope(principal, id(companyId)), id(systemId), command(request),
                new Revision(cursor(request.expectedVersion()), request.reason().strip()))));
    }

    @PutMapping(path = "/topology/systems/{systemId}/status", consumes = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = CommandResult.class)))
    public ResponseEntity<?> systemStatus(
            @AuthenticationPrincipal CurrentIdentity principal,
            @RequestParam("companyId") String companyId,
            @PathVariable("systemId") String systemId,
            @Valid @RequestBody Status request) {
        return reply(HttpStatus.OK, () -> response(service.systemStatus(
                new Scope(principal, id(companyId)), id(systemId), command(request),
                new Revision(cursor(request.expectedVersion()), request.reason().strip()))));
    }

    @PutMapping(path = "/topology/systems/{systemId}/lifecycle", consumes = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = CommandResult.class)))
    public ResponseEntity<?> systemLifecycle(
            @AuthenticationPrincipal CurrentIdentity principal,
            @RequestParam("companyId") String companyId,
            @PathVariable("systemId") String systemId,
            @Valid @RequestBody SystemLifecycle request) {
        return reply(HttpStatus.OK, () -> response(service.systemLifecycle(
                new Scope(principal, id(companyId)), id(systemId), command(request),
                new Revision(cursor(request.expectedVersion()), request.reason().strip()))));
    }

    @PutMapping(path = "/topology/systems/{systemId}/product", consumes = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = CommandResult.class)))
    public ResponseEntity<?> systemProduct(
            @AuthenticationPrincipal CurrentIdentity principal,
            @RequestParam("companyId") String companyId,
            @PathVariable("systemId") String systemId,
            @Valid @RequestBody SystemProduct request) {
        return reply(HttpStatus.OK, () -> response(service.systemProduct(
                new Scope(principal, id(companyId)), id(systemId), command(request),
                new Revision(cursor(request.expectedVersion()), request.reason().strip()))));
    }

    @GetMapping("/topology/systems/{systemId}/pipelines")
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = PipelinePage.class)))
    public ResponseEntity<?> pipelinePage(
            @AuthenticationPrincipal CurrentIdentity principal,
            @RequestParam("companyId") String companyId,
            @PathVariable("systemId") String systemId,
            @RequestParam(name = "afterId", defaultValue = "0") String afterId,
            @RequestParam(name = "search", required = false) String search,
            Locale locale) {
        return reply(HttpStatus.OK, () -> response(service.pipelinePage(
                new Scope(principal, id(companyId)), id(systemId), cursor(afterId), search, locale)));
    }

    @GetMapping("/topology/pipelines/{pipelineId}")
    @io.swagger.v3.oas.annotations.Operation(summary = "Read an authorized pipeline independently of system selection")
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = PipelineDetail.class)))
    public ResponseEntity<?> independentPipelineDetail(
            @AuthenticationPrincipal CurrentIdentity principal,
            @RequestParam("companyId") String companyId,
            @PathVariable("pipelineId") String pipelineId,
            Locale locale) {
        return reply(HttpStatus.OK, () -> response(service.independentPipelineDetail(
                new Scope(principal, id(companyId)), id(pipelineId), locale)));
    }

    @GetMapping("/topology/systems/{systemId}/pipelines/{pipelineId}")
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = PipelineDetail.class)))
    public ResponseEntity<?> pipelineDetail(
            @AuthenticationPrincipal CurrentIdentity principal,
            @RequestParam("companyId") String companyId,
            @PathVariable("systemId") String systemId,
            @PathVariable("pipelineId") String pipelineId,
            Locale locale) {
        return reply(HttpStatus.OK, () -> response(service.pipelineDetail(
                new Scope(principal, id(companyId)), id(systemId), id(pipelineId), locale)));
    }

    @PostMapping(path = "/topology/systems/{systemId}/pipelines", consumes = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponse(responseCode = "201", content = @Content(schema = @Schema(implementation = CommandResult.class)))
    public ResponseEntity<?> pipelineCreate(
            @AuthenticationPrincipal CurrentIdentity principal,
            @RequestParam("companyId") String companyId,
            @PathVariable("systemId") String systemId,
            @Valid @RequestBody PipelineCreate request) {
        return reply(HttpStatus.CREATED, () -> response(service.pipelineCreate(
                new Scope(principal, id(companyId)), id(systemId), command(request),
                new Revision(cursor(request.expectedVersion()), request.reason().strip()))));
    }

    @PutMapping(path = "/topology/systems/{systemId}/pipelines/{pipelineId}/profile", consumes = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = CommandResult.class)))
    public ResponseEntity<?> pipelineProfile(
            @AuthenticationPrincipal CurrentIdentity principal,
            @RequestParam("companyId") String companyId,
            @PathVariable("systemId") String systemId,
            @PathVariable("pipelineId") String pipelineId,
            @Valid @RequestBody PipelineProfile request) {
        return reply(HttpStatus.OK, () -> response(service.pipelineProfile(
                new Scope(principal, id(companyId)), id(systemId), id(pipelineId), command(request),
                new Revision(cursor(request.expectedVersion()), request.reason().strip()))));
    }

    @PutMapping(path = "/topology/systems/{systemId}/pipelines/{pipelineId}/technical", consumes = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = CommandResult.class)))
    public ResponseEntity<?> pipelineTechnical(
            @AuthenticationPrincipal CurrentIdentity principal,
            @RequestParam("companyId") String companyId,
            @PathVariable("systemId") String systemId,
            @PathVariable("pipelineId") String pipelineId,
            @Valid @RequestBody PipelineTechnical request) {
        return reply(HttpStatus.OK, () -> response(service.pipelineTechnical(
                new Scope(principal, id(companyId)), id(systemId), id(pipelineId), command(request),
                new Revision(cursor(request.expectedVersion()), request.reason().strip()))));
    }

    @PutMapping(path = "/topology/systems/{systemId}/pipelines/{pipelineId}/endpoints", consumes = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = CommandResult.class)))
    public ResponseEntity<?> pipelineEndpoints(
            @AuthenticationPrincipal CurrentIdentity principal,
            @RequestParam("companyId") String companyId,
            @PathVariable("systemId") String systemId,
            @PathVariable("pipelineId") String pipelineId,
            @Valid @RequestBody Endpoints request) {
        return reply(HttpStatus.OK, () -> response(service.pipelineEndpoints(
                new Scope(principal, id(companyId)), id(systemId), id(pipelineId), command(request),
                new Revision(cursor(request.expectedVersion()), request.reason().strip()))));
    }

    @PutMapping(path = "/topology/systems/{systemId}/pipelines/{pipelineId}/ownership", consumes = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = CommandResult.class)))
    public ResponseEntity<?> pipelineOwnership(
            @AuthenticationPrincipal CurrentIdentity principal,
            @RequestParam("companyId") String companyId,
            @PathVariable("systemId") String systemId,
            @PathVariable("pipelineId") String pipelineId,
            @Valid @RequestBody Ownership request) {
        return reply(HttpStatus.OK, () -> response(service.pipelineOwnership(
                new Scope(principal, id(companyId)), id(systemId), id(pipelineId), command(request),
                new Revision(cursor(request.expectedVersion()), request.reason().strip()))));
    }

    @PutMapping(path = "/topology/systems/{systemId}/pipelines/{pipelineId}/status", consumes = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = CommandResult.class)))
    public ResponseEntity<?> pipelineStatus(
            @AuthenticationPrincipal CurrentIdentity principal,
            @RequestParam("companyId") String companyId,
            @PathVariable("systemId") String systemId,
            @PathVariable("pipelineId") String pipelineId,
            @Valid @RequestBody Status request) {
        return reply(HttpStatus.OK, () -> response(service.pipelineStatus(
                new Scope(principal, id(companyId)), id(systemId), id(pipelineId), command(request),
                new Revision(cursor(request.expectedVersion()), request.reason().strip()))));
    }

    @PutMapping(path = "/topology/systems/{systemId}/pipelines/{pipelineId}/lifecycle", consumes = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = CommandResult.class)))
    public ResponseEntity<?> pipelineAssetLifecycle(
            @AuthenticationPrincipal CurrentIdentity principal,
            @RequestParam("companyId") String companyId,
            @PathVariable("systemId") String systemId,
            @PathVariable("pipelineId") String pipelineId,
            @Valid @RequestBody AssetLifecycle request) {
        return reply(HttpStatus.OK, () -> response(service.pipelineAssetLifecycle(
                new Scope(principal, id(companyId)), id(systemId), id(pipelineId), command(request),
                new Revision(cursor(request.expectedVersion()), request.reason().strip()))));
    }

    @GetMapping("/topology/systems/{systemId}/pipelines/{pipelineId}/segments")
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = SegmentPage.class)))
    public ResponseEntity<?> segmentPage(
            @AuthenticationPrincipal CurrentIdentity principal,
            @RequestParam("companyId") String companyId,
            @PathVariable("systemId") String systemId,
            @PathVariable("pipelineId") String pipelineId,
            @RequestParam(name = "afterId", defaultValue = "0") String afterId,
            @RequestParam(name = "search", required = false) String search,
            Locale locale) {
        return reply(HttpStatus.OK, () -> response(service.segmentPage(
                new Scope(principal, id(companyId)), id(systemId), id(pipelineId), cursor(afterId), search, locale)));
    }

    @GetMapping("/topology/systems/{systemId}/pipelines/{pipelineId}/segments/{segmentId}")
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = SegmentDetail.class)))
    public ResponseEntity<?> segmentDetail(
            @AuthenticationPrincipal CurrentIdentity principal,
            @RequestParam("companyId") String companyId,
            @PathVariable("systemId") String systemId,
            @PathVariable("pipelineId") String pipelineId,
            @PathVariable("segmentId") String segmentId,
            Locale locale) {
        return reply(HttpStatus.OK, () -> response(service.segmentDetail(
                new Scope(principal, id(companyId)), id(systemId), id(pipelineId), id(segmentId), locale)));
    }

    @PostMapping(path = "/topology/systems/{systemId}/pipelines/{pipelineId}/segments", consumes = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponse(responseCode = "201", content = @Content(schema = @Schema(implementation = CommandResult.class)))
    public ResponseEntity<?> segmentCreate(
            @AuthenticationPrincipal CurrentIdentity principal,
            @RequestParam("companyId") String companyId,
            @PathVariable("systemId") String systemId,
            @PathVariable("pipelineId") String pipelineId,
            @Valid @RequestBody SegmentCreate request) {
        return reply(HttpStatus.CREATED, () -> response(service.segmentCreate(
                new Scope(principal, id(companyId)), id(systemId), id(pipelineId), command(request),
                new Revision(cursor(request.expectedVersion()), request.reason().strip()))));
    }

    @PutMapping(path = "/topology/systems/{systemId}/pipelines/{pipelineId}/segments/{segmentId}/profile", consumes = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = CommandResult.class)))
    public ResponseEntity<?> segmentProfile(
            @AuthenticationPrincipal CurrentIdentity principal,
            @RequestParam("companyId") String companyId,
            @PathVariable("systemId") String systemId,
            @PathVariable("pipelineId") String pipelineId,
            @PathVariable("segmentId") String segmentId,
            @Valid @RequestBody SegmentProfile request) {
        return reply(HttpStatus.OK, () -> response(service.segmentProfile(
                new Scope(principal, id(companyId)), id(systemId), id(pipelineId), id(segmentId), command(request),
                new Revision(cursor(request.expectedVersion()), request.reason().strip()))));
    }

    @PutMapping(path = "/topology/systems/{systemId}/pipelines/{pipelineId}/segments/{segmentId}/technical", consumes = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = CommandResult.class)))
    public ResponseEntity<?> segmentTechnical(
            @AuthenticationPrincipal CurrentIdentity principal,
            @RequestParam("companyId") String companyId,
            @PathVariable("systemId") String systemId,
            @PathVariable("pipelineId") String pipelineId,
            @PathVariable("segmentId") String segmentId,
            @Valid @RequestBody SegmentTechnical request) {
        return reply(HttpStatus.OK, () -> response(service.segmentTechnical(
                new Scope(principal, id(companyId)), id(systemId), id(pipelineId), id(segmentId), command(request),
                new Revision(cursor(request.expectedVersion()), request.reason().strip()))));
    }

    @PutMapping(path = "/topology/systems/{systemId}/pipelines/{pipelineId}/segments/{segmentId}/chainage", consumes = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = CommandResult.class)))
    public ResponseEntity<?> segmentChainage(
            @AuthenticationPrincipal CurrentIdentity principal,
            @RequestParam("companyId") String companyId,
            @PathVariable("systemId") String systemId,
            @PathVariable("pipelineId") String pipelineId,
            @PathVariable("segmentId") String segmentId,
            @Valid @RequestBody SegmentChainage request) {
        return reply(HttpStatus.OK, () -> response(service.segmentChainage(
                new Scope(principal, id(companyId)), id(systemId), id(pipelineId), id(segmentId), command(request),
                new Revision(cursor(request.expectedVersion()), request.reason().strip()))));
    }

    @PutMapping(path = "/topology/systems/{systemId}/pipelines/{pipelineId}/segments/{segmentId}/endpoints", consumes = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = CommandResult.class)))
    public ResponseEntity<?> segmentEndpoints(
            @AuthenticationPrincipal CurrentIdentity principal,
            @RequestParam("companyId") String companyId,
            @PathVariable("systemId") String systemId,
            @PathVariable("pipelineId") String pipelineId,
            @PathVariable("segmentId") String segmentId,
            @Valid @RequestBody Endpoints request) {
        return reply(HttpStatus.OK, () -> response(service.segmentEndpoints(
                new Scope(principal, id(companyId)), id(systemId), id(pipelineId), id(segmentId), command(request),
                new Revision(cursor(request.expectedVersion()), request.reason().strip()))));
    }

    @PutMapping(path = "/topology/systems/{systemId}/pipelines/{pipelineId}/segments/{segmentId}/manager", consumes = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = CommandResult.class)))
    public ResponseEntity<?> segmentManager(
            @AuthenticationPrincipal CurrentIdentity principal,
            @RequestParam("companyId") String companyId,
            @PathVariable("systemId") String systemId,
            @PathVariable("pipelineId") String pipelineId,
            @PathVariable("segmentId") String segmentId,
            @Valid @RequestBody SegmentManager request) {
        return reply(HttpStatus.OK, () -> response(service.segmentManager(
                new Scope(principal, id(companyId)), id(systemId), id(pipelineId), id(segmentId), command(request),
                new Revision(cursor(request.expectedVersion()), request.reason().strip()))));
    }

    @PutMapping(path = "/topology/systems/{systemId}/pipelines/{pipelineId}/segments/{segmentId}/status", consumes = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = CommandResult.class)))
    public ResponseEntity<?> segmentStatus(
            @AuthenticationPrincipal CurrentIdentity principal,
            @RequestParam("companyId") String companyId,
            @PathVariable("systemId") String systemId,
            @PathVariable("pipelineId") String pipelineId,
            @PathVariable("segmentId") String segmentId,
            @Valid @RequestBody Status request) {
        return reply(HttpStatus.OK, () -> response(service.segmentStatus(
                new Scope(principal, id(companyId)), id(systemId), id(pipelineId), id(segmentId), command(request),
                new Revision(cursor(request.expectedVersion()), request.reason().strip()))));
    }

    @PutMapping(path = "/topology/systems/{systemId}/pipelines/{pipelineId}/segments/{segmentId}/lifecycle", consumes = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = CommandResult.class)))
    public ResponseEntity<?> segmentAssetLifecycle(
            @AuthenticationPrincipal CurrentIdentity principal,
            @RequestParam("companyId") String companyId,
            @PathVariable("systemId") String systemId,
            @PathVariable("pipelineId") String pipelineId,
            @PathVariable("segmentId") String segmentId,
            @Valid @RequestBody AssetLifecycle request) {
        return reply(HttpStatus.OK, () -> response(service.segmentAssetLifecycle(
                new Scope(principal, id(companyId)), id(systemId), id(pipelineId), id(segmentId), command(request),
                new Revision(cursor(request.expectedVersion()), request.reason().strip()))));
    }

    @GetMapping("/topology/systems/{systemId}/pipelines/{pipelineId}/segments/{segmentId}/coordinates")
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = CoordinatePage.class)))
    public ResponseEntity<?> coordinatePage(
            @AuthenticationPrincipal CurrentIdentity principal,
            @RequestParam("companyId") String companyId,
            @PathVariable("systemId") String systemId,
            @PathVariable("pipelineId") String pipelineId,
            @PathVariable("segmentId") String segmentId,
            @RequestParam(name = "afterSequence", defaultValue = "0") String afterSequence,
            Locale locale) {
        return reply(HttpStatus.OK, () -> response(service.coordinatePage(
                new Scope(principal, id(companyId)), id(systemId), id(pipelineId), id(segmentId),
                sequence(afterSequence), locale)));
    }

    @PostMapping(path = "/topology/systems/{systemId}/pipelines/{pipelineId}/segments/{segmentId}/coordinates", consumes = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponse(responseCode = "201", content = @Content(schema = @Schema(implementation = CommandResult.class)))
    public ResponseEntity<?> coordinateCreate(
            @AuthenticationPrincipal CurrentIdentity principal,
            @RequestParam("companyId") String companyId,
            @PathVariable("systemId") String systemId,
            @PathVariable("pipelineId") String pipelineId,
            @PathVariable("segmentId") String segmentId,
            @Valid @RequestBody CoordinateCreate request) {
        return reply(HttpStatus.CREATED, () -> response(service.coordinateCreate(
                new Scope(principal, id(companyId)), id(systemId), id(pipelineId), id(segmentId), command(request),
                new Revision(cursor(request.expectedVersion()), request.reason().strip()))));
    }

    @PutMapping(path = "/topology/systems/{systemId}/pipelines/{pipelineId}/segments/{segmentId}/coordinates/{coordinateId}", consumes = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = CommandResult.class)))
    public ResponseEntity<?> coordinateCorrection(
            @AuthenticationPrincipal CurrentIdentity principal,
            @RequestParam("companyId") String companyId,
            @PathVariable("systemId") String systemId,
            @PathVariable("pipelineId") String pipelineId,
            @PathVariable("segmentId") String segmentId,
            @PathVariable("coordinateId") String coordinateId,
            @Valid @RequestBody CoordinateCorrection request) {
        return reply(HttpStatus.OK, () -> response(service.coordinateCorrection(
                new Scope(principal, id(companyId)), id(systemId), id(pipelineId), id(segmentId), id(coordinateId),
                command(request),
                new Revision(cursor(request.expectedVersion()), request.reason().strip()))));
    }

    @GetMapping("/topology/systems/{systemId}/nodes")
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = NodePage.class)))
    public ResponseEntity<?> nodePage(
            @AuthenticationPrincipal CurrentIdentity principal,
            @RequestParam("companyId") String companyId,
            @PathVariable("systemId") String systemId,
            @RequestParam(name = "afterId", defaultValue = "0") String afterId,
            Locale locale) {
        return reply(HttpStatus.OK, () -> response(service.nodePage(
                new Scope(principal, id(companyId)), id(systemId), cursor(afterId), locale)));
    }

    @PutMapping(path = "/topology/systems/{systemId}/nodes/{nodeId}", consumes = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = CommandResult.class)))
    public ResponseEntity<?> nodeCorrection(
            @AuthenticationPrincipal CurrentIdentity principal,
            @RequestParam("companyId") String companyId,
            @PathVariable("systemId") String systemId,
            @PathVariable("nodeId") String nodeId,
            @Valid @RequestBody NodeCorrection request) {
        return reply(HttpStatus.OK, () -> response(service.nodeCorrection(
                new Scope(principal, id(companyId)), id(systemId), id(nodeId), command(request),
                new Revision(cursor(request.expectedVersion()), request.reason().strip()))));
    }

    @GetMapping("/topology/systems/{systemId}/connections")
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = ConnectionPage.class)))
    public ResponseEntity<?> connectionPage(
            @AuthenticationPrincipal CurrentIdentity principal,
            @RequestParam("companyId") String companyId,
            @PathVariable("systemId") String systemId,
            @RequestParam(name = "afterId", defaultValue = "0") String afterId,
            Locale locale) {
        return reply(HttpStatus.OK, () -> response(service.connectionPage(
                new Scope(principal, id(companyId)), id(systemId), cursor(afterId), locale)));
    }

    @PostMapping(path = "/topology/systems/{systemId}/connections", consumes = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponse(responseCode = "201", content = @Content(schema = @Schema(implementation = CommandResult.class)))
    public ResponseEntity<?> connectionCreate(
            @AuthenticationPrincipal CurrentIdentity principal,
            @RequestParam("companyId") String companyId,
            @PathVariable("systemId") String systemId,
            @Valid @RequestBody ConnectionCreate request) {
        return reply(HttpStatus.CREATED, () -> response(service.connectionCreate(
                new Scope(principal, id(companyId)), id(systemId), command(request),
                new Revision(cursor(request.expectedVersion()), request.reason().strip()))));
    }

    @PutMapping(path = "/topology/systems/{systemId}/connections/{connectionId}", consumes = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = CommandResult.class)))
    public ResponseEntity<?> connectionCorrection(
            @AuthenticationPrincipal CurrentIdentity principal,
            @RequestParam("companyId") String companyId,
            @PathVariable("systemId") String systemId,
            @PathVariable("connectionId") String connectionId,
            @Valid @RequestBody ConnectionCorrection request) {
        return reply(HttpStatus.OK, () -> response(service.connectionCorrection(
                new Scope(principal, id(companyId)), id(systemId), id(connectionId), command(request),
                new Revision(cursor(request.expectedVersion()), request.reason().strip()))));
    }

    @GetMapping("/topology/systems/{systemId}/pipelines/{pipelineId}/suppliers")
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = SupplierPage.class)))
    public ResponseEntity<?> supplierPage(
            @AuthenticationPrincipal CurrentIdentity principal,
            @RequestParam("companyId") String companyId,
            @PathVariable("systemId") String systemId,
            @PathVariable("pipelineId") String pipelineId,
            @RequestParam(name = "afterId", defaultValue = "0") String afterId,
            Locale locale) {
        return reply(HttpStatus.OK, () -> response(service.supplierPage(
                new Scope(principal, id(companyId)), id(systemId), id(pipelineId), cursor(afterId), locale)));
    }

    @PostMapping(path = "/topology/systems/{systemId}/pipelines/{pipelineId}/suppliers", consumes = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponse(responseCode = "201", content = @Content(schema = @Schema(implementation = CommandResult.class)))
    public ResponseEntity<?> supplierCreate(
            @AuthenticationPrincipal CurrentIdentity principal,
            @RequestParam("companyId") String companyId,
            @PathVariable("systemId") String systemId,
            @PathVariable("pipelineId") String pipelineId,
            @Valid @RequestBody SupplierCreate request) {
        return reply(HttpStatus.CREATED, () -> response(service.supplierCreate(
                new Scope(principal, id(companyId)), id(systemId), id(pipelineId), command(request),
                new Revision(cursor(request.expectedVersion()), request.reason().strip()))));
    }

    @PutMapping(path = "/topology/systems/{systemId}/pipelines/{pipelineId}/suppliers/{supplierId}", consumes = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = CommandResult.class)))
    public ResponseEntity<?> supplierCorrection(
            @AuthenticationPrincipal CurrentIdentity principal,
            @RequestParam("companyId") String companyId,
            @PathVariable("systemId") String systemId,
            @PathVariable("pipelineId") String pipelineId,
            @PathVariable("supplierId") String supplierId,
            @Valid @RequestBody SupplierCorrection request) {
        return reply(HttpStatus.OK, () -> response(service.supplierCorrection(
                new Scope(principal, id(companyId)), id(systemId), id(pipelineId), id(supplierId), command(request),
                new Revision(cursor(request.expectedVersion()), request.reason().strip()))));
    }

    @GetMapping("/topology/systems/{systemId}/facilities")
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = SystemFacilityPage.class)))
    public ResponseEntity<?> systemFacilityPage(
            @AuthenticationPrincipal CurrentIdentity principal,
            @RequestParam("companyId") String companyId,
            @PathVariable("systemId") String systemId,
            @RequestParam(name = "afterId", defaultValue = "0") String afterId,
            Locale locale) {
        return reply(HttpStatus.OK, () -> response(service.systemFacilityPage(
                new Scope(principal, id(companyId)), id(systemId), cursor(afterId), locale)));
    }

    @GetMapping("/topology/facilities/{facilityId}/systems")
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = FacilitySystemPage.class)))
    public ResponseEntity<?> facilitySystemPage(
            @AuthenticationPrincipal CurrentIdentity principal,
            @RequestParam("companyId") String companyId,
            @PathVariable("facilityId") String facilityId,
            @RequestParam(name = "afterId", defaultValue = "0") String afterId,
            Locale locale) {
        return reply(HttpStatus.OK, () -> response(service.facilitySystemPage(
                new Scope(principal, id(companyId)), id(facilityId), cursor(afterId), locale)));
    }

    @PostMapping(path = "/topology/systems/{systemId}/facilities", consumes = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponse(responseCode = "201", content = @Content(schema = @Schema(implementation = CommandResult.class)))
    public ResponseEntity<?> systemFacilityLink(
            @AuthenticationPrincipal CurrentIdentity principal,
            @RequestParam("companyId") String companyId,
            @PathVariable("systemId") String systemId,
            @Valid @RequestBody SystemFacilityLink request) {
        return reply(HttpStatus.CREATED, () -> response(service.systemFacilityLink(
                new Scope(principal, id(companyId)), id(systemId), command(request),
                new Revision(cursor(request.expectedVersion()), request.reason().strip()))));
    }

    @PostMapping(path = "/topology/systems/{systemId}/facilities/{associationId}/unlink", consumes = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = CommandResult.class)))
    public ResponseEntity<?> unlinkFacility(
            @AuthenticationPrincipal CurrentIdentity principal,
            @RequestParam("companyId") String companyId,
            @PathVariable("systemId") String systemId,
            @PathVariable("associationId") String associationId,
            @Valid @RequestBody VersionedReason request) {
        return reply(HttpStatus.OK, () -> response(service.unlinkFacility(
                new Scope(principal, id(companyId)), id(systemId), id(associationId),
                new Revision(cursor(request.expectedVersion()), request.reason().strip()))));
    }

    @GetMapping("/topology/lookups/{catalog}")
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = LookupPage.class)))
    public ResponseEntity<?> lookupPage(
            @AuthenticationPrincipal CurrentIdentity principal,
            @RequestParam("companyId") String companyId,
            @PathVariable("catalog") String catalog,
            @RequestParam(name = "afterId", defaultValue = "0") String afterId,
            @RequestParam(name = "search", required = false) String search,
            Locale locale) {
        return reply(HttpStatus.OK, () -> response(service.lookupPage(
                new Scope(principal, id(companyId)), catalog, cursor(afterId), search, locale)));
    }

    static ResponseEntity<?> reply(HttpStatus status, Supplier<?> action) {
        try {
            return ResponseEntity.status(status).cacheControl(CacheControl.noStore()).body(action.get());
        } catch (org.springframework.security.core.AuthenticationException error) {
            return problem(HttpStatus.UNAUTHORIZED);
        } catch (org.springframework.security.access.AccessDeniedException error) {
            return problem(HttpStatus.FORBIDDEN);
        } catch (IllegalArgumentException | ArithmeticException error) {
            return problem(HttpStatus.BAD_REQUEST);
        } catch (org.springframework.dao.DataIntegrityViolationException error) {
            for (Throwable cause = error; cause != null && cause != cause.getCause(); cause = cause.getCause()) {
                if (cause instanceof java.sql.SQLException sql && sql.getErrorCode() == 1062) {
                    return problem(HttpStatus.CONFLICT);
                }
            }
            return problem(HttpStatus.SERVICE_UNAVAILABLE);
        } catch (org.springframework.dao.OptimisticLockingFailureException | jakarta.persistence.OptimisticLockException error) {
            return problem(HttpStatus.CONFLICT);
        } catch (IllegalStateException error) {
            return problem(HttpStatus.CONFLICT);
        } catch (org.springframework.dao.DataAccessException | org.springframework.transaction.TransactionException | jakarta.persistence.PersistenceException error) {
            return problem(HttpStatus.SERVICE_UNAVAILABLE);
        }
    }

    static ResponseEntity<?> problem(HttpStatus status) {
        var reply = ResponseEntity.status(status).cacheControl(CacheControl.noStore()).contentType(MediaType.APPLICATION_PROBLEM_JSON);
        if (status == HttpStatus.UNAUTHORIZED) reply.header("WWW-Authenticate", "Bearer");
        return reply.body(dz.sh.hyflo.platform.exception.AuthenticationProblems.problem(status, UUID.randomUUID().toString()));
    }

    @ExceptionHandler({org.springframework.web.bind.MethodArgumentNotValidException.class,
            org.springframework.http.converter.HttpMessageNotReadableException.class,
            org.springframework.web.bind.MissingServletRequestParameterException.class,
            org.springframework.web.method.annotation.MethodArgumentTypeMismatchException.class})
    public ResponseEntity<?> invalidRequest(Exception error) {
        return problem(HttpStatus.BAD_REQUEST);
    }
}
