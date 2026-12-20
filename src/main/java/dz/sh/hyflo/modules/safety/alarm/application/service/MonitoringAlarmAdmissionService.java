/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : MonitoringAlarmAdmissionService
 * @CreatedOn   : 12-20-2026
 * @UpdatedOn   : 12-20-2026
 *
 * @Type        : Class
 * @Layer       : Application Service
 * @Module      : Modules / Safety / Alarm
 * @Package     : dz.sh.hyflo.modules.safety.alarm.application.service
 *
 * @Description : Admits a scoped threshold breach and its first lifecycle event.
 */

package dz.sh.hyflo.modules.safety.alarm.application.service;

import dz.sh.hyflo.modules.foundation.identity.application.service.MonitoringAuthorizationService;
import dz.sh.hyflo.modules.foundation.identity.application.service.CapabilityManifest;
import dz.sh.hyflo.modules.foundation.identity.application.service.SessionAuthenticationService.CurrentIdentity;
import dz.sh.hyflo.modules.engineering.topology.application.service.TopologyOperatingScopeService;
import dz.sh.hyflo.modules.safety.alarm.domain.model.Alarm;
import dz.sh.hyflo.modules.safety.alarm.domain.model.AlarmClassification;
import dz.sh.hyflo.modules.safety.alarm.domain.model.AlarmLifecycleEvent;
import dz.sh.hyflo.modules.safety.alarm.infrastructure.persistence.repository.*;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(propagation = Propagation.MANDATORY)
public class MonitoringAlarmAdmissionService {
    private final MonitoringAuthorizationService authority;
    private final TopologyOperatingScopeService topology;
    private final AlarmRepository alarms;
    private final AlarmClassificationRepository classifications;
    private final AlarmLifecycleEventRepository lifecycle;

    public record Breach(long companyId,long systemId,long candidateId,long evaluationId,long thresholdId,
            long trustedReadingId,Instant evaluatedAt,Instant observedAt,String outcome,String severityCode,
            String correlationId) {
        public String eventKey() { return "R10.T" + thresholdId + ".R" + trustedReadingId; }
    }
    public record Receipt(long alarmId,long raisedEventId,Instant raisedAt) {}
    private record Classification(AlarmClassification type,AlarmClassification severity,AlarmClassification status) {}
    private static IllegalStateException conflict() { return new IllegalStateException("Invalid alarm admission evidence"); }

    private AlarmClassification active(String scope,String code,boolean lock) {
        var row = (lock ? classifications.lockCode(scope,code) : classifications.findByScopeCodeAndCode(scope,code))
                .filter(c -> c.isActive() && scope.equals(c.getScopeCode()) && code.equals(c.getCode()));
        return row.orElseThrow(MonitoringAlarmAdmissionService::conflict);
    }
    private Classification required(String severity,boolean lock) {
        return new Classification(active("TYPE","THRESHOLD_BREACH",lock),
                active("SEVERITY",severity,lock),active("STATUS","RAISED",lock));
    }
    @Transactional(readOnly = true,propagation = Propagation.MANDATORY)
    public void requireReadConfiguration() {
        active("TYPE","THRESHOLD_BREACH",false);
        active("STATUS","RAISED",false);
    }
    @Transactional(readOnly = true,propagation = Propagation.MANDATORY)
    public boolean availableSeverity(String severity) {
        return classifications.findByScopeCodeAndCode("SEVERITY",severity)
                .filter(c -> c.isActive() && "SEVERITY".equals(c.getScopeCode()) && severity.equals(c.getCode())).isPresent();
    }
    public void requireConfiguration(String severity) { required(severity,true); }

