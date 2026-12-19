/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : TelemetryObservationResponse
 * @CreatedOn   : 12-19-2026
 * @UpdatedOn   : 12-19-2026
 *
 * @Type        : Class
 * @Layer       : Response
 * @Module      : Modules / Operation / Telemetry
 * @Package     : dz.sh.hyflo.modules.operation.telemetry.api.response
 *
 * @Description : Explicit lossless telemetry projections.
 */

package dz.sh.hyflo.modules.operation.telemetry.api.response;

import dz.sh.hyflo.modules.operation.telemetry.application.service.ManualTelemetryService;
import java.time.Instant;
import java.util.List;

public final class TelemetryObservationResponse {
    private TelemetryObservationResponse() {}
    public record CatalogItem(String id, String code, String label, boolean active) {}
    public record Point(String pointId, String bindingId, String companyId, String pipelineSystemId,
            String code, String label, boolean active, Instant effectiveFrom, Instant effectiveTo,
            CatalogItem source, CatalogItem metric, CatalogItem unit, String sourceKind) {}
    public record Assessment(String id, Instant assessedAt, String assessedByActorId,
            String validationStatusId, String validationStatusCode, String qualityFlagId, String qualityFlagCode, String reason) {}
    public record Observation(String id, String companyId, String pipelineSystemId, String pointId,
            String bindingId, String sourceId, String sourceKind, String sourceCode, String metricId, String unitId,
            Instant sourceTimestamp, Instant recordedAt, Instant receivedAt, String numericValue, String pressureBasis,
            String volumeBasis, String referenceTemperatureK, String referencePressureBarAbsolute,
            String notes, String recordedByActorId, Assessment assessment, String trustedReadingId,
            String qualificationState) {}
    public record CatalogPage(List<CatalogItem> items, String nextAfterId) {}
    public record PointPage(List<Point> items, String nextAfterId) {}
    public record ObservationPage(List<Observation> items, String nextAfterId) {}

    public static CatalogItem catalog(ManualTelemetryService.CatalogItem item) {
        return new CatalogItem(item.id(), item.code(), item.label(), item.active());
    }
    public static Point point(ManualTelemetryService.PointView value) {
        return new Point(value.pointId(), value.bindingId(), value.companyId(), value.pipelineSystemId(), value.code(),
                value.label(), value.active(), value.effectiveFrom(), value.effectiveTo(), catalog(value.source()),
                catalog(value.metric()), catalog(value.unit()), value.sourceKind());
    }
    private static Assessment assessment(ManualTelemetryService.AssessmentView a) {
        return a == null ? null : new Assessment(a.id(), a.assessedAt(), a.assessedByActorId(), a.validationStatusId(),
                a.validationStatusCode(), a.qualityFlagId(), a.qualityFlagCode(), a.reason());
    }
    public static Observation observation(ManualTelemetryService.ObservationView v) {
        return new Observation(v.id(), v.companyId(), v.pipelineSystemId(), v.pointId(), v.bindingId(), v.sourceId(),
                v.sourceKind(), v.sourceCode(), v.metricId(), v.unitId(), v.sourceTimestamp(), v.recordedAt(), v.receivedAt(),
                v.numericValue(), v.pressureBasis(), v.volumeBasis(), v.referenceTemperatureK(), v.referencePressureBarAbsolute(),
                v.notes(), v.recordedByActorId(), assessment(v.assessment()), v.trustedReadingId(), v.qualificationState());
    }
    public static CatalogPage catalogPage(ManualTelemetryService.Page<ManualTelemetryService.CatalogItem> p) {
        return new CatalogPage(p.items().stream().map(TelemetryObservationResponse::catalog).toList(), p.nextAfterId());
    }
    public static PointPage pointPage(ManualTelemetryService.Page<ManualTelemetryService.PointView> p) {
        return new PointPage(p.items().stream().map(TelemetryObservationResponse::point).toList(), p.nextAfterId());
    }
    public static ObservationPage observationPage(ManualTelemetryService.Page<ManualTelemetryService.ObservationView> p) {
        return new ObservationPage(p.items().stream().map(TelemetryObservationResponse::observation).toList(), p.nextAfterId());
    }
}
