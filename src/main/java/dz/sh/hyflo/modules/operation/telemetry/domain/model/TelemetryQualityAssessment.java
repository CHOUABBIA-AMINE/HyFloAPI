/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : TelemetryQualityAssessment
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Class
 * @Layer       : Model
 * @Module      : Modules / Operation / Telemetry
 * @Package     : dz.sh.hyflo.modules.operation.telemetry.domain.model
 *
 * @Description : Persists owner-controlled TelemetryQualityAssessment business data.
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
@Table(name = "T_40_01_12")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class TelemetryQualityAssessment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "F_00")
    private Long id;

    @Column(name = "F_01", nullable = true, updatable = false)
    private Instant submittedAt;

    @Column(name = "F_02", nullable = false, updatable = false)
    private Instant assessedAt;

    @Size(max = 1000)
    @Column(name = "F_03", nullable = true, updatable = false, length = 1000)
    private String reason;

    @Column(name = "F_04", nullable = false, updatable = false)
    private Long assessedByActorId;

    @Column(name = "F_05", nullable = true, updatable = false)
    private Long assessedByEmployeeId;

    @Column(name = "F_06", nullable = true, updatable = false)
    private Long workflowInstanceId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_07", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_40_01_12_FK_01"))
    private TelemetryReading telemetryReading;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_08", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_40_01_12_FK_02"))
    private ValidationStatus validationStatus;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_09", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_40_01_12_FK_03"))
    private QualityFlag qualityFlag;

    public TelemetryQualityAssessment(Instant submittedAt, Instant assessedAt, String reason, Long assessedByActorId, Long assessedByEmployeeId, Long workflowInstanceId, TelemetryReading telemetryReading, ValidationStatus validationStatus, QualityFlag qualityFlag) {
        if (assessedAt == null) {
            throw new IllegalArgumentException("assessedAt is required");
        }
        if (reason != null && (reason.isBlank() || reason.length() > 1000)) {
            throw new IllegalArgumentException("Invalid reason");
        }
        if (assessedByActorId == null || assessedByActorId <= 0) {
            throw new IllegalArgumentException("Invalid assessedByActorId");
        }
        if (assessedByEmployeeId != null && assessedByEmployeeId <= 0) {
            throw new IllegalArgumentException("Invalid assessedByEmployeeId");
        }
        if (workflowInstanceId != null && workflowInstanceId <= 0) {
            throw new IllegalArgumentException("Invalid workflowInstanceId");
        }
        if (telemetryReading == null) {
            throw new IllegalArgumentException("telemetryReading is required");
        }
        if (validationStatus == null) {
            throw new IllegalArgumentException("validationStatus is required");
        }
        if (qualityFlag == null) {
            throw new IllegalArgumentException("qualityFlag is required");
        }
        if (submittedAt != null && assessedAt != null && submittedAt.compareTo(assessedAt) > 0) {
            throw new IllegalArgumentException("Invalid order: submittedAt / assessedAt");
        }
        if (assessedAt.compareTo(telemetryReading.getReceivedAt()) < 0 || submittedAt != null && submittedAt.compareTo(telemetryReading.getReceivedAt()) < 0) {
            throw new IllegalArgumentException("Assessment predates reading receipt");
        }
        this.submittedAt = submittedAt;
        this.assessedAt = assessedAt;
        this.reason = reason;
        this.assessedByActorId = assessedByActorId;
        this.assessedByEmployeeId = assessedByEmployeeId;
        this.workflowInstanceId = workflowInstanceId;
        this.telemetryReading = telemetryReading;
        this.validationStatus = validationStatus;
        this.qualityFlag = qualityFlag;
    }
}
