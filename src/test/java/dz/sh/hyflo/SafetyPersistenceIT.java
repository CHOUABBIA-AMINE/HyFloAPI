/**
 *
 * @Project     : HyFloAPI
 * @Product     : Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : SafetyPersistenceIT
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Class
 * @Layer       : Test
 * @Module      : Modules / Safety
 * @Package     : dz.sh.hyflo
 *
 * @Description : Verifies the registered Safety persistence contract with synthetic evidence.
 */

package dz.sh.hyflo;

import dz.sh.hyflo.modules.foundation.reference.contract.MeasurementReference;
import dz.sh.hyflo.modules.foundation.reference.domain.model.MeasurementDomain;
import dz.sh.hyflo.modules.foundation.reference.domain.model.MeasurementMetric;
import dz.sh.hyflo.modules.foundation.reference.domain.model.MeasurementUnit;
import dz.sh.hyflo.modules.foundation.reference.application.service.MeasurementReferenceService;
import dz.sh.hyflo.modules.safety.alarm.domain.model.AlarmClassification;
import dz.sh.hyflo.modules.safety.alarm.domain.model.Alarm;
import dz.sh.hyflo.modules.safety.alarm.domain.model.AlarmLifecycleEvent;
import dz.sh.hyflo.modules.safety.alarm.domain.model.AlarmRestriction;
import dz.sh.hyflo.modules.safety.alarm.domain.model.AlarmClosure;
import dz.sh.hyflo.modules.safety.incident.domain.model.IncidentClassification;
import dz.sh.hyflo.modules.safety.incident.domain.model.Incident;
import dz.sh.hyflo.modules.safety.incident.domain.model.IncidentLink;
import dz.sh.hyflo.modules.safety.incident.domain.model.IncidentImpact;
import dz.sh.hyflo.modules.safety.incident.domain.model.IncidentResponseAction;
import dz.sh.hyflo.modules.safety.incident.domain.model.IncidentInvestigation;
import dz.sh.hyflo.modules.safety.incident.domain.model.IncidentClosure;
import dz.sh.hyflo.modules.safety.integrity.domain.model.IntegrityClassification;
import dz.sh.hyflo.modules.safety.integrity.domain.model.IntegrityProgram;
import dz.sh.hyflo.modules.safety.integrity.domain.model.InspectionCampaign;
import dz.sh.hyflo.modules.safety.integrity.domain.model.InspectionRun;
import dz.sh.hyflo.modules.safety.integrity.domain.model.InspectionFinding;
import dz.sh.hyflo.modules.safety.integrity.domain.model.PipelineDefect;
import dz.sh.hyflo.modules.safety.integrity.domain.model.DefectMeasurement;
import dz.sh.hyflo.modules.safety.integrity.domain.model.IntegrityAssessment;
import dz.sh.hyflo.modules.safety.integrity.domain.model.IntegrityRecommendation;
import dz.sh.hyflo.modules.safety.integrity.domain.model.IntegrityCase;
import dz.sh.hyflo.modules.safety.leakdetection.domain.model.LeakClassification;
import dz.sh.hyflo.modules.safety.leakdetection.domain.model.LeakCandidate;
import dz.sh.hyflo.modules.safety.leakdetection.domain.model.LeakEvidenceLink;
import dz.sh.hyflo.modules.safety.leakdetection.domain.model.LeakLocalizationEstimate;
import dz.sh.hyflo.modules.safety.leakdetection.domain.model.LeakDetectionCase;
import dz.sh.hyflo.modules.safety.leakdetection.domain.model.LeakCaseDecision;
import dz.sh.hyflo.modules.safety.hse.domain.model.HseClassification;
import dz.sh.hyflo.modules.safety.hse.domain.model.HseCase;
import dz.sh.hyflo.modules.safety.hse.domain.model.HseCorrectivePreventiveAction;
import dz.sh.hyflo.modules.safety.hse.domain.model.HseClosure;
import dz.sh.hyflo.modules.safety.hse.domain.model.ComplianceObligation;
import dz.sh.hyflo.modules.safety.hse.domain.model.ComplianceAssessment;
import dz.sh.hyflo.modules.safety.hse.domain.model.PermitToWork;
import jakarta.persistence.Column;
import jakarta.persistence.EntityManager;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.sql.Timestamp;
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
class SafetyPersistenceIT {
    private static final Instant START = Instant.parse("2026-11-29T08:00:00Z");
    private static final Instant REVIEW = START.plusSeconds(1800);
    private static final Instant END = START.plusSeconds(3600);

