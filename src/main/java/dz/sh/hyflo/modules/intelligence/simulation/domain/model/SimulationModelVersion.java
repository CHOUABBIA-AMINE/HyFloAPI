/**
 *
 * @Project     : HyFloAPI
 * @Product     : Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : SimulationModelVersion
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
@Table(name = "T_60_03_02", uniqueConstraints = {
    @UniqueConstraint(name = "T_60_03_02_UK_01", columnNames = {"F_07", "F_01"})
})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class SimulationModelVersion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "F_00")
    private Long id;

    @Column(name = "F_01", nullable = false, updatable = false)
    private int revisionNumber;

    @Column(name = "F_02", nullable = false, updatable = false, length = 64)
    private String specificationHash;

    @Column(name = "F_03", nullable = false, updatable = false)
    private Instant declaredAt;

    @Column(name = "F_04", nullable = false, updatable = false)
    private Long topologyRevisionId;

    @Column(name = "F_05", nullable = false, updatable = false)
    private Long specificationFileId;

    @Column(name = "F_06", nullable = false, updatable = false)
    private Long declaredByActorId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_07", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_60_03_02_FK_01"))
    private SimulationModel simulationModel;

    public SimulationModelVersion(int revisionNumber, String specificationHash, Instant declaredAt,
            Long topologyRevisionId, Long specificationFileId, Long declaredByActorId,
            SimulationModel simulationModel) {
        if (revisionNumber <= 0) {
            throw new IllegalArgumentException("Invalid revisionNumber");
        }
        if (specificationHash == null || !specificationHash.matches("[0-9a-f]{64}")) {
            throw new IllegalArgumentException("Invalid specificationHash");
        }
        if (declaredAt == null) {
            throw new IllegalArgumentException("declaredAt is required");
        }
        if (topologyRevisionId == null || topologyRevisionId <= 0) {
            throw new IllegalArgumentException("Invalid topologyRevisionId");
        }
        if (specificationFileId == null || specificationFileId <= 0) {
            throw new IllegalArgumentException("Invalid specificationFileId");
        }
        if (declaredByActorId == null || declaredByActorId <= 0) {
            throw new IllegalArgumentException("Invalid declaredByActorId");
        }
        if (simulationModel == null) {
            throw new IllegalArgumentException("simulationModel is required");
        }
        if (declaredAt.isBefore(simulationModel.getCreatedAt())) {
            throw new IllegalArgumentException("Model revision predates the model");
        }

        this.revisionNumber = revisionNumber;
        this.specificationHash = specificationHash;
        this.declaredAt = declaredAt;
        this.topologyRevisionId = topologyRevisionId;
        this.specificationFileId = specificationFileId;
        this.declaredByActorId = declaredByActorId;
        this.simulationModel = simulationModel;
    }
}
