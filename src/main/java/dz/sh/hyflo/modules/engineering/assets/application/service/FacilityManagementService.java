/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : FacilityManagementService
 * @CreatedOn   : 12-12-2026
 * @UpdatedOn   : 12-16-2026
 *
 * @Type        : Class
 * @Layer       : Application Service
 * @Module      : Modules / Engineering / Assets
 * @Package     : dz.sh.hyflo.modules.engineering.assets.application.service
 *
 * @Description : Manages company facilities, physical hierarchy and current references.
 */

package dz.sh.hyflo.modules.engineering.assets.application.service;

import dz.sh.hyflo.modules.coordination.audit.application.service.FacilityManagementAuditService;
import dz.sh.hyflo.modules.coordination.audit.application.service.FacilityManagementAuditService.Change;
import dz.sh.hyflo.modules.engineering.assets.domain.model.*;
import dz.sh.hyflo.modules.engineering.assets.infrastructure.persistence.repository.*;
import dz.sh.hyflo.modules.engineering.party.application.service.PartyFacilityReferenceService;
import dz.sh.hyflo.modules.foundation.identity.application.service.FacilityManagementAuthorizationService;
import dz.sh.hyflo.modules.foundation.identity.application.service.EquipmentManagementAuthorizationService;
import dz.sh.hyflo.modules.foundation.identity.application.service.SessionAuthenticationService.CurrentIdentity;
import dz.sh.hyflo.modules.foundation.organization.application.service.OrganizationUnitScopeService;
import dz.sh.hyflo.modules.foundation.reference.application.service.LocationService;
import dz.sh.hyflo.modules.foundation.reference.application.service.LocationService.FacilityPoint;
import dz.sh.hyflo.modules.foundation.reference.application.service.PartyGeographyService;
import dz.sh.hyflo.modules.foundation.reference.application.service.ProductService;
import dz.sh.hyflo.kernel.pagination.RegisterPageQuery;
import dz.sh.hyflo.kernel.pagination.RegisterPageResult;
import org.springframework.data.domain.Sort;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import java.math.BigDecimal;
import dz.sh.hyflo.modules.engineering.assets.application.service.EquipmentPlacementDependencyService;
import dz.sh.hyflo.modules.engineering.assets.application.service.EquipmentPlacementDependencyService.Bounds;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.*;
import java.util.function.Function;
import java.util.function.ToLongFunction;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(isolation = Isolation.READ_COMMITTED)
public class FacilityManagementService {
    private static final PageRequest WINDOW = PageRequest.of(0, 101);
    private final FacilityManagementAuthorizationService access;
    private final EquipmentManagementAuthorizationService equipmentAccess;
    private final EquipmentInstallationRepository installations;
    private final FacilityManagementAuditService audit;
    private final OrganizationUnitScopeService organization;
    private final PartyFacilityReferenceService counterparties;
    private final LocationService locations;
    private final PartyGeographyService geography;
    private final ProductService products;
    private final FacilityRepository facilities;
    private final FacilityTypeRepository types;
    private final AssetStatusRepository statuses;
    private final FacilityProductRepository productLinks;
    private final FacilityPartyRepository partyLinks;
    private final FacilityConnectionRepository connectionLinks;
    private final EquipmentPlacementDependencyService dependencies;
    private final EntityManager persistence;

    public record Scope(CurrentIdentity user, long company) {}
    public record Revision(long expectedVersion, String reason) {}
    public record Profile(String name, BigDecimal nominalCapacity, LocalDate installationDate,
            LocalDate commissioningDate, Long managerOrganizationUnitId, Long supplierPartyId, long facilityTypeId) {}
    public record Result(long facilityId, long version, Long associationId) {}
    public record Page<T>(List<T> items, Long nextAfterId) {}
    public record Ref(long id, String code, String label, Boolean active, Long countryId,
            Long categoryId, String categoryCode, String categoryLabel, Boolean station, String markerKind, FacilityClassificationService.SymbolRef graphicalSymbolRef) {
        static Ref basic(long id, String code, String label, Boolean active) {
            return new Ref(id, code, label, active, null, null, null, null, null, null, null);
        }
    }
    public record Summary(long facilityId, String code, String name, long version, Ref type, Ref status,
            Long locationId, LocalDate decommissioningDate, LocalDate retirementDate) {}
    public record FacilityRegisterFilters(Long ownerId, Long managerId, Long facilityTypeId, Long statusId,
            Long localityId) {
        public FacilityRegisterFilters(Long ownerId, Long managerId, Long facilityTypeId, Long statusId) {
            this(ownerId, managerId, facilityTypeId, statusId, null);
        }
    }
    public record FacilityRegisterEntry(long id, String code, String name, Ref facilityType, Ref assetStatus,
            Ref ownerOrganizationUnit, Ref managerOrganizationUnit, String locality) {}
    public record Detail(Summary summary, BigDecimal nominalCapacity, LocalDate installationDate, LocalDate commissioningDate,
            Ref owner, Ref manager, Ref supplier, Ref parent, FacilityPoint location,
            String localityLabel, String capacityUnitCode, String capacityUnitLabel) {}
    public record EquipmentLink(long installationId, long equipmentId, long equipmentVersion, String code, String name,
            Ref equipmentType, LocalDate installationDate, LocalDate commissioningDate, LocalDate removalDate) {}
    public record ProductLink(long associationId, long facilityId, Ref product) {}
    public record PartyLink(long associationId, long facilityId, Ref party, Ref role) {}

