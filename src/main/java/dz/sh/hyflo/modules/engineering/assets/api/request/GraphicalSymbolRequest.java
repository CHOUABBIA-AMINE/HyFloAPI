/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : GraphicalSymbolRequest
 * @CreatedOn   : 12-16-2026
 * @UpdatedOn   : 12-16-2026
 *
 * @Type        : Class
 * @Layer       : Request DTO
 * @Module      : Modules / Engineering / Assets
 * @Package     : dz.sh.hyflo.modules.engineering.assets.api.request
 *
 * @Description : Defines explicit graphical symbol catalog commands.
 */

package dz.sh.hyflo.modules.engineering.assets.api.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;

public final class GraphicalSymbolRequest {
    private GraphicalSymbolRequest() {}

    @Schema(name = "GraphicalSymbolCreateRequest")
    public record Create(@JsonProperty(required = true) String code,
            @Schema(nullable = true) String nameAr, @Schema(nullable = true) String nameFr,
            @Schema(nullable = true) String nameEn, @JsonProperty(required = true) String svgContent) {}

    @Schema(name = "GraphicalSymbolAmendRequest")
    public record Amend(@Schema(nullable = true) String nameAr, @Schema(nullable = true) String nameFr,
            @Schema(nullable = true) String nameEn, @JsonProperty(required = true) String svgContent,
            @JsonProperty(required = true) String expectedVersion) {}

    @Schema(name = "GraphicalSymbolRetireRequest")
    public record Retire(@JsonProperty(required = true) String expectedVersion) {}
}
