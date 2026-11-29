/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : ReportRequest
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Class
 * @Layer       : Model
 * @Module      : Modules / Operation / Reporting
 * @Package     : dz.sh.hyflo.modules.operation.reporting.domain.model
 *
 * @Description : Persists owner-controlled ReportRequest business data.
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
@Table(name = "T_40_06_05", uniqueConstraints = {@UniqueConstraint(name = "T_40_06_05_UK_01", columnNames = {"F_02"})})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ReportRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "F_00")
    private Long id;

    @Size(max = 1000)
    @NotBlank
    @Column(name = "F_01", nullable = false, updatable = false, length = 1000)
    private String purpose;

    @Size(max = 160)
    @NotBlank
    @Column(name = "F_02", nullable = false, updatable = false, length = 160)
    private String correlationId;

    @Column(name = "F_03", nullable = false, updatable = false)
    private Instant requestedAt;

    @Column(name = "F_04", nullable = false, updatable = false)
    private Long requestedByActorId;

    @Column(name = "F_05", nullable = false, updatable = false)
    private Long organizationUnitId;

    @Column(name = "F_06", nullable = true, updatable = false)
    private Long workflowInstanceId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_07", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_40_06_05_FK_01"))
    private ReportDefinitionRevision reportDefinitionRevision;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_08", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_40_06_05_FK_02"))
    private ReportStatus reportStatus;

    public ReportRequest(String purpose, String correlationId, Instant requestedAt, Long requestedByActorId, Long organizationUnitId, Long workflowInstanceId, ReportDefinitionRevision reportDefinitionRevision, ReportStatus reportStatus) {
        if (purpose == null || (purpose.isBlank() || purpose.length() > 1000)) {
            throw new IllegalArgumentException("Invalid purpose");
        }
        if (correlationId == null || correlationId.isBlank() || correlationId.length() > 160) {
            throw new IllegalArgumentException("Invalid correlationId");
        }
        if (requestedAt == null) {
            throw new IllegalArgumentException("requestedAt is required");
        }
        if (requestedByActorId == null || requestedByActorId <= 0) {
            throw new IllegalArgumentException("Invalid requestedByActorId");
        }
        if (organizationUnitId == null || organizationUnitId <= 0) {
            throw new IllegalArgumentException("Invalid organizationUnitId");
        }
        if (workflowInstanceId != null && workflowInstanceId <= 0) {
            throw new IllegalArgumentException("Invalid workflowInstanceId");
        }
        if (reportDefinitionRevision == null) {
            throw new IllegalArgumentException("reportDefinitionRevision is required");
        }
        if (reportStatus == null) {
            throw new IllegalArgumentException("reportStatus is required");
        }
        if (!"REQUEST".equals(reportStatus.getScopeCode())) {
            throw new IllegalArgumentException("Incorrect status scope");
        }
        if (requestedAt.compareTo(reportDefinitionRevision.getCreatedAt()) < 0) {
            throw new IllegalArgumentException("Request predates revision");
        }
        this.purpose = purpose;
        this.correlationId = correlationId;
        this.requestedAt = requestedAt;
        this.requestedByActorId = requestedByActorId;
        this.organizationUnitId = organizationUnitId;
        this.workflowInstanceId = workflowInstanceId;
        this.reportDefinitionRevision = reportDefinitionRevision;
        this.reportStatus = reportStatus;
    }
}
