/**
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 * @Name        : FacilityPhysicalConfiguration
 * @CreatedOn   : 12-26-2026
 * @UpdatedOn   : 12-26-2026
 * @Type        : Class
 * @Layer       : Model
 * @Module      : Modules / Engineering / Assets
 * @Package     : dz.sh.hyflo.modules.engineering.assets.domain.model
 * @Description : Owns the current physical configuration revision of a Facility.
 */
package dz.sh.hyflo.modules.engineering.assets.domain.model;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Check;

@Entity
@Table(name = "T_30_02_18", uniqueConstraints = {
    @UniqueConstraint(name = "T_30_02_18_UK_01", columnNames = {"F_02"})
})
@Check(name = "T_30_02_18_CK_01", constraints = "F_01 >= 1")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class FacilityPhysicalConfiguration {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "F_00")
    private Long id;

    @Column(name = "F_01", nullable = false)
    private long currentRevisionNumber;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_02", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_30_02_18_FK_01"))
    private Facility facility;

    @Version
    @Column(name = "A_01", nullable = false)
    private long version;

    public FacilityPhysicalConfiguration(Facility facility) {
        if (facility == null || facility.getId() == null || facility.getId() <= 0) {
            throw new IllegalArgumentException("A positive facility identity is required");
        }
        this.facility = facility;
        this.currentRevisionNumber = 1L;
    }

    /**
     * Advances the revision sequence after validation of a replacement snapshot.
     * The caller must hold the Facility lock and persist the corresponding
     * immutable revision in the same transaction. JPA owns the lock version.
     */
    public long advanceRevision() {
        currentRevisionNumber = Math.incrementExact(currentRevisionNumber);
        return currentRevisionNumber;
    }
}
