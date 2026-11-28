/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : MaintenanceWorkOrder
 * @CreatedOn   : 11-28-2026
 * @UpdatedOn   : 11-28-2026
 *
 * @Type        : Class
 * @Layer       : Model
 * @Module      : Modules / Engineering / Assets
 * @Package     : dz.sh.hyflo.modules.engineering.assets.domain.model
 *
 * @Description : Persists owner-controlled MaintenanceWorkOrder business data.
 */

package dz.sh.hyflo.modules.engineering.assets.domain.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Locale;
import java.util.Set;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "T_30_02_11", uniqueConstraints = {@UniqueConstraint(name = "T_30_02_11_UK_01", columnNames = {"F_01"})})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class MaintenanceWorkOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "F_00")
    private Long id;

    @Size(max = 64)
    @NotBlank
    @Column(name = "F_01", nullable = false, updatable = false, length = 64)
    private String code;

    @Size(max = 1000)
    @NotBlank
    @Column(name = "F_02", nullable = false, updatable = false, length = 1000)
    private String description;

    @Column(name = "F_03", nullable = true, updatable = false)
    private Instant plannedAt;

    @Column(name = "F_04", nullable = true, updatable = false)
    private Instant startedAt;

    @Column(name = "F_05", nullable = true, updatable = false)
    private Instant completedAt;

    @Size(max = 64)
    @NotBlank
    @Column(name = "F_06", nullable = false, updatable = false, length = 64)
    private String statusCode;

    @Column(name = "F_07", nullable = true, updatable = false)
    private Long assignedOrganizationUnitId;

    @Column(name = "F_08", nullable = true, updatable = false)
    private Long assignedActorId;

    @Column(name = "F_09", nullable = true, updatable = false)
    private Long workflowInstanceId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_10", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_30_02_11_FK_01"))
    private Equipment equipment;

    public MaintenanceWorkOrder(String code, String description, Instant plannedAt, Instant startedAt, Instant completedAt, String statusCode, Long assignedOrganizationUnitId, Long assignedActorId, Long workflowInstanceId, Equipment equipment) {
        if (code != null) {
            code = code.strip().toUpperCase(Locale.ROOT);
        }
        if (code == null || (code.isBlank() || code.length() > 64)) {
            throw new IllegalArgumentException("Invalid code");
        }
        if (code != null && !code.matches("[A-Z][A-Z0-9_.-]{0,63}")) {
            throw new IllegalArgumentException("Invalid stable code");
        }
        if (description == null || (description.isBlank() || description.length() > 1000)) {
            throw new IllegalArgumentException("Invalid description");
        }
        if (statusCode != null) {
            statusCode = statusCode.strip().toUpperCase(Locale.ROOT);
        }
        if (statusCode == null || (statusCode.isBlank() || statusCode.length() > 64)) {
            throw new IllegalArgumentException("Invalid statusCode");
        }
        if (statusCode != null && !statusCode.matches("[A-Z][A-Z0-9_.-]{0,63}")) {
            throw new IllegalArgumentException("Invalid stable statusCode");
        }
        if (assignedOrganizationUnitId != null && assignedOrganizationUnitId <= 0) {
            throw new IllegalArgumentException("Invalid assignedOrganizationUnitId");
        }
        if (assignedActorId != null && assignedActorId <= 0) {
            throw new IllegalArgumentException("Invalid assignedActorId");
        }
        if (workflowInstanceId != null && workflowInstanceId <= 0) {
            throw new IllegalArgumentException("Invalid workflowInstanceId");
        }
        if (equipment == null) {
            throw new IllegalArgumentException("equipment is required");
        }
        if (plannedAt != null && startedAt != null && plannedAt.compareTo(startedAt) > 0) {
            throw new IllegalArgumentException("Invalid chronological order");
        }
        if (plannedAt != null && completedAt != null && plannedAt.compareTo(completedAt) > 0) {
            throw new IllegalArgumentException("Invalid chronological order");
        }
        if (startedAt != null && completedAt != null && startedAt.compareTo(completedAt) > 0) {
            throw new IllegalArgumentException("Invalid chronological order");
        }
        this.code = code;
        this.description = description;
        this.plannedAt = plannedAt;
        this.startedAt = startedAt;
        this.completedAt = completedAt;
        this.statusCode = statusCode;
        this.assignedOrganizationUnitId = assignedOrganizationUnitId;
        this.assignedActorId = assignedActorId;
        this.workflowInstanceId = workflowInstanceId;
        this.equipment = equipment;
    }
}
