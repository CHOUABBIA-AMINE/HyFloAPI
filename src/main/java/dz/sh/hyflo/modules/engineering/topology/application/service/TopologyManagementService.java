/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : TopologyManagementService
 * @CreatedOn   : 12-13-2026
 * @UpdatedOn   : 12-13-2026
 *
 * @Type        : Class
 * @Layer       : Service
 * @Module      : Modules / Engineering / Topology
 * @Package     : dz.sh.hyflo.modules.engineering.topology.application.service
 *
 * @Description : Coordinates scoped, versioned and audited network management.
 */

package dz.sh.hyflo.modules.engineering.topology.application.service;

import dz.sh.hyflo.modules.foundation.organization.application.service.OrganizationUnitScopeService.TopologyDependencies;
import dz.sh.hyflo.modules.coordination.audit.application.service.TopologyManagementAuditService;
import dz.sh.hyflo.modules.coordination.audit.application.service.TopologyManagementAuditService.Change;
import dz.sh.hyflo.modules.engineering.topology.domain.model.*;
import dz.sh.hyflo.modules.engineering.topology.infrastructure.persistence.repository.*;
import dz.sh.hyflo.modules.engineering.party.application.service.PartyFacilityReferenceService;
import dz.sh.hyflo.modules.foundation.identity.application.service.TopologyManagementAuthorizationService;
import dz.sh.hyflo.modules.foundation.identity.application.service.SessionAuthenticationService.CurrentIdentity;
import dz.sh.hyflo.modules.foundation.organization.application.service.OrganizationUnitScopeService;
import dz.sh.hyflo.modules.foundation.reference.application.service.ProductService;
import dz.sh.hyflo.modules.engineering.assets.application.service.FacilityTopologyReferenceService;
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
public class TopologyManagementService implements TopologyDependencies {
    private static final PageRequest WINDOW = PageRequest.of(0, 101);
    private final TopologyManagementAuthorizationService access;
    private final TopologyManagementAuditService audit;
    private final OrganizationUnitScopeService organization;
    private final PartyFacilityReferenceService counterparties;
    private final PipelineSystemRepository systems;
    private final PipelineRepository pipelines;
    private final PipelineSegmentRepository segments;
    private final CoordinateRepository coordinates;
    private final TopologyNodeRepository nodes;
    private final TopologyConnectionRepository connections;
    private final PipelineSupplierRepository suppliers;
    private final PipelineSystemFacilityRepository links;
    private final PipelineSystemTypeRepository systemTypes;
    private final PipelineTypeRepository pipelineTypes;
    private final OperationalStatusRepository statuses;
    private final ConnectionTypeRepository connectionTypes;
    private final FlowDirectionRepository directions;
    private final TopologyRevisionRepository revisions;
    private final FacilityTopologyReferenceService facilities;
    private final ProductService products;
    private final TopologyProductReferences productReferences;
    private final TopologyProductRegisterQuery productRegister;
    private final EquipmentPlacementDependencyService dependencies;
    private final EntityManager persistence;

    public record Scope(CurrentIdentity user, long company) {}
    public record Revision(long expectedVersion, String reason) {}
    private record Context(Scope scope, Set<Long> owners, LocalDate day, Locale locale) {}

    public record SystemProfile(
            String nameAr, String nameFr, String nameEn, Long pipelineSystemTypeId) {}

    public record Ownership(
            Long ownerOrganizationUnitId) {}

    public record Status(
            Long operationalStatusId) {}

    public record SystemLifecycle(
            LocalDate commissioningDate, LocalDate retirementDate) {}

    public record SystemProduct(
            Long productId) {}

    public record SystemCreate(
            String code, String nameAr, String nameFr, String nameEn, Long pipelineSystemTypeId,
            Long ownerOrganizationUnitId, Long operationalStatusId, LocalDate commissioningDate,
            LocalDate retirementDate, Long productId) {}

    public record PipelineProfile(
            String name, Long pipelineTypeId) {}

    public record PipelineTechnical(
            String nominalDiameter, String nominalThickness, String nominalRoughness,
            String nominalConstructionMaterial, BigDecimal lengthKm,
            BigDecimal designMaxPressureBarAbsolute, BigDecimal designMinPressureBarAbsolute,
            BigDecimal operatingMaxPressureBarAbsolute, BigDecimal operatingMinPressureBarAbsolute,
            BigDecimal designCapacity, BigDecimal operatingCapacity) {}

    public record Endpoints(
            Long departureFacilityId, Long arrivalFacilityId) {}

    public record AssetLifecycle(
            LocalDate installationDate, LocalDate commissioningDate, LocalDate decommissioningDate,
            LocalDate retirementDate) {}

    public record PipelineCreate(
            String code, String name, Long pipelineTypeId, String nominalDiameter, String nominalThickness,
            String nominalRoughness, String nominalConstructionMaterial, BigDecimal lengthKm,
            BigDecimal designMaxPressureBarAbsolute, BigDecimal designMinPressureBarAbsolute,
            BigDecimal operatingMaxPressureBarAbsolute, BigDecimal operatingMinPressureBarAbsolute,
            BigDecimal designCapacity, BigDecimal operatingCapacity, Long departureFacilityId,
            Long arrivalFacilityId, Long ownerOrganizationUnitId, Long operationalStatusId,
            LocalDate installationDate, LocalDate commissioningDate, LocalDate decommissioningDate,
            LocalDate retirementDate) {}

    public record SegmentProfile(
            String name, String terrainType) {}

    public record SegmentTechnical(
            BigDecimal outsideDiameterMm, BigDecimal wallThicknessMm, BigDecimal lengthKm, BigDecimal roughnessMm) {}

    public record SegmentChainage(
            BigDecimal startPointKm, BigDecimal endPointKm) {}

    public record SegmentManager(
            Long managerOrganizationUnitId) {}

    public record SegmentCreate(
            String code, String name, String terrainType, BigDecimal outsideDiameterMm, BigDecimal wallThicknessMm,
            BigDecimal lengthKm, BigDecimal roughnessMm, BigDecimal startPointKm, BigDecimal endPointKm,
            Long departureFacilityId, Long arrivalFacilityId, Long managerOrganizationUnitId,
            Long operationalStatusId, LocalDate installationDate, LocalDate commissioningDate,
            LocalDate decommissioningDate, LocalDate retirementDate) {}

    public record CoordinateCorrection(
            BigDecimal latitudeDeg, BigDecimal longitudeDeg, BigDecimal elevationM, BigDecimal chainageKm) {}

    public record CoordinateCreate(
            int sequence, BigDecimal latitudeDeg, BigDecimal longitudeDeg, BigDecimal elevationM,
            BigDecimal chainageKm) {}

    public record NodeCorrection(
            String name) {}

    public record ConnectionCorrection(
            NodeSelection from, NodeSelection to, Long pipelineSegmentId, Long connectionTypeId,
            Long flowDirectionId) {}

    public record ConnectionCreate(
            String code, NodeSelection from, NodeSelection to, Long pipelineSegmentId, Long connectionTypeId,
            Long flowDirectionId) {}

    public record SupplierCorrection(
            Long partyId, Long pipelineSegmentId, LocalDate supplyDate, String contractReference,
            String batchReference) {}

    public record SupplierCreate(
            Long partyId, Long pipelineSegmentId, LocalDate supplyDate, String contractReference,
            String batchReference) {}

    public record SystemFacilityLink(
            Long facilityId) {}

    public record NewNode(
            String code, String name, Long facilityId) {}

    public record NodeSelection(
            Long nodeId, NewNode newNode) {}

    public record Reference(
            Long id, String code, String label, Boolean active) {}

    public record LookupPage(
            List<Reference> items, Long nextAfterId) {}

    public record CommandResult(
            Long systemId, Long version, Long resourceId) {}

    public record SystemDetail(
            Long systemId, Long version, boolean revisionBlocked, String code, String nameAr, String nameFr,
            String nameEn, LocalDate commissioningDate, LocalDate retirementDate, Long productId,
            Reference product, Long ownerOrganizationUnitId, Reference ownerOrganizationUnit,
            Long pipelineSystemTypeId, Reference pipelineSystemType, Long operationalStatusId,
            Reference operationalStatus) {}

    public record SystemPage(
            List<SystemDetail> items, Long nextAfterId) {}

    public record PipelineDetail(
            Long systemId, Long pipelineId, Long version, boolean revisionBlocked, String code, String name,
            String nominalDiameter, String nominalThickness, BigDecimal lengthKm,
            String nominalRoughness, BigDecimal designMaxPressureBarAbsolute,
            BigDecimal designMinPressureBarAbsolute, BigDecimal operatingMaxPressureBarAbsolute,
            BigDecimal operatingMinPressureBarAbsolute, BigDecimal designCapacity,
            BigDecimal operatingCapacity, LocalDate installationDate, LocalDate commissioningDate,
            LocalDate decommissioningDate, LocalDate retirementDate, String nominalConstructionMaterial,
            Long ownerOrganizationUnitId, Reference ownerOrganizationUnit, Long departureFacilityId,
            Reference departureFacility, Long arrivalFacilityId, Reference arrivalFacility,
            Long pipelineTypeId, Reference pipelineType, Long operationalStatusId,
            Reference operationalStatus, String lengthUnit, String pressureUnit, String capacityUnit) {}

    public record PipelinePage(
            Long systemId, Long version, boolean revisionBlocked, List<PipelineDetail> items, Long nextAfterId) {}

