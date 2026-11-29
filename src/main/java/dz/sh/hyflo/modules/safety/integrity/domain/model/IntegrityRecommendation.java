/**
 *
 * @Project     : HyFloAPI
 * @Product     : Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : IntegrityRecommendation
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Class
 * @Layer       : Model
 * @Module      : Modules / Safety / Integrity
 * @Package     : dz.sh.hyflo.modules.safety.integrity.domain.model
 *
 * @Description : Stores IntegrityRecommendation evidence and validates its local invariants.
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
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "T_50_03_09", uniqueConstraints = {
    @UniqueConstraint(name = "T_50_03_09_UK_01", columnNames = {"F_07", "F_01"})
})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class IntegrityRecommendation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "F_00")
    private Long id;

    @Column(name = "F_01", nullable = false, updatable = false)
    private int sequence;

    @Column(name = "F_02", nullable = false, updatable = false, length = 1000)
    private String recommendation;

    @Column(name = "F_03", nullable = false, updatable = false)
    private Instant recordedAt;

    @Column(name = "F_04", nullable = true, updatable = false)
    private Instant dueAt;

    @Column(name = "F_05", nullable = false, updatable = false)
    private Long recordedByActorId;

    @Column(name = "F_06", nullable = true, updatable = false)
    private Long maintenanceWorkOrderId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_07", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_50_03_09_FK_01"))
    private IntegrityAssessment integrityAssessment;

    public IntegrityRecommendation(int sequence, String recommendation, Instant recordedAt, Instant dueAt,
            Long recordedByActorId, Long maintenanceWorkOrderId, IntegrityAssessment integrityAssessment) {
        if (sequence <= 0) {
            throw new IllegalArgumentException("Invalid sequence");
        }
        if (recommendation == null || recommendation.isBlank() || recommendation.length() > 1000) {
            throw new IllegalArgumentException("Invalid recommendation");
        }
        if (recordedAt == null) {
            throw new IllegalArgumentException("recordedAt is required");
        }
        if (recordedByActorId == null || recordedByActorId <= 0) {
            throw new IllegalArgumentException("Invalid recordedByActorId");
        }
        if (maintenanceWorkOrderId != null && maintenanceWorkOrderId <= 0) {
            throw new IllegalArgumentException("Invalid maintenanceWorkOrderId");
        }
        if (integrityAssessment == null) {
            throw new IllegalArgumentException("integrityAssessment is required");
        }
        if (recordedAt.isBefore(integrityAssessment.getAssessedAt()) || (dueAt != null && dueAt.isBefore(recordedAt))) {
            throw new IllegalArgumentException("Invalid recommendation chronology");
        }

        this.sequence = sequence;
        this.recommendation = recommendation;
        this.recordedAt = recordedAt;
        this.dueAt = dueAt;
        this.recordedByActorId = recordedByActorId;
        this.maintenanceWorkOrderId = maintenanceWorkOrderId;
        this.integrityAssessment = integrityAssessment;
    }
}
