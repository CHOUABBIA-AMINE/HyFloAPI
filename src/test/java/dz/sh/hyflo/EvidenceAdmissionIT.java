package dz.sh.hyflo;

import dz.sh.hyflo.modules.coordination.workflow.application.service.WorkflowDecisionEvidenceService;
import dz.sh.hyflo.modules.coordination.workflow.application.service.WorkflowDecisionEvidenceService.DecisionRequest;
import dz.sh.hyflo.modules.coordination.workflow.domain.model.WorkflowDecisionType;
import dz.sh.hyflo.modules.coordination.workflow.domain.model.WorkflowDefinition;
import dz.sh.hyflo.modules.coordination.workflow.domain.model.WorkflowInstance;
import dz.sh.hyflo.modules.coordination.workflow.domain.model.WorkflowState;
import dz.sh.hyflo.modules.coordination.workflow.domain.model.WorkflowStateHistory;
import dz.sh.hyflo.modules.coordination.workflow.domain.model.WorkflowTargetType;
import dz.sh.hyflo.modules.coordination.workflow.domain.model.WorkflowTransition;
import dz.sh.hyflo.modules.engineering.topology.application.service.TopologyRevisionEvidenceService;
import dz.sh.hyflo.modules.engineering.topology.application.service.TopologyRevisionEvidenceService.RevisionRequest;
import dz.sh.hyflo.modules.engineering.topology.application.service.TopologyRevisionEvidenceService.Subject;
import dz.sh.hyflo.modules.engineering.topology.domain.model.OperationalStatus;
import dz.sh.hyflo.modules.engineering.topology.domain.model.PipelineSystem;
import dz.sh.hyflo.modules.engineering.topology.domain.model.PipelineSystemType;
import dz.sh.hyflo.modules.engineering.topology.domain.model.TopologyNode;
import dz.sh.hyflo.modules.engineering.topology.domain.model.TopologyRevision;
import dz.sh.hyflo.modules.foundation.identity.application.service.SessionAuthenticationService.CurrentIdentity;
import dz.sh.hyflo.modules.foundation.identity.domain.model.Action;
import dz.sh.hyflo.modules.foundation.identity.domain.model.AuthorizationScope;
import dz.sh.hyflo.modules.foundation.identity.domain.model.IdentityProvider;
import dz.sh.hyflo.modules.foundation.identity.domain.model.LocalCredential;
import dz.sh.hyflo.modules.foundation.identity.domain.model.LoginSession;
import dz.sh.hyflo.modules.foundation.identity.domain.model.Permission;
import dz.sh.hyflo.modules.foundation.identity.domain.model.ResourceType;
import dz.sh.hyflo.modules.foundation.identity.domain.model.Role;
import dz.sh.hyflo.modules.foundation.identity.domain.model.RolePermission;
import dz.sh.hyflo.modules.foundation.identity.domain.model.User;
import dz.sh.hyflo.modules.foundation.identity.domain.model.UserRoleGrant;
import dz.sh.hyflo.modules.foundation.identity.domain.model.UserStatus;
import dz.sh.hyflo.modules.foundation.identity.domain.model.UserType;
import dz.sh.hyflo.modules.foundation.infra.domain.model.File;
import dz.sh.hyflo.modules.foundation.organization.domain.model.OrganizationUnit;
import dz.sh.hyflo.modules.foundation.organization.domain.model.OrganizationUnitStatus;
import dz.sh.hyflo.modules.foundation.organization.domain.model.OrganizationUnitType;
import dz.sh.hyflo.modules.foundation.reference.application.service.MeasurementReferenceService;
import dz.sh.hyflo.modules.foundation.reference.contract.MeasurementReference;
import dz.sh.hyflo.modules.foundation.reference.domain.model.MeasurementDomain;
import dz.sh.hyflo.modules.foundation.reference.domain.model.MeasurementMetric;
import dz.sh.hyflo.modules.foundation.reference.domain.model.MeasurementUnit;
import dz.sh.hyflo.modules.foundation.reference.domain.model.Product;
import dz.sh.hyflo.modules.intelligence.analytics.application.service.AnalyticsSourceEvidenceService;
import dz.sh.hyflo.modules.intelligence.analytics.domain.model.AnalyticsDataset;
import dz.sh.hyflo.modules.intelligence.analytics.domain.model.AnalyticsDatasetSource;
import dz.sh.hyflo.modules.intelligence.analytics.domain.model.AnalyticsDatasetVersion;
import dz.sh.hyflo.modules.intelligence.simulation.application.service.SimulationInputAdmissionService;
import dz.sh.hyflo.modules.intelligence.simulation.application.service.SimulationInputAdmissionService.InputRequest;
import dz.sh.hyflo.modules.intelligence.simulation.application.service.SimulationInputAdmissionService.ReferenceRequest;
import dz.sh.hyflo.modules.intelligence.simulation.domain.model.SimulationBoundaryCondition;
import dz.sh.hyflo.modules.intelligence.simulation.domain.model.SimulationInputReference;
import dz.sh.hyflo.modules.intelligence.simulation.domain.model.SimulationInputSnapshot;
import dz.sh.hyflo.modules.intelligence.simulation.domain.model.SimulationModel;
import dz.sh.hyflo.modules.intelligence.simulation.domain.model.SimulationModelVersion;
import dz.sh.hyflo.modules.intelligence.simulation.domain.model.SimulationScenario;
import dz.sh.hyflo.modules.intelligence.simulation.domain.model.SimulationScenarioVersion;
import dz.sh.hyflo.modules.operation.custody.application.service.CustodyEvidenceAdmissionService;
import dz.sh.hyflo.modules.operation.custody.application.service.CustodyEvidenceAdmissionService.CalculationRequest;
import dz.sh.hyflo.modules.operation.custody.domain.model.CustodyAgreement;
import dz.sh.hyflo.modules.operation.custody.domain.model.CustodyDirection;
import dz.sh.hyflo.modules.operation.custody.domain.model.CustodyMeasurementPeriod;
import dz.sh.hyflo.modules.operation.custody.domain.model.CustodyMeasurementSnapshot;
import dz.sh.hyflo.modules.operation.custody.domain.model.CustodyMeteringSystem;
import dz.sh.hyflo.modules.operation.custody.domain.model.CustodyQuantityCalculation;
import dz.sh.hyflo.modules.operation.custody.domain.model.CustodyStatus;
import dz.sh.hyflo.modules.operation.custody.domain.model.CustodyTransferPoint;
import dz.sh.hyflo.modules.operation.planning.application.service.PlanningEvidenceAdmissionService;
import dz.sh.hyflo.modules.operation.planning.application.service.PlanningEvidenceAdmissionService.NominationRequest;
import dz.sh.hyflo.modules.operation.planning.domain.model.Nomination;
import dz.sh.hyflo.modules.operation.planning.domain.model.OperationalPlan;
import dz.sh.hyflo.modules.operation.planning.domain.model.PlanRevision;
import dz.sh.hyflo.modules.operation.planning.domain.model.PlanStatus;
import dz.sh.hyflo.modules.operation.planning.domain.model.PlanningPeriod;
import dz.sh.hyflo.modules.operation.reporting.application.service.ReportInputEvidenceService;
import dz.sh.hyflo.modules.operation.reporting.domain.model.ReportDefinition;
import dz.sh.hyflo.modules.operation.reporting.domain.model.ReportDefinitionRevision;
import dz.sh.hyflo.modules.operation.reporting.domain.model.ReportInputSnapshot;
import dz.sh.hyflo.modules.operation.reporting.domain.model.ReportRequest;
import dz.sh.hyflo.modules.operation.reporting.domain.model.ReportRun;
import dz.sh.hyflo.modules.operation.reporting.domain.model.ReportStatus;
import dz.sh.hyflo.modules.operation.telemetry.application.service.TelemetryQualificationService;
import dz.sh.hyflo.modules.operation.telemetry.application.service.TelemetryQualificationService.CodePair;
import dz.sh.hyflo.modules.operation.telemetry.application.service.TelemetryQualificationService.QualificationRequest;
import dz.sh.hyflo.modules.operation.telemetry.domain.model.DataSource;
import dz.sh.hyflo.modules.operation.telemetry.domain.model.QualityFlag;
import dz.sh.hyflo.modules.operation.telemetry.domain.model.ReadingSourceNature;
import dz.sh.hyflo.modules.operation.telemetry.domain.model.TelemetryPoint;
import dz.sh.hyflo.modules.operation.telemetry.domain.model.TelemetryPointBinding;
import dz.sh.hyflo.modules.operation.telemetry.domain.model.TelemetryQualityAssessment;
import dz.sh.hyflo.modules.operation.telemetry.domain.model.TelemetryReading;
import dz.sh.hyflo.modules.operation.telemetry.domain.model.TrustedTelemetryReading;
import dz.sh.hyflo.modules.operation.telemetry.domain.model.ValidationStatus;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.math.BigDecimal;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.transaction.IllegalTransactionStateException;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.mysql.MySQLContainer;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@Testcontainers
@ActiveProfiles("test")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
@Transactional
class EvidenceAdmissionIT {
    private static final Instant START = Instant.parse("2026-11-29T08:00:00Z");
    private static final Instant END = START.plusSeconds(3600);
    private static final String PERMISSION = "evidence.verify";
    private static final byte[] RETAINED_TELEMETRY = bytes("synthetic telemetry evidence");
    private static final byte[] RETAINED_CUSTODY = bytes("synthetic method and standard-volume conversion evidence");
    private static final Map<String, Set<CodePair>> POLICY = Map.of(
            "CUSTODY", Set.of(new CodePair("ACCEPTED", "GOOD")),
            "SIMULATION", Set.of(new CodePair("ACCEPTED", "GOOD")));

