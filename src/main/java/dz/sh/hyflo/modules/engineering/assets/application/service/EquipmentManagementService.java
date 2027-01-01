/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : EquipmentManagementService
 * @CreatedOn   : 12-13-2026
 * @UpdatedOn   : 12-13-2026
 *
 * @Type        : Class
 * @Layer       : Application
 * @Module      : Modules / Engineering / Assets
 * @Package     : dz.sh.hyflo.modules.engineering.assets.application.service
 *
 * @Description : Coordinates authorized physical equipment, placement and value history.
 */

package dz.sh.hyflo.modules.engineering.assets.application.service;

import dz.sh.hyflo.modules.foundation.organization.application.service.OrganizationUnitScopeService.AssetDependencies;
import dz.sh.hyflo.modules.coordination.audit.application.service.EquipmentManagementAuditService;
import dz.sh.hyflo.modules.coordination.audit.application.service.EquipmentManagementAuditService.Change;
import dz.sh.hyflo.modules.engineering.assets.application.service.EquipmentPlacementDependencyService.Bounds;
import dz.sh.hyflo.modules.engineering.assets.domain.model.*;
import dz.sh.hyflo.modules.engineering.assets.infrastructure.persistence.repository.*;
import dz.sh.hyflo.modules.engineering.party.application.service.PartyFacilityReferenceService;
import dz.sh.hyflo.modules.engineering.topology.application.service.EquipmentPlacementReferenceService;
import dz.sh.hyflo.modules.engineering.topology.application.service.EquipmentPlacementReferenceService.Host;
import dz.sh.hyflo.modules.foundation.identity.application.service.EquipmentManagementAuthorizationService;
import dz.sh.hyflo.modules.foundation.identity.application.service.SessionAuthenticationService.CurrentIdentity;
import dz.sh.hyflo.modules.foundation.organization.application.service.OrganizationUnitScopeService;
import dz.sh.hyflo.modules.foundation.reference.application.service.MeasurementReferenceService;
import dz.sh.hyflo.kernel.pagination.RegisterPageQuery;
import dz.sh.hyflo.kernel.pagination.RegisterPageResult;
import org.springframework.data.domain.Sort;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import java.math.BigDecimal;
import java.time.*;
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
public class EquipmentManagementService implements AssetDependencies {
    private final EquipmentManagementAuthorizationService access;
    private final dz.sh.hyflo.modules.foundation.identity.application.service.EffectiveAuthorizationService effectiveAuthorization;
    private final dz.sh.hyflo.modules.foundation.identity.application.service.TopologyManagementAuthorizationService topologyAccess;
    private final EquipmentManagementAuditService audit;
    private final EquipmentPlacementReferenceService topology;
    private final OrganizationUnitScopeService organization;
    private final PartyFacilityReferenceService counterparties;
    private final MeasurementReferenceService measurements;
    private final FacilityRepository facilities;
    private final EquipmentRepository equipment;
    private final EquipmentTypeRepository types;
    private final EquipmentModelRepository models;
    private final EquipmentAttributeDefinitionRepository definitions;
    private final EquipmentAttributeValueRepository values;
    private final EquipmentInstallationRepository installations;
    private final EquipmentPortRepository ports;
    private final FacilityConfigurationDependencyService configurationDependencies;
    private final AssetStatusRepository statuses;
    private final AssetLifecycleEventRepository events;
    private final EntityManager persistence;
    private static final PageRequest WINDOW = PageRequest.of(0, 101);

    public record Scope(CurrentIdentity user, long company) {}
    public record Revision(long expected, String reason, String correlation) {}
    public record Page<T>(Long root, Long version, List<T> items, Long next) {}
    private record Context(Scope scope, Set<Long> owners, LocalDate day, Locale locale, boolean installationWrite) {}
    public record EquipmentCreate(
            String code,
            String name,
            String serialNumber,
            String batchNumber,
            LocalDate manufacturingDate,
            LocalDate decommissioningDate,
            LocalDate retirementDate,
            Long ownerOrganizationUnitId,
            Long equipmentModelId,
            Long assetStatusId) {}

    public record EquipmentProfile(
            String name,
            String serialNumber,
            String batchNumber,
            LocalDate manufacturingDate) {}

    public record EquipmentOwnership(
            Long ownerOrganizationUnitId) {}

    public record EquipmentStatus(
            Long assetStatusId) {}

    public record EquipmentLifecycle(
            LocalDate decommissioningDate,
            LocalDate retirementDate) {}

    public record PortCreate(String code, String direction, String compatibilityKey, boolean required) {}

    public record PortDetail(Long portId, Long equipmentId, String code, String direction,
            String compatibilityKey, boolean required) {}

    public record InstallationCreate(
            LocalDate installationDate,
            LocalDate commissioningDate,
            LocalDate removalDate,
            Long facilityId,
            Long systemId,
            Long pipelineId,
            Long pipelineSegmentId,
            Long installerPartyId) {}

    public record InstallationCommission(
            LocalDate commissioningDate) {}

    public record InstallationRemove(
            LocalDate removalDate) {}

    public record AttributeCreate(
            Long equipmentAttributeDefinitionId,
            BigDecimal numericValue,
            String textValue,
            Boolean booleanValue,
            LocalDate dateValue,
            Long measurementUnitId,
            Instant effectiveFrom,
            Instant effectiveTo) {}

    public record AttributeSupersede(
            BigDecimal numericValue,
            String textValue,
            Boolean booleanValue,
            LocalDate dateValue,
            Long measurementUnitId,
            Instant effectiveFrom,
            Instant effectiveTo) {}

    public record AttributeEnd(
            Instant effectiveTo) {}

    public record Reference(
            Long id,
            String code,
            String label,
            Boolean active) {}

    public record EquipmentDetail(
            Long equipmentId,
            Long version,
            String code,
            String name,
            String serialNumber,
            String batchNumber,
            LocalDate manufacturingDate,
            LocalDate decommissioningDate,
            LocalDate retirementDate,
            Long ownerOrganizationUnitId,
            Long equipmentModelId,
            Long equipmentTypeId,
            Long manufacturerPartyId,
            String modelNumber,
            Long assetStatusId,
            Reference ownerOrganizationUnit,
            Reference equipmentModel,
            Reference equipmentType,
            Reference manufacturer,
            Reference assetStatus) {}

