/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : CustodyMeteringSystem
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Class
 * @Layer       : Model
 * @Module      : Modules / Operation / Custody
 * @Package     : dz.sh.hyflo.modules.operation.custody.domain.model
 *
 * @Description : Persists owner-controlled CustodyMeteringSystem business data.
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
@Table(name = "T_40_04_06", uniqueConstraints = {@UniqueConstraint(name = "T_40_04_06_UK_01", columnNames = {"F_01"})})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CustodyMeteringSystem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "F_00")
    private Long id;

    @Size(max = 64)
    @NotBlank
    @Column(name = "F_01", nullable = false, updatable = false, length = 64)
    private String code;

    @Size(max = 160)
    @NotBlank
    @Column(name = "F_02", nullable = false, updatable = false, length = 160)
    private String name;

    @Column(name = "F_03", nullable = false, updatable = false)
    private Instant validFrom;

    @Column(name = "F_04", nullable = true, updatable = false)
    private Instant validTo;

    @Column(name = "F_05", nullable = false, updatable = false)
    private Long equipmentId;

    @Column(name = "F_06", nullable = true, updatable = false)
    private Long calibrationDocumentVersionId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_07", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_40_04_06_FK_01"))
    private CustodyTransferPoint custodyTransferPoint;

    public CustodyMeteringSystem(String code, String name, Instant validFrom, Instant validTo, Long equipmentId, Long calibrationDocumentVersionId, CustodyTransferPoint custodyTransferPoint) {
        if (code != null) {
            code = code.strip().toUpperCase(Locale.ROOT);
        }
        if (code == null || (code.isBlank() || code.length() > 64)) {
            throw new IllegalArgumentException("Invalid code");
        }
        if (code != null && !code.matches("[A-Z][A-Z0-9_.-]{0,63}")) {
            throw new IllegalArgumentException("Invalid stable code");
        }
        if (name == null || (name.isBlank() || name.length() > 160)) {
            throw new IllegalArgumentException("Invalid name");
        }
        if (validFrom == null) {
            throw new IllegalArgumentException("validFrom is required");
        }
        if (equipmentId == null || equipmentId <= 0) {
            throw new IllegalArgumentException("Invalid equipmentId");
        }
        if (calibrationDocumentVersionId != null && calibrationDocumentVersionId <= 0) {
            throw new IllegalArgumentException("Invalid calibrationDocumentVersionId");
        }
        if (custodyTransferPoint == null) {
            throw new IllegalArgumentException("custodyTransferPoint is required");
        }
        if (validFrom != null && validTo != null && validFrom.compareTo(validTo) >= 0) {
            throw new IllegalArgumentException("Invalid order: validFrom / validTo");
        }
        if (validFrom != null && custodyTransferPoint.getValidFrom() != null && validFrom.compareTo(custodyTransferPoint.getValidFrom()) < 0 || custodyTransferPoint.getValidTo() != null && (validTo == null || validTo.compareTo(custodyTransferPoint.getValidTo()) > 0)) {
            throw new IllegalArgumentException("Interval outside parent validity");
        }
        this.code = code;
        this.name = name;
        this.validFrom = validFrom;
        this.validTo = validTo;
        this.equipmentId = equipmentId;
        this.calibrationDocumentVersionId = calibrationDocumentVersionId;
        this.custodyTransferPoint = custodyTransferPoint;
    }
}
