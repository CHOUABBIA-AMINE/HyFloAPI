/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : AlarmReaderAppointmentAuditService
 * @CreatedOn   : 12-10-2026
 * @UpdatedOn   : 12-10-2026
 *
 * @Type        : Class
 * @Layer       : Application Service
 * @Module      : Modules / Coordination / Audit
 * @Package     : dz.sh.hyflo.modules.coordination.audit.application.service
 *
 * @Description : Persists the company alarm-reader appointment marker and its evidence.
 */

package dz.sh.hyflo.modules.coordination.audit.application.service;

import dz.sh.hyflo.modules.coordination.audit.domain.model.AuditEvent;
import dz.sh.hyflo.modules.coordination.audit.domain.model.AuditFieldChange;
import dz.sh.hyflo.modules.coordination.audit.infrastructure.persistence.repository.AuditEventRepository;
import dz.sh.hyflo.modules.coordination.audit.infrastructure.persistence.repository.AuditFieldChangeRepository;
import java.time.Instant;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(propagation = Propagation.MANDATORY)
public class AlarmReaderAppointmentAuditService {
    private static final String MODULE = "identity";
    private static final String ACTION = "alarm-reader.initialize";
    private static final String TARGET = "CompanyAlarmReaderAppointment";
    private final AuditEventRepository events;
    private final AuditFieldChangeRepository changes;

    public AlarmReaderAppointmentAuditService(AuditEventRepository events, AuditFieldChangeRepository changes) {
        this.events = events;
        this.changes = changes;
    }

    public boolean exists(long companyId) {
        return events.existsBySourceModuleAndActionCodeAndTargetModuleAndTargetTypeAndTargetId(
                MODULE, ACTION, MODULE, TARGET, companyId);
    }

    public void record(long companyId, long actorId, String actorName, long userId, long roleId, long grantId,
            String reason, Instant occurredAt, String correlationId) {
        var event = events.save(new AuditEvent(MODULE, ACTION, actorName, MODULE, TARGET, companyId,
                "SUCCESS", occurredAt, correlationId, actorId));
        var fields = Map.of("companyId", Long.toString(companyId), "userId", Long.toString(userId),
                "roleId", Long.toString(roleId), "grantId", Long.toString(grantId), "reason", reason);
        changes.saveAll(fields.entrySet().stream()
                .map(field -> new AuditFieldChange(field.getKey(), null, field.getValue(), false, event)).toList());
    }
}
