/**
 *
 * @Project     : HyFloAPI
 * @Product     : Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : SimulationInputSnapshot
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
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "T_60_03_07", uniqueConstraints = {
    @UniqueConstraint(name = "T_60_03_07_UK_01", columnNames = {"F_01"})
})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class SimulationInputSnapshot {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "F_00")
    private Long id;

    @Column(name = "F_01", nullable = false, updatable = false, length = 64)
    private String snapshotNumber;

    @Column(name = "F_02", nullable = false, updatable = false, length = 64)
    private String manifestHash;

    @Column(name = "F_03", nullable = false, updatable = false)
    private Instant capturedAt;

    @Column(name = "F_04", nullable = false, updatable = false)
    private Long manifestFileId;

    @Column(name = "F_05", nullable = false, updatable = false)
    private Long capturedByActorId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_06", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_60_03_07_FK_01"))
    private SimulationScenarioVersion simulationScenarioVersion;

    public SimulationInputSnapshot(String snapshotNumber, String manifestHash, Instant capturedAt,
            Long manifestFileId, Long capturedByActorId, SimulationScenarioVersion simulationScenarioVersion) {
        snapshotNumber = snapshotNumber == null ? null : snapshotNumber.strip().toUpperCase(Locale.ROOT);
        if (snapshotNumber == null || !snapshotNumber.matches("[A-Z][A-Z0-9_.-]{0,63}")) {
            throw new IllegalArgumentException("Invalid snapshotNumber");
        }
        if (manifestHash == null || !manifestHash.matches("[0-9a-f]{64}")) {
            throw new IllegalArgumentException("Invalid manifestHash");
        }
        if (capturedAt == null) {
            throw new IllegalArgumentException("capturedAt is required");
        }
        if (manifestFileId == null || manifestFileId <= 0) {
            throw new IllegalArgumentException("Invalid manifestFileId");
        }
        if (capturedByActorId == null || capturedByActorId <= 0) {
            throw new IllegalArgumentException("Invalid capturedByActorId");
        }
        if (simulationScenarioVersion == null) {
            throw new IllegalArgumentException("simulationScenarioVersion is required");
        }
        if (capturedAt.isBefore(simulationScenarioVersion.getDeclaredAt())) {
            throw new IllegalArgumentException("Input snapshot predates the scenario revision");
        }

        this.snapshotNumber = snapshotNumber;
        this.manifestHash = manifestHash;
        this.capturedAt = capturedAt;
        this.manifestFileId = manifestFileId;
        this.capturedByActorId = capturedByActorId;
        this.simulationScenarioVersion = simulationScenarioVersion;
    }
}
