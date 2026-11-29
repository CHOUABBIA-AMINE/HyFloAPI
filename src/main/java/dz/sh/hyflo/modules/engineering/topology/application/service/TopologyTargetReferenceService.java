/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : TopologyTargetReferenceService
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Class
 * @Layer       : Service
 * @Module      : Modules / Engineering / Topology
 * @Package     : dz.sh.hyflo.modules.engineering.topology.application.service
 *
 * @Description : Resolves a typed Engineering target within its owning module.
 */

package dz.sh.hyflo.modules.engineering.topology.application.service;

import dz.sh.hyflo.modules.engineering.topology.contract.EngineeringTargetKind;
import dz.sh.hyflo.modules.engineering.topology.infrastructure.persistence.repository.PipelineSystemRepository;
import dz.sh.hyflo.modules.engineering.topology.infrastructure.persistence.repository.PipelineRepository;
import dz.sh.hyflo.modules.engineering.topology.infrastructure.persistence.repository.PipelineSegmentRepository;
import dz.sh.hyflo.modules.engineering.topology.infrastructure.persistence.repository.TopologyNodeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TopologyTargetReferenceService {
    private static final String INVALID_TARGET = "Invalid Engineering target reference";

    private final PipelineSystemRepository pipelineSystems;
    private final PipelineRepository pipelines;
    private final PipelineSegmentRepository pipelineSegments;
    private final TopologyNodeRepository topologyNodes;

    public TopologyTargetReferenceService(PipelineSystemRepository pipelineSystems,
            PipelineRepository pipelines,
            PipelineSegmentRepository pipelineSegments,
            TopologyNodeRepository topologyNodes) {
        this.pipelineSystems = pipelineSystems;
        this.pipelines = pipelines;
        this.pipelineSegments = pipelineSegments;
        this.topologyNodes = topologyNodes;
    }

    /** Validates target identity for an already-authorized caller. */
    @Transactional(readOnly = true)
    public void requireExistingTarget(String kind, long targetId) {
        if (targetId <= 0 || !EngineeringTargetKind.isTopology(kind)) {
            throw new IllegalArgumentException(INVALID_TARGET);
        }
        boolean exists = switch (kind) {
            case "PIPELINE_SYSTEM" -> pipelineSystems.existsById(targetId);
            case "PIPELINE" -> pipelines.existsById(targetId);
            case "PIPELINE_SEGMENT" -> pipelineSegments.existsById(targetId);
            case "TOPOLOGY_NODE" -> topologyNodes.existsById(targetId);
            default -> false;
        };
        if (!exists) {
            throw new IllegalArgumentException(INVALID_TARGET);
        }
    }
}
