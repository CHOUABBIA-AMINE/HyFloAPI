/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : EquipmentManagementRequests
 * @CreatedOn   : 12-13-2026
 * @UpdatedOn   : 12-26-2026
 *
 * @Type        : Class
 * @Layer       : API
 * @Module      : Modules / Engineering / Assets
 * @Package     : dz.sh.hyflo.modules.engineering.assets.api.request
 *
 * @Description : Defines strict equipment commands.
 */

package dz.sh.hyflo.modules.engineering.assets.api.request;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.*;

import tools.jackson.core.JsonParser;
import tools.jackson.core.JsonToken;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.ValueDeserializer;
import tools.jackson.databind.annotation.JsonDeserialize;

public final class EquipmentManagementRequests {
    private EquipmentManagementRequests() {}

    // The ID contract never coerces JSON numbers (which may already have lost precision).
    public static final class StrictText extends ValueDeserializer<String> {
        @Override public String deserialize(JsonParser parser, DeserializationContext context) {
            if (!parser.hasToken(JsonToken.VALUE_STRING))
                return context.reportInputMismatch(String.class, "Expected string");
            return parser.getString();
        }
    }

    public interface StrictCommand {
        @com.fasterxml.jackson.annotation.JsonAnySetter
        default void rejectUnknown(String key, Object value) {
            throw new IllegalArgumentException("Unexpected field");
        }
    }

    public static final class StrictBoolean extends ValueDeserializer<Boolean> {
        @Override public Boolean deserialize(JsonParser parser, DeserializationContext context) {
            if (parser.hasToken(JsonToken.VALUE_TRUE)) return true;
            if (parser.hasToken(JsonToken.VALUE_FALSE)) return false;
            return context.reportInputMismatch(Boolean.class, "Expected boolean");
        }
    }

    public record EquipmentCreate(
            @NotBlank @JsonDeserialize(using = StrictText.class) String code,
            @NotBlank @JsonDeserialize(using = StrictText.class) String name,
            @JsonDeserialize(using = StrictText.class) String serialNumber,
            @JsonDeserialize(using = StrictText.class) String batchNumber,
            @JsonDeserialize(using = StrictText.class) String manufacturingDate,
            @JsonDeserialize(using = StrictText.class) String decommissioningDate,
            @JsonDeserialize(using = StrictText.class) String retirementDate,
            @NotBlank @JsonDeserialize(using = StrictText.class) String ownerOrganizationUnitId,
            @NotBlank @JsonDeserialize(using = StrictText.class) String equipmentModelId,
            @NotBlank @JsonDeserialize(using = StrictText.class) String assetStatusId,
            @NotBlank @Size(max = 255) @JsonDeserialize(using = StrictText.class) String reason) implements StrictCommand {}

    public record EquipmentProfile(
            @NotBlank @JsonDeserialize(using = StrictText.class) String name,
            @JsonProperty(required = true) @JsonDeserialize(using = StrictText.class) String serialNumber,
            @JsonProperty(required = true) @JsonDeserialize(using = StrictText.class) String batchNumber,
            @JsonProperty(required = true) @JsonDeserialize(using = StrictText.class) String manufacturingDate,
            @NotBlank @JsonDeserialize(using = StrictText.class) String expectedVersion,
            @NotBlank @Size(max = 255) @JsonDeserialize(using = StrictText.class) String reason) implements StrictCommand {}

    public record EquipmentOwnership(
            @NotBlank @JsonDeserialize(using = StrictText.class) String ownerOrganizationUnitId,
            @NotBlank @JsonDeserialize(using = StrictText.class) String expectedVersion,
            @NotBlank @Size(max = 255) @JsonDeserialize(using = StrictText.class) String reason) implements StrictCommand {}

    public record EquipmentStatus(
            @NotBlank @JsonDeserialize(using = StrictText.class) String assetStatusId,
            @NotBlank @JsonDeserialize(using = StrictText.class) String expectedVersion,
            @NotBlank @Size(max = 255) @JsonDeserialize(using = StrictText.class) String reason) implements StrictCommand {}

    public record EquipmentLifecycle(
            @JsonProperty(required = true) @JsonDeserialize(using = StrictText.class) String decommissioningDate,
            @JsonProperty(required = true) @JsonDeserialize(using = StrictText.class) String retirementDate,
            @NotBlank @JsonDeserialize(using = StrictText.class) String expectedVersion,
            @NotBlank @Size(max = 255) @JsonDeserialize(using = StrictText.class) String reason) implements StrictCommand {}

