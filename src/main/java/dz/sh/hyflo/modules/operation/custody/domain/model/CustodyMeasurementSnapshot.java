/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : CustodyMeasurementSnapshot
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Class
 * @Layer       : Model
 * @Module      : Modules / Operation / Custody
 * @Package     : dz.sh.hyflo.modules.operation.custody.domain.model
 *
 * @Description : Persists owner-controlled CustodyMeasurementSnapshot business data.
 */

package dz.sh.hyflo.modules.operation.custody.domain.model;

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
@org.hibernate.annotations.Check(name = "T_40_04_08_CK_01", constraints = "(F_01 IS NOT NULL AND F_14 IS NULL) OR (F_01 IS NULL AND F_14 IS NOT NULL AND F_14 > 0)")
@Table(name = "T_40_04_08")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CustodyMeasurementSnapshot {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "F_00")
    private Long id;

    @Size(max = 64)
    @Column(name = "F_01", nullable = true, updatable = false, length = 64)
    private String metricCode;

    @Column(name = "F_02", nullable = false, updatable = false)
    private Instant measuredAt;

    @Column(name = "F_03", nullable = false, updatable = false, precision = 24, scale = 9)
    private BigDecimal observedValue;

    @Column(name = "F_04", nullable = true, updatable = false, precision = 24, scale = 9)
    private BigDecimal correctedValue;

    @Column(name = "F_05", nullable = true, updatable = false, precision = 24, scale = 9)
    private BigDecimal referenceTemperatureK;

    @Column(name = "F_06", nullable = true, updatable = false, precision = 24, scale = 9)
    private BigDecimal referencePressureBarAbsolute;

    @Column(name = "F_07", nullable = false, updatable = false)
    private boolean acceptedForCustody;

    @Size(max = 160)
    @NotBlank
    @Column(name = "F_08", nullable = false, updatable = false, length = 160)
    private String qualityCodeSnapshot;

    @Column(name = "F_09", nullable = true, updatable = false, length = 64)
    private String pressureBasis;

    @Column(name = "F_10", nullable = true, updatable = false, length = 64)
    private String volumeBasis;

    @Column(name = "F_11", nullable = false, updatable = false)
    private Long observedUnitId;

    @Column(name = "F_12", nullable = true, updatable = false)
    private Long correctedUnitId;

    @Column(name = "F_13", nullable = false, updatable = false)
    private Long trustedTelemetryReadingId;

    @Column(name = "F_14", nullable = true, updatable = false)
    private Long measurementMetricId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_15", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_40_04_08_FK_01"))
    private CustodyMeasurementPeriod custodyMeasurementPeriod;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_16", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_40_04_08_FK_02"))
    private CustodyMeteringSystem custodyMeteringSystem;

    public CustodyMeasurementSnapshot(String metricCode, Instant measuredAt, BigDecimal observedValue, BigDecimal correctedValue, BigDecimal referenceTemperatureK, BigDecimal referencePressureBarAbsolute, boolean acceptedForCustody, String qualityCodeSnapshot, Long observedUnitId, Long correctedUnitId, Long trustedTelemetryReadingId, CustodyMeasurementPeriod custodyMeasurementPeriod, CustodyMeteringSystem custodyMeteringSystem) {
        this(metricCode, measuredAt, observedValue, correctedValue, referenceTemperatureK, referencePressureBarAbsolute, acceptedForCustody, qualityCodeSnapshot, observedUnitId, correctedUnitId, trustedTelemetryReadingId, custodyMeasurementPeriod, custodyMeteringSystem, null, null, null, null);
    }

    public CustodyMeasurementSnapshot(String metricCode, Instant measuredAt, BigDecimal observedValue, BigDecimal correctedValue, BigDecimal referenceTemperatureK, BigDecimal referencePressureBarAbsolute, boolean acceptedForCustody, String qualityCodeSnapshot, Long observedUnitId, Long correctedUnitId, Long trustedTelemetryReadingId, CustodyMeasurementPeriod custodyMeasurementPeriod, CustodyMeteringSystem custodyMeteringSystem, MeasurementReference measurementReference, MeasurementReference correctedReference, String pressureBasis, String volumeBasis) {
        if (metricCode != null) {
            metricCode = metricCode.strip().toUpperCase(Locale.ROOT);
        }
        if (metricCode != null && (metricCode.isBlank() || metricCode.length() > 64)) {
            throw new IllegalArgumentException("Invalid metricCode");
        }
        if (metricCode != null && !metricCode.matches("[A-Z][A-Z0-9_.-]{0,63}")) {
            throw new IllegalArgumentException("Invalid stable metricCode");
        }
        if (measuredAt == null) {
            throw new IllegalArgumentException("measuredAt is required");
        }
        if (observedValue == null) {
            throw new IllegalArgumentException("observedValue is required");
        }
        if (observedValue != null && (observedValue.stripTrailingZeros().scale() > 9 || observedValue.precision() - observedValue.scale() > 15)) {
            throw new IllegalArgumentException("Value exceeds storage precision for observedValue");
        }
        if (correctedValue != null && (correctedValue.stripTrailingZeros().scale() > 9 || correctedValue.precision() - correctedValue.scale() > 15)) {
            throw new IllegalArgumentException("Value exceeds storage precision for correctedValue");
        }
        if (referenceTemperatureK != null && (referenceTemperatureK.stripTrailingZeros().scale() > 9 || referenceTemperatureK.precision() - referenceTemperatureK.scale() > 15)) {
            throw new IllegalArgumentException("Value exceeds storage precision for referenceTemperatureK");
        }
        if (referencePressureBarAbsolute != null && (referencePressureBarAbsolute.stripTrailingZeros().scale() > 9 || referencePressureBarAbsolute.precision() - referencePressureBarAbsolute.scale() > 15)) {
            throw new IllegalArgumentException("Value exceeds storage precision for referencePressureBarAbsolute");
        }
        if (qualityCodeSnapshot == null || (qualityCodeSnapshot.isBlank() || qualityCodeSnapshot.length() > 160)) {
            throw new IllegalArgumentException("Invalid qualityCodeSnapshot");
        }
        if (observedUnitId == null || observedUnitId <= 0) {
            throw new IllegalArgumentException("Invalid observedUnitId");
        }
        if (correctedUnitId != null && correctedUnitId <= 0) {
            throw new IllegalArgumentException("Invalid correctedUnitId");
        }
        if (trustedTelemetryReadingId == null || trustedTelemetryReadingId <= 0) {
            throw new IllegalArgumentException("Invalid trustedTelemetryReadingId");
        }
        if (custodyMeasurementPeriod == null) {
            throw new IllegalArgumentException("custodyMeasurementPeriod is required");
        }
        if (custodyMeteringSystem == null) {
            throw new IllegalArgumentException("custodyMeteringSystem is required");
        }
        if (measuredAt.compareTo(custodyMeasurementPeriod.getPeriodStart()) < 0 || custodyMeasurementPeriod.getPeriodEnd() != null && measuredAt.compareTo(custodyMeasurementPeriod.getPeriodEnd()) > 0) {
            throw new IllegalArgumentException("Timestamp outside parent interval");
        }
        if (measuredAt.compareTo(custodyMeteringSystem.getValidFrom()) < 0 || custodyMeteringSystem.getValidTo() != null && measuredAt.compareTo(custodyMeteringSystem.getValidTo()) > 0) {
            throw new IllegalArgumentException("Timestamp outside parent interval");
        }
        if (!(custodyMeteringSystem.getCustodyTransferPoint() == custodyMeasurementPeriod.getCustodyAgreement().getCustodyTransferPoint() || (custodyMeteringSystem.getCustodyTransferPoint() != null && custodyMeasurementPeriod.getCustodyAgreement().getCustodyTransferPoint() != null && custodyMeteringSystem.getCustodyTransferPoint().getId() != null && custodyMeteringSystem.getCustodyTransferPoint().getId().equals(custodyMeasurementPeriod.getCustodyAgreement().getCustodyTransferPoint().getId())))) {
            throw new IllegalArgumentException("Metering system belongs to another transfer point");
        }
        if ((correctedValue == null) != (correctedUnitId == null)) {
            throw new IllegalArgumentException("Paired evidence required: correctedValue / correctedUnitId");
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
        if ((metricCode == null) == (measurementReference == null)) {
            throw new IllegalArgumentException("Exactly one metric identity form is required");
        }
        if (measurementReference != null) {
            pressureBasis = pressureBasis == null ? null : pressureBasis.strip().toUpperCase(Locale.ROOT);
            volumeBasis = volumeBasis == null ? null : volumeBasis.strip().toUpperCase(Locale.ROOT);
            measurementReference.requireNumeric(observedUnitId, pressureBasis, volumeBasis,
                    referenceTemperatureK, MeasurementReference.barAbsoluteToPa(referencePressureBarAbsolute));
            if ((correctedUnitId == null) != (correctedReference == null)) {
                throw new IllegalArgumentException("Corrected measurement requires its resolved unit");
            }
            if (correctedReference != null) {
                if (!measurementReference.metricId().equals(correctedReference.metricId())
                        || !measurementReference.metric().equals(correctedReference.metric())) {
                    throw new IllegalArgumentException("Corrected measurement metric mismatch");
                }
                correctedReference.requireNumeric(correctedUnitId, pressureBasis, volumeBasis,
                        referenceTemperatureK, MeasurementReference.barAbsoluteToPa(referencePressureBarAbsolute));
            }
        } else if (correctedReference != null || pressureBasis != null || volumeBasis != null) {
            throw new IllegalArgumentException("Unqualified history cannot claim resolved measurement basis");
        }
        this.pressureBasis = pressureBasis;
        this.volumeBasis = volumeBasis;
        this.measurementMetricId = measurementReference == null ? null : measurementReference.metricId();
        this.metricCode = metricCode;
        this.measuredAt = measuredAt;
        this.observedValue = observedValue;
        this.correctedValue = correctedValue;
        this.referenceTemperatureK = referenceTemperatureK;
        this.referencePressureBarAbsolute = referencePressureBarAbsolute;
        this.acceptedForCustody = acceptedForCustody;
        this.qualityCodeSnapshot = qualityCodeSnapshot;
        this.observedUnitId = observedUnitId;
        this.correctedUnitId = correctedUnitId;
        this.trustedTelemetryReadingId = trustedTelemetryReadingId;
        this.custodyMeasurementPeriod = custodyMeasurementPeriod;
        this.custodyMeteringSystem = custodyMeteringSystem;
    }
}
