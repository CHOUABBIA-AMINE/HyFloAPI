/**
 *
 * @Project     : HyFloAPI
 * @Product     : Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : IntelligencePersistenceIT
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Class
 * @Layer       : Test
 * @Module      : Modules / Intelligence
 * @Package     : dz.sh.hyflo
 *
 * @Description : Verifies the registered Intelligence persistence contract with synthetic evidence.
 */

package dz.sh.hyflo;

import dz.sh.hyflo.modules.foundation.reference.contract.MeasurementReference;
import dz.sh.hyflo.modules.foundation.reference.domain.model.MeasurementDomain;
import dz.sh.hyflo.modules.foundation.reference.domain.model.MeasurementMetric;
import dz.sh.hyflo.modules.foundation.reference.domain.model.MeasurementUnit;
import dz.sh.hyflo.modules.foundation.reference.application.service.MeasurementReferenceService;
import dz.sh.hyflo.modules.intelligence.analytics.domain.model.AnalyticsDataset;
import dz.sh.hyflo.modules.intelligence.analytics.domain.model.AnalyticsDatasetVersion;
import dz.sh.hyflo.modules.intelligence.analytics.domain.model.AnalyticsDatasetSource;
import dz.sh.hyflo.modules.intelligence.analytics.domain.model.AnalyticsDefinition;
import dz.sh.hyflo.modules.intelligence.analytics.domain.model.AnalyticsDefinitionVersion;
import dz.sh.hyflo.modules.intelligence.analytics.domain.model.AnalyticsRun;
import dz.sh.hyflo.modules.intelligence.analytics.domain.model.AnalyticsMetricValue;
import dz.sh.hyflo.modules.intelligence.analytics.domain.model.AnalyticsInsight;
import dz.sh.hyflo.modules.intelligence.risk.domain.model.RiskRegister;
import dz.sh.hyflo.modules.intelligence.risk.domain.model.RiskMatrix;
import dz.sh.hyflo.modules.intelligence.risk.domain.model.RiskMatrixVersion;
import dz.sh.hyflo.modules.intelligence.risk.domain.model.RiskMatrixCell;
import dz.sh.hyflo.modules.intelligence.risk.domain.model.RiskAssessment;
import dz.sh.hyflo.modules.intelligence.risk.domain.model.RiskEvidenceLink;
import dz.sh.hyflo.modules.intelligence.risk.domain.model.RiskTreatmentAction;
import dz.sh.hyflo.modules.intelligence.risk.domain.model.RiskDecision;
import dz.sh.hyflo.modules.intelligence.simulation.domain.model.SimulationModel;
import dz.sh.hyflo.modules.intelligence.simulation.domain.model.SimulationModelVersion;
import dz.sh.hyflo.modules.intelligence.simulation.domain.model.SimulationScenario;
import dz.sh.hyflo.modules.intelligence.simulation.domain.model.SimulationScenarioVersion;
import dz.sh.hyflo.modules.intelligence.simulation.domain.model.SimulationScenarioAssumption;
import dz.sh.hyflo.modules.intelligence.simulation.domain.model.SimulationBoundaryCondition;
import dz.sh.hyflo.modules.intelligence.simulation.domain.model.SimulationInputSnapshot;
import dz.sh.hyflo.modules.intelligence.simulation.domain.model.SimulationInputReference;
import dz.sh.hyflo.modules.intelligence.simulation.domain.model.SimulationRun;
import dz.sh.hyflo.modules.intelligence.simulation.domain.model.SimulationResult;
import dz.sh.hyflo.modules.intelligence.simulation.domain.model.SimulationValidationFinding;
import jakarta.persistence.Column;
import jakarta.persistence.EntityManager;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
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
class IntelligencePersistenceIT {
    private static final Instant START = Instant.parse("2026-11-29T08:00:00Z");
    private static final Instant REVIEW = START.plusSeconds(1800);
    private static final Instant CAPTURE = START.plusSeconds(2400);
    private static final String HASH = "a".repeat(64);
    private static final Instant END = START.plusSeconds(3600);