    public record SegmentDetail(
            Long systemId, Long pipelineId, Long segmentId, Long version, boolean revisionBlocked, String code,
            String name, BigDecimal outsideDiameterMm, BigDecimal wallThicknessMm, BigDecimal lengthKm,
            BigDecimal roughnessMm, BigDecimal startPointKm, BigDecimal endPointKm,
            LocalDate installationDate, LocalDate commissioningDate, LocalDate decommissioningDate,
            LocalDate retirementDate, String terrainType, Long managerOrganizationUnitId,
            Reference managerOrganizationUnit, Long constructionMaterialId, Long exteriorCoatingId,
            Long interiorCoatingId, Long departureFacilityId, Reference departureFacility,
            Long arrivalFacilityId, Reference arrivalFacility, Long operationalStatusId,
            Reference operationalStatus, String lengthUnit, String chainageUnit, String dimensionUnit) {}

    public record SegmentPage(
            Long systemId, Long pipelineId, Long version, boolean revisionBlocked, List<SegmentDetail> items,
            Long nextAfterId) {}

    public record CoordinateEntry(
            Long systemId, Long pipelineId, Long segmentId, Long coordinateId, Long version, boolean revisionBlocked,
            int sequence, BigDecimal latitudeDeg, BigDecimal longitudeDeg, BigDecimal elevationM,
            BigDecimal chainageKm, String datum, String angularUnit, String elevationUnit,
            String chainageUnit) {}

    public record CoordinatePage(
            Long systemId, Long pipelineId, Long segmentId, Long version, boolean revisionBlocked,
            List<CoordinateEntry> items, Integer nextAfterSequence) {}

    public record NodeEntry(
            Long systemId, Long nodeId, Long version, boolean revisionBlocked, String code, String name,
            Long facilityId, Reference facility) {}

    public record NodePage(
            Long systemId, Long version, boolean revisionBlocked, List<NodeEntry> items, Long nextAfterId) {}

    public record ConnectionEntry(
            Long systemId, Long connectionId, Long version, boolean revisionBlocked, String code, Long fromNodeId,
            Long toNodeId, Long pipelineSegmentId, Long connectionTypeId, Reference connectionType,
            Long flowDirectionId, Reference flowDirection) {}

    public record ConnectionPage(
            Long systemId, Long version, boolean revisionBlocked, List<ConnectionEntry> items, Long nextAfterId) {}

    public record SupplierEntry(
            Long systemId, Long pipelineId, Long supplierId, Long version, boolean revisionBlocked,
            LocalDate supplyDate, String contractReference, String batchReference, Long partyId,
            Reference party, Long pipelineSegmentId) {}

    public record SupplierPage(
            Long systemId, Long pipelineId, Long version, boolean revisionBlocked, List<SupplierEntry> items,
            Long nextAfterId) {}

    public record SystemFacilityEntry(
            Long systemId, Long associationId, Long version, boolean revisionBlocked, Long facilityId,
            Reference facility) {}

    public record SystemFacilityPage(
            Long systemId, Long version, boolean revisionBlocked, List<SystemFacilityEntry> items, Long nextAfterId) {}

    /** An explicitly recorded facility-system association. The version belongs to the system aggregate. */
    public record FacilitySystemEntry(
            Long facilityId, Long associationId, Long systemId, Long version,
            boolean revisionBlocked, Reference system) {}

    public record FacilitySystemPage(
            Long facilityId, List<FacilitySystemEntry> items, Long nextAfterId) {}

