/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : ThresholdMonitoringService
 * @CreatedOn   : 12-20-2026
 * @UpdatedOn   : 12-20-2026
 *
 * @Type        : Class
 * @Layer       : Application Service
 * @Module      : Modules / Operation / Monitoring
 * @Package     : dz.sh.hyflo.modules.operation.monitoring.application.service
 *
 * @Description : Configures and evaluates scoped immutable pressure thresholds.
 */

package dz.sh.hyflo.modules.operation.monitoring.application.service;

import static dz.sh.hyflo.modules.foundation.identity.application.service.CapabilityManifest.MONITORING_CONFIGURE;
import static dz.sh.hyflo.modules.foundation.identity.application.service.CapabilityManifest.MONITORING_EVALUATE;
import dz.sh.hyflo.modules.foundation.identity.application.service.MonitoringAuthorizationService;
import dz.sh.hyflo.modules.foundation.identity.application.service.SessionAuthenticationService.CurrentIdentity;
import dz.sh.hyflo.modules.coordination.audit.application.service.MonitoringOperationAuditService;
import dz.sh.hyflo.modules.engineering.topology.application.service.TopologyOperatingScopeService;
import dz.sh.hyflo.modules.operation.telemetry.application.service.TelemetryQualificationService;
import dz.sh.hyflo.modules.operation.telemetry.application.service.TelemetryQualificationService.QualifiedReading;
import dz.sh.hyflo.modules.operation.monitoring.domain.model.*;
import dz.sh.hyflo.modules.operation.monitoring.infrastructure.persistence.repository.*;
import dz.sh.hyflo.modules.safety.alarm.application.service.MonitoringAlarmAdmissionService;
import dz.sh.hyflo.modules.safety.alarm.application.service.MonitoringAlarmAdmissionService.Breach;
import dz.sh.hyflo.modules.safety.alarm.application.service.MonitoringAlarmAdmissionService.Receipt;
import jakarta.persistence.EntityManager;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.function.Function;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(isolation = Isolation.READ_COMMITTED)
public class ThresholdMonitoringService {
    private static final PageRequest ONE=PageRequest.ofSize(1), TWO=PageRequest.ofSize(2), WINDOW=PageRequest.ofSize(51);
    private static final List<String> OUTCOMES=List.of("IN_RANGE","BELOW_LIMIT","ABOVE_LIMIT");
    private final MonitoringAuthorizationService authority;
    private final TopologyOperatingScopeService topology;
    private final TelemetryQualificationService telemetry;
    private final MonitoringAlarmAdmissionService alarm;
    private final MonitoringOperationAuditService audit;
    private final MonitoringRuleRepository rules;
    private final MonitoringThresholdRepository thresholds;
    private final MonitoringEvaluationRepository evaluations;
    private final MonitoringAlertCandidateRepository candidates;
    private final MonitoringSeverityRepository severities;
    private final MonitoringOutcomeRepository outcomes;
    private final EntityManager persistence;

    public record Scope(CurrentIdentity principal,long company,long system) {}
    public record ThresholdCommand(long unitId,BigDecimal lowValue,BigDecimal highValue,BigDecimal tolerance,
            String pressureBasis,long severityId,Instant validFrom,Instant validTo,String reason) {}
    public record RuleCommand(String code,String nameAr,String nameFr,String nameEn,long pointId,long bindingId,long metricId,
            ThresholdCommand threshold) {}
    public record EvaluationCommand(long rawReadingId,long trustedReadingId,String reason) {}
    public record RuleView(String id,String companyId,String pipelineSystemId,String code,String label,boolean active,
            String pointId,String bindingId,String metricId) {}
    public record ThresholdView(String id,String ruleId,String companyId,String pipelineSystemId,int revisionNumber,
            String unitId,String lowValue,String highValue,String tolerance,String pressureBasis,String severityId,
            String severityCode,Instant validFrom,Instant validTo) {}
    public record ConfiguredRule(RuleView rule,ThresholdView threshold) {}
    public record CatalogView(String id,String code,String label) {}
    public record EvaluationView(String id,String companyId,String pipelineSystemId,String ruleId,String thresholdId,
            int revisionNumber,String rawReadingId,String trustedReadingId,String assessmentId,Instant observedAt,
            Instant evaluatedAt,String numericValue,String unitId,String pressureBasis,String outcomeCode,
            String candidateId,String alarmId,String raisedEventId,Instant raisedAt) {}
    public record Page<T>(List<T> items,String nextAfterId) {}
    public record Mutation<T>(T value,boolean replay) {}
    private record Write(MonitoringAuthorizationService.Actor actor,LocalDate day) {}

