/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : FacilityManagementController
 * @CreatedOn   : 12-12-2026
 * @UpdatedOn   : 12-26-2026
 *
 * @Type        : Class
 * @Layer       : Controller
 * @Module      : Modules / Engineering / Assets
 * @Package     : dz.sh.hyflo.modules.engineering.assets.api.controller
 *
 * @Description : Exposes authorized company facility operations.
 */

package dz.sh.hyflo.modules.engineering.assets.api.controller;

import static dz.sh.hyflo.modules.engineering.assets.api.mapper.FacilityManagementMapper.*;

import dz.sh.hyflo.kernel.pagination.RegisterPageQuery;
import dz.sh.hyflo.platform.web.RegisterPageResponse;
import dz.sh.hyflo.modules.engineering.assets.api.mapper.FacilityManagementMapper;
import dz.sh.hyflo.modules.engineering.assets.api.request.FacilityManagementRequests.*;
import dz.sh.hyflo.modules.engineering.assets.api.response.FacilityManagementResponses.*;
import dz.sh.hyflo.modules.engineering.assets.application.service.FacilityManagementService;
import dz.sh.hyflo.modules.engineering.assets.application.service.FacilityManagementService.Revision;
import dz.sh.hyflo.modules.engineering.assets.application.service.FacilityManagementService.Scope;
import dz.sh.hyflo.modules.foundation.identity.application.service.SessionAuthenticationService.CurrentIdentity;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.Locale;
import java.util.UUID;
import java.util.function.Supplier;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v1/facilities")
@RequiredArgsConstructor
public class FacilityManagementController {
    private final FacilityManagementService service;

