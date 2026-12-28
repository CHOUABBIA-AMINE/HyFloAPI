/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : FacilityManagementResponses
 * @CreatedOn   : 12-12-2026
 * @UpdatedOn   : 12-16-2026
 *
 * @Type        : Class
 * @Layer       : Response
 * @Module      : Modules / Engineering / Assets
 * @Package     : dz.sh.hyflo.modules.engineering.assets.api.response
 *
 * @Description : Exposes bounded facility records and minimal write acknowledgments.
 */

package dz.sh.hyflo.modules.engineering.assets.api.response;

import java.time.LocalDate;
import java.util.List;

public final class FacilityManagementResponses {
    private FacilityManagementResponses() {}

    public record CommandResult(String facilityId, String version, String associationId) {}
    @io.swagger.v3.oas.annotations.media.Schema(name = "FacilityLookupEntry")
    public record LookupEntry(String id, String code, String label, Boolean active, String countryId, String categoryId,
            String categoryCode, String categoryLabel, Boolean station, String markerKind,
            @io.swagger.v3.oas.annotations.media.Schema(nullable = true, requiredMode = io.swagger.v3.oas.annotations.media.Schema.RequiredMode.REQUIRED)
            @com.fasterxml.jackson.annotation.JsonInclude(com.fasterxml.jackson.annotation.JsonInclude.Include.ALWAYS)
            GraphicalSymbolResponse.SymbolRef graphicalSymbolRef) {}
    public record LocationDetail(String locationId, String nameAr, String nameFr, String nameEn, Double latitudeDeg,
            Double longitudeDeg, Double elevationM, String localityId, String localityLabel) {}
    public record FacilitySummary(String facilityId, String code, String name, String version, LookupEntry facilityType,
            LookupEntry assetStatus, String locationId, LocalDate decommissioningDate, LocalDate retirementDate) {}
    public record FacilityDetail(String facilityId, String code, String name, String version, String nominalCapacity,
            String capacityUnitCode, LocalDate installationDate, LocalDate commissioningDate,
            LocalDate decommissioningDate, LocalDate retirementDate,
            String ownerOrganizationUnitId, String ownerLabel, String managerOrganizationUnitId, String managerLabel,
            String supplierPartyId, String supplierLabel, String parentFacilityId, String parentLabel,
            LookupEntry facilityType, LookupEntry assetStatus, String locationId, LocationDetail location,
            String capacityUnitLabel) {}
    public record ProductEntry(String associationId, String facilityId, LookupEntry product) {}
    public record PartyEntry(String associationId, String facilityId, LookupEntry party, LookupEntry partyRole) {}
    public record ConnectionEntry(String connectionId, String version, FacilitySummary peer) {}
    public record ConnectionPage(List<ConnectionEntry> items, String nextAfterId) {}
    public record ConnectionCommandResult(String facilityId, String facilityVersion,
            String connectionId, String connectionVersion) {}
    public record FacilityPage(List<FacilitySummary> items, String nextAfterId) {}
    public record EquipmentEntry(String installationId, String equipmentId, String equipmentVersion,
            String code, String name, LookupEntry equipmentType, LocalDate installationDate,
            LocalDate commissioningDate, LocalDate removalDate) {}
    public record EquipmentPage(List<EquipmentEntry> items, String nextAfterId) {}
    public record ChildPage(List<FacilitySummary> items, String nextAfterId) {}
    public record ProductPage(List<ProductEntry> items, String nextAfterId) {}
    public record PartyPage(List<PartyEntry> items, String nextAfterId) {}
    public record LookupPage(List<LookupEntry> items, String nextAfterId) {}
    /** Summary for the independent, authorized Facility register. */
    @io.swagger.v3.oas.annotations.media.Schema(name = "FacilityRegisterEntry")
    public record FacilityRegisterEntry(String id, String code, String name,
            LookupEntry facilityType, LookupEntry assetStatus,
            LookupEntry ownerOrganizationUnit, LookupEntry managerOrganizationUnit,
            String locality) {}
    /** OpenAPI schema for the corresponding typed register response. */
    public record FacilityRegisterPage(List<FacilityRegisterEntry> content, int page, int size,
            long totalElements, long totalPages, boolean first, boolean last) {}
}
