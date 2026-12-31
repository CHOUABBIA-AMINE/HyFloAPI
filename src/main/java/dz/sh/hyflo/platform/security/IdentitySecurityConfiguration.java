/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : IdentitySecurityConfiguration
 * @CreatedOn   : 11-25-2026
 * @UpdatedOn   : 12-16-2026
 *
 * @Type        : Class
 * @Layer       : Configuration
 * @Module      : Platform / Security
 * @Package     : dz.sh.hyflo.platform.security
 *
 * @Description : Admits only the selected stateless Identity and technical HTTP surfaces.
 */

package dz.sh.hyflo.platform.security;

import dz.sh.hyflo.modules.foundation.identity.application.service.SessionAuthenticationService;
import dz.sh.hyflo.platform.exception.AuthenticationProblems;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AnonymousAuthenticationFilter;

@Configuration(proxyBeanMethods = false)
@EnableWebSecurity
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
public class IdentitySecurityConfiguration {

    @Bean
    SecurityFilterChain identitySecurityFilterChain(HttpSecurity http, JwtTokenService tokens,
            SessionAuthenticationService sessions) throws Exception {
        return http
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .requestCache(cache -> cache.disable())
                .csrf(csrf -> csrf.disable())
                .httpBasic(basic -> basic.disable())
                .formLogin(form -> form.disable())
                .rememberMe(remember -> remember.disable())
                .logout(logout -> logout.disable())
                .exceptionHandling(errors -> errors
                        .authenticationEntryPoint((request, response, failure) ->
                                AuthenticationProblems.write(response, HttpStatus.UNAUTHORIZED))
                        .accessDeniedHandler((request, response, failure) ->
                                AuthenticationProblems.write(response, HttpStatus.FORBIDDEN)))
                .authorizeHttpRequests(access -> access
                        .requestMatchers(HttpMethod.POST, "/v1/auth/login", "/v1/auth/refresh", "/v1/setup/initialize").permitAll()
                        .requestMatchers(HttpMethod.GET, "/v1/setup/status").permitAll()
                        .requestMatchers(HttpMethod.GET,
                                "/v1/identity/security-history/authentication",
                                "/v1/identity/security-history/account-lifecycle",
                                "/v1/identity/security-history/employee-associations",
                                "/v1/platform/security-history/role-definitions",
                                "/v1/platform/security-history/group-definitions",
                                "/v1/platform/security-history/capability-reconciliations",
                                "/v1/platform/security-history/unattributed-authentication").authenticated()
                        .requestMatchers(HttpMethod.GET, "/v1/platform/roles", "/v1/platform/permissions",
                                "/v1/platform/roles/{roleId}/permissions", "/v1/platform/groups", "/v1/platform/groups/{groupId}",
                                "/v1/platform/groups/{groupId}/memberships", "/v1/platform/groups/{groupId}/role-grants").authenticated()
                        .requestMatchers(HttpMethod.POST, "/v1/platform/roles", "/v1/platform/capabilities/reconcile",
                                "/v1/platform/roles/{roleId}/permissions/{permissionId}/associate",
                                "/v1/platform/roles/{roleId}/permissions/{permissionId}/remove",
                                "/v1/platform/roles/{roleId}/rename", "/v1/platform/roles/{roleId}/retire",
                                "/v1/platform/groups", "/v1/platform/groups/{groupId}/rename", "/v1/platform/groups/{groupId}/retire",
                                "/v1/platform/groups/{groupId}/memberships", "/v1/platform/groups/{groupId}/memberships/{membershipId}/revoke",
                                "/v1/platform/groups/{groupId}/role-grants", "/v1/platform/groups/{groupId}/role-grants/{grantId}/revoke").authenticated()
                        .requestMatchers(HttpMethod.POST, "/v1/auth/logout", "/v1/auth/password/change",
                                "/v1/auth/sessions/{sessionId}/revoke", "/v1/me/profile/email").authenticated()
                        .requestMatchers(HttpMethod.GET, "/v1/platform/facility-classification/categories",
                                "/v1/platform/facility-classification/types", "/v1/platform/map-places",
                                "/v1/network/map/places", "/v1/graphical-symbols",
                                "/v1/platform/facility-classification/symbols").authenticated()
                        .requestMatchers(HttpMethod.POST, "/v1/platform/facility-classification/categories",
                                "/v1/platform/map-places", "/v1/platform/map-places/{pointId}/publish",
                                "/v1/platform/map-places/{pointId}/withdraw",
                                "/v1/platform/facility-classification/symbols",
                                "/v1/platform/facility-classification/symbols/{symbolId}/retire",
                                "/v1/platform/facility-classification/types").authenticated()
                        .requestMatchers(HttpMethod.PUT, "/v1/platform/facility-classification/types/{typeId}/assignment",
                                "/v1/platform/map-places/{pointId}",
                                "/v1/platform/facility-classification/symbols/{symbolId}",
                                "/v1/platform/facility-classification/types/{typeId}/symbol").authenticated()
                        .requestMatchers(HttpMethod.GET, "/v1/organization/units", "/v1/organization/units/{unitId}",
                                "/v1/organization/employees", "/v1/organization/employees/{employeeId}",
                                "/v1/organization/employees/{employeeId}/personal-details",
                                "/v1/organization/employees/{employeeId}/assignments", "/v1/organization/positions",
                                "/v1/organization/lookups/{catalog}", "/v1/platform/positions",
                                "/v1/platform/positions/{positionId}", "/v1/platform/positions/lookups/{catalog}",
                                "/v1/platform/parties",
                                "/v1/platform/parties/{partyId}",
                                "/v1/platform/parties/lookups/{catalog}",
                                "/v1/platform/parties/{partyId}/addresses",
                                "/v1/platform/parties/{partyId}/contact-points",
                                "/v1/platform/parties/{partyId}/role-assignments").authenticated()
                        .requestMatchers(HttpMethod.POST, "/v1/organization/units", "/v1/organization/employees",
                                "/v1/organization/employees/{employeeId}/terminate",
                                "/v1/organization/employees/{employeeId}/assignments/transfer",
                                "/v1/platform/positions", "/v1/platform/positions/{positionId}/deactivate",
                                "/v1/platform/parties",
                                "/v1/platform/parties/{partyId}/status",
                                "/v1/platform/parties/{partyId}/addresses",
                                "/v1/platform/parties/{partyId}/contact-points",
                                "/v1/platform/parties/{partyId}/role-assignments",
                                "/v1/platform/parties/{partyId}/role-assignments/{assignmentId}/end").authenticated()
                        .requestMatchers(HttpMethod.PUT, "/v1/organization/units/{unitId}",
                                "/v1/organization/employees/{employeeId}", "/v1/platform/positions/{positionId}",
                                "/v1/platform/parties/{partyId}",
                                "/v1/platform/parties/{partyId}/addresses/{addressId}",
                                "/v1/platform/parties/{partyId}/contact-points/{contactId}").authenticated()
                        .requestMatchers(HttpMethod.GET, "/actuator/health", "/actuator/health/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/v1/me", "/v1/me/profile", "/v1/me/permissions", "/v1/me/operating-scopes", "/v1/me/company-operating-scopes",
                                "/v1/workspace/network/contexts", "/v1/workspace/overview/inventory",
                                "/v1/workspace/network/assets/{assetId}", "/v1/workspace/network/pipelines/{pipelineId}/geometry",
                                "/v1/workspace/network/pipelines/{pipelineId}/schematic",
                                "/v1/workspace/network/pipelines/{pipelineId}/placements",
                                "/v1/workspace/network/assets/{assetId}/composition",
                                "/v1/workspace/network/pipelines/{pipelineId}/alarms",
                                "/v1/workspace/network/assets/{assetId}/alarms",
                                "/v1/overview/inventory", "/v1/network/graph", "/v1/network/schematic", "/v1/network/assets",
                                "/v1/network/assets/{assetId}", "/v1/network/pipelines",
                                "/v1/network/pipelines/{pipelineId}/geometry", "/v1/network/map/inventory", "/v1/network/map/pipelines",
                                "/v1/network/map/pipelines/{pipelineId}/geometry", "/v1/network/map/facilities",
                                "/v1/network/map/focus/{assetId}",
                                "/v1/auth/sessions",
                                "/v1/identity/user-statuses", "/v1/identity/roles",
                                "/v1/identity/permissions", "/v1/identity/roles/{roleId}/permissions",
                                "/v1/identity/actions", "/v1/identity/resource-types",
                                "/api-docs", "/api-docs/**",
                                "/swagger-ui.html", "/swagger-ui/**").authenticated()
                        .requestMatchers(HttpMethod.GET, "/v1/identity/users", "/v1/identity/users/{userId}",
                                "/v1/identity/users/{userId}/role-grants", "/v1/identity/users/{userId}/employee",
                                "/v1/identity/users/{userId}/platform-role-grants").authenticated()
                        .requestMatchers(HttpMethod.POST, "/v1/identity/users", "/v1/identity/users/{userId}/activate",
                                "/v1/identity/users/{userId}/suspend", "/v1/identity/users/{userId}/reactivate",
                                "/v1/identity/users/{userId}/disable",
                                "/v1/identity/users/{userId}/credential/initialize",
                                "/v1/identity/users/{userId}/credential/reset",
                                "/v1/identity/users/{userId}/sessions/revoke",
                                "/v1/identity/users/{userId}/role-grants",
                                "/v1/identity/users/{userId}/role-grants/alarm-reader-initialize",
                                "/v1/identity/users/{userId}/role-grants/alarm-acknowledger-initialize",
                                "/v1/identity/users/{userId}/role-grants/telemetry-initialize",
                                "/v1/identity/users/{userId}/role-grants/monitoring-initialize",
                                "/v1/identity/users/{userId}/role-grants/organization-manager-initialize",
                                "/v1/identity/users/{userId}/role-grants/{grantId}/revoke",
                                "/v1/identity/users/{userId}/platform-role-grants",
                                "/v1/identity/users/{userId}/platform-role-grants/map-curator-initialize",
                                "/v1/identity/users/{userId}/platform-role-grants/position-manager-initialize",
                                "/v1/identity/users/{userId}/platform-role-grants/party-manager-initialize",
                                "/v1/identity/users/{userId}/platform-role-grants/{grantId}/revoke",
                                "/v1/identity/users/{userId}/platform-account/suspend",
                                "/v1/identity/users/{userId}/platform-account/reactivate",
                                "/v1/identity/users/{userId}/platform-account/disable",
                                "/v1/identity/users/{userId}/platform-account/credential/reset",
                                "/v1/identity/users/{userId}/platform-account/sessions/revoke",
                                "/v1/identity/users/{userId}/employee/link", "/v1/identity/users/{userId}/employee/unlink").authenticated()
                        .requestMatchers(HttpMethod.GET,
                                "/v1/facilities",
                                "/v1/facilities/{facilityId}",
                                "/v1/facilities/lookups/{catalog}",
                                "/v1/facilities/{facilityId}/products",
                                "/v1/facilities/{facilityId}/children",
                                "/v1/facilities/{facilityId}/equipment",
                                "/v1/facilities/{facilityId}/connections",
                                "/v1/facilities/{facilityId}/configuration",
                                "/v1/facilities/{facilityId}/configuration/revisions",
                                "/v1/facilities/{facilityId}/configuration/revisions/{revisionId}",
                                "/v1/facilities/{facilityId}/parties").authenticated()
                        .requestMatchers(HttpMethod.POST,
                                "/v1/facilities",
                                "/v1/facilities/{facilityId}/products",
                                "/v1/facilities/{facilityId}/products/{associationId}/unlink",
                                "/v1/facilities/{facilityId}/parties",
                                "/v1/facilities/{facilityId}/parties/{associationId}/unlink",
                                "/v1/facilities/{facilityId}/connections",
                                "/v1/facilities/{facilityId}/connections/{connectionId}/unlink",
                                "/v1/identity/users/{userId}/role-grants/facility-manager-initialize").authenticated()
                        .requestMatchers(HttpMethod.PUT,
                                "/v1/facilities/{facilityId}/profile",
                                "/v1/facilities/{facilityId}/ownership",
                                "/v1/facilities/{facilityId}/status",
                                "/v1/facilities/{facilityId}/parent",
                                "/v1/facilities/{facilityId}/lifecycle",
                                "/v1/facilities/{facilityId}/configuration",
                                "/v1/facilities/{facilityId}/location").authenticated()
                        .requestMatchers(HttpMethod.GET,
                                "/v1/equipment",
                                "/v1/equipment/{equipmentId}",
                                "/v1/equipment/{equipmentId}/installations",
                                "/v1/equipment/{equipmentId}/attributes",
                                "/v1/equipment/{equipmentId}/ports",
                                "/v1/equipment/lookups/{catalog}").authenticated()
                        .requestMatchers(HttpMethod.POST,
                                "/v1/equipment",
                                "/v1/equipment/{equipmentId}/installations",
                                "/v1/equipment/{equipmentId}/attributes",
                                "/v1/equipment/{equipmentId}/ports",
                                "/v1/equipment/{equipmentId}/attributes/{valueId}/supersede",
                                "/v1/identity/users/{userId}/role-grants/equipment-manager-initialize").authenticated()
                        .requestMatchers(HttpMethod.PUT,
                                "/v1/equipment/{equipmentId}/profile",
                                "/v1/equipment/{equipmentId}/ownership",
                                "/v1/equipment/{equipmentId}/status",
                                "/v1/equipment/{equipmentId}/lifecycle",
                                "/v1/equipment/{equipmentId}/installations/{installationId}/commission",
                                "/v1/equipment/{equipmentId}/installations/{installationId}/remove",
                                "/v1/equipment/{equipmentId}/attributes/{valueId}/end").authenticated()
                        .requestMatchers(HttpMethod.GET,
                                "/v1/topology/systems",
                                "/v1/topology/pipelines",
                                "/v1/topology/pipelines/{pipelineId}",
                                "/v1/topology/systems/{systemId}",
                                "/v1/topology/systems/{systemId}/pipelines",
                                "/v1/topology/systems/{systemId}/pipelines/{pipelineId}",
                                "/v1/topology/systems/{systemId}/pipelines/{pipelineId}/segments",
                                "/v1/topology/systems/{systemId}/pipelines/{pipelineId}/segments/{segmentId}",
                                "/v1/topology/systems/{systemId}/pipelines/{pipelineId}/segments/{segmentId}/coordinates",
                                "/v1/topology/systems/{systemId}/nodes",
                                "/v1/topology/systems/{systemId}/connections",
                                "/v1/topology/systems/{systemId}/pipelines/{pipelineId}/suppliers",
                                "/v1/topology/systems/{systemId}/facilities",
                                "/v1/topology/facilities/{facilityId}/systems",
                                "/v1/topology/lookups/{catalog}").authenticated()
                        .requestMatchers(HttpMethod.PUT,
                                "/v1/topology/systems/{systemId}/profile",
                                "/v1/topology/systems/{systemId}/ownership",
                                "/v1/topology/systems/{systemId}/status",
                                "/v1/topology/systems/{systemId}/lifecycle",
                                "/v1/topology/systems/{systemId}/product",
                                "/v1/topology/systems/{systemId}/pipelines/{pipelineId}/profile",
                                "/v1/topology/systems/{systemId}/pipelines/{pipelineId}/technical",
                                "/v1/topology/systems/{systemId}/pipelines/{pipelineId}/endpoints",
                                "/v1/topology/systems/{systemId}/pipelines/{pipelineId}/ownership",
                                "/v1/topology/systems/{systemId}/pipelines/{pipelineId}/status",
                                "/v1/topology/systems/{systemId}/pipelines/{pipelineId}/lifecycle",
                                "/v1/topology/systems/{systemId}/pipelines/{pipelineId}/segments/{segmentId}/profile",
                                "/v1/topology/systems/{systemId}/pipelines/{pipelineId}/segments/{segmentId}/technical",
                                "/v1/topology/systems/{systemId}/pipelines/{pipelineId}/segments/{segmentId}/chainage",
                                "/v1/topology/systems/{systemId}/pipelines/{pipelineId}/segments/{segmentId}/endpoints",
                                "/v1/topology/systems/{systemId}/pipelines/{pipelineId}/segments/{segmentId}/manager",
                                "/v1/topology/systems/{systemId}/pipelines/{pipelineId}/segments/{segmentId}/status",
                                "/v1/topology/systems/{systemId}/pipelines/{pipelineId}/segments/{segmentId}/lifecycle",
                                "/v1/topology/systems/{systemId}/pipelines/{pipelineId}/segments/{segmentId}/coordinates/{coordinateId}",
                                "/v1/topology/systems/{systemId}/nodes/{nodeId}",
                                "/v1/topology/systems/{systemId}/connections/{connectionId}",
                                "/v1/topology/systems/{systemId}/pipelines/{pipelineId}/suppliers/{supplierId}").authenticated()
                        .requestMatchers(HttpMethod.POST,
                                "/v1/topology/systems",
                                "/v1/topology/systems/{systemId}/pipelines",
                                "/v1/topology/systems/{systemId}/pipelines/{pipelineId}/segments",
                                "/v1/topology/systems/{systemId}/pipelines/{pipelineId}/segments/{segmentId}/coordinates",
                                "/v1/topology/systems/{systemId}/connections",
                                "/v1/topology/systems/{systemId}/pipelines/{pipelineId}/suppliers",
                                "/v1/topology/systems/{systemId}/facilities",
                                "/v1/topology/systems/{systemId}/facilities/{associationId}/unlink",
                                "/v1/identity/users/{userId}/role-grants/network-manager-initialize").authenticated()
                        .requestMatchers(HttpMethod.GET, "/v1/telemetry/systems/{pipelineSystemId}/lookups/{catalog}",
                                "/v1/telemetry/systems/{pipelineSystemId}/points",
                                "/v1/telemetry/systems/{pipelineSystemId}/observations",
                                "/v1/telemetry/systems/{pipelineSystemId}/observations/{readingId}").authenticated()
                        .requestMatchers(HttpMethod.POST, "/v1/telemetry/systems/{pipelineSystemId}/sources",
                                "/v1/telemetry/systems/{pipelineSystemId}/points",
                                "/v1/telemetry/systems/{pipelineSystemId}/observations",
                                "/v1/telemetry/systems/{pipelineSystemId}/observations/{readingId}/assessment").authenticated()
                        .requestMatchers(HttpMethod.GET, "/v1/alarms/systems/{pipelineSystemId}/my-alarms",
                                "/v1/alarms/systems/{pipelineSystemId}/my-alarms/count",
                                "/v1/alarms/systems/{pipelineSystemId}/my-alarms/{alarmId}").authenticated()
                        .requestMatchers(HttpMethod.POST, "/v1/alarms/systems/{pipelineSystemId}/my-alarms/{alarmId}/acknowledgments").authenticated()
                        .requestMatchers(HttpMethod.GET, "/v1/monitoring/systems/{pipelineSystemId}/lookups/{catalog}",
                                "/v1/monitoring/systems/{pipelineSystemId}/rules",
                                "/v1/monitoring/systems/{pipelineSystemId}/rules/{ruleId}/thresholds").authenticated()
                        .requestMatchers(HttpMethod.POST, "/v1/monitoring/systems/{pipelineSystemId}/rules",
                                "/v1/monitoring/systems/{pipelineSystemId}/rules/{ruleId}/thresholds",
                                "/v1/monitoring/systems/{pipelineSystemId}/rules/{ruleId}/evaluations").authenticated()
                        .anyRequest().denyAll())
                .addFilterBefore(new BearerAuthenticationFilter(tokens, sessions), AnonymousAuthenticationFilter.class)
                .build();
    }
}
