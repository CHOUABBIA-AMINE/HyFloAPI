/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : FacilityParty
 * @CreatedOn   : 11-28-2026
 * @UpdatedOn   : 11-28-2026
 *
 * @Type        : Class
 * @Layer       : Model
 * @Module      : Modules / Engineering / Assets
 * @Package     : dz.sh.hyflo.modules.engineering.assets.domain.model
 *
 * @Description : Persists owner-controlled FacilityParty business data.
 */

package dz.sh.hyflo.modules.engineering.assets.domain.model;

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
@Table(name = "T_30_02_13", uniqueConstraints = {@UniqueConstraint(name = "T_30_02_13_UK_01", columnNames = {"F_03", "F_01", "F_02"})})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class FacilityParty {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "F_00")
    private Long id;

    @Column(name = "F_01", nullable = false, updatable = false)
    private Long partyId;

    @Column(name = "F_02", nullable = false, updatable = false)
    private Long partyRoleId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_03", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_30_02_13_FK_01"))
    private Facility facility;

    public FacilityParty(Long partyId, Long partyRoleId, Facility facility) {
        if (partyId == null || partyId <= 0) {
            throw new IllegalArgumentException("Invalid partyId");
        }
        if (partyRoleId == null || partyRoleId <= 0) {
            throw new IllegalArgumentException("Invalid partyRoleId");
        }
        if (facility == null) {
            throw new IllegalArgumentException("facility is required");
        }
        this.partyId = partyId;
        this.partyRoleId = partyRoleId;
        this.facility = facility;
    }
}
