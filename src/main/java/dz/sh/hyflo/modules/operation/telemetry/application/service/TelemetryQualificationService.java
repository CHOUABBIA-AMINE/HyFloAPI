/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : TelemetryQualificationService
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Class
 * @Layer       : Service
 * @Module      : Modules / Operation / Telemetry
 * @Package     : dz.sh.hyflo.modules.operation.telemetry.application.service
 *
 * @Description : Checks an immutable telemetry snapshot for an owner-selected purpose.
 */

package dz.sh.hyflo.modules.operation.telemetry.application.service;

import dz.sh.hyflo.modules.foundation.identity.application.service.EffectiveAuthorizationService;
import dz.sh.hyflo.modules.foundation.identity.application.service.SessionAuthenticationService.CurrentIdentity;
import dz.sh.hyflo.modules.operation.telemetry.infrastructure.persistence.repository.TrustedTelemetryReadingRepository;
import dz.sh.hyflo.modules.foundation.identity.application.service.MonitoringAuthorizationService;
import dz.sh.hyflo.modules.foundation.identity.application.service.CapabilityManifest;
import dz.sh.hyflo.modules.foundation.reference.application.service.MeasurementReferenceService;
import dz.sh.hyflo.modules.foundation.reference.contract.MeasurementReference;
import dz.sh.hyflo.modules.operation.telemetry.infrastructure.persistence.repository.*;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.access.AccessDeniedException;
import java.util.Objects;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true, propagation = Propagation.MANDATORY)
public class TelemetryQualificationService {
    private final TrustedTelemetryReadingRepository readings;
    private final EffectiveAuthorizationService authorization;

    private final MonitoringAuthorizationService monitoring;
    private final dz.sh.hyflo.modules.foundation.identity.application.service.PersonalAlarmAuthorizationService personalAlarmAuthority;
    private final TelemetryPointRepository points;
    private final TelemetryPointBindingRepository bindings;
    private final DataSourceRepository sources;
    private final ReadingSourceNatureRepository natures;
    private final TelemetryReadingRepository rawReadings;
    private final TelemetryQualityAssessmentRepository assessments;
    private final ValidationStatusRepository statuses;
    private final QualityFlagRepository flags;
    private final MeasurementReferenceService references;
    private static final PageRequest TWO = PageRequest.ofSize(2);

    public TelemetryQualificationService(TrustedTelemetryReadingRepository readings,
            EffectiveAuthorizationService authorization, MonitoringAuthorizationService monitoring,
            dz.sh.hyflo.modules.foundation.identity.application.service.PersonalAlarmAuthorizationService personalAlarmAuthority,
            TelemetryPointRepository points, TelemetryPointBindingRepository bindings, DataSourceRepository sources,
            ReadingSourceNatureRepository natures, TelemetryReadingRepository rawReadings,
            TelemetryQualityAssessmentRepository assessments, ValidationStatusRepository statuses,
            QualityFlagRepository flags, MeasurementReferenceService references) {
        this.readings = readings;
        this.authorization = authorization;
        this.monitoring = monitoring;
        this.personalAlarmAuthority = personalAlarmAuthority;
        this.points = points;
        this.bindings = bindings;
        this.sources = sources;
        this.natures = natures;
        this.rawReadings = rawReadings;
        this.assessments = assessments;
        this.statuses = statuses;
        this.flags = flags;
        this.references = references;
    }

    private static AccessDeniedException denied() { return new AccessDeniedException("Access denied"); }

