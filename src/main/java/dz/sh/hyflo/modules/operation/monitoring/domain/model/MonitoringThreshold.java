/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : MonitoringThreshold
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Class
 * @Layer       : Model
 * @Module      : Modules / Operation / Monitoring
 * @Package     : dz.sh.hyflo.modules.operation.monitoring.domain.model
 *
 * @Description : Persists owner-controlled MonitoringThreshold business data.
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
@Table(name = "T_40_02_04", uniqueConstraints = {@UniqueConstraint(name = "T_40_02_04_UK_01", columnNames = {"F_12", "F_01"})})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class MonitoringThreshold {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "F_00")
    private Long id;

    @Column(name = "F_01", nullable = false, updatable = false)
    private int revisionNumber;

    @Column(name = "F_02", nullable = true, updatable = false, precision = 24, scale = 9)
    private BigDecimal lowValue;

    @Column(name = "F_03", nullable = true, updatable = false, precision = 24, scale = 9)
    private BigDecimal highValue;

    @Column(name = "F_04", nullable = true, updatable = false, precision = 24, scale = 9)
    private BigDecimal tolerance;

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

    @Column(name = "F_09", nullable = false, updatable = false)
    private Instant validFrom;

    @Column(name = "F_10", nullable = true, updatable = false)
    private Instant validTo;

    @Column(name = "F_11", nullable = false, updatable = false)
    private Long measurementUnitId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_12", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_40_02_04_FK_01"))
    private MonitoringRule monitoringRule;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_13", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_40_02_04_FK_02"))
    private MonitoringSeverity monitoringSeverity;

    public MonitoringThreshold(int revisionNumber, BigDecimal lowValue, BigDecimal highValue, BigDecimal tolerance, String pressureBasis, String volumeBasis, BigDecimal referenceTemperatureK, BigDecimal referencePressureBarAbsolute, Instant validFrom, Instant validTo, Long measurementUnitId, MonitoringRule monitoringRule, MonitoringSeverity monitoringSeverity) {
        if (revisionNumber <= 0) {
            throw new IllegalArgumentException("Invalid revisionNumber");
        }
        if (lowValue != null && (lowValue.stripTrailingZeros().scale() > 9 || lowValue.precision() - lowValue.scale() > 15)) {
            throw new IllegalArgumentException("Value exceeds storage precision for lowValue");
        }
        if (highValue != null && (highValue.stripTrailingZeros().scale() > 9 || highValue.precision() - highValue.scale() > 15)) {
            throw new IllegalArgumentException("Value exceeds storage precision for highValue");
        }
        if (tolerance != null && (tolerance.stripTrailingZeros().scale() > 9 || tolerance.precision() - tolerance.scale() > 15)) {
            throw new IllegalArgumentException("Value exceeds storage precision for tolerance");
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
        if (validFrom == null) {
            throw new IllegalArgumentException("validFrom is required");
        }
        if (measurementUnitId == null || measurementUnitId <= 0) {
            throw new IllegalArgumentException("Invalid measurementUnitId");
        }
        if (monitoringRule == null) {
            throw new IllegalArgumentException("monitoringRule is required");
        }
        if (monitoringSeverity == null) {
            throw new IllegalArgumentException("monitoringSeverity is required");
        }
        if (lowValue == null && highValue == null) {
            throw new IllegalArgumentException("Threshold requires a bound");
        }
        if (lowValue != null && highValue != null && lowValue.compareTo(highValue) > 0) {
            throw new IllegalArgumentException("Invalid order: lowValue / highValue");
        }
        if (tolerance != null && tolerance.signum() < 0) {
            throw new IllegalArgumentException("Expected nonnegative tolerance");
        }
        if (validFrom != null && validTo != null && validFrom.compareTo(validTo) >= 0) {
            throw new IllegalArgumentException("Invalid order: validFrom / validTo");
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
        this.revisionNumber = revisionNumber;
        this.lowValue = lowValue;
        this.highValue = highValue;
        this.tolerance = tolerance;
        this.pressureBasis = pressureBasis;
        this.volumeBasis = volumeBasis;
        this.referenceTemperatureK = referenceTemperatureK;
        this.referencePressureBarAbsolute = referencePressureBarAbsolute;
        this.validFrom = validFrom;
        this.validTo = validTo;
        this.measurementUnitId = measurementUnitId;
        this.monitoringRule = monitoringRule;
        this.monitoringSeverity = monitoringSeverity;
    }
}
