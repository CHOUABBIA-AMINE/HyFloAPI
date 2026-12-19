/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : TelemetryOperationAuditService
 * @CreatedOn   : 12-19-2026
 * @UpdatedOn   : 12-19-2026
 *
 * @Type        : Class
 * @Layer       : Application Service
 * @Module      : Modules / Coordination / Audit
 * @Package     : dz.sh.hyflo.modules.coordination.audit.application.service
 *
 * @Description : Records atomic telemetry operation evidence.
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
public class TelemetryOperationAuditService {
    private final AuditEventRepository events;
    private final AuditFieldChangeRepository changes;
    public TelemetryOperationAuditService(AuditEventRepository events, AuditFieldChangeRepository changes) {
        this.events = events;
        this.changes = changes;
    }
    public void record(String action, String target, long targetId, long company, long system, long actor,
            String name, String reason, Instant time, String correlation, Map<String, String> evidence) {
        var event = events.save(new AuditEvent("telemetry", action, name, "telemetry", target, targetId,
                "SUCCESS", time, correlation, actor));
        var fields = new LinkedHashMap<String, String>();
        fields.put("companyId", Long.toString(company));
        fields.put("pipelineSystemId", Long.toString(system));
        fields.put("reason", reason);
        fields.putAll(evidence);
        changes.saveAll(fields.entrySet().stream().map(field ->
                new AuditFieldChange(field.getKey(), null, field.getValue(), false, event)).toList());
    }
}
