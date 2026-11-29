/**
 *
 * @Project     : HyFloAPI
 * @Product     : Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : IntelligenceModelTest
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Class
 * @Layer       : Test
 * @Module      : Modules / Intelligence
 * @Package     : dz.sh.hyflo
 *
 * @Description : Verifies the registered Intelligence persistence contract with synthetic evidence.
 */

package dz.sh.hyflo;

import dz.sh.hyflo.modules.foundation.reference.contract.MeasurementReference;
import dz.sh.hyflo.modules.intelligence.analytics.domain.model.AnalyticsDataset;
import dz.sh.hyflo.modules.intelligence.analytics.domain.model.AnalyticsDatasetVersion;
import dz.sh.hyflo.modules.intelligence.analytics.domain.model.AnalyticsDatasetSource;
import dz.sh.hyflo.modules.intelligence.analytics.domain.model.AnalyticsDefinition;
import dz.sh.hyflo.modules.intelligence.analytics.domain.model.AnalyticsDefinitionVersion;
import dz.sh.hyflo.modules.intelligence.analytics.domain.model.AnalyticsRun;
import dz.sh.hyflo.modules.intelligence.analytics.domain.model.AnalyticsMetricValue;
import dz.sh.hyflo.modules.intelligence.analytics.domain.model.AnalyticsInsight;
import dz.sh.hyflo.modules.intelligence.risk.domain.model.RiskRegister;
import dz.sh.hyflo.modules.intelligence.risk.domain.model.RiskMatrix;
import dz.sh.hyflo.modules.intelligence.risk.domain.model.RiskMatrixVersion;
import dz.sh.hyflo.modules.intelligence.risk.domain.model.RiskMatrixCell;
import dz.sh.hyflo.modules.intelligence.risk.domain.model.RiskAssessment;
import dz.sh.hyflo.modules.intelligence.risk.domain.model.RiskDecision;
import dz.sh.hyflo.modules.intelligence.simulation.domain.model.SimulationModel;
import dz.sh.hyflo.modules.intelligence.simulation.domain.model.SimulationModelVersion;
import dz.sh.hyflo.modules.intelligence.simulation.domain.model.SimulationScenario;
import dz.sh.hyflo.modules.intelligence.simulation.domain.model.SimulationScenarioVersion;
import dz.sh.hyflo.modules.intelligence.simulation.domain.model.SimulationBoundaryCondition;
import dz.sh.hyflo.modules.intelligence.simulation.domain.model.SimulationInputSnapshot;
import dz.sh.hyflo.modules.intelligence.simulation.domain.model.SimulationInputReference;
import dz.sh.hyflo.modules.intelligence.simulation.domain.model.SimulationRun;
import dz.sh.hyflo.modules.intelligence.simulation.domain.model.SimulationResult;
import dz.sh.hyflo.modules.intelligence.simulation.domain.model.SimulationValidationFinding;

import java.math.BigDecimal;
import java.time.Instant;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

class IntelligenceModelTest {
    private static final Instant START = Instant.parse("2026-11-29T08:00:00Z");
    private static final Instant OBSERVED = START.plusSeconds(300);
    private static final Instant CAPTURE = START.plusSeconds(600);
    private static final Instant END = START.plusSeconds(900);
    private static final String HASH = "a".repeat(64);

