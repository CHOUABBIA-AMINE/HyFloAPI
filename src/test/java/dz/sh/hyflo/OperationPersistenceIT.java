package dz.sh.hyflo;

import dz.sh.hyflo.modules.operation.telemetry.domain.model.ReadingSourceNature;
import dz.sh.hyflo.modules.operation.telemetry.domain.model.DataSource;
import dz.sh.hyflo.modules.operation.telemetry.domain.model.ReadingSlot;
import dz.sh.hyflo.modules.operation.telemetry.domain.model.QualityFlag;
import dz.sh.hyflo.modules.operation.telemetry.domain.model.ValidationStatus;
import dz.sh.hyflo.modules.foundation.reference.domain.model.OperationType;
import dz.sh.hyflo.modules.foundation.reference.contract.MeasurementReference;
import dz.sh.hyflo.modules.foundation.reference.domain.model.MeasurementDomain;
import dz.sh.hyflo.modules.foundation.reference.domain.model.MeasurementUnit;
import dz.sh.hyflo.modules.foundation.reference.application.service.MeasurementReferenceService;
import dz.sh.hyflo.modules.foundation.reference.domain.model.MeasurementMetric;
import dz.sh.hyflo.modules.operation.telemetry.domain.model.TelemetryPoint;
import dz.sh.hyflo.modules.operation.telemetry.domain.model.TelemetryPointBinding;
import dz.sh.hyflo.modules.operation.telemetry.domain.model.TelemetryIngestionBatch;
import dz.sh.hyflo.modules.operation.telemetry.domain.model.TelemetryReading;
import dz.sh.hyflo.modules.operation.telemetry.domain.model.TelemetryQualityAssessment;
import dz.sh.hyflo.modules.operation.telemetry.domain.model.TrustedTelemetryReading;
import dz.sh.hyflo.modules.operation.monitoring.domain.model.MonitoringSeverity;
import dz.sh.hyflo.modules.operation.monitoring.domain.model.MonitoringOutcome;
import dz.sh.hyflo.modules.operation.monitoring.domain.model.MonitoringRule;
import dz.sh.hyflo.modules.operation.monitoring.domain.model.MonitoringThreshold;
import dz.sh.hyflo.modules.operation.monitoring.domain.model.MonitoringEvaluation;
import dz.sh.hyflo.modules.operation.monitoring.domain.model.PlanActualDeviation;
import dz.sh.hyflo.modules.operation.monitoring.domain.model.OperationalState;
import dz.sh.hyflo.modules.operation.monitoring.domain.model.MonitoringAlertCandidate;
import dz.sh.hyflo.modules.operation.planning.domain.model.PlanStatus;
import dz.sh.hyflo.modules.operation.planning.domain.model.PlanningPeriod;
import dz.sh.hyflo.modules.operation.planning.domain.model.OperationalPlan;
import dz.sh.hyflo.modules.operation.planning.domain.model.PlanRevision;
import dz.sh.hyflo.modules.operation.planning.domain.model.PlanTarget;
import dz.sh.hyflo.modules.operation.planning.domain.model.PlanConstraint;
import dz.sh.hyflo.modules.operation.planning.domain.model.Nomination;
import dz.sh.hyflo.modules.operation.planning.domain.model.ForecastSeries;
import dz.sh.hyflo.modules.operation.planning.domain.model.ForecastPoint;
import dz.sh.hyflo.modules.operation.custody.domain.model.CustodyStatus;
import dz.sh.hyflo.modules.operation.custody.domain.model.CustodyDirection;
import dz.sh.hyflo.modules.operation.custody.domain.model.CustodyTransferPoint;
import dz.sh.hyflo.modules.operation.custody.domain.model.CustodyAgreement;
import dz.sh.hyflo.modules.operation.custody.domain.model.CustodyAgreementParty;
import dz.sh.hyflo.modules.operation.custody.domain.model.CustodyMeteringSystem;
import dz.sh.hyflo.modules.operation.custody.domain.model.CustodyMeasurementPeriod;
import dz.sh.hyflo.modules.operation.custody.domain.model.CustodyMeasurementSnapshot;
import dz.sh.hyflo.modules.operation.custody.domain.model.CustodyQuantityCalculation;
import dz.sh.hyflo.modules.operation.custody.domain.model.CustodyTransferTicket;
import dz.sh.hyflo.modules.operation.custody.domain.model.CustodyTicketLine;
import dz.sh.hyflo.modules.operation.custody.domain.model.CustodyReconciliation;
import dz.sh.hyflo.modules.operation.custody.domain.model.CustodyDiscrepancy;
import dz.sh.hyflo.modules.operation.custody.domain.model.CustodyQualitySample;
import dz.sh.hyflo.modules.operation.documents.domain.model.DocumentType;
import dz.sh.hyflo.modules.operation.documents.domain.model.DocumentClassification;
import dz.sh.hyflo.modules.operation.documents.domain.model.DocumentStatus;
import dz.sh.hyflo.modules.operation.documents.domain.model.Document;
import dz.sh.hyflo.modules.operation.documents.domain.model.DocumentVersion;
import dz.sh.hyflo.modules.operation.documents.domain.model.DocumentTargetLink;
import dz.sh.hyflo.modules.operation.reporting.domain.model.ReportStatus;
import dz.sh.hyflo.modules.operation.reporting.domain.model.ReportDefinition;
import dz.sh.hyflo.modules.operation.reporting.domain.model.ReportDefinitionRevision;
import dz.sh.hyflo.modules.operation.reporting.domain.model.ReportParameterDefinition;
import dz.sh.hyflo.modules.operation.reporting.domain.model.ReportRequest;
import dz.sh.hyflo.modules.operation.reporting.domain.model.ReportParameterValue;
import dz.sh.hyflo.modules.operation.reporting.domain.model.ReportRun;
import dz.sh.hyflo.modules.operation.reporting.domain.model.ReportInputSnapshot;
import dz.sh.hyflo.modules.operation.reporting.domain.model.ReportOutputArtifact;
import dz.sh.hyflo.modules.coordination.audit.domain.model.AuditEvent;
import dz.sh.hyflo.modules.engineering.topology.domain.model.OperationalStatus;
import dz.sh.hyflo.modules.engineering.topology.domain.model.Pipeline;
import dz.sh.hyflo.modules.engineering.topology.domain.model.PipelineSegment;
import dz.sh.hyflo.modules.engineering.topology.domain.model.PipelineSystem;
import dz.sh.hyflo.modules.engineering.topology.domain.model.PipelineSystemType;
import dz.sh.hyflo.modules.engineering.topology.domain.model.PipelineType;
import dz.sh.hyflo.modules.foundation.identity.domain.model.AuthorizationScope;
import dz.sh.hyflo.modules.foundation.identity.domain.model.IdentityProvider;
import dz.sh.hyflo.modules.foundation.identity.domain.model.Role;
import dz.sh.hyflo.modules.foundation.identity.domain.model.User;
import dz.sh.hyflo.modules.foundation.identity.domain.model.UserRoleGrant;
import dz.sh.hyflo.modules.foundation.identity.domain.model.UserStatus;
import dz.sh.hyflo.modules.foundation.identity.domain.model.UserType;
import dz.sh.hyflo.modules.intelligence.analytics.application.service.AnalyticsRunProvenanceService;
import dz.sh.hyflo.modules.intelligence.analytics.domain.model.AnalyticsDataset;
import dz.sh.hyflo.modules.intelligence.analytics.domain.model.AnalyticsDatasetVersion;
import dz.sh.hyflo.modules.intelligence.analytics.domain.model.AnalyticsDefinition;
import dz.sh.hyflo.modules.intelligence.analytics.domain.model.AnalyticsDefinitionVersion;
import dz.sh.hyflo.modules.intelligence.analytics.domain.model.AnalyticsRun;
import dz.sh.hyflo.modules.operation.planning.application.service.ForecastSeriesRegistrationService;
import dz.sh.hyflo.modules.foundation.infra.domain.model.File;
import jakarta.persistence.Column;
import jakarta.persistence.EntityManager;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Map;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.HexFormat;
import java.util.List;
import org.springframework.dao.DataAccessException;
import org.springframework.transaction.IllegalTransactionStateException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.repository.support.Repositories;
import org.springframework.jdbc.UncategorizedSQLException;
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
class OperationPersistenceIT {
    private static final LocalDate DAY = LocalDate.of(2026, 11, 29);
    private static final Instant NOW = Instant.parse("2026-11-29T08:00:00Z");
    private static final Instant END = NOW.plusSeconds(3600);
    private static BigDecimal d(String value) { return new BigDecimal(value); }
    private static final Map<Class<?>, String> TABLES = Map.ofEntries(
        Map.entry(ReadingSourceNature.class, "T_40_01_01"),
        Map.entry(DataSource.class, "T_40_01_02"),
        Map.entry(ReadingSlot.class, "T_40_01_03"),
        Map.entry(QualityFlag.class, "T_40_01_04"),
        Map.entry(ValidationStatus.class, "T_40_01_05"),
        Map.entry(TelemetryPoint.class, "T_40_01_08"),
        Map.entry(TelemetryPointBinding.class, "T_40_01_09"),
        Map.entry(TelemetryIngestionBatch.class, "T_40_01_10"),
        Map.entry(TelemetryReading.class, "T_40_01_11"),
        Map.entry(TelemetryQualityAssessment.class, "T_40_01_12"),
        Map.entry(TrustedTelemetryReading.class, "T_40_01_13"),
        Map.entry(MonitoringSeverity.class, "T_40_02_01"),
        Map.entry(MonitoringOutcome.class, "T_40_02_02"),
        Map.entry(MonitoringRule.class, "T_40_02_03"),
        Map.entry(MonitoringThreshold.class, "T_40_02_04"),
        Map.entry(MonitoringEvaluation.class, "T_40_02_05"),
        Map.entry(PlanActualDeviation.class, "T_40_02_06"),
        Map.entry(OperationalState.class, "T_40_02_07"),
        Map.entry(MonitoringAlertCandidate.class, "T_40_02_08"),
        Map.entry(PlanStatus.class, "T_40_03_01"),
        Map.entry(PlanningPeriod.class, "T_40_03_02"),
        Map.entry(OperationalPlan.class, "T_40_03_03"),
        Map.entry(PlanRevision.class, "T_40_03_04"),
        Map.entry(PlanTarget.class, "T_40_03_05"),
        Map.entry(PlanConstraint.class, "T_40_03_06"),
        Map.entry(Nomination.class, "T_40_03_07"),
        Map.entry(ForecastSeries.class, "T_40_03_08"),
        Map.entry(ForecastPoint.class, "T_40_03_09"),
        Map.entry(CustodyStatus.class, "T_40_04_01"),
        Map.entry(CustodyDirection.class, "T_40_04_02"),
        Map.entry(CustodyTransferPoint.class, "T_40_04_03"),
        Map.entry(CustodyAgreement.class, "T_40_04_04"),
        Map.entry(CustodyAgreementParty.class, "T_40_04_05"),
        Map.entry(CustodyMeteringSystem.class, "T_40_04_06"),
        Map.entry(CustodyMeasurementPeriod.class, "T_40_04_07"),
        Map.entry(CustodyMeasurementSnapshot.class, "T_40_04_08"),
        Map.entry(CustodyQuantityCalculation.class, "T_40_04_09"),
        Map.entry(CustodyTransferTicket.class, "T_40_04_10"),
        Map.entry(CustodyTicketLine.class, "T_40_04_11"),
        Map.entry(CustodyReconciliation.class, "T_40_04_12"),
        Map.entry(CustodyDiscrepancy.class, "T_40_04_13"),
        Map.entry(CustodyQualitySample.class, "T_40_04_14"),
        Map.entry(DocumentType.class, "T_40_05_01"),
        Map.entry(DocumentClassification.class, "T_40_05_02"),
        Map.entry(DocumentStatus.class, "T_40_05_03"),
        Map.entry(Document.class, "T_40_05_04"),
        Map.entry(DocumentVersion.class, "T_40_05_05"),
        Map.entry(DocumentTargetLink.class, "T_40_05_06"),
        Map.entry(ReportStatus.class, "T_40_06_01"),
        Map.entry(ReportDefinition.class, "T_40_06_02"),
        Map.entry(ReportDefinitionRevision.class, "T_40_06_03"),
        Map.entry(ReportParameterDefinition.class, "T_40_06_04"),
        Map.entry(ReportRequest.class, "T_40_06_05"),
        Map.entry(ReportParameterValue.class, "T_40_06_06"),
        Map.entry(ReportRun.class, "T_40_06_07"),
        Map.entry(ReportInputSnapshot.class, "T_40_06_08"),
        Map.entry(ReportOutputArtifact.class, "T_40_06_09")
    );

