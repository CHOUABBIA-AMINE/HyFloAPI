/**
 *
 * @Project     : HyFloAPI
 * @Product     : Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : SafetyModelTest
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Class
 * @Layer       : Test
 * @Module      : Modules / Safety
 * @Package     : dz.sh.hyflo
 *
 * @Description : Verifies the registered Safety persistence contract with synthetic evidence.
 */

package dz.sh.hyflo;

import dz.sh.hyflo.modules.foundation.reference.contract.MeasurementReference;
import dz.sh.hyflo.modules.safety.alarm.domain.model.Alarm;
import dz.sh.hyflo.modules.safety.alarm.domain.model.AlarmClassification;
import dz.sh.hyflo.modules.safety.alarm.domain.model.AlarmLifecycleEvent;
import dz.sh.hyflo.modules.safety.alarm.domain.model.AlarmRestriction;
import dz.sh.hyflo.modules.safety.hse.domain.model.HseCase;
import dz.sh.hyflo.modules.safety.hse.domain.model.HseClassification;
import dz.sh.hyflo.modules.safety.hse.domain.model.HseCorrectivePreventiveAction;
import dz.sh.hyflo.modules.safety.hse.domain.model.PermitToWork;
import dz.sh.hyflo.modules.safety.incident.domain.model.Incident;
import dz.sh.hyflo.modules.safety.incident.domain.model.IncidentClassification;
import dz.sh.hyflo.modules.safety.incident.domain.model.IncidentClosure;
import dz.sh.hyflo.modules.safety.incident.domain.model.IncidentImpact;
import dz.sh.hyflo.modules.safety.incident.domain.model.IncidentInvestigation;
import dz.sh.hyflo.modules.safety.integrity.domain.model.DefectMeasurement;
import dz.sh.hyflo.modules.safety.integrity.domain.model.InspectionCampaign;
import dz.sh.hyflo.modules.safety.integrity.domain.model.InspectionFinding;
import dz.sh.hyflo.modules.safety.integrity.domain.model.InspectionRun;
import dz.sh.hyflo.modules.safety.integrity.domain.model.IntegrityAssessment;
import dz.sh.hyflo.modules.safety.integrity.domain.model.IntegrityClassification;
import dz.sh.hyflo.modules.safety.integrity.domain.model.IntegrityProgram;
import dz.sh.hyflo.modules.safety.integrity.domain.model.PipelineDefect;
import dz.sh.hyflo.modules.safety.leakdetection.domain.model.LeakCandidate;
import dz.sh.hyflo.modules.safety.leakdetection.domain.model.LeakCaseDecision;
import dz.sh.hyflo.modules.safety.leakdetection.domain.model.LeakClassification;
import dz.sh.hyflo.modules.safety.leakdetection.domain.model.LeakDetectionCase;
import dz.sh.hyflo.modules.safety.leakdetection.domain.model.LeakEvidenceLink;
import dz.sh.hyflo.modules.safety.leakdetection.domain.model.LeakLocalizationEstimate;
import java.math.BigDecimal;
import java.time.Instant;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

class SafetyModelTest {
    private static final Instant START = Instant.parse("2026-11-29T08:00:00Z");
    private static final Instant REVIEW = START.plusSeconds(1800);
    private static final Instant END = START.plusSeconds(3600);

    @Test
    void alarmRequiresExclusiveSourceAndAttributedLifecycle() {
        var type = alarmClassification("TYPE");
        var severity = alarmClassification("SEVERITY");
        var status = alarmClassification("STATUS");
        var alarm = new Alarm("ALM_1", "Alarm", null, "MONITORING", "Source-A", REVIEW,
                START, "trace", 1L, 2L, null, 3L, "PIPELINE_SEGMENT", 4L, type, severity);
        assertThat(alarm.getSourceEventKey()).isEqualTo("Source-A");
        assertThat(alarm.getMonitoringAlertCandidateId()).isEqualTo(2L);
        assertThatIllegalArgumentException().isThrownBy(() -> new Alarm("ALM_2", "Alarm", null, "MONITORING",
                "Source-A", REVIEW, START, "trace", 1L, 2L, 5L, null, null, null, type, severity));
        assertThatIllegalArgumentException().isThrownBy(() -> new Alarm("ALM_2", "Alarm", null, "MONITORING",
                "Source-A", REVIEW, START, "trace", 1L, 2L, null, null, "PIPELINE", 4L, type, severity));
        assertThatIllegalArgumentException().isThrownBy(() -> new Alarm("ALM_2", "Alarm", null, "MONITORING",
                "Source-A", REVIEW, START, "trace", 1L, 2L, null, null, null, null, status, severity));
        assertThatIllegalArgumentException().isThrownBy(() ->
                new AlarmLifecycleEvent(1, "ACKNOWLEDGED", REVIEW, null, null, status, alarm));
        assertThatIllegalArgumentException().isThrownBy(() ->
                new AlarmRestriction("SHELVING", "Reason", REVIEW, END, END, 2L, 3L, alarm));
        var acknowledgment = new AlarmLifecycleEvent(1, "ACKNOWLEDGED", END, null, 2L, status, alarm);
        assertThat(acknowledgment.getActorId()).isEqualTo(2L);
    }

