/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : CustodyAgreement
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Class
 * @Layer       : Model
 * @Module      : Modules / Operation / Custody
 * @Package     : dz.sh.hyflo.modules.operation.custody.domain.model
 *
 * @Description : Persists owner-controlled CustodyAgreement business data.
 */

package dz.sh.hyflo.modules.operation.custody.domain.model;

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
@Table(name = "T_40_04_04", uniqueConstraints = {@UniqueConstraint(name = "T_40_04_04_UK_01", columnNames = {"F_01"})})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CustodyAgreement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "F_00")
    private Long id;

    @Size(max = 160)
    @NotBlank
    @Column(name = "F_01", nullable = false, updatable = false, length = 160)
    private String agreementNumber;

    @Size(max = 160)
    @NotBlank
    @Column(name = "F_02", nullable = false, updatable = false, length = 160)
    private String title;

    @Size(max = 1000)
    @Column(name = "F_03", nullable = true, updatable = false, length = 1000)
    private String description;

    @Column(name = "F_04", nullable = false, updatable = false)
    private Instant validFrom;

    @Column(name = "F_05", nullable = true, updatable = false)
    private Instant validTo;

    @Column(name = "F_06", nullable = true, updatable = false)
    private Long documentVersionId;

    @Column(name = "F_07", nullable = false, updatable = false)
    private Long createdByActorId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_08", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_40_04_04_FK_01"))
    private CustodyTransferPoint custodyTransferPoint;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_09", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_40_04_04_FK_02"))
    private CustodyStatus custodyStatus;

    public CustodyAgreement(String agreementNumber, String title, String description, Instant validFrom, Instant validTo, Long documentVersionId, Long createdByActorId, CustodyTransferPoint custodyTransferPoint, CustodyStatus custodyStatus) {
        if (agreementNumber == null || (agreementNumber.isBlank() || agreementNumber.length() > 160)) {
            throw new IllegalArgumentException("Invalid agreementNumber");
        }
        if (title == null || (title.isBlank() || title.length() > 160)) {
            throw new IllegalArgumentException("Invalid title");
        }
        if (description != null && (description.isBlank() || description.length() > 1000)) {
            throw new IllegalArgumentException("Invalid description");
        }
        if (validFrom == null) {
            throw new IllegalArgumentException("validFrom is required");
        }
        if (documentVersionId != null && documentVersionId <= 0) {
            throw new IllegalArgumentException("Invalid documentVersionId");
        }
        if (createdByActorId == null || createdByActorId <= 0) {
            throw new IllegalArgumentException("Invalid createdByActorId");
        }
        if (custodyTransferPoint == null) {
            throw new IllegalArgumentException("custodyTransferPoint is required");
        }
        if (custodyStatus == null) {
            throw new IllegalArgumentException("custodyStatus is required");
        }
        if (!"AGREEMENT".equals(custodyStatus.getScopeCode())) {
            throw new IllegalArgumentException("Incorrect status scope");
        }
        if (validFrom != null && validTo != null && validFrom.compareTo(validTo) >= 0) {
            throw new IllegalArgumentException("Invalid order: validFrom / validTo");
        }
        if (validFrom != null && custodyTransferPoint.getValidFrom() != null && validFrom.compareTo(custodyTransferPoint.getValidFrom()) < 0 || custodyTransferPoint.getValidTo() != null && (validTo == null || validTo.compareTo(custodyTransferPoint.getValidTo()) > 0)) {
            throw new IllegalArgumentException("Interval outside parent validity");
        }
        this.agreementNumber = agreementNumber;
        this.title = title;
        this.description = description;
        this.validFrom = validFrom;
        this.validTo = validTo;
        this.documentVersionId = documentVersionId;
        this.createdByActorId = createdByActorId;
        this.custodyTransferPoint = custodyTransferPoint;
        this.custodyStatus = custodyStatus;
    }
}