    @SuppressWarnings("resource")
    @Container
    static final MySQLContainer MYSQL = new MySQLContainer("mysql:8.4")
            .withDatabaseName("hyflo_evidence_test").withUsername("hyflo_test")
            .withPassword("synthetic-db-password");

    @DynamicPropertySource
    static void datasource(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", MYSQL::getJdbcUrl);
        registry.add("spring.datasource.username", MYSQL::getUsername);
        registry.add("spring.datasource.password", MYSQL::getPassword);
    }

    @PersistenceContext EntityManager em;
    @Autowired TopologyRevisionEvidenceService topology;
    @Autowired AnalyticsSourceEvidenceService analytics;
    @Autowired ReportInputEvidenceService reports;
    @Autowired TelemetryQualificationService telemetry;
    @Autowired WorkflowDecisionEvidenceService workflow;
    @Autowired PlanningEvidenceAdmissionService planning;
    @Autowired CustodyEvidenceAdmissionService custody;
    @Autowired SimulationInputAdmissionService simulation;
    @Autowired MeasurementReferenceService measurements;
    @Autowired JdbcTemplate jdbc;
    @Autowired PlatformTransactionManager transactions;

    private long company;
    private long otherCompany;
    private CurrentIdentity signer;
    private CurrentIdentity otherSigner;
    private UserRoleGrant grant;
    private long serial;

