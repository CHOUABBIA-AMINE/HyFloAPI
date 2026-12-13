/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : PipelineSystem
 * @CreatedOn   : 11-28-2026
 * @UpdatedOn   : 11-28-2026
 *
 * @Type        : Class
 * @Layer       : Model
 * @Module      : Modules / Engineering / Topology
 * @Package     : dz.sh.hyflo.modules.engineering.topology.domain.model
 *
 * @Description : Persists owner-controlled PipelineSystem business data.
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
@Table(name = "T_30_01_06", uniqueConstraints = {@UniqueConstraint(name = "T_30_01_06_UK_01", columnNames = {"F_01"})})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PipelineSystem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "F_00")
    private Long id;

    @Size(max = 64)
    @NotBlank
    @Column(name = "F_01", nullable = false, updatable = false, length = 64)
    private String code;

    @Size(max = 120)
    @Column(name = "F_02", nullable = true, updatable = true, length = 120)
    private String nameAr;

    @Size(max = 120)
    @Column(name = "F_03", nullable = true, updatable = true, length = 120)
    private String nameFr;

    @Size(max = 120)
    @Column(name = "F_04", nullable = true, updatable = true, length = 120)
    private String nameEn;

    @Column(name = "F_05", nullable = true, updatable = true)
    private LocalDate commissioningDate;

    @Column(name = "F_06", nullable = true, updatable = true)
    private LocalDate retirementDate;

    @Column(name = "F_07", nullable = true, updatable = true)
    private Long productId;

    @Column(name = "F_08", nullable = false, updatable = true)
    private Long ownerOrganizationUnitId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_09", referencedColumnName = "F_00", nullable = false, updatable = true, foreignKey = @ForeignKey(name = "T_30_01_06_FK_01"))
    private PipelineSystemType pipelineSystemType;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_10", referencedColumnName = "F_00", nullable = false, updatable = true, foreignKey = @ForeignKey(name = "T_30_01_06_FK_02"))
    private OperationalStatus operationalStatus;

    @Version
    @Column(name = "A_01", nullable = false)
    private long version;

    public PipelineSystem(String code, String nameAr, String nameFr, String nameEn, LocalDate commissioningDate, LocalDate retirementDate, Long productId, Long ownerOrganizationUnitId, PipelineSystemType pipelineSystemType, OperationalStatus operationalStatus) {
        if (code != null) {
            code = code.strip().toUpperCase(Locale.ROOT);
        }
        if (code == null || (code.isBlank() || code.length() > 64)) {
            throw new IllegalArgumentException("Invalid code");
        }
        if (!code.matches("[A-Z][A-Z0-9_.-]*(?:/[A-Z0-9][A-Z0-9_.-]*)*")) {
            throw new IllegalArgumentException("Invalid stable code");
        }
        if (nameAr != null && (nameAr.isBlank() || nameAr.length() > 120)) {
            throw new IllegalArgumentException("Invalid nameAr");
        }
        if (nameFr != null && (nameFr.isBlank() || nameFr.length() > 120)) {
            throw new IllegalArgumentException("Invalid nameFr");
        }
        if (nameEn != null && (nameEn.isBlank() || nameEn.length() > 120)) {
            throw new IllegalArgumentException("Invalid nameEn");
        }
        if (productId != null && productId <= 0) {
            throw new IllegalArgumentException("Invalid productId");
        }
        if (ownerOrganizationUnitId == null || ownerOrganizationUnitId <= 0) {
            throw new IllegalArgumentException("Invalid ownerOrganizationUnitId");
        }
        if (pipelineSystemType == null) {
            throw new IllegalArgumentException("pipelineSystemType is required");
        }
        if (operationalStatus == null) {
            throw new IllegalArgumentException("operationalStatus is required");
        }
        if (nameAr == null && nameFr == null && nameEn == null) {
            throw new IllegalArgumentException("At least one localized name is required");
        }
        if (commissioningDate != null && retirementDate != null && commissioningDate.compareTo(retirementDate) > 0) {
            throw new IllegalArgumentException("Invalid chronological order");
        }
        this.code = code;
        this.nameAr = nameAr;
        this.nameFr = nameFr;
        this.nameEn = nameEn;
        this.commissioningDate = commissioningDate;
        this.retirementDate = retirementDate;
        this.productId = productId;
        this.ownerOrganizationUnitId = ownerOrganizationUnitId;
        this.pipelineSystemType = pipelineSystemType;
        this.operationalStatus = operationalStatus;
    }

    public void amendProfile(String nameAr, String nameFr, String nameEn, PipelineSystemType pipelineSystemType) {
        var checked = new PipelineSystem(
                code, nameAr, nameFr, nameEn, commissioningDate, retirementDate, productId, ownerOrganizationUnitId,
                pipelineSystemType, operationalStatus);
        this.nameAr = checked.nameAr;
        this.nameFr = checked.nameFr;
        this.nameEn = checked.nameEn;
        this.pipelineSystemType = checked.pipelineSystemType;
    }

    public void correctOwnership(Long ownerOrganizationUnitId) {
        var checked = new PipelineSystem(
                code, nameAr, nameFr, nameEn, commissioningDate, retirementDate, productId, ownerOrganizationUnitId,
                pipelineSystemType, operationalStatus);
        this.ownerOrganizationUnitId = checked.ownerOrganizationUnitId;
    }

    public void changeStatus(OperationalStatus operationalStatus) {
        var checked = new PipelineSystem(
                code, nameAr, nameFr, nameEn, commissioningDate, retirementDate, productId, ownerOrganizationUnitId,
                pipelineSystemType, operationalStatus);
        this.operationalStatus = checked.operationalStatus;
    }

    public void recordLifecycle(LocalDate commissioningDate, LocalDate retirementDate) {
        var checked = new PipelineSystem(
                code, nameAr, nameFr, nameEn, commissioningDate, retirementDate, productId, ownerOrganizationUnitId,
                pipelineSystemType, operationalStatus);
        this.commissioningDate = checked.commissioningDate;
        this.retirementDate = checked.retirementDate;
    }

    public void assignProduct(Long productId) {
        var checked = new PipelineSystem(
                code, nameAr, nameFr, nameEn, commissioningDate, retirementDate, productId, ownerOrganizationUnitId,
                pipelineSystemType, operationalStatus);
        this.productId = checked.productId;
    }
}
