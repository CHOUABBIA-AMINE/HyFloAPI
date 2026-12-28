/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : TopologyManagementMapper
 * @CreatedOn   : 12-13-2026
 * @UpdatedOn   : 12-13-2026
 *
 * @Type        : Class
 * @Layer       : Mapper
 * @Module      : Modules / Engineering / Topology
 * @Package     : dz.sh.hyflo.modules.engineering.topology.api.mapper
 *
 * @Description : Converts network command and response values at the HTTP boundary.
 */

package dz.sh.hyflo.modules.engineering.topology.api.mapper;

import dz.sh.hyflo.modules.engineering.topology.application.service.TopologyManagementService;
import dz.sh.hyflo.modules.engineering.topology.api.request.TopologyManagementRequests;
import dz.sh.hyflo.modules.engineering.topology.api.response.TopologyManagementResponses;
import java.math.BigDecimal;

public final class TopologyManagementMapper {
    private TopologyManagementMapper() {}

    public static long id(String value) {
        if (value == null || !value.matches("[1-9][0-9]{0,18}")) throw new IllegalArgumentException();
        return Long.parseLong(value);
    }

    public static Long optional(String value) { return value == null ? null : id(value); }
    public static long cursor(String value) { return "0".equals(value) ? 0 : id(value); }

    public static int sequence(String value) { return Math.toIntExact(cursor(value)); }

    private static BigDecimal decimal(String text, boolean degrees) {
        if (text == null) return null;
        String pattern = degrees ? "-?[0-9]{1,3}([.][0-9]{1,7})?" : "-?[0-9]{1,13}([.][0-9]{1,6})?";
        if (!text.matches(pattern)) throw new IllegalArgumentException();
        return new BigDecimal(text);
    }

    private static String text(Long id) { return id == null ? null : id.toString(); }
    private static String text(BigDecimal value) { return value == null ? null : value.toPlainString(); }

    public static TopologyManagementService.SystemProfile command(TopologyManagementRequests.SystemProfile r) {
        return r == null ? null : new TopologyManagementService.SystemProfile(
                r.nameAr(), r.nameFr(), r.nameEn(), id(r.pipelineSystemTypeId()));
    }

    public static TopologyManagementService.Ownership command(TopologyManagementRequests.Ownership r) {
        return r == null ? null : new TopologyManagementService.Ownership(
                id(r.ownerOrganizationUnitId()));
    }

    public static TopologyManagementService.Status command(TopologyManagementRequests.Status r) {
        return r == null ? null : new TopologyManagementService.Status(
                id(r.operationalStatusId()));
    }

    public static TopologyManagementService.SystemLifecycle command(TopologyManagementRequests.SystemLifecycle r) {
        return r == null ? null : new TopologyManagementService.SystemLifecycle(
                r.commissioningDate(), r.retirementDate());
    }

    public static TopologyManagementService.SystemProduct command(TopologyManagementRequests.SystemProduct r) {
        return r == null ? null : new TopologyManagementService.SystemProduct(
                optional(r.productId()));
    }

    public static TopologyManagementService.SystemCreate command(TopologyManagementRequests.SystemCreate r) {
        return r == null ? null : new TopologyManagementService.SystemCreate(
                r.code(), r.nameAr(), r.nameFr(), r.nameEn(), id(r.pipelineSystemTypeId()),
                id(r.ownerOrganizationUnitId()), id(r.operationalStatusId()), r.commissioningDate(),
                r.retirementDate(), optional(r.productId()));
    }

    public static TopologyManagementService.PipelineProfile command(TopologyManagementRequests.PipelineProfile r) {
        return r == null ? null : new TopologyManagementService.PipelineProfile(
                r.name(), id(r.pipelineTypeId()));
    }

    public static TopologyManagementService.PipelineTechnical command(TopologyManagementRequests.PipelineTechnical r) {
        return r == null ? null : new TopologyManagementService.PipelineTechnical(
                r.nominalDiameter(), r.nominalThickness(), r.nominalRoughness(), r.nominalConstructionMaterial(),
                decimal(r.lengthKm(), false), decimal(r.designMaxPressureBarAbsolute(), false),
                decimal(r.designMinPressureBarAbsolute(), false),
                decimal(r.operatingMaxPressureBarAbsolute(), false),
                decimal(r.operatingMinPressureBarAbsolute(), false), decimal(r.designCapacity(), false),
                decimal(r.operatingCapacity(), false));
    }

