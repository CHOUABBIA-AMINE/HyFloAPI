/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : AnalyticsRunProvenanceService
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Class
 * @Layer       : Service
 * @Module      : Modules / Intelligence / Analytics
 * @Package     : dz.sh.hyflo.modules.intelligence.analytics.application.service
 *
 * @Description : Resolves exact immutable provenance for a completed Analytics run.
 */

package dz.sh.hyflo.modules.intelligence.analytics.application.service;

import dz.sh.hyflo.modules.intelligence.analytics.infrastructure.persistence.repository.AnalyticsRunRepository;
import java.time.Instant;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AnalyticsRunProvenanceService {
    private static final String INVALID_RUN = "Invalid Analytics run provenance";

    private final AnalyticsRunRepository runs;

    public AnalyticsRunProvenanceService(AnalyticsRunRepository runs) {
        this.runs = runs;
    }

    public record RunProvenance(long runId, long definitionVersionId, long datasetVersionId, Instant endedAt) { }

    /** Resolves the exact run for an already-authorized caller in its transaction. */
    @Transactional(readOnly = true, propagation = Propagation.MANDATORY)
    public RunProvenance requireCompletedRun(long runId, Instant generatedAt) {
        if (runId <= 0 || generatedAt == null) {
            throw new IllegalArgumentException(INVALID_RUN);
        }
        var run = runs.findById(runId).orElseThrow(() -> new IllegalArgumentException(INVALID_RUN));
        if (!"SUCCEEDED".equals(run.getLifecycleState()) || run.getEndedAt() == null
                || run.getEndedAt().isAfter(generatedAt)) {
            throw new IllegalArgumentException(INVALID_RUN);
        }
        return new RunProvenance(run.getId(), run.getAnalyticsDefinitionVersion().getId(),
                run.getAnalyticsDatasetVersion().getId(), run.getEndedAt());
    }
}
