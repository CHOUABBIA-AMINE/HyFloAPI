/**
 * @Project : HyFloAPI
 * @Product : Hydrocarbon Flow Management Platform
 * @Author : OpenAI Codex
 * @Owner : SONATRACH / TRC : Digitalization Initiative
 * @Name : PersonalAlarmResponse
 * @CreatedOn : 12-20-2026
 * @UpdatedOn : 12-20-2026
 *
 * @Type        : Class
 * @Layer       : Response
 * @Module      : Modules / Safety / Alarm
 * @Package     : dz.sh.hyflo.modules.safety.alarm.api.response
 *
 * @Description : R11 personal alarm response contract.
 */

package dz.sh.hyflo.modules.safety.alarm.api.response;
import dz.sh.hyflo.modules.safety.alarm.application.service.PersonalAlarmService;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import io.swagger.v3.oas.annotations.media.Schema;

/** Explicit transport projection; never serializes JPA entities. */
public final class PersonalAlarmResponse {
    private PersonalAlarmResponse(){}
    public record Catalog(String code,String label) {}
    public record Source(String candidateId,String evaluationId,String ruleId,String thresholdId,int revisionNumber,
            String trustedReadingId,String rawReadingId,String assessmentId,String pointId,String bindingId,String unitId,
            String numericValue,@Schema(nullable=true) String lowValue,@Schema(nullable=true) String highValue,
            @Schema(nullable=true) String tolerance,String pressureBasis,Instant observedAt,Instant evaluatedAt,String outcomeCode) {}
    public record Item(String alarmId,String alarmNumber,String title,Instant raisedAt,Catalog type,Catalog severity,
            Catalog status,Source source,boolean canAcknowledge) {}
    public record Page(String companyId,String pipelineSystemId,long activeCount,List<Item> items,
            @Schema(nullable=true) String nextAfterId) {}
    public record Count(String companyId,String pipelineSystemId,long activeCount) {}
    public record Event(String id,int sequence,String eventKind,Instant occurredAt,String actorId,String reason,Catalog status) {}
    public record Detail(String companyId,String pipelineSystemId,Item alarm,List<Event> history) {}
    public record Mutation(Detail detail,boolean replay) {}
    private static String id(long v){return Long.toString(v);}
    private static String decimal(BigDecimal v){return v==null?null:v.stripTrailingZeros().toPlainString();}
    private static Catalog cat(PersonalAlarmService.Catalog c){return new Catalog(c.code(),c.label());}
    private static Item item(PersonalAlarmService.Item a){
        var s=a.source();
        return new Item(id(a.alarmId()),a.alarmNumber(),a.title(),a.raisedAt(),cat(a.type()),cat(a.severity()),cat(a.status()),
                new Source(id(s.candidateId()),id(s.evaluationId()),id(s.ruleId()),id(s.thresholdId()),s.revisionNumber(),
                        id(s.trustedReadingId()),id(s.rawReadingId()),id(s.assessmentId()),id(s.pointId()),id(s.bindingId()),id(s.unitId()),
                        decimal(s.value()),decimal(s.lower()),decimal(s.upper()),decimal(s.tolerance()),s.pressureBasis(),s.observedAt(),s.evaluatedAt(),s.outcome()),a.canAcknowledge());
    }
    public static Page page(PersonalAlarmService.Page p){return new Page(id(p.companyId()),id(p.pipelineSystemId()),p.activeCount(),
            p.items().stream().map(PersonalAlarmResponse::item).toList(),p.nextAfterId()==null?null:id(p.nextAfterId()));}
    public static Count count(PersonalAlarmService.Count c){return new Count(id(c.companyId()),id(c.pipelineSystemId()),c.activeCount());}
    public static Detail detail(PersonalAlarmService.Detail d){return new Detail(id(d.companyId()),id(d.pipelineSystemId()),item(d.item()),
            d.history().stream().map(e->new Event(id(e.id()),e.sequence(),e.kind(),e.occurredAt(),id(e.actorId()),e.reason(),cat(e.status()))).toList());}
    public static Mutation mutation(PersonalAlarmService.Mutation m){return new Mutation(detail(m.detail()),m.replay());}
}
