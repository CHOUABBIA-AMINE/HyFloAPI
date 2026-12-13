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

    /** Storage unit for designCapacity and operatingCapacity. */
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
    @Column(name = "F_02", nullable = false, updatable = true, length = 160)
    private String name;

    @Size(max = 160)
    @NotBlank
    @Column(name = "F_03", nullable = false, updatable = true, length = 160)
    private String nominalDiameter;

    @Size(max = 160)
    @Column(name = "F_04", nullable = true, updatable = true, length = 160)
    private String nominalThickness;

    @Column(name = "F_05", nullable = false, updatable = true, precision = 19, scale = 6)
    private BigDecimal lengthKm;

    @Size(max = 160)
    @Column(name = "F_06", nullable = true, updatable = true, length = 160)
    private String nominalRoughness;

    @Column(name = "F_07", nullable = true, updatable = true, precision = 19, scale = 6)
    private BigDecimal designMaxPressureBarAbsolute;

    @Column(name = "F_08", nullable = true, updatable = true, precision = 19, scale = 6)
    private BigDecimal designMinPressureBarAbsolute;

    @Column(name = "F_09", nullable = true, updatable = true, precision = 19, scale = 6)
    private BigDecimal operatingMaxPressureBarAbsolute;

    @Column(name = "F_10", nullable = true, updatable = true, precision = 19, scale = 6)
    private BigDecimal operatingMinPressureBarAbsolute;

    @Column(name = "F_11", nullable = true, updatable = true, precision = 19, scale = 6)
    private BigDecimal designCapacity;

    @Column(name = "F_12", nullable = true, updatable = true, precision = 19, scale = 6)
    private BigDecimal operatingCapacity;

    @Column(name = "F_13", nullable = true, updatable = true)
    private LocalDate installationDate;

    @Column(name = "F_14", nullable = true, updatable = true)
    private LocalDate commissioningDate;

    @Column(name = "F_15", nullable = true, updatable = true)
    private LocalDate decommissioningDate;

    @Column(name = "F_16", nullable = true, updatable = true)
    private LocalDate retirementDate;

    @Size(max = 160)
    @Column(name = "F_17", nullable = true, updatable = true, length = 160)
    private String nominalConstructionMaterial;

    @Column(name = "F_18", nullable = false, updatable = true)
    private Long ownerOrganizationUnitId;

    @Column(name = "F_19", nullable = true, updatable = true)
    private Long departureFacilityId;

    @Column(name = "F_20", nullable = true, updatable = true)
    private Long arrivalFacilityId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_21", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_30_01_07_FK_01"))
    private PipelineSystem pipelineSystem;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_22", referencedColumnName = "F_00", nullable = false, updatable = true, foreignKey = @ForeignKey(name = "T_30_01_07_FK_02"))
    private PipelineType pipelineType;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_23", referencedColumnName = "F_00", nullable = false, updatable = true, foreignKey = @ForeignKey(name = "T_30_01_07_FK_03"))
    private OperationalStatus operationalStatus;

    public Pipeline(String code, String name, String nominalDiameter, String nominalThickness, BigDecimal lengthKm, String nominalRoughness, BigDecimal designMaxPressureBarAbsolute, BigDecimal designMinPressureBarAbsolute, BigDecimal operatingMaxPressureBarAbsolute, BigDecimal operatingMinPressureBarAbsolute, BigDecimal designCapacity, BigDecimal operatingCapacity, LocalDate installationDate, LocalDate commissioningDate, LocalDate decommissioningDate, LocalDate retirementDate, String nominalConstructionMaterial, Long ownerOrganizationUnitId, Long departureFacilityId, Long arrivalFacilityId, PipelineSystem pipelineSystem, PipelineType pipelineType, OperationalStatus operationalStatus) {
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
        if (nominalDiameter == null || (nominalDiameter.isBlank() || nominalDiameter.length() > 160)) {
            throw new IllegalArgumentException("Invalid nominalDiameter");
        }
        if (nominalThickness != null && (nominalThickness.isBlank() || nominalThickness.length() > 160)) {
            throw new IllegalArgumentException("Invalid nominalThickness");
        }
        if (nominalRoughness != null && (nominalRoughness.isBlank() || nominalRoughness.length() > 160)) {
            throw new IllegalArgumentException("Invalid nominalRoughness");
        }
        if (lengthKm == null) {
            throw new IllegalArgumentException("lengthKm is required");
        }
        if (lengthKm != null && (lengthKm.stripTrailingZeros().scale() > 6 || lengthKm.precision() - lengthKm.scale() > 13)) {
            throw new IllegalArgumentException("Value exceeds storage precision for lengthKm");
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
        if (nominalConstructionMaterial != null
                && (nominalConstructionMaterial.isBlank() || nominalConstructionMaterial.length() > 160)) {
            throw new IllegalArgumentException("Invalid nominalConstructionMaterial");
        }
        if (ownerOrganizationUnitId == null || ownerOrganizationUnitId <= 0) {
            throw new IllegalArgumentException("Invalid ownerOrganizationUnitId");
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
        if (lengthKm != null && lengthKm.signum() <= 0) {
            throw new IllegalArgumentException("Expected positive lengthKm");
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
        if ((operatingMinPressureBarAbsolute != null && designMaxPressureBarAbsolute != null
                && operatingMinPressureBarAbsolute.compareTo(designMaxPressureBarAbsolute) > 0)
                || (operatingMaxPressureBarAbsolute != null && designMinPressureBarAbsolute != null
                && operatingMaxPressureBarAbsolute.compareTo(designMinPressureBarAbsolute) < 0)) {
            throw new IllegalArgumentException("Operating pressure outside design range");
        }
        this.code = code;
        this.name = name;
        this.nominalDiameter = nominalDiameter;
        this.nominalThickness = nominalThickness;
        this.lengthKm = lengthKm;
        this.nominalRoughness = nominalRoughness;
        this.designMaxPressureBarAbsolute = designMaxPressureBarAbsolute;
        this.designMinPressureBarAbsolute = designMinPressureBarAbsolute;
        this.operatingMaxPressureBarAbsolute = operatingMaxPressureBarAbsolute;
        this.operatingMinPressureBarAbsolute = operatingMinPressureBarAbsolute;
        this.designCapacity = designCapacity;
        this.operatingCapacity = operatingCapacity;
        this.installationDate = installationDate;
        this.commissioningDate = commissioningDate;
        this.decommissioningDate = decommissioningDate;
        this.retirementDate = retirementDate;
        this.nominalConstructionMaterial = nominalConstructionMaterial;
        this.ownerOrganizationUnitId = ownerOrganizationUnitId;
        this.departureFacilityId = departureFacilityId;
        this.arrivalFacilityId = arrivalFacilityId;
        this.pipelineSystem = pipelineSystem;
        this.pipelineType = pipelineType;
        this.operationalStatus = operationalStatus;
    }

    public void amendProfile(String name, PipelineType pipelineType) {
        var checked = new Pipeline(
                code, name, nominalDiameter, nominalThickness, lengthKm, nominalRoughness, designMaxPressureBarAbsolute,
                designMinPressureBarAbsolute, operatingMaxPressureBarAbsolute,
                operatingMinPressureBarAbsolute, designCapacity, operatingCapacity, installationDate,
                commissioningDate, decommissioningDate, retirementDate, nominalConstructionMaterial,
                ownerOrganizationUnitId, departureFacilityId, arrivalFacilityId, pipelineSystem,
                pipelineType, operationalStatus);
        this.name = checked.name;
        this.pipelineType = checked.pipelineType;
    }

    public void reviseTechnical(String nominalDiameter, String nominalThickness, String nominalRoughness,
                String nominalConstructionMaterial, BigDecimal lengthKm,
                BigDecimal designMaxPressureBarAbsolute, BigDecimal designMinPressureBarAbsolute,
                BigDecimal operatingMaxPressureBarAbsolute, BigDecimal operatingMinPressureBarAbsolute,
                BigDecimal designCapacity, BigDecimal operatingCapacity) {
        var checked = new Pipeline(
                code, name, nominalDiameter, nominalThickness, lengthKm, nominalRoughness, designMaxPressureBarAbsolute,
                designMinPressureBarAbsolute, operatingMaxPressureBarAbsolute,
                operatingMinPressureBarAbsolute, designCapacity, operatingCapacity, installationDate,
                commissioningDate, decommissioningDate, retirementDate, nominalConstructionMaterial,
                ownerOrganizationUnitId, departureFacilityId, arrivalFacilityId, pipelineSystem,
                pipelineType, operationalStatus);
        this.nominalDiameter = checked.nominalDiameter;
        this.nominalThickness = checked.nominalThickness;
        this.nominalRoughness = checked.nominalRoughness;
        this.nominalConstructionMaterial = checked.nominalConstructionMaterial;
        this.lengthKm = checked.lengthKm;
        this.designMaxPressureBarAbsolute = checked.designMaxPressureBarAbsolute;
        this.designMinPressureBarAbsolute = checked.designMinPressureBarAbsolute;
        this.operatingMaxPressureBarAbsolute = checked.operatingMaxPressureBarAbsolute;
        this.operatingMinPressureBarAbsolute = checked.operatingMinPressureBarAbsolute;
        this.designCapacity = checked.designCapacity;
        this.operatingCapacity = checked.operatingCapacity;
    }

    public void changeEndpoints(Long departureFacilityId, Long arrivalFacilityId) {
        var checked = new Pipeline(
                code, name, nominalDiameter, nominalThickness, lengthKm, nominalRoughness, designMaxPressureBarAbsolute,
                designMinPressureBarAbsolute, operatingMaxPressureBarAbsolute,
                operatingMinPressureBarAbsolute, designCapacity, operatingCapacity, installationDate,
                commissioningDate, decommissioningDate, retirementDate, nominalConstructionMaterial,
                ownerOrganizationUnitId, departureFacilityId, arrivalFacilityId, pipelineSystem,
                pipelineType, operationalStatus);
        this.departureFacilityId = checked.departureFacilityId;
        this.arrivalFacilityId = checked.arrivalFacilityId;
    }

    public void correctOwnership(Long ownerOrganizationUnitId) {
        var checked = new Pipeline(
                code, name, nominalDiameter, nominalThickness, lengthKm, nominalRoughness, designMaxPressureBarAbsolute,
                designMinPressureBarAbsolute, operatingMaxPressureBarAbsolute,
                operatingMinPressureBarAbsolute, designCapacity, operatingCapacity, installationDate,
                commissioningDate, decommissioningDate, retirementDate, nominalConstructionMaterial,
                ownerOrganizationUnitId, departureFacilityId, arrivalFacilityId, pipelineSystem,
                pipelineType, operationalStatus);
        this.ownerOrganizationUnitId = checked.ownerOrganizationUnitId;
    }

    public void changeStatus(OperationalStatus operationalStatus) {
        var checked = new Pipeline(
                code, name, nominalDiameter, nominalThickness, lengthKm, nominalRoughness, designMaxPressureBarAbsolute,
                designMinPressureBarAbsolute, operatingMaxPressureBarAbsolute,
                operatingMinPressureBarAbsolute, designCapacity, operatingCapacity, installationDate,
                commissioningDate, decommissioningDate, retirementDate, nominalConstructionMaterial,
                ownerOrganizationUnitId, departureFacilityId, arrivalFacilityId, pipelineSystem,
                pipelineType, operationalStatus);
        this.operationalStatus = checked.operationalStatus;
    }

    public void recordLifecycle(LocalDate installationDate, LocalDate commissioningDate, LocalDate decommissioningDate,
                LocalDate retirementDate) {
        var checked = new Pipeline(
                code, name, nominalDiameter, nominalThickness, lengthKm, nominalRoughness, designMaxPressureBarAbsolute,
                designMinPressureBarAbsolute, operatingMaxPressureBarAbsolute,
                operatingMinPressureBarAbsolute, designCapacity, operatingCapacity, installationDate,
                commissioningDate, decommissioningDate, retirementDate, nominalConstructionMaterial,
                ownerOrganizationUnitId, departureFacilityId, arrivalFacilityId, pipelineSystem,
                pipelineType, operationalStatus);
        this.installationDate = checked.installationDate;
        this.commissioningDate = checked.commissioningDate;
        this.decommissioningDate = checked.decommissioningDate;
        this.retirementDate = checked.retirementDate;
    }
}