    @Test
    void incidentChecksSourceChronologyAndClosureInvestigation() {
        var incident = incident("INC_1");
        var other = incident("INC_2");
        var investigation = new IncidentInvestigation(1, "Findings", null, REVIEW, 2L, null, incident);
        var closure = new IncidentClosure(null, REVIEW, END, "Closed", 2L, 3L, incident, investigation);
        assertThat(closure.getIncidentInvestigation()).isSameAs(investigation);
        assertThatIllegalArgumentException().isThrownBy(() ->
                new IncidentClosure(null, REVIEW, END, "Closed", 2L, 3L, other, investigation));
        assertThatIllegalArgumentException().isThrownBy(() ->
                new IncidentClosure(null, START, END, "Closed", 2L, 3L, incident, investigation));
        assertThatIllegalArgumentException().isThrownBy(() -> new IncidentImpact("PIPELINE", d("2"), 1L,
                null, REVIEW, 3L, 4L, null, null, 2L, incident, incidentClassification("IMPACT_LEVEL")));
        assertThatIllegalArgumentException().isThrownBy(() -> new Incident("INC_3", "Incident", null, "ALARM",
                "event", START, null, REVIEW, null, "trace", 1L, null, 2L, null, null, null, null, null,
                incidentClassification("TYPE"), incidentClassification("SEVERITY"), incidentClassification("STATUS")));
    }

    @Test
    void integrityKeepsMeasurementsAndAssessmentsBoundToTheInspection() {
        var program = new IntegrityProgram("PROG", "Program", null, START, END, 1L,
                integrityClassification("PROGRAM_TYPE"));
        var campaign = new InspectionCampaign("CMP", "Campaign", START, END, 1L, program);
        var run = new InspectionRun("RUN", START, REVIEW, "VISUAL", null, 2L, 3L, 4L, null, campaign);
        var finding = new InspectionFinding(1, START, d("1"), "Finding", 2L, null, run,
                integrityClassification("FINDING_TYPE"));
        var defect = new PipelineDefect("DEF", REVIEW, null, finding, integrityClassification("DEFECT_TYPE"));
        var reference = new MeasurementReference(new MeasurementReference.Metric(6L, 4L, "LENGTH"),
                new MeasurementReference.Unit(5L, 4L, "LENGTH", "MM"));
        var measurement = new DefectMeasurement(1, REVIEW, d("2.5"), "METHOD", 5L, 6L, 2L, null, defect, reference);
        assertThatIllegalArgumentException().isThrownBy(() ->
                new DefectMeasurement(1, REVIEW, d("2.5"), "METHOD", 7L, 6L, 2L, null, defect, reference));
        assertThat(measurement.getPipelineDefect()).isSameAs(defect);
        assertThatIllegalArgumentException().isThrownBy(() ->
                new InspectionCampaign("CMP_2", "Campaign", START, END.plusSeconds(1), 1L, program));
        assertThatIllegalArgumentException().isThrownBy(() ->
                new DefectMeasurement(1, REVIEW, d("2.5"), "METHOD", null, 6L, 2L, null, defect));
        assertThatIllegalArgumentException().isThrownBy(() -> new IntegrityAssessment("ASM", "METHOD", "v1",
                "Summary", REVIEW, null, 2L, null, null, 7L, 3L, 8L, program, defect,
                integrityClassification("ASSESSMENT_TYPE"), integrityClassification("ASSESSMENT_OUTCOME")));
        assertThatIllegalArgumentException().isThrownBy(() -> new IntegrityAssessment("ASM", "METHOD", "v1",
                "Summary", REVIEW, REVIEW, 2L, 9L, null, 7L, 3L, 4L, program, defect,
                integrityClassification("ASSESSMENT_TYPE"), integrityClassification("ASSESSMENT_OUTCOME")));
    }