    private MonitoringAuthorizationService.Actor authorize(CurrentIdentity principal,Breach breach) {
        if (breach == null || breach.companyId()<=0 || breach.systemId()<=0 || breach.candidateId()<=0
                || breach.evaluationId()<=0 || breach.thresholdId()<=0 || breach.trustedReadingId()<=0
                || breach.evaluatedAt()==null || breach.observedAt()==null || breach.observedAt().isAfter(breach.evaluatedAt())
                || !java.util.Set.of("BELOW_LIMIT","ABOVE_LIMIT").contains(breach.outcome())
                || breach.severityCode()==null || breach.correlationId()==null) throw conflict();
        var actor = authority.write(principal,breach.companyId(),breach.systemId(),CapabilityManifest.MONITORING_EVALUATE);
        var day=LocalDate.now(ZoneOffset.UTC);
        topology.lockTelemetrySystem(breach.companyId(),breach.systemId());
        actor=authority.write(principal,breach.companyId(),breach.systemId(),CapabilityManifest.MONITORING_EVALUATE);
        if (!day.equals(LocalDate.now(ZoneOffset.UTC))) throw conflict();
        return actor;
    }
    public Receipt raise(CurrentIdentity principal,Breach breach) {
        var actor=authorize(principal,breach);
        var catalog=required(breach.severityCode(),true);
        if (alarms.findBySourceKindAndSourceEventKey("MONITORING",breach.eventKey()).isPresent()) throw conflict();
        var alarm=alarms.save(new Alarm(breach.eventKey(),"Threshold breach",breach.outcome(),"MONITORING",
                breach.eventKey(),breach.evaluatedAt(),breach.observedAt(),breach.correlationId(),breach.companyId(),
                breach.candidateId(),null,null,null,null,catalog.type(),catalog.severity()));
        var event=lifecycle.save(new AlarmLifecycleEvent(1,"RAISED",breach.evaluatedAt(),breach.outcome(),
                actor.id(),catalog.status(),alarm));
        return new Receipt(alarm.getId(),event.getId(),alarm.getRaisedAt());
    }
    public Receipt retained(CurrentIdentity principal,Breach breach) {
        authorize(principal,breach);
        var alarm=alarms.findBySourceKindAndSourceEventKey("MONITORING",breach.eventKey())
                .orElseThrow(MonitoringAlarmAdmissionService::conflict);
        if (!Objects.equals(alarm.getOwnerOrganizationUnitId(),breach.companyId())
                || !Objects.equals(alarm.getMonitoringAlertCandidateId(),breach.candidateId())
                || !"MONITORING".equals(alarm.getSourceKind()) || !breach.eventKey().equals(alarm.getSourceEventKey())
                || !breach.eventKey().equals(alarm.getAlarmNumber()) || alarm.getLeakCandidateId()!=null
                || alarm.getSubjectId()!=null || alarm.getSubjectTypeCode()!=null || alarm.getTopologyRevisionId()!=null
                || !breach.correlationId().equals(alarm.getCorrelationId()) || !breach.evaluatedAt().equals(alarm.getRaisedAt())
                || !breach.observedAt().equals(alarm.getFirstDetectedAt())
                || !"TYPE".equals(alarm.getTypeAlarmClassification().getScopeCode())
                || !"THRESHOLD_BREACH".equals(alarm.getTypeAlarmClassification().getCode())
                || !"SEVERITY".equals(alarm.getSeverityAlarmClassification().getScopeCode())
                || !breach.severityCode().equals(alarm.getSeverityAlarmClassification().getCode())) throw conflict();
        var event=lifecycle.findByAlarmIdAndSequence(alarm.getId(),1).orElseThrow(MonitoringAlarmAdmissionService::conflict);
        if (!"RAISED".equals(event.getEventKind()) || event.getActorId()==null
                || !breach.evaluatedAt().equals(event.getOccurredAt())
                || !"STATUS".equals(event.getResultingStatusAlarmClassification().getScopeCode())
                || !"RAISED".equals(event.getResultingStatusAlarmClassification().getCode())) throw conflict();
        return new Receipt(alarm.getId(),event.getId(),alarm.getRaisedAt());
    }
}
