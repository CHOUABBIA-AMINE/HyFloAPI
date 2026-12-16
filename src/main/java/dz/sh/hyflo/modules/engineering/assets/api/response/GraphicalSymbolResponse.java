/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : GraphicalSymbolResponse
 * @CreatedOn   : 12-16-2026
 * @UpdatedOn   : 12-16-2026
 *
 * @Type        : Class
 * @Layer       : Response DTO
 * @Module      : Modules / Engineering / Assets
 * @Package     : dz.sh.hyflo.modules.engineering.assets.api.response
 *
 * @Description : Exposes safe canonical catalog content and explicit bounded pages.
 */

package dz.sh.hyflo.modules.engineering.assets.api.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import dz.sh.hyflo.modules.engineering.assets.application.service.GraphicalSymbolService;
import dz.sh.hyflo.modules.engineering.assets.application.service.FacilityClassificationService;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

public final class GraphicalSymbolResponse {
    private GraphicalSymbolResponse() {}

    @JsonInclude(JsonInclude.Include.ALWAYS)
    @Schema(name = "GraphicalSymbolSymbolRef")
    public record SymbolRef(@Schema(requiredMode = Schema.RequiredMode.REQUIRED) String symbolId,
            @Schema(requiredMode = Schema.RequiredMode.REQUIRED) String version) {}

    public static SymbolRef reference(FacilityClassificationService.SymbolRef ref) {
        return ref == null ? null : new SymbolRef(ref.symbolId(), ref.version());
    }

    @JsonInclude(JsonInclude.Include.ALWAYS)
    @Schema(name = "GraphicalSymbolVisual")
    public record Visual(@Schema(requiredMode = Schema.RequiredMode.REQUIRED) String symbolId, @Schema(requiredMode = Schema.RequiredMode.REQUIRED) String code, @Schema(nullable = true, requiredMode = Schema.RequiredMode.REQUIRED) String nameAr,
            @Schema(nullable = true, requiredMode = Schema.RequiredMode.REQUIRED) String nameFr, @Schema(nullable = true, requiredMode = Schema.RequiredMode.REQUIRED) String nameEn,
            @Schema(requiredMode = Schema.RequiredMode.REQUIRED) String svgContent, @Schema(requiredMode = Schema.RequiredMode.REQUIRED) boolean active, @Schema(requiredMode = Schema.RequiredMode.REQUIRED) String version) {}

    @JsonInclude(JsonInclude.Include.ALWAYS)
    @Schema(name = "GraphicalSymbolAdministrative")
    public record Administrative(@Schema(requiredMode = Schema.RequiredMode.REQUIRED) String symbolId, @Schema(requiredMode = Schema.RequiredMode.REQUIRED) String code, @Schema(nullable = true, requiredMode = Schema.RequiredMode.REQUIRED) String nameAr,
            @Schema(nullable = true, requiredMode = Schema.RequiredMode.REQUIRED) String nameFr, @Schema(nullable = true, requiredMode = Schema.RequiredMode.REQUIRED) String nameEn,
            @Schema(requiredMode = Schema.RequiredMode.REQUIRED) String svgContent, @Schema(requiredMode = Schema.RequiredMode.REQUIRED) boolean active, @Schema(requiredMode = Schema.RequiredMode.REQUIRED) String version, @Schema(requiredMode = Schema.RequiredMode.REQUIRED) long referencingTypeCount) {}

    @JsonInclude(JsonInclude.Include.ALWAYS)
    @Schema(name = "GraphicalSymbolVisualPage")
    public record VisualPage(@io.swagger.v3.oas.annotations.media.ArraySchema(maxItems = 50, arraySchema = @Schema(requiredMode = Schema.RequiredMode.REQUIRED)) List<Visual> items, @Schema(nullable = true, requiredMode = Schema.RequiredMode.REQUIRED) String nextAfterId) {}

    @JsonInclude(JsonInclude.Include.ALWAYS)
    @Schema(name = "GraphicalSymbolAdministrativePage")
    public record AdministrativePage(@io.swagger.v3.oas.annotations.media.ArraySchema(maxItems = 50, arraySchema = @Schema(requiredMode = Schema.RequiredMode.REQUIRED)) List<Administrative> items, @Schema(nullable = true, requiredMode = Schema.RequiredMode.REQUIRED) String nextAfterId) {}

    public static VisualPage visual(GraphicalSymbolService.Page page) {
        return new VisualPage(page.items().stream().map(r -> new Visual(r.symbolId(), r.code(), r.nameAr(),
                r.nameFr(), r.nameEn(), r.svgContent(), r.active(), r.version())).toList(), page.nextAfterId());
    }

    public static Administrative administrative(GraphicalSymbolService.Row row) {
        return new Administrative(row.symbolId(), row.code(), row.nameAr(), row.nameFr(), row.nameEn(),
                row.svgContent(), row.active(), row.version(), row.referencingTypeCount());
    }

    public static AdministrativePage administrative(GraphicalSymbolService.Page page) {
        return new AdministrativePage(page.items().stream().map(GraphicalSymbolResponse::administrative).toList(), page.nextAfterId());
    }
}
