/**
 *
 * @Project     : HyFloAPI
 * @Product     : Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : AlarmRestriction
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Class
 * @Layer       : Model
 * @Module      : Modules / Safety / Alarm
 * @Package     : dz.sh.hyflo.modules.safety.alarm.domain.model
 *
 * @Description : Stores AlarmRestriction evidence and validates its local invariants.
 */

package dz.sh.hyflo.modules.safety.alarm.domain.model;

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
@Table(name = "T_50_01_04", uniqueConstraints = {
    @UniqueConstraint(name = "T_50_01_04_UK_01", columnNames = {"F_08", "F_01", "F_03"})
})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AlarmRestriction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "F_00")
    private Long id;

    @Column(name = "F_01", nullable = false, updatable = false, length = 64)
    private String restrictionKind;

    @Column(name = "F_02", nullable = false, updatable = false, length = 1000)
    private String reason;

    @Column(name = "F_03", nullable = false, updatable = false)
    private Instant startsAt;

    @Column(name = "F_04", nullable = false, updatable = false)
    private Instant endsAt;

    @Column(name = "F_05", nullable = false, updatable = false)
    private Instant authorizedAt;

    @Column(name = "F_06", nullable = false, updatable = false)
    private Long actorId;

    @Column(name = "F_07", nullable = false, updatable = false)
    private Long workflowInstanceId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_08", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_50_01_04_FK_01"))
    private Alarm alarm;

    public AlarmRestriction(String restrictionKind, String reason, Instant startsAt, Instant endsAt,
            Instant authorizedAt, Long actorId, Long workflowInstanceId, Alarm alarm) {
        restrictionKind = restrictionKind == null ? null : restrictionKind.strip().toUpperCase(Locale.ROOT);
        if (restrictionKind == null || !restrictionKind.matches("[A-Z][A-Z0-9_.-]{0,63}")) {
            throw new IllegalArgumentException("Invalid restrictionKind");
        }
        if (!Set.of("SHELVING", "SUPPRESSION").contains(restrictionKind)) {
            throw new IllegalArgumentException("Unsupported restrictionKind");
        }
        if (reason == null || reason.isBlank() || reason.length() > 1000) {
            throw new IllegalArgumentException("Invalid reason");
        }
        if (startsAt == null) {
            throw new IllegalArgumentException("startsAt is required");
        }
        if (endsAt == null) {
            throw new IllegalArgumentException("endsAt is required");
        }
        if (authorizedAt == null) {
            throw new IllegalArgumentException("authorizedAt is required");
        }
        if (actorId == null || actorId <= 0) {
            throw new IllegalArgumentException("Invalid actorId");
        }
        if (workflowInstanceId == null || workflowInstanceId <= 0) {
            throw new IllegalArgumentException("Invalid workflowInstanceId");
        }
        if (alarm == null) {
            throw new IllegalArgumentException("alarm is required");
        }
        if (!endsAt.isAfter(startsAt) || authorizedAt.isAfter(startsAt) || startsAt.isBefore(alarm.getRaisedAt())) {
            throw new IllegalArgumentException("Invalid alarm restriction period");
        }

        this.restrictionKind = restrictionKind;
        this.reason = reason;
        this.startsAt = startsAt;
        this.endsAt = endsAt;
        this.authorizedAt = authorizedAt;
        this.actorId = actorId;
        this.workflowInstanceId = workflowInstanceId;
        this.alarm = alarm;
    }
}
