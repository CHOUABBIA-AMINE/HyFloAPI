/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : ForecastSeriesRegistrationService
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Class
 * @Layer       : Service
 * @Module      : Modules / Operation / Planning
 * @Package     : dz.sh.hyflo.modules.operation.planning.application.service
 *
 * @Description : Validates owner references before persisting a forecast series.
 */

package dz.sh.hyflo.modules.operation.planning.application.service;

import dz.sh.hyflo.modules.engineering.assets.application.service.AssetTargetReferenceService;
import dz.sh.hyflo.modules.engineering.topology.application.service.TopologyTargetReferenceService;
import dz.sh.hyflo.modules.engineering.topology.contract.EngineeringTargetKind;
import dz.sh.hyflo.modules.intelligence.analytics.application.service.AnalyticsRunProvenanceService;
import dz.sh.hyflo.modules.operation.planning.domain.model.ForecastSeries;
import dz.sh.hyflo.modules.operation.planning.infrastructure.persistence.repository.ForecastSeriesRepository;
import java.util.Objects;
import org.springframework.stereotype.Service;
import org.springframework.transaction.IllegalTransactionStateException;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronizationManager;

@Service
public class ForecastSeriesRegistrationService {
    private final ForecastSeriesRepository forecasts;
    private final TopologyTargetReferenceService topologyTargets;
    private final AssetTargetReferenceService assetTargets;
    private final AnalyticsRunProvenanceService analyticsRuns;

    public ForecastSeriesRegistrationService(ForecastSeriesRepository forecasts,
            TopologyTargetReferenceService topologyTargets, AssetTargetReferenceService assetTargets,
            AnalyticsRunProvenanceService analyticsRuns) {
        this.forecasts = forecasts;
        this.topologyTargets = topologyTargets;
        this.assetTargets = assetTargets;
        this.analyticsRuns = analyticsRuns;
    }

    /** Registers a new series for an already-authorized caller inside its write transaction. */
    @Transactional(propagation = Propagation.MANDATORY)
    public ForecastSeries register(ForecastSeries series) {
        if (TransactionSynchronizationManager.isCurrentTransactionReadOnly()) {
            throw new IllegalTransactionStateException("Forecast registration requires a write transaction");
        }
        Objects.requireNonNull(series, "Forecast series is required");
        if (series.getId() != null) {
            throw new IllegalArgumentException("Forecast series must be new");
        }
        String kind = series.getTargetTypeCode();
        if (EngineeringTargetKind.isTopology(kind)) {
            topologyTargets.requireExistingTarget(kind, series.getTargetId());
        } else if (EngineeringTargetKind.supports(kind)) {
            assetTargets.requireExistingTarget(kind, series.getTargetId());
        }
        if (series.getAnalyticsRunId() != null) {
            analyticsRuns.requireCompletedRun(series.getAnalyticsRunId(), series.getGeneratedAt());
        }
        return forecasts.save(series);
    }
}
