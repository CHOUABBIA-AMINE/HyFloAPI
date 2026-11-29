/**
 *
 * @Project     : HyFloAPI
 * @Product     : Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : LeakLocalizationEstimate
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Class
 * @Layer       : Model
 * @Module      : Modules / Safety / Leakdetection
 * @Package     : dz.sh.hyflo.modules.safety.leakdetection.domain.model
 *
 * @Description : Stores LeakLocalizationEstimate evidence and validates its local invariants.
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
import java.math.BigDecimal;
import java.time.Instant;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "T_50_04_04", uniqueConstraints = {
    @UniqueConstraint(name = "T_50_04_04_UK_01", columnNames = {"F_09", "F_01"})
})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class LeakLocalizationEstimate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "F_00")
    private Long id;

    @Column(name = "F_01", nullable = false, updatable = false)
    private int sequence;

    @Column(name = "F_02", nullable = false, updatable = false)
    private Instant estimatedAt;

    @Column(name = "F_03", nullable = false, updatable = false, precision = 24, scale = 9)
    private BigDecimal lowerChainageM;

    @Column(name = "F_04", nullable = false, updatable = false, precision = 24, scale = 9)
    private BigDecimal estimatedChainageM;

    @Column(name = "F_05", nullable = false, updatable = false, precision = 24, scale = 9)
    private BigDecimal upperChainageM;

    @Column(name = "F_06", nullable = true, updatable = false, precision = 24, scale = 9)
    private BigDecimal confidenceFraction;

    @Column(name = "F_07", nullable = true, updatable = false, length = 1000)
    private String notes;

    @Column(name = "F_08", nullable = false, updatable = false)
    private Long estimatedByActorId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_09", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_50_04_04_FK_01"))
    private LeakCandidate leakCandidate;

    public LeakLocalizationEstimate(int sequence, Instant estimatedAt, BigDecimal lowerChainageM,
            BigDecimal estimatedChainageM, BigDecimal upperChainageM, BigDecimal confidenceFraction, String notes,
            Long estimatedByActorId, LeakCandidate leakCandidate) {
        if (sequence <= 0) {
            throw new IllegalArgumentException("Invalid sequence");
        }
        if (estimatedAt == null) {
            throw new IllegalArgumentException("estimatedAt is required");
        }
        if (lowerChainageM == null) {
            throw new IllegalArgumentException("lowerChainageM is required");
        }
        if ((lowerChainageM.stripTrailingZeros().scale() > 9 || lowerChainageM.precision() - lowerChainageM.scale() > 15)) {
            throw new IllegalArgumentException("lowerChainageM exceeds decimal precision");
        }
        if (estimatedChainageM == null) {
            throw new IllegalArgumentException("estimatedChainageM is required");
        }
        if ((estimatedChainageM.stripTrailingZeros().scale() > 9
                || estimatedChainageM.precision() - estimatedChainageM.scale() > 15)) {
            throw new IllegalArgumentException("estimatedChainageM exceeds decimal precision");
        }
        if (upperChainageM == null) {
            throw new IllegalArgumentException("upperChainageM is required");
        }
        if ((upperChainageM.stripTrailingZeros().scale() > 9 || upperChainageM.precision() - upperChainageM.scale() > 15)) {
            throw new IllegalArgumentException("upperChainageM exceeds decimal precision");
        }
        if (confidenceFraction != null
                && (confidenceFraction.stripTrailingZeros().scale() > 9
                || confidenceFraction.precision() - confidenceFraction.scale() > 15)) {
            throw new IllegalArgumentException("confidenceFraction exceeds decimal precision");
        }
        if (notes != null && (notes.isBlank() || notes.length() > 1000)) {
            throw new IllegalArgumentException("Invalid notes");
        }
        if (estimatedByActorId == null || estimatedByActorId <= 0) {
            throw new IllegalArgumentException("Invalid estimatedByActorId");
        }
        if (leakCandidate == null) {
            throw new IllegalArgumentException("leakCandidate is required");
        }
        if (lowerChainageM.signum() < 0
                || estimatedChainageM.compareTo(lowerChainageM) < 0
                || estimatedChainageM.compareTo(upperChainageM) > 0) {
            throw new IllegalArgumentException("Invalid chainage interval");
        }
        if (confidenceFraction != null
                && (confidenceFraction.signum() < 0
                || confidenceFraction.compareTo(BigDecimal.ONE) > 0)) {
            throw new IllegalArgumentException("Confidence must be between zero and one");
        }
        if (estimatedAt.isBefore(leakCandidate.getSuspectedAt())) {
            throw new IllegalArgumentException("Estimate predates suspicion");
        }

        this.sequence = sequence;
        this.estimatedAt = estimatedAt;
        this.lowerChainageM = lowerChainageM;
        this.estimatedChainageM = estimatedChainageM;
        this.upperChainageM = upperChainageM;
        this.confidenceFraction = confidenceFraction;
        this.notes = notes;
        this.estimatedByActorId = estimatedByActorId;
        this.leakCandidate = leakCandidate;
    }
}
