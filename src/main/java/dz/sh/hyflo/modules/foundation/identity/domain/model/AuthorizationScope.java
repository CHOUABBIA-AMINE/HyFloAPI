/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : AuthorizationScope
 * @CreatedOn   : 11-24-2026
 * @UpdatedOn   : 11-24-2026
 *
 * @Type        : Class
 * @Layer       : Model
 * @Module      : Modules / Foundation / Identity
 * @Package     : dz.sh.hyflo.modules.foundation.identity.domain.model
 *
 * @Description : Defines the company and resource boundary of a role grant.
 *
 */

package dz.sh.hyflo.modules.foundation.identity.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Embeddable
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AuthorizationScope {

    public static final String GLOBAL = "GLOBAL";
    public static final String REGION = "REGION";
    public static final String PIPELINE = "PIPELINE";
    public static final String PIPELINE_SYSTEM = "PIPELINE_SYSTEM";
    public static final String INFRASTRUCTURE = "INFRASTRUCTURE";

    @Column(name = "F_05", length = 16, nullable = false, updatable = false)
    private String scopeType;

    @NotNull
    @Positive
    @Column(name = "F_06", nullable = false, updatable = false)
    private Long organizationUnitId;

    @Column(name = "F_07", updatable = false)
    private Long scopeReferenceId;

    private AuthorizationScope(String scopeType, long organizationUnitId, Long scopeReferenceId) {
        if (organizationUnitId <= 0 || (scopeReferenceId != null && scopeReferenceId <= 0)) {
            throw new IllegalArgumentException("Scope references must be positive");
        }
        this.scopeType = scopeType;
        this.organizationUnitId = organizationUnitId;
        this.scopeReferenceId = scopeReferenceId;
    }

    public static AuthorizationScope global(long organizationUnitId) {
        return new AuthorizationScope(GLOBAL, organizationUnitId, null);
    }

    public static AuthorizationScope region(long organizationUnitId, long regionId) {
        return new AuthorizationScope(REGION, organizationUnitId, regionId);
    }

    public static AuthorizationScope pipeline(long organizationUnitId, long pipelineId) {
        return new AuthorizationScope(PIPELINE, organizationUnitId, pipelineId);
    }

    public static AuthorizationScope pipelineSystem(long organizationUnitId, long systemId) {
        return new AuthorizationScope(PIPELINE_SYSTEM, organizationUnitId, systemId);
    }

    public static AuthorizationScope infrastructure(long organizationUnitId, long infrastructureId) {
        return new AuthorizationScope(INFRASTRUCTURE, organizationUnitId, infrastructureId);
    }

    public long getOrganizationUnitId() {
        return organizationUnitId;
    }
}
