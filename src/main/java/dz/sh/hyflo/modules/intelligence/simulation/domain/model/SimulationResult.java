/**
 *
 * @Project     : HyFloAPI
 * @Product     : Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : SimulationResult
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
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "T_60_03_10", uniqueConstraints = {
    @UniqueConstraint(name = "T_60_03_10_UK_01", columnNames = {"F_07"})
})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class SimulationResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "F_00")
    private Long id;

    @Column(name = "F_01", nullable = false, updatable = false, length = 64)
    private String resultHash;

    @Column(name = "F_02", nullable = false, updatable = false, length = 160)
    private String mediaType;

    @Column(name = "F_03", nullable = false, updatable = false)
    private Instant recordedAt;

    @Column(name = "F_04", nullable = true, updatable = false, length = 1000)
    private String limitations;

    @Column(name = "F_05", nullable = false, updatable = false)
    private Long resultFileId;

    @Column(name = "F_06", nullable = false, updatable = false)
    private Long recordedByActorId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_07", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_60_03_10_FK_01"))
    private SimulationRun simulationRun;

    public SimulationResult(String resultHash, String mediaType, Instant recordedAt, String limitations,
            Long resultFileId, Long recordedByActorId, SimulationRun simulationRun) {
        if (resultHash == null || !resultHash.matches("[0-9a-f]{64}")) {
            throw new IllegalArgumentException("Invalid resultHash");
        }
        if (mediaType == null || mediaType.isBlank() || mediaType.length() > 160) {
            throw new IllegalArgumentException("Invalid mediaType");
        }
        if (recordedAt == null) {
            throw new IllegalArgumentException("recordedAt is required");
        }
        if (limitations != null && (limitations.isBlank() || limitations.length() > 1000)) {
            throw new IllegalArgumentException("Invalid limitations");
        }
        if (resultFileId == null || resultFileId <= 0) {
            throw new IllegalArgumentException("Invalid resultFileId");
        }
        if (recordedByActorId == null || recordedByActorId <= 0) {
            throw new IllegalArgumentException("Invalid recordedByActorId");
        }
        if (simulationRun == null) {
            throw new IllegalArgumentException("simulationRun is required");
        }
        if (!"SUCCEEDED".equals(simulationRun.getLifecycleState()) || recordedAt.isBefore(simulationRun.getEndedAt())) {
            throw new IllegalArgumentException("Result requires a successful completed run");
        }

        this.resultHash = resultHash;
        this.mediaType = mediaType;
        this.recordedAt = recordedAt;
        this.limitations = limitations;
        this.resultFileId = resultFileId;
        this.recordedByActorId = recordedByActorId;
        this.simulationRun = simulationRun;
    }
}
