/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : AnalyticsSourceEvidenceService
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Class
 * @Layer       : Service
 * @Module      : Modules / Intelligence / Analytics
 * @Package     : dz.sh.hyflo.modules.intelligence.analytics.application.service
 *
 * @Description : Checks a persisted source against exact Topology evidence.
 */

package dz.sh.hyflo.modules.intelligence.analytics.application.service;

import dz.sh.hyflo.modules.engineering.topology.application.service.TopologyRevisionEvidenceService;
import dz.sh.hyflo.modules.engineering.topology.application.service.TopologyRevisionEvidenceService.PublishedRevision;
import dz.sh.hyflo.modules.engineering.topology.application.service.TopologyRevisionEvidenceService.RevisionRequest;
import dz.sh.hyflo.modules.foundation.identity.application.service.EffectiveAuthorizationService;
import dz.sh.hyflo.modules.intelligence.analytics.infrastructure.persistence.repository.AnalyticsDatasetSourceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true, propagation = Propagation.MANDATORY)
public class AnalyticsSourceEvidenceService {
    private final AnalyticsDatasetSourceRepository sources;
    private final EffectiveAuthorizationService authorization;
    private final TopologyRevisionEvidenceService topology;

    public AnalyticsSourceEvidenceService(AnalyticsDatasetSourceRepository sources,
            EffectiveAuthorizationService authorization, TopologyRevisionEvidenceService topology) {
        this.sources = sources;
        this.authorization = authorization;
        this.topology = topology;
    }

    public PublishedRevision requireTopologySource(long sourceId, RevisionRequest request) {
        authorization.requireCompanyPermission(request.principal(), request.companyId(), request.permission());
        var source = sources.findById(sourceId).orElseThrow(AnalyticsSourceEvidenceService::invalid);
        if (source.getAnalyticsDatasetVersion().getAnalyticsDataset().getOwnerOrganizationUnitId() != request.companyId()) {
            throw invalid();
        }
        var revision = topology.requirePublished(request);
        if (!revision.matches(source.getSourceKind(), source.getSourceRecordId(), source.getSourceRevisionKey(),
                source.getEvidenceFileId(), source.getEvidenceHash())) {
            throw invalid();
        }
        return revision;
    }

    private static IllegalArgumentException invalid() {
        return new IllegalArgumentException("Invalid topology source evidence");
    }
}
