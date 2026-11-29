/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : TelemetryReading
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Class
 * @Layer       : Model
 * @Module      : Modules / Operation / Telemetry
 * @Package     : dz.sh.hyflo.modules.operation.telemetry.domain.model
 *
 * @Description : Persists owner-controlled TelemetryReading business data.
 */

package dz.sh.hyflo.modules.operation.telemetry.domain.model;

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
@Table(name = "T_40_01_11")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class TelemetryReading {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "F_00")
    private Long id;

    @Column(name = "F_01", nullable = false, updatable = false)
    private LocalDate readingDate;

    @Column(name = "F_02", nullable = false, updatable = false)
    private Instant sourceTimestamp;

    @Column(name = "F_03", nullable = false, updatable = false)
    private Instant recordedAt;

    @Column(name = "F_04", nullable = false, updatable = false)
    private Instant receivedAt;

    @Column(name = "F_05", nullable = true, updatable = false)
    private Instant periodStart;

    @Column(name = "F_06", nullable = true, updatable = false)
    private Instant periodEnd;

    @Size(max = 160)
    @Column(name = "F_07", nullable = true, updatable = false, length = 160)
    private String sourceSequenceNumber;

    @Size(max = 160)
    @NotBlank
    @Column(name = "F_08", nullable = false, updatable = false, length = 160)
    private String correlationId;

    @Column(name = "F_09", nullable = true, updatable = false, precision = 24, scale = 9)
    private BigDecimal numericValue;

    @Size(max = 1000)
    @Column(name = "F_10", nullable = true, updatable = false, length = 1000)
    private String textValue;

    @Column(name = "F_11", nullable = true, updatable = false)
    private Boolean booleanValue;

    @Size(max = 64)
    @Column(name = "F_12", nullable = true, updatable = false, length = 64)
    private String pressureBasis;

    @Size(max = 64)
    @Column(name = "F_13", nullable = true, updatable = false, length = 64)
    private String volumeBasis;

    @Column(name = "F_14", nullable = true, updatable = false, precision = 24, scale = 9)
    private BigDecimal referenceTemperatureK;

    @Column(name = "F_15", nullable = true, updatable = false, precision = 24, scale = 9)
    private BigDecimal referencePressureBarAbsolute;

    @Size(max = 1000)
    @Column(name = "F_16", nullable = true, updatable = false, length = 1000)
    private String notes;

    @Size(max = 160)
    @Column(name = "F_17", nullable = true, updatable = false, length = 160)
    private String calculationMethod;

    @Column(name = "F_18", nullable = true, updatable = false)
    private Instant calculatedAt;

    @Column(name = "F_19", nullable = true, updatable = false)
    private Long measurementUnitId;

    @Column(name = "F_20", nullable = true, updatable = false)
    private Long productId;

    @Column(name = "F_21", nullable = true, updatable = false)
    private Long recordedByActorId;

    @Column(name = "F_22", nullable = true, updatable = false)
    private Long recordedByEmployeeId;

    @Column(name = "F_23", nullable = true, updatable = false)
    private Long operationTypeId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_24", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_40_01_11_FK_02"))
    private TelemetryPointBinding telemetryPointBinding;

    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "F_25", referencedColumnName = "F_00", nullable = true, updatable = false, foreignKey = @ForeignKey(name = "T_40_01_11_FK_03"))
    private TelemetryIngestionBatch telemetryIngestionBatch;

    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "F_26", referencedColumnName = "F_00", nullable = true, updatable = false, foreignKey = @ForeignKey(name = "T_40_01_11_FK_04"))
    private ReadingSlot readingSlot;

    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "F_27", referencedColumnName = "F_00", nullable = true, updatable = false, foreignKey = @ForeignKey(name = "T_40_01_11_FK_05"))
    private QualityFlag qualityFlag;

    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "F_28", referencedColumnName = "F_00", nullable = true, updatable = false, foreignKey = @ForeignKey(name = "T_40_01_11_FK_06"))
    private TelemetryReading sourceTelemetryReading;

    public TelemetryReading(LocalDate readingDate, Instant sourceTimestamp, Instant recordedAt, Instant receivedAt, Instant periodStart, Instant periodEnd, String sourceSequenceNumber, String correlationId, BigDecimal numericValue, String textValue, Boolean booleanValue, String pressureBasis, String volumeBasis, BigDecimal referenceTemperatureK, BigDecimal referencePressureBarAbsolute, String notes, String calculationMethod, Instant calculatedAt, Long measurementUnitId, Long productId, Long recordedByActorId, Long recordedByEmployeeId, TelemetryPointBinding telemetryPointBinding, TelemetryIngestionBatch telemetryIngestionBatch, ReadingSlot readingSlot, QualityFlag qualityFlag, Long operationTypeId, TelemetryReading sourceTelemetryReading, MeasurementReference measurementReference) {
        if (readingDate == null) {
            throw new IllegalArgumentException("readingDate is required");
        }
        if (sourceTimestamp == null) {
            throw new IllegalArgumentException("sourceTimestamp is required");
        }
        if (recordedAt == null) {
            throw new IllegalArgumentException("recordedAt is required");
        }
        if (receivedAt == null) {
            throw new IllegalArgumentException("receivedAt is required");
        }
        if (sourceSequenceNumber != null && (sourceSequenceNumber.isBlank() || sourceSequenceNumber.length() > 160)) {
            throw new IllegalArgumentException("Invalid sourceSequenceNumber");
        }
        if (correlationId == null || correlationId.isBlank() || correlationId.length() > 160) {
            throw new IllegalArgumentException("Invalid correlationId");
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
        if (notes != null && (notes.isBlank() || notes.length() > 1000)) {
            throw new IllegalArgumentException("Invalid notes");
        }
        if (calculationMethod != null && (calculationMethod.isBlank() || calculationMethod.length() > 160)) {
            throw new IllegalArgumentException("Invalid calculationMethod");
        }
        if (measurementUnitId != null && measurementUnitId <= 0) {
            throw new IllegalArgumentException("Invalid measurementUnitId");
        }
        if (productId != null && productId <= 0) {
            throw new IllegalArgumentException("Invalid productId");
        }
        if (recordedByActorId != null && recordedByActorId <= 0) {
            throw new IllegalArgumentException("Invalid recordedByActorId");
        }
        if (recordedByEmployeeId != null && recordedByEmployeeId <= 0) {
            throw new IllegalArgumentException("Invalid recordedByEmployeeId");
        }
        if (telemetryPointBinding == null) {
            throw new IllegalArgumentException("telemetryPointBinding is required");
        }
        if (sourceTimestamp != null && recordedAt != null && sourceTimestamp.compareTo(recordedAt) > 0) {
            throw new IllegalArgumentException("Invalid order: sourceTimestamp / recordedAt");
        }
        if (sourceTimestamp != null && receivedAt != null && sourceTimestamp.compareTo(receivedAt) > 0) {
            throw new IllegalArgumentException("Invalid order: sourceTimestamp / receivedAt");
        }
        if ((periodStart == null) != (periodEnd == null)) {
            throw new IllegalArgumentException("Paired evidence required: periodStart / periodEnd");
        }
        if (periodStart != null && periodEnd != null && periodStart.compareTo(periodEnd) >= 0) {
            throw new IllegalArgumentException("Invalid order: periodStart / periodEnd");
        }
        if (periodStart != null && (sourceTimestamp.compareTo(periodStart) < 0 || sourceTimestamp.compareTo(periodEnd) > 0)) {
            throw new IllegalArgumentException("Observation outside recorded period");
        }
        if (sourceTimestamp.compareTo(telemetryPointBinding.getEffectiveFrom()) < 0 || telemetryPointBinding.getEffectiveTo() != null && sourceTimestamp.compareTo(telemetryPointBinding.getEffectiveTo()) >= 0) {
            throw new IllegalArgumentException("Timestamp outside parent interval");
        }
        if ((numericValue == null ? 0 : 1) + (textValue == null ? 0 : 1) + (booleanValue == null ? 0 : 1) != 1) {
            throw new IllegalArgumentException("Exactly one typed value required");
        }
        if (!telemetryPointBinding.getTelemetryPoint().getValueType().equals(numericValue != null ? "NUMERIC" : textValue != null ? "TEXT" : "BOOLEAN")) {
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
        if ((calculationMethod == null) != (calculatedAt == null)) {
            throw new IllegalArgumentException("Paired evidence required: calculationMethod / calculatedAt");
        }
        if (calculatedAt != null && sourceTelemetryReading == null) {
            throw new IllegalArgumentException("Derived reading requires source evidence");
        }
        if (sourceTelemetryReading == this) {
            throw new IllegalArgumentException("Self-referencing reading");
        }
        if (sourceTimestamp != null && calculatedAt != null && sourceTimestamp.compareTo(calculatedAt) > 0) {
            throw new IllegalArgumentException("Invalid order: sourceTimestamp / calculatedAt");
        }
        if (telemetryIngestionBatch != null && !(telemetryIngestionBatch.getDataSource() == telemetryPointBinding.getDataSource() || (telemetryIngestionBatch.getDataSource() != null && telemetryPointBinding.getDataSource() != null && telemetryIngestionBatch.getDataSource().getId() != null && telemetryIngestionBatch.getDataSource().getId().equals(telemetryPointBinding.getDataSource().getId())))) {
            throw new IllegalArgumentException("Batch source differs from binding source");
        }
        if (operationTypeId != null && operationTypeId <= 0) {
            throw new IllegalArgumentException("Invalid operationTypeId");
        }
        var point = telemetryPointBinding.getTelemetryPoint();
        if (measurementReference == null || !point.getMeasurementMetricId().equals(measurementReference.metricId())) {
            throw new IllegalArgumentException("Reading metric differs from resolved point metric");
        }
        measurementReference.requirePoint(point.getValueType(), measurementUnitId);
        if (numericValue != null) {
            measurementReference.requireNumeric(measurementUnitId, pressureBasis, volumeBasis,
                    referenceTemperatureK, MeasurementReference.barAbsoluteToPa(referencePressureBarAbsolute));
        }
        this.readingDate = readingDate;
        this.sourceTimestamp = sourceTimestamp;
        this.recordedAt = recordedAt;
        this.receivedAt = receivedAt;
        this.periodStart = periodStart;
        this.periodEnd = periodEnd;
        this.sourceSequenceNumber = sourceSequenceNumber;
        this.correlationId = correlationId;
        this.numericValue = numericValue;
        this.textValue = textValue;
        this.booleanValue = booleanValue;
        this.pressureBasis = pressureBasis;
        this.volumeBasis = volumeBasis;
        this.referenceTemperatureK = referenceTemperatureK;
        this.referencePressureBarAbsolute = referencePressureBarAbsolute;
        this.notes = notes;
        this.calculationMethod = calculationMethod;
        this.calculatedAt = calculatedAt;
        this.measurementUnitId = measurementUnitId;
        this.productId = productId;
        this.recordedByActorId = recordedByActorId;
        this.recordedByEmployeeId = recordedByEmployeeId;
        this.telemetryPointBinding = telemetryPointBinding;
        this.telemetryIngestionBatch = telemetryIngestionBatch;
        this.readingSlot = readingSlot;
        this.qualityFlag = qualityFlag;
        this.operationTypeId = operationTypeId;
        this.sourceTelemetryReading = sourceTelemetryReading;
    }
}
