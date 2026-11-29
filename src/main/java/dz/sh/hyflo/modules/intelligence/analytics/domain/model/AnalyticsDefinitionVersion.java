/**
 *
 * @Project     : HyFloAPI
 * @Product     : Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : AnalyticsDefinitionVersion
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
@Table(name = "T_60_01_05", uniqueConstraints = {
    @UniqueConstraint(name = "T_60_01_05_UK_01", columnNames = {"F_08", "F_01"})
})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AnalyticsDefinitionVersion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "F_00")
    private Long id;

    @Column(name = "F_01", nullable = false, updatable = false)
    private int revisionNumber;

    @Column(name = "F_02", nullable = false, updatable = false, length = 64)
    private String methodCode;

    @Column(name = "F_03", nullable = false, updatable = false, length = 160)
    private String methodVersion;

    @Column(name = "F_04", nullable = false, updatable = false, length = 64)
    private String contentHash;

    @Column(name = "F_05", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "F_06", nullable = false, updatable = false)
    private Long definitionFileId;

    @Column(name = "F_07", nullable = false, updatable = false)
    private Long createdByActorId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_08", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_60_01_05_FK_01"))
    private AnalyticsDefinition analyticsDefinition;

    public AnalyticsDefinitionVersion(int revisionNumber, String methodCode, String methodVersion,
            String contentHash, Instant createdAt, Long definitionFileId, Long createdByActorId,
            AnalyticsDefinition analyticsDefinition) {
        if (revisionNumber <= 0) {
            throw new IllegalArgumentException("Invalid revisionNumber");
        }
        methodCode = methodCode == null ? null : methodCode.strip().toUpperCase(Locale.ROOT);
        if (methodCode == null || !methodCode.matches("[A-Z][A-Z0-9_.-]{0,63}")) {
            throw new IllegalArgumentException("Invalid methodCode");
        }
        if (methodVersion == null || methodVersion.isBlank() || methodVersion.length() > 160) {
            throw new IllegalArgumentException("Invalid methodVersion");
        }
        if (contentHash == null || !contentHash.matches("[0-9a-f]{64}")) {
            throw new IllegalArgumentException("Invalid contentHash");
        }
        if (createdAt == null) {
            throw new IllegalArgumentException("createdAt is required");
        }
        if (definitionFileId == null || definitionFileId <= 0) {
            throw new IllegalArgumentException("Invalid definitionFileId");
        }
        if (createdByActorId == null || createdByActorId <= 0) {
            throw new IllegalArgumentException("Invalid createdByActorId");
        }
        if (analyticsDefinition == null) {
            throw new IllegalArgumentException("analyticsDefinition is required");
        }
        if (createdAt.isBefore(analyticsDefinition.getCreatedAt())) {
            throw new IllegalArgumentException("Definition revision predates the definition");
        }

        this.revisionNumber = revisionNumber;
        this.methodCode = methodCode;
        this.methodVersion = methodVersion;
        this.contentHash = contentHash;
        this.createdAt = createdAt;
        this.definitionFileId = definitionFileId;
        this.createdByActorId = createdByActorId;
        this.analyticsDefinition = analyticsDefinition;
    }
}
