/**
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 * @Name        : FacilityPhysicalConfigurationRevision
 * @CreatedOn   : 12-26-2026
 * @UpdatedOn   : 12-26-2026
 * @Type        : Class
 * @Layer       : Model
 * @Module      : Modules / Engineering / Assets
 * @Package     : dz.sh.hyflo.modules.engineering.assets.domain.model
 * @Description : Immutable physical configuration revision and provenance.
 */
package dz.sh.hyflo.modules.engineering.assets.domain.model;

import jakarta.persistence.*;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Check;
import org.hibernate.annotations.Immutable;

@Entity
@Immutable
@Table(name = "T_30_02_19", uniqueConstraints = {
    @UniqueConstraint(name = "T_30_02_19_UK_01", columnNames = {"F_07", "F_01"})
})
@Check(name = "T_30_02_19_CK_01", constraints = "F_01 >= 1 AND F_06 > 0 AND F_02 IN ('EMPTY', 'INCOMPLETE', 'COMPLETE')")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class FacilityPhysicalConfigurationRevision {

    public static final String EMPTY = "EMPTY";
    public static final String INCOMPLETE = "INCOMPLETE";
    public static final String COMPLETE = "COMPLETE";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "F_00")
    private Long id;

    @Column(name = "F_01", nullable = false, updatable = false)
    private long revisionNumber;

    @Column(name = "F_02", nullable = false, updatable = false, length = 10)
    private String completeness;

    @Column(name = "F_03", nullable = false, updatable = false, length = 255)
    private String changeReason;

    @Column(name = "F_04", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "F_05", nullable = false, updatable = false)
    private LocalDate effectiveDate;

    @Column(name = "F_06", nullable = false, updatable = false)
    private Long createdByActorId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_07", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_30_02_19_FK_01"))
    private FacilityPhysicalConfiguration configuration;

    /**
     * Records the server-derived completeness of a validated replacement graph.
     * The caller must hold the Facility lock and persist all snapshot members
     * and edges in the same transaction as this revision and its audit record.
     */
    public FacilityPhysicalConfigurationRevision(FacilityPhysicalConfiguration configuration,
            String completeness, String changeReason, Instant createdAt, Long createdByActorId) {
        if (configuration == null || configuration.getCurrentRevisionNumber() < 1) {
            throw new IllegalArgumentException("Invalid configuration revision");
        }
        if (!EMPTY.equals(completeness) && !INCOMPLETE.equals(completeness) && !COMPLETE.equals(completeness)) {
            throw new IllegalArgumentException("Invalid completeness");
        }
        if (changeReason == null || changeReason.isBlank() || changeReason.length() > 255) {
            throw new IllegalArgumentException("Invalid change reason");
        }
        if (createdAt == null || createdByActorId == null || createdByActorId <= 0) {
            throw new IllegalArgumentException("Revision provenance is required");
        }
        this.configuration = configuration;
        this.revisionNumber = configuration.getCurrentRevisionNumber();
        this.completeness = completeness;
        this.changeReason = changeReason.strip();
        this.createdAt = createdAt;
        this.effectiveDate = createdAt.atOffset(ZoneOffset.UTC).toLocalDate();
        this.createdByActorId = createdByActorId;
    }
}
