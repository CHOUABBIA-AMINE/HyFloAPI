/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : EquipmentPlacementReferenceService
 * @CreatedOn   : 12-13-2026
 * @UpdatedOn   : 12-13-2026
 *
 * @Type        : Class
 * @Layer       : Application
 * @Module      : Modules / Engineering / Topology
 * @Package     : dz.sh.hyflo.modules.engineering.topology.application.service
 *
 * @Description : Resolves scoped placement ancestry without changing topology.
 */

package dz.sh.hyflo.modules.engineering.topology.application.service;

import dz.sh.hyflo.modules.engineering.topology.domain.model.*;
import dz.sh.hyflo.modules.engineering.topology.infrastructure.persistence.repository.*;
import dz.sh.hyflo.modules.foundation.organization.application.service.OrganizationUnitScopeService;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(propagation = Propagation.MANDATORY)
public class EquipmentPlacementReferenceService {
    private final PipelineSystemRepository systems;
    private final PipelineRepository pipelines;
    private final PipelineSegmentRepository segments;
    private final TopologyRevisionRepository revisions;
    private final OrganizationUnitScopeService organization;
    private static final PageRequest PAGE = PageRequest.of(0, 101);

    public record Host(long id, String code, String name, Long system, Long pipeline, Long departure, Long arrival,
            boolean frozen, LocalDate start, LocalDate end) {
        public boolean current(LocalDate day) {
            return (start == null || !start.isAfter(day)) && (end == null || end.isAfter(day));
        }
    }
    public record Placement(Host system, Host pipeline, Host segment) {}

    private static LocalDate today() { return LocalDate.now(ZoneOffset.UTC); }
    private static AccessDeniedException denied() { return new AccessDeniedException("Access denied"); }

    private static String label(Locale locale, String code, String ar, String fr, String en) {
        String preferred = switch (locale.getLanguage()) {
            case "ar" -> ar;
            case "fr" -> fr;
            default -> en;
        };
        for (var value : new String[] {preferred, en, fr, ar})
            if (value != null && !value.isBlank()) return value;
        return code;
    }

    private static String prefix(String search) {
        String value = search == null ? "" : search.strip().toLowerCase(Locale.ROOT);
        if (value.length() > 160) throw new IllegalArgumentException();
        return value.replace("!", "!!").replace("%", "!%").replace("_", "!_") + "%";
    }



    private static LocalDate earlier(LocalDate a, LocalDate b) {
        return a == null || b != null && b.isBefore(a) ? b : a;
    }

    private Host root(PipelineSystem row, Locale locale) {
        return new Host(row.getId(), row.getCode(), label(locale, row.getCode(), row.getNameAr(), row.getNameFr(),
                row.getNameEn()), null, null, null, null, revisions.existsByPipelineSystemId(row.getId()),
                null, row.getRetirementDate());
    }

    private Host line(Host root, Pipeline row) {
        return new Host(row.getId(), row.getCode(), row.getName(), root.id(), null, null, null,
                root.frozen(), row.getInstallationDate(), earlier(row.getRetirementDate(), row.getDecommissioningDate()));
    }

    private Host section(Host line, PipelineSegment row) {
        return new Host(row.getId(), row.getCode(), row.getName(), line.system(), line.id(),
                row.getDepartureFacilityId(), row.getArrivalFacilityId(), line.frozen(), row.getInstallationDate(),
                earlier(row.getRetirementDate(), row.getDecommissioningDate()));
    }

    private void admit(long company, Set<Long> owners, Long unit, boolean lock) {
        if (!owners.contains(unit) || lock && !organization.lockFacilityUnit(company, unit, today())) throw denied();
    }

    /** Caller must establish independent Topology read permission before invoking. */
    public void requirePlacementSegments(long company, Set<Long> ids) {
        if (ids.isEmpty()) return;
        if (ids.size() > 50 || ids.stream().anyMatch(id -> id == null || id <= 0)) throw denied();
        var owners = organization.eligibleOperatingOwnerIds(company, today());
        if (owners.isEmpty() || !new HashSet<>(segments.findAdmittedPlacementIds(ids, owners)).equals(ids))
            throw denied();
    }

    public Placement selected(long company, Long system, Long pipeline, long segment, boolean lock, Locale locale) {
        var owners = organization.eligibleOperatingOwnerIds(company, today());
        var part = segments.findById(segment).orElseThrow(EquipmentPlacementReferenceService::denied);
        var pipe = part.getPipeline();
        var id = pipe.getPipelineSystem().getId();
        if (system != null && !system.equals(id) || pipeline != null && !pipeline.equals(pipe.getId())) throw denied();
        var row = (lock ? systems.lockForManagement(id) : systems.findById(id))
                .orElseThrow(EquipmentPlacementReferenceService::denied);
        admit(company, owners, row.getOwnerOrganizationUnitId(), lock);
        admit(company, owners, pipe.getOwnerOrganizationUnitId(), lock);
        if (part.getManagerOrganizationUnitId() != null) admit(company, owners, part.getManagerOrganizationUnitId(), lock);
        var root = root(row, locale);
        var line = line(root, pipe);
        return new Placement(root, line, section(line, part));
    }

    public List<Host> choices(long company, Long system, Long pipeline, long after, String search, Locale locale) {
        var day = today();
        var owners = organization.eligibleOperatingOwnerIds(company, day);
        Host root = null, line = null;
        if (system != null) {
            var row = systems.findById(system).filter(x -> owners.contains(x.getOwnerOrganizationUnitId()))
                    .orElseThrow(EquipmentPlacementReferenceService::denied);
            root = root(row, locale);
            if (pipeline != null) {
                var pipe = pipelines.findById(pipeline).filter(x -> x.getPipelineSystem().getId().equals(system)
                        && owners.contains(x.getOwnerOrganizationUnitId())).orElseThrow(EquipmentPlacementReferenceService::denied);
                line = line(root, pipe);
            }
            if (!root.current(day) || line != null && !line.current(day)) return List.of();
        }
        var result = new ArrayList<Host>();
        var pattern = prefix(search);
        while (result.size() < 101) {
            List<?> rows = system == null ? systems.managementPage(owners, after, pattern, PAGE)
                    : pipeline == null ? pipelines.managementPage(system, owners, after, pattern, PAGE)
                    : segments.managementPage(pipeline, after, pattern, PAGE);
            for (var row : rows) {
                Host host;
                if (row instanceof PipelineSystem sys) host = root(sys, locale);
                else if (row instanceof Pipeline pipe) host = line(root, pipe);
                else {
                    var part = (PipelineSegment) row;
                    after = part.getId();
                    if (part.getManagerOrganizationUnitId() != null && !owners.contains(part.getManagerOrganizationUnitId())) continue;
                    host = section(line, part);
                }
                after = host.id();
                if (host.current(day)) result.add(host);
                if (result.size() == 101) break;
            }
            if (rows.size() < 101) break;
        }
        return result;
    }
}
