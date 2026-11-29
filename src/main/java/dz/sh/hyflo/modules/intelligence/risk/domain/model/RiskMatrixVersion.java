/**
 *
 * @Project     : HyFloAPI
 * @Product     : Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : RiskMatrixVersion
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
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "T_60_02_03", uniqueConstraints = {
    @UniqueConstraint(name = "T_60_02_03_UK_01", columnNames = {"F_12", "F_01"})
})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class RiskMatrixVersion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "F_00")
    private Long id;

    @Column(name = "F_01", nullable = false, updatable = false)
    private int revisionNumber;

    @Column(name = "F_02", nullable = false, updatable = false, length = 64)
    private String methodCode;

    @Column(name = "F_03", nullable = false, updatable = false, length = 160)
    private String methodVersion;

    @Column(name = "F_04", nullable = false, updatable = false, length = 64)
    private String definitionHash;

    @Column(name = "F_05", nullable = false, updatable = false)
    private Instant effectiveFrom;

    @Column(name = "F_06", nullable = true, updatable = false)
    private Instant effectiveTo;

    @Column(name = "F_07", nullable = true, updatable = false)
    private Instant approvedAt;

    @Column(name = "F_08", nullable = false, updatable = false)
    private Long definitionFileId;

    @Column(name = "F_09", nullable = false, updatable = false)
    private Long createdByActorId;

    @Column(name = "F_10", nullable = true, updatable = false)
    private Long approvedByActorId;

    @Column(name = "F_11", nullable = true, updatable = false)
    private Long workflowInstanceId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_12", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_60_02_03_FK_01"))
    private RiskMatrix riskMatrix;

    public RiskMatrixVersion(int revisionNumber, String methodCode, String methodVersion, String definitionHash,
            Instant effectiveFrom, Instant effectiveTo, Instant approvedAt, Long definitionFileId,
            Long createdByActorId, Long approvedByActorId, Long workflowInstanceId, RiskMatrix riskMatrix) {
        if (revisionNumber <= 0) {
            throw new IllegalArgumentException("Invalid revisionNumber");
        }
        methodCode = methodCode == null ? null : methodCode.strip().toUpperCase(Locale.ROOT);
        if (methodCode == null || !methodCode.matches("[A-Z][A-Z0-9_.-]{0,63}")) {
            throw new IllegalArgumentException("Invalid methodCode");
        }
        if (methodVersion == null || methodVersion.isBlank() || methodVersion.length() > 160) {
            throw new IllegalArgumentException("Invalid methodVersion");
        }
        if (definitionHash == null || !definitionHash.matches("[0-9a-f]{64}")) {
            throw new IllegalArgumentException("Invalid definitionHash");
        }
        if (effectiveFrom == null) {
            throw new IllegalArgumentException("effectiveFrom is required");
        }
        if (definitionFileId == null || definitionFileId <= 0) {
            throw new IllegalArgumentException("Invalid definitionFileId");
        }
        if (createdByActorId == null || createdByActorId <= 0) {
            throw new IllegalArgumentException("Invalid createdByActorId");
        }
        if (approvedByActorId != null && approvedByActorId <= 0) {
            throw new IllegalArgumentException("Invalid approvedByActorId");
        }
        if (workflowInstanceId != null && workflowInstanceId <= 0) {
            throw new IllegalArgumentException("Invalid workflowInstanceId");
        }
        if (riskMatrix == null) {
            throw new IllegalArgumentException("riskMatrix is required");
        }
        if (effectiveTo != null && !effectiveTo.isAfter(effectiveFrom)) {
            throw new IllegalArgumentException("Matrix validity window must be ordered");
        }
        if ((approvedAt == null) != (approvedByActorId == null) || (approvedAt == null) != (workflowInstanceId == null)) {
            throw new IllegalArgumentException("Matrix approval requires time, actor and workflow evidence");
        }
        if (approvedAt != null
                && (approvedAt.isBefore(riskMatrix.getCreatedAt())
                || (effectiveTo != null
                && !approvedAt.isBefore(effectiveTo)))) {
            throw new IllegalArgumentException("Invalid matrix approval time");
        }

        this.revisionNumber = revisionNumber;
        this.methodCode = methodCode;
        this.methodVersion = methodVersion;
        this.definitionHash = definitionHash;
        this.effectiveFrom = effectiveFrom;
        this.effectiveTo = effectiveTo;
        this.approvedAt = approvedAt;
        this.definitionFileId = definitionFileId;
        this.createdByActorId = createdByActorId;
        this.approvedByActorId = approvedByActorId;
        this.workflowInstanceId = workflowInstanceId;
        this.riskMatrix = riskMatrix;
    }
}
