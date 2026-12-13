/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : TopologyManagementRequests
 * @CreatedOn   : 12-13-2026
 * @UpdatedOn   : 12-13-2026
 *
 * @Type        : Class
 * @Layer       : Request
 * @Module      : Modules / Engineering / Topology
 * @Package     : dz.sh.hyflo.modules.engineering.topology.api.request
 *
 * @Description : Defines strict full-group network commands.
 */

package dz.sh.hyflo.modules.engineering.topology.api.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
import tools.jackson.core.JsonParser;
import tools.jackson.core.JsonToken;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.ValueDeserializer;
import tools.jackson.databind.annotation.JsonDeserialize;

public final class TopologyManagementRequests {
    private TopologyManagementRequests() {}

    // The ID contract never coerces JSON numbers (which may already have lost precision).
    public static final class DecimalText extends ValueDeserializer<String> {
        @Override public String deserialize(JsonParser parser, DeserializationContext context) {
            if (!parser.hasToken(JsonToken.VALUE_STRING))
                return context.reportInputMismatch(String.class, "Expected a decimal string");
            return parser.getString();
        }
    }

    public interface StrictCommand {
        @com.fasterxml.jackson.annotation.JsonAnySetter
        default void rejectUnknown(String key, Object value) {
            throw new IllegalArgumentException("Unexpected field");
        }
    }

    public static final class Sequence extends ValueDeserializer<Integer> {
        @Override public Integer deserialize(JsonParser parser, DeserializationContext context) {
            if (!parser.hasToken(JsonToken.VALUE_NUMBER_INT))
                return context.reportInputMismatch(Integer.class, "Expected integer sequence");
            return parser.getIntValue();
        }
    }

    public record SystemProfile(
            @JsonProperty(required = true) String nameAr, @JsonProperty(required = true) String nameFr,
            @JsonProperty(required = true) String nameEn,
            @JsonProperty(required = true) @NotBlank @JsonDeserialize(using = DecimalText.class) String pipelineSystemTypeId,
            @NotBlank @JsonDeserialize(using = DecimalText.class) String expectedVersion,
            @NotBlank @Size(max = 255) String reason) implements StrictCommand {}

    public record Ownership(
            @JsonProperty(required = true) @NotBlank @JsonDeserialize(using = DecimalText.class) String ownerOrganizationUnitId,
            @NotBlank @JsonDeserialize(using = DecimalText.class) String expectedVersion,
            @NotBlank @Size(max = 255) String reason) implements StrictCommand {}

    public record Status(
            @JsonProperty(required = true) @NotBlank @JsonDeserialize(using = DecimalText.class) String operationalStatusId,
            @NotBlank @JsonDeserialize(using = DecimalText.class) String expectedVersion,
            @NotBlank @Size(max = 255) String reason) implements StrictCommand {}

    public record SystemLifecycle(
            @JsonProperty(required = true) LocalDate commissioningDate,
            @JsonProperty(required = true) LocalDate retirementDate,
            @NotBlank @JsonDeserialize(using = DecimalText.class) String expectedVersion,
            @NotBlank @Size(max = 255) String reason) implements StrictCommand {}

    public record SystemProduct(
            @JsonProperty(required = true) @JsonDeserialize(using = DecimalText.class) String productId,
            @NotBlank @JsonDeserialize(using = DecimalText.class) String expectedVersion,
            @NotBlank @Size(max = 255) String reason) implements StrictCommand {}

    public record SystemCreate(
            @NotBlank String code, String nameAr, String nameFr, String nameEn,
            @NotBlank @JsonDeserialize(using = DecimalText.class) String pipelineSystemTypeId,
            @NotBlank @JsonDeserialize(using = DecimalText.class) String ownerOrganizationUnitId,
            @NotBlank @JsonDeserialize(using = DecimalText.class) String operationalStatusId,
            LocalDate commissioningDate, LocalDate retirementDate,
            @JsonDeserialize(using = DecimalText.class) String productId,
            @NotBlank @Size(max = 255) String reason) implements StrictCommand {}

