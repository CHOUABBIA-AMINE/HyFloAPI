/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : TelemetryPoint
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Class
 * @Layer       : Model
 * @Module      : Modules / Operation / Telemetry
 * @Package     : dz.sh.hyflo.modules.operation.telemetry.domain.model
 *
 * @Description : Persists owner-controlled TelemetryPoint business data.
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
@Table(name = "T_40_01_08", uniqueConstraints = {@UniqueConstraint(name = "T_40_01_08_UK_01", columnNames = {"F_01"})})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class TelemetryPoint {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "F_00")
    private Long id;

    @Size(max = 64)
    @NotBlank
    @Column(name = "F_01", nullable = false, updatable = false, length = 64)
    private String code;

    @Size(max = 120)
    @Column(name = "F_02", nullable = true, updatable = false, length = 120)
    private String nameAr;

    @Size(max = 120)
    @Column(name = "F_03", nullable = true, updatable = false, length = 120)
    private String nameFr;

    @Size(max = 120)
    @Column(name = "F_04", nullable = true, updatable = false, length = 120)
    private String nameEn;

    @Size(max = 64)
    @NotBlank
    @Column(name = "F_05", nullable = false, updatable = false, length = 64)
    private String valueType;

    @Column(name = "F_06", nullable = true, updatable = false)
    private Integer samplingPeriodSeconds;

    @Column(name = "F_07", nullable = false)
    private boolean active;

    @Column(name = "F_08", nullable = true, updatable = false)
    private Long measurementUnitId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_09", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_40_01_08_FK_01"))
    private MeasurementMetric measurementMetric;

    public TelemetryPoint(String code, String nameAr, String nameFr, String nameEn, String valueType, Integer samplingPeriodSeconds, boolean active, Long measurementUnitId, MeasurementMetric measurementMetric) {
        if (code != null) {
            code = code.strip().toUpperCase(Locale.ROOT);
        }
        if (code == null || (code.isBlank() || code.length() > 64)) {
            throw new IllegalArgumentException("Invalid code");
        }
        if (code != null && !code.matches("[A-Z][A-Z0-9_.-]{0,63}")) {
            throw new IllegalArgumentException("Invalid stable code");
        }
        if (nameAr != null && (nameAr.isBlank() || nameAr.length() > 120)) {
            throw new IllegalArgumentException("Invalid nameAr");
        }
        if (nameFr != null && (nameFr.isBlank() || nameFr.length() > 120)) {
            throw new IllegalArgumentException("Invalid nameFr");
        }
        if (nameEn != null && (nameEn.isBlank() || nameEn.length() > 120)) {
            throw new IllegalArgumentException("Invalid nameEn");
        }
        if (valueType != null) {
            valueType = valueType.strip().toUpperCase(Locale.ROOT);
        }
        if (valueType == null || (valueType.isBlank() || valueType.length() > 64)) {
            throw new IllegalArgumentException("Invalid valueType");
        }
        if (valueType != null && !valueType.matches("[A-Z][A-Z0-9_.-]{0,63}")) {
            throw new IllegalArgumentException("Invalid stable valueType");
        }
        if (samplingPeriodSeconds != null && samplingPeriodSeconds <= 0) {
            throw new IllegalArgumentException("Invalid samplingPeriodSeconds");
        }
        if (measurementUnitId != null && measurementUnitId <= 0) {
            throw new IllegalArgumentException("Invalid measurementUnitId");
        }
        if (measurementMetric == null) {
            throw new IllegalArgumentException("measurementMetric is required");
        }
        if (nameAr == null && nameFr == null && nameEn == null) {
            throw new IllegalArgumentException("At least one localized name is required");
        }
        if (!Set.of("NUMERIC", "TEXT", "BOOLEAN").contains(valueType)) {
            throw new IllegalArgumentException("Unsupported point value type");
        }
        if (valueType.equals("NUMERIC") != (measurementUnitId != null)) {
            throw new IllegalArgumentException("Numeric point requires a unit");
        }
        if (valueType.equals("NUMERIC") != (measurementMetric.getMeasurementDomainId() != null)) {
            throw new IllegalArgumentException("Numeric point requires a measurement domain");
        }
        this.code = code;
        this.nameAr = nameAr;
        this.nameFr = nameFr;
        this.nameEn = nameEn;
        this.valueType = valueType;
        this.samplingPeriodSeconds = samplingPeriodSeconds;
        this.active = active;
        this.measurementUnitId = measurementUnitId;
        this.measurementMetric = measurementMetric;
    }

    public void retire() {
        this.active = false;
    }
}
