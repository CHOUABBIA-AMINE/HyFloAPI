/**
 *
 * @Project     : HyFloAPI
 * @Product     : Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : RiskAssessment
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Class
 * @Layer       : Model
 * @Module      : Modules / Intelligence / Risk
 * @Package     : dz.sh.hyflo.modules.intelligence.risk.domain.model
 *
 * @Description : Persists immutable business data and enforces local invariants.
 */

package dz.sh.hyflo.modules.intelligence.risk.domain.model;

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
import java.util.Set;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "T_60_02_05", uniqueConstraints = {
    @UniqueConstraint(name = "T_60_02_05_UK_01", columnNames = {"F_10", "F_01", "F_02"})
})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class RiskAssessment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "F_00")
    private Long id;

    @Column(name = "F_01", nullable = false, updatable = false, length = 64)
    private String assessmentNumber;

    @Column(name = "F_02", nullable = false, updatable = false)
    private int revisionNumber;

    @Column(name = "F_03", nullable = false, updatable = false, length = 64)
    private String assessmentKind;

    @Column(name = "F_04", nullable = false, updatable = false, length = 64)
    private String subjectTypeCode;

    @Column(name = "F_05", nullable = false, updatable = false)
    private Instant assessedAt;

    @Column(name = "F_06", nullable = false, updatable = false, length = 1000)
    private String rationale;

    @Column(name = "F_07", nullable = false, updatable = false)
    private Long subjectId;

    @Column(name = "F_08", nullable = true, updatable = false)
    private Long topologyRevisionId;

    @Column(name = "F_09", nullable = false, updatable = false)
    private Long assessedByActorId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_10", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_60_02_05_FK_01"))
    private RiskRegister riskRegister;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_11", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_60_02_05_FK_02"))
    private RiskMatrixCell riskMatrixCell;

    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "F_12", referencedColumnName = "F_00", nullable = true, updatable = false, foreignKey = @ForeignKey(name = "T_60_02_05_FK_03"))
    private RiskAssessment previousRiskAssessment;

    public RiskAssessment(String assessmentNumber, int revisionNumber, String assessmentKind,
            String subjectTypeCode, Instant assessedAt, String rationale, Long subjectId, Long topologyRevisionId,
            Long assessedByActorId, RiskRegister riskRegister, RiskMatrixCell riskMatrixCell,
            RiskAssessment previousRiskAssessment) {
        assessmentNumber = assessmentNumber == null ? null : assessmentNumber.strip().toUpperCase(Locale.ROOT);
        if (assessmentNumber == null || !assessmentNumber.matches("[A-Z][A-Z0-9_.-]{0,63}")) {
            throw new IllegalArgumentException("Invalid assessmentNumber");
        }
        if (revisionNumber <= 0) {
            throw new IllegalArgumentException("Invalid revisionNumber");
        }
        assessmentKind = assessmentKind == null ? null : assessmentKind.strip().toUpperCase(Locale.ROOT);
        if (assessmentKind == null || !assessmentKind.matches("[A-Z][A-Z0-9_.-]{0,63}")) {
            throw new IllegalArgumentException("Invalid assessmentKind");
        }
        subjectTypeCode = subjectTypeCode == null ? null : subjectTypeCode.strip().toUpperCase(Locale.ROOT);
        if (subjectTypeCode == null || !subjectTypeCode.matches("[A-Z][A-Z0-9_.-]{0,63}")) {
            throw new IllegalArgumentException("Invalid subjectTypeCode");
        }
        if (assessedAt == null) {
            throw new IllegalArgumentException("assessedAt is required");
        }
        if (rationale == null || rationale.isBlank() || rationale.length() > 1000) {
            throw new IllegalArgumentException("Invalid rationale");
        }
        if (subjectId == null || subjectId <= 0) {
            throw new IllegalArgumentException("Invalid subjectId");
        }
        if (topologyRevisionId != null && topologyRevisionId <= 0) {
            throw new IllegalArgumentException("Invalid topologyRevisionId");
        }
        if (assessedByActorId == null || assessedByActorId <= 0) {
            throw new IllegalArgumentException("Invalid assessedByActorId");
        }
        if (riskRegister == null) {
            throw new IllegalArgumentException("riskRegister is required");
        }
        if (riskMatrixCell == null) {
            throw new IllegalArgumentException("riskMatrixCell is required");
        }
        if (!Set.of("PIPELINE_SYSTEM", "PIPELINE", "PIPELINE_SEGMENT", "TOPOLOGY_NODE", "FACILITY", "EQUIPMENT").contains(subjectTypeCode)) {
            throw new IllegalArgumentException("Unsupported subject type");
        }
        if (Set.of("PIPELINE_SYSTEM", "PIPELINE", "PIPELINE_SEGMENT", "TOPOLOGY_NODE").contains(subjectTypeCode)
                && topologyRevisionId == null) {
            throw new IllegalArgumentException("Topology-dependent risk subject requires a topology revision");
        }
        if (!Set.of("BASELINE", "RESIDUAL").contains(assessmentKind)) {
            throw new IllegalArgumentException("Unsupported assessment kind");
        }
        if ("BASELINE".equals(assessmentKind) && (revisionNumber != 1 || previousRiskAssessment != null)) {
            throw new IllegalArgumentException("Baseline must begin at revision one");
        }
        if ("RESIDUAL".equals(assessmentKind) && previousRiskAssessment == null) {
            throw new IllegalArgumentException("Residual assessment requires a predecessor");
        }
        if (previousRiskAssessment != null
                && (!sameRegister(riskRegister, previousRiskAssessment.getRiskRegister())
                || !assessmentNumber.equals(previousRiskAssessment.getAssessmentNumber())
                || !subjectTypeCode.equals(previousRiskAssessment.getSubjectTypeCode())
                || !subjectId.equals(previousRiskAssessment.getSubjectId())
                || revisionNumber - 1 != previousRiskAssessment.getRevisionNumber()
                || !assessedAt.isAfter(previousRiskAssessment.getAssessedAt()))) {
            throw new IllegalArgumentException("Residual predecessor must match register, assessment and subject and precede this revision");
        }
        if (assessedAt.isBefore(riskRegister.getCreatedAt())) {
            throw new IllegalArgumentException("Assessment predates the register");
        }
        if (riskMatrixCell.getRiskMatrixVersion().getApprovedAt() == null
                || assessedAt.isBefore(riskMatrixCell.getRiskMatrixVersion().getApprovedAt())
                || assessedAt.isBefore(riskMatrixCell.getRiskMatrixVersion().getEffectiveFrom())
                || (riskMatrixCell.getRiskMatrixVersion().getEffectiveTo() != null
                && !assessedAt.isBefore(riskMatrixCell.getRiskMatrixVersion().getEffectiveTo()))) {
            throw new IllegalArgumentException("Assessment requires an approved and effective matrix version");
        }

        this.assessmentNumber = assessmentNumber;
        this.revisionNumber = revisionNumber;
        this.assessmentKind = assessmentKind;
        this.subjectTypeCode = subjectTypeCode;
        this.assessedAt = assessedAt;
        this.rationale = rationale;
        this.subjectId = subjectId;
        this.topologyRevisionId = topologyRevisionId;
        this.assessedByActorId = assessedByActorId;
        this.riskRegister = riskRegister;
        this.riskMatrixCell = riskMatrixCell;
        this.previousRiskAssessment = previousRiskAssessment;
    }

    private static boolean sameRegister(RiskRegister left, RiskRegister right) {
        return left == right || (left.getId() != null && left.getId().equals(right.getId()));
    }
}
