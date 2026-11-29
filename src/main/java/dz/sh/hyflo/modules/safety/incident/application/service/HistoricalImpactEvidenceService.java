/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : HistoricalImpactEvidenceService
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Class
 * @Layer       : Service
 * @Module      : Modules / Safety / Incident
 * @Package     : dz.sh.hyflo.modules.safety.incident.application.service
 *
 * @Description : Reads historical impact evidence and compares qualified measurements.
 */

package dz.sh.hyflo.modules.safety.incident.application.service;

import dz.sh.hyflo.modules.foundation.identity.application.service.EffectiveAuthorizationService;
import dz.sh.hyflo.modules.foundation.identity.application.service.SessionAuthenticationService.CurrentIdentity;
import dz.sh.hyflo.modules.foundation.reference.application.service.MeasurementReferenceService;
import dz.sh.hyflo.modules.operation.documents.application.service.HistoricalDocumentEvidenceService;
import dz.sh.hyflo.modules.operation.documents.application.service.HistoricalDocumentEvidenceService.ImpactDocument;
import dz.sh.hyflo.modules.operation.documents.application.service.HistoricalDocumentEvidenceService.ImpactDocumentRequest;
import dz.sh.hyflo.modules.operation.documents.application.service.HistoricalDocumentEvidenceService.Source;
import dz.sh.hyflo.modules.safety.incident.infrastructure.persistence.repository.IncidentImpactRepository;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true, propagation = Propagation.MANDATORY)
public class HistoricalImpactEvidenceService {
    private final EffectiveAuthorizationService authorization;
    private final IncidentImpactRepository impacts;
    private final HistoricalDocumentEvidenceService documents;
    private final MeasurementReferenceService reference;

    public HistoricalImpactEvidenceService(EffectiveAuthorizationService authorization, IncidentImpactRepository impacts,
            HistoricalDocumentEvidenceService documents, MeasurementReferenceService reference) {
        this.authorization = authorization;
        this.impacts = impacts;
        this.documents = documents;
        this.reference = reference;
    }

    public record ImpactRequest(CurrentIdentity principal, long companyId, String permission, long impactId,
            int documentVersionNumber, byte[] bytes) {
        public ImpactRequest { bytes = bytes == null ? null : bytes.clone(); }
        @Override public byte[] bytes() { return bytes == null ? null : bytes.clone(); }
    }

    public record ImpactComparisonRequest(ImpactRequest left, ImpactRequest right) { }

    public record Quantity(BigDecimal value, long metricId, long unitId, String pressureBasis, String volumeBasis,
            BigDecimal referenceTemperatureK, BigDecimal referencePressurePaAbsolute) { }

    public record ImpactEvidence(long impactId, long incidentId, Instant assessedAt, Source source,
            String uncertainty, Quantity qualified) { }

    /** Ordering is present only when both values have the same verified measurement basis. */
    public record Comparison(ImpactEvidence left, ImpactEvidence right, Integer ordering) {
        public boolean comparable() { return ordering != null; }
    }

    public ImpactEvidence read(ImpactRequest request) {
        authorization.requireCompanyPermission(request.principal(), request.companyId(), request.permission());
        return readScoped(request);
    }

    public Comparison compare(ImpactComparisonRequest request) {
        var left = request.left();
        var right = request.right();
        authorization.requireCompanyPermission(left.principal(), left.companyId(), left.permission());
        if (!left.principal().equals(right.principal()) || left.companyId() != right.companyId()
                || !left.permission().equals(right.permission())) {
            throw invalid();
        }
        var a = readScoped(left);
        var b = readScoped(right);
        var x = a.qualified();
        var y = b.qualified();
        boolean compatible = x != null && y != null && x.metricId() == y.metricId() && x.unitId() == y.unitId()
                && Objects.equals(x.pressureBasis(), y.pressureBasis()) && Objects.equals(x.volumeBasis(), y.volumeBasis())
                && sameDecimal(x.referenceTemperatureK(), y.referenceTemperatureK())
                && sameDecimal(x.referencePressurePaAbsolute(), y.referencePressurePaAbsolute());
        return new Comparison(a, b, compatible ? x.value().compareTo(y.value()) : null);
    }

    private ImpactEvidence readScoped(ImpactRequest request) {
        var impact = impacts.findById(request.impactId()).orElseThrow(HistoricalImpactEvidenceService::invalid);
        var incident = impact.getIncident();
        if (incident.getResponsibleOrganizationUnitId() != request.companyId() || impact.getEvidenceDocumentVersionId() == null) {
            throw invalid();
        }
        var source = documents.requireIncidentImpact(new ImpactDocumentRequest(request.principal(), request.companyId(),
                request.permission(), impact.getEvidenceDocumentVersionId(), request.documentVersionNumber(),
                incident.getId(), request.bytes()));
        if (!impact.getAssessedAt().equals(source.assessedAt())
                || !Objects.equals(impact.getAffectedTargetTypeCode(), source.affectedTargetTypeCode())
                || !Objects.equals(impact.getAffectedTargetId(), source.affectedTargetId())
                || !Objects.equals(impact.getTopologyRevisionId(), source.topologyRevisionId())) {
            throw invalid();
        }
        return new ImpactEvidence(impact.getId(), incident.getId(), impact.getAssessedAt(), source.source(),
                source.uncertainty(), qualify(source, impact.getEstimatedLoss(), impact.getLossUnitId()));
    }

    private Quantity qualify(ImpactDocument source, BigDecimal loss, Long unitId) {
        if (loss == null || unitId == null || source.metricId() == null || source.decimalValue() == null
                || !unitId.equals(source.unitId()) || loss.compareTo(source.decimalValue()) != 0) {
            return null;
        }
        try {
            reference.resolve(source.metricId(), unitId, false).requireNumeric(unitId, source.pressureBasis(),
                    source.volumeBasis(), source.referenceTemperatureK(), source.referencePressurePaAbsolute());
        } catch (IllegalArgumentException unsupported) {
            return null;
        }
        return new Quantity(source.decimalValue(), source.metricId(), unitId, source.pressureBasis(), source.volumeBasis(),
                source.referenceTemperatureK(), source.referencePressurePaAbsolute());
    }

    private static boolean sameDecimal(BigDecimal a, BigDecimal b) {
        return a == null || b == null ? a == b : a.compareTo(b) == 0;
    }

    private static IllegalArgumentException invalid() {
        return new IllegalArgumentException("Invalid historical impact evidence");
    }
}
