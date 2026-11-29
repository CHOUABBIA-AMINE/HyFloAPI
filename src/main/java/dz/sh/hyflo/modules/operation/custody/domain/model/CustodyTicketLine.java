/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : CustodyTicketLine
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Class
 * @Layer       : Model
 * @Module      : Modules / Operation / Custody
 * @Package     : dz.sh.hyflo.modules.operation.custody.domain.model
 *
 * @Description : Persists owner-controlled CustodyTicketLine business data.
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
@Table(name = "T_40_04_11", uniqueConstraints = {@UniqueConstraint(name = "T_40_04_11_UK_01", columnNames = {"F_08", "F_01"})})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CustodyTicketLine {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "F_00")
    private Long id;

    @Column(name = "F_01", nullable = false, updatable = false)
    private int lineNumber;

    @Column(name = "F_02", nullable = false, updatable = false, precision = 24, scale = 9)
    private BigDecimal quantity;

    @Column(name = "F_03", nullable = true, updatable = false, precision = 24, scale = 9)
    private BigDecimal referenceTemperatureK;

    @Column(name = "F_04", nullable = true, updatable = false, precision = 24, scale = 9)
    private BigDecimal referencePressureBarAbsolute;

    @Size(max = 1000)
    @Column(name = "F_05", nullable = true, updatable = false, length = 1000)
    private String description;

    @Column(name = "F_06", nullable = false, updatable = false)
    private Long productId;

    @Column(name = "F_07", nullable = false, updatable = false)
    private Long measurementUnitId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_08", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_40_04_11_FK_01"))
    private CustodyTransferTicket custodyTransferTicket;

    public CustodyTicketLine(int lineNumber, BigDecimal quantity, BigDecimal referenceTemperatureK, BigDecimal referencePressureBarAbsolute, String description, Long productId, Long measurementUnitId, CustodyTransferTicket custodyTransferTicket) {
        if (lineNumber <= 0) {
            throw new IllegalArgumentException("Invalid lineNumber");
        }
        if (quantity == null) {
            throw new IllegalArgumentException("quantity is required");
        }
        if (quantity != null && (quantity.stripTrailingZeros().scale() > 9 || quantity.precision() - quantity.scale() > 15)) {
            throw new IllegalArgumentException("Value exceeds storage precision for quantity");
        }
        if (referenceTemperatureK != null && (referenceTemperatureK.stripTrailingZeros().scale() > 9 || referenceTemperatureK.precision() - referenceTemperatureK.scale() > 15)) {
            throw new IllegalArgumentException("Value exceeds storage precision for referenceTemperatureK");
        }
        if (referencePressureBarAbsolute != null && (referencePressureBarAbsolute.stripTrailingZeros().scale() > 9 || referencePressureBarAbsolute.precision() - referencePressureBarAbsolute.scale() > 15)) {
            throw new IllegalArgumentException("Value exceeds storage precision for referencePressureBarAbsolute");
        }
        if (description != null && (description.isBlank() || description.length() > 1000)) {
            throw new IllegalArgumentException("Invalid description");
        }
        if (productId == null || productId <= 0) {
            throw new IllegalArgumentException("Invalid productId");
        }
        if (measurementUnitId == null || measurementUnitId <= 0) {
            throw new IllegalArgumentException("Invalid measurementUnitId");
        }
        if (custodyTransferTicket == null) {
            throw new IllegalArgumentException("custodyTransferTicket is required");
        }
        if (quantity != null && quantity.signum() <= 0) {
            throw new IllegalArgumentException("Expected positive quantity");
        }
        if ((referenceTemperatureK == null) != (referencePressureBarAbsolute == null)) {
            throw new IllegalArgumentException("Paired evidence required: referenceTemperatureK / referencePressureBarAbsolute");
        }
        if (referenceTemperatureK != null && referenceTemperatureK.signum() <= 0) {
            throw new IllegalArgumentException("Expected positive referenceTemperatureK");
        }
        if (referencePressureBarAbsolute != null && referencePressureBarAbsolute.signum() <= 0) {
            throw new IllegalArgumentException("Expected positive referencePressureBarAbsolute");
        }
        this.lineNumber = lineNumber;
        this.quantity = quantity;
        this.referenceTemperatureK = referenceTemperatureK;
        this.referencePressureBarAbsolute = referencePressureBarAbsolute;
        this.description = description;
        this.productId = productId;
        this.measurementUnitId = measurementUnitId;
        this.custodyTransferTicket = custodyTransferTicket;
    }
}
