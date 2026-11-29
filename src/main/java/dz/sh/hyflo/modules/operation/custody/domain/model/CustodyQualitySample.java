/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : CustodyQualitySample
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Class
 * @Layer       : Model
 * @Module      : Modules / Operation / Custody
 * @Package     : dz.sh.hyflo.modules.operation.custody.domain.model
 *
 * @Description : Persists owner-controlled CustodyQualitySample business data.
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
@org.hibernate.annotations.Check(name = "T_40_04_14_CK_01", constraints = "(F_03 IS NOT NULL AND F_08 IS NULL) OR (F_03 IS NULL AND F_08 IS NOT NULL AND F_08 > 0)")
@Table(name = "T_40_04_14", uniqueConstraints = {@UniqueConstraint(name = "T_40_04_14_UK_01", columnNames = {"F_09", "F_01", "F_03"}), @UniqueConstraint(name = "T_40_04_14_UK_02", columnNames = {"F_09", "F_01", "F_08"})})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CustodyQualitySample {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "F_00")
    private Long id;

    @Size(max = 64)
    @NotBlank
    @Column(name = "F_01", nullable = false, updatable = false, length = 64)
    private String sampleCode;

    @Column(name = "F_02", nullable = false, updatable = false)
    private Instant sampledAt;

    @Size(max = 64)
    @Column(name = "F_03", nullable = true, updatable = false, length = 64)
    private String metricCode;

    @Column(name = "F_04", nullable = false, updatable = false, precision = 24, scale = 9)
    private BigDecimal measuredValue;

    @Column(name = "F_05", nullable = false, updatable = false)
    private Long measurementUnitId;

    @Column(name = "F_06", nullable = true, updatable = false)
    private Long certificateDocumentVersionId;

    @Column(name = "F_07", nullable = false, updatable = false)
    private Long sampledByActorId;

    @Column(name = "F_08", nullable = true, updatable = false)
    private Long measurementMetricId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_09", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_40_04_14_FK_01"))
    private CustodyMeasurementPeriod custodyMeasurementPeriod;

    public CustodyQualitySample(String sampleCode, Instant sampledAt, String metricCode, BigDecimal measuredValue, Long measurementUnitId, Long certificateDocumentVersionId, Long sampledByActorId, CustodyMeasurementPeriod custodyMeasurementPeriod) {
        this(sampleCode, sampledAt, metricCode, measuredValue, measurementUnitId, certificateDocumentVersionId, sampledByActorId, custodyMeasurementPeriod, null);
    }

    public CustodyQualitySample(String sampleCode, Instant sampledAt, String metricCode, BigDecimal measuredValue, Long measurementUnitId, Long certificateDocumentVersionId, Long sampledByActorId, CustodyMeasurementPeriod custodyMeasurementPeriod, MeasurementReference measurementReference) {
        if (sampleCode != null) {
            sampleCode = sampleCode.strip().toUpperCase(Locale.ROOT);
        }
        if (sampleCode == null || (sampleCode.isBlank() || sampleCode.length() > 64)) {
            throw new IllegalArgumentException("Invalid sampleCode");
        }
        if (sampleCode != null && !sampleCode.matches("[A-Z][A-Z0-9_.-]{0,63}")) {
            throw new IllegalArgumentException("Invalid stable sampleCode");
        }
        if (sampledAt == null) {
            throw new IllegalArgumentException("sampledAt is required");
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
        if (measuredValue == null) {
            throw new IllegalArgumentException("measuredValue is required");
        }
        if (measuredValue != null && (measuredValue.stripTrailingZeros().scale() > 9 || measuredValue.precision() - measuredValue.scale() > 15)) {
            throw new IllegalArgumentException("Value exceeds storage precision for measuredValue");
        }
        if (measurementUnitId == null || measurementUnitId <= 0) {
            throw new IllegalArgumentException("Invalid measurementUnitId");
        }
        if (certificateDocumentVersionId != null && certificateDocumentVersionId <= 0) {
            throw new IllegalArgumentException("Invalid certificateDocumentVersionId");
        }
        if (sampledByActorId == null || sampledByActorId <= 0) {
            throw new IllegalArgumentException("Invalid sampledByActorId");
        }
        if (custodyMeasurementPeriod == null) {
            throw new IllegalArgumentException("custodyMeasurementPeriod is required");
        }
        if (sampledAt.compareTo(custodyMeasurementPeriod.getPeriodStart()) < 0 || custodyMeasurementPeriod.getPeriodEnd() != null && sampledAt.compareTo(custodyMeasurementPeriod.getPeriodEnd()) > 0) {
            throw new IllegalArgumentException("Timestamp outside parent interval");
        }
        this.sampleCode = sampleCode;
        this.sampledAt = sampledAt;
        if ((metricCode == null) == (measurementReference == null)) {
            throw new IllegalArgumentException("Exactly one metric identity form is required");
        }
        if (measurementReference != null) {
            // This record has no pressure/volume basis columns; reject qualified quantities requiring them.
            measurementReference.requireNumeric(measurementUnitId, null, null, null, null);
        }
        this.measurementMetricId = measurementReference == null ? null : measurementReference.metricId();
        this.metricCode = metricCode;
        this.measuredValue = measuredValue;
        this.measurementUnitId = measurementUnitId;
        this.certificateDocumentVersionId = certificateDocumentVersionId;
        this.sampledByActorId = sampledByActorId;
        this.custodyMeasurementPeriod = custodyMeasurementPeriod;
    }
}