    public record ConnectionLink(long connectionId, long version, Summary peer) {}
    public record ConnectionResult(long facilityId, long facilityVersion, long connectionId, Long connectionVersion) {}

    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public RegisterPageResult<FacilityRegisterEntry> facilityRegister(Scope scope, RegisterPageQuery query,
            FacilityRegisterFilters filters, Locale locale) {
        access.read(scope.user(), scope.company());
        var admitted = owners(scope);
        Objects.requireNonNull(filters, "filters");
        if (!Set.of("code", "name", "id", "type", "status").contains(query.sortField()) || query.offset() > Integer.MAX_VALUE)
            throw new IllegalArgumentException("Unsupported register sort or offset");
        String path = switch (query.sortField()) {
            case "type" -> "facilityType.code";
            case "status" -> "assetStatus.code";
            default -> query.sortField();
        };
        var sort = Sort.by(Sort.Direction.valueOf(query.sortDirection().name()), path);
        if (!query.sortField().equals("id")) sort = sort.and(Sort.by("id"));
        for (Long id : new Long[] {filters.ownerId(), filters.managerId(), filters.facilityTypeId(),
                filters.statusId(), filters.localityId()}) {
            if (id != null && id <= 0) throw new IllegalArgumentException("Invalid register filter ID");
        }
        if (filters.ownerId() != null && !admitted.contains(filters.ownerId())) throw denied();
        if (filters.managerId() != null && (!admitted.contains(filters.managerId())
                || organization.recordedUnit(scope.company(), filters.managerId(), today()) == null)) throw denied();
        var pageable = PageRequest.of(query.page(), query.size(), sort);
        String pattern = "%" + prefix(query.search());
        org.springframework.data.domain.Page<Facility> rows;
        if (filters.localityId() == null) {
            rows = facilities.registerPage(admitted, filters.ownerId(), filters.managerId(),
                    filters.facilityTypeId(), filters.statusId(), pattern, pageable);
        } else {
            rows = facilities.registerPageByLocality(admitted, filters.ownerId(), filters.managerId(),
                    filters.facilityTypeId(), filters.statusId(), pattern, filters.localityId(), pageable);
        }
        var locationIds = new HashSet<Long>();
        for (var row : rows.getContent()) {
            if (row.getLocationId() != null) locationIds.add(row.getLocationId());
        }
        String language = Set.of("en", "fr", "ar").contains(locale.getLanguage()) ? locale.getLanguage() : "en";
        Map<Long, String> localityLabels = new java.util.HashMap<>();
        var batch = new HashSet<Long>();
        for (Long locationId : locationIds) {
            batch.add(locationId);
            if (batch.size() == LocationService.LOCATION_BATCH_LIMIT) {
                localityLabels.putAll(locations.recordedLocalityLabels(batch, language));
                batch.clear();
            }
        }
        if (!batch.isEmpty()) localityLabels.putAll(locations.recordedLocalityLabels(batch, language));
        var unitIds = new HashSet<Long>();
        for (var row : rows.getContent()) {
            unitIds.add(row.getOwnerOrganizationUnitId());
            if (row.getManagerOrganizationUnitId() != null && admitted.contains(row.getManagerOrganizationUnitId()))
                unitIds.add(row.getManagerOrganizationUnitId());
        }
        var units = organization.recordedUnits(scope.company(), unitIds, today());
        var items = rows.getContent().stream().map(row -> new FacilityRegisterEntry(
                row.getId(), row.getCode(), row.getName(), type(row.getFacilityType(), locale),
                status(row.getAssetStatus(), locale), registerUnit(locale, units.get(row.getOwnerOrganizationUnitId())),
                row.getManagerOrganizationUnitId() != null && admitted.contains(row.getManagerOrganizationUnitId())
                        ? registerUnit(locale, units.get(row.getManagerOrganizationUnitId())) : null,
                row.getLocationId() == null ? null : localityLabels.get(row.getLocationId()))).toList();
        return new RegisterPageResult<>(items, query.page(), query.size(), rows.getTotalElements());
    }
    private static Ref registerUnit(Locale locale, OrganizationUnitScopeService.FacilityUnit row) {
        if (row == null) throw denied();
        return Ref.basic(row.id(), row.code(), label(locale, null, row.ar(), row.fr(), row.en()), true);
    }