    public static TopologyManagementService.Endpoints command(TopologyManagementRequests.Endpoints r) {
        return r == null ? null : new TopologyManagementService.Endpoints(
                optional(r.departureFacilityId()), optional(r.arrivalFacilityId()));
    }

    public static TopologyManagementService.AssetLifecycle command(TopologyManagementRequests.AssetLifecycle r) {
        return r == null ? null : new TopologyManagementService.AssetLifecycle(
                r.installationDate(), r.commissioningDate(), r.decommissioningDate(), r.retirementDate());
    }

    public static TopologyManagementService.PipelineCreate command(TopologyManagementRequests.PipelineCreate r) {
        return r == null ? null : new TopologyManagementService.PipelineCreate(
                r.code(), r.name(), id(r.pipelineTypeId()), r.nominalDiameter(), r.nominalThickness(),
                r.nominalRoughness(), r.nominalConstructionMaterial(), decimal(r.lengthKm(), false),
                decimal(r.designMaxPressureBarAbsolute(), false),
                decimal(r.designMinPressureBarAbsolute(), false),
                decimal(r.operatingMaxPressureBarAbsolute(), false),
                decimal(r.operatingMinPressureBarAbsolute(), false), decimal(r.designCapacity(), false),
                decimal(r.operatingCapacity(), false), optional(r.departureFacilityId()),
                optional(r.arrivalFacilityId()), id(r.ownerOrganizationUnitId()),
                id(r.operationalStatusId()), r.installationDate(), r.commissioningDate(),
                r.decommissioningDate(), r.retirementDate());
    }

    public static TopologyManagementService.SegmentProfile command(TopologyManagementRequests.SegmentProfile r) {
        return r == null ? null : new TopologyManagementService.SegmentProfile(
                r.name(), r.terrainType());
    }

    public static TopologyManagementService.SegmentTechnical command(TopologyManagementRequests.SegmentTechnical r) {
        return r == null ? null : new TopologyManagementService.SegmentTechnical(
                decimal(r.outsideDiameterMm(), false), decimal(r.wallThicknessMm(), false), decimal(r.lengthKm(), false),
                decimal(r.roughnessMm(), false));
    }

    public static TopologyManagementService.SegmentChainage command(TopologyManagementRequests.SegmentChainage r) {
        return r == null ? null : new TopologyManagementService.SegmentChainage(
                decimal(r.startPointKm(), false), decimal(r.endPointKm(), false));
    }

    public static TopologyManagementService.SegmentManager command(TopologyManagementRequests.SegmentManager r) {
        return r == null ? null : new TopologyManagementService.SegmentManager(
                optional(r.managerOrganizationUnitId()));
    }

    public static TopologyManagementService.SegmentCreate command(TopologyManagementRequests.SegmentCreate r) {
        return r == null ? null : new TopologyManagementService.SegmentCreate(
                r.code(), r.name(), r.terrainType(), decimal(r.outsideDiameterMm(), false),
                decimal(r.wallThicknessMm(), false), decimal(r.lengthKm(), false),
                decimal(r.roughnessMm(), false), decimal(r.startPointKm(), false),
                decimal(r.endPointKm(), false), optional(r.departureFacilityId()),
                optional(r.arrivalFacilityId()), optional(r.managerOrganizationUnitId()),
                id(r.operationalStatusId()), r.installationDate(), r.commissioningDate(),
                r.decommissioningDate(), r.retirementDate());
    }

    public static TopologyManagementService.CoordinateCorrection command(TopologyManagementRequests.CoordinateCorrection r) {
        return r == null ? null : new TopologyManagementService.CoordinateCorrection(
                decimal(r.latitudeDeg(), true), decimal(r.longitudeDeg(), true), decimal(r.elevationM(), false),
                decimal(r.chainageKm(), false));
    }

    public static TopologyManagementService.CoordinateCreate command(TopologyManagementRequests.CoordinateCreate r) {
        return r == null ? null : new TopologyManagementService.CoordinateCreate(
                r.sequence(), decimal(r.latitudeDeg(), true), decimal(r.longitudeDeg(), true),
                decimal(r.elevationM(), false), decimal(r.chainageKm(), false));
    }

