/**
 *
 * @Project     : HyFloAPI
 * @Product     : Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : InspectionFinding
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Class
 * @Layer       : Model
 * @Module      : Modules / Safety / Integrity
 * @Package     : dz.sh.hyflo.modules.safety.integrity.domain.model
 *
 * @Description : Stores InspectionFinding evidence and validates its local invariants.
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
import java.math.BigDecimal;
import java.time.Instant;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "T_50_03_05", uniqueConstraints = {
    @UniqueConstraint(name = "T_50_03_05_UK_01", columnNames = {"F_07", "F_01"})
})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class InspectionFinding {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "F_00")
    private Long id;

    @Column(name = "F_01", nullable = false, updatable = false)
    private int sequence;

    @Column(name = "F_02", nullable = false, updatable = false)
    private Instant observedAt;

    @Column(name = "F_03", nullable = true, updatable = false, precision = 24, scale = 9)
    private BigDecimal chainageM;

    @Column(name = "F_04", nullable = false, updatable = false, length = 1000)
    private String description;

    @Column(name = "F_05", nullable = false, updatable = false)
    private Long recordedByActorId;

    @Column(name = "F_06", nullable = true, updatable = false)
    private Long evidenceDocumentVersionId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_07", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_50_03_05_FK_01"))
    private InspectionRun inspectionRun;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_08", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_50_03_05_FK_02"))
    private IntegrityClassification integrityClassification;

    public InspectionFinding(int sequence, Instant observedAt, BigDecimal chainageM, String description,
            Long recordedByActorId, Long evidenceDocumentVersionId, InspectionRun inspectionRun,
            IntegrityClassification integrityClassification) {
        if (sequence <= 0) {
            throw new IllegalArgumentException("Invalid sequence");
        }
        if (observedAt == null) {
            throw new IllegalArgumentException("observedAt is required");
        }
        if (chainageM != null
                && (chainageM.stripTrailingZeros().scale() > 9
                || chainageM.precision() - chainageM.scale() > 15)) {
            throw new IllegalArgumentException("chainageM exceeds decimal precision");
        }
        if (description == null || description.isBlank() || description.length() > 1000) {
            throw new IllegalArgumentException("Invalid description");
        }
        if (recordedByActorId == null || recordedByActorId <= 0) {
            throw new IllegalArgumentException("Invalid recordedByActorId");
        }
        if (evidenceDocumentVersionId != null && evidenceDocumentVersionId <= 0) {
            throw new IllegalArgumentException("Invalid evidenceDocumentVersionId");
        }
        if (inspectionRun == null) {
            throw new IllegalArgumentException("inspectionRun is required");
        }
        if (integrityClassification == null) {
            throw new IllegalArgumentException("integrityClassification is required");
        }
        if (!"FINDING_TYPE".equals(integrityClassification.getScopeCode())) {
            throw new IllegalArgumentException("integrityClassification must have scope FINDING_TYPE");
        }
        if (observedAt.isBefore(inspectionRun.getStartedAt())
                || (inspectionRun.getCompletedAt() != null
                && observedAt.isAfter(inspectionRun.getCompletedAt()))) {
            throw new IllegalArgumentException("Finding observation falls outside its run");
        }
        if (chainageM != null && chainageM.signum() < 0) {
            throw new IllegalArgumentException("Chainage must be nonnegative");
        }

        this.sequence = sequence;
        this.observedAt = observedAt;
        this.chainageM = chainageM;
        this.description = description;
        this.recordedByActorId = recordedByActorId;
        this.evidenceDocumentVersionId = evidenceDocumentVersionId;
        this.inspectionRun = inspectionRun;
        this.integrityClassification = integrityClassification;
    }
}
