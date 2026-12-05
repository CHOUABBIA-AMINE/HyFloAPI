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
        var systems = topology.listForOwners(owners.keySet(), date(now), afterId, PAGE_SIZE + 1);
        var items = systems.stream().limit(PAGE_SIZE)
                .map(system -> new Item(PREFIX + system.id(), system.label()))
                .toList();
        String next = systems.size() > PAGE_SIZE ? Long.toString(systems.get(PAGE_SIZE - 1).id()) : null;
        return new Page(items, next);
    }

    /** Resolves a selection within the same authority model. Consumers also check their operation permission. */
    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public AuthorizedScope requireScope(CurrentIdentity principal, String scopeId) {
        Instant now = Instant.now();
        var owners = authorizedOwners(principal, now);
        long id = systemId(scopeId);
        var system = topology.findForOwners(owners.keySet(), date(now), id).orElseThrow(OperatingScopeQueryService::denied);
        return new AuthorizedScope(owners.get(system.ownerId()), system.id());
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

    private static long systemId(String scopeId) {
        if (scopeId == null || !scopeId.startsWith(PREFIX)) throw denied();
        String id = scopeId.substring(PREFIX.length());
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
        Optional<SystemScope> findForOwners(Set<Long> ownerIds, LocalDate date, long systemId);
    }

    public record SystemScope(long id, long ownerId, String label) {}
    public record Item(String scopeId, String label) {}
    public record Page(List<Item> items, String nextAfterId) {}
    public record AuthorizedScope(long companyId, long pipelineSystemId) {}
}
