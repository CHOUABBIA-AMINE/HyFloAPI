/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : PipelineSegment
 * @CreatedOn   : 11-28-2026
 * @UpdatedOn   : 11-28-2026
 *
 * @Type        : Class
 * @Layer       : Model
 * @Module      : Modules / Engineering / Topology
 * @Package     : dz.sh.hyflo.modules.engineering.topology.domain.model
 *
 * @Description : Persists owner-controlled PipelineSegment business data.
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
@Table(name = "T_30_01_08", uniqueConstraints = {@UniqueConstraint(name = "T_30_01_08_UK_01", columnNames = {"F_20", "F_01"})})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PipelineSegment {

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

    @Column(name = "F_03", nullable = false, updatable = true, precision = 19, scale = 6)
    private BigDecimal outsideDiameterMm;

    @Column(name = "F_04", nullable = false, updatable = true, precision = 19, scale = 6)
    private BigDecimal wallThicknessMm;

    @Column(name = "F_05", nullable = false, updatable = true, precision = 19, scale = 6)
    private BigDecimal lengthKm;

    @Column(name = "F_06", nullable = true, updatable = true, precision = 19, scale = 6)
    private BigDecimal roughnessMm;

    @Column(name = "F_07", nullable = false, updatable = true, precision = 19, scale = 6)
    private BigDecimal startPointKm;

    @Column(name = "F_08", nullable = false, updatable = true, precision = 19, scale = 6)
    private BigDecimal endPointKm;

    @Column(name = "F_09", nullable = true, updatable = true)
    private LocalDate installationDate;

    @Column(name = "F_10", nullable = true, updatable = true)
    private LocalDate commissioningDate;

    @Column(name = "F_11", nullable = true, updatable = true)
    private LocalDate decommissioningDate;

    @Column(name = "F_12", nullable = true, updatable = true)
    private LocalDate retirementDate;

    @Size(max = 64)
    @Column(name = "F_13", nullable = true, updatable = true, length = 64)
    private String terrainType;

    @Column(name = "F_14", nullable = true, updatable = true)
    private Long managerOrganizationUnitId;

    @Column(name = "F_15", nullable = true, updatable = false)
    private Long constructionMaterialId;

    @Column(name = "F_16", nullable = true, updatable = false)
    private Long exteriorCoatingId;

    @Column(name = "F_17", nullable = true, updatable = false)
    private Long interiorCoatingId;

    @Column(name = "F_18", nullable = true, updatable = true)
    private Long departureFacilityId;

    @Column(name = "F_19", nullable = true, updatable = true)
    private Long arrivalFacilityId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_20", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_30_01_08_FK_01"))
    private Pipeline pipeline;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_21", referencedColumnName = "F_00", nullable = false, updatable = true, foreignKey = @ForeignKey(name = "T_30_01_08_FK_02"))
    private OperationalStatus operationalStatus;

    public PipelineSegment(String code, String name, BigDecimal outsideDiameterMm, BigDecimal wallThicknessMm, BigDecimal lengthKm, BigDecimal roughnessMm, BigDecimal startPointKm, BigDecimal endPointKm, LocalDate installationDate, LocalDate commissioningDate, LocalDate decommissioningDate, LocalDate retirementDate, String terrainType, Long managerOrganizationUnitId, Long constructionMaterialId, Long exteriorCoatingId, Long interiorCoatingId, Long departureFacilityId, Long arrivalFacilityId, Pipeline pipeline, OperationalStatus operationalStatus) {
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
        if (lengthKm == null) {
            throw new IllegalArgumentException("lengthKm is required");
        }
        if (lengthKm != null && (lengthKm.stripTrailingZeros().scale() > 6 || lengthKm.precision() - lengthKm.scale() > 13)) {
            throw new IllegalArgumentException("Value exceeds storage precision for lengthKm");
        }
        if (roughnessMm != null && (roughnessMm.stripTrailingZeros().scale() > 6 || roughnessMm.precision() - roughnessMm.scale() > 13)) {
            throw new IllegalArgumentException("Value exceeds storage precision for roughnessMm");
        }
        if (startPointKm == null) {
            throw new IllegalArgumentException("startPointKm is required");
        }
        if (startPointKm != null && (startPointKm.stripTrailingZeros().scale() > 6 || startPointKm.precision() - startPointKm.scale() > 13)) {
            throw new IllegalArgumentException("Value exceeds storage precision for startPointKm");
        }
        if (endPointKm == null) {
            throw new IllegalArgumentException("endPointKm is required");
        }
        if (endPointKm != null && (endPointKm.stripTrailingZeros().scale() > 6 || endPointKm.precision() - endPointKm.scale() > 13)) {
            throw new IllegalArgumentException("Value exceeds storage precision for endPointKm");
        }
        if (terrainType != null) {
            terrainType = terrainType.strip().toUpperCase(Locale.ROOT);
        }
        if (terrainType != null && (terrainType.isBlank() || terrainType.length() > 64)) {
            throw new IllegalArgumentException("Invalid terrainType");
        }
        if (terrainType != null && !terrainType.matches("[A-Z][A-Z0-9_.-]{0,63}")) {
            throw new IllegalArgumentException("Invalid stable terrainType");
        }
        if (managerOrganizationUnitId != null && managerOrganizationUnitId <= 0) {
            throw new IllegalArgumentException("Invalid managerOrganizationUnitId");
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
        if (pipeline == null) {
            throw new IllegalArgumentException("pipeline is required");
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
        if (lengthKm != null && lengthKm.signum() <= 0) {
            throw new IllegalArgumentException("Expected positive lengthKm");
        }
        if (wallThicknessMm.multiply(BigDecimal.valueOf(2)).compareTo(outsideDiameterMm) >= 0) {
            throw new IllegalArgumentException("Wall thickness leaves no internal diameter");
        }
        if (roughnessMm != null && roughnessMm.signum() < 0) {
            throw new IllegalArgumentException("Expected nonnegative roughnessMm");
        }
        if (startPointKm != null && startPointKm.signum() < 0) {
            throw new IllegalArgumentException("Expected nonnegative startPointKm");
        }
        if (endPointKm.compareTo(startPointKm) <= 0 || endPointKm.compareTo(pipeline.getLengthKm()) > 0) {
            throw new IllegalArgumentException("Invalid segment chainage");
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
        this.outsideDiameterMm = outsideDiameterMm;
        this.wallThicknessMm = wallThicknessMm;
        this.lengthKm = lengthKm;
        this.roughnessMm = roughnessMm;
        this.startPointKm = startPointKm;
        this.endPointKm = endPointKm;
        this.installationDate = installationDate;
        this.commissioningDate = commissioningDate;
        this.decommissioningDate = decommissioningDate;
        this.retirementDate = retirementDate;
        this.terrainType = terrainType;
        this.managerOrganizationUnitId = managerOrganizationUnitId;
        this.constructionMaterialId = constructionMaterialId;
        this.exteriorCoatingId = exteriorCoatingId;
        this.interiorCoatingId = interiorCoatingId;
        this.departureFacilityId = departureFacilityId;
        this.arrivalFacilityId = arrivalFacilityId;
        this.pipeline = pipeline;
        this.operationalStatus = operationalStatus;
    }

    public void amendProfile(String name, String terrainType) {
        var checked = new PipelineSegment(
                code, name, outsideDiameterMm, wallThicknessMm, lengthKm, roughnessMm, startPointKm, endPointKm,
                installationDate, commissioningDate, decommissioningDate, retirementDate, terrainType,
                managerOrganizationUnitId, constructionMaterialId, exteriorCoatingId, interiorCoatingId,
                departureFacilityId, arrivalFacilityId, pipeline, operationalStatus);
        this.name = checked.name;
        this.terrainType = checked.terrainType;
    }

    public void reviseTechnical(BigDecimal outsideDiameterMm, BigDecimal wallThicknessMm, BigDecimal lengthKm, BigDecimal roughnessMm) {
        var checked = new PipelineSegment(
                code, name, outsideDiameterMm, wallThicknessMm, lengthKm, roughnessMm, startPointKm, endPointKm,
                installationDate, commissioningDate, decommissioningDate, retirementDate, terrainType,
                managerOrganizationUnitId, constructionMaterialId, exteriorCoatingId, interiorCoatingId,
                departureFacilityId, arrivalFacilityId, pipeline, operationalStatus);
        this.outsideDiameterMm = checked.outsideDiameterMm;
        this.wallThicknessMm = checked.wallThicknessMm;
        this.lengthKm = checked.lengthKm;
        this.roughnessMm = checked.roughnessMm;
    }

    public void correctChainage(BigDecimal startPointKm, BigDecimal endPointKm) {
        var checked = new PipelineSegment(
                code, name, outsideDiameterMm, wallThicknessMm, lengthKm, roughnessMm, startPointKm, endPointKm,
                installationDate, commissioningDate, decommissioningDate, retirementDate, terrainType,
                managerOrganizationUnitId, constructionMaterialId, exteriorCoatingId, interiorCoatingId,
                departureFacilityId, arrivalFacilityId, pipeline, operationalStatus);
        this.startPointKm = checked.startPointKm;
        this.endPointKm = checked.endPointKm;
    }

    public void changeEndpoints(Long departureFacilityId, Long arrivalFacilityId) {
        var checked = new PipelineSegment(
                code, name, outsideDiameterMm, wallThicknessMm, lengthKm, roughnessMm, startPointKm, endPointKm,
                installationDate, commissioningDate, decommissioningDate, retirementDate, terrainType,
                managerOrganizationUnitId, constructionMaterialId, exteriorCoatingId, interiorCoatingId,
                departureFacilityId, arrivalFacilityId, pipeline, operationalStatus);
        this.departureFacilityId = checked.departureFacilityId;
        this.arrivalFacilityId = checked.arrivalFacilityId;
    }

    public void assignManager(Long managerOrganizationUnitId) {
        var checked = new PipelineSegment(
                code, name, outsideDiameterMm, wallThicknessMm, lengthKm, roughnessMm, startPointKm, endPointKm,
                installationDate, commissioningDate, decommissioningDate, retirementDate, terrainType,
                managerOrganizationUnitId, constructionMaterialId, exteriorCoatingId, interiorCoatingId,
                departureFacilityId, arrivalFacilityId, pipeline, operationalStatus);
        this.managerOrganizationUnitId = checked.managerOrganizationUnitId;
    }

    public void changeStatus(OperationalStatus operationalStatus) {
        var checked = new PipelineSegment(
                code, name, outsideDiameterMm, wallThicknessMm, lengthKm, roughnessMm, startPointKm, endPointKm,
                installationDate, commissioningDate, decommissioningDate, retirementDate, terrainType,
                managerOrganizationUnitId, constructionMaterialId, exteriorCoatingId, interiorCoatingId,
                departureFacilityId, arrivalFacilityId, pipeline, operationalStatus);
        this.operationalStatus = checked.operationalStatus;
    }

    public void recordLifecycle(LocalDate installationDate, LocalDate commissioningDate, LocalDate decommissioningDate,
                LocalDate retirementDate) {
        var checked = new PipelineSegment(
                code, name, outsideDiameterMm, wallThicknessMm, lengthKm, roughnessMm, startPointKm, endPointKm,
                installationDate, commissioningDate, decommissioningDate, retirementDate, terrainType,
                managerOrganizationUnitId, constructionMaterialId, exteriorCoatingId, interiorCoatingId,
                departureFacilityId, arrivalFacilityId, pipeline, operationalStatus);
        this.installationDate = checked.installationDate;
        this.commissioningDate = checked.commissioningDate;
        this.decommissioningDate = checked.decommissioningDate;
        this.retirementDate = checked.retirementDate;
    }
}
