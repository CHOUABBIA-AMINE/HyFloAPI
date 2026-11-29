/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : PlanConstraint
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Class
 * @Layer       : Model
 * @Module      : Modules / Operation / Planning
 * @Package     : dz.sh.hyflo.modules.operation.planning.domain.model
 *
 * @Description : Persists owner-controlled PlanConstraint business data.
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
@Table(name = "T_40_03_06")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PlanConstraint {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "F_00")
    private Long id;

    @Size(max = 64)
    @NotBlank
    @Column(name = "F_01", nullable = false, updatable = false, length = 64)
    private String constraintCode;

    @Size(max = 64)
    @NotBlank
    @Column(name = "F_02", nullable = false, updatable = false, length = 64)
    private String targetTypeCode;

    @Size(max = 1000)
    @NotBlank
    @Column(name = "F_03", nullable = false, updatable = false, length = 1000)
    private String description;

    @Column(name = "F_04", nullable = true, updatable = false, precision = 24, scale = 9)
    private BigDecimal lowValue;

    @Column(name = "F_05", nullable = true, updatable = false, precision = 24, scale = 9)
    private BigDecimal highValue;

    @Column(name = "F_06", nullable = false, updatable = false)
    private boolean blocking;

    @Column(name = "F_07", nullable = false, updatable = false)
    private Instant validFrom;

    @Column(name = "F_08", nullable = false, updatable = false)
    private Instant validTo;

    @Column(name = "F_09", nullable = false, updatable = false)
    private Long targetId;

    @Column(name = "F_10", nullable = true, updatable = false)
    private Long measurementUnitId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_11", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_40_03_06_FK_01"))
    private PlanRevision planRevision;

    public PlanConstraint(String constraintCode, String targetTypeCode, String description, BigDecimal lowValue, BigDecimal highValue, boolean blocking, Instant validFrom, Instant validTo, Long targetId, Long measurementUnitId, PlanRevision planRevision) {
        if (constraintCode != null) {
            constraintCode = constraintCode.strip().toUpperCase(Locale.ROOT);
        }
        if (constraintCode == null || (constraintCode.isBlank() || constraintCode.length() > 64)) {
            throw new IllegalArgumentException("Invalid constraintCode");
        }
        if (constraintCode != null && !constraintCode.matches("[A-Z][A-Z0-9_.-]{0,63}")) {
            throw new IllegalArgumentException("Invalid stable constraintCode");
        }
        if (targetTypeCode != null) {
            targetTypeCode = targetTypeCode.strip().toUpperCase(Locale.ROOT);
        }
        if (targetTypeCode == null || (targetTypeCode.isBlank() || targetTypeCode.length() > 64)) {
            throw new IllegalArgumentException("Invalid targetTypeCode");
        }
        if (targetTypeCode != null && !targetTypeCode.matches("[A-Z][A-Z0-9_.-]{0,63}")) {
            throw new IllegalArgumentException("Invalid stable targetTypeCode");
        }
        if (description == null || (description.isBlank() || description.length() > 1000)) {
            throw new IllegalArgumentException("Invalid description");
        }
        if (lowValue != null && (lowValue.stripTrailingZeros().scale() > 9 || lowValue.precision() - lowValue.scale() > 15)) {
            throw new IllegalArgumentException("Value exceeds storage precision for lowValue");
        }
        if (highValue != null && (highValue.stripTrailingZeros().scale() > 9 || highValue.precision() - highValue.scale() > 15)) {
            throw new IllegalArgumentException("Value exceeds storage precision for highValue");
        }
        if (validFrom == null) {
            throw new IllegalArgumentException("validFrom is required");
        }
        if (validTo == null) {
            throw new IllegalArgumentException("validTo is required");
        }
        if (targetId == null || targetId <= 0) {
            throw new IllegalArgumentException("Invalid targetId");
        }
        if (measurementUnitId != null && measurementUnitId <= 0) {
            throw new IllegalArgumentException("Invalid measurementUnitId");
        }
        if (planRevision == null) {
            throw new IllegalArgumentException("planRevision is required");
        }
        if (validFrom != null && validTo != null && validFrom.compareTo(validTo) >= 0) {
            throw new IllegalArgumentException("Invalid order: validFrom / validTo");
        }
        if (validFrom != null && planRevision.getOperationalPlan().getPlanningPeriod().getPeriodStart() != null && validFrom.compareTo(planRevision.getOperationalPlan().getPlanningPeriod().getPeriodStart()) < 0 || planRevision.getOperationalPlan().getPlanningPeriod().getPeriodEnd() != null && (validTo == null || validTo.compareTo(planRevision.getOperationalPlan().getPlanningPeriod().getPeriodEnd()) > 0)) {
            throw new IllegalArgumentException("Interval outside parent validity");
        }
        if (lowValue != null && highValue != null && lowValue.compareTo(highValue) > 0) {
            throw new IllegalArgumentException("Invalid order: lowValue / highValue");
        }
        if ((lowValue != null || highValue != null) != (measurementUnitId != null)) {
            throw new IllegalArgumentException("Constraint bounds require a unit");
        }
        this.constraintCode = constraintCode;
        this.targetTypeCode = targetTypeCode;
        this.description = description;
        this.lowValue = lowValue;
        this.highValue = highValue;
        this.blocking = blocking;
        this.validFrom = validFrom;
        this.validTo = validTo;
        this.targetId = targetId;
        this.measurementUnitId = measurementUnitId;
        this.planRevision = planRevision;
    }
}
