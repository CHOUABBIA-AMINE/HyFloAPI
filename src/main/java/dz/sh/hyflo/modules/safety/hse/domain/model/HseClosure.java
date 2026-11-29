/**
 *
 * @Project     : HyFloAPI
 * @Product     : Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : HseClosure
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Class
 * @Layer       : Model
 * @Module      : Modules / Safety / Hse
 * @Package     : dz.sh.hyflo.modules.safety.hse.domain.model
 *
 * @Description : Stores HseClosure evidence and validates its local invariants.
 */

package dz.sh.hyflo.modules.safety.hse.domain.model;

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
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "T_50_05_04", uniqueConstraints = {
    @UniqueConstraint(name = "T_50_05_04_UK_01", columnNames = {"F_06"})
})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class HseClosure {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "F_00")
    private Long id;

    @Column(name = "F_01", nullable = false, updatable = false)
    private Instant closedAt;

    @Column(name = "F_02", nullable = false, updatable = false, length = 1000)
    private String reason;

    @Column(name = "F_03", nullable = false, updatable = false)
    private Long closedByActorId;

    @Column(name = "F_04", nullable = false, updatable = false)
    private Long workflowInstanceId;

    @Column(name = "F_05", nullable = true, updatable = false)
    private Long closureDocumentVersionId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_06", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_50_05_04_FK_01"))
    private HseCase hseCase;

    public HseClosure(Instant closedAt, String reason, Long closedByActorId, Long workflowInstanceId,
            Long closureDocumentVersionId, HseCase hseCase) {
        if (closedAt == null) {
            throw new IllegalArgumentException("closedAt is required");
        }
        if (reason == null || reason.isBlank() || reason.length() > 1000) {
            throw new IllegalArgumentException("Invalid reason");
        }
        if (closedByActorId == null || closedByActorId <= 0) {
            throw new IllegalArgumentException("Invalid closedByActorId");
        }
        if (workflowInstanceId == null || workflowInstanceId <= 0) {
            throw new IllegalArgumentException("Invalid workflowInstanceId");
        }
        if (closureDocumentVersionId != null && closureDocumentVersionId <= 0) {
            throw new IllegalArgumentException("Invalid closureDocumentVersionId");
        }
        if (hseCase == null) {
            throw new IllegalArgumentException("hseCase is required");
        }
        if (closedAt.isBefore(hseCase.getReportedAt())) {
            throw new IllegalArgumentException("HSE closure predates report");
        }

        this.closedAt = closedAt;
        this.reason = reason;
        this.closedByActorId = closedByActorId;
        this.workflowInstanceId = workflowInstanceId;
        this.closureDocumentVersionId = closureDocumentVersionId;
        this.hseCase = hseCase;
    }
}