    private static Instant now() { return Instant.now().truncatedTo(ChronoUnit.MICROS); }
    private static LocalDate day() { return LocalDate.now(ZoneOffset.UTC); }
    private static AccessDeniedException denied() { return new AccessDeniedException("Access denied"); }
    private static IllegalStateException conflict() { return new IllegalStateException("Conflicting monitoring evidence"); }
    private static String id(Long id) { return id==null?null:id.toString(); }
    private static String decimal(BigDecimal v) { return v==null?null:v.stripTrailingZeros().toPlainString(); }
    private static String reason(String value) {
        if (value==null || value.isBlank() || value.length()>255) throw new IllegalArgumentException("Invalid reason");
        return value.strip();
    }
    private static String label(String language,String ar,String fr,String en,String code) {
        if (!Set.of("en","fr","ar").contains(language)) throw new IllegalArgumentException("Invalid language");
        String requested=switch(language){case "ar" -> ar;case "fr" -> fr;default -> en;};
        for (String value:new String[]{requested,en,fr,ar,code}) if (value!=null&&!value.isBlank()) return value;
        throw conflict();
    }
    private Write begin(Scope scope,String capability) {
        var actor=authority.write(scope.principal(),scope.company(),scope.system(),capability);
        var date=day();
        topology.lockTelemetrySystem(scope.company(),scope.system());
        actor=authority.write(scope.principal(),scope.company(),scope.system(),capability);
        if (!date.equals(day())) throw denied();
        return new Write(actor,date);
    }
    private void finish(Scope scope,String capability,Write write) {
        if (!write.day().equals(day())) throw denied();
        topology.lockTelemetrySystem(scope.company(),scope.system());
        authority.write(scope.principal(),scope.company(),scope.system(),capability);
        persistence.flush();
        authority.write(scope.principal(),scope.company(),scope.system(),capability);
        if (!write.day().equals(day())) throw denied();
    }
    private void record(Scope scope,Write write,String action,String target,long key,String why,String correlation,Map<String,String> fields) {
        audit.record(action,target,key,scope.company(),scope.system(),write.actor().id(),write.actor().name(),why,now(),correlation,fields);
    }
    private MonitoringRule locked(Scope scope,long rule) {
        var row=rules.lockScoped(rule,scope.company(),scope.system()).orElseThrow(ThresholdMonitoringService::denied);
        if (!row.isActive() || row.getTelemetryPointId()==null || row.getMeasurementMetricId()==null
                || row.getMetricCode()!=null) throw conflict();
        return row;
    }
    private static void validate(ThresholdCommand cmd) {
        reason(cmd.reason());
        if (cmd.validFrom()==null || cmd.validTo()==null || !cmd.validTo().isAfter(cmd.validFrom())
                || !cmd.validFrom().equals(cmd.validFrom().truncatedTo(ChronoUnit.MICROS))
                || !cmd.validTo().equals(cmd.validTo().truncatedTo(ChronoUnit.MICROS))
                || cmd.validFrom().isBefore(now())
                || cmd.pressureBasis()==null || !Set.of("ABSOLUTE","GAUGE","DIFFERENTIAL").contains(cmd.pressureBasis())
                || cmd.lowValue()==null && cmd.highValue()==null
                || cmd.lowValue()!=null && cmd.highValue()!=null && cmd.lowValue().compareTo(cmd.highValue())>0
                || cmd.tolerance()!=null && cmd.tolerance().signum()<0 || cmd.severityId()<=0 || cmd.unitId()<=0)
            throw new IllegalArgumentException("Invalid threshold");
        for (var value:new BigDecimal[]{cmd.lowValue(),cmd.highValue(),cmd.tolerance()}) {
            if (value!=null && (value.stripTrailingZeros().scale()>9 || value.precision()-value.scale()>15))
                throw new IllegalArgumentException("Invalid decimal precision");
        }
    }
    private MonitoringOutcome outcome(String code,boolean lock) {
        var row=(lock?outcomes.lockCode(code):outcomes.findByCode(code)).orElseThrow(ThresholdMonitoringService::conflict);
        if (!row.isActive() || !code.equals(row.getCode())) throw conflict();
        return row;
    }
    private MonitoringSeverity severity(long id) {
        var row=severities.lockSelected(id).filter(MonitoringSeverity::isActive).orElseThrow(ThresholdMonitoringService::conflict);
        OUTCOMES.forEach(code -> outcome(code,true));
        alarm.requireConfiguration(row.getCode());
        return row;
    }
    private MonitoringThreshold makeThreshold(MonitoringRule rule,ThresholdCommand cmd,int revision,MonitoringSeverity severity) {
        return thresholds.save(new MonitoringThreshold(revision,cmd.lowValue(),cmd.highValue(),cmd.tolerance(),
                cmd.pressureBasis(),null,null,null,cmd.validFrom(),cmd.validTo(),cmd.unitId(),rule,severity));
    }
    private RuleView ruleView(Scope scope,MonitoringRule rule,String language) {
        return new RuleView(id(rule.getId()),id(scope.company()),id(scope.system()),rule.getCode(),
                label(language,rule.getNameAr(),rule.getNameFr(),rule.getNameEn(),rule.getCode()),rule.isActive(),
                id(rule.getTelemetryPointId()),id(rule.getTelemetryPointBindingId()),id(rule.getMeasurementMetricId()));
    }
    private ThresholdView thresholdView(Scope scope,MonitoringThreshold t) {
        return new ThresholdView(id(t.getId()),id(t.getMonitoringRule().getId()),id(scope.company()),id(scope.system()),
                t.getRevisionNumber(),id(t.getMeasurementUnitId()),decimal(t.getLowValue()),decimal(t.getHighValue()),
                decimal(t.getTolerance()),t.getPressureBasis(),id(t.getMonitoringSeverity().getId()),
                t.getMonitoringSeverity().getCode(),t.getValidFrom(),t.getValidTo());
    }
    private static <T> Page<T> page(List<T> rows,Function<T,String> key) {
        var items=List.copyOf(rows.subList(0,Math.min(50,rows.size())));
        return new Page<>(items,rows.size()>50?key.apply(items.getLast()):null);
    }

