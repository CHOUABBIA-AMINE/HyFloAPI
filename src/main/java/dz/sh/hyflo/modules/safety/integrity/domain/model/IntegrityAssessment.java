/**
 *
 * @Project     : HyFloAPI
 * @Product     : Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : IntegrityAssessment
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Class
 * @Layer       : Model
 * @Module      : Modules / Safety / Integrity
 * @Package     : dz.sh.hyflo.modules.safety.integrity.domain.model
 *
 * @Description : Stores IntegrityAssessment evidence and validates its local invariants.
 */

package dz.sh.hyflo.modules.safety.integrity.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.Instant;
import java.util.Locale;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "T_50_03_08", uniqueConstraints = {
    @UniqueConstraint(name = "T_50_03_08_UK_01", columnNames = {"F_01"})
})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class IntegrityAssessment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "F_00")
    private Long id;

    @Column(name = "F_01", nullable = false, updatable = false, length = 64)
    private String assessmentNumber;

    @Column(name = "F_02", nullable = false, updatable = false, length = 64)
    private String methodCode;

    @Column(name = "F_03", nullable = false, updatable = false, length = 160)
    private String methodRevision;

    @Column(name = "F_04", nullable = false, updatable = false, length = 1000)
    private String summary;

    @Column(name = "F_05", nullable = false, updatable = false)
    private Instant assessedAt;

    @Column(name = "F_06", nullable = true, updatable = false)
    private Instant approvedAt;

    @Column(name = "F_07", nullable = false, updatable = false)
    private Long assessedByActorId;

    @Column(name = "F_08", nullable = true, updatable = false)
    private Long approvedByActorId;

    @Column(name = "F_09", nullable = true, updatable = false)
    private Long workflowInstanceId;

    @Column(name = "F_10", nullable = false, updatable = false)
    private Long evidenceDocumentVersionId;

    @Column(name = "F_11", nullable = false, updatable = false)
    private Long pipelineSegmentId;

    @Column(name = "F_12", nullable = false, updatable = false)
    private Long topologyRevisionId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_13", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_50_03_08_FK_01"))
    private IntegrityProgram integrityProgram;

    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "F_14", referencedColumnName = "F_00", nullable = true, updatable = false, foreignKey = @ForeignKey(name = "T_50_03_08_FK_02"))
    private PipelineDefect pipelineDefect;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_15", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_50_03_08_FK_03"))
    private IntegrityClassification typeIntegrityClassification;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_16", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_50_03_08_FK_04"))
    private IntegrityClassification outcomeIntegrityClassification;

    public IntegrityAssessment(String assessmentNumber, String methodCode, String methodRevision, String summary,
            Instant assessedAt, Instant approvedAt, Long assessedByActorId, Long approvedByActorId,
            Long workflowInstanceId, Long evidenceDocumentVersionId, Long pipelineSegmentId,
            Long topologyRevisionId, IntegrityProgram integrityProgram, PipelineDefect pipelineDefect,
            IntegrityClassification typeIntegrityClassification,
            IntegrityClassification outcomeIntegrityClassification) {
        assessmentNumber = assessmentNumber == null ? null : assessmentNumber.strip().toUpperCase(Locale.ROOT);
        if (assessmentNumber == null || !assessmentNumber.matches("[A-Z][A-Z0-9_.-]{0,63}")) {
            throw new IllegalArgumentException("Invalid assessmentNumber");
        }
        methodCode = methodCode == null ? null : methodCode.strip().toUpperCase(Locale.ROOT);
        if (methodCode == null || !methodCode.matches("[A-Z][A-Z0-9_.-]{0,63}")) {
            throw new IllegalArgumentException("Invalid methodCode");
        }
        if (methodRevision == null || methodRevision.isBlank() || methodRevision.length() > 160) {
            throw new IllegalArgumentException("Invalid methodRevision");
        }
        if (summary == null || summary.isBlank() || summary.length() > 1000) {
            throw new IllegalArgumentException("Invalid summary");
        }
        if (assessedAt == null) {
            throw new IllegalArgumentException("assessedAt is required");
        }
        if (assessedByActorId == null || assessedByActorId <= 0) {
            throw new IllegalArgumentException("Invalid assessedByActorId");
        }
        if (approvedByActorId != null && approvedByActorId <= 0) {
            throw new IllegalArgumentException("Invalid approvedByActorId");
        }
        if (workflowInstanceId != null && workflowInstanceId <= 0) {
            throw new IllegalArgumentException("Invalid workflowInstanceId");
        }
        if (evidenceDocumentVersionId == null || evidenceDocumentVersionId <= 0) {
            throw new IllegalArgumentException("Invalid evidenceDocumentVersionId");
        }
        if (pipelineSegmentId == null || pipelineSegmentId <= 0) {
            throw new IllegalArgumentException("Invalid pipelineSegmentId");
        }
        if (topologyRevisionId == null || topologyRevisionId <= 0) {
            throw new IllegalArgumentException("Invalid topologyRevisionId");
        }
        if (integrityProgram == null) {
            throw new IllegalArgumentException("integrityProgram is required");
        }
        if (typeIntegrityClassification == null) {
            throw new IllegalArgumentException("typeIntegrityClassification is required");
        }
        if (!"ASSESSMENT_TYPE".equals(typeIntegrityClassification.getScopeCode())) {
            throw new IllegalArgumentException("typeIntegrityClassification must have scope ASSESSMENT_TYPE");
        }
        if (outcomeIntegrityClassification == null) {
            throw new IllegalArgumentException("outcomeIntegrityClassification is required");
        }
        if (!"ASSESSMENT_OUTCOME".equals(outcomeIntegrityClassification.getScopeCode())) {
            throw new IllegalArgumentException("outcomeIntegrityClassification must have scope ASSESSMENT_OUTCOME");
        }
        if ((approvedAt == null) != (approvedByActorId == null) || (approvedAt == null) != (workflowInstanceId == null)) {
            throw new IllegalArgumentException("Assessment approval requires time, actor and workflow");
        }
        if ((approvedAt != null
                && approvedAt.isBefore(assessedAt))
                || assessedAt.isBefore(integrityProgram.getEffectiveFrom())
                || (integrityProgram.getEffectiveTo() != null
                && !assessedAt.isBefore(integrityProgram.getEffectiveTo()))) {
            throw new IllegalArgumentException("Invalid integrity assessment chronology");
        }
        if (pipelineDefect != null && assessedAt.isBefore(pipelineDefect.getDetectedAt())) {
            throw new IllegalArgumentException("Assessment predates the defect");
        }
        if (pipelineDefect != null
                && (!pipelineSegmentId.equals(pipelineDefect.getInspectionFinding().getInspectionRun().getPipelineSegmentId())
                || !topologyRevisionId.equals(pipelineDefect.getInspectionFinding().getInspectionRun().getTopologyRevisionId()))) {
            throw new IllegalArgumentException("Assessment does not match the defect segment and revision");
        }

        this.assessmentNumber = assessmentNumber;
        this.methodCode = methodCode;
        this.methodRevision = methodRevision;
        this.summary = summary;
        this.assessedAt = assessedAt;
        this.approvedAt = approvedAt;
        this.assessedByActorId = assessedByActorId;
        this.approvedByActorId = approvedByActorId;
        this.workflowInstanceId = workflowInstanceId;
        this.evidenceDocumentVersionId = evidenceDocumentVersionId;
        this.pipelineSegmentId = pipelineSegmentId;
        this.topologyRevisionId = topologyRevisionId;
        this.integrityProgram = integrityProgram;
        this.pipelineDefect = pipelineDefect;
        this.typeIntegrityClassification = typeIntegrityClassification;
        this.outcomeIntegrityClassification = outcomeIntegrityClassification;
    }
}
