/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : TelemetryObservationRequest
 * @CreatedOn   : 12-19-2026
 * @UpdatedOn   : 12-19-2026
 *
 * @Type        : Class
 * @Layer       : Request
 * @Module      : Modules / Operation / Telemetry
 * @Package     : dz.sh.hyflo.modules.operation.telemetry.api.request
 *
 * @Description : Strict source, point, capture and assessment commands.
 */

package dz.sh.hyflo.modules.operation.telemetry.api.request;

import jakarta.validation.constraints.*;
import tools.jackson.core.JsonParser;
import tools.jackson.core.JsonToken;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.ValueDeserializer;
import tools.jackson.databind.annotation.JsonDeserialize;

public final class TelemetryObservationRequest {
    private TelemetryObservationRequest() {}

    public interface StrictCommand {
        @com.fasterxml.jackson.annotation.JsonAnySetter
        default void rejectUnknown(String key, Object value) {
            throw new IllegalArgumentException("Unexpected field");
        }
    }
    public static final class DecimalText extends ValueDeserializer<String> {
        @Override public String deserialize(JsonParser parser, DeserializationContext context) {
            if (!parser.hasToken(JsonToken.VALUE_STRING))
                return context.reportInputMismatch(String.class, "Expected a string");
            return parser.getString();
        }
    }
    public record Source(
            @NotBlank @Size(max = 64) String code,
            @Size(max = 120) String nameAr, @Size(max = 120) String nameFr, @Size(max = 120) String nameEn,
            @NotBlank @JsonDeserialize(using = DecimalText.class) String sourceNatureId,
            @NotBlank @Size(max = 255) String reason) implements StrictCommand {}
    public record Point(
            @NotBlank @Size(max = 64) String code,
            @Size(max = 120) String nameAr, @Size(max = 120) String nameFr, @Size(max = 120) String nameEn,
            @NotBlank @JsonDeserialize(using = DecimalText.class) String sourceId,
            @NotBlank @JsonDeserialize(using = DecimalText.class) String metricId,
            @NotBlank @JsonDeserialize(using = DecimalText.class) String unitId,
            @NotBlank @Size(max = 40) @JsonDeserialize(using = DecimalText.class) String effectiveFrom,
            @Size(max = 40) @JsonDeserialize(using = DecimalText.class) String effectiveTo,
            @NotBlank @Size(max = 255) String reason) implements StrictCommand {}
    public record Capture(
            @NotBlank @JsonDeserialize(using = DecimalText.class) String pointId,
            @NotBlank @JsonDeserialize(using = DecimalText.class) String bindingId,
            @NotBlank @Size(max = 40) @JsonDeserialize(using = DecimalText.class) String sourceTimestamp,
            @NotBlank @Size(max = 26) @JsonDeserialize(using = DecimalText.class) String numericValue,
            @NotBlank @JsonDeserialize(using = DecimalText.class) String unitId,
            @Size(max = 64) String pressureBasis, @Size(max = 64) String volumeBasis,
            @Size(max = 26) @JsonDeserialize(using = DecimalText.class) String referenceTemperatureK,
            @Size(max = 26) @JsonDeserialize(using = DecimalText.class) String referencePressureBarAbsolute,
            @Size(max = 1000) String notes,
            @NotBlank @Pattern(regexp = "[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}") String submissionId) implements StrictCommand {}
    public record Assessment(
            @NotBlank @JsonDeserialize(using = DecimalText.class) String validationStatusId,
            @NotBlank @JsonDeserialize(using = DecimalText.class) String qualityFlagId,
            @NotBlank @Size(max = 255) String reason) implements StrictCommand {}
}
