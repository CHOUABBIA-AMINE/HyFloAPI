/**
 *
 * @Project     : HyFloAPI
 * @Product     : Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : InspectionRun
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Class
 * @Layer       : Model
 * @Module      : Modules / Safety / Integrity
 * @Package     : dz.sh.hyflo.modules.safety.integrity.domain.model
 *
 * @Description : Stores InspectionRun evidence and validates its local invariants.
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
@Table(name = "T_50_03_04", uniqueConstraints = {
    @UniqueConstraint(name = "T_50_03_04_UK_01", columnNames = {"F_10", "F_01"})
})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class InspectionRun {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "F_00")
    private Long id;

    @Column(name = "F_01", nullable = false, updatable = false, length = 64)
    private String runNumber;

    @Column(name = "F_02", nullable = false, updatable = false)
    private Instant startedAt;

    @Column(name = "F_03", nullable = true, updatable = false)
    private Instant completedAt;

    @Column(name = "F_04", nullable = false, updatable = false, length = 64)
    private String methodCode;

    @Column(name = "F_05", nullable = true, updatable = false, length = 160)
    private String toolReference;

    @Column(name = "F_06", nullable = true, updatable = false)
    private Long inspectorActorId;

    @Column(name = "F_07", nullable = false, updatable = false)
    private Long pipelineSegmentId;

    @Column(name = "F_08", nullable = false, updatable = false)
    private Long topologyRevisionId;

    @Column(name = "F_09", nullable = true, updatable = false)
    private Long reportDocumentVersionId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_10", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_50_03_04_FK_01"))
    private InspectionCampaign inspectionCampaign;

    public InspectionRun(String runNumber, Instant startedAt, Instant completedAt, String methodCode,
            String toolReference, Long inspectorActorId, Long pipelineSegmentId, Long topologyRevisionId,
            Long reportDocumentVersionId, InspectionCampaign inspectionCampaign) {
        runNumber = runNumber == null ? null : runNumber.strip().toUpperCase(Locale.ROOT);
        if (runNumber == null || !runNumber.matches("[A-Z][A-Z0-9_.-]{0,63}")) {
            throw new IllegalArgumentException("Invalid runNumber");
        }
        if (startedAt == null) {
            throw new IllegalArgumentException("startedAt is required");
        }
        methodCode = methodCode == null ? null : methodCode.strip().toUpperCase(Locale.ROOT);
        if (methodCode == null || !methodCode.matches("[A-Z][A-Z0-9_.-]{0,63}")) {
            throw new IllegalArgumentException("Invalid methodCode");
        }
        if (toolReference != null && (toolReference.isBlank() || toolReference.length() > 160)) {
            throw new IllegalArgumentException("Invalid toolReference");
        }
        if (inspectorActorId != null && inspectorActorId <= 0) {
            throw new IllegalArgumentException("Invalid inspectorActorId");
        }
        if (pipelineSegmentId == null || pipelineSegmentId <= 0) {
            throw new IllegalArgumentException("Invalid pipelineSegmentId");
        }
        if (topologyRevisionId == null || topologyRevisionId <= 0) {
            throw new IllegalArgumentException("Invalid topologyRevisionId");
        }
        if (reportDocumentVersionId != null && reportDocumentVersionId <= 0) {
            throw new IllegalArgumentException("Invalid reportDocumentVersionId");
        }
        if (inspectionCampaign == null) {
            throw new IllegalArgumentException("inspectionCampaign is required");
        }
        if (completedAt != null && completedAt.isBefore(startedAt)) {
            throw new IllegalArgumentException("Inspection completion predates start");
        }

        this.runNumber = runNumber;
        this.startedAt = startedAt;
        this.completedAt = completedAt;
        this.methodCode = methodCode;
        this.toolReference = toolReference;
        this.inspectorActorId = inspectorActorId;
        this.pipelineSegmentId = pipelineSegmentId;
        this.topologyRevisionId = topologyRevisionId;
        this.reportDocumentVersionId = reportDocumentVersionId;
        this.inspectionCampaign = inspectionCampaign;
    }
}
