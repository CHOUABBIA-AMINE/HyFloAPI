/**
 *
 * @Project     : HyFloAPI
 * @Product     : Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : PermitToWork
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Class
 * @Layer       : Model
 * @Module      : Modules / Safety / Hse
 * @Package     : dz.sh.hyflo.modules.safety.hse.domain.model
 *
 * @Description : Stores PermitToWork evidence and validates its local invariants.
 */

package dz.sh.hyflo.modules.safety.hse.domain.model;

import dz.sh.hyflo.modules.engineering.topology.contract.EngineeringTargetKind;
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
@Table(name = "T_50_05_07", uniqueConstraints = {
    @UniqueConstraint(name = "T_50_05_07_UK_01", columnNames = {"F_01"})
})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PermitToWork {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "F_00")
    private Long id;

    @Column(name = "F_01", nullable = false, updatable = false, length = 64)
    private String permitNumber;

    @Column(name = "F_02", nullable = false, updatable = false, length = 160)
    private String title;

    @Column(name = "F_03", nullable = false, updatable = false, length = 1000)
    private String workDescription;

    @Column(name = "F_04", nullable = false, updatable = false, length = 64)
    private String targetTypeCode;

    @Column(name = "F_05", nullable = false, updatable = false)
    private Instant requestedAt;

    @Column(name = "F_06", nullable = false, updatable = false)
    private Instant validFrom;

    @Column(name = "F_07", nullable = false, updatable = false)
    private Instant validTo;

    @Column(name = "F_08", nullable = true, updatable = false)
    private Instant approvedAt;

    @Column(name = "F_09", nullable = false, updatable = false)
    private Long targetId;

    @Column(name = "F_10", nullable = false, updatable = false)
    private Long requestedByActorId;

    @Column(name = "F_11", nullable = true, updatable = false)
    private Long approvedByActorId;

    @Column(name = "F_12", nullable = true, updatable = false)
    private Long workflowInstanceId;

    @Column(name = "F_13", nullable = true, updatable = false)
    private Long evidenceDocumentVersionId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_14", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_50_05_07_FK_01"))
    private HseClassification typeHseClassification;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_15", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_50_05_07_FK_02"))
    private HseClassification statusHseClassification;

    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "F_16", referencedColumnName = "F_00", nullable = true, updatable = false, foreignKey = @ForeignKey(name = "T_50_05_07_FK_03"))
    private HseCase hseCase;

    public PermitToWork(String permitNumber, String title, String workDescription, String targetTypeCode,
            Instant requestedAt, Instant validFrom, Instant validTo, Instant approvedAt, Long targetId,
            Long requestedByActorId, Long approvedByActorId, Long workflowInstanceId,
            Long evidenceDocumentVersionId, HseClassification typeHseClassification,
            HseClassification statusHseClassification, HseCase hseCase) {
        permitNumber = permitNumber == null ? null : permitNumber.strip().toUpperCase(Locale.ROOT);
        if (permitNumber == null || !permitNumber.matches("[A-Z][A-Z0-9_.-]{0,63}")) {
            throw new IllegalArgumentException("Invalid permitNumber");
        }
        if (title == null || title.isBlank() || title.length() > 160) {
            throw new IllegalArgumentException("Invalid title");
        }
        if (workDescription == null || workDescription.isBlank() || workDescription.length() > 1000) {
            throw new IllegalArgumentException("Invalid workDescription");
        }
        targetTypeCode = targetTypeCode == null ? null : targetTypeCode.strip().toUpperCase(Locale.ROOT);
        if (targetTypeCode == null || !targetTypeCode.matches("[A-Z][A-Z0-9_.-]{0,63}")) {
            throw new IllegalArgumentException("Invalid targetTypeCode");
        }
        if (!EngineeringTargetKind.supports(targetTypeCode)) {
            throw new IllegalArgumentException("Unsupported targetTypeCode");
        }
        if (requestedAt == null) {
            throw new IllegalArgumentException("requestedAt is required");
        }
        if (validFrom == null) {
            throw new IllegalArgumentException("validFrom is required");
        }
        if (validTo == null) {
            throw new IllegalArgumentException("validTo is required");
        }
        if (targetId == null || targetId <= 0) {
            throw new IllegalArgumentException("Invalid targetId");
        }
        if (requestedByActorId == null || requestedByActorId <= 0) {
            throw new IllegalArgumentException("Invalid requestedByActorId");
        }
        if (approvedByActorId != null && approvedByActorId <= 0) {
            throw new IllegalArgumentException("Invalid approvedByActorId");
        }
        if (workflowInstanceId != null && workflowInstanceId <= 0) {
            throw new IllegalArgumentException("Invalid workflowInstanceId");
        }
        if (evidenceDocumentVersionId != null && evidenceDocumentVersionId <= 0) {
            throw new IllegalArgumentException("Invalid evidenceDocumentVersionId");
        }
        if (typeHseClassification == null) {
            throw new IllegalArgumentException("typeHseClassification is required");
        }
        if (!"PERMIT_TYPE".equals(typeHseClassification.getScopeCode())) {
            throw new IllegalArgumentException("typeHseClassification must have scope PERMIT_TYPE");
        }
        if (statusHseClassification == null) {
            throw new IllegalArgumentException("statusHseClassification is required");
        }
        if (!"PERMIT_STATUS".equals(statusHseClassification.getScopeCode())) {
            throw new IllegalArgumentException("statusHseClassification must have scope PERMIT_STATUS");
        }
        if (!validTo.isAfter(validFrom)) {
            throw new IllegalArgumentException("Invalid permit validity period");
        }
        if ((approvedAt == null) != (approvedByActorId == null) || (approvedAt == null) != (workflowInstanceId == null)) {
            throw new IllegalArgumentException("Permit approval requires time, actor and workflow");
        }
        if (approvedAt != null
                && (approvedAt.isBefore(requestedAt)
                || !approvedAt.isBefore(validTo)
                || approvedByActorId.equals(requestedByActorId))) {
            throw new IllegalArgumentException("Permit requires a timely independent approval");
        }

        this.permitNumber = permitNumber;
        this.title = title;
        this.workDescription = workDescription;
        this.targetTypeCode = targetTypeCode;
        this.requestedAt = requestedAt;
        this.validFrom = validFrom;
        this.validTo = validTo;
        this.approvedAt = approvedAt;
        this.targetId = targetId;
        this.requestedByActorId = requestedByActorId;
        this.approvedByActorId = approvedByActorId;
        this.workflowInstanceId = workflowInstanceId;
        this.evidenceDocumentVersionId = evidenceDocumentVersionId;
        this.typeHseClassification = typeHseClassification;
        this.statusHseClassification = statusHseClassification;
        this.hseCase = hseCase;
    }
}
