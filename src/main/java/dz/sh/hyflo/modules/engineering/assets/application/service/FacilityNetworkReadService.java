/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : FacilityNetworkReadService
 * @CreatedOn   : 12-06-2026
 * @UpdatedOn   : 12-06-2026
 *
 * @Type        : Class
 * @Layer       : Application Service
 * @Module      : Modules / Engineering / Assets
 * @Package     : dz.sh.hyflo.modules.engineering.assets.application.service
 *
 * @Description : Reads current facilities eligible for a Network scope.
 */

package dz.sh.hyflo.modules.engineering.assets.application.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import dz.sh.hyflo.modules.engineering.assets.infrastructure.persistence.repository.FacilityRepository;
import org.springframework.stereotype.Service;

@Service
public class FacilityNetworkReadService {

    public static final int BATCH_SIZE = 250;

    private final FacilityRepository facilities;

    public FacilityNetworkReadService(FacilityRepository facilities) {
        this.facilities = facilities;
    }

    public List<FacilityItem> currentFacilities(List<Long> ids, Set<Long> owners, LocalDate date) {
        if (ids.size() > BATCH_SIZE) {
            throw new IllegalArgumentException("Too many facility IDs in one batch");
        }
        if (ids.isEmpty() || owners.isEmpty()) {
            return List.of();
        }
        return facilities.findCurrentNetworkFacilities(ids, owners, date).stream()
                .map(row -> new FacilityItem(row.getId(), row.getCode(), row.getLabel(), row.getTypeCode(),
                        row.getLocationId()))
                .toList();
    }

    public record FacilityItem(long id, String code, String label, String facilityTypeCode, Long locationId) {}
}