    private static final Map<Class<?>, String> TABLES = Map.ofEntries(
        Map.entry(AlarmClassification.class, "T_50_01_01"),
        Map.entry(Alarm.class, "T_50_01_02"),
        Map.entry(AlarmLifecycleEvent.class, "T_50_01_03"),
        Map.entry(AlarmRestriction.class, "T_50_01_04"),
        Map.entry(AlarmClosure.class, "T_50_01_05"),
        Map.entry(IncidentClassification.class, "T_50_02_01"),
        Map.entry(Incident.class, "T_50_02_02"),
        Map.entry(IncidentLink.class, "T_50_02_03"),
        Map.entry(IncidentImpact.class, "T_50_02_04"),
        Map.entry(IncidentResponseAction.class, "T_50_02_05"),
        Map.entry(IncidentInvestigation.class, "T_50_02_06"),
        Map.entry(IncidentClosure.class, "T_50_02_07"),
        Map.entry(IntegrityClassification.class, "T_50_03_01"),
        Map.entry(IntegrityProgram.class, "T_50_03_02"),
        Map.entry(InspectionCampaign.class, "T_50_03_03"),
        Map.entry(InspectionRun.class, "T_50_03_04"),
        Map.entry(InspectionFinding.class, "T_50_03_05"),
        Map.entry(PipelineDefect.class, "T_50_03_06"),
        Map.entry(DefectMeasurement.class, "T_50_03_07"),
        Map.entry(IntegrityAssessment.class, "T_50_03_08"),
        Map.entry(IntegrityRecommendation.class, "T_50_03_09"),
        Map.entry(IntegrityCase.class, "T_50_03_10"),
        Map.entry(LeakClassification.class, "T_50_04_01"),
        Map.entry(LeakCandidate.class, "T_50_04_02"),
        Map.entry(LeakEvidenceLink.class, "T_50_04_03"),
        Map.entry(LeakLocalizationEstimate.class, "T_50_04_04"),
        Map.entry(LeakDetectionCase.class, "T_50_04_05"),
        Map.entry(LeakCaseDecision.class, "T_50_04_06"),
        Map.entry(HseClassification.class, "T_50_05_01"),
        Map.entry(HseCase.class, "T_50_05_02"),
        Map.entry(HseCorrectivePreventiveAction.class, "T_50_05_03"),
        Map.entry(HseClosure.class, "T_50_05_04"),
        Map.entry(ComplianceObligation.class, "T_50_05_05"),
        Map.entry(ComplianceAssessment.class, "T_50_05_06"),
        Map.entry(PermitToWork.class, "T_50_05_07")
    );

