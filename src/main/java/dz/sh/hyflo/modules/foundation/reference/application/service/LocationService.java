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

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import dz.sh.hyflo.modules.foundation.reference.infrastructure.persistence.repository.LocationRepository;
import org.springframework.stereotype.Service;

@Service
public class LocationService {

    private static final int COORDINATE_BATCH_LIMIT = 50;

    private final LocationRepository locationRepository;

    public LocationService(LocationRepository locationRepository) {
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
}
