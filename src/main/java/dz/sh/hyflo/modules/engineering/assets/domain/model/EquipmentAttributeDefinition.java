/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : EquipmentAttributeDefinition
 * @CreatedOn   : 11-28-2026
 * @UpdatedOn   : 11-28-2026
 *
 * @Type        : Class
 * @Layer       : Model
 * @Module      : Modules / Engineering / Assets
 * @Package     : dz.sh.hyflo.modules.engineering.assets.domain.model
 *
 * @Description : Persists owner-controlled EquipmentAttributeDefinition business data.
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
@Table(name = "T_30_02_08", uniqueConstraints = {@UniqueConstraint(name = "T_30_02_08_UK_01", columnNames = {"F_09", "F_01"})})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class EquipmentAttributeDefinition {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "F_00")
    private Long id;

    @Size(max = 64)
    @NotBlank
    @Column(name = "F_01", nullable = false, updatable = false, length = 64)
    private String code;

    @Size(max = 120)
    @Column(name = "F_02", nullable = true, updatable = false, length = 120)
    private String nameAr;

    @Size(max = 120)
    @Column(name = "F_03", nullable = true, updatable = false, length = 120)
    private String nameFr;

    @Size(max = 120)
    @Column(name = "F_04", nullable = true, updatable = false, length = 120)
    private String nameEn;

    @Size(max = 64)
    @NotBlank
    @Column(name = "F_05", nullable = false, updatable = false, length = 64)
    private String valueType;

    @Column(name = "F_06", nullable = false, updatable = false)
    private boolean required;

    @Column(name = "F_07", nullable = false)
    private boolean active;

    @Column(name = "F_08", nullable = true, updatable = false)
    private Long measurementDomainId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_09", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_30_02_08_FK_01"))
    private EquipmentType equipmentType;

    public EquipmentAttributeDefinition(String code, String nameAr, String nameFr, String nameEn, String valueType, boolean required, boolean active, Long measurementDomainId, EquipmentType equipmentType) {
        if (code != null) {
            code = code.strip().toUpperCase(Locale.ROOT);
        }
        if (code == null || (code.isBlank() || code.length() > 64)) {
            throw new IllegalArgumentException("Invalid code");
        }
        if (code != null && !code.matches("[A-Z][A-Z0-9_.-]{0,63}")) {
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
        if (valueType != null) {
            valueType = valueType.strip().toUpperCase(Locale.ROOT);
        }
        if (valueType == null || (valueType.isBlank() || valueType.length() > 64)) {
            throw new IllegalArgumentException("Invalid valueType");
        }
        if (valueType != null && !valueType.matches("[A-Z][A-Z0-9_.-]{0,63}")) {
            throw new IllegalArgumentException("Invalid stable valueType");
        }
        if (measurementDomainId != null && measurementDomainId <= 0) {
            throw new IllegalArgumentException("Invalid measurementDomainId");
        }
        if (equipmentType == null) {
            throw new IllegalArgumentException("equipmentType is required");
        }
        if (nameAr == null && nameFr == null && nameEn == null) {
            throw new IllegalArgumentException("At least one localized name is required");
        }
        if (!Set.of("NUMERIC", "TEXT", "BOOLEAN", "DATE").contains(valueType)) {
            throw new IllegalArgumentException("Unsupported technical value type");
        }
        if (valueType.equals("NUMERIC") != (measurementDomainId != null)) {
            throw new IllegalArgumentException("Only numeric definitions require a measurement domain");
        }
        this.code = code;
        this.nameAr = nameAr;
        this.nameFr = nameFr;
        this.nameEn = nameEn;
        this.valueType = valueType;
        this.required = required;
        this.active = active;
        this.measurementDomainId = measurementDomainId;
        this.equipmentType = equipmentType;
    }

    public void retire() {
        this.active = false;
    }
}
