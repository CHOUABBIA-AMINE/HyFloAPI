/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : RiskAssessmentComparisonService
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Class
 * @Layer       : Service
 * @Module      : Modules / Intelligence / Risk
 * @Package     : dz.sh.hyflo.modules.intelligence.risk.application.service
 *
 * @Description : Compares assessments pinned to verified matrix and predecessor evidence.
 */

package dz.sh.hyflo.modules.intelligence.risk.application.service;

import dz.sh.hyflo.modules.foundation.identity.application.service.EffectiveAuthorizationService;
import dz.sh.hyflo.modules.foundation.identity.application.service.SessionAuthenticationService.CurrentIdentity;
import dz.sh.hyflo.modules.foundation.infra.application.service.FileService;
import dz.sh.hyflo.modules.intelligence.risk.domain.model.RiskAssessment;
import dz.sh.hyflo.modules.intelligence.risk.infrastructure.persistence.repository.RiskAssessmentRepository;
import java.time.Instant;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true, propagation = Propagation.MANDATORY)
public class RiskAssessmentComparisonService {
    private final EffectiveAuthorizationService authorization;
    private final RiskAssessmentRepository assessments;
    private final FileService files;

    public RiskAssessmentComparisonService(EffectiveAuthorizationService authorization, RiskAssessmentRepository assessments,
            FileService files) {
        this.authorization = authorization;
        this.assessments = assessments;
        this.files = files;
    }

    public record ComparisonRequest(CurrentIdentity principal, long companyId, String permission,
            long baselineId, long residualId, byte[] baselineDefinition, byte[] residualDefinition) {
        public ComparisonRequest {
            baselineDefinition = copy(baselineDefinition);
            residualDefinition = copy(residualDefinition);
        }
        @Override public byte[] baselineDefinition() { return copy(baselineDefinition); }
        @Override public byte[] residualDefinition() { return copy(residualDefinition); }
        private static byte[] copy(byte[] bytes) { return bytes == null ? null : bytes.clone(); }
    }

    public record AssessmentView(long id, int revisionNumber, Instant assessedAt, long registerId,
            String subjectTypeCode, long subjectId, Long topologyRevisionId, Long predecessorId,
            long matrixId, long matrixVersionId, int matrixRevisionNumber, long cellId, String methodCode,
            String methodVersion, long definitionFileId, String definitionHash, int likelihoodRank, int consequenceRank,
            String ratingCode) { }

    public record Comparison(AssessmentView baseline, AssessmentView residual, String incompatibilityReason) {
        public boolean comparable() { return incompatibilityReason == null; }
    }

    public Comparison compare(ComparisonRequest request) {
        authorization.requireCompanyPermission(request.principal(), request.companyId(), request.permission());
        var baseline = assessments.findById(request.baselineId()).orElseThrow(RiskAssessmentComparisonService::invalid);
        var residual = assessments.findById(request.residualId()).orElseThrow(RiskAssessmentComparisonService::invalid);
        if (!"BASELINE".equals(baseline.getAssessmentKind()) || baseline.getRevisionNumber() != 1
                || baseline.getPreviousRiskAssessment() != null || !"RESIDUAL".equals(residual.getAssessmentKind())) {
            throw invalid();
        }
        var a = view(baseline, request.companyId(), request.baselineDefinition());
        var b = view(residual, request.companyId(), request.residualDefinition());
        requireLineage(baseline, residual);
        return new Comparison(a, b, a.matrixVersionId() == b.matrixVersionId() ? null : "DIFFERENT_MATRIX_VERSION");
    }

    private static void requireLineage(RiskAssessment baseline, RiskAssessment residual) {
        for (var current = residual; !current.getId().equals(baseline.getId()); ) {
            var previous = current.getPreviousRiskAssessment();
            if (!"RESIDUAL".equals(current.getAssessmentKind()) || previous == null
                    || !previous.getRiskRegister().getId().equals(current.getRiskRegister().getId())
                    || !previous.getAssessmentNumber().equals(current.getAssessmentNumber())
                    || !previous.getSubjectTypeCode().equals(current.getSubjectTypeCode())
                    || !previous.getSubjectId().equals(current.getSubjectId())
                    || previous.getRevisionNumber() != current.getRevisionNumber() - 1
                    || !previous.getAssessedAt().isBefore(current.getAssessedAt())) {
                throw invalid();
            }
            current = previous;
        }
    }

    private AssessmentView view(RiskAssessment assessment, long companyId, byte[] definition) {
        var register = assessment.getRiskRegister();
        var cell = assessment.getRiskMatrixCell();
        var version = cell.getRiskMatrixVersion();
        var matrix = version.getRiskMatrix();
        var at = assessment.getAssessedAt();
        if (register.getOwnerOrganizationUnitId() != companyId || matrix.getOwnerOrganizationUnitId() != companyId
                || version.getApprovedAt() == null || at.isBefore(version.getApprovedAt())
                || at.isBefore(version.getEffectiveFrom())
                || (version.getEffectiveTo() != null && !at.isBefore(version.getEffectiveTo()))) {
            throw invalid();
        }
        var verified = files.verifyContent(version.getDefinitionFileId(), version.getDefinitionHash(), definition);
        var predecessor = assessment.getPreviousRiskAssessment();
        return new AssessmentView(assessment.getId(), assessment.getRevisionNumber(), at, register.getId(),
                assessment.getSubjectTypeCode(), assessment.getSubjectId(), assessment.getTopologyRevisionId(),
                predecessor == null ? null : predecessor.getId(), matrix.getId(), version.getId(), version.getRevisionNumber(),
                cell.getId(), version.getMethodCode(), version.getMethodVersion(), verified.fileId(), verified.sha256(),
                cell.getLikelihoodRank(), cell.getConsequenceRank(), cell.getRatingCode());
    }

    private static IllegalArgumentException invalid() {
        return new IllegalArgumentException("Invalid risk assessment evidence");
    }
}
