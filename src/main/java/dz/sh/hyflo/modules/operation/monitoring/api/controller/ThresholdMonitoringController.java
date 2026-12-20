/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : ThresholdMonitoringController
 * @CreatedOn   : 12-20-2026
 * @UpdatedOn   : 12-20-2026
 *
 * @Type        : Class
 * @Layer       : Controller
 * @Module      : Modules / Operation / Monitoring
 * @Package     : dz.sh.hyflo.modules.operation.monitoring.api.controller
 *
 * @Description : Scoped threshold configuration and evaluation HTTP surface.
 */

package dz.sh.hyflo.modules.operation.monitoring.api.controller;

import dz.sh.hyflo.modules.operation.monitoring.api.request.ThresholdMonitoringRequest;
import dz.sh.hyflo.modules.operation.monitoring.api.response.ThresholdMonitoringResponse;
import dz.sh.hyflo.modules.operation.monitoring.application.service.ThresholdMonitoringService;
import dz.sh.hyflo.modules.operation.monitoring.application.service.ThresholdMonitoringService.Scope;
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
@RequestMapping("/v1/monitoring/systems/{pipelineSystemId}")
@RequiredArgsConstructor
public class ThresholdMonitoringController {
    private final ThresholdMonitoringService service;

    @GetMapping("/lookups/{catalog}")
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = ThresholdMonitoringResponse.CatalogPage.class)))
    public ResponseEntity<?> lookups(@AuthenticationPrincipal CurrentIdentity principal,
            @PathVariable("pipelineSystemId") String system,@RequestParam("companyId") String company,
            @PathVariable("catalog") String catalog,@RequestParam(name="afterId",required=false) String after,
            @RequestParam(name="language",defaultValue="en") String locale) {
        return reply(HttpStatus.OK,() -> ThresholdMonitoringResponse.catalogPage(service.lookups(
                scope(principal,company,system),catalog,cursor(after),language(locale))));
    }
    @GetMapping("/rules")
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = ThresholdMonitoringResponse.RulePage.class)))
    public ResponseEntity<?> rules(@AuthenticationPrincipal CurrentIdentity principal,
            @PathVariable("pipelineSystemId") String system,@RequestParam("companyId") String company,
            @RequestParam(name="afterId",required=false) String after,@RequestParam(name="language",defaultValue="en") String locale) {
        return reply(HttpStatus.OK,() -> ThresholdMonitoringResponse.rulePage(service.rules(scope(principal,company,system),cursor(after),language(locale))));
    }
    @PostMapping(path="/rules",consumes=MediaType.APPLICATION_JSON_VALUE)
    @ApiResponse(responseCode = "201", content = @Content(schema = @Schema(implementation = ThresholdMonitoringResponse.ConfiguredRule.class)))
    public ResponseEntity<?> create(@AuthenticationPrincipal CurrentIdentity principal,
            @PathVariable("pipelineSystemId") String system,@RequestParam("companyId") String company,
            @RequestParam(name="language",defaultValue="en") String locale,@Valid @RequestBody ThresholdMonitoringRequest.Rule request) {
        return reply(HttpStatus.CREATED,() -> ThresholdMonitoringResponse.configured(service.create(scope(principal,company,system),
                new ThresholdMonitoringService.RuleCommand(request.code(),request.nameAr(),request.nameFr(),request.nameEn(),
                        id(request.pointId()),id(request.bindingId()),id(request.metricId()),threshold(request.threshold())),language(locale))));
    }
    @GetMapping("/rules/{ruleId}/thresholds")
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = ThresholdMonitoringResponse.ThresholdPage.class)))
    public ResponseEntity<?> thresholds(@AuthenticationPrincipal CurrentIdentity principal,
            @PathVariable("pipelineSystemId") String system,@RequestParam("companyId") String company,
            @PathVariable("ruleId") String rule,@RequestParam(name="afterId",required=false) String after) {
        return reply(HttpStatus.OK,() -> ThresholdMonitoringResponse.thresholdPage(service.thresholds(scope(principal,company,system),id(rule),cursor(after))));
    }
    @PostMapping(path="/rules/{ruleId}/thresholds",consumes=MediaType.APPLICATION_JSON_VALUE)
    @ApiResponse(responseCode = "201", content = @Content(schema = @Schema(implementation = ThresholdMonitoringResponse.Threshold.class)))
    public ResponseEntity<?> append(@AuthenticationPrincipal CurrentIdentity principal,
            @PathVariable("pipelineSystemId") String system,@RequestParam("companyId") String company,
            @PathVariable("ruleId") String rule,@Valid @RequestBody ThresholdMonitoringRequest.Threshold request) {
        return reply(HttpStatus.CREATED,() -> ThresholdMonitoringResponse.threshold(service.append(scope(principal,company,system),id(rule),threshold(request))));
    }
    @PostMapping(path="/rules/{ruleId}/evaluations",consumes=MediaType.APPLICATION_JSON_VALUE)
    @ApiResponse(responseCode = "201", content = @Content(schema = @Schema(implementation = ThresholdMonitoringResponse.Evaluation.class)))
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = ThresholdMonitoringResponse.Evaluation.class)))
    public ResponseEntity<?> evaluate(@AuthenticationPrincipal CurrentIdentity principal,
            @PathVariable("pipelineSystemId") String system,@RequestParam("companyId") String company,
            @PathVariable("ruleId") String rule,@Valid @RequestBody ThresholdMonitoringRequest.Evaluation request) {
        return mutation(() -> service.evaluate(scope(principal,company,system),id(rule),
                new ThresholdMonitoringService.EvaluationCommand(id(request.rawReadingId()),id(request.trustedReadingId()),request.reason())));
    }
    private static ThresholdMonitoringService.ThresholdCommand threshold(ThresholdMonitoringRequest.Threshold t) {
        return new ThresholdMonitoringService.ThresholdCommand(id(t.unitId()),optionalDecimal(t.lowValue()),
                optionalDecimal(t.highValue()),optionalDecimal(t.tolerance()),basis(t.pressureBasis()),id(t.severityId()),
                instant(t.validFrom()),instant(t.validTo()),t.reason());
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
    private static ResponseEntity<?> mutation(Supplier<ThresholdMonitoringService.Mutation<ThresholdMonitoringService.EvaluationView>> action) {
        return respond(() -> {
            var result = action.get();
            return ResponseEntity.status(result.replay() ? HttpStatus.OK : HttpStatus.CREATED)
                    .cacheControl(CacheControl.noStore()).body(ThresholdMonitoringResponse.evaluation(result.value()));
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
            body.setProperty("code", "MONITORING_CONFLICT");
            body.setDetail("Conflicting monitoring operation");
        }
        return response.body(body);
    }
    @ExceptionHandler({org.springframework.web.bind.MethodArgumentNotValidException.class,
            org.springframework.http.converter.HttpMessageNotReadableException.class,
            org.springframework.web.bind.MissingServletRequestParameterException.class,
            org.springframework.web.method.annotation.MethodArgumentTypeMismatchException.class})
    public ResponseEntity<?> invalidRequest(Exception error) { return problem(HttpStatus.BAD_REQUEST); }
}
