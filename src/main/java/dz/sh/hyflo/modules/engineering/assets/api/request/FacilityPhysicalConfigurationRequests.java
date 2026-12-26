/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : FacilityPhysicalConfigurationRequests
 * @CreatedOn   : 26-12-2026
 * @UpdatedOn   : 26-12-2026
 *
 * @Type        : Class
 * @Layer       : Request
 * @Module      : Modules / Engineering / Assets
 * @Package     : dz.sh.hyflo.modules.engineering.assets.api.request
 *
 * @Description : Defines validated physical configuration replacement requests.
 */

package dz.sh.hyflo.modules.engineering.assets.api.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.List;
import tools.jackson.databind.annotation.JsonDeserialize;
import dz.sh.hyflo.modules.engineering.assets.api.request.FacilityManagementRequests.DecimalText;

public final class FacilityPhysicalConfigurationRequests {
    private FacilityPhysicalConfigurationRequests() {}

    public record Endpoint(
            @NotBlank @Pattern(regexp = "[1-9][0-9]{0,18}")
            @JsonDeserialize(using = DecimalText.class) String installationId,
            @NotBlank @Pattern(regexp = "[1-9][0-9]{0,18}")
            @JsonDeserialize(using = DecimalText.class) String portId) {}

    public record Hydraulic(
            @NotNull @Valid Endpoint source,
            @NotNull @Valid Endpoint target) {}

    public record Mechanical(
            @NotBlank @Pattern(regexp = "[1-9][0-9]{0,18}")
            @JsonDeserialize(using = DecimalText.class) String driverInstallationId,
            @NotBlank @Pattern(regexp = "[1-9][0-9]{0,18}")
            @JsonDeserialize(using = DecimalText.class) String drivenInstallationId) {}

    public record Replacement(
            @NotBlank @Pattern(regexp = "0|[1-9][0-9]{0,18}")
            @JsonDeserialize(using = DecimalText.class) String expectedVersion,
            @NotBlank @Size(max = 255) String reason,
            @NotNull @JsonDeserialize(contentUsing = DecimalText.class)
            List<@NotBlank @Pattern(regexp = "[1-9][0-9]{0,18}") String> installationIds,
            @NotNull List<@NotNull @Valid Hydraulic> hydraulic,
            @NotNull List<@NotNull @Valid Mechanical> mechanical) {}
}
