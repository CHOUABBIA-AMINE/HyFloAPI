/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : MeasurementReferenceTest
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Class
 * @Layer       : Test
 * @Module      : Modules / Foundation / Reference
 * @Package     : dz.sh.hyflo
 *
 * @Description : Exercises scalar measurement compatibility and Engineering vocabulary.
 */

package dz.sh.hyflo;

import dz.sh.hyflo.modules.foundation.reference.contract.MeasurementReference;
import dz.sh.hyflo.modules.engineering.topology.contract.EngineeringTargetKind;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

class MeasurementReferenceTest {
    private final MeasurementReference.Unit bar = new MeasurementReference.Unit(1L, 1L, "PRESSURE", "BAR");
    private final MeasurementReference.Unit pa = new MeasurementReference.Unit(2L, 1L, "PRESSURE", "PA");
    private final MeasurementReference.Unit length = new MeasurementReference.Unit(3L, 2L, "LENGTH", "MM");
    private final MeasurementReference.Metric pressure = new MeasurementReference.Metric(10L, 1L, "PRESSURE");

    @Test
    void preservesPressureBasisDuringExactScaleConversion() {
        assertThat(MeasurementReference.convertPressure(new BigDecimal("1"), bar, pa, "ABSOLUTE"))
                .isEqualByComparingTo("100000");
        assertThat(MeasurementReference.convertPressure(new BigDecimal("100000"), pa, bar, "GAUGE"))
                .isEqualByComparingTo("1");
        assertThatIllegalArgumentException().isThrownBy(() ->
                MeasurementReference.convertPressure(BigDecimal.ONE, bar, length, "ABSOLUTE"));
        assertThatIllegalArgumentException().isThrownBy(() ->
                MeasurementReference.convertPressure(BigDecimal.ONE, bar, pa, null));
        assertThatIllegalArgumentException().isThrownBy(() ->
                MeasurementReference.convertPressure(BigDecimal.ONE, bar,
                        new MeasurementReference.Unit(4L, 1L, "PRESSURE", "MPA"), "ABSOLUTE"));
    }

    @Test
    void requiresCompatibleUnitsAndNumericShape() {
        var reference = new MeasurementReference(pressure, bar);
        reference.requirePoint("NUMERIC", 1L);
        assertThatIllegalArgumentException().isThrownBy(() -> new MeasurementReference(pressure, length));
        assertThatIllegalArgumentException().isThrownBy(() -> new MeasurementReference(pressure, null));
        assertThatIllegalArgumentException().isThrownBy(() -> reference.requirePoint("BOOLEAN", 1L));
        assertThatIllegalArgumentException().isThrownBy(() -> reference.requireNumeric(2L, "ABSOLUTE", null, null, null));
        var nonnumeric = new MeasurementReference(new MeasurementReference.Metric(11L, null, null), null);
        nonnumeric.requirePoint("BOOLEAN", null);
        nonnumeric.requirePoint("TEXT", null);
        assertThatIllegalArgumentException().isThrownBy(() -> nonnumeric.requirePoint("NUMERIC", null));
        assertThatIllegalArgumentException().isThrownBy(() ->
                new MeasurementReference(nonnumeric.metric(), bar));
    }

    @Test
    void rejectsAbsentOrIncompatibleBasisAndIncompleteConditions() {
        var reference = new MeasurementReference(pressure, bar);
        reference.requireNumeric(1L, "ABSOLUTE", null, null, null);
        assertThatIllegalArgumentException().isThrownBy(() -> reference.requireNumeric(1L, null, null, null, null));
        assertThatIllegalArgumentException().isThrownBy(() -> reference.requireNumeric(1L, "ABSOLUTE", "ACTUAL", null, null));
        var volume = new MeasurementReference(new MeasurementReference.Metric(12L, 3L, "VOLUME"),
                new MeasurementReference.Unit(4L, 3L, "VOLUME", "M3"));
        var t = new BigDecimal("288.15");
        var p = MeasurementReference.barAbsoluteToPa(new BigDecimal("1.01325"));
        assertThat(p).isEqualByComparingTo("101325");
        volume.requireNumeric(4L, null, "STANDARD", t, p);
        volume.requireNumeric(4L, null, "ACTUAL", null, null);
        assertThatIllegalArgumentException().isThrownBy(() -> volume.requireNumeric(4L, null, null, null, null));
        assertThatIllegalArgumentException().isThrownBy(() -> volume.requireNumeric(4L, null, "STANDARD", t, null));
        assertThatIllegalArgumentException().isThrownBy(() -> volume.requireNumeric(4L, null, "STANDARD", t, BigDecimal.ZERO));
        assertThatIllegalArgumentException().isThrownBy(() -> volume.requireNumeric(4L, null, "ACTUAL", t, p));
        assertThatIllegalArgumentException().isThrownBy(() -> length.requireQuantity("PRESSURE", "ABSOLUTE", null, null, null));
    }

    @Test
    void retainsEngineeringVocabularyAndTopologySubset() {
        for (String code : new String[]{"PIPELINE_SYSTEM", "PIPELINE", "PIPELINE_SEGMENT", "TOPOLOGY_NODE"}) {
            assertThat(EngineeringTargetKind.supports(code)).isTrue();
            assertThat(EngineeringTargetKind.isTopology(code)).isTrue();
        }
        assertThat(EngineeringTargetKind.supports("FACILITY")).isTrue();
        assertThat(EngineeringTargetKind.supports("EQUIPMENT")).isTrue();
        assertThat(EngineeringTargetKind.isTopology("EQUIPMENT")).isFalse();
        assertThat(EngineeringTargetKind.supports("EMPLOYEE")).isFalse();
        assertThat(EngineeringTargetKind.supports(null)).isFalse();
    }
}