    public static TopologyManagementService.NodeCorrection command(TopologyManagementRequests.NodeCorrection r) {
        return r == null ? null : new TopologyManagementService.NodeCorrection(
                r.name());
    }

    public static TopologyManagementService.ConnectionCorrection command(TopologyManagementRequests.ConnectionCorrection r) {
        return r == null ? null : new TopologyManagementService.ConnectionCorrection(
                command(r.from()), command(r.to()), optional(r.pipelineSegmentId()), id(r.connectionTypeId()),
                id(r.flowDirectionId()));
    }

    public static TopologyManagementService.ConnectionCreate command(TopologyManagementRequests.ConnectionCreate r) {
        return r == null ? null : new TopologyManagementService.ConnectionCreate(
                r.code(), command(r.from()), command(r.to()), optional(r.pipelineSegmentId()), id(r.connectionTypeId()),
                id(r.flowDirectionId()));
    }

    public static TopologyManagementService.SupplierCorrection command(TopologyManagementRequests.SupplierCorrection r) {
        return r == null ? null : new TopologyManagementService.SupplierCorrection(
                id(r.partyId()), optional(r.pipelineSegmentId()), r.supplyDate(), r.contractReference(),
                r.batchReference());
    }

    public static TopologyManagementService.SupplierCreate command(TopologyManagementRequests.SupplierCreate r) {
        return r == null ? null : new TopologyManagementService.SupplierCreate(
                id(r.partyId()), optional(r.pipelineSegmentId()), r.supplyDate(), r.contractReference(),
                r.batchReference());
    }

    public static TopologyManagementService.SystemFacilityLink command(TopologyManagementRequests.SystemFacilityLink r) {
        return r == null ? null : new TopologyManagementService.SystemFacilityLink(
                id(r.facilityId()));
    }

    public static TopologyManagementService.NewNode command(TopologyManagementRequests.NewNode r) {
        return r == null ? null : new TopologyManagementService.NewNode(
                r.code(), r.name(), optional(r.facilityId()));
    }

    public static TopologyManagementService.NodeSelection command(TopologyManagementRequests.NodeSelection r) {
        return r == null ? null : new TopologyManagementService.NodeSelection(
                optional(r.nodeId()), command(r.newNode()));
    }

    public static TopologyManagementResponses.Reference response(TopologyManagementService.Reference r) {
        return r == null ? null : new TopologyManagementResponses.Reference(
                text(r.id()), r.code(), r.label(), r.active());
    }

    public static TopologyManagementResponses.LookupPage response(TopologyManagementService.LookupPage r) {
        return r == null ? null : new TopologyManagementResponses.LookupPage(
                r.items().stream().map(TopologyManagementMapper::response).toList(), text(r.nextAfterId()));
    }

    public static TopologyManagementResponses.CommandResult response(TopologyManagementService.CommandResult r) {
        return r == null ? null : new TopologyManagementResponses.CommandResult(
                text(r.systemId()), text(r.version()), text(r.resourceId()));
    }

    public static TopologyManagementResponses.SystemDetail response(TopologyManagementService.SystemDetail r) {
        return r == null ? null : new TopologyManagementResponses.SystemDetail(
                text(r.systemId()), text(r.version()), r.revisionBlocked(), r.code(), r.nameAr(), r.nameFr(), r.nameEn(),
                r.commissioningDate(), r.retirementDate(), text(r.productId()), response(r.product()),
                text(r.ownerOrganizationUnitId()), response(r.ownerOrganizationUnit()),
                text(r.pipelineSystemTypeId()), response(r.pipelineSystemType()),
                text(r.operationalStatusId()), response(r.operationalStatus()));
    }

    public static TopologyManagementResponses.SystemPage response(TopologyManagementService.SystemPage r) {
        return r == null ? null : new TopologyManagementResponses.SystemPage(
                r.items().stream().map(TopologyManagementMapper::response).toList(), text(r.nextAfterId()));
    }

