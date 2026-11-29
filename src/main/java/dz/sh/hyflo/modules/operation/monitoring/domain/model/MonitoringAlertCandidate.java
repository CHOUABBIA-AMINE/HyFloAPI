/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : MonitoringAlertCandidate
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Class
 * @Layer       : Model
 * @Module      : Modules / Operation / Monitoring
 * @Package     : dz.sh.hyflo.modules.operation.monitoring.domain.model
 *
 * @Description : Persists owner-controlled MonitoringAlertCandidate business data.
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
@Table(name = "T_40_02_08", uniqueConstraints = {@UniqueConstraint(name = "T_40_02_08_UK_01", columnNames = {"F_01"})})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class MonitoringAlertCandidate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "F_00")
    private Long id;

    @Size(max = 64)
    @NotBlank
    @Column(name = "F_01", nullable = false, updatable = false, length = 64)
    private String candidateCode;

    @Column(name = "F_02", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "F_03", nullable = true, updatable = false)
    private Instant expiresAt;

    @Size(max = 1000)
    @NotBlank
    @Column(name = "F_04", nullable = false, updatable = false, length = 1000)
    private String summary;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_05", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_40_02_08_FK_01"))
    private MonitoringEvaluation monitoringEvaluation;

    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "F_06", referencedColumnName = "F_00", nullable = true, updatable = false, foreignKey = @ForeignKey(name = "T_40_02_08_FK_02"))
    private PlanActualDeviation planActualDeviation;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_07", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_40_02_08_FK_03"))
    private MonitoringSeverity monitoringSeverity;

    public MonitoringAlertCandidate(String candidateCode, Instant createdAt, Instant expiresAt, String summary, MonitoringEvaluation monitoringEvaluation, PlanActualDeviation planActualDeviation, MonitoringSeverity monitoringSeverity) {
        if (candidateCode != null) {
            candidateCode = candidateCode.strip().toUpperCase(Locale.ROOT);
        }
        if (candidateCode == null || (candidateCode.isBlank() || candidateCode.length() > 64)) {
            throw new IllegalArgumentException("Invalid candidateCode");
        }
        if (candidateCode != null && !candidateCode.matches("[A-Z][A-Z0-9_.-]{0,63}")) {
            throw new IllegalArgumentException("Invalid stable candidateCode");
        }
        if (createdAt == null) {
            throw new IllegalArgumentException("createdAt is required");
        }
        if (summary == null || (summary.isBlank() || summary.length() > 1000)) {
            throw new IllegalArgumentException("Invalid summary");
        }
        if (monitoringEvaluation == null) {
            throw new IllegalArgumentException("monitoringEvaluation is required");
        }
        if (monitoringSeverity == null) {
            throw new IllegalArgumentException("monitoringSeverity is required");
        }
        if (createdAt != null && expiresAt != null && createdAt.compareTo(expiresAt) >= 0) {
            throw new IllegalArgumentException("Invalid order: createdAt / expiresAt");
        }
        if (planActualDeviation != null && !(monitoringEvaluation == planActualDeviation.getMonitoringEvaluation() || (monitoringEvaluation != null && planActualDeviation.getMonitoringEvaluation() != null && monitoringEvaluation.getId() != null && monitoringEvaluation.getId().equals(planActualDeviation.getMonitoringEvaluation().getId())))) {
            throw new IllegalArgumentException("Candidate deviation belongs to different evaluation");
        }
        if (createdAt.compareTo(monitoringEvaluation.getEvaluatedAt()) < 0) {
            throw new IllegalArgumentException("Candidate predates evaluation");
        }
        this.candidateCode = candidateCode;
        this.createdAt = createdAt;
        this.expiresAt = expiresAt;
        this.summary = summary;
        this.monitoringEvaluation = monitoringEvaluation;
        this.planActualDeviation = planActualDeviation;
        this.monitoringSeverity = monitoringSeverity;
    }
}
