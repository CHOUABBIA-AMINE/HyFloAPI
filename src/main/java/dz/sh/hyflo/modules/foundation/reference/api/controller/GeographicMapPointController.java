/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : GeographicMapPointController
 * @CreatedOn   : 12-10-2026
 * @UpdatedOn   : 12-10-2026
 *
 * @Type        : Class
 * @Layer       : REST Controller
 * @Module      : Modules / Foundation / Reference
 * @Package     : dz.sh.hyflo.modules.foundation.reference.api.controller
 *
 * @Description : Exposes explicitly authorized geographic publication commands and inventory.
 */

package dz.sh.hyflo.modules.foundation.reference.api.controller;

import dz.sh.hyflo.modules.foundation.reference.api.request.GeographicMapPointRequest.AmendPoint;
import dz.sh.hyflo.modules.foundation.reference.api.request.GeographicMapPointRequest.CreatePoint;
import dz.sh.hyflo.modules.foundation.reference.api.request.GeographicMapPointRequest.Transition;
import dz.sh.hyflo.modules.foundation.reference.api.response.GeographicMapPointResponse;
import dz.sh.hyflo.modules.foundation.reference.application.service.GeographicMapPointService;
import dz.sh.hyflo.modules.foundation.reference.application.service.GeographicMapPointService.Metadata;
import dz.sh.hyflo.modules.foundation.reference.domain.model.GeographicMapPoint.PublicationConflict;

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
@RequestMapping("/v1/platform/map-places")
public class GeographicMapPointController {
    private final GeographicMapPointService geography;

    public GeographicMapPointController(GeographicMapPointService geography) {
        this.geography = geography;
    }

    @GetMapping
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = GeographicMapPointResponse.Page.class)))
    public ResponseEntity<?> list(@AuthenticationPrincipal CurrentIdentity principal,
            @RequestParam(name = "afterId", required = false) String afterId) {
        return respond(HttpStatus.OK, () -> GeographicMapPointResponse.page(geography.list(principal, afterId)));
    }

    @PostMapping
    @ApiResponse(responseCode = "201", content = @Content(schema = @Schema(implementation = GeographicMapPointResponse.Point.class)))
    public ResponseEntity<?> create(@AuthenticationPrincipal CurrentIdentity principal, @RequestBody CreatePoint request) {
        var metadata = new Metadata(request.nameAr(), request.nameFr(), request.nameEn(), request.latitudeDeg(),
                request.longitudeDeg(), request.priority(), request.sourceReference());
        return respond(HttpStatus.CREATED, () -> GeographicMapPointResponse.point(geography.create(principal,
                request.kind(), request.localityId(), metadata)));
    }

    @PutMapping("/{pointId}")
    @ApiResponse(responseCode = "204")
    public ResponseEntity<?> amend(@AuthenticationPrincipal CurrentIdentity principal, @PathVariable("pointId") String pointId,
            @RequestBody AmendPoint request) {
        var metadata = new Metadata(request.nameAr(), request.nameFr(), request.nameEn(), request.latitudeDeg(),
                request.longitudeDeg(), request.priority(), request.sourceReference());
        return respond(HttpStatus.NO_CONTENT, () -> {
            geography.amend(principal, pointId, request.expectedVersion(), metadata);
            return null;
        });
    }

    @PostMapping("/{pointId}/publish")
    @ApiResponse(responseCode = "204")
    public ResponseEntity<?> publish(@AuthenticationPrincipal CurrentIdentity principal, @PathVariable("pointId") String pointId,
            @RequestBody Transition request) {
        return respond(HttpStatus.NO_CONTENT, () -> {
            geography.publish(principal, pointId, request.expectedVersion());
            return null;
        });
    }

    @PostMapping("/{pointId}/withdraw")
    @ApiResponse(responseCode = "204")
    public ResponseEntity<?> withdraw(@AuthenticationPrincipal CurrentIdentity principal, @PathVariable("pointId") String pointId,
            @RequestBody Transition request) {
        return respond(HttpStatus.NO_CONTENT, () -> {
            geography.withdraw(principal, pointId, request.expectedVersion());
            return null;
        });
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<?> malformed() {
        return problem(HttpStatus.BAD_REQUEST);
    }

    private static ResponseEntity<?> respond(HttpStatus status, Supplier<?> operation) {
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
        } catch (OptimisticLockingFailureException | PublicationConflict conflict) {
            return problem(HttpStatus.CONFLICT);
        } catch (DataAccessException | TransactionException | IllegalStateException unavailable) {
            return problem(duplicate(unavailable) ? HttpStatus.CONFLICT : HttpStatus.SERVICE_UNAVAILABLE);
        }
    }

    private static boolean duplicate(Throwable exception) {
        for (Throwable cause = exception; cause != null; cause = cause.getCause()) {
            if (cause instanceof ConstraintViolationException violation && violation.getConstraintName() != null
                    && violation.getConstraintName().toUpperCase(Locale.ROOT).endsWith("T_10_03_14_UK_02")) return true;
        }
        return false;
    }

    private static ResponseEntity<?> problem(HttpStatus status) {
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
