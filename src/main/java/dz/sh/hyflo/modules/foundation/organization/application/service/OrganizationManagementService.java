/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : OrganizationManagementService
 * @CreatedOn   : 12-11-2026
 * @UpdatedOn   : 12-11-2026
 *
 * @Type        : Class
 * @Layer       : Application Service
 * @Module      : Modules / Foundation / Organization
 * @Package     : dz.sh.hyflo.modules.foundation.organization.application.service
 *
 * @Description : Executes scoped Organization and shared position use cases.
 */

package dz.sh.hyflo.modules.foundation.organization.application.service;

import dz.sh.hyflo.modules.foundation.reference.application.service.PartyGeographyService;
import dz.sh.hyflo.modules.coordination.audit.application.service.OrganizationManagementAuditService;
import dz.sh.hyflo.modules.coordination.audit.application.service.OrganizationManagementAuditService.Change;
import dz.sh.hyflo.modules.foundation.identity.application.service.OrganizationManagementAuthorizationService;
import dz.sh.hyflo.modules.foundation.identity.application.service.OrganizationManagementAuthorizationService.Actor;
import dz.sh.hyflo.modules.foundation.identity.application.service.SessionAuthenticationService.CurrentIdentity;
import dz.sh.hyflo.modules.foundation.organization.domain.model.*;
import dz.sh.hyflo.modules.foundation.organization.infrastructure.persistence.repository.*;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
public class OrganizationManagementService {
    private static final PageRequest PAGE = PageRequest.ofSize(101);
    private final OrganizationManagementAuthorizationService auth;
    private final OrganizationManagementAuditService audit;
    private final EmployeeAssignmentService placements;
    private final OrganizationUnitScopeService.AssetDependencies assetDependencies;
    private final OrganizationUnitScopeService.TopologyDependencies topologyDependencies;
    private final OrganizationUnitScopeService.AlarmDependencies alarmDependencies;
    private final OrganizationUnitRepository units;
    private final OrganizationUnitTypeRepository unitTypes;
    private final OrganizationUnitStatusRepository unitStatuses;
    private final PartyGeographyService geography;
    private final EmployeeRepository employees;
    private final EmployeeTypeRepository employeeTypes;
    private final EmployeeStatusRepository employeeStatuses;
    private final PositionRepository positions;
    private final PositionLevelRepository positionLevels;
    private final PositionStatusRepository positionStatuses;
    private final EmployeeAssignmentRepository assignments;
    private final AssignmentTypeRepository assignmentTypes;
    private final AssignmentStatusRepository assignmentStatuses;

    public record Names(String ar, String fr, String en) {}
    public record Person(String firstAr, String lastAr, String firstLt, String lastLt, String email, String phone, long typeId,
            PersonalFields personal) {}
    public record PersonalFields(LocalDate birthDate, String birthPlaceAr, String birthPlaceLt,
            String addressAr, String addressLt, Long birthLocalityId, Long addressLocalityId, Long nationalityCountryId) {}
    public record PositionDetails(Names titles, Names descriptions, long levelId, Long statusId) {}
    public record Page<T>(List<T> items, Long nextAfterId) {}
    public record UnitView(long id, String code, Names names, String label, Long parentId, long typeId,
            String typeCode, long statusId, String statusCode, LocalDate validFrom, LocalDate validTo) {}
    public record EmployeeView(long id, String employeeNumber, String firstNameAr, String lastNameAr, String firstNameLt,
            String lastNameLt, String email, String phone, long typeId, String statusCode, LocalDate hiredOn,
            LocalDate employmentEndsOn) {}
    public record PositionView(long id, String code, Names titles, Names descriptions, String label, long levelId,
            String levelCode, long statusId, String statusCode) {}
    public record AssignmentView(long id, long employeeId, long unitId, long positionId, long typeId, String statusCode,
            LocalDate validFrom, LocalDate validTo) {}
    public record LookupView(long id, String code, String label, Boolean active,
            Long countryId, String countryLabel, Long stateId, String stateLabel, Long districtId, String districtLabel) {
        public LookupView(long id, String code, String label, Boolean active) {
            this(id, code, label, active, null, null, null, null, null, null);
        }
    }

