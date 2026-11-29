/**
 *
 * @Project     : HyFloAPI
 * @Product     : Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : HseCorrectivePreventiveAction
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Class
 * @Layer       : Model
 * @Module      : Modules / Safety / Hse
 * @Package     : dz.sh.hyflo.modules.safety.hse.domain.model
 *
 * @Description : Stores HseCorrectivePreventiveAction evidence and validates its local invariants.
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
import java.util.Set;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "T_50_05_03", uniqueConstraints = {
    @UniqueConstraint(name = "T_50_05_03_UK_01", columnNames = {"F_13", "F_01"})
})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class HseCorrectivePreventiveAction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "F_00")
    private Long id;

    @Column(name = "F_01", nullable = false, updatable = false)
    private int sequence;

    @Column(name = "F_02", nullable = false, updatable = false, length = 64)
    private String actionKind;

    @Column(name = "F_03", nullable = false, updatable = false, length = 1000)
    private String description;

    @Column(name = "F_04", nullable = false, updatable = false)
    private Instant assignedAt;

    @Column(name = "F_05", nullable = true, updatable = false)
    private Instant dueAt;

    @Column(name = "F_06", nullable = true, updatable = false)
    private Instant completedAt;

    @Column(name = "F_07", nullable = true, updatable = false)
    private Instant verifiedAt;

    @Column(name = "F_08", nullable = true, updatable = false, length = 1000)
    private String verificationSummary;

    @Column(name = "F_09", nullable = false, updatable = false)
    private Long assignedActorId;

    @Column(name = "F_10", nullable = true, updatable = false)
    private Long completedByActorId;

    @Column(name = "F_11", nullable = true, updatable = false)
    private Long verifiedByActorId;

    @Column(name = "F_12", nullable = true, updatable = false)
    private Long verificationDocumentVersionId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_13", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_50_05_03_FK_01"))
    private HseCase hseCase;

    public HseCorrectivePreventiveAction(int sequence, String actionKind, String description, Instant assignedAt,
            Instant dueAt, Instant completedAt, Instant verifiedAt, String verificationSummary,
            Long assignedActorId, Long completedByActorId, Long verifiedByActorId,
            Long verificationDocumentVersionId, HseCase hseCase) {
        if (sequence <= 0) {
            throw new IllegalArgumentException("Invalid sequence");
        }
        actionKind = actionKind == null ? null : actionKind.strip().toUpperCase(Locale.ROOT);
        if (actionKind == null || !actionKind.matches("[A-Z][A-Z0-9_.-]{0,63}")) {
            throw new IllegalArgumentException("Invalid actionKind");
        }
        if (!Set.of("CORRECTIVE", "PREVENTIVE").contains(actionKind)) {
            throw new IllegalArgumentException("Unsupported actionKind");
        }
        if (description == null || description.isBlank() || description.length() > 1000) {
            throw new IllegalArgumentException("Invalid description");
        }
        if (assignedAt == null) {
            throw new IllegalArgumentException("assignedAt is required");
        }
        if (verificationSummary != null && (verificationSummary.isBlank() || verificationSummary.length() > 1000)) {
            throw new IllegalArgumentException("Invalid verificationSummary");
        }
        if (assignedActorId == null || assignedActorId <= 0) {
            throw new IllegalArgumentException("Invalid assignedActorId");
        }
        if (completedByActorId != null && completedByActorId <= 0) {
            throw new IllegalArgumentException("Invalid completedByActorId");
        }
        if (verifiedByActorId != null && verifiedByActorId <= 0) {
            throw new IllegalArgumentException("Invalid verifiedByActorId");
        }
        if (verificationDocumentVersionId != null && verificationDocumentVersionId <= 0) {
            throw new IllegalArgumentException("Invalid verificationDocumentVersionId");
        }
        if (hseCase == null) {
            throw new IllegalArgumentException("hseCase is required");
        }
        if ((completedAt == null) != (completedByActorId == null)) {
            throw new IllegalArgumentException("Action completion requires time and actor");
        }
        if ((verifiedAt == null) != (verifiedByActorId == null)
                || (verifiedAt == null) != (verificationSummary == null)
                || (verifiedAt == null) != (verificationDocumentVersionId == null)) {
            throw new IllegalArgumentException("Verification requires time, actor, evidence and summary");
        }
        if (assignedAt.isBefore(hseCase.getReportedAt())
                || (dueAt != null
                && dueAt.isBefore(assignedAt))
                || (completedAt != null
                && completedAt.isBefore(assignedAt))) {
            throw new IllegalArgumentException("Invalid corrective action chronology");
        }
        if (verifiedAt != null
                && (completedAt == null
                || verifiedAt.isBefore(completedAt)
                || verifiedByActorId.equals(completedByActorId))) {
            throw new IllegalArgumentException("Verification requires a completed action and independent verifier");
        }

        this.sequence = sequence;
        this.actionKind = actionKind;
        this.description = description;
        this.assignedAt = assignedAt;
        this.dueAt = dueAt;
        this.completedAt = completedAt;
        this.verifiedAt = verifiedAt;
        this.verificationSummary = verificationSummary;
        this.assignedActorId = assignedActorId;
        this.completedByActorId = completedByActorId;
        this.verifiedByActorId = verifiedByActorId;
        this.verificationDocumentVersionId = verificationDocumentVersionId;
        this.hseCase = hseCase;
    }
}
