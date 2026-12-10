/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : GeographicMapPoint
 * @CreatedOn   : 12-10-2026
 * @UpdatedOn   : 12-10-2026
 *
 * @Type        : Class
 * @Layer       : Model
 * @Module      : Modules / Foundation / Reference
 * @Package     : dz.sh.hyflo.modules.foundation.reference.domain.model
 *
 * @Description : Owns the curated publication state and dedicated geographic location.
 */

package dz.sh.hyflo.modules.foundation.reference.domain.model;

import jakarta.persistence.CascadeType;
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
import jakarta.persistence.Version;
import java.util.Objects;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "T_10_03_14", uniqueConstraints = {
    @UniqueConstraint(name = "T_10_03_14_UK_01", columnNames = "F_05"),
    @UniqueConstraint(name = "T_10_03_14_UK_02", columnNames = "F_06")
})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class GeographicMapPoint {
    public static final String CITY = "CITY";
    public static final String INTEREST_ZONE = "INTEREST_ZONE";
    public static final String DRAFT = "DRAFT";
    public static final String PUBLISHED = "PUBLISHED";
    public static final String WITHDRAWN = "WITHDRAWN";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "F_00")
    private Long id;

    @Column(name = "F_01", nullable = false, updatable = false, length = 16)
    private String kind;

    @Column(name = "F_02", nullable = false, length = 16)
    private String state;

    @Column(name = "F_03", nullable = false)
    private int priority;

    @Column(name = "F_04", nullable = false, length = 255)
    private String sourceReference;

    @ManyToOne(fetch = FetchType.LAZY, optional = false, cascade = CascadeType.PERSIST)
    @JoinColumn(name = "F_05", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_10_03_14_FK_01"))
    private Location location;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "F_06", referencedColumnName = "F_00", foreignKey = @ForeignKey(name = "T_10_03_14_FK_02"))
    private Locality locality;

    @Version
    @Column(name = "A_01", nullable = false)
    private long version;

    public GeographicMapPoint(String kind, Location dedicatedLocation, Integer priority, String sourceReference) {
        if (!CITY.equals(kind) && !INTEREST_ZONE.equals(kind)) {
            throw new IllegalArgumentException("Invalid geographic presentation role");
        }
        if (dedicatedLocation == null || dedicatedLocation.getId() != null || dedicatedLocation.getElevation() != null) {
            throw new IllegalArgumentException("A new dedicated geographic location is required");
        }
        if (CITY.equals(kind) && dedicatedLocation.getLocality() == null) {
            throw new IllegalArgumentException("City locality is required");
        }
        this.location = dedicatedLocation;
        this.kind = kind;
        this.state = DRAFT;
        String source = validatedSource(priority, sourceReference);
        this.priority = priority;
        this.sourceReference = source;
    }

    public void amend(String nameAr, String nameFr, String nameEn, Double latitude, Double longitude,
            Integer priority, String sourceReference) {
        requireUnpublished();
        String source = validatedSource(priority, sourceReference);
        location.updatePublicMapCoordinates(nameAr, nameFr, nameEn, latitude, longitude);
        this.priority = priority;
        this.sourceReference = source;
    }

    public void publish() {
        requireUnpublished();
        Locality recordedLocality = location.getLocality();
        if (CITY.equals(kind)) {
            locality = Objects.requireNonNull(recordedLocality);
        }
        state = PUBLISHED;
    }

    public void withdraw() {
        if (!PUBLISHED.equals(state)) throw new PublicationConflict();
        locality = null;
        state = WITHDRAWN;
    }

    private void requireUnpublished() {
        if (!DRAFT.equals(state) && !WITHDRAWN.equals(state)) throw new PublicationConflict();
    }

    private static String validatedSource(Integer priority, String sourceReference) {
        if (priority == null || priority < 0 || priority > 100 || sourceReference == null
                || sourceReference.isBlank() || sourceReference.strip().length() > 255) {
            throw new IllegalArgumentException("Invalid geographic publication metadata");
        }
        return sourceReference.strip();
    }

    public static final class PublicationConflict extends RuntimeException {}
}