    public ConfiguredRule create(Scope scope,RuleCommand cmd,String language) {
        var write=begin(scope,MONITORING_CONFIGURE);
        var t=cmd.threshold();
        validate(t);
        var reference=telemetry.monitoringPoint(scope.principal(),scope.company(),scope.system(),cmd.pointId(),cmd.bindingId(),
                cmd.metricId(),t.unitId(),t.validFrom(),t.validTo());
        reference.requireNumeric(t.unitId(),t.pressureBasis(),null,null,null);
        var severity=severity(t.severityId());
        validate(t);
        var rule=rules.save(new MonitoringRule(cmd.code(),cmd.nameAr(),cmd.nameFr(),cmd.nameEn(),write.actor().id(),
                scope.company(),scope.system(),cmd.pointId(),cmd.bindingId(),reference.metric()));
        var threshold=makeThreshold(rule,t,1,severity);
        record(scope,write,"rule.create","MonitoringRule",rule.getId(),reason(t.reason()),UUID.randomUUID().toString(),
                Map.of("pointId",id(cmd.pointId()),"bindingId",id(cmd.bindingId()),"thresholdId",id(threshold.getId()),"revision","1"));
        finish(scope,MONITORING_CONFIGURE,write);
        return new ConfiguredRule(ruleView(scope,rule,language),thresholdView(scope,threshold));
    }
    public ThresholdView append(Scope scope,long ruleId,ThresholdCommand cmd) {
        var write=begin(scope,MONITORING_CONFIGURE);
        var rule=locked(scope,ruleId);
        validate(cmd);
        var history=thresholds.findByMonitoringRuleIdOrderByRevisionNumberDesc(ruleId,ONE);
        if (history.size()!=1) throw conflict();
        var last=history.getFirst();
        if (last.getValidTo()==null || cmd.validFrom().isBefore(last.getValidTo())) throw conflict();
        var reference=telemetry.monitoringPoint(scope.principal(),scope.company(),scope.system(),rule.getTelemetryPointId(),
                rule.getTelemetryPointBindingId(),rule.getMeasurementMetricId(),cmd.unitId(),cmd.validFrom(),cmd.validTo());
        reference.requireNumeric(cmd.unitId(),cmd.pressureBasis(),null,null,null);
        var severity=severity(cmd.severityId());
        validate(cmd);
        int revision=Math.addExact(last.getRevisionNumber(),1);
        var threshold=makeThreshold(rule,cmd,revision,severity);
        record(scope,write,"threshold.append","MonitoringThreshold",threshold.getId(),reason(cmd.reason()),UUID.randomUUID().toString(),
                Map.of("ruleId",id(ruleId),"revision",Integer.toString(revision)));
        finish(scope,MONITORING_CONFIGURE,write);
        return thresholdView(scope,threshold);
    }

