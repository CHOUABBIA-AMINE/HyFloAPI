/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : ForecastPoint
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Class
 * @Layer       : Model
 * @Module      : Modules / Operation / Planning
 * @Package     : dz.sh.hyflo.modules.operation.planning.domain.model
 *
 * @Description : Persists owner-controlled ForecastPoint business data.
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
@Table(name = "T_40_03_09", uniqueConstraints = {@UniqueConstraint(name = "T_40_03_09_UK_01", columnNames = {"F_13", "F_01", "F_02"})})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ForecastPoint {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "F_00")
    private Long id;

    @Column(name = "F_01", nullable = false, updatable = false)
    private Instant forecastAt;

    @Column(name = "F_02", nullable = false, updatable = false)
    private Instant validFrom;

    @Column(name = "F_03", nullable = false, updatable = false)
    private Instant validTo;

    @Column(name = "F_04", nullable = false, updatable = false, precision = 24, scale = 9)
    private BigDecimal predictedValue;

    @Column(name = "F_05", nullable = true, updatable = false, precision = 24, scale = 9)
    private BigDecimal adjustedValue;

    @Size(max = 1000)
    @Column(name = "F_06", nullable = true, updatable = false, length = 1000)
    private String adjustmentNotes;

    @Column(name = "F_07", nullable = true, updatable = false, precision = 24, scale = 9)
    private BigDecimal confidence;

    @Column(name = "F_08", nullable = true, updatable = false, precision = 24, scale = 9)
    private BigDecimal actualValue;

    @Column(name = "F_09", nullable = true, updatable = false, precision = 24, scale = 9)
    private BigDecimal accuracy;

    @Column(name = "F_10", nullable = false, updatable = false)
    private Long measurementUnitId;

    @Column(name = "F_11", nullable = true, updatable = false)
    private Long trustedTelemetryReadingId;

    @Column(name = "F_12", nullable = true, updatable = false)
    private Long adjustedByActorId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_13", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_40_03_09_FK_01"))
    private ForecastSeries forecastSeries;

    public ForecastPoint(Instant forecastAt, Instant validFrom, Instant validTo, BigDecimal predictedValue, BigDecimal adjustedValue, String adjustmentNotes, BigDecimal confidence, BigDecimal actualValue, BigDecimal accuracy, Long measurementUnitId, Long trustedTelemetryReadingId, Long adjustedByActorId, ForecastSeries forecastSeries) {
        if (forecastAt == null) {
            throw new IllegalArgumentException("forecastAt is required");
        }
        if (validFrom == null) {
            throw new IllegalArgumentException("validFrom is required");
        }
        if (validTo == null) {
            throw new IllegalArgumentException("validTo is required");
        }
        if (predictedValue == null) {
            throw new IllegalArgumentException("predictedValue is required");
        }
        if (predictedValue != null && (predictedValue.stripTrailingZeros().scale() > 9 || predictedValue.precision() - predictedValue.scale() > 15)) {
            throw new IllegalArgumentException("Value exceeds storage precision for predictedValue");
        }
        if (adjustedValue != null && (adjustedValue.stripTrailingZeros().scale() > 9 || adjustedValue.precision() - adjustedValue.scale() > 15)) {
            throw new IllegalArgumentException("Value exceeds storage precision for adjustedValue");
        }
        if (adjustmentNotes != null && (adjustmentNotes.isBlank() || adjustmentNotes.length() > 1000)) {
            throw new IllegalArgumentException("Invalid adjustmentNotes");
        }
        if (confidence != null && (confidence.stripTrailingZeros().scale() > 9 || confidence.precision() - confidence.scale() > 15)) {
            throw new IllegalArgumentException("Value exceeds storage precision for confidence");
        }
        if (actualValue != null && (actualValue.stripTrailingZeros().scale() > 9 || actualValue.precision() - actualValue.scale() > 15)) {
            throw new IllegalArgumentException("Value exceeds storage precision for actualValue");
        }
        if (accuracy != null && (accuracy.stripTrailingZeros().scale() > 9 || accuracy.precision() - accuracy.scale() > 15)) {
            throw new IllegalArgumentException("Value exceeds storage precision for accuracy");
        }
        if (measurementUnitId == null || measurementUnitId <= 0) {
            throw new IllegalArgumentException("Invalid measurementUnitId");
        }
        if (trustedTelemetryReadingId != null && trustedTelemetryReadingId <= 0) {
            throw new IllegalArgumentException("Invalid trustedTelemetryReadingId");
        }
        if (adjustedByActorId != null && adjustedByActorId <= 0) {
            throw new IllegalArgumentException("Invalid adjustedByActorId");
        }
        if (forecastSeries == null) {
            throw new IllegalArgumentException("forecastSeries is required");
        }
        if (validFrom != null && validTo != null && validFrom.compareTo(validTo) >= 0) {
            throw new IllegalArgumentException("Invalid order: validFrom / validTo");
        }
        if (validFrom != null && forecastSeries.getPlanningPeriod().getPeriodStart() != null && validFrom.compareTo(forecastSeries.getPlanningPeriod().getPeriodStart()) < 0 || forecastSeries.getPlanningPeriod().getPeriodEnd() != null && (validTo == null || validTo.compareTo(forecastSeries.getPlanningPeriod().getPeriodEnd()) > 0)) {
            throw new IllegalArgumentException("Interval outside parent validity");
        }
        if (confidence != null && (confidence.signum() < 0 || confidence.compareTo(BigDecimal.ONE) > 0)) {
            throw new IllegalArgumentException("Expected fraction for confidence");
        }
        if (accuracy != null && (accuracy.signum() < 0 || accuracy.compareTo(BigDecimal.ONE) > 0)) {
            throw new IllegalArgumentException("Expected fraction for accuracy");
        }
        if ((adjustedValue == null) != (adjustmentNotes == null)) {
            throw new IllegalArgumentException("Paired evidence required: adjustedValue / adjustmentNotes");
        }
        if ((adjustedValue == null) != (adjustedByActorId == null)) {
            throw new IllegalArgumentException("Paired evidence required: adjustedValue / adjustedByActorId");
        }
        if ((actualValue == null) != (trustedTelemetryReadingId == null)) {
            throw new IllegalArgumentException("Paired evidence required: actualValue / trustedTelemetryReadingId");
        }
        this.forecastAt = forecastAt;
        this.validFrom = validFrom;
        this.validTo = validTo;
        this.predictedValue = predictedValue;
        this.adjustedValue = adjustedValue;
        this.adjustmentNotes = adjustmentNotes;
        this.confidence = confidence;
        this.actualValue = actualValue;
        this.accuracy = accuracy;
        this.measurementUnitId = measurementUnitId;
        this.trustedTelemetryReadingId = trustedTelemetryReadingId;
        this.adjustedByActorId = adjustedByActorId;
        this.forecastSeries = forecastSeries;
    }
}
