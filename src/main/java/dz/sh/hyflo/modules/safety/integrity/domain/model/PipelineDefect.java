/**
 *
 * @Project     : HyFloAPI
 * @Product     : Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : PipelineDefect
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Class
 * @Layer       : Model
 * @Module      : Modules / Safety / Integrity
 * @Package     : dz.sh.hyflo.modules.safety.integrity.domain.model
 *
 * @Description : Stores PipelineDefect evidence and validates its local invariants.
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
@Table(name = "T_50_03_06", uniqueConstraints = {
    @UniqueConstraint(name = "T_50_03_06_UK_01", columnNames = {"F_01"}),
    @UniqueConstraint(name = "T_50_03_06_UK_02", columnNames = {"F_04"})
})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PipelineDefect {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "F_00")
    private Long id;

    @Column(name = "F_01", nullable = false, updatable = false, length = 64)
    private String defectNumber;

    @Column(name = "F_02", nullable = false, updatable = false)
    private Instant detectedAt;

    @Column(name = "F_03", nullable = true, updatable = false, length = 1000)
    private String description;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_04", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_50_03_06_FK_01"))
    private InspectionFinding inspectionFinding;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_05", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_50_03_06_FK_02"))
    private IntegrityClassification integrityClassification;

    public PipelineDefect(String defectNumber, Instant detectedAt, String description,
            InspectionFinding inspectionFinding, IntegrityClassification integrityClassification) {
        defectNumber = defectNumber == null ? null : defectNumber.strip().toUpperCase(Locale.ROOT);
        if (defectNumber == null || !defectNumber.matches("[A-Z][A-Z0-9_.-]{0,63}")) {
            throw new IllegalArgumentException("Invalid defectNumber");
        }
        if (detectedAt == null) {
            throw new IllegalArgumentException("detectedAt is required");
        }
        if (description != null && (description.isBlank() || description.length() > 1000)) {
            throw new IllegalArgumentException("Invalid description");
        }
        if (inspectionFinding == null) {
            throw new IllegalArgumentException("inspectionFinding is required");
        }
        if (integrityClassification == null) {
            throw new IllegalArgumentException("integrityClassification is required");
        }
        if (!"DEFECT_TYPE".equals(integrityClassification.getScopeCode())) {
            throw new IllegalArgumentException("integrityClassification must have scope DEFECT_TYPE");
        }
        if (detectedAt.isBefore(inspectionFinding.getObservedAt())) {
            throw new IllegalArgumentException("Defect detection predates its finding");
        }

        this.defectNumber = defectNumber;
        this.detectedAt = detectedAt;
        this.description = description;
        this.inspectionFinding = inspectionFinding;
        this.integrityClassification = integrityClassification;
    }
}
