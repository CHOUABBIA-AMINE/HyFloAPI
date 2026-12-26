/**
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 * @Name        : EquipmentPort
 * @CreatedOn   : 12-26-2026
 * @UpdatedOn   : 12-26-2026
 * @Type        : Class
 * @Layer       : Model
 * @Module      : Modules / Engineering / Assets
 * @Package     : dz.sh.hyflo.modules.engineering.assets.domain.model
 * @Description : Immutable equipment-owned hydraulic endpoint.
 */
package dz.sh.hyflo.modules.engineering.assets.domain.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.Locale;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Check;

@Entity
@Table(name = "T_30_02_17", uniqueConstraints = {
    @UniqueConstraint(name = "T_30_02_17_UK_01", columnNames = {"F_05", "F_01"})
})
@Check(name = "T_30_02_17_CK_01", constraints = "F_02 IN ('INLET', 'OUTLET')")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class EquipmentPort {

    public static final String INLET = "INLET";
    public static final String OUTLET = "OUTLET";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "F_00")
    private Long id;

    @NotBlank
    @Size(max = 64)
    @Column(name = "F_01", nullable = false, updatable = false, length = 64)
    private String code;

    @NotBlank
    @Size(max = 6)
    @Column(name = "F_02", nullable = false, updatable = false, length = 6)
    private String direction;

    @NotBlank
    @Size(max = 64)
    @Column(name = "F_03", nullable = false, updatable = false, length = 64)
    private String compatibilityKey;

    @Column(name = "F_04", nullable = false, updatable = false)
    private boolean required;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_05", referencedColumnName = "F_00", nullable = false,
        updatable = false, foreignKey = @ForeignKey(name = "T_30_02_17_FK_01"))
    private Equipment equipment;

    public EquipmentPort(Equipment equipment, String code, String direction,
                         String compatibilityKey, boolean required) {
        if (equipment == null || equipment.getId() == null || equipment.getId() <= 0) {
            throw new IllegalArgumentException("A positive equipment identity is required");
        }
        if (!INLET.equals(direction) && !OUTLET.equals(direction)) {
            throw new IllegalArgumentException("Invalid port direction");
        }
        this.equipment = equipment;
        this.code = stableCode(code, "port code");
        this.direction = direction;
        this.compatibilityKey = stableCode(compatibilityKey, "compatibility key");
        this.required = required;
    }

    public boolean canConnectTo(EquipmentPort target) {
        return target != null && OUTLET.equals(direction) && INLET.equals(target.direction)
            && compatibilityKey.equals(target.compatibilityKey);
    }

    private static String stableCode(String value, String field) {
        String normalized = value == null ? null : value.strip().toUpperCase(Locale.ROOT);
        if (normalized == null || !normalized.matches("[A-Z][A-Z0-9_.-]{0,63}")) {
            throw new IllegalArgumentException("Invalid " + field);
        }
        return normalized;
    }
}
