/**
 *
 * @Project     : HyFloAPI
 * @Product     : Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : HseCase
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Class
 * @Layer       : Model
 * @Module      : Modules / Safety / Hse
 * @Package     : dz.sh.hyflo.modules.safety.hse.domain.model
 *
 * @Description : Stores HseCase evidence and validates its local invariants.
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
@Table(name = "T_50_05_02", uniqueConstraints = {
    @UniqueConstraint(name = "T_50_05_02_UK_01", columnNames = {"F_01"})
})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class HseCase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "F_00")
    private Long id;

    @Column(name = "F_01", nullable = false, updatable = false, length = 64)
    private String caseNumber;

    @Column(name = "F_02", nullable = false, updatable = false, length = 160)
    private String title;

    @Column(name = "F_03", nullable = true, updatable = false, length = 1000)
    private String description;

    @Column(name = "F_04", nullable = false, updatable = false)
    private Instant occurredAt;

    @Column(name = "F_05", nullable = false, updatable = false)
    private Instant reportedAt;

    @Column(name = "F_06", nullable = false, updatable = false, length = 160)
    private String correlationId;

    @Column(name = "F_07", nullable = false, updatable = false)
    private Long reportedByActorId;

    @Column(name = "F_08", nullable = false, updatable = false)
    private Long responsibleOrganizationUnitId;

    @Column(name = "F_09", nullable = true, updatable = false)
    private Long incidentId;

    @Column(name = "F_10", nullable = true, updatable = false, length = 64)
    private String subjectTypeCode;

    @Column(name = "F_11", nullable = true, updatable = false)
    private Long subjectId;

    @Column(name = "F_12", nullable = true, updatable = false)
    private Long topologyRevisionId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_13", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_50_05_02_FK_01"))
    private HseClassification typeHseClassification;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_14", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_50_05_02_FK_02"))
    private HseClassification severityHseClassification;

    public HseCase(String caseNumber, String title, String description, Instant occurredAt, Instant reportedAt,
            String correlationId, Long reportedByActorId, Long responsibleOrganizationUnitId, Long incidentId,
            String subjectTypeCode, Long subjectId, Long topologyRevisionId,
            HseClassification typeHseClassification, HseClassification severityHseClassification) {
        caseNumber = caseNumber == null ? null : caseNumber.strip().toUpperCase(Locale.ROOT);
        if (caseNumber == null || !caseNumber.matches("[A-Z][A-Z0-9_.-]{0,63}")) {
            throw new IllegalArgumentException("Invalid caseNumber");
        }
        if (title == null || title.isBlank() || title.length() > 160) {
            throw new IllegalArgumentException("Invalid title");
        }
        if (description != null && (description.isBlank() || description.length() > 1000)) {
            throw new IllegalArgumentException("Invalid description");
        }
        if (occurredAt == null) {
            throw new IllegalArgumentException("occurredAt is required");
        }
        if (reportedAt == null) {
            throw new IllegalArgumentException("reportedAt is required");
        }
        if (correlationId == null || correlationId.isBlank() || correlationId.length() > 160) {
            throw new IllegalArgumentException("Invalid correlationId");
        }
        if (reportedByActorId == null || reportedByActorId <= 0) {
            throw new IllegalArgumentException("Invalid reportedByActorId");
        }
        if (responsibleOrganizationUnitId == null || responsibleOrganizationUnitId <= 0) {
            throw new IllegalArgumentException("Invalid responsibleOrganizationUnitId");
        }
        if (incidentId != null && incidentId <= 0) {
            throw new IllegalArgumentException("Invalid incidentId");
        }
        subjectTypeCode = subjectTypeCode == null ? null : subjectTypeCode.strip().toUpperCase(Locale.ROOT);
        if (subjectTypeCode != null && !subjectTypeCode.matches("[A-Z][A-Z0-9_.-]{0,63}")) {
            throw new IllegalArgumentException("Invalid subjectTypeCode");
        }
        if (subjectTypeCode != null
                && !EngineeringTargetKind.supports(subjectTypeCode)) {
            throw new IllegalArgumentException("Unsupported subjectTypeCode");
        }
        if (subjectId != null && subjectId <= 0) {
            throw new IllegalArgumentException("Invalid subjectId");
        }
        if (topologyRevisionId != null && topologyRevisionId <= 0) {
            throw new IllegalArgumentException("Invalid topologyRevisionId");
        }
        if (typeHseClassification == null) {
            throw new IllegalArgumentException("typeHseClassification is required");
        }
        if (!"CASE_TYPE".equals(typeHseClassification.getScopeCode())) {
            throw new IllegalArgumentException("typeHseClassification must have scope CASE_TYPE");
        }
        if (severityHseClassification == null) {
            throw new IllegalArgumentException("severityHseClassification is required");
        }
        if (!"SEVERITY".equals(severityHseClassification.getScopeCode())) {
            throw new IllegalArgumentException("severityHseClassification must have scope SEVERITY");
        }
        if (reportedAt.isBefore(occurredAt)) {
            throw new IllegalArgumentException("Case report predates occurrence");
        }
        if ((subjectTypeCode == null) != (subjectId == null) || (subjectId == null) != (topologyRevisionId == null)) {
            throw new IllegalArgumentException("Case subject requires type, ID and topology revision");
        }

        this.caseNumber = caseNumber;
        this.title = title;
        this.description = description;
        this.occurredAt = occurredAt;
        this.reportedAt = reportedAt;
        this.correlationId = correlationId;
        this.reportedByActorId = reportedByActorId;
        this.responsibleOrganizationUnitId = responsibleOrganizationUnitId;
        this.incidentId = incidentId;
        this.subjectTypeCode = subjectTypeCode;
        this.subjectId = subjectId;
        this.topologyRevisionId = topologyRevisionId;
        this.typeHseClassification = typeHseClassification;
        this.severityHseClassification = severityHseClassification;
    }
}
