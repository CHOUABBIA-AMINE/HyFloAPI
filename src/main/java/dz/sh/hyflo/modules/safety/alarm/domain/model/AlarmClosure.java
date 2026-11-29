/**
 *
 * @Project     : HyFloAPI
 * @Product     : Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : AlarmClosure
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Class
 * @Layer       : Model
 * @Module      : Modules / Safety / Alarm
 * @Package     : dz.sh.hyflo.modules.safety.alarm.domain.model
 *
 * @Description : Stores AlarmClosure evidence and validates its local invariants.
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
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "T_50_01_05", uniqueConstraints = {
    @UniqueConstraint(name = "T_50_01_05_UK_01", columnNames = {"F_06"})
})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AlarmClosure {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "F_00")
    private Long id;

    @Column(name = "F_01", nullable = true, updatable = false)
    private Instant clearedAt;

    @Column(name = "F_02", nullable = false, updatable = false)
    private Instant closedAt;

    @Column(name = "F_03", nullable = false, updatable = false, length = 1000)
    private String reason;

    @Column(name = "F_04", nullable = false, updatable = false)
    private Long closedByActorId;

    @Column(name = "F_05", nullable = false, updatable = false)
    private Long workflowInstanceId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_06", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_50_01_05_FK_01"))
    private Alarm alarm;

    public AlarmClosure(Instant clearedAt, Instant closedAt, String reason, Long closedByActorId,
            Long workflowInstanceId, Alarm alarm) {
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
        if (alarm == null) {
            throw new IllegalArgumentException("alarm is required");
        }
        if (closedAt.isBefore(alarm.getRaisedAt())
                || (clearedAt != null
                && (clearedAt.isBefore(alarm.getRaisedAt())
                || clearedAt.isAfter(closedAt)))) {
            throw new IllegalArgumentException("Invalid alarm closure chronology");
        }

        this.clearedAt = clearedAt;
        this.closedAt = closedAt;
        this.reason = reason;
        this.closedByActorId = closedByActorId;
        this.workflowInstanceId = workflowInstanceId;
        this.alarm = alarm;
    }
}
