/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : TopologyConnection
 * @CreatedOn   : 11-28-2026
 * @UpdatedOn   : 11-28-2026
 *
 * @Type        : Class
 * @Layer       : Model
 * @Module      : Modules / Engineering / Topology
 * @Package     : dz.sh.hyflo.modules.engineering.topology.domain.model
 *
 * @Description : Persists owner-controlled TopologyConnection business data.
 */

package dz.sh.hyflo.modules.engineering.topology.domain.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Locale;
import java.util.Set;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "T_30_01_11", uniqueConstraints = {@UniqueConstraint(name = "T_30_01_11_UK_01", columnNames = {"F_04", "F_01"})})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class TopologyConnection {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "F_00")
    private Long id;

    @Size(max = 64)
    @NotBlank
    @Column(name = "F_01", nullable = false, updatable = false, length = 64)
    private String code;

    @Column(name = "F_02", nullable = true, updatable = false, precision = 19, scale = 6)
    private BigDecimal nominalCapacity;

    @Column(name = "F_03", nullable = true, updatable = false)
    private Long capacityUnitId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_04", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_30_01_11_FK_01"))
    private PipelineSystem pipelineSystem;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_05", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_30_01_11_FK_02"))
    private TopologyNode fromTopologyNode;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_06", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_30_01_11_FK_03"))
    private TopologyNode toTopologyNode;

    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "F_07", referencedColumnName = "F_00", nullable = true, updatable = false, foreignKey = @ForeignKey(name = "T_30_01_11_FK_04"))
    private PipelineSegment pipelineSegment;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_08", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_30_01_11_FK_05"))
    private ConnectionType connectionType;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_09", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_30_01_11_FK_06"))
    private FlowDirection flowDirection;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_10", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_30_01_11_FK_07"))
    private OperationalStatus operationalStatus;

    public TopologyConnection(String code, BigDecimal nominalCapacity, Long capacityUnitId, PipelineSystem pipelineSystem, TopologyNode fromTopologyNode, TopologyNode toTopologyNode, PipelineSegment pipelineSegment, ConnectionType connectionType, FlowDirection flowDirection, OperationalStatus operationalStatus) {
        if (code != null) {
            code = code.strip().toUpperCase(Locale.ROOT);
        }
        if (code == null || (code.isBlank() || code.length() > 64)) {
            throw new IllegalArgumentException("Invalid code");
        }
        if (code != null && !code.matches("[A-Z][A-Z0-9_.-]{0,63}")) {
            throw new IllegalArgumentException("Invalid stable code");
        }
        if (nominalCapacity != null && (nominalCapacity.stripTrailingZeros().scale() > 6 || nominalCapacity.precision() - nominalCapacity.scale() > 13)) {
            throw new IllegalArgumentException("Value exceeds storage precision for nominalCapacity");
        }
        if (capacityUnitId != null && capacityUnitId <= 0) {
            throw new IllegalArgumentException("Invalid capacityUnitId");
        }
        if (pipelineSystem == null) {
            throw new IllegalArgumentException("pipelineSystem is required");
        }
        if (fromTopologyNode == null) {
            throw new IllegalArgumentException("fromTopologyNode is required");
        }
        if (toTopologyNode == null) {
            throw new IllegalArgumentException("toTopologyNode is required");
        }
        if (connectionType == null) {
            throw new IllegalArgumentException("connectionType is required");
        }
        if (flowDirection == null) {
            throw new IllegalArgumentException("flowDirection is required");
        }
        if (operationalStatus == null) {
            throw new IllegalArgumentException("operationalStatus is required");
        }
        if (nominalCapacity != null && nominalCapacity.signum() <= 0) {
            throw new IllegalArgumentException("Expected positive nominalCapacity");
        }
        if ((nominalCapacity == null) != (capacityUnitId == null)) {
            throw new IllegalArgumentException("Capacity and unit must be paired");
        }
        if ((fromTopologyNode == toTopologyNode || (fromTopologyNode.getId() != null && fromTopologyNode.getId().equals(toTopologyNode.getId())))) {
            throw new IllegalArgumentException("Connection endpoints must differ");
        }
        if (pipelineSegment != null && !(pipelineSystem == pipelineSegment.getPipeline().getPipelineSystem() || (pipelineSystem.getId() != null && pipelineSystem.getId().equals(pipelineSegment.getPipeline().getPipelineSystem().getId())))) {
            throw new IllegalArgumentException("Segment must belong to connection system");
        }
        this.code = code;
        this.nominalCapacity = nominalCapacity;
        this.capacityUnitId = capacityUnitId;
        this.pipelineSystem = pipelineSystem;
        this.fromTopologyNode = fromTopologyNode;
        this.toTopologyNode = toTopologyNode;
        this.pipelineSegment = pipelineSegment;
        this.connectionType = connectionType;
        this.flowDirection = flowDirection;
        this.operationalStatus = operationalStatus;
    }
}
