/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : TelemetryPointBinding
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Class
 * @Layer       : Model
 * @Module      : Modules / Operation / Telemetry
 * @Package     : dz.sh.hyflo.modules.operation.telemetry.domain.model
 *
 * @Description : Persists owner-controlled TelemetryPointBinding business data.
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
@Table(name = "T_40_01_09", uniqueConstraints = {@UniqueConstraint(name = "T_40_01_09_UK_01", columnNames = {"F_06", "F_02"})})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class TelemetryPointBinding {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "F_00")
    private Long id;

    @Size(max = 64)
    @NotBlank
    @Column(name = "F_01", nullable = false, updatable = false, length = 64)
    private String targetTypeCode;

    @Column(name = "F_02", nullable = false, updatable = false)
    private Instant effectiveFrom;

    @Column(name = "F_03", nullable = true, updatable = false)
    private Instant effectiveTo;

    @Column(name = "F_04", nullable = false, updatable = false)
    private Long targetId;

    @Column(name = "F_05", nullable = true, updatable = false)
    private Long topologyRevisionId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_06", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_40_01_09_FK_01"))
    private TelemetryPoint telemetryPoint;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_07", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_40_01_09_FK_02"))
    private DataSource dataSource;

    public TelemetryPointBinding(String targetTypeCode, Instant effectiveFrom, Instant effectiveTo, Long targetId, Long topologyRevisionId, TelemetryPoint telemetryPoint, DataSource dataSource) {
        if (targetTypeCode != null) {
            targetTypeCode = targetTypeCode.strip().toUpperCase(Locale.ROOT);
        }
        if (targetTypeCode == null || (targetTypeCode.isBlank() || targetTypeCode.length() > 64)) {
            throw new IllegalArgumentException("Invalid targetTypeCode");
        }
        if (targetTypeCode != null && !targetTypeCode.matches("[A-Z][A-Z0-9_.-]{0,63}")) {
            throw new IllegalArgumentException("Invalid stable targetTypeCode");
        }
        if (effectiveFrom == null) {
            throw new IllegalArgumentException("effectiveFrom is required");
        }
        if (targetId == null || targetId <= 0) {
            throw new IllegalArgumentException("Invalid targetId");
        }
        if (topologyRevisionId != null && topologyRevisionId <= 0) {
            throw new IllegalArgumentException("Invalid topologyRevisionId");
        }
        if (telemetryPoint == null) {
            throw new IllegalArgumentException("telemetryPoint is required");
        }
        if (dataSource == null) {
            throw new IllegalArgumentException("dataSource is required");
        }
        if (effectiveFrom != null && effectiveTo != null && effectiveFrom.compareTo(effectiveTo) >= 0) {
            throw new IllegalArgumentException("Invalid order: effectiveFrom / effectiveTo");
        }
        this.targetTypeCode = targetTypeCode;
        this.effectiveFrom = effectiveFrom;
        this.effectiveTo = effectiveTo;
        this.targetId = targetId;
        this.topologyRevisionId = topologyRevisionId;
        this.telemetryPoint = telemetryPoint;
        this.dataSource = dataSource;
    }
}