    public record InstallationDetail(
            Long installationId,
            Long equipmentId,
            Long version,
            LocalDate installationDate,
            LocalDate commissioningDate,
            LocalDate removalDate,
            Long facilityId,
            Long systemId,
            Long pipelineId,
            Long pipelineSegmentId,
            Long installerPartyId,
            Long evidenceFileId,
            Reference facility,
            Reference system,
            Reference pipeline,
            Reference segment,
            Reference installerParty,
            Boolean revisionBlocked) {}

    public record AttributeValueDetail(
            Long valueId,
            Long equipmentId,
            Long version,
            Long equipmentAttributeDefinitionId,
            String valueType,
            Boolean required,
            Long measurementDomainId,
            BigDecimal numericValue,
            String textValue,
            Boolean booleanValue,
            LocalDate dateValue,
            Long measurementUnitId,
            Instant effectiveFrom,
            Instant effectiveTo,
            Reference equipmentAttributeDefinition,
            Reference measurementUnit) {}

    public record LookupEntry(
            Long id,
            String code,
            String label,
            Boolean active,
            Long equipmentTypeId,
            Long manufacturerPartyId,
            String modelNumber,
            String valueType,
            Boolean required,
            Long measurementDomainId,
            String measurementUnitSymbol,
            Long systemId,
            Long pipelineId,
            Long departureFacilityId,
            Long arrivalFacilityId,
            Boolean revisionBlocked) {}

    public record EquipmentCommandResult(
            Long equipmentId,
            Long version,
            Long resourceId) {}

    private static LocalDate today() { return LocalDate.now(ZoneOffset.UTC); }
    private static AccessDeniedException denied() { return new AccessDeniedException("Access denied"); }
    private static IllegalStateException conflict() { return new IllegalStateException("Equipment conflict"); }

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


    private Context context(Scope scope, Locale locale) {
        LocalDate day = today();
        var owners = organization.eligibleOperatingOwnerIds(scope.company(), day);
        if (owners.isEmpty()) throw denied();
        return new Context(scope, owners, day, locale, false);
    }

    private Context reader(Scope scope, Locale locale) {
        access.read(scope.user(), scope.company());
        return context(scope, locale);
    }

    private Context writer(Scope scope) {
        access.write(scope.user(), scope.company());
        return context(scope, Locale.ROOT);
    }

    private Context installationWriter(Scope scope) {
        access.writeInstallation(scope.user(), scope.company());
        var ctx = context(scope, Locale.ROOT);
        return new Context(scope, ctx.owners(), ctx.day(), ctx.locale(), true);
    }

    private EquipmentManagementAuthorizationService.Actor authorizeWrite(Context ctx) {
        return ctx.installationWrite()
                ? access.writeInstallation(ctx.scope().user(), ctx.scope().company())
                : access.write(ctx.scope().user(), ctx.scope().company());
    }

    private void requireUnit(Context ctx, Long unit) {
        if (unit != null && (!ctx.owners().contains(unit)
                || !organization.lockFacilityUnit(ctx.scope().company(), unit, ctx.day()))) throw denied();
    }

    private void recheck(Context ctx) {
        if (!ctx.day().equals(today())) throw conflict();
        authorizeWrite(ctx);
    }

    private Equipment selected(Context ctx, long id, boolean lock) {
        var row = (lock ? equipment.lockForEquipment(id) : equipment.findById(id))
                .filter(e -> ctx.owners().contains(e.getOwnerOrganizationUnitId()))
                .orElseThrow(EquipmentManagementService::denied);
        if (lock) requireUnit(ctx, row.getOwnerOrganizationUnitId());
        return row;
    }

    private Equipment begin(Context ctx, long id, Revision revision) {
        var row = selected(ctx, id, true);
        if (row.getVersion() != revision.expected()) throw conflict();
        return row;
    }

    private Facility facility(Context ctx, Long id, boolean lock) {
        if (id == null) return null;
        var f = (lock ? facilities.lockFacility(id) : facilities.findById(id))
                .filter(row -> ctx.owners().contains(row.getOwnerOrganizationUnitId()))
                .orElseThrow(EquipmentManagementService::denied);
        if (lock) requireUnit(ctx, f.getOwnerOrganizationUnitId());
        return f;
    }

    private static boolean current(Facility f, LocalDate day) {
        return (f.getInstallationDate() == null || !day.isBefore(f.getInstallationDate()))
                && (f.getDecommissioningDate() == null || day.isBefore(f.getDecommissioningDate()))
                && (f.getRetirementDate() == null || day.isBefore(f.getRetirementDate()));
    }

    private Reference party(Long id) {
        if (id == null) return null;
        var p = counterparties.party(id);
        return p == null ? null : new Reference(id, p.code(), p.legalName(), null);
    }

    private static Reference reference(Host h, LocalDate day) {
        return new Reference(h.id(), h.code(), h.name(), h.current(day));
    }

    private Reference definition(EquipmentAttributeDefinition d, Locale locale) {
        return new Reference(d.getId(), d.getCode(), label(locale, d.getCode(), d.getNameAr(), d.getNameFr(), d.getNameEn()), d.isActive());
    }

    private EquipmentDetail detail(Context ctx, Equipment row) {
        var unit = organization.recordedUnit(ctx.scope().company(), row.getOwnerOrganizationUnitId(), ctx.day());
        if (unit == null) throw denied();
        var m = row.getEquipmentModel();
        var t = row.getEquipmentType();
        var s = row.getAssetStatus();
        var l = ctx.locale();
        return new EquipmentDetail(row.getId(), row.getVersion(), row.getCode(), row.getName(), row.getSerialNumber(),
                row.getBatchNumber(), row.getManufacturingDate(), row.getDecommissioningDate(), row.getRetirementDate(),
                row.getOwnerOrganizationUnitId(), m.getId(), t.getId(), row.getManufacturerPartyId(), row.getModelNumber(),
                s.getId(), new Reference(unit.id(), unit.code(), label(l, unit.code(), unit.ar(), unit.fr(), unit.en()), true),
                new Reference(m.getId(), m.getCode(), m.getName(), null),
                new Reference(t.getId(), t.getCode(), label(l, t.getCode(), t.getNameAr(), t.getNameFr(), t.getNameEn()), t.isActive()),
                party(row.getManufacturerPartyId()),
                new Reference(s.getId(), s.getCode(), label(l, s.getCode(), s.getNameAr(), s.getNameFr(), s.getNameEn()), s.isActive()));
    }

