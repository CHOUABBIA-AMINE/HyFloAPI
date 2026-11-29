package dz.sh.hyflo;

import dz.sh.hyflo.modules.coordination.workflow.application.service.WorkflowDecisionEvidenceService.DecisionRequest;
import dz.sh.hyflo.modules.coordination.workflow.domain.model.WorkflowDecisionType;
import dz.sh.hyflo.modules.coordination.workflow.domain.model.WorkflowDefinition;
import dz.sh.hyflo.modules.coordination.workflow.domain.model.WorkflowInstance;
import dz.sh.hyflo.modules.coordination.workflow.domain.model.WorkflowState;
import dz.sh.hyflo.modules.coordination.workflow.domain.model.WorkflowStateHistory;
import dz.sh.hyflo.modules.coordination.workflow.domain.model.WorkflowTargetType;
import dz.sh.hyflo.modules.coordination.workflow.domain.model.WorkflowTransition;
import dz.sh.hyflo.modules.engineering.topology.application.service.TopologyRevisionEvidenceService.RevisionRequest;
import dz.sh.hyflo.modules.engineering.topology.domain.model.OperationalStatus;
import dz.sh.hyflo.modules.engineering.topology.domain.model.Pipeline;
import dz.sh.hyflo.modules.engineering.topology.domain.model.PipelineSegment;
import dz.sh.hyflo.modules.engineering.topology.domain.model.PipelineSystem;
import dz.sh.hyflo.modules.engineering.topology.domain.model.PipelineSystemType;
import dz.sh.hyflo.modules.engineering.topology.domain.model.PipelineType;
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
import dz.sh.hyflo.modules.foundation.reference.domain.model.MeasurementDomain;
import dz.sh.hyflo.modules.foundation.reference.domain.model.MeasurementMetric;
import dz.sh.hyflo.modules.foundation.reference.domain.model.MeasurementUnit;
import dz.sh.hyflo.modules.foundation.reference.domain.model.Product;
import dz.sh.hyflo.modules.intelligence.risk.application.service.RiskAssessmentComparisonService.ComparisonRequest;
import dz.sh.hyflo.modules.intelligence.risk.application.service.RiskAssessmentComparisonService;
import dz.sh.hyflo.modules.intelligence.risk.domain.model.RiskAssessment;
import dz.sh.hyflo.modules.intelligence.risk.domain.model.RiskMatrix;
import dz.sh.hyflo.modules.intelligence.risk.domain.model.RiskMatrixCell;
import dz.sh.hyflo.modules.intelligence.risk.domain.model.RiskMatrixVersion;
import dz.sh.hyflo.modules.intelligence.risk.domain.model.RiskRegister;
import dz.sh.hyflo.modules.operation.documents.application.service.HistoricalDocumentEvidenceService.SegmentIndicatorRequest;
import dz.sh.hyflo.modules.operation.documents.application.service.HistoricalDocumentEvidenceService;
import dz.sh.hyflo.modules.operation.documents.domain.model.Document;
import dz.sh.hyflo.modules.operation.documents.domain.model.DocumentClassification;
import dz.sh.hyflo.modules.operation.documents.domain.model.DocumentStatus;
import dz.sh.hyflo.modules.operation.documents.domain.model.DocumentType;
import dz.sh.hyflo.modules.operation.documents.domain.model.DocumentVersion;
import dz.sh.hyflo.modules.safety.incident.application.service.HistoricalImpactEvidenceService.ImpactComparisonRequest;
import dz.sh.hyflo.modules.safety.incident.application.service.HistoricalImpactEvidenceService.ImpactRequest;
import dz.sh.hyflo.modules.safety.incident.application.service.HistoricalImpactEvidenceService;
import dz.sh.hyflo.modules.safety.incident.domain.model.Incident;
import dz.sh.hyflo.modules.safety.incident.domain.model.IncidentClassification;
import dz.sh.hyflo.modules.safety.incident.domain.model.IncidentImpact;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.math.BigDecimal;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.HexFormat;
import java.util.List;
import java.util.Set;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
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
class HistoricalSafetyRiskEvidenceIT {
    private static final Instant START = Instant.parse("2026-11-29T08:00:00Z");
    private static final Instant END = START.plusSeconds(3600);
    private static final String PERMISSION = "evidence.verify";
    @SuppressWarnings("resource")
    @Container
    static final MySQLContainer MYSQL = new MySQLContainer("mysql:8.4")
            .withDatabaseName("hyflo_historical_test").withUsername("hyflo_test")
            .withPassword("synthetic-db-password");

