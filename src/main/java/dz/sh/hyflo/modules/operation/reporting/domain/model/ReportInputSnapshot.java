/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : ReportInputSnapshot
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Class
 * @Layer       : Model
 * @Module      : Modules / Operation / Reporting
 * @Package     : dz.sh.hyflo.modules.operation.reporting.domain.model
 *
 * @Description : Persists owner-controlled ReportInputSnapshot business data.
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
@Table(name = "T_40_06_08")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ReportInputSnapshot {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "F_00")
    private Long id;

    @Size(max = 160)
    @NotBlank
    @Column(name = "F_01", nullable = false, updatable = false, length = 160)
    private String sourceModule;

    @Size(max = 64)
    @NotBlank
    @Column(name = "F_02", nullable = false, updatable = false, length = 64)
    private String sourceTypeCode;

    @Size(max = 160)
    @Column(name = "F_03", nullable = true, updatable = false, length = 160)
    private String sourceRevision;

    @Size(max = 64)
    @NotBlank
    @Column(name = "F_04", nullable = false, updatable = false, length = 64)
    private String contentHash;

    @Column(name = "F_05", nullable = false, updatable = false)
    private Instant capturedAt;

    @Column(name = "F_06", nullable = false, updatable = false)
    private Long sourceId;

    @Column(name = "F_07", nullable = true, updatable = false)
    private Long evidenceFileId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_08", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_40_06_08_FK_01"))
    private ReportRun reportRun;

    public ReportInputSnapshot(String sourceModule, String sourceTypeCode, String sourceRevision, String contentHash, Instant capturedAt, Long sourceId, Long evidenceFileId, ReportRun reportRun) {
        if (sourceModule == null || (sourceModule.isBlank() || sourceModule.length() > 160)) {
            throw new IllegalArgumentException("Invalid sourceModule");
        }
        if (sourceTypeCode != null) {
            sourceTypeCode = sourceTypeCode.strip().toUpperCase(Locale.ROOT);
        }
        if (sourceTypeCode == null || (sourceTypeCode.isBlank() || sourceTypeCode.length() > 64)) {
            throw new IllegalArgumentException("Invalid sourceTypeCode");
        }
        if (sourceTypeCode != null && !sourceTypeCode.matches("[A-Z][A-Z0-9_.-]{0,63}")) {
            throw new IllegalArgumentException("Invalid stable sourceTypeCode");
        }
        if (sourceRevision != null && (sourceRevision.isBlank() || sourceRevision.length() > 160)) {
            throw new IllegalArgumentException("Invalid sourceRevision");
        }
        if (contentHash == null || (contentHash.isBlank() || contentHash.length() > 64)) {
            throw new IllegalArgumentException("Invalid contentHash");
        }
        if (!contentHash.matches("[0-9a-f]{64}")) {
            throw new IllegalArgumentException("Expected lowercase SHA-256 hash");
        }
        if (capturedAt == null) {
            throw new IllegalArgumentException("capturedAt is required");
        }
        if (sourceId == null || sourceId <= 0) {
            throw new IllegalArgumentException("Invalid sourceId");
        }
        if (evidenceFileId != null && evidenceFileId <= 0) {
            throw new IllegalArgumentException("Invalid evidenceFileId");
        }
        if (reportRun == null) {
            throw new IllegalArgumentException("reportRun is required");
        }
        if (capturedAt.compareTo(reportRun.getQueuedAt()) < 0 || reportRun.getCompletedAt() != null && capturedAt.compareTo(reportRun.getCompletedAt()) > 0 || reportRun.getFailedAt() != null && capturedAt.compareTo(reportRun.getFailedAt()) > 0) {
            throw new IllegalArgumentException("Capture outside run");
        }
        this.sourceModule = sourceModule;
        this.sourceTypeCode = sourceTypeCode;
        this.sourceRevision = sourceRevision;
        this.contentHash = contentHash;
        this.capturedAt = capturedAt;
        this.sourceId = sourceId;
        this.evidenceFileId = evidenceFileId;
        this.reportRun = reportRun;
    }
}
