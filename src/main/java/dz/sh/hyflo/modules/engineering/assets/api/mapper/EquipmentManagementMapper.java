/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : EquipmentManagementMapper
 * @CreatedOn   : 12-13-2026
 * @UpdatedOn   : 12-26-2026
 *
 * @Type        : Class
 * @Layer       : API
 * @Module      : Modules / Engineering / Assets
 * @Package     : dz.sh.hyflo.modules.engineering.assets.api.mapper
 *
 * @Description : Maps exact decimal and calendar representations.
 */

package dz.sh.hyflo.modules.engineering.assets.api.mapper;

import dz.sh.hyflo.modules.engineering.assets.application.service.EquipmentManagementService;
import dz.sh.hyflo.modules.engineering.assets.api.request.EquipmentManagementRequests;
import dz.sh.hyflo.modules.engineering.assets.api.response.EquipmentManagementResponses;
import java.math.BigDecimal;

public final class EquipmentManagementMapper {
    private EquipmentManagementMapper() {}

    public static long id(String value) {
        if (value == null || !value.matches("[1-9][0-9]{0,18}")) throw new IllegalArgumentException();
        return Long.parseLong(value);
    }

    public static Long optional(String value) { return value == null ? null : id(value); }
    public static long cursor(String value) { return "0".equals(value) ? 0 : id(value); }

    private static java.time.LocalDate date(String value) {
        if (value == null) return null;
        if (!value.matches("[0-9]{4}-[0-9]{2}-[0-9]{2}")) throw new IllegalArgumentException();
        try {
            var result = java.time.LocalDate.parse(value);
            if (result.getYear() < 1000) throw new IllegalArgumentException();
            return result;
        } catch (java.time.DateTimeException e) { throw new IllegalArgumentException(); }
    }

    private static java.time.Instant instant(String value) {
        if (value == null) return null;
        if (!value.matches("[0-9]{4}-[0-9]{2}-[0-9]{2}T[0-9]{2}:[0-9]{2}:[0-9]{2}([.][0-9]{1,6})?Z"))
            throw new IllegalArgumentException();
        try {
            var time = java.time.LocalDateTime.parse(value.substring(0, value.length()-1));
            if (time.getYear() < 1000) throw new IllegalArgumentException();
            return time.toInstant(java.time.ZoneOffset.UTC);
        } catch (java.time.DateTimeException e) { throw new IllegalArgumentException(); }
    }

    private static BigDecimal decimal(String value) {
        if (value == null) return null;
        if (!value.matches("-?[0-9]{1,13}([.][0-9]{1,6})?")) throw new IllegalArgumentException();
        return new BigDecimal(value);
    }

    public static EquipmentManagementService.EquipmentCreate command(EquipmentManagementRequests.EquipmentCreate r) {
        return new EquipmentManagementService.EquipmentCreate(
                r.code(),
                r.name(),
                r.serialNumber(),
                r.batchNumber(),
                date(r.manufacturingDate()),
                date(r.decommissioningDate()),
                date(r.retirementDate()),
                id(r.ownerOrganizationUnitId()),
                id(r.equipmentModelId()),
                id(r.assetStatusId()));
    }

    public static EquipmentManagementService.EquipmentProfile command(EquipmentManagementRequests.EquipmentProfile r) {
        return new EquipmentManagementService.EquipmentProfile(
                r.name(),
                r.serialNumber(),
                r.batchNumber(),
                date(r.manufacturingDate()));
    }

    public static EquipmentManagementService.EquipmentOwnership command(EquipmentManagementRequests.EquipmentOwnership r) {
        return new EquipmentManagementService.EquipmentOwnership(
                id(r.ownerOrganizationUnitId()));
    }

    public static EquipmentManagementService.EquipmentStatus command(EquipmentManagementRequests.EquipmentStatus r) {
        return new EquipmentManagementService.EquipmentStatus(
                id(r.assetStatusId()));
    }

    public static EquipmentManagementService.EquipmentLifecycle command(EquipmentManagementRequests.EquipmentLifecycle r) {
        return new EquipmentManagementService.EquipmentLifecycle(
                date(r.decommissioningDate()),
                date(r.retirementDate()));
    }

    public static EquipmentManagementService.InstallationCreate command(EquipmentManagementRequests.InstallationCreate r) {
        return new EquipmentManagementService.InstallationCreate(
                date(r.installationDate()),
                date(r.commissioningDate()),
                date(r.removalDate()),
                optional(r.facilityId()),
                optional(r.systemId()),
                optional(r.pipelineId()),
                optional(r.pipelineSegmentId()),
                optional(r.installerPartyId()));
    }

    public static EquipmentManagementService.InstallationCommission command(EquipmentManagementRequests.InstallationCommission r) {
        return new EquipmentManagementService.InstallationCommission(
                date(r.commissioningDate()));
    }

