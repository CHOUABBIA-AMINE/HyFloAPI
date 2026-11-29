/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : ReferenceIntegrityTest
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Class
 * @Layer       : Test
 * @Package     : dz.sh.hyflo
 *
 * @Description : Verifies scalar reference metadata, opaque keys and owner dispatch.
 */

package dz.sh.hyflo;

import dz.sh.hyflo.modules.coordination.audit.domain.model.AuditAccessRecord;
import dz.sh.hyflo.modules.coordination.audit.domain.model.AuditEvent;
import dz.sh.hyflo.modules.coordination.configuration.domain.model.FeatureFlag;
import dz.sh.hyflo.modules.coordination.configuration.domain.model.ParameterValue;
import dz.sh.hyflo.modules.coordination.integration.domain.model.ExternalSystem;
import dz.sh.hyflo.modules.coordination.notification.domain.model.NotificationMessage;
import dz.sh.hyflo.modules.coordination.notification.domain.model.NotificationRequest;
import dz.sh.hyflo.modules.coordination.notification.domain.model.NotificationType;
import dz.sh.hyflo.modules.coordination.workflow.domain.model.WorkflowInstance;
import dz.sh.hyflo.modules.coordination.workflow.domain.model.WorkflowStateHistory;
import dz.sh.hyflo.modules.engineering.assets.application.service.AssetTargetReferenceService;
import dz.sh.hyflo.modules.engineering.assets.infrastructure.persistence.repository.EquipmentRepository;
import dz.sh.hyflo.modules.engineering.assets.infrastructure.persistence.repository.FacilityRepository;
import dz.sh.hyflo.modules.engineering.topology.application.service.TopologyTargetReferenceService;
import dz.sh.hyflo.modules.engineering.topology.infrastructure.persistence.repository.PipelineRepository;
import dz.sh.hyflo.modules.engineering.topology.infrastructure.persistence.repository.PipelineSegmentRepository;
import dz.sh.hyflo.modules.engineering.topology.infrastructure.persistence.repository.PipelineSystemRepository;
import dz.sh.hyflo.modules.engineering.topology.infrastructure.persistence.repository.TopologyNodeRepository;
import dz.sh.hyflo.modules.foundation.identity.domain.model.AuthorizationScope;
import dz.sh.hyflo.modules.foundation.identity.domain.model.User;
import dz.sh.hyflo.modules.foundation.identity.domain.model.UserEmployeeAssociationEvent;
import dz.sh.hyflo.modules.foundation.identity.domain.model.UserLifecycleEvent;
import dz.sh.hyflo.modules.foundation.infra.domain.model.File;
import dz.sh.hyflo.modules.operation.planning.infrastructure.persistence.PlanningReferenceConstraints;
import jakarta.persistence.Column;
import jakarta.validation.Validation;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.env.MockEnvironment;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

