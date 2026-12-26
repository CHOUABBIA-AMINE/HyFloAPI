/**
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 * @Name        : FacilityConfigurationMember
 * @CreatedOn   : 12-26-2026
 * @UpdatedOn   : 12-26-2026
 * @Type        : Class
 * @Layer       : Model
 * @Module      : Modules / Engineering / Assets
 * @Package     : dz.sh.hyflo.modules.engineering.assets.domain.model
 * @Description : Immutable installation membership and declared port snapshot.
 */
package dz.sh.hyflo.modules.engineering.assets.domain.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Immutable;

@Entity
@Immutable
@Table(name = "T_30_02_20", uniqueConstraints = {
    @UniqueConstraint(name = "T_30_02_20_UK_01", columnNames = {"F_02", "F_03"})
})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class FacilityConfigurationMember {

    public static final int MAX_PORT_SNAPSHOT_LENGTH = 16000;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "F_00")
    private Long id;

    @Column(name = "F_01", nullable = false, updatable = false, length = MAX_PORT_SNAPSHOT_LENGTH)
    private String portSnapshot;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_02", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_30_02_20_FK_01"))
    private FacilityPhysicalConfigurationRevision facilityPhysicalConfigurationRevision;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_03", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_30_02_20_FK_02"))
    private EquipmentInstallation equipmentInstallation;

    public FacilityConfigurationMember(FacilityPhysicalConfigurationRevision revision,
            EquipmentInstallation installation, Collection<EquipmentPort> ports) {
        if (revision == null || installation == null || installation.getId() == null
                || installation.getId() <= 0 || installation.getFacility() == null
                || installation.getFacility().getId() == null
                || !Objects.equals(installation.getFacility().getId(),
                    revision.getConfiguration().getFacility().getId())) {
            throw new IllegalArgumentException("Installation must belong to the revision facility");
        }
        LocalDate date = revision.getEffectiveDate();
        if (date.isBefore(installation.getInstallationDate())
                || (installation.getRemovalDate() != null && !date.isBefore(installation.getRemovalDate()))) {
            throw new IllegalArgumentException("Installation is not effective at the revision date");
        }
        this.portSnapshot = snapshot(installation, ports);
        this.facilityPhysicalConfigurationRevision = revision;
        this.equipmentInstallation = installation;
    }

    /** The caller supplies the complete declared catalog under the Equipment lock. */
    private static String snapshot(EquipmentInstallation installation, Collection<EquipmentPort> ports) {
        if (ports == null || installation.getEquipment() == null
                || installation.getEquipment().getId() == null) {
            throw new IllegalArgumentException("Equipment and port catalog are required");
        }
        Set<Long> ids = new HashSet<>();
        Set<String> codes = new HashSet<>();
        for (EquipmentPort port : ports) {
            if (port == null || port.getId() == null || port.getId() <= 0
                    || port.getEquipment() == null
                    || !Objects.equals(installation.getEquipment().getId(), port.getEquipment().getId())
                    || !ids.add(port.getId()) || !codes.add(port.getCode())) {
                throw new IllegalArgumentException("Invalid or duplicate equipment port");
            }
        }
        StringBuilder value = new StringBuilder("v1");
        for (EquipmentPort port : ports.stream().sorted(Comparator.comparing(EquipmentPort::getId)).toList()) {
            value.append('\n').append(port.getId()).append('|').append(port.getCode())
                .append('|').append(port.getDirection()).append('|').append(port.getCompatibilityKey())
                .append('|').append(port.isRequired() ? '1' : '0');
            if (value.length() > MAX_PORT_SNAPSHOT_LENGTH) {
                throw new IllegalArgumentException("Port snapshot exceeds supported length");
            }
        }
        return value.toString();
    }
}
