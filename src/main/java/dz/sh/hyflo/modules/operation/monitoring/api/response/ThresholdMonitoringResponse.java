/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : ThresholdMonitoringResponse
 * @CreatedOn   : 12-20-2026
 * @UpdatedOn   : 12-20-2026
 *
 * @Type        : Class
 * @Layer       : Response
 * @Module      : Modules / Operation / Monitoring
 * @Package     : dz.sh.hyflo.modules.operation.monitoring.api.response
 *
 * @Description : Explicit lossless monitoring HTTP projections.
 */

package dz.sh.hyflo.modules.operation.monitoring.api.response;

import dz.sh.hyflo.modules.operation.monitoring.application.service.ThresholdMonitoringService;
import java.time.Instant;
import java.util.List;

public final class ThresholdMonitoringResponse {
    private ThresholdMonitoringResponse() {}
    public record Rule(String id,String companyId,String pipelineSystemId,String code,String label,boolean active,
            String pointId,String bindingId,String metricId) {}
    public record Threshold(String id,String ruleId,String companyId,String pipelineSystemId,int revisionNumber,
            String unitId,String lowValue,String highValue,String tolerance,String pressureBasis,String severityId,
            String severityCode,Instant validFrom,Instant validTo) {}
    public record ConfiguredRule(Rule rule,Threshold threshold) {}
    public record CatalogItem(String id,String code,String label) {}
    public record Evaluation(String id,String companyId,String pipelineSystemId,String ruleId,String thresholdId,
            int revisionNumber,String rawReadingId,String trustedReadingId,String assessmentId,Instant observedAt,
            Instant evaluatedAt,String numericValue,String unitId,String pressureBasis,String outcomeCode,
            String candidateId,String alarmId,String raisedEventId,Instant raisedAt) {}
    public record RulePage(List<Rule> items,String nextAfterId) {}
    public record ThresholdPage(List<Threshold> items,String nextAfterId) {}
    public record CatalogPage(List<CatalogItem> items,String nextAfterId) {}

    public static Rule rule(ThresholdMonitoringService.RuleView v) {
        return new Rule(v.id(),v.companyId(),v.pipelineSystemId(),v.code(),v.label(),v.active(),v.pointId(),v.bindingId(),v.metricId());
    }
    public static Threshold threshold(ThresholdMonitoringService.ThresholdView v) {
        return new Threshold(v.id(),v.ruleId(),v.companyId(),v.pipelineSystemId(),v.revisionNumber(),v.unitId(),
                v.lowValue(),v.highValue(),v.tolerance(),v.pressureBasis(),v.severityId(),v.severityCode(),v.validFrom(),v.validTo());
    }
    public static ConfiguredRule configured(ThresholdMonitoringService.ConfiguredRule v) {
        return new ConfiguredRule(rule(v.rule()),threshold(v.threshold()));
    }
    public static CatalogItem catalog(ThresholdMonitoringService.CatalogView v) {
        return new CatalogItem(v.id(),v.code(),v.label());
    }
    public static Evaluation evaluation(ThresholdMonitoringService.EvaluationView v) {
        return new Evaluation(v.id(),v.companyId(),v.pipelineSystemId(),v.ruleId(),v.thresholdId(),v.revisionNumber(),v.rawReadingId(),
                v.trustedReadingId(),v.assessmentId(),v.observedAt(),v.evaluatedAt(),v.numericValue(),v.unitId(),v.pressureBasis(),
                v.outcomeCode(),v.candidateId(),v.alarmId(),v.raisedEventId(),v.raisedAt());
    }
    public static RulePage rulePage(ThresholdMonitoringService.Page<ThresholdMonitoringService.RuleView> v) {
        return new RulePage(v.items().stream().map(ThresholdMonitoringResponse::rule).toList(),v.nextAfterId());
    }
    public static ThresholdPage thresholdPage(ThresholdMonitoringService.Page<ThresholdMonitoringService.ThresholdView> v) {
        return new ThresholdPage(v.items().stream().map(ThresholdMonitoringResponse::threshold).toList(),v.nextAfterId());
    }
    public static CatalogPage catalogPage(ThresholdMonitoringService.Page<ThresholdMonitoringService.CatalogView> v) {
        return new CatalogPage(v.items().stream().map(ThresholdMonitoringResponse::catalog).toList(),v.nextAfterId());
    }
}
