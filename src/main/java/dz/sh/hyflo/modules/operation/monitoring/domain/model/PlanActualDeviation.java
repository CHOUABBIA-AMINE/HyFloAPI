/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : PlanActualDeviation
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Class
 * @Layer       : Model
 * @Module      : Modules / Operation / Monitoring
 * @Package     : dz.sh.hyflo.modules.operation.monitoring.domain.model
 *
 * @Description : Persists owner-controlled PlanActualDeviation business data.
 */

package dz.sh.hyflo.modules.operation.monitoring.domain.model;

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
@Table(name = "T_40_02_06")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PlanActualDeviation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "F_00")
    private Long id;

    @Column(name = "F_01", nullable = false, updatable = false)
    private Instant detectedAt;

    @Column(name = "F_02", nullable = false, updatable = false, precision = 24, scale = 9)
    private BigDecimal actualValue;

    @Column(name = "F_03", nullable = false, updatable = false, precision = 24, scale = 9)
    private BigDecimal expectedValue;

    @Column(name = "F_04", nullable = false, updatable = false, precision = 24, scale = 9)
    private BigDecimal differenceValue;

    @Column(name = "F_05", nullable = true, updatable = false, precision = 24, scale = 9)
    private BigDecimal differencePercent;

    @Size(max = 1000)
    @Column(name = "F_06", nullable = true, updatable = false, length = 1000)
    private String reason;

    @Size(max = 64)
    @NotBlank
    @Column(name = "F_07", nullable = false, updatable = false, length = 64)
    private String baselineCode;

    @Column(name = "F_08", nullable = false, updatable = false)
    private Long measurementUnitId;

    @Column(name = "F_09", nullable = true, updatable = false)
    private Long planTargetId;

    @Column(name = "F_10", nullable = false, updatable = false)
    private Long trustedTelemetryReadingId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_11", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_40_02_06_FK_01"))
    private MonitoringEvaluation monitoringEvaluation;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_12", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_40_02_06_FK_02"))
    private MonitoringSeverity monitoringSeverity;

    public PlanActualDeviation(Instant detectedAt, BigDecimal actualValue, BigDecimal expectedValue, BigDecimal differenceValue, BigDecimal differencePercent, String reason, String baselineCode, Long measurementUnitId, Long planTargetId, Long trustedTelemetryReadingId, MonitoringEvaluation monitoringEvaluation, MonitoringSeverity monitoringSeverity) {
        if (detectedAt == null) {
            throw new IllegalArgumentException("detectedAt is required");
        }
        if (actualValue == null) {
            throw new IllegalArgumentException("actualValue is required");
        }
        if (actualValue != null && (actualValue.stripTrailingZeros().scale() > 9 || actualValue.precision() - actualValue.scale() > 15)) {
            throw new IllegalArgumentException("Value exceeds storage precision for actualValue");
        }
        if (expectedValue == null) {
            throw new IllegalArgumentException("expectedValue is required");
        }
        if (expectedValue != null && (expectedValue.stripTrailingZeros().scale() > 9 || expectedValue.precision() - expectedValue.scale() > 15)) {
            throw new IllegalArgumentException("Value exceeds storage precision for expectedValue");
        }
        if (differenceValue == null) {
            throw new IllegalArgumentException("differenceValue is required");
        }
        if (differenceValue != null && (differenceValue.stripTrailingZeros().scale() > 9 || differenceValue.precision() - differenceValue.scale() > 15)) {
            throw new IllegalArgumentException("Value exceeds storage precision for differenceValue");
        }
        if (differencePercent != null && (differencePercent.stripTrailingZeros().scale() > 9 || differencePercent.precision() - differencePercent.scale() > 15)) {
            throw new IllegalArgumentException("Value exceeds storage precision for differencePercent");
        }
        if (reason != null && (reason.isBlank() || reason.length() > 1000)) {
            throw new IllegalArgumentException("Invalid reason");
        }
        if (baselineCode != null) {
            baselineCode = baselineCode.strip().toUpperCase(Locale.ROOT);
        }
        if (baselineCode == null || (baselineCode.isBlank() || baselineCode.length() > 64)) {
            throw new IllegalArgumentException("Invalid baselineCode");
        }
        if (baselineCode != null && !baselineCode.matches("[A-Z][A-Z0-9_.-]{0,63}")) {
            throw new IllegalArgumentException("Invalid stable baselineCode");
        }
        if (measurementUnitId == null || measurementUnitId <= 0) {
            throw new IllegalArgumentException("Invalid measurementUnitId");
        }
        if (planTargetId != null && planTargetId <= 0) {
            throw new IllegalArgumentException("Invalid planTargetId");
        }
        if (trustedTelemetryReadingId == null || trustedTelemetryReadingId <= 0) {
            throw new IllegalArgumentException("Invalid trustedTelemetryReadingId");
        }
        if (monitoringEvaluation == null) {
            throw new IllegalArgumentException("monitoringEvaluation is required");
        }
        if (monitoringSeverity == null) {
            throw new IllegalArgumentException("monitoringSeverity is required");
        }
        if (actualValue.subtract(expectedValue).compareTo(differenceValue) != 0) {
            throw new IllegalArgumentException("Inconsistent difference");
        }
        if (expectedValue.signum() == 0 && differencePercent != null) {
            throw new IllegalArgumentException("Percentage undefined for zero denominator");
        }
        if (differencePercent != null && expectedValue.signum() != 0 && actualValue.subtract(expectedValue).multiply(BigDecimal.valueOf(100)).divide(expectedValue, 9, java.math.RoundingMode.HALF_UP).compareTo(differencePercent) != 0) {
            throw new IllegalArgumentException("Inconsistent difference percentage");
        }
        if (!java.util.Objects.equals(measurementUnitId, monitoringEvaluation.getMeasurementUnitId()) || !java.util.Objects.equals(trustedTelemetryReadingId, monitoringEvaluation.getTrustedTelemetryReadingId()) || actualValue.compareTo(monitoringEvaluation.getActualValue()) != 0) {
            throw new IllegalArgumentException("Deviation evidence differs from evaluation");
        }
        if ("PLAN".equals(baselineCode) && planTargetId == null) {
            throw new IllegalArgumentException("Plan baseline requires target");
        }
        if (detectedAt.compareTo(monitoringEvaluation.getEvaluatedAt()) < 0) {
            throw new IllegalArgumentException("Deviation predates evaluation");
        }
        this.detectedAt = detectedAt;
        this.actualValue = actualValue;
        this.expectedValue = expectedValue;
        this.differenceValue = differenceValue;
        this.differencePercent = differencePercent;
        this.reason = reason;
        this.baselineCode = baselineCode;
        this.measurementUnitId = measurementUnitId;
        this.planTargetId = planTargetId;
        this.trustedTelemetryReadingId = trustedTelemetryReadingId;
        this.monitoringEvaluation = monitoringEvaluation;
        this.monitoringSeverity = monitoringSeverity;
    }
}
