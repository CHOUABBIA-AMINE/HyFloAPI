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
import dz.sh.hyflo.modules.foundation.reference.domain.model.Country;
import dz.sh.hyflo.modules.foundation.reference.domain.model.State;
import dz.sh.hyflo.modules.foundation.reference.domain.model.District;
import dz.sh.hyflo.modules.foundation.reference.infrastructure.persistence.repository.StateRepository;
import dz.sh.hyflo.modules.foundation.reference.infrastructure.persistence.repository.DistrictRepository;
import java.util.List;
import java.util.Locale;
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
    private final StateRepository states;
    private final DistrictRepository districts;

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

    /** Scalar hierarchy for already-authorized geographic selectors. No employee data or entities cross the owner boundary. */
    public record GeographyName(long id, String code, String ar, String fr, String en) {}
    public record GeographyEntry(GeographyName choice, GeographyName country, GeographyName state, GeographyName district) {}

    public List<GeographyEntry> geography(String catalog, long afterId, String search,
            Long stateId, Long districtId, Long selectedId) {
        positive(stateId);
        positive(districtId);
        positive(selectedId);
        if (afterId < 0 || (selectedId != null && (afterId != 0 || search != null || stateId != null || districtId != null)))
            throw new IllegalArgumentException();
        String value = search == null ? "" : search.strip().toLowerCase(Locale.ROOT);
        if (value.length() > 120) throw new IllegalArgumentException();
        String prefix = value.replace("!", "!!").replace("%", "!%").replace("_", "!_") + "%";
        var page = PageRequest.of(0, selectedId == null ? 101 : 1);
        return switch (catalog) {
            case "countries" -> {
                if (stateId != null || districtId != null) throw new IllegalArgumentException();
                yield countries.eligibleGeography(afterId, selectedId, prefix, page).stream()
                        .map(c -> new GeographyEntry(name(c), null, null, null)).toList();
            }
            case "states" -> {
                if (stateId != null || districtId != null) throw new IllegalArgumentException();
                yield states.eligibleGeography(afterId, selectedId, prefix, page).stream()
                        .map(s -> new GeographyEntry(name(s), name(s.getCountry()), null, null)).toList();
            }
            case "districts" -> {
                if (districtId != null || (selectedId == null && stateId == null)) throw new IllegalArgumentException();
                yield districts.eligibleGeography(afterId, selectedId, stateId, prefix, page).stream()
                        .map(d -> new GeographyEntry(name(d), name(d.getState().getCountry()), name(d.getState()), null)).toList();
            }
            case "localities" -> {
                if (stateId != null) {
                    if (districtId == null) throw new IllegalArgumentException();
                    var parent = districts.geographyStateId(districtId);
                    if (parent.isEmpty()) yield List.of();
                    if (!stateId.equals(parent.get())) throw new IllegalArgumentException();
                }
                yield localities.eligibleGeography(afterId, selectedId, districtId, prefix, page).stream()
                        .map(l -> {
                            var d = l.getDistrict();
                            var s = d.getState();
                            return new GeographyEntry(new GeographyName(l.getId(), l.getCode(), l.getNameAr(), l.getNameFr(), l.getNameEn()),
                                    name(s.getCountry()), name(s), name(d));
                        }).toList();
            }
            default -> throw new IllegalArgumentException();
        };
    }

    private static GeographyName name(Country row) {
        return new GeographyName(row.getId(), row.getCode(), row.getNameAr(), row.getNameFr(), row.getNameEn());
    }

    private static GeographyName name(State row) {
        return new GeographyName(row.getId(), row.getCode(), row.getNameAr(), row.getNameFr(), row.getNameEn());
    }

    private static GeographyName name(District row) {
        return new GeographyName(row.getId(), row.getCode(), row.getNameAr(), row.getNameFr(), row.getNameEn());
    }
}
