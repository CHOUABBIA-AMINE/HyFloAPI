/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : HistoricalDocumentEvidenceService
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Class
 * @Layer       : Service
 * @Module      : Modules / Operation / Documents
 * @Package     : dz.sh.hyflo.modules.operation.documents.application.service
 *
 * @Description : Verifies retained versions of historical segment and incident evidence.
 */

package dz.sh.hyflo.modules.operation.documents.application.service;

import dz.sh.hyflo.modules.engineering.topology.application.service.TopologyRevisionEvidenceService;
import dz.sh.hyflo.modules.engineering.topology.application.service.TopologyRevisionEvidenceService.RevisionRequest;
import dz.sh.hyflo.modules.engineering.topology.application.service.TopologyRevisionEvidenceService.Subject;
import dz.sh.hyflo.modules.foundation.identity.application.service.EffectiveAuthorizationService;
import dz.sh.hyflo.modules.foundation.identity.application.service.SessionAuthenticationService.CurrentIdentity;
import dz.sh.hyflo.modules.foundation.infra.application.service.FileService;
import dz.sh.hyflo.modules.operation.documents.infrastructure.persistence.repository.DocumentVersionRepository;
import java.math.BigDecimal;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonFactory;
import tools.jackson.core.StreamReadFeature;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

@Service
@Transactional(readOnly = true, propagation = Propagation.MANDATORY)
public class HistoricalDocumentEvidenceService {
    private static final JsonMapper JSON = JsonMapper.builder(JsonFactory.builder()
            .enable(StreamReadFeature.STRICT_DUPLICATE_DETECTION).build())
            .enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS).build();
    private static final Set<String> COMMON = Set.of("schemaVersion", "kind", "targetId", "rawValue", "sourceCitation", "observedAt");
    private static final Set<String> SEGMENT = Set.of("sourceField", "meaning", "topologyRevisionId", "sourceScale", "methodCitation");
    private static final Set<String> IMPACT = Set.of("assessedAt", "affectedTargetTypeCode", "affectedTargetId",
            "topologyRevisionId", "uncertainty", "decimalValue", "metricId", "unitId", "pressureBasis", "volumeBasis",
            "referenceTemperatureK", "referencePressurePaAbsolute");

    private final EffectiveAuthorizationService authorization;
    private final DocumentVersionRepository versions;
    private final FileService files;
    private final TopologyRevisionEvidenceService topology;

    public HistoricalDocumentEvidenceService(EffectiveAuthorizationService authorization, DocumentVersionRepository versions,
            FileService files, TopologyRevisionEvidenceService topology) {
        this.authorization = authorization;
        this.versions = versions;
        this.files = files;
        this.topology = topology;
    }

    public record SegmentIndicatorRequest(CurrentIdentity principal, long companyId, String permission,
            long versionId, int versionNumber, long segmentId, byte[] bytes, RevisionRequest topology) {
        public SegmentIndicatorRequest { bytes = bytes == null ? null : bytes.clone(); }
        @Override public byte[] bytes() { return bytes == null ? null : bytes.clone(); }
    }

    public record ImpactDocumentRequest(CurrentIdentity principal, long companyId, String permission,
            long versionId, int versionNumber, long incidentId, byte[] bytes) {
        public ImpactDocumentRequest { bytes = bytes == null ? null : bytes.clone(); }
        @Override public byte[] bytes() { return bytes == null ? null : bytes.clone(); }
    }

    public record Source(long versionId, int versionNumber, long fileId, String sha256, String ownerModule,
            String rawValue, String sourceCitation, Instant observedAt) { }

    public record SegmentIndicator(Source source, long segmentId, long topologyRevisionId, String sourceField,
            String meaning, String sourceScale, String methodCitation) { }

    public record ImpactDocument(Source source, Instant assessedAt, String affectedTargetTypeCode,
            Long affectedTargetId, Long topologyRevisionId, String uncertainty, BigDecimal decimalValue, Long metricId,
            Long unitId, String pressureBasis, String volumeBasis, BigDecimal referenceTemperatureK,
            BigDecimal referencePressurePaAbsolute) { }

    public SegmentIndicator requireSegmentIndicator(SegmentIndicatorRequest request) {
        authorization.requireCompanyPermission(request.principal(), request.companyId(), request.permission());
        var pin = request.topology();
        if (pin == null || !request.principal().equals(pin.principal()) || pin.companyId() != request.companyId()
                || !request.permission().equals(pin.permission())) {
            throw invalid();
        }
        var evidence = document(request.versionId(), request.versionNumber(), request.companyId(), request.segmentId(),
                "PIPELINE_SEGMENT", "SEGMENT_INDICATOR", request.bytes(), SEGMENT);
        var payload = evidence.payload();
        String field = string(payload, "sourceField", true);
        String meaning = string(payload, "meaning", true);
        String owner = switch (field) {
            case "ENVIRONMENTAL_SENSITIVITY" -> "ENVIRONMENTAL_EXPOSURE".equals(meaning) ? "hse" : null;
            case "CORROSION_INDEX" -> "OBSERVED_CORROSION".equals(meaning) ? "integrity" : null;
            case "CRITICALITY" -> "METHOD_DERIVED_CRITICALITY".equals(meaning) ? "risk" : null;
            default -> throw invalid();
        };
        boolean unresolved = "UNRESOLVED".equals(meaning);
        String scale = string(payload, "sourceScale", false);
        String method = string(payload, "methodCitation", false);
        if (unresolved ? !"topology".equals(evidence.source().ownerModule())
                : !evidence.source().ownerModule().equals(owner) || scale == null
                || evidence.source().observedAt() == null || ("risk".equals(owner) && method == null)) {
            throw invalid();
        }
        Long revisionId = integer(payload, "topologyRevisionId");
        var published = topology.requirePublished(pin);
        if (revisionId == null || revisionId != published.revisionId()
                || !published.members().contains(new Subject("PIPELINE_SEGMENT", request.segmentId()))) {
            throw invalid();
        }
        return new SegmentIndicator(evidence.source(), request.segmentId(), revisionId, field, meaning, scale, method);
    }

    public ImpactDocument requireIncidentImpact(ImpactDocumentRequest request) {
        authorization.requireCompanyPermission(request.principal(), request.companyId(), request.permission());
        var evidence = document(request.versionId(), request.versionNumber(), request.companyId(), request.incidentId(),
                "INCIDENT", "INCIDENT_IMPACT", request.bytes(), IMPACT);
        if (!"incident".equals(evidence.source().ownerModule())) {
            throw invalid();
        }
        var p = evidence.payload();
        var type = string(p, "affectedTargetTypeCode", false);
        var id = integer(p, "affectedTargetId");
        var revision = integer(p, "topologyRevisionId");
        if ((type == null) != (id == null) || (id == null) != (revision == null)) {
            throw invalid();
        }
        return new ImpactDocument(evidence.source(), instant(p, "assessedAt", true), type, id, revision,
                string(p, "uncertainty", false), decimal(p, "decimalValue"), integer(p, "metricId"), integer(p, "unitId"),
                string(p, "pressureBasis", false), string(p, "volumeBasis", false),
                decimal(p, "referenceTemperatureK"), decimal(p, "referencePressurePaAbsolute"));
    }

    private record DocumentEvidence(Source source, JsonNode payload) { }

    private DocumentEvidence document(long versionId, int number, long companyId, long targetId, String targetKind,
            String payloadKind, byte[] bytes, Set<String> fields) {
        var version = versions.findById(versionId).orElseThrow(HistoricalDocumentEvidenceService::invalid);
        var document = version.getDocument();
        if (number <= 0 || version.getVersionNumber() != number || document.getOwnerOrganizationUnitId() != companyId
                || document.getOwnerTargetId() != targetId || !targetKind.equals(document.getOwnerTargetTypeCode())) {
            throw invalid();
        }
        var file = files.verifyContent(version.getFileId(), version.getContentHash(), bytes);
        JsonNode payload;
        try {
            payload = JSON.readTree(StandardCharsets.UTF_8.newDecoder().decode(ByteBuffer.wrap(bytes)).toString());
        } catch (CharacterCodingException | JacksonException failure) {
            throw invalid();
        }
        if (!payload.isObject() || !Long.valueOf(1).equals(integer(payload, "schemaVersion"))
                || !payloadKind.equals(string(payload, "kind", true))
                || !Long.valueOf(targetId).equals(integer(payload, "targetId"))
                || payload.properties().stream().anyMatch(e -> !COMMON.contains(e.getKey()) && !fields.contains(e.getKey()))) {
            throw invalid();
        }
        var source = new Source(versionId, number, file.fileId(), file.sha256(), document.getOwnerModule(),
                string(payload, "rawValue", true), string(payload, "sourceCitation", true), instant(payload, "observedAt", false));
        return new DocumentEvidence(source, payload);
    }

    private static String string(JsonNode node, String field, boolean required) {
        var value = node.get(field);
        if (value == null && !required) {
            return null;
        }
        if (value == null || !value.isString() || value.stringValue().isBlank()) {
            throw invalid();
        }
        return value.stringValue();
    }

    private static Long integer(JsonNode node, String field) {
        var value = node.get(field);
        if (value == null) {
            return null;
        }
        if (!value.isIntegralNumber() || !value.canConvertToLong() || value.longValue() <= 0) {
            throw invalid();
        }
        return value.longValue();
    }

    private static Instant instant(JsonNode node, String field, boolean required) {
        var value = string(node, field, required);
        try {
            return value == null ? null : Instant.parse(value);
        } catch (DateTimeParseException failure) {
            throw invalid();
        }
    }

    private static BigDecimal decimal(JsonNode node, String field) {
        var value = string(node, field, false);
        if (value == null) {
            return null;
        }
        if (!value.matches("-?[0-9]+(?:\\.[0-9]+)?")) {
            throw invalid();
        }
        return new BigDecimal(value);
    }

    private static IllegalArgumentException invalid() {
        return new IllegalArgumentException("Invalid historical document evidence");
    }
}
