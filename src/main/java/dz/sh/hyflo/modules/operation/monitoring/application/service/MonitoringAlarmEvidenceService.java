/**
 * @Project : HyFloAPI
 * @Product : Hydrocarbon Flow Management Platform
 * @Author : OpenAI Codex
 * @Owner : SONATRACH / TRC : Digitalization Initiative
 * @Name : MonitoringAlarmEvidenceService
 * @CreatedOn : 12-20-2026
 * @UpdatedOn : 12-20-2026
 *
 * @Type        : Class
 * @Layer       : Service
 * @Module      : Modules / Operation / Monitoring
 * @Package     : dz.sh.hyflo.modules.operation.monitoring.application.service
 *
 * @Description : R11 monitoring alarm evidence service contract.
 */

package dz.sh.hyflo.modules.operation.monitoring.application.service;
import dz.sh.hyflo.modules.foundation.identity.application.service.PersonalAlarmAuthorizationService;
import dz.sh.hyflo.modules.foundation.identity.application.service.SessionAuthenticationService.CurrentIdentity;
import dz.sh.hyflo.modules.operation.monitoring.domain.model.MonitoringAlertCandidate;
import dz.sh.hyflo.modules.operation.monitoring.infrastructure.persistence.repository.MonitoringAlertCandidateRepository;
import dz.sh.hyflo.modules.operation.telemetry.application.service.TelemetryQualificationService;
import dz.sh.hyflo.modules.safety.alarm.application.service.MonitoringAlarmEvidence;
import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly=true,propagation=Propagation.MANDATORY)
public class MonitoringAlarmEvidenceService implements MonitoringAlarmEvidence {
    private final PersonalAlarmAuthorizationService authority;
    private final MonitoringAlertCandidateRepository candidates;
    private final TelemetryQualificationService telemetry;
    public List<Source> page(CurrentIdentity principal,long company,long system,long after,int limit) {
        authority.read(principal,company,system);
        if(after<0 || limit<1 || limit>51) throw new IllegalArgumentException("Invalid candidate page");
        return candidates.scopedAlarmCandidates(company,system,after,PageRequest.ofSize(limit)).stream()
                .map(c->source(principal,company,system,c)).toList();
    }
    public Optional<Source> selected(CurrentIdentity principal,long company,long system,long candidate) {
        authority.read(principal,company,system);
        return candidates.scopedAlarmCandidate(company,system,candidate).map(c->source(principal,company,system,c));
    }
    private Source source(CurrentIdentity principal,long company,long system,MonitoringAlertCandidate c) {
        var e=c.getMonitoringEvaluation();
        var t=e.getMonitoringThreshold();
        var r=t.getMonitoringRule();
        if(r.getTelemetryPointId()==null || r.getTelemetryPointBindingId()==null || r.getMeasurementMetricId()==null
                || e.getTrustedTelemetryReadingId()==null || e.getMeasurementUnitId()==null || e.getActualValue()==null
                || e.getPlanRevisionId()!=null || c.getPlanActualDeviation()!=null || c.getExpiresAt()!=null
                || !Objects.equals(r.getOwnerCompanyId(),company) || !Objects.equals(r.getTargetId(),system)
                || !"PIPELINE_SYSTEM".equals(r.getTargetTypeCode()) || t.getRevisionNumber()<1
                || t.getValidTo()==null || e.getObservedAt()==null || e.getEvaluatedAt()==null
                || e.getObservedAt().isBefore(t.getValidFrom()) || !e.getObservedAt().isBefore(t.getValidTo())
                || e.getEvaluatedAt().isBefore(e.getObservedAt()) || !e.getEvaluatedAt().equals(c.getCreatedAt())
                || !Objects.equals(e.getMeasurementUnitId(),t.getMeasurementUnitId())
                || e.getPressureBasis()==null || !e.getPressureBasis().equals(t.getPressureBasis())
                || e.getVolumeBasis()!=null || t.getVolumeBasis()!=null || e.getReferenceTemperatureK()!=null
                || t.getReferenceTemperatureK()!=null || e.getReferencePressureBarAbsolute()!=null || t.getReferencePressureBarAbsolute()!=null
                || e.getCorrelationId()==null || !Objects.equals(c.getMonitoringSeverity().getCode(),t.getMonitoringSeverity().getCode())) throw invalid();
        var reading=telemetry.retainedAlarmReading(principal,company,system,r.getTelemetryPointId(),r.getTelemetryPointBindingId(),r.getMeasurementMetricId(),e.getTrustedTelemetryReadingId());
        if(!reading.observedAt().equals(e.getObservedAt()) || reading.value().compareTo(e.getActualValue())!=0
                || reading.unitId()!=e.getMeasurementUnitId() || !reading.basis().equals(e.getPressureBasis())) throw invalid();
        var key="R10.T"+t.getId()+".R"+e.getTrustedTelemetryReadingId();
        var tolerance=t.getTolerance()==null?BigDecimal.ZERO:t.getTolerance();
        if(tolerance.signum()<0 || (t.getLowValue()==null && t.getHighValue()==null)
                || (t.getLowValue()!=null && t.getHighValue()!=null && t.getLowValue().compareTo(t.getHighValue())>0)) throw invalid();
        String outcome=t.getLowValue()!=null && e.getActualValue().compareTo(t.getLowValue().subtract(tolerance))<0?"BELOW_LIMIT":
                t.getHighValue()!=null && e.getActualValue().compareTo(t.getHighValue().add(tolerance))>0?"ABOVE_LIMIT":"IN_RANGE";
        if(!key.equals(c.getCandidateCode()) || "IN_RANGE".equals(outcome) || !outcome.equals(e.getMonitoringOutcome().getCode())
                || !outcome.equals(c.getSummary())) throw invalid();
        return new Source(c.getId(),e.getId(),r.getId(),t.getId(),t.getRevisionNumber(),e.getTrustedTelemetryReadingId(),
                reading.rawId(),reading.assessmentId(),r.getTelemetryPointId(),r.getTelemetryPointBindingId(),reading.unitId(),
                reading.value(),t.getLowValue(),t.getHighValue(),t.getTolerance(),reading.basis(),e.getObservedAt(),e.getEvaluatedAt(),
                outcome,c.getMonitoringSeverity().getCode(),key,e.getCorrelationId());
    }
    private static IllegalStateException invalid(){return new IllegalStateException("Invalid retained monitoring evidence");}
}