    private InstallationDetail placement(Context ctx, Equipment root, EquipmentInstallation row) {
        var f = facility(ctx, row.getFacility() == null ? null : row.getFacility().getId(), false);
        var path = row.getPipelineSegmentId() == null ? null :
                topology.selected(ctx.scope().company(), null, null, row.getPipelineSegmentId(), false, ctx.locale());
        return new InstallationDetail(row.getId(), root.getId(), root.getVersion(), row.getInstallationDate(),
                row.getCommissioningDate(), row.getRemovalDate(), f == null ? null : f.getId(),
                path == null ? null : path.system().id(), path == null ? null : path.pipeline().id(),
                row.getPipelineSegmentId(), row.getInstallerPartyId(), row.getEvidenceFileId(),
                f == null ? null : new Reference(f.getId(), f.getCode(), f.getName(), current(f, ctx.day())),
                path == null ? null : reference(path.system(), ctx.day()), path == null ? null : reference(path.pipeline(), ctx.day()),
                path == null ? null : reference(path.segment(), ctx.day()), party(row.getInstallerPartyId()),
                path == null ? null : path.system().frozen());
    }

    private AttributeValueDetail attribute(Context ctx, Equipment root, EquipmentAttributeValue v) {
        var d = v.getEquipmentAttributeDefinition();
        var u = v.getMeasurementUnitId() == null ? null : measurements.equipmentUnit(v.getMeasurementUnitId(), null);
        return new AttributeValueDetail(v.getId(), root.getId(), root.getVersion(), d.getId(), d.getValueType(),
                d.isRequired(), d.getMeasurementDomainId(), v.getNumericValue(), v.getTextValue(), v.getBooleanValue(),
                v.getDateValue(), v.getMeasurementUnitId(), v.getEffectiveFrom(), v.getEffectiveTo(), definition(d, ctx.locale()),
                u == null ? null : new Reference(u.id(), u.code(), label(ctx.locale(), u.code(), u.ar(), u.fr(), u.en()), u.active()));
    }

    private static <T,V> Page<V> page(Equipment root, List<T> rows, ToLongFunction<T> id, Function<T,V> project) {
        return new Page<>(root == null ? null : root.getId(), root == null ? null : root.getVersion(),
                rows.stream().limit(100).map(project).toList(), rows.size() > 100 ? id.applyAsLong(rows.get(99)) : null);
    }

    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public Page<EquipmentDetail> equipmentPage(Scope scope, long after, String search, Locale locale) {
        var ctx = reader(scope, locale);
        return page(null, equipment.directory(ctx.owners(), after, prefix(search), WINDOW), Equipment::getId, e -> detail(ctx, e));
    }

    public record EquipmentRegisterFilters(Long ownerId, Long typeId, Long modelId,
            Long manufacturerId, Long statusId, Long facilityId, String installationState, LocalDate asOf,
            Long candidateFacilityId, LocalDate availableFrom) {
        public EquipmentRegisterFilters(Long ownerId, Long typeId, Long modelId, Long manufacturerId, Long statusId) {
            this(ownerId, typeId, modelId, manufacturerId, statusId, null, null, null, null, null);
        }
        public EquipmentRegisterFilters(Long ownerId, Long typeId, Long modelId, Long manufacturerId,
                Long statusId, Long facilityId, String installationState, LocalDate asOf) {
            this(ownerId, typeId, modelId, manufacturerId, statusId, facilityId, installationState, asOf, null, null);
        }
    }