    public record PipelineProfile(
            @JsonProperty(required = true) @NotBlank String name,
            @JsonProperty(required = true) @NotBlank @JsonDeserialize(using = DecimalText.class) String pipelineTypeId,
            @NotBlank @JsonDeserialize(using = DecimalText.class) String expectedVersion,
            @NotBlank @Size(max = 255) String reason) implements StrictCommand {}

    public record PipelineTechnical(
            @JsonProperty(required = true) @NotBlank String nominalDiameter,
            @JsonProperty(required = true) String nominalThickness,
            @JsonProperty(required = true) String nominalRoughness,
            @JsonProperty(required = true) String nominalConstructionMaterial,
            @JsonProperty(required = true) @NotBlank @JsonDeserialize(using = DecimalText.class) String lengthKm,
            @JsonProperty(required = true) @JsonDeserialize(using = DecimalText.class) String designMaxPressureBarAbsolute,
            @JsonProperty(required = true) @JsonDeserialize(using = DecimalText.class) String designMinPressureBarAbsolute,
            @JsonProperty(required = true) @JsonDeserialize(using = DecimalText.class) String operatingMaxPressureBarAbsolute,
            @JsonProperty(required = true) @JsonDeserialize(using = DecimalText.class) String operatingMinPressureBarAbsolute,
            @JsonProperty(required = true) @JsonDeserialize(using = DecimalText.class) String designCapacity,
            @JsonProperty(required = true) @JsonDeserialize(using = DecimalText.class) String operatingCapacity,
            @NotBlank @JsonDeserialize(using = DecimalText.class) String expectedVersion,
            @NotBlank @Size(max = 255) String reason) implements StrictCommand {}

    public record Endpoints(
            @JsonProperty(required = true) @JsonDeserialize(using = DecimalText.class) String departureFacilityId,
            @JsonProperty(required = true) @JsonDeserialize(using = DecimalText.class) String arrivalFacilityId,
            @NotBlank @JsonDeserialize(using = DecimalText.class) String expectedVersion,
            @NotBlank @Size(max = 255) String reason) implements StrictCommand {}

    public record AssetLifecycle(
            @JsonProperty(required = true) LocalDate installationDate,
            @JsonProperty(required = true) LocalDate commissioningDate,
            @JsonProperty(required = true) LocalDate decommissioningDate,
            @JsonProperty(required = true) LocalDate retirementDate,
            @NotBlank @JsonDeserialize(using = DecimalText.class) String expectedVersion,
            @NotBlank @Size(max = 255) String reason) implements StrictCommand {}

    public record PipelineCreate(
            @NotBlank String code, @NotBlank String name,
            @NotBlank @JsonDeserialize(using = DecimalText.class) String pipelineTypeId,
            @NotBlank String nominalDiameter, String nominalThickness, String nominalRoughness,
            String nominalConstructionMaterial,
            @NotBlank @JsonDeserialize(using = DecimalText.class) String lengthKm,
            @JsonDeserialize(using = DecimalText.class) String designMaxPressureBarAbsolute,
            @JsonDeserialize(using = DecimalText.class) String designMinPressureBarAbsolute,
            @JsonDeserialize(using = DecimalText.class) String operatingMaxPressureBarAbsolute,
            @JsonDeserialize(using = DecimalText.class) String operatingMinPressureBarAbsolute,
            @JsonDeserialize(using = DecimalText.class) String designCapacity,
            @JsonDeserialize(using = DecimalText.class) String operatingCapacity,
            @JsonDeserialize(using = DecimalText.class) String departureFacilityId,
            @JsonDeserialize(using = DecimalText.class) String arrivalFacilityId,
            @NotBlank @JsonDeserialize(using = DecimalText.class) String ownerOrganizationUnitId,
            @NotBlank @JsonDeserialize(using = DecimalText.class) String operationalStatusId,
            LocalDate installationDate, LocalDate commissioningDate, LocalDate decommissioningDate,
            LocalDate retirementDate,
            @NotBlank @JsonDeserialize(using = DecimalText.class) String expectedVersion,
            @NotBlank @Size(max = 255) String reason) implements StrictCommand {}

