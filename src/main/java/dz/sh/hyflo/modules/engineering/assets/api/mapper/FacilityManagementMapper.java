/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : FacilityManagementMapper
 * @CreatedOn   : 12-12-2026
 * @UpdatedOn   : 12-16-2026
 *
 * @Type        : Class
 * @Layer       : Mapper
 * @Module      : Modules / Engineering / Assets
 * @Package     : dz.sh.hyflo.modules.engineering.assets.api.mapper
 *
 * @Description : Validates management selectors and maps admitted scalar projections.
 */

package dz.sh.hyflo.modules.engineering.assets.api.mapper;

import dz.sh.hyflo.modules.engineering.assets.api.request.FacilityManagementRequests.*;
import dz.sh.hyflo.modules.engineering.assets.api.response.FacilityManagementResponses.*;
import dz.sh.hyflo.modules.engineering.assets.api.response.GraphicalSymbolResponse;
import dz.sh.hyflo.modules.engineering.assets.application.service.FacilityManagementService.*;
import dz.sh.hyflo.modules.foundation.reference.application.service.LocationService.FacilityPoint;
import java.math.BigDecimal;

public final class FacilityManagementMapper {
    private FacilityManagementMapper() {}

    public static long id(String value) {
        if (value == null || !value.matches("[1-9][0-9]{0,18}")) throw new IllegalArgumentException();
        return Long.parseLong(value);
    }

    public static Long optional(String value) { return value == null ? null : id(value); }
    public static long cursor(String value) { return "0".equals(value) ? 0 : id(value); }

    // Null means legacy request; zero explicitly asserts no current parent.
    public static Long expectedCurrentParent(FacilityParent request) {
        return request.expectedCurrentParentId() == null ? null : cursor(request.expectedCurrentParentId());
    }

    private static String text(Long value) { return value == null ? null : value.toString(); }
    private static String key(Ref ref) { return ref == null ? null : text(ref.id()); }
    private static String label(Ref ref) { return ref == null ? null : ref.label(); }

    private static BigDecimal capacity(String value) {
        if (value == null) return null;
        if (!value.matches("[0-9]{1,13}(?:[.][0-9]{1,6})?")) throw new IllegalArgumentException();
        return new BigDecimal(value);
    }

    public static Profile profile(FacilityCreate request) {
        return new Profile(request.name(), capacity(request.nominalCapacity()), request.installationDate(),
                request.commissioningDate(), optional(request.managerOrganizationUnitId()),
                optional(request.supplierPartyId()), id(request.facilityTypeId()));
    }

    public static Profile profile(FacilityProfile request) {
        return new Profile(request.name(), capacity(request.nominalCapacity()), request.installationDate(),
                request.commissioningDate(), optional(request.managerOrganizationUnitId()),
                optional(request.supplierPartyId()), id(request.facilityTypeId()));
    }

    public static FacilityPoint point(Replacement p) {
        return p == null ? null : new FacilityPoint(p.nameAr(), p.nameFr(), p.nameEn(), p.latitudeDeg(),
                p.longitudeDeg(), p.elevationM(), optional(p.localityId()));
    }

    public static CommandResult result(Result r) {
        return new CommandResult(text(r.facilityId()), text(r.version()), text(r.associationId()));
    }

    private static LookupEntry lookup(Ref r) {
        return new LookupEntry(key(r), r.code(), r.label(), r.active(), text(r.countryId()), text(r.categoryId()),
                r.categoryCode(), r.categoryLabel(), r.station(), r.markerKind(), GraphicalSymbolResponse.reference(r.graphicalSymbolRef()));
    }

    private static FacilitySummary summary(Summary s) {
        return new FacilitySummary(text(s.facilityId()), s.code(), s.name(),
                text(s.version()), lookup(s.type()), lookup(s.status()), text(s.locationId()),
                s.decommissioningDate(), s.retirementDate());
    }

    public static FacilityPage facilities(Page<Summary> page) {
        return new FacilityPage(page.items().stream().map(FacilityManagementMapper::summary).toList(),
                text(page.nextAfterId()));
    }

    public static ChildPage children(Page<Summary> page) {
        return new ChildPage(page.items().stream().map(FacilityManagementMapper::summary).toList(),
                text(page.nextAfterId()));
    }

    public static ConnectionPage connections(Page<ConnectionLink> page) {
        return new ConnectionPage(page.items().stream().map(r -> new ConnectionEntry(
                text(r.connectionId()), text(r.version()), summary(r.peer()))).toList(),
                text(page.nextAfterId()));
    }

    public static ConnectionCommandResult connectionResult(ConnectionResult r) {
        return new ConnectionCommandResult(text(r.facilityId()), text(r.facilityVersion()),
                text(r.connectionId()), text(r.connectionVersion()));
    }

    public static FacilityDetail detail(Detail d) {
        var s = d.summary();
        var p = d.location();
        var location = p == null ? null : new LocationDetail(text(s.locationId()), p.nameAr(), p.nameFr(), p.nameEn(),
                p.latitudeDeg(), p.longitudeDeg(), p.elevationM(), text(p.localityId()), d.localityLabel());
        return new FacilityDetail(text(s.facilityId()), s.code(), s.name(), text(s.version()),
                d.nominalCapacity() == null ? null : d.nominalCapacity().toPlainString(), d.capacityUnitCode(),
                d.installationDate(), d.commissioningDate(), s.decommissioningDate(), s.retirementDate(),
                key(d.owner()), label(d.owner()), key(d.manager()), label(d.manager()), key(d.supplier()),
                label(d.supplier()), key(d.parent()), label(d.parent()), lookup(s.type()), lookup(s.status()),
                text(s.locationId()), location, d.capacityUnitLabel());
    }

    public static LookupPage lookups(Page<Ref> page) {
        return new LookupPage(page.items().stream().map(FacilityManagementMapper::lookup).toList(), text(page.nextAfterId()));
    }

    public static EquipmentPage equipment(Page<EquipmentLink> page) {
        return new EquipmentPage(page.items().stream().map(r -> new EquipmentEntry(
                text(r.installationId()), text(r.equipmentId()), text(r.equipmentVersion()),
                r.code(), r.name(), lookup(r.equipmentType()), r.installationDate(),
                r.commissioningDate(), r.removalDate())).toList(), text(page.nextAfterId()));
    }

    public static ProductPage products(Page<ProductLink> page) {
        return new ProductPage(page.items().stream().map(r -> new ProductEntry(text(r.associationId()), text(r.facilityId()),
                lookup(r.product()))).toList(), text(page.nextAfterId()));
    }

    public static PartyPage parties(Page<PartyLink> page) {
        return new PartyPage(page.items().stream().map(r -> new PartyEntry(text(r.associationId()), text(r.facilityId()),
                lookup(r.party()), lookup(r.role()))).toList(), text(page.nextAfterId()));
    }

    public static dz.sh.hyflo.modules.engineering.assets.api.response.FacilityManagementResponses.FacilityRegisterEntry response(
            dz.sh.hyflo.modules.engineering.assets.application.service.FacilityManagementService.FacilityRegisterEntry entry) {
        return new dz.sh.hyflo.modules.engineering.assets.api.response.FacilityManagementResponses.FacilityRegisterEntry(
                text(entry.id()), entry.code(), entry.name(),
                lookup(entry.facilityType()), lookup(entry.assetStatus()),
                entry.ownerOrganizationUnit() == null ? null : lookup(entry.ownerOrganizationUnit()),
                entry.managerOrganizationUnit() == null ? null : lookup(entry.managerOrganizationUnit()),
                entry.locality());
    }
}
