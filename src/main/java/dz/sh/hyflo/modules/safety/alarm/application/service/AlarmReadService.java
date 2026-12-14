/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : AlarmReadService
 * @CreatedOn   : 12-10-2026
 * @UpdatedOn   : 12-10-2026
 *
 * @Type        : Class
 * @Layer       : Service
 * @Module      : Modules / Engineering / Topology
 * @Package     : dz.sh.hyflo.modules.safety.alarm.application.service
 *
 * @Description : Reads recorded alarms for one admitted workspace asset.
 */

package dz.sh.hyflo.modules.safety.alarm.application.service;

import dz.sh.hyflo.modules.foundation.organization.application.service.OrganizationUnitScopeService.AlarmDependencies;
import dz.sh.hyflo.modules.engineering.topology.application.service.NetworkReadService;
import dz.sh.hyflo.modules.engineering.topology.application.service.NetworkReadService.AssetAdmission;
import dz.sh.hyflo.modules.engineering.topology.application.service.TopologyRevisionEvidenceService;
import dz.sh.hyflo.modules.foundation.identity.application.service.CapabilityManifest;
import dz.sh.hyflo.modules.foundation.identity.application.service.EffectiveAuthorizationService;
import dz.sh.hyflo.modules.foundation.identity.application.service.SessionAuthenticationService.CurrentIdentity;
import dz.sh.hyflo.modules.safety.alarm.domain.model.Alarm;
import dz.sh.hyflo.modules.safety.alarm.domain.model.AlarmClassification;
import dz.sh.hyflo.modules.safety.alarm.domain.model.AlarmLifecycleEvent;
import dz.sh.hyflo.modules.safety.alarm.infrastructure.persistence.repository.AlarmLifecycleEventRepository;
import dz.sh.hyflo.modules.safety.alarm.infrastructure.persistence.repository.AlarmRepository;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Set;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
public class AlarmReadService implements AlarmDependencies {
    private static final int PAGE_SIZE = 50;
    private static final int MAX_BATCHES = 20;
    private static final Set<String> LIFECYCLE_KINDS = Set.of("RAISED", "ACKNOWLEDGED", "CLEARED", "CLOSED");
    private static final PageRequest BATCH = PageRequest.ofSize(PAGE_SIZE + 1);

    private final NetworkReadService network;
    private final EffectiveAuthorizationService authorization;
    private final TopologyRevisionEvidenceService revisions;
    private final AlarmRepository alarms;
    private final AlarmLifecycleEventRepository lifecycle;

    public AlarmReadService(NetworkReadService network, EffectiveAuthorizationService authorization,
            TopologyRevisionEvidenceService revisions, AlarmRepository alarms, AlarmLifecycleEventRepository lifecycle) {
        this.network = network;
        this.authorization = authorization;
        this.revisions = revisions;
        this.alarms = alarms;
        this.lifecycle = lifecycle;
    }

    public AssetAlarmPage pipeline(CurrentIdentity principal, String pipelineId, String language, String afterId) {
        return read(principal, network.admitWorkspacePipeline(principal, pipelineId), "PIPELINE", language, afterId);
    }

    public AssetAlarmPage facility(CurrentIdentity principal, String assetId, String language, String afterId) {
        return read(principal, network.admitWorkspaceFacility(principal, assetId), "FACILITY", language, afterId);
    }

    private AssetAlarmPage read(CurrentIdentity principal, AssetAdmission asset, String subjectType, String language,
            String afterId) {
        authorization.requireCompanyPermission(principal, asset.companyId(), CapabilityManifest.ALARM_READ);
        String locale = language == null ? "en" : language;
        if (!Set.of("en", "fr", "ar").contains(locale)) throw new IllegalArgumentException("Invalid alarm language");
        long after = cursor(afterId);
        List<Alarm> admitted = new ArrayList<>(PAGE_SIZE + 1);
        for (int batch = 0; batch < MAX_BATCHES; batch++) {
            var rows = alarms.findRecordedSubjectPage(subjectType, asset.id(), asset.owners(), after, BATCH);
            for (var row : rows) {
                after = row.getId();
                if (!subjectType.equals(row.getSubjectTypeCode())) continue;
                switch (revisions.recordedAlarmRevision(asset, row.getTopologyRevisionId(), row.getRaisedAt())) {
                    case OUTSIDE_SCOPE -> { continue; }
                    case INVALID -> throw unavailable();
                    case ADMITTED -> admitted.add(row);
                }
                if (admitted.size() > PAGE_SIZE) return page(subjectType, asset.id(), admitted, locale);
            }
            if (rows.size() < BATCH.getPageSize()) return page(subjectType, asset.id(), admitted, locale);
        }
        throw unavailable();
    }