    public static TopologyManagementResponses.PipelineDetail response(TopologyManagementService.PipelineDetail r) {
        return r == null ? null : new TopologyManagementResponses.PipelineDetail(
                text(r.systemId()), text(r.pipelineId()), text(r.version()), r.revisionBlocked(), r.code(), r.name(),
                r.nominalDiameter(), r.nominalThickness(), text(r.lengthKm()), r.nominalRoughness(),
                text(r.designMaxPressureBarAbsolute()), text(r.designMinPressureBarAbsolute()),
                text(r.operatingMaxPressureBarAbsolute()), text(r.operatingMinPressureBarAbsolute()),
                text(r.designCapacity()), text(r.operatingCapacity()), r.installationDate(),
                r.commissioningDate(), r.decommissioningDate(), r.retirementDate(),
                r.nominalConstructionMaterial(), text(r.ownerOrganizationUnitId()),
                response(r.ownerOrganizationUnit()), text(r.departureFacilityId()),
                response(r.departureFacility()), text(r.arrivalFacilityId()),
                response(r.arrivalFacility()), text(r.pipelineTypeId()), response(r.pipelineType()),
                text(r.operationalStatusId()), response(r.operationalStatus()), r.lengthUnit(),
                r.pressureUnit(), r.capacityUnit());
    }

    public static TopologyManagementResponses.PipelinePage response(TopologyManagementService.PipelinePage r) {
        return r == null ? null : new TopologyManagementResponses.PipelinePage(
                text(r.systemId()), text(r.version()), r.revisionBlocked(),
                r.items().stream().map(TopologyManagementMapper::response).toList(),
                text(r.nextAfterId()));
    }

    public static TopologyManagementResponses.SegmentDetail response(TopologyManagementService.SegmentDetail r) {
        return r == null ? null : new TopologyManagementResponses.SegmentDetail(
                text(r.systemId()), text(r.pipelineId()), text(r.segmentId()), text(r.version()), r.revisionBlocked(),
                r.code(), r.name(), text(r.outsideDiameterMm()), text(r.wallThicknessMm()),
                text(r.lengthKm()), text(r.roughnessMm()), text(r.startPointKm()), text(r.endPointKm()),
                r.installationDate(), r.commissioningDate(), r.decommissioningDate(), r.retirementDate(),
                r.terrainType(), text(r.managerOrganizationUnitId()),
                response(r.managerOrganizationUnit()), text(r.constructionMaterialId()),
                text(r.exteriorCoatingId()), text(r.interiorCoatingId()), text(r.departureFacilityId()),
                response(r.departureFacility()), text(r.arrivalFacilityId()),
                response(r.arrivalFacility()), text(r.operationalStatusId()),
                response(r.operationalStatus()), r.lengthUnit(), r.chainageUnit(), r.dimensionUnit());
    }

    public static TopologyManagementResponses.SegmentPage response(TopologyManagementService.SegmentPage r) {
        return r == null ? null : new TopologyManagementResponses.SegmentPage(
                text(r.systemId()), text(r.pipelineId()), text(r.version()), r.revisionBlocked(),
                r.items().stream().map(TopologyManagementMapper::response).toList(),
                text(r.nextAfterId()));
    }

    public static TopologyManagementResponses.CoordinateEntry response(TopologyManagementService.CoordinateEntry r) {
        return r == null ? null : new TopologyManagementResponses.CoordinateEntry(
                text(r.systemId()), text(r.pipelineId()), text(r.segmentId()), text(r.coordinateId()), text(r.version()),
                r.revisionBlocked(), r.sequence(), text(r.latitudeDeg()), text(r.longitudeDeg()),
                text(r.elevationM()), text(r.chainageKm()), r.datum(), r.angularUnit(),
                r.elevationUnit(), r.chainageUnit());
    }

    public static TopologyManagementResponses.CoordinatePage response(TopologyManagementService.CoordinatePage r) {
        return r == null ? null : new TopologyManagementResponses.CoordinatePage(
                text(r.systemId()), text(r.pipelineId()), text(r.segmentId()), text(r.version()), r.revisionBlocked(),
                r.items().stream().map(TopologyManagementMapper::response).toList(),
                r.nextAfterSequence());
    }

    public static TopologyManagementResponses.NodeEntry response(TopologyManagementService.NodeEntry r) {
        return r == null ? null : new TopologyManagementResponses.NodeEntry(
                text(r.systemId()), text(r.nodeId()), text(r.version()), r.revisionBlocked(), r.code(), r.name(),
                text(r.facilityId()), response(r.facility()));
    }

