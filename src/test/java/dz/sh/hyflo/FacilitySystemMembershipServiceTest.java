package dz.sh.hyflo;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import dz.sh.hyflo.modules.engineering.assets.application.service.FacilityTopologyReferenceService;
import dz.sh.hyflo.modules.engineering.topology.application.service.TopologyManagementService;
import dz.sh.hyflo.modules.engineering.topology.domain.model.PipelineSystem;
import dz.sh.hyflo.modules.engineering.topology.domain.model.PipelineSystemFacility;
import dz.sh.hyflo.modules.engineering.topology.infrastructure.persistence.repository.PipelineSystemFacilityRepository;
import dz.sh.hyflo.modules.engineering.topology.infrastructure.persistence.repository.PipelineSystemRepository;
import dz.sh.hyflo.modules.engineering.topology.infrastructure.persistence.repository.TopologyRevisionRepository;
import dz.sh.hyflo.modules.foundation.identity.application.service.SessionAuthenticationService.CurrentIdentity;
import dz.sh.hyflo.modules.foundation.identity.application.service.TopologyManagementAuthorizationService;
import dz.sh.hyflo.modules.foundation.organization.application.service.OrganizationUnitScopeService;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class FacilitySystemMembershipServiceTest {
    @Mock TopologyManagementAuthorizationService access;
    @Mock OrganizationUnitScopeService organization;
    @Mock PipelineSystemRepository systems;
    @Mock PipelineSystemFacilityRepository links;
    @Mock TopologyRevisionRepository revisions;
    @Mock FacilityTopologyReferenceService facilities;
    @InjectMocks TopologyManagementService service;

    private final CurrentIdentity actor = new CurrentIdentity(9L, "synthetic", 11L);

    private TopologyManagementService.Scope admittedCompany() {
        when(organization.eligibleOperatingOwnerIds(eq(7L), any(LocalDate.class))).thenReturn(Set.of(12L));
        return new TopologyManagementService.Scope(actor, 7L);
    }

    @Test
    void listsOnlyRecordedMembershipAfterBothFacilityAndSystemAdmission() {
        var root = mock(PipelineSystem.class);
        when(root.getId()).thenReturn(42L);
        when(root.getOwnerOrganizationUnitId()).thenReturn(12L);
        when(root.getVersion()).thenReturn(9L);
        when(root.getCode()).thenReturn("GZ2");
        when(root.getNameEn()).thenReturn("Pipeline System GZ2");
        var link = new PipelineSystemFacility(11L, root);
        ReflectionTestUtils.setField(link, "id", 21L);
        when(facilities.selected(eq(Set.of(12L)), any(LocalDate.class), eq(11L), eq(false)))
                .thenReturn(new FacilityTopologyReferenceService.Endpoint(11L, "F11", "Facility eleven", true));
        when(links.facilityManagementPage(11L, 0L, PageRequest.of(0, 101))).thenReturn(List.of(link));
        when(systems.findById(42L)).thenReturn(Optional.of(root));

        var result = service.facilitySystemPage(admittedCompany(), 11L, 0L, Locale.ENGLISH);
        assertEquals(11L, result.facilityId());
        assertNull(result.nextAfterId());
        assertEquals(1, result.items().size());
        assertEquals(21L, result.items().get(0).associationId());
        assertEquals(42L, result.items().get(0).systemId());
        assertEquals(9L, result.items().get(0).version());
        assertEquals("Pipeline System GZ2", result.items().get(0).system().label());
        verify(access).read(actor, 7L);
        verify(facilities).selected(eq(Set.of(12L)), any(LocalDate.class), eq(11L), eq(false));
    }

    @Test
    void rejectsInaccessibleFacilityBeforeQueryingMemberships() {
        when(facilities.selected(eq(Set.of(12L)), any(LocalDate.class), eq(11L), eq(false)))
                .thenThrow(new AccessDeniedException("Access denied"));
        assertThrows(AccessDeniedException.class,
                () -> service.facilitySystemPage(admittedCompany(), 11L, 0L, Locale.ENGLISH));
        verifyNoInteractions(links);
    }

    @Test
    void rejectsUndisclosableSystemInsteadOfReturningPartialMemberships() {
        var root = mock(PipelineSystem.class);
        when(root.getId()).thenReturn(42L);
        when(root.getOwnerOrganizationUnitId()).thenReturn(99L);
        var link = new PipelineSystemFacility(11L, root);
        ReflectionTestUtils.setField(link, "id", 21L);
        when(facilities.selected(eq(Set.of(12L)), any(LocalDate.class), eq(11L), eq(false)))
                .thenReturn(new FacilityTopologyReferenceService.Endpoint(11L, "F11", "Facility eleven", true));
        when(links.facilityManagementPage(11L, 0L, PageRequest.of(0, 101))).thenReturn(List.of(link));
        when(systems.findById(42L)).thenReturn(Optional.of(root));
        assertThrows(AccessDeniedException.class,
                () -> service.facilitySystemPage(admittedCompany(), 11L, 0L, Locale.ENGLISH));
        verify(access).read(actor, 7L);
    }
}