    @Transactional(readOnly=true,isolation=Isolation.REPEATABLE_READ)
    public Page<RuleView> rules(Scope scope,long after,String language) {
        authority.read(scope.principal(),scope.company(),scope.system(),MONITORING_CONFIGURE);
        return page(rules.scoped(scope.company(),scope.system(),after,WINDOW).stream().map(r -> ruleView(scope,r,language)).toList(),RuleView::id);
    }
    @Transactional(readOnly=true,isolation=Isolation.REPEATABLE_READ)
    public Page<ThresholdView> thresholds(Scope scope,long ruleId,long after) {
        authority.read(scope.principal(),scope.company(),scope.system(),MONITORING_CONFIGURE);
        rules.findScoped(ruleId,scope.company(),scope.system()).orElseThrow(ThresholdMonitoringService::denied);
        return page(thresholds.findByMonitoringRuleIdAndIdGreaterThanOrderById(ruleId,after,WINDOW).stream()
                .map(t -> thresholdView(scope,t)).toList(),ThresholdView::id);
    }
    @Transactional(readOnly=true,isolation=Isolation.REPEATABLE_READ)
    public Page<CatalogView> lookups(Scope scope,String catalog,long after,String language) {
        authority.read(scope.principal(),scope.company(),scope.system(),MONITORING_CONFIGURE);
        if (!"severities".equals(catalog)) throw new IllegalArgumentException("Unsupported catalog");
        OUTCOMES.forEach(code -> outcome(code,false));
        alarm.requireReadConfiguration();
        var result=new ArrayList<CatalogView>();
        long cursor=after;
        for (int batch=0;batch<20;batch++) {
            var rows=severities.findByActiveTrueAndIdGreaterThanOrderById(cursor,WINDOW);
            for (var s:rows) {
                cursor=s.getId();
                if (alarm.availableSeverity(s.getCode()))
                    result.add(new CatalogView(id(s.getId()),s.getCode(),label(language,s.getNameAr(),s.getNameFr(),s.getNameEn(),s.getCode())));
                if (result.size()>50) return page(result,CatalogView::id);
            }
            if (rows.size()<WINDOW.getPageSize()) return page(result,CatalogView::id);
        }
        throw conflict();
    }