    @DynamicPropertySource
    static void datasource(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", MYSQL::getJdbcUrl);
        registry.add("spring.datasource.username", MYSQL::getUsername);
        registry.add("spring.datasource.password", MYSQL::getPassword);
    }

    @PersistenceContext EntityManager em;
    @Autowired HistoricalDocumentEvidenceService documents;
    @Autowired HistoricalImpactEvidenceService impacts;
    @Autowired RiskAssessmentComparisonService risks;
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
        var actor = persist(new User(local, "historical-signer", "signer@example.invalid", null, company, pending, human));
        var alternate = persist(new User(local, "historical-other", "other@example.invalid", null, company, pending, human));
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
        var role = persist(new Role("historical-verifier", "Evidence verifier"));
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
    void routesHistoricalSegmentIndicatorsByDocumentedMeaning() {
        var network = network();
        var examples = List.of(
                segment(network, "hse", "ENVIRONMENTAL_SENSITIVITY", "ENVIRONMENTAL_EXPOSURE", "ordinal", null),
                segment(network, "integrity", "CORROSION_INDEX", "OBSERVED_CORROSION", "source index", null),
                segment(network, "risk", "CRITICALITY", "METHOD_DERIVED_CRITICALITY", "matrix rank", "Method A v1"));
        var unresolved = segment(network, "topology", "CORROSION_INDEX", "UNRESOLVED", null, null);
        var badOwner = segment(network, "risk", "CORROSION_INDEX", "OBSERVED_CORROSION", "source index", null);
        var badMeaning = segment(network, "integrity", "CORROSION_INDEX", "ENVIRONMENTAL_EXPOSURE", "source index", null);
        var noScale = segment(network, "hse", "ENVIRONMENTAL_SENSITIVITY", "ENVIRONMENTAL_EXPOSURE", null, null);
        var noMethod = segment(network, "risk", "CRITICALITY", "METHOD_DERIVED_CRITICALITY", "matrix rank", null);
        var duplicate = segmentWithBody(network, "hse", segmentBody(network, "ENVIRONMENTAL_SENSITIVITY",
                "ENVIRONMENTAL_EXPOSURE", "ordinal", null).replace("\"rawValue\":", "\"rawValue\":\"duplicate\",\"rawValue\":"));
        var malformed = segmentWithBody(network, "hse", "{");
        var earlier = examples.getFirst();
        var wrongRevision = new SegmentIndicatorRequest(signer, company, PERMISSION, earlier.versionId(),
                1, network.segmentId(), earlier.bytes(), network.later());
        var laterBody = segmentBody(network, "ENVIRONMENTAL_SENSITIVITY", "ENVIRONMENTAL_EXPOSURE", "ordinal", null)
                .replace("\"topologyRevisionId\":" + network.earlier().revisionId(),
                        "\"topologyRevisionId\":" + network.later().revisionId());
        var later = segmentWithBody(network, "hse", laterBody);
        var noMembership = new SegmentIndicatorRequest(signer, company, PERMISSION, later.versionId(),
                1, network.segmentId(), later.bytes(), network.later());
        reload();

        var results = examples.stream().map(documents::requireSegmentIndicator).toList();
        assertThat(results).extracting(result -> result.source().ownerModule()).containsExactly("hse", "integrity", "risk");
        assertThat(results).extracting(result -> result.sourceScale()).containsExactly("ordinal", "source index", "matrix rank");
        assertThat(results.getLast().methodCitation()).isEqualTo("Method A v1");
        for (var result : results) {
            assertThat(result.source().rawValue()).isEqualTo("03.0");
            assertThat(result.source().sourceCitation()).isEqualTo("Synthetic survey, row 4");
            assertThat(result.source().observedAt()).isEqualTo(START);
            assertThat(result.topologyRevisionId()).isEqualTo(network.earlier().revisionId());
            assertThat(result.segmentId()).isEqualTo(network.segmentId());
        }
        assertThat(documents.requireSegmentIndicator(unresolved).meaning()).isEqualTo("UNRESOLVED");
        assertThat(documents.requireSegmentIndicator(unresolved).sourceScale()).isNull();
        for (var bad : List.of(badOwner, badMeaning, noScale, noMethod, duplicate, malformed, wrongRevision, noMembership)) {
            reject(() -> documents.requireSegmentIndicator(bad));
        }
        var good = examples.getFirst();
        reject(() -> documents.requireSegmentIndicator(new SegmentIndicatorRequest(signer, company, PERMISSION,
                good.versionId(), 2, good.segmentId(), good.bytes(), good.topology())));
        reject(() -> documents.requireSegmentIndicator(new SegmentIndicatorRequest(signer, company, PERMISSION,
                good.versionId(), 1, good.segmentId(), bytes("wrong"), good.topology())));
        reject(() -> documents.requireSegmentIndicator(new SegmentIndicatorRequest(signer, company, PERMISSION,
                Long.MAX_VALUE, 1, good.segmentId(), good.bytes(), good.topology())));
    }

