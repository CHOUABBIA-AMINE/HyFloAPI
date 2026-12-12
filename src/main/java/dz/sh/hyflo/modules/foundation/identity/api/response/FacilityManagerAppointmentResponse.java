/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : FacilityManagerAppointmentResponse
 * @CreatedOn   : 12-12-2026
 * @UpdatedOn   : 12-12-2026
 *
 * @Type        : Class
 * @Layer       : Response
 * @Module      : Modules / Foundation / Identity
 * @Package     : dz.sh.hyflo.modules.foundation.identity.api.response
 *
 * @Description : Returns both grants of a successful appointment.
 */

package dz.sh.hyflo.modules.foundation.identity.api.response;

public record FacilityManagerAppointmentResponse(UserRoleGrantResponse readGrant, UserRoleGrantResponse manageGrant) {}
