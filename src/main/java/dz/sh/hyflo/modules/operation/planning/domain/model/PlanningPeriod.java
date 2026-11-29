/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : PlanningPeriod
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Class
 * @Layer       : Model
 * @Module      : Modules / Operation / Planning
 * @Package     : dz.sh.hyflo.modules.operation.planning.domain.model
 *
 * @Description : Persists owner-controlled PlanningPeriod business data.
 */

package dz.sh.hyflo.modules.operation.planning.domain.model;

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
@Table(name = "T_40_03_02", uniqueConstraints = {@UniqueConstraint(name = "T_40_03_02_UK_01", columnNames = {"F_08", "F_01"})})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PlanningPeriod {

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

    @Column(name = "F_05", nullable = false, updatable = false)
    private Instant periodStart;

    @Column(name = "F_06", nullable = false, updatable = false)
    private Instant periodEnd;

    @Size(max = 160)
    @NotBlank
    @Column(name = "F_07", nullable = false, updatable = false, length = 160)
    private String timeZone;

    @Column(name = "F_08", nullable = false, updatable = false)
    private Long ownerOrganizationUnitId;

    public PlanningPeriod(String code, String nameAr, String nameFr, String nameEn, Instant periodStart, Instant periodEnd, String timeZone, Long ownerOrganizationUnitId) {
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
        if (periodStart == null) {
            throw new IllegalArgumentException("periodStart is required");
        }
        if (periodEnd == null) {
            throw new IllegalArgumentException("periodEnd is required");
        }
        if (timeZone == null || (timeZone.isBlank() || timeZone.length() > 160)) {
            throw new IllegalArgumentException("Invalid timeZone");
        }
        if (ownerOrganizationUnitId == null || ownerOrganizationUnitId <= 0) {
            throw new IllegalArgumentException("Invalid ownerOrganizationUnitId");
        }
        if (nameAr == null && nameFr == null && nameEn == null) {
            throw new IllegalArgumentException("At least one localized name is required");
        }
        if (periodStart != null && periodEnd != null && periodStart.compareTo(periodEnd) >= 0) {
            throw new IllegalArgumentException("Invalid order: periodStart / periodEnd");
        }
        if (!java.time.ZoneId.getAvailableZoneIds().contains(timeZone)) {
            throw new IllegalArgumentException("Expected an IANA time zone");
        }
        this.code = code;
        this.nameAr = nameAr;
        this.nameFr = nameFr;
        this.nameEn = nameEn;
        this.periodStart = periodStart;
        this.periodEnd = periodEnd;
        this.timeZone = timeZone;
        this.ownerOrganizationUnitId = ownerOrganizationUnitId;
    }
}