    @Test
    void preservesUnqualifiedIncidentImpactWithoutInventingUnits() {
        var incident = incident(company);
        var raw = impact(incident, null, null, "", incident.getId(), START);
        var wrongOwner = impact(incident, null, null, "", incident(company).getId(), START);
        var wrongTime = impact(incident, null, null, "", incident.getId(), END);
        var wrongTarget = impact(incident, null, null,
                ",\"affectedTargetTypeCode\":\"PIPELINE_SEGMENT\",\"affectedTargetId\":7,\"topologyRevisionId\":8",
                incident.getId(), START);
        var level = classification("IMPACT_LEVEL");
        reject(() -> new IncidentImpact(null, d("12"), null, null, START, null, null, null, null,
                signer.userId(), incident, level));
        reload();

        var result = impacts.read(raw);
        assertThat(result.source().rawValue()).isEqualTo("12.50 (original)");
        assertThat(result.uncertainty()).isEqualTo("about ±2");
        assertThat(result.qualified()).isNull();
        assertThat(impacts.compare(new ImpactComparisonRequest(raw, raw)).comparable()).isFalse();
        for (var bad : List.of(wrongOwner, wrongTime, wrongTarget)) {
            reject(() -> impacts.read(bad));
        }
        reject(() -> impacts.read(new ImpactRequest(signer, company, PERMISSION, raw.impactId(), 2, raw.bytes())));
        reject(() -> impacts.read(new ImpactRequest(signer, company, PERMISSION, raw.impactId(), 1, bytes("wrong"))));
    }

    @Test
    void comparesOnlyQualifiedIncidentImpactsWithEquivalentBasis() {
        var incident = incident(company);
        var volume = persist(new MeasurementDomain("VOLUME", null, null, "Volume"));
        var pressure = persist(new MeasurementDomain("PRESSURE", null, null, "Pressure"));
        long metric = persist(new MeasurementMetric(key(), null, null, "Gas loss", null, null, null, true, volume)).getId();
        long wrongMetric = persist(new MeasurementMetric(key(), null, null, "Pressure", null, null, null, true, pressure)).getId();
        long unit = persist(new MeasurementUnit(key(), null, null, "Cubic metre", "m3", volume)).getId();
        var left = qualified(incident, "12.50", "12.5", metric, unit, unit, "STANDARD", "288.15");
        var right = qualified(incident, "18", "18.0", metric, unit, unit, "STANDARD", "288.150");
        var invalid = List.of(
                qualified(incident, "18", "18", metric, Long.MAX_VALUE, Long.MAX_VALUE, "STANDARD", "288.15"),
                qualified(incident, "18", "18", wrongMetric, unit, unit, "STANDARD", "288.15"),
                qualified(incident, "18", "17", metric, unit, unit, "STANDARD", "288.15"),
                qualified(incident, "18", "18", metric, unit, unit, "UNKNOWN", null),
                qualified(incident, "18", "18", metric, unit, unit, "STANDARD", null),
                qualified(incident, "18", "18", metric, unit, unit, "STANDARD", "300"));
        reload();

        var comparison = impacts.compare(new ImpactComparisonRequest(left, right));
        assertThat(comparison.comparable()).isTrue();
        assertThat(comparison.ordering()).isNegative();
        assertThat(comparison.left().qualified().value()).isEqualByComparingTo("12.5");
        assertThat(comparison.right().qualified().value()).isEqualByComparingTo("18");
        assertThat(comparison.left().source().rawValue()).isEqualTo("12.50 (original)");
        assertThat(comparison.right().source().rawValue()).isEqualTo("18 (original)");
        assertThat(comparison.left().uncertainty()).isEqualTo("about ±2");
        assertThat(comparison.right().uncertainty()).isEqualTo("about ±2");
        for (var item : invalid) {
            var result = impacts.compare(new ImpactComparisonRequest(left, item));
            assertThat(result.comparable()).isFalse();
            assertThat(result.right().source().rawValue()).isEqualTo("18 (original)");
        }
        assertThat(impacts.read(invalid.getLast()).qualified()).isNotNull();
    }

