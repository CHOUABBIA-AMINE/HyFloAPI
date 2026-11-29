/**
 *
 * @Project     : HyFloAPI
 * @Product     : Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : IncidentImpact
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Class
 * @Layer       : Model
 * @Module      : Modules / Safety / Incident
 * @Package     : dz.sh.hyflo.modules.safety.incident.domain.model
 *
 * @Description : Stores IncidentImpact evidence and validates its local invariants.
 */

package dz.sh.hyflo.modules.safety.incident.domain.model;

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
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Locale;
import java.util.Set;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "T_50_02_04")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class IncidentImpact {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "F_00")
    private Long id;

    @Column(name = "F_01", nullable = true, updatable = false, length = 64)
    private String affectedTargetTypeCode;

    @Column(name = "F_02", nullable = true, updatable = false, precision = 24, scale = 9)
    private BigDecimal estimatedLoss;

    @Column(name = "F_03", nullable = true, updatable = false)
    private Long downtimeMinutes;

    @Column(name = "F_04", nullable = true, updatable = false, length = 1000)
    private String description;

    @Column(name = "F_05", nullable = false, updatable = false)
    private Instant assessedAt;

    @Column(name = "F_06", nullable = true, updatable = false)
    private Long affectedTargetId;

    @Column(name = "F_07", nullable = true, updatable = false)
    private Long topologyRevisionId;

    @Column(name = "F_08", nullable = true, updatable = false)
    private Long lossUnitId;

    @Column(name = "F_09", nullable = true, updatable = false)
    private Long evidenceDocumentVersionId;

    @Column(name = "F_10", nullable = false, updatable = false)
    private Long assessedByActorId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_11", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_50_02_04_FK_01"))
    private Incident incident;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_12", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_50_02_04_FK_02"))
    private IncidentClassification impactLevelIncidentClassification;

    public IncidentImpact(String affectedTargetTypeCode, BigDecimal estimatedLoss, Long downtimeMinutes,
            String description, Instant assessedAt, Long affectedTargetId, Long topologyRevisionId,
            Long lossUnitId, Long evidenceDocumentVersionId, Long assessedByActorId, Incident incident,
            IncidentClassification impactLevelIncidentClassification) {
        affectedTargetTypeCode = affectedTargetTypeCode == null ? null : affectedTargetTypeCode.strip().toUpperCase(Locale.ROOT);
        if (affectedTargetTypeCode != null && !affectedTargetTypeCode.matches("[A-Z][A-Z0-9_.-]{0,63}")) {
            throw new IllegalArgumentException("Invalid affectedTargetTypeCode");
        }
        if (affectedTargetTypeCode != null
                && !EngineeringTargetKind.supports(affectedTargetTypeCode)) {
            throw new IllegalArgumentException("Unsupported affectedTargetTypeCode");
        }
        if (estimatedLoss != null
                && (estimatedLoss.stripTrailingZeros().scale() > 9
                || estimatedLoss.precision() - estimatedLoss.scale() > 15)) {
            throw new IllegalArgumentException("estimatedLoss exceeds decimal precision");
        }
        if (downtimeMinutes != null && downtimeMinutes < 0) {
            throw new IllegalArgumentException("Invalid downtimeMinutes");
        }
        if (description != null && (description.isBlank() || description.length() > 1000)) {
            throw new IllegalArgumentException("Invalid description");
        }
        if (assessedAt == null) {
            throw new IllegalArgumentException("assessedAt is required");
        }
        if (affectedTargetId != null && affectedTargetId <= 0) {
            throw new IllegalArgumentException("Invalid affectedTargetId");
        }
        if (topologyRevisionId != null && topologyRevisionId <= 0) {
            throw new IllegalArgumentException("Invalid topologyRevisionId");
        }
        if (lossUnitId != null && lossUnitId <= 0) {
            throw new IllegalArgumentException("Invalid lossUnitId");
        }
        if (evidenceDocumentVersionId != null && evidenceDocumentVersionId <= 0) {
            throw new IllegalArgumentException("Invalid evidenceDocumentVersionId");
        }
        if (assessedByActorId == null || assessedByActorId <= 0) {
            throw new IllegalArgumentException("Invalid assessedByActorId");
        }
        if (incident == null) {
            throw new IllegalArgumentException("incident is required");
        }
        if (impactLevelIncidentClassification == null) {
            throw new IllegalArgumentException("impactLevelIncidentClassification is required");
        }
        if (!"IMPACT_LEVEL".equals(impactLevelIncidentClassification.getScopeCode())) {
            throw new IllegalArgumentException("impactLevelIncidentClassification must have scope IMPACT_LEVEL");
        }
        if ((affectedTargetTypeCode == null) != (affectedTargetId == null)
                || (affectedTargetId == null) != (topologyRevisionId == null)) {
            throw new IllegalArgumentException("Affected target requires type, ID and topology revision");
        }
        if ((estimatedLoss == null) != (lossUnitId == null) || (estimatedLoss != null && estimatedLoss.signum() < 0)) {
            throw new IllegalArgumentException("Estimated loss requires a nonnegative quantity and unit");
        }
        if (assessedAt.isBefore(incident.getReportedAt())) {
            throw new IllegalArgumentException("Impact assessment predates incident report");
        }

        this.affectedTargetTypeCode = affectedTargetTypeCode;
        this.estimatedLoss = estimatedLoss;
        this.downtimeMinutes = downtimeMinutes;
        this.description = description;
        this.assessedAt = assessedAt;
        this.affectedTargetId = affectedTargetId;
        this.topologyRevisionId = topologyRevisionId;
        this.lossUnitId = lossUnitId;
        this.evidenceDocumentVersionId = evidenceDocumentVersionId;
        this.assessedByActorId = assessedByActorId;
        this.incident = incident;
        this.impactLevelIncidentClassification = impactLevelIncidentClassification;
    }
}
