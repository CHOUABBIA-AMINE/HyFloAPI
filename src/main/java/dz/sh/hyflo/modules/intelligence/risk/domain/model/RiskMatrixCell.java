/**
 *
 * @Project     : HyFloAPI
 * @Product     : Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : RiskMatrixCell
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Class
 * @Layer       : Model
 * @Module      : Modules / Intelligence / Risk
 * @Package     : dz.sh.hyflo.modules.intelligence.risk.domain.model
 *
 * @Description : Persists immutable business data and enforces local invariants.
 */

package dz.sh.hyflo.modules.intelligence.risk.domain.model;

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
import java.util.Locale;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "T_60_02_04", uniqueConstraints = {
    @UniqueConstraint(name = "T_60_02_04_UK_01", columnNames = {"F_06", "F_01", "F_02"})
})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class RiskMatrixCell {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "F_00")
    private Long id;

    @Column(name = "F_01", nullable = false, updatable = false)
    private int likelihoodRank;

    @Column(name = "F_02", nullable = false, updatable = false)
    private int consequenceRank;

    @Column(name = "F_03", nullable = false, updatable = false, length = 64)
    private String ratingCode;

    @Column(name = "F_04", nullable = false, updatable = false)
    private int priorityRank;

    @Column(name = "F_05", nullable = false, updatable = false, length = 1000)
    private String criteria;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_06", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_60_02_04_FK_01"))
    private RiskMatrixVersion riskMatrixVersion;

    public RiskMatrixCell(int likelihoodRank, int consequenceRank, String ratingCode, int priorityRank,
            String criteria, RiskMatrixVersion riskMatrixVersion) {
        if (likelihoodRank <= 0) {
            throw new IllegalArgumentException("Invalid likelihoodRank");
        }
        if (consequenceRank <= 0) {
            throw new IllegalArgumentException("Invalid consequenceRank");
        }
        ratingCode = ratingCode == null ? null : ratingCode.strip().toUpperCase(Locale.ROOT);
        if (ratingCode == null || !ratingCode.matches("[A-Z][A-Z0-9_.-]{0,63}")) {
            throw new IllegalArgumentException("Invalid ratingCode");
        }
        if (priorityRank <= 0) {
            throw new IllegalArgumentException("Invalid priorityRank");
        }
        if (criteria == null || criteria.isBlank() || criteria.length() > 1000) {
            throw new IllegalArgumentException("Invalid criteria");
        }
        if (riskMatrixVersion == null) {
            throw new IllegalArgumentException("riskMatrixVersion is required");
        }

        this.likelihoodRank = likelihoodRank;
        this.consequenceRank = consequenceRank;
        this.ratingCode = ratingCode;
        this.priorityRank = priorityRank;
        this.criteria = criteria;
        this.riskMatrixVersion = riskMatrixVersion;
    }
}
