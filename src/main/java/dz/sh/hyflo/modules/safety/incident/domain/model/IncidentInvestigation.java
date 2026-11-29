/**
 *
 * @Project     : HyFloAPI
 * @Product     : Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : IncidentInvestigation
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Class
 * @Layer       : Model
 * @Module      : Modules / Safety / Incident
 * @Package     : dz.sh.hyflo.modules.safety.incident.domain.model
 *
 * @Description : Stores IncidentInvestigation evidence and validates its local invariants.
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
@Table(name = "T_50_02_06", uniqueConstraints = {
    @UniqueConstraint(name = "T_50_02_06_UK_01", columnNames = {"F_07", "F_01"})
})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class IncidentInvestigation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "F_00")
    private Long id;

    @Column(name = "F_01", nullable = false, updatable = false)
    private int revisionNumber;

    @Column(name = "F_02", nullable = false, updatable = false, length = 1000)
    private String findings;

    @Column(name = "F_03", nullable = true, updatable = false, length = 1000)
    private String rootCause;

    @Column(name = "F_04", nullable = false, updatable = false)
    private Instant recordedAt;

    @Column(name = "F_05", nullable = false, updatable = false)
    private Long recordedByActorId;

    @Column(name = "F_06", nullable = true, updatable = false)
    private Long documentVersionId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_07", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_50_02_06_FK_01"))
    private Incident incident;

    public IncidentInvestigation(int revisionNumber, String findings, String rootCause, Instant recordedAt,
            Long recordedByActorId, Long documentVersionId, Incident incident) {
        if (revisionNumber <= 0) {
            throw new IllegalArgumentException("Invalid revisionNumber");
        }
        if (findings == null || findings.isBlank() || findings.length() > 1000) {
            throw new IllegalArgumentException("Invalid findings");
        }
        if (rootCause != null && (rootCause.isBlank() || rootCause.length() > 1000)) {
            throw new IllegalArgumentException("Invalid rootCause");
        }
        if (recordedAt == null) {
            throw new IllegalArgumentException("recordedAt is required");
        }
        if (recordedByActorId == null || recordedByActorId <= 0) {
            throw new IllegalArgumentException("Invalid recordedByActorId");
        }
        if (documentVersionId != null && documentVersionId <= 0) {
            throw new IllegalArgumentException("Invalid documentVersionId");
        }
        if (incident == null) {
            throw new IllegalArgumentException("incident is required");
        }
        if (recordedAt.isBefore(incident.getReportedAt())) {
            throw new IllegalArgumentException("Investigation predates incident report");
        }

        this.revisionNumber = revisionNumber;
        this.findings = findings;
        this.rootCause = rootCause;
        this.recordedAt = recordedAt;
        this.recordedByActorId = recordedByActorId;
        this.documentVersionId = documentVersionId;
        this.incident = incident;
    }
}
