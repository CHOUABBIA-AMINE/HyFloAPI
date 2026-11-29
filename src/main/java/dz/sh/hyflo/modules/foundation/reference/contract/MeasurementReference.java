/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : MeasurementReference
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Record
 * @Layer       : Contract
 * @Module      : Modules / Foundation / Reference
 * @Package     : dz.sh.hyflo.modules.foundation.reference.contract
 *
 * @Description : Immutable scalar metric and unit descriptors and physical basis checks.
 */

package dz.sh.hyflo.modules.foundation.reference.contract;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.Set;

/** A resolved metric and its optional compatible unit; not authorization evidence. */
public record MeasurementReference(Metric metric, Unit unit) {
    public record Metric(Long id, Long domainId, String domainCode) {
        public Metric {
            positive(id);
            if ((domainId == null) != (domainCode == null)) {
                throw new IllegalArgumentException("Incomplete metric domain");
            }
            if (domainId != null) {
                positive(domainId);
                stable(domainCode);
            }
        }
        public boolean numeric() { return domainId != null; }
    }

    public record Unit(Long id, Long domainId, String domainCode, String code) {
        public Unit {
            positive(id);
            positive(domainId);
            stable(domainCode);
            stable(code);
        }

        public void requireQuantity(String quantity, String pressureBasis, String volumeBasis,
                BigDecimal temperatureK, BigDecimal pressurePaAbsolute) {
            if (!Objects.equals(domainCode, quantity)) {
                throw new IllegalArgumentException("Unit does not match boundary quantity");
            }
            validateBasis(domainCode, pressureBasis, volumeBasis, temperatureK, pressurePaAbsolute);
        }
    }

    public MeasurementReference {
        if (metric == null || metric.numeric() != (unit != null)) {
            throw new IllegalArgumentException("Numeric metric requires a unit; nonnumeric metric forbids one");
        }
        if (unit != null && (!metric.domainId().equals(unit.domainId())
                || !metric.domainCode().equals(unit.domainCode()))) {
            throw new IllegalArgumentException("Metric and unit domains differ");
        }
    }

    public Long metricId() { return metric.id(); }
    public Long unitId() { return unit == null ? null : unit.id(); }

    public void requirePoint(String valueType, Long suppliedUnitId) {
        if (valueType == null || !Set.of("NUMERIC", "TEXT", "BOOLEAN").contains(valueType)
                || metric.numeric() != "NUMERIC".equals(valueType)
                || !Objects.equals(unitId(), suppliedUnitId)) {
            throw new IllegalArgumentException("Measurement shape or unit mismatch");
        }
    }

    public void requireNumeric(Long suppliedUnitId, String pressureBasis, String volumeBasis,
            BigDecimal temperatureK, BigDecimal pressurePaAbsolute) {
        if (!metric.numeric() || !Objects.equals(unitId(), suppliedUnitId)) {
            throw new IllegalArgumentException("Numeric measurement requires its resolved unit");
        }
        validateBasis(metric.domainCode(), pressureBasis, volumeBasis, temperatureK, pressurePaAbsolute);
    }

    public static void validateBasis(String domain, String pressureBasis, String volumeBasis,
            BigDecimal temperatureK, BigDecimal pressurePaAbsolute) {
        boolean pressure = "PRESSURE".equals(domain);
        boolean volume = "VOLUME".equals(domain) || "VOLUMETRIC_FLOW".equals(domain);
        if (pressure ? pressureBasis == null || !Set.of("ABSOLUTE", "GAUGE", "DIFFERENTIAL").contains(pressureBasis)
                : pressureBasis != null) {
            throw new IllegalArgumentException("Pressure basis does not match quantity domain");
        }
        if (volume ? volumeBasis == null || !Set.of("ACTUAL", "STANDARD").contains(volumeBasis)
                : volumeBasis != null) {
            throw new IllegalArgumentException("Volume basis does not match quantity domain");
        }
        boolean standard = "STANDARD".equals(volumeBasis);
        if (standard != (temperatureK != null) || standard != (pressurePaAbsolute != null)
                || (standard && (temperatureK.signum() <= 0 || pressurePaAbsolute.signum() <= 0))) {
            throw new IllegalArgumentException("Standard volume requires positive absolute reference conditions");
        }
    }

    public static BigDecimal barAbsoluteToPa(BigDecimal barAbsolute) {
        return barAbsolute == null ? null : barAbsolute.movePointRight(5);
    }

    /** Scale conversion only: never changes pressure basis or infers ambient pressure. */
    public static BigDecimal convertPressure(BigDecimal value, Unit from, Unit to, String pressureBasis) {
        if (value == null || from == null || to == null || !"PRESSURE".equals(from.domainCode())
                || !"PRESSURE".equals(to.domainCode()) || !from.domainId().equals(to.domainId())
                || !Set.of("BAR", "PA").contains(from.code()) || !Set.of("BAR", "PA").contains(to.code())) {
            throw new IllegalArgumentException("Unsupported pressure unit conversion");
        }
        validateBasis("PRESSURE", pressureBasis, null, null, null);
        if (from.code().equals(to.code())) {
            if (!from.id().equals(to.id())) throw new IllegalArgumentException("Conflicting unit identity");
            return value;
        }
        return "BAR".equals(from.code()) ? value.movePointRight(5) : value.movePointLeft(5);
    }

    private static void positive(Long id) {
        if (id == null || id <= 0) throw new IllegalArgumentException("Positive reference identity required");
    }

    private static void stable(String code) {
        if (code == null || !code.matches("[A-Z][A-Z0-9_]{0,63}")) {
            throw new IllegalArgumentException("Stable quantity or unit code required");
        }
    }
}