    @Test
    void comparesRiskOnlyWithinTheVerifiedMatrixVersion() {
        var fixture = risk(company, company);
        var foreignMatrix = risk(company, otherCompany);
        var otherBaseline = risk(company, company);
        reload();

        var same = risks.compare(fixture.same());
        assertThat(same.comparable()).isTrue();
        assertThat(same.residual().predecessorId()).isEqualTo(fixture.intermediateId());
        assertThat(same.baseline().predecessorId()).isNull();
        assertThat(same.baseline().matrixVersionId()).isEqualTo(same.residual().matrixVersionId());
        assertThat(same.baseline().methodCode()).isEqualTo("METHOD");
        assertThat(same.baseline().definitionHash()).isEqualTo(sha(fixture.same().baselineDefinition()));
        assertThat(same.baseline().cellId()).isPositive();
        var different = risks.compare(fixture.different());
        assertThat(different.comparable()).isFalse();
        assertThat(different.incompatibilityReason()).isEqualTo("DIFFERENT_MATRIX_VERSION");
        assertThat(different.baseline().ratingCode()).isEqualTo(different.residual().ratingCode());
        assertThat(different.baseline().methodVersion()).isEqualTo(different.residual().methodVersion());
        reject(() -> risks.compare(new ComparisonRequest(signer, company, PERMISSION, otherBaseline.same().baselineId(),
                fixture.same().residualId(), fixture.same().baselineDefinition(), fixture.same().residualDefinition())));
        reject(() -> risks.compare(new ComparisonRequest(signer, company, PERMISSION, fixture.same().baselineId(),
                fixture.same().residualId(), bytes("altered"), fixture.same().residualDefinition())));
        reject(() -> risks.compare(foreignMatrix.same()));
    }

    @Test
    void rejectsUnauthorizedHistoricalEvidenceBeforeDisclosure() {
        var network = network();
        var segment = segment(network, "hse", "ENVIRONMENTAL_SENSITIVITY", "ENVIRONMENTAL_EXPOSURE", "ordinal", null);
        var impact = impact(incident(company), null, null, "", null, START);
        var risk = risk(company, company).same();
        reload();

        assertThat(documents.requireSegmentIndicator(segment).segmentId()).isEqualTo(network.segmentId());
        assertThat(impacts.read(impact).impactId()).isEqualTo(impact.impactId());
        assertThat(risks.compare(risk).comparable()).isTrue();
        var noTransaction = new TransactionTemplate(transactions);
        noTransaction.setPropagationBehavior(TransactionDefinition.PROPAGATION_NOT_SUPPORTED);
        noTransaction.executeWithoutResult(status -> {
            assertThatThrownBy(() -> documents.requireSegmentIndicator(segment)).isInstanceOf(IllegalTransactionStateException.class);
            assertThatThrownBy(() -> impacts.read(impact)).isInstanceOf(IllegalTransactionStateException.class);
            assertThatThrownBy(() -> risks.compare(risk)).isInstanceOf(IllegalTransactionStateException.class);
        });
        reject(() -> documents.requireSegmentIndicator(new SegmentIndicatorRequest(signer, otherCompany, PERMISSION,
                segment.versionId(), 1, segment.segmentId(), segment.bytes(), segment.topology())));
        reject(() -> impacts.read(new ImpactRequest(signer, otherCompany, PERMISSION, impact.impactId(), 1, impact.bytes())));
        reject(() -> risks.compare(new ComparisonRequest(signer, otherCompany, PERMISSION, risk.baselineId(),
                risk.residualId(), risk.baselineDefinition(), risk.residualDefinition())));
        assertDenied(segment, impact, risk, "absent.permission");
        em.find(UserRoleGrant.class, grant.getId()).revoke(Instant.now().minusMillis(1), em.find(User.class, signer.userId()));
        reload();
        assertDenied(segment, impact, risk, PERMISSION);
    }

