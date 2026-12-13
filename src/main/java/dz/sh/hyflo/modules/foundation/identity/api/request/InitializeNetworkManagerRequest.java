/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : InitializeNetworkManagerRequest
 * @CreatedOn   : 12-13-2026
 * @UpdatedOn   : 12-13-2026
 *
 * @Type        : Class
 * @Layer       : Request
 * @Module      : Modules / Foundation / Identity
 * @Package     : dz.sh.hyflo.modules.foundation.identity.api.request
 *
 * @Description : Supports authorized company network management.
 */

package dz.sh.hyflo.modules.foundation.identity.api.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record InitializeNetworkManagerRequest(@Positive long readRoleId, @Positive long manageRoleId,
        @NotBlank @Size(max = 255) String reason) {}
