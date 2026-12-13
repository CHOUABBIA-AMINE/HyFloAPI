/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : EquipmentPlacementDependencyService
 * @CreatedOn   : 12-13-2026
 * @UpdatedOn   : 12-13-2026
 *
 * @Type        : Class
 * @Layer       : Application
 * @Module      : Modules / Engineering / Assets
 * @Package     : dz.sh.hyflo.modules.engineering.assets.application.service
 *
 * @Description : Protects retained placements during authorized host changes.
 */

package dz.sh.hyflo.modules.engineering.assets.application.service;

import dz.sh.hyflo.modules.engineering.assets.infrastructure.persistence.repository.EquipmentInstallationRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(propagation = Propagation.MANDATORY)
public class EquipmentPlacementDependencyService {
    private final EquipmentInstallationRepository installations;

    public record Bounds(LocalDate start, LocalDate decommission, LocalDate retirement) {
        public LocalDate end() {
            return decommission == null || retirement != null && retirement.isBefore(decommission) ? retirement : decommission;
        }
        public void admit(LocalDate from, LocalDate to) {
            if (start != null && from.isBefore(start) || end() != null && (to == null || to.isAfter(end())))
                throw new IllegalStateException("Placement interval conflict");
        }
    }

    public void check(Set<Long> owners, Long owner, Long facility, List<Long> segments, Bounds old, Bounds next,
            boolean endpoints, Long departure, Long arrival, LocalDate today) {
        if (owner != null && !owners.contains(owner)) throw new AccessDeniedException("Access denied");
        var window = PageRequest.of(0, 100);
        long after = 0;
        while (true) {
            var rows = facility != null ? installations.findByFacilityIdAndIdGreaterThanOrderById(facility, after, window)
                    : installations.findByPipelineSegmentIdInAndIdGreaterThanOrderById(segments, after, window);
            for (var row : rows) {
                after = row.getId();
                if (!owners.contains(row.getEquipment().getOwnerOrganizationUnitId())
                        || row.getFacility() != null && !owners.contains(row.getFacility().getOwnerOrganizationUnitId()))
                    throw new AccessDeniedException("Access denied");
                var start = row.getInstallationDate();
                var end = row.getRemovalDate();
                if (end == null || end.isAfter(today)) {
                    next.admit(start, end);
                    if (endpoints && row.getFacility() != null) {
                        var id = row.getFacility().getId();
                        if (!id.equals(departure) && !id.equals(arrival)) throw new IllegalStateException("Endpoint conflict");
                    }
                } else {
                    // A legacy violation may remain unchanged, never widen.
                    if (next.start() != null && start.isBefore(next.start())
                            && (old.start() == null || next.start().isAfter(old.start()))
                            || next.end() != null && end.isAfter(next.end())
                            && (old.end() == null || next.end().isBefore(old.end())))
                        throw new IllegalStateException("Retained interval conflict");
                }
            }
            if (rows.size() < 100) return;
        }
    }
}
