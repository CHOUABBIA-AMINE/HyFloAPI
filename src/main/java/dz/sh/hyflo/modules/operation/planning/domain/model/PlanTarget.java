/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : PlanTarget
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Class
 * @Layer       : Model
 * @Module      : Modules / Operation / Planning
 * @Package     : dz.sh.hyflo.modules.operation.planning.domain.model
 *
 * @Description : Persists owner-controlled PlanTarget business data.
 */

package dz.sh.hyflo.modules.operation.planning.domain.model;

import dz.sh.hyflo.modules.foundation.reference.contract.MeasurementReference;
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
@org.hibernate.annotations.Check(name = "T_40_03_05_CK_01", constraints = "(F_02 IS NOT NULL AND F_15 IS NULL) OR (F_02 IS NULL AND F_15 IS NOT NULL AND F_15 > 0)")
@Table(name = "T_40_03_05")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PlanTarget {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "F_00")
    private Long id;

    @Size(max = 64)
    @NotBlank
    @Column(name = "F_01", nullable = false, updatable = false, length = 64)
    private String targetTypeCode;

    @Size(max = 64)
    @Column(name = "F_02", nullable = true, updatable = false, length = 64)
    private String metricCode;

    @Column(name = "F_03", nullable = false, updatable = false, precision = 24, scale = 9)
    private BigDecimal targetValue;

    @Column(name = "F_04", nullable = true, updatable = false, precision = 24, scale = 9)
    private BigDecimal toleranceLow;

    @Column(name = "F_05", nullable = true, updatable = false, precision = 24, scale = 9)
    private BigDecimal toleranceHigh;

    @Column(name = "F_06", nullable = false, updatable = false)
    private Instant validFrom;

    @Column(name = "F_07", nullable = false, updatable = false)
    private Instant validTo;

    @Size(max = 64)
    @Column(name = "F_08", nullable = true, updatable = false, length = 64)
    private String pressureBasis;

    @Size(max = 64)
    @Column(name = "F_09", nullable = true, updatable = false, length = 64)
    private String volumeBasis;

    @Column(name = "F_10", nullable = true, updatable = false, precision = 24, scale = 9)
    private BigDecimal referenceTemperatureK;

    @Column(name = "F_11", nullable = true, updatable = false, precision = 24, scale = 9)
    private BigDecimal referencePressureBarAbsolute;

    @Column(name = "F_12", nullable = false, updatable = false)
    private Long targetId;

    @Column(name = "F_13", nullable = true, updatable = false)
    private Long telemetryPointId;

    @Column(name = "F_14", nullable = false, updatable = false)
    private Long measurementUnitId;

    @Column(name = "F_15", nullable = true, updatable = false)
    private Long measurementMetricId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_16", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_40_03_05_FK_01"))
    private PlanRevision planRevision;

    public PlanTarget(String targetTypeCode, String metricCode, BigDecimal targetValue, BigDecimal toleranceLow, BigDecimal toleranceHigh, Instant validFrom, Instant validTo, String pressureBasis, String volumeBasis, BigDecimal referenceTemperatureK, BigDecimal referencePressureBarAbsolute, Long targetId, Long telemetryPointId, Long measurementUnitId, PlanRevision planRevision) {
        this(targetTypeCode, metricCode, targetValue, toleranceLow, toleranceHigh, validFrom, validTo, pressureBasis, volumeBasis, referenceTemperatureK, referencePressureBarAbsolute, targetId, telemetryPointId, measurementUnitId, planRevision, null);
    }

    public PlanTarget(String targetTypeCode, String metricCode, BigDecimal targetValue, BigDecimal toleranceLow, BigDecimal toleranceHigh, Instant validFrom, Instant validTo, String pressureBasis, String volumeBasis, BigDecimal referenceTemperatureK, BigDecimal referencePressureBarAbsolute, Long targetId, Long telemetryPointId, Long measurementUnitId, PlanRevision planRevision, MeasurementReference measurementReference) {
        if (targetTypeCode != null) {
            targetTypeCode = targetTypeCode.strip().toUpperCase(Locale.ROOT);
        }
        if (targetTypeCode == null || (targetTypeCode.isBlank() || targetTypeCode.length() > 64)) {
            throw new IllegalArgumentException("Invalid targetTypeCode");
        }
        if (targetTypeCode != null && !targetTypeCode.matches("[A-Z][A-Z0-9_.-]{0,63}")) {
            throw new IllegalArgumentException("Invalid stable targetTypeCode");
        }
        if (metricCode != null) {
            metricCode = metricCode.strip().toUpperCase(Locale.ROOT);
        }
        if (metricCode != null && (metricCode.isBlank() || metricCode.length() > 64)) {
            throw new IllegalArgumentException("Invalid metricCode");
        }
        if (metricCode != null && !metricCode.matches("[A-Z][A-Z0-9_.-]{0,63}")) {
            throw new IllegalArgumentException("Invalid stable metricCode");
        }
        if (targetValue == null) {
            throw new IllegalArgumentException("targetValue is required");
        }
        if (targetValue != null && (targetValue.stripTrailingZeros().scale() > 9 || targetValue.precision() - targetValue.scale() > 15)) {
            throw new IllegalArgumentException("Value exceeds storage precision for targetValue");
        }
        if (toleranceLow != null && (toleranceLow.stripTrailingZeros().scale() > 9 || toleranceLow.precision() - toleranceLow.scale() > 15)) {
            throw new IllegalArgumentException("Value exceeds storage precision for toleranceLow");
        }
        if (toleranceHigh != null && (toleranceHigh.stripTrailingZeros().scale() > 9 || toleranceHigh.precision() - toleranceHigh.scale() > 15)) {
            throw new IllegalArgumentException("Value exceeds storage precision for toleranceHigh");
        }
        if (validFrom == null) {
            throw new IllegalArgumentException("validFrom is required");
        }
        if (validTo == null) {
            throw new IllegalArgumentException("validTo is required");
        }
        if (pressureBasis != null) {
            pressureBasis = pressureBasis.strip().toUpperCase(Locale.ROOT);
        }
        if (pressureBasis != null && (pressureBasis.isBlank() || pressureBasis.length() > 64)) {
            throw new IllegalArgumentException("Invalid pressureBasis");
        }
        if (pressureBasis != null && !pressureBasis.matches("[A-Z][A-Z0-9_.-]{0,63}")) {
            throw new IllegalArgumentException("Invalid stable pressureBasis");
        }
        if (volumeBasis != null) {
            volumeBasis = volumeBasis.strip().toUpperCase(Locale.ROOT);
        }
        if (volumeBasis != null && (volumeBasis.isBlank() || volumeBasis.length() > 64)) {
            throw new IllegalArgumentException("Invalid volumeBasis");
        }
        if (volumeBasis != null && !volumeBasis.matches("[A-Z][A-Z0-9_.-]{0,63}")) {
            throw new IllegalArgumentException("Invalid stable volumeBasis");
        }
        if (referenceTemperatureK != null && (referenceTemperatureK.stripTrailingZeros().scale() > 9 || referenceTemperatureK.precision() - referenceTemperatureK.scale() > 15)) {
            throw new IllegalArgumentException("Value exceeds storage precision for referenceTemperatureK");
        }
        if (referencePressureBarAbsolute != null && (referencePressureBarAbsolute.stripTrailingZeros().scale() > 9 || referencePressureBarAbsolute.precision() - referencePressureBarAbsolute.scale() > 15)) {
            throw new IllegalArgumentException("Value exceeds storage precision for referencePressureBarAbsolute");
        }
        if (targetId == null || targetId <= 0) {
            throw new IllegalArgumentException("Invalid targetId");
        }
        if (telemetryPointId != null && telemetryPointId <= 0) {
            throw new IllegalArgumentException("Invalid telemetryPointId");
        }
        if (measurementUnitId == null || measurementUnitId <= 0) {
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
        if (toleranceLow != null && toleranceLow.signum() < 0) {
            throw new IllegalArgumentException("Expected nonnegative toleranceLow");
        }
        if (toleranceHigh != null && toleranceHigh.signum() < 0) {
            throw new IllegalArgumentException("Expected nonnegative toleranceHigh");
        }
        if ((referenceTemperatureK == null) != (referencePressureBarAbsolute == null)) {
            throw new IllegalArgumentException("Paired evidence required: referenceTemperatureK / referencePressureBarAbsolute");
        }
        if (referenceTemperatureK != null && referenceTemperatureK.signum() <= 0) {
            throw new IllegalArgumentException("Expected positive referenceTemperatureK");
        }
        if (referencePressureBarAbsolute != null && referencePressureBarAbsolute.signum() <= 0) {
            throw new IllegalArgumentException("Expected positive referencePressureBarAbsolute");
        }
        if (pressureBasis != null && !Set.of("ABSOLUTE", "GAUGE", "DIFFERENTIAL").contains(pressureBasis)) {
            throw new IllegalArgumentException("Unknown pressure basis");
        }
        if (volumeBasis != null && !Set.of("ACTUAL", "STANDARD").contains(volumeBasis)) {
            throw new IllegalArgumentException("Unknown volume basis");
        }
        if ("STANDARD".equals(volumeBasis) && referenceTemperatureK == null) {
            throw new IllegalArgumentException("Standard volume requires reference conditions");
        }
        if (referenceTemperatureK != null && !"STANDARD".equals(volumeBasis)) {
            throw new IllegalArgumentException("Reference conditions require standard volume");
        }
        this.targetTypeCode = targetTypeCode;
        if ((metricCode == null) == (measurementReference == null)) {
            throw new IllegalArgumentException("Exactly one metric identity form is required");
        }
        if (measurementReference != null) {
            measurementReference.requireNumeric(measurementUnitId, pressureBasis, volumeBasis,
                    referenceTemperatureK, MeasurementReference.barAbsoluteToPa(referencePressureBarAbsolute));
        }
        this.measurementMetricId = measurementReference == null ? null : measurementReference.metricId();
        this.metricCode = metricCode;
        this.targetValue = targetValue;
        this.toleranceLow = toleranceLow;
        this.toleranceHigh = toleranceHigh;
        this.validFrom = validFrom;
        this.validTo = validTo;
        this.pressureBasis = pressureBasis;
        this.volumeBasis = volumeBasis;
        this.referenceTemperatureK = referenceTemperatureK;
        this.referencePressureBarAbsolute = referencePressureBarAbsolute;
        this.targetId = targetId;
        this.telemetryPointId = telemetryPointId;
        this.measurementUnitId = measurementUnitId;
        this.planRevision = planRevision;
    }
}