    public record EquipmentRegisterEntry(Long id, String code, String name, String serialNumber,
            Reference equipmentType, Reference model, String modelNumber, Reference manufacturer,
            Reference assetStatus, Reference ownerOrganizationUnit, Reference installationFacility, LocalDate asOf) {}

    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public RegisterPageResult<EquipmentRegisterEntry> equipmentRegister(Scope scope,
            RegisterPageQuery query, EquipmentRegisterFilters filters, Locale locale) {
        var ctx = reader(scope, locale);
        Objects.requireNonNull(query, "query");
        Objects.requireNonNull(filters, "filters");
        if (!Set.of("code", "name", "serialNumber", "id", "type", "status").contains(query.sortField())
                || query.offset() > Integer.MAX_VALUE)
            throw new IllegalArgumentException("Unsupported register sort or offset");
        for (Long id : new Long[] {filters.ownerId(), filters.typeId(), filters.modelId(),
                filters.manufacturerId(), filters.statusId(), filters.facilityId(), filters.candidateFacilityId()}) {
            if (id != null && id <= 0) throw new IllegalArgumentException("Invalid filter identifier");
        }
        String path = switch (query.sortField()) {
            case "type" -> "equipmentModel.equipmentType.code";
            case "status" -> "assetStatus.code";
            default -> query.sortField();
        };
        var sort = Sort.by(Sort.Direction.valueOf(query.sortDirection().name()), path);
        if (!query.sortField().equals("id")) sort = sort.and(Sort.by("id"));
        if (filters.ownerId() != null && !ctx.owners().contains(filters.ownerId())) throw denied();
        boolean candidate = filters.candidateFacilityId() != null || filters.availableFrom() != null;
        if (candidate && (filters.candidateFacilityId() == null || filters.availableFrom() == null
                || filters.facilityId() != null || filters.installationState() != null || filters.asOf() != null))
            throw new IllegalArgumentException("Candidate facility and start date must be paired and independent of placement filters");
        var date = candidate ? filters.availableFrom() : filters.asOf() == null ? ctx.day() : filters.asOf();
        var state = filters.installationState();
        if (state != null && !Set.of("INSTALLED", "UNINSTALLED").contains(state))
            throw new IllegalArgumentException("Unsupported installation state");
        boolean placementFilter = candidate || filters.facilityId() != null || state != null;
        // reader() already requires the same live HUMAN/company admission as Facility.read.
        // Check the independent capability without catching a transactional failure.
        boolean facilityVisible = effectiveAuthorization.ownPermissions(scope.user(), scope.company())
                .permissionCodes().contains(dz.sh.hyflo.modules.foundation.identity.application.service.CapabilityManifest.FACILITY_READ);
        if (placementFilter && !facilityVisible) throw denied();
        var pattern = "%" + prefix(query.search());
        var pageable = PageRequest.of(query.page(), query.size(), sort);
        if (placementFilter) requireRegisterPlacementVisibility(ctx,
                candidate ? filters.candidateFacilityId() : filters.facilityId(), date, candidate);
        if (candidate) {
            var target = facility(ctx, filters.candidateFacilityId(), false);
            // Match the existing facility-only command for an open-ended interval.
            new Bounds(target.getInstallationDate(), target.getDecommissioningDate(), target.getRetirementDate())
                    .admit(date, null);
        }
        var rows = candidate
                ? equipment.registerPageForOpenEndedInstallation(ctx.owners(), filters.ownerId(), filters.typeId(),
                        filters.modelId(), filters.manufacturerId(), filters.statusId(), pattern, date, pageable)
                : placementFilter
                ? equipment.registerPageByInstallation(ctx.owners(), filters.ownerId(), filters.typeId(),
                        filters.modelId(), filters.manufacturerId(), filters.statusId(), pattern,
                        filters.facilityId(), state, date, pageable)
                : equipment.registerPage(ctx.owners(), filters.ownerId(), filters.typeId(),
                        filters.modelId(), filters.manufacturerId(), filters.statusId(), pattern, pageable);
        Map<Long, Reference> visibleFacilities = new HashMap<>();
        if (facilityVisible && !rows.isEmpty()) {
            var ids = rows.getContent().stream().map(Equipment::getId)
                    .collect(java.util.stream.Collectors.toSet());
            for (var installation : installations.findRegisterFacilityInstallations(ids,
                    ctx.owners(), ctx.owners(), date)) {
                var f = installation.getFacility();
                var previous = visibleFacilities.putIfAbsent(installation.getEquipment().getId(),
                        new Reference(f.getId(), f.getCode(), f.getName(), null));
                if (previous != null) throw conflict();
            }
        }
        var units = organization.recordedUnits(scope.company(), rows.getContent().stream()
                .map(Equipment::getOwnerOrganizationUnitId).collect(java.util.stream.Collectors.toSet()), ctx.day());
        var parties = counterparties.recordedParties(rows.getContent().stream()
                .map(Equipment::getManufacturerPartyId).filter(Objects::nonNull).collect(java.util.stream.Collectors.toSet()));
        var items = rows.getContent().stream().map(row -> {
            var unit = units.get(row.getOwnerOrganizationUnitId());
            if (unit == null) throw denied();
            var m = row.getEquipmentModel();
            var t = row.getEquipmentType();
            var status = row.getAssetStatus();
            var manufacturer = row.getManufacturerPartyId() == null ? null : parties.get(row.getManufacturerPartyId());
            var l = ctx.locale();
            return new EquipmentRegisterEntry(row.getId(), row.getCode(), row.getName(), row.getSerialNumber(),
                    new Reference(t.getId(), t.getCode(), label(l, t.getCode(), t.getNameAr(), t.getNameFr(), t.getNameEn()), t.isActive()),
                    new Reference(m.getId(), m.getCode(), m.getName(), null), row.getModelNumber(),
                    manufacturer == null ? null : new Reference(manufacturer.id(), manufacturer.code(), manufacturer.legalName(), null),
                    new Reference(status.getId(), status.getCode(), label(l, status.getCode(), status.getNameAr(),
                            status.getNameFr(), status.getNameEn()), status.isActive()),
                    new Reference(unit.id(), unit.code(), label(l, unit.code(), unit.ar(), unit.fr(), unit.en()), true),
                    visibleFacilities.get(row.getId()), date);
        }).toList();
        return new RegisterPageResult<>(items, query.page(), query.size(), rows.getTotalElements());
    }

    // Conservative company-wide preflight. Never infer UNINSTALLED from a hidden host.
    // Uses current authorization even for historical placement dates.
    private void requireRegisterPlacementVisibility(Context ctx, Long facilityId, LocalDate date, boolean openEnded) {
        topologyAccess.read(ctx.scope().user(), ctx.scope().company());
        if (facilityId != null) facility(ctx, facilityId, false);
        if (installations.existsRegisterFacilityOutsideScope(ctx.owners(), date, openEnded)) throw denied();
        long after = 0;
        while (true) {
            var batch = PageRequest.of(0, 50);
            var segments = installations.findRegisterPlacementSegmentIds(ctx.owners(), date, openEnded, after, batch);
            if (segments.isEmpty()) break;
            topology.requirePlacementSegments(ctx.scope().company(), Set.copyOf(segments));
            after = segments.getLast();
            if (segments.size() < batch.getPageSize()) break;
        }
    }

    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public EquipmentDetail equipmentDetail(Scope scope, long id, Locale locale) {
        var ctx = reader(scope, locale);
        return detail(ctx, selected(ctx, id, false));
    }

    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public Page<PortDetail> equipmentPortPage(Scope scope, long id, long after, Locale locale) {
        var ctx = reader(scope, locale);
        var root = selected(ctx, id, false);
        if (after < 0) throw new IllegalArgumentException();
        return page(root, ports.findByEquipmentIdAndIdGreaterThanOrderById(id, after, WINDOW),
                EquipmentPort::getId, port -> new PortDetail(port.getId(), root.getId(), port.getCode(),
                        port.getDirection(), port.getCompatibilityKey(), port.isRequired()));
    }

