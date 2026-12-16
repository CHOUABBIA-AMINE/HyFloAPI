/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : FacilityClassificationResponse
 * @CreatedOn   : 12-10-2026
 * @UpdatedOn   : 12-16-2026
 *
 * @Type        : Class
 * @Layer       : Response DTO
 * @Module      : Modules / Engineering / Assets
 * @Package     : dz.sh.hyflo.modules.engineering.assets.api.response
 *
 * @Description : Defines the bounded administrative catalog responses.
 */

package dz.sh.hyflo.modules.engineering.assets.api.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import dz.sh.hyflo.modules.engineering.assets.application.service.FacilityClassificationService;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

public final class FacilityClassificationResponse {
    private FacilityClassificationResponse() {}

    public static Category category(FacilityClassificationService.CategoryRow row) {
        return new Category(row.categoryId(), row.code(), row.nameAr(), row.nameFr(), row.nameEn(), row.active());
    }

    public static CategoryPage categories(FacilityClassificationService.Page<FacilityClassificationService.CategoryRow> page) {
        return new CategoryPage(page.items().stream().map(FacilityClassificationResponse::category).toList(), page.nextAfterId());
    }

    public static TypePage types(FacilityClassificationService.Page<FacilityClassificationService.TypeRow> page) {
        return new TypePage(page.items().stream().map(FacilityClassificationResponse::type).toList(), page.nextAfterId());
    }

    public static Type type(FacilityClassificationService.TypeRow row) {
        return new Type(row.typeId(), row.code(), row.nameAr(), row.nameFr(),
                row.nameEn(), row.active(), row.categoryId(), row.station(), row.terminal(), row.markerKind(), row.version(),
                GraphicalSymbolResponse.reference(row.graphicalSymbolRef()));
    }

    @JsonInclude(JsonInclude.Include.ALWAYS)
    public record Category(String categoryId, String code, @Schema(nullable = true) String nameAr,
            @Schema(nullable = true) String nameFr, @Schema(nullable = true) String nameEn, boolean active) {}
    @JsonInclude(JsonInclude.Include.ALWAYS)
    public record Type(String typeId, String code, @Schema(nullable = true) String nameAr,
            @Schema(nullable = true) String nameFr, @Schema(nullable = true) String nameEn, boolean active,
            @Schema(nullable = true) String categoryId, boolean station, boolean terminal, @Schema(nullable = true) String markerKind, String version,
            @Schema(nullable = true, requiredMode = Schema.RequiredMode.REQUIRED) GraphicalSymbolResponse.SymbolRef graphicalSymbolRef) {}
    @JsonInclude(JsonInclude.Include.ALWAYS)
    public record CategoryPage(List<Category> items, @Schema(nullable = true) String nextAfterId) {}
    @JsonInclude(JsonInclude.Include.ALWAYS)
    public record TypePage(List<Type> items, @Schema(nullable = true) String nextAfterId) {}
}
