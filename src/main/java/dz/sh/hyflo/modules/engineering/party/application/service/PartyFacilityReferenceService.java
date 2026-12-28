/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : PartyFacilityReferenceService
 * @CreatedOn   : 12-12-2026
 * @UpdatedOn   : 12-12-2026
 *
 * @Type        : Class
 * @Layer       : Application Service
 * @Module      : Modules / Engineering / Party
 * @Package     : dz.sh.hyflo.modules.engineering.party.application.service
 *
 * @Description : Projects only admissible references for facility management.
 */

package dz.sh.hyflo.modules.engineering.party.application.service;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import dz.sh.hyflo.modules.engineering.party.infrastructure.persistence.repository.PartyRepository;
import dz.sh.hyflo.modules.engineering.party.infrastructure.persistence.repository.PartyRoleRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Transactional(propagation = Propagation.MANDATORY)
public class PartyFacilityReferenceService {
    private final PartyRepository parties;
    private final PartyRoleRepository roles;

    public record Counterparty(long id, String code, String legalName) {}
    public record Entry(long id, String code, String ar, String fr, String en, boolean active) {}

    public List<Counterparty> parties(long after, String prefix) {
        return parties.search(after, prefix, PageRequest.of(0, 101)).stream()
                .map(p -> new Counterparty(p.getId(), p.getCode(), p.getLegalName())).toList();
    }

    public Counterparty party(long id) {
        return parties.findById(id).map(p -> new Counterparty(p.getId(), p.getCode(), p.getLegalName())).orElse(null);
    }

    public List<Entry> roles(long after) {
        return roles.findByActiveTrueAndIdGreaterThanOrderById(after, PageRequest.of(0, 101)).stream()
                .map(r -> new Entry(r.getId(), r.getCode(), r.getNameAr(), r.getNameFr(), r.getNameEn(), r.isActive())).toList();
    }

    public Entry role(long id) {
        return roles.findById(id).map(r -> new Entry(r.getId(), r.getCode(), r.getNameAr(), r.getNameFr(), r.getNameEn(), r.isActive())).orElse(null);
    }

    public void requireParty(long id) {
        parties.lockForParty(id).orElseThrow(IllegalStateException::new);
    }

    public void requireRole(long id) {
        if (!roles.lockForParty(id).orElseThrow(IllegalStateException::new).isActive()) throw new IllegalStateException();
    }

    /** Recorded references for a bounded authorized page; same semantics as party(id). */
    public java.util.Map<Long, Counterparty> recordedParties(java.util.Set<Long> ids) {
        if (ids.size() > 100 || ids.stream().anyMatch(id -> id == null || id <= 0))
            throw new IllegalArgumentException("Invalid party reference batch");
        if (ids.isEmpty()) return java.util.Map.of();
        var result = new java.util.HashMap<Long, Counterparty>();
        for (var row : parties.findRegisterParties(ids))
            result.put(row.getId(), new Counterparty(row.getId(), row.getCode(), row.getLegalName()));
        return java.util.Map.copyOf(result);
    }

}
