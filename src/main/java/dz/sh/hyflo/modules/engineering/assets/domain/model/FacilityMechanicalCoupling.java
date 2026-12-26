/**
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 * @Name        : FacilityMechanicalCoupling
 * @CreatedOn   : 12-26-2026
 * @UpdatedOn   : 12-26-2026
 * @Type        : Class
 * @Layer       : Model
 * @Module      : Modules / Engineering / Assets
 * @Package     : dz.sh.hyflo.modules.engineering.assets.domain.model
 * @Description : Immutable mechanical driver-to-driven coupling within a revision.
 */
package dz.sh.hyflo.modules.engineering.assets.domain.model;

import jakarta.persistence.*;
import java.util.Objects;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Check;
import org.hibernate.annotations.Immutable;

@Entity
@Immutable
@Table(name = "T_30_02_22", uniqueConstraints = {
    @UniqueConstraint(name = "T_30_02_22_UK_01", columnNames = {"F_01", "F_02"})
})
@Check(name = "T_30_02_22_CK_01", constraints = "F_01 <> F_02")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class FacilityMechanicalCoupling {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "F_00")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_01", referencedColumnName = "F_00", nullable = false, updatable = false,
        foreignKey = @ForeignKey(name = "T_30_02_22_FK_01"))
    private FacilityConfigurationMember driverMember;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_02", referencedColumnName = "F_00", nullable = false, updatable = false,
        foreignKey = @ForeignKey(name = "T_30_02_22_FK_02"))
    private FacilityConfigurationMember drivenMember;

    public FacilityMechanicalCoupling(FacilityConfigurationMember driverMember,
            FacilityConfigurationMember drivenMember) {
        if (driverMember == null || drivenMember == null) {
            throw new IllegalArgumentException("Mechanical endpoints are required");
        }
        var driverRevision = driverMember.getFacilityPhysicalConfigurationRevision();
        var drivenRevision = drivenMember.getFacilityPhysicalConfigurationRevision();
        if (driverRevision == null || drivenRevision == null || (driverRevision != drivenRevision
                && (driverRevision.getId() == null || !Objects.equals(driverRevision.getId(), drivenRevision.getId())))) {
            throw new IllegalArgumentException("Mechanical endpoints must belong to the same revision");
        }
        if (Objects.equals(driverMember.getEquipmentInstallation().getId(),
                drivenMember.getEquipmentInstallation().getId())) {
            throw new IllegalArgumentException("Mechanical self-couplings are not allowed");
        }
        this.driverMember = driverMember;
        this.drivenMember = drivenMember;
    }
}
