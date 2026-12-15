/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : OrganizationManagementController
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
import dz.sh.hyflo.modules.foundation.organization.application.service.OrganizationManagementService.*;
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
@RequestMapping("/v1/organization")
@RequiredArgsConstructor
public class OrganizationManagementController {
    private final OrganizationManagementService management;

    @GetMapping("/units")
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = UnitPage.class)))
    public ResponseEntity<?> units(
            @AuthenticationPrincipal CurrentIdentity principal,
            @RequestParam("companyId") long company,
            @RequestParam(name = "afterId", defaultValue = "0") long after,
            @RequestParam(name = "search", required = false) String search,
            Locale locale) {
        if (company <= 0) return problem(HttpStatus.BAD_REQUEST);
        return reply(HttpStatus.OK, () ->
                OrganizationManagementMapper.unitPage(management.units(principal, company, after, search, locale)));
    }

    @GetMapping("/units/{unitId}")
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = Unit.class)))
    public ResponseEntity<?> unit(
            @AuthenticationPrincipal CurrentIdentity principal,
            @RequestParam("companyId") long company,
            @PathVariable("unitId") long id,
            Locale locale) {
        if (company <= 0) return problem(HttpStatus.BAD_REQUEST);
        return reply(HttpStatus.OK, () ->
                OrganizationManagementMapper.unit(management.unit(principal, company, id, locale)));
    }

    @PostMapping("/units")
    @ApiResponse(responseCode = "201", content = @Content(schema = @Schema(implementation = Unit.class)))
    public ResponseEntity<?> createUnit(
            @AuthenticationPrincipal CurrentIdentity principal,
            @RequestParam("companyId") long company,
            Locale locale,
            @Valid @RequestBody UnitCreate cmd) {
        if (company <= 0) return problem(HttpStatus.BAD_REQUEST);
        return reply(HttpStatus.CREATED, () ->
                OrganizationManagementMapper.unit(management.createUnit(principal, company, cmd.code(), new Names(cmd.nameAr(), cmd.nameFr(), cmd.nameEn()), cmd.parentId(), cmd.typeId(), cmd.statusId(), cmd.validTo(), cmd.reason(), locale)));
    }

    @PutMapping("/units/{unitId}")
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = Unit.class)))
    public ResponseEntity<?> renameUnit(
            @AuthenticationPrincipal CurrentIdentity principal,
            @RequestParam("companyId") long company,
            @PathVariable("unitId") long id,
            Locale locale,
            @Valid @RequestBody UnitAmend cmd) {
        if (company <= 0) return problem(HttpStatus.BAD_REQUEST);
        return reply(HttpStatus.OK, () ->
                OrganizationManagementMapper.unit(management.renameUnit(principal, company, id, new Names(cmd.nameAr(), cmd.nameFr(), cmd.nameEn()), cmd.typeId(), cmd.statusId(), cmd.reason(), locale)));
    }

    @GetMapping("/employees")
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = EmployeeRecordPage.class)))
    public ResponseEntity<?> employees(
            @AuthenticationPrincipal CurrentIdentity principal,
            @RequestParam("companyId") long company,
            @RequestParam(name = "afterId", defaultValue = "0") long after,
            @RequestParam(name = "search", required = false) String search) {
        if (company <= 0) return problem(HttpStatus.BAD_REQUEST);
        return reply(HttpStatus.OK, () ->
                OrganizationManagementMapper.employeePage(management.employees(principal, company, after, search)));
    }

    @GetMapping("/employees/{employeeId}")
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = EmployeeRecord.class)))
    public ResponseEntity<?> employee(
            @AuthenticationPrincipal CurrentIdentity principal,
            @RequestParam("companyId") long company,
            @PathVariable("employeeId") long id) {
        if (company <= 0) return problem(HttpStatus.BAD_REQUEST);
        return reply(HttpStatus.OK, () ->
                OrganizationManagementMapper.employee(management.employee(principal, company, id)));
    }

    @GetMapping("/employees/{employeeId}/personal-details")
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = EmployeePersonalDetails.class)))
    public ResponseEntity<?> personalDetails(
            @AuthenticationPrincipal CurrentIdentity principal,
            @RequestParam("companyId") long company,
            @PathVariable("employeeId") long id) {
        if (company <= 0) return problem(HttpStatus.BAD_REQUEST);
        return reply(HttpStatus.OK, () ->
                OrganizationManagementMapper.details(id, management.personalDetails(principal, company, id)));
    }

    @PostMapping("/employees")
    @ApiResponse(responseCode = "201", content = @Content(schema = @Schema(implementation = EmployeeRecord.class)))
    public ResponseEntity<?> createEmployee(
            @AuthenticationPrincipal CurrentIdentity principal,
            @RequestParam("companyId") long company,
            @Valid @RequestBody EmployeeCreate cmd) {
        if (company <= 0) return problem(HttpStatus.BAD_REQUEST);
        return reply(HttpStatus.CREATED, () ->
                OrganizationManagementMapper.employee(management.createEmployee(principal, company, cmd.employeeNumber(), new Person(cmd.firstNameAr(), cmd.lastNameAr(), cmd.firstNameLt(), cmd.lastNameLt(), cmd.email(), cmd.phone(), cmd.employeeTypeId(),
                        OrganizationManagementMapper.personal(cmd.personalDetails())), cmd.hiredOn(), cmd.employmentEndsOn(), cmd.unitId(), cmd.positionId(), cmd.assignmentTypeId(), cmd.reason())));
    }

    @PutMapping("/employees/{employeeId}")
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = EmployeeRecord.class)))
    public ResponseEntity<?> amendEmployee(
            @AuthenticationPrincipal CurrentIdentity principal,
            @RequestParam("companyId") long company,
            @PathVariable("employeeId") long id,
            @Valid @RequestBody EmployeeAmend cmd) {
        if (company <= 0) return problem(HttpStatus.BAD_REQUEST);
        return reply(HttpStatus.OK, () ->
                OrganizationManagementMapper.employee(management.amendEmployee(principal, company, id, new Person(cmd.firstNameAr(), cmd.lastNameAr(), cmd.firstNameLt(), cmd.lastNameLt(), cmd.email(), cmd.phone(), cmd.employeeTypeId(),
                        OrganizationManagementMapper.personal(cmd.personalDetails())), cmd.reason())));
    }

    @PostMapping("/employees/{employeeId}/terminate")
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = EmployeeRecord.class)))
    public ResponseEntity<?> terminate(
            @AuthenticationPrincipal CurrentIdentity principal,
            @RequestParam("companyId") long company,
            @PathVariable("employeeId") long id,
            @Valid @RequestBody EmployeeTerminate cmd) {
        if (company <= 0) return problem(HttpStatus.BAD_REQUEST);
        return reply(HttpStatus.OK, () ->
                OrganizationManagementMapper.employee(management.terminate(principal, company, id, cmd.reason())));
    }

    @GetMapping("/employees/{employeeId}/assignments")
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = AssignmentPage.class)))
    public ResponseEntity<?> assignments(
            @AuthenticationPrincipal CurrentIdentity principal,
            @RequestParam("companyId") long company,
            @PathVariable("employeeId") long id,
            @RequestParam(name = "afterId", defaultValue = "0") long after) {
        if (company <= 0) return problem(HttpStatus.BAD_REQUEST);
        return reply(HttpStatus.OK, () ->
                OrganizationManagementMapper.assignmentPage(management.assignments(principal, company, id, after)));
    }

    @PostMapping("/employees/{employeeId}/assignments/transfer")
    @ApiResponse(responseCode = "201", content = @Content(schema = @Schema(implementation = Assignment.class)))
    public ResponseEntity<?> transfer(
            @AuthenticationPrincipal CurrentIdentity principal,
            @RequestParam("companyId") long company,
            @PathVariable("employeeId") long id,
            @Valid @RequestBody AssignmentTransfer cmd) {
        if (company <= 0) return problem(HttpStatus.BAD_REQUEST);
        return reply(HttpStatus.CREATED, () ->
                OrganizationManagementMapper.assignment(management.transfer(principal, company, id, cmd.unitId(), cmd.positionId(), cmd.assignmentTypeId(), cmd.effectiveOn(), cmd.reason())));
    }

    @GetMapping("/positions")
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = PositionRecordPage.class)))
    public ResponseEntity<?> positions(
            @AuthenticationPrincipal CurrentIdentity principal,
            @RequestParam("companyId") long company,
            @RequestParam(name = "afterId", defaultValue = "0") long after,
            @RequestParam(name = "search", required = false) String search,
            Locale locale) {
        if (company <= 0) return problem(HttpStatus.BAD_REQUEST);
        return reply(HttpStatus.OK, () ->
                OrganizationManagementMapper.positionPage(management.positions(principal, company, after, search, locale)));
    }

    @io.swagger.v3.oas.annotations.Operation(description = "Geography (countries, states, districts, localities) requires organization.manage for a human user. Pages contain at most 100 entries. District collections require stateId; locality collections accept districtId (and optional matching stateId); selectedId resolves one eligible record with ancestry; search is a literal prefix.")
    @GetMapping("/lookups/{catalog}")
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = LookupEntryPage.class)))
    public ResponseEntity<?> lookups(
            @AuthenticationPrincipal CurrentIdentity principal,
            @RequestParam("companyId") long company,
            @PathVariable("catalog") String catalog,
            @RequestParam(name = "afterId", defaultValue = "0") long after,
            @RequestParam(name = "search", required = false) String search,
            @RequestParam(name = "stateId", required = false) Long stateId,
            @RequestParam(name = "districtId", required = false) Long districtId,
            @RequestParam(name = "selectedId", required = false) Long selectedId,
            Locale locale) {
        if (company <= 0) return problem(HttpStatus.BAD_REQUEST);
        return reply(HttpStatus.OK, () ->
                OrganizationManagementMapper.lookupPage(management.lookups(principal, company, catalog, after, search, stateId, districtId, selectedId, locale)));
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