    private static LocalDate today() { return LocalDate.now(ZoneOffset.UTC); }
    private static AccessDeniedException denied() { return new AccessDeniedException("Access denied"); }
    private static IllegalStateException conflict() { return new IllegalStateException("Facility conflict"); }

    private static String label(Locale locale, String code, String ar, String fr, String en) {
        String preferred = switch (locale.getLanguage()) {
            case "ar" -> ar;
            case "fr" -> fr;
            default -> en;
        };
        for (var value : new String[] {preferred, en, fr, ar})
            if (value != null && !value.isBlank()) return value;
        return code;
    }

    private static String prefix(String search) {
        String value = search == null ? "" : search.strip().toLowerCase(Locale.ROOT);
        if (value.length() > 160) throw new IllegalArgumentException();
        return value.replace("!", "!!").replace("%", "!%").replace("_", "!_") + "%";
    }

    private static <T, V> Page<V> page(List<T> rows, ToLongFunction<T> id, Function<T, V> convert) {
        return page(rows, id, convert, 100);
    }

    private static <T, V> Page<V> page(List<T> rows, ToLongFunction<T> id, Function<T, V> convert, int limit) {
        return new Page<>(rows.stream().limit(limit).map(convert).toList(),
                rows.size() > limit ? id.applyAsLong(rows.get(limit - 1)) : null);
    }

    private Set<Long> owners(Scope scope) {
        var ids = organization.eligibleOperatingOwnerIds(scope.company(), today());
        if (ids.isEmpty()) throw denied();
        return ids;
    }

    private Facility read(Scope scope, long id) {
        access.read(scope.user(), scope.company());
        var ids = owners(scope);
        return facilities.findById(id).filter(f -> ids.contains(f.getOwnerOrganizationUnitId()))
                .orElseThrow(FacilityManagementService::denied);
    }

    private static Ref type(FacilityType r, Locale locale) {
        var c = r.getFacilityCategory();
        return new Ref(r.getId(), r.getCode(), label(locale, r.getCode(), r.getNameAr(), r.getNameFr(), r.getNameEn()),
                r.isActive(), null, c == null ? null : c.getId(), c == null ? null : c.getCode(),
                c == null ? null : label(locale, c.getCode(), c.getNameAr(), c.getNameFr(), c.getNameEn()),
                r.isStation(), r.getMarkerKind(), FacilityClassificationService.activeSymbolRef(r));
    }

    private static Ref status(AssetStatus r, Locale locale) {
        return Ref.basic(r.getId(), r.getCode(), label(locale, r.getCode(), r.getNameAr(), r.getNameFr(), r.getNameEn()), r.isActive());
    }

    private static Summary summary(Facility f, Locale locale) {
        return new Summary(f.getId(), f.getCode(), f.getName(), f.getVersion(), type(f.getFacilityType(), locale),
                status(f.getAssetStatus(), locale), f.getLocationId(), f.getDecommissioningDate(), f.getRetirementDate());
    }

    private Ref unit(Scope scope, Long id, Locale locale) {
        if (id == null) return null;
        var r = organization.recordedUnit(scope.company(), id, today());
        return r == null ? Ref.basic(id, null, null, null)
                : Ref.basic(id, r.code(), label(locale, null, r.ar(), r.fr(), r.en()), true);
    }

