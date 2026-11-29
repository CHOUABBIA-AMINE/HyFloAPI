/**
 *
 * @Project     : HyFloAPI
 * @Product     : Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : ComplianceAssessment
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Class
 * @Layer       : Model
 * @Module      : Modules / Safety / Hse
 * @Package     : dz.sh.hyflo.modules.safety.hse.domain.model
 *
 * @Description : Stores ComplianceAssessment evidence and validates its local invariants.
 */

package dz.sh.hyflo.modules.safety.hse.domain.model;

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
@Table(name = "T_50_05_06", uniqueConstraints = {
    @UniqueConstraint(name = "T_50_05_06_UK_01", columnNames = {"F_01"})
})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ComplianceAssessment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "F_00")
    private Long id;

    @Column(name = "F_01", nullable = false, updatable = false, length = 64)
    private String assessmentNumber;

    @Column(name = "F_02", nullable = false, updatable = false)
    private Instant assessedAt;

    @Column(name = "F_03", nullable = true, updatable = false)
    private Instant nextAssessmentDueAt;

    @Column(name = "F_04", nullable = false, updatable = false, length = 1000)
    private String summary;

    @Column(name = "F_05", nullable = false, updatable = false)
    private Long assessedByActorId;

    @Column(name = "F_06", nullable = false, updatable = false)
    private Long evidenceDocumentVersionId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_07", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_50_05_06_FK_01"))
    private ComplianceObligation complianceObligation;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_08", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_50_05_06_FK_02"))
    private HseClassification hseClassification;

    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "F_09", referencedColumnName = "F_00", nullable = true, updatable = false, foreignKey = @ForeignKey(name = "T_50_05_06_FK_03"))
    private HseCase hseCase;

    public ComplianceAssessment(String assessmentNumber, Instant assessedAt, Instant nextAssessmentDueAt,
            String summary, Long assessedByActorId, Long evidenceDocumentVersionId,
            ComplianceObligation complianceObligation, HseClassification hseClassification, HseCase hseCase) {
        assessmentNumber = assessmentNumber == null ? null : assessmentNumber.strip().toUpperCase(Locale.ROOT);
        if (assessmentNumber == null || !assessmentNumber.matches("[A-Z][A-Z0-9_.-]{0,63}")) {
            throw new IllegalArgumentException("Invalid assessmentNumber");
        }
        if (assessedAt == null) {
            throw new IllegalArgumentException("assessedAt is required");
        }
        if (summary == null || summary.isBlank() || summary.length() > 1000) {
            throw new IllegalArgumentException("Invalid summary");
        }
        if (assessedByActorId == null || assessedByActorId <= 0) {
            throw new IllegalArgumentException("Invalid assessedByActorId");
        }
        if (evidenceDocumentVersionId == null || evidenceDocumentVersionId <= 0) {
            throw new IllegalArgumentException("Invalid evidenceDocumentVersionId");
        }
        if (complianceObligation == null) {
            throw new IllegalArgumentException("complianceObligation is required");
        }
        if (hseClassification == null) {
            throw new IllegalArgumentException("hseClassification is required");
        }
        if (!"COMPLIANCE_OUTCOME".equals(hseClassification.getScopeCode())) {
            throw new IllegalArgumentException("hseClassification must have scope COMPLIANCE_OUTCOME");
        }
        if (assessedAt.isBefore(complianceObligation.getEffectiveFrom())
                || (complianceObligation.getEffectiveTo() != null
                && !assessedAt.isBefore(complianceObligation.getEffectiveTo()))
                || (nextAssessmentDueAt != null
                && !nextAssessmentDueAt.isAfter(assessedAt))) {
            throw new IllegalArgumentException("Invalid assessment period");
        }

        this.assessmentNumber = assessmentNumber;
        this.assessedAt = assessedAt;
        this.nextAssessmentDueAt = nextAssessmentDueAt;
        this.summary = summary;
        this.assessedByActorId = assessedByActorId;
        this.evidenceDocumentVersionId = evidenceDocumentVersionId;
        this.complianceObligation = complianceObligation;
        this.hseClassification = hseClassification;
        this.hseCase = hseCase;
    }
}
