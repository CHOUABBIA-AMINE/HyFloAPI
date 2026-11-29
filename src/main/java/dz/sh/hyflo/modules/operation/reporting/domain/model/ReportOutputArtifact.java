/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : ReportOutputArtifact
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Class
 * @Layer       : Model
 * @Module      : Modules / Operation / Reporting
 * @Package     : dz.sh.hyflo.modules.operation.reporting.domain.model
 *
 * @Description : Persists owner-controlled ReportOutputArtifact business data.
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
@Table(name = "T_40_06_09")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ReportOutputArtifact {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "F_00")
    private Long id;

    @Size(max = 64)
    @NotBlank
    @Column(name = "F_01", nullable = false, updatable = false, length = 64)
    private String formatCode;

    @Size(max = 160)
    @NotBlank
    @Column(name = "F_02", nullable = false, updatable = false, length = 160)
    private String exportFileName;

    @Size(max = 64)
    @NotBlank
    @Column(name = "F_03", nullable = false, updatable = false, length = 64)
    private String contentHash;

    @Column(name = "F_04", nullable = false, updatable = false)
    private Instant generatedAt;

    @Column(name = "F_05", nullable = true, updatable = false)
    private Instant expiresAt;

    @Column(name = "F_06", nullable = false, updatable = false)
    private Long fileId;

    @Column(name = "F_07", nullable = true, updatable = false)
    private Long documentVersionId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_08", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_40_06_09_FK_01"))
    private ReportRun reportRun;

    public ReportOutputArtifact(String formatCode, String exportFileName, String contentHash, Instant generatedAt, Instant expiresAt, Long fileId, Long documentVersionId, ReportRun reportRun) {
        if (formatCode != null) {
            formatCode = formatCode.strip().toUpperCase(Locale.ROOT);
        }
        if (formatCode == null || (formatCode.isBlank() || formatCode.length() > 64)) {
            throw new IllegalArgumentException("Invalid formatCode");
        }
        if (formatCode != null && !formatCode.matches("[A-Z][A-Z0-9_.-]{0,63}")) {
            throw new IllegalArgumentException("Invalid stable formatCode");
        }
        if (exportFileName == null || (exportFileName.isBlank() || exportFileName.length() > 160)) {
            throw new IllegalArgumentException("Invalid exportFileName");
        }
        if (contentHash == null || (contentHash.isBlank() || contentHash.length() > 64)) {
            throw new IllegalArgumentException("Invalid contentHash");
        }
        if (!contentHash.matches("[0-9a-f]{64}")) {
            throw new IllegalArgumentException("Expected lowercase SHA-256 hash");
        }
        if (generatedAt == null) {
            throw new IllegalArgumentException("generatedAt is required");
        }
        if (fileId == null || fileId <= 0) {
            throw new IllegalArgumentException("Invalid fileId");
        }
        if (documentVersionId != null && documentVersionId <= 0) {
            throw new IllegalArgumentException("Invalid documentVersionId");
        }
        if (reportRun == null) {
            throw new IllegalArgumentException("reportRun is required");
        }
        if (reportRun.getStartedAt() == null || generatedAt.compareTo(reportRun.getStartedAt()) < 0 || reportRun.getCompletedAt() != null && generatedAt.compareTo(reportRun.getCompletedAt()) > 0 || reportRun.getFailedAt() != null && generatedAt.compareTo(reportRun.getFailedAt()) > 0) {
            throw new IllegalArgumentException("Generation outside run");
        }
        if (generatedAt != null && expiresAt != null && generatedAt.compareTo(expiresAt) >= 0) {
            throw new IllegalArgumentException("Invalid order: generatedAt / expiresAt");
        }
        this.formatCode = formatCode;
        this.exportFileName = exportFileName;
        this.contentHash = contentHash;
        this.generatedAt = generatedAt;
        this.expiresAt = expiresAt;
        this.fileId = fileId;
        this.documentVersionId = documentVersionId;
        this.reportRun = reportRun;
    }

    /** Compatibility accessor for the report export name. */
    public String getFileName() {
        return getExportFileName();
    }
}
