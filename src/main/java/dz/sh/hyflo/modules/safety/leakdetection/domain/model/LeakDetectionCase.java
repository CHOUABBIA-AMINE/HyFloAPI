/**
 *
 * @Project     : HyFloAPI
 * @Product     : Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : LeakDetectionCase
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Class
 * @Layer       : Model
 * @Module      : Modules / Safety / Leakdetection
 * @Package     : dz.sh.hyflo.modules.safety.leakdetection.domain.model
 *
 * @Description : Stores LeakDetectionCase evidence and validates its local invariants.
 */

package dz.sh.hyflo.modules.safety.leakdetection.domain.model;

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
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "T_50_04_05", uniqueConstraints = {
    @UniqueConstraint(name = "T_50_04_05_UK_01", columnNames = {"F_01"}),
    @UniqueConstraint(name = "T_50_04_05_UK_02", columnNames = {"F_06"})
})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class LeakDetectionCase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "F_00")
    private Long id;

    @Column(name = "F_01", nullable = false, updatable = false, length = 64)
    private String caseNumber;

    @Column(name = "F_02", nullable = false, updatable = false)
    private Instant openedAt;

    @Column(name = "F_03", nullable = false, updatable = false, length = 1000)
    private String summary;

    @Column(name = "F_04", nullable = false, updatable = false)
    private Long openedByActorId;

    @Column(name = "F_05", nullable = false, updatable = false)
    private Long responsibleOrganizationUnitId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_06", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_50_04_05_FK_01"))
    private LeakCandidate leakCandidate;

    public LeakDetectionCase(String caseNumber, Instant openedAt, String summary, Long openedByActorId,
            Long responsibleOrganizationUnitId, LeakCandidate leakCandidate) {
        caseNumber = caseNumber == null ? null : caseNumber.strip().toUpperCase(Locale.ROOT);
        if (caseNumber == null || !caseNumber.matches("[A-Z][A-Z0-9_.-]{0,63}")) {
            throw new IllegalArgumentException("Invalid caseNumber");
        }
        if (openedAt == null) {
            throw new IllegalArgumentException("openedAt is required");
        }
        if (summary == null || summary.isBlank() || summary.length() > 1000) {
            throw new IllegalArgumentException("Invalid summary");
        }
        if (openedByActorId == null || openedByActorId <= 0) {
            throw new IllegalArgumentException("Invalid openedByActorId");
        }
        if (responsibleOrganizationUnitId == null || responsibleOrganizationUnitId <= 0) {
            throw new IllegalArgumentException("Invalid responsibleOrganizationUnitId");
        }
        if (leakCandidate == null) {
            throw new IllegalArgumentException("leakCandidate is required");
        }
        if (openedAt.isBefore(leakCandidate.getSuspectedAt())) {
            throw new IllegalArgumentException("Case predates suspicion");
        }

        this.caseNumber = caseNumber;
        this.openedAt = openedAt;
        this.summary = summary;
        this.openedByActorId = openedByActorId;
        this.responsibleOrganizationUnitId = responsibleOrganizationUnitId;
        this.leakCandidate = leakCandidate;
    }
}