    public EquipmentCommandResult portCreate(Scope scope, long id, PortCreate data, Revision rev) {
        access.read(scope.user(), scope.company());
        var ctx = writer(scope);
        var root = begin(ctx, id, rev);
        recheck(ctx);
        access.read(scope.user(), scope.company());
        var port = new EquipmentPort(root, data.code(), data.direction(), data.compatibilityKey(), data.required());
        if (ports.existsByEquipmentIdAndCode(id, port.getCode())) throw conflict();
        var row = ports.save(port);
        return finish(ctx, root, rev, "equipment.port.create", "EquipmentPort", row.getId(), List.of(
                Change.value("code", null, row.getCode()),
                Change.value("direction", null, row.getDirection()),
                Change.value("compatibilityKey", null, row.getCompatibilityKey()),
                Change.value("required", null, row.isRequired())));
    }

    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public Page<InstallationDetail> equipmentInstallationPage(Scope scope, long id, long after, Locale locale) {
        var ctx = reader(scope, locale);
        var root = selected(ctx, id, false);
        return page(root, installations.findByEquipmentIdAndIdGreaterThanOrderById(id, after, WINDOW),
                EquipmentInstallation::getId, row -> placement(ctx, root, row));
    }

    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public Page<AttributeValueDetail> equipmentAttributeValuePage(Scope scope, long id, long after, Long filter, Locale locale) {
        var ctx = reader(scope, locale);
        var root = selected(ctx, id, false);
        if (filter != null) definitions.findById(filter)
                .filter(d -> d.getEquipmentType().getId().equals(root.getEquipmentType().getId()))
                .orElseThrow(EquipmentManagementService::denied);
        return page(root, values.history(id, filter, after, WINDOW), EquipmentAttributeValue::getId, row -> attribute(ctx, root, row));
    }

    private static LookupEntry option(Long id, String code, String name, Boolean active) {
        return new LookupEntry(id, code, name, active, null, null, null, null, null, null, null, null, null, null, null, null);
    }

    private List<LookupEntry> eligibleFacilities(Context ctx, long after, String pattern) {
        var result = new ArrayList<LookupEntry>();
        while (result.size() < 101) {
            var rows = facilities.managementPage(ctx.owners(), after, pattern, WINDOW);
            for (var f : rows) {
                after = f.getId();
                if (current(f, ctx.day())) result.add(option(f.getId(), f.getCode(), f.getName(), true));
                if (result.size() == 101) break;
            }
            if (rows.size() < 101) break;
        }
        return result;
    }

    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public Page<LookupEntry> equipmentLookupPage(Scope scope, String catalog, long after, String search, Long type,
            Long system, Long pipeline, Long definition, Locale locale) {
        var ctx = reader(scope, locale);
        if ((type != null) != Set.of("models", "definitions").contains(catalog)
                || (definition != null) != catalog.equals("units")
                || (system != null) != Set.of("pipelines", "segments").contains(catalog)
                || (pipeline != null) != catalog.equals("segments")
                || search != null && !Set.of("owners","models","parties","facilities","systems","pipelines","segments").contains(catalog))
            throw new IllegalArgumentException();
        var pattern = prefix(search);
        if (type != null && !types.findById(type).orElseThrow(EquipmentManagementService::denied).isActive()) throw conflict();
        List<LookupEntry> rows = switch (catalog) {
            case "owners" -> organization.facilityUnits(scope.company(), ctx.day(), after, pattern).stream()
                    .map(u -> option(u.id(), u.code(), label(locale, u.code(), u.ar(), u.fr(), u.en()), true)).toList();
            case "parties" -> counterparties.parties(after, pattern).stream()
                    .map(u -> option(u.id(), u.code(), u.legalName(), null)).toList();
            case "equipment-types" -> types.findByActiveTrueAndIdGreaterThanOrderById(after, WINDOW).stream()
                    .map(t -> option(t.getId(), t.getCode(), label(locale, t.getCode(), t.getNameAr(), t.getNameFr(), t.getNameEn()), true)).toList();
            case "asset-statuses" -> statuses.findByActiveTrueAndIdGreaterThanOrderById(after, WINDOW).stream()
                    .map(t -> option(t.getId(), t.getCode(), label(locale, t.getCode(), t.getNameAr(), t.getNameFr(), t.getNameEn()), true)).toList();
            case "models" -> models.directory(type, after, pattern, WINDOW).stream().map(m -> {
                if (party(m.getManufacturerPartyId()) == null) throw denied();
                return new LookupEntry(m.getId(), m.getCode(), m.getName(), null, type, m.getManufacturerPartyId(),
                        m.getModelNumber(), null, null, null, null, null, null, null, null, null);
            }).toList();
            case "definitions" -> definitions.findByEquipmentTypeIdAndActiveTrueAndIdGreaterThanOrderById(type, after, WINDOW).stream()
                    .map(d -> new LookupEntry(d.getId(), d.getCode(), definition(d, locale).label(), true, type, null, null,
                            d.getValueType(), d.isRequired(), d.getMeasurementDomainId(), null, null, null, null, null, null)).toList();
            case "units" -> {
                var d = definitions.findById(definition).orElseThrow(EquipmentManagementService::denied);
                if (!d.isActive() || !d.getEquipmentType().isActive() || !"NUMERIC".equals(d.getValueType())) throw conflict();
                yield measurements.equipmentUnits(d.getMeasurementDomainId(), after).stream()
                        .map(u -> new LookupEntry(u.id(), u.code(), label(locale, u.code(), u.ar(), u.fr(), u.en()), true,
                                null, null, null, null, null, u.domain(), u.symbol(), null, null, null, null, null)).toList();
            }
            case "systems", "pipelines", "segments" -> topology.choices(scope.company(), system, pipeline, after, search, locale)
                    .stream().map(h -> new LookupEntry(h.id(), h.code(), h.name(), true, null, null, null, null, null,
                            null, null, h.system(), h.pipeline(), h.departure(), h.arrival(), h.frozen())).toList();
            case "facilities" -> eligibleFacilities(ctx, after, pattern);
            default -> throw new IllegalArgumentException();
        };
        return page(null, rows, LookupEntry::id, Function.identity());
    }

