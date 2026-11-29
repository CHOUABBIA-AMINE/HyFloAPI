/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : PlanRevision
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Class
 * @Layer       : Model
 * @Module      : Modules / Operation / Planning
 * @Package     : dz.sh.hyflo.modules.operation.planning.domain.model
 *
 * @Description : Persists owner-controlled PlanRevision business data.
 */

package dz.sh.hyflo.modules.operation.planning.domain.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Locale;
import java.util.Set;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "T_40_03_04", uniqueConstraints = {@UniqueConstraint(name = "T_40_03_04_UK_01", columnNames = {"F_12", "F_01"})})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PlanRevision {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "F_00")
    private Long id;

    @Column(name = "F_01", nullable = false, updatable = false)
    private int revisionNumber;

    @Size(max = 64)
    @Column(name = "F_02", nullable = true, updatable = false, length = 64)
    private String scenarioCode;

    @Size(max = 1000)
    @Column(name = "F_03", nullable = true, updatable = false, length = 1000)
    private String notes;

    @Size(max = 1000)
    @Column(name = "F_04", nullable = true, updatable = false, length = 1000)
    private String changeReason;

    @Column(name = "F_05", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "F_06", nullable = true, updatable = false)
    private Instant submittedAt;

    @Column(name = "F_07", nullable = true, updatable = false)
    private Instant approvedAt;

    @Column(name = "F_08", nullable = false, updatable = false)
    private Long createdByActorId;

    @Column(name = "F_09", nullable = true, updatable = false)
    private Long submittedByActorId;

    @Column(name = "F_10", nullable = true, updatable = false)
    private Long approvedByActorId;

    @Column(name = "F_11", nullable = true, updatable = false)
    private Long workflowInstanceId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_12", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_40_03_04_FK_01"))
    private OperationalPlan operationalPlan;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_13", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_40_03_04_FK_02"))
    private PlanStatus planStatus;

    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "F_14", referencedColumnName = "F_00", nullable = true, updatable = false, foreignKey = @ForeignKey(name = "T_40_03_04_FK_03"))
    private PlanRevision previousPlanRevision;

    public PlanRevision(int revisionNumber, String scenarioCode, String notes, String changeReason, Instant createdAt, Instant submittedAt, Instant approvedAt, Long createdByActorId, Long submittedByActorId, Long approvedByActorId, Long workflowInstanceId, OperationalPlan operationalPlan, PlanStatus planStatus, PlanRevision previousPlanRevision) {
        if (revisionNumber <= 0) {
            throw new IllegalArgumentException("Invalid revisionNumber");
        }
        if (scenarioCode != null) {
            scenarioCode = scenarioCode.strip().toUpperCase(Locale.ROOT);
        }
        if (scenarioCode != null && (scenarioCode.isBlank() || scenarioCode.length() > 64)) {
            throw new IllegalArgumentException("Invalid scenarioCode");
        }
        if (scenarioCode != null && !scenarioCode.matches("[A-Z][A-Z0-9_.-]{0,63}")) {
            throw new IllegalArgumentException("Invalid stable scenarioCode");
        }
        if (notes != null && (notes.isBlank() || notes.length() > 1000)) {
            throw new IllegalArgumentException("Invalid notes");
        }
        if (changeReason != null && (changeReason.isBlank() || changeReason.length() > 1000)) {
            throw new IllegalArgumentException("Invalid changeReason");
        }
        if (createdAt == null) {
            throw new IllegalArgumentException("createdAt is required");
        }
        if (createdByActorId == null || createdByActorId <= 0) {
            throw new IllegalArgumentException("Invalid createdByActorId");
        }
        if (submittedByActorId != null && submittedByActorId <= 0) {
            throw new IllegalArgumentException("Invalid submittedByActorId");
        }
        if (approvedByActorId != null && approvedByActorId <= 0) {
            throw new IllegalArgumentException("Invalid approvedByActorId");
        }
        if (workflowInstanceId != null && workflowInstanceId <= 0) {
            throw new IllegalArgumentException("Invalid workflowInstanceId");
        }
        if (operationalPlan == null) {
            throw new IllegalArgumentException("operationalPlan is required");
        }
        if (planStatus == null) {
            throw new IllegalArgumentException("planStatus is required");
        }
        if (previousPlanRevision != null && (!(operationalPlan == previousPlanRevision.getOperationalPlan() || (operationalPlan != null && previousPlanRevision.getOperationalPlan() != null && operationalPlan.getId() != null && operationalPlan.getId().equals(previousPlanRevision.getOperationalPlan().getId()))) || previousPlanRevision.getRevisionNumber() >= revisionNumber)) {
            throw new IllegalArgumentException("Invalid predecessor revision");
        }
        if ((submittedAt == null) != (submittedByActorId == null)) {
            throw new IllegalArgumentException("Paired evidence required: submittedAt / submittedByActorId");
        }
        if (createdAt != null && submittedAt != null && createdAt.compareTo(submittedAt) > 0) {
            throw new IllegalArgumentException("Invalid order: createdAt / submittedAt");
        }
        if ((approvedAt == null) != (approvedByActorId == null)) {
            throw new IllegalArgumentException("Paired evidence required: approvedAt / approvedByActorId");
        }
        if ((approvedAt == null) != (workflowInstanceId == null)) {
            throw new IllegalArgumentException("Paired evidence required: approvedAt / workflowInstanceId");
        }
        if (approvedAt != null && (submittedAt == null || approvedAt.compareTo(submittedAt) < 0)) {
            throw new IllegalArgumentException("Approval requires preceding evidence");
        }
        this.revisionNumber = revisionNumber;
        this.scenarioCode = scenarioCode;
        this.notes = notes;
        this.changeReason = changeReason;
        this.createdAt = createdAt;
        this.submittedAt = submittedAt;
        this.approvedAt = approvedAt;
        this.createdByActorId = createdByActorId;
        this.submittedByActorId = submittedByActorId;
        this.approvedByActorId = approvedByActorId;
        this.workflowInstanceId = workflowInstanceId;
        this.operationalPlan = operationalPlan;
        this.planStatus = planStatus;
        this.previousPlanRevision = previousPlanRevision;
    }
}
