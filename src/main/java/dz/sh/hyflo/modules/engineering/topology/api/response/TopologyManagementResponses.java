/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : TopologyManagementResponses
 * @CreatedOn   : 12-13-2026
 * @UpdatedOn   : 12-13-2026
 *
 * @Type        : Class
 * @Layer       : Response
 * @Module      : Modules / Engineering / Topology
 * @Package     : dz.sh.hyflo.modules.engineering.topology.api.response
 *
 * @Description : Exposes bounded network projections and lossless engineering values.
 */

package dz.sh.hyflo.modules.engineering.topology.api.response;

import java.time.LocalDate;
import java.util.List;

public final class TopologyManagementResponses {
    private TopologyManagementResponses() {}

    public record Reference(
            String id, String code, String label, Boolean active) {}

    @io.swagger.v3.oas.annotations.media.Schema(name = "TopologyLookupPage")
    public record LookupPage(
            List<Reference> items, String nextAfterId) {}

    @io.swagger.v3.oas.annotations.media.Schema(name = "TopologyCommandResult")
    public record CommandResult(
            String systemId, String version, String resourceId) {}

    public record SystemDetail(
            String systemId, String version, boolean revisionBlocked, String code, String nameAr, String nameFr,
            String nameEn, LocalDate commissioningDate, LocalDate retirementDate, String productId,
            Reference product, String ownerOrganizationUnitId, Reference ownerOrganizationUnit,
            String pipelineSystemTypeId, Reference pipelineSystemType, String operationalStatusId,
            Reference operationalStatus) {}

    public record SystemPage(
            List<SystemDetail> items, String nextAfterId) {}

    public record PipelineDetail(
            String systemId, String pipelineId, String version, boolean revisionBlocked, String code, String name,
            String nominalDiameter, String nominalThickness, String lengthKm, String nominalRoughness,
            String designMaxPressureBarAbsolute, String designMinPressureBarAbsolute,
            String operatingMaxPressureBarAbsolute, String operatingMinPressureBarAbsolute,
            String designCapacity, String operatingCapacity, LocalDate installationDate,
            LocalDate commissioningDate, LocalDate decommissioningDate, LocalDate retirementDate,
            String nominalConstructionMaterial, String ownerOrganizationUnitId,
            Reference ownerOrganizationUnit, String departureFacilityId, Reference departureFacility,
            String arrivalFacilityId, Reference arrivalFacility, String pipelineTypeId,
            Reference pipelineType, String operationalStatusId, Reference operationalStatus,
            String lengthUnit, String pressureUnit, String capacityUnit) {}

    @io.swagger.v3.oas.annotations.media.Schema(name = "TopologyPipelinePage")
    public record PipelinePage(
            String systemId, String version, boolean revisionBlocked, List<PipelineDetail> items, String nextAfterId) {}

    public record SegmentDetail(
            String systemId, String pipelineId, String segmentId, String version, boolean revisionBlocked,
            String code, String name, String outsideDiameterMm, String wallThicknessMm, String lengthKm,
            String roughnessMm, String startPointKm, String endPointKm, LocalDate installationDate,
            LocalDate commissioningDate, LocalDate decommissioningDate, LocalDate retirementDate,
            String terrainType, String managerOrganizationUnitId, Reference managerOrganizationUnit,
            String constructionMaterialId, String exteriorCoatingId, String interiorCoatingId,
            String departureFacilityId, Reference departureFacility, String arrivalFacilityId,
            Reference arrivalFacility, String operationalStatusId, Reference operationalStatus,
            String lengthUnit, String chainageUnit, String dimensionUnit) {}

    public record SegmentPage(
            String systemId, String pipelineId, String version, boolean revisionBlocked, List<SegmentDetail> items,
            String nextAfterId) {}

    public record CoordinateEntry(
            String systemId, String pipelineId, String segmentId, String coordinateId, String version,
            boolean revisionBlocked, int sequence, String latitudeDeg, String longitudeDeg,
            String elevationM, String chainageKm, String datum, String angularUnit, String elevationUnit,
            String chainageUnit) {}

    public record CoordinatePage(
            String systemId, String pipelineId, String segmentId, String version, boolean revisionBlocked,
            List<CoordinateEntry> items, Integer nextAfterSequence) {}

    public record NodeEntry(
            String systemId, String nodeId, String version, boolean revisionBlocked, String code, String name,
            String facilityId, Reference facility) {}

    public record NodePage(
            String systemId, String version, boolean revisionBlocked, List<NodeEntry> items, String nextAfterId) {}

    public record ConnectionEntry(
            String systemId, String connectionId, String version, boolean revisionBlocked, String code,
            String fromNodeId, String toNodeId, String pipelineSegmentId, String connectionTypeId,
            Reference connectionType, String flowDirectionId, Reference flowDirection) {}

    public record ConnectionPage(
            String systemId, String version, boolean revisionBlocked, List<ConnectionEntry> items,
            String nextAfterId) {}

    public record SupplierEntry(
            String systemId, String pipelineId, String supplierId, String version, boolean revisionBlocked,
            LocalDate supplyDate, String contractReference, String batchReference, String partyId,
            Reference party, String pipelineSegmentId) {}

    public record SupplierPage(
            String systemId, String pipelineId, String version, boolean revisionBlocked, List<SupplierEntry> items,
            String nextAfterId) {}

    public record SystemFacilityEntry(
            String systemId, String associationId, String version, boolean revisionBlocked, String facilityId,
            Reference facility) {}

    public record SystemFacilityPage(
            String systemId, String version, boolean revisionBlocked, List<SystemFacilityEntry> items,
            String nextAfterId) {}

    /** Facility-indexed, topology-authorized recorded system memberships. */
    public record FacilitySystemEntry(
            String facilityId, String associationId, String systemId, String version,
            boolean revisionBlocked, Reference system) {}

    public record FacilitySystemPage(
            String facilityId, List<FacilitySystemEntry> items, String nextAfterId) {}

    /** Summary for the independent, authorized Pipeline System register. */
    @io.swagger.v3.oas.annotations.media.Schema(name = "TopologySystemRegisterEntry")
    public record SystemRegisterEntry(
            String id, String code, String name, Reference product,
            Reference systemType, Reference operationalStatus,
            Reference ownerOrganizationUnit) {}

    /** Summary for the independent, authorized Pipeline register. */
    @io.swagger.v3.oas.annotations.media.Schema(name = "TopologyPipelineRegisterEntry")
    public record PipelineRegisterEntry(
            String id, String code, String name, Reference pipelineSystem,
            Reference product, Reference pipelineType, String lengthKm,
            String nominalDiameter, Reference operationalStatus,
            Reference ownerOrganizationUnit) {}

    /** OpenAPI schema for the corresponding typed register response. */
    public record SystemRegisterPage(List<SystemRegisterEntry> content, int page, int size,
            long totalElements, long totalPages, boolean first, boolean last) {}

    /** OpenAPI schema for the corresponding typed register response. */
    public record PipelineRegisterPage(List<PipelineRegisterEntry> content, int page, int size,
            long totalElements, long totalPages, boolean first, boolean last) {}
}
