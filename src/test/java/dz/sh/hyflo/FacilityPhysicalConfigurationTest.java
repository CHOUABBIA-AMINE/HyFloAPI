package dz.sh.hyflo;

import dz.sh.hyflo.modules.engineering.assets.domain.model.*;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class FacilityPhysicalConfigurationTest {
    private static final Instant NOW = Instant.parse("2026-12-26T23:59:59Z");
    private static final LocalDate DAY = LocalDate.of(2026, 12, 26);

    private final Facility facility = facility(1L);
    private final FacilityPhysicalConfiguration root = new FacilityPhysicalConfiguration(facility);
    private final FacilityPhysicalConfigurationRevision revision = revision("INCOMPLETE");

    private static Facility facility(long id) {
        var f = mock(Facility.class);
        when(f.getId()).thenReturn(id);
        return f;
    }

    private static Equipment equipment(long id) {
        var e = mock(Equipment.class);
        when(e.getId()).thenReturn(id);
        return e;
    }

    private static EquipmentInstallation installation(long id, Equipment e, Facility f,
            LocalDate start, LocalDate end) {
        var i = mock(EquipmentInstallation.class);
        when(i.getId()).thenReturn(id);
        when(i.getEquipment()).thenReturn(e);
        when(i.getFacility()).thenReturn(f);
        when(i.getInstallationDate()).thenReturn(start);
        when(i.getRemovalDate()).thenReturn(end);
        return i;
    }

    private static EquipmentPort port(long id, Equipment e, String code, String direction,
            String key, boolean required) {
        var p = new EquipmentPort(e, code, direction, key, required);
        ReflectionTestUtils.setField(p, "id", id);
        return p;
    }

    private FacilityPhysicalConfigurationRevision revision(String completeness) {
        return new FacilityPhysicalConfigurationRevision(root, completeness, "Synthetic revision", NOW, 7L);
    }

    private FacilityConfigurationMember member(long id, Equipment e, EquipmentPort... ports) {
        return new FacilityConfigurationMember(revision, installation(id, e, facility, DAY, null), List.of(ports));
    }

    @Test
    void validatesPortDefinitionsAndDirectedCompatibility() {
        var e = equipment(10);
        var out = port(1, e, " discharge ", "OUTLET", " gas ", true);
        var in = port(2, e, "SUCTION", "INLET", "GAS", false);
        assertThat(out.getCode()).isEqualTo("DISCHARGE");
        assertThat(out.getCompatibilityKey()).isEqualTo("GAS");
        assertThat(out.isRequired()).isTrue();
        assertThat(in.isRequired()).isFalse();
        assertThat(out.canConnectTo(in)).isTrue();
        assertThat(in.canConnectTo(out)).isFalse();
        assertThat(out.canConnectTo(out)).isFalse();
        assertThat(out.canConnectTo(null)).isFalse();
        assertThat(out.canConnectTo(port(3, e, "LIQUID", "INLET", "OIL", true))).isFalse();
        for (String code : List.of("", "A|B", "A B", "1A", "A".repeat(65))) {
            assertThatIllegalArgumentException().isThrownBy(() -> new EquipmentPort(e, code, "INLET", "GAS", true));
        }
        assertThatIllegalArgumentException().isThrownBy(() -> new EquipmentPort(e, "P", "BOTH", "GAS", true));
        assertThatIllegalArgumentException().isThrownBy(() -> new EquipmentPort(e, "P", "INLET", "G|AS", true));
        assertThatIllegalArgumentException().isThrownBy(() -> new EquipmentPort(equipment(0), "P", "INLET", "GAS", true));
    }

    @Test
    void capturesCanonicalCatalogAndPreservesEarlierRevision() {
        var e = equipment(10);
        var out = port(12, e, "OUT", "OUTLET", "GAS", false);
        var in = port(11, e, "IN", "INLET", "GAS", true);
        var i = installation(20, e, facility, DAY, DAY.plusDays(1));
        var catalog = new ArrayList<>(List.of(out, in));
        var m = new FacilityConfigurationMember(revision, i, catalog);
        String expected = "v1\n11|IN|INLET|GAS|1\n12|OUT|OUTLET|GAS|0";
        assertThat(m.getPortSnapshot()).isEqualTo(expected);
        catalog.clear();
        assertThat(m.getPortSnapshot()).isEqualTo(expected);
        assertThat(root.advanceRevision()).isEqualTo(2);
        var next = revision("COMPLETE");
        assertThat(next.getRevisionNumber()).isEqualTo(2);
        assertThat(revision.getRevisionNumber()).isEqualTo(1);
        assertThat(revision.getCompleteness()).isEqualTo("INCOMPLETE");
        assertThat(revision.getEffectiveDate()).isEqualTo(DAY);
        assertThat(revision.getCreatedByActorId()).isEqualTo(7L);
        assertThat(new FacilityConfigurationMember(next, i, List.of()).getPortSnapshot()).isEqualTo("v1");
        assertThat(m.getPortSnapshot()).isEqualTo(expected);
        assertThatIllegalArgumentException().isThrownBy(() -> new FacilityConfigurationMember(revision, i, List.of(in, in)));
        assertThatIllegalArgumentException().isThrownBy(() -> new FacilityConfigurationMember(revision, i,
                List.of(in, port(13, e, "IN", "INLET", "GAS", false))));
        assertThatIllegalArgumentException().isThrownBy(() -> new FacilityConfigurationMember(revision, i,
                List.of(port(14, equipment(99), "IN", "INLET", "GAS", true))));
    }

    @Test
    void rejectsForeignAndIneffectiveInstallations() {
        var e = equipment(10);
        for (var i : List.of(installation(20, e, facility(2), DAY, null),
                installation(21, e, facility, DAY.plusDays(1), null),
                installation(22, e, facility, DAY.minusDays(1), DAY))) {
            assertThatIllegalArgumentException().isThrownBy(() -> new FacilityConfigurationMember(revision, i, List.of()));
        }
    }

    @Test
    void supportsSeriesBranchingAndMergingWithoutMechanicalDependency() {
        var a = equipment(10); var b = equipment(11); var c = equipment(12); var d = equipment(13);
        var ao = port(101, a, "OUT", "OUTLET", "GAS", true);
        var bi = port(102, b, "IN", "INLET", "GAS", true);
        var bo = port(103, b, "OUT", "OUTLET", "GAS", true);
        var ci = port(104, c, "IN", "INLET", "GAS", true);
        var co = port(105, c, "OUT", "OUTLET", "GAS", true);
        var di = port(106, d, "IN", "INLET", "GAS", true);
        var ma = member(20, a, ao); var mb = member(21, b, bi, bo);
        var mc = member(22, c, ci, co); var md = member(23, d, di);
        var edges = List.of(new FacilityHydraulicConnection(ma, ao, mb, bi),
                new FacilityHydraulicConnection(ma, ao, mc, ci),
                new FacilityHydraulicConnection(mb, bo, md, di),
                new FacilityHydraulicConnection(mc, co, md, di));
        assertThat(edges).hasSize(4);
        assertThat(edges.get(0).getSourcePort()).isSameAs(edges.get(1).getSourcePort());
        assertThat(edges.get(2).getTargetPort()).isSameAs(edges.get(3).getTargetPort());
        var mechanical = new FacilityMechanicalCoupling(ma, md);
        assertThat(mechanical.getDriverMember()).isSameAs(ma);
        assertThat(mechanical.getDrivenMember()).isSameAs(md);
        assertThatIllegalArgumentException().isThrownBy(() -> new FacilityMechanicalCoupling(ma, ma));
        assertThatIllegalArgumentException().isThrownBy(() -> new FacilityHydraulicConnection(mb, bo, mb, bi));
        assertThatIllegalArgumentException().isThrownBy(() -> new FacilityHydraulicConnection(mb, bi, ma, ao));
        assertThatIllegalArgumentException().isThrownBy(() -> new FacilityHydraulicConnection(ma, ao, mb, ci));
        var uncaptured = port(107, b, "EXTRA", "INLET", "GAS", false);
        assertThatIllegalArgumentException().isThrownBy(() -> new FacilityHydraulicConnection(ma, ao, mb, uncaptured));
        root.advanceRevision();
        var later = new FacilityConfigurationMember(revision("COMPLETE"), installation(23, d, facility, DAY, null), List.of(di));
        assertThatIllegalArgumentException().isThrownBy(() -> new FacilityHydraulicConnection(ma, ao, later, di));
        assertThatIllegalArgumentException().isThrownBy(() -> new FacilityMechanicalCoupling(ma, later));
    }

    @Test
    void validatesRevisionProvenanceAndRegisteredStates() {
        for (String state : List.of("EMPTY", "INCOMPLETE", "COMPLETE")) {
            assertThat(revision(state).getCompleteness()).isEqualTo(state);
        }
        assertThatIllegalArgumentException().isThrownBy(() -> revision("QUALIFIED"));
        assertThatIllegalArgumentException().isThrownBy(() -> new FacilityPhysicalConfigurationRevision(root, "EMPTY", " ", NOW, 7L));
        assertThatIllegalArgumentException().isThrownBy(() -> new FacilityPhysicalConfigurationRevision(root, "EMPTY", "Reason", NOW, 0L));
    }
}
