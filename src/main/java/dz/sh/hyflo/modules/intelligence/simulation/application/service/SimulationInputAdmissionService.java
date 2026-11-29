/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : SimulationInputAdmissionService
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Class
 * @Layer       : Service
 * @Module      : Modules / Intelligence / Simulation
 * @Package     : dz.sh.hyflo.modules.intelligence.simulation.application.service
 *
 * @Description : Verifies a pinned simulation input manifest and boundary series.
 */

package dz.sh.hyflo.modules.intelligence.simulation.application.service;

import dz.sh.hyflo.modules.engineering.topology.application.service.TopologyRevisionEvidenceService;
import dz.sh.hyflo.modules.engineering.topology.application.service.TopologyRevisionEvidenceService.PublishedRevision;
import dz.sh.hyflo.modules.engineering.topology.application.service.TopologyRevisionEvidenceService.RevisionRequest;
import dz.sh.hyflo.modules.engineering.topology.application.service.TopologyRevisionEvidenceService.Subject;
import dz.sh.hyflo.modules.foundation.identity.application.service.EffectiveAuthorizationService;
import dz.sh.hyflo.modules.foundation.identity.application.service.SessionAuthenticationService.CurrentIdentity;
import dz.sh.hyflo.modules.foundation.infra.application.service.FileService;
import dz.sh.hyflo.modules.foundation.reference.application.service.MeasurementReferenceService;
import dz.sh.hyflo.modules.intelligence.simulation.infrastructure.persistence.repository.SimulationBoundaryConditionRepository;
import dz.sh.hyflo.modules.intelligence.simulation.infrastructure.persistence.repository.SimulationInputReferenceRepository;
import dz.sh.hyflo.modules.intelligence.simulation.infrastructure.persistence.repository.SimulationInputSnapshotRepository;
import dz.sh.hyflo.modules.operation.telemetry.application.service.TelemetryQualificationService;
import dz.sh.hyflo.modules.operation.telemetry.application.service.TelemetryQualificationService.QualificationRequest;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true, propagation = Propagation.MANDATORY)
public class SimulationInputAdmissionService {
    private final SimulationInputSnapshotRepository snapshots;
    private final SimulationInputReferenceRepository references;
    private final SimulationBoundaryConditionRepository boundaries;
    private final EffectiveAuthorizationService authorization;
    private final FileService files;
    private final TopologyRevisionEvidenceService topology;
    private final TelemetryQualificationService telemetry;
    private final MeasurementReferenceService measurements;

    public SimulationInputAdmissionService(SimulationInputSnapshotRepository snapshots,
            SimulationInputReferenceRepository references, SimulationBoundaryConditionRepository boundaries,
            EffectiveAuthorizationService authorization, FileService files, TopologyRevisionEvidenceService topology,
            TelemetryQualificationService telemetry, MeasurementReferenceService measurements) {
        this.snapshots = snapshots;
        this.references = references;
        this.boundaries = boundaries;
        this.authorization = authorization;
        this.files = files;
        this.topology = topology;
        this.telemetry = telemetry;
        this.measurements = measurements;
    }

    /** Topology references use the shared revision request. Telemetry references need per-row verification. */
    public record ReferenceRequest(long referenceId, QualificationRequest qualification, byte[] evidenceBytes) {
        public ReferenceRequest {
            evidenceBytes = evidenceBytes == null ? null : evidenceBytes.clone();
        }

        @Override
        public byte[] evidenceBytes() {
            return evidenceBytes == null ? null : evidenceBytes.clone();
        }
    }

    public record InputRequest(CurrentIdentity principal, long companyId, String permission, long snapshotId,
            RevisionRequest topology, byte[] manifest, List<ReferenceRequest> referenceRequests) {
        public InputRequest {
            manifest = manifest == null ? null : manifest.clone();
            referenceRequests = List.copyOf(referenceRequests);
        }

        @Override
        public byte[] manifest() {
            return manifest == null ? null : manifest.clone();
        }
    }

    public record AdmittedInput(long snapshotId, long scenarioVersionId, long topologyRevisionId, String manifestHash,
            List<Long> referenceIds) {
        public AdmittedInput {
            referenceIds = List.copyOf(referenceIds);
        }
    }

    public AdmittedInput requireComplete(InputRequest request) {
        authorization.requireCompanyPermission(request.principal(), request.companyId(), request.permission());
        var snapshot = snapshots.findById(request.snapshotId()).orElseThrow(SimulationInputAdmissionService::invalid);
        var scenario = snapshot.getSimulationScenarioVersion();
        var model = scenario.getSimulationModelVersion();
        var pin = request.topology();
        if (pin == null || !request.principal().equals(pin.principal()) || pin.companyId() != request.companyId()
                || scenario.getSimulationScenario().getOwnerOrganizationUnitId() != request.companyId()
                || model.getSimulationModel().getOwnerOrganizationUnitId() != request.companyId()
                || !Objects.equals(model.getTopologyRevisionId(), pin.revisionId())) {
            throw invalid();
        }
        byte[] manifest = request.manifest();
        files.verifyContent(snapshot.getManifestFileId(), snapshot.getManifestHash(), manifest);
        var published = topology.requirePublished(pin);
        var verifiedReferences = requireReferences(request, published, manifest);
        requireBoundaries(scenario.getId(), scenario.getRegime(), published);
        return new AdmittedInput(snapshot.getId(), scenario.getId(), published.revisionId(), snapshot.getManifestHash(),
                verifiedReferences);
    }

