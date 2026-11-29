/**
 *
 * @Project     : HyFloAPI
 * @Product     : Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : SimulationRun
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Class
 * @Layer       : Model
 * @Module      : Modules / Intelligence / Simulation
 * @Package     : dz.sh.hyflo.modules.intelligence.simulation.domain.model
 *
 * @Description : Persists immutable business data and enforces local invariants.
 */

package dz.sh.hyflo.modules.intelligence.simulation.domain.model;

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
@Table(name = "T_60_03_09", uniqueConstraints = {
    @UniqueConstraint(name = "T_60_03_09_UK_01", columnNames = {"F_01"})
})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class SimulationRun {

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

    @Column(name = "F_08", nullable = true, updatable = false, length = 64)
    private String engineCode;

    @Column(name = "F_09", nullable = true, updatable = false, length = 160)
    private String engineVersion;

    @Column(name = "F_10", nullable = false, updatable = false)
    private Long requestedByActorId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_11", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_60_03_09_FK_01"))
    private SimulationInputSnapshot simulationInputSnapshot;

    public SimulationRun(String runNumber, String lifecycleState, Instant requestedAt, Instant startedAt,
            Instant endedAt, String failureReason, String correlationId, String engineCode, String engineVersion,
            Long requestedByActorId, SimulationInputSnapshot simulationInputSnapshot) {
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
        engineCode = engineCode == null ? null : engineCode.strip().toUpperCase(Locale.ROOT);
        if (engineCode != null && (!engineCode.matches("[A-Z][A-Z0-9_.-]{0,63}"))) {
            throw new IllegalArgumentException("Invalid engineCode");
        }
        if (engineVersion != null && (engineVersion.isBlank() || engineVersion.length() > 160)) {
            throw new IllegalArgumentException("Invalid engineVersion");
        }
        if (requestedByActorId == null || requestedByActorId <= 0) {
            throw new IllegalArgumentException("Invalid requestedByActorId");
        }
        if (simulationInputSnapshot == null) {
            throw new IllegalArgumentException("simulationInputSnapshot is required");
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
        if ((engineCode == null) != (engineVersion == null)
                || (Set.of("RUNNING", "SUCCEEDED", "FAILED").contains(lifecycleState)
                && engineCode == null)) {
            throw new IllegalArgumentException("Execution requires engine code and version");
        }
        if (requestedAt.isBefore(simulationInputSnapshot.getCapturedAt())) {
            throw new IllegalArgumentException("Run request predates its input snapshot");
        }

        this.runNumber = runNumber;
        this.lifecycleState = lifecycleState;
        this.requestedAt = requestedAt;
        this.startedAt = startedAt;
        this.endedAt = endedAt;
        this.failureReason = failureReason;
        this.correlationId = correlationId;
        this.engineCode = engineCode;
        this.engineVersion = engineVersion;
        this.requestedByActorId = requestedByActorId;
        this.simulationInputSnapshot = simulationInputSnapshot;
    }
}
