/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : EquipmentAttributeValue
 * @CreatedOn   : 11-28-2026
 * @UpdatedOn   : 11-28-2026
 *
 * @Type        : Class
 * @Layer       : Model
 * @Module      : Modules / Engineering / Assets
 * @Package     : dz.sh.hyflo.modules.engineering.assets.domain.model
 *
 * @Description : Persists owner-controlled EquipmentAttributeValue business data.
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
@Table(name = "T_30_02_09", uniqueConstraints = {@UniqueConstraint(name = "T_30_02_09_UK_01", columnNames = {"F_08", "F_09", "F_05"})})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class EquipmentAttributeValue {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "F_00")
    private Long id;

    @Column(name = "F_01", nullable = true, updatable = false, precision = 19, scale = 6)
    private BigDecimal numericValue;

    @Size(max = 1000)
    @Column(name = "F_02", nullable = true, updatable = false, length = 1000)
    private String textValue;

    @Column(name = "F_03", nullable = true, updatable = false)
    private Boolean booleanValue;

    @Column(name = "F_04", nullable = true, updatable = false)
    private LocalDate dateValue;

    @Column(name = "F_05", nullable = false, updatable = false)
    private Instant effectiveFrom;

    @Column(name = "F_06", nullable = true, updatable = true)
    private Instant effectiveTo;

    @Column(name = "F_07", nullable = true, updatable = false)
    private Long measurementUnitId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_08", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_30_02_09_FK_01"))
    private Equipment equipment;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_09", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_30_02_09_FK_02"))
    private EquipmentAttributeDefinition equipmentAttributeDefinition;

    public EquipmentAttributeValue(BigDecimal numericValue, String textValue, Boolean booleanValue, LocalDate dateValue, Instant effectiveFrom, Instant effectiveTo, Long measurementUnitId, Equipment equipment, EquipmentAttributeDefinition equipmentAttributeDefinition) {
        if (numericValue != null && (numericValue.stripTrailingZeros().scale() > 6 || numericValue.precision() - numericValue.scale() > 13)) {
            throw new IllegalArgumentException("Value exceeds storage precision for numericValue");
        }
        if (textValue != null && (textValue.isBlank() || textValue.length() > 1000)) {
            throw new IllegalArgumentException("Invalid textValue");
        }
        if (effectiveFrom == null) {
            throw new IllegalArgumentException("effectiveFrom is required");
        }
        if (measurementUnitId != null && measurementUnitId <= 0) {
            throw new IllegalArgumentException("Invalid measurementUnitId");
        }
        if (equipment == null) {
            throw new IllegalArgumentException("equipment is required");
        }
        if (equipmentAttributeDefinition == null) {
            throw new IllegalArgumentException("equipmentAttributeDefinition is required");
        }
        if (!(equipment.getEquipmentType() == equipmentAttributeDefinition.getEquipmentType() || (equipment.getEquipmentType().getId() != null && equipment.getEquipmentType().getId().equals(equipmentAttributeDefinition.getEquipmentType().getId())))) {
            throw new IllegalArgumentException("Attribute belongs to a different equipment type");
        }
        if ((numericValue != null ? 1 : 0) + (textValue != null ? 1 : 0) + (booleanValue != null ? 1 : 0) + (dateValue != null ? 1 : 0) != 1) {
            throw new IllegalArgumentException("Exactly one typed value is required");
        }
        if (!equipmentAttributeDefinition.getValueType().equals(numericValue != null ? "NUMERIC" : textValue != null ? "TEXT" : booleanValue != null ? "BOOLEAN" : "DATE")) {
            throw new IllegalArgumentException("Value type does not match definition");
        }
        if ((numericValue == null) != (measurementUnitId == null)) {
            throw new IllegalArgumentException("Numeric value and unit must be paired");
        }
        if (effectiveFrom != null && effectiveTo != null && effectiveFrom.compareTo(effectiveTo) >= 0) {
            throw new IllegalArgumentException("Invalid effective interval");
        }
        this.numericValue = numericValue;
        this.textValue = textValue;
        this.booleanValue = booleanValue;
        this.dateValue = dateValue;
        this.effectiveFrom = effectiveFrom;
        this.effectiveTo = effectiveTo;
        this.measurementUnitId = measurementUnitId;
        this.equipment = equipment;
        this.equipmentAttributeDefinition = equipmentAttributeDefinition;
    }

    public void close(Instant end) {
        if (effectiveTo != null || end == null || !end.isAfter(effectiveFrom) || end.getNano() % 1000 != 0)
            throw new IllegalStateException("Invalid value boundary");
        effectiveTo = end;
    }
}