    private EquipmentCommandResult finish(Context ctx, Equipment root, Revision revision, String action,
            String target, Long resource, List<Change> changes) {
        recheck(ctx);
        persistence.flush();
        if (!target.equals("Equipment")) {
            persistence.lock(root, LockModeType.PESSIMISTIC_FORCE_INCREMENT);
            persistence.flush();
        }
        if (root.getVersion() != revision.expected() + 1) throw conflict();
        var fields = new ArrayList<>(changes);
        fields.add(Change.value("equipmentId", null, root.getId()));
        fields.add(Change.value("resourceId", null, resource));
        fields.add(Change.value("version", revision.expected() < 0 ? null : revision.expected(), root.getVersion()));
        var actor = authorizeWrite(ctx);
        audit.management(action, target, resource, ctx.scope().company(), actor.id(), actor.name(),
                revision.reason(), revision.correlation(), fields);
        return new EquipmentCommandResult(root.getId(), root.getVersion(), resource);
    }

    private static Map<String,Object> snapshot(Equipment e) {
        var result = new LinkedHashMap<String,Object>();
        result.put("code", e.getCode());
        result.put("equipmentModelId", e.getEquipmentModel().getId());
        result.put("name", e.getName());
        result.put("serialNumber", e.getSerialNumber());
        result.put("batchNumber", e.getBatchNumber());
        result.put("manufacturingDate", e.getManufacturingDate());
        result.put("decommissioningDate", e.getDecommissioningDate());
        result.put("retirementDate", e.getRetirementDate());
        result.put("ownerOrganizationUnitId", e.getOwnerOrganizationUnitId());
        result.put("assetStatusId", e.getAssetStatus().getId());
        return result;
    }

    private EquipmentCommandResult master(Context ctx, Equipment root, Revision rev, String action, Map<String,Object> before) {
        var changes = new ArrayList<Change>();
        snapshot(root).forEach((key, value) -> {
            if (!Objects.equals(before.get(key), value))
                changes.add(key.equals("serialNumber") || key.equals("batchNumber") ? Change.privateField(key)
                        : Change.value(key, before.get(key), value));
        });
        if (changes.isEmpty()) throw conflict();
        return finish(ctx, root, rev, "equipment." + action, "Equipment", root.getId(), changes);
    }

    private AssetStatus status(long id) {
        var status = statuses.lockForEquipment(id).orElseThrow(EquipmentManagementService::denied);
        if (!status.isActive()) throw conflict();
        return status;
    }

    private static void chronology(LocalDate manufactured, LocalDate decommission, LocalDate retirement) {
        if (manufactured != null && (decommission != null && manufactured.isAfter(decommission)
                || retirement != null && manufactured.isAfter(retirement))
                || decommission != null && retirement != null && decommission.isAfter(retirement)) throw conflict();
    }

    public EquipmentCommandResult equipmentCreate(Scope scope, EquipmentCreate data, Revision rev) {
        var ctx = writer(scope);
        requireUnit(ctx, data.ownerOrganizationUnitId());
        var model = models.lockForEquipment(data.equipmentModelId()).orElseThrow(EquipmentManagementService::denied);
        if (!types.lockForEquipment(model.getEquipmentType().getId()).orElseThrow(EquipmentManagementService::denied).isActive())
            throw conflict();
        if (party(model.getManufacturerPartyId()) == null) throw denied();
        counterparties.requireParty(model.getManufacturerPartyId());
        var status = status(data.assetStatusId());
        chronology(data.manufacturingDate(), data.decommissioningDate(), data.retirementDate());
        recheck(ctx);
        var row = equipment.save(new Equipment(data.code(), data.name(), data.serialNumber(), data.batchNumber(),
                data.manufacturingDate(), data.decommissioningDate(), data.retirementDate(), data.ownerOrganizationUnitId(),
                model, status));
        return master(ctx, row, rev, "create", Map.of());
    }

    private static Bounds limits(Equipment root) {
        return new Bounds(root.getManufacturingDate(), root.getDecommissioningDate(), root.getRetirementDate());
    }

    private void retained(Context ctx, Equipment root, boolean dates) {
        for (var row : installations.findByEquipmentIdOrderByInstallationDate(root.getId())) {
            placement(ctx, root, row);
            if (dates) limits(root).admit(row.getInstallationDate(), row.getRemovalDate());
        }
    }

    public EquipmentCommandResult equipmentProfile(Scope scope, long id, EquipmentProfile data, Revision rev) {
        var ctx = writer(scope);
        var root = begin(ctx, id, rev);
        var before = snapshot(root);
        chronology(data.manufacturingDate(), root.getDecommissioningDate(), root.getRetirementDate());
        boolean dates = !Objects.equals(root.getManufacturingDate(), data.manufacturingDate());
        recheck(ctx);
        if (dates && data.manufacturingDate() != null
                && events.existsByEquipment_IdAndOccurredAtBefore(id, midnight(data.manufacturingDate()))) throw conflict();
        root.correctProfile(data.name(), data.serialNumber(), data.batchNumber(), data.manufacturingDate());
        if (dates) retained(ctx, root, true);
        return master(ctx, root, rev, "profile", before);
    }

    public EquipmentCommandResult equipmentOwnership(Scope scope, long id, EquipmentOwnership data, Revision rev) {
        var ctx = writer(scope);
        var root = begin(ctx, id, rev);
        var before = snapshot(root);
        requireUnit(ctx, data.ownerOrganizationUnitId());
        retained(ctx, root, false);
        recheck(ctx);
        root.correctOwner(data.ownerOrganizationUnitId());
        return master(ctx, root, rev, "ownership", before);
    }

    public EquipmentCommandResult equipmentStatus(Scope scope, long id, EquipmentStatus data, Revision rev) {
        var ctx = writer(scope);
        var root = begin(ctx, id, rev);
        var before = snapshot(root);
        var next = status(data.assetStatusId());
        var old = root.getAssetStatus();
        if (old.getId().equals(next.getId())) throw conflict();
        var actor = access.write(scope.user(), scope.company());
        root.changeStatus(next);
        events.save(new AssetLifecycleEvent("STATUS_CHANGED", Instant.now(), rev.reason(), actor.id(), root, null, old, next));
        return master(ctx, root, rev, "status", before);
    }

