/**
 *
 * @Project     : HyFloAPI
 * @Product     : Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : SimulationScenarioAssumption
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
@Table(name = "T_60_03_05", uniqueConstraints = {
    @UniqueConstraint(name = "T_60_03_05_UK_01", columnNames = {"F_08", "F_01"}),
    @UniqueConstraint(name = "T_60_03_05_UK_02", columnNames = {"F_08", "F_02"})
})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class SimulationScenarioAssumption {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "F_00")
    private Long id;

    @Column(name = "F_01", nullable = false, updatable = false)
    private int sequence;

    @Column(name = "F_02", nullable = false, updatable = false, length = 64)
    private String assumptionCode;

    @Column(name = "F_03", nullable = false, updatable = false, length = 1000)
    private String statement;

    @Column(name = "F_04", nullable = false, updatable = false, length = 1000)
    private String justification;

    @Column(name = "F_05", nullable = false, updatable = false)
    private Instant recordedAt;

    @Column(name = "F_06", nullable = false, updatable = false)
    private Long recordedByActorId;

    @Column(name = "F_07", nullable = true, updatable = false)
    private Long evidenceFileId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_08", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_60_03_05_FK_01"))
    private SimulationScenarioVersion simulationScenarioVersion;

    public SimulationScenarioAssumption(int sequence, String assumptionCode, String statement,
            String justification, Instant recordedAt, Long recordedByActorId, Long evidenceFileId,
            SimulationScenarioVersion simulationScenarioVersion) {
        if (sequence <= 0) {
            throw new IllegalArgumentException("Invalid sequence");
        }
        assumptionCode = assumptionCode == null ? null : assumptionCode.strip().toUpperCase(Locale.ROOT);
        if (assumptionCode == null || !assumptionCode.matches("[A-Z][A-Z0-9_.-]{0,63}")) {
            throw new IllegalArgumentException("Invalid assumptionCode");
        }
        if (statement == null || statement.isBlank() || statement.length() > 1000) {
            throw new IllegalArgumentException("Invalid statement");
        }
        if (justification == null || justification.isBlank() || justification.length() > 1000) {
            throw new IllegalArgumentException("Invalid justification");
        }
        if (recordedAt == null) {
            throw new IllegalArgumentException("recordedAt is required");
        }
        if (recordedByActorId == null || recordedByActorId <= 0) {
            throw new IllegalArgumentException("Invalid recordedByActorId");
        }
        if (evidenceFileId != null && evidenceFileId <= 0) {
            throw new IllegalArgumentException("Invalid evidenceFileId");
        }
        if (simulationScenarioVersion == null) {
            throw new IllegalArgumentException("simulationScenarioVersion is required");
        }
        if (recordedAt.isBefore(simulationScenarioVersion.getDeclaredAt())) {
            throw new IllegalArgumentException("Assumption predates the scenario version");
        }

        this.sequence = sequence;
        this.assumptionCode = assumptionCode;
        this.statement = statement;
        this.justification = justification;
        this.recordedAt = recordedAt;
        this.recordedByActorId = recordedByActorId;
        this.evidenceFileId = evidenceFileId;
        this.simulationScenarioVersion = simulationScenarioVersion;
    }
}
