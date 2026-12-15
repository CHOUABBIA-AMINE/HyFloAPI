/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : OrganizationManagementResponses
 * @CreatedOn   : 12-11-2026
 * @UpdatedOn   : 12-11-2026
 *
 * @Type        : Class
 * @Layer       : Response
 * @Module      : Modules / Foundation / Organization
 * @Package     : dz.sh.hyflo.modules.foundation.organization.api.response
 *
 * @Description : Declares explicit Organization projections and bounded pages.
 */

package dz.sh.hyflo.modules.foundation.organization.api.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import java.time.LocalDate;

public final class OrganizationManagementResponses {
    private OrganizationManagementResponses() {}

    public record Unit(
            long id, String code, String nameAr, String nameFr, String nameEn, String label, Long parentId,
            long typeId, String typeCode, long statusId, String statusCode, LocalDate validFrom, LocalDate validTo) {}
    public record EmployeePersonalDetails(long employeeId, LocalDate birthDate, String birthPlaceAr,
            String birthPlaceLt, String addressAr, String addressLt, Long birthLocalityId,
            Long addressLocalityId, Long nationalityCountryId) {}
    public record EmployeeRecord(
            long id, String employeeNumber, String firstNameAr, String lastNameAr, String firstNameLt,
            String lastNameLt, String email, String phone, long employeeTypeId, String statusCode,
            LocalDate hiredOn, LocalDate employmentEndsOn) {}
    public record PositionRecord(
            long id, String code, String titleAr, String titleFr, String titleEn, String descriptionAr,
            String descriptionFr, String descriptionEn, String label, long levelId, String levelCode, long statusId,
            String statusCode) {}
    public record Assignment(
            long id, long employeeId, long unitId, long positionId, long assignmentTypeId, String statusCode,
            LocalDate validFrom, LocalDate validTo) {}
    @Schema(name = "OrganizationLookupEntry")
    public record LookupEntry(
            long id, String code, String label, Boolean active,
            @JsonInclude(JsonInclude.Include.NON_NULL) Long countryId,
            @JsonInclude(JsonInclude.Include.NON_NULL) String countryLabel,
            @JsonInclude(JsonInclude.Include.NON_NULL) Long stateId,
            @JsonInclude(JsonInclude.Include.NON_NULL) String stateLabel,
            @JsonInclude(JsonInclude.Include.NON_NULL) Long districtId,
            @JsonInclude(JsonInclude.Include.NON_NULL) String districtLabel) {}

    public record UnitPage(
            List<Unit> items, Long nextAfterId) {}
    public record EmployeeRecordPage(
            List<EmployeeRecord> items, Long nextAfterId) {}
    public record PositionRecordPage(
            List<PositionRecord> items, Long nextAfterId) {}
    public record AssignmentPage(
            List<Assignment> items, Long nextAfterId) {}
    @Schema(name = "OrganizationLookupEntryPage")
    public record LookupEntryPage(
            List<LookupEntry> items, Long nextAfterId) {}
}
