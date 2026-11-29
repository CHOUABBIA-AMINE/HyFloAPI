/**
 *
 * @Project     : HyFloAPI
 * @Product     : Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : SimulationInputReference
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
import java.util.Locale;
import java.util.Set;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "T_60_03_08", uniqueConstraints = {
    @UniqueConstraint(name = "T_60_03_08_UK_01", columnNames = {"F_07", "F_01"}),
    @UniqueConstraint(name = "T_60_03_08_UK_02", columnNames = {"F_07", "F_02", "F_05", "F_03"})
})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class SimulationInputReference {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "F_00")
    private Long id;

    @Column(name = "F_01", nullable = false, updatable = false)
    private int sequence;

    @Column(name = "F_02", nullable = false, updatable = false, length = 64)
    private String sourceKind;

    @Column(name = "F_03", nullable = false, updatable = false, length = 160, columnDefinition = "varchar(160) character set utf8mb4 collate utf8mb4_0900_bin")
    private String sourceRevisionKey;

    @Column(name = "F_04", nullable = false, updatable = false, length = 64)
    private String evidenceHash;

    @Column(name = "F_05", nullable = false, updatable = false)
    private Long sourceRecordId;

    @Column(name = "F_06", nullable = false, updatable = false)
    private Long evidenceFileId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_07", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_60_03_08_FK_01"))
    private SimulationInputSnapshot simulationInputSnapshot;

    public SimulationInputReference(int sequence, String sourceKind, String sourceRevisionKey,
            String evidenceHash, Long sourceRecordId, Long evidenceFileId,
            SimulationInputSnapshot simulationInputSnapshot) {
        if (sequence <= 0) {
            throw new IllegalArgumentException("Invalid sequence");
        }
        sourceKind = sourceKind == null ? null : sourceKind.strip().toUpperCase(Locale.ROOT);
        if (sourceKind == null || !sourceKind.matches("[A-Z][A-Z0-9_.-]{0,63}")) {
            throw new IllegalArgumentException("Invalid sourceKind");
        }
        if (sourceRevisionKey == null || sourceRevisionKey.isBlank() || sourceRevisionKey.length() > 160) {
            throw new IllegalArgumentException("Invalid sourceRevisionKey");
        }
        if (evidenceHash == null || !evidenceHash.matches("[0-9a-f]{64}")) {
            throw new IllegalArgumentException("Invalid evidenceHash");
        }
        if (sourceRecordId == null || sourceRecordId <= 0) {
            throw new IllegalArgumentException("Invalid sourceRecordId");
        }
        if (evidenceFileId == null || evidenceFileId <= 0) {
            throw new IllegalArgumentException("Invalid evidenceFileId");
        }
        if (simulationInputSnapshot == null) {
            throw new IllegalArgumentException("simulationInputSnapshot is required");
        }
        if (!Set.of("TOPOLOGY_REVISION", "TRUSTED_TELEMETRY", "PLAN_REVISION", "INTEGRITY_ASSESSMENT", "DOCUMENT_VERSION").contains(sourceKind)) {
            throw new IllegalArgumentException("Unsupported source kind");
        }
        if ("TOPOLOGY_REVISION".equals(sourceKind)
                && !sourceRecordId.equals(simulationInputSnapshot.getSimulationScenarioVersion().getSimulationModelVersion().getTopologyRevisionId())) {
            throw new IllegalArgumentException("Snapshot topology source must match the scenario model revision");
        }

        this.sequence = sequence;
        this.sourceKind = sourceKind;
        this.sourceRevisionKey = sourceRevisionKey;
        this.evidenceHash = evidenceHash;
        this.sourceRecordId = sourceRecordId;
        this.evidenceFileId = evidenceFileId;
        this.simulationInputSnapshot = simulationInputSnapshot;
    }
}
