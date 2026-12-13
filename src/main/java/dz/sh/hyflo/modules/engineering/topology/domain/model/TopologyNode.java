/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : TopologyNode
 * @CreatedOn   : 11-28-2026
 * @UpdatedOn   : 11-28-2026
 *
 * @Type        : Class
 * @Layer       : Model
 * @Module      : Modules / Engineering / Topology
 * @Package     : dz.sh.hyflo.modules.engineering.topology.domain.model
 *
 * @Description : Persists owner-controlled TopologyNode business data.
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
@Table(name = "T_30_01_10", uniqueConstraints = {@UniqueConstraint(name = "T_30_01_10_UK_01", columnNames = {"F_01"})})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class TopologyNode {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "F_00")
    private Long id;

    @Size(max = 64)
    @NotBlank
    @Column(name = "F_01", nullable = false, updatable = false, length = 64)
    private String code;

    @Size(max = 160)
    @NotBlank
    @Column(name = "F_02", nullable = false, updatable = true, length = 160)
    private String name;

    @Column(name = "F_03", nullable = true, updatable = false)
    private Long facilityId;

    public TopologyNode(String code, String name, Long facilityId) {
        if (code != null) {
            code = code.strip().toUpperCase(Locale.ROOT);
        }
        if (code == null || (code.isBlank() || code.length() > 64)) {
            throw new IllegalArgumentException("Invalid code");
        }
        if (code != null && !code.matches("[A-Z][A-Z0-9_.-]{0,63}")) {
            throw new IllegalArgumentException("Invalid stable code");
        }
        if (name == null || (name.isBlank() || name.length() > 160)) {
            throw new IllegalArgumentException("Invalid name");
        }
        if (facilityId != null && facilityId <= 0) {
            throw new IllegalArgumentException("Invalid facilityId");
        }
        this.code = code;
        this.name = name;
        this.facilityId = facilityId;
    }

    public void correctName(String name) {
        var checked = new TopologyNode(
                code, name, facilityId);
        this.name = checked.name;
    }
}
