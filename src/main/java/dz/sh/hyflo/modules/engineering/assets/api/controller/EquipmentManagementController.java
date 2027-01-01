/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : EquipmentManagementController
 * @CreatedOn   : 12-13-2026
 * @UpdatedOn   : 12-26-2026
 *
 * @Type        : Class
 * @Layer       : API
 * @Module      : Modules / Engineering / Assets
 * @Package     : dz.sh.hyflo.modules.engineering.assets.api.controller
 *
 * @Description : Handles authorized equipment directories and named changes.
 */

package dz.sh.hyflo.modules.engineering.assets.api.controller;

import static dz.sh.hyflo.modules.engineering.assets.api.mapper.EquipmentManagementMapper.*;


import dz.sh.hyflo.kernel.pagination.RegisterPageQuery;
import dz.sh.hyflo.platform.web.RegisterPageResponse;
import dz.sh.hyflo.modules.engineering.assets.api.request.EquipmentManagementRequests.*;
import dz.sh.hyflo.modules.engineering.assets.api.response.EquipmentManagementResponses.*;
import dz.sh.hyflo.modules.engineering.assets.application.service.EquipmentManagementService;
import dz.sh.hyflo.modules.engineering.assets.application.service.EquipmentManagementService.Revision;
import dz.sh.hyflo.modules.engineering.assets.application.service.EquipmentManagementService.Scope;
import dz.sh.hyflo.modules.foundation.identity.application.service.SessionAuthenticationService.CurrentIdentity;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import java.util.Locale;
import jakarta.servlet.http.HttpServletRequest;
import java.util.UUID;
import java.util.function.Supplier;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v1")
@RequiredArgsConstructor
public class EquipmentManagementController {
    private final EquipmentManagementService service;

    private static void query(HttpServletRequest request, String... options) {
        var allowed = new java.util.HashSet<>(java.util.List.of(options));
        allowed.add("companyId");
        request.getParameterMap().forEach((key, values) -> {
            if (!allowed.contains(key) || values.length != 1 || values[0].isEmpty() && !key.equals("search"))
                throw new IllegalArgumentException();
        });
    }

