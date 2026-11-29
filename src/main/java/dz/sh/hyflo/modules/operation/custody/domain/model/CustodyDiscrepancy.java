/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : CustodyDiscrepancy
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Class
 * @Layer       : Model
 * @Module      : Modules / Operation / Custody
 * @Package     : dz.sh.hyflo.modules.operation.custody.domain.model
 *
 * @Description : Persists owner-controlled CustodyDiscrepancy business data.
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
@Table(name = "T_40_04_13", uniqueConstraints = {@UniqueConstraint(name = "T_40_04_13_UK_01", columnNames = {"F_01"})})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CustodyDiscrepancy {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "F_00")
    private Long id;

    @Size(max = 160)
    @NotBlank
    @Column(name = "F_01", nullable = false, updatable = false, length = 160)
    private String discrepancyNumber;

    @Column(name = "F_02", nullable = false, updatable = false, precision = 24, scale = 9)
    private BigDecimal differenceQuantity;

    @Size(max = 1000)
    @NotBlank
    @Column(name = "F_03", nullable = false, updatable = false, length = 1000)
    private String description;

    @Size(max = 1000)
    @Column(name = "F_04", nullable = true, updatable = false, length = 1000)
    private String rootCause;

    @Size(max = 1000)
    @Column(name = "F_05", nullable = true, updatable = false, length = 1000)
    private String resolution;

    @Column(name = "F_06", nullable = false, updatable = false)
    private Instant openedAt;

    @Column(name = "F_07", nullable = true, updatable = false)
    private Instant resolvedAt;

    @Column(name = "F_08", nullable = false, updatable = false)
    private Long measurementUnitId;

    @Column(name = "F_09", nullable = true, updatable = false)
    private Long assignedActorId;

    @Column(name = "F_10", nullable = true, updatable = false)
    private Long resolvedByActorId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_11", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_40_04_13_FK_01"))
    private CustodyReconciliation custodyReconciliation;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_12", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_40_04_13_FK_02"))
    private CustodyStatus custodyStatus;

    public CustodyDiscrepancy(String discrepancyNumber, BigDecimal differenceQuantity, String description, String rootCause, String resolution, Instant openedAt, Instant resolvedAt, Long measurementUnitId, Long assignedActorId, Long resolvedByActorId, CustodyReconciliation custodyReconciliation, CustodyStatus custodyStatus) {
        if (discrepancyNumber == null || (discrepancyNumber.isBlank() || discrepancyNumber.length() > 160)) {
            throw new IllegalArgumentException("Invalid discrepancyNumber");
        }
        if (differenceQuantity == null) {
            throw new IllegalArgumentException("differenceQuantity is required");
        }
        if (differenceQuantity != null && (differenceQuantity.stripTrailingZeros().scale() > 9 || differenceQuantity.precision() - differenceQuantity.scale() > 15)) {
            throw new IllegalArgumentException("Value exceeds storage precision for differenceQuantity");
        }
        if (description == null || (description.isBlank() || description.length() > 1000)) {
            throw new IllegalArgumentException("Invalid description");
        }
        if (rootCause != null && (rootCause.isBlank() || rootCause.length() > 1000)) {
            throw new IllegalArgumentException("Invalid rootCause");
        }
        if (resolution != null && (resolution.isBlank() || resolution.length() > 1000)) {
            throw new IllegalArgumentException("Invalid resolution");
        }
        if (openedAt == null) {
            throw new IllegalArgumentException("openedAt is required");
        }
        if (measurementUnitId == null || measurementUnitId <= 0) {
            throw new IllegalArgumentException("Invalid measurementUnitId");
        }
        if (assignedActorId != null && assignedActorId <= 0) {
            throw new IllegalArgumentException("Invalid assignedActorId");
        }
        if (resolvedByActorId != null && resolvedByActorId <= 0) {
            throw new IllegalArgumentException("Invalid resolvedByActorId");
        }
        if (custodyReconciliation == null) {
            throw new IllegalArgumentException("custodyReconciliation is required");
        }
        if (custodyStatus == null) {
            throw new IllegalArgumentException("custodyStatus is required");
        }
        if (!"DISCREPANCY".equals(custodyStatus.getScopeCode())) {
            throw new IllegalArgumentException("Incorrect status scope");
        }
        if ((resolvedAt == null) != (resolvedByActorId == null)) {
            throw new IllegalArgumentException("Paired evidence required: resolvedAt / resolvedByActorId");
        }
        if ((resolvedAt == null) != (resolution == null)) {
            throw new IllegalArgumentException("Paired evidence required: resolvedAt / resolution");
        }
        if (openedAt != null && resolvedAt != null && openedAt.compareTo(resolvedAt) > 0) {
            throw new IllegalArgumentException("Invalid order: openedAt / resolvedAt");
        }
        if (openedAt.compareTo(custodyReconciliation.getReconciledAt()) < 0) {
            throw new IllegalArgumentException("Discrepancy predates reconciliation");
        }
        this.discrepancyNumber = discrepancyNumber;
        this.differenceQuantity = differenceQuantity;
        this.description = description;
        this.rootCause = rootCause;
        this.resolution = resolution;
        this.openedAt = openedAt;
        this.resolvedAt = resolvedAt;
        this.measurementUnitId = measurementUnitId;
        this.assignedActorId = assignedActorId;
        this.resolvedByActorId = resolvedByActorId;
        this.custodyReconciliation = custodyReconciliation;
        this.custodyStatus = custodyStatus;
    }
}
