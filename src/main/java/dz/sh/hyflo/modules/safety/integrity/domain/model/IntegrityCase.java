/**
 *
 * @Project     : HyFloAPI
 * @Product     : Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : IntegrityCase
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Class
 * @Layer       : Model
 * @Module      : Modules / Safety / Integrity
 * @Package     : dz.sh.hyflo.modules.safety.integrity.domain.model
 *
 * @Description : Stores IntegrityCase evidence and validates its local invariants.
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
@Table(name = "T_50_03_10", uniqueConstraints = {
    @UniqueConstraint(name = "T_50_03_10_UK_01", columnNames = {"F_01"})
})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class IntegrityCase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "F_00")
    private Long id;

    @Column(name = "F_01", nullable = false, updatable = false, length = 64)
    private String caseNumber;

    @Column(name = "F_02", nullable = false, updatable = false, length = 160)
    private String title;

    @Column(name = "F_03", nullable = false, updatable = false)
    private Instant openedAt;

    @Column(name = "F_04", nullable = true, updatable = false)
    private Instant closedAt;

    @Column(name = "F_05", nullable = true, updatable = false, length = 1000)
    private String closureReason;

    @Column(name = "F_06", nullable = false, updatable = false)
    private Long openedByActorId;

    @Column(name = "F_07", nullable = true, updatable = false)
    private Long closedByActorId;

    @Column(name = "F_08", nullable = true, updatable = false)
    private Long workflowInstanceId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_09", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_50_03_10_FK_01"))
    private IntegrityAssessment integrityAssessment;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_10", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_50_03_10_FK_02"))
    private IntegrityClassification integrityClassification;

    public IntegrityCase(String caseNumber, String title, Instant openedAt, Instant closedAt, String closureReason,
            Long openedByActorId, Long closedByActorId, Long workflowInstanceId,
            IntegrityAssessment integrityAssessment, IntegrityClassification integrityClassification) {
        caseNumber = caseNumber == null ? null : caseNumber.strip().toUpperCase(Locale.ROOT);
        if (caseNumber == null || !caseNumber.matches("[A-Z][A-Z0-9_.-]{0,63}")) {
            throw new IllegalArgumentException("Invalid caseNumber");
        }
        if (title == null || title.isBlank() || title.length() > 160) {
            throw new IllegalArgumentException("Invalid title");
        }
        if (openedAt == null) {
            throw new IllegalArgumentException("openedAt is required");
        }
        if (closureReason != null && (closureReason.isBlank() || closureReason.length() > 1000)) {
            throw new IllegalArgumentException("Invalid closureReason");
        }
        if (openedByActorId == null || openedByActorId <= 0) {
            throw new IllegalArgumentException("Invalid openedByActorId");
        }
        if (closedByActorId != null && closedByActorId <= 0) {
            throw new IllegalArgumentException("Invalid closedByActorId");
        }
        if (workflowInstanceId != null && workflowInstanceId <= 0) {
            throw new IllegalArgumentException("Invalid workflowInstanceId");
        }
        if (integrityAssessment == null) {
            throw new IllegalArgumentException("integrityAssessment is required");
        }
        if (integrityClassification == null) {
            throw new IllegalArgumentException("integrityClassification is required");
        }
        if (!"CASE_STATUS".equals(integrityClassification.getScopeCode())) {
            throw new IllegalArgumentException("integrityClassification must have scope CASE_STATUS");
        }
        if ((closedAt == null) != (closedByActorId == null)
                || (closedAt == null) != (workflowInstanceId == null)
                || (closedAt == null) != (closureReason == null)) {
            throw new IllegalArgumentException("Case closure requires time, reason, actor and workflow");
        }
        if (openedAt.isBefore(integrityAssessment.getAssessedAt()) || (closedAt != null && closedAt.isBefore(openedAt))) {
            throw new IllegalArgumentException("Invalid integrity case chronology");
        }

        this.caseNumber = caseNumber;
        this.title = title;
        this.openedAt = openedAt;
        this.closedAt = closedAt;
        this.closureReason = closureReason;
        this.openedByActorId = openedByActorId;
        this.closedByActorId = closedByActorId;
        this.workflowInstanceId = workflowInstanceId;
        this.integrityAssessment = integrityAssessment;
        this.integrityClassification = integrityClassification;
    }
}
