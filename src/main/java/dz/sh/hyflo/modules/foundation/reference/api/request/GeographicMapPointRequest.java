/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : GeographicMapPointRequest
 * @CreatedOn   : 12-10-2026
 * @UpdatedOn   : 12-10-2026
 *
 * @Type        : Class
 * @Layer       : Request DTO
 * @Module      : Modules / Foundation / Reference
 * @Package     : dz.sh.hyflo.modules.foundation.reference.api.request
 *
 * @Description : Defines geographic publication command DTOs.
 */

package dz.sh.hyflo.modules.foundation.reference.api.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;

public final class GeographicMapPointRequest {
    private GeographicMapPointRequest() {}

    public record CreatePoint(@JsonProperty(required = true) @Schema(allowableValues = {"CITY", "INTEREST_ZONE"}) String kind,
            @Schema(nullable = true) String nameAr, @Schema(nullable = true) String nameFr, @Schema(nullable = true) String nameEn,
            @JsonProperty(required = true) Double latitudeDeg, @JsonProperty(required = true) Double longitudeDeg,
            @JsonProperty(required = true) @Schema(nullable = true) String localityId,
            @JsonProperty(required = true) Integer priority, @JsonProperty(required = true) String sourceReference) {}

    public record AmendPoint(@Schema(nullable = true) String nameAr, @Schema(nullable = true) String nameFr,
            @Schema(nullable = true) String nameEn, @JsonProperty(required = true) Double latitudeDeg,
            @JsonProperty(required = true) Double longitudeDeg, @JsonProperty(required = true) Integer priority,
            @JsonProperty(required = true) String sourceReference, @JsonProperty(required = true) String expectedVersion) {}

    public record Transition(@JsonProperty(required = true) String expectedVersion) {}
}
