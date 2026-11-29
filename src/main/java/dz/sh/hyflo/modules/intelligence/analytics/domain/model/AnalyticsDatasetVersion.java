/**
 *
 * @Project     : HyFloAPI
 * @Product     : Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : AnalyticsDatasetVersion
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Class
 * @Layer       : Model
 * @Module      : Modules / Intelligence / Analytics
 * @Package     : dz.sh.hyflo.modules.intelligence.analytics.domain.model
 *
 * @Description : Persists immutable business data and enforces local invariants.
 */

package dz.sh.hyflo.modules.intelligence.analytics.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.Instant;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "T_60_01_02", uniqueConstraints = {
    @UniqueConstraint(name = "T_60_01_02_UK_01", columnNames = {"F_13", "F_01"})
})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AnalyticsDatasetVersion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "F_00")
    private Long id;

    @Column(name = "F_01", nullable = false, updatable = false)
    private int revisionNumber;

    @Column(name = "F_02", nullable = false, updatable = false, length = 64)
    private String schemaHash;

    @Column(name = "F_03", nullable = false, updatable = false, length = 64)
    private String dataHash;

    @Column(name = "F_04", nullable = false, updatable = false)
    private Instant capturedAt;

    @Column(name = "F_05", nullable = false, updatable = false)
    private Instant windowStart;

    @Column(name = "F_06", nullable = false, updatable = false)
    private Instant windowEnd;

    @Column(name = "F_07", nullable = false, updatable = false)
    private Long rowCount;

    @Column(name = "F_08", nullable = false, updatable = false, length = 1000)
    private String qualitySummary;

    @Column(name = "F_09", nullable = true, updatable = false)
    private Instant publishedAt;

    @Column(name = "F_10", nullable = false, updatable = false)
    private Long dataFileId;

    @Column(name = "F_11", nullable = false, updatable = false)
    private Long createdByActorId;

    @Column(name = "F_12", nullable = true, updatable = false)
    private Long publishedByActorId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_13", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_60_01_02_FK_01"))
    private AnalyticsDataset analyticsDataset;

    public AnalyticsDatasetVersion(int revisionNumber, String schemaHash, String dataHash, Instant capturedAt,
            Instant windowStart, Instant windowEnd, Long rowCount, String qualitySummary, Instant publishedAt,
            Long dataFileId, Long createdByActorId, Long publishedByActorId, AnalyticsDataset analyticsDataset) {
        if (revisionNumber <= 0) {
            throw new IllegalArgumentException("Invalid revisionNumber");
        }
        if (schemaHash == null || !schemaHash.matches("[0-9a-f]{64}")) {
            throw new IllegalArgumentException("Invalid schemaHash");
        }
        if (dataHash == null || !dataHash.matches("[0-9a-f]{64}")) {
            throw new IllegalArgumentException("Invalid dataHash");
        }
        if (capturedAt == null) {
            throw new IllegalArgumentException("capturedAt is required");
        }
        if (windowStart == null) {
            throw new IllegalArgumentException("windowStart is required");
        }
        if (windowEnd == null) {
            throw new IllegalArgumentException("windowEnd is required");
        }
        if (rowCount == null || rowCount < 0) {
            throw new IllegalArgumentException("Invalid rowCount");
        }
        if (qualitySummary == null || qualitySummary.isBlank() || qualitySummary.length() > 1000) {
            throw new IllegalArgumentException("Invalid qualitySummary");
        }
        if (dataFileId == null || dataFileId <= 0) {
            throw new IllegalArgumentException("Invalid dataFileId");
        }
        if (createdByActorId == null || createdByActorId <= 0) {
            throw new IllegalArgumentException("Invalid createdByActorId");
        }
        if (publishedByActorId != null && publishedByActorId <= 0) {
            throw new IllegalArgumentException("Invalid publishedByActorId");
        }
        if (analyticsDataset == null) {
            throw new IllegalArgumentException("analyticsDataset is required");
        }
        if (!windowEnd.isAfter(windowStart) || capturedAt.isBefore(windowEnd)) {
            throw new IllegalArgumentException("Invalid dataset window or capture time");
        }
        if ((publishedAt == null) != (publishedByActorId == null)
                || (publishedAt != null
                && publishedAt.isBefore(capturedAt))) {
            throw new IllegalArgumentException("Dataset publication requires time and actor after capture");
        }

        this.revisionNumber = revisionNumber;
        this.schemaHash = schemaHash;
        this.dataHash = dataHash;
        this.capturedAt = capturedAt;
        this.windowStart = windowStart;
        this.windowEnd = windowEnd;
        this.rowCount = rowCount;
        this.qualitySummary = qualitySummary;
        this.publishedAt = publishedAt;
        this.dataFileId = dataFileId;
        this.createdByActorId = createdByActorId;
        this.publishedByActorId = publishedByActorId;
        this.analyticsDataset = analyticsDataset;
    }
}
