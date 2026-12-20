/**
 * @Project : HyFloAPI
 * @Product : Hydrocarbon Flow Management Platform
 * @Author : OpenAI Codex
 * @Owner : SONATRACH / TRC : Digitalization Initiative
 * @Name : PersonalAlarmController
 * @CreatedOn : 12-20-2026
 * @UpdatedOn : 12-20-2026
 *
 * @Type        : Class
 * @Layer       : Controller
 * @Module      : Modules / Safety / Alarm
 * @Package     : dz.sh.hyflo.modules.safety.alarm.api.controller
 *
 * @Description : R11 personal alarm controller contract.
 */

package dz.sh.hyflo.modules.safety.alarm.api.controller;
import dz.sh.hyflo.modules.safety.alarm.api.request.AlarmAcknowledgmentRequest;
import dz.sh.hyflo.modules.safety.alarm.api.response.PersonalAlarmResponse;
import dz.sh.hyflo.modules.safety.alarm.application.service.PersonalAlarmService;
import dz.sh.hyflo.modules.foundation.identity.application.service.SessionAuthenticationService.CurrentIdentity;
import dz.sh.hyflo.platform.exception.AuthenticationProblems;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import java.util.Set;
import java.util.UUID;
import java.util.function.Supplier;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/v1/alarms/systems/{pipelineSystemId}/my-alarms")
public class PersonalAlarmController {
    private final PersonalAlarmService service;
    @GetMapping
    @ApiResponse(responseCode="200",content=@Content(schema=@Schema(implementation=PersonalAlarmResponse.Page.class)))
    public ResponseEntity<?> list(@AuthenticationPrincipal CurrentIdentity principal,@PathVariable("pipelineSystemId") String system,
            @RequestParam("companyId") String company,@RequestParam(name="language",defaultValue="en") String lang,
            @RequestParam(name="afterId",required=false) String after){
        return respond(()->PersonalAlarmResponse.page(service.list(scope(principal,company,system),after==null?0:id(after),language(lang))));
    }
    @GetMapping("/count")
    @ApiResponse(responseCode="200",content=@Content(schema=@Schema(implementation=PersonalAlarmResponse.Count.class)))
    public ResponseEntity<?> count(@AuthenticationPrincipal CurrentIdentity principal,@PathVariable("pipelineSystemId") String system,
            @RequestParam("companyId") String company){
        return respond(()->PersonalAlarmResponse.count(service.count(scope(principal,company,system))));
    }
    @GetMapping("/{alarmId}")
    @ApiResponse(responseCode="200",content=@Content(schema=@Schema(implementation=PersonalAlarmResponse.Detail.class)))
    public ResponseEntity<?> detail(@AuthenticationPrincipal CurrentIdentity principal,@PathVariable("pipelineSystemId") String system,
            @PathVariable("alarmId") String alarm,@RequestParam("companyId") String company,
            @RequestParam(name="language",defaultValue="en") String lang){
        return respond(()->PersonalAlarmResponse.detail(service.detail(scope(principal,company,system),id(alarm),language(lang))));
    }
    @PostMapping(path="/{alarmId}/acknowledgments",consumes=MediaType.APPLICATION_JSON_VALUE)
    @ApiResponse(responseCode="200",content=@Content(schema=@Schema(implementation=PersonalAlarmResponse.Mutation.class)))
    public ResponseEntity<?> acknowledge(@AuthenticationPrincipal CurrentIdentity principal,@PathVariable("pipelineSystemId") String system,
            @PathVariable("alarmId") String alarm,@RequestParam("companyId") String company,@RequestParam(name="language",defaultValue="en") String lang,
            @Valid @RequestBody AlarmAcknowledgmentRequest request){
        return respond(()->PersonalAlarmResponse.mutation(service.acknowledge(scope(principal,company,system),id(alarm),request.reason(),language(lang))));
    }
    private static PersonalAlarmService.Scope scope(CurrentIdentity principal,String company,String system){return new PersonalAlarmService.Scope(principal,id(company),id(system));}
    private static long id(String value){
        if(value==null || !value.matches("[1-9][0-9]{0,18}")) throw new IllegalArgumentException("Invalid ID");
        return Long.parseLong(value);
    }
    private static String language(String value){
        if(!Set.of("en","fr","ar").contains(value)) throw new IllegalArgumentException("Invalid language");
        return value;
    }
    private static ResponseEntity<?> respond(Supplier<?> action){
        try{return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(action.get());}
        catch(org.springframework.security.core.AuthenticationException e){return problem(HttpStatus.UNAUTHORIZED);}
        catch(org.springframework.security.access.AccessDeniedException e){return problem(HttpStatus.FORBIDDEN);}
        catch(IllegalArgumentException e){return problem(HttpStatus.BAD_REQUEST);}
        catch(PersonalAlarmService.Conflict e){return problem(HttpStatus.CONFLICT);}
        catch(org.springframework.dao.DataAccessException | org.springframework.transaction.TransactionException | jakarta.persistence.PersistenceException | IllegalStateException e){return problem(HttpStatus.SERVICE_UNAVAILABLE);}
    }
    private static ResponseEntity<?> problem(HttpStatus status){
        var response=ResponseEntity.status(status).cacheControl(CacheControl.noStore()).contentType(MediaType.APPLICATION_PROBLEM_JSON);
        if(status==HttpStatus.UNAUTHORIZED) response.header("WWW-Authenticate","Bearer");
        var body=AuthenticationProblems.problem(status,UUID.randomUUID().toString());
        if(status==HttpStatus.CONFLICT){body.setProperty("code","ALARM_CONFLICT");body.setDetail("Conflicting alarm acknowledgment");}
        return response.body(body);
    }
    @ExceptionHandler({org.springframework.web.bind.MethodArgumentNotValidException.class,
            org.springframework.http.converter.HttpMessageNotReadableException.class,
            org.springframework.web.bind.MissingServletRequestParameterException.class,
            org.springframework.web.method.annotation.MethodArgumentTypeMismatchException.class})
    public ResponseEntity<?> invalidRequest(Exception error){return problem(HttpStatus.BAD_REQUEST);}
}
