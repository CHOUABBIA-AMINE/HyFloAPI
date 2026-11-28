/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : PipelineSystemType
 * @CreatedOn   : 11-28-2026
 * @UpdatedOn   : 11-28-2026
 *
 * @Type        : Class
 * @Layer       : Model
 * @Module      : Modules / Engineering / Topology
 * @Package     : dz.sh.hyflo.modules.engineering.topology.domain.model
 *
 * @Description : Persists owner-controlled PipelineSystemType business data.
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
@Table(name = "T_30_01_01", uniqueConstraints = {@UniqueConstraint(name = "T_30_01_01_UK_01", columnNames = {"F_01"})})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PipelineSystemType {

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

    @Column(name = "F_05", nullable = false)
    private boolean active;

    public PipelineSystemType(String code, String nameAr, String nameFr, String nameEn, boolean active) {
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
        if (nameAr == null && nameFr == null && nameEn == null) {
            throw new IllegalArgumentException("At least one localized name is required");
        }
        this.code = code;
        this.nameAr = nameAr;
        this.nameFr = nameFr;
        this.nameEn = nameEn;
        this.active = active;
    }

    public void retire() {
        this.active = false;
    }
}
