/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : CustodyQuantityCalculation
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Class
 * @Layer       : Model
 * @Module      : Modules / Operation / Custody
 * @Package     : dz.sh.hyflo.modules.operation.custody.domain.model
 *
 * @Description : Persists owner-controlled CustodyQuantityCalculation business data.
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
@Table(name = "T_40_04_09", uniqueConstraints = {@UniqueConstraint(name = "T_40_04_09_UK_01", columnNames = {"F_01"})})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CustodyQuantityCalculation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "F_00")
    private Long id;

    @Size(max = 160)
    @NotBlank
    @Column(name = "F_01", nullable = false, updatable = false, length = 160)
    private String calculationNumber;

    @Size(max = 64)
    @NotBlank
    @Column(name = "F_02", nullable = false, updatable = false, length = 64)
    private String methodCode;

    @Column(name = "F_03", nullable = false, updatable = false)
    private Instant calculatedAt;

    @Column(name = "F_04", nullable = false, updatable = false, precision = 24, scale = 9)
    private BigDecimal observedQuantity;

    @Column(name = "F_05", nullable = true, updatable = false, precision = 24, scale = 9)
    private BigDecimal correctedQuantity;

    @Column(name = "F_06", nullable = true, updatable = false, precision = 24, scale = 9)
    private BigDecimal correctionFactor;

    @Column(name = "F_07", nullable = true, updatable = false, precision = 24, scale = 9)
    private BigDecimal referenceTemperatureK;

    @Column(name = "F_08", nullable = true, updatable = false, precision = 24, scale = 9)
    private BigDecimal referencePressureBarAbsolute;

    @Column(name = "F_09", nullable = true, updatable = false)
    private Long evidenceFileId;

    @Column(name = "F_10", nullable = false, updatable = false)
    private Long observedUnitId;

    @Column(name = "F_11", nullable = true, updatable = false)
    private Long correctedUnitId;

    @Column(name = "F_12", nullable = false, updatable = false)
    private Long calculatedByActorId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_13", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_40_04_09_FK_01"))
    private CustodyMeasurementPeriod custodyMeasurementPeriod;

    public CustodyQuantityCalculation(String calculationNumber, String methodCode, Instant calculatedAt, BigDecimal observedQuantity, BigDecimal correctedQuantity, BigDecimal correctionFactor, BigDecimal referenceTemperatureK, BigDecimal referencePressureBarAbsolute, Long evidenceFileId, Long observedUnitId, Long correctedUnitId, Long calculatedByActorId, CustodyMeasurementPeriod custodyMeasurementPeriod) {
        if (calculationNumber == null || (calculationNumber.isBlank() || calculationNumber.length() > 160)) {
            throw new IllegalArgumentException("Invalid calculationNumber");
        }
        if (methodCode != null) {
            methodCode = methodCode.strip().toUpperCase(Locale.ROOT);
        }
        if (methodCode == null || (methodCode.isBlank() || methodCode.length() > 64)) {
            throw new IllegalArgumentException("Invalid methodCode");
        }
        if (methodCode != null && !methodCode.matches("[A-Z][A-Z0-9_.-]{0,63}")) {
            throw new IllegalArgumentException("Invalid stable methodCode");
        }
        if (calculatedAt == null) {
            throw new IllegalArgumentException("calculatedAt is required");
        }
        if (observedQuantity == null) {
            throw new IllegalArgumentException("observedQuantity is required");
        }
        if (observedQuantity != null && (observedQuantity.stripTrailingZeros().scale() > 9 || observedQuantity.precision() - observedQuantity.scale() > 15)) {
            throw new IllegalArgumentException("Value exceeds storage precision for observedQuantity");
        }
        if (correctedQuantity != null && (correctedQuantity.stripTrailingZeros().scale() > 9 || correctedQuantity.precision() - correctedQuantity.scale() > 15)) {
            throw new IllegalArgumentException("Value exceeds storage precision for correctedQuantity");
        }
        if (correctionFactor != null && (correctionFactor.stripTrailingZeros().scale() > 9 || correctionFactor.precision() - correctionFactor.scale() > 15)) {
            throw new IllegalArgumentException("Value exceeds storage precision for correctionFactor");
        }
        if (referenceTemperatureK != null && (referenceTemperatureK.stripTrailingZeros().scale() > 9 || referenceTemperatureK.precision() - referenceTemperatureK.scale() > 15)) {
            throw new IllegalArgumentException("Value exceeds storage precision for referenceTemperatureK");
        }
        if (referencePressureBarAbsolute != null && (referencePressureBarAbsolute.stripTrailingZeros().scale() > 9 || referencePressureBarAbsolute.precision() - referencePressureBarAbsolute.scale() > 15)) {
            throw new IllegalArgumentException("Value exceeds storage precision for referencePressureBarAbsolute");
        }
        if (evidenceFileId != null && evidenceFileId <= 0) {
            throw new IllegalArgumentException("Invalid evidenceFileId");
        }
        if (observedUnitId == null || observedUnitId <= 0) {
            throw new IllegalArgumentException("Invalid observedUnitId");
        }
        if (correctedUnitId != null && correctedUnitId <= 0) {
            throw new IllegalArgumentException("Invalid correctedUnitId");
        }
        if (calculatedByActorId == null || calculatedByActorId <= 0) {
            throw new IllegalArgumentException("Invalid calculatedByActorId");
        }
        if (custodyMeasurementPeriod == null) {
            throw new IllegalArgumentException("custodyMeasurementPeriod is required");
        }
        if ((correctedQuantity == null) != (correctedUnitId == null)) {
            throw new IllegalArgumentException("Paired evidence required: correctedQuantity / correctedUnitId");
        }
        if (correctionFactor != null && correctionFactor.signum() <= 0) {
            throw new IllegalArgumentException("Expected positive correctionFactor");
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
        if (correctionFactor != null && correctedQuantity == null) {
            throw new IllegalArgumentException("Correction factor requires corrected quantity");
        }
        if (calculatedAt.compareTo(custodyMeasurementPeriod.getPeriodStart()) < 0) {
            throw new IllegalArgumentException("Calculation predates measurement period");
        }
        this.calculationNumber = calculationNumber;
        this.methodCode = methodCode;
        this.calculatedAt = calculatedAt;
        this.observedQuantity = observedQuantity;
        this.correctedQuantity = correctedQuantity;
        this.correctionFactor = correctionFactor;
        this.referenceTemperatureK = referenceTemperatureK;
        this.referencePressureBarAbsolute = referencePressureBarAbsolute;
        this.evidenceFileId = evidenceFileId;
        this.observedUnitId = observedUnitId;
        this.correctedUnitId = correctedUnitId;
        this.calculatedByActorId = calculatedByActorId;
        this.custodyMeasurementPeriod = custodyMeasurementPeriod;
    }
}
