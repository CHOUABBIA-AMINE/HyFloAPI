/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : MapConfigurationAuditService
 * @CreatedOn   : 12-10-2026
 * @UpdatedOn   : 12-16-2026
 *
 * @Type        : Class
 * @Layer       : Application Service
 * @Module      : Modules / Coordination / Audit
 * @Package     : dz.sh.hyflo.modules.coordination.audit.application.service
 *
 * @Description : Records approved map configuration changes in the owning transaction.
 */

package dz.sh.hyflo.modules.coordination.audit.application.service;

import dz.sh.hyflo.modules.coordination.audit.domain.model.AuditEvent;
import dz.sh.hyflo.modules.coordination.audit.domain.model.AuditFieldChange;
import dz.sh.hyflo.modules.coordination.audit.infrastructure.persistence.repository.AuditEventRepository;
import dz.sh.hyflo.modules.coordination.audit.infrastructure.persistence.repository.AuditFieldChangeRepository;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Map;
import java.util.Objects;
import java.util.TreeSet;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MapConfigurationAuditService {
    private static final String APPOINTMENT_SOURCE = "identity";
    private static final String APPOINTMENT_ACTION = "map-curator.initialize";
    private final AuditEventRepository events;
    private final AuditFieldChangeRepository fieldChanges;

    public MapConfigurationAuditService(AuditEventRepository events, AuditFieldChangeRepository fieldChanges) {
        this.events = events;
        this.fieldChanges = fieldChanges;
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public void record(long actorId, String username, Operation operation, long targetId,
            Map<String, String> before, Map<String, String> after) {
        recordDeltas(actorId, username, operation.owner, operation.action, operation.targetType,
                targetId, UUID.randomUUID().toString(), before, after);
    }

    @Transactional(propagation = Propagation.MANDATORY, readOnly = true)
    public boolean firstAppointmentRecorded() {
        return events.existsBySourceModuleAndActionCode(APPOINTMENT_SOURCE, APPOINTMENT_ACTION);
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public void recordFirstAppointment(long actorId, String username, long grantId,
            long targetUserId, long roleId, String reason, String correlationId) {
        recordDeltas(actorId, username, APPOINTMENT_SOURCE, APPOINTMENT_ACTION, "PlatformRoleGrant",
                grantId, correlationId, Map.of(),
                Map.of("userId", Long.toString(targetUserId), "roleId", Long.toString(roleId), "reason", reason));
    }

    private void recordDeltas(long actorId, String username, String owner, String action, String targetType,
            long targetId, String correlationId, Map<String, String> before, Map<String, String> after) {
        var event = events.save(new AuditEvent(owner, action, username, owner, targetType,
                targetId, "SUCCESS", Instant.now(), correlationId, actorId));
        var fields = new TreeSet<>(before.keySet());
        fields.addAll(after.keySet());
        var deltas = new ArrayList<AuditFieldChange>();
        for (String field : fields) {
            String previous = before.get(field);
            String next = after.get(field);
            if (!Objects.equals(previous, next)) {
                deltas.add(new AuditFieldChange(field, previous, next, false, event));
            }
        }
        if (!deltas.isEmpty()) fieldChanges.saveAll(deltas);
    }

    public enum Operation {
        SYMBOL_CREATED("assets", "GraphicalSymbol", "graphical-symbol.create"),
        SYMBOL_AMENDED("assets", "GraphicalSymbol", "graphical-symbol.amend"),
        SYMBOL_RETIRED("assets", "GraphicalSymbol", "graphical-symbol.retire"),
        TYPE_CREATED("assets", "FacilityType", "facility-type.create"),
        TYPE_SYMBOL_ASSIGNED("assets", "FacilityType", "facility-type.symbol-assign"),
        TYPE_SYMBOL_CLEARED("assets", "FacilityType", "facility-type.symbol-clear"),
        CATEGORY_CREATED("assets", "FacilityCategory", "facility-category.create"),
        TYPE_CLASSIFIED("assets", "FacilityType", "facility-type.classify"),
        TYPE_UNCLASSIFIED("assets", "FacilityType", "facility-type.unclassify"),
        PLACE_CREATED("reference", "GeographicMapPoint", "map-place.create"),
        PLACE_AMENDED("reference", "GeographicMapPoint", "map-place.amend"),
        PLACE_PUBLISHED("reference", "GeographicMapPoint", "map-place.publish"),
        PLACE_WITHDRAWN("reference", "GeographicMapPoint", "map-place.withdraw");

        private final String owner;
        private final String targetType;
        private final String action;

        Operation(String owner, String targetType, String action) {
            this.owner = owner;
            this.targetType = targetType;
            this.action = action;
        }
    }
}
