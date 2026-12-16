/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : GraphicalSymbolService
 * @CreatedOn   : 12-16-2026
 * @UpdatedOn   : 12-16-2026
 *
 * @Type        : Class
 * @Layer       : Application Service
 * @Module      : Modules / Engineering / Assets
 * @Package     : dz.sh.hyflo.modules.engineering.assets.application.service
 *
 * @Description : Coordinates authorized catalog commands and bounded safe reads.
 */

package dz.sh.hyflo.modules.engineering.assets.application.service;

import static dz.sh.hyflo.modules.foundation.identity.application.service.PlatformAuthorizationService.*;

import dz.sh.hyflo.modules.coordination.audit.application.service.MapConfigurationAuditService;
import dz.sh.hyflo.modules.coordination.audit.application.service.MapConfigurationAuditService.Operation;
import dz.sh.hyflo.modules.engineering.assets.domain.model.GraphicalSymbol;
import dz.sh.hyflo.modules.engineering.assets.domain.model.FacilityType;
import dz.sh.hyflo.modules.engineering.assets.infrastructure.persistence.repository.GraphicalSymbolRepository;
import dz.sh.hyflo.modules.engineering.assets.infrastructure.persistence.repository.FacilityTypeRepository;
import dz.sh.hyflo.modules.foundation.identity.application.service.MapConfigurationAuthorizationService;
import dz.sh.hyflo.modules.foundation.identity.application.service.SessionAuthenticationService.CurrentIdentity;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GraphicalSymbolService {
    private static final int PAGE_SIZE = 50;
    private static final PageRequest LOOKAHEAD = PageRequest.of(0, PAGE_SIZE + 1);
    private final GraphicalSymbolRepository symbols;
    private final FacilityTypeRepository types;
    private final MapConfigurationAuthorizationService authorization;
    private final MapConfigurationAuditService audit;

    public GraphicalSymbolService(GraphicalSymbolRepository symbols, FacilityTypeRepository types,
            MapConfigurationAuthorizationService authorization, MapConfigurationAuditService audit) {
        this.symbols = symbols;
        this.types = types;
        this.authorization = authorization;
        this.audit = audit;
    }

    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public Page visual(CurrentIdentity principal, String afterId) {
        authorization.requireVisualization(principal);
        return page(symbols.findByActiveTrueAndIdGreaterThanOrderByIdAsc(cursor(afterId), LOOKAHEAD), false);
    }

    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public Page administrative(CurrentIdentity principal, String afterId) {
        authorization.requireRead(principal, GRAPHICAL_SYMBOL_READ);
        return page(symbols.findByIdGreaterThanOrderByIdAsc(cursor(afterId), LOOKAHEAD), true);
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public Row create(CurrentIdentity principal, String code, String ar, String fr, String en, String svg) {
        var actor = authorization.requireWrite(principal, GRAPHICAL_SYMBOL_CONFIGURE);
        var symbol = symbols.saveAndFlush(new GraphicalSymbol(code, ar, fr, en, SvgSymbolValidator.canonicalize(svg)));
        audit.record(actor.id(), actor.username(), Operation.SYMBOL_CREATED, symbol.getId(), Map.of(), evidence(symbol));
        return row(symbol, 0L);
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public Row amend(CurrentIdentity principal, String symbolId, String expectedVersion, String ar, String fr, String en, String svg) {
        var actor = authorization.requireWrite(principal, GRAPHICAL_SYMBOL_CONFIGURE);
        var symbol = lock(symbolId);
        checkVersion(symbol.getVersion(), expectedVersion);
        String canonical = SvgSymbolValidator.canonicalize(svg);
        if (!symbol.isActive() || symbol.sameDefinition(ar, fr, en, canonical)) throw conflict();
        var before = evidence(symbol);
        symbol.amend(ar, fr, en, canonical);
        symbols.flush();
        audit.record(actor.id(), actor.username(), Operation.SYMBOL_AMENDED, symbol.getId(), before, evidence(symbol));
        return row(symbol, referenceCount(symbol.getId()));
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public Row retire(CurrentIdentity principal, String symbolId, String expectedVersion) {
        var actor = authorization.requireWrite(principal, GRAPHICAL_SYMBOL_CONFIGURE);
        var symbol = lock(symbolId);
        checkVersion(symbol.getVersion(), expectedVersion);
        if (!symbol.isActive() || types.existsByGraphicalSymbol_Id(symbol.getId())) throw conflict();
        var before = evidence(symbol);
        symbol.retire();
        symbols.flush();
        audit.record(actor.id(), actor.username(), Operation.SYMBOL_RETIRED, symbol.getId(), before, evidence(symbol));
        return row(symbol, 0L);
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public FacilityClassificationService.TypeRow createType(CurrentIdentity principal, String code, String ar, String fr,
            String en, String symbolId) {
        var actor = authorization.requireWrite(principal, FACILITY_TYPE_CREATE);
        var symbol = activeSymbol(symbolId);
        var type = new FacilityType(code, ar, fr, en, true);
        type.assignGraphicalSymbol(symbol);
        types.saveAndFlush(type);
        audit.record(actor.id(), actor.username(), Operation.TYPE_CREATED, type.getId(), Map.of(), typeEvidence(type));
        return FacilityClassificationService.typeRow(type);
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public FacilityClassificationService.TypeRow assign(CurrentIdentity principal, String typeId, String symbolId,
            String expectedVersion) {
        var actor = authorization.requireWrite(principal, GRAPHICAL_SYMBOL_CONFIGURE);
        var symbol = activeSymbol(symbolId);
        var type = types.findForClassification(decimal(typeId, false)).orElseThrow(NoSuchElementException::new);
        checkVersion(type.getVersion(), expectedVersion);
        if (!type.isActive() || Objects.equals(id(type.getGraphicalSymbol()), id(symbol))) throw conflict();
        var before = typeEvidence(type);
        type.assignGraphicalSymbol(symbol);
        types.flush();
        audit.record(actor.id(), actor.username(), symbol == null ? Operation.TYPE_SYMBOL_CLEARED : Operation.TYPE_SYMBOL_ASSIGNED,
                type.getId(), before, typeEvidence(type));
        return FacilityClassificationService.typeRow(type);
    }

    private GraphicalSymbol lock(String id) {
        return symbols.findForUpdate(decimal(id, false)).orElseThrow(NoSuchElementException::new);
    }

    private GraphicalSymbol activeSymbol(String id) {
        if (id == null) return null;
        var symbol = lock(id);
        if (!symbol.isActive()) throw conflict();
        safeContent(symbol);
        return symbol;
    }

    private Page page(List<GraphicalSymbol> rows, boolean administrative) {
        var admitted = rows.stream().limit(PAGE_SIZE).toList();
        var counts = new HashMap<Long, Long>();
        if (administrative && !admitted.isEmpty()) {
            for (var count : types.countSymbolReferences(admitted.stream().map(GraphicalSymbol::getId).toList())) {
                counts.put(count.getSymbolId(), count.getReferenceCount());
            }
        }
        String next = rows.size() > PAGE_SIZE ? admitted.getLast().getId().toString() : null;
        return new Page(admitted.stream().map(s -> row(s, administrative ? counts.getOrDefault(s.getId(), 0L) : null)).toList(), next);
    }

    private long referenceCount(long symbolId) {
        return types.countSymbolReferences(List.of(symbolId)).stream().findFirst().map(FacilityTypeRepository.SymbolCount::getReferenceCount).orElse(0L);
    }

    private static Row row(GraphicalSymbol symbol, Long references) {
        return new Row(symbol.getId().toString(), symbol.getCode(), symbol.getNameAr(), symbol.getNameFr(),
                symbol.getNameEn(), safeContent(symbol), symbol.isActive(), Long.toString(symbol.getVersion()), references);
    }

    private static String safeContent(GraphicalSymbol symbol) {
        try {
            String stored = symbol.getSvgContent();
            String canonical = SvgSymbolValidator.canonicalize(stored);
            if (!canonical.equals(stored)) throw new IllegalStateException("Stored graphical symbol is not canonical");
            return canonical;
        } catch (IllegalArgumentException invalid) {
            throw new IllegalStateException("Stored graphical symbol is unavailable");
        }
    }

    private static Map<String, String> evidence(GraphicalSymbol symbol) {
        var result = new HashMap<String, String>();
        result.put("code", symbol.getCode());
        result.put("nameAr", symbol.getNameAr());
        result.put("nameFr", symbol.getNameFr());
        result.put("nameEn", symbol.getNameEn());
        result.put("active", Boolean.toString(symbol.isActive()));
        result.put("version", Long.toString(symbol.getVersion()));
        try {
            result.put("svgSha256", HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                    .digest(safeContent(symbol).getBytes(StandardCharsets.UTF_8))));
        } catch (NoSuchAlgorithmException impossible) {
            throw new IllegalStateException("SHA-256 unavailable");
        }
        return result;
    }

    private static Map<String, String> typeEvidence(FacilityType type) {
        var result = new HashMap<String, String>();
        result.put("code", type.getCode());
        result.put("nameAr", type.getNameAr());
        result.put("nameFr", type.getNameFr());
        result.put("nameEn", type.getNameEn());
        result.put("active", Boolean.toString(type.isActive()));
        result.put("version", Long.toString(type.getVersion()));
        var symbol = type.getGraphicalSymbol();
        result.put("graphicalSymbolId", symbol == null ? null : symbol.getId().toString());
        result.put("graphicalSymbolVersion", symbol == null ? null : Long.toString(symbol.getVersion()));
        return result;
    }

    private static Long id(GraphicalSymbol symbol) { return symbol == null ? null : symbol.getId(); }
    private static long cursor(String value) { return value == null ? 0 : decimal(value, false); }

    private static long decimal(String value, boolean allowZero) {
        if (value == null || !value.matches(allowZero ? "0|[1-9][0-9]{0,18}" : "[1-9][0-9]{0,18}")) {
            throw new IllegalArgumentException("Invalid identifier or version");
        }
        return Long.parseLong(value);
    }

    private static void checkVersion(long actual, String expected) {
        if (actual != decimal(expected, true)) throw conflict();
    }

    private static OptimisticLockingFailureException conflict() {
        return new OptimisticLockingFailureException("Graphical symbol configuration conflict");
    }

    public record Row(String symbolId, String code, String nameAr, String nameFr, String nameEn, String svgContent,
            boolean active, String version, Long referencingTypeCount) {}
    public record Page(List<Row> items, String nextAfterId) {}
}
