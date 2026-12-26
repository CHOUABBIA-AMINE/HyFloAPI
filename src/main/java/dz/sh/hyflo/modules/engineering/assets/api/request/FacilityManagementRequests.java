/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : FacilityManagementRequests
 * @CreatedOn   : 12-12-2026
 * @UpdatedOn   : 12-12-2026
 *
 * @Type        : Class
 * @Layer       : Request
 * @Module      : Modules / Engineering / Assets
 * @Package     : dz.sh.hyflo.modules.engineering.assets.api.request
 *
 * @Description : Defines explicit facility commands with lossless management identifiers.
 */

package dz.sh.hyflo.modules.engineering.assets.api.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
import tools.jackson.core.JsonParser;
import tools.jackson.core.JsonToken;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.ValueDeserializer;
import tools.jackson.databind.annotation.JsonDeserialize;

public final class FacilityManagementRequests {
    private FacilityManagementRequests() {}

    // The ID contract never coerces JSON numbers (which may already have lost precision).
    public static final class DecimalText extends ValueDeserializer<String> {
        @Override public String deserialize(JsonParser parser, DeserializationContext context) {
            if (!parser.hasToken(JsonToken.VALUE_STRING))
                return context.reportInputMismatch(String.class, "Expected a decimal string");
            return parser.getString();
        }
    }

    public record Replacement(
            @Size(max = 120) String nameAr,
            @Size(max = 120) String nameFr,
            @Size(max = 120) String nameEn,
            @NotNull Double latitudeDeg,
            @NotNull Double longitudeDeg,
            Double elevationM,
            @JsonDeserialize(using = DecimalText.class) String localityId) {}

    public record FacilityCreate(
            @NotBlank @Size(max = 64) String code,
            @NotBlank @Size(max = 160) String name,
            @JsonDeserialize(using = DecimalText.class) String nominalCapacity,
            LocalDate installationDate,
            LocalDate commissioningDate,
            @JsonDeserialize(using = DecimalText.class) String managerOrganizationUnitId,
            @JsonDeserialize(using = DecimalText.class) String supplierPartyId,
            @NotBlank @JsonDeserialize(using = DecimalText.class) String facilityTypeId,
            @NotBlank @JsonDeserialize(using = DecimalText.class) String ownerOrganizationUnitId,
            @NotBlank @JsonDeserialize(using = DecimalText.class) String assetStatusId,
            @JsonDeserialize(using = DecimalText.class) String parentFacilityId,
            @NotBlank @Size(max = 255) String reason) {}

    public record FacilityProfile(
            @JsonProperty(required = true) @NotBlank @Size(max = 160) String name,
            @JsonProperty(required = true) @JsonDeserialize(using = DecimalText.class) String nominalCapacity,
            @JsonProperty(required = true) LocalDate installationDate,
            @JsonProperty(required = true) LocalDate commissioningDate,
            @JsonProperty(required = true) @JsonDeserialize(using = DecimalText.class) String managerOrganizationUnitId,
            @JsonProperty(required = true) @JsonDeserialize(using = DecimalText.class) String supplierPartyId,
            @JsonProperty(required = true) @NotBlank @JsonDeserialize(using = DecimalText.class) String facilityTypeId,
            @JsonProperty(required = true) @NotBlank @JsonDeserialize(using = DecimalText.class) String expectedVersion,
            @JsonProperty(required = true) @NotBlank @Size(max = 255) String reason) {}

    public record FacilityOwnership(
            @NotBlank @JsonDeserialize(using = DecimalText.class) String ownerOrganizationUnitId,
            @NotBlank @JsonDeserialize(using = DecimalText.class) String expectedVersion,
            @NotBlank @Size(max = 255) String reason) {}

    public record FacilityStatus(
            @NotBlank @JsonDeserialize(using = DecimalText.class) String assetStatusId,
            @NotBlank @JsonDeserialize(using = DecimalText.class) String expectedVersion,
            @NotBlank @Size(max = 255) String reason) {}

    public record FacilityParent(
            @JsonProperty(required = true) @JsonDeserialize(using = DecimalText.class) String parentFacilityId,
            @JsonProperty(required = true) @NotBlank @JsonDeserialize(using = DecimalText.class) String expectedVersion,
            @JsonProperty(required = true) @NotBlank @Size(max = 255) String reason,
            // Null preserves the existing parent editor contract. Zero asserts no current parent.
            @io.swagger.v3.oas.annotations.media.Schema(description = "Expected current parent ID; 0 means no parent. Required by Composition clients; omitted for legacy parent editing.")
            @Pattern(regexp = "0|[1-9][0-9]{0,18}")
            @JsonDeserialize(using = DecimalText.class) String expectedCurrentParentId) {
        public FacilityParent(String parentFacilityId, String expectedVersion, String reason) {
            this(parentFacilityId, expectedVersion, reason, null);
        }
    }

    public record FacilityLifecycle(
            @JsonProperty(required = true) LocalDate decommissioningDate,
            @JsonProperty(required = true) LocalDate retirementDate,
            @JsonProperty(required = true) @NotBlank @JsonDeserialize(using = DecimalText.class) String expectedVersion,
            @JsonProperty(required = true) @NotBlank @Size(max = 255) String reason) {}

    public record FacilityLocation(
            @NotBlank @Size(max = 12) String mode,
            @JsonDeserialize(using = DecimalText.class) String sourceFacilityId,
            @JsonDeserialize(using = DecimalText.class) String locationId,
            @Valid Replacement replacement,
            @NotBlank @JsonDeserialize(using = DecimalText.class) String expectedVersion,
            @NotBlank @Size(max = 255) String reason) {}

    public record FacilityProductLink(
            @NotBlank @JsonDeserialize(using = DecimalText.class) String productId,
            @NotBlank @JsonDeserialize(using = DecimalText.class) String expectedVersion,
            @NotBlank @Size(max = 255) String reason) {}

    public record FacilityPartyLink(
            @NotBlank @JsonDeserialize(using = DecimalText.class) String partyId,
            @NotBlank @JsonDeserialize(using = DecimalText.class) String partyRoleId,
            @NotBlank @JsonDeserialize(using = DecimalText.class) String expectedVersion,
            @NotBlank @Size(max = 255) String reason) {}

    // Link uses the origin Facility version; unlink uses the connection version.
    public record FacilityConnectionLink(
            @NotBlank @JsonDeserialize(using = DecimalText.class) String peerFacilityId,
            @NotBlank @JsonDeserialize(using = DecimalText.class) String expectedVersion,
            @NotBlank @Size(max = 255) String reason) {}

    public record FacilityUnlink(
            @NotBlank @JsonDeserialize(using = DecimalText.class) String expectedVersion,
            @NotBlank @Size(max = 255) String reason) {}
}
