/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : FacilityTopologyReferenceService
 * @CreatedOn   : 12-13-2026
 * @UpdatedOn   : 12-13-2026
 *
 * @Type        : Class
 * @Layer       : Service
 * @Module      : Modules / Engineering / Assets
 * @Package     : dz.sh.hyflo.modules.engineering.assets.application.service
 *
 * @Description : Projects bounded facility references for authorized Topology workflows.
 */

package dz.sh.hyflo.modules.engineering.assets.application.service;

import dz.sh.hyflo.modules.engineering.assets.domain.model.Facility;
import dz.sh.hyflo.modules.engineering.assets.infrastructure.persistence.repository.FacilityRepository;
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
public class FacilityTopologyReferenceService {
    private final FacilityRepository facilities;

    public record Endpoint(long id, String code, String name, boolean current) {}

    public List<Endpoint> page(Set<Long> owners, LocalDate day, long after, String prefix) {
        return facilities.managementPage(owners, after, prefix, PageRequest.of(0, 101)).stream()
                .map(f -> endpoint(f, day)).toList();
    }

    public Endpoint selected(Set<Long> owners, LocalDate day, long id, boolean lock) {
        return (lock ? facilities.lockFacility(id) : facilities.findById(id))
                .filter(f -> owners.contains(f.getOwnerOrganizationUnitId()))
                .map(f -> endpoint(f, day)).orElseThrow(() -> new AccessDeniedException("Access denied"));
    }

    private static Endpoint endpoint(Facility f, LocalDate day) {
        return new Endpoint(f.getId(), f.getCode(), f.getName(),
                (f.getInstallationDate() == null || !f.getInstallationDate().isAfter(day))
                && (f.getDecommissioningDate() == null || f.getDecommissioningDate().isAfter(day))
                && (f.getRetirementDate() == null || f.getRetirementDate().isAfter(day)));
    }
}