    public EquipmentCommandResult equipmentLifecycle(Scope scope, long id, EquipmentLifecycle data, Revision rev) {
        var ctx = writer(scope);
        var root = begin(ctx, id, rev);
        var before = snapshot(root);
        chronology(root.getManufacturingDate(), data.decommissioningDate(), data.retirementDate());
        recheck(ctx);
        root.recordLifecycle(data.decommissioningDate(), data.retirementDate());
        retained(ctx, root, true);
        return master(ctx, root, rev, "lifecycle", before);
    }

    private static <T extends Comparable<? super T>> boolean overlaps(T a, T b, T x, T y) {
        return (y == null || a.compareTo(y) < 0) && (b == null || x.compareTo(b) < 0);
    }

    private void hosts(Context ctx, Equipment root, EquipmentInstallation row, Long system, Long pipeline, boolean closing) {
        var start = closing ? null : row.getInstallationDate();
        var end = row.getRemovalDate();
        var bounds = limits(root);
        new Bounds(closing ? null : bounds.start(), null, bounds.end()).admit(start, end);
        var f = row.getFacility();
        if (f != null) {
            f = facility(ctx, f.getId(), true);
            new Bounds(closing ? null : f.getInstallationDate(), f.getDecommissioningDate(), f.getRetirementDate()).admit(start, end);
        }
        if (row.getPipelineSegmentId() != null) {
            var path = topology.selected(ctx.scope().company(), system, pipeline, row.getPipelineSegmentId(), true, ctx.locale());
            for (var host : List.of(path.system(), path.pipeline(), path.segment()))
                new Bounds(closing ? null : host.start(), null, host.end()).admit(start, end);
            if (!closing && f != null && !f.getId().equals(path.segment().departure())
                    && !f.getId().equals(path.segment().arrival())) throw conflict();
        }
    }

    private static Instant midnight(LocalDate day) { return day.atStartOfDay().toInstant(ZoneOffset.UTC); }

    private void requireCoverage(Equipment root, EquipmentAttributeDefinition d, EquipmentInstallation row, boolean commissioning) {
        var cursor = midnight(row.getCommissioningDate());
        var end = row.getRemovalDate() == null ? null : midnight(row.getRemovalDate());
        for (var v : values.findByEquipmentIdAndEquipmentAttributeDefinitionIdOrderByEffectiveFrom(root.getId(), d.getId())) {
            if (v.getEffectiveTo() != null && !v.getEffectiveTo().isAfter(cursor)) continue;
            if (v.getEffectiveFrom().isAfter(cursor)) throw conflict();
            if (v.getMeasurementUnitId() != null) {
                var unit = measurements.equipmentUnit(v.getMeasurementUnitId(), commissioning ? d.getMeasurementDomainId() : null);
                if (unit == null || !Objects.equals(unit.domain(), d.getMeasurementDomainId())) throw conflict();
            }
            if (v.getEffectiveTo() == null || end != null && !v.getEffectiveTo().isBefore(end)) return;
            cursor = v.getEffectiveTo();
        }
        throw conflict();
    }

    private void commission(Equipment root, EquipmentInstallation row) {
        if (row.getCommissioningDate() == null) return;
        for (var d : definitions.findByEquipmentTypeIdAndActiveTrueAndRequiredTrueOrderById(root.getEquipmentType().getId()))
            requireCoverage(root, d, row, true);
    }

    private EquipmentCommandResult placed(Context ctx, Equipment root, EquipmentInstallation row, Revision rev, String action) {
        var changes = switch (action) {
            case "create" -> List.of(
                    Change.value("facilityId", null, row.getFacility() == null ? null : row.getFacility().getId()),
                    Change.value("pipelineSegmentId", null, row.getPipelineSegmentId()),
                    Change.value("installerPartyId", null, row.getInstallerPartyId()),
                    Change.value("installationDate", null, row.getInstallationDate()),
                    Change.value("commissioningDate", null, row.getCommissioningDate()),
                    Change.value("removalDate", null, row.getRemovalDate()));
            case "commission" -> List.of(Change.value("commissioningDate", null, row.getCommissioningDate()));
            case "remove" -> List.of(Change.value("removalDate", null, row.getRemovalDate()));
            default -> throw new IllegalArgumentException();
        };
        return finish(ctx, root, rev, "equipment.installation." + action, "EquipmentInstallation", row.getId(), changes);
    }

    public EquipmentCommandResult installationCreate(Scope scope, long id, InstallationCreate data, Revision rev) {
        var ctx = installationWriter(scope);
        var root = begin(ctx, id, rev);
        boolean segment = data.pipelineSegmentId() != null;
        if (segment != (data.systemId() != null) || segment != (data.pipelineId() != null)
                || !segment && data.facilityId() == null) throw new IllegalArgumentException();
        var start = data.installationDate();
        var end = data.removalDate();
        var commissioned = data.commissioningDate();
        if (end != null && !end.isAfter(start) || commissioned != null && (commissioned.isBefore(start)
                || end != null && !commissioned.isBefore(end))) throw conflict();
        var f = facility(ctx, data.facilityId(), true);
        if (data.installerPartyId() != null) {
            if (party(data.installerPartyId()) == null) throw denied();
            counterparties.requireParty(data.installerPartyId());
        }
        var row = new EquipmentInstallation(start, commissioned, end, data.pipelineSegmentId(), data.installerPartyId(), null, root, f);
        hosts(ctx, root, row, data.systemId(), data.pipelineId(), false);
        for (var previous : installations.findByEquipmentIdOrderByInstallationDate(id))
            if (overlaps(start, end, previous.getInstallationDate(), previous.getRemovalDate())) throw conflict();
        commission(root, row);
        recheck(ctx);
        return placed(ctx, root, installations.save(row), rev, "create");
    }

    public EquipmentCommandResult installationCommission(Scope scope, long id, long child, InstallationCommission data, Revision rev) {
        var ctx = installationWriter(scope);
        var root = begin(ctx, id, rev);
        var row = installations.findByIdAndEquipmentId(child, id).orElseThrow(EquipmentManagementService::denied);
        hosts(ctx, root, row, null, null, false);
        recheck(ctx);
        row.commission(data.commissioningDate(), ctx.day());
        commission(root, row);
        return placed(ctx, root, row, rev, "commission");
    }

