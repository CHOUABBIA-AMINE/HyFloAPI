/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : MonitoringRule
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Class
 * @Layer       : Model
 * @Module      : Modules / Operation / Monitoring
 * @Package     : dz.sh.hyflo.modules.operation.monitoring.domain.model
 *
 * @Description : Persists owner-controlled MonitoringRule business data.
 */

package dz.sh.hyflo.modules.operation.monitoring.domain.model;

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
@org.hibernate.annotations.Check(name = "T_40_02_03_CK_01", constraints = "(F_06 IS NOT NULL AND F_11 IS NULL) OR (F_06 IS NULL AND F_11 IS NOT NULL AND F_11 > 0)")
@org.hibernate.annotations.Check(name = "T_40_02_03_CK_02", constraints = "(F_12 IS NULL AND F_13 IS NULL) OR (F_12 IS NOT NULL AND F_13 IS NOT NULL AND F_12 > 0 AND F_13 > 0)")
@Table(name = "T_40_02_03", uniqueConstraints = {@UniqueConstraint(name = "T_40_02_03_UK_01", columnNames = {"F_01"})})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class MonitoringRule {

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
    private String targetTypeCode;

    @Size(max = 64)
    @Column(name = "F_06", nullable = true, updatable = false, length = 64)
    private String metricCode;

    @Column(name = "F_07", nullable = false)
    private boolean active;

    @Column(name = "F_08", nullable = false, updatable = false)
    private Long createdByActorId;

    @Column(name = "F_09", nullable = false, updatable = false)
    private Long targetId;

    @Column(name = "F_10", nullable = true, updatable = false)
    private Long telemetryPointId;

    @Column(name = "F_11", nullable = true, updatable = false)
    private Long measurementMetricId;

    @Column(name = "F_12", updatable = false)
    private Long ownerCompanyId;

    @Column(name = "F_13", updatable = false)
    private Long telemetryPointBindingId;

    public MonitoringRule(String code, String nameAr, String nameFr, String nameEn, String targetTypeCode, String metricCode, boolean active, Long createdByActorId, Long targetId, Long telemetryPointId) {
        this(code, nameAr, nameFr, nameEn, targetTypeCode, metricCode, active, createdByActorId, targetId, telemetryPointId, null);
    }

    public MonitoringRule(String code, String nameAr, String nameFr, String nameEn, String targetTypeCode, String metricCode, boolean active, Long createdByActorId, Long targetId, Long telemetryPointId, MeasurementReference.Metric measurementReference) {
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
        if (targetTypeCode != null) {
            targetTypeCode = targetTypeCode.strip().toUpperCase(Locale.ROOT);
        }
        if (targetTypeCode == null || (targetTypeCode.isBlank() || targetTypeCode.length() > 64)) {
            throw new IllegalArgumentException("Invalid targetTypeCode");
        }
        if (targetTypeCode != null && !targetTypeCode.matches("[A-Z][A-Z0-9_.-]{0,63}")) {
            throw new IllegalArgumentException("Invalid stable targetTypeCode");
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
        if (createdByActorId == null || createdByActorId <= 0) {
            throw new IllegalArgumentException("Invalid createdByActorId");
        }
        if (targetId == null || targetId <= 0) {
            throw new IllegalArgumentException("Invalid targetId");
        }
        if (telemetryPointId != null && telemetryPointId <= 0) {
            throw new IllegalArgumentException("Invalid telemetryPointId");
        }
        if (nameAr == null && nameFr == null && nameEn == null) {
            throw new IllegalArgumentException("At least one localized name is required");
        }
        this.code = code;
        this.nameAr = nameAr;
        this.nameFr = nameFr;
        this.nameEn = nameEn;
        this.targetTypeCode = targetTypeCode;
        if ((metricCode == null) == (measurementReference == null)) {
            throw new IllegalArgumentException("Exactly one metric identity form is required");
        }
        this.measurementMetricId = measurementReference == null ? null : measurementReference.id();
        this.metricCode = metricCode;
        this.active = active;
        this.createdByActorId = createdByActorId;
        this.targetId = targetId;
        this.telemetryPointId = telemetryPointId;
    }

    public MonitoringRule(String code, String nameAr, String nameFr, String nameEn, Long actorId,
            Long companyId, Long systemId, Long pointId, Long bindingId, MeasurementReference.Metric metric) {
        this(code, nameAr, nameFr, nameEn, "PIPELINE_SYSTEM", null, true, actorId, systemId, pointId, metric);
        if (companyId == null || companyId <= 0 || bindingId == null || bindingId <= 0
                || pointId == null || metric == null || !"PRESSURE".equals(metric.domainCode()))
            throw new IllegalArgumentException("Invalid pressure monitoring context");
        this.ownerCompanyId = companyId;
        this.telemetryPointBindingId = bindingId;
    }

    public void retire() {
        this.active = false;
    }
}
