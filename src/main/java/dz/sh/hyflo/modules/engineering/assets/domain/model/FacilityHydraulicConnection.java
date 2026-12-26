/**
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 * @Name        : FacilityHydraulicConnection
 * @CreatedOn   : 12-26-2026
 * @UpdatedOn   : 12-26-2026
 * @Type        : Class
 * @Layer       : Model
 * @Module      : Modules / Engineering / Assets
 * @Package     : dz.sh.hyflo.modules.engineering.assets.domain.model
 * @Description : Immutable directed hydraulic connection within a revision.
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
@Table(name = "T_30_02_21", uniqueConstraints = {
    @UniqueConstraint(name = "T_30_02_21_UK_01", columnNames = {"F_01", "F_02", "F_03", "F_04"})
})
@Check(name = "T_30_02_21_CK_01", constraints = "F_01 <> F_03 AND F_02 <> F_04")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class FacilityHydraulicConnection {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "F_00")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_01", referencedColumnName = "F_00", nullable = false, updatable = false,
        foreignKey = @ForeignKey(name = "T_30_02_21_FK_01"))
    private FacilityConfigurationMember sourceMember;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_02", referencedColumnName = "F_00", nullable = false, updatable = false,
        foreignKey = @ForeignKey(name = "T_30_02_21_FK_02"))
    private EquipmentPort sourcePort;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_03", referencedColumnName = "F_00", nullable = false, updatable = false,
        foreignKey = @ForeignKey(name = "T_30_02_21_FK_03"))
    private FacilityConfigurationMember targetMember;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_04", referencedColumnName = "F_00", nullable = false, updatable = false,
        foreignKey = @ForeignKey(name = "T_30_02_21_FK_04"))
    private EquipmentPort targetPort;

    public FacilityHydraulicConnection(FacilityConfigurationMember sourceMember, EquipmentPort sourcePort,
            FacilityConfigurationMember targetMember, EquipmentPort targetPort) {
        if (sourceMember == null || targetMember == null || sourcePort == null || targetPort == null) {
            throw new IllegalArgumentException("Hydraulic endpoints are required");
        }
        var sourceRevision = sourceMember.getFacilityPhysicalConfigurationRevision();
        var targetRevision = targetMember.getFacilityPhysicalConfigurationRevision();
        if (sourceRevision == null || targetRevision == null || (sourceRevision != targetRevision
                && (sourceRevision.getId() == null || !Objects.equals(sourceRevision.getId(), targetRevision.getId())))) {
            throw new IllegalArgumentException("Hydraulic endpoints must belong to the same revision");
        }
        if (Objects.equals(sourceMember.getEquipmentInstallation().getId(),
                targetMember.getEquipmentInstallation().getId())) {
            throw new IllegalArgumentException("Hydraulic self-connections are not allowed");
        }
        if (!sourcePort.canConnectTo(targetPort) || Objects.equals(sourcePort.getId(), targetPort.getId())
                || !containsPort(sourceMember, sourcePort) || !containsPort(targetMember, targetPort)) {
            throw new IllegalArgumentException("Invalid or incompatible hydraulic ports");
        }
        this.sourceMember = sourceMember;
        this.sourcePort = sourcePort;
        this.targetMember = targetMember;
        this.targetPort = targetPort;
    }

    private static boolean containsPort(FacilityConfigurationMember member, EquipmentPort port) {
        if (port.getId() == null || port.getId() <= 0 || port.getEquipment() == null
                || !Objects.equals(member.getEquipmentInstallation().getEquipment().getId(), port.getEquipment().getId())) {
            return false;
        }
        String row = port.getId() + "|" + port.getCode() + "|" + port.getDirection() + "|"
                + port.getCompatibilityKey() + "|" + (port.isRequired() ? "1" : "0");
        String snapshot = member.getPortSnapshot();
        return snapshot != null && snapshot.startsWith("v1\n")
                && snapshot.lines().skip(1).anyMatch(row::equals);
    }
}
