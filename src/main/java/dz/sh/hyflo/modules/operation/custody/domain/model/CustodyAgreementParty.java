/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : CustodyAgreementParty
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Class
 * @Layer       : Model
 * @Module      : Modules / Operation / Custody
 * @Package     : dz.sh.hyflo.modules.operation.custody.domain.model
 *
 * @Description : Persists owner-controlled CustodyAgreementParty business data.
 */

package dz.sh.hyflo.modules.operation.custody.domain.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Locale;
import java.util.Set;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "T_40_04_05", uniqueConstraints = {@UniqueConstraint(name = "T_40_04_05_UK_01", columnNames = {"F_05", "F_03", "F_04", "F_01"})})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CustodyAgreementParty {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "F_00")
    private Long id;

    @Column(name = "F_01", nullable = false, updatable = false)
    private Instant validFrom;

    @Column(name = "F_02", nullable = true, updatable = false)
    private Instant validTo;

    @Column(name = "F_03", nullable = false, updatable = false)
    private Long partyId;

    @Column(name = "F_04", nullable = false, updatable = false)
    private Long partyRoleId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_05", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_40_04_05_FK_01"))
    private CustodyAgreement custodyAgreement;

    public CustodyAgreementParty(Instant validFrom, Instant validTo, Long partyId, Long partyRoleId, CustodyAgreement custodyAgreement) {
        if (validFrom == null) {
            throw new IllegalArgumentException("validFrom is required");
        }
        if (partyId == null || partyId <= 0) {
            throw new IllegalArgumentException("Invalid partyId");
        }
        if (partyRoleId == null || partyRoleId <= 0) {
            throw new IllegalArgumentException("Invalid partyRoleId");
        }
        if (custodyAgreement == null) {
            throw new IllegalArgumentException("custodyAgreement is required");
        }
        if (validFrom != null && validTo != null && validFrom.compareTo(validTo) >= 0) {
            throw new IllegalArgumentException("Invalid order: validFrom / validTo");
        }
        if (validFrom != null && custodyAgreement.getValidFrom() != null && validFrom.compareTo(custodyAgreement.getValidFrom()) < 0 || custodyAgreement.getValidTo() != null && (validTo == null || validTo.compareTo(custodyAgreement.getValidTo()) > 0)) {
            throw new IllegalArgumentException("Interval outside parent validity");
        }
        this.validFrom = validFrom;
        this.validTo = validTo;
        this.partyId = partyId;
        this.partyRoleId = partyRoleId;
        this.custodyAgreement = custodyAgreement;
    }
}