    public static EquipmentManagementService.InstallationRemove command(EquipmentManagementRequests.InstallationRemove r) {
        return new EquipmentManagementService.InstallationRemove(
                date(r.removalDate()));
    }

    public static EquipmentManagementService.AttributeCreate command(EquipmentManagementRequests.AttributeCreate r) {
        return new EquipmentManagementService.AttributeCreate(
                id(r.equipmentAttributeDefinitionId()),
                decimal(r.numericValue()),
                r.textValue(),
                r.booleanValue(),
                date(r.dateValue()),
                optional(r.measurementUnitId()),
                instant(r.effectiveFrom()),
                instant(r.effectiveTo()));
    }

    public static EquipmentManagementService.AttributeSupersede command(EquipmentManagementRequests.AttributeSupersede r) {
        return new EquipmentManagementService.AttributeSupersede(
                decimal(r.numericValue()),
                r.textValue(),
                r.booleanValue(),
                date(r.dateValue()),
                optional(r.measurementUnitId()),
                instant(r.effectiveFrom()),
                instant(r.effectiveTo()));
    }

    public static EquipmentManagementService.AttributeEnd command(EquipmentManagementRequests.AttributeEnd r) {
        return new EquipmentManagementService.AttributeEnd(
                instant(r.effectiveTo()));
    }

    public static EquipmentManagementResponses.Reference response(EquipmentManagementService.Reference r) {
        return r == null ? null : new EquipmentManagementResponses.Reference(
                r.id() == null ? null : r.id().toString(),
                r.code(),
                r.label(),
                r.active());
    }

    public static EquipmentManagementResponses.EquipmentDetail response(EquipmentManagementService.EquipmentDetail r) {
        return r == null ? null : new EquipmentManagementResponses.EquipmentDetail(
                r.equipmentId() == null ? null : r.equipmentId().toString(),
                r.version() == null ? null : r.version().toString(),
                r.code(),
                r.name(),
                r.serialNumber(),
                r.batchNumber(),
                r.manufacturingDate(),
                r.decommissioningDate(),
                r.retirementDate(),
                r.ownerOrganizationUnitId() == null ? null : r.ownerOrganizationUnitId().toString(),
                r.equipmentModelId() == null ? null : r.equipmentModelId().toString(),
                r.equipmentTypeId() == null ? null : r.equipmentTypeId().toString(),
                r.manufacturerPartyId() == null ? null : r.manufacturerPartyId().toString(),
                r.modelNumber(),
                r.assetStatusId() == null ? null : r.assetStatusId().toString(),
                response(r.ownerOrganizationUnit()),
                response(r.equipmentModel()),
                response(r.equipmentType()),
                response(r.manufacturer()),
                response(r.assetStatus()));
    }

    public static EquipmentManagementResponses.InstallationDetail response(EquipmentManagementService.InstallationDetail r) {
        return r == null ? null : new EquipmentManagementResponses.InstallationDetail(
                r.installationId() == null ? null : r.installationId().toString(),
                r.equipmentId() == null ? null : r.equipmentId().toString(),
                r.version() == null ? null : r.version().toString(),
                r.installationDate(),
                r.commissioningDate(),
                r.removalDate(),
                r.facilityId() == null ? null : r.facilityId().toString(),
                r.systemId() == null ? null : r.systemId().toString(),
                r.pipelineId() == null ? null : r.pipelineId().toString(),
                r.pipelineSegmentId() == null ? null : r.pipelineSegmentId().toString(),
                r.installerPartyId() == null ? null : r.installerPartyId().toString(),
                r.evidenceFileId() == null ? null : r.evidenceFileId().toString(),
                response(r.facility()),
                response(r.system()),
                response(r.pipeline()),
                response(r.segment()),
                response(r.installerParty()),
                r.revisionBlocked());
    }

    public static EquipmentManagementResponses.AttributeValueDetail response(EquipmentManagementService.AttributeValueDetail r) {
        return r == null ? null : new EquipmentManagementResponses.AttributeValueDetail(
                r.valueId() == null ? null : r.valueId().toString(),
                r.equipmentId() == null ? null : r.equipmentId().toString(),
                r.version() == null ? null : r.version().toString(),
                r.equipmentAttributeDefinitionId() == null ? null : r.equipmentAttributeDefinitionId().toString(),
                r.valueType(),
                r.required(),
                r.measurementDomainId() == null ? null : r.measurementDomainId().toString(),
                r.numericValue() == null ? null : r.numericValue().toPlainString(),
                r.textValue(),
                r.booleanValue(),
                r.dateValue(),
                r.measurementUnitId() == null ? null : r.measurementUnitId().toString(),
                r.effectiveFrom(),
                r.effectiveTo(),
                response(r.equipmentAttributeDefinition()),
                response(r.measurementUnit()));
    }

