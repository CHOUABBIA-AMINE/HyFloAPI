/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : AlarmReadController
 * @CreatedOn   : 12-10-2026
 * @UpdatedOn   : 12-10-2026
 *
 * @Type        : Class
 * @Layer       : REST Controller
 * @Module      : Modules / Engineering / Topology
 * @Package     : dz.sh.hyflo.modules.safety.alarm.api.controller
 *
 * @Description : Exposes authorized exact-subject workspace alarm reads.
 */

package dz.sh.hyflo.modules.safety.alarm.api.controller;

import dz.sh.hyflo.modules.safety.alarm.api.response.AlarmReadResponse;
import dz.sh.hyflo.modules.safety.alarm.application.service.AlarmReadService;
import dz.sh.hyflo.modules.foundation.identity.application.service.SessionAuthenticationService.CurrentIdentity;
import dz.sh.hyflo.platform.exception.AuthenticationProblems;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.springframework.dao.DataAccessException;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.TransactionException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;
import java.util.function.Supplier;

@RestController
public class AlarmReadController {
    private final AlarmReadService alarms;

    public AlarmReadController(AlarmReadService alarms) {
        this.alarms = alarms;
    }

    @GetMapping("/v1/workspace/network/pipelines/{pipelineId}/alarms")
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = AlarmReadResponse.AssetAlarmPage.class)))
    public ResponseEntity<?> pipeline(@AuthenticationPrincipal CurrentIdentity principal,
            @PathVariable("pipelineId") String pipelineId,
            @RequestParam(name = "language", required = false) String language,
            @RequestParam(name = "afterId", required = false) String afterId) {
        return respond(() -> AlarmReadResponse.page(alarms.pipeline(principal, pipelineId, language, afterId)));
    }

    @GetMapping("/v1/workspace/network/assets/{assetId}/alarms")
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(implementation = AlarmReadResponse.AssetAlarmPage.class)))
    public ResponseEntity<?> facility(@AuthenticationPrincipal CurrentIdentity principal,
            @PathVariable("assetId") String assetId,
            @RequestParam(name = "language", required = false) String language,
            @RequestParam(name = "afterId", required = false) String afterId) {
        return respond(() -> AlarmReadResponse.page(alarms.facility(principal, assetId, language, afterId)));
    }

    private static ResponseEntity<?> respond(Supplier<?> read) {
        try {
            return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(read.get());
        } catch (AuthenticationException unauthenticated) {
            return problem(HttpStatus.UNAUTHORIZED);
        } catch (AccessDeniedException denied) {
            return problem(HttpStatus.FORBIDDEN);
        } catch (IllegalArgumentException invalid) {
            return problem(HttpStatus.BAD_REQUEST);
        } catch (DataAccessException | TransactionException | IllegalStateException unavailable) {
            return problem(HttpStatus.SERVICE_UNAVAILABLE);
        }
    }

    private static ResponseEntity<?> problem(HttpStatus status) {
        var response = ResponseEntity.status(status).cacheControl(CacheControl.noStore())
                .contentType(MediaType.APPLICATION_PROBLEM_JSON);
        if (status == HttpStatus.UNAUTHORIZED) {
            response.header("WWW-Authenticate", "Bearer");
        }
        return response.body(AuthenticationProblems.problem(status, UUID.randomUUID().toString()));
    }
}
