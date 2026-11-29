/**
 *
 * @Project     : HyFloAPI
 * @Product     : Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : IncidentResponseAction
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Class
 * @Layer       : Model
 * @Module      : Modules / Safety / Incident
 * @Package     : dz.sh.hyflo.modules.safety.incident.domain.model
 *
 * @Description : Stores IncidentResponseAction evidence and validates its local invariants.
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
@Table(name = "T_50_02_05", uniqueConstraints = {
    @UniqueConstraint(name = "T_50_02_05_UK_01", columnNames = {"F_10", "F_01"})
})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class IncidentResponseAction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "F_00")
    private Long id;

    @Column(name = "F_01", nullable = false, updatable = false)
    private int sequence;

    @Column(name = "F_02", nullable = false, updatable = false, length = 1000)
    private String description;

    @Column(name = "F_03", nullable = false, updatable = false)
    private Instant assignedAt;

    @Column(name = "F_04", nullable = true, updatable = false)
    private Instant dueAt;

    @Column(name = "F_05", nullable = true, updatable = false)
    private Instant completedAt;

    @Column(name = "F_06", nullable = true, updatable = false, length = 1000)
    private String completionSummary;

    @Column(name = "F_07", nullable = false, updatable = false)
    private Long assignedActorId;

    @Column(name = "F_08", nullable = false, updatable = false)
    private Long assignedByActorId;

    @Column(name = "F_09", nullable = true, updatable = false)
    private Long completedByActorId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_10", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_50_02_05_FK_01"))
    private Incident incident;

    public IncidentResponseAction(int sequence, String description, Instant assignedAt, Instant dueAt,
            Instant completedAt, String completionSummary, Long assignedActorId, Long assignedByActorId,
            Long completedByActorId, Incident incident) {
        if (sequence <= 0) {
            throw new IllegalArgumentException("Invalid sequence");
        }
        if (description == null || description.isBlank() || description.length() > 1000) {
            throw new IllegalArgumentException("Invalid description");
        }
        if (assignedAt == null) {
            throw new IllegalArgumentException("assignedAt is required");
        }
        if (completionSummary != null && (completionSummary.isBlank() || completionSummary.length() > 1000)) {
            throw new IllegalArgumentException("Invalid completionSummary");
        }
        if (assignedActorId == null || assignedActorId <= 0) {
            throw new IllegalArgumentException("Invalid assignedActorId");
        }
        if (assignedByActorId == null || assignedByActorId <= 0) {
            throw new IllegalArgumentException("Invalid assignedByActorId");
        }
        if (completedByActorId != null && completedByActorId <= 0) {
            throw new IllegalArgumentException("Invalid completedByActorId");
        }
        if (incident == null) {
            throw new IllegalArgumentException("incident is required");
        }
        if ((completedAt == null) != (completedByActorId == null) || (completedAt == null) != (completionSummary == null)) {
            throw new IllegalArgumentException("Action completion requires time, actor and summary");
        }
        if (assignedAt.isBefore(incident.getReportedAt())
                || (dueAt != null
                && dueAt.isBefore(assignedAt))
                || (completedAt != null
                && completedAt.isBefore(assignedAt))) {
            throw new IllegalArgumentException("Invalid response action chronology");
        }

        this.sequence = sequence;
        this.description = description;
        this.assignedAt = assignedAt;
        this.dueAt = dueAt;
        this.completedAt = completedAt;
        this.completionSummary = completionSummary;
        this.assignedActorId = assignedActorId;
        this.assignedByActorId = assignedByActorId;
        this.completedByActorId = completedByActorId;
        this.incident = incident;
    }
}
