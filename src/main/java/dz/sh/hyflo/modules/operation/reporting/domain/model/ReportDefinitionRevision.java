/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : ReportDefinitionRevision
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Class
 * @Layer       : Model
 * @Module      : Modules / Operation / Reporting
 * @Package     : dz.sh.hyflo.modules.operation.reporting.domain.model
 *
 * @Description : Persists owner-controlled ReportDefinitionRevision business data.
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
@Table(name = "T_40_06_03", uniqueConstraints = {@UniqueConstraint(name = "T_40_06_03_UK_01", columnNames = {"F_10", "F_01"})})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ReportDefinitionRevision {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "F_00")
    private Long id;

    @Column(name = "F_01", nullable = false, updatable = false)
    private int revisionNumber;

    @Size(max = 64)
    @NotBlank
    @Column(name = "F_02", nullable = false, updatable = false, length = 64)
    private String contentHash;

    @Column(name = "F_03", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "F_04", nullable = true, updatable = false)
    private Instant activatedAt;

    @Column(name = "F_05", nullable = true, updatable = false)
    private Instant retiredAt;

    @Column(name = "F_06", nullable = false, updatable = false)
    private boolean requiresApproval;

    @Column(name = "F_07", nullable = false, updatable = false)
    private boolean restricted;

    @Column(name = "F_08", nullable = false, updatable = false)
    private Long templateFileId;

    @Column(name = "F_09", nullable = false, updatable = false)
    private Long createdByActorId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_10", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_40_06_03_FK_01"))
    private ReportDefinition reportDefinition;

    public ReportDefinitionRevision(int revisionNumber, String contentHash, Instant createdAt, Instant activatedAt, Instant retiredAt, boolean requiresApproval, boolean restricted, Long templateFileId, Long createdByActorId, ReportDefinition reportDefinition) {
        if (revisionNumber <= 0) {
            throw new IllegalArgumentException("Invalid revisionNumber");
        }
        if (contentHash == null || (contentHash.isBlank() || contentHash.length() > 64)) {
            throw new IllegalArgumentException("Invalid contentHash");
        }
        if (!contentHash.matches("[0-9a-f]{64}")) {
            throw new IllegalArgumentException("Expected lowercase SHA-256 hash");
        }
        if (createdAt == null) {
            throw new IllegalArgumentException("createdAt is required");
        }
        if (templateFileId == null || templateFileId <= 0) {
            throw new IllegalArgumentException("Invalid templateFileId");
        }
        if (createdByActorId == null || createdByActorId <= 0) {
            throw new IllegalArgumentException("Invalid createdByActorId");
        }
        if (reportDefinition == null) {
            throw new IllegalArgumentException("reportDefinition is required");
        }
        if (createdAt != null && activatedAt != null && createdAt.compareTo(activatedAt) > 0) {
            throw new IllegalArgumentException("Invalid order: createdAt / activatedAt");
        }
        if (retiredAt != null && activatedAt == null) {
            throw new IllegalArgumentException("Retirement requires activation");
        }
        if (activatedAt != null && retiredAt != null && activatedAt.compareTo(retiredAt) >= 0) {
            throw new IllegalArgumentException("Invalid order: activatedAt / retiredAt");
        }
        this.revisionNumber = revisionNumber;
        this.contentHash = contentHash;
        this.createdAt = createdAt;
        this.activatedAt = activatedAt;
        this.retiredAt = retiredAt;
        this.requiresApproval = requiresApproval;
        this.restricted = restricted;
        this.templateFileId = templateFileId;
        this.createdByActorId = createdByActorId;
        this.reportDefinition = reportDefinition;
    }
}
