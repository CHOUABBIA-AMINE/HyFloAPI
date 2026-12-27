/**
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 * @Name        : FacilityPhysicalConfigurationService
 * @CreatedOn   : 12-26-2026
 * @UpdatedOn   : 12-26-2026
 * @Type        : Class
 * @Layer       : Application Service
 * @Module      : Modules / Engineering / Assets
 * @Package     : dz.sh.hyflo.modules.engineering.assets.application.service
 * @Description : Authorized immutable facility configuration revisions.
 */
package dz.sh.hyflo.modules.engineering.assets.application.service;

import dz.sh.hyflo.modules.engineering.assets.domain.model.*;
import dz.sh.hyflo.modules.engineering.assets.infrastructure.persistence.repository.*;
import dz.sh.hyflo.modules.coordination.audit.application.service.FacilityManagementAuditService;
import dz.sh.hyflo.modules.coordination.audit.application.service.FacilityManagementAuditService.Change;
import dz.sh.hyflo.modules.foundation.identity.application.service.FacilityManagementAuthorizationService;
import dz.sh.hyflo.modules.foundation.identity.application.service.EquipmentManagementAuthorizationService;
import dz.sh.hyflo.modules.foundation.identity.application.service.SessionAuthenticationService.CurrentIdentity;
import dz.sh.hyflo.modules.foundation.organization.application.service.OrganizationUnitScopeService;
import jakarta.persistence.EntityManager;
import java.time.*;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(isolation = Isolation.READ_COMMITTED)
public class FacilityPhysicalConfigurationService {
    private final FacilityManagementAuthorizationService access;
    private final EquipmentManagementAuthorizationService equipmentAccess;
    private final OrganizationUnitScopeService organization;
    private final FacilityManagementAuditService audit;
    private final FacilityRepository facilities;
    private final EquipmentRepository equipment;
    private final EquipmentInstallationRepository installations;
    private final EquipmentPortRepository ports;
    private final FacilityPhysicalConfigurationRepository configurations;
    private final FacilityPhysicalConfigurationRevisionRepository revisions;
    private final EntityManager persistence;

    public record Scope(CurrentIdentity user, long company) {}
    public record Endpoint(long installationId, long portId) {}
    public record Hydraulic(Endpoint source, Endpoint target) {}
    public record Mechanical(long driverInstallationId, long drivenInstallationId) {}
    public record Replacement(long expectedVersion, String reason, List<Long> installationIds,
            List<Hydraulic> hydraulic, List<Mechanical> mechanical) {}
    public record Member(long installationId, long equipmentId, String portSnapshot) {}
    public record Graph(List<Member> members, List<Hydraulic> hydraulic, List<Mechanical> mechanical) {}
    public record Snapshot(long facilityId, long version, Long revisionId, long revisionNumber,
            String completeness, String reason, Instant createdAt, LocalDate effectiveDate,
            Long actorId, Graph graph) {}
    public record Page(List<Snapshot> items, Long nextAfterId) {}

