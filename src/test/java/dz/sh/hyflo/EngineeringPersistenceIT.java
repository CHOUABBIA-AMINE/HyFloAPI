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
import dz.sh.hyflo.modules.engineering.topology.domain.model.TopologyReachPlacement;
import dz.sh.hyflo.modules.engineering.topology.domain.model.PipelineSupplier;
import dz.sh.hyflo.modules.engineering.topology.domain.model.PipelineSystemFacility;
import dz.sh.hyflo.modules.engineering.topology.domain.model.TopologyRevision;
import dz.sh.hyflo.modules.engineering.assets.domain.model.GraphicalSymbol;
import dz.sh.hyflo.modules.engineering.assets.application.service.SvgSymbolValidator;
import dz.sh.hyflo.modules.engineering.assets.domain.model.FacilityType;
import dz.sh.hyflo.modules.engineering.assets.domain.model.FacilityCategory;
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
import dz.sh.hyflo.modules.engineering.assets.domain.model.FacilityConnection;
import dz.sh.hyflo.modules.engineering.assets.domain.model.EquipmentPort;
import dz.sh.hyflo.modules.engineering.assets.domain.model.FacilityPhysicalConfiguration;
import dz.sh.hyflo.modules.engineering.assets.domain.model.FacilityPhysicalConfigurationRevision;
import dz.sh.hyflo.modules.engineering.assets.domain.model.FacilityConfigurationMember;
import dz.sh.hyflo.modules.engineering.assets.domain.model.FacilityHydraulicConnection;
import dz.sh.hyflo.modules.engineering.assets.domain.model.FacilityMechanicalCoupling;
import dz.sh.hyflo.modules.engineering.party.domain.model.PartyType;
import dz.sh.hyflo.modules.engineering.party.domain.model.PartyStatus;
import dz.sh.hyflo.modules.engineering.party.domain.model.PartyRole;
import dz.sh.hyflo.modules.engineering.party.domain.model.Party;
import dz.sh.hyflo.modules.engineering.party.domain.model.PartyRoleAssignment;
import dz.sh.hyflo.modules.engineering.party.domain.model.PartyAddress;
import dz.sh.hyflo.modules.engineering.party.domain.model.PartyContactPoint;
import dz.sh.hyflo.modules.foundation.organization.domain.model.OrganizationUnit;
import dz.sh.hyflo.modules.foundation.organization.domain.model.OrganizationUnitStatus;
import dz.sh.hyflo.modules.foundation.organization.domain.model.OrganizationUnitType;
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
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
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
        Map.entry(TopologyReachPlacement.class, "T_30_01_15"),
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
        Map.entry(FacilityCategory.class, "T_30_02_14"),
        Map.entry(GraphicalSymbol.class, "T_30_02_15"),
        Map.entry(FacilityConnection.class, "T_30_02_16"),
        Map.entry(EquipmentPort.class, "T_30_02_17"),
        Map.entry(FacilityPhysicalConfiguration.class, "T_30_02_18"),
        Map.entry(FacilityPhysicalConfigurationRevision.class, "T_30_02_19"),
        Map.entry(FacilityConfigurationMember.class, "T_30_02_20"),
        Map.entry(FacilityHydraulicConnection.class, "T_30_02_21"),
        Map.entry(FacilityMechanicalCoupling.class, "T_30_02_22"),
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
            // Revision children are persisted through their owning revision, not independent repositories.
            if (model == FacilityConfigurationMember.class || model == FacilityHydraulicConnection.class
                    || model == FacilityMechanicalCoupling.class) {
                assertThat(repositories.getRepositoryFor(model)).isEmpty();
                assertPhysicalMapping(model, table);
                continue;
            }
            var repository = repositories.getRepositoryInformationFor(model).orElseThrow();
            assertThat(repository.getIdType()).isEqualTo(Long.class);
            assertThat(applicationContext.getBeansOfType(repository.getRepositoryInterface())).hasSize(1);
            assertThat(repository.getRepositoryInterface().getName()).isEqualTo(
                    model.getPackageName().replace(".domain.model", ".infrastructure.persistence.repository")
                            + "." + model.getSimpleName() + "Repository");
            assertThat(repositories.getRepositoryFor(model)).isPresent();
            assertPhysicalMapping(model, table);
        }
        assertTerminalColumn(jdbc);
        assertThat(jdbc.queryForList("""
                SELECT COLUMN_NAME FROM information_schema.COLUMNS
                WHERE TABLE_SCHEMA = DATABASE() AND BINARY TABLE_NAME = BINARY 'T_30_02_05'
                """, String.class)).containsExactlyInAnyOrder(
                "F_00", "F_01", "F_02", "F_03", "F_04", "F_05", "F_06", "F_07", "F_08", "F_09", "F_10", "A_01");
        assertThat(jdbc.queryForObject("""
                SELECT IS_NULLABLE FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE()
                AND TABLE_NAME = 'T_30_02_05' AND COLUMN_NAME = 'A_01' AND DATA_TYPE = 'bigint'
                """, String.class)).isEqualTo("NO");
        for (var table : java.util.List.of("T_30_02_07", "T_30_02_09")) {
            assertThat(jdbc.queryForList("""
                    SELECT COLUMN_NAME FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE()
                    AND TABLE_NAME = ?
                    """, String.class, table)).containsExactlyInAnyOrderElementsOf(
                    java.util.stream.IntStream.rangeClosed(0, table.endsWith("07") ? 8 : 9)
                            .mapToObj(i -> "F_%02d".formatted(i)).toList());
        }
        assertThat(jdbc.queryForObject("""
                SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE()
                AND TABLE_NAME='T_30_02_09' AND COLUMN_NAME IN ('F_05','F_06') AND DATETIME_PRECISION >= 6
                """, Integer.class)).isEqualTo(2);
        assertThat(jdbc.queryForList("""
                SELECT CONCAT(R.CONSTRAINT_NAME, ':', K.COLUMN_NAME, ':', K.REFERENCED_TABLE_NAME,
                    ':', K.REFERENCED_COLUMN_NAME, ':', C.IS_NULLABLE)
                FROM information_schema.REFERENTIAL_CONSTRAINTS R
                JOIN information_schema.KEY_COLUMN_USAGE K ON K.CONSTRAINT_SCHEMA = R.CONSTRAINT_SCHEMA
                    AND K.TABLE_NAME = R.TABLE_NAME AND K.CONSTRAINT_NAME = R.CONSTRAINT_NAME
                JOIN information_schema.COLUMNS C ON C.TABLE_SCHEMA = K.TABLE_SCHEMA
                    AND C.TABLE_NAME = K.TABLE_NAME AND C.COLUMN_NAME = K.COLUMN_NAME
                WHERE R.CONSTRAINT_SCHEMA = DATABASE() AND BINARY R.TABLE_NAME = BINARY 'T_30_02_05'
                    AND R.DELETE_RULE IN ('RESTRICT', 'NO ACTION') AND R.UPDATE_RULE IN ('RESTRICT', 'NO ACTION')
                """, String.class)).containsExactlyInAnyOrder(
                "T_30_02_05_FK_01:F_09:T_30_02_06:F_00:NO", "T_30_02_05_FK_02:F_10:T_30_02_03:F_00:NO");
        assertThat(jdbc.queryForList("""
                SELECT COLUMN_NAME FROM information_schema.COLUMNS
                WHERE TABLE_SCHEMA = DATABASE() AND BINARY TABLE_NAME = BINARY 'T_30_01_07'
                """, String.class)).containsExactlyInAnyOrderElementsOf(
                java.util.stream.IntStream.rangeClosed(0, 23).mapToObj(i -> "F_%02d".formatted(i)).toList());
        assertThat(jdbc.queryForObject("""
                SELECT CONCAT(COLUMN_TYPE, ':', IS_NULLABLE)
                FROM information_schema.COLUMNS
                WHERE TABLE_SCHEMA = DATABASE() AND BINARY TABLE_NAME = BINARY 'T_30_01_07'
                    AND COLUMN_NAME = 'F_17'
                """, String.class)).isEqualTo("varchar(160):YES");
        assertThat(jdbc.queryForList("""
                SELECT CONCAT(CONSTRAINT_NAME, ':', COLUMN_NAME, ':', REFERENCED_TABLE_NAME,
                    ':', REFERENCED_COLUMN_NAME)
                FROM information_schema.KEY_COLUMN_USAGE
                WHERE TABLE_SCHEMA = DATABASE() AND BINARY TABLE_NAME = BINARY 'T_30_01_07'
                    AND REFERENCED_TABLE_NAME IS NOT NULL
                """, String.class)).containsExactlyInAnyOrder(
                "T_30_01_07_FK_01:F_21:T_30_01_06:F_00",
                "T_30_01_07_FK_02:F_22:T_30_01_02:F_00",
                "T_30_01_07_FK_03:F_23:T_30_01_03:F_00");
        assertThat(jdbc.queryForList("""
                SELECT COLUMN_NAME FROM information_schema.COLUMNS
                WHERE TABLE_SCHEMA = DATABASE() AND BINARY TABLE_NAME = BINARY 'T_30_01_08'
                """, String.class)).containsExactlyInAnyOrderElementsOf(
                java.util.stream.IntStream.rangeClosed(0, 21).mapToObj(i -> "F_%02d".formatted(i)).toList());
        assertThat(jdbc.queryForList("""
                SELECT CONCAT(TABLE_NAME, ':', COLUMN_NAME, ':', COLUMN_TYPE, ':', IS_NULLABLE)
                FROM information_schema.COLUMNS
                WHERE TABLE_SCHEMA = DATABASE() AND (
                    (BINARY TABLE_NAME = BINARY 'T_30_01_07' AND COLUMN_NAME = 'F_06')
                    OR (BINARY TABLE_NAME = BINARY 'T_30_01_08' AND COLUMN_NAME IN ('F_05', 'F_07', 'F_08', 'F_14'))
                    OR (BINARY TABLE_NAME = BINARY 'T_30_01_09' AND COLUMN_NAME = 'F_05'))
                """, String.class)).containsExactlyInAnyOrder(
                "T_30_01_07:F_06:varchar(160):YES",
                "T_30_01_08:F_05:decimal(19,6):NO", "T_30_01_08:F_07:decimal(19,6):NO",
                "T_30_01_08:F_08:decimal(19,6):NO", "T_30_01_08:F_14:bigint:YES",
                "T_30_01_09:F_05:decimal(19,6):YES");
        assertThat(jdbc.queryForList("""
                SELECT CONCAT(TABLE_NAME, ':', COUNT(*))
                FROM information_schema.COLUMNS
                WHERE TABLE_SCHEMA = DATABASE()
                    AND TABLE_NAME IN ('T_30_01_10', 'T_30_01_11', 'T_30_02_04')
                GROUP BY TABLE_NAME
                """, String.class)).containsExactlyInAnyOrder("T_30_01_10:4", "T_30_01_11:8", "T_30_02_04:16");
        assertThat(jdbc.queryForList("""
                SELECT COLUMN_NAME FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE()
                AND TABLE_NAME = 'T_30_02_04' AND COLUMN_NAME LIKE 'F_%'
                """, String.class)).containsExactlyInAnyOrderElementsOf(java.util.stream.IntStream.rangeClosed(0, 14)
                        .mapToObj(i -> "F_%02d".formatted(i)).toList());
        assertThat(jdbc.queryForObject("""
                SELECT IS_NULLABLE FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE()
                AND TABLE_NAME = 'T_30_02_04' AND COLUMN_NAME = 'A_01' AND DATA_TYPE = 'bigint'
                """, String.class)).isEqualTo("NO");
        assertThat(jdbc.queryForList("""
                SELECT COLUMN_NAME FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE()
                AND TABLE_NAME = 'T_30_01_06' AND COLUMN_NAME LIKE 'F_%'
                """, String.class)).containsExactlyInAnyOrderElementsOf(java.util.stream.IntStream.rangeClosed(0, 10)
                        .mapToObj(i -> "F_%02d".formatted(i)).toList());
        assertThat(jdbc.queryForObject("""
                SELECT IS_NULLABLE FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE()
                AND TABLE_NAME = 'T_30_01_06' AND COLUMN_NAME = 'A_01' AND DATA_TYPE = 'bigint'
                """, String.class)).isEqualTo("NO");
        assertThat(jdbc.queryForList("""
                SELECT CONCAT(CONSTRAINT_NAME, ':', COLUMN_NAME, ':', REFERENCED_TABLE_NAME,
                    ':', REFERENCED_COLUMN_NAME)
                FROM information_schema.KEY_COLUMN_USAGE
                WHERE TABLE_SCHEMA = DATABASE() AND BINARY TABLE_NAME = BINARY 'T_30_01_11'
                    AND REFERENCED_TABLE_NAME IS NOT NULL
                """, String.class)).containsExactlyInAnyOrder(
                "T_30_01_11_FK_01:F_02:T_30_01_06:F_00", "T_30_01_11_FK_02:F_03:T_30_01_10:F_00",
                "T_30_01_11_FK_03:F_04:T_30_01_10:F_00", "T_30_01_11_FK_04:F_05:T_30_01_08:F_00",
                "T_30_01_11_FK_05:F_06:T_30_01_04:F_00", "T_30_01_11_FK_06:F_07:T_30_01_05:F_00");
        assertThat(jdbc.queryForObject("""
                SELECT GROUP_CONCAT(COLUMN_NAME ORDER BY SEQ_IN_INDEX)
                FROM information_schema.STATISTICS
                WHERE TABLE_SCHEMA = DATABASE() AND BINARY TABLE_NAME = BINARY 'T_30_01_11'
                    AND INDEX_NAME = 'T_30_01_11_UK_01' AND NON_UNIQUE = 0
                """, String.class)).isEqualTo("F_02,F_01");
        assertThat(Arrays.stream(PipelineSegment.class.getDeclaredFields())
                .filter(field -> field.getName().equals("outsideDiameterMm") || field.getName().equals("wallThicknessMm"))
                .map(field -> field.getName() + ":" + field.getAnnotation(Column.class).name()))
                .containsExactlyInAnyOrder("outsideDiameterMm:F_03", "wallThicknessMm:F_04");
    }

    @Test
    void mapsPhysicalConfigurationVersionAndRestrictiveConstraints() {
        assertThat(jdbc.queryForObject("""
                SELECT IS_NULLABLE FROM information_schema.COLUMNS
                WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'T_30_02_18'
                    AND COLUMN_NAME = 'A_01' AND DATA_TYPE = 'bigint'
                """, String.class)).isEqualTo("NO");
        assertThat(jdbc.queryForList("""
                SELECT CONSTRAINT_NAME FROM information_schema.TABLE_CONSTRAINTS
                WHERE CONSTRAINT_SCHEMA = DATABASE() AND CONSTRAINT_TYPE = 'CHECK'
                    AND TABLE_NAME IN ('T_30_02_17','T_30_02_18','T_30_02_19','T_30_02_21','T_30_02_22')
                """, String.class)).containsExactlyInAnyOrder(
                "T_30_02_17_CK_01", "T_30_02_18_CK_01", "T_30_02_19_CK_01",
                "T_30_02_21_CK_01", "T_30_02_22_CK_01");
        var deleteRules = jdbc.queryForList("""
                SELECT DELETE_RULE FROM information_schema.REFERENTIAL_CONSTRAINTS
                WHERE CONSTRAINT_SCHEMA = DATABASE()
                    AND TABLE_NAME IN ('T_30_02_17','T_30_02_18','T_30_02_19',
                        'T_30_02_20','T_30_02_21','T_30_02_22')
                """, String.class);
        assertThat(deleteRules).hasSize(11).allMatch(rule -> rule.equals("RESTRICT") || rule.equals("NO ACTION"));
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

    private static void assertTerminalColumn(JdbcTemplate database) {
        assertThat(database.queryForObject("""
                SELECT IS_NULLABLE FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE()
                AND BINARY TABLE_NAME = BINARY 'T_30_02_01' AND COLUMN_NAME = 'F_09'
                """, String.class)).isEqualTo("NO");
        assertThat(database.queryForObject("""
                SELECT COLUMN_DEFAULT FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE()
                AND BINARY TABLE_NAME = BINARY 'T_30_02_01' AND COLUMN_NAME = 'F_09'
                """, String.class)).isIn("0", "b'0'", "false");
        assertThat(database.queryForList("""
                SELECT CONCAT(CONSTRAINT_NAME, ':', COLUMN_NAME, ':', REFERENCED_TABLE_NAME, ':', REFERENCED_COLUMN_NAME)
                FROM information_schema.KEY_COLUMN_USAGE WHERE TABLE_SCHEMA = DATABASE()
                AND BINARY TABLE_NAME = BINARY 'T_30_02_01' AND REFERENCED_TABLE_NAME IS NOT NULL
                """, String.class)).containsExactlyInAnyOrder("T_30_02_01_FK_01:F_08:T_30_02_14:F_00", "T_30_02_01_FK_02:F_10:T_30_02_15:F_00");
        assertThat(database.queryForObject("SELECT IS_NULLABLE FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND BINARY TABLE_NAME=BINARY 'T_30_02_01' AND COLUMN_NAME='F_10'", String.class)).isEqualTo("YES");
        assertThat(database.queryForObject("SELECT DATA_TYPE FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND BINARY TABLE_NAME=BINARY 'T_30_02_15' AND COLUMN_NAME='F_05'", String.class)).isEqualTo("text");
        assertThat(database.queryForObject("SELECT DELETE_RULE FROM information_schema.REFERENTIAL_CONSTRAINTS WHERE CONSTRAINT_SCHEMA=DATABASE() AND CONSTRAINT_NAME='T_30_02_01_FK_02'", String.class)).isIn("RESTRICT", "NO ACTION");
        assertThat(database.queryForObject("""
                SELECT IS_NULLABLE FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE()
                AND BINARY TABLE_NAME = BINARY 'T_30_02_01' AND COLUMN_NAME = 'A_01'
                """, String.class)).isEqualTo("NO");
    }

    private static org.hibernate.SessionFactory facilityTypeSchema(MySQLContainer mysql, String mode) {
        return new org.hibernate.cfg.Configuration()
                .addAnnotatedClass(FacilityCategory.class)
                .addAnnotatedClass(GraphicalSymbol.class)
                .addAnnotatedClass(FacilityType.class)
                .setProperty("hibernate.connection.url", mysql.getJdbcUrl())
                .setProperty("hibernate.connection.username", mysql.getUsername())
                .setProperty("hibernate.connection.password", mysql.getPassword())
                .setProperty("hibernate.connection.driver_class", "com.mysql.cj.jdbc.Driver")
                .setProperty("hibernate.physical_naming_strategy", "org.hibernate.boot.model.naming.PhysicalNamingStrategyStandardImpl")
                .setProperty("hibernate.hbm2ddl.auto", mode)
                .setProperty("hibernate.hbm2ddl.halt_on_error", "true")
                .buildSessionFactory();
    }

    private static void verifyAdditiveFacilityTypeUpdate() {
        try (var isolated = new MySQLContainer("mysql:8.4")
                .withDatabaseName("hyflo_facility_update_test")
                .withUsername("hyflo_test").withPassword("synthetic-db-password")) {
            isolated.start();
            var dataSource = new org.springframework.jdbc.datasource.DriverManagerDataSource(
                    isolated.getJdbcUrl(), isolated.getUsername(), isolated.getPassword());
            var database = new JdbcTemplate(dataSource);
            // The container starts empty. Hibernate's create-only action avoids attempting
            // to drop nonexistent FK/table objects while retaining halt_on_error=true.
            try (var ignored = facilityTypeSchema(isolated, "create-only")) {
                // Construct the exact pre-R05.01 table shape in this independent schema only.
            }
            database.execute("ALTER TABLE T_30_02_01 DROP FOREIGN KEY T_30_02_01_FK_02");
            database.execute("ALTER TABLE T_30_02_01 DROP COLUMN F_10");
            database.execute("DROP TABLE T_30_02_15");
            database.execute("ALTER TABLE T_30_02_01 DROP COLUMN F_09");
            assertThat(database.queryForList("""
                    SELECT COLUMN_NAME FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE()
                    AND BINARY TABLE_NAME = BINARY 'T_30_02_01'
                    """, String.class)).containsExactlyInAnyOrder(
                    "F_00", "F_01", "F_02", "F_03", "F_04", "F_05", "F_06", "F_07", "F_08", "A_01");
            database.update("INSERT INTO T_30_02_14 (F_00,F_01,F_04,F_05) VALUES (11,'TRANSPORT','Transport',TRUE)");
            database.update("""
                    INSERT INTO T_30_02_01 (F_00,F_01,F_04,F_05,F_06,F_07,F_08,A_01)
                    VALUES (21,'PRECHANGE','Pre-change',TRUE,TRUE,'compressor',11,3)
                    """);
            try (var updated = facilityTypeSchema(isolated, "update");
                    var session = updated.openSession()) {
                assertTerminalColumn(database);
                var old = session.find(FacilityType.class, 21L);
                assertThat(old.isTerminal()).isFalse();
                assertThat(old.getGraphicalSymbol()).isNull();
                assertThat(old.isStation()).isTrue();
                assertThat(old.getMarkerKind()).isEqualTo("compressor");
                assertThat(old.getVersion()).isEqualTo(3L);
                assertThat(old.getFacilityCategory().getId()).isEqualTo(11L);
                // Legacy seed INSERT still omits F_06 and F_09 and must default both to false.
                database.update("INSERT INTO T_30_02_01 (F_00,F_01,F_04,F_05,A_01) VALUES (22,'LEGACY_SEED','Legacy seed',TRUE,0)");
                assertThat(database.queryForObject("SELECT F_09+0 FROM T_30_02_01 WHERE F_00=22", Integer.class)).isZero();
                assertThat(database.queryForObject("SELECT F_06+0 FROM T_30_02_01 WHERE F_00=22", Integer.class)).isZero();
                assertThatThrownBy(() -> database.update("UPDATE T_30_02_01 SET F_09=NULL WHERE F_00=21"))
                        .isInstanceOf(DataIntegrityViolationException.class);
                assertThatThrownBy(() -> database.update("UPDATE T_30_02_01 SET F_08=9999 WHERE F_00=21"))
                        .isInstanceOf(DataIntegrityViolationException.class);
                var tx = session.beginTransaction();
                old.classify(old.getFacilityCategory(), true, true, "compressor");
                tx.commit();
            }
            // Recreate the immediate pre-P1-04E.02 shape with a recorded terminal.
            database.execute("ALTER TABLE T_30_02_01 DROP FOREIGN KEY T_30_02_01_FK_02");
            database.execute("ALTER TABLE T_30_02_01 DROP COLUMN F_10");
            database.execute("DROP TABLE T_30_02_15");
            try (var updated = facilityTypeSchema(isolated, "update")) {
                assertTerminalColumn(database);
                assertThat(database.queryForObject("SELECT COUNT(*) FROM T_30_02_01 WHERE F_10 IS NULL", Long.class)).isEqualTo(2L);
                assertThatThrownBy(() -> database.update("UPDATE T_30_02_01 SET F_10=9999 WHERE F_00=21"))
                        .isInstanceOf(DataIntegrityViolationException.class);
                database.update("INSERT INTO T_30_02_15 (F_00,F_01,F_04,F_05,F_06,A_01) VALUES (31,'SYNTHETIC','Symbol','<svg/>',TRUE,0)");
                assertThatThrownBy(() -> database.update("INSERT INTO T_30_02_15 (F_01,F_04,F_05,F_06,A_01) VALUES ('SYNTHETIC','Duplicate','<svg/>',TRUE,0)"))
                        .isInstanceOf(DataIntegrityViolationException.class);
                database.update("UPDATE T_30_02_01 SET F_10=31 WHERE F_00=21");
                assertThatThrownBy(() -> database.update("DELETE FROM T_30_02_15 WHERE F_00=31"))
                        .isInstanceOf(DataIntegrityViolationException.class);
                database.update("UPDATE T_30_02_01 SET F_10=NULL WHERE F_00=21");
            }
            try (var verified = facilityTypeSchema(isolated, "validate");
                    var session = verified.openSession()) {
                assertThat(session.find(FacilityType.class, 21L).isTerminal()).isTrue();
                assertThat(session.find(FacilityType.class, 21L).getFacilityCategory().getId()).isEqualTo(11L);
                assertThat(session.find(FacilityType.class, 22L).isTerminal()).isFalse();
            }
        }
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
        var pipelineSystem = new PipelineSystem("OZ1/OZ2", null, null, "Synthetic PipelineSystem", DAY, DAY.plusYears(30), product.getId(), 1L, pipelineSystemType, operationalStatus);
        entityManager.persist(pipelineSystem);
        var pipeline = new Pipeline("OZ1/OZ2", "Synthetic name", "DN500", "10 mm", d("1.125"), "Typical coated steel", d("80"), d("10"), d("60"), d("20"), d("100"), d("90"), DAY, DAY.plusDays(1), null, null, "Carbon steel", 1L, 1L, 2L, pipelineSystem, pipelineType, operationalStatus);
        entityManager.persist(pipeline);
        var pipelineSegment = new PipelineSegment("S01-OZ1/OZ2", "Synthetic name", d("500"), d("10"), d("0.1"), d("0.03"), d("0"), d("0.1"), null, null, null, null, "FLAT", null, 1L, null, null, null, null, pipeline, operationalStatus);
        entityManager.persist(pipelineSegment);
        var coordinate = new Coordinate(1, d("35.2"), d("2.3"), d("100"), d("0.05"), pipelineSegment);
        entityManager.persist(coordinate);
        var coordinateWithoutChainage = persist(new Coordinate(2, d("35.2"), d("2.3"),
                d("100"), null, pipelineSegment));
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
        assertThat(facilityType.isTerminal()).isFalse();
        var category = persist(new FacilityCategory("SYNTHETIC_CATEGORY", null, null, "Synthetic category"));
        String svg = SvgSymbolValidator.canonicalize("<svg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 64 64'><circle r='4'/></svg>");
        var symbol = persist(new GraphicalSymbol("SYNTHETIC_SYMBOL", "رمز", "Symbole", "Symbol", svg));
        facilityType.assignGraphicalSymbol(symbol);
        facilityType.classify(category, false, true, "other");
        entityManager.persist(facilityType);
        var defaultType = persist(new FacilityType("SYNTHETIC_DEFAULT_TYPE", null, null, "Default facility type", true));
        long defaultTypeId = defaultType.getId();
        var equipmentType = new EquipmentType("SYNTHETIC_EQUIPMENTTYPE", null, null, "Synthetic EquipmentType", true);
        entityManager.persist(equipmentType);
        var assetStatus = new AssetStatus("SYNTHETIC_ASSETSTATUS", null, null, "Synthetic AssetStatus", true);
        entityManager.persist(assetStatus);
        var facility = new Facility("SP1-OZ1/OZ2", "Synthetic name", d("100"), DAY, DAY.plusDays(1), null, null, 1L, 1L, 2L, 1L, facilityType, assetStatus, null);
        entityManager.persist(facility);
        var topologyNode = persist(new TopologyNode("SYNTHETIC_TOPOLOGYNODE", "Synthetic name", facility.getId()));
        var secondNode = persist(new TopologyNode("SECOND_NODE", "Second node", null));
        var topologyConnection = persist(new TopologyConnection("SYNTHETIC_TOPOLOGYCONNECTION", pipelineSystem,
                topologyNode, secondNode, pipelineSegment, connectionType, flowDirection));
        var logicalConnection = persist(new TopologyConnection("LOGICAL_EDGE", pipelineSystem,
                secondNode, topologyNode, null, connectionType, flowDirection));
        var equipmentModel = new EquipmentModel("12/16LPLD19", "Synthetic name", "MODEL-1", null, manufacturer.getId(), equipmentType);
        entityManager.persist(equipmentModel);
        var equipment = new Equipment("SYNTHETIC_EQUIPMENT", "Synthetic name", "SERIAL-1", null, DAY, null, null, 1L, equipmentModel, assetStatus);
        entityManager.persist(equipment);
        var secondEquipment = new Equipment("SECOND_EQUIPMENT", "Second instance", "SERIAL-2", "BATCH-2",
                DAY.plusDays(1), null, null, 1L, equipmentModel, assetStatus);
        entityManager.persist(secondEquipment);
        var equipmentInstallation = new EquipmentInstallation(DAY.plusDays(1), DAY.plusDays(2), null, 1L, null, null, equipment, facility);
        entityManager.persist(equipmentInstallation);
        var equipmentAttributeDefinition = new EquipmentAttributeDefinition("SYNTHETIC_EQUIPMENTATTRIBUTEDEFINITION", null, null, "Synthetic EquipmentAttributeDefinition", "NUMERIC", true, true, 1L, equipmentType);
        entityManager.persist(equipmentAttributeDefinition);
        var equipmentAttributeValue = new EquipmentAttributeValue(d("10"), null, null, null, NOW.plusNanos(123456000), NOW.plusSeconds(60), 1L, equipment, equipmentAttributeDefinition);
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
        var partyAddress = new PartyAddress("Synthetic address", "01000", true, null, null, party);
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
        assertThat(entityManager.find(PipelineSystem.class, pipelineSystemId).getCode()).isEqualTo("OZ1/OZ2");
        var managedSystem = entityManager.find(PipelineSystem.class, pipelineSystemId);
        assertThat(managedSystem.getVersion()).isZero();
        managedSystem.assignProduct(null);
        entityManager.flush();
        entityManager.refresh(managedSystem);
        assertThat(managedSystem.getVersion()).isOne();
        assertThat(managedSystem.getProductId()).isNull();
        managedSystem.assignProduct(product.getId());
        entityManager.flush();
        assertThat(managedSystem.getVersion()).isEqualTo(2);

        assertThat(entityManager.find(Pipeline.class, pipelineId)).isNotNull();
        assertThat(entityManager.find(PipelineSegment.class, pipelineSegmentId)).isNotNull();
        var savedCoordinate = entityManager.find(Coordinate.class, coordinateId);
        assertThat(savedCoordinate.getChainageKm()).isEqualByComparingTo(d("0.05"));
        assertThat(savedCoordinate.getElevationM()).isEqualByComparingTo(d("100"));
        assertThat(entityManager.find(Coordinate.class, coordinateWithoutChainage.getId()).getChainageKm()).isNull();
        assertThat(entityManager.find(TopologyNode.class, topologyNodeId)).isNotNull();
        assertThat(entityManager.find(TopologyConnection.class, topologyConnectionId)).isNotNull();
        assertThat(entityManager.find(PipelineSupplier.class, pipelineSupplierId)).isNotNull();
        assertThat(entityManager.find(PipelineSystemFacility.class, pipelineSystemFacilityId)).isNotNull();
        assertThat(entityManager.find(TopologyRevision.class, topologyRevisionId)).isNotNull();
        var reloadedType = entityManager.find(FacilityType.class, facilityTypeId);
        assertThat(reloadedType.isTerminal()).isTrue();
        assertThat(reloadedType.getGraphicalSymbol().getId()).isEqualTo(symbol.getId());
        var reloadedSymbol = entityManager.find(GraphicalSymbol.class, symbol.getId());
        assertThat(reloadedSymbol.getNameAr()).isEqualTo("رمز");
        assertThat(reloadedSymbol.getSvgContent()).isEqualTo(svg);
        assertThat(reloadedSymbol.getVersion()).isZero();
        reloadedSymbol.amend("رمز", "Symbole modifié", "Symbol", svg);
        entityManager.flush();
        assertThat(reloadedSymbol.getVersion()).isOne();
        assertThat(entityManager.find(FacilityType.class, defaultTypeId).getGraphicalSymbol()).isNull();
        assertThat(reloadedType.getFacilityCategory().getId()).isEqualTo(category.getId());
        assertThat(entityManager.find(FacilityType.class, defaultTypeId).isTerminal()).isFalse();
        // A separate disposable MySQL database exercises the actual Hibernate additive update,
        // without altering the schema underneath this Spring/JPA transaction.
        verifyAdditiveFacilityTypeUpdate();
        assertThat(entityManager.find(EquipmentType.class, equipmentTypeId)).isNotNull();
        assertThat(entityManager.find(AssetStatus.class, assetStatusId)).isNotNull();
        assertThat(entityManager.find(Facility.class, facilityId)).isNotNull();
        assertThat(entityManager.find(EquipmentModel.class, equipmentModelId).getCode()).isEqualTo("12/16LPLD19");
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
        var savedPartyAddress = entityManager.find(PartyAddress.class, partyAddressId);
        assertThat(savedPartyAddress.getPostalCode()).isEqualTo("01000");
        assertThat(savedPartyAddress.getParty().getId()).isEqualTo(partyId);
        assertThat(entityManager.find(PartyContactPoint.class, partyContactPointId)).isNotNull();
        var savedPipeline = entityManager.find(Pipeline.class, pipelineId);
        assertThat(savedPipeline.getCode()).isEqualTo("OZ1/OZ2");
        assertThat(savedPipeline.getPipelineSystem().getId()).isEqualTo(pipelineSystemId);
        assertThat(savedPipeline.getLengthKm()).isEqualByComparingTo(d("1.125"));
        assertThat(savedPipeline.getPipelineSystem().getProductId()).isEqualTo(productId);
        assertThat(savedPipeline.getNominalDiameter()).isEqualTo("DN500");
        assertThat(savedPipeline.getNominalThickness()).isEqualTo("10 mm");
        assertThat(savedPipeline.getNominalRoughness()).isEqualTo("Typical coated steel");
        assertThat(savedPipeline.getDesignCapacity()).isEqualByComparingTo(d("100"));
        assertThat(savedPipeline.getOperatingCapacity()).isEqualByComparingTo(d("90"));


        var savedSegment = entityManager.find(PipelineSegment.class, pipelineSegmentId);
        assertThat(savedSegment.getCode()).isEqualTo("S01-OZ1/OZ2");
        assertThat(savedSegment.getPipeline().getId()).isEqualTo(pipelineId);
        assertThat(savedSegment.getStartPointKm()).isEqualByComparingTo(d("0"));
        assertThat(savedSegment.getEndPointKm()).isEqualByComparingTo(d("0.1"));
        assertThat(savedSegment.getLengthKm()).isEqualByComparingTo(d("0.1"));
        assertThat(savedSegment.getManagerOrganizationUnitId()).isNull();
        assertThat(savedSegment.getRoughnessMm()).isEqualByComparingTo(d("0.03"));
        assertThat(savedSegment.getOutsideDiameterMm()).isEqualByComparingTo(d("500"));
        assertThat(savedSegment.getWallThicknessMm()).isEqualByComparingTo(d("10"));
        assertThat(savedPipeline.getNominalConstructionMaterial()).isEqualTo("Carbon steel");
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
        assertThat(linked.getVersion()).isZero();
        linked.correctProfile("Amended equipment", linked.getSerialNumber(), linked.getBatchNumber(), DAY);
        entityManager.flush();
        assertThat(linked.getVersion()).isOne();
        assertThat(entityManager.find(EquipmentAttributeValue.class, equipmentAttributeValueId).getEffectiveFrom())
                .isEqualTo(NOW.plusNanos(123456000));
        assertThat(linked.getModelNumber()).isEqualTo("MODEL-1");
        assertThat(linked.getManufacturerPartyId()).isEqualTo(manufacturer.getId());
        assertThat(linked.getEquipmentType().getId()).isEqualTo(equipmentTypeId);
        var secondInstance = entityManager.find(Equipment.class, secondEquipment.getId());
        assertThat(linked.getId()).isNotEqualTo(secondInstance.getId());
        assertThat(linked.getSerialNumber()).isEqualTo("SERIAL-1");
        assertThat(secondInstance.getSerialNumber()).isEqualTo("SERIAL-2");
        assertThat(secondInstance.getBatchNumber()).isEqualTo("BATCH-2");
        assertThat(secondInstance.getManufacturingDate()).isEqualTo(DAY.plusDays(1));
        assertThat(linked.getEquipmentModel().getId()).isEqualTo(equipmentModelId);
        assertThat(secondInstance.getEquipmentModel().getId()).isEqualTo(equipmentModelId);
        assertThat(secondInstance.getModelNumber()).isEqualTo("MODEL-1");
        assertThat(secondInstance.getManufacturerPartyId()).isEqualTo(manufacturer.getId());
        assertThat(secondInstance.getEquipmentType().getId()).isEqualTo(equipmentTypeId);
        var savedPhysicalEdge = entityManager.find(TopologyConnection.class, topologyConnectionId);
        assertThat(savedPhysicalEdge.getFromTopologyNode().getFacilityId()).isEqualTo(facilityId);
        assertThat(savedPhysicalEdge.getToTopologyNode().getId()).isEqualTo(secondNode.getId());
        assertThat(savedPhysicalEdge.getToTopologyNode().getFacilityId()).isNull();
        assertThat(savedPhysicalEdge.getPipelineSegment().getId()).isEqualTo(pipelineSegmentId);
        assertThat(savedPhysicalEdge.getFlowDirection().getId()).isEqualTo(flowDirectionId);
        var savedLogicalEdge = entityManager.find(TopologyConnection.class, logicalConnection.getId());
        assertThat(savedLogicalEdge.getPipelineSegment()).isNull();
        assertThat(savedLogicalEdge.getFromTopologyNode().getId()).isEqualTo(secondNode.getId());
        assertThat(savedLogicalEdge.getToTopologyNode().getId()).isEqualTo(topologyNode.getId());
        var savedFacility = entityManager.find(Facility.class, facilityId);
        assertThat(savedFacility.getCode()).isEqualTo("SP1-OZ1/OZ2");
        assertThat(savedFacility.getVersion()).isZero();
        savedFacility.assignLocation(777L);
        entityManager.flush();
        assertThat(savedFacility.getVersion()).isOne();
        assertThat(savedFacility.getNominalCapacity()).isEqualByComparingTo(d("100"));
        assertThat(savedFacility.getOwnerOrganizationUnitId()).isEqualTo(1L);
        assertThat(savedFacility.getManagerOrganizationUnitId()).isEqualTo(2L);
        assertThat(entityManager.find(TopologyRevision.class, topologyRevisionId).getContentHash()).isEqualTo("a".repeat(64));
        assertThat(entityManager.find(EquipmentAttributeValue.class, equipmentAttributeValueId).getNumericValue()).isEqualByComparingTo(d("10"));
        assertThat(entityManager.find(EquipmentInstallation.class, equipmentInstallationId).getEquipment().getId()).isEqualTo(equipmentId);
        assertThat(entityManager.find(AssetLifecycleEvent.class, assetLifecycleEventId).getActorId()).isEqualTo(1L);
        assertThat(entityManager.find(PartyRoleAssignment.class, partyRoleAssignmentId).getParty().getId()).isEqualTo(partyId);
    }

    @Test
    @Transactional
    void roundTripsDistinctGasAndLiquidNetworksUsingSharedModels() {
        var ownerStatus = entityManager.createQuery(
                        "select s from OrganizationUnitStatus s where s.code = :code", OrganizationUnitStatus.class)
                .setParameter("code", OrganizationUnitStatus.ACTIVE_CODE).getResultList().stream().findFirst()
                .orElseGet(() -> persist(new OrganizationUnitStatus(OrganizationUnitStatus.ACTIVE_CODE,
                        null, null, "Active")));
        var gas = persistNetwork("REV05_GAS", List.of("S", "M", "T"),
                List.of(new EdgeSpec("S", "M"), new EdgeSpec("M", "T")), true, ownerStatus);
        var liquid = persistNetwork("REV05_LIQUID", List.of("S", "J", "E", "W"),
                List.of(new EdgeSpec("S", "J"), new EdgeSpec("J", "E"), new EdgeSpec("J", "W")), false, ownerStatus);
        entityManager.flush();
        entityManager.clear();

        assertThat(gas.systemId()).isNotEqualTo(liquid.systemId());
        assertThat(gas.productId()).isNotEqualTo(liquid.productId());
        assertThat(gas.nodeIds()).doesNotContainAnyElementsOf(liquid.nodeIds());
        assertThat(gas.pipelineIds()).doesNotContainAnyElementsOf(liquid.pipelineIds());
        assertThat(gas.edges().stream().map(PersistedEdge::segmentId).toList())
                .doesNotContainAnyElementsOf(liquid.edges().stream().map(PersistedEdge::segmentId).toList());
        assertThat(gas.facilityIds()).doesNotContainAnyElementsOf(liquid.facilityIds());
        assertThat(gas.equipmentId()).isNotEqualTo(liquid.equipmentId());
        assertThat(gas.equipmentTypeId()).isNotEqualTo(liquid.equipmentTypeId());

        assertAssetRegisterQueries(gas, liquid);
        var gasEdges = assertNetworkRoundTrip(gas);
        assertThat(gasEdges).hasSize(2);
        assertThat(gasEdges.get(0).getPipelineSegment().getStartPointKm()).isEqualByComparingTo(d("0"));
        assertThat(gasEdges.get(0).getPipelineSegment().getEndPointKm())
                .isEqualByComparingTo(gasEdges.get(1).getPipelineSegment().getStartPointKm());
        assertThat(gasEdges.get(1).getPipelineSegment().getEndPointKm()).isEqualByComparingTo(d("0.2"));
        var root = persist(new TopologyReachPlacement(1, gasEdges.getFirst(), 1, d("0.000001"),
                d("0.1"), false, 1, null, null, NOW, List.of()));
        var child = persist(new TopologyReachPlacement(1, gasEdges.getLast(), 1, d("0.2"),
                d("0.100001"), true, -1, root, d("0.1"), NOW, List.of()));
        entityManager.flush();
        entityManager.detach(child);
        var saved = entityManager.find(TopologyReachPlacement.class, child.getId());
        assertThat(saved.getExitKm()).isEqualByComparingTo("0.100001");
        assertThat(saved.getOrientation()).isEqualTo(-1);
        assertThat(saved.attachesTo(root)).isTrue();
        assertThat(saved.matches(2, List.of())).isFalse();
        assertThat(saved.matches(1, List.of(new TopologyReachPlacement.Sample(1, d("36"), d("2"), null, null)))).isFalse();
        assertThatThrownBy(() -> jdbc.update("""
                INSERT INTO T_30_01_15 (F_01,F_02,F_03,F_04,F_05,F_06,F_07,F_08,F_09,F_10,F_11)
                SELECT F_01,F_02,F_03,F_04,F_05,F_06,F_07,F_08,F_09,F_10,F_11 FROM T_30_01_15 WHERE F_00=?
                """, root.getId())).isInstanceOf(org.springframework.dao.DuplicateKeyException.class);
        assertThatThrownBy(() -> new TopologyReachPlacement(1, gasEdges.getLast(), 2, d("0.2"),
                d("0.1"), true, 1, root, d("0.05"), NOW, List.of())).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new TopologyReachPlacement(1, gasEdges.getFirst(), 2, d("0"),
                d("0.100001"), false, 1, null, null, NOW, List.of())).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new TopologyReachPlacement(1, gasEdges.getFirst(), 2, d("0"),
                d("0.0000001"), false, 1, null, null, NOW, List.of())).isInstanceOf(ArithmeticException.class);
        var firstSegment = gasEdges.get(0).getPipelineSegment();
        var secondSegment = gasEdges.get(1).getPipelineSegment();
        assertThat(firstSegment.getPipeline().getId()).isEqualTo(secondSegment.getPipeline().getId());
        assertThat(firstSegment.getConstructionMaterialId()).isEqualTo(101L);
        assertThat(firstSegment.getExteriorCoatingId()).isEqualTo(201L);
        assertThat(firstSegment.getInteriorCoatingId()).isEqualTo(301L);
        assertThat(secondSegment.getConstructionMaterialId()).isEqualTo(102L);
        assertThat(secondSegment.getExteriorCoatingId()).isEqualTo(202L);
        assertThat(secondSegment.getInteriorCoatingId()).isEqualTo(302L);
        var sharedOwner = firstSegment.getPipeline().getOwnerOrganizationUnitId();
        assertThat(secondSegment.getPipeline().getOwnerOrganizationUnitId()).isEqualTo(sharedOwner);
        assertThat(entityManager.find(OrganizationUnit.class, sharedOwner).getCode()).isEqualTo("REV05_GAS_OWNER");
        assertThat(entityManager.find(OrganizationUnit.class, firstSegment.getManagerOrganizationUnitId()).getCode())
                .isEqualTo("REV05_GAS_MANAGER_A");
        assertThat(entityManager.find(OrganizationUnit.class, secondSegment.getManagerOrganizationUnitId()).getCode())
                .isEqualTo("REV05_GAS_MANAGER_B");

        var liquidEdges = assertNetworkRoundTrip(liquid);
        assertThat(liquidEdges).hasSize(3);
        assertThat(liquidEdges.stream().filter(edge -> edge.getFromTopologyNode().getCode().equals("REV05_LIQUID_J")))
                .hasSize(2);
        var fork = persist(new TopologyReachPlacement(1, liquidEdges.getFirst(), 1, d("0"),
                d("0.1"), false, 1, null, null, NOW, List.of()));
        var east = persist(new TopologyReachPlacement(1, liquidEdges.get(1), 1, d("0"),
                d("0.1"), false, 1, fork, d("0.1"), NOW, List.of()));
        var west = persist(new TopologyReachPlacement(1, liquidEdges.getLast(), 1, d("0"),
                d("0.1"), false, -1, east, d("0"), NOW, List.of()));
        assertThat(west.attachesTo(east)).isTrue();
        assertThat(west.attachesTo(fork)).isFalse();
        assertThatThrownBy(() -> new TopologyReachPlacement(1, liquidEdges.getLast(), 2,
                d("0"), d("0.1"), false, 1, root, d("0.1"), NOW, List.of())).isInstanceOf(IllegalArgumentException.class);
        var upstream = liquidEdges.getFirst();
        upstream.correctConnection(upstream.getToTopologyNode(), upstream.getFromTopologyNode(),
                upstream.getPipelineSegment(), upstream.getConnectionType(), upstream.getFlowDirection());
        assertThat(fork.matches(1, List.of())).isFalse();
    }

    private void assertAssetRegisterQueries(NetworkFixture gas, NetworkFixture liquid) {
        var systems = applicationContext.getBean(dz.sh.hyflo.modules.engineering.topology.infrastructure.persistence.repository.PipelineSystemRepository.class);
        var pipelines = applicationContext.getBean(dz.sh.hyflo.modules.engineering.topology.infrastructure.persistence.repository.PipelineRepository.class);
        var facilities = applicationContext.getBean(dz.sh.hyflo.modules.engineering.assets.infrastructure.persistence.repository.FacilityRepository.class);
        var equipment = applicationContext.getBean(dz.sh.hyflo.modules.engineering.assets.infrastructure.persistence.repository.EquipmentRepository.class);
        var gasOwner = entityManager.find(PipelineSystem.class, gas.systemId()).getOwnerOrganizationUnitId();
        var liquidOwner = entityManager.find(PipelineSystem.class, liquid.systemId()).getOwnerOrganizationUnitId();
        var owners = java.util.Set.of(gasOwner, liquidOwner);
        var gasOnly = java.util.Set.of(gasOwner);
        var segmentRepo = applicationContext.getBean(dz.sh.hyflo.modules.engineering.topology.infrastructure.persistence.repository.PipelineSegmentRepository.class);
        var gasSegment = gas.edges().getFirst().segmentId();
        var liquidSegment = liquid.edges().getFirst().segmentId();
        var managedSegment = entityManager.find(PipelineSegment.class, gasSegment);
        var liquidManaged = entityManager.find(PipelineSegment.class, liquidSegment);
        var originalManager = managedSegment.getManagerOrganizationUnitId();
        var bulkOwners = new java.util.HashSet<>(owners);
        bulkOwners.add(originalManager);
        bulkOwners.add(liquidManaged.getManagerOrganizationUnitId());
        var gasBulkOwners = java.util.Set.of(gasOwner, originalManager);
        var mixedSegments = java.util.Set.of(gasSegment, liquidSegment, Long.MAX_VALUE);
        assertThat(segmentRepo.findAdmittedPlacementIds(mixedSegments, bulkOwners))
                .containsExactlyInAnyOrder(gasSegment, liquidSegment);
        assertThat(segmentRepo.findAdmittedPlacementIds(mixedSegments, gasBulkOwners)).containsExactly(gasSegment);
        var gasPipe = managedSegment.getPipeline();
        var gasSystem = gasPipe.getPipelineSystem();
        gasSystem.correctOwnership(liquidOwner);
        entityManager.flush();
        assertThat(segmentRepo.findAdmittedPlacementIds(java.util.Set.of(gasSegment), gasBulkOwners)).isEmpty();
        gasSystem.correctOwnership(gasOwner);
        gasPipe.correctOwnership(liquidOwner);
        entityManager.flush();
        assertThat(segmentRepo.findAdmittedPlacementIds(java.util.Set.of(gasSegment), gasBulkOwners)).isEmpty();
        gasPipe.correctOwnership(gasOwner);
        managedSegment.assignManager(liquidOwner);
        entityManager.flush();
        assertThat(segmentRepo.findAdmittedPlacementIds(java.util.Set.of(gasSegment), gasBulkOwners)).isEmpty();
        managedSegment.assignManager(null);
        entityManager.flush();
        assertThat(segmentRepo.findAdmittedPlacementIds(java.util.Set.of(gasSegment), gasOnly)).containsExactly(gasSegment);
        managedSegment.assignManager(originalManager);
        entityManager.flush();

        var sort = org.springframework.data.domain.Sort.by("code", "id");
        var first = org.springframework.data.domain.PageRequest.of(0, 1, sort);
        var second = org.springframework.data.domain.PageRequest.of(1, 1, sort);
        var all = org.springframework.data.domain.PageRequest.of(0, 25, sort);
        // Other integration methods commit synthetic Facilities with scalar owner 1.
        // Use the common literal fixture prefix for both networks, not just the gas
        // prefix, so the owner-isolation assertions still test both owners.
        String fixturePattern = "rev05!_%";
        var systemPage = systems.registerPage(owners, null, null, null, null, fixturePattern, first);
        assertThat(systemPage.getTotalElements()).isEqualTo(2);
        assertThat(systemPage.getTotalPages()).isEqualTo(2);
        assertThat(systemPage.getContent()).extracting(PipelineSystem::getId).containsExactly(gas.systemId());
        assertThat(systems.registerPage(owners, null, null, null, null, fixturePattern, second).getContent())
                .extracting(PipelineSystem::getId).containsExactly(liquid.systemId());
        assertThat(systems.registerPage(gasOnly, null, liquid.productId(), null, null, fixturePattern, all).getTotalElements()).isZero();
        var beyondSystems = systems.registerPage(owners, null, null, null, null, fixturePattern,
                org.springframework.data.domain.PageRequest.of(2, 1, sort));
        assertThat(beyondSystems.getContent()).isEmpty();
        assertThat(beyondSystems.getTotalElements()).isEqualTo(2);
        assertThat(beyondSystems.getTotalPages()).isEqualTo(2);
        assertThat(beyondSystems.isLast()).isTrue();

        // Each filter must actually narrow a mixed-owner result, not just accept a parameter.
        var systemType = gasSystem.getPipelineSystemType().getId();
        var systemStatus = gasSystem.getOperationalStatus().getId();
        for (var filter : List.of(
                systems.registerPage(owners, gasOwner, null, null, null, fixturePattern, all),
                systems.registerPage(owners, null, gas.productId(), null, null, fixturePattern, all),
                systems.registerPage(owners, null, null, systemType, null, fixturePattern, all),
                systems.registerPage(owners, null, null, null, systemStatus, fixturePattern, all),
                systems.registerPage(owners, gasOwner, gas.productId(), systemType, systemStatus, fixturePattern, all))) {
            assertThat(filter.getTotalElements()).isEqualTo(1);
            assertThat(filter.getContent()).extracting(PipelineSystem::getId).containsExactly(gas.systemId());
        }
        assertThat(systems.registerPage(owners, gasOwner, liquid.productId(), systemType, systemStatus,
                fixturePattern, all).getTotalElements()).isZero();
        var pipePage = pipelines.registerPage(owners, null, null, null, null, null, fixturePattern, first);
        assertThat(pipePage.getTotalElements()).isEqualTo(gas.pipelineIds().size() + liquid.pipelineIds().size());
        assertThat(pipelines.registerPage(owners, liquid.systemId(), null, liquid.productId(), null, null, fixturePattern, all).getContent())
                .extracting(Pipeline::getId).containsExactlyElementsOf(liquid.pipelineIds());
        assertThat(pipelines.registerPage(gasOnly, liquid.systemId(), null, null, null, null, fixturePattern, all).getTotalElements()).isZero();

        var pipeType = gasPipe.getPipelineType().getId();
        var pipeStatus = gasPipe.getOperationalStatus().getId();
        for (var filter : List.of(
                pipelines.registerPage(owners, gas.systemId(), null, null, null, null, fixturePattern, all),
                pipelines.registerPage(owners, null, gasOwner, null, null, null, fixturePattern, all),
                pipelines.registerPage(owners, null, null, gas.productId(), null, null, fixturePattern, all),
                pipelines.registerPage(owners, null, null, null, pipeType, null, fixturePattern, all),
                pipelines.registerPage(owners, null, null, null, null, pipeStatus, fixturePattern, all),
                pipelines.registerPage(owners, gas.systemId(), gasOwner, gas.productId(), pipeType, pipeStatus, fixturePattern, all))) {
            assertThat(filter.getTotalElements()).isEqualTo(gas.pipelineIds().size());
            assertThat(filter.getContent()).extracting(Pipeline::getId).containsExactlyElementsOf(gas.pipelineIds());
        }
        assertThat(pipelines.registerPage(owners, gas.systemId(), gasOwner, liquid.productId(),
                pipeType, pipeStatus, fixturePattern, all).getTotalElements()).isZero();
        // Independent SQL oracle for the complete owner scope, including any rows
        // committed by other tests. No fixed cardinality assumption for this query.
        var allGasFacilityIds = jdbc.queryForList(
                "SELECT F_00 FROM T_30_02_04 WHERE F_09 = ? ORDER BY F_01, F_00",
                Long.class, gasOwner);
        assertThat(allGasFacilityIds).containsAll(gas.facilityIds()).doesNotContainAnyElementsOf(liquid.facilityIds());
        var unfilteredFacilityPage = facilities.registerPage(gasOnly, null, null, null, null, "%", first);
        assertThat(unfilteredFacilityPage.getTotalElements()).isEqualTo(allGasFacilityIds.size());
        assertThat(unfilteredFacilityPage.getContent()).extracting(Facility::getId)
                .containsExactly(allGasFacilityIds.getFirst());
        var fullOwnerFacilityPage = facilities.registerPage(gasOnly, null, null, null, null, "%",
                org.springframework.data.domain.PageRequest.of(0, allGasFacilityIds.size(), sort));
        assertThat(fullOwnerFacilityPage.getTotalElements()).isEqualTo(allGasFacilityIds.size());
        assertThat(fullOwnerFacilityPage.getContent()).extracting(Facility::getId)
                .containsExactlyElementsOf(allGasFacilityIds);

        var facilityPage = facilities.registerPage(gasOnly, null, null, null, null, fixturePattern, first);
        assertThat(facilityPage.getTotalElements()).isEqualTo(gas.facilityIds().size());
        assertThat(facilities.registerPage(gasOnly, null, null, null, null, fixturePattern, all).getContent())
                .extracting(Facility::getId).containsExactlyInAnyOrderElementsOf(gas.facilityIds());
        assertThat(facilities.registerPage(gasOnly, liquidOwner, null, null, null, fixturePattern, all).getTotalElements()).isZero();
        var country = persist(new dz.sh.hyflo.modules.foundation.reference.domain.model.Country("XQZ", null, null, "B03 country"));
        var state = persist(new dz.sh.hyflo.modules.foundation.reference.domain.model.State("B03_STATE", null, null, "B03 state", country));
        var district = persist(new dz.sh.hyflo.modules.foundation.reference.domain.model.District("B03_DISTRICT", null, null, "B03 district", state));
        var town = persist(new dz.sh.hyflo.modules.foundation.reference.domain.model.Locality("B03_TOWN", null, null, "B03 town", district));
        var point = persist(new dz.sh.hyflo.modules.foundation.reference.domain.model.Location(null, null, "B03 point", 34.0, 3.0, null, town));
        var gasFacility = entityManager.find(Facility.class, gas.facilityIds().getFirst());
        var liquidFacility = entityManager.find(Facility.class, liquid.facilityIds().getFirst());
        var oldGasLocation = gasFacility.getLocationId();
        var oldLiquidLocation = liquidFacility.getLocationId();
        gasFacility.assignLocation(point.getId());
        liquidFacility.assignLocation(point.getId());
        entityManager.flush();
        var localityPage = facilities.registerPageByLocality(owners, null, null, null, null, fixturePattern, town.getId(), first);
        assertThat(localityPage.getTotalElements()).isEqualTo(2);
        assertThat(localityPage.getTotalPages()).isEqualTo(2);
        assertThat(facilities.registerPageByLocality(owners, null, null, null, null, fixturePattern, town.getId(), second).getContent())
                .extracting(Facility::getId).doesNotContain(localityPage.getContent().getFirst().getId()).hasSize(1);
        assertThat(facilities.registerPageByLocality(gasOnly, null, null, null, null, fixturePattern, town.getId(), all).getContent())
                .extracting(Facility::getId).containsExactly(gasFacility.getId());
        assertThat(facilities.registerPageByLocality(owners, null, null, null, null, fixturePattern, Long.MAX_VALUE, all).getTotalElements()).isZero();

        // Independent type, status, owner and manager predicates, plus the locality intersection.
        var facType = gasFacility.getFacilityType().getId();
        var facStatus = gasFacility.getAssetStatus().getId();
        for (var filter : List.of(
                facilities.registerPage(owners, gasOwner, null, null, null, fixturePattern, all),
                facilities.registerPage(owners, null, null, facType, null, fixturePattern, all),
                facilities.registerPage(owners, null, null, null, facStatus, fixturePattern, all))) {
            assertThat(filter.getTotalElements()).isEqualTo(gas.facilityIds().size());
            assertThat(filter.getContent()).extracting(Facility::getId)
                    .containsExactlyInAnyOrderElementsOf(gas.facilityIds());
        }
        var previousFacilityManager = gasFacility.getManagerOrganizationUnitId();
        gasFacility.amendProfile(gasFacility.getName(), gasFacility.getNominalCapacity(),
                gasFacility.getInstallationDate(), gasFacility.getCommissioningDate(), originalManager,
                gasFacility.getSupplierPartyId(), gasFacility.getFacilityType());
        entityManager.flush();
        var managedFacilities = facilities.registerPage(owners, null, originalManager, null, null, fixturePattern, all);
        assertThat(managedFacilities.getTotalElements()).isEqualTo(1);
        assertThat(managedFacilities.getContent()).extracting(Facility::getId).containsExactly(gasFacility.getId());
        var combinedFacilities = facilities.registerPageByLocality(owners, gasOwner, originalManager,
                facType, facStatus, fixturePattern, town.getId(), all);
        assertThat(combinedFacilities.getTotalElements()).isEqualTo(1);
        assertThat(combinedFacilities.getContent()).extracting(Facility::getId).containsExactly(gasFacility.getId());
        assertThat(facilities.registerPageByLocality(owners, liquidOwner, originalManager,
                facType, facStatus, fixturePattern, town.getId(), all).getTotalElements()).isZero();
        gasFacility.amendProfile(gasFacility.getName(), gasFacility.getNominalCapacity(),
                gasFacility.getInstallationDate(), gasFacility.getCommissioningDate(), previousFacilityManager,
                gasFacility.getSupplierPartyId(), gasFacility.getFacilityType());
        entityManager.flush();
        var secondDistrict = persist(new dz.sh.hyflo.modules.foundation.reference.domain.model.District("B05_DISTRICT", null, null, "B05 district", state));
        var secondTown = persist(new dz.sh.hyflo.modules.foundation.reference.domain.model.Locality("B05_TOWN", null, null, "B05 town", secondDistrict));
        var secondPoint = persist(new dz.sh.hyflo.modules.foundation.reference.domain.model.Location(null, null, "B05 point", 34.0, 3.0, null, secondTown));
        gasFacility.assignLocation(secondPoint.getId());
        entityManager.flush();
        assertThat(facilities.registerPageByLocality(gasOnly, null, null, null, null, fixturePattern, secondTown.getId(), all).getTotalElements()).isEqualTo(1);
        // Equal sort values must still produce stable, disjoint pages.
        var tiedSort = org.springframework.data.domain.Sort.by("locationId", "id");
        // Restore the shared location before checking the tie across both owners.
        gasFacility.assignLocation(point.getId());
        entityManager.flush();
        var tiedFirst = facilities.registerPageByLocality(owners, null, null, null, null, fixturePattern, town.getId(),
                org.springframework.data.domain.PageRequest.of(0, 1, tiedSort));
        var tiedSecond = facilities.registerPageByLocality(owners, null, null, null, null, fixturePattern, town.getId(),
                org.springframework.data.domain.PageRequest.of(1, 1, tiedSort));
        assertThat(tiedFirst.getTotalElements()).isEqualTo(2);
        assertThat(tiedSecond.getTotalElements()).isEqualTo(2);
        assertThat(tiedFirst.getContent().getFirst().getId()).isLessThan(tiedSecond.getContent().getFirst().getId());
        district.retire();
        entityManager.flush();
        assertThat(facilities.registerPageByLocality(owners, null, null, null, null, fixturePattern, town.getId(), all).getTotalElements()).isZero();
        gasFacility.assignLocation(secondPoint.getId());
        entityManager.flush();
        assertThat(facilities.registerPageByLocality(gasOnly, null, null, null, null, fixturePattern, secondTown.getId(), all).getTotalElements()).isEqualTo(1);
        state.retire();
        entityManager.flush();
        assertThat(facilities.registerPageByLocality(gasOnly, null, null, null, null, fixturePattern, secondTown.getId(), all).getTotalElements()).isZero();
        var thirdState = persist(new dz.sh.hyflo.modules.foundation.reference.domain.model.State("B05_STATE_3", null, null, "B05 state 3", country));
        var thirdDistrict = persist(new dz.sh.hyflo.modules.foundation.reference.domain.model.District("B05_DISTRICT_3", null, null, "B05 district 3", thirdState));
        var thirdTown = persist(new dz.sh.hyflo.modules.foundation.reference.domain.model.Locality("B05_TOWN_3", null, null, "B05 town 3", thirdDistrict));
        var thirdPoint = persist(new dz.sh.hyflo.modules.foundation.reference.domain.model.Location(null, null, "B05 point 3", 34.0, 3.0, null, thirdTown));
        gasFacility.assignLocation(thirdPoint.getId());
        entityManager.flush();
        assertThat(facilities.registerPageByLocality(gasOnly, null, null, null, null, fixturePattern, thirdTown.getId(), all).getTotalElements()).isEqualTo(1);
        country.retire();
        entityManager.flush();
        assertThat(facilities.registerPageByLocality(gasOnly, null, null, null, null, fixturePattern, thirdTown.getId(), all).getTotalElements()).isZero();
        gasFacility.assignLocation(oldGasLocation);
        liquidFacility.assignLocation(oldLiquidLocation);
        entityManager.flush();
        var equipmentPage = equipment.registerPage(owners, null, null, null, null, null, fixturePattern, first);
        assertThat(equipmentPage.getTotalElements()).isEqualTo(2);
        assertThat(equipment.registerPage(owners, null, liquid.equipmentTypeId(), liquid.equipmentModelId(), liquid.manufacturerId(), null, "%model!_number%", all).getContent())
                .extracting(Equipment::getId).containsExactly(liquid.equipmentId());
        assertThat(equipment.registerPage(gasOnly, null, null, liquid.equipmentModelId(), null, null, fixturePattern, all).getTotalElements()).isZero();
        assertThat(equipment.registerPage(gasOnly, null, null, null, null, null, fixturePattern, second).getContent()).isEmpty();

        var gasEquipment = entityManager.find(Equipment.class, gas.equipmentId());
        var equipmentStatus = gasEquipment.getAssetStatus().getId();
        for (var filter : List.of(
                equipment.registerPage(owners, gasOwner, null, null, null, null, fixturePattern, all),
                equipment.registerPage(owners, null, gas.equipmentTypeId(), null, null, null, fixturePattern, all),
                equipment.registerPage(owners, null, null, gas.equipmentModelId(), null, null, fixturePattern, all),
                equipment.registerPage(owners, null, null, null, gas.manufacturerId(), null, fixturePattern, all),
                equipment.registerPage(owners, null, null, null, null, equipmentStatus, fixturePattern, all),
                equipment.registerPage(owners, gasOwner, gas.equipmentTypeId(), gas.equipmentModelId(),
                        gas.manufacturerId(), equipmentStatus, fixturePattern, all))) {
            assertThat(filter.getTotalElements()).isEqualTo(1);
            assertThat(filter.getContent()).extracting(Equipment::getId).containsExactly(gas.equipmentId());
        }
        assertThat(equipment.registerPage(owners, gasOwner, gas.equipmentTypeId(), liquid.equipmentModelId(),
                gas.manufacturerId(), equipmentStatus, fixturePattern, all).getTotalElements()).isZero();
        var facilityId = gas.facilityIds().get(1);
        assertThat(equipment.registerPageByInstallation(gasOnly, null, null, null, null, null,
                fixturePattern, facilityId, "INSTALLED", DAY.plusDays(1), first).getContent())
                .extracting(Equipment::getId).containsExactly(gas.equipmentId());
        // Commissioning is not the end of the effective placement interval.
        assertThat(equipment.registerPageByInstallation(gasOnly, null, null, null, null, null,
                fixturePattern, facilityId, "INSTALLED", DAY.plusDays(2), first).getTotalElements()).isEqualTo(1);
        var installation = entityManager.createQuery(
                "select i from EquipmentInstallation i where i.equipment.id = :id", EquipmentInstallation.class)
                .setParameter("id", gas.equipmentId()).getSingleResult();
        installation.remove(DAY.plusDays(3));
        entityManager.flush();
        assertThat(equipment.registerPageByInstallation(gasOnly, null, null, null, null, null,
                fixturePattern, facilityId, "INSTALLED", DAY.plusDays(3), first).getTotalElements()).isZero();
        for (var date : List.of(DAY, DAY.plusDays(3))) {
            assertThat(equipment.registerPageByInstallation(gasOnly, null, null, null, null, null,
                    fixturePattern, null, "UNINSTALLED", date, first).getContent())
                    .extracting(Equipment::getId).containsExactly(gas.equipmentId());
        }
        assertThat(equipment.registerPageByInstallation(gasOnly, null, null, null, null, null,
                fixturePattern, null, "UNINSTALLED", DAY.plusDays(1), first).getTotalElements()).isZero();
        assertThat(equipment.registerPageByInstallation(gasOnly, null, null, null, null, null,
                fixturePattern, liquid.facilityIds().get(1), "INSTALLED", DAY.plusDays(1), first)
                .getTotalElements()).isZero();
    }

    private record EdgeSpec(String from, String to) { }

    private record PersistedEdge(Long fromId, Long toId, Long segmentId, Long pipelineId) {
        static PersistedEdge from(TopologyConnection connection) {
            var segment = connection.getPipelineSegment();
            return new PersistedEdge(connection.getFromTopologyNode().getId(),
                    connection.getToTopologyNode().getId(), segment.getId(), segment.getPipeline().getId());
        }
    }

    private record NetworkFixture(String prefix, Long systemId, Long productId, List<Long> nodeIds,
            List<Long> pipelineIds, List<PersistedEdge> edges, List<Long> facilityIds, List<Long> networkFacilityIds,
            Long productFacilityId, Long equipmentId, Long equipmentTypeId, Long equipmentModelId,
            Long manufacturerId, String modelNumber) { }

    private NetworkFixture persistNetwork(String prefix, List<String> nodeNames, List<EdgeSpec> route,
            boolean linear, OrganizationUnitStatus ownerStatus) {
        var product = persist(new Product(prefix + "_PRODUCT", null, null, prefix + " product",
                null, null, null, null, null, true, null, null));
        var ownerType = persist(new OrganizationUnitType(prefix + "_OWNER_TYPE", null, null, "Synthetic owner type"));
        var owner = persist(new OrganizationUnit(prefix + "_OWNER", null, null, "Synthetic network owner",
                ownerType, null, DAY, null, ownerStatus));
        var managerA = persist(new OrganizationUnit(prefix + "_MANAGER_A", null, null, "Synthetic manager A",
                ownerType, owner, DAY, null, ownerStatus));
        var managerB = persist(new OrganizationUnit(prefix + "_MANAGER_B", null, null, "Synthetic manager B",
                ownerType, owner, DAY, null, ownerStatus));
        var systemType = persist(new PipelineSystemType(prefix + "_SYSTEM_TYPE", null, null, "Synthetic system type", true));
        var pipelineType = persist(new PipelineType(prefix + "_PIPE_TYPE", null, null, "Synthetic pipeline type", true));
        var status = persist(new OperationalStatus(prefix + "_OP_STATUS", null, null, "Synthetic status", true));
        var connectionType = persist(new ConnectionType(prefix + "_LINK_TYPE", null, null, "Synthetic link type", true));
        var direction = persist(new FlowDirection(prefix + "_FLOW", null, null, "Synthetic flow direction", true));
        var system = persist(new PipelineSystem(prefix, null, null, prefix, DAY, null,
                product.getId(), owner.getId(), systemType, status));

        var facilityType = persist(new FacilityType(prefix + "_FACILITY_TYPE", null, null, "Synthetic facility type", true));
        var assetStatus = persist(new AssetStatus(prefix + "_ASSET_STATUS", null, null, "Synthetic asset status", true));
        var root = persist(new Facility(prefix + "_ROOT", "Synthetic root", null, null, null, null, null,
                null, owner.getId(), null, null, facilityType, assetStatus, null));
        var second = persist(new Facility(prefix + "_SECOND", "Synthetic second facility", null, null, null, null, null,
                null, owner.getId(), null, null, facilityType, assetStatus, linear ? root : null));
        var productFacility = linear ? second : root;
        persist(new PipelineSystemFacility(root.getId(), system));
        if (!linear) {
            persist(new PipelineSystemFacility(second.getId(), system));
        }
        persist(new FacilityProduct(product.getId(), productFacility));

        Map<String, TopologyNode> nodes = new LinkedHashMap<>();
        for (String node : nodeNames) {
            nodes.put(node, persist(new TopologyNode(prefix + "_" + node, "Synthetic node " + node, null)));
        }

        List<Long> pipeIds = new ArrayList<>();
        List<PersistedEdge> edges = new ArrayList<>();
        Pipeline pipeline = null;
        for (int i = 0; i < route.size(); i++) {
            if (!linear || i == 0) {
                pipeline = persist(new Pipeline(prefix + "_PIPE_" + i, "Synthetic pipeline",
                        linear ? "DN500" : "DN400", linear ? "10 mm" : null,
                        d(linear ? "0.2" : "0.1"), null, null, null, null, null,
                        d(linear ? "120" : "80"), d(linear ? "100" : "60"),
                        DAY, null, null, null, linear ? "Carbon steel" : null, owner.getId(), null, null, system, pipelineType, status));
                pipeIds.add(pipeline.getId());
            }
            BigDecimal startKm = linear ? BigDecimal.valueOf(i, 1) : BigDecimal.ZERO;
            Long managerId = i == 0 ? managerA.getId() : managerB.getId();
            var segment = persist(new PipelineSegment(prefix + "_SEG_" + i, "Synthetic segment",
                    d("500"), d("10"), d("0.1"), null, startKm, startKm.add(d("0.1")),
                    null, null, null, null, null, managerId,
                    101L + i, 201L + i, 301L + i, null, null, pipeline, status));
            var edge = route.get(i);
            var from = nodes.get(edge.from());
            var to = nodes.get(edge.to());
            persist(new TopologyConnection(prefix + "_EDGE_" + i, system, from, to,
                    segment, connectionType, direction));
            edges.add(new PersistedEdge(from.getId(), to.getId(), segment.getId(), pipeline.getId()));
        }

        var partyType = persist(new PartyType(prefix + "_PARTY_TYPE", null, null, "Synthetic party type", true));
        var partyStatus = persist(new PartyStatus(prefix + "_PARTY_STATUS", null, null, "Synthetic party status", true));
        var manufacturer = persist(new Party(prefix + "_MANUFACTURER", "Synthetic manufacturer", null, null,
                null, null, null, partyType, partyStatus));
        var equipmentType = persist(new EquipmentType(prefix + "_EQUIPMENT_TYPE", null, null,
                "Synthetic equipment type", true));
        String modelNumber = prefix + "_MODEL_NUMBER";
        var model = persist(new EquipmentModel(prefix + "_MODEL", "Synthetic catalog model", modelNumber,
                null, manufacturer.getId(), equipmentType));
        var equipment = persist(new Equipment(prefix + "_EQUIPMENT", "Synthetic installed equipment", null, null,
                DAY, null, null, owner.getId(), model, assetStatus));
        persist(new EquipmentInstallation(DAY.plusDays(1), DAY.plusDays(2), null, null, null, null,
                equipment, second));

        return new NetworkFixture(prefix, system.getId(), product.getId(),
                nodes.values().stream().map(TopologyNode::getId).toList(), pipeIds, edges,
                List.of(root.getId(), second.getId()), linear ? List.of(root.getId()) : List.of(root.getId(), second.getId()),
                productFacility.getId(), equipment.getId(), equipmentType.getId(),
                model.getId(), manufacturer.getId(), modelNumber);
    }

    private <T> T persist(T entity) {
        entityManager.persist(entity);
        return entity;
    }

    private List<TopologyConnection> assertNetworkRoundTrip(NetworkFixture fixture) {
        var system = entityManager.find(PipelineSystem.class, fixture.systemId());
        assertThat(system.getProductId()).isEqualTo(fixture.productId());
        assertThat(entityManager.find(Product.class, system.getProductId()).getCode())
                .isEqualTo(fixture.prefix() + "_PRODUCT");

        var pipes = entityManager.createQuery(
                        "select p from Pipeline p where p.pipelineSystem.id = :id", Pipeline.class)
                .setParameter("id", fixture.systemId()).getResultList();
        assertThat(pipes).extracting(Pipeline::getId).containsExactlyInAnyOrderElementsOf(fixture.pipelineIds());
        boolean linear = fixture.networkFacilityIds().size() == 1;
        assertThat(pipes).allSatisfy(pipe -> {
            assertThat(pipe.getPipelineSystem().getProductId()).isEqualTo(fixture.productId());
            assertThat(pipe.getLengthKm()).isEqualByComparingTo(d(linear ? "0.2" : "0.1"));
            assertThat(pipe.getNominalDiameter()).isEqualTo(linear ? "DN500" : "DN400");
            assertThat(pipe.getNominalThickness()).isEqualTo(linear ? "10 mm" : null);
            assertThat(pipe.getNominalRoughness()).isNull();
            assertThat(pipe.getNominalConstructionMaterial()).isEqualTo(linear ? "Carbon steel" : null);
            assertThat(pipe.getDesignCapacity()).isEqualByComparingTo(d(linear ? "120" : "80"));
            assertThat(pipe.getOperatingCapacity()).isEqualByComparingTo(d(linear ? "100" : "60"));
        });

        var segments = entityManager.createQuery(
                        "select s.id from PipelineSegment s where s.pipeline.pipelineSystem.id = :id", Long.class)
                .setParameter("id", fixture.systemId()).getResultList();
        assertThat(segments).containsExactlyInAnyOrderElementsOf(
                fixture.edges().stream().map(PersistedEdge::segmentId).toList());

        var connections = entityManager.createQuery(
                        "select c from TopologyConnection c where c.pipelineSystem.id = :id order by c.code",
                        TopologyConnection.class)
                .setParameter("id", fixture.systemId()).getResultList();
        assertThat(connections).extracting(PersistedEdge::from).containsExactlyElementsOf(fixture.edges());
        assertThat(connections).allSatisfy(edge -> {
            assertThat(edge.getFlowDirection().getCode()).isEqualTo(fixture.prefix() + "_FLOW");
            var segment = edge.getPipelineSegment();
            assertThat(segment.getPipeline().getPipelineSystem().getId()).isEqualTo(fixture.systemId());
            assertThat(segment.getOutsideDiameterMm()).isEqualByComparingTo(d("500"));
            assertThat(segment.getWallThicknessMm()).isEqualByComparingTo(d("10"));
        });
        var nodeIds = connections.stream()
                .flatMap(edge -> Stream.of(edge.getFromTopologyNode().getId(), edge.getToTopologyNode().getId()))
                .distinct().toList();
        assertThat(nodeIds).containsExactlyInAnyOrderElementsOf(fixture.nodeIds());

        var members = entityManager.createQuery(
                        "select m.facilityId from PipelineSystemFacility m where m.pipelineSystem.id = :id", Long.class)
                .setParameter("id", fixture.systemId()).getResultList();
        assertThat(members).containsExactlyInAnyOrderElementsOf(fixture.networkFacilityIds());
        var root = entityManager.find(Facility.class, fixture.facilityIds().get(0));
        var second = entityManager.find(Facility.class, fixture.facilityIds().get(1));
        assertThat(root.getParentFacility()).isNull();
        assertThat(root.getManagerOrganizationUnitId()).isNull();
        assertThat(root.getNominalCapacity()).isNull();
        if (fixture.networkFacilityIds().size() == 1) {
            assertThat(second.getParentFacility().getId()).isEqualTo(root.getId());
        } else {
            assertThat(second.getParentFacility()).isNull();
        }

        var products = entityManager.createQuery(
                        "select fp from FacilityProduct fp where fp.facility.id in :ids", FacilityProduct.class)
                .setParameter("ids", fixture.facilityIds()).getResultList();
        assertThat(products).singleElement().satisfies(assignment -> {
            assertThat(assignment.getFacility().getId()).isEqualTo(fixture.productFacilityId());
            assertThat(assignment.getProductId()).isEqualTo(fixture.productId());
        });

        var installations = entityManager.createQuery(
                        "select i from EquipmentInstallation i where i.facility.id in :ids", EquipmentInstallation.class)
                .setParameter("ids", fixture.facilityIds()).getResultList();
        assertThat(installations).singleElement().satisfies(installation -> {
            assertThat(installation.getFacility().getId()).isEqualTo(second.getId());
            var equipment = installation.getEquipment();
            assertThat(equipment.getId()).isEqualTo(fixture.equipmentId());
            assertThat(equipment.getEquipmentType().getId()).isEqualTo(fixture.equipmentTypeId());
            assertThat(equipment.getManufacturerPartyId()).isEqualTo(fixture.manufacturerId());
            assertThat(equipment.getModelNumber()).isEqualTo(fixture.modelNumber());
            assertThat(equipment.getEquipmentModel().getId()).isEqualTo(fixture.equipmentModelId());
        });
        return connections;
    }

    @Test
    void enforcesFacilityParentPersistenceAndUnlink() {
        var tx = new TransactionTemplate(transactions);
        long[] ids = tx.execute(status -> {
            var type = persist(new FacilityType("COMPOSITION_TYPE", null, null, "Composition type", true));
            var assetStatus = persist(new AssetStatus("COMPOSITION_STATUS", null, null, "Composition status", true));
            var parent = persist(new Facility("COMPOSITION_PARENT", "Parent", null, null, null, null, null,
                    null, 1L, null, null, type, assetStatus, null));
            var child = persist(new Facility("COMPOSITION_CHILD", "Child", null, null, null, null, null,
                    null, 1L, null, null, type, assetStatus, parent));
            entityManager.flush();
            return new long[]{parent.getId(), child.getId(), child.getVersion()};
        });
        assertThat(jdbc.queryForObject("SELECT F_14 FROM T_30_02_04 WHERE F_00 = ?", Long.class, ids[1]))
                .isEqualTo(ids[0]);
        assertThatThrownBy(() -> tx.executeWithoutResult(status ->
                jdbc.update("UPDATE T_30_02_04 SET F_14 = ? WHERE F_00 = ?", Long.MAX_VALUE, ids[1])))
                .isInstanceOf(DataIntegrityViolationException.class);
        assertThatThrownBy(() -> tx.executeWithoutResult(status ->
                jdbc.update("DELETE FROM T_30_02_04 WHERE F_00 = ?", ids[0])))
                .isInstanceOf(DataIntegrityViolationException.class);
        tx.executeWithoutResult(status -> {
            var child = entityManager.find(Facility.class, ids[1]);
            assertThat(child.getParentFacility().getId()).isEqualTo(ids[0]);
            child.changeParent(null);
            entityManager.flush();
            entityManager.clear();
            var saved = entityManager.find(Facility.class, ids[1]);
            assertThat(saved.getParentFacility()).isNull();
            assertThat(saved.getVersion()).isGreaterThan(ids[2]);
            assertThat(entityManager.find(Facility.class, ids[0])).isNotNull();
        });
        assertThat(jdbc.queryForObject("SELECT F_14 FROM T_30_02_04 WHERE F_00 = ?", Long.class, ids[1]))
                .isNull();
    }

    @Test
    void enforcesFacilityConnectionPhysicalConstraints() {
        var tx = new TransactionTemplate(transactions);
        long[] ids = tx.execute(status -> {
            var type = persist(new FacilityType("CONNECTION_TYPE", null, null, "Connection type", true));
            var assetStatus = persist(new AssetStatus("CONNECTION_STATUS", null, null, "Connection status", true));
            var a = persist(new Facility("CONNECTION_A", "Endpoint A", null, null, null, null, null,
                    null, 1L, null, null, type, assetStatus, null));
            var b = persist(new Facility("CONNECTION_B", "Endpoint B", null, null, null, null, null,
                    null, 1L, null, null, type, assetStatus, null));
            var connection = persist(new FacilityConnection(b, a));
            entityManager.flush();
            entityManager.clear();
            var saved = entityManager.find(FacilityConnection.class, connection.getId());
            assertThat(saved.getFirstFacility().getId()).isEqualTo(a.getId());
            assertThat(saved.getSecondFacility().getId()).isEqualTo(b.getId());
            assertThat(saved.getVersion()).isZero();
            return new long[]{a.getId(), b.getId(), connection.getId()};
        });
        assertThat(jdbc.queryForObject("""
                SELECT COUNT(*) FROM information_schema.TABLE_CONSTRAINTS
                WHERE CONSTRAINT_SCHEMA = DATABASE() AND TABLE_NAME = 'T_30_02_16'
                    AND CONSTRAINT_NAME = 'T_30_02_16_CK_01' AND CONSTRAINT_TYPE = 'CHECK'
                    AND ENFORCED = 'YES'
                """, Integer.class)).isEqualTo(1);
        String insert = "INSERT INTO T_30_02_16 (F_01,F_02,A_01) VALUES (?,?,0)";
        assertThatThrownBy(() -> tx.executeWithoutResult(status -> jdbc.update(insert, ids[0], ids[1])))
                .isInstanceOf(DataIntegrityViolationException.class);
        for (long[] pair : List.of(new long[]{ids[1], ids[0]}, new long[]{ids[0], ids[0]})) {
            assertThatThrownBy(() -> tx.executeWithoutResult(status -> jdbc.update(insert, pair[0], pair[1])))
                    .isInstanceOf(org.springframework.dao.DataAccessException.class)
                    .hasRootCauseInstanceOf(java.sql.SQLException.class)
                    .satisfies(failure -> {
                        var cause = (java.sql.SQLException) failure.getCause();
                        assertThat(cause.getErrorCode()).isEqualTo(3819);
                        assertThat(cause.getSQLState()).isEqualTo("HY000");
                        assertThat(cause.getMessage()).contains("T_30_02_16_CK_01");
                    });
        }
        assertThatThrownBy(() -> tx.executeWithoutResult(status -> jdbc.update(insert, ids[0], Long.MAX_VALUE)))
                .isInstanceOf(DataIntegrityViolationException.class);
        assertThatThrownBy(() -> tx.executeWithoutResult(status ->
                jdbc.update("DELETE FROM T_30_02_04 WHERE F_00 = ?", ids[0])))
                .isInstanceOf(DataIntegrityViolationException.class);
        tx.executeWithoutResult(status -> {
            entityManager.remove(entityManager.find(FacilityConnection.class, ids[2]));
            entityManager.flush();
            assertThat(entityManager.find(Facility.class, ids[0])).isNotNull();
            assertThat(entityManager.find(Facility.class, ids[1])).isNotNull();
        });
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
