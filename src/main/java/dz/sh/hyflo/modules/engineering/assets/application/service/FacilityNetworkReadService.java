/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : FacilityNetworkReadService
 * @CreatedOn   : 12-06-2026
 * @UpdatedOn   : 12-16-2026
 *
 * @Type        : Class
 * @Layer       : Application Service
 * @Module      : Modules / Engineering / Assets
 * @Package     : dz.sh.hyflo.modules.engineering.assets.application.service
 *
 * @Description : Reads current facilities eligible for a Network scope.
 */

package dz.sh.hyflo.modules.engineering.assets.application.service;

import dz.sh.hyflo.modules.engineering.assets.infrastructure.persistence.repository.EquipmentInstallationRepository;
import dz.sh.hyflo.modules.engineering.assets.application.service.FacilityClassificationService.SymbolRef;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.function.Function;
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
    private final EquipmentInstallationRepository installations;

    public FacilityNetworkReadService(FacilityRepository facilities, FacilityProductRepository facilityProducts,
            FacilityClassificationService classifications, EquipmentInstallationRepository installations) {
        this.facilities = facilities;
        this.facilityProducts = facilityProducts;
        this.classifications = classifications;
        this.installations = installations;
    }

    public List<FacilityItem> currentFacilities(List<Long> ids, Set<Long> owners, LocalDate date) {
        if (ids.size() > BATCH_SIZE) {
            throw new IllegalArgumentException("Too many facility IDs in one batch");
        }
        if (ids.isEmpty() || owners.isEmpty()) {
            return List.of();
        }
        return enrich(facilities.findCurrentNetworkFacilities(ids, owners, date).stream()
                .map(row -> new FacilityItem(row.getId(), row.getCode(), row.getLabel(), row.getTypeCode(),
                        row.getLocationId(), null))
                .toList());
    }

    /** Reads one current company facility page for owner IDs resolved by the authorized caller. */
    public FacilityPage currentCompanyMapFacilities(Set<Long> owners, LocalDate date, long afterId) {
        if (afterId < 0) throw new IllegalArgumentException("Invalid cursor");
        if (owners.isEmpty()) return new FacilityPage(List.of(), null);
        var rows = facilities.findCurrentCompanyMapFacilities(owners, date, afterId,
                PageRequest.of(0, MAP_PAGE_LIMIT + 1));
        var items = enrich(rows.stream().limit(MAP_PAGE_LIMIT)
                .map(row -> new FacilityItem(row.getId(), row.getCode(), row.getLabel(), row.getTypeCode(),
                        row.getLocationId(), null))
                .toList());
        Long next = rows.size() > MAP_PAGE_LIMIT ? items.getLast().id() : null;
        return new FacilityPage(items, next);
    }

    private List<FacilityItem> enrich(List<FacilityItem> items) {
        var codes = items.stream().map(FacilityItem::facilityTypeCode).distinct().sorted().toList();
        var refs = new HashMap<String, SymbolRef>();
        for (int start = 0; start < codes.size(); start += MAP_PAGE_LIMIT) {
            refs.putAll(classifications.symbolRefs(Set.copyOf(codes.subList(start, Math.min(start + MAP_PAGE_LIMIT, codes.size())))));
        }
        return items.stream().map(item -> new FacilityItem(item.id(), item.code(), item.label(),
                item.facilityTypeCode(), item.locationId(), refs.get(item.facilityTypeCode()))).toList();
    }

    public record FacilityPage(List<FacilityItem> items, Long nextAfterId) {}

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

    public record FacilityItem(long id, String code, String label, String facilityTypeCode, Long locationId, SymbolRef graphicalSymbolRef) {}

    public FacilityInformation workspaceInformation(long id, Set<Long> owners, LocalDate date, String language) {
        var row = facilities.findCurrentWorkspaceFacility(id, owners, date)
                .orElseThrow(() -> new IllegalStateException("Admitted facility is unavailable"));
        var type = row.getFacilityType();
        var status = row.getAssetStatus();
        var classification = classifications.classifications(Set.of(type.getCode()), language).get(type.getCode());
        if (classification == null) throw new IllegalStateException("Admitted facility type is unavailable");
        return new FacilityInformation(classification,
                CatalogLabel.localized(status.getCode(), status.getNameEn(), status.getNameFr(), status.getNameAr(), language),
                row.getNominalCapacity(), row.getInstallationDate(), row.getCommissioningDate());
    }

    public Composition workspaceComposition(long id, Set<Long> owners, LocalDate date, String language,
            long afterFacility, long afterInstallation) {
        var page = PageRequest.of(0, MAP_PAGE_LIMIT + 1);
        var children = facilities.findCurrentChildren(id, owners, date, afterFacility, page);
        var equipment = installations.findCurrentFacilityInstallations(id, owners, date, afterInstallation, page);
        return new Composition(slice(children, row -> {
            var type = row.getFacilityType();
            var status = row.getAssetStatus();
            return new Child("facility:" + row.getId(), row.getCode(), row.getName(),
                    CatalogLabel.localized(type.getCode(), type.getNameEn(), type.getNameFr(), type.getNameAr(), language),
                    CatalogLabel.localized(status.getCode(), status.getNameEn(), status.getNameFr(), status.getNameAr(), language),
                    FacilityClassificationService.activeSymbolRef(type));
        }, row -> row.getId()), slice(equipment, row -> {
            var item = row.getEquipment();
            var model = item.getEquipmentModel();
            var type = model.getEquipmentType();
            var status = item.getAssetStatus();
            return new Installation(row.getId().toString(), item.getId().toString(), item.getCode(), item.getName(),
                    CatalogLabel.localized(type.getCode(), type.getNameEn(), type.getNameFr(), type.getNameAr(), language),
                    model.getCode(), model.getName(),
                    CatalogLabel.localized(status.getCode(), status.getNameEn(), status.getNameFr(), status.getNameAr(), language),
                    row.getInstallationDate(), row.getCommissioningDate());
        }, row -> row.getId()));
    }

    private static <E, R> Page<R> slice(List<E> rows, Function<E, R> project, Function<E, Long> id) {
        String next = rows.size() > MAP_PAGE_LIMIT ? id.apply(rows.get(MAP_PAGE_LIMIT - 1)).toString() : null;
        return new Page<>(rows.stream().limit(MAP_PAGE_LIMIT).map(project).toList(), next);
    }

    public record CatalogLabel(String code, String label) {
        public static CatalogLabel localized(String code, String en, String fr, String ar, String language) {
            String requested = switch (language) { case "fr" -> fr; case "ar" -> ar; default -> en; };
            for (var name : new String[] {requested, en, fr, ar}) {
                if (name != null && !name.isBlank()) return new CatalogLabel(code, name);
            }
            return new CatalogLabel(code, code);
        }
    }
    public record FacilityInformation(FacilityClassificationService.Classification classification, CatalogLabel assetStatus,
            BigDecimal nominalCapacity, LocalDate installationDate, LocalDate commissioningDate) {}
    public record Page<T>(List<T> items, String nextAfterId) {}
    public record Child(String assetId, String code, String label, CatalogLabel facilityType, CatalogLabel assetStatus, SymbolRef graphicalSymbolRef) {}
    public record Installation(String installationId, String equipmentId, String code, String label, CatalogLabel equipmentType,
            String modelCode, String modelLabel, CatalogLabel assetStatus, LocalDate installationDate, LocalDate commissioningDate) {}
    public record Composition(Page<Child> children, Page<Installation> equipment) {}

}