    private MeasurementReference pressurePoint(long company, long system, long point, long bindingId,
            long metric, long unit, Instant at) {
        bindings.selected(point, bindingId, system, company).orElseThrow(TelemetryQualificationService::denied);
        points.lockSelected(point).orElseThrow(TelemetryQualificationService::denied);
        var binding = bindings.selected(point, bindingId, system, company).orElseThrow(TelemetryQualificationService::denied);
        var candidates = bindings.effective(point, at, TWO);
        if (candidates.size() != 1 || !candidates.getFirst().getId().equals(bindingId))
            throw new IllegalStateException("Ambiguous or ineffective binding");
        var source = sources.lockOwned(binding.getDataSource().getId(), company).orElseThrow(TelemetryQualificationService::denied);
        var nature = natures.lockSelected(source.getReadingSourceNature().getId()).orElseThrow(TelemetryQualificationService::invalid);
        var definition = binding.getTelemetryPoint();
        if (!source.isActive() || source.getExternalSystemId() != null || !nature.isActive()
                || !"MANUAL".equals(nature.getCode()) || !definition.isActive() || !"NUMERIC".equals(definition.getValueType())
                || !Objects.equals(definition.getMeasurementMetricId(), metric) || !Objects.equals(definition.getMeasurementUnitId(), unit))
            throw invalid();
        var reference = references.lockTelemetryReference(metric, unit);
        if (!"PRESSURE".equals(reference.metric().domainCode())) throw invalid();
        return reference;
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public MeasurementReference monitoringPoint(CurrentIdentity principal, long company, long system, long point,
            long binding, long metric, long unit, Instant from, Instant to) {
        monitoring.write(principal, company, system, CapabilityManifest.MONITORING_CONFIGURE);
        var reference = pressurePoint(company, system, point, binding, metric, unit, from);
        var selected = bindings.selected(point, binding, system, company).orElseThrow(TelemetryQualificationService::denied);
        if (to == null || !to.isAfter(from) || selected.getEffectiveTo() != null && to.isAfter(selected.getEffectiveTo()))
            throw invalid();
        return reference;
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public QualifiedReading monitoringReading(CurrentIdentity principal, long company, long system, long point,
            long bindingId, long metric, long rawId, long trustedId) {
        monitoring.write(principal, company, system, CapabilityManifest.MONITORING_EVALUATE);
        var raw = rawReadings.selected(rawId, system, company).orElseThrow(TelemetryQualificationService::denied);
        if (!Objects.equals(raw.getTelemetryPointBinding().getId(), bindingId)
                || !Objects.equals(raw.getTelemetryPointBinding().getTelemetryPoint().getId(), point)) throw denied();
        if (raw.getMeasurementUnitId() == null || raw.getRecordedByActorId() == null || raw.getSourceTimestamp() == null
                || raw.getSourceSequenceNumber() != null || raw.getCalculationMethod() != null || raw.getPeriodStart() != null
                || raw.getPeriodEnd() != null || raw.getTextValue() != null || raw.getBooleanValue() != null) throw invalid();
        var reference = pressurePoint(company, system, point, bindingId, metric, raw.getMeasurementUnitId(), raw.getSourceTimestamp());
        var snapshots = readings.findByTelemetryReadingIdOrderById(rawId, TWO);
        var decisions = assessments.findByTelemetryReadingIdOrderById(rawId, TWO);
        if (snapshots.size() != 1 || decisions.size() != 1) throw new IllegalStateException("Missing or ambiguous qualification");
        var trusted = snapshots.getFirst();
        var assessment = decisions.getFirst();
        if (!trusted.getId().equals(trustedId)) throw denied();
        if (!trusted.getTelemetryQualityAssessment().getId().equals(assessment.getId())
                || Objects.equals(raw.getRecordedByActorId(), assessment.getAssessedByActorId())
                || assessment.getAssessedAt().isBefore(raw.getReceivedAt()) || trusted.getTrustedAt().isBefore(assessment.getAssessedAt()))
            throw invalid();
        var validation = statuses.lockSelected(assessment.getValidationStatus().getId()).orElseThrow(TelemetryQualificationService::invalid);
        var quality = flags.lockSelected(assessment.getQualityFlag().getId()).orElseThrow(TelemetryQualificationService::invalid);
        if (!validation.isActive() || !quality.isActive() || !"ACCEPTED".equals(validation.getCode()) || !"GOOD".equals(quality.getCode()))
            throw invalid();
        var result = requireQualified(new QualificationRequest(principal, company, CapabilityManifest.MONITORING_EVALUATE,
                trustedId, rawId, "R10_PRESSURE", Map.of("R10_PRESSURE", Set.of(new CodePair("ACCEPTED", "GOOD")))));
        if (result.numericValue() == null || raw.getNumericValue().compareTo(result.numericValue()) != 0
                || !Objects.equals(raw.getMeasurementUnitId(), result.unitId()) || !Objects.equals(raw.getPressureBasis(), result.pressureBasis())
                || result.volumeBasis() != null || result.referenceTemperatureK() != null || result.referencePressureBarAbsolute() != null
                || raw.getVolumeBasis() != null || raw.getReferenceTemperatureK() != null || raw.getReferencePressureBarAbsolute() != null
                || result.metricId() != metric || result.targetId() != system || !"PIPELINE_SYSTEM".equals(result.targetKind())
                || result.topologyRevisionId() != null) throw invalid();
        reference.requireNumeric(result.unitId(), result.pressureBasis(), null, null, null);
        return result;
    }

    public record CodePair(String validationCode, String qualityCode) { }

    public record QualificationRequest(CurrentIdentity principal, long companyId, String permission,
            long trustedReadingId, long rawReadingId, String purpose, Map<String, Set<CodePair>> allowedByPurpose) {
        public QualificationRequest {
            allowedByPurpose = allowedByPurpose.entrySet().stream().collect(Collectors.toUnmodifiableMap(
                    Map.Entry::getKey, entry -> Set.copyOf(entry.getValue())));
        }
    }

    public record QualifiedReading(long trustedReadingId, long rawReadingId, long assessmentId, Instant assessedAt,
            Instant observedAt, long assessedByActorId, BigDecimal numericValue, String textValue, Boolean booleanValue,
            Long unitId, String pressureBasis, String volumeBasis, BigDecimal referenceTemperatureK,
            BigDecimal referencePressureBarAbsolute, long metricId, String targetKind, long targetId,
            Long topologyRevisionId, Long productId) { }

    public QualifiedReading requireQualified(QualificationRequest request) {
        authorization.requireCompanyPermission(request.principal(), request.companyId(), request.permission());
        var trusted = readings.findById(request.trustedReadingId()).orElseThrow(TelemetryQualificationService::invalid);
        var raw = trusted.getTelemetryReading();
        var assessment = trusted.getTelemetryQualityAssessment();
        if (raw == null || assessment == null || raw.getId() != request.rawReadingId()
                || raw.getTelemetryPointBinding().getDataSource().getOwnerOrganizationUnitId() != request.companyId()
                || !raw.getId().equals(assessment.getTelemetryReading().getId())) {
            throw invalid();
        }
        var binding = raw.getTelemetryPointBinding();
        var validation = assessment.getValidationStatus();
        var quality = assessment.getQualityFlag();
        var allowed = request.purpose() == null ? Set.<CodePair>of()
                : request.allowedByPurpose().getOrDefault(request.purpose(), Set.of());
        if (validation == null || quality == null || !validation.isActive() || !quality.isActive()
                || "REJECTED".equalsIgnoreCase(validation.getCode()) || "REJECTED".equalsIgnoreCase(quality.getCode())
                || !allowed.contains(new CodePair(validation.getCode(), quality.getCode()))) {
            throw invalid();
        }
        return new QualifiedReading(trusted.getId(), raw.getId(), assessment.getId(), assessment.getAssessedAt(),
                raw.getSourceTimestamp(), assessment.getAssessedByActorId(), trusted.getNumericValue(),
                trusted.getTextValue(), trusted.getBooleanValue(), trusted.getMeasurementUnitId(),
                trusted.getPressureBasis(), trusted.getVolumeBasis(), trusted.getReferenceTemperatureK(),
                trusted.getReferencePressureBarAbsolute(), binding.getTelemetryPoint().getMeasurementMetricId(),
                binding.getTargetTypeCode(), binding.getTargetId(), binding.getTopologyRevisionId(), raw.getProductId());
    }

    private static IllegalArgumentException invalid() {
        return new IllegalArgumentException("Invalid telemetry qualification evidence");
    }

    /** Retained R10 observation, without requalifying historical evidence. */
    public record RetainedAlarmReading(long rawId,long assessmentId,Instant observedAt,BigDecimal value,long unitId,String basis) {}
    public RetainedAlarmReading retainedAlarmReading(CurrentIdentity principal,long company,long system,long point,long bindingId,long metric,long trustedId) {
        personalAlarmAuthority.read(principal,company,system);
        var trusted=readings.findById(trustedId).orElseThrow(TelemetryQualificationService::unavailable);
        var raw=trusted.getTelemetryReading();
        var assessment=trusted.getTelemetryQualityAssessment();
        if(raw==null || assessment==null || assessment.getTelemetryReading()==null
                || !Objects.equals(raw.getId(),assessment.getTelemetryReading().getId())) throw unavailable();
        var binding=raw.getTelemetryPointBinding();
        if(binding==null || !Objects.equals(binding.getId(),bindingId) || !Objects.equals(binding.getTargetId(),system)
                || !"PIPELINE_SYSTEM".equals(binding.getTargetTypeCode()) || binding.getTopologyRevisionId()!=null
                || !Objects.equals(binding.getTelemetryPoint().getId(),point)
                || !Objects.equals(binding.getTelemetryPoint().getMeasurementMetricId(),metric)
                || !Objects.equals(binding.getDataSource().getOwnerOrganizationUnitId(),company)
                || !"MANUAL".equals(binding.getDataSource().getReadingSourceNature().getCode())
                || binding.getDataSource().getExternalSystemId()!=null
                || raw.getSourceTimestamp()==null || raw.getRecordedByActorId()==null
                || raw.getPeriodStart()!=null || raw.getPeriodEnd()!=null || raw.getSourceSequenceNumber()!=null
                || raw.getCalculationMethod()!=null || raw.getTextValue()!=null || raw.getBooleanValue()!=null
                || raw.getNumericValue()==null || trusted.getNumericValue()==null
                || trusted.getTextValue()!=null || trusted.getBooleanValue()!=null
                || raw.getNumericValue().compareTo(trusted.getNumericValue())!=0
                || raw.getMeasurementUnitId()==null || !Objects.equals(raw.getMeasurementUnitId(),trusted.getMeasurementUnitId())
                || raw.getPressureBasis()==null || !Objects.equals(raw.getPressureBasis(),trusted.getPressureBasis())
                || raw.getVolumeBasis()!=null || trusted.getVolumeBasis()!=null || raw.getReferenceTemperatureK()!=null
                || trusted.getReferenceTemperatureK()!=null || raw.getReferencePressureBarAbsolute()!=null
                || trusted.getReferencePressureBarAbsolute()!=null || assessment.getAssessedByActorId()==null
                || Objects.equals(raw.getRecordedByActorId(),assessment.getAssessedByActorId())
                || !"ACCEPTED".equals(assessment.getValidationStatus().getCode())
                || !"GOOD".equals(assessment.getQualityFlag().getCode())
                || assessment.getAssessedAt().isBefore(raw.getReceivedAt()) || trusted.getTrustedAt().isBefore(assessment.getAssessedAt()))
            throw unavailable();
        var snapshots=readings.findByTelemetryReadingIdOrderById(raw.getId(),TWO);
        var decisions=assessments.findByTelemetryReadingIdOrderById(raw.getId(),TWO);
        if(snapshots.size()!=1 || decisions.size()!=1 || !snapshots.getFirst().getId().equals(trusted.getId())
                || !decisions.getFirst().getId().equals(assessment.getId())) throw unavailable();
        return new RetainedAlarmReading(raw.getId(),assessment.getId(),raw.getSourceTimestamp(),trusted.getNumericValue(),trusted.getMeasurementUnitId(),trusted.getPressureBasis());
    }
    private static IllegalStateException unavailable(){return new IllegalStateException("Retained observation unavailable");}

}
