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

    public TelemetryQualificationService(TrustedTelemetryReadingRepository readings,
            EffectiveAuthorizationService authorization) {
        this.readings = readings;
        this.authorization = authorization;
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
}
