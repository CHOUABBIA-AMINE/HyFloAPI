/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : ReportInputEvidenceService
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Class
 * @Layer       : Service
 * @Module      : Modules / Operation / Reporting
 * @Package     : dz.sh.hyflo.modules.operation.reporting.application.service
 *
 * @Description : Checks a persisted source against exact Topology evidence.
 */

package dz.sh.hyflo.modules.operation.reporting.application.service;

import dz.sh.hyflo.modules.engineering.topology.application.service.TopologyRevisionEvidenceService;
import dz.sh.hyflo.modules.engineering.topology.application.service.TopologyRevisionEvidenceService.PublishedRevision;
import dz.sh.hyflo.modules.engineering.topology.application.service.TopologyRevisionEvidenceService.RevisionRequest;
import dz.sh.hyflo.modules.foundation.identity.application.service.EffectiveAuthorizationService;
import dz.sh.hyflo.modules.operation.reporting.infrastructure.persistence.repository.ReportInputSnapshotRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true, propagation = Propagation.MANDATORY)
public class ReportInputEvidenceService {
    private final ReportInputSnapshotRepository sources;
    private final EffectiveAuthorizationService authorization;
    private final TopologyRevisionEvidenceService topology;

    public ReportInputEvidenceService(ReportInputSnapshotRepository sources,
            EffectiveAuthorizationService authorization, TopologyRevisionEvidenceService topology) {
        this.sources = sources;
        this.authorization = authorization;
        this.topology = topology;
    }

    public PublishedRevision requireTopologySource(long sourceId, RevisionRequest request) {
        authorization.requireCompanyPermission(request.principal(), request.companyId(), request.permission());
        var source = sources.findById(sourceId).orElseThrow(ReportInputEvidenceService::invalid);
        if (source.getReportRun().getReportRequest().getOrganizationUnitId() != request.companyId() || !"topology".equals(source.getSourceModule())) {
            throw invalid();
        }
        var revision = topology.requirePublished(request);
        if (!revision.matches(source.getSourceTypeCode(), source.getSourceId(), source.getSourceRevision(),
                source.getEvidenceFileId(), source.getContentHash())) {
            throw invalid();
        }
        return revision;
    }

    private static IllegalArgumentException invalid() {
        return new IllegalArgumentException("Invalid topology source evidence");
    }
}
