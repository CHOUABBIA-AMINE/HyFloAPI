/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : UserAdministrationService
 * @CreatedOn   : 11-25-2026
 * @UpdatedOn   : 11-26-2026
 *
 * @Type        : Class
 * @Layer       : Service
 * @Module      : Modules / Foundation / Identity
 * @Package     : dz.sh.hyflo.modules.foundation.identity.application.service
 *
 * @Description : Enforces company-owned account lifecycle and authorization in the mutation transaction.
 */

package dz.sh.hyflo.modules.foundation.identity.application.service;

import dz.sh.hyflo.modules.coordination.audit.application.service.OrganizationManagementAuditService;
import dz.sh.hyflo.modules.coordination.audit.application.service.TopologyManagementAuditService;
import dz.sh.hyflo.modules.coordination.audit.application.service.EquipmentManagementAuditService;
import dz.sh.hyflo.modules.coordination.audit.application.service.FacilityManagementAuditService;
import dz.sh.hyflo.modules.coordination.audit.application.service.AlarmReaderAppointmentAuditService;
import dz.sh.hyflo.modules.coordination.audit.application.service.AlarmAcknowledgmentAuditService;
import dz.sh.hyflo.modules.coordination.audit.application.service.TelemetryAppointmentAuditService;
import dz.sh.hyflo.modules.coordination.audit.application.service.MonitoringAppointmentAuditService;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

