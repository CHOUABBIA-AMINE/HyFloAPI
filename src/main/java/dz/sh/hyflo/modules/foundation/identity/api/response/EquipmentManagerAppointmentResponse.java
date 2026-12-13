/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : EquipmentManagerAppointmentResponse
 * @CreatedOn   : 12-13-2026
 * @UpdatedOn   : 12-13-2026
 *
 * @Type        : Class
 * @Layer       : Response
 * @Module      : Modules / Foundation / Identity
 * @Package     : dz.sh.hyflo.modules.foundation.identity.api.response
 *
 * @Description : Supports authorized company equipment management.
 */

package dz.sh.hyflo.modules.foundation.identity.api.response;

public record EquipmentManagerAppointmentResponse(UserRoleGrantResponse readGrant, UserRoleGrantResponse manageGrant) {}
