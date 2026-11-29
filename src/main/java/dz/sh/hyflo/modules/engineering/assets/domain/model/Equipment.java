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
    @Column(name = "F_02", nullable = false, updatable = false, length = 160)
    private String name;

    @Size(max = 160)
    @Column(name = "F_03", nullable = true, updatable = false, length = 160)
    private String serialNumber;

    @Size(max = 160)
    @Column(name = "F_04", nullable = true, updatable = false, length = 160)
    private String batchNumber;

    @Size(max = 160)
    @Column(name = "F_05", nullable = true, updatable = false, length = 160)
    private String modelNumber;

    @Column(name = "F_06", nullable = true, updatable = false)
    private LocalDate manufacturingDate;

    @Column(name = "F_07", nullable = true, updatable = false)
    private LocalDate decommissioningDate;

    @Column(name = "F_08", nullable = true, updatable = false)
    private LocalDate retirementDate;

    @Column(name = "F_09", nullable = true, updatable = false)
    private Long manufacturerPartyId;

    @Column(name = "F_10", nullable = false, updatable = false)
    private Long ownerOrganizationUnitId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_11", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_30_02_05_FK_01"))
    private EquipmentType equipmentType;

    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "F_12", referencedColumnName = "F_00", nullable = true, updatable = false, foreignKey = @ForeignKey(name = "T_30_02_05_FK_02"))
    private EquipmentModel equipmentModel;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_13", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_30_02_05_FK_03"))
    private AssetStatus assetStatus;

    public Equipment(String code, String name, String serialNumber, String batchNumber, String modelNumber, LocalDate manufacturingDate, LocalDate decommissioningDate, LocalDate retirementDate, Long manufacturerPartyId, Long ownerOrganizationUnitId, EquipmentType equipmentType, EquipmentModel equipmentModel, AssetStatus assetStatus) {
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
        if (modelNumber != null && (modelNumber.isBlank() || modelNumber.length() > 160)) {
            throw new IllegalArgumentException("Invalid modelNumber");
        }
        if (manufacturerPartyId != null && manufacturerPartyId <= 0) {
            throw new IllegalArgumentException("Invalid manufacturerPartyId");
        }
        if (ownerOrganizationUnitId == null || ownerOrganizationUnitId <= 0) {
            throw new IllegalArgumentException("Invalid ownerOrganizationUnitId");
        }
        if (equipmentType == null) {
            throw new IllegalArgumentException("equipmentType is required");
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
        if (equipmentModel != null && !(equipmentType == equipmentModel.getEquipmentType() || (equipmentType.getId() != null && equipmentType.getId().equals(equipmentModel.getEquipmentType().getId())))) {
            throw new IllegalArgumentException("Equipment model has a different type");
        }
        if (equipmentModel != null && manufacturerPartyId != null && !manufacturerPartyId.equals(equipmentModel.getManufacturerPartyId())) {
            throw new IllegalArgumentException("Equipment manufacturer disagrees with model");
        }
        if (equipmentModel != null && modelNumber != null
                && !modelNumber.equals(equipmentModel.getModelNumber())) {
            throw new IllegalArgumentException("Equipment model number disagrees with model");
        }
        this.code = code;
        this.name = name;
        this.serialNumber = serialNumber;
        this.batchNumber = batchNumber;
        this.modelNumber = equipmentModel == null ? modelNumber : null;
        this.manufacturingDate = manufacturingDate;
        this.decommissioningDate = decommissioningDate;
        this.retirementDate = retirementDate;
        this.manufacturerPartyId = equipmentModel == null ? manufacturerPartyId : null;
        this.ownerOrganizationUnitId = ownerOrganizationUnitId;
        this.equipmentType = equipmentType;
        this.equipmentModel = equipmentModel;
        this.assetStatus = assetStatus;
    }

    public String getModelNumber() {
        return equipmentModel == null ? modelNumber : equipmentModel.getModelNumber();
    }

    public Long getManufacturerPartyId() {
        return equipmentModel == null ? manufacturerPartyId : equipmentModel.getManufacturerPartyId();
    }

    public EquipmentType getEquipmentType() {
        return equipmentModel == null ? equipmentType : equipmentModel.getEquipmentType();
    }
}
