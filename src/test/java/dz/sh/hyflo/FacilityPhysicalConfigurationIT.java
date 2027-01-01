package dz.sh.hyflo;

import dz.sh.hyflo.modules.engineering.assets.application.service.FacilityPhysicalConfigurationService;
import dz.sh.hyflo.modules.engineering.assets.application.service.FacilityPhysicalConfigurationService.*;
import dz.sh.hyflo.modules.engineering.assets.application.service.EquipmentManagementService;
import dz.sh.hyflo.modules.coordination.audit.application.service.FacilityManagementAuditService;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.test.util.AopTestUtils;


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
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

/** Real MySQL and transactional service/controller integration; identity admission is stubbed. */
@Testcontainers
@ActiveProfiles("test")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class FacilityPhysicalConfigurationIT {
    @Container static final MySQLContainer MYSQL = new MySQLContainer("mysql:8.4")
            .withDatabaseName("hyflo_facility_configuration_test")
            .withUsername("hyflo_test").withPassword("synthetic-db-password")
            .withCommand("--log-bin-trust-function-creators=1");
    @DynamicPropertySource static void database(DynamicPropertyRegistry r) {
        r.add("spring.datasource.url", MYSQL::getJdbcUrl);
        r.add("spring.datasource.username", MYSQL::getUsername);
        r.add("spring.datasource.password", MYSQL::getPassword);
    }
    @Autowired FacilityPhysicalConfigurationService service;
    @Autowired EquipmentManagementService equipmentService;
    @MockitoSpyBean FacilityManagementAuditService audit;
    @Autowired PlatformTransactionManager transactions;
    @Autowired JdbcTemplate jdbc;
    @PersistenceContext EntityManager em;
    @MockitoBean FacilityManagementAuthorizationService access;
    @MockitoBean EquipmentManagementAuthorizationService equipmentAccess;
    @MockitoBean OrganizationUnitScopeService organization;
    private final CurrentIdentity actor = new CurrentIdentity(9L, "synthetic", 11L);
    private static final String COMPANY = "7";
    private final Scope scope = new Scope(actor, 7L);
    private final EquipmentManagementService.Scope equipmentScope = new EquipmentManagementService.Scope(actor, 7L);
    private record MemberFixture(long equipment, long installation, long inlet, long outlet) {}
    private record Fixture(long facility, MemberFixture a, MemberFixture b, MemberFixture c, MemberFixture d,
                           MemberFixture foreign, MemberFixture future, MemberFixture optional) {}
    private Fixture fixture() {
        when(access.write(actor, 7L)).thenReturn(new FacilityManagementAuthorizationService.Actor(9L, "synthetic"));
        when(equipmentAccess.write(actor, 7L)).thenReturn(new EquipmentManagementAuthorizationService.Actor(9L, "synthetic"));
        when(equipmentAccess.writeInstallation(actor, 7L)).thenReturn(new EquipmentManagementAuthorizationService.Actor(9L, "synthetic"));
        when(organization.eligibleOperatingOwnerIds(eq(7L), any())).thenReturn(Set.of(12L));
        when(organization.lockFacilityUnit(eq(7L), eq(12L), any())).thenReturn(true);
        return new TransactionTemplate(transactions).execute(tx -> {
            String code = "FC_" + UUID.randomUUID().toString().substring(0, 8);
            var type = new FacilityType(code, null, null, "Synthetic facility", true);
            var status = new AssetStatus(code, null, null, "Synthetic status", true);
            em.persist(type); em.persist(status);
            var f = new Facility(code, code, null, null, null, null, null, null, 12L, null, null, type, status, null);
            var other = new Facility(code+"X", code, null, null, null, null, null, null, 12L, null, null, type, status, null);
            em.persist(f); em.persist(other); em.flush();
            var day = LocalDate.now(java.time.ZoneOffset.UTC);
            return new Fixture(f.getId(), member(f, day.minusDays(2), false, true),
                    member(f, day.minusDays(2), true, true), member(f, day.minusDays(2), true, true),
                    member(f, day.minusDays(2), true, false), member(other, day.minusDays(2), true, true),
                    member(f, day.plusDays(2), true, true), member(f, day.minusDays(2), false, false));
        });
    }
    private MemberFixture member(Facility f, LocalDate start, boolean in, boolean out) {
        String code = "EC_" + UUID.randomUUID().toString().substring(0, 8);
        var type = new EquipmentType(code, null, null, "Synthetic pump", true); em.persist(type);
        var model = new EquipmentModel(code, "Synthetic model", code, null, 1L, type); em.persist(model);
        var e = new Equipment(code, code, null, null, start.minusDays(1), null, null, 12L, model, f.getAssetStatus());
        em.persist(e); em.flush();
        var i = new EquipmentInstallation(start, null, null, null, null, null, e, f); em.persist(i);
        var inlet = new EquipmentPort(e, "IN", "INLET", "GAS", in);
        var outlet = new EquipmentPort(e, "OUT", "OUTLET", "GAS", out);
        em.persist(inlet); em.persist(outlet); em.flush();
        return new MemberFixture(e.getId(), i.getId(), inlet.getId(), outlet.getId());
    }
    private Hydraulic edge(MemberFixture a, MemberFixture b) {
        return new Hydraulic(new Endpoint(a.installation(), a.outlet()), new Endpoint(b.installation(), b.inlet()));
    }
    private Snapshot save(Fixture f, long version, List<Long> ids, List<Hydraulic> edges, List<Mechanical> mechanical) {
        return service.replace(scope, f.facility(), new Replacement(version, "Synthetic configuration", ids, edges, mechanical));
    }
    private List<Long> ids(MemberFixture... members) {
        return Arrays.stream(members).map(MemberFixture::installation).toList();
    }
    @Test
    void lifecycleHistoryAndCompleteness() throws Exception {
        var f = fixture();
        var empty = service.current(scope, f.facility());
        assertThat(empty.completeness()).isEqualTo("EMPTY"); assertThat(empty.version()).isZero();
        assertThat(empty.revisionId()).isNull();
        assertThatThrownBy(() -> save(f, 0, List.of(), List.of(), List.of())).isInstanceOf(IllegalStateException.class);
        var first = save(f, 0, ids(f.a()), List.of(), List.of());
        assertThat(first.completeness()).isEqualTo("INCOMPLETE");
        assertThat(first.version()).isEqualTo(1L);
        assertThatThrownBy(() -> save(f, 0, List.of(), List.of(), List.of())).isInstanceOf(IllegalStateException.class);
        assertThat(service.current(scope, f.facility())).isEqualTo(first);
        assertThat(service.history(scope, f.facility(), 0, 100).items()).containsExactly(first);
        var edges = List.of(edge(f.a(), f.b()), edge(f.a(), f.c()), edge(f.b(), f.d()), edge(f.c(), f.d()));
        var members = ids(f.a(), f.b(), f.c(), f.d());
        var mechanical = List.of(new Mechanical(f.a().installation(), f.d().installation()));
        var complete = save(f, first.version(), members, edges, mechanical);
        assertThat(complete.completeness()).isEqualTo("COMPLETE");
        assertThat(complete.version()).isEqualTo(2L);
        assertThatThrownBy(() -> save(f, first.version(), ids(f.optional()), List.of(), List.of())).isInstanceOf(IllegalStateException.class);
        assertThat(service.current(scope, f.facility())).isEqualTo(complete);
        assertThat(complete.graph().hydraulic()).containsExactlyInAnyOrderElementsOf(edges);
        assertThat(complete.graph().mechanical()).containsExactlyElementsOf(mechanical);
        assertThatThrownBy(() -> save(f, first.version(), members, edges, mechanical)).isInstanceOf(IllegalStateException.class);
        assertThatThrownBy(() -> save(f, complete.version(), members.reversed(), edges.reversed(), mechanical)).isInstanceOf(IllegalStateException.class);
        var optional = save(f, complete.version(), ids(f.optional()), List.of(), List.of());
        assertThat(optional.completeness()).isEqualTo("COMPLETE");
        var cleared = save(f, optional.version(), List.of(), List.of(), List.of());
        assertThat(cleared.completeness()).isEqualTo("EMPTY");
        assertThat(service.current(scope, f.facility())).isEqualTo(cleared);
        var historical = service.revision(scope, f.facility(), first.revisionId());
        assertThat(historical).isEqualTo(first);
        var page = service.history(scope, f.facility(), 0, 1);
        assertThat(page.items()).hasSize(1); assertThat(page.nextAfterId()).isEqualTo(first.revisionId());
        assertThat(page.items()).containsExactly(first);
        assertThat(service.history(scope, f.facility(), page.nextAfterId(), 100).items()).containsExactly(complete, optional, cleared);
        // Two different first replacements based on the same virtual empty version.
        var race = fixture();
        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            var start = new CountDownLatch(1);
            var left = executor.submit(() -> { start.await(); try { return save(race, 0, ids(race.a()), List.of(), List.of()); } catch (IllegalStateException ex) { return (Snapshot) null; } });
            var right = executor.submit(() -> { start.await(); try { return save(race, 0, ids(race.b()), List.of(), List.of()); } catch (IllegalStateException ex) { return (Snapshot) null; } });
            start.countDown();
            var a = left.get(30, TimeUnit.SECONDS);
            var b = right.get(30, TimeUnit.SECONDS);
            assertThat((a == null) ^ (b == null)).isTrue();
            var winner = a == null ? b : a;
            assertThat(winner.version()).isEqualTo(1L);
            assertThat(service.current(scope, race.facility())).isEqualTo(winner);
            assertThat(service.history(scope, race.facility(), 0, 100).items()).containsExactly(winner);
        }
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM T_20_02_01 WHERE F_02='facility.configuration.replace'", Long.class)).isPositive();
    }
    @Test
    void rejectsInvalidGraphAndUnauthorizedReads() {
        var f = fixture(); var a = f.a(); var b = f.b();
        var e = edge(a,b);
        assertThatThrownBy(() -> save(f, 0, ids(a,b), List.of(e,e), List.of())).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> save(f, 0, ids(a), List.of(edge(a,a)), List.of())).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> save(f, 0, ids(a), List.of(e), List.of())).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> save(f, 0, ids(a,b), List.of(new Hydraulic(e.target(),e.source())), List.of())).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> save(f, 0, ids(f.foreign()), List.of(), List.of())).isInstanceOf(AccessDeniedException.class);
        assertThatThrownBy(() -> save(f, 0, ids(f.future()), List.of(), List.of())).isInstanceOf(AccessDeniedException.class);
        assertThat(service.current(scope, f.facility()).revisionId()).isNull();
        var first = save(f, 0, ids(a), List.of(), List.of());
        doThrow(new AccessDeniedException("Denied")).when(equipmentAccess).read(actor, 7L);
        assertThatThrownBy(() -> service.current(scope, f.facility())).isInstanceOf(AccessDeniedException.class);
        assertThatThrownBy(() -> service.history(scope, f.facility(), 0, 1)).isInstanceOf(AccessDeniedException.class);
        assertThatThrownBy(() -> service.revision(scope, f.facility(), first.revisionId())).isInstanceOf(AccessDeniedException.class);
    }
    @Test
    void portProvisioningDoesNotRewriteHistoryAndRemovalRequiresClear() throws Exception {
        var f = fixture(); var a = f.a();
        var first = save(f, 0, ids(a), List.of(), List.of());
        var ack = equipmentService.portCreate(equipmentScope, a.equipment(), new EquipmentManagementService.PortCreate("EXTRA", "INLET", "GAS", true),
                new EquipmentManagementService.Revision(0, "Synthetic port", UUID.randomUUID().toString()));
        assertThat(equipmentService.equipmentPortPage(equipmentScope, a.equipment(), 0, Locale.ENGLISH).items()).hasSize(3);
        assertThat(service.current(scope, f.facility()).graph()).isEqualTo(first.graph());
        var rev = new EquipmentManagementService.Revision(ack.version(), "Synthetic removal", UUID.randomUUID().toString());
        var removal = new EquipmentManagementService.InstallationRemove(LocalDate.now(java.time.ZoneOffset.UTC));
        assertThatThrownBy(() -> equipmentService.installationRemove(equipmentScope, a.equipment(), a.installation(), removal, rev)).isInstanceOf(IllegalStateException.class);
        var futureRemoval = new EquipmentManagementService.InstallationRemove(LocalDate.now(java.time.ZoneOffset.UTC).plusDays(10));
        assertThatThrownBy(() -> equipmentService.installationRemove(equipmentScope, a.equipment(), a.installation(), futureRemoval, rev))
                .isInstanceOf(IllegalStateException.class);
        assertThat(service.current(scope, f.facility())).isEqualTo(first);
        save(f, first.version(), List.of(), List.of(), List.of());
        equipmentService.installationRemove(equipmentScope, a.equipment(), a.installation(), removal, rev);
        assertThat(service.revision(scope, f.facility(), first.revisionId()).graph()).isEqualTo(first.graph());

        // Both operations lock the Equipment root. Either serial order is valid,
        // but the configuration must capture one complete, immutable catalog.
        var race = fixture();
        var member = race.a();
        var initialPorts = equipmentService.equipmentPortPage(equipmentScope, member.equipment(), 0, Locale.ENGLISH).items();
        assertThat(initialPorts).hasSize(2);
        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            var start = new CountDownLatch(1);
            var configuration = executor.submit(() -> {
                start.await();
                return save(race, 0, ids(member), List.of(), List.of());
            });
            var provision = executor.submit(() -> {
                start.await();
                return equipmentService.portCreate(equipmentScope, member.equipment(),
                        new EquipmentManagementService.PortCreate("RACE_EXTRA", "INLET", "GAS", true),
                        new EquipmentManagementService.Revision(0, "Synthetic concurrent port", UUID.randomUUID().toString()));
            });
            start.countDown();
            var snapshot = configuration.get(30, TimeUnit.SECONDS);
            var provisioned = provision.get(30, TimeUnit.SECONDS);
            assertThat(snapshot.version()).isEqualTo(1L);
            assertThat(provisioned.version()).isEqualTo(1L);
            var finalPorts = equipmentService.equipmentPortPage(equipmentScope, member.equipment(), 0, Locale.ENGLISH).items();
            assertThat(finalPorts).hasSize(3);
            // Catalog encoding is canonical v1, ordered by immutable port ID.
            String beforeCatalog = catalog(initialPorts);
            String afterCatalog = catalog(finalPorts);
            assertThat(snapshot.graph().members()).hasSize(1);
            assertThat(snapshot.graph().members().getFirst().portSnapshot()).isIn(beforeCatalog, afterCatalog);
            assertThat(service.current(scope, race.facility())).isEqualTo(snapshot);
            assertThat(service.revision(scope, race.facility(), snapshot.revisionId())).isEqualTo(snapshot);
            assertThat(service.history(scope, race.facility(), 0, 100).items()).containsExactly(snapshot);
        }
    }
    private String catalog(List<EquipmentManagementService.PortDetail> entries) {
        return "v1" + entries.stream().sorted(Comparator.comparing(EquipmentManagementService.PortDetail::portId))
                .map(port -> "\n" + port.portId() + "|" + port.code() + "|" + port.direction()
                        + "|" + port.compatibilityKey() + "|" + (port.required() ? "1" : "0"))
                .collect(java.util.stream.Collectors.joining());
    }
    @Test
    void auditFailureRollsBackConfiguration() throws Exception {
        var f = fixture();
        // Stub the spy target directly: the transactional proxy requires an active
        // transaction even while Mockito is registering an invocation.
        FacilityManagementAuditService target = AopTestUtils.getUltimateTargetObject(audit);
        doThrow(new IllegalStateException("Synthetic audit failure")).when(target).management(
                eq("facility.configuration.replace"), anyString(), anyLong(), anyLong(), anyLong(),
                anyString(), anyString(), anyString(), anyList());
        assertThatThrownBy(() -> save(f, 0, ids(f.a()), List.of(), List.of())).isInstanceOf(IllegalStateException.class);
        assertThat(service.current(scope, f.facility()).revisionId()).isNull();
        assertThat(service.history(scope, f.facility(), 0, 100).items()).isEmpty();

        var revoked = fixture();
        var finalAdmission = new CountDownLatch(1);
        var resume = new CountDownLatch(1);
        var checks = new java.util.concurrent.atomic.AtomicInteger();
        var allowed = new java.util.concurrent.atomic.AtomicBoolean(true);
        when(access.write(actor, 7L)).thenAnswer(invocation -> {
            if (checks.incrementAndGet() == 3) {
                finalAdmission.countDown();
                if (!resume.await(20, TimeUnit.SECONDS)) throw new IllegalStateException("Timed out awaiting authorization change");
            }
            if (!allowed.get()) throw new AccessDeniedException("Denied");
            return new FacilityManagementAuthorizationService.Actor(9L, "synthetic");
        });
        // This changes admission at the mocked authority boundary, after the
        // persistence flush but before the mandatory final permission recheck.
        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            var pending = executor.submit(() -> save(revoked, 0, ids(revoked.a()), List.of(), List.of()));
            try {
                assertThat(finalAdmission.await(20, TimeUnit.SECONDS)).isTrue();
                allowed.set(false);
            } finally {
                resume.countDown();
            }
            assertThatThrownBy(() -> pending.get(30, TimeUnit.SECONDS)).hasCauseInstanceOf(AccessDeniedException.class);
        }
        assertThat(checks.get()).isEqualTo(3);
        assertThat(service.current(scope, revoked.facility()).revisionId()).isNull();
        assertThat(service.history(scope, revoked.facility(), 0, 100).items()).isEmpty();
    }
    @Test
    void concurrentSaveAndRemovalCannotBothSucceed() throws Exception {
        var f = fixture(); var a = f.a();
        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            var start = new CountDownLatch(1);
            var save = executor.submit(() -> { start.await(); try { save(f, 0, ids(a), List.of(), List.of()); return true; } catch (IllegalStateException | AccessDeniedException ex) { return false; } });
            var remove = executor.submit(() -> { start.await(); try {
                equipmentService.installationRemove(equipmentScope, a.equipment(), a.installation(),
                        new EquipmentManagementService.InstallationRemove(LocalDate.now(java.time.ZoneOffset.UTC)),
                        new EquipmentManagementService.Revision(0, "Synthetic removal", UUID.randomUUID().toString())); return true;
            } catch (IllegalStateException | AccessDeniedException ex) { return false; } });
            start.countDown();
            boolean saved = save.get(30, TimeUnit.SECONDS), removed = remove.get(30, TimeUnit.SECONDS);
            assertThat(saved ^ removed).isTrue();
            assertThat(service.current(scope, f.facility()).graph().members()).hasSize(saved ? 1 : 0);
        }

        // A removal already scheduled for the future permits an effective
        // snapshot today. A snapshot is immutable, not recalculated at read time.
        var scheduled = fixture();
        var scheduledMember = scheduled.a();
        LocalDate end = LocalDate.now(java.time.ZoneOffset.UTC).plusDays(10);
        equipmentService.installationRemove(equipmentScope, scheduledMember.equipment(), scheduledMember.installation(),
                new EquipmentManagementService.InstallationRemove(end),
                new EquipmentManagementService.Revision(0, "Synthetic future removal", UUID.randomUUID().toString()));
        var snapshot = save(scheduled, 0, ids(scheduledMember), List.of(), List.of());
        assertThat(snapshot.effectiveDate()).isBefore(end);
        assertThat(snapshot.graph().members()).hasSize(1);
        assertThat(service.current(scope, scheduled.facility())).isEqualTo(snapshot);
        var cleared = save(scheduled, snapshot.version(), List.of(), List.of(), List.of());
        assertThat(cleared.completeness()).isEqualTo("EMPTY");
        assertThat(service.revision(scope, scheduled.facility(), snapshot.revisionId())).isEqualTo(snapshot);
        assertThat(service.history(scope, scheduled.facility(), 0, 100).items()).containsExactly(snapshot, cleared);
    }
}
