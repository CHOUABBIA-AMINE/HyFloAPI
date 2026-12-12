/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : PartyAddress
 * @CreatedOn   : 11-28-2026
 * @UpdatedOn   : 11-28-2026
 *
 * @Type        : Class
 * @Layer       : Model
 * @Module      : Modules / Engineering / Party
 * @Package     : dz.sh.hyflo.modules.engineering.party.domain.model
 *
 * @Description : Persists owner-controlled PartyAddress business data.
 */

package dz.sh.hyflo.modules.engineering.party.domain.model;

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
@Table(name = "T_30_03_06")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PartyAddress {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "F_00")
    private Long id;

    @Size(max = 1000)
    @NotBlank
    @Column(name = "F_01", nullable = false, length = 1000)
    private String address;

    @Size(max = 64)
    @Column(name = "F_02", nullable = true, length = 64)
    private String postalCode;

    @Column(name = "F_03", nullable = false)
    private boolean primaryAddress;

    @Column(name = "F_04", nullable = true)
    private Long countryId;

    @Column(name = "F_05", nullable = true)
    private Long localityId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_06", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_30_03_06_FK_01"))
    private Party party;

    public PartyAddress(String address, String postalCode, boolean primaryAddress, Long countryId, Long localityId, Party party) {
        if (party == null) {
            throw new IllegalArgumentException("party is required");
        }
        this.party = party;
        amend(address, postalCode, primaryAddress, countryId, localityId);
    }

    public void amend(String address, String postalCode, boolean primaryAddress, Long countryId, Long localityId) {
        if (address == null || (address.isBlank() || address.length() > 1000)) {
            throw new IllegalArgumentException("Invalid address");
        }
        if (postalCode != null) {
            postalCode = postalCode.strip().toUpperCase(Locale.ROOT);
        }
        if (postalCode != null && (postalCode.isBlank() || postalCode.length() > 64)) {
            throw new IllegalArgumentException("Invalid postalCode");
        }
        if (postalCode != null && !postalCode.matches("[0-9]+|[A-Z][A-Z0-9_.-]{0,63}")) {
            throw new IllegalArgumentException("Invalid stable postalCode");
        }
        if (countryId != null && countryId <= 0) {
            throw new IllegalArgumentException("Invalid countryId");
        }
        if (localityId != null && localityId <= 0) {
            throw new IllegalArgumentException("Invalid localityId");
        }
        this.address = address;
        this.postalCode = postalCode;
        this.primaryAddress = primaryAddress;
        this.countryId = countryId;
        this.localityId = localityId;
    }
}
