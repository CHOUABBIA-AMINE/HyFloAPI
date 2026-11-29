/**
 *
 * @Project     : HyFloAPI
 * @Product     : Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : SimulationValidationFinding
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
@Table(name = "T_60_03_11", uniqueConstraints = {
    @UniqueConstraint(name = "T_60_03_11_UK_01", columnNames = {"F_10", "F_01"})
})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class SimulationValidationFinding {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "F_00")
    private Long id;

    @Column(name = "F_01", nullable = false, updatable = false)
    private int sequence;

    @Column(name = "F_02", nullable = false, updatable = false, length = 64)
    private String validationMethod;

    @Column(name = "F_03", nullable = false, updatable = false, length = 160)
    private String methodVersion;

    @Column(name = "F_04", nullable = false, updatable = false, length = 64)
    private String outcomeCode;

    @Column(name = "F_05", nullable = false, updatable = false, length = 1000)
    private String explanation;

    @Column(name = "F_06", nullable = false, updatable = false)
    private Instant verifiedAt;

    @Column(name = "F_07", nullable = false, updatable = false, length = 64)
    private String evidenceHash;

    @Column(name = "F_08", nullable = false, updatable = false)
    private Long evidenceFileId;

    @Column(name = "F_09", nullable = false, updatable = false)
    private Long verifiedByActorId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_10", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_60_03_11_FK_01"))
    private SimulationResult simulationResult;

    public SimulationValidationFinding(int sequence, String validationMethod, String methodVersion,
            String outcomeCode, String explanation, Instant verifiedAt, String evidenceHash, Long evidenceFileId,
            Long verifiedByActorId, SimulationResult simulationResult) {
        if (sequence <= 0) {
            throw new IllegalArgumentException("Invalid sequence");
        }
        validationMethod = validationMethod == null ? null : validationMethod.strip().toUpperCase(Locale.ROOT);
        if (validationMethod == null || !validationMethod.matches("[A-Z][A-Z0-9_.-]{0,63}")) {
            throw new IllegalArgumentException("Invalid validationMethod");
        }
        if (methodVersion == null || methodVersion.isBlank() || methodVersion.length() > 160) {
            throw new IllegalArgumentException("Invalid methodVersion");
        }
        outcomeCode = outcomeCode == null ? null : outcomeCode.strip().toUpperCase(Locale.ROOT);
        if (outcomeCode == null || !outcomeCode.matches("[A-Z][A-Z0-9_.-]{0,63}")) {
            throw new IllegalArgumentException("Invalid outcomeCode");
        }
        if (explanation == null || explanation.isBlank() || explanation.length() > 1000) {
            throw new IllegalArgumentException("Invalid explanation");
        }
        if (verifiedAt == null) {
            throw new IllegalArgumentException("verifiedAt is required");
        }
        if (evidenceHash == null || !evidenceHash.matches("[0-9a-f]{64}")) {
            throw new IllegalArgumentException("Invalid evidenceHash");
        }
        if (evidenceFileId == null || evidenceFileId <= 0) {
            throw new IllegalArgumentException("Invalid evidenceFileId");
        }
        if (verifiedByActorId == null || verifiedByActorId <= 0) {
            throw new IllegalArgumentException("Invalid verifiedByActorId");
        }
        if (simulationResult == null) {
            throw new IllegalArgumentException("simulationResult is required");
        }
        if (!Set.of("PASS", "FAIL", "INCONCLUSIVE").contains(outcomeCode)) {
            throw new IllegalArgumentException("Unsupported validation outcome");
        }
        if (verifiedAt.isBefore(simulationResult.getRecordedAt())) {
            throw new IllegalArgumentException("Validation predates the recorded result");
        }

        this.sequence = sequence;
        this.validationMethod = validationMethod;
        this.methodVersion = methodVersion;
        this.outcomeCode = outcomeCode;
        this.explanation = explanation;
        this.verifiedAt = verifiedAt;
        this.evidenceHash = evidenceHash;
        this.evidenceFileId = evidenceFileId;
        this.verifiedByActorId = verifiedByActorId;
        this.simulationResult = simulationResult;
    }
}