    private List<Long> requireReferences(InputRequest request, PublishedRevision published, byte[] manifest) {
        var rows = references.findBySimulationInputSnapshot_IdOrderBySequence(request.snapshotId());
        Map<Long, ReferenceRequest> supplied = new HashMap<>();
        for (ReferenceRequest input : request.referenceRequests()) {
            if (supplied.putIfAbsent(input.referenceId(), input) != null) {
                throw invalid();
            }
        }
        Set<String> kinds = new HashSet<>();
        StringBuilder expected = new StringBuilder();
        for (var row : rows) {
            var input = supplied.remove(row.getId());
            if (input == null || row.getSourceRevisionKey().contains(":") || row.getSourceRevisionKey().contains("\n")
                    || row.getSourceRevisionKey().contains("\r")) {
                throw invalid();
            }
            switch (row.getSourceKind()) {
                case "TOPOLOGY_REVISION" -> {
                    if (input.qualification() != null || input.evidenceBytes() != null
                            || !published.matches(row.getSourceKind(), row.getSourceRecordId(), row.getSourceRevisionKey(),
                                    row.getEvidenceFileId(), row.getEvidenceHash())) {
                        throw invalid();
                    }
                }
                case "TRUSTED_TELEMETRY" -> {
                    var source = input.qualification();
                    if (source == null || source.companyId() != request.companyId()
                            || !request.principal().equals(source.principal()) || !"SIMULATION".equals(source.purpose())
                            || source.trustedReadingId() != row.getSourceRecordId()
                            || !Long.toString(source.rawReadingId()).equals(row.getSourceRevisionKey())) {
                        throw invalid();
                    }
                    var qualified = telemetry.requireQualified(source);
                    if (!Objects.equals(qualified.topologyRevisionId(), published.revisionId())
                            || !published.members().contains(new Subject(qualified.targetKind(), qualified.targetId()))) {
                        throw invalid();
                    }
                    files.verifyContent(row.getEvidenceFileId(), row.getEvidenceHash(), input.evidenceBytes());
                }
                default -> throw invalid();
            }
            kinds.add(row.getSourceKind());
            expected.append(row.getSequence()).append(':').append(row.getSourceKind()).append(':')
                    .append(row.getSourceRecordId()).append(':').append(row.getSourceRevisionKey()).append(':')
                    .append(row.getEvidenceFileId()).append(':').append(row.getEvidenceHash()).append('\n');
        }
        if (!supplied.isEmpty() || !kinds.containsAll(Set.of("TOPOLOGY_REVISION", "TRUSTED_TELEMETRY"))
                || !Arrays.equals(manifest, expected.toString().getBytes(StandardCharsets.UTF_8))) {
            throw invalid();
        }
        return rows.stream().map(row -> row.getId()).toList();
    }

    private record BoundaryKey(long nodeId, String quantity) { }

    private void requireBoundaries(long scenarioVersionId, String regime, PublishedRevision published) {
        var rows = boundaries.findBySimulationScenarioVersion_IdOrderBySequence(scenarioVersionId);
        if (rows.isEmpty() || !Set.of("STEADY", "TRANSIENT").contains(regime)) {
            throw invalid();
        }
        boolean steady = "STEADY".equals(regime);
        Set<BoundaryKey> keys = new HashSet<>();
        Set<BoundaryKey> repeated = new HashSet<>();
        Map<BoundaryKey, Instant> lastTimes = new HashMap<>();
        for (var boundary : rows) {
            var key = new BoundaryKey(boundary.getTopologyNodeId(), boundary.getQuantityCode());
            if (!published.members().contains(new Subject("TOPOLOGY_NODE", key.nodeId()))) {
                throw invalid();
            }
            switch (key.quantity()) {
                case "PRESSURE" -> {
                    if (!"ABSOLUTE".equals(boundary.getPressureBasis()) || boundary.getValue().signum() <= 0) {
                        throw invalid();
                    }
                }
                case "TEMPERATURE" -> {
                    if (boundary.getValue().signum() <= 0) {
                        throw invalid();
                    }
                }
                case "VOLUMETRIC_FLOW", "MASS_FLOW" -> { }
                default -> throw invalid();
            }
            measurements.resolveUnit(boundary.getMeasurementUnitId(), true).requireQuantity(key.quantity(),
                    boundary.getPressureBasis(), boundary.getVolumeBasis(), boundary.getReferenceTemperatureK(),
                    boundary.getReferencePressurePaAbsolute());
            var time = boundary.getEffectiveAt();
            if (steady) {
                if (time != null || !keys.add(key)) {
                    throw invalid();
                }
            } else {
                if (time == null) {
                    throw invalid();
                }
                var last = lastTimes.put(key, time);
                if (last != null && !time.isAfter(last)) {
                    throw invalid();
                }
                if (!keys.add(key)) {
                    repeated.add(key);
                }
            }
        }
        if (!steady && !repeated.equals(keys)) {
            throw invalid();
        }
    }

    private static IllegalArgumentException invalid() {
        return new IllegalArgumentException("Invalid simulation input evidence");
    }
}