    public Page<UnitView> units(CurrentIdentity principal, long company, long after, String search, Locale locale) {
        auth.readCompany(principal, company);
        return page(units.managementPage(structuralUnits(company), cursor(after), prefix(search), PAGE).stream()
                .map(unit -> unitView(unit, locale)).toList(), UnitView::id);
    }

    public UnitView unit(CurrentIdentity principal, long company, long id, Locale locale) {
        auth.readCompany(principal, company);
        return unitView(ownedUnit(company, id, false), locale);
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public UnitView createUnit(CurrentIdentity principal, long company, String code, Names names, long parent,
            long typeId, long statusId, LocalDate end, String reason, Locale locale) {
        auth.writeCompany(principal, company);
        var owner = ownedUnit(company, parent, true);
        LocalDate start = today();
        requireEligibleAncestors(owner, start, end);
        var type = required(unitTypes.findById(typeId));
        var status = required(unitStatuses.findById(statusId));
        if (!type.isActive() || "COMPANY".equals(type.getCode()) || !status.hasCode("ACTIVE")) throw conflict();
        var row = new OrganizationUnit(code, names.ar(), names.fr(), names.en(), type, owner, start, end, status);
        var actor = auth.writeCompany(principal, company);
        units.save(row);
        record("unit.create", "OrganizationUnit", row.getId(), company, actor, reason,
                Change.value("parentId", null, parent), Change.value("typeId", null, typeId),
                Change.value("statusId", null, statusId), Change.value("validFrom", null, start), Change.value("validTo", null, end));
        return unitView(row, locale);
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public UnitView renameUnit(CurrentIdentity principal, long company, long id, Names names, Long typeId,
            Long statusId, String reason, Locale locale) {
        auth.writeCompany(principal, company);
        var row = ownedUnit(company, id, true);
        var priorType = row.getOrganizationUnitType();
        var priorStatus = row.getOrganizationUnitStatus();
        var type = typeId == null ? priorType : required(unitTypes.findById(typeId));
        var status = statusId == null ? priorStatus : required(unitStatuses.findById(statusId));
        if (!status.getId().equals(priorStatus.getId()) && (units.existsByOrganizationUnit_Id(id)
                || assignments.countUnendedForUnit(id, today()) != 0 || assetDependencies.referencesUnit(id)
                || topologyDependencies.referencesUnit(id) || alarmDependencies.referencesUnit(id))) throw conflict();
        var actor = auth.writeCompany(principal, company);
        var before = unitNames(row);
        row.reviseClassification(type, status);
        row.rename(names.ar(), names.fr(), names.en());
        record("unit.rename", "OrganizationUnit", id, company, actor, reason, Change.value("nameAr", before.ar(), names.ar()),
                Change.value("nameFr", before.fr(), names.fr()), Change.value("nameEn", before.en(), names.en()),
                Change.value("typeId", priorType.getId(), type.getId()), Change.value("statusId", priorStatus.getId(), status.getId()));
        return unitView(row, locale);
    }

    public Page<EmployeeView> employees(CurrentIdentity principal, long company, long after, String search) {
        auth.readCompany(principal, company);
        return page(employees.managementPage(structuralUnits(company), cursor(after), prefix(search), PAGE).stream()
                .map(OrganizationManagementService::employeeView).toList(), EmployeeView::id);
    }

    public EmployeeView employee(CurrentIdentity principal, long company, long id) {
        auth.readCompany(principal, company);
        return employeeView(ownedEmployee(company, id, false));
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public EmployeeView createEmployee(CurrentIdentity principal, long company, String number, Person person, LocalDate hired,
            LocalDate end, long unitId, long positionId, long assignmentTypeId, String reason) {
        auth.writeCompany(principal, company);
        LocalDate start = today();
        if (hired.isAfter(start) || (end != null && !end.isAfter(start))) throw new IllegalArgumentException();
        var unit = ownedUnit(company, unitId, true);
        requireEligibleAncestors(unit, start, end);
        var position = required(positions.lockActiveById(positionId));
        var employeeType = required(employeeTypes.findById(person.typeId()));
        var activeEmployee = required(employeeStatuses.findByCode("ACTIVE"));
        var assignmentType = required(assignmentTypes.findById(assignmentTypeId));
        var activeAssignment = required(assignmentStatuses.findByCode("ACTIVE"));
        var row = new Employee(number, person.firstAr(), person.lastAr(), person.firstLt(), person.lastLt(),
                hired, end, employeeType, activeEmployee);
        amend(row, person, employeeType, reason);
        var actor = auth.writeCompany(principal, company);
        employees.save(row);
        var assignment = placements.assign(row.getId(), unit, position, start, assignmentType, activeAssignment);
        recordEmployee(person, "employee.create", "Employee", row.getId(), company, actor, reason,
                Change.value("employeeTypeId", null, person.typeId()), Change.value("hiredOn", null, hired),
                Change.value("employmentEndsOn", null, end), Change.value("assignmentId", null, assignment.getId()),
                Change.value("unitId", null, unitId), Change.value("positionId", null, positionId),
                Change.privateField("directoryDetails"));
        return employeeView(row);
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public EmployeeView amendEmployee(CurrentIdentity principal, long company, long id, Person person, String reason) {
        auth.writeCompany(principal, company);
        var row = ownedEmployee(company, id, true);
        var type = required(employeeTypes.findById(person.typeId()));
        var prior = row.getEmployeeType().getId();
        amend(row, person, type, reason);
        var actor = auth.writeCompany(principal, company);
        recordEmployee(person, "employee.amend", "Employee", id, company, actor, reason, Change.value("employeeTypeId", prior, type.getId()),
                Change.privateField("directoryDetails"));
        return employeeView(row);
    }

    public Page<AssignmentView> assignments(CurrentIdentity principal, long company, long id, long after) {
        auth.readCompany(principal, company);
        ownedEmployee(company, id, false);
        return page(assignments.findByEmployeeIdAndIdGreaterThanOrderById(id, cursor(after), PAGE).stream()
                .map(OrganizationManagementService::assignmentView).toList(), AssignmentView::id);
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public AssignmentView transfer(CurrentIdentity principal, long company, long id, long unitId, long positionId,
            long typeId, LocalDate date, String reason) {
        auth.writeCompany(principal, company);
        if (date.isBefore(today())) throw new IllegalArgumentException();
        var employee = ownedEmployee(company, id, true);
        if (!employee.getEmployeeStatus().hasCode("ACTIVE")) throw conflict();
        var unit = ownedUnit(company, unitId, true);
        requireEligibleAncestors(unit, date, employee.getEmploymentEndsOn());
        var position = required(positions.lockActiveById(positionId));
        var type = required(assignmentTypes.findById(typeId));
        var active = required(assignmentStatuses.findByCode("ACTIVE"));
        var ended = required(assignmentStatuses.findByCode("ENDED"));
        var previous = currentAssignment(id, date);
        if (!previous.isEffectiveOn(today())) throw conflict();
        var actor = auth.writeCompany(principal, company);
        var row = placements.transfer(id, unit, position, date, type, active, ended);
        record("assignment.transfer", "EmployeeAssignment", row.getId(), company, actor, reason,
                Change.value("employeeId", null, id), Change.value("previousAssignmentId", null, previous.getId()),
                Change.value("unitId", previous.getOrganizationUnit().getId(), unitId),
                Change.value("positionId", previous.getPosition().getId(), positionId),
                Change.value("effectiveOn", null, date));
        return assignmentView(row);
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public EmployeeView terminate(CurrentIdentity principal, long company, long id, String reason) {
        auth.writeCompany(principal, company);
        var employee = ownedEmployee(company, id, true);
        var date = today();
        var current = currentAssignment(id, date);
        if (auth.isLinked(id)) throw conflict();
        var terminated = required(employeeStatuses.findByCode("TERMINATED"));
        var ended = required(assignmentStatuses.findByCode("ENDED"));
        var actor = auth.writeCompany(principal, company);
        var previousEnd = employee.getEmploymentEndsOn();
        employee.terminateOn(date, terminated);
        current.endOn(date, ended);
        record("employee.terminate", "Employee", id, company, actor, reason,
                Change.value("employmentEndsOn", previousEnd, date),
                Change.value("status", "ACTIVE", "TERMINATED"), Change.value("assignmentId", null, current.getId()));
        return employeeView(employee);
    }

    public Page<PositionView> positions(CurrentIdentity principal, Long company, long after, String search, Locale locale) {
        if (company == null) auth.readPositions(principal);
        else auth.readCompany(principal, company);
        return page(positions.managementPage(cursor(after), prefix(search), company != null, PAGE).stream()
                .map(position -> positionView(position, locale)).toList(), PositionView::id);
    }

    public PositionView position(CurrentIdentity principal, long id, Locale locale) {
        auth.readPositions(principal);
        return positionView(positions.findById(id).orElseThrow(OrganizationManagementService::denied), locale);
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public PositionView createPosition(CurrentIdentity principal, String code, PositionDetails fields, String reason, Locale locale) {
        auth.writePositions(principal);
        var level = required(positionLevels.findById(fields.levelId()));
        var status = required(positionStatuses.findByCode("ACTIVE"));
        if (fields.statusId() != null && !fields.statusId().equals(status.getId())) {
            status = required(positionStatuses.findByCode("INACTIVE"));
            if (!fields.statusId().equals(status.getId())) throw conflict();
        }
        var names = fields.titles();
        var desc = fields.descriptions();
        var row = new Position(code, names.ar(), names.fr(), names.en(), desc.ar(), desc.fr(), desc.en(), level, status);
        var actor = auth.writePositions(principal);
        positions.save(row);
        record("position.create", "Position", row.getId(), null, actor, reason,
                Change.value("code", null, code), Change.value("levelId", null, level.getId()), Change.value("status", null, status.getCode()));
        return positionView(row, locale);
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public PositionView amendPosition(CurrentIdentity principal, long id, PositionDetails fields, String reason, Locale locale) {
        auth.writePositions(principal);
        var row = positions.lockById(id).orElseThrow(OrganizationManagementService::denied);
        var level = required(positionLevels.findById(fields.levelId()));
        var names = fields.titles();
        var desc = fields.descriptions();
        var actor = auth.writePositions(principal);
        var priorStatus = row.getPositionStatus();
        if (fields.statusId() != null && !fields.statusId().equals(priorStatus.getId())) {
            var inactive = vacantInactiveStatus(id);
            if (!fields.statusId().equals(inactive.getId())) throw conflict();
            row.amendStatus(inactive);
        }
        var prior = row.getPositionLevel().getId();
        var priorTitles = positionTitles(row);
        row.amend(names.ar(), names.fr(), names.en(), desc.ar(), desc.fr(), desc.en(), level);
        record("position.amend", "Position", id, null, actor, reason,
                Change.value("levelId", prior, level.getId()), Change.value("titleAr", priorTitles.ar(), names.ar()),
                Change.value("titleFr", priorTitles.fr(), names.fr()), Change.value("titleEn", priorTitles.en(), names.en()),
                Change.privateField("description"), Change.value("statusId", priorStatus.getId(), row.getPositionStatus().getId()));
        return positionView(row, locale);
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public PositionView deactivate(CurrentIdentity principal, long id, String reason, Locale locale) {
        auth.writePositions(principal);
        var row = positions.lockById(id).orElseThrow(OrganizationManagementService::denied);
        var inactive = vacantInactiveStatus(id);
        var actor = auth.writePositions(principal);
        row.deactivate(inactive);
        record("position.deactivate", "Position", id, null, actor, reason, Change.value("status", "ACTIVE", "INACTIVE"));
        return positionView(row, locale);
    }

    private PositionStatus vacantInactiveStatus(long id) {
        if (assignments.countUnendedForPosition(id, today()) != 0) throw conflict();
        return required(positionStatuses.findByCode("INACTIVE"));
    }

    public Page<LookupView> lookups(CurrentIdentity principal, Long company, String catalog, long after, Locale locale) {
        return lookups(principal, company, catalog, after, null, null, null, null, locale);
    }

    public Page<LookupView> lookups(CurrentIdentity principal, Long company, String catalog, long after,
            String search, Long stateId, Long districtId, Long selectedId, Locale locale) {
        if (company == null) {
            auth.readPositions(principal);
            if (!Set.of("position-levels", "position-statuses").contains(catalog)) throw denied();
        } else if (Set.of("countries", "states", "districts", "localities").contains(catalog)) {
            auth.readPersonalDetails(principal, company);
            return page(geography.geography(catalog, cursor(after), search, stateId, districtId, selectedId).stream()
                    .map(e -> geographyLookup(e, locale)).toList(), LookupView::id);
        } else auth.readCompany(principal, company);
        if (search != null || stateId != null || districtId != null || selectedId != null) throw new IllegalArgumentException();
        long id = cursor(after);
        var records = switch (catalog) {
            case "unit-types" -> unitTypes.findByIdGreaterThanOrderById(id, PAGE).stream()
                    .map(row -> lookup(row.getId(), row.getCode(), row.getNameAr(), row.getNameFr(), row.getNameEn(), row.isActive(), locale)).toList();
            case "unit-statuses" -> unitStatuses.findByIdGreaterThanOrderById(id, PAGE).stream()
                    .map(row -> lookup(row.getId(), row.getCode(), row.getNameAr(), row.getNameFr(), row.getNameEn(), row.hasCode("ACTIVE"), locale)).toList();
            case "employee-types" -> employeeTypes.findByIdGreaterThanOrderById(id, PAGE).stream()
                    .map(row -> lookup(row.getId(), row.getCode(), row.getNameAr(), row.getNameFr(), row.getNameEn(), null, locale)).toList();
            case "employee-statuses" -> employeeStatuses.findByIdGreaterThanOrderById(id, PAGE).stream()
                    .map(row -> lookup(row.getId(), row.getCode(), row.getNameAr(), row.getNameFr(), row.getNameEn(), row.hasCode("ACTIVE"), locale)).toList();
            case "position-levels" -> positionLevels.findByIdGreaterThanOrderById(id, PAGE).stream()
                    .map(row -> lookup(row.getId(), row.getCode(), row.getNameAr(), row.getNameFr(), row.getNameEn(), null, locale)).toList();
            case "position-statuses" -> positionStatuses.findByIdGreaterThanOrderById(id, PAGE).stream()
                    .map(row -> lookup(row.getId(), row.getCode(), row.getNameAr(), row.getNameFr(), row.getNameEn(), row.hasCode("ACTIVE"), locale)).toList();
            case "assignment-types" -> assignmentTypes.findByIdGreaterThanOrderById(id, PAGE).stream()
                    .map(row -> lookup(row.getId(), row.getCode(), row.getNameAr(), row.getNameFr(), row.getNameEn(), null, locale)).toList();
            case "assignment-statuses" -> assignmentStatuses.findByIdGreaterThanOrderById(id, PAGE).stream()
                    .map(row -> lookup(row.getId(), row.getCode(), row.getNameAr(), row.getNameFr(), row.getNameEn(), row.hasCode("ACTIVE"), locale)).toList();
            default -> throw denied();
        };
        return page(records, LookupView::id);
    }

    private Set<Long> structuralUnits(long company) {
        ownedUnit(company, company, false);
        Set<Long> owned = new HashSet<>();
        owned.add(company);
        Set<Long> frontier = Set.of(company);
        while (!frontier.isEmpty()) {
            Set<Long> next = new HashSet<>();
            for (var child : units.structuralChildren(frontier)) {
                if ("COMPANY".equals(child.getOrganizationUnitType().getCode())) continue;
                if (!owned.add(child.getId())) throw denied();
                next.add(child.getId());
            }
            frontier = next;
        }
        return owned;
    }

    private OrganizationUnit ownedUnit(long company, long id, boolean lock) {
        var unit = (lock ? units.lockById(id) : units.findForInitialization(id))
                .orElseThrow(OrganizationManagementService::denied);
        Set<Long> visited = new HashSet<>();
        var ancestor = unit;
        while (true) {
            long key = ancestor.getId();
            if (!visited.add(key)) throw denied();
            boolean isCompany = "COMPANY".equals(ancestor.getOrganizationUnitType().getCode());
            if (isCompany) {
                if (key != company || ancestor.getParentUnit() != null) throw denied();
                return unit;
            }
            if (ancestor.getParentUnit() == null) throw denied();
            ancestor = units.findForInitialization(ancestor.getParentUnit().getId()).orElseThrow(OrganizationManagementService::denied);
        }
    }

    private Employee ownedEmployee(long company, long id, boolean lock) {
        var scope = structuralUnits(company);
        var employee = employees.findOwned(id, scope).orElseThrow(OrganizationManagementService::denied);
        if (!lock) return employee;
        employees.findByIdForUpdate(id).orElseThrow(OrganizationManagementService::denied);
        return employees.findOwned(id, scope).orElseThrow(OrganizationManagementService::denied);
    }

    private void requireEligibleAncestors(OrganizationUnit unit, LocalDate start, LocalDate end) {
        // A transfer may already have traversed this unit before acquiring its write lock.
        if (units.currentEligibleId(unit.getId(), start).isEmpty()) throw conflict();
        for (var current = unit; current != null; current = current.getParentUnit()) {
            if (!current.getOrganizationUnitType().isActive() || !current.getOrganizationUnitStatus().hasCode("ACTIVE")
                    || start.isBefore(current.getValidFrom()) || (current.getValidTo() != null &&
                    (end == null || end.isAfter(current.getValidTo()) || !start.isBefore(current.getValidTo())))) throw conflict();
        }
    }

    private EmployeeAssignment currentAssignment(long id, LocalDate date) {
        var rows = assignments.findCurrentOrFutureForUpdate(id, date);
        if (rows.size() != 1 || !rows.getFirst().isEffectiveOn(date)
                || !rows.getFirst().getValidFrom().isBefore(date)
                || !rows.getFirst().getAssignmentStatus().hasCode("ACTIVE")) throw conflict();
        return rows.getFirst();
    }

    public PersonalFields personalDetails(CurrentIdentity principal, long company, long id) {
        auth.readPersonalDetails(principal, company);
        var row = ownedEmployee(company, id, false);
        return new PersonalFields(row.getBirthDate(), row.getBirthPlaceAr(), row.getBirthPlaceLt(),
                row.getAddressAr(), row.getAddressLt(), row.getBirthLocalityId(), row.getAddressLocalityId(),
                row.getNationalityCountryId());
    }

    private static void rejectPrivateReason(String reason, LocalDate birth, String... text) {
        if (birth != null && reason.contains(birth.toString())) throw new IllegalArgumentException();
        String normalized = reason.toLowerCase(Locale.ROOT);
        for (String value : text) {
            if (value == null || value.isBlank()) continue;
            String field = value.strip().toLowerCase(Locale.ROOT);
            if (java.util.regex.Pattern.compile("(?<![\\p{L}\\p{N}])" + java.util.regex.Pattern.quote(field)
                    + "(?![\\p{L}\\p{N}])").matcher(normalized).find()) {
                throw new IllegalArgumentException();
            }
        }
    }

    private static Long changed(Long before, Long after) {
        return java.util.Objects.equals(before, after) ? null : after;
    }

    private void amend(Employee row, Person person, EmployeeType type, String reason) {
        rejectPrivateReason(reason, row.getBirthDate(), row.getBirthPlaceAr(), row.getBirthPlaceLt(),
                row.getAddressAr(), row.getAddressLt());
        row.amendDirectoryDetails(person.firstAr(), person.lastAr(), person.firstLt(), person.lastLt(),
                person.email(), person.phone(), type);
        var p = person.personal();
        if (p == null) return;
        rejectPrivateReason(reason, p.birthDate(), p.birthPlaceAr(), p.birthPlaceLt(), p.addressAr(), p.addressLt());
        geography.validateIndependentSelections(changed(row.getNationalityCountryId(), p.nationalityCountryId()),
                changed(row.getBirthLocalityId(), p.birthLocalityId()), changed(row.getAddressLocalityId(), p.addressLocalityId()));
        row.updatePersonalDetails(p.birthDate(), p.birthPlaceAr(), p.birthPlaceLt(), p.addressAr(), p.addressLt(),
                row.getEmail(), row.getPhone(), p.birthLocalityId(), p.addressLocalityId(), p.nationalityCountryId(),
                row.getPictureFileId());
    }

    private static UnitView unitView(OrganizationUnit row, Locale locale) {
        var names = unitNames(row);
        return new UnitView(row.getId(), row.getCode(), names, label(names, row.getCode(), locale),
                row.getParentUnit() == null ? null : row.getParentUnit().getId(), row.getOrganizationUnitType().getId(),
                row.getOrganizationUnitType().getCode(), row.getOrganizationUnitStatus().getId(),
                row.getOrganizationUnitStatus().getCode(), row.getValidFrom(), row.getValidTo());
    }

    private static Names unitNames(OrganizationUnit row) {
        return new Names(row.getNameAr(), row.getNameFr(), row.getNameEn());
    }

    private static EmployeeView employeeView(Employee row) {
        return new EmployeeView(row.getId(), row.getEmployeeNumber(), row.getFirstNameAr(), row.getLastNameAr(),
                row.getFirstNameLt(), row.getLastNameLt(), row.getEmail(), row.getPhone(), row.getEmployeeType().getId(),
                row.getEmployeeStatus().getCode(), row.getHiredOn(), row.getEmploymentEndsOn());
    }

    private static Names positionTitles(Position row) {
        return new Names(row.getTitleAr(), row.getTitleFr(), row.getTitleEn());
    }

    private static PositionView positionView(Position row, Locale locale) {
        var titles = positionTitles(row);
        return new PositionView(row.getId(), row.getCode(), titles,
                new Names(row.getDescriptionAr(), row.getDescriptionFr(), row.getDescriptionEn()), label(titles, row.getCode(), locale),
                row.getPositionLevel().getId(), row.getPositionLevel().getCode(),
                row.getPositionStatus().getId(), row.getPositionStatus().getCode());
    }

    private static AssignmentView assignmentView(EmployeeAssignment row) {
        return new AssignmentView(row.getId(), row.getEmployee().getId(), row.getOrganizationUnit().getId(),
                row.getPosition().getId(), row.getAssignmentType().getId(), row.getAssignmentStatus().getCode(),
                row.getValidFrom(), row.getValidTo());
    }

    private static LookupView geographyLookup(PartyGeographyService.GeographyEntry row, Locale locale) {
        var choice = row.choice();
        return new LookupView(choice.id(), choice.code(), geographyLabel(choice, locale), true,
                geographyId(row.country()), geographyLabel(row.country(), locale),
                geographyId(row.state()), geographyLabel(row.state(), locale),
                geographyId(row.district()), geographyLabel(row.district(), locale));
    }

    private static Long geographyId(PartyGeographyService.GeographyName row) {
        return row == null ? null : row.id();
    }

    private static String geographyLabel(PartyGeographyService.GeographyName row, Locale locale) {
        return row == null ? null : label(new Names(row.ar(), row.fr(), row.en()), row.code(), locale);
    }

    private static LookupView lookup(long id, String code, String ar, String fr, String en, Boolean active, Locale locale) {
        return new LookupView(id, code, label(new Names(ar, fr, en), code, locale), active);
    }

    private static String label(Names names, String code, Locale locale) {
        String selected = switch (locale.getLanguage()) {
            case "ar" -> names.ar();
            case "fr" -> names.fr();
            default -> names.en();
        };
        for (var value : new String[] {selected, names.en(), names.fr(), names.ar()})
            if (value != null && !value.isBlank()) return value;
        return code;
    }

    private static String prefix(String search) {
        if (search == null) return "%";
        String value = search.strip().toLowerCase(Locale.ROOT);
        if (value.length() > 120) throw new IllegalArgumentException();
        return value.replace("!", "!!").replace("%", "!%").replace("_", "!_") + "%";
    }

    private static long cursor(long after) {
        if (after < 0) throw new IllegalArgumentException();
        return after;
    }

    private static <T> Page<T> page(List<T> values, java.util.function.ToLongFunction<T> id) {
        if (values.size() <= 100) return new Page<>(values, null);
        return new Page<>(List.copyOf(values.subList(0, 100)), id.applyAsLong(values.get(99)));
    }

    private void recordEmployee(Person person, String operation, String target, long id, long company,
            Actor actor, String reason, Change... fields) {
        var changes = new java.util.ArrayList<>(List.of(fields));
        if (person.personal() != null) changes.add(Change.privateField("personalDetails"));
        record(operation, target, id, company, actor, reason, changes.toArray(Change[]::new));
    }

    private void record(String operation, String target, long id, Long company, Actor actor, String reason, Change... fields) {
        audit.management(operation, target, id, company, actor.id(), actor.name(), reason, UUID.randomUUID().toString(), List.of(fields));
    }

    private static LocalDate today() { return LocalDate.now(ZoneOffset.UTC); }
    private static <T> T required(Optional<T> value) { return value.orElseThrow(OrganizationManagementService::conflict); }
    private static IllegalStateException conflict() { return new IllegalStateException("Organization operation rejected"); }
    private static AccessDeniedException denied() { return new AccessDeniedException("Access denied"); }
}
