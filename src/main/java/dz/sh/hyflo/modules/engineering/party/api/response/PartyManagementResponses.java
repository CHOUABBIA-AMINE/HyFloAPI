/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : PartyManagementResponses
 * @CreatedOn   : 12-12-2026
 * @UpdatedOn   : 12-12-2026
 *
 * @Type        : Class
 * @Layer       : Response
 * @Module      : Modules / Engineering / Party
 * @Package     : dz.sh.hyflo.modules.engineering.party.api.response
 *
 * @Description : Exposes recorded Party values and bounded read pages.
 */

package dz.sh.hyflo.modules.engineering.party.api.response;

import java.time.LocalDate;
import java.util.List;

public final class PartyManagementResponses {
    private PartyManagementResponses() {}

    public record PartyRecord(
            long id,
            String code,
            String legalName,
            String tradeName,
            String shortName,
            String registrationNumber,
            String taxIdentifier,
            Long countryId,
            long partyTypeId,
            String partyTypeCode,
            String partyTypeLabel,
            long partyStatusId,
            String partyStatusCode,
            String partyStatusLabel) {}

    public record PartyRecordPage(List<PartyRecord> items, Long nextAfterId) {}

    public record AddressRecord(
            long id,
            long partyId,
            String address,
            String postalCode,
            boolean primaryAddress,
            Long countryId,
            Long localityId) {}

    public record AddressRecordPage(List<AddressRecord> items, Long nextAfterId) {}

    public record ContactRecord(
            long id,
            long partyId,
            String contactTypeCode,
            String value,
            boolean primaryContact) {}

    public record ContactRecordPage(List<ContactRecord> items, Long nextAfterId) {}

    public record RoleAssignmentRecord(
            long id,
            long partyId,
            long partyRoleId,
            String partyRoleCode,
            String partyRoleLabel,
            LocalDate validFrom,
            LocalDate validTo) {}

    public record RoleAssignmentRecordPage(List<RoleAssignmentRecord> items, Long nextAfterId) {}

    public record LookupEntry(
            long id,
            String code,
            String label,
            boolean active,
            Long countryId) {}

    public record LookupEntryPage(List<LookupEntry> items, Long nextAfterId) {}
}
