/**
 *
 * @Project     : HyFloAPI
 * @Product     : Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : IntegrityClassification
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Class
 * @Layer       : Model
 * @Module      : Modules / Safety / Integrity
 * @Package     : dz.sh.hyflo.modules.safety.integrity.domain.model
 *
 * @Description : Stores IntegrityClassification evidence and validates its local invariants.
 */

package dz.sh.hyflo.modules.safety.integrity.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.util.Locale;
import java.util.Set;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "T_50_03_01", uniqueConstraints = {
    @UniqueConstraint(name = "T_50_03_01_UK_01", columnNames = {"F_01", "F_02"})
})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class IntegrityClassification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "F_00")
    private Long id;

    @Column(name = "F_01", nullable = false, updatable = false, length = 64)
    private String scopeCode;

    @Column(name = "F_02", nullable = false, updatable = false, length = 64)
    private String code;

    @Column(name = "F_03", nullable = true, updatable = false, length = 120)
    private String nameAr;

    @Column(name = "F_04", nullable = true, updatable = false, length = 120)
    private String nameFr;

    @Column(name = "F_05", nullable = true, updatable = false, length = 120)
    private String nameEn;

    @Column(name = "F_06", nullable = true, updatable = false, length = 1000)
    private String description;

    @Column(name = "F_07", nullable = true, updatable = false)
    private Integer rank;

    @Column(name = "F_08", nullable = false, updatable = false)
    private boolean active;

    public IntegrityClassification(String scopeCode, String code, String nameAr, String nameFr, String nameEn,
            String description, Integer rank, boolean active) {
        scopeCode = scopeCode == null ? null : scopeCode.strip().toUpperCase(Locale.ROOT);
        if (scopeCode == null || !scopeCode.matches("[A-Z][A-Z0-9_.-]{0,63}")) {
            throw new IllegalArgumentException("Invalid scopeCode");
        }
        if (!Set.of("PROGRAM_TYPE", "FINDING_TYPE", "DEFECT_TYPE", "ASSESSMENT_TYPE", "ASSESSMENT_OUTCOME", "CASE_STATUS").contains(scopeCode)) {
            throw new IllegalArgumentException("Unsupported scopeCode");
        }
        code = code == null ? null : code.strip().toUpperCase(Locale.ROOT);
        if (code == null || !code.matches("[A-Z][A-Z0-9_.-]{0,63}")) {
            throw new IllegalArgumentException("Invalid code");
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
        if (description != null && (description.isBlank() || description.length() > 1000)) {
            throw new IllegalArgumentException("Invalid description");
        }
        if (rank != null && rank < 0) {
            throw new IllegalArgumentException("Invalid rank");
        }
        if (nameAr == null && nameFr == null && nameEn == null) {
            throw new IllegalArgumentException("At least one localized name is required");
        }

        this.scopeCode = scopeCode;
        this.code = code;
        this.nameAr = nameAr;
        this.nameFr = nameFr;
        this.nameEn = nameEn;
        this.description = description;
        this.rank = rank;
        this.active = active;
    }
}