    private void assertDenied(SegmentIndicatorRequest segment, ImpactRequest impact, ComparisonRequest risk, String permission) {
        for (long id : new long[] {segment.versionId(), Long.MAX_VALUE}) {
            assertThatThrownBy(() -> documents.requireSegmentIndicator(new SegmentIndicatorRequest(signer, company,
                    permission, id, 1, segment.segmentId(), segment.bytes(), segment.topology())))
                    .isInstanceOf(AccessDeniedException.class);
        }
        for (long id : new long[] {impact.impactId(), Long.MAX_VALUE}) {
            assertThatThrownBy(() -> impacts.read(new ImpactRequest(signer, company, permission, id, 1, impact.bytes())))
                    .isInstanceOf(AccessDeniedException.class);
        }
        for (long id : new long[] {risk.baselineId(), Long.MAX_VALUE}) {
            assertThatThrownBy(() -> risks.compare(new ComparisonRequest(signer, company, permission, id,
                    risk.residualId(), risk.baselineDefinition(), risk.residualDefinition())))
                    .isInstanceOf(AccessDeniedException.class);
        }
    }

    private record Network(long segmentId, RevisionRequest earlier, RevisionRequest later) { }

    private Network network() {
        var product = persist(new Product(key(), null, null, "Synthetic gas",
                null, null, null, null, null, true, null, null));
        var type = persist(new PipelineSystemType(key(), null, null, "System", true));
        var status = persist(new OperationalStatus(key(), null, null, "Operational", true));
        var system = persist(new PipelineSystem(key(), null, null, "System", null, null,
                product.getId(), company, type, status));
        var pipelineType = persist(new PipelineType(key(), null, null, "Pipeline", true));
        var pipe = persist(new Pipeline(key(), "Synthetic pipeline", "DN500", "10 mm",
                d("500"), d("10"), d("100"), null, null, null, null, null,
                null, null, null, null, LocalDate.of(2026, 11, 29), null, null, null, company, null, product.getId(),
                null, null, null, null, null, null, system, pipelineType, status));
        var segment = persist(new PipelineSegment(key(), "Synthetic segment", d("500"), d("10"), d("100"),
                null, d("0"), d("100"), null, null, null, null, null, company, null, null, null, null, null, pipe, status));
        String header = "PIPELINE_SYSTEM:" + system.getId() + "\n";
        return new Network(segment.getId(), pin(system, 1, bytes(header + "PIPELINE_SEGMENT:" + segment.getId() + "\n")),
                pin(system, 2, bytes(header)));
    }

    private RevisionRequest pin(PipelineSystem system, int number, byte[] snapshot) {
        var approval = decision("topology", "PIPELINE_SYSTEM", system.getId(), Integer.toString(number), true);
        var revision = persist(new TopologyRevision(number, sha(snapshot), START.plusSeconds(number + 3L), file(snapshot).getId(),
                approval.instanceId(), signer.userId(), system));
        return new RevisionRequest(signer, company, PERMISSION, system.getId(), revision.getId(), number, snapshot, Set.of());
    }

    private SegmentIndicatorRequest segment(Network n, String owner, String field, String meaning, String scale, String method) {
        return segmentWithBody(n, owner, segmentBody(n, field, meaning, scale, method));
    }

    private String segmentBody(Network n, String field, String meaning, String scale, String method) {
        return """
                {"schemaVersion":1,"kind":"SEGMENT_INDICATOR","targetId":%d,"rawValue":"03.0",
                "sourceCitation":"Synthetic survey, row 4","topologyRevisionId":%d,"sourceField":"%s","meaning":"%s",
                "observedAt":"%s"%s%s}
                """.formatted(n.segmentId(), n.earlier().revisionId(), field, meaning, START,
                optionalText("sourceScale", scale), optionalText("methodCitation", method));
    }

    private SegmentIndicatorRequest segmentWithBody(Network n, String owner, String json) {
        byte[] content = bytes(json);
        var document = document(owner, "PIPELINE_SEGMENT", n.segmentId());
        var earlier = version(document, 1, content);
        version(document, 2, bytes("newer, independently retained bytes"));
        return new SegmentIndicatorRequest(signer, company, PERMISSION, earlier.getId(), 1, n.segmentId(), content, n.earlier());
    }

    private Incident incident(long owner) {
        return persist(new Incident(key(), "Synthetic incident", null, "MANUAL", null,
                START, null, START, null, key(), signer.userId(), null, owner, null, null, null, null, null,
                classification("TYPE"), classification("SEVERITY"), classification("STATUS")));
    }

    private IncidentClassification classification(String scope) {
        return persist(new IncidentClassification(scope, key(), null, null, scope, null, null, true));
    }