    public static EquipmentManagementResponses.LookupEntry response(EquipmentManagementService.LookupEntry r) {
        return r == null ? null : new EquipmentManagementResponses.LookupEntry(
                r.id() == null ? null : r.id().toString(),
                r.code(),
                r.label(),
                r.active(),
                r.equipmentTypeId() == null ? null : r.equipmentTypeId().toString(),
                r.manufacturerPartyId() == null ? null : r.manufacturerPartyId().toString(),
                r.modelNumber(),
                r.valueType(),
                r.required(),
                r.measurementDomainId() == null ? null : r.measurementDomainId().toString(),
                r.measurementUnitSymbol(),
                r.systemId() == null ? null : r.systemId().toString(),
                r.pipelineId() == null ? null : r.pipelineId().toString(),
                r.departureFacilityId() == null ? null : r.departureFacilityId().toString(),
                r.arrivalFacilityId() == null ? null : r.arrivalFacilityId().toString(),
                r.revisionBlocked());
    }

    public static EquipmentManagementResponses.EquipmentCommandResult response(EquipmentManagementService.EquipmentCommandResult r) {
        return r == null ? null : new EquipmentManagementResponses.EquipmentCommandResult(
                r.equipmentId() == null ? null : r.equipmentId().toString(),
                r.version() == null ? null : r.version().toString(),
                r.resourceId() == null ? null : r.resourceId().toString());
    }

    public static EquipmentManagementResponses.EquipmentPage mapEquipmentPage(EquipmentManagementService.Page<EquipmentManagementService.EquipmentDetail> page) {
        return new EquipmentManagementResponses.EquipmentPage(
                page.items().stream().map(EquipmentManagementMapper::response).toList(),
                page.next() == null ? null : page.next().toString());
    }

    public static EquipmentManagementResponses.EquipmentInstallationPage mapEquipmentInstallationPage(EquipmentManagementService.Page<EquipmentManagementService.InstallationDetail> page) {
        return new EquipmentManagementResponses.EquipmentInstallationPage(
                page.root().toString(), page.version().toString(),
                page.items().stream().map(EquipmentManagementMapper::response).toList(),
                page.next() == null ? null : page.next().toString());
    }

    public static EquipmentManagementResponses.EquipmentAttributeValuePage mapEquipmentAttributeValuePage(EquipmentManagementService.Page<EquipmentManagementService.AttributeValueDetail> page) {
        return new EquipmentManagementResponses.EquipmentAttributeValuePage(
                page.root().toString(), page.version().toString(),
                page.items().stream().map(EquipmentManagementMapper::response).toList(),
                page.next() == null ? null : page.next().toString());
    }

    public static EquipmentManagementResponses.EquipmentLookupPage mapEquipmentLookupPage(EquipmentManagementService.Page<EquipmentManagementService.LookupEntry> page) {
        return new EquipmentManagementResponses.EquipmentLookupPage(
                page.items().stream().map(EquipmentManagementMapper::response).toList(),
                page.next() == null ? null : page.next().toString());
    }

    public static EquipmentManagementService.PortCreate command(EquipmentManagementRequests.PortCreate r) {
        if (r.required() == null) throw new IllegalArgumentException();
        return new EquipmentManagementService.PortCreate(
                r.code(), r.direction(), r.compatibilityKey(), r.required());
    }

    public static EquipmentManagementResponses.PortDetail response(EquipmentManagementService.PortDetail r) {
        return r == null ? null : new EquipmentManagementResponses.PortDetail(
                r.portId() == null ? null : r.portId().toString(),
                r.equipmentId() == null ? null : r.equipmentId().toString(),
                r.code(), r.direction(), r.compatibilityKey(), r.required());
    }

    public static EquipmentManagementResponses.EquipmentPortPage mapEquipmentPortPage(EquipmentManagementService.Page<EquipmentManagementService.PortDetail> page) {
        return new EquipmentManagementResponses.EquipmentPortPage(
                page.root().toString(), page.version().toString(),
                page.items().stream().map(EquipmentManagementMapper::response).toList(),
                page.next() == null ? null : page.next().toString());
    }

    public static EquipmentManagementResponses.EquipmentRegisterEntry response(
            EquipmentManagementService.EquipmentRegisterEntry r) {
        return r == null ? null : new EquipmentManagementResponses.EquipmentRegisterEntry(
                r.id() == null ? null : r.id().toString(),
                r.code(),
                r.name(),
                r.serialNumber(),
                response(r.equipmentType()),
                response(r.model()),
                r.modelNumber(),
                response(r.manufacturer()),
                response(r.assetStatus()),
                response(r.ownerOrganizationUnit()),
                response(r.installationFacility()),
                r.asOf());
    }

}
