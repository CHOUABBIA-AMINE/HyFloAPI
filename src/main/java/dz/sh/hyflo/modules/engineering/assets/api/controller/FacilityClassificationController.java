/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : FacilityClassificationController
 * @CreatedOn   : 12-10-2026
 * @UpdatedOn   : 12-16-2026
 *
 * @Type        : Class
 * @Layer       : REST Controller
 * @Module      : Modules / Engineering / Assets
 * @Package     : dz.sh.hyflo.modules.engineering.assets.api.controller
 *
 * @Description : Exposes explicitly authorized configuration of facility classifications.
 */

package dz.sh.hyflo.modules.engineering.assets.api.controller;

import dz.sh.hyflo.modules.engineering.assets.api.request.FacilityClassificationRequest.Assignment;
import dz.sh.hyflo.modules.engineering.assets.api.request.FacilityClassificationRequest.CreateType;
import dz.sh.hyflo.modules.engineering.assets.api.request.FacilityClassificationRequest.SymbolAssignment;
import dz.sh.hyflo.modules.engineering.assets.application.service.GraphicalSymbolService;
import dz.sh.hyflo.modules.engineering.assets.api.request.FacilityClassificationRequest.CreateCategory;
import dz.sh.hyflo.modules.engineering.assets.api.response.FacilityClassificationResponse;
import dz.sh.hyflo.modules.engineering.assets.application.service.FacilityClassificationService;

import dz.sh.hyflo.modules.foundation.identity.application.service.SessionAuthenticationService.CurrentIdentity;
import dz.sh.hyflo.platform.exception.AuthenticationProblems;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import java.util.Locale;
import java.util.NoSuchElementException;
import java.util.UUID;
import java.util.function.Supplier;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.TransactionException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/platform/facility-classification")
public class FacilityClassificationController {
    private final FacilityClassificationService classification;
    private final GraphicalSymbolService symbols;

    public FacilityClassificationController(FacilityClassificationService classification, GraphicalSymbolService symbols) {
        this.classification = classification;
        this.symbols = symbols;
    }

    @GetMapping("/categories")
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = FacilityClassificationResponse.CategoryPage.class)))
    public ResponseEntity<?> categories(@AuthenticationPrincipal CurrentIdentity principal,
            @RequestParam(name = "afterId", required = false) String afterId) {
        return respond(HttpStatus.OK, () -> FacilityClassificationResponse.categories(classification.categories(principal, afterId)));
    }

    @PostMapping("/categories")
    @ApiResponse(responseCode = "201", content = @Content(schema = @Schema(implementation = FacilityClassificationResponse.Category.class)))
    public ResponseEntity<?> create(@AuthenticationPrincipal CurrentIdentity principal, @RequestBody CreateCategory request) {
        return respond(HttpStatus.CREATED, () -> FacilityClassificationResponse.category(classification.create(principal,
                request.code(), request.nameAr(), request.nameFr(), request.nameEn())));
    }

    @GetMapping("/types")
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = FacilityClassificationResponse.TypePage.class)))
    public ResponseEntity<?> types(@AuthenticationPrincipal CurrentIdentity principal,
            @RequestParam(name = "afterId", required = false) String afterId) {
        return respond(HttpStatus.OK, () -> FacilityClassificationResponse.types(classification.types(principal, afterId)));
    }

    @PostMapping("/types")
    @ApiResponse(responseCode = "201", content = @Content(schema = @Schema(implementation = FacilityClassificationResponse.Type.class)))
    public ResponseEntity<?> createType(@AuthenticationPrincipal CurrentIdentity principal, @RequestBody CreateType request) {
        return respond(HttpStatus.CREATED, () -> FacilityClassificationResponse.type(symbols.createType(principal,
                request.code(), request.nameAr(), request.nameFr(), request.nameEn(), request.symbolId())));
    }

    @PutMapping("/types/{typeId}/symbol")
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = FacilityClassificationResponse.Type.class)))
    public ResponseEntity<?> assignSymbol(@AuthenticationPrincipal CurrentIdentity principal,
            @PathVariable("typeId") String typeId, @RequestBody SymbolAssignment request) {
        return respond(HttpStatus.OK, () -> FacilityClassificationResponse.type(symbols.assign(principal,
                typeId, request.symbolId(), request.expectedVersion())));
    }

    @PutMapping("/types/{typeId}/assignment")
    @ApiResponse(responseCode = "204")
    public ResponseEntity<?> assign(@AuthenticationPrincipal CurrentIdentity principal,
            @PathVariable("typeId") String typeId, @RequestBody Assignment request) {
        return respond(HttpStatus.NO_CONTENT, () -> {
            classification.assign(principal, typeId, request.categoryId(), request.station(), request.terminal(), request.markerKind(), request.expectedVersion());
            return null;
        });
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<?> malformed() {
        return problem(HttpStatus.BAD_REQUEST);
    }

    static ResponseEntity<?> respond(HttpStatus status, Supplier<?> operation) {
        try {
            return ResponseEntity.status(status).cacheControl(CacheControl.noStore()).body(operation.get());
        } catch (AuthenticationException denied) {
            return problem(HttpStatus.UNAUTHORIZED);
        } catch (AccessDeniedException denied) {
            return problem(HttpStatus.FORBIDDEN);
        } catch (IllegalArgumentException invalid) {
            return problem(HttpStatus.BAD_REQUEST);
        } catch (NoSuchElementException absent) {
            return problem(HttpStatus.NOT_FOUND);
        } catch (OptimisticLockingFailureException conflict) {
            return problem(HttpStatus.CONFLICT);
        } catch (DataAccessException | TransactionException | IllegalStateException unavailable) {
            return problem(duplicate(unavailable) ? HttpStatus.CONFLICT : HttpStatus.SERVICE_UNAVAILABLE);
        }
    }

    private static boolean duplicate(Throwable exception) {
        for (Throwable cause = exception; cause != null; cause = cause.getCause()) {
            if (cause instanceof ConstraintViolationException violation && violation.getConstraintName() != null
                    && java.util.Set.of("T_30_02_14_UK_01", "T_30_02_15_UK_01", "T_30_02_01_UK_01").stream()
                            .anyMatch(name -> violation.getConstraintName().toUpperCase(Locale.ROOT).endsWith(name))) return true;
        }
        return false;
    }

    static ResponseEntity<?> problem(HttpStatus status) {
        var reply = ResponseEntity.status(status).cacheControl(CacheControl.noStore()).contentType(MediaType.APPLICATION_PROBLEM_JSON);
        if (status == HttpStatus.UNAUTHORIZED) reply.header("WWW-Authenticate", "Bearer");
        var problem = AuthenticationProblems.problem(status, UUID.randomUUID().toString());
        if (status == HttpStatus.NOT_FOUND) {
            problem.setDetail("Resource not found");
            problem.setProperty("code", "RESOURCE_NOT_FOUND");
        } else if (status == HttpStatus.CONFLICT) {
            problem.setDetail("Configuration conflict");
            problem.setProperty("code", "CONFIGURATION_CONFLICT");
        }
        return reply.body(problem);
    }
}