    private static AccessDeniedException denied() { return new AccessDeniedException("Access denied"); }
    private static IllegalStateException conflict() { return new IllegalStateException("Facility configuration conflict"); }
    private static LocalDate today() { return LocalDate.now(ZoneOffset.UTC); }
    private void admit(Scope s) { access.read(s.user(), s.company()); equipmentAccess.read(s.user(), s.company()); }
    private Set<Long> owners(Scope s, LocalDate day) { return organization.eligibleOperatingOwnerIds(s.company(), day); }
    private void scope(Scope s, Long owner, LocalDate day, boolean lock) {
        if (owner == null || !owners(s, day).contains(owner)
                || (lock && !organization.lockFacilityUnit(s.company(), owner, day))) throw denied();
    }
    private Facility facility(Scope s, long id, LocalDate day, boolean lock) {
        var f = (lock ? facilities.lockFacility(id) : facilities.findById(id)).orElseThrow(FacilityPhysicalConfigurationService::denied);
        if (lock) persistence.refresh(f);
        scope(s, f.getOwnerOrganizationUnitId(), day, lock);
        return f;
    }
    private void authorizeEquipment(Scope s, long id, LocalDate day, boolean lock) {
        var e = (lock ? equipment.lockForEquipment(id) : equipment.findById(id)).orElseThrow(FacilityPhysicalConfigurationService::denied);
        if (lock) persistence.refresh(e);
        scope(s, e.getOwnerOrganizationUnitId(), day, lock);
    }
    private void authorizeGraph(Scope s, Graph graph, LocalDate day) {
        graph.members().stream().map(Member::equipmentId).distinct().forEach(id -> authorizeEquipment(s, id, day, false));
    }
    private Graph graph(long revisionId) {
        return new Graph(revisions.findMembers(revisionId).stream().map(m -> new Member(
                m.getEquipmentInstallation().getId(), m.getEquipmentInstallation().getEquipment().getId(), m.getPortSnapshot())).toList(),
            revisions.findHydraulicConnections(revisionId).stream().map(h -> new Hydraulic(
                new Endpoint(h.getSourceMember().getEquipmentInstallation().getId(), h.getSourcePort().getId()),
                new Endpoint(h.getTargetMember().getEquipmentInstallation().getId(), h.getTargetPort().getId()))).toList(),
            revisions.findMechanicalCouplings(revisionId).stream().map(c -> new Mechanical(
                c.getDriverMember().getEquipmentInstallation().getId(), c.getDrivenMember().getEquipmentInstallation().getId())).toList());
    }
    private Snapshot snapshot(FacilityPhysicalConfiguration c, FacilityPhysicalConfigurationRevision r, Graph g) {
        // Public version is the immutable revision sequence (zero means no revision).
        // JPA @Version remains an independent internal persistence lock.
        return new Snapshot(c.getFacility().getId(), r.getRevisionNumber(), r.getId(), r.getRevisionNumber(),
                r.getCompleteness(), r.getChangeReason(), r.getCreatedAt(), r.getEffectiveDate(), r.getCreatedByActorId(), g);
    }
    private FacilityPhysicalConfigurationRevision currentRevision(FacilityPhysicalConfiguration c) {
        return revisions.findByConfigurationIdAndRevisionNumber(c.getId(), c.getCurrentRevisionNumber()).orElseThrow(FacilityPhysicalConfigurationService::conflict);
    }
    private Snapshot empty(long id) {
        return new Snapshot(id, 0, null, 0, FacilityPhysicalConfigurationRevision.EMPTY, null, null, null, null,
                new Graph(List.of(), List.of(), List.of()));
    }
    @Transactional(readOnly = true, isolation = Isolation.READ_COMMITTED)
    public Snapshot current(Scope s, long facilityId) {
        admit(s); var day = today(); facility(s, facilityId, day, false);
        var c = configurations.findByFacilityId(facilityId).orElse(null);
        if (c == null) return empty(facilityId);
        var r = currentRevision(c); var g = graph(r.getId()); authorizeGraph(s, g, day);
        return snapshot(c, r, g);
    }
    @Transactional(readOnly = true, isolation = Isolation.READ_COMMITTED)
    public Page history(Scope s, long facilityId, long afterId, int limit) {
        admit(s); var day = today(); facility(s, facilityId, day, false);
        if (afterId < 0 || limit < 1 || limit > 100) throw new IllegalArgumentException();
        var c = configurations.findByFacilityId(facilityId).orElse(null);
        if (c == null) return new Page(List.of(), null);
        revisions.findHistoricalEquipmentIds(c.getId()).forEach(id -> authorizeEquipment(s, id, day, false));
        var rows = revisions.findByConfigurationIdAndIdGreaterThanOrderById(c.getId(), afterId, PageRequest.of(0, limit + 1));
        var items = rows.stream().limit(limit).map(r -> { var g = graph(r.getId()); authorizeGraph(s, g, day); return snapshot(c, r, g); }).toList();
        return new Page(items, rows.size() > limit ? rows.get(limit - 1).getId() : null);
    }
    @Transactional(readOnly = true, isolation = Isolation.READ_COMMITTED)
    public Snapshot revision(Scope s, long facilityId, long revisionId) {
        admit(s); var day = today(); facility(s, facilityId, day, false);
        var c = configurations.findByFacilityId(facilityId).orElseThrow(FacilityPhysicalConfigurationService::denied);
        var r = revisions.findByIdAndConfigurationId(revisionId, c.getId()).orElseThrow(FacilityPhysicalConfigurationService::denied);
        var g = graph(r.getId()); authorizeGraph(s, g, day); return snapshot(c, r, g);
    }
    private static <T> Set<T> unique(List<T> values) {
        if (values == null || values.stream().anyMatch(Objects::isNull)) throw new IllegalArgumentException();
        var set = new HashSet<>(values); if (set.size() != values.size()) throw new IllegalArgumentException("Duplicate configuration entry"); return set;
    }
    private static boolean same(Graph a, Graph b) {
        return new HashSet<>(a.members()).equals(new HashSet<>(b.members()))
                && new HashSet<>(a.hydraulic()).equals(new HashSet<>(b.hydraulic()))
                && new HashSet<>(a.mechanical()).equals(new HashSet<>(b.mechanical()));
    }
    public Snapshot replace(Scope s, long facilityId, Replacement input) {
        admit(s); access.write(s.user(), s.company()); var day = today(); facility(s, facilityId, day, false);
        if (input == null || input.expectedVersion() < 0 || input.reason() == null || input.reason().isBlank() || input.reason().length() > 255) throw new IllegalArgumentException();
        var ids = unique(input.installationIds()); var hydraulic = unique(input.hydraulic()); var mechanical = unique(input.mechanical());
        if (ids.stream().anyMatch(id -> id <= 0)) throw new IllegalArgumentException();
        var discovered = ids.isEmpty() ? List.<Long>of() : installations.findConfigurationEquipmentIds(facilityId, ids);
        for (long id : new TreeSet<>(discovered)) authorizeEquipment(s, id, day, true);
        var f = facility(s, facilityId, day, true);
        admit(s); var actor = access.write(s.user(), s.company()); if (!day.equals(today())) throw conflict();
        var rows = ids.isEmpty() ? List.<EquipmentInstallation>of() : installations.findEffectiveConfigurationInstallations(facilityId, ids, day);
        var byId = new TreeMap<Long, EquipmentInstallation>();
        for (var row : rows) {
            persistence.refresh(row);
            if (row.getFacility() == null || !Objects.equals(row.getFacility().getId(), facilityId)
                    || row.getInstallationDate().isAfter(day) || (row.getRemovalDate() != null && !row.getRemovalDate().isAfter(day))) throw denied();
            byId.put(row.getId(), row);
        }
        if (!byId.keySet().equals(ids) || !new HashSet<>(discovered).equals(new HashSet<>(rows.stream().map(r -> r.getEquipment().getId()).toList()))) throw denied();
        var c = configurations.findByFacilityId(facilityId).orElse(null);
        if (c != null) persistence.refresh(c);
        Graph before = c == null ? empty(facilityId).graph() : graph(currentRevision(c).getId());
        authorizeGraph(s, before, day);
        if (input.expectedVersion() != (c == null ? 0 : c.getCurrentRevisionNumber())) throw conflict();
        var catalogs = new TreeMap<Long, List<EquipmentPort>>();
        var endpointPorts = new HashMap<Endpoint, EquipmentPort>();
        for (var row : rows) {
            scope(s, row.getEquipment().getOwnerOrganizationUnitId(), day, false);
            var catalog = ports.findByEquipmentIdOrderById(row.getEquipment().getId()); catalogs.put(row.getId(), catalog);
            for (var p : catalog) endpointPorts.put(new Endpoint(row.getId(), p.getId()), p);
        }
        // Compute the canonical proposal before validating changed edges. An identical
        // previously admitted graph must be rejected as a no-op regardless of input order.
        // New/changed graphs still undergo the complete direction/key/membership checks.
        var connected = new HashSet<Endpoint>();
        for (var h : hydraulic) {
            connected.add(h.source()); connected.add(h.target());
        }
        String completeness = ids.isEmpty() ? FacilityPhysicalConfigurationRevision.EMPTY : endpointPorts.entrySet().stream().anyMatch(e -> e.getValue().isRequired() && !connected.contains(e.getKey())) ? FacilityPhysicalConfigurationRevision.INCOMPLETE : FacilityPhysicalConfigurationRevision.COMPLETE;
        long previous = c == null ? 0 : c.getCurrentRevisionNumber();
        if (c == null) c = new FacilityPhysicalConfiguration(f); else c.advanceRevision();
        // MySQL persists Instant timestamps to microsecond precision. Normalize before
        // constructing the immutable revision so the write acknowledgement and
        // subsequent database reads represent the same persisted instant.
        var now = Instant.now().truncatedTo(java.time.temporal.ChronoUnit.MICROS);
        if (!day.equals(now.atOffset(ZoneOffset.UTC).toLocalDate())) throw conflict();
        var r = new FacilityPhysicalConfigurationRevision(c, completeness, input.reason(), now, actor.id());
        var members = new TreeMap<Long, FacilityConfigurationMember>();
        for (var row : byId.values()) members.put(row.getId(), new FacilityConfigurationMember(r, row, catalogs.get(row.getId())));
        var proposed = new Graph(members.values().stream().map(m -> new Member(m.getEquipmentInstallation().getId(), m.getEquipmentInstallation().getEquipment().getId(), m.getPortSnapshot())).toList(), List.copyOf(input.hydraulic()), List.copyOf(input.mechanical()));
        if (same(before, proposed)) throw conflict();
        for (var h : hydraulic) {
            var a = endpointPorts.get(h.source()); var b = endpointPorts.get(h.target());
            if (a == null || b == null || h.source().installationId() == h.target().installationId()
                    || !a.canConnectTo(b) || Objects.equals(a.getId(), b.getId())) {
                throw new IllegalArgumentException("Invalid hydraulic connection");
            }
        }
        for (var m : mechanical) if (m.driverInstallationId() == m.drivenInstallationId()
                || !ids.contains(m.driverInstallationId()) || !ids.contains(m.drivenInstallationId())) {
            throw new IllegalArgumentException("Invalid mechanical coupling");
        }
        if (c.getId() == null) persistence.persist(c);
        persistence.persist(r);
        members.values().forEach(persistence::persist);
        for (var h : input.hydraulic()) persistence.persist(new FacilityHydraulicConnection(members.get(h.source().installationId()), endpointPorts.get(h.source()), members.get(h.target().installationId()), endpointPorts.get(h.target())));
        for (var m : input.mechanical()) persistence.persist(new FacilityMechanicalCoupling(members.get(m.driverInstallationId()), members.get(m.drivenInstallationId())));
        configurations.flush();
        admit(s); actor = access.write(s.user(), s.company()); if (!day.equals(today())) throw conflict();
        audit.management("facility.configuration.replace", "Facility", facilityId, s.company(), actor.id(), actor.name(), r.getChangeReason(), UUID.randomUUID().toString(), List.of(Change.value("revisionNumber", previous, r.getRevisionNumber()), Change.value("revisionId", null, r.getId())));
        persistence.flush();
        return snapshot(c, r, graph(r.getId()));
    }
}