    @BeforeEach
    void authorizeSyntheticOwner() {
        var kind = persist(new OrganizationUnitType(OrganizationUnitType.COMPANY_CODE, null, null, "Company"));
        var activeCompany = persist(new OrganizationUnitStatus(OrganizationUnitStatus.ACTIVE_CODE, null, null, "Active"));
        LocalDate day = LocalDate.now(ZoneOffset.UTC).minusDays(1);
        company = persist(new OrganizationUnit("EVIDENCE_A", null, null, "Evidence A", kind, null, day, null, activeCompany)).getId();
        otherCompany = persist(new OrganizationUnit("EVIDENCE_B", null, null, "Evidence B", kind, null, day, null, activeCompany)).getId();
        var local = persist(IdentityProvider.local());
        var pending = persist(new UserStatus(UserStatus.PENDING_CODE, "Pending"));
        var active = persist(new UserStatus(UserStatus.ACTIVE_CODE, "Active"));
        var human = persist(new UserType(UserType.HUMAN_CODE, null, null, "Human"));
        var actor = persist(new User(local, "evidence-signer", "signer@example.invalid", null, company, pending, human));
        var alternate = persist(new User(local, "evidence-other", "other@example.invalid", null, company, pending, human));
        Instant now = Instant.now();
        actor.activate(persist(new LocalCredential(actor, "synthetic-fixture-hash", now)), active);
        alternate.activate(persist(new LocalCredential(alternate, "synthetic-fixture-hash", now)), active);
        var session = persist(new LoginSession(actor, now.minusSeconds(10), now.plusSeconds(1800)));
        var alternateSession = persist(new LoginSession(alternate, now.minusSeconds(10), now.plusSeconds(1800)));
        signer = new CurrentIdentity(actor.getId(), actor.getUsername(), session.getId());
        otherSigner = new CurrentIdentity(alternate.getId(), alternate.getUsername(), alternateSession.getId());
        var action = persist(new Action("verify", "Verify"));
        var resource = persist(new ResourceType("evidence", "Evidence"));
        var permission = persist(new Permission(PERMISSION, "Verify evidence", action, resource));
        var role = persist(new Role("evidence-verifier", "Evidence verifier"));
        persist(new RolePermission(role, permission));
        grant = persist(new UserRoleGrant(actor, role, AuthorizationScope.global(company), "Synthetic admission",
                now.minusSeconds(10), now.plusSeconds(1800), actor));
        persist(new UserRoleGrant(actor, role, AuthorizationScope.global(otherCompany), "Synthetic other scope",
                now.minusSeconds(10), now.plusSeconds(1800), actor));
        persist(new UserRoleGrant(alternate, role, AuthorizationScope.global(company), "Alternate issuer",
                now.minusSeconds(10), now.plusSeconds(1800), actor));
        authenticate(signer);
    }

