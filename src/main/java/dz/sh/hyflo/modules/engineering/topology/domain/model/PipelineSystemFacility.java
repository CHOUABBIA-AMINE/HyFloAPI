/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : PipelineSystemFacility
 * @CreatedOn   : 11-28-2026
 * @UpdatedOn   : 11-28-2026
 *
 * @Type        : Class
 * @Layer       : Model
 * @Module      : Modules / Engineering / Topology
 * @Package     : dz.sh.hyflo.modules.engineering.topology.domain.model
 *
 * @Description : Persists owner-controlled PipelineSystemFacility business data.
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
@Table(name = "T_30_01_13", uniqueConstraints = {@UniqueConstraint(name = "T_30_01_13_UK_01", columnNames = {"F_02", "F_01"})})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PipelineSystemFacility {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "F_00")
    private Long id;

    @Column(name = "F_01", nullable = false, updatable = false)
    private Long facilityId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_02", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_30_01_13_FK_01"))
    private PipelineSystem pipelineSystem;

    public PipelineSystemFacility(Long facilityId, PipelineSystem pipelineSystem) {
        if (facilityId == null || facilityId <= 0) {
            throw new IllegalArgumentException("Invalid facilityId");
        }
        if (pipelineSystem == null) {
            throw new IllegalArgumentException("pipelineSystem is required");
        }
        this.facilityId = facilityId;
        this.pipelineSystem = pipelineSystem;
    }
}
