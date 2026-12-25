package dz.sh.hyflo;

import dz.sh.hyflo.modules.engineering.assets.api.controller.FacilityManagementController;
import dz.sh.hyflo.modules.engineering.assets.api.request.FacilityManagementRequests.*;
import dz.sh.hyflo.modules.engineering.assets.api.response.FacilityManagementResponses.*;
import dz.sh.hyflo.modules.engineering.assets.domain.model.*;
import dz.sh.hyflo.modules.foundation.identity.application.service.FacilityManagementAuthorizationService;
import dz.sh.hyflo.modules.foundation.identity.application.service.SessionAuthenticationService.CurrentIdentity;
import dz.sh.hyflo.modules.foundation.organization.application.service.OrganizationUnitScopeService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.*;
import java.util.concurrent.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.mysql.MySQLContainer;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

/** Real MySQL and transactional service/controller integration; identity admission is stubbed. */
@Testcontainers
@ActiveProfiles("test")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class FacilityConnectionIT {
    @Container static final MySQLContainer MYSQL = new MySQLContainer("mysql:8.4")
            .withDatabaseName("hyflo_facility_connection_test")
            .withUsername("hyflo_test").withPassword("synthetic-db-password")
            .withCommand("--log-bin-trust-function-creators=1");
    @DynamicPropertySource static void database(DynamicPropertyRegistry r) {
        r.add("spring.datasource.url", MYSQL::getJdbcUrl);
        r.add("spring.datasource.username", MYSQL::getUsername);
        r.add("spring.datasource.password", MYSQL::getPassword);
    }
    @Autowired FacilityManagementController controller;
    @Autowired PlatformTransactionManager transactions;
    @Autowired JdbcTemplate jdbc;
    @PersistenceContext EntityManager em;
    @MockitoBean FacilityManagementAuthorizationService access;
    @MockitoBean OrganizationUnitScopeService organization;
    private final CurrentIdentity actor = new CurrentIdentity(9L, "synthetic", 11L);
    private static final String COMPANY = "7";
    private record Fixture(String a, String b, String c, String foreign) {}

    private Fixture fixture() {
        when(access.write(actor, 7L)).thenReturn(new FacilityManagementAuthorizationService.Actor(9L, "synthetic"));
        when(organization.eligibleOperatingOwnerIds(eq(7L), any())).thenReturn(Set.of(12L));
        when(organization.lockFacilityUnit(eq(7L), eq(12L), any())).thenReturn(true);
        return new TransactionTemplate(transactions).execute(tx -> {
            String prefix = "FC_" + UUID.randomUUID().toString().substring(0, 8);
            var type = new FacilityType(prefix + "_A", null, null, "Type A", true);
            var other = new FacilityType(prefix + "_B", null, null, "Type B", true);
            var status = new AssetStatus(prefix, null, null, "Synthetic status", true);
            em.persist(type); em.persist(other); em.persist(status);
            return new Fixture(facility(prefix+"_1", type, status, 12L),
                    facility(prefix+"_2", type, status, 12L), facility(prefix+"_3", other, status, 12L),
                    facility(prefix+"_4", other, status, 99L));
        });
    }
    private String facility(String code, FacilityType type, AssetStatus status, long owner) {
        var f = new Facility(code, code, null, null, null, null, null, null, owner, null, null, type, status, null);
        em.persist(f); em.flush(); return f.getId().toString();
    }
    private org.springframework.http.ResponseEntity<?> link(String a, String b, String version) {
        return controller.connectFacility(actor, COMPANY, a, new FacilityConnectionLink(b, version, "Synthetic link"));
    }
    private org.springframework.http.ResponseEntity<?> unlink(String a, String connection, String version) {
        return controller.unlinkConnectionFacility(actor, COMPANY, a, connection, new FacilityUnlink(version, "Synthetic unlink"));
    }
    private ConnectionPage page(String a) {
        var response = controller.connectionsFacility(actor, COMPANY, a, "0", Locale.ENGLISH);
        assertThat(response.getStatusCode().value()).isEqualTo(200);
        return (ConnectionPage) response.getBody();
    }
    @Test
    void bidirectionalConnectionsAndVersionedRemoval() {
        var f = fixture();
        assertThat(link(f.a(), f.a(), "0").getStatusCode().value()).isEqualTo(409);
        assertThat(link(f.a(), f.foreign(), "0").getStatusCode().value()).isEqualTo(403);
        var response = link(f.a(), f.b(), "0");
        assertThat(response.getStatusCode().value()).isEqualTo(201);
        var first = (ConnectionCommandResult) response.getBody();
        assertThat(first.facilityVersion()).isEqualTo("1");
        assertThat(page(f.a()).items()).singleElement().satisfies(row -> {
            assertThat(row.connectionId()).isEqualTo(first.connectionId());
            assertThat(row.peer().facilityId()).isEqualTo(f.b());
        });
        assertThat(page(f.b()).items()).singleElement().satisfies(row -> {
            assertThat(row.connectionId()).isEqualTo(first.connectionId());
            assertThat(row.peer().facilityId()).isEqualTo(f.a());
        });
        assertThat(link(f.b(), f.a(), "0").getStatusCode().value()).isEqualTo(409);
        assertThat(link(f.a(), f.c(), "0").getStatusCode().value()).isEqualTo(409);
        assertThat(link(f.a(), f.c(), "1").getStatusCode().value()).isEqualTo(201);
        assertThat(unlink(f.b(), first.connectionId(), "1").getStatusCode().value()).isEqualTo(409);
        assertThat(unlink(f.b(), first.connectionId(), first.connectionVersion()).getStatusCode().value()).isEqualTo(200);
        assertThat(page(f.b()).items()).isEmpty();
        assertThat(page(f.a()).items()).singleElement().satisfies(row -> assertThat(row.peer().facilityId()).isEqualTo(f.c()));
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM T_30_02_04 WHERE F_00 IN (?,?)", Long.class, f.a(), f.b())).isEqualTo(2L);
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM T_20_02_01 WHERE F_02='facility.connection.unlink'", Long.class)).isPositive();
    }
    @Test
    void deniesWholePageWhenPeerOutsideScope() {
        var f = fixture();
        new TransactionTemplate(transactions).executeWithoutResult(tx -> em.persist(new FacilityConnection(
                em.find(Facility.class, Long.valueOf(f.a())), em.find(Facility.class, Long.valueOf(f.foreign())))));
        var response = controller.connectionsFacility(actor, COMPANY, f.a(), "0", Locale.ENGLISH);
        assertThat(response.getStatusCode().value()).isEqualTo(403);
        assertThat(response.getBody()).isNotInstanceOf(ConnectionPage.class);
        doThrow(new AccessDeniedException("Access denied")).when(access).read(actor, 7L);
        assertThat(controller.connectionsFacility(actor, COMPANY, f.b(), "0", Locale.ENGLISH).getStatusCode().value()).isEqualTo(403);
    }
    @Test
    void concurrentReverseLinksProduceOneConnection() throws Exception {
        var f = fixture();
        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            var start = new CountDownLatch(1);
            var a = executor.submit(() -> { start.await(); return link(f.a(), f.b(), "0").getStatusCode().value(); });
            var b = executor.submit(() -> { start.await(); return link(f.b(), f.a(), "0").getStatusCode().value(); });
            start.countDown();
            assertThat(List.of(a.get(30, TimeUnit.SECONDS), b.get(30, TimeUnit.SECONDS))).containsExactlyInAnyOrder(201, 409);
        }
        assertThat(page(f.a()).items()).hasSize(1);
        assertThat(page(f.b()).items()).hasSize(1);
    }
}
