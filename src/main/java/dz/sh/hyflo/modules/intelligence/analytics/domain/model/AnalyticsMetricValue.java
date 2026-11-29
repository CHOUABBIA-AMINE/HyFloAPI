/**
 *
 * @Project     : HyFloAPI
 * @Product     : Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : AnalyticsMetricValue
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Class
 * @Layer       : Model
 * @Module      : Modules / Intelligence / Analytics
 * @Package     : dz.sh.hyflo.modules.intelligence.analytics.domain.model
 *
 * @Description : Persists immutable business data and enforces local invariants.
 */

package dz.sh.hyflo.modules.intelligence.analytics.domain.model;

import dz.sh.hyflo.modules.foundation.reference.contract.MeasurementReference;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Locale;
import java.util.Set;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@org.hibernate.annotations.Check(name = "T_60_01_07_CK_01", constraints = "(F_03 IS NOT NULL AND F_10 IS NULL) OR (F_03 IS NULL AND F_10 IS NOT NULL AND F_10 > 0)")
@Table(name = "T_60_01_07", uniqueConstraints = {
    @UniqueConstraint(name = "T_60_01_07_UK_01", columnNames = {"F_11", "F_01"})
})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AnalyticsMetricValue {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "F_00")
    private Long id;

    @Column(name = "F_01", nullable = false, updatable = false)
    private int sequence;

    @Column(name = "F_02", nullable = false, updatable = false)
    private Instant observedAt;

    @Column(name = "F_03", nullable = true, updatable = false, length = 64)
    private String metricCode;

    @Column(name = "F_04", nullable = false, updatable = false, precision = 24, scale = 9)
    private BigDecimal numericValue;

    @Column(name = "F_05", nullable = true, updatable = false, length = 64)
    private String pressureBasis;

    @Column(name = "F_06", nullable = true, updatable = false, length = 64)
    private String volumeBasis;

    @Column(name = "F_07", nullable = true, updatable = false, precision = 24, scale = 9)
    private BigDecimal referenceTemperatureK;

    @Column(name = "F_08", nullable = true, updatable = false, precision = 24, scale = 9)
    private BigDecimal referencePressurePaAbsolute;

    @Column(name = "F_09", nullable = false, updatable = false)
    private Long measurementUnitId;

    @Column(name = "F_10", nullable = true, updatable = false)
    private Long measurementMetricId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_11", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_60_01_07_FK_01"))
    private AnalyticsRun analyticsRun;

    public AnalyticsMetricValue(int sequence, Instant observedAt, String metricCode, BigDecimal numericValue,
            String pressureBasis, String volumeBasis, BigDecimal referenceTemperatureK,
            BigDecimal referencePressurePaAbsolute, Long measurementUnitId, AnalyticsRun analyticsRun) {
        this(sequence, observedAt, metricCode, numericValue, pressureBasis, volumeBasis, referenceTemperatureK, referencePressurePaAbsolute, measurementUnitId, analyticsRun, null);
    }

    public AnalyticsMetricValue(int sequence, Instant observedAt, String metricCode, BigDecimal numericValue,
            String pressureBasis, String volumeBasis, BigDecimal referenceTemperatureK,
            BigDecimal referencePressurePaAbsolute, Long measurementUnitId, AnalyticsRun analyticsRun, MeasurementReference measurementReference) {
        if (sequence <= 0) {
            throw new IllegalArgumentException("Invalid sequence");
        }
        if (observedAt == null) {
            throw new IllegalArgumentException("observedAt is required");
        }
        metricCode = metricCode == null ? null : metricCode.strip().toUpperCase(Locale.ROOT);
        if (metricCode != null && !metricCode.matches("[A-Z][A-Z0-9_.-]{0,63}")) {
            throw new IllegalArgumentException("Invalid metricCode");
        }
        if (numericValue == null) {
            throw new IllegalArgumentException("numericValue is required");
        }
        if (numericValue.signum() != 0
                && (numericValue.stripTrailingZeros().scale() > 9
                || numericValue.precision() - numericValue.scale() > 15)) {
            throw new IllegalArgumentException("numericValue exceeds decimal precision");
        }
        pressureBasis = pressureBasis == null ? null : pressureBasis.strip().toUpperCase(Locale.ROOT);
        if (pressureBasis != null && (!pressureBasis.matches("[A-Z][A-Z0-9_.-]{0,63}"))) {
            throw new IllegalArgumentException("Invalid pressureBasis");
        }
        volumeBasis = volumeBasis == null ? null : volumeBasis.strip().toUpperCase(Locale.ROOT);
        if (volumeBasis != null && (!volumeBasis.matches("[A-Z][A-Z0-9_.-]{0,63}"))) {
            throw new IllegalArgumentException("Invalid volumeBasis");
        }
        if (referenceTemperatureK != null
                && referenceTemperatureK.signum() != 0
                && (referenceTemperatureK.stripTrailingZeros().scale() > 9
                || referenceTemperatureK.precision() - referenceTemperatureK.scale() > 15)) {
            throw new IllegalArgumentException("referenceTemperatureK exceeds decimal precision");
        }
        if (referencePressurePaAbsolute != null
                && referencePressurePaAbsolute.signum() != 0
                && (referencePressurePaAbsolute.stripTrailingZeros().scale() > 9
                || referencePressurePaAbsolute.precision() - referencePressurePaAbsolute.scale() > 15)) {
            throw new IllegalArgumentException("referencePressurePaAbsolute exceeds decimal precision");
        }
        if (measurementUnitId == null || measurementUnitId <= 0) {
            throw new IllegalArgumentException("Invalid measurementUnitId");
        }
        if (analyticsRun == null) {
            throw new IllegalArgumentException("analyticsRun is required");
        }
        if (volumeBasis != null && !Set.of("ACTUAL", "STANDARD").contains(volumeBasis)) {
            throw new IllegalArgumentException("Unsupported volume basis");
        }
        if (pressureBasis != null && !Set.of("ABSOLUTE", "GAUGE", "DIFFERENTIAL").contains(pressureBasis)) {
            throw new IllegalArgumentException("Unsupported pressure basis");
        }
        if ((referenceTemperatureK == null) != (referencePressurePaAbsolute == null)
                || ("STANDARD".equals(volumeBasis) != (referenceTemperatureK != null))) {
            throw new IllegalArgumentException("Standard volume requires both reference conditions");
        }
        if (referenceTemperatureK != null
                && (referenceTemperatureK.signum() <= 0
                || referencePressurePaAbsolute.signum() <= 0)) {
            throw new IllegalArgumentException("Reference temperature and absolute pressure must be positive");
        }
        if (!"SUCCEEDED".equals(analyticsRun.getLifecycleState())) {
            throw new IllegalArgumentException("Metric value requires a successful run");
        }

        this.sequence = sequence;
        this.observedAt = observedAt;
        if ((metricCode == null) == (measurementReference == null)) {
            throw new IllegalArgumentException("Exactly one metric identity form is required");
        }
        if (measurementReference != null) {
            measurementReference.requireNumeric(measurementUnitId, pressureBasis, volumeBasis,
                    referenceTemperatureK, referencePressurePaAbsolute);
        }
        this.measurementMetricId = measurementReference == null ? null : measurementReference.metricId();
        this.metricCode = metricCode;
        this.numericValue = numericValue;
        this.pressureBasis = pressureBasis;
        this.volumeBasis = volumeBasis;
        this.referenceTemperatureK = referenceTemperatureK;
        this.referencePressurePaAbsolute = referencePressurePaAbsolute;
        this.measurementUnitId = measurementUnitId;
        this.analyticsRun = analyticsRun;
    }
}
