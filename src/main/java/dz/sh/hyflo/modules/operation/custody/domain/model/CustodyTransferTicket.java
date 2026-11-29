/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : CustodyTransferTicket
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Class
 * @Layer       : Model
 * @Module      : Modules / Operation / Custody
 * @Package     : dz.sh.hyflo.modules.operation.custody.domain.model
 *
 * @Description : Persists owner-controlled CustodyTransferTicket business data.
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
@Table(name = "T_40_04_10", uniqueConstraints = {@UniqueConstraint(name = "T_40_04_10_UK_01", columnNames = {"F_01"})})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CustodyTransferTicket {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "F_00")
    private Long id;

    @Size(max = 160)
    @NotBlank
    @Column(name = "F_01", nullable = false, updatable = false, length = 160)
    private String ticketNumber;

    @Column(name = "F_02", nullable = false, updatable = false)
    private Instant issuedAt;

    @Column(name = "F_03", nullable = true, updatable = false)
    private Instant approvedAt;

    @Column(name = "F_04", nullable = false, updatable = false)
    private Long issuedByActorId;

    @Column(name = "F_05", nullable = true, updatable = false)
    private Long approvedByActorId;

    @Column(name = "F_06", nullable = true, updatable = false)
    private Long workflowInstanceId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_07", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_40_04_10_FK_01"))
    private CustodyMeasurementPeriod custodyMeasurementPeriod;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_08", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_40_04_10_FK_02"))
    private CustodyQuantityCalculation custodyQuantityCalculation;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_09", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_40_04_10_FK_03"))
    private CustodyStatus custodyStatus;

    public CustodyTransferTicket(String ticketNumber, Instant issuedAt, Instant approvedAt, Long issuedByActorId, Long approvedByActorId, Long workflowInstanceId, CustodyMeasurementPeriod custodyMeasurementPeriod, CustodyQuantityCalculation custodyQuantityCalculation, CustodyStatus custodyStatus) {
        if (ticketNumber == null || (ticketNumber.isBlank() || ticketNumber.length() > 160)) {
            throw new IllegalArgumentException("Invalid ticketNumber");
        }
        if (issuedAt == null) {
            throw new IllegalArgumentException("issuedAt is required");
        }
        if (issuedByActorId == null || issuedByActorId <= 0) {
            throw new IllegalArgumentException("Invalid issuedByActorId");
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
        if (custodyQuantityCalculation == null) {
            throw new IllegalArgumentException("custodyQuantityCalculation is required");
        }
        if (custodyStatus == null) {
            throw new IllegalArgumentException("custodyStatus is required");
        }
        if (!"TICKET".equals(custodyStatus.getScopeCode())) {
            throw new IllegalArgumentException("Incorrect status scope");
        }
        if (!(custodyMeasurementPeriod == custodyQuantityCalculation.getCustodyMeasurementPeriod() || (custodyMeasurementPeriod != null && custodyQuantityCalculation.getCustodyMeasurementPeriod() != null && custodyMeasurementPeriod.getId() != null && custodyMeasurementPeriod.getId().equals(custodyQuantityCalculation.getCustodyMeasurementPeriod().getId())))) {
            throw new IllegalArgumentException("Calculation belongs to another period");
        }
        if (issuedAt.compareTo(custodyQuantityCalculation.getCalculatedAt()) < 0) {
            throw new IllegalArgumentException("Ticket predates calculation");
        }
        if ((approvedAt == null) != (approvedByActorId == null)) {
            throw new IllegalArgumentException("Paired evidence required: approvedAt / approvedByActorId");
        }
        if ((approvedAt == null) != (workflowInstanceId == null)) {
            throw new IllegalArgumentException("Paired evidence required: approvedAt / workflowInstanceId");
        }
        if (approvedAt != null && (issuedAt == null || approvedAt.compareTo(issuedAt) < 0)) {
            throw new IllegalArgumentException("Approval requires preceding evidence");
        }
        this.ticketNumber = ticketNumber;
        this.issuedAt = issuedAt;
        this.approvedAt = approvedAt;
        this.issuedByActorId = issuedByActorId;
        this.approvedByActorId = approvedByActorId;
        this.workflowInstanceId = workflowInstanceId;
        this.custodyMeasurementPeriod = custodyMeasurementPeriod;
        this.custodyQuantityCalculation = custodyQuantityCalculation;
        this.custodyStatus = custodyStatus;
    }
}
