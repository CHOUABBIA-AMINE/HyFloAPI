/**
 * @Project : HyFloAPI
 * @Product : Hydrocarbon Flow Management Platform
 * @Author : OpenAI Codex
 * @Owner : SONATRACH / TRC : Digitalization Initiative
 * @Name : PersonalAlarmService
 * @CreatedOn : 12-20-2026
 * @UpdatedOn : 12-20-2026
 *
 * @Type        : Class
 * @Layer       : Service
 * @Module      : Modules / Safety / Alarm
 * @Package     : dz.sh.hyflo.modules.safety.alarm.application.service
 *
 * @Description : R11 personal alarm service contract.
 */

package dz.sh.hyflo.modules.safety.alarm.application.service;
import dz.sh.hyflo.modules.foundation.identity.application.service.PersonalAlarmAuthorizationService;
import dz.sh.hyflo.modules.foundation.identity.application.service.SessionAuthenticationService.CurrentIdentity;
import dz.sh.hyflo.modules.coordination.audit.application.service.AlarmAcknowledgmentAuditService;
import dz.sh.hyflo.modules.engineering.topology.application.service.TopologyOperatingScopeService;
import dz.sh.hyflo.modules.safety.alarm.domain.model.Alarm;
import dz.sh.hyflo.modules.safety.alarm.domain.model.AlarmClassification;
import dz.sh.hyflo.modules.safety.alarm.domain.model.AlarmLifecycleEvent;
import dz.sh.hyflo.modules.safety.alarm.infrastructure.persistence.repository.*;
import jakarta.persistence.EntityManager;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly=true,isolation=Isolation.REPEATABLE_READ)
public class PersonalAlarmService {
    private static final int PAGE_SIZE=50, BATCH=51, MAX_BATCHES=20;
    private final PersonalAlarmAuthorizationService authority;
    private final TopologyOperatingScopeService topology;
    private final MonitoringAlarmEvidence monitoring;
    private final AlarmRepository alarms;
    private final AlarmLifecycleEventRepository lifecycle;
    private final AlarmClassificationRepository classifications;
    private final AlarmAcknowledgmentAuditService audit;
    private final EntityManager persistence;
    public record Scope(CurrentIdentity principal,long company,long system) {}
    public record Catalog(String code,String label) {}
    public record Event(long id,int sequence,String kind,Instant occurredAt,Long actorId,String reason,Catalog status) {}
    public record Item(long alarmId,String alarmNumber,String title,Instant raisedAt,Catalog type,Catalog severity,Catalog status,
            MonitoringAlarmEvidence.Source source,boolean canAcknowledge) {}
    public record Page(long companyId,long pipelineSystemId,long activeCount,List<Item> items,Long nextAfterId) {}
    public record Count(long companyId,long pipelineSystemId,long activeCount) {}
    public record Detail(long companyId,long pipelineSystemId,Item item,List<Event> history) {}
    public record Mutation(Detail detail,boolean replay) {}
    private record Admitted(Alarm alarm,MonitoringAlarmEvidence.Source source,List<AlarmLifecycleEvent> history) {
        AlarmLifecycleEvent latest(){return history.getLast();}
        boolean active(){return Set.of("RAISED","ACKNOWLEDGED").contains(latest().getEventKind());}
    }
    public static final class Conflict extends RuntimeException {
        public Conflict(){super("Conflicting alarm acknowledgment");}
    }
    private static IllegalStateException invalid(){return new IllegalStateException("Invalid alarm evidence");}
    private static AccessDeniedException denied(){return new AccessDeniedException("Access denied");}
    private void read(Scope s){authority.read(s.principal(),s.company(),s.system());}
    public Count count(Scope s){
        var page=scan(s,0,"en",false);
        return new Count(s.company(),s.system(),page.activeCount());
    }
    public Page list(Scope s,long after,String lang){return scan(s,after,lang,true);}
    private Page scan(Scope s,long after,String lang,boolean includePage) {
        read(s);
        boolean write=includePage && authority.canAcknowledge(s.principal(),s.company(),s.system());
        var items=new ArrayList<Item>(PAGE_SIZE+1);
        long cursor=0,total=0;
        for(int i=0;i<MAX_BATCHES;i++){
            var sources=monitoring.page(s.principal(),s.company(),s.system(),cursor,BATCH);
            for(var source:sources){
                if(source.candidateId()<=cursor) throw invalid();
                cursor=source.candidateId();
                var found=alarms.findScopedCandidate(s.company(),source.candidateId(),PageRequest.ofSize(2));
                if(found.size()!=1) throw invalid();
                var admitted=admit(s,found.getFirst(),source);
                if(admitted.active()){
                    total++;
                    if(includePage && cursor>after && items.size()<=PAGE_SIZE) items.add(item(admitted,lang,write));
                }
            }
            if(sources.size()<BATCH){
                read(s);
                Long next=items.size()>PAGE_SIZE?items.get(PAGE_SIZE-1).source().candidateId():null;
                return new Page(s.company(),s.system(),total,List.copyOf(items.subList(0,Math.min(items.size(),PAGE_SIZE))),next);
            }
        }
        throw invalid();
    }
    public Detail detail(Scope s,long alarmId,String lang) {
        read(s);
        var found=selected(s,alarmId,false);
        if(!found.active()) throw denied();
        var result=detail(s,found,lang,authority.canAcknowledge(s.principal(),s.company(),s.system()));
        read(s);
        return result;
    }
    private Admitted selected(Scope s,long id,boolean lock) {
        var alarm=(lock?alarms.lockPersonalAlarm(s.company(),id):alarms.findPersonalAlarm(s.company(),id)).orElseThrow(PersonalAlarmService::denied);
        if(alarm.getMonitoringAlertCandidateId()==null) throw invalid();
        var source=monitoring.selected(s.principal(),s.company(),s.system(),alarm.getMonitoringAlertCandidateId())
                .orElseThrow(PersonalAlarmService::denied);
        var all=alarms.findScopedCandidate(s.company(),source.candidateId(),PageRequest.ofSize(2));
        if(all.size()!=1 || !all.getFirst().getId().equals(alarm.getId())) throw invalid();
        return admit(s,alarm,source);
    }
    private Admitted admit(Scope s,Alarm alarm,MonitoringAlarmEvidence.Source source) {
        if(!Objects.equals(alarm.getOwnerOrganizationUnitId(),s.company())
                || !Objects.equals(alarm.getMonitoringAlertCandidateId(),source.candidateId())
                || !"MONITORING".equals(alarm.getSourceKind()) || !source.eventKey().equals(alarm.getSourceEventKey())
                || !source.eventKey().equals(alarm.getAlarmNumber()) || alarm.getLeakCandidateId()!=null
                || alarm.getTopologyRevisionId()!=null || alarm.getSubjectId()!=null || alarm.getSubjectTypeCode()!=null
                || !source.correlation().equals(alarm.getCorrelationId()) || !source.evaluatedAt().equals(alarm.getRaisedAt())
                || !source.observedAt().equals(alarm.getFirstDetectedAt())
                || !"TYPE".equals(alarm.getTypeAlarmClassification().getScopeCode())
                || !"THRESHOLD_BREACH".equals(alarm.getTypeAlarmClassification().getCode())
                || !"SEVERITY".equals(alarm.getSeverityAlarmClassification().getScopeCode())
                || !source.severity().equals(alarm.getSeverityAlarmClassification().getCode())) throw invalid();
        var history=lifecycle.history(alarm.getId(),PageRequest.ofSize(5));
        if(history.isEmpty() || history.size()>4) throw invalid();
        String previous=null;
        Instant last=alarm.getRaisedAt();
        int seq=0;
        for(var event:history){
            String kind=event.getEventKind();
            if(event.getSequence()!=++seq || event.getOccurredAt()==null || event.getOccurredAt().isBefore(last)
                    || !Objects.equals(event.getAlarm().getId(),alarm.getId())
                    || event.getActorId()==null || event.getActorId()<=0
                    || !"STATUS".equals(event.getResultingStatusAlarmClassification().getScopeCode())
                    || !kind.equals(event.getResultingStatusAlarmClassification().getCode())) throw invalid();
            boolean transition=previous==null ? "RAISED".equals(kind) && alarm.getRaisedAt().equals(event.getOccurredAt())
                    && source.outcome().equals(event.getReason())
                    : switch(previous){
                        case "RAISED" -> Set.of("ACKNOWLEDGED","CLEARED").contains(kind);
                        case "ACKNOWLEDGED" -> "CLEARED".equals(kind);
                        case "CLEARED" -> "CLOSED".equals(kind);
                        default -> false;
                    };
            if(!transition || ("ACKNOWLEDGED".equals(kind) && (event.getReason()==null || event.getReason().isBlank() || event.getReason().length()>255))) throw invalid();
            previous=kind;last=event.getOccurredAt();
        }
        return new Admitted(alarm,source,history);
    }
    private static Catalog catalog(AlarmClassification c,String lang){
        String requested=switch(lang){case "fr"->c.getNameFr();case "ar"->c.getNameAr();default->c.getNameEn();};
        for(String label:new String[]{requested,c.getNameEn(),c.getNameFr(),c.getNameAr()})
            if(label!=null && !label.isBlank()) return new Catalog(c.getCode(),label);
        return new Catalog(c.getCode(),c.getCode());
    }
    private static Item item(Admitted a,String lang,boolean writer){
        return new Item(a.alarm().getId(),a.alarm().getAlarmNumber(),a.alarm().getTitle(),a.alarm().getRaisedAt(),
                catalog(a.alarm().getTypeAlarmClassification(),lang),catalog(a.alarm().getSeverityAlarmClassification(),lang),
                catalog(a.latest().getResultingStatusAlarmClassification(),lang),a.source(),writer && "RAISED".equals(a.latest().getEventKind()));
    }
    private static Detail detail(Scope s,Admitted a,String lang,boolean writer){
        return new Detail(s.company(),s.system(),item(a,lang,writer),a.history().stream().map(e->new Event(e.getId(),e.getSequence(),e.getEventKind(),
                e.getOccurredAt(),e.getActorId(),e.getReason(),catalog(e.getResultingStatusAlarmClassification(),lang))).toList());
    }
    @Transactional(isolation=Isolation.READ_COMMITTED)
    public Mutation acknowledge(Scope s,long alarmId,String reason,String lang){
        if(reason==null || reason.strip().isBlank() || reason.strip().length()>255) throw new IllegalArgumentException("Invalid reason");
        String why=reason.strip();
        var day=LocalDate.now(ZoneOffset.UTC);
        authority.write(s.principal(),s.company(),s.system());
        topology.lockTelemetrySystem(s.company(),s.system());
        authority.write(s.principal(),s.company(),s.system());
        // Resolve the candidate scope before locking an alarm.
        var initial=selected(s,alarmId,false);
        if(!initial.active()) throw denied();
        var admitted=selected(s,alarmId,true);
        var actor=authority.write(s.principal(),s.company(),s.system());
        if(!day.equals(LocalDate.now(ZoneOffset.UTC))) throw new Conflict();
        var latest=admitted.latest();
        if(!admitted.active()) throw denied();
        if("ACKNOWLEDGED".equals(latest.getEventKind())){
            if(!Objects.equals(latest.getActorId(),actor.id()) || !why.equals(latest.getReason())) throw new Conflict();
            audit.verifyReplay(s.company(),s.system(),alarmId,latest.getId(),actor.id(),why,latest.getOccurredAt(),admitted.alarm().getCorrelationId());
            authority.write(s.principal(),s.company(),s.system());
            if(!day.equals(LocalDate.now(ZoneOffset.UTC))) throw new Conflict();
            return new Mutation(detail(s,admitted,lang,true),true);
        }
        var status=classifications.lockCode("STATUS","ACKNOWLEDGED")
                .filter(c->c.isActive() && "STATUS".equals(c.getScopeCode()) && "ACKNOWLEDGED".equals(c.getCode())).orElseThrow(Conflict::new);
        actor=authority.write(s.principal(),s.company(),s.system());
        Instant now=Instant.now().truncatedTo(ChronoUnit.MICROS);
        if(now.isBefore(admitted.alarm().getRaisedAt()) || !day.equals(LocalDate.ofInstant(now,ZoneOffset.UTC))) throw new Conflict();
        var event=lifecycle.save(new AlarmLifecycleEvent(2,"ACKNOWLEDGED",now,why,actor.id(),status,admitted.alarm()));
        audit.record(s.company(),s.system(),alarmId,event.getId(),actor.id(),actor.name(),why,now,admitted.alarm().getCorrelationId());
        persistence.flush();
        authority.write(s.principal(),s.company(),s.system());
        if(!day.equals(LocalDate.now(ZoneOffset.UTC))) throw new Conflict();
        var history=new ArrayList<>(admitted.history());history.add(event);
        return new Mutation(detail(s,new Admitted(admitted.alarm(),admitted.source(),List.copyOf(history)),lang,true),false);
    }
}
