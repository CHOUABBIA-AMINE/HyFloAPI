/**
 *
 * @Project     : HyFloAPI
 * @Product     : Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : Alarm
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Class
 * @Layer       : Model
 * @Module      : Modules / Safety / Alarm
 * @Package     : dz.sh.hyflo.modules.safety.alarm.domain.model
 *
 * @Description : Stores Alarm evidence and validates its local invariants.
 */

package dz.sh.hyflo.modules.safety.alarm.domain.model;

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
@Table(name = "T_50_01_02", uniqueConstraints = {
    @UniqueConstraint(name = "T_50_01_02_UK_01", columnNames = {"F_01"}),
    @UniqueConstraint(name = "T_50_01_02_UK_02", columnNames = {"F_04", "F_05"})
})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Alarm {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "F_00")
    private Long id;

    @Column(name = "F_01", nullable = false, updatable = false, length = 64)
    private String alarmNumber;

    @Column(name = "F_02", nullable = false, updatable = false, length = 160)
    private String title;

    @Column(name = "F_03", nullable = true, updatable = false, length = 1000)
    private String description;

    @Column(name = "F_04", nullable = false, updatable = false, length = 64)
    private String sourceKind;

    @Column(name = "F_05", nullable = false, updatable = false, length = 160, columnDefinition = "varchar(160) character set utf8mb4 collate utf8mb4_0900_bin")
    private String sourceEventKey;

    @Column(name = "F_06", nullable = false, updatable = false)
    private Instant raisedAt;

    @Column(name = "F_07", nullable = false, updatable = false)
    private Instant firstDetectedAt;

    @Column(name = "F_08", nullable = false, updatable = false, length = 160)
    private String correlationId;

    @Column(name = "F_09", nullable = false, updatable = false)
    private Long ownerOrganizationUnitId;

    @Column(name = "F_10", nullable = true, updatable = false)
    private Long monitoringAlertCandidateId;

    @Column(name = "F_11", nullable = true, updatable = false)
    private Long leakCandidateId;

    @Column(name = "F_12", nullable = true, updatable = false)
    private Long topologyRevisionId;

    @Column(name = "F_13", nullable = true, updatable = false, length = 64)
    private String subjectTypeCode;

    @Column(name = "F_14", nullable = true, updatable = false)
    private Long subjectId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_15", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_50_01_02_FK_01"))
    private AlarmClassification typeAlarmClassification;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_16", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_50_01_02_FK_02"))
    private AlarmClassification severityAlarmClassification;

    public Alarm(String alarmNumber, String title, String description, String sourceKind, String sourceEventKey,
            Instant raisedAt, Instant firstDetectedAt, String correlationId, Long ownerOrganizationUnitId,
            Long monitoringAlertCandidateId, Long leakCandidateId, Long topologyRevisionId, String subjectTypeCode,
            Long subjectId, AlarmClassification typeAlarmClassification,
            AlarmClassification severityAlarmClassification) {
        alarmNumber = alarmNumber == null ? null : alarmNumber.strip().toUpperCase(Locale.ROOT);
        if (alarmNumber == null || !alarmNumber.matches("[A-Z][A-Z0-9_.-]{0,63}")) {
            throw new IllegalArgumentException("Invalid alarmNumber");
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
        if (!Set.of("MONITORING", "LEAK").contains(sourceKind)) {
            throw new IllegalArgumentException("Unsupported sourceKind");
        }
        if (sourceEventKey == null
                || sourceEventKey.isBlank()
                || sourceEventKey.length() > 160) {
            throw new IllegalArgumentException("Invalid sourceEventKey");
        }
        if (raisedAt == null) {
            throw new IllegalArgumentException("raisedAt is required");
        }
        if (firstDetectedAt == null) {
            throw new IllegalArgumentException("firstDetectedAt is required");
        }
        if (correlationId == null || correlationId.isBlank() || correlationId.length() > 160) {
            throw new IllegalArgumentException("Invalid correlationId");
        }
        if (ownerOrganizationUnitId == null || ownerOrganizationUnitId <= 0) {
            throw new IllegalArgumentException("Invalid ownerOrganizationUnitId");
        }
        if (monitoringAlertCandidateId != null && monitoringAlertCandidateId <= 0) {
            throw new IllegalArgumentException("Invalid monitoringAlertCandidateId");
        }
        if (leakCandidateId != null && leakCandidateId <= 0) {
            throw new IllegalArgumentException("Invalid leakCandidateId");
        }
        if (topologyRevisionId != null && topologyRevisionId <= 0) {
            throw new IllegalArgumentException("Invalid topologyRevisionId");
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
        if (typeAlarmClassification == null) {
            throw new IllegalArgumentException("typeAlarmClassification is required");
        }
        if (!"TYPE".equals(typeAlarmClassification.getScopeCode())) {
            throw new IllegalArgumentException("typeAlarmClassification must have scope TYPE");
        }
        if (severityAlarmClassification == null) {
            throw new IllegalArgumentException("severityAlarmClassification is required");
        }
        if (!"SEVERITY".equals(severityAlarmClassification.getScopeCode())) {
            throw new IllegalArgumentException("severityAlarmClassification must have scope SEVERITY");
        }
        if (sourceKind.equals("MONITORING") ? monitoringAlertCandidateId == null
                || leakCandidateId != null : leakCandidateId == null
                || monitoringAlertCandidateId != null) {
            throw new IllegalArgumentException("Alarm requires exactly one source matching its kind");
        }
        if (firstDetectedAt.isAfter(raisedAt)) {
            throw new IllegalArgumentException("Alarm raise predates detection");
        }
        if ((subjectTypeCode == null) != (subjectId == null) || (subjectId == null) != (topologyRevisionId == null)) {
            throw new IllegalArgumentException("Alarm subject requires type, ID and topology revision");
        }

        this.alarmNumber = alarmNumber;
        this.title = title;
        this.description = description;
        this.sourceKind = sourceKind;
        this.sourceEventKey = sourceEventKey;
        this.raisedAt = raisedAt;
        this.firstDetectedAt = firstDetectedAt;
        this.correlationId = correlationId;
        this.ownerOrganizationUnitId = ownerOrganizationUnitId;
        this.monitoringAlertCandidateId = monitoringAlertCandidateId;
        this.leakCandidateId = leakCandidateId;
        this.topologyRevisionId = topologyRevisionId;
        this.subjectTypeCode = subjectTypeCode;
        this.subjectId = subjectId;
        this.typeAlarmClassification = typeAlarmClassification;
        this.severityAlarmClassification = severityAlarmClassification;
    }
}
