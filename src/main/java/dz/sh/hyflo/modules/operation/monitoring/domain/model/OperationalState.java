/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : OperationalState
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Class
 * @Layer       : Model
 * @Module      : Modules / Operation / Monitoring
 * @Package     : dz.sh.hyflo.modules.operation.monitoring.domain.model
 *
 * @Description : Persists owner-controlled OperationalState business data.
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
@Table(name = "T_40_02_07")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class OperationalState {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "F_00")
    private Long id;

    @Column(name = "F_01", nullable = false, updatable = false)
    private Instant stateAt;

    @Size(max = 64)
    @NotBlank
    @Column(name = "F_02", nullable = false, updatable = false, length = 64)
    private String targetTypeCode;

    @Column(name = "F_03", nullable = false, updatable = false)
    private Long targetId;

    @Column(name = "F_04", nullable = true, updatable = false)
    private Long telemetryPointId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_05", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_40_02_07_FK_01"))
    private MonitoringEvaluation monitoringEvaluation;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_06", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_40_02_07_FK_02"))
    private MonitoringOutcome monitoringOutcome;

    public OperationalState(Instant stateAt, String targetTypeCode, Long targetId, Long telemetryPointId, MonitoringEvaluation monitoringEvaluation, MonitoringOutcome monitoringOutcome) {
        if (stateAt == null) {
            throw new IllegalArgumentException("stateAt is required");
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
        if (targetId == null || targetId <= 0) {
            throw new IllegalArgumentException("Invalid targetId");
        }
        if (telemetryPointId != null && telemetryPointId <= 0) {
            throw new IllegalArgumentException("Invalid telemetryPointId");
        }
        if (monitoringEvaluation == null) {
            throw new IllegalArgumentException("monitoringEvaluation is required");
        }
        if (monitoringOutcome == null) {
            throw new IllegalArgumentException("monitoringOutcome is required");
        }
        if (stateAt.compareTo(monitoringEvaluation.getEvaluatedAt()) < 0) {
            throw new IllegalArgumentException("State predates evaluation");
        }
        this.stateAt = stateAt;
        this.targetTypeCode = targetTypeCode;
        this.targetId = targetId;
        this.telemetryPointId = telemetryPointId;
        this.monitoringEvaluation = monitoringEvaluation;
        this.monitoringOutcome = monitoringOutcome;
    }
}
