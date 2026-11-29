/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : MeasurementMetric
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Class
 * @Layer       : Model
 * @Module      : Modules / Foundation / Reference
 * @Package     : dz.sh.hyflo.modules.foundation.reference.domain.model
 *
 * @Description : Persists owner-controlled MeasurementMetric business data.
 */

package dz.sh.hyflo.modules.foundation.reference.domain.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Locale;
import java.util.Set;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "T_10_03_12", uniqueConstraints = {@UniqueConstraint(name = "T_10_03_12_UK_01", columnNames = {"F_01"})})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class MeasurementMetric {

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

    @Size(max = 1000)
    @Column(name = "F_05", nullable = true, updatable = false, length = 1000)
    private String descriptionAr;

    @Size(max = 1000)
    @Column(name = "F_06", nullable = true, updatable = false, length = 1000)
    private String descriptionFr;

    @Size(max = 1000)
    @Column(name = "F_07", nullable = true, updatable = false, length = 1000)
    private String descriptionEn;

    @Column(name = "F_08", nullable = false)
    private boolean active;

    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "F_09", referencedColumnName = "F_00", nullable = true, updatable = false, foreignKey = @ForeignKey(name = "T_10_03_12_FK_01"))
    private MeasurementDomain measurementDomain;

    public MeasurementMetric(String code, String nameAr, String nameFr, String nameEn, String descriptionAr, String descriptionFr, String descriptionEn, boolean active, MeasurementDomain measurementDomain) {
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
        if (descriptionAr != null && (descriptionAr.isBlank() || descriptionAr.length() > 1000)) {
            throw new IllegalArgumentException("Invalid descriptionAr");
        }
        if (descriptionFr != null && (descriptionFr.isBlank() || descriptionFr.length() > 1000)) {
            throw new IllegalArgumentException("Invalid descriptionFr");
        }
        if (descriptionEn != null && (descriptionEn.isBlank() || descriptionEn.length() > 1000)) {
            throw new IllegalArgumentException("Invalid descriptionEn");
        }
        if (nameAr == null && nameFr == null && nameEn == null) {
            throw new IllegalArgumentException("At least one localized name is required");
        }
        this.code = code;
        this.nameAr = nameAr;
        this.nameFr = nameFr;
        this.nameEn = nameEn;
        this.descriptionAr = descriptionAr;
        this.descriptionFr = descriptionFr;
        this.descriptionEn = descriptionEn;
        this.active = active;
        this.measurementDomain = measurementDomain;
    }

    public void retire() {
        this.active = false;
    }
}
