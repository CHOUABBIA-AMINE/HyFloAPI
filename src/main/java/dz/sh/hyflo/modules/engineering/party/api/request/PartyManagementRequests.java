/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : PartyManagementRequests
 * @CreatedOn   : 12-12-2026
 * @UpdatedOn   : 12-12-2026
 *
 * @Type        : Class
 * @Layer       : Request
 * @Module      : Modules / Engineering / Party
 * @Package     : dz.sh.hyflo.modules.engineering.party.api.request
 *
 * @Description : Defines validated requests for external counterparty management.
 */

package dz.sh.hyflo.modules.engineering.party.api.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public final class PartyManagementRequests {
    private PartyManagementRequests() {}

    public record PartyCreate(
            @NotBlank @Size(max = 64) String code,
            @NotBlank @Size(max = 160) String legalName,
            @Size(max = 160) String tradeName,
            @Size(max = 160) String shortName,
            @Size(max = 160) String registrationNumber,
            @Size(max = 160) String taxIdentifier,
            @Positive Long countryId,
            @Positive long partyTypeId,
            @Positive long partyStatusId,
            @NotBlank @Size(max = 255) String reason) {}

    public record PartyAmend(
            @NotBlank @Size(max = 160) String legalName,
            @Size(max = 160) String tradeName,
            @Size(max = 160) String shortName,
            @Size(max = 160) String registrationNumber,
            @Size(max = 160) String taxIdentifier,
            @Positive Long countryId,
            @Positive long partyTypeId,
            @NotBlank @Size(max = 255) String reason) {}

    public record PartyStatusChange(
            @Positive long partyStatusId,
            @NotBlank @Size(max = 255) String reason) {}

    public record AddressChange(
            @NotBlank @Size(max = 1000) String address,
            @Size(max = 64) String postalCode,
            @NotNull Boolean primaryAddress,
            @Positive Long countryId,
            @Positive Long localityId,
            @NotBlank @Size(max = 255) String reason) {}

    public record ContactChange(
            @NotBlank @Size(max = 64) String contactTypeCode,
            @NotBlank @Size(max = 254) String value,
            @NotNull Boolean primaryContact,
            @NotBlank @Size(max = 255) String reason) {}

    public record RoleAssignmentCreate(
            @Positive long partyRoleId,
            @NotNull LocalDate validFrom,
            LocalDate validTo,
            @NotBlank @Size(max = 255) String reason) {}

    public record RoleAssignmentEnd(
            @NotNull LocalDate validTo,
            @NotBlank @Size(max = 255) String reason) {}
}
