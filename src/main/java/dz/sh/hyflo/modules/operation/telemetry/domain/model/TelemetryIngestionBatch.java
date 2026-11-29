/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : TelemetryIngestionBatch
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Class
 * @Layer       : Model
 * @Module      : Modules / Operation / Telemetry
 * @Package     : dz.sh.hyflo.modules.operation.telemetry.domain.model
 *
 * @Description : Persists owner-controlled TelemetryIngestionBatch business data.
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
@Table(name = "T_40_01_10", uniqueConstraints = {@UniqueConstraint(name = "T_40_01_10_UK_01", columnNames = {"F_10", "F_01"})})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class TelemetryIngestionBatch {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "F_00")
    private Long id;

    @Size(max = 160)
    @NotBlank
    @Column(name = "F_01", nullable = false, updatable = false, length = 160)
    private String correlationId;

    @Column(name = "F_02", nullable = false, updatable = false)
    private Instant startedAt;

    @Column(name = "F_03", nullable = true, updatable = false)
    private Instant completedAt;

    @Column(name = "F_04", nullable = false, updatable = false)
    private int receivedCount;

    @Column(name = "F_05", nullable = false, updatable = false)
    private int acceptedCount;

    @Column(name = "F_06", nullable = false, updatable = false)
    private int rejectedCount;

    @Column(name = "F_07", nullable = false, updatable = false)
    private int duplicateCount;

    @Column(name = "F_08", nullable = false, updatable = false)
    private int quarantinedCount;

    @Column(name = "F_09", nullable = true, updatable = false)
    private Long triggeredByActorId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_10", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_40_01_10_FK_01"))
    private DataSource dataSource;

    public TelemetryIngestionBatch(String correlationId, Instant startedAt, Instant completedAt, int receivedCount, int acceptedCount, int rejectedCount, int duplicateCount, int quarantinedCount, Long triggeredByActorId, DataSource dataSource) {
        if (correlationId == null || correlationId.isBlank() || correlationId.length() > 160) {
            throw new IllegalArgumentException("Invalid correlationId");
        }
        if (startedAt == null) {
            throw new IllegalArgumentException("startedAt is required");
        }
        if (receivedCount < 0) {
            throw new IllegalArgumentException("Invalid receivedCount");
        }
        if (acceptedCount < 0) {
            throw new IllegalArgumentException("Invalid acceptedCount");
        }
        if (rejectedCount < 0) {
            throw new IllegalArgumentException("Invalid rejectedCount");
        }
        if (duplicateCount < 0) {
            throw new IllegalArgumentException("Invalid duplicateCount");
        }
        if (quarantinedCount < 0) {
            throw new IllegalArgumentException("Invalid quarantinedCount");
        }
        if (triggeredByActorId != null && triggeredByActorId <= 0) {
            throw new IllegalArgumentException("Invalid triggeredByActorId");
        }
        if (dataSource == null) {
            throw new IllegalArgumentException("dataSource is required");
        }
        if (startedAt != null && completedAt != null && startedAt.compareTo(completedAt) > 0) {
            throw new IllegalArgumentException("Invalid order: startedAt / completedAt");
        }
        if ((long) acceptedCount + rejectedCount + duplicateCount + quarantinedCount > receivedCount || completedAt != null && (long) acceptedCount + rejectedCount + duplicateCount + quarantinedCount != receivedCount) {
            throw new IllegalArgumentException("Inconsistent batch counts");
        }
        this.correlationId = correlationId;
        this.startedAt = startedAt;
        this.completedAt = completedAt;
        this.receivedCount = receivedCount;
        this.acceptedCount = acceptedCount;
        this.rejectedCount = rejectedCount;
        this.duplicateCount = duplicateCount;
        this.quarantinedCount = quarantinedCount;
        this.triggeredByActorId = triggeredByActorId;
        this.dataSource = dataSource;
    }
}
