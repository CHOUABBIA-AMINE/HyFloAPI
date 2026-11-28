/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : Product
 * @CreatedOn   : 11-28-2026
 * @UpdatedOn   : 11-28-2026
 *
 * @Type        : Class
 * @Layer       : Model
 * @Module      : Modules / Foundation / Reference
 * @Package     : dz.sh.hyflo.modules.foundation.reference.domain.model
 *
 * @Description : Persists owner-controlled Product business data.
 */

package dz.sh.hyflo.modules.foundation.reference.domain.model;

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
@Table(name = "T_10_03_09", uniqueConstraints = {@UniqueConstraint(name = "T_10_03_09_UK_01", columnNames = {"F_01"})})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Product {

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

    @Column(name = "F_05", nullable = true, updatable = false, precision = 19, scale = 6)
    private BigDecimal density;

    @Column(name = "F_06", nullable = true, updatable = false, precision = 19, scale = 6)
    private BigDecimal dynamicViscosity;

    @Column(name = "F_07", nullable = true, updatable = false, precision = 19, scale = 6)
    private BigDecimal flashPoint;

    @Column(name = "F_08", nullable = true, updatable = false, precision = 19, scale = 6)
    private BigDecimal sulfurMassFraction;

    @Column(name = "F_09", nullable = true, updatable = false)
    private Boolean hazardous;

    @Column(name = "F_10", nullable = false)
    private boolean active;

    @Column(name = "F_11", nullable = true, updatable = false, precision = 19, scale = 6)
    private BigDecimal propertyTemperatureK;

    @Column(name = "F_12", nullable = true, updatable = false, precision = 19, scale = 6)
    private BigDecimal propertyPressureBarAbsolute;

    public Product(String code, String nameAr, String nameFr, String nameEn, BigDecimal density, BigDecimal dynamicViscosity, BigDecimal flashPoint, BigDecimal sulfurMassFraction, Boolean hazardous, boolean active, BigDecimal propertyTemperatureK, BigDecimal propertyPressureBarAbsolute) {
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
        if (density != null && (density.stripTrailingZeros().scale() > 6 || density.precision() - density.scale() > 13)) {
            throw new IllegalArgumentException("Value exceeds storage precision for density");
        }
        if (dynamicViscosity != null && (dynamicViscosity.stripTrailingZeros().scale() > 6 || dynamicViscosity.precision() - dynamicViscosity.scale() > 13)) {
            throw new IllegalArgumentException("Value exceeds storage precision for dynamicViscosity");
        }
        if (flashPoint != null && (flashPoint.stripTrailingZeros().scale() > 6 || flashPoint.precision() - flashPoint.scale() > 13)) {
            throw new IllegalArgumentException("Value exceeds storage precision for flashPoint");
        }
        if (sulfurMassFraction != null && (sulfurMassFraction.stripTrailingZeros().scale() > 6 || sulfurMassFraction.precision() - sulfurMassFraction.scale() > 13)) {
            throw new IllegalArgumentException("Value exceeds storage precision for sulfurMassFraction");
        }
        if (propertyTemperatureK != null && (propertyTemperatureK.stripTrailingZeros().scale() > 6 || propertyTemperatureK.precision() - propertyTemperatureK.scale() > 13)) {
            throw new IllegalArgumentException("Value exceeds storage precision for propertyTemperatureK");
        }
        if (propertyPressureBarAbsolute != null && (propertyPressureBarAbsolute.stripTrailingZeros().scale() > 6 || propertyPressureBarAbsolute.precision() - propertyPressureBarAbsolute.scale() > 13)) {
            throw new IllegalArgumentException("Value exceeds storage precision for propertyPressureBarAbsolute");
        }
        if (nameAr == null && nameFr == null && nameEn == null) {
            throw new IllegalArgumentException("At least one localized name is required");
        }
        if (density != null && density.signum() <= 0) {
            throw new IllegalArgumentException("Expected positive density");
        }
        if (dynamicViscosity != null && dynamicViscosity.signum() < 0) {
            throw new IllegalArgumentException("Expected nonnegative dynamicViscosity");
        }
        if (sulfurMassFraction != null && (sulfurMassFraction.signum() < 0 || sulfurMassFraction.compareTo(BigDecimal.ONE) > 0)) {
            throw new IllegalArgumentException("Sulfur mass fraction must be between zero and one");
        }
        if ((propertyTemperatureK == null) != (propertyPressureBarAbsolute == null)) {
            throw new IllegalArgumentException("Property reference conditions must be paired");
        }
        if (propertyTemperatureK != null && propertyTemperatureK.signum() <= 0) {
            throw new IllegalArgumentException("Expected positive propertyTemperatureK");
        }
        if (propertyPressureBarAbsolute != null && propertyPressureBarAbsolute.signum() <= 0) {
            throw new IllegalArgumentException("Expected positive propertyPressureBarAbsolute");
        }
        this.code = code;
        this.nameAr = nameAr;
        this.nameFr = nameFr;
        this.nameEn = nameEn;
        this.density = density;
        this.dynamicViscosity = dynamicViscosity;
        this.flashPoint = flashPoint;
        this.sulfurMassFraction = sulfurMassFraction;
        this.hazardous = hazardous;
        this.active = active;
        this.propertyTemperatureK = propertyTemperatureK;
        this.propertyPressureBarAbsolute = propertyPressureBarAbsolute;
    }

    public void retire() {
        this.active = false;
    }
}
