/**
 *
 * @Project     : HyFloAPI
 * @Product     : Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : Incident
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Class
 * @Layer       : Model
 * @Module      : Modules / Safety / Incident
 * @Package     : dz.sh.hyflo.modules.safety.incident.domain.model
 *
 * @Description : Stores Incident evidence and validates its local invariants.
 */

package dz.sh.hyflo.modules.safety.incident.domain.model;

import dz.sh.hyflo.modules.engineering.topology.contract.EngineeringTargetKind;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.Instant;
import java.util.Locale;
import java.util.Set;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "T_50_02_02", uniqueConstraints = {
    @UniqueConstraint(name = "T_50_02_02_UK_01", columnNames = {"F_01"}),
    @UniqueConstraint(name = "T_50_02_02_UK_02", columnNames = {"F_04", "F_05"})
})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Incident {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "F_00")
    private Long id;

    @Column(name = "F_01", nullable = false, updatable = false, length = 64)
    private String incidentNumber;

    @Column(name = "F_02", nullable = false, updatable = false, length = 160)
    private String title;

    @Column(name = "F_03", nullable = true, updatable = false, length = 1000)
    private String description;

    @Column(name = "F_04", nullable = false, updatable = false, length = 64)
    private String sourceKind;

    @Column(name = "F_05", nullable = true, updatable = false, length = 160, columnDefinition = "varchar(160) character set utf8mb4 collate utf8mb4_0900_bin")
    private String sourceEventKey;

    @Column(name = "F_06", nullable = false, updatable = false)
    private Instant occurredAt;

    @Column(name = "F_07", nullable = true, updatable = false)
    private Instant detectedAt;

    @Column(name = "F_08", nullable = false, updatable = false)
    private Instant reportedAt;

    @Column(name = "F_09", nullable = true, updatable = false, length = 1000)
    private String locationDescription;

    @Column(name = "F_10", nullable = false, updatable = false, length = 160)
    private String correlationId;

    @Column(name = "F_11", nullable = false, updatable = false)
    private Long reportedByActorId;

    @Column(name = "F_12", nullable = true, updatable = false)
    private Long reportedByEmployeeId;

    @Column(name = "F_13", nullable = false, updatable = false)
    private Long responsibleOrganizationUnitId;

    @Column(name = "F_14", nullable = true, updatable = false, length = 64)
    private String subjectTypeCode;

    @Column(name = "F_15", nullable = true, updatable = false)
    private Long subjectId;

    @Column(name = "F_16", nullable = true, updatable = false)
    private Long topologyRevisionId;

    @Column(name = "F_17", nullable = true, updatable = false)
    private Long alarmId;

    @Column(name = "F_18", nullable = true, updatable = false)
    private Long trustedTelemetryReadingId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_19", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_50_02_02_FK_01"))
    private IncidentClassification typeIncidentClassification;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_20", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_50_02_02_FK_02"))
    private IncidentClassification severityIncidentClassification;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_21", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_50_02_02_FK_03"))
    private IncidentClassification initialStatusIncidentClassification;

    public Incident(String incidentNumber, String title, String description, String sourceKind,
            String sourceEventKey, Instant occurredAt, Instant detectedAt, Instant reportedAt,
            String locationDescription, String correlationId, Long reportedByActorId, Long reportedByEmployeeId,
            Long responsibleOrganizationUnitId, String subjectTypeCode, Long subjectId, Long topologyRevisionId,
            Long alarmId, Long trustedTelemetryReadingId, IncidentClassification typeIncidentClassification,
            IncidentClassification severityIncidentClassification,
            IncidentClassification initialStatusIncidentClassification) {
        incidentNumber = incidentNumber == null ? null : incidentNumber.strip().toUpperCase(Locale.ROOT);
        if (incidentNumber == null || !incidentNumber.matches("[A-Z][A-Z0-9_.-]{0,63}")) {
            throw new IllegalArgumentException("Invalid incidentNumber");
        }
        if (title == null || title.isBlank() || title.length() > 160) {
            throw new IllegalArgumentException("Invalid title");
        }
        if (description != null && (description.isBlank() || description.length() > 1000)) {
            throw new IllegalArgumentException("Invalid description");
        }
        sourceKind = sourceKind == null ? null : sourceKind.strip().toUpperCase(Locale.ROOT);
        if (sourceKind == null || !sourceKind.matches("[A-Z][A-Z0-9_.-]{0,63}")) {
            throw new IllegalArgumentException("Invalid sourceKind");
        }
        if (!Set.of("MANUAL", "ALARM", "TELEMETRY").contains(sourceKind)) {
            throw new IllegalArgumentException("Unsupported sourceKind");
        }
        if (sourceEventKey != null
                && (sourceEventKey.isBlank()
                || sourceEventKey.length() > 160)) {
            throw new IllegalArgumentException("Invalid sourceEventKey");
        }
        if (occurredAt == null) {
            throw new IllegalArgumentException("occurredAt is required");
        }
        if (reportedAt == null) {
            throw new IllegalArgumentException("reportedAt is required");
        }
        if (locationDescription != null && (locationDescription.isBlank() || locationDescription.length() > 1000)) {
            throw new IllegalArgumentException("Invalid locationDescription");
        }
        if (correlationId == null || correlationId.isBlank() || correlationId.length() > 160) {
            throw new IllegalArgumentException("Invalid correlationId");
        }
        if (reportedByActorId == null || reportedByActorId <= 0) {
            throw new IllegalArgumentException("Invalid reportedByActorId");
        }
        if (reportedByEmployeeId != null && reportedByEmployeeId <= 0) {
            throw new IllegalArgumentException("Invalid reportedByEmployeeId");
        }
        if (responsibleOrganizationUnitId == null || responsibleOrganizationUnitId <= 0) {
            throw new IllegalArgumentException("Invalid responsibleOrganizationUnitId");
        }
        subjectTypeCode = subjectTypeCode == null ? null : subjectTypeCode.strip().toUpperCase(Locale.ROOT);
        if (subjectTypeCode != null && !subjectTypeCode.matches("[A-Z][A-Z0-9_.-]{0,63}")) {
            throw new IllegalArgumentException("Invalid subjectTypeCode");
        }
        if (subjectTypeCode != null
                && !EngineeringTargetKind.supports(subjectTypeCode)) {
            throw new IllegalArgumentException("Unsupported subjectTypeCode");
        }
        if (subjectId != null && subjectId <= 0) {
            throw new IllegalArgumentException("Invalid subjectId");
        }
        if (topologyRevisionId != null && topologyRevisionId <= 0) {
            throw new IllegalArgumentException("Invalid topologyRevisionId");
        }
        if (alarmId != null && alarmId <= 0) {
            throw new IllegalArgumentException("Invalid alarmId");
        }
        if (trustedTelemetryReadingId != null && trustedTelemetryReadingId <= 0) {
            throw new IllegalArgumentException("Invalid trustedTelemetryReadingId");
        }
        if (typeIncidentClassification == null) {
            throw new IllegalArgumentException("typeIncidentClassification is required");
        }
        if (!"TYPE".equals(typeIncidentClassification.getScopeCode())) {
            throw new IllegalArgumentException("typeIncidentClassification must have scope TYPE");
        }
        if (severityIncidentClassification == null) {
            throw new IllegalArgumentException("severityIncidentClassification is required");
        }
        if (!"SEVERITY".equals(severityIncidentClassification.getScopeCode())) {
            throw new IllegalArgumentException("severityIncidentClassification must have scope SEVERITY");
        }
        if (initialStatusIncidentClassification == null) {
            throw new IllegalArgumentException("initialStatusIncidentClassification is required");
        }
        if (!"STATUS".equals(initialStatusIncidentClassification.getScopeCode())) {
            throw new IllegalArgumentException("initialStatusIncidentClassification must have scope STATUS");
        }
        if (sourceKind.equals("MANUAL") ? sourceEventKey != null
                || alarmId != null : sourceEventKey == null
                || (sourceKind.equals("ALARM") ? alarmId == null : alarmId != null
                || trustedTelemetryReadingId == null)) {
            throw new IllegalArgumentException("Incident source does not match its evidence");
        }
        if (reportedAt.isBefore(occurredAt)
                || (detectedAt != null
                && (detectedAt.isBefore(occurredAt)
                || detectedAt.isAfter(reportedAt)))) {
            throw new IllegalArgumentException("Invalid incident chronology");
        }
        if ((subjectTypeCode == null) != (subjectId == null) || (subjectId == null) != (topologyRevisionId == null)) {
            throw new IllegalArgumentException("Incident subject requires type, ID and topology revision");
        }

        this.incidentNumber = incidentNumber;
        this.title = title;
        this.description = description;
        this.sourceKind = sourceKind;
        this.sourceEventKey = sourceEventKey;
        this.occurredAt = occurredAt;
        this.detectedAt = detectedAt;
        this.reportedAt = reportedAt;
        this.locationDescription = locationDescription;
        this.correlationId = correlationId;
        this.reportedByActorId = reportedByActorId;
        this.reportedByEmployeeId = reportedByEmployeeId;
        this.responsibleOrganizationUnitId = responsibleOrganizationUnitId;
        this.subjectTypeCode = subjectTypeCode;
        this.subjectId = subjectId;
        this.topologyRevisionId = topologyRevisionId;
        this.alarmId = alarmId;
        this.trustedTelemetryReadingId = trustedTelemetryReadingId;
        this.typeIncidentClassification = typeIncidentClassification;
        this.severityIncidentClassification = severityIncidentClassification;
        this.initialStatusIncidentClassification = initialStatusIncidentClassification;
    }
}
