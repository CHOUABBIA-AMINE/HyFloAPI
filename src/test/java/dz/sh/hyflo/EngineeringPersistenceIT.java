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
import jakarta.persistence.Column;
import jakarta.persistence.EntityManager;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.repository.support.Repositories;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.mysql.MySQLContainer;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@Testcontainers
@ActiveProfiles("test")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class EngineeringPersistenceIT {
    private static final LocalDate DAY = LocalDate.of(2026, 11, 28);
    private static final Instant NOW = Instant.parse("2026-11-28T12:00:00Z");
    private static BigDecimal d(String value) { return new BigDecimal(value); }
    private static final Map<Class<?>, String> TABLES = Map.ofEntries(
        Map.entry(Product.class, "T_10_03_09"),
        Map.entry(Alloy.class, "T_10_03_10"),
        Map.entry(PipelineSystemType.class, "T_30_01_01"),
        Map.entry(PipelineType.class, "T_30_01_02"),
        Map.entry(OperationalStatus.class, "T_30_01_03"),
        Map.entry(ConnectionType.class, "T_30_01_04"),
        Map.entry(FlowDirection.class, "T_30_01_05"),
        Map.entry(PipelineSystem.class, "T_30_01_06"),
        Map.entry(Pipeline.class, "T_30_01_07"),
        Map.entry(PipelineSegment.class, "T_30_01_08"),
        Map.entry(Coordinate.class, "T_30_01_09"),
        Map.entry(TopologyNode.class, "T_30_01_10"),
        Map.entry(TopologyConnection.class, "T_30_01_11"),
        Map.entry(PipelineSupplier.class, "T_30_01_12"),
        Map.entry(PipelineSystemFacility.class, "T_30_01_13"),
        Map.entry(TopologyRevision.class, "T_30_01_14"),
        Map.entry(FacilityType.class, "T_30_02_01"),
        Map.entry(EquipmentType.class, "T_30_02_02"),
        Map.entry(AssetStatus.class, "T_30_02_03"),
        Map.entry(Facility.class, "T_30_02_04"),
        Map.entry(Equipment.class, "T_30_02_05"),
        Map.entry(EquipmentModel.class, "T_30_02_06"),
        Map.entry(EquipmentInstallation.class, "T_30_02_07"),
        Map.entry(EquipmentAttributeDefinition.class, "T_30_02_08"),
        Map.entry(EquipmentAttributeValue.class, "T_30_02_09"),
        Map.entry(AssetLifecycleEvent.class, "T_30_02_10"),
        Map.entry(MaintenanceWorkOrder.class, "T_30_02_11"),
        Map.entry(FacilityProduct.class, "T_30_02_12"),
        Map.entry(FacilityParty.class, "T_30_02_13"),
        Map.entry(PartyType.class, "T_30_03_01"),
        Map.entry(PartyStatus.class, "T_30_03_02"),
        Map.entry(PartyRole.class, "T_30_03_03"),
        Map.entry(Party.class, "T_30_03_04"),
        Map.entry(PartyRoleAssignment.class, "T_30_03_05"),
        Map.entry(PartyAddress.class, "T_30_03_06"),
        Map.entry(PartyContactPoint.class, "T_30_03_07")
    );

    @SuppressWarnings("resource")
    @Container
    static final MySQLContainer MYSQL = new MySQLContainer("mysql:8.4")
            .withDatabaseName("hyflo_engineering_test")
            .withUsername("hyflo_test")
            .withPassword("synthetic-db-password");

    @DynamicPropertySource
    static void databaseProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", MYSQL::getJdbcUrl);
        registry.add("spring.datasource.username", MYSQL::getUsername);
        registry.add("spring.datasource.password", MYSQL::getPassword);
    }

    @PersistenceContext
    EntityManager entityManager;

    @Autowired
    ApplicationContext applicationContext;

    @Autowired
    JdbcTemplate jdbc;

    @Autowired
    PlatformTransactionManager transactions;

    @Test
    void mapsEveryEngineeringTableConstraintAndOwnerRepository() {
        var metamodel = entityManager.getMetamodel().getEntities().stream()
                .<Class<?>>map(entity -> entity.getJavaType())
                .filter(type -> type.getPackageName().startsWith("dz.sh.hyflo.modules.engineering.") || type == Product.class || type == Alloy.class)
                .toList();
        assertThat(metamodel).containsExactlyInAnyOrderElementsOf(TABLES.keySet());
        var repositories = new Repositories(applicationContext);
        for (var mapping : TABLES.entrySet()) {
            var model = mapping.getKey();
            var table = mapping.getValue();
            assertThat(model.getAnnotation(Table.class).name()).isEqualTo(table);
            var repository = repositories.getRepositoryInformationFor(model).orElseThrow();
            assertThat(repository.getIdType()).isEqualTo(Long.class);
            assertThat(applicationContext.getBeansOfType(repository.getRepositoryInterface())).hasSize(1);
            assertThat(repository.getRepositoryInterface().getName()).isEqualTo(
                    model.getPackageName().replace(".domain.model", ".infrastructure.persistence.repository")
                            + "." + model.getSimpleName() + "Repository");
            assertThat(repositories.getRepositoryFor(model)).isPresent();
            assertPhysicalMapping(model, table);
        }
    }

    private void assertPhysicalMapping(Class<?> model, String table) {
        var columns = new ArrayList<String>();
        var foreignKeys = new ArrayList<String>();
        for (var field : model.getDeclaredFields()) {
            var column = field.getAnnotation(Column.class);
            if (column != null) {
                columns.add(column.name());
                assertThat(jdbc.queryForObject("SELECT IS_NULLABLE FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND BINARY TABLE_NAME = BINARY ? AND COLUMN_NAME = ?", String.class, table, column.name())).isEqualTo(column.name().equals("F_00") || !column.nullable() ? "NO" : "YES");
            }
            var join = field.getAnnotation(JoinColumn.class);
            if (join != null) {
                columns.add(join.name());
                foreignKeys.add(join.foreignKey().name() + ":" + join.name() + ":"
                        + TABLES.get(field.getType()) + ":F_00:" + (join.nullable() ? "YES" : "NO"));
            }
        }
        assertThat(jdbc.queryForList("""
                SELECT COLUMN_NAME FROM information_schema.COLUMNS
                WHERE TABLE_SCHEMA = DATABASE() AND BINARY TABLE_NAME = BINARY ?
                """, String.class, table)).containsExactlyInAnyOrderElementsOf(columns);
        assertThat(jdbc.queryForList("""
                SELECT CONCAT(K.CONSTRAINT_NAME, ':', K.COLUMN_NAME, ':', K.REFERENCED_TABLE_NAME,
                    ':', K.REFERENCED_COLUMN_NAME, ':', C.IS_NULLABLE)
                FROM information_schema.KEY_COLUMN_USAGE K
                JOIN information_schema.COLUMNS C ON C.TABLE_SCHEMA = K.TABLE_SCHEMA
                    AND BINARY C.TABLE_NAME = BINARY K.TABLE_NAME AND C.COLUMN_NAME = K.COLUMN_NAME
                WHERE K.TABLE_SCHEMA = DATABASE() AND BINARY K.TABLE_NAME = BINARY ?
                    AND K.REFERENCED_TABLE_NAME IS NOT NULL
                """, String.class, table)).containsExactlyInAnyOrderElementsOf(foreignKeys);
        var uniqueKeys = Arrays.stream(model.getAnnotation(Table.class).uniqueConstraints())
                .map(key -> key.name() + ":" + String.join(",", key.columnNames())).toList();
        assertThat(jdbc.queryForList("""
                SELECT CONCAT(INDEX_NAME, ':', GROUP_CONCAT(COLUMN_NAME ORDER BY SEQ_IN_INDEX))
                FROM information_schema.STATISTICS
                WHERE TABLE_SCHEMA = DATABASE() AND BINARY TABLE_NAME = BINARY ?
                    AND NON_UNIQUE = 0 AND INDEX_NAME <> 'PRIMARY'
                GROUP BY INDEX_NAME
                """, String.class, table)).containsExactlyInAnyOrderElementsOf(uniqueKeys);
    }

    @Test
    @Transactional
    void roundTripsSyntheticEngineeringRecords() {
        var product = new Product("SYNTHETIC_PRODUCT", null, null, "Synthetic Product", d("800"), d("0.01"), d("60"), d("0.01"), true, true, d("288.15"), d("1.01325"));
        entityManager.persist(product);
        var alloy = new Alloy("SYNTHETIC_ALLOY", null, null, "Synthetic Alloy", null, null, null, true);
        entityManager.persist(alloy);
        var pipelineSystemType = new PipelineSystemType("SYNTHETIC_PIPELINESYSTEMTYPE", null, null, "Synthetic PipelineSystemType", true);
        entityManager.persist(pipelineSystemType);
        var pipelineType = new PipelineType("SYNTHETIC_PIPELINETYPE", null, null, "Synthetic PipelineType", true);
        entityManager.persist(pipelineType);
        var operationalStatus = new OperationalStatus("SYNTHETIC_OPERATIONALSTATUS", null, null, "Synthetic OperationalStatus", true);
        entityManager.persist(operationalStatus);
        var connectionType = new ConnectionType("SYNTHETIC_CONNECTIONTYPE", null, null, "Synthetic ConnectionType", true);
        entityManager.persist(connectionType);
        var flowDirection = new FlowDirection("SYNTHETIC_FLOWDIRECTION", null, null, "Synthetic FlowDirection", true);
        entityManager.persist(flowDirection);
        var pipelineSystem = new PipelineSystem("SYNTHETIC_PIPELINESYSTEM", null, null, "Synthetic PipelineSystem", DAY, DAY.plusYears(30), 1L, 1L, pipelineSystemType, operationalStatus);
        entityManager.persist(pipelineSystem);
        var pipeline = new Pipeline("SYNTHETIC_PIPELINE", "Synthetic name", "DN500", "10 mm", d("500"), d("10"), d("1000"), d("0.03"), d("80"), d("10"), d("60"), d("20"), d("100"), d("90"), d("288.15"), d("1.01325"), DAY, DAY.plusDays(1), null, null, 1L, null, null, 1L, 1L, null, null, 1L, 2L, pipelineSystem, pipelineType, operationalStatus);
        entityManager.persist(pipeline);
        var pipelineSegment = new PipelineSegment("SYNTHETIC_PIPELINESEGMENT", "Synthetic name", d("500"), d("10"), d("100"), d("0.03"), d("0"), d("100"), null, null, null, null, "FLAT", 1L, 1L, null, null, null, null, pipeline, operationalStatus);
        entityManager.persist(pipelineSegment);
        var coordinate = new Coordinate(1, d("35.2"), d("2.3"), d("100"), d("50"), pipelineSegment);
        entityManager.persist(coordinate);
        var topologyNode = new TopologyNode("SYNTHETIC_TOPOLOGYNODE", "Synthetic name", 1L, 1L, operationalStatus);
        entityManager.persist(topologyNode);
        var secondNode = new TopologyNode("SECOND_NODE", "Second node", 1L, 1L, operationalStatus);
        entityManager.persist(secondNode);
        var topologyConnection = new TopologyConnection("SYNTHETIC_TOPOLOGYCONNECTION", d("100"), 1L, pipelineSystem, topologyNode, secondNode, pipelineSegment, connectionType, flowDirection, operationalStatus);
        entityManager.persist(topologyConnection);
        var partyType = new PartyType("SYNTHETIC_PARTYTYPE", null, null, "Synthetic PartyType", true);
        entityManager.persist(partyType);
        var partyStatus = new PartyStatus("SYNTHETIC_PARTYSTATUS", null, null, "Synthetic PartyStatus", true);
        entityManager.persist(partyStatus);
        var partyRole = new PartyRole("SYNTHETIC_PARTYROLE", null, null, "Synthetic PartyRole", true);
        entityManager.persist(partyRole);
        var party = new Party("SYNTHETIC_PARTY", "Synthetic legalName", null, "SYNTHETIC", null, null, 1L, partyType, partyStatus);
        entityManager.persist(party);
        var manufacturer = new Party("SYNTHETIC_MANUFACTURER", "Synthetic manufacturer", null,
                null, null, null, 1L, partyType, partyStatus);
        entityManager.persist(manufacturer);
        var pipelineSupplier = new PipelineSupplier(DAY, "SEGMENT-CONTRACT", "BATCH-1", party.getId(), pipeline, pipelineSegment);
        entityManager.persist(pipelineSupplier);
        var wholePipelineSupplier = new PipelineSupplier(DAY, "PIPELINE-CONTRACT", "BATCH-2",
                party.getId(), pipeline, null);
        entityManager.persist(wholePipelineSupplier);
        var pipelineSystemFacility = new PipelineSystemFacility(1L, pipelineSystem);
        entityManager.persist(pipelineSystemFacility);
        var topologyRevision = new TopologyRevision(1, "a".repeat(64), NOW, 1L, 1L, 1L, pipelineSystem);
        entityManager.persist(topologyRevision);
        var facilityType = new FacilityType("SYNTHETIC_FACILITYTYPE", null, null, "Synthetic FacilityType", true);
        entityManager.persist(facilityType);
        var equipmentType = new EquipmentType("SYNTHETIC_EQUIPMENTTYPE", null, null, "Synthetic EquipmentType", true);
        entityManager.persist(equipmentType);
        var assetStatus = new AssetStatus("SYNTHETIC_ASSETSTATUS", null, null, "Synthetic AssetStatus", true);
        entityManager.persist(assetStatus);
        var facility = new Facility("SYNTHETIC_FACILITY", "Synthetic name", d("100"), DAY, DAY.plusDays(1), null, null, 1L, 1L, 1L, 1L, facilityType, assetStatus, null);
        entityManager.persist(facility);
        var equipmentModel = new EquipmentModel("SYNTHETIC_EQUIPMENTMODEL", "Synthetic name", "MODEL-1", null, manufacturer.getId(), equipmentType);
        entityManager.persist(equipmentModel);
        var equipment = new Equipment("SYNTHETIC_EQUIPMENT", "Synthetic name", "SERIAL-1", null, "MODEL-1", DAY, null, null, manufacturer.getId(), 1L, equipmentType, equipmentModel, assetStatus);
        entityManager.persist(equipment);
        var unlinkedEquipment = new Equipment("UNLINKED_EQUIPMENT", "Unlinked equipment", null, null,
                "FALLBACK", DAY, null, null, manufacturer.getId(), 1L, equipmentType, null, assetStatus);
        entityManager.persist(unlinkedEquipment);
        var equipmentInstallation = new EquipmentInstallation(DAY.plusDays(1), DAY.plusDays(2), null, 1L, null, null, equipment, facility);
        entityManager.persist(equipmentInstallation);
        var equipmentAttributeDefinition = new EquipmentAttributeDefinition("SYNTHETIC_EQUIPMENTATTRIBUTEDEFINITION", null, null, "Synthetic EquipmentAttributeDefinition", "NUMERIC", true, true, 1L, equipmentType);
        entityManager.persist(equipmentAttributeDefinition);
        var equipmentAttributeValue = new EquipmentAttributeValue(d("10"), null, null, null, NOW, NOW.plusSeconds(60), 1L, equipment, equipmentAttributeDefinition);
        entityManager.persist(equipmentAttributeValue);
        var assetLifecycleEvent = new AssetLifecycleEvent("REGISTERED", NOW, "Synthetic reason", 1L, equipment, null, null, assetStatus);
        entityManager.persist(assetLifecycleEvent);
        var maintenanceWorkOrder = new MaintenanceWorkOrder("SYNTHETIC_MAINTENANCEWORKORDER", "Synthetic description", NOW, NOW.plusSeconds(60), NOW.plusSeconds(120), "OPEN", null, null, null, equipment);
        entityManager.persist(maintenanceWorkOrder);
        var facilityProduct = new FacilityProduct(1L, facility);
        entityManager.persist(facilityProduct);
        var facilityParty = new FacilityParty(1L, 1L, facility);
        entityManager.persist(facilityParty);
        var partyRoleAssignment = new PartyRoleAssignment(DAY, DAY.plusYears(1), party, partyRole);
        entityManager.persist(partyRoleAssignment);
        var partyAddress = new PartyAddress("Synthetic address", null, true, null, null, party);
        entityManager.persist(partyAddress);
        var partyContactPoint = new PartyContactPoint("EMAIL", "synthetic@example.invalid", true, party);
        entityManager.persist(partyContactPoint);
        entityManager.flush();
        var productId = product.getId();
        assertThat(productId).isPositive();
        var alloyId = alloy.getId();
        assertThat(alloyId).isPositive();
        var pipelineSystemTypeId = pipelineSystemType.getId();
        assertThat(pipelineSystemTypeId).isPositive();
        var pipelineTypeId = pipelineType.getId();
        assertThat(pipelineTypeId).isPositive();
        var operationalStatusId = operationalStatus.getId();
        assertThat(operationalStatusId).isPositive();
        var connectionTypeId = connectionType.getId();
        assertThat(connectionTypeId).isPositive();
        var flowDirectionId = flowDirection.getId();
        assertThat(flowDirectionId).isPositive();
        var pipelineSystemId = pipelineSystem.getId();
        assertThat(pipelineSystemId).isPositive();
        var pipelineId = pipeline.getId();
        assertThat(pipelineId).isPositive();
        var pipelineSegmentId = pipelineSegment.getId();
        assertThat(pipelineSegmentId).isPositive();
        var coordinateId = coordinate.getId();
        assertThat(coordinateId).isPositive();
        var topologyNodeId = topologyNode.getId();
        assertThat(topologyNodeId).isPositive();
        var topologyConnectionId = topologyConnection.getId();
        assertThat(topologyConnectionId).isPositive();
        var pipelineSupplierId = pipelineSupplier.getId();
        assertThat(pipelineSupplierId).isPositive();
        var pipelineSystemFacilityId = pipelineSystemFacility.getId();
        assertThat(pipelineSystemFacilityId).isPositive();
        var topologyRevisionId = topologyRevision.getId();
        assertThat(topologyRevisionId).isPositive();
        var facilityTypeId = facilityType.getId();
        assertThat(facilityTypeId).isPositive();
        var equipmentTypeId = equipmentType.getId();
        assertThat(equipmentTypeId).isPositive();
        var assetStatusId = assetStatus.getId();
        assertThat(assetStatusId).isPositive();
        var facilityId = facility.getId();
        assertThat(facilityId).isPositive();
        var equipmentModelId = equipmentModel.getId();
        assertThat(equipmentModelId).isPositive();
        var equipmentId = equipment.getId();
        assertThat(equipmentId).isPositive();
        var equipmentInstallationId = equipmentInstallation.getId();
        assertThat(equipmentInstallationId).isPositive();
        var equipmentAttributeDefinitionId = equipmentAttributeDefinition.getId();
        assertThat(equipmentAttributeDefinitionId).isPositive();
        var equipmentAttributeValueId = equipmentAttributeValue.getId();
        assertThat(equipmentAttributeValueId).isPositive();
        var assetLifecycleEventId = assetLifecycleEvent.getId();
        assertThat(assetLifecycleEventId).isPositive();
        var maintenanceWorkOrderId = maintenanceWorkOrder.getId();
        assertThat(maintenanceWorkOrderId).isPositive();
        var facilityProductId = facilityProduct.getId();
        assertThat(facilityProductId).isPositive();
        var facilityPartyId = facilityParty.getId();
        assertThat(facilityPartyId).isPositive();
        var partyTypeId = partyType.getId();
        assertThat(partyTypeId).isPositive();
        var partyStatusId = partyStatus.getId();
        assertThat(partyStatusId).isPositive();
        var partyRoleId = partyRole.getId();
        assertThat(partyRoleId).isPositive();
        var partyId = party.getId();
        assertThat(partyId).isPositive();
        var partyRoleAssignmentId = partyRoleAssignment.getId();
        assertThat(partyRoleAssignmentId).isPositive();
        var partyAddressId = partyAddress.getId();
        assertThat(partyAddressId).isPositive();
        var partyContactPointId = partyContactPoint.getId();
        assertThat(partyContactPointId).isPositive();
        entityManager.clear();
        assertThat(entityManager.find(Product.class, productId)).isNotNull();
        assertThat(entityManager.find(Alloy.class, alloyId)).isNotNull();
        assertThat(entityManager.find(PipelineSystemType.class, pipelineSystemTypeId)).isNotNull();
        assertThat(entityManager.find(PipelineType.class, pipelineTypeId)).isNotNull();
        assertThat(entityManager.find(OperationalStatus.class, operationalStatusId)).isNotNull();
        assertThat(entityManager.find(ConnectionType.class, connectionTypeId)).isNotNull();
        assertThat(entityManager.find(FlowDirection.class, flowDirectionId)).isNotNull();
        assertThat(entityManager.find(PipelineSystem.class, pipelineSystemId)).isNotNull();
        assertThat(entityManager.find(Pipeline.class, pipelineId)).isNotNull();
        assertThat(entityManager.find(PipelineSegment.class, pipelineSegmentId)).isNotNull();
        assertThat(entityManager.find(Coordinate.class, coordinateId)).isNotNull();
        assertThat(entityManager.find(TopologyNode.class, topologyNodeId)).isNotNull();
        assertThat(entityManager.find(TopologyConnection.class, topologyConnectionId)).isNotNull();
        assertThat(entityManager.find(PipelineSupplier.class, pipelineSupplierId)).isNotNull();
        assertThat(entityManager.find(PipelineSystemFacility.class, pipelineSystemFacilityId)).isNotNull();
        assertThat(entityManager.find(TopologyRevision.class, topologyRevisionId)).isNotNull();
        assertThat(entityManager.find(FacilityType.class, facilityTypeId)).isNotNull();
        assertThat(entityManager.find(EquipmentType.class, equipmentTypeId)).isNotNull();
        assertThat(entityManager.find(AssetStatus.class, assetStatusId)).isNotNull();
        assertThat(entityManager.find(Facility.class, facilityId)).isNotNull();
        assertThat(entityManager.find(EquipmentModel.class, equipmentModelId)).isNotNull();
        assertThat(entityManager.find(Equipment.class, equipmentId)).isNotNull();
        assertThat(entityManager.find(EquipmentInstallation.class, equipmentInstallationId)).isNotNull();
        assertThat(entityManager.find(EquipmentAttributeDefinition.class, equipmentAttributeDefinitionId)).isNotNull();
        assertThat(entityManager.find(EquipmentAttributeValue.class, equipmentAttributeValueId)).isNotNull();
        assertThat(entityManager.find(AssetLifecycleEvent.class, assetLifecycleEventId)).isNotNull();
        assertThat(entityManager.find(MaintenanceWorkOrder.class, maintenanceWorkOrderId)).isNotNull();
        assertThat(entityManager.find(FacilityProduct.class, facilityProductId)).isNotNull();
        assertThat(entityManager.find(FacilityParty.class, facilityPartyId)).isNotNull();
        assertThat(entityManager.find(PartyType.class, partyTypeId)).isNotNull();
        assertThat(entityManager.find(PartyStatus.class, partyStatusId)).isNotNull();
        assertThat(entityManager.find(PartyRole.class, partyRoleId)).isNotNull();
        assertThat(entityManager.find(Party.class, partyId)).isNotNull();
        assertThat(entityManager.find(PartyRoleAssignment.class, partyRoleAssignmentId)).isNotNull();
        assertThat(entityManager.find(PartyAddress.class, partyAddressId)).isNotNull();
        assertThat(entityManager.find(PartyContactPoint.class, partyContactPointId)).isNotNull();
        var savedPipeline = entityManager.find(Pipeline.class, pipelineId);
        assertThat(savedPipeline.getWallThicknessMm()).isEqualByComparingTo(d("10"));
        assertThat(savedPipeline.getConstructionMaterialId()).isEqualTo(1L);
        var segmentSupply = entityManager.find(PipelineSupplier.class, pipelineSupplierId);
        assertThat(segmentSupply.getPipelineSegment().getId()).isEqualTo(pipelineSegmentId);
        assertThat(segmentSupply.getPipelineSegment().getPipeline().getId()).isEqualTo(pipelineId);
        assertThat(segmentSupply.getPipeline().getId()).isEqualTo(pipelineId);
        assertThat(segmentSupply.getPartyId()).isEqualTo(partyId).isNotEqualTo(manufacturer.getId());
        assertThat(segmentSupply.getContractReference()).isEqualTo("SEGMENT-CONTRACT");
        assertThat(segmentSupply.getBatchReference()).isEqualTo("BATCH-1");
        var wholeSupply = entityManager.find(PipelineSupplier.class, wholePipelineSupplier.getId());
        assertThat(wholeSupply.getPipeline().getId()).isEqualTo(pipelineId);
        assertThat(wholeSupply.getPipelineSegment()).isNull();
        assertThat(wholeSupply.getPartyId()).isEqualTo(partyId);
        assertThat(wholeSupply.getContractReference()).isEqualTo("PIPELINE-CONTRACT");
        assertThat(wholeSupply.getBatchReference()).isEqualTo("BATCH-2");

        var linked = entityManager.find(Equipment.class, equipmentId);
        assertThat(linked.getModelNumber()).isEqualTo("MODEL-1");
        assertThat(linked.getManufacturerPartyId()).isEqualTo(manufacturer.getId());
        assertThat(linked.getEquipmentType().getId()).isEqualTo(equipmentTypeId);
        var fallback = entityManager.find(Equipment.class, unlinkedEquipment.getId());
        assertThat(fallback.getEquipmentModel()).isNull();
        assertThat(fallback.getModelNumber()).isEqualTo("FALLBACK");
        assertThat(fallback.getManufacturerPartyId()).isEqualTo(manufacturer.getId());
        assertThat(fallback.getEquipmentType().getId()).isEqualTo(equipmentTypeId);
        assertThat(jdbc.queryForObject("""
                SELECT COUNT(*) FROM T_30_02_05
                WHERE F_00=? AND F_05 IS NULL AND F_09 IS NULL AND F_11=? AND F_12=?
                """, Long.class, equipmentId, equipmentTypeId, equipmentModelId)).isEqualTo(1L);
        assertThat(entityManager.find(TopologyConnection.class, topologyConnectionId).getToTopologyNode().getId()).isEqualTo(secondNode.getId());
        assertThat(entityManager.find(TopologyRevision.class, topologyRevisionId).getContentHash()).isEqualTo("a".repeat(64));
        assertThat(entityManager.find(EquipmentAttributeValue.class, equipmentAttributeValueId).getNumericValue()).isEqualByComparingTo(d("10"));
        assertThat(entityManager.find(EquipmentInstallation.class, equipmentInstallationId).getEquipment().getId()).isEqualTo(equipmentId);
        assertThat(entityManager.find(AssetLifecycleEvent.class, assetLifecycleEventId).getActorId()).isEqualTo(1L);
        assertThat(entityManager.find(PartyRoleAssignment.class, partyRoleAssignmentId).getParty().getId()).isEqualTo(partyId);
    }

    @Test
    void rejectsDuplicateCodeAndDanglingSegmentReference() {
        var tx = new TransactionTemplate(transactions);
        assertThatThrownBy(() -> tx.executeWithoutResult(status -> {
            jdbc.update("INSERT INTO T_30_01_01 (F_01,F_04,F_05) VALUES (?,?,?)", "DUPLICATE", "First", true);
            jdbc.update("INSERT INTO T_30_01_01 (F_01,F_04,F_05) VALUES (?,?,?)", "DUPLICATE", "Second", true);
        })).isInstanceOf(DataIntegrityViolationException.class);
        assertThatThrownBy(() -> tx.executeWithoutResult(status ->
            jdbc.update("INSERT INTO T_30_01_09 (F_01,F_02,F_03,F_06) VALUES (?,?,?,?)", 1, d("35"), d("2"), Long.MAX_VALUE)
        )).isInstanceOf(DataIntegrityViolationException.class);
    }
}
