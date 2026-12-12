/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : PartyManagementController
 * @CreatedOn   : 12-12-2026
 * @UpdatedOn   : 12-12-2026
 *
 * @Type        : Class
 * @Layer       : Controller
 * @Module      : Modules / Engineering / Party
 * @Package     : dz.sh.hyflo.modules.engineering.party.api.controller
 *
 * @Description : Handles authorized external counterparty operations.
 */

package dz.sh.hyflo.modules.engineering.party.api.controller;

import dz.sh.hyflo.modules.foundation.identity.application.service.SessionAuthenticationService.CurrentIdentity;
import dz.sh.hyflo.modules.engineering.party.api.mapper.PartyManagementMapper;
import dz.sh.hyflo.modules.engineering.party.api.request.PartyManagementRequests.*;
import dz.sh.hyflo.modules.engineering.party.api.response.PartyManagementResponses.*;
import dz.sh.hyflo.modules.engineering.party.application.service.PartyManagementService;
import dz.sh.hyflo.modules.engineering.party.application.service.PartyManagementService.*;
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
@RequestMapping("/v1/platform/parties")
@RequiredArgsConstructor
public class PartyManagementController {
    private final PartyManagementService management;

    @GetMapping
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = PartyRecordPage.class)))
    public ResponseEntity<?> parties(
            @AuthenticationPrincipal CurrentIdentity principal,
            @RequestParam(name = "afterId", defaultValue = "0") long after,
            @RequestParam(name = "search", required = false) String search,
            Locale locale) {
        return reply(HttpStatus.OK, () ->
                PartyManagementMapper.partyRecordPage(management.parties(principal,
                        after,
                        search,
                        locale)));
    }

    @GetMapping("/{partyId}")
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = PartyRecord.class)))
    public ResponseEntity<?> party(
            @AuthenticationPrincipal CurrentIdentity principal,
            @PathVariable("partyId") long partyId,
            Locale locale) {
        return reply(HttpStatus.OK, () ->
                PartyManagementMapper.partyRecord(management.party(principal,
                        partyId,
                        locale)));
    }

    @PostMapping
    @ApiResponse(responseCode = "201", content = @Content(schema = @Schema(implementation = PartyRecord.class)))
    public ResponseEntity<?> create(
            @AuthenticationPrincipal CurrentIdentity principal,
            Locale locale,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true,
                    content = @Content(schema = @Schema(implementation = PartyCreate.class)))
            @Valid @RequestBody PartyCreate cmd) {
        return reply(HttpStatus.CREATED, () ->
                PartyManagementMapper.partyRecord(management.create(principal,
                        cmd.code(),
                        new Profile(cmd.legalName(), cmd.tradeName(), cmd.shortName(), cmd.registrationNumber(), cmd.taxIdentifier(), cmd.countryId(), cmd.partyTypeId()),
                        cmd.partyStatusId(),
                        cmd.reason(),
                        locale)));
    }

    @PutMapping("/{partyId}")
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = PartyRecord.class)))
    public ResponseEntity<?> amend(
            @AuthenticationPrincipal CurrentIdentity principal,
            @PathVariable("partyId") long partyId,
            Locale locale,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true,
                    content = @Content(schema = @Schema(implementation = PartyAmend.class)))
            @Valid @RequestBody PartyAmend cmd) {
        return reply(HttpStatus.OK, () ->
                PartyManagementMapper.partyRecord(management.amend(principal,
                        partyId,
                        new Profile(cmd.legalName(), cmd.tradeName(), cmd.shortName(), cmd.registrationNumber(), cmd.taxIdentifier(), cmd.countryId(), cmd.partyTypeId()),
                        cmd.reason(),
                        locale)));
    }

    @PostMapping("/{partyId}/status")
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = PartyRecord.class)))
    public ResponseEntity<?> status(
            @AuthenticationPrincipal CurrentIdentity principal,
            @PathVariable("partyId") long partyId,
            Locale locale,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true,
                    content = @Content(schema = @Schema(implementation = PartyStatusChange.class)))
            @Valid @RequestBody PartyStatusChange cmd) {
        return reply(HttpStatus.OK, () ->
                PartyManagementMapper.partyRecord(management.status(principal,
                        partyId,
                        cmd.partyStatusId(),
                        cmd.reason(),
                        locale)));
    }

    @GetMapping("/lookups/{catalog}")
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = LookupEntryPage.class)))
    public ResponseEntity<?> lookups(
            @AuthenticationPrincipal CurrentIdentity principal,
            @PathVariable("catalog") String catalog,
            @RequestParam(name = "afterId", defaultValue = "0") long after,
            @RequestParam(name = "countryId", required = false) Long countryId,
            Locale locale) {
        return reply(HttpStatus.OK, () ->
                PartyManagementMapper.lookupEntryPage(management.lookups(principal,
                        catalog,
                        after,
                        countryId,
                        locale)));
    }

    @GetMapping("/{partyId}/addresses")
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = AddressRecordPage.class)))
    public ResponseEntity<?> addresses(
            @AuthenticationPrincipal CurrentIdentity principal,
            @PathVariable("partyId") long partyId,
            @RequestParam(name = "afterId", defaultValue = "0") long after) {
        return reply(HttpStatus.OK, () ->
                PartyManagementMapper.addressRecordPage(management.addresses(principal,
                        partyId,
                        after)));
    }

    @PostMapping("/{partyId}/addresses")
    @ApiResponse(responseCode = "201", content = @Content(schema = @Schema(implementation = AddressRecord.class)))
    public ResponseEntity<?> createAddress(
            @AuthenticationPrincipal CurrentIdentity principal,
            @PathVariable("partyId") long partyId,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true,
                    content = @Content(schema = @Schema(implementation = AddressChange.class)))
            @Valid @RequestBody AddressChange cmd) {
        return reply(HttpStatus.CREATED, () ->
                PartyManagementMapper.addressRecord(management.createAddress(principal,
                        partyId,
                        new Address(cmd.address(), cmd.postalCode(), cmd.primaryAddress(), cmd.countryId(), cmd.localityId()),
                        cmd.reason())));
    }

    @PutMapping("/{partyId}/addresses/{addressId}")
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = AddressRecord.class)))
    public ResponseEntity<?> amendAddress(
            @AuthenticationPrincipal CurrentIdentity principal,
            @PathVariable("partyId") long partyId,
            @PathVariable("addressId") long addressId,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true,
                    content = @Content(schema = @Schema(implementation = AddressChange.class)))
            @Valid @RequestBody AddressChange cmd) {
        return reply(HttpStatus.OK, () ->
                PartyManagementMapper.addressRecord(management.amendAddress(principal,
                        partyId,
                        addressId,
                        new Address(cmd.address(), cmd.postalCode(), cmd.primaryAddress(), cmd.countryId(), cmd.localityId()),
                        cmd.reason())));
    }

    @GetMapping("/{partyId}/contact-points")
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = ContactRecordPage.class)))
    public ResponseEntity<?> contacts(
            @AuthenticationPrincipal CurrentIdentity principal,
            @PathVariable("partyId") long partyId,
            @RequestParam(name = "afterId", defaultValue = "0") long after) {
        return reply(HttpStatus.OK, () ->
                PartyManagementMapper.contactRecordPage(management.contacts(principal,
                        partyId,
                        after)));
    }

    @PostMapping("/{partyId}/contact-points")
    @ApiResponse(responseCode = "201", content = @Content(schema = @Schema(implementation = ContactRecord.class)))
    public ResponseEntity<?> createContact(
            @AuthenticationPrincipal CurrentIdentity principal,
            @PathVariable("partyId") long partyId,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true,
                    content = @Content(schema = @Schema(implementation = ContactChange.class)))
            @Valid @RequestBody ContactChange cmd) {
        return reply(HttpStatus.CREATED, () ->
                PartyManagementMapper.contactRecord(management.createContact(principal,
                        partyId,
                        new Contact(cmd.contactTypeCode(), cmd.value(), cmd.primaryContact()),
                        cmd.reason())));
    }

    @PutMapping("/{partyId}/contact-points/{contactId}")
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = ContactRecord.class)))
    public ResponseEntity<?> amendContact(
            @AuthenticationPrincipal CurrentIdentity principal,
            @PathVariable("partyId") long partyId,
            @PathVariable("contactId") long contactId,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true,
                    content = @Content(schema = @Schema(implementation = ContactChange.class)))
            @Valid @RequestBody ContactChange cmd) {
        return reply(HttpStatus.OK, () ->
                PartyManagementMapper.contactRecord(management.amendContact(principal,
                        partyId,
                        contactId,
                        new Contact(cmd.contactTypeCode(), cmd.value(), cmd.primaryContact()),
                        cmd.reason())));
    }

    @GetMapping("/{partyId}/role-assignments")
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = RoleAssignmentRecordPage.class)))
    public ResponseEntity<?> assignments(
            @AuthenticationPrincipal CurrentIdentity principal,
            @PathVariable("partyId") long partyId,
            @RequestParam(name = "afterId", defaultValue = "0") long after,
            Locale locale) {
        return reply(HttpStatus.OK, () ->
                PartyManagementMapper.roleAssignmentRecordPage(management.assignments(principal,
                        partyId,
                        after,
                        locale)));
    }

    @PostMapping("/{partyId}/role-assignments")
    @ApiResponse(responseCode = "201", content = @Content(schema = @Schema(implementation = RoleAssignmentRecord.class)))
    public ResponseEntity<?> assign(
            @AuthenticationPrincipal CurrentIdentity principal,
            @PathVariable("partyId") long partyId,
            Locale locale,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true,
                    content = @Content(schema = @Schema(implementation = RoleAssignmentCreate.class)))
            @Valid @RequestBody RoleAssignmentCreate cmd) {
        return reply(HttpStatus.CREATED, () ->
                PartyManagementMapper.roleAssignmentRecord(management.assign(principal,
                        partyId,
                        cmd.partyRoleId(),
                        cmd.validFrom(),
                        cmd.validTo(),
                        cmd.reason(),
                        locale)));
    }

    @PostMapping("/{partyId}/role-assignments/{assignmentId}/end")
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = RoleAssignmentRecord.class)))
    public ResponseEntity<?> end(
            @AuthenticationPrincipal CurrentIdentity principal,
            @PathVariable("partyId") long partyId,
            @PathVariable("assignmentId") long assignmentId,
            Locale locale,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true,
                    content = @Content(schema = @Schema(implementation = RoleAssignmentEnd.class)))
            @Valid @RequestBody RoleAssignmentEnd cmd) {
        return reply(HttpStatus.OK, () ->
                PartyManagementMapper.roleAssignmentRecord(management.end(principal,
                        partyId,
                        assignmentId,
                        cmd.validTo(),
                        cmd.reason(),
                        locale)));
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
        } catch (IllegalStateException error) {
            return problem(HttpStatus.CONFLICT);
        } catch (org.springframework.dao.DataAccessException | org.springframework.transaction.TransactionException error) {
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
