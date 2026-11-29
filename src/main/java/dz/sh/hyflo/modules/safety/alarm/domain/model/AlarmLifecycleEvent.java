/**
 *
 * @Project     : HyFloAPI
 * @Product     : Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : AlarmLifecycleEvent
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Class
 * @Layer       : Model
 * @Module      : Modules / Safety / Alarm
 * @Package     : dz.sh.hyflo.modules.safety.alarm.domain.model
 *
 * @Description : Stores AlarmLifecycleEvent evidence and validates its local invariants.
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
@Table(name = "T_50_01_03", uniqueConstraints = {
    @UniqueConstraint(name = "T_50_01_03_UK_01", columnNames = {"F_07", "F_01"})
})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AlarmLifecycleEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "F_00")
    private Long id;

    @Column(name = "F_01", nullable = false, updatable = false)
    private int sequence;

    @Column(name = "F_02", nullable = false, updatable = false, length = 64)
    private String eventKind;

    @Column(name = "F_03", nullable = false, updatable = false)
    private Instant occurredAt;

    @Column(name = "F_04", nullable = true, updatable = false, length = 1000)
    private String reason;

    @Column(name = "F_05", nullable = true, updatable = false)
    private Long actorId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_06", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_50_01_03_FK_01"))
    private AlarmClassification resultingStatusAlarmClassification;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_07", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_50_01_03_FK_02"))
    private Alarm alarm;

    public AlarmLifecycleEvent(int sequence, String eventKind, Instant occurredAt, String reason, Long actorId,
            AlarmClassification resultingStatusAlarmClassification, Alarm alarm) {
        if (sequence <= 0) {
            throw new IllegalArgumentException("Invalid sequence");
        }
        eventKind = eventKind == null ? null : eventKind.strip().toUpperCase(Locale.ROOT);
        if (eventKind == null || !eventKind.matches("[A-Z][A-Z0-9_.-]{0,63}")) {
            throw new IllegalArgumentException("Invalid eventKind");
        }
        if (!Set.of("RAISED", "ACKNOWLEDGED", "CLEARED", "CLOSED").contains(eventKind)) {
            throw new IllegalArgumentException("Unsupported eventKind");
        }
        if (occurredAt == null) {
            throw new IllegalArgumentException("occurredAt is required");
        }
        if (reason != null && (reason.isBlank() || reason.length() > 1000)) {
            throw new IllegalArgumentException("Invalid reason");
        }
        if (actorId != null && actorId <= 0) {
            throw new IllegalArgumentException("Invalid actorId");
        }
        if (resultingStatusAlarmClassification == null) {
            throw new IllegalArgumentException("resultingStatusAlarmClassification is required");
        }
        if (!"STATUS".equals(resultingStatusAlarmClassification.getScopeCode())) {
            throw new IllegalArgumentException("resultingStatusAlarmClassification must have scope STATUS");
        }
        if (alarm == null) {
            throw new IllegalArgumentException("alarm is required");
        }
        if (occurredAt.isBefore(alarm.getRaisedAt())) {
            throw new IllegalArgumentException("Lifecycle event predates alarm");
        }
        if (!eventKind.equals("RAISED") && actorId == null) {
            throw new IllegalArgumentException("Lifecycle event requires an actor");
        }

        this.sequence = sequence;
        this.eventKind = eventKind;
        this.occurredAt = occurredAt;
        this.reason = reason;
        this.actorId = actorId;
        this.resultingStatusAlarmClassification = resultingStatusAlarmClassification;
        this.alarm = alarm;
    }
}
