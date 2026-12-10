/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : GeographicMapPointService
 * @CreatedOn   : 12-10-2026
 * @UpdatedOn   : 12-10-2026
 *
 * @Type        : Class
 * @Layer       : Application Service
 * @Module      : Modules / Foundation / Reference
 * @Package     : dz.sh.hyflo.modules.foundation.reference.application.service
 *
 * @Description : Manages curated Reference locations and publishes currently eligible map points.
 */

package dz.sh.hyflo.modules.foundation.reference.application.service;

import static dz.sh.hyflo.modules.foundation.identity.application.service.PlatformAuthorizationService.MAP_PLACE_CONFIGURE;
import static dz.sh.hyflo.modules.foundation.identity.application.service.PlatformAuthorizationService.MAP_PLACE_READ;

import dz.sh.hyflo.modules.coordination.audit.application.service.MapConfigurationAuditService;
import dz.sh.hyflo.modules.coordination.audit.application.service.MapConfigurationAuditService.Operation;
import dz.sh.hyflo.modules.foundation.identity.application.service.MapConfigurationAuthorizationService;
import dz.sh.hyflo.modules.foundation.identity.application.service.MapConfigurationAuthorizationService.Actor;
import dz.sh.hyflo.modules.foundation.identity.application.service.SessionAuthenticationService.CurrentIdentity;
import dz.sh.hyflo.modules.foundation.reference.domain.model.GeographicMapPoint;
import dz.sh.hyflo.modules.foundation.reference.domain.model.Locality;
import dz.sh.hyflo.modules.foundation.reference.domain.model.Location;
import dz.sh.hyflo.modules.foundation.reference.infrastructure.persistence.repository.GeographicMapPointRepository;
import dz.sh.hyflo.modules.foundation.reference.infrastructure.persistence.repository.LocalityRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GeographicMapPointService {
    private static final int PAGE_SIZE = 50;
    private static final PageRequest LOOKAHEAD = PageRequest.of(0, PAGE_SIZE + 1);
    private final GeographicMapPointRepository points;
    private final LocalityRepository localities;
    private final EntityManager entityManager;
    private final MapConfigurationAuthorizationService authorization;
    private final MapConfigurationAuditService audit;

    public GeographicMapPointService(GeographicMapPointRepository points, LocalityRepository localities,
            EntityManager entityManager, MapConfigurationAuthorizationService authorization, MapConfigurationAuditService audit) {
        this.points = points;
        this.localities = localities;
        this.entityManager = entityManager;
        this.authorization = authorization;
        this.audit = audit;
    }

    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public AdminPage list(CurrentIdentity principal, String afterId) {
        authorization.requireRead(principal, MAP_PLACE_READ);
        var rows = points.findAdminPage(cursor(afterId), LOOKAHEAD);
        return new AdminPage(rows.stream().limit(PAGE_SIZE).map(GeographicMapPointService::adminRow).toList(), nextId(rows));
    }

    /** Call only after the shared map eligibility guard in the same read transaction. */
    @Transactional(readOnly = true, propagation = Propagation.MANDATORY)
    public PublishedPage published(String afterId, String language) {
        var rows = points.findPublishedPage(cursor(afterId), LOOKAHEAD);
        var result = rows.stream().limit(PAGE_SIZE).map(point -> new PublishedPoint(point.getId().toString(), point.getKind(),
                label(point, language), new LocationService.LocationCoordinates(point.getLocation().getLatitude(),
                point.getLocation().getLongitude()), point.getPriority())).toList();
        return new PublishedPage(result, nextId(rows));
    }

    @Transactional
    public AdminPoint create(CurrentIdentity principal, String kind, String localityId, Metadata metadata) {
        var actor = authorization.requireWrite(principal, MAP_PLACE_CONFIGURE);
        Locality locality = localityId == null ? null : eligibleLocality(decimal(localityId, false));
        var location = new Location(name(metadata.nameAr()), name(metadata.nameFr()), name(metadata.nameEn()),
                metadata.latitudeDeg(), metadata.longitudeDeg(), null, locality);
        var point = points.save(new GeographicMapPoint(kind, location, metadata.priority(), metadata.sourceReference()));
        record(actor, Operation.PLACE_CREATED, point, Map.of());
        return adminRow(point);
    }

    @Transactional
    public void amend(CurrentIdentity principal, String id, String version, Metadata metadata) {
        var actor = authorization.requireWrite(principal, MAP_PLACE_CONFIGURE);
        var point = locked(id, version);
        var before = snapshot(point);
        int previousPriority = point.getPriority();
        String previousSource = point.getSourceReference();
        point.amend(name(metadata.nameAr()), name(metadata.nameFr()), name(metadata.nameEn()),
                metadata.latitudeDeg(), metadata.longitudeDeg(), metadata.priority(), metadata.sourceReference());
        if (point.getPriority() == previousPriority && point.getSourceReference().equals(previousSource)) {
            // Locations have no version. Advance the parent even when only Location changed.
            entityManager.lock(point, LockModeType.PESSIMISTIC_FORCE_INCREMENT);
        }
        record(actor, Operation.PLACE_AMENDED, point, before);
    }

    @Transactional
    public void publish(CurrentIdentity principal, String id, String version) {
        var actor = authorization.requireWrite(principal, MAP_PLACE_CONFIGURE);
        var point = locked(id, version);
        var locality = point.getLocation().getLocality();
        if (locality != null) eligibleLocality(locality.getId());
        var before = snapshot(point);
        point.publish();
        record(actor, Operation.PLACE_PUBLISHED, point, before);
    }

    @Transactional
    public void withdraw(CurrentIdentity principal, String id, String version) {
        var actor = authorization.requireWrite(principal, MAP_PLACE_CONFIGURE);
        var point = locked(id, version);
        var before = snapshot(point);
        point.withdraw();
        record(actor, Operation.PLACE_WITHDRAWN, point, before);
    }

    private GeographicMapPoint locked(String id, String version) {
        long target = decimal(id, false);
        long expected = decimal(version, true);
        var point = points.findForUpdate(target).orElseThrow(NoSuchElementException::new);
        if (point.getVersion() != expected) throw new OptimisticLockingFailureException("Stale map publication");
        return point;
    }

    private Locality eligibleLocality(long id) {
        return localities.findEligibleForPublication(id)
                .orElseThrow(() -> new IllegalArgumentException("Locality is not eligible for public map publication"));
    }

    private void record(Actor actor, Operation operation, GeographicMapPoint point, Map<String, String> before) {
        audit.record(actor.id(), actor.username(), operation, point.getId(), before, snapshot(point));
    }

    private static AdminPoint adminRow(GeographicMapPoint point) {
        var location = point.getLocation();
        var locality = location.getLocality();
        return new AdminPoint(point.getId().toString(), point.getKind(), point.getState(), location.getNameAr(),
                location.getNameFr(), location.getNameEn(), location.getLatitude(), location.getLongitude(),
                locality == null ? null : locality.getId().toString(), point.getPriority(), point.getSourceReference(),
                Long.toString(point.getVersion()));
    }

    private static Map<String, String> snapshot(GeographicMapPoint point) {
        var row = adminRow(point);
        var fields = new HashMap<>(Map.of("kind", row.kind(), "state", row.state(),
                "latitudeDeg", Double.toString(row.latitudeDeg()), "longitudeDeg", Double.toString(row.longitudeDeg()),
                "priority", Integer.toString(row.priority()), "sourceReference", row.sourceReference()));
        fields.put("nameAr", row.nameAr());
        fields.put("nameFr", row.nameFr());
        fields.put("nameEn", row.nameEn());
        fields.put("localityId", row.localityId());
        return fields;
    }

    private static String label(GeographicMapPoint point, String language) {
        Location location = point.getLocation();
        Locality city = GeographicMapPoint.CITY.equals(point.getKind()) ? location.getLocality() : null;
        var order = new java.util.LinkedHashSet<>(List.of(language, "en", "fr", "ar"));
        for (String locale : order) {
            String localityLabel = city == null ? null : switch (locale) {
                case "fr" -> city.getNameFr();
                case "ar" -> city.getNameAr();
                default -> city.getNameEn();
            };
            if (localityLabel != null && !localityLabel.isBlank()) return localityLabel;
            String locationLabel = switch (locale) {
                case "fr" -> location.getNameFr();
                case "ar" -> location.getNameAr();
                default -> location.getNameEn();
            };
            if (locationLabel != null && !locationLabel.isBlank()) return locationLabel;
        }
        if (city != null) return city.getCode();
        throw new IllegalStateException("Published zone is missing its recorded name");
    }

    private static String name(String value) {
        return value == null || value.isBlank() ? null : value.strip();
    }

    private static long cursor(String value) {
        return value == null ? 0 : decimal(value, false);
    }

    private static long decimal(String value, boolean allowZero) {
        if (value == null || !value.matches(allowZero ? "0|[1-9][0-9]{0,18}" : "[1-9][0-9]{0,18}")) {
            throw new IllegalArgumentException("Invalid identifier or version");
        }
        return Long.parseLong(value);
    }

    private static String nextId(List<GeographicMapPoint> rows) {
        return rows.size() > PAGE_SIZE ? rows.get(PAGE_SIZE - 1).getId().toString() : null;
    }

    public record Metadata(String nameAr, String nameFr, String nameEn, Double latitudeDeg, Double longitudeDeg,
            Integer priority, String sourceReference) {}
    public record AdminPoint(String pointId, String kind, String state, String nameAr, String nameFr, String nameEn,
            double latitudeDeg, double longitudeDeg, String localityId, int priority, String sourceReference, String version) {}
    public record AdminPage(List<AdminPoint> items, String nextAfterId) {}
    public record PublishedPoint(String pointId, String kind, String label, LocationService.LocationCoordinates location, int priority) {}
    public record PublishedPage(List<PublishedPoint> items, String nextAfterId) {}
}
