/**
 *
 * @Project     : HyFloAPI
 * @Product     : Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : InspectionCampaign
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Class
 * @Layer       : Model
 * @Module      : Modules / Safety / Integrity
 * @Package     : dz.sh.hyflo.modules.safety.integrity.domain.model
 *
 * @Description : Stores InspectionCampaign evidence and validates its local invariants.
 */

package dz.sh.hyflo.modules.safety.integrity.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.Instant;
import java.util.Locale;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "T_50_03_03", uniqueConstraints = {
    @UniqueConstraint(name = "T_50_03_03_UK_01", columnNames = {"F_01"})
})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class InspectionCampaign {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "F_00")
    private Long id;

    @Column(name = "F_01", nullable = false, updatable = false, length = 64)
    private String campaignNumber;

    @Column(name = "F_02", nullable = false, updatable = false, length = 160)
    private String title;

    @Column(name = "F_03", nullable = false, updatable = false)
    private Instant plannedFrom;

    @Column(name = "F_04", nullable = false, updatable = false)
    private Instant plannedTo;

    @Column(name = "F_05", nullable = false, updatable = false)
    private Long ownerOrganizationUnitId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_06", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_50_03_03_FK_01"))
    private IntegrityProgram integrityProgram;

    public InspectionCampaign(String campaignNumber, String title, Instant plannedFrom, Instant plannedTo,
            Long ownerOrganizationUnitId, IntegrityProgram integrityProgram) {
        campaignNumber = campaignNumber == null ? null : campaignNumber.strip().toUpperCase(Locale.ROOT);
        if (campaignNumber == null || !campaignNumber.matches("[A-Z][A-Z0-9_.-]{0,63}")) {
            throw new IllegalArgumentException("Invalid campaignNumber");
        }
        if (title == null || title.isBlank() || title.length() > 160) {
            throw new IllegalArgumentException("Invalid title");
        }
        if (plannedFrom == null) {
            throw new IllegalArgumentException("plannedFrom is required");
        }
        if (plannedTo == null) {
            throw new IllegalArgumentException("plannedTo is required");
        }
        if (ownerOrganizationUnitId == null || ownerOrganizationUnitId <= 0) {
            throw new IllegalArgumentException("Invalid ownerOrganizationUnitId");
        }
        if (integrityProgram == null) {
            throw new IllegalArgumentException("integrityProgram is required");
        }
        if (!plannedTo.isAfter(plannedFrom)
                || plannedFrom.isBefore(integrityProgram.getEffectiveFrom())
                || (integrityProgram.getEffectiveTo() != null
                && plannedTo.isAfter(integrityProgram.getEffectiveTo()))) {
            throw new IllegalArgumentException("Campaign period must lie within the program");
        }

        this.campaignNumber = campaignNumber;
        this.title = title;
        this.plannedFrom = plannedFrom;
        this.plannedTo = plannedTo;
        this.ownerOrganizationUnitId = ownerOrganizationUnitId;
        this.integrityProgram = integrityProgram;
    }
}
