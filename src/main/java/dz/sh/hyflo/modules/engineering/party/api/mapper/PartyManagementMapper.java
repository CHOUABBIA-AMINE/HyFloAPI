/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : PartyManagementMapper
 * @CreatedOn   : 12-12-2026
 * @UpdatedOn   : 12-12-2026
 *
 * @Type        : Class
 * @Layer       : Mapper
 * @Module      : Modules / Engineering / Party
 * @Package     : dz.sh.hyflo.modules.engineering.party.api.mapper
 *
 * @Description : Maps scalar Party projections to the HTTP contract.
 */

package dz.sh.hyflo.modules.engineering.party.api.mapper;

import dz.sh.hyflo.modules.engineering.party.api.response.PartyManagementResponses.*;
import dz.sh.hyflo.modules.engineering.party.application.service.PartyManagementService.*;

public final class PartyManagementMapper {
    private PartyManagementMapper() {}

    public static PartyRecord partyRecord(PartyRecordView row) {
        return new PartyRecord(row.id(),
                row.code(),
                row.legalName(),
                row.tradeName(),
                row.shortName(),
                row.registrationNumber(),
                row.taxIdentifier(),
                row.countryId(),
                row.partyTypeId(),
                row.partyTypeCode(),
                row.partyTypeLabel(),
                row.partyStatusId(),
                row.partyStatusCode(),
                row.partyStatusLabel());
    }

    public static PartyRecordPage partyRecordPage(Page<PartyRecordView> page) {
        return new PartyRecordPage(page.items().stream().map(PartyManagementMapper::partyRecord).toList(), page.nextAfterId());
    }

    public static AddressRecord addressRecord(AddressRecordView row) {
        return new AddressRecord(row.id(),
                row.partyId(),
                row.address(),
                row.postalCode(),
                row.primaryAddress(),
                row.countryId(),
                row.localityId());
    }

    public static AddressRecordPage addressRecordPage(Page<AddressRecordView> page) {
        return new AddressRecordPage(page.items().stream().map(PartyManagementMapper::addressRecord).toList(), page.nextAfterId());
    }

    public static ContactRecord contactRecord(ContactRecordView row) {
        return new ContactRecord(row.id(),
                row.partyId(),
                row.contactTypeCode(),
                row.value(),
                row.primaryContact());
    }

    public static ContactRecordPage contactRecordPage(Page<ContactRecordView> page) {
        return new ContactRecordPage(page.items().stream().map(PartyManagementMapper::contactRecord).toList(), page.nextAfterId());
    }

    public static RoleAssignmentRecord roleAssignmentRecord(RoleAssignmentRecordView row) {
        return new RoleAssignmentRecord(row.id(),
                row.partyId(),
                row.partyRoleId(),
                row.partyRoleCode(),
                row.partyRoleLabel(),
                row.validFrom(),
                row.validTo());
    }

    public static RoleAssignmentRecordPage roleAssignmentRecordPage(Page<RoleAssignmentRecordView> page) {
        return new RoleAssignmentRecordPage(page.items().stream().map(PartyManagementMapper::roleAssignmentRecord).toList(), page.nextAfterId());
    }

    public static LookupEntry lookupEntry(LookupEntryView row) {
        return new LookupEntry(row.id(),
                row.code(),
                row.label(),
                row.active(),
                row.countryId());
    }

    public static LookupEntryPage lookupEntryPage(Page<LookupEntryView> page) {
        return new LookupEntryPage(page.items().stream().map(PartyManagementMapper::lookupEntry).toList(), page.nextAfterId());
    }
}