    public record SegmentProfile(
            @JsonProperty(required = true) @NotBlank String name, @JsonProperty(required = true) String terrainType,
            @NotBlank @JsonDeserialize(using = DecimalText.class) String expectedVersion,
            @NotBlank @Size(max = 255) String reason) implements StrictCommand {}

    public record SegmentTechnical(
            @JsonProperty(required = true) @NotBlank @JsonDeserialize(using = DecimalText.class) String outsideDiameterMm,
            @JsonProperty(required = true) @NotBlank @JsonDeserialize(using = DecimalText.class) String wallThicknessMm,
            @JsonProperty(required = true) @NotBlank @JsonDeserialize(using = DecimalText.class) String lengthKm,
            @JsonProperty(required = true) @JsonDeserialize(using = DecimalText.class) String roughnessMm,
            @NotBlank @JsonDeserialize(using = DecimalText.class) String expectedVersion,
            @NotBlank @Size(max = 255) String reason) implements StrictCommand {}

    public record SegmentChainage(
            @JsonProperty(required = true) @NotBlank @JsonDeserialize(using = DecimalText.class) String startPointKm,
            @JsonProperty(required = true) @NotBlank @JsonDeserialize(using = DecimalText.class) String endPointKm,
            @NotBlank @JsonDeserialize(using = DecimalText.class) String expectedVersion,
            @NotBlank @Size(max = 255) String reason) implements StrictCommand {}

    public record SegmentManager(
            @JsonProperty(required = true) @JsonDeserialize(using = DecimalText.class) String managerOrganizationUnitId,
            @NotBlank @JsonDeserialize(using = DecimalText.class) String expectedVersion,
            @NotBlank @Size(max = 255) String reason) implements StrictCommand {}

    public record SegmentCreate(
            @NotBlank String code, @NotBlank String name, String terrainType,
            @NotBlank @JsonDeserialize(using = DecimalText.class) String outsideDiameterMm,
            @NotBlank @JsonDeserialize(using = DecimalText.class) String wallThicknessMm,
            @NotBlank @JsonDeserialize(using = DecimalText.class) String lengthKm,
            @JsonDeserialize(using = DecimalText.class) String roughnessMm,
            @NotBlank @JsonDeserialize(using = DecimalText.class) String startPointKm,
            @NotBlank @JsonDeserialize(using = DecimalText.class) String endPointKm,
            @JsonDeserialize(using = DecimalText.class) String departureFacilityId,
            @JsonDeserialize(using = DecimalText.class) String arrivalFacilityId,
            @JsonDeserialize(using = DecimalText.class) String managerOrganizationUnitId,
            @NotBlank @JsonDeserialize(using = DecimalText.class) String operationalStatusId,
            LocalDate installationDate, LocalDate commissioningDate, LocalDate decommissioningDate,
            LocalDate retirementDate,
            @NotBlank @JsonDeserialize(using = DecimalText.class) String expectedVersion,
            @NotBlank @Size(max = 255) String reason) implements StrictCommand {}

    public record CoordinateCorrection(
            @JsonProperty(required = true) @NotBlank @JsonDeserialize(using = DecimalText.class) String latitudeDeg,
            @JsonProperty(required = true) @NotBlank @JsonDeserialize(using = DecimalText.class) String longitudeDeg,
            @JsonProperty(required = true) @JsonDeserialize(using = DecimalText.class) String elevationM,
            @JsonProperty(required = true) @JsonDeserialize(using = DecimalText.class) String chainageKm,
            @NotBlank @JsonDeserialize(using = DecimalText.class) String expectedVersion,
            @NotBlank @Size(max = 255) String reason) implements StrictCommand {}

