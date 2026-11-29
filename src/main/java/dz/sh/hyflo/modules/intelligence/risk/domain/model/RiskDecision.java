/**
 *
 * @Project     : HyFloAPI
 * @Product     : Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : RiskDecision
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
@Table(name = "T_60_02_08", uniqueConstraints = {
    @UniqueConstraint(name = "T_60_02_08_UK_01", columnNames = {"F_07", "F_01"})
})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class RiskDecision {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "F_00")
    private Long id;

    @Column(name = "F_01", nullable = false, updatable = false)
    private int sequence;

    @Column(name = "F_02", nullable = false, updatable = false, length = 64)
    private String decisionKind;

    @Column(name = "F_03", nullable = false, updatable = false, length = 1000)
    private String rationale;

    @Column(name = "F_04", nullable = false, updatable = false)
    private Instant decidedAt;

    @Column(name = "F_05", nullable = false, updatable = false)
    private Long decidedByActorId;

    @Column(name = "F_06", nullable = true, updatable = false)
    private Long workflowInstanceId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_07", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_60_02_08_FK_01"))
    private RiskAssessment riskAssessment;

    public RiskDecision(int sequence, String decisionKind, String rationale, Instant decidedAt,
            Long decidedByActorId, Long workflowInstanceId, RiskAssessment riskAssessment) {
        if (sequence <= 0) {
            throw new IllegalArgumentException("Invalid sequence");
        }
        decisionKind = decisionKind == null ? null : decisionKind.strip().toUpperCase(Locale.ROOT);
        if (decisionKind == null || !decisionKind.matches("[A-Z][A-Z0-9_.-]{0,63}")) {
            throw new IllegalArgumentException("Invalid decisionKind");
        }
        if (rationale == null || rationale.isBlank() || rationale.length() > 1000) {
            throw new IllegalArgumentException("Invalid rationale");
        }
        if (decidedAt == null) {
            throw new IllegalArgumentException("decidedAt is required");
        }
        if (decidedByActorId == null || decidedByActorId <= 0) {
            throw new IllegalArgumentException("Invalid decidedByActorId");
        }
        if (workflowInstanceId != null && workflowInstanceId <= 0) {
            throw new IllegalArgumentException("Invalid workflowInstanceId");
        }
        if (riskAssessment == null) {
            throw new IllegalArgumentException("riskAssessment is required");
        }
        if (!Set.of("ACCEPT", "REJECT", "DEFER").contains(decisionKind)) {
            throw new IllegalArgumentException("Unsupported risk decision kind");
        }
        if (!"DEFER".equals(decisionKind) && workflowInstanceId == null) {
            throw new IllegalArgumentException("Binding risk decision requires workflow evidence");
        }
        if (decidedAt.isBefore(riskAssessment.getAssessedAt())) {
            throw new IllegalArgumentException("Decision predates the assessment");
        }

        this.sequence = sequence;
        this.decisionKind = decisionKind;
        this.rationale = rationale;
        this.decidedAt = decidedAt;
        this.decidedByActorId = decidedByActorId;
        this.workflowInstanceId = workflowInstanceId;
        this.riskAssessment = riskAssessment;
    }
}
