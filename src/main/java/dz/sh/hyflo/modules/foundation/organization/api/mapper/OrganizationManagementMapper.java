/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : OrganizationManagementMapper
 * @CreatedOn   : 12-11-2026
 * @UpdatedOn   : 12-11-2026
 *
 * @Type        : Class
 * @Layer       : Mapper
 * @Module      : Modules / Foundation / Organization
 * @Package     : dz.sh.hyflo.modules.foundation.organization.api.mapper
 *
 * @Description : Maps scalar Organization projections to REST records.
 */

package dz.sh.hyflo.modules.foundation.organization.api.mapper;

import dz.sh.hyflo.modules.foundation.organization.api.request.OrganizationManagementRequests.PersonalDetails;
import dz.sh.hyflo.modules.foundation.organization.api.response.OrganizationManagementResponses.*;
import dz.sh.hyflo.modules.foundation.organization.application.service.OrganizationManagementService.*;

public final class OrganizationManagementMapper {
    private OrganizationManagementMapper() {}

    public static Unit unit(UnitView row) {
        return new Unit(row.id(), row.code(), row.names().ar(), row.names().fr(), row.names().en(), row.label(), row.parentId(), row.typeId(), row.typeCode(), row.statusId(), row.statusCode(), row.validFrom(), row.validTo());
    }

    public static UnitPage unitPage(Page<UnitView> page) {
        return new UnitPage(page.items().stream().map(OrganizationManagementMapper::unit).toList(), page.nextAfterId());
    }

    public static EmployeeRecord employee(EmployeeView row) {
        return new EmployeeRecord(row.id(), row.employeeNumber(), row.firstNameAr(), row.lastNameAr(), row.firstNameLt(), row.lastNameLt(), row.email(), row.phone(), row.typeId(), row.statusCode(), row.hiredOn(), row.employmentEndsOn());
    }

    public static EmployeeRecordPage employeePage(Page<EmployeeView> page) {
        return new EmployeeRecordPage(page.items().stream().map(OrganizationManagementMapper::employee).toList(), page.nextAfterId());
    }

    public static PositionRecord position(PositionView row) {
        return new PositionRecord(row.id(), row.code(), row.titles().ar(), row.titles().fr(), row.titles().en(), row.descriptions().ar(), row.descriptions().fr(), row.descriptions().en(), row.label(), row.levelId(), row.levelCode(), row.statusId(), row.statusCode());
    }

    public static PositionRecordPage positionPage(Page<PositionView> page) {
        return new PositionRecordPage(page.items().stream().map(OrganizationManagementMapper::position).toList(), page.nextAfterId());
    }

    public static Assignment assignment(AssignmentView row) {
        return new Assignment(row.id(), row.employeeId(), row.unitId(), row.positionId(), row.typeId(), row.statusCode(), row.validFrom(), row.validTo());
    }

    public static AssignmentPage assignmentPage(Page<AssignmentView> page) {
        return new AssignmentPage(page.items().stream().map(OrganizationManagementMapper::assignment).toList(), page.nextAfterId());
    }

    public static LookupEntry lookup(LookupView row) {
        return new LookupEntry(row.id(), row.code(), row.label(), row.active(),
                row.countryId(), row.countryLabel(), row.stateId(), row.stateLabel(), row.districtId(), row.districtLabel());
    }

    public static LookupEntryPage lookupPage(Page<LookupView> page) {
        return new LookupEntryPage(page.items().stream().map(OrganizationManagementMapper::lookup).toList(), page.nextAfterId());
    }

    public static PersonalFields personal(PersonalDetails row) {
        return row == null ? null : new PersonalFields(row.birthDate(), row.birthPlaceAr(), row.birthPlaceLt(),
                row.addressAr(), row.addressLt(), row.birthLocalityId(), row.addressLocalityId(), row.nationalityCountryId());
    }

    public static EmployeePersonalDetails details(long id, PersonalFields row) {
        return new EmployeePersonalDetails(id, row.birthDate(), row.birthPlaceAr(), row.birthPlaceLt(),
                row.addressAr(), row.addressLt(), row.birthLocalityId(), row.addressLocalityId(), row.nationalityCountryId());
    }
}