    public static TopologyManagementResponses.NodePage response(TopologyManagementService.NodePage r) {
        return r == null ? null : new TopologyManagementResponses.NodePage(
                text(r.systemId()), text(r.version()), r.revisionBlocked(),
                r.items().stream().map(TopologyManagementMapper::response).toList(),
                text(r.nextAfterId()));
    }

    public static TopologyManagementResponses.ConnectionEntry response(TopologyManagementService.ConnectionEntry r) {
        return r == null ? null : new TopologyManagementResponses.ConnectionEntry(
                text(r.systemId()), text(r.connectionId()), text(r.version()), r.revisionBlocked(), r.code(),
                text(r.fromNodeId()), text(r.toNodeId()), text(r.pipelineSegmentId()),
                text(r.connectionTypeId()), response(r.connectionType()), text(r.flowDirectionId()),
                response(r.flowDirection()));
    }

    public static TopologyManagementResponses.ConnectionPage response(TopologyManagementService.ConnectionPage r) {
        return r == null ? null : new TopologyManagementResponses.ConnectionPage(
                text(r.systemId()), text(r.version()), r.revisionBlocked(),
                r.items().stream().map(TopologyManagementMapper::response).toList(),
                text(r.nextAfterId()));
    }

    public static TopologyManagementResponses.SupplierEntry response(TopologyManagementService.SupplierEntry r) {
        return r == null ? null : new TopologyManagementResponses.SupplierEntry(
                text(r.systemId()), text(r.pipelineId()), text(r.supplierId()), text(r.version()), r.revisionBlocked(),
                r.supplyDate(), r.contractReference(), r.batchReference(), text(r.partyId()),
                response(r.party()), text(r.pipelineSegmentId()));
    }

    public static TopologyManagementResponses.SupplierPage response(TopologyManagementService.SupplierPage r) {
        return r == null ? null : new TopologyManagementResponses.SupplierPage(
                text(r.systemId()), text(r.pipelineId()), text(r.version()), r.revisionBlocked(),
                r.items().stream().map(TopologyManagementMapper::response).toList(),
                text(r.nextAfterId()));
    }

    public static TopologyManagementResponses.SystemFacilityEntry response(TopologyManagementService.SystemFacilityEntry r) {
        return r == null ? null : new TopologyManagementResponses.SystemFacilityEntry(
                text(r.systemId()), text(r.associationId()), text(r.version()), r.revisionBlocked(),
                text(r.facilityId()), response(r.facility()));
    }

    public static TopologyManagementResponses.SystemFacilityPage response(TopologyManagementService.SystemFacilityPage r) {
        return r == null ? null : new TopologyManagementResponses.SystemFacilityPage(
                text(r.systemId()), text(r.version()), r.revisionBlocked(),
                r.items().stream().map(TopologyManagementMapper::response).toList(),
                text(r.nextAfterId()));
    }

    public static TopologyManagementResponses.FacilitySystemEntry response(TopologyManagementService.FacilitySystemEntry r) {
        return r == null ? null : new TopologyManagementResponses.FacilitySystemEntry(
                text(r.facilityId()), text(r.associationId()), text(r.systemId()), text(r.version()),
                r.revisionBlocked(), response(r.system()));
    }

    public static TopologyManagementResponses.FacilitySystemPage response(TopologyManagementService.FacilitySystemPage r) {
        return r == null ? null : new TopologyManagementResponses.FacilitySystemPage(
                text(r.facilityId()), r.items().stream().map(TopologyManagementMapper::response).toList(),
                text(r.nextAfterId()));
    }

    public static TopologyManagementResponses.SystemRegisterEntry response(
            TopologyManagementService.SystemRegisterEntry r) {
        return new TopologyManagementResponses.SystemRegisterEntry(
                text(r.id()), r.code(), r.name(), response(r.product()),
                response(r.systemType()), response(r.operationalStatus()),
                response(r.ownerOrganizationUnit()));
    }

    public static TopologyManagementResponses.PipelineRegisterEntry response(
            TopologyManagementService.PipelineRegisterEntry r) {
        return new TopologyManagementResponses.PipelineRegisterEntry(
                text(r.id()), r.code(), r.name(), response(r.pipelineSystem()),
                response(r.product()), response(r.pipelineType()), text(r.lengthKm()),
                r.nominalDiameter(), response(r.operationalStatus()),
                response(r.ownerOrganizationUnit()));
    }

}
