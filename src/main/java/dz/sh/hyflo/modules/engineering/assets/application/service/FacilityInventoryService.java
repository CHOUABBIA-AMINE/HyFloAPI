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
    private static final String PUMPING_STATION = "PS";
    private static final String COMPRESSION_STATION = "CS";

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
                    classifications.put(row.getId(), new InventoryClassification(station, terminal, row.getTypeCode()));
                }
            }
        }
        return classifications;
    }

    public StationTotals countCurrentCompanyStations(Set<Long> eligibleOwners, LocalDate date) {
        long pumping = 0;
        long compression = 0;
        if (!eligibleOwners.isEmpty()) {
            for (var row : facilities.countCurrentCompanyStationsByType(eligibleOwners, date)) {
                if (PUMPING_STATION.equals(row.getTypeCode())) pumping += row.getTotal();
                if (COMPRESSION_STATION.equals(row.getTypeCode())) compression += row.getTotal();
            }
        }
        return new StationTotals(pumping, compression);
    }

    public record StationTotals(long pumpingStations, long compressionStations) {
        public long stations() { return pumpingStations + compressionStations; }
    }

    public record InventoryClassification(boolean station, boolean terminal, String typeCode) {
        public boolean pumpingStation() { return station && PUMPING_STATION.equals(typeCode); }
        public boolean compressionStation() { return station && COMPRESSION_STATION.equals(typeCode); }
    }

    private static boolean current(LocalDate end, LocalDate date) {
        return end == null || end.isAfter(date);
    }
}