    private ImpactRequest qualified(Incident incident, String persisted, String evidenced, long metric, long storedUnit,
            long evidenceUnit, String basis, String temperature) {
        String fields = """
                ,"decimalValue":"%s","metricId":%d,"unitId":%d,"volumeBasis":"%s"
                """.formatted(evidenced, metric, evidenceUnit, basis);
        if (temperature != null) {
            fields += ",\"referenceTemperatureK\":\"" + temperature + "\",\"referencePressurePaAbsolute\":\"101325\"";
        }
        return impact(incident, persisted, storedUnit, fields, incident.getId(), START);
    }

    private ImpactRequest impact(Incident incident, String loss, Long unit, String extra, Long documentTarget, Instant assessed) {
        long target = documentTarget == null ? incident.getId() : documentTarget;
        byte[] content = bytes("""
                {"schemaVersion":1,"kind":"INCIDENT_IMPACT","targetId":%d,"rawValue":"%s (original)",
                "sourceCitation":"Synthetic ledger, row 5","assessedAt":"%s","uncertainty":"about ±2"%s}
                """.formatted(target, loss == null ? "12.50" : loss, assessed, extra));
        var version = version(document("incident", "INCIDENT", target), 1, content);
        var result = persist(new IncidentImpact(null, loss == null ? null : d(loss), null, null, START, null, null,
                unit, version.getId(), signer.userId(), incident, classification("IMPACT_LEVEL")));
        return new ImpactRequest(signer, company, PERMISSION, result.getId(), 1, content);
    }

    private Document document(String owner, String targetKind, long target) {
        var type = persist(new DocumentType(key(), null, null, "Evidence", null, null, null, true));
        var classification = persist(new DocumentClassification(key(), null, null, "Synthetic", null, null, null, true));
        var status = persist(new DocumentStatus("DOCUMENT", key(), null, null, "Retained", null, null, null, true));
        return persist(new Document(key(), null, null, "Historical evidence", owner, targetKind, START, null, target,
                company, signer.userId(), type, classification, status));
    }

    private DocumentVersion version(Document document, int number, byte[] content) {
        var status = persist(new DocumentStatus("VERSION", key(), null, null, "Retained", null, null, null, true));
        return persist(new DocumentVersion(number, null, null, "Evidence version", null, null, null, null,
                START.plusSeconds(number), null, sha(content), file(content).getId(), null, signer.userId(), null, null,
                document, status));
    }

    private record RiskFixture(ComparisonRequest same, ComparisonRequest different, long intermediateId) { }

    private RiskFixture risk(long registerOwner, long matrixOwner) {
        var register = persist(new RiskRegister(key(), "Synthetic register", null, START, registerOwner, signer.userId()));
        var matrix = persist(new RiskMatrix(key(), "Synthetic matrix", null, START, matrixOwner, signer.userId()));
        byte[] one = bytes("Matrix definition said A");
        byte[] two = bytes("Matrix definition said B");
        var first = matrixCell(matrix, 1, one);
        var second = matrixCell(matrix, 2, two);
        String label = key();
        var baseline = assessment(label, 1, register, first, null);
        var intermediate = assessment(label, 2, register, first, baseline);
        var residual = assessment(label, 3, register, first, intermediate);
        var incompatible = assessment(label, 4, register, second, residual);
        return new RiskFixture(new ComparisonRequest(signer, company, PERMISSION, baseline.getId(), residual.getId(), one, one),
                new ComparisonRequest(signer, company, PERMISSION, baseline.getId(), incompatible.getId(), one, two),
                intermediate.getId());
    }

    private RiskMatrixCell matrixCell(RiskMatrix matrix, int rev, byte[] content) {
        var approved = persist(new RiskMatrixVersion(rev, "METHOD", "v1", sha(content), START, END, START,
                file(content).getId(), signer.userId(), otherSigner.userId(), (long) rev, matrix));
        return persist(new RiskMatrixCell(1, 2, "RATING", 1, "Synthetic criteria", approved));
    }

    private RiskAssessment assessment(String label, int revision, RiskRegister register, RiskMatrixCell cell, RiskAssessment previous) {
        return persist(new RiskAssessment(label, revision, previous == null ? "BASELINE" : "RESIDUAL",
                "PIPELINE_SEGMENT", START.plusSeconds(revision * 20L), "Synthetic risk", 123L, 456L, signer.userId(),
                register, cell, previous));
    }

    private static String optionalText(String key, String value) {
        return value == null ? "" : ",\"" + key + "\":\"" + value + "\"";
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
