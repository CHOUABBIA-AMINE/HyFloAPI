/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : MonitoringOperationAuditService
 * @CreatedOn   : 12-20-2026
 * @UpdatedOn   : 12-20-2026
 *
 * @Type        : Class
 * @Layer       : Application Service
 * @Module      : Modules / Coordination / Audit
 * @Package     : dz.sh.hyflo.modules.coordination.audit.application.service
 *
 * @Description : Records atomic monitoring operation evidence.
 */

package dz.sh.hyflo.modules.coordination.audit.application.service;

import dz.sh.hyflo.modules.coordination.audit.domain.model.AuditEvent;
import dz.sh.hyflo.modules.coordination.audit.domain.model.AuditFieldChange;
import dz.sh.hyflo.modules.coordination.audit.infrastructure.persistence.repository.AuditEventRepository;
import dz.sh.hyflo.modules.coordination.audit.infrastructure.persistence.repository.AuditFieldChangeRepository;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(propagation = Propagation.MANDATORY)
public class MonitoringOperationAuditService {
    private final AuditEventRepository events;
    private final AuditFieldChangeRepository changes;
    private final jakarta.persistence.EntityManager persistence;
    public MonitoringOperationAuditService(AuditEventRepository events, AuditFieldChangeRepository changes,
            jakarta.persistence.EntityManager persistence) {
        this.events = events;
        this.changes = changes;
        this.persistence = persistence;
    }
    public void record(String action, String target, long targetId, long company, long system, long actor,
            String name, String reason, Instant time, String correlation, Map<String, String> evidence) {
        var event = events.save(new AuditEvent("monitoring", action, name, "monitoring", target, targetId,
                "SUCCESS", time, correlation, actor));
        var fields = new LinkedHashMap<String, String>();
        fields.put("companyId", Long.toString(company));
        fields.put("pipelineSystemId", Long.toString(system));
        fields.put("reason", reason);
        fields.putAll(evidence);
        changes.saveAll(fields.entrySet().stream().map(field ->
                new AuditFieldChange(field.getKey(), null, field.getValue(), false, event)).toList());
    }

    /** Verify the retained successful operation, including its original reason, before returning a replay. */
    public void verifyReplay(long company,long system,long evaluationId,String correlation,String reason,Map<String,String> evidence) {
        var found=persistence.createQuery("""
                select e from AuditEvent e where e.sourceModule='monitoring' and e.actionCode='threshold.evaluate'
                  and e.targetModule='monitoring' and e.targetType='MonitoringEvaluation' and e.targetId=:id
                """,AuditEvent.class).setParameter("id",evaluationId).setMaxResults(2).getResultList();
        if (found.size()!=1) throw new IllegalStateException("Missing or ambiguous audit evidence");
        var event=found.getFirst();
        if (!"SUCCESS".equals(event.getOutcome()) || !correlation.equals(event.getCorrelationId())
                || event.getActorId()==null || event.getActorId()<=0) throw new IllegalStateException("Invalid audit evidence");
        var expected=new LinkedHashMap<String,String>();
        expected.put("companyId",Long.toString(company));
        expected.put("pipelineSystemId",Long.toString(system));
        expected.put("reason",reason);
        expected.putAll(evidence);
        var retained=persistence.createQuery("select c from AuditFieldChange c where c.auditEvent.id=:id",AuditFieldChange.class)
                .setParameter("id",event.getId()).setMaxResults(expected.size()+1).getResultList();
        var actual=new LinkedHashMap<String,String>();
        for (var field:retained) {
            if (field.isMasked() || field.getBeforeValue()!=null || field.getAfterValue()==null
                    || actual.putIfAbsent(field.getFieldPath(),field.getAfterValue())!=null)
                throw new IllegalStateException("Invalid audit evidence");
        }
        if (!expected.equals(actual)) throw new IllegalStateException("Conflicting audit evidence");
    }
}