    private static String classify(MonitoringThreshold threshold,BigDecimal value) {
        BigDecimal tolerance=threshold.getTolerance()==null?BigDecimal.ZERO:threshold.getTolerance();
        if (threshold.getLowValue()!=null && value.compareTo(threshold.getLowValue().subtract(tolerance))<0) return "BELOW_LIMIT";
        if (threshold.getHighValue()!=null && value.compareTo(threshold.getHighValue().add(tolerance))>0) return "ABOVE_LIMIT";
        return "IN_RANGE";
    }
    private static boolean triggered(String outcome) { return !"IN_RANGE".equals(outcome); }
    private static String key(MonitoringThreshold threshold,QualifiedReading reading) {
        return "R10.T"+threshold.getId()+".R"+reading.trustedReadingId();
    }
    private Breach breach(Scope scope,MonitoringEvaluation evaluation,MonitoringAlertCandidate candidate,QualifiedReading reading) {
        return new Breach(scope.company(),scope.system(),candidate.getId(),evaluation.getId(),evaluation.getMonitoringThreshold().getId(),
                reading.trustedReadingId(),evaluation.getEvaluatedAt(),evaluation.getObservedAt(),evaluation.getMonitoringOutcome().getCode(),
                candidate.getMonitoringSeverity().getCode(),evaluation.getCorrelationId());
    }
    private static EvaluationView receipt(Scope scope,MonitoringRule rule,MonitoringEvaluation evaluation,QualifiedReading reading,
            MonitoringAlertCandidate candidate,Receipt raised) {
        return new EvaluationView(id(evaluation.getId()),id(scope.company()),id(scope.system()),id(rule.getId()),
                id(evaluation.getMonitoringThreshold().getId()),evaluation.getMonitoringThreshold().getRevisionNumber(),id(reading.rawReadingId()),
                id(reading.trustedReadingId()),id(reading.assessmentId()),evaluation.getObservedAt(),evaluation.getEvaluatedAt(),
                decimal(evaluation.getActualValue()),id(evaluation.getMeasurementUnitId()),evaluation.getPressureBasis(),
                evaluation.getMonitoringOutcome().getCode(),candidate==null?null:id(candidate.getId()),
                raised==null?null:id(raised.alarmId()),raised==null?null:id(raised.raisedEventId()),raised==null?null:raised.raisedAt());
    }

    private static Map<String,String> evaluationEvidence(long ruleId,MonitoringThreshold threshold,String result,
            QualifiedReading reading,MonitoringAlertCandidate candidate,Receipt raised) {
        var fields=new LinkedHashMap<String,String>();
        fields.put("ruleId",id(ruleId));fields.put("thresholdId",id(threshold.getId()));
        fields.put("revision",Integer.toString(threshold.getRevisionNumber()));fields.put("outcome",result);
        fields.put("rawReadingId",id(reading.rawReadingId()));fields.put("trustedReadingId",id(reading.trustedReadingId()));
        fields.put("assessmentId",id(reading.assessmentId()));
        if (candidate!=null) {fields.put("candidateId",id(candidate.getId()));fields.put("alarmId",id(raised.alarmId()));
            fields.put("raisedEventId",id(raised.raisedEventId()));}
        return fields;
    }

