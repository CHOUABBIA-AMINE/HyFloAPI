/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : ForecastSeries
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Class
 * @Layer       : Model
 * @Module      : Modules / Operation / Planning
 * @Package     : dz.sh.hyflo.modules.operation.planning.domain.model
 *
 * @Description : Persists owner-controlled ForecastSeries business data.
 */

package dz.sh.hyflo.modules.operation.planning.domain.model;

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
@Table(name = "T_40_03_08", uniqueConstraints = {@UniqueConstraint(name = "T_40_03_08_UK_01", columnNames = {"F_01"})})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ForecastSeries {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "F_00")
    private Long id;

    @Size(max = 64)
    @NotBlank
    @Column(name = "F_01", nullable = false, updatable = false, length = 64)
    private String code;

    @Size(max = 64)
    @NotBlank
    @Column(name = "F_02", nullable = false, updatable = false, length = 64)
    private String targetTypeCode;

    @Column(name = "F_03", nullable = false, updatable = false)
    private Instant generatedAt;

    @Size(max = 64)
    @NotBlank
    @Column(name = "F_04", nullable = false, updatable = false, length = 64)
    private String methodCode;

    @Column(name = "F_05", nullable = false, updatable = false)
    private Long targetId;

    @Column(name = "F_06", nullable = true, updatable = false)
    private Long productId;

    @Column(name = "F_07", nullable = true, updatable = false)
    private Long operationTypeId;

    @Column(name = "F_08", nullable = true, updatable = false)
    private Long supervisorEmployeeId;

    @Column(name = "F_09", nullable = true, updatable = false)
    private Long analyticsResultId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_10", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_40_03_08_FK_01"))
    private PlanningPeriod planningPeriod;

    public ForecastSeries(String code, String targetTypeCode, Instant generatedAt, String methodCode, Long targetId, Long productId, Long operationTypeId, Long supervisorEmployeeId, Long analyticsResultId, PlanningPeriod planningPeriod) {
        if (code != null) {
            code = code.strip().toUpperCase(Locale.ROOT);
        }
        if (code == null || (code.isBlank() || code.length() > 64)) {
            throw new IllegalArgumentException("Invalid code");
        }
        if (code != null && !code.matches("[A-Z][A-Z0-9_.-]{0,63}")) {
            throw new IllegalArgumentException("Invalid stable code");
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
        if (generatedAt == null) {
            throw new IllegalArgumentException("generatedAt is required");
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
        if (targetId == null || targetId <= 0) {
            throw new IllegalArgumentException("Invalid targetId");
        }
        if (productId != null && productId <= 0) {
            throw new IllegalArgumentException("Invalid productId");
        }
        if (operationTypeId != null && operationTypeId <= 0) {
            throw new IllegalArgumentException("Invalid operationTypeId");
        }
        if (supervisorEmployeeId != null && supervisorEmployeeId <= 0) {
            throw new IllegalArgumentException("Invalid supervisorEmployeeId");
        }
        if (analyticsResultId != null && analyticsResultId <= 0) {
            throw new IllegalArgumentException("Invalid analyticsResultId");
        }
        if (planningPeriod == null) {
            throw new IllegalArgumentException("planningPeriod is required");
        }
        this.code = code;
        this.targetTypeCode = targetTypeCode;
        this.generatedAt = generatedAt;
        this.methodCode = methodCode;
        this.targetId = targetId;
        this.productId = productId;
        this.operationTypeId = operationTypeId;
        this.supervisorEmployeeId = supervisorEmployeeId;
        this.analyticsResultId = analyticsResultId;
        this.planningPeriod = planningPeriod;
    }
}
