/**
 *
 * @Project     : HyFloAPI
 * @Product     : Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : LeakCaseDecision
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Class
 * @Layer       : Model
 * @Module      : Modules / Safety / Leakdetection
 * @Package     : dz.sh.hyflo.modules.safety.leakdetection.domain.model
 *
 * @Description : Stores LeakCaseDecision evidence and validates its local invariants.
 */

package dz.sh.hyflo.modules.safety.leakdetection.domain.model;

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
@Table(name = "T_50_04_06", uniqueConstraints = {
    @UniqueConstraint(name = "T_50_04_06_UK_01", columnNames = {"F_10", "F_01"})
})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class LeakCaseDecision {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "F_00")
    private Long id;

    @Column(name = "F_01", nullable = false, updatable = false)
    private int sequence;

    @Column(name = "F_02", nullable = false, updatable = false)
    private Instant decidedAt;

    @Column(name = "F_03", nullable = false, updatable = false, length = 1000)
    private String reason;

    @Column(name = "F_04", nullable = false, updatable = false, length = 64)
    private String decisionKind;

    @Column(name = "F_05", nullable = false, updatable = false)
    private Long decidedByActorId;

    @Column(name = "F_06", nullable = true, updatable = false)
    private Long workflowInstanceId;

    @Column(name = "F_07", nullable = true, updatable = false)
    private Long alarmId;

    @Column(name = "F_08", nullable = true, updatable = false)
    private Long incidentId;

    @Column(name = "F_09", nullable = true, updatable = false)
    private Long evidenceDocumentVersionId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_10", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_50_04_06_FK_01"))
    private LeakDetectionCase leakDetectionCase;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_11", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_50_04_06_FK_02"))
    private LeakClassification leakClassification;

    public LeakCaseDecision(int sequence, Instant decidedAt, String reason, String decisionKind,
            Long decidedByActorId, Long workflowInstanceId, Long alarmId, Long incidentId,
            Long evidenceDocumentVersionId, LeakDetectionCase leakDetectionCase,
            LeakClassification leakClassification) {
        if (sequence <= 0) {
            throw new IllegalArgumentException("Invalid sequence");
        }
        if (decidedAt == null) {
            throw new IllegalArgumentException("decidedAt is required");
        }
        if (reason == null || reason.isBlank() || reason.length() > 1000) {
            throw new IllegalArgumentException("Invalid reason");
        }
        decisionKind = decisionKind == null ? null : decisionKind.strip().toUpperCase(Locale.ROOT);
        if (decisionKind == null || !decisionKind.matches("[A-Z][A-Z0-9_.-]{0,63}")) {
            throw new IllegalArgumentException("Invalid decisionKind");
        }
        if (!Set.of("VERIFY", "DISMISS", "ESCALATE", "CLOSE").contains(decisionKind)) {
            throw new IllegalArgumentException("Unsupported decisionKind");
        }
        if (decidedByActorId == null || decidedByActorId <= 0) {
            throw new IllegalArgumentException("Invalid decidedByActorId");
        }
        if (workflowInstanceId != null && workflowInstanceId <= 0) {
            throw new IllegalArgumentException("Invalid workflowInstanceId");
        }
        if (alarmId != null && alarmId <= 0) {
            throw new IllegalArgumentException("Invalid alarmId");
        }
        if (incidentId != null && incidentId <= 0) {
            throw new IllegalArgumentException("Invalid incidentId");
        }
        if (evidenceDocumentVersionId != null && evidenceDocumentVersionId <= 0) {
            throw new IllegalArgumentException("Invalid evidenceDocumentVersionId");
        }
        if (leakDetectionCase == null) {
            throw new IllegalArgumentException("leakDetectionCase is required");
        }
        if (leakClassification == null) {
            throw new IllegalArgumentException("leakClassification is required");
        }
        if (!"CASE_STATUS".equals(leakClassification.getScopeCode())) {
            throw new IllegalArgumentException("leakClassification must have scope CASE_STATUS");
        }
        if (decidedAt.isBefore(leakDetectionCase.getOpenedAt())) {
            throw new IllegalArgumentException("Decision predates case");
        }
        if (decisionKind.equals("ESCALATE") ? (alarmId == null) == (incidentId == null) : alarmId != null
                || incidentId != null) {
            throw new IllegalArgumentException("Only escalation requires exactly one alarm or incident");
        }
        if (!decisionKind.equals("VERIFY") && workflowInstanceId == null) {
            throw new IllegalArgumentException("Decision requires workflow evidence");
        }

        this.sequence = sequence;
        this.decidedAt = decidedAt;
        this.reason = reason;
        this.decisionKind = decisionKind;
        this.decidedByActorId = decidedByActorId;
        this.workflowInstanceId = workflowInstanceId;
        this.alarmId = alarmId;
        this.incidentId = incidentId;
        this.evidenceDocumentVersionId = evidenceDocumentVersionId;
        this.leakDetectionCase = leakDetectionCase;
        this.leakClassification = leakClassification;
    }
}
