/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : ReportRun
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Class
 * @Layer       : Model
 * @Module      : Modules / Operation / Reporting
 * @Package     : dz.sh.hyflo.modules.operation.reporting.domain.model
 *
 * @Description : Persists owner-controlled ReportRun business data.
 */

package dz.sh.hyflo.modules.operation.reporting.domain.model;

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
@Table(name = "T_40_06_07", uniqueConstraints = {@UniqueConstraint(name = "T_40_06_07_UK_01", columnNames = {"F_08", "F_01"})})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ReportRun {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "F_00")
    private Long id;

    @Column(name = "F_01", nullable = false, updatable = false)
    private int runNumber;

    @Column(name = "F_02", nullable = false, updatable = false)
    private Instant queuedAt;

    @Column(name = "F_03", nullable = true, updatable = false)
    private Instant startedAt;

    @Column(name = "F_04", nullable = true, updatable = false)
    private Instant completedAt;

    @Column(name = "F_05", nullable = true, updatable = false)
    private Instant failedAt;

    @Size(max = 1000)
    @Column(name = "F_06", nullable = true, updatable = false, length = 1000)
    private String failureReason;

    @Column(name = "F_07", nullable = true, updatable = false)
    private Long recordCount;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_08", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_40_06_07_FK_01"))
    private ReportRequest reportRequest;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_09", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_40_06_07_FK_02"))
    private ReportStatus reportStatus;

    public ReportRun(int runNumber, Instant queuedAt, Instant startedAt, Instant completedAt, Instant failedAt, String failureReason, Long recordCount, ReportRequest reportRequest, ReportStatus reportStatus) {
        if (runNumber <= 0) {
            throw new IllegalArgumentException("Invalid runNumber");
        }
        if (queuedAt == null) {
            throw new IllegalArgumentException("queuedAt is required");
        }
        if (failureReason != null && (failureReason.isBlank() || failureReason.length() > 1000)) {
            throw new IllegalArgumentException("Invalid failureReason");
        }
        if (recordCount != null && recordCount < 0) {
            throw new IllegalArgumentException("Invalid recordCount");
        }
        if (reportRequest == null) {
            throw new IllegalArgumentException("reportRequest is required");
        }
        if (reportStatus == null) {
            throw new IllegalArgumentException("reportStatus is required");
        }
        if (!"RUN".equals(reportStatus.getScopeCode())) {
            throw new IllegalArgumentException("Incorrect status scope");
        }
        if (queuedAt.compareTo(reportRequest.getRequestedAt()) < 0) {
            throw new IllegalArgumentException("Run predates request");
        }
        if (queuedAt != null && startedAt != null && queuedAt.compareTo(startedAt) > 0) {
            throw new IllegalArgumentException("Invalid order: queuedAt / startedAt");
        }
        if (queuedAt != null && failedAt != null && queuedAt.compareTo(failedAt) > 0) {
            throw new IllegalArgumentException("Invalid order: queuedAt / failedAt");
        }
        if (startedAt != null && completedAt != null && startedAt.compareTo(completedAt) > 0) {
            throw new IllegalArgumentException("Invalid order: startedAt / completedAt");
        }
        if (startedAt != null && failedAt != null && startedAt.compareTo(failedAt) > 0) {
            throw new IllegalArgumentException("Invalid order: startedAt / failedAt");
        }
        if (completedAt != null && (startedAt == null || failedAt != null)) {
            throw new IllegalArgumentException("Invalid terminal run outcome");
        }
        if ((failedAt == null) != (failureReason == null)) {
            throw new IllegalArgumentException("Paired evidence required: failedAt / failureReason");
        }
        this.runNumber = runNumber;
        this.queuedAt = queuedAt;
        this.startedAt = startedAt;
        this.completedAt = completedAt;
        this.failedAt = failedAt;
        this.failureReason = failureReason;
        this.recordCount = recordCount;
        this.reportRequest = reportRequest;
        this.reportStatus = reportStatus;
    }
}
