/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : AlarmReadResponse
 * @CreatedOn   : 12-10-2026
 * @UpdatedOn   : 12-10-2026
 *
 * @Type        : Class
 * @Layer       : API Response
 * @Module      : Modules / Engineering / Topology
 * @Package     : dz.sh.hyflo.modules.safety.alarm.api.response
 *
 * @Description : Maps the explicit recorded alarm response.
 */

package dz.sh.hyflo.modules.safety.alarm.api.response;

import dz.sh.hyflo.modules.safety.alarm.application.service.AlarmReadService;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;
import java.util.List;

import static io.swagger.v3.oas.annotations.media.Schema.RequiredMode.REQUIRED;

public final class AlarmReadResponse {
    private AlarmReadResponse() {}

    @Schema(name = "AlarmCatalogValue")
    public record CatalogValue(@Schema(requiredMode = REQUIRED) String code,
            @Schema(requiredMode = REQUIRED) String label) {}

    @Schema(name = "AssetAlarmItem")
    public record Item(@Schema(requiredMode = REQUIRED) String alarmId,
            @Schema(requiredMode = REQUIRED) String alarmNumber,
            @Schema(requiredMode = REQUIRED) String title,
            @Schema(requiredMode = REQUIRED) Instant raisedAt,
            @Schema(requiredMode = REQUIRED) Instant firstDetectedAt,
            @Schema(requiredMode = REQUIRED) CatalogValue type,
            @Schema(requiredMode = REQUIRED) CatalogValue severity,
            @Schema(requiredMode = REQUIRED, nullable = true) CatalogValue status,
            @Schema(requiredMode = REQUIRED) String topologyRevisionId,
            @Schema(requiredMode = REQUIRED, allowableValues = "RECORDED_SUBJECT") String provenance) {}

    public record AssetAlarmPage(@Schema(requiredMode = REQUIRED, allowableValues = {"PIPELINE", "FACILITY"})
            String subjectTypeCode, @Schema(requiredMode = REQUIRED) String subjectId,
            @ArraySchema(maxItems = 50, arraySchema = @Schema(requiredMode = REQUIRED)) List<Item> items,
            @Schema(requiredMode = REQUIRED, nullable = true) String nextAfterId) {}

    public static AssetAlarmPage page(AlarmReadService.AssetAlarmPage page) {
        return new AssetAlarmPage(page.subjectTypeCode(), page.subjectId(), page.items().stream()
                .map(alarm -> new Item(alarm.alarmId(), alarm.alarmNumber(), alarm.title(), alarm.raisedAt(),
                        alarm.firstDetectedAt(), catalog(alarm.type()), catalog(alarm.severity()), catalog(alarm.status()),
                        alarm.topologyRevisionId(), alarm.provenance())).toList(), page.nextAfterId());
    }

    private static CatalogValue catalog(AlarmReadService.CatalogValue item) {
        return item == null ? null : new CatalogValue(item.code(), item.label());
    }
}