    private static final Map<Class<?>, String> TABLES = Map.ofEntries(
        Map.entry(AnalyticsDataset.class, "T_60_01_01"),
        Map.entry(AnalyticsDatasetVersion.class, "T_60_01_02"),
        Map.entry(AnalyticsDatasetSource.class, "T_60_01_03"),
        Map.entry(AnalyticsDefinition.class, "T_60_01_04"),
        Map.entry(AnalyticsDefinitionVersion.class, "T_60_01_05"),
        Map.entry(AnalyticsRun.class, "T_60_01_06"),
        Map.entry(AnalyticsMetricValue.class, "T_60_01_07"),
        Map.entry(AnalyticsInsight.class, "T_60_01_08"),
        Map.entry(RiskRegister.class, "T_60_02_01"),
        Map.entry(RiskMatrix.class, "T_60_02_02"),
        Map.entry(RiskMatrixVersion.class, "T_60_02_03"),
        Map.entry(RiskMatrixCell.class, "T_60_02_04"),
        Map.entry(RiskAssessment.class, "T_60_02_05"),
        Map.entry(RiskEvidenceLink.class, "T_60_02_06"),
        Map.entry(RiskTreatmentAction.class, "T_60_02_07"),
        Map.entry(RiskDecision.class, "T_60_02_08"),
        Map.entry(SimulationModel.class, "T_60_03_01"),
        Map.entry(SimulationModelVersion.class, "T_60_03_02"),
        Map.entry(SimulationScenario.class, "T_60_03_03"),
        Map.entry(SimulationScenarioVersion.class, "T_60_03_04"),
        Map.entry(SimulationScenarioAssumption.class, "T_60_03_05"),
        Map.entry(SimulationBoundaryCondition.class, "T_60_03_06"),
        Map.entry(SimulationInputSnapshot.class, "T_60_03_07"),
        Map.entry(SimulationInputReference.class, "T_60_03_08"),
        Map.entry(SimulationRun.class, "T_60_03_09"),
        Map.entry(SimulationResult.class, "T_60_03_10"),
        Map.entry(SimulationValidationFinding.class, "T_60_03_11")
    );

    @SuppressWarnings("resource")
    @Container
    static final MySQLContainer MYSQL = new MySQLContainer("mysql:8.4")
            .withDatabaseName("hyflo_intelligence_test")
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

    @Autowired
    MeasurementReferenceService measurementReferences;

    @Test
    void verifiesEveryIntelligenceMappingAndTypedRepository() {
        var intelligenceTypes = entityManager.getMetamodel().getEntities().stream()
                .<Class<?>>map(entity -> entity.getJavaType())
                .filter(type -> type.getPackageName().startsWith("dz.sh.hyflo.modules.intelligence."))
                .toList();
        assertThat(intelligenceTypes).containsExactlyInAnyOrderElementsOf(TABLES.keySet());

        var repositories = new Repositories(applicationContext);
        for (var mapping : TABLES.entrySet()) {
            var model = mapping.getKey();
            var repository = repositories.getRepositoryInformationFor(model).orElseThrow();
            assertThat(repository.getIdType()).isEqualTo(Long.class);
            assertThat(repository.getRepositoryInterface().getName()).isEqualTo(
                    model.getPackageName().replace(".domain.model", ".infrastructure.persistence.repository")
                            + "." + model.getSimpleName() + "Repository");
            assertThat(applicationContext.getBeansOfType(repository.getRepositoryInterface())).hasSize(1);
            assertPhysicalMapping(model, mapping.getValue());
        }
    }

