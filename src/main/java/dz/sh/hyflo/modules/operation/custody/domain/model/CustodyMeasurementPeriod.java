/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : CustodyMeasurementPeriod
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Class
 * @Layer       : Model
 * @Module      : Modules / Operation / Custody
 * @Package     : dz.sh.hyflo.modules.operation.custody.domain.model
 *
 * @Description : Persists owner-controlled CustodyMeasurementPeriod business data.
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
@Table(name = "T_40_04_07", uniqueConstraints = {@UniqueConstraint(name = "T_40_04_07_UK_01", columnNames = {"F_09", "F_01"})})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CustodyMeasurementPeriod {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "F_00")
    private Long id;

    @Size(max = 64)
    @NotBlank
    @Column(name = "F_01", nullable = false, updatable = false, length = 64)
    private String periodCode;

    @Column(name = "F_02", nullable = false, updatable = false)
    private Instant periodStart;

    @Column(name = "F_03", nullable = false, updatable = false)
    private Instant periodEnd;

    @Column(name = "F_04", nullable = true, updatable = false)
    private Instant lockedAt;

    @Column(name = "F_05", nullable = true, updatable = false)
    private Instant approvedAt;

    @Column(name = "F_06", nullable = true, updatable = false)
    private Long lockedByActorId;

    @Column(name = "F_07", nullable = true, updatable = false)
    private Long approvedByActorId;

    @Column(name = "F_08", nullable = true, updatable = false)
    private Long workflowInstanceId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_09", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_40_04_07_FK_01"))
    private CustodyAgreement custodyAgreement;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_10", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_40_04_07_FK_02"))
    private CustodyStatus custodyStatus;

    public CustodyMeasurementPeriod(String periodCode, Instant periodStart, Instant periodEnd, Instant lockedAt, Instant approvedAt, Long lockedByActorId, Long approvedByActorId, Long workflowInstanceId, CustodyAgreement custodyAgreement, CustodyStatus custodyStatus) {
        if (periodCode != null) {
            periodCode = periodCode.strip().toUpperCase(Locale.ROOT);
        }
        if (periodCode == null || (periodCode.isBlank() || periodCode.length() > 64)) {
            throw new IllegalArgumentException("Invalid periodCode");
        }
        if (periodCode != null && !periodCode.matches("[A-Z][A-Z0-9_.-]{0,63}")) {
            throw new IllegalArgumentException("Invalid stable periodCode");
        }
        if (periodStart == null) {
            throw new IllegalArgumentException("periodStart is required");
        }
        if (periodEnd == null) {
            throw new IllegalArgumentException("periodEnd is required");
        }
        if (lockedByActorId != null && lockedByActorId <= 0) {
            throw new IllegalArgumentException("Invalid lockedByActorId");
        }
        if (approvedByActorId != null && approvedByActorId <= 0) {
            throw new IllegalArgumentException("Invalid approvedByActorId");
        }
        if (workflowInstanceId != null && workflowInstanceId <= 0) {
            throw new IllegalArgumentException("Invalid workflowInstanceId");
        }
        if (custodyAgreement == null) {
            throw new IllegalArgumentException("custodyAgreement is required");
        }
        if (custodyStatus == null) {
            throw new IllegalArgumentException("custodyStatus is required");
        }
        if (!"PERIOD".equals(custodyStatus.getScopeCode())) {
            throw new IllegalArgumentException("Incorrect status scope");
        }
        if (periodStart != null && periodEnd != null && periodStart.compareTo(periodEnd) >= 0) {
            throw new IllegalArgumentException("Invalid order: periodStart / periodEnd");
        }
        if (periodStart != null && custodyAgreement.getValidFrom() != null && periodStart.compareTo(custodyAgreement.getValidFrom()) < 0 || custodyAgreement.getValidTo() != null && (periodEnd == null || periodEnd.compareTo(custodyAgreement.getValidTo()) > 0)) {
            throw new IllegalArgumentException("Interval outside parent validity");
        }
        if ((lockedAt == null) != (lockedByActorId == null)) {
            throw new IllegalArgumentException("Paired evidence required: lockedAt / lockedByActorId");
        }
        if ((approvedAt == null) != (approvedByActorId == null)) {
            throw new IllegalArgumentException("Paired evidence required: approvedAt / approvedByActorId");
        }
        if ((approvedAt == null) != (workflowInstanceId == null)) {
            throw new IllegalArgumentException("Paired evidence required: approvedAt / workflowInstanceId");
        }
        if (approvedAt != null && (lockedAt == null || approvedAt.compareTo(lockedAt) < 0)) {
            throw new IllegalArgumentException("Approval requires preceding evidence");
        }
        if (lockedAt != null && lockedAt.compareTo(periodEnd) < 0) {
            throw new IllegalArgumentException("Lock predates period end");
        }
        this.periodCode = periodCode;
        this.periodStart = periodStart;
        this.periodEnd = periodEnd;
        this.lockedAt = lockedAt;
        this.approvedAt = approvedAt;
        this.lockedByActorId = lockedByActorId;
        this.approvedByActorId = approvedByActorId;
        this.workflowInstanceId = workflowInstanceId;
        this.custodyAgreement = custodyAgreement;
        this.custodyStatus = custodyStatus;
    }
}
