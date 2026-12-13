/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : PipelineSupplier
 * @CreatedOn   : 11-28-2026
 * @UpdatedOn   : 11-28-2026
 *
 * @Type        : Class
 * @Layer       : Model
 * @Module      : Modules / Engineering / Topology
 * @Package     : dz.sh.hyflo.modules.engineering.topology.domain.model
 *
 * @Description : Persists owner-controlled PipelineSupplier business data.
 */

package dz.sh.hyflo.modules.engineering.topology.domain.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Locale;
import java.util.Set;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "T_30_01_12")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PipelineSupplier {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "F_00")
    private Long id;

    @Column(name = "F_01", nullable = true, updatable = true)
    private LocalDate supplyDate;

    @Size(max = 160)
    @Column(name = "F_02", nullable = true, updatable = true, length = 160)
    private String contractReference;

    @Size(max = 160)
    @Column(name = "F_03", nullable = true, updatable = true, length = 160)
    private String batchReference;

    @Column(name = "F_04", nullable = false, updatable = true)
    private Long partyId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_05", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_30_01_12_FK_01"))
    private Pipeline pipeline;

    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "F_06", referencedColumnName = "F_00", nullable = true, updatable = true, foreignKey = @ForeignKey(name = "T_30_01_12_FK_02"))
    private PipelineSegment pipelineSegment;

    public PipelineSupplier(LocalDate supplyDate, String contractReference, String batchReference, Long partyId, Pipeline pipeline, PipelineSegment pipelineSegment) {
        if (contractReference != null && (contractReference.isBlank() || contractReference.length() > 160)) {
            throw new IllegalArgumentException("Invalid contractReference");
        }
        if (batchReference != null && (batchReference.isBlank() || batchReference.length() > 160)) {
            throw new IllegalArgumentException("Invalid batchReference");
        }
        if (partyId == null || partyId <= 0) {
            throw new IllegalArgumentException("Invalid partyId");
        }
        if (pipeline == null) {
            throw new IllegalArgumentException("pipeline is required");
        }
        if (pipelineSegment != null && !(pipeline == pipelineSegment.getPipeline() || (pipeline.getId() != null && pipeline.getId().equals(pipelineSegment.getPipeline().getId())))) {
            throw new IllegalArgumentException("Supplied segment must belong to pipeline");
        }
        this.supplyDate = supplyDate;
        this.contractReference = contractReference;
        this.batchReference = batchReference;
        this.partyId = partyId;
        this.pipeline = pipeline;
        this.pipelineSegment = pipelineSegment;
    }

    public void correctSupply(Long partyId, PipelineSegment pipelineSegment, LocalDate supplyDate, String contractReference,
                String batchReference) {
        var checked = new PipelineSupplier(
                supplyDate, contractReference, batchReference, partyId, pipeline, pipelineSegment);
        this.partyId = checked.partyId;
        this.pipelineSegment = checked.pipelineSegment;
        this.supplyDate = checked.supplyDate;
        this.contractReference = checked.contractReference;
        this.batchReference = checked.batchReference;
    }
}
