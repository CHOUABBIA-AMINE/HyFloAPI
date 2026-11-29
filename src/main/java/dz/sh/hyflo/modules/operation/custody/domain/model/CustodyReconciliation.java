/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : CustodyReconciliation
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Class
 * @Layer       : Model
 * @Module      : Modules / Operation / Custody
 * @Package     : dz.sh.hyflo.modules.operation.custody.domain.model
 *
 * @Description : Persists owner-controlled CustodyReconciliation business data.
 */

package dz.sh.hyflo.modules.operation.custody.domain.model;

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
@Table(name = "T_40_04_12", uniqueConstraints = {@UniqueConstraint(name = "T_40_04_12_UK_01", columnNames = {"F_01"})})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CustodyReconciliation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "F_00")
    private Long id;

    @Size(max = 160)
    @NotBlank
    @Column(name = "F_01", nullable = false, updatable = false, length = 160)
    private String reconciliationNumber;

    @Column(name = "F_02", nullable = false, updatable = false, precision = 24, scale = 9)
    private BigDecimal totalTicketQuantity;

    @Column(name = "F_03", nullable = false, updatable = false, precision = 24, scale = 9)
    private BigDecimal totalMeasuredQuantity;

    @Column(name = "F_04", nullable = false, updatable = false, precision = 24, scale = 9)
    private BigDecimal differenceQuantity;

    @Column(name = "F_05", nullable = true, updatable = false, precision = 24, scale = 9)
    private BigDecimal differencePercent;

    @Column(name = "F_06", nullable = false, updatable = false)
    private Instant reconciledAt;

    @Column(name = "F_07", nullable = true, updatable = false)
    private Instant approvedAt;

    @Column(name = "F_08", nullable = false, updatable = false)
    private Long measurementUnitId;

    @Column(name = "F_09", nullable = false, updatable = false)
    private Long reconciledByActorId;

    @Column(name = "F_10", nullable = true, updatable = false)
    private Long approvedByActorId;

    @Column(name = "F_11", nullable = true, updatable = false)
    private Long workflowInstanceId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_12", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_40_04_12_FK_01"))
    private CustodyMeasurementPeriod custodyMeasurementPeriod;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_13", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_40_04_12_FK_02"))
    private CustodyStatus custodyStatus;

    public CustodyReconciliation(String reconciliationNumber, BigDecimal totalTicketQuantity, BigDecimal totalMeasuredQuantity, BigDecimal differenceQuantity, BigDecimal differencePercent, Instant reconciledAt, Instant approvedAt, Long measurementUnitId, Long reconciledByActorId, Long approvedByActorId, Long workflowInstanceId, CustodyMeasurementPeriod custodyMeasurementPeriod, CustodyStatus custodyStatus) {
        if (reconciliationNumber == null || (reconciliationNumber.isBlank() || reconciliationNumber.length() > 160)) {
            throw new IllegalArgumentException("Invalid reconciliationNumber");
        }
        if (totalTicketQuantity == null) {
            throw new IllegalArgumentException("totalTicketQuantity is required");
        }
        if (totalTicketQuantity != null && (totalTicketQuantity.stripTrailingZeros().scale() > 9 || totalTicketQuantity.precision() - totalTicketQuantity.scale() > 15)) {
            throw new IllegalArgumentException("Value exceeds storage precision for totalTicketQuantity");
        }
        if (totalMeasuredQuantity == null) {
            throw new IllegalArgumentException("totalMeasuredQuantity is required");
        }
        if (totalMeasuredQuantity != null && (totalMeasuredQuantity.stripTrailingZeros().scale() > 9 || totalMeasuredQuantity.precision() - totalMeasuredQuantity.scale() > 15)) {
            throw new IllegalArgumentException("Value exceeds storage precision for totalMeasuredQuantity");
        }
        if (differenceQuantity == null) {
            throw new IllegalArgumentException("differenceQuantity is required");
        }
        if (differenceQuantity != null && (differenceQuantity.stripTrailingZeros().scale() > 9 || differenceQuantity.precision() - differenceQuantity.scale() > 15)) {
            throw new IllegalArgumentException("Value exceeds storage precision for differenceQuantity");
        }
        if (differencePercent != null && (differencePercent.stripTrailingZeros().scale() > 9 || differencePercent.precision() - differencePercent.scale() > 15)) {
            throw new IllegalArgumentException("Value exceeds storage precision for differencePercent");
        }
        if (reconciledAt == null) {
            throw new IllegalArgumentException("reconciledAt is required");
        }
        if (measurementUnitId == null || measurementUnitId <= 0) {
            throw new IllegalArgumentException("Invalid measurementUnitId");
        }
        if (reconciledByActorId == null || reconciledByActorId <= 0) {
            throw new IllegalArgumentException("Invalid reconciledByActorId");
        }
        if (approvedByActorId != null && approvedByActorId <= 0) {
            throw new IllegalArgumentException("Invalid approvedByActorId");
        }
        if (workflowInstanceId != null && workflowInstanceId <= 0) {
            throw new IllegalArgumentException("Invalid workflowInstanceId");
        }
        if (custodyMeasurementPeriod == null) {
            throw new IllegalArgumentException("custodyMeasurementPeriod is required");
        }
        if (custodyStatus == null) {
            throw new IllegalArgumentException("custodyStatus is required");
        }
        if (!"RECONCILIATION".equals(custodyStatus.getScopeCode())) {
            throw new IllegalArgumentException("Incorrect status scope");
        }
        if (totalTicketQuantity.subtract(totalMeasuredQuantity).compareTo(differenceQuantity) != 0) {
            throw new IllegalArgumentException("Inconsistent difference");
        }
        if (totalMeasuredQuantity.signum() == 0 && differencePercent != null) {
            throw new IllegalArgumentException("Percentage undefined for zero denominator");
        }
        if (differencePercent != null && totalMeasuredQuantity.signum() != 0 && totalTicketQuantity.subtract(totalMeasuredQuantity).multiply(BigDecimal.valueOf(100)).divide(totalMeasuredQuantity, 9, java.math.RoundingMode.HALF_UP).compareTo(differencePercent) != 0) {
            throw new IllegalArgumentException("Inconsistent difference percentage");
        }
        if ((approvedAt == null) != (approvedByActorId == null)) {
            throw new IllegalArgumentException("Paired evidence required: approvedAt / approvedByActorId");
        }
        if ((approvedAt == null) != (workflowInstanceId == null)) {
            throw new IllegalArgumentException("Paired evidence required: approvedAt / workflowInstanceId");
        }
        if (approvedAt != null && (reconciledAt == null || approvedAt.compareTo(reconciledAt) < 0)) {
            throw new IllegalArgumentException("Approval requires preceding evidence");
        }
        if (reconciledAt.compareTo(custodyMeasurementPeriod.getPeriodEnd()) < 0) {
            throw new IllegalArgumentException("Reconciliation predates period end");
        }
        this.reconciliationNumber = reconciliationNumber;
        this.totalTicketQuantity = totalTicketQuantity;
        this.totalMeasuredQuantity = totalMeasuredQuantity;
        this.differenceQuantity = differenceQuantity;
        this.differencePercent = differencePercent;
        this.reconciledAt = reconciledAt;
        this.approvedAt = approvedAt;
        this.measurementUnitId = measurementUnitId;
        this.reconciledByActorId = reconciledByActorId;
        this.approvedByActorId = approvedByActorId;
        this.workflowInstanceId = workflowInstanceId;
        this.custodyMeasurementPeriod = custodyMeasurementPeriod;
        this.custodyStatus = custodyStatus;
    }
}
