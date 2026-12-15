/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : FacilityInventoryService
 * @CreatedOn   : 12-06-2026
 * @UpdatedOn   : 12-15-2026
 *
 * @Type        : Class
 * @Layer       : Application Service
 * @Module      : Modules / Engineering / Assets
 * @Package     : dz.sh.hyflo.modules.engineering.assets.application.service
 *
 * @Description : Resolves eligible facility classifications for inventory.
 */

package dz.sh.hyflo.modules.engineering.assets.application.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import dz.sh.hyflo.modules.engineering.assets.infrastructure.persistence.repository.FacilityRepository;
import org.springframework.stereotype.Service;

@Service
public class FacilityInventoryService {

    private static final int QUERY_BATCH_SIZE = 500;

    private final FacilityRepository facilities;

    public FacilityInventoryService(FacilityRepository facilities) {
        this.facilities = facilities;
    }

    public Map<Long, InventoryClassification> currentClassifications(Set<Long> facilityIds, Set<Long> eligibleOwners, LocalDate date) {
        var ids = new ArrayList<>(facilityIds);
        Map<Long, InventoryClassification> classifications = new HashMap<>();
        for (int offset = 0; offset < ids.size(); offset += QUERY_BATCH_SIZE) {
            var batch = ids.subList(offset, Math.min(offset + QUERY_BATCH_SIZE, ids.size()));
            var rows = facilities.findInventoryReferences(batch);
            if (rows.size() != batch.size()) {
                throw new IllegalStateException("Incomplete inventory facility references");
            }
            for (var row : rows) {
                if (eligibleOwners.contains(row.getOwnerId()) && current(row.getRetirementDate(), date)
                        && current(row.getDecommissioningDate(), date)) {
                    boolean classified = Boolean.TRUE.equals(row.getTypeActive())
                            && row.getCategoryCode() != null && Boolean.TRUE.equals(row.getCategoryActive());
                    boolean station = classified && "TRANSPORT".equals(row.getCategoryCode())
                            && Boolean.TRUE.equals(row.getStation());
                    boolean terminal = classified && Boolean.TRUE.equals(row.getTerminal());
                    classifications.put(row.getId(), new InventoryClassification(station, terminal));
                }
            }
        }
        return classifications;
    }

    public long countCurrentCompanyStations(Set<Long> eligibleOwners, LocalDate date) {
        return eligibleOwners.isEmpty() ? 0 : facilities.countCurrentCompanyStations(eligibleOwners, date);
    }

    public record InventoryClassification(boolean station, boolean terminal) {}

    private static boolean current(LocalDate end, LocalDate date) {
        return end == null || end.isAfter(date);
    }
}
