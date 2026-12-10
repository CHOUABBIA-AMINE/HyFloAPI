/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : TopologyRevisionEvidenceService
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Class
 * @Layer       : Service
 * @Module      : Modules / Engineering / Topology
 * @Package     : dz.sh.hyflo.modules.engineering.topology.application.service
 *
 * @Description : Verifies an exact published topology revision.
 */

package dz.sh.hyflo.modules.engineering.topology.application.service;

import dz.sh.hyflo.modules.engineering.topology.contract.EngineeringTargetKind;
import dz.sh.hyflo.modules.engineering.topology.infrastructure.persistence.repository.TopologyRevisionRepository;
import dz.sh.hyflo.modules.foundation.identity.application.service.EffectiveAuthorizationService;
import dz.sh.hyflo.modules.foundation.identity.application.service.SessionAuthenticationService.CurrentIdentity;
import dz.sh.hyflo.modules.foundation.infra.application.service.FileService;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true, propagation = Propagation.MANDATORY)
public class TopologyRevisionEvidenceService {
    private final TopologyRevisionRepository revisions;
    private final EffectiveAuthorizationService authorization;
    private final FileService files;

    public TopologyRevisionEvidenceService(TopologyRevisionRepository revisions,
            EffectiveAuthorizationService authorization, FileService files) {
        this.revisions = revisions;
        this.authorization = authorization;
        this.files = files;
    }

    public record Subject(String kind, long id) { }

    public record RevisionRequest(CurrentIdentity principal, long companyId, String permission, long systemId,
            long revisionId, int revisionNumber, byte[] snapshot, Set<Subject> subjects) {
        public RevisionRequest {
            snapshot = snapshot == null ? null : snapshot.clone();
            subjects = Set.copyOf(subjects);
        }

        @Override
        public byte[] snapshot() {
            return snapshot == null ? null : snapshot.clone();
        }
    }

    public record PublishedRevision(long revisionId, int revisionNumber, long systemId, long fileId,
            String sha256, Set<Subject> members) {
        public PublishedRevision {
            members = Set.copyOf(members);
        }

        public boolean matches(String kind, Long sourceId, String revisionKey, Long evidenceFileId, String hash) {
            return "TOPOLOGY_REVISION".equals(kind) && Objects.equals(sourceId, revisionId)
                    && Integer.toString(revisionNumber).equals(revisionKey)
                    && Objects.equals(evidenceFileId, fileId) && sha256.equals(hash);
        }
    }

    public PublishedRevision requirePublished(RevisionRequest request) {
        authorization.requireCompanyPermission(request.principal(), request.companyId(), request.permission());
        var revision = revisions.findById(request.revisionId()).orElseThrow(TopologyRevisionEvidenceService::invalid);
        var system = revision.getPipelineSystem();
        if (revision.getPublishedAt() == null || revision.getSnapshotFileId() == null
                || revision.getRevisionNumber() != request.revisionNumber()
                || system.getId() != request.systemId() || system.getOwnerOrganizationUnitId() != request.companyId()) {
            throw invalid();
        }
        byte[] snapshot = request.snapshot();
        var verified = files.verifyContent(revision.getSnapshotFileId(), revision.getContentHash(), snapshot);
        Set<Subject> members = readMembers(snapshot, system.getId());
        if (!members.contains(new Subject("PIPELINE_SYSTEM", system.getId()))
                || !members.containsAll(request.subjects())) {
            throw invalid();
        }
        return new PublishedRevision(revision.getId(), revision.getRevisionNumber(), system.getId(),
                verified.fileId(), verified.sha256(), members);
    }

    public enum RecordedRevision { ADMITTED, OUTSIDE_SCOPE, INVALID }

    public RecordedRevision recordedAlarmRevision(NetworkReadService.AssetAdmission admission, Long revisionId,
            Instant raisedAt) {
        if (revisionId == null || revisionId <= 0) return RecordedRevision.INVALID;
        var revision = revisions.findById(revisionId).orElse(null);
        if (revision == null) return RecordedRevision.INVALID;
        var system = revision.getPipelineSystem();
        if (!admission.systems().contains(system.getId())
                || !admission.owners().contains(system.getOwnerOrganizationUnitId())) {
            return RecordedRevision.OUTSIDE_SCOPE;
        }
        if (raisedAt == null || revision.getPublishedAt() == null || revision.getPublishedAt().isAfter(raisedAt)
                || revision.getSnapshotFileId() == null || revision.getSnapshotFileId() <= 0
                || revision.getRevisionNumber() <= 0 || revision.getPublishedByActorId() == null
                || revision.getPublishedByActorId() <= 0 || revision.getWorkflowInstanceId() == null
                || revision.getWorkflowInstanceId() <= 0 || revision.getContentHash() == null
                || !revision.getContentHash().matches("[0-9a-f]{64}")) {
            return RecordedRevision.INVALID;
        }
        return RecordedRevision.ADMITTED;
    }

    private static Set<Subject> readMembers(byte[] bytes, long systemId) {
        String text;
        try {
            text = StandardCharsets.UTF_8.newDecoder().decode(ByteBuffer.wrap(bytes)).toString();
        } catch (CharacterCodingException failure) {
            throw invalid();
        }
        String content = text.endsWith("\n") ? text.substring(0, text.length() - 1) : text;
        Set<Subject> members = new HashSet<>();
        for (String line : content.split("\n", -1)) {
            var entry = line.split(":", -1);
            if (entry.length != 2 || !EngineeringTargetKind.isTopology(entry[0]) || !entry[1].matches("[1-9][0-9]*")) {
                throw invalid();
            }
            long id;
            try {
                id = Long.parseLong(entry[1]);
            } catch (NumberFormatException failure) {
                throw invalid();
            }
            if (("PIPELINE_SYSTEM".equals(entry[0]) && id != systemId) || !members.add(new Subject(entry[0], id))) {
                throw invalid();
            }
        }
        return members;
    }

    private static IllegalArgumentException invalid() {
        return new IllegalArgumentException("Invalid published topology evidence");
    }
}