    public EquipmentCommandResult installationRemove(Scope scope, long id, long child, InstallationRemove data, Revision rev) {
        var ctx = installationWriter(scope);
        var root = begin(ctx, id, rev);
        var row = installations.findByIdAndEquipmentId(child, id).orElseThrow(EquipmentManagementService::denied);
        placement(ctx, root, row);
        var host = facility(ctx, row.getFacility() == null ? null : row.getFacility().getId(), true);
        recheck(ctx);
        if (host != null) configurationDependencies.checkRemoval(host.getId(), row.getId());
        row.remove(data.removalDate());
        hosts(ctx, root, row, null, null, true);
        return placed(ctx, root, row, rev, "remove");
    }

    private EquipmentCommandResult changed(Context ctx, Equipment root, EquipmentAttributeValue row, Revision rev,
            String action, Long predecessor) {
        var d = row.getEquipmentAttributeDefinition();
        if (d.isRequired() && d.isActive()) {
            var boundary = predecessor != null ? row.getEffectiveFrom() : row.getEffectiveTo();
            if (!action.equals("create")) for (var installation : installations.findByEquipmentIdOrderByInstallationDate(root.getId())) {
                if (installation.getCommissioningDate() != null && (installation.getRemovalDate() == null
                        || midnight(installation.getRemovalDate()).isAfter(boundary))) requireCoverage(root, d, installation, false);
            }
        }
        if (action.equals("end")) {
            return finish(ctx, root, rev, "equipment.attribute.end", "EquipmentAttributeValue", row.getId(),
                    List.of(Change.value("effectiveTo", null, row.getEffectiveTo())));
        }
        var changes = new ArrayList<Change>();
        changes.add(Change.value("equipmentAttributeDefinitionId", null, d.getId()));
        changes.add(Change.value("measurementUnitId", null, row.getMeasurementUnitId()));
        changes.add(Change.value("effectiveFrom", null, row.getEffectiveFrom()));
        changes.add(Change.value("effectiveTo", null, row.getEffectiveTo()));
        if (predecessor != null) {
            changes.add(Change.value("previousValueId", null, predecessor));
            changes.add(Change.value("previousEffectiveTo", null, row.getEffectiveFrom()));
        }
        if (row.getTextValue() != null) changes.add(Change.privateField("textValue"));
        if (row.getNumericValue() != null) changes.add(Change.value("numericValue", null, row.getNumericValue()));
        if (row.getBooleanValue() != null) changes.add(Change.value("booleanValue", null, row.getBooleanValue()));
        if (row.getDateValue() != null) changes.add(Change.value("dateValue", null, row.getDateValue()));
        return finish(ctx, root, rev, "equipment.attribute." + action, "EquipmentAttributeValue", row.getId(), changes);
    }

    private EquipmentAttributeDefinition definition(Equipment root, long id) {
        return definitions.lockForEquipment(id).filter(d -> d.getEquipmentType().getId().equals(root.getEquipmentType().getId()))
                .orElseThrow(EquipmentManagementService::denied);
    }

    private EquipmentCommandResult append(Context ctx, Equipment root, EquipmentAttributeDefinition d,
            AttributeSupersede data, Revision rev, EquipmentAttributeValue prior) {
        if (!d.isActive() || !d.getEquipmentType().isActive()) throw conflict();
        if (data.effectiveTo() != null && !data.effectiveTo().isAfter(data.effectiveFrom())) throw conflict();
        var row = new EquipmentAttributeValue(data.numericValue(), data.textValue(), data.booleanValue(), data.dateValue(),
                data.effectiveFrom(), data.effectiveTo(), data.measurementUnitId(), root, d);
        if (data.measurementUnitId() != null) measurements.equipmentUnit(data.measurementUnitId(), d.getMeasurementDomainId());
        recheck(ctx);
        if (prior != null) prior.close(data.effectiveFrom());
        for (var other : values.findByEquipmentIdAndEquipmentAttributeDefinitionIdOrderByEffectiveFrom(root.getId(), d.getId()))
            if (overlaps(data.effectiveFrom(), data.effectiveTo(), other.getEffectiveFrom(), other.getEffectiveTo())) throw conflict();
        return changed(ctx, root, values.save(row), rev, prior == null ? "create" : "supersede", prior == null ? null : prior.getId());
    }

    public EquipmentCommandResult attributeCreate(Scope scope, long id, AttributeCreate data, Revision rev) {
        var ctx = writer(scope);
        var root = begin(ctx, id, rev);
        return append(ctx, root, definition(root, data.equipmentAttributeDefinitionId()),
                new AttributeSupersede(data.numericValue(), data.textValue(), data.booleanValue(), data.dateValue(),
                        data.measurementUnitId(), data.effectiveFrom(), data.effectiveTo()), rev, null);
    }

    public EquipmentCommandResult attributeSupersede(Scope scope, long id, long child, AttributeSupersede data, Revision rev) {
        var ctx = writer(scope);
        var root = begin(ctx, id, rev);
        var prior = values.findByIdAndEquipmentId(child, id).orElseThrow(EquipmentManagementService::denied);
        return append(ctx, root, definition(root, prior.getEquipmentAttributeDefinition().getId()), data, rev, prior);
    }

    public EquipmentCommandResult attributeEnd(Scope scope, long id, long child, AttributeEnd data, Revision rev) {
        var ctx = writer(scope);
        var root = begin(ctx, id, rev);
        var row = values.findByIdAndEquipmentId(child, id).orElseThrow(EquipmentManagementService::denied);
        definition(root, row.getEquipmentAttributeDefinition().getId());
        recheck(ctx);
        row.close(data.effectiveTo());
        return changed(ctx, root, row, rev, "end", null);
    }

    @Override
    @Transactional(propagation = org.springframework.transaction.annotation.Propagation.MANDATORY, readOnly = true)
    public boolean referencesUnit(long unitId) {
        return facilities.existsByOwnerOrganizationUnitIdOrManagerOrganizationUnitId(unitId, unitId)
                || equipment.existsByOwnerOrganizationUnitId(unitId);
    }
}