    @GetMapping(params = "!page")
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(oneOf = {FacilityPage.class, FacilityRegisterPage.class})))
    public ResponseEntity<?> listFacility(
            @AuthenticationPrincipal CurrentIdentity principal,
            @RequestParam("companyId") String companyId,
            @RequestParam(name = "afterId", defaultValue = "0") String afterId,
            @RequestParam(name = "search", required = false) String search,
            @RequestParam(name = "limit", defaultValue = "100") int limit,
            @RequestParam org.springframework.util.MultiValueMap<String, String> parameters,
            Locale locale) {
        return reply(HttpStatus.OK, () -> {
            var allowed = java.util.Set.of("companyId", "afterId", "search", "limit");
            parameters.forEach((key, values) -> {
                if (!allowed.contains(key) || values.size() != 1
                        || (values.getFirst().isBlank() && !key.equals("search"))) {
                    throw new IllegalArgumentException("Invalid cursor parameter");
                }
            });
            return FacilityManagementMapper.facilities(service.list(new Scope(principal, id(companyId)),
                    cursor(afterId), search, limit, locale));
        });
    }

    @GetMapping(params = "page")
    @io.swagger.v3.oas.annotations.Operation(summary = "List authorized facilities with pagination")
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(oneOf = {FacilityPage.class, FacilityRegisterPage.class})))
    public ResponseEntity<?> facilityRegister(
            @AuthenticationPrincipal CurrentIdentity principal,
            @RequestParam("companyId") String companyId,
            @io.swagger.v3.oas.annotations.Parameter(required = false, description = "Selects page mode; omit for legacy cursor mode")
            @RequestParam(name = "page", required = false) Integer page,
            @RequestParam(name = "size", defaultValue = "25") int size,
            @RequestParam(name = "search", required = false) String search,
            @RequestParam(name = "sort", defaultValue = "code,asc") String sort,
            @RequestParam(name = "ownerId", required = false) String ownerId,
            @RequestParam(name = "managerId", required = false) String managerId,
            @RequestParam(name = "facilityTypeId", required = false) String facilityTypeId,
            @RequestParam(name = "statusId", required = false) String statusId,
            @RequestParam(name = "localityId", required = false) String localityId,
            @RequestParam org.springframework.util.MultiValueMap<String, String> parameters,
            Locale locale) {
        return reply(HttpStatus.OK, () -> {
            var allowed = java.util.Set.of("companyId", "page", "size", "search", "sort",
                    "ownerId", "managerId", "facilityTypeId", "statusId", "localityId");
            parameters.forEach((key, values) -> {
                if (!allowed.contains(key) || values.size() != 1 || values.getFirst().isBlank()) {
                    throw new IllegalArgumentException("Invalid register parameter");
                }
            });
            String[] parts = sort.split(",", -1);
            if (parts.length != 2 || parts[0].isBlank()) {
                throw new IllegalArgumentException("Expected sort=field,asc|desc");
            }
            // Binding is optional in the merged GET contract, but this page-mode handler requires a value.
            if (page == null) throw new IllegalArgumentException("Page is required in page mode.");
            var query = new RegisterPageQuery(page, size, search, parts[0],
                    RegisterPageQuery.SortDirection.valueOf(parts[1].strip().toUpperCase(Locale.ROOT)));
            return RegisterPageResponse.from(service.facilityRegister(new Scope(principal, id(companyId)),
                    query, new FacilityManagementService.FacilityRegisterFilters(optional(ownerId),
                            optional(managerId), optional(facilityTypeId), optional(statusId), optional(localityId)), locale),
                    FacilityManagementMapper::response);
        });
    }

    @GetMapping("/{facilityId}")
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = FacilityDetail.class)))
    public ResponseEntity<?> detailFacility(
            @AuthenticationPrincipal CurrentIdentity principal,
            @RequestParam("companyId") String companyId,
            @PathVariable("facilityId") String facilityId,
            Locale locale) {
        return reply(HttpStatus.OK, () -> FacilityManagementMapper.detail(
                service.detail(new Scope(principal, id(companyId)), id(facilityId),
                        locale)));
    }

    @GetMapping("/lookups/{catalog}")
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = LookupPage.class)))
    public ResponseEntity<?> lookupsFacility(
            @AuthenticationPrincipal CurrentIdentity principal,
            @RequestParam("companyId") String companyId,
            @PathVariable("catalog") String catalog,
            @RequestParam(name = "afterId", defaultValue = "0") String afterId,
            @RequestParam(name = "search", required = false) String search,
            @RequestParam(name = "countryId", required = false) String countryId,
            Locale locale) {
        return reply(HttpStatus.OK, () -> FacilityManagementMapper.lookups(
                service.lookups(new Scope(principal, id(companyId)),
                        catalog, cursor(afterId), search, optional(countryId), locale)));
    }

    @GetMapping("/{facilityId:(?!lookups$).+}/products")
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = ProductPage.class)))
    public ResponseEntity<?> productsFacility(
            @AuthenticationPrincipal CurrentIdentity principal,
            @RequestParam("companyId") String companyId,
            @PathVariable("facilityId") String facilityId,
            @RequestParam(name = "afterId", defaultValue = "0") String afterId,
            Locale locale) {
        return reply(HttpStatus.OK, () -> FacilityManagementMapper.products(
                service.products(new Scope(principal, id(companyId)), id(facilityId),
                        cursor(afterId), locale)));
    }

    @GetMapping("/{facilityId:(?!lookups$).+}/equipment")
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = EquipmentPage.class)))
    public ResponseEntity<?> equipmentFacility(
            @AuthenticationPrincipal CurrentIdentity principal,
            @RequestParam("companyId") String companyId,
            @PathVariable("facilityId") String facilityId,
            @RequestParam("asOfDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate asOfDate,
            @RequestParam(name = "afterId", defaultValue = "0") String afterId,
            @RequestParam(name = "limit", defaultValue = "100") int limit,
            Locale locale) {
        return reply(HttpStatus.OK, () -> FacilityManagementMapper.equipment(
                service.equipment(new Scope(principal, id(companyId)), id(facilityId),
                        asOfDate, cursor(afterId), limit, locale)));
    }

    @GetMapping("/{facilityId:(?!lookups$).+}/parties")
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = PartyPage.class)))
    public ResponseEntity<?> partiesFacility(
            @AuthenticationPrincipal CurrentIdentity principal,
            @RequestParam("companyId") String companyId,
            @PathVariable("facilityId") String facilityId,
            @RequestParam(name = "afterId", defaultValue = "0") String afterId,
            Locale locale) {
        return reply(HttpStatus.OK, () -> FacilityManagementMapper.parties(
                service.parties(new Scope(principal, id(companyId)), id(facilityId),
                        cursor(afterId), locale)));
    }

    @PostMapping
    @ApiResponse(responseCode = "201", content = @Content(schema = @Schema(implementation = CommandResult.class)))
    public ResponseEntity<?> createFacility(
            @AuthenticationPrincipal CurrentIdentity principal,
            @RequestParam("companyId") String companyId,
            @Valid @RequestBody FacilityCreate r) {
        return reply(HttpStatus.CREATED, () -> FacilityManagementMapper.result(
                service.create(new Scope(principal, id(companyId)),
                        r.code(), profile(r), id(r.ownerOrganizationUnitId()), id(r.assetStatusId()), optional(r.parentFacilityId()), r.reason())));
    }

    @PutMapping("/{facilityId}/profile")
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = CommandResult.class)))
    public ResponseEntity<?> profileFacility(
            @AuthenticationPrincipal CurrentIdentity principal,
            @RequestParam("companyId") String companyId,
            @PathVariable("facilityId") String facilityId,
            @Valid @RequestBody FacilityProfile r) {
        return reply(HttpStatus.OK, () -> FacilityManagementMapper.result(
                service.profile(new Scope(principal, id(companyId)), id(facilityId),
                        new Revision(cursor(r.expectedVersion()), r.reason()),
                        profile(r))));
    }

    @PutMapping("/{facilityId}/ownership")
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = CommandResult.class)))
    public ResponseEntity<?> ownershipFacility(
            @AuthenticationPrincipal CurrentIdentity principal,
            @RequestParam("companyId") String companyId,
            @PathVariable("facilityId") String facilityId,
            @Valid @RequestBody FacilityOwnership r) {
        return reply(HttpStatus.OK, () -> FacilityManagementMapper.result(
                service.ownership(new Scope(principal, id(companyId)), id(facilityId),
                        new Revision(cursor(r.expectedVersion()), r.reason()),
                        id(r.ownerOrganizationUnitId()))));
    }

    @PutMapping("/{facilityId}/status")
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = CommandResult.class)))
    public ResponseEntity<?> statusFacility(
            @AuthenticationPrincipal CurrentIdentity principal,
            @RequestParam("companyId") String companyId,
            @PathVariable("facilityId") String facilityId,
            @Valid @RequestBody FacilityStatus r) {
        return reply(HttpStatus.OK, () -> FacilityManagementMapper.result(
                service.status(new Scope(principal, id(companyId)), id(facilityId),
                        new Revision(cursor(r.expectedVersion()), r.reason()),
                        id(r.assetStatusId()))));
    }

    @PutMapping("/{facilityId}/parent")
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = CommandResult.class)))
    public ResponseEntity<?> parentFacility(
            @AuthenticationPrincipal CurrentIdentity principal,
            @RequestParam("companyId") String companyId,
            @PathVariable("facilityId") String facilityId,
            @Valid @RequestBody FacilityParent r) {
        return reply(HttpStatus.OK, () -> FacilityManagementMapper.result(
                service.parent(new Scope(principal, id(companyId)), id(facilityId),
                        new Revision(cursor(r.expectedVersion()), r.reason()),
                        optional(r.parentFacilityId()), expectedCurrentParent(r))));
    }

    @PutMapping("/{facilityId}/lifecycle")
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = CommandResult.class)))
    public ResponseEntity<?> lifecycleFacility(
            @AuthenticationPrincipal CurrentIdentity principal,
            @RequestParam("companyId") String companyId,
            @PathVariable("facilityId") String facilityId,
            @Valid @RequestBody FacilityLifecycle r) {
        return reply(HttpStatus.OK, () -> FacilityManagementMapper.result(
                service.lifecycle(new Scope(principal, id(companyId)), id(facilityId),
                        new Revision(cursor(r.expectedVersion()), r.reason()),
                        r.decommissioningDate(), r.retirementDate())));
    }

    @PutMapping("/{facilityId}/location")
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = CommandResult.class)))
    public ResponseEntity<?> locationFacility(
            @AuthenticationPrincipal CurrentIdentity principal,
            @RequestParam("companyId") String companyId,
            @PathVariable("facilityId") String facilityId,
            @Valid @RequestBody FacilityLocation r) {
        return reply(HttpStatus.OK, () -> FacilityManagementMapper.result(
                service.location(new Scope(principal, id(companyId)), id(facilityId),
                        new Revision(cursor(r.expectedVersion()), r.reason()),
                        r.mode(), optional(r.sourceFacilityId()), optional(r.locationId()), point(r.replacement()))));
    }

    @PostMapping("/{facilityId}/products")
    @ApiResponse(responseCode = "201", content = @Content(schema = @Schema(implementation = CommandResult.class)))
    public ResponseEntity<?> productFacility(
            @AuthenticationPrincipal CurrentIdentity principal,
            @RequestParam("companyId") String companyId,
            @PathVariable("facilityId") String facilityId,
            @Valid @RequestBody FacilityProductLink r) {
        return reply(HttpStatus.CREATED, () -> FacilityManagementMapper.result(
                service.product(new Scope(principal, id(companyId)), id(facilityId),
                        new Revision(cursor(r.expectedVersion()), r.reason()),
                        id(r.productId()))));
    }

    @PostMapping("/{facilityId}/products/{associationId}/unlink")
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = CommandResult.class)))
    public ResponseEntity<?> unlinkProductFacility(
            @AuthenticationPrincipal CurrentIdentity principal,
            @RequestParam("companyId") String companyId,
            @PathVariable("facilityId") String facilityId,
            @PathVariable("associationId") String associationId,
            @Valid @RequestBody FacilityUnlink r) {
        return reply(HttpStatus.OK, () -> FacilityManagementMapper.result(
                service.unlinkProduct(new Scope(principal, id(companyId)), id(facilityId),
                        new Revision(cursor(r.expectedVersion()), r.reason()),
                        id(associationId))));
    }

    @PostMapping("/{facilityId}/parties")
    @ApiResponse(responseCode = "201", content = @Content(schema = @Schema(implementation = CommandResult.class)))
    public ResponseEntity<?> partyFacility(
            @AuthenticationPrincipal CurrentIdentity principal,
            @RequestParam("companyId") String companyId,
            @PathVariable("facilityId") String facilityId,
            @Valid @RequestBody FacilityPartyLink r) {
        return reply(HttpStatus.CREATED, () -> FacilityManagementMapper.result(
                service.party(new Scope(principal, id(companyId)), id(facilityId),
                        new Revision(cursor(r.expectedVersion()), r.reason()),
                        id(r.partyId()), id(r.partyRoleId()))));
    }

    @PostMapping("/{facilityId}/parties/{associationId}/unlink")
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = CommandResult.class)))
    public ResponseEntity<?> unlinkPartyFacility(
            @AuthenticationPrincipal CurrentIdentity principal,
            @RequestParam("companyId") String companyId,
            @PathVariable("facilityId") String facilityId,
            @PathVariable("associationId") String associationId,
            @Valid @RequestBody FacilityUnlink r) {
        return reply(HttpStatus.OK, () -> FacilityManagementMapper.result(
                service.unlinkParty(new Scope(principal, id(companyId)), id(facilityId),
                        new Revision(cursor(r.expectedVersion()), r.reason()),
                        id(associationId))));
    }

    @GetMapping("/{facilityId:(?!lookups$).+}/children")
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = ChildPage.class)))
    public ResponseEntity<?> childrenFacility(
            @AuthenticationPrincipal CurrentIdentity principal,
            @RequestParam("companyId") String companyId,
            @PathVariable("facilityId") String facilityId,
            @RequestParam(name = "afterId", defaultValue = "0") String afterId,
            @RequestParam(name = "limit", defaultValue = "100") int limit,
            Locale locale) {
        return reply(HttpStatus.OK, () -> FacilityManagementMapper.children(
                service.children(new Scope(principal, id(companyId)), id(facilityId),
                        cursor(afterId), limit, locale)));
    }

    @GetMapping("/{facilityId:(?!lookups$).+}/connections")
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = ConnectionPage.class)))
    public ResponseEntity<?> connectionsFacility(
            @AuthenticationPrincipal CurrentIdentity principal,
            @RequestParam("companyId") String companyId,
            @PathVariable("facilityId") String facilityId,
            @RequestParam(name = "afterId", defaultValue = "0") String afterId,
            Locale locale) {
        return reply(HttpStatus.OK, () -> FacilityManagementMapper.connections(
                service.connections(new Scope(principal, id(companyId)), id(facilityId),
                        cursor(afterId), locale)));
    }

    @PostMapping("/{facilityId}/connections")
    @ApiResponse(responseCode = "201", content = @Content(schema = @Schema(implementation = ConnectionCommandResult.class)))
    public ResponseEntity<?> connectFacility(
            @AuthenticationPrincipal CurrentIdentity principal,
            @RequestParam("companyId") String companyId,
            @PathVariable("facilityId") String facilityId,
            @Valid @RequestBody FacilityConnectionLink r) {
        return reply(HttpStatus.CREATED, () -> FacilityManagementMapper.connectionResult(
                service.connect(new Scope(principal, id(companyId)), id(facilityId),
                        new Revision(cursor(r.expectedVersion()), r.reason()), id(r.peerFacilityId()))));
    }

    @PostMapping("/{facilityId}/connections/{connectionId}/unlink")
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = ConnectionCommandResult.class)))
    public ResponseEntity<?> unlinkConnectionFacility(
            @AuthenticationPrincipal CurrentIdentity principal,
            @RequestParam("companyId") String companyId,
            @PathVariable("facilityId") String facilityId,
            @PathVariable("connectionId") String connectionId,
            @Valid @RequestBody FacilityUnlink r) {
        return reply(HttpStatus.OK, () -> FacilityManagementMapper.connectionResult(
                service.unlinkConnection(new Scope(principal, id(companyId)), id(facilityId),
                        new Revision(cursor(r.expectedVersion()), r.reason()), id(connectionId))));
    }

    static ResponseEntity<?> reply(HttpStatus status, Supplier<?> action) {
        try {
            return ResponseEntity.status(status).cacheControl(CacheControl.noStore()).body(action.get());
        } catch (org.springframework.security.core.AuthenticationException error) {
            return problem(HttpStatus.UNAUTHORIZED);
        } catch (org.springframework.security.access.AccessDeniedException error) {
            return problem(HttpStatus.FORBIDDEN);
        } catch (IllegalArgumentException error) {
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
