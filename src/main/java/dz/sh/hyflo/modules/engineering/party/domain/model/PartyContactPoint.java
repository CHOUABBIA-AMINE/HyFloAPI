/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : PartyContactPoint
 * @CreatedOn   : 11-28-2026
 * @UpdatedOn   : 11-28-2026
 *
 * @Type        : Class
 * @Layer       : Model
 * @Module      : Modules / Engineering / Party
 * @Package     : dz.sh.hyflo.modules.engineering.party.domain.model
 *
 * @Description : Persists owner-controlled PartyContactPoint business data.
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
@Table(name = "T_30_03_07", uniqueConstraints = {@UniqueConstraint(name = "T_30_03_07_UK_01", columnNames = {"F_04", "F_01", "F_02"})})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PartyContactPoint {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "F_00")
    private Long id;

    @Size(max = 64)
    @NotBlank
    @Column(name = "F_01", nullable = false, length = 64)
    private String contactTypeCode;

    @Size(max = 254)
    @NotBlank
    @Column(name = "F_02", nullable = false, length = 254)
    private String value;

    @Column(name = "F_03", nullable = false)
    private boolean primaryContact;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_04", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_30_03_07_FK_01"))
    private Party party;

    public PartyContactPoint(String contactTypeCode, String value, boolean primaryContact, Party party) {
        if (party == null) {
            throw new IllegalArgumentException("party is required");
        }
        this.party = party;
        amend(contactTypeCode, value, primaryContact);
    }

    public void amend(String contactTypeCode, String value, boolean primaryContact) {
        if (contactTypeCode != null) {
            contactTypeCode = contactTypeCode.strip().toUpperCase(Locale.ROOT);
        }
        if (contactTypeCode == null || (contactTypeCode.isBlank() || contactTypeCode.length() > 64)) {
            throw new IllegalArgumentException("Invalid contactTypeCode");
        }
        if (contactTypeCode != null && !contactTypeCode.matches("[A-Z][A-Z0-9_.-]{0,63}")) {
            throw new IllegalArgumentException("Invalid stable contactTypeCode");
        }
        if (value == null || (value.isBlank() || value.length() > 254)) {
            throw new IllegalArgumentException("Invalid value");
        }
        this.contactTypeCode = contactTypeCode;
        this.value = value;
        this.primaryContact = primaryContact;
    }
}
