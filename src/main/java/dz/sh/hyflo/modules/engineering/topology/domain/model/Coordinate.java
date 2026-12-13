/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : Coordinate
 * @CreatedOn   : 11-28-2026
 * @UpdatedOn   : 11-28-2026
 *
 * @Type        : Class
 * @Layer       : Model
 * @Module      : Modules / Engineering / Topology
 * @Package     : dz.sh.hyflo.modules.engineering.topology.domain.model
 *
 * @Description : Persists owner-controlled Coordinate business data.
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
@Table(name = "T_30_01_09", uniqueConstraints = {@UniqueConstraint(name = "T_30_01_09_UK_01", columnNames = {"F_06", "F_01"})})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Coordinate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "F_00")
    private Long id;

    @Column(name = "F_01", nullable = false, updatable = false)
    private int sequence;

    @Column(name = "F_02", nullable = false, updatable = true, precision = 10, scale = 7)
    private BigDecimal latitude;

    @Column(name = "F_03", nullable = false, updatable = true, precision = 10, scale = 7)
    private BigDecimal longitude;

    @Column(name = "F_04", nullable = true, updatable = true, precision = 19, scale = 6)
    private BigDecimal elevationM;

    @Column(name = "F_05", nullable = true, updatable = true, precision = 19, scale = 6)
    private BigDecimal chainageKm;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_06", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_30_01_09_FK_01"))
    private PipelineSegment pipelineSegment;

    public Coordinate(int sequence, BigDecimal latitude, BigDecimal longitude, BigDecimal elevationM, BigDecimal chainageKm, PipelineSegment pipelineSegment) {
        if (sequence <= 0) {
            throw new IllegalArgumentException("Invalid sequence");
        }
        if (latitude == null) {
            throw new IllegalArgumentException("latitude is required");
        }
        if (latitude != null && (latitude.stripTrailingZeros().scale() > 7 || latitude.precision() - latitude.scale() > 3)) {
            throw new IllegalArgumentException("Value exceeds storage precision for latitude");
        }
        if (longitude == null) {
            throw new IllegalArgumentException("longitude is required");
        }
        if (longitude != null && (longitude.stripTrailingZeros().scale() > 7 || longitude.precision() - longitude.scale() > 3)) {
            throw new IllegalArgumentException("Value exceeds storage precision for longitude");
        }
        if (elevationM != null && (elevationM.stripTrailingZeros().scale() > 6 || elevationM.precision() - elevationM.scale() > 13)) {
            throw new IllegalArgumentException("Value exceeds storage precision for elevationM");
        }
        if (chainageKm != null && (chainageKm.stripTrailingZeros().scale() > 6 || chainageKm.precision() - chainageKm.scale() > 13)) {
            throw new IllegalArgumentException("Value exceeds storage precision for chainageKm");
        }
        if (pipelineSegment == null) {
            throw new IllegalArgumentException("pipelineSegment is required");
        }
        if (latitude.abs().compareTo(BigDecimal.valueOf(90)) > 0 || longitude.abs().compareTo(BigDecimal.valueOf(180)) > 0) {
            throw new IllegalArgumentException("Invalid geographic coordinates");
        }
        if (chainageKm != null && chainageKm.signum() < 0) {
            throw new IllegalArgumentException("Expected nonnegative chainageKm");
        }
        if (chainageKm != null && (chainageKm.compareTo(pipelineSegment.getStartPointKm()) < 0 || chainageKm.compareTo(pipelineSegment.getEndPointKm()) > 0)) {
            throw new IllegalArgumentException("Coordinate chainage outside segment");
        }
        this.sequence = sequence;
        this.latitude = latitude;
        this.longitude = longitude;
        this.elevationM = elevationM;
        this.chainageKm = chainageKm;
        this.pipelineSegment = pipelineSegment;
    }

    public void correctPosition(BigDecimal latitude, BigDecimal longitude, BigDecimal elevationM, BigDecimal chainageKm) {
        var checked = new Coordinate(
                sequence, latitude, longitude, elevationM, chainageKm, pipelineSegment);
        this.latitude = checked.latitude;
        this.longitude = checked.longitude;
        this.elevationM = checked.elevationM;
        this.chainageKm = checked.chainageKm;
    }
}
