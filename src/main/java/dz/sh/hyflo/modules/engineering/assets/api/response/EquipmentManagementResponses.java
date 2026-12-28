/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : EquipmentManagementResponses
 * @CreatedOn   : 12-13-2026
 * @UpdatedOn   : 12-26-2026
 *
 * @Type        : Class
 * @Layer       : API
 * @Module      : Modules / Engineering / Assets
 * @Package     : dz.sh.hyflo.modules.engineering.assets.api.response
 *
 * @Description : Exposes admitted equipment records and retained histories.
 */

package dz.sh.hyflo.modules.engineering.assets.api.response;

import java.util.List;
import java.time.LocalDate;
import java.time.Instant;

public final class EquipmentManagementResponses {
    private EquipmentManagementResponses() {}

    public record Reference(
            String id,
            String code,
            String label,
            Boolean active) {}

    public record EquipmentDetail(
            String equipmentId,
            String version,
            String code,
            String name,
            String serialNumber,
            String batchNumber,
            LocalDate manufacturingDate,
            LocalDate decommissioningDate,
            LocalDate retirementDate,
            String ownerOrganizationUnitId,
            String equipmentModelId,
            String equipmentTypeId,
            String manufacturerPartyId,
            String modelNumber,
            String assetStatusId,
            Reference ownerOrganizationUnit,
            Reference equipmentModel,
            Reference equipmentType,
            Reference manufacturer,
            Reference assetStatus) {}

    public record InstallationDetail(
            String installationId,
            String equipmentId,
            String version,
            LocalDate installationDate,
            LocalDate commissioningDate,
            LocalDate removalDate,
            String facilityId,
            String systemId,
            String pipelineId,
            String pipelineSegmentId,
            String installerPartyId,
            String evidenceFileId,
            Reference facility,
            Reference system,
            Reference pipeline,
            Reference segment,
            Reference installerParty,
            Boolean revisionBlocked) {}

    public record AttributeValueDetail(
            String valueId,
            String equipmentId,
            String version,
            String equipmentAttributeDefinitionId,
            String valueType,
            Boolean required,
            String measurementDomainId,
            String numericValue,
            String textValue,
            Boolean booleanValue,
            LocalDate dateValue,
            String measurementUnitId,
            Instant effectiveFrom,
            Instant effectiveTo,
            Reference equipmentAttributeDefinition,
            Reference measurementUnit) {}

    public record LookupEntry(
            String id,
            String code,
            String label,
            Boolean active,
            String equipmentTypeId,
            String manufacturerPartyId,
            String modelNumber,
            String valueType,
            Boolean required,
            String measurementDomainId,
            String measurementUnitSymbol,
            String systemId,
            String pipelineId,
            String departureFacilityId,
            String arrivalFacilityId,
            Boolean revisionBlocked) {}

    public record EquipmentCommandResult(
            String equipmentId,
            String version,
            String resourceId) {}

    public record EquipmentPage(
            List<EquipmentDetail> items,
            String nextAfterId) {}

    public record EquipmentInstallationPage(
            String equipmentId,
            String version,
            List<InstallationDetail> items,
            String nextAfterId) {}

    public record EquipmentAttributeValuePage(
            String equipmentId,
            String version,
            List<AttributeValueDetail> items,
            String nextAfterId) {}

    public record PortDetail(
            String portId,
            String equipmentId,
            String code,
            String direction,
            String compatibilityKey,
            boolean required) {}

    public record EquipmentPortPage(
            String equipmentId,
            String version,
            List<PortDetail> items,
            String nextAfterId) {}

    public record EquipmentLookupPage(
            List<LookupEntry> items,
            String nextAfterId) {}

    /** Summary for the independent, authorized Equipment register. */
    @io.swagger.v3.oas.annotations.media.Schema(name = "EquipmentRegisterEntry")
    public record EquipmentRegisterEntry(
            String id,
            String code,
            String name,
            String serialNumber,
            Reference equipmentType,
            Reference model,
            String modelNumber,
            Reference manufacturer,
            Reference assetStatus,
            Reference ownerOrganizationUnit,
            Reference installationFacility,
            java.time.LocalDate asOf) {}

    /** OpenAPI schema for the corresponding typed register response. */
    public record EquipmentRegisterPage(List<EquipmentRegisterEntry> content, int page, int size,
            long totalElements, long totalPages, boolean first, boolean last) {}
}
