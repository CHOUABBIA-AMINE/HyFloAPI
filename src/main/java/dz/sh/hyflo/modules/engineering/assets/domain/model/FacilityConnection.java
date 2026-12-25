/**
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 * @Name        : FacilityConnection
 * @CreatedOn   : 12-25-2026
 * @UpdatedOn   : 12-25-2026
 * @Type        : Class
 * @Layer       : Model
 * @Module      : Modules / Engineering / Assets
 * @Package     : dz.sh.hyflo.modules.engineering.assets.domain.model
 * @Description : Represents an unordered connection between two Facilities.
 */
package dz.sh.hyflo.modules.engineering.assets.domain.model;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Check;

@Entity
@Table(name = "T_30_02_16", uniqueConstraints = {
    @UniqueConstraint(name = "T_30_02_16_UK_01", columnNames = {"F_01", "F_02"})
})
@Check(name = "T_30_02_16_CK_01", constraints = "F_01 > 0 AND F_01 < F_02")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class FacilityConnection {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "F_00")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_01", referencedColumnName = "F_00", nullable = false,
        updatable = false, foreignKey = @ForeignKey(name = "T_30_02_16_FK_01"))
    private Facility firstFacility;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_02", referencedColumnName = "F_00", nullable = false,
        updatable = false, foreignKey = @ForeignKey(name = "T_30_02_16_FK_02"))
    private Facility secondFacility;

    @Version
    @Column(name = "A_01", nullable = false)
    private long version;

    public FacilityConnection(Facility first, Facility second) {
        Long firstId = requirePersistedIdentity(first);
        Long secondId = requirePersistedIdentity(second);
        if (firstId.equals(secondId)) {
            throw new IllegalArgumentException("A facility cannot connect to itself");
        }
        this.firstFacility = firstId < secondId ? first : second;
        this.secondFacility = firstId < secondId ? second : first;
    }

    public Facility peerOf(Long facilityId) {
        if (facilityId != null && facilityId.equals(firstFacility.getId())) {
            return secondFacility;
        }
        if (facilityId != null && facilityId.equals(secondFacility.getId())) {
            return firstFacility;
        }
        throw new IllegalArgumentException("Facility is not a connection endpoint");
    }

    private static Long requirePersistedIdentity(Facility facility) {
        if (facility == null || facility.getId() == null || facility.getId() <= 0) {
            throw new IllegalArgumentException("A positive facility identity is required");
        }
        return facility.getId();
    }
}
