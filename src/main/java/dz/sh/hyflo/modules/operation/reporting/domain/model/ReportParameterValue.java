/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : ReportParameterValue
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Class
 * @Layer       : Model
 * @Module      : Modules / Operation / Reporting
 * @Package     : dz.sh.hyflo.modules.operation.reporting.domain.model
 *
 * @Description : Persists owner-controlled ReportParameterValue business data.
 */

package dz.sh.hyflo.modules.operation.reporting.domain.model;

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
@Table(name = "T_40_06_06", uniqueConstraints = {@UniqueConstraint(name = "T_40_06_06_UK_01", columnNames = {"F_06", "F_07"})})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ReportParameterValue {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "F_00")
    private Long id;

    @Size(max = 1000)
    @Column(name = "F_01", nullable = true, updatable = false, length = 1000)
    private String textValue;

    @Column(name = "F_02", nullable = true, updatable = false, precision = 24, scale = 9)
    private BigDecimal numericValue;

    @Column(name = "F_03", nullable = true, updatable = false)
    private Boolean booleanValue;

    @Column(name = "F_04", nullable = true, updatable = false)
    private LocalDate dateValue;

    @Column(name = "F_05", nullable = true, updatable = false)
    private Instant instantValue;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_06", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_40_06_06_FK_01"))
    private ReportRequest reportRequest;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_07", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_40_06_06_FK_02"))
    private ReportParameterDefinition reportParameterDefinition;

    public ReportParameterValue(String textValue, BigDecimal numericValue, Boolean booleanValue, LocalDate dateValue, Instant instantValue, ReportRequest reportRequest, ReportParameterDefinition reportParameterDefinition) {
        if (textValue != null && (textValue.isBlank() || textValue.length() > 1000)) {
            throw new IllegalArgumentException("Invalid textValue");
        }
        if (numericValue != null && (numericValue.stripTrailingZeros().scale() > 9 || numericValue.precision() - numericValue.scale() > 15)) {
            throw new IllegalArgumentException("Value exceeds storage precision for numericValue");
        }
        if (reportRequest == null) {
            throw new IllegalArgumentException("reportRequest is required");
        }
        if (reportParameterDefinition == null) {
            throw new IllegalArgumentException("reportParameterDefinition is required");
        }
        if (!(reportRequest.getReportDefinitionRevision() == reportParameterDefinition.getReportDefinitionRevision() || (reportRequest.getReportDefinitionRevision() != null && reportParameterDefinition.getReportDefinitionRevision() != null && reportRequest.getReportDefinitionRevision().getId() != null && reportRequest.getReportDefinitionRevision().getId().equals(reportParameterDefinition.getReportDefinitionRevision().getId())))) {
            throw new IllegalArgumentException("Parameter belongs to another revision");
        }
        if ((textValue == null ? 0 : 1) + (numericValue == null ? 0 : 1) + (booleanValue == null ? 0 : 1) + (dateValue == null ? 0 : 1) + (instantValue == null ? 0 : 1) != 1) {
            throw new IllegalArgumentException("Exactly one typed value required");
        }
        if (!reportParameterDefinition.getValueType().equals(textValue != null ? "TEXT" : numericValue != null ? "NUMERIC" : booleanValue != null ? "BOOLEAN" : dateValue != null ? "DATE" : "INSTANT")) {
            throw new IllegalArgumentException("Value type does not match definition");
        }
        this.textValue = textValue;
        this.numericValue = numericValue;
        this.booleanValue = booleanValue;
        this.dateValue = dateValue;
        this.instantValue = instantValue;
        this.reportRequest = reportRequest;
        this.reportParameterDefinition = reportParameterDefinition;
    }
}
