/**
 *
 * @Project     : HyFloAPI
 * @Product     : Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : IncidentLink
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Class
 * @Layer       : Model
 * @Module      : Modules / Safety / Incident
 * @Package     : dz.sh.hyflo.modules.safety.incident.domain.model
 *
 * @Description : Stores IncidentLink evidence and validates its local invariants.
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
@Table(name = "T_50_02_03", uniqueConstraints = {
    @UniqueConstraint(name = "T_50_02_03_UK_01", columnNames = {"F_04", "F_05", "F_06"})
})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class IncidentLink {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "F_00")
    private Long id;

    @Column(name = "F_01", nullable = false, updatable = false)
    private Instant linkedAt;

    @Column(name = "F_02", nullable = false, updatable = false, length = 1000)
    private String reason;

    @Column(name = "F_03", nullable = false, updatable = false)
    private Long linkedByActorId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_04", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_50_02_03_FK_01"))
    private Incident incident;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_05", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_50_02_03_FK_02"))
    private Incident relatedIncident;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_06", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_50_02_03_FK_03"))
    private IncidentClassification linkTypeIncidentClassification;

    public IncidentLink(Instant linkedAt, String reason, Long linkedByActorId, Incident incident,
            Incident relatedIncident, IncidentClassification linkTypeIncidentClassification) {
        if (linkedAt == null) {
            throw new IllegalArgumentException("linkedAt is required");
        }
        if (reason == null || reason.isBlank() || reason.length() > 1000) {
            throw new IllegalArgumentException("Invalid reason");
        }
        if (linkedByActorId == null || linkedByActorId <= 0) {
            throw new IllegalArgumentException("Invalid linkedByActorId");
        }
        if (incident == null) {
            throw new IllegalArgumentException("incident is required");
        }
        if (relatedIncident == null) {
            throw new IllegalArgumentException("relatedIncident is required");
        }
        if (linkTypeIncidentClassification == null) {
            throw new IllegalArgumentException("linkTypeIncidentClassification is required");
        }
        if (!"LINK_TYPE".equals(linkTypeIncidentClassification.getScopeCode())) {
            throw new IllegalArgumentException("linkTypeIncidentClassification must have scope LINK_TYPE");
        }
        if (incident == relatedIncident || (incident.getId() != null && incident.getId().equals(relatedIncident.getId()))) {
            throw new IllegalArgumentException("An incident cannot link to itself");
        }
        if (linkedAt.isBefore(incident.getReportedAt()) || linkedAt.isBefore(relatedIncident.getReportedAt())) {
            throw new IllegalArgumentException("Link predates an incident report");
        }

        this.linkedAt = linkedAt;
        this.reason = reason;
        this.linkedByActorId = linkedByActorId;
        this.incident = incident;
        this.relatedIncident = relatedIncident;
        this.linkTypeIncidentClassification = linkTypeIncidentClassification;
    }
}
