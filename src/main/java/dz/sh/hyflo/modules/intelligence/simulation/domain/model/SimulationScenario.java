/**
 *
 * @Project     : HyFloAPI
 * @Product     : Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : SimulationScenario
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
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.Instant;
import java.util.Locale;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "T_60_03_03", uniqueConstraints = {
    @UniqueConstraint(name = "T_60_03_03_UK_01", columnNames = {"F_01"})
})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class SimulationScenario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "F_00")
    private Long id;

    @Column(name = "F_01", nullable = false, updatable = false, length = 64)
    private String code;

    @Column(name = "F_02", nullable = false, updatable = false, length = 160)
    private String title;

    @Column(name = "F_03", nullable = true, updatable = false, length = 1000)
    private String description;

    @Column(name = "F_04", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "F_05", nullable = false, updatable = false)
    private Long ownerOrganizationUnitId;

    @Column(name = "F_06", nullable = false, updatable = false)
    private Long createdByActorId;

    public SimulationScenario(String code, String title, String description, Instant createdAt,
            Long ownerOrganizationUnitId, Long createdByActorId) {
        code = code == null ? null : code.strip().toUpperCase(Locale.ROOT);
        if (code == null || !code.matches("[A-Z][A-Z0-9_.-]{0,63}")) {
            throw new IllegalArgumentException("Invalid code");
        }
        if (title == null || title.isBlank() || title.length() > 160) {
            throw new IllegalArgumentException("Invalid title");
        }
        if (description != null && (description.isBlank() || description.length() > 1000)) {
            throw new IllegalArgumentException("Invalid description");
        }
        if (createdAt == null) {
            throw new IllegalArgumentException("createdAt is required");
        }
        if (ownerOrganizationUnitId == null || ownerOrganizationUnitId <= 0) {
            throw new IllegalArgumentException("Invalid ownerOrganizationUnitId");
        }
        if (createdByActorId == null || createdByActorId <= 0) {
            throw new IllegalArgumentException("Invalid createdByActorId");
        }

        this.code = code;
        this.title = title;
        this.description = description;
        this.createdAt = createdAt;
        this.ownerOrganizationUnitId = ownerOrganizationUnitId;
        this.createdByActorId = createdByActorId;
    }
}
