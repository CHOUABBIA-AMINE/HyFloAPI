/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : DocumentTargetLink
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Class
 * @Layer       : Model
 * @Module      : Modules / Operation / Documents
 * @Package     : dz.sh.hyflo.modules.operation.documents.domain.model
 *
 * @Description : Persists owner-controlled DocumentTargetLink business data.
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
@Table(name = "T_40_05_06")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class DocumentTargetLink {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "F_00")
    private Long id;

    @Size(max = 160)
    @NotBlank
    @Column(name = "F_01", nullable = false, updatable = false, length = 160)
    private String targetModule;

    @Size(max = 64)
    @NotBlank
    @Column(name = "F_02", nullable = false, updatable = false, length = 64)
    private String targetTypeCode;

    @Size(max = 64)
    @NotBlank
    @Column(name = "F_03", nullable = false, updatable = false, length = 64)
    private String linkRoleCode;

    @Column(name = "F_04", nullable = false, updatable = false)
    private boolean primaryLink;

    @Column(name = "F_05", nullable = false, updatable = false)
    private Instant linkedAt;

    @Column(name = "F_06", nullable = true, updatable = false)
    private Instant unlinkedAt;

    @Column(name = "F_07", nullable = false, updatable = false)
    private Long targetId;

    @Column(name = "F_08", nullable = false, updatable = false)
    private Long linkedByActorId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_09", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_40_05_06_FK_01"))
    private Document document;

    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "F_10", referencedColumnName = "F_00", nullable = true, updatable = false, foreignKey = @ForeignKey(name = "T_40_05_06_FK_02"))
    private DocumentVersion documentVersion;

    public DocumentTargetLink(String targetModule, String targetTypeCode, String linkRoleCode, boolean primaryLink, Instant linkedAt, Instant unlinkedAt, Long targetId, Long linkedByActorId, Document document, DocumentVersion documentVersion) {
        if (targetModule == null || (targetModule.isBlank() || targetModule.length() > 160)) {
            throw new IllegalArgumentException("Invalid targetModule");
        }
        if (targetTypeCode != null) {
            targetTypeCode = targetTypeCode.strip().toUpperCase(Locale.ROOT);
        }
        if (targetTypeCode == null || (targetTypeCode.isBlank() || targetTypeCode.length() > 64)) {
            throw new IllegalArgumentException("Invalid targetTypeCode");
        }
        if (targetTypeCode != null && !targetTypeCode.matches("[A-Z][A-Z0-9_.-]{0,63}")) {
            throw new IllegalArgumentException("Invalid stable targetTypeCode");
        }
        if (linkRoleCode != null) {
            linkRoleCode = linkRoleCode.strip().toUpperCase(Locale.ROOT);
        }
        if (linkRoleCode == null || (linkRoleCode.isBlank() || linkRoleCode.length() > 64)) {
            throw new IllegalArgumentException("Invalid linkRoleCode");
        }
        if (linkRoleCode != null && !linkRoleCode.matches("[A-Z][A-Z0-9_.-]{0,63}")) {
            throw new IllegalArgumentException("Invalid stable linkRoleCode");
        }
        if (linkedAt == null) {
            throw new IllegalArgumentException("linkedAt is required");
        }
        if (targetId == null || targetId <= 0) {
            throw new IllegalArgumentException("Invalid targetId");
        }
        if (linkedByActorId == null || linkedByActorId <= 0) {
            throw new IllegalArgumentException("Invalid linkedByActorId");
        }
        if (document == null) {
            throw new IllegalArgumentException("document is required");
        }
        if (documentVersion != null && !(document == documentVersion.getDocument() || (document != null && documentVersion.getDocument() != null && document.getId() != null && document.getId().equals(documentVersion.getDocument().getId())))) {
            throw new IllegalArgumentException("Version belongs to another document");
        }
        if (linkedAt != null && unlinkedAt != null && linkedAt.compareTo(unlinkedAt) >= 0) {
            throw new IllegalArgumentException("Invalid order: linkedAt / unlinkedAt");
        }
        if (linkedAt.compareTo(document.getCreatedAt()) < 0 || documentVersion != null && linkedAt.compareTo(documentVersion.getUploadedAt()) < 0) {
            throw new IllegalArgumentException("Link predates evidence");
        }
        this.targetModule = targetModule;
        this.targetTypeCode = targetTypeCode;
        this.linkRoleCode = linkRoleCode;
        this.primaryLink = primaryLink;
        this.linkedAt = linkedAt;
        this.unlinkedAt = unlinkedAt;
        this.targetId = targetId;
        this.linkedByActorId = linkedByActorId;
        this.document = document;
        this.documentVersion = documentVersion;
    }
}
