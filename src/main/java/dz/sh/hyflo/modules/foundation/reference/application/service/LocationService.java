/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : LocationService
 * @CreatedOn   : 11-25-2026
 * @UpdatedOn   : 11-25-2026
 *
 * @Type        : Class
 * @Layer       : Service
 * @Module      : Modules / Foundation / Reference
 * @Package     : dz.sh.hyflo.modules.foundation.reference.application.service
 *
 * @Description : Declares the module-owned application service for Location.
 */

package dz.sh.hyflo.modules.foundation.reference.application.service;

import dz.sh.hyflo.modules.foundation.reference.domain.model.Location;
import dz.sh.hyflo.modules.foundation.reference.infrastructure.persistence.repository.LocalityRepository;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import dz.sh.hyflo.modules.foundation.reference.infrastructure.persistence.repository.LocationRepository;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

@Service
public class LocationService {

    private static final int COORDINATE_BATCH_LIMIT = 50;

    private final LocationRepository locationRepository;

    private final LocalityRepository localities;

    public LocationService(LocationRepository locationRepository, LocalityRepository localities) {
        this.localities = localities;
        this.locationRepository = locationRepository;
    }

    public Map<Long, LocationCoordinates> recordedCoordinates(Set<Long> ids) {
        if (ids.size() > COORDINATE_BATCH_LIMIT || ids.stream().anyMatch(id -> id == null || id <= 0)) {
            throw new IllegalArgumentException("Invalid location coordinate batch");
        }
        if (ids.isEmpty()) {
            return Map.of();
        }

        var coordinates = new HashMap<Long, LocationCoordinates>();
        for (var row : locationRepository.findCoordinates(ids)) {
            var latitude = row.getLatitudeDeg();
            var longitude = row.getLongitudeDeg();
            if (validDegrees(latitude, 90) && validDegrees(longitude, 180)) {
                coordinates.put(row.getId(), new LocationCoordinates(latitude, longitude));
            }
        }
        return Map.copyOf(coordinates);
    }

    private static boolean validDegrees(Double value, int limit) {
        return value != null && Double.isFinite(value) && Math.abs(value) <= limit;
    }

    public record LocationCoordinates(double latitudeDeg, double longitudeDeg) {}

    public record FacilityPoint(String nameAr, String nameFr, String nameEn, Double latitudeDeg, Double longitudeDeg,
            Double elevationM, Long localityId) {}

    @Transactional(propagation = Propagation.MANDATORY)
    public FacilityPoint facilityPoint(long id) {
        var row = locationRepository.findById(id).orElse(null);
        return row == null ? null : new FacilityPoint(row.getNameAr(), row.getNameFr(), row.getNameEn(), row.getLatitude(),
                row.getLongitude(), row.getElevation(), row.getLocality() == null ? null : row.getLocality().getId());
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public void requireShareable(long id) {
        locationRepository.lockShareable(id).orElseThrow(IllegalStateException::new);
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public long createFacilityPoint(FacilityPoint point) {
        var locality = point.localityId() == null ? null
                : localities.lockForParty(point.localityId()).orElseThrow(IllegalStateException::new);
        return locationRepository.save(new Location(point.nameAr(), point.nameFr(), point.nameEn(),
                point.latitudeDeg(), point.longitudeDeg(), point.elevationM(), locality)).getId();
    }
}