    public Mutation<EvaluationView> evaluate(Scope scope,long ruleId,EvaluationCommand command) {
        var write=begin(scope,MONITORING_EVALUATE);
        String why=reason(command.reason());
        var rule=locked(scope,ruleId);
        var reading=telemetry.monitoringReading(scope.principal(),scope.company(),scope.system(),rule.getTelemetryPointId(),
                rule.getTelemetryPointBindingId(),rule.getMeasurementMetricId(),command.rawReadingId(),command.trustedReadingId());
        var effective=thresholds.effective(ruleId,reading.observedAt(),TWO);
        if (effective.size()!=1) throw conflict();
        var threshold=effective.getFirst();
        if (threshold.getValidTo()==null || !Objects.equals(reading.unitId(),threshold.getMeasurementUnitId())
                || !Objects.equals(reading.pressureBasis(),threshold.getPressureBasis()) || threshold.getVolumeBasis()!=null
                || threshold.getReferenceTemperatureK()!=null || threshold.getReferencePressureBarAbsolute()!=null
                || threshold.getLowValue()==null && threshold.getHighValue()==null
                || threshold.getLowValue()!=null && threshold.getHighValue()!=null && threshold.getLowValue().compareTo(threshold.getHighValue())>0
                || threshold.getTolerance()!=null && threshold.getTolerance().signum()<0) throw conflict();
        var severity=severity(threshold.getMonitoringSeverity().getId());
        String result=classify(threshold,reading.numericValue());
        var outcome=outcome(result,true);
        var previous=evaluations.replay(ruleId,reading.trustedReadingId(),TWO);
        if (previous.size()>1) throw conflict();
        if (!previous.isEmpty()) {
            var e=previous.getFirst();
            if (!e.getMonitoringThreshold().getId().equals(threshold.getId()) || e.getActualValue().compareTo(reading.numericValue())!=0
                    || !e.getObservedAt().equals(reading.observedAt()) || !e.getMeasurementUnitId().equals(reading.unitId())
                    || !Objects.equals(e.getPressureBasis(),reading.pressureBasis()) || !result.equals(e.getMonitoringOutcome().getCode())
                    || e.getVolumeBasis()!=null || e.getReferenceTemperatureK()!=null || e.getReferencePressureBarAbsolute()!=null
                    || e.getEvaluatedAt().isBefore(reading.assessedAt())) throw conflict();
            var existing=candidates.findByMonitoringEvaluationIdOrderById(e.getId(),TWO);
            if (existing.size()!=(triggered(result)?1:0)) throw conflict();
            var candidate=existing.isEmpty()?null:existing.getFirst();
            Receipt raised=null;
            if (candidate!=null) {
                if (!key(threshold,reading).equals(candidate.getCandidateCode()) || candidate.getPlanActualDeviation()!=null
                        || !candidate.getMonitoringSeverity().getId().equals(severity.getId())
                        || !candidate.getCreatedAt().equals(e.getEvaluatedAt())) throw conflict();
                raised=alarm.retained(scope.principal(),breach(scope,e,candidate,reading));
            }
            audit.verifyReplay(scope.company(),scope.system(),e.getId(),e.getCorrelationId(),why,
                    evaluationEvidence(ruleId,threshold,result,reading,candidate,raised));
            finish(scope,MONITORING_EVALUATE,write);
            return new Mutation<>(receipt(scope,rule,e,reading,candidate,raised),true);
        }
        var at=now();
        if (at.isBefore(reading.assessedAt()) || at.isBefore(reading.observedAt())) throw conflict();
        String correlation=UUID.randomUUID().toString();
        var e=evaluations.save(new MonitoringEvaluation(at,reading.observedAt(),reading.numericValue(),reading.pressureBasis(),
                null,null,null,correlation,reading.unitId(),reading.trustedReadingId(),null,threshold,outcome));
        MonitoringAlertCandidate candidate=null;
        Receipt raised=null;
        if (triggered(result)) {
            candidate=candidates.save(new MonitoringAlertCandidate(key(threshold,reading),at,null,result,e,null,severity));
            raised=alarm.raise(scope.principal(),breach(scope,e,candidate,reading));
        }
        var fields=evaluationEvidence(ruleId,threshold,result,reading,candidate,raised);
        record(scope,write,"threshold.evaluate","MonitoringEvaluation",e.getId(),why,correlation,fields);
        finish(scope,MONITORING_EVALUATE,write);
        return new Mutation<>(receipt(scope,rule,e,reading,candidate,raised),false);
    }
}