    private void assertPhysicalMapping(Class<?> model, String table) {
        var columns = jdbc.query("""
                SELECT COLUMN_NAME, DATA_TYPE, IS_NULLABLE, CHARACTER_MAXIMUM_LENGTH,
                       NUMERIC_PRECISION, NUMERIC_SCALE
                  FROM information_schema.COLUMNS
                 WHERE TABLE_SCHEMA = DATABASE() AND BINARY TABLE_NAME = BINARY ?
                """, (rs, row) -> new PhysicalColumn(rs.getString("COLUMN_NAME"), rs.getString("DATA_TYPE"),
                        rs.getString("IS_NULLABLE"), rs.getInt("CHARACTER_MAXIMUM_LENGTH"),
                        rs.getInt("NUMERIC_PRECISION"), rs.getInt("NUMERIC_SCALE")), table).stream()
                .collect(Collectors.toMap(PhysicalColumn::name, Function.identity()));

        var columnNames = new ArrayList<String>();
        var foreignKeys = new ArrayList<String>();
        for (var field : model.getDeclaredFields()) {
            var column = field.getAnnotation(Column.class);
            var join = field.getAnnotation(JoinColumn.class);
            if (column != null) {
                columnNames.add(column.name());
                var physical = columns.get(column.name());
                assertThat(physical).as("%s.%s", table, column.name()).isNotNull();
                assertThat(physical.nullable()).isEqualTo(column.name().equals("F_00") || !column.nullable() ? "NO" : "YES");
                physical.assertType(field.getType(), column);
            }
            if (join != null) {
                columnNames.add(join.name());
                var physical = columns.get(join.name());
                assertThat(physical).as("%s.%s", table, join.name()).isNotNull();
                assertThat(physical.dataType()).isEqualTo("bigint");
                assertThat(physical.nullable()).isEqualTo(join.nullable() ? "YES" : "NO");
                foreignKeys.add(join.foreignKey().name() + ":" + join.name() + ":"
                        + TABLES.get(field.getType()) + ":F_00");
            }
        }
        for (int i = 0; i < columnNames.size(); i++) {
            assertThat(columnNames.get(i)).isEqualTo(String.format(Locale.ROOT, "F_%02d", i));
        }
        assertThat(columns.keySet()).containsExactlyInAnyOrderElementsOf(columnNames);
        assertThat(jdbc.queryForList("""
                SELECT CONCAT(CONSTRAINT_NAME, ':', COLUMN_NAME, ':', REFERENCED_TABLE_NAME, ':', REFERENCED_COLUMN_NAME)
                  FROM information_schema.KEY_COLUMN_USAGE
                 WHERE TABLE_SCHEMA = DATABASE() AND BINARY TABLE_NAME = BINARY ?
                   AND REFERENCED_TABLE_NAME IS NOT NULL
                """, String.class, table)).containsExactlyInAnyOrderElementsOf(foreignKeys);
        var annotation = model.getAnnotation(Table.class);
        assertThat(annotation.name()).isEqualTo(table);
        var uniqueKeys = Arrays.stream(annotation.uniqueConstraints())
                .map(key -> key.name() + ":" + String.join(",", key.columnNames())).toList();
        assertThat(jdbc.queryForList("""
                SELECT CONCAT(INDEX_NAME, ':', GROUP_CONCAT(COLUMN_NAME ORDER BY SEQ_IN_INDEX))
                  FROM information_schema.STATISTICS
                 WHERE TABLE_SCHEMA = DATABASE() AND BINARY TABLE_NAME = BINARY ?
                   AND NON_UNIQUE = 0 AND INDEX_NAME <> 'PRIMARY'
                 GROUP BY INDEX_NAME
                """, String.class, table)).containsExactlyInAnyOrderElementsOf(uniqueKeys);
    }

    private record PhysicalColumn(String name, String dataType, String nullable,
                                  int length, int precision, int scale) {
        void assertType(Class<?> type, Column column) {
            if (type == String.class) {
                assertThat(dataType).isEqualTo("varchar");
                assertThat(length).isEqualTo(column.length());
            } else if (type == BigDecimal.class) {
                assertThat(dataType).isEqualTo("decimal");
                assertThat(precision).isEqualTo(column.precision());
                assertThat(scale).isEqualTo(column.scale());
            } else if (type == Long.class) {
                assertThat(dataType).isEqualTo("bigint");
            } else if (type == Integer.class || type == int.class) {
                assertThat(dataType).isEqualTo("int");
            } else if (type == boolean.class) {
                assertThat(dataType).isIn("bit", "tinyint");
            } else {
                assertThat(type).isEqualTo(Instant.class);
                assertThat(dataType).isIn("datetime", "timestamp");
            }
        }
    }

