/**
 *
 * @Project     : HyFloAPI
 * @Product     : Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : LeakCandidate
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Class
 * @Layer       : Model
 * @Module      : Modules / Safety / Leakdetection
 * @Package     : dz.sh.hyflo.modules.safety.leakdetection.domain.model
 *
 * @Description : Stores LeakCandidate evidence and validates its local invariants.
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
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "T_50_04_02", uniqueConstraints = {
    @UniqueConstraint(name = "T_50_04_02_UK_01", columnNames = {"F_01"})
})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class LeakCandidate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "F_00")
    private Long id;

    @Column(name = "F_01", nullable = false, updatable = false, length = 64)
    private String candidateNumber;

    @Column(name = "F_02", nullable = false, updatable = false)
    private Instant suspectedAt;

    @Column(name = "F_03", nullable = false, updatable = false)
    private Instant firstEvidenceAt;

    @Column(name = "F_04", nullable = false, updatable = false, length = 160)
    private String correlationId;

    @Column(name = "F_05", nullable = true, updatable = false, length = 1000)
    private String summary;

    @Column(name = "F_06", nullable = false, updatable = false, length = 160)
    private String methodRevision;

    @Column(name = "F_07", nullable = false, updatable = false)
    private Long pipelineSegmentId;

    @Column(name = "F_08", nullable = false, updatable = false)
    private Long topologyRevisionId;

    @Column(name = "F_09", nullable = false, updatable = false)
    private Long recordedByActorId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_10", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_50_04_02_FK_01"))
    private LeakClassification leakClassification;

    public LeakCandidate(String candidateNumber, Instant suspectedAt, Instant firstEvidenceAt, String correlationId,
            String summary, String methodRevision, Long pipelineSegmentId, Long topologyRevisionId,
            Long recordedByActorId, LeakClassification leakClassification) {
        candidateNumber = candidateNumber == null ? null : candidateNumber.strip().toUpperCase(Locale.ROOT);
        if (candidateNumber == null || !candidateNumber.matches("[A-Z][A-Z0-9_.-]{0,63}")) {
            throw new IllegalArgumentException("Invalid candidateNumber");
        }
        if (suspectedAt == null) {
            throw new IllegalArgumentException("suspectedAt is required");
        }
        if (firstEvidenceAt == null) {
            throw new IllegalArgumentException("firstEvidenceAt is required");
        }
        if (correlationId == null || correlationId.isBlank() || correlationId.length() > 160) {
            throw new IllegalArgumentException("Invalid correlationId");
        }
        if (summary != null && (summary.isBlank() || summary.length() > 1000)) {
            throw new IllegalArgumentException("Invalid summary");
        }
        if (methodRevision == null || methodRevision.isBlank() || methodRevision.length() > 160) {
            throw new IllegalArgumentException("Invalid methodRevision");
        }
        if (pipelineSegmentId == null || pipelineSegmentId <= 0) {
            throw new IllegalArgumentException("Invalid pipelineSegmentId");
        }
        if (topologyRevisionId == null || topologyRevisionId <= 0) {
            throw new IllegalArgumentException("Invalid topologyRevisionId");
        }
        if (recordedByActorId == null || recordedByActorId <= 0) {
            throw new IllegalArgumentException("Invalid recordedByActorId");
        }
        if (leakClassification == null) {
            throw new IllegalArgumentException("leakClassification is required");
        }
        if (!"METHOD".equals(leakClassification.getScopeCode())) {
            throw new IllegalArgumentException("leakClassification must have scope METHOD");
        }
        if (firstEvidenceAt.isAfter(suspectedAt)) {
            throw new IllegalArgumentException("First evidence follows suspicion");
        }

        this.candidateNumber = candidateNumber;
        this.suspectedAt = suspectedAt;
        this.firstEvidenceAt = firstEvidenceAt;
        this.correlationId = correlationId;
        this.summary = summary;
        this.methodRevision = methodRevision;
        this.pipelineSegmentId = pipelineSegmentId;
        this.topologyRevisionId = topologyRevisionId;
        this.recordedByActorId = recordedByActorId;
        this.leakClassification = leakClassification;
    }
}