    private Ref party(Long id) {
        if (id == null) return null;
        var p = counterparties.party(id);
        return Ref.basic(id, p == null ? null : p.code(), p == null ? null : p.legalName(), null);
    }

    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public Page<Summary> list(Scope scope, long after, String search, int limit, Locale locale) {
        access.read(scope.user(), scope.company());
        if (limit < 1 || limit > 100) throw new IllegalArgumentException("Invalid facility page limit");
        return page(facilities.managementPage(owners(scope), after, prefix(search), PageRequest.of(0, limit + 1)),
                Facility::getId, row -> summary(row, locale), limit);
    }

    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public Detail detail(Scope scope, long id, Locale locale) {
        var f = read(scope, id);
        var parent = f.getParentFacility();
        Ref parentRef = null;
        if (parent != null) {
            if (!owners(scope).contains(parent.getOwnerOrganizationUnitId())) throw denied();
            parentRef = Ref.basic(parent.getId(), parent.getCode(), parent.getName(), null);
        }
        Long locationId = f.getLocationId();
        FacilityPoint point = locationId == null ? null : locations.facilityPoint(locationId);
        String localityLabel = null;
        if (point != null && point.localityId() != null) {
            String language = locale.getLanguage();
            if (!Set.of("en", "fr", "ar").contains(language)) language = "en";
            localityLabel = locations.recordedLocalityLabels(Set.of(locationId), language).get(locationId);
        }
        return new Detail(summary(f, locale), f.getNominalCapacity(), f.getInstallationDate(), f.getCommissioningDate(),
                unit(scope, f.getOwnerOrganizationUnitId(), locale), unit(scope, f.getManagerOrganizationUnitId(), locale),
                party(f.getSupplierPartyId()), parentRef, point, localityLabel, Facility.CAPACITY_UNIT_CODE, "m³/h");
    }

    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public Page<Summary> children(Scope scope, long id, long after, int limit, Locale locale) {
        read(scope, id);
        var admitted = owners(scope);
        if (facilities.existsByParentFacilityIdAndOwnerOrganizationUnitIdNotIn(id, admitted)) throw denied();
        if (after < 0 || limit < 1 || limit > 100) throw new IllegalArgumentException("Invalid facility page selector");
        return page(facilities.managementChildrenPage(id, admitted, after, PageRequest.of(0, limit + 1)),
                Facility::getId, row -> summary(row, locale), limit);
    }

    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public Page<EquipmentLink> equipment(Scope scope, long id, LocalDate asOfDate, long after, int limit, Locale locale) {
        read(scope, id);
        equipmentAccess.read(scope.user(), scope.company());
        var admitted = owners(scope);
        if (asOfDate == null || after < 0 || limit < 1 || limit > 100)
            throw new IllegalArgumentException("Invalid equipment page selector");
        if (installations.existsFacilityCompositionOutsideOwnerScope(id, asOfDate, admitted)) throw denied();
        var rows = installations.findFacilityCompositionInstallations(id, asOfDate, after, PageRequest.of(0, limit + 1));
        return page(rows, EquipmentInstallation::getId, row -> {
            var e = row.getEquipment();
            if (!admitted.contains(e.getOwnerOrganizationUnitId())) throw denied();
            var t = e.getEquipmentType();
            return new EquipmentLink(row.getId(), e.getId(), e.getVersion(), e.getCode(), e.getName(),
                    Ref.basic(t.getId(), t.getCode(), label(locale, t.getCode(), t.getNameAr(), t.getNameFr(), t.getNameEn()), t.isActive()),
                    row.getInstallationDate(), row.getCommissioningDate(), row.getRemovalDate());
        }, limit);
    }

    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public Page<ProductLink> products(Scope scope, long id, long after, Locale locale) {
        read(scope, id);
        return page(productLinks.findByFacilityIdAndIdGreaterThanOrderById(id, after, WINDOW), FacilityProduct::getId, link -> {
            var r = products.recordedProduct(link.getProductId());
            return new ProductLink(link.getId(), id, r == null ? Ref.basic(link.getProductId(), null, null, null)
                    : Ref.basic(r.id(), r.code(), label(locale, r.code(), r.ar(), r.fr(), r.en()), r.active()));
        });
    }

    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public Page<PartyLink> parties(Scope scope, long id, long after, Locale locale) {
        read(scope, id);
        return page(partyLinks.findByFacilityIdAndIdGreaterThanOrderById(id, after, WINDOW), FacilityParty::getId, link -> {
            var r = counterparties.role(link.getPartyRoleId());
            return new PartyLink(link.getId(), id, party(link.getPartyId()), r == null
                    ? Ref.basic(link.getPartyRoleId(), null, null, null)
                    : Ref.basic(r.id(), r.code(), label(locale, r.code(), r.ar(), r.fr(), r.en()), r.active()));
        });
    }

    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public Page<Ref> lookups(Scope scope, String catalog, long after, String search, Long country, Locale locale) {
        access.read(scope.user(), scope.company());
        if ((country != null && !"localities".equals(catalog))
                || (search != null && !Set.of("owners", "parties").contains(catalog))) throw new IllegalArgumentException();
        List<Ref> entries = switch (catalog) {
            case "owners" -> organization.facilityUnits(scope.company(), today(), after, prefix(search)).stream()
                    .map(r -> Ref.basic(r.id(), r.code(), label(locale, r.code(), r.ar(), r.fr(), r.en()), true)).toList();
            case "facility-types" -> types.findByActiveTrueAndIdGreaterThanOrderById(after, WINDOW).stream()
                    .map(r -> type(r, locale)).toList();
            case "asset-statuses" -> statuses.findByActiveTrueAndIdGreaterThanOrderById(after, WINDOW).stream()
                    .map(r -> status(r, locale)).toList();
            case "products" -> products.facilityProducts(after).stream()
                    .map(r -> Ref.basic(r.id(), r.code(), label(locale, r.code(), r.ar(), r.fr(), r.en()), r.active())).toList();
            case "parties" -> counterparties.parties(after, prefix(search)).stream()
                    .map(r -> Ref.basic(r.id(), r.code(), r.legalName(), null)).toList();
            case "party-roles" -> counterparties.roles(after).stream()
                    .map(r -> Ref.basic(r.id(), r.code(), label(locale, r.code(), r.ar(), r.fr(), r.en()), r.active())).toList();
            case "countries", "localities" -> ("countries".equals(catalog)
                    ? geography.countries(after) : geography.localities(after, country)).stream()
                    .map(r -> new Ref(r.id(), r.code(), label(locale, r.code(), r.ar(), r.fr(), r.en()), true,
                            r.countryId(), null, null, null, null, null, null)).toList();
            default -> throw new IllegalArgumentException();
        };
        return page(entries, Ref::id, Function.identity());
    }

