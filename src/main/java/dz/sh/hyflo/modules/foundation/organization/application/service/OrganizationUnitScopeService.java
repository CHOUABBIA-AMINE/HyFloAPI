/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : OrganizationUnitScopeService
 * @CreatedOn   : 11-24-2026
 * @UpdatedOn   : 11-25-2026
 *
 * @Type        : Class
 * @Layer       : Service
 * @Module      : Modules / Foundation / Organization
 * @Package     : dz.sh.hyflo.modules.foundation.organization.application.service
 *
 * @Description : Validates company classification for an internal scope consumer.
 */

package dz.sh.hyflo.modules.foundation.organization.application.service;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

import dz.sh.hyflo.modules.foundation.organization.domain.model.OrganizationUnit;

import dz.sh.hyflo.modules.foundation.organization.domain.model.OrganizationUnitStatus;
import dz.sh.hyflo.modules.foundation.organization.domain.model.OrganizationUnitType;
import dz.sh.hyflo.modules.foundation.organization.infrastructure.persistence.repository.OrganizationUnitRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrganizationUnitScopeService {

    private final OrganizationUnitRepository organizationUnits;

    public OrganizationUnitScopeService(OrganizationUnitRepository organizationUnits) {
        this.organizationUnits = organizationUnits;
    }

    /**
     * Internal contract for an already-authorized caller. This checks type identity only,
     * not unit lifecycle, operational resource ownership or caller permissions.
     */
    @Transactional(readOnly = true)
    public void requireCompanyUnit(long organizationUnitId) {
        if (organizationUnitId <= 0 || organizationUnits.findTypeCodeById(organizationUnitId)
                .filter(OrganizationUnitType.COMPANY_CODE::equals).isEmpty()) {
            throw new IllegalArgumentException("Invalid company organization-unit reference");
        }
    }

    /** Initialization-only eligibility check; caller must hold an active write transaction. */
    @Transactional(propagation = Propagation.MANDATORY)
    public void requireEligibleCompanyUnit(long organizationUnitId, LocalDate effectiveDate) {
        Objects.requireNonNull(effectiveDate, "Effective date is required");
        if (organizationUnitId <= 0 || organizationUnits.findForInitialization(organizationUnitId)
                .filter(unit -> OrganizationUnitType.COMPANY_CODE.equals(unit.getOrganizationUnitType().getCode()))
                .filter(unit -> unit.getOrganizationUnitType().isActive())
                .filter(unit -> unit.getOrganizationUnitStatus().hasCode(OrganizationUnitStatus.ACTIVE_CODE))
                .filter(unit -> !effectiveDate.isBefore(unit.getValidFrom())
                        && (unit.getValidTo() == null || effectiveDate.isBefore(unit.getValidTo())))
                .isEmpty()) {
            throw new IllegalArgumentException("Invalid or ineligible company organization-unit reference");
        }
    }

    /** Authorization-only read, after Identity has resolved an applicable direct permission. */
    @Transactional(readOnly = true, propagation = Propagation.MANDATORY)
    public boolean isEligibleCompanyUnit(long organizationUnitId, LocalDate effectiveDate) {
        Objects.requireNonNull(effectiveDate, "Effective date is required");
        return organizationUnitId > 0 && organizationUnits.findForEligibility(organizationUnitId)
                .filter(unit -> OrganizationUnitType.COMPANY_CODE.equals(unit.getOrganizationUnitType().getCode()))
                .filter(unit -> unit.getOrganizationUnitType().isActive())
                .filter(unit -> unit.getOrganizationUnitStatus().hasCode(OrganizationUnitStatus.ACTIVE_CODE))
                .filter(unit -> !effectiveDate.isBefore(unit.getValidFrom())
                        && (unit.getValidTo() == null || effectiveDate.isBefore(unit.getValidTo())))
                .isPresent();
    }
    /** Called only after Identity grants company discovery. */
    @Transactional(readOnly = true, propagation = Propagation.MANDATORY)
    public java.util.Optional<String> eligibleCompanyLabel(long companyId, LocalDate date) {
        if (!isEligibleCompanyUnit(companyId, date)) return java.util.Optional.empty();
        return organizationUnits.findForEligibility(companyId).map(unit ->
                java.util.stream.Stream.of(unit.getNameEn(), unit.getNameFr(), unit.getNameAr())
                        .filter(name -> name != null && !name.isBlank()).findFirst().orElse(unit.getCode()));
    }

    /** Company boundary already authorized by Identity. Invalid unit branches contribute no owner IDs. */
    @Transactional(readOnly = true, propagation = Propagation.MANDATORY)
    public Set<Long> eligibleOperatingOwnerIds(long companyId, LocalDate date) {
        if (!isEligibleCompanyUnit(companyId, date)) return Set.of();
        Set<Long> owners = new HashSet<>(Set.of(companyId));
        Set<Long> parents = Set.of(companyId);
        while (!parents.isEmpty()) {
            Set<Long> children = new HashSet<>();
            for (OrganizationUnit unit : organizationUnits.findChildrenForEligibility(parents)) {
                if (owners.contains(unit.getId())) return Set.of();
                if (OrganizationUnitType.COMPANY_CODE.equals(unit.getOrganizationUnitType().getCode())
                        || !unit.getOrganizationUnitType().isActive()
                        || !unit.getOrganizationUnitStatus().hasCode(OrganizationUnitStatus.ACTIVE_CODE)
                        || date.isBefore(unit.getValidFrom())
                        || (unit.getValidTo() != null && !date.isBefore(unit.getValidTo()))) continue;
                owners.add(unit.getId());
                children.add(unit.getId());
            }
            parents = children;
        }
        return Set.copyOf(owners);
    }

    /** Locks the authoritative company/type/status rows for the lifetime of an authorized write. */
    @Transactional(propagation = Propagation.MANDATORY)
    public boolean lockEligibleCompanyForIdentityWrite(long organizationUnitId, LocalDate effectiveDate) {
        Objects.requireNonNull(effectiveDate, "Effective date is required");
        return organizationUnitId > 0 && organizationUnits.findForInitialization(organizationUnitId)
                .filter(unit -> OrganizationUnitType.COMPANY_CODE.equals(unit.getOrganizationUnitType().getCode()))
                .filter(unit -> unit.getOrganizationUnitType().isActive())
                .filter(unit -> unit.getOrganizationUnitStatus().hasCode(OrganizationUnitStatus.ACTIVE_CODE))
                .filter(unit -> !effectiveDate.isBefore(unit.getValidFrom())
                        && (unit.getValidTo() == null || effectiveDate.isBefore(unit.getValidTo())))
                .isPresent();
    }

    public record FacilityUnit(long id, String code, String ar, String fr, String en) {}

    @Transactional(propagation = Propagation.MANDATORY)
    public java.util.List<FacilityUnit> facilityUnits(long company, LocalDate date, long after, String prefix) {
        var ids = eligibleOperatingOwnerIds(company, date);
        if (ids.isEmpty()) return java.util.List.of();
        return organizationUnits.managementPage(ids, after, prefix, org.springframework.data.domain.PageRequest.of(0, 101))
                .stream().map(r -> new FacilityUnit(r.getId(), r.getCode(), r.getNameAr(), r.getNameFr(), r.getNameEn())).toList();
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public FacilityUnit recordedUnit(long company, long id, LocalDate date) {
        if (!eligibleOperatingOwnerIds(company, date).contains(id)) return null;
        return organizationUnits.findForEligibility(id)
                .map(r -> new FacilityUnit(r.getId(), r.getCode(), r.getNameAr(), r.getNameFr(), r.getNameEn())).orElse(null);
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public boolean lockFacilityUnit(long company, long id, LocalDate date) {
        Set<Long> visited = new HashSet<>();
        while (visited.add(id)) {
            var row = organizationUnits.findForInitialization(id).orElse(null);
            if (row == null || organizationUnits.currentEligibleId(id, date).isEmpty()) return false;
            if (OrganizationUnitType.COMPANY_CODE.equals(row.getOrganizationUnitType().getCode())) return id == company;
            if (row.getOrganizationUnit() == null) return false;
            id = row.getOrganizationUnit().getId();
        }
        return false;
    }

    public interface AssetDependencies {
        boolean referencesUnit(long unitId);
    }

    public interface TopologyDependencies {
        boolean referencesUnit(long unitId);
    }

    public interface AlarmDependencies {
        boolean referencesUnit(long unitId);
    }

    /** Recorded labels for an already-authorized company; never disclose units outside live eligible scope. */
    @Transactional(readOnly = true, propagation = Propagation.MANDATORY)
    public java.util.Map<Long, FacilityUnit> recordedUnits(long company, Set<Long> ids, LocalDate date) {
        Objects.requireNonNull(ids, "ids");
        if (ids.size() > 200 || ids.stream().anyMatch(id -> id == null || id <= 0))
            throw new IllegalArgumentException("Invalid unit reference batch");
        if (ids.isEmpty()) return java.util.Map.of();
        var admitted = new HashSet<>(eligibleOperatingOwnerIds(company, date));
        admitted.retainAll(ids);
        if (admitted.isEmpty()) return java.util.Map.of();
        var result = new java.util.HashMap<Long, FacilityUnit>();
        for (var row : organizationUnits.findRegisterUnits(admitted))
            result.put(row.getId(), new FacilityUnit(row.getId(), row.getCode(),
                    row.getNameAr(), row.getNameFr(), row.getNameEn()));
        return java.util.Map.copyOf(result);
    }

}
