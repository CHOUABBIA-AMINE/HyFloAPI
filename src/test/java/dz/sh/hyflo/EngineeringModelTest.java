package dz.sh.hyflo;

import dz.sh.hyflo.modules.foundation.reference.domain.model.Product;
import dz.sh.hyflo.modules.foundation.reference.domain.model.Alloy;
import dz.sh.hyflo.modules.engineering.topology.domain.model.PipelineSystemType;
import dz.sh.hyflo.modules.engineering.topology.domain.model.PipelineType;
import dz.sh.hyflo.modules.engineering.topology.domain.model.OperationalStatus;
import dz.sh.hyflo.modules.engineering.topology.domain.model.ConnectionType;
import dz.sh.hyflo.modules.engineering.topology.domain.model.FlowDirection;
import dz.sh.hyflo.modules.engineering.topology.domain.model.PipelineSystem;
import dz.sh.hyflo.modules.engineering.topology.domain.model.Pipeline;
import dz.sh.hyflo.modules.engineering.topology.domain.model.PipelineSegment;
import dz.sh.hyflo.modules.engineering.topology.domain.model.Coordinate;
import dz.sh.hyflo.modules.engineering.topology.domain.model.TopologyNode;
import dz.sh.hyflo.modules.engineering.topology.domain.model.TopologyConnection;
import dz.sh.hyflo.modules.engineering.topology.domain.model.PipelineSupplier;
import dz.sh.hyflo.modules.engineering.topology.domain.model.PipelineSystemFacility;
import dz.sh.hyflo.modules.engineering.topology.domain.model.TopologyRevision;
import dz.sh.hyflo.modules.engineering.assets.domain.model.GraphicalSymbol;
import dz.sh.hyflo.modules.engineering.assets.application.service.SvgSymbolValidator;
import dz.sh.hyflo.modules.engineering.assets.domain.model.FacilityType;
import dz.sh.hyflo.modules.engineering.assets.domain.model.EquipmentType;
import dz.sh.hyflo.modules.engineering.assets.domain.model.AssetStatus;
import dz.sh.hyflo.modules.engineering.assets.domain.model.Facility;
import dz.sh.hyflo.modules.engineering.assets.domain.model.Equipment;
import dz.sh.hyflo.modules.engineering.assets.domain.model.EquipmentModel;
import dz.sh.hyflo.modules.engineering.assets.domain.model.EquipmentInstallation;
import dz.sh.hyflo.modules.engineering.assets.domain.model.EquipmentAttributeDefinition;
import dz.sh.hyflo.modules.engineering.assets.domain.model.EquipmentAttributeValue;
import dz.sh.hyflo.modules.engineering.assets.domain.model.AssetLifecycleEvent;
import dz.sh.hyflo.modules.engineering.assets.domain.model.MaintenanceWorkOrder;
import dz.sh.hyflo.modules.engineering.assets.domain.model.FacilityProduct;
import dz.sh.hyflo.modules.engineering.assets.domain.model.FacilityParty;
import dz.sh.hyflo.modules.engineering.party.domain.model.PartyType;
import dz.sh.hyflo.modules.engineering.party.domain.model.PartyStatus;
import dz.sh.hyflo.modules.engineering.party.domain.model.PartyRole;
import dz.sh.hyflo.modules.engineering.party.domain.model.Party;
import dz.sh.hyflo.modules.engineering.party.domain.model.PartyRoleAssignment;
import dz.sh.hyflo.modules.engineering.party.domain.model.PartyAddress;
import dz.sh.hyflo.modules.engineering.party.domain.model.PartyContactPoint;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

class EngineeringModelTest {
    private static final LocalDate DAY = LocalDate.of(2026, 11, 28);
    private static final Instant NOW = Instant.parse("2026-11-28T12:00:00Z");
    private static BigDecimal d(String value) { return new BigDecimal(value); }