    private void requireUnit(Scope scope, Long id) {
        if (id != null && !organization.lockFacilityUnit(scope.company(), id, today())) throw denied();
    }

    private Facility locked(Scope scope, long id) {
        var f = facilities.lockFacility(id).orElseThrow(FacilityManagementService::denied);
        requireUnit(scope, f.getOwnerOrganizationUnitId());
        return f;
    }

    private Facility begin(Scope scope, long id, Revision revision) {
        access.write(scope.user(), scope.company());
        var f = locked(scope, id);
        access.write(scope.user(), scope.company());
        if (revision.expectedVersion() != f.getVersion()) throw conflict();
        return f;
    }

    private Facility parent(Scope scope, Long id, Long child, boolean current) {
        Set<Long> seen = new HashSet<>();
        if (child != null) seen.add(child);
        Facility first = null;
        while (id != null) {
            if (!seen.add(id)) throw conflict();
            var row = locked(scope, id);
            if (first == null) {
                first = row;
                LocalDate day = today();
                if (current && ((row.getRetirementDate() != null && !row.getRetirementDate().isAfter(day))
                        || (row.getDecommissioningDate() != null && !row.getDecommissioningDate().isAfter(day))
                        || (row.getInstallationDate() != null && row.getInstallationDate().isAfter(day)))) throw conflict();
            }
            id = parentId(row);
        }
        return first;
    }

    private static Long parentId(Facility row) {
        return row.getParentFacility() == null ? null : row.getParentFacility().getId();
    }

    private FacilityType profileType(Scope scope, Facility old, Profile p) {
        if (old == null || !Objects.equals(old.getManagerOrganizationUnitId(), p.managerOrganizationUnitId()))
            requireUnit(scope, p.managerOrganizationUnitId());
        if (p.supplierPartyId() != null && (old == null || !p.supplierPartyId().equals(old.getSupplierPartyId())))
            counterparties.requireParty(p.supplierPartyId());
        if (old != null && old.getFacilityType().getId() == p.facilityTypeId()) return old.getFacilityType();
        return types.findForClassification(p.facilityTypeId()).filter(FacilityType::isActive)
                .orElseThrow(FacilityManagementService::conflict);
    }

    private AssetStatus eligibleStatus(long id) {
        return statuses.lockForFacility(id).filter(AssetStatus::isActive).orElseThrow(FacilityManagementService::conflict);
    }

    public Result create(Scope scope, String code, Profile p, long owner, long status, Long parent, String reason) {
        access.write(scope.user(), scope.company());
        requireUnit(scope, owner);
        var type = profileType(scope, null, p);
        var state = eligibleStatus(status);
        var container = parent(scope, parent, null, true);
        access.write(scope.user(), scope.company());
        var row = facilities.save(new Facility(code, p.name(), p.nominalCapacity(), p.installationDate(), p.commissioningDate(),
                null, null, null, owner, p.managerOrganizationUnitId(), p.supplierPartyId(), type, state, container));
        return finish(scope, row, "facility.create", reason, Map.of());
    }

