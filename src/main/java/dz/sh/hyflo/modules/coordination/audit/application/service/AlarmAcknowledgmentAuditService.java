/**
 * @Project : HyFloAPI
 * @Product : Hydrocarbon Flow Management Platform
 * @Author : OpenAI Codex
 * @Owner : SONATRACH / TRC : Digitalization Initiative
 * @Name : AlarmAcknowledgmentAuditService
 * @CreatedOn : 12-20-2026
 * @UpdatedOn : 12-20-2026
 *
 * @Type        : Class
 * @Layer       : Service
 * @Module      : Modules / Coordination / Audit
 * @Package     : dz.sh.hyflo.modules.coordination.audit.application.service
 *
 * @Description : R11 alarm acknowledgment audit service contract.
 */

package dz.sh.hyflo.modules.coordination.audit.application.service;
import dz.sh.hyflo.modules.coordination.audit.domain.model.AuditEvent;
import dz.sh.hyflo.modules.coordination.audit.domain.model.AuditFieldChange;
import dz.sh.hyflo.modules.coordination.audit.infrastructure.persistence.repository.AuditEventRepository;
import dz.sh.hyflo.modules.coordination.audit.infrastructure.persistence.repository.AuditFieldChangeRepository;
import jakarta.persistence.EntityManager;
import java.time.Instant;
import java.util.Map;
import java.util.HashMap;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(propagation=Propagation.MANDATORY)
public class AlarmAcknowledgmentAuditService {
    private final AuditEventRepository events;
    private final AuditFieldChangeRepository changes;
    private final EntityManager persistence;
    public boolean appointmentExists(long company) {
        return events.existsBySourceModuleAndActionCodeAndTargetModuleAndTargetTypeAndTargetId(
                "identity","alarm-acknowledger.initialize","identity","CompanyAlarmAcknowledgerAppointment",company);
    }
    public void recordAppointment(long company,long actor,String name,long user,long role,long grant,String reason,Instant at,String correlation) {
        var event=events.save(new AuditEvent("identity","alarm-acknowledger.initialize",name,"identity","CompanyAlarmAcknowledgerAppointment",company,"SUCCESS",at,correlation,actor));
        fields(event,Map.of("companyId",Long.toString(company),"userId",Long.toString(user),"roleId",Long.toString(role),"grantId",Long.toString(grant),"reason",reason));
    }
    private void fields(AuditEvent event,Map<String,String> values) {
        changes.saveAll(values.entrySet().stream().map(e->new AuditFieldChange(e.getKey(),null,e.getValue(),false,event)).toList());
    }
    private static Map<String,String> evidence(long company,long system,long alarm,String reason) {
        return Map.of("companyId",Long.toString(company),"pipelineSystemId",Long.toString(system),"alarmId",Long.toString(alarm),"previousStatus","RAISED","newStatus","ACKNOWLEDGED","reason",reason);
    }
    public void record(long company,long system,long alarm,long eventId,long actor,String name,String reason,Instant at,String correlation) {
        var event=events.save(new AuditEvent("alarm","alarm.acknowledge",name,"alarm","AlarmLifecycleEvent",eventId,"SUCCESS",at,correlation,actor));
        fields(event,evidence(company,system,alarm,reason));
    }
    public void verifyReplay(long company,long system,long alarm,long eventId,long actor,String reason,Instant at,String correlation) {
        var found=persistence.createQuery("select e from AuditEvent e where e.sourceModule='alarm' and e.actionCode='alarm.acknowledge' and e.targetModule='alarm' and e.targetType='AlarmLifecycleEvent' and e.targetId=:id",AuditEvent.class)
                .setParameter("id",eventId).setMaxResults(2).getResultList();
        if (found.size()!=1) throw invalid();
        var event=found.getFirst();
        if (!"SUCCESS".equals(event.getOutcome()) || !java.util.Objects.equals(event.getActorId(),actor)
                || !at.equals(event.getOccurredAt()) || !correlation.equals(event.getCorrelationId())) throw invalid();
        var expected=evidence(company,system,alarm,reason);
        var retained=persistence.createQuery("select c from AuditFieldChange c where c.auditEvent.id=:id",AuditFieldChange.class)
                .setParameter("id",event.getId()).setMaxResults(expected.size()+1).getResultList();
        var actual=new HashMap<String,String>();
        for(var field:retained) if(field.isMasked() || field.getBeforeValue()!=null || field.getAfterValue()==null
                || actual.putIfAbsent(field.getFieldPath(),field.getAfterValue())!=null) throw invalid();
        if(!expected.equals(actual)) throw invalid();
    }
    private static IllegalStateException invalid(){return new IllegalStateException("Invalid acknowledgment evidence");}
}
