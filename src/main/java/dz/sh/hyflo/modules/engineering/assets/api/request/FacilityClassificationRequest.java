/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : FacilityClassificationRequest
 * @CreatedOn   : 12-10-2026
 * @UpdatedOn   : 12-16-2026
 *
 * @Type        : Class
 * @Layer       : Request DTO
 * @Module      : Modules / Engineering / Assets
 * @Package     : dz.sh.hyflo.modules.engineering.assets.api.request
 *
 * @Description : Defines facility classification command DTOs.
 */

package dz.sh.hyflo.modules.engineering.assets.api.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;

public final class FacilityClassificationRequest {
    private FacilityClassificationRequest() {}

    public record CreateCategory(@JsonProperty(required = true) String code,
            @Schema(nullable = true) String nameAr, @Schema(nullable = true) String nameFr,
            @Schema(nullable = true) String nameEn) {}

    @Schema(name = "FacilityTypeCreateRequest")
    public record CreateType(@JsonProperty(required = true) String code,
            @Schema(nullable = true) String nameAr, @Schema(nullable = true) String nameFr,
            @Schema(nullable = true) String nameEn, @Schema(nullable = true) String symbolId) {}

    @Schema(name = "FacilityTypeSymbolAssignment")
    public record SymbolAssignment(@JsonProperty(required = true) @Schema(nullable = true, types = {"string", "null"},
            requiredMode = Schema.RequiredMode.REQUIRED) String symbolId, @JsonProperty(required = true) String expectedVersion) {}

    @Schema(name = "FacilityClassificationAssignment")
    public record Assignment(@JsonProperty(required = true) @Schema(nullable = true) String categoryId,
            @JsonProperty(required = true) Boolean station,
            @Schema(nullable = true, types = {"boolean", "null"}, requiredMode = Schema.RequiredMode.NOT_REQUIRED) Boolean terminal,
            @JsonProperty(required = true) @Schema(nullable = true) String markerKind,
            @JsonProperty(required = true) String expectedVersion) {}
}
