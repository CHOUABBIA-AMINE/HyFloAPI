/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : Party
 * @CreatedOn   : 11-28-2026
 * @UpdatedOn   : 11-28-2026
 *
 * @Type        : Class
 * @Layer       : Model
 * @Module      : Modules / Engineering / Party
 * @Package     : dz.sh.hyflo.modules.engineering.party.domain.model
 *
 * @Description : Persists owner-controlled Party business data.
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
@Table(name = "T_30_03_04", uniqueConstraints = {@UniqueConstraint(name = "T_30_03_04_UK_01", columnNames = {"F_01"})})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Party {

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
    @Column(name = "F_02", nullable = false, length = 160)
    private String legalName;

    @Size(max = 160)
    @Column(name = "F_03", nullable = true, length = 160)
    private String tradeName;

    @Size(max = 160)
    @Column(name = "F_04", nullable = true, length = 160)
    private String shortName;

    @Size(max = 160)
    @Column(name = "F_05", nullable = true, length = 160)
    private String registrationNumber;

    @Size(max = 160)
    @Column(name = "F_06", nullable = true, length = 160)
    private String taxIdentifier;

    @Column(name = "F_07", nullable = true)
    private Long countryId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_08", referencedColumnName = "F_00", nullable = false, foreignKey = @ForeignKey(name = "T_30_03_04_FK_01"))
    private PartyType partyType;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_09", referencedColumnName = "F_00", nullable = false, foreignKey = @ForeignKey(name = "T_30_03_04_FK_02"))
    private PartyStatus partyStatus;

    public Party(String code, String legalName, String tradeName, String shortName, String registrationNumber, String taxIdentifier, Long countryId, PartyType partyType, PartyStatus partyStatus) {
        if (code != null) {
            code = code.strip().toUpperCase(Locale.ROOT);
        }
        if (code == null || (code.isBlank() || code.length() > 64)) {
            throw new IllegalArgumentException("Invalid code");
        }
        if (code != null && !code.matches("[A-Z][A-Z0-9_.-]{0,63}")) {
            throw new IllegalArgumentException("Invalid stable code");
        }
        this.code = code;
        changeStatus(partyStatus);
        amend(legalName, tradeName, shortName, registrationNumber, taxIdentifier, countryId, partyType);
    }

    public void changeStatus(PartyStatus partyStatus) {
        if (partyStatus == null) {
            throw new IllegalArgumentException("partyStatus is required");
        }
        this.partyStatus = partyStatus;
    }

    public void amend(String legalName, String tradeName, String shortName, String registrationNumber, String taxIdentifier, Long countryId, PartyType partyType) {
        if (legalName == null || (legalName.isBlank() || legalName.length() > 160)) {
            throw new IllegalArgumentException("Invalid legalName");
        }
        if (tradeName != null && (tradeName.isBlank() || tradeName.length() > 160)) {
            throw new IllegalArgumentException("Invalid tradeName");
        }
        if (shortName != null && (shortName.isBlank() || shortName.length() > 160)) {
            throw new IllegalArgumentException("Invalid shortName");
        }
        if (registrationNumber != null && (registrationNumber.isBlank() || registrationNumber.length() > 160)) {
            throw new IllegalArgumentException("Invalid registrationNumber");
        }
        if (taxIdentifier != null && (taxIdentifier.isBlank() || taxIdentifier.length() > 160)) {
            throw new IllegalArgumentException("Invalid taxIdentifier");
        }
        if (countryId != null && countryId <= 0) {
            throw new IllegalArgumentException("Invalid countryId");
        }
        if (partyType == null) {
            throw new IllegalArgumentException("partyType is required");
        }
        this.legalName = legalName;
        this.tradeName = tradeName;
        this.shortName = shortName;
        this.registrationNumber = registrationNumber;
        this.taxIdentifier = taxIdentifier;
        this.countryId = countryId;
        this.partyType = partyType;
    }
}
