package dz.sh.hyflo;

import dz.sh.hyflo.modules.engineering.assets.api.controller.FacilityManagementController;
import dz.sh.hyflo.modules.engineering.assets.application.service.FacilityPhysicalConfigurationService;
import dz.sh.hyflo.modules.engineering.assets.api.request.FacilityManagementRequests.*;
import dz.sh.hyflo.modules.engineering.assets.api.response.FacilityManagementResponses.*;
import dz.sh.hyflo.modules.engineering.assets.domain.model.*;
import dz.sh.hyflo.modules.foundation.identity.application.service.FacilityManagementAuthorizationService;
import dz.sh.hyflo.modules.foundation.identity.application.service.SessionAuthenticationService.CurrentIdentity;
import dz.sh.hyflo.modules.foundation.organization.application.service.OrganizationUnitScopeService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.time.LocalDate;
import java.util.*;
import dz.sh.hyflo.modules.foundation.identity.application.service.EquipmentManagementAuthorizationService;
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
class FacilityCompositionIT {
    @Container static final MySQLContainer MYSQL = new MySQLContainer("mysql:8.4")
            .withDatabaseName("hyflo_facility_composition_test")
            .withUsername("hyflo_test").withPassword("synthetic-db-password")
            .withCommand("--log-bin-trust-function-creators=1");
    @DynamicPropertySource static void database(DynamicPropertyRegistry r) {
        r.add("spring.datasource.url", MYSQL::getJdbcUrl);
        r.add("spring.datasource.username", MYSQL::getUsername);
        r.add("spring.datasource.password", MYSQL::getPassword);
    }
    @Autowired FacilityManagementController controller;
    @Autowired FacilityPhysicalConfigurationService configuration;
    @Autowired PlatformTransactionManager transactions;
    @Autowired JdbcTemplate jdbc;
    @PersistenceContext EntityManager em;
    @MockitoBean FacilityManagementAuthorizationService access;
    @MockitoBean EquipmentManagementAuthorizationService equipmentAccess;
    @MockitoBean OrganizationUnitScopeService organization;
    private final CurrentIdentity actor = new CurrentIdentity(9L, "synthetic", 11L);
    private static final String COMPANY = "7";
    private record Fixture(String a, String b, String c, String foreign) {}

