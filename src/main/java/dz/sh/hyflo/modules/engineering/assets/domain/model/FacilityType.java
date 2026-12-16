/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : FacilityType
 * @CreatedOn   : 11-28-2026
 * @UpdatedOn   : 12-16-2026
 *
 * @Type        : Class
 * @Layer       : Model
 * @Module      : Modules / Engineering / Assets
 * @Package     : dz.sh.hyflo.modules.engineering.assets.domain.model
 *
 * @Description : Persists owner-controlled FacilityType business data.
 */

package dz.sh.hyflo.modules.engineering.assets.domain.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.Locale;
import java.util.Set;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "T_30_02_01", uniqueConstraints = {@UniqueConstraint(name = "T_30_02_01_UK_01", columnNames = {"F_01"})})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class FacilityType {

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

    @Column(name = "F_06", nullable = false)
    @org.hibernate.annotations.ColumnDefault("false")
    private boolean station;

    @Column(name = "F_07", length = 16)
    private String markerKind;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "F_08", referencedColumnName = "F_00", foreignKey = @ForeignKey(name = "T_30_02_01_FK_01"))
    private FacilityCategory facilityCategory;

    // R05.01: preserve the existing F_08 FK; task-local field-order exception.
    @Column(name = "F_09", nullable = false)
    @org.hibernate.annotations.ColumnDefault("false")
    private boolean terminal;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "F_10", referencedColumnName = "F_00", foreignKey = @ForeignKey(name = "T_30_02_01_FK_02"))
    private GraphicalSymbol graphicalSymbol;

    @Version
    @Column(name = "A_01", nullable = false)
    private long version;

    public FacilityType(String code, String nameAr, String nameFr, String nameEn, boolean active) {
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

    public void classify(FacilityCategory category, boolean station, String markerKind) {
        classify(category, station, category != null && terminal, markerKind);
    }

    public void classify(FacilityCategory category, boolean station, boolean terminal, String markerKind) {
        if (!active || (category != null && !category.isActive())
                || (station && (category == null || !"TRANSPORT".equals(category.getCode())))
                || (terminal && category == null)
                || (markerKind != null && (category == null
                || !Set.of("compressor", "pump", "station", "terminal", "other").contains(markerKind)))) {
            throw new IllegalArgumentException("Invalid facility type assignment");
        }
        this.facilityCategory = category;
        this.station = station;
        this.terminal = terminal;
        this.markerKind = markerKind;
    }

    public void assignGraphicalSymbol(GraphicalSymbol symbol) {
        if (!active || (symbol != null && !symbol.isActive())) {
            throw new IllegalArgumentException("Invalid graphical symbol assignment");
        }
        this.graphicalSymbol = symbol;
    }

    public void retire() {
        this.active = false;
    }
}
