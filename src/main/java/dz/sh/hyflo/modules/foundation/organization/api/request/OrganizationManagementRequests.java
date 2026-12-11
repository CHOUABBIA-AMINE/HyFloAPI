/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : OrganizationManagementRequests
 * @CreatedOn   : 12-11-2026
 * @UpdatedOn   : 12-11-2026
 *
 * @Type        : Class
 * @Layer       : Request
 * @Module      : Modules / Foundation / Organization
 * @Package     : dz.sh.hyflo.modules.foundation.organization.api.request
 *
 * @Description : Declares validated Organization command payloads.
 */

package dz.sh.hyflo.modules.foundation.organization.api.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public final class OrganizationManagementRequests {
    private OrganizationManagementRequests() {}

    public record UnitCreate(
            @NotBlank @Size(max = 64) String code, @Size(max = 120) String nameAr,
            @Size(max = 120) String nameFr, @Size(max = 120) String nameEn, @Positive long parentId,
            @Positive long typeId, @Positive long statusId, LocalDate validTo,
            @NotBlank @Size(max = 255) String reason) {}
    public record UnitAmend(
            @Size(max = 120) String nameAr, @Size(max = 120) String nameFr, @Size(max = 120) String nameEn,
            @NotBlank @Size(max = 255) String reason) {}
    public record EmployeeCreate(
            @NotBlank @Size(max = 64) String employeeNumber, @Size(max = 120) String firstNameAr,
            @Size(max = 120) String lastNameAr, @Size(max = 120) String firstNameLt,
            @Size(max = 120) String lastNameLt, @Email @Size(max = 254) String email,
            @Size(max = 80) String phone, @Positive long employeeTypeId, @NotNull LocalDate hiredOn,
            LocalDate employmentEndsOn, @Positive long unitId, @Positive long positionId,
            @Positive long assignmentTypeId, @NotBlank @Size(max = 255) String reason) {}
    public record EmployeeAmend(
            @Size(max = 120) String firstNameAr, @Size(max = 120) String lastNameAr,
            @Size(max = 120) String firstNameLt, @Size(max = 120) String lastNameLt,
            @Email @Size(max = 254) String email, @Size(max = 80) String phone, @Positive long employeeTypeId,
            @NotBlank @Size(max = 255) String reason) {}
    public record AssignmentTransfer(
            @Positive long unitId, @Positive long positionId, @Positive long assignmentTypeId,
            @NotNull LocalDate effectiveOn, @NotBlank @Size(max = 255) String reason) {}
    public record EmployeeTerminate(
            @NotBlank @Size(max = 255) String reason) {}
    public record PositionCreate(
            @NotBlank @Size(max = 64) String code, @Size(max = 120) String titleAr,
            @Size(max = 120) String titleFr, @Size(max = 120) String titleEn,
            @Size(max = 2000) String descriptionAr, @Size(max = 2000) String descriptionFr,
            @Size(max = 2000) String descriptionEn, @Positive long positionLevelId,
            @NotBlank @Size(max = 255) String reason) {}
    public record PositionAmend(
            @Size(max = 120) String titleAr, @Size(max = 120) String titleFr, @Size(max = 120) String titleEn,
            @Size(max = 2000) String descriptionAr, @Size(max = 2000) String descriptionFr,
            @Size(max = 2000) String descriptionEn, @Positive long positionLevelId,
            @NotBlank @Size(max = 255) String reason) {}
    public record PositionDeactivate(
            @NotBlank @Size(max = 255) String reason) {}
}