    @Test
    void analyticsPinsPublishedDatasetAndBoundsSourceLineage() {
        var dataset = new AnalyticsDataset("DATA", "Dataset", null, START, 1L, 2L);
        var definition = new AnalyticsDefinition("DEF", "Definition", null, "METRIC", START, 1L, 2L);
        var method = new AnalyticsDefinitionVersion(1, "METHOD", "v1", HASH, START, 11L, 2L, definition);
        var version = new AnalyticsDatasetVersion(1, HASH, HASH, CAPTURE, START, OBSERVED, 2L,
                "Fixture quality", CAPTURE, 12L, 2L, 3L, dataset);
        var lineage = new AnalyticsDatasetSource(1, "TRUSTED_TELEMETRY", "Version-A", HASH, START,
                OBSERVED, 21L, 13L, version);
        assertThat(lineage.getSourceRevisionKey()).isEqualTo("Version-A");
        assertThatIllegalArgumentException().isThrownBy(() -> new AnalyticsDatasetVersion(2, HASH, HASH,
                CAPTURE, START, OBSERVED, 2L, "Fixture quality", CAPTURE, 12L, 2L, null, dataset));
        var unpublished = new AnalyticsDatasetVersion(2, HASH, HASH, CAPTURE, START, OBSERVED, 2L,
                "Fixture quality", null, 12L, 2L, null, dataset);
        assertThatIllegalArgumentException().isThrownBy(() -> new AnalyticsRun("AR_02", "REQUESTED", CAPTURE,
                null, null, null, "trace", 2L, method, unpublished));
        assertThatIllegalArgumentException().isThrownBy(() -> new AnalyticsDatasetSource(2, "TRUSTED_TELEMETRY",
                "Version-A", HASH, START, CAPTURE, 21L, 13L, version));
        assertThatIllegalArgumentException().isThrownBy(() -> new AnalyticsDatasetSource(2, "RAW_TELEMETRY",
                "Version-A", HASH, START, OBSERVED, 21L, 13L, version));
        var run = new AnalyticsRun("AR_01", "SUCCEEDED", CAPTURE, CAPTURE, END, null, "trace", 2L, method, version);
        var value = new AnalyticsMetricValue(1, OBSERVED, "VOLUME", d("8.5"), null, "STANDARD",
                d("288.15"), d("101325"), 31L, run);
        assertThat(value.getNumericValue()).isEqualByComparingTo(d("8.5"));
        var reference = new MeasurementReference(new MeasurementReference.Metric(32L, 3L, "VOLUME"),
                new MeasurementReference.Unit(31L, 3L, "VOLUME", "M3"));
        var canonical = new AnalyticsMetricValue(2, OBSERVED, null, d("8.5"), null, "STANDARD",
                d("288.15"), d("101325"), 31L, run, reference);
        assertThat(canonical.getMetricCode()).isNull();
        assertThat(canonical.getMeasurementMetricId()).isEqualTo(32L);
        assertThatIllegalArgumentException().isThrownBy(() -> new AnalyticsMetricValue(2, OBSERVED,
                "VOLUME", d("8.5"), null, "STANDARD", d("288.15"), d("101325"), 31L, run, reference));
        assertThatIllegalArgumentException().isThrownBy(() -> new AnalyticsMetricValue(2, OBSERVED,
                "VOLUME", d("8.5"), null, "STANDARD", d("288.15"), null, 31L, run));
        assertThatIllegalArgumentException().isThrownBy(() -> new AnalyticsInsight(1, "ANOMALY",
                "Insight", "Evidence", null, d("1.1"), END, null, HASH, null, 14L, null, null, null, run));
    }

    @Test
    void riskRequiresEffectiveMatrixAndConsecutiveResidualForSameSubject() {
        var register = new RiskRegister("REG", "Register", null, START, 1L, 2L);
        var matrix = new RiskMatrix("MX", "Matrix", null, START, 1L, 2L);
        var matrixVersion = new RiskMatrixVersion(1, "MATRIX", "v1", HASH, START,
                END, START, 11L, 2L, 3L, 41L, matrix);
        var cell = new RiskMatrixCell(1, 2, "FIXTURE_RATING", 1, "Criteria", matrixVersion);
        var baseline = new RiskAssessment("AST", 1, "BASELINE", "PIPELINE_SEGMENT", OBSERVED,
                "Baseline", 51L, 61L, 2L, register, cell, null);
        var residual = new RiskAssessment("AST", 2, "RESIDUAL", "PIPELINE_SEGMENT", CAPTURE,
                "Residual", 51L, 61L, 2L, register, cell, baseline);
        assertThat(residual.getPreviousRiskAssessment()).isSameAs(baseline);
        assertThatIllegalArgumentException().isThrownBy(() -> new RiskAssessment("AST", 2, "RESIDUAL",
                "PIPELINE_SEGMENT", CAPTURE, "Wrong subject", 52L, 61L, 2L, register, cell, baseline));
        assertThatIllegalArgumentException().isThrownBy(() -> new RiskAssessment("AST", 2, "RESIDUAL",
                "PIPELINE_SEGMENT", END, "Expired matrix", 51L, 61L, 2L, register, cell, baseline));
        assertThatIllegalArgumentException().isThrownBy(() -> new RiskDecision(1, "ACCEPT",
                "Missing workflow", END, 3L, null, residual));
        assertThat(new RiskDecision(1, "ACCEPT", "Fixture", END, 3L, 42L, residual).getRiskAssessment())
                .isSameAs(residual);
    }