    @Test
    void enforcesRegisteredEngineeringInvariants() {
        String root = "<svg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 64 64'>";
        String svg = SvgSymbolValidator.canonicalize(root + "<path d='M0 0L64 64' stroke='#000'/></svg>");
        assertThat(svg).isEqualTo("<svg xmlns=\"http://www.w3.org/2000/svg\" viewBox=\"0 0 64 64\"><path d=\"M 0 0 L 64 64\" stroke=\"currentColor\"/></svg>");
        assertThat(SvgSymbolValidator.canonicalize(svg)).isEqualTo(svg);
        for (String shape : java.util.List.of("<g><circle r='1e1'/></g>", "<rect width='8' height='4'/>",
                "<ellipse rx='2' ry='4'/>", "<line x1='0' y1='0' x2='64' y2='64'/>",
                "<polyline points='0,0 2,3'/>", "<polygon points='0,0 2,3 4,5'/>",
                "<path d='M0 0 2 3 h1 v2 C1 2 3 4 5 6 s1 2 3 4 Q1 2 3 4 t1 2 A2 3 0 0 1 5 6 z'/>")) {
            String canonical = SvgSymbolValidator.canonicalize(root + shape + "</svg>");
            assertThat(SvgSymbolValidator.canonicalize(canonical)).isEqualTo(canonical);
        }
        for (String invalid : java.util.List.of("<script/>", "<foreignObject/>", "<use href='https://example.invalid/x'/>",
                "<path d='M0 0' onload='x'/>", "<circle r='-1'/>", "<circle r='4097'/>",
                "<circle r='NaN'/>", "<circle r='1' style='fill:red'/>", "<circle r='1' fill='url(x)'/>",
                "<path d='L0 0'/>", "<path d='M0'/>", "<path d='M0 0 A2 2 0 2 0 1 1'/>",
                "<polyline points='0,0 1'/>", "<polyline points='0-1 2,3'/>", "<rect width='1'/>",
                "<!-- hidden -->", "<?instruction data?>", "<![CDATA[text]]>", "text",
                "<g>".repeat(8) + "</g>".repeat(8), "<circle r='1'/>".repeat(128),
                "<path d='M0 0 " + "L1 1 ".repeat(700) + "'/>")) {
            assertThatIllegalArgumentException().isThrownBy(() -> SvgSymbolValidator.canonicalize(root + invalid + "</svg>"));
        }
        assertThatIllegalArgumentException().isThrownBy(() -> SvgSymbolValidator.canonicalize(
                "<!DOCTYPE svg [<!ENTITY x SYSTEM 'file:///not-accessed'>]>" + root + "&x;</svg>"));
        assertThatIllegalArgumentException().isThrownBy(() -> SvgSymbolValidator.canonicalize(root + " ".repeat(16384) + "</svg>"));
        assertThatIllegalArgumentException().isThrownBy(() -> SvgSymbolValidator.canonicalize(root.replace("64 64", "32 32") + "</svg>"));
        String maxElements = SvgSymbolValidator.canonicalize(root + "<circle r='1'/>".repeat(127) + "</svg>");
        assertThat(SvgSymbolValidator.canonicalize(maxElements)).isEqualTo(maxElements);
        var symbol = new GraphicalSymbol(" synthetic-symbol ", null, "Symbole", null, svg);
        assertThat(symbol.getCode()).isEqualTo("SYNTHETIC-SYMBOL");
        assertThat(symbol.getVersion()).isZero();
        var symbolType = new FacilityType("SYMBOL_TYPE", null, null, "Symbol type", true);
        assertThat(symbolType.getGraphicalSymbol()).isNull();
        symbolType.assignGraphicalSymbol(symbol);
        assertThat(symbolType.getGraphicalSymbol()).isSameAs(symbol);
        symbolType.assignGraphicalSymbol(null);
        symbol.retire();
        assertThatIllegalArgumentException().isThrownBy(() -> symbolType.assignGraphicalSymbol(symbol));
        symbolType.retire();
        assertThatIllegalArgumentException().isThrownBy(() -> symbolType.assignGraphicalSymbol(null));
        assertThatIllegalArgumentException().isThrownBy(() -> new GraphicalSymbol("invalid code", null, null, "Name", svg));
        assertThatIllegalArgumentException().isThrownBy(() -> new GraphicalSymbol("VALID", null, null, null, svg));

        var product = new Product("SYNTHETIC_PRODUCT", null, null, "Synthetic Product", d("800"), d("0.01"), d("60"), d("0.01"), true, true, d("288.15"), d("1.01325"));
        var alloy = new Alloy("SYNTHETIC_ALLOY", null, null, "Synthetic Alloy", null, null, null, true);
        var pipelineSystemType = new PipelineSystemType("SYNTHETIC_PIPELINESYSTEMTYPE", null, null, "Synthetic PipelineSystemType", true);
        var pipelineType = new PipelineType("SYNTHETIC_PIPELINETYPE", null, null, "Synthetic PipelineType", true);
        var operationalStatus = new OperationalStatus("SYNTHETIC_OPERATIONALSTATUS", null, null, "Synthetic OperationalStatus", true);
        var connectionType = new ConnectionType("SYNTHETIC_CONNECTIONTYPE", null, null, "Synthetic ConnectionType", true);
        var flowDirection = new FlowDirection("SYNTHETIC_FLOWDIRECTION", null, null, "Synthetic FlowDirection", true);
        var pipelineSystem = new PipelineSystem("SYNTHETIC_PIPELINESYSTEM", null, null, "Synthetic PipelineSystem", DAY, DAY.plusYears(30), 1L, 1L, pipelineSystemType, operationalStatus);
        var pipeline = new Pipeline("SYNTHETIC_PIPELINE", "Synthetic name", "DN500", "10 mm", d("1.125"), "Typical coated steel", d("80"), d("10"), d("60"), d("20"), d("100"), d("90"), DAY, DAY.plusDays(1), null, null, "Carbon steel", 1L, 1L, 2L, pipelineSystem, pipelineType, operationalStatus);
        var pipelineSegment = new PipelineSegment("SYNTHETIC_PIPELINESEGMENT", "Synthetic name", d("500"), d("10"), d("0.1"), d("0.03"), d("0"), d("0.1"), null, null, null, null, "FLAT", 1L, 1L, null, null, null, null, pipeline, operationalStatus);
        assertThat(pipelineSystem.getVersion()).isZero();
        org.assertj.core.api.Assertions.assertThatThrownBy(() -> pipelineSegment.correctChainage(d("0.2"), d("0.1")))
                .isInstanceOf(IllegalArgumentException.class);
        assertThat(pipelineSegment.getStartPointKm()).isEqualByComparingTo("0");
        org.assertj.core.api.Assertions.assertThatThrownBy(() -> pipeline.reviseTechnical("DN500", null, null,
                null, d("1.125"), d("80"), null, null, d("90"), null, null))
                .isInstanceOf(IllegalArgumentException.class);
        assertThat(pipeline.getOperatingMinPressureBarAbsolute()).isEqualByComparingTo("20");
        java.util.function.Function<String, String> systemCode = code -> new PipelineSystem(code,
                null, null, "Synthetic PipelineSystem", DAY, DAY.plusYears(30), 1L, 1L,
                pipelineSystemType, operationalStatus).getCode();
        java.util.function.Function<String, String> pipelineCode = code -> new Pipeline(code,
                "Synthetic pipeline", "DN500", null, d("1.125"), null, null, null, null, null, null, null,
                DAY, null, null, null, null, 1L, null, null, pipelineSystem, pipelineType, operationalStatus)
                .getCode();
        java.util.function.Function<String, String> segmentCode = code -> new PipelineSegment(code,
                "Synthetic segment", d("500"), d("10"), d("0.1"), null, d("0"), d("0.1"),
                null, null, null, null, null, null, null, null, null, null, null, pipeline, operationalStatus)
                .getCode();
        assertThat(systemCode.apply("OZ1/OZ2")).isEqualTo("OZ1/OZ2");
        assertThat(systemCode.apply(" oz1/oz2 ")).isEqualTo("OZ1/OZ2");
        assertThat(pipelineCode.apply("OZ1/OZ2")).isEqualTo("OZ1/OZ2");
        assertThat(pipelineCode.apply(" oz1/oz2 ")).isEqualTo("OZ1/OZ2");
        assertThat(segmentCode.apply("S01-OZ1/OZ2")).isEqualTo("S01-OZ1/OZ2");
        assertThat(segmentCode.apply(" s01-oz1/oz2 ")).isEqualTo("S01-OZ1/OZ2");
        String maxLengthTopologyCode = "A".repeat(62) + "/2";
        for (var constructCode : java.util.List.of(systemCode, pipelineCode, segmentCode)) {
            assertThat(constructCode.apply("LEGACY_CODE-1.2")).isEqualTo("LEGACY_CODE-1.2");
            assertThat(constructCode.apply(maxLengthTopologyCode)).isEqualTo(maxLengthTopologyCode);
            assertThatIllegalArgumentException()
                    .isThrownBy(() -> constructCode.apply(maxLengthTopologyCode + "A"))
                    .withMessage("Invalid code");
            for (String invalidCode : java.util.List.of("1OZ1/OZ2", "/OZ1", "OZ1/", "OZ1//OZ2",
                    "OZ1/.OZ2", "OZ1/OZ 2", "OZ1/OZ@2")) {
                assertThatIllegalArgumentException()
                        .isThrownBy(() -> constructCode.apply(invalidCode))
                        .withMessage("Invalid stable code");
            }
        }
        var coordinate = new Coordinate(1, d("35.2"), d("2.3"), d("100"), d("0.05"), pipelineSegment);
        var topologyNode = new TopologyNode("SYNTHETIC_TOPOLOGYNODE", "Synthetic name", 1L);
        var secondNode = new TopologyNode("SECOND_NODE", "Second node", null);
        var topologyConnection = new TopologyConnection("SYNTHETIC_TOPOLOGYCONNECTION", pipelineSystem, topologyNode, secondNode, pipelineSegment, connectionType, flowDirection);
        var pipelineSupplier = new PipelineSupplier(DAY, null, "BATCH-1", 1L, pipeline, pipelineSegment);
        assertThat(pipelineSupplier.getPipelineSegment()).isSameAs(pipelineSegment);
        var wholePipelineSupplier = new PipelineSupplier(DAY, "CONTRACT", null, 2L, pipeline, null);
        assertThat(wholePipelineSupplier.getPipeline()).isSameAs(pipeline);
        assertThat(wholePipelineSupplier.getPipelineSegment()).isNull();
        var pipelineSystemFacility = new PipelineSystemFacility(1L, pipelineSystem);
        var topologyRevision = new TopologyRevision(1, "a".repeat(64), NOW, 1L, 1L, 1L, pipelineSystem);
        var facilityType = new FacilityType("SYNTHETIC_FACILITYTYPE", null, null, "Synthetic FacilityType", true);
        var equipmentType = new EquipmentType("SYNTHETIC_EQUIPMENTTYPE", null, null, "Synthetic EquipmentType", true);
        var assetStatus = new AssetStatus("SYNTHETIC_ASSETSTATUS", null, null, "Synthetic AssetStatus", true);
        var facility = new Facility("SYNTHETIC_FACILITY", "Synthetic name", d("100"), DAY, DAY.plusDays(1), null, null, 1L, 1L, 2L, 1L, facilityType, assetStatus, null);
        assertThat(facility.getVersion()).isZero();
        assertThatIllegalArgumentException().isThrownBy(() -> facility.changeParent(facility));
        assertThatIllegalArgumentException().isThrownBy(() -> facility.correctOwnership(0L));
        assertThatIllegalArgumentException().isThrownBy(() -> facility.assignLocation(-1L));
        assertThatIllegalArgumentException().isThrownBy(() -> facility.changeStatus(null));
        assertThatIllegalArgumentException().isThrownBy(() -> facility.recordLifecycle(DAY, DAY.plusDays(1)));
        assertThatIllegalArgumentException().isThrownBy(() ->
                facility.amendProfile("Test", d("1.0000001"), DAY, null, null, null, facilityType));
        assertThat(facility.getNominalCapacity()).isEqualByComparingTo("100");
        assertThat(facility.getCode()).isEqualTo("SYNTHETIC_FACILITY");
        String maxLengthCode = "A".repeat(62) + "/2";
        for (String validCode : java.util.List.of("SP1-OZ1/OZ2", " sp1-oz1/oz2 ", maxLengthCode)) {
            var codedFacility = new Facility(validCode, "Synthetic facility", null,
                    null, null, null, null, null, 1L, null, null, facilityType, assetStatus, null);
            String expectedCode = validCode.equals(maxLengthCode) ? maxLengthCode : "SP1-OZ1/OZ2";
            assertThat(codedFacility.getCode()).isEqualTo(expectedCode);
        }
        assertThatIllegalArgumentException()
                .isThrownBy(() -> new Facility(maxLengthCode + "A", "Synthetic facility", null,
                        null, null, null, null, null, 1L, null, null, facilityType, assetStatus, null))
                .withMessage("Invalid code");
        for (String invalidCode : java.util.List.of("1SP-OZ1/OZ2", "/SP1-OZ1", "SP1-OZ1/",
                "SP1-OZ1//OZ2", "SP1-OZ1/OZ 2", "SP1-OZ1/OZ@2", "SP1-OZ1/.OZ2")) {
            assertThatIllegalArgumentException()
                    .isThrownBy(() -> new Facility(invalidCode, "Synthetic facility", null,
                            null, null, null, null, null, 1L, null, null, facilityType, assetStatus, null))
                    .withMessage("Invalid stable code");
        }
        assertThat(facility.getNominalCapacity()).isEqualByComparingTo(d("100"));
        assertThat(Facility.CAPACITY_UNIT_CODE).isEqualTo(Pipeline.CAPACITY_UNIT_CODE);
        assertThat(facility.getOwnerOrganizationUnitId()).isEqualTo(1L);
        assertThat(facility.getManagerOrganizationUnitId()).isEqualTo(2L);
        var draftFacility = new Facility("DRAFT_FACILITY", "Draft facility", null,
                null, null, null, null, null, 1L, null, null, facilityType, assetStatus, null);
        assertThat(draftFacility.getManagerOrganizationUnitId()).isNull();
        assertThat(draftFacility.getNominalCapacity()).isNull();
        for (long invalid : new long[]{0L, -1L}) {
            assertThatIllegalArgumentException().isThrownBy(() -> new Facility("BAD_MANAGER", "Synthetic facility",
                    d("100"), null, null, null, null, null, 1L, invalid, null, facilityType, assetStatus, null))
                    .withMessage("Invalid managerOrganizationUnitId");
            assertThatIllegalArgumentException().isThrownBy(() -> new Facility("BAD_CAPACITY", "Synthetic facility",
                    BigDecimal.valueOf(invalid), null, null, null, null, null, 1L, 2L, null,
                    facilityType, assetStatus, null)).withMessage("Expected positive nominalCapacity");
        }
        assertThat(topologyNode.getFacilityId()).isEqualTo(1L);
        assertThat(secondNode.getFacilityId()).isNull();
        assertThat(topologyConnection.getPipelineSegment()).isSameAs(pipelineSegment);
        var logicalConnection = new TopologyConnection("LOGICAL_EDGE", pipelineSystem, secondNode,
                topologyNode, null, connectionType, flowDirection);
        assertThat(logicalConnection.getPipelineSegment()).isNull();
        assertThat(logicalConnection.getFlowDirection()).isSameAs(flowDirection);
        var equipmentModel = new EquipmentModel("SYNTHETIC_EQUIPMENTMODEL", "Synthetic name", "MODEL-1", null, 1L, equipmentType);
        assertThat(equipmentModel.getCode()).isEqualTo("SYNTHETIC_EQUIPMENTMODEL");
        String maxLengthModelCode = "A".repeat(62) + "/2";
        String maxLengthDigitLeadingModelCode = "1" + "A".repeat(61) + "/2";
        var validModelCodes = java.util.Map.of(
                "LM2500/PGT25", "LM2500/PGT25",
                " lm2500/pgt25 ", "LM2500/PGT25",
                "PCL603/2", "PCL603/2",
                "DVDS12x14x14.1/2R/H", "DVDS12X14X14.1/2R/H",
                maxLengthModelCode, maxLengthModelCode,
                "12/16LPLD19", "12/16LPLD19",
                "20x20x38KXHOH-25", "20X20X38KXHOH-25",
                "18QLC25", "18QLC25",
                "123", "123",
                maxLengthDigitLeadingModelCode, maxLengthDigitLeadingModelCode);
        validModelCodes.forEach((input, expected) ->
                assertThat(new EquipmentModel(input, "Synthetic model", "MODEL-1", null, 1L, equipmentType)
                        .getCode()).isEqualTo(expected));
        assertThatIllegalArgumentException()
                .isThrownBy(() -> new EquipmentModel(maxLengthModelCode + "A", "Synthetic model", "MODEL-1",
                        null, 1L, equipmentType))
                .withMessage("Invalid code");
        assertThatIllegalArgumentException()
                .isThrownBy(() -> new EquipmentModel(maxLengthDigitLeadingModelCode + "A", "Synthetic model",
                        "MODEL-1", null, 1L, equipmentType))
                .withMessage("Invalid code");
        for (String invalidCode : java.util.List.of("/LM2500", "LM2500/", "LM2500//PGT25",
                "LM2500/.PGT25", "LM2500/PGT 25", "LM2500/PGT@25",
                "/12", "12/", "12//16", "12/-16", "12 16", "12@16")) {
            assertThatIllegalArgumentException()
                    .isThrownBy(() -> new EquipmentModel(invalidCode, "Synthetic model", "MODEL-1",
                            null, 1L, equipmentType))
                    .withMessage("Invalid stable code");
        }
        var equipment = new Equipment("SYNTHETIC_EQUIPMENT", "Synthetic name", "SERIAL-1", null, DAY, null, null, 1L, equipmentModel, assetStatus);
        var equipmentInstallation = new EquipmentInstallation(DAY.plusDays(1), DAY.plusDays(2), null, 1L, null, null, equipment, facility);
        assertThat(equipment.getVersion()).isZero();
        org.assertj.core.api.Assertions.assertThatThrownBy(() -> equipmentInstallation.commission(DAY.plusDays(3), DAY))
                .isInstanceOf(IllegalStateException.class);
        org.assertj.core.api.Assertions.assertThatThrownBy(() -> equipmentInstallation.remove(DAY.plusDays(2)))
                .isInstanceOf(IllegalStateException.class);
        assertThat(equipment.getModelNumber()).isEqualTo(equipmentModel.getModelNumber());
        assertThat(equipment.getManufacturerPartyId()).isEqualTo(equipmentModel.getManufacturerPartyId());
        assertThat(equipment.getEquipmentType()).isSameAs(equipmentModel.getEquipmentType());
        assertThatIllegalArgumentException().isThrownBy(() -> new Equipment("BAD_MODEL", "Equipment without a model",
                null, null, DAY, null, null, 1L, null, assetStatus));
        var equipmentAttributeDefinition = new EquipmentAttributeDefinition("SYNTHETIC_EQUIPMENTATTRIBUTEDEFINITION", null, null, "Synthetic EquipmentAttributeDefinition", "NUMERIC", true, true, 1L, equipmentType);
        var equipmentAttributeValue = new EquipmentAttributeValue(d("10"), null, null, null, NOW, NOW.plusSeconds(60), 1L, equipment, equipmentAttributeDefinition);
        org.assertj.core.api.Assertions.assertThatThrownBy(() -> equipmentAttributeValue.close(NOW.plusSeconds(90)))
                .isInstanceOf(IllegalStateException.class);
        var assetLifecycleEvent = new AssetLifecycleEvent("REGISTERED", NOW, "Synthetic reason", 1L, equipment, null, null, assetStatus);
        var maintenanceWorkOrder = new MaintenanceWorkOrder("SYNTHETIC_MAINTENANCEWORKORDER", "Synthetic description", NOW, NOW.plusSeconds(60), NOW.plusSeconds(120), "OPEN", null, null, null, equipment);
        var facilityProduct = new FacilityProduct(1L, facility);
        var facilityParty = new FacilityParty(1L, 1L, facility);
        var partyType = new PartyType("SYNTHETIC_PARTYTYPE", null, null, "Synthetic PartyType", true);
        var partyStatus = new PartyStatus("SYNTHETIC_PARTYSTATUS", null, null, "Synthetic PartyStatus", true);
        var partyRole = new PartyRole("SYNTHETIC_PARTYROLE", null, null, "Synthetic PartyRole", true);
        var party = new Party("SYNTHETIC_PARTY", "Synthetic legalName", null, "SYNTHETIC", null, null, 1L, partyType, partyStatus);
        var partyRoleAssignment = new PartyRoleAssignment(DAY, DAY.plusYears(1), party, partyRole);
        var partyAddress = new PartyAddress("Synthetic address", null, true, null, null, party);
        String maxLengthPostalCode = "0".repeat(64);
        java.util.Map.of("16000", "16000", "01000", "01000", " 01000 ", "01000",
                " ab-12 ", "AB-12", maxLengthPostalCode, maxLengthPostalCode)
                .forEach((input, expected) -> assertThat(new PartyAddress("Synthetic address", input,
                        true, null, null, party).getPostalCode()).isEqualTo(expected));
        assertThat(partyAddress.getPostalCode()).isNull();
        for (String invalidPostalCode : java.util.List.of("", " ", "0".repeat(65))) {
            assertThatIllegalArgumentException()
                    .isThrownBy(() -> new PartyAddress("Synthetic address", invalidPostalCode,
                            true, null, null, party))
                    .withMessage("Invalid postalCode");
        }
        for (String invalidPostalCode : java.util.List.of("16 000", "16000/1234", "-16000", "١٦٠٠٠")) {
            assertThatIllegalArgumentException()
                    .isThrownBy(() -> new PartyAddress("Synthetic address", invalidPostalCode,
                            true, null, null, party))
                    .withMessage("Invalid stable postalCode");
        }
        var partyContactPoint = new PartyContactPoint("EMAIL", "synthetic@example.invalid", true, party);
        var otherSystem = new PipelineSystem("OTHER_SYSTEM", null, null, "Synthetic PipelineSystem", DAY, DAY.plusYears(30), 1L, 1L, pipelineSystemType, operationalStatus);
        var otherPipeline = new Pipeline("OTHER_PIPELINE", "Synthetic name", "DN500", null, d("1.125"), null, d("80"), d("10"), d("60"), d("20"), d("100"), d("90"), DAY, DAY.plusDays(1), null, null, null, 1L, 1L, 2L, otherSystem, pipelineType, operationalStatus);
        assertThatIllegalArgumentException().isThrownBy(() -> new Pipeline("SYNTHETIC_PIPELINE", "Synthetic name", " ", "10 mm", d("1.125"), "Typical coated steel", d("80"), d("10"), d("60"), d("20"), d("100"), d("90"), DAY, DAY.plusDays(1), null, null, "Carbon steel", 1L, 1L, 2L, pipelineSystem, pipelineType, operationalStatus));
        assertThatIllegalArgumentException().isThrownBy(() -> new Pipeline("SYNTHETIC_PIPELINE", "Synthetic name", "DN500", "x".repeat(161), d("1.125"), "Typical coated steel", d("80"), d("10"), d("60"), d("20"), d("100"), d("90"), DAY, DAY.plusDays(1), null, null, "Carbon steel", 1L, 1L, 2L, pipelineSystem, pipelineType, operationalStatus));
        assertThatIllegalArgumentException().isThrownBy(() -> new Pipeline("SYNTHETIC_PIPELINE", "Synthetic name", "DN500", "10 mm", d("1.125"), "Typical coated steel", d("40"), d("10"), d("60"), d("20"), d("100"), d("90"), DAY, DAY.plusDays(1), null, null, "Carbon steel", 1L, 1L, 2L, pipelineSystem, pipelineType, operationalStatus));
        assertThatIllegalArgumentException().isThrownBy(() -> new Pipeline("SYNTHETIC_PIPELINE", "Synthetic name", "DN500", "10 mm", d("1.125"), "Typical coated steel", d("80"), d("10"), d("60"), d("20"), d("0"), d("90"), DAY, DAY.plusDays(1), null, null, "Carbon steel", 1L, 1L, 2L, pipelineSystem, pipelineType, operationalStatus));
        assertThatIllegalArgumentException().isThrownBy(() -> new Pipeline("SYNTHETIC_PIPELINE", "Synthetic name", "DN500", "10 mm", d("1.125"), "Typical coated steel", d("80"), d("10"), d("60"), d("20"), d("100"), d("-1"), DAY, DAY.plusDays(1), null, null, "Carbon steel", 1L, 1L, 2L, pipelineSystem, pipelineType, operationalStatus));
        assertThatIllegalArgumentException().isThrownBy(() -> new Pipeline("SYNTHETIC_PIPELINE", "Synthetic name", "DN500", "10 mm", d("1.125"), "Typical coated steel", d("80"), d("10"), d("60"), d("20"), d("100"), d("90"), DAY, DAY.minusDays(1), null, null, "Carbon steel", 1L, 1L, 2L, pipelineSystem, pipelineType, operationalStatus));
        for (BigDecimal invalidLength : java.util.Arrays.asList(null, d("0"), d("-1"), d("1.1250001"))) {
            assertThatIllegalArgumentException().isThrownBy(() -> new Pipeline("BAD_LENGTH", "Synthetic pipeline",
                    "DN500", "10 mm", invalidLength, null, null, null, null, null, null, null,
                    DAY, null, null, null, null, 1L, null, null,
                    pipelineSystem, pipelineType, operationalStatus)).withMessageContaining("lengthKm");
        }
        var finalSegment = new PipelineSegment("FINAL_SEGMENT", "Synthetic segment",
                d("500"), d("10"), d("0.095"), null, d("1.025"), d("1.125"),
                null, null, null, null, null, null, null, null, null, null, null, pipeline, operationalStatus);
        assertThat(finalSegment.getEndPointKm()).isEqualByComparingTo(d("1.125"));
        assertThat(pipeline.getNominalConstructionMaterial()).isEqualTo("Carbon steel");
        assertThat(otherPipeline.getNominalConstructionMaterial()).isNull();
        for (String invalidMaterial : java.util.List.of(" ", "x".repeat(161))) {
            assertThatIllegalArgumentException().isThrownBy(() -> new Pipeline("BAD_MATERIAL", "Synthetic pipeline",
                    "DN500", "10 mm", d("1.125"), null, null, null, null, null, null, null,
                    DAY, null, null, null, invalidMaterial, 1L, null, null,
                    pipelineSystem, pipelineType, operationalStatus)).withMessage("Invalid nominalConstructionMaterial");
        }
        assertThat(pipeline.getNominalRoughness()).isEqualTo("Typical coated steel");
        assertThat(otherPipeline.getNominalRoughness()).isNull();
        assertThat(finalSegment.getLengthKm()).isEqualByComparingTo(d("0.095"));
        assertThat(finalSegment.getManagerOrganizationUnitId()).isNull();
        assertThat(finalSegment.getPipeline().getOwnerOrganizationUnitId()).isEqualTo(1L);
        assertThat(coordinate.getChainageKm()).isEqualByComparingTo(d("0.05"));
        assertThat(new Coordinate(2, d("35.2"), d("2.3"), d("100"), null, finalSegment)
                .getChainageKm()).isNull();
        for (String boundary : java.util.List.of("1.025", "1.125")) {
            assertThat(new Coordinate(2, d("35.2"), d("2.3"), d("100"), d(boundary), finalSegment)
                    .getChainageKm()).isEqualByComparingTo(d(boundary));
        }
        for (String outside : java.util.List.of("1.024999", "1.125001")) {
            assertThatIllegalArgumentException().isThrownBy(() ->
                    new Coordinate(2, d("35.2"), d("2.3"), d("100"), d(outside), finalSegment));
        }
        for (long manager : new long[]{0L, -1L}) {
            assertThatIllegalArgumentException().isThrownBy(() -> new PipelineSegment("BAD_MANAGER", "Synthetic segment",
                    d("500"), d("10"), d("0.1"), null, d("1.025"), d("1.125"),
                    null, null, null, null, null, manager, null, null, null, null, null, pipeline, operationalStatus))
                    .withMessage("Invalid managerOrganizationUnitId");
        }
        for (String invalidRoughness : java.util.List.of(" ", "x".repeat(161))) {
            assertThatIllegalArgumentException().isThrownBy(() -> new Pipeline("BAD_ROUGHNESS", "Synthetic pipeline",
                    "DN500", "10 mm", d("1.125"), invalidRoughness, null, null, null, null, null, null,
                    DAY, null, null, null, null, 1L, null, null,
                    pipelineSystem, pipelineType, operationalStatus)).withMessage("Invalid nominalRoughness");
        }
        for (String invalidEnd : java.util.List.of("1.126", "1.025", "1.024")) {
            assertThatIllegalArgumentException().isThrownBy(() -> new PipelineSegment("BAD_CHAINAGE", "Synthetic segment",
                    d("500"), d("10"), d("0.1"), null, d("1.025"), d(invalidEnd),
                    null, null, null, null, null, 1L, null, null, null, null, null, pipeline, operationalStatus))
                    .withMessage("Invalid segment chainage");
        }
        assertThatIllegalArgumentException().isThrownBy(() -> new PipelineSegment("BAD_BORE", "Synthetic segment",
                d("500"), d("250"), d("0.1"), d("0.03"), d("0"), d("0.1"),
                null, null, null, null, "FLAT", 1L, 1L, null, null, null, null, pipeline, operationalStatus));
        assertThatIllegalArgumentException().isThrownBy(() -> new Coordinate(1, d("91"), d("2.3"), d("100"), d("0.05"), pipelineSegment));
        assertThatIllegalArgumentException().isThrownBy(() -> new Coordinate(1, d("35.2"), d("2.3"), d("100"), d("0.101"), pipelineSegment));
        assertThatIllegalArgumentException().isThrownBy(() -> new TopologyConnection("SYNTHETIC_TOPOLOGYCONNECTION", pipelineSystem, topologyNode, topologyNode, pipelineSegment, connectionType, flowDirection));
        assertThatIllegalArgumentException().isThrownBy(() -> new TopologyConnection("SYNTHETIC_TOPOLOGYCONNECTION", otherSystem, topologyNode, secondNode, pipelineSegment, connectionType, flowDirection));
        assertThatIllegalArgumentException().isThrownBy(() -> new PipelineSupplier(DAY, null, "BATCH-1", 1L, otherPipeline, pipelineSegment));
        assertThatIllegalArgumentException().isThrownBy(() -> new TopologyRevision(1, "a".repeat(64), NOW, 1L, 1L, null, pipelineSystem));
        assertThatIllegalArgumentException().isThrownBy(() -> new TopologyRevision(1, "invalid", NOW, 1L, 1L, 1L, pipelineSystem));
        assertThatIllegalArgumentException().isThrownBy(() -> new Equipment("BAD_OWNER", "Equipment",
                null, null, DAY, null, null, 0L, equipmentModel, assetStatus));
        assertThatIllegalArgumentException().isThrownBy(() -> new Equipment("BAD_STATUS", "Equipment",
                null, null, DAY, null, null, 1L, equipmentModel, null));
        assertThatIllegalArgumentException().isThrownBy(() -> new Equipment("BAD_DATES", "Equipment",
                null, null, DAY, DAY.minusDays(1), null, 1L, equipmentModel, assetStatus));
        assertThatIllegalArgumentException().isThrownBy(() -> new EquipmentInstallation(DAY.plusDays(1), DAY.plusDays(2), null, null, null, null, equipment, null));
        assertThatIllegalArgumentException().isThrownBy(() -> new EquipmentAttributeDefinition("SYNTHETIC_EQUIPMENTATTRIBUTEDEFINITION", null, null, "Synthetic EquipmentAttributeDefinition", "NUMERIC", true, true, null, equipmentType));
        assertThatIllegalArgumentException().isThrownBy(() -> new EquipmentAttributeValue(d("10"), "extra", null, null, NOW, NOW.plusSeconds(60), 1L, equipment, equipmentAttributeDefinition));
        assertThatIllegalArgumentException().isThrownBy(() -> new EquipmentAttributeValue(null, "wrong", null, null, NOW, NOW.plusSeconds(60), null, equipment, equipmentAttributeDefinition));
        assertThatIllegalArgumentException().isThrownBy(() -> new AssetLifecycleEvent("REGISTERED", NOW, "Synthetic reason", null, equipment, null, null, assetStatus));
        assertThatIllegalArgumentException().isThrownBy(() -> new AssetLifecycleEvent("REGISTERED", NOW, "Synthetic reason", 1L, equipment, facility, null, assetStatus));
        assertThatIllegalArgumentException().isThrownBy(() -> new PartyRoleAssignment(DAY, DAY, party, partyRole));
        assertThatIllegalArgumentException().isThrownBy(() -> new MaintenanceWorkOrder("SYNTHETIC_MAINTENANCEWORKORDER", "Synthetic description", NOW, NOW.plusSeconds(60), NOW.minusSeconds(1), "OPEN", null, null, null, equipment));
        assertThatIllegalArgumentException().isThrownBy(() -> new Product("SYNTHETIC_PRODUCT", null, null, "Synthetic Product", d("800"), d("0.01"), d("60"), d("2"), true, true, d("288.15"), d("1.01325")));
        assertThat(Pipeline.CAPACITY_UNIT_CODE).isEqualTo("CUBIC_METRE_PER_HOUR");
        assertThat(pipeline.getLengthKm()).isEqualByComparingTo(d("1.125"));
        assertThat(pipeline.getNominalDiameter()).isEqualTo("DN500");
        assertThat(pipeline.getNominalThickness()).isEqualTo("10 mm");
        assertThat(pipeline.getDesignCapacity()).isEqualByComparingTo(d("100"));
        assertThat(pipeline.getOperatingCapacity()).isEqualByComparingTo(d("90"));


        assertThat(otherPipeline.getNominalThickness()).isNull();


        assertThat(pipelineSegment.getWallThicknessMm()).isEqualByComparingTo(d("10"));
        assertThat(pipelineSupplier.getPipelineSegment()).isSameAs(pipelineSegment);
        assertThat(equipmentAttributeValue.getNumericValue()).isEqualByComparingTo(d("10"));
        assertThat(partyRoleAssignment.getParty()).isSameAs(party);
        party.amend("Corrected name", null, null, null, null, null, partyType);
        assertThat(party.getCode()).isEqualTo("SYNTHETIC_PARTY");
        assertThat(party.getLegalName()).isEqualTo("Corrected name");
        assertThatIllegalArgumentException().isThrownBy(() -> party.changeStatus(null));
        partyAddress.amend("Corrected address", "00123", false, null, null);
        partyContactPoint.amend(" desk ", "synthetic", false);
        assertThat(partyAddress.getParty()).isSameAs(party);
        assertThat(partyAddress.getPostalCode()).isEqualTo("00123");
        assertThat(partyContactPoint.getParty()).isSameAs(party);
        assertThat(partyContactPoint.getContactTypeCode()).isEqualTo("DESK");
        partyRoleAssignment.endOn(DAY.plusDays(2), DAY);
        assertThat(partyRoleAssignment.getValidFrom()).isEqualTo(DAY);
        assertThat(partyRoleAssignment.getPartyRole()).isSameAs(partyRole);
        assertThat(partyRoleAssignment.getValidTo()).isEqualTo(DAY.plusDays(2));
        for (var invalid : java.util.List.of(DAY, DAY.plusDays(2), DAY.plusDays(3))) {
            org.assertj.core.api.Assertions.assertThatIllegalStateException()
                    .isThrownBy(() -> partyRoleAssignment.endOn(invalid, DAY));
        }
        assertThat(topologyRevision.getContentHash()).hasSize(64);
    }
}
