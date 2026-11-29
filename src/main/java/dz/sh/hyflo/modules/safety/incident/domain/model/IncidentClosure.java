/**
 *
 * @Project     : HyFloAPI
 * @Product     : Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : IncidentClosure
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Class
 * @Layer       : Model
 * @Module      : Modules / Safety / Incident
 * @Package     : dz.sh.hyflo.modules.safety.incident.domain.model
 *
 * @Description : Stores IncidentClosure evidence and validates its local invariants.
 */

package dz.sh.hyflo.modules.safety.incident.domain.model;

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
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "T_50_02_07", uniqueConstraints = {
    @UniqueConstraint(name = "T_50_02_07_UK_01", columnNames = {"F_07"})
})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class IncidentClosure {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "F_00")
    private Long id;

    @Column(name = "F_01", nullable = true, updatable = false)
    private Instant containedAt;

    @Column(name = "F_02", nullable = false, updatable = false)
    private Instant resolvedAt;

    @Column(name = "F_03", nullable = false, updatable = false)
    private Instant closedAt;

    @Column(name = "F_04", nullable = false, updatable = false, length = 1000)
    private String reason;

    @Column(name = "F_05", nullable = false, updatable = false)
    private Long closedByActorId;

    @Column(name = "F_06", nullable = false, updatable = false)
    private Long workflowInstanceId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_07", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_50_02_07_FK_01"))
    private Incident incident;

    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "F_08", referencedColumnName = "F_00", nullable = true, updatable = false, foreignKey = @ForeignKey(name = "T_50_02_07_FK_02"))
    private IncidentInvestigation incidentInvestigation;

    public IncidentClosure(Instant containedAt, Instant resolvedAt, Instant closedAt, String reason,
            Long closedByActorId, Long workflowInstanceId, Incident incident,
            IncidentInvestigation incidentInvestigation) {
        if (resolvedAt == null) {
            throw new IllegalArgumentException("resolvedAt is required");
        }
        if (closedAt == null) {
            throw new IllegalArgumentException("closedAt is required");
        }
        if (reason == null || reason.isBlank() || reason.length() > 1000) {
            throw new IllegalArgumentException("Invalid reason");
        }
        if (closedByActorId == null || closedByActorId <= 0) {
            throw new IllegalArgumentException("Invalid closedByActorId");
        }
        if (workflowInstanceId == null || workflowInstanceId <= 0) {
            throw new IllegalArgumentException("Invalid workflowInstanceId");
        }
        if (incident == null) {
            throw new IllegalArgumentException("incident is required");
        }
        if (resolvedAt.isBefore(incident.getReportedAt())
                || closedAt.isBefore(resolvedAt)
                || (containedAt != null
                && (containedAt.isBefore(incident.getOccurredAt())
                || containedAt.isAfter(resolvedAt)))) {
            throw new IllegalArgumentException("Invalid incident closure chronology");
        }
        if (incidentInvestigation != null
                && incidentInvestigation.getIncident() != incident
                && (incident.getId() == null
                || !incident.getId().equals(incidentInvestigation.getIncident().getId()))) {
            throw new IllegalArgumentException("Closure investigation belongs to a different incident");
        }
        if (incidentInvestigation != null && incidentInvestigation.getRecordedAt().isAfter(closedAt)) {
            throw new IllegalArgumentException("Closure predates linked investigation");
        }

        this.containedAt = containedAt;
        this.resolvedAt = resolvedAt;
        this.closedAt = closedAt;
        this.reason = reason;
        this.closedByActorId = closedByActorId;
        this.workflowInstanceId = workflowInstanceId;
        this.incident = incident;
        this.incidentInvestigation = incidentInvestigation;
    }
}
