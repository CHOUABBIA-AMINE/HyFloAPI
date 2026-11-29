/**
 *
 * @Project     : HyFloAPI
 * @Product     : Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : LeakEvidenceLink
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Class
 * @Layer       : Model
 * @Module      : Modules / Safety / Leakdetection
 * @Package     : dz.sh.hyflo.modules.safety.leakdetection.domain.model
 *
 * @Description : Stores LeakEvidenceLink evidence and validates its local invariants.
 */

package dz.sh.hyflo.modules.safety.leakdetection.domain.model;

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
import java.util.Set;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "T_50_04_03", uniqueConstraints = {
    @UniqueConstraint(name = "T_50_04_03_UK_01", columnNames = {"F_07", "F_01"}),
    @UniqueConstraint(name = "T_50_04_03_UK_02", columnNames = {"F_07", "F_04", "F_05", "F_03"})
})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class LeakEvidenceLink {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "F_00")
    private Long id;

    @Column(name = "F_01", nullable = false, updatable = false)
    private int sequence;

    @Column(name = "F_02", nullable = false, updatable = false)
    private Instant linkedAt;

    @Column(name = "F_03", nullable = false, updatable = false, length = 64)
    private String evidenceRole;

    @Column(name = "F_04", nullable = false, updatable = false, length = 64)
    private String sourceKind;

    @Column(name = "F_05", nullable = false, updatable = false)
    private Long sourceId;

    @Column(name = "F_06", nullable = false, updatable = false)
    private Long linkedByActorId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_07", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_50_04_03_FK_01"))
    private LeakCandidate leakCandidate;

    public LeakEvidenceLink(int sequence, Instant linkedAt, String evidenceRole, String sourceKind, Long sourceId,
            Long linkedByActorId, LeakCandidate leakCandidate) {
        if (sequence <= 0) {
            throw new IllegalArgumentException("Invalid sequence");
        }
        if (linkedAt == null) {
            throw new IllegalArgumentException("linkedAt is required");
        }
        evidenceRole = evidenceRole == null ? null : evidenceRole.strip().toUpperCase(Locale.ROOT);
        if (evidenceRole == null || !evidenceRole.matches("[A-Z][A-Z0-9_.-]{0,63}")) {
            throw new IllegalArgumentException("Invalid evidenceRole");
        }
        if (!Set.of("QUALIFYING", "SUPPORTING").contains(evidenceRole)) {
            throw new IllegalArgumentException("Unsupported evidenceRole");
        }
        sourceKind = sourceKind == null ? null : sourceKind.strip().toUpperCase(Locale.ROOT);
        if (sourceKind == null || !sourceKind.matches("[A-Z][A-Z0-9_.-]{0,63}")) {
            throw new IllegalArgumentException("Invalid sourceKind");
        }
        if (!Set.of("TRUSTED_TELEMETRY", "MONITORING_EVALUATION", "DOCUMENT_VERSION").contains(sourceKind)) {
            throw new IllegalArgumentException("Unsupported sourceKind");
        }
        if (sourceId == null || sourceId <= 0) {
            throw new IllegalArgumentException("Invalid sourceId");
        }
        if (linkedByActorId == null || linkedByActorId <= 0) {
            throw new IllegalArgumentException("Invalid linkedByActorId");
        }
        if (leakCandidate == null) {
            throw new IllegalArgumentException("leakCandidate is required");
        }
        if (sourceKind.equals("DOCUMENT_VERSION") && !evidenceRole.equals("SUPPORTING")) {
            throw new IllegalArgumentException("Document evidence is supporting only");
        }
        if (linkedAt.isBefore(leakCandidate.getFirstEvidenceAt())) {
            throw new IllegalArgumentException("Link predates first evidence");
        }

        this.sequence = sequence;
        this.linkedAt = linkedAt;
        this.evidenceRole = evidenceRole;
        this.sourceKind = sourceKind;
        this.sourceId = sourceId;
        this.linkedByActorId = linkedByActorId;
        this.leakCandidate = leakCandidate;
    }
}
