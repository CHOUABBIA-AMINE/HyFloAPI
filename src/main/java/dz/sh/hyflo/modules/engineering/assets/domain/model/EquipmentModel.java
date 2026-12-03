/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : EquipmentModel
 * @CreatedOn   : 11-28-2026
 * @UpdatedOn   : 11-28-2026
 *
 * @Type        : Class
 * @Layer       : Model
 * @Module      : Modules / Engineering / Assets
 * @Package     : dz.sh.hyflo.modules.engineering.assets.domain.model
 *
 * @Description : Persists owner-controlled EquipmentModel business data.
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
@Table(name = "T_30_02_06", uniqueConstraints = {@UniqueConstraint(name = "T_30_02_06_UK_01", columnNames = {"F_05", "F_01"})})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class EquipmentModel {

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
    private String modelNumber;

    @Size(max = 1000)
    @Column(name = "F_04", nullable = true, updatable = false, length = 1000)
    private String technicalDescription;

    @Column(name = "F_05", nullable = false, updatable = false)
    private Long manufacturerPartyId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_06", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_30_02_06_FK_01"))
    private EquipmentType equipmentType;

    public EquipmentModel(String code, String name, String modelNumber, String technicalDescription, Long manufacturerPartyId, EquipmentType equipmentType) {
        if (code != null) {
            code = code.strip().toUpperCase(Locale.ROOT);
        }
        if (code == null || (code.isBlank() || code.length() > 64)) {
            throw new IllegalArgumentException("Invalid code");
        }
        if (!code.matches("[A-Z0-9][A-Z0-9_.-]*(?:/[A-Z0-9][A-Z0-9_.-]*)*")) {
            throw new IllegalArgumentException("Invalid stable code");
        }
        if (name == null || (name.isBlank() || name.length() > 160)) {
            throw new IllegalArgumentException("Invalid name");
        }
        if (modelNumber == null || (modelNumber.isBlank() || modelNumber.length() > 160)) {
            throw new IllegalArgumentException("Invalid modelNumber");
        }
        if (technicalDescription != null && (technicalDescription.isBlank() || technicalDescription.length() > 1000)) {
            throw new IllegalArgumentException("Invalid technicalDescription");
        }
        if (manufacturerPartyId == null || manufacturerPartyId <= 0) {
            throw new IllegalArgumentException("Invalid manufacturerPartyId");
        }
        if (equipmentType == null) {
            throw new IllegalArgumentException("equipmentType is required");
        }
        this.code = code;
        this.name = name;
        this.modelNumber = modelNumber;
        this.technicalDescription = technicalDescription;
        this.manufacturerPartyId = manufacturerPartyId;
        this.equipmentType = equipmentType;
    }
}