    @GetMapping(path = "/equipment", params = "!page")
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(oneOf = {EquipmentPage.class, EquipmentRegisterPage.class})))
    public ResponseEntity<?> equipmentPage(
            @AuthenticationPrincipal CurrentIdentity principal,
            @RequestParam("companyId") String companyId,
            HttpServletRequest http,
            @RequestParam(name = "afterId", defaultValue = "0") String afterId,
            @RequestParam(name = "search", required = false) String search,
            Locale locale) {
        return reply(HttpStatus.OK, () -> {
            query(http, "afterId", "search");
            return mapEquipmentPage(service.equipmentPage(
                    new Scope(principal, id(companyId)),
                    cursor(afterId),
                    search,
                    locale));
        });
    }

    @GetMapping(path = "/equipment", params = "page")
    @io.swagger.v3.oas.annotations.Operation(summary = "List authorized equipment with pagination")
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(oneOf = {EquipmentPage.class, EquipmentRegisterPage.class})))
    public ResponseEntity<?> equipmentRegister(
            @AuthenticationPrincipal CurrentIdentity principal,
            @RequestParam("companyId") String companyId,
            HttpServletRequest http,
            @io.swagger.v3.oas.annotations.Parameter(required = false, description = "Selects page mode; omit for legacy cursor mode")
            @RequestParam(name = "page", required = false) Integer page,
            @RequestParam(name = "size", defaultValue = "25") int size,
            @RequestParam(name = "search", required = false) String search,
            @RequestParam(name = "sort", defaultValue = "code,asc") String sort,
            @RequestParam(name = "ownerId", required = false) String ownerId,
            @RequestParam(name = "equipmentTypeId", required = false) String equipmentTypeId,
            @RequestParam(name = "modelId", required = false) String modelId,
            @RequestParam(name = "manufacturerId", required = false) String manufacturerId,
            @RequestParam(name = "statusId", required = false) String statusId,
            @RequestParam(name = "facilityId", required = false) String facilityId,
            @RequestParam(name = "installationState", required = false) String installationState,
            @RequestParam(name = "asOf", required = false) String asOf,
            @io.swagger.v3.oas.annotations.Parameter(description = "Target facility for open-ended installation candidates; requires availableFrom")
            @RequestParam(name = "candidateFacilityId", required = false) String candidateFacilityId,
            @io.swagger.v3.oas.annotations.Parameter(description = "ISO start date for an open-ended installation; requires candidateFacilityId")
            @RequestParam(name = "availableFrom", required = false) String availableFrom,
            Locale locale) {
        return reply(HttpStatus.OK, () -> {
            query(http, "page", "size", "search", "sort", "ownerId",
                    "equipmentTypeId", "modelId", "manufacturerId", "statusId",
                    "facilityId", "installationState", "asOf", "candidateFacilityId", "availableFrom");
            http.getParameterMap().forEach((key, values) -> {
                if (values[0].isBlank()) {
                    throw new IllegalArgumentException("Invalid register parameter");
                }
            });
            String[] parts = sort.split(",", -1);
            if (parts.length != 2 || parts[0].isBlank()) {
                throw new IllegalArgumentException("Expected sort=field,asc|desc");
            }
            // Binding is optional in the merged GET contract, but this page-mode handler requires a value.
            if (page == null) throw new IllegalArgumentException("Page is required in page mode.");
            var pageQuery = new RegisterPageQuery(page, size, search, parts[0],
                    RegisterPageQuery.SortDirection.valueOf(parts[1].strip().toUpperCase(Locale.ROOT)));
            java.time.LocalDate effectiveDate = null;
            if (asOf != null) {
                try {
                    effectiveDate = java.time.LocalDate.parse(asOf);
                } catch (java.time.format.DateTimeParseException ex) {
                    throw new IllegalArgumentException("Expected asOf as ISO date", ex);
                }
            }
            java.time.LocalDate candidateDate = null;
            if (availableFrom != null) {
                try {
                    candidateDate = java.time.LocalDate.parse(availableFrom);
                } catch (java.time.format.DateTimeParseException ex) {
                    throw new IllegalArgumentException("Expected availableFrom as ISO date", ex);
                }
            }
            return RegisterPageResponse.from(service.equipmentRegister(
                    new Scope(principal, id(companyId)), pageQuery,
                    new EquipmentManagementService.EquipmentRegisterFilters(optional(ownerId),
                            optional(equipmentTypeId), optional(modelId), optional(manufacturerId),
                            optional(statusId), optional(facilityId), installationState, effectiveDate,
                            optional(candidateFacilityId), candidateDate), locale),
                    dz.sh.hyflo.modules.engineering.assets.api.mapper.EquipmentManagementMapper::response);
        });
    }

    @GetMapping(path = "/equipment/{equipmentId}")
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = EquipmentDetail.class)))
    public ResponseEntity<?> equipmentDetail(
            @AuthenticationPrincipal CurrentIdentity principal,
            @RequestParam("companyId") String companyId,
            HttpServletRequest http,
            @PathVariable("equipmentId") String equipmentId,
            Locale locale) {
        return reply(HttpStatus.OK, () -> {
            query(http);
            return response(service.equipmentDetail(
                    new Scope(principal, id(companyId)),
                    id(equipmentId),
                    locale));
        });
    }

    @PostMapping(path = "/equipment", consumes = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponse(responseCode = "201", content = @Content(schema = @Schema(implementation = EquipmentCommandResult.class)))
    public ResponseEntity<?> equipmentCreate(
            @AuthenticationPrincipal CurrentIdentity principal,
            @RequestParam("companyId") String companyId,
            HttpServletRequest http,
            @Valid @RequestBody EquipmentCreate request) {
        return reply(HttpStatus.CREATED, () -> {
            query(http);
            return response(service.equipmentCreate(
                    new Scope(principal, id(companyId)),
                    command(request),
                    new Revision(-1, request.reason().strip(), UUID.randomUUID().toString())));
        });
    }

    @PutMapping(path = "/equipment/{equipmentId}/profile", consumes = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = EquipmentCommandResult.class)))
    public ResponseEntity<?> equipmentProfile(
            @AuthenticationPrincipal CurrentIdentity principal,
            @RequestParam("companyId") String companyId,
            HttpServletRequest http,
            @PathVariable("equipmentId") String equipmentId,
            @Valid @RequestBody EquipmentProfile request) {
        return reply(HttpStatus.OK, () -> {
            query(http);
            return response(service.equipmentProfile(
                    new Scope(principal, id(companyId)),
                    id(equipmentId),
                    command(request),
                    new Revision(cursor(request.expectedVersion()), request.reason().strip(), UUID.randomUUID().toString())));
        });
    }

    @PutMapping(path = "/equipment/{equipmentId}/ownership", consumes = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = EquipmentCommandResult.class)))
    public ResponseEntity<?> equipmentOwnership(
            @AuthenticationPrincipal CurrentIdentity principal,
            @RequestParam("companyId") String companyId,
            HttpServletRequest http,
            @PathVariable("equipmentId") String equipmentId,
            @Valid @RequestBody EquipmentOwnership request) {
        return reply(HttpStatus.OK, () -> {
            query(http);
            return response(service.equipmentOwnership(
                    new Scope(principal, id(companyId)),
                    id(equipmentId),
                    command(request),
                    new Revision(cursor(request.expectedVersion()), request.reason().strip(), UUID.randomUUID().toString())));
        });
    }

    @PutMapping(path = "/equipment/{equipmentId}/status", consumes = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = EquipmentCommandResult.class)))
    public ResponseEntity<?> equipmentStatus(
            @AuthenticationPrincipal CurrentIdentity principal,
            @RequestParam("companyId") String companyId,
            HttpServletRequest http,
            @PathVariable("equipmentId") String equipmentId,
            @Valid @RequestBody EquipmentStatus request) {
        return reply(HttpStatus.OK, () -> {
            query(http);
            return response(service.equipmentStatus(
                    new Scope(principal, id(companyId)),
                    id(equipmentId),
                    command(request),
                    new Revision(cursor(request.expectedVersion()), request.reason().strip(), UUID.randomUUID().toString())));
        });
    }

    @PutMapping(path = "/equipment/{equipmentId}/lifecycle", consumes = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = EquipmentCommandResult.class)))
    public ResponseEntity<?> equipmentLifecycle(
            @AuthenticationPrincipal CurrentIdentity principal,
            @RequestParam("companyId") String companyId,
            HttpServletRequest http,
            @PathVariable("equipmentId") String equipmentId,
            @Valid @RequestBody EquipmentLifecycle request) {
        return reply(HttpStatus.OK, () -> {
            query(http);
            return response(service.equipmentLifecycle(
                    new Scope(principal, id(companyId)),
                    id(equipmentId),
                    command(request),
                    new Revision(cursor(request.expectedVersion()), request.reason().strip(), UUID.randomUUID().toString())));
        });
    }

    @GetMapping(path = "/equipment/{equipmentId}/ports")
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = EquipmentPortPage.class)))
    public ResponseEntity<?> equipmentPortPage(
            @AuthenticationPrincipal CurrentIdentity principal,
            @RequestParam("companyId") String companyId,
            HttpServletRequest http,
            @PathVariable("equipmentId") String equipmentId,
            @RequestParam(name = "afterId", defaultValue = "0") String afterId,
            Locale locale) {
        return reply(HttpStatus.OK, () -> {
            query(http, "afterId");
            return mapEquipmentPortPage(service.equipmentPortPage(
                    new Scope(principal, id(companyId)),
                    id(equipmentId),
                    cursor(afterId),
                    locale));
        });
    }

    @PostMapping(path = "/equipment/{equipmentId}/ports", consumes = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponse(responseCode = "201", content = @Content(schema = @Schema(implementation = EquipmentCommandResult.class)))
    public ResponseEntity<?> portCreate(
            @AuthenticationPrincipal CurrentIdentity principal,
            @RequestParam("companyId") String companyId,
            HttpServletRequest http,
            @PathVariable("equipmentId") String equipmentId,
            @Valid @RequestBody PortCreate request) {
        return reply(HttpStatus.CREATED, () -> {
            query(http);
            return response(service.portCreate(
                    new Scope(principal, id(companyId)),
                    id(equipmentId),
                    command(request),
                    new Revision(cursor(request.expectedVersion()), request.reason().strip(), UUID.randomUUID().toString())));
        });
    }

    @GetMapping(path = "/equipment/{equipmentId}/installations")
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = EquipmentInstallationPage.class)))
    public ResponseEntity<?> equipmentInstallationPage(
            @AuthenticationPrincipal CurrentIdentity principal,
            @RequestParam("companyId") String companyId,
            HttpServletRequest http,
            @PathVariable("equipmentId") String equipmentId,
            @RequestParam(name = "afterId", defaultValue = "0") String afterId,
            Locale locale) {
        return reply(HttpStatus.OK, () -> {
            query(http, "afterId");
            return mapEquipmentInstallationPage(service.equipmentInstallationPage(
                    new Scope(principal, id(companyId)),
                    id(equipmentId),
                    cursor(afterId),
                    locale));
        });
    }

    @PostMapping(path = "/equipment/{equipmentId}/installations", consumes = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponse(responseCode = "201", content = @Content(schema = @Schema(implementation = EquipmentCommandResult.class)))
    public ResponseEntity<?> installationCreate(
            @AuthenticationPrincipal CurrentIdentity principal,
            @RequestParam("companyId") String companyId,
            HttpServletRequest http,
            @PathVariable("equipmentId") String equipmentId,
            @Valid @RequestBody InstallationCreate request) {
        return reply(HttpStatus.CREATED, () -> {
            query(http);
            return response(service.installationCreate(
                    new Scope(principal, id(companyId)),
                    id(equipmentId),
                    command(request),
                    new Revision(cursor(request.expectedVersion()), request.reason().strip(), UUID.randomUUID().toString())));
        });
    }

    @PutMapping(path = "/equipment/{equipmentId}/installations/{installationId}/commission", consumes = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = EquipmentCommandResult.class)))
    public ResponseEntity<?> installationCommission(
            @AuthenticationPrincipal CurrentIdentity principal,
            @RequestParam("companyId") String companyId,
            HttpServletRequest http,
            @PathVariable("equipmentId") String equipmentId,
            @PathVariable("installationId") String installationId,
            @Valid @RequestBody InstallationCommission request) {
        return reply(HttpStatus.OK, () -> {
            query(http);
            return response(service.installationCommission(
                    new Scope(principal, id(companyId)),
                    id(equipmentId),
                    id(installationId),
                    command(request),
                    new Revision(cursor(request.expectedVersion()), request.reason().strip(), UUID.randomUUID().toString())));
        });
    }

    @PutMapping(path = "/equipment/{equipmentId}/installations/{installationId}/remove", consumes = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = EquipmentCommandResult.class)))
    public ResponseEntity<?> installationRemove(
            @AuthenticationPrincipal CurrentIdentity principal,
            @RequestParam("companyId") String companyId,
            HttpServletRequest http,
            @PathVariable("equipmentId") String equipmentId,
            @PathVariable("installationId") String installationId,
            @Valid @RequestBody InstallationRemove request) {
        return reply(HttpStatus.OK, () -> {
            query(http);
            return response(service.installationRemove(
                    new Scope(principal, id(companyId)),
                    id(equipmentId),
                    id(installationId),
                    command(request),
                    new Revision(cursor(request.expectedVersion()), request.reason().strip(), UUID.randomUUID().toString())));
        });
    }

    @GetMapping(path = "/equipment/{equipmentId}/attributes")
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = EquipmentAttributeValuePage.class)))
    public ResponseEntity<?> equipmentAttributeValuePage(
            @AuthenticationPrincipal CurrentIdentity principal,
            @RequestParam("companyId") String companyId,
            HttpServletRequest http,
            @PathVariable("equipmentId") String equipmentId,
            @RequestParam(name = "afterId", defaultValue = "0") String afterId,
            @RequestParam(name = "equipmentAttributeDefinitionId", required = false) String equipmentAttributeDefinitionId,
            Locale locale) {
        return reply(HttpStatus.OK, () -> {
            query(http, "afterId", "equipmentAttributeDefinitionId");
            return mapEquipmentAttributeValuePage(service.equipmentAttributeValuePage(
                    new Scope(principal, id(companyId)),
                    id(equipmentId),
                    cursor(afterId),
                    optional(equipmentAttributeDefinitionId),
                    locale));
        });
    }

    @PostMapping(path = "/equipment/{equipmentId}/attributes", consumes = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponse(responseCode = "201", content = @Content(schema = @Schema(implementation = EquipmentCommandResult.class)))
    public ResponseEntity<?> attributeCreate(
            @AuthenticationPrincipal CurrentIdentity principal,
            @RequestParam("companyId") String companyId,
            HttpServletRequest http,
            @PathVariable("equipmentId") String equipmentId,
            @Valid @RequestBody AttributeCreate request) {
        return reply(HttpStatus.CREATED, () -> {
            query(http);
            return response(service.attributeCreate(
                    new Scope(principal, id(companyId)),
                    id(equipmentId),
                    command(request),
                    new Revision(cursor(request.expectedVersion()), request.reason().strip(), UUID.randomUUID().toString())));
        });
    }

    @PostMapping(path = "/equipment/{equipmentId}/attributes/{valueId}/supersede", consumes = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponse(responseCode = "201", content = @Content(schema = @Schema(implementation = EquipmentCommandResult.class)))
    public ResponseEntity<?> attributeSupersede(
            @AuthenticationPrincipal CurrentIdentity principal,
            @RequestParam("companyId") String companyId,
            HttpServletRequest http,
            @PathVariable("equipmentId") String equipmentId,
            @PathVariable("valueId") String valueId,
            @Valid @RequestBody AttributeSupersede request) {
        return reply(HttpStatus.CREATED, () -> {
            query(http);
            return response(service.attributeSupersede(
                    new Scope(principal, id(companyId)),
                    id(equipmentId),
                    id(valueId),
                    command(request),
                    new Revision(cursor(request.expectedVersion()), request.reason().strip(), UUID.randomUUID().toString())));
        });
    }

    @PutMapping(path = "/equipment/{equipmentId}/attributes/{valueId}/end", consumes = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = EquipmentCommandResult.class)))
    public ResponseEntity<?> attributeEnd(
            @AuthenticationPrincipal CurrentIdentity principal,
            @RequestParam("companyId") String companyId,
            HttpServletRequest http,
            @PathVariable("equipmentId") String equipmentId,
            @PathVariable("valueId") String valueId,
            @Valid @RequestBody AttributeEnd request) {
        return reply(HttpStatus.OK, () -> {
            query(http);
            return response(service.attributeEnd(
                    new Scope(principal, id(companyId)),
                    id(equipmentId),
                    id(valueId),
                    command(request),
                    new Revision(cursor(request.expectedVersion()), request.reason().strip(), UUID.randomUUID().toString())));
        });
    }

    @GetMapping(path = "/equipment/lookups/{catalog}")
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = EquipmentLookupPage.class)))
    public ResponseEntity<?> equipmentLookupPage(
            @AuthenticationPrincipal CurrentIdentity principal,
            @RequestParam("companyId") String companyId,
            HttpServletRequest http,
            @PathVariable("catalog") String catalog,
            @RequestParam(name = "afterId", defaultValue = "0") String afterId,
            @RequestParam(name = "search", required = false) String search,
            @RequestParam(name = "equipmentTypeId", required = false) String equipmentTypeId,
            @RequestParam(name = "systemId", required = false) String systemId,
            @RequestParam(name = "pipelineId", required = false) String pipelineId,
            @RequestParam(name = "equipmentAttributeDefinitionId", required = false) String equipmentAttributeDefinitionId,
            Locale locale) {
        return reply(HttpStatus.OK, () -> {
            query(http, "afterId", "search", "equipmentTypeId", "systemId", "pipelineId", "equipmentAttributeDefinitionId");
            return mapEquipmentLookupPage(service.equipmentLookupPage(
                    new Scope(principal, id(companyId)),
                    catalog,
                    cursor(afterId),
                    search,
                    optional(equipmentTypeId),
                    optional(systemId),
                    optional(pipelineId),
                    optional(equipmentAttributeDefinitionId),
                    locale));
        });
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
