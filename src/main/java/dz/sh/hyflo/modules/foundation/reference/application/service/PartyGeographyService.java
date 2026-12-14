/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : PartyGeographyService
 * @CreatedOn   : 12-12-2026
 * @UpdatedOn   : 12-12-2026
 *
 * @Type        : Class
 * @Layer       : Application Service
 * @Module      : Modules / Foundation / Reference
 * @Package     : dz.sh.hyflo.modules.foundation.reference.application.service
 *
 * @Description : Validates international geography and projects eligible Party lookup entries.
 */

package dz.sh.hyflo.modules.foundation.reference.application.service;

import dz.sh.hyflo.modules.foundation.reference.infrastructure.persistence.repository.CountryRepository;
import dz.sh.hyflo.modules.foundation.reference.infrastructure.persistence.repository.LocalityRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(propagation = Propagation.MANDATORY)
public class PartyGeographyService {
    private final CountryRepository countries;
    private final LocalityRepository localities;

    public record Entry(long id, String code, String ar, String fr, String en, Long countryId) {}

    public List<Entry> countries(long afterId) {
        return countries.findByActiveTrueAndIdGreaterThanOrderById(afterId, PageRequest.of(0, 101)).stream()
                .map(c -> new Entry(c.getId(), c.getCode(), c.getNameAr(), c.getNameFr(), c.getNameEn(), null)).toList();
    }

    public List<Entry> localities(long afterId, Long countryId) {
        positive(countryId);
        if (countryId != null && !countries.existsByIdAndActiveTrue(countryId)) throw new IllegalStateException();
        return localities.eligibleForParty(afterId, countryId, PageRequest.of(0, 101)).stream()
                .map(l -> new Entry(l.getId(), l.getCode(), l.getNameAr(), l.getNameFr(), l.getNameEn(),
                        l.getDistrict().getState().getCountry().getId())).toList();
    }

    public void validate(Long countryId, Long localityId) {
        positive(countryId);
        positive(localityId);
        if (countryId != null && !countries.lockForParty(countryId).orElseThrow(IllegalStateException::new).isActive())
            throw new IllegalStateException();
        if (localityId != null) {
            var locality = localities.lockForParty(localityId).orElseThrow(IllegalStateException::new);
            if (countryId != null && !countryId.equals(locality.getDistrict().getState().getCountry().getId()))
                throw new IllegalStateException();
        }
    }

    private static void positive(Long id) {
        if (id != null && id <= 0) throw new IllegalArgumentException();
    }

    public List<Entry> eligibleCountries(long afterId) {
        return countries(afterId);
    }

    public List<Entry> eligibleLocalities(long afterId) {
        return localities(afterId, null);
    }

    /** Each non-null reference is a changed selection. Nationality does not constrain locality. */
    public void validateIndependentSelections(Long nationality, Long birth, Long address) {
        if (nationality != null) validate(nationality, null);
        if (birth != null) validate(null, birth);
        if (address != null && !address.equals(birth)) validate(null, address);
    }
}
