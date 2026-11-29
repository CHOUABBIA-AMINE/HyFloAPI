/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : Nomination
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Class
 * @Layer       : Model
 * @Module      : Modules / Operation / Planning
 * @Package     : dz.sh.hyflo.modules.operation.planning.domain.model
 *
 * @Description : Persists owner-controlled Nomination business data.
 */

package dz.sh.hyflo.modules.operation.planning.domain.model;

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
@Table(name = "T_40_03_07", uniqueConstraints = {@UniqueConstraint(name = "T_40_03_07_UK_01", columnNames = {"F_18", "F_01"})})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Nomination {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "F_00")
    private Long id;

    @Size(max = 64)
    @NotBlank
    @Column(name = "F_01", nullable = false, updatable = false, length = 64)
    private String code;

    @Column(name = "F_02", nullable = false, updatable = false)
    private Instant periodStart;

    @Column(name = "F_03", nullable = false, updatable = false)
    private Instant periodEnd;

    @Column(name = "F_04", nullable = false, updatable = false, precision = 24, scale = 9)
    private BigDecimal quantity;

    @Column(name = "F_05", nullable = true, updatable = false, precision = 24, scale = 9)
    private BigDecimal rate;

    @Column(name = "F_06", nullable = true, updatable = false)
    private Integer priority;

    @Size(max = 64)
    @NotBlank
    @Column(name = "F_07", nullable = false, updatable = false, length = 64)
    private String sourceTypeCode;

    @Size(max = 64)
    @NotBlank
    @Column(name = "F_08", nullable = false, updatable = false, length = 64)
    private String destinationTypeCode;

    @Column(name = "F_09", nullable = true, updatable = false, precision = 24, scale = 9)
    private BigDecimal referenceTemperatureK;

    @Column(name = "F_10", nullable = true, updatable = false, precision = 24, scale = 9)
    private BigDecimal referencePressureBarAbsolute;

    @Column(name = "F_11", nullable = false, updatable = false)
    private Long productId;

    @Column(name = "F_12", nullable = false, updatable = false)
    private Long quantityUnitId;

    @Column(name = "F_13", nullable = true, updatable = false)
    private Long rateUnitId;

    @Column(name = "F_14", nullable = false, updatable = false)
    private Long sourceId;

    @Column(name = "F_15", nullable = false, updatable = false)
    private Long destinationId;

    @Column(name = "F_16", nullable = false, updatable = false)
    private Long shipperPartyId;

    @Column(name = "F_17", nullable = true, updatable = false)
    private Long counterpartyId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_18", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_40_03_07_FK_01"))
    private PlanRevision planRevision;

    public Nomination(String code, Instant periodStart, Instant periodEnd, BigDecimal quantity, BigDecimal rate, Integer priority, String sourceTypeCode, String destinationTypeCode, BigDecimal referenceTemperatureK, BigDecimal referencePressureBarAbsolute, Long productId, Long quantityUnitId, Long rateUnitId, Long sourceId, Long destinationId, Long shipperPartyId, Long counterpartyId, PlanRevision planRevision) {
        if (code != null) {
            code = code.strip().toUpperCase(Locale.ROOT);
        }
        if (code == null || (code.isBlank() || code.length() > 64)) {
            throw new IllegalArgumentException("Invalid code");
        }
        if (code != null && !code.matches("[A-Z][A-Z0-9_.-]{0,63}")) {
            throw new IllegalArgumentException("Invalid stable code");
        }
        if (periodStart == null) {
            throw new IllegalArgumentException("periodStart is required");
        }
        if (periodEnd == null) {
            throw new IllegalArgumentException("periodEnd is required");
        }
        if (quantity == null) {
            throw new IllegalArgumentException("quantity is required");
        }
        if (quantity != null && (quantity.stripTrailingZeros().scale() > 9 || quantity.precision() - quantity.scale() > 15)) {
            throw new IllegalArgumentException("Value exceeds storage precision for quantity");
        }
        if (rate != null && (rate.stripTrailingZeros().scale() > 9 || rate.precision() - rate.scale() > 15)) {
            throw new IllegalArgumentException("Value exceeds storage precision for rate");
        }
        if (priority != null && priority < 0) {
            throw new IllegalArgumentException("Invalid priority");
        }
        if (sourceTypeCode != null) {
            sourceTypeCode = sourceTypeCode.strip().toUpperCase(Locale.ROOT);
        }
        if (sourceTypeCode == null || (sourceTypeCode.isBlank() || sourceTypeCode.length() > 64)) {
            throw new IllegalArgumentException("Invalid sourceTypeCode");
        }
        if (sourceTypeCode != null && !sourceTypeCode.matches("[A-Z][A-Z0-9_.-]{0,63}")) {
            throw new IllegalArgumentException("Invalid stable sourceTypeCode");
        }
        if (destinationTypeCode != null) {
            destinationTypeCode = destinationTypeCode.strip().toUpperCase(Locale.ROOT);
        }
        if (destinationTypeCode == null || (destinationTypeCode.isBlank() || destinationTypeCode.length() > 64)) {
            throw new IllegalArgumentException("Invalid destinationTypeCode");
        }
        if (destinationTypeCode != null && !destinationTypeCode.matches("[A-Z][A-Z0-9_.-]{0,63}")) {
            throw new IllegalArgumentException("Invalid stable destinationTypeCode");
        }
        if (referenceTemperatureK != null && (referenceTemperatureK.stripTrailingZeros().scale() > 9 || referenceTemperatureK.precision() - referenceTemperatureK.scale() > 15)) {
            throw new IllegalArgumentException("Value exceeds storage precision for referenceTemperatureK");
        }
        if (referencePressureBarAbsolute != null && (referencePressureBarAbsolute.stripTrailingZeros().scale() > 9 || referencePressureBarAbsolute.precision() - referencePressureBarAbsolute.scale() > 15)) {
            throw new IllegalArgumentException("Value exceeds storage precision for referencePressureBarAbsolute");
        }
        if (productId == null || productId <= 0) {
            throw new IllegalArgumentException("Invalid productId");
        }
        if (quantityUnitId == null || quantityUnitId <= 0) {
            throw new IllegalArgumentException("Invalid quantityUnitId");
        }
        if (rateUnitId != null && rateUnitId <= 0) {
            throw new IllegalArgumentException("Invalid rateUnitId");
        }
        if (sourceId == null || sourceId <= 0) {
            throw new IllegalArgumentException("Invalid sourceId");
        }
        if (destinationId == null || destinationId <= 0) {
            throw new IllegalArgumentException("Invalid destinationId");
        }
        if (shipperPartyId == null || shipperPartyId <= 0) {
            throw new IllegalArgumentException("Invalid shipperPartyId");
        }
        if (counterpartyId != null && counterpartyId <= 0) {
            throw new IllegalArgumentException("Invalid counterpartyId");
        }
        if (planRevision == null) {
            throw new IllegalArgumentException("planRevision is required");
        }
        if (periodStart != null && periodEnd != null && periodStart.compareTo(periodEnd) >= 0) {
            throw new IllegalArgumentException("Invalid order: periodStart / periodEnd");
        }
        if (periodStart != null && planRevision.getOperationalPlan().getPlanningPeriod().getPeriodStart() != null && periodStart.compareTo(planRevision.getOperationalPlan().getPlanningPeriod().getPeriodStart()) < 0 || planRevision.getOperationalPlan().getPlanningPeriod().getPeriodEnd() != null && (periodEnd == null || periodEnd.compareTo(planRevision.getOperationalPlan().getPlanningPeriod().getPeriodEnd()) > 0)) {
            throw new IllegalArgumentException("Interval outside parent validity");
        }
        if (quantity != null && quantity.signum() <= 0) {
            throw new IllegalArgumentException("Expected positive quantity");
        }
        if (rate != null && rate.signum() <= 0) {
            throw new IllegalArgumentException("Expected positive rate");
        }
        if ((rate == null) != (rateUnitId == null)) {
            throw new IllegalArgumentException("Paired evidence required: rate / rateUnitId");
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
        if (sourceTypeCode.equals(destinationTypeCode) && sourceId.equals(destinationId)) {
            throw new IllegalArgumentException("Nomination endpoints must differ");
        }
        this.code = code;
        this.periodStart = periodStart;
        this.periodEnd = periodEnd;
        this.quantity = quantity;
        this.rate = rate;
        this.priority = priority;
        this.sourceTypeCode = sourceTypeCode;
        this.destinationTypeCode = destinationTypeCode;
        this.referenceTemperatureK = referenceTemperatureK;
        this.referencePressureBarAbsolute = referencePressureBarAbsolute;
        this.productId = productId;
        this.quantityUnitId = quantityUnitId;
        this.rateUnitId = rateUnitId;
        this.sourceId = sourceId;
        this.destinationId = destinationId;
        this.shipperPartyId = shipperPartyId;
        this.counterpartyId = counterpartyId;
        this.planRevision = planRevision;
    }
}
