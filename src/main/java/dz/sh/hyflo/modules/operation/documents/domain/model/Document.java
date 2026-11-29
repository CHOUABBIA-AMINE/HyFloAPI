/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : Document
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Class
 * @Layer       : Model
 * @Module      : Modules / Operation / Documents
 * @Package     : dz.sh.hyflo.modules.operation.documents.domain.model
 *
 * @Description : Persists owner-controlled Document business data.
 */

package dz.sh.hyflo.modules.operation.documents.domain.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Locale;
import java.util.Set;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "T_40_05_04", uniqueConstraints = {@UniqueConstraint(name = "T_40_05_04_UK_01", columnNames = {"F_10", "F_01"})})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Document {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "F_00")
    private Long id;

    @Size(max = 64)
    @NotBlank
    @Column(name = "F_01", nullable = false, updatable = false, length = 64)
    private String code;

    @Size(max = 120)
    @Column(name = "F_02", nullable = true, updatable = false, length = 120)
    private String titleAr;

    @Size(max = 120)
    @Column(name = "F_03", nullable = true, updatable = false, length = 120)
    private String titleFr;

    @Size(max = 120)
    @Column(name = "F_04", nullable = true, updatable = false, length = 120)
    private String titleEn;

    @Size(max = 160)
    @NotBlank
    @Column(name = "F_05", nullable = false, updatable = false, length = 160)
    private String ownerModule;

    @Size(max = 64)
    @NotBlank
    @Column(name = "F_06", nullable = false, updatable = false, length = 64)
    private String ownerTargetTypeCode;

    @Column(name = "F_07", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "F_08", nullable = true, updatable = false)
    private Instant archivedAt;

    @Column(name = "F_09", nullable = false, updatable = false)
    private Long ownerTargetId;

    @Column(name = "F_10", nullable = false, updatable = false)
    private Long ownerOrganizationUnitId;

    @Column(name = "F_11", nullable = false, updatable = false)
    private Long createdByActorId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_12", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_40_05_04_FK_01"))
    private DocumentType documentType;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_13", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_40_05_04_FK_02"))
    private DocumentClassification documentClassification;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_14", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_40_05_04_FK_03"))
    private DocumentStatus documentStatus;

    public Document(String code, String titleAr, String titleFr, String titleEn, String ownerModule, String ownerTargetTypeCode, Instant createdAt, Instant archivedAt, Long ownerTargetId, Long ownerOrganizationUnitId, Long createdByActorId, DocumentType documentType, DocumentClassification documentClassification, DocumentStatus documentStatus) {
        if (code != null) {
            code = code.strip().toUpperCase(Locale.ROOT);
        }
        if (code == null || (code.isBlank() || code.length() > 64)) {
            throw new IllegalArgumentException("Invalid code");
        }
        if (code != null && !code.matches("[A-Z][A-Z0-9_.-]{0,63}")) {
            throw new IllegalArgumentException("Invalid stable code");
        }
        if (titleAr != null && (titleAr.isBlank() || titleAr.length() > 120)) {
            throw new IllegalArgumentException("Invalid titleAr");
        }
        if (titleFr != null && (titleFr.isBlank() || titleFr.length() > 120)) {
            throw new IllegalArgumentException("Invalid titleFr");
        }
        if (titleEn != null && (titleEn.isBlank() || titleEn.length() > 120)) {
            throw new IllegalArgumentException("Invalid titleEn");
        }
        if (ownerModule == null || (ownerModule.isBlank() || ownerModule.length() > 160)) {
            throw new IllegalArgumentException("Invalid ownerModule");
        }
        if (ownerTargetTypeCode != null) {
            ownerTargetTypeCode = ownerTargetTypeCode.strip().toUpperCase(Locale.ROOT);
        }
        if (ownerTargetTypeCode == null || (ownerTargetTypeCode.isBlank() || ownerTargetTypeCode.length() > 64)) {
            throw new IllegalArgumentException("Invalid ownerTargetTypeCode");
        }
        if (ownerTargetTypeCode != null && !ownerTargetTypeCode.matches("[A-Z][A-Z0-9_.-]{0,63}")) {
            throw new IllegalArgumentException("Invalid stable ownerTargetTypeCode");
        }
        if (createdAt == null) {
            throw new IllegalArgumentException("createdAt is required");
        }
        if (ownerTargetId == null || ownerTargetId <= 0) {
            throw new IllegalArgumentException("Invalid ownerTargetId");
        }
        if (ownerOrganizationUnitId == null || ownerOrganizationUnitId <= 0) {
            throw new IllegalArgumentException("Invalid ownerOrganizationUnitId");
        }
        if (createdByActorId == null || createdByActorId <= 0) {
            throw new IllegalArgumentException("Invalid createdByActorId");
        }
        if (documentType == null) {
            throw new IllegalArgumentException("documentType is required");
        }
        if (documentClassification == null) {
            throw new IllegalArgumentException("documentClassification is required");
        }
        if (documentStatus == null) {
            throw new IllegalArgumentException("documentStatus is required");
        }
        if (titleAr == null && titleFr == null && titleEn == null) {
            throw new IllegalArgumentException("At least one localized title is required");
        }
        if (!"DOCUMENT".equals(documentStatus.getScopeCode())) {
            throw new IllegalArgumentException("Incorrect status scope");
        }
        if (createdAt != null && archivedAt != null && createdAt.compareTo(archivedAt) > 0) {
            throw new IllegalArgumentException("Invalid order: createdAt / archivedAt");
        }
        this.code = code;
        this.titleAr = titleAr;
        this.titleFr = titleFr;
        this.titleEn = titleEn;
        this.ownerModule = ownerModule;
        this.ownerTargetTypeCode = ownerTargetTypeCode;
        this.createdAt = createdAt;
        this.archivedAt = archivedAt;
        this.ownerTargetId = ownerTargetId;
        this.ownerOrganizationUnitId = ownerOrganizationUnitId;
        this.createdByActorId = createdByActorId;
        this.documentType = documentType;
        this.documentClassification = documentClassification;
        this.documentStatus = documentStatus;
    }
}
