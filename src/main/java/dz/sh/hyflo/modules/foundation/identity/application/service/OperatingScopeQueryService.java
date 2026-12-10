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
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.function.Consumer;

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
    private static final int WORKSPACE_PAGE_SIZE = 50;
    private static final String COMPANY_PREFIX = "company:";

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

    @Transactional(readOnly = true, propagation = org.springframework.transaction.annotation.Propagation.MANDATORY)
    public WorkspaceContextPage workspaceContexts(CurrentIdentity principal, String permission, Instant now, String afterId) {
        var cursor = workspaceCursor(afterId);
        boolean overview = CapabilityManifest.OVERVIEW_INVENTORY_READ.equals(permission);
        var access = workspaceAccess(principal, permission, now, overview, true);
        var page = workspacePage(access, cursor);
        if (overview && page.isEmpty() && workspacePage(access, null).isEmpty()) throw denied();
        var items = page.stream().limit(WORKSPACE_PAGE_SIZE).toList();
        return new WorkspaceContextPage(items, page.size() > WORKSPACE_PAGE_SIZE ? items.getLast().contextId() : null);
    }

    @Transactional(readOnly = true, propagation = org.springframework.transaction.annotation.Propagation.MANDATORY)
    public void forEachNetworkWorkspaceSystem(CurrentIdentity principal, Instant now, Consumer<WorkspaceContext> read) {
        var access = workspaceAccess(principal, CapabilityManifest.NETWORK_READ, now, false, false);
        long after = 0;
        while (true) {
            var systems = workspaceSystems(access, after, WORKSPACE_PAGE_SIZE);
            systems.forEach(read);
            if (systems.size() < WORKSPACE_PAGE_SIZE) return;
            after = systems.getLast().systemId();
        }
    }

    private WorkspaceAccess workspaceAccess(CurrentIdentity principal, String permission, Instant now,
            boolean suppressCoveredSystems, boolean includeCompanyContexts) {
        if (!CapabilityManifest.NETWORK_READ.equals(permission) && !CapabilityManifest.OVERVIEW_INVENTORY_READ.equals(permission)) {
            throw denied();
        }
        var date = date(now);
        var ordinary = new TreeSet<>(authorization.companiesWithPermission(principal, READ, now));
        ordinary.retainAll(authorization.companiesWithPermission(principal, permission, now));
        var restricted = new HashMap<Long, TreeSet<Long>>();
        for (var grant : authorization.restrictedSystems(principal, now)) {
            if (!ordinary.contains(grant.companyId()) && authorization.systemCodes(principal, grant.companyId(),
                    grant.systemId(), now).contains(permission)) {
                restricted.computeIfAbsent(grant.companyId(), key -> new TreeSet<>()).add(grant.systemId());
            }
        }
        var candidates = new TreeSet<>(ordinary);
        candidates.addAll(restricted.keySet());
        var companies = new ArrayList<WorkspaceContext>();
        var completeOwners = new HashSet<Long>();
        var owners = new HashMap<Long, WorkspaceOwner>();
        var restrictedReads = new ArrayList<RestrictedWorkspace>();
        for (long companyId : candidates) {
            var eligible = organization.eligibleOperatingOwnerIds(companyId, date);
            if (eligible.isEmpty()) throw new IllegalStateException("Missing eligible company owners");
            var owner = new WorkspaceOwner(companyId, Set.copyOf(eligible));
            for (long ownerId : eligible) {
                if (owners.putIfAbsent(ownerId, owner) != null) throw denied();
            }
            if (!ordinary.contains(companyId)) {
                restrictedReads.add(new RestrictedWorkspace(owner, restricted.get(companyId)));
                continue;
            }
            if (includeCompanyContexts) {
                var capabilities = authorization.companyCapabilities(principal, companyId, now);
                if (suppressCoveredSystems ? capabilities.overviewInventory() : capabilities.network()) {
                    String label = organization.eligibleCompanyLabel(companyId, date).orElseThrow(
                            () -> new IllegalStateException("Missing authorized company label"));
                    companies.add(new WorkspaceContext(owner, null, label));
                    if (suppressCoveredSystems) continue;
                }
            }
            completeOwners.addAll(eligible);
        }
        return new WorkspaceAccess(date, List.copyOf(companies), Map.copyOf(owners),
                Set.copyOf(completeOwners), List.copyOf(restrictedReads));
    }

    private List<WorkspaceContext> workspacePage(WorkspaceAccess access, WorkspaceCursor cursor) {
        int limit = WORKSPACE_PAGE_SIZE + 1;
        var items = new ArrayList<WorkspaceContext>();
        if (cursor == null || !cursor.system()) {
            long afterCompany = cursor == null ? 0 : cursor.id();
            items.addAll(access.companies().stream()
                    .filter(context -> context.owner().companyId() > afterCompany).limit(limit).toList());
        }
        if (items.size() < limit) {
            long afterSystem = cursor != null && cursor.system() ? cursor.id() : 0;
            items.addAll(workspaceSystems(access, afterSystem, limit - items.size()));
        }
        return items;
    }

    private List<WorkspaceContext> workspaceSystems(WorkspaceAccess access, long after, int limit) {
        var items = new TreeMap<Long, WorkspaceContext>();
        if (!access.completeOwners().isEmpty()) {
            for (var row : topology.listForOwners(access.completeOwners(), access.date(), after, limit)) {
                var owner = access.owners().get(row.ownerId());
                if (owner == null || !access.completeOwners().contains(row.ownerId())) {
                    throw new IllegalStateException("Inconsistent system owner");
                }
                addWorkspaceSystem(items, row, owner, limit);
            }
        }
        for (var restricted : access.restricted()) {
            var ids = restricted.systemIds().tailSet(after, false).iterator();
            while (ids.hasNext()) {
                var batch = new HashSet<Long>();
                while (batch.size() < PAGE_SIZE && ids.hasNext()) batch.add(ids.next());
                for (var row : topology.listRestricted(restricted.owner().ownerIds(), batch, access.date(), after, limit)) {
                    if (!batch.contains(row.id()) || !restricted.owner().ownerIds().contains(row.ownerId())) {
                        throw new IllegalStateException("Inconsistent restricted system");
                    }
                    addWorkspaceSystem(items, row, restricted.owner(), limit);
                }
            }
        }
        return List.copyOf(items.values());
    }

    private static void addWorkspaceSystem(TreeMap<Long, WorkspaceContext> items, SystemScope row,
            WorkspaceOwner owner, int limit) {
        var existing = items.putIfAbsent(row.id(), new WorkspaceContext(owner, row.id(), row.label()));
        if (existing != null && existing.owner().companyId() != owner.companyId()) throw denied();
        if (items.size() > limit) items.pollLastEntry();
    }

    private static WorkspaceCursor workspaceCursor(String cursor) {
        if (cursor == null) return null;
        boolean system = cursor.startsWith(PREFIX);
        try {
            return new WorkspaceCursor(system, selectorId(cursor, system ? PREFIX : COMPANY_PREFIX));
        } catch (AccessDeniedException invalid) {
            throw new IllegalArgumentException("Invalid workspace cursor");
        }
    }

    private record WorkspaceCursor(boolean system, long id) {}
    private record WorkspaceAccess(LocalDate date, List<WorkspaceContext> companies, Map<Long, WorkspaceOwner> owners,
            Set<Long> completeOwners, List<RestrictedWorkspace> restricted) {}
    private record RestrictedWorkspace(WorkspaceOwner owner, TreeSet<Long> systemIds) {}

    public record WorkspaceOwner(long companyId, Set<Long> ownerIds) {}
    public record WorkspaceContext(WorkspaceOwner owner, Long systemId, String label) {
        public String contextId() {
            return systemId == null ? COMPANY_PREFIX + owner.companyId() : PREFIX + systemId;
        }
    }
    public record WorkspaceContextPage(List<WorkspaceContext> items, String nextAfterId) {}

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
