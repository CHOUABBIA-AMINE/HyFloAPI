/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : TelemetryObservationController
 * @CreatedOn   : 12-19-2026
 * @UpdatedOn   : 12-19-2026
 *
 * @Type        : Class
 * @Layer       : Controller
 * @Module      : Modules / Operation / Telemetry
 * @Package     : dz.sh.hyflo.modules.operation.telemetry.api.controller
 *
 * @Description : Scoped manual telemetry HTTP surface.
 */

package dz.sh.hyflo.modules.operation.telemetry.api.controller;

import dz.sh.hyflo.modules.operation.telemetry.api.request.TelemetryObservationRequest;
import dz.sh.hyflo.modules.operation.telemetry.api.response.TelemetryObservationResponse;
import dz.sh.hyflo.modules.operation.telemetry.application.service.ManualTelemetryService;
import dz.sh.hyflo.modules.operation.telemetry.application.service.ManualTelemetryService.Scope;
import dz.sh.hyflo.modules.foundation.identity.application.service.SessionAuthenticationService.CurrentIdentity;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.DateTimeException;
import java.time.temporal.ChronoUnit;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import java.util.function.Supplier;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v1/telemetry/systems/{pipelineSystemId}")
@RequiredArgsConstructor
public class TelemetryObservationController {
    private final ManualTelemetryService service;

