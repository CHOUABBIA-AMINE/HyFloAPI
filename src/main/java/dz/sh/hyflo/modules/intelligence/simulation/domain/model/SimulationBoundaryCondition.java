/**
 *
 * @Project     : HyFloAPI
 * @Product     : Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : SimulationBoundaryCondition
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

import dz.sh.hyflo.modules.foundation.reference.contract.MeasurementReference;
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
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Locale;
import java.util.Set;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "T_60_03_06", uniqueConstraints = {
    @UniqueConstraint(name = "T_60_03_06_UK_01", columnNames = {"F_11", "F_01"}),
    @UniqueConstraint(name = "T_60_03_06_UK_02", columnNames = {"F_11", "F_09", "F_02", "F_04"})
})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class SimulationBoundaryCondition {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "F_00")
    private Long id;

    @Column(name = "F_01", nullable = false, updatable = false)
    private int sequence;

    @Column(name = "F_02", nullable = false, updatable = false, length = 64)
    private String quantityCode;

    @Column(name = "F_03", nullable = false, updatable = false, precision = 24, scale = 9)
    private BigDecimal value;

    @Column(name = "F_04", nullable = true, updatable = false)
    private Instant effectiveAt;

    @Column(name = "F_05", nullable = true, updatable = false, length = 64)
    private String pressureBasis;

    @Column(name = "F_06", nullable = true, updatable = false, length = 64)
    private String volumeBasis;

    @Column(name = "F_07", nullable = true, updatable = false, precision = 24, scale = 9)
    private BigDecimal referenceTemperatureK;

    @Column(name = "F_08", nullable = true, updatable = false, precision = 24, scale = 9)
    private BigDecimal referencePressurePaAbsolute;

    @Column(name = "F_09", nullable = false, updatable = false)
    private Long topologyNodeId;

    @Column(name = "F_10", nullable = false, updatable = false)
    private Long measurementUnitId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_11", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_60_03_06_FK_01"))
    private SimulationScenarioVersion simulationScenarioVersion;

    public SimulationBoundaryCondition(int sequence, String quantityCode, BigDecimal value, Instant effectiveAt,
            String pressureBasis, String volumeBasis, BigDecimal referenceTemperatureK,
            BigDecimal referencePressurePaAbsolute, Long topologyNodeId, Long measurementUnitId,
            SimulationScenarioVersion simulationScenarioVersion) {
        this(sequence, quantityCode, value, effectiveAt, pressureBasis, volumeBasis, referenceTemperatureK, referencePressurePaAbsolute, topologyNodeId, measurementUnitId, simulationScenarioVersion, null);
    }

    public SimulationBoundaryCondition(int sequence, String quantityCode, BigDecimal value, Instant effectiveAt,
            String pressureBasis, String volumeBasis, BigDecimal referenceTemperatureK,
            BigDecimal referencePressurePaAbsolute, Long topologyNodeId, Long measurementUnitId,
            SimulationScenarioVersion simulationScenarioVersion, MeasurementReference.Unit resolvedUnit) {
        if (sequence <= 0) {
            throw new IllegalArgumentException("Invalid sequence");
        }
        quantityCode = quantityCode == null ? null : quantityCode.strip().toUpperCase(Locale.ROOT);
        if (quantityCode == null || !quantityCode.matches("[A-Z][A-Z0-9_.-]{0,63}")) {
            throw new IllegalArgumentException("Invalid quantityCode");
        }
        if (value == null) {
            throw new IllegalArgumentException("value is required");
        }
        if (value.signum() != 0 && (value.stripTrailingZeros().scale() > 9 || value.precision() - value.scale() > 15)) {
            throw new IllegalArgumentException("value exceeds decimal precision");
        }
        pressureBasis = pressureBasis == null ? null : pressureBasis.strip().toUpperCase(Locale.ROOT);
        if (pressureBasis != null && (!pressureBasis.matches("[A-Z][A-Z0-9_.-]{0,63}"))) {
            throw new IllegalArgumentException("Invalid pressureBasis");
        }
        volumeBasis = volumeBasis == null ? null : volumeBasis.strip().toUpperCase(Locale.ROOT);
        if (volumeBasis != null && (!volumeBasis.matches("[A-Z][A-Z0-9_.-]{0,63}"))) {
            throw new IllegalArgumentException("Invalid volumeBasis");
        }
        if (referenceTemperatureK != null
                && referenceTemperatureK.signum() != 0
                && (referenceTemperatureK.stripTrailingZeros().scale() > 9
                || referenceTemperatureK.precision() - referenceTemperatureK.scale() > 15)) {
            throw new IllegalArgumentException("referenceTemperatureK exceeds decimal precision");
        }
        if (referencePressurePaAbsolute != null
                && referencePressurePaAbsolute.signum() != 0
                && (referencePressurePaAbsolute.stripTrailingZeros().scale() > 9
                || referencePressurePaAbsolute.precision() - referencePressurePaAbsolute.scale() > 15)) {
            throw new IllegalArgumentException("referencePressurePaAbsolute exceeds decimal precision");
        }
        if (topologyNodeId == null || topologyNodeId <= 0) {
            throw new IllegalArgumentException("Invalid topologyNodeId");
        }
        if (measurementUnitId == null || measurementUnitId <= 0) {
            throw new IllegalArgumentException("Invalid measurementUnitId");
        }
        if (simulationScenarioVersion == null) {
            throw new IllegalArgumentException("simulationScenarioVersion is required");
        }
        if (!Set.of("PRESSURE", "TEMPERATURE", "MASS_FLOW", "VOLUMETRIC_FLOW").contains(quantityCode)) {
            throw new IllegalArgumentException("Unsupported boundary quantity");
        }
        if ("TRANSIENT".equals(simulationScenarioVersion.getRegime()) != (effectiveAt != null)) {
            throw new IllegalArgumentException("Only transient boundaries require an effective time");
        }
        if (volumeBasis != null && !Set.of("ACTUAL", "STANDARD").contains(volumeBasis)) {
            throw new IllegalArgumentException("Unsupported volume basis");
        }
        if (pressureBasis != null && !Set.of("ABSOLUTE", "GAUGE", "DIFFERENTIAL").contains(pressureBasis)) {
            throw new IllegalArgumentException("Unsupported pressure basis");
        }
        if ((referenceTemperatureK == null) != (referencePressurePaAbsolute == null)
                || ("STANDARD".equals(volumeBasis) != (referenceTemperatureK != null))) {
            throw new IllegalArgumentException("Standard volume requires both reference conditions");
        }
        if (referenceTemperatureK != null
                && (referenceTemperatureK.signum() <= 0
                || referencePressurePaAbsolute.signum() <= 0)) {
            throw new IllegalArgumentException("Reference temperature and absolute pressure must be positive");
        }
        if ("PRESSURE".equals(quantityCode) ? !"ABSOLUTE".equals(pressureBasis) : pressureBasis != null) {
            throw new IllegalArgumentException("Pressure boundary requires absolute basis only");
        }
        if ("VOLUMETRIC_FLOW".equals(quantityCode) != (volumeBasis != null)) {
            throw new IllegalArgumentException("Only volumetric flow boundaries require a volume basis");
        }
        if (Set.of("PRESSURE", "TEMPERATURE").contains(quantityCode) && value.signum() <= 0) {
            throw new IllegalArgumentException("Pressure and temperature boundaries must be positive");
        }

        if (resolvedUnit != null) {
            if (!measurementUnitId.equals(resolvedUnit.id())) {
                throw new IllegalArgumentException("Boundary unit identity mismatch");
            }
            resolvedUnit.requireQuantity(quantityCode, pressureBasis, volumeBasis,
                    referenceTemperatureK, referencePressurePaAbsolute);
        }
        this.sequence = sequence;
        this.quantityCode = quantityCode;
        this.value = value;
        this.effectiveAt = effectiveAt;
        this.pressureBasis = pressureBasis;
        this.volumeBasis = volumeBasis;
        this.referenceTemperatureK = referenceTemperatureK;
        this.referencePressurePaAbsolute = referencePressurePaAbsolute;
        this.topologyNodeId = topologyNodeId;
        this.measurementUnitId = measurementUnitId;
        this.simulationScenarioVersion = simulationScenarioVersion;
    }
}
