/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : ThresholdMonitoringRequest
 * @CreatedOn   : 12-20-2026
 * @UpdatedOn   : 12-20-2026
 *
 * @Type        : Class
 * @Layer       : Request
 * @Module      : Modules / Operation / Monitoring
 * @Package     : dz.sh.hyflo.modules.operation.monitoring.api.request
 *
 * @Description : Strict R10 threshold and evaluation inputs.
 */

package dz.sh.hyflo.modules.operation.monitoring.api.request;

import jakarta.validation.constraints.*;
import tools.jackson.core.JsonParser;
import tools.jackson.core.JsonToken;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.ValueDeserializer;
import tools.jackson.databind.annotation.JsonDeserialize;

public final class ThresholdMonitoringRequest {
    private ThresholdMonitoringRequest() {}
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

    public record Rule(
            @NotBlank @Size(max = 64) String code,
            @Size(max = 120) String nameAr, @Size(max = 120) String nameFr, @Size(max = 120) String nameEn,
            @NotBlank @JsonDeserialize(using = DecimalText.class) String pointId,
            @NotBlank @JsonDeserialize(using = DecimalText.class) String bindingId,
            @NotBlank @JsonDeserialize(using = DecimalText.class) String metricId,
            @NotBlank @JsonDeserialize(using = DecimalText.class) String unitId,
            @Size(max = 26) @JsonDeserialize(using = DecimalText.class) String lowValue,
            @Size(max = 26) @JsonDeserialize(using = DecimalText.class) String highValue,
            @Size(max = 26) @JsonDeserialize(using = DecimalText.class) String tolerance,
            @NotBlank @Size(max = 64) @JsonDeserialize(using = DecimalText.class) String pressureBasis,
            @NotBlank @JsonDeserialize(using = DecimalText.class) String severityId,
            @NotBlank @Size(max = 40) @JsonDeserialize(using = DecimalText.class) String validFrom,
            @NotBlank @Size(max = 40) @JsonDeserialize(using = DecimalText.class) String validTo,
            @NotBlank @Size(max = 255) String reason) implements StrictCommand {
        public Threshold threshold() {
            return new Threshold(unitId,lowValue,highValue,tolerance,pressureBasis,severityId,validFrom,validTo,reason);
        }
    }
    public record Threshold(
            @NotBlank @JsonDeserialize(using = DecimalText.class) String unitId,
            @Size(max = 26) @JsonDeserialize(using = DecimalText.class) String lowValue,
            @Size(max = 26) @JsonDeserialize(using = DecimalText.class) String highValue,
            @Size(max = 26) @JsonDeserialize(using = DecimalText.class) String tolerance,
            @NotBlank @Size(max = 64) @JsonDeserialize(using = DecimalText.class) String pressureBasis,
            @NotBlank @JsonDeserialize(using = DecimalText.class) String severityId,
            @NotBlank @Size(max = 40) @JsonDeserialize(using = DecimalText.class) String validFrom,
            @NotBlank @Size(max = 40) @JsonDeserialize(using = DecimalText.class) String validTo,
            @NotBlank @Size(max = 255) String reason) implements StrictCommand {}
    public record Evaluation(
            @NotBlank @JsonDeserialize(using = DecimalText.class) String rawReadingId,
            @NotBlank @JsonDeserialize(using = DecimalText.class) String trustedReadingId,
            @NotBlank @Size(max = 255) String reason) implements StrictCommand {}
}