    @Test
    void simulationChecksBoundaryBasisAndRevisionMembership() {
        var steady = scenarioVersion("STEADY");
        var transientVersion = scenarioVersion("TRANSIENT");
        var pressureUnit = new MeasurementReference.Unit(12L, 3L, "PRESSURE", "PA");
        var massFlowUnit = new MeasurementReference.Unit(13L, 4L, "MASS_FLOW", "KG_PER_S");
        var boundary = new SimulationBoundaryCondition(1, "PRESSURE", d("500000"), null, "ABSOLUTE",
                null, null, null, 11L, 12L, steady, pressureUnit);
        assertThatIllegalArgumentException().isThrownBy(() -> new SimulationBoundaryCondition(1, "PRESSURE",
                d("500000"), null, "ABSOLUTE", null, null, null, 11L, 13L, steady, massFlowUnit));
        assertThat(boundary.getPressureBasis()).isEqualTo("ABSOLUTE");
        assertThat(new SimulationBoundaryCondition(1, "MASS_FLOW", d("-10"), OBSERVED, null,
                null, null, null, 11L, 13L, transientVersion, massFlowUnit).getEffectiveAt()).isEqualTo(OBSERVED);
        assertThatIllegalArgumentException().isThrownBy(() -> new SimulationBoundaryCondition(1, "PRESSURE",
                d("1"), null, "GAUGE", null, null, null, 11L, 12L, steady));
        assertThatIllegalArgumentException().isThrownBy(() -> new SimulationBoundaryCondition(1, "MASS_FLOW",
                d("1"), null, null, null, null, null, 11L, 12L, transientVersion));
        assertThatIllegalArgumentException().isThrownBy(() -> new SimulationBoundaryCondition(1, "VOLUMETRIC_FLOW",
                d("1"), null, null, "STANDARD", null, d("101325"), 11L, 12L, steady));
        var snapshot = new SimulationInputSnapshot("SNAP", HASH, CAPTURE, 13L, 2L, steady);
        assertThatIllegalArgumentException().isThrownBy(() ->
                new SimulationInputReference(1, "TOPOLOGY_REVISION", "r1", HASH, 22L, 14L, snapshot));
        assertThat(new SimulationInputReference(1, "TOPOLOGY_REVISION", "r1", HASH, 21L, 14L, snapshot)
                .getSimulationInputSnapshot()).isSameAs(snapshot);
    }

    @Test
    void simulationDistinguishesRunResultAndValidationEvidence() {
        var snapshot = new SimulationInputSnapshot("SNAP", HASH, CAPTURE, 13L, 2L, scenarioVersion("STEADY"));
        var requested = new SimulationRun("RUN_1", "REQUESTED", CAPTURE, null, null, null, "trace",
                null, null, 2L, snapshot);
        assertThatIllegalArgumentException().isThrownBy(() ->
                new SimulationResult(HASH, "application/json", END, null, 25L, 2L, requested));
        assertThatIllegalArgumentException().isThrownBy(() -> new SimulationRun("RUN_2", "FAILED", CAPTURE,
                CAPTURE, END, null, "trace", "SYNTHETIC", "v1", 2L, snapshot));
        assertThatIllegalArgumentException().isThrownBy(() -> new SimulationRun("RUN_2", "SUCCEEDED", CAPTURE,
                CAPTURE, END, null, "trace", "SYNTHETIC", null, 2L, snapshot));
        var success = new SimulationRun("RUN_2", "SUCCEEDED", CAPTURE, CAPTURE, END, null, "trace",
                "SYNTHETIC", "v1", 2L, snapshot);
        var result = new SimulationResult(HASH, "application/json", END, "Fixture only", 25L, 2L, success);
        assertThatIllegalArgumentException().isThrownBy(() -> new SimulationValidationFinding(1,
                "METHOD", "v1", "INCONCLUSIVE", "Fixture", CAPTURE, HASH, 26L, 3L, result));
        assertThat(new SimulationValidationFinding(1, "METHOD", "v1", "INCONCLUSIVE",
                "Fixture", END, HASH, 26L, 3L, result).getSimulationResult()).isSameAs(result);
    }

    private static SimulationScenarioVersion scenarioVersion(String regime) {
        var model = new SimulationModel("MODEL", "Model", null, START, 1L, 2L);
        var modelVersion = new SimulationModelVersion(1, HASH, START, 21L, 22L, 2L, model);
        var scenario = new SimulationScenario("SCENARIO", "Scenario", null, START, 1L, 2L);
        return new SimulationScenarioVersion(1, regime, "Fixture", START, scenario, modelVersion);
    }

    private static BigDecimal d(String value) {
        return new BigDecimal(value);
    }
}
