/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : IdentityAuthorizationIT
 * @CreatedOn   : 11-25-2026
 * @UpdatedOn   : 12-15-2026
 *
 * @Type        : Class
 * @Layer       : Test
 * @Module      : Foundation / Identity
 * @Package     : dz.sh.hyflo
 *
 * @Description : Exercises direct company authorization and protected catalog reads through HTTP and isolated MySQL.
 */

package dz.sh.hyflo;

import org.springframework.transaction.TransactionDefinition;
import dz.sh.hyflo.modules.foundation.organization.application.service.OrganizationUnitScopeService;
import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.sql.Timestamp;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.jayway.jsonpath.JsonPath;
import dz.sh.hyflo.modules.foundation.identity.domain.model.Action;
import dz.sh.hyflo.modules.foundation.identity.domain.model.AuthorizationScope;
import dz.sh.hyflo.modules.foundation.identity.domain.model.Group;
import dz.sh.hyflo.modules.foundation.identity.domain.model.GroupMembership;
import dz.sh.hyflo.modules.foundation.identity.domain.model.GroupRoleGrant;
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
import dz.sh.hyflo.modules.foundation.organization.application.service.EmployeeAssignmentService;
import dz.sh.hyflo.modules.foundation.organization.domain.model.AssignmentStatus;
import dz.sh.hyflo.modules.foundation.organization.domain.model.AssignmentType;
import dz.sh.hyflo.modules.foundation.organization.domain.model.Employee;
import dz.sh.hyflo.modules.foundation.organization.domain.model.EmployeeAssignment;
import dz.sh.hyflo.modules.foundation.organization.domain.model.EmployeeStatus;
import dz.sh.hyflo.modules.foundation.organization.domain.model.EmployeeType;
import dz.sh.hyflo.modules.foundation.organization.domain.model.Position;
import dz.sh.hyflo.modules.foundation.organization.domain.model.PositionLevel;
import dz.sh.hyflo.modules.foundation.organization.domain.model.PositionStatus;
import dz.sh.hyflo.modules.foundation.organization.domain.model.OrganizationUnit;
import dz.sh.hyflo.modules.foundation.organization.domain.model.OrganizationUnitStatus;
import dz.sh.hyflo.modules.foundation.organization.domain.model.OrganizationUnitType;
import dz.sh.hyflo.modules.engineering.party.domain.model.PartyRole;
import dz.sh.hyflo.modules.engineering.party.domain.model.PartyStatus;
import dz.sh.hyflo.modules.engineering.party.domain.model.PartyType;
import dz.sh.hyflo.modules.engineering.party.domain.model.Party;
import dz.sh.hyflo.modules.foundation.reference.domain.model.Country;
import dz.sh.hyflo.modules.foundation.reference.domain.model.District;
import dz.sh.hyflo.modules.foundation.reference.domain.model.Locality;
import dz.sh.hyflo.modules.foundation.reference.domain.model.Location;
import dz.sh.hyflo.modules.foundation.reference.domain.model.State;
import dz.sh.hyflo.modules.foundation.reference.domain.model.Product;
import dz.sh.hyflo.modules.engineering.assets.domain.model.AssetStatus;
import dz.sh.hyflo.modules.engineering.assets.domain.model.Equipment;
import dz.sh.hyflo.modules.engineering.assets.domain.model.EquipmentAttributeDefinition;
import dz.sh.hyflo.modules.foundation.reference.domain.model.MeasurementDomain;
import dz.sh.hyflo.modules.foundation.reference.domain.model.MeasurementUnit;
import dz.sh.hyflo.modules.engineering.assets.domain.model.EquipmentInstallation;
import dz.sh.hyflo.modules.engineering.assets.domain.model.EquipmentModel;
import dz.sh.hyflo.modules.engineering.assets.domain.model.EquipmentType;
import dz.sh.hyflo.modules.engineering.assets.domain.model.Facility;
import dz.sh.hyflo.modules.engineering.assets.domain.model.FacilityCategory;
import dz.sh.hyflo.modules.safety.alarm.domain.model.Alarm;
import dz.sh.hyflo.modules.safety.alarm.domain.model.AlarmClassification;
import dz.sh.hyflo.modules.safety.alarm.domain.model.AlarmLifecycleEvent;
import dz.sh.hyflo.modules.engineering.assets.domain.model.FacilityProduct;
import dz.sh.hyflo.modules.engineering.assets.domain.model.GraphicalSymbol;
import dz.sh.hyflo.modules.engineering.assets.application.service.SvgSymbolValidator;
import dz.sh.hyflo.modules.engineering.assets.domain.model.FacilityType;
import dz.sh.hyflo.modules.engineering.topology.domain.model.ConnectionType;
import dz.sh.hyflo.modules.engineering.topology.domain.model.Coordinate;
import dz.sh.hyflo.modules.engineering.topology.domain.model.FlowDirection;
import dz.sh.hyflo.modules.engineering.topology.domain.model.OperationalStatus;
import dz.sh.hyflo.modules.engineering.topology.domain.model.Pipeline;
import dz.sh.hyflo.modules.engineering.topology.domain.model.PipelineSegment;
import dz.sh.hyflo.modules.engineering.topology.domain.model.PipelineSystem;
import dz.sh.hyflo.modules.engineering.topology.domain.model.PipelineSystemType;
import dz.sh.hyflo.modules.engineering.topology.domain.model.PipelineSystemFacility;
import dz.sh.hyflo.modules.engineering.topology.domain.model.PipelineType;
import dz.sh.hyflo.modules.engineering.topology.domain.model.TopologyConnection;
import dz.sh.hyflo.modules.engineering.topology.domain.model.TopologyReachPlacement;
import dz.sh.hyflo.modules.engineering.topology.domain.model.TopologyNode;
import dz.sh.hyflo.modules.engineering.topology.domain.model.TopologyRevision;
import dz.sh.hyflo.modules.foundation.identity.application.service.CapabilityManifest;
import dz.sh.hyflo.modules.foundation.identity.application.service.IdentityBootstrapService;
import dz.sh.hyflo.modules.foundation.identity.application.service.OperatingScopeQueryService;
import dz.sh.hyflo.modules.foundation.identity.application.service.SessionAuthenticationService.CurrentIdentity;
import dz.sh.hyflo.modules.foundation.infra.domain.model.File;
import dz.sh.hyflo.platform.security.JwtTokenService;
import dz.sh.hyflo.platform.security.PasswordEncodingConfiguration.IdentityPasswordEncoder;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.mysql.MySQLContainer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@Testcontainers
@ActiveProfiles("test")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
        "hyflo.identity.login-global-limit=200", "hyflo.identity.login-ip-limit=100",
        "hyflo.identity.login-window-seconds=3600"})
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class IdentityAuthorizationIT {

    private static final String PASSWORD = "Synthetic-authorization-password!";
    private static final String SUSPENDED_PASSWORD = "Synthetic-suspended-password!";
    private static final String RESET_PASSWORD = "Synthetic-replacement-password!";
    private static final List<String> EXPECTED = List.of("credential.initialize", "credential.reset",
            "identity-catalog.read", "login-session.revoke", "permission.read", "role.read", "security-history.read",
            "user-employee.associate", "user-employee.read", "user-role-grant.assign", "user-role-grant.read", "user-role-grant.revoke", "user.activate",
            "user.create", "user.disable", "user.reactivate", "user.read", "user.suspend");

    @SuppressWarnings("resource")
    @Container
    static final MySQLContainer MYSQL = new MySQLContainer("mysql:8.4")
            .withDatabaseName("hyflo_authorization_test")
            .withUsername("hyflo_test").withPassword("synthetic-db-password")
            .withCommand("--log-bin-trust-function-creators=1");

    @DynamicPropertySource
    static void databaseProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", MYSQL::getJdbcUrl);
        registry.add("spring.datasource.username", MYSQL::getUsername);
        registry.add("spring.datasource.password", MYSQL::getPassword);
    }

    @LocalServerPort int port;
    @Autowired IdentityBootstrapService bootstrap;
    @Autowired OperatingScopeQueryService operatingScopes;
    @Autowired IdentityPasswordEncoder encoder;
    @Autowired JwtTokenService tokens;
    @Autowired JdbcTemplate jdbc;
    @Autowired PlatformTransactionManager transactions;
    @Autowired EmployeeAssignmentService employeeAssignments;
    @Autowired OrganizationUnitScopeService unitScope;
    @PersistenceContext EntityManager entityManager;

    private final HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();

    @Test
    void evaluatesCompanyPermissionsAndRevocationsWithTheSameLiveJwt() throws Exception {
        var companies = createCompanies();
        long adminId = bootstrap.initialize(companies.first(), "authz-admin", "authz-admin@example.invalid", PASSWORD, "synthetic-operator");
        long otherId = createAccount(companies.second());
        String admin = login("authz-admin");
        String other = login("authz-user");
        assertProblem(get("/v1/platform/roles", null), 401, "AUTHENTICATION_REQUIRED");
        assertProblem(get("/v1/platform/roles", "invalid.jwt"), 401, "AUTHENTICATION_REQUIRED");
        assertProblem(get("/v1/platform/roles", admin), 403, "ACCESS_DENIED");
        assertProblem(post("/v1/platform/roles", "{\"code\":\"FORBIDDEN\",\"displayName\":\"Forbidden\","
                + "\"platformRole\":true,\"reason\":\"synthetic\"}", admin), 403, "ACCESS_DENIED");
        assertProblem(get(permissions(companies.first()), null), 401, "AUTHENTICATION_REQUIRED");
        assertProblem(get(catalog(companies.first()), "invalid.jwt"), 401, "AUTHENTICATION_REQUIRED");
        for (String query : List.of("", "?companyId=0", "?companyId=-1", "?companyId=invalid",
                "?companyId=99999999999999999999999999")) {
            assertProblem(get("/v1/me/permissions" + query, admin), 400, "INVALID_REQUEST");
            assertProblem(get("/v1/identity/user-statuses" + query, admin), 400, "INVALID_REQUEST");
        }
        assertCodes(get(permissions(companies.first()), admin), companies.first(), EXPECTED);
        assertCatalog(get(catalog(companies.first()), admin));
        assertThat(get("/api-docs", admin).body()).contains("/v1/me/permissions", "/v1/identity/user-statuses");
        assertProblem(get("/v1/users", admin), 403, "ACCESS_DENIED");
        assertProblem(get("/v1/pipelines", admin), 403, "ACCESS_DENIED");
        assertProblem(get("/v1/authorization/check", admin), 403, "ACCESS_DENIED");
        assertProblem(get(permissions(companies.second()), admin), 403, "ACCESS_DENIED");
        String denial = detail(get(catalog(companies.first()), other));
        assertProblem(get(catalog(companies.first()), other), 403, "ACCESS_DENIED");

        exerciseDefinitionCatalogs(companies, admin, other);
        exerciseActionResourceCatalogs(companies, admin, other);
        var fixture = createGrantFixtures(companies, adminId, otherId);
        exerciseAccountAdministration(companies, adminId, otherId, admin, other, fixture);
        exerciseAccountSearch(companies, admin, other, fixture);
        exerciseEmployeeAssociation(companies, adminId, otherId, admin, other, fixture);
        var malformedCatalog = get("/v1/identity/permissions?companyId=" + companies.first(), admin);
        assertThat(malformedCatalog.statusCode()).isEqualTo(200);
        List<Map<String, Object>> definitions = JsonPath.read(malformedCatalog.body(), "$[*]");
        assertThat(definitions).anySatisfy(definition -> {
            assertThat(definition.get("code")).isEqualTo("SYNTHETIC.inspect");
            assertThat(definition.get("validDefinition")).isEqualTo(false);
        });
        assertCodes(get(permissions(companies.first()), admin), companies.first(), EXPECTED);
        assertCodes(get(permissions(companies.second()), admin), companies.second(), List.of("synthetic.observe", "user.read"));
        assertProblem(get(catalog(companies.second()), admin), 403, "ACCESS_DENIED");
        assertCodes(get(permissions(companies.first()), other), companies.first(), List.of("identity-catalog.read"));
        assertCatalog(get(catalog(companies.first()), other));

        // These stored targets all carry an apparent direct grant but are not eligible company boundaries.
        for (long target : List.of(companies.division(), companies.inactive(), companies.expired(),
                companies.future(), companies.retired(), Long.MAX_VALUE)) {
            var rejected = get(catalog(target), admin);
            assertProblem(rejected, 403, "ACCESS_DENIED");
            assertThat(detail(rejected)).isEqualTo(denial);
            assertProblem(get(permissions(target), admin), 403, "ACCESS_DENIED");
        }
        // Foreign-company group membership, indefinite group grants and unsupported target scopes cannot confer authority.
        assertProblem(get(permissions(companies.third()), other), 403, "ACCESS_DENIED");
        assertProblem(get(catalog(companies.third()), other), 403, "ACCESS_DENIED");

        // Different actual permissions, malformed code-pairs and inactive grants do not leak extra codes.
        assertCodes(get(permissions(companies.second()), other), companies.second(), List.of("synthetic.observe", "user.read"));
        assertProblem(get(catalog(companies.second()), other), 403, "ACCESS_DENIED");

        jdbc.update("UPDATE T_10_01_15 SET F_03=?,F_11=? WHERE F_00=?",
                Timestamp.from(Instant.now().minusSeconds(1)), adminId, fixture.otherCatalogGrant());
        assertProblem(get(catalog(companies.first()), other), 403, "ACCESS_DENIED");
        assertProblem(get(permissions(companies.first()), other), 403, "ACCESS_DENIED");

        // Force a real repository read failure on this isolated disposable schema.
        jdbc.execute("RENAME TABLE T_10_01_14 TO AUTHZ_TEST_ROLE_PERMISSION");
        try {
            assertProblem(get(permissions(companies.first()), admin), 503, "IDENTITY_UNAVAILABLE");
            assertProblem(get(catalog(companies.first()), admin), 503, "IDENTITY_UNAVAILABLE");
            assertProblem(get("/v1/identity/roles?companyId=" + companies.first(), admin), 503, "IDENTITY_UNAVAILABLE");
            assertProblem(get("/v1/identity/permissions?companyId=" + companies.first(), admin), 503, "IDENTITY_UNAVAILABLE");
            assertProblem(get("/v1/identity/users?companyId=" + companies.first() + "&usernamePrefix=managed", admin),
                    503, "IDENTITY_UNAVAILABLE");
        } finally {
            jdbc.execute("RENAME TABLE AUTHZ_TEST_ROLE_PERMISSION TO T_10_01_14");
        }
        assertCatalog(get(catalog(companies.first()), admin));

        // A retired COMPANY type denies even previously authorized users.
        jdbc.update("UPDATE T_10_02_01 SET F_08=FALSE WHERE F_01='COMPANY'");
        try {
            assertProblem(get(catalog(companies.first()), admin), 403, "ACCESS_DENIED");
            assertProblem(get(permissions(companies.second()), other), 403, "ACCESS_DENIED");
        } finally {
            jdbc.update("UPDATE T_10_02_01 SET F_08=TRUE WHERE F_01='COMPANY'");
        }

        // Current account state is authoritative even with a valid JWT.
        jdbc.update("UPDATE T_10_01_08 SET F_07=(SELECT F_00 FROM T_10_01_02 WHERE F_01='SUSPENDED') WHERE F_00=?", otherId);
        assertProblem(get(permissions(companies.second()), other), 401, "AUTHENTICATION_REQUIRED");
        jdbc.update("UPDATE T_10_01_08 SET F_07=(SELECT F_00 FROM T_10_01_02 WHERE F_01='ACTIVE') WHERE F_00=?", otherId);
        assertCodes(get(permissions(companies.second()), other), companies.second(), List.of("synthetic.observe", "user.read"));

        // Role retirement and permission removal immediately affect subsequent reads with the same access token.
        jdbc.update("UPDATE T_10_01_04 SET F_03=FALSE WHERE F_00=?", fixture.readRole());
        assertProblem(get(permissions(companies.second()), admin), 403, "ACCESS_DENIED");
        assertProblem(get(permissions(companies.second()), other), 403, "ACCESS_DENIED");
        jdbc.update("DELETE FROM T_10_01_14 WHERE F_01=? AND F_02=?", fixture.adminRole(), fixture.catalogPermission());
        assertProblem(get(catalog(companies.first()), admin), 403, "ACCESS_DENIED");
        assertCodes(get(permissions(companies.first()), admin), companies.first(),
                EXPECTED.stream().filter(code -> !code.equals("identity-catalog.read")).toList());

        // Current company eligibility is rechecked, not cached with a previously issued token.
        jdbc.update("UPDATE T_10_02_11 SET F_06=? WHERE F_00=?",
                java.sql.Date.valueOf(LocalDate.now(ZoneOffset.UTC)), companies.first());
        assertProblem(get(permissions(companies.first()), admin), 403, "ACCESS_DENIED");

        var session = tokens.verify(admin, Instant.now());
        jdbc.update("UPDATE T_10_01_11 SET F_03=? WHERE F_00=?",
                Timestamp.from(Instant.now().minusSeconds(1)), session.sessionId());
        assertProblem(get(permissions(companies.first()), admin), 401, "AUTHENTICATION_REQUIRED");
        jdbc.update("UPDATE T_10_01_01 SET F_03=FALSE WHERE F_01='LOCAL'");
        assertProblem(get(permissions(companies.second()), other), 401, "AUTHENTICATION_REQUIRED");
        jdbc.update("UPDATE T_10_01_01 SET F_03=TRUE WHERE F_01='LOCAL'");
        jdbc.update("UPDATE T_10_01_08 SET F_07=(SELECT F_00 FROM T_10_01_02 WHERE F_01='DISABLED') WHERE F_00=?", otherId);
        assertProblem(get(permissions(companies.second()), other), 401, "AUTHENTICATION_REQUIRED");
    }


    @Test
    void listsOnlyLiveAuthorizedOperatingScopesWithoutCountDisclosure() throws Exception {
        Companies c = createCompanies();
        long alphaId = bootstrap.initialize(c.first(), "authz-admin", "authz-admin@example.invalid",
                PASSWORD, "synthetic-operator");
        long betaId = createAccount(c.second());
        OperatingScopeFixture fixture = createOperatingScopeFixture(c, alphaId, betaId);
        String alpha = login("authz-admin");
        String beta = login("authz-user");
        String endpoint = "/v1/me/operating-scopes";
        assertProblem(get(endpoint, null), 401, "AUTHENTICATION_REQUIRED");
        assertProblem(get(endpoint, "invalid.jwt"), 401, "AUTHENTICATION_REQUIRED");
        for (String invalid : List.of("", "0", "-1", "x", "9223372036854775808")) {
            assertProblem(get(endpoint + "?afterId=" + invalid, alpha), 400, "INVALID_REQUEST");
        }

        var first = get(endpoint, alpha);
        assertThat(first.statusCode()).isEqualTo(200);
        assertThat(first.headers().firstValue("Cache-Control").orElse("")).contains("no-store");
        Map<String, Object> page = JsonPath.read(first.body(), "$");
        assertThat(page).containsOnlyKeys("items", "nextAfterId");
        String cursor = JsonPath.read(first.body(), "$.nextAfterId");
        assertThat(cursor).isEqualTo(Long.toString(fixture.alphaSystems().get(99)));
        assertOperatingItems(first, fixture.alphaSystems().subList(0, 100));
        assertThat((String) JsonPath.read(first.body(), "$.items[0].label")).isEqualTo("R03 FR 0");

        var last = get(endpoint + "?afterId=" + cursor, alpha);
        assertOperatingItems(last, fixture.alphaSystems().subList(100, 101));
        assertThat((Object) JsonPath.read(last.body(), "$.nextAfterId")).isNull();
        assertOperatingItems(get(endpoint, beta), List.of(fixture.betaSystem()));
        assertOperatingItems(get(endpoint + "?afterId=" + Long.MAX_VALUE, alpha), List.of());

        var token = tokens.verify(alpha, Instant.now());
        var principal = new CurrentIdentity(token.userId(), "authz-admin", token.sessionId());
        var previous = SecurityContextHolder.getContext();
        var context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(UsernamePasswordAuthenticationToken.authenticated(principal, null, List.of()));
        SecurityContextHolder.setContext(context);
        long selected = fixture.alphaSystems().getFirst();
        try {
            assertThat(operatingScopes.requireScope(principal, "pipeline-system:" + selected))
                    .isEqualTo(new OperatingScopeQueryService.AuthorizedScope(c.first(), selected));
            assertThatThrownBy(() -> operatingScopes.requireScope(principal, "pipeline-system:" + fixture.betaSystem()))
                    .isInstanceOf(AccessDeniedException.class).hasMessage("Access denied");
            assertThatThrownBy(() -> operatingScopes.requireScope(principal, "pipeline-system:" + Long.MAX_VALUE))
                    .isInstanceOf(AccessDeniedException.class).hasMessage("Access denied");
        } finally {
            SecurityContextHolder.setContext(previous);
        }

        Timestamp revoked = Timestamp.from(Instant.now().minusMillis(100));
        jdbc.update("UPDATE T_10_01_15 SET F_03=?, F_11=? WHERE F_00 IN (?,?)",
                revoked, alphaId, fixture.firstGrant(), fixture.duplicateGrant());
        assertOperatingItems(get(endpoint, alpha), List.of());
        jdbc.update("UPDATE T_10_01_16 SET F_03=?, F_11=? WHERE F_00=?",
                revoked, alphaId, fixture.inheritedGrant());
        assertOperatingItems(get(endpoint, beta), List.of());
    }

    @Test
    void discoversIndependentCompanyCapabilitiesAndEnforcesExactSystemGrants() throws Exception {
        Companies c = createCompanies();
        long adminId = bootstrap.initializeWithPlatform(c.first(), "authz-admin", "authz-admin@example.invalid",
                PASSWORD, "synthetic-operator", "R074_PLATFORM", "Synthetic platform");
        long observerId = createAccount(c.first());
        long betaId = createAccount(c.second(), "authz-beta");
        long platformId = createAccount(c.first(), "authz-platform");
        long mixedId = createAccount(c.first(), "authz-mixed");
        Instant now = Instant.now().truncatedTo(java.time.temporal.ChronoUnit.SECONDS);
        long[] fixture = new TransactionTemplate(transactions).execute(tx -> {
            User admin = entityManager.find(User.class, adminId);
            User observer = entityManager.find(User.class, observerId);
            User beta = entityManager.find(User.class, betaId);
            User platform = entityManager.find(User.class, platformId);
            var scope = permission("operating-scope.read");
            var net = permission("network.read");
            var inventory = permission("overview-inventory.read");
            var networkGlobal = permission("network.global-read");
            var overviewGlobal = permission("overview-inventory.global-read");
            Role ordinary = role("R074_ORDINARY", scope);
            entityManager.persist(new RolePermission(ordinary, net));
            entityManager.persist(new RolePermission(ordinary, inventory));
            Role restricted = role("R074_RESTRICTED", scope);
            entityManager.persist(new RolePermission(restricted, net));
            Role netGlobal = role("R074_NETWORK_GLOBAL", networkGlobal);
            Role invGlobal = role("R074_OVERVIEW_GLOBAL", overviewGlobal);
            grant(admin, ordinary, AuthorizationScope.global(c.first()), now.minusSeconds(60), null, admin);
            grant(admin, restricted, AuthorizationScope.global(c.first()), now.minusSeconds(60), null, admin);
            grant(beta, ordinary, AuthorizationScope.global(c.second()), now.minusSeconds(60), null, admin);
            grant(beta, netGlobal, AuthorizationScope.global(c.second()), now.minusSeconds(60), null, admin);
            grant(beta, invGlobal, AuthorizationScope.global(c.second()), now.minusSeconds(60), null, admin);
            var expired = grant(admin, netGlobal, AuthorizationScope.global(c.first()), now.minusSeconds(120), now.minusSeconds(60), admin);
            var revoked = grant(admin, invGlobal, AuthorizationScope.global(c.first()), now.minusSeconds(120), null, admin);
            revoked.revoke(now.minusSeconds(60), admin);
            var type = new PipelineSystemType("R074_TYPE", null, null, "Systems", true);
            var state = new OperationalStatus("R074_ACTIVE", null, null, "Active", true);
            entityManager.persist(type);
            entityManager.persist(state);
            var selected = new PipelineSystem("R074_SELECTED", null, null, "Selected", null, null, null, c.first(), type, state);
            var sibling = new PipelineSystem("R074_SIBLING", null, null, "Sibling", null, null, null, c.first(), type, state);
            var foreign = new PipelineSystem("R074_FOREIGN", null, null, "Foreign", null, null, null, c.second(), type, state);
            var retired = new PipelineSystem("R074_RETIRED", null, null, "Retired", LocalDate.now(ZoneOffset.UTC).minusDays(1),
                    LocalDate.now(ZoneOffset.UTC), null, c.first(), type, state);
            for (var system : List.of(selected, sibling, foreign, retired)) entityManager.persist(system);
            entityManager.flush();
            // Legacy pipeline reference intentionally equals a system ID: it must not grant system access.
            grant(observer, ordinary, AuthorizationScope.pipeline(c.first(), sibling.getId()), now.minusSeconds(60), null, admin);
            var platformRole = entityManager.createQuery("select r from Role r where r.code='R074_PLATFORM'", Role.class).getSingleResult();
            entityManager.persist(new dz.sh.hyflo.modules.foundation.identity.domain.model.PlatformRoleGrant(platform,
                    platformRole, now.minusSeconds(60), null, "synthetic platform-only", java.util.UUID.randomUUID().toString(), admin));
            var group = new Group("R074_GROUP", "Synthetic group");
            entityManager.persist(group);
            entityManager.persist(new GroupMembership(platform, group, now.minusSeconds(60), now.plusSeconds(3600), admin));
            for (Role r : List.of(ordinary, netGlobal, invGlobal)) entityManager.persist(new GroupRoleGrant(group, r,
                    AuthorizationScope.global(c.first()), "synthetic group", now.minusSeconds(60), now.plusSeconds(3600), admin));
            User mixed = entityManager.find(User.class, mixedId);
            grant(mixed, role("P104B_SCOPE_ONLY", scope), AuthorizationScope.pipelineSystem(c.first(), selected.getId()),
                    now.minusSeconds(60), now.plusSeconds(3600), admin);
            var networkGroup = new Group("P104B_NETWORK_GROUP", "Synthetic Network group");
            entityManager.persist(networkGroup);
            entityManager.persist(new GroupMembership(mixed, networkGroup, now.minusSeconds(60), now.plusSeconds(3600), admin));
            entityManager.persist(new GroupRoleGrant(networkGroup, role("P104B_INHERITED_NETWORK", net),
                    AuthorizationScope.global(c.first()), "synthetic group", now.minusSeconds(60), now.plusSeconds(3600), admin));
            entityManager.flush();
            return new long[]{selected.getId(), sibling.getId(), foreign.getId(), retired.getId(),
                    restricted.getId(), netGlobal.getId(), invGlobal.getId(), ordinary.getId()};
        });
        String admin = login("authz-admin");
        String observer = login("authz-user");
        String beta = login("authz-beta");
        String platform = login("authz-platform");
        String companies = "/v1/me/company-operating-scopes";
        String systems = "/v1/me/operating-scopes";
        String graph = "/v1/network/graph";
        String inventory = "/v1/overview/inventory";
        String workspace = "/v1/workspace/network/contexts";
        String workspaceInventory = "/v1/workspace/overview/inventory";
        String selectedId = "pipeline-system:" + fixture[0];
        String siblingId = "pipeline-system:" + fixture[1];
        String companyId = "company:" + c.first();
        assertProblem(get(workspace, null), 401, "AUTHENTICATION_REQUIRED");
        for (String cursor : List.of("", "0", "company:0", "pipeline-system:01", "company:9223372036854775808")) {
            assertProblem(get(workspace + "?afterId=" + cursor, admin), 400, "INVALID_REQUEST");
        }
        assertThat(workspaceContextIds(get(workspace, admin))).containsExactly(selectedId, siblingId);
        assertThat(workspaceContextIds(get(workspace, beta))).containsExactly("company:" + c.second(),
                "pipeline-system:" + fixture[2]);
        assertThat(workspaceContextIds(get(workspace, observer))).isEmpty();
        assertThat(workspaceContextIds(get(workspace, platform))).isEmpty();
        String mixed = login("authz-mixed");
        assertThat(workspaceContextIds(get(workspace, mixed))).containsExactly(selectedId);
        assertInventoryDenied(get(workspaceInventory, mixed));
        assertProblem(get(companies, null), 401, "AUTHENTICATION_REQUIRED");
        for (String invalid : List.of("", "0", "-1", "x", "9223372036854775808"))
            assertProblem(get(companies + "?afterId=" + invalid, admin), 400, "INVALID_REQUEST");
        assertCompanyItems(get(companies, admin), List.of());
        assertCompanyItems(get(companies, observer), List.of());
        assertCompanyItems(get(companies, platform), List.of());
        assertOperatingItems(get(systems, platform), List.of());
        assertOperatingItems(get(systems, admin), List.of(fixture[0], fixture[1]));
        assertOperatingItems(get(systems, observer), List.of());
        assertCompanyItems(get(companies, beta), List.of(companyItem(c.second(), "AUTHZ_SECOND", true, true)));
        assertOperatingItems(get(systems, beta), List.of(fixture[2]));
        assertNetworkDenied(get(graph + networkScope(fixture[0]), beta));
        assertNetworkDenied(get(graph + "?scopeId=company:" + c.second(), beta));

        long[] globals = new TransactionTemplate(transactions).execute(tx -> {
            User actor = entityManager.find(User.class, adminId);
            var network = grant(actor, entityManager.find(Role.class, fixture[5]), AuthorizationScope.global(c.first()),
                    now.minusSeconds(10), now.plusSeconds(3600), actor);
            var overview = grant(actor, entityManager.find(Role.class, fixture[6]), AuthorizationScope.global(c.first()),
                    now.minusSeconds(10), now.plusSeconds(3600), actor);
            entityManager.flush();
            return new long[]{network.getId(), overview.getId()};
        });
        assertCompanyItems(get(companies, admin), List.of(companyItem(c.first(), "AUTHZ_FIRST", true, true)));
        assertCompanyItems(get(companies + "?afterId=" + c.first(), admin), List.of());
        var token = tokens.verify(admin, Instant.now());
        var principal = new CurrentIdentity(token.userId(), "authz-admin", token.sessionId());
        var previous = SecurityContextHolder.getContext();
        var context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(UsernamePasswordAuthenticationToken.authenticated(principal, null, List.of()));
        SecurityContextHolder.setContext(context);
        try {
            assertThat(operatingScopes.requireCompanyScope(principal, "company:" + c.first(), "network.read")).isEqualTo(c.first());
            assertThat(operatingScopes.requireCompanyScope(principal, "company:" + c.first(), "overview-inventory.read")).isEqualTo(c.first());
            assertThatThrownBy(() -> operatingScopes.requireCompanyScope(principal, "company:" + c.second(), "network.read"))
                    .isInstanceOf(AccessDeniedException.class);
        } finally {
            SecurityContextHolder.setContext(previous);
        }
        jdbc.update("UPDATE T_10_01_15 SET F_03=?, F_11=? WHERE F_00=?", Timestamp.from(Instant.now()), adminId, globals[1]);
        assertCompanyItems(get(companies, admin), List.of(companyItem(c.first(), "AUTHZ_FIRST", true, false)));
        assertThat(workspaceContextIds(get(workspace, admin))).containsExactly(companyId, selectedId, siblingId);
        assertThat(workspaceContextIds(get(workspaceInventory, admin))).containsExactly(selectedId, siblingId);
        long overviewGrant = new TransactionTemplate(transactions).execute(tx -> {
            User actor = entityManager.find(User.class, adminId);
            return grant(actor, entityManager.find(Role.class, fixture[6]), AuthorizationScope.global(c.first()),
                    now.minusSeconds(10), now.plusSeconds(3600), actor).getId();
        });
        jdbc.update("UPDATE T_10_01_15 SET F_03=?, F_11=? WHERE F_00=?", Timestamp.from(Instant.now()), adminId, globals[0]);
        assertCompanyItems(get(companies, admin), List.of(companyItem(c.first(), "AUTHZ_FIRST", false, true)));
        assertThat(workspaceContextIds(get(workspace, admin))).containsExactly(selectedId, siblingId);
        assertThat(workspaceContextIds(get(workspaceInventory, admin))).containsExactly(companyId);
        jdbc.update("UPDATE T_10_01_15 SET F_03=?, F_11=? WHERE F_00=?", Timestamp.from(Instant.now()), adminId, overviewGrant);
        assertCompanyItems(get(companies, admin), List.of());

        String root = "/v1/identity/users/" + observerId + "/role-grants";
        String company = "?companyId=" + c.first();
        String exact = company + "&pipelineSystemId=" + fixture[0];
        String other = company + "&pipelineSystemId=" + fixture[1];
        String request = grantBody(fixture[4], now.plusSeconds(1800));
        assertThat(get(root + company, admin).body()).isEqualTo("[]");
        assertThat(get(root + exact, admin).body()).isEqualTo("[]");
        assertProblem(get(root + exact, observer), 403, "ACCESS_DENIED");
        assertProblem(post(root + exact, request, observer), 403, "ACCESS_DENIED");
        for (long denied : List.of(fixture[2], fixture[3], Long.MAX_VALUE)) {
            String bad = company + "&pipelineSystemId=" + denied;
            assertProblem(get(root + bad, admin), 403, "ACCESS_DENIED");
            assertProblem(post(root + bad, request, admin), 403, "ACCESS_DENIED");
        }
        assertProblem(post("/v1/identity/users/" + betaId + "/role-grants" + exact, request, admin), 403, "ACCESS_DENIED");
        assertProblem(post(root + exact, grantBody(fixture[5], now.plusSeconds(1800)), admin), 403, "ACCESS_DENIED");
        var assigned = post(root + exact, request, admin);
        assertThat(assigned.statusCode()).isEqualTo(201);
        assertThat(JsonPath.<String>read(assigned.body(), "$.scopeType")).isEqualTo("PIPELINE_SYSTEM");
        assertThat(JsonPath.<String>read(assigned.body(), "$.pipelineSystemId")).isEqualTo(Long.toString(fixture[0]));
        long grantId = JsonPath.<Number>read(assigned.body(), "$.id").longValue();
        assertThat(JsonPath.<Number>read(assigned.body(), "$.grantedBy").longValue()).isEqualTo(adminId);
        assertThat(JsonPath.<String>read(get(root + exact, admin).body(), "$[0].pipelineSystemId")).isEqualTo(Long.toString(fixture[0]));
        assertThat(get(root + exact + "&afterId=" + grantId, admin).body()).isEqualTo("[]");
        assertThat(get(root + company, admin).body()).isEqualTo("[]");
        assertThat(get(root + other, admin).body()).isEqualTo("[]");
        assertProblem(post(root + exact, request, admin), 409, "ACCOUNT_OPERATION_REJECTED");
        assertOperatingItems(get(systems, observer), List.of(fixture[0]));
        assertThat(get(graph + networkScope(fixture[0]), observer).statusCode()).isEqualTo(200);
        assertInventoryDenied(get(inventory + networkScope(fixture[0]), observer));
        assertThat(workspaceContextIds(get(workspace, observer))).containsExactly(selectedId);
        assertInventoryDenied(get(workspaceInventory, observer));
        for (long denied : List.of(fixture[1], fixture[2], fixture[3], Long.MAX_VALUE))
            assertNetworkDenied(get(graph + networkScope(denied), observer));
        assertCompanyItems(get(companies, observer), List.of());

        // The same role may be granted in a separate system; exact membership is deduplicated.
        var second = post(root + other, request, admin);
        assertThat(second.statusCode()).isEqualTo(201);
        long secondGrant = JsonPath.<Number>read(second.body(), "$.id").longValue();
        assertOperatingItems(get(systems, observer), List.of(fixture[0], fixture[1]));
        assertThat(get(graph + networkScope(fixture[1]), observer).statusCode()).isEqualTo(200);
        assertThat(post(root + "/" + secondGrant + "/revoke" + other, "", admin).statusCode()).isEqualTo(204);
        assertOperatingItems(get(systems, observer), List.of(fixture[0]));
        assertNetworkDenied(get(graph + networkScope(fixture[1]), observer));
        var legacy = post(root + company, request, admin);
        assertThat(legacy.statusCode()).isEqualTo(201);
        assertThat(JsonPath.<Map<String,Object>>read(legacy.body(), "$")).doesNotContainKey("pipelineSystemId")
                .containsEntry("scopeType", "GLOBAL");
        long legacyId = JsonPath.<Number>read(legacy.body(), "$.id").longValue();
        assertOperatingItems(get(systems, observer), List.of(fixture[0], fixture[1]));
        assertThat(post(root + "/" + legacyId + "/revoke" + company, "", admin).statusCode()).isEqualTo(204);
        assertOperatingItems(get(systems, observer), List.of(fixture[0]));

        // Edit the role after grant creation; administrative and global permissions remain unusable.
        new TransactionTemplate(transactions).executeWithoutResult(tx -> {
            Role role = entityManager.find(Role.class, fixture[4]);
            for (String code : List.of("network.global-read", "user.read"))
                entityManager.persist(new RolePermission(role, permission(code)));
        });
        assertCompanyItems(get(companies, observer), List.of());
        assertProblem(get(permissions(c.first()), observer), 403, "ACCESS_DENIED");
        assertProblem(get("/v1/identity/users?companyId=" + c.first(), observer), 403, "ACCESS_DENIED");
        assertThat(get(graph + networkScope(fixture[0]), observer).statusCode()).isEqualTo(200);
        assertProblem(post(root + "/" + grantId + "/revoke" + company, "", admin), 403, "ACCESS_DENIED");
        assertProblem(post(root + "/" + grantId + "/revoke" + other, "", admin), 403, "ACCESS_DENIED");
        assertThat(post(root + "/" + grantId + "/revoke" + exact, "", admin).statusCode()).isEqualTo(204);
        assertThat(JsonPath.<Number>read(get(root + exact, admin).body(), "$[0].revokedBy").longValue()).isEqualTo(adminId);
        assertOperatingItems(get(systems, observer), List.of());
        assertNetworkDenied(get(graph + networkScope(fixture[0]), observer));
        // An expired restricted grant and a forged foreign system membership remain invisible.
        new TransactionTemplate(transactions).executeWithoutResult(tx -> {
            var recipient = entityManager.find(User.class, observerId);
            var actor = entityManager.find(User.class, adminId);
            var role = entityManager.find(Role.class, fixture[4]);
            grant(recipient, role, AuthorizationScope.pipelineSystem(c.first(), fixture[1]),
                    now.minusSeconds(120), now.minusSeconds(60), actor);
            grant(recipient, role, AuthorizationScope.pipelineSystem(c.first(), fixture[2]),
                    now.minusSeconds(10), now.plusSeconds(3600), actor);
        });
        assertOperatingItems(get(systems, observer), List.of());
        assertNetworkDenied(get(graph + networkScope(fixture[2]), observer));
        assertThat(workspaceContextIds(get(workspace, observer))).isEmpty();
        assertThat(get("/api-docs", admin).body()).contains("/v1/me/company-operating-scopes", "pipelineSystemId");
        var added = new TransactionTemplate(transactions).execute(tx -> {
            var base = entityManager.find(PipelineSystem.class, fixture[0]);
            var ids = new ArrayList<String>();
            for (int i = 0; i < 52; i++) {
                var row = new PipelineSystem("P104B_DIRECTORY_" + i, null, null, "Workspace " + i, null, null, null,
                        c.first(), base.getPipelineSystemType(), base.getOperationalStatus());
                entityManager.persist(row);
                ids.add("pipeline-system:" + row.getId());
            }
            return ids;
        });
        var expected = new ArrayList<>(List.of(companyId, selectedId, siblingId));
        expected.addAll(added);
        var firstPage = get(workspace, admin);
        assertThat(workspaceContextIds(firstPage)).containsExactlyElementsOf(expected.subList(0, 50));
        String cursor = JsonPath.read(firstPage.body(), "$.nextAfterId");
        assertThat(cursor).isEqualTo(expected.get(49));
        var nextPage = get(workspace + "?afterId=" + cursor, admin);
        assertThat(workspaceContextIds(nextPage)).containsExactlyElementsOf(expected.subList(50, expected.size()));
        assertThat(JsonPath.<Object>read(nextPage.body(), "$.nextAfterId")).isNull();
        assertThat(workspaceContextIds(get(workspace + "?afterId=" + companyId, admin)))
                .containsExactlyElementsOf(expected.subList(1, 51));
    }

    private static Map<String, Object> companyItem(long id, String label, boolean network, boolean overview) {
        return Map.of("scopeId", "company:" + id, "label", label, "network", network, "overviewInventory", overview);
    }

    private static void assertCompanyItems(HttpResponse<String> response, List<Map<String, Object>> expected) {
        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.headers().firstValue("Cache-Control")).contains("no-store");
        assertThat(JsonPath.<Map<String, Object>>read(response.body(), "$")).containsOnlyKeys("items", "nextAfterId");
        assertThat(JsonPath.<List<Map<String, Object>>>read(response.body(), "$.items")).containsExactlyElementsOf(expected);
        assertThat(JsonPath.<Object>read(response.body(), "$.nextAfterId")).isNull();
    }

    @Test
    void countsAuthorizedCompanyOverviewInventoryFromDistinctOwnerRecords() throws Exception {
        Companies c = createCompanies();
        long adminId = bootstrap.initializeWithPlatform(c.first(), "authz-admin", "authz-admin@example.invalid",
                PASSWORD, "synthetic-operator", "R0742_PLATFORM", "Synthetic platform");
        long restrictedId = createAccount(c.first(), "authz-restricted");
        long missingBaseId = createAccount(c.first(), "authz-missing-base");
        long platformId = createAccount(c.first(), "authz-platform");
        long emptyId = createAccount(c.third(), "authz-empty");
        long foreignId = createAccount(c.second(), "authz-foreign");
        long curatorId = createAccount(c.first(), "inventory-curator");
        var fixture = new TransactionTemplate(transactions).execute(tx -> {
            var admin = entityManager.find(User.class, adminId);
            var ordinary = role("R0742_ORDINARY", permission("operating-scope.read"));
            entityManager.persist(new RolePermission(ordinary, permission("overview-inventory.read")));
            entityManager.persist(new RolePermission(ordinary, permission("network.read")));
            var overviewGlobal = role("R0742_OVERVIEW", permission("overview-inventory.global-read"));
            var networkGlobal = role("R0742_NETWORK", permission("network.global-read"));
            Instant now = Instant.now().minusSeconds(5);
            grant(admin, ordinary, AuthorizationScope.global(c.first()), now, null, admin);
            var missing = entityManager.find(User.class, missingBaseId);
            grant(missing, overviewGlobal, AuthorizationScope.global(c.first()), now, null, admin);
            for (long id : List.of(emptyId, foreignId)) {
                var user = entityManager.find(User.class, id);
                long company = id == emptyId ? c.third() : c.second();
                grant(user, ordinary, AuthorizationScope.global(company), now, null, admin);
                grant(user, overviewGlobal, AuthorizationScope.global(company), now, null, admin);
            }
            var platform = entityManager.find(User.class, platformId);
            var platformRole = entityManager.createQuery("select r from Role r where r.code='R0742_PLATFORM'", Role.class)
                    .getSingleResult();
            entityManager.persist(new dz.sh.hyflo.modules.foundation.identity.domain.model.PlatformRoleGrant(platform,
                    platformRole, now, null, "synthetic platform-only", java.util.UUID.randomUUID().toString(), admin));

            LocalDate today = LocalDate.now(ZoneOffset.UTC);
            var root = entityManager.find(OrganizationUnit.class, c.first());
            var divisionType = entityManager.find(OrganizationUnit.class, c.division()).getOrganizationUnitType();
            var division = new OrganizationUnit("R0742_DIVISION", null, null, "Eligible division", divisionType,
                    root, today.minusDays(1), null, root.getOrganizationUnitStatus());
            var expired = new OrganizationUnit("R0742_EXPIRED_DIVISION", null, null, "Expired division", divisionType,
                    root, today.minusDays(2), today, root.getOrganizationUnitStatus());
            entityManager.persist(division);
            entityManager.persist(expired);
            var systemType = new PipelineSystemType("R0742_SYSTEMS", null, null, "Synthetic systems", true);
            var pipelineType = new PipelineType("R0742_PIPELINES", null, null, "Synthetic pipelines", true);
            var operationalStatus = new OperationalStatus("R0742_OPERATIONAL", null, null, "Synthetic status", true);
            var assetStatus = new AssetStatus("R0742_CURRENT", null, null, "Synthetic status", true);
            var stationType = new FacilityType("CS", null, null, "Compression station", true);
            var pumpType = new FacilityType("PS", null, null, "Pumping station", true);
            var terminalType = new FacilityType("DT", null, null, "Delivery terminal", true);
            var literalStation = new FacilityType("STATION", null, null, "Unclassified station", true);
            var literalTerminal = new FacilityType("TERMINAL", null, null, "Unclassified terminal", true);
            for (Object reference : List.of(systemType, pipelineType, operationalStatus, assetStatus,
                    stationType, pumpType, terminalType, literalStation, literalTerminal))
                entityManager.persist(reference);
            long productZ = mapProduct("R2_OVERVIEW_Z", true).getId();
            long productA = mapProduct("R2_OVERVIEW_A", false).getId();
            long foreignProduct = mapProduct("R2_OVERVIEW_FOREIGN", true).getId();
            var selected = new PipelineSystem("R0742_SELECTED", null, null, "Selected", null, null, productZ,
                    c.first(), systemType, operationalStatus);
            var sibling = new PipelineSystem("R0742_SIBLING", null, null, "Sibling", null, null, productA,
                    division.getId(), systemType, operationalStatus);
            var empty = new PipelineSystem("R0742_EMPTY", null, null, "Empty", null, null, null,
                    c.first(), systemType, operationalStatus);
            var foreign = new PipelineSystem("R0742_FOREIGN", null, null, "Foreign", null, null, foreignProduct,
                    c.second(), systemType, operationalStatus);
            var retired = new PipelineSystem("R0742_RETIRED", null, null, "Retired", null, today, foreignProduct,
                    c.first(), systemType, operationalStatus);
            var excluded = new PipelineSystem("R0742_EXCLUDED", null, null, "Excluded owner", null, null, foreignProduct,
                    expired.getId(), systemType, operationalStatus);
            for (var system : List.of(selected, sibling, empty, foreign, retired, excluded)) entityManager.persist(system);
            var station = inventoryFacility("R0742_STATION", stationType, assetStatus, division.getId(), null, null);
            var secondStation = inventoryFacility("R0742_SECOND_STATION", pumpType, assetStatus, c.first(), today.plusDays(1), null);
            var terminalA = inventoryFacility("R0742_A", terminalType, assetStatus, c.first(), null, null);
            var terminalB = inventoryFacility("R0742_B", terminalType, assetStatus, c.first(), null, null);
            var directionless = inventoryFacility("R0742_LINK_ONLY", terminalType, assetStatus, c.first(), null, null);
            var foreignStation = inventoryFacility("R0742_FOREIGN_STATION", stationType, assetStatus, c.second(), null, null);
            var retiredStation = inventoryFacility("R0742_RETIRED_STATION", stationType, assetStatus, c.first(), null, today);
            var decomStation = inventoryFacility("R0742_DECOM_STATION", stationType, assetStatus, c.first(), today, null);
            var excludedStation = inventoryFacility("R0742_EXCLUDED_STATION", stationType, assetStatus, expired.getId(), null, null);
            inventoryFacility("R0742_UNLINKED", stationType, assetStatus, c.first(), null, today.plusDays(1));
            var pastRetired = inventoryFacility("R0501_PAST_RETIRED", stationType, assetStatus, c.first(), null, today.minusDays(1));
            var pastDecommissioned = inventoryFacility("R0501_PAST_DECOM", stationType, assetStatus, c.first(), today.minusDays(1), null);
            entityManager.persist(new PipelineSystemFacility(pastRetired.getId(), selected));
            entityManager.persist(new PipelineSystemFacility(pastDecommissioned.getId(), selected));
            var literalStationFacility = inventoryFacility("R0501_LITERAL_STATION", literalStation, assetStatus, c.first(), null, null);
            var literalTerminalFacility = inventoryFacility("R0501_LITERAL_TERMINAL", literalTerminal, assetStatus, c.first(), null, null);
            for (var facility : List.of(literalStationFacility, literalTerminalFacility)) {
                entityManager.persist(new PipelineSystemFacility(facility.getId(), selected));
            }
            for (var facility : List.of(station, terminalA, terminalB, directionless, foreignStation,
                    retiredStation, decomStation, excludedStation))
                entityManager.persist(new PipelineSystemFacility(facility.getId(), selected));
            for (var facility : List.of(station, secondStation, terminalA))
                entityManager.persist(new PipelineSystemFacility(facility.getId(), sibling));
            entityManager.persist(new PipelineSystemFacility(foreignStation.getId(), foreign));
            // Invalid references outside the authorized eligible system set must be ignored.
            entityManager.persist(new PipelineSystemFacility(Long.MAX_VALUE, retired));
            entityManager.persist(new PipelineSystemFacility(Long.MAX_VALUE, excluded));
            inventoryPipeline("R0742_AB", selected, pipelineType, operationalStatus, division.getId(), terminalA, terminalB, null, null);
            inventoryPipeline("R0742_AS", selected, pipelineType, operationalStatus, c.first(), terminalA, station, null, null);
            inventoryPipeline("R0742_BA", selected, pipelineType, operationalStatus, c.first(), terminalB, terminalA, null, null);
            inventoryPipeline("R0742_OTHER_AS", sibling, pipelineType, operationalStatus, division.getId(), terminalA, secondStation, null, null);
            inventoryPipeline("R0742_FOREIGN_PIPE", selected, pipelineType, operationalStatus, c.second(), directionless, terminalB, null, null);
            inventoryPipeline("R0742_RETIRED_PIPE", selected, pipelineType, operationalStatus, c.first(), directionless, terminalB, null, today);
            inventoryPipeline("R0742_DECOM_PIPE", selected, pipelineType, operationalStatus, c.first(), terminalB, directionless, today, null);
            inventoryPipeline("R0742_EXCLUDED_PIPE", excluded, pipelineType, operationalStatus, c.first(), directionless, terminalA, null, null);
            grant(entityManager.find(User.class, restrictedId), ordinary,
                    AuthorizationScope.pipelineSystem(c.first(), selected.getId()), now, now.plusSeconds(3600), admin);
            entityManager.flush();
            return new CompanyInventoryFixture(selected.getId(), sibling.getId(), empty.getId(), foreign.getId(),
                    station.getId(), terminalA.getId(), systemType.getId(), operationalStatus.getId(),
                    overviewGlobal.getId(), networkGlobal.getId());
        });
        String endpoint = "/v1/overview/inventory";
        String company = "?scopeId=company%3A" + c.first();
        String selected = "?scopeId=pipeline-system%3A" + fixture.selected();
        String admin = login("authz-admin");
        String restricted = login("authz-restricted");
        String missingBase = login("authz-missing-base");
        String platform = login("authz-platform");
        String empty = login("authz-empty");
        String foreign = login("authz-foreign");

        // No type code confers a designation; use the authorized catalog command.
        assertInventory(get(endpoint + selected, admin), fixture.selected(), 3, 0, 0, 0, 0);
        assertMapInventory(get(MAP_INVENTORY, admin), 3, 4, 0, 0);
        long curatorRole = createMapPlatformRole(admin, "R0501_CURATOR", MAP_CURATOR_PERMISSIONS);
        assertConfigured(post(firstAppointment(curatorId), appointmentBody(curatorRole), admin), 201);
        String curator = login("inventory-curator");
        String transport = createCategory(curator, "TRANSPORT", null, "Transport");
        String production = createCategory(curator, "PRODUCTION", null, "Production");
        long cs = jdbc.queryForObject("SELECT F_00 FROM T_30_02_01 WHERE F_01='CS'", Long.class);
        long ps = jdbc.queryForObject("SELECT F_00 FROM T_30_02_01 WHERE F_01='PS'", Long.class);
        long dt = jdbc.queryForObject("SELECT F_00 FROM T_30_02_01 WHERE F_01='DT'", Long.class);
        assertConfigured(putConfiguration(typeAssignment(cs), terminalAssignment(transport, true, false, "pump", "0"), curator), 204);
        assertConfigured(putConfiguration(typeAssignment(ps), terminalAssignment(transport, true, false, null, "0"), curator), 204);
        long otherStation = jdbc.queryForObject("SELECT F_00 FROM T_30_02_01 WHERE F_01='STATION'", Long.class);
        assertConfigured(putConfiguration(typeAssignment(otherStation),
                terminalAssignment(transport, true, false, "compressor", "0"), curator), 204);
        assertThat(JsonPath.<List<Map<String, Object>>>read(get("/v1/network/map/facilities", curator).body(), "$.items"))
                .anySatisfy(row -> assertThat(row).containsEntry("code", "R0501_LITERAL_STATION")
                        .containsEntry("station", true).containsEntry("markerKind", "compressor"));
        assertMapInventory(get(MAP_INVENTORY, curator), 3, 4, 1, 2);
        assertMapInventory(get(MAP_INVENTORY + "?scopeId=company:" + c.first() + "&companyId=" + c.first(), foreign),
                1, 0, 0, 1);
        // Terminal designation does not depend on the Transport category or a terminal marker.
        assertConfigured(putConfiguration(typeAssignment(dt), terminalAssignment(production, false, true, "other", "0"), curator), 204);
        assertThat(JsonPath.<List<Map<String, Object>>>read(get(MAP_TYPES, curator).body(), "$.items"))
                .anySatisfy(row -> assertThat(row).containsEntry("typeId", Long.toString(dt))
                        .containsEntry("terminal", true).containsEntry("markerKind", "other"));
        String workspace = "/v1/workspace/overview/inventory";
        assertProblem(get(workspace, null), 401, "AUTHENTICATION_REQUIRED");
        assertProblem(get(workspace + "?afterId=pipeline-system:0", admin), 400, "INVALID_REQUEST");
        for (String access : List.of(missingBase, platform)) assertInventoryDenied(get(workspace, access));
        var systemBlocks = get(workspace, restricted);
        assertThat(workspaceContextIds(systemBlocks)).containsExactly("pipeline-system:" + fixture.selected());
        assertWorkspaceInventoryBlock(systemBlocks, get(endpoint + selected, restricted), "pipeline-system:" + fixture.selected());
        var zeroBlock = get(workspace, empty);
        assertThat(workspaceContextIds(zeroBlock)).containsExactly("company:" + c.third());
        assertWorkspaceInventoryBlock(zeroBlock, get(endpoint + "?scopeId=company%3A" + c.third(), empty), "company:" + c.third());
        assertProblem(get(endpoint + company, null), 401, "AUTHENTICATION_REQUIRED");
        String denied = assertInventoryDenied(get(endpoint + company, admin));
        for (String access : List.of(restricted, missingBase, platform, foreign))
            assertThat(assertInventoryDenied(get(endpoint + company, access))).isEqualTo(denied);
        assertInventory(get(endpoint + selected, restricted), fixture.selected(), 3, 0, 1, 2, 2);
        assertInventory(get(endpoint + selected, admin), fixture.selected(), 3, 0, 1, 2, 2);
        assertCompanyInventory(get(endpoint + "?scopeId=company%3A" + c.third(), empty), c.third(), 0, 0, 0, 0, 0, 0);
        assertMapInventory(get(MAP_INVENTORY, empty), 0, 0, 0, 0);
        new TransactionTemplate(transactions).executeWithoutResult(tx -> {
            var type = entityManager.getReference(FacilityType.class, cs);
            var status = entityManager.find(Facility.class, fixture.station()).getAssetStatus();
            inventoryFacility("R0501_NO_NETWORK", type, status, c.third(), null, null);
        });
        var standaloneCompany = get(endpoint + "?scopeId=company%3A" + c.third(), empty);
        assertCompanyInventory(standaloneCompany, c.third(), 0, 0, 0, 1, 0, 0);
        assertMapMatchesOverview(get(MAP_INVENTORY, empty), standaloneCompany);
        assertWorkspaceInventoryBlock(get(workspace, empty), standaloneCompany, "company:" + c.third());
        assertCompanyInventory(get(endpoint + "?scopeId=company%3A" + c.second(), foreign), c.second(), 1, 0, 0, 1, 0, 0);

        long networkGrant = grantCompanyInventoryPermission(adminId, c.first(), fixture.networkRole());
        assertThat(assertInventoryDenied(get(endpoint + company, admin))).isEqualTo(denied);
        long overviewGrant = grantCompanyInventoryPermission(adminId, c.first(), fixture.overviewRole());
        assertCompanyInventory(get(endpoint + company, admin), c.first(), 3, 4, 1, 2, 2, 2);
        var productInventory = get(endpoint + company, admin);
        var buckets = JsonPath.<List<Map<String, Object>>>read(productInventory.body(), "$.productCounts");
        assertThat(buckets).hasSize(3);
        assertThat(buckets.get(0)).containsEntry("productCode", "R2_OVERVIEW_A")
                .containsEntry("pipelineSystems", 1).containsEntry("pipelines", 1);
        assertThat(buckets.get(1)).containsEntry("productCode", "R2_OVERVIEW_Z")
                .containsEntry("pipelineSystems", 1).containsEntry("pipelines", 3);
        assertThat(buckets.get(2)).containsEntry("productId", null).containsEntry("productCode", null)
                .containsEntry("pipelineSystems", 1).containsEntry("pipelines", 0);
        assertThat(productInventory.body()).doesNotContain("R2_OVERVIEW_FOREIGN");
        var restrictedProducts = get(endpoint + selected, restricted);
        assertThat(JsonPath.<List<Map<String, Object>>>read(restrictedProducts.body(), "$.productCounts"))
                .singleElement().satisfies(bucket -> assertThat(bucket).containsEntry("productCode", "R2_OVERVIEW_Z")
                        .containsEntry("pipelineSystems", 1).containsEntry("pipelines", 3));

        assertMapMatchesOverview(get(MAP_INVENTORY, admin), get(endpoint + company, admin));
        assertMapInventory(get(MAP_INVENTORY, restricted), 3, 4, 1, 2);
        jdbc.update("UPDATE T_10_01_15 SET F_03=?, F_11=? WHERE F_00=?",
                Timestamp.from(Instant.now()), adminId, networkGrant);
        assertCompanyInventory(get(endpoint + company, admin), c.first(), 3, 4, 1, 2, 2, 2);
        for (String selector : List.of("", "?scopeId=invalid", "?scopeId=company%3A0", "?scopeId=company%3A01",
                "?scopeId=company%3A-1", "?scopeId=company%3A9223372036854775808",
                "?scopeId=company%3A" + Long.MAX_VALUE, "?scopeId=company%3A" + c.second(),
                "?scopeId=company%3A" + c.inactive(), "?scopeId=company%3A" + c.expired(),
                "?scopeId=company%3A" + c.division()))
            assertThat(assertInventoryDenied(get(endpoint + selector, admin))).isEqualTo(denied);
        assertInventory(get(endpoint + "?scopeId=pipeline-system%3A" + fixture.sibling(), admin), fixture.sibling(), 1, 1, 1, 1, 0);
        assertInventory(get(endpoint + "?scopeId=pipeline-system%3A" + fixture.empty(), admin), fixture.empty(), 0, 0, 0, 0, 0);
        assertThat(assertInventoryDenied(get(endpoint + "?scopeId=pipeline-system%3A" + fixture.foreign(), admin))).isEqualTo(denied);

        new TransactionTemplate(transactions).executeWithoutResult(tx -> {
            var type = entityManager.getReference(PipelineSystemType.class, fixture.systemType());
            var status = entityManager.getReference(OperationalStatus.class, fixture.operationalStatus());
            for (int i = 0; i < 498; i++) {
                var system = new PipelineSystem("R0742_PAGE_" + i, null, null, "Page system " + i, null, null, null,
                        c.first(), type, status);
                entityManager.persist(system);
                if (i == 497) {
                    entityManager.persist(new PipelineSystemFacility(fixture.station(), system));
                    entityManager.persist(new PipelineSystemFacility(fixture.terminal(), system));
                }
            }
        });
        var companyCounts = get(endpoint + company, admin);
        assertCompanyInventory(companyCounts, c.first(), 501, 4, 1, 2, 2, 2);
        String companyContext = "company:" + c.first();
        var companyBlocks = get(workspace, admin);
        assertThat(workspaceContextIds(companyBlocks)).containsExactly(companyContext);
        assertWorkspaceInventoryBlock(companyBlocks, companyCounts, companyContext);
        assertMapMatchesOverview(get(MAP_INVENTORY, admin), companyCounts);
        assertMapInventory(get(MAP_INVENTORY, admin), 501, 4, 1, 2);

        // Station and terminal designations are independent; markers do not determine station subtype.
        assertConfigured(putConfiguration(typeAssignment(cs), terminalAssignment(transport, true, true, "pump", "1"), curator), 204);
        assertCompanyInventory(get(endpoint + company, admin), c.first(), 501, 4, 1, 2, 2, 3);
        assertInventory(get(endpoint + selected, admin), fixture.selected(), 3, 0, 1, 2, 3);
        assertMapInventory(get(MAP_INVENTORY, admin), 501, 4, 1, 2);
        assertConfigured(putConfiguration(typeAssignment(cs), terminalAssignment(production, false, false, "compressor", "2"), curator), 204);
        assertCompanyInventory(get(endpoint + company, admin), c.first(), 501, 4, 1, 0, 2, 2);
        assertMapInventory(get(MAP_INVENTORY, admin), 501, 4, 1, 0);
        assertConfigured(putConfiguration(typeAssignment(cs), terminalAssignment(transport, true, false, "pump", "3"), curator), 204);
        assertMapInventory(get(MAP_INVENTORY, admin), 501, 4, 1, 2);
        assertThat(workspaceContextIds(get(workspace + "?afterId=" + companyContext, admin))).isEmpty();
        // Temporarily retire the type and category on the disposable fixture; retained flags are not eligible.
        jdbc.update("UPDATE T_30_02_01 SET F_05=FALSE WHERE F_00=?", ps);
        try {
            assertCompanyInventory(get(endpoint + company, admin), c.first(), 501, 4, 0, 2, 2, 2);
            assertMapInventory(get(MAP_INVENTORY, admin), 501, 4, 0, 2);
            assertInventory(get(endpoint + "?scopeId=pipeline-system%3A" + fixture.sibling(), admin), fixture.sibling(), 1, 0, 1, 1, 0);
        } finally {
            jdbc.update("UPDATE T_30_02_01 SET F_05=TRUE WHERE F_00=?", ps);
        }
        jdbc.update("UPDATE T_30_02_14 SET F_05=FALSE WHERE F_01='TRANSPORT'");
        try {
            assertCompanyInventory(get(endpoint + company, admin), c.first(), 501, 4, 0, 0, 2, 2);
            assertMapInventory(get(MAP_INVENTORY, admin), 501, 4, 0, 0);
            assertInventory(get(endpoint + selected, admin), fixture.selected(), 3, 0, 0, 2, 2);
        } finally {
            jdbc.update("UPDATE T_30_02_14 SET F_05=TRUE WHERE F_01='TRANSPORT'");
        }
        jdbc.update("UPDATE T_30_02_14 SET F_05=FALSE WHERE F_01='PRODUCTION'");
        try {
            assertCompanyInventory(get(endpoint + company, admin), c.first(), 501, 4, 1, 2, 0, 0);
            assertInventory(get(endpoint + selected, admin), fixture.selected(), 3, 0, 1, 0, 0);
        } finally {
            jdbc.update("UPDATE T_30_02_14 SET F_05=TRUE WHERE F_01='PRODUCTION'");
        }
        jdbc.update("UPDATE T_30_02_01 SET F_05=FALSE WHERE F_00=?", dt);
        try {
            assertCompanyInventory(get(endpoint + company, admin), c.first(), 501, 4, 1, 2, 0, 0);
            assertInventory(get(endpoint + selected, admin), fixture.selected(), 3, 0, 1, 0, 0);
        } finally {
            jdbc.update("UPDATE T_30_02_01 SET F_05=TRUE WHERE F_00=?", dt);
        }
        assertMapInventory(get(MAP_INVENTORY, admin), 501, 4, 1, 2);
        long unlinked = jdbc.queryForObject("SELECT F_00 FROM T_30_02_04 WHERE F_01='R0742_UNLINKED'", Long.class);
        new TransactionTemplate(transactions).executeWithoutResult(tx -> entityManager.persist(
                new PipelineSystemFacility(unlinked, entityManager.getReference(PipelineSystem.class, fixture.empty()))));
        assertCompanyInventory(get(endpoint + company, admin), c.first(), 501, 4, 1, 2, 2, 2);
        assertInventory(get(endpoint + "?scopeId=pipeline-system%3A" + fixture.empty(), admin), fixture.empty(), 0, 0, 1, 0, 0);
        assertMapInventory(get(MAP_INVENTORY, admin), 501, 4, 1, 2);
        assertThat(jdbc.update("DELETE FROM T_30_01_13 WHERE F_01=? AND F_02=?", unlinked, fixture.empty())).isEqualTo(1);
        assertMapInventory(get(MAP_INVENTORY, admin), 501, 4, 1, 2);
        assertCompanyInventory(get(endpoint + company, admin), c.first(), 501, 4, 1, 2, 2, 2);
        assertInventory(get(endpoint + "?scopeId=pipeline-system%3A" + fixture.empty(), admin), fixture.empty(), 0, 0, 0, 0, 0);
        // An unconfigured literal terminal code with a terminal marker contributes no inlet.
        long literal = jdbc.queryForObject("SELECT F_00 FROM T_30_02_01 WHERE F_01='TERMINAL'", Long.class);
        assertConfigured(putConfiguration(typeAssignment(literal), terminalAssignment(production, false, false, "terminal", "0"), curator), 204);
        new TransactionTemplate(transactions).executeWithoutResult(tx -> {
            var system = entityManager.getReference(PipelineSystem.class, fixture.empty());
            var type = entityManager.createQuery("select p from PipelineType p where p.code='R0742_PIPELINES'", PipelineType.class).getSingleResult();
            var status = entityManager.getReference(OperationalStatus.class, fixture.operationalStatus());
            long departure = jdbc.queryForObject("SELECT F_00 FROM T_30_02_04 WHERE F_01='R0501_LITERAL_TERMINAL'", Long.class);
            inventoryPipeline("R0501_ARRIVAL_ONLY", system, type, status, c.first(),
                    entityManager.getReference(Facility.class, departure),
                    entityManager.getReference(Facility.class, fixture.terminal()), null, null);
        });
        assertInventory(get(endpoint + "?scopeId=pipeline-system%3A" + fixture.empty(), admin), fixture.empty(), 1, 0, 0, 0, 1);
        var openapi = get("/api-docs", admin);
        assertThat(openapi.statusCode()).isEqualTo(200);
        assertThat(openapi.body()).contains("/v1/overview/inventory", "scopeId");
        assertInventoryOpenApi(openapi.body());

        new TransactionTemplate(transactions).executeWithoutResult(tx -> entityManager.persist(
                new PipelineSystemFacility(Long.MAX_VALUE, entityManager.getReference(PipelineSystem.class, fixture.sibling()))));
        var unavailable = get(endpoint + company, admin);
        assertProblem(unavailable, 503, "IDENTITY_UNAVAILABLE");
        assertThat(unavailable.headers().firstValue("Cache-Control")).contains("no-store");
        assertThat(unavailable.body()).doesNotContain("pipelineSystems", "inletTerminals", Long.toString(Long.MAX_VALUE));
        var workspaceUnavailable = get(workspace, admin);
        assertProblem(workspaceUnavailable, 503, "IDENTITY_UNAVAILABLE");
        assertThat(workspaceUnavailable.headers().firstValue("Cache-Control")).contains("no-store");
        assertThat(workspaceUnavailable.body()).doesNotContain("items", "contextId", "pipelineSystems");
        assertMapInventory(get(MAP_INVENTORY, admin), 501, 5, 1, 2);
        // Revocation must deny before the dangling reference can be observed.
        jdbc.update("UPDATE T_10_01_15 SET F_03=?, F_11=? WHERE F_00=?",
                Timestamp.from(Instant.now()), adminId, overviewGrant);
        assertThat(assertInventoryDenied(get(endpoint + company, admin))).isEqualTo(denied);
        assertInventory(get(endpoint + selected, admin), fixture.selected(), 3, 0, 1, 2, 2);
        assertMapInventory(get(MAP_INVENTORY, admin), 501, 5, 1, 2);
        var page = get(workspace + "?afterId=pipeline-system:" + fixture.sibling(), admin);
        assertThat(workspaceContextIds(page)).hasSize(50).allMatch(id -> id.startsWith("pipeline-system:"));
        String cursor = JsonPath.read(page.body(), "$.nextAfterId");
        assertThat(cursor).isEqualTo(workspaceContextIds(page).getLast());
        assertThat(workspaceContextIds(get(workspace + "?afterId=" + cursor, admin))).hasSize(50)
                .doesNotContainAnyElementsOf(workspaceContextIds(page));
    }

    private static List<String> workspaceContextIds(HttpResponse<String> response) {
        assertSharedMapPage(response);
        return JsonPath.read(response.body(), "$.items[*].contextId");
    }

    private static void assertWorkspaceInventoryBlock(HttpResponse<String> response,
            HttpResponse<String> scoped, String id) {
        assertThat(scoped.statusCode()).isEqualTo(200);
        Map<String, Object> expected = JsonPath.read(scoped.body(), "$");
        Map<String, Object> block = JsonPath.read(response.body(), "$.items[0]");
        assertThat(block).containsOnlyKeys("contextId", "label", "asOfDate", "pipelineSystems", "pipelines",
                "stations", "pumpingStations", "compressionStations", "inletTerminals", "outletTerminals", "productCounts").containsEntry("contextId", id);
        assertThat((String) block.get("label")).isNotBlank();
        for (String key : List.of("asOfDate", "pipelineSystems", "pipelines", "stations", "pumpingStations",
                "compressionStations", "inletTerminals", "outletTerminals", "productCounts")) {
            assertThat(block).containsEntry(key, expected.get(key));
        }
    }

    private long grantCompanyInventoryPermission(long userId, long companyId, long roleId) {
        return new TransactionTemplate(transactions).execute(tx -> {
            var user = entityManager.find(User.class, userId);
            var grant = grant(user, entityManager.find(Role.class, roleId), AuthorizationScope.global(companyId),
                    Instant.now().minusSeconds(5), Instant.now().plusSeconds(3600), user);
            entityManager.flush();
            return grant.getId();
        });
    }

    private static void assertCompanyInventory(HttpResponse<String> response, long company, int systems, int pipelines,
            int pumping, int compression, int inlets, int outlets) {
        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.headers().firstValue("Cache-Control")).contains("no-store");
        Map<String, Object> inventory = JsonPath.read(response.body(), "$");
        assertThat(inventory).containsOnlyKeys("scopeId", "asOfDate", "pipelineSystems", "pipelines", "stations",
                "pumpingStations", "compressionStations", "inletTerminals", "outletTerminals", "productCounts")
                .containsEntry("scopeId", "company:" + company)
                .containsEntry("pipelineSystems", systems)
                .containsEntry("pipelines", pipelines)
                .containsEntry("stations", pumping + compression)
                .containsEntry("pumpingStations", pumping).containsEntry("compressionStations", compression)
                .containsEntry("inletTerminals", inlets)
                .containsEntry("outletTerminals", outlets);
        assertProductCountTotals(response, systems, pipelines);
        LocalDate today = LocalDate.now(ZoneOffset.UTC);
        assertThat(LocalDate.parse((String) inventory.get("asOfDate"))).isIn(today.minusDays(1), today);
    }

    private record CompanyInventoryFixture(long selected, long sibling, long empty, long foreign, long station,
            long terminal, long systemType, long operationalStatus, long overviewRole, long networkRole) {}

    @Test
    void countsAuthorizedOverviewInventoryFromOwnerRecords() throws Exception {
        Companies companies = createCompanies();
        long adminId = bootstrap.initialize(companies.first(), "authz-admin", "authz-admin@example.invalid",
                PASSWORD, "synthetic-operator");
        long observerId = createAccount(companies.first());
        var fixture = createInventoryFixture(companies, adminId, observerId);
        String admin = login("authz-admin");
        String observer = login("authz-user");
        String endpoint = "/v1/overview/inventory";
        String selected = "?scopeId=pipeline-system%3A" + fixture.selected();
        assertProblem(get(endpoint + selected, null), 401, "AUTHENTICATION_REQUIRED");

        String deniedDetail = null;
        for (String selector : List.of("", "?scopeId=invalid", "?scopeId=pipeline-system%3A" + Long.MAX_VALUE,
                "?scopeId=pipeline-system%3A" + fixture.foreign(), "?scopeId=pipeline-system%3A" + fixture.retired())) {
            String detail = assertInventoryDenied(get(endpoint + selector, admin));
            if (deniedDetail == null) {
                deniedDetail = detail;
            }
            assertThat(detail).isEqualTo(deniedDetail);
        }
        assertThat(assertInventoryDenied(get(endpoint + selected, observer))).isEqualTo(deniedDetail);

        assertInventory(get(endpoint + selected, admin), fixture.selected(), 3, 0, 1, 2, 2);
        assertInventory(get(endpoint + "?scopeId=pipeline-system%3A" + fixture.empty(), admin),
                fixture.empty(), 0, 0, 0, 0, 0);

        new TransactionTemplate(transactions).executeWithoutResult(tx -> {
            var system = entityManager.getReference(PipelineSystem.class, fixture.selected());
            entityManager.persist(new PipelineSystemFacility(Long.MAX_VALUE, system));
        });
        var unavailable = get(endpoint + selected, admin);
        assertProblem(unavailable, 503, "IDENTITY_UNAVAILABLE");
        assertThat(unavailable.headers().firstValue("Cache-Control")).contains("no-store");
        assertThat(unavailable.body()).doesNotContain("pipelineSystems", "inletTerminals",
                Long.toString(Long.MAX_VALUE));

        jdbc.update("UPDATE T_10_01_15 SET F_03=?, F_11=? WHERE F_00=?",
                Timestamp.from(Instant.now().minusMillis(100)), adminId, fixture.inventoryGrant());
        assertThat(assertInventoryDenied(get(endpoint + selected, admin))).isEqualTo(deniedDetail);
    }

    @Test
    void readsScopedNetworkGraphAndFacilityDetails() throws Exception {
        var companies = createCompanies();
        long adminId = bootstrap.initialize(companies.first(), "authz-admin", "authz-admin@example.invalid",
                PASSWORD, "synthetic-operator");
        long observerId = createAccount(companies.first());
        var fixture = createNetworkFixture(companies, adminId, observerId);
        var graphicalRef = syntheticSymbol(fixture.station());
        String admin = login("authz-admin");
        String observer = login("authz-user");
        String graph = "/v1/network/graph";
        String assets = "/v1/network/assets";
        String selected = networkScope(fixture.selected());
        String foreignScope = networkScope(fixture.foreign());
        String station = assets + "/facility:" + fixture.station();

        assertProblem(get(graph + selected, null), 401, "AUTHENTICATION_REQUIRED");
        assertProblem(get(assets + selected, null), 401, "AUTHENTICATION_REQUIRED");
        assertProblem(get(station + selected, null), 401, "AUTHENTICATION_REQUIRED");
        assertNetworkDenied(get(graph + selected, observer));
        assertNetworkDenied(get(assets + selected, observer));
        assertNetworkDenied(get(station + selected, observer));
        assertNetworkDenied(get(graph + foreignScope, admin));
        assertNetworkDenied(get(assets + foreignScope, admin));
        assertNetworkDenied(get(station + foreignScope, admin));
        assertNetworkDenied(get(graph, admin));
        assertNetworkDenied(get(graph + "?scopeId=invalid", admin));

        var response = get(graph + selected, admin);
        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.headers().firstValue("Cache-Control")).contains("no-store");
        Map<String, Object> result = JsonPath.read(response.body(), "$");
        assertThat(result).containsOnlyKeys("scopeId", "asOfDate", "latestPublishedRevision",
                "source", "nodes", "connections")
                .containsEntry("scopeId", "pipeline-system:" + fixture.selected())
                .containsEntry("source", "CURRENT_RECORDS");
        LocalDate today = LocalDate.now(ZoneOffset.UTC);
        assertThat(LocalDate.parse((String) result.get("asOfDate"))).isIn(today.minusDays(1), today);
        assertNetworkRevision(response, fixture);
        assertThat(JsonPath.<Map<String,Object>>read(response.body(), "$.nodes[0].graphicalSymbolRef")).isEqualTo(graphicalRef);
        assertThat(JsonPath.<Object>read(response.body(), "$.nodes[1].graphicalSymbolRef")).isNull();
        assertThat(JsonPath.<List<String>>read(response.body(), "$.nodes[*].nodeId"))
                .containsExactly(Long.toString(fixture.from()), Long.toString(fixture.to()));
        assertThat(JsonPath.<String>read(response.body(), "$.nodes[0].assetId"))
                .isEqualTo("facility:" + fixture.station());
        assertThat(JsonPath.<Object>read(response.body(), "$.nodes[1].assetId")).isNull();
        assertThat(JsonPath.<List<String>>read(response.body(), "$.connections[*].code"))
                .containsExactly("R06_FORWARD", "R06_RETURN");
        assertThat(JsonPath.<String>read(response.body(), "$.connections[0].fromNodeId"))
                .isEqualTo(Long.toString(fixture.from()));
        assertThat(JsonPath.<String>read(response.body(), "$.connections[0].toNodeId"))
                .isEqualTo(Long.toString(fixture.to()));
        assertThat(JsonPath.<String>read(response.body(), "$.connections[0].flowDirectionCode")).isEqualTo("R06_FLOW");
        assertThat(JsonPath.<String>read(response.body(), "$.connections[0].connectionTypeCode")).isEqualTo("R06_LINK");
        assertThat(response.body()).doesNotContain("R06_FOREIGN", "R06_SEGMENT", "storageKey", "workflowInstanceId");

        var empty = get(graph + networkScope(fixture.empty()), admin);
        assertThat(empty.statusCode()).isEqualTo(200);
        assertThat(JsonPath.<List<Object>>read(empty.body(), "$.nodes")).isEmpty();
        assertThat(JsonPath.<List<Object>>read(empty.body(), "$.connections")).isEmpty();
        assertThat(JsonPath.<Object>read(empty.body(), "$.latestPublishedRevision")).isNull();
        var emptyAssets = get(assets + networkScope(fixture.empty()), admin);
        assertThat(emptyAssets.statusCode()).isEqualTo(200);
        assertThat(JsonPath.<List<Object>>read(emptyAssets.body(), "$.items")).isEmpty();

        String prefixSearch = "&q=%20r06_page_%20";
        var first = get(assets + selected + prefixSearch, admin);
        assertThat(first.statusCode()).isEqualTo(200);
        assertNetworkRevision(first, fixture);
        assertThat(JsonPath.<List<String>>read(first.body(), "$.items[*].assetId"))
                .containsExactlyElementsOf(fixture.pageIds().subList(0, 50).stream()
                        .map(id -> "facility:" + id).toList());
        String cursor = JsonPath.read(first.body(), "$.nextAfterId");
        assertThat(cursor).isEqualTo(Long.toString(fixture.pageIds().get(49)));
        assertDecimal(first.body(), "$.items[0].location.latitudeDeg", "20");
        assertDecimal(first.body(), "$.items[49].location.latitudeDeg", "69");
        var last = get(assets + selected + prefixSearch + "&afterId=" + cursor, admin);
        assertThat(last.statusCode()).isEqualTo(200);
        assertThat(JsonPath.<List<String>>read(last.body(), "$.items[*].assetId"))
                .containsExactly("facility:" + fixture.pageIds().getLast());
        assertThat(JsonPath.<Object>read(last.body(), "$.nextAfterId")).isNull();
        assertDecimal(last.body(), "$.items[0].location.latitudeDeg", "70");
        var literal = get(assets + selected + "&q=%25", admin);
        assertThat(literal.statusCode()).isEqualTo(200);
        assertThat(JsonPath.<List<Object>>read(literal.body(), "$.items")).isEmpty();
        for (String invalid : List.of("&afterId=0", "&afterId=9223372036854775808", "&q=" + "a".repeat(101))) {
            assertProblem(get(assets + selected + invalid, admin), 400, "INVALID_REQUEST");
        }
        assertNetworkDenied(get(assets + foreignScope + "&afterId=invalid", admin));

        var detailResponse = get(station + selected, admin);
        assertThat(detailResponse.statusCode()).isEqualTo(200);
        Map<String, Object> asset = JsonPath.read(detailResponse.body(), "$.asset");
        assertThat(detailResponse.headers().firstValue("Cache-Control")).contains("no-store");
        assertThat(asset).containsEntry("graphicalSymbolRef", graphicalRef);
        assertThat(asset).containsOnlyKeys("assetId", "code", "label", "facilityTypeCode", "location", "graphicalSymbolRef")
                .containsEntry("assetId", "facility:" + fixture.station()).containsEntry("code", "R06_STATION")
                .containsEntry("facilityTypeCode", "STATION");
        assertThat(JsonPath.<Map<String, Object>>read(detailResponse.body(), "$.asset.location"))
                .containsOnlyKeys("latitudeDeg", "longitudeDeg");
        assertDecimal(detailResponse.body(), "$.asset.location.latitudeDeg", "35.125");
        assertDecimal(detailResponse.body(), "$.asset.location.longitudeDeg", "-1.375");
        assertNetworkRevision(detailResponse, fixture);

        var mapPage = get(assets + selected + "&q=R06_MAP_", admin);
        assertThat(mapPage.statusCode()).isEqualTo(200);
        var mapItems = JsonPath.<List<Map<String, Object>>>read(mapPage.body(), "$.items");
        assertThat(mapItems).extracting(item -> item.get("code")).containsExactly(
                "R06_MAP_TERMINAL", "R06_MAP_UNLOCATED", "R06_MAP_DANGLING", "R06_MAP_INVALID");
        assertThat(mapItems.getFirst()).containsEntry("facilityTypeCode", "TERMINAL");
        assertThat(JsonPath.<Map<String, Object>>read(mapPage.body(), "$.items[0].location"))
                .containsOnlyKeys("latitudeDeg", "longitudeDeg");
        assertDecimal(mapPage.body(), "$.items[0].location.latitudeDeg", "35.25");
        assertDecimal(mapPage.body(), "$.items[0].location.longitudeDeg", "-1.5");
        for (var item : mapItems) {
            var detail = get(assets + "/" + item.get("assetId") + selected, admin);
            assertThat(detail.statusCode()).isEqualTo(200);
            assertThat(detail.headers().firstValue("Cache-Control")).contains("no-store");
            assertThat(JsonPath.<Map<String, Object>>read(detail.body(), "$.asset")).isEqualTo(item);
        }
        assertThat(mapItems.subList(1, 4)).allSatisfy(item -> assertThat(item).containsEntry("location", null));
        for (String hidden : List.of("invalid", "facility:" + Long.MAX_VALUE, "facility:" + fixture.foreignFacility(),
                "facility:" + fixture.siblingFacility(), "facility:" + fixture.retiredFacility())) {
            assertNetworkDenied(get(assets + "/" + hidden + selected, admin));
        }

        new TransactionTemplate(transactions).executeWithoutResult(tx -> {
            var system = entityManager.getReference(PipelineSystem.class, fixture.selected());
            var from = entityManager.getReference(TopologyNode.class, fixture.from());
            var to = entityManager.getReference(TopologyNode.class, fixture.to());
            var connectionType = entityManager.getReference(ConnectionType.class, fixture.connectionType());
            var flowDirection = entityManager.getReference(FlowDirection.class, fixture.flowDirection());
            for (int index = 0; index < 498; index++) {
                entityManager.persist(new TopologyConnection("R06_LIMIT_" + index, system, from, to, null,
                        connectionType, flowDirection));
            }
        });
        var tooLarge = get(graph + selected, admin);
        assertProblem(tooLarge, 503, "IDENTITY_UNAVAILABLE");
        assertThat(tooLarge.body()).doesNotContain("nodes", "connections", "R06_");
        var searchAboveGraphLimit = get(assets + selected + "&q=R06_STATION", admin);
        assertThat(searchAboveGraphLimit.statusCode()).isEqualTo(200);
        assertThat(JsonPath.<List<Map<String, Object>>>read(searchAboveGraphLimit.body(), "$.items"))
                .containsExactly(asset);

        jdbc.update("UPDATE T_10_01_15 SET F_03=?, F_11=? WHERE F_00=?",
                Timestamp.from(Instant.now().minusMillis(100)), adminId, fixture.networkGrant());
        assertNetworkDenied(get(graph + selected, admin));
        assertNetworkDenied(get(station + selected, admin));
    }

    @Test
    void readsRecordedCompanyMapWithoutGrantingDetailAccess() throws Exception {
        var companies = createCompanies();
        long adminId = bootstrap.initialize(companies.first(), "authz-admin", "authz-admin@example.invalid",
                PASSWORD, "synthetic-operator");
        long observerId = createAccount(companies.first());
        createAccount(companies.second(), "map-other");
        createAccount(companies.third(), "map-empty");
        createAccount(companies.expired(), "map-expired");
        long serviceId = createAccount(companies.first(), "map-service");
        jdbc.update("UPDATE T_10_01_08 SET F_08=(SELECT F_00 FROM T_10_01_07 WHERE F_01='SERVICE') WHERE F_00=?", serviceId);
        var network = createNetworkFixture(companies, adminId, observerId);
        var routes = createRouteFixture(companies.first(), network);
        var mapFixture = connectCompanyMapFixtures(companies, network, routes);
        var graphicalRef = syntheticSymbol(network.station());
        String observer = login("authz-user");
        String other = login("map-other");
        String empty = login("map-empty");
        String pipelines = "/v1/network/map/pipelines";
        String facilities = "/v1/network/map/facilities";
        String firstGeometry = pipelines + "/" + routes.pipelineIds().getFirst() + "/geometry";
        String focus = "/v1/network/map/focus/";
        String selectedKey = "pipeline:" + routes.pipelineIds().getFirst();
        String selectedFocus = focus + selectedKey;
        String stationKey = "facility:" + network.station();
        String emptyKey = "pipeline:" + routes.pipelineIds().get(1);
        assertFocus(get(focus + stationKey, observer), stationKey, List.of(stationKey));
        assertFocus(get(focus + emptyKey, observer), emptyKey, List.of());
        assertProblem(get(selectedFocus, null), 401, "AUTHENTICATION_REQUIRED");
        assertProblem(get(selectedFocus, "invalid.jwt"), 401, "AUTHENTICATION_REQUIRED");
        assertThat(get(selectedFocus, null).headers().firstValue("WWW-Authenticate")).contains("Bearer");
        assertThat(get(selectedFocus, null).headers().firstValue("Cache-Control")).contains("no-store");
        assertProblem(post(selectedFocus, "{}", observer), 403, "ACCESS_DENIED");

        assertProblem(get(MAP_INVENTORY, null), 401, "AUTHENTICATION_REQUIRED");
        assertProblem(get(MAP_INVENTORY, "invalid.jwt"), 401, "AUTHENTICATION_REQUIRED");
        assertThat(get(MAP_INVENTORY, null).headers().firstValue("WWW-Authenticate")).contains("Bearer");
        // Three base company systems plus the inactive-product and unresolved-product systems remain eligible.
        assertMapInventory(get(MAP_INVENTORY, observer), 5, mapFixture.pipelineIds().size(), 0, 0);
        assertMapInventory(get(MAP_INVENTORY, other), 1, 1, 0, 0);
        assertMapInventory(get(MAP_INVENTORY, empty), 0, 0, 0, 0);
        assertInventoryDenied(get("/v1/workspace/overview/inventory", observer));

        assertProblem(get(pipelines, null), 401, "AUTHENTICATION_REQUIRED");
        assertProblem(get(facilities, null), 401, "AUTHENTICATION_REQUIRED");
        String expired = login("map-expired");
        assertProblem(get(VISUAL_SYMBOLS, null), 401, "AUTHENTICATION_REQUIRED");
        assertProblem(get(VISUAL_SYMBOLS, expired), 403, "ACCESS_DENIED");
        assertProblem(get(VISUAL_SYMBOLS, login("map-service")), 403, "ACCESS_DENIED");
        assertConfigured(get(VISUAL_SYMBOLS, observer), 200);
        assertNetworkDenied(get(pipelines, expired));
        assertNetworkDenied(get(facilities, expired));
        assertNetworkDenied(get(facilities, login("map-service")));
        for (String token : List.of(expired, login("map-service"))) {
            var deniedCounts = get(MAP_INVENTORY, token);
            assertNetworkDenied(deniedCounts);
            assertThat(deniedCounts.body()).doesNotContain("pipelineSystems", "pumpingStations", "compressionStations");
        }
        assertProblem(get(facilities + "?afterId=0", observer), 400, "INVALID_REQUEST");
        assertProblem(get(facilities + "?language=de", observer), 400, "INVALID_REQUEST");
        for (String path : List.of(pipelines, facilities)) {
            assertProblem(get(path + "?afterId=bad", observer), 400, "INVALID_REQUEST");
        }

        var first = get(pipelines + "?scopeId=company:" + companies.second(), observer);
        assertSharedMapPage(first);
        assertThat(JsonPath.<List<String>>read(first.body(), "$.items[*].pipelineId"))
                .containsExactlyElementsOf(mapFixture.pipelineIds().subList(0, 50));
        assertThat(JsonPath.<Map<String, Object>>read(first.body(), "$.items[0]"))
                .containsOnlyKeys("pipelineId", "code", "label", "pipelineTypeCode", "productCode", "operationalStatusCode")
                .containsEntry("code", "R0721_PIPE_0").containsEntry("label", "Route R0721_PIPE_0")
                .containsEntry("pipelineTypeCode", "R06_PIPELINES").containsEntry("productCode", "P102_GAS")
                .containsEntry("operationalStatusCode", "R06_OPERATIONAL");
        assertMapPipelineClassifications(first, mapFixture);
        String cursor = JsonPath.read(first.body(), "$.nextAfterId");
        assertThat(cursor).isEqualTo(mapFixture.pipelineIds().get(49));
        var last = get(pipelines + "?afterId=" + cursor, observer);
        assertSharedMapPage(last);
        assertThat(JsonPath.<List<String>>read(last.body(), "$.items[*].pipelineId"))
                .containsExactlyElementsOf(mapFixture.pipelineIds().subList(50, mapFixture.pipelineIds().size()));
        assertThat(JsonPath.<Object>read(last.body(), "$.nextAfterId")).isNull();
        assertMapPipelineClassifications(last, mapFixture);
        assertThat(JsonPath.<List<String>>read(last.body(), "$.items[*].operationalStatusCode"))
                .contains("P104A_PIPE_STATUS", "P104A_RETIRED_STATUS");
        assertThat(first.body() + last.body()).doesNotContain("P104A_OTHER_STATUS", "P102_FOREIGN", "P102_INACTIVE", "P102_WITHHELD",
                "P101_OTHER", "P101_FOREIGN_SYSTEM", "R0721_RETIRED", "R0721_DECOM", "R06_FOREIGN_PIPE");
        var otherPage = get(pipelines, other);
        assertSharedMapPage(otherPage);
        assertThat(JsonPath.<List<String>>read(otherPage.body(), "$.items[*].pipelineId"))
                .containsExactly(Long.toString(mapFixture.otherPipeline()));
        assertMapPipelineClassifications(otherPage, mapFixture);
        assertThat(JsonPath.<List<String>>read(otherPage.body(), "$.items[*].operationalStatusCode"))
                .containsExactly("P104A_OTHER_STATUS");
        assertThat(JsonPath.<List<String>>read(otherPage.body(), "$.items[*].code")).containsExactly("P101_OTHER");
        var otherFacilities = get(facilities, other);
        assertSharedMapPage(otherFacilities);
        assertThat(JsonPath.<List<String>>read(otherFacilities.body(), "$.items[*].assetId"))
                .containsExactly("facility:" + network.foreignFacility());
        assertMapFacilityClassifications(otherFacilities, mapFixture);
        assertThat(JsonPath.<List<String>>read(otherFacilities.body(), "$.items[*].code")).containsExactly("R06_FOREIGN_STATION");
        assertThat(get(pipelines + "/" + mapFixture.otherPipeline() + "/geometry", other).statusCode()).isEqualTo(200);
        for (String path : List.of(pipelines, facilities)) {
            var emptyPage = get(path, empty);
            assertSharedMapPage(emptyPage);
            assertThat(JsonPath.<List<Object>>read(emptyPage.body(), "$.items")).isEmpty();
            assertThat(JsonPath.<Object>read(emptyPage.body(), "$.nextAfterId")).isNull();
        }

        var geometry = get(firstGeometry, observer);
        assertThat(geometry.statusCode()).isEqualTo(200);
        assertThat(geometry.headers().firstValue("Cache-Control")).contains("no-store");
        assertThat(JsonPath.<Map<String, Object>>read(geometry.body(), "$"))
                .containsOnlyKeys("pipelineId", "horizontalReference", "segments")
                .containsEntry("pipelineId", routes.pipelineIds().getFirst().toString())
                .containsEntry("horizontalReference", null);
        assertThat(JsonPath.<List<Map<String, Object>>>read(geometry.body(), "$.segments"))
                .hasSize(3).allSatisfy(segment -> assertThat(segment).containsOnlyKeys("points"));
        assertThat(JsonPath.<Map<String, Object>>read(geometry.body(), "$.segments[0].points[0]"))
                .containsOnlyKeys("latitudeDeg", "longitudeDeg");
        assertDecimal(geometry.body(), "$.segments[0].points[0].latitudeDeg", "35.1250001");
        assertDecimal(geometry.body(), "$.segments[0].points[1].latitudeDeg", "35.5");
        assertThat(JsonPath.<List<Object>>read(geometry.body(), "$.segments[1].points")).isEmpty();
        String blankGeometry = pipelines + "/" + mapFixture.unmappedPipeline() + "/geometry";
        var noGeometry = get(blankGeometry, observer);
        assertThat(noGeometry.statusCode()).isEqualTo(200);
        assertThat(JsonPath.<List<Object>>read(noGeometry.body(), "$.segments")).isEmpty();
        for (String hidden : List.of("bad", Long.toString(Long.MAX_VALUE),
                Long.toString(routes.retired()), Long.toString(routes.decommissioned()),
                Long.toString(routes.foreignOwned()), Long.toString(mapFixture.otherPipeline()),
                Long.toString(mapFixture.wrongCompanySystemPipeline()))) {
            assertNetworkDenied(get(pipelines + "/" + hidden + "/geometry", observer));
        }
        assertNetworkDenied(get(firstGeometry, other));
        for (String key : List.of("bad", "pipeline:0", "pipeline:01", "pipeline:-1",
                "pipeline:9223372036854775808", "facility:9223372036854775808",
                "pipeline:" + Long.MAX_VALUE, "facility:" + Long.MAX_VALUE,
                "pipeline:" + routes.retired(), "pipeline:" + routes.decommissioned(),
                "pipeline:" + routes.foreignOwned(), "pipeline:" + mapFixture.otherPipeline(),
                "pipeline:" + mapFixture.wrongCompanySystemPipeline(), "facility:" + network.foreignFacility(),
                "facility:" + network.retiredFacility())) {
            assertFocusDenied(get(focus + key, observer));
        }
        for (String token : List.of(other, expired, login("map-service"), empty)) {
            assertFocusDenied(get(selectedFocus, token));
        }
        assertFocus(get(focus + "pipeline:" + mapFixture.otherPipeline(), other),
                "pipeline:" + mapFixture.otherPipeline(), List.of("facility:" + network.foreignFacility()));
        String protectedScope = "?scopeId=company:" + companies.first();
        assertNetworkDenied(get("/v1/network/pipelines/" + routes.pipelineIds().getFirst()
                + "/geometry" + protectedScope, observer));
        assertNetworkDenied(get("/v1/network/assets/facility:" + network.station() + protectedScope, observer));
        String workspaceGeometry = "/v1/workspace/network/pipelines/" + routes.pipelineIds().getFirst() + "/geometry";
        String workspaceAsset = "/v1/workspace/network/assets/facility:" + network.station();
        assertNetworkDenied(get(workspaceGeometry, observer));
        assertNetworkDenied(get(workspaceAsset, observer));
        assertNetworkDenied(get("/v1/workspace/network/pipelines/" + routes.pipelineIds().getFirst()
                + "/schematic", observer));
        assertNetworkDenied(get(workspaceAsset + "/composition", observer));
        assertThat(workspaceContextIds(get("/v1/workspace/network/contexts", observer))).isEmpty();
        String authorized = login("authz-admin");
        assertWorkspaceRead(get(workspaceGeometry, authorized));
        assertWorkspaceRead(get(workspaceAsset, authorized));
        var scopedGeometry = get("/v1/network/pipelines/" + routes.pipelineIds().getFirst()
                + "/geometry" + networkScope(network.selected()), authorized);
        assertThat(scopedGeometry.statusCode()).isEqualTo(200);
        assertThat(JsonPath.<Map<String, Object>>read(scopedGeometry.body(), "$")).doesNotContainKey("segmentDetails");
        assertNetworkDenied(get("/v1/network/pipelines/" + routes.pipelineIds().getFirst()
                + "/geometry" + protectedScope, authorized));

        var firstFacilities = get(facilities + "?scopeId=company:" + companies.second(), observer);
        assertSharedMapPage(firstFacilities);
        assertThat(JsonPath.<List<String>>read(firstFacilities.body(), "$.items[*].assetId"))
                .containsExactlyElementsOf(mapFixture.facilityIds().subList(0, 50));
        var markers = JsonPath.<List<Map<String, Object>>>read(firstFacilities.body(), "$.items");
        assertThat(markers).hasSize(50).allSatisfy(marker -> assertThat(marker)
                .containsOnlyKeys("assetId", "code", "label", "location", "facilityTypeCode", "productCodes",
                        "facilityTypeLabel", "facilityCategory", "station", "terminal", "markerKind", "graphicalSymbolRef"));
        assertMapFacilityClassifications(firstFacilities, mapFixture);
        assertThat(markers.getFirst()).containsEntry("graphicalSymbolRef", graphicalRef);
        assertThat(markers.getFirst()).containsEntry("assetId", "facility:" + network.station())
                .containsEntry("productCodes", List.of("P102_CONDENSATE", "P102_OIL"));
        assertThat(JsonPath.<Map<String, Object>>read(firstFacilities.body(), "$.items[0].location"))
                .containsOnlyKeys("latitudeDeg", "longitudeDeg");
        for (String code : List.of("R06_MAP_UNLOCATED", "R06_MAP_DANGLING", "R06_MAP_INVALID")) {
            var unlocated = markers.stream().filter(item -> code.equals(item.get("code"))).findFirst().orElseThrow();
            assertThat(unlocated).containsEntry("label", code).containsEntry("location", null);
        }
        assertThat(markers.stream().filter(item -> "R06_MAP_TERMINAL".equals(item.get("code")))
                .findFirst().orElseThrow()).containsEntry("productCodes", List.of("P102_WITHHELD"));
        String facilityCursor = JsonPath.read(firstFacilities.body(), "$.nextAfterId");
        assertThat(facilityCursor).isEqualTo(mapFixture.facilityIds().get(49).substring("facility:".length()));
        var lastFacilities = get(facilities + "?afterId=" + facilityCursor, observer);
        assertSharedMapPage(lastFacilities);
        assertThat(JsonPath.<List<String>>read(lastFacilities.body(), "$.items[*].assetId"))
                .containsExactlyElementsOf(mapFixture.facilityIds().subList(50, mapFixture.facilityIds().size()));
        assertThat(JsonPath.<Object>read(lastFacilities.body(), "$.nextAfterId")).isNull();
        assertMapFacilityClassifications(lastFacilities, mapFixture);
        assertThat(firstFacilities.body() + lastFacilities.body()).doesNotContain(
                "R06_FOREIGN_STATION", "R06_RETIRED_STATION", "P102_FOREIGN", "P102_INACTIVE");
        assertCompanyMapTraversal(facilities, observer, mapFixture.facilityIds());
        String unlocatedKey = (String) markers.stream().filter(item -> "R06_MAP_UNLOCATED".equals(item.get("code")))
                .findFirst().orElseThrow().get("assetId");
        String initialSiblingKey = "facility:" + network.siblingFacility();
        assertFocus(get(selectedFocus, observer), selectedKey, orderedFocusIds(List.of(stationKey, unlocatedKey, initialSiblingKey)));
        assertFocus(get(focus + "pipeline:" + routes.sibling(), observer), "pipeline:" + routes.sibling(), List.of());
        // Commit explicit endpoint changes after the existing map/geometry assertions.
        new TransactionTemplate(transactions).executeWithoutResult(tx -> {
            var pipeline = entityManager.find(Pipeline.class, routes.pipelineIds().getFirst());
            pipeline.changeEndpoints(network.station(), network.pageIds().get(0));
            entityManager.find(PipelineSegment.class, routes.firstSegment()).changeEndpoints(network.pageIds().get(1), network.station());
            entityManager.find(PipelineSegment.class, routes.secondSegment()).changeEndpoints(network.foreignFacility(), network.retiredFacility());
            entityManager.find(PipelineSegment.class, routes.thirdSegment()).changeEndpoints(null, Long.MAX_VALUE);
            var retired = entityManager.createQuery("select s from PipelineSegment s where s.code='R0721_RETIRED_SEG'",
                    PipelineSegment.class).getSingleResult();
            var decommissioned = entityManager.createQuery("select s from PipelineSegment s where s.code='R0721_DECOM_SEG'",
                    PipelineSegment.class).getSingleResult();
            retired.changeEndpoints(network.pageIds().get(2), network.pageIds().get(3));
            decommissioned.changeEndpoints(network.pageIds().get(4), network.pageIds().get(5));
            var retiredNode = new TopologyNode("FOCUS_RETIRED_NODE", "Retained edge", network.pageIds().get(6));
            entityManager.persist(retiredNode);
            entityManager.persist(new TopologyConnection("FOCUS_RETIRED_EDGE", pipeline.getPipelineSystem(),
                    entityManager.find(TopologyNode.class, network.from()), retiredNode, retired,
                    entityManager.find(ConnectionType.class, network.connectionType()),
                    entityManager.find(FlowDirection.class, network.flowDirection())));
        });
        var expectedFocus = orderedFocusIds(List.of(stationKey, unlocatedKey, initialSiblingKey,
                "facility:" + network.pageIds().get(0), "facility:" + network.pageIds().get(1)));
        assertFocus(get(selectedFocus + "?scopeId=company:" + companies.second() + "&companyId=" + companies.second(),
                observer), selectedKey, expectedFocus);
        assertFocus(get(focus + unlocatedKey, observer), unlocatedKey, List.of(unlocatedKey));

        // A previously empty company has no network records. Seed only Assets and eligible owner records.
        var independent = new TransactionTemplate(transactions).execute(tx -> {
            LocalDate today = LocalDate.now(ZoneOffset.UTC);
            var root = entityManager.find(OrganizationUnit.class, companies.third());
            var divisionType = entityManager.find(OrganizationUnit.class, companies.division()).getOrganizationUnitType();
            var child = new OrganizationUnit("P101_CHILD", null, null, "Eligible descendant", divisionType,
                    root, today.minusDays(2), null, root.getOrganizationUnitStatus());
            var expiredChild = new OrganizationUnit("P101_EXPIRED_CHILD", null, null, "Expired descendant", divisionType,
                    root, today.minusDays(2), today, root.getOrganizationUnitStatus());
            entityManager.persist(child);
            entityManager.persist(expiredChild);
            var category = new FacilityCategory("TRANSPORT", "نقل", "Transport", "Transport");
            var type = new FacilityType("CS", "ضغط", "Compression autonome", "Standalone compression", true);
            entityManager.persist(category);
            type.classify(category, true, "compressor");
            entityManager.persist(type);
            var status = entityManager.find(Facility.class, network.station()).getAssetStatus();
            var expected = new ArrayList<String>();
            var located = networkFacility("P101_STANDALONE_0", type, status, child.getId(),
                    networkLocation("Standalone station", 34.5, 2.25));
            expected.add("facility:" + located.getId());
            expected.add("facility:" + inventoryFacility("P101_STANDALONE_1", type, status, companies.third(),
                    today.plusDays(2), null).getId());
            expected.add("facility:" + inventoryFacility("P101_STANDALONE_2", type, status, companies.third(),
                    null, today.plusDays(2)).getId());
            for (int index = 3; index < 49; index++) {
                expected.add("facility:" + inventoryFacility("P101_STANDALONE_" + index, type, status,
                        companies.third(), null, null).getId());
            }
            inventoryFacility("P101_RETIRED_PAST", type, status, companies.third(), null, today.minusDays(1));
            inventoryFacility("P101_RETIRED_TODAY", type, status, companies.third(), null, today);
            inventoryFacility("P101_DECOM_PAST", type, status, companies.third(), today.minusDays(1), null);
            inventoryFacility("P101_DECOM_TODAY", type, status, companies.third(), today, null);
            inventoryFacility("P101_EXPIRED_OWNER", type, status, expiredChild.getId(), null, null);
            expected.add("facility:" + inventoryFacility("P101_STANDALONE_49", type, status,
                    companies.third(), null, null).getId());
            inventoryFacility("P101_TRAILING_RETIRED", type, status, companies.third(), null, today);
            return expected;
        });
        assertThat(independent).hasSize(50);
        assertMapInventory(get(MAP_INVENTORY, empty), 0, 0, 0, 50);
        assertThat(JsonPath.<List<Object>>read(get(pipelines, empty).body(), "$.items")).isEmpty();
        assertCompanyMapTraversal(facilities, empty, independent);
        var standalone = get(facilities + "?language=fr", empty);
        assertSharedMapPage(standalone);
        assertThat(JsonPath.<Map<String, Object>>read(standalone.body(), "$.items[0]"))
                .containsEntry("assetId", independent.getFirst()).containsEntry("station", true)
                .containsEntry("markerKind", "compressor").containsEntry("facilityTypeCode", "CS")
                .containsEntry("facilityTypeLabel", "Compression autonome")
                .containsEntry("facilityCategory", Map.of("code", "TRANSPORT", "label", "Transport"));
        assertDecimal(standalone.body(), "$.items[0].location.latitudeDeg", "34.5");
        assertDecimal(standalone.body(), "$.items[0].location.longitudeDeg", "2.25");
        assertThat(JsonPath.<Object>read(standalone.body(), "$.items[1].location")).isNull();
        assertFocus(get(focus + independent.get(1), empty), independent.get(1), List.of(independent.get(1)));
        assertFocusDenied(get(focus + independent.get(1), observer));
        for (String code : List.of("P101_RETIRED_PAST", "P101_RETIRED_TODAY", "P101_DECOM_PAST",
                "P101_DECOM_TODAY", "P101_EXPIRED_OWNER")) {
            long hiddenId = jdbc.queryForObject("SELECT F_00 FROM T_30_02_04 WHERE F_01=?", Long.class, code);
            assertFocusDenied(get(focus + "facility:" + hiddenId, empty));
        }
        assertThat(JsonPath.<String>read(get(facilities + "?language=ar", empty).body(), "$.items[0].facilityTypeLabel"))
                .isEqualTo("ضغط");
        assertThat(JsonPath.<String>read(get(facilities, empty).body(), "$.items[0].facilityTypeLabel"))
                .isEqualTo("Standalone compression");
        assertNetworkDenied(get("/v1/workspace/network/assets/" + independent.getFirst(), empty));
        assertNetworkDenied(get("/v1/workspace/network/assets/" + independent.getFirst() + "/composition", empty));
        assertCompanyMapTraversal(facilities, observer, mapFixture.facilityIds());
        assertCompanyMapTraversal(facilities, other, List.of("facility:" + network.foreignFacility()));

        independent.addAll(addStandaloneMapFacilities(companies.third(), independent.getFirst(), 50, 51));
        assertCompanyMapTraversal(facilities, empty, independent);
        assertMapInventory(get(MAP_INVENTORY, empty), 0, 0, 0, 51);
        independent.addAll(addStandaloneMapFacilities(companies.third(), independent.getFirst(), 51, 1001));
        assertThat(independent).hasSize(1001);
        assertCompanyMapTraversal(facilities, empty, independent);
        assertMapInventory(get(MAP_INVENTORY, empty), 0, 0, 0, 1001);
        assertMapInventory(get(MAP_INVENTORY + "?afterId=50&language=fr&scopeId=company:" + companies.first(), empty),
                0, 0, 0, 1001);
        assertThat(JsonPath.<List<Object>>read(get(pipelines, empty).body(), "$.items")).isEmpty();

        new TransactionTemplate(transactions).executeWithoutResult(tx -> {
            var pipeline = entityManager.getReference(Pipeline.class, routes.pipelineIds().getLast());
            for (int i = 0; i <= 500; i++) routeSegment("P101_LIMIT_" + i, pipeline, 0, 1, null, null);
        });
        assertSharedMapOverflow(get(pipelines + "/" + routes.pipelineIds().getLast() + "/geometry", observer));
        assertSharedMapOverflow(get("/v1/workspace/network/pipelines/" + routes.pipelineIds().getLast() + "/geometry", authorized));
        jdbc.update("""
                insert into T_30_01_09 (F_01, F_02, F_03, F_06)
                with recursive numbers(n) as (
                    select 0 union all select n + 1 from numbers where n < 99
                )
                select 4 + a.n * 100 + b.n, 35, -1, ?
                from numbers a cross join numbers b
                """, routes.firstSegment());
        assertSharedMapOverflow(get(firstGeometry, observer));
        assertFocus(get(selectedFocus, observer), selectedKey, expectedFocus);
        String overflowKey = "pipeline:" + routes.pipelineIds().getLast();
        assertFocus(get(focus + overflowKey, observer), overflowKey, List.of());
        assertSharedMapOverflow(get(workspaceGeometry, authorized));
        assertMapInventory(get(MAP_INVENTORY, observer), 5, mapFixture.pipelineIds().size(), 0, 0);
        // Simulate a failed count query in this disposable MySQL fixture; restore before any other read.
        jdbc.execute("RENAME TABLE T_30_02_04 TO AUTHZ_TEST_MAP_FACILITY");
        try {
            var failedCounts = get(MAP_INVENTORY, observer);
            assertProblem(failedCounts, 503, "IDENTITY_UNAVAILABLE");
            assertThat(failedCounts.headers().firstValue("Cache-Control")).contains("no-store");
            assertThat(failedCounts.body()).doesNotContain("pipelineSystems", "pumpingStations", "compressionStations");
            for (String path : List.of(selectedFocus, focus + stationKey)) {
                var failedFocus = get(path, observer);
                assertProblem(failedFocus, 503, "IDENTITY_UNAVAILABLE");
                assertThat(failedFocus.headers().firstValue("Cache-Control")).contains("no-store");
                assertThat(failedFocus.body()).doesNotContain("assetId", "facilityIds");
            }
        } finally {
            jdbc.execute("RENAME TABLE AUTHZ_TEST_MAP_FACILITY TO T_30_02_04");
        }
        assertMapInventory(get(MAP_INVENTORY, empty), 0, 0, 0, 1001);
        assertFocus(get(selectedFocus, observer), selectedKey, expectedFocus);
        assertFocus(get(focus + stationKey, observer), stationKey, List.of(stationKey));

        // Beyond the Assets batch size and route segment limit, focus must return all recorded eligible IDs.
        // Move one unreferenced standalone fixture to an exact integer above JavaScript's safe integer range.
        long largeId = 9007199254740993L;
        long oldId = Long.parseLong(independent.getLast().substring("facility:".length()));
        assertThat(jdbc.update("UPDATE T_30_02_04 SET F_00=? WHERE F_00=?", largeId, oldId)).isEqualTo(1);
        independent.set(independent.size() - 1, "facility:" + largeId);
        assertFocus(get(focus + "facility:" + largeId, empty), "facility:" + largeId, List.of("facility:" + largeId));
        long bulkPipeline = new TransactionTemplate(transactions).execute(tx -> {
            var sample = entityManager.find(Pipeline.class, routes.pipelineIds().getFirst());
            var system = new PipelineSystem("FOCUS_BULK_SYSTEM", null, null, "Bulk focus", null, null, null,
                    companies.third(), sample.getPipelineSystem().getPipelineSystemType(), sample.getOperationalStatus());
            entityManager.persist(system);
            int segmentCount = (independent.size() + 1) / 2;
            var pipeline = routePipeline("FOCUS_BULK", system, companies.third(), sample, null, null,
                    BigDecimal.valueOf(segmentCount));
            long expiredId = jdbc.queryForObject("SELECT F_00 FROM T_30_02_04 WHERE F_01='P101_EXPIRED_OWNER'", Long.class);
            for (int i = 0; i < independent.size(); i += 2) {
                long departure = Long.parseLong(independent.get(i).substring("facility:".length()));
                long arrival = i + 1 < independent.size()
                        ? Long.parseLong(independent.get(i + 1).substring("facility:".length())) : expiredId;
                int startKm = i / 2;
                routeSegment("FOCUS_BULK_" + i, pipeline, startKm, startKm + 1, null, null)
                        .changeEndpoints(departure, arrival);
            }
            return pipeline.getId();
        });
        String bulkKey = "pipeline:" + bulkPipeline;
        assertFocus(get(focus + bulkKey, empty), bulkKey, orderedFocusIds(independent));
        assertSharedMapOverflow(get(pipelines + "/" + bulkPipeline + "/geometry", empty));
        assertFocusDenied(get(focus + bulkKey, observer));

        jdbc.update("UPDATE T_10_01_15 SET F_03=?, F_11=? WHERE F_00=?",
                Timestamp.from(Instant.now()), adminId, network.networkGrant());
        assertNetworkDenied(get(workspaceGeometry, authorized));
        assertNetworkDenied(get(workspaceAsset, authorized));
        assertNetworkDenied(get("/v1/workspace/network/pipelines/" + routes.pipelineIds().getFirst() + "/schematic", authorized));
        assertSharedMapPage(get(pipelines, observer));
        assertFocus(get(selectedFocus, authorized), selectedKey, expectedFocus);

        var openApi = get("/api-docs", login("authz-admin"));
        assertThat(openApi.statusCode()).isEqualTo(200);
        assertWorkspaceOpenApi(openApi.body());
        assertInventoryOpenApi(openApi.body());
        String focusPath = "$.paths['/v1/network/map/focus/{assetId}']";
        assertThat(JsonPath.<Map<String, Object>>read(openApi.body(), focusPath)).containsOnlyKeys("get");
        var focusParameters = JsonPath.<List<Map<String, Object>>>read(openApi.body(), focusPath + ".get.parameters");
        assertThat(focusParameters).hasSize(1);
        assertThat(focusParameters.getFirst()).containsEntry("name", "assetId").containsEntry("in", "path")
                .containsEntry("required", true);
        assertThat(JsonPath.<List<String>>read(openApi.body(), focusPath + ".get.responses['200'].content.*.schema['$ref']"))
                .contains("#/components/schemas/SharedMapFocus");
        String focusSchema = "$.components.schemas.SharedMapFocus";
        assertThat(JsonPath.<Map<String, Object>>read(openApi.body(), focusSchema + ".properties"))
                .containsOnlyKeys("assetId", "facilityIds");
        assertThat(JsonPath.<List<String>>read(openApi.body(), focusSchema + ".required"))
                .containsExactlyInAnyOrder("assetId", "facilityIds");
        assertThat(JsonPath.<String>read(openApi.body(), focusSchema + ".properties.assetId.type")).isEqualTo("string");
        assertThat(JsonPath.<String>read(openApi.body(), focusSchema + ".properties.facilityIds.type")).isEqualTo("array");
        assertThat(JsonPath.<String>read(openApi.body(), focusSchema + ".properties.facilityIds.items.type")).isEqualTo("string");
        assertProblem(post("/v1/workspace/network/contexts", "{}", authorized), 403, "ACCESS_DENIED");
        assertProblem(get("/v1/workspace/network/unsupported", authorized), 403, "ACCESS_DENIED");
        assertThat(JsonPath.<Map<String, Object>>read(openApi.body(), "$.paths")).containsKeys(
                pipelines, facilities, pipelines + "/{pipelineId}/geometry");
        assertThat(JsonPath.<Map<String, Object>>read(openApi.body(), "$.components.schemas"))
                .containsKeys("SharedMapPipelinePage", "SharedMapFacilityPage", "SharedMapGeometry");
        assertThat(JsonPath.<Map<String, Object>>read(openApi.body(), "$.components.schemas.SharedMapPipeline.properties"))
                .containsOnlyKeys("pipelineId", "code", "label", "pipelineTypeCode", "productCode", "operationalStatusCode");
        assertThat(JsonPath.<Map<String, Object>>read(openApi.body(), "$.components.schemas.SharedMapFacility.properties"))
                .containsOnlyKeys("assetId", "code", "label", "location", "facilityTypeCode", "productCodes",
                        "facilityTypeLabel", "facilityCategory", "station", "terminal", "markerKind", "graphicalSymbolRef");
        for (String itemSchema : List.of("SharedMapPipeline", "SharedMapFacility")) {
            String schemaPath = "$.components.schemas." + itemSchema;
            assertThat(JsonPath.<String>read(openApi.body(), schemaPath + ".properties.code.type")).isEqualTo("string");
            assertThat(JsonPath.<List<String>>read(openApi.body(), schemaPath + ".required")).contains("code");
        }
        String pipelineSchema = "$.components.schemas.SharedMapPipeline";
        assertThat(JsonPath.<List<String>>read(openApi.body(), pipelineSchema + ".required"))
                .contains("operationalStatusCode");
        assertThat(JsonPath.<Map<String, Object>>read(openApi.body(), pipelineSchema + ".properties.operationalStatusCode"))
                .containsEntry("type", "string").doesNotContainKey("enum");
        assertThat(JsonPath.<Map<String, Object>>read(openApi.body(), "$.components.schemas.SharedMapGeometry.properties"))
                .containsOnlyKeys("pipelineId", "horizontalReference", "segments");
        assertThat(post("/v1/auth/logout", "", observer).statusCode()).isEqualTo(204);
        assertProblem(get(pipelines, observer), 401, "AUTHENTICATION_REQUIRED");
        assertProblem(get(MAP_INVENTORY, observer), 401, "AUTHENTICATION_REQUIRED");
        assertProblem(get(selectedFocus, observer), 401, "AUTHENTICATION_REQUIRED");
    }

    private static List<String> orderedFocusIds(List<String> ids) {
        return ids.stream().distinct().sorted(java.util.Comparator.comparingLong(
                id -> Long.parseLong(id.substring("facility:".length())))).toList();
    }

    private static void assertFocus(HttpResponse<String> response, String assetId, List<String> facilityIds) {
        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.headers().firstValue("Cache-Control")).contains("no-store");
        assertThat(JsonPath.<Map<String, Object>>read(response.body(), "$"))
                .containsOnlyKeys("assetId", "facilityIds").containsEntry("assetId", assetId);
        assertThat(JsonPath.<List<String>>read(response.body(), "$.facilityIds"))
                .containsExactlyElementsOf(facilityIds);
    }

    private static void assertFocusDenied(HttpResponse<String> response) {
        assertNetworkDenied(response);
        assertThat(response.body()).doesNotContain("facilityIds");
    }

    private static final String MAP_INVENTORY = "/v1/network/map/inventory";
    private static final List<String> INVENTORY_KPIS = List.of("pipelineSystems", "pipelines", "stations",
            "pumpingStations", "compressionStations");

    private static void assertMapInventory(HttpResponse<String> response, int systems, int pipelines,
            int pumping, int compression) {
        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.headers().firstValue("Cache-Control")).contains("no-store");
        Map<String, Object> result = JsonPath.read(response.body(), "$");
        assertThat(result).containsOnlyKeys("asOfDate", "pipelineSystems", "pipelines", "stations",
                "pumpingStations", "compressionStations")
                .containsEntry("pipelineSystems", systems).containsEntry("pipelines", pipelines)
                .containsEntry("stations", pumping + compression)
                .containsEntry("pumpingStations", pumping).containsEntry("compressionStations", compression);
        LocalDate today = LocalDate.now(ZoneOffset.UTC);
        assertThat(LocalDate.parse((String) result.get("asOfDate"))).isIn(today.minusDays(1), today);
    }

    private static void assertMapMatchesOverview(HttpResponse<String> map, HttpResponse<String> overview) {
        assertThat(overview.statusCode()).isEqualTo(200);
        Map<String, Object> expected = JsonPath.read(overview.body(), "$");
        assertMapInventory(map, ((Number) expected.get("pipelineSystems")).intValue(),
                ((Number) expected.get("pipelines")).intValue(),
                ((Number) expected.get("pumpingStations")).intValue(),
                ((Number) expected.get("compressionStations")).intValue());
        Map<String, Object> actual = JsonPath.read(map.body(), "$");
        assertThat(actual).containsEntry("asOfDate", expected.get("asOfDate"));
        for (String key : INVENTORY_KPIS) assertThat(actual).containsEntry(key, expected.get(key));
    }

    private static void assertInventoryOpenApi(String document) {
        for (var entry : Map.of(MAP_INVENTORY, "SharedMapInventory", "/v1/overview/inventory", "OverviewInventoryResponse",
                "/v1/workspace/overview/inventory", "WorkspaceInventoryPage").entrySet()) {
            String path = "$.paths['" + entry.getKey() + "']";
            var methods = JsonPath.<Map<String, Object>>read(document, path);
            assertThat(methods).containsOnlyKeys("get");
            if (entry.getKey().equals(MAP_INVENTORY)) {
                var operation = JsonPath.<Map<String, Object>>read(document, path + ".get");
                if (operation.containsKey("parameters")) assertThat((List<?>) operation.get("parameters")).isEmpty();
            }
            assertThat(JsonPath.<List<String>>read(document, path + ".get.responses['200'].content.*.schema['$ref']"))
                    .contains("#/components/schemas/" + entry.getValue());
        }
        String pageRef = JsonPath.read(document, "$.components.schemas.WorkspaceInventoryPage.properties.items.items['$ref']");
        assertThat(pageRef).isEqualTo("#/components/schemas/WorkspaceInventoryBlock");
        for (String schema : List.of("SharedMapInventory", "OverviewInventoryResponse", "WorkspaceInventoryBlock")) {
            String root = "$.components.schemas." + schema;
            assertThat(JsonPath.<List<String>>read(document, root + ".required")).containsAll(INVENTORY_KPIS).contains("asOfDate");
            var properties = JsonPath.<Map<String, Map<String, Object>>>read(document, root + ".properties");
            assertThat(properties.get("asOfDate")).containsEntry("format", "date");
            if (schema.equals("SharedMapInventory")) {
                assertThat(properties).containsOnlyKeys("asOfDate", "pipelineSystems", "pipelines", "stations",
                        "pumpingStations", "compressionStations");
            }
            if (!schema.equals("SharedMapInventory")) {
                assertThat(JsonPath.<List<String>>read(document, root + ".required")).contains("productCounts");
                assertThat(properties.get("productCounts")).containsKey("items");
            }
            for (String key : INVENTORY_KPIS) {
                var field = properties.get(key);
                assertThat(field.get("type")).isIn("integer", List.of("integer"));
                assertThat(field).containsEntry("format", "int64");
                assertThat(((Number) field.get("minimum")).longValue()).isZero();
            }
        }
    }

    private static void assertWorkspaceOpenApi(String document) {
        var schemas = Map.of("/v1/workspace/network/contexts", "WorkspaceContextPage",
                "/v1/workspace/overview/inventory", "WorkspaceInventoryPage",
                "/v1/workspace/network/pipelines/{pipelineId}/geometry", "WorkspaceRouteGeometry",
                "/v1/workspace/network/assets/{assetId}", "WorkspaceAssetDetail",
                "/v1/workspace/network/pipelines/{pipelineId}/schematic", "Schematic",
                "/v1/workspace/network/pipelines/{pipelineId}/placements", "WorkspacePlacements",
                "/v1/workspace/network/assets/{assetId}/composition", "WorkspaceComposition",
                "/v1/workspace/network/pipelines/{pipelineId}/alarms", "AssetAlarmPage",
                "/v1/workspace/network/assets/{assetId}/alarms", "AssetAlarmPage");
        var paths = JsonPath.<Map<String, Object>>read(document, "$.paths");
        assertThat(paths.keySet().stream().filter(path -> path.startsWith("/v1/workspace/")).toList())
                .containsExactlyInAnyOrderElementsOf(schemas.keySet());
        for (var entry : schemas.entrySet()) {
            String path = "$.paths['" + entry.getKey() + "']";
            assertThat(JsonPath.<Map<String, Object>>read(document, path)).containsOnlyKeys("get");
            assertThat(JsonPath.<List<String>>read(document, path + ".get.parameters[*].name"))
                    .containsExactlyInAnyOrderElementsOf(switch (entry.getValue()) {
                        case "WorkspaceRouteGeometry" -> List.of("pipelineId", "language");
                        case "WorkspaceAssetDetail" -> List.of("assetId", "language");
                        case "Schematic", "WorkspacePlacements" -> List.of("pipelineId");
                        case "WorkspaceComposition" -> List.of("assetId", "language", "afterFacilityId", "afterInstallationId");
                        case "AssetAlarmPage" -> List.of(entry.getKey().contains("{pipelineId}") ? "pipelineId" : "assetId",
                                "language", "afterId");
                        default -> List.of("afterId");
                    });
            assertThat(JsonPath.<List<String>>read(document, path + ".get.responses['200'].content.*.schema['$ref']"))
                    .contains("#/components/schemas/" + entry.getValue());
        }
        for (var entry : Map.of("WorkspaceContext", "contextId", "WorkspaceInventoryBlock", "contextId",
                "CompanyAsset", "assetId", "CompanyPipelineItem", "pipelineId", "SystemContext", "scopeId").entrySet()) {
            String schema = "$.components.schemas." + entry.getKey();
            assertThat(JsonPath.<List<String>>read(document, schema + ".required")).contains(entry.getValue());
            assertThat(JsonPath.<String>read(document, schema + ".properties." + entry.getValue() + ".type")).isEqualTo("string");
        }
        for (String page : List.of("WorkspaceContextPage", "WorkspaceInventoryPage")) {
            assertThat(JsonPath.<Map<String, Object>>read(document, "$.components.schemas." + page + ".properties"))
                    .containsOnlyKeys("items", "nextAfterId");
        }
        String root = "$.components.schemas.";
        assertThat(JsonPath.<List<String>>read(document, root + "WorkspaceRouteGeometry.required")).contains("segmentDetails");
        assertThat(JsonPath.<String>read(document, root + "WorkspaceRouteGeometry.properties.segmentDetails.type")).isEqualTo("array");
        assertThat(JsonPath.<String>read(document, root + "WorkspaceRouteGeometry.properties.segmentDetails.items['$ref']"))
                .isEqualTo("#/components/schemas/WorkspaceSegmentDetail");
        assertThat(JsonPath.<List<String>>read(document, root + "WorkspaceSegmentDetail.required")).containsExactlyInAnyOrder(
                "segmentId", "lengthKm", "startChainageKm", "endChainageKm", "outsideDiameterMm", "wallThicknessMm",
                "roughnessMm", "operationalStatus", "terrainType", "installationDate", "commissioningDate",
                "departureFacility", "arrivalFacility");
        for (String field : List.of("segmentId", "lengthKm", "startChainageKm", "endChainageKm", "outsideDiameterMm", "wallThicknessMm")) {
            assertThat(JsonPath.<String>read(document, root + "WorkspaceSegmentDetail.properties." + field + ".type")).isEqualTo("string");
        }
        for (String field : List.of("roughnessMm", "terrainType", "installationDate", "commissioningDate", "departureFacility", "arrivalFacility")) {
            assertNullableSchema(JsonPath.read(document, root + "WorkspaceSegmentDetail.properties." + field));
        }
        // Keep the accepted management DTO and its schema identity distinct from workspace reads.
        assertThat(JsonPath.<Map<String, Object>>read(document, root + "SegmentDetail.properties"))
                .containsKeys("systemId", "pipelineId", "version", "startPointKm", "endPointKm")
                .doesNotContainKeys("startChainageKm", "endChainageKm");
        assertThat(JsonPath.<String>read(document, root + "SegmentPage.properties.items.items['$ref']"))
                .isEqualTo("#/components/schemas/SegmentDetail");
        var roughnessSchema = JsonPath.<Map<String, Object>>read(document, root + "WorkspaceSegmentDetail.properties.roughnessMm");
        assertThat(hasSchemaType(roughnessSchema, "string")).isTrue();
        assertThat(JsonPath.<List<String>>read(document, root + "SegmentFacilityReference.required"))
                .containsExactlyInAnyOrder("assetId", "code", "label", "graphicalSymbolRef", "localityLabel");
        assertNullableSchema(JsonPath.read(document, root + "SegmentFacilityReference.properties.graphicalSymbolRef"));
        var localitySchema = JsonPath.<Map<String, Object>>read(document, root + "SegmentFacilityReference.properties.localityLabel");
        assertNullableSchema(localitySchema);
        assertThat(hasSchemaType(localitySchema, "string")).isTrue();
        for (String endpoint : List.of("departureFacility", "arrivalFacility")) {
            var endpointSchema = JsonPath.<Map<String, Object>>read(document, root + "WorkspaceSegmentDetail.properties." + endpoint);
            assertThat(schemaReferences(endpointSchema)).containsExactly("#/components/schemas/SegmentFacilityReference");
        }
        var informationSchema = JsonPath.<Map<String, Object>>read(document, root + "WorkspaceRouteGeometry.properties.information");
        assertThat(schemaReferences(informationSchema)).containsExactly("#/components/schemas/PipelineInformation");
        assertThat(JsonPath.<List<String>>read(document, root + "PipelineInformation.required"))
                .contains("decommissioningDate", "retirementDate");
        for (String date : List.of("decommissioningDate", "retirementDate")) {
            var dateSchema = JsonPath.<Map<String, Object>>read(document, root + "PipelineInformation.properties." + date);
            assertNullableSchema(dateSchema);
            assertThat(hasSchemaType(dateSchema, "string")).isTrue();
            assertThat(dateSchema.get("format")).isEqualTo("date");
        }
        assertThat(JsonPath.<List<String>>read(document, root + "SchematicConnection.required")).contains("segmentId");
        var attribution = JsonPath.<Map<String, Object>>read(document, root + "SchematicConnection.properties.segmentId");
        assertThat(hasSchemaType(attribution, "string")).isTrue();
        assertNullableSchema(attribution);
        assertThat(JsonPath.<List<String>>read(document, root + "SchematicFacility.required")).contains("markerKind");
        assertThat(JsonPath.<String>read(document, root + "SchematicFacility.properties.markerKind.type")).isEqualTo("string");
        assertThat(JsonPath.<List<String>>read(document, root + "SchematicFacility.properties.markerKind.enum"))
                .containsExactlyInAnyOrder("compressor", "pump", "station", "terminal", "other");
        String schematic = "$.paths['/v1/network/schematic'].get";
        assertThat(JsonPath.<List<String>>read(document, schematic + ".parameters[*].name"))
                .containsExactlyInAnyOrder("scopeId", "pipelineId");
        assertThat(JsonPath.<List<String>>read(document, schematic + ".responses['200'].content.*.schema['$ref']"))
                .contains("#/components/schemas/Schematic");
        // Legacy wildcard-response routes need not publish an explicit schema.
        // Their exact HTTP response keys are checked independently.
        var components = JsonPath.<Map<String, Object>>read(document, "$.components.schemas");
        for (String legacy : List.of("RouteGeometry", "CompanyRouteGeometry", "SharedMapGeometry")) {
            if (components.containsKey(legacy)) {
                assertThat(JsonPath.<Map<String, Object>>read(document, root + legacy + ".properties"))
                        .doesNotContainKey("segmentDetails");
            }
        }
        if (components.containsKey("Connection")) {
            assertThat(JsonPath.<Map<String, Object>>read(document, root + "Connection.properties")).doesNotContainKey("segmentId");
        }
    }

    private static java.util.Set<String> schemaReferences(Map<?, ?> schema) {
        var references = new java.util.HashSet<String>();
        if (schema.get("$ref") instanceof String ref) references.add(ref);
        for (String union : List.of("allOf", "anyOf", "oneOf")) {
            if (schema.get(union) instanceof List<?> alternatives) {
                for (Object alternative : alternatives) {
                    if (alternative instanceof Map<?, ?> member) references.addAll(schemaReferences(member));
                }
            }
        }
        return references;
    }

    private static void assertNullableSchema(Map<String, Object> schema) {
        // Accept either OpenAPI 3.0 nullable or the equivalent OpenAPI 3.1 union.
        assertThat(Boolean.TRUE.equals(schema.get("nullable")) || hasSchemaType(schema, "null"))
                .as("explicit nullable schema: %s", schema).isTrue();
    }

    private static boolean hasSchemaType(Map<String, Object> schema, String type) {
        if (type.equals(schema.get("type")) || (schema.get("type") instanceof List<?> types && types.contains(type))) {
            return true;
        }
        for (String union : List.of("anyOf", "oneOf")) {
            if (schema.get(union) instanceof List<?> alternatives
                    && alternatives.stream().anyMatch(item -> item instanceof Map<?, ?> option && type.equals(option.get("type")))) {
                return true;
            }
        }
        return false;
    }

    private CompanyMapFixture connectCompanyMapFixtures(Companies companies, NetworkFixture network, RouteFixture routes) {
        return new TransactionTemplate(transactions).execute(tx -> {
            var selected = entityManager.find(PipelineSystem.class, network.selected());
            var foreign = entityManager.find(PipelineSystem.class, network.foreign());
            var siblingPipeline = entityManager.find(Pipeline.class, routes.sibling());
            var sibling = siblingPipeline.getPipelineSystem();
            var type = siblingPipeline.getPipelineType();
            var status = siblingPipeline.getOperationalStatus();
            var station = entityManager.find(Facility.class, network.station());
            var foreignStation = entityManager.find(Facility.class, network.foreignFacility());
            var retiredStation = entityManager.find(Facility.class, network.retiredFacility());
            var unlocated = companyMapNode("R06_MAP_UNLOCATED");
            var terminal = companyMapNode("R06_MAP_TERMINAL");
            var wrongSystem = companyMapNode("R06_MAP_DANGLING");
            var segmentless = companyMapNode("R06_MAP_INVALID");
            var originOnly = new TopologyNode("P101_ORIGIN", "Attributed origin", network.siblingFacility());
            entityManager.persist(originOnly);
            var stationNode = entityManager.find(TopologyNode.class, network.from());
            var segment = entityManager.find(PipelineSegment.class, routes.firstSegment());
            var connectionType = entityManager.find(ConnectionType.class, network.connectionType());
            var direction = entityManager.find(FlowDirection.class, network.flowDirection());
            var siblingSegment = routeSegment("P101_SIBLING_SEG", siblingPipeline, 0, 1, null, null);
            var retiredSegment = routeSegment("P101_RETIRED_SEG",
                    entityManager.find(Pipeline.class, routes.retired()), 0, 1, null, null);
            var inconsistent = new TopologyConnection("P101_WRONG_SYSTEM", sibling, wrongSystem, stationNode,
                    siblingSegment, connectionType, direction);
            for (var edge : List.of(
                    new TopologyConnection("P101_DUPLICATE", selected, stationNode, unlocated, segment, connectionType, direction),
                    new TopologyConnection("P101_ATTRIBUTED", selected, originOnly, unlocated, segment, connectionType, direction),
                    new TopologyConnection("P101_SEGMENTLESS", selected, stationNode, segmentless, null, connectionType, direction),
                    new TopologyConnection("P101_RETIRED_EDGE", selected, stationNode, terminal, retiredSegment,
                            connectionType, direction), inconsistent)) {
                entityManager.persist(edge);
            }
            entityManager.flush();
            // Exercise a persisted system mismatch that the constructor prevents.
            entityManager.createNativeQuery("UPDATE T_30_01_11 SET F_02=:system WHERE F_00=:id")
                    .setParameter("system", selected.getId()).setParameter("id", inconsistent.getId()).executeUpdate();

            var pipelineStatus = new OperationalStatus("P104A_PIPE_STATUS", null, null, "Synthetic pipeline status", true);
            var retiredStatus = new OperationalStatus("P104A_RETIRED_STATUS", null, null, "Synthetic retired status", true);
            var otherStatus = new OperationalStatus("P104A_OTHER_STATUS", null, null, "Synthetic other-company status", true);
            for (var catalogRow : List.of(pipelineStatus, retiredStatus, otherStatus)) {
                entityManager.persist(catalogRow);
            }
            long other = inventoryPipeline("P101_OTHER", foreign, type, otherStatus, companies.second(),
                    foreignStation, foreignStation, null, null).getId();
            long wrongCompanySystem = inventoryPipeline("P101_FOREIGN_SYSTEM", foreign, type, status, companies.first(),
                    station, station, null, null).getId();
            var pipelineIds = new ArrayList<>(routes.pipelineIds());
            pipelineIds.add(routes.sibling());
            pipelineIds.add(inventoryPipeline("P101_RESTRICTED_ENDPOINTS", selected, type, pipelineStatus, companies.first(),
                    foreignStation, retiredStation, null, null).getId());
            long unmappedPipeline = 0;
            // Two separate references per pipeline exercise both departure and arrival queries.
            for (int i = 0; i < network.pageIds().size(); i += 2) {
                var departure = entityManager.find(Facility.class, network.pageIds().get(i));
                var arrival = i + 1 < network.pageIds().size()
                        ? entityManager.find(Facility.class, network.pageIds().get(i + 1)) : station;
                unmappedPipeline = inventoryPipeline("P101_ENDPOINTS_" + i, selected, type, pipelineStatus, companies.first(),
                        departure, arrival, null, null).getId();
                pipelineIds.add(unmappedPipeline);
            }
            var facilityIds = new ArrayList<>(network.pageIds());
            // Include all current company facilities independently of recorded topology relationships.
            facilityIds.addAll(List.of(station.getId(), terminal.getFacilityId(), unlocated.getFacilityId(),
                    wrongSystem.getFacilityId(), segmentless.getFacilityId(), originOnly.getFacilityId()));
            // Classifications are recorded independently of network membership.
            var gas = mapProduct("P102_GAS", true);
            var oil = mapProduct("P102_OIL", true);
            var condensate = mapProduct("P102_CONDENSATE", true);
            var foreignProduct = mapProduct("P102_FOREIGN", true);
            var withheld = mapProduct("P102_WITHHELD", true);
            var inactive = mapProduct("P102_INACTIVE", false);
            entityManager.flush();
            for (var assignment : Map.of(selected.getId(), gas, sibling.getId(), oil,
                    foreign.getId(), foreignProduct).entrySet()) {
                entityManager.createNativeQuery("UPDATE T_30_01_06 SET F_07=:product WHERE F_00=:system")
                        .setParameter("product", assignment.getValue().getId())
                        .setParameter("system", assignment.getKey()).executeUpdate();
            }
            var alternateType = new PipelineType("P102_ALTERNATE", null, null, "Alternate pipeline", true);
            entityManager.persist(alternateType);
            var inactiveSystem = new PipelineSystem("P102_INACTIVE_SYSTEM", null, null, "Inactive product system",
                    null, null, inactive.getId(), companies.first(), selected.getPipelineSystemType(), status);
            var unresolvedSystem = new PipelineSystem("P102_UNRESOLVED_SYSTEM", null, null, "Unresolved product system",
                    null, null, Long.MAX_VALUE, companies.first(), selected.getPipelineSystemType(), status);
            entityManager.persist(inactiveSystem);
            entityManager.persist(unresolvedSystem);
            var missingSystem = entityManager.find(PipelineSystem.class, network.empty());
            var terminalType = entityManager.find(Facility.class, terminal.getFacilityId()).getFacilityType();
            var classifiedTerminal = networkFacility("P102_CONNECTED_TERMINAL", terminalType, station.getAssetStatus(),
                    companies.first(), null);
            facilityIds.add(classifiedTerminal.getId());
            for (var system : List.of(missingSystem, inactiveSystem, unresolvedSystem)) {
                pipelineIds.add(inventoryPipeline("P102_PIPE_" + system.getId(), system, alternateType, retiredStatus,
                        companies.first(), station, classifiedTerminal, null, null).getId());
            }

            retiredStatus.retire();
            entityManager.persist(new FacilityProduct(oil.getId(), station));
            // More than one owner-query window and Reference ID batch, with a visible code after the boundary.
            for (int index = 0; index < 250; index++) {
                entityManager.persist(new FacilityProduct(mapProduct("P102_INACTIVE_" + index, false).getId(), station));
            }
            entityManager.persist(new FacilityProduct(condensate.getId(), station));
            entityManager.persist(new FacilityProduct(inactive.getId(), classifiedTerminal));
            entityManager.persist(new FacilityProduct(Long.MAX_VALUE, classifiedTerminal));
            entityManager.persist(new FacilityProduct(gas.getId(),
                    entityManager.find(Facility.class, network.pageIds().getLast())));
            entityManager.persist(new FacilityProduct(foreignProduct.getId(), foreignStation));
            entityManager.persist(new FacilityProduct(withheld.getId(),
                    entityManager.find(Facility.class, terminal.getFacilityId())));
            entityManager.persist(new FacilityProduct(withheld.getId(), retiredStation));
            entityManager.flush();

            var expectedPipelines = new HashMap<String, MapPipelineClassification>();
            for (long id : pipelineIds) {
                var pipeline = entityManager.find(Pipeline.class, id);
                String productCode = routes.sibling() == id ? "P102_OIL"
                        : pipeline.getPipelineSystem().getId().equals(selected.getId()) ? "P102_GAS" : null;
                expectedPipelines.put(Long.toString(id), new MapPipelineClassification(pipeline.getCode(), pipeline.getName(),
                        pipeline.getPipelineType().getCode(), productCode, pipeline.getOperationalStatus().getCode()));
            }
            var foreignPipeline = entityManager.find(Pipeline.class, other);
            expectedPipelines.put(Long.toString(other), new MapPipelineClassification(foreignPipeline.getCode(), foreignPipeline.getName(),
                    foreignPipeline.getPipelineType().getCode(), "P102_FOREIGN", foreignPipeline.getOperationalStatus().getCode()));
            var expectedFacilities = new HashMap<String, MapFacilityClassification>();
            for (long id : facilityIds) {
                var facility = entityManager.find(Facility.class, id);
                List<String> codes = id == network.station() ? List.of("P102_CONDENSATE", "P102_OIL")
                        : id == network.pageIds().getLast() ? List.of("P102_GAS")
                        : id == terminal.getFacilityId() ? List.of("P102_WITHHELD") : List.of();
                expectedFacilities.put("facility:" + id, new MapFacilityClassification(facility.getCode(), facility.getName(),
                        facility.getFacilityType().getCode(), codes));
            }
            expectedFacilities.put("facility:" + network.foreignFacility(), new MapFacilityClassification(
                    foreignStation.getCode(), foreignStation.getName(), foreignStation.getFacilityType().getCode(), List.of("P102_FOREIGN")));
            return new CompanyMapFixture(pipelineIds.stream().sorted().map(String::valueOf).toList(),
                    facilityIds.stream().sorted().map(id -> "facility:" + id).toList(),
                    other, wrongCompanySystem, unmappedPipeline,
                    Map.copyOf(expectedPipelines), Map.copyOf(expectedFacilities));
        });
    }

    private TopologyNode companyMapNode(String facilityCode) {
        long facility = entityManager.createQuery("select f.id from Facility f where f.code=:code", Long.class)
                .setParameter("code", facilityCode).getSingleResult();
        var node = new TopologyNode("P101_" + facilityCode, facilityCode, facility);
        entityManager.persist(node);
        return node;
    }

    private Product mapProduct(String code, boolean active) {
        var product = new Product(code, null, null, code, null, null, null, null, null, active, null, null);
        entityManager.persist(product);
        return product;
    }

    private static final String MAP_CATEGORIES = "/v1/platform/facility-classification/categories";
    private static final String MAP_TYPES = "/v1/platform/facility-classification/types";
    private static final String SYMBOLS = "/v1/platform/facility-classification/symbols";
    private static final String VISUAL_SYMBOLS = "/v1/graphical-symbols";
    private static final List<String> SYMBOL_PERMISSIONS = List.of("platform-graphical-symbol.read",
            "platform-graphical-symbol.configure", "platform-facility-type.create");
    private static final String SYMBOL_SVG = "<svg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 64 64'><path d='M0 0L64 64' stroke='black'/></svg>";

    private static String symbolBody(String code) {
        return "{\"code\":\"" + code + "\",\"nameEn\":\"Symbol\",\"svgContent\":\"" + SYMBOL_SVG + "\"}";
    }
    private static String symbolAmend(String version) {
        return "{\"nameEn\":\"Updated symbol\",\"svgContent\":\"" + SYMBOL_SVG.replace("L64 64", "L32 32")
                + "\",\"expectedVersion\":\"" + version + "\"}";
    }
    private static String symbolAssignment(String id, String version) {
        return "{\"symbolId\":" + jsonString(id) + ",\"expectedVersion\":\"" + version + "\"}";
    }
    private static String typeCreate(String code, String id) {
        return "{\"code\":\"" + code + "\",\"nameEn\":\"Synthetic type\",\"symbolId\":" + jsonString(id) + "}";
    }
    private String createSymbol(String token, String code) throws Exception {
        var result = post(SYMBOLS, symbolBody(code), token);
        assertConfigured(result, 201);
        return JsonPath.read(result.body(), "$.symbolId");
    }
    // Disposable test precondition, not a production first-grant mechanism.
    // Role definitions are created through authorized HTTP; only the initial
    // durable holder is supplied by a synthetic fixture, as in partyCandidate.
    private void prepareSyntheticSymbolDelegator(String token, long administratorId) throws Exception {
        long roleId = createMapPlatformRole(token, "SYNTHETIC_SYMBOL_DELEGATOR", SYMBOL_PERMISSIONS);
        new TransactionTemplate(transactions).executeWithoutResult(tx -> {
            var holder = entityManager.find(User.class, administratorId);
            var bootstrapActor = entityManager.createQuery("select u from User u where u.username = :username", User.class)
                    .setParameter("username", "hyflo-bootstrap").getSingleResult();
            entityManager.persist(new dz.sh.hyflo.modules.foundation.identity.domain.model.PlatformRoleGrant(
                    holder, entityManager.find(Role.class, roleId), Instant.now().minusSeconds(5), null,
                    "Synthetic pre-existing symbol authority", java.util.UUID.randomUUID().toString(), bootstrapActor));
        });
    }

    private Map<String, String> syntheticSymbol(long facilityId) {
        return new TransactionTemplate(transactions).execute(tx -> {
            var type = entityManager.find(Facility.class, facilityId).getFacilityType();
            if (type.getGraphicalSymbol() == null) {
                var symbol = new GraphicalSymbol("TEST_SYMBOL_" + facilityId, null, null, "Synthetic",
                        SvgSymbolValidator.canonicalize(SYMBOL_SVG));
                entityManager.persist(symbol);
                type.assignGraphicalSymbol(symbol);
            }
            var symbol = type.getGraphicalSymbol();
            return Map.of("symbolId", symbol.getId().toString(), "version", Long.toString(symbol.getVersion()));
        });
    }

    private static final String ADMIN_PLACES = "/v1/platform/map-places";
    private static final String SHARED_PLACES = "/v1/network/map/places";
    private static final String SHARED_FACILITIES = "/v1/network/map/facilities";
    private static final List<String> MAP_CURATOR_PERMISSIONS = List.of("platform-facility-classification.read",
            "platform-facility-classification.configure", "platform-map-place.read", "platform-map-place.configure");

    @Test
    void configuresFacilityClassificationAndReadsConnectedMapFacilities() throws Exception {
        var fixture = mapCuratorFixture();
        createAccount(fixture.companies().second(), "foreign-map");
        var network = createNetworkFixture(fixture.companies(), fixture.administrator(), fixture.curator(), true);
        var routes = createRouteFixture(fixture.companies().first(), network);
        var map = connectCompanyMapFixtures(fixture.companies(), network, routes);
        var production = createCategory(fixture.token(), " production ", "Production publique", "Production");
        var transport = createCategory(fixture.token(), "TRANSPORT", "Transport public", "Transport");
        var transformation = createCategory(fixture.token(), "TRANSFORMATION", null, "Transformation");
        assertProblem(post(MAP_CATEGORIES, categoryBody("TRANSPORT", null, "Duplicate"), fixture.token()),
                409, "CONFIGURATION_CONFLICT");
        assertThat(JsonPath.<List<String>>read(get(MAP_CATEGORIES, fixture.token()).body(), "$.items[*].code"))
                .containsExactly("PRODUCTION", "TRANSPORT", "TRANSFORMATION");

        var ids = map.facilityIds().subList(0, 7);
        var kinds = List.of("compressor", "pump", "station", "terminal", "other", "other", "other");
        var typeIds = new TransactionTemplate(transactions).execute(tx -> {
            var result = new ArrayList<Long>();
            for (int i = 0; i < ids.size(); i++) {
                var type = new FacilityType("D_MAP_" + i, null, i == 0 ? "Compression" : null, "Map type " + i, true);
                entityManager.persist(type);
                result.add(type.getId());
            }
            return result;
        });
        for (int i = 0; i < ids.size(); i++) {
            jdbc.update("UPDATE T_30_02_04 SET F_12=? WHERE F_00=?", typeIds.get(i), Long.parseLong(ids.get(i).substring(9)));
        }
        for (int i = 0; i < 6; i++) {
            String selected = i == 4 ? production : i == 5 ? transformation : transport;
            assertConfigured(putConfiguration(typeAssignment(typeIds.get(i)), terminalAssignment(selected, i < 3, i == 0 || i == 4, kinds.get(i), "0"),
                    fixture.token()), 204);
        }
        assertProblem(putConfiguration(typeAssignment(typeIds.get(6)), assignment(production, true, "compressor", "0"),
                fixture.token()), 400, "INVALID_REQUEST");
        assertProblem(putConfiguration(typeAssignment(typeIds.get(6)), "{\"station\":false,\"expectedVersion\":\"0\"}",
                fixture.token()), 400, "INVALID_REQUEST");

        var first = get(SHARED_FACILITIES + "?language=fr", fixture.token());
        assertSharedMapPage(first);
        var markers = JsonPath.<List<Map<String, Object>>>read(first.body(), "$.items");
        assertThat(markers).hasSize(50);
        for (int i = 0; i < ids.size(); i++) {
            var item = markers.get(i);
            assertThat(item).containsEntry("assetId", ids.get(i)).containsEntry("station", i < 3)
                    .containsEntry("terminal", i == 0 || i == 4).containsEntry("markerKind", kinds.get(i));
            if (i < 6) {
                String code = i == 4 ? "PRODUCTION" : i == 5 ? "TRANSFORMATION" : "TRANSPORT";
                String label = i == 4 ? "Production publique" : i == 5 ? "Transformation" : "Transport public";
                assertThat(item).containsEntry("facilityCategory", Map.of("code", code, "label", label));
            } else {
                assertThat(item).containsEntry("facilityCategory", null);
            }
        }
        assertThat(markers.getFirst()).containsEntry("facilityTypeLabel", "Compression")
                .containsEntry("productCodes", List.of("P102_CONDENSATE", "P102_OIL"));
        assertThat(first.body()).contains("R06_MAP_TERMINAL", "R06_MAP_DANGLING", "R06_MAP_INVALID")
                .doesNotContain("R06_FOREIGN_STATION", "R06_RETIRED_STATION");
        String next = JsonPath.read(first.body(), "$.nextAfterId");
        assertThat(JsonPath.<List<String>>read(get(SHARED_FACILITIES + "?afterId=" + next, fixture.token()).body(), "$.items[*].assetId"))
                .containsExactlyElementsOf(map.facilityIds().subList(50, map.facilityIds().size()));
        assertThat(JsonPath.<List<String>>read(get(SHARED_FACILITIES, login("foreign-map")).body(), "$.items[*].assetId"))
                .containsExactly("facility:" + network.foreignFacility());
        assertNetworkDenied(get("/v1/workspace/network/assets/" + ids.getFirst(), fixture.token()));

        assertProblem(putConfiguration(typeAssignment(typeIds.get(6)), terminalAssignment(null, false, true, null, "0"),
                fixture.token()), 400, "INVALID_REQUEST");
        assertProblem(putConfiguration(typeAssignment(typeIds.get(6)), terminalAssignment(null, true, false, null, "0"),
                fixture.token()), 400, "INVALID_REQUEST");
        assertProblem(putConfiguration(typeAssignment(typeIds.get(6)), terminalAssignment(null, false, false, "terminal", "0"),
                fixture.token()), 400, "INVALID_REQUEST");
        jdbc.update("UPDATE T_30_02_14 SET F_05=FALSE WHERE F_01='PRODUCTION'");
        try {
            assertProblem(putConfiguration(typeAssignment(typeIds.get(6)), terminalAssignment(production, false, true, null, "0"),
                    fixture.token()), 400, "INVALID_REQUEST");
            var inactiveCategory = get(SHARED_FACILITIES, fixture.token());
            assertSharedMapPage(inactiveCategory);
            assertThat(JsonPath.<Map<String, Object>>read(inactiveCategory.body(), "$.items[4]"))
                    .containsEntry("facilityCategory", null).containsEntry("terminal", false);
        } finally {
            jdbc.update("UPDATE T_30_02_14 SET F_05=TRUE WHERE F_01='PRODUCTION'");
        }
        assertThat(JsonPath.<List<Map<String, Object>>>read(get(MAP_TYPES, fixture.token()).body(), "$.items"))
                .anySatisfy(row -> assertThat(row).containsEntry("typeId", Long.toString(typeIds.get(0)))
                        .containsEntry("station", true).containsEntry("terminal", true));
        assertThat(jdbc.queryForList("""
                SELECT CONCAT(d.F_01, '=', d.F_03) FROM T_20_02_01 e JOIN T_20_02_02 d ON d.F_05=e.F_00
                WHERE e.F_06=? AND e.F_10=? AND d.F_01='terminal'
                """, String.class, typeIds.get(4), fixture.curator())).contains("terminal=true");
        assertConfigured(putConfiguration(typeAssignment(typeIds.get(4)), assignment(transport, false, "other", "1"),
                fixture.token()), 204);
        assertThat(jdbc.queryForObject("SELECT F_09+0 FROM T_30_02_01 WHERE F_00=?", Integer.class, typeIds.get(4))).isEqualTo(1);
        assertConfigured(putConfiguration(typeAssignment(typeIds.get(0)), terminalAssignment(transport, true, null, "pump", "1"), fixture.token()), 204);
        assertThat(jdbc.queryForObject("SELECT F_09+0 FROM T_30_02_01 WHERE F_00=?", Integer.class, typeIds.get(0))).isEqualTo(1);
        assertConfigured(putConfiguration(typeAssignment(typeIds.get(0)), terminalAssignment(transport, true, false, "pump", "2"), fixture.token()), 204);
        assertThat(jdbc.queryForObject("SELECT F_09+0 FROM T_30_02_01 WHERE F_00=?", Integer.class, typeIds.get(0))).isZero();
        assertConfigured(putConfiguration(typeAssignment(typeIds.get(4)), assignment(null, false, null, "2"), fixture.token()), 204);
        assertThat(jdbc.queryForObject("SELECT F_09+0 FROM T_30_02_01 WHERE F_00=?", Integer.class, typeIds.get(4))).isZero();
        jdbc.update("UPDATE T_30_02_01 SET F_05=FALSE WHERE F_00=?", typeIds.get(3));
        var updated = JsonPath.<List<Map<String, Object>>>read(get(SHARED_FACILITIES + "?language=ar", fixture.token()).body(), "$.items");
        assertThat(updated.getFirst()).containsEntry("terminal", false).containsEntry("station", true);
        assertThat(updated.get(3)).containsEntry("facilityCategory", null).containsEntry("facilityTypeLabel", "Map type 3")
                .containsEntry("terminal", false);
        assertThat(updated.get(4)).containsEntry("facilityCategory", null).containsEntry("markerKind", "other")
                .containsEntry("terminal", false);
        assertThat(updated.get(6)).containsEntry("terminal", false);
        assertProblem(get(SHARED_FACILITIES + "?language=de", fixture.token()), 400, "INVALID_REQUEST");
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM T_20_02_01 WHERE F_02='facility-type.unclassify' AND F_10=?",
                Long.class, fixture.curator())).isEqualTo(1L);

        var api = get("/api-docs", fixture.token());
        assertThat(JsonPath.<Map<String, Object>>read(api.body(), "$.paths")).containsKeys(MAP_CATEGORIES, MAP_TYPES,
                MAP_TYPES + "/{typeId}/assignment", SHARED_FACILITIES);
        String assignmentRef = JsonPath.read(api.body(), "$.paths['" + MAP_TYPES
                + "/{typeId}/assignment'].put.requestBody.content['application/json'].schema['$ref']");
        assertThat(assignmentRef).isEqualTo("#/components/schemas/FacilityClassificationAssignment");
        String assignmentSchema = "$.components.schemas['" + assignmentRef.substring(assignmentRef.lastIndexOf('/') + 1) + "']";
        assertThat(JsonPath.<Map<String, Object>>read(api.body(), "$.components.schemas.Assignment.properties"))
                .containsKeys("employeeId", "unitId", "positionId").doesNotContainKey("terminal");
        assertThat(JsonPath.<Map<String, Object>>read(api.body(), assignmentSchema + ".properties"))
                .containsKeys("categoryId", "station", "markerKind", "expectedVersion", "terminal")
                .doesNotContainKey("employeeId");
        var terminalProperty = JsonPath.<Map<String, Object>>read(api.body(), assignmentSchema + ".properties.terminal");
        assertThat(terminalProperty.get("type")).isIn("boolean", List.of("boolean", "null"), List.of("null", "boolean"));
        assertThat(Boolean.TRUE.equals(terminalProperty.get("nullable"))
                || (terminalProperty.get("type") instanceof List<?> types && types.contains("null"))).isTrue();
        assertThat(JsonPath.<List<String>>read(api.body(), assignmentSchema + ".required"))
                .contains("categoryId", "station", "markerKind", "expectedVersion").doesNotContain("terminal");
        var typePageSchema = JsonPath.<Map<String, Object>>read(api.body(), "$.components.schemas.TypePage.properties.items");
        @SuppressWarnings("unchecked")
        String typeRef = ((Map<String, String>) typePageSchema.get("items")).get("$ref");
        String typeSchema = "$.components.schemas['" + typeRef.substring(typeRef.lastIndexOf('/') + 1) + "']";
        var responseTerminal = JsonPath.<Map<String, Object>>read(api.body(), typeSchema + ".properties.terminal");
        assertThat(responseTerminal.get("type")).isIn("boolean", List.of("boolean"));
        assertThat(JsonPath.<List<String>>read(api.body(), "$.paths['" + SHARED_FACILITIES
                + "'].get.responses['200'].content.*.schema['$ref']"))
                .contains("#/components/schemas/SharedMapFacilityPage");
        assertThat(JsonPath.<String>read(api.body(), "$.components.schemas.SharedMapFacilityPage.properties.items.items['$ref']"))
                .isEqualTo("#/components/schemas/SharedMapFacility");
        var mapTerminal = JsonPath.<Map<String, Object>>read(api.body(), "$.components.schemas.SharedMapFacility.properties.terminal");
        assertThat(mapTerminal.get("type")).isIn("boolean", List.of("boolean"));
        assertThat(Boolean.TRUE.equals(mapTerminal.get("nullable")) || hasSchemaType(mapTerminal, "null")).isFalse();
        assertThat(JsonPath.<List<String>>read(api.body(), "$.components.schemas.SharedMapFacility.required"))
                .contains("facilityTypeLabel", "facilityCategory", "station", "terminal", "markerKind", "graphicalSymbolRef");
        assertProblem(get(SYMBOLS, fixture.token()), 403, "ACCESS_DENIED");
        String bootstrapAdmin = login("map-bootstrap");
        long symbolRole = createMapPlatformRole(bootstrapAdmin, "SYMBOL_CURATOR", SYMBOL_PERMISSIONS);
        assertProblem(post(platformGrants(fixture.curator()), appointmentBody(symbolRole), bootstrapAdmin), 403, "ACCESS_DENIED");
        prepareSyntheticSymbolDelegator(bootstrapAdmin, fixture.administrator());
        assertConfigured(post(platformGrants(fixture.curator()), appointmentBody(symbolRole), bootstrapAdmin), 201);
        String token = fixture.token();
        assertProblem(post(SYMBOLS, symbolBody("UNSAFE").replace("<path", "<script"), token), 400, "INVALID_REQUEST");
        String symbolId = createSymbol(token, "TEST_PUMP");
        assertProblem(post(SYMBOLS, symbolBody("test_pump"), token), 409, "CONFIGURATION_CONFLICT");
        String typePath = MAP_TYPES + "/" + typeIds.getFirst() + "/symbol";
        String typeVersion = jdbc.queryForObject("SELECT A_01 FROM T_30_02_01 WHERE F_00=?", Long.class, typeIds.getFirst()).toString();
        var set = putConfiguration(typePath, symbolAssignment(symbolId, typeVersion), token);
        assertConfigured(set, 200);
        assertThat(JsonPath.<Map<String,Object>>read(set.body(), "$.graphicalSymbolRef"))
                .containsEntry("symbolId", symbolId).containsEntry("version", "0");
        assertThat(JsonPath.<String>read(set.body(), "$.markerKind")).isEqualTo("pump");
        String newVersion = JsonPath.read(set.body(), "$.version");
        assertProblem(putConfiguration(typePath, symbolAssignment(symbolId, newVersion), token), 409, "CONFIGURATION_CONFLICT");
        assertProblem(putConfiguration(typePath, symbolAssignment(null, typeVersion), token), 409, "CONFIGURATION_CONFLICT");
        var reused = post(MAP_TYPES, typeCreate("SYMBOL_REUSE", symbolId), token);
        assertConfigured(reused, 201);
        assertThat(JsonPath.<Object>read(reused.body(), "$.categoryId")).isNull();
        assertThat(JsonPath.<Boolean>read(reused.body(), "$.station")).isFalse();
        assertThat(JsonPath.<Boolean>read(reused.body(), "$.terminal")).isFalse();
        String reusedId = JsonPath.read(reused.body(), "$.typeId");
        var noSymbol = post(MAP_TYPES, typeCreate("SYMBOL_NONE", null), token);
        assertConfigured(noSymbol, 201);
        assertThat(JsonPath.<Object>read(noSymbol.body(), "$.graphicalSymbolRef")).isNull();
        assertProblem(post(MAP_TYPES, typeCreate("SYMBOL_REUSE", null), token), 409, "CONFIGURATION_CONFLICT");
        var listing = get(SYMBOLS, token);
        assertConfigured(listing, 200);
        assertThat(JsonPath.<Number>read(listing.body(), "$.items[0].referencingTypeCount").longValue()).isEqualTo(2);
        assertProblem(post(SYMBOLS + "/" + symbolId + "/retire", version("0"), token), 409, "CONFIGURATION_CONFLICT");
        var mapWithSymbol = get(SHARED_FACILITIES, token);
        assertSharedMapPage(mapWithSymbol);
        assertThat(JsonPath.<Map<String,Object>>read(mapWithSymbol.body(), "$.items[0].graphicalSymbolRef"))
                .containsEntry("symbolId", symbolId).containsEntry("version", "0");
        var amended = putConfiguration(SYMBOLS + "/" + symbolId, symbolAmend("0"), token);
        assertConfigured(amended, 200);
        assertThat(JsonPath.<String>read(amended.body(), "$.version")).isEqualTo("1");
        assertProblem(putConfiguration(SYMBOLS + "/" + symbolId, symbolAmend("0"), token), 409, "CONFIGURATION_CONFLICT");
        assertProblem(putConfiguration(SYMBOLS + "/" + symbolId, symbolAmend("1"), token), 409, "CONFIGURATION_CONFLICT");
        var refreshed = get(SHARED_FACILITIES, token);
        assertThat(JsonPath.<Map<String,Object>>read(refreshed.body(), "$.items[0].graphicalSymbolRef"))
                .containsEntry("symbolId", symbolId).containsEntry("version", "1");
        assertThat(JsonPath.<List<String>>read(refreshed.body(), "$.items[*].assetId"))
                .containsExactlyElementsOf(JsonPath.<List<String>>read(mapWithSymbol.body(), "$.items[*].assetId"));
        var visual = get(VISUAL_SYMBOLS, token);
        assertConfigured(visual, 200);
        assertThat(JsonPath.<Map<String,Object>>read(visual.body(), "$.items[0]"))
                .containsEntry("symbolId", symbolId).containsEntry("version", "1").doesNotContainKey("referencingTypeCount");
        String canonical = JsonPath.read(visual.body(), "$.items[0].svgContent");
        assertThat(canonical).isEqualTo(SvgSymbolValidator.canonicalize(canonical));
        assertThat(jdbc.queryForList("""
                SELECT d.F_03 FROM T_20_02_02 d JOIN T_20_02_01 e ON e.F_00=d.F_05
                WHERE e.F_02='graphical-symbol.amend' AND e.F_10=? AND d.F_01='svgSha256'
                """, String.class, fixture.curator())).singleElement().asString().matches("[0-9a-f]{64}");
        jdbc.update("UPDATE T_30_02_15 SET F_05='<script/>' WHERE F_00=?", Long.parseLong(symbolId));
        try {
            var corrupt = get(VISUAL_SYMBOLS, token);
            assertProblem(corrupt, 503, "IDENTITY_UNAVAILABLE");
            assertThat(corrupt.body()).doesNotContain("<script");
            assertProblem(get(SYMBOLS, token), 503, "IDENTITY_UNAVAILABLE");
        } finally {
            jdbc.update("UPDATE T_30_02_15 SET F_05=? WHERE F_00=?", canonical, Long.parseLong(symbolId));
        }
        assertConfigured(putConfiguration(typePath, symbolAssignment(null, newVersion), token), 200);
        jdbc.update("UPDATE T_30_02_01 SET F_05=FALSE WHERE F_00=?", Long.parseLong(reusedId));
        assertProblem(post(SYMBOLS + "/" + symbolId + "/retire", version("1"), token), 409, "CONFIGURATION_CONFLICT");
        assertProblem(putConfiguration(MAP_TYPES + "/" + reusedId + "/symbol", symbolAssignment(null, "0"), token), 409, "CONFIGURATION_CONFLICT");
        String unused = createSymbol(token, "TEST_UNUSED");
        assertConfigured(post(SYMBOLS + "/" + unused + "/retire", version("0"), token), 200);
        assertProblem(post(MAP_TYPES, typeCreate("RETIRED_SYMBOL", unused), token), 409, "CONFIGURATION_CONFLICT");
        assertThat(JsonPath.<List<String>>read(get(VISUAL_SYMBOLS, token).body(), "$.items[*].symbolId")).doesNotContain(unused);
        assertThat(JsonPath.<List<String>>read(get(SYMBOLS, token).body(), "$.items[*].symbolId")).contains(unused);
        for (int i = 0; i < 51; i++) {
            jdbc.update("INSERT INTO T_30_02_15 (F_01,F_04,F_05,F_06,A_01) VALUES (?,?,?,TRUE,0)",
                    "PAGE_SYMBOL_" + i, "Synthetic", canonical);
        }
        for (String endpoint : List.of(SYMBOLS, VISUAL_SYMBOLS)) {
            var firstPage = get(endpoint, token);
            assertConfigured(firstPage, 200);
            var firstIds = JsonPath.<List<String>>read(firstPage.body(), "$.items[*].symbolId");
            assertThat(firstIds).hasSize(50);
            String after = JsonPath.read(firstPage.body(), "$.nextAfterId");
            assertThat(after).isEqualTo(firstIds.getLast());
            var lastPage = get(endpoint + "?afterId=" + after, token);
            assertConfigured(lastPage, 200);
            assertThat(JsonPath.<List<String>>read(lastPage.body(), "$.items[*].symbolId")).doesNotContainAnyElementsOf(firstIds);
            assertThat(JsonPath.<Object>read(lastPage.body(), "$.nextAfterId")).isNull();
        }
        assertThat(JsonPath.<Map<String,Object>>read(api.body(), "$.paths")).containsKeys(SYMBOLS, VISUAL_SYMBOLS,
                SYMBOLS + "/{symbolId}", SYMBOLS + "/{symbolId}/retire", MAP_TYPES + "/{typeId}/symbol");
    }

    @Test
    void publishesCuratedGeographicPointsThroughDedicatedLocations() throws Exception {
        var fixture = mapCuratorFixture();
        long locality = mapLocality();
        String token = fixture.token();
        assertProblem(get(SHARED_PLACES, null), 401, "AUTHENTICATION_REQUIRED");
        assertProblem(get(SHARED_PLACES + "?afterId=0", token), 400, "INVALID_REQUEST");
        assertProblem(get(SHARED_PLACES + "?language=DE", token), 400, "INVALID_REQUEST");
        assertProblem(post(ADMIN_PLACES, placeBody("CITY", "Coordinates", null, "90.1"), token), 400, "INVALID_REQUEST");
        assertProblem(post(ADMIN_PLACES, placeBody("CITY", "Coordinates", locality, "90.1"), token), 400, "INVALID_REQUEST");

        var city = createPlace(token, "CITY", "City fallback", locality);
        var zone = createPlace(token, "INTEREST_ZONE", "Public Zone", null);
        assertThat(JsonPath.<List<Object>>read(get(SHARED_PLACES, token).body(), "$.items")).isEmpty();
        assertConfigured(post(ADMIN_PLACES + "/" + city + "/publish", version("0"), token), 204);
        assertConfigured(post(ADMIN_PLACES + "/" + zone + "/publish", version("0"), token), 204);
        var page = get(SHARED_PLACES + "?language=fr", token);
        assertSharedMapPage(page);
        assertThat(JsonPath.<Map<String, Object>>read(page.body(), "$.items[0]"))
                .containsOnlyKeys("pointId", "kind", "label", "location", "priority")
                .containsEntry("pointId", city).containsEntry("label", "Ville synthétique").containsEntry("kind", "CITY");
        assertThat(JsonPath.<List<String>>read(page.body(), "$.items[*].label")).containsExactly("Ville synthétique", "Public Zone");
        assertThat(page.body()).doesNotContain("Synthetic source", "localityId", "locationId", "Ordinary private point");
        assertThat(JsonPath.<List<Object>>read(get("/v1/network/map/pipelines", token).body(), "$.items")).isEmpty();
        assertConfigured(post(ADMIN_PLACES + "/" + zone + "/withdraw", version("1"), token), 204);
        assertThat(JsonPath.<List<String>>read(get(SHARED_PLACES, token).body(), "$.items[*].pointId")).containsExactly(city);
        for (String table : List.of("T_10_03_06", "T_10_03_05", "T_10_03_04", "T_10_03_01")) {
            jdbc.update("UPDATE " + table + " SET F_05=FALSE");
            assertThat(JsonPath.<List<Object>>read(get(SHARED_PLACES, token).body(), "$.items")).isEmpty();
            assertProblem(post(ADMIN_PLACES, placeBody("CITY", "Unavailable chain", locality, "35.25"), token), 400, "INVALID_REQUEST");
            jdbc.update("UPDATE " + table + " SET F_05=TRUE");
        }

        var expected = new ArrayList<>(List.of(city));
        for (int i = 0; i < 50; i++) {
            String point = createPlace(token, "INTEREST_ZONE", "Page zone " + i, null);
            assertConfigured(post(ADMIN_PLACES + "/" + point + "/publish", version("0"), token), 204);
            expected.add(point);
        }
        var first = get(SHARED_PLACES, token);
        assertSharedMapPage(first);
        assertThat(JsonPath.<List<String>>read(first.body(), "$.items[*].pointId")).containsExactlyElementsOf(expected.subList(0, 50));
        String cursor = JsonPath.read(first.body(), "$.nextAfterId");
        assertThat(cursor).isEqualTo(expected.get(49));
        var last = get(SHARED_PLACES + "?afterId=" + cursor, token);
        assertThat(JsonPath.<List<String>>read(last.body(), "$.items[*].pointId")).containsExactly(expected.getLast());
        assertThat(JsonPath.<Object>read(last.body(), "$.nextAfterId")).isNull();
        var adminPage = get(ADMIN_PLACES, token);
        assertSharedMapPage(adminPage);
        assertThat(JsonPath.<List<Object>>read(adminPage.body(), "$.items")).hasSize(50);
        String adminAfter = JsonPath.read(adminPage.body(), "$.nextAfterId");
        assertThat(JsonPath.<List<Object>>read(get(ADMIN_PLACES + "?afterId=" + adminAfter, token).body(), "$.items")).hasSize(2);
        var api = get("/api-docs", token);
        assertThat(JsonPath.<Map<String, Object>>read(api.body(), "$.paths")).containsKeys(ADMIN_PLACES, ADMIN_PLACES + "/{pointId}",
                ADMIN_PLACES + "/{pointId}/publish", ADMIN_PLACES + "/{pointId}/withdraw", SHARED_PLACES);
        assertThat(JsonPath.<Map<String, Object>>read(api.body(), "$.components.schemas"))
                .containsKeys("SharedMapPlaces", "SharedMapPlace", "CreatePoint", "AmendPoint", "Transition");
        assertThat(JsonPath.<Integer>read(api.body(), "$.components.schemas.SharedMapPlaces.properties.items.maxItems")).isEqualTo(50);
        assertThat(JsonPath.<Integer>read(api.body(), "$.components.schemas.SharedMapFacilityPage.properties.items.maxItems")).isEqualTo(50);
    }

    @Test
    void checksLiveMapConfigurationAuthorityBeforeLookup() throws Exception {
        var setup = mapCuratorSetup();
        long curatorId = createAccount(setup.companies().first(), "map-curator");
        long ordinaryId = createAccount(setup.companies().first(), "ordinary-map");
        long delegateId = createAccount(setup.companies().first(), "limited-delegate");
        String ordinary = login("ordinary-map");
        String bootstrapAdmin = setup.token();
        long role = createMapPlatformRole(bootstrapAdmin, "TEST_MAP_CURATOR", MAP_CURATOR_PERMISSIONS);
        long partial = createMapPlatformRole(bootstrapAdmin, "PARTIAL_MAP_CURATOR", MAP_CURATOR_PERMISSIONS.subList(0, 3));
        var mixedPermissions = new ArrayList<>(MAP_CURATOR_PERMISSIONS);
        mixedPermissions.add("platform-role.read");
        long mixed = createMapPlatformRole(bootstrapAdmin, "MIXED_MAP_CURATOR", mixedPermissions);
        long limitedRole = createMapPlatformRole(bootstrapAdmin, "LIMITED_DELEGATE",
                List.of("platform-capability.reconcile", "platform-user-role-grant.assign"));
        assertConfigured(post(platformGrants(delegateId), appointmentBody(limitedRole), bootstrapAdmin), 201);
        String limited = login("limited-delegate");
        String request = appointmentBody(role);

        assertProblem(post(firstAppointment(curatorId), request, null), 401, "AUTHENTICATION_REQUIRED");
        assertProblem(post(firstAppointment(curatorId), request, ordinary), 403, "ACCESS_DENIED");
        assertProblem(post(firstAppointment(curatorId), request, limited), 403, "ACCESS_DENIED");
        assertProblem(post(firstAppointment(Long.MAX_VALUE), request, limited), 403, "ACCESS_DENIED");
        assertProblem(post(firstAppointment(setup.administrator()), request, bootstrapAdmin), 403, "ACCESS_DENIED");
        assertProblem(post(firstAppointment(Long.MAX_VALUE), request, bootstrapAdmin), 403, "ACCESS_DENIED");
        assertProblem(post(firstAppointment(curatorId), appointmentBody(Long.MAX_VALUE), bootstrapAdmin), 403, "ACCESS_DENIED");
        assertProblem(post(firstAppointment(curatorId), "{}", bootstrapAdmin), 400, "INVALID_REQUEST");
        assertProblem(post(firstAppointment(curatorId), appointmentBody(partial), bootstrapAdmin), 409, "ACCOUNT_OPERATION_REJECTED");
        assertProblem(post(firstAppointment(curatorId), appointmentBody(mixed), bootstrapAdmin), 409, "ACCOUNT_OPERATION_REJECTED");
        assertProblem(post(platformGrants(curatorId), request, bootstrapAdmin), 403, "ACCESS_DENIED");

        var adminReads = List.of(MAP_TYPES, MAP_CATEGORIES, ADMIN_PLACES);
        String curator = login("map-curator");
        for (String path : adminReads) {
            assertProblem(get(path, null), 401, "AUTHENTICATION_REQUIRED");
            assertProblem(get(path, ordinary), 403, "ACCESS_DENIED");
            assertProblem(get(path, bootstrapAdmin), 403, "ACCESS_DENIED");
            assertProblem(get(path, curator), 403, "ACCESS_DENIED");
        }
        assertSharedMapPage(get(SHARED_PLACES, ordinary));
        for (String token : List.of(ordinary, bootstrapAdmin, curator)) {
            assertProblem(putConfiguration(typeAssignment(Long.MAX_VALUE), terminalAssignment(null, false, true, null, "0"), token), 403, "ACCESS_DENIED");
        }
        var appointment = post(firstAppointment(curatorId), request, bootstrapAdmin);
        assertConfigured(appointment, 201);
        Number grantId = JsonPath.read(appointment.body(), "$.id");
        assertThat(JsonPath.<Number>read(appointment.body(), "$.userId").longValue()).isEqualTo(curatorId);
        assertThat(JsonPath.<Number>read(appointment.body(), "$.roleId").longValue()).isEqualTo(role);
        assertProblem(post(firstAppointment(ordinaryId), request, bootstrapAdmin), 409, "ACCOUNT_OPERATION_REJECTED");
        assertProblem(get("/v1/platform/roles", curator), 403, "ACCESS_DENIED");
        assertProblem(post(platformGrants(ordinaryId), request, curator), 403, "ACCESS_DENIED");
        for (String path : adminReads) assertConfigured(get(path, curator), 200);
        createCategory(curator, "CURATOR_ACCESS", null, "Curator access");
        String existing = createPlace(curator, "INTEREST_ZONE", "Configured place", null);
        assertProblem(putConfiguration(ADMIN_PLACES + "/9223372036854775807", amendBody("0"), curator), 404, "RESOURCE_NOT_FOUND");

        var docs = get("/api-docs", bootstrapAdmin);
        String path = "$.paths['/v1/identity/users/{userId}/platform-role-grants/map-curator-initialize'].post";
        assertThat(JsonPath.<String>read(docs.body(), path + ".requestBody.content['application/json'].schema['$ref']"))
                .endsWith("/AssignPlatformRoleGrantRequest");
        assertThat(JsonPath.<Map<String, Object>>read(docs.body(), path + ".responses['201'].content"))
                .values().anySatisfy(schema -> assertThat(schema.toString()).contains("PlatformRoleGrantResponse"));

        assertConfigured(post(platformGrants(curatorId) + "/" + grantId + "/revoke",
                "{\"reason\":\"Synthetic revocation\"}", bootstrapAdmin), 204);
        assertProblem(post(firstAppointment(ordinaryId), request, bootstrapAdmin), 409, "ACCOUNT_OPERATION_REJECTED");
        for (String adminPath : adminReads) {
            assertProblem(get(adminPath, curator), 403, "ACCESS_DENIED");
        }
        for (String denied : List.of(existing, "9223372036854775807")) {
            assertProblem(putConfiguration(ADMIN_PLACES + "/" + denied, amendBody("0"), curator), 403, "ACCESS_DENIED");
            assertProblem(post(ADMIN_PLACES + "/" + denied + "/publish", version("0"), curator), 403, "ACCESS_DENIED");
            assertProblem(post(ADMIN_PLACES + "/" + denied + "/withdraw", version("0"), curator), 403, "ACCESS_DENIED");
            assertProblem(putConfiguration(MAP_TYPES + "/" + denied + "/assignment", terminalAssignment(null, false, true, null, "0"), curator),
                    403, "ACCESS_DENIED");
        }
        assertProblem(post(MAP_CATEGORIES, categoryBody("HIDDEN", null, "Hidden"), curator), 403, "ACCESS_DENIED");
        assertProblem(post(ADMIN_PLACES, placeBody("INTEREST_ZONE", "Hidden", null, "35"), curator), 403, "ACCESS_DENIED");
        assertSharedMapPage(get(SHARED_PLACES, curator));
        for (String token : List.of(ordinary, bootstrapAdmin, curator)) {
            assertProblem(get(SYMBOLS + "?afterId=invalid", token), 403, "ACCESS_DENIED");
            assertProblem(post(SYMBOLS, symbolBody("DENIED"), token), 403, "ACCESS_DENIED");
            assertProblem(putConfiguration(SYMBOLS + "/9223372036854775807", symbolAmend("0"), token), 403, "ACCESS_DENIED");
            assertProblem(post(MAP_TYPES, typeCreate("DENIED_TYPE", null), token), 403, "ACCESS_DENIED");
        }
        long symbolRole = createMapPlatformRole(bootstrapAdmin, "SYMBOL_ONLY", SYMBOL_PERMISSIONS.subList(0, 2));
        assertProblem(post(platformGrants(curatorId), appointmentBody(symbolRole), bootstrapAdmin), 403, "ACCESS_DENIED");
        prepareSyntheticSymbolDelegator(bootstrapAdmin, setup.administrator());
        var symbolGrant = post(platformGrants(curatorId), appointmentBody(symbolRole), bootstrapAdmin);
        assertConfigured(symbolGrant, 201);
        Number symbolGrantId = JsonPath.read(symbolGrant.body(), "$.id");
        String newSymbol = createSymbol(curator, "SEPARATE_SYMBOL");
        long creatorRole = createMapPlatformRole(bootstrapAdmin, "TYPE_ONLY", List.of("platform-facility-type.create"));
        assertConfigured(post(platformGrants(ordinaryId), appointmentBody(creatorRole), bootstrapAdmin), 201);
        var type = post(MAP_TYPES, typeCreate("INDEPENDENT_TYPE", newSymbol), ordinary);
        assertConfigured(type, 201);
        String typeId = JsonPath.read(type.body(), "$.typeId");
        assertProblem(get(SYMBOLS, ordinary), 403, "ACCESS_DENIED");
        assertProblem(putConfiguration(MAP_TYPES + "/" + typeId + "/symbol", symbolAssignment(null, "0"), ordinary), 403, "ACCESS_DENIED");
        assertProblem(post(MAP_TYPES, typeCreate("NO_TYPE_PERMISSION", null), curator), 403, "ACCESS_DENIED");
        assertConfigured(post(platformGrants(curatorId) + "/" + symbolGrantId + "/revoke",
                "{\"reason\":\"Synthetic revocation\"}", bootstrapAdmin), 204);
        assertProblem(get(SYMBOLS, curator), 403, "ACCESS_DENIED");
        for (String id : List.of(newSymbol, "9223372036854775807")) {
            assertProblem(putConfiguration(SYMBOLS + "/" + id, symbolAmend("0"), curator), 403, "ACCESS_DENIED");
        }
    }

    @Test
    void serializesMapConfigurationAndRollsBackWhenAuditFails() throws Exception {
        var setup = mapCuratorSetup();
        long firstUser = createAccount(setup.companies().first(), "map-candidate-first");
        long secondUser = createAccount(setup.companies().first(), "map-candidate-second");
        long role = createMapPlatformRole(setup.token(), "TEST_MAP_CURATOR", MAP_CURATOR_PERMISSIONS);
        String request = appointmentBody(role);
        jdbc.execute("CREATE TRIGGER hyflo_test_appointment_audit_failure BEFORE INSERT ON T_20_02_02 FOR EACH ROW "
                + "SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT='synthetic appointment audit failure'");
        try {
            assertProblem(post(firstAppointment(firstUser), request, setup.token()), 503, "IDENTITY_UNAVAILABLE");
        } finally {
            jdbc.execute("DROP TRIGGER hyflo_test_appointment_audit_failure");
        }
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM T_10_01_20 WHERE F_09=?", Long.class, role)).isZero();
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM T_20_02_01 WHERE F_02='map-curator.initialize'", Long.class)).isZero();

        var appointOne = client.sendAsync(postRequest(firstAppointment(firstUser), request, setup.token()),
                HttpResponse.BodyHandlers.ofString());
        var appointTwo = client.sendAsync(postRequest(firstAppointment(secondUser), request, setup.token()),
                HttpResponse.BodyHandlers.ofString());
        var firstReply = appointOne.get(25, java.util.concurrent.TimeUnit.SECONDS);
        var secondReply = appointTwo.get(25, java.util.concurrent.TimeUnit.SECONDS);
        assertThat(List.of(firstReply.statusCode(), secondReply.statusCode())).containsExactlyInAnyOrder(201, 409);
        boolean firstWon = firstReply.statusCode() == 201;
        var appointed = firstWon ? firstReply : secondReply;
        var rejected = firstWon ? secondReply : firstReply;
        assertProblem(rejected, 409, "ACCOUNT_OPERATION_REJECTED");
        long curatorId = firstWon ? firstUser : secondUser;
        long otherId = firstWon ? secondUser : firstUser;
        String curator = login(firstWon ? "map-candidate-first" : "map-candidate-second");
        String concurrentToken = login(firstWon ? "map-candidate-second" : "map-candidate-first");
        Number grantId = JsonPath.read(appointed.body(), "$.id");
        String correlation = JsonPath.read(appointed.body(), "$.correlationId");
        assertThat(jdbc.queryForList("""
                SELECT CONCAT(d.F_01, '=', d.F_03) FROM T_20_02_01 e JOIN T_20_02_02 d ON d.F_05=e.F_00
                WHERE e.F_01='identity' AND e.F_02='map-curator.initialize'
                  AND e.F_06=? AND e.F_09=? AND e.F_10=?
                """, String.class, grantId.longValue(), correlation, setup.administrator()))
                .containsExactlyInAnyOrder("userId=" + curatorId, "roleId=" + role, "reason=Synthetic curator appointment");
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM T_10_01_20 WHERE F_09=?", Long.class, role)).isEqualTo(1L);
        assertProblem(get(ADMIN_PLACES, concurrentToken), 403, "ACCESS_DENIED");

        long delegation = createMapPlatformRole(setup.token(), "CURATOR_DELEGATION", List.of("platform-user-role-grant.assign"));
        assertConfigured(post(platformGrants(curatorId), appointmentBody(delegation), setup.token()), 201);
        assertConfigured(post(platformGrants(otherId), request, curator), 201);
        assertConfigured(get(ADMIN_PLACES, concurrentToken), 200);

        long locality = mapLocality();
        String first = createPlace(curator, "CITY", "First", locality);
        String second = createPlace(curator, "CITY", "Second", locality);
        var publishOne = client.sendAsync(postRequest(ADMIN_PLACES + "/" + first + "/publish", version("0"), curator),
                HttpResponse.BodyHandlers.ofString());
        var publishTwo = client.sendAsync(postRequest(ADMIN_PLACES + "/" + second + "/publish", version("0"), concurrentToken),
                HttpResponse.BodyHandlers.ofString());
        var one = publishOne.get(20, java.util.concurrent.TimeUnit.SECONDS);
        var two = publishTwo.get(20, java.util.concurrent.TimeUnit.SECONDS);
        assertThat(List.of(one.statusCode(), two.statusCode())).containsExactlyInAnyOrder(204, 409);
        assertProblem(one.statusCode() == 409 ? one : two, 409, "CONFIGURATION_CONFLICT");
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM T_10_03_14 WHERE F_06=?", Long.class, locality)).isEqualTo(1L);
        String draft = one.statusCode() == 409 ? first : second;
        var amendOne = client.sendAsync(configurationRequest("PUT", ADMIN_PLACES + "/" + draft, amendBody("0"), curator),
                HttpResponse.BodyHandlers.ofString());
        var amendTwo = client.sendAsync(configurationRequest("PUT", ADMIN_PLACES + "/" + draft, amendBody("0"), concurrentToken),
                HttpResponse.BodyHandlers.ofString());
        assertThat(List.of(amendOne.get().statusCode(), amendTwo.get().statusCode())).containsExactlyInAnyOrder(204, 409);

        long beforeLocations = jdbc.queryForObject("SELECT COUNT(*) FROM T_10_03_07", Long.class);
        long beforeAudit = jdbc.queryForObject("SELECT COUNT(*) FROM T_20_02_01", Long.class);
        assertThat(jdbc.queryForObject("""
                SELECT COUNT(*) FROM T_20_02_01 e JOIN T_20_02_02 d ON d.F_05=e.F_00
                WHERE e.F_02='map-place.publish' AND d.F_01='state' AND d.F_03='PUBLISHED'
                """, Long.class)).isEqualTo(1L);
        jdbc.execute("CREATE TRIGGER hyflo_test_map_audit_failure BEFORE INSERT ON T_20_02_02 FOR EACH ROW "
                + "SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT='synthetic audit failure'");
        try {
            assertProblem(post(ADMIN_PLACES, placeBody("INTEREST_ZONE", "Rollback point", null, "34"), curator),
                    503, "IDENTITY_UNAVAILABLE");
            assertProblem(post(MAP_CATEGORIES, categoryBody("ROLLBACK", null, "Rollback category"), curator),
                    503, "IDENTITY_UNAVAILABLE");
        } finally {
            jdbc.execute("DROP TRIGGER hyflo_test_map_audit_failure");
        }
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM T_10_03_07", Long.class)).isEqualTo(beforeLocations);
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM T_10_03_14", Long.class)).isEqualTo(2L);
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM T_20_02_01", Long.class)).isEqualTo(beforeAudit);
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM T_30_02_14", Long.class)).isZero();

        String transport = createCategory(curator, "TRANSPORT", null, "Transport");
        String production = createCategory(curator, "PRODUCTION", null, "Production");
        long typeId = new TransactionTemplate(transactions).execute(tx -> {
            var type = new FacilityType("R0501_CONCURRENT", null, null, "Concurrent terminal", true);
            entityManager.persist(type);
            return type.getId();
        });
        String assignmentPath = typeAssignment(typeId);
        var writeOne = client.sendAsync(configurationRequest("PUT", assignmentPath,
                terminalAssignment(transport, true, true, "compressor", "0"), curator), HttpResponse.BodyHandlers.ofString());
        var writeTwo = client.sendAsync(configurationRequest("PUT", assignmentPath,
                terminalAssignment(production, false, true, "terminal", "0"), concurrentToken), HttpResponse.BodyHandlers.ofString());
        var terminalOne = writeOne.get(25, java.util.concurrent.TimeUnit.SECONDS);
        var terminalTwo = writeTwo.get(25, java.util.concurrent.TimeUnit.SECONDS);
        assertThat(List.of(terminalOne.statusCode(), terminalTwo.statusCode())).containsExactlyInAnyOrder(204, 409);
        assertProblem(terminalOne.statusCode() == 409 ? terminalOne : terminalTwo, 409, "CONFIGURATION_CONFLICT");
        assertThat(jdbc.queryForObject("SELECT F_09+0 FROM T_30_02_01 WHERE F_00=?", Integer.class, typeId)).isEqualTo(1);
        assertThat(jdbc.queryForObject("SELECT A_01 FROM T_30_02_01 WHERE F_00=?", Long.class, typeId)).isEqualTo(1L);
        var beforeType = jdbc.queryForMap("SELECT F_06, F_07, F_08, F_09, A_01 FROM T_30_02_01 WHERE F_00=?", typeId);
        long auditCount = jdbc.queryForObject("SELECT COUNT(*) FROM T_20_02_01", Long.class);
        jdbc.execute("CREATE TRIGGER hyflo_test_terminal_audit_failure BEFORE INSERT ON T_20_02_02 FOR EACH ROW "
                + "SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT='synthetic terminal audit failure'");
        try {
            assertProblem(putConfiguration(assignmentPath, terminalAssignment(null, false, false, null, "1"), curator), 503, "IDENTITY_UNAVAILABLE");
        } finally {
            jdbc.execute("DROP TRIGGER hyflo_test_terminal_audit_failure");
        }
        assertThat(jdbc.queryForMap("SELECT F_06, F_07, F_08, F_09, A_01 FROM T_30_02_01 WHERE F_00=?", typeId)).isEqualTo(beforeType);
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM T_20_02_01", Long.class)).isEqualTo(auditCount);
        assertProblem(putConfiguration(assignmentPath, terminalAssignment(production, false, false, null, "0"), curator), 409, "CONFIGURATION_CONFLICT");
        long symbolRole = createMapPlatformRole(setup.token(), "SYMBOL_RACE", SYMBOL_PERMISSIONS);
        assertProblem(post(platformGrants(curatorId), appointmentBody(symbolRole), setup.token()), 403, "ACCESS_DENIED");
        prepareSyntheticSymbolDelegator(setup.token(), setup.administrator());
        assertConfigured(post(platformGrants(curatorId), appointmentBody(symbolRole), setup.token()), 201);
        assertConfigured(post(platformGrants(otherId), appointmentBody(symbolRole), setup.token()), 201);
        String symbolId = createSymbol(curator, "RACE_SYMBOL");
        String symbolPath = MAP_TYPES + "/" + typeId + "/symbol";
        var assignFuture = client.sendAsync(configurationRequest("PUT", symbolPath, symbolAssignment(symbolId, "1"), curator),
                HttpResponse.BodyHandlers.ofString());
        var retireFuture = client.sendAsync(postRequest(SYMBOLS + "/" + symbolId + "/retire", version("0"), concurrentToken),
                HttpResponse.BodyHandlers.ofString());
        var assignReply = assignFuture.get(25, java.util.concurrent.TimeUnit.SECONDS);
        var retireReply = retireFuture.get(25, java.util.concurrent.TimeUnit.SECONDS);
        assertThat(List.of(assignReply.statusCode(), retireReply.statusCode())).containsExactlyInAnyOrder(200, 409);
        if (assignReply.statusCode() == 200) {
            assertProblem(retireReply, 409, "CONFIGURATION_CONFLICT");
            assertConfigured(putConfiguration(symbolPath, symbolAssignment(null, "2"), curator), 200);
            assertConfigured(post(SYMBOLS + "/" + symbolId + "/retire", version("0"), curator), 200);
        } else {
            assertProblem(assignReply, 409, "CONFIGURATION_CONFLICT");
        }
        String retiredVersion = jdbc.queryForObject("SELECT A_01 FROM T_30_02_01 WHERE F_00=?", Long.class, typeId).toString();
        assertProblem(putConfiguration(symbolPath, symbolAssignment(symbolId, retiredVersion), curator), 409, "CONFIGURATION_CONFLICT");
        String active = createSymbol(curator, "ROLLBACK_SYMBOL");
        long before = jdbc.queryForObject("SELECT COUNT(*) FROM T_30_02_15", Long.class);
        jdbc.execute("CREATE TRIGGER hyflo_test_symbol_audit_failure BEFORE INSERT ON T_20_02_02 FOR EACH ROW "
                + "SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT='synthetic symbol audit failure'");
        try {
            assertProblem(post(SYMBOLS, symbolBody("ROLLBACK_CREATE"), curator), 503, "IDENTITY_UNAVAILABLE");
            assertProblem(putConfiguration(SYMBOLS + "/" + active, symbolAmend("0"), curator), 503, "IDENTITY_UNAVAILABLE");
            assertProblem(putConfiguration(symbolPath, symbolAssignment(active, retiredVersion), curator), 503, "IDENTITY_UNAVAILABLE");
        } finally {
            jdbc.execute("DROP TRIGGER hyflo_test_symbol_audit_failure");
        }
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM T_30_02_15", Long.class)).isEqualTo(before);
        assertThat(jdbc.queryForObject("SELECT A_01 FROM T_30_02_15 WHERE F_00=?", Long.class, Long.parseLong(active))).isZero();
        assertThat(jdbc.queryForObject("SELECT F_10 FROM T_30_02_01 WHERE F_00=?", Long.class, typeId)).isNull();
        assertConfigured(putConfiguration(symbolPath, symbolAssignment(active, retiredVersion), curator), 200);
        assertProblem(post(SYMBOLS + "/" + active + "/retire", version("0"), concurrentToken), 409, "CONFIGURATION_CONFLICT");
    }

    @Test
    void readsAuthorizedAssetPagesAndRecordedAlarms() throws Exception {
        var setup = mapCuratorSetup();
        var companies = setup.companies();
        long reader = createAccount(companies.first(), "asset-reader");
        long restricted = createAccount(companies.first(), "asset-restricted");
        long mapOnly = createAccount(companies.first(), "asset-map-only");
        String access = login("asset-reader");
        String mapAccess = login("asset-map-only");
        var network = createNetworkFixture(companies, setup.administrator(), reader, true);
        var routes = createRouteFixture(companies.first(), network);
        long pipeline = routes.pipelineIds().getFirst();
        String workspace = "/v1/workspace/network";
        String pipe = workspace + "/pipelines/" + pipeline;
        String facility = workspace + "/assets/facility:" + network.station();
        String alarms = pipe + "/alarms";
        String composition = facility + "/composition";
        long role = createAlarmReaderRole(setup.token());
        assertProblem(get(alarms + "?afterId=bad", setup.token()), 403, "ACCESS_DENIED");
        assertProblem(post(alarmAppointment(reader, companies.second()), appointmentBody(role), setup.token()),
                403, "ACCESS_DENIED");
        assertProblem(post(alarmAppointment(reader, companies.first()), appointmentBody(role), access),
                403, "ACCESS_DENIED");
        var appointed = post(alarmAppointment(reader, companies.first()), appointmentBody(role), setup.token());
        assertConfigured(appointed, 201);
        long firstGrant = JsonPath.<Number>read(appointed.body(), "$.id").longValue();
        assertThat(JsonPath.<String>read(appointed.body(), "$.scopeType")).isEqualTo("GLOBAL");
        assertThat(JsonPath.<Object>read(appointed.body(), "$.validTo")).isNull();
        assertProblem(get(alarms, access), 403, "ACCESS_DENIED");
        assertProblem(get(pipe + "/geometry", access), 403, "ACCESS_DENIED");

        var compositionIds = new TransactionTemplate(transactions).execute(tx -> {
            var actor = entityManager.find(User.class, setup.administrator());
            var holder = entityManager.find(User.class, reader);
            var restrictedAccount = entityManager.find(User.class, restricted);
            var mapAccount = entityManager.find(User.class, mapOnly);
            Instant now = Instant.now();
            var companyScope = AuthorizationScope.global(companies.first());
            var selectedScope = AuthorizationScope.pipelineSystem(companies.first(), network.selected());
            var networkRole = role("ASSET_NETWORK_ROLE", permission(CapabilityManifest.NETWORK_READ));
            entityManager.persist(new RolePermission(networkRole, permission(OperatingScopeQueryService.READ)));
            grant(holder, networkRole, companyScope, now.minusSeconds(10), null, actor);
            grant(restrictedAccount, networkRole, selectedScope, now.minusSeconds(10), now.plusSeconds(3600), actor);
            grant(restrictedAccount, entityManager.find(Role.class, role), companyScope, now.minusSeconds(10), null, holder);
            grant(holder, role("ASSET_DELEGATION_ROLE", permission("user-role-grant.assign")),
                    companyScope, now.minusSeconds(10), null, actor);
            grant(mapAccount, role("ASSET_MAP_ONLY_ROLE", permission("network.global-read")),
                    companyScope, now.minusSeconds(10), null, actor);

            var route = entityManager.find(PipelineSegment.class, routes.firstSegment());
            // Synthetic precision/visibility probes; do not infer length from chainage.
            route.reviseTechnical(new BigDecimal("1234567890123.123456"), new BigDecimal("10.123456"),
                    new BigDecimal("2.123456"), BigDecimal.ZERO);
            route.amendProfile(route.getName(), "SYNTHETIC_TERRAIN");
            route.recordLifecycle(LocalDate.of(2020, 1, 2), LocalDate.of(2021, 2, 3), null, null);
            route.changeEndpoints(network.station(), network.foreignFacility());
            var second = entityManager.find(PipelineSegment.class, routes.secondSegment());
            second.correctChainage(new BigDecimal("1.5"), new BigDecimal("4"));
            second.changeEndpoints(Long.MAX_VALUE, network.retiredFacility());
            // Explicit dangling membership proves owner lookup, not merely membership filtering, withholds the ID.
            entityManager.persist(new PipelineSystemFacility(Long.MAX_VALUE, route.getPipeline().getPipelineSystem()));
            entityManager.find(PipelineSegment.class, routes.thirdSegment()).changeEndpoints(network.siblingFacility(), null);
            var localized = new OperationalStatus("A1_SEGMENT_STATUS", null, "En service", "In service", true);
            entityManager.persist(localized);
            route.changeStatus(localized);
            var category = new FacilityCategory("TRANSPORT", null, null, "Transport");
            entityManager.persist(category);
            entityManager.find(Facility.class, network.station()).getFacilityType().classify(category, true, "compressor");
            entityManager.persist(new TopologyConnection("P105_SELECTED_EDGE", route.getPipeline().getPipelineSystem(),
                    entityManager.find(TopologyNode.class, network.from()), entityManager.find(TopologyNode.class, network.to()),
                    route, entityManager.find(ConnectionType.class, network.connectionType()),
                    entityManager.find(FlowDirection.class, network.flowDirection())));
            return assetCompositionRows(companies, network.station());
        });
        String restrictedAccess = login("asset-restricted");
        long delegate = createAccount(companies.first(), "asset-delegate");
        assertConfigured(post(alarmGrants(delegate) + "?companyId=" + companies.first(),
                grantBody(role, Instant.now().truncatedTo(java.time.temporal.ChronoUnit.SECONDS).plusSeconds(1200)), access), 201);
        assertProblem(get(alarms, mapAccess), 403, "ACCESS_DENIED");
        assertProblem(get(workspace + "/pipelines/" + routes.sibling() + "/alarms", restrictedAccess), 403, "ACCESS_DENIED");
        assertProblem(get(workspace + "/assets/facility:" + network.foreignFacility() + "/alarms", access), 403, "ACCESS_DENIED");
        assertProblem(get(pipe + "/telemetry", access), 403, "ACCESS_DENIED");

        var graphicalRef = syntheticSymbol(network.station());
        var childRef = syntheticSymbol(compositionIds.child());
        var geometry = get(pipe + "/geometry?language=fr", restrictedAccess);
        assertWorkspaceRead(geometry);
        assertThat(JsonPath.<String>read(geometry.body(), "$.information.nominalDiameter")).isEqualTo("DN500");
        assertThat(JsonPath.<String>read(geometry.body(), "$.information.pipelineType.label")).isEqualTo("Pipelines");
        assertThat(JsonPath.<String>read(geometry.body(), "$.information.capacityUnitCode")).isEqualTo("CUBIC_METRE_PER_HOUR");
        assertDecimal(geometry.body(), "$.segments[0].points[0].elevationM", "-12.625125");
        var segmentIds = List.of(Long.toString(routes.firstSegment()), Long.toString(routes.secondSegment()),
                Long.toString(routes.thirdSegment()));
        assertThat(JsonPath.<List<String>>read(geometry.body(), "$.segments[*].segmentId")).containsExactlyElementsOf(segmentIds);
        assertThat(JsonPath.<List<String>>read(geometry.body(), "$.segmentDetails[*].segmentId")).containsExactlyElementsOf(segmentIds);
        var details = JsonPath.<List<Map<String, Object>>>read(geometry.body(), "$.segmentDetails");
        assertThat(details).hasSize(3).allSatisfy(segment -> assertThat(segment).containsOnlyKeys(
                "segmentId", "lengthKm", "startChainageKm", "endChainageKm", "outsideDiameterMm", "wallThicknessMm",
                "roughnessMm", "operationalStatus", "terrainType", "installationDate", "commissioningDate",
                "departureFacility", "arrivalFacility"));
        var stationReference = new HashMap<String, Object>(Map.of("assetId", "facility:" + network.station(),
                "code", "R06_STATION", "label", "R06_STATION", "graphicalSymbolRef", graphicalRef));
        stationReference.put("localityLabel", null);
        var siblingReference = new HashMap<String, Object>(Map.of("assetId", "facility:" + network.siblingFacility(),
                "code", "R06_SIBLING_STATION", "label", "R06_SIBLING_STATION", "graphicalSymbolRef", graphicalRef));
        siblingReference.put("localityLabel", null);
        assertThat(JsonPath.<Map<String, Object>>read(geometry.body(), "$.information"))
                .containsEntry("decommissioningDate", null).containsEntry("retirementDate", null);
        assertThat(details.getFirst()).containsEntry("lengthKm", "2.123456")
                .containsEntry("startChainageKm", "0.000000").containsEntry("endChainageKm", "2.000000")
                .containsEntry("outsideDiameterMm", "1234567890123.123456").containsEntry("wallThicknessMm", "10.123456")
                .containsEntry("roughnessMm", "0.000000").containsEntry("terrainType", "SYNTHETIC_TERRAIN")
                .containsEntry("installationDate", "2020-01-02").containsEntry("commissioningDate", "2021-02-03")
                .containsEntry("operationalStatus", Map.of("code", "A1_SEGMENT_STATUS", "label", "En service"))
                .containsEntry("departureFacility", stationReference).containsEntry("arrivalFacility", null);
        assertThat(details.get(1)).containsEntry("roughnessMm", null).containsEntry("terrainType", null)
                .containsEntry("installationDate", null).containsEntry("commissioningDate", null)
                .containsEntry("departureFacility", null).containsEntry("arrivalFacility", null)
                .containsEntry("startChainageKm", "1.500000").containsEntry("endChainageKm", "4.000000")
                .containsEntry("operationalStatus", Map.of("code", "R06_OPERATIONAL", "label", "Operational"));
        assertThat(details.get(2)).containsEntry("startChainageKm", "5.000000")
                .containsEntry("departureFacility", siblingReference)
                .containsEntry("arrivalFacility", null);
        assertDecimal(geometry.body(), "$.segments[1].startChainageKm", "1.5");
        assertThat(JsonPath.<List<Object>>read(geometry.body(), "$.segments[1].points")).isEmpty();
        assertThat(JsonPath.<Object>read(geometry.body(), "$.segments[0].points[1].chainageKm")).isNull();
        assertThat(JsonPath.<Object>read(geometry.body(), "$.segments[0].points[2].elevationM")).isNull();
        assertThat(geometry.body()).doesNotContain("R06_FOREIGN_STATION", "R06_RETIRED_STATION",
                "9223372036854775807", "R0721_RETIRED_SEG", "R0721_DECOM_SEG");
        String segmentFacility = workspace + "/assets/facility:" + network.siblingFacility();
        var segmentAsset = get(segmentFacility, restrictedAccess);
        assertWorkspaceRead(segmentAsset);
        assertThat(JsonPath.<List<String>>read(segmentAsset.body(), "$.asset.systemScopeIds"))
                .containsExactly("pipeline-system:" + network.selected());
        assertWorkspaceRead(get(segmentFacility + "/composition", restrictedAccess));
        assertNetworkDenied(get(segmentFacility, mapAccess));
        assertNetworkDenied(get(segmentFacility + "/composition", mapAccess));
        assertNetworkDenied(get(segmentFacility + "/alarms", mapAccess));
        var emptyGeometry = get(workspace + "/pipelines/" + routes.pipelineIds().getLast() + "/geometry", restrictedAccess);
        assertWorkspaceRead(emptyGeometry);
        assertThat(JsonPath.<List<Object>>read(emptyGeometry.body(), "$.segments")).isEmpty();
        assertThat(JsonPath.<List<Object>>read(emptyGeometry.body(), "$.segmentDetails")).isEmpty();
        assertProblem(get(pipe + "/geometry", null), 401, "AUTHENTICATION_REQUIRED");
        assertProblem(get(pipe + "/placements", null), 401, "AUTHENTICATION_REQUIRED");
        assertNetworkDenied(get(pipe + "/placements", mapAccess));
        assertNetworkDenied(get(pipe + "/geometry", mapAccess));
        assertNetworkDenied(get(pipe + "/schematic", mapAccess));
        for (long hidden : List.of(routes.sibling(), routes.foreignOwned(), routes.retired(), routes.decommissioned(), Long.MAX_VALUE)) {
            assertNetworkDenied(get(workspace + "/pipelines/" + hidden + "/placements", restrictedAccess));
            assertNetworkDenied(get(workspace + "/pipelines/" + hidden + "/geometry", restrictedAccess));
            assertNetworkDenied(get(workspace + "/pipelines/" + hidden + "/schematic", restrictedAccess));
        }
        var detail = get(facility + "?language=fr", access);
        assertWorkspaceRead(detail);
        assertThat(JsonPath.<Map<String,Object>>read(detail.body(), "$.information.graphicalSymbolRef")).isEqualTo(graphicalRef);
        assertThat(JsonPath.<String>read(detail.body(), "$.information.assetStatus.code")).isEqualTo("R06_CURRENT");
        assertThat(JsonPath.<List<String>>read(detail.body(), "$.information.productCodes")).isEmpty();
        var schematic = get(pipe + "/schematic", restrictedAccess);
        assertSchematic(schematic, "pipeline-system:" + network.selected());
        assertThat(JsonPath.<List<String>>read(schematic.body(), "$.connections[*].code")).containsExactly("P105_SELECTED_EDGE");
        assertThat(JsonPath.<String>read(schematic.body(), "$.connections[0].segmentId")).isEqualTo(segmentIds.getFirst());
        assertThat(JsonPath.<String>read(schematic.body(), "$.facilities[0].markerKind")).isEqualTo("compressor");
        assertThat(JsonPath.<List<String>>read(schematic.body(), "$.facilities[*].assetId")).containsExactly("facility:" + network.station());

        var contents = get(composition + "?language=fr", access);
        assertWorkspaceRead(contents);
        assertThat(JsonPath.<List<String>>read(contents.body(), "$.children.items[*].assetId")).hasSize(50);
        assertThat(JsonPath.<List<String>>read(contents.body(), "$.equipment.items[*].installationId")).hasSize(50);
        String afterFacility = JsonPath.read(contents.body(), "$.children.nextAfterId");
        String afterInstallation = JsonPath.read(contents.body(), "$.equipment.nextAfterId");
        var childTail = get(composition + "?afterFacilityId=" + afterFacility, access);
        assertWorkspaceRead(childTail);
        assertThat(JsonPath.<Map<String,Object>>read(childTail.body(), "$.children.items[0].graphicalSymbolRef")).isEqualTo(childRef);
        assertThat(JsonPath.<List<String>>read(childTail.body(), "$.children.items[*].assetId"))
                .containsExactly("facility:" + compositionIds.child());
        assertThat(JsonPath.<String>read(childTail.body(), "$.equipment.nextAfterId")).isEqualTo(afterInstallation);
        var equipmentTail = get(composition + "?afterInstallationId=" + afterInstallation, access);
        assertWorkspaceRead(equipmentTail);
        assertThat(JsonPath.<List<String>>read(equipmentTail.body(), "$.equipment.items[*].installationId"))
                .containsExactly(Long.toString(compositionIds.installation()));
        assertThat(JsonPath.<String>read(equipmentTail.body(), "$.children.nextAfterId")).isEqualTo(afterFacility);
        assertThat(JsonPath.<Object>read(equipmentTail.body(), "$.equipment.nextAfterId")).isNull();
        assertProblem(get(composition + "?afterFacilityId=0", access), 400, "INVALID_REQUEST");
        assertProblem(get(workspace + "/assets/facility:" + compositionIds.child(), access), 403, "ACCESS_DENIED");

        var before = get(alarms, access);
        assertWorkspaceRead(before);
        assertThat(JsonPath.<List<?>>read(before.body(), "$.items")).isEmpty();
        assertProblem(get(alarms + "?afterId=9223372036854775808", access), 400, "INVALID_REQUEST");
        new TransactionTemplate(transactions).executeWithoutResult(tx -> recordWorkspaceAlarms(companies, network, routes));
        var page = get(alarms + "?language=fr", access);
        assertWorkspaceRead(page);
        assertThat(JsonPath.<String>read(page.body(), "$.subjectId")).isEqualTo(Long.toString(pipeline));
        assertThat(JsonPath.<List<String>>read(page.body(), "$.items[*].alarmId")).hasSize(50);
        assertThat(JsonPath.<String>read(page.body(), "$.items[0].status.label")).isEqualTo("Clôturée");
        assertThat(JsonPath.<String>read(page.body(), "$.items[0].type.label")).isEqualTo("Procédé");
        assertThat(JsonPath.<Object>read(page.body(), "$.items[1].status")).isNull();
        assertThat(JsonPath.<String>read(page.body(), "$.items[0].topologyRevisionId")).isEqualTo(Long.toString(network.revision()));
        assertThat(JsonPath.<String>read(page.body(), "$.items[0].provenance")).isEqualTo("RECORDED_SUBJECT");
        assertThat(page.body()).doesNotContain("SECRET", "sourceEventKey", "description");
        String after = JsonPath.read(page.body(), "$.nextAfterId");
        assertThat(after).isEqualTo(JsonPath.<String>read(page.body(), "$.items[49].alarmId"));
        var tail = get(alarms + "?afterId=" + after, access);
        assertWorkspaceRead(tail);
        assertThat(JsonPath.<List<String>>read(tail.body(), "$.items[*].alarmNumber")).containsExactly("P105_ALARM_50");
        assertThat(JsonPath.<Object>read(tail.body(), "$.nextAfterId")).isNull();
        assertThat(JsonPath.<String>read(tail.body(), "$.items[0].type.label")).isEqualTo("Process");
        var facilityAlarms = get(facility + "/alarms", access);
        assertWorkspaceRead(facilityAlarms);
        assertThat(JsonPath.<String>read(facilityAlarms.body(), "$.subjectTypeCode")).isEqualTo("FACILITY");
        assertThat(JsonPath.<List<String>>read(facilityAlarms.body(), "$.items[*].alarmNumber")).containsExactly("P105_FACILITY");
        var segmentAlarms = get(segmentFacility + "/alarms", restrictedAccess);
        assertWorkspaceRead(segmentAlarms);
        assertThat(JsonPath.<List<String>>read(segmentAlarms.body(), "$.items[*].alarmNumber"))
                .containsExactly("P104E03_SEGMENT_FACILITY");

        new TransactionTemplate(transactions).executeWithoutResult(tx -> {
            var type = entityManager.createQuery("from AlarmClassification where scopeCode='TYPE'", AlarmClassification.class).getSingleResult();
            var severity = entityManager.createQuery("from AlarmClassification where scopeCode='SEVERITY'", AlarmClassification.class).getSingleResult();
            workspaceAlarm("P105_INVALID", companies.first(), "PIPELINE", pipeline, Long.MAX_VALUE,
                    network.publishedAt().plusSeconds(10), type, severity);
        });
        assertProblem(get(alarms + "?afterId=" + after, access), 503, "IDENTITY_UNAVAILABLE");
        assertConfigured(post(alarmGrants(reader) + "/" + firstGrant + "/revoke?companyId=" + companies.first(), "", setup.token()), 204);
        assertProblem(get(alarms + "?afterId=" + after, access), 403, "ACCESS_DENIED");
        assertProblem(get(segmentFacility + "/alarms", access), 403, "ACCESS_DENIED");
        assertWorkspaceRead(get(segmentFacility, access));
        assertWorkspaceRead(get(pipe + "/geometry", access));
        var openApi = get("/api-docs", setup.token());
        assertThat(openApi.statusCode()).isEqualTo(200);
        assertWorkspaceOpenApi(openApi.body());
        String appointment = "$.paths['/v1/identity/users/{userId}/role-grants/alarm-reader-initialize']";
        assertThat(JsonPath.<Map<String, Object>>read(openApi.body(), appointment)).containsOnlyKeys("post");
        assertThat(JsonPath.<List<String>>read(openApi.body(), appointment + ".post.parameters[*].name"))
                .containsExactlyInAnyOrder("userId", "companyId");
        assertThat(JsonPath.<List<String>>read(openApi.body(), appointment + ".post.responses['201'].content.*.schema['$ref']"))
                .contains("#/components/schemas/UserRoleGrantResponse");
        var schema = "$.components.schemas.AssetAlarmPage";
        assertThat(JsonPath.<List<String>>read(openApi.body(), schema + ".required"))
                .containsExactlyInAnyOrder("subjectTypeCode", "subjectId", "items", "nextAfterId");
        assertThat(JsonPath.<String>read(openApi.body(), schema + ".properties.subjectId.type")).isEqualTo("string");
        verifyW4BLocalities(companies, network, routes, restrictedAccess, mapAccess);
    }

    private record W4BLocalityFixture(long pipelineId, List<Long> facilities, List<Long> segmentIds) {}

    private void verifyW4BLocalities(Companies companies, NetworkFixture network, RouteFixture routes,
            String restricted, String mapOnly) throws Exception {
        // Isolate the additional rows after all existing composition, graph and alarm assertions.
        LocalDate installed = LocalDate.of(2020, 1, 2);
        LocalDate commissioned = LocalDate.of(2021, 2, 3);
        LocalDate decommissioned = LocalDate.now(ZoneOffset.UTC).plusYears(2);
        LocalDate retired = decommissioned.plusYears(1);
        var fixture = new TransactionTemplate(transactions).execute(tx -> {
            var reference = entityManager.find(Pipeline.class, routes.pipelineIds().getFirst());
            var pipeline = routePipeline("W4B_LOCALITY_PIPE", reference.getPipelineSystem(), companies.first(),
                    reference, null, null, BigDecimal.valueOf(100));
            pipeline.recordLifecycle(installed, commissioned, decommissioned, retired);
            pipeline.reviseTechnical("DN500", null, null, null, BigDecimal.valueOf(100),
                    new BigDecimal("72.125"), BigDecimal.ZERO, new BigDecimal("65.25"), null,
                    new BigDecimal("1234.5"), new BigDecimal("1000.25"));

            var country = new Country("QWA", null, null, "W4B country");
            var inactiveCountry = new Country("QWB", null, null, "W4B inactive country");
            var state = new State("W4B_STATE", null, null, "W4B state", country);
            var inactiveState = new State("W4B_INACTIVE_STATE", null, null, "W4B inactive state", country);
            var countryState = new State("W4B_COUNTRY_STATE", null, null, "W4B country state", inactiveCountry);
            var district = new District("W4B_DISTRICT", null, null, "W4B district", state);
            var inactiveDistrict = new District("W4B_INACTIVE_DISTRICT", null, null, "W4B inactive district", state);
            var stateDistrict = new District("W4B_STATE_DISTRICT", null, null, "W4B state district", inactiveState);
            var countryDistrict = new District("W4B_COUNTRY_DISTRICT", null, null, "W4B country district", countryState);
            for (Object row : List.of(country, inactiveCountry, state, inactiveState, countryState,
                    district, inactiveDistrict, stateDistrict, countryDistrict)) entityManager.persist(row);
            var shared = new Locality("W4B_TOWN_0", "مدينة صفر", "Ville zéro", "Town zero", district);
            entityManager.persist(shared);
            var station = entityManager.find(Facility.class, network.station());
            var type = station.getFacilityType();
            var status = station.getAssetStatus();
            var ids = new ArrayList<Long>();
            Long sharedLocation = null;
            // 51 distinct eligible locations; the first two share one locality, not a location.
            for (int i = 0; i < 51; i++) {
                Locality town = shared;
                if (i >= 2) {
                    town = new Locality("W4B_TOWN_" + i, i >= 4 ? "مدينة " + i : null,
                            i == 2 ? null : "Ville " + i, i == 3 ? null : "Town " + i, district);
                    entityManager.persist(town);
                }
                var point = new Location(null, null, "W4B point " + i, 35.0, 4.0, null, town);
                entityManager.persist(point);
                if (i == 0) sharedLocation = point.getId();
                ids.add(networkFacility("W4B_FAC_" + i, type, status, companies.first(), point.getId()).getId());
            }
            // Different facilities may share one recorded location ID.
            ids.add(networkFacility("W4B_SHARED_LOCATION", type, status, companies.first(), sharedLocation).getId());
            var unlinked = new Location(null, null, "W4B unlinked point", 35.0, 4.0, null, null);
            entityManager.persist(unlinked);
            ids.add(networkFacility("W4B_NO_LOCALITY", type, status, companies.first(), unlinked.getId()).getId());
            ids.add(networkFacility("W4B_NO_LOCATION", type, status, companies.first(), null).getId());
            ids.add(networkFacility("W4B_MISSING_LOCATION", type, status, companies.first(), Long.MAX_VALUE).getId());
            var inactiveTown = new Locality("W4B_INACTIVE_TOWN", null, null, "W4B hidden town", district);
            var districtTown = new Locality("W4B_DISTRICT_TOWN", null, null, "W4B hidden district", inactiveDistrict);
            var stateTown = new Locality("W4B_STATE_TOWN", null, null, "W4B hidden state", stateDistrict);
            var countryTown = new Locality("W4B_COUNTRY_TOWN", null, null, "W4B hidden country", countryDistrict);
            for (var town : List.of(inactiveTown, districtTown, stateTown, countryTown)) {
                entityManager.persist(town);
                var point = new Location(null, null, "W4B inactive point", 35.0, 4.0, null, town);
                entityManager.persist(point);
                ids.add(networkFacility("W4B_INACTIVE_" + ids.size(), type, status, companies.first(), point.getId()).getId());
            }
            inactiveTown.retire();
            inactiveDistrict.retire();
            inactiveState.retire();
            inactiveCountry.retire();

            var secretTown = new Locality("W4B_SECRET_TOWN", null, null, "W4B secret locality", district);
            entityManager.persist(secretTown);
            var secretPoint = new Location(null, null, "W4B secret point", 35.0, 4.0, null, secretTown);
            entityManager.persist(secretPoint);
            entityManager.find(Facility.class, network.foreignFacility()).assignLocation(secretPoint.getId());
            entityManager.find(Facility.class, network.retiredFacility()).assignLocation(secretPoint.getId());
            var segmentIds = new ArrayList<Long>();
            for (int i = 0; i < ids.size(); i++) {
                var segment = routeSegment("W4B_SEG_" + i, pipeline, i, i + 1, null, null);
                segment.changeEndpoints(ids.get(i), ids.getFirst());
                segmentIds.add(segment.getId());
            }
            // Reuse an admitted endpoint as departure and put all withheld IDs in arrival.
            for (long hidden : List.of(network.foreignFacility(), network.retiredFacility(), Long.MAX_VALUE)) {
                int i = segmentIds.size();
                var segment = routeSegment("W4B_HIDDEN_" + i, pipeline, i, i + 1, null, null);
                segment.changeEndpoints(ids.getFirst(), hidden);
                segmentIds.add(segment.getId());
            }
            return new W4BLocalityFixture(pipeline.getId(), List.copyOf(ids), List.copyOf(segmentIds));
        });

        String path = "/v1/workspace/network/pipelines/" + fixture.pipelineId() + "/geometry";
        assertNetworkDenied(get(path, mapOnly));
        assertProblem(get(path, null), 401, "AUTHENTICATION_REQUIRED");
        for (String language : List.of("en", "fr", "ar")) {
            var response = get(path + "?language=" + language, restricted);
            assertWorkspaceRead(response);
            assertThat(JsonPath.<Map<String, Object>>read(response.body(), "$.information"))
                    .containsEntry("installationDate", installed.toString())
                    .containsEntry("commissioningDate", commissioned.toString())
                    .containsEntry("decommissioningDate", decommissioned.toString())
                    .containsEntry("retirementDate", retired.toString())
                    .containsEntry("operatingMinPressureBarAbsolute", null)
                    .containsEntry("capacityUnitCode", "CUBIC_METRE_PER_HOUR");
            assertDecimal(response.body(), "$.information.designMaxPressureBarAbsolute", "72.125");
            assertDecimal(response.body(), "$.information.designMinPressureBarAbsolute", "0");
            assertDecimal(response.body(), "$.information.operatingMaxPressureBarAbsolute", "65.25");
            assertDecimal(response.body(), "$.information.designCapacity", "1234.5");
            assertDecimal(response.body(), "$.information.operatingCapacity", "1000.25");
            var expectedIds = fixture.segmentIds().stream().map(String::valueOf).toList();
            assertThat(JsonPath.<List<String>>read(response.body(), "$.segments[*].segmentId")).containsExactlyElementsOf(expectedIds);
            assertThat(JsonPath.<List<String>>read(response.body(), "$.segmentDetails[*].segmentId")).containsExactlyElementsOf(expectedIds);
            var details = JsonPath.<List<Map<String, Object>>>read(response.body(), "$.segmentDetails");
            assertThat(details).hasSize(expectedIds.size());
            String firstLabel = w4bLocalityLabel(0, language);
            for (int i = 0; i < details.size(); i++) {
                var row = details.get(i);
                assertThat(row).containsEntry("startChainageKm", i + ".000000")
                        .containsEntry("endChainageKm", (i + 1) + ".000000");
                if (i < fixture.facilities().size()) {
                    assertW4BEndpoint(row.get("departureFacility"), fixture.facilities().get(i),
                            w4bLocalityLabel(i, language));
                    assertW4BEndpoint(row.get("arrivalFacility"), fixture.facilities().getFirst(), firstLabel);
                } else {
                    assertW4BEndpoint(row.get("departureFacility"), fixture.facilities().getFirst(), firstLabel);
                    assertThat(row).containsEntry("arrivalFacility", null);
                }
            }
            assertThat(response.body()).doesNotContain("W4B secret", "W4B hidden", "W4B point", "W4B unlinked point",
                    "R06_FOREIGN_STATION", "R06_RETIRED_STATION", "9223372036854775807", "locationId", "localityId");
        }
    }

    private static String w4bLocalityLabel(int index, String language) {
        if (index == 0 || index == 1 || index == 51) {
            return switch (language) { case "fr" -> "Ville zéro"; case "ar" -> "مدينة صفر"; default -> "Town zero"; };
        }
        if (index == 2) return "Town 2"; // Requested FR/AR missing: EN fallback.
        if (index == 3) return "Ville 3"; // EN and AR missing: FR fallback.
        if (index >= 52) return null;
        return switch (language) { case "fr" -> "Ville " + index; case "ar" -> "مدينة " + index; default -> "Town " + index; };
    }

    private static void assertW4BEndpoint(Object endpoint, long id, String label) {
        assertThat(endpoint).isInstanceOf(Map.class);
        @SuppressWarnings("unchecked")
        var fields = (Map<String, Object>) endpoint;
        assertThat(fields).containsOnlyKeys("assetId", "code", "label", "graphicalSymbolRef", "localityLabel");
        assertThat(fields.get("assetId")).isEqualTo("facility:" + id);
        assertThat(fields.get("localityLabel")).isEqualTo(label);
    }

    @Test
    void serializesFirstCompanyAlarmReaderAppointmentAndRollsBackAuditFailure() throws Exception {
        var setup = mapCuratorSetup();
        long company = setup.companies().first();
        long first = createAccount(company, "alarm-first");
        long second = createAccount(company, "alarm-second");
        long foreign = createAccount(setup.companies().second(), "alarm-foreign");
        long managed = createAccount(company, "alarm-managed");
        long readerRole = createAlarmReaderRole(setup.token());
        long platformRole = createMapPlatformRole(setup.token(), "TEST_ALARM_PLATFORM", List.of("platform-role.read"));
        assertConfigured(post(platformGrants(managed), appointmentBody(platformRole), setup.token()), 201);
        String body = appointmentBody(readerRole);
        assertProblem(post(alarmAppointment(managed, company), body, setup.token()), 403, "ACCESS_DENIED");
        assertProblem(post(alarmAppointment(foreign, company), body, setup.token()), 403, "ACCESS_DENIED");
        assertProblem(post(alarmAppointment(setup.administrator(), company), body, setup.token()), 403, "ACCESS_DENIED");
        assertProblem(post(alarmAppointment(first, company), appointmentBody(platformRole), setup.token()),
                409, "ACCOUNT_OPERATION_REJECTED");
        jdbc.execute("CREATE TRIGGER hyflo_test_alarm_appointment_failure BEFORE INSERT ON T_20_02_02 FOR EACH ROW "
                + "SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT='synthetic appointment audit failure'");
        try {
            assertProblem(post(alarmAppointment(first, company), body, setup.token()), 503, "IDENTITY_UNAVAILABLE");
        } finally {
            jdbc.execute("DROP TRIGGER hyflo_test_alarm_appointment_failure");
        }
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM T_10_01_15 WHERE F_09=?", Long.class, readerRole)).isZero();
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM T_20_02_01 WHERE F_02='alarm-reader.initialize'", Long.class)).isZero();
        var appointFirst = client.sendAsync(postRequest(alarmAppointment(first, company), body, setup.token()),
                HttpResponse.BodyHandlers.ofString());
        var appointSecond = client.sendAsync(postRequest(alarmAppointment(second, company), body, setup.token()),
                HttpResponse.BodyHandlers.ofString());
        var firstReply = appointFirst.get(25, java.util.concurrent.TimeUnit.SECONDS);
        var secondReply = appointSecond.get(25, java.util.concurrent.TimeUnit.SECONDS);
        assertThat(List.of(firstReply.statusCode(), secondReply.statusCode())).containsExactlyInAnyOrder(201, 409);
        var winner = firstReply.statusCode() == 201 ? firstReply : secondReply;
        long userId = firstReply.statusCode() == 201 ? first : second;
        long grantId = JsonPath.<Number>read(winner.body(), "$.id").longValue();
        String correlation = jdbc.queryForObject("SELECT F_09 FROM T_20_02_01 WHERE F_02='alarm-reader.initialize' AND F_06=?",
                String.class, company);
        assertThat(correlation).matches("[0-9a-f-]{36}");
        assertThat(jdbc.queryForList("""
                SELECT CONCAT(d.F_01, '=', d.F_03) FROM T_20_02_01 e JOIN T_20_02_02 d ON d.F_05=e.F_00
                WHERE e.F_01='identity' AND e.F_02='alarm-reader.initialize' AND e.F_04='identity'
                  AND e.F_05='CompanyAlarmReaderAppointment' AND e.F_06=? AND e.F_07='SUCCESS' AND e.F_09=? AND e.F_10=?
                """, String.class, company, correlation, setup.administrator()))
                .containsExactlyInAnyOrder("companyId=" + company, "userId=" + userId, "grantId=" + grantId,
                        "roleId=" + readerRole, "reason=Synthetic curator appointment");
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM T_10_01_15 WHERE F_09=?", Long.class, readerRole)).isEqualTo(1L);
        assertConfigured(post(alarmGrants(userId) + "/" + grantId + "/revoke?companyId=" + company, "", setup.token()), 204);
        assertProblem(post(alarmAppointment(first == userId ? second : first, company), body, setup.token()),
                409, "ACCOUNT_OPERATION_REJECTED");
    }

    private long createAlarmReaderRole(String access) throws Exception {
        var response = post("/v1/platform/roles", """
                {"code":"P105_ALARM_READER","displayName":"Synthetic alarm reader","platformRole":false,"reason":"Test role"}
                """, access);
        assertConfigured(response, 201);
        long role = JsonPath.<Number>read(response.body(), "$.id").longValue();
        long permission = jdbc.queryForObject("SELECT F_00 FROM T_10_01_09 WHERE F_01='alarm.read'", Long.class);
        assertConfigured(post("/v1/platform/roles/" + role + "/permissions/" + permission + "/associate",
                "{\"reason\":\"Test alarm reader bundle\"}", access), 204);
        return role;
    }

    private static String alarmGrants(long userId) {
        return "/v1/identity/users/" + userId + "/role-grants";
    }

    private static String alarmAppointment(long userId, long companyId) {
        return alarmGrants(userId) + "/alarm-reader-initialize?companyId=" + companyId;
    }

    private record CompositionTail(long child, long installation) {}

    private CompositionTail assetCompositionRows(Companies companies, long stationId) {
        var station = entityManager.find(Facility.class, stationId);
        var type = new EquipmentType("P105_PUMP", null, "Pompe", "Pump", true);
        entityManager.persist(type);
        var model = new EquipmentModel("P105_MODEL", "Synthetic pump model", "MOD-P105", null, 1L, type);
        entityManager.persist(model);
        LocalDate today = LocalDate.now(ZoneOffset.UTC);
        var childStatus = station.getAssetStatus();
        Facility child = null;
        EquipmentInstallation installation = null;
        for (int i = 0; i < 56; i++) {
            boolean foreign = i == 0;
            boolean future = i == 1;
            boolean ended = i == 2;
            boolean nested = i == 3;
            boolean equipmentRetired = i == 4;
            long owner = foreign ? companies.second() : companies.first();
            var start = future ? today.plusDays(1) : today.minusDays(2);
            var end = ended ? today.minusDays(1) : null;
            var row = new Facility("P105_CHILD_" + i, "Synthetic child " + i, null, start, null, null, equipmentRetired ? today.minusDays(1) : end,
                    null, owner, null, null, station.getFacilityType(), childStatus, nested ? child : station);
            entityManager.persist(row);
            var equipment = new Equipment("P105_EQUIPMENT_" + i, "Synthetic pump " + i, null, null,
                    today.minusDays(10), null, equipmentRetired ? today.minusDays(1) : null, owner, model, childStatus);
            entityManager.persist(equipment);
            var placement = new EquipmentInstallation(start, null, end, null, null, null, equipment, nested ? child : station);
            entityManager.persist(placement);
            if (i >= 5) {
                child = row;
                installation = placement;
            } else if (i == 2) {
                child = row;
            }
        }
        return new CompositionTail(child.getId(), installation.getId());
    }

    private void recordWorkspaceAlarms(Companies companies, NetworkFixture network, RouteFixture routes) {
        var type = new AlarmClassification("TYPE", "PROCESS", null, "Procédé", "Process", null, null, true);
        var severity = new AlarmClassification("SEVERITY", "SERIOUS", null, "Grave", "Serious", null, 2, true);
        var open = new AlarmClassification("STATUS", "RAISED", null, "Levée", "Raised", null, null, true);
        var closed = new AlarmClassification("STATUS", "CLOSED", null, "Clôturée", "Closed", null, null, true);
        for (var value : List.of(type, severity, open, closed)) entityManager.persist(value);
        var evidence = entityManager.find(TopologyRevision.class, network.revision());
        Instant raised = network.publishedAt().plusSeconds(10);
        var outside = new TopologyRevision(1, "a".repeat(64), raised.minusSeconds(5), evidence.getSnapshotFileId(),
                1L, evidence.getPublishedByActorId(), entityManager.find(PipelineSystem.class, network.foreign()));
        entityManager.persist(outside);
        long pipelineId = routes.pipelineIds().getFirst();
        workspaceAlarm("P105_SECRET_OWNER", companies.second(), "PIPELINE", pipelineId, network.revision(), raised, type, severity);
        workspaceAlarm("P105_SECRET_REVISION", companies.first(), "PIPELINE", pipelineId, outside.getId(), raised, type, severity);
        workspaceAlarm("P105_SECRET_SEGMENT", companies.first(), "PIPELINE_SEGMENT", pipelineId, network.revision(), raised, type, severity);
        workspaceAlarm("P105_SECRET_SYSTEM", companies.first(), "PIPELINE_SYSTEM", pipelineId, network.revision(), raised, type, severity);
        workspaceAlarm("P105_SECRET_EQUIPMENT", companies.first(), "EQUIPMENT", pipelineId, network.revision(), raised, type, severity);
        workspaceAlarm("P105_FACILITY", companies.first(), "FACILITY", network.station(), network.revision(), raised, type, severity);
        workspaceAlarm("P104E03_SEGMENT_FACILITY", companies.first(), "FACILITY", network.siblingFacility(),
                network.revision(), raised, type, severity);
        workspaceAlarm("P104E03_OUTSIDE_REVISION", companies.first(), "FACILITY", network.siblingFacility(),
                outside.getId(), raised, type, severity);
        for (int i = 0; i <= 50; i++) {
            var alarm = workspaceAlarm("P105_ALARM_" + i, companies.first(), "PIPELINE", pipelineId,
                    network.revision(), raised, type, severity);
            if (i == 0) {
                entityManager.persist(new AlarmLifecycleEvent(1, "RAISED", raised.plusSeconds(2), null, null, open, alarm));
                entityManager.persist(new AlarmLifecycleEvent(2, "CLOSED", raised.plusSeconds(1), null,
                        evidence.getPublishedByActorId(), closed, alarm));
            }
        }
    }

    private Alarm workspaceAlarm(String code, long owner, String subject, long subjectId, long revision, Instant raised,
            AlarmClassification type, AlarmClassification severity) {
        var alarm = new Alarm(code, "Recorded synthetic alarm", null, "MONITORING", code, raised, raised,
                "synthetic-alarm-evidence", owner, 1L, null, revision, subject, subjectId, type, severity);
        entityManager.persist(alarm);
        return alarm;
    }

    @Test
    void managesAuthorizedOrganizationAndSharedPositions() throws Exception {
        var setup = mapCuratorSetup();
        var company = "?companyId=" + setup.companies().first();
        String units = "/v1/organization/units";
        String employees = "/v1/organization/employees";
        String positions = "/v1/platform/positions";
        assertConfigured(post("/v1/platform/capabilities/reconcile", "{\"reason\":\"Organization test setup\"}", setup.token()), 200);
        long orgUser = createAccount(setup.companies().first(), "org-manager");
        long positionUser = createAccount(setup.companies().first(), "pos-manager");
        long organizationRole = managementRole(setup.token(), false);
        long positionRole = managementRole(setup.token(), true);
        String org = login("org-manager");
        String pos = login("pos-manager");
        assertProblem(get(units + company, org), 403, "ACCESS_DENIED");
        assertProblem(get(positions, pos), 403, "ACCESS_DENIED");
        assertProblem(post(alarmGrants(orgUser) + company, grantBody(organizationRole,
                Instant.now().truncatedTo(java.time.temporal.ChronoUnit.SECONDS).plusSeconds(1200)), setup.token()), 403, "ACCESS_DENIED");
        assertConfigured(post(organizationAppointment(orgUser, company), appointmentBody(organizationRole), setup.token()), 201);
        assertConfigured(post(positionAppointment(positionUser), appointmentBody(positionRole), setup.token()), 201);

        // Give only the synthetic HUMAN grantor source authority for ordinary exact-role delegation.
        // Both recipients receive their grants through the real authorized HTTP operation.
        long readerUser = createAccount(setup.companies().first(), "org-reader");
        long[] delegation = new TransactionTemplate(transactions).execute(tx -> {
            User administrator = entityManager.find(User.class, setup.administrator());
            Role readerRole = role("P106_READER", permission("organization.read"));
            Instant start = Instant.now().minusSeconds(5);
            Instant end = start.plusSeconds(3600);
            grant(administrator, readerRole, AuthorizationScope.global(setup.companies().first()), start, end, administrator);
            grant(administrator, entityManager.find(Role.class, organizationRole),
                    AuthorizationScope.global(setup.companies().first()), start, end, administrator);
            var serviceType = entityManager.createQuery("select t from UserType t where t.code='SERVICE'", UserType.class)
                    .getSingleResult();
            var service = new User(administrator.getIdentityProvider(), "org-service", "org-service@example.invalid",
                    null, setup.companies().first(), status("PENDING"), serviceType);
            entityManager.persist(service);
            var credential = new LocalCredential(service, encoder.encode(PASSWORD), Instant.now());
            entityManager.persist(credential);
            service.activate(credential, status("ACTIVE"));
            entityManager.flush();
            return new long[]{readerRole.getId(), service.getId()};
        });
        Instant delegationEnd = Instant.now().truncatedTo(java.time.temporal.ChronoUnit.SECONDS).plusSeconds(1200);
        assertConfigured(post(alarmGrants(readerUser) + company, grantBody(delegation[0], delegationEnd), setup.token()), 201);
        assertConfigured(post(alarmGrants(delegation[1]) + company, grantBody(organizationRole, delegationEnd), setup.token()), 201);
        String reader = login("org-reader");
        String service = login("org-service");
        assertCodes(get(permissions(setup.companies().first()), reader), setup.companies().first(), List.of("organization.read"));
        assertCodes(get(permissions(setup.companies().first()), service), setup.companies().first(),
                List.of("organization.manage", "organization.read"));
        assertConfigured(get(units + company, reader), 200);
        assertProblem(get(units + company, service), 403, "ACCESS_DENIED");
        assertProblem(get(positions, org), 403, "ACCESS_DENIED");
        assertProblem(get(units + company, pos), 403, "ACCESS_DENIED");
        var refs = organizationCatalogs();
        String positionBody = "{\"code\":\"P106_ENGINEER\",\"titleEn\":\"Engineer\",\"positionLevelId\":"
                + refs.level() + ",\"reason\":\"Create position\"}";
        long position = responseId(post(positions, positionBody, pos), 201);
        assertThat(post(positions, positionBody, pos).statusCode()).isEqualTo(409);
        assertConfigured(putOrganization(positions + "/" + position,
                "{\"titleFr\":\"Ingénieur\",\"positionLevelId\":" + refs.level() + ",\"reason\":\"Amend position\"}", pos), 200);
        String unitBody = "{\"code\":\"P106_DIV\",\"nameEn\":\"Operations\",\"typeId\":" + refs.unitType()
                + ",\"statusId\":" + refs.unitStatus() + ",\"parentId\":%s,\"reason\":\"Create unit\"}";
        assertProblem(post(units + company, unitBody.formatted(setup.companies().second()), org), 403, "ACCESS_DENIED");
        assertProblem(post(units + company, unitBody.formatted(setup.companies().first()), reader), 403, "ACCESS_DENIED");
        assertProblem(post(units + company, unitBody.formatted(setup.companies().first()), service), 403, "ACCESS_DENIED");
        long child = responseId(post(units + company, unitBody.formatted(setup.companies().first()), org), 201);
        assertConfigured(putOrganization(units + "/" + child + company,
                "{\"nameFr\":\"Exploitation\",\"reason\":\"Rename unit\"}", org), 200);
        var listed = get(units + company + "&search=P106_", org);
        assertConfigured(listed, 200);
        assertThat(JsonPath.<List<String>>read(listed.body(), "$.items[*].code")).containsExactly("P106_DIV");
        var lookup = client.send(HttpRequest.newBuilder(uri("/v1/organization/lookups/position-levels" + company))
                .header("Authorization", "Bearer " + org).header("Accept-Language", "fr").GET().build(),
                HttpResponse.BodyHandlers.ofString());
        assertConfigured(lookup, 200);
        assertThat(JsonPath.<List<String>>read(lookup.body(), "$.items[*].label")).containsExactly("Ingénieur");
        assertProblem(get(units + "/" + setup.companies().second() + company, org), 403, "ACCESS_DENIED");

        var day = LocalDate.now(ZoneOffset.UTC);
        var geo = partyData();
        String personal = """
                {"birthDate":"1990-04-12","birthPlaceAr":"مدينة","birthPlaceLt":"Synthetic town",
                 "addressAr":"عنوان","addressLt":"Private street","birthLocalityId":%d,
                 "addressLocalityId":%d,"nationalityCountryId":%d}
                """.formatted(geo.town(), geo.town(), geo.other());
        String create = employeeBody("P106-A", child, position, refs, day)
                .replace("\"reason\"", "\"personalDetails\":" + personal + ",\"reason\"");
        long employee = responseId(post(employees + company, create, org), 201);
        String employeePath = employees + "/" + employee;
        String details = employeePath + "/personal-details" + company;
        String catalogs = "/v1/organization/lookups/";
        for (var path : List.of(details, catalogs + "countries" + company, catalogs + "localities" + company)) {
            assertProblem(get(path, null), 401, "AUTHENTICATION_REQUIRED");
            for (String actor : List.of(reader, service, pos))
                assertProblem(get(path, actor), 403, "ACCESS_DENIED");
            assertProblem(get(path.replace(company, "?companyId=" + setup.companies().second()), org), 403, "ACCESS_DENIED");
        }
        var read = get(details, org);
        assertConfigured(read, 200);
        assertThat(JsonPath.<Map<String, Object>>read(read.body(), "$"))
                .containsAllEntriesOf(JsonPath.<Map<String, Object>>read(personal, "$"))
                .containsOnlyKeys("employeeId", "birthDate", "birthPlaceAr", "birthPlaceLt", "addressAr", "addressLt",
                        "birthLocalityId", "addressLocalityId", "nationalityCountryId");
        assertThat(get(catalogs + "countries" + company, org).body()).contains("Other", "XXX");
        assertThat(get(catalogs + "localities" + company, org).body()).contains("Town", "SYN_TOWN");
        assertThat(get(catalogs + "localities" + company + "&afterId=" + geo.town(), org).body()).doesNotContain("SYN_TOWN");
        verifyOrganizationGeography(catalogs, company, org, reader, service, pos, setup.companies().second());
        for (String token : List.of(org, reader)) {
            for (String path : List.of(employees + company, employeePath + company)) {
                var directory = get(path, token);
                assertConfigured(directory, 200);
                assertThat(directory.body()).doesNotContain("birth", "addressLt", "nationalityCountryId", "Private street");
            }
        }
        String update = """
                {"firstNameLt":"Edited","lastNameLt":"Employee","employeeTypeId":%d,"personalDetails":%s,"reason":"Review"}
                """;
        jdbc.update("UPDATE T_10_02_09 SET F_18=818 WHERE F_00=?", employee);
        String edit = personal.replace("Private street", "Revised street");
        assertThat(putOrganization(employeePath + company, update.formatted(refs.employeeType(), edit)
                .replace("Review", "Moved to Revised street"), org).statusCode()).isEqualTo(400);
        assertConfigured(putOrganization(employeePath + company, update.formatted(refs.employeeType(), edit), org), 200);
        assertThat(get(details, org).body()).contains("Revised street");
        for (String invalid : List.of("{\"birthDate\":\"" + day + "\"}", "{\"addressLocalityId\":0}",
                "{\"addressLt\":\"" + "x".repeat(256) + "\"}"))
            assertThat(putOrganization(employeePath + company, update.formatted(refs.employeeType(), invalid), org).statusCode()).isEqualTo(400);
        assertThat(putOrganization(employeePath + company, update.formatted(refs.employeeType(),
                "{\"nationalityCountryId\":9999999}"), org).statusCode()).isEqualTo(409);
        assertThat(get(details, org).body()).contains("Revised street");
        assertThat(post(employees + company, employeeBody("P106-A", child, position, refs, day), org).statusCode()).isEqualTo(409);
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM T_10_02_09 WHERE F_01='P106-A'", Long.class)).isEqualTo(1L);
        for (String protectedPath : List.of(units + "/" + child, employees, employees + "/" + employee,
                employees + "/" + employee + "/assignments", "/v1/organization/positions",
                "/v1/organization/lookups/position-levels")) {
            var denied = get(protectedPath + company, service);
            assertProblem(denied, 403, "ACCESS_DENIED");
            assertThat(denied.body()).doesNotContain("items", "P106-A", "P106_DIV", "employeeNumber", "positionId");
        }
        assertProblem(post(employees + company, employeeBody("P106-DENIED", child, position, refs, day), service), 403, "ACCESS_DENIED");
        assertConfigured(get(employees + "/" + employee + company, reader), 200);
        var history = get(employees + "/" + employee + "/assignments" + company, org);
        assertConfigured(history, 200);
        assertThat(JsonPath.<List<?>>read(history.body(), "$.items")).hasSize(1);
        assertThat(post(positions + "/" + position + "/deactivate", "{\"reason\":\"Still occupied\"}", pos).statusCode())
                .isEqualTo(409);
        assertConfigured(putOrganization(employees + "/" + employee + company,
                "{\"firstNameLt\":\"Amended\",\"lastNameLt\":\"Employee\",\"employeeTypeId\":" + refs.employeeType()
                        + ",\"reason\":\"Amend employee\"}", org), 200);
        assertThat(post(employees + "/" + employee + "/terminate" + company, "{\"reason\":\"New hire\"}", org).statusCode())
                .isEqualTo(409);
        assertThat(get(details, org).body()).contains("Revised street");
        new TransactionTemplate(transactions).executeWithoutResult(tx -> entityManager.find(Locality.class, geo.town()).retire());
        assertThat(get(catalogs + "localities" + company, org).body()).doesNotContain("SYN_TOWN");
        assertConfigured(putOrganization(employeePath + company, update.formatted(refs.employeeType(), edit), org), 200);
        assertConfigured(putOrganization(employeePath + company, update.formatted(refs.employeeType(), "null"), org), 200);
        assertThat(get(details, org).body()).contains("Revised street");
        assertConfigured(putOrganization(employeePath + company, update.formatted(refs.employeeType(), "{}"), org), 200);
        assertThat(putOrganization(employeePath + company, update.formatted(refs.employeeType(), edit), org).statusCode()).isEqualTo(409);
        assertThat(get(details, org).body()).doesNotContain("Revised street", "Synthetic town", "1990-04-12");
        assertThat(jdbc.queryForObject("SELECT F_18 FROM T_10_02_09 WHERE F_00=?", Long.class, employee)).isEqualTo(818L);
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM T_20_02_02 WHERE F_01='personalDetails' AND F_04=TRUE "
                + "AND F_02 IS NULL AND F_03 IS NULL", Long.class)).isPositive();
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM T_20_02_02 WHERE CONCAT_WS(' ',F_02,F_03) "
                + "REGEXP 'Private street|Revised street|Synthetic town|1990-04-12'", Long.class)).isZero();

        long inactive = jdbc.queryForObject("SELECT F_00 FROM T_10_02_05 WHERE F_01='INACTIVE'", Long.class);
        long active = jdbc.queryForObject("SELECT F_00 FROM T_10_02_05 WHERE F_01='ACTIVE'", Long.class);
        String statusEdit = """
                {"titleEn":"Updated","positionLevelId":%d,"statusId":%d,"reason":"Review"}
                """;
        String occupied = positions + "/" + position;
        assertConfigured(putOrganization(occupied, statusEdit.formatted(refs.level(), active), pos), 200);
        assertThat(putOrganization(occupied, statusEdit.formatted(refs.level(), inactive), pos).statusCode()).isEqualTo(409);
        String initial = positionBody.replace("P106_ENGINEER", "P106_IDLE")
                .replace("\"reason\"", "\"statusId\":" + inactive + ",\"reason\"");
        long idle = responseId(post(positions, initial, pos), 201);
        assertThat(JsonPath.<Number>read(get(positions + "/" + idle, pos).body(), "$.statusId").longValue()).isEqualTo(inactive);
        assertThat(putOrganization(positions + "/" + idle, statusEdit.formatted(refs.level(), active), pos).statusCode()).isEqualTo(409);
        long free = responseId(post(positions, positionBody.replace("P106_ENGINEER", "P106_AVAILABLE"), pos), 201);
        assertConfigured(putOrganization(positions + "/" + free, statusEdit.formatted(refs.level(), inactive), pos), 200);
        assertThat(get(positions + "/" + free, pos).body()).contains("INACTIVE");

        long root = setup.companies().first();
        long off = jdbc.queryForObject("SELECT F_00 FROM T_10_02_06 WHERE F_01='INACTIVE'", Long.class);
        String disable = unitChange(refs.unitType(), off);
        assertThat(putOrganization(units + "/" + child + company, disable, org).statusCode()).isEqualTo(409);
        String leaf = units + "/" + responseId(post(units + company,
                unitBody.replace("P106_DIV", "W6_LEAF").formatted(root), org), 201) + company;
        long replacement = new TransactionTemplate(transactions).execute(tx -> {
            var type = new OrganizationUnitType("W6_TEAM", null, null, "Team");
            entityManager.persist(type);
            return type.getId();
        });
        assertThat(putOrganization(units + "/" + root + company, unitChange(replacement, refs.unitStatus()), org).statusCode()).isEqualTo(409);
        for (String code : List.of("COMPANY", "RETIRED_TYPE")) {
            long type = jdbc.queryForObject("SELECT F_00 FROM T_10_02_01 WHERE F_01=?", Long.class, code);
            assertThat(putOrganization(leaf, unitChange(type, refs.unitStatus()), org).statusCode()).isEqualTo(409);
        }
        assertThat(putOrganization(leaf, unitChange(9999999, refs.unitStatus()), org).statusCode()).isEqualTo(409);
        assertConfigured(putOrganization(leaf, unitChange(replacement, refs.unitStatus()), org), 200);
        assertThat(get(leaf, org).body()).contains("W6_TEAM");
        assertConfigured(putOrganization(leaf, unitChange(replacement, off), org), 200);
        assertThat(JsonPath.<Number>read(get(leaf, org).body(), "$.statusId").longValue()).isEqualTo(off);
        assertThat(putOrganization(leaf, unitChange(replacement, refs.unitStatus()), org).statusCode()).isEqualTo(409);
        long prior = priorEmployee("P106-PRIOR", setup.companies().first(), position, refs, day.minusDays(5));
        long foreign = priorEmployee("P106-FOREIGN", setup.companies().second(), position, refs, day.minusDays(5));
        assertProblem(get(employees + "/" + foreign + company, org), 403, "ACCESS_DENIED");
        assertProblem(get(employees + "/" + foreign + "/personal-details" + company, org), 403, "ACCESS_DENIED");
        var companyEmployees = get(employees + company + "&search=P106-", org);
        assertConfigured(companyEmployees, 200);
        assertThat(JsonPath.<List<String>>read(companyEmployees.body(), "$.items[*].employeeNumber"))
                .containsExactlyInAnyOrder("P106-A", "P106-PRIOR");
        String transferPath = employees + "/" + prior + "/assignments/transfer" + company;
        String transferBody = """
                {"unitId":%s,"positionId":%s,"assignmentTypeId":%s,"effectiveOn":"%s","reason":"Transfer"}
                """;
        assertThat(post(transferPath, transferBody.formatted(setup.companies().first(), position,
                refs.assignmentType(), day.minusDays(1)), org).statusCode()).isEqualTo(400);
        assertConfigured(post(transferPath, transferBody.formatted(setup.companies().first(), position,
                refs.assignmentType(), day.plusDays(1)), org), 201);
        assertThat(post(transferPath, transferBody.formatted(setup.companies().first(), position,
                refs.assignmentType(), day.plusDays(1)), org).statusCode()).isEqualTo(409);
        history = get(employees + "/" + prior + "/assignments" + company, org);
        assertThat(JsonPath.<List<String>>read(history.body(), "$.items[*].statusCode")).containsExactly("ENDED", "ACTIVE");

        long vacant = responseId(post(positions, positionBody.replace("P106_ENGINEER", "P106_VACANT"), pos), 201);
        long departing = priorEmployee("P106-END", setup.companies().first(), vacant, refs, day.minusDays(5));
        String terminate = employees + "/" + departing + "/terminate" + company;
        String termination = "{\"reason\":\"Terminate employment\"}";
        new TransactionTemplate(transactions).executeWithoutResult(tx ->
                entityManager.find(User.class, orgUser).linkEmployee(departing));
        assertThat(post(terminate, termination, org).statusCode()).isEqualTo(409);
        new TransactionTemplate(transactions).executeWithoutResult(tx ->
                entityManager.find(User.class, orgUser).unlinkEmployee());
        assertConfigured(post(terminate, termination, org), 200);
        assertConfigured(post(positions + "/" + vacant + "/deactivate", "{\"reason\":\"Close vacant position\"}", pos), 200);
        assertThat(post(employees + company, employeeBody("P106-INACTIVE", child, vacant, refs, day), org).statusCode()).isEqualTo(409);
        assertProblem(get("/v1/organization/lookups/unlisted" + company, org), 403, "ACCESS_DENIED");
        assertProblem(client.send(HttpRequest.newBuilder(uri(employees + "/" + employee + company))
                .header("Authorization", "Bearer " + org).DELETE().build(), HttpResponse.BodyHandlers.ofString()),
                403, "ACCESS_DENIED");
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM T_20_02_01 WHERE F_02='employee.terminate' AND F_06=?",
                Long.class, departing)).isEqualTo(1L);
        var api = get("/api-docs", org);
        assertThat(api.statusCode()).isEqualTo(200);
        assertThat(JsonPath.<Map<String, Object>>read(api.body(), "$.paths")).containsKeys(units, employees,
                "/v1/organization/employees/{employeeId}/assignments/transfer", "/v1/platform/positions/{positionId}/deactivate");
        for (var contract : Map.of(
                units, List.of("UnitCreate", "Unit"),
                employees, List.of("EmployeeCreate", "EmployeeRecord"),
                "/v1/organization/employees/{employeeId}/assignments/transfer", List.of("AssignmentTransfer", "Assignment"),
                positions, List.of("PositionCreate", "PositionRecord"),
                "/v1/platform/positions/{positionId}/deactivate", List.of("PositionDeactivate", "PositionRecord")
        ).entrySet()) {
            String operation = "$.paths['" + contract.getKey() + "'].post";
            assertThat(JsonPath.<String>read(api.body(), operation + ".requestBody.content['application/json'].schema['$ref']"))
                    .endsWith("/" + contract.getValue().getFirst());
            String status = contract.getKey().endsWith("/deactivate") ? "200" : "201";
            assertThat(JsonPath.<Map<String, Object>>read(api.body(), operation + ".responses['" + status + "'].content"))
                    .values().anySatisfy(schema -> assertThat(schema.toString()).contains("#/components/schemas/" + contract.getValue().getLast()));
        }
        assertThat(JsonPath.<Map<String, Object>>read(api.body(), "$.components.schemas.EmployeeCreate.properties"))
                .containsKeys("employeeNumber", "hiredOn", "unitId", "positionId", "assignmentTypeId", "reason");
        assertThat(JsonPath.<Map<String, Object>>read(api.body(), "$.components.schemas.EmployeeRecord.properties"))
                .containsKeys("id", "employeeNumber", "statusCode", "employmentEndsOn")
                .doesNotContainKeys("passwordHash", "birthDate", "pictureFileId");
        assertThat(JsonPath.<Map<String, Object>>read(api.body(), "$.paths")).containsKeys(
                employees + "/{employeeId}/personal-details", catalogs + "{catalog}");
        var geographyParameters = JsonPath.<List<String>>read(api.body(),
                "$.paths['/v1/organization/lookups/{catalog}'].get.parameters[*].name");
        assertThat(geographyParameters).contains("search", "stateId", "districtId", "selectedId", "afterId");
        var schemas = JsonPath.<Map<String, Map<String, Object>>>read(api.body(), "$.components.schemas");
        for (String lookupPath : List.of("/v1/organization/lookups/{catalog}", "/v1/platform/positions/lookups/{catalog}")) {
            assertThat(JsonPath.<Map<String, Object>>read(api.body(),
                    "$.paths['" + lookupPath + "'].get.responses['200'].content"))
                    .values().anySatisfy(schema -> assertThat(schema.toString())
                            .contains("#/components/schemas/OrganizationLookupEntryPage"));
        }
        assertThat(JsonPath.<String>read(api.body(),
                "$.components.schemas.OrganizationLookupEntryPage.properties.items.items['$ref']"))
                .isEqualTo("#/components/schemas/OrganizationLookupEntry");
        assertThat(JsonPath.<Map<String, Object>>read(api.body(),
                "$.components.schemas.OrganizationLookupEntry.properties"))
                .containsKeys("id", "code", "label", "active", "countryId", "countryLabel",
                        "stateId", "stateLabel", "districtId", "districtLabel")
                .doesNotContainKeys("equipmentTypeId", "manufacturerPartyId", "modelNumber", "pipelineId");
        assertThat(schemas.get("OrganizationLookupEntry").getOrDefault("required", List.of()).toString())
                .doesNotContain("countryId", "countryLabel", "stateId", "stateLabel", "districtId", "districtLabel");
        for (var name : List.of("PersonalDetails", "EmployeePersonalDetails")) {
            assertThat(schemas.get(name).get("properties").toString()).contains("birthDate", "birthPlaceAr", "birthPlaceLt",
                    "addressAr", "addressLt", "birthLocalityId", "addressLocalityId", "nationalityCountryId")
                    .doesNotContain("pictureFileId", "storageKey");
        }
        for (var name : List.of("EmployeeCreate", "EmployeeAmend", "UnitAmend", "PositionCreate", "PositionAmend")) {
            String optional = name.startsWith("Employee") ? "personalDetails" : "statusId";
            assertThat(schemas.get(name).get("properties").toString()).contains(optional).doesNotContain("pictureFileId");
            assertThat(schemas.get(name).getOrDefault("required", List.of()).toString()).doesNotContain(optional, "typeId");
        }
        long roleGrant = jdbc.queryForObject("SELECT F_00 FROM T_10_01_15 WHERE F_08=? AND F_09=?", Long.class,
                orgUser, organizationRole);
        assertConfigured(post(alarmGrants(orgUser) + "/" + roleGrant + "/revoke" + company, "", setup.token()), 204);
        assertProblem(get(units + company, org), 403, "ACCESS_DENIED");
        assertProblem(get(details, org), 403, "ACCESS_DENIED");
        for (String catalog : List.of("countries", "states", "districts", "localities"))
            assertProblem(get(catalogs + catalog + company, org), 403, "ACCESS_DENIED");
    }

    private void verifyOrganizationGeography(String catalogs, String company, String org, String reader,
            String service, String pos, long foreignCompany) throws Exception {
        var fixture = new TransactionTemplate(transactions).execute(tx -> {
            var country = new Country("QFA", null, "Pays W6F", "W6F country");
            var other = new Country("QFB", null, null, "W6F other country");
            var retiredCountry = new Country("QFC", null, null, "W6F retired country");
            for (var row : List.of(country, other, retiredCountry)) entityManager.persist(row);
            retiredCountry.retire();
            var state = new State("W6F_STATE", null, "Région W6F", "W6F Region", country);
            var sibling = new State("W6F_OTHER_STATE", null, null, "W6F Region", other);
            var retiredState = new State("W6F_OLD_STATE", null, null, "Retired state", country);
            var hiddenState = new State("W6F_HIDDEN_STATE", null, null, "Hidden state", retiredCountry);
            var emptyState = new State("W6F_EMPTY_STATE", null, null, "Empty state", country);
            for (var row : List.of(state, sibling, retiredState, hiddenState, emptyState)) entityManager.persist(row);
            retiredState.retire();
            var district = new District("W6F_DIST", null, null, "W6F district", state);
            var otherDistrict = new District("W6F_OTHER_DIST", null, null, "Other district", sibling);
            var retiredDistrict = new District("W6F_OLD_DIST", null, null, "Retired district", state);
            var hiddenDistrict = new District("W6F_HIDDEN_DIST", null, null, "Hidden district", retiredState);
            var countryHiddenDistrict = new District("W6F_COUNTRY_HIDDEN_DIST", null, null, "Hidden country district", hiddenState);
            for (var row : List.of(district, otherDistrict, retiredDistrict, hiddenDistrict, countryHiddenDistrict)) entityManager.persist(row);
            retiredDistrict.retire();
            var ids = new java.util.ArrayList<Long>();
            for (int i = 0; i < 102; i++) {
                var town = new Locality("W6F_TOWN_" + i, null, "Ville W6F " + i, "W6F town " + i, district);
                entityManager.persist(town);
                ids.add(town.getId());
            }
            var literal = new Locality("W6F_LITERAL", null, null, "W6F%_! literal", district);
            entityManager.persist(new Locality("W6F_DECOY_PERCENT", null, null, "W6Fabc_! decoy", district));
            entityManager.persist(new Locality("W6F_DECOY_UNDERSCORE", null, null, "W6F%X! decoy", district));
            var siblingTown = new Locality("W6F_SIBLING", null, null, "Sibling town", otherDistrict);
            var retiredTown = new Locality("W6F_OLD_TOWN", null, null, "Retired town", district);
            var hiddenTown = new Locality("W6F_HIDDEN_TOWN", null, null, "Hidden town", retiredDistrict);
            var stateHiddenTown = new Locality("W6F_STATE_HIDDEN_TOWN", null, null, "Hidden state town", hiddenDistrict);
            var countryHiddenTown = new Locality("W6F_COUNTRY_HIDDEN_TOWN", null, null, "Hidden country town", countryHiddenDistrict);
            for (var row : List.of(literal, siblingTown, retiredTown, hiddenTown, stateHiddenTown, countryHiddenTown)) entityManager.persist(row);
            retiredTown.retire();
            return new OrganizationGeographyFixture(country.getId(), other.getId(), retiredCountry.getId(), state.getId(),
                    sibling.getId(), retiredState.getId(), hiddenState.getId(), emptyState.getId(), district.getId(),
                    otherDistrict.getId(), retiredDistrict.getId(), hiddenDistrict.getId(), literal.getId(), siblingTown.getId(),
                    retiredTown.getId(), hiddenTown.getId(), stateHiddenTown.getId(), countryHiddenTown.getId(), List.copyOf(ids));
        });
        String countries = catalogs + "countries" + company;
        String states = catalogs + "states" + company;
        String districts = catalogs + "districts" + company;
        String towns = catalogs + "localities" + company;
        for (String path : List.of(countries, states, districts + "&stateId=" + fixture.state(), towns + "&districtId=" + fixture.district())) {
            assertProblem(get(path, null), 401, "AUTHENTICATION_REQUIRED");
            for (String token : List.of(reader, service, pos))
                assertProblem(get(path, token), 403, "ACCESS_DENIED");
            assertProblem(get(path.replace(company, "?companyId=" + foreignCompany), org), 403, "ACCESS_DENIED");
        }
        assertProblem(get(districts, reader), 403, "ACCESS_DENIED");
        assertProblem(get(towns + "&districtId=-1", reader), 403, "ACCESS_DENIED");
        assertProblem(get("/v1/platform/positions/lookups/states", pos), 403, "ACCESS_DENIED");

        var found = get(countries + "&search=qfa", org);
        assertConfigured(found, 200);
        assertThat(found.headers().firstValue("Cache-Control").orElse("")).contains("no-store");
        assertThat(JsonPath.<List<Number>>read(found.body(), "$.items[*].id").stream().map(Number::longValue).toList())
                .containsExactly(fixture.country());
        assertThat(JsonPath.<Map<String, Object>>read(found.body(), "$.items[0]"))
                .containsOnlyKeys("id", "code", "label", "active");
        assertThat(geographyIds(countries + "&search=Pays%20W6F", org)).containsExactly(fixture.country());
        assertThat(geographyIds(states + "&search=W6F%20Region", org)).containsExactly(fixture.state(), fixture.siblingState());
        var statePage = get(states + "&search=W6F%20Region", org);
        assertThat(JsonPath.<List<Number>>read(statePage.body(), "$.items[*].countryId").stream().map(Number::longValue).toList())
                .containsExactly(fixture.country(), fixture.otherCountry());
        assertThat(geographyIds(districts + "&stateId=" + fixture.state(), org)).containsExactly(fixture.district());
        assertThat(geographyIds(districts + "&stateId=" + fixture.siblingState(), org)).containsExactly(fixture.otherDistrict());
        assertThat(geographyIds(districts + "&stateId=" + fixture.emptyState(), org)).isEmpty();
        assertThat(geographyIds(districts + "&stateId=" + fixture.retiredState(), org)).isEmpty();
        assertThat(geographyIds(towns + "&districtId=" + fixture.otherDistrict(), org)).containsExactly(fixture.siblingTown());
        assertThat(geographyIds(towns + "&districtId=" + fixture.retiredDistrict(), org)).isEmpty();
        assertThat(geographyIds(towns + "&districtId=" + fixture.hiddenDistrict(), org)).isEmpty();

        String filter = towns + "&stateId=" + fixture.state() + "&districtId=" + fixture.district() + "&search=Ville%20W6F";
        var first = get(filter, org);
        assertConfigured(first, 200);
        assertThat(JsonPath.<List<Number>>read(first.body(), "$.items[*].id").stream().map(Number::longValue).toList())
                .containsExactlyElementsOf(fixture.towns().subList(0, 100));
        long after = JsonPath.<Number>read(first.body(), "$.nextAfterId").longValue();
        assertThat(after).isEqualTo(fixture.towns().get(99));
        var second = get(filter + "&afterId=" + after, org);
        assertConfigured(second, 200);
        assertThat(JsonPath.<List<Number>>read(second.body(), "$.items[*].id").stream().map(Number::longValue).toList())
                .containsExactlyElementsOf(fixture.towns().subList(100, 102));
        assertThat((Object) JsonPath.read(second.body(), "$.nextAfterId")).isNull();
        assertThat(geographyIds(towns + "&districtId=" + fixture.district() + "&search=W6F%25_%21", org))
                .containsExactly(fixture.literal());
        assertThat(geographyIds(towns + "&districtId=" + fixture.district() + "&search=W6F_TOWN_", org))
                .containsExactlyElementsOf(fixture.towns().subList(0, 100));

        long saved = fixture.towns().getLast();
        var selected = get(towns + "&selectedId=" + saved, org);
        assertConfigured(selected, 200);
        var selectedItem = JsonPath.<Map<String, Object>>read(selected.body(), "$.items[0]");
        assertThat(((Number) selectedItem.get("id")).longValue()).isEqualTo(saved);
        assertThat(((Number) selectedItem.get("countryId")).longValue()).isEqualTo(fixture.country());
        assertThat(((Number) selectedItem.get("stateId")).longValue()).isEqualTo(fixture.state());
        assertThat(((Number) selectedItem.get("districtId")).longValue()).isEqualTo(fixture.district());
        assertThat(selectedItem).containsKeys("countryLabel", "stateLabel", "districtLabel");
        var localized = client.send(HttpRequest.newBuilder(uri(towns + "&selectedId=" + saved))
                .header("Authorization", "Bearer " + org).header("Accept-Language", "fr").GET().build(),
                HttpResponse.BodyHandlers.ofString());
        assertConfigured(localized, 200);
        assertThat(JsonPath.<Map<String, Object>>read(localized.body(), "$.items[0]"))
                .containsEntry("countryLabel", "Pays W6F").containsEntry("stateLabel", "Région W6F")
                .containsEntry("label", "Ville W6F 101");
        assertThat(geographyIds(districts + "&selectedId=" + fixture.district(), org)).containsExactly(fixture.district());
        assertThat(geographyIds(districts + "&selectedId=" + fixture.retiredDistrict(), org)).isEmpty();
        assertThat((Object) JsonPath.read(selected.body(), "$.nextAfterId")).isNull();
        assertThat(geographyIds(countries + "&selectedId=" + fixture.otherCountry(), org)).containsExactly(fixture.otherCountry());
        assertThat(geographyIds(countries + "&selectedId=" + fixture.retiredCountry(), org)).isEmpty();
        for (long id : List.of(fixture.retiredState(), fixture.hiddenState()))
            assertThat(geographyIds(states + "&selectedId=" + id, org)).isEmpty();
        for (long id : List.of(fixture.retiredTown(), fixture.hiddenTown(), fixture.stateHiddenTown(), fixture.countryHiddenTown(), Long.MAX_VALUE))
            assertThat(geographyIds(towns + "&selectedId=" + id, org)).isEmpty();
        for (String path : List.of(districts, towns + "&stateId=" + fixture.state(),
                towns + "&stateId=" + fixture.siblingState() + "&districtId=" + fixture.district(),
                countries + "&stateId=1", states + "&districtId=1", districts + "&districtId=1&stateId=1",
                towns + "&districtId=-1", states + "&afterId=-1", countries + "&selectedId=0",
                countries + "&selectedId=" + fixture.country() + "&afterId=1",
                countries + "&selectedId=" + fixture.country() + "&search=qfa",
                towns + "&selectedId=" + saved + "&districtId=" + fixture.district(),
                countries + "&search=" + "x".repeat(121)))
            assertConfigured(get(path, org), 400);
        assertThat(geographyIds(towns + "&districtId=" + Long.MAX_VALUE, org)).isEmpty();
    }

    private List<Long> geographyIds(String path, String token) throws Exception {
        var result = get(path, token);
        assertConfigured(result, 200);
        return JsonPath.<List<Number>>read(result.body(), "$.items[*].id").stream().map(Number::longValue).toList();
    }

    private record OrganizationGeographyFixture(long country, long otherCountry, long retiredCountry, long state,
            long siblingState, long retiredState, long hiddenState, long emptyState, long district, long otherDistrict,
            long retiredDistrict, long hiddenDistrict, long literal, long siblingTown, long retiredTown, long hiddenTown,
            long stateHiddenTown, long countryHiddenTown, List<Long> towns) {}

    private static String unitChange(long type, long status) {
        return """
                {"nameEn":"Changed","typeId":%d,"statusId":%d,"reason":"Review"}
                """.formatted(type, status);
    }

    @Test
    void serializesOrganizationAppointmentsAndRollsBackFailedChanges() throws Exception {
        var setup = mapCuratorSetup();
        long companyId = setup.companies().first();
        String company = "?companyId=" + companyId;
        long one = createAccount(companyId, "org-one");
        long two = createAccount(companyId, "org-two");
        long three = createAccount(companyId, "pos-one");
        long four = createAccount(companyId, "pos-two");
        long role = managementRole(setup.token(), false);
        long platformRole = managementRole(setup.token(), true);
        String first = organizationAppointment(one, company);
        String second = organizationAppointment(two, company);
        assertProblem(post(organizationAppointment(setup.administrator(), company), appointmentBody(role), setup.token()), 403, "ACCESS_DENIED");
        assertThat(post(first, appointmentBody(platformRole), setup.token()).statusCode()).isEqualTo(409);
        long foreignTarget = createAccount(setup.companies().second(), "org-foreign");
        assertProblem(post(organizationAppointment(foreignTarget, company), appointmentBody(role), setup.token()),
                403, "ACCESS_DENIED");
        breakOrganizationAudit();
        try {
            assertProblem(post(first, appointmentBody(role), setup.token()), 503, "IDENTITY_UNAVAILABLE");
            assertProblem(post(positionAppointment(three), appointmentBody(platformRole), setup.token()), 503, "IDENTITY_UNAVAILABLE");
        } finally {
            jdbc.execute("DROP TRIGGER hyflo_test_org_audit_failure");
        }
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM T_10_01_15 WHERE F_09=?", Long.class, role)).isZero();
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM T_10_01_20 WHERE F_09=?", Long.class, platformRole)).isZero();
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM T_20_02_01 WHERE F_02 IN "
                + "('organization-manager.initialize','position-manager.initialize')", Long.class)).isZero();
        boolean companyFirst = appointmentRace(first, second, role, setup.token());
        boolean platformFirst = appointmentRace(positionAppointment(three), positionAppointment(four), platformRole, setup.token());
        String org = login(companyFirst ? "org-one" : "org-two");
        String pos = login(platformFirst ? "pos-one" : "pos-two");
        var refs = organizationCatalogs();
        long position = responseId(post("/v1/platform/positions", """
                {"code":"P106_RACE","titleEn":"Race position","positionLevelId":%s,"reason":"Create position"}
                """.formatted(refs.level()), pos), 201);
        String employees = "/v1/organization/employees" + company;
        var day = LocalDate.now(ZoneOffset.UTC);
        breakOrganizationAudit();
        try {
            assertThat(post(employees, employeeBody("P106-ROLLBACK", companyId, position, refs, day)
                    .replace("\"reason\"", "\"personalDetails\":{\"addressLt\":\"Private rollback\"},\"reason\""), org).statusCode()).isEqualTo(503);
        } finally {
            jdbc.execute("DROP TRIGGER hyflo_test_org_audit_failure");
        }
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM T_10_02_09 WHERE F_01='P106-ROLLBACK'", Long.class)).isZero();
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM T_10_02_12 WHERE F_04=?", Long.class, position)).isZero();
        long placementPosition = responseId(post("/v1/platform/positions", """
                {"code":"W6_RACE","titleEn":"Placement","positionLevelId":%s,"reason":"Create position"}
                """.formatted(refs.level()), pos), 201);
        verifyOperatingDependencies(companyId, company, refs, org, placementPosition, day);
        var add = client.sendAsync(postRequest(employees, employeeBody("P106-RACE", companyId, position, refs, day), org),
                HttpResponse.BodyHandlers.ofString());
        var deactivate = client.sendAsync(postRequest("/v1/platform/positions/" + position + "/deactivate",
                "{\"reason\":\"Deactivate vacancy\"}", pos), HttpResponse.BodyHandlers.ofString());
        int addStatus = add.get(25, java.util.concurrent.TimeUnit.SECONDS).statusCode();
        int deactivateStatus = deactivate.get(25, java.util.concurrent.TimeUnit.SECONDS).statusCode();
        assertThat(List.of(addStatus, deactivateStatus)).isIn(List.of(201, 409), List.of(409, 200));
        long winner = companyFirst ? one : two;
        long winnerGrant = jdbc.queryForObject("SELECT F_00 FROM T_10_01_15 WHERE F_08=? AND F_09=?", Long.class, winner, role);
        assertConfigured(post(alarmGrants(winner) + "/" + winnerGrant + "/revoke" + company, "", setup.token()), 204);
        assertThat(post(companyFirst ? second : first, appointmentBody(role), setup.token()).statusCode()).isEqualTo(409);
        long platformWinner = platformFirst ? three : four;
        long platformGrant = jdbc.queryForObject("SELECT F_00 FROM T_10_01_20 WHERE F_08=? AND F_09=?",
                Long.class, platformWinner, platformRole);
        assertConfigured(post(platformGrants(platformWinner) + "/" + platformGrant + "/revoke",
                "{\"reason\":\"Synthetic position-manager revocation\"}", setup.token()), 204);
        assertProblem(get("/v1/platform/positions", pos), 403, "ACCESS_DENIED");
        assertThat(post(positionAppointment(platformFirst ? four : three), appointmentBody(platformRole), setup.token()).statusCode())
                .isEqualTo(409);
    }

    private void verifyOperatingDependencies(long root, String company, OrgCatalogs refs, String org,
            long position, LocalDate day) throws Exception {
        String units = "/v1/organization/units";
        String body = """
                {"code":"W6_%s","nameEn":"Original","typeId":%d,"statusId":%d,"parentId":%d,"reason":"Create"}
                """;
        long off = jdbc.queryForObject("SELECT F_00 FROM T_10_02_06 WHERE F_01='INACTIVE'", Long.class);
        String change = unitChange(refs.unitType(), off);
        long[] ids = new long[12];
        for (int i = 0; i < ids.length; i++) {
            ids[i] = responseId(post(units + company, body.formatted(i, refs.unitType(), refs.unitStatus(), root), org), 201);
        }
        var tx = new TransactionTemplate(transactions);
        tx.setIsolationLevel(TransactionDefinition.ISOLATION_READ_COMMITTED);
        long target = tx.execute(status -> {
            var systems = new PipelineSystemType("W6_SYS", null, null, "System", true);
            var lines = new PipelineType("W6_LINE", null, null, "Line", true);
            var operating = new OperationalStatus("W6_OPERATING", null, null, "Operational", true);
            var current = new AssetStatus("W6_CURRENT", null, null, "Current", true);
            var stations = new FacilityType("W6_STATION", null, null, "Station", true);
            var pumps = new EquipmentType("W6_PUMP", null, null, "Pump", true);
            var type = new AlarmClassification("TYPE", "W6_PROCESS", null, null, "Process", null, null, true);
            var severity = new AlarmClassification("SEVERITY", "W6_HIGH", null, null, "High", null, 2, true);
            for (var item : List.of(systems, lines, operating, current, stations, pumps, type, severity))
                entityManager.persist(item);
            var model = new EquipmentModel("W6_MODEL", "Synthetic pump", "MOD-W6", null, 1L, pumps);
            entityManager.persist(model);
            var system = new PipelineSystem("W6_SYSTEM", null, null, "System", null, null, null, ids[0], systems, operating);
            entityManager.persist(system);
            var start = inventoryFacility("W6_START", stations, current, ids[1], null, null);
            var end = new Facility("W6_END", "End", null, null, null, null, null, null, root, ids[2], null, stations, current, null);
            entityManager.persist(end);
            var pipe = inventoryPipeline("W6_PIPE", system, lines, operating, ids[3], start, end, null, null);
            routeSegment("W6_SEGMENT", pipe, 0, 10, null, null).assignManager(ids[4]);
            entityManager.persist(new Equipment("W6_PUMP_1", "Pump", null, null,
                    day.minusDays(5), null, day.minusDays(1), ids[5], model, current));
            workspaceAlarm("W6_ALARM", ids[6], "PIPELINE", pipe.getId(), 1L, Instant.now(), type, severity);
            var movable = new PipelineSystem("W6_MOVABLE", null, null, "Movable", null, null, null, root, systems, operating);
            entityManager.persist(movable);
            return movable.getId();
        });
        responseId(post(units + company, body.formatted("SUB", refs.unitType(), refs.unitStatus(), ids[7]), org), 201);
        for (int i = 0; i <= 7; i++) {
            String path = units + "/" + ids[i] + company;
            var rejected = putOrganization(path, change, org);
            assertThat(rejected.statusCode()).isEqualTo(409);
            assertThat(rejected.body()).doesNotContain("W6_", "Pipeline", "Facility", "Equipment", "Alarm");
            assertThat(get(path, org).body()).contains("Original", "ACTIVE").doesNotContain("INACTIVE", "Changed");
        }
        // Owner lock first. The waiting deactivation must see the committed dependency.
        var waiting = tx.execute(status -> {
            assertThat(unitScope.lockFacilityUnit(root, ids[8], day)).isTrue();
            var pending = client.sendAsync(HttpRequest.newBuilder(uri(units + "/" + ids[8] + company))
                    .header("Authorization", "Bearer " + org).header("Content-Type", "application/json")
                    .PUT(HttpRequest.BodyPublishers.ofString(change)).build(), HttpResponse.BodyHandlers.ofString());
            entityManager.find(PipelineSystem.class, target).correctOwnership(ids[8]);
            return pending;
        });
        assertThat(waiting.get(25, java.util.concurrent.TimeUnit.SECONDS).statusCode()).isEqualTo(409);
        // Deactivation first, with the stale managed unit already present in the owner transaction.
        tx.executeWithoutResult(status -> {
            assertThat(unitScope.eligibleOperatingOwnerIds(root, day)).contains(ids[8], ids[9]);
            try {
                assertConfigured(putOrganization(units + "/" + ids[9] + company, change, org), 200);
            } catch (Exception failure) {
                throw new AssertionError(failure);
            }
            assertThat(unitScope.lockFacilityUnit(root, ids[9], day)).isFalse();
            assertThat(entityManager.find(PipelineSystem.class, target).getOwnerOrganizationUnitId()).isEqualTo(ids[8]);
        });

        for (int i = 10; i <= 11; i++) {
            var request = i == 10
                    ? postRequest(units + company, body.formatted("NESTED", refs.unitType(), refs.unitStatus(), ids[i]), org)
                    : postRequest("/v1/organization/employees" + company,
                            employeeBody("W6-PLACEMENT", ids[i], position, refs, day), org);
            var creation = client.sendAsync(request, HttpResponse.BodyHandlers.ofString());
            int closed = putOrganization(units + "/" + ids[i] + company, change, org).statusCode();
            int created = creation.get(25, java.util.concurrent.TimeUnit.SECONDS).statusCode();
            assertThat(List.of(created, closed)).isIn(List.of(201, 409), List.of(409, 200));
        }
    }

    private static final String PARTIES = "/v1/platform/parties";
    private static final List<String> PARTY_PERMISSIONS = List.of("platform-party.read", "platform-party.manage");

    @Test
    void managesAuthorizedExternalCounterparties() throws Exception {
        var setup = mapCuratorSetup();
        long company = setup.companies().first();
        long manager = createAccount(company, "party-manager");
        long reader = createAccount(company, "party-reader");
        long service = createAccount(company, "party-service");
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM T_10_01_14 rp JOIN T_10_01_09 p ON p.F_00=rp.F_02 "
                + "WHERE p.F_01 LIKE 'platform-party.%'", Long.class)).isZero();
        assertThat(get(PARTIES, null).statusCode()).isEqualTo(401);
        assertProblem(get(PARTIES, setup.token()), 403, "ACCESS_DENIED");
        long bundle = createMapPlatformRole(setup.token(), "PARTY_MANAGER", PARTY_PERMISSIONS);
        long readRole = createMapPlatformRole(setup.token(), "PARTY_READER", List.of("platform-party.read"));
        assertProblem(post(platformGrants(manager), appointmentBody(bundle), setup.token()), 403, "ACCESS_DENIED");
        assertConfigured(post(partyAppointment(manager), appointmentBody(bundle), setup.token()), 201);
        String token = login("party-manager");
        new TransactionTemplate(transactions).executeWithoutResult(tx -> {
            var admin = entityManager.find(User.class, setup.administrator());
            grant(entityManager.find(User.class, reader), role("PARTY_NETWORK", permission("network.read")),
                    AuthorizationScope.global(company), Instant.now().minusSeconds(5), null, admin);
        });
        String read = login("party-reader");
        assertProblem(get(PARTIES, read), 403, "ACCESS_DENIED");
        // The harness supplies only the grantor's source authority and an otherwise impossible SERVICE candidate.
        partyCandidate(setup, setup.administrator(), readRole);
        partyCandidate(setup, service, bundle);
        jdbc.update("UPDATE T_10_01_08 SET F_08=(SELECT F_00 FROM T_10_01_07 WHERE F_01='SERVICE') WHERE F_00=?", service);
        String machine = login("party-service");
        assertProblem(get(PARTIES, machine), 403, "ACCESS_DENIED");
        long readGrant = responseId(post(platformGrants(reader), appointmentBody(readRole), setup.token()), 201);
        var data = partyData();
        String create = data.create("SYN_ONE");
        assertProblem(post(PARTIES, create, read), 403, "ACCESS_DENIED");
        assertProblem(post(PARTIES, create, machine), 403, "ACCESS_DENIED");
        long id = responseId(post(PARTIES, create, token), 201);
        String row = PARTIES + "/" + id;
        assertConfigured(post(PARTIES, data.create("syn_one"), token), 409);
        long other = responseId(post(PARTIES, data.create("SYNXTWO"), token), 201);
        assertThat(get(PARTIES + "?search=SYN_", read).body()).contains("SYN_ONE").doesNotContain("SYNXTWO");
        assertThat(get(PARTIES + "?search=%25", read).body()).doesNotContain("SYN_ONE");
        assertThat(get(PARTIES + "?afterId=" + id, read).body()).contains("SYNXTWO").doesNotContain("SYN_ONE");
        assertProblem(get(PARTIES + "/999999/addresses", read), 403, "ACCESS_DENIED");
        assertConfigured(get(PARTIES + "?afterId=-1", read), 400);
        var french = client.send(HttpRequest.newBuilder(uri(PARTIES + "/lookups/party-types"))
                .header("Authorization", "Bearer " + read).header("Accept-Language", "fr").GET().build(),
                HttpResponse.BodyHandlers.ofString());
        assertThat(french.body()).contains("Type international").doesNotContain("OLD_TYPE");
        assertThat(get(PARTIES + "/lookups/localities?countryId=" + data.country(), read).body()).contains("SYN_TOWN");
        assertThat(get(PARTIES + "/lookups/localities?countryId=" + data.other(), read).body()).doesNotContain("SYN_TOWN");
        assertConfigured(get(PARTIES + "/lookups/countries?countryId=1", read), 400);
        assertConfigured(get(PARTIES + "/lookups/unknown", read), 400);
        String profile = """
                {"legalName":"Private corrected","taxIdentifier":"Private tax","partyTypeId":%d,"reason":"Correction"}
                """;
        assertConfigured(putOrganization(row, profile.formatted(data.inactive()), token), 409);
        assertConfigured(putOrganization(row, profile.formatted(data.replacement()), token), 200);
        String statusBody = """
                {"partyStatusId":%d,"reason":"Reclassify"}
                """;
        for (long invalid : List.of(data.status(), 999999L))
            assertConfigured(post(row + "/status", statusBody.formatted(invalid), token), 409);
        assertConfigured(post(row + "/status", statusBody.formatted(data.next()), token), 200);
        var current = get(row, read);
        assertThat(responseId(current, 200)).isEqualTo(id);
        assertThat(current.body()).contains("SYN_ONE", "Private corrected", "Private tax", "NEXT_STATUS", "NEW_TYPE");

        String addresses = row + "/addresses";
        String address = """
                {"address":"Private street","postalCode":"00123","primaryAddress":true,"countryId":%d,
                 "localityId":%d,"reason":"Record address"}
                """;
        assertConfigured(post(addresses, address.formatted(data.other(), data.town()), token), 409);
        assertConfigured(post(addresses, address.formatted(data.country(), 999999), token), 409);
        String valid = address.formatted(data.country(), data.town());
        assertConfigured(post(addresses, valid.replace("00123", "12 3"), token), 400);
        long addressId = responseId(post(addresses, valid, token), 201);
        assertConfigured(post(addresses, valid, token), 201);
        assertProblem(putOrganization(PARTIES + "/" + other + "/addresses/" + addressId, valid, token), 403, "ACCESS_DENIED");
        assertConfigured(putOrganization(addresses + "/" + addressId, valid.replace("street", "avenue"), token), 200);
        var saved = get(addresses, read);
        assertThat(saved.body()).contains("Private avenue", "00123");
        assertThat(JsonPath.<List<Boolean>>read(saved.body(), "$.items[*].primaryAddress")).containsExactly(true, true);

        jdbc.update("UPDATE T_10_03_06 SET F_05=false WHERE F_00=?", data.town());
        assertConfigured(post(addresses, valid, token), 409);
        assertConfigured(putOrganization(addresses + "/" + addressId, valid, token), 200);

        String contacts = row + "/contact-points";
        String contact = """
                {"contactTypeCode":" desk ","value":"Private number","primaryContact":false,"reason":"Add contact"}
                """;
        assertConfigured(post(contacts, contact.replace("false", "null"), token), 400);
        long point = responseId(post(contacts, contact, token), 201);
        assertConfigured(post(contacts, contact, token), 409);
        assertConfigured(putOrganization(contacts + "/" + point, contact.replace("number", "phone"), token), 200);
        assertThat(get(contacts, read).body()).contains("DESK", "Private phone").doesNotContain("Private number");

        String roles = row + "/role-assignments";
        LocalDate day = LocalDate.now(java.time.ZoneOffset.UTC).plusDays(1);
        assertConfigured(post(roles, data.assign(day, day), token), 409);
        assertConfigured(post(roles, data.assign(day.minusDays(2), null), token), 409);
        long first = responseId(post(roles, data.assign(day, null), token), 201);
        assertConfigured(post(roles, data.assign(day.plusDays(4), null), token), 409);
        String end = roles + "/" + first + "/end";
        String close = """
                {"validTo":"%s","reason":"Shorten interval"}
                """;
        assertConfigured(post(end, close.formatted(day.plusDays(3)), token), 200);
        assertConfigured(post(end, close.formatted(day.plusDays(5)), token), 409);
        assertConfigured(post(roles, data.assign(day.plusDays(2), day.plusDays(4)), token), 409);
        assertConfigured(post(roles, data.assign(day.plusDays(3), null), token), 201);
        assertThat(JsonPath.<List<String>>read(get(roles, read).body(), "$.items[*].validFrom"))
                .containsExactly(day.toString(), day.plusDays(3).toString());
        assertThat(jdbc.queryForList("SELECT F_01 FROM T_20_02_02 WHERE F_04=true AND F_02 IS NULL AND F_03 IS NULL",
                String.class)).contains("legalName", "taxIdentifier", "address", "value");
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM T_20_02_02 WHERE F_02 LIKE 'Private%' OR F_03 LIKE 'Private%'",
                Long.class)).isZero();
        assertProblem(client.send(HttpRequest.newBuilder(uri(row)).header("Authorization", "Bearer " + token)
                .DELETE().build(), HttpResponse.BodyHandlers.ofString()), 403, "ACCESS_DENIED");
        assertProblem(post(PARTIES + "/lookups/party-types", create, token), 403, "ACCESS_DENIED");
        var api = get("/api-docs", token);
        for (var contract : Map.of(PARTIES, List.of("PartyCreate", "201", "PartyRecord"),
                PARTIES + "/{partyId}/role-assignments/{assignmentId}/end", List.of("RoleAssignmentEnd", "200", "RoleAssignmentRecord"),
                "/v1/identity/users/{userId}/platform-role-grants/party-manager-initialize",
                List.of("AssignPlatformRoleGrantRequest", "201", "PlatformRoleGrantResponse")).entrySet()) {
            String op = "$.paths['" + contract.getKey() + "'].post";
            var expected = contract.getValue();
            assertThat(JsonPath.<String>read(api.body(), op + ".requestBody.content['application/json'].schema['$ref']"))
                    .endsWith("/" + expected.getFirst());
            assertThat(JsonPath.<Map<String, Object>>read(api.body(), op + ".responses['" + expected.get(1) + "'].content"))
                    .values().anySatisfy(schema -> assertThat(schema.toString()).contains("#/components/schemas/" + expected.getLast()));
        }
        assertConfigured(post(platformGrants(reader) + "/" + readGrant + "/revoke",
                "{\"reason\":\"End reader grant\"}", setup.token()), 204);
        var denied = get(row, read);
        assertProblem(denied, 403, "ACCESS_DENIED");
        assertThat(denied.body()).doesNotContain("SYN_ONE", "Private");
    }

    @Test
    void serializesPartyAppointmentsAndRoleIntervalsAndRollsBackFailedChanges() throws Exception {
        var setup = mapCuratorSetup();
        long one = createAccount(setup.companies().first(), "party-one");
        long two = createAccount(setup.companies().first(), "party-two");
        long role = createMapPlatformRole(setup.token(), "PARTY_MANAGER", PARTY_PERMISSIONS);
        long partial = createMapPlatformRole(setup.token(), "PARTY_PARTIAL", List.of("platform-party.manage"));
        String first = partyAppointment(one);
        String second = partyAppointment(two);
        assertProblem(post(partyAppointment(setup.administrator()), appointmentBody(role), setup.token()), 403, "ACCESS_DENIED");
        assertConfigured(post(first, appointmentBody(partial), setup.token()), 409);
        breakOrganizationAudit();
        try {
            assertProblem(post(first, appointmentBody(role), setup.token()), 503, "IDENTITY_UNAVAILABLE");
        } finally {
            jdbc.execute("DROP TRIGGER hyflo_test_org_audit_failure");
        }
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM T_10_01_20 WHERE F_09=?", Long.class, role)).isZero();
        assertThat(partyMarkers()).isZero();
        boolean won = appointmentRace(first, second, role, setup.token());
        assertThat(partyMarkers()).isOne();
        String winner = login(won ? "party-one" : "party-two");
        long user = won ? one : two;
        var data = partyData();
        long id = responseId(post(PARTIES, data.create("RACE"), winner), 201);
        String row = PARTIES + "/" + id;
        // Separate writers prevent the actor lock alone from serializing the interval check.
        long rivalRole = createMapPlatformRole(setup.token(), "PARTY_RIVAL", List.of("platform-party.manage"));
        partyCandidate(setup, won ? two : one, rivalRole);
        String rival = login(won ? "party-two" : "party-one");
        assertProblem(get(row, rival), 403, "ACCESS_DENIED");
        String roles = row + "/role-assignments";
        LocalDate day = LocalDate.now(java.time.ZoneOffset.UTC).plusDays(1);
        var a = client.sendAsync(postRequest(roles, data.assign(day, null), winner), HttpResponse.BodyHandlers.ofString());
        var b = client.sendAsync(postRequest(roles, data.assign(day.plusDays(1), null), rival), HttpResponse.BodyHandlers.ofString());
        assertThat(List.of(a.get(25, java.util.concurrent.TimeUnit.SECONDS).statusCode(),
                b.get(25, java.util.concurrent.TimeUnit.SECONDS).statusCode())).containsExactlyInAnyOrder(201, 409);
        assertThat(JsonPath.<List<Object>>read(get(roles, winner).body(), "$.items")).hasSize(1);
        breakOrganizationAudit();
        try {
            assertConfigured(putOrganization(row, """
                    {"legalName":"Must roll back","partyTypeId":%d,"reason":"Forced rollback"}
                    """.formatted(data.type()), winner), 503);
        } finally {
            jdbc.execute("DROP TRIGGER hyflo_test_org_audit_failure");
        }
        assertThat(get(row, winner).body()).contains("Private original").doesNotContain("Must roll back");
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM T_20_02_01 WHERE F_02='party.amend'", Long.class)).isZero();
        long grant = jdbc.queryForObject("SELECT F_00 FROM T_10_01_20 WHERE F_08=? AND F_09=?", Long.class, user, role);
        assertConfigured(post(platformGrants(user) + "/" + grant + "/revoke",
                "{\"reason\":\"Revoke manager\"}", setup.token()), 204);
        assertProblem(get(row, winner), 403, "ACCESS_DENIED");
        assertConfigured(post(won ? second : first, appointmentBody(role), setup.token()), 409);
    }

    private long partyMarkers() {
        return jdbc.queryForObject("SELECT COUNT(*) FROM T_20_02_01 WHERE F_02='party-manager.initialize'", Long.class);
    }

    private static String partyAppointment(long id) {
        return platformGrants(id) + "/party-manager-initialize";
    }

    private void partyCandidate(MapCuratorSetup setup, long user, long role) {
        new TransactionTemplate(transactions).executeWithoutResult(tx -> entityManager.persist(
                new dz.sh.hyflo.modules.foundation.identity.domain.model.PlatformRoleGrant(entityManager.find(User.class, user),
                        entityManager.find(Role.class, role), Instant.now().minusSeconds(5), null, "Synthetic candidate",
                        java.util.UUID.randomUUID().toString(), entityManager.find(User.class, setup.administrator()))));
    }

    private PartyData partyData() {
        return new TransactionTemplate(transactions).execute(tx -> {
            var type = new PartyType("SYN_TYPE", null, "Type international", "International", true);
            var inactive = new PartyType("OLD_TYPE", null, null, "Retired", false);
            var replacement = new PartyType("NEW_TYPE", null, null, "Replacement", true);
            var status = new PartyStatus("SYN_STATUS", null, null, "Initial", true);
            var next = new PartyStatus("NEXT_STATUS", null, null, "Next", true);
            var role = new PartyRole("SYN_ROLE", null, null, "Synthetic", true);
            var country = new Country("ZZZ", null, null, "International");
            var other = new Country("XXX", null, null, "Other");
            var state = new State("SYN_STATE", null, null, "Region", country);
            var district = new District("SYN_DISTRICT", null, null, "District", state);
            var town = new Locality("SYN_TOWN", null, null, "Town", district);
            for (var entry : List.of(type, inactive, replacement, status, next, role, country, other, state, district, town))
                entityManager.persist(entry);
            return new PartyData(type.getId(), inactive.getId(), replacement.getId(), status.getId(), next.getId(),
                    role.getId(), country.getId(), other.getId(), town.getId());
        });
    }

    private record PartyData(long type, long inactive, long replacement, long status, long next, long role,
            long country, long other, long town) {
        String create(String code) {
            return """
                    {"code":"%s","legalName":"Private original","partyTypeId":%d,"partyStatusId":%d,
                     "countryId":%d,"reason":"Synthetic registration"}
                    """.formatted(code, type, status, country);
        }

        String assign(LocalDate start, LocalDate end) {
            return """
                    {"partyRoleId":%d,"validFrom":"%s","validTo":%s,"reason":"Synthetic interval"}
                    """.formatted(role, start, end == null ? "null" : "\"" + end + "\"");
        }
    }

    private boolean appointmentRace(String first, String second, long role, String token) throws Exception {
        var a = client.sendAsync(postRequest(first, appointmentBody(role), token), HttpResponse.BodyHandlers.ofString());
        var b = client.sendAsync(postRequest(second, appointmentBody(role), token), HttpResponse.BodyHandlers.ofString());
        int firstStatus = a.get(25, java.util.concurrent.TimeUnit.SECONDS).statusCode();
        assertThat(List.of(firstStatus, b.get(25, java.util.concurrent.TimeUnit.SECONDS).statusCode()))
                .containsExactlyInAnyOrder(201, 409);
        return firstStatus == 201;
    }

    private void breakOrganizationAudit() {
        jdbc.execute("CREATE TRIGGER hyflo_test_org_audit_failure BEFORE INSERT ON T_20_02_02 FOR EACH ROW "
                + "SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT='synthetic organization audit failure'");
    }

    private static String organizationAppointment(long user, String company) {
        return alarmGrants(user) + "/organization-manager-initialize" + company;
    }

    private static String positionAppointment(long user) {
        return platformGrants(user) + "/position-manager-initialize";
    }

    private long managementRole(String token, boolean platform) throws Exception {
        String prefix = platform ? "platform-position" : "organization";
        long role = responseId(post("/v1/platform/roles", """
                {"code":"P106_%s","displayName":"Synthetic manager","platformRole":%s,"reason":"Test bundle"}
                """.formatted(platform ? "POSITION" : "ORGANIZATION", platform), token), 201);
        for (var verb : List.of("read", "manage")) {
            long permission = jdbc.queryForObject("SELECT F_00 FROM T_10_01_09 WHERE F_01 = ?", Long.class, prefix + "." + verb);
            assertConfigured(post("/v1/platform/roles/" + role + "/permissions/" + permission + "/associate",
                    "{\"reason\":\"Synthetic role setup\"}", token), 204);
        }
        return role;
    }

    private static long responseId(HttpResponse<String> response, int status) {
        assertConfigured(response, status);
        return JsonPath.<Number>read(response.body(), "$.id").longValue();
    }

    private HttpResponse<String> putOrganization(String path, String body, String token) throws Exception {
        return client.send(HttpRequest.newBuilder(uri(path)).timeout(Duration.ofSeconds(20))
                .header("Authorization", "Bearer " + token).header("Content-Type", "application/json")
                .PUT(HttpRequest.BodyPublishers.ofString(body)).build(), HttpResponse.BodyHandlers.ofString());
    }

    private OrgCatalogs organizationCatalogs() {
        return new TransactionTemplate(transactions).execute(tx -> {
            var employeeType = new EmployeeType("PERMANENT", null, null, "Permanent");
            var assignmentType = new AssignmentType("PRIMARY", null, null, "Primary");
            var level = new PositionLevel("ENGINEER", null, "Ingénieur", "Engineer");
            for (var entry : List.of(employeeType, assignmentType, level,
                    new EmployeeStatus("ACTIVE", null, null, "Active"), new EmployeeStatus("TERMINATED", null, null, "Terminated"),
                    new PositionStatus("ACTIVE", null, null, "Active"), new PositionStatus("INACTIVE", null, null, "Inactive"),
                    new AssignmentStatus("ACTIVE", null, null, "Active"), new AssignmentStatus("ENDED", null, null, "Ended"))) {
                entityManager.persist(entry);
            }
            return new OrgCatalogs(employeeType.getId(), assignmentType.getId(), level.getId(),
                    jdbc.queryForObject("SELECT F_00 FROM T_10_02_01 WHERE F_01='DIVISION'", Long.class),
                    jdbc.queryForObject("SELECT F_00 FROM T_10_02_06 WHERE F_01='ACTIVE'", Long.class));
        });
    }

    private record OrgCatalogs(long employeeType, long assignmentType, long level, long unitType, long unitStatus) {}

    private static String employeeBody(String number, long unit, long position, OrgCatalogs refs, LocalDate day) {
        return """
                {"employeeNumber":"%s","firstNameLt":"Synthetic","lastNameLt":"Employee","hiredOn":"%s",
                 "employeeTypeId":%d,"unitId":%d,"positionId":%d,"assignmentTypeId":%d,"reason":"Create employee"}
                """.formatted(number, day, refs.employeeType(), unit, position, refs.assignmentType());
    }

    private long priorEmployee(String number, long unit, long position, OrgCatalogs refs, LocalDate hired) {
        return new TransactionTemplate(transactions).execute(tx -> {
            var employee = new Employee(number, null, null, "Synthetic", "Employee", hired, null,
                    entityManager.find(EmployeeType.class, refs.employeeType()),
                    entityManager.createQuery("from EmployeeStatus s where s.code='ACTIVE'", EmployeeStatus.class).getSingleResult());
            entityManager.persist(employee);
            employeeAssignments.assign(employee.getId(), entityManager.find(OrganizationUnit.class, unit),
                    entityManager.find(Position.class, position), hired, entityManager.find(AssignmentType.class, refs.assignmentType()),
                    entityManager.createQuery("from AssignmentStatus s where s.code='ACTIVE'", AssignmentStatus.class).getSingleResult());
            return employee.getId();
        });
    }

    private MapCuratorSetup mapCuratorSetup() throws Exception {
        var companies = createCompanies();
        long admin = bootstrap.initializeWithPlatform(companies.first(), "map-bootstrap", "map-bootstrap@example.invalid",
                PASSWORD, "synthetic-operator", "MAP_BOOTSTRAP", "Map test bootstrap");
        return new MapCuratorSetup(companies, admin, login("map-bootstrap"));
    }

    private MapCuratorFixture mapCuratorFixture() throws Exception {
        var setup = mapCuratorSetup();
        long curator = createAccount(setup.companies().first(), "map-curator");
        long role = createMapPlatformRole(setup.token(), "TEST_MAP_CURATOR", MAP_CURATOR_PERMISSIONS);
        assertConfigured(post(firstAppointment(curator), appointmentBody(role), setup.token()), 201);
        return new MapCuratorFixture(setup.companies(), setup.administrator(), curator, login("map-curator"));
    }

    private long createMapPlatformRole(String token, String code, List<String> permissionCodes) throws Exception {
        String input = "{\"code\":\"" + code + "\",\"displayName\":\"Synthetic platform role\","
                + "\"platformRole\":true,\"reason\":\"Synthetic map setup\"}";
        var response = post("/v1/platform/roles", input, token);
        assertConfigured(response, 201);
        Number id = JsonPath.read(response.body(), "$.id");
        var permissions = get("/v1/platform/permissions", token);
        assertConfigured(permissions, 200);
        var rows = JsonPath.<List<Map<String, Object>>>read(permissions.body(), "$");
        for (String codeToAdd : permissionCodes) {
            var definition = rows.stream().filter(row -> codeToAdd.equals(row.get("code"))).findFirst().orElseThrow();
            assertConfigured(post("/v1/platform/roles/" + id + "/permissions/" + definition.get("id") + "/associate",
                    "{\"reason\":\"Synthetic role setup\"}", token), 204);
        }
        return id.longValue();
    }

    private static String platformGrants(long userId) {
        return "/v1/identity/users/" + userId + "/platform-role-grants";
    }

    private static String firstAppointment(long userId) { return platformGrants(userId) + "/map-curator-initialize"; }
    private static String appointmentBody(long roleId) {
        return "{\"roleId\":" + roleId + ",\"reason\":\"Synthetic curator appointment\"}";
    }

    private long mapLocality() {
        return new TransactionTemplate(transactions).execute(tx -> {
            var country = new Country("DZA", null, null, "Synthetic Algeria");
            var state = new State("TEST_STATE", null, null, "Synthetic state", country);
            var district = new District("TEST_DISTRICT", null, null, "Synthetic district", state);
            var locality = new Locality("TEST_LOCALITY", null, "Ville synthétique", "Synthetic city", district);
            for (Object item : List.of(country, state, district, locality)) entityManager.persist(item);
            entityManager.persist(new Location(null, null, "Ordinary private point", 31.0, 4.0, null, locality));
            return locality.getId();
        });
    }

    private String createCategory(String token, String code, String fr, String en) throws Exception {
        var response = post(MAP_CATEGORIES, categoryBody(code, fr, en), token);
        assertConfigured(response, 201);
        return JsonPath.read(response.body(), "$.categoryId");
    }

    private String createPlace(String token, String kind, String label, Long locality) throws Exception {
        var response = post(ADMIN_PLACES, placeBody(kind, label, locality, "35.25"), token);
        assertConfigured(response, 201);
        assertThat(JsonPath.<String>read(response.body(), "$.state")).isEqualTo("DRAFT");
        return JsonPath.read(response.body(), "$.pointId");
    }

    private static String categoryBody(String code, String fr, String en) {
        return "{\"code\":\"" + code + "\",\"nameAr\":null,\"nameFr\":" + jsonString(fr) + ",\"nameEn\":" + jsonString(en) + "}";
    }

    private static String placeBody(String kind, String label, Long locality, String lat) {
        return "{\"kind\":\"" + kind + "\",\"nameEn\":" + jsonString(label) + ",\"latitudeDeg\":" + lat
                + ",\"longitudeDeg\":2.25,\"localityId\":" + jsonString(locality == null ? null : locality.toString())
                + ",\"priority\":30,\"sourceReference\":\"Synthetic source\"}";
    }

    private static String amendBody(String version) {
        return "{\"nameEn\":\"Amended point\",\"latitudeDeg\":35.26,\"longitudeDeg\":2.25,\"priority\":30,"
                + "\"sourceReference\":\"Synthetic source\",\"expectedVersion\":\"" + version + "\"}";
    }

    private static String typeAssignment(long id) { return MAP_TYPES + "/" + id + "/assignment"; }
    private static String version(String version) { return "{\"expectedVersion\":\"" + version + "\"}"; }
    private static String jsonString(String value) { return value == null ? "null" : "\"" + value + "\""; }

    private static String assignment(String category, boolean station, String marker, String version) {
        return "{\"categoryId\":" + jsonString(category) + ",\"station\":" + station
                + ",\"markerKind\":" + jsonString(marker) + ",\"expectedVersion\":\"" + version + "\"}";
    }

    private static String terminalAssignment(String category, boolean station, Boolean terminal, String marker, String version) {
        return assignment(category, station, marker, version).replaceFirst("\\}$", ",\"terminal\":" + terminal + "}");
    }

    private HttpResponse<String> putConfiguration(String path, String body, String token) throws Exception {
        return client.send(configurationRequest("PUT", path, body, token), HttpResponse.BodyHandlers.ofString());
    }

    private HttpRequest configurationRequest(String method, String path, String body, String token) {
        return HttpRequest.newBuilder(uri(path)).timeout(Duration.ofSeconds(15))
                .header("Authorization", "Bearer " + token).header("Content-Type", "application/json")
                .method(method, HttpRequest.BodyPublishers.ofString(body)).build();
    }

    private void assertRegisterPage(String path, String access, String expectedId) throws Exception {
        var response = get(path, access);
        assertConfigured(response, 200);
        assertThat(JsonPath.<List<String>>read(response.body(), "$.content[*].id")).containsExactly(expectedId);
        assertThat(JsonPath.<Integer>read(response.body(), "$.page")).isZero();
        assertThat(JsonPath.<Integer>read(response.body(), "$.size")).isEqualTo(1);
        assertThat(JsonPath.<Number>read(response.body(), "$.totalElements").longValue()).isEqualTo(1L);
        assertThat(JsonPath.<Number>read(response.body(), "$.totalPages").longValue()).isEqualTo(1L);
        assertThat(JsonPath.<Boolean>read(response.body(), "$.first")).isTrue();
        assertThat(JsonPath.<Boolean>read(response.body(), "$.last")).isTrue();
    }

    private void assertRegisterBeyondLast(String path, String access) throws Exception {
        var response = get(path, access);
        assertConfigured(response, 200);
        assertThat(JsonPath.<List<Object>>read(response.body(), "$.content")).isEmpty();
        assertThat(JsonPath.<Integer>read(response.body(), "$.page")).isEqualTo(1);
        assertThat(JsonPath.<Integer>read(response.body(), "$.size")).isEqualTo(1);
        assertThat(JsonPath.<Number>read(response.body(), "$.totalElements").longValue()).isEqualTo(1L);
        assertThat(JsonPath.<Number>read(response.body(), "$.totalPages").longValue()).isEqualTo(1L);
        assertThat(JsonPath.<Boolean>read(response.body(), "$.first")).isFalse();
        assertThat(JsonPath.<Boolean>read(response.body(), "$.last")).isTrue();
    }


    private record RegisterFixtureRow(long id, String code, String name, BigDecimal length, String serial) {}

    private static List<String> registerExpectedOrder(List<RegisterFixtureRow> rows, String field, boolean descending) {
        java.util.Comparator<RegisterFixtureRow> comparator = switch (field) {
            case "code" -> java.util.Comparator.comparing(RegisterFixtureRow::code);
            case "name" -> java.util.Comparator.comparing(RegisterFixtureRow::name);
            case "lengthKm" -> java.util.Comparator.comparing(RegisterFixtureRow::length);
            case "serialNumber" -> java.util.Comparator.comparing(RegisterFixtureRow::serial);
            case "id" -> java.util.Comparator.comparingLong(RegisterFixtureRow::id);
            default -> throw new IllegalArgumentException(field);
        };
        if (descending) comparator = comparator.reversed();
        if (!field.equals("id")) comparator = comparator.thenComparingLong(RegisterFixtureRow::id);
        return rows.stream().sorted(comparator).map(r -> Long.toString(r.id())).toList();
    }

    private void assertRegisterSlice(String url, String token, List<String> ordered, int page, int size) throws Exception {
        var response = get(url, token);
        assertConfigured(response, 200);
        var content = JsonPath.<List<String>>read(response.body(), "$.content[*].id");
        long offset = (long) page * size;
        int from = (int) Math.min(offset, ordered.size());
        int to = Math.min(from + size, ordered.size());
        assertThat(content).as("register %s", url).containsExactlyElementsOf(ordered.subList(from, to)).doesNotHaveDuplicates();
        assertThat(JsonPath.<Map<String, Object>>read(response.body(), "$"))
                .containsOnlyKeys("content", "page", "size", "totalElements", "totalPages", "first", "last");
        assertThat(JsonPath.<Number>read(response.body(), "$.page").intValue()).isEqualTo(page);
        assertThat(JsonPath.<Number>read(response.body(), "$.size").intValue()).isEqualTo(size);
        assertThat(JsonPath.<Number>read(response.body(), "$.totalElements").longValue()).isEqualTo(ordered.size());
        long pages = (ordered.size() + (long) size - 1) / size;
        assertThat(JsonPath.<Number>read(response.body(), "$.totalPages").longValue()).isEqualTo(pages);
        assertThat(JsonPath.<Boolean>read(response.body(), "$.first")).isEqualTo(page == 0);
        assertThat(JsonPath.<Boolean>read(response.body(), "$.last")).isEqualTo(page + 1L >= pages);
    }

    private void assertR2ReferenceSort(String base, String token, String field, List<String> ids,
            List<Integer> ascending, List<Integer> descending) throws Exception {
        for (boolean desc : List.of(false, true)) {
            var expected = (desc ? descending : ascending).stream().map(ids::get).toList();
            String sorted = base + "&sort=" + field + (desc ? ",desc" : ",asc");
            assertRegisterSlice(sorted + "&page=0&size=100", token, expected, 0, 100);
            for (int page = 0; page <= expected.size(); page++)
                assertRegisterSlice(sorted + "&page=" + page + "&size=1", token, expected, page, 1);
        }
    }

    private void assertRegisterDenied(String url, String token) throws Exception {
        var denial = get(url, token);
        assertProblem(denial, 403, "ACCESS_DENIED");
        assertThat(denial.body()).doesNotContain("totalElements", "totalPages", "installationFacility");
    }

    private void assertRegisterCoverage(String base, String prefix, String read, String write,
            List<RegisterFixtureRow> rows, List<String> sortFields, Map<String, Long> filters,
            long foreignCompany, boolean protectedOwner) throws Exception {
        assertThat(rows).hasSize(3);
        String search = base + "&search=" + prefix.toLowerCase(java.util.Locale.ROOT);
        var expected = registerExpectedOrder(rows, "code", false);
        assertRegisterSlice(search + "&page=0", read, expected, 0, 25);
        assertRegisterSlice(search + "&page=0&size=100", read, expected, 0, 100);
        var actualPage = get(search + "&page=0&size=100", read);
        assertConfigured(actualPage, 200);
        var actualRows = JsonPath.<List<Map<String, Object>>>read(actualPage.body(), "$.content");
        for (var row : rows) {
            assertThat(actualRows.stream().filter(item -> Long.toString(row.id()).equals(item.get("id"))).toList())
                    .singleElement().satisfies(item -> {
                        assertThat(item).containsEntry("code", row.code());
                        if (prefix.equals("B07_SYS_")) assertThat(item.get("name")).isNotNull();
                        else assertThat(item).containsEntry("name", row.name());
                        if (row.serial() != null) assertThat(item).containsEntry("serialNumber", row.serial());
                        if (row.length() != null)
                            assertThat(new BigDecimal(item.get("lengthKm").toString())).isEqualByComparingTo(row.length());
                    });
        }
        for (int page = 0; page <= 3; page++)
            assertRegisterSlice(search + "&page=" + page + "&size=1", read, expected, page, 1);
        assertRegisterSlice(search + "_NO_MATCH&page=0", read, List.of(), 0, 25);
        String combined = "";
        for (var field : sortFields) {
            for (boolean descending : List.of(false, true)) {
                var order = registerExpectedOrder(rows, field, descending);
                String sorted = search + "&sort=" + field + (descending ? ",desc" : ",asc");
                // Distinct records and ties must retain stable ID order across pages.
                assertRegisterSlice(sorted + "&page=0&size=100", read, order, 0, 100);
                for (int page = 0; page < rows.size(); page++)
                    assertRegisterSlice(sorted + "&page=" + page + "&size=1", read, order, page, 1);
            }
        }
        for (var filter : filters.entrySet()) {
            String parameter = "&" + filter.getKey() + "=";
            assertRegisterSlice(search + "&page=0" + parameter + filter.getValue(), read, expected, 0, 25);
            combined += parameter + filter.getValue();
            if (protectedOwner && List.of("ownerId", "managerId").contains(filter.getKey()))
                assertRegisterDenied(search + "&page=0" + parameter + foreignCompany, read);
            else {
                long absent = filter.getKey().equals("ownerId") ? foreignCompany : Long.MAX_VALUE;
                assertRegisterSlice(search + "&page=0" + parameter + absent, read, List.of(), 0, 25);
            }
            assertConfigured(get(search + "&page=0" + parameter + "0", read), 400);
            assertConfigured(get(search + "&page=0" + parameter + "bad", read), 400);
        }
        assertRegisterSlice(search + "&page=0" + combined, read, expected, 0, 25);
        for (String invalid : List.of("page=-1", "page=2147483647&size=100", "page=0&size=0",
                "page=0&size=-1", "page=0&size=101", "page=0&size=bad", "page=0&sort=code,sideways",
                "page=0&sort=unknown,asc", "page=0&sort=code", "page=0&afterId=0",
                "page=0&limit=1", "page=0&page=1", "page=0&size=", "page=0&unknown=1",
                "page=0&search=another")) {
            assertConfigured(get(search + "&" + invalid, read), 400);
        }
        assertConfigured(get(base + "&page=0&search=" + "x".repeat(161), read), 400);
        assertConfigured(get(base + "&size=1", read), 400);
        // Omitting page selects legacy cursor only on the three dual-mode routes.
        boolean independentPipeline = prefix.equals("B07_PIPE_");
        assertConfigured(get(search, read), independentPipeline ? 400 : 200);
        assertConfigured(get(search + "&page=", read), 400);
        assertConfigured(get(search + "&page=bad", read), 400);
        assertConfigured(get(search + "&page=0", null), 401);
        assertRegisterDenied(search + "&page=0", write);
        assertRegisterDenied(base.substring(0, base.indexOf('?')) + "?companyId=" + foreignCompany
                + "&page=0&search=" + prefix, read);
    }

    private void assertRegisterOpenApi(String document, String path, String pageSchema,
            String entrySchema, List<String> filters, List<String> entryProperties, boolean cursor) {
        var operation = "$.paths['" + path + "'].get";
        var parameters = JsonPath.<List<Map<String, Object>>>read(document, operation + ".parameters");
        var names = parameters.stream().map(p -> (String) p.get("name")).toList();
        assertThat(names).contains("companyId", "page", "size", "search", "sort")
                .containsAll(filters);
        assertThat(parameters.stream().filter(p -> "page".equals(p.get("name"))).toList())
                .singleElement().satisfies(p -> assertThat(Boolean.TRUE.equals(p.get("required"))).isEqualTo(!cursor));
        if (cursor) assertThat(names).contains("afterId");
        var schemaRoot = "$.components.schemas.";
        var props = JsonPath.<Map<String, Object>>read(document, schemaRoot + pageSchema + ".properties");
        assertThat(props).containsOnlyKeys("content", "page", "size", "totalElements", "totalPages", "first", "last");
        assertThat(JsonPath.<String>read(document, schemaRoot + pageSchema + ".properties.content.items['$ref']"))
                .isEqualTo("#/components/schemas/" + entrySchema);
        assertThat(JsonPath.<Map<String, Object>>read(document, schemaRoot + entrySchema + ".properties").keySet())
                .containsExactlyInAnyOrderElementsOf(entryProperties);
    }

    private static void assertConfigured(HttpResponse<String> response, int status) {
        assertThat(response.statusCode()).isEqualTo(status);
        assertThat(response.headers().firstValue("Cache-Control"))
                .hasValueSatisfying(value -> assertThat(value).contains("no-store"));
    }

    private record MapCuratorSetup(Companies companies, long administrator, String token) {}

    @Test
    void serializesFacilityAppointmentsHierarchyAndRollsBackFailedChanges() throws Exception {
        var setup = mapCuratorSetup();
        long company = setup.companies().first();
        String query = "?companyId=" + company;
        String admin = setup.token();
        long a = createAccount(company, "facility-a");
        long b = createAccount(company, "facility-b");
        long other = createAccount(setup.companies().second(), "facility-other");
        long view = facilityRole(admin, "FAC_READ", "read");
        long edit = facilityRole(admin, "FAC_MANAGE", "manage");
        long mixed = facilityRole(admin, "FAC_MIXED", "read", "manage");
        String fields = "'readRoleId':%d,'manageRoleId':%d";
        String pair = facilityBody(fields, view, edit);
        String first = appointFacility(a, query);
        String second = appointFacility(b, query);
        assertConfigured(post(first, facilityBody(fields, view, view), admin), 409);
        assertConfigured(post(first, facilityBody(fields, mixed, edit), admin), 409);
        assertProblem(post(appointFacility(setup.administrator(), query), pair, admin), 403, "ACCESS_DENIED");
        assertProblem(post(appointFacility(other, query), pair, admin), 403, "ACCESS_DENIED");
        long service = createAccount(company, "fac-machine");
        jdbc.update("UPDATE T_10_01_08 SET F_08=(SELECT F_00 FROM T_10_01_07 WHERE F_01='SERVICE') WHERE F_00=?", service);
        assertProblem(post(appointFacility(service, query), pair, admin), 403, "ACCESS_DENIED");
        String grants = "SELECT COUNT(*) FROM T_10_01_15 WHERE F_09 IN (?,?)";
        String markers = "SELECT COUNT(*) FROM T_20_02_01 WHERE F_02='facility-manager.initialize'";
        breakOrganizationAudit();
        try {
            assertConfigured(post(first, pair, admin), 503);
        } finally {
            jdbc.execute("DROP TRIGGER hyflo_test_org_audit_failure");
        }
        assertThat(jdbc.queryForObject(grants, Long.class, view, edit)).isZero();
        assertThat(jdbc.queryForObject(markers, Long.class)).isZero();
        var one = client.sendAsync(postRequest(first, pair, admin), HttpResponse.BodyHandlers.ofString());
        var two = client.sendAsync(postRequest(second, pair, admin), HttpResponse.BodyHandlers.ofString());
        var left = one.get(25, java.util.concurrent.TimeUnit.SECONDS);
        var right = two.get(25, java.util.concurrent.TimeUnit.SECONDS);
        assertThat(List.of(left.statusCode(), right.statusCode())).containsExactlyInAnyOrder(201, 409);
        assertThat(jdbc.queryForObject(grants, Long.class, view, edit)).isEqualTo(2);
        assertThat(jdbc.queryForObject(markers, Long.class)).isOne();
        boolean won = left.statusCode() == 201;
        long winner = won ? a : b;
        String token = login(won ? "facility-a" : "facility-b");
        var network = createNetworkFixture(setup.companies(), setup.administrator(), won ? b : a, true);
        long product = new TransactionTemplate(transactions).execute(tx -> mapProduct("FAC_ROLLBACK", true).getId());
        String row = FACILITIES + "/" + network.station();
        String points = "SELECT COUNT(*) FROM T_10_03_07";
        long before = jdbc.queryForObject(points, Long.class);
        breakOrganizationAudit();
        try {
            var failure = putOrganization(row + "/location" + query, replacement(0), token);
            assertConfigured(failure, 503);
            assertThat(failure.body()).doesNotContain("synthetic organization", "T_20_", "Fresh");
            assertConfigured(post(row + "/products" + query,
                    facilityBody("'productId':'%d','expectedVersion':'0'", product), token), 503);
        } finally {
            jdbc.execute("DROP TRIGGER hyflo_test_org_audit_failure");
        }
        assertThat(jdbc.queryForObject(points, Long.class)).isEqualTo(before);
        assertThat(get(row + "/products" + query, token).body()).doesNotContain("FAC_ROLLBACK");
        assertThat(facilityResult(get(row + query, token), 200, 0)).contains("35.125");
        String parent = "'parentFacilityId':'%d','expectedVersion':'0'";
        String sibling = FACILITIES + "/" + network.siblingFacility();
        try (var pool = java.util.concurrent.Executors.newVirtualThreadPerTaskExecutor()) {
            var x = pool.submit(() -> putOrganization(row + "/parent" + query,
                    facilityBody(parent, network.siblingFacility()), token));
            var y = pool.submit(() -> putOrganization(sibling + "/parent" + query,
                    facilityBody(parent, network.station()), token));
            assertThat(List.of(x.get().statusCode(), y.get().statusCode())).containsExactlyInAnyOrder(200, 409);
        }
        for (String field : List.of("readGrant", "manageGrant")) {
            long grant = JsonPath.<Number>read((won ? left : right).body(), "$." + field + ".id").longValue();
            assertConfigured(post(alarmGrants(winner) + "/" + grant + "/revoke" + query, "", admin), 204);
        }
        assertConfigured(post(won ? second : first, pair, admin), 409);
        assertProblem(get(row + query, token), 403, "ACCESS_DENIED");
    }
    private static final String SYSTEMS = "/v1/topology/systems";

    private static String networkBody(String fields, Object... values) {
        return ("{" + fields.formatted(values) + ",'reason':'Synthetic topology test'}").replace('\'', '"');
    }

    private long topologyRole(String token, String code, String... verbs) throws Exception {
        long role = responseId(post("/v1/platform/roles", networkBody(
                "'code':'%s','displayName':'Synthetic role','platformRole':false", code), token), 201);
        for (String verb : verbs) {
            long id = jdbc.queryForObject("SELECT F_00 FROM T_10_01_09 WHERE F_01=?", Long.class, "topology." + verb);
            assertConfigured(post("/v1/platform/roles/" + role + "/permissions/" + id + "/associate",
                    "{\"reason\":\"Synthetic role setup\"}", token), 204);
        }
        return role;
    }

    private static String appointNetwork(long user, String company) {
        return alarmGrants(user) + "/network-manager-initialize" + company;
    }


    private static String change(int version, String fields, Object... values) {
        return networkBody("'expectedVersion':'%d'".formatted(version)
                + (fields.isEmpty() ? "" : "," + fields.formatted(values)));
    }

    private static String acknowledged(HttpResponse<String> response, int status, int version) {
        assertConfigured(response, status);
        assertThat(JsonPath.<String>read(response.body(), "$.version")).isEqualTo(Integer.toString(version));
        return JsonPath.read(response.body(), "$.resourceId");
    }

    private static String edgeFields(NetworkFixture network) {
        return ("'from':{'newNode':{'code':'NET_FROM','name':'Origin','facilityId':'%d'}},"
                + "'to':{'newNode':{'code':'NET_TO','name':'Destination','facilityId':'%d'}},"
                + "'connectionTypeId':'%d','flowDirectionId':'%d'").formatted(network.station(),
                        network.siblingFacility(), network.connectionType(), network.flowDirection());
    }

    @Test
    void managesAuthorizedCoreNetworkAndRecordedGeometryReadback() throws Exception {
        var setup = mapCuratorSetup();
        long company = setup.companies().first();
        String query = "?companyId=" + company;
        String admin = setup.token();
        long manager = createAccount(company, "fac-manager");
        long reader = createAccount(company, "fac-reader");
        long writer = createAccount(company, "fac-writer");
        var network = createNetworkFixture(setup.companies(), setup.administrator(), reader, true);
        String token = login("fac-manager");
        String read = login("fac-reader");
        String write = login("fac-writer");
        assertProblem(get(SYSTEMS + query, null), 401, "AUTHENTICATION_REQUIRED");
        assertProblem(get(SYSTEMS + query, token), 403, "ACCESS_DENIED");
        assertConfigured(get(SYSTEMS + query + "&page=0", null), 401);
        assertConfigured(get(SYSTEMS + query + "&page=0", token), 403);
        long view = topologyRole(admin, "NET_VIEW", "read");
        long edit = topologyRole(admin, "NET_EDIT", "manage");
        String pair = networkBody("'readRoleId':%d,'manageRoleId':%d", view, edit);
        assertConfigured(post(appointNetwork(manager, query), pair, admin), 201);
        long identity = jdbc.queryForObject("SELECT F_00 FROM T_10_01_04 WHERE F_01='IDENTITY_ADMIN'", Long.class);
        Instant end = Instant.now().truncatedTo(java.time.temporal.ChronoUnit.SECONDS).plusSeconds(1800);
        long temporary = responseId(post(alarmGrants(manager) + query, grantBody(identity, end), admin), 201);
        long grant = responseId(post(alarmGrants(reader) + query, grantBody(view, end.minusSeconds(60)), token), 201);
        assertConfigured(post(alarmGrants(writer) + query, grantBody(edit, end.minusSeconds(60)), token), 201);
        assertConfigured(post(alarmGrants(manager) + "/" + temporary + "/revoke" + query, "", admin), 204);
        assertProblem(get(SYSTEMS + query, write), 403, "ACCESS_DENIED");
        assertConfigured(get(SYSTEMS + query + "&page=0", write), 403);
        assertConfigured(get(SYSTEMS + query + "&page=0&size=101", read), 400);
        assertConfigured(get(SYSTEMS + query + "&page=0&afterId=0", read), 400);
        assertConfigured(get(SYSTEMS + query + "&size=1", read), 400);
        assertConfigured(get(SYSTEMS + query + "&sort=code,asc", read), 400);
        assertConfigured(get(SYSTEMS + query + "&page=0&page=1", read), 400);
        assertConfigured(get(SYSTEMS + query + "&page=0&size=", read), 400);
        assertConfigured(get(SYSTEMS + query + "&page=0&search=", read), 400);
        assertConfigured(get(SYSTEMS + query + "&page=0&unknown=1", read), 400);
        assertConfigured(get(SYSTEMS + query + "&page=0&limit=1", read), 400);
        assertConfigured(get(SYSTEMS + query + "&afterId=0&afterId=1", read), 400);
        assertConfigured(get(SYSTEMS + query + "&page=0&sort=unknown,asc", read), 400);
        var data = partyData();
        long product = new TransactionTemplate(transactions).execute(tx -> mapProduct("NET_GAS", true).getId());
        long supplier = new TransactionTemplate(transactions).execute(tx -> {
            var party = new Party("NET_SUP", "Supplier", null, null, null, "Private tax", null,
                    entityManager.find(PartyType.class, data.type()), entityManager.find(PartyStatus.class, data.status()));
            entityManager.persist(party);
            return party.getId();
        });
        var catalog = new java.util.HashMap<String, String>();
        for (String key : List.of("owners", "system-types", "pipeline-types", "operational-statuses", "products",
                "facilities", "parties", "connection-types", "flow-directions")) {
            var choices = get("/v1/topology/lookups/" + key + query, read);
            assertConfigured(choices, 200);
            assertThat(choices.body()).doesNotContain("Private tax", "R06_FOREIGN_STATION");
            catalog.put(key, JsonPath.read(choices.body(), "$.items[0].id"));
        }
        assertThat(catalog.get("products")).isEqualTo(Long.toString(product));
        assertThat(catalog.get("parties")).isEqualTo(Long.toString(supplier));
        String status = catalog.get("operational-statuses");
        String create = networkBody("'code':'NET_SYSTEM','nameEn':'Network','ownerOrganizationUnitId':'%d',"
                + "'pipelineSystemTypeId':'%s','operationalStatusId':'%s'", company, catalog.get("system-types"), status);
        assertProblem(post(SYSTEMS + query, create, read), 403, "ACCESS_DENIED");
        assertProblem(get(SYSTEMS + "/" + network.foreign() + query, read), 403, "ACCESS_DENIED");
        assertProblem(get(SYSTEMS + "/99999999" + query, read), 403, "ACCESS_DENIED");
        String systemId = acknowledged(post(SYSTEMS + query, create, write), 201, 0);
        String system = SYSTEMS + "/" + systemId;
        assertConfigured(post(SYSTEMS + query, create, write), 409);
        assertThat(get(SYSTEMS + query + "&search=net_", read).body()).contains("NET_SYSTEM").doesNotContain("R06_SELECTED");
        acknowledged(putOrganization(system + "/product" + query, change(0, "'productId':'%d'", product), write), 200, 1);
        assertThat(JsonPath.<String>read(get(system + query, read).body(), "$.version")).isEqualTo("1");
        String pipes = system + "/pipelines";
        String pipeline = change(1, "'code':'NET_LINE','name':'Synthetic line','nominalDiameter':'DN500',"
                + "'lengthKm':'10','ownerOrganizationUnitId':'%d','pipelineTypeId':'%s','operationalStatusId':'%s',"
                + "'departureFacilityId':'%d','arrivalFacilityId':'%d'", company, catalog.get("pipeline-types"),
                status, network.station(), network.siblingFacility());
        String pipeId = acknowledged(post(pipes + query, pipeline, write), 201, 2);
        String pipe = pipes + "/" + pipeId;
        String independentPipe = "/v1/topology/pipelines/" + pipeId;
        var independent = get(independentPipe + query, read);
        assertConfigured(independent, 200);
        var nested = get(pipe + query, read);
        assertConfigured(nested, 200);
        assertThat(JsonPath.<Map<String, Object>>read(independent.body(), "$"))
                .isEqualTo(JsonPath.<Map<String, Object>>read(nested.body(), "$"))
                .containsEntry("systemId", systemId).containsEntry("pipelineId", pipeId)
                .containsEntry("version", "2");
        assertProblem(get(independentPipe + query, null), 401, "AUTHENTICATION_REQUIRED");
        for (var rejected : List.of(get(independentPipe + query, write),
                get(independentPipe + "?companyId=" + setup.companies().second(), read),
                get("/v1/topology/pipelines/9223372036854775807" + query, read))) {
            assertNetworkDenied(rejected);
            assertThat(JsonPath.<Map<String, Object>>read(rejected.body(), "$"))
                    .doesNotContainKeys("pipelineId", "systemId", "version", "revisionBlocked", "ownerOrganizationUnitId");
        }
        assertConfigured(get("/v1/topology/pipelines/not-an-id" + query, read), 400);
        assertRegisterPage(SYSTEMS + query + "&page=0&size=1&search=NET_SYSTEM", read, systemId);
        assertProblem(get(SYSTEMS + "?companyId=" + setup.companies().second() + "&page=0", read), 403, "ACCESS_DENIED");
        assertProblem(get("/v1/topology/pipelines?companyId=" + setup.companies().second() + "&page=0", read), 403, "ACCESS_DENIED");
        assertRegisterBeyondLast(SYSTEMS + query + "&page=1&size=1&search=NET_SYSTEM", read);
        assertRegisterBeyondLast("/v1/topology/pipelines" + query + "&page=1&size=1&search=NET_LINE", read);
        assertRegisterPage("/v1/topology/pipelines" + query + "&page=0&size=1&search=NET_LINE", read, pipeId);
        assertRegisterPage("/v1/topology/pipelines" + query + "&page=0&size=1&search=NET_LINE&systemId=" + systemId, read, pipeId);
        assertConfigured(get("/v1/topology/pipelines" + query + "&page=0", write), 403);
        assertConfigured(get("/v1/topology/pipelines" + query + "&size=1", read), 400);
        assertConfigured(get("/v1/topology/pipelines" + query + "&page=0&page=1", read), 400);
        assertConfigured(get("/v1/topology/pipelines" + query + "&page=0&afterId=0", read), 400);
        assertConfigured(get("/v1/topology/pipelines" + query + "&page=0&size=", read), 400);
        assertConfigured(get("/v1/topology/pipelines" + query + "&page=0&unknown=1", read), 400);
        assertConfigured(post(pipes + query, pipeline, write), 409);
        assertThat(JsonPath.<String>read(get(pipe + query, read).body(), "$.version")).isEqualTo("2");
        assertProblem(get(SYSTEMS + "/" + network.empty() + "/pipelines/" + pipeId + query, read), 403, "ACCESS_DENIED");
        String sections = pipe + "/segments";
        String interval = "'code':'NET_SEG','name':'Section','outsideDiameterMm':'500','wallThicknessMm':'10',"
                + "'lengthKm':'9','startPointKm':'0','endPointKm':'9','operationalStatusId':'%s',"
                + "'departureFacilityId':'%d','arrivalFacilityId':'%d'";
        String segId = acknowledged(post(sections + query, change(2, interval, status, network.station(),
                network.siblingFacility()), token), 201, 3);
        String segment = sections + "/" + segId;
        assertConfigured(post(sections + query, change(3, interval.replace("NET_SEG", "OVERLAP"), status,
                network.station(), network.siblingFacility()), token), 409);
        String technical = "'nominalDiameter':'DN600','nominalThickness':null,'nominalRoughness':null,"
                + "'nominalConstructionMaterial':null,'lengthKm':'%s','designMaxPressureBarAbsolute':'70',"
                + "'designMinPressureBarAbsolute':null,'operatingMaxPressureBarAbsolute':'60',"
                + "'operatingMinPressureBarAbsolute':null,'designCapacity':null,'operatingCapacity':null";
        assertConfigured(putOrganization(pipe + "/technical" + query, change(3, technical, "7"), token), 409);
        acknowledged(putOrganization(pipe + "/technical" + query, change(3, technical, "11"), token), 200, 4);
        String points = segment + "/coordinates";
        String point = "'sequence':%d,'latitudeDeg':'%s','longitudeDeg':'3.25','chainageKm':%s";
        assertConfigured(post(points + query, change(4, point, 1, "91", "null"), token), 400);
        assertConfigured(post(points + query, change(4, point, 1, "35.12345678", "null"), token), 400);
        assertConfigured(post(points + query, change(4, point + ",'unknown':1", 1, "35", "null"), token), 400);
        String first = acknowledged(post(points + query, change(4, point, 1, "35", "'1'"), token), 201, 5);
        acknowledged(post(points + query, change(5, point, 2, "35.1", "null"), token), 201, 6);
        assertConfigured(post(points + query, change(6, point, 3, "35.2", "'0'"), token), 409);
        acknowledged(post(points + query, change(6, point, 3, "35.2", "'8'"), token), 201, 7);
        acknowledged(putOrganization(points + "/" + first + query, change(7, "'latitudeDeg':'35.025',"
                + "'longitudeDeg':'3.25','elevationM':'123.625','chainageKm':'1'"), token), 200, 8);
        assertThat(JsonPath.<List<Integer>>read(get(points + query + "&afterSequence=1", read).body(),
                "$.items[*].sequence")).containsExactly(2, 3);
        String bounds = "'startPointKm':'0','endPointKm':'%s'";
        assertConfigured(putOrganization(segment + "/chainage" + query, change(8, bounds, "7"), token), 409);
        acknowledged(putOrganization(segment + "/chainage" + query, change(8, bounds, "10"), token), 200, 9);
        String edges = system + "/connections";
        String edge = "'code':'NET_EDGE','pipelineSegmentId':'" + segId + "'," + edgeFields(network);
        String edgeId = acknowledged(post(edges + query, change(9, edge), token), 201, 10);
        var connection = get(edges + query, read);
        String from = JsonPath.read(connection.body(), "$.items[0].fromNodeId");
        String to = JsonPath.read(connection.body(), "$.items[0].toNodeId");
        acknowledged(putOrganization(system + "/nodes/" + from + query,
                change(10, "'name':'Corrected origin'"), token), 200, 11);
        String mismatch = change(11, "'departureFacilityId':'%d','arrivalFacilityId':null", network.siblingFacility());
        assertConfigured(putOrganization(segment + "/endpoints" + query, mismatch, token), 409);
        String correction = "'from':{'nodeId':'%s'},'to':{'nodeId':'%s'},'pipelineSegmentId':null,"
                + "'connectionTypeId':'%d','flowDirectionId':'%d'";
        acknowledged(putOrganization(edges + "/" + edgeId + query,
                change(11, correction, from, to, network.connectionType(), network.flowDirection()), token), 200, 12);
        String suppliers = pipe + "/suppliers";
        String supply = "'partyId':'%d','pipelineSegmentId':'%s','supplyDate':null,'contractReference':null,'batchReference':%s";
        String link = acknowledged(post(suppliers + query, change(12, supply, supplier, segId, "null"), token), 201, 13);
        acknowledged(putOrganization(suppliers + "/" + link + query,
                change(13, supply, supplier, segId, "'B1'"), token), 200, 14);
        assertThat(get(suppliers + query, read).body()).contains("B1", "Supplier").doesNotContain("Private tax");
        String links = system + "/facilities";
        assertProblem(post(links + query, change(14, "'facilityId':'%d'", network.foreignFacility()), token), 403, "ACCESS_DENIED");
        String dependent = acknowledged(post(links + query, change(14, "'facilityId':'%d'", network.station()), token), 201, 15);
        assertConfigured(post(links + "/" + dependent + "/unlink" + query, change(15, ""), token), 409);
        var beforeLink = get(SHARED_FACILITIES, admin);
        assertSharedMapPage(beforeLink);
        assertThat(beforeLink.body()).contains("R06_STATION", "R06_PAGE_0");
        String safe = acknowledged(post(links + query, change(15, "'facilityId':'%d'", network.pageIds().getFirst()), token), 201, 16);
        var linkedMap = get(SHARED_FACILITIES, admin);
        assertSharedMapPage(linkedMap);
        assertThat(JsonPath.<List<String>>read(linkedMap.body(), "$.items[*].assetId"))
                .containsExactlyElementsOf(JsonPath.<List<String>>read(beforeLink.body(), "$.items[*].assetId"));
        acknowledged(post(links + "/" + safe + "/unlink" + query, change(16, ""), token), 200, 17);
        var unlinkedMap = get(SHARED_FACILITIES, admin);
        assertSharedMapPage(unlinkedMap);
        assertThat(JsonPath.<List<String>>read(unlinkedMap.body(), "$.items[*].assetId"))
                .containsExactlyElementsOf(JsonPath.<List<String>>read(beforeLink.body(), "$.items[*].assetId"));
        String workspace = "/v1/workspace/network/pipelines/" + pipeId;
        var geometry = get(workspace + "/geometry", admin);
        assertWorkspaceRead(geometry);
        assertThat(geometry.body()).contains("123.625", "35.025", "DN600");
        assertThat(get("/v1/network/map/pipelines/" + pipeId + "/geometry", admin).body()).contains("35.025");
        assertSchematic(get(workspace + "/schematic", admin), "pipeline-system:" + systemId);
        // The company-scoped topology reader has no network.read grant.
        // Independent owner admission must not expand operational data access.
        assertNetworkDenied(get(workspace + "/geometry", read));
        assertNetworkDenied(get(workspace + "/schematic", read));
        acknowledged(putOrganization(pipe + "/lifecycle" + query, change(17, "'installationDate':null,"
                + "'commissioningDate':null,'decommissioningDate':null,'retirementDate':'2020-01-01'"), token), 200, 18);
        assertNetworkDenied(get(workspace + "/geometry", admin));
        var retiredOwner = get(independentPipe + query, read);
        assertConfigured(retiredOwner, 200);
        var retiredNested = get(pipe + query, read);
        assertConfigured(retiredNested, 200);
        assertThat(JsonPath.<Map<String, Object>>read(retiredOwner.body(), "$"))
                .isEqualTo(JsonPath.<Map<String, Object>>read(retiredNested.body(), "$"))
                .containsEntry("systemId", systemId).containsEntry("pipelineId", pipeId)
                .containsEntry("version", "18").containsEntry("retirementDate", "2020-01-01");
        assertRegisterPage("/v1/topology/pipelines" + query + "&page=0&size=1&search=NET_LINE", read, pipeId);
        assertThat(JsonPath.<String>read(get(system + query, read).body(), "$.version")).isEqualTo("18");
        // Generating the complete OpenAPI document on first access includes all modules.
        var api = client.send(HttpRequest.newBuilder(uri("/api-docs")).timeout(Duration.ofSeconds(60))
                .header("Authorization", "Bearer " + token).GET().build(), HttpResponse.BodyHandlers.ofString());
        assertThat(api.statusCode()).isEqualTo(200);
        assertThat(JsonPath.<Map<String, Object>>read(api.body(), "$.components.schemas.TopologyCommandResult.properties"))
                .containsOnlyKeys("systemId", "version", "resourceId");
        String systemPath = SYSTEMS + "/{systemId}";
        String segmentPath = systemPath + "/pipelines/{pipelineId}/segments/{segmentId}";
        for (var contract : Map.of(SYSTEMS, List.of("post", "SystemCreate", "201", "TopologyCommandResult"),
                segmentPath + "/chainage", List.of("put", "SegmentChainage", "200", "TopologyCommandResult"),
                segmentPath + "/coordinates/{coordinateId}", List.of("put", "CoordinateCorrection", "200", "TopologyCommandResult"),
                systemPath + "/connections", List.of("post", "ConnectionCreate", "201", "TopologyCommandResult"),
                systemPath + "/facilities/{associationId}/unlink", List.of("post", "VersionedReason", "200", "TopologyCommandResult"),
                "/v1/identity/users/{userId}/role-grants/network-manager-initialize",
                List.of("post", "InitializeNetworkManagerRequest", "201", "NetworkManagerAppointmentResponse")).entrySet()) {
            var expected = contract.getValue();
            String op = "$.paths['" + contract.getKey() + "']." + expected.getFirst();
            assertThat(JsonPath.<String>read(api.body(), op + ".requestBody.content['application/json'].schema['$ref']"))
                    .endsWith("/" + expected.get(1));
            assertThat(JsonPath.<Map<String, Object>>read(api.body(), op + ".responses['" + expected.get(2) + "'].content"))
                    .values().anySatisfy(schema -> assertThat(schema.toString()).contains("#/components/schemas/" + expected.getLast()));
        }
        assertThat(JsonPath.<Map<String, Object>>read(api.body(), "$.paths['/v1/topology/systems'].get.responses['200']"))
                .asString().contains("SystemPage", "SystemRegisterPage");
        assertThat(JsonPath.<Map<String, Object>>read(api.body(), "$.paths['/v1/topology/pipelines'].get.responses['200']"))
                .asString().contains("PipelineRegisterPage");

        var independentContract = "$.paths['/v1/topology/pipelines/{pipelineId}'].get";
        var nestedContract = "$.paths['" + systemPath + "/pipelines/{pipelineId}'].get";
        assertThat(JsonPath.<Map<String, Object>>read(api.body(), independentContract + ".responses['200'].content"))
                .isEqualTo(JsonPath.<Map<String, Object>>read(api.body(), nestedContract + ".responses['200'].content"));
        var independentParameters = JsonPath.<List<Map<String, Object>>>read(api.body(), independentContract + ".parameters");
        assertThat(independentParameters).anySatisfy(parameter -> assertThat(parameter)
                .containsEntry("name", "pipelineId").containsEntry("in", "path").containsEntry("required", true));
        assertThat(independentParameters).anySatisfy(parameter -> assertThat(parameter)
                .containsEntry("name", "companyId").containsEntry("in", "query").containsEntry("required", true));
        assertThat(independentParameters.stream().map(parameter -> parameter.get("name")).toList())
                .doesNotContain("systemId");

        var registerSystems = new ArrayList<RegisterFixtureRow>();
        var registerPipelines = new ArrayList<RegisterFixtureRow>();
        var hiddenPipelineIds = new ArrayList<Long>();
        var registerFilters = new HashMap<String, Long>();
        var lineFilters = new HashMap<String, Long>();
        new TransactionTemplate(transactions).executeWithoutResult(tx -> {
            var source = entityManager.find(PipelineSystem.class, Long.valueOf(systemId));
            var line = entityManager.find(Pipeline.class, Long.valueOf(pipeId));
            PipelineSystem parent = null;
            PipelineSystem foreignParent = null;
            for (int i = 0; i < 5; i++) {
                boolean foreign = i == 3;
                boolean wildcardDecoy = i == 4;
                String code = wildcardDecoy ? "B07XSYS_DECOY" : "B07_SYS_" + List.of("C", "A", "B", "FOREIGN").get(i);
                String english = i == 0 ? "B07%literal" : i == 1 ? "B07Xliteral" : "B07 English " + i;
                var record = new PipelineSystem(code, null, wildcardDecoy ? "Decoy" : "B07 French " + i, english,
                        null, null, product, foreign ? setup.companies().second() : company,
                        source.getPipelineSystemType(), source.getOperationalStatus());
                entityManager.persist(record);
                if (foreign) foreignParent = record;
                if (!foreign && !wildcardDecoy) {
                    registerSystems.add(new RegisterFixtureRow(record.getId(), code, record.getNameEn(), null, null));
                    if (parent == null) parent = record;
                }
            }
            registerFilters.put("ownerId", company);
            registerFilters.put("productId", product);
            registerFilters.put("systemTypeId", source.getPipelineSystemType().getId());
            registerFilters.put("statusId", source.getOperationalStatus().getId());
            for (int i = 0; i < 5; i++) {
                boolean foreign = i == 3;
                boolean wildcardDecoy = i == 4;
                String code = wildcardDecoy ? "B07XPIPE_DECOY" : "B07_PIPE_" + List.of("C", "A", "B", "FOREIGN").get(i);
                String name = i == 0 ? "Zulu" : "Alpha";
                BigDecimal length = BigDecimal.valueOf(i == 0 ? 20 : 10);
                var record = new Pipeline(code, name, "DN500", null, length, null, null, null,
                        null, null, null, null, null, null, null, null, null,
                        foreign ? setup.companies().second() : company, null, null,
                        parent, line.getPipelineType(), line.getOperationalStatus());
                entityManager.persist(record);
                if (foreign) hiddenPipelineIds.add(record.getId());
                if (!foreign && !wildcardDecoy) registerPipelines.add(new RegisterFixtureRow(record.getId(), code, name, length, null));
            }
            // Admitted pipeline owner alone must not expose a foreign parent system.
            var hiddenRootLine = new Pipeline("B07_PIPE_HIDDEN_ROOT", "Hidden root pipeline", "DN500",
                    null, BigDecimal.TEN, null, null, null, null, null, null, null,
                    null, null, null, null, null, company, null, null, foreignParent,
                    line.getPipelineType(), line.getOperationalStatus());
            entityManager.persist(hiddenRootLine);
            hiddenPipelineIds.add(hiddenRootLine.getId());
            lineFilters.put("ownerId", company);
            lineFilters.put("systemId", parent.getId());
            lineFilters.put("productId", product);
            lineFilters.put("pipelineTypeId", line.getPipelineType().getId());
            lineFilters.put("statusId", line.getOperationalStatus().getId());
        });
        assertThat(hiddenPipelineIds).hasSize(2);
        for (long hiddenId : hiddenPipelineIds) {
            var denied = get("/v1/topology/pipelines/" + hiddenId + query, read);
            assertNetworkDenied(denied);
            assertThat(JsonPath.<Map<String, Object>>read(denied.body(), "$"))
                    .doesNotContainKeys("pipelineId", "systemId", "version", "revisionBlocked", "ownerOrganizationUnitId");
            assertThat(denied.body()).doesNotContain("B07_PIPE_FOREIGN", "B07_PIPE_HIDDEN_ROOT", "Hidden root pipeline");
        }
        assertRegisterCoverage(SYSTEMS + query, "B07_SYS_", read, write, registerSystems,
                List.of("code", "id"), registerFilters, setup.companies().second(), false);
        assertRegisterCoverage("/v1/topology/pipelines" + query, "B07_PIPE_", read, write, registerPipelines,
                List.of("code", "id", "name", "lengthKm"), lineFilters, setup.companies().second(), false);
        assertRegisterSlice(SYSTEMS + query + "&search=b07%20french&page=0", read,
                registerExpectedOrder(registerSystems, "code", false), 0, 25);
        assertRegisterSlice(SYSTEMS + query + "&search=b07%25literal&page=0", read,
                List.of(Long.toString(registerSystems.getFirst().id())), 0, 25);
        assertRegisterOpenApi(api.body(), SYSTEMS, "SystemRegisterPage", "TopologySystemRegisterEntry",
                List.of("ownerId", "productId", "systemTypeId", "statusId"),
                List.of("id", "code", "name", "product", "systemType", "operationalStatus", "ownerOrganizationUnit"), true);
        assertRegisterOpenApi(api.body(), "/v1/topology/pipelines", "PipelineRegisterPage", "TopologyPipelineRegisterEntry",
                List.of("ownerId", "systemId", "productId", "pipelineTypeId", "statusId"),
                List.of("id", "code", "name", "pipelineSystem", "product", "pipelineType", "lengthKm",
                        "nominalDiameter", "operationalStatus", "ownerOrganizationUnit"), false);
        var r2Systems = new ArrayList<String>();
        var r2Pipelines = new ArrayList<String>();
        long r2ProductA = new TransactionTemplate(transactions).execute(tx -> {
            var source = entityManager.find(PipelineSystem.class, Long.valueOf(systemId));
            var line = entityManager.find(Pipeline.class, Long.valueOf(pipeId));
            long z = mapProduct("R2_REGISTER_Z", true).getId();
            long a = mapProduct("R2_REGISTER_A", false).getId();
            var statusZ = new OperationalStatus("R2_STATUS_Z", null, null, "Alpha", true);
            var statusA = new OperationalStatus("R2_STATUS_A", null, null, "Zulu", true);
            entityManager.persist(statusZ);
            entityManager.persist(statusA);
            Long[] products = {z, a, a, null, Long.MAX_VALUE};
            for (int i = 0; i < products.length; i++) {
                var r2Status = i == 1 || i == 2 ? statusA : statusZ;
                var root = new PipelineSystem("R2_SORT_SYS_" + List.of("C", "B", "A", "D", "E").get(i),
                        null, null, "R2 sort system", null, null, products[i],
                        company, source.getPipelineSystemType(), r2Status);
                entityManager.persist(root);
                r2Systems.add(Long.toString(root.getId()));
                var pipelineRow = new Pipeline("R2_SORT_PIPE_" + i, "R2 sort pipeline", "DN500",
                        null, BigDecimal.TEN, null, null, null, null, null, null, null, null,
                        null, null, null, null, company, null, null, root, line.getPipelineType(), r2Status);
                entityManager.persist(pipelineRow);
                r2Pipelines.add(Long.toString(pipelineRow.getId()));
            }
            return a;
        });
        for (var base : List.of(SYSTEMS + query + "&search=R2_SORT_SYS_",
                "/v1/topology/pipelines" + query + "&search=R2_SORT_PIPE_")) {
            var ids = base.startsWith(SYSTEMS) ? r2Systems : r2Pipelines;
            assertR2ReferenceSort(base, read, "product", ids, List.of(1, 2, 0, 3, 4), List.of(0, 1, 2, 3, 4));
            assertR2ReferenceSort(base, read, "status", ids, List.of(1, 2, 0, 3, 4), List.of(0, 3, 4, 1, 2));
            assertRegisterSlice(base + "&productId=" + r2ProductA + "&sort=product,desc&page=0&size=1",
                    read, List.of(ids.get(1), ids.get(2)), 0, 1);
            assertRegisterSlice(base + "&sort=product,asc&productId=9223372036854775806&page=0",
                    read, List.of(), 0, 25);
            assertRegisterDenied(base + "&sort=product,asc&page=0", write);
        }
        assertR2ReferenceSort("/v1/topology/pipelines" + query + "&search=R2_SORT_PIPE_", read,
                "pipelineSystem", r2Pipelines, List.of(2, 1, 0, 3, 4), List.of(4, 3, 0, 1, 2));
        assertConfigured(post(alarmGrants(reader) + "/" + grant + "/revoke" + query, "", admin), 204);
        assertProblem(get(pipe + query, read), 403, "ACCESS_DENIED");
        assertNetworkDenied(get(independentPipe + query, read));
        assertRegisterDenied(SYSTEMS + query + "&page=0", read);
        assertRegisterDenied("/v1/topology/pipelines" + query + "&page=0", read);
    }

    @Test
    void serializesNetworkAppointmentsRevisionGuardsAndRollsBackFailedChanges() throws Exception {
        var setup = mapCuratorSetup();
        long company = setup.companies().first();
        String query = "?companyId=" + company;
        String admin = setup.token();
        long a = createAccount(company, "facility-a");
        long b = createAccount(company, "facility-b");
        long other = createAccount(setup.companies().second(), "facility-other");
        long view = topologyRole(admin, "NET_READ", "read");
        long edit = topologyRole(admin, "NET_MANAGE", "manage");
        long mixed = topologyRole(admin, "NET_MIXED", "read", "manage");
        String fields = "'readRoleId':%d,'manageRoleId':%d";
        String pair = networkBody(fields, view, edit);
        String first = appointNetwork(a, query);
        String second = appointNetwork(b, query);
        assertConfigured(post(first, networkBody(fields, view, view), admin), 409);
        assertConfigured(post(first, networkBody(fields, mixed, edit), admin), 409);
        assertProblem(post(appointNetwork(setup.administrator(), query), pair, admin), 403, "ACCESS_DENIED");
        assertProblem(post(appointNetwork(other, query), pair, admin), 403, "ACCESS_DENIED");
        long service = createAccount(company, "fac-machine");
        jdbc.update("UPDATE T_10_01_08 SET F_08=(SELECT F_00 FROM T_10_01_07 WHERE F_01='SERVICE') WHERE F_00=?", service);
        assertProblem(post(appointNetwork(service, query), pair, admin), 403, "ACCESS_DENIED");
        String grants = "SELECT COUNT(*) FROM T_10_01_15 WHERE F_09 IN (?,?)";
        String markers = "SELECT COUNT(*) FROM T_20_02_01 WHERE F_02='network-manager.initialize'";
        breakOrganizationAudit();
        try {
            assertConfigured(post(first, pair, admin), 503);
        } finally {
            jdbc.execute("DROP TRIGGER hyflo_test_org_audit_failure");
        }
        assertThat(jdbc.queryForObject(grants, Long.class, view, edit)).isZero();
        assertThat(jdbc.queryForObject(markers, Long.class)).isZero();
        var one = client.sendAsync(postRequest(first, pair, admin), HttpResponse.BodyHandlers.ofString());
        var two = client.sendAsync(postRequest(second, pair, admin), HttpResponse.BodyHandlers.ofString());
        var left = one.get(25, java.util.concurrent.TimeUnit.SECONDS);
        var right = two.get(25, java.util.concurrent.TimeUnit.SECONDS);
        assertThat(List.of(left.statusCode(), right.statusCode())).containsExactlyInAnyOrder(201, 409);
        assertThat(jdbc.queryForObject(grants, Long.class, view, edit)).isEqualTo(2);
        assertThat(jdbc.queryForObject(markers, Long.class)).isOne();
        boolean won = left.statusCode() == 201;
        long winner = won ? a : b;
        String token = login(won ? "facility-a" : "facility-b");
        var network = createNetworkFixture(setup.companies(), setup.administrator(), won ? b : a, true);
        String row = SYSTEMS + "/" + network.empty();
        String frozen = SYSTEMS + "/" + network.selected();
        String link = change(0, "'facilityId':'%d'", network.station());
        String revisions = "SELECT F_00,F_01,F_02,F_03,F_04,F_05,F_06,F_07 FROM T_30_01_14 ORDER BY F_00";
        var evidence = jdbc.queryForList(revisions);
        assertThat(JsonPath.<Boolean>read(get(frozen + query, token).body(), "$.revisionBlocked")).isTrue();
        assertConfigured(post(frozen + "/facilities" + query, link, token), 409);
        assertConfigured(post(SYSTEMS + "/" + jdbc.queryForObject("SELECT F_00 FROM T_30_01_06 WHERE F_01='R06_SIBLING'", Long.class) + "/facilities" + query, link, token), 409);
        assertThat(jdbc.queryForList(revisions)).isEqualTo(evidence);
        var shared = new TransactionTemplate(transactions).execute(tx -> {
            var current = entityManager.find(PipelineSystem.class, network.empty());
            var start = entityManager.find(TopologyNode.class, network.from());
            var end = entityManager.find(TopologyNode.class, network.to());
            entityManager.persist(new TopologyConnection("NET_SHARED", current, start, end, null,
                    entityManager.find(ConnectionType.class, network.connectionType()),
                    entityManager.find(FlowDirection.class, network.flowDirection())));
            var source = entityManager.find(TopologyRevision.class, network.revision());
            for (int i = 0; i < 2; i++) {
                var guarded = new PipelineSystem("NET_GUARD_" + i, null, null, "Evidence", null, null, null,
                        company, current.getPipelineSystemType(), current.getOperationalStatus());
                entityManager.persist(guarded);
                entityManager.persist(new TopologyRevision(1, "e".repeat(64), i == 0 ? null : Instant.now().plusSeconds(3600),
                        source.getSnapshotFileId(), i == 0 ? null : 1L, i == 0 ? null : setup.administrator(), guarded));
            }
            return start.getId();
        });
        var guardedIds = jdbc.queryForList("SELECT F_00 FROM T_30_01_06 WHERE F_01 IN ('NET_GUARD_0','NET_GUARD_1')", Long.class);
        assertThat(guardedIds).hasSize(2);
        var allEvidence = jdbc.queryForList(revisions);
        for (long id : guardedIds) assertConfigured(post(SYSTEMS + "/" + id + "/facilities" + query, link, token), 409);
        assertConfigured(putOrganization(row + "/nodes/" + shared + query, change(0, "'name':'Unsafe'"), token), 409);
        String links = row + "/facilities" + query;
        String countNodes = "SELECT COUNT(*) FROM T_30_01_10";
        String countEdges = "SELECT COUNT(*) FROM T_30_01_11";
        long nodes = jdbc.queryForObject(countNodes, Long.class);
        long edges = jdbc.queryForObject(countEdges, Long.class);
        breakOrganizationAudit();
        try {
            var failed = post(row + "/connections" + query, change(0, "'code':'NET_ATOMIC'," + edgeFields(network)), token);
            assertConfigured(failed, 503);
            assertThat(failed.body()).doesNotContain("T_20_", "NET_ATOMIC", "synthetic organization");
            assertConfigured(post(links, link, token), 503);
        } finally {
            jdbc.execute("DROP TRIGGER hyflo_test_org_audit_failure");
        }
        assertThat(jdbc.queryForObject(countNodes, Long.class)).isEqualTo(nodes);
        assertThat(jdbc.queryForObject(countEdges, Long.class)).isEqualTo(edges);
        assertThat(JsonPath.<List<Object>>read(get(links, token).body(), "$.items")).isEmpty();
        assertThat(JsonPath.<String>read(get(row + query, token).body(), "$.version")).isEqualTo("0");
        String alternative = change(0, "'facilityId':'%d'", network.siblingFacility());
        var x = client.sendAsync(postRequest(links, link, token), HttpResponse.BodyHandlers.ofString());
        var y = client.sendAsync(postRequest(links, alternative, token), HttpResponse.BodyHandlers.ofString());
        assertThat(List.of(x.get().statusCode(), y.get().statusCode())).containsExactlyInAnyOrder(201, 409);
        assertThat(JsonPath.<List<Object>>read(get(links, token).body(), "$.items")).hasSize(1);
        assertThat(JsonPath.<String>read(get(row + query, token).body(), "$.version")).isEqualTo("1");
        assertThat(jdbc.queryForList(revisions)).isEqualTo(allEvidence);
        for (String field : List.of("readGrant", "manageGrant")) {
            long grant = JsonPath.<Number>read((won ? left : right).body(), "$." + field + ".id").longValue();
            assertConfigured(post(alarmGrants(winner) + "/" + grant + "/revoke" + query, "", admin), 204);
        }
        assertConfigured(post(won ? second : first, pair, admin), 409);
        assertProblem(get(row + query, token), 403, "ACCESS_DENIED");
    }
    private static final String FACILITIES = "/v1/facilities";

    private static String facilityBody(String fields, Object... values) {
        return ("{" + fields.formatted(values) + ",'reason':'Synthetic facility test'}").replace('\'', '"');
    }

    private long facilityRole(String token, String code, String... verbs) throws Exception {
        long role = responseId(post("/v1/platform/roles", facilityBody(
                "'code':'%s','displayName':'Synthetic role','platformRole':false", code), token), 201);
        for (String verb : verbs) {
            long id = jdbc.queryForObject("SELECT F_00 FROM T_10_01_09 WHERE F_01=?", Long.class, "facility." + verb);
            assertConfigured(post("/v1/platform/roles/" + role + "/permissions/" + id + "/associate",
                    "{\"reason\":\"Synthetic role setup\"}", token), 204);
        }
        return role;
    }

    private static String appointFacility(long user, String company) {
        return alarmGrants(user) + "/facility-manager-initialize" + company;
    }

    private static String facilityResult(HttpResponse<String> response, int status, int version) {
        assertConfigured(response, status);
        assertThat(JsonPath.<String>read(response.body(), "$.version")).isEqualTo(Integer.toString(version));
        return response.body();
    }

    private static String replacement(int version) {
        return facilityBody("'mode':'REPLACE','replacement':{'nameEn':'Fresh','latitudeDeg':32.125,"
                + "'longitudeDeg':1.25},'expectedVersion':'%d'", version);
    }

    @Test
    void managesAuthorizedCoreFacilitiesAndRecordedMapReadback() throws Exception {
        var setup = mapCuratorSetup();
        long company = setup.companies().first();
        String query = "?companyId=" + company;
        String admin = setup.token();
        long manager = createAccount(company, "fac-manager");
        long reader = createAccount(company, "fac-reader");
        long writer = createAccount(company, "fac-writer");
        var network = createNetworkFixture(setup.companies(), setup.administrator(), reader, true);
        // Retain connected records for the separately authorized detail and composition regressions.
        new TransactionTemplate(transactions).executeWithoutResult(tx -> {
            var pipelineType = new PipelineType("FAC_PIPE", null, null, "Line", true);
            var operating = new OperationalStatus("FAC_CURRENT", null, null, "Current", true);
            entityManager.persist(pipelineType);
            entityManager.persist(operating);
            inventoryPipeline("FAC_CONNECTED", entityManager.find(PipelineSystem.class, network.selected()),
                    pipelineType, operating, company, entityManager.find(Facility.class, network.station()),
                    entityManager.find(Facility.class, network.siblingFacility()), null, null);
        });
        String token = login("fac-manager");
        String read = login("fac-reader");
        String write = login("fac-writer");
        assertProblem(get(FACILITIES + query, null), 401, "AUTHENTICATION_REQUIRED");
        assertProblem(get(FACILITIES + query, token), 403, "ACCESS_DENIED");
        assertConfigured(get(FACILITIES + query + "&page=0", null), 401);
        assertConfigured(get(FACILITIES + query + "&page=0", token), 403);
        long view = facilityRole(admin, "FAC_VIEW", "read");
        long edit = facilityRole(admin, "FAC_EDIT", "manage");
        String pair = facilityBody("'readRoleId':%d,'manageRoleId':%d", view, edit);
        assertConfigured(post(appointFacility(manager, query), pair, admin), 201);
        long identity = jdbc.queryForObject("SELECT F_00 FROM T_10_01_04 WHERE F_01='IDENTITY_ADMIN'", Long.class);
        Instant end = Instant.now().truncatedTo(java.time.temporal.ChronoUnit.SECONDS).plusSeconds(1800);
        long temporary = responseId(post(alarmGrants(manager) + query, grantBody(identity, end), admin), 201);
        long grant = responseId(post(alarmGrants(reader) + query, grantBody(view, end.minusSeconds(60)), token), 201);
        assertConfigured(post(alarmGrants(writer) + query, grantBody(edit, end.minusSeconds(60)), token), 201);
        assertConfigured(post(alarmGrants(manager) + "/" + temporary + "/revoke" + query, "", admin), 204);
        assertProblem(get(FACILITIES + query, write), 403, "ACCESS_DENIED");
        assertConfigured(get(FACILITIES + query + "&page=0", write), 403);
        assertConfigured(get(FACILITIES + query + "&page=0&size=101", read), 400);
        assertConfigured(get(FACILITIES + query + "&page=0&afterId=0", read), 400);
        assertConfigured(get(FACILITIES + query + "&size=1", read), 400);
        assertConfigured(get(FACILITIES + query + "&sort=code,asc", read), 400);
        assertConfigured(get(FACILITIES + query + "&page=0&page=1", read), 400);
        assertConfigured(get(FACILITIES + query + "&page=0&size=", read), 400);
        assertConfigured(get(FACILITIES + query + "&page=0&search=", read), 400);
        assertConfigured(get(FACILITIES + query + "&page=0&unknown=1", read), 400);
        assertConfigured(get(FACILITIES + query + "&page=0&limit=1", read), 400);
        assertConfigured(get(FACILITIES + query + "&afterId=0&afterId=1", read), 400);
        assertConfigured(get(FACILITIES + query + "&page=0&sort=unknown,asc", read), 400);
        String station = FACILITIES + "/" + network.station();
        var graphicalRef = syntheticSymbol(network.station());
        String detail = get(station + query, read).body();
        assertThat(JsonPath.<Map<String,Object>>read(detail, "$.facilityType.graphicalSymbolRef")).isEqualTo(graphicalRef);
        assertThat(JsonPath.<Object>read(detail, "$.assetStatus.graphicalSymbolRef")).isNull();
        String type = JsonPath.read(detail, "$.facilityType.id");
        String status = JsonPath.read(detail, "$.assetStatus.id");
        String old = JsonPath.read(detail, "$.locationId");
        assertProblem(get(FACILITIES + "/" + network.foreignFacility() + query, read), 403, "ACCESS_DENIED");
        assertProblem(get(FACILITIES + "/9999999" + query, read), 403, "ACCESS_DENIED");
        var data = partyData();
        long product = new TransactionTemplate(transactions).execute(tx -> mapProduct("FAC_GAS", true).getId());
        long supplier = new TransactionTemplate(transactions).execute(tx -> {
            var party = new Party("FAC_SUP", "Supplier", null, null, null, "Private tax", null,
                    entityManager.find(PartyType.class, data.type()), entityManager.find(PartyStatus.class, data.status()));
            entityManager.persist(party);
            return party.getId();
        });
        String lookup = FACILITIES + "/lookups/";
        var types = get(lookup + "facility-types" + query, read);
        assertThat(types.statusCode()).isEqualTo(200);
        var admittedType = JsonPath.<List<Map<String, Object>>>read(types.body(), "$.items").stream()
                .filter(item -> type.equals(item.get("id"))).findFirst().orElseThrow();
        assertThat(admittedType).containsEntry("graphicalSymbolRef", graphicalRef);
        String terminal = JsonPath.<List<String>>read(types.body(), "$.items[?(@.code=='TERMINAL')].id").getFirst();
        assertThat(get(lookup + "asset-statuses" + query, read).body()).contains("R06_CURRENT");
        assertThat(get(lookup + "products" + query, read).body()).contains("FAC_GAS");
        assertThat(get(lookup + "parties" + query, read).body()).contains("FAC_SUP").doesNotContain("Private tax");
        var french = client.send(HttpRequest.newBuilder(uri(lookup + "countries" + query))
                .header("Authorization", "Bearer " + read).header("Accept-Language", "fr").GET().build(),
                HttpResponse.BodyHandlers.ofString());
        assertThat(french.body()).contains("International");
        String create = facilityBody("'code':'FAC_NEW','name':'Isolated','ownerOrganizationUnitId':'%d',"
                + "'managerOrganizationUnitId':'%d','facilityTypeId':'%s','assetStatusId':'%s',"
                + "'nominalCapacity':'123.456','installationDate':'2020-01-01','supplierPartyId':'%d'",
                company, company, type, status, supplier);
        assertProblem(post(FACILITIES + query, create, read), 403, "ACCESS_DENIED");
        assertConfigured(post(FACILITIES + query, create.replace("123.456", "-1"), write), 400);
        String id = JsonPath.read(facilityResult(post(FACILITIES + query, create, write), 201, 0), "$.facilityId");
        String isolated = FACILITIES + "/" + id;
        assertRegisterPage(FACILITIES + query + "&page=0&size=1&search=FAC_NEW", read, id);
        assertProblem(get(FACILITIES + "?companyId=" + setup.companies().second() + "&page=0", read), 403, "ACCESS_DENIED");
        assertRegisterBeyondLast(FACILITIES + query + "&page=1&size=1&search=FAC_NEW", read);
        String isolatedPage = SHARED_FACILITIES + "?afterId=" + network.pageIds().getLast();
        var createdMap = get(isolatedPage, admin);
        assertSharedMapPage(createdMap);
        assertThat(JsonPath.<List<String>>read(createdMap.body(), "$.items[*].assetId")).containsExactly("facility:" + id);
        assertThat(JsonPath.<Object>read(createdMap.body(), "$.items[0].location")).isNull();
        assertConfigured(post(FACILITIES + query, create, write), 409);
        String isolatedDetail = get(isolated + query, read).body();
        assertThat(isolatedDetail).contains("123.456", "2020-01-01", "Supplier");
        assertThat(JsonPath.<String>read(isolatedDetail, "$.capacityUnitCode")).isEqualTo("CUBIC_METRE_PER_HOUR");
        assertThat(JsonPath.<String>read(isolatedDetail, "$.capacityUnitLabel")).isEqualTo("m³/h");
        assertThat(new java.math.BigDecimal(JsonPath.<String>read(isolatedDetail, "$.nominalCapacity")))
                .isEqualByComparingTo("123.456");
        String ownerLabel = JsonPath.read(isolatedDetail, "$.ownerLabel");
        assertThat(ownerLabel).isNotBlank();
        assertThat(JsonPath.<String>read(isolatedDetail, "$.managerLabel")).isEqualTo(ownerLabel);
        assertThat(JsonPath.<String>read(isolatedDetail, "$.supplierLabel")).isEqualTo("Supplier");
        assertThat(JsonPath.<Object>read(isolatedDetail, "$.location")).isNull();
        assertThat(JsonPath.<List<String>>read(get(FACILITIES + query + "&search=fac_", read).body(), "$.items[*].code"))
                .containsExactly("FAC_NEW");
        assertProblem(putOrganization(isolated + "/ownership" + query, facilityBody(
                "'ownerOrganizationUnitId':'%d','expectedVersion':'0'", setup.companies().second()), token), 403, "ACCESS_DENIED");
        String assign = facilityBody("'mode':'ASSIGN','sourceFacilityId':'%d','locationId':'%s','expectedVersion':'0'",
                network.station(), old);
        facilityResult(putOrganization(isolated + "/location" + query, assign, token), 200, 1);
        facilityResult(putOrganization(station + "/location" + query, replacement(0), token), 200, 1);
        assertConfigured(putOrganization(station + "/location" + query, replacement(0), token), 409);
        assertThat(get(isolated + query, read).body()).contains("35.125");
        String profile = facilityBody("'name':'Updated station','nominalCapacity':null,'installationDate':null,"
                + "'commissioningDate':null,'managerOrganizationUnitId':null,'supplierPartyId':null,"
                + "'facilityTypeId':'%s','expectedVersion':'1'", terminal);
        facilityResult(putOrganization(station + "/profile" + query, profile, token), 200, 2);
        facilityResult(putOrganization(station + "/parent" + query,
                facilityBody("'parentFacilityId':'%d','expectedVersion':'2'", network.siblingFacility()), token), 200, 3);
        String parentDetail = get(station + query, read).body();
        assertThat(JsonPath.<String>read(parentDetail, "$.parentFacilityId")).isEqualTo(Long.toString(network.siblingFacility()));
        assertThat(JsonPath.<String>read(parentDetail, "$.parentLabel")).isNotBlank();
        String productBody = facilityBody("'productId':'%d','expectedVersion':'3'", product);
        String link = JsonPath.read(facilityResult(post(station + "/products" + query, productBody, token), 201, 4), "$.associationId");
        assertConfigured(post(station + "/products" + query,
                facilityBody("'productId':'%d','expectedVersion':'4'", product), token), 409);
        assertThat(get(station + "/products" + query, read).body()).contains("FAC_GAS");
        String workspace = "/v1/workspace/network/assets/facility:" + network.station();
        var map = get(SHARED_FACILITIES, admin);
        assertSharedMapPage(map);
        assertThat(map.body()).contains("FAC_GAS", "32.125", "Updated station");
        var standaloneMap = get(isolatedPage, admin);
        assertSharedMapPage(standaloneMap);
        assertThat(JsonPath.<List<String>>read(standaloneMap.body(), "$.items[*].assetId")).containsExactly("facility:" + id);
        assertDecimal(standaloneMap.body(), "$.items[0].location.latitudeDeg", "35.125");
        assertThat(JsonPath.<String>read(map.body(), "$.items[0].facilityTypeCode")).isEqualTo("TERMINAL");
        assertThat(get(workspace, admin).body()).contains("Updated station", "FAC_GAS", "32.125", "TERMINAL");
        String composition = "/v1/workspace/network/assets/facility:" + network.siblingFacility() + "/composition";
        assertThat(get(composition, admin).body()).contains("Updated station");
        assertNetworkDenied(get("/v1/workspace/network/assets/facility:" + id, admin));
        assertNetworkDenied(get("/v1/workspace/network/assets/facility:" + id + "/composition", admin));
        String unlink = "/products/" + link + "/unlink" + query;
        assertProblem(post(isolated + unlink, facilityBody("'expectedVersion':'1'"), token), 403, "ACCESS_DENIED");
        facilityResult(post(station + unlink, facilityBody("'expectedVersion':'4'"), token), 200, 5);
        String party = facilityBody("'partyId':'%d','partyRoleId':'%d','expectedVersion':'1'", supplier, data.role());
        String relationship = JsonPath.read(facilityResult(post(isolated + "/parties" + query, party, token), 201, 2), "$.associationId");
        assertThat(get(isolated + "/parties" + query, read).body()).contains("SYN_ROLE");
        facilityResult(post(isolated + "/parties/" + relationship + "/unlink" + query,
                facilityBody("'expectedVersion':'2'"), token), 200, 3);
        assertThat(get(isolated + query, read).body()).contains("Supplier");
        facilityResult(putOrganization(isolated + "/location" + query,
                facilityBody("'mode':'CLEAR','expectedVersion':'3'"), token), 200, 4);
        var clearedMap = get(isolatedPage, admin);
        assertSharedMapPage(clearedMap);
        assertThat(JsonPath.<List<String>>read(clearedMap.body(), "$.items[*].assetId")).containsExactly("facility:" + id);
        assertThat(JsonPath.<Object>read(clearedMap.body(), "$.items[0].location")).isNull();
        String current = JsonPath.read(get(station + query, read).body(), "$.locationId");
        facilityResult(putOrganization(isolated + "/location" + query, facilityBody(
                "'mode':'ASSIGN','sourceFacilityId':'%d','locationId':'%s','expectedVersion':'4'", network.station(), current), token), 200, 5);
        facilityResult(putOrganization(station + "/lifecycle" + query, facilityBody(
                "'decommissioningDate':'2021-01-01','retirementDate':'2022-01-01','expectedVersion':'5'"), token), 200, 6);
        assertThat(get(SHARED_FACILITIES, admin).body()).doesNotContain("Updated station");
        assertNetworkDenied(get(workspace, admin));
        assertThat(get(composition, admin).body()).doesNotContain("Updated station");
        assertThat(jdbc.queryForList("SELECT F_02 FROM T_20_02_01", String.class))
                .contains("facility-product.link", "facility-product.unlink", "facility-party.link", "facility-party.unlink");
        var api = get("/api-docs", token);
        for (var contract : Map.of(FACILITIES, List.of("FacilityCreate", "201", "CommandResult"),
                FACILITIES + "/{facilityId}/location", List.of("FacilityLocation", "200", "CommandResult"),
                FACILITIES + "/{facilityId}/products/{associationId}/unlink", List.of("FacilityUnlink", "200", "CommandResult"),
                "/v1/identity/users/{userId}/role-grants/facility-manager-initialize",
                List.of("InitializeFacilityManagerRequest", "201", "FacilityManagerAppointmentResponse")).entrySet()) {
            String op = "$.paths['" + contract.getKey() + "']." + (contract.getKey().endsWith("/location") ? "put" : "post");
            var expected = contract.getValue();
            assertThat(JsonPath.<String>read(api.body(), op + ".requestBody.content['application/json'].schema['$ref']"))
                    .endsWith("/" + expected.getFirst());
            assertThat(JsonPath.<Map<String, Object>>read(api.body(), op + ".responses['" + expected.get(1) + "'].content"))
                    .values().anySatisfy(schema -> assertThat(schema.toString()).contains("#/components/schemas/" + expected.getLast()));
        }
        assertThat(JsonPath.<Map<String, Object>>read(api.body(), "$.paths['/v1/facilities'].get.responses['200']"))
                .asString().contains("FacilityPage", "FacilityRegisterPage");
        // Facility and equipment LookupEntry records have distinct fields. Resolve the actual
        // endpoint response links, not the ambiguous Java simple name.
        String schemaRoot = "$.components.schemas.";
        String facilityLookup = "#/components/schemas/FacilityLookupEntry";
        assertThat(JsonPath.<List<String>>read(api.body(),
                "$.paths['/v1/facilities/lookups/{catalog}'].get.responses['200'].content.*.schema['$ref']"))
                .contains("#/components/schemas/LookupPage");
        assertThat(JsonPath.<String>read(api.body(), schemaRoot + "LookupPage.properties.items.items['$ref']"))
                .isEqualTo(facilityLookup);
        for (String schema : List.of("FacilitySummary", "FacilityDetail")) {
            for (String field : List.of("facilityType", "assetStatus")) {
                assertThat(JsonPath.<String>read(api.body(), schemaRoot + schema + ".properties." + field + "['$ref']"))
                        .isEqualTo(facilityLookup);
            }
        }
        assertThat(JsonPath.<List<String>>read(api.body(), schemaRoot + "FacilityLookupEntry.required"))
                .contains("graphicalSymbolRef");
        assertThat(JsonPath.<Map<String, Object>>read(api.body(), schemaRoot + "FacilityLookupEntry.properties"))
                .containsKeys("categoryId", "station", "markerKind", "graphicalSymbolRef")
                .doesNotContainKey("equipmentTypeId");
        var symbolSchema = JsonPath.<Map<String, Object>>read(api.body(),
                schemaRoot + "FacilityLookupEntry.properties.graphicalSymbolRef");
        assertNullableSchema(symbolSchema);
        assertThat(symbolSchema.toString()).contains("#/components/schemas/GraphicalSymbolSymbolRef");
        assertThat(JsonPath.<List<String>>read(api.body(),
                "$.paths['/v1/equipment/lookups/{catalog}'].get.responses['200'].content.*.schema['$ref']"))
                .contains("#/components/schemas/EquipmentLookupPage");
        assertThat(JsonPath.<String>read(api.body(), schemaRoot + "EquipmentLookupPage.properties.items.items['$ref']"))
                .isEqualTo("#/components/schemas/LookupEntry");
        assertThat(JsonPath.<Map<String, Object>>read(api.body(), schemaRoot + "LookupEntry.properties"))
                .containsKeys("equipmentTypeId", "modelNumber").doesNotContainKey("graphicalSymbolRef");
        // API-F1: exercise the true bounded facility query without disturbing the earlier map fixtures.
        List<String> pageFixture = new TransactionTemplate(transactions).execute(tx -> {
            var facility = entityManager.find(Facility.class, network.station());
            var town = entityManager.find(Locality.class, data.town());
            var point = new Location(null, null, "F1 recorded point", 34.0, 3.0, null, town);
            var unlinkedPoint = new Location(null, null, "F1 point without locality", 34.5, 3.0, null, null);
            entityManager.persist(point);
            entityManager.persist(unlinkedPoint);
            var ids = new ArrayList<String>();
            for (int index = 0; index < 101; index++) {
                Long locationId = null;
                if (index == 0) locationId = point.getId();
                else if (index == 1) locationId = unlinkedPoint.getId();
                var record = networkFacility("F1_PAGE_" + index, facility.getFacilityType(),
                        facility.getAssetStatus(), company, locationId);
                ids.add(Long.toString(record.getId()));
            }
            var foreign = networkFacility("F1_PAGE_FOREIGN", facility.getFacilityType(), facility.getAssetStatus(),
                    setup.companies().second(), point.getId());
            ids.add(Long.toString(foreign.getId()));
            return ids;
        });
        var expectedIds = pageFixture.subList(0, 101);
        String foreignId = pageFixture.getLast();
        String filtered = FACILITIES + query + "&search=F1_PAGE_";
        var legacy = get(filtered, read);
        assertThat(legacy.statusCode()).isEqualTo(200);
        assertThat(JsonPath.<List<String>>read(legacy.body(), "$.items[*].facilityId"))
                .containsExactlyElementsOf(expectedIds.subList(0, 100));
        assertThat(JsonPath.<String>read(legacy.body(), "$.nextAfterId")).isEqualTo(expectedIds.get(99));
        for (int limit : List.of(1, 10, 100)) {
            var firstPage = get(filtered + "&limit=" + limit, read);
            assertThat(firstPage.statusCode()).isEqualTo(200);
            assertThat(JsonPath.<List<String>>read(firstPage.body(), "$.items[*].facilityId"))
                    .containsExactlyElementsOf(expectedIds.subList(0, limit));
            String cursor = JsonPath.read(firstPage.body(), "$.nextAfterId");
            assertThat(cursor).isEqualTo(expectedIds.get(limit - 1));
            var nextPage = get(filtered + "&limit=" + limit + "&afterId=" + cursor, read);
            int nextEnd = Math.min(2 * limit, expectedIds.size());
            assertThat(nextPage.statusCode()).isEqualTo(200);
            assertThat(JsonPath.<List<String>>read(nextPage.body(), "$.items[*].facilityId"))
                    .containsExactlyElementsOf(expectedIds.subList(limit, nextEnd));
            assertThat(JsonPath.<String>read(nextPage.body(), "$.nextAfterId"))
                    .isEqualTo(nextEnd < expectedIds.size() ? expectedIds.get(nextEnd - 1) : null);
        }
        var emptyPage = get(filtered + "&limit=10&afterId=" + expectedIds.getLast(), read);
        assertThat(emptyPage.statusCode()).isEqualTo(200);
        assertThat(JsonPath.<List<String>>read(emptyPage.body(), "$.items[*].facilityId")).isEmpty();
        assertThat(JsonPath.<Object>read(emptyPage.body(), "$.nextAfterId")).isNull();
        for (String invalid : List.of("0", "-1", "101", "abc"))
            assertConfigured(get(filtered + "&limit=" + invalid, read), 400);
        assertProblem(get(filtered + "&limit=10", write), 403, "ACCESS_DENIED");
        assertProblem(get(FACILITIES + "/" + foreignId + query, read), 403, "ACCESS_DENIED");
        String recordedFacility = FACILITIES + "/" + expectedIds.getFirst() + query;
        var localizedDetail = client.send(HttpRequest.newBuilder(uri(recordedFacility))
                .header("Authorization", "Bearer " + read).header("Accept-Language", "fr").GET().build(),
                HttpResponse.BodyHandlers.ofString());
        assertThat(localizedDetail.statusCode()).isEqualTo(200);
        assertThat(JsonPath.<String>read(localizedDetail.body(), "$.location.localityId")).isEqualTo(Long.toString(data.town()));
        assertThat(JsonPath.<String>read(localizedDetail.body(), "$.location.localityLabel")).isEqualTo("Town");
        String withoutLocality = get(FACILITIES + "/" + expectedIds.get(1) + query, read).body();
        assertThat(JsonPath.<Object>read(withoutLocality, "$.location.localityId")).isNull();
        assertThat(JsonPath.<Object>read(withoutLocality, "$.location.localityLabel")).isNull();
        String localityRegister = filtered + "&page=0&size=1&localityId=" + data.town();
        assertRegisterPage(localityRegister, read, expectedIds.getFirst());
        assertProblem(get(localityRegister, write), 403, "ACCESS_DENIED");
        var absentLocalityPage = get(filtered + "&page=0&size=1&localityId=" + Long.MAX_VALUE, read);
        assertConfigured(absentLocalityPage, 200);
        assertThat(JsonPath.<Number>read(absentLocalityPage.body(), "$.totalElements").longValue()).isZero();

        var registerFacilities = new ArrayList<RegisterFixtureRow>();
        var facilityFilters = new HashMap<String, Long>();
        new TransactionTemplate(transactions).executeWithoutResult(tx -> {
            var reference = entityManager.find(Facility.class, Long.valueOf(expectedIds.getFirst()));
            for (int i = 0; i < 5; i++) {
                boolean foreign = i == 3;
                boolean wildcardDecoy = i == 4;
                String code = wildcardDecoy ? "B07XFAC_DECOY" : "B07_FAC_" + List.of("C", "A", "B", "FOREIGN").get(i);
                String name = i == 0 ? "Zulu" : "Alpha";
                var record = new Facility(code, name, null, null, null, null, null,
                        reference.getLocationId(), foreign ? setup.companies().second() : company,
                        company, null, reference.getFacilityType(), reference.getAssetStatus(), null);
                entityManager.persist(record);
                if (!foreign && !wildcardDecoy) registerFacilities.add(new RegisterFixtureRow(record.getId(), code, name, null, null));
            }
            facilityFilters.put("ownerId", company);
            facilityFilters.put("managerId", company);
            facilityFilters.put("facilityTypeId", reference.getFacilityType().getId());
            facilityFilters.put("statusId", reference.getAssetStatus().getId());
            facilityFilters.put("localityId", data.town());
        });
        assertRegisterCoverage(FACILITIES + query, "B07_FAC_", read, write, registerFacilities,
                List.of("code", "name", "id"), facilityFilters, setup.companies().second(), true);
        assertRegisterOpenApi(api.body(), FACILITIES, "FacilityRegisterPage", "FacilityRegisterEntry",
                List.of("ownerId", "managerId", "facilityTypeId", "statusId", "localityId"),
                List.of("id", "code", "name", "facilityType", "assetStatus", "ownerOrganizationUnit",
                        "managerOrganizationUnit", "locality"), true);
        var r2FacilityIds = new ArrayList<String>();
        new TransactionTemplate(transactions).executeWithoutResult(tx -> {
            var typeZ = new FacilityType("R2_FAC_TYPE_Z", null, null, "Alpha", true);
            var typeA = new FacilityType("R2_FAC_TYPE_A", null, null, "Zulu", true);
            var statusZ = new AssetStatus("R2_FAC_STATUS_Z", null, null, "Alpha", true);
            var statusA = new AssetStatus("R2_FAC_STATUS_A", null, null, "Zulu", true);
            for (Object ref : List.of(typeZ, typeA, statusZ, statusA)) entityManager.persist(ref);
            var reference = entityManager.find(Facility.class, Long.valueOf(expectedIds.getFirst()));
            for (int i = 0; i < 3; i++) {
                var row = new Facility("R2_SORT_FAC_" + i, "R2 facility", null, null, null, null, null,
                        reference.getLocationId(), company, company, null,
                        i == 0 ? typeZ : typeA, i == 1 ? statusZ : statusA, null);
                entityManager.persist(row);
                r2FacilityIds.add(Long.toString(row.getId()));
            }
        });
        String r2Facilities = FACILITIES + query + "&search=R2_SORT_FAC_";
        assertR2ReferenceSort(r2Facilities, read, "type", r2FacilityIds, List.of(1, 2, 0), List.of(0, 1, 2));
        assertR2ReferenceSort(r2Facilities + "&localityId=" + data.town(), read,
                "status", r2FacilityIds, List.of(0, 2, 1), List.of(1, 0, 2));
        new TransactionTemplate(transactions).executeWithoutResult(tx -> entityManager.find(Locality.class, data.town()).retire());
        var inactiveLocalityPage = get(localityRegister, read);
        assertConfigured(inactiveLocalityPage, 200);
        assertThat(JsonPath.<Number>read(inactiveLocalityPage.body(), "$.totalElements").longValue()).isZero();
        String inactiveLocality = get(recordedFacility, read).body();
        assertThat(JsonPath.<String>read(inactiveLocality, "$.location.localityId")).isEqualTo(Long.toString(data.town()));
        assertThat(JsonPath.<Object>read(inactiveLocality, "$.location.localityLabel")).isNull();
        var limits = JsonPath.<List<Map<String, Object>>>read(api.body(),
                "$.paths['/v1/facilities'].get.parameters[?(@.name=='limit')]");
        assertThat(limits).hasSize(1);
        assertThat(limits.getFirst().get("required")).isNotEqualTo(true);
        assertThat(JsonPath.<Map<String, Object>>read(api.body(), schemaRoot + "FacilityDetail.properties"))
                .containsKeys("capacityUnitCode", "capacityUnitLabel");
        assertThat(JsonPath.<Map<String, Object>>read(api.body(), schemaRoot + "LocationDetail.properties"))
                .containsKeys("localityId", "localityLabel");
        assertConfigured(post(alarmGrants(reader) + "/" + grant + "/revoke" + query, "", admin), 204);
        assertProblem(get(filtered + "&limit=10", read), 403, "ACCESS_DENIED");
        assertRegisterDenied(FACILITIES + query + "&page=0", read);
        var denied = get(isolated + query, read);
        assertProblem(denied, 403, "ACCESS_DENIED");
        assertThat(denied.body()).doesNotContain("FAC_NEW", "Supplier");
    }

    private record MapCuratorFixture(Companies companies, long administrator, long curator, String token) {}

    private static void assertMapPipelineClassifications(HttpResponse<String> response, CompanyMapFixture fixture) {
        for (var item : JsonPath.<List<Map<String, Object>>>read(response.body(), "$.items")) {
            var expected = fixture.pipelineClassifications().get(item.get("pipelineId"));
            assertThat(expected).isNotNull();
            assertThat(item).containsOnlyKeys("pipelineId", "code", "label", "pipelineTypeCode", "productCode", "operationalStatusCode")
                    .containsEntry("code", expected.code()).containsEntry("label", expected.label())
                    .containsEntry("pipelineTypeCode", expected.typeCode())
                    .containsEntry("productCode", expected.productCode())
                    .containsEntry("operationalStatusCode", expected.operationalStatusCode());
        }
    }

    private static void assertMapFacilityClassifications(HttpResponse<String> response, CompanyMapFixture fixture) {
        for (var item : JsonPath.<List<Map<String, Object>>>read(response.body(), "$.items")) {
            var expected = fixture.facilityClassifications().get(item.get("assetId"));
            assertThat(expected).isNotNull();
            assertThat(item).containsOnlyKeys("assetId", "code", "label", "location", "facilityTypeCode", "productCodes",
                        "facilityTypeLabel", "facilityCategory", "station", "terminal", "markerKind", "graphicalSymbolRef")
                    .containsEntry("code", expected.code()).containsEntry("label", expected.label())
                    .containsEntry("facilityTypeCode", expected.typeCode())
                    .containsEntry("productCodes", expected.productCodes());
            assertThat(item.get("terminal")).isInstanceOf(Boolean.class);
        }
    }

    private record MapPipelineClassification(String code, String label, String typeCode, String productCode,
            String operationalStatusCode) {}
    private record MapFacilityClassification(String code, String label, String typeCode, List<String> productCodes) {}

    private record CompanyMapFixture(List<String> pipelineIds, List<String> facilityIds,
            long otherPipeline, long wrongCompanySystemPipeline, long unmappedPipeline,
            Map<String, MapPipelineClassification> pipelineClassifications,
            Map<String, MapFacilityClassification> facilityClassifications) {}

    private List<String> addStandaloneMapFacilities(long owner, String sampleAssetId, int start, int end) {
        return new TransactionTemplate(transactions).execute(tx -> {
            var sample = entityManager.find(Facility.class, Long.parseLong(sampleAssetId.substring("facility:".length())));
            var expected = new ArrayList<String>();
            for (int index = start; index < end; index++) {
                var facility = inventoryFacility("P101_STANDALONE_" + index, sample.getFacilityType(),
                        sample.getAssetStatus(), owner, null, null);
                expected.add("facility:" + facility.getId());
            }
            return expected;
        });
    }

    private void assertCompanyMapTraversal(String endpoint, String token, List<String> expected) throws Exception {
        var accumulated = new ArrayList<String>();
        String afterId = null;
        int expectedPages = Math.max(1, (expected.size() + 49) / 50);
        for (int page = 0; page < expectedPages; page++) {
            var response = get(endpoint + (afterId == null ? "" : "?afterId=" + afterId), token);
            assertSharedMapPage(response);
            var ids = JsonPath.<List<String>>read(response.body(), "$.items[*].assetId");
            assertThat(ids).containsExactlyElementsOf(expected.subList(page * 50,
                    Math.min(expected.size(), (page + 1) * 50)));
            accumulated.addAll(ids);
            afterId = JsonPath.read(response.body(), "$.nextAfterId");
            if (page + 1 < expectedPages) {
                assertThat(afterId).isEqualTo(ids.getLast().substring("facility:".length()));
            } else {
                assertThat(afterId).isNull();
            }
        }
        assertThat(accumulated).containsExactlyElementsOf(expected).doesNotHaveDuplicates();
        if (!expected.isEmpty()) {
            var response = get(endpoint + "?afterId=" + expected.getLast().substring("facility:".length()), token);
            assertSharedMapPage(response);
            assertThat(JsonPath.<List<Object>>read(response.body(), "$.items")).isEmpty();
            assertThat(JsonPath.<Object>read(response.body(), "$.nextAfterId")).isNull();
        }
    }

    private static void assertSharedMapPage(HttpResponse<String> response) {
        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.headers().firstValue("Cache-Control")).contains("no-store");
        assertThat(JsonPath.<Map<String, Object>>read(response.body(), "$"))
                .containsOnlyKeys("items", "nextAfterId");
    }

    private static void assertSharedMapOverflow(HttpResponse<String> response) {
        assertProblem(response, 503, "IDENTITY_UNAVAILABLE");
        assertThat(response.headers().firstValue("Cache-Control")).contains("no-store");
        assertThat(response.body()).doesNotContain("pipelineId", "segments", "latitudeDeg", "longitudeDeg");
    }

    @Test
    void readsScopedConnectedFacilitySchematics() throws Exception {
        var companies = createCompanies();
        long adminId = bootstrap.initialize(companies.first(), "authz-admin", "authz-admin@example.invalid",
                PASSWORD, "synthetic-operator");
        long observerId = createAccount(companies.first());
        var network = createNetworkFixture(companies, adminId, observerId);
        var routes = createRouteFixture(companies.first(), network);
        var f = createSchematicFixture(companies.first(), network, routes.foreignOwned());
        var graphicalRef = syntheticSymbol(network.station());
        String admin = login("authz-admin");
        String observer = login("authz-user");
        String endpoint = "/v1/network/schematic";
        String selected = endpoint + networkScope(network.selected());
        String main = selected + "&pipelineId=" + f.main();
        String branch = selected + "&pipelineId=" + f.branch();
        String declarations = selected + "&pipelineId=" + f.declarations();
        String filtered = selected + "&pipelineId=" + f.filtered();
        String station = "facility:" + network.station();
        String terminal = "facility:" + f.terminal();
        String booster = "facility:" + f.booster();

        assertProblem(get(main, null), 401, "AUTHENTICATION_REQUIRED");
        assertNetworkDenied(get(main, observer));
        assertNetworkDenied(get(endpoint, admin));
        assertNetworkDenied(get(endpoint + networkScope(network.foreign()), admin));
        assertNetworkDenied(get(endpoint + "?scopeId=company:" + companies.first(), admin));
        for (String denied : List.of("", "invalid", "9223372036854775808", Long.toString(Long.MAX_VALUE),
                Long.toString(routes.sibling()), Long.toString(routes.foreignOwned()),
                Long.toString(routes.retired()), Long.toString(routes.decommissioned()))) {
            assertNetworkDenied(get(selected + "&pipelineId=" + denied, admin));
        }

        var system = get(selected, admin);
        assertSchematic(system, "pipeline-system:" + network.selected());
        assertNetworkRevision(system, network);
        assertThat(JsonPath.<Map<String,Object>>read(system.body(), "$.facilities[0].graphicalSymbolRef")).isEqualTo(graphicalRef);
        assertThat(JsonPath.<Object>read(system.body(), "$.facilities[1].graphicalSymbolRef")).isNull();
        assertThat(JsonPath.<Object>read(system.body(), "$.pipeline")).isNull();
        assertThat(JsonPath.<List<String>>read(system.body(), "$.nodes[*].nodeId"))
                .containsExactlyElementsOf(f.nodes().stream().map(String::valueOf).toList());
        assertThat(JsonPath.<List<String>>read(system.body(), "$.facilities[*].assetId"))
                .containsExactly(station, terminal, booster);
        assertThat(JsonPath.<List<String>>read(system.body(), "$.facilities[*].facilityTypeCode"))
                .containsExactly("STATION", "TERMINAL", "BOOSTER");
        assertThat(JsonPath.<List<String>>read(system.body(), "$.connections[*].code")).containsExactly(
                "R06_FORWARD", "R06_RETURN", "R0754_MAIN", "R0754_SPLIT", "R0754_BRANCH", "R0754_ISLAND");
        assertThat(JsonPath.<Object>read(system.body(), "$.connections[0].pipelineId")).isNull();
        for (int i = 0; i < 2; i++) {
            assertThat(JsonPath.<Map<String, Object>>read(system.body(), "$.connections[" + i + "]"))
                    .containsEntry("segmentId", null);
        }
        assertThat(JsonPath.<List<String>>read(system.body(), "$.facilities[*].markerKind"))
                .containsExactly("other", "other", "other");
        assertThat(JsonPath.<List<String>>read(system.body(), "$.endpointAttachments[*].role"))
                .containsExactly("DEPARTURE", "ARRIVAL", "DEPARTURE", "ARRIVAL");
        assertThat(JsonPath.<List<String>>read(system.body(), "$.endpointAttachments[*].assetId"))
                .containsExactly(station, terminal, booster, booster);
        assertThat(system.body()).doesNotContain("R06_FOREIGN", "R06_MAP_UNLOCATED", "R06_PAGE_",
                "R06_RETIRED_STATION", "R0754_HIDDEN_EDGE", "R0754_HIDDEN_NODE");

        var mainResult = get(main, admin);
        assertSchematic(mainResult, "pipeline-system:" + network.selected());
        assertThat(JsonPath.<Map<String, Object>>read(mainResult.body(), "$.pipeline"))
                .containsOnlyKeys("pipelineId", "code", "label")
                .containsEntry("pipelineId", Long.toString(f.main())).containsEntry("code", "R0754_PIPE_MAIN");
        assertThat(JsonPath.<List<String>>read(mainResult.body(), "$.connections[*].code"))
                .containsExactly("R0754_MAIN", "R0754_SPLIT");
        assertThat(JsonPath.<List<String>>read(mainResult.body(), "$.connections[*].pipelineId"))
                .containsExactly(Long.toString(f.main()), Long.toString(f.main()));
        var mainRoute = get("/v1/workspace/network/pipelines/" + f.main() + "/geometry", admin);
        assertWorkspaceRead(mainRoute);
        String mainSegment = JsonPath.read(mainRoute.body(), "$.segmentDetails[0].segmentId");
        assertThat(JsonPath.<List<String>>read(mainResult.body(), "$.connections[*].segmentId"))
                .containsExactly(mainSegment, mainSegment);
        assertThat(JsonPath.<Map<String, Object>>read(mainResult.body(), "$.connections[0]"))
                .containsEntry("fromNodeId", Long.toString(network.from()))
                .containsEntry("toNodeId", Long.toString(network.to()))
                .containsEntry("flowDirectionCode", "R06_FLOW");
        assertThat(JsonPath.<String>read(mainResult.body(), "$.connections[1].flowDirectionCode"))
                .isEqualTo("UNKNOWN");
        assertThat(JsonPath.<List<String>>read(mainResult.body(), "$.facilities[*].assetId"))
                .containsExactly(station, terminal);

        var branchResult = get(branch, admin);
        assertSchematic(branchResult, "pipeline-system:" + network.selected());
        assertThat(JsonPath.<List<String>>read(branchResult.body(), "$.connections[*].code"))
                .containsExactly("R0754_BRANCH", "R0754_ISLAND");
        assertThat(JsonPath.<List<String>>read(branchResult.body(), "$.facilities[*].assetId"))
                .containsExactly(station, booster);
        assertThat(JsonPath.<List<Object>>read(branchResult.body(), "$.endpointAttachments")).isEmpty();
        String branchSegment = JsonPath.read(branchResult.body(), "$.connections[0].segmentId");
        assertThat(JsonPath.<List<String>>read(branchResult.body(), "$.connections[*].segmentId"))
                .containsExactly(branchSegment, branchSegment);
        String placementPath = "/v1/workspace/network/pipelines/" + f.branch() + "/placements";
        assertNetworkDenied(get(placementPath, observer));
        assertProblem(post(placementPath, "{}", admin), 403, "ACCESS_DENIED");
        var unmeasured = get(placementPath, admin);
        assertWorkspaceRead(unmeasured);
        assertThat(JsonPath.<List<Object>>read(unmeasured.body(), "$.placements")).isEmpty();
        long rootId = Long.parseLong(JsonPath.<String>read(mainResult.body(), "$.connections[0].connectionId"));
        long splitId = Long.parseLong(JsonPath.<String>read(mainResult.body(), "$.connections[1].connectionId"));
        long childId = Long.parseLong(JsonPath.<String>read(branchResult.body(), "$.connections[0].connectionId"));
        long islandId = Long.parseLong(JsonPath.<String>read(branchResult.body(), "$.connections[1].connectionId"));
        var txTemplate = new TransactionTemplate(transactions);
        for (int version : List.of(1, 2)) {
            var tie = new BigDecimal(version == 1 ? "0.300001" : "0.700002");
            long placementId = txTemplate.execute(tx -> {
                var root = new TopologyReachPlacement(companies.first(), entityManager.find(TopologyConnection.class, rootId),
                        version, BigDecimal.ZERO, tie, false, 1, null, null, Instant.now(), List.of());
                entityManager.persist(root);
                return root.getId();
            });
            // A superseded parent makes the old child unusable even on the same day.
            var superseded = get(placementPath, admin);
            assertWorkspaceRead(superseded);
            assertThat(JsonPath.<List<Object>>read(superseded.body(), "$.placements")).isEmpty();
            txTemplate.executeWithoutResult(tx -> {
                var root = entityManager.find(TopologyReachPlacement.class, placementId);
                var island = entityManager.find(TopologyConnection.class, islandId);
                assertThatThrownBy(() -> new TopologyReachPlacement(companies.first(), island, version,
                        BigDecimal.ZERO, BigDecimal.ONE, false, 1, root, tie, Instant.now(), List.of()))
                        .isInstanceOf(IllegalArgumentException.class);
                var split = new TopologyReachPlacement(companies.first(), entityManager.find(TopologyConnection.class, splitId),
                        version, tie, BigDecimal.ONE, true, 1, root, tie, Instant.now(), List.of());
                entityManager.persist(split);
                entityManager.persist(new TopologyReachPlacement(companies.first(),
                        entityManager.find(TopologyConnection.class, childId), version, BigDecimal.ONE,
                        BigDecimal.ZERO, false, -1, split, tie, Instant.now(), List.of()));
            });
            var response = get(placementPath, admin);
            assertWorkspaceRead(response);
            assertThat(get(placementPath, admin).body()).isEqualTo(response.body());
            var bindings = JsonPath.<List<Map<String, Object>>>read(response.body(), "$.placements");
            assertThat(bindings).hasSize(3);
            assertThat(bindings.getFirst()).containsEntry("root", true).containsEntry("connectionId", Long.toString(rootId));
            assertThat(bindings.get(1)).containsEntry("chainageBasis", "CUMULATIVE");
            assertThat(bindings.getLast()).containsEntry("connectionId", Long.toString(childId))
                    .containsEntry("parentConnectionId", Long.toString(splitId)).containsEntry("parentTieKm", tie.toPlainString())
                    .containsEntry("entryKm", "1.000000").containsEntry("exitKm", "0.000000")
                    .containsEntry("orientation", -1).containsEntry("sourceVersion", Integer.toString(version))
                    .containsEntry("junctionNodeId", Long.toString(network.to())).containsEntry("chainageBasis", "LOCAL");
        }
        // Simulate inconsistent external data: no partial ancestry may escape.
        long latestChild = jdbc.queryForObject("SELECT F_00 FROM T_30_01_15 WHERE F_10=? AND F_01=2", Long.class, childId);
        jdbc.update("UPDATE T_30_01_15 SET F_11=?, F_04=1 WHERE F_10=? AND F_01=2", latestChild, splitId);
        assertThat(JsonPath.<List<Object>>read(get(placementPath, admin).body(), "$.placements")).isEmpty();
        long latestRoot = jdbc.queryForObject("SELECT F_00 FROM T_30_01_15 WHERE F_10=? AND F_01=2", Long.class, rootId);
        jdbc.update("UPDATE T_30_01_15 SET F_11=?, F_04=0.700002 WHERE F_10=? AND F_01=2", latestRoot, splitId);
        jdbc.update("UPDATE T_30_01_15 SET F_09=? WHERE F_00=?", companies.second(), latestRoot);
        assertThat(JsonPath.<List<Object>>read(get(placementPath, admin).body(), "$.placements")).isEmpty();
        jdbc.update("UPDATE T_30_01_15 SET F_09=? WHERE F_00=?", companies.first(), latestRoot);
        assertThat(JsonPath.<List<Object>>read(get(placementPath, admin).body(), "$.placements")).hasSize(3);
        // A recorded edge survives segment retirement; only its new attribution is withheld.
        new TransactionTemplate(transactions).executeWithoutResult(tx -> {
            var retired = entityManager.find(PipelineSegment.class, Long.parseLong(branchSegment));
            retired.recordLifecycle(null, null, null, LocalDate.now(ZoneOffset.UTC));
        });
        var stale = get(branch, admin);
        assertSchematic(stale, "pipeline-system:" + network.selected());
        assertThat(JsonPath.<List<String>>read(stale.body(), "$.connections[*].code"))
                .containsExactly("R0754_BRANCH", "R0754_ISLAND");
        assertThat(JsonPath.<List<Map<String, Object>>>read(stale.body(), "$.connections")).hasSize(2)
                .allSatisfy(edge -> assertThat(edge).containsEntry("pipelineId", Long.toString(f.branch()))
                        .containsEntry("segmentId", null));
        var staleWorkspace = get("/v1/workspace/network/pipelines/" + f.branch() + "/schematic", admin);
        assertSchematic(staleWorkspace, "pipeline-system:" + network.selected());
        assertThat(JsonPath.<List<Map<String, Object>>>read(staleWorkspace.body(), "$.connections"))
                .isEqualTo(JsonPath.<List<Map<String, Object>>>read(stale.body(), "$.connections"));
        var staleGeometry = get("/v1/workspace/network/pipelines/" + f.branch() + "/geometry", admin);
        assertWorkspaceRead(staleGeometry);
        var retiredPlacements = get(placementPath, admin);
        assertWorkspaceRead(retiredPlacements);
        assertThat(JsonPath.<List<Object>>read(retiredPlacements.body(), "$.placements")).isEmpty();
        assertThat(JsonPath.<List<Object>>read(staleGeometry.body(), "$.segmentDetails")).isEmpty();
        // Exercise the independent decommissioning predicate as well.
        new TransactionTemplate(transactions).executeWithoutResult(tx -> {
            var closed = entityManager.find(PipelineSegment.class, Long.parseLong(branchSegment));
            closed.recordLifecycle(null, null, LocalDate.now(ZoneOffset.UTC), null);
        });
        assertThat(JsonPath.<List<Map<String, Object>>>read(get(branch, admin).body(), "$.connections")).hasSize(2)
                .allSatisfy(edge -> assertThat(edge).containsEntry("pipelineId", Long.toString(f.branch()))
                        .containsEntry("segmentId", null));

        var endpointResult = get(declarations, admin);
        assertSchematic(endpointResult, "pipeline-system:" + network.selected());
        assertThat(JsonPath.<List<Object>>read(endpointResult.body(), "$.nodes")).isEmpty();
        assertThat(JsonPath.<List<Object>>read(endpointResult.body(), "$.connections")).isEmpty();
        assertThat(JsonPath.<List<String>>read(endpointResult.body(), "$.facilities[*].assetId")).containsExactly(booster);
        assertThat(JsonPath.<String>read(endpointResult.body(), "$.facilities[0].markerKind")).isEqualTo("other");
        assertThat(JsonPath.<List<Map<String, Object>>>read(endpointResult.body(), "$.endpointAttachments"))
                .hasSize(2).allSatisfy(attachment -> assertThat(attachment)
                        .containsOnlyKeys("pipelineId", "pipelineCode", "pipelineLabel", "assetId", "role")
                        .containsEntry("pipelineId", Long.toString(f.declarations()))
                        .containsEntry("pipelineCode", "R0754_PIPE_DECLARATIONS")
                        .containsEntry("pipelineLabel", "R0754_PIPE_DECLARATIONS")
                        .containsEntry("assetId", booster));
        assertEmptySchematic(get(filtered, admin), network.selected());
        assertEmptySchematic(get(endpoint + networkScope(network.empty()), admin), network.empty());

        var asset = get("/v1/network/assets/" + booster + networkScope(network.selected()), admin);
        assertThat(asset.statusCode()).isEqualTo(200);
        assertThat(JsonPath.<String>read(asset.body(), "$.asset.assetId")).isEqualTo(booster);
        assertThat(JsonPath.<Object>read(asset.body(), "$.asset.location")).isNull();
        var legacy = get("/v1/network/graph" + networkScope(network.selected()), admin);
        assertThat(legacy.statusCode()).isEqualTo(200);
        assertThat(JsonPath.<Map<String, Object>>read(legacy.body(), "$"))
                .containsOnlyKeys("scopeId", "asOfDate", "latestPublishedRevision", "source", "nodes", "connections");
        assertThat(JsonPath.<Map<String, Object>>read(legacy.body(), "$.connections[0]"))
                .containsOnlyKeys("connectionId", "code", "fromNodeId", "toNodeId", "connectionTypeCode",
                        "flowDirectionCode");
        var openapi = get("/api-docs", admin);
        assertThat(openapi.statusCode()).isEqualTo(200);
        Map<String, Object> paths = JsonPath.read(openapi.body(), "$.paths");
        assertThat(paths).containsKey(endpoint);
        assertThat(JsonPath.<List<String>>read(openapi.body(),
                "$.paths['/v1/network/schematic'].get.parameters[*].name")).containsExactlyInAnyOrder("scopeId", "pipelineId");

        // Parallel edges must retain their independent recorded identity and attribution.
        new TransactionTemplate(transactions).executeWithoutResult(tx -> {
            var segment = entityManager.find(PipelineSegment.class, Long.parseLong(mainSegment));
            var parallelEdge = new TopologyConnection("A1_PARALLEL", segment.getPipeline().getPipelineSystem(),
                    entityManager.find(TopologyNode.class, network.from()), entityManager.find(TopologyNode.class, network.to()),
                    segment, entityManager.find(ConnectionType.class, network.connectionType()),
                    entityManager.find(FlowDirection.class, network.flowDirection()));
            entityManager.persist(parallelEdge);
            entityManager.persist(new TopologyReachPlacement(companies.first(), parallelEdge, 1,
                    BigDecimal.ZERO, BigDecimal.ONE, false, 1, null, null, Instant.now(), List.of()));
            var category = new FacilityCategory("TRANSPORT", null, null, "Transport");
            entityManager.persist(category);
            entityManager.find(Facility.class, network.station()).getFacilityType().classify(category, true, "pump");
        });
        var parallel = get(main, admin);
        assertSchematic(parallel, "pipeline-system:" + network.selected());
        assertThat(JsonPath.<List<String>>read(parallel.body(), "$.connections[*].code"))
                .containsExactly("R0754_MAIN", "R0754_SPLIT", "A1_PARALLEL");
        assertThat(JsonPath.<List<String>>read(parallel.body(), "$.connections[*].segmentId"))
                .containsExactly(mainSegment, mainSegment, mainSegment);
        assertThat(JsonPath.<List<String>>read(parallel.body(), "$.connections[*].connectionId")).doesNotHaveDuplicates();
        assertThat(JsonPath.<String>read(parallel.body(), "$.facilities[0].markerKind")).isEqualTo("pump");

        String mainPlacements = "/v1/workspace/network/pipelines/" + f.main() + "/placements";
        var measured = get(mainPlacements, admin);
        assertWorkspaceRead(measured);
        assertThat(JsonPath.<List<String>>read(measured.body(), "$.placements[*].connectionId"))
                .containsExactlyInAnyOrderElementsOf(JsonPath.<List<String>>read(parallel.body(), "$.connections[*].connectionId"));
        // Adding a survey point with unknown PK and elevation invalidates every prior binding on this segment.
        txTemplate.executeWithoutResult(tx -> entityManager.persist(
                new dz.sh.hyflo.modules.engineering.topology.domain.model.Coordinate(1, BigDecimal.valueOf(35),
                        BigDecimal.valueOf(2), null, null, entityManager.find(PipelineSegment.class, Long.parseLong(mainSegment)))));
        var staleSurvey = get(mainPlacements, admin);
        assertWorkspaceRead(staleSurvey);
        assertThat(JsonPath.<List<Object>>read(staleSurvey.body(), "$.placements")).isEmpty();

        addSchematicOverflow(companies.first(), network, routes.foreignOwned());
        assertSchematicOverflow(get(placementPath, admin));
        assertSchematicOverflow(get(selected, admin));
        assertSchematic(get(main, admin), "pipeline-system:" + network.selected());
        jdbc.update("DELETE FROM T_30_01_11 WHERE F_02=? AND F_01 LIKE 'R0754_LIMIT_EDGE_%'", network.selected());
        assertSchematicOverflow(get(selected, admin));
        assertSchematic(get(main, admin), "pipeline-system:" + network.selected());

        jdbc.update("UPDATE T_10_01_15 SET F_03=?, F_11=? WHERE F_00=?",
                Timestamp.from(Instant.now().minusMillis(100)), adminId, network.networkGrant());
        assertNetworkDenied(get(placementPath, admin));
        assertNetworkDenied(get(main, admin));
        assertNetworkDenied(get(selected, admin));
    }

    private static void assertSchematic(HttpResponse<String> response, String scopeId) {
        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.headers().firstValue("Cache-Control")).contains("no-store");
        assertThat(JsonPath.<Map<String, Object>>read(response.body(), "$"))
                .containsOnlyKeys("scopeId", "asOfDate", "latestPublishedRevision", "source", "pipeline",
                        "nodes", "connections", "endpointAttachments", "facilities")
                .containsEntry("scopeId", scopeId).containsEntry("source", "CURRENT_RECORDS");
    }

    private static void assertEmptySchematic(HttpResponse<String> response, long systemId) {
        assertSchematic(response, "pipeline-system:" + systemId);
        for (String key : List.of("nodes", "connections", "endpointAttachments", "facilities")) {
            assertThat(JsonPath.<List<Object>>read(response.body(), "$." + key)).isEmpty();
        }
    }

    private static void assertSchematicOverflow(HttpResponse<String> response) {
        assertProblem(response, 503, "IDENTITY_UNAVAILABLE");
        assertThat(response.headers().firstValue("Cache-Control")).contains("no-store");
        assertThat(response.body()).doesNotContain("scopeId", "pipelineId", "facilities", "connections",
                "endpointAttachments", "R0754_");
    }

    private SchematicFixture createSchematicFixture(long owner, NetworkFixture network, long referenceId) {
        return new TransactionTemplate(transactions).execute(tx -> {
            var system = entityManager.getReference(PipelineSystem.class, network.selected());
            var reference = entityManager.getReference(Pipeline.class, referenceId);
            var origin = entityManager.getReference(TopologyNode.class, network.from());
            var junction = entityManager.getReference(TopologyNode.class, network.to());
            var connectionType = entityManager.getReference(ConnectionType.class, network.connectionType());
            var direction = entityManager.getReference(FlowDirection.class, network.flowDirection());
            var unknown = new FlowDirection("UNKNOWN", null, null, "Unspecified", true);
            var boosterType = new FacilityType("BOOSTER", null, null, "Booster", true);
            entityManager.persist(unknown);
            entityManager.persist(boosterType);
            var terminal = entityManager.createQuery("select f from Facility f where f.code = :code", Facility.class)
                    .setParameter("code", "R06_MAP_TERMINAL").getSingleResult();
            var status = entityManager.getReference(Facility.class, network.station()).getAssetStatus();
            var booster = networkFacility("R0754_BOOSTER", boosterType, status, owner, null);
            var main = schematicPipeline("R0754_PIPE_MAIN", system, owner, reference,
                    network.station(), terminal.getId());
            var branch = schematicPipeline("R0754_PIPE_BRANCH", system, owner, reference, null, null);
            var declarations = schematicPipeline("R0754_PIPE_DECLARATIONS", system, owner, reference,
                    booster.getId(), booster.getId());
            var filtered = schematicPipeline("R0754_PIPE_FILTERED", system, owner, reference,
                    network.foreignFacility(), network.retiredFacility());
            var terminalNode = new TopologyNode("R0754_TERMINAL_NODE", "Terminal", terminal.getId());
            var islandNode = new TopologyNode("R0754_ISLAND_NODE", "Separate station attachment", network.station());
            var boosterNode = new TopologyNode("R0754_BOOSTER_NODE", "Booster", booster.getId());
            var islandEnd = new TopologyNode("R0754_ISLAND_END", "Island endpoint", null);
            var hiddenNode = new TopologyNode("R0754_HIDDEN_NODE", "Retired node", network.retiredFacility());
            for (var node : List.of(terminalNode, islandNode, boosterNode, islandEnd, hiddenNode)) {
                entityManager.persist(node);
            }
            var mainSegment = routeSegment("R0754_MAIN_SEGMENT", main, 0, 1, null, null);
            var branchSegment = routeSegment("R0754_BRANCH_SEGMENT", branch, 0, 1, null, null);
            var hiddenSegment = routeSegment("R0754_HIDDEN_SEGMENT", filtered, 0, 1, null, null);
            for (var connection : List.of(
                    new TopologyConnection("R0754_MAIN", system, origin, junction, mainSegment, connectionType, direction),
                    new TopologyConnection("R0754_SPLIT", system, junction, terminalNode, mainSegment, connectionType, unknown),
                    new TopologyConnection("R0754_BRANCH", system, junction, boosterNode, branchSegment, connectionType, direction),
                    new TopologyConnection("R0754_ISLAND", system, islandNode, islandEnd, branchSegment, connectionType, direction),
                    new TopologyConnection("R0754_HIDDEN_EDGE", system, origin, hiddenNode, hiddenSegment, connectionType, direction))) {
                entityManager.persist(connection);
            }
            return new SchematicFixture(main.getId(), branch.getId(), declarations.getId(), filtered.getId(),
                    terminal.getId(), booster.getId(), List.of(network.from(), network.to(), terminalNode.getId(),
                            islandNode.getId(), boosterNode.getId(), islandEnd.getId()));
        });
    }

    private Pipeline schematicPipeline(String code, PipelineSystem system, long owner, Pipeline reference,
            Long departure, Long arrival) {
        var pipeline = new Pipeline(code, code, "DN500", null, BigDecimal.TEN, null, null, null,
                null, null, null, null, null, null, null, null, null, owner, departure, arrival, system,
                reference.getPipelineType(), reference.getOperationalStatus());
        entityManager.persist(pipeline);
        return pipeline;
    }

    private void addSchematicOverflow(long owner, NetworkFixture network, long referenceId) {
        new TransactionTemplate(transactions).executeWithoutResult(tx -> {
            var system = entityManager.getReference(PipelineSystem.class, network.selected());
            var reference = entityManager.getReference(Pipeline.class, referenceId);
            var from = entityManager.getReference(TopologyNode.class, network.from());
            var to = entityManager.getReference(TopologyNode.class, network.to());
            var type = entityManager.getReference(ConnectionType.class, network.connectionType());
            var direction = entityManager.getReference(FlowDirection.class, network.flowDirection());
            for (int index = 0; index < 501; index++) {
                entityManager.persist(new TopologyConnection("R0754_LIMIT_EDGE_" + index, system, from, to,
                        null, type, direction));
                schematicPipeline("R0754_LIMIT_PIPE_" + index, system, owner, reference, network.station(), null);
            }
        });
    }

    private record SchematicFixture(long main, long branch, long declarations, long filtered, long terminal,
            long booster, List<Long> nodes) {}

    @Test
    void readsAuthorizedCompanyNetworkWithDistinctSystemMembership() throws Exception {
        var c = createCompanies();
        long adminId = bootstrap.initializeWithPlatform(c.first(), "authz-admin", "authz-admin@example.invalid",
                PASSWORD, "synthetic-operator", "R0743_PLATFORM", "Synthetic platform");
        long observerId = createAccount(c.first());
        long restrictedId = createAccount(c.first(), "authz-restricted");
        long missingBaseId = createAccount(c.first(), "authz-missing-base");
        long platformId = createAccount(c.first(), "authz-platform");
        long emptyId = createAccount(c.third(), "authz-empty");
        long foreignId = createAccount(c.second(), "authz-foreign");
        var network = createNetworkFixture(c, adminId, observerId, true);
        var route = createRouteFixture(c.first(), network);
        var extra = new TransactionTemplate(transactions).execute(tx -> {
            var actor = entityManager.find(User.class, adminId);
            var ordinary = role("R0743_ORDINARY", permission("operating-scope.read"));
            entityManager.persist(new RolePermission(ordinary, permission("network.read")));
            entityManager.persist(new RolePermission(ordinary, permission("overview-inventory.read")));
            var networkGlobal = role("R0743_NETWORK", permission("network.global-read"));
            var overviewGlobal = role("R0743_OVERVIEW", permission("overview-inventory.global-read"));
            Instant now = Instant.now().minusSeconds(5);
            grant(actor, ordinary, AuthorizationScope.global(c.first()), now, null, actor);
            grant(entityManager.find(User.class, restrictedId), ordinary,
                    AuthorizationScope.pipelineSystem(c.first(), network.selected()), now, now.plusSeconds(3600), actor);
            grant(entityManager.find(User.class, missingBaseId), networkGlobal,
                    AuthorizationScope.global(c.first()), now, null, actor);
            for (long id : List.of(emptyId, foreignId)) {
                var user = entityManager.find(User.class, id);
                long company = id == emptyId ? c.third() : c.second();
                grant(user, ordinary, AuthorizationScope.global(company), now, null, actor);
                grant(user, networkGlobal, AuthorizationScope.global(company), now, null, actor);
            }
            var platformRole = entityManager.createQuery("select r from Role r where r.code='R0743_PLATFORM'", Role.class)
                    .getSingleResult();
            entityManager.persist(new dz.sh.hyflo.modules.foundation.identity.domain.model.PlatformRoleGrant(
                    entityManager.find(User.class, platformId), platformRole, now, null,
                    "synthetic platform-only", java.util.UUID.randomUUID().toString(), actor));

            var selected = entityManager.find(PipelineSystem.class, network.selected());
            var siblingPipeline = entityManager.find(Pipeline.class, route.sibling());
            var sibling = siblingPipeline.getPipelineSystem();
            var foreign = entityManager.find(PipelineSystem.class, network.foreign());
            var station = entityManager.find(Facility.class, network.station());
            var terminal = entityManager.createQuery("select f from Facility f where f.code='R06_MAP_TERMINAL'", Facility.class)
                    .getSingleResult();
            var root = entityManager.find(OrganizationUnit.class, c.first());
            var divisionType = entityManager.find(OrganizationUnit.class, c.division()).getOrganizationUnitType();
            LocalDate today = LocalDate.now(ZoneOffset.UTC);
            var division = new OrganizationUnit("R0743_DIVISION", null, null, "Eligible division", divisionType,
                    root, today.minusDays(2), null, root.getOrganizationUnitStatus());
            var expired = new OrganizationUnit("R0743_EXPIRED", null, null, "Expired division", divisionType,
                    root, today.minusDays(2), today, root.getOrganizationUnitStatus());
            entityManager.persist(division);
            entityManager.persist(expired);
            var excludedSystem = new PipelineSystem("R0743_EXCLUDED", null, null, "Excluded", null, null, null,
                    expired.getId(), selected.getPipelineSystemType(), selected.getOperationalStatus());
            var retiredSystem = new PipelineSystem("R0743_RETIRED", null, null, "Retired", null, today, null,
                    c.first(), selected.getPipelineSystemType(), selected.getOperationalStatus());
            entityManager.persist(excludedSystem);
            entityManager.persist(retiredSystem);
            var unlinked = inventoryFacility("R0743_UNLINKED", station.getFacilityType(), station.getAssetStatus(),
                    c.first(), null, null);
            var decom = inventoryFacility("R0743_DECOM", station.getFacilityType(), station.getAssetStatus(),
                    c.first(), today, null);
            var endpointOnly = inventoryFacility("R0743_ENDPOINT", station.getFacilityType(), station.getAssetStatus(),
                    division.getId(), null, null);
            var lateOnly = inventoryFacility("R0743_LATE", station.getFacilityType(), station.getAssetStatus(),
                    division.getId(), null, null);
            var wrongConnection = inventoryFacility("R0743_WRONG_CONNECTION", station.getFacilityType(),
                    station.getAssetStatus(), c.first(), null, null);
            entityManager.persist(new PipelineSystemFacility(unlinked.getId(), excludedSystem));
            entityManager.persist(new PipelineSystemFacility(unlinked.getId(), retiredSystem));
            entityManager.persist(new PipelineSystemFacility(decom.getId(), selected));
            entityManager.persist(new PipelineSystemFacility(station.getId(), sibling));
            entityManager.persist(new PipelineSystemFacility(terminal.getId(), sibling));
            entityManager.persist(new PipelineSystemFacility(network.foreignFacility(), foreign));
            var foreignPipeline = routePipeline("R0743_FOREIGN", foreign, c.second(), siblingPipeline, null, null);
            var excludedPipeline = routePipeline("R0743_EXCLUDED_PIPE", excludedSystem, c.first(), siblingPipeline, null, null);
            var retiredPipeline = routePipeline("R0743_RETIRED_PIPE", retiredSystem, c.first(), siblingPipeline, null, null);
            inventoryPipeline("R0743_ENDPOINT_PIPE", sibling, siblingPipeline.getPipelineType(),
                    siblingPipeline.getOperationalStatus(), division.getId(), terminal, endpointOnly, null, null);
            long endpointPipeline = entityManager.createQuery("select p.id from Pipeline p where p.code='R0743_ENDPOINT_PIPE'", Long.class)
                    .getSingleResult();
            var siblingSegment = routeSegment("R0743_SIBLING_SEG", siblingPipeline, 0, 1, null, null);
            entityManager.persist(new Coordinate(1, new BigDecimal("35.5"), new BigDecimal("-1.5"),
                    new BigDecimal("9"), BigDecimal.ZERO, siblingSegment));
            var wrongNode = new TopologyNode("R0743_WRONG_NODE", "Wrong system node", wrongConnection.getId());
            entityManager.persist(wrongNode);
            var wrong = new TopologyConnection("R0743_WRONG_EDGE", sibling, wrongNode,
                    entityManager.find(TopologyNode.class, network.to()), siblingSegment,
                    entityManager.find(ConnectionType.class, network.connectionType()),
                    entityManager.find(FlowDirection.class, network.flowDirection()));
            entityManager.persist(wrong);
            entityManager.flush();
            // A synthetic persisted inconsistency bypasses the constructor only in this isolated schema.
            entityManager.createNativeQuery("UPDATE T_30_01_11 SET F_02=:system WHERE F_00=:id")
                    .setParameter("system", selected.getId()).setParameter("id", wrong.getId()).executeUpdate();
            var firstRevision = entityManager.find(TopologyRevision.class, network.revision());
            var tied = new TopologyRevision(5, "b".repeat(64), firstRevision.getPublishedAt(),
                    firstRevision.getSnapshotFileId(), 1L, adminId, selected);
            entityManager.persist(tied);
            long siblingRevision = entityManager.createQuery("select r.id from TopologyRevision r where r.pipelineSystem.id=:id", Long.class)
                    .setParameter("id", sibling.getId()).getSingleResult();
            long lateSystem = 0;
            for (int i = 0; i < 498; i++) {
                var system = new PipelineSystem("R0743_PAGE_" + i, null, null, "Page system " + i, null, null, null,
                        division.getId(), selected.getPipelineSystemType(), selected.getOperationalStatus());
                entityManager.persist(system);
                if (i == 497) {
                    lateSystem = system.getId();
                    entityManager.persist(new PipelineSystemFacility(station.getId(), system));
                    entityManager.persist(new PipelineSystemFacility(lateOnly.getId(), system));
                }
            }
            var expectedAssets = new ArrayList<>(network.pageIds());
            expectedAssets.addAll(List.of(network.station(), network.siblingFacility(), terminal.getId(),
                    endpointOnly.getId(), lateOnly.getId()));
            for (String code : List.of("R06_MAP_UNLOCATED", "R06_MAP_DANGLING", "R06_MAP_INVALID")) {
                expectedAssets.add(entityManager.createQuery("select f.id from Facility f where f.code=:code", Long.class)
                        .setParameter("code", code).getSingleResult());
            }
            expectedAssets.sort(Long::compareTo);
            var expectedPipelines = new ArrayList<>(route.pipelineIds());
            expectedPipelines.add(route.sibling());
            expectedPipelines.add(endpointPipeline);
            expectedPipelines.sort(Long::compareTo);
            return new CompanyNetworkFixture(sibling.getId(), lateSystem, terminal.getId(), endpointOnly.getId(),
                    lateOnly.getId(), unlinked.getId(), decom.getId(), wrongConnection.getId(), foreignPipeline.getId(),
                    excludedPipeline.getId(), retiredPipeline.getId(), tied.getId(), siblingRevision,
                    networkGlobal.getId(), overviewGlobal.getId(), List.copyOf(expectedAssets), List.copyOf(expectedPipelines));
        });
        String admin = login("authz-admin");
        String restricted = login("authz-restricted");
        String missingBase = login("authz-missing-base");
        String platform = login("authz-platform");
        String empty = login("authz-empty");
        String foreign = login("authz-foreign");
        String company = "?scopeId=company%3A" + c.first();
        String system = networkScope(network.selected());
        String pipelines = "/v1/network/pipelines";
        String assets = "/v1/network/assets";
        String geometry = pipelines + "/" + route.pipelineIds().getFirst() + "/geometry";
        String asset = assets + "/facility:" + network.station();
        String workspacePipelines = "/v1/workspace/network/pipelines";
        String workspaceAssets = "/v1/workspace/network/assets";
        String workspaceGeometry = workspacePipelines + "/" + route.pipelineIds().getFirst() + "/geometry";
        String workspaceAsset = workspaceAssets + "/facility:" + network.station();
        String workspaceSibling = workspacePipelines + "/" + route.sibling() + "/geometry";
        var routes = List.of(pipelines, assets, geometry, asset);
        for (String path : List.of(workspaceGeometry, workspaceAsset)) {
            assertProblem(get(path, null), 401, "AUTHENTICATION_REQUIRED");
            for (String access : List.of(missingBase, platform, empty, foreign)) assertNetworkDenied(get(path, access));
        }
        assertNetworkDenied(get(workspaceSibling, restricted));
        var restrictedAsset = get(workspaceAsset, restricted);
        assertWorkspaceRead(restrictedAsset);
        assertThat(JsonPath.<List<String>>read(restrictedAsset.body(), "$.asset.systemScopeIds"))
                .containsExactly("pipeline-system:" + network.selected());
        assertThat(JsonPath.<List<String>>read(restrictedAsset.body(), "$.systemContexts[*].scopeId"))
                .containsExactly("pipeline-system:" + network.selected());
        assertWorkspaceRead(get(workspaceGeometry, restricted));
        for (String path : routes) {
            assertProblem(get(path + company, null), 401, "AUTHENTICATION_REQUIRED");
            for (String access : List.of(admin, restricted, missingBase, platform, foreign))
                assertNetworkDenied(get(path + company, access));
        }
        long overviewGrant = grantCompanyInventoryPermission(adminId, c.first(), extra.overviewRole());
        for (String path : routes) assertNetworkDenied(get(path + company, admin));
        String overview = "/v1/overview/inventory" + company;
        var overviewBefore = get(overview, admin);
        assertThat(overviewBefore.statusCode()).isEqualTo(200);
        long networkGrant = grantCompanyInventoryPermission(adminId, c.first(), extra.networkRole());
        for (String path : routes) assertThat(get(path + company, admin).statusCode()).isEqualTo(200);
        assertThat(JsonPath.<Map<String,Object>>read(get(overview, admin).body(), "$"))
                .isEqualTo(JsonPath.<Map<String,Object>>read(overviewBefore.body(), "$"));
        jdbc.update("UPDATE T_10_01_15 SET F_03=?, F_11=? WHERE F_00=?",
                Timestamp.from(Instant.now()), adminId, overviewGrant);
        for (String path : routes) {
            assertThat(get(path + company, admin).statusCode()).isEqualTo(200);
            for (String scope : List.of("", "?scopeId=company%3A0", "?scopeId=company%3A" + Long.MAX_VALUE,
                    "?scopeId=company%3A" + c.second(), "?scopeId=company%3A" + c.inactive()))
                assertNetworkDenied(get(path + scope, admin));
        }
        assertNetworkDenied(get("/v1/network/graph" + company, admin));
        assertProblem(get(pipelines + company + "&afterId=0", admin), 400, "INVALID_REQUEST");
        assertProblem(get(assets + company + "&q=" + "x".repeat(101), admin), 400, "INVALID_REQUEST");
        assertNetworkDenied(get(assets + company + "&afterId=invalid", restricted));
        assertProblem(get(assets + company + "&afterId=invalid", admin), 400, "INVALID_REQUEST");

        var pipelineItems = traverseCompanyPages(pipelines + company, admin, "pipelineId", extra.pipelineIds()
                .stream().map(String::valueOf).toList(), c.first());
        var assetItems = traverseCompanyPages(assets + company, admin, "assetId", extra.assetIds()
                .stream().map(id -> "facility:" + id).toList(), c.first());
        assertThat(pipelineItems).allSatisfy(item -> assertThat(item).containsOnlyKeys("pipelineId", "code", "label", "systemScopeId"));
        assertThat(pipelineItems.stream().map(item -> item.get("systemScopeId")).distinct().toList())
                .containsExactlyInAnyOrder("pipeline-system:" + network.selected(), "pipeline-system:" + extra.sibling());
        var shared = assetItems.stream().filter(item -> item.get("assetId").equals("facility:" + network.station())).findFirst().orElseThrow();
        assertThat(shared).containsOnlyKeys("assetId", "code", "label", "facilityTypeCode", "location", "systemScopeIds", "graphicalSymbolRef")
                .containsEntry("systemScopeIds", List.of("pipeline-system:" + network.selected(),
                        "pipeline-system:" + extra.sibling(), "pipeline-system:" + extra.lateSystem()));
        var detail = get(asset + company, admin);
        assertCompanyNetworkResponse(detail, c.first());
        assertThat(JsonPath.<Map<String,Object>>read(detail.body(), "$.asset")).isEqualTo(shared);
        assertThat(JsonPath.<List<String>>read(detail.body(), "$.systemContexts[*].scopeId"))
                .containsExactly("pipeline-system:" + network.selected(), "pipeline-system:" + extra.sibling(),
                        "pipeline-system:" + extra.lateSystem());
        assertThat(JsonPath.<String>read(detail.body(), "$.systemContexts[0].label")).isEqualTo("Selected");
        assertThat(JsonPath.<String>read(detail.body(), "$.systemContexts[0].latestPublishedRevision.revisionId"))
                .isEqualTo(Long.toString(extra.selectedRevision()));
        assertThat(JsonPath.<String>read(detail.body(), "$.systemContexts[1].latestPublishedRevision.revisionId"))
                .isEqualTo(Long.toString(extra.siblingRevision()));
        assertThat(JsonPath.<Object>read(detail.body(), "$.systemContexts[2].latestPublishedRevision")).isNull();
        assertDecimal(detail.body(), "$.asset.location.latitudeDeg", "35.125");
        var resourceDetail = get(workspaceAsset, admin);
        assertWorkspaceRead(resourceDetail);
        assertThat(JsonPath.<Map<String, Object>>read(resourceDetail.body(), "$"))
                .containsOnlyKeys("asOfDate", "asset", "systemContexts", "information");
        for (String field : List.of("asset", "systemContexts")) {
            assertThat(JsonPath.<Object>read(resourceDetail.body(), "$." + field))
                    .isEqualTo(JsonPath.<Object>read(detail.body(), "$." + field));
        }
        var unlocated = get(workspaceAssets + "/facility:" + extra.endpointOnly(), admin);
        assertWorkspaceRead(unlocated);
        assertThat(JsonPath.<Object>read(unlocated.body(), "$.asset.location")).isNull();
        var terminal = get(assets + "/facility:" + extra.terminal() + company, admin);
        assertDecimal(terminal.body(), "$.asset.location.longitudeDeg", "-1.5");
        assertThat(JsonPath.<List<String>>read(terminal.body(), "$.asset.systemScopeIds"))
                .containsExactly("pipeline-system:" + network.selected(), "pipeline-system:" + extra.sibling());
        for (String code : List.of("R06_MAP_UNLOCATED", "R06_MAP_DANGLING", "R06_MAP_INVALID", "R0743_ENDPOINT", "R0743_LATE")) {
            var item = assetItems.stream().filter(row -> code.equals(row.get("code"))).findFirst().orElseThrow();
            assertThat(item.get("location")).isNull();
        }
        var search = get(assets + company + "&q=%20r06_page_%20", admin);
        assertThat(JsonPath.<List<String>>read(search.body(), "$.items[*].assetId")).containsExactlyElementsOf(
                network.pageIds().subList(0, 50).stream().map(id -> "facility:" + id).toList());
        String cursor = JsonPath.read(search.body(), "$.nextAfterId");
        assertThat(cursor).isEqualTo(network.pageIds().get(49).toString());
        assertThat(JsonPath.<List<String>>read(get(assets + company + "&q=r06_page_&afterId=" + cursor, admin).body(),
                "$.items[*].assetId")).containsExactly("facility:" + network.pageIds().getLast());

        var routeResponse = get(geometry + company, admin);
        assertCompanyNetworkResponse(routeResponse, c.first());
        assertThat(JsonPath.<Map<String, Object>>read(routeResponse.body(), "$")).doesNotContainKey("segmentDetails");
        assertThat(JsonPath.<String>read(routeResponse.body(), "$.pipeline.systemScopeId"))
                .isEqualTo("pipeline-system:" + network.selected());
        assertThat(JsonPath.<List<String>>read(routeResponse.body(), "$.segments[*].code"))
                .containsExactly("R0721_FIRST", "R0721_SECOND", "R0721_THIRD");
        assertThat(JsonPath.<List<Integer>>read(routeResponse.body(), "$.segments[0].points[*].sequence"))
                .containsExactly(1, 2, 3);
        assertDecimal(routeResponse.body(), "$.segments[0].points[0].elevationM", "-12.625125");
        assertThat(JsonPath.<Object>read(routeResponse.body(), "$.segments[0].points[1].chainageKm")).isNull();
        assertThat(JsonPath.<List<Object>>read(routeResponse.body(), "$.segments[1].points")).isEmpty();
        assertThat(JsonPath.<Object>read(routeResponse.body(), "$.horizontalReference")).isNull();
        assertThat(JsonPath.<Object>read(routeResponse.body(), "$.elevationReference")).isNull();
        var resourceRoute = get(workspaceGeometry, admin);
        assertWorkspaceRead(resourceRoute);
        assertThat(JsonPath.<Map<String, Object>>read(resourceRoute.body(), "$")).containsOnlyKeys("asOfDate",
                "pipeline", "source", "horizontalReference", "elevationReference", "segments", "systemContexts", "information", "segmentDetails");
        for (String field : List.of("pipeline", "source", "horizontalReference", "elevationReference", "segments", "systemContexts")) {
            assertThat(JsonPath.<Object>read(resourceRoute.body(), "$." + field))
                    .isEqualTo(JsonPath.<Object>read(routeResponse.body(), "$." + field));
        }
        var siblingGeometry = get(pipelines + "/" + route.sibling() + "/geometry" + company, admin);
        assertWorkspaceRead(get(workspaceSibling, admin));
        assertCompanyNetworkResponse(siblingGeometry, c.first());
        assertThat(JsonPath.<String>read(siblingGeometry.body(), "$.pipeline.systemScopeId")).isEqualTo("pipeline-system:" + extra.sibling());
        assertDecimal(siblingGeometry.body(), "$.segments[0].points[0].elevationM", "9");
        String emptyGeometry = pipelines + "/" + route.pipelineIds().getLast() + "/geometry";
        assertThat(JsonPath.<List<Object>>read(get(emptyGeometry + company, admin).body(), "$.segments")).isEmpty();
        for (String id : List.of("invalid", Long.toString(Long.MAX_VALUE), Long.toString(route.foreignOwned()),
                Long.toString(route.retired()), Long.toString(route.decommissioned()), Long.toString(extra.foreignPipeline()),
                Long.toString(extra.excludedPipeline()), Long.toString(extra.retiredPipeline())))
            assertGeometryDenied(get(pipelines + "/" + id + "/geometry" + company, admin));
        for (String id : List.of("invalid", "facility:" + Long.MAX_VALUE, "facility:" + network.foreignFacility(),
                "facility:" + network.retiredFacility(), "facility:" + extra.unlinked(), "facility:" + extra.decom(),
                "facility:" + extra.wrongConnection()))
            assertNetworkDenied(get(assets + "/" + id + company, admin));
        for (String id : List.of("invalid", Long.toString(Long.MAX_VALUE), Long.toString(extra.foreignPipeline()),
                Long.toString(extra.retiredPipeline()))) {
            assertNetworkDenied(get(workspacePipelines + "/" + id + "/geometry", admin));
        }
        for (String id : List.of("invalid", "facility:" + Long.MAX_VALUE, "facility:" + network.foreignFacility(),
                "facility:" + extra.unlinked())) {
            assertNetworkDenied(get(workspaceAssets + "/" + id, admin));
        }
        String emptyScope = "?scopeId=company%3A" + c.third();
        traverseCompanyPages(pipelines + emptyScope, empty, "pipelineId", List.of(), c.third());
        traverseCompanyPages(assets + emptyScope, empty, "assetId", List.of(), c.third());
        assertNetworkDenied(get(geometry + emptyScope, empty));
        assertNetworkDenied(get(asset + emptyScope, empty));
        String foreignScope = "?scopeId=company%3A" + c.second();
        traverseCompanyPages(pipelines + foreignScope, foreign, "pipelineId", List.of(Long.toString(extra.foreignPipeline())), c.second());
        traverseCompanyPages(assets + foreignScope, foreign, "assetId", List.of("facility:" + network.foreignFacility()), c.second());
        assertNetworkDenied(get(geometry + foreignScope, foreign));
        assertNetworkDenied(get(asset + foreignScope, foreign));

        long start = System.nanoTime();
        long bytes = 0;
        for (long id : extra.pipelineIds()) {
            var response = get(pipelines + "/" + id + "/geometry" + company, admin);
            assertCompanyNetworkResponse(response, c.first());
            bytes += response.body().getBytes(java.nio.charset.StandardCharsets.UTF_8).length;
        }
        System.out.printf("R07.4.3 geometry synthetic: requests=%d decodedUtf8Bytes=%d elapsedMs=%d%n",
                extra.pipelineIds().size(), bytes, (System.nanoTime() - start) / 1_000_000);

        new TransactionTemplate(transactions).executeWithoutResult(tx -> {
            var pipeline = entityManager.find(Pipeline.class, route.pipelineIds().getLast());
            for (int i = 0; i < 501; i++) routeSegment("R0743_LIMIT_" + i, pipeline, 0, 1, null, null);
        });
        var tooLarge = get(emptyGeometry + company, admin);
        assertProblem(tooLarge, 503, "IDENTITY_UNAVAILABLE");
        assertThat(tooLarge.headers().firstValue("Cache-Control")).contains("no-store");
        assertThat(tooLarge.body()).doesNotContain("pipelineId", "segments", "points", "systemContexts");
        var resourceTooLarge = get(workspacePipelines + "/" + route.pipelineIds().getLast() + "/geometry", admin);
        assertProblem(resourceTooLarge, 503, "IDENTITY_UNAVAILABLE");
        assertThat(resourceTooLarge.headers().firstValue("Cache-Control")).contains("no-store");
        assertThat(resourceTooLarge.body()).doesNotContain("pipelineId", "segments", "points", "systemContexts");
        verifySegmentMembership(c, network, route, extra, admin, restricted, platform);

        var docs = get("/api-docs", admin);
        assertThat(docs.statusCode()).isEqualTo(200);
        assertThat(docs.body()).contains("/v1/network/pipelines", "/v1/network/pipelines/{pipelineId}/geometry",
                "/v1/network/assets", "/v1/network/assets/{assetId}", "scopeId");
        jdbc.update("UPDATE T_10_01_15 SET F_03=?, F_11=? WHERE F_00=?",
                Timestamp.from(Instant.now()), adminId, networkGrant);
        for (String path : routes) {
            assertNetworkDenied(get(path + company, admin));
            var original = get(path + system, admin);
            assertThat(original.statusCode()).isEqualTo(200);
            assertThat(original.body()).doesNotContain("systemContexts", "systemScopeId");
        }
        assertThat(get("/v1/network/graph" + system, admin).statusCode()).isEqualTo(200);
    }

    private record SegmentMembershipFixture(long departure, long arrival, long otherPipeline, long siblingOnly,
            long lateOnly, long overflowOnly, long latePipeline, List<Long> excluded) {}

    private void verifySegmentMembership(Companies companies, NetworkFixture network, RouteFixture routes,
            CompanyNetworkFixture extra, String admin, String restricted, String platform) throws Exception {
        var fixture = new TransactionTemplate(transactions).execute(tx -> {
            var station = entityManager.find(Facility.class, network.station());
            var category = new FacilityCategory("TRANSPORT", null, null, "Transport");
            entityManager.persist(category);
            var type = new FacilityType("PS", null, null, "Pumping station", true);
            type.classify(category, true, true, "other");
            entityManager.persist(type);
            var status = station.getAssetStatus();
            long owner = companies.first();
            var dep = inventoryFacility("E03_DEPARTURE", type, status, owner, null, null);
            var arr = inventoryFacility("E03_ARRIVAL", type, status, owner, null, null);
            var other = inventoryFacility("E03_OTHER_PIPE", type, status, owner, null, null);
            var sibling = inventoryFacility("E03_SIBLING", type, status, owner, null, null);
            var late = inventoryFacility("E03_LATE", type, status, owner, null, null);
            var overflow = inventoryFacility("E03_OVERFLOW", type, status, owner, null, null);
            var hidden = new ArrayList<Long>();
            for (String code : List.of("RETIRED_SEG", "DECOM_SEG", "RETIRED_PIPE", "DECOM_PIPE",
                    "FOREIGN_PIPE", "EXCLUDED_SYSTEM", "RETIRED_SYSTEM")) {
                hidden.add(inventoryFacility("E03_" + code, type, status, owner, null, null).getId());
            }
            LocalDate today = LocalDate.now(ZoneOffset.UTC);
            hidden.add(inventoryFacility("E03_EXPIRED_OWNER", type, status, companies.expired(), null, null).getId());
            hidden.add(inventoryFacility("E03_DECOM_FACILITY", type, status, owner, today, null).getId());
            hidden.add(network.retiredFacility());
            hidden.add(network.foreignFacility());
            hidden.add(Long.MAX_VALUE);
            var lateSystem = entityManager.find(PipelineSystem.class, extra.lateSystem());
            var sample = entityManager.find(Pipeline.class, routes.pipelineIds().getFirst());
            var latePipeline = routePipeline("E03_LATE_PIPE", lateSystem, owner, sample, null, null);
            return new SegmentMembershipFixture(dep.getId(), arr.getId(), other.getId(), sibling.getId(),
                    late.getId(), overflow.getId(), latePipeline.getId(), List.copyOf(hidden));
        });
        String scope = networkScope(network.selected());
        String company = "?scopeId=company%3A" + companies.first();
        String assets = "/v1/network/assets";
        String workspace = "/v1/workspace/network/assets/facility:";
        String graph = "/v1/network/graph" + scope;
        String overview = "/v1/overview/inventory" + scope;
        var graphBefore = get(graph, restricted);
        var inventoryBefore = get(overview, restricted);
        var mapBefore = get(MAP_INVENTORY, admin);
        assertThat(graphBefore.statusCode()).isEqualTo(200);
        assertThat(inventoryBefore.statusCode()).isEqualTo(200);
        assertThat(mapBefore.statusCode()).isEqualTo(200);
        assertNetworkDenied(get(workspace + fixture.departure(), restricted));

        new TransactionTemplate(transactions).executeWithoutResult(tx -> {
            var first = entityManager.find(PipelineSegment.class, routes.firstSegment());
            first.changeEndpoints(fixture.departure(), fixture.arrival());
            entityManager.find(PipelineSegment.class, routes.secondSegment())
                    .changeEndpoints(fixture.departure(), fixture.excluded().get(10));
            entityManager.find(PipelineSegment.class, routes.thirdSegment())
                    .changeEndpoints(Long.MAX_VALUE, null);
            var selected = first.getPipeline();
            routeSegment("E03_OTHER_SEG", entityManager.find(Pipeline.class, routes.pipelineIds().get(1)),
                    0, 1, null, null).changeEndpoints(null, fixture.otherPipeline());
            routeSegment("E03_SIBLING_SEG", entityManager.find(Pipeline.class, routes.sibling()),
                    2, 3, null, null).changeEndpoints(fixture.siblingOnly(), null);
            routeSegment("E03_LATE_SEG", entityManager.find(Pipeline.class, fixture.latePipeline()),
                    0, 1, null, null).changeEndpoints(fixture.departure(), fixture.lateOnly());
            // The existing overflow fixture deliberately exceeds the geometry limit.
            entityManager.createQuery("select s from PipelineSegment s where s.code='R0743_LIMIT_500'", PipelineSegment.class)
                    .getSingleResult().changeEndpoints(fixture.overflowOnly(), null);
            LocalDate today = LocalDate.now(ZoneOffset.UTC);
            routeSegment("E03_CLOSED_SEG", selected, 7, 8, null, today)
                    .changeEndpoints(fixture.excluded().get(0), null);
            routeSegment("E03_DECOM_SEG", selected, 8, 9, today, null)
                    .changeEndpoints(null, fixture.excluded().get(1));
            var parents = List.of(routes.retired(), routes.decommissioned(), routes.foreignOwned(),
                    extra.excludedPipeline(), extra.retiredPipeline());
            for (int i = 0; i < parents.size(); i++) {
                routeSegment("E03_HIDDEN_PARENT_" + i, entityManager.find(Pipeline.class, parents.get(i)),
                        0, 1, null, null).changeEndpoints(fixture.excluded().get(i + 2), null);
            }
            // Current segment references with ineligible facility owner/lifecycle remain hidden.
            routeSegment("E03_HIDDEN_FACILITIES", entityManager.find(Pipeline.class, routes.pipelineIds().get(2)),
                    0, 1, null, null).changeEndpoints(fixture.excluded().get(7), fixture.excluded().get(8));
            routeSegment("E03_RETIRED_FACILITY", entityManager.find(Pipeline.class, routes.pipelineIds().get(2)),
                    1, 2, null, null).changeEndpoints(fixture.excluded().get(9), null);
        });

        var scoped = get(assets + scope + "&q=E03_", restricted);
        assertThat(scoped.statusCode()).isEqualTo(200);
        assertThat(scoped.headers().firstValue("Cache-Control")).contains("no-store");
        assertThat(JsonPath.<List<String>>read(scoped.body(), "$.items[*].assetId")).containsExactly(
                "facility:" + fixture.departure(), "facility:" + fixture.arrival(),
                "facility:" + fixture.otherPipeline(), "facility:" + fixture.overflowOnly());
        var companyPage = get(assets + company + "&q=E03_", admin);
        assertCompanyNetworkResponse(companyPage, companies.first());
        assertThat(JsonPath.<List<String>>read(companyPage.body(), "$.items[*].assetId")).containsExactly(
                "facility:" + fixture.departure(), "facility:" + fixture.arrival(), "facility:" + fixture.otherPipeline(),
                "facility:" + fixture.siblingOnly(), "facility:" + fixture.lateOnly(), "facility:" + fixture.overflowOnly());
        var companyDetail = get(assets + "/facility:" + fixture.departure() + company, admin);
        assertCompanyNetworkResponse(companyDetail, companies.first());
        assertThat(JsonPath.<List<String>>read(companyDetail.body(), "$.asset.systemScopeIds"))
                .containsExactly("pipeline-system:" + network.selected(), "pipeline-system:" + extra.lateSystem());
        var resource = get(workspace + fixture.departure(), restricted);
        assertWorkspaceRead(resource);
        assertThat(JsonPath.<List<String>>read(resource.body(), "$.asset.systemScopeIds"))
                .containsExactly("pipeline-system:" + network.selected());
        assertThat(JsonPath.<Object>read(resource.body(), "$.asset.location")).isNull();
        assertThat(get(assets + "/facility:" + fixture.departure() + scope, restricted).statusCode()).isEqualTo(200);
        assertWorkspaceRead(get(workspace + fixture.departure() + "/composition", restricted));
        assertNetworkDenied(get(workspace + fixture.departure() + "/alarms", restricted));
        assertNetworkDenied(get(workspace + fixture.departure(), platform));
        assertNetworkDenied(get(workspace + fixture.siblingOnly(), restricted));
        assertNetworkDenied(get(workspace + fixture.lateOnly(), restricted));
        assertWorkspaceRead(get(workspace + fixture.overflowOnly(), restricted));
        for (long id : fixture.excluded()) {
            assertNetworkDenied(get(assets + "/facility:" + id + company, admin));
            assertNetworkDenied(get(workspace + id, restricted));
        }
        String pipeline = Long.toString(routes.pipelineIds().getFirst());
        assertFocus(get("/v1/network/map/focus/pipeline:" + pipeline, restricted), "pipeline:" + pipeline,
                List.of("facility:" + fixture.departure(), "facility:" + fixture.arrival()));
        var geometry = get("/v1/workspace/network/pipelines/" + pipeline + "/geometry", restricted);
        assertWorkspaceRead(geometry);
        assertThat(JsonPath.<String>read(geometry.body(), "$.segmentDetails[0].departureFacility.assetId"))
                .isEqualTo("facility:" + fixture.departure());
        assertThat(JsonPath.<String>read(geometry.body(), "$.segmentDetails[0].arrivalFacility.assetId"))
                .isEqualTo("facility:" + fixture.arrival());
        assertThat(JsonPath.<Object>read(geometry.body(), "$.segmentDetails[1].arrivalFacility")).isNull();
        assertThat(JsonPath.<Object>read(geometry.body(), "$.segmentDetails[2].departureFacility")).isNull();
        for (var entry : List.of(Map.entry(graph, graphBefore), Map.entry(overview, inventoryBefore),
                Map.entry(MAP_INVENTORY, mapBefore))) {
            var after = get(entry.getKey(), MAP_INVENTORY.equals(entry.getKey()) ? admin : restricted);
            assertThat(after.statusCode()).isEqualTo(200);
            assertThat(JsonPath.<Map<String, Object>>read(after.body(), "$"))
                    .isEqualTo(JsonPath.<Map<String, Object>>read(entry.getValue().body(), "$"));
        }
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM T_30_01_13 WHERE F_01 IN (?, ?)", Long.class,
                fixture.departure(), fixture.arrival())).isZero();
    }

    private static void assertWorkspaceRead(HttpResponse<String> response) {
        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.headers().firstValue("Cache-Control")).contains("no-store");
        assertThat(JsonPath.<Map<String, Object>>read(response.body(), "$"))
                .doesNotContainKeys("scopeId", "latestPublishedRevision");
    }

    private static void assertCompanyNetworkResponse(HttpResponse<String> response, long company) {
        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.headers().firstValue("Cache-Control")).contains("no-store");
        Map<String,Object> body = JsonPath.read(response.body(), "$");
        assertThat(body).containsEntry("scopeId", "company:" + company).containsEntry("latestPublishedRevision", null)
                .containsKey("systemContexts");
        LocalDate today = LocalDate.now(ZoneOffset.UTC);
        assertThat(LocalDate.parse((String) body.get("asOfDate"))).isIn(today.minusDays(1), today);
        assertThat(response.body()).doesNotContain("snapshotFileId", "contentHash", "publishedByActorId", "workflowInstanceId");
    }

    private List<Map<String,Object>> traverseCompanyPages(String url, String access, String idKey,
            List<String> expected, long company) throws Exception {
        List<Map<String,Object>> all = new ArrayList<>();
        String cursor = null;
        long start = System.nanoTime();
        long bytes = 0;
        int requests = 0;
        do {
            var response = get(url + (cursor == null ? "" : "&afterId=" + cursor), access);
            assertCompanyNetworkResponse(response, company);
            assertThat(JsonPath.<Map<String,Object>>read(response.body(), "$"))
                    .containsOnlyKeys("scopeId", "asOfDate", "latestPublishedRevision", "items", "nextAfterId", "systemContexts");
            List<Map<String,Object>> page = JsonPath.read(response.body(), "$.items");
            assertThat(page.size()).isLessThanOrEqualTo(50);
            var represented = new java.util.TreeSet<Long>();
            for (var item : page) {
                if (idKey.equals("pipelineId")) {
                    represented.add(Long.parseLong(((String) item.get("systemScopeId")).substring("pipeline-system:".length())));
                } else {
                    for (Object scope : (List<?>) item.get("systemScopeIds"))
                        represented.add(Long.parseLong(((String) scope).substring("pipeline-system:".length())));
                }
            }
            assertThat(JsonPath.<List<String>>read(response.body(), "$.systemContexts[*].scopeId"))
                    .containsExactlyElementsOf(represented.stream().map(id -> "pipeline-system:" + id).toList());
            all.addAll(page);
            cursor = JsonPath.read(response.body(), "$.nextAfterId");
            if (cursor != null) {
                assertThat(page).hasSize(50);
                assertThat(cursor).isEqualTo(((String) page.getLast().get(idKey)).replace("facility:", ""));
            }
            bytes += response.body().getBytes(java.nio.charset.StandardCharsets.UTF_8).length;
            assertThat(++requests).isLessThanOrEqualTo(Math.max(1, (expected.size() + 49) / 50));
        } while (cursor != null);
        assertThat(all.stream().map(item -> (String) item.get(idKey)).toList()).containsExactlyElementsOf(expected);
        System.out.printf("R07.4.3 %s synthetic: items=%d requests=%d decodedUtf8Bytes=%d elapsedMs=%d%n",
                idKey, all.size(), requests, bytes, (System.nanoTime() - start) / 1_000_000);
        return all;
    }

    private record CompanyNetworkFixture(long sibling, long lateSystem, long terminal, long endpointOnly, long lateOnly,
            long unlinked, long decom, long wrongConnection, long foreignPipeline, long excludedPipeline,
            long retiredPipeline, long selectedRevision, long siblingRevision, long networkRole, long overviewRole,
            List<Long> assetIds, List<Long> pipelineIds) {}

    @Test
    void readsScopedPipelineGeometryAndElevation() throws Exception {
        var companies = createCompanies();
        long adminId = bootstrap.initialize(companies.first(), "authz-admin", "authz-admin@example.invalid",
                PASSWORD, "synthetic-operator");
        long observerId = createAccount(companies.first());
        var network = createNetworkFixture(companies, adminId, observerId);
        var route = createRouteFixture(companies.first(), network);
        String admin = login("authz-admin");
        String observer = login("authz-user");
        String pipelines = "/v1/network/pipelines";
        String selected = networkScope(network.selected());
        String geometry = pipelines + "/" + route.pipelineIds().getFirst() + "/geometry";
        String emptyGeometry = pipelines + "/" + route.pipelineIds().getLast() + "/geometry";

        assertProblem(get(pipelines + selected, null), 401, "AUTHENTICATION_REQUIRED");
        assertProblem(get(geometry + selected, null), 401, "AUTHENTICATION_REQUIRED");
        assertGeometryDenied(get(pipelines + selected + "&afterId=invalid", observer));
        assertGeometryDenied(get(geometry + selected, observer));
        assertGeometryDenied(get(pipelines + networkScope(network.foreign()), admin));
        assertGeometryDenied(get(geometry + networkScope(network.foreign()), admin));
        assertGeometryDenied(get(geometry, admin));
        for (String hidden : List.of("invalid", "9223372036854775808", Long.toString(Long.MAX_VALUE),
                Long.toString(route.sibling()), Long.toString(route.foreignOwned()),
                Long.toString(route.retired()), Long.toString(route.decommissioned()))) {
            assertGeometryDenied(get(pipelines + "/" + hidden + "/geometry" + selected, admin));
        }
        assertProblem(get(pipelines + selected + "&afterId=0", admin), 400, "INVALID_REQUEST");

        var first = get(pipelines + selected, admin);
        assertThat(first.statusCode()).isEqualTo(200);
        assertThat(first.headers().firstValue("Cache-Control")).contains("no-store");
        assertNetworkRevision(first, network);
        assertThat(JsonPath.<List<String>>read(first.body(), "$.items[*].pipelineId"))
                .containsExactlyElementsOf(route.pipelineIds().subList(0, 50).stream().map(String::valueOf).toList());
        assertThat(JsonPath.<Map<String, Object>>read(first.body(), "$.items[0]"))
                .containsOnlyKeys("pipelineId", "code", "label")
                .containsEntry("pipelineId", route.pipelineIds().getFirst().toString())
                .containsEntry("code", "R0721_PIPE_0").containsEntry("label", "Route R0721_PIPE_0");
        String cursor = JsonPath.read(first.body(), "$.nextAfterId");
        assertThat(cursor).isEqualTo(route.pipelineIds().get(49).toString());
        var last = get(pipelines + selected + "&afterId=" + cursor, admin);
        assertThat(last.statusCode()).isEqualTo(200);
        assertThat(JsonPath.<List<String>>read(last.body(), "$.items[*].pipelineId"))
                .containsExactly(route.pipelineIds().getLast().toString());
        assertThat(JsonPath.<Object>read(last.body(), "$.nextAfterId")).isNull();
        var emptyScope = get(pipelines + networkScope(network.empty()), admin);
        assertThat(emptyScope.statusCode()).isEqualTo(200);
        assertThat(JsonPath.<List<Object>>read(emptyScope.body(), "$.items")).isEmpty();

        var response = get(geometry + selected, admin);
        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.headers().firstValue("Cache-Control")).contains("no-store");
        assertNetworkRevision(response, network);
        Map<String, Object> body = JsonPath.read(response.body(), "$");
        assertThat(body).containsOnlyKeys("scopeId", "asOfDate", "latestPublishedRevision", "source", "pipeline",
                "horizontalReference", "elevationReference", "segments")
                .containsEntry("scopeId", "pipeline-system:" + network.selected())
                .containsEntry("source", "CURRENT_RECORDS")
                .containsEntry("horizontalReference", null).containsEntry("elevationReference", null);
        assertThat(JsonPath.<Map<String, Object>>read(response.body(), "$.pipeline"))
                .isEqualTo(JsonPath.<Map<String, Object>>read(first.body(), "$.items[0]"));
        assertThat(JsonPath.<List<String>>read(response.body(), "$.segments[*].segmentId"))
                .containsExactly(Long.toString(route.firstSegment()), Long.toString(route.secondSegment()),
                        Long.toString(route.thirdSegment()));
        assertThat(JsonPath.<List<String>>read(response.body(), "$.segments[*].code"))
                .containsExactly("R0721_FIRST", "R0721_SECOND", "R0721_THIRD");
        assertDecimal(response.body(), "$.segments[0].startChainageKm", "0");
        assertDecimal(response.body(), "$.segments[0].endChainageKm", "2");
        assertThat(JsonPath.<List<Integer>>read(response.body(), "$.segments[0].points[*].sequence"))
                .containsExactly(1, 2, 3);
        assertDecimal(response.body(), "$.segments[0].points[0].latitudeDeg", "35.1250001");
        assertDecimal(response.body(), "$.segments[0].points[0].longitudeDeg", "-1.3750001");
        assertDecimal(response.body(), "$.segments[0].points[0].chainageKm", "0.875125");
        assertDecimal(response.body(), "$.segments[0].points[0].elevationM", "-12.625125");
        assertThat(JsonPath.<Object>read(response.body(), "$.segments[0].points[1].chainageKm")).isNull();
        assertDecimal(response.body(), "$.segments[0].points[1].elevationM", "5.125");
        assertDecimal(response.body(), "$.segments[0].points[2].chainageKm", "0.125");
        assertThat(JsonPath.<Object>read(response.body(), "$.segments[0].points[2].elevationM")).isNull();
        assertThat(JsonPath.<List<Object>>read(response.body(), "$.segments[1].points")).isEmpty();
        assertThat(JsonPath.<List<Integer>>read(response.body(), "$.segments[2].points[*].sequence"))
                .containsExactly(1);
        var emptyRoute = get(emptyGeometry + selected, admin);
        assertThat(emptyRoute.statusCode()).isEqualTo(200);
        assertThat(JsonPath.<List<Object>>read(emptyRoute.body(), "$.segments")).isEmpty();

        new TransactionTemplate(transactions).executeWithoutResult(tx -> {
            var pipeline = entityManager.find(Pipeline.class, route.pipelineIds().getLast());
            for (int index = 0; index < 501; index++) {
                routeSegment("R0721_LIMIT_" + index, pipeline, 0, 1, null, null);
            }
        });
        var tooLarge = get(emptyGeometry + selected, admin);
        assertProblem(tooLarge, 503, "IDENTITY_UNAVAILABLE");
        assertThat(tooLarge.headers().firstValue("Cache-Control")).contains("no-store");
        assertThat(tooLarge.body()).doesNotContain("pipelineId", "segments", "points", "R0721_LIMIT");

        jdbc.update("UPDATE T_10_01_15 SET F_03=?, F_11=? WHERE F_00=?",
                Timestamp.from(Instant.now().minusMillis(100)), adminId, network.networkGrant());
        assertGeometryDenied(get(pipelines + selected, admin));
        assertGeometryDenied(get(geometry + selected, admin));
    }

    private static void assertGeometryDenied(HttpResponse<String> response) {
        assertNetworkDenied(response);
        assertThat(response.body()).doesNotContain("pipelineId", "segments", "points", "R0721_");
    }

    private static void assertDecimal(String json, String path, String expected) {
        Number value = JsonPath.read(json, path);
        assertThat(new BigDecimal(value.toString())).isEqualByComparingTo(expected);
    }

    private RouteFixture createRouteFixture(long owner, NetworkFixture network) {
        return new TransactionTemplate(transactions).execute(tx -> {
            LocalDate closed = LocalDate.now(ZoneOffset.UTC).minusDays(1);
            var selected = entityManager.getReference(PipelineSystem.class, network.selected());
            var sibling = entityManager.createQuery("select s from PipelineSystem s where s.code = :code",
                    PipelineSystem.class).setParameter("code", "R06_SIBLING").getSingleResult();
            var foreignOwned = entityManager.createQuery("select p from Pipeline p where p.code = :code",
                    Pipeline.class).setParameter("code", "R06_FOREIGN_PIPE").getSingleResult();
            var ids = new ArrayList<Long>();
            var pipeline = routePipeline("R0721_PIPE_0", selected, owner, foreignOwned, null, null);
            ids.add(pipeline.getId());
            var third = routeSegment("R0721_THIRD", pipeline, 5, 7, null, null);
            var first = routeSegment("R0721_FIRST", pipeline, 0, 2, null, null);
            var second = routeSegment("R0721_SECOND", pipeline, 2, 4, null, null);
            routeSegment("R0721_RETIRED_SEG", pipeline, 1, 2, null, closed);
            routeSegment("R0721_DECOM_SEG", pipeline, 4, 5, closed, null);
            entityManager.persist(new Coordinate(3, new BigDecimal("35.25"), new BigDecimal("-1.5"),
                    null, new BigDecimal("0.125"), first));
            entityManager.persist(new Coordinate(1, new BigDecimal("35.1250001"), new BigDecimal("-1.3750001"),
                    new BigDecimal("-12.625125"), new BigDecimal("0.875125"), first));
            entityManager.persist(new Coordinate(2, new BigDecimal("35.5"), new BigDecimal("-1.25"),
                    new BigDecimal("5.125"), null, first));
            entityManager.persist(new Coordinate(1, new BigDecimal("36.125"), new BigDecimal("-1.0"),
                    new BigDecimal("73.25"), new BigDecimal("5.5"), third));
            var retired = routePipeline("R0721_RETIRED", selected, owner, foreignOwned, null, closed);
            var decommissioned = routePipeline("R0721_DECOM", selected, owner, foreignOwned, closed, null);
            var siblingPipeline = routePipeline("R0721_SIBLING", sibling, owner, foreignOwned, null, null);
            for (int index = 1; index <= 50; index++) {
                ids.add(routePipeline("R0721_PIPE_" + index, selected, owner, foreignOwned, null, null).getId());
            }
            return new RouteFixture(List.copyOf(ids), siblingPipeline.getId(), foreignOwned.getId(), retired.getId(),
                    decommissioned.getId(), first.getId(), second.getId(), third.getId());
        });
    }

    private Pipeline routePipeline(String code, PipelineSystem system, long owner, Pipeline reference,
            LocalDate decommissioned, LocalDate retired) {
        return routePipeline(code, system, owner, reference, decommissioned, retired, BigDecimal.TEN);
    }

    private Pipeline routePipeline(String code, PipelineSystem system, long owner, Pipeline reference,
            LocalDate decommissioned, LocalDate retired, BigDecimal lengthKm) {
        var pipeline = new Pipeline(code, "Route " + code, "DN500", null, lengthKm, null, null, null,
                null, null, null, null, null, null, decommissioned, retired, null, owner, null, null, system,
                reference.getPipelineType(), reference.getOperationalStatus());
        entityManager.persist(pipeline);
        return pipeline;
    }

    private PipelineSegment routeSegment(String code, Pipeline pipeline, int start, int end, LocalDate decommissioned,
            LocalDate retired) {
        var segment = new PipelineSegment(code, code, BigDecimal.valueOf(500), BigDecimal.TEN,
                BigDecimal.valueOf(end - start), null, BigDecimal.valueOf(start), BigDecimal.valueOf(end),
                null, null, decommissioned, retired, null, null, null, null, null, null, null,
                pipeline, pipeline.getOperationalStatus());
        entityManager.persist(segment);
        return segment;
    }

    private record RouteFixture(List<Long> pipelineIds, long sibling, long foreignOwned, long retired,
            long decommissioned, long firstSegment, long secondSegment, long thirdSegment) {}

    private static String networkScope(long system) {
        return "?scopeId=pipeline-system%3A" + system;
    }

    private static void assertNetworkDenied(HttpResponse<String> response) {
        assertProblem(response, 403, "ACCESS_DENIED");
        assertThat(detail(response)).isEqualTo("Access denied");
        assertThat(response.headers().firstValue("Cache-Control")).contains("no-store");
        assertThat(response.body()).doesNotContain("scopeId", "latestPublishedRevision", "assetId", "connections");
    }

    private static void assertNetworkRevision(HttpResponse<String> response, NetworkFixture fixture) {
        Map<String, Object> revision = JsonPath.read(response.body(), "$.latestPublishedRevision");
        assertThat(revision).containsOnlyKeys("revisionId", "revisionNumber", "publishedAt")
                .containsEntry("revisionId", Long.toString(fixture.revision()))
                .containsEntry("revisionNumber", 2);
        assertThat(Instant.parse((String) revision.get("publishedAt"))).isEqualTo(fixture.publishedAt());
    }

    private NetworkFixture createNetworkFixture(Companies companies, long adminId, long observerId) {
        return createNetworkFixture(companies, adminId, observerId, false);
    }

    private NetworkFixture createNetworkFixture(Companies companies, long adminId, long observerId, boolean registeredCapabilities) {
        return new TransactionTemplate(transactions).execute(tx -> {
            var admin = entityManager.find(User.class, adminId);
            var observer = entityManager.find(User.class, observerId);
            Permission scopePermission;
            Permission networkPermission;
            if (registeredCapabilities) {
                scopePermission = permission(OperatingScopeQueryService.READ);
                networkPermission = permission(CapabilityManifest.NETWORK_READ);
            } else {
                var read = entityManager.createQuery("select a from Action a where a.code='read'", Action.class)
                        .getSingleResult();
                var scopeResource = new ResourceType("operating-scope", "Operating scope");
                var networkResource = new ResourceType("network", "Network");
                entityManager.persist(scopeResource);
                entityManager.persist(networkResource);
                scopePermission = new Permission(OperatingScopeQueryService.READ, "Operating scope / Read",
                        read, scopeResource);
                networkPermission = new Permission(CapabilityManifest.NETWORK_READ, "Network / Read",
                        read, networkResource);
                entityManager.persist(scopePermission);
                entityManager.persist(networkPermission);
            }
            var scope = AuthorizationScope.global(companies.first());
            var now = Instant.now().truncatedTo(java.time.temporal.ChronoUnit.SECONDS);
            var scopeRole = role("R06_SCOPE", scopePermission);
            grant(admin, scopeRole, scope, now.minusSeconds(10), null, admin);
            grant(observer, scopeRole, scope, now.minusSeconds(10), null, admin);
            var networkGrant = grant(admin, role("R06_NETWORK", networkPermission), scope,
                    now.minusSeconds(10), null, admin);

            var systemType = new PipelineSystemType("R06_SYSTEMS", null, null, "Systems", true);
            var pipelineType = new PipelineType("R06_PIPELINES", null, null, "Pipelines", true);
            var status = new OperationalStatus("R06_OPERATIONAL", null, null, "Operational", true);
            var assetStatus = new AssetStatus("R06_CURRENT", null, null, "Current", true);
            var stationType = new FacilityType("STATION", null, null, "Station", true);
            var terminalType = new FacilityType("TERMINAL", null, null, "Terminal", true);
            var linkType = new ConnectionType("R06_LINK", null, null, "Connection", true);
            var direction = new FlowDirection("R06_FLOW", null, null, "Recorded direction", true);
            for (Object row : List.of(systemType, pipelineType, status, assetStatus, stationType, terminalType,
                    linkType, direction)) {
                entityManager.persist(row);
            }

            var selected = new PipelineSystem("R06_SELECTED", null, null, "Selected", null, null, null,
                    companies.first(), systemType, status);
            var empty = new PipelineSystem("R06_EMPTY", null, null, "Empty", null, null, null,
                    companies.first(), systemType, status);
            var sibling = new PipelineSystem("R06_SIBLING", null, null, "Sibling", null, null, null,
                    companies.first(), systemType, status);
            var foreign = new PipelineSystem("R06_FOREIGN", null, null, "Foreign", null, null, null,
                    companies.second(), systemType, status);
            for (var system : List.of(selected, empty, sibling, foreign)) {
                entityManager.persist(system);
            }

            long stationLocation = networkLocation("Station location", 35.125, -1.375);
            long terminalLocation = networkLocation("Terminal location", 35.25, -1.5);
            long invalidLocation = networkLocation("Invalid fixture location", 35, -1);
            entityManager.createNativeQuery("UPDATE T_10_03_07 SET F_04 = 91 WHERE F_00 = :id")
                    .setParameter("id", invalidLocation).executeUpdate();
            var station = networkFacility("R06_STATION", stationType, assetStatus, companies.first(), stationLocation);
            var terminal = networkFacility("R06_MAP_TERMINAL", terminalType, assetStatus, companies.first(),
                    terminalLocation);
            var unlocated = networkFacility("R06_MAP_UNLOCATED", stationType, assetStatus, companies.first(), null);
            var dangling = networkFacility("R06_MAP_DANGLING", stationType, assetStatus, companies.first(),
                    Long.MAX_VALUE);
            var invalid = networkFacility("R06_MAP_INVALID", stationType, assetStatus, companies.first(),
                    invalidLocation);
            for (var facility : List.of(terminal, unlocated, dangling, invalid)) {
                entityManager.persist(new PipelineSystemFacility(facility.getId(), selected));
            }
            var foreignStation = networkFacility("R06_FOREIGN_STATION", stationType, assetStatus,
                    companies.second(), stationLocation);
            var siblingStation = inventoryFacility("R06_SIBLING_STATION", stationType, assetStatus, companies.first(),
                    null, null);
            var retiredStation = inventoryFacility("R06_RETIRED_STATION", stationType, assetStatus, companies.first(),
                    null, LocalDate.now(ZoneOffset.UTC));
            entityManager.persist(new PipelineSystemFacility(foreignStation.getId(), selected));
            entityManager.persist(new PipelineSystemFacility(retiredStation.getId(), selected));
            entityManager.persist(new PipelineSystemFacility(siblingStation.getId(), sibling));
            var pageIds = new java.util.ArrayList<Long>();
            for (int index = 0; index < 51; index++) {
                long location = networkLocation("Page location " + index, 20 + index, 2);
                var facility = networkFacility("R06_PAGE_" + index, stationType, assetStatus, companies.first(),
                        location);
                entityManager.persist(new PipelineSystemFacility(facility.getId(), selected));
                pageIds.add(facility.getId());
            }

            var first = new TopologyNode("R06_FROM", "Station node", station.getId());
            var second = new TopologyNode("R06_TO", "Open endpoint", null);
            var hidden = new TopologyNode("R06_FOREIGN_NODE", "Restricted", foreignStation.getId());
            for (var node : List.of(first, second, hidden)) {
                entityManager.persist(node);
            }
            entityManager.persist(new TopologyConnection("R06_FORWARD", selected, first, second, null,
                    linkType, direction));
            entityManager.persist(new TopologyConnection("R06_RETURN", selected, second, first, null,
                    linkType, direction));
            entityManager.persist(new TopologyConnection("R06_FOREIGN_EDGE", selected, first, hidden,
                    null, linkType, direction));

            var ownedElsewhere = new Pipeline("R06_FOREIGN_PIPE", "Foreign pipeline", "DN500", null,
                    BigDecimal.TEN, null, null, null, null, null, null, null, null, null, null, null, null,
                    companies.second(), null, null, selected, pipelineType, status);
            entityManager.persist(ownedElsewhere);
            var segment = new PipelineSegment("R06_SEGMENT", "Foreign segment", BigDecimal.valueOf(500),
                    BigDecimal.TEN, BigDecimal.ONE, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ONE,
                    null, null, null, null, null, null, null, null, null, null, null, ownedElsewhere, status);
            entityManager.persist(segment);
            entityManager.persist(new TopologyConnection("R06_SEGMENT_EDGE", selected, first, second,
                    segment, linkType, direction));

            var snapshot = new File("r06-synthetic", "topology.txt", "text/plain", 64, now.minusSeconds(500));
            entityManager.persist(snapshot);
            String hash = "a".repeat(64);
            var publishedAt = now.minusSeconds(200);
            var latest = new TopologyRevision(2, hash, publishedAt, snapshot.getId(), 1L, adminId, selected);
            entityManager.persist(new TopologyRevision(1, hash, now.minusSeconds(300), snapshot.getId(), 1L, adminId,
                    selected));
            entityManager.persist(latest);
            entityManager.persist(new TopologyRevision(3, hash, null, snapshot.getId(), null, null, selected));
            entityManager.persist(new TopologyRevision(4, hash, now.plusSeconds(600), snapshot.getId(), 1L, adminId,
                    selected));
            entityManager.persist(new TopologyRevision(1, hash, now.minusSeconds(100), snapshot.getId(), 1L, adminId,
                    sibling));
            return new NetworkFixture(selected.getId(), empty.getId(), foreign.getId(), first.getId(), second.getId(),
                    station.getId(), foreignStation.getId(), siblingStation.getId(), retiredStation.getId(),
                    latest.getId(), publishedAt, linkType.getId(), direction.getId(), networkGrant.getId(),
                    List.copyOf(pageIds));
        });
    }

    private long networkLocation(String name, double latitude, double longitude) {
        var location = new Location(null, null, name, latitude, longitude, null, null);
        entityManager.persist(location);
        return location.getId();
    }

    private Facility networkFacility(String code, FacilityType type, AssetStatus status, long owner, Long locationId) {
        var facility = new Facility(code, code, null, null, null, null, null, locationId, owner,
                null, null, type, status, null);
        entityManager.persist(facility);
        return facility;
    }

    private record NetworkFixture(long selected, long empty, long foreign, long from, long to, long station,
            long foreignFacility, long siblingFacility, long retiredFacility, long revision, Instant publishedAt,
            long connectionType, long flowDirection, long networkGrant, List<Long> pageIds) {}

    private static void assertProductCountTotals(HttpResponse<String> response, long systems, long pipelines) {
        var buckets = JsonPath.<List<Map<String, Object>>>read(response.body(), "$.productCounts");
        assertThat(buckets.stream().mapToLong(row -> ((Number) row.get("pipelineSystems")).longValue()).sum()).isEqualTo(systems);
        assertThat(buckets.stream().mapToLong(row -> ((Number) row.get("pipelines")).longValue()).sum()).isEqualTo(pipelines);
        assertThat(buckets.stream().map(row -> row.get("productId")).toList()).doesNotHaveDuplicates();
    }

    private static String assertInventoryDenied(HttpResponse<String> response) {
        assertProblem(response, 403, "ACCESS_DENIED");
        assertThat(response.headers().firstValue("Cache-Control")).contains("no-store");
        assertThat(response.body()).doesNotContain("scopeId", "pipelineSystems", "inletTerminals");
        return detail(response);
    }

    private static void assertInventory(HttpResponse<String> response, long system, int pipelines, int pumping,
            int compression, int inlets, int outlets) {
        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.headers().firstValue("Cache-Control")).contains("no-store");
        Map<String, Object> inventory = JsonPath.read(response.body(), "$");
        assertThat(inventory).containsOnlyKeys("scopeId", "asOfDate", "pipelineSystems", "pipelines", "stations",
                "pumpingStations", "compressionStations", "inletTerminals", "outletTerminals", "productCounts")
                .containsEntry("scopeId", "pipeline-system:" + system)
                .containsEntry("pipelineSystems", 1)
                .containsEntry("pipelines", pipelines)
                .containsEntry("stations", pumping + compression)
                .containsEntry("pumpingStations", pumping).containsEntry("compressionStations", compression)
                .containsEntry("inletTerminals", inlets)
                .containsEntry("outletTerminals", outlets);
        assertProductCountTotals(response, 1, pipelines);
        LocalDate today = LocalDate.now(ZoneOffset.UTC);
        assertThat(LocalDate.parse((String) inventory.get("asOfDate"))).isIn(today.minusDays(1), today);
    }

    private InventoryFixture createInventoryFixture(Companies companies, long adminId, long observerId) {
        return new TransactionTemplate(transactions).execute(tx -> {
            var admin = entityManager.find(User.class, adminId);
            var observer = entityManager.find(User.class, observerId);
            var action = entityManager.createQuery("select a from Action a where a.code='read'", Action.class)
                    .getSingleResult();
            var scopeResource = new ResourceType("operating-scope", "Operating scope");
            var inventoryResource = new ResourceType("overview-inventory", "Overview inventory");
            entityManager.persist(scopeResource);
            entityManager.persist(inventoryResource);
            var scopePermission = new Permission(OperatingScopeQueryService.READ, "Operating scope / Read",
                    action, scopeResource);
            var inventoryPermission = new Permission(CapabilityManifest.OVERVIEW_INVENTORY_READ,
                    "Overview inventory / Read", action, inventoryResource);
            entityManager.persist(scopePermission);
            entityManager.persist(inventoryPermission);
            var scopeRole = role("R05_SCOPE", scopePermission);
            var inventoryRole = role("R05_INVENTORY", inventoryPermission);
            var scope = AuthorizationScope.global(companies.first());
            Instant now = Instant.now().minusSeconds(5);
            grant(admin, scopeRole, scope, now, null, admin);
            grant(observer, scopeRole, scope, now, null, admin);
            var inventoryGrant = grant(admin, inventoryRole, scope, now, null, admin);

            LocalDate today = LocalDate.now(ZoneOffset.UTC);
            var root = entityManager.find(OrganizationUnit.class, companies.first());
            var divisionType = entityManager.find(OrganizationUnit.class, companies.division()).getOrganizationUnitType();
            var division = new OrganizationUnit("R05_DIVISION", null, null, "Synthetic inventory division", divisionType,
                    root, today.minusDays(1), null, root.getOrganizationUnitStatus());
            entityManager.persist(division);
            var systemType = new PipelineSystemType("R05_SYSTEMS", null, null, "Synthetic systems", true);
            var pipelineType = new PipelineType("R05_PIPELINES", null, null, "Synthetic pipelines", true);
            var operationalStatus = new OperationalStatus("R05_OPERATIONAL", null, null, "Synthetic status", true);
            var assetStatus = new AssetStatus("R05_CURRENT", null, null, "Synthetic status", true);
            var stationType = new FacilityType("CS", null, null, "Station", true);
            var terminalType = new FacilityType("R05_DT", null, null, "Terminal", true);
            var category = new FacilityCategory("TRANSPORT", null, null, "Transport");
            entityManager.persist(category);
            stationType.classify(category, true, false, "compressor");
            terminalType.classify(category, false, true, null);
            var inactive = new FacilityType("R05_INACTIVE", null, null, "Inactive station", true);
            inactive.classify(category, true, true, null);
            inactive.retire();
            var unclassified = new FacilityType("STATION", null, null, "Literal station", true);
            entityManager.persist(inactive);
            entityManager.persist(unclassified);
            for (Object reference : List.of(systemType, pipelineType, operationalStatus, assetStatus, stationType,
                    terminalType)) {
                entityManager.persist(reference);
            }

            var selected = new PipelineSystem("R05_SELECTED", null, null, "Selected", null, null, null,
                    companies.first(), systemType, operationalStatus);
            var empty = new PipelineSystem("R05_EMPTY", null, null, "Empty", null, null, null,
                    companies.first(), systemType, operationalStatus);
            var other = new PipelineSystem("R05_OTHER", null, null, "Other", null, null, null,
                    companies.first(), systemType, operationalStatus);
            var foreign = new PipelineSystem("R05_FOREIGN", null, null, "Foreign", null, null, null,
                    companies.second(), systemType, operationalStatus);
            var retired = new PipelineSystem("R05_RETIRED", null, null, "Retired", null, today, null,
                    companies.first(), systemType, operationalStatus);
            for (var system : List.of(selected, empty, other, foreign, retired)) {
                entityManager.persist(system);
            }

            var station = inventoryFacility("R05_STATION", stationType, assetStatus, division.getId(), null, null);
            var terminalA = inventoryFacility("R05_A", terminalType, assetStatus, companies.first(), null, null);
            var terminalB = inventoryFacility("R05_B", terminalType, assetStatus, companies.first(), null, null);
            var linkOnly = inventoryFacility("R05_LINK_ONLY", terminalType, assetStatus, companies.first(), null, null);
            var foreignStation = inventoryFacility("R05_FOREIGN_STATION", stationType, assetStatus,
                    companies.second(), null, null);
            var retiredStation = inventoryFacility("R05_RETIRED_STATION", stationType, assetStatus,
                    companies.first(), null, today);
            var decommissioned = inventoryFacility("R05_DECOMMISSIONED", stationType, assetStatus,
                    companies.first(), today, null);
            var otherStation = inventoryFacility("R05_OTHER_STATION", stationType, assetStatus,
                    companies.first(), null, null);
            for (var facility : List.of(station, terminalA, terminalB, linkOnly, foreignStation, retiredStation,
                    decommissioned)) {
                entityManager.persist(new PipelineSystemFacility(facility.getId(), selected));
            }
            for (var type : List.of(inactive, unclassified)) {
                var decoy = inventoryFacility("R05_DECOY_" + type.getCode(), type, assetStatus, companies.first(), null, null);
                entityManager.persist(new PipelineSystemFacility(decoy.getId(), selected));
            }
            entityManager.persist(new PipelineSystemFacility(station.getId(), other));
            entityManager.persist(new PipelineSystemFacility(otherStation.getId(), other));

            inventoryPipeline("R05_AB", selected, pipelineType, operationalStatus, division.getId(),
                    terminalA, terminalB, null, null);
            inventoryPipeline("R05_AS", selected, pipelineType, operationalStatus, companies.first(),
                    terminalA, station, null, null);
            inventoryPipeline("R05_BA", selected, pipelineType, operationalStatus, companies.first(),
                    terminalB, terminalA, null, null);
            inventoryPipeline("R05_OTHER_AS", other, pipelineType, operationalStatus, companies.first(),
                    terminalA, otherStation, null, null);
            inventoryPipeline("R05_FOREIGN_PIPE", selected, pipelineType, operationalStatus, companies.second(),
                    linkOnly, terminalB, null, null);
            inventoryPipeline("R05_RETIRED_PIPE", selected, pipelineType, operationalStatus, companies.first(),
                    linkOnly, terminalB, null, today);
            inventoryPipeline("R05_DECOM_PIPE", selected, pipelineType, operationalStatus, companies.first(),
                    terminalB, linkOnly, today, null);

            return new InventoryFixture(selected.getId(), empty.getId(), foreign.getId(), retired.getId(),
                    inventoryGrant.getId());
        });
    }

    private Facility inventoryFacility(String code, FacilityType type, AssetStatus status, long owner,
            LocalDate decommissioning, LocalDate retirement) {
        var facility = new Facility(code, code, null, null, null, decommissioning, retirement, null, owner,
                null, null, type, status, null);
        entityManager.persist(facility);
        return facility;
    }

    private Pipeline inventoryPipeline(String code, PipelineSystem system, PipelineType type, OperationalStatus status,
            long owner, Facility departure, Facility arrival, LocalDate decommissioning, LocalDate retirement) {
        var pipeline = new Pipeline(code, code, "DN500", null, BigDecimal.TEN, null, null, null, null,
                null, null, null, null, null, decommissioning, retirement, null, owner, departure.getId(),
                arrival.getId(), system, type, status);
        entityManager.persist(pipeline);
        return pipeline;
    }

    private record InventoryFixture(long selected, long empty, long foreign, long retired, long inventoryGrant) {}

    private static void assertOperatingItems(HttpResponse<String> response, List<Long> expected) {
        assertThat(response.statusCode()).isEqualTo(200);
        List<Map<String, Object>> items = JsonPath.read(response.body(), "$.items");
        assertThat(items).allSatisfy(item -> assertThat(item).containsOnlyKeys("scopeId", "label"));
        assertThat(items.stream().map(item -> item.get("scopeId")).toList())
                .containsExactlyElementsOf(expected.stream().map(id -> (Object) ("pipeline-system:" + id)).toList());
    }

    private OperatingScopeFixture createOperatingScopeFixture(Companies c, long alphaId, long betaId) {
        return new TransactionTemplate(transactions).execute(tx -> {
            Instant now = Instant.now().minusSeconds(5);
            LocalDate today = LocalDate.now(ZoneOffset.UTC);
            var alpha = entityManager.find(User.class, alphaId);
            var beta = entityManager.find(User.class, betaId);
            var resource = new ResourceType("operating-scope", "Operating scope");
            entityManager.persist(resource);
            var action = entityManager.createQuery("select a from Action a where a.code='read'", Action.class)
                    .getSingleResult();
            var permission = new Permission(OperatingScopeQueryService.READ, "Operating scope / Read", action, resource);
            entityManager.persist(permission);
            var role = role("R03_PRIMARY", permission);
            var duplicateRole = role("R03_DUPLICATE", permission);
            var firstGrant = grant(alpha, role, AuthorizationScope.global(c.first()), now, null, alpha);
            var duplicateGrant = grant(alpha, duplicateRole, AuthorizationScope.global(c.first()), now, null, alpha);
            for (long ineligible : List.of(c.inactive(), c.expired(), c.retired())) {
                grant(alpha, role, AuthorizationScope.global(ineligible), now, null, alpha);
            }
            grant(alpha, role, AuthorizationScope.global(c.second()), now.minusSeconds(60), now, alpha);
            grant(beta, role, AuthorizationScope.global(c.first()), now.plusSeconds(60), null, alpha);
            grant(beta, role, AuthorizationScope.pipeline(c.first(), 1), now, null, alpha);

            var group = new Group("R03_GROUP", "Synthetic scope group");
            entityManager.persist(group);
            entityManager.persist(new GroupMembership(beta, group, now, now.plusSeconds(3600), alpha));
            var inherited = new GroupRoleGrant(group, role, AuthorizationScope.global(c.second()),
                    "Synthetic group scope", now, now.plusSeconds(3600), alpha);
            entityManager.persist(inherited);

            var root = entityManager.find(OrganizationUnit.class, c.first());
            var division = entityManager.find(OrganizationUnit.class, c.division()).getOrganizationUnitType();
            var child = new OrganizationUnit("R03_DIVISION", null, null, "Synthetic division", division, root,
                    today.minusDays(1), null, root.getOrganizationUnitStatus());
            entityManager.persist(child);
            var nestedCompany = new OrganizationUnit("R03_NESTED", null, null, "Synthetic nested company",
                    root.getOrganizationUnitType(), root, today.minusDays(1), null, root.getOrganizationUnitStatus());
            entityManager.persist(nestedCompany);

            var type = new PipelineSystemType("R03_SCOPES", null, null, "Synthetic systems", true);
            var state = new OperationalStatus("R03_ACTIVE", null, null, "Synthetic active", true);
            entityManager.persist(type);
            entityManager.persist(state);
            List<Long> alphaSystems = new java.util.ArrayList<>();
            for (int index = 0; index < 101; index++) {
                var system = new PipelineSystem("R03_ALPHA_" + index, null, "R03 FR " + index,
                        index == 0 ? null : "Alpha " + index, null, null, null,
                        index == 0 ? child.getId() : c.first(), type, state);
                entityManager.persist(system);
                alphaSystems.add(system.getId());
            }
            var betaSystem = new PipelineSystem("R03_BETA", null, null, "Beta", null, null,
                    null, c.second(), type, state);
            entityManager.persist(betaSystem);
            for (long hiddenOwner : List.of(c.third(), c.inactive(), c.expired(), c.retired(),
                    nestedCompany.getId(), Long.MAX_VALUE)) {
                entityManager.persist(new PipelineSystem("R03_HIDDEN_" + hiddenOwner, null, null, "Hidden",
                        null, null, null, hiddenOwner, type, state));
            }
            entityManager.persist(new PipelineSystem("R03_RETIRED", null, null, "Retired",
                    today.minusDays(1), today, null, c.first(), type, state));
            return new OperatingScopeFixture(List.copyOf(alphaSystems), betaSystem.getId(),
                    firstGrant.getId(), duplicateGrant.getId(), inherited.getId());
        });
    }

    private record OperatingScopeFixture(List<Long> alphaSystems, long betaSystem, long firstGrant,
            long duplicateGrant, long inheritedGrant) {}

    private void exerciseEmployeeAssociation(Companies c, long adminId, long otherId, String admin, String other,
            GrantFixture fixture) throws Exception {
        var f = createEmployeeAssociationFixtures(c, adminId);
        long a = userId("search_0");
        long b = userId("search_1");
        long disabled = userId("managed.user");
        long service = userId("managed-service");
        long bootstrapId = userId("hyflo-bootstrap");
        String first = "?companyId=" + c.first();
        String second = "?companyId=" + c.second();
        String root = "/v1/identity/users/";
        String live = root + f.liveUser() + "/employee";
        String reason = "{\"reason\":\"synthetic unlink\"}";
        String liveAccess = login("employee-live");
        String beforeHash = storedHash(f.liveUser());
        long beforeSessions = jdbc.queryForObject("SELECT COUNT(*) FROM T_10_01_11 WHERE F_04=?", Long.class, f.liveUser());
        long beforeGrants = jdbc.queryForObject("SELECT COUNT(*) FROM T_10_01_15 WHERE F_08=?", Long.class, f.liveUser());

        assertProblem(get(live + first, null), 401, "AUTHENTICATION_REQUIRED");
        assertProblem(post(live + "/link" + first, linkBody(f.descendant()), null), 401, "AUTHENTICATION_REQUIRED");
        assertProblem(get(live + first, other), 403, "ACCESS_DENIED");
        assertProblem(post(live + "/link" + first, linkBody(f.descendant()), other), 403, "ACCESS_DENIED");
        assertProblem(get(live, admin), 400, "INVALID_REQUEST");
        assertProblem(get(live + second, admin), 403, "ACCESS_DENIED");
        assertProblem(post(live + "/link" + first, "{\"employeeId\":0,\"reason\":\"invalid\"}", admin), 400, "INVALID_REQUEST");
        assertProblem(post(live + "/link" + first, "{\"employeeId\":null,\"reason\":\"invalid\"}", admin), 400, "INVALID_REQUEST");
        assertProblem(post(live + "/link" + first, "{\"employeeId\":" + f.descendant() + ",\"reason\":\" \"}", admin), 400, "INVALID_REQUEST");
        assertProblem(post(live + "/unlink" + first, reason, admin), 409, "ACCOUNT_OPERATION_REJECTED");
        assertAssociation(get(live + first, admin), f.liveUser(), null);
        String denial = null;
        for (long target : List.of(adminId, otherId, disabled, service, bootstrapId, Long.MAX_VALUE)) {
            var rejected = post(root + target + "/employee/link" + first, linkBody(f.descendant()), admin);
            assertProblem(rejected, 403, "ACCESS_DENIED");
            if (denial == null) denial = detail(rejected);
            else assertThat(detail(rejected)).isEqualTo(denial);
        }
        for (long employee : f.deniedEmployees()) {
            var rejected = post(live + "/link" + first, linkBody(employee), admin);
            assertProblem(rejected, 403, "ACCESS_DENIED");
            assertThat(detail(rejected)).isEqualTo(denial);
        }
        assertProblem(post(live + "/link" + first, linkBody(Long.MAX_VALUE), admin), 403, "ACCESS_DENIED");
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM T_10_01_19", Long.class)).isZero();

        long write = jdbc.queryForObject("SELECT F_00 FROM T_10_01_09 WHERE F_01='user-employee.associate'", Long.class);
        long read = jdbc.queryForObject("SELECT F_00 FROM T_10_01_09 WHERE F_01='user-employee.read'", Long.class);
        jdbc.update("DELETE FROM T_10_01_14 WHERE F_01=? AND F_02=?", fixture.adminRole(), write);
        try {
            assertAssociation(get(live + first, admin), f.liveUser(), null);
            assertProblem(post(live + "/link" + first, linkBody(f.descendant()), admin), 403, "ACCESS_DENIED");
        } finally {
            jdbc.update("INSERT INTO T_10_01_14(F_01,F_02) VALUES (?,?)", fixture.adminRole(), write);
        }

        jdbc.execute("CREATE TRIGGER hyflo_test_employee_event_failure BEFORE INSERT ON T_10_01_19 "
                + "FOR EACH ROW SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'synthetic association evidence failure'");
        try {
            assertProblem(post(live + "/link" + first, linkBody(f.descendant()), admin), 503, "IDENTITY_UNAVAILABLE");
            assertAssociation(get(live + first, admin), f.liveUser(), null);
            assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM T_10_01_19", Long.class)).isZero();
        } finally {
            jdbc.execute("DROP TRIGGER hyflo_test_employee_event_failure");
        }

        jdbc.update("DELETE FROM T_10_01_14 WHERE F_01=? AND F_02=?", fixture.adminRole(), read);
        try {
            assertProblem(get(live + first, admin), 403, "ACCESS_DENIED");
            var linked = post(live + "/link" + first, linkBody(f.descendant()), admin);
            assertThat(linked.statusCode()).isEqualTo(204);
            assertThat(linked.body()).isEmpty();
            assertThat(linked.headers().firstValue("Cache-Control").orElse("")).contains("no-store");
        } finally {
            jdbc.update("INSERT INTO T_10_01_14(F_01,F_02) VALUES (?,?)", fixture.adminRole(), read);
        }
        assertAssociation(get(live + first, admin), f.liveUser(), f.descendant());
        assertProblem(post(live + "/link" + first, linkBody(f.direct()), admin), 409, "ACCOUNT_OPERATION_REJECTED");
        assertProblem(post(root + a + "/employee/link" + first, linkBody(f.descendant()), admin), 409, "ACCOUNT_OPERATION_REJECTED");

        // Database constraints independently reject dangling and duplicated scalar references.
        assertThatThrownBy(() -> jdbc.update("UPDATE T_10_01_08 SET F_03=? WHERE F_00=?", Long.MAX_VALUE, a))
                .isInstanceOf(org.springframework.dao.DataIntegrityViolationException.class);
        assertThatThrownBy(() -> jdbc.update("UPDATE T_10_01_08 SET F_03=? WHERE F_00=?", f.descendant(), a))
                .isInstanceOf(org.springframework.dao.DataIntegrityViolationException.class);
        assertAssociation(get(root + a + "/employee" + first, admin), a, null);
        assertAssociation(get(root + b + "/employee" + first, admin), b, null);

        // Transfer through the existing Organization service; Identity must not follow the assignment.
        new TransactionTemplate(transactions).executeWithoutResult(tx -> {
            var assignment = entityManager.createQuery(
                    "select a from EmployeeAssignment a where a.employee.id=:id", EmployeeAssignment.class)
                    .setParameter("id", f.descendant()).getSingleResult();
            var ended = entityManager.createQuery("select s from AssignmentStatus s where s.code='ENDED'", AssignmentStatus.class)
                    .getSingleResult();
            employeeAssignments.transfer(f.descendant(), entityManager.find(OrganizationUnit.class, c.second()),
                    assignment.getPosition(), LocalDate.now(ZoneOffset.UTC), assignment.getAssignmentType(),
                    assignment.getAssignmentStatus(), ended);
        });
        assertAssociation(get(live + first, admin), f.liveUser(), f.descendant());
        assertThat(jdbc.queryForObject("SELECT F_05 FROM T_10_01_08 WHERE F_00=?", Long.class, f.liveUser())).isEqualTo(c.first());
        assertThat(post(live + "/unlink" + first, reason, admin).statusCode()).isEqualTo(204);
        assertAssociation(get(live + first, admin), f.liveUser(), null);
        assertProblem(post(live + "/link" + first, linkBody(f.descendant()), admin), 403, "ACCESS_DENIED");
        assertThat(jdbc.queryForList("SELECT F_01 FROM T_10_01_19 WHERE F_08=? ORDER BY F_00", String.class, f.liveUser()))
                .containsExactly("LINKED", "UNLINKED");
        assertThat(jdbc.queryForList("SELECT F_06 FROM T_10_01_19 WHERE F_08=? ORDER BY F_00", Long.class, f.liveUser()))
                .containsExactly(null, f.descendant());
        assertThat(jdbc.queryForList("SELECT F_07 FROM T_10_01_19 WHERE F_08=? ORDER BY F_00", Long.class, f.liveUser()))
                .containsExactly(f.descendant(), null);
        assertThat(jdbc.queryForObject("""
                SELECT COUNT(*) FROM T_10_01_19 WHERE F_08=? AND F_09=? AND F_05=?
                    AND F_02 IS NOT NULL AND F_03 IS NOT NULL AND F_04 IN ('synthetic link','synthetic unlink')
                """, Long.class, f.liveUser(), adminId, c.first())).isEqualTo(2L);
        assertThat(storedHash(f.liveUser())).isEqualTo(beforeHash);
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM T_10_01_11 WHERE F_04=? AND F_03 IS NULL", Long.class, f.liveUser()))
                .isEqualTo(beforeSessions);
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM T_10_01_15 WHERE F_08=?", Long.class, f.liveUser()))
                .isEqualTo(beforeGrants);
        assertThat(get("/v1/me", liveAccess).statusCode()).isEqualTo(200);
        assertCodes(get(permissions(c.first()), liveAccess), c.first(), List.of("user.read"));
        assertThat((String) JsonPath.read(get(root + f.liveUser() + first, admin).body(), "$.userStatusCode")).isEqualTo("ACTIVE");

        String pa = root + a + "/employee";
        String pb = root + b + "/employee";
        var x = client.sendAsync(postRequest(pa + "/link" + first, linkBody(f.direct()), admin), HttpResponse.BodyHandlers.ofString());
        var y = client.sendAsync(postRequest(pb + "/link" + first, linkBody(f.direct()), admin), HttpResponse.BodyHandlers.ofString());
        var results = List.of(x.get(30, java.util.concurrent.TimeUnit.SECONDS), y.get(30, java.util.concurrent.TimeUnit.SECONDS));
        assertThat(results.stream().map(HttpResponse::statusCode).toList()).containsExactlyInAnyOrder(204, 409);
        long winner = results.getFirst().statusCode() == 204 ? a : b;
        long loser = winner == a ? b : a;
        assertAssociation(get(root + winner + "/employee" + first, admin), winner, f.direct());
        assertAssociation(get(root + loser + "/employee" + first, admin), loser, null);
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM T_10_01_19 WHERE F_07=?", Long.class, f.direct())).isEqualTo(1L);
        // A disabled linked account retains its reference until an explicit authorized unlink.
        assertThat(post(root + winner + "/disable" + first, reason, admin).statusCode()).isEqualTo(200);
        assertProblem(post(root + loser + "/employee/link" + first, linkBody(f.direct()), admin), 409, "ACCOUNT_OPERATION_REJECTED");
        assertThat(post(root + winner + "/employee/unlink" + first, reason, admin).statusCode()).isEqualTo(204);
        assertThat(post(root + loser + "/employee/link" + first, linkBody(f.direct()), admin).statusCode()).isEqualTo(204);
        assertThat(post(root + loser + "/employee/unlink" + first, reason, admin).statusCode()).isEqualTo(204);
        assertThat(get("/api-docs", admin).body()).contains("/v1/identity/users/{userId}/employee",
                "/v1/identity/users/{userId}/employee/link", "/v1/identity/users/{userId}/employee/unlink");
    }

    private long userId(String username) {
        return jdbc.queryForObject("SELECT F_00 FROM T_10_01_08 WHERE F_01=?", Long.class, username);
    }

    private static String linkBody(long employee) {
        return "{\"employeeId\":" + employee + ",\"reason\":\"synthetic link\"}";
    }

    private static void assertAssociation(HttpResponse<String> response, long userId, Long employeeId) {
        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.headers().firstValue("Cache-Control").orElse("")).contains("no-store");
        Map<String, Object> value = JsonPath.read(response.body(), "$");
        assertThat(value).containsOnlyKeys("userId", "employeeId");
        assertThat(((Number) value.get("userId")).longValue()).isEqualTo(userId);
        if (employeeId == null) assertThat(value.get("employeeId")).isNull();
        else assertThat(((Number) value.get("employeeId")).longValue()).isEqualTo(employeeId);
    }

    private EmployeeLinkFixture createEmployeeAssociationFixtures(Companies c, long adminId) {
        var fixture = new TransactionTemplate(transactions).execute(tx -> {
            LocalDate today = LocalDate.now(ZoneOffset.UTC);
            var first = entityManager.find(OrganizationUnit.class, c.first());
            var second = entityManager.find(OrganizationUnit.class, c.second());
            var divisionType = entityManager.find(OrganizationUnit.class, c.division()).getOrganizationUnitType();
            var activeUnit = first.getOrganizationUnitStatus();
            var nested = new OrganizationUnit("LINK_NESTED", null, null, "Nested company",
                    first.getOrganizationUnitType(), first, today.minusDays(10), null, activeUnit);
            var child = new OrganizationUnit("LINK_CHILD", null, null, "Child unit", divisionType, first,
                    today.minusDays(10), null, activeUnit);
            var cyclic = new OrganizationUnit("LINK_CYCLE", null, null, "Cycle probe", divisionType, first,
                    today.minusDays(10), null, activeUnit);
            var inactiveChild = new OrganizationUnit("LINK_INACTIVE", null, null, "Inactive child", divisionType, first,
                    today.minusDays(10), null, entityManager.find(OrganizationUnit.class, c.inactive()).getOrganizationUnitStatus());
            var type = new EmployeeType(EmployeeType.PERMANENT_CODE, null, null, "Permanent");
            var active = new EmployeeStatus(EmployeeStatus.ACTIVE_CODE, null, null, "Active");
            var suspended = new EmployeeStatus(EmployeeStatus.SUSPENDED_CODE, null, null, "Suspended");
            var level = new PositionLevel(PositionLevel.ENGINEER_CODE, null, null, "Engineer");
            var positionStatus = new PositionStatus(PositionStatus.ACTIVE_CODE, null, null, "Active");
            var assignmentType = new AssignmentType(AssignmentType.PRIMARY_CODE, null, null, "Primary");
            var assigned = new AssignmentStatus(AssignmentStatus.ACTIVE_CODE, null, null, "Active");
            var ended = new AssignmentStatus(AssignmentStatus.ENDED_CODE, null, null, "Ended");
            var suspendedAssignment = new AssignmentStatus(AssignmentStatus.SUSPENDED_CODE, null, null, "Suspended");
            for (var item : List.of(nested, child, cyclic, inactiveChild, type, active, suspended, level,
                    positionStatus, assignmentType, assigned, ended, suspendedAssignment)) entityManager.persist(item);
            var position = new Position("LINK_POSITION", null, null, "Engineer", null, null, "Engineer", level, positionStatus);
            entityManager.persist(position);
            var descendant = employee("LINK-DESC", type, active, today.minusDays(10), null);
            var direct = employee("LINK-DIRECT", type, active, today.minusDays(10), null);
            var foreign = employee("LINK-FOREIGN", type, active, today.minusDays(10), null);
            var inactive = employee("LINK-STATUS", type, suspended, today.minusDays(10), null);
            var expired = employee("LINK-EMP-END", type, active, today.minusDays(10), today);
            var future = employee("LINK-FUTURE", type, active, today.minusDays(10), null);
            var old = employee("LINK-OLD", type, active, today.minusDays(10), null);
            var ambiguous = employee("LINK-AMBIG", type, active, today.minusDays(10), null);
            var badAssignment = employee("LINK-ASSIGN-STATUS", type, active, today.minusDays(10), null);
            var nestedEmployee = employee("LINK-NEST", type, active, today.minusDays(10), null);
            var cycleEmployee = employee("LINK-CYCLE", type, active, today.minusDays(10), null);
            var noCompany = employee("LINK-NOCOMPANY", type, active, today.minusDays(10), null);
            var inactiveUnitEmployee = employee("LINK-INACTIVE-UNIT", type, active, today.minusDays(10), null);
            var unassigned = employee("LINK-UNASSIGNED", type, active, today.minusDays(10), null);
            var notHired = employee("LINK-NOTHIRED", type, active, today.plusDays(1), null);
            var start = today.minusDays(2);
            for (var pair : List.of(new Object[]{descendant, child}, new Object[]{direct, first},
                    new Object[]{foreign, second}, new Object[]{inactive, first}, new Object[]{expired, first},
                    new Object[]{ambiguous, first}, new Object[]{badAssignment, first}, new Object[]{nestedEmployee, nested},
                    new Object[]{cycleEmployee, cyclic}, new Object[]{noCompany, entityManager.find(OrganizationUnit.class, c.division())},
                    new Object[]{inactiveUnitEmployee, inactiveChild})) {
                entityManager.persist(new EmployeeAssignment((Employee) pair[0], (OrganizationUnit) pair[1], position,
                        start, assignmentType, assigned));
            }
            entityManager.persist(new EmployeeAssignment(ambiguous, child, position, today.minusDays(1), assignmentType, assigned));
            entityManager.persist(new EmployeeAssignment(future, first, position, today.plusDays(1), assignmentType, assigned));
            var endedAssignment = new EmployeeAssignment(old, first, position, start, assignmentType, assigned);
            endedAssignment.endOn(today.minusDays(1), ended);
            entityManager.persist(endedAssignment);
            var admin = entityManager.find(User.class, adminId);
            var live = new User(admin.getIdentityProvider(), "employee-live", "employee-live@example.invalid", null,
                    c.first(), status("PENDING"), admin.getUserType());
            entityManager.persist(live);
            var credential = new LocalCredential(live, encoder.encode(PASSWORD), Instant.now());
            entityManager.persist(credential);
            live.activate(credential, status("ACTIVE"));
            grant(live, role("EMPLOYEE_LINK_READER", permission("user.read")), AuthorizationScope.global(c.first()),
                    Instant.now().minusSeconds(1), null, admin);
            entityManager.flush();
            return new EmployeeLinkFixture(live.getId(), descendant.getId(), direct.getId(), cyclic.getId(),
                    badAssignment.getId(), suspendedAssignment.getId(), List.of(foreign.getId(), inactive.getId(),
                    expired.getId(), future.getId(), old.getId(), ambiguous.getId(), badAssignment.getId(), nestedEmployee.getId(),
                    cycleEmployee.getId(), noCompany.getId(), inactiveUnitEmployee.getId(), unassigned.getId(), notHired.getId()));
        });
        // Intentional malformed database fixtures, never exposed as production mutation APIs.
        jdbc.update("UPDATE T_10_02_11 SET F_08=F_00 WHERE F_00=?", fixture.cycleUnit());
        jdbc.update("UPDATE T_10_02_12 SET F_07=? WHERE F_05=?", fixture.suspendedStatus(), fixture.suspendedEmployee());
        return fixture;
    }

    private Employee employee(String number, EmployeeType type, EmployeeStatus status, LocalDate hire, LocalDate end) {
        var employee = new Employee(number, null, null, "Synthetic", "Employee", hire, end, type, status);
        entityManager.persist(employee);
        return employee;
    }

    private record EmployeeLinkFixture(long liveUser, long descendant, long direct, long cycleUnit,
            long suspendedEmployee, long suspendedStatus, List<Long> deniedEmployees) {}

    private void exerciseAccountSearch(Companies c, String admin, String other, GrantFixture fixture) throws Exception {
        String root = "/v1/identity/users";
        String first = root + "?companyId=" + c.first();
        String second = root + "?companyId=" + c.second();

        assertProblem(get(first + "&usernamePrefix=managed", null), 401, "AUTHENTICATION_REQUIRED");
        assertProblem(get(first + "&usernamePrefix=managed", other), 403, "ACCESS_DENIED");
        assertProblem(get(root + "?usernamePrefix=managed", admin), 400, "INVALID_REQUEST");
        assertProblem(get(root + "?companyId=0&usernamePrefix=managed", admin), 400, "INVALID_REQUEST");
        for (String invalid : List.of("&usernamePrefix=", "&usernamePrefix=%25", "&usernamePrefix=a%20b",
                "&usernamePrefix=" + "a".repeat(21), "&email=", "&email=a%20b",
                "&email=" + "a".repeat(101), "&userStatusCode=", "&userStatusCode=active",
                "&userStatusCode=UNKNOWN", "&userTypeCode=", "&userTypeCode=human",
                "&userTypeCode=UNKNOWN", "&afterId=", "&afterId=-1", "&afterId=9223372036854775808")) {
            assertProblem(get(first + invalid, admin), 400, "INVALID_REQUEST");
        }
        assertSearchNames(get(first + "&usernamePrefix=%20MANAGED.%20", admin), "managed.user");
        assertSearchNames(get(first + "&usernamePrefix=managed&userTypeCode=HUMAN", admin), "managed.user");
        assertSearchNames(get(first + "&usernamePrefix=managed&userTypeCode=SERVICE", admin), "managed-service");
        assertSearchNames(get(first + "&usernamePrefix=managed&userStatusCode=DISABLED", admin), "managed.user");
        assertSearchNames(get(first + "&email=managed%40example.invalid&userStatusCode=DISABLED&userTypeCode=HUMAN",
                admin), "managed.user");
        assertSearchNames(get(first + "&email=managed%40example.invalid&userTypeCode=SERVICE", admin));
        assertSearchNames(get(first + "&usernamePrefix=nonexistent", admin));
        assertSearchNames(get(first + "&usernamePrefix=hyflo-bootstrap", admin));
        assertSearchNames(get(first + "&email=authz-user%40example.invalid", admin));
        assertSearchNames(get(second + "&usernamePrefix=managed", admin));
        assertSearchNames(get(second + "&usernamePrefix=AUTHZ", admin), "authz-user");
        assertSearchNames(get(second + "&userStatusCode=ACTIVE&userTypeCode=HUMAN", other), "authz-user");

        long permissionId = jdbc.queryForObject("SELECT F_00 FROM T_10_01_09 WHERE F_01='user.read'", Long.class);
        jdbc.update("DELETE FROM T_10_01_14 WHERE F_01=? AND F_02=?", fixture.adminRole(), permissionId);
        try {
            assertProblem(get(first + "&usernamePrefix=managed", admin), 403, "ACCESS_DENIED");
            assertSearchNames(get(second + "&usernamePrefix=AUTHZ", admin), "authz-user");
        } finally {
            jdbc.update("INSERT INTO T_10_01_14(F_01,F_02) VALUES (?,?)", fixture.adminRole(), permissionId);
        }
        assertSearchNames(get(first + "&usernamePrefix=managed.", admin), "managed.user");

        new TransactionTemplate(transactions).executeWithoutResult(tx -> {
            var provider = entityManager.createQuery("select p from IdentityProvider p where p.code='LOCAL'",
                    IdentityProvider.class).getSingleResult();
            var human = entityManager.createQuery("select t from UserType t where t.code='HUMAN'",
                    UserType.class).getSingleResult();
            var pending = status("PENDING");
            for (int i = 0; i < 101; i++) {
                String name = "search_" + i;
                entityManager.persist(new User(provider, name, name + "@example.invalid", null, c.first(), pending, human));
                if (i == 0) {
                    entityManager.persist(new User(provider, "searchx0", "searchx0@example.invalid",
                            null, c.first(), pending, human));
                    entityManager.persist(new User(provider, "search_foreign", "search-foreign@example.invalid",
                            null, c.second(), pending, human));
                }
            }
            entityManager.flush();
        });
        String filtered = first + "&usernamePrefix=search_&userStatusCode=PENDING&userTypeCode=HUMAN";
        var page = get(filtered, admin);
        assertThat(page.statusCode()).isEqualTo(200);
        assertThat(page.headers().firstValue("Cache-Control").orElse("")).contains("no-store");
        List<Map<String, Object>> rows = JsonPath.read(page.body(), "$[*]");
        assertThat(rows).hasSize(100).allSatisfy(row -> {
            assertThat(row).containsOnlyKeys("id", "username", "email", "companyId", "userTypeCode", "userStatusCode");
            assertThat((String) row.get("username")).startsWith("search_").isNotEqualTo("search_foreign");
            assertThat(((Number) row.get("companyId")).longValue()).isEqualTo(c.first());
            assertThat(row.get("userStatusCode")).isEqualTo("PENDING");
            assertThat(row.get("userTypeCode")).isEqualTo("HUMAN");
        });
        List<Number> ids = JsonPath.read(page.body(), "$[*].id");
        assertThat(ids.stream().map(Number::longValue).toList()).isSorted();
        var next = get(filtered + "&afterId=" + ids.getLast(), admin);
        assertSearchNames(next, "search_100");
        List<Number> nextIds = JsonPath.read(next.body(), "$[*].id");
        assertThat(nextIds.getFirst().longValue()).isGreaterThan(ids.getLast().longValue());
        assertSearchNames(get(filtered + "&afterId=" + nextIds.getFirst(), admin));
        assertSearchNames(get(second + "&usernamePrefix=search_", admin), "search_foreign");
        var openapi = get("/api-docs", admin);
        assertThat(openapi.statusCode()).isEqualTo(200);
        assertThat(openapi.body()).contains("usernamePrefix", "email", "userStatusCode", "userTypeCode", "afterId");
    }

    private static void assertSearchNames(HttpResponse<String> response, String... expected) {
        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.headers().firstValue("Cache-Control").orElse("")).contains("no-store");
        List<String> names = JsonPath.read(response.body(), "$[*].username");
        assertThat(names).containsExactly(expected);
    }

    private void exerciseActionResourceCatalogs(Companies c, String admin, String other) throws Exception {
        String selector = "?companyId=" + c.first();
        String actions = "/v1/identity/actions";
        String resources = "/v1/identity/resource-types";
        long role = jdbc.queryForObject("SELECT F_00 FROM T_10_01_04 WHERE F_01='IDENTITY_ADMIN'", Long.class);
        long permission = jdbc.queryForObject("SELECT F_00 FROM T_10_01_09 WHERE F_01='permission.read'", Long.class);
        for (String path : List.of(actions, resources)) {
            assertProblem(get(path + selector, null), 401, "AUTHENTICATION_REQUIRED");
            assertProblem(get(path + selector, other), 403, "ACCESS_DENIED");
            assertProblem(get(path + "?companyId=" + c.second(), admin), 403, "ACCESS_DENIED");
            assertProblem(get(path, admin), 400, "INVALID_REQUEST");
            assertProblem(get(path + "?companyId=0", admin), 400, "INVALID_REQUEST");
            for (String invalid : List.of("", "-1", "x", "9223372036854775808")) {
                assertProblem(get(path + selector + "&afterId=" + invalid, admin), 400, "INVALID_REQUEST");
            }
            var response = get(path + selector, admin);
            assertThat(response.statusCode()).isEqualTo(200);
            assertThat(response.headers().firstValue("Cache-Control").orElse("")).contains("no-store");
            List<Map<String, Object>> entries = JsonPath.read(response.body(), "$[*]");
            assertThat(entries).allSatisfy(entry -> {
                assertThat(entry).containsOnlyKeys("id", "code", "displayName");
                assertThat((String) entry.get("displayName")).isNotBlank();
            });
            var expected = EXPECTED.stream().map(code -> path.equals(actions)
                    ? code.substring(code.indexOf('.') + 1) : code.substring(0, code.indexOf('.'))).distinct().toList();
            assertThat(entries.stream().map(entry -> (String) entry.get("code")).toList())
                    .containsExactlyInAnyOrderElementsOf(expected);
            assertProblem(post(path + selector, "{}", admin), 403, "ACCESS_DENIED");
            for (String method : List.of("PUT", "PATCH", "DELETE")) {
                var request = HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/hyflo/api" + path + selector))
                        .header("Authorization", "Bearer " + admin)
                        .header("Content-Type", "application/json")
                        .method(method, HttpRequest.BodyPublishers.ofString("{}")).build();
                assertProblem(client.send(request, HttpResponse.BodyHandlers.ofString()), 403, "ACCESS_DENIED");
            }
        }
        jdbc.update("DELETE FROM T_10_01_14 WHERE F_01=? AND F_02=?", role, permission);
        try {
            for (String path : List.of(actions, resources)) {
                assertProblem(get(path + selector, admin), 403, "ACCESS_DENIED");
            }
            assertThat(get("/v1/identity/roles" + selector, admin).statusCode()).isEqualTo(200);
        } finally {
            jdbc.update("INSERT INTO T_10_01_14(F_01,F_02) VALUES (?,?)", role, permission);
        }
        // Unused definitions exercise metadata consultation, not executable capabilities.
        new TransactionTemplate(transactions).executeWithoutResult(tx -> {
            for (int i = 0; i < 101; i++) {
                entityManager.persist(new Action("test-page-" + i, "Synthetic action " + i));
                entityManager.persist(new ResourceType("test-page-" + i, "Synthetic resource " + i));
            }
            entityManager.flush();
        });
        try {
            for (String path : List.of(actions, resources)) {
                var firstPage = get(path + selector, admin);
                assertThat(firstPage.statusCode()).isEqualTo(200);
                List<Number> firstIds = JsonPath.read(firstPage.body(), "$[*].id");
                assertThat(firstIds).hasSize(100);
                assertThat(firstIds.stream().map(Number::longValue).toList()).isSorted();
                var secondPage = get(path + selector + "&afterId=" + firstIds.getLast(), admin);
                assertThat(secondPage.statusCode()).isEqualTo(200);
                List<Number> secondIds = JsonPath.read(secondPage.body(), "$[*].id");
                assertThat(secondIds).hasSize(EXPECTED.stream().map(code -> path.equals(actions)
                        ? code.substring(code.indexOf('.') + 1) : code.substring(0, code.indexOf('.')))
                        .distinct().toList().size() + 1);
                assertThat(secondIds.stream().map(Number::longValue).toList()).isSorted()
                        .allSatisfy(id -> assertThat(id).isGreaterThan(firstIds.getLast().longValue()));
                List<String> codes = JsonPath.read(secondPage.body(), "$[*].code");
                assertThat(codes).contains("test-page-100");
                assertThat(get(path + selector + "&afterId=" + secondIds.getLast(), admin).body()).isEqualTo("[]");
            }
            assertCodes(get(permissions(c.first()), admin), c.first(), EXPECTED);
        } finally {
            jdbc.update("DELETE FROM T_10_01_05 WHERE F_01 LIKE 'test-page-%'");
            jdbc.update("DELETE FROM T_10_01_06 WHERE F_01 LIKE 'test-page-%'");
        }
        jdbc.execute("RENAME TABLE T_10_01_05 TO AUTHZ_TEST_ACTION");
        try {
            assertProblem(get(actions + selector, admin), 503, "IDENTITY_UNAVAILABLE");
        } finally {
            jdbc.execute("RENAME TABLE AUTHZ_TEST_ACTION TO T_10_01_05");
        }
        jdbc.execute("RENAME TABLE T_10_01_06 TO AUTHZ_TEST_RESOURCE");
        try {
            assertProblem(get(resources + selector, admin), 503, "IDENTITY_UNAVAILABLE");
        } finally {
            jdbc.execute("RENAME TABLE AUTHZ_TEST_RESOURCE TO T_10_01_06");
        }
        assertThat(get("/api-docs", admin).body()).contains(actions, resources);
    }

    private void exerciseDefinitionCatalogs(Companies c, String admin, String other) throws Exception {
        String first = "?companyId=" + c.first();
        String rolesPath = "/v1/identity/roles";
        String permissionsPath = "/v1/identity/permissions";
        long adminRole = jdbc.queryForObject("SELECT F_00 FROM T_10_01_04 WHERE F_01='IDENTITY_ADMIN'", Long.class);
        String bundlePath = rolesPath + "/" + adminRole + "/permissions";
        for (String path : List.of(rolesPath, permissionsPath, bundlePath)) {
            assertProblem(get(path + first, null), 401, "AUTHENTICATION_REQUIRED");
            assertProblem(get(path + first, other), 403, "ACCESS_DENIED");
            assertProblem(get(path + "?companyId=" + c.second(), admin), 403, "ACCESS_DENIED");
            assertProblem(get(path, admin), 400, "INVALID_REQUEST");
            for (String cursor : List.of("-1", "x", "9223372036854775808")) {
                assertProblem(get(path + first + "&afterId=" + cursor, admin), 400, "INVALID_REQUEST");
            }
            assertThat(get(path + first + "&afterId=" + Long.MAX_VALUE, admin).body()).isEqualTo("[]");
        }
        assertProblem(get(rolesPath + "/0/permissions" + first, admin), 400, "INVALID_REQUEST");
        assertThat(get(rolesPath + "/" + Long.MAX_VALUE + "/permissions" + first, admin).body()).isEqualTo("[]");
        var roleResponse = get(rolesPath + first, admin);
        assertThat(roleResponse.statusCode()).isEqualTo(200);
        List<Map<String, Object>> roleEntries = JsonPath.read(roleResponse.body(), "$[*]");
        assertThat(roleEntries).hasSize(1);
        assertThat(roleEntries.getFirst()).containsOnlyKeys("id", "code", "displayName", "enabled");
        assertThat(roleEntries.getFirst().get("code")).isEqualTo("IDENTITY_ADMIN");
        assertThat(roleEntries.getFirst().get("enabled")).isEqualTo(true);
        assertThat(roleResponse.headers().firstValue("Cache-Control").orElse("")).contains("no-store");
        for (String path : List.of(permissionsPath, bundlePath)) {
            var response = get(path + first, admin);
            assertThat(response.statusCode()).isEqualTo(200);
            List<Map<String, Object>> entries = JsonPath.read(response.body(), "$[*]");
            assertThat(entries).hasSize(EXPECTED.size()).allSatisfy(entry -> {
                assertThat(entry).containsOnlyKeys("id", "code", "displayName", "actionCode",
                        "resourceTypeCode", "validDefinition");
                assertThat(entry.get("validDefinition")).isEqualTo(true);
                assertThat(entry.get("code")).isEqualTo(entry.get("resourceTypeCode") + "." + entry.get("actionCode"));
            });
            assertThat(entries.stream().map(entry -> (String) entry.get("code")).toList())
                    .containsExactlyInAnyOrderElementsOf(EXPECTED);
            List<Number> ids = JsonPath.read(response.body(), "$[*].id");
            assertThat(ids.stream().map(Number::longValue).toList()).isSorted();
            assertThat(response.headers().firstValue("Cache-Control").orElse("")).contains("no-store");
            List<Number> later = JsonPath.read(get(path + first + "&afterId=" + ids.getFirst(), admin).body(), "$[*].id");
            assertThat(later).containsExactlyElementsOf(ids.subList(1, ids.size()));
        }
        // Remove one exact permission at a time; the same JWT must not bypass either gate.
        for (String code : List.of("role.read", "permission.read")) {
            long id = jdbc.queryForObject("SELECT F_00 FROM T_10_01_09 WHERE F_01=?", Long.class, code);
            jdbc.update("DELETE FROM T_10_01_14 WHERE F_01=? AND F_02=?", adminRole, id);
            try {
                assertProblem(get((code.equals("role.read") ? rolesPath : permissionsPath) + first, admin),
                        403, "ACCESS_DENIED");
                assertThat(get((code.equals("role.read") ? permissionsPath : rolesPath) + first, admin).statusCode())
                        .isEqualTo(200);
                assertProblem(get(bundlePath + first, admin), 403, "ACCESS_DENIED");
            } finally {
                jdbc.update("INSERT INTO T_10_01_14(F_01,F_02) VALUES (?,?)", adminRole, id);
            }
        }
        new TransactionTemplate(transactions).executeWithoutResult(tx -> {
            for (int i = 0; i < 101; i++) {
                Role definition = new Role("TEST_CATALOG_PAGE_" + i, "Synthetic catalog page " + i);
                if (i == 0) definition.retire();
                entityManager.persist(definition);
            }
            entityManager.flush();
        });
        var firstPage = get(rolesPath + first, admin);
        assertThat(firstPage.statusCode()).isEqualTo(200);
        List<Number> firstIds = JsonPath.read(firstPage.body(), "$[*].id");
        assertThat(firstIds).hasSize(100);
        assertThat(firstIds.stream().map(Number::longValue).toList()).isSorted();
        List<Boolean> enabled = JsonPath.read(firstPage.body(), "$[*].enabled");
        assertThat(enabled).contains(false);
        var secondPage = get(rolesPath + first + "&afterId=" + firstIds.getLast(), admin);
        assertThat(secondPage.statusCode()).isEqualTo(200);
        List<Number> secondIds = JsonPath.read(secondPage.body(), "$[*].id");
        assertThat(secondIds).hasSize(2).allSatisfy(id ->
                assertThat(id.longValue()).isGreaterThan(firstIds.getLast().longValue()));
        assertThat(get("/api-docs", admin).body()).contains(rolesPath, permissionsPath,
                "/v1/identity/roles/{roleId}/permissions");
        assertProblem(post(permissionsPath + first, "{}", admin), 403, "ACCESS_DENIED");
    }

    private void exerciseAccountAdministration(Companies c, long adminId, long otherId, String admin, String other,
            GrantFixture fixture) throws Exception {
        String root = "/v1/identity/users";
        String first = "?companyId=" + c.first();
        String second = "?companyId=" + c.second();
        String reason = "{\"reason\":\"synthetic lifecycle check\"}";
        String create = "{\"username\":\"Managed.User\",\"email\":\"managed@example.invalid\",\"userTypeCode\":\"HUMAN\",\"reason\":\"synthetic registration\"}";
        String service = "{\"username\":\"managed-service\",\"email\":\"managed-service@example.invalid\",\"userTypeCode\":\"SERVICE\",\"reason\":\"synthetic registration\"}";
        assertProblem(get(root + first, null), 401, "AUTHENTICATION_REQUIRED");
        assertProblem(get(root + first, other), 403, "ACCESS_DENIED");
        assertProblem(get(root, admin), 400, "INVALID_REQUEST");
        assertProblem(post(root + first, create, other), 403, "ACCESS_DENIED");
        var created = post(root + first, create, admin);
        assertThat(created.statusCode()).isEqualTo(201);
        Number managedNumber = JsonPath.read(created.body(), "$.id");
        long managed = managedNumber.longValue();
        String managedPath = root + "/" + managed;
        assertThat((String) JsonPath.read(created.body(), "$.username")).isEqualTo("managed.user");
        assertThat((String) JsonPath.read(created.body(), "$.userStatusCode")).isEqualTo("PENDING");
        assertThat(((Number) JsonPath.read(created.body(), "$.companyId")).longValue()).isEqualTo(c.first());
        assertThat(created.body()).doesNotContain("password", "credential", "grant", "employee", "reason");
        var serviceCreated = post(root + first, service, admin);
        assertThat(serviceCreated.statusCode()).isEqualTo(201);
        long serviceId = ((Number) JsonPath.read(serviceCreated.body(), "$.id")).longValue();
        String servicePath = root + "/" + serviceId;
        assertProblem(post(root + first, create, admin), 409, "ACCOUNT_OPERATION_REJECTED");
        assertProblem(post(root + first, "{\"username\":\"hyflo-bootstrap\",\"email\":\"reserved@example.invalid\",\"userTypeCode\":\"SERVICE\",\"reason\":\"reserved\"}", admin), 400, "INVALID_REQUEST");
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM T_10_01_15 WHERE F_08=?", Long.class, managed)).isZero();
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM T_10_01_10 WHERE F_03=?", Long.class, managed)).isZero();
        assertThat(jdbc.queryForObject("SELECT F_05 FROM T_10_01_08 WHERE F_00=?", Long.class, managed)).isEqualTo(c.first());

        assertThat(get(managedPath + first, admin).statusCode()).isEqualTo(200);
        var page = get(root + first, admin);
        assertThat(page.statusCode()).isEqualTo(200);
        assertThat(page.body()).contains("managed.user", "managed-service", "authz-admin").doesNotContain("hyflo-bootstrap", "authz-user");
        assertThat(get(root + first + "&afterId=" + managed, admin).body()).doesNotContain("managed.user");
        assertThat(get(root + second, admin).body()).contains("authz-user").doesNotContain("managed.user", "authz-admin");
        var missing = get(root + "/" + Long.MAX_VALUE + first, admin);
        var foreign = get(root + "/" + otherId + first, admin);
        assertProblem(missing, 403, "ACCESS_DENIED");
        assertProblem(foreign, 403, "ACCESS_DENIED");
        assertThat(detail(missing)).isEqualTo(detail(foreign));
        assertProblem(get(managedPath + second, admin), 403, "ACCESS_DENIED");
        assertProblem(post(root + "/" + adminId + "/disable" + first, reason, admin), 403, "ACCESS_DENIED");
        assertProblem(post(managedPath + "/activate" + first, reason, admin), 409, "ACCOUNT_OPERATION_REJECTED");

        String initialize = managedPath + "/credential/initialize" + first;
        String reset = managedPath + "/credential/reset" + first;
        String credential = credentialBody(PASSWORD);
        assertProblem(post(initialize, credential, null), 401, "AUTHENTICATION_REQUIRED");
        assertProblem(post(initialize, credential, other), 403, "ACCESS_DENIED");
        assertProblem(post(root + "/" + adminId + "/credential/reset" + first, credential, admin), 403, "ACCESS_DENIED");
        long bootstrapId = jdbc.queryForObject("SELECT F_00 FROM T_10_01_08 WHERE F_01='hyflo-bootstrap'", Long.class);
        assertProblem(post(root + "/" + bootstrapId + "/credential/initialize" + first, credential, admin), 403, "ACCESS_DENIED");
        assertProblem(post(root + "/" + Long.MAX_VALUE + "/credential/initialize" + first, credential, admin), 403, "ACCESS_DENIED");
        assertProblem(post(root + "/" + otherId + "/credential/reset" + first, credential, admin), 403, "ACCESS_DENIED");
        assertProblem(post(initialize, credentialBody("short"), admin), 400, "INVALID_REQUEST");
        assertProblem(post(initialize, credentialBody("é".repeat(37)), admin), 400, "INVALID_REQUEST");
        assertProblem(post(initialize, "{\"password\":\"" + PASSWORD + "\",\"reason\":\"" + PASSWORD + "\"}", admin),
                400, "INVALID_REQUEST");
        assertProblem(post(reset, credential, admin), 409, "ACCOUNT_OPERATION_REJECTED");

        // Give the administrator the exact disable permission in the second company for a synthetic interval.
        // It still cannot mutate a first-company target via that company selector.
        long extraGrant = new TransactionTemplate(transactions).execute(tx -> {
            var actor = entityManager.find(User.class, adminId);
            var role = role("TEST_SECOND_DISABLE", permission("user.disable"));
            entityManager.persist(new RolePermission(role, permission("credential.initialize")));
            entityManager.persist(new RolePermission(role, permission("credential.reset")));
            entityManager.persist(new RolePermission(role, permission("login-session.revoke")));
            return grant(actor, role, AuthorizationScope.global(c.second()), Instant.now().minusSeconds(5), null, actor).getId();
        });
        assertProblem(post(managedPath + "/disable" + second, reason, admin), 403, "ACCESS_DENIED");
        assertProblem(post(managedPath + "/credential/initialize" + second, credential, admin), 403, "ACCESS_DENIED");
        assertProblem(post(managedPath + "/credential/reset" + second, credential, admin), 403, "ACCESS_DENIED");
        assertProblem(post(servicePath + "/sessions/revoke" + second, reason, admin), 403, "ACCESS_DENIED");
        jdbc.update("UPDATE T_10_01_15 SET F_03=?,F_11=? WHERE F_00=?",
                Timestamp.from(Instant.now().minusSeconds(1)), adminId, extraGrant);
        assertProblem(post(root + "/" + otherId + "/disable" + second, reason, admin), 403, "ACCESS_DENIED");

        // Exact initialization authority is independent of reset and account activation.
        long initializePermission = jdbc.queryForObject("SELECT F_00 FROM T_10_01_09 WHERE F_01='credential.initialize'", Long.class);
        jdbc.update("DELETE FROM T_10_01_14 WHERE F_01=? AND F_02=?", fixture.adminRole(), initializePermission);
        assertProblem(post(initialize, credential, admin), 403, "ACCESS_DENIED");
        jdbc.update("INSERT INTO T_10_01_14(F_01,F_02) VALUES (?,?)", fixture.adminRole(), initializePermission);
        var initA = client.sendAsync(postRequest(initialize, credential, admin), HttpResponse.BodyHandlers.ofString());
        var initB = client.sendAsync(postRequest(initialize, credential, admin), HttpResponse.BodyHandlers.ofString());
        var initResults = List.of(initA.get(), initB.get());
        assertThat(initResults.stream().map(HttpResponse::statusCode).toList()).containsExactlyInAnyOrder(204, 409);
        var initSuccess = initResults.stream().filter(response -> response.statusCode() == 204).findFirst().orElseThrow();
        assertThat(initSuccess.body()).isEmpty();
        assertThat(initSuccess.headers().firstValue("Cache-Control").orElse("")).contains("no-store");
        assertProblem(post(initialize, credential, admin), 409, "ACCOUNT_OPERATION_REJECTED");
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM T_10_01_10 WHERE F_03=?", Long.class, managed)).isEqualTo(1L);
        long credentialId = jdbc.queryForObject("SELECT F_00 FROM T_10_01_10 WHERE F_03=?", Long.class, managed);
        String initialHash = storedHash(managed);
        assertThat(LocalCredential.supportsPasswordHash(initialHash)).isTrue();
        assertThat(initialHash).isNotEqualTo(PASSWORD);
        assertThat(encoder.matches(PASSWORD, initialHash)).isTrue();
        assertThat(jdbc.queryForObject("SELECT F_02 FROM T_10_01_10 WHERE F_03=?", Timestamp.class, managed)).isNotNull();
        assertThat((String) JsonPath.read(get(managedPath + first, admin).body(), "$.userStatusCode")).isEqualTo("PENDING");
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM T_10_01_15 WHERE F_08=?", Long.class, managed)).isZero();
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM T_10_01_11 WHERE F_04=?", Long.class, managed)).isZero();
        assertProblem(post("/v1/auth/login", loginBody("managed.user", PASSWORD), null), 401, "AUTHENTICATION_REQUIRED");

        // A pending SERVICE account can initialize and reset without activation.
        assertThat(post(servicePath + "/credential/initialize" + first, credential, admin).statusCode()).isEqualTo(204);
        assertThat(post(servicePath + "/credential/reset" + first, credentialBody(RESET_PASSWORD), admin).statusCode()).isEqualTo(204);
        assertThat(encoder.matches(RESET_PASSWORD, storedHash(serviceId))).isTrue();
        assertThat((String) JsonPath.read(get(servicePath + first, admin).body(), "$.userStatusCode")).isEqualTo("PENDING");
        assertProblem(post(managedPath + "/reactivate" + first, reason, admin), 409, "ACCOUNT_OPERATION_REJECTED");
        assertThat(post(managedPath + "/activate" + first, reason, admin).statusCode()).isEqualTo(200);
        var managedTokens = loginTokens("managed.user");
        String managedAccess = JsonPath.read(managedTokens, "$.accessToken");
        String managedRefresh = JsonPath.read(managedTokens, "$.refreshToken");
        String secondAccess = login("managed.user");
        long session = tokens.verify(managedAccess, Instant.now()).sessionId();
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM T_10_01_11 WHERE F_04=? AND F_03 IS NULL", Long.class, managed)).isEqualTo(2L);

        jdbc.execute("CREATE TRIGGER hyflo_test_lifecycle_failure BEFORE INSERT ON T_10_01_18 "
                + "FOR EACH ROW SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'synthetic rollback probe'");
        try {
            assertProblem(post(managedPath + "/suspend" + first, reason, admin), 503, "IDENTITY_UNAVAILABLE");
            assertThat(get("/v1/me", managedAccess).statusCode()).isEqualTo(200);
            assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM T_10_01_11 WHERE F_04=? AND F_03 IS NULL", Long.class, managed)).isEqualTo(2L);
        } finally {
            jdbc.execute("DROP TRIGGER hyflo_test_lifecycle_failure");
        }

        // Two identical transitions must not both commit. The actor and target locks serialize the operations.
        var a = client.sendAsync(postRequest(managedPath + "/suspend" + first, reason, admin), HttpResponse.BodyHandlers.ofString());
        var b = client.sendAsync(postRequest(managedPath + "/suspend" + first, reason, admin), HttpResponse.BodyHandlers.ofString());
        assertThat(List.of(a.get().statusCode(), b.get().statusCode())).containsExactlyInAnyOrder(200, 409);
        assertProblem(get("/v1/me", managedAccess), 401, "AUTHENTICATION_REQUIRED");
        assertProblem(get("/v1/me", secondAccess), 401, "AUTHENTICATION_REQUIRED");
        assertProblem(post("/v1/auth/refresh", "{\"refreshToken\":\"" + managedRefresh + "\"}", null), 401, "AUTHENTICATION_REQUIRED");
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM T_10_01_11 WHERE F_04=? AND F_03 IS NOT NULL", Long.class, managed)).isEqualTo(2L);
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM T_10_01_11 WHERE F_00=? AND F_03 IS NOT NULL", Long.class, session)).isEqualTo(1L);

        assertThat(post(reset, credentialBody(SUSPENDED_PASSWORD), admin).statusCode()).isEqualTo(204);
        assertThat(encoder.matches(SUSPENDED_PASSWORD, storedHash(managed))).isTrue();
        assertThat((String) JsonPath.read(get(managedPath + first, admin).body(), "$.userStatusCode")).isEqualTo("SUSPENDED");

        // Remove only the reactivation permission, then restore the exact link.
        long reactivatePermission = jdbc.queryForObject("SELECT F_00 FROM T_10_01_09 WHERE F_01='user.reactivate'", Long.class);
        jdbc.update("DELETE FROM T_10_01_14 WHERE F_01=? AND F_02=?", fixture.adminRole(), reactivatePermission);
        assertProblem(post(managedPath + "/reactivate" + first, reason, admin), 403, "ACCESS_DENIED");
        jdbc.update("INSERT INTO T_10_01_14(F_01,F_02) VALUES (?,?)", fixture.adminRole(), reactivatePermission);
        assertProblem(post(managedPath + "/activate" + first, reason, admin), 409, "ACCOUNT_OPERATION_REJECTED");
        assertThat(post(managedPath + "/reactivate" + first, reason, admin).statusCode()).isEqualTo(200);
        assertProblem(get("/v1/me", managedAccess), 401, "AUTHENTICATION_REQUIRED");
        assertProblem(post("/v1/auth/refresh", "{\"refreshToken\":\"" + managedRefresh + "\"}", null), 401, "AUTHENTICATION_REQUIRED");
        var beforeReset = loginTokens("managed.user", SUSPENDED_PASSWORD);
        String beforeResetAccess = JsonPath.read(beforeReset, "$.accessToken");
        String beforeResetRefresh = JsonPath.read(beforeReset, "$.refreshToken");
        var independentTargetSession = loginTokens("managed.user", SUSPENDED_PASSWORD);
        String secondBeforeResetAccess = JsonPath.read(independentTargetSession, "$.accessToken");
        String secondBeforeResetRefresh = JsonPath.read(independentTargetSession, "$.refreshToken");
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM T_10_01_11 WHERE F_04=? AND F_03 IS NULL", Long.class, managed)).isEqualTo(2L);
        String beforeResetHash = storedHash(managed);
        Timestamp beforeResetTime = jdbc.queryForObject("SELECT F_02 FROM T_10_01_10 WHERE F_03=?", Timestamp.class, managed);
        long resetPermission = jdbc.queryForObject("SELECT F_00 FROM T_10_01_09 WHERE F_01='credential.reset'", Long.class);
        jdbc.update("DELETE FROM T_10_01_14 WHERE F_01=? AND F_02=?", fixture.adminRole(), resetPermission);
        assertProblem(post(reset, credentialBody(RESET_PASSWORD), admin), 403, "ACCESS_DENIED");
        jdbc.update("INSERT INTO T_10_01_14(F_01,F_02) VALUES (?,?)", fixture.adminRole(), resetPermission);
        assertProblem(post(reset, credentialBody(SUSPENDED_PASSWORD), admin), 409, "ACCOUNT_OPERATION_REJECTED");
        long eventCount = jdbc.queryForObject("SELECT COUNT(*) FROM T_10_01_18 WHERE F_08=?", Long.class, managed);
        jdbc.execute("CREATE TRIGGER hyflo_test_credential_failure BEFORE INSERT ON T_10_01_18 "
                + "FOR EACH ROW SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'synthetic credential rollback probe'");
        try {
            assertProblem(post(reset, credentialBody(RESET_PASSWORD), admin), 503, "IDENTITY_UNAVAILABLE");
            assertThat(storedHash(managed)).isEqualTo(beforeResetHash);
            assertThat(jdbc.queryForObject("SELECT F_02 FROM T_10_01_10 WHERE F_03=?", Timestamp.class, managed)).isEqualTo(beforeResetTime);
            assertThat(get("/v1/me", beforeResetAccess).statusCode()).isEqualTo(200);
            assertThat(get("/v1/me", secondBeforeResetAccess).statusCode()).isEqualTo(200);
            assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM T_10_01_11 WHERE F_04=? AND F_03 IS NULL", Long.class, managed)).isEqualTo(2L);
            assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM T_10_01_18 WHERE F_08=?", Long.class, managed)).isEqualTo(eventCount);
        } finally {
            jdbc.execute("DROP TRIGGER hyflo_test_credential_failure");
        }
        var resetSuccess = post(reset, credentialBody(RESET_PASSWORD), admin);
        assertThat(resetSuccess.statusCode()).isEqualTo(204);
        assertThat(resetSuccess.body()).isEmpty();
        assertThat(resetSuccess.headers().firstValue("Cache-Control").orElse("")).contains("no-store");
        assertThat(storedHash(managed)).isNotEqualTo(beforeResetHash);
        assertThat(encoder.matches(RESET_PASSWORD, storedHash(managed))).isTrue();
        assertThat(jdbc.queryForObject("SELECT F_00 FROM T_10_01_10 WHERE F_03=?", Long.class, managed)).isEqualTo(credentialId);
        assertThat(jdbc.queryForObject("SELECT F_02 FROM T_10_01_10 WHERE F_03=?", Timestamp.class, managed)).isAfterOrEqualTo(beforeResetTime);
        assertProblem(get("/v1/me", beforeResetAccess), 401, "AUTHENTICATION_REQUIRED");
        assertProblem(get("/v1/me", secondBeforeResetAccess), 401, "AUTHENTICATION_REQUIRED");
        assertProblem(post("/v1/auth/refresh", "{\"refreshToken\":\"" + secondBeforeResetRefresh + "\"}", null), 401, "AUTHENTICATION_REQUIRED");
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM T_10_01_11 WHERE F_04=? AND F_03 IS NULL", Long.class, managed)).isZero();
        assertProblem(post("/v1/auth/refresh", "{\"refreshToken\":\"" + beforeResetRefresh + "\"}", null), 401, "AUTHENTICATION_REQUIRED");
        assertProblem(post("/v1/auth/login", loginBody("managed.user", SUSPENDED_PASSWORD), null), 401, "AUTHENTICATION_REQUIRED");
        assertThat(get("/v1/me", other).statusCode()).isEqualTo(200);
        var newTokens = loginTokens("managed.user", RESET_PASSWORD);
        String newAccess = JsonPath.read(newTokens, "$.accessToken");
        String newRefresh = JsonPath.read(newTokens, "$.refreshToken");
        assertThat(post(managedPath + "/disable" + first, reason, admin).statusCode()).isEqualTo(200);
        assertProblem(get("/v1/me", newAccess), 401, "AUTHENTICATION_REQUIRED");
        assertProblem(post("/v1/auth/refresh", "{\"refreshToken\":\"" + newRefresh + "\"}", null), 401, "AUTHENTICATION_REQUIRED");
        assertProblem(post("/v1/auth/login", loginBody("managed.user", RESET_PASSWORD), null), 401, "AUTHENTICATION_REQUIRED");
        assertProblem(post(reset, credentialBody(PASSWORD), admin), 409, "ACCOUNT_OPERATION_REJECTED");
        assertProblem(post(managedPath + "/reactivate" + first, reason, admin), 409, "ACCOUNT_OPERATION_REJECTED");
        assertProblem(post(managedPath + "/disable" + first, reason, admin), 409, "ACCOUNT_OPERATION_REJECTED");
        assertThat(jdbc.queryForList("SELECT F_01 FROM T_10_01_18 WHERE F_08=? ORDER BY F_00", String.class, managed))
                .containsExactly("CREATED", "CREDENTIAL_INITIALIZED", "ACTIVATED", "SUSPENDED", "CREDENTIAL_RESET", "REACTIVATED", "CREDENTIAL_RESET", "DISABLED");
        assertThat(jdbc.queryForList("SELECT F_06 FROM T_10_01_18 WHERE F_08=? ORDER BY F_00", String.class, managed))
                .containsExactly("PENDING", "PENDING", "ACTIVE", "SUSPENDED", "SUSPENDED", "ACTIVE", "ACTIVE", "DISABLED");
        assertThat(jdbc.queryForList("SELECT F_05 FROM T_10_01_18 WHERE F_08=? ORDER BY F_00", String.class, managed))
                .containsExactly(null, "PENDING", "PENDING", "ACTIVE", "SUSPENDED", "SUSPENDED", "ACTIVE", "ACTIVE");
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM T_10_01_18 WHERE F_08=? AND F_09=? AND F_07=? AND F_03 IS NOT NULL AND F_04 IS NOT NULL",
                Long.class, managed, adminId, c.first())).isEqualTo(8L);
        assertThat(jdbc.queryForList("SELECT F_04 FROM T_10_01_18 WHERE F_08=?", String.class, managed))
                .allSatisfy(value -> assertThat(value).doesNotContain(PASSWORD, SUSPENDED_PASSWORD, RESET_PASSWORD, initialHash));
        assertThat(get("/api-docs", admin).body()).contains("/v1/identity/users/{userId}/credential/initialize",
                "/v1/identity/users/{userId}/credential/reset");
        assertThat(get("/api-docs", admin).body()).contains("/v1/identity/users", "/v1/identity/users/{userId}/activate",
                "/v1/identity/users/{userId}/suspend", "/v1/identity/users/{userId}/reactivate", "/v1/identity/users/{userId}/disable");
        assertProblem(post(managedPath + "/reset" + first, reason, admin), 403, "ACCESS_DENIED");
        exerciseAdministrativeSessionRevocation(c, adminId, otherId, admin, other, fixture, serviceId, servicePath);
    }

    private void exerciseAdministrativeSessionRevocation(Companies c, long adminId, long otherId,
            String admin, String other, GrantFixture fixture, long serviceId, String servicePath) throws Exception {
        String first = "?companyId=" + c.first();
        String second = "?companyId=" + c.second();
        String revoke = servicePath + "/sessions/revoke" + first;
        String reason = "{\"reason\":\"synthetic security response\"}";
        assertProblem(post(revoke, reason, null), 401, "AUTHENTICATION_REQUIRED");
        assertProblem(post(revoke, reason, other), 403, "ACCESS_DENIED");
        assertProblem(post(servicePath + "/sessions/revoke", reason, admin), 400, "INVALID_REQUEST");
        assertProblem(post(revoke, "{\"reason\":\" \"}", admin), 400, "INVALID_REQUEST");
        assertProblem(post(revoke, "{\"reason\":\"" + "x".repeat(256) + "\"}", admin), 400, "INVALID_REQUEST");
        assertProblem(post("/v1/identity/users/" + adminId + "/sessions/revoke" + first, reason, admin), 403, "ACCESS_DENIED");
        long bootstrapId = jdbc.queryForObject("SELECT F_00 FROM T_10_01_08 WHERE F_01='hyflo-bootstrap'", Long.class);
        assertProblem(post("/v1/identity/users/" + bootstrapId + "/sessions/revoke" + first, reason, admin), 403, "ACCESS_DENIED");
        assertProblem(post("/v1/identity/users/" + Long.MAX_VALUE + "/sessions/revoke" + first, reason, admin), 403, "ACCESS_DENIED");
        assertProblem(post("/v1/identity/users/" + otherId + "/sessions/revoke" + first, reason, admin), 403, "ACCESS_DENIED");
        assertProblem(post(servicePath + "/sessions/revoke" + second, reason, admin), 403, "ACCESS_DENIED");
        assertProblem(post(revoke, reason, admin), 409, "ACCOUNT_OPERATION_REJECTED");
        assertThat(post(servicePath + "/activate" + first, reason, admin).statusCode()).isEqualTo(200);

        var aTokens = loginTokens("managed-service", RESET_PASSWORD);
        var bTokens = loginTokens("managed-service", RESET_PASSWORD);
        String aAccess = JsonPath.read(aTokens, "$.accessToken");
        String bAccess = JsonPath.read(bTokens, "$.accessToken");
        String aRefresh = JsonPath.read(aTokens, "$.refreshToken");
        String bRefresh = JsonPath.read(bTokens, "$.refreshToken");
        long aId = tokens.verify(aAccess, Instant.now()).sessionId();
        long bId = tokens.verify(bAccess, Instant.now()).sessionId();
        assertThat(aId).isNotEqualTo(bId);
        String originalHash = storedHash(serviceId);
        long[] historical = new TransactionTemplate(transactions).execute(tx -> {
            User target = entityManager.find(User.class, serviceId);
            Instant now = Instant.now().truncatedTo(java.time.temporal.ChronoUnit.SECONDS);
            var expired = new LoginSession(target, now.minusSeconds(120), now.minusSeconds(60));
            var revoked = new LoginSession(target, now.minusSeconds(120), now.plusSeconds(600));
            revoked.revoke(now.minusSeconds(30));
            var future = new LoginSession(target, now.plusSeconds(120), now.plusSeconds(600));
            entityManager.persist(expired);
            entityManager.persist(revoked);
            entityManager.persist(future);
            entityManager.flush();
            return new long[]{expired.getId(), revoked.getId(), future.getId()};
        });
        Timestamp previousRevokedAt = jdbc.queryForObject("SELECT F_03 FROM T_10_01_11 WHERE F_00=?", Timestamp.class, historical[1]);
        long permissionId = jdbc.queryForObject("SELECT F_00 FROM T_10_01_09 WHERE F_01='login-session.revoke'", Long.class);
        jdbc.update("DELETE FROM T_10_01_14 WHERE F_01=? AND F_02=?", fixture.adminRole(), permissionId);
        assertProblem(post(revoke, reason, admin), 403, "ACCESS_DENIED");
        jdbc.update("INSERT INTO T_10_01_14(F_01,F_02) VALUES (?,?)", fixture.adminRole(), permissionId);
        assertThat(get("/v1/me", aAccess).statusCode()).isEqualTo(200);
        assertThat(get("/v1/me", bAccess).statusCode()).isEqualTo(200);

        jdbc.execute("CREATE TRIGGER hyflo_test_admin_revoke_failure BEFORE INSERT ON T_10_01_18 "
                + "FOR EACH ROW SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'synthetic session rollback probe'");
        try {
            assertProblem(post(revoke, reason, admin), 503, "IDENTITY_UNAVAILABLE");
            assertThat(get("/v1/me", aAccess).statusCode()).isEqualTo(200);
            assertThat(get("/v1/me", bAccess).statusCode()).isEqualTo(200);
            assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM T_10_01_11 WHERE F_00 IN (?,?) AND F_03 IS NULL",
                    Long.class, aId, bId)).isEqualTo(2L);
            assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM T_10_01_18 WHERE F_08=? AND F_01='SESSIONS_REVOKED'",
                    Long.class, serviceId)).isZero();
        } finally {
            jdbc.execute("DROP TRIGGER hyflo_test_admin_revoke_failure");
        }

        var a = client.sendAsync(postRequest(revoke, reason, admin), HttpResponse.BodyHandlers.ofString());
        var b = client.sendAsync(postRequest(revoke, reason, admin), HttpResponse.BodyHandlers.ofString());
        var results = List.of(a.get(), b.get());
        assertThat(results.stream().map(HttpResponse::statusCode).toList()).containsExactlyInAnyOrder(204, 409);
        var success = results.stream().filter(response -> response.statusCode() == 204).findFirst().orElseThrow();
        assertThat(success.body()).isEmpty();
        assertThat(success.headers().firstValue("Cache-Control").orElse("")).contains("no-store");
        assertProblem(get("/v1/me", aAccess), 401, "AUTHENTICATION_REQUIRED");
        assertProblem(get("/v1/me", bAccess), 401, "AUTHENTICATION_REQUIRED");
        assertProblem(post("/v1/auth/refresh", "{\"refreshToken\":\"" + aRefresh + "\"}", null), 401, "AUTHENTICATION_REQUIRED");
        assertProblem(post("/v1/auth/refresh", "{\"refreshToken\":\"" + bRefresh + "\"}", null), 401, "AUTHENTICATION_REQUIRED");
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM T_10_01_11 WHERE F_00 IN (?,?) AND F_03 IS NOT NULL",
                Long.class, aId, bId)).isEqualTo(2L);
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM T_10_01_11 WHERE F_00 IN (?,?) AND F_03 IS NULL",
                Long.class, historical[0], historical[2])).isEqualTo(2L);
        assertThat(jdbc.queryForObject("SELECT F_03 FROM T_10_01_11 WHERE F_00=?", Timestamp.class, historical[1]))
                .isEqualTo(previousRevokedAt);
        assertProblem(post(revoke, reason, admin), 409, "ACCOUNT_OPERATION_REJECTED");
        assertThat(storedHash(serviceId)).isEqualTo(originalHash);
        assertThat((String) JsonPath.read(get(servicePath + first, admin).body(), "$.userStatusCode")).isEqualTo("ACTIVE");
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM T_10_01_15 WHERE F_08=?", Long.class, serviceId)).isZero();
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM T_10_01_18 WHERE F_08=? AND F_01='SESSIONS_REVOKED'",
                Long.class, serviceId)).isEqualTo(1L);
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM T_10_01_18 WHERE F_08=? AND F_09=? AND F_07=? "
                + "AND F_01='SESSIONS_REVOKED' AND F_04='synthetic security response' AND F_05='ACTIVE' "
                + "AND F_06='ACTIVE' AND F_03 IS NOT NULL AND F_02 IS NOT NULL", Long.class,
                serviceId, adminId, c.first())).isEqualTo(1L);
        assertThat(get("/v1/me", other).statusCode()).isEqualTo(200);
        assertThat(get("/v1/me", admin).statusCode()).isEqualTo(200);
        String fresh = JsonPath.read(loginTokens("managed-service", RESET_PASSWORD), "$.accessToken");
        assertThat(get("/v1/me", fresh).statusCode()).isEqualTo(200);
        assertProblem(get("/v1/me", aAccess), 401, "AUTHENTICATION_REQUIRED");
        assertThat(get("/api-docs", admin).body()).contains("/v1/identity/users/{userId}/sessions/revoke");
        assertProblem(get(servicePath + "/sessions" + first, admin), 403, "ACCESS_DENIED");
        assertProblem(post(servicePath + "/sessions/" + aId + "/revoke" + first, reason, admin), 403, "ACCESS_DENIED");
        exerciseDirectRoleDelegation(c, adminId, otherId, admin, other, fixture, serviceId, servicePath, fresh);
    }

    private void exerciseDirectRoleDelegation(Companies c, long adminId, long otherId, String admin, String other,
            GrantFixture fixture, long serviceId, String servicePath, String delegate) throws Exception {
        String root = "/v1/identity/users/";
        String first = "?companyId=" + c.first();
        String second = "?companyId=" + c.second();
        String path = servicePath + "/role-grants";
        String foreign = root + otherId + "/role-grants";
        Instant baseTime = Instant.now().truncatedTo(java.time.temporal.ChronoUnit.SECONDS);
        Instant end = baseTime.plusSeconds(1800);
        String request = grantBody(fixture.adminRole(), end);
        long bootstrapId = jdbc.queryForObject("SELECT F_00 FROM T_10_01_08 WHERE F_01='hyflo-bootstrap'", Long.class);
        long bootstrapGrant = jdbc.queryForObject("SELECT F_00 FROM T_10_01_15 WHERE F_08=? AND F_10=? AND F_06=?",
                Long.class, adminId, bootstrapId, c.first());
        assertProblem(get(path + first, null), 401, "AUTHENTICATION_REQUIRED");
        assertProblem(get(path + first, other), 403, "ACCESS_DENIED");
        assertProblem(get(path + second, admin), 403, "ACCESS_DENIED");
        assertProblem(get(path, admin), 400, "INVALID_REQUEST");
        assertProblem(post(path + first, request, other), 403, "ACCESS_DENIED");
        assertProblem(post(path + second, request, admin), 403, "ACCESS_DENIED");
        assertProblem(post(root + adminId + "/role-grants" + first, request, admin), 403, "ACCESS_DENIED");
        assertProblem(post(root + bootstrapId + "/role-grants" + first, request, admin), 403, "ACCESS_DENIED");
        assertProblem(post(root + Long.MAX_VALUE + "/role-grants" + first, request, admin), 403, "ACCESS_DENIED");
        assertProblem(post(foreign + first, request, admin), 403, "ACCESS_DENIED");
        assertProblem(post(path + first, grantBody(Long.MAX_VALUE, end), admin), 403, "ACCESS_DENIED");
        assertProblem(post(path + first, grantBody(fixture.adminRole(), baseTime.minusSeconds(1)), admin), 400, "INVALID_REQUEST");
        assertProblem(post(path + first, "{\"roleId\":0,\"validTo\":\"" + end + "\",\"reason\":\"test\"}", admin),
                400, "INVALID_REQUEST");
        assertThat(get(path + first, admin).body()).isEqualTo("[]");
        assertThat(get(root + Long.MAX_VALUE + "/role-grants" + first, admin).body()).isEqualTo("[]");
        assertProblem(get(permissions(c.first()), delegate), 403, "ACCESS_DENIED");

        // A known, finite non-administrative catalog role is a synthetic fixture, not a seed.
        long[] source = new TransactionTemplate(transactions).execute(tx -> {
            User actor = entityManager.find(User.class, adminId);
            User recipient = entityManager.find(User.class, otherId);
            Role ordinary = role("TEST_DELEGABLE_CATALOG", permission("role.read"));
            var authority = grant(actor, ordinary, AuthorizationScope.global(c.first()),
                    baseTime.minusSeconds(60), end, actor);
            var expired = grant(recipient, ordinary, AuthorizationScope.global(c.first()),
                    baseTime.minusSeconds(120), baseTime.minusSeconds(60), actor);
            var future = grant(recipient, ordinary, AuthorizationScope.global(c.first()),
                    end.plusSeconds(30), end.plusSeconds(60), actor);
            entityManager.flush();
            return new long[]{ordinary.getId(), authority.getId(), expired.getId(), future.getId()};
        });
        assertProblem(post(foreign + first, grantBody(source[0], end.plusSeconds(1)), admin), 403, "ACCESS_DENIED");
        assertProblem(post(foreign + "/" + source[2] + "/revoke" + first, "", admin), 409, "ACCOUNT_OPERATION_REJECTED");
        assertThat(post(foreign + "/" + source[3] + "/revoke" + first, "", admin).statusCode()).isEqualTo(204);

        long assignPermission = jdbc.queryForObject("SELECT F_00 FROM T_10_01_09 WHERE F_01='user-role-grant.assign'", Long.class);
        jdbc.update("DELETE FROM T_10_01_14 WHERE F_01=? AND F_02=?", fixture.adminRole(), assignPermission);
        assertProblem(post(path + first, request, admin), 403, "ACCESS_DENIED");
        jdbc.update("INSERT INTO T_10_01_14(F_01,F_02) VALUES (?,?)", fixture.adminRole(), assignPermission);

        jdbc.execute("CREATE TRIGGER hyflo_test_grant_insert_failure BEFORE INSERT ON T_10_01_15 "
                + "FOR EACH ROW SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'synthetic grant insert rollback'");
        try {
            assertProblem(post(path + first, request, admin), 503, "IDENTITY_UNAVAILABLE");
            assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM T_10_01_15 WHERE F_08=?", Long.class, serviceId)).isZero();
            assertProblem(get(permissions(c.first()), delegate), 403, "ACCESS_DENIED");
        } finally {
            jdbc.execute("DROP TRIGGER hyflo_test_grant_insert_failure");
        }

        var a = client.sendAsync(postRequest(path + first, request, admin), HttpResponse.BodyHandlers.ofString());
        var b = client.sendAsync(postRequest(path + first, request, admin), HttpResponse.BodyHandlers.ofString());
        var results = List.of(a.get(), b.get());
        assertThat(results.stream().map(HttpResponse::statusCode).toList()).containsExactlyInAnyOrder(201, 409);
        var assigned = results.stream().filter(response -> response.statusCode() == 201).findFirst().orElseThrow();
        long grantId = ((Number) JsonPath.read(assigned.body(), "$.id")).longValue();
        assertThat(((Number) JsonPath.read(assigned.body(), "$.grantedBy")).longValue()).isEqualTo(adminId);
        assertThat(((Number) JsonPath.read(assigned.body(), "$.userId")).longValue()).isEqualTo(serviceId);
        assertThat(((Number) JsonPath.read(assigned.body(), "$.companyId")).longValue()).isEqualTo(c.first());
        assertThat((String) JsonPath.read(assigned.body(), "$.scopeType")).isEqualTo("GLOBAL");
        assertThat((String) JsonPath.read(assigned.body(), "$.roleCode")).isEqualTo("IDENTITY_ADMIN");
        assertThat((String) JsonPath.read(assigned.body(), "$.reason")).isEqualTo("synthetic delegation");
        assertThat(assigned.headers().firstValue("Cache-Control").orElse("")).contains("no-store");
        assertThat(jdbc.queryForObject("SELECT F_02 FROM T_10_01_15 WHERE F_00=?", Timestamp.class, grantId).toInstant()).isEqualTo(end);
        assertThat(jdbc.queryForObject("SELECT F_01 FROM T_10_01_15 WHERE F_00=?", Timestamp.class, grantId).toInstant())
                .isAfterOrEqualTo(baseTime).isBefore(end);
        assertCodes(get(permissions(c.first()), delegate), c.first(), EXPECTED);
        assertProblem(post(path + "/" + grantId + "/revoke" + first, "", delegate), 403, "ACCESS_DENIED");
        assertProblem(post(root + adminId + "/role-grants/" + bootstrapGrant + "/revoke" + first, "", delegate), 403, "ACCESS_DENIED");
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM T_10_01_15 WHERE F_00=? AND F_03 IS NULL", Long.class, bootstrapGrant)).isEqualTo(1L);

        // The delegated administrator can act only within its own finite same-role interval.
        var child = post("/v1/identity/users" + first,
                "{\"username\":\"delegation-child\",\"email\":\"delegation-child@example.invalid\",\"userTypeCode\":\"HUMAN\",\"reason\":\"synthetic child\"}", admin);
        assertThat(child.statusCode()).isEqualTo(201);
        long childId = ((Number) JsonPath.read(child.body(), "$.id")).longValue();
        String childPath = root + childId + "/role-grants";
        assertProblem(post(childPath + first, grantBody(fixture.adminRole(), end.plusSeconds(1)), delegate), 403, "ACCESS_DENIED");
        var childGrant = post(childPath + first, grantBody(fixture.adminRole(), end.minusSeconds(60)), delegate);
        assertThat(childGrant.statusCode()).isEqualTo(201);
        long childGrantId = ((Number) JsonPath.read(childGrant.body(), "$.id")).longValue();

        // Foreign account grant permits only an explicitly classified catalog role.
        var ordinary = post(foreign + first, grantBody(source[0], end), admin);
        assertThat(ordinary.statusCode()).isEqualTo(201);
        long ordinaryId = ((Number) JsonPath.read(ordinary.body(), "$.id")).longValue();
        assertCodes(get(permissions(c.first()), other), c.first(), List.of("identity-catalog.read", "role.read"));
        assertThat(get("/v1/identity/roles" + first, other).statusCode()).isEqualTo(200);
        assertProblem(get("/v1/identity/permissions" + first, other), 403, "ACCESS_DENIED");
        assertProblem(get("/v1/identity/roles/" + fixture.adminRole() + "/permissions" + first, other),
                403, "ACCESS_DENIED");
        assertCodes(get(permissions(c.second()), other), c.second(), List.of("synthetic.observe", "user.read"));
        var page = get(foreign + first, admin);
        assertThat(page.statusCode()).isEqualTo(200);
        List<Number> ids = JsonPath.read(page.body(), "$[*].id");
        assertThat(ids.stream().map(Number::longValue).toList()).contains(ordinaryId, source[2], source[3]);
        assertThat(page.body()).doesNotContain("username", "email", "password", "owningOrganizationUnitId");
        assertThat(get(foreign + first + "&afterId=" + ordinaryId, admin).body()).isEqualTo("[]");
        assertThat(post(foreign + "/" + ordinaryId + "/revoke" + first, "", admin).statusCode()).isEqualTo(204);
        assertCodes(get(permissions(c.first()), other), c.first(), List.of("identity-catalog.read"));

        String revocation = path + "/" + grantId + "/revoke";
        assertProblem(post(revocation + second, "", admin), 403, "ACCESS_DENIED");
        assertProblem(post(foreign + "/" + grantId + "/revoke" + first, "", admin), 403, "ACCESS_DENIED");
        long revokePermission = jdbc.queryForObject("SELECT F_00 FROM T_10_01_09 WHERE F_01='user-role-grant.revoke'", Long.class);
        jdbc.update("DELETE FROM T_10_01_14 WHERE F_01=? AND F_02=?", fixture.adminRole(), revokePermission);
        assertProblem(post(revocation + first, "", admin), 403, "ACCESS_DENIED");
        jdbc.update("INSERT INTO T_10_01_14(F_01,F_02) VALUES (?,?)", fixture.adminRole(), revokePermission);
        String hash = storedHash(serviceId);
        jdbc.execute("CREATE TRIGGER hyflo_test_grant_revoke_failure BEFORE UPDATE ON T_10_01_15 "
                + "FOR EACH ROW SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'synthetic grant revoke rollback'");
        try {
            assertProblem(post(revocation + first, "", admin), 503, "IDENTITY_UNAVAILABLE");
            assertCodes(get(permissions(c.first()), delegate), c.first(), EXPECTED);
            assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM T_10_01_15 WHERE F_00=? AND F_03 IS NULL AND F_11 IS NULL",
                    Long.class, grantId)).isEqualTo(1L);
        } finally {
            jdbc.execute("DROP TRIGGER hyflo_test_grant_revoke_failure");
        }
        var revoked = post(revocation + first, "", admin);
        assertThat(revoked.statusCode()).isEqualTo(204);
        assertThat(revoked.body()).isEmpty();
        assertThat(revoked.headers().firstValue("Cache-Control").orElse("")).contains("no-store");
        assertProblem(get(permissions(c.first()), delegate), 403, "ACCESS_DENIED");
        assertThat(get("/v1/me", delegate).statusCode()).isEqualTo(200);
        assertThat(storedHash(serviceId)).isEqualTo(hash);
        assertThat((String) JsonPath.read(get(servicePath + first, admin).body(), "$.userStatusCode")).isEqualTo("ACTIVE");
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM T_10_01_15 WHERE F_00=? AND F_03 IS NOT NULL AND F_11=? AND F_10=? "
                + "AND F_04='synthetic delegation'", Long.class, grantId, adminId, adminId)).isEqualTo(1L);
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM T_10_01_15 WHERE F_00=? AND F_03 IS NULL AND F_10=?",
                Long.class, childGrantId, serviceId)).isEqualTo(1L);
        assertProblem(post(revocation + first, "", admin), 409, "ACCOUNT_OPERATION_REJECTED");
        assertThat(get(path + first, admin).body()).contains("revokedAt", "revokedBy");
        assertThat(post(childPath + "/" + childGrantId + "/revoke" + first, "", admin).statusCode()).isEqualTo(204);
        assertThat(get("/api-docs", admin).body()).contains("/v1/identity/users/{userId}/role-grants",
                "/v1/identity/users/{userId}/role-grants/{grantId}/revoke");
        assertThat(get("/v1/identity/roles" + first, admin).statusCode()).isEqualTo(200);
        assertProblem(get("/v1/identity/roles" + first, other), 403, "ACCESS_DENIED");
        assertProblem(post("/v1/identity/roles" + first, "{}", admin), 403, "ACCESS_DENIED");
    }

    private static String grantBody(long roleId, Instant end) {
        return "{\"roleId\":" + roleId + ",\"validTo\":\"" + end + "\",\"reason\":\"synthetic delegation\"}";
    }

    private HttpRequest postRequest(String path, String body, String access) {
        var builder = HttpRequest.newBuilder(uri(path)).timeout(Duration.ofSeconds(20))
                .header("Content-Type", "application/json").header("Accept", "application/json, application/problem+json")
                .POST(HttpRequest.BodyPublishers.ofString(body));
        if (access != null) builder.header("Authorization", "Bearer " + access);
        return builder.build();
    }

    private HttpResponse<String> post(String path, String body, String access) throws Exception {
        return client.send(postRequest(path, body, access), HttpResponse.BodyHandlers.ofString());
    }

    private Companies createCompanies() {
        return new TransactionTemplate(transactions).execute(tx -> {
            var today = LocalDate.now(ZoneOffset.UTC);
            var company = new OrganizationUnitType("COMPANY", null, null, "Company");
            var division = new OrganizationUnitType("DIVISION", null, null, "Division");
            var active = new OrganizationUnitStatus("ACTIVE", null, null, "Active");
            var inactive = new OrganizationUnitStatus("INACTIVE", null, null, "Inactive");
            for (Object catalog : List.of(company, division, active, inactive)) entityManager.persist(catalog);
            long first = unit("AUTHZ_FIRST", company, active, today.minusDays(5), null);
            long second = unit("AUTHZ_SECOND", company, active, today.minusDays(5), null);
            long third = unit("AUTHZ_THIRD", company, active, today.minusDays(5), null);
            long wrong = unit("AUTHZ_DIVISION", division, active, today.minusDays(5), null);
            long disabled = unit("AUTHZ_INACTIVE", company, inactive, today.minusDays(5), null);
            long expired = unit("AUTHZ_EXPIRED", company, active, today.minusDays(5), today);
            long future = unit("AUTHZ_FUTURE", company, active, today.plusDays(5), null);
            // There can be only one COMPANY type; test its retirement separately by temporarily toggling it.
            // This additional synthetic non-company unit is attached to a retired type.
            var retiredType = new OrganizationUnitType("RETIRED_TYPE", null, null, "Retired");
            retiredType.retire();
            entityManager.persist(retiredType);
            long retired = unit("AUTHZ_RETIRED", retiredType, active, today.minusDays(5), null);
            return new Companies(first, second, third, wrong, disabled, expired, future, retired);
        });
    }

    private long unit(String code, OrganizationUnitType type, OrganizationUnitStatus status,
            LocalDate from, LocalDate to) {
        var value = new OrganizationUnit(code, null, null, code, type, null, from, to, status);
        entityManager.persist(value);
        entityManager.flush();
        return value.getId();
    }

    private long createAccount(long companyId) {
        return createAccount(companyId, "authz-user");
    }

    private long createAccount(long companyId, String username) {
        return new TransactionTemplate(transactions).execute(tx -> {
            var provider = entityManager.createQuery("select p from IdentityProvider p where p.code='LOCAL'", IdentityProvider.class)
                    .getSingleResult();
            var type = entityManager.createQuery("select t from UserType t where t.code='HUMAN'", UserType.class)
                    .getSingleResult();
            var pending = status("PENDING");
            var user = new User(provider, username, username + "@example.invalid", null, companyId, pending, type);
            entityManager.persist(user);
            var credential = new LocalCredential(user, encoder.encode(PASSWORD), Instant.now());
            entityManager.persist(credential);
            user.activate(credential, status("ACTIVE"));
            entityManager.flush();
            return user.getId();
        });
    }

    private UserStatus status(String code) {
        return entityManager.createQuery("select s from UserStatus s where s.code=:code", UserStatus.class)
                .setParameter("code", code).getSingleResult();
    }

    private GrantFixture createGrantFixtures(Companies c, long adminId, long otherId) {
        return new TransactionTemplate(transactions).execute(tx -> {
            User admin = entityManager.find(User.class, adminId);
            User other = entityManager.find(User.class, otherId);
            Role adminRole = entityManager.createQuery("select r from Role r where r.code='IDENTITY_ADMIN'", Role.class).getSingleResult();
            Permission catalog = permission("identity-catalog.read");
            Role catalogRole = role("TEST_CATALOG", catalog);
            Role readRole = role("TEST_READ", permission("user.read"));
            Instant now = Instant.now().minusSeconds(5);
            Instant future = Instant.now().plusSeconds(3600);
            grant(admin, adminRole, AuthorizationScope.global(c.first()), now, null, admin);
            grant(admin, readRole, AuthorizationScope.global(c.second()), now, null, admin);
            grant(other, readRole, AuthorizationScope.global(c.second()), now, null, admin);
            long otherCatalog = grant(other, catalogRole, AuthorizationScope.global(c.first()), now, null, admin).getId();
            for (long target : List.of(c.division(), c.inactive(), c.expired(), c.future(), c.retired(), Long.MAX_VALUE)) {
                grant(admin, catalogRole, AuthorizationScope.global(target), now, null, admin);
            }
            grant(other, catalogRole, AuthorizationScope.global(c.second()), future, null, admin);
            grant(other, catalogRole, AuthorizationScope.global(c.second()), now.minusSeconds(60), now, admin);
            var revoked = grant(other, catalogRole, AuthorizationScope.global(c.second()), now, null, admin);
            revoked.revoke(now.plusSeconds(1), admin);
            var retired = role("TEST_RETIRED", catalog);
            retired.retire();
            grant(other, retired, AuthorizationScope.global(c.second()), now, null, admin);
            grant(other, catalogRole, AuthorizationScope.region(c.third(), 1), now, null, admin);
            grant(other, catalogRole, AuthorizationScope.pipeline(c.third(), 1), now, null, admin);
            grant(other, catalogRole, AuthorizationScope.infrastructure(c.third(), 1), now, null, admin);
            var group = new Group("TEST_GROUP", "Synthetic group");
            entityManager.persist(group);
            entityManager.persist(new GroupMembership(other, group, now, null, admin));
            entityManager.persist(new GroupRoleGrant(group, catalogRole, AuthorizationScope.global(c.third()),
                    "synthetic", now, null, admin));
            var action = new Action("inspect", "Inspect");
            var resource = new ResourceType("synthetic", "Synthetic");
            entityManager.persist(action);
            entityManager.persist(resource);
            var observe = new Action("observe", "Observe");
            entityManager.persist(observe);
            var extra = new Permission("synthetic.observe", "Synthetic observe", observe, resource);
            entityManager.persist(extra);
            entityManager.persist(new RolePermission(readRole, extra));
            var malformed = new Permission("SYNTHETIC.inspect", "Malformed case", action, resource);
            entityManager.persist(malformed);
            grant(other, role("TEST_MALFORMED", malformed), AuthorizationScope.global(c.second()), now, null, admin);
            entityManager.flush();
            return new GrantFixture(otherCatalog, readRole.getId(), adminRole.getId(), catalog.getId());
        });
    }

    private Permission permission(String code) {
        return entityManager.createQuery("select p from Permission p where p.code=:code", Permission.class)
                .setParameter("code", code).getSingleResult();
    }

    private Role role(String code, Permission permission) {
        Role role = new Role(code, code);
        entityManager.persist(role);
        entityManager.persist(new RolePermission(role, permission));
        return role;
    }

    private UserRoleGrant grant(User user, Role role, AuthorizationScope scope, Instant from, Instant to, User actor) {
        var grant = new UserRoleGrant(user, role, scope, "synthetic", from, to, actor);
        entityManager.persist(grant);
        return grant;
    }

    private String login(String username) throws Exception {
        return JsonPath.read(loginTokens(username), "$.accessToken");
    }

    private String storedHash(long userId) {
        return jdbc.queryForObject("SELECT F_01 FROM T_10_01_10 WHERE F_03=?", String.class, userId);
    }

    private static String loginBody(String username, String password) {
        return "{\"username\":\"" + username + "\",\"password\":\"" + password + "\"}";
    }

    private static String credentialBody(String password) {
        return "{\"password\":\"" + password + "\",\"reason\":\"synthetic credential administration\"}";
    }

    private String loginTokens(String username) throws Exception {
        return loginTokens(username, PASSWORD);
    }

    private String loginTokens(String username, String password) throws Exception {
        var response = client.send(HttpRequest.newBuilder(uri("/v1/auth/login")).timeout(Duration.ofSeconds(15))
                .header("Content-Type", "application/json").header("Accept", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(loginBody(username, password)))
                .build(), HttpResponse.BodyHandlers.ofString());
        assertThat(response.statusCode()).isEqualTo(200);
        return response.body();
    }

    private HttpResponse<String> get(String path, String access) throws Exception {
        var builder = HttpRequest.newBuilder(uri(path)).timeout(Duration.ofSeconds(15))
                .header("Accept", "application/json, application/problem+json").GET();
        if (access != null) builder.header("Authorization", "Bearer " + access);
        return client.send(builder.build(), HttpResponse.BodyHandlers.ofString());
    }

    private URI uri(String path) { return URI.create("http://localhost:" + port + "/hyflo/api" + path); }
    private String permissions(long id) { return "/v1/me/permissions?companyId=" + id; }
    private String catalog(long id) { return "/v1/identity/user-statuses?companyId=" + id; }

    private static void assertCodes(HttpResponse<String> response, long companyId, List<String> expected) {
        assertThat(response.statusCode()).isEqualTo(200);
        Number actualId = JsonPath.read(response.body(), "$.companyId");
        List<String> codes = JsonPath.read(response.body(), "$.permissionCodes");
        assertThat(actualId.longValue()).isEqualTo(companyId);
        assertThat(codes).containsExactlyElementsOf(expected);
        assertThat(response.headers().firstValue("Cache-Control").orElse("")).contains("no-store");
        assertThat(response.body()).doesNotContain("grantedBy", "token", "password", "organizationUnit");
    }

    private static void assertCatalog(HttpResponse<String> response) {
        assertThat(response.statusCode()).isEqualTo(200);
        List<String> codes = JsonPath.read(response.body(), "$[*].code");
        List<Number> ids = JsonPath.read(response.body(), "$[*].id");
        List<String> names = JsonPath.read(response.body(), "$[*].displayName");
        assertThat(codes).containsExactly("ACTIVE", "DISABLED", "PENDING", "SUSPENDED");
        assertThat(ids).hasSize(4).allSatisfy(id -> assertThat(id.longValue()).isPositive());
        assertThat(names).hasSize(4);
        assertThat(response.headers().firstValue("Cache-Control").orElse("")).contains("no-store");
    }

    private static String detail(HttpResponse<String> response) { return JsonPath.read(response.body(), "$.detail"); }

    private static void assertProblem(HttpResponse<String> response, int status, String code) {
        assertThat(response.statusCode()).isEqualTo(status);
        String actual = JsonPath.read(response.body(), "$.code");
        assertThat(actual).isEqualTo(code);
        String correlation = JsonPath.read(response.body(), "$.correlationId");
        assertThat(correlation).isNotBlank();
        assertThat(response.body()).doesNotContain("permissionCodes", "passwordHash", "SQLState", "Exception");
    }

    private record Companies(long first, long second, long third, long division, long inactive,
            long expired, long future, long retired) {}
    private record GrantFixture(long otherCatalogGrant, long readRole, long adminRole, long catalogPermission) {}

    private static final String EQUIPMENT = "/v1/equipment";

    private long equipmentRole(String token, String code, String... verbs) throws Exception {
        long role = responseId(post("/v1/platform/roles", networkBody(
                "'code':'%s','displayName':'Synthetic role','platformRole':false", code), token), 201);
        for (String verb : verbs) {
            long id = jdbc.queryForObject("SELECT F_00 FROM T_10_01_09 WHERE F_01=?", Long.class, "equipment." + verb);
            assertConfigured(post("/v1/platform/roles/" + role + "/permissions/" + id + "/associate",
                    "{\"reason\":\"Synthetic role setup\"}", token), 204);
        }
        return role;
    }

    private long equipmentInstallationRole(String admin, String code) throws Exception {
        long role = responseId(post("/v1/platform/roles", networkBody(
                "'code':'%s','displayName':'Synthetic installation role','platformRole':false", code), admin), 201);
        long permission = jdbc.queryForObject("SELECT F_00 FROM T_10_01_09 WHERE F_01=?", Long.class,
                "equipment-installation.manage");
        assertConfigured(post("/v1/platform/roles/" + role + "/permissions/" + permission + "/associate",
                "{\"reason\":\"Synthetic installation role setup\"}", admin), 204);
        return role;
    }

    // An ordinary role can be delegated only from the actor's existing exact-role grant.
    // Seed that finite source explicitly for this synthetic test; no production/bootstrap grant is implied.
    private void seedEquipmentInstallationDelegation(long administrator, long company, long roleId) {
        new TransactionTemplate(transactions).executeWithoutResult(tx -> {
            User actor = entityManager.find(User.class, administrator);
            Role role = entityManager.find(Role.class, roleId);
            Instant now = Instant.now().truncatedTo(java.time.temporal.ChronoUnit.SECONDS);
            grant(actor, role, AuthorizationScope.global(company),
                    now.minusSeconds(60), now.plusSeconds(3600), actor);
            entityManager.flush();
        });
    }

    private static String appointEquipment(long user, String company) {
        return alarmGrants(user) + "/equipment-manager-initialize" + company;
    }


    private record EquipmentData(long model, long type, long manufacturer, long status, long next, long owner,
            long numeric, long text, long flag, long date, long retired, long wrong, long unit, long incompatible,
            long pipe, long segment) {}

    private EquipmentData equipmentData(Companies companies, NetworkFixture network, long system) {
        var data = partyData();
        return new TransactionTemplate(transactions).execute(tx -> {
            var company = entityManager.find(OrganizationUnit.class, companies.first());
            var owner = new OrganizationUnit("EQ_OWNER", null, null, "Eligible division",
                    entityManager.find(OrganizationUnit.class, companies.division()).getOrganizationUnitType(),
                    company, LocalDate.now(ZoneOffset.UTC).minusDays(5), null, company.getOrganizationUnitStatus());
            var party = new Party("EQ_MAKER", "Synthetic manufacturer", null, null, null, null, null,
                    entityManager.find(PartyType.class, data.type()), entityManager.find(PartyStatus.class, data.status()));
            var type = new EquipmentType("EQ_TYPE", null, null, "Pump", true);
            var other = new EquipmentType("EQ_OTHER", null, null, "Motor", true);
            var pressure = new MeasurementDomain("EQ_PRESSURE", null, null, "Pressure");
            var length = new MeasurementDomain("EQ_LENGTH", null, null, "Length");
            var next = new AssetStatus("EQ_NEXT", null, null, "Checked", true);
            var pipeType = new PipelineType("EQ_LINE", null, null, "Line", true);
            var status = new OperationalStatus("EQ_STATUS", null, null, "Current", true);
            for (var row : List.of(owner, party, type, other, pressure, length, next, pipeType, status)) entityManager.persist(row);
            var model = new EquipmentModel("EQ_MODEL", "Test pump", "SYN-01", null, party.getId(), type);
            var unit = new MeasurementUnit("EQ_BAR", null, null, "Bar", "bar", pressure);
            var incompatible = new MeasurementUnit("EQ_METRE", null, null, "Metre", "m", length);
            var numeric = new EquipmentAttributeDefinition("EQ_NUM", null, null, "Pressure", "NUMERIC", true, true, pressure.getId(), type);
            var text = new EquipmentAttributeDefinition("EQ_TEXT", null, null, "Text", "TEXT", false, true, null, type);
            var flag = new EquipmentAttributeDefinition("EQ_FLAG", null, null, "Flag", "BOOLEAN", false, true, null, type);
            var date = new EquipmentAttributeDefinition("EQ_DATE", null, null, "Date", "DATE", false, true, null, type);
            var retired = new EquipmentAttributeDefinition("EQ_RETIRED", null, null, "Old", "TEXT", false, false, null, type);
            var wrong = new EquipmentAttributeDefinition("EQ_WRONG", null, null, "Other", "TEXT", false, true, null, other);
            for (var row : List.of(model, unit, incompatible, numeric, text, flag, date, retired, wrong)) entityManager.persist(row);
            var station = entityManager.find(Facility.class, network.station());
            var line = inventoryPipeline("EQ_PIPE", entityManager.find(PipelineSystem.class, system), pipeType, status,
                    companies.first(), station, entityManager.find(Facility.class, network.siblingFacility()), null, null);
            var segment = routeSegment("EQ_SEG", line, 0, 10, null, null);
            segment.changeEndpoints(network.station(), network.siblingFacility());
            return new EquipmentData(model.getId(), type.getId(), party.getId(), station.getAssetStatus().getId(),
                    next.getId(), owner.getId(), numeric.getId(), text.getId(), flag.getId(), date.getId(), retired.getId(),
                    wrong.getId(), unit.getId(), incompatible.getId(), line.getId(), segment.getId());
        });
    }

    private static String equipmentBody(EquipmentData data, long owner) {
        return networkBody("'code':'EQ_MASTER','name':'Synthetic pump','ownerOrganizationUnitId':'%d',"
                + "'equipmentModelId':'%d','assetStatusId':'%d'", owner, data.model(), data.status());
    }

    private static String pressureValue(EquipmentData data, long unit) {
        return ("'equipmentAttributeDefinitionId':'%d','numericValue':'1234567890123.123456',"
                + "'measurementUnitId':'%d','effectiveFrom':'2020-01-01T00:00:00.123456Z'").formatted(data.numeric(), unit);
    }

    private static String successor(int version, long unit) {
        return change(version, "'numericValue':'4.25','textValue':null,'booleanValue':null,'dateValue':null,"
                + "'measurementUnitId':'%d','effectiveFrom':'2023-01-01T00:00:00Z','effectiveTo':null", unit);
    }

    private void assertEquipmentAuditDelta(String action, String target, String id, String field, String after) {
        assertThat(jdbc.queryForList("""
                SELECT f.F_01 FROM T_20_02_02 f JOIN T_20_02_01 e ON e.F_00=f.F_05
                WHERE e.F_01='assets' AND e.F_02=? AND e.F_05=? AND e.F_06=?
                AND f.F_01 NOT IN ('reason','companyId','equipmentId','resourceId','version')
                """, String.class, action, target, id)).containsExactly(field);
        assertThat(jdbc.queryForObject("""
                SELECT COUNT(*) FROM T_20_02_02 f JOIN T_20_02_01 e ON e.F_00=f.F_05
                WHERE e.F_01='assets' AND e.F_02=? AND e.F_05=? AND e.F_06=?
                AND f.F_01=? AND f.F_02 IS NULL AND f.F_03=? AND f.F_04=FALSE
                """, Long.class, action, target, id, field, after)).isOne();
    }

    @Test
    void managesAuthorizedCoreEquipmentAndRecordedCompositionReadback() throws Exception {
        var setup = mapCuratorSetup();
        long company = setup.companies().first();
        String query = "?companyId=" + company;
        String admin = setup.token();
        long manager = createAccount(company, "fac-manager");
        long reader = createAccount(company, "fac-reader");
        long writer = createAccount(company, "fac-writer");
        var network = createNetworkFixture(setup.companies(), setup.administrator(), reader, true);
        String token = login("fac-manager");
        String read = login("fac-reader");
        String write = login("fac-writer");
        assertProblem(get(EQUIPMENT + query, null), 401, "AUTHENTICATION_REQUIRED");
        assertProblem(get(EQUIPMENT + query, token), 403, "ACCESS_DENIED");
        assertConfigured(get(EQUIPMENT + query + "&page=0", null), 401);
        assertConfigured(get(EQUIPMENT + query + "&page=0", token), 403);
        long view = equipmentRole(admin, "EQ_VIEW", "read");
        long edit = equipmentRole(admin, "EQ_EDIT", "manage");
        String pair = networkBody("'readRoleId':%d,'manageRoleId':%d", view, edit);
        assertConfigured(post(appointEquipment(manager, query), networkBody("'readRoleId':'%d','manageRoleId':%d", view, edit), admin), 400);
        assertConfigured(post(appointEquipment(manager, query), pair, admin), 201);
        long identity = jdbc.queryForObject("SELECT F_00 FROM T_10_01_04 WHERE F_01='IDENTITY_ADMIN'", Long.class);
        Instant end = Instant.now().truncatedTo(java.time.temporal.ChronoUnit.SECONDS).plusSeconds(1800);
        long temporary = responseId(post(alarmGrants(manager) + query, grantBody(identity, end), admin), 201);
        long grant = responseId(post(alarmGrants(reader) + query, grantBody(view, end.minusSeconds(60)), token), 201);
        assertConfigured(post(alarmGrants(writer) + query, grantBody(edit, end.minusSeconds(60)), token), 201);
        assertConfigured(post(alarmGrants(manager) + "/" + temporary + "/revoke" + query, "", admin), 204);
        assertProblem(get(EQUIPMENT + query, write), 403, "ACCESS_DENIED");
        assertConfigured(get(EQUIPMENT + query + "&page=0", write), 403);
        assertConfigured(get(EQUIPMENT + query + "&page=0&size=101", read), 400);
        assertConfigured(get(EQUIPMENT + query + "&page=0&afterId=0", read), 400);
        assertConfigured(get(EQUIPMENT + query + "&size=1", read), 400);
        assertConfigured(get(EQUIPMENT + query + "&sort=code,asc", read), 400);
        assertConfigured(get(EQUIPMENT + query + "&page=0&page=1", read), 400);
        assertConfigured(get(EQUIPMENT + query + "&page=0&size=", read), 400);
        assertConfigured(get(EQUIPMENT + query + "&page=0&search=", read), 400);
        assertConfigured(get(EQUIPMENT + query + "&page=0&unknown=1", read), 400);
        assertConfigured(get(EQUIPMENT + query + "&page=0&limit=1", read), 400);
        assertConfigured(get(EQUIPMENT + query + "&afterId=0&afterId=1", read), 400);
        assertConfigured(get(EQUIPMENT + query + "&page=0&sort=unknown,asc", read), 400);
        var d = equipmentData(setup.companies(), network, network.selected());
        String lookups = EQUIPMENT + "/lookups/";
        var model = get(lookups + "models" + query + "&equipmentTypeId=" + d.type() + "&search=eq_", read);
        assertConfigured(model, 200);
        assertThat(JsonPath.<String>read(model.body(), "$.items[0].manufacturerPartyId")).isEqualTo(String.valueOf(d.manufacturer()));
        assertThat(get(lookups + "units" + query + "&equipmentAttributeDefinitionId=" + d.numeric(), read).body())
                .contains("EQ_BAR").doesNotContain("EQ_METRE");
        assertConfigured(get(lookups + "models" + query, token), 400);
        assertConfigured(get(lookups + "pipelines" + query + "&systemId=" + network.foreign(), token), 403);
        var create = equipmentBody(d, company);
        assertConfigured(post(EQUIPMENT + query, create, read), 403);
        assertConfigured(post(EQUIPMENT + query, equipmentBody(d, setup.companies().second()), token), 403);
        var id = acknowledged(post(EQUIPMENT + query, create, write), 201, 0);
        String row = EQUIPMENT + "/" + id;
        assertConfigured(get(row + "?companyId=" + setup.companies().second(), read), 403);
        assertConfigured(get(EQUIPMENT + "/999999999" + query, read), 403);
        assertConfigured(get(EQUIPMENT + query + "&afterId=01", read), 400);
        assertConfigured(post(EQUIPMENT + query, create, token), 409);
        var profile = "'name':'Verified pump','serialNumber':'Private serial','batchNumber':'Private batch','manufacturingDate':'2020-01-01'";
        assertConfigured(putOrganization(row + "/profile" + query, change(0, profile + ",'code':'NEW'"), token), 400);
        assertConfigured(putOrganization(row + "/profile" + query, change(0, profile + ",'equipmentModelId':'99'"), token), 400);
        acknowledged(putOrganization(row + "/profile" + query, change(0, profile), token), 200, 1);
        assertRegisterPage(EQUIPMENT + query + "&page=0&size=1&search=Private%20serial", read, id);
        assertRegisterBeyondLast(EQUIPMENT + query + "&page=1&size=1&search=Private%20serial", read);
        assertConfigured(get(EQUIPMENT + "?companyId=" + setup.companies().second() + "&page=0", read), 403);
        assertConfigured(get(EQUIPMENT + query + "&page=0&asOf=not-a-date", read), 400);
        assertConfigured(get(EQUIPMENT + query + "&page=0&installationState=UNKNOWN", read), 400);
        assertProblem(get(EQUIPMENT + query + "&page=0&installationState=INSTALLED", read), 403, "ACCESS_DENIED");
        assertProblem(get(EQUIPMENT + query + "&page=0&facilityId=" + network.station(), read), 403, "ACCESS_DENIED");
        String w15CandidateParams = "&candidateFacilityId=" + network.station() + "&availableFrom=2030-01-01";
        assertProblem(get(EQUIPMENT + query + "&page=0" + w15CandidateParams, read), 403, "ACCESS_DENIED");
        for (String invalid : List.of("&availableFrom=2030-01-01", "&candidateFacilityId=" + network.station(),
                "&candidateFacilityId=0&availableFrom=2030-01-01",
                "&candidateFacilityId=" + network.station() + "&availableFrom=bad",
                w15CandidateParams + "&asOf=2030-01-01",
                w15CandidateParams + "&installationState=UNINSTALLED",
                w15CandidateParams + "&facilityId=" + network.station()))
            assertConfigured(get(EQUIPMENT + query + "&page=0" + invalid, read), 400);
        assertConfigured(get(EQUIPMENT + query + w15CandidateParams, read), 400);
        acknowledged(putOrganization(row + "/ownership" + query, change(1, "'ownerOrganizationUnitId':'%d'", d.owner()), token), 200, 2);
        acknowledged(putOrganization(row + "/status" + query, change(2, "'assetStatusId':'%d'", d.next()), token), 200, 3);
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM T_30_02_10 WHERE F_01='STATUS_CHANGED' AND F_05=?", Long.class, id)).isOne();
        var eventTime = new TransactionTemplate(transactions).execute(tx -> entityManager.createQuery(
                "select e.occurredAt from AssetLifecycleEvent e where e.equipment.id = :id", Instant.class)
                .setParameter("id", Long.valueOf(id)).getSingleResult());
        var masterBefore = jdbc.queryForMap("SELECT * FROM T_30_02_05 WHERE F_00=?", id);
        var eventsBefore = jdbc.queryForList("SELECT * FROM T_30_02_10 WHERE F_05=?", id);
        var auditsBefore = jdbc.queryForObject("SELECT COUNT(*) FROM T_20_02_01", Long.class);
        var tooLate = eventTime.atOffset(ZoneOffset.UTC).toLocalDate().plusDays(1);
        assertConfigured(putOrganization(row + "/profile" + query,
                change(3, profile.replace("2020-01-01", tooLate.toString())), token), 409);
        assertThat(jdbc.queryForMap("SELECT * FROM T_30_02_05 WHERE F_00=?", id)).isEqualTo(masterBefore);
        assertThat(jdbc.queryForList("SELECT * FROM T_30_02_10 WHERE F_05=?", id)).isEqualTo(eventsBefore);
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM T_20_02_01", Long.class)).isEqualTo(auditsBefore);
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM T_30_02_07 WHERE F_07=?", Long.class, id)).isZero();
        String history = row + "/installations";
        var place = "'installationDate':'2021-01-01','facilityId':'%d'";
        assertConfigured(post(history + query, change(3, place, network.station()), token), 403);
        long installationRole = equipmentInstallationRole(admin, "EQ_INSTALL");
        seedEquipmentInstallationDelegation(setup.administrator(), company, installationRole);
        long installationGrant = responseId(post(alarmGrants(manager) + query,
                grantBody(installationRole, end.minusSeconds(60)), admin), 201);
        long installer = createAccount(company, "eq-installer");
        assertConfigured(post(alarmGrants(installer) + query,
                grantBody(installationRole, end.minusSeconds(60)), admin), 201);
        String installationOnly = login("eq-installer");
        assertConfigured(post(EQUIPMENT + query, create.replace("EQ_MASTER", "EQ_DENIED"), installationOnly), 403);
        assertConfigured(putOrganization(row + "/profile" + query, change(3, profile), installationOnly), 403);
        assertConfigured(post(history + query, change(3, place, network.foreignFacility()), token), 403);
        String install = acknowledged(post(history + query, change(3, place, network.station()), installationOnly), 201, 4);
        String composition = "/v1/workspace/network/assets/facility:" + network.station() + "/composition";
        assertThat(get(composition, admin).body()).contains("EQ_MASTER");
        String commission = history + "/" + install + "/commission" + query;
        assertConfigured(putOrganization(commission, change(4, "'commissioningDate':'2022-01-01'"), token), 409);
        String attrs = row + "/attributes";
        String text = "'equipmentAttributeDefinitionId':'%d','textValue':'Private text','effectiveFrom':'2021-01-01T00:00:00Z'";
        assertConfigured(post(attrs + query, change(4, text, d.wrong()), token), 403);
        assertConfigured(post(attrs + query, change(4, text, d.retired()), token), 409);
        assertConfigured(post(attrs + query, change(4, text, d.numeric()), token), 400);
        assertConfigured(post(attrs + query, change(4, pressureValue(d, d.incompatible())), token), 409);
        String pressure = pressureValue(d, d.unit());
        for (var invalid : List.of(pressure.replace("1234567890123.123456", "1e3"), pressure.replace("123456Z", "1234567Z"),
                pressure.replace("123456Z", "123456+00:00"), pressure.replace("'1234567890123.123456'", "3"),
                pressure + ",'booleanValue':false")) assertConfigured(post(attrs + query, change(4, invalid), token), 400);
        String number = acknowledged(post(attrs + query, change(4, pressure), token), 201, 5);
        assertConfigured(post(attrs + query, change(5, pressure), token), 409);
        String textId = acknowledged(post(attrs + query, change(5, text, d.text()), token), 201, 6);
        var bool = text.replace("'textValue':'Private text'", "'booleanValue':false");
        assertConfigured(post(attrs + query, change(6, bool.replace("false", "'false'"), d.flag()), token), 400);
        acknowledged(post(attrs + query, change(6, bool, d.flag()), token), 201, 7);
        var date = text.replace("'textValue':'Private text'", "'dateValue':'2020-05-01'");
        acknowledged(post(attrs + query, change(7, date, d.date()), token), 201, 8);
        assertThat(get(attrs + query, read).body()).contains("1234567890123.123456", "2020-01-01T00:00:00.123456Z",
                "\"booleanValue\":false", "2020-05-01", "Private text");
        acknowledged(putOrganization(commission, change(8, "'commissioningDate':'2022-01-01'"), token), 200, 9);
        String successor = acknowledged(post(attrs + "/" + number + "/supersede" + query, successor(9, d.unit()), token), 201, 10);
        assertThat(successor).isNotEqualTo(number);
        var retained = get(attrs + query + "&equipmentAttributeDefinitionId=" + d.numeric(), read);
        assertThat(JsonPath.<String>read(retained.body(), "$.items[0].effectiveTo")).isEqualTo("2023-01-01T00:00:00Z");
        assertConfigured(putOrganization(attrs + "/" + successor + "/end" + query,
                change(10, "'effectiveTo':'2024-01-01T00:00:00Z'"), token), 409);
        assertConfigured(post(history + query, change(10, place, network.station()), token), 409);
        acknowledged(putOrganization(history + "/" + install + "/remove" + query,
                change(10, "'removalDate':'2024-01-01'"), token), 200, 11);
        assertThat(get(composition, admin).body()).doesNotContain("EQ_MASTER");
        String path = "'systemId':'%d','pipelineId':'%d','pipelineSegmentId':'%d'";
        String dates = "'installationDate':'2024-01-01','removalDate':'2024-02-01',";
        assertConfigured(post(history + query, change(11, dates + path, network.empty(), d.pipe(), d.segment()), token), 403);
        assertConfigured(post(history + query, change(11, dates + path + ",'facilityId':'%d'", network.selected(),
                d.pipe(), d.segment(), network.pageIds().getFirst()), token), 409);
        acknowledged(post(history + query, change(11, dates + path, network.selected(), d.pipe(), d.segment()), token), 201, 12);
        var historyPage = get(history + query, read);
        assertThat(JsonPath.<Boolean>read(historyPage.body(), "$.items[1].revisionBlocked")).isTrue();
        assertThat(JsonPath.<Object>read(historyPage.body(), "$.items[1].facilityId")).isNull();
        acknowledged(post(history + query, change(12, "'installationDate':'2024-02-01','removalDate':'2024-03-01',"
                + path + ",'facilityId':'%d'", network.selected(), d.pipe(), d.segment(), network.station()), token), 201, 13);
        assertThat(jdbc.queryForObject("SELECT A_01 FROM T_30_01_06 WHERE F_00=?", Long.class, network.selected())).isZero();
        acknowledged(putOrganization(row + "/lifecycle" + query,
                change(13, "'decommissioningDate':'2025-01-01','retirementDate':'2025-02-01'"), token), 200, 14);
        acknowledged(putOrganization(attrs + "/" + successor + "/end" + query,
                change(14, "'effectiveTo':'2024-01-01T00:00:00Z'"), token), 200, 15);
        assertThat(get(composition, admin).body()).doesNotContain("EQ_MASTER");
        assertThat(get(row + query, read).body()).contains("EQ_MASTER", "Verified pump", "EQ_MODEL", "2025-02-01");
        acknowledged(putOrganization(attrs + "/" + textId + "/end" + query,
                change(15, "'effectiveTo':'2024-01-01T00:00:00Z'"), token), 200, 16);
        assertThat(jdbc.queryForObject("SELECT A_01 FROM T_30_02_05 WHERE F_00=?", Long.class, id)).isEqualTo(16);
        assertThat(jdbc.queryForObject("SELECT F_02 FROM T_30_02_09 WHERE F_00=?", String.class, textId)).isEqualTo("Private text");
        assertEquipmentAuditDelta("equipment.installation.commission", "EquipmentInstallation", install,
                "commissioningDate", "2022-01-01");
        assertEquipmentAuditDelta("equipment.installation.remove", "EquipmentInstallation", install,
                "removalDate", "2024-01-01");
        assertEquipmentAuditDelta("equipment.attribute.end", "EquipmentAttributeValue", successor,
                "effectiveTo", "2024-01-01T00:00:00Z");
        assertEquipmentAuditDelta("equipment.attribute.end", "EquipmentAttributeValue", textId,
                "effectiveTo", "2024-01-01T00:00:00Z");
        assertThat(jdbc.queryForList("""
                SELECT CONCAT(f.F_01, '=', f.F_03) FROM T_20_02_02 f JOIN T_20_02_01 e ON e.F_00=f.F_05
                WHERE e.F_02='equipment.attribute.supersede' AND e.F_05='EquipmentAttributeValue'
                AND e.F_06=? AND f.F_02 IS NULL AND f.F_04=FALSE
                AND f.F_01 IN ('previousValueId','previousEffectiveTo','effectiveFrom')
                """, String.class, successor)).containsExactlyInAnyOrder("previousValueId=" + number,
                        "previousEffectiveTo=2023-01-01T00:00:00Z", "effectiveFrom=2023-01-01T00:00:00Z");
        assertThat(new BigDecimal(jdbc.queryForObject("""
                SELECT f.F_03 FROM T_20_02_02 f JOIN T_20_02_01 e ON e.F_00=f.F_05
                WHERE e.F_02='equipment.attribute.supersede' AND e.F_05='EquipmentAttributeValue' AND e.F_06=?
                AND f.F_01='numericValue' AND f.F_02 IS NULL AND f.F_04=FALSE
                """, String.class, successor))).isEqualByComparingTo("4.25");
        assertThat(jdbc.queryForObject("""
                SELECT COUNT(*) FROM T_20_02_02 f JOIN T_20_02_01 e ON e.F_00=f.F_05
                WHERE e.F_02='equipment.attribute.create' AND e.F_05='EquipmentAttributeValue' AND e.F_06=?
                AND f.F_01='textValue' AND f.F_04=TRUE AND f.F_02 IS NULL AND f.F_03 IS NULL
                """, Long.class, textId)).isOne();
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM T_20_02_01 WHERE F_02 LIKE 'equipment.%'", Long.class)).isEqualTo(17);
        assertThat(jdbc.queryForObject("""
                SELECT COUNT(DISTINCT f.F_01) FROM T_20_02_02 f JOIN T_20_02_01 e ON e.F_00=f.F_05
                WHERE e.F_02 LIKE 'equipment.%' AND f.F_01 IN ('serialNumber','batchNumber','textValue')
                AND f.F_04=TRUE AND f.F_02 IS NULL AND f.F_03 IS NULL
                """, Long.class)).isEqualTo(3);
        assertConfigured(post(alarmGrants(manager) + "/" + installationGrant + "/revoke" + query, "", admin), 204);
        assertConfigured(post(history + query, change(16, place, network.station()), token), 403);
        var api = client.send(HttpRequest.newBuilder(uri("/api-docs")).timeout(Duration.ofSeconds(60))
                .header("Authorization", "Bearer " + token).GET().build(), HttpResponse.BodyHandlers.ofString());
        assertThat(api.statusCode()).isEqualTo(200);
        assertThat(JsonPath.<Map<String, Object>>read(api.body(), "$.components.schemas.EquipmentCommandResult.properties"))
                .containsOnlyKeys("equipmentId", "version", "resourceId");
        String base = EQUIPMENT + "/{equipmentId}";
        String installation = base + "/installations/{installationId}";
        String attribute = base + "/attributes/{valueId}";
        for (var contract : Map.of(EQUIPMENT, List.of("post", "EquipmentCreate", "201", "EquipmentCommandResult"),
                base + "/installations", List.of("post", "InstallationCreate", "201", "EquipmentCommandResult"),
                installation + "/commission", List.of("put", "InstallationCommission", "200", "EquipmentCommandResult"),
                installation + "/remove", List.of("put", "InstallationRemove", "200", "EquipmentCommandResult"),
                base + "/attributes", List.of("post", "AttributeCreate", "201", "EquipmentCommandResult"),
                attribute + "/supersede", List.of("post", "AttributeSupersede", "201", "EquipmentCommandResult"),
                attribute + "/end", List.of("put", "AttributeEnd", "200", "EquipmentCommandResult"),
                "/v1/identity/users/{userId}/role-grants/equipment-manager-initialize",
                List.of("post", "InitializeEquipmentManagerRequest", "201", "EquipmentManagerAppointmentResponse")).entrySet()) {
            var expected = contract.getValue();
            String op = "$.paths['" + contract.getKey() + "']." + expected.getFirst();
            assertThat(JsonPath.<String>read(api.body(), op + ".requestBody.content['application/json'].schema['$ref']"))
                    .endsWith("/" + expected.get(1));
            assertThat(JsonPath.<Map<String, Object>>read(api.body(), op + ".responses['" + expected.get(2) + "'].content"))
                    .values().anySatisfy(schema -> assertThat(schema.toString()).contains("#/components/schemas/" + expected.getLast()));
        }
        assertThat(JsonPath.<Map<String, Object>>read(api.body(), "$.paths['/v1/equipment'].get.responses['200']"))
                .asString().contains("EquipmentPage", "EquipmentRegisterPage");
        // Independent placement permissions: preserve the equipment-only denial above.
        String register = EQUIPMENT + query + "&page=0&size=1&search=EQ_MASTER";
        var hidden = get(register + "&asOf=2021-01-01", read);
        assertConfigured(hidden, 200);
        assertThat(JsonPath.<Object>read(hidden.body(), "$.content[0].installationFacility")).isNull();
        new TransactionTemplate(transactions).executeWithoutResult(tx -> {
            var actor = entityManager.find(User.class, setup.administrator());
            var subject = entityManager.find(User.class, reader);
            var scope = AuthorizationScope.global(company);
            var from = Instant.now().truncatedTo(java.time.temporal.ChronoUnit.SECONDS).minusSeconds(10);
            grant(subject, role("EQ_REGISTER_F", permission("facility.read")), scope, from, null, actor);
        });
        assertProblem(get(register + "&installationState=INSTALLED&asOf=2021-01-01", read), 403, "ACCESS_DENIED");
        assertProblem(get(register + w15CandidateParams, read), 403, "ACCESS_DENIED");
        new TransactionTemplate(transactions).executeWithoutResult(tx -> {
            var actor = entityManager.find(User.class, setup.administrator());
            var subject = entityManager.find(User.class, reader);
            grant(subject, role("EQ_REGISTER_T", permission("topology.read")), AuthorizationScope.global(company),
                    Instant.now().truncatedTo(java.time.temporal.ChronoUnit.SECONDS).minusSeconds(10), null, actor);
        });
        assertRegisterPage(register + "&installationState=UNINSTALLED&asOf=2020-12-31", read, id);
        String facilityFilter = register + "&installationState=INSTALLED&asOf=2021-01-01&facilityId=" + network.station();
        assertRegisterPage(facilityFilter, read, id);
        var visible = get(facilityFilter, read);
        assertThat(JsonPath.<String>read(visible.body(), "$.content[0].installationFacility.id"))
                .isEqualTo(String.valueOf(network.station()));
        assertThat(JsonPath.<String>read(visible.body(), "$.content[0].asOf")).isEqualTo("2021-01-01");
        // At the Facility removal boundary a segment-only placement begins.
        assertRegisterPage(register + "&installationState=INSTALLED&asOf=2024-01-01", read, id);
        var segmentOnly = get(register + "&installationState=INSTALLED&asOf=2024-01-01", read);
        assertConfigured(segmentOnly, 200);
        assertThat(JsonPath.<Object>read(segmentOnly.body(), "$.content[0].installationFacility")).isNull();
        for (String filter : List.of("&facilityId=" + network.station() + "&asOf=2024-01-01",
                "&installationState=UNINSTALLED&asOf=2024-01-01",
                "&installationState=INSTALLED&asOf=2024-03-01")) {
            var empty = get(register + filter, read);
            assertConfigured(empty, 200);
            assertThat(JsonPath.<List<Object>>read(empty.body(), "$.content")).isEmpty();
            assertThat(JsonPath.<Number>read(empty.body(), "$.totalElements").longValue()).isZero();
        }
        assertRegisterPage(register + "&installationState=UNINSTALLED&asOf=2024-03-01", read, id);
        assertProblem(get(register + "&facilityId=" + network.foreignFacility(), read), 403, "ACCESS_DENIED");
        // Synthetic ownership drift: an existing effective placement becomes hidden.
        Long previousHostOwner = new TransactionTemplate(transactions).execute(tx -> {
            var host = entityManager.find(Facility.class, network.station());
            var previous = host.getOwnerOrganizationUnitId();
            host.correctOwnership(entityManager.find(Facility.class, network.foreignFacility()).getOwnerOrganizationUnitId());
            return previous;
        });
        try {
            var concealed = get(register + "&asOf=2021-01-01", read);
            assertConfigured(concealed, 200);
            assertThat(JsonPath.<Object>read(concealed.body(), "$.content[0].installationFacility")).isNull();
            for (String stateFilter : List.of("INSTALLED", "UNINSTALLED")) {
                var denied = get(register + "&installationState=" + stateFilter + "&asOf=2021-01-01", read);
                assertProblem(denied, 403, "ACCESS_DENIED");
                assertThat(denied.body()).doesNotContain("totalElements", "installationFacility");
            }
        } finally {
            new TransactionTemplate(transactions).executeWithoutResult(tx ->
                    entityManager.find(Facility.class, network.station()).correctOwnership(previousHostOwner));
        }
        assertRegisterPage(facilityFilter, read, id);

        // More than one 50-ID batch at the same effective date; fixtures are isolated to this test.
        long lastBulkSegment = new TransactionTemplate(transactions).execute(tx -> {
            var source = entityManager.find(Equipment.class, Long.valueOf(id));
            var originalLine = entityManager.find(Pipeline.class, d.pipe());
            var bulkLine = new Pipeline("B06_BULK_LINE", "Batch test pipeline", "DN500", null,
                    BigDecimal.valueOf(51), null, null, null, null, null, null, null,
                    null, null, null, null, null, originalLine.getOwnerOrganizationUnitId(), null, null,
                    originalLine.getPipelineSystem(), originalLine.getPipelineType(), originalLine.getOperationalStatus());
            entityManager.persist(bulkLine);
            long last = 0;
            for (int i = 0; i < 51; i++) {
                var segment = routeSegment("B06_BULK_SEG_" + i, bulkLine, i, i + 1, null, null);
                var asset = new Equipment("B06_BULK_EQ_" + i, "Batch test equipment", null, null,
                        null, null, null, source.getOwnerOrganizationUnitId(), source.getEquipmentModel(), source.getAssetStatus());
                entityManager.persist(asset);
                entityManager.persist(new EquipmentInstallation(LocalDate.parse("2024-01-01"), null, null,
                        segment.getId(), null, null, asset, null));
                last = segment.getId();
            }
            return last;
        });
        var statistics = entityManager.getEntityManagerFactory().unwrap(org.hibernate.SessionFactory.class).getStatistics();
        boolean previousStatistics = statistics.isStatisticsEnabled();
        statistics.setStatisticsEnabled(true);
        try {
            long before = bulkPlacementQueryCount(statistics);
            assertRegisterPage(register + "&installationState=INSTALLED&asOf=2024-01-01", read, id);
            assertThat(bulkPlacementQueryCount(statistics) - before).isEqualTo(2);
            long unitsBefore = registerQueryCount(statistics, "select u from OrganizationUnit u where u.id in :ids");
            long partiesBefore = registerQueryCount(statistics, "select p from Party p where p.id in :ids");
            var bulkPage = get(EQUIPMENT + query + "&page=0&size=100&search=B06_BULK_EQ"
                    + "&installationState=INSTALLED&asOf=2024-01-01", read);
            assertConfigured(bulkPage, 200);
            assertThat(JsonPath.<Number>read(bulkPage.body(), "$.totalElements").longValue()).isEqualTo(51);
            assertThat(JsonPath.<List<Object>>read(bulkPage.body(), "$.content")).hasSize(51);
            assertThat(registerQueryCount(statistics, "select u from OrganizationUnit u where u.id in :ids") - unitsBefore)
                    .isEqualTo(1);
            assertThat(registerQueryCount(statistics, "select p from Party p where p.id in :ids") - partiesBefore)
                    .isEqualTo(1);
        } finally {
            statistics.setStatisticsEnabled(previousStatistics);
        }
        new TransactionTemplate(transactions).executeWithoutResult(tx ->
                entityManager.find(PipelineSegment.class, lastBulkSegment).assignManager(setup.companies().second()));
        try {
            var denied = get(register + "&installationState=INSTALLED&asOf=2024-01-01", read);
            assertProblem(denied, 403, "ACCESS_DENIED");
            assertThat(denied.body()).doesNotContain("totalElements", "installationFacility");
        } finally {
            new TransactionTemplate(transactions).executeWithoutResult(tx ->
                    entityManager.find(PipelineSegment.class, lastBulkSegment).assignManager(null));
        }
        assertRegisterPage(register + "&installationState=INSTALLED&asOf=2024-01-01", read, id);


        var registerEquipment = new ArrayList<RegisterFixtureRow>();
        var equipmentFilters = new HashMap<String, Long>();
        new TransactionTemplate(transactions).executeWithoutResult(tx -> {
            var reference = entityManager.find(Equipment.class, Long.valueOf(id));
            for (int i = 0; i < 5; i++) {
                boolean foreign = i == 3;
                boolean wildcardDecoy = i == 4;
                String code = wildcardDecoy ? "B07XEQ_DECOY" : "B07_EQ_" + List.of("C", "A", "B", "FOREIGN").get(i);
                String name = i == 0 ? "Zulu" : "Alpha";
                String serial = i == 0 ? "B07-Z" : "B07-A";
                var record = new Equipment(code, name, serial, null, null, null, null,
                        foreign ? setup.companies().second() : reference.getOwnerOrganizationUnitId(),
                        reference.getEquipmentModel(), reference.getAssetStatus());
                entityManager.persist(record);
                if (!foreign && !wildcardDecoy) registerEquipment.add(new RegisterFixtureRow(record.getId(), code, name, null, serial));
            }
            equipmentFilters.put("ownerId", reference.getOwnerOrganizationUnitId());
            equipmentFilters.put("equipmentTypeId", reference.getEquipmentType().getId());
            equipmentFilters.put("modelId", reference.getEquipmentModel().getId());
            equipmentFilters.put("manufacturerId", reference.getManufacturerPartyId());
            equipmentFilters.put("statusId", reference.getAssetStatus().getId());
        });
        assertRegisterCoverage(EQUIPMENT + query, "B07_EQ_", read, write, registerEquipment,
                List.of("code", "name", "serialNumber", "id"), equipmentFilters, setup.companies().second(), true);
        String placementCatalog = facilityFilter;
        for (var filter : equipmentFilters.entrySet())
            placementCatalog += "&" + filter.getKey() + "=" + filter.getValue();
        assertRegisterPage(placementCatalog, read, id);
        var uninstalledOrder = registerExpectedOrder(registerEquipment, "code", false);
        String equipmentFixturePage = EQUIPMENT + query + "&page=0&search=B07_EQ_";
        assertRegisterSlice(equipmentFixturePage + "&asOf=2024-01-01&installationState=UNINSTALLED",
                read, uninstalledOrder, 0, 25);
        assertRegisterSlice(equipmentFixturePage + "&asOf=2024-01-01&installationState=INSTALLED",
                read, List.of(), 0, 25);
        assertRegisterSlice(equipmentFixturePage + "&asOf=2024-01-01&facilityId=" + network.station()
                + "&installationState=INSTALLED", read, List.of(), 0, 25);
        assertRegisterDenied(equipmentFixturePage + "&facilityId=" + network.foreignFacility()
                + "&asOf=2024-01-01", read);
        assertRegisterOpenApi(api.body(), EQUIPMENT, "EquipmentRegisterPage", "EquipmentRegisterEntry",
                List.of("ownerId", "equipmentTypeId", "modelId", "manufacturerId", "statusId",
                        "facilityId", "installationState", "asOf", "candidateFacilityId", "availableFrom"),
                List.of("id", "code", "name", "serialNumber", "equipmentType", "model", "modelNumber",
                        "manufacturer", "assetStatus", "ownerOrganizationUnit", "installationFacility", "asOf"), true);
        var r2EquipmentIds = new ArrayList<String>();
        new TransactionTemplate(transactions).executeWithoutResult(tx -> {
            var reference = entityManager.find(Equipment.class, Long.valueOf(id));
            var typeZ = new EquipmentType("R2_EQ_TYPE_Z", null, null, "Alpha", true);
            var typeA = new EquipmentType("R2_EQ_TYPE_A", null, null, "Zulu", true);
            var statusZ = new AssetStatus("R2_EQ_STATUS_Z", null, null, "Alpha", true);
            var statusA = new AssetStatus("R2_EQ_STATUS_A", null, null, "Zulu", true);
            for (Object ref : List.of(typeZ, typeA, statusZ, statusA)) entityManager.persist(ref);
            var modelZ = new EquipmentModel("R2_MODEL_Z", "R2 model", "R2-Z", null,
                    reference.getManufacturerPartyId(), typeZ);
            var modelA = new EquipmentModel("R2_MODEL_A", "R2 model", "R2-A", null,
                    reference.getManufacturerPartyId(), typeA);
            entityManager.persist(modelZ);
            entityManager.persist(modelA);
            for (int i = 0; i < 3; i++) {
                var equipmentRow = new Equipment("R2_SORT_EQ_" + i, "R2 equipment", "R2-SERIAL-" + i,
                        null, null, null, null, reference.getOwnerOrganizationUnitId(),
                        i == 0 ? modelZ : modelA, i == 1 ? statusZ : statusA);
                entityManager.persist(equipmentRow);
                r2EquipmentIds.add(Long.toString(equipmentRow.getId()));
            }
        });
        String r2Equipment = EQUIPMENT + query + "&search=R2_SORT_EQ_";
        assertR2ReferenceSort(r2Equipment, read, "type", r2EquipmentIds, List.of(1, 2, 0), List.of(0, 1, 2));
        assertR2ReferenceSort(r2Equipment + "&installationState=UNINSTALLED&asOf=2024-01-01",
                read, "status", r2EquipmentIds, List.of(0, 2, 1), List.of(1, 0, 2));
        // The candidate query evaluates the entire open-ended interval, not only its first day.
        var candidateIds = new LinkedHashMap<String, String>();
        var startCandidate = LocalDate.parse("2030-01-01");
        new TransactionTemplate(transactions).executeWithoutResult(tx -> {
            var reference = entityManager.find(Equipment.class, Long.valueOf(id));
            var kind = new EquipmentType("W15_KIND", "W15_AR_KIND", "W15_FR_KIND", "W15_EN_KIND", true);
            entityManager.persist(kind);
            var candidateModel = new EquipmentModel("W15_MCODE", "W15 model label", "W15_MNUMBER", null,
                    reference.getManufacturerPartyId(), kind);
            entityManager.persist(candidateModel);
            var target = entityManager.find(Facility.class, network.station());
            for (String suffix : List.of("A", "B", "C", "D", "E", "F", "G", "H")) {
                var candidateRow = new Equipment("W15_CANDIDATE_" + suffix, "W15 duplicate name",
                        "W15_SERIAL_" + suffix, null,
                        suffix.equals("D") ? startCandidate.plusDays(1) : null,
                        suffix.equals("E") ? startCandidate.plusYears(1) : null, null,
                        reference.getOwnerOrganizationUnitId(), candidateModel, reference.getAssetStatus());
                entityManager.persist(candidateRow);
                candidateIds.put(suffix, candidateRow.getId().toString());
                if (suffix.equals("B")) entityManager.persist(new EquipmentInstallation(startCandidate.plusMonths(1),
                        null, startCandidate.plusMonths(2), null, null, null, candidateRow, target));
                if (suffix.equals("C")) entityManager.persist(new EquipmentInstallation(startCandidate.minusMonths(1),
                        null, startCandidate, null, null, null, candidateRow, target));
                if (suffix.equals("F")) entityManager.persist(new EquipmentInstallation(startCandidate.minusMonths(1),
                        null, null, d.segment(), null, null, candidateRow, null));
                if (suffix.equals("H")) entityManager.persist(new EquipmentInstallation(startCandidate.plusMonths(1),
                        null, null, d.segment(), null, null, candidateRow, null));
            }
        });
        var eligible = List.of(candidateIds.get("A"), candidateIds.get("C"), candidateIds.get("G"));
        String candidateSearch = EQUIPMENT + query + "&search=W15_CANDIDATE_" + w15CandidateParams;
        for (int pageIndex = 0; pageIndex < 4; pageIndex++)
            assertRegisterSlice(candidateSearch + "&size=1&page=" + pageIndex, read, eligible, pageIndex, 1);
        for (String searchTerm : List.of("W15_KIND", "W15_AR_KIND", "W15_FR_KIND", "W15_EN_KIND",
                "W15_MCODE", "W15%20model%20label", "W15_MNUMBER", "W15%20duplicate%20name"))
            assertRegisterSlice(EQUIPMENT + query + "&page=0&search=" + searchTerm + w15CandidateParams,
                    read, eligible, 0, 25);
        assertRegisterPage(EQUIPMENT + query + "&page=0&size=1&search=W15_SERIAL_C" + w15CandidateParams,
                read, candidateIds.get("C"));
        var dateCandidate = get(candidateSearch + "&page=0", read);
        assertConfigured(dateCandidate, 200);
        assertThat(JsonPath.<List<String>>read(dateCandidate.body(), "$.content[*].asOf"))
                .containsOnly("2030-01-01");
        assertThat(JsonPath.<List<String>>read(dateCandidate.body(), "$.content[*].modelNumber"))
                .containsOnly("W15_MNUMBER");
        for (String future : List.of("B", "H")) {
            assertRegisterPage(EQUIPMENT + query + "&page=0&size=1&search=W15_CANDIDATE_" + future
                    + "&installationState=UNINSTALLED&asOf=2030-01-01", read, candidateIds.get(future));
            assertRegisterSlice(EQUIPMENT + query + "&page=0&search=W15_CANDIDATE_" + future + w15CandidateParams,
                    read, List.of(), 0, 25);
        }
        assertRegisterDenied(EQUIPMENT + "?companyId=" + setup.companies().second()
                + "&page=0" + w15CandidateParams, read);
        assertRegisterDenied(candidateSearch.replace("candidateFacilityId=" + network.station(),
                "candidateFacilityId=" + network.foreignFacility()) + "&page=0", read);
        assertConfigured(get(candidateSearch.replace("candidateFacilityId=" + network.station(),
                "candidateFacilityId=" + network.retiredFacility()) + "&page=0", read), 409);
        // Selection is advisory: the original command rejects an overlapping future placement.
        String candidatePlace = "'installationDate':'2030-01-01','facilityId':'%d'";
        String futureConflict = EQUIPMENT + "/" + candidateIds.get("B") + "/installations" + query;
        assertConfigured(post(futureConflict, change(0, candidatePlace, network.station()), installationOnly), 409);
        String admittedEquipment = EQUIPMENT + "/" + candidateIds.get("A");
        String candidateWrite = admittedEquipment + "/installations" + query;
        String newInstallation = acknowledged(post(candidateWrite, change(0, candidatePlace, network.station()),
                installationOnly), 201, 1);
        assertConfigured(post(candidateWrite, change(0, candidatePlace, network.station()), installationOnly), 409);
        assertRegisterSlice(candidateSearch + "&page=0", read, List.of(candidateIds.get("C"), candidateIds.get("G")), 0, 25);
        var candidateDetail = get(admittedEquipment + query, read);
        assertConfigured(candidateDetail, 200);
        assertThat(JsonPath.<String>read(candidateDetail.body(), "$.version")).isEqualTo("1");
        var candidateComposition = get(FACILITIES + "/" + network.station() + "/equipment" + query
                + "&asOfDate=2030-01-01", read);
        assertConfigured(candidateComposition, 200);
        assertThat(JsonPath.<List<Map<String, Object>>>read(candidateComposition.body(), "$.items"))
                .anySatisfy(entry -> {
                    assertThat(entry.get("equipmentId")).isEqualTo(candidateIds.get("A"));
                    assertThat(entry.get("equipmentVersion")).isEqualTo("1");
                    assertThat(entry.get("installationId")).isEqualTo(newInstallation);
                });
        // A hidden future host cannot be inferred from the candidate count or row.
        new TransactionTemplate(transactions).executeWithoutResult(tx -> {
            var concealedEquipment = entityManager.find(Equipment.class, Long.valueOf(candidateIds.get("G")));
            var concealedFacility = entityManager.find(Facility.class, network.foreignFacility());
            entityManager.persist(new EquipmentInstallation(startCandidate.plusMonths(1), null, null,
                    null, null, null, concealedEquipment, concealedFacility));
        });
        assertRegisterPage(EQUIPMENT + query + "&page=0&size=1&search=W15_CANDIDATE_G"
                + "&installationState=UNINSTALLED&asOf=2030-01-01", read, candidateIds.get("G"));
        var candidateDenied = get(candidateSearch + "&page=0", read);
        assertProblem(candidateDenied, 403, "ACCESS_DENIED");
        assertThat(candidateDenied.body()).doesNotContain("totalElements", "installationFacility", "W15_CANDIDATE_G");
        assertConfigured(post(alarmGrants(reader) + "/" + grant + "/revoke" + query, "", admin), 204);
        assertProblem(get(row + query, read), 403, "ACCESS_DENIED");
        assertProblem(get(register + "&installationState=INSTALLED&asOf=2021-01-01", read), 403, "ACCESS_DENIED");
        assertRegisterDenied(EQUIPMENT + query + "&page=0", read);
    }

    private static long bulkPlacementQueryCount(org.hibernate.stat.Statistics statistics) {
        return registerQueryCount(statistics, "select s.id from PipelineSegment s join s.pipeline p join p.pipelineSystem sys");
    }

    private static long registerQueryCount(org.hibernate.stat.Statistics statistics, String hql) {
        return java.util.Arrays.stream(statistics.getQueries()).filter(q -> q.contains(hql))
                .mapToLong(q -> statistics.getQueryStatistics(q).getExecutionCount()).sum();
    }

    @Test
    void protectsPhysicalConfigurationAndEquipmentPorts() throws Exception {
        var setup = mapCuratorSetup();
        long company = setup.companies().first();
        String query = "?companyId=" + company;
        String foreignQuery = "?companyId=" + setup.companies().second();
        String admin = setup.token();
        long manager = createAccount(company, "physical-manager");
        long reader = createAccount(company, "physical-reader");
        long facilityOnly = createAccount(company, "physical-facility");
        long equipmentOnly = createAccount(company, "physical-equipment");
        var network = createNetworkFixture(setup.companies(), setup.administrator(), reader, true);
        long fr = facilityRole(admin, "PHYS_F_READ", "read");
        long fw = facilityRole(admin, "PHYS_F_WRITE", "manage");
        long er = equipmentRole(admin, "PHYS_E_READ", "read");
        long ew = equipmentRole(admin, "PHYS_E_WRITE", "manage");
        String fields = "'readRoleId':%d,'manageRoleId':%d";
        assertConfigured(post(appointFacility(manager, query), networkBody(fields, fr, fw), admin), 201);
        assertConfigured(post(appointEquipment(manager, query), networkBody(fields, er, ew), admin), 201);
        long identity = jdbc.queryForObject("SELECT F_00 FROM T_10_01_04 WHERE F_01='IDENTITY_ADMIN'", Long.class);
        Instant end = Instant.now().truncatedTo(java.time.temporal.ChronoUnit.SECONDS).plusSeconds(1800);
        long temporary = responseId(post(alarmGrants(manager) + query, grantBody(identity, end), admin), 201);
        String token = login("physical-manager");
        for (long user : List.of(reader, facilityOnly))
            assertConfigured(post(alarmGrants(user) + query, grantBody(fr, end.minusSeconds(60)), token), 201);
        for (long user : List.of(reader, equipmentOnly))
            assertConfigured(post(alarmGrants(user) + query, grantBody(er, end.minusSeconds(60)), token), 201);
        assertConfigured(post(alarmGrants(manager) + "/" + temporary + "/revoke" + query, "", admin), 204);
        long ir = equipmentInstallationRole(admin, "PHYS_INSTALL");
        seedEquipmentInstallationDelegation(setup.administrator(), company, ir);
        assertConfigured(post(alarmGrants(manager) + query, grantBody(ir, end), admin), 201);
        String read = login("physical-reader");
        String fOnly = login("physical-facility");
        String eOnly = login("physical-equipment");
        var data = equipmentData(setup.companies(), network, network.selected());
        String equipmentId = acknowledged(post(EQUIPMENT + query, equipmentBody(data, company), token), 201, 0);
        String row = EQUIPMENT + "/" + equipmentId;
        String installation = acknowledged(post(row + "/installations" + query,
                change(0, "'installationDate':'2021-01-01','facilityId':'%d'", network.station()), token), 201, 1);
        String ports = row + "/ports";
        String config = FACILITIES + "/" + network.station() + "/configuration";
        String history = config + "/revisions";
        String portBody = change(1, "'code':'SUCTION','direction':'INLET','compatibilityKey':'GAS','required':false");
        String replacement = change(0, "'installationIds':['%s'],'hydraulic':[],'mechanical':[]", installation);
        for (String path : List.of(config, history, history + "/1", ports))
            assertProblem(get(path + query, null), 401, "AUTHENTICATION_REQUIRED");
        assertProblem(post(ports + query, portBody, null), 401, "AUTHENTICATION_REQUIRED");
        assertProblem(client.send(HttpRequest.newBuilder(uri(config + query)).timeout(Duration.ofSeconds(20))
                .header("Content-Type", "application/json").PUT(HttpRequest.BodyPublishers.ofString(replacement)).build(),
                HttpResponse.BodyHandlers.ofString()), 401, "AUTHENTICATION_REQUIRED");
        for (String restricted : List.of(fOnly, eOnly)) {
            for (String path : List.of(config, history, history + "/1"))
                assertProblem(get(path + query, restricted), 403, "ACCESS_DENIED");
            assertConfigured(putOrganization(config + query, replacement, restricted), 403);
        }
        assertConfigured(get(ports + query, fOnly), 403);
        assertConfigured(get(ports + query, eOnly), 200);
        assertConfigured(post(ports + query, portBody, read), 403);
        assertConfigured(post(ports + query, portBody, eOnly), 403);
        assertConfigured(putOrganization(config + query, replacement, read), 403);
        assertConfigured(get(config + query, read), 200);
        assertConfigured(get(config + foreignQuery, read), 403);
        assertConfigured(get(ports + foreignQuery, read), 403);
        assertConfigured(post(ports + foreignQuery, portBody, token), 403);
        assertConfigured(putOrganization(config + foreignQuery, replacement, token), 403);
        assertConfigured(get(FACILITIES + "/" + network.foreignFacility() + "/configuration" + query, read), 403);
        acknowledged(post(ports + query, portBody, token), 201, 2);
        var saved = putOrganization(config + query, replacement, token);
        assertConfigured(saved, 200);
        String revision = JsonPath.read(saved.body(), "$.revisionId");
        String version = JsonPath.read(saved.body(), "$.version");
        assertConfigured(get(history + query, read), 200);
        assertConfigured(get(history + "/" + revision + query, read), 200);
        assertConfigured(get(history + "/" + revision + foreignQuery, read), 403);
        assertConfigured(putOrganization(config + query,
                change(Integer.parseInt(version), "'installationIds':[],'hydraulic':[],'mechanical':[]"), token), 200);
        // Synthetic scope change after clearance: history must still authorize every captured member.
        jdbc.update("UPDATE T_30_02_05 SET F_08=? WHERE F_00=?", setup.companies().second(), Long.valueOf(equipmentId));
        assertConfigured(get(config + query, read), 200);
        assertConfigured(get(ports + query, read), 403);
        assertConfigured(get(history + query, read), 403);
        assertConfigured(get(history + "/" + revision + query, read), 403);
        var api = get("/api-docs", token);
        assertConfigured(api, 200);
        String base = "/v1/facilities/{facilityId}/configuration";
        for (String path : List.of(base, base + "/revisions", base + "/revisions/{revisionId}",
                "/v1/equipment/{equipmentId}/ports"))
            assertThat(JsonPath.<Map<String, Object>>read(api.body(), "$.paths['" + path + "'].get.responses"))
                    .containsKey("200");
        assertThat(JsonPath.<Map<String, Object>>read(api.body(), "$.paths['" + base + "'].put.responses")).containsKey("200");
        assertThat(JsonPath.<Map<String, Object>>read(api.body(), "$.paths['/v1/equipment/{equipmentId}/ports'].post.responses"))
                .containsKey("201");
    }

    @Test
    void serializesEquipmentAppointmentsPlacementsAndRollsBackFailedChanges() throws Exception {
        var setup = mapCuratorSetup();
        long company = setup.companies().first();
        String query = "?companyId=" + company;
        String admin = setup.token();
        long a = createAccount(company, "facility-a");
        long b = createAccount(company, "facility-b");
        long other = createAccount(setup.companies().second(), "facility-other");
        long view = equipmentRole(admin, "EQ_READ", "read");
        long edit = equipmentRole(admin, "EQ_MANAGE", "manage");
        long mixed = equipmentRole(admin, "EQ_MIXED", "read", "manage");
        String fields = "'readRoleId':%d,'manageRoleId':%d";
        String pair = networkBody(fields, view, edit);
        String first = appointEquipment(a, query);
        String second = appointEquipment(b, query);
        assertConfigured(post(first, networkBody(fields, view, view), admin), 409);
        assertConfigured(post(first, networkBody(fields, mixed, edit), admin), 409);
        assertProblem(post(appointEquipment(setup.administrator(), query), pair, admin), 403, "ACCESS_DENIED");
        assertProblem(post(appointEquipment(other, query), pair, admin), 403, "ACCESS_DENIED");
        long service = createAccount(company, "fac-machine");
        jdbc.update("UPDATE T_10_01_08 SET F_08=(SELECT F_00 FROM T_10_01_07 WHERE F_01='SERVICE') WHERE F_00=?", service);
        assertProblem(post(appointEquipment(service, query), pair, admin), 403, "ACCESS_DENIED");
        String grants = "SELECT COUNT(*) FROM T_10_01_15 WHERE F_09 IN (?,?)";
        String markers = "SELECT COUNT(*) FROM T_20_02_01 WHERE F_02='equipment-manager.initialize'";
        breakOrganizationAudit();
        try {
            assertConfigured(post(first, pair, admin), 503);
        } finally {
            jdbc.execute("DROP TRIGGER hyflo_test_org_audit_failure");
        }
        assertThat(jdbc.queryForObject(grants, Long.class, view, edit)).isZero();
        assertThat(jdbc.queryForObject(markers, Long.class)).isZero();
        var one = client.sendAsync(postRequest(first, pair, admin), HttpResponse.BodyHandlers.ofString());
        var two = client.sendAsync(postRequest(second, pair, admin), HttpResponse.BodyHandlers.ofString());
        var left = one.get(25, java.util.concurrent.TimeUnit.SECONDS);
        var right = two.get(25, java.util.concurrent.TimeUnit.SECONDS);
        assertThat(List.of(left.statusCode(), right.statusCode())).containsExactlyInAnyOrder(201, 409);
        assertThat(jdbc.queryForObject(grants, Long.class, view, edit)).isEqualTo(2);
        assertThat(jdbc.queryForObject(markers, Long.class)).isOne();
        boolean won = left.statusCode() == 201;
        String token = login(won ? "facility-a" : "facility-b");
        long installationRole = equipmentInstallationRole(admin, "EQ_RACE_INSTALL");
        seedEquipmentInstallationDelegation(setup.administrator(), company, installationRole);
        assertConfigured(post(alarmGrants(won ? a : b) + query,
                grantBody(installationRole, Instant.now().truncatedTo(java.time.temporal.ChronoUnit.SECONDS)
                        .plusSeconds(1800)), admin), 201);
        var network = createNetworkFixture(setup.companies(), setup.administrator(), won ? b : a, true);
        assertConfigured(post(won ? second : first, pair, admin), 409);
        var d = equipmentData(setup.companies(), network, network.empty());
        var hostUser = won ? b : a;
        String fPair = networkBody(fields, facilityRole(admin, "EQ_F_READ", "read"), facilityRole(admin, "EQ_F_WRITE", "manage"));
        String tPair = networkBody(fields, topologyRole(admin, "EQ_T_READ", "read"), topologyRole(admin, "EQ_T_WRITE", "manage"));
        assertConfigured(post(appointFacility(hostUser, query), fPair, admin), 201);
        assertConfigured(post(appointNetwork(hostUser, query), tPair, admin), 201);
        String host = login(won ? "facility-b" : "facility-a");
        var create = equipmentBody(d, company);
        var id = acknowledged(post(EQUIPMENT + query, create, token), 201, 0);
        String row = EQUIPMENT + "/" + id;
        String attrs = row + "/attributes";
        String installs = row + "/installations" + query;
        String number = acknowledged(post(attrs + query, change(0, pressureValue(d, d.unit())), token), 201, 1);
        var dual = ("'installationDate':'2022-01-01','facilityId':'%d','systemId':'%d','pipelineId':'%d',"
                + "'pipelineSegmentId':'%d'").formatted(network.station(), network.empty(), d.pipe(), d.segment());
        var eventCount = jdbc.queryForObject("SELECT COUNT(*) FROM T_20_02_01", Long.class);
        breakOrganizationAudit();
        try {
            assertConfigured(post(EQUIPMENT + query, create.replace("EQ_MASTER", "EQ_FAILED"), token), 503);
            assertConfigured(putOrganization(row + "/status" + query, change(1, "'assetStatusId':'%d'", d.next()), token), 503);
            assertConfigured(post(installs, change(1, dual), token), 503);
            assertConfigured(post(attrs + "/" + number + "/supersede" + query, successor(1, d.unit()), token), 503);
        } finally {
            jdbc.execute("DROP TRIGGER hyflo_test_org_audit_failure");
        }
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM T_20_02_01", Long.class)).isEqualTo(eventCount);
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM T_30_02_05 WHERE F_01='EQ_FAILED'", Long.class)).isZero();
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM T_30_02_10 WHERE F_05=?", Long.class, id)).isZero();
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM T_30_02_07 WHERE F_07=?", Long.class, id)).isZero();
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM T_30_02_09 WHERE F_08=?", Long.class, id)).isOne();
        assertThat(jdbc.queryForObject("SELECT F_06 IS NULL FROM T_30_02_09 WHERE F_00=?", Integer.class, number)).isOne();
        assertThat(jdbc.queryForObject("SELECT A_01 FROM T_30_02_05 WHERE F_00=?", Long.class, id)).isOne();
        String text = change(1, "'equipmentAttributeDefinitionId':'%d','textValue':'A','effectiveFrom':'2022-01-01T00:00:00Z'", d.text());
        String flag = change(1, "'equipmentAttributeDefinitionId':'%d','booleanValue':false,'effectiveFrom':'2022-01-01T00:00:00Z'", d.flag());
        var p = client.sendAsync(postRequest(attrs + query, text, token), HttpResponse.BodyHandlers.ofString());
        var q = client.sendAsync(postRequest(attrs + query, flag, token), HttpResponse.BodyHandlers.ofString());
        assertThat(List.of(p.get().statusCode(), q.get().statusCode())).containsExactlyInAnyOrder(201, 409);
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM T_30_02_09 WHERE F_08=?", Long.class, id)).isEqualTo(2);
        var installation = acknowledged(post(installs, change(2, dual), token), 201, 3);
        String facility = FACILITIES + "/" + network.station();
        String system = SYSTEMS + "/" + network.empty();
        String line = system + "/pipelines/" + d.pipe();
        String segment = line + "/segments/" + d.segment();
        String retirement = "'retirementDate':'2025-01-01'";
        String lifecycle = "'decommissioningDate':null," + retirement;
        String dates = "'installationDate':null,'commissioningDate':null," + lifecycle;
        assertConfigured(putOrganization(facility + "/lifecycle" + query, change(0, lifecycle), host), 409);
        assertConfigured(putOrganization(system + "/lifecycle" + query, change(0, "'commissioningDate':null," + retirement), host), 409);
        assertConfigured(putOrganization(line + "/lifecycle" + query, change(0, dates), host), 409);
        assertConfigured(putOrganization(segment + "/lifecycle" + query, change(0, dates), host), 409);
        String endpoints = "'departureFacilityId':null,'arrivalFacilityId':null";
        assertConfigured(putOrganization(segment + "/endpoints" + query, change(0, endpoints), host), 409);
        for (var target : List.of(facility, system, line)) {
            assertConfigured(putOrganization(target + "/ownership" + query,
                    change(0, "'ownerOrganizationUnitId':'%d'", setup.companies().second()), host), 403);
        }
        assertConfigured(putOrganization(segment + "/manager" + query,
                change(0, "'managerOrganizationUnitId':'%d'", setup.companies().second()), host), 403);
        String same = "'ownerOrganizationUnitId':'%d'".formatted(d.owner());
        facilityResult(putOrganization(facility + "/ownership" + query, change(0, same), host), 200, 1);
        acknowledged(putOrganization(system + "/ownership" + query, change(0, same), host), 200, 1);
        acknowledged(putOrganization(line + "/ownership" + query, change(1, same), host), 200, 2);
        acknowledged(putOrganization(segment + "/manager" + query, change(2, "'managerOrganizationUnitId':'%d'", d.owner()), host), 200, 3);
        acknowledged(putOrganization(row + "/installations/" + installation + "/remove" + query,
                change(3, "'removalDate':'2023-01-01'"), token), 200, 4);

        // Admit a synthetic legacy open placement predating its host's recorded installation.
        String legacyHost = FACILITIES + "/" + network.siblingFacility();
        long legacyType = jdbc.queryForObject("SELECT F_12 FROM T_30_02_04 WHERE F_00=?", Long.class, network.siblingFacility());
        String legacyProfile = "'name':'Legacy host','nominalCapacity':null,'installationDate':'2025-01-01',"
                + "'commissioningDate':null,'managerOrganizationUnitId':null,'supplierPartyId':null,'facilityTypeId':'%d'";
        facilityResult(putOrganization(legacyHost + "/profile" + query, change(0, legacyProfile, legacyType), host), 200, 1);
        long legacyId = new TransactionTemplate(transactions).execute(tx -> {
            var legacy = new EquipmentInstallation(LocalDate.parse("2023-01-01"), null, null, null, null, null,
                    entityManager.find(Equipment.class, Long.valueOf(id)),
                    entityManager.find(Facility.class, network.siblingFacility()));
            entityManager.persist(legacy);
            entityManager.flush();
            return legacy.getId();
        });
        try {
            var legacyBefore = jdbc.queryForMap("SELECT * FROM T_30_02_07 WHERE F_00=?", legacyId);
            String unrelated = legacyProfile.replace("Legacy host", "Renamed legacy host");
            facilityResult(putOrganization(legacyHost + "/profile" + query, change(1, unrelated, legacyType), host), 200, 2);
            var hostBefore = jdbc.queryForMap("SELECT * FROM T_30_02_04 WHERE F_00=?", network.siblingFacility());
            var auditBefore = jdbc.queryForObject("SELECT COUNT(*) FROM T_20_02_01", Long.class);
            assertConfigured(putOrganization(legacyHost + "/profile" + query,
                    change(2, unrelated.replace("2025-01-01", "2025-02-01"), legacyType), host), 409);
            assertThat(jdbc.queryForMap("SELECT * FROM T_30_02_04 WHERE F_00=?", network.siblingFacility())).isEqualTo(hostBefore);
            assertThat(jdbc.queryForMap("SELECT * FROM T_30_02_07 WHERE F_00=?", legacyId)).isEqualTo(legacyBefore);
            assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM T_20_02_01", Long.class)).isEqualTo(auditBefore);
            assertThat(jdbc.queryForObject("SELECT A_01 FROM T_30_02_05 WHERE F_00=?", Long.class, id)).isEqualTo(4);
        } finally {
            new TransactionTemplate(transactions).executeWithoutResult(tx ->
                    jdbc.update("DELETE FROM T_30_02_07 WHERE F_00=?", legacyId));
        }

        // Competing authorized writers share the provider gate. A closed dual record must survive either result.
        var endpointEdit = HttpRequest.newBuilder(uri(segment + "/endpoints" + query)).timeout(Duration.ofSeconds(25))
                .header("Authorization", "Bearer " + host).header("Content-Type", "application/json")
                .PUT(HttpRequest.BodyPublishers.ofString(change(3, endpoints))).build();
        var placement = client.sendAsync(postRequest(installs, change(4, dual.replace("2022-", "2024-")), token),
                HttpResponse.BodyHandlers.ofString());
        var editHost = client.sendAsync(endpointEdit, HttpResponse.BodyHandlers.ofString());
        int installed = placement.get(30, java.util.concurrent.TimeUnit.SECONDS).statusCode();
        int edited = editHost.get(30, java.util.concurrent.TimeUnit.SECONDS).statusCode();
        assertThat(installed == 201 && edited == 409 || installed == 409 && edited == 200).isTrue();
        assertThat(jdbc.queryForObject("SELECT A_01 FROM T_30_02_05 WHERE F_00=?", Long.class, id))
                .isEqualTo(installed == 201 ? 5L : 4L);
        assertThat(jdbc.queryForObject("SELECT A_01 FROM T_30_01_06 WHERE F_00=?", Long.class, network.empty()))
                .isEqualTo(edited == 200 ? 4L : 3L);
        var history = get(installs, token);
        assertConfigured(history, 200);
        assertThat(JsonPath.<List<Object>>read(history.body(), "$.items")).hasSize(installed == 201 ? 2 : 1);
        assertThat(JsonPath.<String>read(history.body(), "$.items[0].removalDate")).isEqualTo("2023-01-01");
        assertThat(JsonPath.<String>read(history.body(), "$.items[0].facilityId")).isEqualTo(String.valueOf(network.station()));
        assertThat(jdbc.queryForObject(markers, Long.class)).isOne();
    }

    private record R08Catalog(long manual, long scada, long metric, long unit, long wrongUnit,
            long accepted, long rejected, long good, long bad) {}
    private record R08Fixture(long company, long system, long otherSystem, long foreignSystem,
            String admin, String configure, String capture, String qualify, String read,
            long captureActor, long qualifyActor, long captureGrant, long readGrant, long qualifyRole,
            R08Catalog catalog, String source, String point, String binding, Instant from, Instant at) {
        String url(String suffix) { return "/v1/telemetry/systems/" + system + suffix + "?companyId=" + company; }
    }

    private long telemetryRole(String admin, String capability) throws Exception {
        long role = responseId(post("/v1/platform/roles", networkBody(
                "'code':'R08_%s','displayName':'Synthetic telemetry role','platformRole':false",
                capability.substring("telemetry.".length()).toUpperCase(java.util.Locale.ROOT)), admin), 201);
        long permission = jdbc.queryForObject("SELECT F_00 FROM T_10_01_09 WHERE F_01=?", Long.class, capability);
        assertConfigured(post("/v1/platform/roles/" + role + "/permissions/" + permission + "/associate",
                "{\"reason\":\"Synthetic telemetry role setup\"}", admin), 204);
        return role;
    }

    private static String telemetryAppointment(long user, long company, String capability) {
        return "/v1/identity/users/" + user + "/role-grants/telemetry-initialize?companyId=" + company
                + "&capability=" + capability;
    }

    private R08Fixture telemetryFixture(boolean race) throws Exception {
        var setup = mapCuratorSetup();
        long company = setup.companies().first();
        String admin = setup.token();
        long config = createAccount(company, "r08-config");
        long capture = createAccount(company, "r08-capture");
        long qualify = createAccount(company, "r08-qualify");
        long reader = createAccount(company, "r08-reader");
        long otherCapture = race ? createAccount(company, "r08-capture-other") : capture;
        long foreign = createAccount(setup.companies().second(), "r08-foreign");
        var systemIds = new TransactionTemplate(transactions).execute(tx -> {
            var actor = entityManager.find(User.class, setup.administrator());
            var type = new PipelineSystemType("R08_SYSTEM", null, null, "Synthetic system", true);
            var status = new OperationalStatus("R08_OPERATING", null, null, "Operating", true);
            entityManager.persist(type);
            entityManager.persist(status);
            var selected = new PipelineSystem("R08_SELECTED", null, null, "Selected", null, null, null, company, type, status);
            var other = new PipelineSystem("R08_OTHER", null, null, "Other", null, null, null, company, type, status);
            var outside = new PipelineSystem("R08_FOREIGN", null, null, "Outside", null, null, null,
                    setup.companies().second(), type, status);
            for (var row : List.of(selected, other, outside)) entityManager.persist(row);
            var network = role("R08_NETWORK", permission(CapabilityManifest.NETWORK_READ));
            entityManager.persist(new RolePermission(network, permission(OperatingScopeQueryService.READ)));
            var holders = new java.util.HashSet<Long>(List.of(config, capture, qualify, reader, otherCapture, setup.administrator()));
            for (long user : holders) grant(entityManager.find(User.class, user), network, AuthorizationScope.global(company),
                    Instant.now().minusSeconds(10), null, actor);
            return new long[]{selected.getId(), other.getId(), outside.getId()};
        });
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM T_10_01_14 rp JOIN T_10_01_09 p ON rp.F_02=p.F_00 WHERE p.F_01 LIKE 'telemetry.%'", Long.class)).isZero();
        long configRole = telemetryRole(admin, "telemetry.configure");
        long captureRole = telemetryRole(admin, "telemetry.capture");
        long qualifyRole = telemetryRole(admin, "telemetry.qualify");
        long readRole = telemetryRole(admin, "telemetry.read");
        assertConfigured(post(telemetryAppointment(config, company, "telemetry.configure"), appointmentBody(configRole), admin), 201);
        assertConfigured(post(telemetryAppointment(qualify, company, "telemetry.qualify"), appointmentBody(qualifyRole), admin), 201);
        long readGrant = responseId(post(telemetryAppointment(reader, company, "telemetry.read"), appointmentBody(readRole), admin), 201);
        long captureGrant;
        long captureActor = capture;
        String captureName = "r08-capture";
        if (race) {
            String appointment = telemetryAppointment(capture, company, "telemetry.capture");
            assertProblem(post(telemetryAppointment(foreign, company, "telemetry.capture"), appointmentBody(captureRole), admin),
                    403, "ACCESS_DENIED");
            assertProblem(post(telemetryAppointment(setup.administrator(), company, "telemetry.capture"), appointmentBody(captureRole), admin),
                    403, "ACCESS_DENIED");
            assertProblem(post(appointment, appointmentBody(readRole), admin), 409, "ACCOUNT_OPERATION_REJECTED");
            assertProblem(post(appointment, appointmentBody(captureRole), login("r08-config")), 403, "ACCESS_DENIED");
            jdbc.execute("CREATE TRIGGER hyflo_test_r08_appointment BEFORE INSERT ON T_20_02_02 FOR EACH ROW "
                    + "SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT='synthetic telemetry appointment audit failure'");
            try {
                assertProblem(post(appointment, appointmentBody(captureRole), admin), 503, "IDENTITY_UNAVAILABLE");
            } finally {
                jdbc.execute("DROP TRIGGER hyflo_test_r08_appointment");
            }
            assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM T_10_01_15 WHERE F_09=?", Long.class, captureRole)).isZero();
            assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM T_20_02_01 WHERE F_02='telemetry-capture.initialize'", Long.class)).isZero();
            var a = client.sendAsync(postRequest(appointment, appointmentBody(captureRole), admin), HttpResponse.BodyHandlers.ofString());
            var b = client.sendAsync(postRequest(telemetryAppointment(otherCapture, company, "telemetry.capture"),
                    appointmentBody(captureRole), admin), HttpResponse.BodyHandlers.ofString());
            var left = a.get(25, java.util.concurrent.TimeUnit.SECONDS);
            var right = b.get(25, java.util.concurrent.TimeUnit.SECONDS);
            assertThat(List.of(left.statusCode(), right.statusCode())).containsExactlyInAnyOrder(201, 409);
            if (right.statusCode() == 201) {
                captureActor = otherCapture;
                captureName = "r08-capture-other";
            }
            captureGrant = JsonPath.<Number>read((left.statusCode() == 201 ? left : right).body(), "$.id").longValue();
            assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM T_20_02_01 WHERE F_02='telemetry-capture.initialize' AND F_06=?",
                    Long.class, company)).isOne();
            assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM T_10_01_15 WHERE F_09=?", Long.class, captureRole)).isOne();
        } else {
            captureGrant = responseId(post(telemetryAppointment(capture, company, "telemetry.capture"),
                    appointmentBody(captureRole), admin), 201);
        }
        var catalog = new TransactionTemplate(transactions).execute(tx -> {
            var pressure = new MeasurementDomain("PRESSURE", null, null, "Pressure");
            var length = new MeasurementDomain("LENGTH", null, null, "Length");
            var unit = new MeasurementUnit("BAR", null, null, "Bar", "bar", pressure);
            var wrong = new MeasurementUnit("METRE", null, null, "Metre", "m", length);
            var metric = new dz.sh.hyflo.modules.foundation.reference.domain.model.MeasurementMetric("R08_PRESSURE",
                    null, "Pression", "Pressure", null, null, null, true, pressure);
            var manual = new dz.sh.hyflo.modules.operation.telemetry.domain.model.ReadingSourceNature("MANUAL", null, null,
                    "Manual", null, null, null, true);
            var scada = new dz.sh.hyflo.modules.operation.telemetry.domain.model.ReadingSourceNature("SCADA", null, null,
                    "SCADA", null, null, null, true);
            var accepted = new dz.sh.hyflo.modules.operation.telemetry.domain.model.ValidationStatus("ACCEPTED", null, null,
                    "Accepted", null, null, null, true);
            var rejected = new dz.sh.hyflo.modules.operation.telemetry.domain.model.ValidationStatus("REJECTED", null, null,
                    "Rejected", null, null, null, true);
            var good = new dz.sh.hyflo.modules.operation.telemetry.domain.model.QualityFlag("GOOD", null, null,
                    "Good", null, null, null, true, "INFO");
            var bad = new dz.sh.hyflo.modules.operation.telemetry.domain.model.QualityFlag("REJECTED", null, null,
                    "Rejected", null, null, null, true, "ERROR");
            for (var row : List.of(pressure, length, unit, wrong, metric, manual, scada, accepted, rejected, good, bad))
                entityManager.persist(row);
            return new R08Catalog(manual.getId(), scada.getId(), metric.getId(), unit.getId(), wrong.getId(),
                    accepted.getId(), rejected.getId(), good.getId(), bad.getId());
        });
        String configToken = login("r08-config"), captureToken = login(captureName), qualifyToken = login("r08-qualify"), readToken = login("r08-reader");
        String root = "/v1/telemetry/systems/" + systemIds[0];
        String query = "?companyId=" + company;
        assertProblem(get(root + "/observations" + query, admin), 403, "ACCESS_DENIED");
        assertConfigured(get(root + "/lookups/source-natures" + query, configToken), 200);
        assertProblem(post(root + "/sources" + query, networkBody(
                "'code':'R08_SCADA','nameEn':'Not manual','sourceNatureId':'%s'", catalog.scada()), configToken), 400, "INVALID_REQUEST");
        var source = post(root + "/sources" + query, networkBody(
                "'code':'R08_MANUAL','nameEn':'Manual station record','sourceNatureId':'%s'", catalog.manual()), configToken);
        assertConfigured(source, 201);
        String sourceId = JsonPath.read(source.body(), "$.id");
        Instant from = Instant.now().truncatedTo(java.time.temporal.ChronoUnit.SECONDS).minusSeconds(120);
        Instant at = from.plusSeconds(30);
        assertProblem(post(root + "/points" + query, networkBody(
                "'code':'R08_BAD_UNIT','nameEn':'Bad unit','sourceId':'%s','metricId':'%s','unitId':'%s','effectiveFrom':'%s'",
                sourceId, catalog.metric(), catalog.wrongUnit(), from), configToken), 400, "INVALID_REQUEST");
        var point = post(root + "/points" + query, networkBody(
                "'code':'R08_POINT','nameEn':'Discharge pressure','sourceId':'%s','metricId':'%s','unitId':'%s','effectiveFrom':'%s','effectiveTo':'%s'",
                sourceId, catalog.metric(), catalog.unit(), from, from.plusSeconds(3600)), configToken);
        assertConfigured(point, 201);
        String pointId = JsonPath.read(point.body(), "$.pointId");
        String bindingId = JsonPath.read(point.body(), "$.bindingId");
        assertThat(JsonPath.<String>read(point.body(), "$.sourceKind")).isEqualTo("MANUAL");
        assertThat(JsonPath.<String>read(point.body(), "$.metric.id")).isEqualTo(String.valueOf(catalog.metric()));
        return new R08Fixture(company, systemIds[0], systemIds[1], systemIds[2], admin, configToken, captureToken,
                qualifyToken, readToken, captureActor, qualify, captureGrant, readGrant, qualifyRole, catalog,
                sourceId, pointId, bindingId, from, at);
    }
    private static String telemetryCapture(R08Fixture f, String key, String value, Instant at) {
        return """
                {"pointId":"%s","bindingId":"%s","sourceTimestamp":"%s","numericValue":"%s",
                 "unitId":"%s","pressureBasis":"ABSOLUTE","notes":"Synthetic record","submissionId":"%s"}
                """.formatted(f.point(), f.binding(), at, value, f.catalog().unit(), key);
    }
    private static String telemetryAssessment(long status, long flag) {
        return networkBody("'validationStatusId':'%s','qualityFlagId':'%s'", status, flag);
    }
    private static String submission() { return java.util.UUID.randomUUID().toString(); }
    private static String r08Id(HttpResponse<String> response, int status) {
        assertConfigured(response, status);
        return JsonPath.read(response.body(), "$.id");
    }

    @Test
    void capturesAndQualifiesScopedManualTelemetryThroughHttp() throws Exception {
        var f = telemetryFixture(false);
        String endpoint = f.url("/observations");
        var points = get(f.url("/points"), f.capture());
        assertConfigured(points, 200);
        assertThat(JsonPath.<String>read(points.body(), "$.items[0].pointId")).isEqualTo(f.point());
        assertThat(JsonPath.<List<Object>>read(get(f.url("/lookups/metrics") + "&language=fr", f.configure()).body(), "$.items")).hasSize(1);
        assertThat(JsonPath.<String>read(get(f.url("/lookups/metrics") + "&language=fr", f.configure()).body(), "$.items[0].label")).isEqualTo("Pression");
        assertThat(JsonPath.<List<Object>>read(get(f.url("/lookups/units") + "&metricId=" + f.catalog().metric(), f.configure()).body(), "$.items")).hasSize(1);
        assertProblem(get(endpoint, f.capture()), 403, "ACCESS_DENIED");
        assertProblem(get(f.url("/lookups/quality-flags"), f.qualify()), 403, "ACCESS_DENIED");
        long foreignSource = new TransactionTemplate(transactions).execute(tx -> {
            long owner = entityManager.find(PipelineSystem.class, f.foreignSystem()).getOwnerOrganizationUnitId();
            var nature = entityManager.find(dz.sh.hyflo.modules.operation.telemetry.domain.model.ReadingSourceNature.class, f.catalog().manual());
            var source = new dz.sh.hyflo.modules.operation.telemetry.domain.model.DataSource("R08_FOREIGN_SOURCE",
                    null, null, "Foreign source", null, null, null, true, owner, null, nature);
            entityManager.persist(source);
            return source.getId();
        });
        assertProblem(post(f.url("/points"), networkBody(
                "'code':'R08_FOREIGN_POINT','nameEn':'Foreign','sourceId':'%s','metricId':'%s','unitId':'%s','effectiveFrom':'%s'",
                foreignSource, f.catalog().metric(), f.catalog().unit(), f.from()), f.configure()), 403, "ACCESS_DENIED");
        String body = telemetryCapture(f, submission(), "63.125", f.at());
        String key = r08Id(post(endpoint, body, f.capture()), 201);
        String detail = f.url("/observations/" + key);
        assertThat(JsonPath.<String>read(get(detail, f.read()).body(), "$.qualificationState")).isEqualTo("PENDING");
        assertProblem(post(endpoint, body, f.read()), 403, "ACCESS_DENIED");
        assertProblem(post(endpoint, telemetryCapture(f, submission(), "63.125", f.from().minusSeconds(1)), f.capture()),
                400, "INVALID_REQUEST");
        assertProblem(post(endpoint, telemetryCapture(f, submission(), "63.125",
                Instant.now().truncatedTo(java.time.temporal.ChronoUnit.SECONDS).plusSeconds(60)), f.capture()), 400, "INVALID_REQUEST");
        assertProblem(post(endpoint, telemetryCapture(f, submission(), "63.125", f.at()).replace("\"ABSOLUTE\"", "\"STANDARD\""), f.capture()),
                400, "INVALID_REQUEST");
        assertProblem(post(endpoint, telemetryCapture(f, submission(), "63.125", f.at()).replace("\"unitId\":\"" + f.catalog().unit() + "\"",
                "\"unitId\":\"" + f.catalog().wrongUnit() + "\""), f.capture()), 400, "INVALID_REQUEST");
        assertProblem(post(endpoint, telemetryCapture(f, submission(), "63.125", f.at()).replace("\"63.125\"", "63.125"), f.capture()),
                400, "INVALID_REQUEST");
        assertProblem(post(endpoint, telemetryCapture(f, submission(), "63.125", f.at()).replace("\"notes\":", "\"trusted\":true,\"notes\":"), f.capture()),
                400, "INVALID_REQUEST");
        assertProblem(get("/v1/telemetry/systems/" + f.foreignSystem() + "/observations?companyId=" + f.company(), f.read()), 403, "ACCESS_DENIED");
        assertProblem(get("/v1/telemetry/systems/" + f.otherSystem() + "/observations/" + key + "?companyId=" + f.company(), f.read()),
                403, "ACCESS_DENIED");
        assertProblem(get(f.url("/observations") + "&pointId=" + Long.MAX_VALUE, f.read()), 403, "ACCESS_DENIED");
        // Grant the capture actor qualification in the isolated fixture to exercise separation of duties, not merely a missing permission.
        new TransactionTemplate(transactions).executeWithoutResult(tx -> {
            var capture = entityManager.find(User.class, f.captureActor());
            var assessor = entityManager.find(User.class, f.qualifyActor());
            grant(capture, entityManager.find(Role.class, f.qualifyRole()), AuthorizationScope.global(f.company()),
                    Instant.now().minusSeconds(1), null, assessor);
            grant(assessor, entityManager.find(UserRoleGrant.class, f.captureGrant()).getRole(), AuthorizationScope.global(f.company()),
                    Instant.now().minusSeconds(1), null, capture);
        });
        assertProblem(post(endpoint, body, f.qualify()), 409, "TELEMETRY_CONFLICT");
        String assess = f.url("/observations/" + key + "/assessment");
        String acceptBody = telemetryAssessment(f.catalog().accepted(), f.catalog().good());
        assertProblem(post(assess, acceptBody, f.capture()), 403, "ACCESS_DENIED");
        assertProblem(post(assess, telemetryAssessment(f.catalog().accepted(), f.catalog().bad()), f.qualify()), 400, "INVALID_REQUEST");
        var accepted = post(assess, acceptBody, f.qualify());
        assertConfigured(accepted, 201);
        assertThat(JsonPath.<String>read(accepted.body(), "$.qualificationState")).isEqualTo("ACCEPTED");
        assertThat(JsonPath.<String>read(accepted.body(), "$.numericValue")).isEqualTo("63.125");
        assertThat(JsonPath.<String>read(accepted.body(), "$.sourceKind")).isEqualTo("MANUAL");
        assertThat(JsonPath.<String>read(accepted.body(), "$.recordedByActorId")).isEqualTo(String.valueOf(f.captureActor()));
        assertThat(JsonPath.<String>read(accepted.body(), "$.assessment.assessedByActorId")).isEqualTo(String.valueOf(f.qualifyActor()));
        String trusted = JsonPath.read(accepted.body(), "$.trustedReadingId");
        assertThat(trusted).isNotBlank();
        assertThat(JsonPath.<String>read(get(detail, f.read()).body(), "$.trustedReadingId")).isEqualTo(trusted);
        assertThat(jdbc.queryForObject("SELECT F_10 FROM T_40_01_13 WHERE F_00=?", Long.class, Long.parseLong(trusted))).isEqualTo(Long.parseLong(key));
        assertThat(jdbc.queryForObject("SELECT F_02 FROM T_40_01_13 WHERE F_00=?", BigDecimal.class, Long.parseLong(trusted)))
                .isEqualByComparingTo("63.125");
        var replay = post(endpoint, body, f.capture());
        assertConfigured(replay, 200);
        assertThat(JsonPath.<Object>read(replay.body(), "$.assessment")).isNull();
        assertProblem(post(assess, telemetryAssessment(f.catalog().rejected(), f.catalog().bad()), f.qualify()), 409, "TELEMETRY_CONFLICT");

        String rejectedKey = r08Id(post(endpoint, telemetryCapture(f, submission(), "62.8", f.at()), f.capture()), 201);
        var rejected = post(f.url("/observations/" + rejectedKey + "/assessment"),
                telemetryAssessment(f.catalog().rejected(), f.catalog().bad()), f.qualify());
        assertConfigured(rejected, 201);
        assertThat(JsonPath.<String>read(rejected.body(), "$.qualificationState")).isEqualTo("REJECTED");
        assertThat(JsonPath.<Object>read(rejected.body(), "$.trustedReadingId")).isNull();
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM T_40_01_13 WHERE F_10=?", Long.class, Long.parseLong(rejectedKey))).isZero();

        // Legacy ambiguous interval fixture: reject rather than select one binding by sort order.
        long overlap = new TransactionTemplate(transactions).execute(tx -> {
            var b = entityManager.find(dz.sh.hyflo.modules.operation.telemetry.domain.model.TelemetryPointBinding.class, Long.valueOf(f.binding()));
            var other = new dz.sh.hyflo.modules.operation.telemetry.domain.model.TelemetryPointBinding("PIPELINE_SYSTEM",
                    f.from().plusSeconds(1), null, f.system(), null, b.getTelemetryPoint(), b.getDataSource());
            entityManager.persist(other);
            return other.getId();
        });
        try {
            assertProblem(post(endpoint, telemetryCapture(f, submission(), "1", f.at()), f.capture()), 409, "TELEMETRY_CONFLICT");
        } finally {
            jdbc.update("DELETE FROM T_40_01_09 WHERE F_00=?", overlap);
        }
        // Bounded list continuation without 50 extra HTTP transactions.
        new TransactionTemplate(transactions).executeWithoutResult(tx -> {
            var b = entityManager.find(dz.sh.hyflo.modules.operation.telemetry.domain.model.TelemetryPointBinding.class, Long.valueOf(f.binding()));
            var metric = entityManager.find(dz.sh.hyflo.modules.foundation.reference.domain.model.MeasurementMetric.class, f.catalog().metric());
            var unit = entityManager.find(MeasurementUnit.class, f.catalog().unit());
            var domain = metric.getMeasurementDomain();
            var ref = new dz.sh.hyflo.modules.foundation.reference.contract.MeasurementReference(
                    new dz.sh.hyflo.modules.foundation.reference.contract.MeasurementReference.Metric(metric.getId(), domain.getId(), domain.getCode()),
                    new dz.sh.hyflo.modules.foundation.reference.contract.MeasurementReference.Unit(unit.getId(), domain.getId(), domain.getCode(), unit.getCode()));
            Instant recorded = Instant.now().truncatedTo(java.time.temporal.ChronoUnit.MICROS);
            for (int n = 0; n < 50; n++) entityManager.persist(new dz.sh.hyflo.modules.operation.telemetry.domain.model.TelemetryReading(
                    LocalDate.ofInstant(f.at(), ZoneOffset.UTC), f.at(), recorded, recorded, null, null, null, submission(),
                    new BigDecimal("63.125"), null, null, "ABSOLUTE", null, null, null, null, null, null,
                    f.catalog().unit(), null, f.captureActor(), null, b, null, null, null, null, null, ref));
        });
        var page = get(endpoint, f.read());
        assertConfigured(page, 200);
        assertThat(JsonPath.<List<Object>>read(page.body(), "$.items")).hasSize(50);
        String cursor = JsonPath.read(page.body(), "$.nextAfterId");
        assertThat(cursor).isEqualTo(JsonPath.<String>read(page.body(), "$.items[49].id"));
        var tail = get(endpoint + "&afterId=" + cursor, f.read());
        assertConfigured(tail, 200);
        assertThat(JsonPath.<List<Object>>read(tail.body(), "$.items")).hasSize(2);
        assertThat(JsonPath.<Object>read(tail.body(), "$.nextAfterId")).isNull();
        new TransactionTemplate(transactions).executeWithoutResult(tx ->
                entityManager.find(MeasurementUnit.class, f.catalog().unit()).retire());
        assertProblem(post(endpoint, telemetryCapture(f, submission(), "63.125", f.at()), f.capture()), 400, "INVALID_REQUEST");
        // Restore only this disposable fixture to isolate the separate metric-retirement check.
        jdbc.update("UPDATE T_10_03_03 SET F_06=true WHERE F_00=?", f.catalog().unit());
        new TransactionTemplate(transactions).executeWithoutResult(tx ->
                entityManager.find(dz.sh.hyflo.modules.foundation.reference.domain.model.MeasurementMetric.class, f.catalog().metric()).retire());
        assertProblem(post(endpoint, telemetryCapture(f, submission(), "63.125", f.at()), f.capture()), 400, "INVALID_REQUEST");
        assertConfigured(post(endpoint, body, f.capture()), 200);
        assertConfigured(get(detail, f.read()), 200);
        long reader = jdbc.queryForObject("SELECT F_08 FROM T_10_01_15 WHERE F_00=?", Long.class, f.readGrant());
        assertConfigured(post(alarmGrants(reader) + "/" + f.readGrant() + "/revoke?companyId=" + f.company(), "", f.admin()), 204);
        assertProblem(get(endpoint + "&afterId=" + cursor, f.read()), 403, "ACCESS_DENIED");
        var api = get("/api-docs", f.admin());
        assertThat(api.statusCode()).isEqualTo(200);
        Map<String,Object> paths = JsonPath.read(api.body(), "$.paths");
        String prefix = "/v1/telemetry/systems/{pipelineSystemId}";
        assertThat(paths).containsKeys(prefix + "/sources", prefix + "/points", prefix + "/lookups/{catalog}",
                prefix + "/observations", prefix + "/observations/{readingId}", prefix + "/observations/{readingId}/assessment",
                "/v1/identity/users/{userId}/role-grants/telemetry-initialize");
        assertThat(paths.get(prefix + "/observations").toString()).contains("get=", "post=");
    }

    @Test
    void serializesTelemetryAppointmentsAndManualReplayWithAtomicAudit() throws Exception {
        var f = telemetryFixture(true);
        String endpoint = f.url("/observations");
        String body = telemetryCapture(f, submission(), "63.125", f.at());
        // Inject audit failure after a raw insert; the whole transaction must roll back.
        jdbc.execute("CREATE TRIGGER hyflo_test_r08_capture BEFORE INSERT ON T_20_02_02 FOR EACH ROW "
                + "SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT='synthetic telemetry operation audit failure'");
        try {
            assertProblem(post(endpoint, body, f.capture()), 503, "IDENTITY_UNAVAILABLE");
        } finally {
            jdbc.execute("DROP TRIGGER hyflo_test_r08_capture");
        }
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM T_40_01_11", Long.class)).isZero();
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM T_20_02_01 WHERE F_01='telemetry' AND F_02='observation.capture'", Long.class)).isZero();
        var a = client.sendAsync(postRequest(endpoint, body, f.capture()), HttpResponse.BodyHandlers.ofString());
        var b = client.sendAsync(postRequest(endpoint, body, f.capture()), HttpResponse.BodyHandlers.ofString());
        var left = a.get(25, java.util.concurrent.TimeUnit.SECONDS);
        var right = b.get(25, java.util.concurrent.TimeUnit.SECONDS);
        assertThat(List.of(left.statusCode(), right.statusCode())).containsExactlyInAnyOrder(201, 200);
        String raw = JsonPath.read(left.body(), "$.id");
        assertThat(JsonPath.<String>read(right.body(), "$.id")).isEqualTo(raw);
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM T_40_01_11", Long.class)).isOne();
        assertProblem(post(endpoint, body.replace("\"63.125\"", "\"63.126\""), f.capture()), 409, "TELEMETRY_CONFLICT");
        String different = telemetryCapture(f, submission(), "64", f.at());
        var c = client.sendAsync(postRequest(endpoint, different, f.capture()), HttpResponse.BodyHandlers.ofString());
        var d = client.sendAsync(postRequest(endpoint, different.replace("\"64\"", "\"65\""), f.capture()), HttpResponse.BodyHandlers.ofString());
        assertThat(List.of(c.get(25, java.util.concurrent.TimeUnit.SECONDS).statusCode(),
                d.get(25, java.util.concurrent.TimeUnit.SECONDS).statusCode())).containsExactlyInAnyOrder(201, 409);
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM T_40_01_11", Long.class)).isEqualTo(2L);

        String assess = f.url("/observations/" + raw + "/assessment");
        String accepted = telemetryAssessment(f.catalog().accepted(), f.catalog().good());
        jdbc.execute("CREATE TRIGGER hyflo_test_r08_assessment BEFORE INSERT ON T_20_02_02 FOR EACH ROW "
                + "SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT='synthetic telemetry assessment audit failure'");
        try {
            assertProblem(post(assess, accepted, f.qualify()), 503, "IDENTITY_UNAVAILABLE");
        } finally {
            jdbc.execute("DROP TRIGGER hyflo_test_r08_assessment");
        }
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM T_40_01_12", Long.class)).isZero();
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM T_40_01_13", Long.class)).isZero();
        var e = client.sendAsync(postRequest(assess, accepted, f.qualify()), HttpResponse.BodyHandlers.ofString());
        var g = client.sendAsync(postRequest(assess, accepted, f.qualify()), HttpResponse.BodyHandlers.ofString());
        var first = e.get(25, java.util.concurrent.TimeUnit.SECONDS);
        var second = g.get(25, java.util.concurrent.TimeUnit.SECONDS);
        assertThat(List.of(first.statusCode(), second.statusCode())).containsExactlyInAnyOrder(201, 200);
        assertThat(JsonPath.<String>read(first.body(), "$.trustedReadingId")).isEqualTo(JsonPath.<String>read(second.body(), "$.trustedReadingId"));
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM T_40_01_12", Long.class)).isOne();
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM T_40_01_13", Long.class)).isOne();
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM T_20_02_01 WHERE F_01='telemetry' AND F_02='observation.assess'", Long.class)).isOne();
        assertProblem(post(assess, telemetryAssessment(f.catalog().rejected(), f.catalog().bad()), f.qualify()), 409, "TELEMETRY_CONFLICT");

        // Expire the capture grant while an admitted request waits for its point lock.
        jdbc.update("UPDATE T_10_01_15 SET F_02=? WHERE F_00=?", Timestamp.from(Instant.now().plusSeconds(5)), f.captureGrant());
        var waiting = new java.util.concurrent.atomic.AtomicReference<java.util.concurrent.CompletableFuture<HttpResponse<String>>>();
        new TransactionTemplate(transactions).executeWithoutResult(tx -> {
            jdbc.queryForObject("SELECT F_00 FROM T_40_01_08 WHERE F_00=? FOR UPDATE", Long.class, Long.valueOf(f.point()));
            waiting.set(client.sendAsync(postRequest(endpoint, telemetryCapture(f, submission(), "66", f.at()), f.capture()),
                    HttpResponse.BodyHandlers.ofString()));
            try {
                Thread.sleep(1000);
                assertThat(waiting.get().isDone()).isFalse();
                Thread.sleep(5000);
                assertThat(waiting.get().isDone()).isFalse();
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                throw new AssertionError(ex);
            }
        });
        assertProblem(waiting.get().get(25, java.util.concurrent.TimeUnit.SECONDS), 403, "ACCESS_DENIED");
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM T_40_01_11", Long.class)).isEqualTo(2L);
        assertProblem(post(endpoint, body, f.capture()), 403, "ACCESS_DENIED");
    }

    private record R10Fixture(R08Fixture telemetry,long configId,long evaluatorId,long otherId,long evaluateGrant,
            long severity,String config,String evaluator,String other) {
        String url(String suffix) { return "/v1/monitoring/systems/" + telemetry.system() + suffix + "?companyId=" + telemetry.company(); }
    }
    private long monitoringRole(String admin,String capability) throws Exception {
        long role = responseId(post("/v1/platform/roles",networkBody(
                "'code':'R10_%s','displayName':'Synthetic monitoring role','platformRole':false",
                capability.substring("monitoring.".length()).toUpperCase(java.util.Locale.ROOT)),admin),201);
        long definition=jdbc.queryForObject("SELECT F_00 FROM T_10_01_09 WHERE F_01=?",Long.class,capability);
        assertConfigured(post("/v1/platform/roles/"+role+"/permissions/"+definition+"/associate",
                "{\"reason\":\"Synthetic monitoring role setup\"}",admin),204);
        return role;
    }
    private static String monitoringAppointment(long user,long company,String capability) {
        return "/v1/identity/users/"+user+"/role-grants/monitoring-initialize?companyId="+company+"&capability="+capability;
    }
    private R10Fixture monitoringFixture(boolean race) throws Exception {
        var f=telemetryFixture(false);
        long config=createAccount(f.company(),"r10-config"), evaluator=createAccount(f.company(),"r10-eval"),
                other=createAccount(f.company(),"r10-other");
        long admin=jdbc.queryForObject("SELECT F_00 FROM T_10_01_08 WHERE F_01='map-bootstrap'",Long.class);
        new TransactionTemplate(transactions).executeWithoutResult(tx -> {
            var actor=entityManager.find(User.class,admin);
            var network=entityManager.createQuery("select r from Role r where r.code='R08_NETWORK'",Role.class).getSingleResult();
            for(long user:List.of(config,evaluator,other))
                grant(entityManager.find(User.class,user),network,AuthorizationScope.global(f.company()),Instant.now().minusSeconds(10),null,actor);
        });
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM T_10_01_14 rp JOIN T_10_01_09 p ON rp.F_02=p.F_00 WHERE p.F_01 LIKE 'monitoring.%'",Long.class)).isZero();
        long configRole=monitoringRole(f.admin(),"monitoring.configure");
        long evalRole=monitoringRole(f.admin(),"monitoring.evaluate");
        assertConfigured(post(monitoringAppointment(config,f.company(),"monitoring.configure"),appointmentBody(configRole),f.admin()),201);
        String configToken=login("r10-config");
        String appointment=monitoringAppointment(evaluator,f.company(),"monitoring.evaluate");
        long foreign=jdbc.queryForObject("SELECT F_00 FROM T_10_01_08 WHERE F_01='r08-foreign'",Long.class);
        assertProblem(post(monitoringAppointment(foreign,f.company(),"monitoring.evaluate"),appointmentBody(evalRole),f.admin()),403,"ACCESS_DENIED");
        assertProblem(post(monitoringAppointment(admin,f.company(),"monitoring.evaluate"),appointmentBody(evalRole),f.admin()),403,"ACCESS_DENIED");
        assertProblem(post(appointment,appointmentBody(evalRole),configToken),403,"ACCESS_DENIED");
        assertProblem(post(appointment,appointmentBody(configRole),f.admin()),409,"ACCOUNT_OPERATION_REJECTED");
        long winner=evaluator,loser=other,grantId;
        String name="r10-eval",otherName="r10-other";
        if(race) {
            jdbc.execute("CREATE TRIGGER hyflo_test_r10_appointment BEFORE INSERT ON T_20_02_02 FOR EACH ROW "
                    +"SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT='synthetic monitoring appointment audit failure'");
            try {
                assertProblem(post(appointment,appointmentBody(evalRole),f.admin()),503,"IDENTITY_UNAVAILABLE");
            } finally { jdbc.execute("DROP TRIGGER hyflo_test_r10_appointment"); }
            assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM T_10_01_15 WHERE F_09=?",Long.class,evalRole)).isZero();
            assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM T_20_02_01 WHERE F_02='monitoring-evaluate.initialize'",Long.class)).isZero();
            var a=client.sendAsync(postRequest(appointment,appointmentBody(evalRole),f.admin()),HttpResponse.BodyHandlers.ofString());
            var b=client.sendAsync(postRequest(monitoringAppointment(other,f.company(),"monitoring.evaluate"),appointmentBody(evalRole),f.admin()),HttpResponse.BodyHandlers.ofString());
            var left=a.get(25,java.util.concurrent.TimeUnit.SECONDS);
            var right=b.get(25,java.util.concurrent.TimeUnit.SECONDS);
            assertThat(List.of(left.statusCode(),right.statusCode())).containsExactlyInAnyOrder(201,409);
            if(right.statusCode()==201){winner=other;loser=evaluator;name="r10-other";otherName="r10-eval";}
            grantId=JsonPath.<Number>read((left.statusCode()==201?left:right).body(),"$.id").longValue();
        } else grantId=responseId(post(appointment,appointmentBody(evalRole),f.admin()),201);
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM T_10_01_15 WHERE F_09=?",Long.class,evalRole)).isOne();
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM T_20_02_01 WHERE F_02='monitoring-evaluate.initialize' AND F_06=?",Long.class,f.company())).isOne();
        // Synthetic independent evaluator role has no implicit telemetry access.
        String evaluatorToken=login(name),otherToken=login(otherName);
        long severity=new TransactionTemplate(transactions).execute(tx -> {
            var severityRow=new dz.sh.hyflo.modules.operation.monitoring.domain.model.MonitoringSeverity("WARNING",null,"Avertissement","Warning",null,null,null,true);
            entityManager.persist(severityRow);
            for(String outcome:List.of("IN_RANGE","BELOW_LIMIT","ABOVE_LIMIT"))
                entityManager.persist(new dz.sh.hyflo.modules.operation.monitoring.domain.model.MonitoringOutcome(outcome,null,null,outcome,null,null,null,true));
            for(var row:List.of(new AlarmClassification("TYPE","THRESHOLD_BREACH",null,null,"Threshold breach",null,null,true),
                    new AlarmClassification("SEVERITY","WARNING",null,null,"Warning",null,null,true),
                    new AlarmClassification("STATUS","RAISED",null,null,"Raised",null,null,true))) entityManager.persist(row);
            return severityRow.getId();
        });
        return new R10Fixture(f,config,winner,loser,grantId,severity,configToken,evaluatorToken,otherToken);
    }
    private long monitoringReadGrant(R10Fixture f) {
        long admin=jdbc.queryForObject("SELECT F_00 FROM T_10_01_08 WHERE F_01='map-bootstrap'",Long.class);
        return new TransactionTemplate(transactions).execute(tx -> {
            var role=entityManager.find(UserRoleGrant.class,f.telemetry().readGrant()).getRole();
            return grant(entityManager.find(User.class,f.evaluatorId()),role,AuthorizationScope.global(f.telemetry().company()),
                    Instant.now().minusSeconds(1),null,entityManager.find(User.class,admin)).getId();
        });
    }
    private static String r10Threshold(R10Fixture f,Instant from,Instant to,String low,String high,String tolerance) {
        return networkBody("'unitId':'%s','lowValue':'%s','highValue':'%s','tolerance':'%s','pressureBasis':'ABSOLUTE','severityId':'%s','validFrom':'%s','validTo':'%s'",
                f.telemetry().catalog().unit(),low,high,tolerance,f.severity(),from,to);
    }
    private static String r10Rule(R10Fixture f,Instant from,Instant to,String low,String high) {
        return ("{\"code\":\"R10_PRESSURE\",\"nameEn\":\"Pressure limits\",\"nameFr\":\"Limites de pression\",\"pointId\":\"%s\",\"bindingId\":\"%s\",\"metricId\":\"%s\","
                .formatted(f.telemetry().point(),f.telemetry().binding(),f.telemetry().catalog().metric()))
                +r10Threshold(f,from,to,low,high,"1").substring(1);
    }
    private record R10Reading(String raw,String trusted,String assessment) {
        String body() { return networkBody("'rawReadingId':'%s','trustedReadingId':'%s'",raw,trusted); }
    }
    private R10Reading r10Reading(R10Fixture f,String value,Instant at) throws Exception {
        var t=f.telemetry();
        String raw=r08Id(post(t.url("/observations"),telemetryCapture(t,submission(),value,at),t.capture()),201);
        var accepted=post(t.url("/observations/"+raw+"/assessment"),telemetryAssessment(t.catalog().accepted(),t.catalog().good()),t.qualify());
        assertConfigured(accepted,201);
        return new R10Reading(raw,JsonPath.read(accepted.body(),"$.trustedReadingId"),JsonPath.read(accepted.body(),"$.assessment.id"));
    }
    private static void awaitObservationTime(Instant at) throws InterruptedException {
        long wait=Duration.between(Instant.now(),at.plusMillis(100)).toMillis();
        if(wait>0) Thread.sleep(wait);
    }
    private static String r10Outcome(HttpResponse<String> response,int status,String code,R10Reading reading,int revision) {
        assertConfigured(response,status);
        assertThat(JsonPath.<String>read(response.body(),"$.outcomeCode")).isEqualTo(code);
        assertThat(JsonPath.<String>read(response.body(),"$.rawReadingId")).isEqualTo(reading.raw());
        assertThat(JsonPath.<String>read(response.body(),"$.trustedReadingId")).isEqualTo(reading.trusted());
        assertThat(JsonPath.<String>read(response.body(),"$.assessmentId")).isEqualTo(reading.assessment());
        assertThat(JsonPath.<Integer>read(response.body(),"$.revisionNumber")).isEqualTo(revision);
        assertThat(JsonPath.<Object>read(response.body(),"$.alarmId")!=null).isEqualTo(!"IN_RANGE".equals(code));
        assertThat(JsonPath.<Object>read(response.body(),"$.candidateId")!=null).isEqualTo(!"IN_RANGE".equals(code));
        assertThat(JsonPath.<Object>read(response.body(),"$.raisedEventId")!=null).isEqualTo(!"IN_RANGE".equals(code));
        return JsonPath.read(response.body(),"$.id");
    }

    @Test
    void evaluatesVersionedPressureThresholdsAndRaisesScopedAlarms() throws Exception {
        var f=monitoringFixture(false);
        var t=f.telemetry();
        assertProblem(get(f.url("/rules"),t.read()),403,"ACCESS_DENIED");
        assertProblem(get(f.url("/rules"),f.evaluator()),403,"ACCESS_DENIED");
        assertConfigured(get(f.url("/lookups/severities")+"&language=fr",f.config()),200);
        assertThat(JsonPath.<String>read(get(f.url("/lookups/severities")+"&language=fr",f.config()).body(),"$.items[0].label")).isEqualTo("Avertissement");
        Instant start=Instant.now().truncatedTo(java.time.temporal.ChronoUnit.SECONDS).plusSeconds(12);
        Instant next=start.plusSeconds(4),end=next.plusSeconds(600);
        String input=r10Rule(f,start,next,"50","70");
        assertProblem(post(f.url("/rules"),input,t.read()),403,"ACCESS_DENIED");
        assertProblem(post(f.url("/rules"),input.replace("\"ABSOLUTE\"","\"STANDARD\""),f.config()),400,"INVALID_REQUEST");
        assertProblem(post(f.url("/rules"),input.replace("\"50\"","\"50.1234567891\""),f.config()),400,"INVALID_REQUEST");
        assertProblem(post(f.url("/rules"),input.replace("\"unitId\":\""+t.catalog().unit()+"\"","\"unitId\":\""+t.catalog().wrongUnit()+"\""),f.config()),400,"INVALID_REQUEST");
        assertProblem(post(f.url("/rules"),input.replace("\"bindingId\":\""+t.binding()+"\"","\"bindingId\":\""+Long.MAX_VALUE+"\""),f.config()),403,"ACCESS_DENIED");
        assertProblem(post(f.url("/rules"),r10Rule(f,Instant.now().minusSeconds(60).truncatedTo(java.time.temporal.ChronoUnit.SECONDS),next,"50","70"),f.config()),400,"INVALID_REQUEST");
        // Catalog availability is a prerequisite, not a hidden default.
        jdbc.update("UPDATE T_50_01_01 SET F_08=false WHERE F_01='TYPE' AND F_02='THRESHOLD_BREACH'");
        try {assertProblem(post(f.url("/rules"),input,f.config()),409,"MONITORING_CONFLICT");}
        finally {jdbc.update("UPDATE T_50_01_01 SET F_08=true WHERE F_01='TYPE' AND F_02='THRESHOLD_BREACH'");}
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM T_40_02_03",Long.class)).isZero();
        // Set the finite revision window immediately before successful configuration.
        start=Instant.now().truncatedTo(java.time.temporal.ChronoUnit.SECONDS).plusSeconds(5);
        next=start.plusSeconds(4);end=next.plusSeconds(600);
        var created=post(f.url("/rules"),r10Rule(f,start,next,"50","70"),f.config());
        assertConfigured(created,201);
        String rule=JsonPath.read(created.body(),"$.rule.id"),firstThreshold=JsonPath.read(created.body(),"$.threshold.id");
        assertThat(JsonPath.<String>read(created.body(),"$.rule.bindingId")).isEqualTo(t.binding());
        String history=f.url("/rules/"+rule+"/thresholds");
        assertProblem(post(history,r10Threshold(f,start.plusSeconds(1),end,"50","80","1"),f.config()),409,"MONITORING_CONFLICT");
        var appended=post(history,r10Threshold(f,next,end,"50","80","1"),f.config());
        assertConfigured(appended,201);
        String secondThreshold=JsonPath.read(appended.body(),"$.id");
        assertThat(JsonPath.<Integer>read(appended.body(),"$.revisionNumber")).isEqualTo(2);
        assertThat(JsonPath.<List<Object>>read(get(history,f.config()).body(),"$.items")).hasSize(2);
        assertThat(JsonPath.<List<Object>>read(get(history+"&afterId="+firstThreshold,f.config()).body(),"$.items")).hasSize(1);
        assertThat(JsonPath.<String>read(get(f.url("/rules")+"&language=fr",f.config()).body(),"$.items[0].label")).isEqualTo("Limites de pression");
        assertThat(JsonPath.<List<Object>>read(get(f.url("/rules")+"&afterId="+rule,f.config()).body(),"$.items")).isEmpty();
        assertProblem(get("/v1/monitoring/systems/"+t.otherSystem()+"/rules/"+rule+"/thresholds?companyId="+t.company(),f.config()),403,"ACCESS_DENIED");
        assertProblem(get("/v1/monitoring/systems/"+t.foreignSystem()+"/rules?companyId="+t.company(),f.config()),403,"ACCESS_DENIED");
        awaitObservationTime(next.plusSeconds(1));
        var in=r10Reading(f,"60",start.plusSeconds(1));
        String evaluation=f.url("/rules/"+rule+"/evaluations");
        assertProblem(post(evaluation,in.body(),f.evaluator()),403,"ACCESS_DENIED");
        long readGrant=monitoringReadGrant(f);
        assertProblem(post(evaluation,in.body(),f.config()),403,"ACCESS_DENIED");
        assertProblem(post(evaluation,in.body(),f.other()),403,"ACCESS_DENIED");
        r10Outcome(post(evaluation,in.body(),f.evaluator()),201,"IN_RANGE",in,1);
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM T_50_01_02",Long.class)).isZero();
        for(String value:List.of("49","71")){
            var edge=r10Reading(f,value,start.plusSeconds(2));
            r10Outcome(post(evaluation,edge.body(),f.evaluator()),201,"IN_RANGE",edge,1);
        }
        var low=r10Reading(f,"48.999999999",start.plusSeconds(2));
        var high=r10Reading(f,"71.000000001",start.plusSeconds(3));
        var first=post(evaluation,low.body(),f.evaluator());
        String lowEval=r10Outcome(first,201,"BELOW_LIMIT",low,1);
        String alarm=JsonPath.read(first.body(),"$.alarmId");
        String candidate=JsonPath.read(first.body(),"$.candidateId");
        assertThat(JsonPath.<String>read(first.body(),"$.thresholdId")).isEqualTo(firstThreshold);
        assertThat(JsonPath.<String>read(first.body(),"$.numericValue")).isEqualTo("48.999999999");
        var replay=post(evaluation,low.body(),f.evaluator());
        assertConfigured(replay,200);assertThat(replay.body()).isEqualTo(first.body());
        assertProblem(post(evaluation,low.body().replace("Synthetic topology test","Different reason"),f.evaluator()),409,"MONITORING_CONFLICT");
        assertProblem(post(evaluation,low.body().replace("\"rawReadingId\":\""+low.raw()+"\"","\"rawReadingId\":\""+Long.MAX_VALUE+"\""),f.evaluator()),403,"ACCESS_DENIED");
        assertProblem(post("/v1/monitoring/systems/"+t.otherSystem()+"/rules/"+rule+"/evaluations?companyId="+t.company(),low.body(),f.evaluator()),403,"ACCESS_DENIED");
        assertThat(jdbc.queryForObject("SELECT F_12 FROM T_40_02_05 WHERE F_00=?",Long.class,Long.valueOf(lowEval))).isEqualTo(Long.valueOf(firstThreshold));
        assertThat(jdbc.queryForObject("SELECT F_10 FROM T_40_02_05 WHERE F_00=?",Long.class,Long.valueOf(lowEval))).isEqualTo(Long.valueOf(low.trusted()));
        assertThat(jdbc.queryForObject("SELECT F_05 FROM T_40_02_08 WHERE F_00=?",Long.class,Long.valueOf(candidate))).isEqualTo(Long.valueOf(lowEval));
        assertThat(jdbc.queryForObject("SELECT F_10 FROM T_50_01_02 WHERE F_00=?",Long.class,Long.valueOf(alarm))).isEqualTo(Long.valueOf(candidate));
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM T_50_01_03 WHERE F_07=? AND F_01=1 AND F_02='RAISED'",Long.class,Long.valueOf(alarm))).isOne();
        var highResult=post(evaluation,high.body(),f.evaluator());
        r10Outcome(highResult,201,"ABOVE_LIMIT",high,1);
        assertThat(JsonPath.<String>read(highResult.body(),"$.alarmId")).isNotEqualTo(alarm);
        var newer=r10Reading(f,"75",next);
        var newerResult=post(evaluation,newer.body(),f.evaluator());
        r10Outcome(newerResult,201,"IN_RANGE",newer,2);
        assertThat(JsonPath.<String>read(newerResult.body(),"$.thresholdId")).isEqualTo(secondThreshold);
        assertProblem(post(evaluation,networkBody("'rawReadingId':'%s','trustedReadingId':'%s'",low.raw(),high.trusted()),f.evaluator()),403,"ACCESS_DENIED");
        String pending=r08Id(post(t.url("/observations"),telemetryCapture(t,submission(),"80",next),t.capture()),201);
        assertProblem(post(evaluation,networkBody("'rawReadingId':'%s','trustedReadingId':'%s'",pending,Long.MAX_VALUE),f.evaluator()),409,"MONITORING_CONFLICT");
        assertConfigured(post(t.url("/observations/"+pending+"/assessment"),telemetryAssessment(t.catalog().rejected(),t.catalog().bad()),t.qualify()),201);
        assertProblem(post(evaluation,networkBody("'rawReadingId':'%s','trustedReadingId':'%s'",pending,Long.MAX_VALUE),f.evaluator()),409,"MONITORING_CONFLICT");
        long suspect=new TransactionTemplate(transactions).execute(tx -> {
            var flag=new dz.sh.hyflo.modules.operation.telemetry.domain.model.QualityFlag("SUSPECT",null,null,"Suspect",null,null,null,true,"INFO");
            entityManager.persist(flag);
            return flag.getId();
        });
        String suspectRaw=r08Id(post(t.url("/observations"),telemetryCapture(t,submission(),"83",next),t.capture()),201);
        var suspectAccepted=post(t.url("/observations/"+suspectRaw+"/assessment"),telemetryAssessment(t.catalog().accepted(),suspect),t.qualify());
        assertConfigured(suspectAccepted,201);
        String suspectTrusted=JsonPath.read(suspectAccepted.body(),"$.trustedReadingId");
        assertProblem(post(evaluation,networkBody("'rawReadingId':'%s','trustedReadingId':'%s'",suspectRaw,suspectTrusted),f.evaluator()),400,"INVALID_REQUEST");

        // A legacy rule with matching target but no explicit owner/binding must not be listed or evaluated.
        long legacy=new TransactionTemplate(transactions).execute(tx -> {
            var legacyRule=new dz.sh.hyflo.modules.operation.monitoring.domain.model.MonitoringRule(
                    "R10_LEGACY",null,null,"Unpinned legacy rule","PIPELINE_SYSTEM","LEGACY_PRESSURE",true,
                    f.configId(),t.system(),Long.valueOf(t.point()));
            entityManager.persist(legacyRule);
            return legacyRule.getId();
        });
        assertThat(JsonPath.<List<Object>>read(get(f.url("/rules"),f.config()).body(),"$.items")).hasSize(1);
        assertProblem(post(f.url("/rules/"+legacy+"/evaluations"),low.body(),f.evaluator()),403,"ACCESS_DENIED");

        // Test actual 50-row keyset limit using isolated catalog fixtures, with exact Alarm severity mapping.
        new TransactionTemplate(transactions).executeWithoutResult(tx -> {
            for(int n=0;n<50;n++){
                String code="R10_CATALOG_"+n;
                entityManager.persist(new dz.sh.hyflo.modules.operation.monitoring.domain.model.MonitoringSeverity(code,null,null,code,null,null,null,true));
                entityManager.persist(new AlarmClassification("SEVERITY",code,null,null,code,null,null,true));
            }
        });
        var page=get(f.url("/lookups/severities"),f.config());
        assertConfigured(page,200);
        assertThat(JsonPath.<List<Object>>read(page.body(),"$.items")).hasSize(50);
        String cursor=JsonPath.read(page.body(),"$.nextAfterId");
        assertThat(cursor).isEqualTo(JsonPath.<String>read(page.body(),"$.items[49].id"));
        var tail=get(f.url("/lookups/severities")+"&afterId="+cursor,f.config());
        assertConfigured(tail,200);
        assertThat(JsonPath.<List<Object>>read(tail.body(),"$.items")).hasSize(1);
        assertThat(JsonPath.<Object>read(tail.body(),"$.nextAfterId")).isNull();
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM T_40_02_05",Long.class)).isEqualTo(6L);
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM T_50_01_02",Long.class)).isEqualTo(2L);
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM T_20_02_01 WHERE F_01='monitoring' AND F_02='threshold.evaluate'",Long.class)).isEqualTo(6L);
        // Remove only the ordinary network scope first, while both business permissions remain effective.
        long scopeGrant=jdbc.queryForObject("SELECT g.F_00 FROM T_10_01_15 g JOIN T_10_01_04 r ON r.F_00=g.F_09 WHERE g.F_08=? AND r.F_01='R08_NETWORK'",Long.class,f.evaluatorId());
        assertConfigured(post(alarmGrants(f.evaluatorId())+"/"+scopeGrant+"/revoke?companyId="+t.company(),"",t.admin()),204);
        assertProblem(post(evaluation,low.body(),f.evaluator()),403,"ACCESS_DENIED");
        // Restore an ordinary synthetic scope grant to isolate independent telemetry.read revocation.
        new TransactionTemplate(transactions).executeWithoutResult(tx -> {
            var role=entityManager.find(UserRoleGrant.class,scopeGrant).getRole();
            long actor=jdbc.queryForObject("SELECT F_00 FROM T_10_01_08 WHERE F_01='map-bootstrap'",Long.class);
            grant(entityManager.find(User.class,f.evaluatorId()),role,AuthorizationScope.global(t.company()),
                    Instant.now().minusSeconds(1),null,entityManager.find(User.class,actor));
        });
        assertConfigured(post(evaluation,low.body(),f.evaluator()),200);
        assertConfigured(post(alarmGrants(f.evaluatorId())+"/"+readGrant+"/revoke?companyId="+t.company(),"",t.admin()),204);
        assertProblem(post(evaluation,low.body(),f.evaluator()),403,"ACCESS_DENIED");
        var api=get("/api-docs",t.admin());assertThat(api.statusCode()).isEqualTo(200);
        Map<String,Object> paths=JsonPath.read(api.body(),"$.paths");
        String prefix="/v1/monitoring/systems/{pipelineSystemId}";
        assertThat(paths).containsKeys(prefix+"/lookups/{catalog}",prefix+"/rules",prefix+"/rules/{ruleId}/thresholds",
                prefix+"/rules/{ruleId}/evaluations","/v1/identity/users/{userId}/role-grants/monitoring-initialize");
        assertThat(paths.get(prefix+"/rules").toString()).contains("get=","post=");
    }

    @Test
    void serializesMonitoringAppointmentsAndEvaluationReplayWithAtomicAudit() throws Exception {
        var f=monitoringFixture(true);
        monitoringReadGrant(f);
        Instant start=Instant.now().truncatedTo(java.time.temporal.ChronoUnit.SECONDS).plusSeconds(3);
        var created=post(f.url("/rules"),r10Rule(f,start,start.plusSeconds(600),"50","70"),f.config());
        assertConfigured(created,201);
        String rule=JsonPath.read(created.body(),"$.rule.id");
        awaitObservationTime(start.plusSeconds(1));
        var reading=r10Reading(f,"80",start.plusSeconds(1));
        String endpoint=f.url("/rules/"+rule+"/evaluations");
        jdbc.execute("CREATE TRIGGER hyflo_test_r10_evaluation BEFORE INSERT ON T_20_02_02 FOR EACH ROW "
                +"SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT='synthetic monitoring audit failure'");
        try {assertProblem(post(endpoint,reading.body(),f.evaluator()),503,"IDENTITY_UNAVAILABLE");}
        finally {jdbc.execute("DROP TRIGGER hyflo_test_r10_evaluation");}
        for(String table:List.of("T_40_02_05","T_40_02_08","T_50_01_02","T_50_01_03"))
            assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM "+table,Long.class)).isZero();
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM T_20_02_01 WHERE F_01='monitoring' AND F_02='threshold.evaluate'",Long.class)).isZero();
        jdbc.execute("CREATE TRIGGER hyflo_test_r10_raise BEFORE INSERT ON T_50_01_03 FOR EACH ROW "
                +"SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT='synthetic alarm lifecycle failure'");
        try {assertProblem(post(endpoint,reading.body(),f.evaluator()),503,"IDENTITY_UNAVAILABLE");}
        finally {jdbc.execute("DROP TRIGGER hyflo_test_r10_raise");}
        for(String table:List.of("T_40_02_05","T_40_02_08","T_50_01_02","T_50_01_03"))
            assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM "+table,Long.class)).isZero();
        var a=client.sendAsync(postRequest(endpoint,reading.body(),f.evaluator()),HttpResponse.BodyHandlers.ofString());
        var b=client.sendAsync(postRequest(endpoint,reading.body(),f.evaluator()),HttpResponse.BodyHandlers.ofString());
        var left=a.get(25,java.util.concurrent.TimeUnit.SECONDS);
        var right=b.get(25,java.util.concurrent.TimeUnit.SECONDS);
        assertThat(List.of(left.statusCode(),right.statusCode())).containsExactlyInAnyOrder(201,200);
        assertThat(left.body()).isEqualTo(right.body());
        r10Outcome(left,left.statusCode(),"ABOVE_LIMIT",reading,1);
        for(String table:List.of("T_40_02_05","T_40_02_08","T_50_01_02","T_50_01_03"))
            assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM "+table,Long.class)).isOne();
        var another=r10Reading(f,"81",start.plusSeconds(1));
        jdbc.update("UPDATE T_10_01_15 SET F_02=? WHERE F_00=?",Timestamp.from(Instant.now().plusSeconds(5)),f.evaluateGrant());
        var waiting=new java.util.concurrent.atomic.AtomicReference<java.util.concurrent.CompletableFuture<HttpResponse<String>>>();
        new TransactionTemplate(transactions).executeWithoutResult(tx -> {
            jdbc.queryForObject("SELECT F_00 FROM T_40_02_03 WHERE F_00=? FOR UPDATE",Long.class,Long.valueOf(rule));
            waiting.set(client.sendAsync(postRequest(endpoint,another.body(),f.evaluator()),HttpResponse.BodyHandlers.ofString()));
            try {Thread.sleep(1000);assertThat(waiting.get().isDone()).isFalse();Thread.sleep(5000);assertThat(waiting.get().isDone()).isFalse();}
            catch(InterruptedException ex){Thread.currentThread().interrupt();throw new AssertionError(ex);}
        });
        assertProblem(waiting.get().get(25,java.util.concurrent.TimeUnit.SECONDS),403,"ACCESS_DENIED");
        assertProblem(post(endpoint,reading.body(),f.evaluator()),403,"ACCESS_DENIED");
        for(String table:List.of("T_40_02_05","T_40_02_08","T_50_01_02","T_50_01_03"))
            assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM "+table,Long.class)).isOne();
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM T_20_02_01 WHERE F_01='monitoring' AND F_02='threshold.evaluate'",Long.class)).isOne();
    }

    private long r11Role(R10Fixture f,String capability) throws Exception {
        long role=responseId(post("/v1/platform/roles",networkBody(
                "'code':'R11_%s','displayName':'Synthetic alarm role','platformRole':false",
                capability.substring("alarm.".length()).toUpperCase(java.util.Locale.ROOT)),f.telemetry().admin()),201);
        long permission=jdbc.queryForObject("SELECT F_00 FROM T_10_01_09 WHERE F_01=?",Long.class,capability);
        assertConfigured(post("/v1/platform/roles/"+role+"/permissions/"+permission+"/associate",
                "{\"reason\":\"Synthetic alarm role setup\"}",f.telemetry().admin()),204);
        return role;
    }
    private static String r11Appointment(long user,long company) {
        return alarmGrants(user)+"/alarm-acknowledger-initialize?companyId="+company;
    }
    private static String r11Url(R10Fixture f,String suffix) {
        return "/v1/alarms/systems/"+f.telemetry().system()+"/my-alarms"+suffix+"?companyId="+f.telemetry().company();
    }
    private long r11Grant(R10Fixture f,long user,long role) {
        long admin=jdbc.queryForObject("SELECT F_00 FROM T_10_01_08 WHERE F_01='map-bootstrap'",Long.class);
        return new TransactionTemplate(transactions).execute(tx ->
            grant(entityManager.find(User.class,user),entityManager.find(Role.class,role),
                    AuthorizationScope.global(f.telemetry().company()),Instant.now().minusSeconds(1),null,
                    entityManager.find(User.class,admin)).getId());
    }
    private void r11Status(String code,boolean active) {
        new TransactionTemplate(transactions).executeWithoutResult(tx ->
                entityManager.persist(new AlarmClassification("STATUS",code,null,null,code,null,null,active)));
    }
    private String r11Rule(R10Fixture f,Instant start) throws Exception {
        var created=post(f.url("/rules"),r10Rule(f,start,start.plusSeconds(600),"50","70"),f.config());
        assertConfigured(created,201);
        awaitObservationTime(start.plusSeconds(1));
        return JsonPath.read(created.body(),"$.rule.id");
    }
    private void r11Denied(R10Fixture f,String alarm,String token,int status,String code) throws Exception {
        for(String suffix:List.of("","/count","/"+alarm)){
            var response=get(r11Url(f,suffix),token);
            assertProblem(response,status,code);
            assertThat(response.body()).doesNotContain("activeCount","alarmNumber","trustedReadingId","history");
        }
        var denied=post(r11Url(f,"/"+alarm+"/acknowledgments"),"{\"reason\":\"Operator reviewed\"}",token);
        assertProblem(denied,status,code);
        assertThat(denied.body()).doesNotContain("activeCount","alarmNumber","trustedReadingId","history");
    }
    private long r11ScopeRole(R10Fixture f,long user,String code,String capability,long system) {
        long admin=jdbc.queryForObject("SELECT F_00 FROM T_10_01_08 WHERE F_01='map-bootstrap'",Long.class);
        return new TransactionTemplate(transactions).execute(tx ->
            grant(entityManager.find(User.class,user),role(code,permission(capability)),
                    AuthorizationScope.pipelineSystem(f.telemetry().company(),system),Instant.now().minusSeconds(1),Instant.now().plusSeconds(3600),
                    entityManager.find(User.class,admin)).getId());
    }
    private void r11AssertHistoryRow(String body,String path,long alarm,int sequence,String kind,long actor,String reason) {
        assertThat(JsonPath.<String>read(body,path+".id")).isEqualTo(Long.toString(jdbc.queryForObject("SELECT F_00 FROM T_50_01_03 WHERE F_07=? AND F_01=?",Long.class,alarm,sequence)));
        assertThat(JsonPath.<Integer>read(body,path+".sequence")).isEqualTo(sequence);
        assertThat(JsonPath.<String>read(body,path+".eventKind")).isEqualTo(kind);
        assertThat(JsonPath.<String>read(body,path+".status.code")).isEqualTo(kind);
        assertThat(JsonPath.<String>read(body,path+".actorId")).isEqualTo(Long.toString(actor));
        assertThat(JsonPath.<String>read(body,path+".reason")).isEqualTo(reason);
        assertThat(jdbc.queryForObject("SELECT F_05 FROM T_50_01_03 WHERE F_07=? AND F_01=?",Long.class,alarm,sequence)).isEqualTo(actor);
        assertThat(jdbc.queryForObject("SELECT F_04 FROM T_50_01_03 WHERE F_07=? AND F_01=?",String.class,alarm,sequence)).isEqualTo(reason);
        assertThat(Instant.parse(JsonPath.<String>read(body,path+".occurredAt")))
                .isEqualTo(jdbc.queryForObject("SELECT F_03 FROM T_50_01_03 WHERE F_07=? AND F_01=?",Timestamp.class,alarm,sequence).toInstant());
    }
    @Test
    void listsPersonalMonitoringAlarmsWithConsistentCountAndAcknowledgment() throws Exception {
        var f=monitoringFixture(false);
        var t=f.telemetry();
        long reader=r11Role(f,"alarm.read"),writer=r11Role(f,"alarm.acknowledge");
        assertConfigured(post(alarmAppointment(f.evaluatorId(),t.company()),appointmentBody(reader),t.admin()),201);
        assertProblem(get(r11Url(f,"/count"),f.evaluator()),403,"ACCESS_DENIED");
        monitoringReadGrant(f);
        long readUser=jdbc.queryForObject("SELECT F_00 FROM T_10_01_08 WHERE F_01='r08-reader'",Long.class);
        long personalReadGrant=r11Grant(f,readUser,reader);
        assertConfigured(post(r11Appointment(f.evaluatorId(),t.company()),appointmentBody(writer),t.admin()),201);
        r11Status("ACKNOWLEDGED",true);
        r11Status("CLEARED",true);
        r11Status("CLOSED",true);
        Instant start=Instant.now().truncatedTo(java.time.temporal.ChronoUnit.SECONDS).plusSeconds(3);
        String rule=r11Rule(f,start),endpoint=f.url("/rules/"+rule+"/evaluations");
        var inside=r10Reading(f,"60",start.plusSeconds(1));
        r10Outcome(post(endpoint,inside.body(),f.evaluator()),201,"IN_RANGE",inside,1);
        assertThat(JsonPath.<Integer>read(get(r11Url(f,"/count"),f.evaluator()).body(),"$.activeCount")).isZero();
        String first=null,last=null;
        R10Reading firstReading=null;
        String firstEvaluation=null,firstThreshold=null,firstCandidate=null,firstRaisedEvent=null;
        for(int i=0;i<52;i++){
            var reading=r10Reading(f,"80",start.plusSeconds(1));
            var response=post(endpoint,reading.body(),f.evaluator());
            assertConfigured(response,201);
            last=JsonPath.read(response.body(),"$.alarmId");
            if(i==0){first=last;firstReading=reading;firstEvaluation=JsonPath.read(response.body(),"$.id");
                firstThreshold=JsonPath.read(response.body(),"$.thresholdId");firstCandidate=JsonPath.read(response.body(),"$.candidateId");
                firstRaisedEvent=JsonPath.read(response.body(),"$.raisedEventId");}
            String sourceKey="R10.T"+JsonPath.<String>read(response.body(),"$.thresholdId")+".R"+reading.trusted();
            assertThat(jdbc.queryForObject("SELECT F_05 FROM T_50_01_02 WHERE F_00=?",String.class,Long.valueOf(last))).isEqualTo(sourceKey);
        }
        final long inactive=Long.parseLong(last);
        new TransactionTemplate(transactions).executeWithoutResult(tx -> {
            var alarm=entityManager.find(Alarm.class,inactive);
            var cleared=entityManager.createQuery("from AlarmClassification where scopeCode='STATUS' and code='CLEARED'",AlarmClassification.class).getSingleResult();
            entityManager.persist(new AlarmLifecycleEvent(2,"CLEARED",Instant.now(),"Synthetic cleared evidence",f.evaluatorId(),cleared,alarm));
        });
        var page=get(r11Url(f,""),f.evaluator());
        assertConfigured(page,200);
        assertThat(JsonPath.<Integer>read(page.body(),"$.activeCount")).isEqualTo(51);
        List<String> ids=JsonPath.read(page.body(),"$.items[*].alarmId");
        assertThat(ids).hasSize(50).doesNotHaveDuplicates().contains(first);
        String cursor=JsonPath.read(page.body(),"$.nextAfterId");
        var tail=get(r11Url(f,"")+"&afterId="+cursor,t.read());
        assertConfigured(tail,200);
        assertThat(JsonPath.<Integer>read(tail.body(),"$.activeCount")).isEqualTo(51);
        List<String> tailIds=JsonPath.read(tail.body(),"$.items[*].alarmId");
        assertThat(tailIds).hasSize(1).doesNotContainAnyElementsOf(ids);
        assertThat(JsonPath.<Object>read(tail.body(),"$.nextAfterId")).isNull();
        var count=get(r11Url(f,"/count"),t.read());
        assertConfigured(count,200);
        assertThat(JsonPath.<Integer>read(count.body(),"$.activeCount")).isEqualTo(51);
        assertConfigured(post(f.url("/rules/"+rule+"/thresholds"),r10Threshold(f,start.plusSeconds(600),start.plusSeconds(1200),"50","90","1"),f.config()),201);
        String detail=r11Url(f,"/"+first),ack=r11Url(f,"/"+first+"/acknowledgments");
        var before=get(detail+"&language=ar",t.read());
        assertConfigured(before,200);
        assertThat(JsonPath.<String>read(before.body(),"$.alarm.source.rawReadingId")).isEqualTo(firstReading.raw());
        assertThat(JsonPath.<String>read(before.body(),"$.alarm.source.trustedReadingId")).isEqualTo(firstReading.trusted());
        assertThat(JsonPath.<String>read(before.body(),"$.alarm.source.numericValue")).isEqualTo("80");
        assertThat(JsonPath.<Integer>read(before.body(),"$.alarm.source.revisionNumber")).isOne();
        long firstId=Long.parseLong(first);
        assertThat(JsonPath.<String>read(before.body(),"$.companyId")).isEqualTo(Long.toString(t.company()));
        assertThat(JsonPath.<String>read(before.body(),"$.pipelineSystemId")).isEqualTo(Long.toString(t.system()));
        assertThat(JsonPath.<String>read(before.body(),"$.alarm.alarmId")).isEqualTo(first);
        assertThat(JsonPath.<String>read(before.body(),"$.alarm.alarmNumber")).isEqualTo("R10.T"+firstThreshold+".R"+firstReading.trusted());
        assertThat(JsonPath.<String>read(before.body(),"$.alarm.source.evaluationId")).isEqualTo(firstEvaluation);
        assertThat(JsonPath.<String>read(before.body(),"$.alarm.source.thresholdId")).isEqualTo(firstThreshold);
        assertThat(JsonPath.<String>read(before.body(),"$.alarm.source.candidateId")).isEqualTo(firstCandidate);
        assertThat(JsonPath.<String>read(before.body(),"$.alarm.source.ruleId")).isEqualTo(rule);
        assertThat(JsonPath.<String>read(before.body(),"$.alarm.source.pointId")).isEqualTo(t.point());
        assertThat(JsonPath.<String>read(before.body(),"$.alarm.source.bindingId")).isEqualTo(t.binding());
        assertThat(JsonPath.<String>read(before.body(),"$.alarm.source.assessmentId")).isEqualTo(firstReading.assessment());
        assertThat(JsonPath.<String>read(before.body(),"$.alarm.source.unitId")).isEqualTo(Long.toString(t.catalog().unit()));
        assertThat(JsonPath.<String>read(before.body(),"$.alarm.source.lowValue")).isEqualTo("50");
        assertThat(JsonPath.<String>read(before.body(),"$.alarm.source.tolerance")).isEqualTo("1");
        assertThat(JsonPath.<String>read(before.body(),"$.alarm.source.pressureBasis")).isEqualTo("ABSOLUTE");
        assertThat(JsonPath.<String>read(before.body(),"$.alarm.source.outcomeCode")).isEqualTo("ABOVE_LIMIT");
        assertThat(Instant.parse(JsonPath.<String>read(before.body(),"$.alarm.source.observedAt"))).isEqualTo(start.plusSeconds(1));
        assertThat(JsonPath.<String>read(before.body(),"$.alarm.source.evaluatedAt")).isEqualTo(JsonPath.<String>read(before.body(),"$.alarm.raisedAt"));
        assertThat(JsonPath.<String>read(before.body(),"$.alarm.type.label")).isEqualTo("Threshold breach");
        assertThat(JsonPath.<String>read(before.body(),"$.alarm.severity.label")).isEqualTo("Warning");
        assertThat(JsonPath.<String>read(before.body(),"$.alarm.status.label")).isEqualTo("Raised");
        jdbc.update("UPDATE T_50_01_01 SET F_04='Alarme levee' WHERE F_01='STATUS' AND F_02='RAISED'");
        var french=get(detail+"&language=fr",t.read());
        assertConfigured(french,200);
        assertThat(JsonPath.<String>read(french.body(),"$.alarm.status.label")).isEqualTo("Alarme levee");
        assertThat(JsonPath.<String>read(french.body(),"$.alarm.type.label")).isEqualTo("Threshold breach");
        assertThat(JsonPath.<String>read(before.body(),"$.history[0].id")).isEqualTo(firstRaisedEvent);
        r11AssertHistoryRow(before.body(),"$.history[0]",firstId,1,"RAISED",f.evaluatorId(),"ABOVE_LIMIT");
        assertThat(jdbc.queryForObject("SELECT COUNT(DISTINCT F_05) FROM T_50_01_02 WHERE F_04='MONITORING'",Long.class)).isEqualTo(52);

        assertThat(JsonPath.<String>read(before.body(),"$.alarm.source.highValue")).isEqualTo("70");
        assertThat(JsonPath.<Boolean>read(before.body(),"$.alarm.canAcknowledge")).isFalse();
        assertProblem(get(r11Url(f,"/"+inactive),f.evaluator()),403,"ACCESS_DENIED");
        assertProblem(get(r11Url(f,"/9223372036854775807"),f.evaluator()),403,"ACCESS_DENIED");
        assertProblem(get(detail.replace("/systems/"+t.system()+"/","/systems/"+t.foreignSystem()+"/"),f.evaluator()),403,"ACCESS_DENIED");
        String reason="{\"reason\":\"Operator reviewed\"}";
        String otherDetail=detail.replace("/systems/"+t.system()+"/","/systems/"+t.otherSystem()+"/");
        assertProblem(get(otherDetail,f.evaluator()),403,"ACCESS_DENIED");
        assertProblem(post(otherDetail.replace("?","/acknowledgments?"),reason,f.evaluator()),403,"ACCESS_DENIED");
        var emptyOther=get(r11Url(f,"/count").replace("/systems/"+t.system()+"/","/systems/"+t.otherSystem()+"/"),f.evaluator());
        assertConfigured(emptyOther,200);
        assertThat(JsonPath.<Integer>read(emptyOther.body(),"$.activeCount")).isZero();
        long telemetryRole=new TransactionTemplate(transactions).execute(tx -> entityManager.find(UserRoleGrant.class,t.readGrant()).getRole().getId());
        long limited=createAccount(t.company(),"r11-limited");
        r11Grant(f,limited,reader);r11Grant(f,limited,writer);r11Grant(f,limited,telemetryRole);
        String limitedToken=login("r11-limited");
        r11ScopeRole(f,limited,"R11_ONLY_SCOPE",OperatingScopeQueryService.READ,t.system());
        r11Denied(f,first,limitedToken,403,"ACCESS_DENIED");
        long networkOnly=createAccount(t.company(),"r11-network-only");
        r11Grant(f,networkOnly,reader);r11Grant(f,networkOnly,writer);r11Grant(f,networkOnly,telemetryRole);
        r11ScopeRole(f,networkOnly,"R11_ONLY_NETWORK",CapabilityManifest.NETWORK_READ,t.system());
        r11Denied(f,first,login("r11-network-only"),403,"ACCESS_DENIED");
        r11ScopeRole(f,limited,"R11_OTHER_NETWORK",CapabilityManifest.NETWORK_READ,t.otherSystem());
        r11ScopeRole(f,limited,"R11_OTHER_SCOPE",OperatingScopeQueryService.READ,t.otherSystem());
        r11Denied(f,first,limitedToken,403,"ACCESS_DENIED");
        var scopedCount=get(r11Url(f,"/count").replace("/systems/"+t.system()+"/","/systems/"+t.otherSystem()+"/"),limitedToken);
        assertConfigured(scopedCount,200);
        assertThat(JsonPath.<Integer>read(scopedCount.body(),"$.activeCount")).isZero();
        long machine=createAccount(t.company(),"r11-machine");
        r11Grant(f,machine,reader);r11Grant(f,machine,writer);r11Grant(f,machine,telemetryRole);
        long networkRole=new TransactionTemplate(transactions).execute(tx -> entityManager.createQuery("select r from Role r where r.code='R08_NETWORK'",Role.class).getSingleResult().getId());
        r11Grant(f,machine,networkRole);
        jdbc.update("UPDATE T_10_01_08 SET F_08=(SELECT F_00 FROM T_10_01_07 WHERE F_01='SERVICE') WHERE F_00=?",machine);
        r11Denied(f,first,login("r11-machine"),403,"ACCESS_DENIED");
        r11Denied(f,first,login("r08-foreign"),403,"ACCESS_DENIED");
        r11Denied(f,first,null,401,"AUTHENTICATION_REQUIRED");
        String expiredToken=login("r10-eval"),revokedToken=login("r10-eval");
        jdbc.update("UPDATE T_10_01_11 SET F_02=TIMESTAMPADD(MICROSECOND,1,F_01) WHERE F_00=?",tokens.verify(expiredToken,Instant.now()).sessionId());
        jdbc.update("UPDATE T_10_01_11 SET F_03=? WHERE F_00=?",Timestamp.from(Instant.now()),tokens.verify(revokedToken,Instant.now()).sessionId());
        r11Denied(f,first,expiredToken,401,"AUTHENTICATION_REQUIRED");
        r11Denied(f,first,revokedToken,401,"AUTHENTICATION_REQUIRED");
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM T_50_01_03 WHERE F_07=?",Long.class,firstId)).isOne();
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM T_20_02_01 WHERE F_02='alarm.acknowledge'",Long.class)).isZero();

        assertProblem(post(ack,reason,t.read()),403,"ACCESS_DENIED");
        assertConfigured(post(ack,"{\"reason\":\" \"}",f.evaluator()),400);
        assertConfigured(post(ack,"{\"reason\":\"Reviewed\",\"actorId\":\"1\"}",f.evaluator()),400);
        var applied=post(ack,reason,f.evaluator());
        assertConfigured(applied,200);
        assertThat(JsonPath.<Boolean>read(applied.body(),"$.replay")).isFalse();
        assertThat(JsonPath.<String>read(applied.body(),"$.detail.alarm.status.code")).isEqualTo("ACKNOWLEDGED");
        assertThat(JsonPath.<List<Integer>>read(applied.body(),"$.detail.history[*].sequence")).containsExactly(1,2);
        r11AssertHistoryRow(applied.body(),"$.detail.history[0]",firstId,1,"RAISED",f.evaluatorId(),"ABOVE_LIMIT");
        r11AssertHistoryRow(applied.body(),"$.detail.history[1]",firstId,2,"ACKNOWLEDGED",f.evaluatorId(),"Operator reviewed");
        assertThat(JsonPath.<String>read(applied.body(),"$.detail.history[0].id")).isEqualTo(firstRaisedEvent);
        String ackEvent=JsonPath.read(applied.body(),"$.detail.history[1].id");
        long auditId=jdbc.queryForObject("SELECT F_00 FROM T_20_02_01 WHERE F_01='alarm' AND F_02='alarm.acknowledge' AND F_04='alarm' AND F_05='AlarmLifecycleEvent' AND F_06=? AND F_07='SUCCESS' AND F_10=?",Long.class,Long.valueOf(ackEvent),f.evaluatorId());
        assertThat(jdbc.queryForObject("SELECT F_08 FROM T_20_02_01 WHERE F_00=?",Timestamp.class,auditId).toInstant())
                .isEqualTo(Instant.parse(JsonPath.<String>read(applied.body(),"$.detail.history[1].occurredAt")));
        assertThat(jdbc.queryForObject("SELECT F_09 FROM T_20_02_01 WHERE F_00=?",String.class,auditId))
                .isEqualTo(jdbc.queryForObject("SELECT F_08 FROM T_50_01_02 WHERE F_00=?",String.class,firstId));
        assertThat(jdbc.queryForList("SELECT CONCAT(F_01,'=',F_03) FROM T_20_02_02 WHERE F_05=? AND F_02 IS NULL AND F_04=false",String.class,auditId))
                .containsExactlyInAnyOrder("companyId="+t.company(),"pipelineSystemId="+t.system(),"alarmId="+first,
                        "previousStatus=RAISED","newStatus=ACKNOWLEDGED","reason=Operator reviewed");
        var repeat=post(ack,reason,f.evaluator());
        assertConfigured(repeat,200);
        assertThat(JsonPath.<Boolean>read(repeat.body(),"$.replay")).isTrue();
        assertProblem(post(ack,"{\"reason\":\"Different\"}",f.evaluator()),409,"ALARM_CONFLICT");
        assertThat(JsonPath.<Integer>read(get(r11Url(f,"/count"),f.evaluator()).body(),"$.activeCount")).isEqualTo(51);
        var replay=post(endpoint,firstReading.body(),f.evaluator());
        assertConfigured(replay,200);
        assertThat(JsonPath.<String>read(replay.body(),"$.alarmId")).isEqualTo(first);
        // Valid closed history remains inactive; unrelated source kinds/keys cannot enter R11.
        long[] excluded=new TransactionTemplate(transactions).execute(tx -> {
            var alarm=entityManager.find(Alarm.class,inactive);
            var closed=entityManager.createQuery("from AlarmClassification where scopeCode='STATUS' and code='CLOSED'",AlarmClassification.class).getSingleResult();
            entityManager.persist(new AlarmLifecycleEvent(3,"CLOSED",Instant.now(),"Synthetic closed evidence",f.evaluatorId(),closed,alarm));
            var legacy=new Alarm("R11_LEGACY","Legacy synthetic alarm",null,"MONITORING","R11_LEGACY",Instant.now(),Instant.now().minusSeconds(1),
                    "legacy-synthetic",t.company(),Long.MAX_VALUE,null,null,null,null,alarm.getTypeAlarmClassification(),alarm.getSeverityAlarmClassification());
            var leak=new Alarm("R11_LEAK","Unsupported synthetic alarm",null,"LEAK","R11_LEAK",Instant.now(),Instant.now().minusSeconds(1),
                    "leak-synthetic",t.company(),null,Long.MAX_VALUE,null,null,null,alarm.getTypeAlarmClassification(),alarm.getSeverityAlarmClassification());
            entityManager.persist(legacy);entityManager.persist(leak);
            return new long[]{legacy.getId(),leak.getId()};
        });
        for(long absent:new long[]{inactive,excluded[0],excluded[1]}){
            assertProblem(get(r11Url(f,"/"+absent),f.evaluator()),403,"ACCESS_DENIED");
            assertProblem(post(r11Url(f,"/"+absent+"/acknowledgments"),reason,f.evaluator()),403,"ACCESS_DENIED");
        }
        assertThat(JsonPath.<Integer>read(get(r11Url(f,"/count"),f.evaluator()).body(),"$.activeCount")).isEqualTo(51);
        // Contradictory retained evidence must fail closed, including exact replay.
        jdbc.update("UPDATE T_50_01_03 SET F_04='SYNTHETIC_CONTRADICTION' WHERE F_07=? AND F_01=1",firstId);
        try {r11Denied(f,first,f.evaluator(),503,"IDENTITY_UNAVAILABLE");}
        finally {jdbc.update("UPDATE T_50_01_03 SET F_04='ABOVE_LIMIT' WHERE F_07=? AND F_01=1",firstId);}
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM T_50_01_03 WHERE F_07=?",Long.class,firstId)).isEqualTo(2);
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM T_20_02_01 WHERE F_02='alarm.acknowledge'",Long.class)).isOne();
        jdbc.update("UPDATE T_10_01_15 SET F_03=?,F_11=? WHERE F_00=?",Timestamp.from(Instant.now()),f.evaluatorId(),personalReadGrant);
        r11Denied(f,first,t.read(),403,"ACCESS_DENIED");
        var api=get("/api-docs",t.admin());
        assertThat(api.statusCode()).isEqualTo(200);
        assertThat(JsonPath.<Map<String,Object>>read(api.body(),"$.paths['/v1/alarms/systems/{pipelineSystemId}/my-alarms/{alarmId}/acknowledgments']")).containsKey("post");
        for(String suffix:List.of("","/count","/{alarmId}"))
            assertThat(JsonPath.<Map<String,Object>>read(api.body(),"$.paths['/v1/alarms/systems/{pipelineSystemId}/my-alarms"+suffix+"']")).containsKey("get");
    }
    @Test
    void serializesAlarmAcknowledgerAppointmentAndAcknowledgmentWithAtomicAudit() throws Exception {
        var f=monitoringFixture(false);
        var t=f.telemetry();
        monitoringReadGrant(f);
        long reader=r11Role(f,"alarm.read"),writer=r11Role(f,"alarm.acknowledge");
        assertConfigured(post(alarmAppointment(f.evaluatorId(),t.company()),appointmentBody(reader),t.admin()),201);
        r11Grant(f,f.otherId(),reader);
        long telemetryRole=new TransactionTemplate(transactions).execute(tx -> entityManager.find(UserRoleGrant.class,t.readGrant()).getRole().getId());
        r11Grant(f,f.otherId(),telemetryRole);
        String appointment=r11Appointment(f.evaluatorId(),t.company());
        long adminId=jdbc.queryForObject("SELECT F_00 FROM T_10_01_08 WHERE F_01='map-bootstrap'",Long.class);
        long foreign=jdbc.queryForObject("SELECT F_00 FROM T_10_01_08 WHERE F_01='r08-foreign'",Long.class);
        assertProblem(post(r11Appointment(adminId,t.company()),appointmentBody(writer),t.admin()),403,"ACCESS_DENIED");
        assertProblem(post(r11Appointment(foreign,t.company()),appointmentBody(writer),t.admin()),403,"ACCESS_DENIED");
        long service=createAccount(t.company(),"r11-appt-service");
        jdbc.update("UPDATE T_10_01_08 SET F_08=(SELECT F_00 FROM T_10_01_07 WHERE F_01='SERVICE') WHERE F_00=?",service);
        assertProblem(post(r11Appointment(service,t.company()),appointmentBody(writer),t.admin()),403,"ACCESS_DENIED");
        assertProblem(post(appointment,appointmentBody(reader),t.admin()),409,"ACCOUNT_OPERATION_REJECTED");
        assertProblem(post(appointment,appointmentBody(writer),f.evaluator()),403,"ACCESS_DENIED");
        jdbc.execute("CREATE TRIGGER hyflo_test_r11_appointment BEFORE INSERT ON T_20_02_02 FOR EACH ROW SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT='synthetic appointment failure'");
        try {assertProblem(post(appointment,appointmentBody(writer),t.admin()),503,"IDENTITY_UNAVAILABLE");}
        finally {jdbc.execute("DROP TRIGGER hyflo_test_r11_appointment");}
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM T_10_01_15 WHERE F_09=?",Long.class,writer)).isZero();
        var a=client.sendAsync(postRequest(appointment,appointmentBody(writer),t.admin()),HttpResponse.BodyHandlers.ofString());
        var b=client.sendAsync(postRequest(r11Appointment(f.otherId(),t.company()),appointmentBody(writer),t.admin()),HttpResponse.BodyHandlers.ofString());
        var left=a.get(25,java.util.concurrent.TimeUnit.SECONDS);
        var right=b.get(25,java.util.concurrent.TimeUnit.SECONDS);
        assertThat(List.of(left.statusCode(),right.statusCode())).containsExactlyInAnyOrder(201,409);
        String actor=left.statusCode()==201?f.evaluator():f.other();
        String other=left.statusCode()==201?f.other():f.evaluator();
        long grantId=JsonPath.<Number>read((left.statusCode()==201?left:right).body(),"$.id").longValue();
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM T_20_02_01 WHERE F_02='alarm-acknowledger.initialize' AND F_06=?",Long.class,t.company())).isOne();
        Instant start=Instant.now().truncatedTo(java.time.temporal.ChronoUnit.SECONDS).plusSeconds(3);
        String rule=r11Rule(f,start),endpoint=f.url("/rules/"+rule+"/evaluations");
        var reading=r10Reading(f,"80",start.plusSeconds(1));
        var raised=post(endpoint,reading.body(),f.evaluator());
        assertConfigured(raised,201);
        String alarm=JsonPath.read(raised.body(),"$.alarmId");
        String ack=r11Url(f,"/"+alarm+"/acknowledgments"),reason="{\"reason\":\"Reviewed\"}";
        assertProblem(post(ack,reason,actor),409,"ALARM_CONFLICT");
        r11Status("ACKNOWLEDGED",true);
        assertProblem(post(ack,reason,other),403,"ACCESS_DENIED");
        jdbc.update("UPDATE T_50_01_01 SET F_08=false WHERE F_01='STATUS' AND F_02='ACKNOWLEDGED'");
        try {assertProblem(post(ack,reason,actor),409,"ALARM_CONFLICT");}
        finally {jdbc.update("UPDATE T_50_01_01 SET F_08=true WHERE F_01='STATUS' AND F_02='ACKNOWLEDGED'");}
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM T_50_01_03",Long.class)).isOne();
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM T_20_02_01 WHERE F_02='alarm.acknowledge'",Long.class)).isZero();
        for(String table:List.of("T_20_02_02","T_50_01_03")){
            jdbc.execute("CREATE TRIGGER hyflo_test_r11_ack BEFORE INSERT ON "+table+" FOR EACH ROW SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT='synthetic acknowledgment failure'");
            try {assertProblem(post(ack,reason,actor),503,"IDENTITY_UNAVAILABLE");}
            finally {jdbc.execute("DROP TRIGGER hyflo_test_r11_ack");}
            assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM T_50_01_03",Long.class)).isOne();
            assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM T_20_02_01 WHERE F_02='alarm.acknowledge'",Long.class)).isZero();
        }
        a=client.sendAsync(postRequest(ack,reason,actor),HttpResponse.BodyHandlers.ofString());
        b=client.sendAsync(postRequest(ack,reason,actor),HttpResponse.BodyHandlers.ofString());
        left=a.get(25,java.util.concurrent.TimeUnit.SECONDS);
        right=b.get(25,java.util.concurrent.TimeUnit.SECONDS);
        assertConfigured(left,200);assertConfigured(right,200);
        assertThat(List.of(JsonPath.<Boolean>read(left.body(),"$.replay"),JsonPath.<Boolean>read(right.body(),"$.replay"))).containsExactlyInAnyOrder(true,false);
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM T_50_01_03",Long.class)).isEqualTo(2);
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM T_20_02_01 WHERE F_02='alarm.acknowledge'",Long.class)).isOne();
        r11Grant(f,actor.equals(f.evaluator())?f.otherId():f.evaluatorId(),writer);
        assertProblem(post(ack,reason,other),409,"ALARM_CONFLICT");

        var secondReading=r10Reading(f,"81",start.plusSeconds(1));
        var second=post(endpoint,secondReading.body(),f.evaluator());
        assertConfigured(second,201);
        String secondAlarm=JsonPath.read(second.body(),"$.alarmId");
        String secondAck=r11Url(f,"/"+secondAlarm+"/acknowledgments");
        jdbc.update("UPDATE T_10_01_15 SET F_02=? WHERE F_00=?",Timestamp.from(Instant.now().plusSeconds(5)),grantId);
        var waiting=new java.util.concurrent.atomic.AtomicReference<java.util.concurrent.CompletableFuture<HttpResponse<String>>>();
        new TransactionTemplate(transactions).executeWithoutResult(tx -> {
            jdbc.queryForObject("SELECT F_00 FROM T_50_01_02 WHERE F_00=? FOR UPDATE",Long.class,Long.valueOf(secondAlarm));
            waiting.set(client.sendAsync(postRequest(secondAck,reason,actor),HttpResponse.BodyHandlers.ofString()));
            try {Thread.sleep(1000);assertThat(waiting.get().isDone()).isFalse();Thread.sleep(5000);assertThat(waiting.get().isDone()).isFalse();}
            catch(InterruptedException ex){Thread.currentThread().interrupt();throw new AssertionError(ex);}
        });
        assertProblem(waiting.get().get(25,java.util.concurrent.TimeUnit.SECONDS),403,"ACCESS_DENIED");
        assertProblem(post(ack,reason,actor),403,"ACCESS_DENIED");
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM T_50_01_03",Long.class)).isEqualTo(3);
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM T_20_02_01 WHERE F_02='alarm.acknowledge'",Long.class)).isOne();
        // Renew the expired synthetic grant; independent actors now compete on the still-raised alarm.
        jdbc.update("UPDATE T_10_01_15 SET F_02=NULL WHERE F_00=?",grantId);
        var competingA=client.sendAsync(postRequest(secondAck,reason,actor),HttpResponse.BodyHandlers.ofString());
        var competingB=client.sendAsync(postRequest(secondAck,"{\"reason\":\"Competing decision\"}",other),HttpResponse.BodyHandlers.ofString());
        var ca=competingA.get(25,java.util.concurrent.TimeUnit.SECONDS);
        var cb=competingB.get(25,java.util.concurrent.TimeUnit.SECONDS);
        assertThat(List.of(ca.statusCode(),cb.statusCode())).containsExactlyInAnyOrder(200,409);
        assertProblem(ca.statusCode()==409?ca:cb,409,"ALARM_CONFLICT");
        var winning=ca.statusCode()==200?ca:cb;
        assertThat(JsonPath.<Boolean>read(winning.body(),"$.replay")).isFalse();
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM T_50_01_03 WHERE F_07=? AND F_01=2",Long.class,Long.valueOf(secondAlarm))).isOne();
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM T_20_02_01 WHERE F_02='alarm.acknowledge'",Long.class)).isEqualTo(2);
    }
}