    public Result profile(Scope scope, long id, Revision revision, Profile p) {
        var row = begin(scope, id, revision);
        var before = snapshot(row);
        var type = profileType(scope, row, p);
        access.write(scope.user(), scope.company());
        if (!Objects.equals(row.getInstallationDate(), p.installationDate())) {
            dependencies.check(owners(scope), row.getOwnerOrganizationUnitId(), id, null,
                    new Bounds(row.getInstallationDate(), row.getDecommissioningDate(), row.getRetirementDate()),
                    new Bounds(p.installationDate(), row.getDecommissioningDate(), row.getRetirementDate()), false, null, null, today());
        }
        row.amendProfile(p.name(), p.nominalCapacity(), p.installationDate(), p.commissioningDate(),
                p.managerOrganizationUnitId(), p.supplierPartyId(), type);
        return finish(scope, row, "facility.profile", revision.reason(), before);
    }

    public Result ownership(Scope scope, long id, Revision revision, long owner) {
        var row = begin(scope, id, revision);
        var before = snapshot(row);
        requireUnit(scope, owner);
        requireUnit(scope, row.getManagerOrganizationUnitId());
        parent(scope, parentId(row), id, false);
        if (facilities.existsByParentFacilityIdAndOwnerOrganizationUnitIdNotIn(id, owners(scope))) throw denied();
        access.write(scope.user(), scope.company());
        dependencies.check(owners(scope), owner, id, null,
                new Bounds(row.getInstallationDate(), row.getDecommissioningDate(), row.getRetirementDate()),
                new Bounds(row.getInstallationDate(), row.getDecommissioningDate(), row.getRetirementDate()), false, null, null, today());
        row.correctOwnership(owner);
        return finish(scope, row, "facility.ownership", revision.reason(), before);
    }

    public Result parent(Scope scope, long id, Revision revision, Long parentId) {
        return parent(scope, id, revision, parentId, null);
    }

    public Result parent(Scope scope, long id, Revision revision, Long parentId,
            Long expectedCurrentParentId) {
        var row = begin(scope, id, revision);
        Long currentParentId = parentId(row);
        // Authorize and lock the recorded ancestry, including on unlink.
        parent(scope, currentParentId, id, false);
        var container = parent(scope, parentId, id, !Objects.equals(currentParentId, parentId));
        access.write(scope.user(), scope.company());
        if (expectedCurrentParentId != null
                && expectedCurrentParentId.longValue() != (currentParentId == null ? 0L : currentParentId)) {
            throw conflict();
        }
        var before = snapshot(row);
        row.changeParent(container);
        return finish(scope, row, "facility.parent", revision.reason(), before);
    }

    public Result status(Scope scope, long id, Revision revision, long statusId) {
        var row = begin(scope, id, revision);
        var before = snapshot(row);
        var state = eligibleStatus(statusId);
        access.write(scope.user(), scope.company());
        row.changeStatus(state);
        return finish(scope, row, "facility.status", revision.reason(), before);
    }

    public Result lifecycle(Scope scope, long id, Revision revision, LocalDate decommission, LocalDate retire) {
        var row = begin(scope, id, revision);
        var before = snapshot(row);
        dependencies.check(owners(scope), row.getOwnerOrganizationUnitId(), id, null,
                new Bounds(row.getInstallationDate(), row.getDecommissioningDate(), row.getRetirementDate()),
                new Bounds(row.getInstallationDate(), decommission, retire), false, null, null, today());
        row.recordLifecycle(decommission, retire);
        return finish(scope, row, "facility.lifecycle", revision.reason(), before);
    }

    public Result location(Scope scope, long id, Revision revision, String mode, Long source, Long location, FacilityPoint point) {
        var row = begin(scope, id, revision);
        var before = snapshot(row);
        capturePoint(before, row.getLocationId());
        Long next;
        switch (mode) {
            case "CLEAR" -> {
                if (source != null || location != null || point != null) throw new IllegalArgumentException();
                next = null;
            }
            case "ASSIGN" -> {
                if (source == null || location == null || point != null) throw new IllegalArgumentException();
                if (!location.equals(locked(scope, source).getLocationId())) throw conflict();
                locations.requireShareable(location);
                next = location;
            }
            case "REPLACE" -> {
                if (point == null || source != null || location != null) throw new IllegalArgumentException();
                geography.validate(null, point.localityId());
                access.write(scope.user(), scope.company());
                next = locations.createFacilityPoint(point);
            }
            default -> throw new IllegalArgumentException();
        }
        access.write(scope.user(), scope.company());
        row.assignLocation(next);
        return finish(scope, row, "facility.location", revision.reason(), before);
    }

    public Result product(Scope scope, long id, Revision revision, long productId) {
        var row = begin(scope, id, revision);
        products.requireActiveProduct(productId);
        access.write(scope.user(), scope.company());
        var link = productLinks.save(new FacilityProduct(productId, row));
        return linked(scope, row, revision, link.getId(), productId, null, null, true);
    }

