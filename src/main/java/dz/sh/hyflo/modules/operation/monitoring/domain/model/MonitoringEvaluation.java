/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : MonitoringEvaluation
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Class
 * @Layer       : Model
 * @Module      : Modules / Operation / Monitoring
 * @Package     : dz.sh.hyflo.modules.operation.monitoring.domain.model
 *
 * @Description : Persists owner-controlled MonitoringEvaluation business data.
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
@Table(name = "T_40_02_05")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class MonitoringEvaluation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "F_00")
    private Long id;

    @Column(name = "F_01", nullable = false, updatable = false)
    private Instant evaluatedAt;

    @Column(name = "F_02", nullable = false, updatable = false)
    private Instant observedAt;

    @Column(name = "F_03", nullable = false, updatable = false, precision = 24, scale = 9)
    private BigDecimal actualValue;

    @Size(max = 64)
    @Column(name = "F_04", nullable = true, updatable = false, length = 64)
    private String pressureBasis;

    @Size(max = 64)
    @Column(name = "F_05", nullable = true, updatable = false, length = 64)
    private String volumeBasis;

    @Column(name = "F_06", nullable = true, updatable = false, precision = 24, scale = 9)
    private BigDecimal referenceTemperatureK;

    @Column(name = "F_07", nullable = true, updatable = false, precision = 24, scale = 9)
    private BigDecimal referencePressureBarAbsolute;

    @Size(max = 160)
    @NotBlank
    @Column(name = "F_08", nullable = false, updatable = false, length = 160)
    private String correlationId;

    @Column(name = "F_09", nullable = false, updatable = false)
    private Long measurementUnitId;

    @Column(name = "F_10", nullable = false, updatable = false)
    private Long trustedTelemetryReadingId;

    @Column(name = "F_11", nullable = true, updatable = false)
    private Long planRevisionId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_12", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_40_02_05_FK_01"))
    private MonitoringThreshold monitoringThreshold;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_13", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_40_02_05_FK_02"))
    private MonitoringOutcome monitoringOutcome;

    public MonitoringEvaluation(Instant evaluatedAt, Instant observedAt, BigDecimal actualValue, String pressureBasis, String volumeBasis, BigDecimal referenceTemperatureK, BigDecimal referencePressureBarAbsolute, String correlationId, Long measurementUnitId, Long trustedTelemetryReadingId, Long planRevisionId, MonitoringThreshold monitoringThreshold, MonitoringOutcome monitoringOutcome) {
        if (evaluatedAt == null) {
            throw new IllegalArgumentException("evaluatedAt is required");
        }
        if (observedAt == null) {
            throw new IllegalArgumentException("observedAt is required");
        }
        if (actualValue == null) {
            throw new IllegalArgumentException("actualValue is required");
        }
        if (actualValue != null && (actualValue.stripTrailingZeros().scale() > 9 || actualValue.precision() - actualValue.scale() > 15)) {
            throw new IllegalArgumentException("Value exceeds storage precision for actualValue");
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
        if (correlationId == null || correlationId.isBlank() || correlationId.length() > 160) {
            throw new IllegalArgumentException("Invalid correlationId");
        }
        if (measurementUnitId == null || measurementUnitId <= 0) {
            throw new IllegalArgumentException("Invalid measurementUnitId");
        }
        if (trustedTelemetryReadingId == null || trustedTelemetryReadingId <= 0) {
            throw new IllegalArgumentException("Invalid trustedTelemetryReadingId");
        }
        if (planRevisionId != null && planRevisionId <= 0) {
            throw new IllegalArgumentException("Invalid planRevisionId");
        }
        if (monitoringThreshold == null) {
            throw new IllegalArgumentException("monitoringThreshold is required");
        }
        if (monitoringOutcome == null) {
            throw new IllegalArgumentException("monitoringOutcome is required");
        }
        if (observedAt != null && evaluatedAt != null && observedAt.compareTo(evaluatedAt) > 0) {
            throw new IllegalArgumentException("Invalid order: observedAt / evaluatedAt");
        }
        if (observedAt.compareTo(monitoringThreshold.getValidFrom()) < 0 || monitoringThreshold.getValidTo() != null && observedAt.compareTo(monitoringThreshold.getValidTo()) >= 0) {
            throw new IllegalArgumentException("Timestamp outside parent interval");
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
        if (!java.util.Objects.equals(measurementUnitId, monitoringThreshold.getMeasurementUnitId()) || !java.util.Objects.equals(pressureBasis, monitoringThreshold.getPressureBasis()) || !java.util.Objects.equals(volumeBasis, monitoringThreshold.getVolumeBasis()) || ((referenceTemperatureK == null) != (monitoringThreshold.getReferenceTemperatureK() == null) || referenceTemperatureK != null && monitoringThreshold.getReferenceTemperatureK() != null && referenceTemperatureK.compareTo(monitoringThreshold.getReferenceTemperatureK()) != 0) || ((referencePressureBarAbsolute == null) != (monitoringThreshold.getReferencePressureBarAbsolute() == null) || referencePressureBarAbsolute != null && monitoringThreshold.getReferencePressureBarAbsolute() != null && referencePressureBarAbsolute.compareTo(monitoringThreshold.getReferencePressureBarAbsolute()) != 0)) {
            throw new IllegalArgumentException("Evaluation differs from threshold unit or basis");
        }
        this.evaluatedAt = evaluatedAt;
        this.observedAt = observedAt;
        this.actualValue = actualValue;
        this.pressureBasis = pressureBasis;
        this.volumeBasis = volumeBasis;
        this.referenceTemperatureK = referenceTemperatureK;
        this.referencePressureBarAbsolute = referencePressureBarAbsolute;
        this.correlationId = correlationId;
        this.measurementUnitId = measurementUnitId;
        this.trustedTelemetryReadingId = trustedTelemetryReadingId;
        this.planRevisionId = planRevisionId;
        this.monitoringThreshold = monitoringThreshold;
        this.monitoringOutcome = monitoringOutcome;
    }
}
