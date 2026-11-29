package dz.sh.hyflo;

import dz.sh.hyflo.modules.operation.telemetry.domain.model.ReadingSourceNature;
import dz.sh.hyflo.modules.operation.telemetry.domain.model.DataSource;
import dz.sh.hyflo.modules.operation.telemetry.domain.model.ReadingSlot;
import dz.sh.hyflo.modules.operation.telemetry.domain.model.QualityFlag;
import dz.sh.hyflo.modules.operation.telemetry.domain.model.ValidationStatus;
import dz.sh.hyflo.modules.foundation.reference.contract.MeasurementReference;

import dz.sh.hyflo.modules.operation.telemetry.domain.model.TelemetryPoint;
import dz.sh.hyflo.modules.operation.telemetry.domain.model.TelemetryPointBinding;
import dz.sh.hyflo.modules.operation.telemetry.domain.model.TelemetryIngestionBatch;
import dz.sh.hyflo.modules.operation.telemetry.domain.model.TelemetryReading;
import dz.sh.hyflo.modules.operation.telemetry.domain.model.TelemetryQualityAssessment;
import dz.sh.hyflo.modules.operation.telemetry.domain.model.TrustedTelemetryReading;
import dz.sh.hyflo.modules.operation.monitoring.domain.model.MonitoringSeverity;
import dz.sh.hyflo.modules.operation.monitoring.domain.model.MonitoringOutcome;
import dz.sh.hyflo.modules.operation.monitoring.domain.model.MonitoringRule;
import dz.sh.hyflo.modules.operation.monitoring.domain.model.MonitoringThreshold;
import dz.sh.hyflo.modules.operation.monitoring.domain.model.MonitoringEvaluation;
import dz.sh.hyflo.modules.operation.monitoring.domain.model.PlanActualDeviation;
import dz.sh.hyflo.modules.operation.monitoring.domain.model.OperationalState;
import dz.sh.hyflo.modules.operation.monitoring.domain.model.MonitoringAlertCandidate;
import dz.sh.hyflo.modules.operation.planning.domain.model.PlanStatus;
import dz.sh.hyflo.modules.operation.planning.domain.model.PlanningPeriod;
import dz.sh.hyflo.modules.operation.planning.domain.model.OperationalPlan;
import dz.sh.hyflo.modules.operation.planning.domain.model.PlanRevision;
import dz.sh.hyflo.modules.operation.planning.domain.model.PlanTarget;
import dz.sh.hyflo.modules.operation.planning.domain.model.PlanConstraint;
import dz.sh.hyflo.modules.operation.planning.domain.model.Nomination;
import dz.sh.hyflo.modules.operation.planning.domain.model.ForecastSeries;
import dz.sh.hyflo.modules.operation.planning.domain.model.ForecastPoint;
import dz.sh.hyflo.modules.operation.custody.domain.model.CustodyStatus;
import dz.sh.hyflo.modules.operation.custody.domain.model.CustodyDirection;
import dz.sh.hyflo.modules.operation.custody.domain.model.CustodyTransferPoint;
import dz.sh.hyflo.modules.operation.custody.domain.model.CustodyAgreement;
import dz.sh.hyflo.modules.operation.custody.domain.model.CustodyAgreementParty;
import dz.sh.hyflo.modules.operation.custody.domain.model.CustodyMeteringSystem;
import dz.sh.hyflo.modules.operation.custody.domain.model.CustodyMeasurementPeriod;
import dz.sh.hyflo.modules.operation.custody.domain.model.CustodyMeasurementSnapshot;
import dz.sh.hyflo.modules.operation.custody.domain.model.CustodyQuantityCalculation;
import dz.sh.hyflo.modules.operation.custody.domain.model.CustodyTransferTicket;
import dz.sh.hyflo.modules.operation.custody.domain.model.CustodyTicketLine;
import dz.sh.hyflo.modules.operation.custody.domain.model.CustodyReconciliation;
import dz.sh.hyflo.modules.operation.custody.domain.model.CustodyDiscrepancy;
import dz.sh.hyflo.modules.operation.custody.domain.model.CustodyQualitySample;
import dz.sh.hyflo.modules.operation.documents.domain.model.DocumentType;
import dz.sh.hyflo.modules.operation.documents.domain.model.DocumentClassification;
import dz.sh.hyflo.modules.operation.documents.domain.model.DocumentStatus;
import dz.sh.hyflo.modules.operation.documents.domain.model.Document;
import dz.sh.hyflo.modules.operation.documents.domain.model.DocumentVersion;
import dz.sh.hyflo.modules.operation.documents.domain.model.DocumentTargetLink;
import dz.sh.hyflo.modules.operation.reporting.domain.model.ReportStatus;
import dz.sh.hyflo.modules.operation.reporting.domain.model.ReportDefinition;
import dz.sh.hyflo.modules.operation.reporting.domain.model.ReportDefinitionRevision;
import dz.sh.hyflo.modules.operation.reporting.domain.model.ReportParameterDefinition;
import dz.sh.hyflo.modules.operation.reporting.domain.model.ReportRequest;
import dz.sh.hyflo.modules.operation.reporting.domain.model.ReportParameterValue;
import dz.sh.hyflo.modules.operation.reporting.domain.model.ReportRun;
import dz.sh.hyflo.modules.operation.reporting.domain.model.ReportInputSnapshot;
import dz.sh.hyflo.modules.operation.reporting.domain.model.ReportOutputArtifact;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