    @SuppressWarnings("resource")
    @Container
    static final MySQLContainer MYSQL = new MySQLContainer("mysql:8.4")
            .withDatabaseName("hyflo_safety_test")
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
    void verifiesEverySafetyMappingAndTypedRepository() {
        var safetyTypes = entityManager.getMetamodel().getEntities().stream()
                .<Class<?>>map(entity -> entity.getJavaType())
                .filter(type -> type.getPackageName().startsWith("dz.sh.hyflo.modules.safety."))
                .toList();
        assertThat(safetyTypes).containsExactlyInAnyOrderElementsOf(TABLES.keySet());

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
    void roundTripsSyntheticEvidenceAcrossAllFiveOwners() {
        var alarmType = persist(new AlarmClassification("TYPE", "PROCESS", null, null, "Process", null, null, true));
        var alarmSeverity = persist(new AlarmClassification("SEVERITY", "SERIOUS", null, null, "Serious", null, 2,
                true));
        var alarmStatus = persist(new AlarmClassification("STATUS", "ACKNOWLEDGED", null, null, "Acknowledged",
                null, null, true));
        var alarm = persist(new Alarm("ALM_001", "Pressure deviation", null, "MONITORING", "Source-A", START,
                START, "trace-a", 1L, 11L, null, 21L, "PIPELINE_SEGMENT", 31L, alarmType, alarmSeverity));
        var caseDistinctAlarm = persist(new Alarm("ALM_002", "Distinct source event", null, "MONITORING",
                "source-a", START, START, "trace-a", 1L, 11L, null, 21L, "PIPELINE_SEGMENT", 31L, alarmType,
                alarmSeverity));
        var alarmEvent = persist(new AlarmLifecycleEvent(1, "ACKNOWLEDGED", REVIEW, "Reviewed", 2L, alarmStatus,
                alarm));
        var alarmRestriction = persist(new AlarmRestriction("SHELVING", "Synthetic triage", REVIEW, END, START, 2L,
                41L, alarm));
        var alarmClosure = persist(new AlarmClosure(REVIEW, END, "Resolved", 3L, 42L, alarm));
        var incidentType = persist(new IncidentClassification("TYPE", "OPERATIONS", null, null, "Operations", null,
                null, true));
        var incidentSeverity = persist(new IncidentClassification("SEVERITY", "MAJOR", null, null, "Major", null,
                3, true));
        var incidentStatus = persist(new IncidentClassification("STATUS", "REPORTED", null, null, "Reported", null,
                null, true));
        var linkType = persist(new IncidentClassification("LINK_TYPE", "RELATED", null, null, "Related", null,
                null, true));
        var impactLevel = persist(new IncidentClassification("IMPACT_LEVEL", "LOCAL", null, null, "Local", null,
                null, true));
        var incident = persist(new Incident("INC_001", "Synthetic incident", null, "ALARM", "Alarm-A", START,
                START, REVIEW, "Test location", "trace-a", 2L, 5L, 1L, "PIPELINE_SEGMENT", 31L, 21L, alarm.getId(),
                51L, incidentType, incidentSeverity, incidentStatus));
        var relatedIncident = persist(new Incident("INC_002", "Related case", null, "MANUAL", null, START, null,
                REVIEW, null, "trace-b", 2L, null, 1L, null, null, null, null, null, incidentType,
                incidentSeverity, incidentStatus));
        var incidentLink = persist(new IncidentLink(REVIEW, "Shared synthetic evidence", 2L, incident,
                relatedIncident, linkType));
        var incidentImpact = persist(new IncidentImpact("PIPELINE_SEGMENT", d("12.5"), 15L, "Estimated loss",
                REVIEW, 31L, 21L, 61L, 81L, 2L, incident, impactLevel));
        var incidentAction = persist(new IncidentResponseAction(1, "Validate source evidence", REVIEW, END, REVIEW,
                "Evidence checked", 3L, 2L, 3L, incident));
        var investigation = persist(new IncidentInvestigation(1, "Synthetic findings", "Synthetic root cause",
                REVIEW, 2L, 81L, incident));
        var incidentClosure = persist(new IncidentClosure(REVIEW, REVIEW, END, "Evidence reviewed", 3L, 42L,
                incident, investigation));
        var programType = persist(new IntegrityClassification("PROGRAM_TYPE", "INSPECTION", null, null,
                "Inspection", null, null, true));
        var findingType = persist(new IntegrityClassification("FINDING_TYPE", "INDICATION", null, null,
                "Indication", null, null, true));
        var defectType = persist(new IntegrityClassification("DEFECT_TYPE", "METAL_LOSS", null, null, "Metal loss",
                null, null, true));
        var assessmentType = persist(new IntegrityClassification("ASSESSMENT_TYPE", "REVIEW", null, null, "Review",
                null, null, true));
        var assessmentOutcome = persist(new IntegrityClassification("ASSESSMENT_OUTCOME", "ACTION", null, null,
                "Action", null, null, true));
        var caseStatus = persist(new IntegrityClassification("CASE_STATUS", "RECORDED", null, null, "Recorded",
                null, null, true));
        var program = persist(new IntegrityProgram("PROG_001", "Inspection program", null, START, END, 1L,
                programType));
        var campaign = persist(new InspectionCampaign("CMP_001", "Inspection campaign", START, REVIEW, 1L, program));
        var inspectionRun = persist(new InspectionRun("RUN_001", START, REVIEW, "VISUAL", "Synthetic tool", 2L,
                31L, 21L, 81L, campaign));
        var finding = persist(new InspectionFinding(1, REVIEW, d("100.25"), "Synthetic indication", 2L, 81L,
                inspectionRun, findingType));
        var defect = persist(new PipelineDefect("DEF_001", REVIEW, null, finding, defectType));
        var domain = persist(new MeasurementDomain("LENGTH", null, null, "Length"));
        var unit = persist(new MeasurementUnit("MM", null, null, "Millimetre", "mm", domain));
        var metric = persist(new MeasurementMetric("DEFECT_DEPTH", null, null, "Defect depth", null, null, null, true, domain));
        var reference = measurementReferences.resolve(metric.getId(), unit.getId(), true);
        var measurement = persist(new DefectMeasurement(1, REVIEW, d("2.5"), "GAUGE",
                unit.getId(), metric.getId(), 2L, 81L, defect, reference));
        var assessment = persist(new IntegrityAssessment("ASM_001", "REVIEW", "method-v1", "Synthetic assessment",
                REVIEW, REVIEW, 2L, 3L, 42L, 81L, 31L, 21L, program, defect, assessmentType, assessmentOutcome));
        var recommendation = persist(new IntegrityRecommendation(1, "Review the synthetic indication", REVIEW, END,
                2L, 92L, assessment));
        var integrityCase = persist(new IntegrityCase("INT_001", "Tracked indication", REVIEW, END,
                "Evidence reviewed", 2L, 3L, 42L, assessment, caseStatus));
        var leakMethod = persist(new LeakClassification("METHOD", "SYNTHETIC", null, null, "Synthetic source",
                null, null, true));
        var leakStatus = persist(new LeakClassification("CASE_STATUS", "REVIEWED", null, null, "Reviewed", null,
                null, true));
        var leakCandidate = persist(new LeakCandidate("LEAK_001", REVIEW, START, "trace-c", "Synthetic candidate",
                "method-v1", 31L, 21L, 2L, leakMethod));
        var leakEvidence = persist(new LeakEvidenceLink(1, REVIEW, "QUALIFYING", "TRUSTED_TELEMETRY", 51L, 2L,
                leakCandidate));
        var localization = persist(new LeakLocalizationEstimate(1, REVIEW, d("99"), d("100"), d("101"), d("0.5"),
                null, 2L, leakCandidate));
        var leakCase = persist(new LeakDetectionCase("LC_001", REVIEW, "Synthetic case", 2L, 1L, leakCandidate));
        var leakDecision = persist(new LeakCaseDecision(1, END, "Escalation recorded", "ESCALATE", 3L, 42L,
                alarm.getId(), null, 81L, leakCase, leakStatus));
        var hseType = persist(new HseClassification("CASE_TYPE", "OBSERVATION", null, null, "Observation", null,
                null, true));
        var hseSeverity = persist(new HseClassification("SEVERITY", "LOW", null, null, "Low", null, 1, true));
        var obligationType = persist(new HseClassification("OBLIGATION_TYPE", "INTERNAL", null, null, "Internal",
                null, null, true));
        var complianceOutcome = persist(new HseClassification("COMPLIANCE_OUTCOME", "RECORDED", null, null,
                "Recorded", null, null, true));
        var permitType = persist(new HseClassification("PERMIT_TYPE", "GENERAL", null, null, "General", null, null,
                true));
        var permitStatus = persist(new HseClassification("PERMIT_STATUS", "APPROVED", null, null, "Approved", null,
                null, true));
        var hseCase = persist(new HseCase("HSE_001", "Synthetic observation", null, START, REVIEW, "trace-d", 2L,
                1L, incident.getId(), "FACILITY", 32L, 21L, hseType, hseSeverity));
        var correctiveAction = persist(new HseCorrectivePreventiveAction(1, "CORRECTIVE", "Review evidence",
                REVIEW, END, REVIEW, END, "Independently reviewed", 2L, 2L, 3L, 81L, hseCase));
        var hseClosure = persist(new HseClosure(END, "Evidence verified", 3L, 42L, 81L, hseCase));
        var obligation = persist(new ComplianceObligation("OBL_001", 1, "Synthetic obligation",
                "Synthetic standard", START, END, 1L, 81L, obligationType));
        var complianceAssessment = persist(new ComplianceAssessment("COMP_001", REVIEW, END, "Recorded evidence",
                2L, 81L, obligation, complianceOutcome, hseCase));
        var permit = persist(new PermitToWork("PERM_001", "Synthetic permit", "Review synthetic asset", "FACILITY",
                START, REVIEW, END, REVIEW, 32L, 2L, 3L, 42L, 81L, permitType, permitStatus, hseCase));

        entityManager.flush();
        entityManager.clear();
        assertThat(entityManager.find(AlarmClassification.class, alarmType.getId())).isNotNull();
        assertThat(entityManager.find(Alarm.class, alarm.getId())).isNotNull();
        assertThat(entityManager.find(AlarmLifecycleEvent.class, alarmEvent.getId())).isNotNull();
        assertThat(entityManager.find(AlarmRestriction.class, alarmRestriction.getId())).isNotNull();
        assertThat(entityManager.find(AlarmClosure.class, alarmClosure.getId())).isNotNull();
        assertThat(entityManager.find(IncidentClassification.class, incidentType.getId())).isNotNull();
        assertThat(entityManager.find(Incident.class, incident.getId())).isNotNull();
        assertThat(entityManager.find(IncidentLink.class, incidentLink.getId())).isNotNull();
        assertThat(entityManager.find(IncidentImpact.class, incidentImpact.getId())).isNotNull();
        assertThat(entityManager.find(IncidentResponseAction.class, incidentAction.getId())).isNotNull();
        assertThat(entityManager.find(IncidentInvestigation.class, investigation.getId())).isNotNull();
        assertThat(entityManager.find(IncidentClosure.class, incidentClosure.getId())).isNotNull();
        assertThat(entityManager.find(IntegrityClassification.class, programType.getId())).isNotNull();
        assertThat(entityManager.find(IntegrityProgram.class, program.getId())).isNotNull();
        assertThat(entityManager.find(InspectionCampaign.class, campaign.getId())).isNotNull();
        assertThat(entityManager.find(InspectionRun.class, inspectionRun.getId())).isNotNull();
        assertThat(entityManager.find(InspectionFinding.class, finding.getId())).isNotNull();
        assertThat(entityManager.find(PipelineDefect.class, defect.getId())).isNotNull();
        assertThat(entityManager.find(DefectMeasurement.class, measurement.getId())).isNotNull();
        assertThat(entityManager.find(IntegrityAssessment.class, assessment.getId())).isNotNull();
        assertThat(entityManager.find(IntegrityRecommendation.class, recommendation.getId())).isNotNull();
        assertThat(entityManager.find(IntegrityCase.class, integrityCase.getId())).isNotNull();
        assertThat(entityManager.find(LeakClassification.class, leakMethod.getId())).isNotNull();
        assertThat(entityManager.find(LeakCandidate.class, leakCandidate.getId())).isNotNull();
        assertThat(entityManager.find(LeakEvidenceLink.class, leakEvidence.getId())).isNotNull();
        assertThat(entityManager.find(LeakLocalizationEstimate.class, localization.getId())).isNotNull();
        assertThat(entityManager.find(LeakDetectionCase.class, leakCase.getId())).isNotNull();
        assertThat(entityManager.find(LeakCaseDecision.class, leakDecision.getId())).isNotNull();
        assertThat(entityManager.find(HseClassification.class, hseType.getId())).isNotNull();
        assertThat(entityManager.find(HseCase.class, hseCase.getId())).isNotNull();
        assertThat(entityManager.find(HseCorrectivePreventiveAction.class, correctiveAction.getId())).isNotNull();
        assertThat(entityManager.find(HseClosure.class, hseClosure.getId())).isNotNull();
        assertThat(entityManager.find(ComplianceObligation.class, obligation.getId())).isNotNull();
        assertThat(entityManager.find(ComplianceAssessment.class, complianceAssessment.getId())).isNotNull();
        assertThat(entityManager.find(PermitToWork.class, permit.getId())).isNotNull();
        assertThat(entityManager.find(Alarm.class, alarm.getId()).getSourceEventKey()).isEqualTo("Source-A");
        assertThat(entityManager.find(Alarm.class, caseDistinctAlarm.getId()).getSourceEventKey()).isEqualTo("source-a");
        assertThat(entityManager.find(AlarmLifecycleEvent.class, alarmEvent.getId()).getActorId()).isEqualTo(2L);
        assertThat(entityManager.find(AlarmRestriction.class, alarmRestriction.getId()).getEndsAt()).isEqualTo(END);
        assertThat(entityManager.find(IncidentImpact.class, incidentImpact.getId()).getEstimatedLoss()).isEqualByComparingTo(d("12.5"));
        assertThat(entityManager.find(IncidentClosure.class, incidentClosure.getId()).getIncidentInvestigation().getId())
                .isEqualTo(investigation.getId());
        assertThat(entityManager.find(DefectMeasurement.class, measurement.getId()).getMeasuredValue()).isEqualByComparingTo(d("2.5"));
        assertThat(entityManager.find(DefectMeasurement.class, measurement.getId()).getMeasurementMetricId()).isEqualTo(metric.getId());
        assertThat(entityManager.find(DefectMeasurement.class, measurement.getId()).getMeasurementUnitId()).isEqualTo(unit.getId());
        assertThat(entityManager.find(IntegrityAssessment.class, assessment.getId()).getTopologyRevisionId()).isEqualTo(21L);
        assertThat(entityManager.find(LeakLocalizationEstimate.class, localization.getId()).getUpperChainageM()).isEqualByComparingTo(d("101"));
        assertThat(entityManager.find(LeakCaseDecision.class, leakDecision.getId()).getAlarmId()).isEqualTo(alarm.getId());
        assertThat(entityManager.find(HseCorrectivePreventiveAction.class, correctiveAction.getId()).getVerifiedByActorId())
                .isEqualTo(3L);
        assertThat(entityManager.find(ComplianceAssessment.class, complianceAssessment.getId()).getComplianceObligation().getRevisionNumber())
                .isEqualTo(1);
        assertThat(entityManager.find(PermitToWork.class, permit.getId()).getWorkflowInstanceId()).isEqualTo(42L);
    }

    @Test
    void rejectsDuplicateAlarmSourceAndDanglingLocalReference() {
        var tx = new TransactionTemplate(transactions);
        assertThatThrownBy(() -> tx.executeWithoutResult(status -> {
            var type = persist(new AlarmClassification("TYPE", "DUP_TYPE", null, null, "Type", null, null, true));
            var severity = persist(new AlarmClassification("SEVERITY", "DUP_SEVERITY", null, null, "Severity", null, null, true));
            persist(new Alarm("DUP_ALM_1", "First", null, "MONITORING", "same-key", START, START,
                    "trace", 1L, 11L, null, null, null, null, type, severity));
            jdbc.update("""
                    INSERT INTO T_50_01_02 (F_01,F_02,F_04,F_05,F_06,F_07,F_08,F_09,F_10,F_15,F_16)
                    VALUES (?,?,?,?,?,?,?,?,?,?,?)
                    """, "DUP_ALM_2", "Second", "MONITORING", "same-key", Timestamp.from(START), Timestamp.from(START), "trace",
                    1L, 11L, type.getId(), severity.getId());
        })).isInstanceOf(DataIntegrityViolationException.class)
                .hasMessageContaining("T_50_01_02_UK_02");
        assertThatThrownBy(() -> tx.executeWithoutResult(status -> jdbc.update("""
                INSERT INTO T_50_01_05 (F_02,F_03,F_04,F_05,F_06) VALUES (?,?,?,?,?)
                """, Timestamp.from(END), "Missing alarm", 2L, 41L, Long.MAX_VALUE)))
                .isInstanceOf(DataIntegrityViolationException.class)
                .hasMessageContaining("T_50_01_05_FK_01");
    }

    @Test
    void rejectsDuplicateLeakCasesAndEvidence() {
        var tx = new TransactionTemplate(transactions);
        assertThatThrownBy(() -> tx.executeWithoutResult(status -> {
            var candidate = candidate();
            persist(new LeakDetectionCase("DUP_LC_1", REVIEW, "First case", 2L, 1L, candidate));
            jdbc.update("""
                    INSERT INTO T_50_04_05 (F_01,F_02,F_03,F_04,F_05,F_06) VALUES (?,?,?,?,?,?)
                    """, "DUP_LC_2", Timestamp.from(REVIEW), "Second case", 2L, 1L, candidate.getId());
        })).isInstanceOf(DataIntegrityViolationException.class)
                .hasMessageContaining("T_50_04_05_UK_02");
        assertThatThrownBy(() -> tx.executeWithoutResult(status -> {
            var candidate = candidate();
            persist(new LeakEvidenceLink(1, REVIEW, "QUALIFYING", "TRUSTED_TELEMETRY", 51L, 2L, candidate));
            jdbc.update("""
                    INSERT INTO T_50_04_03 (F_01,F_02,F_03,F_04,F_05,F_06,F_07) VALUES (?,?,?,?,?,?,?)
                    """, 2, Timestamp.from(REVIEW), "QUALIFYING", "TRUSTED_TELEMETRY", 51L, 2L, candidate.getId());
        })).isInstanceOf(DataIntegrityViolationException.class)
                .hasMessageContaining("T_50_04_03_UK_02");
    }

    private LeakCandidate candidate() {
        var method = persist(new LeakClassification("METHOD", "DUP_TEST", null, null, "Method", null, null, true));
        return persist(new LeakCandidate("DUP_CAND", REVIEW, START, "trace", null, "r1", 31L, 21L, 2L, method));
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
