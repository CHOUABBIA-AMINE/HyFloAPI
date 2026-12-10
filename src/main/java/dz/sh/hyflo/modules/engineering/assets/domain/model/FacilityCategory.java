/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : FacilityCategory
 * @CreatedOn   : 12-10-2026
 * @UpdatedOn   : 12-10-2026
 *
 * @Type        : Class
 * @Layer       : Model
 * @Module      : Modules / Engineering / Assets
 * @Package     : dz.sh.hyflo.modules.engineering.assets.domain.model
 *
 * @Description : Owns configurable facility categories.
 */

package dz.sh.hyflo.modules.engineering.assets.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.util.Locale;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "T_30_02_14", uniqueConstraints = @UniqueConstraint(name = "T_30_02_14_UK_01", columnNames = "F_01"))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class FacilityCategory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "F_00")
    private Long id;

    @Column(name = "F_01", nullable = false, updatable = false, length = 64)
    private String code;

    @Column(name = "F_02", length = 120)
    private String nameAr;

    @Column(name = "F_03", length = 120)
    private String nameFr;

    @Column(name = "F_04", length = 120)
    private String nameEn;

    @Column(name = "F_05", nullable = false)
    private boolean active;

    public FacilityCategory(String code, String nameAr, String nameFr, String nameEn) {
        if (code == null || !code.strip().matches("[A-Za-z][A-Za-z0-9_]{0,63}")) {
            throw new IllegalArgumentException("Invalid facility category code");
        }
        this.code = code.strip().toUpperCase(Locale.ROOT);
        this.nameAr = normalizedName(nameAr);
        this.nameFr = normalizedName(nameFr);
        this.nameEn = normalizedName(nameEn);
        if (this.nameAr == null && this.nameFr == null && this.nameEn == null) {
            throw new IllegalArgumentException("A localized category name is required");
        }
        this.active = true;
    }

    private static String normalizedName(String value) {
        if (value == null || value.isBlank()) return null;
        String normalized = value.strip();
        if (normalized.length() > 120) throw new IllegalArgumentException("Invalid category name");
        return normalized;
    }
}
