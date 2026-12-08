/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : OperatingScopeQueryService
 * @CreatedOn   : 12-05-2026
 * @UpdatedOn   : 12-05-2026
 *
 * @Type        : Class
 * @Layer       : Application Service
 * @Module      : Modules / Foundation / Identity
 * @Package     : dz.sh.hyflo.modules.foundation.identity.application.service
 *
 * @Description : Resolves live owner scope authority for the caller.
 */

package dz.sh.hyflo.modules.foundation.identity.application.service;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import dz.sh.hyflo.modules.foundation.identity.application.service.SessionAuthenticationService.CurrentIdentity;
import dz.sh.hyflo.modules.foundation.organization.application.service.OrganizationUnitScopeService;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OperatingScopeQueryService {
    public static final String READ = "operating-scope.read";
    private static final String PREFIX = "pipeline-system:";
    private static final int PAGE_SIZE = 100;

    private final EffectiveAuthorizationService authorization;
    private final OrganizationUnitScopeService organization;
    private final ScopeDirectory topology;

    public OperatingScopeQueryService(EffectiveAuthorizationService authorization,
            OrganizationUnitScopeService organization, ScopeDirectory topology) {
        this.authorization = authorization;
        this.organization = organization;
        this.topology = topology;
    }

    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public Page list(CurrentIdentity principal, long afterId) {
        Instant now = Instant.now();
        var owners = authorizedOwners(principal, now);
        var systems = new java.util.TreeMap<Long, SystemScope>();
        topology.listForOwners(owners.keySet(), date(now), afterId, PAGE_SIZE + 1)
                .forEach(system -> systems.put(system.id(), system));
        var restricted = new HashMap<Long, Set<Long>>();
        for (var scope : authorization.restrictedSystems(principal, now)) {
            if (scope.systemId() > afterId)
                restricted.computeIfAbsent(scope.companyId(), key -> new java.util.HashSet<>()).add(scope.systemId());
        }
        for (var entry : restricted.entrySet()) {
            var eligible = organization.eligibleOperatingOwnerIds(entry.getKey(), date(now));
            topology.listRestricted(eligible, entry.getValue(), date(now), afterId, PAGE_SIZE + 1)
                    .forEach(system -> systems.put(system.id(), system));
        }
        var ordered = systems.values().stream().limit(PAGE_SIZE + 1).toList();
        var items = ordered.stream().limit(PAGE_SIZE)
                .map(system -> new Item(PREFIX + system.id(), system.label())).toList();
        String next = ordered.size() > PAGE_SIZE ? Long.toString(ordered.get(PAGE_SIZE - 1).id()) : null;
        return new Page(items, next);
    }

    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public CompanyPage listCompanies(CurrentIdentity principal, long afterId) {
        Instant now = Instant.now();
        var items = new java.util.ArrayList<CompanyItem>();
        for (long company : authorization.companiesWithPermission(principal, READ, now).stream().sorted().toList()) {
            if (company <= afterId) continue;
            var capabilities = authorization.companyCapabilities(principal, company, now);
            if (!capabilities.any()) continue;
            organization.eligibleCompanyLabel(company, date(now)).ifPresent(label ->
                    items.add(new CompanyItem("company:" + company, label, capabilities.network(), capabilities.overviewInventory())));
            if (items.size() > PAGE_SIZE) break;
        }
        String next = items.size() > PAGE_SIZE ? items.get(PAGE_SIZE - 1).scopeId().substring("company:".length()) : null;
        return new CompanyPage(items.stream().limit(PAGE_SIZE).toList(), next);
    }

    /** Company read guard for the later aggregation stages. No system selector is accepted here. */
    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public long requireCompanyScope(CurrentIdentity principal, String scopeId, String permission) {
        long company = selectorId(scopeId, "company:");
        var capabilities = authorization.companyCapabilities(principal, company, Instant.now());
        if (!(CapabilityManifest.NETWORK_READ.equals(permission) && capabilities.network()
                || CapabilityManifest.OVERVIEW_INVENTORY_READ.equals(permission) && capabilities.overviewInventory()))
            throw denied();
        return company;
    }

    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public AuthorizedScope requireScope(CurrentIdentity principal, String scopeId) {
        return resolveSystem(principal, scopeId, READ);
    }

    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public AuthorizedScope requireScope(CurrentIdentity principal, String scopeId, String permission) {
        if (!EffectiveAuthorizationService.systemPermission(permission)) throw denied();
        return resolveSystem(principal, scopeId, permission);
    }

    private AuthorizedScope resolveSystem(CurrentIdentity principal, String scopeId, String permission) {
        Instant now = Instant.now();
        long id = selectorId(scopeId, PREFIX);
        Set<Long> candidates = new java.util.TreeSet<>(authorization.companiesWithPermission(principal, READ, now));
        authorization.restrictedSystems(principal, now).stream().filter(s -> s.systemId() == id)
                .map(EffectiveAuthorizationService.RestrictedSystem::companyId).forEach(candidates::add);
        AuthorizedScope result = null;
        for (long company : candidates) {
            var codes = authorization.systemCodes(principal, company, id, now);
            if (!codes.contains(READ) || !codes.contains(permission)) continue;
            var owners = organization.eligibleOperatingOwnerIds(company, date(now));
            if (topology.findForOwners(owners, date(now), id).isPresent()) {
                if (result != null) throw denied();
                result = new AuthorizedScope(company, id);
            }
        }
        if (result == null) throw denied();
        return result;
    }

    /** Called after grant-administration actor authorization; rechecks owner and system eligibility. */
    @Transactional(readOnly = true, propagation = org.springframework.transaction.annotation.Propagation.MANDATORY)
    public void requireGrantSystem(long companyId, long systemId) {
        LocalDate today = date(Instant.now());
        if (topology.findForOwners(organization.eligibleOperatingOwnerIds(companyId, today), today, systemId).isEmpty())
            throw denied();
    }

    private Map<Long, Long> authorizedOwners(CurrentIdentity principal, Instant now) {
        Map<Long, Long> owners = new HashMap<>();
        for (long company : authorization.companiesWithPermission(principal, READ, now)) {
            for (long owner : organization.eligibleOperatingOwnerIds(company, date(now))) {
                if (owners.putIfAbsent(owner, company) != null)
                    throw new IllegalStateException("Ambiguous operating scope owner");
            }
        }
        return owners;
    }

    private static LocalDate date(Instant now) {
        return LocalDate.ofInstant(now, ZoneOffset.UTC);
    }

    private static long selectorId(String scopeId, String prefix) {
        if (scopeId == null || !scopeId.startsWith(prefix)) throw denied();
        String id = scopeId.substring(prefix.length());
        if (!id.matches("[1-9][0-9]{0,18}")) throw denied();
        try {
            return Long.parseLong(id);
        } catch (NumberFormatException invalid) {
            throw denied();
        }
    }

    private static AccessDeniedException denied() {
        return new AccessDeniedException("Access denied");
    }

    /** Topology owns the owner-filtered implementation of this read contract. */
    public interface ScopeDirectory {
        List<SystemScope> listForOwners(Set<Long> ownerIds, LocalDate date, long afterId, int limit);
        List<SystemScope> listRestricted(Set<Long> ownerIds, Set<Long> systemIds, LocalDate date, long afterId, int limit);
        Optional<SystemScope> findForOwners(Set<Long> ownerIds, LocalDate date, long systemId);
    }

    public record SystemScope(long id, long ownerId, String label) {}
    public record Item(String scopeId, String label) {}
    public record Page(List<Item> items, String nextAfterId) {}
    public record CompanyItem(String scopeId, String label, boolean network, boolean overviewInventory) {}
    public record CompanyPage(List<CompanyItem> items, String nextAfterId) {}
    public record AuthorizedScope(long companyId, long pipelineSystemId) {}
}