    @SuppressWarnings("resource")
    @Container
    static final MySQLContainer MYSQL = new MySQLContainer("mysql:8.4")
            .withDatabaseName("hyflo_operation_test")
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

    @Autowired
    ForecastSeriesRegistrationService forecastRegistration;

    @Autowired
    AnalyticsRunProvenanceService analyticsProvenance;

    @Test
    void mapsEveryOperationTableConstraintAndOwnerRepository() {
        var metamodel = entityManager.getMetamodel().getEntities().stream()
                .<Class<?>>map(entity -> entity.getJavaType())
                .filter(type -> type.getPackageName().startsWith("dz.sh.hyflo.modules.operation."))
                .toList();
        assertThat(metamodel).containsExactlyInAnyOrderElementsOf(TABLES.keySet());
        assertThat(metamodel).hasSize(57);
        assertThat(entityManager.getMetamodel().getEntities().stream()
                .filter(entity -> entity.getJavaType().getPackageName().startsWith("dz.sh.hyflo.modules.")).count()).isEqualTo(229L);
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM information_schema.TABLES WHERE TABLE_SCHEMA=DATABASE() AND BINARY TABLE_NAME IN ('T_40_01_06','T_40_01_07')", Long.class)).isZero();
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
        if (model == TelemetryPoint.class) foreignKeys.add("T_40_01_08_FK_01:F_09:T_10_03_12:F_00:NO");
        if (model == TelemetryReading.class) foreignKeys.add("T_40_01_11_FK_01:F_23:T_10_03_11:F_00:YES");
        if (model == ForecastSeries.class) foreignKeys.add("T_40_03_08_FK_02:F_09:T_60_01_06:F_00:YES");
        for (int i = 0; i < columns.size(); i++) {
            assertThat(columns.get(i)).isEqualTo(String.format(java.util.Locale.ROOT, "F_%02d", i));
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
    void roundTripsAllOperationModelsUsingSyntheticEvidence() {
        var readingSourceNature = new ReadingSourceNature("SYNTHETIC_READINGSOURCENATURE", null, null, "Synthetic ReadingSourceNature", null, null, null, true);
        entityManager.persist(readingSourceNature);
        var dataSource = new DataSource("SYNTHETIC_DATASOURCE", null, null, "Synthetic DataSource", null, null, null, true, 1L, null, readingSourceNature);
        entityManager.persist(dataSource);
        var readingSlot = new ReadingSlot("SYNTHETIC_READINGSLOT", null, null, "Synthetic ReadingSlot", LocalTime.MIDNIGHT, LocalTime.NOON, 1, true);
        entityManager.persist(readingSlot);
        var qualityFlag = new QualityFlag("SYNTHETIC_QUALITYFLAG", null, null, "Synthetic QualityFlag", null, null, null, true, "SYNTHETIC_QUALITYFLAG");
        entityManager.persist(qualityFlag);
        var validationStatus = new ValidationStatus("SYNTHETIC_VALIDATIONSTATUS", null, null, "Synthetic ValidationStatus", null, null, null, true);
        entityManager.persist(validationStatus);
        var operationType = new OperationType("SYNTHETIC_OPERATIONTYPE", null, null, "Synthetic OperationType", null, null, null, true);
        entityManager.persist(operationType);
        var pressureDomain = new MeasurementDomain("PRESSURE", null, null, "Pressure");
        entityManager.persist(pressureDomain);
        var pressureUnit = new MeasurementUnit("BAR", null, null, "Bar", "bar", pressureDomain);
        entityManager.persist(pressureUnit);
        var pascalUnit = new MeasurementUnit("PA", null, null, "Pascal", "Pa", pressureDomain);
        entityManager.persist(pascalUnit);
        var measurementMetric = new MeasurementMetric("SYNTHETIC_MEASUREMENTMETRIC", null, null,
                "Synthetic pressure metric", null, null, null, true, pressureDomain);
        entityManager.persist(measurementMetric);
        var lengthDomain = new MeasurementDomain("LENGTH", null, null, "Length");
        entityManager.persist(lengthDomain);
        var lengthUnit = new MeasurementUnit("MM", null, null, "Millimetre", "mm", lengthDomain);
        entityManager.persist(lengthUnit);
        var lengthMetric = new MeasurementMetric("SYNTHETIC_LENGTH", null, null, "Length metric",
                null, null, null, true, lengthDomain);
        entityManager.persist(lengthMetric);
        var volumeDomain = new MeasurementDomain("VOLUME", null, null, "Volume");
        entityManager.persist(volumeDomain);
        var volumeUnit = new MeasurementUnit("M3", null, null, "Cubic metre", "m3", volumeDomain);
        entityManager.persist(volumeUnit);
        var volumeMetric = new MeasurementMetric("SYNTHETIC_VOLUME", null, null, "Volume metric",
                null, null, null, true, volumeDomain);
        entityManager.persist(volumeMetric);
        entityManager.flush();
        var measurementReference = measurementReferences.resolve(measurementMetric.getId(), pressureUnit.getId(), true);
        var lengthReference = measurementReferences.resolve(lengthMetric.getId(), lengthUnit.getId(), true);
        var volumeReference = measurementReferences.resolve(volumeMetric.getId(), volumeUnit.getId(), true);
        assertThatThrownBy(() -> measurementReferences.resolve(measurementMetric.getId(), lengthUnit.getId(), true))
                .isInstanceOf(IllegalArgumentException.class);
        assertThat(MeasurementReference.convertPressure(d("1"), measurementReference.unit(),
                measurementReferences.resolveUnit(pascalUnit.getId(), true), "ABSOLUTE")).isEqualByComparingTo(d("100000"));
        var telemetryPoint = new TelemetryPoint("SYNTHETIC_TELEMETRYPOINT", null, null, "Synthetic TelemetryPoint", "NUMERIC", 60, true, pressureUnit.getId(), measurementReference);
        entityManager.persist(telemetryPoint);
        var telemetryPointBinding = new TelemetryPointBinding("PIPELINE", NOW, END, 1L, null, telemetryPoint, dataSource);
        entityManager.persist(telemetryPointBinding);
        var telemetryIngestionBatch = new TelemetryIngestionBatch("batch-1", NOW, NOW.plusSeconds(300), 1, 1, 0, 0, 0, null, dataSource);
        entityManager.persist(telemetryIngestionBatch);
        var telemetryReading = new TelemetryReading(DAY, NOW.plusSeconds(60), NOW.plusSeconds(90), NOW.plusSeconds(120), NOW, END, null, "reading-1", d("12"), null, null, "ABSOLUTE", null, null, null, null, null, null, pressureUnit.getId(), null, 1L, 1L, telemetryPointBinding, telemetryIngestionBatch, readingSlot, qualityFlag, operationType.getId(), null, measurementReference);
        entityManager.persist(telemetryReading);
        var optionalOperationReading = new TelemetryReading(DAY, NOW.plusSeconds(60), NOW.plusSeconds(90), NOW.plusSeconds(120),
                NOW, END, null, "reading-no-operation", d("12"), null, null, "ABSOLUTE", null, null, null,
                null, null, null, pressureUnit.getId(), null, 1L, 1L, telemetryPointBinding, telemetryIngestionBatch,
                readingSlot, qualityFlag, null, null, measurementReference);
        entityManager.persist(optionalOperationReading);
        var telemetryQualityAssessment = new TelemetryQualityAssessment(NOW.plusSeconds(130), NOW.plusSeconds(150), null, 1L, null, 1L, telemetryReading, validationStatus, qualityFlag);
        entityManager.persist(telemetryQualityAssessment);
        var trustedTelemetryReading = new TrustedTelemetryReading(NOW.plusSeconds(180), d("12"), null, null, "ABSOLUTE", null, null, null, pressureUnit.getId(), telemetryReading, telemetryQualityAssessment);
        entityManager.persist(trustedTelemetryReading);

        var volumePoint = new TelemetryPoint("SYNTHETIC_STANDARD_POINT", null, null, "Standard volume",
                "NUMERIC", 60, true, volumeUnit.getId(), volumeReference);
        entityManager.persist(volumePoint);
        var volumeBinding = new TelemetryPointBinding("PIPELINE", NOW, END, 1L, null, volumePoint, dataSource);
        entityManager.persist(volumeBinding);
        var volumeReading = new TelemetryReading(DAY, NOW.plusSeconds(60), NOW.plusSeconds(90),
                NOW.plusSeconds(120), NOW, END, null, "standard-volume", d("98.25"), null, null,
                null, "STANDARD", d("288.15"), d("1.01325"), null, null, null, volumeUnit.getId(), null,
                1L, 1L, volumeBinding, telemetryIngestionBatch, readingSlot, qualityFlag, null, null, volumeReference);
        entityManager.persist(volumeReading);
        var volumeAssessment = new TelemetryQualityAssessment(NOW.plusSeconds(130), NOW.plusSeconds(150),
                "Synthetic standard-volume assessment", 2L, 3L, null, volumeReading, validationStatus, qualityFlag);
        entityManager.persist(volumeAssessment);
        var trustedVolume = new TrustedTelemetryReading(NOW.plusSeconds(180), d("98.25"), null, null, null,
                "STANDARD", d("288.15"), d("1.01325"), volumeUnit.getId(), volumeReading, volumeAssessment);
        entityManager.persist(trustedVolume);
        var monitoringSeverity = new MonitoringSeverity("SYNTHETIC_MONITORINGSEVERITY", null, null, "Synthetic MonitoringSeverity", null, null, null, true);
        entityManager.persist(monitoringSeverity);
        var monitoringOutcome = new MonitoringOutcome("SYNTHETIC_MONITORINGOUTCOME", null, null, "Synthetic MonitoringOutcome", null, null, null, true);
        entityManager.persist(monitoringOutcome);
        var monitoringRule = new MonitoringRule("SYNTHETIC_MONITORINGRULE", null, null, "Synthetic MonitoringRule", "SYNTHETIC_MONITORINGRULE", null, true, 1L, 1L, null, measurementReference.metric());
        entityManager.persist(monitoringRule);
        var monitoringThreshold = new MonitoringThreshold(1, d("5"), d("15"), d("1"), "ABSOLUTE", null, null, null, NOW, END, pressureUnit.getId(), monitoringRule, monitoringSeverity);
        entityManager.persist(monitoringThreshold);
        var monitoringEvaluation = new MonitoringEvaluation(NOW.plusSeconds(200), NOW.plusSeconds(60), d("12"), "ABSOLUTE", null, null, null, "evaluation-1", pressureUnit.getId(), 1L, 1L, monitoringThreshold, monitoringOutcome);
        entityManager.persist(monitoringEvaluation);
        var planActualDeviation = new PlanActualDeviation(NOW.plusSeconds(210), d("12"), d("10"), d("2"), d("20"), null, "PLAN", pressureUnit.getId(), 1L, 1L, monitoringEvaluation, monitoringSeverity);
        entityManager.persist(planActualDeviation);
        var operationalState = new OperationalState(NOW.plusSeconds(220), "SYNTHETIC_OPERATIONALSTATE", 1L, null, monitoringEvaluation, monitoringOutcome);
        entityManager.persist(operationalState);
        var monitoringAlertCandidate = new MonitoringAlertCandidate("SYNTHETIC_MONITORINGALERTCANDIDATE", NOW.plusSeconds(230), END, "Synthetic summary", monitoringEvaluation, planActualDeviation, monitoringSeverity);
        entityManager.persist(monitoringAlertCandidate);
        var planStatus = new PlanStatus("SYNTHETIC_PLANSTATUS", null, null, "Synthetic PlanStatus", null, null, null, true);
        entityManager.persist(planStatus);
        var planningPeriod = new PlanningPeriod("SYNTHETIC_PLANNINGPERIOD", null, null, "Synthetic PlanningPeriod", NOW, END, "Africa/Algiers", 1L);
        entityManager.persist(planningPeriod);
        var operationalPlan = new OperationalPlan("SYNTHETIC_OPERATIONALPLAN", null, null, "Synthetic OperationalPlan", "SYNTHETIC_OPERATIONALPLAN", NOW, null, 1L, 1L, 1L, planningPeriod);
        entityManager.persist(operationalPlan);
        var planRevision = new PlanRevision(1, null, null, null, NOW, NOW.plusSeconds(1), NOW.plusSeconds(2), 1L, 1L, 2L, 1L, operationalPlan, planStatus, null);
        entityManager.persist(planRevision);
        var planTarget = new PlanTarget("SYNTHETIC_PLANTARGET", null, d("10"), d("1"), d("1"), NOW, END, "ABSOLUTE", null, null, null, 1L, null, pressureUnit.getId(), planRevision, measurementReference);
        entityManager.persist(planTarget);
        var planConstraint = new PlanConstraint("SYNTHETIC_PLANCONSTRAINT", "SYNTHETIC_PLANCONSTRAINT", "Synthetic description", d("5"), d("15"), true, NOW, END, 1L, 1L, planRevision);
        entityManager.persist(planConstraint);
        var nomination = new Nomination("SYNTHETIC_NOMINATION", NOW, END, d("100"), d("10"), null, "NODE", "NODE", d("288.15"), d("1.01325"), 1L, 1L, 2L, 1L, 2L, 1L, null, planRevision);
        entityManager.persist(nomination);
        var forecastSeries = new ForecastSeries("SYNTHETIC_FORECASTSERIES", "PIPELINE", NOW.minusSeconds(120), "SYNTHETIC_FORECASTSERIES", 1L, null, null, null, null, planningPeriod);
        entityManager.persist(forecastSeries);
        var forecastPoint = new ForecastPoint(NOW.minusSeconds(60), NOW, END, d("10"), d("11"), "Synthetic adjustment", d("0.8"), d("12"), d("0.9"), 1L, 1L, 1L, forecastSeries);
        entityManager.persist(forecastPoint);
        var custodyStatus = new CustodyStatus("AGREEMENT", "SYNTHETIC_CUSTODYSTATUS", null, null, "Synthetic CustodyStatus", null, null, null, true);
        entityManager.persist(custodyStatus);
        var periodStatus = new CustodyStatus("PERIOD", "SYNTHETIC_CUSTODYSTATUS", null, null, "Synthetic CustodyStatus", null, null, null, true);
        entityManager.persist(periodStatus);
        var ticketStatus = new CustodyStatus("TICKET", "SYNTHETIC_CUSTODYSTATUS", null, null, "Synthetic CustodyStatus", null, null, null, true);
        entityManager.persist(ticketStatus);
        var reconciliationStatus = new CustodyStatus("RECONCILIATION", "SYNTHETIC_CUSTODYSTATUS", null, null, "Synthetic CustodyStatus", null, null, null, true);
        entityManager.persist(reconciliationStatus);
        var discrepancyStatus = new CustodyStatus("DISCREPANCY", "SYNTHETIC_CUSTODYSTATUS", null, null, "Synthetic CustodyStatus", null, null, null, true);
        entityManager.persist(discrepancyStatus);
        var custodyDirection = new CustodyDirection("SYNTHETIC_CUSTODYDIRECTION", null, null, "Synthetic CustodyDirection", null, null, null, true);
        entityManager.persist(custodyDirection);
        var custodyTransferPoint = new CustodyTransferPoint("SYNTHETIC_CUSTODYTRANSFERPOINT", null, null, "Synthetic CustodyTransferPoint", "SYNTHETIC_CUSTODYTRANSFERPOINT", NOW, END, 1L, 1L, 1L, custodyDirection);
        entityManager.persist(custodyTransferPoint);
        var custodyAgreement = new CustodyAgreement("Synthetic agreementNumber", "Synthetic title", null, NOW, END, null, 1L, custodyTransferPoint, custodyStatus);
        entityManager.persist(custodyAgreement);
        var custodyAgreementParty = new CustodyAgreementParty(NOW, END, 1L, 1L, custodyAgreement);
        entityManager.persist(custodyAgreementParty);
        var custodyMeteringSystem = new CustodyMeteringSystem("SYNTHETIC_CUSTODYMETERINGSYSTEM", "Synthetic name", NOW, END, 1L, null, custodyTransferPoint);
        entityManager.persist(custodyMeteringSystem);
        var custodyMeasurementPeriod = new CustodyMeasurementPeriod("SYNTHETIC_CUSTODYMEASUREMENTPERIOD", NOW, END, END, END.plusSeconds(1), 1L, 2L, 1L, custodyAgreement, periodStatus);
        entityManager.persist(custodyMeasurementPeriod);
        var custodyMeasurementSnapshot = new CustodyMeasurementSnapshot("SYNTHETIC_CUSTODYMEASUREMENTSNAPSHOT", NOW.plusSeconds(60), d("100"), d("98"), d("288.15"), d("1.01325"), true, "Synthetic qualityCodeSnapshot", 1L, 1L, 1L, custodyMeasurementPeriod, custodyMeteringSystem);
        entityManager.persist(custodyMeasurementSnapshot);
        var canonicalSnapshot = new CustodyMeasurementSnapshot(null, NOW.plusSeconds(60), d("100"), d("98"),
                d("288.15"), d("1.01325"), true, "Synthetic quality", volumeUnit.getId(), volumeUnit.getId(),
                trustedTelemetryReading.getId(), custodyMeasurementPeriod, custodyMeteringSystem,
                volumeReference, volumeReference, null, "STANDARD");
        entityManager.persist(canonicalSnapshot);
        var custodyQuantityCalculation = new CustodyQuantityCalculation("Synthetic calculationNumber", "SYNTHETIC_CUSTODYQUANTITYCALCULATION", END.plusSeconds(2), d("100"), d("98"), d("0.98"), d("288.15"), d("1.01325"), null, 1L, 1L, 1L, custodyMeasurementPeriod);
        entityManager.persist(custodyQuantityCalculation);
        var custodyTransferTicket = new CustodyTransferTicket("Synthetic ticketNumber", END.plusSeconds(3), END.plusSeconds(4), 1L, 2L, 1L, custodyMeasurementPeriod, custodyQuantityCalculation, ticketStatus);
        entityManager.persist(custodyTransferTicket);
        var custodyTicketLine = new CustodyTicketLine(1, d("98"), null, null, null, 1L, 1L, custodyTransferTicket);
        entityManager.persist(custodyTicketLine);
        var custodyReconciliation = new CustodyReconciliation("Synthetic reconciliationNumber", d("98"), d("100"), d("-2"), d("-2"), END.plusSeconds(5), END.plusSeconds(6), 1L, 1L, 2L, 1L, custodyMeasurementPeriod, reconciliationStatus);
        entityManager.persist(custodyReconciliation);
        var custodyDiscrepancy = new CustodyDiscrepancy("Synthetic discrepancyNumber", d("-2"), "Synthetic description", null, "Synthetic resolution", END.plusSeconds(7), END.plusSeconds(8), 1L, null, 1L, custodyReconciliation, discrepancyStatus);
        entityManager.persist(custodyDiscrepancy);
        var custodyQualitySample = new CustodyQualitySample("SYNTHETIC_CUSTODYQUALITYSAMPLE", NOW.plusSeconds(60), "SYNTHETIC_CUSTODYQUALITYSAMPLE", d("10"), 1L, null, 1L, custodyMeasurementPeriod);
        entityManager.persist(custodyQualitySample);
        var canonicalSample = new CustodyQualitySample("CANONICAL_SAMPLE", NOW.plusSeconds(60), null, d("10"),
                lengthUnit.getId(), null, 1L, custodyMeasurementPeriod, lengthReference);
        entityManager.persist(canonicalSample);
        var documentType = new DocumentType("SYNTHETIC_DOCUMENTTYPE", null, null, "Synthetic DocumentType", null, null, null, true);
        entityManager.persist(documentType);
        var documentClassification = new DocumentClassification("SYNTHETIC_DOCUMENTCLASSIFICATION", null, null, "Synthetic DocumentClassification", null, null, null, true);
        entityManager.persist(documentClassification);
        var documentStatus = new DocumentStatus("DOCUMENT", "SYNTHETIC_DOCUMENTSTATUS", null, null, "Synthetic DocumentStatus", null, null, null, true);
        entityManager.persist(documentStatus);
        var versionStatus = new DocumentStatus("VERSION", "SYNTHETIC_DOCUMENTSTATUS", null, null, "Synthetic DocumentStatus", null, null, null, true);
        entityManager.persist(versionStatus);
        var document = new Document("SYNTHETIC_DOCUMENT", null, null, "Synthetic Document", "Synthetic ownerModule", "SYNTHETIC_DOCUMENT", NOW, null, 1L, 1L, 1L, documentType, documentClassification, documentStatus);
        entityManager.persist(document);
        var documentVersion = new DocumentVersion(1, null, null, "Synthetic DocumentVersion", null, null, NOW, END, NOW.plusSeconds(1), NOW.plusSeconds(2), "a".repeat(64), 1L, null, 1L, 1L, 1L, document, versionStatus);
        entityManager.persist(documentVersion);
        var documentTargetLink = new DocumentTargetLink("Synthetic targetModule", "SYNTHETIC_DOCUMENTTARGETLINK", "SYNTHETIC_DOCUMENTTARGETLINK", true, NOW.plusSeconds(3), END, 1L, 1L, document, documentVersion);
        entityManager.persist(documentTargetLink);
        var reportStatus = new ReportStatus("REQUEST", "SYNTHETIC_REPORTSTATUS", null, null, "Synthetic ReportStatus", null, null, null, true);
        entityManager.persist(reportStatus);
        var runStatus = new ReportStatus("RUN", "SYNTHETIC_REPORTSTATUS", null, null, "Synthetic ReportStatus", null, null, null, true);
        entityManager.persist(runStatus);
        var reportDefinition = new ReportDefinition("SYNTHETIC_REPORTDEFINITION", null, null, "Synthetic ReportDefinition", null, "Synthetic ownerModule", true, 1L);
        entityManager.persist(reportDefinition);
        var reportDefinitionRevision = new ReportDefinitionRevision(1, "a".repeat(64), NOW, NOW.plusSeconds(1), null, true, true, 1L, 1L, reportDefinition);
        entityManager.persist(reportDefinitionRevision);
        var reportParameterDefinition = new ReportParameterDefinition("SYNTHETIC_REPORTPARAMETERDEFINITION", null, null, "Synthetic ReportParameterDefinition", "NUMERIC", true, 1, reportDefinitionRevision);
        entityManager.persist(reportParameterDefinition);
        String reportCorrelation = " Éx" + "r".repeat(156) + " ";
        var reportRequest = new ReportRequest("Synthetic purpose", reportCorrelation, NOW.plusSeconds(2), 1L, 1L, null, reportDefinitionRevision, reportStatus);
        entityManager.persist(reportRequest);
        var reportParameterValue = new ReportParameterValue(null, d("10"), null, null, null, reportRequest, reportParameterDefinition);
        entityManager.persist(reportParameterValue);
        var reportRun = new ReportRun(1, NOW.plusSeconds(3), NOW.plusSeconds(4), NOW.plusSeconds(10), null, null, 1L, reportRequest, runStatus);
        entityManager.persist(reportRun);
        var reportInputSnapshot = new ReportInputSnapshot("Synthetic sourceModule", "SYNTHETIC_REPORTINPUTSNAPSHOT", null, "a".repeat(64), NOW.plusSeconds(5), 1L, null, reportRun);
        entityManager.persist(reportInputSnapshot);
        var reportFile = new File("synthetic/report-output", "stored-source.csv", "text/csv", 64L, NOW.plusSeconds(7));
        entityManager.persist(reportFile);
        var reportOutputArtifact = new ReportOutputArtifact("SYNTHETIC_REPORTOUTPUTARTIFACT", "operator-export.csv",
                "a".repeat(64), NOW.plusSeconds(8), END, reportFile.getId(), documentVersion.getId(), reportRun);
        entityManager.persist(reportOutputArtifact);
        entityManager.flush();
        var readingSourceNatureId = readingSourceNature.getId();
        assertThat(readingSourceNatureId).isPositive();
        var dataSourceId = dataSource.getId();
        assertThat(dataSourceId).isPositive();
        var readingSlotId = readingSlot.getId();
        assertThat(readingSlotId).isPositive();
        var qualityFlagId = qualityFlag.getId();
        assertThat(qualityFlagId).isPositive();
        var validationStatusId = validationStatus.getId();
        assertThat(validationStatusId).isPositive();
        var operationTypeId = operationType.getId();
        assertThat(operationTypeId).isPositive();
        var measurementMetricId = measurementMetric.getId();
        assertThat(measurementMetricId).isPositive();
        var telemetryPointId = telemetryPoint.getId();
        assertThat(telemetryPointId).isPositive();
        var telemetryPointBindingId = telemetryPointBinding.getId();
        assertThat(telemetryPointBindingId).isPositive();
        var telemetryIngestionBatchId = telemetryIngestionBatch.getId();
        assertThat(telemetryIngestionBatchId).isPositive();
        var telemetryReadingId = telemetryReading.getId();
        assertThat(telemetryReadingId).isPositive();
        var telemetryQualityAssessmentId = telemetryQualityAssessment.getId();
        assertThat(telemetryQualityAssessmentId).isPositive();
        var trustedTelemetryReadingId = trustedTelemetryReading.getId();
        assertThat(trustedTelemetryReadingId).isPositive();
        var monitoringSeverityId = monitoringSeverity.getId();
        assertThat(monitoringSeverityId).isPositive();
        var monitoringOutcomeId = monitoringOutcome.getId();
        assertThat(monitoringOutcomeId).isPositive();
        var monitoringRuleId = monitoringRule.getId();
        assertThat(monitoringRuleId).isPositive();
        var monitoringThresholdId = monitoringThreshold.getId();
        assertThat(monitoringThresholdId).isPositive();
        var monitoringEvaluationId = monitoringEvaluation.getId();
        assertThat(monitoringEvaluationId).isPositive();
        var planActualDeviationId = planActualDeviation.getId();
        assertThat(planActualDeviationId).isPositive();
        var operationalStateId = operationalState.getId();
        assertThat(operationalStateId).isPositive();
        var monitoringAlertCandidateId = monitoringAlertCandidate.getId();
        assertThat(monitoringAlertCandidateId).isPositive();
        var planStatusId = planStatus.getId();
        assertThat(planStatusId).isPositive();
        var planningPeriodId = planningPeriod.getId();
        assertThat(planningPeriodId).isPositive();
        var operationalPlanId = operationalPlan.getId();
        assertThat(operationalPlanId).isPositive();
        var planRevisionId = planRevision.getId();
        assertThat(planRevisionId).isPositive();
        var planTargetId = planTarget.getId();
        assertThat(planTargetId).isPositive();
        var planConstraintId = planConstraint.getId();
        assertThat(planConstraintId).isPositive();
        var nominationId = nomination.getId();
        assertThat(nominationId).isPositive();
        var forecastSeriesId = forecastSeries.getId();
        assertThat(forecastSeriesId).isPositive();
        var forecastPointId = forecastPoint.getId();
        assertThat(forecastPointId).isPositive();
        var custodyStatusId = custodyStatus.getId();
        assertThat(custodyStatusId).isPositive();
        var custodyDirectionId = custodyDirection.getId();
        assertThat(custodyDirectionId).isPositive();
        var custodyTransferPointId = custodyTransferPoint.getId();
        assertThat(custodyTransferPointId).isPositive();
        var custodyAgreementId = custodyAgreement.getId();
        assertThat(custodyAgreementId).isPositive();
        var custodyAgreementPartyId = custodyAgreementParty.getId();
        assertThat(custodyAgreementPartyId).isPositive();
        var custodyMeteringSystemId = custodyMeteringSystem.getId();
        assertThat(custodyMeteringSystemId).isPositive();
        var custodyMeasurementPeriodId = custodyMeasurementPeriod.getId();
        assertThat(custodyMeasurementPeriodId).isPositive();
        var custodyMeasurementSnapshotId = custodyMeasurementSnapshot.getId();
        assertThat(custodyMeasurementSnapshotId).isPositive();
        var custodyQuantityCalculationId = custodyQuantityCalculation.getId();
        assertThat(custodyQuantityCalculationId).isPositive();
        var custodyTransferTicketId = custodyTransferTicket.getId();
        assertThat(custodyTransferTicketId).isPositive();
        var custodyTicketLineId = custodyTicketLine.getId();
        assertThat(custodyTicketLineId).isPositive();
        var custodyReconciliationId = custodyReconciliation.getId();
        assertThat(custodyReconciliationId).isPositive();
        var custodyDiscrepancyId = custodyDiscrepancy.getId();
        assertThat(custodyDiscrepancyId).isPositive();
        var custodyQualitySampleId = custodyQualitySample.getId();
        assertThat(custodyQualitySampleId).isPositive();
        var documentTypeId = documentType.getId();
        assertThat(documentTypeId).isPositive();
        var documentClassificationId = documentClassification.getId();
        assertThat(documentClassificationId).isPositive();
        var documentStatusId = documentStatus.getId();
        assertThat(documentStatusId).isPositive();
        var documentId = document.getId();
        assertThat(documentId).isPositive();
        var documentVersionId = documentVersion.getId();
        assertThat(documentVersionId).isPositive();
        var documentTargetLinkId = documentTargetLink.getId();
        assertThat(documentTargetLinkId).isPositive();
        var reportStatusId = reportStatus.getId();
        assertThat(reportStatusId).isPositive();
        var reportDefinitionId = reportDefinition.getId();
        assertThat(reportDefinitionId).isPositive();
        var reportDefinitionRevisionId = reportDefinitionRevision.getId();
        assertThat(reportDefinitionRevisionId).isPositive();
        var reportParameterDefinitionId = reportParameterDefinition.getId();
        assertThat(reportParameterDefinitionId).isPositive();
        var reportRequestId = reportRequest.getId();
        assertThat(reportRequestId).isPositive();
        var reportParameterValueId = reportParameterValue.getId();
        assertThat(reportParameterValueId).isPositive();
        var reportRunId = reportRun.getId();
        assertThat(reportRunId).isPositive();
        var reportInputSnapshotId = reportInputSnapshot.getId();
        assertThat(reportInputSnapshotId).isPositive();
        var reportOutputArtifactId = reportOutputArtifact.getId();
        assertThat(reportOutputArtifactId).isPositive();
        var canonicalSampleId = canonicalSample.getId();
        var canonicalSnapshotId = canonicalSnapshot.getId();
        var optionalOperationId = optionalOperationReading.getId();
        entityManager.clear();
        assertThat(entityManager.find(CustodyQualitySample.class, canonicalSampleId).getMeasurementMetricId()).isEqualTo(lengthMetric.getId());
        assertThat(entityManager.find(CustodyQualitySample.class, canonicalSampleId).getMetricCode()).isNull();
        assertThat(entityManager.find(CustodyQualitySample.class, custodyQualitySampleId).getMeasurementMetricId()).isNull();
        assertThat(entityManager.find(CustodyQualitySample.class, custodyQualitySampleId).getMetricCode()).isEqualTo("SYNTHETIC_CUSTODYQUALITYSAMPLE");
        assertThat(entityManager.find(CustodyMeasurementSnapshot.class, canonicalSnapshotId).getMeasurementMetricId()).isEqualTo(volumeMetric.getId());
        assertThat(entityManager.find(CustodyMeasurementSnapshot.class, canonicalSnapshotId).getVolumeBasis()).isEqualTo("STANDARD");
        assertThat(entityManager.find(CustodyMeasurementSnapshot.class, canonicalSnapshotId).getReferencePressureBarAbsolute()).isEqualByComparingTo(d("1.01325"));
        assertThat(entityManager.find(PlanTarget.class, planTargetId).getMeasurementMetricId()).isEqualTo(measurementMetricId);
        assertThat(entityManager.find(PlanTarget.class, planTargetId).getMetricCode()).isNull();
        assertThat(entityManager.find(MonitoringRule.class, monitoringRuleId).getMeasurementMetricId()).isEqualTo(measurementMetricId);
        var legacyRule = entityManager.find(MonitoringRule.class, monitoringRuleId);
        assertThat(legacyRule.getOwnerCompanyId()).isNull();
        assertThat(legacyRule.getTelemetryPointBindingId()).isNull();
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM information_schema.TABLE_CONSTRAINTS WHERE CONSTRAINT_SCHEMA=DATABASE() AND TABLE_NAME='T_40_02_03' AND CONSTRAINT_NAME='T_40_02_03_CK_02' AND CONSTRAINT_TYPE='CHECK'", Long.class)).isOne();
        assertMysqlCheckRejected("T_40_02_03_CK_02", () ->
                jdbc.update("UPDATE T_40_02_03 SET F_12=1 WHERE F_00=?", monitoringRuleId));
        assertMysqlCheckRejected("T_40_02_03_CK_02", () ->
                jdbc.update("UPDATE T_40_02_03 SET F_12=1,F_13=0 WHERE F_00=?", monitoringRuleId));
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM T_40_02_03 WHERE F_00=? AND F_12 IS NULL AND F_13 IS NULL",Long.class,monitoringRuleId)).isOne();
        assertThat(entityManager.find(TelemetryPoint.class, telemetryPointId).getMeasurementMetricId()).isEqualTo(measurementMetricId);
        assertThat(entityManager.find(TelemetryReading.class, telemetryReadingId).getOperationTypeId()).isEqualTo(operationTypeId);
        assertThat(entityManager.find(TelemetryReading.class, optionalOperationId).getOperationTypeId()).isNull();
        assertThat(entityManager.find(ReadingSourceNature.class, readingSourceNatureId)).isNotNull();
        assertThat(entityManager.find(DataSource.class, dataSourceId)).isNotNull();
        assertThat(entityManager.find(ReadingSlot.class, readingSlotId)).isNotNull();
        assertThat(entityManager.find(QualityFlag.class, qualityFlagId)).isNotNull();
        assertThat(entityManager.find(ValidationStatus.class, validationStatusId)).isNotNull();
        assertThat(entityManager.find(OperationType.class, operationTypeId)).isNotNull();
        assertThat(entityManager.find(MeasurementMetric.class, measurementMetricId)).isNotNull();
        assertThat(entityManager.find(TelemetryPoint.class, telemetryPointId)).isNotNull();
        assertThat(entityManager.find(TelemetryPointBinding.class, telemetryPointBindingId)).isNotNull();
        assertThat(entityManager.find(TelemetryIngestionBatch.class, telemetryIngestionBatchId)).isNotNull();
        assertThat(entityManager.find(TelemetryReading.class, telemetryReadingId)).isNotNull();
        assertThat(entityManager.find(TelemetryQualityAssessment.class, telemetryQualityAssessmentId)).isNotNull();
        assertThat(entityManager.find(TrustedTelemetryReading.class, trustedTelemetryReadingId)).isNotNull();
        assertThat(entityManager.find(MonitoringSeverity.class, monitoringSeverityId)).isNotNull();
        assertThat(entityManager.find(MonitoringOutcome.class, monitoringOutcomeId)).isNotNull();
        assertThat(entityManager.find(MonitoringRule.class, monitoringRuleId)).isNotNull();
        assertThat(entityManager.find(MonitoringThreshold.class, monitoringThresholdId)).isNotNull();
        assertThat(entityManager.find(MonitoringEvaluation.class, monitoringEvaluationId)).isNotNull();
        assertThat(entityManager.find(PlanActualDeviation.class, planActualDeviationId)).isNotNull();
        assertThat(entityManager.find(OperationalState.class, operationalStateId)).isNotNull();
        assertThat(entityManager.find(MonitoringAlertCandidate.class, monitoringAlertCandidateId)).isNotNull();
        assertThat(entityManager.find(PlanStatus.class, planStatusId)).isNotNull();
        assertThat(entityManager.find(PlanningPeriod.class, planningPeriodId)).isNotNull();
        assertThat(entityManager.find(OperationalPlan.class, operationalPlanId)).isNotNull();
        assertThat(entityManager.find(PlanRevision.class, planRevisionId)).isNotNull();
        assertThat(entityManager.find(PlanTarget.class, planTargetId)).isNotNull();
        assertThat(entityManager.find(PlanConstraint.class, planConstraintId)).isNotNull();
        assertThat(entityManager.find(Nomination.class, nominationId)).isNotNull();
        assertThat(entityManager.find(ForecastSeries.class, forecastSeriesId)).isNotNull();
        assertThat(entityManager.find(ForecastPoint.class, forecastPointId)).isNotNull();
        assertThat(entityManager.find(CustodyStatus.class, custodyStatusId)).isNotNull();
        assertThat(entityManager.find(CustodyDirection.class, custodyDirectionId)).isNotNull();
        assertThat(entityManager.find(CustodyTransferPoint.class, custodyTransferPointId)).isNotNull();
        assertThat(entityManager.find(CustodyAgreement.class, custodyAgreementId)).isNotNull();
        assertThat(entityManager.find(CustodyAgreementParty.class, custodyAgreementPartyId)).isNotNull();
        assertThat(entityManager.find(CustodyMeteringSystem.class, custodyMeteringSystemId)).isNotNull();
        assertThat(entityManager.find(CustodyMeasurementPeriod.class, custodyMeasurementPeriodId)).isNotNull();
        assertThat(entityManager.find(CustodyMeasurementSnapshot.class, custodyMeasurementSnapshotId)).isNotNull();
        assertThat(entityManager.find(CustodyQuantityCalculation.class, custodyQuantityCalculationId)).isNotNull();
        assertThat(entityManager.find(CustodyTransferTicket.class, custodyTransferTicketId)).isNotNull();
        assertThat(entityManager.find(CustodyTicketLine.class, custodyTicketLineId)).isNotNull();
        assertThat(entityManager.find(CustodyReconciliation.class, custodyReconciliationId)).isNotNull();
        assertThat(entityManager.find(CustodyDiscrepancy.class, custodyDiscrepancyId)).isNotNull();
        assertThat(entityManager.find(CustodyQualitySample.class, custodyQualitySampleId)).isNotNull();
        assertThat(entityManager.find(DocumentType.class, documentTypeId)).isNotNull();
        assertThat(entityManager.find(DocumentClassification.class, documentClassificationId)).isNotNull();
        assertThat(entityManager.find(DocumentStatus.class, documentStatusId)).isNotNull();
        assertThat(entityManager.find(Document.class, documentId)).isNotNull();
        assertThat(entityManager.find(DocumentVersion.class, documentVersionId)).isNotNull();
        assertThat(entityManager.find(DocumentTargetLink.class, documentTargetLinkId)).isNotNull();
        assertThat(entityManager.find(ReportStatus.class, reportStatusId)).isNotNull();
        assertThat(entityManager.find(ReportDefinition.class, reportDefinitionId)).isNotNull();
        assertThat(entityManager.find(ReportDefinitionRevision.class, reportDefinitionRevisionId)).isNotNull();
        assertThat(entityManager.find(ReportParameterDefinition.class, reportParameterDefinitionId)).isNotNull();
        assertThat(entityManager.find(ReportRequest.class, reportRequestId)).isNotNull();
        assertThat(entityManager.find(ReportParameterValue.class, reportParameterValueId)).isNotNull();
        assertThat(entityManager.find(ReportRun.class, reportRunId)).isNotNull();
        assertThat(reportCorrelation).hasSize(160);
        assertThat(entityManager.find(ReportRequest.class, reportRequest.getId()).getCorrelationId())
                .isEqualTo(reportCorrelation);
        assertThat(jdbc.queryForObject("SELECT HEX(F_02) FROM T_40_06_05 WHERE F_00=?", String.class,
                reportRequest.getId())).isEqualTo(HexFormat.of().withUpperCase()
                .formatHex(reportCorrelation.getBytes(StandardCharsets.UTF_8)));
        assertThat(entityManager.find(ReportInputSnapshot.class, reportInputSnapshotId)).isNotNull();
        assertThat(entityManager.find(ReportOutputArtifact.class, reportOutputArtifactId)).isNotNull();
        var savedPressure = entityManager.find(TrustedTelemetryReading.class, trustedTelemetryReadingId);
        assertThat(savedPressure.getTelemetryReading().getId()).isEqualTo(telemetryReadingId);
        assertThat(savedPressure.getTelemetryQualityAssessment().getId()).isEqualTo(telemetryQualityAssessment.getId());
        assertThat(savedPressure.getNumericValue()).isEqualByComparingTo(d("12"));
        assertThat(savedPressure.getPressureBasis()).isEqualTo("ABSOLUTE");
        assertThat(savedPressure.getMeasurementUnitId()).isEqualTo(pressureUnit.getId());

        var savedVolume = entityManager.find(TrustedTelemetryReading.class, trustedVolume.getId());
        assertThat(savedVolume.getNumericValue()).isEqualByComparingTo(d("98.25"));
        assertThat(savedVolume.getTextValue()).isNull();
        assertThat(savedVolume.getBooleanValue()).isNull();
        assertThat(savedVolume.getMeasurementUnitId()).isEqualTo(volumeUnit.getId());
        assertThat(savedVolume.getPressureBasis()).isNull();
        assertThat(savedVolume.getVolumeBasis()).isEqualTo("STANDARD");
        assertThat(savedVolume.getReferenceTemperatureK()).isEqualByComparingTo(d("288.15"));
        assertThat(savedVolume.getReferencePressureBarAbsolute()).isEqualByComparingTo(d("1.01325"));
        assertThat(savedVolume.getTrustedAt()).isEqualTo(NOW.plusSeconds(180));
        assertThat(savedVolume.getTelemetryReading().getId()).isEqualTo(volumeReading.getId());
        var savedAssessment = savedVolume.getTelemetryQualityAssessment();
        assertThat(savedAssessment.getId()).isEqualTo(volumeAssessment.getId());
        assertThat(savedAssessment.getTelemetryReading().getId()).isEqualTo(volumeReading.getId());
        assertThat(savedAssessment.getAssessedAt()).isEqualTo(NOW.plusSeconds(150));
        assertThat(savedAssessment.getAssessedByActorId()).isEqualTo(2L);
        assertThat(savedAssessment.getAssessedByEmployeeId()).isEqualTo(3L);
        assertThatThrownBy(() -> jdbc.update("UPDATE T_40_01_08 SET F_09=? WHERE F_00=?", Long.MAX_VALUE, telemetryPointId))
                .isInstanceOf(DataIntegrityViolationException.class);
        assertThatThrownBy(() -> jdbc.update("UPDATE T_40_01_11 SET F_23=? WHERE F_00=?", Long.MAX_VALUE, telemetryReadingId))
                .isInstanceOf(DataIntegrityViolationException.class);
        assertThatThrownBy(() -> jdbc.update("DELETE FROM T_10_03_12 WHERE F_00=?", measurementMetricId))
                .isInstanceOf(DataIntegrityViolationException.class);
        assertThatThrownBy(() -> jdbc.update("DELETE FROM T_10_03_11 WHERE F_00=?", operationTypeId))
                .isInstanceOf(DataIntegrityViolationException.class);
        assertThatThrownBy(() -> jdbc.update("""
                INSERT INTO T_40_04_14 (F_01,F_02,F_03,F_04,F_05,F_07,F_09)
                SELECT F_01,F_02,F_03,F_04,F_05,F_07,F_09 FROM T_40_04_14 WHERE F_00=?
                """, custodyQualitySampleId)).isInstanceOf(DataIntegrityViolationException.class);
        assertThatThrownBy(() -> jdbc.update("""
                INSERT INTO T_40_04_14 (F_01,F_02,F_04,F_05,F_07,F_08,F_09)
                SELECT F_01,F_02,F_04,F_05,F_07,F_08,F_09 FROM T_40_04_14 WHERE F_00=?
                """, canonicalSampleId)).isInstanceOf(DataIntegrityViolationException.class);
        assertMetricIdentityCheckRejected(() ->
                jdbc.update("UPDATE T_40_04_14 SET F_03=NULL WHERE F_00=?", custodyQualitySampleId));
        assertMetricIdentityCheckRejected(() ->
                jdbc.update("UPDATE T_40_04_14 SET F_03='REDUNDANT' WHERE F_00=?", canonicalSampleId));
        var retiredMetric = entityManager.find(MeasurementMetric.class, measurementMetricId);
        retiredMetric.retire();
        entityManager.flush();
        assertThatThrownBy(() -> measurementReferences.resolve(measurementMetricId, pressureUnit.getId(), true))
                .isInstanceOf(IllegalArgumentException.class);
        // Historical resolution remains available after retirement.
        assertThat(measurementReferences.resolve(measurementMetricId, pressureUnit.getId(), false).metricId()).isEqualTo(measurementMetricId);
        assertThat(entityManager.find(TelemetryReading.class, telemetryReadingId).getNumericValue()).isEqualByComparingTo(d("12"));
        assertThat(entityManager.find(PlanTarget.class, planTargetId).getPlanRevision().getId()).isEqualTo(planRevisionId);
        assertThat(entityManager.find(PlanActualDeviation.class, planActualDeviationId).getDifferenceValue()).isEqualByComparingTo(d("2"));
        assertThat(entityManager.find(ForecastPoint.class, forecastPointId).getPredictedValue()).isEqualByComparingTo(d("10"));
        assertThat(entityManager.find(ForecastPoint.class, forecastPointId).getAdjustedValue()).isEqualByComparingTo(d("11"));
        assertThat(entityManager.find(CustodyMeasurementSnapshot.class, custodyMeasurementSnapshotId).getObservedValue()).isEqualByComparingTo(d("100"));
        assertThat(entityManager.find(CustodyMeasurementSnapshot.class, custodyMeasurementSnapshotId).getCorrectedValue()).isEqualByComparingTo(d("98"));
        assertThat(entityManager.find(CustodyTransferTicket.class, custodyTransferTicketId).getCustodyQuantityCalculation().getId()).isEqualTo(custodyQuantityCalculationId);
        assertThat(entityManager.find(DocumentVersion.class, documentVersionId).getFileId()).isEqualTo(1L);
        assertThat(entityManager.find(ReportInputSnapshot.class, reportInputSnapshotId).getReportRun().getId()).isEqualTo(reportRunId);
        var savedReport = entityManager.find(ReportOutputArtifact.class, reportOutputArtifactId);
        assertThat(savedReport.getReportRun().getId()).isEqualTo(reportRunId);
        assertThat(savedReport.getFileId()).isEqualTo(reportFile.getId());
        assertThat(savedReport.getDocumentVersionId()).isEqualTo(documentVersionId);
        assertThat(savedReport.getContentHash()).isEqualTo("a".repeat(64));
        assertThat(savedReport.getExportFileName()).isEqualTo("operator-export.csv");
        assertThat(savedReport.getFileName()).isEqualTo(savedReport.getExportFileName());
        assertThat(entityManager.find(File.class, savedReport.getFileId()).getOriginalName())
                .isEqualTo("stored-source.csv");
    }

    @Test
    @Transactional
    void registersForecastWithExactAnalyticsRunAndPinnedVersions() {
        var fixture = forecastFixture("LINEAGE");
        var firstRun = run(fixture, "FIRST", "SUCCEEDED", NOW, 1);
        var laterRun = run(fixture, "LATER", "SUCCEEDED", NOW.plusSeconds(1), 2);
        var series = forecastRegistration.register(forecast(fixture, "PIN", " pipeline ", fixture.pipelineId(),
                firstRun.getId(), NOW));
        var generic = forecastRegistration.register(forecast(fixture, "GENERIC", "SHIPPER_SCOPE", 700L, null, NOW));
        entityManager.flush();
        entityManager.clear();

        var saved = entityManager.find(ForecastSeries.class, series.getId());
        assertThat(saved.getTargetTypeCode()).isEqualTo("PIPELINE");
        assertThat(saved.getAnalyticsRunId()).isEqualTo(firstRun.getId()).isNotEqualTo(laterRun.getId());
        var provenance = analyticsProvenance.requireCompletedRun(saved.getAnalyticsRunId(), saved.getGeneratedAt());
        assertThat(provenance).isEqualTo(new AnalyticsRunProvenanceService.RunProvenance(firstRun.getId(),
                fixture.firstDefinition().getId(), fixture.firstDataset().getId(), NOW));
        assertThat(provenance.definitionVersionId()).isNotEqualTo(fixture.secondDefinition().getId());
        assertThat(provenance.datasetVersionId()).isNotEqualTo(fixture.secondDataset().getId());
        var genericSaved = entityManager.find(ForecastSeries.class, generic.getId());
        assertThat(genericSaved.getTargetTypeCode()).isEqualTo("SHIPPER_SCOPE");
        assertThat(genericSaved.getAnalyticsRunId()).isNull();
    }

    @Test
    void rejectsWrongForecastKindRunAndTimeWithoutPersisting() {
        var tx = new TransactionTemplate(transactions);
        var fixture = tx.execute(status -> forecastFixture("REJECT"));
        assertThat(fixture.pipelineId()).isNotEqualTo(fixture.segmentId());
        assertThatThrownBy(() -> forecastRegistration.register(
                forecast(fixture, "NO_TX", "PIPELINE", fixture.pipelineId(), null, NOW)))
                .isInstanceOf(IllegalTransactionStateException.class);
        assertMissingForecast("REJECT_NO_TX");
        var readOnly = new TransactionTemplate(transactions);
        readOnly.setReadOnly(true);
        assertThatThrownBy(() -> readOnly.executeWithoutResult(status -> forecastRegistration.register(
                forecast(fixture, "READ_ONLY", "PIPELINE", fixture.pipelineId(), null, NOW))))
                .isInstanceOf(IllegalTransactionStateException.class);
        assertMissingForecast("REJECT_READ_ONLY");
        tx.executeWithoutResult(status -> forecastRegistration.register(
                forecast(fixture, "VALID", "PIPELINE", fixture.pipelineId(), null, NOW)));
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM T_40_03_08 WHERE F_01='REJECT_VALID'", Long.class))
                .isEqualTo(1L);
        assertRejectedForecast(tx, fixture, "WRONG_KIND", "PIPELINE_SEGMENT", fixture.pipelineId(),
                null, "Invalid Engineering target reference");
        assertRejectedForecast(tx, fixture, "MISSING_TARGET", "PIPELINE", Long.MAX_VALUE,
                null, "Invalid Engineering target reference");
        assertRejectedForecast(tx, fixture, "MISSING_RUN", "PIPELINE", fixture.pipelineId(),
                Long.MAX_VALUE, "Invalid Analytics run provenance");
        for (long invalidId : new long[]{0L, -1L}) {
            String suffix = invalidId == 0L ? "ZERO" : "NEGATIVE";
            assertThatThrownBy(() -> tx.executeWithoutResult(status ->
                    forecastRegistration.register(forecast(fixture, suffix, "PIPELINE", fixture.pipelineId(), invalidId, NOW))))
                    .isInstanceOf(IllegalArgumentException.class).hasMessage("Invalid analyticsRunId");
            assertMissingForecast("REJECT_" + suffix);
        }
        for (String state : List.of("REQUESTED", "RUNNING", "FAILED", "CANCELLED", "SUCCEEDED")) {
            long id = tx.execute(status -> run(fixture, state, state, NOW.plusSeconds(1), 1).getId());
            assertRejectedForecast(tx, fixture, state, "PIPELINE", fixture.pipelineId(), id,
                    "Invalid Analytics run provenance");
        }
    }

    @Test
    @Transactional
    void enforcesForecastRunForeignKeyAndPreservesExistingKeys() {
        var fixture = forecastFixture("CONSTRAINT");
        var run = run(fixture, "PINNED", "SUCCEEDED", NOW, 1);
        var series = forecastRegistration.register(
                forecast(fixture, "PIN", "PIPELINE", fixture.pipelineId(), run.getId(), NOW));
        var nullRun = forecastRegistration.register(
                forecast(fixture, "NULL", "PIPELINE", fixture.pipelineId(), null, NOW));

        var actor = persistFixture(new User(persistFixture(IdentityProvider.local()), "ref-audit",
                "ref-audit@example.invalid", null, 1L,
                persistFixture(new UserStatus(UserStatus.PENDING_CODE, "Pending")),
                persistFixture(new UserType(UserType.HUMAN_CODE, null, null, "Human"))));
        var grant = persistFixture(new UserRoleGrant(actor, persistFixture(new Role("ref-checker", "Checker")),
                AuthorizationScope.global(1L), "Synthetic reference check", NOW, END, actor));
        var audit = persistFixture(new AuditEvent("workflow", "DECIDE", "Synthetic actor", "topology",
                "PIPELINE", fixture.pipelineId(), "SUCCESS", NOW, "fk-probe", actor.getId()));
        entityManager.flush();

        assertThat(databaseForeignKeys("T_40_03_08")).containsExactlyInAnyOrder(
                "T_40_03_08_FK_01:F_10:T_40_03_02:F_00", "T_40_03_08_FK_02:F_09:T_60_01_06:F_00");
        assertThat(databaseForeignKeys("T_60_01_06")).containsExactlyInAnyOrder(
                "T_60_01_06_FK_01:F_09:T_60_01_05:F_00", "T_60_01_06_FK_02:F_10:T_60_01_02:F_00");
        assertThat(databaseForeignKeys("T_10_01_08")).contains("T_10_01_08_FK_04:F_03:T_10_02_09:F_00");
        assertThat(databaseForeignKeys("T_40_01_08")).contains("T_40_01_08_FK_01:F_09:T_10_03_12:F_00");
        assertThat(databaseForeignKeys("T_40_01_11")).contains("T_40_01_11_FK_01:F_23:T_10_03_11:F_00");
        assertThat(jdbc.queryForObject("""
                SELECT COUNT(*) FROM information_schema.REFERENTIAL_CONSTRAINTS
                WHERE CONSTRAINT_SCHEMA=DATABASE() AND BINARY TABLE_NAME='T_40_03_08'
                  AND CONSTRAINT_NAME='T_40_03_08_FK_02'
                  AND UNIQUE_CONSTRAINT_SCHEMA=DATABASE() AND UNIQUE_CONSTRAINT_NAME='PRIMARY'
                  AND DELETE_RULE IN ('RESTRICT','NO ACTION') AND UPDATE_RULE IN ('RESTRICT','NO ACTION')
                """, Long.class)).isEqualTo(1L);
        assertBigIntColumn("T_40_03_08", "F_09", "YES");
        for (String column : List.of("T_10_01_08.F_05", "T_10_01_15.F_06", "T_10_01_16.F_06",
                "T_10_01_18.F_07", "T_10_01_19.F_05", "T_20_01_02.F_06", "T_20_01_03.F_06",
                "T_20_02_01.F_06", "T_20_02_03.F_06", "T_20_03_06.F_04", "T_20_03_06.F_05",
                "T_20_03_08.F_06", "T_20_04_04.F_05", "T_20_05_01.F_06")) {
            String[] parts = column.split("[.]");
            assertBigIntColumn(parts[0], parts[1], "NO");
        }
        assertMysqlIntegrity(1452, "T_40_03_08_FK_02", () ->
                jdbc.update("UPDATE T_40_03_08 SET F_09=? WHERE F_00=?", Long.MAX_VALUE, nullRun.getId()));
        assertMysqlIntegrity(1451, "T_40_03_08_FK_02", () ->
                jdbc.update("DELETE FROM T_60_01_06 WHERE F_00=?", run.getId()));
        assertMysqlIntegrity(1451, "T_40_03_08_FK_02", () ->
                jdbc.update("UPDATE T_60_01_06 SET F_00=? WHERE F_00=?", Long.MAX_VALUE, run.getId()));
        assertMysqlIntegrity(1048, "F_06", () ->
                jdbc.update("UPDATE T_10_01_15 SET F_06=NULL WHERE F_00=?", grant.getId()));
        assertMysqlIntegrity(1048, "F_06", () ->
                jdbc.update("UPDATE T_20_02_01 SET F_06=NULL WHERE F_00=?", audit.getId()));
        assertThat(jdbc.queryForObject("SELECT F_09 FROM T_40_03_08 WHERE F_00=?", Long.class, series.getId()))
                .isEqualTo(run.getId());
        assertThat(jdbc.queryForObject("SELECT F_09 FROM T_40_03_08 WHERE F_00=?", Long.class, nullRun.getId()))
                .isNull();
    }

    private static void assertMysqlIntegrity(int errorCode, String name,
            org.assertj.core.api.ThrowableAssert.ThrowingCallable write) {
        assertThatThrownBy(write).isInstanceOfSatisfying(DataAccessException.class, error -> {
            assertThat(error.getMostSpecificCause()).isInstanceOfSatisfying(SQLException.class, sql -> {
                assertThat(sql.getSQLState()).isEqualTo("23000");
                assertThat(sql.getErrorCode()).isEqualTo(errorCode);
                assertThat(sql.getMessage()).contains(name);
            });
        });
    }

    private void assertBigIntColumn(String table, String column, String nullable) {
        assertThat(jdbc.queryForObject("""
                SELECT COUNT(*) FROM information_schema.COLUMNS
                WHERE TABLE_SCHEMA=DATABASE() AND BINARY TABLE_NAME=BINARY ?
                  AND COLUMN_NAME=? AND IS_NULLABLE=? AND DATA_TYPE='bigint'
                  AND COLUMN_TYPE NOT LIKE '%unsigned%'
                """, Long.class, table, column, nullable)).as("%s.%s", table, column).isEqualTo(1L);
    }

    private List<String> databaseForeignKeys(String table) {
        return jdbc.queryForList("""
                SELECT CONCAT(CONSTRAINT_NAME, ':', COLUMN_NAME, ':', REFERENCED_TABLE_NAME, ':',
                              REFERENCED_COLUMN_NAME)
                FROM information_schema.KEY_COLUMN_USAGE
                WHERE TABLE_SCHEMA=DATABASE() AND BINARY TABLE_NAME=BINARY ? AND REFERENCED_TABLE_SCHEMA=DATABASE()
                """, String.class, table);
    }

    private void assertRejectedForecast(TransactionTemplate tx, ForecastFixture fixture, String suffix,
            String kind, long target, Long runId, String message) {
        assertThatThrownBy(() -> tx.executeWithoutResult(status ->
                forecastRegistration.register(forecast(fixture, suffix, kind, target, runId, NOW))))
                .isInstanceOf(IllegalArgumentException.class).hasMessage(message);
        assertMissingForecast(fixture.prefix() + "_" + suffix);
    }

    private void assertMissingForecast(String code) {
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM T_40_03_08 WHERE F_01=?", Long.class, code)).isZero();
    }

    private record ForecastFixture(String prefix, PlanningPeriod period, long pipelineId, long segmentId,
            AnalyticsDefinitionVersion firstDefinition, AnalyticsDefinitionVersion secondDefinition,
            AnalyticsDatasetVersion firstDataset, AnalyticsDatasetVersion secondDataset) { }

    private ForecastFixture forecastFixture(String prefix) {
        var planningPeriod = persistFixture(new PlanningPeriod(prefix, null, null, "Synthetic forecast period",
                NOW.minusSeconds(600), END, "UTC", 1L));
        var status = persistFixture(new OperationalStatus(prefix, null, null, "Synthetic operational status", true));
        var systemType = persistFixture(new PipelineSystemType(prefix, null, null, "Synthetic system type", true));
        var pipelineType = persistFixture(new PipelineType(prefix, null, null, "Synthetic pipeline type", true));
        var system = persistFixture(new PipelineSystem(prefix, null, null, "Synthetic system", DAY,
                DAY.plusYears(30), 1L, 1L, systemType, status));
        var first = pipeline(prefix + "_ONE", system, pipelineType, status);
        var second = pipeline(prefix + "_TWO", system, pipelineType, status);
        var segment = persistFixture(new PipelineSegment(prefix, "Synthetic segment", d("500"), d("10"),
                d("0.1"), d("0.03"), d("0"), d("0.1"), null, null, null, null, "FLAT", 1L, 1L,
                null, null, null, null, first, status));
        long pipelineId = first.getId().equals(segment.getId()) ? second.getId() : first.getId();

        Instant created = NOW.minusSeconds(200);
        var dataset = persistFixture(new AnalyticsDataset(prefix, "Synthetic dataset", null, created, 1L, 2L));
        var definition = persistFixture(new AnalyticsDefinition(prefix, "Synthetic analysis", null, "METRIC",
                created, 1L, 2L));
        var firstDefinition = definitionVersion(1, created, definition);
        var secondDefinition = definitionVersion(2, created.plusSeconds(1), definition);
        var firstDataset = datasetVersion(1, created, dataset);
        var secondDataset = datasetVersion(2, created.plusSeconds(1), dataset);
        entityManager.flush();
        return new ForecastFixture(prefix, planningPeriod, pipelineId, segment.getId(),
                firstDefinition, secondDefinition, firstDataset, secondDataset);
    }

    private Pipeline pipeline(String code, PipelineSystem system, PipelineType type, OperationalStatus status) {
        return persistFixture(new Pipeline(code, "Synthetic pipeline", "DN500", "10 mm",
                d("1"), "Typical coated steel", d("80"), d("10"), d("60"), d("20"), d("100"), d("90"),
                DAY, DAY.plusDays(1), null, null, "Carbon steel", 1L,
                1L, 2L, system, type, status));
    }

    private AnalyticsDefinitionVersion definitionVersion(int revision, Instant created, AnalyticsDefinition definition) {
        return persistFixture(new AnalyticsDefinitionVersion(revision, "METHOD", "v" + revision,
                "a".repeat(64), created, 12L, 2L, definition));
    }

    private AnalyticsDatasetVersion datasetVersion(int revision, Instant created, AnalyticsDataset dataset) {
        return persistFixture(new AnalyticsDatasetVersion(revision, "a".repeat(64), "a".repeat(64),
                created.plusSeconds(4), created, created.plusSeconds(2), 1L, "Synthetic dataset qualification",
                created.plusSeconds(4), 11L, 2L, 3L, dataset));
    }

    private static ForecastSeries forecast(ForecastFixture fixture, String suffix, String kind, long target,
            Long runId, Instant generatedAt) {
        return new ForecastSeries(fixture.prefix() + "_" + suffix, kind, generatedAt, "SYNTHETIC", target,
                null, null, null, runId, fixture.period());
    }

    private AnalyticsRun run(ForecastFixture fixture, String suffix, String state, Instant finished, int revision) {
        Instant requested = NOW.minusSeconds(100);
        Instant started = switch (state) {
            case "REQUESTED", "CANCELLED" -> null;
            default -> requested;
        };
        Instant ended = switch (state) {
            case "REQUESTED", "RUNNING" -> null;
            default -> finished;
        };
        String failureReason = "FAILED".equals(state) ? "Synthetic failure" : null;
        return persistFixture(new AnalyticsRun(fixture.prefix() + "_" + suffix, state, requested, started, ended,
                failureReason, "synthetic-run", 2L, revision == 1 ? fixture.firstDefinition() : fixture.secondDefinition(),
                revision == 1 ? fixture.firstDataset() : fixture.secondDataset()));
    }

    private <T> T persistFixture(T entity) {
        entityManager.persist(entity);
        return entity;
    }

    private static void assertMetricIdentityCheckRejected(org.assertj.core.api.ThrowableAssert.ThrowingCallable write) {
        assertMysqlCheckRejected("T_40_04_14_CK_01", write);
    }

    private static void assertMysqlCheckRejected(String constraint,
            org.assertj.core.api.ThrowableAssert.ThrowingCallable write) {
        // MySQL 8.4 reports CHECK violations as HY000/3819, which Spring leaves uncategorized.
        // Assert the exact database rejection, not merely the presence of a JDBC exception.
        assertThatThrownBy(write).isInstanceOfSatisfying(UncategorizedSQLException.class, failure -> {
            var sql = failure.getSQLException();
            assertThat(sql.getSQLState()).isEqualTo("HY000");
            assertThat(sql.getErrorCode()).isEqualTo(3819);
            assertThat(sql.getMessage()).contains(constraint);
        });
    }

    @Test
    void rejectsDuplicateSourceNatureAndDanglingSourceNatureReference() {
        var tx = new TransactionTemplate(transactions);
        assertThatThrownBy(() -> tx.executeWithoutResult(status -> {
            jdbc.update("INSERT INTO T_40_01_01 (F_01,F_04,F_08) VALUES (?,?,?)", "DUPLICATE", "First", true);
            jdbc.update("INSERT INTO T_40_01_01 (F_01,F_04,F_08) VALUES (?,?,?)", "DUPLICATE", "Second", true);
        })).isInstanceOf(DataIntegrityViolationException.class);
        assertThatThrownBy(() -> tx.executeWithoutResult(status ->
            jdbc.update("INSERT INTO T_40_01_02 (F_01,F_04,F_08,F_09,F_11) VALUES (?,?,?,?,?)", "DANGLING", "Source", true, 1L, Long.MAX_VALUE)
        )).isInstanceOf(DataIntegrityViolationException.class);
    }
}
