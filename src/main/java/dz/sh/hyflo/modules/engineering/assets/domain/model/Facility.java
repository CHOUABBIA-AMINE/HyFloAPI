/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : Facility
 * @CreatedOn   : 11-28-2026
 * @UpdatedOn   : 11-28-2026
 *
 * @Type        : Class
 * @Layer       : Model
 * @Module      : Modules / Engineering / Assets
 * @Package     : dz.sh.hyflo.modules.engineering.assets.domain.model
 *
 * @Description : Persists owner-controlled Facility business data.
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
@Table(name = "T_30_02_04", uniqueConstraints = {@UniqueConstraint(name = "T_30_02_04_UK_01", columnNames = {"F_01"})})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Facility {

    /** Storage unit for nominal volumetric throughput. */
    public static final String CAPACITY_UNIT_CODE = "CUBIC_METRE_PER_HOUR";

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
    @Column(name = "F_02", nullable = false, updatable = false, length = 160)
    private String name;

    @Column(name = "F_03", nullable = true, updatable = false, precision = 19, scale = 6)
    private BigDecimal nominalCapacity;

    @Column(name = "F_04", nullable = true, updatable = false)
    private LocalDate installationDate;

    @Column(name = "F_05", nullable = true, updatable = false)
    private LocalDate commissioningDate;

    @Column(name = "F_06", nullable = true, updatable = false)
    private LocalDate decommissioningDate;

    @Column(name = "F_07", nullable = true, updatable = false)
    private LocalDate retirementDate;

    @Column(name = "F_08", nullable = true, updatable = false)
    private Long locationId;

    @Column(name = "F_09", nullable = false, updatable = false)
    private Long ownerOrganizationUnitId;

    @Column(name = "F_10", nullable = true, updatable = false)
    private Long managerOrganizationUnitId;

    @Column(name = "F_11", nullable = true, updatable = false)
    private Long supplierPartyId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_12", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_30_02_04_FK_01"))
    private FacilityType facilityType;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_13", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_30_02_04_FK_02"))
    private AssetStatus assetStatus;

    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "F_14", referencedColumnName = "F_00", nullable = true, updatable = false, foreignKey = @ForeignKey(name = "T_30_02_04_FK_03"))
    private Facility parentFacility;

    public Facility(String code, String name, BigDecimal nominalCapacity, LocalDate installationDate, LocalDate commissioningDate, LocalDate decommissioningDate, LocalDate retirementDate, Long locationId, Long ownerOrganizationUnitId, Long managerOrganizationUnitId, Long supplierPartyId, FacilityType facilityType, AssetStatus assetStatus, Facility parentFacility) {
        if (code != null) {
            code = code.strip().toUpperCase(Locale.ROOT);
        }
        if (code == null || (code.isBlank() || code.length() > 64)) {
            throw new IllegalArgumentException("Invalid code");
        }
        if (!code.matches("[A-Z][A-Z0-9_.-]*(?:/[A-Z0-9][A-Z0-9_.-]*)*")) {
            throw new IllegalArgumentException("Invalid stable code");
        }
        if (name == null || (name.isBlank() || name.length() > 160)) {
            throw new IllegalArgumentException("Invalid name");
        }
        if (nominalCapacity != null && (nominalCapacity.stripTrailingZeros().scale() > 6 || nominalCapacity.precision() - nominalCapacity.scale() > 13)) {
            throw new IllegalArgumentException("Value exceeds storage precision for nominalCapacity");
        }
        if (locationId != null && locationId <= 0) {
            throw new IllegalArgumentException("Invalid locationId");
        }
        if (ownerOrganizationUnitId == null || ownerOrganizationUnitId <= 0) {
            throw new IllegalArgumentException("Invalid ownerOrganizationUnitId");
        }
        if (managerOrganizationUnitId != null && managerOrganizationUnitId <= 0) {
            throw new IllegalArgumentException("Invalid managerOrganizationUnitId");
        }
        if (supplierPartyId != null && supplierPartyId <= 0) {
            throw new IllegalArgumentException("Invalid supplierPartyId");
        }
        if (facilityType == null) {
            throw new IllegalArgumentException("facilityType is required");
        }
        if (assetStatus == null) {
            throw new IllegalArgumentException("assetStatus is required");
        }
        if (nominalCapacity != null && nominalCapacity.signum() <= 0) {
            throw new IllegalArgumentException("Expected positive nominalCapacity");
        }
        if (installationDate != null && commissioningDate != null && installationDate.compareTo(commissioningDate) > 0) {
            throw new IllegalArgumentException("Invalid chronological order");
        }
        if (installationDate != null && decommissioningDate != null && installationDate.compareTo(decommissioningDate) > 0) {
            throw new IllegalArgumentException("Invalid chronological order");
        }
        if (installationDate != null && retirementDate != null && installationDate.compareTo(retirementDate) > 0) {
            throw new IllegalArgumentException("Invalid chronological order");
        }
        if (commissioningDate != null && decommissioningDate != null && commissioningDate.compareTo(decommissioningDate) > 0) {
            throw new IllegalArgumentException("Invalid chronological order");
        }
        if (commissioningDate != null && retirementDate != null && commissioningDate.compareTo(retirementDate) > 0) {
            throw new IllegalArgumentException("Invalid chronological order");
        }
        if (decommissioningDate != null && retirementDate != null && decommissioningDate.compareTo(retirementDate) > 0) {
            throw new IllegalArgumentException("Invalid chronological order");
        }
        if (parentFacility == this) {
            throw new IllegalArgumentException("Facility cannot contain itself");
        }
        this.code = code;
        this.name = name;
        this.nominalCapacity = nominalCapacity;
        this.installationDate = installationDate;
        this.commissioningDate = commissioningDate;
        this.decommissioningDate = decommissioningDate;
        this.retirementDate = retirementDate;
        this.locationId = locationId;
        this.ownerOrganizationUnitId = ownerOrganizationUnitId;
        this.managerOrganizationUnitId = managerOrganizationUnitId;
        this.supplierPartyId = supplierPartyId;
        this.facilityType = facilityType;
        this.assetStatus = assetStatus;
        this.parentFacility = parentFacility;
    }
}
