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
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import dz.sh.hyflo.modules.engineering.assets.infrastructure.persistence.repository.FacilityProductRepository;
import dz.sh.hyflo.modules.engineering.assets.infrastructure.persistence.repository.FacilityRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

@Service
public class FacilityNetworkReadService {

    public static final int BATCH_SIZE = 250;

    private static final int MAP_PAGE_LIMIT = 50;

    private final FacilityRepository facilities;
    private final FacilityProductRepository facilityProducts;
    private final FacilityClassificationService classifications;

    public FacilityNetworkReadService(FacilityRepository facilities, FacilityProductRepository facilityProducts,
            FacilityClassificationService classifications) {
        this.facilities = facilities;
        this.facilityProducts = facilityProducts;
        this.classifications = classifications;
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

    /** Reads presentation metadata for the already eligible facilities on one shared map page. */
    public Map<String, FacilityClassificationService.Classification> recordedClassifications(Set<String> typeCodes, String language) {
        return classifications.classifications(typeCodes, language);
    }

    /** Reads product associations for the already authorized, returned company-map page only. */
    public Map<Long, Set<Long>> recordedProductIds(Set<Long> facilityIds) {
        if (facilityIds.size() > MAP_PAGE_LIMIT || facilityIds.stream().anyMatch(id -> id == null || id <= 0)) {
            throw new IllegalArgumentException("Invalid facility product batch");
        }
        if (facilityIds.isEmpty()) {
            return Map.of();
        }
        var grouped = new HashMap<Long, Set<Long>>();
        var page = PageRequest.of(0, BATCH_SIZE);
        long after = 0;
        while (true) {
            var rows = facilityProducts.findPageReferences(facilityIds, after, page);
            for (var row : rows) {
                grouped.computeIfAbsent(row.getFacilityId(), ignored -> new HashSet<>()).add(row.getProductId());
            }
            if (rows.size() < BATCH_SIZE) {
                break;
            }
            after = rows.getLast().getId();
        }
        grouped.replaceAll((id, productIds) -> Set.copyOf(productIds));
        return Map.copyOf(grouped);
    }

    public record FacilityItem(long id, String code, String label, String facilityTypeCode, Long locationId) {}
}
