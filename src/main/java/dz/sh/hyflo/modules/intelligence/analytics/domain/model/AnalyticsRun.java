/**
 *
 * @Project     : HyFloAPI
 * @Product     : Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : AnalyticsRun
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
import java.util.Locale;
import java.util.Set;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "T_60_01_06", uniqueConstraints = {
    @UniqueConstraint(name = "T_60_01_06_UK_01", columnNames = {"F_01"})
})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AnalyticsRun {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "F_00")
    private Long id;

    @Column(name = "F_01", nullable = false, updatable = false, length = 64)
    private String runNumber;

    @Column(name = "F_02", nullable = false, updatable = false, length = 64)
    private String lifecycleState;

    @Column(name = "F_03", nullable = false, updatable = false)
    private Instant requestedAt;

    @Column(name = "F_04", nullable = true, updatable = false)
    private Instant startedAt;

    @Column(name = "F_05", nullable = true, updatable = false)
    private Instant endedAt;

    @Column(name = "F_06", nullable = true, updatable = false, length = 1000)
    private String failureReason;

    @Column(name = "F_07", nullable = false, updatable = false, length = 160)
    private String correlationId;

    @Column(name = "F_08", nullable = false, updatable = false)
    private Long requestedByActorId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_09", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_60_01_06_FK_01"))
    private AnalyticsDefinitionVersion analyticsDefinitionVersion;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_10", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_60_01_06_FK_02"))
    private AnalyticsDatasetVersion analyticsDatasetVersion;

    public AnalyticsRun(String runNumber, String lifecycleState, Instant requestedAt, Instant startedAt,
            Instant endedAt, String failureReason, String correlationId, Long requestedByActorId,
            AnalyticsDefinitionVersion analyticsDefinitionVersion,
            AnalyticsDatasetVersion analyticsDatasetVersion) {
        runNumber = runNumber == null ? null : runNumber.strip().toUpperCase(Locale.ROOT);
        if (runNumber == null || !runNumber.matches("[A-Z][A-Z0-9_.-]{0,63}")) {
            throw new IllegalArgumentException("Invalid runNumber");
        }
        lifecycleState = lifecycleState == null ? null : lifecycleState.strip().toUpperCase(Locale.ROOT);
        if (lifecycleState == null || !lifecycleState.matches("[A-Z][A-Z0-9_.-]{0,63}")) {
            throw new IllegalArgumentException("Invalid lifecycleState");
        }
        if (requestedAt == null) {
            throw new IllegalArgumentException("requestedAt is required");
        }
        if (failureReason != null && (failureReason.isBlank() || failureReason.length() > 1000)) {
            throw new IllegalArgumentException("Invalid failureReason");
        }
        if (correlationId == null || correlationId.isBlank() || correlationId.length() > 160) {
            throw new IllegalArgumentException("Invalid correlationId");
        }
        if (requestedByActorId == null || requestedByActorId <= 0) {
            throw new IllegalArgumentException("Invalid requestedByActorId");
        }
        if (analyticsDefinitionVersion == null) {
            throw new IllegalArgumentException("analyticsDefinitionVersion is required");
        }
        if (analyticsDatasetVersion == null) {
            throw new IllegalArgumentException("analyticsDatasetVersion is required");
        }
        if (!Set.of("REQUESTED", "RUNNING", "SUCCEEDED", "FAILED", "CANCELLED").contains(lifecycleState)) {
            throw new IllegalArgumentException("Unsupported run lifecycle state");
        }
        if (switch (lifecycleState) {
            case "REQUESTED" -> startedAt != null || endedAt != null;
            case "RUNNING" -> startedAt == null || endedAt != null;
            case "SUCCEEDED", "FAILED" -> startedAt == null || endedAt == null;
            case "CANCELLED" -> endedAt == null;
            default -> true;
        }) {
            throw new IllegalArgumentException("Run timestamps do not match lifecycle state");
        }
        if ((startedAt != null
                && startedAt.isBefore(requestedAt))
                || (endedAt != null
                && endedAt.isBefore(startedAt == null ? requestedAt : startedAt))) {
            throw new IllegalArgumentException("Run timestamps are out of order");
        }
        if ("FAILED".equals(lifecycleState) != (failureReason != null)) {
            throw new IllegalArgumentException("Failure reason must be supplied only for a failed run");
        }
        if (analyticsDatasetVersion.getPublishedAt() == null
                || analyticsDatasetVersion.getPublishedAt().isAfter(requestedAt)
                || analyticsDefinitionVersion.getCreatedAt().isAfter(requestedAt)) {
            throw new IllegalArgumentException("Run requires dataset and definition versions available at request time");
        }

        this.runNumber = runNumber;
        this.lifecycleState = lifecycleState;
        this.requestedAt = requestedAt;
        this.startedAt = startedAt;
        this.endedAt = endedAt;
        this.failureReason = failureReason;
        this.correlationId = correlationId;
        this.requestedByActorId = requestedByActorId;
        this.analyticsDefinitionVersion = analyticsDefinitionVersion;
        this.analyticsDatasetVersion = analyticsDatasetVersion;
    }
}
