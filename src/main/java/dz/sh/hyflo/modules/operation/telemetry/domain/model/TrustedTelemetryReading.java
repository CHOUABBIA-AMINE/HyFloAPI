/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : TrustedTelemetryReading
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Class
 * @Layer       : Model
 * @Module      : Modules / Operation / Telemetry
 * @Package     : dz.sh.hyflo.modules.operation.telemetry.domain.model
 *
 * @Description : Persists owner-controlled TrustedTelemetryReading business data.
 */

package dz.sh.hyflo.modules.operation.telemetry.domain.model;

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
@Table(name = "T_40_01_13", uniqueConstraints = {@UniqueConstraint(name = "T_40_01_13_UK_01", columnNames = {"F_11"})})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class TrustedTelemetryReading {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "F_00")
    private Long id;

    @Column(name = "F_01", nullable = false, updatable = false)
    private Instant trustedAt;

    @Column(name = "F_02", nullable = true, updatable = false, precision = 24, scale = 9)
    private BigDecimal numericValue;

    @Size(max = 1000)
    @Column(name = "F_03", nullable = true, updatable = false, length = 1000)
    private String textValue;

    @Column(name = "F_04", nullable = true, updatable = false)
    private Boolean booleanValue;

    @Size(max = 64)
    @Column(name = "F_05", nullable = true, updatable = false, length = 64)
    private String pressureBasis;

    @Size(max = 64)
    @Column(name = "F_06", nullable = true, updatable = false, length = 64)
    private String volumeBasis;

    @Column(name = "F_07", nullable = true, updatable = false, precision = 24, scale = 9)
    private BigDecimal referenceTemperatureK;

    @Column(name = "F_08", nullable = true, updatable = false, precision = 24, scale = 9)
    private BigDecimal referencePressureBarAbsolute;

    @Column(name = "F_09", nullable = true, updatable = false)
    private Long measurementUnitId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_10", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_40_01_13_FK_01"))
    private TelemetryReading telemetryReading;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_11", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_40_01_13_FK_02"))
    private TelemetryQualityAssessment telemetryQualityAssessment;

    public TrustedTelemetryReading(Instant trustedAt, BigDecimal numericValue, String textValue, Boolean booleanValue, String pressureBasis, String volumeBasis, BigDecimal referenceTemperatureK, BigDecimal referencePressureBarAbsolute, Long measurementUnitId, TelemetryReading telemetryReading, TelemetryQualityAssessment telemetryQualityAssessment) {
        if (trustedAt == null) {
            throw new IllegalArgumentException("trustedAt is required");
        }
        if (numericValue != null && (numericValue.stripTrailingZeros().scale() > 9 || numericValue.precision() - numericValue.scale() > 15)) {
            throw new IllegalArgumentException("Value exceeds storage precision for numericValue");
        }
        if (textValue != null && (textValue.isBlank() || textValue.length() > 1000)) {
            throw new IllegalArgumentException("Invalid textValue");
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
        if (measurementUnitId != null && measurementUnitId <= 0) {
            throw new IllegalArgumentException("Invalid measurementUnitId");
        }
        if (telemetryReading == null) {
            throw new IllegalArgumentException("telemetryReading is required");
        }
        if (telemetryQualityAssessment == null) {
            throw new IllegalArgumentException("telemetryQualityAssessment is required");
        }
        if (!(telemetryReading == telemetryQualityAssessment.getTelemetryReading() || (telemetryReading != null && telemetryQualityAssessment.getTelemetryReading() != null && telemetryReading.getId() != null && telemetryReading.getId().equals(telemetryQualityAssessment.getTelemetryReading().getId())))) {
            throw new IllegalArgumentException("Assessment belongs to different reading");
        }
        if (trustedAt.compareTo(telemetryQualityAssessment.getAssessedAt()) < 0) {
            throw new IllegalArgumentException("Trust predates assessment");
        }
        if ((numericValue == null ? 0 : 1) + (textValue == null ? 0 : 1) + (booleanValue == null ? 0 : 1) != 1) {
            throw new IllegalArgumentException("Exactly one typed value required");
        }
        if (!telemetryReading.getTelemetryPointBinding().getTelemetryPoint().getValueType().equals(numericValue != null ? "NUMERIC" : textValue != null ? "TEXT" : "BOOLEAN")) {
            throw new IllegalArgumentException("Value type does not match definition");
        }
        if ((numericValue == null) != (measurementUnitId == null)) {
            throw new IllegalArgumentException("Paired evidence required: numericValue / measurementUnitId");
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
        if (numericValue == null && (pressureBasis != null || volumeBasis != null || referenceTemperatureK != null)) {
            throw new IllegalArgumentException("Nonnumeric value has no physical basis");
        }
        if (!java.util.Objects.equals(measurementUnitId, telemetryReading.getMeasurementUnitId()) || !java.util.Objects.equals(pressureBasis, telemetryReading.getPressureBasis()) || !java.util.Objects.equals(volumeBasis, telemetryReading.getVolumeBasis()) || ((referenceTemperatureK == null) != (telemetryReading.getReferenceTemperatureK() == null) || referenceTemperatureK != null && telemetryReading.getReferenceTemperatureK() != null && referenceTemperatureK.compareTo(telemetryReading.getReferenceTemperatureK()) != 0) || ((referencePressureBarAbsolute == null) != (telemetryReading.getReferencePressureBarAbsolute() == null) || referencePressureBarAbsolute != null && telemetryReading.getReferencePressureBarAbsolute() != null && referencePressureBarAbsolute.compareTo(telemetryReading.getReferencePressureBarAbsolute()) != 0)) {
            throw new IllegalArgumentException("Qualification may not silently change measurement basis or unit");
        }
        if (numericValue != null && numericValue.compareTo(telemetryReading.getNumericValue()) != 0 || !java.util.Objects.equals(textValue, telemetryReading.getTextValue()) || !java.util.Objects.equals(booleanValue, telemetryReading.getBooleanValue())) {
            throw new IllegalArgumentException("Qualification must retain raw value");
        }
        this.trustedAt = trustedAt;
        this.numericValue = numericValue;
        this.textValue = textValue;
        this.booleanValue = booleanValue;
        this.pressureBasis = pressureBasis;
        this.volumeBasis = volumeBasis;
        this.referenceTemperatureK = referenceTemperatureK;
        this.referencePressureBarAbsolute = referencePressureBarAbsolute;
        this.measurementUnitId = measurementUnitId;
        this.telemetryReading = telemetryReading;
        this.telemetryQualityAssessment = telemetryQualityAssessment;
    }
}