    public Result unlinkProduct(Scope scope, long id, Revision revision, long association) {
        var row = begin(scope, id, revision);
        var link = productLinks.findByFacilityIdAndId(id, association).orElseThrow(FacilityManagementService::denied);
        access.write(scope.user(), scope.company());
        productLinks.delete(link);
        return linked(scope, row, revision, association, link.getProductId(), null, null, false);
    }

    public Result party(Scope scope, long id, Revision revision, long partyId, long roleId) {
        var row = begin(scope, id, revision);
        counterparties.requireParty(partyId);
        counterparties.requireRole(roleId);
        access.write(scope.user(), scope.company());
        var link = partyLinks.save(new FacilityParty(partyId, roleId, row));
        return linked(scope, row, revision, link.getId(), null, partyId, roleId, true);
    }

    public Result unlinkParty(Scope scope, long id, Revision revision, long association) {
        var row = begin(scope, id, revision);
        var link = partyLinks.findByFacilityIdAndId(id, association).orElseThrow(FacilityManagementService::denied);
        access.write(scope.user(), scope.company());
        partyLinks.delete(link);
        return linked(scope, row, revision, association, null, link.getPartyId(), link.getPartyRoleId(), false);
    }

    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public Page<ConnectionLink> connections(Scope scope, long id, long after, Locale locale) {
        read(scope, id);
        var admitted = owners(scope);
        if (connectionLinks.existsOutsideOwnerScope(id, admitted)) throw denied();
        return page(connectionLinks.findPage(id, after, WINDOW), FacilityConnection::getId, link -> {
            var peer = link.peerOf(id);
            if (!admitted.contains(peer.getOwnerOrganizationUnitId())) throw denied();
            return new ConnectionLink(link.getId(), link.getVersion(), summary(peer, locale));
        });
    }

    private Facility lockConnectionEndpoints(Scope scope, long id, long peerId) {
        access.write(scope.user(), scope.company());
        var first = locked(scope, Math.min(id, peerId));
        var second = locked(scope, Math.max(id, peerId));
        // Revalidate both managed entities after acquiring the locks.
        persistence.refresh(first, LockModeType.PESSIMISTIC_WRITE);
        persistence.refresh(second, LockModeType.PESSIMISTIC_WRITE);
        requireUnit(scope, first.getOwnerOrganizationUnitId());
        requireUnit(scope, second.getOwnerOrganizationUnitId());
        access.write(scope.user(), scope.company());
        return id == first.getId() ? first : second;
    }

    private static void validateConnectionRevision(Revision revision) {
        if (revision == null || revision.expectedVersion() < 0 || revision.reason() == null
                || revision.reason().isBlank() || revision.reason().length() > 255)
            throw new IllegalArgumentException();
    }

    public ConnectionResult connect(Scope scope, long id, Revision revision, long peerId) {
        access.write(scope.user(), scope.company());
        validateConnectionRevision(revision);
        if (id == peerId) {
            locked(scope, id);
            throw conflict();
        }
        var origin = lockConnectionEndpoints(scope, id, peerId);
        if (origin.getVersion() != revision.expectedVersion()) throw conflict();
        if (connectionLinks.existsByFirstFacilityIdAndSecondFacilityId(Math.min(id, peerId), Math.max(id, peerId)))
            throw conflict();
        var peer = facilities.findById(peerId).orElseThrow(FacilityManagementService::denied);
        var link = connectionLinks.save(new FacilityConnection(origin, peer));
        persistence.flush();
        persistence.lock(origin, LockModeType.PESSIMISTIC_FORCE_INCREMENT);
        persistence.flush();
        if (origin.getVersion() != revision.expectedVersion() + 1) throw conflict();
        auditConnection(scope, link, revision, true);
        return new ConnectionResult(id, origin.getVersion(), link.getId(), link.getVersion());
    }

    public ConnectionResult unlinkConnection(Scope scope, long id, Revision revision, long connectionId) {
        access.write(scope.user(), scope.company());
        validateConnectionRevision(revision);
        read(scope, id);
        var candidate = connectionLinks.findForEndpoint(id, connectionId)
                .orElseThrow(FacilityManagementService::denied);
        long peerId = candidate.peerOf(id).getId();
        var origin = lockConnectionEndpoints(scope, id, peerId);
        var link = connectionLinks.lockForEndpoint(id, connectionId)
                .orElseThrow(FacilityManagementService::denied);
        persistence.refresh(link, LockModeType.PESSIMISTIC_WRITE);
        if (link.peerOf(id).getId() != peerId || link.getVersion() != revision.expectedVersion()) throw conflict();
        auditConnection(scope, link, revision, false);
        connectionLinks.delete(link);
        persistence.flush();
        persistence.lock(origin, LockModeType.PESSIMISTIC_FORCE_INCREMENT);
        persistence.flush();
        return new ConnectionResult(id, origin.getVersion(), connectionId, null);
    }

