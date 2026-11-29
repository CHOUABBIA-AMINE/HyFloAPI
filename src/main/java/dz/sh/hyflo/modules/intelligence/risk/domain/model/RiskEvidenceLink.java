/**
 *
 * @Project     : HyFloAPI
 * @Product     : Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : RiskEvidenceLink
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Class
 * @Layer       : Model
 * @Module      : Modules / Intelligence / Risk
 * @Package     : dz.sh.hyflo.modules.intelligence.risk.domain.model
 *
 * @Description : Persists immutable business data and enforces local invariants.
 */

package dz.sh.hyflo.modules.intelligence.risk.domain.model;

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
@Table(name = "T_60_02_06", uniqueConstraints = {
    @UniqueConstraint(name = "T_60_02_06_UK_01", columnNames = {"F_09", "F_01"}),
    @UniqueConstraint(name = "T_60_02_06_UK_02", columnNames = {"F_09", "F_02", "F_06", "F_03"})
})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class RiskEvidenceLink {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "F_00")
    private Long id;

    @Column(name = "F_01", nullable = false, updatable = false)
    private int sequence;

    @Column(name = "F_02", nullable = false, updatable = false, length = 64)
    private String sourceKind;

    @Column(name = "F_03", nullable = false, updatable = false, length = 160, columnDefinition = "varchar(160) character set utf8mb4 collate utf8mb4_0900_bin")
    private String sourceRevisionKey;

    @Column(name = "F_04", nullable = false, updatable = false, length = 64)
    private String evidenceHash;

    @Column(name = "F_05", nullable = false, updatable = false)
    private Instant linkedAt;

    @Column(name = "F_06", nullable = false, updatable = false)
    private Long sourceRecordId;

    @Column(name = "F_07", nullable = false, updatable = false)
    private Long evidenceFileId;

    @Column(name = "F_08", nullable = false, updatable = false)
    private Long linkedByActorId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_09", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_60_02_06_FK_01"))
    private RiskAssessment riskAssessment;

    public RiskEvidenceLink(int sequence, String sourceKind, String sourceRevisionKey, String evidenceHash,
            Instant linkedAt, Long sourceRecordId, Long evidenceFileId, Long linkedByActorId,
            RiskAssessment riskAssessment) {
        if (sequence <= 0) {
            throw new IllegalArgumentException("Invalid sequence");
        }
        sourceKind = sourceKind == null ? null : sourceKind.strip().toUpperCase(Locale.ROOT);
        if (sourceKind == null || !sourceKind.matches("[A-Z][A-Z0-9_.-]{0,63}")) {
            throw new IllegalArgumentException("Invalid sourceKind");
        }
        if (sourceRevisionKey == null || sourceRevisionKey.isBlank() || sourceRevisionKey.length() > 160) {
            throw new IllegalArgumentException("Invalid sourceRevisionKey");
        }
        if (evidenceHash == null || !evidenceHash.matches("[0-9a-f]{64}")) {
            throw new IllegalArgumentException("Invalid evidenceHash");
        }
        if (linkedAt == null) {
            throw new IllegalArgumentException("linkedAt is required");
        }
        if (sourceRecordId == null || sourceRecordId <= 0) {
            throw new IllegalArgumentException("Invalid sourceRecordId");
        }
        if (evidenceFileId == null || evidenceFileId <= 0) {
            throw new IllegalArgumentException("Invalid evidenceFileId");
        }
        if (linkedByActorId == null || linkedByActorId <= 0) {
            throw new IllegalArgumentException("Invalid linkedByActorId");
        }
        if (riskAssessment == null) {
            throw new IllegalArgumentException("riskAssessment is required");
        }
        if (!Set.of("INCIDENT", "INTEGRITY_ASSESSMENT", "HSE_CASE", "TOPOLOGY_REVISION", "DOCUMENT_VERSION").contains(sourceKind)) {
            throw new IllegalArgumentException("Unsupported source kind");
        }
        if (linkedAt.isBefore(riskAssessment.getAssessedAt())) {
            throw new IllegalArgumentException("Evidence link predates the assessment");
        }

        this.sequence = sequence;
        this.sourceKind = sourceKind;
        this.sourceRevisionKey = sourceRevisionKey;
        this.evidenceHash = evidenceHash;
        this.linkedAt = linkedAt;
        this.sourceRecordId = sourceRecordId;
        this.evidenceFileId = evidenceFileId;
        this.linkedByActorId = linkedByActorId;
        this.riskAssessment = riskAssessment;
    }
}
