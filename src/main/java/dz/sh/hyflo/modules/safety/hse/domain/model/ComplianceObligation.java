/**
 *
 * @Project     : HyFloAPI
 * @Product     : Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : ComplianceObligation
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Class
 * @Layer       : Model
 * @Module      : Modules / Safety / Hse
 * @Package     : dz.sh.hyflo.modules.safety.hse.domain.model
 *
 * @Description : Stores ComplianceObligation evidence and validates its local invariants.
 */

package dz.sh.hyflo.modules.safety.hse.domain.model;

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
@Table(name = "T_50_05_05", uniqueConstraints = {
    @UniqueConstraint(name = "T_50_05_05_UK_01", columnNames = {"F_01", "F_02"})
})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ComplianceObligation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "F_00")
    private Long id;

    @Column(name = "F_01", nullable = false, updatable = false, length = 64)
    private String code;

    @Column(name = "F_02", nullable = false, updatable = false)
    private int revisionNumber;

    @Column(name = "F_03", nullable = false, updatable = false, length = 160)
    private String title;

    @Column(name = "F_04", nullable = false, updatable = false, length = 160)
    private String authorityReference;

    @Column(name = "F_05", nullable = false, updatable = false)
    private Instant effectiveFrom;

    @Column(name = "F_06", nullable = true, updatable = false)
    private Instant effectiveTo;

    @Column(name = "F_07", nullable = false, updatable = false)
    private Long ownerOrganizationUnitId;

    @Column(name = "F_08", nullable = false, updatable = false)
    private Long sourceDocumentVersionId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_09", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_50_05_05_FK_01"))
    private HseClassification hseClassification;

    public ComplianceObligation(String code, int revisionNumber, String title, String authorityReference,
            Instant effectiveFrom, Instant effectiveTo, Long ownerOrganizationUnitId, Long sourceDocumentVersionId,
            HseClassification hseClassification) {
        code = code == null ? null : code.strip().toUpperCase(Locale.ROOT);
        if (code == null || !code.matches("[A-Z][A-Z0-9_.-]{0,63}")) {
            throw new IllegalArgumentException("Invalid code");
        }
        if (revisionNumber <= 0) {
            throw new IllegalArgumentException("Invalid revisionNumber");
        }
        if (title == null || title.isBlank() || title.length() > 160) {
            throw new IllegalArgumentException("Invalid title");
        }
        if (authorityReference == null || authorityReference.isBlank() || authorityReference.length() > 160) {
            throw new IllegalArgumentException("Invalid authorityReference");
        }
        if (effectiveFrom == null) {
            throw new IllegalArgumentException("effectiveFrom is required");
        }
        if (ownerOrganizationUnitId == null || ownerOrganizationUnitId <= 0) {
            throw new IllegalArgumentException("Invalid ownerOrganizationUnitId");
        }
        if (sourceDocumentVersionId == null || sourceDocumentVersionId <= 0) {
            throw new IllegalArgumentException("Invalid sourceDocumentVersionId");
        }
        if (hseClassification == null) {
            throw new IllegalArgumentException("hseClassification is required");
        }
        if (!"OBLIGATION_TYPE".equals(hseClassification.getScopeCode())) {
            throw new IllegalArgumentException("hseClassification must have scope OBLIGATION_TYPE");
        }
        if (effectiveTo != null && !effectiveTo.isAfter(effectiveFrom)) {
            throw new IllegalArgumentException("Invalid obligation effective period");
        }

        this.code = code;
        this.revisionNumber = revisionNumber;
        this.title = title;
        this.authorityReference = authorityReference;
        this.effectiveFrom = effectiveFrom;
        this.effectiveTo = effectiveTo;
        this.ownerOrganizationUnitId = ownerOrganizationUnitId;
        this.sourceDocumentVersionId = sourceDocumentVersionId;
        this.hseClassification = hseClassification;
    }
}
