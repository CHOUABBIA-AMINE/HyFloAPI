/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : RoadmapSeedIT
 * @CreatedOn   : 12-03-2026
 * @UpdatedOn   : 12-03-2026
 *
 * @Type        : Class
 * @Layer       : Test
 * @Module      : Foundation / Coordination / Engineering
 * @Package     : dz.sh.hyflo
 *
 * @Description : Verifies the synthetic C1-C3 roadmap seed on a fresh MySQL schema.
 */

package dz.sh.hyflo;

import com.jayway.jsonpath.JsonPath;
import dz.sh.hyflo.modules.foundation.identity.application.service.IdentityBootstrapService;
import dz.sh.hyflo.modules.foundation.identity.domain.model.AuthorizationScope;
import dz.sh.hyflo.modules.foundation.identity.domain.model.IdentityProvider;
import dz.sh.hyflo.modules.foundation.identity.domain.model.LocalCredential;
import dz.sh.hyflo.modules.foundation.identity.domain.model.Role;
import dz.sh.hyflo.modules.foundation.identity.domain.model.User;
import dz.sh.hyflo.modules.foundation.identity.domain.model.UserRoleGrant;
import dz.sh.hyflo.modules.foundation.identity.domain.model.UserStatus;
import dz.sh.hyflo.modules.foundation.identity.domain.model.UserType;
import dz.sh.hyflo.platform.security.PasswordEncodingConfiguration.IdentityPasswordEncoder;
import jakarta.persistence.EntityManagerFactory;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import javax.sql.DataSource;
import org.junit.jupiter.api.Test;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.io.ClassPathResource;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.mysql.MySQLContainer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@Testcontainers
class RoadmapSeedIT {

    private static final long ALPHA_COMPANY = 101L;
    private static final long BETA_COMPANY = 102L;
    private static final long WITHHELD_OWNER = 199L;
    private static final String ALPHA_USER = "r01-alpha";
    private static final String BETA_USER = "r01-beta";

    @Container
    static final MySQLContainer MYSQL = new MySQLContainer("mysql:8.4")
            .withCommand("--lower-case-table-names=1")
            .withDatabaseName("hyflo_roadmap_seed_test")
            .withUsername("hyflo_test")
            .withPassword("synthetic-db-password");

