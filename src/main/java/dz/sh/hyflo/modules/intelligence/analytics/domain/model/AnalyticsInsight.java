/**
 *
 * @Project     : HyFloAPI
 * @Product     : Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : AnalyticsInsight
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Class
 * @Layer       : Model
 * @Module      : Modules / Intelligence / Analytics
 * @Package     : dz.sh.hyflo.modules.intelligence.analytics.domain.model
 *
 * @Description : Persists immutable business data and enforces local invariants.
 */

package dz.sh.hyflo.modules.intelligence.analytics.domain.model;

import dz.sh.hyflo.modules.engineering.topology.contract.EngineeringTargetKind;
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
import java.util.Locale;
import java.util.Set;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "T_60_01_08", uniqueConstraints = {
    @UniqueConstraint(name = "T_60_01_08_UK_01", columnNames = {"F_15", "F_01"})
})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AnalyticsInsight {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "F_00")
    private Long id;

    @Column(name = "F_01", nullable = false, updatable = false)
    private int sequence;

    @Column(name = "F_02", nullable = false, updatable = false, length = 64)
    private String insightTypeCode;

    @Column(name = "F_03", nullable = false, updatable = false, length = 160)
    private String title;

    @Column(name = "F_04", nullable = false, updatable = false, length = 1000)
    private String explanation;

    @Column(name = "F_05", nullable = true, updatable = false, precision = 24, scale = 9)
    private BigDecimal severityScore;

    @Column(name = "F_06", nullable = true, updatable = false, precision = 24, scale = 9)
    private BigDecimal confidenceScore;

    @Column(name = "F_07", nullable = false, updatable = false)
    private Instant detectedAt;

    @Column(name = "F_08", nullable = true, updatable = false, length = 1000)
    private String limitations;

    @Column(name = "F_09", nullable = false, updatable = false, length = 64)
    private String evidenceHash;

    @Column(name = "F_10", nullable = true, updatable = false, length = 64)
    private String subjectTypeCode;

    @Column(name = "F_11", nullable = false, updatable = false)
    private Long evidenceFileId;

    @Column(name = "F_12", nullable = true, updatable = false)
    private Long subjectId;

    @Column(name = "F_13", nullable = true, updatable = false)
    private Long topologyRevisionId;

    @Column(name = "F_14", nullable = true, updatable = false)
    private Long adoptedPlanRevisionId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_15", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_60_01_08_FK_01"))
    private AnalyticsRun analyticsRun;

    public AnalyticsInsight(int sequence, String insightTypeCode, String title, String explanation,
            BigDecimal severityScore, BigDecimal confidenceScore, Instant detectedAt, String limitations,
            String evidenceHash, String subjectTypeCode, Long evidenceFileId, Long subjectId,
            Long topologyRevisionId, Long adoptedPlanRevisionId, AnalyticsRun analyticsRun) {
        if (sequence <= 0) {
            throw new IllegalArgumentException("Invalid sequence");
        }
        insightTypeCode = insightTypeCode == null ? null : insightTypeCode.strip().toUpperCase(Locale.ROOT);
        if (insightTypeCode == null || !insightTypeCode.matches("[A-Z][A-Z0-9_.-]{0,63}")) {
            throw new IllegalArgumentException("Invalid insightTypeCode");
        }
        if (title == null || title.isBlank() || title.length() > 160) {
            throw new IllegalArgumentException("Invalid title");
        }
        if (explanation == null || explanation.isBlank() || explanation.length() > 1000) {
            throw new IllegalArgumentException("Invalid explanation");
        }
        if (severityScore != null
                && severityScore.signum() != 0
                && (severityScore.stripTrailingZeros().scale() > 9
                || severityScore.precision() - severityScore.scale() > 15)) {
            throw new IllegalArgumentException("severityScore exceeds decimal precision");
        }
        if (confidenceScore != null
                && confidenceScore.signum() != 0
                && (confidenceScore.stripTrailingZeros().scale() > 9
                || confidenceScore.precision() - confidenceScore.scale() > 15)) {
            throw new IllegalArgumentException("confidenceScore exceeds decimal precision");
        }
        if (detectedAt == null) {
            throw new IllegalArgumentException("detectedAt is required");
        }
        if (limitations != null && (limitations.isBlank() || limitations.length() > 1000)) {
            throw new IllegalArgumentException("Invalid limitations");
        }
        if (evidenceHash == null || !evidenceHash.matches("[0-9a-f]{64}")) {
            throw new IllegalArgumentException("Invalid evidenceHash");
        }
        subjectTypeCode = subjectTypeCode == null ? null : subjectTypeCode.strip().toUpperCase(Locale.ROOT);
        if (subjectTypeCode != null && (!subjectTypeCode.matches("[A-Z][A-Z0-9_.-]{0,63}"))) {
            throw new IllegalArgumentException("Invalid subjectTypeCode");
        }
        if (evidenceFileId == null || evidenceFileId <= 0) {
            throw new IllegalArgumentException("Invalid evidenceFileId");
        }
        if (subjectId != null && subjectId <= 0) {
            throw new IllegalArgumentException("Invalid subjectId");
        }
        if (topologyRevisionId != null && topologyRevisionId <= 0) {
            throw new IllegalArgumentException("Invalid topologyRevisionId");
        }
        if (adoptedPlanRevisionId != null && adoptedPlanRevisionId <= 0) {
            throw new IllegalArgumentException("Invalid adoptedPlanRevisionId");
        }
        if (analyticsRun == null) {
            throw new IllegalArgumentException("analyticsRun is required");
        }
        if (!"SUCCEEDED".equals(analyticsRun.getLifecycleState()) || detectedAt.isBefore(analyticsRun.getStartedAt())) {
            throw new IllegalArgumentException("Insight requires a successful run and valid detection time");
        }
        if ((subjectTypeCode == null) != (subjectId == null) || (subjectId == null) != (topologyRevisionId == null)) {
            throw new IllegalArgumentException("Insight subject requires type, ID and topology revision");
        }
        if (subjectTypeCode != null
                && !EngineeringTargetKind.supports(subjectTypeCode)) {
            throw new IllegalArgumentException("Unsupported subject type");
        }
        if (severityScore != null && (severityScore.signum() < 0 || severityScore.compareTo(BigDecimal.ONE) > 0)) {
            throw new IllegalArgumentException("Score must be between zero and one");
        }
        if (confidenceScore != null && (confidenceScore.signum() < 0 || confidenceScore.compareTo(BigDecimal.ONE) > 0)) {
            throw new IllegalArgumentException("Score must be between zero and one");
        }

        this.sequence = sequence;
        this.insightTypeCode = insightTypeCode;
        this.title = title;
        this.explanation = explanation;
        this.severityScore = severityScore;
        this.confidenceScore = confidenceScore;
        this.detectedAt = detectedAt;
        this.limitations = limitations;
        this.evidenceHash = evidenceHash;
        this.subjectTypeCode = subjectTypeCode;
        this.evidenceFileId = evidenceFileId;
        this.subjectId = subjectId;
        this.topologyRevisionId = topologyRevisionId;
        this.adoptedPlanRevisionId = adoptedPlanRevisionId;
        this.analyticsRun = analyticsRun;
    }
}
