/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : GraphicalSymbol
 * @CreatedOn   : 12-16-2026
 * @UpdatedOn   : 12-16-2026
 *
 * @Type        : Class
 * @Layer       : Model
 * @Module      : Modules / Engineering / Assets
 * @Package     : dz.sh.hyflo.modules.engineering.assets.domain.model
 *
 * @Description : Stores a reusable graphical symbol and its controlled lifecycle.
 */

package dz.sh.hyflo.modules.engineering.assets.domain.model;

import jakarta.persistence.*;
import java.util.Locale;
import java.util.Objects;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "T_30_02_15", uniqueConstraints = @UniqueConstraint(name = "T_30_02_15_UK_01", columnNames = "F_01"))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class GraphicalSymbol {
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

    @Column(name = "F_05", nullable = false, columnDefinition = "TEXT")
    private String svgContent;

    @Column(name = "F_06", nullable = false)
    private boolean active;

    @Version
    @Column(name = "A_01", nullable = false)
    private long version;

    public GraphicalSymbol(String code, String nameAr, String nameFr, String nameEn, String canonicalSvg) {
        String normalized = code == null ? null : code.strip().toUpperCase(Locale.ROOT);
        if (normalized == null || !normalized.matches("[A-Z][A-Z0-9_.-]{0,63}")) {
            throw new IllegalArgumentException("Invalid graphical symbol code");
        }
        this.code = normalized;
        this.active = true;
        revise(nameAr, nameFr, nameEn, canonicalSvg);
    }

    public boolean sameDefinition(String ar, String fr, String en, String canonicalSvg) {
        return Objects.equals(nameAr, ar) && Objects.equals(nameFr, fr)
                && Objects.equals(nameEn, en) && Objects.equals(svgContent, canonicalSvg);
    }

    public void amend(String ar, String fr, String en, String canonicalSvg) {
        if (!active) throw new IllegalArgumentException("Inactive graphical symbol");
        revise(ar, fr, en, canonicalSvg);
    }

    private void revise(String ar, String fr, String en, String canonicalSvg) {
        if (ar == null && fr == null && en == null) throw new IllegalArgumentException("A localized name is required");
        for (String name : new String[] {ar, fr, en}) {
            if (name != null && (name.isBlank() || name.length() > 120)) throw new IllegalArgumentException("Invalid localized name");
        }
        if (canonicalSvg == null || canonicalSvg.isBlank()
                || canonicalSvg.getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 16_384) {
            throw new IllegalArgumentException("Invalid canonical SVG");
        }
        this.nameAr = ar;
        this.nameFr = fr;
        this.nameEn = en;
        this.svgContent = canonicalSvg;
    }

    public void retire() {
        if (!active) throw new IllegalArgumentException("Inactive graphical symbol");
        active = false;
    }
}