    public record PortCreate(
            @NotBlank @Size(max = 64) @JsonDeserialize(using = StrictText.class) String code,
            @NotBlank @Pattern(regexp = "INLET|OUTLET") @JsonDeserialize(using = StrictText.class) String direction,
            @NotBlank @Size(max = 64) @JsonDeserialize(using = StrictText.class) String compatibilityKey,
            @NotNull @JsonDeserialize(using = StrictBoolean.class) Boolean required,
            @NotBlank @Pattern(regexp = "[0-9]+") @JsonDeserialize(using = StrictText.class) String expectedVersion,
            @NotBlank @Size(max = 255) @JsonDeserialize(using = StrictText.class) String reason) implements StrictCommand {}

    public record InstallationCreate(
            @NotBlank @JsonDeserialize(using = StrictText.class) String installationDate,
            @JsonDeserialize(using = StrictText.class) String commissioningDate,
            @JsonDeserialize(using = StrictText.class) String removalDate,
            @JsonDeserialize(using = StrictText.class) String facilityId,
            @JsonDeserialize(using = StrictText.class) String systemId,
            @JsonDeserialize(using = StrictText.class) String pipelineId,
            @JsonDeserialize(using = StrictText.class) String pipelineSegmentId,
            @JsonDeserialize(using = StrictText.class) String installerPartyId,
            @NotBlank @JsonDeserialize(using = StrictText.class) String expectedVersion,
            @NotBlank @Size(max = 255) @JsonDeserialize(using = StrictText.class) String reason) implements StrictCommand {}

    public record InstallationCommission(
            @NotBlank @JsonDeserialize(using = StrictText.class) String commissioningDate,
            @NotBlank @JsonDeserialize(using = StrictText.class) String expectedVersion,
            @NotBlank @Size(max = 255) @JsonDeserialize(using = StrictText.class) String reason) implements StrictCommand {}

    public record InstallationRemove(
            @NotBlank @JsonDeserialize(using = StrictText.class) String removalDate,
            @NotBlank @JsonDeserialize(using = StrictText.class) String expectedVersion,
            @NotBlank @Size(max = 255) @JsonDeserialize(using = StrictText.class) String reason) implements StrictCommand {}

    public record AttributeCreate(
            @NotBlank @JsonDeserialize(using = StrictText.class) String equipmentAttributeDefinitionId,
            @JsonDeserialize(using = StrictText.class) String numericValue,
            @JsonDeserialize(using = StrictText.class) String textValue,
            @JsonDeserialize(using = StrictBoolean.class) Boolean booleanValue,
            @JsonDeserialize(using = StrictText.class) String dateValue,
            @JsonDeserialize(using = StrictText.class) String measurementUnitId,
            @NotBlank @JsonDeserialize(using = StrictText.class) String effectiveFrom,
            @JsonDeserialize(using = StrictText.class) String effectiveTo,
            @NotBlank @JsonDeserialize(using = StrictText.class) String expectedVersion,
            @NotBlank @Size(max = 255) @JsonDeserialize(using = StrictText.class) String reason) implements StrictCommand {}

    public record AttributeSupersede(
            @JsonProperty(required = true) @JsonDeserialize(using = StrictText.class) String numericValue,
            @JsonProperty(required = true) @JsonDeserialize(using = StrictText.class) String textValue,
            @JsonProperty(required = true) @JsonDeserialize(using = StrictBoolean.class) Boolean booleanValue,
            @JsonProperty(required = true) @JsonDeserialize(using = StrictText.class) String dateValue,
            @JsonProperty(required = true) @JsonDeserialize(using = StrictText.class) String measurementUnitId,
            @NotBlank @JsonDeserialize(using = StrictText.class) String effectiveFrom,
            @JsonProperty(required = true) @JsonDeserialize(using = StrictText.class) String effectiveTo,
            @NotBlank @JsonDeserialize(using = StrictText.class) String expectedVersion,
            @NotBlank @Size(max = 255) @JsonDeserialize(using = StrictText.class) String reason) implements StrictCommand {}

    public record AttributeEnd(
            @NotBlank @JsonDeserialize(using = StrictText.class) String effectiveTo,
            @NotBlank @JsonDeserialize(using = StrictText.class) String expectedVersion,
            @NotBlank @Size(max = 255) @JsonDeserialize(using = StrictText.class) String reason) implements StrictCommand {}

}