    private static LocalDate today() { return LocalDate.now(ZoneOffset.UTC); }
    private static AccessDeniedException denied() { return new AccessDeniedException("Access denied"); }
    private static IllegalStateException conflict() { return new IllegalStateException("Network conflict"); }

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
        return new Context(scope, owners, day, locale);
    }

    private Context reader(Scope scope, Locale locale) {
        access.read(scope.user(), scope.company());
        return context(scope, locale);
    }

    private Context writer(Scope scope) {
        access.write(scope.user(), scope.company());
        return context(scope, Locale.ROOT);
    }

    private void requireUnit(Context ctx, Long unit) {
        if (unit != null && (!ctx.owners().contains(unit)
                || !organization.lockFacilityUnit(ctx.scope().company(), unit, ctx.day()))) throw denied();
    }

    private void recheck(Context ctx) {
        if (!ctx.day().equals(today())) throw conflict();
        access.write(ctx.scope().user(), ctx.scope().company());
    }

    private PipelineSystem system(Context ctx, long id) {
        return systems.findById(id).filter(x -> ctx.owners().contains(x.getOwnerOrganizationUnitId()))
                .orElseThrow(TopologyManagementService::denied);
    }

    private boolean blocked(PipelineSystem system) {
        return revisions.existsByPipelineSystemId(system.getId());
    }

    private PipelineSystem begin(Context ctx, long id, Revision revision) {
        var root = systems.lockForManagement(id).orElseThrow(TopologyManagementService::denied);
        requireUnit(ctx, root.getOwnerOrganizationUnitId());
        recheck(ctx);
        if (root.getVersion() != revision.expectedVersion() || blocked(root)) throw conflict();
        return root;
    }

    private Pipeline pipeline(Context ctx, long systemId, long id, boolean write) {
        var row = pipelines.findById(id).filter(x -> x.getPipelineSystem().getId() == systemId
                && ctx.owners().contains(x.getOwnerOrganizationUnitId())).orElseThrow(TopologyManagementService::denied);
        if (write) {
            requireUnit(ctx, row.getOwnerOrganizationUnitId());
            endpoints(ctx, row.getDepartureFacilityId(), row.getArrivalFacilityId(), false);
        }
        return row;
    }

    private PipelineSegment segment(Context ctx, long pipelineId, long id, boolean write) {
        var row = segments.findById(id).filter(x -> x.getPipeline().getId() == pipelineId)
                .orElseThrow(TopologyManagementService::denied);
        if (write) {
            requireUnit(ctx, row.getManagerOrganizationUnitId());
            endpoints(ctx, row.getDepartureFacilityId(), row.getArrivalFacilityId(), false);
        }
        return row;
    }

    private void endpoints(Context ctx, Long departure, Long arrival, boolean current) {
        java.util.stream.Stream.of(departure, arrival).filter(Objects::nonNull).distinct().sorted()
                .forEach(id -> requireFacility(ctx, id, current));
    }

    private void requireFacility(Context ctx, Long id, boolean current) {
        if (id != null && !facilities.selected(ctx.owners(), ctx.day(), id, true).current() && current)
            throw conflict();
    }

    private Reference facility(Context ctx, Long id) {
        if (id == null) return null;
        var f = facilities.selected(ctx.owners(), ctx.day(), id, false);
        return new Reference(id, f.code(), f.name(), f.current());
    }

    private Reference unit(Context ctx, Long id) {
        if (id == null) return null;
        var u = organization.recordedUnit(ctx.scope().company(), id, ctx.day());
        if (u == null) throw denied();
        return new Reference(id, u.code(), label(ctx.locale(), u.code(), u.ar(), u.fr(), u.en()), true);
    }

    private Reference product(Context ctx, Long id) {
        if (id == null) return null;
        var p = products.recordedProduct(id);
        return p == null ? null : new Reference(id, p.code(), label(ctx.locale(), p.code(), p.ar(), p.fr(), p.en()), p.active());
    }

    private Reference party(long id) {
        var p = counterparties.party(id);
        return p == null ? null : new Reference(id, p.code(), p.legalName(), null);
    }

    private Reference reference(Locale locale, PipelineSystemType row) {
        return new Reference(row.getId(), row.getCode(),
                label(locale, row.getCode(), row.getNameAr(), row.getNameFr(), row.getNameEn()), row.isActive());
    }

    private PipelineSystemType pipelineSystemType(long id) {
        return systemTypes.lockForManagement(id).filter(PipelineSystemType::isActive).orElseThrow(TopologyManagementService::conflict);
    }

    private Reference reference(Locale locale, PipelineType row) {
        return new Reference(row.getId(), row.getCode(),
                label(locale, row.getCode(), row.getNameAr(), row.getNameFr(), row.getNameEn()), row.isActive());
    }

    private PipelineType pipelineType(long id) {
        return pipelineTypes.lockForManagement(id).filter(PipelineType::isActive).orElseThrow(TopologyManagementService::conflict);
    }

    private Reference reference(Locale locale, OperationalStatus row) {
        return new Reference(row.getId(), row.getCode(),
                label(locale, row.getCode(), row.getNameAr(), row.getNameFr(), row.getNameEn()), row.isActive());
    }

    private OperationalStatus operationalStatus(long id) {
        return statuses.lockForManagement(id).filter(OperationalStatus::isActive).orElseThrow(TopologyManagementService::conflict);
    }

    private Reference reference(Locale locale, ConnectionType row) {
        return new Reference(row.getId(), row.getCode(),
                label(locale, row.getCode(), row.getNameAr(), row.getNameFr(), row.getNameEn()), row.isActive());
    }

    private ConnectionType connectionType(long id) {
        return connectionTypes.lockForManagement(id).filter(ConnectionType::isActive).orElseThrow(TopologyManagementService::conflict);
    }

    private Reference reference(Locale locale, FlowDirection row) {
        return new Reference(row.getId(), row.getCode(),
                label(locale, row.getCode(), row.getNameAr(), row.getNameFr(), row.getNameEn()), row.isActive());
    }

    private FlowDirection flowDirection(long id) {
        return directions.lockForManagement(id).filter(FlowDirection::isActive).orElseThrow(TopologyManagementService::conflict);
    }

    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public LookupPage lookupPage(Scope scope, String catalog, long after, String search, Locale locale) {
        var ctx = reader(scope, locale);
        if (search != null && !Set.of("owners", "facilities", "parties").contains(catalog)) throw new IllegalArgumentException();
        String pattern = prefix(search);
        List<Reference> entries = switch (catalog) {
            case "owners" -> organization.facilityUnits(scope.company(), ctx.day(), after, pattern).stream()
                    .map(u -> new Reference(u.id(), u.code(), label(locale, u.code(), u.ar(), u.fr(), u.en()), true)).toList();
            case "parties" -> counterparties.parties(after, pattern).stream()
                    .map(p -> new Reference(p.id(), p.code(), p.legalName(), null)).toList();
            case "facilities" -> facilities.page(ctx.owners(), ctx.day(), after, pattern).stream()
                    .map(f -> new Reference(f.id(), f.code(), f.name(), f.current())).toList();
            case "products" -> products.facilityProducts(after).stream()
                    .map(p -> new Reference(p.id(), p.code(), label(locale, p.code(), p.ar(), p.fr(), p.en()), p.active())).toList();
            case "system-types" -> systemTypes.findByActiveTrueAndIdGreaterThanOrderById(after, WINDOW).stream()
                    .map(r -> reference(locale, r)).toList();
            case "pipeline-types" -> pipelineTypes.findByActiveTrueAndIdGreaterThanOrderById(after, WINDOW).stream()
                    .map(r -> reference(locale, r)).toList();
            case "operational-statuses" -> statuses.findByActiveTrueAndIdGreaterThanOrderById(after, WINDOW).stream()
                    .map(r -> reference(locale, r)).toList();
            case "connection-types" -> connectionTypes.findByActiveTrueAndIdGreaterThanOrderById(after, WINDOW).stream()
                    .map(r -> reference(locale, r)).toList();
            case "flow-directions" -> directions.findByActiveTrueAndIdGreaterThanOrderById(after, WINDOW).stream()
                    .map(r -> reference(locale, r)).toList();
            default -> throw new IllegalArgumentException();
        };
        return new LookupPage(entries.stream().limit(100).toList(), entries.size() > 100 ? entries.get(99).id() : null);
    }

    private SystemDetail project(Context ctx, PipelineSystem root, boolean frozen, PipelineSystem row) {
        return new SystemDetail(
                row.getId(), root.getVersion(), frozen, row.getCode(), row.getNameAr(), row.getNameFr(), row.getNameEn(),
                row.getCommissioningDate(), row.getRetirementDate(), row.getProductId(),
                product(ctx, row.getProductId()), row.getOwnerOrganizationUnitId(),
                unit(ctx, row.getOwnerOrganizationUnitId()),
                (row.getPipelineSystemType() == null ? null : row.getPipelineSystemType().getId()),
                reference(ctx.locale(), row.getPipelineSystemType()),
                (row.getOperationalStatus() == null ? null : row.getOperationalStatus().getId()),
                reference(ctx.locale(), row.getOperationalStatus()));
    }

    private PipelineDetail project(Context ctx, PipelineSystem root, boolean frozen, Pipeline row) {
        return new PipelineDetail(
                root.getId(), row.getId(), root.getVersion(), frozen, row.getCode(), row.getName(),
                row.getNominalDiameter(), row.getNominalThickness(), row.getLengthKm(),
                row.getNominalRoughness(), row.getDesignMaxPressureBarAbsolute(),
                row.getDesignMinPressureBarAbsolute(), row.getOperatingMaxPressureBarAbsolute(),
                row.getOperatingMinPressureBarAbsolute(), row.getDesignCapacity(),
                row.getOperatingCapacity(), row.getInstallationDate(), row.getCommissioningDate(),
                row.getDecommissioningDate(), row.getRetirementDate(),
                row.getNominalConstructionMaterial(), row.getOwnerOrganizationUnitId(),
                unit(ctx, row.getOwnerOrganizationUnitId()), row.getDepartureFacilityId(),
                facility(ctx, row.getDepartureFacilityId()), row.getArrivalFacilityId(),
                facility(ctx, row.getArrivalFacilityId()),
                (row.getPipelineType() == null ? null : row.getPipelineType().getId()),
                reference(ctx.locale(), row.getPipelineType()),
                (row.getOperationalStatus() == null ? null : row.getOperationalStatus().getId()),
                reference(ctx.locale(), row.getOperationalStatus()), "KILOMETRE", "BAR_ABSOLUTE",
                "CUBIC_METRE_PER_HOUR");
    }

    private SegmentDetail project(Context ctx, PipelineSystem root, boolean frozen, long pipelineId, PipelineSegment row) {
        return new SegmentDetail(
                root.getId(), pipelineId, row.getId(), root.getVersion(), frozen, row.getCode(), row.getName(),
                row.getOutsideDiameterMm(), row.getWallThicknessMm(), row.getLengthKm(),
                row.getRoughnessMm(), row.getStartPointKm(), row.getEndPointKm(),
                row.getInstallationDate(), row.getCommissioningDate(), row.getDecommissioningDate(),
                row.getRetirementDate(), row.getTerrainType(), row.getManagerOrganizationUnitId(),
                unit(ctx, row.getManagerOrganizationUnitId()), row.getConstructionMaterialId(),
                row.getExteriorCoatingId(), row.getInteriorCoatingId(), row.getDepartureFacilityId(),
                facility(ctx, row.getDepartureFacilityId()), row.getArrivalFacilityId(),
                facility(ctx, row.getArrivalFacilityId()),
                (row.getOperationalStatus() == null ? null : row.getOperationalStatus().getId()),
                reference(ctx.locale(), row.getOperationalStatus()), "KILOMETRE", "KILOMETRE",
                "MILLIMETRE");
    }

    private CoordinateEntry project(Context ctx, PipelineSystem root, boolean frozen, long pipelineId, long segmentId, Coordinate row) {
        return new CoordinateEntry(
                root.getId(), pipelineId, segmentId, row.getId(), root.getVersion(), frozen, row.getSequence(),
                row.getLatitude(), row.getLongitude(), row.getElevationM(), row.getChainageKm(), "WGS84",
                "DEGREE", "METRE", "KILOMETRE");
    }

    private NodeEntry project(Context ctx, PipelineSystem root, boolean frozen, TopologyNode row) {
        return new NodeEntry(
                root.getId(), row.getId(), root.getVersion(), frozen, row.getCode(), row.getName(), row.getFacilityId(),
                facility(ctx, row.getFacilityId()));
    }

    private ConnectionEntry project(Context ctx, PipelineSystem root, boolean frozen, TopologyConnection row) {
        checkConnection(ctx, root, row, false);
        return new ConnectionEntry(
                root.getId(), row.getId(), root.getVersion(), frozen, row.getCode(),
                (row.getFromTopologyNode() == null ? null : row.getFromTopologyNode().getId()),
                (row.getToTopologyNode() == null ? null : row.getToTopologyNode().getId()),
                (row.getPipelineSegment() == null ? null : row.getPipelineSegment().getId()),
                (row.getConnectionType() == null ? null : row.getConnectionType().getId()),
                reference(ctx.locale(), row.getConnectionType()),
                (row.getFlowDirection() == null ? null : row.getFlowDirection().getId()),
                reference(ctx.locale(), row.getFlowDirection()));
    }

    private SupplierEntry project(Context ctx, PipelineSystem root, boolean frozen, long pipelineId, PipelineSupplier row) {
        if (row.getPipelineSegment() != null && row.getPipelineSegment().getPipeline().getId() != pipelineId)
            throw denied();
        return new SupplierEntry(
                root.getId(), pipelineId, row.getId(), root.getVersion(), frozen, row.getSupplyDate(),
                row.getContractReference(), row.getBatchReference(), row.getPartyId(),
                party(row.getPartyId()),
                (row.getPipelineSegment() == null ? null : row.getPipelineSegment().getId()));
    }

    private SystemFacilityEntry project(Context ctx, PipelineSystem root, boolean frozen, PipelineSystemFacility row) {
        return new SystemFacilityEntry(
                root.getId(), row.getId(), root.getVersion(), frozen, row.getFacilityId(),
                facility(ctx, row.getFacilityId()));
    }

    public record SystemRegisterFilters(Long ownerId, Long productId, Long systemTypeId, Long statusId) {}
    public record PipelineRegisterFilters(Long systemId, Long ownerId, Long productId, Long pipelineTypeId, Long statusId) {}
    public record SystemRegisterEntry(Long id, String code, String name, Reference product,
            Reference systemType, Reference operationalStatus, Reference ownerOrganizationUnit) {}
    public record PipelineRegisterEntry(Long id, String code, String name, Reference pipelineSystem,
            Reference product, Reference pipelineType, BigDecimal lengthKm, String nominalDiameter,
            Reference operationalStatus, Reference ownerOrganizationUnit) {}

    private static Reference registerUnit(Locale locale, OrganizationUnitScopeService.FacilityUnit row) {
        if (row == null) throw denied();
        return new Reference(row.id(), row.code(), label(locale, row.code(), row.ar(), row.fr(), row.en()), true);
    }

    private static Reference registerProduct(Locale locale, ProductService.Entry row) {
        return row == null ? null : new Reference(row.id(), row.code(),
                label(locale, row.code(), row.ar(), row.fr(), row.en()), row.active());
    }

    private static PageRequest registerRequest(RegisterPageQuery query, Set<String> fields) {
        if (!fields.contains(query.sortField()) || query.offset() > Integer.MAX_VALUE)
            throw new IllegalArgumentException("Unsupported register sort or offset");
        var direction = Sort.Direction.valueOf(query.sortDirection().name());
        String path = switch (query.sortField()) {
            case "status" -> "operationalStatus.code";
            case "pipelineSystem" -> "pipelineSystem.code";
            case "product" -> "id"; // Product sort is handled by the dedicated query below.
            default -> query.sortField();
        };
        var sort = Sort.by(direction, path);
        if (!path.equals("id")) sort = sort.and(Sort.by("id"));
        return PageRequest.of(query.page(), query.size(), sort);
    }

    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public RegisterPageResult<SystemRegisterEntry> systemRegister(Scope scope, RegisterPageQuery query,
            SystemRegisterFilters filters, Locale locale) {
        var ctx = reader(scope, locale);
        var request = registerRequest(query, Set.of("code", "id", "status", "product"));
        String pattern = "%" + prefix(query.search());
        var rows = query.sortField().equals("product")
                ? productRegister.systems(ctx.owners(), filters.ownerId(), filters.productId(),
                        filters.systemTypeId(), filters.statusId(), pattern,
                        PageRequest.of(query.page(), query.size()), query.sortDirection() == RegisterPageQuery.SortDirection.DESC,
                        productReferences::codes)
                : systems.registerPage(ctx.owners(), filters.ownerId(), filters.productId(),
                        filters.systemTypeId(), filters.statusId(), pattern, request);
        var units = organization.recordedUnits(scope.company(), rows.getContent().stream()
                .map(PipelineSystem::getOwnerOrganizationUnitId).collect(java.util.stream.Collectors.toSet()), ctx.day());
        var productLabels = products.recordedProducts(rows.getContent().stream()
                .map(PipelineSystem::getProductId).filter(Objects::nonNull).collect(java.util.stream.Collectors.toSet()));
        var items = rows.getContent().stream().map(row -> new SystemRegisterEntry(row.getId(), row.getCode(),
                label(locale, row.getCode(), row.getNameAr(), row.getNameFr(), row.getNameEn()),
                row.getProductId() == null ? null : registerProduct(locale, productLabels.get(row.getProductId())),
                reference(locale, row.getPipelineSystemType()), reference(locale, row.getOperationalStatus()),
                registerUnit(locale, units.get(row.getOwnerOrganizationUnitId())))).toList();
        return new RegisterPageResult<>(items, query.page(), query.size(), rows.getTotalElements());
    }

    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public RegisterPageResult<PipelineRegisterEntry> pipelineRegister(Scope scope, RegisterPageQuery query,
            PipelineRegisterFilters filters, Locale locale) {
        var ctx = reader(scope, locale);
        var request = registerRequest(query, Set.of("code", "name", "lengthKm", "id", "status", "pipelineSystem", "product"));
        String pattern = "%" + prefix(query.search());
        var rows = query.sortField().equals("product")
                ? productRegister.pipelines(ctx.owners(), filters.systemId(), filters.ownerId(), filters.productId(),
                        filters.pipelineTypeId(), filters.statusId(), pattern, PageRequest.of(query.page(), query.size()),
                        query.sortDirection() == RegisterPageQuery.SortDirection.DESC, productReferences::codes)
                : pipelines.registerPage(ctx.owners(), filters.systemId(), filters.ownerId(), filters.productId(),
                        filters.pipelineTypeId(), filters.statusId(), pattern, request);
        var units = organization.recordedUnits(scope.company(), rows.getContent().stream()
                .map(Pipeline::getOwnerOrganizationUnitId).collect(java.util.stream.Collectors.toSet()), ctx.day());
        var productLabels = products.recordedProducts(rows.getContent().stream()
                .map(row -> row.getPipelineSystem().getProductId()).filter(Objects::nonNull)
                .collect(java.util.stream.Collectors.toSet()));
        var items = rows.getContent().stream().map(row -> {
            var root = row.getPipelineSystem();
            return new PipelineRegisterEntry(row.getId(), row.getCode(), row.getName(),
                    new Reference(root.getId(), root.getCode(), label(locale, root.getCode(), root.getNameAr(),
                            root.getNameFr(), root.getNameEn()), null),
                    root.getProductId() == null ? null : registerProduct(locale, productLabels.get(root.getProductId())),
                    reference(locale, row.getPipelineType()), row.getLengthKm(), row.getNominalDiameter(),
                    reference(locale, row.getOperationalStatus()), registerUnit(locale, units.get(row.getOwnerOrganizationUnitId())));
        }).toList();
        return new RegisterPageResult<>(items, query.page(), query.size(), rows.getTotalElements());
    }

    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public SystemPage systemPage(Scope scope, long after, String search, Locale locale) {
        var ctx = reader(scope, locale);
        var rows = systems.managementPage(ctx.owners(), after, prefix(search), WINDOW);
        var items = rows.stream().limit(100).map(row -> project(ctx, row, blocked(row), row)).toList();
        return new SystemPage(items,
                rows.size() > 100 ? rows.get(99).getId() : null);
    }

    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public SystemDetail systemDetail(Scope scope, long systemId, Locale locale) {
        var ctx = reader(scope, locale);
        var root = system(ctx, systemId);
        boolean frozen = blocked(root);
        return project(ctx, root, frozen, root);
    }

    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public PipelinePage pipelinePage(Scope scope, long systemId, long after, String search, Locale locale) {
        var ctx = reader(scope, locale);
        var root = system(ctx, systemId);
        boolean frozen = blocked(root);
        var rows = pipelines.managementPage(systemId, ctx.owners(), after, prefix(search), WINDOW);
        var items = rows.stream().limit(100).map(row -> project(ctx, root, frozen, row)).toList();
        return new PipelinePage(systemId, root.getVersion(), frozen, items,
                rows.size() > 100 ? rows.get(99).getId() : null);
    }

    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public PipelineDetail independentPipelineDetail(Scope scope, long pipelineId, Locale locale) {
        var ctx = reader(scope, locale);
        var line = pipelines.findOwnerDetail(pipelineId, ctx.owners())
                .orElseThrow(TopologyManagementService::denied);
        var root = line.getPipelineSystem();
        return project(ctx, root, blocked(root), line);
    }

    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public PipelineDetail pipelineDetail(Scope scope, long systemId, long pipelineId, Locale locale) {
        var ctx = reader(scope, locale);
        var root = system(ctx, systemId);
        boolean frozen = blocked(root);
        var line = pipeline(ctx, systemId, pipelineId, false);
        return project(ctx, root, frozen, line);
    }

    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public SegmentPage segmentPage(Scope scope, long systemId, long pipelineId, long after, String search, Locale locale) {
        var ctx = reader(scope, locale);
        var root = system(ctx, systemId);
        boolean frozen = blocked(root);
        var line = pipeline(ctx, systemId, pipelineId, false);
        var rows = segments.managementPage(pipelineId, after, prefix(search), WINDOW);
        var items = rows.stream().limit(100).map(row -> project(ctx, root, frozen, pipelineId, row)).toList();
        return new SegmentPage(systemId, pipelineId, root.getVersion(), frozen, items,
                rows.size() > 100 ? rows.get(99).getId() : null);
    }

    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public SegmentDetail segmentDetail(Scope scope, long systemId, long pipelineId, long segmentId, Locale locale) {
        var ctx = reader(scope, locale);
        var root = system(ctx, systemId);
        boolean frozen = blocked(root);
        var line = pipeline(ctx, systemId, pipelineId, false);
        var section = segment(ctx, pipelineId, segmentId, false);
        return project(ctx, root, frozen, pipelineId, section);
    }

    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public CoordinatePage coordinatePage(Scope scope, long systemId, long pipelineId, long segmentId, int after, Locale locale) {
        var ctx = reader(scope, locale);
        var root = system(ctx, systemId);
        boolean frozen = blocked(root);
        var line = pipeline(ctx, systemId, pipelineId, false);
        var section = segment(ctx, pipelineId, segmentId, false);
        var rows = coordinates.managementPage(segmentId, after, WINDOW);
        var items = rows.stream().limit(100).map(row -> project(ctx, root, frozen, pipelineId, segmentId, row)).toList();
        return new CoordinatePage(systemId, pipelineId, segmentId, root.getVersion(), frozen, items,
                rows.size() > 100 ? rows.get(99).getSequence() : null);
    }

    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public NodePage nodePage(Scope scope, long systemId, long after, Locale locale) {
        var ctx = reader(scope, locale);
        var root = system(ctx, systemId);
        boolean frozen = blocked(root);
        var rows = nodes.managementPage(systemId, after, WINDOW);
        var items = rows.stream().limit(100).map(row -> project(ctx, root, frozen, row)).toList();
        return new NodePage(systemId, root.getVersion(), frozen, items,
                rows.size() > 100 ? rows.get(99).getId() : null);
    }

    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public ConnectionPage connectionPage(Scope scope, long systemId, long after, Locale locale) {
        var ctx = reader(scope, locale);
        var root = system(ctx, systemId);
        boolean frozen = blocked(root);
        var rows = connections.managementPage(systemId, after, WINDOW);
        var items = rows.stream().limit(100).map(row -> project(ctx, root, frozen, row)).toList();
        return new ConnectionPage(systemId, root.getVersion(), frozen, items,
                rows.size() > 100 ? rows.get(99).getId() : null);
    }

    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public SupplierPage supplierPage(Scope scope, long systemId, long pipelineId, long after, Locale locale) {
        var ctx = reader(scope, locale);
        var root = system(ctx, systemId);
        boolean frozen = blocked(root);
        var line = pipeline(ctx, systemId, pipelineId, false);
        var rows = suppliers.managementPage(pipelineId, after, WINDOW);
        var items = rows.stream().limit(100).map(row -> project(ctx, root, frozen, pipelineId, row)).toList();
        return new SupplierPage(systemId, pipelineId, root.getVersion(), frozen, items,
                rows.size() > 100 ? rows.get(99).getId() : null);
    }

    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public SystemFacilityPage systemFacilityPage(Scope scope, long systemId, long after, Locale locale) {
        var ctx = reader(scope, locale);
        var root = system(ctx, systemId);
        boolean frozen = blocked(root);
        var rows = links.managementPage(systemId, after, WINDOW);
        var items = rows.stream().limit(100).map(row -> project(ctx, root, frozen, row)).toList();
        return new SystemFacilityPage(systemId, root.getVersion(), frozen, items,
                rows.size() > 100 ? rows.get(99).getId() : null);
    }


    /** Read a facility's recorded system memberships without scanning company systems or
     * deriving membership from geographic or endpoint context. Both Facility and System
     * are independently re-admitted before a single association is disclosed. */
    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public FacilitySystemPage facilitySystemPage(Scope scope, long facilityId, long after, Locale locale) {
        var ctx = reader(scope, locale);
        facilities.selected(ctx.owners(), ctx.day(), facilityId, false);
        var rows = links.facilityManagementPage(facilityId, after, WINDOW);
        var items = rows.stream().limit(100).map(row -> {
            var root = system(ctx, row.getPipelineSystem().getId());
            return new FacilitySystemEntry(facilityId, row.getId(), root.getId(),
                    root.getVersion(), blocked(root), new Reference(root.getId(), root.getCode(),
                    label(locale, root.getCode(), root.getNameAr(), root.getNameFr(), root.getNameEn()), true));
        }).toList();
        return new FacilitySystemPage(facilityId, items,
                rows.size() > 100 ? rows.get(99).getId() : null);
    }

    private void checkInterval(PipelineSegment row, LocalDate day) {
        if ((row.getRetirementDate() == null || row.getRetirementDate().isAfter(day))
                && (row.getDecommissioningDate() == null || row.getDecommissioningDate().isAfter(day))
                && segments.overlaps(row.getPipeline().getId(), row.getId() == null ? 0 : row.getId(),
                day, row.getStartPointKm(), row.getEndPointKm())) throw conflict();
    }

    private void checkOrder(Coordinate row) {
        if (row.getChainageKm() != null && coordinates.outOfOrder(row.getPipelineSegment().getId(),
                row.getSequence(), row.getChainageKm())) throw conflict();
    }

    private void checkConnection(Context ctx, PipelineSystem root, TopologyConnection row, boolean write) {
        var from = row.getFromTopologyNode();
        var to = row.getToTopologyNode();
        if (write) {
            lockNodes(ctx, root.getId(), from.getId(), to.getId());
        } else {
            facility(ctx, from.getFacilityId());
            facility(ctx, to.getFacilityId());
        }
        if (row.getPipelineSegment() != null) {
            attributed(ctx, root.getId(), row.getPipelineSegment().getId(), write);
        }
    }

    private PipelineSegment attributed(Context ctx, long systemId, Long id, boolean write) {
        if (id == null) return null;
        var row = segments.findById(id).orElseThrow(TopologyManagementService::denied);
        var line = pipeline(ctx, systemId, row.getPipeline().getId(), write);
        return segment(ctx, line.getId(), id, write);
    }

    private void lockNodes(Context ctx, long systemId, Long... ids) {
        java.util.stream.Stream.of(ids).filter(Objects::nonNull).distinct().sorted().forEach(id -> {
            if (!connections.usesNode(systemId, id)) throw denied();
            var row = nodes.lockForManagement(id).orElseThrow(TopologyManagementService::denied);
            if (connections.sharesNode(systemId, id)) throw conflict();
            if (connections.hasUnscopedAttribution(systemId, id, ctx.owners())) throw denied();
            requireFacility(ctx, row.getFacilityId(), false);
        });
    }

    private TopologyNode selectNode(Context ctx, NodeSelection selection) {
        if ((selection.nodeId() == null) == (selection.newNode() == null)) throw new IllegalArgumentException();
        if (selection.nodeId() != null) return nodes.findById(selection.nodeId()).orElseThrow(TopologyManagementService::denied);
        var data = selection.newNode();
        requireFacility(ctx, data.facilityId(), true);
        recheck(ctx);
        return nodes.save(new TopologyNode(data.code(), data.name(), data.facilityId()));
    }

    private static void consistent(Long left, Long right) {
        if (left != null && right != null && !left.equals(right)) throw conflict();
    }

    private static Object numeric(BigDecimal value) {
        return value == null ? null : value.stripTrailingZeros().toPlainString();
    }

    private static Map<String, Object> snapshot(PipelineSystem row) {
        Map<String, Object> values = new LinkedHashMap<>();
        values.put("code", row.getCode());
        values.put("nameAr", row.getNameAr());
        values.put("nameFr", row.getNameFr());
        values.put("nameEn", row.getNameEn());
        values.put("commissioningDate", row.getCommissioningDate());
        values.put("retirementDate", row.getRetirementDate());
        values.put("productId", row.getProductId());
        values.put("ownerOrganizationUnitId", row.getOwnerOrganizationUnitId());
        values.put("pipelineSystemTypeId", (row.getPipelineSystemType() == null ? null : row.getPipelineSystemType().getId()));
        values.put("operationalStatusId", (row.getOperationalStatus() == null ? null : row.getOperationalStatus().getId()));
        return values;
    }

    private static Map<String, Object> snapshot(Pipeline row) {
        Map<String, Object> values = new LinkedHashMap<>();
        values.put("code", row.getCode());
        values.put("name", row.getName());
        values.put("nominalDiameter", row.getNominalDiameter());
        values.put("nominalThickness", row.getNominalThickness());
        values.put("lengthKm", numeric(row.getLengthKm()));
        values.put("nominalRoughness", row.getNominalRoughness());
        values.put("designMaxPressureBarAbsolute", numeric(row.getDesignMaxPressureBarAbsolute()));
        values.put("designMinPressureBarAbsolute", numeric(row.getDesignMinPressureBarAbsolute()));
        values.put("operatingMaxPressureBarAbsolute", numeric(row.getOperatingMaxPressureBarAbsolute()));
        values.put("operatingMinPressureBarAbsolute", numeric(row.getOperatingMinPressureBarAbsolute()));
        values.put("designCapacity", numeric(row.getDesignCapacity()));
        values.put("operatingCapacity", numeric(row.getOperatingCapacity()));
        values.put("installationDate", row.getInstallationDate());
        values.put("commissioningDate", row.getCommissioningDate());
        values.put("decommissioningDate", row.getDecommissioningDate());
        values.put("retirementDate", row.getRetirementDate());
        values.put("nominalConstructionMaterial", row.getNominalConstructionMaterial());
        values.put("ownerOrganizationUnitId", row.getOwnerOrganizationUnitId());
        values.put("departureFacilityId", row.getDepartureFacilityId());
        values.put("arrivalFacilityId", row.getArrivalFacilityId());
        values.put("pipelineTypeId", (row.getPipelineType() == null ? null : row.getPipelineType().getId()));
        values.put("operationalStatusId", (row.getOperationalStatus() == null ? null : row.getOperationalStatus().getId()));
        return values;
    }

    private static Map<String, Object> snapshot(PipelineSegment row) {
        Map<String, Object> values = new LinkedHashMap<>();
        values.put("code", row.getCode());
        values.put("name", row.getName());
        values.put("outsideDiameterMm", numeric(row.getOutsideDiameterMm()));
        values.put("wallThicknessMm", numeric(row.getWallThicknessMm()));
        values.put("lengthKm", numeric(row.getLengthKm()));
        values.put("roughnessMm", numeric(row.getRoughnessMm()));
        values.put("startPointKm", numeric(row.getStartPointKm()));
        values.put("endPointKm", numeric(row.getEndPointKm()));
        values.put("installationDate", row.getInstallationDate());
        values.put("commissioningDate", row.getCommissioningDate());
        values.put("decommissioningDate", row.getDecommissioningDate());
        values.put("retirementDate", row.getRetirementDate());
        values.put("terrainType", row.getTerrainType());
        values.put("managerOrganizationUnitId", row.getManagerOrganizationUnitId());
        values.put("constructionMaterialId", row.getConstructionMaterialId());
        values.put("exteriorCoatingId", row.getExteriorCoatingId());
        values.put("interiorCoatingId", row.getInteriorCoatingId());
        values.put("departureFacilityId", row.getDepartureFacilityId());
        values.put("arrivalFacilityId", row.getArrivalFacilityId());
        values.put("pipelineId", (row.getPipeline() == null ? null : row.getPipeline().getId()));
        values.put("operationalStatusId", (row.getOperationalStatus() == null ? null : row.getOperationalStatus().getId()));
        return values;
    }

    private static Map<String, Object> snapshot(Coordinate row) {
        Map<String, Object> values = new LinkedHashMap<>();
        values.put("sequence", row.getSequence());
        values.put("latitudeDeg", numeric(row.getLatitude()));
        values.put("longitudeDeg", numeric(row.getLongitude()));
        values.put("elevationM", numeric(row.getElevationM()));
        values.put("chainageKm", numeric(row.getChainageKm()));
        values.put("pipelineSegmentId", (row.getPipelineSegment() == null ? null : row.getPipelineSegment().getId()));
        return values;
    }

    private static Map<String, Object> snapshot(TopologyNode row) {
        Map<String, Object> values = new LinkedHashMap<>();
        values.put("code", row.getCode());
        values.put("name", row.getName());
        values.put("facilityId", row.getFacilityId());
        return values;
    }

    private static Map<String, Object> snapshot(TopologyConnection row) {
        Map<String, Object> values = new LinkedHashMap<>();
        values.put("code", row.getCode());
        values.put("fromNodeId", (row.getFromTopologyNode() == null ? null : row.getFromTopologyNode().getId()));
        values.put("toNodeId", (row.getToTopologyNode() == null ? null : row.getToTopologyNode().getId()));
        values.put("pipelineSegmentId", (row.getPipelineSegment() == null ? null : row.getPipelineSegment().getId()));
        values.put("connectionTypeId", (row.getConnectionType() == null ? null : row.getConnectionType().getId()));
        values.put("flowDirectionId", (row.getFlowDirection() == null ? null : row.getFlowDirection().getId()));
        values.put("fromFacilityId", row.getFromTopologyNode().getFacilityId());
        values.put("fromCode", row.getFromTopologyNode().getCode());
        values.put("toFacilityId", row.getToTopologyNode().getFacilityId());
        values.put("toCode", row.getToTopologyNode().getCode());
        return values;
    }

    private static Map<String, Object> snapshot(PipelineSupplier row) {
        Map<String, Object> values = new LinkedHashMap<>();
        values.put("supplyDate", row.getSupplyDate());
        values.put("contractReference", row.getContractReference());
        values.put("batchReference", row.getBatchReference());
        values.put("partyId", row.getPartyId());
        values.put("pipelineId", (row.getPipeline() == null ? null : row.getPipeline().getId()));
        values.put("pipelineSegmentId", (row.getPipelineSegment() == null ? null : row.getPipelineSegment().getId()));
        return values;
    }

    private static Map<String, Object> snapshot(PipelineSystemFacility row) {
        Map<String, Object> values = new LinkedHashMap<>();
        values.put("facilityId", row.getFacilityId());
        return values;
    }


    private CommandResult finish(Context ctx, PipelineSystem root, Revision revision, String action,
            String target, long resourceId, Map<String, Object> before, Map<String, Object> after) {
        if (before.equals(after)) throw conflict();
        recheck(ctx);
        persistence.flush();
        if (!"PipelineSystem".equals(target)) {
            persistence.lock(root, LockModeType.PESSIMISTIC_FORCE_INCREMENT);
            persistence.flush();
        }
        if (root.getVersion() != revision.expectedVersion() + 1 || blocked(root)) throw conflict();
        var fields = new ArrayList<Change>();
        fields.add(Change.value("systemId", null, root.getId()));
        fields.add(Change.value("resourceId", null, resourceId));
        fields.add(Change.value("version", revision.expectedVersion() < 0 ? null : revision.expectedVersion(), root.getVersion()));
        var keys = new LinkedHashSet<>(before.keySet());
        keys.addAll(after.keySet());
        for (String key : keys) {
            Object oldValue = before.get(key);
            Object newValue = after.get(key);
            if (!Objects.equals(oldValue, newValue)) {
                fields.add(key.startsWith("name") || key.endsWith("Reference") || key.startsWith("nominal")
                        ? Change.privateField(key) : Change.value(key, oldValue, newValue));
            } else if (key.endsWith("Id") && newValue != null) {
                fields.add(Change.value(key, null, newValue));
            }
        }
        var scope = ctx.scope();
        var actor = access.write(scope.user(), scope.company());
        audit.management(action, target, resourceId, scope.company(), actor.id(), actor.name(),
                revision.reason(), UUID.randomUUID().toString(), fields);
        return new CommandResult(root.getId(), root.getVersion(), resourceId);
    }

    public CommandResult systemCreate(Scope scope, SystemCreate data, String reason) {
        var ctx = writer(scope);
        requireUnit(ctx, data.ownerOrganizationUnitId());
        if (data.productId() != null) products.requireActiveProduct(data.productId());
        var pipelineSystemType = pipelineSystemType(data.pipelineSystemTypeId());
        var operationalStatus = operationalStatus(data.operationalStatusId());
        recheck(ctx);
        var row = new PipelineSystem(
                data.code(), data.nameAr(), data.nameFr(), data.nameEn(), data.commissioningDate(),
                data.retirementDate(), data.productId(), data.ownerOrganizationUnitId(),
                pipelineSystemType, operationalStatus);
        systems.save(row);
        var root = row;
        var revision = new Revision(-1, reason);
        return finish(ctx, root, revision, "system.create", "PipelineSystem", row.getId(),
                Map.of(), snapshot(row));
    }

    public CommandResult systemProfile(Scope scope, long systemId, SystemProfile data, Revision revision) {
        var ctx = writer(scope);
        var root = begin(ctx, systemId, revision);
        var row = root;
        var before = snapshot(row);
        var pipelineSystemType = pipelineSystemType(data.pipelineSystemTypeId());
        recheck(ctx);
        row.amendProfile(data.nameAr(), data.nameFr(), data.nameEn(), pipelineSystemType);
        return finish(ctx, root, revision, "system.profile", "PipelineSystem", row.getId(),
                before, snapshot(row));
    }

    public CommandResult systemOwnership(Scope scope, long systemId, Ownership data, Revision revision) {
        var ctx = writer(scope);
        var root = begin(ctx, systemId, revision);
        var row = root;
        var before = snapshot(row);
        if (pipelines.existsByPipelineSystemIdAndOwnerOrganizationUnitIdNotIn(systemId, ctx.owners())) throw denied();
        requireUnit(ctx, data.ownerOrganizationUnitId());
        checkSystem(ctx, row, data.ownerOrganizationUnitId(), row.getRetirementDate());
        recheck(ctx);
        row.correctOwnership(data.ownerOrganizationUnitId());
        return finish(ctx, root, revision, "system.ownership", "PipelineSystem", row.getId(),
                before, snapshot(row));
    }

    public CommandResult systemStatus(Scope scope, long systemId, Status data, Revision revision) {
        var ctx = writer(scope);
        var root = begin(ctx, systemId, revision);
        var row = root;
        var before = snapshot(row);
        var operationalStatus = operationalStatus(data.operationalStatusId());
        recheck(ctx);
        row.changeStatus(operationalStatus);
        return finish(ctx, root, revision, "system.status", "PipelineSystem", row.getId(),
                before, snapshot(row));
    }

    public CommandResult systemLifecycle(Scope scope, long systemId, SystemLifecycle data, Revision revision) {
        var ctx = writer(scope);
        var root = begin(ctx, systemId, revision);
        var row = root;
        var before = snapshot(row);
        if (pipelines.existsByPipelineSystemIdAndOwnerOrganizationUnitIdNotIn(systemId, ctx.owners())) throw denied();
        checkSystem(ctx, row, row.getOwnerOrganizationUnitId(), data.retirementDate());
        recheck(ctx);
        row.recordLifecycle(data.commissioningDate(), data.retirementDate());
        return finish(ctx, root, revision, "system.lifecycle", "PipelineSystem", row.getId(),
                before, snapshot(row));
    }

    public CommandResult systemProduct(Scope scope, long systemId, SystemProduct data, Revision revision) {
        var ctx = writer(scope);
        var root = begin(ctx, systemId, revision);
        var row = root;
        var before = snapshot(row);
        if (data.productId() != null) products.requireActiveProduct(data.productId());
        recheck(ctx);
        row.assignProduct(data.productId());
        return finish(ctx, root, revision, "system.product", "PipelineSystem", row.getId(),
                before, snapshot(row));
    }

    public CommandResult pipelineCreate(Scope scope, long systemId, PipelineCreate data, Revision revision) {
        var ctx = writer(scope);
        var root = begin(ctx, systemId, revision);
        requireUnit(ctx, data.ownerOrganizationUnitId());
        endpoints(ctx, data.departureFacilityId(), data.arrivalFacilityId(), true);
        var pipelineType = pipelineType(data.pipelineTypeId());
        var operationalStatus = operationalStatus(data.operationalStatusId());
        recheck(ctx);
        var row = new Pipeline(
                data.code(), data.name(), data.nominalDiameter(), data.nominalThickness(), data.lengthKm(),
                data.nominalRoughness(), data.designMaxPressureBarAbsolute(),
                data.designMinPressureBarAbsolute(), data.operatingMaxPressureBarAbsolute(),
                data.operatingMinPressureBarAbsolute(), data.designCapacity(), data.operatingCapacity(),
                data.installationDate(), data.commissioningDate(), data.decommissioningDate(),
                data.retirementDate(), data.nominalConstructionMaterial(),
                data.ownerOrganizationUnitId(), data.departureFacilityId(), data.arrivalFacilityId(),
                root, pipelineType, operationalStatus);
        pipelines.save(row);
        return finish(ctx, root, revision, "pipeline.create", "Pipeline", row.getId(),
                Map.of(), snapshot(row));
    }

    public CommandResult pipelineProfile(Scope scope, long systemId, long pipelineId, PipelineProfile data, Revision revision) {
        var ctx = writer(scope);
        var root = begin(ctx, systemId, revision);
        var line = pipeline(ctx, systemId, pipelineId, true);
        var row = line;
        var before = snapshot(row);
        var pipelineType = pipelineType(data.pipelineTypeId());
        recheck(ctx);
        row.amendProfile(data.name(), pipelineType);
        return finish(ctx, root, revision, "pipeline.profile", "Pipeline", row.getId(),
                before, snapshot(row));
    }

    public CommandResult pipelineTechnical(Scope scope, long systemId, long pipelineId, PipelineTechnical data, Revision revision) {
        var ctx = writer(scope);
        var root = begin(ctx, systemId, revision);
        var line = pipeline(ctx, systemId, pipelineId, true);
        var row = line;
        var before = snapshot(row);
        if (segments.existsByPipelineIdAndEndPointKmGreaterThan(pipelineId, data.lengthKm())) throw conflict();
        recheck(ctx);
        row.reviseTechnical(data.nominalDiameter(), data.nominalThickness(), data.nominalRoughness(),
                data.nominalConstructionMaterial(), data.lengthKm(), data.designMaxPressureBarAbsolute(),
                data.designMinPressureBarAbsolute(), data.operatingMaxPressureBarAbsolute(),
                data.operatingMinPressureBarAbsolute(), data.designCapacity(), data.operatingCapacity());
        return finish(ctx, root, revision, "pipeline.technical", "Pipeline", row.getId(),
                before, snapshot(row));
    }

    public CommandResult pipelineEndpoints(Scope scope, long systemId, long pipelineId, Endpoints data, Revision revision) {
        var ctx = writer(scope);
        var root = begin(ctx, systemId, revision);
        var line = pipeline(ctx, systemId, pipelineId, true);
        var row = line;
        var before = snapshot(row);
        endpoints(ctx, Objects.equals(row.getDepartureFacilityId(), data.departureFacilityId()) ? null : data.departureFacilityId(),
                Objects.equals(row.getArrivalFacilityId(), data.arrivalFacilityId()) ? null : data.arrivalFacilityId(), true);
        recheck(ctx);
        row.changeEndpoints(data.departureFacilityId(), data.arrivalFacilityId());
        return finish(ctx, root, revision, "pipeline.endpoints", "Pipeline", row.getId(),
                before, snapshot(row));
    }

    public CommandResult pipelineOwnership(Scope scope, long systemId, long pipelineId, Ownership data, Revision revision) {
        var ctx = writer(scope);
        var root = begin(ctx, systemId, revision);
        var line = pipeline(ctx, systemId, pipelineId, true);
        var row = line;
        var before = snapshot(row);
        requireUnit(ctx, data.ownerOrganizationUnitId());
        checkLine(ctx, pipelineId, data.ownerOrganizationUnitId(),
                new Bounds(row.getInstallationDate(), row.getDecommissioningDate(), row.getRetirementDate()),
                new Bounds(row.getInstallationDate(), row.getDecommissioningDate(), row.getRetirementDate()));
        recheck(ctx);
        row.correctOwnership(data.ownerOrganizationUnitId());
        return finish(ctx, root, revision, "pipeline.ownership", "Pipeline", row.getId(),
                before, snapshot(row));
    }

    public CommandResult pipelineStatus(Scope scope, long systemId, long pipelineId, Status data, Revision revision) {
        var ctx = writer(scope);
        var root = begin(ctx, systemId, revision);
        var line = pipeline(ctx, systemId, pipelineId, true);
        var row = line;
        var before = snapshot(row);
        var operationalStatus = operationalStatus(data.operationalStatusId());
        recheck(ctx);
        row.changeStatus(operationalStatus);
        return finish(ctx, root, revision, "pipeline.status", "Pipeline", row.getId(),
                before, snapshot(row));
    }

    public CommandResult pipelineAssetLifecycle(Scope scope, long systemId, long pipelineId, AssetLifecycle data, Revision revision) {
        var ctx = writer(scope);
        var root = begin(ctx, systemId, revision);
        var line = pipeline(ctx, systemId, pipelineId, true);
        var row = line;
        var before = snapshot(row);
        checkLine(ctx, pipelineId, row.getOwnerOrganizationUnitId(),
                new Bounds(row.getInstallationDate(), row.getDecommissioningDate(), row.getRetirementDate()),
                new Bounds(data.installationDate(), data.decommissioningDate(), data.retirementDate()));
        recheck(ctx);
        row.recordLifecycle(data.installationDate(), data.commissioningDate(), data.decommissioningDate(), data.retirementDate());
        return finish(ctx, root, revision, "pipeline.lifecycle", "Pipeline", row.getId(),
                before, snapshot(row));
    }

    public CommandResult segmentCreate(Scope scope, long systemId, long pipelineId, SegmentCreate data, Revision revision) {
        var ctx = writer(scope);
        var root = begin(ctx, systemId, revision);
        var line = pipeline(ctx, systemId, pipelineId, true);
        requireUnit(ctx, data.managerOrganizationUnitId());
        endpoints(ctx, data.departureFacilityId(), data.arrivalFacilityId(), true);
        var operationalStatus = operationalStatus(data.operationalStatusId());
        recheck(ctx);
        var row = new PipelineSegment(
                data.code(), data.name(), data.outsideDiameterMm(), data.wallThicknessMm(), data.lengthKm(),
                data.roughnessMm(), data.startPointKm(), data.endPointKm(), data.installationDate(),
                data.commissioningDate(), data.decommissioningDate(), data.retirementDate(),
                data.terrainType(), data.managerOrganizationUnitId(), null, null, null,
                data.departureFacilityId(), data.arrivalFacilityId(), line, operationalStatus);
        checkInterval(row, ctx.day());
        segments.save(row);
        return finish(ctx, root, revision, "segment.create", "PipelineSegment", row.getId(),
                Map.of(), snapshot(row));
    }

    public CommandResult segmentProfile(Scope scope, long systemId, long pipelineId, long segmentId, SegmentProfile data, Revision revision) {
        var ctx = writer(scope);
        var root = begin(ctx, systemId, revision);
        var line = pipeline(ctx, systemId, pipelineId, true);
        var section = segment(ctx, pipelineId, segmentId, true);
        var row = section;
        var before = snapshot(row);
        recheck(ctx);
        row.amendProfile(data.name(), data.terrainType());
        return finish(ctx, root, revision, "segment.profile", "PipelineSegment", row.getId(),
                before, snapshot(row));
    }

    public CommandResult segmentTechnical(Scope scope, long systemId, long pipelineId, long segmentId, SegmentTechnical data, Revision revision) {
        var ctx = writer(scope);
        var root = begin(ctx, systemId, revision);
        var line = pipeline(ctx, systemId, pipelineId, true);
        var section = segment(ctx, pipelineId, segmentId, true);
        var row = section;
        var before = snapshot(row);
        recheck(ctx);
        row.reviseTechnical(data.outsideDiameterMm(), data.wallThicknessMm(), data.lengthKm(), data.roughnessMm());
        return finish(ctx, root, revision, "segment.technical", "PipelineSegment", row.getId(),
                before, snapshot(row));
    }

    public CommandResult segmentChainage(Scope scope, long systemId, long pipelineId, long segmentId, SegmentChainage data, Revision revision) {
        var ctx = writer(scope);
        var root = begin(ctx, systemId, revision);
        var line = pipeline(ctx, systemId, pipelineId, true);
        var section = segment(ctx, pipelineId, segmentId, true);
        var row = section;
        var before = snapshot(row);
        if (coordinates.outside(segmentId, data.startPointKm(), data.endPointKm())) throw conflict();
        recheck(ctx);
        row.correctChainage(data.startPointKm(), data.endPointKm());
        checkInterval(row, ctx.day());
        return finish(ctx, root, revision, "segment.chainage", "PipelineSegment", row.getId(),
                before, snapshot(row));
    }

    public CommandResult segmentEndpoints(Scope scope, long systemId, long pipelineId, long segmentId, Endpoints data, Revision revision) {
        var ctx = writer(scope);
        var root = begin(ctx, systemId, revision);
        var line = pipeline(ctx, systemId, pipelineId, true);
        var section = segment(ctx, pipelineId, segmentId, true);
        var row = section;
        var before = snapshot(row);
        endpoints(ctx, Objects.equals(row.getDepartureFacilityId(), data.departureFacilityId()) ? null : data.departureFacilityId(),
                Objects.equals(row.getArrivalFacilityId(), data.arrivalFacilityId()) ? null : data.arrivalFacilityId(), true);
        if (connections.incompatible(systemId, segmentId, data.departureFacilityId(), data.arrivalFacilityId())) throw conflict();
        dependencies.check(ctx.owners(), row.getManagerOrganizationUnitId(), null, List.of(segmentId),
                new Bounds(row.getInstallationDate(), row.getDecommissioningDate(), row.getRetirementDate()),
                new Bounds(row.getInstallationDate(), row.getDecommissioningDate(), row.getRetirementDate()),
                true, data.departureFacilityId(), data.arrivalFacilityId(), ctx.day());
        recheck(ctx);
        row.changeEndpoints(data.departureFacilityId(), data.arrivalFacilityId());
        return finish(ctx, root, revision, "segment.endpoints", "PipelineSegment", row.getId(),
                before, snapshot(row));
    }

    public CommandResult segmentManager(Scope scope, long systemId, long pipelineId, long segmentId, SegmentManager data, Revision revision) {
        var ctx = writer(scope);
        var root = begin(ctx, systemId, revision);
        var line = pipeline(ctx, systemId, pipelineId, true);
        var section = segment(ctx, pipelineId, segmentId, true);
        var row = section;
        var before = snapshot(row);
        requireUnit(ctx, data.managerOrganizationUnitId());
        dependencies.check(ctx.owners(), data.managerOrganizationUnitId(), null, List.of(segmentId),
                new Bounds(row.getInstallationDate(), row.getDecommissioningDate(), row.getRetirementDate()),
                new Bounds(row.getInstallationDate(), row.getDecommissioningDate(), row.getRetirementDate()),
                false, null, null, ctx.day());
        recheck(ctx);
        row.assignManager(data.managerOrganizationUnitId());
        return finish(ctx, root, revision, "segment.manager", "PipelineSegment", row.getId(),
                before, snapshot(row));
    }

    public CommandResult segmentStatus(Scope scope, long systemId, long pipelineId, long segmentId, Status data, Revision revision) {
        var ctx = writer(scope);
        var root = begin(ctx, systemId, revision);
        var line = pipeline(ctx, systemId, pipelineId, true);
        var section = segment(ctx, pipelineId, segmentId, true);
        var row = section;
        var before = snapshot(row);
        var operationalStatus = operationalStatus(data.operationalStatusId());
        recheck(ctx);
        row.changeStatus(operationalStatus);
        return finish(ctx, root, revision, "segment.status", "PipelineSegment", row.getId(),
                before, snapshot(row));
    }

    public CommandResult segmentAssetLifecycle(Scope scope, long systemId, long pipelineId, long segmentId, AssetLifecycle data, Revision revision) {
        var ctx = writer(scope);
        var root = begin(ctx, systemId, revision);
        var line = pipeline(ctx, systemId, pipelineId, true);
        var section = segment(ctx, pipelineId, segmentId, true);
        var row = section;
        var before = snapshot(row);
        dependencies.check(ctx.owners(), row.getManagerOrganizationUnitId(), null, List.of(segmentId),
                new Bounds(row.getInstallationDate(), row.getDecommissioningDate(), row.getRetirementDate()),
                new Bounds(data.installationDate(), data.decommissioningDate(), data.retirementDate()),
                false, null, null, ctx.day());
        recheck(ctx);
        row.recordLifecycle(data.installationDate(), data.commissioningDate(), data.decommissioningDate(), data.retirementDate());
        checkInterval(row, ctx.day());
        return finish(ctx, root, revision, "segment.lifecycle", "PipelineSegment", row.getId(),
                before, snapshot(row));
    }

    public CommandResult coordinateCreate(Scope scope, long systemId, long pipelineId, long segmentId, CoordinateCreate data, Revision revision) {
        var ctx = writer(scope);
        var root = begin(ctx, systemId, revision);
        var line = pipeline(ctx, systemId, pipelineId, true);
        var section = segment(ctx, pipelineId, segmentId, true);
        recheck(ctx);
        var row = new Coordinate(
                data.sequence(), data.latitudeDeg(), data.longitudeDeg(), data.elevationM(), data.chainageKm(), section);
        checkOrder(row);
        coordinates.save(row);
        return finish(ctx, root, revision, "coordinate.create", "Coordinate", row.getId(),
                Map.of(), snapshot(row));
    }

    public CommandResult coordinateCorrection(Scope scope, long systemId, long pipelineId, long segmentId, long coordinateId,
                CoordinateCorrection data, Revision revision) {
        var ctx = writer(scope);
        var root = begin(ctx, systemId, revision);
        var line = pipeline(ctx, systemId, pipelineId, true);
        var section = segment(ctx, pipelineId, segmentId, true);
        var row = coordinates.findById(coordinateId)
                .filter(x -> x.getPipelineSegment().getId() == segmentId)
                .orElseThrow(TopologyManagementService::denied);
        var before = snapshot(row);
        recheck(ctx);
        row.correctPosition(data.latitudeDeg(), data.longitudeDeg(), data.elevationM(), data.chainageKm());
        checkOrder(row);
        return finish(ctx, root, revision, "coordinate.correct", "Coordinate", row.getId(),
                before, snapshot(row));
    }

    public CommandResult nodeCorrection(Scope scope, long systemId, long nodeId, NodeCorrection data, Revision revision) {
        var ctx = writer(scope);
        var root = begin(ctx, systemId, revision);
        lockNodes(ctx, systemId, nodeId);
        var row = nodes.findById(nodeId)
                .orElseThrow(TopologyManagementService::denied);
        var before = snapshot(row);
        recheck(ctx);
        row.correctName(data.name());
        return finish(ctx, root, revision, "node.correct", "TopologyNode", row.getId(),
                before, snapshot(row));
    }

    public CommandResult connectionCreate(Scope scope, long systemId, ConnectionCreate data, Revision revision) {
        var ctx = writer(scope);
        var root = begin(ctx, systemId, revision);
        var connectionType = connectionType(data.connectionTypeId());
        var flowDirection = flowDirection(data.flowDirectionId());
        var selected = attributed(ctx, systemId, data.pipelineSegmentId(), true);
        lockNodes(ctx, systemId, data.from().nodeId(), data.to().nodeId());
        var from = selectNode(ctx, data.from());
        var to = selectNode(ctx, data.to());
        if (selected != null) {
            consistent(from.getFacilityId(), selected.getDepartureFacilityId());
            consistent(to.getFacilityId(), selected.getArrivalFacilityId());
        }
        recheck(ctx);
        var row = new TopologyConnection(
                data.code(), root, from, to, selected, connectionType, flowDirection);
        connections.save(row);
        return finish(ctx, root, revision, "connection.create", "TopologyConnection", row.getId(),
                Map.of(), snapshot(row));
    }

    public CommandResult connectionCorrection(Scope scope, long systemId, long connectionId, ConnectionCorrection data, Revision revision) {
        var ctx = writer(scope);
        var root = begin(ctx, systemId, revision);
        var row = connections.findById(connectionId)
                .filter(x -> x.getPipelineSystem().getId() == systemId)
                .orElseThrow(TopologyManagementService::denied);
        checkConnection(ctx, root, row, true);
        var before = snapshot(row);
        var connectionType = connectionType(data.connectionTypeId());
        var flowDirection = flowDirection(data.flowDirectionId());
        var selected = attributed(ctx, systemId, data.pipelineSegmentId(), true);
        lockNodes(ctx, systemId, data.from().nodeId(), data.to().nodeId());
        var from = selectNode(ctx, data.from());
        var to = selectNode(ctx, data.to());
        if (selected != null) {
            consistent(from.getFacilityId(), selected.getDepartureFacilityId());
            consistent(to.getFacilityId(), selected.getArrivalFacilityId());
        }
        recheck(ctx);
        row.correctConnection(from, to, selected, connectionType, flowDirection);
        return finish(ctx, root, revision, "connection.correct", "TopologyConnection", row.getId(),
                before, snapshot(row));
    }

    public CommandResult supplierCreate(Scope scope, long systemId, long pipelineId, SupplierCreate data, Revision revision) {
        var ctx = writer(scope);
        var root = begin(ctx, systemId, revision);
        var line = pipeline(ctx, systemId, pipelineId, true);
        counterparties.requireParty(data.partyId());
        var selected = data.pipelineSegmentId() == null ? null : segment(ctx, pipelineId, data.pipelineSegmentId(), true);
        recheck(ctx);
        var row = new PipelineSupplier(
                data.supplyDate(), data.contractReference(), data.batchReference(), data.partyId(), line, selected);
        suppliers.save(row);
        return finish(ctx, root, revision, "supplier.create", "PipelineSupplier", row.getId(),
                Map.of(), snapshot(row));
    }

    public CommandResult supplierCorrection(Scope scope, long systemId, long pipelineId, long supplierId, SupplierCorrection data, Revision revision) {
        var ctx = writer(scope);
        var root = begin(ctx, systemId, revision);
        var line = pipeline(ctx, systemId, pipelineId, true);
        var row = suppliers.findById(supplierId)
                .filter(x -> x.getPipeline().getId() == pipelineId)
                .orElseThrow(TopologyManagementService::denied);
        if (row.getPipelineSegment() != null) segment(ctx, pipelineId, row.getPipelineSegment().getId(), true);
        var before = snapshot(row);
        counterparties.requireParty(data.partyId());
        var selected = data.pipelineSegmentId() == null ? null : segment(ctx, pipelineId, data.pipelineSegmentId(), true);
        recheck(ctx);
        row.correctSupply(data.partyId(), selected, data.supplyDate(), data.contractReference(), data.batchReference());
        return finish(ctx, root, revision, "supplier.correct", "PipelineSupplier", row.getId(),
                before, snapshot(row));
    }

    public CommandResult systemFacilityLink(Scope scope, long systemId, SystemFacilityLink data, Revision revision) {
        var ctx = writer(scope);
        var root = begin(ctx, systemId, revision);
        requireFacility(ctx, data.facilityId(), true);
        recheck(ctx);
        var row = new PipelineSystemFacility(
                data.facilityId(), root);
        links.save(row);
        return finish(ctx, root, revision, "systemfacility.create", "PipelineSystemFacility", row.getId(),
                Map.of(), snapshot(row));
    }

    public CommandResult unlinkFacility(Scope scope, long systemId, long associationId, Revision revision) {
        var ctx = writer(scope);
        var root = begin(ctx, systemId, revision);
        var row = links.findById(associationId)
                .filter(x -> x.getPipelineSystem().getId() == systemId)
                .orElseThrow(TopologyManagementService::denied);
        long facility = row.getFacilityId();
        requireFacility(ctx, facility, false);
        if (pipelines.usesFacility(systemId, facility) || segments.usesFacility(systemId, facility)
                || connections.usesFacility(systemId, facility)) throw conflict();
        var before = snapshot(row);
        recheck(ctx);
        links.delete(row);
        return finish(ctx, root, revision, "systemfacility.unlink", "PipelineSystemFacility", row.getId(),
                before, Map.of());
    }

    private void checkSystem(Context ctx, PipelineSystem row, Long owner, LocalDate retirement) {
        long after = 0;
        while (true) {
            var ids = pipelines.placementIds(row.getId(), after, WINDOW);
            for (long id : ids) {
                pipeline(ctx, row.getId(), id, false);
                checkLine(ctx, id, owner, new Bounds(null, null, row.getRetirementDate()), new Bounds(null, null, retirement));
                after = id;
            }
            if (ids.size() < WINDOW.getPageSize()) return;
        }
    }

    private void checkLine(Context ctx, long pipelineId, Long owner, Bounds old, Bounds next) {
        long after = 0;
        while (true) {
            var ids = segments.placementIds(pipelineId, after, WINDOW);
            if (ids.isEmpty()) return;
            for (long id : ids) {
                var manager = segment(ctx, pipelineId, id, false).getManagerOrganizationUnitId();
                if (manager != null && !ctx.owners().contains(manager)) throw denied();
            }
            dependencies.check(ctx.owners(), owner, null, ids, old, next, false, null, null, ctx.day());
            if (ids.size() < WINDOW.getPageSize()) return;
            after = ids.getLast();
        }
    }

    @Override
    @Transactional(propagation = org.springframework.transaction.annotation.Propagation.MANDATORY, readOnly = true)
    public boolean referencesUnit(long unitId) {
        return systems.existsByOwnerOrganizationUnitId(unitId)
                || pipelines.existsByOwnerOrganizationUnitId(unitId)
                || segments.existsByManagerOrganizationUnitId(unitId);
    }
}