class OperationModelTest {
    private static final LocalDate DAY = LocalDate.of(2026, 11, 29);
    private static final Instant NOW = Instant.parse("2026-11-29T08:00:00Z");
    private static final Instant END = NOW.plusSeconds(3600);
    private static BigDecimal d(String value) { return new BigDecimal(value); }

    @Test
    void enforcesRegisteredOperationInvariants() {
        var readingSourceNature = new ReadingSourceNature("SYNTHETIC_READINGSOURCENATURE", null, null, "Synthetic ReadingSourceNature", null, null, null, true);
        var dataSource = new DataSource("SYNTHETIC_DATASOURCE", null, null, "Synthetic DataSource", null, null, null, true, 1L, null, readingSourceNature);
        var readingSlot = new ReadingSlot("SYNTHETIC_READINGSLOT", null, null, "Synthetic ReadingSlot", LocalTime.MIDNIGHT, LocalTime.NOON, 1, true);
        var qualityFlag = new QualityFlag("SYNTHETIC_QUALITYFLAG", null, null, "Synthetic QualityFlag", null, null, null, true, "SYNTHETIC_QUALITYFLAG");
        var validationStatus = new ValidationStatus("SYNTHETIC_VALIDATIONSTATUS", null, null, "Synthetic ValidationStatus", null, null, null, true);
        Long operationTypeId = 1L;
        var measurementReference = new MeasurementReference(
                new MeasurementReference.Metric(1L, 1L, "PRESSURE"),
                new MeasurementReference.Unit(1L, 1L, "PRESSURE", "BAR"));
        var telemetryPoint = new TelemetryPoint("SYNTHETIC_TELEMETRYPOINT", null, null, "Synthetic TelemetryPoint", "NUMERIC", 60, true, 1L, measurementReference);
        var telemetryPointBinding = new TelemetryPointBinding("PIPELINE", NOW, END, 1L, null, telemetryPoint, dataSource);
        var telemetryIngestionBatch = new TelemetryIngestionBatch("batch-1", NOW, NOW.plusSeconds(300), 1, 1, 0, 0, 0, null, dataSource);
        var telemetryReading = new TelemetryReading(DAY, NOW.plusSeconds(60), NOW.plusSeconds(90), NOW.plusSeconds(120), NOW, END, null, "reading-1", d("12"), null, null, "ABSOLUTE", null, null, null, null, null, null, 1L, null, 1L, 1L, telemetryPointBinding, telemetryIngestionBatch, readingSlot, qualityFlag, operationTypeId, null, measurementReference);
        var telemetryQualityAssessment = new TelemetryQualityAssessment(NOW.plusSeconds(130), NOW.plusSeconds(150), null, 1L, null, 1L, telemetryReading, validationStatus, qualityFlag);
        var trustedTelemetryReading = new TrustedTelemetryReading(NOW.plusSeconds(180), d("12"), null, null, "ABSOLUTE", null, null, null, 1L, telemetryReading, telemetryQualityAssessment);
        var monitoringSeverity = new MonitoringSeverity("SYNTHETIC_MONITORINGSEVERITY", null, null, "Synthetic MonitoringSeverity", null, null, null, true);
        var monitoringOutcome = new MonitoringOutcome("SYNTHETIC_MONITORINGOUTCOME", null, null, "Synthetic MonitoringOutcome", null, null, null, true);
        var monitoringRule = new MonitoringRule("SYNTHETIC_MONITORINGRULE", null, null, "Synthetic MonitoringRule", "SYNTHETIC_MONITORINGRULE", "SYNTHETIC_MONITORINGRULE", true, 1L, 1L, null);
        var monitoringThreshold = new MonitoringThreshold(1, d("5"), d("15"), d("1"), "ABSOLUTE", null, null, null, NOW, END, 1L, monitoringRule, monitoringSeverity);
        var monitoringEvaluation = new MonitoringEvaluation(NOW.plusSeconds(200), NOW.plusSeconds(60), d("12"), "ABSOLUTE", null, null, null, "evaluation-1", 1L, 1L, 1L, monitoringThreshold, monitoringOutcome);
        var planActualDeviation = new PlanActualDeviation(NOW.plusSeconds(210), d("12"), d("10"), d("2"), d("20"), null, "PLAN", 1L, 1L, 1L, monitoringEvaluation, monitoringSeverity);
        var operationalState = new OperationalState(NOW.plusSeconds(220), "SYNTHETIC_OPERATIONALSTATE", 1L, null, monitoringEvaluation, monitoringOutcome);
        var monitoringAlertCandidate = new MonitoringAlertCandidate("SYNTHETIC_MONITORINGALERTCANDIDATE", NOW.plusSeconds(230), END, "Synthetic summary", monitoringEvaluation, planActualDeviation, monitoringSeverity);
        var planStatus = new PlanStatus("SYNTHETIC_PLANSTATUS", null, null, "Synthetic PlanStatus", null, null, null, true);
        var planningPeriod = new PlanningPeriod("SYNTHETIC_PLANNINGPERIOD", null, null, "Synthetic PlanningPeriod", NOW, END, "Africa/Algiers", 1L);
        var operationalPlan = new OperationalPlan("SYNTHETIC_OPERATIONALPLAN", null, null, "Synthetic OperationalPlan", "SYNTHETIC_OPERATIONALPLAN", NOW, null, 1L, 1L, 1L, planningPeriod);
        var planRevision = new PlanRevision(1, null, null, null, NOW, NOW.plusSeconds(1), NOW.plusSeconds(2), 1L, 1L, 2L, 1L, operationalPlan, planStatus, null);
        var planTarget = new PlanTarget("SYNTHETIC_PLANTARGET", "SYNTHETIC_PLANTARGET", d("10"), d("1"), d("1"), NOW, END, "ABSOLUTE", null, null, null, 1L, null, 1L, planRevision);
        var planConstraint = new PlanConstraint("SYNTHETIC_PLANCONSTRAINT", "SYNTHETIC_PLANCONSTRAINT", "Synthetic description", d("5"), d("15"), true, NOW, END, 1L, 1L, planRevision);
        var nomination = new Nomination("SYNTHETIC_NOMINATION", NOW, END, d("100"), d("10"), null, "NODE", "NODE", d("288.15"), d("1.01325"), 1L, 1L, 2L, 1L, 2L, 1L, null, planRevision);
        var forecastSeries = new ForecastSeries("SYNTHETIC_FORECASTSERIES", "PIPELINE", NOW.minusSeconds(120), "SYNTHETIC_FORECASTSERIES", 1L, null, null, null, null, planningPeriod);
        var forecastPoint = new ForecastPoint(NOW.minusSeconds(60), NOW, END, d("10"), d("11"), "Synthetic adjustment", d("0.8"), d("12"), d("0.9"), 1L, 1L, 1L, forecastSeries);
        var custodyStatus = new CustodyStatus("AGREEMENT", "SYNTHETIC_CUSTODYSTATUS", null, null, "Synthetic CustodyStatus", null, null, null, true);
        var periodStatus = new CustodyStatus("PERIOD", "SYNTHETIC_CUSTODYSTATUS", null, null, "Synthetic CustodyStatus", null, null, null, true);
        var ticketStatus = new CustodyStatus("TICKET", "SYNTHETIC_CUSTODYSTATUS", null, null, "Synthetic CustodyStatus", null, null, null, true);
        var reconciliationStatus = new CustodyStatus("RECONCILIATION", "SYNTHETIC_CUSTODYSTATUS", null, null, "Synthetic CustodyStatus", null, null, null, true);
        var discrepancyStatus = new CustodyStatus("DISCREPANCY", "SYNTHETIC_CUSTODYSTATUS", null, null, "Synthetic CustodyStatus", null, null, null, true);
        var custodyDirection = new CustodyDirection("SYNTHETIC_CUSTODYDIRECTION", null, null, "Synthetic CustodyDirection", null, null, null, true);
        var custodyTransferPoint = new CustodyTransferPoint("SYNTHETIC_CUSTODYTRANSFERPOINT", null, null, "Synthetic CustodyTransferPoint", "SYNTHETIC_CUSTODYTRANSFERPOINT", NOW, END, 1L, 1L, 1L, custodyDirection);
        var custodyAgreement = new CustodyAgreement("Synthetic agreementNumber", "Synthetic title", null, NOW, END, null, 1L, custodyTransferPoint, custodyStatus);
        var custodyAgreementParty = new CustodyAgreementParty(NOW, END, 1L, 1L, custodyAgreement);
        var custodyMeteringSystem = new CustodyMeteringSystem("SYNTHETIC_CUSTODYMETERINGSYSTEM", "Synthetic name", NOW, END, 1L, null, custodyTransferPoint);
        var custodyMeasurementPeriod = new CustodyMeasurementPeriod("SYNTHETIC_CUSTODYMEASUREMENTPERIOD", NOW, END, END, END.plusSeconds(1), 1L, 2L, 1L, custodyAgreement, periodStatus);
        var custodyMeasurementSnapshot = new CustodyMeasurementSnapshot("SYNTHETIC_CUSTODYMEASUREMENTSNAPSHOT", NOW.plusSeconds(60), d("100"), d("98"), d("288.15"), d("1.01325"), true, "Synthetic qualityCodeSnapshot", 1L, 1L, 1L, custodyMeasurementPeriod, custodyMeteringSystem);
        var custodyQuantityCalculation = new CustodyQuantityCalculation("Synthetic calculationNumber", "SYNTHETIC_CUSTODYQUANTITYCALCULATION", END.plusSeconds(2), d("100"), d("98"), d("0.98"), d("288.15"), d("1.01325"), null, 1L, 1L, 1L, custodyMeasurementPeriod);
        var custodyTransferTicket = new CustodyTransferTicket("Synthetic ticketNumber", END.plusSeconds(3), END.plusSeconds(4), 1L, 2L, 1L, custodyMeasurementPeriod, custodyQuantityCalculation, ticketStatus);
        var custodyTicketLine = new CustodyTicketLine(1, d("98"), null, null, null, 1L, 1L, custodyTransferTicket);
        var custodyReconciliation = new CustodyReconciliation("Synthetic reconciliationNumber", d("98"), d("100"), d("-2"), d("-2"), END.plusSeconds(5), END.plusSeconds(6), 1L, 1L, 2L, 1L, custodyMeasurementPeriod, reconciliationStatus);
        var custodyDiscrepancy = new CustodyDiscrepancy("Synthetic discrepancyNumber", d("-2"), "Synthetic description", null, "Synthetic resolution", END.plusSeconds(7), END.plusSeconds(8), 1L, null, 1L, custodyReconciliation, discrepancyStatus);
        var custodyQualitySample = new CustodyQualitySample("SYNTHETIC_CUSTODYQUALITYSAMPLE", NOW.plusSeconds(60), "SYNTHETIC_CUSTODYQUALITYSAMPLE", d("10"), 1L, null, 1L, custodyMeasurementPeriod);
        var documentType = new DocumentType("SYNTHETIC_DOCUMENTTYPE", null, null, "Synthetic DocumentType", null, null, null, true);
        var documentClassification = new DocumentClassification("SYNTHETIC_DOCUMENTCLASSIFICATION", null, null, "Synthetic DocumentClassification", null, null, null, true);
        var documentStatus = new DocumentStatus("DOCUMENT", "SYNTHETIC_DOCUMENTSTATUS", null, null, "Synthetic DocumentStatus", null, null, null, true);
        var versionStatus = new DocumentStatus("VERSION", "SYNTHETIC_DOCUMENTSTATUS", null, null, "Synthetic DocumentStatus", null, null, null, true);
        var document = new Document("SYNTHETIC_DOCUMENT", null, null, "Synthetic Document", "Synthetic ownerModule", "SYNTHETIC_DOCUMENT", NOW, null, 1L, 1L, 1L, documentType, documentClassification, documentStatus);
        var documentVersion = new DocumentVersion(1, null, null, "Synthetic DocumentVersion", null, null, NOW, END, NOW.plusSeconds(1), NOW.plusSeconds(2), "a".repeat(64), 1L, null, 1L, 1L, 1L, document, versionStatus);
        var documentTargetLink = new DocumentTargetLink("Synthetic targetModule", "SYNTHETIC_DOCUMENTTARGETLINK", "SYNTHETIC_DOCUMENTTARGETLINK", true, NOW.plusSeconds(3), END, 1L, 1L, document, documentVersion);
        var reportStatus = new ReportStatus("REQUEST", "SYNTHETIC_REPORTSTATUS", null, null, "Synthetic ReportStatus", null, null, null, true);
        var runStatus = new ReportStatus("RUN", "SYNTHETIC_REPORTSTATUS", null, null, "Synthetic ReportStatus", null, null, null, true);
        var reportDefinition = new ReportDefinition("SYNTHETIC_REPORTDEFINITION", null, null, "Synthetic ReportDefinition", null, "Synthetic ownerModule", true, 1L);
        var reportDefinitionRevision = new ReportDefinitionRevision(1, "a".repeat(64), NOW, NOW.plusSeconds(1), null, true, true, 1L, 1L, reportDefinition);
        var reportParameterDefinition = new ReportParameterDefinition("SYNTHETIC_REPORTPARAMETERDEFINITION", null, null, "Synthetic ReportParameterDefinition", "NUMERIC", true, 1, reportDefinitionRevision);
        var reportRequest = new ReportRequest("Synthetic purpose", "request-1", NOW.plusSeconds(2), 1L, 1L, null, reportDefinitionRevision, reportStatus);
        var reportParameterValue = new ReportParameterValue(null, d("10"), null, null, null, reportRequest, reportParameterDefinition);
        var reportRun = new ReportRun(1, NOW.plusSeconds(3), NOW.plusSeconds(4), NOW.plusSeconds(10), null, null, 1L, reportRequest, runStatus);
        var reportInputSnapshot = new ReportInputSnapshot("Synthetic sourceModule", "SYNTHETIC_REPORTINPUTSNAPSHOT", null, "a".repeat(64), NOW.plusSeconds(5), 1L, null, reportRun);
        String exportName = " " + "Export".repeat(26) + ".x ";
        var reportOutputArtifact = new ReportOutputArtifact("SYNTHETIC_REPORTOUTPUTARTIFACT", exportName,
                "a".repeat(64), NOW.plusSeconds(8), END, 1L, 1L, reportRun);
        assertThat(exportName).hasSize(160);
        assertThat(reportOutputArtifact.getExportFileName()).isEqualTo(exportName);
        assertThat(reportOutputArtifact.getFileName()).isEqualTo(exportName);
        for (String invalid : java.util.List.of(" ", exportName + "x")) {
            assertThatIllegalArgumentException().isThrownBy(() -> new ReportOutputArtifact(
                    "SYNTHETIC_REPORTOUTPUTARTIFACT", invalid, "a".repeat(64), NOW.plusSeconds(8),
                    END, 1L, 1L, reportRun));
        }
        var otherSource = new DataSource("OTHER_SOURCE", null, null, "Synthetic DataSource", null, null, null, true, 1L, null, readingSourceNature);
        var otherBatch = new TelemetryIngestionBatch("batch-1", NOW, NOW.plusSeconds(300), 1, 1, 0, 0, 0, null, otherSource);
        assertThat(telemetryPoint.getMeasurementMetricId()).isEqualTo(1L);
        assertThat(telemetryReading.getOperationTypeId()).isEqualTo(1L);
        assertThatIllegalArgumentException().isThrownBy(() -> new TelemetryReading(DAY, NOW.plusSeconds(60),
                NOW.plusSeconds(90), NOW.plusSeconds(120), NOW, END, null, "missing-basis",
                d("12"), null, null, null, null, null, null, null, null, null, 1L, null, 1L, 1L,
                telemetryPointBinding, telemetryIngestionBatch, readingSlot, qualityFlag, operationTypeId, null, measurementReference));
        assertThatIllegalArgumentException().isThrownBy(() -> new TelemetryPoint("BAD_UNIT", null, null, "Bad unit",
                "NUMERIC", 60, true, 2L, measurementReference));
        assertThat(new MonitoringRule("CANONICAL_MONITOR", null, null, "Canonical monitor", "PIPELINE", null,
                true, 1L, 1L, null, measurementReference.metric()).getMeasurementMetricId()).isEqualTo(1L);
        assertThatIllegalArgumentException().isThrownBy(() -> new MonitoringRule("DUAL_MONITOR", null, null,
                "Dual", "PIPELINE", "PRESSURE", true, 1L, 1L, null, measurementReference.metric()));
        assertThatIllegalArgumentException().isThrownBy(() -> new MonitoringRule("MISSING_METRIC", null, null,
                "Missing", "PIPELINE", null, true, 1L, 1L, null));
        var otherReading = new TelemetryReading(DAY, NOW.plusSeconds(60), NOW.plusSeconds(90), NOW.plusSeconds(120), NOW, END, null, "other-reading", d("12"), null, null, "ABSOLUTE", null, null, null, null, null, null, 1L, null, 1L, 1L, telemetryPointBinding, telemetryIngestionBatch, readingSlot, qualityFlag, operationTypeId, null, measurementReference);
        var otherAssessment = new TelemetryQualityAssessment(NOW.plusSeconds(130), NOW.plusSeconds(150), null, 1L, null, 1L, otherReading, validationStatus, qualityFlag);
        var otherDocument = new Document("OTHER_DOCUMENT", null, null, "Synthetic Document", "Synthetic ownerModule", "SYNTHETIC_DOCUMENT", NOW, null, 1L, 1L, 1L, documentType, documentClassification, documentStatus);
        var otherRevision = new ReportDefinitionRevision(2, "a".repeat(64), NOW, NOW.plusSeconds(1), null, true, true, 1L, 1L, reportDefinition);
        var otherParameter = new ReportParameterDefinition("SYNTHETIC_REPORTPARAMETERDEFINITION", null, null, "Synthetic ReportParameterDefinition", "NUMERIC", true, 1, otherRevision);
        assertThatIllegalArgumentException().isThrownBy(() -> new ReadingSlot("SYNTHETIC_READINGSLOT", null, null, "Synthetic ReadingSlot", LocalTime.MIDNIGHT, LocalTime.MIDNIGHT, 1, true));
        assertThatIllegalArgumentException().isThrownBy(() -> new TelemetryPoint("SYNTHETIC_TELEMETRYPOINT", null, null, "Synthetic TelemetryPoint", "NUMERIC", 60, true, null, measurementReference));
        assertThatIllegalArgumentException().isThrownBy(() -> new TelemetryPoint("SYNTHETIC_TELEMETRYPOINT", null, null, "Synthetic TelemetryPoint", "DATE", 60, true, 1L, measurementReference));
        assertThatIllegalArgumentException().isThrownBy(() -> new TelemetryPointBinding("PIPELINE", NOW, NOW, 1L, null, telemetryPoint, dataSource));
        assertThatIllegalArgumentException().isThrownBy(() -> new TelemetryIngestionBatch("batch-1", NOW, NOW.plusSeconds(300), 0, 1, 0, 0, 0, null, dataSource));
        assertThatIllegalArgumentException().isThrownBy(() -> new TelemetryReading(DAY, NOW.plusSeconds(60), NOW.plusSeconds(90), NOW.plusSeconds(120), NOW, END, null, "reading-1", null, null, null, "ABSOLUTE", null, null, null, null, null, null, 1L, null, 1L, 1L, telemetryPointBinding, telemetryIngestionBatch, readingSlot, qualityFlag, operationTypeId, null, measurementReference));
        assertThatIllegalArgumentException().isThrownBy(() -> new TelemetryReading(DAY, NOW.plusSeconds(60), NOW.plusSeconds(90), NOW.plusSeconds(120), NOW, END, null, "reading-1", d("12"), "extra", null, "ABSOLUTE", null, null, null, null, null, null, 1L, null, 1L, 1L, telemetryPointBinding, telemetryIngestionBatch, readingSlot, qualityFlag, operationTypeId, null, measurementReference));
        assertThatIllegalArgumentException().isThrownBy(() -> new TelemetryReading(DAY, NOW.plusSeconds(60), NOW.plusSeconds(90), NOW.plusSeconds(120), NOW, END, null, "reading-1", d("12"), null, null, "ABSOLUTE", null, null, null, null, null, null, null, null, 1L, 1L, telemetryPointBinding, telemetryIngestionBatch, readingSlot, qualityFlag, operationTypeId, null, measurementReference));
        assertThatIllegalArgumentException().isThrownBy(() -> new TelemetryReading(DAY, NOW.plusSeconds(60), NOW.plusSeconds(90), NOW.plusSeconds(120), NOW, END, null, "reading-1", d("12"), null, null, "ABSOLUTE", "STANDARD", null, null, null, null, null, 1L, null, 1L, 1L, telemetryPointBinding, telemetryIngestionBatch, readingSlot, qualityFlag, operationTypeId, null, measurementReference));
        assertThatIllegalArgumentException().isThrownBy(() -> new TelemetryReading(DAY, NOW.plusSeconds(60), NOW.plusSeconds(90), NOW, NOW, END, null, "reading-1", d("12"), null, null, "ABSOLUTE", null, null, null, null, null, null, 1L, null, 1L, 1L, telemetryPointBinding, telemetryIngestionBatch, readingSlot, qualityFlag, operationTypeId, null, measurementReference));
        assertThatIllegalArgumentException().isThrownBy(() -> new TelemetryReading(DAY, NOW.plusSeconds(60), NOW.plusSeconds(90), NOW.plusSeconds(120), NOW, END, null, "reading-1", d("12"), null, null, "ABSOLUTE", null, null, null, null, "ESTIMATE", END, 1L, null, 1L, 1L, telemetryPointBinding, telemetryIngestionBatch, readingSlot, qualityFlag, operationTypeId, null, measurementReference));
        assertThatIllegalArgumentException().isThrownBy(() -> new TelemetryReading(DAY, NOW.plusSeconds(60), NOW.plusSeconds(90), NOW.plusSeconds(120), NOW, null, null, "reading-1", d("12"), null, null, "ABSOLUTE", null, null, null, null, null, null, 1L, null, 1L, 1L, telemetryPointBinding, telemetryIngestionBatch, readingSlot, qualityFlag, operationTypeId, null, measurementReference));
        assertThatIllegalArgumentException().isThrownBy(() -> new TelemetryReading(DAY, NOW.plusSeconds(60), NOW.plusSeconds(90), NOW.plusSeconds(120), NOW, END, null, "reading-1", d("12"), null, null, "ABSOLUTE", null, null, null, null, null, null, 1L, null, 1L, 1L, telemetryPointBinding, otherBatch, readingSlot, qualityFlag, operationTypeId, null, measurementReference));
        assertThatIllegalArgumentException().isThrownBy(() -> new TrustedTelemetryReading(NOW.plusSeconds(180), d("13"), null, null, "ABSOLUTE", null, null, null, 1L, telemetryReading, telemetryQualityAssessment));
        assertThatIllegalArgumentException().isThrownBy(() -> new TrustedTelemetryReading(NOW.plusSeconds(180), d("12"), null, null, "ABSOLUTE", null, null, null, 2L, telemetryReading, telemetryQualityAssessment));
        assertThatIllegalArgumentException().isThrownBy(() -> new TrustedTelemetryReading(NOW, d("12"), null, null, "ABSOLUTE", null, null, null, 1L, telemetryReading, telemetryQualityAssessment));
        assertThatIllegalArgumentException().isThrownBy(() -> new TrustedTelemetryReading(NOW.plusSeconds(180), d("12"), null, null, "ABSOLUTE", null, null, null, 1L, telemetryReading, otherAssessment));
        assertThatIllegalArgumentException().isThrownBy(() -> new MonitoringThreshold(1, d("16"), d("15"), d("1"), "ABSOLUTE", null, null, null, NOW, END, 1L, monitoringRule, monitoringSeverity));
        assertThatIllegalArgumentException().isThrownBy(() -> new MonitoringThreshold(1, null, null, d("1"), "ABSOLUTE", null, null, null, NOW, END, 1L, monitoringRule, monitoringSeverity));
        assertThatIllegalArgumentException().isThrownBy(() -> new MonitoringEvaluation(NOW.plusSeconds(200), NOW.plusSeconds(60), d("12"), "ABSOLUTE", null, null, null, "evaluation-1", 2L, 1L, 1L, monitoringThreshold, monitoringOutcome));
        assertThatIllegalArgumentException().isThrownBy(() -> new MonitoringEvaluation(NOW.plusSeconds(200), NOW.plusSeconds(60), d("12"), "GAUGE", null, null, null, "evaluation-1", 1L, 1L, 1L, monitoringThreshold, monitoringOutcome));
        assertThatIllegalArgumentException().isThrownBy(() -> new PlanActualDeviation(NOW.plusSeconds(210), d("12"), d("10"), d("3"), d("20"), null, "PLAN", 1L, 1L, 1L, monitoringEvaluation, monitoringSeverity));
        assertThatIllegalArgumentException().isThrownBy(() -> new PlanActualDeviation(NOW.plusSeconds(210), d("12"), d("10"), d("2"), d("20"), null, "PLAN", 1L, null, 1L, monitoringEvaluation, monitoringSeverity));
        assertThatIllegalArgumentException().isThrownBy(() -> new MonitoringAlertCandidate("SYNTHETIC_MONITORINGALERTCANDIDATE", NOW.plusSeconds(230), NOW, "Synthetic summary", monitoringEvaluation, planActualDeviation, monitoringSeverity));
        assertThatIllegalArgumentException().isThrownBy(() -> new PlanningPeriod("SYNTHETIC_PLANNINGPERIOD", null, null, "Synthetic PlanningPeriod", NOW, END, "UNKNOWN_ZONE", 1L));
        assertThatIllegalArgumentException().isThrownBy(() -> new PlanRevision(1, null, null, null, NOW, NOW.plusSeconds(1), NOW.plusSeconds(2), 1L, 1L, null, 1L, operationalPlan, planStatus, null));
        assertThatIllegalArgumentException().isThrownBy(() -> new PlanRevision(1, null, null, null, NOW, NOW.plusSeconds(1), NOW.plusSeconds(2), 1L, 1L, 2L, 1L, operationalPlan, planStatus, planRevision));
        assertThatIllegalArgumentException().isThrownBy(() -> new PlanTarget("SYNTHETIC_PLANTARGET", "SYNTHETIC_PLANTARGET", d("10"), d("1"), d("1"), NOW, END.plusSeconds(1), "ABSOLUTE", null, null, null, 1L, null, 1L, planRevision));
        assertThatIllegalArgumentException().isThrownBy(() -> new PlanConstraint("SYNTHETIC_PLANCONSTRAINT", "SYNTHETIC_PLANCONSTRAINT", "Synthetic description", d("5"), d("1"), true, NOW, END, 1L, 1L, planRevision));
        assertThatIllegalArgumentException().isThrownBy(() -> new Nomination("SYNTHETIC_NOMINATION", NOW, END, d("100"), d("10"), null, "NODE", "NODE", d("288.15"), d("1.01325"), 1L, 1L, 2L, 1L, 1L, 1L, null, planRevision));
        assertThatIllegalArgumentException().isThrownBy(() -> new Nomination("SYNTHETIC_NOMINATION", NOW, END, d("100"), d("10"), null, "NODE", "NODE", d("288.15"), d("1.01325"), 1L, 1L, null, 1L, 2L, 1L, null, planRevision));
        assertThatIllegalArgumentException().isThrownBy(() -> new ForecastPoint(NOW.minusSeconds(60), NOW, END, d("10"), d("11"), null, d("0.8"), d("12"), d("0.9"), 1L, 1L, 1L, forecastSeries));
        assertThatIllegalArgumentException().isThrownBy(() -> new ForecastPoint(NOW.minusSeconds(60), NOW, END, d("10"), d("11"), "Synthetic adjustment", d("1.1"), d("12"), d("0.9"), 1L, 1L, 1L, forecastSeries));
        assertThatIllegalArgumentException().isThrownBy(() -> new ForecastPoint(NOW.minusSeconds(60), NOW, END, d("10"), d("11"), "Synthetic adjustment", d("0.8"), d("12"), d("0.9"), 1L, null, 1L, forecastSeries));
        assertThatIllegalArgumentException().isThrownBy(() -> new CustodyAgreement("Synthetic agreementNumber", "Synthetic title", null, NOW, END, null, 1L, custodyTransferPoint, periodStatus));
        assertThatIllegalArgumentException().isThrownBy(() -> new CustodyMeasurementPeriod("SYNTHETIC_CUSTODYMEASUREMENTPERIOD", NOW, END.plusSeconds(1), END, END.plusSeconds(1), 1L, 2L, 1L, custodyAgreement, periodStatus));
        assertThatIllegalArgumentException().isThrownBy(() -> new CustodyMeasurementSnapshot("SYNTHETIC_CUSTODYMEASUREMENTSNAPSHOT", NOW.plusSeconds(60), d("100"), d("98"), d("288.15"), d("1.01325"), true, "Synthetic qualityCodeSnapshot", 1L, null, 1L, custodyMeasurementPeriod, custodyMeteringSystem));
        assertThatIllegalArgumentException().isThrownBy(() -> new CustodyMeasurementSnapshot("SYNTHETIC_CUSTODYMEASUREMENTSNAPSHOT", END.plusSeconds(1), d("100"), d("98"), d("288.15"), d("1.01325"), true, "Synthetic qualityCodeSnapshot", 1L, 1L, 1L, custodyMeasurementPeriod, custodyMeteringSystem));
        assertThatIllegalArgumentException().isThrownBy(() -> new CustodyQuantityCalculation("Synthetic calculationNumber", "SYNTHETIC_CUSTODYQUANTITYCALCULATION", END.plusSeconds(2), d("100"), null, d("0.98"), d("288.15"), d("1.01325"), null, 1L, 1L, 1L, custodyMeasurementPeriod));
        assertThatIllegalArgumentException().isThrownBy(() -> new CustodyTransferTicket("Synthetic ticketNumber", END.plusSeconds(3), END.plusSeconds(4), 1L, 2L, 1L, custodyMeasurementPeriod, custodyQuantityCalculation, periodStatus));
        assertThatIllegalArgumentException().isThrownBy(() -> new CustodyTicketLine(1, d("0"), null, null, null, 1L, 1L, custodyTransferTicket));
        assertThatIllegalArgumentException().isThrownBy(() -> new CustodyReconciliation("Synthetic reconciliationNumber", d("98"), d("100"), d("3"), d("-2"), END.plusSeconds(5), END.plusSeconds(6), 1L, 1L, 2L, 1L, custodyMeasurementPeriod, reconciliationStatus));
        assertThatIllegalArgumentException().isThrownBy(() -> new CustodyDiscrepancy("Synthetic discrepancyNumber", d("-2"), "Synthetic description", null, null, END.plusSeconds(7), END.plusSeconds(8), 1L, null, 1L, custodyReconciliation, discrepancyStatus));
        assertThatIllegalArgumentException().isThrownBy(() -> new CustodyQualitySample("SYNTHETIC_CUSTODYQUALITYSAMPLE", END.plusSeconds(1), "SYNTHETIC_CUSTODYQUALITYSAMPLE", d("10"), 1L, null, 1L, custodyMeasurementPeriod));
        assertThatIllegalArgumentException().isThrownBy(() -> new DocumentVersion(1, null, null, "Synthetic DocumentVersion", null, null, NOW, END, NOW.plusSeconds(1), NOW.plusSeconds(2), "wrong", 1L, null, 1L, 1L, 1L, document, versionStatus));
        assertThatIllegalArgumentException().isThrownBy(() -> new DocumentVersion(1, null, null, "Synthetic DocumentVersion", null, null, NOW, END, NOW.plusSeconds(1), NOW, "a".repeat(64), 1L, null, 1L, 1L, 1L, document, versionStatus));
        assertThatIllegalArgumentException().isThrownBy(() -> new DocumentTargetLink("Synthetic targetModule", "SYNTHETIC_DOCUMENTTARGETLINK", "SYNTHETIC_DOCUMENTTARGETLINK", true, NOW.plusSeconds(3), END, 1L, 1L, otherDocument, documentVersion));
        assertThatIllegalArgumentException().isThrownBy(() -> new ReportDefinitionRevision(1, "a".repeat(64), NOW, NOW.plusSeconds(1), NOW, true, true, 1L, 1L, reportDefinition));
        assertThatIllegalArgumentException().isThrownBy(() -> new ReportParameterValue("extra", d("10"), null, null, null, reportRequest, reportParameterDefinition));
        assertThatIllegalArgumentException().isThrownBy(() -> new ReportParameterValue(null, d("10"), null, null, null, reportRequest, otherParameter));
        assertThatIllegalArgumentException().isThrownBy(() -> new ReportRun(1, NOW.plusSeconds(3), NOW.plusSeconds(4), NOW.plusSeconds(10), NOW.plusSeconds(6), "failure", 1L, reportRequest, runStatus));
        assertThatIllegalArgumentException().isThrownBy(() -> new ReportRun(1, NOW.plusSeconds(3), NOW.plusSeconds(4), NOW.plusSeconds(10), null, null, -1L, reportRequest, runStatus));
        assertThatIllegalArgumentException().isThrownBy(() -> new ReportInputSnapshot("Synthetic sourceModule", "SYNTHETIC_REPORTINPUTSNAPSHOT", null, "a".repeat(64), NOW, 1L, null, reportRun));
        assertThatIllegalArgumentException().isThrownBy(() -> new ReportOutputArtifact("SYNTHETIC_REPORTOUTPUTARTIFACT", "Synthetic fileName", "a".repeat(64), NOW, END, 1L, 1L, reportRun));
        assertThat(trustedTelemetryReading.getTelemetryReading()).isSameAs(telemetryReading);
        assertThat(planActualDeviation.getDifferenceValue()).isEqualByComparingTo(d("2"));
        assertThat(forecastPoint.getAdjustedValue()).isEqualByComparingTo(d("11"));
        assertThat(custodyMeasurementSnapshot.getCorrectedValue()).isEqualByComparingTo(d("98"));
        assertThat(documentVersion.getDocument()).isSameAs(document);
        assertThat(reportOutputArtifact.getReportRun()).isSameAs(reportRun);
    }
}
