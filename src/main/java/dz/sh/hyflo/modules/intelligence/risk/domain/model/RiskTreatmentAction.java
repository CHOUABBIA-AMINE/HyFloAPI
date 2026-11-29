/**
 *
 * @Project     : HyFloAPI
 * @Product     : Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : RiskTreatmentAction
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
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "T_60_02_07", uniqueConstraints = {
    @UniqueConstraint(name = "T_60_02_07_UK_01", columnNames = {"F_08", "F_01"})
})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class RiskTreatmentAction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "F_00")
    private Long id;

    @Column(name = "F_01", nullable = false, updatable = false)
    private int sequence;

    @Column(name = "F_02", nullable = false, updatable = false, length = 1000)
    private String actionSummary;

    @Column(name = "F_03", nullable = false, updatable = false)
    private Instant proposedAt;

    @Column(name = "F_04", nullable = true, updatable = false)
    private Instant dueAt;

    @Column(name = "F_05", nullable = false, updatable = false)
    private Long proposedByActorId;

    @Column(name = "F_06", nullable = false, updatable = false)
    private Long responsibleOrganizationUnitId;

    @Column(name = "F_07", nullable = true, updatable = false)
    private Long maintenanceWorkOrderId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_08", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_60_02_07_FK_01"))
    private RiskAssessment riskAssessment;

    public RiskTreatmentAction(int sequence, String actionSummary, Instant proposedAt, Instant dueAt,
            Long proposedByActorId, Long responsibleOrganizationUnitId, Long maintenanceWorkOrderId,
            RiskAssessment riskAssessment) {
        if (sequence <= 0) {
            throw new IllegalArgumentException("Invalid sequence");
        }
        if (actionSummary == null || actionSummary.isBlank() || actionSummary.length() > 1000) {
            throw new IllegalArgumentException("Invalid actionSummary");
        }
        if (proposedAt == null) {
            throw new IllegalArgumentException("proposedAt is required");
        }
        if (proposedByActorId == null || proposedByActorId <= 0) {
            throw new IllegalArgumentException("Invalid proposedByActorId");
        }
        if (responsibleOrganizationUnitId == null || responsibleOrganizationUnitId <= 0) {
            throw new IllegalArgumentException("Invalid responsibleOrganizationUnitId");
        }
        if (maintenanceWorkOrderId != null && maintenanceWorkOrderId <= 0) {
            throw new IllegalArgumentException("Invalid maintenanceWorkOrderId");
        }
        if (riskAssessment == null) {
            throw new IllegalArgumentException("riskAssessment is required");
        }
        if (proposedAt.isBefore(riskAssessment.getAssessedAt()) || (dueAt != null && dueAt.isBefore(proposedAt))) {
            throw new IllegalArgumentException("Invalid treatment chronology");
        }

        this.sequence = sequence;
        this.actionSummary = actionSummary;
        this.proposedAt = proposedAt;
        this.dueAt = dueAt;
        this.proposedByActorId = proposedByActorId;
        this.responsibleOrganizationUnitId = responsibleOrganizationUnitId;
        this.maintenanceWorkOrderId = maintenanceWorkOrderId;
        this.riskAssessment = riskAssessment;
    }
}
