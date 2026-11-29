/**
 *
 * @Project     : HyFloAPI
 * @Product     : Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : IntegrityProgram
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Class
 * @Layer       : Model
 * @Module      : Modules / Safety / Integrity
 * @Package     : dz.sh.hyflo.modules.safety.integrity.domain.model
 *
 * @Description : Stores IntegrityProgram evidence and validates its local invariants.
 */

package dz.sh.hyflo.modules.safety.integrity.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.Instant;
import java.util.Locale;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "T_50_03_02", uniqueConstraints = {
    @UniqueConstraint(name = "T_50_03_02_UK_01", columnNames = {"F_01"})
})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class IntegrityProgram {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "F_00")
    private Long id;

    @Column(name = "F_01", nullable = false, updatable = false, length = 64)
    private String code;

    @Column(name = "F_02", nullable = false, updatable = false, length = 160)
    private String title;

    @Column(name = "F_03", nullable = true, updatable = false, length = 1000)
    private String description;

    @Column(name = "F_04", nullable = false, updatable = false)
    private Instant effectiveFrom;

    @Column(name = "F_05", nullable = true, updatable = false)
    private Instant effectiveTo;

    @Column(name = "F_06", nullable = false, updatable = false)
    private Long ownerOrganizationUnitId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_07", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_50_03_02_FK_01"))
    private IntegrityClassification integrityClassification;

    public IntegrityProgram(String code, String title, String description, Instant effectiveFrom,
            Instant effectiveTo, Long ownerOrganizationUnitId, IntegrityClassification integrityClassification) {
        code = code == null ? null : code.strip().toUpperCase(Locale.ROOT);
        if (code == null || !code.matches("[A-Z][A-Z0-9_.-]{0,63}")) {
            throw new IllegalArgumentException("Invalid code");
        }
        if (title == null || title.isBlank() || title.length() > 160) {
            throw new IllegalArgumentException("Invalid title");
        }
        if (description != null && (description.isBlank() || description.length() > 1000)) {
            throw new IllegalArgumentException("Invalid description");
        }
        if (effectiveFrom == null) {
            throw new IllegalArgumentException("effectiveFrom is required");
        }
        if (ownerOrganizationUnitId == null || ownerOrganizationUnitId <= 0) {
            throw new IllegalArgumentException("Invalid ownerOrganizationUnitId");
        }
        if (integrityClassification == null) {
            throw new IllegalArgumentException("integrityClassification is required");
        }
        if (!"PROGRAM_TYPE".equals(integrityClassification.getScopeCode())) {
            throw new IllegalArgumentException("integrityClassification must have scope PROGRAM_TYPE");
        }
        if (effectiveTo != null && !effectiveTo.isAfter(effectiveFrom)) {
            throw new IllegalArgumentException("Invalid integrity program period");
        }

        this.code = code;
        this.title = title;
        this.description = description;
        this.effectiveFrom = effectiveFrom;
        this.effectiveTo = effectiveTo;
        this.ownerOrganizationUnitId = ownerOrganizationUnitId;
        this.integrityClassification = integrityClassification;
    }
}