class ReferenceIntegrityTest {
    @Test
    void boxesRequiredReferencesAndPreservesPrimitiveAccessors() throws ReflectiveOperationException {
        record Mapping(Class<?> model, String field, String column, boolean updatable) { }
        var mappings = List.of(
                new Mapping(AuthorizationScope.class, "organizationUnitId", "F_06", false),
                new Mapping(User.class, "owningOrganizationUnitId", "F_05", false),
                new Mapping(UserLifecycleEvent.class, "owningOrganizationUnitId", "F_07", false),
                new Mapping(UserEmployeeAssociationEvent.class, "owningOrganizationUnitId", "F_05", false),
                new Mapping(ParameterValue.class, "changedByActorId", "F_06", false),
                new Mapping(FeatureFlag.class, "changedByActorId", "F_06", true),
                new Mapping(AuditEvent.class, "targetId", "F_06", false),
                new Mapping(AuditAccessRecord.class, "actorId", "F_06", false),
                new Mapping(WorkflowInstance.class, "targetId", "F_04", false),
                new Mapping(WorkflowInstance.class, "initiatedByActorId", "F_05", false),
                new Mapping(WorkflowStateHistory.class, "decidedByActorId", "F_06", false),
                new Mapping(NotificationMessage.class, "recipientUserId", "F_05", false),
                new Mapping(ExternalSystem.class, "ownerOrganizationUnitId", "F_06", false));
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            var validator = factory.getValidator();
            for (var mapping : mappings) {
                var field = mapping.model().getDeclaredField(mapping.field());
                var column = field.getAnnotation(Column.class);
                assertThat(field.getType()).isEqualTo(Long.class);
                assertThat(column.name()).isEqualTo(mapping.column());
                assertThat(column.nullable()).isFalse();
                assertThat(column.updatable()).isEqualTo(mapping.updatable());
                String getter = "get" + Character.toUpperCase(mapping.field().charAt(0)) + mapping.field().substring(1);
                assertThat(mapping.model().getMethod(getter).getReturnType()).isEqualTo(long.class);
                assertThat(validator.validateValue(mapping.model(), mapping.field(), null)).singleElement()
                        .satisfies(violation -> assertThat(violation.getConstraintDescriptor().getAnnotation())
                                .isInstanceOf(NotNull.class));
                assertThat(validator.validateValue(mapping.model(), mapping.field(), 0L)).singleElement()
                        .satisfies(violation -> assertThat(violation.getConstraintDescriptor().getAnnotation())
                                .isInstanceOf(Positive.class));
                assertThat(validator.validateValue(mapping.model(), mapping.field(), 101L)).isEmpty();
            }
        }
        assertThat(File.class.getDeclaredField("sizeBytes").getType()).isEqualTo(long.class);
        assertThat(User.class.getDeclaredField("id").getType()).isEqualTo(Long.class);
        assertThat(FeatureFlag.class.getDeclaredField("version").getType()).isEqualTo(Long.class);
    }

    @Test
    void keepsNotificationKeysOpaqueAndBounded() {
        var type = new NotificationType("DM_REV_NOTICE", null, null, "Notice", 1, true);
        String key = " Éx" + "a".repeat(251) + " ";
        var notification = new NotificationRequest("workflow", key, " HéLLo ", Instant.EPOCH, type);
        assertThat(key).hasSize(255);
        assertThat(notification.getSourceEventKey()).isEqualTo(key);
        assertThat(notification.getTargetReference()).isEqualTo(" HéLLo ");
        var numeric = new NotificationRequest("workflow", "00012", null, Instant.EPOCH, type);
        assertThat(numeric.getSourceEventKey()).isEqualTo("00012");
        assertThat(numeric.getTargetReference()).isNull();
        for (String invalid : new String[]{null, " ", key + "a"}) {
            assertThatThrownBy(() -> new NotificationRequest("workflow", invalid, null, Instant.EPOCH, type))
                    .isInstanceOf(IllegalArgumentException.class).hasMessage("Invalid sourceEventKey");
        }
    }

    @Test
    void dispatchesAllEngineeringKindsToExactlyOneOwnerRepository() {
        var systems = mock(PipelineSystemRepository.class);
        var pipelines = mock(PipelineRepository.class);
        var segments = mock(PipelineSegmentRepository.class);
        var nodes = mock(TopologyNodeRepository.class);
        var facilities = mock(FacilityRepository.class);
        var equipment = mock(EquipmentRepository.class);
        var topology = new TopologyTargetReferenceService(systems, pipelines, segments, nodes);
        var assets = new AssetTargetReferenceService(facilities, equipment);
        when(systems.existsById(101L)).thenReturn(true);
        when(pipelines.existsById(102L)).thenReturn(true);
        when(segments.existsById(103L)).thenReturn(true);
        when(nodes.existsById(104L)).thenReturn(true);
        when(facilities.existsById(105L)).thenReturn(true);
        when(equipment.existsById(106L)).thenReturn(true);

        topology.requireExistingTarget("PIPELINE_SYSTEM", 101L);
        topology.requireExistingTarget("PIPELINE", 102L);
        topology.requireExistingTarget("PIPELINE_SEGMENT", 103L);
        topology.requireExistingTarget("TOPOLOGY_NODE", 104L);
        assets.requireExistingTarget("FACILITY", 105L);
        assets.requireExistingTarget("EQUIPMENT", 106L);
        verify(systems).existsById(101L);
        verify(pipelines).existsById(102L);
        verify(segments).existsById(103L);
        verify(nodes).existsById(104L);
        verify(facilities).existsById(105L);
        verify(equipment).existsById(106L);
        verifyNoMoreInteractions(systems, pipelines, segments, nodes, facilities, equipment);

        String invalid = "Invalid Engineering target reference";
        for (String kind : new String[]{"UNKNOWN", "FACILITY", null, "pipeline"}) {
            assertThatThrownBy(() -> topology.requireExistingTarget(kind, 102L)).hasMessage(invalid);
        }
        for (String kind : new String[]{"UNKNOWN", "PIPELINE", null, "equipment"}) {
            assertThatThrownBy(() -> assets.requireExistingTarget(kind, 105L)).hasMessage(invalid);
        }
        assertThatThrownBy(() -> topology.requireExistingTarget("PIPELINE", 0L)).hasMessage(invalid);
        assertThatThrownBy(() -> assets.requireExistingTarget("FACILITY", 0L)).hasMessage(invalid);
        assertThatThrownBy(() -> topology.requireExistingTarget("PIPELINE_SEGMENT", 102L)).hasMessage(invalid);
        assertThatThrownBy(() -> topology.requireExistingTarget("PIPELINE_SEGMENT", 107L)).hasMessage(invalid);
        verify(segments).existsById(102L);
        verify(segments).existsById(107L);
        verifyNoMoreInteractions(systems, pipelines, segments, nodes, facilities, equipment);
    }

    @Test
    void planningConstraintFailsClosedOutsideAnEmptyDisposableSchema() {
        var exact = schema(1, 1, 0);
        var validate = constraints(exact, "validate");
        validate.afterPropertiesSet();
        validate.destroy();
        verify(exact, never()).execute(anyString());

        var missing = schema(0, 0, 0);
        assertThatThrownBy(() -> new PlanningReferenceConstraints(missing, new MockEnvironment()).afterPropertiesSet())
                .isInstanceOf(IllegalStateException.class).hasMessageContaining("T_40_03_08_FK_02");
        verify(missing, never()).execute(anyString());

        var malformed = schema(1, 0, 0);
        rejectSchema(malformed, "validate");
        rejectSchema(malformed, "update", "dev");
        rejectSchema(schema(2, 1, 0), "create-drop", "test");
        rejectSchema(schema(0, 0, 3), "update", "dev");
        rejectSchema(schema(0, 0, 0), "create-drop", "dev");
        rejectSchema(schema(0, 0, 0), "update", "test");

        var invalidColumn = schema(0, 0, 0);
        when(invalidColumn.queryForObject(contains("information_schema.COLUMNS"), eq(Long.class),
                eq("T_40_03_08"), eq("F_09"), eq("YES"))).thenReturn(0L);
        rejectSchema(invalidColumn, "create-drop", "test");

        var invalidPrimary = schema(0, 0, 0);
        when(invalidPrimary.queryForObject(contains("information_schema.STATISTICS"), eq(Long.class)))
                .thenReturn(0L);
        rejectSchema(invalidPrimary, "create-drop", "test");

        var testDb = installingSchema();
        var test = constraints(testDb, "create-drop", "test");
        test.afterPropertiesSet();
        test.destroy();
        verify(testDb).execute(contains("ON DELETE RESTRICT ON UPDATE RESTRICT"));
        verify(testDb).execute("ALTER TABLE T_40_03_08 DROP FOREIGN KEY T_40_03_08_FK_02");

        var devDb = installingSchema();
        var dev = constraints(devDb, "update", "dev");
        dev.afterPropertiesSet();
        dev.destroy();
        verify(devDb).execute(contains("ON DELETE RESTRICT ON UPDATE RESTRICT"));
        verify(devDb, never()).execute(contains("DROP FOREIGN KEY"));
    }

    private static JdbcTemplate schema(long declared, long exact, long rows) {
        var jdbc = mock(JdbcTemplate.class);
        when(jdbc.queryForObject(contains("information_schema.COLUMNS"), eq(Long.class),
                eq("T_40_03_08"), eq("F_09"), eq("YES"))).thenReturn(1L);
        when(jdbc.queryForObject(contains("information_schema.COLUMNS"), eq(Long.class),
                eq("T_60_01_06"), eq("F_00"), eq("NO"))).thenReturn(1L);
        when(jdbc.queryForObject(contains("information_schema.STATISTICS"), eq(Long.class))).thenReturn(1L);
        when(jdbc.queryForObject(contains("information_schema.TABLE_CONSTRAINTS"), eq(Long.class),
                eq("T_40_03_08_FK_02"))).thenReturn(declared);
        when(jdbc.queryForObject(contains("information_schema.REFERENTIAL_CONSTRAINTS"), eq(Long.class),
                eq("T_40_03_08_FK_02"))).thenReturn(exact);
        when(jdbc.queryForObject("SELECT COUNT(*) FROM T_40_03_08", Long.class)).thenReturn(rows);
        return jdbc;
    }

    private static JdbcTemplate installingSchema() {
        var jdbc = schema(0, 1, 0);
        when(jdbc.queryForObject(contains("information_schema.TABLE_CONSTRAINTS"), eq(Long.class),
                eq("T_40_03_08_FK_02"))).thenReturn(0L, 0L, 1L);
        return jdbc;
    }

    private static PlanningReferenceConstraints constraints(JdbcTemplate jdbc, String mode, String... profiles) {
        var environment = new MockEnvironment().withProperty("spring.jpa.hibernate.ddl-auto", mode);
        environment.setActiveProfiles(profiles);
        return new PlanningReferenceConstraints(jdbc, environment);
    }

    private static void rejectSchema(JdbcTemplate jdbc, String mode, String... profiles) {
        assertThatThrownBy(() -> constraints(jdbc, mode, profiles).afterPropertiesSet())
                .isInstanceOf(IllegalStateException.class).hasMessageContaining("T_40_03_08_FK_02");
        verify(jdbc, never()).execute(anyString());
    }
}
