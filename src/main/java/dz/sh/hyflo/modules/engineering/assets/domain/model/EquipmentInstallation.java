/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : EquipmentInstallation
 * @CreatedOn   : 11-28-2026
 * @UpdatedOn   : 11-28-2026
 *
 * @Type        : Class
 * @Layer       : Model
 * @Module      : Modules / Engineering / Assets
 * @Package     : dz.sh.hyflo.modules.engineering.assets.domain.model
 *
 * @Description : Persists owner-controlled EquipmentInstallation business data.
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
@Table(name = "T_30_02_07", uniqueConstraints = {@UniqueConstraint(name = "T_30_02_07_UK_01", columnNames = {"F_07", "F_01"})})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class EquipmentInstallation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "F_00")
    private Long id;

    @Column(name = "F_01", nullable = false, updatable = false)
    private LocalDate installationDate;

    @Column(name = "F_02", nullable = true, updatable = true)
    private LocalDate commissioningDate;

    @Column(name = "F_03", nullable = true, updatable = true)
    private LocalDate removalDate;

    @Column(name = "F_04", nullable = true, updatable = false)
    private Long pipelineSegmentId;

    @Column(name = "F_05", nullable = true, updatable = false)
    private Long installerPartyId;

    @Column(name = "F_06", nullable = true, updatable = false)
    private Long evidenceFileId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_07", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_30_02_07_FK_01"))
    private Equipment equipment;

    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "F_08", referencedColumnName = "F_00", nullable = true, updatable = false, foreignKey = @ForeignKey(name = "T_30_02_07_FK_02"))
    private Facility facility;

    public EquipmentInstallation(LocalDate installationDate, LocalDate commissioningDate, LocalDate removalDate, Long pipelineSegmentId, Long installerPartyId, Long evidenceFileId, Equipment equipment, Facility facility) {
        if (installationDate == null) {
            throw new IllegalArgumentException("installationDate is required");
        }
        if (pipelineSegmentId != null && pipelineSegmentId <= 0) {
            throw new IllegalArgumentException("Invalid pipelineSegmentId");
        }
        if (installerPartyId != null && installerPartyId <= 0) {
            throw new IllegalArgumentException("Invalid installerPartyId");
        }
        if (evidenceFileId != null && evidenceFileId <= 0) {
            throw new IllegalArgumentException("Invalid evidenceFileId");
        }
        if (equipment == null) {
            throw new IllegalArgumentException("equipment is required");
        }
        if (facility == null && pipelineSegmentId == null) {
            throw new IllegalArgumentException("An installation requires a facility or segment");
        }
        if (installationDate != null && commissioningDate != null && installationDate.compareTo(commissioningDate) > 0) {
            throw new IllegalArgumentException("Invalid chronological order");
        }
        if (installationDate != null && removalDate != null && installationDate.compareTo(removalDate) > 0) {
            throw new IllegalArgumentException("Invalid chronological order");
        }
        if (commissioningDate != null && removalDate != null && commissioningDate.compareTo(removalDate) > 0) {
            throw new IllegalArgumentException("Invalid chronological order");
        }
        this.installationDate = installationDate;
        this.commissioningDate = commissioningDate;
        this.removalDate = removalDate;
        this.pipelineSegmentId = pipelineSegmentId;
        this.installerPartyId = installerPartyId;
        this.evidenceFileId = evidenceFileId;
        this.equipment = equipment;
        this.facility = facility;
    }

    public void commission(LocalDate date, LocalDate today) {
        if (commissioningDate != null || date == null || date.isBefore(installationDate)
                || removalDate != null && (!today.isBefore(removalDate) || !date.isBefore(removalDate)))
            throw new IllegalStateException("Invalid commissioning interval");
        commissioningDate = date;
    }

    public void remove(LocalDate date) {
        if (removalDate != null || date == null || !date.isAfter(installationDate)
                || commissioningDate != null && !date.isAfter(commissioningDate))
            throw new IllegalStateException("Invalid removal boundary");
        removalDate = date;
    }
}
