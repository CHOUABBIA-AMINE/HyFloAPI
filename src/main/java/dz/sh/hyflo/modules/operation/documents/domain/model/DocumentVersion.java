/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : DocumentVersion
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Class
 * @Layer       : Model
 * @Module      : Modules / Operation / Documents
 * @Package     : dz.sh.hyflo.modules.operation.documents.domain.model
 *
 * @Description : Persists owner-controlled DocumentVersion business data.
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
@Table(name = "T_40_05_05", uniqueConstraints = {@UniqueConstraint(name = "T_40_05_05_UK_01", columnNames = {"F_17", "F_01"})})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class DocumentVersion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "F_00")
    private Long id;

    @Column(name = "F_01", nullable = false, updatable = false)
    private int versionNumber;

    @Size(max = 120)
    @Column(name = "F_02", nullable = true, updatable = false, length = 120)
    private String titleAr;

    @Size(max = 120)
    @Column(name = "F_03", nullable = true, updatable = false, length = 120)
    private String titleFr;

    @Size(max = 120)
    @Column(name = "F_04", nullable = true, updatable = false, length = 120)
    private String titleEn;

    @Size(max = 1000)
    @Column(name = "F_05", nullable = true, updatable = false, length = 1000)
    private String description;

    @Column(name = "F_06", nullable = true, updatable = false)
    private LocalDate documentDate;

    @Column(name = "F_07", nullable = true, updatable = false)
    private Instant effectiveFrom;

    @Column(name = "F_08", nullable = true, updatable = false)
    private Instant effectiveTo;

    @Column(name = "F_09", nullable = false, updatable = false)
    private Instant uploadedAt;

    @Column(name = "F_10", nullable = true, updatable = false)
    private Instant approvedAt;

    @Size(max = 64)
    @NotBlank
    @Column(name = "F_11", nullable = false, updatable = false, length = 64)
    private String contentHash;

    @Column(name = "F_12", nullable = false, updatable = false)
    private Long fileId;

    @Column(name = "F_13", nullable = true, updatable = false)
    private Long languageId;

    @Column(name = "F_14", nullable = false, updatable = false)
    private Long uploadedByActorId;

    @Column(name = "F_15", nullable = true, updatable = false)
    private Long approvedByActorId;

    @Column(name = "F_16", nullable = true, updatable = false)
    private Long workflowInstanceId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_17", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_40_05_05_FK_01"))
    private Document document;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_18", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_40_05_05_FK_02"))
    private DocumentStatus documentStatus;

    public DocumentVersion(int versionNumber, String titleAr, String titleFr, String titleEn, String description, LocalDate documentDate, Instant effectiveFrom, Instant effectiveTo, Instant uploadedAt, Instant approvedAt, String contentHash, Long fileId, Long languageId, Long uploadedByActorId, Long approvedByActorId, Long workflowInstanceId, Document document, DocumentStatus documentStatus) {
        if (versionNumber <= 0) {
            throw new IllegalArgumentException("Invalid versionNumber");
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
        if (description != null && (description.isBlank() || description.length() > 1000)) {
            throw new IllegalArgumentException("Invalid description");
        }
        if (uploadedAt == null) {
            throw new IllegalArgumentException("uploadedAt is required");
        }
        if (contentHash == null || (contentHash.isBlank() || contentHash.length() > 64)) {
            throw new IllegalArgumentException("Invalid contentHash");
        }
        if (!contentHash.matches("[0-9a-f]{64}")) {
            throw new IllegalArgumentException("Expected lowercase SHA-256 hash");
        }
        if (fileId == null || fileId <= 0) {
            throw new IllegalArgumentException("Invalid fileId");
        }
        if (languageId != null && languageId <= 0) {
            throw new IllegalArgumentException("Invalid languageId");
        }
        if (uploadedByActorId == null || uploadedByActorId <= 0) {
            throw new IllegalArgumentException("Invalid uploadedByActorId");
        }
        if (approvedByActorId != null && approvedByActorId <= 0) {
            throw new IllegalArgumentException("Invalid approvedByActorId");
        }
        if (workflowInstanceId != null && workflowInstanceId <= 0) {
            throw new IllegalArgumentException("Invalid workflowInstanceId");
        }
        if (document == null) {
            throw new IllegalArgumentException("document is required");
        }
        if (documentStatus == null) {
            throw new IllegalArgumentException("documentStatus is required");
        }
        if (titleAr == null && titleFr == null && titleEn == null) {
            throw new IllegalArgumentException("At least one localized title is required");
        }
        if (!"VERSION".equals(documentStatus.getScopeCode())) {
            throw new IllegalArgumentException("Incorrect status scope");
        }
        if (effectiveFrom != null && effectiveTo != null && effectiveFrom.compareTo(effectiveTo) >= 0) {
            throw new IllegalArgumentException("Invalid order: effectiveFrom / effectiveTo");
        }
        if ((approvedAt == null) != (approvedByActorId == null)) {
            throw new IllegalArgumentException("Paired evidence required: approvedAt / approvedByActorId");
        }
        if ((approvedAt == null) != (workflowInstanceId == null)) {
            throw new IllegalArgumentException("Paired evidence required: approvedAt / workflowInstanceId");
        }
        if (approvedAt != null && (uploadedAt == null || approvedAt.compareTo(uploadedAt) < 0)) {
            throw new IllegalArgumentException("Approval requires preceding evidence");
        }
        if (uploadedAt.compareTo(document.getCreatedAt()) < 0) {
            throw new IllegalArgumentException("Version predates document");
        }
        this.versionNumber = versionNumber;
        this.titleAr = titleAr;
        this.titleFr = titleFr;
        this.titleEn = titleEn;
        this.description = description;
        this.documentDate = documentDate;
        this.effectiveFrom = effectiveFrom;
        this.effectiveTo = effectiveTo;
        this.uploadedAt = uploadedAt;
        this.approvedAt = approvedAt;
        this.contentHash = contentHash;
        this.fileId = fileId;
        this.languageId = languageId;
        this.uploadedByActorId = uploadedByActorId;
        this.approvedByActorId = approvedByActorId;
        this.workflowInstanceId = workflowInstanceId;
        this.document = document;
        this.documentStatus = documentStatus;
    }
}
