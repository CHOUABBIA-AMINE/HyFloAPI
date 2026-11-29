/**
 *
 * @Project     : HyFloAPI
 * @Product     : Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : SimulationScenarioVersion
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
@Table(name = "T_60_03_04", uniqueConstraints = {
    @UniqueConstraint(name = "T_60_03_04_UK_01", columnNames = {"F_05", "F_01"})
})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class SimulationScenarioVersion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "F_00")
    private Long id;

    @Column(name = "F_01", nullable = false, updatable = false)
    private int revisionNumber;

    @Column(name = "F_02", nullable = false, updatable = false, length = 64)
    private String regime;

    @Column(name = "F_03", nullable = false, updatable = false, length = 1000)
    private String scenarioPurpose;

    @Column(name = "F_04", nullable = false, updatable = false)
    private Instant declaredAt;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_05", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_60_03_04_FK_01"))
    private SimulationScenario simulationScenario;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_06", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_60_03_04_FK_02"))
    private SimulationModelVersion simulationModelVersion;

    public SimulationScenarioVersion(int revisionNumber, String regime, String scenarioPurpose,
            Instant declaredAt, SimulationScenario simulationScenario,
            SimulationModelVersion simulationModelVersion) {
        if (revisionNumber <= 0) {
            throw new IllegalArgumentException("Invalid revisionNumber");
        }
        regime = regime == null ? null : regime.strip().toUpperCase(Locale.ROOT);
        if (regime == null || !regime.matches("[A-Z][A-Z0-9_.-]{0,63}")) {
            throw new IllegalArgumentException("Invalid regime");
        }
        if (scenarioPurpose == null || scenarioPurpose.isBlank() || scenarioPurpose.length() > 1000) {
            throw new IllegalArgumentException("Invalid scenarioPurpose");
        }
        if (declaredAt == null) {
            throw new IllegalArgumentException("declaredAt is required");
        }
        if (simulationScenario == null) {
            throw new IllegalArgumentException("simulationScenario is required");
        }
        if (simulationModelVersion == null) {
            throw new IllegalArgumentException("simulationModelVersion is required");
        }
        if (!Set.of("STEADY", "TRANSIENT").contains(regime)) {
            throw new IllegalArgumentException("Unsupported scenario regime");
        }
        if (declaredAt.isBefore(simulationScenario.getCreatedAt())
                || declaredAt.isBefore(simulationModelVersion.getDeclaredAt())) {
            throw new IllegalArgumentException("Scenario revision predates its scenario or model version");
        }

        this.revisionNumber = revisionNumber;
        this.regime = regime;
        this.scenarioPurpose = scenarioPurpose;
        this.declaredAt = declaredAt;
        this.simulationScenario = simulationScenario;
        this.simulationModelVersion = simulationModelVersion;
    }
}