    private AssetAlarmPage page(String subjectType, long subjectId, List<Alarm> admitted, String language) {
        String next = admitted.size() > PAGE_SIZE ? admitted.get(PAGE_SIZE - 1).getId().toString() : null;
        var visible = admitted.subList(0, Math.min(admitted.size(), PAGE_SIZE));
        var latest = new HashMap<Long, AlarmLifecycleEvent>();
        if (!visible.isEmpty()) {
            for (var event : lifecycle.findLatestForAlarms(visible.stream().map(Alarm::getId).toList())) {
                if (latest.put(event.getAlarm().getId(), event) != null) throw unavailable();
            }
        }
        return new AssetAlarmPage(subjectType, Long.toString(subjectId), visible.stream()
                .map(alarm -> item(alarm, latest.get(alarm.getId()), language)).toList(), next);
    }

    private static Item item(Alarm alarm, AlarmLifecycleEvent event, String language) {
        if (alarm.getFirstDetectedAt() == null || alarm.getFirstDetectedAt().isAfter(alarm.getRaisedAt())) throw unavailable();
        CatalogValue status = null;
        if (event != null) {
            String kind = event.getEventKind();
            Long actor = event.getActorId();
            if (event.getSequence() <= 0 || event.getOccurredAt() == null || event.getOccurredAt().isBefore(alarm.getRaisedAt())
                    || kind == null || !LIFECYCLE_KINDS.contains(kind)
                    || (actor == null ? !"RAISED".equals(kind) : actor <= 0)) {
                throw unavailable();
            }
            status = catalog(event.getResultingStatusAlarmClassification(), "STATUS", language);
        }
        return new Item(alarm.getId().toString(), alarm.getAlarmNumber(), alarm.getTitle(), alarm.getRaisedAt(),
                alarm.getFirstDetectedAt(), catalog(alarm.getTypeAlarmClassification(), "TYPE", language),
                catalog(alarm.getSeverityAlarmClassification(), "SEVERITY", language), status,
                alarm.getTopologyRevisionId().toString(), "RECORDED_SUBJECT");
    }

    private static CatalogValue catalog(AlarmClassification classification, String scope, String language) {
        if (classification == null || !scope.equals(classification.getScopeCode())
                || classification.getCode() == null || classification.getCode().isBlank()) throw unavailable();
        String en = classification.getNameEn();
        String fr = classification.getNameFr();
        String ar = classification.getNameAr();
        String requested = switch (language) { case "fr" -> fr; case "ar" -> ar; default -> en; };
        for (var label : new String[] {requested, en, fr, ar}) {
            if (label != null && !label.isBlank()) return new CatalogValue(classification.getCode(), label);
        }
        return new CatalogValue(classification.getCode(), classification.getCode());
    }

    private static long cursor(String value) {
        if (value == null) return 0;
        if (!value.matches("[1-9][0-9]{0,18}")) throw new IllegalArgumentException("Invalid alarm cursor");
        return Long.parseLong(value);
    }

    private static IllegalStateException unavailable() {
        return new IllegalStateException("Recorded alarm evidence unavailable");
    }

    public record CatalogValue(String code, String label) {}
    public record Item(String alarmId, String alarmNumber, String title, Instant raisedAt, Instant firstDetectedAt,
            CatalogValue type, CatalogValue severity, CatalogValue status, String topologyRevisionId, String provenance) {}
    public record AssetAlarmPage(String subjectTypeCode, String subjectId, List<Item> items, String nextAfterId) {}

    @Override
    @Transactional(propagation = org.springframework.transaction.annotation.Propagation.MANDATORY, readOnly = true)
    public boolean referencesUnit(long unitId) {
        return alarms.existsByOwnerOrganizationUnitId(unitId);
    }
}