    public record CoordinateCreate(
            @NotNull @Positive @JsonDeserialize(using = Sequence.class) Integer sequence,
            @NotBlank @JsonDeserialize(using = DecimalText.class) String latitudeDeg,
            @NotBlank @JsonDeserialize(using = DecimalText.class) String longitudeDeg,
            @JsonDeserialize(using = DecimalText.class) String elevationM,
            @JsonDeserialize(using = DecimalText.class) String chainageKm,
            @NotBlank @JsonDeserialize(using = DecimalText.class) String expectedVersion,
            @NotBlank @Size(max = 255) String reason) implements StrictCommand {}

    public record NodeCorrection(
            @JsonProperty(required = true) @NotBlank String name,
            @NotBlank @JsonDeserialize(using = DecimalText.class) String expectedVersion,
            @NotBlank @Size(max = 255) String reason) implements StrictCommand {}

    public record ConnectionCorrection(
            @JsonProperty(required = true) @NotNull @Valid NodeSelection from,
            @JsonProperty(required = true) @NotNull @Valid NodeSelection to,
            @JsonProperty(required = true) @JsonDeserialize(using = DecimalText.class) String pipelineSegmentId,
            @JsonProperty(required = true) @NotBlank @JsonDeserialize(using = DecimalText.class) String connectionTypeId,
            @JsonProperty(required = true) @NotBlank @JsonDeserialize(using = DecimalText.class) String flowDirectionId,
            @NotBlank @JsonDeserialize(using = DecimalText.class) String expectedVersion,
            @NotBlank @Size(max = 255) String reason) implements StrictCommand {}

    public record ConnectionCreate(
            @NotBlank String code, @NotNull @Valid NodeSelection from, @NotNull @Valid NodeSelection to,
            @JsonDeserialize(using = DecimalText.class) String pipelineSegmentId,
            @NotBlank @JsonDeserialize(using = DecimalText.class) String connectionTypeId,
            @NotBlank @JsonDeserialize(using = DecimalText.class) String flowDirectionId,
            @NotBlank @JsonDeserialize(using = DecimalText.class) String expectedVersion,
            @NotBlank @Size(max = 255) String reason) implements StrictCommand {}

    public record SupplierCorrection(
            @JsonProperty(required = true) @NotBlank @JsonDeserialize(using = DecimalText.class) String partyId,
            @JsonProperty(required = true) @JsonDeserialize(using = DecimalText.class) String pipelineSegmentId,
            @JsonProperty(required = true) LocalDate supplyDate,
            @JsonProperty(required = true) String contractReference,
            @JsonProperty(required = true) String batchReference,
            @NotBlank @JsonDeserialize(using = DecimalText.class) String expectedVersion,
            @NotBlank @Size(max = 255) String reason) implements StrictCommand {}

    public record SupplierCreate(
            @NotBlank @JsonDeserialize(using = DecimalText.class) String partyId,
            @JsonDeserialize(using = DecimalText.class) String pipelineSegmentId, LocalDate supplyDate,
            String contractReference, String batchReference,
            @NotBlank @JsonDeserialize(using = DecimalText.class) String expectedVersion,
            @NotBlank @Size(max = 255) String reason) implements StrictCommand {}

    public record SystemFacilityLink(
            @NotBlank @JsonDeserialize(using = DecimalText.class) String facilityId,
            @NotBlank @JsonDeserialize(using = DecimalText.class) String expectedVersion,
            @NotBlank @Size(max = 255) String reason) implements StrictCommand {}

    public record VersionedReason(
            @NotBlank @JsonDeserialize(using = DecimalText.class) String expectedVersion,
            @NotBlank @Size(max = 255) String reason) implements StrictCommand {}

    public record NewNode(
            @NotBlank String code, @NotBlank String name,
            @JsonDeserialize(using = DecimalText.class) String facilityId) implements StrictCommand {}

    public record NodeSelection(
            @JsonDeserialize(using = DecimalText.class) String nodeId, @Valid NewNode newNode) implements StrictCommand {}

}