    private Fixture fixture() {
        when(access.write(actor, 7L)).thenReturn(new FacilityManagementAuthorizationService.Actor(9L, "synthetic"));
        when(organization.eligibleOperatingOwnerIds(eq(7L), any())).thenReturn(Set.of(12L));
        when(organization.lockFacilityUnit(eq(7L), eq(12L), any())).thenReturn(true);
        return new TransactionTemplate(transactions).execute(tx -> {
            String prefix = "FH_" + UUID.randomUUID().toString().substring(0, 8);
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
    private int parent(String child, String target, String version, String expected) {
        return controller.parentFacility(actor, COMPANY, child,
                new FacilityParent(target, version, "Synthetic composition", expected)).getStatusCode().value();
    }
    private ChildPage page(String parent, String after, int limit) {
        var response = controller.childrenFacility(actor, COMPANY, parent, after, limit, Locale.ENGLISH);
        assertThat(response.getStatusCode().value()).isEqualTo(200);
        return (ChildPage) response.getBody();
    }
    private String installation(String facilityId, long owner, LocalDate start, LocalDate end) {
        return new TransactionTemplate(transactions).execute(tx -> {
            var facility = em.find(Facility.class, Long.valueOf(facilityId));
            String code = "EC_" + UUID.randomUUID().toString().substring(0, 8);
            var type = new EquipmentType(code, null, null, "Synthetic pump", true);
            em.persist(type);
            var model = new EquipmentModel(code, "Synthetic model", code, null, 1L, type);
            em.persist(model);
            var equipment = new Equipment(code, "Synthetic equipment", null, null,
                    start.minusDays(1), null, null, owner, model, facility.getAssetStatus());
            em.persist(equipment);
            var installation = new EquipmentInstallation(start, null, end, null, null, null, equipment, facility);
            em.persist(installation);
            em.flush();
            return installation.getId().toString();
        });
    }
    private EquipmentPage equipmentPage(String facility, LocalDate date, String after, int limit) {
        var response = controller.equipmentFacility(actor, COMPANY, facility, date, after, limit, Locale.ENGLISH);
        assertThat(response.getStatusCode().value()).isEqualTo(200);
        return (EquipmentPage) response.getBody();
    }

    @Test
    void paginatedCompositionAndExplicitTransitions() {
        var f = fixture();
        assertThat(parent(f.b(), f.a(), "0", "0")).isEqualTo(200);
        assertThat(parent(f.c(), f.a(), "0", "0")).isEqualTo(200);
        var first = page(f.a(), "0", 1);
        assertThat(first.items()).singleElement().satisfies(row -> {
            assertThat(row.facilityId()).isEqualTo(f.b());
            assertThat(row.version()).isEqualTo("1");
        });
        assertThat(first.nextAfterId()).isEqualTo(f.b());
        var second = page(f.a(), first.nextAfterId(), 1);
        assertThat(second.items()).singleElement().satisfies(row -> assertThat(row.facilityId()).isEqualTo(f.c()));
        assertThat(second.nextAfterId()).isNull();
        assertThat(parent(f.b(), f.c(), "1", "0")).isEqualTo(409);
        assertThat(parent(f.b(), f.c(), "0", f.a())).isEqualTo(409);
        assertThat(parent(f.b(), f.c(), "1", f.a())).isEqualTo(200);
        assertThat(page(f.c(), "0", 100).items()).singleElement().satisfies(row -> assertThat(row.facilityId()).isEqualTo(f.b()));
        assertThat(parent(f.b(), null, "2", f.c())).isEqualTo(200);
        assertThat(page(f.c(), "0", 100).items()).isEmpty();
        assertThat(controller.detailFacility(actor, COMPANY, f.b(), Locale.ENGLISH).getStatusCode().value()).isEqualTo(200);
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM T_20_02_01 WHERE F_02='facility.parent'", Long.class)).isPositive();
        var date = LocalDate.of(2026, 1, 10);
        var firstInstallation = installation(f.a(), 12L, date.minusDays(2), null);
        var secondInstallation = installation(f.a(), 12L, date, null);
        var ended = installation(f.a(), 12L, date.minusDays(3), date);
        installation(f.a(), 12L, date.plusDays(1), null);
        installation(f.b(), 12L, date.minusDays(1), null);
        var equipmentFirst = equipmentPage(f.a(), date, "0", 1);
        assertThat(equipmentFirst.items()).singleElement().satisfies(row -> {
            assertThat(row.installationId()).isEqualTo(firstInstallation);
            assertThat(row.equipmentId()).matches("[1-9][0-9]*");
            assertThat(row.equipmentVersion()).isEqualTo("0");
            assertThat(row.installationDate()).isEqualTo(date.minusDays(2));
            assertThat(row.equipmentType()).isNotNull();
        });
        assertThat(equipmentFirst.nextAfterId()).isEqualTo(firstInstallation);
        var equipmentSecond = equipmentPage(f.a(), date, equipmentFirst.nextAfterId(), 1);
        assertThat(equipmentSecond.items()).singleElement().satisfies(row ->
                assertThat(row.installationId()).isEqualTo(secondInstallation));
        assertThat(equipmentSecond.nextAfterId()).isNull();
        assertThat(equipmentPage(f.a(), date.minusDays(1), "0", 100).items())
                .extracting(EquipmentEntry::installationId).containsExactly(firstInstallation, ended);
        assertThat(controller.equipmentFacility(actor, COMPANY, f.a(), date, "0", 101, Locale.ENGLISH)
                .getStatusCode().value()).isEqualTo(400);
        verify(equipmentAccess, atLeastOnce()).read(actor, 7L);

    }
    @Test
    void deniesUnauthorizedCompositionAndCycles() {
        var f = fixture();
        assertThat(parent(f.a(), f.a(), "0", "0")).isEqualTo(409);
        assertThat(parent(f.b(), f.foreign(), "0", "0")).isEqualTo(403);
        assertThat(parent(f.foreign(), f.a(), "0", "0")).isEqualTo(403);
        assertThat(parent(f.b(), f.a(), "0", "0")).isEqualTo(200);
        assertThat(parent(f.a(), f.b(), "0", "0")).isEqualTo(409);
        new TransactionTemplate(transactions).executeWithoutResult(tx -> {
            em.find(Facility.class, Long.valueOf(f.foreign())).changeParent(em.find(Facility.class, Long.valueOf(f.a())));
        });
        var denied = controller.childrenFacility(actor, COMPANY, f.a(), "0", 1, Locale.ENGLISH);
        assertThat(denied.getStatusCode().value()).isEqualTo(403);
        assertThat(denied.getBody()).isNotInstanceOf(ChildPage.class);
        new TransactionTemplate(transactions).executeWithoutResult(tx -> {
            em.find(Facility.class, Long.valueOf(f.c())).changeParent(em.find(Facility.class, Long.valueOf(f.foreign())));
        });
        assertThat(parent(f.c(), null, "1", f.foreign())).isEqualTo(403);
        var date = LocalDate.of(2026, 1, 10);
        installation(f.b(), 12L, date.minusDays(1), null);
        installation(f.b(), 99L, date.minusDays(1), null);
        var deniedEquipment = controller.equipmentFacility(actor, COMPANY, f.b(), date, "0", 1, Locale.ENGLISH);
        assertThat(deniedEquipment.getStatusCode().value()).isEqualTo(403);
        assertThat(deniedEquipment.getBody()).isNotInstanceOf(EquipmentPage.class);
        doThrow(new AccessDeniedException("Access denied")).when(equipmentAccess).read(actor, 7L);
        assertThat(controller.equipmentFacility(actor, COMPANY, f.c(), date, "0", 1, Locale.ENGLISH)
                .getStatusCode().value()).isEqualTo(403);
        doNothing().when(equipmentAccess).read(actor, 7L);
        doThrow(new AccessDeniedException("Access denied")).when(access).read(actor, 7L);
        assertThat(controller.equipmentFacility(actor, COMPANY, f.c(), date, "0", 1, Locale.ENGLISH)
                .getStatusCode().value()).isEqualTo(403);
        assertThat(controller.childrenFacility(actor, COMPANY, f.b(), "0", 1, Locale.ENGLISH).getStatusCode().value()).isEqualTo(403);
    }
    @Test
    void concurrentOppositeParentAssignmentsCannotCreateCycle() throws Exception {
        var f = fixture();
        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            var start = new CountDownLatch(1);
            var a = executor.submit(() -> { start.await(); return parent(f.a(), f.b(), "0", "0"); });
            var b = executor.submit(() -> { start.await(); return parent(f.b(), f.a(), "0", "0"); });
            start.countDown();
            var outcomes = List.of(a.get(30, TimeUnit.SECONDS), b.get(30, TimeUnit.SECONDS));
            assertThat(outcomes).contains(200).allMatch(code -> code == 200 || code == 409 || code == 503);
            assertThat(outcomes.stream().filter(code -> code == 200).count()).isEqualTo(1L);
        }
        assertThat(page(f.a(), "0", 100).items().size() + page(f.b(), "0", 100).items().size()).isEqualTo(1);
    }
    @Test
    void physicalConfigurationPreservesIndependentComposition() {
        var f = fixture();
        var day = LocalDate.now(java.time.ZoneOffset.UTC);
        var selected = installation(f.a(), 12L, day.minusDays(2), null);
        var unselected = installation(f.a(), 12L, day.minusDays(1), null);
        var ended = installation(f.a(), 12L, day.minusDays(3), day);
        installation(f.b(), 12L, day.minusDays(1), null);
        assertThat(parent(f.b(), f.a(), "0", "0")).isEqualTo(200);
        var scope = new FacilityPhysicalConfigurationService.Scope(actor, 7L);
        long facilityId = Long.parseLong(f.a());
        var saved = configuration.replace(scope, facilityId,
                new FacilityPhysicalConfigurationService.Replacement(0L, "Synthetic configuration",
                        List.of(Long.valueOf(selected)), List.of(), List.of()));
        assertThat(saved.completeness()).isEqualTo("COMPLETE");
        assertThat(saved.graph().members()).extracting(FacilityPhysicalConfigurationService.Member::installationId)
                .containsExactly(Long.valueOf(selected));
        assertThat(equipmentPage(f.a(), day, "0", 100).items())
                .extracting(EquipmentEntry::installationId).containsExactly(selected, unselected);
        assertThat(equipmentPage(f.a(), day.minusDays(1), "0", 100).items())
                .extracting(EquipmentEntry::installationId).containsExactly(selected, unselected, ended);
        assertThat(page(f.a(), "0", 100).items()).singleElement()
                .satisfies(row -> assertThat(row.facilityId()).isEqualTo(f.b()));
        assertThat(parent(f.b(), null, "1", f.a())).isEqualTo(200);
        assertThat(page(f.a(), "0", 100).items()).isEmpty();
        var current = configuration.current(scope, facilityId);
        assertThat(current).usingRecursiveComparison().ignoringFields("createdAt").isEqualTo(saved);
        assertThat(current.createdAt()).isEqualTo(
                saved.createdAt().truncatedTo(java.time.temporal.ChronoUnit.MICROS));
        configuration.replace(scope, facilityId,
                new FacilityPhysicalConfigurationService.Replacement(saved.version(), "Clear configuration",
                        List.of(), List.of(), List.of()));
        assertThat(equipmentPage(f.a(), day, "0", 100).items())
                .extracting(EquipmentEntry::installationId).containsExactly(selected, unselected);
        assertThat(configuration.revision(scope, facilityId, saved.revisionId()).graph()).isEqualTo(saved.graph());
        doThrow(new AccessDeniedException("Access denied")).when(equipmentAccess).read(actor, 7L);
        var denied = controller.equipmentFacility(actor, COMPANY, f.a(), day, "0", 1, Locale.ENGLISH);
        assertThat(denied.getStatusCode().value()).isEqualTo(403);
        assertThat(denied.getBody()).isNotInstanceOf(EquipmentPage.class);
    }

}