    @Test
    @Transactional
    void roundTripsSyntheticEvidenceAcrossAllThreeOwners() {
        var dataset = persist(new AnalyticsDataset("DS_01", "Synthetic dataset", null, START, 1L, 2L));
        var datasetVersion = persist(new AnalyticsDatasetVersion(1, HASH, HASH, CAPTURE, START, REVIEW, 1L,
                "Synthetic qualified fixture", CAPTURE, 11L, 2L, 3L, dataset));
        var datasetSource = persist(new AnalyticsDatasetSource(1, "TRUSTED_TELEMETRY", "Source-A", HASH, START,
                REVIEW, 21L, 11L, datasetVersion));
        var definition = persist(new AnalyticsDefinition("AN_01", "Synthetic analysis", null, "METRIC", START, 1L,
                2L));
        var definitionVersion = persist(new AnalyticsDefinitionVersion(1, "METHOD", "v1", HASH, START, 12L, 2L,
                definition));
        var analyticsRun = persist(new AnalyticsRun("AR_01", "SUCCEEDED", CAPTURE, CAPTURE, END, null, "trace-a", 2L,
                definitionVersion, datasetVersion));
        var volumeDomain = persist(new MeasurementDomain("VOLUME", null, null, "Volume"));
        var volumeUnit = persist(new MeasurementUnit("M3", null, null, "Cubic metre", "m3", volumeDomain));
        var volumeMetric = persist(new MeasurementMetric("TRANSFER_VOLUME", null, null, "Transfer volume",
                null, null, null, true, volumeDomain));
        var volumeReference = measurementReferences.resolve(volumeMetric.getId(), volumeUnit.getId(), true);
        var metric = persist(new AnalyticsMetricValue(1, REVIEW, null, d("8.50"), null, "STANDARD", d("288.15"),
                d("101325"), volumeUnit.getId(), analyticsRun, volumeReference));
        var insight = persist(new AnalyticsInsight(1, "ANOMALY", "Synthetic insight", "Fixture explanation",
                d("0.25"), d("0.75"), END, "Synthetic evidence only", HASH, "PIPELINE_SEGMENT", 13L, 41L, 42L, 51L,
                analyticsRun));
        var register = persist(new RiskRegister("REG_01", "Synthetic register", null, START, 1L, 2L));
        var matrix = persist(new RiskMatrix("MX_01", "Synthetic matrix", null, START, 1L, 2L));
        var matrixVersion = persist(new RiskMatrixVersion(1, "METHOD", "v1", HASH, START, END, START, 14L, 2L, 3L,
                61L, matrix));
        var cell = persist(new RiskMatrixCell(1, 2, "FIXTURE_RATING", 1, "Synthetic criteria", matrixVersion));
        var assessment = persist(new RiskAssessment("RA_01", 1, "BASELINE", "PIPELINE_SEGMENT", REVIEW,
                "Synthetic baseline", 41L, 42L, 2L, register, cell, null));
        var riskEvidence = persist(new RiskEvidenceLink(1, "INTEGRITY_ASSESSMENT", "Evidence-A", HASH, CAPTURE, 71L,
                15L, 2L, assessment));
        var treatment = persist(new RiskTreatmentAction(1, "Review synthetic record", CAPTURE, END, 2L, 1L, 81L,
                assessment));
        var decision = persist(new RiskDecision(1, "ACCEPT", "Synthetic workflow evidence", END, 3L, 62L,
                assessment));
        var model = persist(new SimulationModel("MODEL_01", "Synthetic model", null, START, 1L, 2L));
        var modelVersion = persist(new SimulationModelVersion(1, HASH, START, 42L, 16L, 2L, model));
        var scenario = persist(new SimulationScenario("SCN_01", "Synthetic scenario", null, START, 1L, 2L));
        var scenarioVersion = persist(new SimulationScenarioVersion(1, "STEADY", "Storage fixture", START, scenario,
                modelVersion));
        var assumption = persist(new SimulationScenarioAssumption(1, "SYNTHETIC", "Fixture inputs",
                "Persistence test", START, 2L, 16L, scenarioVersion));
        var pressureDomain = persist(new MeasurementDomain("PRESSURE", null, null, "Pressure"));
        var pressureUnit = persist(new MeasurementUnit("PA", null, null, "Pascal", "Pa", pressureDomain));
        var boundary = persist(new SimulationBoundaryCondition(1, "PRESSURE", d("500000"), null, "ABSOLUTE", null,
                null, null, 91L, pressureUnit.getId(), scenarioVersion, measurementReferences.resolveUnit(pressureUnit.getId(), true)));
        var snapshot = persist(new SimulationInputSnapshot("SNAP_01", HASH, CAPTURE, 17L, 2L, scenarioVersion));
        var input = persist(new SimulationInputReference(1, "TOPOLOGY_REVISION", "Rev-A", HASH, 42L, 18L, snapshot));
        var run = persist(new SimulationRun("SIM_01", "SUCCEEDED", CAPTURE, CAPTURE, END, null, "trace-s",
                "SYNTHETIC", "v1", 2L, snapshot));
        var result = persist(new SimulationResult(HASH, "application/json", END, "Storage fixture", 19L, 2L, run));
        var finding = persist(new SimulationValidationFinding(1, "FIXTURE_CHECK", "v1", "INCONCLUSIVE",
                "Synthetic record", END, HASH, 20L, 3L, result));
        var caseDistinctInput = persist(new SimulationInputReference(2, "TOPOLOGY_REVISION",
                "rev-a", HASH, 42L, 18L, snapshot));

        entityManager.flush();
        entityManager.clear();
        assertThat(entityManager.find(AnalyticsDataset.class, dataset.getId())).isNotNull();
        assertThat(entityManager.find(AnalyticsDatasetVersion.class, datasetVersion.getId())).isNotNull();
        assertThat(entityManager.find(AnalyticsDatasetSource.class, datasetSource.getId())).isNotNull();
        assertThat(entityManager.find(AnalyticsDefinition.class, definition.getId())).isNotNull();
        assertThat(entityManager.find(AnalyticsDefinitionVersion.class, definitionVersion.getId())).isNotNull();
        assertThat(entityManager.find(AnalyticsRun.class, analyticsRun.getId())).isNotNull();
        assertThat(entityManager.find(AnalyticsMetricValue.class, metric.getId())).isNotNull();
        assertThat(entityManager.find(AnalyticsInsight.class, insight.getId())).isNotNull();
        assertThat(entityManager.find(RiskRegister.class, register.getId())).isNotNull();
        assertThat(entityManager.find(RiskMatrix.class, matrix.getId())).isNotNull();
        assertThat(entityManager.find(RiskMatrixVersion.class, matrixVersion.getId())).isNotNull();
        assertThat(entityManager.find(RiskMatrixCell.class, cell.getId())).isNotNull();
        assertThat(entityManager.find(RiskAssessment.class, assessment.getId())).isNotNull();
        assertThat(entityManager.find(RiskEvidenceLink.class, riskEvidence.getId())).isNotNull();
        assertThat(entityManager.find(RiskTreatmentAction.class, treatment.getId())).isNotNull();
        assertThat(entityManager.find(RiskDecision.class, decision.getId())).isNotNull();
        assertThat(entityManager.find(SimulationModel.class, model.getId())).isNotNull();
        assertThat(entityManager.find(SimulationModelVersion.class, modelVersion.getId())).isNotNull();
        assertThat(entityManager.find(SimulationScenario.class, scenario.getId())).isNotNull();
        assertThat(entityManager.find(SimulationScenarioVersion.class, scenarioVersion.getId())).isNotNull();
        assertThat(entityManager.find(SimulationScenarioAssumption.class, assumption.getId())).isNotNull();
        assertThat(entityManager.find(SimulationBoundaryCondition.class, boundary.getId())).isNotNull();
        assertThat(entityManager.find(SimulationInputSnapshot.class, snapshot.getId())).isNotNull();
        assertThat(entityManager.find(SimulationInputReference.class, input.getId())).isNotNull();
        assertThat(entityManager.find(SimulationRun.class, run.getId())).isNotNull();
        assertThat(entityManager.find(SimulationResult.class, result.getId())).isNotNull();
        assertThat(entityManager.find(SimulationValidationFinding.class, finding.getId())).isNotNull();
        assertThat(entityManager.find(AnalyticsDatasetSource.class, datasetSource.getId())
                .getAnalyticsDatasetVersion().getId()).isEqualTo(datasetVersion.getId());
        assertThat(entityManager.find(AnalyticsMetricValue.class, metric.getId()).getMeasurementMetricId()).isEqualTo(volumeMetric.getId());
        assertThat(entityManager.find(AnalyticsMetricValue.class, metric.getId()).getMetricCode()).isNull();
        assertThat(entityManager.find(SimulationBoundaryCondition.class, boundary.getId()).getMeasurementUnitId()).isEqualTo(pressureUnit.getId());
        assertThat(entityManager.find(AnalyticsMetricValue.class, metric.getId()).getNumericValue())
                .isEqualByComparingTo(d("8.50"));
        assertThat(entityManager.find(RiskAssessment.class, assessment.getId()).getRiskMatrixCell().getId())
                .isEqualTo(cell.getId());
        assertThat(entityManager.find(RiskDecision.class, decision.getId()).getWorkflowInstanceId()).isEqualTo(62L);
        assertThat(entityManager.find(SimulationInputReference.class, input.getId()).getSourceRevisionKey())
                .isEqualTo("Rev-A");
        assertThat(entityManager.find(SimulationInputReference.class, caseDistinctInput.getId()).getSourceRevisionKey())
                .isEqualTo("rev-a");
        assertThat(entityManager.find(SimulationResult.class, result.getId()).getSimulationRun()
                .getSimulationInputSnapshot().getId()).isEqualTo(snapshot.getId());
        assertThat(entityManager.find(SimulationValidationFinding.class, finding.getId()).getOutcomeCode())
                .isEqualTo("INCONCLUSIVE");
    }