    private void auditConnection(Scope scope, FacilityConnection link, Revision revision, boolean add) {
        var actor = access.write(scope.user(), scope.company());
        audit.management(add ? "facility.connection.link" : "facility.connection.unlink",
                "FacilityConnection", link.getId(), scope.company(), actor.id(), actor.name(),
                revision.reason(), UUID.randomUUID().toString(), List.of(
                        delta("firstFacilityId", link.getFirstFacility().getId(), add),
                        delta("secondFacilityId", link.getSecondFacility().getId(), add),
                        Change.value("connectionVersion", add ? null : link.getVersion(), add ? link.getVersion() : null)));
    }

    private Result linked(Scope scope, Facility row, Revision revision, long association, Long product,
            Long party, Long role, boolean add) {
        persistence.flush();
        persistence.lock(row, LockModeType.PESSIMISTIC_FORCE_INCREMENT);
        persistence.flush();
        if (row.getVersion() != revision.expectedVersion() + 1) throw conflict();
        var fields = new ArrayList<Change>();
        fields.add(Change.value("version", revision.expectedVersion(), row.getVersion()));
        fields.add(Change.value("facilityId", null, row.getId()));
        fields.add(delta("associationId", association, add));
        if (product != null) fields.add(delta("productId", product, add));
        else {
            fields.add(delta("partyId", party, add));
            fields.add(delta("partyRoleId", role, add));
        }
        var actor = access.write(scope.user(), scope.company());
        audit.management((product != null ? "facility-product." : "facility-party.") + (add ? "link" : "unlink"),
                product != null ? "FacilityProduct" : "FacilityParty", association, scope.company(),
                actor.id(), actor.name(), revision.reason(), UUID.randomUUID().toString(), fields);
        return new Result(row.getId(), row.getVersion(), association);
    }

    private static Change delta(String key, Long id, boolean added) {
        return Change.value(key, added ? null : id, added ? id : null);
    }

    private static Map<String, Object> snapshot(Facility row) {
        var fields = new LinkedHashMap<String, Object>();
        fields.put("code", row.getCode());
        fields.put("name", row.getName());
        fields.put("nominalCapacity", row.getNominalCapacity() == null ? null : row.getNominalCapacity().stripTrailingZeros().toPlainString());
        fields.put("installationDate", row.getInstallationDate());
        fields.put("commissioningDate", row.getCommissioningDate());
        fields.put("decommissioningDate", row.getDecommissioningDate());
        fields.put("retirementDate", row.getRetirementDate());
        fields.put("locationId", row.getLocationId());
        fields.put("ownerOrganizationUnitId", row.getOwnerOrganizationUnitId());
        fields.put("managerOrganizationUnitId", row.getManagerOrganizationUnitId());
        fields.put("supplierPartyId", row.getSupplierPartyId());
        fields.put("facilityTypeId", row.getFacilityType().getId());
        fields.put("assetStatusId", row.getAssetStatus().getId());
        fields.put("parentFacilityId", parentId(row));
        fields.put("version", row.getVersion());
        return fields;
    }

    private void capturePoint(Map<String, Object> fields, Long locationId) {
        var point = locationId == null ? null : locations.facilityPoint(locationId);
        fields.put("latitudeDeg", point == null ? null : point.latitudeDeg());
        fields.put("longitudeDeg", point == null ? null : point.longitudeDeg());
        fields.put("elevationM", point == null ? null : point.elevationM());
        fields.put("localityId", point == null ? null : point.localityId());
    }

    private Result finish(Scope scope, Facility row, String action, String reason, Map<String, Object> before) {
        persistence.flush();
        var after = snapshot(row);
        if (action.equals("facility.location")) capturePoint(after, row.getLocationId());
        if (before.equals(after)) throw conflict();
        var changes = new ArrayList<Change>();
        changes.add(Change.value("facilityId", null, row.getId()));
        after.forEach((key, value) -> {
            if (!Objects.equals(before.get(key), value))
                changes.add(key.equals("name") ? Change.privateField(key) : Change.value(key, before.get(key), value));
        });
        var actor = access.write(scope.user(), scope.company());
        audit.management(action, "Facility", row.getId(), scope.company(), actor.id(), actor.name(), reason,
                UUID.randomUUID().toString(), changes);
        return new Result(row.getId(), row.getVersion(), null);
    }
}
