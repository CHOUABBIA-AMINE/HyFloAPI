/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : PositionManagementController
 * @CreatedOn   : 12-11-2026
 * @UpdatedOn   : 12-11-2026
 *
 * @Type        : Class
 * @Layer       : REST Controller
 * @Module      : Modules / Foundation / Organization
 * @Package     : dz.sh.hyflo.modules.foundation.organization.api.controller
 *
 * @Description : Exposes protected Organization management routes.
 */

package dz.sh.hyflo.modules.foundation.organization.api.controller;

import dz.sh.hyflo.modules.foundation.identity.application.service.SessionAuthenticationService.CurrentIdentity;
import dz.sh.hyflo.modules.foundation.organization.api.mapper.OrganizationManagementMapper;
import dz.sh.hyflo.modules.foundation.organization.api.request.OrganizationManagementRequests.*;
import dz.sh.hyflo.modules.foundation.organization.api.response.OrganizationManagementResponses.*;
import dz.sh.hyflo.modules.foundation.organization.application.service.OrganizationManagementService;
import dz.sh.hyflo.modules.foundation.organization.application.service.OrganizationManagementService.Names;
import dz.sh.hyflo.modules.foundation.organization.application.service.OrganizationManagementService.PositionDetails;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v1/platform/positions")
@RequiredArgsConstructor
public class PositionManagementController {
    private final OrganizationManagementService management;

    @GetMapping
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = PositionRecordPage.class)))
    public ResponseEntity<?> positions(
            @AuthenticationPrincipal CurrentIdentity principal,
            @RequestParam(name = "afterId", defaultValue = "0") long after,
            @RequestParam(name = "search", required = false) String search,
            Locale locale) {
        return OrganizationManagementController.reply(HttpStatus.OK, () ->
                OrganizationManagementMapper.positionPage(management.positions(principal, null, after, search, locale)));
    }

    @GetMapping("/{positionId}")
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = PositionRecord.class)))
    public ResponseEntity<?> position(
            @AuthenticationPrincipal CurrentIdentity principal,
            @PathVariable("positionId") long id,
            Locale locale) {
        return OrganizationManagementController.reply(HttpStatus.OK, () ->
                OrganizationManagementMapper.position(management.position(principal, id, locale)));
    }

    @GetMapping("/lookups/{catalog}")
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = LookupEntryPage.class)))
    public ResponseEntity<?> lookups(
            @AuthenticationPrincipal CurrentIdentity principal,
            @PathVariable("catalog") String catalog,
            @RequestParam(name = "afterId", defaultValue = "0") long after,
            Locale locale) {
        return OrganizationManagementController.reply(HttpStatus.OK, () ->
                OrganizationManagementMapper.lookupPage(management.lookups(principal, null, catalog, after, locale)));
    }

    @PostMapping
    @ApiResponse(responseCode = "201", content = @Content(schema = @Schema(implementation = PositionRecord.class)))
    public ResponseEntity<?> createPosition(
            @AuthenticationPrincipal CurrentIdentity principal,
            Locale locale,
            @Valid @RequestBody PositionCreate cmd) {
        return OrganizationManagementController.reply(HttpStatus.CREATED, () ->
                OrganizationManagementMapper.position(management.createPosition(principal, cmd.code(), new PositionDetails(new Names(cmd.titleAr(), cmd.titleFr(), cmd.titleEn()), new Names(cmd.descriptionAr(), cmd.descriptionFr(), cmd.descriptionEn()), cmd.positionLevelId(), cmd.statusId()), cmd.reason(), locale)));
    }

    @PutMapping("/{positionId}")
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = PositionRecord.class)))
    public ResponseEntity<?> amendPosition(
            @AuthenticationPrincipal CurrentIdentity principal,
            @PathVariable("positionId") long id,
            Locale locale,
            @Valid @RequestBody PositionAmend cmd) {
        return OrganizationManagementController.reply(HttpStatus.OK, () ->
                OrganizationManagementMapper.position(management.amendPosition(principal, id, new PositionDetails(new Names(cmd.titleAr(), cmd.titleFr(), cmd.titleEn()), new Names(cmd.descriptionAr(), cmd.descriptionFr(), cmd.descriptionEn()), cmd.positionLevelId(), cmd.statusId()), cmd.reason(), locale)));
    }

    @PostMapping("/{positionId}/deactivate")
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = PositionRecord.class)))
    public ResponseEntity<?> deactivate(
            @AuthenticationPrincipal CurrentIdentity principal,
            @PathVariable("positionId") long id,
            Locale locale,
            @Valid @RequestBody PositionDeactivate cmd) {
        return OrganizationManagementController.reply(HttpStatus.OK, () ->
                OrganizationManagementMapper.position(management.deactivate(principal, id, cmd.reason(), locale)));
    }

    @ExceptionHandler({org.springframework.web.bind.MethodArgumentNotValidException.class,
            org.springframework.http.converter.HttpMessageNotReadableException.class,
            org.springframework.web.bind.MissingServletRequestParameterException.class,
            org.springframework.web.method.annotation.MethodArgumentTypeMismatchException.class})
    public ResponseEntity<?> invalidRequest(Exception error) {
        return OrganizationManagementController.problem(HttpStatus.BAD_REQUEST);
    }
}
