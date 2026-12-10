/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : GeographicMapPointResponse
 * @CreatedOn   : 12-10-2026
 * @UpdatedOn   : 12-10-2026
 *
 * @Type        : Class
 * @Layer       : Response DTO
 * @Module      : Modules / Foundation / Reference
 * @Package     : dz.sh.hyflo.modules.foundation.reference.api.response
 *
 * @Description : Defines the administrative geographic publication responses.
 */

package dz.sh.hyflo.modules.foundation.reference.api.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import dz.sh.hyflo.modules.foundation.reference.application.service.GeographicMapPointService;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

public final class GeographicMapPointResponse {
    private GeographicMapPointResponse() {}

    public static Point point(GeographicMapPointService.AdminPoint row) {
        return new Point(row.pointId(), row.kind(), row.state(), row.nameAr(), row.nameFr(), row.nameEn(),
                row.latitudeDeg(), row.longitudeDeg(), row.localityId(), row.priority(), row.sourceReference(), row.version());
    }

    public static Page page(GeographicMapPointService.AdminPage page) {
        return new Page(page.items().stream().map(GeographicMapPointResponse::point).toList(), page.nextAfterId());
    }

    @JsonInclude(JsonInclude.Include.ALWAYS)
    public record Point(String pointId, String kind, String state, @Schema(nullable = true) String nameAr,
            @Schema(nullable = true) String nameFr, @Schema(nullable = true) String nameEn, double latitudeDeg,
            double longitudeDeg, @Schema(nullable = true) String localityId, int priority, String sourceReference, String version) {}
    @JsonInclude(JsonInclude.Include.ALWAYS)
    public record Page(List<Point> items, @Schema(nullable = true) String nextAfterId) {}
}