    @Test
    void rejectsDuplicateVersionCellAndInputCoordinates() {
        var tx = new TransactionTemplate(transactions);
        assertThatThrownBy(() -> tx.executeWithoutResult(status -> {
            var model = persist(new SimulationModel("DUP_MODEL", "Model", null, START, 1L, 2L));
            persist(new SimulationModelVersion(1, HASH, START, 42L, 16L, 2L, model));
            jdbc.update("""
                    INSERT INTO T_60_03_02 (F_01,F_02,F_03,F_04,F_05,F_06,F_07) VALUES (?,?,?,?,?,?,?)
                    """, 1, HASH, java.sql.Timestamp.from(START), 42L, 16L, 2L, model.getId());
        })).isInstanceOf(DataIntegrityViolationException.class).hasMessageContaining("T_60_03_02_UK_01");

        assertThatThrownBy(() -> tx.executeWithoutResult(status -> {
            var matrix = persist(new RiskMatrix("DUP_MATRIX", "Matrix", null, START, 1L, 2L));
            var version = persist(new RiskMatrixVersion(1, "METHOD", "v1", HASH, START,
                    END, START, 14L, 2L, 3L, 61L, matrix));
            persist(new RiskMatrixCell(1, 2, "FIXTURE_RATING", 1, "Criteria", version));
            jdbc.update("""
                    INSERT INTO T_60_02_04 (F_01,F_02,F_03,F_04,F_05,F_06) VALUES (?,?,?,?,?,?)
                    """, 1, 2, "OTHER", 2, "Duplicate cell", version.getId());
        })).isInstanceOf(DataIntegrityViolationException.class).hasMessageContaining("T_60_02_04_UK_01");

        assertThatThrownBy(() -> tx.executeWithoutResult(status -> {
            var model = persist(new SimulationModel("DUP_MODEL", "Model", null, START, 1L, 2L));
            var modelVersion = persist(new SimulationModelVersion(1, HASH, START, 42L, 16L, 2L, model));
            var scenario = persist(new SimulationScenario("DUP_SCENARIO", "Scenario", null, START, 1L, 2L));
            var version = persist(new SimulationScenarioVersion(1, "STEADY", "Fixture", START, scenario, modelVersion));
            var snapshot = persist(new SimulationInputSnapshot("DUP_SNAPSHOT", HASH, CAPTURE, 17L, 2L, version));
            persist(new SimulationInputReference(1, "TOPOLOGY_REVISION", "Rev-A", HASH, 42L, 18L, snapshot));
            jdbc.update("""
                    INSERT INTO T_60_03_08 (F_01,F_02,F_03,F_04,F_05,F_06,F_07) VALUES (?,?,?,?,?,?,?)
                    """, 2, "TOPOLOGY_REVISION", "Rev-A", HASH, 42L, 18L, snapshot.getId());
        })).isInstanceOf(DataIntegrityViolationException.class).hasMessageContaining("T_60_03_08_UK_02");
    }

    @Test
    void rejectsDanglingResultRun() {
        var tx = new TransactionTemplate(transactions);
        assertThatThrownBy(() -> tx.executeWithoutResult(status -> jdbc.update("""
                INSERT INTO T_60_03_10 (F_01,F_02,F_03,F_05,F_06,F_07) VALUES (?,?,?,?,?,?)
                """, HASH, "application/json", java.sql.Timestamp.from(END), 19L, 2L, Long.MAX_VALUE)))
                .isInstanceOf(DataIntegrityViolationException.class).hasMessageContaining("T_60_03_10_FK_01");
    }

    private <T> T persist(T model) {
        entityManager.persist(model);
        entityManager.flush();
        return model;
    }

    private static BigDecimal d(String value) {
        return new BigDecimal(value);
    }
}
