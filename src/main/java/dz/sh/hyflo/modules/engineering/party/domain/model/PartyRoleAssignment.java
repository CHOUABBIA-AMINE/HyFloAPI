/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : PartyRoleAssignment
 * @CreatedOn   : 11-28-2026
 * @UpdatedOn   : 11-28-2026
 *
 * @Type        : Class
 * @Layer       : Model
 * @Module      : Modules / Engineering / Party
 * @Package     : dz.sh.hyflo.modules.engineering.party.domain.model
 *
 * @Description : Persists owner-controlled PartyRoleAssignment business data.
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
@Table(name = "T_30_03_05", uniqueConstraints = {@UniqueConstraint(name = "T_30_03_05_UK_01", columnNames = {"F_03", "F_04", "F_01"})})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PartyRoleAssignment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "F_00")
    private Long id;

    @Column(name = "F_01", nullable = false, updatable = false)
    private LocalDate validFrom;

    @Column(name = "F_02", nullable = true)
    private LocalDate validTo;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_03", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_30_03_05_FK_01"))
    private Party party;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_04", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_30_03_05_FK_02"))
    private PartyRole partyRole;

    public PartyRoleAssignment(LocalDate validFrom, LocalDate validTo, Party party, PartyRole partyRole) {
        if (validFrom == null) {
            throw new IllegalArgumentException("validFrom is required");
        }
        if (party == null) {
            throw new IllegalArgumentException("party is required");
        }
        if (partyRole == null) {
            throw new IllegalArgumentException("partyRole is required");
        }
        if (validFrom != null && validTo != null && validFrom.compareTo(validTo) >= 0) {
            throw new IllegalArgumentException("Invalid role validity interval");
        }
        this.validFrom = validFrom;
        this.validTo = validTo;
        this.party = party;
        this.partyRole = partyRole;
    }

    public void endOn(LocalDate end, LocalDate today) {
        if (end == null || today == null || end.isBefore(today) || !end.isAfter(validFrom)
                || (validTo != null && !end.isBefore(validTo))) {
            throw new IllegalStateException("Cannot shorten role interval");
        }
        validTo = end;
    }
}
