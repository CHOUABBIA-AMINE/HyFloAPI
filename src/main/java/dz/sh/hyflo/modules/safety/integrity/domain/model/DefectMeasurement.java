/**
 *
 * @Project     : HyFloAPI
 * @Product     : Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : DefectMeasurement
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Class
 * @Layer       : Model
 * @Module      : Modules / Safety / Integrity
 * @Package     : dz.sh.hyflo.modules.safety.integrity.domain.model
 *
 * @Description : Stores DefectMeasurement evidence and validates its local invariants.
 */

package dz.sh.hyflo.modules.safety.integrity.domain.model;

import dz.sh.hyflo.modules.foundation.reference.contract.MeasurementReference;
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
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Locale;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "T_50_03_07", uniqueConstraints = {
    @UniqueConstraint(name = "T_50_03_07_UK_01", columnNames = {"F_09", "F_01"})
})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class DefectMeasurement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "F_00")
    private Long id;

    @Column(name = "F_01", nullable = false, updatable = false)
    private int sequence;

    @Column(name = "F_02", nullable = false, updatable = false)
    private Instant measuredAt;

    @Column(name = "F_03", nullable = false, updatable = false, precision = 24, scale = 9)
    private BigDecimal measuredValue;

    @Column(name = "F_04", nullable = false, updatable = false, length = 64)
    private String methodCode;

    @Column(name = "F_05", nullable = false, updatable = false)
    private Long measurementUnitId;

    @Column(name = "F_06", nullable = false, updatable = false)
    private Long measurementMetricId;

    @Column(name = "F_07", nullable = false, updatable = false)
    private Long recordedByActorId;

    @Column(name = "F_08", nullable = true, updatable = false)
    private Long evidenceDocumentVersionId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_09", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_50_03_07_FK_01"))
    private PipelineDefect pipelineDefect;

    public DefectMeasurement(int sequence, Instant measuredAt, BigDecimal measuredValue, String methodCode,
            Long measurementUnitId, Long measurementMetricId, Long recordedByActorId,
            Long evidenceDocumentVersionId, PipelineDefect pipelineDefect) {
        this(sequence, measuredAt, measuredValue, methodCode, measurementUnitId, measurementMetricId, recordedByActorId, evidenceDocumentVersionId, pipelineDefect, null);
    }

    public DefectMeasurement(int sequence, Instant measuredAt, BigDecimal measuredValue, String methodCode,
            Long measurementUnitId, Long measurementMetricId, Long recordedByActorId,
            Long evidenceDocumentVersionId, PipelineDefect pipelineDefect, MeasurementReference measurementReference) {
        if (sequence <= 0) {
            throw new IllegalArgumentException("Invalid sequence");
        }
        if (measuredAt == null) {
            throw new IllegalArgumentException("measuredAt is required");
        }
        if (measuredValue == null) {
            throw new IllegalArgumentException("measuredValue is required");
        }
        if ((measuredValue.stripTrailingZeros().scale() > 9 || measuredValue.precision() - measuredValue.scale() > 15)) {
            throw new IllegalArgumentException("measuredValue exceeds decimal precision");
        }
        methodCode = methodCode == null ? null : methodCode.strip().toUpperCase(Locale.ROOT);
        if (methodCode == null || !methodCode.matches("[A-Z][A-Z0-9_.-]{0,63}")) {
            throw new IllegalArgumentException("Invalid methodCode");
        }
        if (measurementUnitId == null || measurementUnitId <= 0) {
            throw new IllegalArgumentException("Invalid measurementUnitId");
        }
        if (measurementMetricId == null || measurementMetricId <= 0) {
            throw new IllegalArgumentException("Invalid measurementMetricId");
        }
        if (recordedByActorId == null || recordedByActorId <= 0) {
            throw new IllegalArgumentException("Invalid recordedByActorId");
        }
        if (evidenceDocumentVersionId != null && evidenceDocumentVersionId <= 0) {
            throw new IllegalArgumentException("Invalid evidenceDocumentVersionId");
        }
        if (pipelineDefect == null) {
            throw new IllegalArgumentException("pipelineDefect is required");
        }

        if (measurementReference != null) {
            if (!measurementMetricId.equals(measurementReference.metricId())) {
                throw new IllegalArgumentException("Defect metric mismatch");
            }
            measurementReference.requireNumeric(measurementUnitId, null, null, null, null);
        }
        this.sequence = sequence;
        this.measuredAt = measuredAt;
        this.measuredValue = measuredValue;
        this.methodCode = methodCode;
        this.measurementUnitId = measurementUnitId;
        this.measurementMetricId = measurementMetricId;
        this.recordedByActorId = recordedByActorId;
        this.evidenceDocumentVersionId = evidenceDocumentVersionId;
        this.pipelineDefect = pipelineDefect;
    }
}
