/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : Equipment
 * @CreatedOn   : 11-28-2026
 * @UpdatedOn   : 11-28-2026
 *
 * @Type        : Class
 * @Layer       : Model
 * @Module      : Modules / Engineering / Assets
 * @Package     : dz.sh.hyflo.modules.engineering.assets.domain.model
 *
 * @Description : Persists owner-controlled Equipment business data.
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
@Table(name = "T_30_02_05", uniqueConstraints = {@UniqueConstraint(name = "T_30_02_05_UK_01", columnNames = {"F_01"})})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Equipment {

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

    @Size(max = 160)
    @Column(name = "F_03", nullable = true, updatable = true, length = 160)
    private String serialNumber;

    @Size(max = 160)
    @Column(name = "F_04", nullable = true, updatable = true, length = 160)
    private String batchNumber;

    @Column(name = "F_05", nullable = true, updatable = true)
    private LocalDate manufacturingDate;

    @Column(name = "F_06", nullable = true, updatable = true)
    private LocalDate decommissioningDate;

    @Column(name = "F_07", nullable = true, updatable = true)
    private LocalDate retirementDate;

    @Column(name = "F_08", nullable = false, updatable = true)
    private Long ownerOrganizationUnitId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_09", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_30_02_05_FK_01"))
    private EquipmentModel equipmentModel;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_10", referencedColumnName = "F_00", nullable = false, updatable = true, foreignKey = @ForeignKey(name = "T_30_02_05_FK_02"))
    private AssetStatus assetStatus;

    @jakarta.persistence.Version
    @Column(name = "A_01", nullable = false)
    private long version;

    public Equipment(String code, String name, String serialNumber, String batchNumber, LocalDate manufacturingDate, LocalDate decommissioningDate, LocalDate retirementDate, Long ownerOrganizationUnitId, EquipmentModel equipmentModel, AssetStatus assetStatus) {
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
        if (serialNumber != null && (serialNumber.isBlank() || serialNumber.length() > 160)) {
            throw new IllegalArgumentException("Invalid serialNumber");
        }
        if (batchNumber != null && (batchNumber.isBlank() || batchNumber.length() > 160)) {
            throw new IllegalArgumentException("Invalid batchNumber");
        }
        if (ownerOrganizationUnitId == null || ownerOrganizationUnitId <= 0) {
            throw new IllegalArgumentException("Invalid ownerOrganizationUnitId");
        }
        if (equipmentModel == null) {
            throw new IllegalArgumentException("equipmentModel is required");
        }
        if (assetStatus == null) {
            throw new IllegalArgumentException("assetStatus is required");
        }
        if (manufacturingDate != null && decommissioningDate != null && manufacturingDate.compareTo(decommissioningDate) > 0) {
            throw new IllegalArgumentException("Invalid chronological order");
        }
        if (manufacturingDate != null && retirementDate != null && manufacturingDate.compareTo(retirementDate) > 0) {
            throw new IllegalArgumentException("Invalid chronological order");
        }
        if (decommissioningDate != null && retirementDate != null && decommissioningDate.compareTo(retirementDate) > 0) {
            throw new IllegalArgumentException("Invalid chronological order");
        }
        this.code = code;
        this.name = name;
        this.serialNumber = serialNumber;
        this.batchNumber = batchNumber;
        this.manufacturingDate = manufacturingDate;
        this.decommissioningDate = decommissioningDate;
        this.retirementDate = retirementDate;
        this.ownerOrganizationUnitId = ownerOrganizationUnitId;
        this.equipmentModel = equipmentModel;
        this.assetStatus = assetStatus;
    }

    public String getModelNumber() {
        return equipmentModel.getModelNumber();
    }

    public Long getManufacturerPartyId() {
        return equipmentModel.getManufacturerPartyId();
    }

    public EquipmentType getEquipmentType() {
        return equipmentModel.getEquipmentType();
    }

    public void correctProfile(String name, String serial, String batch, LocalDate manufactured) {
        new Equipment(code, name, serial, batch, manufactured, decommissioningDate, retirementDate,
                ownerOrganizationUnitId, equipmentModel, assetStatus);
        this.name = name;
        serialNumber = serial;
        batchNumber = batch;
        manufacturingDate = manufactured;
    }

    public void correctOwner(long unit) {
        if (unit <= 0) throw new IllegalArgumentException();
        ownerOrganizationUnitId = unit;
    }

    public void recordLifecycle(LocalDate decommission, LocalDate retirement) {
        new Equipment(code, name, serialNumber, batchNumber, manufacturingDate, decommission, retirement,
                ownerOrganizationUnitId, equipmentModel, assetStatus);
        decommissioningDate = decommission;
        retirementDate = retirement;
    }

    public void changeStatus(AssetStatus next) {
        if (next == null || !next.isActive()) throw new IllegalArgumentException();
        assetStatus = next;
    }
}