    @PostMapping(path = "/sources", consumes = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponse(responseCode = "201", content = @Content(schema = @Schema(implementation = TelemetryObservationResponse.CatalogItem.class)))
    public ResponseEntity<?> source(@AuthenticationPrincipal CurrentIdentity principal,
            @PathVariable("pipelineSystemId") String system, @RequestParam("companyId") String company,
            @Valid @RequestBody TelemetryObservationRequest.Source request) {
        return reply(HttpStatus.CREATED, () -> TelemetryObservationResponse.catalog(service.createSource(
                scope(principal, company, system), new ManualTelemetryService.SourceCommand(request.code(),
                        request.nameAr(), request.nameFr(), request.nameEn(), id(request.sourceNatureId()), request.reason()))));
    }

    @PostMapping(path = "/points", consumes = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponse(responseCode = "201", content = @Content(schema = @Schema(implementation = TelemetryObservationResponse.Point.class)))
    public ResponseEntity<?> point(@AuthenticationPrincipal CurrentIdentity principal,
            @PathVariable("pipelineSystemId") String system, @RequestParam("companyId") String company,
            @Valid @RequestBody TelemetryObservationRequest.Point request) {
        return reply(HttpStatus.CREATED, () -> TelemetryObservationResponse.point(service.createPoint(
                scope(principal, company, system), new ManualTelemetryService.PointCommand(request.code(),
                        request.nameAr(), request.nameFr(), request.nameEn(), id(request.sourceId()), id(request.metricId()),
                        id(request.unitId()), instant(request.effectiveFrom()), request.effectiveTo() == null ? null :
                        instant(request.effectiveTo()), request.reason()))));
    }

    @GetMapping("/lookups/{catalog}")
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = TelemetryObservationResponse.CatalogPage.class)))
    public ResponseEntity<?> lookups(@AuthenticationPrincipal CurrentIdentity principal,
            @PathVariable("pipelineSystemId") String system, @RequestParam("companyId") String company,
            @PathVariable("catalog") String catalog, @RequestParam(name = "afterId", required = false) String after,
            @RequestParam(name = "metricId", required = false) String metric,
            @RequestParam(name = "language", defaultValue = "en") String language) {
        return reply(HttpStatus.OK, () -> TelemetryObservationResponse.catalogPage(service.lookups(
                scope(principal, company, system), catalog, cursor(after), metric == null ? null : id(metric), language(language))));
    }

    @GetMapping("/points")
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = TelemetryObservationResponse.PointPage.class)))
    public ResponseEntity<?> points(@AuthenticationPrincipal CurrentIdentity principal,
            @PathVariable("pipelineSystemId") String system, @RequestParam("companyId") String company,
            @RequestParam(name = "afterId", required = false) String after,
            @RequestParam(name = "language", defaultValue = "en") String language) {
        return reply(HttpStatus.OK, () -> TelemetryObservationResponse.pointPage(service.pointPage(
                scope(principal, company, system), cursor(after), language(language))));
    }

    @PostMapping(path = "/observations", consumes = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponse(responseCode = "201", content = @Content(schema = @Schema(implementation = TelemetryObservationResponse.Observation.class)))
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = TelemetryObservationResponse.Observation.class)))
    public ResponseEntity<?> capture(@AuthenticationPrincipal CurrentIdentity principal,
            @PathVariable("pipelineSystemId") String system, @RequestParam("companyId") String company,
            @Valid @RequestBody TelemetryObservationRequest.Capture request) {
        return mutation(() -> service.capture(scope(principal, company, system), new ManualTelemetryService.CaptureCommand(
                id(request.pointId()), id(request.bindingId()), instant(request.sourceTimestamp()), decimal(request.numericValue()),
                id(request.unitId()), basis(request.pressureBasis()), basis(request.volumeBasis()),
                optionalDecimal(request.referenceTemperatureK()), optionalDecimal(request.referencePressureBarAbsolute()),
                request.notes(), request.submissionId())));
    }

    @PostMapping(path = "/observations/{readingId}/assessment", consumes = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponse(responseCode = "201", content = @Content(schema = @Schema(implementation = TelemetryObservationResponse.Observation.class)))
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = TelemetryObservationResponse.Observation.class)))
    public ResponseEntity<?> assess(@AuthenticationPrincipal CurrentIdentity principal,
            @PathVariable("pipelineSystemId") String system, @RequestParam("companyId") String company,
            @PathVariable("readingId") String reading, @Valid @RequestBody TelemetryObservationRequest.Assessment request) {
        return mutation(() -> service.assess(scope(principal, company, system), id(reading),
                new ManualTelemetryService.AssessmentCommand(id(request.validationStatusId()), id(request.qualityFlagId()), request.reason())));
    }

    @GetMapping("/observations")
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = TelemetryObservationResponse.ObservationPage.class)))
    public ResponseEntity<?> observations(@AuthenticationPrincipal CurrentIdentity principal,
            @PathVariable("pipelineSystemId") String system, @RequestParam("companyId") String company,
            @RequestParam(name = "afterId", required = false) String after,
            @RequestParam(name = "pointId", required = false) String point) {
        return reply(HttpStatus.OK, () -> TelemetryObservationResponse.observationPage(service.observations(
                scope(principal, company, system), cursor(after), point == null ? null : id(point))));
    }

    @GetMapping("/observations/{readingId}")
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = TelemetryObservationResponse.Observation.class)))
    public ResponseEntity<?> observation(@AuthenticationPrincipal CurrentIdentity principal,
            @PathVariable("pipelineSystemId") String system, @RequestParam("companyId") String company,
            @PathVariable("readingId") String reading) {
        return reply(HttpStatus.OK, () -> TelemetryObservationResponse.observation(service.detail(scope(principal, company, system), id(reading))));
    }
    private static Scope scope(CurrentIdentity principal, String company, String system) { return new Scope(principal, id(company), id(system)); }
    private static long id(String value) {
        if (value == null || !value.matches("[1-9][0-9]{0,18}")) throw new IllegalArgumentException("Invalid ID");
        return Long.parseLong(value);
    }
    private static long cursor(String value) { return value == null ? 0 : id(value); }
    private static String language(String value) {
        String normalized = value.strip().toLowerCase(Locale.ROOT);
        if (!Set.of("en", "fr", "ar").contains(normalized)) throw new IllegalArgumentException("Invalid language");
        return normalized;
    }
    private static String basis(String value) { return value == null ? null : value.strip().toUpperCase(Locale.ROOT); }
    private static BigDecimal optionalDecimal(String value) { return value == null ? null : decimal(value); }
    private static BigDecimal decimal(String value) {
        if (value == null || !value.matches("-?[0-9]{1,15}(\\.[0-9]{1,9})?"))
            throw new IllegalArgumentException("Invalid decimal");
        return new BigDecimal(value);
    }
    private static Instant instant(String value) {
        try {
            if (value == null || !value.matches("[0-9]{4}-[0-9]{2}-[0-9]{2}T[0-9]{2}:[0-9]{2}:[0-9]{2}(\\.[0-9]{1,6})?Z"))
                throw new IllegalArgumentException("Invalid UTC instant");
            Instant result = Instant.parse(value);
            if (result.isBefore(Instant.parse("1000-01-01T00:00:00Z"))
                    || result.isAfter(Instant.parse("9999-12-31T23:59:59.999999Z"))
                    || !result.equals(result.truncatedTo(ChronoUnit.MICROS))
                    || value.substring(17,19).equals("60") || value.substring(11,13).equals("24"))
                throw new IllegalArgumentException("Invalid UTC instant");
            return result;
        } catch (DateTimeException ex) { throw new IllegalArgumentException("Invalid UTC instant"); }
    }
    private static ResponseEntity<?> reply(HttpStatus status, Supplier<?> action) {
        return respond(() -> ResponseEntity.status(status).cacheControl(CacheControl.noStore()).body(action.get()));
    }
    private static ResponseEntity<?> mutation(Supplier<ManualTelemetryService.Mutation<ManualTelemetryService.ObservationView>> action) {
        return respond(() -> {
            var result = action.get();
            return ResponseEntity.status(result.replay() ? HttpStatus.OK : HttpStatus.CREATED)
                    .cacheControl(CacheControl.noStore()).body(TelemetryObservationResponse.observation(result.value()));
        });
    }
    private static ResponseEntity<?> respond(Supplier<ResponseEntity<?>> action) {
        try {
            return action.get();
        } catch (org.springframework.security.core.AuthenticationException error) {
            return problem(HttpStatus.UNAUTHORIZED);
        } catch (org.springframework.security.access.AccessDeniedException error) {
            return problem(HttpStatus.FORBIDDEN);
        } catch (IllegalArgumentException | ArithmeticException error) {
            return problem(HttpStatus.BAD_REQUEST);
        } catch (org.springframework.dao.DataIntegrityViolationException error) {
            for (Throwable cause = error; cause != null && cause != cause.getCause(); cause = cause.getCause()) {
                if (cause instanceof java.sql.SQLException sql && sql.getErrorCode() == 1062) return problem(HttpStatus.CONFLICT);
            }
            return problem(HttpStatus.SERVICE_UNAVAILABLE);
        } catch (IllegalStateException error) {
            return problem(HttpStatus.CONFLICT);
        } catch (org.springframework.dao.DataAccessException | org.springframework.transaction.TransactionException | jakarta.persistence.PersistenceException error) {
            return problem(HttpStatus.SERVICE_UNAVAILABLE);
        }
    }
    private static ResponseEntity<?> problem(HttpStatus status) {
        var response = ResponseEntity.status(status).cacheControl(CacheControl.noStore()).contentType(MediaType.APPLICATION_PROBLEM_JSON);
        if (status == HttpStatus.UNAUTHORIZED) response.header("WWW-Authenticate", "Bearer");
        var body = dz.sh.hyflo.platform.exception.AuthenticationProblems.problem(status, UUID.randomUUID().toString());
        if (status == HttpStatus.CONFLICT) {
            body.setProperty("code", "TELEMETRY_CONFLICT");
            body.setDetail("Conflicting telemetry operation");
        }
        return response.body(body);
    }
    @ExceptionHandler({org.springframework.web.bind.MethodArgumentNotValidException.class,
            org.springframework.http.converter.HttpMessageNotReadableException.class,
            org.springframework.web.bind.MissingServletRequestParameterException.class,
            org.springframework.web.method.annotation.MethodArgumentTypeMismatchException.class})
    public ResponseEntity<?> invalidRequest(Exception error) { return problem(HttpStatus.BAD_REQUEST); }
}
