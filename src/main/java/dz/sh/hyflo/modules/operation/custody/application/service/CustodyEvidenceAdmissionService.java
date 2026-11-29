/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : CustodyEvidenceAdmissionService
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Class
 * @Layer       : Service
 * @Module      : Modules / Operation / Custody
 * @Package     : dz.sh.hyflo.modules.operation.custody.application.service
 *
 * @Description : Checks custody conversion provenance against the qualified snapshot.
 */

package dz.sh.hyflo.modules.operation.custody.application.service;

import dz.sh.hyflo.modules.foundation.identity.application.service.EffectiveAuthorizationService;
import dz.sh.hyflo.modules.foundation.identity.application.service.SessionAuthenticationService.CurrentIdentity;
import dz.sh.hyflo.modules.foundation.infra.application.service.FileService;
import dz.sh.hyflo.modules.foundation.reference.application.service.MeasurementReferenceService;
import dz.sh.hyflo.modules.operation.custody.infrastructure.persistence.repository.CustodyMeasurementSnapshotRepository;
import dz.sh.hyflo.modules.operation.custody.infrastructure.persistence.repository.CustodyQuantityCalculationRepository;
import dz.sh.hyflo.modules.operation.telemetry.application.service.TelemetryQualificationService;
import dz.sh.hyflo.modules.operation.telemetry.application.service.TelemetryQualificationService.QualificationRequest;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true, propagation = Propagation.MANDATORY)
public class CustodyEvidenceAdmissionService {
    private static final int QUANTITY_SCALE = 9;
    private final CustodyQuantityCalculationRepository calculations;
    private final CustodyMeasurementSnapshotRepository snapshots;
    private final EffectiveAuthorizationService authorization;
    private final TelemetryQualificationService telemetry;
    private final MeasurementReferenceService measurements;
    private final FileService files;

    public CustodyEvidenceAdmissionService(CustodyQuantityCalculationRepository calculations,
            CustodyMeasurementSnapshotRepository snapshots, EffectiveAuthorizationService authorization,
            TelemetryQualificationService telemetry, MeasurementReferenceService measurements, FileService files) {
        this.calculations = calculations;
        this.snapshots = snapshots;
        this.authorization = authorization;
        this.telemetry = telemetry;
        this.measurements = measurements;
        this.files = files;
    }

    public record CalculationRequest(CurrentIdentity principal, long companyId, String permission,
            long calculationId, long snapshotId, QualificationRequest source, String methodCode,
            String evidenceDigest, byte[] retainedEvidence) {
        public CalculationRequest {
            retainedEvidence = retainedEvidence == null ? null : retainedEvidence.clone();
        }

        @Override
        public byte[] retainedEvidence() {
            return retainedEvidence == null ? null : retainedEvidence.clone();
        }
    }

    public record AdmittedCalculation(long calculationId, long snapshotId, long trustedReadingId,
            long evidenceFileId, String sha256, String methodCode, BigDecimal correctedQuantity) { }

    public AdmittedCalculation requireCalculation(CalculationRequest request) {
        authorization.requireCompanyPermission(request.principal(), request.companyId(), request.permission());
        var calculation = calculations.findById(request.calculationId()).orElseThrow(CustodyEvidenceAdmissionService::invalid);
        var snapshot = snapshots.findById(request.snapshotId()).orElseThrow(CustodyEvidenceAdmissionService::invalid);
        var period = calculation.getCustodyMeasurementPeriod();
        var transferPoint = period.getCustodyAgreement().getCustodyTransferPoint();
        var source = request.source();
        var measuredAt = snapshot.getMeasuredAt();
        if (source == null || source.companyId() != request.companyId()
                || !request.principal().equals(source.principal()) || !"CUSTODY".equals(source.purpose())
                || transferPoint.getOwnerOrganizationUnitId() != request.companyId()
                || !period.getId().equals(snapshot.getCustodyMeasurementPeriod().getId())
                || !transferPoint.getId().equals(snapshot.getCustodyMeteringSystem().getCustodyTransferPoint().getId())
                || !snapshot.isAcceptedForCustody() || measuredAt.isBefore(period.getPeriodStart())
                || !measuredAt.isBefore(period.getPeriodEnd()) || calculation.getCalculatedAt().isBefore(measuredAt)
                || !Objects.equals(snapshot.getTrustedTelemetryReadingId(), source.trustedReadingId())
                || !calculation.getMethodCode().equals(request.methodCode()) || calculation.getEvidenceFileId() == null
                || !"STANDARD".equals(snapshot.getVolumeBasis()) || snapshot.getPressureBasis() != null
                || !equal(snapshot.getReferenceTemperatureK(), calculation.getReferenceTemperatureK())
                || !equal(snapshot.getReferencePressureBarAbsolute(), calculation.getReferencePressureBarAbsolute())
                || !equal(snapshot.getObservedValue(), calculation.getObservedQuantity())
                || !equal(snapshot.getCorrectedValue(), calculation.getCorrectedQuantity())
                || !Objects.equals(snapshot.getObservedUnitId(), calculation.getObservedUnitId())
                || !Objects.equals(snapshot.getCorrectedUnitId(), calculation.getCorrectedUnitId())
                || calculation.getCorrectionFactor() == null || calculation.getCorrectionFactor().signum() <= 0) {
            throw invalid();
        }
        var qualified = telemetry.requireQualified(source);
        if (!Objects.equals(snapshot.getMeasurementMetricId(), qualified.metricId())
                || !transferPoint.getTargetTypeCode().equals(qualified.targetKind())
                || !Objects.equals(transferPoint.getTargetId(), qualified.targetId())
                || !Objects.equals(transferPoint.getProductId(), qualified.productId())
                || !measuredAt.equals(qualified.observedAt()) || !"STANDARD".equals(qualified.volumeBasis())
                || qualified.pressureBasis() != null || !Objects.equals(snapshot.getObservedUnitId(), qualified.unitId())
                || !equal(snapshot.getObservedValue(), qualified.numericValue())
                || !equal(snapshot.getReferenceTemperatureK(), qualified.referenceTemperatureK())
                || !equal(snapshot.getReferencePressureBarAbsolute(), qualified.referencePressureBarAbsolute())
                || !equal(calculation.getCorrectedQuantity(), calculation.getObservedQuantity()
                        .multiply(calculation.getCorrectionFactor()).setScale(QUANTITY_SCALE, RoundingMode.HALF_UP))) {
            throw invalid();
        }
        if (!"VOLUME".equals(measurements.resolveUnit(calculation.getObservedUnitId(), true).domainCode())
                || !"VOLUME".equals(measurements.resolveUnit(calculation.getCorrectedUnitId(), true).domainCode())) {
            throw invalid();
        }
        var verified = files.verifyContent(calculation.getEvidenceFileId(), request.evidenceDigest(), request.retainedEvidence());
        return new AdmittedCalculation(calculation.getId(), snapshot.getId(), qualified.trustedReadingId(),
                verified.fileId(), verified.sha256(), calculation.getMethodCode(), calculation.getCorrectedQuantity());
    }

    private static boolean equal(BigDecimal expected, BigDecimal actual) {
        return expected != null && actual != null && expected.compareTo(actual) == 0;
    }

    private static IllegalArgumentException invalid() {
        return new IllegalArgumentException("Invalid custody calculation evidence");
    }
}
