/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : AssetLifecycleEvent
 * @CreatedOn   : 11-28-2026
 * @UpdatedOn   : 11-28-2026
 *
 * @Type        : Class
 * @Layer       : Model
 * @Module      : Modules / Engineering / Assets
 * @Package     : dz.sh.hyflo.modules.engineering.assets.domain.model
 *
 * @Description : Persists owner-controlled AssetLifecycleEvent business data.
 */

package dz.sh.hyflo.modules.engineering.assets.domain.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Locale;
import java.util.Set;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "T_30_02_10")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AssetLifecycleEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "F_00")
    private Long id;

    @Size(max = 64)
    @NotBlank
    @Column(name = "F_01", nullable = false, updatable = false, length = 64)
    private String eventCode;

    @Column(name = "F_02", nullable = false, updatable = false)
    private Instant occurredAt;

    @Size(max = 1000)
    @NotBlank
    @Column(name = "F_03", nullable = false, updatable = false, length = 1000)
    private String reason;

    @Column(name = "F_04", nullable = false, updatable = false)
    private Long actorId;

    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "F_05", referencedColumnName = "F_00", nullable = true, updatable = false, foreignKey = @ForeignKey(name = "T_30_02_10_FK_01"))
    private Equipment equipment;

    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "F_06", referencedColumnName = "F_00", nullable = true, updatable = false, foreignKey = @ForeignKey(name = "T_30_02_10_FK_02"))
    private Facility facility;

    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "F_07", referencedColumnName = "F_00", nullable = true, updatable = false, foreignKey = @ForeignKey(name = "T_30_02_10_FK_03"))
    private AssetStatus previousAssetStatus;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_08", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_30_02_10_FK_04"))
    private AssetStatus resultingAssetStatus;

    public AssetLifecycleEvent(String eventCode, Instant occurredAt, String reason, Long actorId, Equipment equipment, Facility facility, AssetStatus previousAssetStatus, AssetStatus resultingAssetStatus) {
        if (eventCode != null) {
            eventCode = eventCode.strip().toUpperCase(Locale.ROOT);
        }
        if (eventCode == null || (eventCode.isBlank() || eventCode.length() > 64)) {
            throw new IllegalArgumentException("Invalid eventCode");
        }
        if (eventCode != null && !eventCode.matches("[A-Z][A-Z0-9_.-]{0,63}")) {
            throw new IllegalArgumentException("Invalid stable eventCode");
        }
        if (occurredAt == null) {
            throw new IllegalArgumentException("occurredAt is required");
        }
        if (reason == null || (reason.isBlank() || reason.length() > 1000)) {
            throw new IllegalArgumentException("Invalid reason");
        }
        if (actorId == null || actorId <= 0) {
            throw new IllegalArgumentException("Invalid actorId");
        }
        if (resultingAssetStatus == null) {
            throw new IllegalArgumentException("resultingAssetStatus is required");
        }
        if ((equipment == null) == (facility == null)) {
            throw new IllegalArgumentException("Exactly one lifecycle target is required");
        }
        this.eventCode = eventCode;
        this.occurredAt = occurredAt;
        this.reason = reason;
        this.actorId = actorId;
        this.equipment = equipment;
        this.facility = facility;
        this.previousAssetStatus = previousAssetStatus;
        this.resultingAssetStatus = resultingAssetStatus;
    }
}
