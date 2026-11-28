/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : TopologyRevision
 * @CreatedOn   : 11-28-2026
 * @UpdatedOn   : 11-28-2026
 *
 * @Type        : Class
 * @Layer       : Model
 * @Module      : Modules / Engineering / Topology
 * @Package     : dz.sh.hyflo.modules.engineering.topology.domain.model
 *
 * @Description : Persists owner-controlled TopologyRevision business data.
 */

package dz.sh.hyflo.modules.engineering.topology.domain.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Locale;
import java.util.Set;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "T_30_01_14", uniqueConstraints = {@UniqueConstraint(name = "T_30_01_14_UK_01", columnNames = {"F_07", "F_01"})})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class TopologyRevision {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "F_00")
    private Long id;

    @Column(name = "F_01", nullable = false, updatable = false)
    private int revisionNumber;

    @Size(max = 64)
    @NotBlank
    @Column(name = "F_02", nullable = false, updatable = false, length = 64)
    private String contentHash;

    @Column(name = "F_03", nullable = true, updatable = false)
    private Instant publishedAt;

    @Column(name = "F_04", nullable = false, updatable = false)
    private Long snapshotFileId;

    @Column(name = "F_05", nullable = true, updatable = false)
    private Long workflowInstanceId;

    @Column(name = "F_06", nullable = true, updatable = false)
    private Long publishedByActorId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_07", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_30_01_14_FK_01"))
    private PipelineSystem pipelineSystem;

    public TopologyRevision(int revisionNumber, String contentHash, Instant publishedAt, Long snapshotFileId, Long workflowInstanceId, Long publishedByActorId, PipelineSystem pipelineSystem) {
        if (revisionNumber <= 0) {
            throw new IllegalArgumentException("Invalid revisionNumber");
        }
        if (contentHash == null || (contentHash.isBlank() || contentHash.length() > 64)) {
            throw new IllegalArgumentException("Invalid contentHash");
        }
        if (snapshotFileId == null || snapshotFileId <= 0) {
            throw new IllegalArgumentException("Invalid snapshotFileId");
        }
        if (workflowInstanceId != null && workflowInstanceId <= 0) {
            throw new IllegalArgumentException("Invalid workflowInstanceId");
        }
        if (publishedByActorId != null && publishedByActorId <= 0) {
            throw new IllegalArgumentException("Invalid publishedByActorId");
        }
        if (pipelineSystem == null) {
            throw new IllegalArgumentException("pipelineSystem is required");
        }
        if (!contentHash.matches("[0-9a-f]{64}")) {
            throw new IllegalArgumentException("Expected lowercase SHA-256 hash");
        }
        if ((publishedAt == null) != (workflowInstanceId == null) || (publishedAt == null) != (publishedByActorId == null)) {
            throw new IllegalArgumentException("Publication evidence must be complete");
        }
        this.revisionNumber = revisionNumber;
        this.contentHash = contentHash;
        this.publishedAt = publishedAt;
        this.snapshotFileId = snapshotFileId;
        this.workflowInstanceId = workflowInstanceId;
        this.publishedByActorId = publishedByActorId;
        this.pipelineSystem = pipelineSystem;
    }
}
