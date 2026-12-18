/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : TopologyReachPlacement
 * @CreatedOn   : 12-18-2026
 * @UpdatedOn   : 12-18-2026
 *
 * @Type        : Class
 * @Layer       : Model
 * @Module      : Modules / Engineering / Topology
 * @Package     : dz.sh.hyflo.modules.engineering.topology.domain.model
 *
 * @Description : Immutable measured topology reach and its source evidence.
 */

package dz.sh.hyflo.modules.engineering.topology.domain.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.HexFormat;
import java.util.List;
import java.util.Objects;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "T_30_01_15", uniqueConstraints = @UniqueConstraint(
        name = "T_30_01_15_UK_01", columnNames = {"F_10", "F_01"}))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class TopologyReachPlacement {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "F_00")
    private Long id;

    @Column(name = "F_01", nullable = false, updatable = false)
    private long sourceVersion;

    @Column(name = "F_02", precision = 19, scale = 6, nullable = false, updatable = false)
    private BigDecimal entryKm;

    @Column(name = "F_03", precision = 19, scale = 6, nullable = false, updatable = false)
    private BigDecimal exitKm;

    @Column(name = "F_04", precision = 19, scale = 6, updatable = false)
    private BigDecimal parentTieKm;

    @Column(name = "F_05", nullable = false, updatable = false)
    private boolean cumulative;

    @Column(name = "F_06", nullable = false, updatable = false)
    private int orientation;

    @Column(name = "F_07", nullable = false, updatable = false, length = 64)
    private String sourceHash;

    @Column(name = "F_08", nullable = false, updatable = false)
    private Instant recordedAt;

    @Column(name = "F_09", nullable = false, updatable = false)
    private Long companyId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_10", referencedColumnName = "F_00", nullable = false, updatable = false,
            foreignKey = @ForeignKey(name = "T_30_01_15_FK_01"))
    private TopologyConnection topologyConnection;

    // Reference the precise parent version, never an automatically substituted successor.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "F_11", referencedColumnName = "F_00", updatable = false,
            foreignKey = @ForeignKey(name = "T_30_01_15_FK_02"))
    private TopologyReachPlacement topologyReachPlacement;

    public TopologyReachPlacement(long companyId, TopologyConnection edge, long sourceVersion,
            BigDecimal entryKm, BigDecimal exitKm, boolean cumulative, int orientation,
            TopologyReachPlacement parent, BigDecimal parentTieKm, Instant recordedAt, List<Sample> survey) {
        if (companyId <= 0 || sourceVersion <= 0 || edge.getId() == null || edge.getPipelineSegment() == null) {
            throw new IllegalArgumentException("A persisted physical connection and source version are required");
        }
        this.companyId = companyId;
        this.topologyConnection = edge;
        this.sourceVersion = sourceVersion;
        this.entryKm = exact(entryKm);
        this.exitKm = exact(exitKm);
        this.parentTieKm = parentTieKm == null ? null : exact(parentTieKm);
        this.cumulative = cumulative;
        this.orientation = orientation;
        this.topologyReachPlacement = parent;
        this.recordedAt = Objects.requireNonNull(recordedAt);
        this.sourceHash = fingerprint(edge, survey);
        if (!validInterval() || !attachesTo(parent)) throw new IllegalArgumentException("Inconsistent measured reach");
    }

    private static BigDecimal exact(BigDecimal value) {
        return value.setScale(6, RoundingMode.UNNECESSARY);
    }

    public record Sample(int sequence, BigDecimal latitude, BigDecimal longitude, BigDecimal pk, BigDecimal elevation) {}

    private static String decimal(BigDecimal n) {
        return n == null ? "-" : n.stripTrailingZeros().toPlainString();
    }

    // Canonical numeric evidence, independent of JDBC scale and display rounding.
    private static String fingerprint(TopologyConnection edge, List<Sample> survey) {
        var segment = edge.getPipelineSegment();
        var pipe = segment.getPipeline();
        var key = new StringBuilder().append(edge.getId()).append('/').append(edge.getPipelineSystem().getId())
                .append('/').append(pipe.getId()).append('/').append(pipe.getOwnerOrganizationUnitId())
                .append('/').append(segment.getId()).append('/').append(decimal(segment.getStartPointKm()))
                .append('/').append(decimal(segment.getEndPointKm())).append('/').append(decimal(segment.getLengthKm()))
                .append('/').append(edge.getFromTopologyNode().getId()).append('/').append(edge.getToTopologyNode().getId())
                .append('/').append(edge.getFromTopologyNode().getFacilityId()).append('/').append(edge.getToTopologyNode().getFacilityId())
                .append('/').append(segment.getDepartureFacilityId()).append('/').append(segment.getArrivalFacilityId())
                .append('/').append(edge.getConnectionType().getId()).append('/').append(edge.getFlowDirection().getId());
        for (var point : survey) {
            key.append('|').append(point.sequence()).append('/').append(decimal(point.latitude()))
                    .append('/').append(decimal(point.longitude())).append('/').append(decimal(point.pk()))
                    .append('/').append(decimal(point.elevation()));
        }
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                    .digest(key.toString().getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException unavailable) {
            throw new IllegalStateException(unavailable);
        }
    }

    private boolean validInterval() {
        var segment = topologyConnection.getPipelineSegment();
        return sourceVersion > 0 && segment != null && (orientation == 1 || orientation == -1)
                && segment.getPipeline().getPipelineSystem().getId().equals(topologyConnection.getPipelineSystem().getId())
                && entryKm.compareTo(exitKm) != 0
                && entryKm.min(exitKm).compareTo(segment.getStartPointKm()) >= 0
                && entryKm.max(exitKm).compareTo(segment.getEndPointKm()) <= 0;
    }

    public boolean matches(long company, List<Sample> survey) {
        return companyId == company && validInterval() && sourceHash.equals(fingerprint(topologyConnection, survey));
    }

    public boolean attachesTo(TopologyReachPlacement parent) {
        if (topologyReachPlacement == null) return parent == null && parentTieKm == null;
        if (parent == null || parentTieKm == null || parent.getId() == null
                || !parent.getId().equals(topologyReachPlacement.getId()) || !companyId.equals(parent.getCompanyId())) return false;
        var edge = parent.getTopologyConnection();
        if (edge.getId().equals(topologyConnection.getId())
                || !edge.getPipelineSystem().getId().equals(topologyConnection.getPipelineSystem().getId())) return false;
        var junction = topologyConnection.getFromTopologyNode().getId();
        return (junction.equals(edge.getFromTopologyNode().getId()) && parentTieKm.compareTo(parent.getEntryKm()) == 0)
                || (junction.equals(edge.getToTopologyNode().getId()) && parentTieKm.compareTo(parent.getExitKm()) == 0);
    }
}