import dz.sh.hyflo.modules.foundation.identity.application.service.SessionAuthenticationService.CurrentIdentity;
import dz.sh.hyflo.modules.foundation.identity.domain.model.*;
import dz.sh.hyflo.modules.foundation.identity.infrastructure.persistence.repository.*;
import dz.sh.hyflo.modules.foundation.organization.application.service.OrganizationUnitScopeService;
import dz.sh.hyflo.modules.foundation.organization.application.service.EmployeeAssignmentService;
import dz.sh.hyflo.platform.security.PasswordEncodingConfiguration.IdentityPasswordEncoder;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.InsufficientAuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserAdministrationService {
    private final EffectiveAuthorizationService authorization;
    private final OperatingScopeQueryService operatingScopes;
    private final UserRepository users;
    private final LoginSessionRepository sessions;
    private final IdentityProviderRepository providers;
    private final UserRoleGrantRepository grants;
    private final RoleRepository roles;
    private final GroupRoleGrantRepository groupGrants;
    private final AlarmReaderAppointmentAuditService alarmReaderAudit;
    private final AlarmAcknowledgmentAuditService alarmAcknowledgmentAudit;
    private final TelemetryAppointmentAuditService telemetryAppointmentAudit;
    private final MonitoringAppointmentAuditService monitoringAppointmentAudit;
    private final OrganizationManagementAuditService organizationAudit;
    private final TopologyManagementAuditService topologyAudit;
    private final EquipmentManagementAuditService equipmentAudit;
    private final FacilityManagementAuditService facilityAudit;
    private final PlatformRoleGrantRepository platformGrants;
    private final PlatformAuthorizationService platformAuthorization;
    private final PlatformRoleGrantService platformGrantService;
    private final RolePermissionRepository permissions;
    private final OrganizationUnitScopeService companies;
    private final UserStatusRepository statuses;
    private final UserTypeRepository types;
    private final LocalCredentialRepository credentials;
    private final UserLifecycleEventService events;
    private final IdentityPasswordEncoder encoder;
    private final EmployeeAssignmentService employeeAssignments;
    private final UserEmployeeAssociationEventService employeeEvents;

    public UserAdministrationService(EffectiveAuthorizationService authorization, UserRepository users,
            LoginSessionRepository sessions, IdentityProviderRepository providers, UserRoleGrantRepository grants,
            RolePermissionRepository permissions, OrganizationUnitScopeService companies, UserStatusRepository statuses,
            UserTypeRepository types, LocalCredentialRepository credentials, UserLifecycleEventService events,
            IdentityPasswordEncoder encoder, EmployeeAssignmentService employeeAssignments,
            UserEmployeeAssociationEventService employeeEvents, PlatformRoleGrantRepository platformGrants,
            PlatformAuthorizationService platformAuthorization, PlatformRoleGrantService platformGrantService,
            OperatingScopeQueryService operatingScopes, RoleRepository roles, GroupRoleGrantRepository groupGrants,
            AlarmReaderAppointmentAuditService alarmReaderAudit, OrganizationManagementAuditService organizationAudit,
            TopologyManagementAuditService topologyAudit,
            EquipmentManagementAuditService equipmentAudit,
            FacilityManagementAuditService facilityAudit, TelemetryAppointmentAuditService telemetryAppointmentAudit, MonitoringAppointmentAuditService monitoringAppointmentAudit, AlarmAcknowledgmentAuditService alarmAcknowledgmentAudit) {
        this.authorization = authorization;
        this.operatingScopes = operatingScopes;
        this.users = users;
        this.sessions = sessions;
        this.providers = providers;
        this.grants = grants;
        this.roles = roles;
        this.groupGrants = groupGrants;
        this.alarmReaderAudit = alarmReaderAudit;
        this.alarmAcknowledgmentAudit = alarmAcknowledgmentAudit;
        this.telemetryAppointmentAudit = telemetryAppointmentAudit;
        this.monitoringAppointmentAudit = monitoringAppointmentAudit;
        this.organizationAudit = organizationAudit;
        this.topologyAudit = topologyAudit;
        this.equipmentAudit = equipmentAudit;
        this.facilityAudit = facilityAudit;
        this.platformGrants = platformGrants;
        this.platformAuthorization = platformAuthorization;
        this.platformGrantService = platformGrantService;
        this.permissions = permissions;
        this.companies = companies;
        this.statuses = statuses;
        this.types = types;
        this.credentials = credentials;
        this.events = events;
        this.encoder = encoder;
        this.employeeAssignments = employeeAssignments;
        this.employeeEvents = employeeEvents;
    }

    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public Account read(CurrentIdentity principal, long companyId, long userId) {
        authorization.requireCompanyPermission(principal, companyId, "user.read");
        return account(users.findOwned(userId, companyId).orElseThrow(UserAdministrationService::denied));
    }

    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public List<Account> list(CurrentIdentity principal, long companyId, long afterId,
            String usernamePrefix, String email, String userStatusCode, String userTypeCode) {
        if (afterId < 0) throw new IllegalArgumentException("Invalid account cursor");
        String prefix = normalizeSearchPrefix(usernamePrefix);
        String address = normalizeSearchEmail(email);
        if (userStatusCode != null && !Set.of(UserStatus.PENDING_CODE, UserStatus.ACTIVE_CODE,
                UserStatus.SUSPENDED_CODE, UserStatus.DISABLED_CODE).contains(userStatusCode)) {
            throw new IllegalArgumentException("Invalid account status filter");
        }
        if (userTypeCode != null && !Set.of(UserType.HUMAN_CODE, UserType.SERVICE_CODE).contains(userTypeCode)) {
            throw new IllegalArgumentException("Invalid account type filter");
        }
        authorization.requireCompanyPermission(principal, companyId, "user.read");
        return users.findOwnedSearchPage(companyId, afterId, prefix, address, userStatusCode, userTypeCode,
                PageRequest.of(0, 100)).stream().map(UserAdministrationService::account).toList();
    }

    private static String normalizeSearchPrefix(String value) {
        if (value == null) return null;
        String candidate = value.strip();
        if (!candidate.matches("[a-zA-Z0-9._-]{1,20}")) {
            throw new IllegalArgumentException("Invalid username prefix");
        }
        return candidate.toLowerCase(Locale.ROOT);
    }

    private static String normalizeSearchEmail(String value) {
        if (value == null) return null;
        String candidate = value.strip();
        if (candidate.isEmpty() || candidate.length() > 100 || candidate.codePoints()
                .anyMatch(c -> Character.isWhitespace(c) || Character.isSpaceChar(c) || Character.isISOControl(c))) {
            throw new IllegalArgumentException("Invalid email filter");
        }
        return candidate;
    }

    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public EmployeeAssociation employeeAssociation(CurrentIdentity principal, long companyId, long userId) {
        authorization.requireCompanyPermission(principal, companyId, "user-employee.read");
        if (principal.userId() == userId) throw denied();
        User target = users.findOwned(userId, companyId).orElseThrow(UserAdministrationService::denied);
        requireEmployeeTarget(target, companyId);
        return new EmployeeAssociation(target.getId(), target.getEmployeeId());
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void changeEmployeeAssociation(CurrentIdentity principal, long companyId, long userId,
            Long employeeId, String reason, String correlation) {
        if (employeeId != null && employeeId <= 0 || reason == null || reason.isBlank() || reason.length() > 255) {
            throw new IllegalArgumentException("Invalid employee association request");
        }
        String permission = "user-employee.associate";
        User actor = lockAuthority(principal, companyId, permission);
        if (actor.getId() == userId) throw denied();
        User target = users.findOwnedForUpdate(userId, companyId).orElseThrow(UserAdministrationService::denied);
        rejectPlatformManaged(target);
        requireEmployeeTarget(target, companyId);
        String status = target.getUserStatus().getCode();
        boolean linking = employeeId != null;
        if (!(UserStatus.PENDING_CODE.equals(status) || UserStatus.ACTIVE_CODE.equals(status)
                || UserStatus.SUSPENDED_CODE.equals(status) || (!linking && UserStatus.DISABLED_CODE.equals(status)))) {
            throw denied();
        }
        Long previous = target.getEmployeeId();
        LocalDate decisionDate = LocalDate.now(ZoneOffset.UTC);
        if (linking) {
            if (!employeeAssignments.lockEligibleEmployeeForIdentity(employeeId, companyId, decisionDate)) throw denied();
            if (previous != null || users.countLinkedEmployee(employeeId) != 0) throw rejected();
        } else if (previous == null) {
            throw rejected();
        }
        actor = lockAuthority(principal, companyId, permission);
        Instant now = Instant.now().truncatedTo(ChronoUnit.MICROS);
        if (linking && !decisionDate.equals(LocalDate.ofInstant(now, ZoneOffset.UTC))) throw denied();
        if (linking) target.linkEmployee(employeeId);
        else target.unlinkEmployee();
        employeeEvents.record(linking ? UserEmployeeAssociationEvent.LINKED : UserEmployeeAssociationEvent.UNLINKED,
                now, correlation, reason, previous, target, actor);
    }

    private static void requireEmployeeTarget(User target, long companyId) {
        if (target.getOwningOrganizationUnitId() != companyId || "hyflo-bootstrap".equals(target.getUsername())
                || !IdentityProvider.LOCAL_CODE.equals(target.getIdentityProvider().getCode())
                || !target.getIdentityProvider().isEnabled() || !target.getUserType().hasCode(UserType.HUMAN_CODE)) {
            throw denied();
        }
    }

    public record EmployeeAssociation(long userId, Long employeeId) {}

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public Account create(CurrentIdentity principal, long companyId, String username, String email,
            String typeCode, String reason, String correlation) {
        User actor = lockAuthority(principal, companyId, "user.create");
        String normalized = User.normalizeUsername(username);
        if ("hyflo-bootstrap".equals(normalized) || "hyflo-bootstrap@hyflo.invalid".equalsIgnoreCase(email)
                || !(UserType.HUMAN_CODE.equals(typeCode) || UserType.SERVICE_CODE.equals(typeCode))) {
            throw new IllegalArgumentException("Invalid user input");
        }
        UserType type = types.findByCode(typeCode).filter(t -> t.hasCode(typeCode)).orElseThrow();
        IdentityProvider provider = providers.findByCodeForWrite(IdentityProvider.LOCAL_CODE)
                .filter(p -> IdentityProvider.LOCAL_CODE.equals(p.getCode()) && p.isEnabled()).orElseThrow();
        // Re-evaluate temporal conditions after all lookups, before inserting a globally unique account.
        actor = lockAuthority(principal, companyId, "user.create");
        Instant now = Instant.now().truncatedTo(ChronoUnit.SECONDS);
        User user = users.save(new User(provider, normalized, email, null, companyId, status(UserStatus.PENDING_CODE), type));
        events.record(UserLifecycleEvent.CREATED, now, correlation, reason, null, user, actor);
        return account(user);
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public Account transition(CurrentIdentity principal, long companyId, long userId, String operation,
            String reason, String correlation) {
        String permission = switch (operation) {
            case "activate" -> "user.activate";
            case "suspend" -> "user.suspend";
            case "reactivate" -> "user.reactivate";
            case "disable" -> "user.disable";
            default -> throw new IllegalArgumentException("Unknown operation");
        };
        User actor = lockAuthority(principal, companyId, permission);
        if (actor.getId() == userId) throw denied();
        User target = users.findOwnedForUpdate(userId, companyId).orElseThrow(UserAdministrationService::denied);
        rejectPlatformManaged(target);
        actor = lockAuthority(principal, companyId, permission);
        if (target.getOwningOrganizationUnitId() != companyId || "hyflo-bootstrap".equals(target.getUsername())
                || !IdentityProvider.LOCAL_CODE.equals(target.getIdentityProvider().getCode())) throw denied();

        String previous = target.getUserStatus().getCode();
        String event;
        Instant now = Instant.now().truncatedTo(ChronoUnit.SECONDS);
        switch (operation) {
            case "activate", "reactivate" -> {
                String expected = operation.equals("activate") ? UserStatus.PENDING_CODE : UserStatus.SUSPENDED_CODE;
                if (!expected.equals(previous) || !target.getIdentityProvider().isEnabled()) throw rejected();
                LocalCredential credential = credentials.findByUser_Id(userId).orElseThrow(UserAdministrationService::rejected);
                target.activate(credential, status(UserStatus.ACTIVE_CODE));
                event = operation.equals("activate") ? UserLifecycleEvent.ACTIVATED : UserLifecycleEvent.REACTIVATED;
            }
            case "suspend" -> {
                if (!UserStatus.ACTIVE_CODE.equals(previous)) throw rejected();
                target.suspend(status(UserStatus.SUSPENDED_CODE));
                revokeSessions(userId, now);
                event = UserLifecycleEvent.SUSPENDED;
            }
            case "disable" -> {
                if (!(UserStatus.PENDING_CODE.equals(previous) || UserStatus.ACTIVE_CODE.equals(previous)
                        || UserStatus.SUSPENDED_CODE.equals(previous))) throw rejected();
                target.disable(status(UserStatus.DISABLED_CODE));
                revokeSessions(userId, now);
                event = UserLifecycleEvent.DISABLED;
            }
            default -> throw new IllegalArgumentException("Unknown operation");
        }
        // The target row remains locked. If expiry/revocation is encountered while waiting on sessions,
        // fail closed and roll back both lifecycle and session mutations.
        actor = lockAuthority(principal, companyId, permission);
        events.record(event, now, correlation, reason, previous, target, actor);
        return account(target);
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void initializeCredential(CurrentIdentity principal, long companyId, long userId,
            String password, String reason, String correlation) {
        mutateCredential(principal, companyId, userId, password, reason, correlation, true);
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void resetCredential(CurrentIdentity principal, long companyId, long userId,
            String password, String reason, String correlation) {
        mutateCredential(principal, companyId, userId, password, reason, correlation, false);
    }

    private void mutateCredential(CurrentIdentity principal, long companyId, long userId,
            String password, String reason, String correlation, boolean initialize) {
        String permission = initialize ? "credential.initialize" : "credential.reset";
        User actor = lockAuthority(principal, companyId, permission);
        if (actor.getId() == userId) throw denied();
        User target = users.findOwnedForUpdate(userId, companyId).orElseThrow(UserAdministrationService::denied);
        rejectPlatformManaged(target);
        actor = lockAuthority(principal, companyId, permission);
        if (target.getOwningOrganizationUnitId() != companyId || "hyflo-bootstrap".equals(target.getUsername())
                || !IdentityProvider.LOCAL_CODE.equals(target.getIdentityProvider().getCode())
                || !target.getIdentityProvider().isEnabled()) throw denied();
        if (password == null || password.isBlank() || password.codePointCount(0, password.length()) < 15
                || password.getBytes(StandardCharsets.UTF_8).length > 72
                || reason == null || reason.isBlank() || reason.length() > 255 || reason.contains(password)) {
            throw new IllegalArgumentException("Invalid credential input");
        }
        String previous = target.getUserStatus().getCode();
        boolean pending = UserStatus.PENDING_CODE.equals(previous);
        if (initialize ? !pending : !(pending || UserStatus.ACTIVE_CODE.equals(previous)
                || UserStatus.SUSPENDED_CODE.equals(previous))) throw rejected();

        LocalCredential existing = credentials.findByUser_Id(userId).orElse(null);
        if (initialize == (existing != null)) throw rejected();
        if (existing != null && LocalCredential.supportsPasswordHash(existing.getPasswordHash())
                && encoder.matches(password, existing.getPasswordHash())) throw rejected();

        String encoded = encoder.encode(password);
        if (!LocalCredential.supportsPasswordHash(encoded)) throw new IllegalStateException("Unsupported encoded credential");
        // Encoding is deliberately inside the user/authority locks; recheck after the expensive work.
        actor = lockAuthority(principal, companyId, permission);
        Instant now = Instant.now().truncatedTo(ChronoUnit.MICROS);
        if (initialize) {
            credentials.save(new LocalCredential(target, encoded, now));
        } else {
            existing.replacePasswordHash(encoded, now);
            revokeSessions(userId, now);
        }
        actor = lockAuthority(principal, companyId, permission);
        events.record(initialize ? UserLifecycleEvent.CREDENTIAL_INITIALIZED : UserLifecycleEvent.CREDENTIAL_RESET,
                now, correlation, reason, previous, target, actor);
    }

    /** Administratively revoke every live session of an owned account, without changing its lifecycle. */
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void revokeAccountSessions(CurrentIdentity principal, long companyId, long userId,
            String reason, String correlation) {
        String permission = "login-session.revoke";
        User actor = lockAuthority(principal, companyId, permission);
        if (actor.getId() == userId) throw denied();
        User target = users.findOwnedForUpdate(userId, companyId).orElseThrow(UserAdministrationService::denied);
        rejectPlatformManaged(target);
        actor = lockAuthority(principal, companyId, permission);
        if (target.getOwningOrganizationUnitId() != companyId || "hyflo-bootstrap".equals(target.getUsername())
                || !IdentityProvider.LOCAL_CODE.equals(target.getIdentityProvider().getCode())
                || !target.getIdentityProvider().isEnabled()) throw denied();
        if (reason == null || reason.isBlank() || reason.length() > 255) {
            throw new IllegalArgumentException("Invalid revocation reason");
        }
        String previous = target.getUserStatus().getCode();
        if (!(UserStatus.PENDING_CODE.equals(previous) || UserStatus.ACTIVE_CODE.equals(previous)
                || UserStatus.SUSPENDED_CODE.equals(previous) || UserStatus.DISABLED_CODE.equals(previous))) throw rejected();

        // The owner row serializes login, refresh, logout and other session writers.
        var candidates = sessions.findUnrevokedForUpdate(userId);
        actor = lockAuthority(principal, companyId, permission);
        Instant now = Instant.now().truncatedTo(ChronoUnit.MICROS);
        var live = candidates.stream()
                .filter(session -> session.getRevokedAt() == null && session.isActiveAt(now))
                .toList();
        if (live.isEmpty()) throw rejected();
        live.forEach(session -> session.revoke(now));
        actor = lockAuthority(principal, companyId, permission);
        events.record(UserLifecycleEvent.SESSIONS_REVOKED, now, correlation, reason, previous, target, actor);
    }


    @Transactional(isolation = Isolation.READ_COMMITTED)
    public Account transitionPlatformAccount(CurrentIdentity principal, long userId, String operation,
            String reason, String correlation) {
        String permission = switch (operation) {
            case "suspend" -> PlatformAuthorizationService.ACCOUNT_SUSPEND;
            case "reactivate" -> PlatformAuthorizationService.ACCOUNT_REACTIVATE;
            case "disable" -> PlatformAuthorizationService.ACCOUNT_DISABLE;
            default -> throw new IllegalArgumentException("Unknown operation");
        };
        User actor = lockPlatformAuthority(principal, permission);
        User target = lockProtectedAccount(actor, userId);
        validatePlatformReason(reason);
        String previous = target.getUserStatus().getCode();
        boolean active = UserStatus.ACTIVE_CODE.equals(previous);
        boolean suspended = UserStatus.SUSPENDED_CODE.equals(previous);
        if (operation.equals("suspend") && !active || operation.equals("reactivate") && !suspended
                || operation.equals("disable") && !(active || suspended)) throw rejected();
        LocalCredential credential = operation.equals("reactivate")
                ? credentials.findByUser_Id(userId).filter(c -> LocalCredential.supportsPasswordHash(c.getPasswordHash()))
                        .orElseThrow(UserAdministrationService::rejected) : null;
        var next = status(switch (operation) {
            case "suspend" -> UserStatus.SUSPENDED_CODE;
            case "reactivate" -> UserStatus.ACTIVE_CODE;
            default -> UserStatus.DISABLED_CODE;
        });
        List<LoginSession> revocations = operation.equals("reactivate") ? List.of() : sessions.findUnrevokedForUpdate(userId);
        actor = lockPlatformAuthority(principal, permission);
        Instant now = Instant.now().truncatedTo(ChronoUnit.MICROS);
        requirePlatformContinuity(now, operation.equals("reactivate") ? null : userId);
        String event = switch (operation) {
            case "suspend" -> { target.suspend(next); yield UserLifecycleEvent.SUSPENDED; }
            case "reactivate" -> { target.activate(credential, next); yield UserLifecycleEvent.REACTIVATED; }
            default -> { target.disable(next); yield UserLifecycleEvent.DISABLED; }
        };
        revokeLockedSessions(revocations, now);
        actor = lockPlatformAuthority(principal, permission);
        events.record(event, now, correlation, reason, previous, target, actor);
        return account(target);
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void resetPlatformCredential(CurrentIdentity principal, long userId, String password,
            String reason, String correlation) {
        String permission = PlatformAuthorizationService.ACCOUNT_RESET;
        User actor = lockPlatformAuthority(principal, permission);
        User target = lockProtectedAccount(actor, userId);
        validatePlatformReason(reason);
        if (password == null || password.isBlank() || password.codePointCount(0, password.length()) < 15
                || password.getBytes(StandardCharsets.UTF_8).length > 72 || reason.contains(password))
            throw new IllegalArgumentException("Invalid credential input");
        String previous = target.getUserStatus().getCode();
        if (!(UserStatus.ACTIVE_CODE.equals(previous) || UserStatus.SUSPENDED_CODE.equals(previous))) throw rejected();
        LocalCredential credential = credentials.findByUser_Id(userId).orElseThrow(UserAdministrationService::rejected);
        requireResetCoverage(actor, target, Instant.now());
        if (LocalCredential.supportsPasswordHash(credential.getPasswordHash())
                && encoder.matches(password, credential.getPasswordHash())) throw rejected();
        String encoded = encoder.encode(password);
        if (!LocalCredential.supportsPasswordHash(encoded)) throw new IllegalStateException("Unsupported encoded credential");
        var revocations = sessions.findUnrevokedForUpdate(userId);
        actor = lockPlatformAuthority(principal, permission);
        Instant now = Instant.now().truncatedTo(ChronoUnit.MICROS);
        requireResetCoverage(actor, target, now);
        requirePlatformContinuity(now, userId);
        actor = lockPlatformAuthority(principal, permission);
        Instant finalTime = Instant.now().truncatedTo(ChronoUnit.MICROS);
        if (!LocalDate.ofInstant(now, ZoneOffset.UTC).equals(LocalDate.ofInstant(finalTime, ZoneOffset.UTC))) throw denied();
        now = finalTime;
        credential.replacePasswordHash(encoded, now);
        revokeLockedSessions(revocations, now);
        actor = lockPlatformAuthority(principal, permission);
        events.record(UserLifecycleEvent.CREDENTIAL_RESET, now, correlation, reason, previous, target, actor);
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void revokePlatformAccountSessions(CurrentIdentity principal, long userId, String reason, String correlation) {
        String permission = PlatformAuthorizationService.ACCOUNT_SESSIONS_REVOKE;
        User actor = lockPlatformAuthority(principal, permission);
        User target = lockProtectedAccount(actor, userId);
        validatePlatformReason(reason);
        String previous = target.getUserStatus().getCode();
        if (!Set.of(UserStatus.ACTIVE_CODE, UserStatus.SUSPENDED_CODE, UserStatus.DISABLED_CODE,
                UserStatus.PENDING_CODE).contains(previous)) throw rejected();
        var candidates = sessions.findUnrevokedForUpdate(userId);
        actor = lockPlatformAuthority(principal, permission);
        Instant now = Instant.now().truncatedTo(ChronoUnit.MICROS);
        requirePlatformContinuity(now, null);
        var live = candidates.stream().filter(session -> session.isActiveAt(now) && session.getRevokedAt() == null).toList();
        if (live.isEmpty()) throw rejected();
        revokeLockedSessions(live, now);
        actor = lockPlatformAuthority(principal, permission);
        events.record(UserLifecycleEvent.SESSIONS_REVOKED, now, correlation, reason, previous, target, actor);
    }

    private User lockPlatformAuthority(CurrentIdentity principal, String permission) {
        User actor = platformAuthorization.requireCatalogWrite(principal, permission);
        if (!platformGrantService.hasSupportedCredential(actor.getId())
                || !platformAuthorization.durablePermissions(actor.getId(), Instant.now(), null).contains(permission)) throw denied();
        return actor;
    }

    private User lockProtectedAccount(User actor, long userId) {
        if (actor.getId() == userId) throw denied();
        User target = users.findForUpdate(userId).orElseThrow(UserAdministrationService::denied);
        if ("hyflo-bootstrap".equals(target.getUsername()) || !target.getUserType().hasCode(UserType.HUMAN_CODE)
                || !IdentityProvider.LOCAL_CODE.equals(target.getIdentityProvider().getCode())
                || !target.getIdentityProvider().isEnabled() || !platformGrants.existsByUserId(userId)) throw denied();
        return target;
    }

    private static void validatePlatformReason(String reason) {
        if (reason == null || reason.isBlank() || reason.length() > 255) throw new IllegalArgumentException("Invalid reason");
    }

    private void requirePlatformContinuity(Instant now, Long excludedUser) {
        if (!platformGrantService.hasDurableAdministrator(now, null, null, null, excludedUser)) throw rejected();
    }

    private static void revokeLockedSessions(List<LoginSession> candidates, Instant now) {
        for (LoginSession session : candidates) session.revoke(now.isBefore(session.getStartedAt()) ? session.getStartedAt() : now);
    }

    private void requireResetCoverage(User actor, User target, Instant now) {
        var actorPlatform = platformGrants.findCandidates(actor.getId(), PageRequest.of(0, 1001));
        var targetPlatform = platformGrants.findCandidates(target.getId(), PageRequest.of(0, 1001));
        if (actorPlatform.size() > 1000 || targetPlatform.size() > 1000) throw denied();
        for (var grant : targetPlatform) {
            if (grant.getValidTo() != null && !grant.getValidTo().isAfter(now)
                    || grant.getRevokedAt() != null && !grant.getRevokedAt().isAfter(now)) continue;
            Role role = grant.getRole();
            if (!role.isPlatformRole()) throw denied();
            if (!role.isEnabled()) continue;
            requireSupportedBundle(role, true);
            if (actorPlatform.stream().noneMatch(g -> g.getRole().getId().equals(role.getId())
                    && g.getValidTo() == null && g.getRevokedAt() == null && g.isActiveAt(now)
                    && g.getRole().isEnabled() && g.getRole().isPlatformRole())) throw denied();
        }
        var targetCompany = grants.findNonEndedForAccount(target.getId(), now, PageRequest.of(0, 1001));
        if (targetCompany.size() > 1000) throw denied();
        for (var grant : targetCompany) {
            Role role = grant.getRole();
            var scope = grant.getAuthorizationScope();
            if (scope == null || role.isPlatformRole() || !role.isEnabled()
                    || !AuthorizationScope.GLOBAL.equals(scope.getScopeType()) || scope.getScopeReferenceId() != null
                    || actor.getOwningOrganizationUnitId() != scope.getOrganizationUnitId()
                    || target.getOwningOrganizationUnitId() != scope.getOrganizationUnitId()) throw denied();
            long companyId = scope.getOrganizationUnitId();
            if (!companies.lockEligibleCompanyForIdentityWrite(companyId, LocalDate.ofInstant(now, ZoneOffset.UTC))) throw denied();
            requireSupportedBundle(role, false);
            var actorCompany = grants.findCompanyCandidatesForWrite(actor.getId(), companyId);
            if (actorCompany.stream().noneMatch(g -> g.getRole().getId().equals(role.getId())
                    && g.getValidTo() == null && g.getRevokedAt() == null
                    && EffectiveAuthorizationService.matchesCompany(g, companyId, now))) throw denied();
        }
    }

    private void requireSupportedBundle(Role role, boolean platform) {
        var bundle = permissions.findForRoles(Set.of(role.getId()));
        if (bundle.isEmpty() || bundle.stream().anyMatch(link ->
                !link.getRole().getId().equals(role.getId())
                || link.getPermission().isPlatformPermission() != platform
                || !EffectiveAuthorizationService.validPermission(link.getPermission())
                || !CapabilityManifest.supports(link.getPermission()))) throw denied();
    }

    // Only explicitly classified catalog reads may be delegated to an account controlled by another company.
    private static final Set<String> FOREIGN_DELEGABLE = Set.of("identity-catalog.read", "role.read", "permission.read");

    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public List<Grant> listRoleGrants(CurrentIdentity principal, long companyId, long userId, long afterId) {
        return listRoleGrants(principal, companyId, userId, afterId, null);
    }

    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public List<Grant> listRoleGrants(CurrentIdentity principal, long companyId, long userId, long afterId, Long systemId) {
        authorization.requireCompanyPermission(principal, companyId, "user-role-grant.read");
        if (systemId != null) {
            requireRestrictedTarget(users.findOwned(userId, companyId).orElseThrow(UserAdministrationService::denied),
                    companyId, systemId);
        }
        var page = PageRequest.of(0, 100);
        var rows = systemId == null ? grants.findGlobalPage(userId, companyId, afterId, page)
                : grants.findSystemPage(userId, companyId, systemId, afterId, page);
        return rows.stream()
                .filter(grant -> selectedCompany(grant, companyId, systemId) && grant.getUser().getId() == userId
                        && !"hyflo-bootstrap".equals(grant.getUser().getUsername()))
                .map(UserAdministrationService::grantProjection).toList();
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public Grant assignRoleGrant(CurrentIdentity principal, long companyId, long userId, long roleId,
            String validTo, String reason) {
        return assignRoleGrant(principal, companyId, userId, roleId, validTo, reason, null);
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public Grant assignRoleGrant(CurrentIdentity principal, long companyId, long userId, long roleId,
            String validTo, String reason, Long systemId) {
        String permission = "user-role-grant.assign";
        User actor = lockAuthority(principal, companyId, permission);
        User target = lockGrantTarget(actor, userId);
        if (systemId != null) requireRestrictedTarget(target, companyId, systemId);
        if (!IdentityProvider.LOCAL_CODE.equals(target.getIdentityProvider().getCode())
                || !target.getIdentityProvider().isEnabled()) throw denied();
        String targetStatus = target.getUserStatus().getCode();
        if (!(UserStatus.PENDING_CODE.equals(targetStatus) || UserStatus.ACTIVE_CODE.equals(targetStatus)
                || UserStatus.SUSPENDED_CODE.equals(targetStatus))) throw rejected();
        Instant end = finiteExpiry(validTo);
        if (reason == null || reason.isBlank() || reason.length() > 255 || roleId <= 0) {
            throw new IllegalArgumentException("Invalid grant input");
        }

        // Preserve exact-role delegation: only the actor's own current GLOBAL grant supplies authority.
        var sourceGrants = grants.findCompanyCandidatesForWrite(actor.getId(), companyId);
        var source = sourceGrants.stream()
                .filter(g -> g.getUser().getId() == principal.userId())
                .filter(g -> EffectiveAuthorizationService.matchesCompany(g, companyId, Instant.now()))
                .filter(g -> g.getRole().getId() == roleId)
                .findFirst().orElseThrow(UserAdministrationService::denied);
        Role role = source.getRole();
        var links = permissions.findForRolesForWrite(Set.of(roleId));
        if (links.isEmpty() || links.stream().anyMatch(link -> link.getRole().getId() != roleId
                || !EffectiveAuthorizationService.validCompanyPermission(link.getPermission())
                || (systemId != null && !EffectiveAuthorizationService.systemPermission(link.getPermission().getCode())))) throw denied();
        if (target.getOwningOrganizationUnitId() != companyId && links.stream()
                .anyMatch(link -> !FOREIGN_DELEGABLE.contains(link.getPermission().getCode()))) throw denied();

        // Every writer serializes on the recipient User before checking for interval overlap.
        var targetGrants = grants.findCompanyCandidatesForWrite(userId, companyId);
        actor = lockAuthority(principal, companyId, permission);
        if (systemId != null) requireRestrictedTarget(target, companyId, systemId);
        Instant now = Instant.now().truncatedTo(ChronoUnit.MICROS);
        if (!end.isAfter(now)) throw new IllegalArgumentException("Grant expiry must be in the future");
        long actorId = actor.getId();
        if (!role.isEnabled() || sourceGrants.stream().noneMatch(g -> g.getUser().getId() == actorId
                && g.getRole().getId() == roleId && EffectiveAuthorizationService.matchesCompany(g, companyId, now)
                && g.coversInterval(now, end))) throw denied();
        if (targetGrants.stream().anyMatch(g -> g.getUser().getId() == userId && g.getRole().getId() == roleId
                && selectedCompany(g, companyId, systemId) && g.overlapsInterval(now, end))) throw rejected();

        var scope = systemId == null ? AuthorizationScope.global(companyId) : AuthorizationScope.pipelineSystem(companyId, systemId);
        return grantProjection(grants.save(new UserRoleGrant(target, role, scope, reason, now, end, actor)));
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public Grant initializeTelemetry(CurrentIdentity principal, long companyId, long userId, long roleId,
            String capability, String reason, String correlationId) {
        User actor = lockCompanyFirstAppointmentAuthority(principal, companyId);
        if (!TelemetryAuthorizationService.permission(capability) || roleId <= 0 || userId <= 0
                || reason == null || reason.isBlank() || reason.length() > 255) throw new IllegalArgumentException("Invalid grant input");
        User target = lockGrantTarget(actor, userId);
        if (target.getOwningOrganizationUnitId() != companyId || !target.getUserType().hasCode(UserType.HUMAN_CODE)
                || !SessionAuthenticationService.eligible(target) || !platformGrantService.hasSupportedCredential(userId)) throw denied();
        Role role = roles.findForUpdate(roleId).orElseThrow(UserAdministrationService::denied);
        var bundle = permissions.findForRolesForWrite(Set.of(roleId));
        if (!role.isEnabled() || role.isPlatformRole() || bundle.size() != 1) throw rejected();
        var permission = bundle.getFirst().getPermission();
        if (!capability.equals(permission.getCode()) || !EffectiveAuthorizationService.validCompanyPermission(permission)
                || !CapabilityManifest.supports(permission)) throw rejected();
        Instant now = Instant.now().truncatedTo(ChronoUnit.MICROS);
        if (telemetryAppointmentAudit.exists(companyId, capability)
                || grants.countNonEndedForCompanyRole(companyId, roleId, now) != 0
                || groupGrants.countNonEndedForCompanyRole(companyId, roleId, now) != 0) throw rejected();
        actor = lockCompanyFirstAppointmentAuthority(principal, companyId);
        if (!SessionAuthenticationService.eligible(target) || !platformGrantService.hasSupportedCredential(userId)) throw denied();
        now = Instant.now().truncatedTo(ChronoUnit.MICROS);
        var grant = grants.save(new UserRoleGrant(target, role, AuthorizationScope.global(companyId), reason, now, null, actor));
        telemetryAppointmentAudit.record(companyId, capability, actor.getId(), actor.getUsername(), userId,
                roleId, grant.getId(), reason, now, correlationId);
        return grantProjection(grant);
    }

    @Transactional(propagation = org.springframework.transaction.annotation.Propagation.MANDATORY)
    TelemetryAuthorizationService.Actor requireTelemetryWriter(CurrentIdentity principal, long companyId, String capability) {
        if (!TelemetryAuthorizationService.writePermission(capability)) throw denied();
        var actor = lockAuthority(principal, companyId, capability);
        if (!actor.getUserType().hasCode(UserType.HUMAN_CODE) || actor.getOwningOrganizationUnitId() != companyId) throw denied();
        Long employee = actor.getEmployeeId();
        if (employee != null && !employeeAssignments.lockEligibleEmployeeForIdentity(employee, companyId, LocalDate.now(ZoneOffset.UTC))) employee = null;
        return new TelemetryAuthorizationService.Actor(actor.getId(), actor.getUsername(), employee);
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public Grant initializeMonitoring(CurrentIdentity principal, long companyId, long userId, long roleId,
            String capability, String reason, String correlationId) {
        User actor = lockCompanyFirstAppointmentAuthority(principal, companyId);
        if (!MonitoringAuthorizationService.permission(capability) || roleId <= 0 || userId <= 0
                || reason == null || reason.isBlank() || reason.length() > 255) throw new IllegalArgumentException("Invalid grant input");
        User target = lockGrantTarget(actor, userId);
        if (target.getOwningOrganizationUnitId() != companyId || !target.getUserType().hasCode(UserType.HUMAN_CODE)
                || !SessionAuthenticationService.eligible(target) || !platformGrantService.hasSupportedCredential(userId)) throw denied();
        Role role = roles.findForUpdate(roleId).orElseThrow(UserAdministrationService::denied);
        var bundle = permissions.findForRolesForWrite(Set.of(roleId));
        if (!role.isEnabled() || role.isPlatformRole() || bundle.size() != 1) throw rejected();
        var permission = bundle.getFirst().getPermission();
        if (!capability.equals(permission.getCode()) || !EffectiveAuthorizationService.validCompanyPermission(permission)
                || !CapabilityManifest.supports(permission)) throw rejected();
        Instant now = Instant.now().truncatedTo(ChronoUnit.MICROS);
        if (monitoringAppointmentAudit.exists(companyId, capability)
                || grants.countNonEndedForCompanyRole(companyId, roleId, now) != 0
                || groupGrants.countNonEndedForCompanyRole(companyId, roleId, now) != 0) throw rejected();
        actor = lockCompanyFirstAppointmentAuthority(principal, companyId);
        if (!SessionAuthenticationService.eligible(target) || !platformGrantService.hasSupportedCredential(userId)) throw denied();
        now = Instant.now().truncatedTo(ChronoUnit.MICROS);
        var grant = grants.save(new UserRoleGrant(target, role, AuthorizationScope.global(companyId), reason, now, null, actor));
        monitoringAppointmentAudit.record(companyId, capability, actor.getId(), actor.getUsername(), userId,
                roleId, grant.getId(), reason, now, correlationId);
        return grantProjection(grant);
    }

    @Transactional(propagation = org.springframework.transaction.annotation.Propagation.MANDATORY)
    MonitoringAuthorizationService.Actor requireMonitoringWriter(CurrentIdentity principal, long companyId, String capability) {
        if (!MonitoringAuthorizationService.writePermission(capability)) throw denied();
        var actor = lockAuthority(principal, companyId, capability);
        if (!actor.getUserType().hasCode(UserType.HUMAN_CODE) || actor.getOwningOrganizationUnitId() != companyId) throw denied();
        if (CapabilityManifest.MONITORING_EVALUATE.equals(capability)) lockAuthority(principal, companyId, CapabilityManifest.TELEMETRY_READ);
        Long employee = actor.getEmployeeId();
        if (employee != null && !employeeAssignments.lockEligibleEmployeeForIdentity(employee, companyId, LocalDate.now(ZoneOffset.UTC))) employee = null;
        return new MonitoringAuthorizationService.Actor(actor.getId(), actor.getUsername(), employee);
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public Grant initializeAlarmReader(CurrentIdentity principal, long companyId, long userId, long roleId,
            String reason, String correlationId) {
        User actor = lockCompanyFirstAppointmentAuthority(principal, companyId);
        if (roleId <= 0 || userId <= 0 || reason == null || reason.isBlank() || reason.length() > 255) {
            throw new IllegalArgumentException("Invalid grant input");
        }
        User target = lockGrantTarget(actor, userId);
        if (target.getOwningOrganizationUnitId() != companyId
                || !target.getUserType().hasCode(UserType.HUMAN_CODE)
                || !SessionAuthenticationService.eligible(target)
                || !platformGrantService.hasSupportedCredential(userId)) throw denied();
        Role role = roles.findForUpdate(roleId).orElseThrow(UserAdministrationService::denied);
        var bundle = permissions.findForRolesForWrite(Set.of(roleId));
        if (!role.isEnabled() || role.isPlatformRole() || bundle.size() != 1) throw rejected();
        var permission = bundle.getFirst().getPermission();
        if (!CapabilityManifest.ALARM_READ.equals(permission.getCode())
                || !EffectiveAuthorizationService.validCompanyPermission(permission)
                || !CapabilityManifest.supports(permission)) throw rejected();

        Instant now = Instant.now().truncatedTo(ChronoUnit.MICROS);
        if (alarmReaderAudit.exists(companyId)
                || grants.countNonEndedForCompanyRole(companyId, roleId, now) != 0
                || groupGrants.countNonEndedForCompanyRole(companyId, roleId, now) != 0) throw rejected();
        actor = lockCompanyFirstAppointmentAuthority(principal, companyId);
        now = Instant.now().truncatedTo(ChronoUnit.MICROS);
        var grant = grants.save(new UserRoleGrant(target, role, AuthorizationScope.global(companyId), reason, now, null, actor));
        alarmReaderAudit.record(companyId, actor.getId(), actor.getUsername(), userId, roleId, grant.getId(), reason, now, correlationId);
        return grantProjection(grant);
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public Grant initializeAlarmAcknowledger(CurrentIdentity principal, long companyId, long userId, long roleId,
            String reason, String correlationId) {
        User actor = lockCompanyFirstAppointmentAuthority(principal, companyId);
        if (roleId <= 0 || userId <= 0 || reason == null || reason.isBlank() || reason.length() > 255) {
            throw new IllegalArgumentException("Invalid grant input");
        }
        User target = lockGrantTarget(actor, userId);
        if (target.getOwningOrganizationUnitId() != companyId
                || !target.getUserType().hasCode(UserType.HUMAN_CODE)
                || !SessionAuthenticationService.eligible(target)
                || !platformGrantService.hasSupportedCredential(userId)) throw denied();
        Role role = roles.findForUpdate(roleId).orElseThrow(UserAdministrationService::denied);
        var bundle = permissions.findForRolesForWrite(Set.of(roleId));
        if (!role.isEnabled() || role.isPlatformRole() || bundle.size() != 1) throw rejected();
        var permission = bundle.getFirst().getPermission();
        if (!CapabilityManifest.ALARM_ACKNOWLEDGE.equals(permission.getCode())
                || !EffectiveAuthorizationService.validCompanyPermission(permission)
                || !CapabilityManifest.supports(permission)) throw rejected();

        Instant now = Instant.now().truncatedTo(ChronoUnit.MICROS);
        if (alarmAcknowledgmentAudit.appointmentExists(companyId)
                || grants.countNonEndedForCompanyRole(companyId, roleId, now) != 0
                || groupGrants.countNonEndedForCompanyRole(companyId, roleId, now) != 0) throw rejected();
        actor = lockCompanyFirstAppointmentAuthority(principal, companyId);
        now = Instant.now().truncatedTo(ChronoUnit.MICROS);
        var grant = grants.save(new UserRoleGrant(target, role, AuthorizationScope.global(companyId), reason, now, null, actor));
        alarmAcknowledgmentAudit.recordAppointment(companyId, actor.getId(), actor.getUsername(), userId, roleId, grant.getId(), reason, now, correlationId);
        return grantProjection(grant);
    }

    @Transactional(propagation = org.springframework.transaction.annotation.Propagation.MANDATORY)
    PersonalAlarmAuthorizationService.Actor requireAlarmAcknowledger(CurrentIdentity principal,long companyId) {
        var actor=lockAuthority(principal,companyId,CapabilityManifest.ALARM_ACKNOWLEDGE);
        if (!actor.getUserType().hasCode(UserType.HUMAN_CODE) || actor.getOwningOrganizationUnitId()!=companyId) throw denied();
        lockAuthority(principal,companyId,CapabilityManifest.ALARM_READ);
        lockAuthority(principal,companyId,CapabilityManifest.TELEMETRY_READ);
        return new PersonalAlarmAuthorizationService.Actor(actor.getId(),actor.getUsername());
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public Grant initializeOrganizationManager(CurrentIdentity principal, long companyId, long userId, long roleId,
            String reason, String correlationId) {
        User actor = lockCompanyFirstAppointmentAuthority(principal, companyId);
        if (roleId <= 0 || userId <= 0 || reason == null || reason.isBlank() || reason.length() > 255) {
            throw new IllegalArgumentException("Invalid grant input");
        }
        User target = lockGrantTarget(actor, userId);
        if (target.getOwningOrganizationUnitId() != companyId
                || !target.getUserType().hasCode(UserType.HUMAN_CODE)
                || !SessionAuthenticationService.eligible(target)
                || !platformGrantService.hasSupportedCredential(userId)) throw denied();
        Role role = roles.findForUpdate(roleId).orElseThrow(UserAdministrationService::denied);
        var bundle = permissions.findForRolesForWrite(Set.of(roleId));
        if (!role.isEnabled() || role.isPlatformRole() || bundle.size() != 2) throw rejected();
        var codes = Set.of(CapabilityManifest.ORGANIZATION_READ, CapabilityManifest.ORGANIZATION_MANAGE);
        if (bundle.stream().anyMatch(link -> !EffectiveAuthorizationService.validCompanyPermission(link.getPermission())
                || !CapabilityManifest.supports(link.getPermission()))
                || !bundle.stream().map(link -> link.getPermission().getCode()).collect(Collectors.toSet()).equals(codes)) throw rejected();

        Instant now = Instant.now().truncatedTo(ChronoUnit.MICROS);
        if (organizationAudit.appointed(companyId)
                || grants.countNonEndedForCompanyRole(companyId, roleId, now) != 0
                || groupGrants.countNonEndedForCompanyRole(companyId, roleId, now) != 0) throw rejected();
        actor = lockCompanyFirstAppointmentAuthority(principal, companyId);
        now = Instant.now().truncatedTo(ChronoUnit.MICROS);
        var grant = grants.save(new UserRoleGrant(target, role, AuthorizationScope.global(companyId), reason, now, null, actor));
        organizationAudit.appoint(companyId, actor.getId(), actor.getUsername(), userId, roleId, grant.getId(), reason, correlationId);
        return grantProjection(grant);
    }

    private User lockCompanyFirstAppointmentAuthority(CurrentIdentity principal, long companyId) {
        User actor = platformAuthorization.requireCatalogWrite(principal, PlatformAuthorizationService.GRANT_ASSIGN);
        if (actor.getOwningOrganizationUnitId() != companyId) throw denied();
        return lockAuthority(principal, companyId, "user-role-grant.assign");
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void revokeRoleGrant(CurrentIdentity principal, long companyId, long userId, long grantId) {
        revokeRoleGrant(principal, companyId, userId, grantId, null);
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void revokeRoleGrant(CurrentIdentity principal, long companyId, long userId, long grantId, Long systemId) {
        String permission = "user-role-grant.revoke";
        User actor = lockAuthority(principal, companyId, permission);
        User target = lockGrantTarget(actor, userId);
        if (systemId != null) requireRestrictedTarget(target, companyId, systemId);
        UserRoleGrant grant = grants.findSelectedForUpdate(grantId, userId, companyId)
                .orElseThrow(UserAdministrationService::denied);
        if (grant.getUser().getId() != userId || !selectedCompany(grant, companyId, systemId)
                || "hyflo-bootstrap".equals(grant.getGrantedBy().getUsername())) throw denied();
        actor = lockAuthority(principal, companyId, permission);
        if (systemId != null) requireRestrictedTarget(target, companyId, systemId);
        Instant now = Instant.now().truncatedTo(ChronoUnit.MICROS);
        if (grant.getRevokedAt() != null || (grant.getValidTo() != null && !now.isBefore(grant.getValidTo()))) {
            throw rejected();
        }
        grant.revoke(now, actor);
    }

    private void requireRestrictedTarget(User target, long companyId, long systemId) {
        if (target.getOwningOrganizationUnitId() != companyId) throw denied();
        operatingScopes.requireGrantSystem(companyId, systemId);
    }

    private User lockGrantTarget(User actor, long userId) {
        if (actor.getId() == userId) throw denied();
        User target = users.findForUpdate(userId).filter(user -> !"hyflo-bootstrap".equals(user.getUsername()))
                .orElseThrow(UserAdministrationService::denied);
        rejectPlatformManaged(target);
        return target;
    }

    /** Caller already holds the target User lock, including for historical platform authority. */
    private void rejectPlatformManaged(User target) {
        if (platformGrants.existsByUserId(target.getId())) throw denied();
    }

    static Instant finiteExpiry(String text) {
        if (text == null || text.length() > 40) throw new IllegalArgumentException("Invalid grant expiry");
        try {
            Instant end = Instant.parse(text);
            if (end.isAfter(Instant.parse("9999-12-31T23:59:59.999999Z"))
                    || !end.equals(end.truncatedTo(ChronoUnit.MICROS))) {
                throw new IllegalArgumentException("Invalid grant expiry");
            }
            return end;
        } catch (java.time.DateTimeException invalid) {
            throw new IllegalArgumentException("Invalid grant expiry");
        }
    }

    private static boolean selectedCompany(UserRoleGrant grant, long companyId, Long systemId) {
        AuthorizationScope scope = grant.getAuthorizationScope();
        return scope != null && (systemId == null ? AuthorizationScope.GLOBAL : AuthorizationScope.PIPELINE_SYSTEM).equals(scope.getScopeType())
                && scope.getOrganizationUnitId() == companyId && java.util.Objects.equals(scope.getScopeReferenceId(), systemId)
                && !grant.getRole().isPlatformRole();
    }

    private static Grant grantProjection(UserRoleGrant grant) {
        return new Grant(grant.getId(), grant.getUser().getId(), grant.getRole().getId(), grant.getRole().getCode(),
                grant.getAuthorizationScope().getOrganizationUnitId(), grant.getAuthorizationScope().getScopeType(),
                grant.getValidFrom(), grant.getValidTo(), grant.getRevokedAt(), grant.getReason(),
                grant.getGrantedBy().getId(), grant.getRevokedBy() == null ? null : grant.getRevokedBy().getId(),
                grant.getAuthorizationScope().getScopeReferenceId() == null ? null : grant.getAuthorizationScope().getScopeReferenceId().toString());
    }

    public record Grant(long id, long userId, long roleId, String roleCode, long companyId, String scopeType,
            Instant validFrom, Instant validTo, Instant revokedAt, String reason, long grantedBy, Long revokedBy, String pipelineSystemId) {}

    private void revokeSessions(long userId, Instant now) {
        for (LoginSession session : sessions.findUnrevokedForUpdate(userId)) {
            session.revoke(now.isBefore(session.getStartedAt()) ? session.getStartedAt() : now);
        }
    }

    /** All locks are held by the caller's existing write transaction; never use the read gate for writes. */
    private User lockAuthority(CurrentIdentity principal, long companyId, String requiredPermission) {
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        if (principal == null || authentication == null || !authentication.isAuthenticated()
                || !principal.equals(authentication.getPrincipal())) throw unauthenticated();
        if (companyId <= 0) throw new IllegalArgumentException("Invalid company");
        User actor = users.findForUpdate(principal.userId()).orElseThrow(UserAdministrationService::unauthenticated);
        LoginSession session = sessions.findForUpdate(principal.sessionId()).orElseThrow(UserAdministrationService::unauthenticated);
        IdentityProvider provider = (CapabilityManifest.FACILITY_MANAGE.equals(requiredPermission)
                || CapabilityManifest.TOPOLOGY_MANAGE.equals(requiredPermission)
                || CapabilityManifest.EQUIPMENT_MANAGE.equals(requiredPermission)
                || CapabilityManifest.EQUIPMENT_INSTALLATION_MANAGE.equals(requiredPermission)
                || TelemetryAuthorizationService.writePermission(requiredPermission)
                || MonitoringAuthorizationService.writePermission(requiredPermission)
                || CapabilityManifest.ALARM_ACKNOWLEDGE.equals(requiredPermission)
                ? providers.findByCodeExclusive(IdentityProvider.LOCAL_CODE)
                : providers.findByCodeForWrite(IdentityProvider.LOCAL_CODE))
                .filter(p -> IdentityProvider.LOCAL_CODE.equals(p.getCode()) && p.isEnabled())
                .orElseThrow(UserAdministrationService::unauthenticated);
        Instant now = Instant.now();
        if (session.getUser().getId() != principal.userId() || !session.isActiveAt(now)
                || !principal.username().equals(actor.getUsername()) || !provider.getId().equals(actor.getIdentityProvider().getId())
                || !SessionAuthenticationService.eligible(actor)) throw unauthenticated();

        var candidates = grants.findCompanyCandidatesForWrite(actor.getId(), companyId);
        Instant candidateTime = Instant.now();
        Set<Long> roleIds = candidates.stream()
                .filter(g -> g.getUser().getId().equals(actor.getId()))
                .filter(g -> EffectiveAuthorizationService.matchesCompany(g, companyId, candidateTime))
                .map(g -> g.getRole().getId()).collect(Collectors.toSet());
        Set<Long> inherited = authorization.inheritedRoleIds(actor.getId(), companyId, candidateTime);
        Set<Long> allRoles = new java.util.HashSet<>(roleIds);
        allRoles.addAll(inherited);
        if (allRoles.isEmpty()) throw denied();
        var links = permissions.findForRolesForWrite(allRoles);
        if (!links.stream().anyMatch(link -> EffectiveAuthorizationService.permitsLink(roleIds, inherited, link)
                && requiredPermission.equals(link.getPermission().getCode()))) throw denied();
        if (!companies.lockEligibleCompanyForIdentityWrite(companyId, LocalDate.now(ZoneOffset.UTC))) throw denied();
        Instant finalTime = Instant.now();
        if (!session.isActiveAt(finalTime) || !SessionAuthenticationService.eligible(actor)) throw unauthenticated();
        Set<Long> activeRoles = candidates.stream()
                .filter(g -> g.getUser().getId().equals(actor.getId()))
                .filter(g -> EffectiveAuthorizationService.matchesCompany(g, companyId, finalTime))
                .map(g -> g.getRole().getId()).collect(Collectors.toSet());
        Set<Long> activeInherited = authorization.inheritedRoleIds(actor.getId(), companyId, finalTime);
        if (!links.stream().anyMatch(link -> EffectiveAuthorizationService.permitsLink(activeRoles, activeInherited, link)
                && requiredPermission.equals(link.getPermission().getCode()))
                || !companies.lockEligibleCompanyForIdentityWrite(companyId, LocalDate.ofInstant(finalTime, ZoneOffset.UTC))) throw denied();
        return actor;
    }

    private UserStatus status(String code) {
        return statuses.findByCode(code).filter(s -> s.hasCode(code)).orElseThrow();
    }

    private static Account account(User user) {
        return new Account(user.getId(), user.getUsername(), user.getEmail(), user.getOwningOrganizationUnitId(),
                user.getUserType().getCode(), user.getUserStatus().getCode());
    }
    private static AccessDeniedException denied() { return new AccessDeniedException("Access denied"); }
    private static InsufficientAuthenticationException unauthenticated() { return new InsufficientAuthenticationException("Authentication required"); }
    private static AccountOperationRejected rejected() { return new AccountOperationRejected(); }

    public static final class AccountOperationRejected extends RuntimeException {
        private AccountOperationRejected() { super("Account operation rejected"); }
    }

    public record Account(long id, String username, String email, long companyId, String userTypeCode, String userStatusCode) {}

    @Transactional(propagation = org.springframework.transaction.annotation.Propagation.MANDATORY)
    OrganizationManagementAuthorizationService.Actor requireOrganizationManager(CurrentIdentity principal, long companyId) {
        var actor = lockAuthority(principal, companyId, CapabilityManifest.ORGANIZATION_MANAGE);
        if (!actor.getUserType().hasCode(UserType.HUMAN_CODE)) throw denied();
        return new OrganizationManagementAuthorizationService.Actor(actor.getId(), actor.getUsername());
    }

    @Transactional(propagation = org.springframework.transaction.annotation.Propagation.MANDATORY)
    FacilityManagementAuthorizationService.Actor requireFacilityManager(CurrentIdentity principal, long companyId) {
        var actor = lockAuthority(principal, companyId, CapabilityManifest.FACILITY_MANAGE);
        if (!actor.getUserType().hasCode(UserType.HUMAN_CODE) || actor.getOwningOrganizationUnitId() != companyId)
            throw denied();
        return new FacilityManagementAuthorizationService.Actor(actor.getId(), actor.getUsername());
    }

    @Transactional(propagation = org.springframework.transaction.annotation.Propagation.MANDATORY)
    TopologyManagementAuthorizationService.Actor requireNetworkManager(CurrentIdentity principal, long companyId) {
        var actor = lockAuthority(principal, companyId, CapabilityManifest.TOPOLOGY_MANAGE);
        if (!actor.getUserType().hasCode(UserType.HUMAN_CODE) || actor.getOwningOrganizationUnitId() != companyId)
            throw denied();
        return new TopologyManagementAuthorizationService.Actor(actor.getId(), actor.getUsername());
    }

    @Transactional(propagation = org.springframework.transaction.annotation.Propagation.MANDATORY)
    EquipmentManagementAuthorizationService.Actor requireEquipmentManager(CurrentIdentity principal, long companyId) {
        var actor = lockAuthority(principal, companyId, CapabilityManifest.EQUIPMENT_MANAGE);
        if (!actor.getUserType().hasCode(UserType.HUMAN_CODE) || actor.getOwningOrganizationUnitId() != companyId)
            throw denied();
        return new EquipmentManagementAuthorizationService.Actor(actor.getId(), actor.getUsername());
    }

    @Transactional(propagation = org.springframework.transaction.annotation.Propagation.MANDATORY)
    EquipmentManagementAuthorizationService.Actor requireEquipmentInstallationManager(CurrentIdentity principal, long companyId) {
        var actor = lockAuthority(principal, companyId, CapabilityManifest.EQUIPMENT_INSTALLATION_MANAGE);
        if (!actor.getUserType().hasCode(UserType.HUMAN_CODE) || actor.getOwningOrganizationUnitId() != companyId)
            throw denied();
        return new EquipmentManagementAuthorizationService.Actor(actor.getId(), actor.getUsername());
    }

    public record ManagerAppointment(Grant readGrant, Grant manageGrant) {}

    private User managementAppointer(CurrentIdentity principal, long companyId) {
        var actor = lockCompanyFirstAppointmentAuthority(principal, companyId);
        if (!platformGrantService.hasSupportedCredential(actor.getId())
                || !platformAuthorization.durablePermissions(actor.getId(), Instant.now(), null)
                    .contains(PlatformAuthorizationService.GRANT_ASSIGN)) throw denied();
        return actor;
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public ManagerAppointment initializeFacilityManager(CurrentIdentity principal, long companyId, long userId,
            long readRoleId, long manageRoleId, String reason, String correlation) {
        return appointManager(principal, companyId, userId, readRoleId, manageRoleId, reason, correlation, ManagerKind.FACILITY);
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public ManagerAppointment initializeNetworkManager(CurrentIdentity principal, long companyId, long userId,
            long readRoleId, long manageRoleId, String reason, String correlation) {
        return appointManager(principal, companyId, userId, readRoleId, manageRoleId, reason, correlation, ManagerKind.NETWORK);
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public ManagerAppointment initializeEquipmentManager(CurrentIdentity principal, long companyId, long userId,
            long readRoleId, long manageRoleId, String reason, String correlation) {
        return appointManager(principal, companyId, userId, readRoleId, manageRoleId, reason, correlation, ManagerKind.EQUIPMENT);
    }

    private enum ManagerKind {
        FACILITY(CapabilityManifest.FACILITY_READ, CapabilityManifest.FACILITY_MANAGE),
        NETWORK(CapabilityManifest.TOPOLOGY_READ, CapabilityManifest.TOPOLOGY_MANAGE),
        EQUIPMENT(CapabilityManifest.EQUIPMENT_READ, CapabilityManifest.EQUIPMENT_MANAGE);

        final String read;
        final String manage;
        ManagerKind(String read, String manage) { this.read = read; this.manage = manage; }
    }

    private ManagerAppointment appointManager(CurrentIdentity principal, long companyId, long userId,
            long readRoleId, long manageRoleId, String reason, String correlation, ManagerKind kind) {
        var actor = managementAppointer(principal, companyId);
        if (readRoleId <= 0 || manageRoleId <= 0 || userId <= 0 || reason == null || reason.isBlank()
                || reason.length() > 255) throw new IllegalArgumentException();
        if (readRoleId == manageRoleId) throw rejected();
        var target = lockGrantTarget(actor, userId);
        if (target.getOwningOrganizationUnitId() != companyId || !target.getUserType().hasCode(UserType.HUMAN_CODE)
                || !SessionAuthenticationService.eligible(target) || !platformGrantService.hasSupportedCredential(userId))
            throw denied();
        var required = java.util.Map.of(readRoleId, kind.read,
                manageRoleId, kind.manage);
        var selected = new java.util.TreeMap<Long, Role>();
        for (long id : new java.util.TreeSet<>(required.keySet())) {
            var role = roles.findForUpdate(id).orElseThrow(UserAdministrationService::denied);
            if (!role.isEnabled() || role.isPlatformRole()) throw rejected();
            selected.put(id, role);
        }
        for (long id : selected.keySet()) {
            var links = permissions.findForRolesForWrite(Set.of(id));
            if (links.size() != 1) throw rejected();
            var permission = links.iterator().next().getPermission();
            if (!required.get(id).equals(permission.getCode()) || !CapabilityManifest.supports(permission)
                    || !EffectiveAuthorizationService.validCompanyPermission(permission)) throw rejected();
        }
        var codes = Set.copyOf(required.values());
        Instant now = Instant.now();
        boolean appointed = switch (kind) {
            case FACILITY -> facilityAudit.appointed(companyId);
            case NETWORK -> topologyAudit.appointed(companyId);
            case EQUIPMENT -> equipmentAudit.appointed(companyId);
        };
        if (appointed || grants.countOutstandingPermissions(companyId, codes, now) != 0
                || groupGrants.countOutstandingPermissions(companyId, codes, now) != 0) throw rejected();
        actor = managementAppointer(principal, companyId);
        now = Instant.now().truncatedTo(ChronoUnit.MICROS);
        var read = grants.save(new UserRoleGrant(target, selected.get(readRoleId),
                AuthorizationScope.global(companyId), reason, now, null, actor));
        var manage = grants.save(new UserRoleGrant(target, selected.get(manageRoleId),
                AuthorizationScope.global(companyId), reason, now, null, actor));
        if (kind == ManagerKind.EQUIPMENT) {
            equipmentAudit.appoint(companyId, actor.getId(), actor.getUsername(), userId, readRoleId, manageRoleId,
                    read.getId(), manage.getId(), reason, correlation);
        } else if (kind == ManagerKind.NETWORK) {
            topologyAudit.appoint(companyId, actor.getId(), actor.getUsername(), userId, readRoleId, manageRoleId,
                read.getId(), manage.getId(), reason, correlation);
        } else {
            facilityAudit.appoint(companyId, actor.getId(), actor.getUsername(), userId, readRoleId, manageRoleId,
                read.getId(), manage.getId(), reason, correlation);
        }
        return new ManagerAppointment(grantProjection(read), grantProjection(manage));
    }
}