    @AfterEach
    void clearAuthentication() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void verifiesExactRetainedTopologyAndConsumerSources() {
        var fixture = topologyFixture(company);
        var later = revision(fixture.system(), 2, fixture.bytes());
        var foreign = topologyFixture(otherCompany);
        var duplicateBytes = bytes(new String(fixture.bytes(), UTF_8) + "TOPOLOGY_NODE:" + fixture.nodeA() + "\n");
        var duplicate = revision(fixture.system(), 3, duplicateBytes);
        var malformedBytes = bytes("TOPOLOGY_NODE:invalid");
        var malformed = revision(fixture.system(), 4, malformedBytes);
        long source = analyticsSource(fixture.revision(), fixture.revision().getSnapshotFileId()).getId();
        long wrongFile = analyticsSource(fixture.revision(), later.getSnapshotFileId()).getId();
        long report = reportSource(fixture.revision()).getId();
        reload();

        var pin = pin(fixture);
        assertThat(topology.requirePublished(pin).revisionId()).isEqualTo(fixture.revision().getId()).isNotEqualTo(later.getId());
        assertThat(analytics.requireTopologySource(source, pin).revisionId()).isEqualTo(fixture.revision().getId());
        assertThat(reports.requireTopologySource(report, pin).fileId()).isEqualTo(fixture.revision().getSnapshotFileId());
        reject(() -> analytics.requireTopologySource(wrongFile, pin));
        reject(() -> reports.requireTopologySource(report, revisionRequest(later, fixture.bytes(), Set.of(), company)));
        reject(() -> topology.requirePublished(new RevisionRequest(signer, company, PERMISSION, fixture.system().getId(),
                fixture.revision().getId(), 2, fixture.bytes(), Set.of())));
        reject(() -> topology.requirePublished(revisionRequest(fixture.revision(), null, Set.of(), company)));
        byte[] differentBytes = fixture.bytes().clone();
        differentBytes[0] = 'A';
        reject(() -> topology.requirePublished(revisionRequest(fixture.revision(), differentBytes, Set.of(), company)));
        reject(() -> topology.requirePublished(revisionRequest(duplicate, duplicateBytes, Set.of(), company)));
        reject(() -> topology.requirePublished(revisionRequest(malformed, malformedBytes, Set.of(), company)));
        reject(() -> topology.requirePublished(revisionRequest(fixture.revision(), fixture.bytes(),
                Set.of(new Subject("TOPOLOGY_NODE", fixture.liveOnlyNode())), company)));
        reject(() -> topology.requirePublished(revisionRequest(foreign.revision(), foreign.bytes(), Set.of(), company)));
        assertThatThrownBy(() -> topology.requirePublished(new RevisionRequest(signer, company, "absent.verify",
                fixture.system().getId(), Long.MAX_VALUE, 1, null, Set.of()))).isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void qualifiesTelemetryOnlyForTheSelectedPurpose() {
        var fixture = topologyFixture(company);
        var accepted = telemetryFixture(fixture, "ACCEPTED", true, company);
        var rejected = telemetryFixture(fixture, "REJECTED", true, company);
        var retired = telemetryFixture(fixture, "ACCEPTED", false, company);
        var foreign = telemetryFixture(fixture, "ACCEPTED", true, otherCompany);
        var mismatched = telemetryFixture(fixture, "ACCEPTED", true, company);
        assertThat(jdbc.update("UPDATE T_40_01_13 SET F_10=? WHERE F_00=?", accepted.rawId(), mismatched.trustedId()))
                .isEqualTo(1);
        reload();

        var reading = telemetry.requireQualified(qualification(accepted, "CUSTODY"));
        assertThat(reading.rawReadingId()).isEqualTo(accepted.rawId());
        assertThat(reading.assessmentId()).isEqualTo(accepted.assessmentId());
        assertThat(reading.assessedByActorId()).isEqualTo(signer.userId());
        assertThat(reading.assessedAt()).isEqualTo(START.plusSeconds(150));
        assertThat(reading.numericValue()).isEqualByComparingTo(d("100"));
        assertThat(reading.unitId()).isEqualTo(accepted.reference().unitId());
        assertThat(reading.volumeBasis()).isEqualTo("STANDARD");
        reject(() -> telemetry.requireQualified(qualification(rejected, "CUSTODY")));
        reject(() -> telemetry.requireQualified(new QualificationRequest(signer, company, PERMISSION,
                retired.trustedId(), retired.rawId(), "CUSTODY", Map.of("CUSTODY", Set.of(new CodePair("RETIRED", "GOOD"))))));
        reject(() -> telemetry.requireQualified(qualification(foreign, "CUSTODY")));
        reject(() -> telemetry.requireQualified(new QualificationRequest(signer, company, PERMISSION,
                mismatched.trustedId(), accepted.rawId(), "CUSTODY", POLICY)));
        reject(() -> telemetry.requireQualified(qualification(accepted, "UNCONFIGURED")));
        reject(() -> telemetry.requireQualified(new QualificationRequest(signer, company, PERMISSION,
                accepted.trustedId(), rejected.rawId(), "CUSTODY", POLICY)));
        reject(() -> telemetry.requireQualified(new QualificationRequest(signer, company, PERMISSION,
                Long.MAX_VALUE, accepted.rawId(), "CUSTODY", POLICY)));
    }

    @Test
    void bindsWorkflowDecisionsToExactTargetsAndCurrentAuthority() {
        var publication = decision("topology", "PIPELINE_SYSTEM", 101L, "4", true);
        var approval = decision("planning", "OPERATIONAL_PLAN", 102L, "2", true);
        var safety = decision("safety", "ALARM", 103L, "draft-3", true);
        var risk = decision("risk", "RISK_ASSESSMENT", 104L, "Matrix:7", true);
        var selfApproval = decision("risk", "RISK_ASSESSMENT", 105L, "8", false);
        reload();
        for (var request : List.of(publication, approval, safety, risk)) {
            assertThat(workflow.requireDecision(request).actorId()).isEqualTo(signer.userId());
        }
        reject(() -> workflow.requireDecision(new DecisionRequest(signer, company, PERMISSION, risk.instanceId(),
                risk.owningModule(), risk.targetKind(), risk.targetId(), "matrix:7", risk.decisionCode(), true)));
        reject(() -> workflow.requireDecision(new DecisionRequest(signer, company, PERMISSION, risk.instanceId(),
                risk.owningModule(), "ALARM", risk.targetId(), risk.targetRevision(), risk.decisionCode(), true)));
        reject(() -> workflow.requireDecision(new DecisionRequest(signer, company, PERMISSION, risk.instanceId(),
                risk.owningModule(), risk.targetKind(), safety.targetId(), risk.targetRevision(), risk.decisionCode(), true)));
        reject(() -> workflow.requireDecision(new DecisionRequest(signer, company, PERMISSION, risk.instanceId(),
                risk.owningModule(), risk.targetKind(), risk.targetId(), risk.targetRevision(), "REJECT", true)));
        reject(() -> workflow.requireDecision(new DecisionRequest(signer, company, PERMISSION, selfApproval.instanceId(),
                selfApproval.owningModule(), selfApproval.targetKind(), selfApproval.targetId(), selfApproval.targetRevision(),
                selfApproval.decisionCode(), true)));

        authenticate(otherSigner);
        reject(() -> workflow.requireDecision(new DecisionRequest(otherSigner, company, PERMISSION, risk.instanceId(),
                risk.owningModule(), risk.targetKind(), risk.targetId(), risk.targetRevision(), risk.decisionCode(), true)));
        authenticate(signer);
        var actor = em.find(User.class, signer.userId());
        em.find(UserRoleGrant.class, grant.getId()).revoke(Instant.now().minusMillis(1), actor);
        reload();
        assertThatThrownBy(() -> workflow.requireDecision(risk)).isInstanceOf(AccessDeniedException.class);
        assertThatThrownBy(() -> workflow.requireDecision(new DecisionRequest(signer, company, "absent.verify",
                Long.MAX_VALUE, "risk", "RISK_ASSESSMENT", 1L, "1", "APPROVE", true)))
                .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void checksNominationAndCustodyAgainstOwningEvidence() {
        var network = topologyFixture(company);
        var measured = telemetryFixture(network, "ACCEPTED", true, company);
        var planPeriod = persist(new PlanningPeriod("EVIDENCE_PLAN_PERIOD", null, null, "Planning window",
                START, END, "UTC", company));
        var plan = persist(new OperationalPlan("EVIDENCE_PLAN", null, null, "Synthetic plan", "PIPELINE_SYSTEM",
                START, network.productId(), network.system().getId(), company, signer.userId(), planPeriod));
        var approval = decision("planning", "OPERATIONAL_PLAN", plan.getId(), "1", true);
        var status = persist(new PlanStatus("APPROVED", null, null, "Approved", null, null, null, true));
        var version = persist(new PlanRevision(1, null, null, null, START, START.plusSeconds(1),
                START.plusSeconds(4), otherSigner.userId(), otherSigner.userId(), signer.userId(),
                approval.instanceId(), plan, status, null));
        long unitId = measured.reference().unitId();
        var nomination = nomination(network, version, network.productId(), END, "TOPOLOGY_NODE", unitId);
        var badPeriod = nomination(network, version, network.productId(), END, "TOPOLOGY_NODE", unitId);
        assertThat(jdbc.update("UPDATE T_40_03_07 SET F_03=? WHERE F_00=?",
                java.sql.Timestamp.from(END.plusSeconds(1)), badPeriod.getId())).isEqualTo(1);
        var wrongKind = nomination(network, version, network.productId(), END, "PIPELINE", unitId);
        var wrongProduct = nomination(network, version, network.productId() + 1000, END, "TOPOLOGY_NODE", unitId);
        var wrongUnit = nomination(network, version, network.productId(), END, "TOPOLOGY_NODE", pressureUnit().getId());
        var conversion = custodyFixture(network, measured);
        reload();

        var pin = pin(network);
        assertThat(planning.requireNomination(nominationRequest(nomination, pin, approval)).nominationId())
                .isEqualTo(nomination.getId());
        for (var invalid : List.of(badPeriod, wrongKind, wrongProduct, wrongUnit)) {
            reject(() -> planning.requireNomination(nominationRequest(invalid, pin, approval)));
        }
        reject(() -> planning.requireNomination(nominationRequest(nomination, pin, new DecisionRequest(signer, company,
                PERMISSION, approval.instanceId(), "planning", "OPERATIONAL_PLAN", plan.getId(), "2", "APPROVE", true))));
        reject(() -> planning.requireNomination(nominationRequest(nomination, revisionRequest(network.revision(),
                network.bytes(), Set.of(), otherCompany), approval)));

        var qualified = qualification(measured, "CUSTODY");
        assertThat(custody.requireCalculation(calculationRequest(conversion, conversion.validId(), qualified,
                "EVIDENCE_METHOD", sha(RETAINED_CUSTODY))).correctedQuantity()).isEqualByComparingTo(d("98"));
        for (long invalid : conversion.invalidIds()) {
            reject(() -> custody.requireCalculation(calculationRequest(conversion, invalid, qualified,
                    "EVIDENCE_METHOD", sha(RETAINED_CUSTODY))));
        }
        reject(() -> custody.requireCalculation(calculationRequest(conversion, conversion.validId(), qualified,
                "WRONG_METHOD", sha(RETAINED_CUSTODY))));
        reject(() -> custody.requireCalculation(calculationRequest(conversion, conversion.validId(), qualified,
                "EVIDENCE_METHOD", "a".repeat(64))));
        reject(() -> custody.requireCalculation(calculationRequest(conversion, conversion.validId(),
                qualification(measured, "SIMULATION"), "EVIDENCE_METHOD", sha(RETAINED_CUSTODY))));
        reject(() -> custody.requireCalculation(new CalculationRequest(signer, company, PERMISSION, conversion.validId(),
                Long.MAX_VALUE, qualified, "EVIDENCE_METHOD", sha(RETAINED_CUSTODY), RETAINED_CUSTODY)));
    }

    @Test
    void checksSteadyAndTransientSimulationInputsBeforeAdmission() {
        var network = topologyFixture(company);
        var measured = telemetryFixture(network, "ACCEPTED", true, company);
        var pa = pressureUnit();
        var pin = pin(network);
        var steady = simulationFixture(network, measured, "STEADY", List.of(
                new Boundary(network.nodeA(), null, "ABSOLUTE", pa.getId())), "TRUSTED_TELEMETRY", false);
        var transientInput = simulationFixture(network, measured, "TRANSIENT", List.of(
                new Boundary(network.nodeA(), START, "ABSOLUTE", pa.getId()),
                new Boundary(network.nodeA(), END, "ABSOLUTE", pa.getId())), "TRUSTED_TELEMETRY", false);
        List<SimulationFixture> invalid = List.of(
                simulationFixture(network, measured, "STEADY", List.of(), "TRUSTED_TELEMETRY", false),
                simulationFixture(network, measured, "STEADY", List.of(new Boundary(network.liveOnlyNode(), null, "ABSOLUTE", pa.getId())), "TRUSTED_TELEMETRY", false),
                simulationFixture(network, measured, "STEADY", List.of(new Boundary(network.nodeA(), null, "ABSOLUTE", measured.reference().unitId())), "TRUSTED_TELEMETRY", false),
                simulationFixture(network, measured, "STEADY", List.of(new Boundary(network.nodeA(), null, null, pa.getId())), "TRUSTED_TELEMETRY", false),
                simulationFixture(network, measured, "STEADY", List.of(new Boundary(network.nodeA(), null, "ABSOLUTE", pa.getId()),
                        new Boundary(network.nodeA(), null, "ABSOLUTE", pa.getId())), "TRUSTED_TELEMETRY", false),
                simulationFixture(network, measured, "STEADY", List.of(new Boundary(network.nodeA(), START, "ABSOLUTE", pa.getId())), "TRUSTED_TELEMETRY", false),
                simulationFixture(network, measured, "TRANSIENT", List.of(new Boundary(network.nodeA(), null, "ABSOLUTE", pa.getId())), "TRUSTED_TELEMETRY", false),
                simulationFixture(network, measured, "TRANSIENT", List.of(new Boundary(network.nodeA(), START, "ABSOLUTE", pa.getId())), "TRUSTED_TELEMETRY", false),
                simulationFixture(network, measured, "TRANSIENT", List.of(new Boundary(network.nodeA(), END, "ABSOLUTE", pa.getId()),
                        new Boundary(network.nodeA(), START, "ABSOLUTE", pa.getId())), "TRUSTED_TELEMETRY", false),
                simulationFixture(network, measured, "STEADY", List.of(new Boundary(network.nodeA(), null, "ABSOLUTE", pa.getId())), "PLAN_REVISION", false),
                simulationFixture(network, measured, "STEADY", List.of(new Boundary(network.nodeA(), null, "ABSOLUTE", pa.getId())), "TRUSTED_TELEMETRY", true));
        var wrongRevision = revision(network.system(), 2, network.bytes());
        reload();

        var accepted = simulation.requireComplete(inputRequest(steady, pin, steady.manifest(), steady.requests()));
        assertThat(accepted.referenceIds()).containsExactlyElementsOf(steady.requests().stream().map(ReferenceRequest::referenceId).toList());
        assertThat(accepted.topologyRevisionId()).isEqualTo(network.revision().getId());
        var admittedTransient = simulation.requireComplete(inputRequest(transientInput, pin, transientInput.manifest(),
                transientInput.requests()));
        assertThat(admittedTransient.scenarioVersionId()).isNotEqualTo(accepted.scenarioVersionId());
        assertThatThrownBy(() -> jdbc.update("""
                UPDATE T_60_03_06 AS later
                JOIN T_60_03_06 AS earlier ON earlier.F_11 = later.F_11 AND earlier.F_01 = 1
                SET later.F_04 = earlier.F_04
                WHERE later.F_11 = ? AND later.F_01 = 2
                """, admittedTransient.scenarioVersionId()))
                .isInstanceOf(DuplicateKeyException.class)
                .hasRootCauseInstanceOf(SQLIntegrityConstraintViolationException.class)
                .rootCause().isInstanceOfSatisfying(SQLIntegrityConstraintViolationException.class, cause -> {
                    assertThat(cause.getSQLState()).isEqualTo("23000");
                    assertThat(cause.getErrorCode()).isEqualTo(1062);
                    assertThat(cause.getMessage()).contains("T_60_03_06_UK_02");
                });
        for (var item : invalid) {
            reject(() -> simulation.requireComplete(inputRequest(item, pin, item.manifest(), item.requests())));
        }
        reject(() -> simulation.requireComplete(inputRequest(steady, pin, steady.manifest(), List.of())));
        var unexpected = new ArrayList<>(steady.requests());
        unexpected.add(new ReferenceRequest(Long.MAX_VALUE, null, null));
        reject(() -> simulation.requireComplete(inputRequest(steady, pin, steady.manifest(), unexpected)));
        byte[] wrongBytes = steady.manifest().clone();
        wrongBytes[0] = '9';
        reject(() -> simulation.requireComplete(inputRequest(steady, pin, wrongBytes, steady.requests())));
        reject(() -> simulation.requireComplete(inputRequest(steady,
                revisionRequest(wrongRevision, network.bytes(), Set.of(), company), steady.manifest(), steady.requests())));

        var noTransaction = new TransactionTemplate(transactions);
        noTransaction.setPropagationBehavior(TransactionDefinition.PROPAGATION_NOT_SUPPORTED);
        noTransaction.executeWithoutResult(status ->
                assertThatThrownBy(() -> simulation.requireComplete(inputRequest(steady, pin, steady.manifest(), steady.requests())))
                        .isInstanceOf(IllegalTransactionStateException.class));
    }

    private record Network(PipelineSystem system, TopologyRevision revision, byte[] bytes, long nodeA, long nodeB,
            long liveOnlyNode, long productId) { }

    private Network topologyFixture(long owner) {
        String prefix = key();
        var product = persist(new Product(prefix + "_PRODUCT", null, null, "Synthetic gas",
                null, null, null, null, null, true, null, null));
        var kind = persist(new PipelineSystemType(prefix + "_SYS_TYPE", null, null, "System type", true));
        var status = persist(new OperationalStatus(prefix + "_OP_STATUS", null, null, "Operational", true));
        var system = persist(new PipelineSystem(prefix + "_SYS", null, null, "Evidence system", null, null,
                product.getId(), owner, kind, status));
        long a = persist(new TopologyNode(prefix + "_A", "Node A", null, null, status)).getId();
        long b = persist(new TopologyNode(prefix + "_B", "Node B", null, null, status)).getId();
        long live = persist(new TopologyNode(prefix + "_LIVE", "Live node", null, null, status)).getId();
        byte[] snapshot = bytes("PIPELINE_SYSTEM:" + system.getId() + "\nTOPOLOGY_NODE:" + a + "\nTOPOLOGY_NODE:" + b + "\n");
        return new Network(system, revision(system, 1, snapshot), snapshot, a, b, live, product.getId());
    }

    private TopologyRevision revision(PipelineSystem system, int revision, byte[] snapshot) {
        var publication = decision("topology", "PIPELINE_SYSTEM", system.getId(), Integer.toString(revision), true);
        return persist(new TopologyRevision(revision, sha(snapshot), START.plusSeconds(3), file(snapshot).getId(),
                publication.instanceId(), signer.userId(), system));
    }

    private RevisionRequest pin(Network network) {
        return revisionRequest(network.revision(), network.bytes(),
                Set.of(new Subject("TOPOLOGY_NODE", network.nodeA()), new Subject("TOPOLOGY_NODE", network.nodeB())), company);
    }

    private RevisionRequest revisionRequest(TopologyRevision revision, byte[] snapshot, Set<Subject> subjects, long owner) {
        return new RevisionRequest(signer, owner, PERMISSION, revision.getPipelineSystem().getId(),
                revision.getId(), revision.getRevisionNumber(), snapshot, subjects);
    }

    private AnalyticsDatasetSource analyticsSource(TopologyRevision revision, long fileId) {
        var dataset = persist(new AnalyticsDataset(key(), "Synthetic dataset", null, START, company, signer.userId()));
        var version = persist(new AnalyticsDatasetVersion(1, revision.getContentHash(), revision.getContentHash(),
                END, START, END.minusSeconds(10), 1L, "Synthetic lineage", END, fileId, signer.userId(), signer.userId(), dataset));
        return persist(new AnalyticsDatasetSource(1, "TOPOLOGY_REVISION", Integer.toString(revision.getRevisionNumber()),
                revision.getContentHash(), START, END.minusSeconds(10), revision.getId(), fileId, version));
    }

    private ReportInputSnapshot reportSource(TopologyRevision revision) {
        var requestStatus = persist(new ReportStatus("REQUEST", key(), null, null, "Requested", null, null, null, true));
        var runStatus = persist(new ReportStatus("RUN", key(), null, null, "Running", null, null, null, true));
        var definition = persist(new ReportDefinition(key(), null, null, "Report", null, "reporting", true, company));
        var version = persist(new ReportDefinitionRevision(1, revision.getContentHash(), START, START.plusSeconds(1),
                null, true, true, revision.getSnapshotFileId(), signer.userId(), definition));
        var request = persist(new ReportRequest("Verify topology", "report-trace", START.plusSeconds(2),
                signer.userId(), company, null, version, requestStatus));
        var run = persist(new ReportRun(1, START.plusSeconds(3), START.plusSeconds(4), END,
                null, null, 1L, request, runStatus));
        return persist(new ReportInputSnapshot("topology", "TOPOLOGY_REVISION",
                Integer.toString(revision.getRevisionNumber()), revision.getContentHash(), START.plusSeconds(5),
                revision.getId(), revision.getSnapshotFileId(), run));
    }

    private record Measured(long rawId, long trustedId, long assessmentId, MeasurementReference reference) { }

    private Measured telemetryFixture(Network network, String validationCode, boolean active, long owner) {
        var domain = em.createQuery("select d from MeasurementDomain d where d.code = 'VOLUME'", MeasurementDomain.class)
                .getResultList().stream().findFirst().orElseGet(() -> persist(new MeasurementDomain("VOLUME", null, null, "Volume")));
        var unit = persist(new MeasurementUnit(key(), null, null, "Cubic metre", "m3", domain));
        var metric = persist(new MeasurementMetric(key(), null, null, "Volume", null, null, null, true, domain));
        var reference = measurements.resolve(metric.getId(), unit.getId(), true);
        var nature = persist(new ReadingSourceNature(key(), null, null, "Synthetic source", null, null, null, true));
        var source = persist(new DataSource(key(), null, null, "Synthetic data", null, null, null, true, owner, null, nature));
        var point = persist(new TelemetryPoint(key(), null, null, "Standard volume", "NUMERIC", 60, true, unit.getId(), reference));
        var binding = persist(new TelemetryPointBinding("TOPOLOGY_NODE", START, END, network.nodeA(),
                network.revision().getId(), point, source));
        var quality = em.createQuery("select q from QualityFlag q where q.code = 'GOOD'", QualityFlag.class)
                .getResultList().stream().findFirst().orElseGet(() -> persist(new QualityFlag("GOOD", null, null, "Good", null, null, null, true, "INFO")));
        String storedCode = active ? validationCode : "RETIRED";
        var validation = em.createQuery("select v from ValidationStatus v where v.code = :code", ValidationStatus.class)
                .setParameter("code", storedCode).getResultList().stream().findFirst()
                .orElseGet(() -> persist(new ValidationStatus(storedCode, null, null, storedCode, null, null, null, active)));
        var raw = persist(new TelemetryReading(LocalDate.ofInstant(START, ZoneOffset.UTC), START.plusSeconds(60),
                START.plusSeconds(80), START.plusSeconds(100), START, END, null, key(), d("100"), null, null, null,
                "STANDARD", d("288.15"), d("1.01325"), null, null, null, unit.getId(), network.productId(),
                signer.userId(), null, binding, null, null, quality, null, null, reference));
        var assessment = persist(new TelemetryQualityAssessment(START.plusSeconds(130), START.plusSeconds(150),
                "Synthetic assessment", signer.userId(), null, null, raw, validation, quality));
        var trusted = persist(new TrustedTelemetryReading(START.plusSeconds(180), d("100"), null, null,
                null, "STANDARD", d("288.15"), d("1.01325"), unit.getId(), raw, assessment));
        return new Measured(raw.getId(), trusted.getId(), assessment.getId(), reference);
    }

    private QualificationRequest qualification(Measured reading, String purpose) {
        return new QualificationRequest(signer, company, PERMISSION, reading.trustedId(), reading.rawId(), purpose, POLICY);
    }

    private DecisionRequest decision(String module, String type, long targetId, String revision, boolean independent) {
        var targetType = em.createQuery("select t from WorkflowTargetType t where t.code = :code and t.owningModule = :module", WorkflowTargetType.class)
                .setParameter("code", type).setParameter("module", module).getResultList().stream().findFirst()
                .orElseGet(() -> persist(new WorkflowTargetType(type, module, null, null, type, true)));
        var decisionType = em.createQuery("select t from WorkflowDecisionType t where t.code = 'APPROVE'", WorkflowDecisionType.class)
                .getResultList().stream().findFirst()
                .orElseGet(() -> persist(new WorkflowDecisionType("APPROVE", null, null, "Approve", true)));
        var definition = persist(new WorkflowDefinition(key(), 1, START, null, targetType));
        var initial = persist(new WorkflowState("OPEN", null, null, "Open", true, false, definition));
        var finalState = persist(new WorkflowState("DONE", null, null, "Done", false, true, definition));
        var transition = persist(new WorkflowTransition("APPROVE", true, definition, decisionType, initial, finalState));
        long initiator = independent ? otherSigner.userId() : signer.userId();
        var instance = persist(new WorkflowInstance(revision, START.plusSeconds(1), START.plusSeconds(3),
                targetId, initiator, definition, finalState));
        persist(new WorkflowStateHistory(1, signer.username(), "Synthetic approval", START.plusSeconds(2),
                key(), signer.userId(), instance, transition, null));
        return new DecisionRequest(signer, company, PERMISSION, instance.getId(), module, type, targetId,
                revision, "APPROVE", independent);
    }

    private Nomination nomination(Network network, PlanRevision revision, long productId, Instant end,
            String sourceKind, long unitId) {
        return persist(new Nomination(key(), START, end, d("100"), null, null, sourceKind, "TOPOLOGY_NODE",
                null, null, productId, unitId, null, network.nodeA(), network.nodeB(), 1L, null, revision));
    }

    private NominationRequest nominationRequest(Nomination nomination, RevisionRequest pin, DecisionRequest decision) {
        return new NominationRequest(signer, company, PERMISSION, nomination.getId(), pin, decision);
    }

    private record Conversion(long snapshotId, long validId, List<Long> invalidIds) { }

    private Conversion custodyFixture(Network network, Measured measured) {
        var direction = persist(new CustodyDirection(key(), null, null, "Outbound", null, null, null, true));
        var point = persist(new CustodyTransferPoint(key(), null, null, "Custody point", "TOPOLOGY_NODE", START, END,
                network.nodeA(), network.productId(), company, direction));
        var agreementStatus = persist(new CustodyStatus("AGREEMENT", key(), null, null, "Agreement", null, null, null, true));
        var periodStatus = persist(new CustodyStatus("PERIOD", key(), null, null, "Period", null, null, null, true));
        var agreement = persist(new CustodyAgreement(key(), "Synthetic agreement", null, START, END, null,
                signer.userId(), point, agreementStatus));
        var period = persist(new CustodyMeasurementPeriod(key(), START, END, null, null, null, null, null,
                agreement, periodStatus));
        var other = persist(new CustodyMeasurementPeriod(key(), START, END, null, null, null, null, null,
                agreement, periodStatus));
        var meter = persist(new CustodyMeteringSystem(key(), "Synthetic meter", START, END, 1L, null, point));
        long unit = measured.reference().unitId();
        var snapshot = persist(new CustodyMeasurementSnapshot(null, START.plusSeconds(60), d("100"), d("98"),
                d("288.15"), d("1.01325"), true, "GOOD", unit, unit, measured.trustedId(), period, meter,
                measured.reference(), measured.reference(), null, "STANDARD"));
        var evidence = file(RETAINED_CUSTODY);
        long valid = calculation(period, evidence.getId(), unit, unit, "0.98", "288.15");
        long wrongPeriod = calculation(other, evidence.getId(), unit, unit, "0.98", "288.15");
        long wrongFactor = calculation(period, evidence.getId(), unit, unit, "0.99", "288.15");
        long wrongBasis = calculation(period, evidence.getId(), unit, unit, "0.98", "289");
        long wrongUnit = calculation(period, evidence.getId(), unit, pressureUnit().getId(), "0.98", "288.15");
        return new Conversion(snapshot.getId(), valid, List.of(wrongPeriod, wrongFactor, wrongBasis, wrongUnit));
    }

    private long calculation(CustodyMeasurementPeriod period, long file, long observedUnit, long correctedUnit,
            String factor, String temperature) {
        return persist(new CustodyQuantityCalculation(key(), "EVIDENCE_METHOD", END, d("100"), d("98"), d(factor),
                d(temperature), d("1.01325"), file, observedUnit, correctedUnit, signer.userId(), period)).getId();
    }

    private CalculationRequest calculationRequest(Conversion conversion, long calculationId,
            QualificationRequest source, String method, String hash) {
        return new CalculationRequest(signer, company, PERMISSION, calculationId, conversion.snapshotId(),
                source, method, hash, RETAINED_CUSTODY);
    }

    private record Boundary(long nodeId, Instant effectiveAt, String pressureBasis, long unitId) { }
    private record SimulationFixture(long snapshotId, byte[] manifest, List<ReferenceRequest> requests) { }

    private SimulationFixture simulationFixture(Network network, Measured measured, String regime,
            List<Boundary> rows, String secondKind, boolean wrongHash) {
        var evidence = file(RETAINED_TELEMETRY);
        var model = persist(new SimulationModel(key(), "Synthetic model", null, START, company, signer.userId()));
        var modelVersion = persist(new SimulationModelVersion(1, sha(RETAINED_TELEMETRY), START, network.revision().getId(),
                evidence.getId(), signer.userId(), model));
        var scenario = persist(new SimulationScenario(key(), "Synthetic scenario", null, START, company, signer.userId()));
        var version = persist(new SimulationScenarioVersion(1, regime, "Evidence fixture", START, scenario, modelVersion));
        int sequence = 0;
        for (var row : rows) {
            // Load a structurally valid row first, then exercise admission against legacy invalid data.
            boolean transientRegime = "TRANSIENT".equals(regime);
            Instant initialTime = transientRegime && row.effectiveAt() == null ? START : row.effectiveAt();
            var persisted = persist(new SimulationBoundaryCondition(++sequence, "PRESSURE", d("500000"),
                    transientRegime ? initialTime : null, "ABSOLUTE", null, null, null, row.nodeId(), row.unitId(), version));
            if (transientRegime != (row.effectiveAt() != null)) {
                assertThat(jdbc.update("UPDATE T_60_03_06 SET F_04=? WHERE F_00=?",
                        row.effectiveAt() == null ? null : java.sql.Timestamp.from(row.effectiveAt()), persisted.getId()))
                        .isEqualTo(1);
            }
            if (row.pressureBasis() == null) {
                assertThat(jdbc.update("UPDATE T_60_03_06 SET F_05=NULL WHERE F_00=?", persisted.getId())).isEqualTo(1);
            }
        }
        var revision = network.revision();
        String rawKey = Long.toString(measured.rawId());
        String topologyKey = Integer.toString(revision.getRevisionNumber());
        String hash = sha(RETAINED_TELEMETRY);
        byte[] manifest = bytes("1:TOPOLOGY_REVISION:" + revision.getId() + ":" + topologyKey + ":"
                + revision.getSnapshotFileId() + ":" + revision.getContentHash() + "\n2:" + secondKind + ":"
                + measured.trustedId() + ":" + rawKey + ":" + evidence.getId() + ":" + hash + "\n");
        var snapshot = persist(new SimulationInputSnapshot(key(), wrongHash ? "a".repeat(64) : sha(manifest),
                START.plusSeconds(200), file(manifest).getId(), signer.userId(), version));
        var first = persist(new SimulationInputReference(1, "TOPOLOGY_REVISION", topologyKey,
                revision.getContentHash(), revision.getId(), revision.getSnapshotFileId(), snapshot));
        var second = persist(new SimulationInputReference(2, secondKind, rawKey, hash, measured.trustedId(),
                evidence.getId(), snapshot));
        return new SimulationFixture(snapshot.getId(), manifest, List.of(new ReferenceRequest(first.getId(), null, null),
                new ReferenceRequest(second.getId(), qualification(measured, "SIMULATION"), RETAINED_TELEMETRY)));
    }

    private InputRequest inputRequest(SimulationFixture fixture, RevisionRequest pin, byte[] manifest, List<ReferenceRequest> references) {
        return new InputRequest(signer, company, PERMISSION, fixture.snapshotId(), pin, manifest, references);
    }

    private MeasurementUnit pressureUnit() {
        var domain = em.createQuery("select d from MeasurementDomain d where d.code = 'PRESSURE'", MeasurementDomain.class)
                .getResultList().stream().findFirst()
                .orElseGet(() -> persist(new MeasurementDomain("PRESSURE", null, null, "Pressure")));
        return persist(new MeasurementUnit(key(), null, null, "Pascal", "Pa", domain));
    }

    private void reload() {
        em.flush();
        em.clear();
    }

    private <T> T persist(T value) {
        em.persist(value);
        return value;
    }

    private File file(byte[] content) {
        return persist(new File(key(), "synthetic.txt", "text/plain", content.length, START));
    }

    private String key() {
        return "EVIDENCE_" + ++serial;
    }

    private static void authenticate(CurrentIdentity principal) {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(principal, null, List.of()));
    }

    private static void reject(ThrowingCallable call) {
        assertThatThrownBy(call).isInstanceOf(IllegalArgumentException.class);
    }

    private static BigDecimal d(String value) {
        return new BigDecimal(value);
    }

    private static byte[] bytes(String value) {
        return value.getBytes(UTF_8);
    }

    private static String sha(byte[] bytes) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));
        } catch (NoSuchAlgorithmException failure) {
            throw new IllegalStateException(failure);
        }
    }
}