    private final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10)).build();

    @Test
    void importsSyntheticC1C3SeedAndEnforcesCompanyScopesAfterRestart() throws Exception {
        String alphaPassword = UUID.randomUUID().toString();
        String betaPassword = UUID.randomUUID().toString();
        try (var context = startApplication("update")) {
            var jdbc = context.getBean(JdbcTemplate.class);
            assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM T_30_01_07", Long.class)).isZero();
            assertThat(jdbc.queryForList("""
                    SELECT COLUMN_NAME
                    FROM information_schema.COLUMNS
                    WHERE TABLE_SCHEMA = DATABASE()
                      AND LOWER(TABLE_NAME) = 't_30_01_07'
                      AND COLUMN_NAME IN ('F_23', 'F_32')
                    """, String.class)).containsExactly("F_23");
            // Put the observation in Failsafe evidence without logging database contents.
            System.out.println("R01 fresh MySQL 8.4 Pipeline metadata: F_23 present, F_32 absent");

            var seed = new ResourceDatabasePopulator(
                    new ClassPathResource("db/seed/r01-c1-c3-test-seed.sql"));
            seed.execute(context.getBean(DataSource.class));
            assertNetworkFixture(jdbc);

            long alphaId = context.getBean(IdentityBootstrapService.class).initialize(
                    ALPHA_COMPANY, ALPHA_USER, ALPHA_USER + "@example.invalid", alphaPassword, "r01-test");
            createSecondAccount(context, alphaId, betaPassword);
        }

        try (var context = startApplication("validate")) {
            int port = context.getEnvironment().getRequiredProperty("local.server.port", Integer.class);
            var health = get(port, "/actuator/health", null);
            assertThat(health.statusCode()).isEqualTo(200);
            assertThat(JsonPath.<String>read(health.body(), "$.status")).isEqualTo("UP");
            String alpha = login(port, ALPHA_USER, alphaPassword);
            String beta = login(port, BETA_USER, betaPassword);
            assertPermissions(port, alpha, ALPHA_COMPANY, BETA_COMPANY);
            assertPermissions(port, beta, BETA_COMPANY, ALPHA_COMPANY);
        }
    }

    private static ConfigurableApplicationContext startApplication(String schemaMode) {
        return new SpringApplicationBuilder(HyFloApi.class).profiles("dev", "test").run(
                "--server.port=0", "--spring.jpa.hibernate.ddl-auto=" + schemaMode,
                "--spring.datasource.url=" + MYSQL.getJdbcUrl(),
                "--spring.datasource.username=" + MYSQL.getUsername(),
                "--spring.datasource.password=" + MYSQL.getPassword());
    }

    private static void assertNetworkFixture(JdbcTemplate jdbc) {
        assertThat(jdbc.queryForObject("SELECT @@SESSION.foreign_key_checks", Integer.class)).isEqualTo(1);
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM T_30_01_07", Long.class)).isEqualTo(2L);
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM T_30_01_08", Long.class)).isEqualTo(2L);
        // Follow the physical keys and the scalar owner, product, facility and audit references.
        assertThat(jdbc.queryForList("""
                SELECT CONCAT(C.F_01, ':', P.F_01, ':', S.F_01, ':', A.F_09)
                FROM T_30_01_07 P
                JOIN T_30_01_06 N ON N.F_00 = P.F_21 AND N.F_08 = P.F_18
                JOIN T_10_02_11 C ON C.F_00 = P.F_18
                JOIN T_10_03_09 R ON R.F_00 = N.F_07
                JOIN T_30_02_04 F ON F.F_00 = P.F_19 AND F.F_09 = C.F_00
                JOIN T_30_01_13 L ON L.F_02 = N.F_00 AND L.F_01 = F.F_00
                JOIN T_30_01_08 S ON S.F_20 = P.F_00
                JOIN T_20_02_01 A ON A.F_06 = P.F_00 AND A.F_05 = 'PIPELINE'
                """, String.class)).containsExactlyInAnyOrder(
                        "R01_ALPHA:R01_ALPHA_PIPE:R01_ALPHA_SEGMENT:r01-seed-alpha",
                        "R01_BETA:R01_BETA_PIPE:R01_BETA_SEGMENT:r01-seed-beta");

        assertThat(jdbc.queryForObject(
                "SELECT COUNT(*) FROM T_10_02_11 WHERE F_00 = ?", Long.class, WITHHELD_OWNER)).isZero();
        assertThat(jdbc.queryForList("SELECT F_01 FROM T_30_01_07", String.class))
                .doesNotContain("R01_WITHHELD_PIPE");
        assertThat(jdbc.queryForList("SELECT F_01 FROM T_30_01_08", String.class))
                .doesNotContain("R01_WITHHELD_SEGMENT");
        assertThatThrownBy(() -> jdbc.update(
                "UPDATE T_30_01_08 SET F_20 = ? WHERE F_01 = ?", 199L, "R01_ALPHA_SEGMENT"))
                .isInstanceOf(DataIntegrityViolationException.class)
                .hasMessageContaining("T_30_01_08_FK_01");
        assertThat(jdbc.queryForObject(
                "SELECT F_20 FROM T_30_01_08 WHERE F_01 = 'R01_ALPHA_SEGMENT'", Long.class)).isEqualTo(101L);
    }

    private static void createSecondAccount(ConfigurableApplicationContext context, long alphaId, String password) {
        var encoder = context.getBean(IdentityPasswordEncoder.class);
        try (var em = context.getBean(EntityManagerFactory.class).createEntityManager()) {
            var transaction = em.getTransaction();
            transaction.begin();
            try {
                var provider = em.createQuery("select p from IdentityProvider p where p.code = 'LOCAL'",
                        IdentityProvider.class).getSingleResult();
                var type = em.createQuery("select t from UserType t where t.code = 'HUMAN'", UserType.class)
                        .getSingleResult();
                var pending = em.createQuery("select s from UserStatus s where s.code = 'PENDING'", UserStatus.class)
                        .getSingleResult();
                var active = em.createQuery("select s from UserStatus s where s.code = 'ACTIVE'", UserStatus.class)
                        .getSingleResult();
                var role = em.createQuery("select r from Role r where r.code = 'IDENTITY_ADMIN'", Role.class)
                        .getSingleResult();
                var user = new User(provider, BETA_USER, BETA_USER + "@example.invalid", null, BETA_COMPANY,
                        pending, type);
                em.persist(user);
                Instant now = Instant.now();
                var credential = new LocalCredential(user, encoder.encode(password), now);
                em.persist(credential);
                user.activate(credential, active);
                // Supply the already-provisioned role to the isolated test account.
                em.persist(new UserRoleGrant(user, role, AuthorizationScope.global(BETA_COMPANY),
                        "R01 synthetic fixture", now, null, em.find(User.class, alphaId)));
                transaction.commit();
            } finally {
                if (transaction.isActive()) transaction.rollback();
            }
        }
    }

    private String login(int port, String username, String password) throws Exception {
        String body = "{\"username\":\"" + username + "\",\"password\":\"" + password + "\"}";
        var request = HttpRequest.newBuilder(uri(port, "/v1/auth/login")).timeout(Duration.ofSeconds(30))
                .header("Content-Type", "application/json").POST(HttpRequest.BodyPublishers.ofString(body)).build();
        var response = client.send(request, HttpResponse.BodyHandlers.ofString());
        assertThat(response.statusCode()).isEqualTo(200);
        return JsonPath.read(response.body(), "$.accessToken");
    }

    private void assertPermissions(int port, String token, long allowed, long denied) throws Exception {
        var permitted = get(port, "/v1/me/permissions?companyId=" + allowed, token);
        assertThat(permitted.statusCode()).isEqualTo(200);
        assertThat(JsonPath.<Number>read(permitted.body(), "$.companyId").longValue()).isEqualTo(allowed);
        assertThat(JsonPath.<List<String>>read(permitted.body(), "$.permissionCodes")).contains("identity-catalog.read");
        var forbidden = get(port, "/v1/me/permissions?companyId=" + denied, token);
        assertThat(forbidden.statusCode()).isEqualTo(403);
        assertThat(forbidden.body()).contains("ACCESS_DENIED").doesNotContain("permissionCodes");
    }

    private HttpResponse<String> get(int port, String path, String token) throws Exception {
        var request = HttpRequest.newBuilder(uri(port, path)).timeout(Duration.ofSeconds(30)).GET();
        if (token != null) request.header("Authorization", "Bearer " + token);
        return client.send(request.build(), HttpResponse.BodyHandlers.ofString());
    }

    private static URI uri(int port, String path) {
        return URI.create("http://localhost:" + port + "/hyflo/api" + path);
    }
}
