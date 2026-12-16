/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : FacilityClassificationService
 * @CreatedOn   : 12-10-2026
 * @UpdatedOn   : 12-16-2026
 *
 * @Type        : Class
 * @Layer       : Application Service
 * @Module      : Modules / Engineering / Assets
 * @Package     : dz.sh.hyflo.modules.engineering.assets.application.service
 *
 * @Description : Manages facility claims and resolves bounded display classifications.
 */

package dz.sh.hyflo.modules.engineering.assets.application.service;

import static dz.sh.hyflo.modules.foundation.identity.application.service.PlatformAuthorizationService.FACILITY_CLASSIFICATION_CONFIGURE;
import static dz.sh.hyflo.modules.foundation.identity.application.service.PlatformAuthorizationService.FACILITY_CLASSIFICATION_READ;

import dz.sh.hyflo.modules.coordination.audit.application.service.MapConfigurationAuditService;
import dz.sh.hyflo.modules.coordination.audit.application.service.MapConfigurationAuditService.Operation;
import dz.sh.hyflo.modules.engineering.assets.domain.model.FacilityCategory;
import dz.sh.hyflo.modules.engineering.assets.domain.model.FacilityType;
import dz.sh.hyflo.modules.engineering.assets.infrastructure.persistence.repository.FacilityCategoryRepository;
import dz.sh.hyflo.modules.engineering.assets.infrastructure.persistence.repository.FacilityTypeRepository;
import dz.sh.hyflo.modules.foundation.identity.application.service.MapConfigurationAuthorizationService;
import dz.sh.hyflo.modules.foundation.identity.application.service.SessionAuthenticationService.CurrentIdentity;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.function.Function;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FacilityClassificationService {
    private static final int PAGE_SIZE = 50;
    private static final PageRequest LOOKAHEAD = PageRequest.of(0, PAGE_SIZE + 1);
    private final FacilityCategoryRepository categories;
    private final FacilityTypeRepository types;
    private final MapConfigurationAuthorizationService authorization;
    private final MapConfigurationAuditService audit;

    public FacilityClassificationService(FacilityCategoryRepository categories, FacilityTypeRepository types,
            MapConfigurationAuthorizationService authorization, MapConfigurationAuditService audit) {
        this.categories = categories;
        this.types = types;
        this.authorization = authorization;
        this.audit = audit;
    }

    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public Page<CategoryRow> categories(CurrentIdentity principal, String afterId) {
        authorization.requireRead(principal, FACILITY_CLASSIFICATION_READ);
        return page(categories.findByIdGreaterThanOrderByIdAsc(cursor(afterId), LOOKAHEAD),
                FacilityClassificationService::categoryRow, FacilityCategory::getId);
    }

    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public Page<TypeRow> types(CurrentIdentity principal, String afterId) {
        authorization.requireRead(principal, FACILITY_CLASSIFICATION_READ);
        return page(types.findClassificationPage(cursor(afterId), LOOKAHEAD),
                FacilityClassificationService::typeRow, FacilityType::getId);
    }

    @Transactional
    public CategoryRow create(CurrentIdentity principal, String code, String nameAr, String nameFr, String nameEn) {
        var actor = authorization.requireWrite(principal, FACILITY_CLASSIFICATION_CONFIGURE);
        var category = categories.save(new FacilityCategory(code, nameAr, nameFr, nameEn));
        var evidence = new HashMap<>(Map.of("code", category.getCode(), "active", "true"));
        evidence.put("nameAr", category.getNameAr());
        evidence.put("nameFr", category.getNameFr());
        evidence.put("nameEn", category.getNameEn());
        audit.record(actor.id(), actor.username(), Operation.CATEGORY_CREATED, category.getId(), Map.of(), evidence);
        return categoryRow(category);
    }

    @Transactional
    public void assign(CurrentIdentity principal, String typeId, String categoryId, Boolean station, Boolean terminal,
            String markerKind, String expectedVersion) {
        var actor = authorization.requireWrite(principal, FACILITY_CLASSIFICATION_CONFIGURE);
        long id = decimal(typeId, false);
        long version = decimal(expectedVersion, true);
        Long selection = categoryId == null ? null : decimal(categoryId, false);
        if (station == null) throw new IllegalArgumentException("A station flag is required");
        var type = types.findForClassification(id).orElseThrow(NoSuchElementException::new);
        if (type.getVersion() != version) throw new OptimisticLockingFailureException("Stale classification");
        var category = selection == null ? null : categories.findForAssignment(selection).orElseThrow(NoSuchElementException::new);
        var before = assignment(type);
        if (category == null && Boolean.TRUE.equals(terminal)) {
            throw new IllegalArgumentException("A terminal designation requires a category");
        }
        boolean designatedTerminal = category != null && (terminal == null ? type.isTerminal() : terminal);
        type.classify(category, station, designatedTerminal, markerKind);
        audit.record(actor.id(), actor.username(), category == null ? Operation.TYPE_UNCLASSIFIED : Operation.TYPE_CLASSIFIED,
                id, before, assignment(type));
    }

    Map<String, Classification> classifications(Set<String> codes, String language) {
        if (codes.size() > PAGE_SIZE) throw new IllegalArgumentException("Too many facility types");
        if (codes.isEmpty()) return Map.of();
        var result = new HashMap<String, Classification>();
        for (var type : types.findClassifications(codes)) {
            var category = type.getFacilityCategory();
            String label = label(language, type.getNameEn(), type.getNameFr(), type.getNameAr(), type.getCode());
            if (category == null || !category.isActive() || !type.isActive()) {
                result.put(type.getCode(), Classification.unclassified(label, activeSymbolRef(type)));
                continue;
            }
            String categoryLabel = label(language, category.getNameEn(), category.getNameFr(), category.getNameAr(), category.getCode());
            boolean station = type.isStation() && "TRANSPORT".equals(category.getCode());
            String marker = type.getMarkerKind();
            if (marker == null || !Set.of("compressor", "pump", "station", "terminal", "other").contains(marker)) marker = "other";
            result.put(type.getCode(), new Classification(label, new CategoryLabel(category.getCode(), categoryLabel), station, type.isTerminal(), marker, activeSymbolRef(type)));
        }
        return result;
    }

    private static String label(String language, String en, String fr, String ar, String fallback) {
        String requested = switch (language) {
            case "fr" -> fr;
            case "ar" -> ar;
            default -> en;
        };
        for (String candidate : new String[] {requested, en, fr, ar}) {
            if (candidate != null && !candidate.isBlank()) return candidate;
        }
        return fallback;
    }

    private static Map<String, String> assignment(FacilityType type) {
        var fields = new HashMap<String, String>();
        var category = type.getFacilityCategory();
        fields.put("category", category == null ? null : category.getCode());
        fields.put("station", Boolean.toString(type.isStation()));
        fields.put("terminal", Boolean.toString(type.isTerminal()));
        fields.put("markerKind", type.getMarkerKind());
        return fields;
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

    private static <E, R> Page<R> page(List<E> rows, Function<E, R> toRow, Function<E, Long> id) {
        String next = rows.size() > PAGE_SIZE ? id.apply(rows.get(PAGE_SIZE - 1)).toString() : null;
        return new Page<>(rows.stream().limit(PAGE_SIZE).map(toRow).toList(), next);
    }

    private static CategoryRow categoryRow(FacilityCategory category) {
        return new CategoryRow(category.getId().toString(), category.getCode(), category.getNameAr(),
                category.getNameFr(), category.getNameEn(), category.isActive());
    }

    static TypeRow typeRow(FacilityType type) {
        var category = type.getFacilityCategory();
        return new TypeRow(type.getId().toString(), type.getCode(), type.getNameAr(), type.getNameFr(), type.getNameEn(),
                type.isActive(), category == null ? null : category.getId().toString(),
                type.isStation(), type.isTerminal(), type.getMarkerKind(), Long.toString(type.getVersion()), recordedSymbolRef(type));
    }

    public record Page<T>(List<T> items, String nextAfterId) {}
    public record CategoryRow(String categoryId, String code, String nameAr, String nameFr, String nameEn, boolean active) {}
    public record TypeRow(String typeId, String code, String nameAr, String nameFr, String nameEn, boolean active,
            String categoryId, boolean station, boolean terminal, String markerKind, String version, SymbolRef graphicalSymbolRef) {}
    public record CategoryLabel(String code, String label) {}
    public record SymbolRef(String symbolId, String version) {}

    static SymbolRef activeSymbolRef(FacilityType type) {
        var symbol = type.getGraphicalSymbol();
        return type.isActive() && symbol != null && symbol.isActive() ? recordedSymbolRef(type) : null;
    }

    private static SymbolRef recordedSymbolRef(FacilityType type) {
        var symbol = type.getGraphicalSymbol();
        return symbol == null ? null : new SymbolRef(symbol.getId().toString(), Long.toString(symbol.getVersion()));
    }

    Map<String, SymbolRef> symbolRefs(Set<String> codes) {
        if (codes.size() > PAGE_SIZE) throw new IllegalArgumentException("Too many facility types");
        if (codes.isEmpty()) return Map.of();
        var refs = new HashMap<String, SymbolRef>();
        for (var ref : types.findActiveSymbolReferences(codes)) {
            refs.put(ref.getTypeCode(), new SymbolRef(ref.getSymbolId().toString(), Long.toString(ref.getSymbolVersion())));
        }
        return refs;
    }

    public record Classification(String typeLabel, CategoryLabel category, boolean station, boolean terminal, String markerKind,
            SymbolRef graphicalSymbolRef) {
        public static Classification unclassified(String label) {
            return unclassified(label, null);
        }
        static Classification unclassified(String label, SymbolRef ref) {
            return new Classification(label, null, false, false, "other", ref);
        }
    }
}
