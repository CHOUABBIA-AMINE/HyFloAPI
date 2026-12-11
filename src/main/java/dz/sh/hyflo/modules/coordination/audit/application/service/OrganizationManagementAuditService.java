/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : OrganizationManagementAuditService
 * @CreatedOn   : 12-11-2026
 * @UpdatedOn   : 12-11-2026
 *
 * @Type        : Class
 * @Layer       : Application Service
 * @Module      : Modules / Coordination / Audit
 * @Package     : dz.sh.hyflo.modules.coordination.audit.application.service
 *
 * @Description : Records Organization commands and first manager appointments atomically.
 */

package dz.sh.hyflo.modules.coordination.audit.application.service;

import dz.sh.hyflo.modules.coordination.audit.domain.model.AuditEvent;
import dz.sh.hyflo.modules.coordination.audit.domain.model.AuditFieldChange;
import dz.sh.hyflo.modules.coordination.audit.infrastructure.persistence.repository.AuditEventRepository;
import dz.sh.hyflo.modules.coordination.audit.infrastructure.persistence.repository.AuditFieldChangeRepository;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(propagation = Propagation.MANDATORY)
public class OrganizationManagementAuditService {
    private static final long GLOBAL_MARKER = 1L;
    private final AuditEventRepository events;
    private final AuditFieldChangeRepository changes;

    public record Change(String field, String before, String after, boolean masked) {
        public static Change value(String field, Object before, Object after) {
            return new Change(field, before == null ? null : before.toString(), after == null ? null : after.toString(), false);
        }

        public static Change privateField(String field) {
            return new Change(field, null, null, true);
        }
    }

    public boolean appointed(Long company) {
        return events.existsBySourceModuleAndActionCodeAndTargetModuleAndTargetTypeAndTargetId(
                "identity", appointmentAction(company), "identity", appointmentType(company), company == null ? GLOBAL_MARKER : company);
    }

    public void appoint(Long company, long actor, String name, long user, long role, long grant, String reason, String correlation) {
        record("identity", appointmentAction(company), appointmentType(company), company == null ? GLOBAL_MARKER : company,
                company, actor, name, reason, correlation,
                List.of(Change.value("userId", null, user), Change.value("roleId", null, role), Change.value("grantId", null, grant)));
    }

    private static String appointmentAction(Long company) {
        return company == null ? "position-manager.initialize" : "organization-manager.initialize";
    }

    private static String appointmentType(Long company) {
        return company == null ? "PlatformPositionManagerAppointment" : "CompanyOrganizationManagerAppointment";
    }

    public void management(String action, String target, long targetId, Long company, long actor, String name,
            String reason, String correlation, List<Change> fields) {
        record("organization", action, target, targetId, company, actor, name, reason, correlation, fields);
    }

    private void record(String owner, String action, String target, long targetId, Long company, long actor, String name,
            String reason, String correlation, List<Change> fields) {
        var event = events.save(new AuditEvent(owner, action, name, owner, target, targetId, "SUCCESS", Instant.now(), correlation, actor));
        var deltas = new ArrayList<AuditFieldChange>();
        deltas.add(new AuditFieldChange("reason", null, reason, false, event));
        if (company != null) deltas.add(new AuditFieldChange("companyId", null, company.toString(), false, event));
        for (var field : fields) {
            deltas.add(new AuditFieldChange(field.field(), field.before(), field.after(), field.masked(), event));
        }
        changes.saveAll(deltas);
    }
}