    @Test
    void leakEvidenceRolesAndLocalizationRemainExplicit() {
        var method = new LeakClassification("METHOD", "SYNTHETIC", null, null, "Synthetic", null, null, true);
        var status = new LeakClassification("CASE_STATUS", "REVIEWED", null, null, "Reviewed", null, null, true);
        var candidate = new LeakCandidate("CAND", REVIEW, START, "trace", null, "v1", 3L, 4L, 2L, method);
        var estimate = new LeakLocalizationEstimate(1, REVIEW, d("9"), d("10"), d("11"), d("0.5"), null, 2L, candidate);
        assertThat(estimate.getEstimatedChainageM()).isEqualByComparingTo(d("10"));
        var detectionCase = new LeakDetectionCase("CASE", REVIEW, "Case", 2L, 1L, candidate);
        assertThatIllegalArgumentException().isThrownBy(() ->
                new LeakEvidenceLink(1, REVIEW, "QUALIFYING", "DOCUMENT_VERSION", 7L, 2L, candidate));
        assertThatIllegalArgumentException().isThrownBy(() ->
                new LeakLocalizationEstimate(1, REVIEW, d("9"), d("12"), d("11"), null, null, 2L, candidate));
        assertThatIllegalArgumentException().isThrownBy(() ->
                new LeakCaseDecision(1, END, "Escalate", "ESCALATE", 2L, 3L, 4L, 5L, null, detectionCase, status));
        assertThatIllegalArgumentException().isThrownBy(() ->
                new LeakCaseDecision(1, END, "Close", "CLOSE", 2L, null, null, null, null, detectionCase, status));
    }

    @Test
    void hseVerificationAndPermitApprovalRequireIndependentActors() {
        var hseCase = new HseCase("HSE", "Case", null, START, REVIEW, "trace", 1L, 2L, null, null,
                null, null, hseClassification("CASE_TYPE"), hseClassification("SEVERITY"));
        var action = new HseCorrectivePreventiveAction(1, "CORRECTIVE", "Action", REVIEW, END, REVIEW, END,
                "Verified", 1L, 1L, 3L, 4L, hseCase);
        assertThat(action.getVerifiedByActorId()).isEqualTo(3L);
        assertThatIllegalArgumentException().isThrownBy(() -> new HseCorrectivePreventiveAction(1, "CORRECTIVE",
                "Action", REVIEW, END, REVIEW, END, "Verified", 1L, 1L, 1L, 4L, hseCase));
        var type = hseClassification("PERMIT_TYPE");
        var status = hseClassification("PERMIT_STATUS");
        var permit = new PermitToWork("PERMIT", "Permit", "Work", "FACILITY", START,
                REVIEW, END, REVIEW, 5L, 1L, 2L, 3L, null, type, status, hseCase);
        assertThat(permit.getApprovedByActorId()).isEqualTo(2L);
        assertThatIllegalArgumentException().isThrownBy(() -> new PermitToWork("PERMIT", "Permit", "Work",
                "FACILITY", START, REVIEW, REVIEW, null, 5L, 1L, null, null, null, type, status, hseCase));
        assertThatIllegalArgumentException().isThrownBy(() -> new PermitToWork("PERMIT", "Permit", "Work",
                "FACILITY", START, REVIEW, END, REVIEW, 5L, 1L, 1L, 3L, null, type, status, hseCase));
    }

    private static Incident incident(String number) {
        return new Incident(number, "Incident", null, "MANUAL", null, START, null, REVIEW, null, "trace", 1L,
                null, 2L, null, null, null, null, null, incidentClassification("TYPE"),
                incidentClassification("SEVERITY"), incidentClassification("STATUS"));
    }

    private static AlarmClassification alarmClassification(String scope) {
        return new AlarmClassification(scope, "SYNTHETIC", null, null, "Synthetic", null, null, true);
    }

    private static IncidentClassification incidentClassification(String scope) {
        return new IncidentClassification(scope, "SYNTHETIC", null, null, "Synthetic", null, null, true);
    }

    private static IntegrityClassification integrityClassification(String scope) {
        return new IntegrityClassification(scope, "SYNTHETIC", null, null, "Synthetic", null, null, true);
    }

    private static HseClassification hseClassification(String scope) {
        return new HseClassification(scope, "SYNTHETIC", null, null, "Synthetic", null, null, true);
    }

    private static BigDecimal d(String value) {
        return new BigDecimal(value);
    }
}
