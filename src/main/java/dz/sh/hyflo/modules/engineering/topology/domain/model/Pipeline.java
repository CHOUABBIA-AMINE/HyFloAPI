/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : Pipeline
 * @CreatedOn   : 11-28-2026
 * @UpdatedOn   : 11-28-2026
 *
 * @Type        : Class
 * @Layer       : Model
 * @Module      : Modules / Engineering / Topology
 * @Package     : dz.sh.hyflo.modules.engineering.topology.domain.model
 *
 * @Description : Persists owner-controlled Pipeline business data.
 */

package dz.sh.hyflo.modules.engineering.topology.domain.model;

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
@Table(name = "T_30_01_07", uniqueConstraints = {@UniqueConstraint(name = "T_30_01_07_UK_01", columnNames = {"F_01"})})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Pipeline {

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
    @NotBlank
    @Column(name = "F_03", nullable = false, updatable = false, length = 160)
    private String nominalDiameter;

    @Size(max = 160)
    @Column(name = "F_04", nullable = true, updatable = false, length = 160)
    private String nominalThicknessDesignation;

    @Column(name = "F_05", nullable = false, updatable = false, precision = 19, scale = 6)
    private BigDecimal outsideDiameterMm;

    @Column(name = "F_06", nullable = false, updatable = false, precision = 19, scale = 6)
    private BigDecimal wallThicknessMm;

    @Column(name = "F_07", nullable = false, updatable = false, precision = 19, scale = 6)
    private BigDecimal lengthM;

    @Column(name = "F_08", nullable = true, updatable = false, precision = 19, scale = 6)
    private BigDecimal roughnessMm;

    @Column(name = "F_09", nullable = true, updatable = false, precision = 19, scale = 6)
    private BigDecimal designMaxPressureBarAbsolute;

    @Column(name = "F_10", nullable = true, updatable = false, precision = 19, scale = 6)
    private BigDecimal designMinPressureBarAbsolute;

    @Column(name = "F_11", nullable = true, updatable = false, precision = 19, scale = 6)
    private BigDecimal operatingMaxPressureBarAbsolute;

    @Column(name = "F_12", nullable = true, updatable = false, precision = 19, scale = 6)
    private BigDecimal operatingMinPressureBarAbsolute;

    @Column(name = "F_13", nullable = true, updatable = false, precision = 19, scale = 6)
    private BigDecimal designCapacity;

    @Column(name = "F_14", nullable = true, updatable = false, precision = 19, scale = 6)
    private BigDecimal operatingCapacity;

    @Column(name = "F_15", nullable = true, updatable = false, precision = 19, scale = 6)
    private BigDecimal capacityReferenceTemperatureK;

    @Column(name = "F_16", nullable = true, updatable = false, precision = 19, scale = 6)
    private BigDecimal capacityReferencePressureBarAbsolute;

    @Column(name = "F_17", nullable = true, updatable = false)
    private LocalDate installationDate;

    @Column(name = "F_18", nullable = true, updatable = false)
    private LocalDate commissioningDate;

    @Column(name = "F_19", nullable = true, updatable = false)
    private LocalDate decommissioningDate;

    @Column(name = "F_20", nullable = true, updatable = false)
    private LocalDate retirementDate;

    @Column(name = "F_21", nullable = false, updatable = false)
    private Long ownerOrganizationUnitId;

    @Column(name = "F_22", nullable = true, updatable = false)
    private Long managerOrganizationUnitId;

    @Column(name = "F_23", nullable = true, updatable = false)
    private Long productId;

    @Column(name = "F_24", nullable = true, updatable = false)
    private Long capacityUnitId;

    @Column(name = "F_25", nullable = true, updatable = false)
    private Long constructionMaterialId;

    @Column(name = "F_26", nullable = true, updatable = false)
    private Long exteriorCoatingId;

    @Column(name = "F_27", nullable = true, updatable = false)
    private Long interiorCoatingId;

    @Column(name = "F_28", nullable = true, updatable = false)
    private Long departureFacilityId;

    @Column(name = "F_29", nullable = true, updatable = false)
    private Long arrivalFacilityId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_30", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_30_01_07_FK_01"))
    private PipelineSystem pipelineSystem;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_31", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_30_01_07_FK_02"))
    private PipelineType pipelineType;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_32", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_30_01_07_FK_03"))
    private OperationalStatus operationalStatus;

    public Pipeline(String code, String name, String nominalDiameter, String nominalThicknessDesignation, BigDecimal outsideDiameterMm, BigDecimal wallThicknessMm, BigDecimal lengthM, BigDecimal roughnessMm, BigDecimal designMaxPressureBarAbsolute, BigDecimal designMinPressureBarAbsolute, BigDecimal operatingMaxPressureBarAbsolute, BigDecimal operatingMinPressureBarAbsolute, BigDecimal designCapacity, BigDecimal operatingCapacity, BigDecimal capacityReferenceTemperatureK, BigDecimal capacityReferencePressureBarAbsolute, LocalDate installationDate, LocalDate commissioningDate, LocalDate decommissioningDate, LocalDate retirementDate, Long ownerOrganizationUnitId, Long managerOrganizationUnitId, Long productId, Long capacityUnitId, Long constructionMaterialId, Long exteriorCoatingId, Long interiorCoatingId, Long departureFacilityId, Long arrivalFacilityId, PipelineSystem pipelineSystem, PipelineType pipelineType, OperationalStatus operationalStatus) {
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
        if (nominalDiameter == null || (nominalDiameter.isBlank() || nominalDiameter.length() > 160)) {
            throw new IllegalArgumentException("Invalid nominalDiameter");
        }
        if (nominalThicknessDesignation != null && (nominalThicknessDesignation.isBlank() || nominalThicknessDesignation.length() > 160)) {
            throw new IllegalArgumentException("Invalid nominalThicknessDesignation");
        }
        if (outsideDiameterMm == null) {
            throw new IllegalArgumentException("outsideDiameterMm is required");
        }
        if (outsideDiameterMm != null && (outsideDiameterMm.stripTrailingZeros().scale() > 6 || outsideDiameterMm.precision() - outsideDiameterMm.scale() > 13)) {
            throw new IllegalArgumentException("Value exceeds storage precision for outsideDiameterMm");
        }
        if (wallThicknessMm == null) {
            throw new IllegalArgumentException("wallThicknessMm is required");
        }
        if (wallThicknessMm != null && (wallThicknessMm.stripTrailingZeros().scale() > 6 || wallThicknessMm.precision() - wallThicknessMm.scale() > 13)) {
            throw new IllegalArgumentException("Value exceeds storage precision for wallThicknessMm");
        }
        if (lengthM == null) {
            throw new IllegalArgumentException("lengthM is required");
        }
        if (lengthM != null && (lengthM.stripTrailingZeros().scale() > 6 || lengthM.precision() - lengthM.scale() > 13)) {
            throw new IllegalArgumentException("Value exceeds storage precision for lengthM");
        }
        if (roughnessMm != null && (roughnessMm.stripTrailingZeros().scale() > 6 || roughnessMm.precision() - roughnessMm.scale() > 13)) {
            throw new IllegalArgumentException("Value exceeds storage precision for roughnessMm");
        }
        if (designMaxPressureBarAbsolute != null && (designMaxPressureBarAbsolute.stripTrailingZeros().scale() > 6 || designMaxPressureBarAbsolute.precision() - designMaxPressureBarAbsolute.scale() > 13)) {
            throw new IllegalArgumentException("Value exceeds storage precision for designMaxPressureBarAbsolute");
        }
        if (designMinPressureBarAbsolute != null && (designMinPressureBarAbsolute.stripTrailingZeros().scale() > 6 || designMinPressureBarAbsolute.precision() - designMinPressureBarAbsolute.scale() > 13)) {
            throw new IllegalArgumentException("Value exceeds storage precision for designMinPressureBarAbsolute");
        }
        if (operatingMaxPressureBarAbsolute != null && (operatingMaxPressureBarAbsolute.stripTrailingZeros().scale() > 6 || operatingMaxPressureBarAbsolute.precision() - operatingMaxPressureBarAbsolute.scale() > 13)) {
            throw new IllegalArgumentException("Value exceeds storage precision for operatingMaxPressureBarAbsolute");
        }
        if (operatingMinPressureBarAbsolute != null && (operatingMinPressureBarAbsolute.stripTrailingZeros().scale() > 6 || operatingMinPressureBarAbsolute.precision() - operatingMinPressureBarAbsolute.scale() > 13)) {
            throw new IllegalArgumentException("Value exceeds storage precision for operatingMinPressureBarAbsolute");
        }
        if (designCapacity != null && (designCapacity.stripTrailingZeros().scale() > 6 || designCapacity.precision() - designCapacity.scale() > 13)) {
            throw new IllegalArgumentException("Value exceeds storage precision for designCapacity");
        }
        if (operatingCapacity != null && (operatingCapacity.stripTrailingZeros().scale() > 6 || operatingCapacity.precision() - operatingCapacity.scale() > 13)) {
            throw new IllegalArgumentException("Value exceeds storage precision for operatingCapacity");
        }
        if (capacityReferenceTemperatureK != null && (capacityReferenceTemperatureK.stripTrailingZeros().scale() > 6 || capacityReferenceTemperatureK.precision() - capacityReferenceTemperatureK.scale() > 13)) {
            throw new IllegalArgumentException("Value exceeds storage precision for capacityReferenceTemperatureK");
        }
        if (capacityReferencePressureBarAbsolute != null && (capacityReferencePressureBarAbsolute.stripTrailingZeros().scale() > 6 || capacityReferencePressureBarAbsolute.precision() - capacityReferencePressureBarAbsolute.scale() > 13)) {
            throw new IllegalArgumentException("Value exceeds storage precision for capacityReferencePressureBarAbsolute");
        }
        if (ownerOrganizationUnitId == null || ownerOrganizationUnitId <= 0) {
            throw new IllegalArgumentException("Invalid ownerOrganizationUnitId");
        }
        if (managerOrganizationUnitId != null && managerOrganizationUnitId <= 0) {
            throw new IllegalArgumentException("Invalid managerOrganizationUnitId");
        }
        if (productId != null && productId <= 0) {
            throw new IllegalArgumentException("Invalid productId");
        }
        if (capacityUnitId != null && capacityUnitId <= 0) {
            throw new IllegalArgumentException("Invalid capacityUnitId");
        }
        if (constructionMaterialId != null && constructionMaterialId <= 0) {
            throw new IllegalArgumentException("Invalid constructionMaterialId");
        }
        if (exteriorCoatingId != null && exteriorCoatingId <= 0) {
            throw new IllegalArgumentException("Invalid exteriorCoatingId");
        }
        if (interiorCoatingId != null && interiorCoatingId <= 0) {
            throw new IllegalArgumentException("Invalid interiorCoatingId");
        }
        if (departureFacilityId != null && departureFacilityId <= 0) {
            throw new IllegalArgumentException("Invalid departureFacilityId");
        }
        if (arrivalFacilityId != null && arrivalFacilityId <= 0) {
            throw new IllegalArgumentException("Invalid arrivalFacilityId");
        }
        if (pipelineSystem == null) {
            throw new IllegalArgumentException("pipelineSystem is required");
        }
        if (pipelineType == null) {
            throw new IllegalArgumentException("pipelineType is required");
        }
        if (operationalStatus == null) {
            throw new IllegalArgumentException("operationalStatus is required");
        }
        if (outsideDiameterMm != null && outsideDiameterMm.signum() <= 0) {
            throw new IllegalArgumentException("Expected positive outsideDiameterMm");
        }
        if (wallThicknessMm != null && wallThicknessMm.signum() <= 0) {
            throw new IllegalArgumentException("Expected positive wallThicknessMm");
        }
        if (lengthM != null && lengthM.signum() <= 0) {
            throw new IllegalArgumentException("Expected positive lengthM");
        }
        if (wallThicknessMm.multiply(BigDecimal.valueOf(2)).compareTo(outsideDiameterMm) >= 0) {
            throw new IllegalArgumentException("Wall thickness leaves no internal diameter");
        }
        if (roughnessMm != null && roughnessMm.signum() < 0) {
            throw new IllegalArgumentException("Expected nonnegative roughnessMm");
        }
        if (designMaxPressureBarAbsolute != null && designMaxPressureBarAbsolute.signum() < 0) {
            throw new IllegalArgumentException("Expected nonnegative designMaxPressureBarAbsolute");
        }
        if (designMinPressureBarAbsolute != null && designMinPressureBarAbsolute.signum() < 0) {
            throw new IllegalArgumentException("Expected nonnegative designMinPressureBarAbsolute");
        }
        if (operatingMaxPressureBarAbsolute != null && operatingMaxPressureBarAbsolute.signum() < 0) {
            throw new IllegalArgumentException("Expected nonnegative operatingMaxPressureBarAbsolute");
        }
        if (operatingMinPressureBarAbsolute != null && operatingMinPressureBarAbsolute.signum() < 0) {
            throw new IllegalArgumentException("Expected nonnegative operatingMinPressureBarAbsolute");
        }
        if (designMinPressureBarAbsolute != null && designMaxPressureBarAbsolute != null && designMinPressureBarAbsolute.compareTo(designMaxPressureBarAbsolute) > 0) {
            throw new IllegalArgumentException("Invalid design pressure range");
        }
        if (operatingMinPressureBarAbsolute != null && operatingMaxPressureBarAbsolute != null && operatingMinPressureBarAbsolute.compareTo(operatingMaxPressureBarAbsolute) > 0) {
            throw new IllegalArgumentException("Invalid operating pressure range");
        }
        if (operatingMaxPressureBarAbsolute != null && designMaxPressureBarAbsolute != null && operatingMaxPressureBarAbsolute.compareTo(designMaxPressureBarAbsolute) > 0) {
            throw new IllegalArgumentException("Operating pressure exceeds design maximum");
        }
        if (designMinPressureBarAbsolute != null && operatingMinPressureBarAbsolute != null && designMinPressureBarAbsolute.compareTo(operatingMinPressureBarAbsolute) > 0) {
            throw new IllegalArgumentException("Operating pressure below design minimum");
        }
        if (designCapacity != null && designCapacity.signum() <= 0) {
            throw new IllegalArgumentException("Expected positive designCapacity");
        }
        if (operatingCapacity != null && operatingCapacity.signum() <= 0) {
            throw new IllegalArgumentException("Expected positive operatingCapacity");
        }
        if ((designCapacity != null || operatingCapacity != null) != (capacityUnitId != null)) {
            throw new IllegalArgumentException("Capacity requires a unit and vice versa");
        }
        if ((capacityReferenceTemperatureK == null) != (capacityReferencePressureBarAbsolute == null)) {
            throw new IllegalArgumentException("Capacity reference conditions must be paired");
        }
        if (capacityReferenceTemperatureK != null && capacityUnitId == null) {
            throw new IllegalArgumentException("Capacity reference conditions require a capacity");
        }
        if (capacityReferenceTemperatureK != null && capacityReferenceTemperatureK.signum() <= 0) {
            throw new IllegalArgumentException("Expected positive capacityReferenceTemperatureK");
        }
        if (capacityReferencePressureBarAbsolute != null && capacityReferencePressureBarAbsolute.signum() <= 0) {
            throw new IllegalArgumentException("Expected positive capacityReferencePressureBarAbsolute");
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
        this.code = code;
        this.name = name;
        this.nominalDiameter = nominalDiameter;
        this.nominalThicknessDesignation = nominalThicknessDesignation;
        this.outsideDiameterMm = outsideDiameterMm;
        this.wallThicknessMm = wallThicknessMm;
        this.lengthM = lengthM;
        this.roughnessMm = roughnessMm;
        this.designMaxPressureBarAbsolute = designMaxPressureBarAbsolute;
        this.designMinPressureBarAbsolute = designMinPressureBarAbsolute;
        this.operatingMaxPressureBarAbsolute = operatingMaxPressureBarAbsolute;
        this.operatingMinPressureBarAbsolute = operatingMinPressureBarAbsolute;
        this.designCapacity = designCapacity;
        this.operatingCapacity = operatingCapacity;
        this.capacityReferenceTemperatureK = capacityReferenceTemperatureK;
        this.capacityReferencePressureBarAbsolute = capacityReferencePressureBarAbsolute;
        this.installationDate = installationDate;
        this.commissioningDate = commissioningDate;
        this.decommissioningDate = decommissioningDate;
        this.retirementDate = retirementDate;
        this.ownerOrganizationUnitId = ownerOrganizationUnitId;
        this.managerOrganizationUnitId = managerOrganizationUnitId;
        this.productId = productId;
        this.capacityUnitId = capacityUnitId;
        this.constructionMaterialId = constructionMaterialId;
        this.exteriorCoatingId = exteriorCoatingId;
        this.interiorCoatingId = interiorCoatingId;
        this.departureFacilityId = departureFacilityId;
        this.arrivalFacilityId = arrivalFacilityId;
        this.pipelineSystem = pipelineSystem;
        this.pipelineType = pipelineType;
        this.operationalStatus = operationalStatus;
    }
}
