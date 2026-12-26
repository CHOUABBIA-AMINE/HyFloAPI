# HyFloAPI Architecture

**Status:** ADOPTED design, 2026-11-24. Structural baseline verified; business behavior remains planned.
**Scope:** Development-only functional test backend. One deployable Spring Boot application, one MySQL database.

## 1. Baseline and differences from HidraAPI

At [HyFloAPI e513487](https://github.com/CHOUABBIA-AMINE/HyFloAPI/commit/e5134870a11469a77eb5bf0e1d81fb2455ef3e74), the root entry point, Maven/CI, environment profiles and five smoke/integration test methods exist. The 351 package-info files establish the six sets and 25 module roots. [Build #5](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/45383085910) passed on this SHA. No business entities, business endpoints, application authorization, or industrial features have been implemented by creating the packages. Default local Spring Security bootstrap and JWT library smoke test are not a completed Identity module.

| Concern | HidraAPI reference | HyFloAPI decision |
|---|---|---|
| Style | DDD/Hexagonal, explicit ports and adapters | Modular Layered; one JPA business model per entity |
| Package root | dz.sh.hidra | dz.sh.hyflo |
| Module placement | Flat 24 roots | 26 roots grouped in six singular sets |
| Java | 21 | 25 |
| Database | PostgreSQL / Flyway | MySQL / Hibernate; Flyway deferred |
| Identity | Local and enterprise integration capability | Local only; business authorization retained |
| Verification | Broad architecture, API, database, documentation and production gates | Existing single mandatory HyFloAPI Build; targeted functional scenarios |
| Production | Production infrastructure documents | No production deployment, HA, calibration or OT assumptions |

## 2. Repository and package organization

```text
HyFloAPI/
  AGENTS.md
  README.md
  docs/
    ARCHITECTURE.md
    MODULES.md
    ROADMAP.md
  .github/workflows/
    build.yml
    hyflo-source-structure-audit.yml
  .mvn/wrapper/
  scripts/
  pom.xml
  mvnw
  mvnw.cmd
  .env.example
  src/
    main/
      java/dz/sh/hyflo/
        HyFloApi.java
        bootstrap/
        kernel/
        platform/
        modules/
          foundation/
          coordination/
          engineering/
          operation/
          safety/
          intelligence/
      resources/
        application.properties
        application-dev.properties
    test/
      java/dz/sh/hyflo/
      resources/application-test.properties
```

Business roots and ownership are listed in [MODULES.md](MODULES.md). The functional sets are a classification and physical package grouping, not independent Maven modules or a mandatory ring dependency order. Retain the root application class to preserve default component and entity scanning.

## 3. Standard business module

Example: `dz.sh.hyflo.modules.engineering.topology`.

```text
topology/
  api/
    controller/PipelineController.java
    request/PipelineCreateRequest.java
    request/PipelineUpdateRequest.java
    response/PipelineResponse.java
    mapper/PipelineMapper.java
  application/
    service/PipelineService.java
  domain/
    model/Pipeline.java
  infrastructure/
    persistence/
      repository/PipelineRepository.java
```

The eight filenames illustrate a proposed basic CRUD slice, not existing source. Each package has package-info.java. No systematic enum, per-module exception or domain-service package. No duplicate PipelineEntity, port, persistence adapter or persistence mapper. Extra packages and public contracts require justified, registered scope.

| Layer | Owns | Allowed dependencies |
|---|---|---|
| API | HTTP, validation, request/response, mapping | Own application and model types for mapping, shared web facilities |
| Application | Use cases, authorization, transactions | Own model and repository, approved cross-module service contracts, shared platform facilities |
| Domain | JPA business model, relationships, invariants | Java, Jakarta Persistence/Validation, restrained Lombok, kernel; no service/repository/HTTP/platform implementation |
| Infrastructure | Spring Data JPA repositories and technical persistence | Own model, Spring Data JPA, platform technical configuration |
| Kernel | Generic exceptions, immutable values, paging, validation/events | Java standard library only |
| Platform | Configuration, security, persistence plumbing, exception/locale, observability, web/realtime/integration | Kernel and technical libraries; business access only through deliberately admitted contracts |

```text
HTTP -> Controller -> Application service -> own JPA repository -> MySQL
          |                 |
       API mapper        Domain model (business invariants + JPA)
```

This is a layered request flow, not strict inward hexagonal source dependency. The application-to-own-repository dependency is intentional. Domain does not call persistence. Controller returns an explicit DTO, not a managed entity. MapStruct is an API mapping tool, not a replacement for domain behavior.

## 4. Boundary and transaction rules

Foundation repository coverage (FDN-REPO-001): each of the 37 JPA entities has a typed Spring Data repository interface in its owning module (Identity 17, Organization 12, Reference 7, Infra 1). The three existing Organization repositories retain their selected operations; the other 34 extend `Repository<Entity, Long>` with no methods. AuthorizationScope is an embeddable and has no standalone repository. The interfaces provide Spring Data discovery and type binding only; they do not expose generic CRUD, REST endpoints or grant permission. Additional operations must be selected with their owning use case and constraints. The existing real-MySQL integration context checks repository registration, entity and identifier types, and module-local interfaces.

Foundation application service coverage (FDN-SVC-001): 37 entity-specific Spring application services, one for every existing JPA entity, in the owning module's application.service package. EmployeeAssignmentService retains the implemented assignment and transfer operations; 36 new service skeletons contain only their corresponding private final owner repository and explicit constructor injection. OrganizationUnitScopeService and AuthorizationScopeService remain separate internal scope services, for 39 total Foundation service classes. The new OrganizationUnitService does not replace or duplicate scope validation. No generic CRUD, new service contract, endpoint or business operation is introduced; structural coverage does not establish a complete workflow. Real-MySQL integration context verifies unique bean discovery and constructor/repository binding for the new classes.

Historical IDN-01 (superseded entry mechanism): IDN-01 provided the explicit one-time trusted Identity initialization command. Run only against an approved disposable development schema after Organization has provisioned an active, date-effective COMPANY-classified unit. Use `java -jar <built-jar> --identity-bootstrap` as the sole argument with normal external database configuration and environment variables HYFLO_BOOTSTRAP_COMPANY_ID, HYFLO_BOOTSTRAP_USERNAME, HYFLO_BOOTSTRAP_EMAIL, HYFLO_BOOTSTRAP_PASSWORD and HYFLO_BOOTSTRAP_OPERATOR. Never pass secrets on the command line. Normal startup never seeds Identity or creates authority; the bootstrap branch uses a non-web context and exits. The password is encoded with the explicit platform IdentityPasswordEncoder, internally delegating to Spring Security's bcrypt encoding (minimum 15 characters, maximum 72 UTF-8 bytes). The typed wrapper is not a globally discoverable PasswordEncoder bean, so the temporary in-memory HTTP account retains its existing authentication configuration without an insecure fallback. The persistent Identity workflow explicitly selects its encoder; runtime local authentication will be wired in its own selected task. The unique LOCAL provider insertion and independent-root emptiness checks guard the single atomic transaction. The reserved disabled SERVICE user hyflo-bootstrap has no credential or grant and is the attribution actor of the one initial HUMAN administrator grant; the trusted operator reference is recorded in the grant reason, not claimed to be an authenticated human identity. The explicit initial permission manifest in ROADMAP.md reserves 15 definitions for the Identity pilot; GLOBAL is limited to the validated company. Existing Identity data or repeated invocation is rejected without restoring authority. No authentication endpoint, runtime authorization or production deployment is delivered. Organization eligibility uses the admitted owner contract; the old classification-only method retains its semantics. No schema changes.

IDN-01-HTTP replaces the historical non-web entry point with exactly GET /v1/setup/status and POST /v1/setup/initialize, under /hyflo/api. Normal servlet startup uses external JWT configuration. Optional HYFLO_SETUP_SECRET (canonical base64, at least 32 random bytes) and HYFLO_SETUP_OPERATOR (bounded trusted operator reference) enable setup only on empty Identity and first-company Organization roots. Status exposes one availability bit; mutation requires one valid X-Hyflo-Setup-Secret header, constant-time comparison, JSON bounded inputs, no caller actor/scope/role/company ID, safe errors and no-store. IdentitySetupService coordinates one READ_COMMITTED transaction; OrganizationSetupService owns initial COMPANY/ACTIVE catalog rows and root unit creation, exports only the new scalar company ID, and reuses Organization eligibility. Unique COMPANY and LOCAL inserts fence concurrent initialization. The existing IdentityBootstrapService creates the exact 17 approved permissions, disabled SERVICE attribution, encoded HUMAN administrator and company-scoped grant; all owner changes roll back together. No automatic seed, CLI, direct-ID HTTP initialization, arbitrary permission changes, schema migration, production deployment or new global administrative authority. Nonfresh roots fail closed even when configuration changes. HTTPS and network restriction are deployment requirements, not verified infrastructure. Runtime acceptance remains subject to exact-SHA MySQL CI.

IDN-02 adds persistent local authentication and the first two Identity HTTP contracts: POST /v1/auth/login and GET /v1/me under /hyflo/api. The former temporary Spring Security in-memory account is removed; normal servlet startup requires external HYFLO_JWT_KEY (base64, at least 32 random bytes). The historical non-web IDN-01 command was independent of signing configuration; IDN-01-HTTP removes it. Login normalizes username, bounds input, applies a bounded single-process fixed-window global/direct-peer/username limiter, locks the user row, verifies the existing bcrypt credential and checks account/provider eligibility. A single application transaction persists LoginSession, SHA-256 digest of a cryptographically random opaque refresh secret and LOGIN_SUCCEEDED before returning tokens; rejected credentials with a persisted LOCAL provider record LOGIN_FAILED in a committed transaction. Missing initialization or failed persistence denies authentication. The platform issues HS256 access JWTs with strict issuer/audience hyflo-api, access type, subject/session IDs, jti and timestamps; defaults access 600s and absolute session 28800s, configurable and bounded. Every protected request validates signature/claims and the current owner-resolved account/session; no cached permissions or token-based privilege claims. At IDN-02, only login POST and health GET were public; own identity and enabled development OpenAPI/Swagger GET required bearer authentication. Subsequent additions are listed below. No HTTP session, Basic, form login, remember-me or global CORS opening; refresh/logout were deferred at IDN-02. The technical limiter is not distributed protection. Explicit DTOs/mapping, no-store token responses and safe authentication errors are implemented; English fallback pending localization. No schema or dependency changes. Effective scoped authorization remains IDN-03; protected engineering and administration are not available merely because login succeeds.

IDN-03 adds direct company-scoped read authorization. The server obtains the authenticated CurrentIdentity, verifies it against the SecurityContext and revalidates its live session in the read transaction. Only exact GLOBAL grants (null target reference) for the requested company and current user, with half-open validity/revocation and enabled roles, contribute actual RolePermission associations. Permission codes must exactly equal the resource/action pair; literal code equality and deduplication occur in Java, independent of database collation. For a protected operation, Identity checks the exact required permission before invoking Organization's company eligibility contract or reading protected data. Standalone decisions and catalog reads use repeatable-read read-only transactions; the catalog fetch shares the authorization transaction. GET /v1/me/permissions returns own sorted direct codes for one eligible company, not a promise of implemented operations; GET /v1/identity/user-statuses requires identity-catalog.read and returns the existing status catalog in code order. Both are bearer-protected with an explicit application gate, safe 400/401/403/503 and no-store. All other unregistered routes remain denied. No group inheritance (IDN-10), non-GLOBAL resource authority, cross-user account administration, new seeds, schema changes or durable authorization decision audit. No cached authorization. Future writes require their own transaction and locking contract; a read snapshot does not establish mutation atomicity. GLOBAL is not an engineering-resource ownership proof.

One business fact has one accountable module. Each repository is private to its owner. A consuming module may use a deliberately exported application service contract with stable IDs and explicit DTOs; it may not import private JPA models, repository interfaces or other modules' controllers. Record named owner, consumer, exposed operation, scope, and failure semantics when a contract is introduced; do not pre-create a matrix of unused interfaces. Model cross-module references using stable identifiers and verify owner eligibility, with database FKs where appropriate without cross-module JPA cascades. No circular module dependencies or generic data-access bypass. Platform is not an alternative owner.

Application services define transaction and authorization boundaries. Multi-owner operations coordinate through owner services with explicit consistency/rollback requirements. Use constraints (not null, unique, FK, checks where appropriate), lifecycle/retirement, optimistic versioning where needed, deterministic pagination, and tests against actual MySQL. Model engineering revisions separately from mutable drafts; published and referenced revisions cannot be silently rewritten. A workflow action records actor, decision, timestamp and target revision; an approval is not proof of physical execution.

## 5. Shared technical capabilities

| Package | Responsibility |
|---|---|
| bootstrap | Startup assembly; entry point remains at root |
| kernel/model, value, pagination, validation, event | Minimal framework-independent primitives only |
| kernel/exception | Reusable typed exception and stable code |
| platform/configuration, persistence | Spring configuration, datasource and transaction support |
| platform/security | Authenticated principal resolution, local security and enforcement |
| platform/exception, localization | Central error translation, locale resolution and fallback |
| platform/web, realtime | HTTP/CORS, WebSocket infrastructure when selected |
| platform/observability, integration | Logging/metrics and reusable technical connectivity |

Current directories are package skeletons. Implement only selected functionality, not all possible utilities.

## 6. API and localization design

Proposed business endpoints use context path `/hyflo/api` and versioned resource paths `/v1/...`, subject to task-specific contract approval. Current health and dev OpenAPI endpoints remain as configured. Explicit DTOs, validated types, units, bounded page size and stable sorting, meaningful HTTP status and generated OpenAPI. No generic CRUD exposure of every JPA entity. Define consistent error envelope based on Spring ProblemDetail with stable machine code, localized detail, status, request/correlation identifier where available and safe field validation information. Handle authentication/filter errors consistently as well as MVC exceptions. No stack traces, secrets, SQL or protected existence disclosures. This is a target, not a currently generated error contract.

Database-managed catalogs return stable IDs and codes plus translated labels. Shared language, geography, unit and common catalogs belong to Reference; business-specific types remain in their owner. Target locale resolution via Accept-Language with supported locales and documented default/fallback (initial languages proposed English, French, Arabic; exact fallback selected with reference task). Resolve labels server-side for all supported locales; no frontend catalog enum or translation table required. Untranslated labels use deterministic fallback, never change code semantics. Do not make hard transition guards configurable merely by adding reference rows. Technical/internal constants may be code-controlled; business catalog values are data.

## 7. Persistence and environments

| Profile | ddl-auto | Purpose |
|---|---|---|
| default | validate | No implicit schema modification |
| dev | update | Disposable local development schema |
| test | create-drop | Isolated Testcontainers MySQL schema only |

Java 25, Spring Boot 4.2.0, wrapper Maven 3.10.2, MapStruct 1.6.3, JJWT 0.13.0, SpringDoc 3.2.1. Dependency versions governed by actual POM/BOM. Database credentials, JWT signing material and optional HTTP setup authority are externalized; the initial administrator password is supplied only in the secured setup request. No production profile, Flyway, migration directories or real-data import. Hibernate update cannot guarantee arbitrary schema transformations; never treat it as a production migration mechanism. Production preparation introduces versioned Flyway baseline, validate, release and rollback checks only under explicit authorization.

### Physical database identifiers

The owner requires the original numeric HyFlo naming convention (see [AGENTS.md](../AGENTS.md)). Preserve T_NN_NN_NN tables, F_00 primary keys, F_NN business and join columns, A_01 version, and explicit table-prefixed UK_NN/FK_NN constraint names. Physical case is preserved by Hibernate's standard naming strategy. Java properties retain descriptive names.

Historical source: [User before correction](https://github.com/CHOUABBIA-AMINE/HyFloAPI/blob/6763b5d12655fe02404af2a43d1807bb90d2e8fb/src/main/java/dz/sh/hyflo/modules/foundation/identity/domain/model/User.java); historical security namespace T_00_02_01–07 was Group, User, Role, Action, ResourceType, Resource, Permission. The historical User model assigned F_00 to ID, A_01 to version, F_01 username, F_02 email and F_08 employee. The owner's [latest model revision](https://github.com/CHOUABBIA-AMINE/HyFloAPI/commit/0c96402a6702467d18a0124d86b8b44d69ac4776) supersedes the previous column reservations: F_01 onward is consecutive across ordinary fields, scalar extra-module references and same-module entity associations, with no separate FK range or reserved gaps. FK and UK constraints each use independent consecutive numbering. Password remains in LocalCredential, not User. See AGENTS.md for mandatory declaration order, lower-camel-case entity association names and single-line JoinColumn annotations. The inventory below records the Identity mappings.

The inventory starts with entities that have no internal foreign-key dependencies. Each subsequent level can depend on entities from earlier levels. The dependencies shown are distinct Identity entities referenced by the model.

| Level | Model | Table | Internal dependencies | Physical fields, purpose and constraints |
|---|---|---|---|---|
| 1 | IdentityProvider | T_10_01_01 | None | F_00 id; F_01 code; F_02 displayName; F_03 enabled. Constraints — UK_01 code. |
| 1 | UserStatus | T_10_01_02 | None | F_00 id; F_01 code; F_02 displayName. Constraints — UK_01 code. |
| 1 | Group | T_10_01_03 | None | Security group. Immutable unique code, display name and retirement. |
| 1 | Role | T_10_01_04 | None | Runtime-configurable role catalog. F_00 id; F_01 immutable unique code; F_02 displayName; F_03 enabled; F_04 immutable platformRole boolean; A_01 version. Existing company roles use false. |
| 1 | Action | T_10_01_05 | None | Immutable unique operation code and label. |
| 1 | ResourceType | T_10_01_06 | None | Immutable unique resource-type code and label. |
| 1 | UserType | T_10_01_07 | None | F_00 id; F_01 code; F_02 nameAr; F_03 nameFr; F_04 nameEn. UK_01 code. HUMAN and SERVICE. |
| 2 | User | T_10_01_08 | IdentityProvider, UserStatus, UserType | F_00 id; F_01 username; F_02 email; F_03 employeeId; F_04 profilePictureFileId; F_05 owningOrganizationUnitId; F_06 identityProvider; F_07 userStatus; F_08 userType; A_01 version. Constraints — UK_01 (F_06,F_01); UK_02 (F_02); UK_03 (F_03); FK_01 identityProvider; FK_02 userStatus; FK_03 userType; FK_04 scalar employee reference to T_10_02_09.F_00 (IDN-13). |
| 2 | Permission | T_10_01_09 | Action, ResourceType | Unique code and unique action/resource-type pair. |
| 3 | LocalCredential | T_10_01_10 | User | F_00 id; F_01 passwordHash; F_02 passwordChangedAt; F_03 user. Constraints — UK_01 user; FK_01 user. |
| 3 | LoginSession | T_10_01_11 | User | User-linked session with expiry and revocation. |
| 3 | AuthenticationEvent | T_10_01_12 | IdentityProvider, User, LoginSession | Provider, event code, timestamp, correlation, optional user for unresolved login failures and immutable optional target session for selective revocation (F_06, T_10_01_12_FK_03). |
| 3 | GroupMembership | T_10_01_13 | User, Group | Effective interval, User actor links at F_04 (grant) and F_05 (revocation), member User at F_06 and Group at F_07. |
| 3 | RolePermission | T_10_01_14 | Role, Permission | Unique role/permission link. Effective scope belongs to role grants. |
| 3 | UserRoleGrant | T_10_01_15 | User, Role | Direct user and role links, embedded scope, interval, reason, and actor attribution. |
| 3 | GroupRoleGrant | T_10_01_16 | Group, Role, User | Group and role links, embedded scope, interval, reason, and actor attribution. |
| 4 | RefreshToken | T_10_01_17 | LoginSession | Unique SHA-256 digest (F_01), issuance (F_02), optional consumption (F_03), and required LoginSession link (F_04). |
| 3 | UserLifecycleEvent | T_10_01_18 | User | F_00 id; F_01 eventCode; F_02 occurredAt; F_03 correlationId; F_04 reason; F_05 previousStatusCode; F_06 resultingStatusCode; F_07 owningOrganizationUnitId; F_08 user (FK_01); F_09 performedBy (FK_02). Append-only lifecycle evidence. |
| 3 | UserEmployeeAssociationEvent | T_10_01_19 | User | F_00 id; F_01 eventCode; F_02 occurredAt; F_03 correlationId; F_04 reason; F_05 owningOrganizationUnitId; F_06 previousEmployeeId; F_07 resultingEmployeeId; F_08 user (FK_01); F_09 performedBy (FK_02). Immutable association evidence; employee IDs are historical scalar snapshots. |
| 3 | PlatformRoleGrant | T_10_01_20 | User, Role | F_00 id; F_01 validFrom; F_02 validTo; F_03 revokedAt; F_04 reason; F_05 correlationId; F_06 revocationReason; F_07 revocationCorrelationId; F_08 user (FK_01); F_09 role (FK_02); F_10 grantedBy (FK_03); F_11 revokedBy (FK_04); A_01 version. Direct platform HUMAN grant; half-open validity, no company selector or deletion. |
| 3 | RoleDefinitionEvent | T_10_01_21 | Role, User, Permission | F_00 id; F_01 eventCode; F_02 occurredAt; F_03 correlationId; F_04 reason; F_05 roleCode; F_06 displayName; F_07 platformRole; F_08 role (FK_01); F_09 performedBy (FK_02). F_10 permission (nullable FK_03); immutable CREATED (null permission), PERMISSION_ASSOCIATED or PERMISSION_REMOVED evidence. |
| 3 | CapabilityReconciliationEvent | T_10_01_22 | User | F_00 id; F_01 occurredAt; F_02 correlationId; F_03 reason; F_04 manifestId; F_05 manifestDigest; F_06 insertedActionCodes; F_07 insertedResourceTypeCodes; F_08 insertedPermissionCodes (TEXT, each domain-bounded to 8192 characters); F_09 performedBy (FK_01). Immutable successful reconciliation evidence including no-op. |
| 3 | GroupDefinitionEvent | T_10_01_23 | Group, User | F_00 id; F_01 eventCode; F_02 occurredAt; F_03 correlationId; F_04 reason; F_05 groupCode; F_06 displayName; F_07 enabled; F_08 group (FK_01); F_09 performedBy (FK_02). Immutable lifecycle snapshots; no version. |

All Identity tables use `T_10_01_NN`, where `10` is Foundation, `01` is Identity, and `NN` is the one-based position in the inventory above. This allocation supersedes the previous Identity table names for fresh development schemas. Several table codes previously identified different entities. An existing schema with Identity tables requires a separately reviewed migration before reuse. The `employeeId`, `profilePictureFileId` and required immutable `owningOrganizationUnitId` columns are scalar owner references. The owning organization unit is a COMPANY-classified unit checked by Organization during bootstrap and account registration; ownership is distinct from operational grants. Prior to IDN-13 they did not create physical cross-module foreign keys; IDN-13 adds only the named Employee FK, with no foreign JPA entity dependency. Other scalar references remain unchanged. `IdentityProvider` remains LOCAL only, and `UserStatus` uses persisted rows with stable codes. UserType is a required immutable association to a stable-code HUMAN or SERVICE classification row; classification alone grants no rights. No preferredLanguageId or catalog seed rows are introduced.

A login session can retain multiple refresh token digests as tokens rotate. The model records consumption once and uses optimistic locking to detect competing updates to a token row. Session expiry and revocation govern token usability. IDN-04 implements atomic rotation and session revocation on reuse through the Identity application service. Access JWTs require no token table.

IDN-05 implements company-owned account administration. New accounts are LOCAL/PENDING, with explicit HUMAN/SERVICE type and no implicit credential, employee link or grant. Existing bootstrap attribution and first administrator have the validated owning company. User ownership is immutable in this scope, not permission to operate in the company. The User table renumbering and new lifecycle evidence table require a fresh disposable schema (never Hibernate-update an earlier physical layout). The seven HTTP operations are GET collection/detail and POST collection/activate/suspend/reactivate/disable at /v1/identity/users with a companyId selector. Collection is bounded to 100 rows, afterId keyset; missing/foreign targets deny identically, and reserved bootstrap is excluded. The exact user.read or operation permission is required. DTOs contain only id/username/email/companyId/type/status; no credentials, grants or event history. Creation conflicts preserve existing global DB uniqueness with generic 409. Mutations deny self-administration, require a reason and server-generated correlation, and record immutable before/after lifecycle evidence. No credential provisioning, reset, owner transfer or employee linking is implemented.

For protected writes, UserAdministrationService uses READ_COMMITTED and a separate locked authority path, not IDN-03 read permission as a write proof. Lock actor User, actor LoginSession, LOCAL provider, direct company grant candidates/role rows, role-permission links and their joined permission catalog rows, then Organization company/type/status; check exact live permission and effective company eligibility. Query target by ID and owner only after gate; lock target User and recheck live authorization after lock acquisition and before evidence append. Lock target unrevoked LoginSessions and revoke on suspend/disable, avoiding resurrection on reactivate. All mutations and UserLifecycleEvent append commit atomically. Activation requires existing local credential; PENDING activation and SUSPENDED reactivation are separate operations, DISABLED is terminal. Lock contention/deadlock fails closed; no automatic retry or claim of global serializability with future mutators. Future grant/role/company writers must preserve locking contracts. General Audit remains its own module; this is Identity-owned business transition evidence, not an audit export or production readiness claim.

IDN-06 admits POST /v1/identity/users/{userId}/credential/initialize and /credential/reset with companyId selector and explicit password/reason input. It uses the same locked company-owned write gate and exact credential.initialize or credential.reset permission, not user.read or account activation. Initialization is one-time for PENDING without a credential; reset requires an existing credential in PENDING, ACTIVE or SUSPENDED, never DISABLED or self/reserved/foreign accounts. Neither operation changes status or grants. The existing bootstrap policy (minimum 15 code points, maximum 72 UTF-8 bytes, nonblank, no normalization) and tagged bcrypt encoder are reused; same current supported password is rejected on reset, no password history. Reset updates the same T_10_01_10 row and revokes all target sessions under the User lock. CREDENTIAL_INITIALIZED / CREDENTIAL_RESET evidence in T_10_01_18 captures unchanged status, owner, actor, reason, time and correlation atomically with the mutation, no secret or hash. Both operations return 204/no-store. Credential input is redacted in diagnostics; no credential read, self-service change, recovery, forced first-login rotation, email delivery or secret delivery mechanism. This is a development administrator-supplied password workflow, not production onboarding. No physical mapping change.

IDN-07 admits POST /v1/identity/users/{userId}/sessions/revoke with companyId and reason, using the exact login-session.revoke permission and IDN-05 locked write authority. After authorization and target User lock, lock its unrevoked LoginSession rows and revoke those live at server decision time. Preserve expired, future and previously revoked rows. A successful account-wide operation records one SESSIONS_REVOKED event with unchanged account status and actor, target, owning company, reason, correlation and time, atomically with session changes. No-live-session conflict is 409; success is 204/no-store with no identifiers or counts. Self, reserved bootstrap, missing and foreign targets deny uniformly. No per-session read/list/selection, new permission or schema, and no change to credential, account status, grants or own-session logout. A new login remains possible for an eligible account.

IDN-08 admits company-scoped GET/POST /v1/identity/users/{userId}/role-grants and POST /v1/identity/users/{userId}/role-grants/{grantId}/revoke with explicit companyId and exact user-role-grant.read/assign/revoke respectively. GLOBAL only, bounded 100-row keyset read (including history) without account discovery; missing recipient and no selected-company grant return empty. Assignment requires an existing enabled exact same role held in a currently effective direct GLOBAL grant that individually covers the entire requested finite interval. Start is server time; expiry is explicit ISO Instant at microsecond precision. Recipient account is locked, self/disabled/reserved targets denied, actual permission links validated and intervals cannot overlap; revoked history remains. Administrative delegation is same-owner-company only. Foreign-owned recipients may receive only roles comprising the explicit catalog-read allowlist identity-catalog.read, role.read, permission.read; unclassified permissions fail closed for foreign delegation. No new roles, resource-scoped or group delegation, scope or role editing. Revoke only exact selected company/recipient/grant, no self or bootstrap-issued grant, cancel future or current unrevoked grant, preserve original assignment reason and actors. Revocation stores actor and time, no separate reason/correlation. No account status/credential/session change or cascading revoke; no full last-admin guarantee. Lock actor authority and target User before grant mutation, revalidate after locks, use existing row and permission locking contracts; future role edits must preserve the foreign-recipient invariant. No schema changes.

`AuthorizationScope` is embedded in both role grant tables. F_04 is the grant reason. F_05 is the scope type, F_06 is the required positive organizationUnitId (a COMPANY-classified OrganizationUnit), and F_07 is the optional target ID. F_08 is the user or group foreign key and F_09 is the role foreign key. The scope types are stable codes carried by the class.

| Scope type | Target ID | Authorization boundary |
|---|---|---|
| GLOBAL | Absent | Company-wide access for the permissions included in the grant. |
| REGION | Region ID | Resources covered by the named region within the company. |
| PIPELINE | Pipeline ID | The named pipeline and its associated resources within the company, as resolved by their owners. |
| INFRASTRUCTURE | Infrastructure ID | The named infrastructure within the company, such as a station, terminal, or valve. |

A company is an OrganizationUnit whose associated OrganizationUnitType has the stable exact code COMPANY; no separate Company entity or OrganizationUnitKind. OrganizationUnitScopeService.requireCompanyUnit(long) is the internal Organization-owned contract consumed by Identity's AuthorizationScopeService.validateCompanyBoundary(AuthorizationScope). It rejects missing and non-company units identically; localized names and parent status do not determine classification. The Identity application service validates the company boundary via this contract, without importing an Organization JPA model or repository. Pure domain factories validate shape only; the owner check is a type check, not effective-date/status eligibility, full authorization, universal grant-write interception or cross-module physical FK enforcement. No company type rows are seeded. Scope target IDs are scalar references. The authorized application service must verify the target type and company ownership through the owning module. A request that cannot be matched to the grant's company, permission and scope must be denied. Both role grant tables reference Identity User (T_10_01_08) through F_10 (grantedBy, required and immutable) and F_11 (revokedBy, set together with revokedAt). The field names distinguish the two audit roles from the recipient association. The application service must derive each actor from the authenticated context. This column layout is for disposable development schemas. These models store scope and grant data. Request-time authorization, login, administrative APIs and catalog seeding require application wiring.

### Organization persistence

Foundation Organization uses the `T_10_02_NN` prefix. Entity codes follow dependency order.

| Model | Table | Internal dependencies |
|---|---|---|
| OrganizationUnitType | T_10_02_01 | None |
| EmployeeType | T_10_02_02 | None |
| EmployeeStatus | T_10_02_03 | None |
| PositionLevel | T_10_02_04 | None |
| PositionStatus | T_10_02_05 | None |
| OrganizationUnitStatus | T_10_02_06 | None |
| AssignmentType | T_10_02_07 | None |
| AssignmentStatus | T_10_02_08 | None |
| Employee | T_10_02_09 | EmployeeType, EmployeeStatus |
| Position | T_10_02_10 | PositionLevel, PositionStatus |
| OrganizationUnit | T_10_02_11 | OrganizationUnitType, optional parent OrganizationUnit, OrganizationUnitStatus |
| EmployeeAssignment | T_10_02_12 | OrganizationUnit, Position, Employee, AssignmentType, AssignmentStatus |

Employee includes optional birth date, Arabic/Latin birthplace and address, email, phone, birth/address locality IDs, nationality country ID and employee picture file ID. Geography and File are foreign-owner scalar references: no cross-module JPA association, physical FK or owner validation is claimed by this task. User email and user profile picture remain independent account fields. OrganizationUnitType retains its table and stable code and adds optional Arabic/French/English descriptions and an active flag (default active, retirement retains historical references). No OrganizationUnitKind or kind field. The existing self-association keeps the mandatory entity-name field convention; getParentUnit exposes its meaning. Position descriptions are optional trilingual text. Organization units have validity dates and a status catalog. Status/type catalogs have finite stable codes and localized labels; no seed values are provisioned. Assignment status is recorded lifecycle metadata; the date lookup remains historical and does not infer authorization. Only ACTIVE creation and ENDED transfer are supported; suspension, cancellation and concurrent secondary assignments require later selection. Renumbering is for disposable fresh schemas only.

The baseline allows one effective assignment per employee on a given date. An assignment starts on an inclusive date and ends on an exclusive date. When employment has an end date, it bounds the assignment. Positions can be reused across units. A transfer ends the previous assignment and creates the replacement in one transaction. The assignment service locks the employee before checking periods or writing changes. Its date lookup returns the historical unit and position in effect on the requested date.

The hierarchy and directory are persisted through JPA. Assignment, transfer and date lookup are internal application operations. Organization REST endpoints and company-bound appointment rules are outside this baseline.

### Reference geography and shared files

| Module | Model | Table | Internal dependencies |
|---|---|---|---|
| Reference | Country | T_10_03_01 | None |
| Reference | Language | T_10_03_02 | None |
| Reference | MeasurementUnit | T_10_03_03 | Required MeasurementDomain |
| Reference | State | T_10_03_04 | Country |
| Reference | District | T_10_03_05 | State |
| Reference | Locality | T_10_03_06 | District |
| Reference | Location | T_10_03_07 | Optional Locality |
| Reference | MeasurementDomain | T_10_03_08 | None |
| Infra | File | T_10_00_01 | None |

Reference stores Arabic, French and English names. Country codes are unique across the catalog. State, district and locality codes are unique within their parent. The required parent joins preserve the full geographic hierarchy. Country codes are normalized to three uppercase ASCII letters (shape only, not ISO membership verification). All four geographic records retain an active flag; Locality also stores an optional postal code. Retirement does not delete historical geography. Language (F_00 id, F_01 lowercase two-letter code, F_02–04 trilingual names, F_05 nativeName, F_06 rightToLeft, F_07 active) and MeasurementUnit (F_00 id, F_01 uppercase stable code, F_02–04 trilingual names, F_05 symbol, F_06 active) use unique immutable codes and default active/retirement. Language code shape is not verified ISO membership; unit symbols preserve case and are not unique identifiers. No conversions, reference-condition inference or translation completeness is implied. Location (F_00 id, F_01–03 trilingual names, F_04 latitude, F_05 longitude, F_06 elevation, F_07 optional locality FK_01) stores finite WGS84 decimal-degree point coordinates and optional metres above mean sea level, not surveyed engineering qualification or route geometry. Identity and Reference renumbering in FDN-DATA-001 is fresh disposable-schema only; do not reuse existing physical schemas through Hibernate update. Company and AuthorizationScope remain unchanged.

The Reference-owned MeasurementDomain catalog stores a generated Long ID at F_00, an immutable uppercase code at F_01 (T_10_03_08_UK_01) and Arabic, French and English names at F_02–F_04. At least one localized name is required. A MeasurementUnit requires exactly one domain through non-updatable F_07 (T_10_03_03_FK_01 → T_10_03_08.F_00). A domain can have multiple units or none. Unit retirement preserves the domain link. The typed repository and constructor-only service follow the existing Foundation binding contract.

Infra stores a unique opaque storage key, original filename, media type, size in bytes and creation time for each file. Other modules can refer to this record by ID. The persistence model is in place for file metadata. Content storage, uploads and downloads require application wiring.

## 8. Security and operational trust

Local accounts, password hashes, grants and effective permissions belong to Identity. Spring Security and token verification belong to platform.security. Persistent LOCAL authentication replaces the historical temporary bootstrap account; the reserved disabled SERVICE attribution record cannot authenticate. Enforce company/operational scope before disclosing data or existence, counts, export/history. Use authenticated actor attribution and least privilege, fail closed, independent decisions where required. External systems, OT, live SCADA, enterprise SSO and real data are not authorized. Audit evidence records who did what and when; Workflow owns transitions and approvals.

Operational chain target: versioned engineering inputs -> telemetry raw/qualified evidence -> monitoring evaluation -> alarm/leak/incident or analytics -> human-reviewed recommendation and decision -> observed outcome. Gas-first synthetic GZ2 scenario; explicit units, quality, timestamps, source and revision IDs. Scenario preparation is separate from numerical execution. Future internal steady/transient engine is deferred; NeqSim/DWSIM/pandapipes are potential integrations only. No automatic field actuation or safety qualification claim.

## 9. Testing and lifecycle

Use existing unit (Surefire) and integration (Failsafe) tests; MySQL 8.4 container for real DB behavior, no skip for unavailable Docker, JaCoCo evidence and CycloneDX SBOM. Build on every main push via `.github/workflows/build.yml`. Tests mirror actual source packages as functionality arrives. Add architecture tests with selected task: kernel isolation, no controller repository dependency, same-module repository access only, explicit public cross-module contracts, no JPA exposure and no forbidden packages. ArchUnit not currently declared; add in that task. No arbitrary coverage percentage on skeleton. OWASP scan is optional and separate. Evidence is exact-SHA test reports, dependency tree, generated artifacts and CI; source-only inspection does not prove runtime. See [ROADMAP.md](ROADMAP.md) for active tasks.

## 10. Reference basis

Adapted from HidraAPI at 007d2d246b244deb4afe9258ab66d19dc7ff2d6c: [architecture overview](https://github.com/CHOUABBIA-AMINE/HidraAPI/blob/007d2d246b244deb4afe9258ab66d19dc7ff2d6c/doc/architecture/ARCHITECTURE_OVERVIEW.md), [module boundaries](https://github.com/CHOUABBIA-AMINE/HidraAPI/blob/007d2d246b244deb4afe9258ab66d19dc7ff2d6c/doc/architecture/MODULE_BOUNDARIES.md), [bounded-context map](https://github.com/CHOUABBIA-AMINE/HidraAPI/blob/007d2d246b244deb4afe9258ab66d19dc7ff2d6c/doc/architecture/BOUNDED_CONTEXT_MAP.md), [cross-module contracts](https://github.com/CHOUABBIA-AMINE/HidraAPI/blob/007d2d246b244deb4afe9258ab66d19dc7ff2d6c/doc/architecture/CROSS_MODULE_CONTRACTS.md), [domain ownership](https://github.com/CHOUABBIA-AMINE/HidraAPI/blob/007d2d246b244deb4afe9258ab66d19dc7ff2d6c/doc/domain/DOMAIN_OWNERSHIP.md), [API conventions](https://github.com/CHOUABBIA-AMINE/HidraAPI/blob/007d2d246b244deb4afe9258ab66d19dc7ff2d6c/doc/api/API_CONVENTIONS.md), [error model](https://github.com/CHOUABBIA-AMINE/HidraAPI/blob/007d2d246b244deb4afe9258ab66d19dc7ff2d6c/doc/api/ERROR_MODEL.md), [security](https://github.com/CHOUABBIA-AMINE/HidraAPI/blob/007d2d246b244deb4afe9258ab66d19dc7ff2d6c/doc/security/SECURITY_ARCHITECTURE.md), [test strategy](https://github.com/CHOUABBIA-AMINE/HidraAPI/blob/007d2d246b244deb4afe9258ab66d19dc7ff2d6c/doc/testing/TEST_STRATEGY.md) and [product vision](https://github.com/CHOUABBIA-AMINE/HidraAPI/blob/007d2d246b244deb4afe9258ab66d19dc7ff2d6c/doc/vision/HIDRA_MASTER_PRODUCT_VISION.md). Hidra's runtime and production claims are not transferred to HyFloAPI.

IDN-04 adds POST /v1/auth/refresh (opaque refresh secret, no access bearer required) and bearer-authenticated POST /v1/auth/logout (current session only). Rotation stores only a successor digest, consumes the old token, retains the original absolute expiry and appends REFRESH_SUCCEEDED atomically; a consumed token presented against an eligible active session revokes that session and appends REFRESH_REPLAY before generic 401. User/session/token locks serialize refresh; logout uses the same user/session order and LOGOUT evidence. A racing duplicate can invalidate the first success; clients must serialize refresh. Existing JWTs remain valid until expiry or session revocation. Login and refresh share bounded global/peer rate limits; no token keys are retained by the limiter. No new physical mappings, permissions, cookie/session infrastructure, external providers or admin revocation. CI acceptance remains in ROADMAP.md.


IDN-09 adds read-only shared role and permission definition catalogs: GET /v1/identity/roles, /v1/identity/permissions, and /v1/identity/roles/{roleId}/permissions. Explicit eligible companyId and live direct GLOBAL authority are checked inside a read-only REPEATABLE_READ transaction before fetching definitions: role.read, permission.read, or both for bundle consultation. Fixed maximum 100 rows by ascending ID with afterId (default zero), no totals. Disabled roles and structurally malformed stored permissions remain visible only as definition metadata; validDefinition reflects the exact resource.action rule, not an implemented route or actual entitlement. Missing role bundle is empty for an authorized reader. Explicit safe DTOs, no-store, existing error conventions and default-deny for unregistered writes. No role/permission mutations, new definitions, grants, account data, schema, localization or resource authority.


IDN-10 (original W18/IDN-06 residual) admits bearer-only POST /v1/auth/password/change with currentPassword and newPassword, no target selector and no token response. Reuses current LOCAL password policy, tagged bcrypt, and login global/peer/authenticated-username limiter; exact SecurityContext principal and active owned session revalidated inside READ_COMMITTED after User/session locks and before mutation. Update the same credential row and revoke every unrevoked session of the authenticated account (including current), retaining timestamp ordering and requiring fresh login. PASSWORD_CHANGED/PASSWORD_CHANGE_FAILED in existing AuthenticationEvent provide user/provider/time/correlation evidence without secret material. Success commits credential, sessions and event atomically; wrong/same password generic 401 with failure evidence, invalid input 400, throttled 429, persistence failure 503. Existing administration/role/scope unchanged. No new tables, permission, forced rotation, password history, external identity or general audit; no in-flight read cancellation or distributed rate limiting claim.


IDN-11 (original IDN-04 residual W16/W17) admits bearer-only GET /v1/auth/sessions and POST /v1/auth/sessions/{sessionId}/revoke. Active own-session metadata only (sessionId, startedAt, expiresAt, current), bounded 100-row ID keyset page in a revalidated repeatable-read snapshot, no account selector or token material. Selective revocation locks User, current session and owned target, checks live principal and target at microsecond decision, denies missing/foreign/current/inactive target uniformly, and leaves current and other sessions untouched. Existing logout handles current session. SESSION_REVOKED event and target revocation commit together, with immutable target association F_06 (nullable for prior event codes) on T_10_01_12 referencing T_10_01_11.F_00 via T_10_01_12_FK_03. No cascade; prior event constructor remains compatible. Fresh disposable development schema only, no migration, no new table or permissions. No device/IP inference or general audit history.


IDN-12 completes W06 company-owned account consultation by extending the existing GET /v1/identity/users with optional usernamePrefix, email, userStatusCode and userTypeCode filters (AND). Prefix is normalized ASCII and compared literally using bound LOCATE; email equality follows the existing database collation. Exact supported status/type codes are validated. The same live user.read gate and owning-company boundary precede the bounded repository query inside REPEATABLE_READ; maximum 100 matching rows, ascending afterId cursor, no totals, reserved bootstrap excluded, existing safe DTO and no-store errors. No global search, grant/employee search, mutation, schema or permission change.


IDN-13 W11: Organization's EmployeeAssignmentService.lockEligibleEmployeeForIdentity validates currently ACTIVE employment and the single ACTIVE effective assignment, then locks and validates the unit ancestry and nearest COMPANY, with cycle/missing/foreign denial and UTC half-open dates. Identity owns the optional HUMAN-only scalar link, not the Employee or hierarchy; link checks eligibility at decision time, unlink remains possible after transfer/retirement. Account owner and grants do not follow transfers. GET /v1/identity/users/{userId}/employee requires exact user-employee.read; POST /employee/link and /employee/unlink require user-employee.associate. Both capabilities are included only in the trusted fresh Identity bootstrap bundle, not runtime auto-provisioned. Read exposes only userId and employeeId; mutations require a distinct actor and reason, lock authority and target, write immutable before/after evidence atomically, and never change account lifecycle, grants, credentials or sessions. Preserve the existing foreign delegation allowlist. User.F_03 nullable named UNIQUE and FK are required. UserEmployeeReferenceConstraint verifies both after Hibernate DDL; only dev/update or test/create-drop with empty User table may create the named missing FK; default validate fails without DDL, no production migration. Test/create-drop removes the managed FK before Hibernate teardown. Historical event IDs are not mutable employee references. Existing T_10_01_18 remains unchanged.


IDN-14 exposes shared Action and ResourceType metadata via GET /v1/identity/actions and /v1/identity/resource-types. Existing exact permission.read, eligible company and live direct GLOBAL authority precede the query within a read-only REPEATABLE_READ transaction. Fixed 100-row ID keyset page, explicit id/code/displayName, no-store and default-deny writes. Catalog rows alone do not prove executable operations or resource ownership. GLOBAL scope is company-wide, not platform-wide; shared catalog registration and role/permission mutations require separate authority. No new schema, seed or permissions.


### IDN-PLATFORM-01 — persistent platform authority and runtime role definition creation

The owner-selected Option B and runtime configuration direction establish independent database-managed platform authority. Role.platformRole is an immutable technical discriminator; role names/codes are configurable data, not access checks. Permission reserves the case-insensitive platform- resource/code namespace and company effective resolution and delegation reject platform roles and reserved permissions even when corrupt links are inserted. Existing company GLOBAL remains company-wide. PlatformRoleGrant is a separate direct temporal HUMAN grant; no company ID, wildcard, group inheritance, SERVICE privilege, or JWT permission cache. Platform authorization requires a live exact CurrentIdentity and enabled role, structurally valid exact implemented permission, and effective grant; writes lock actor, session, LOCAL provider, platform grants/roles and permission links and re-evaluate before mutation/evidence. Candidate reads are actor-specific, bounded to 1001 and fail closed above 1000. Company administrative writes deny a target with any platform grant history after its User lock, including expired/revoked grants; own password/session operations remain independent.

Fresh HTTP setup extends IDN-01-HTTP with optional installer-selected initial platform role code/name and one independent platform grant to the same initial HUMAN, atomically retaining the first company, existing 17 company permissions, company grant and disabled SERVICE attribution. The additional code-backed capabilities are exactly platform-role.read and platform-role.create; no arbitrary seed permissions, mandatory second administrator, or upgrade of existing initialized accounts. Two bearer-only routes GET and POST /v1/platform/roles implement bounded role definition reads and creation; POST accepts code/displayName/platformRole/reason, creates an empty enabled role, returns 201/no-store and persists immutable RoleDefinitionEvent CREATED in the same transaction. No role mutation, permission association, platform grant administration, recovery, frontend or production migration is claimed. Existing company consultation metadata may still expose shared definitions under existing gates, without conferring platform authority. Fresh-schema proof and exact-SHA acceptance required.


### IDN-15 — controlled HTTP capability reconciliation

CapabilityManifest is the single reviewed definition list for the existing 17 company capabilities, the two accepted platform-role capabilities and platform-capability.reconcile. Entries are ordered by exact permission code; SHA-256 covers UTF-8 tab-delimited resource code, action code, permission code, resource label, action label and permission label, each entry ending in newline. Bootstrap consumes this list and assigns only the explicitly selected initial subsets; synthetic internal company-only fixtures retain 17 definitions. Fresh HTTP setup grants the new reconciliation permission; there is no silent privilege upgrade of populated schemas. PlatformAuthorizationService uses an exclusive LOCAL provider lock variant in the existing actor/session/provider/grant/role/link order, without shared lock upgrade, for the reconciliation transaction only. Reuse exact definitions by case-insensitive candidate lookup and exact Java equality of codes/labels and permission pair; reject conflicting candidates. CapabilityReconciliationService records one immutable event after live authorization recheck; the event and all additive inserts share READ_COMMITTED and rollback atomically. TEXT stores sorted newline-delimited inserted code lists with a domain bound of 8192 characters per snapshot, avoiding oversized utf8mb4 VARCHAR rows. No automatic role/grant association, generic catalog mutation, background synchronization, new infrastructure or performance tuning. Runtime business role composition and controlled upgrade provisioning remain subsequent scopes.


### IDN-16 — runtime role-permission composition

Reuse Role, Permission and RolePermission, PlatformRoleAdministrationService, the platform authority gate and RoleDefinitionEvent. Manifest v2 retains the previous 20 supported definitions and adds platform-permission.read, platform-role-permission.associate and platform-role-permission.remove; fresh HTTP setup retains 17 company and explicitly grants six platform capabilities. The two bounded catalog reads expose exact supported status based on code/pair/labels. Association/removal require separate exact operation permission, enabled target role, persisted permission and unique association. Only supported matching-authority definitions may be associated; existing malformed/unsupported links may be removed for remediation on eligible roles. No permission or grant is created/deleted as a side effect. Use READ_COMMITTED with existing actor/session/exclusive LOCAL provider/grant/role/link lock order; exclusive provider serializes composition against capability reconciliation and existing company grant writes. Lock target role and selected permission/link, recheck actor before mutation/evidence. For company additions deny caller's non-ended direct grants, non-ended group grants, and any expansion beyond the entire exact supported three-code foreign-recipient catalog-only bundle when a non-ended foreign grant exists, including future start. Deny all composition writes to platform roles with non-ended direct grants as an interim continuity constraint, not a reserved role name. Reuse immutable RoleDefinitionEvent with nullable Permission F_10/FK_03, CREATED retains null and association/removal require permission. Existing 42 entities remain. No new table, generic CRUD, production migration or upgrade provisioning; assigned platform role editing remains incomplete pending grant management/continuity.


### IDN-17 — runtime role lifecycle

Identity reuses Role, PlatformRoleAdministrationService, PlatformRoleController and RoleDefinitionEvent without new tables or mappings. Manifest v3 adds exactly platform-role.rename and platform-role.retire (25 supported capabilities, 17 company / 8 platform in fresh HTTP setup). Existing internal company-only initialization remains 17. Both operations use READ_COMMITTED and the established actor/session/exclusive LOCAL provider/grant/role/link lock order; target Role is locked and live authority rechecked before mutation and evidence. Labels are configurable and nonunique; code and authority discriminator remain immutable. Retirement disables the role without deleting grant/link history and denies future delegation/composition. The existing non-ended platform direct-grant count and a narrow bootstrap-attributed company direct-grant count (including future starts) enforce interim continuity guards independent of role name. Two immutable RENAMED_FROM/RENAMED events share actor, UTC instant, correlation and reason; RETIRED is one disabled-role snapshot, all with null permission. MANDATORY event persistence participates in the mutation transaction. Existing event mappings and 42 entities remain unchanged. Assigned platform role retirement, complete continuity/recovery and controlled upgrade provisioning remain outside this slice.

### IDN-18 — Platform role assignment in User Management

Existing user management adds bearer-only GET/POST `/v1/identity/users/{userId}/platform-role-grants` and POST `/v1/identity/users/{userId}/platform-role-grants/{grantId}/revoke`. Exact permissions: `platform-user-role-grant.read`, `platform-user-role-grant.assign`, `platform-user-role-grant.revoke`. Existing company role grants are unchanged. New direct platform grants are immediate and nonexpiring for eligible active LOCAL HUMAN users with supported credentials. Assignment denies self, duplicate non-ended grants, unsupported/empty role bundles and delegation beyond the actor's durable authority. History is cursor-paged; revocation retains actor, reason, time and correlation. Exclusive LOCAL provider serialization and target locks protect against concurrent privilege changes. A grant mutation requires at least one durable eligible administrator holding all implemented platform capabilities through effective grants; finite/future grants and over-cap histories do not count. Fresh HTTP setup admits manifest v4 (17 company, 11 platform); no automatic upgrade of an initialized schema. Existing platform-managed account protections and assigned-role composition/retirement restrictions remain. No new entity/table, workflow engine, production migration or recovery workflow. Exact-SHA CI acceptance pending.

### IDN-19 — Group management and membership

Group Management uses existing Group and GroupMembership models and services, plus GroupDefinitionEvent for immutable definition lifecycle evidence. Bearer-only /v1/platform/groups and /{groupId} reads; POST create, /{groupId}/rename, /{groupId}/retire; GET/POST /{groupId}/memberships and POST /{groupId}/memberships/{membershipId}/revoke. Manifest v5 admits seven exact platform group/membership capabilities (17 company, 18 platform), with fresh explicit HTTP setup only. Groups have configurable stable codes and names, no company owner or inherent authority. Only eligible active LOCAL HUMAN users without platform grant history can be added, no self assignment, overlapping non-ended membership or addition to retired groups or groups with non-ended role grants. Retire preserves history, revocation remains possible, all changes use existing exclusive provider and target locks. No inheritance, group role administration, new workflow framework, production migration or automatic initialized-schema upgrade. Membership actor/time evidence is already persisted; no duplicate membership audit records. Development CI pending.

### IDN-20 — Group role assignment and inherited company authorization

Identity reuses GroupRoleGrant and the existing group administration controller to assign, list and revoke finite company GLOBAL group grants. Manifest v6 (17 company/21 platform) adds platform-group-role-grant.read/assign/revoke to fresh explicit setup only. Assignments require independent platform authority and a covering direct same-company role grant; group membership must respect the selected company and cannot amplify delegated authority. Existing GroupMembershipService admits additions to valid already-granted groups only under the same covering direct role checks. EffectiveAuthorizationService combines direct and eligible inherited company role permissions in both protected reads and company mutation decisions, retaining direct-source delegation rules. Active membership, finite effective grant, enabled group and company role, same owner, eligible LOCAL HUMAN and absence of platform grant history are required for inheritance. Exact scope and supported inherited permission checks; no JWT cache, platform inheritance, nested groups, resource authorization, new table or workflow. Exclusive provider serialization protects group changes against shared provider company writes; history and existing role composition guards retained. No automatic upgrade of initialized schemas. Exact-SHA development acceptance pending.


### IDN-22 — Authorized Identity security history consultation

Seven bounded GET collections reuse the six existing immutable Identity event models: /v1/identity/security-history/{authentication,account-lifecycle,employee-associations} requires security-history.read and explicit companyId; /v1/platform/security-history/{role-definitions,group-definitions,capability-reconciliations,unattributed-authentication} requires platform-security-history.read and no company selector. Optional afterId, fixed 100 rows ordered by ID, no counts or exports. Live authorization precedes owner-filtered database reads within read-only REPEATABLE_READ; safe explicit projections omit reason, secrets and private account/employee details, preserve stored event attribution, time, correlation and snapshots. Unattributed failed logins are isolated from company-owned records. Manifest v7 defines 18 company and 22 platform capabilities for fresh explicit setup; no automatic grants to existing initialized schemas. Grant/membership history remains on existing owner routes. No schema or event-write changes; 43 mappings preserved. Runtime acceptance pending exact-SHA CI.


### IDN-23 — Safe assigned-platform role composition and retirement

Existing platform role association, removal and retirement routes now allow changes to assigned roles only under the existing exclusive LOCAL provider gate, independent live operation permission, durable credential-qualified actor authority and prospective continuity. Addition requires pre-existing durable authority for the added supported platform capability and rejects non-ended temporal grant fixtures or unsupported bundles; removal excludes only the exact role/permission link, retirement excludes the entire role. At least one eligible direct nonexpiring HUMAN administrator retains all 22 platform capabilities; actor must retain the authorizing operation after destructive changes. Existing company role guards and grant assignment/revocation semantics remain. Links/grant history and atomic RoleDefinitionEvent evidence retained on retirement. No new routes, permissions, mappings or initialized-schema upgrade/recovery. Manifest v7 remains 40 capabilities. Runtime acceptance pending exact-SHA CI.


### IDN-25 — Protected platform-account lifecycle

Existing User Management now admits five independent bearer-only POST operations under `/v1/identity/users/{userId}/platform-account`: `/suspend`, `/reactivate`, `/disable`, `/credential/reset` and `/sessions/revoke`, gated respectively by platform-user.suspend, platform-user.reactivate, platform-user.disable, platform-credential.reset and platform-login-session.revoke. Manifest v8 defines 45 capabilities (18 company, 27 platform); only fresh explicit setup supplies the expanded initial role, with initialized-schema upgrade deferred by IDN-24. Protected targets are distinct LOCAL HUMAN accounts with any platform grant history, including ended/revoked history. Existing company mutation exclusions remain. Reuse existing User lifecycle transitions, supported LocalCredential hashes, LoginSession and immutable UserLifecycleEvent. Under existing exclusive LOCAL provider/actor/target locks require live exact durable operation authority, a complete credential-qualified administrator (exclude target for suspend/disable/reset), and for credential reset exact durable shared-role coverage of enabled non-ended platform grants and all non-ended same-company GLOBAL direct company grants, including future grants; reject unproved, unsupported, foreign/resource-scoped and over-cap target authority. Suspend/disable/reset revoke target sessions, standalone revocation affects live sessions; reactivation requires supported credential and does not revive old sessions. No new entity/DTO/table, global account discovery, privilege expansion, role/grant mutation or automatic upgrade. Existing actor/target/owner/previous/result status/reason/correlation/time evidence persists atomically. Trusted administrator-supplied password handover remains a bounded development mechanism, not independent target-controlled recovery. Exact-SHA runtime acceptance pending.


## Coordination persistence (DM-C2)

Configuration, Audit, Workflow, Notification and Integration own their own entities and typed repositories. Every table has an identity-generated Long primary key at F_00. In the table below, business columns start at F_01 in the displayed order. A question mark marks an optional column. The five optimistic-lock columns A_01 belong to FeatureFlag, WorkflowInstance, WorkflowTask, NotificationMessage and IntegrationRejectedRecord. Same-module associations use explicitly named restrictive foreign keys to F_00. Actor, role, recipient, organization and owner business target references use scalar identifiers.

| Table | Entity | F_01 onward in order | Unique business key |
|---|---|---|---|
| T_20_01_01 | Parameter | code, owningModule, valueType, description?, active | owningModule + code |
| T_20_01_02 | ParameterValue | revisionNumber, value, effectiveFrom, effectiveTo?, changeReason, changedByActorId, parameter | parameter + revisionNumber; parameter + effectiveFrom |
| T_20_01_03 | FeatureFlag | code, owningModule, description?, enabled, changedAt, changedByActorId | owningModule + code |
| T_20_02_01 | AuditEvent | sourceModule, actionCode, actorNameSnapshot?, targetModule, targetType, targetId, outcome, occurredAt, correlationId, actorId? | — |
| T_20_02_02 | AuditFieldChange | fieldPath, beforeValue?, afterValue?, masked, auditEvent | auditEvent + fieldPath |
| T_20_02_03 | AuditAccessRecord | accessType, purpose, resourceReference, accessedAt, correlationId, actorId, auditEvent? | — |
| T_20_03_01 | WorkflowTargetType | code, owningModule, nameAr?, nameFr?, nameEn?, active | owningModule + code |
| T_20_03_02 | WorkflowDecisionType | code, nameAr?, nameFr?, nameEn?, active | code |
| T_20_03_03 | WorkflowDefinition | code, revisionNumber, publishedAt?, retiredAt?, workflowTargetType | code + revisionNumber |
| T_20_03_04 | WorkflowState | code, nameAr?, nameFr?, nameEn?, initial, terminal, workflowDefinition | workflowDefinition + code |
| T_20_03_05 | WorkflowTransition | code, reasonRequired, workflowDefinition, workflowDecisionType, fromWorkflowState, toWorkflowState | workflowDefinition + code; fromWorkflowState + workflowDecisionType |
| T_20_03_06 | WorkflowInstance | targetRevisionReference, startedAt, completedAt?, targetId, initiatedByActorId, workflowDefinition, workflowState | — |
| T_20_03_07 | WorkflowTask | dueAt?, completedAt?, assignedActorId?, assignedRoleId?, workflowInstance, workflowState | — |
| T_20_03_08 | WorkflowStateHistory | sequence, actorNameSnapshot, reason?, decidedAt, correlationId, decidedByActorId, workflowInstance, workflowTransition, workflowTask? | workflowInstance + sequence |
| T_20_04_01 | NotificationType | code, nameAr?, nameFr?, nameEn?, priority, active | code |
| T_20_04_02 | NotificationTemplate | code, revisionNumber, locale, subject, body | code + revisionNumber + locale |
| T_20_04_03 | NotificationRequest | sourceModule, sourceEventKey, targetReference?, requestedAt, notificationType | — |
| T_20_04_04 | NotificationMessage | channelCode, renderedSubject, renderedBody, readAt?, recipientUserId, notificationRequest, notificationTemplate? | notificationRequest + recipientUserId + channelCode |
| T_20_04_05 | NotificationDeliveryAttempt | attemptNumber, attemptedAt, outcome, failureCode?, notificationMessage | notificationMessage + attemptNumber |
| T_20_05_01 | ExternalSystem | code, nameAr?, nameFr?, nameEn?, enabled, ownerOrganizationUnitId | code |
| T_20_05_02 | IntegrationJobRun | operationCode, direction, startedAt, completedAt?, outcome?, triggeredByActorId?, externalSystem | — |
| T_20_05_03 | IntegrationExchangeMessage | direction, externalMessageId?, payloadReference?, payloadHash?, exchangedAt, correlationId, externalSystem, integrationJobRun? | externalSystem + direction + externalMessageId when present |
| T_20_05_04 | IntegrationRejectedRecord | recordReference, targetModule, failureStage, reasonCode, rejectedAt, resolvedAt?, integrationExchangeMessage | — |

Workflow instances pin a definition revision and a target revision. Decision history stores the actual deciding actor, decision time and transition. Audit remains insert-oriented. Notification stores reading and delivery evidence independently. Integration links a message to an optional run from the same system and direction. Entity constructors validate local invariants. Cross-owner authority checks, transactional workflow execution, notification dispatch and external connectivity belong to later use-case stages.

## DM-C3 initial Engineering persistence inventory

The 34 C3 models and two Reference prerequisites use generated Long identifiers, explicit numeric columns, restrictive same-owner foreign keys and stable scalar cross-owner IDs. Business catalogs are configurable data; no seed or generic CRUD is introduced. The two additional Foundation services provide only constructor binding. Total business entities: 46 Foundation, 23 Coordination, 34 Engineering. All below use F_00 for ID and F_01 onward in the listed order. Question marks mean nullable. Each named UK and FK uses its sequential table-prefixed number. See DM-C3 in ROADMAP.md for units, invariants, deferred engineering details and owner resolution gates. No existing accepted table is renumbered. Fresh disposable schema only.

#### foundation/reference

| Table | Entity | Ordered fields after F_00 | Unique keys |
|---|---|---|---|
| T_10_03_09 | Product | code, nameAr?, nameFr?, nameEn?, density?, dynamicViscosity?, flashPoint?, sulfurMassFraction?, hazardous?, active, propertyTemperatureK?, propertyPressureBarAbsolute? | code |
| T_10_03_10 | Alloy | code, nameAr?, nameFr?, nameEn?, descriptionAr?, descriptionFr?, descriptionEn?, active | code |
| T_10_03_11 | OperationType | code, nameAr?, nameFr?, nameEn?, descriptionAr?, descriptionFr?, descriptionEn?, active | code |
| T_10_03_12 | MeasurementMetric | code, nameAr?, nameFr?, nameEn?, descriptionAr?, descriptionFr?, descriptionEn?, active, measurementDomain? | code |
| T_10_03_14 | GeographicMapPoint | kind, state, priority, sourceReference, location, locality? | location and published city locality independently |

#### engineering/topology

| Table | Entity | Ordered fields after F_00 | Unique keys |
|---|---|---|---|
| T_30_01_01 | PipelineSystemType | code, nameAr?, nameFr?, nameEn?, active | code |
| T_30_01_02 | PipelineType | code, nameAr?, nameFr?, nameEn?, active | code |
| T_30_01_03 | OperationalStatus | code, nameAr?, nameFr?, nameEn?, active | code |
| T_30_01_04 | ConnectionType | code, nameAr?, nameFr?, nameEn?, active | code |
| T_30_01_05 | FlowDirection | code, nameAr?, nameFr?, nameEn?, active | code |
| T_30_01_06 | PipelineSystem | code, nameAr?, nameFr?, nameEn?, commissioningDate?, retirementDate?, productId?, ownerOrganizationUnitId, pipelineSystemType, operationalStatus, version (technical A_01) | code |
| T_30_01_07 | Pipeline | code, name, nominalDiameter, nominalThickness?, lengthKm, nominalRoughness?, designMaxPressureBarAbsolute?, designMinPressureBarAbsolute?, operatingMaxPressureBarAbsolute?, operatingMinPressureBarAbsolute?, designCapacity?, operatingCapacity?, installationDate?, commissioningDate?, decommissioningDate?, retirementDate?, nominalConstructionMaterial?, ownerOrganizationUnitId, departureFacilityId?, arrivalFacilityId?, pipelineSystem, pipelineType, operationalStatus | code |
| T_30_01_08 | PipelineSegment | code, name, outsideDiameterMm, wallThicknessMm, lengthKm, roughnessMm?, startPointKm, endPointKm, installationDate?, commissioningDate?, decommissioningDate?, retirementDate?, terrainType?, managerOrganizationUnitId?, constructionMaterialId?, exteriorCoatingId?, interiorCoatingId?, departureFacilityId?, arrivalFacilityId?, pipeline, operationalStatus | pipeline+code |
| T_30_01_09 | Coordinate | sequence, latitude, longitude, elevationM?, chainageKm?, pipelineSegment | pipelineSegment+sequence |
| T_30_01_10 | TopologyNode | code, name, facilityId? | code |
| T_30_01_11 | TopologyConnection | code, pipelineSystem, fromTopologyNode, toTopologyNode, pipelineSegment?, connectionType, flowDirection | pipelineSystem+code |
| T_30_01_12 | PipelineSupplier | supplyDate?, contractReference?, batchReference?, partyId, pipeline, pipelineSegment? | none |
| T_30_01_13 | PipelineSystemFacility | facilityId, pipelineSystem | pipelineSystem+facilityId |
| T_30_01_14 | TopologyRevision | revisionNumber, contentHash, publishedAt?, snapshotFileId, workflowInstanceId?, publishedByActorId?, pipelineSystem | pipelineSystem+revisionNumber |
| T_30_01_15 | TopologyReachPlacement | sourceVersion, entryKm, exitKm, parentTieKm?, cumulative, orientation, sourceHash, recordedAt, companyId, topologyConnection, topologyReachPlacement? | topologyConnection+sourceVersion |

TopologyReachPlacement records a measured reach for a physical connection. T_30_01_15_UK_01 makes the connection and source version (F_10, F_01) unique. FK_01 links F_10 to T_30_01_11.F_00. FK_02 links F_11 to the exact parent version in T_30_01_15.F_00. Entry, exit and parent tie PK (F_02 through F_04) use DECIMAL(19,6) kilometres. Entry and exit follow graph order. The cumulative flag distinguishes cumulative from local PK. Signed orientation (+1 or −1) is independent of flow direction. Only roots omit both parent and tie. The child starts at a recorded parent endpoint with matching PK. An interior junction requires an explicit split in the parent graph.

The protected pipeline placements read checks the latest version per connection against the authorized graph and a SHA-256 fingerprint of connection, system, pipeline, segment, endpoint and survey evidence, including bounds, length, ordered points and missing values. It withholds stale or incomplete chains without falling back to older versions. The read leaves geometry and schematic data unchanged. W4D-A adds no authoring endpoint or backfill.

Pipeline stores nominal dimension designations, length in kilometres and both capacity amounts in m³/h (`CUBIC_METRE_PER_HOUR`). Pipeline reads the product from PipelineSystem. Pipeline.nominalRoughness and Pipeline.nominalConstructionMaterial are optional descriptive text. Each PipelineSegment owns its material and exterior and interior coating references. PipelineSegment stores physical diameter, thickness and numeric roughness in millimetres. PipelineSegment length and both segment and coordinate chainage use kilometres. Coordinate elevation uses metres. Pipeline owns the organization reference, and each segment can identify its managing unit independently. The revised field allocations for Pipeline and Equipment require a fresh development schema.

TopologyNode identifies a graph point and may link to a Facility for site attributes. TopologyConnection records how nodes are linked, including type and flow direction. It can reference a physical segment or represent a logical link.

#### engineering/assets

| Table | Entity | Ordered fields after F_00 | Unique keys |
|---|---|---|---|
| T_30_02_01 | FacilityType | code, nameAr?, nameFr?, nameEn?, active, station, markerKind?, facilityCategory?, terminal, graphicalSymbol? | code |
| T_30_02_02 | EquipmentType | code, nameAr?, nameFr?, nameEn?, active | code |
| T_30_02_03 | AssetStatus | code, nameAr?, nameFr?, nameEn?, active | code |
| T_30_02_04 | Facility | code, name, nominalCapacity?, installationDate?, commissioningDate?, decommissioningDate?, retirementDate?, locationId?, ownerOrganizationUnitId, managerOrganizationUnitId?, supplierPartyId?, facilityType, assetStatus, parentFacility?, version (technical A_01) | code |
| T_30_02_05 | Equipment | code, name, serialNumber?, batchNumber?, manufacturingDate?, decommissioningDate?, retirementDate?, ownerOrganizationUnitId, equipmentModel, assetStatus | code |
| T_30_02_06 | EquipmentModel | code, name, modelNumber, technicalDescription?, manufacturerPartyId, equipmentType | manufacturerPartyId+code |
| T_30_02_07 | EquipmentInstallation | installationDate, commissioningDate?, removalDate?, pipelineSegmentId?, installerPartyId?, evidenceFileId?, equipment, facility? | equipment+installationDate |
| T_30_02_08 | EquipmentAttributeDefinition | code, nameAr?, nameFr?, nameEn?, valueType, required, active, measurementDomainId?, equipmentType | equipmentType+code |
| T_30_02_09 | EquipmentAttributeValue | numericValue?, textValue?, booleanValue?, dateValue?, effectiveFrom, effectiveTo?, measurementUnitId?, equipment, equipmentAttributeDefinition | equipment+equipmentAttributeDefinition+effectiveFrom |
| T_30_02_10 | AssetLifecycleEvent | eventCode, occurredAt, reason, actorId, equipment?, facility?, previousAssetStatus?, resultingAssetStatus | none |
| T_30_02_11 | MaintenanceWorkOrder | code, description, plannedAt?, startedAt?, completedAt?, statusCode, assignedOrganizationUnitId?, assignedActorId?, workflowInstanceId?, equipment | code |
| T_30_02_12 | FacilityProduct | productId, facility | facility+productId |
| T_30_02_13 | FacilityParty | partyId, partyRoleId, facility | facility+partyId+partyRoleId |
| T_30_02_14 | FacilityCategory | code, nameAr?, nameFr?, nameEn?, active | code |
| T_30_02_15 | GraphicalSymbol | code, nameAr?, nameFr?, nameEn?, svgContent, active, version (A_01) | code |

Facility.nominalCapacity is optional nominal volumetric throughput in m³/h (`CUBIC_METRE_PER_HOUR`). Facility keeps a required owner and can identify a managing organization unit independently. The revised node, connection and Facility mappings require a fresh development schema.

Every Equipment record requires an EquipmentModel. Equipment reads type, manufacturer and model number from that model. Reconcile source records with a catalog model before creating Equipment.

#### engineering/party

| Table | Entity | Ordered fields after F_00 | Unique keys |
|---|---|---|---|
| T_30_03_01 | PartyType | code, nameAr?, nameFr?, nameEn?, active | code |
| T_30_03_02 | PartyStatus | code, nameAr?, nameFr?, nameEn?, active | code |
| T_30_03_03 | PartyRole | code, nameAr?, nameFr?, nameEn?, active | code |
| T_30_03_04 | Party | code, legalName, tradeName?, shortName?, registrationNumber?, taxIdentifier?, countryId?, partyType, partyStatus | code |
| T_30_03_05 | PartyRoleAssignment | validFrom, validTo?, party, partyRole | party+partyRole+validFrom |
| T_30_03_06 | PartyAddress | address, postalCode?, primaryAddress, countryId?, localityId?, party | none |
| T_30_03_07 | PartyContactPoint | contactTypeCode, value, primaryContact, party | party+contactTypeCode+value |

## DM-C4 initial Operation persistence inventory

See the [DM-REV-08 reconciliation](DM-REV-08-CLOSURE.md) for corrected correlation diagrams, column mappings and accepted reference evidence.

57 Operation-owned models and typed repositories following DM-REV-02; 162 business entities across C1–C4 (48 Foundation, 23 Coordination, 34 Engineering, 57 Operation). F_00 generated Long, F_01 onward by the listed field order, '?' nullable, explicit same-module restrictive FK and UK names, scalar cross-owner IDs. DM-C4 originally had 59 Operation models. DM-REV-02 transfers OperationType and MeasurementMetric to Reference; no duplicate measurement catalog or unit master remains. The tables below reflect the reconciled physical inventory. Raw observations, qualified observations, planning targets, custody evidence, documents and reports have separate ownership. No runtime acquisition, evaluation, approval, fiscal calculation or report generation is implied. See ROADMAP.md DM-C4 for field types, conditions and owner eligibility gates.

#### operation/telemetry

| Table | Entity | Ordered fields after F_00 | Unique keys |
|---|---|---|---|
| T_40_01_01 | ReadingSourceNature | code, nameAr?, nameFr?, nameEn?, descriptionAr?, descriptionFr?, descriptionEn?, active | code |
| T_40_01_02 | DataSource | code, nameAr?, nameFr?, nameEn?, descriptionAr?, descriptionFr?, descriptionEn?, active, ownerOrganizationUnitId, externalSystemId?, readingSourceNature | code |
| T_40_01_03 | ReadingSlot | code, nameAr?, nameFr?, nameEn?, startTime, endTime, displayOrder, active | code |
| T_40_01_04 | QualityFlag | code, nameAr?, nameFr?, nameEn?, descriptionAr?, descriptionFr?, descriptionEn?, active, severityLevel | code |
| T_40_01_05 | ValidationStatus | code, nameAr?, nameFr?, nameEn?, descriptionAr?, descriptionFr?, descriptionEn?, active | code |
| T_40_01_08 | TelemetryPoint | code, nameAr?, nameFr?, nameEn?, valueType, samplingPeriodSeconds?, active, measurementUnitId?, measurementMetricId | code |
| T_40_01_09 | TelemetryPointBinding | targetTypeCode, effectiveFrom, effectiveTo?, targetId, topologyRevisionId?, telemetryPoint, dataSource | telemetryPoint+effectiveFrom |
| T_40_01_10 | TelemetryIngestionBatch | correlationId, startedAt, completedAt?, receivedCount, acceptedCount, rejectedCount, duplicateCount, quarantinedCount, triggeredByActorId?, dataSource | dataSource+correlationId |
| T_40_01_11 | TelemetryReading | readingDate, sourceTimestamp, recordedAt, receivedAt, periodStart?, periodEnd?, sourceSequenceNumber?, correlationId, numericValue?, textValue?, booleanValue?, pressureBasis?, volumeBasis?, referenceTemperatureK?, referencePressureBarAbsolute?, notes?, calculationMethod?, calculatedAt?, measurementUnitId?, productId?, recordedByActorId?, recordedByEmployeeId?, operationTypeId?, telemetryPointBinding, telemetryIngestionBatch?, readingSlot?, qualityFlag?, sourceTelemetryReading? | none |
| T_40_01_12 | TelemetryQualityAssessment | submittedAt?, assessedAt, reason?, assessedByActorId, assessedByEmployeeId?, workflowInstanceId?, telemetryReading, validationStatus, qualityFlag | none |
| T_40_01_13 | TrustedTelemetryReading | trustedAt, numericValue?, textValue?, booleanValue?, pressureBasis?, volumeBasis?, referenceTemperatureK?, referencePressureBarAbsolute?, measurementUnitId?, telemetryReading, telemetryQualityAssessment | telemetryQualityAssessment |

#### operation/monitoring

| Table | Entity | Ordered fields after F_00 | Unique keys |
|---|---|---|---|
| T_40_02_01 | MonitoringSeverity | code, nameAr?, nameFr?, nameEn?, descriptionAr?, descriptionFr?, descriptionEn?, active | code |
| T_40_02_02 | MonitoringOutcome | code, nameAr?, nameFr?, nameEn?, descriptionAr?, descriptionFr?, descriptionEn?, active | code |
| T_40_02_03 | MonitoringRule | code, nameAr?, nameFr?, nameEn?, targetTypeCode, metricCode?, active, createdByActorId, targetId, telemetryPointId?, measurementMetricId? | code |
| T_40_02_04 | MonitoringThreshold | revisionNumber, lowValue?, highValue?, tolerance?, pressureBasis?, volumeBasis?, referenceTemperatureK?, referencePressureBarAbsolute?, validFrom, validTo?, measurementUnitId, monitoringRule, monitoringSeverity | monitoringRule+revisionNumber |
| T_40_02_05 | MonitoringEvaluation | evaluatedAt, observedAt, actualValue, pressureBasis?, volumeBasis?, referenceTemperatureK?, referencePressureBarAbsolute?, correlationId, measurementUnitId, trustedTelemetryReadingId, planRevisionId?, monitoringThreshold, monitoringOutcome | none |
| T_40_02_06 | PlanActualDeviation | detectedAt, actualValue, expectedValue, differenceValue, differencePercent?, reason?, baselineCode, measurementUnitId, planTargetId?, trustedTelemetryReadingId, monitoringEvaluation, monitoringSeverity | none |
| T_40_02_07 | OperationalState | stateAt, targetTypeCode, targetId, telemetryPointId?, monitoringEvaluation, monitoringOutcome | none |
| T_40_02_08 | MonitoringAlertCandidate | candidateCode, createdAt, expiresAt?, summary, monitoringEvaluation, planActualDeviation?, monitoringSeverity | candidateCode |

#### operation/planning

| Table | Entity | Ordered fields after F_00 | Unique keys |
|---|---|---|---|
| T_40_03_01 | PlanStatus | code, nameAr?, nameFr?, nameEn?, descriptionAr?, descriptionFr?, descriptionEn?, active | code |
| T_40_03_02 | PlanningPeriod | code, nameAr?, nameFr?, nameEn?, periodStart, periodEnd, timeZone, ownerOrganizationUnitId | ownerOrganizationUnitId+code |
| T_40_03_03 | OperationalPlan | code, nameAr?, nameFr?, nameEn?, targetTypeCode, createdAt, productId?, targetId, ownerOrganizationUnitId, createdByActorId, planningPeriod | ownerOrganizationUnitId+code |
| T_40_03_04 | PlanRevision | revisionNumber, scenarioCode?, notes?, changeReason?, createdAt, submittedAt?, approvedAt?, createdByActorId, submittedByActorId?, approvedByActorId?, workflowInstanceId?, operationalPlan, planStatus, previousPlanRevision? | operationalPlan+revisionNumber |
| T_40_03_05 | PlanTarget | targetTypeCode, metricCode?, targetValue, toleranceLow?, toleranceHigh?, validFrom, validTo, pressureBasis?, volumeBasis?, referenceTemperatureK?, referencePressureBarAbsolute?, targetId, telemetryPointId?, measurementUnitId, measurementMetricId?, planRevision | none |
| T_40_03_06 | PlanConstraint | constraintCode, targetTypeCode, description, lowValue?, highValue?, blocking, validFrom, validTo, targetId, measurementUnitId?, planRevision | none |
| T_40_03_07 | Nomination | code, periodStart, periodEnd, quantity, rate?, priority?, sourceTypeCode, destinationTypeCode, referenceTemperatureK?, referencePressureBarAbsolute?, productId, quantityUnitId, rateUnitId?, sourceId, destinationId, shipperPartyId, counterpartyId?, planRevision | planRevision+code |
| T_40_03_08 | ForecastSeries | code, targetTypeCode, generatedAt, methodCode, targetId, productId?, operationTypeId?, supervisorEmployeeId?, analyticsRunId?, planningPeriod | code |
| T_40_03_09 | ForecastPoint | forecastAt, validFrom, validTo, predictedValue, adjustedValue?, adjustmentNotes?, confidence?, actualValue?, accuracy?, measurementUnitId, trustedTelemetryReadingId?, adjustedByActorId?, forecastSeries | forecastSeries+forecastAt+validFrom |

#### operation/custody

| Table | Entity | Ordered fields after F_00 | Unique keys |
|---|---|---|---|
| T_40_04_01 | CustodyStatus | scopeCode, code, nameAr?, nameFr?, nameEn?, descriptionAr?, descriptionFr?, descriptionEn?, active | scopeCode+code |
| T_40_04_02 | CustodyDirection | code, nameAr?, nameFr?, nameEn?, descriptionAr?, descriptionFr?, descriptionEn?, active | code |
| T_40_04_03 | CustodyTransferPoint | code, nameAr?, nameFr?, nameEn?, targetTypeCode, validFrom, validTo?, targetId, productId, ownerOrganizationUnitId, custodyDirection | code |
| T_40_04_04 | CustodyAgreement | agreementNumber, title, description?, validFrom, validTo?, documentVersionId?, createdByActorId, custodyTransferPoint, custodyStatus | agreementNumber |
| T_40_04_05 | CustodyAgreementParty | validFrom, validTo?, partyId, partyRoleId, custodyAgreement | custodyAgreement+partyId+partyRoleId+validFrom |
| T_40_04_06 | CustodyMeteringSystem | code, name, validFrom, validTo?, equipmentId, calibrationDocumentVersionId?, custodyTransferPoint | code |
| T_40_04_07 | CustodyMeasurementPeriod | periodCode, periodStart, periodEnd, lockedAt?, approvedAt?, lockedByActorId?, approvedByActorId?, workflowInstanceId?, custodyAgreement, custodyStatus | custodyAgreement+periodCode |
| T_40_04_08 | CustodyMeasurementSnapshot | metricCode?, measuredAt, observedValue, correctedValue?, referenceTemperatureK?, referencePressureBarAbsolute?, acceptedForCustody, qualityCodeSnapshot, pressureBasis?, volumeBasis?, observedUnitId, correctedUnitId?, trustedTelemetryReadingId, measurementMetricId?, custodyMeasurementPeriod, custodyMeteringSystem | none |
| T_40_04_09 | CustodyQuantityCalculation | calculationNumber, methodCode, calculatedAt, observedQuantity, correctedQuantity?, correctionFactor?, referenceTemperatureK?, referencePressureBarAbsolute?, evidenceFileId?, observedUnitId, correctedUnitId?, calculatedByActorId, custodyMeasurementPeriod | calculationNumber |
| T_40_04_10 | CustodyTransferTicket | ticketNumber, issuedAt, approvedAt?, issuedByActorId, approvedByActorId?, workflowInstanceId?, custodyMeasurementPeriod, custodyQuantityCalculation, custodyStatus | ticketNumber |
| T_40_04_11 | CustodyTicketLine | lineNumber, quantity, referenceTemperatureK?, referencePressureBarAbsolute?, description?, productId, measurementUnitId, custodyTransferTicket | custodyTransferTicket+lineNumber |
| T_40_04_12 | CustodyReconciliation | reconciliationNumber, totalTicketQuantity, totalMeasuredQuantity, differenceQuantity, differencePercent?, reconciledAt, approvedAt?, measurementUnitId, reconciledByActorId, approvedByActorId?, workflowInstanceId?, custodyMeasurementPeriod, custodyStatus | reconciliationNumber |
| T_40_04_13 | CustodyDiscrepancy | discrepancyNumber, differenceQuantity, description, rootCause?, resolution?, openedAt, resolvedAt?, measurementUnitId, assignedActorId?, resolvedByActorId?, custodyReconciliation, custodyStatus | discrepancyNumber |
| T_40_04_14 | CustodyQualitySample | sampleCode, sampledAt, metricCode?, measuredValue, measurementUnitId, certificateDocumentVersionId?, sampledByActorId, measurementMetricId?, custodyMeasurementPeriod | custodyMeasurementPeriod+sampleCode+metricCode; custodyMeasurementPeriod+sampleCode+measurementMetricId |

#### operation/documents

| Table | Entity | Ordered fields after F_00 | Unique keys |
|---|---|---|---|
| T_40_05_01 | DocumentType | code, nameAr?, nameFr?, nameEn?, descriptionAr?, descriptionFr?, descriptionEn?, active | code |
| T_40_05_02 | DocumentClassification | code, nameAr?, nameFr?, nameEn?, descriptionAr?, descriptionFr?, descriptionEn?, active | code |
| T_40_05_03 | DocumentStatus | scopeCode, code, nameAr?, nameFr?, nameEn?, descriptionAr?, descriptionFr?, descriptionEn?, active | scopeCode+code |
| T_40_05_04 | Document | code, titleAr?, titleFr?, titleEn?, ownerModule, ownerTargetTypeCode, createdAt, archivedAt?, ownerTargetId, ownerOrganizationUnitId, createdByActorId, documentType, documentClassification, documentStatus | ownerOrganizationUnitId+code |
| T_40_05_05 | DocumentVersion | versionNumber, titleAr?, titleFr?, titleEn?, description?, documentDate?, effectiveFrom?, effectiveTo?, uploadedAt, approvedAt?, contentHash, fileId, languageId?, uploadedByActorId, approvedByActorId?, workflowInstanceId?, document, documentStatus | document+versionNumber |
| T_40_05_06 | DocumentTargetLink | targetModule, targetTypeCode, linkRoleCode, primaryLink, linkedAt, unlinkedAt?, targetId, linkedByActorId, document, documentVersion? | none |

#### operation/reporting

| Table | Entity | Ordered fields after F_00 | Unique keys |
|---|---|---|---|
| T_40_06_01 | ReportStatus | scopeCode, code, nameAr?, nameFr?, nameEn?, descriptionAr?, descriptionFr?, descriptionEn?, active | scopeCode+code |
| T_40_06_02 | ReportDefinition | code, nameAr?, nameFr?, nameEn?, description?, ownerModule, active, ownerOrganizationUnitId | ownerOrganizationUnitId+code |
| T_40_06_03 | ReportDefinitionRevision | revisionNumber, contentHash, createdAt, activatedAt?, retiredAt?, requiresApproval, restricted, templateFileId, createdByActorId, reportDefinition | reportDefinition+revisionNumber |
| T_40_06_04 | ReportParameterDefinition | code, nameAr?, nameFr?, nameEn?, valueType, required, displayOrder, reportDefinitionRevision | reportDefinitionRevision+code |
| T_40_06_05 | ReportRequest | purpose, correlationId, requestedAt, requestedByActorId, organizationUnitId, workflowInstanceId?, reportDefinitionRevision, reportStatus | correlationId |
| T_40_06_06 | ReportParameterValue | textValue?, numericValue?, booleanValue?, dateValue?, instantValue?, reportRequest, reportParameterDefinition | reportRequest+reportParameterDefinition |
| T_40_06_07 | ReportRun | runNumber, queuedAt, startedAt?, completedAt?, failedAt?, failureReason?, recordCount?, reportRequest, reportStatus | reportRequest+runNumber |
| T_40_06_08 | ReportInputSnapshot | sourceModule, sourceTypeCode, sourceRevision?, contentHash, capturedAt, sourceId, evidenceFileId?, reportRun | none |
| T_40_06_09 | ReportOutputArtifact | formatCode, exportFileName, contentHash, generatedAt, expiresAt?, fileId, documentVersionId?, reportRun | none |

Correlation identifiers in Operation are opaque bounded Strings (160), not owner entity IDs. This resolves the earlier diagram type inconsistency without changing physical column sequence or scope.

## DM-C5 initial Safety persistence inventory

See the [DM-REV-08 reconciliation](DM-REV-08-CLOSURE.md) for corrected correlation diagrams, column mappings and accepted reference evidence.

Safety adds 35 entity models and 35 typed repositories. HyFloAPI now maps 197 business entities across C1–C5. Alarm owns alarm history, restrictions and closure. Incident owns case, impact, response, investigation and closure. Integrity owns inspection and assessment evidence. Leak Detection owns suspect cases, evidence, localization and attributed dispositions. HSE owns corrective/preventive actions, obligations and permit evidence.

Each table generates a Long primary key in F_00. Business columns follow consecutively in the order listed. A question mark denotes nullability. A colon identifies a same-owner association, with a named restrictive FK to F_00. Unique keys and FKs are numbered from 01 independently. Source event keys use case-sensitive text. Correlation identifiers are opaque String(160). Safety uses scalar references for cross-owner evidence, including approved workflow decisions, Telemetry qualification and Engineering topology revisions. Those references require owner resolution before operational use.

### safety/alarm

| Table | Entity | Ordered fields after F_00 | Unique keys |
|---|---|---|---|
| T_50_01_01 | AlarmClassification | scopeCode, code, nameAr?, nameFr?, nameEn?, description?, rank?, active | scopeCode + code |
| T_50_01_02 | Alarm | alarmNumber, title, description?, sourceKind, sourceEventKey, raisedAt, firstDetectedAt, correlationId, ownerOrganizationUnitId, monitoringAlertCandidateId?, leakCandidateId?, topologyRevisionId?, subjectTypeCode?, subjectId?, typeAlarmClassification:AlarmClassification, severityAlarmClassification:AlarmClassification | alarmNumber; sourceKind + sourceEventKey |
| T_50_01_03 | AlarmLifecycleEvent | sequence, eventKind, occurredAt, reason?, actorId?, resultingStatusAlarmClassification:AlarmClassification, alarm:Alarm | alarm + sequence |
| T_50_01_04 | AlarmRestriction | restrictionKind, reason, startsAt, endsAt, authorizedAt, actorId, workflowInstanceId, alarm:Alarm | alarm + restrictionKind + startsAt |
| T_50_01_05 | AlarmClosure | clearedAt?, closedAt, reason, closedByActorId, workflowInstanceId, alarm:Alarm | alarm |

### safety/incident

| Table | Entity | Ordered fields after F_00 | Unique keys |
|---|---|---|---|
| T_50_02_01 | IncidentClassification | scopeCode, code, nameAr?, nameFr?, nameEn?, description?, rank?, active | scopeCode + code |
| T_50_02_02 | Incident | incidentNumber, title, description?, sourceKind, sourceEventKey?, occurredAt, detectedAt?, reportedAt, locationDescription?, correlationId, reportedByActorId, reportedByEmployeeId?, responsibleOrganizationUnitId, subjectTypeCode?, subjectId?, topologyRevisionId?, alarmId?, trustedTelemetryReadingId?, typeIncidentClassification:IncidentClassification, severityIncidentClassification:IncidentClassification, initialStatusIncidentClassification:IncidentClassification | incidentNumber; sourceKind + sourceEventKey |
| T_50_02_03 | IncidentLink | linkedAt, reason, linkedByActorId, incident:Incident, relatedIncident:Incident, linkTypeIncidentClassification:IncidentClassification | incident + relatedIncident + linkTypeIncidentClassification |
| T_50_02_04 | IncidentImpact | affectedTargetTypeCode?, estimatedLoss?, downtimeMinutes?, description?, assessedAt, affectedTargetId?, topologyRevisionId?, lossUnitId?, evidenceDocumentVersionId?, assessedByActorId, incident:Incident, impactLevelIncidentClassification:IncidentClassification | — |
| T_50_02_05 | IncidentResponseAction | sequence, description, assignedAt, dueAt?, completedAt?, completionSummary?, assignedActorId, assignedByActorId, completedByActorId?, incident:Incident | incident + sequence |
| T_50_02_06 | IncidentInvestigation | revisionNumber, findings, rootCause?, recordedAt, recordedByActorId, documentVersionId?, incident:Incident | incident + revisionNumber |
| T_50_02_07 | IncidentClosure | containedAt?, resolvedAt, closedAt, reason, closedByActorId, workflowInstanceId, incident:Incident, incidentInvestigation?:IncidentInvestigation | incident |

### safety/integrity

| Table | Entity | Ordered fields after F_00 | Unique keys |
|---|---|---|---|
| T_50_03_01 | IntegrityClassification | scopeCode, code, nameAr?, nameFr?, nameEn?, description?, rank?, active | scopeCode + code |
| T_50_03_02 | IntegrityProgram | code, title, description?, effectiveFrom, effectiveTo?, ownerOrganizationUnitId, integrityClassification:IntegrityClassification | code |
| T_50_03_03 | InspectionCampaign | campaignNumber, title, plannedFrom, plannedTo, ownerOrganizationUnitId, integrityProgram:IntegrityProgram | campaignNumber |
| T_50_03_04 | InspectionRun | runNumber, startedAt, completedAt?, methodCode, toolReference?, inspectorActorId?, pipelineSegmentId, topologyRevisionId, reportDocumentVersionId?, inspectionCampaign:InspectionCampaign | inspectionCampaign + runNumber |
| T_50_03_05 | InspectionFinding | sequence, observedAt, chainageM?, description, recordedByActorId, evidenceDocumentVersionId?, inspectionRun:InspectionRun, integrityClassification:IntegrityClassification | inspectionRun + sequence |
| T_50_03_06 | PipelineDefect | defectNumber, detectedAt, description?, inspectionFinding:InspectionFinding, integrityClassification:IntegrityClassification | defectNumber; inspectionFinding |
| T_50_03_07 | DefectMeasurement | sequence, measuredAt, measuredValue, methodCode, measurementUnitId, measurementMetricId, recordedByActorId, evidenceDocumentVersionId?, pipelineDefect:PipelineDefect | pipelineDefect + sequence |
| T_50_03_08 | IntegrityAssessment | assessmentNumber, methodCode, methodRevision, summary, assessedAt, approvedAt?, assessedByActorId, approvedByActorId?, workflowInstanceId?, evidenceDocumentVersionId, pipelineSegmentId, topologyRevisionId, integrityProgram:IntegrityProgram, pipelineDefect?:PipelineDefect, typeIntegrityClassification:IntegrityClassification, outcomeIntegrityClassification:IntegrityClassification | assessmentNumber |
| T_50_03_09 | IntegrityRecommendation | sequence, recommendation, recordedAt, dueAt?, recordedByActorId, maintenanceWorkOrderId?, integrityAssessment:IntegrityAssessment | integrityAssessment + sequence |
| T_50_03_10 | IntegrityCase | caseNumber, title, openedAt, closedAt?, closureReason?, openedByActorId, closedByActorId?, workflowInstanceId?, integrityAssessment:IntegrityAssessment, integrityClassification:IntegrityClassification | caseNumber |

### safety/leakdetection

| Table | Entity | Ordered fields after F_00 | Unique keys |
|---|---|---|---|
| T_50_04_01 | LeakClassification | scopeCode, code, nameAr?, nameFr?, nameEn?, description?, rank?, active | scopeCode + code |
| T_50_04_02 | LeakCandidate | candidateNumber, suspectedAt, firstEvidenceAt, correlationId, summary?, methodRevision, pipelineSegmentId, topologyRevisionId, recordedByActorId, leakClassification:LeakClassification | candidateNumber |
| T_50_04_03 | LeakEvidenceLink | sequence, linkedAt, evidenceRole, sourceKind, sourceId, linkedByActorId, leakCandidate:LeakCandidate | leakCandidate + sequence; leakCandidate + sourceKind + sourceId + evidenceRole |
| T_50_04_04 | LeakLocalizationEstimate | sequence, estimatedAt, lowerChainageM, estimatedChainageM, upperChainageM, confidenceFraction?, notes?, estimatedByActorId, leakCandidate:LeakCandidate | leakCandidate + sequence |
| T_50_04_05 | LeakDetectionCase | caseNumber, openedAt, summary, openedByActorId, responsibleOrganizationUnitId, leakCandidate:LeakCandidate | caseNumber; leakCandidate |
| T_50_04_06 | LeakCaseDecision | sequence, decidedAt, reason, decisionKind, decidedByActorId, workflowInstanceId?, alarmId?, incidentId?, evidenceDocumentVersionId?, leakDetectionCase:LeakDetectionCase, leakClassification:LeakClassification | leakDetectionCase + sequence |

### safety/hse

| Table | Entity | Ordered fields after F_00 | Unique keys |
|---|---|---|---|
| T_50_05_01 | HseClassification | scopeCode, code, nameAr?, nameFr?, nameEn?, description?, rank?, active | scopeCode + code |
| T_50_05_02 | HseCase | caseNumber, title, description?, occurredAt, reportedAt, correlationId, reportedByActorId, responsibleOrganizationUnitId, incidentId?, subjectTypeCode?, subjectId?, topologyRevisionId?, typeHseClassification:HseClassification, severityHseClassification:HseClassification | caseNumber |
| T_50_05_03 | HseCorrectivePreventiveAction | sequence, actionKind, description, assignedAt, dueAt?, completedAt?, verifiedAt?, verificationSummary?, assignedActorId, completedByActorId?, verifiedByActorId?, verificationDocumentVersionId?, hseCase:HseCase | hseCase + sequence |
| T_50_05_04 | HseClosure | closedAt, reason, closedByActorId, workflowInstanceId, closureDocumentVersionId?, hseCase:HseCase | hseCase |
| T_50_05_05 | ComplianceObligation | code, revisionNumber, title, authorityReference, effectiveFrom, effectiveTo?, ownerOrganizationUnitId, sourceDocumentVersionId, hseClassification:HseClassification | code + revisionNumber |
| T_50_05_06 | ComplianceAssessment | assessmentNumber, assessedAt, nextAssessmentDueAt?, summary, assessedByActorId, evidenceDocumentVersionId, complianceObligation:ComplianceObligation, hseClassification:HseClassification, hseCase?:HseCase | assessmentNumber |
| T_50_05_07 | PermitToWork | permitNumber, title, workDescription, targetTypeCode, requestedAt, validFrom, validTo, approvedAt?, targetId, requestedByActorId, approvedByActorId?, workflowInstanceId?, evidenceDocumentVersionId?, typeHseClassification:HseClassification, statusHseClassification:HseClassification, hseCase?:HseCase | permitNumber |

## DM-C6 initial Intelligence persistence inventory

C6 adds 27 entities and 27 typed repositories. HyFloAPI now maps 224 business entities across C1–C6. Analytics owns analytical dataset versions, lineage, runs and derived evidence. Risk owns assessment and method revision records with Workflow decision references. Simulation owns model/scenario revisions, boundary records, manifest references and recorded run, result and validation evidence. Numerical execution remains deferred.

Each table has an identity-generated Long F_00. Business columns follow in the order listed. A question mark denotes a nullable field. A colon identifies a same-owner association with a named restrictive FK. Unique keys are named in order. Source revision keys are case-sensitive. Correlation identifiers are opaque String(160). Cross-owner references are scalars and require resolution by their owning use cases. The local model checks do not establish source qualification, authorized decisions or a working solver.

### intelligence/analytics

| Table | Entity | Ordered fields after F_00 | Unique keys |
|---|---|---|---|
| T_60_01_01 | AnalyticsDataset | code, title, description?, createdAt, ownerOrganizationUnitId, createdByActorId | code |
| T_60_01_02 | AnalyticsDatasetVersion | revisionNumber, schemaHash, dataHash, capturedAt, windowStart, windowEnd, rowCount, qualitySummary, publishedAt?, dataFileId, createdByActorId, publishedByActorId?, analyticsDataset:AnalyticsDataset | analyticsDataset + revisionNumber |
| T_60_01_03 | AnalyticsDatasetSource | sequence, sourceKind, sourceRevisionKey, evidenceHash, observedFrom, observedTo, sourceRecordId, evidenceFileId, analyticsDatasetVersion:AnalyticsDatasetVersion | analyticsDatasetVersion + sequence; analyticsDatasetVersion + sourceKind + sourceRecordId + sourceRevisionKey |
| T_60_01_04 | AnalyticsDefinition | code, title, description?, analysisKind, createdAt, ownerOrganizationUnitId, createdByActorId | code |
| T_60_01_05 | AnalyticsDefinitionVersion | revisionNumber, methodCode, methodVersion, contentHash, createdAt, definitionFileId, createdByActorId, analyticsDefinition:AnalyticsDefinition | analyticsDefinition + revisionNumber |
| T_60_01_06 | AnalyticsRun | runNumber, lifecycleState, requestedAt, startedAt?, endedAt?, failureReason?, correlationId, requestedByActorId, analyticsDefinitionVersion:AnalyticsDefinitionVersion, analyticsDatasetVersion:AnalyticsDatasetVersion | runNumber |
| T_60_01_07 | AnalyticsMetricValue | sequence, observedAt, metricCode?, numericValue, pressureBasis?, volumeBasis?, referenceTemperatureK?, referencePressurePaAbsolute?, measurementUnitId, measurementMetricId?, analyticsRun:AnalyticsRun | analyticsRun + sequence |
| T_60_01_08 | AnalyticsInsight | sequence, insightTypeCode, title, explanation, severityScore?, confidenceScore?, detectedAt, limitations?, evidenceHash, subjectTypeCode?, evidenceFileId, subjectId?, topologyRevisionId?, adoptedPlanRevisionId?, analyticsRun:AnalyticsRun | analyticsRun + sequence |

### intelligence/risk

| Table | Entity | Ordered fields after F_00 | Unique keys |
|---|---|---|---|
| T_60_02_01 | RiskRegister | code, title, description?, createdAt, ownerOrganizationUnitId, createdByActorId | code |
| T_60_02_02 | RiskMatrix | code, title, description?, createdAt, ownerOrganizationUnitId, createdByActorId | code |
| T_60_02_03 | RiskMatrixVersion | revisionNumber, methodCode, methodVersion, definitionHash, effectiveFrom, effectiveTo?, approvedAt?, definitionFileId, createdByActorId, approvedByActorId?, workflowInstanceId?, riskMatrix:RiskMatrix | riskMatrix + revisionNumber |
| T_60_02_04 | RiskMatrixCell | likelihoodRank, consequenceRank, ratingCode, priorityRank, criteria, riskMatrixVersion:RiskMatrixVersion | riskMatrixVersion + likelihoodRank + consequenceRank |
| T_60_02_05 | RiskAssessment | assessmentNumber, revisionNumber, assessmentKind, subjectTypeCode, assessedAt, rationale, subjectId, topologyRevisionId?, assessedByActorId, riskRegister:RiskRegister, riskMatrixCell:RiskMatrixCell, previousRiskAssessment?:RiskAssessment | riskRegister + assessmentNumber + revisionNumber |
| T_60_02_06 | RiskEvidenceLink | sequence, sourceKind, sourceRevisionKey, evidenceHash, linkedAt, sourceRecordId, evidenceFileId, linkedByActorId, riskAssessment:RiskAssessment | riskAssessment + sequence; riskAssessment + sourceKind + sourceRecordId + sourceRevisionKey |
| T_60_02_07 | RiskTreatmentAction | sequence, actionSummary, proposedAt, dueAt?, proposedByActorId, responsibleOrganizationUnitId, maintenanceWorkOrderId?, riskAssessment:RiskAssessment | riskAssessment + sequence |
| T_60_02_08 | RiskDecision | sequence, decisionKind, rationale, decidedAt, decidedByActorId, workflowInstanceId?, riskAssessment:RiskAssessment | riskAssessment + sequence |

### intelligence/simulation

| Table | Entity | Ordered fields after F_00 | Unique keys |
|---|---|---|---|
| T_60_03_01 | SimulationModel | code, title, description?, createdAt, ownerOrganizationUnitId, createdByActorId | code |
| T_60_03_02 | SimulationModelVersion | revisionNumber, specificationHash, declaredAt, topologyRevisionId, specificationFileId, declaredByActorId, simulationModel:SimulationModel | simulationModel + revisionNumber |
| T_60_03_03 | SimulationScenario | code, title, description?, createdAt, ownerOrganizationUnitId, createdByActorId | code |
| T_60_03_04 | SimulationScenarioVersion | revisionNumber, regime, scenarioPurpose, declaredAt, simulationScenario:SimulationScenario, simulationModelVersion:SimulationModelVersion | simulationScenario + revisionNumber |
| T_60_03_05 | SimulationScenarioAssumption | sequence, assumptionCode, statement, justification, recordedAt, recordedByActorId, evidenceFileId?, simulationScenarioVersion:SimulationScenarioVersion | simulationScenarioVersion + sequence; simulationScenarioVersion + assumptionCode |
| T_60_03_06 | SimulationBoundaryCondition | sequence, quantityCode, value, effectiveAt?, pressureBasis?, volumeBasis?, referenceTemperatureK?, referencePressurePaAbsolute?, topologyNodeId, measurementUnitId, simulationScenarioVersion:SimulationScenarioVersion | simulationScenarioVersion + sequence; simulationScenarioVersion + topologyNodeId + quantityCode + effectiveAt |
| T_60_03_07 | SimulationInputSnapshot | snapshotNumber, manifestHash, capturedAt, manifestFileId, capturedByActorId, simulationScenarioVersion:SimulationScenarioVersion | snapshotNumber |
| T_60_03_08 | SimulationInputReference | sequence, sourceKind, sourceRevisionKey, evidenceHash, sourceRecordId, evidenceFileId, simulationInputSnapshot:SimulationInputSnapshot | simulationInputSnapshot + sequence; simulationInputSnapshot + sourceKind + sourceRecordId + sourceRevisionKey |
| T_60_03_09 | SimulationRun | runNumber, lifecycleState, requestedAt, startedAt?, endedAt?, failureReason?, correlationId, engineCode?, engineVersion?, requestedByActorId, simulationInputSnapshot:SimulationInputSnapshot | runNumber |
| T_60_03_10 | SimulationResult | resultHash, mediaType, recordedAt, limitations?, resultFileId, recordedByActorId, simulationRun:SimulationRun | simulationRun |
| T_60_03_11 | SimulationValidationFinding | sequence, validationMethod, methodVersion, outcomeCode, explanation, verifiedAt, evidenceHash, evidenceFileId, verifiedByActorId, simulationResult:SimulationResult | simulationResult + sequence |


## DM-REV-02 — Shared measurement and Engineering discriminator reconciliation

Owner-approved fresh disposable MySQL schema only. C1 Foundation 48, C2 Coordination 23, C3 Engineering 34, C4 Operation 57, C5 Safety 35, C6 Intelligence 27; total 224 business entities unchanged. The historical DM-C3 counts refer to its original delivery. No database rows were migrated; generated Long identities and stable catalog code semantics are retained, not literal old row IDs.

Reference owns quantity domain, unit, metric and operation classification. OperationType T_10_03_11 and MeasurementMetric T_10_03_12 replace the two original Telemetry tables (T_40_01_06 and T_40_01_07). Reference Metric F_09 is a nullable named local association to MeasurementDomain T_10_03_08.F_00 (T_10_03_12_FK_01). Nonphysical metrics have no domain; numeric metrics require a domain-compatible unit at the resolved measurement boundary. No seed rows or REST catalog operations are introduced.

TelemetryPoint F_09 is an immutable required scalar metric ID with T_40_01_08_FK_01 targeting T_10_03_12.F_00. TelemetryReading F_23 is an immutable optional scalar operation type ID with T_40_01_11_FK_01 targeting T_10_03_11.F_00. The existing local reading FKs move to F_24 (binding/FK_02), F_25 (batch/FK_03), F_26 (slot/FK_04), F_27 (quality/FK_05), and F_28 (source/FK_06). TelemetryReferenceConstraints follows the existing guarded scalar-FK pattern, verifying exact source, target, column, named constraint and restrictive actions; missing keys may be created only for empty source tables in disposable dev/update or test/create-drop. Validate mode does not repair DDL; old catalog tables are rejected by the component. Never start dev/update against the prior physical layout; no in-place schema transition is implemented. DM-REV-03 added the selected restrictive ForecastSeries-to-AnalyticsRun FK. The field matrix records the remaining cross-owner dispositions.

Reference exposes framework-independent immutable MeasurementReference descriptors (Metric, Unit, paired resolution) and the read-only MeasurementReferenceService. Actual metric/unit rows are owner-resolved, new selection rejects inactive rows, historical lookup can resolve retired rows, and metric/unit domain IDs and codes must agree. Telemetry stores scalar references rather than importing foreign entities. Five code-based consumers store exactly one metric identity form: canonical Long measurementMetricId or unresolved legacy metricCode. Each has a named CK_01 with exclusive alternatives; CustodyQualitySample has two uniqueness constraints for the distinct alternatives. Legacy constructors preserve unqualified evidence only; future protected admission paths must use owner-resolved descriptors and cannot infer equivalence from a label or unit. No new physical FK is claimed for these other scalar references.

Basis checks are explicit for pressure and volume/volumetric flow; STANDARD requires positive K and absolute Pa reference conditions. Original bar-absolute stored reference conditions are not rewritten; scale conversion at the contract boundary uses exact BigDecimal shifts. Supported BAR/PA pressure conversion preserves basis, not gauge/absolute or actual/standard conversion. CustodyMeasurementSnapshot now stores shared explicit pressure/volume basis for the observed and corrected values when canonically resolved; different unit identities are supported within the same metric/domain. Different-basis corrections require separate qualification. CustodyQualitySample and DefectMeasurement have no basis storage; resolved pressure/volume values requiring basis are rejected rather than represented incompletely. Existing DefectMeasurement metric ID remains required (source F_06 NOT NULL; corrects inaccurate optionality wording in registration). Simulation quantity codes retain their meaning and resolved unit domain must match when a descriptor is supplied. Existing unresolved ID-only constructors for DefectMeasurement and Simulation represent storage/history, not qualified admission. No numerical engine, physical qualification, custody correction method or operational workflow is established.

Engineering's framework-independent EngineeringTargetKind contract publishes the same six accepted technical kinds. Safety and Intelligence consumers use the pure vocabulary in local invariants while retaining their existing optionality and topology revision checks. No new kind, foreign application implementation dependency or resolved subject/revision membership claim. Runtime admission, authorization and source qualification remain separate registered tasks.


### DM-REV-04 evidence and field ownership

- EquipmentModel owns model number, manufacturer and equipment type. Equipment stores a required model reference in F_09 and derives those values when read.
- PipelineSupplier stores whole-pipeline or segment-specific supply. The domain constructor checks that the segment belongs to the selected pipeline. The separate foreign keys enforce reference existence. Supplier identity belongs to Party and is independent of equipment manufacturer identity.
- TrustedTelemetryReading retains the immutable qualified snapshot, including the original value, unit, basis and reference conditions, together with its raw reading, assessment and trust timestamp. The snapshot remains retained while full-period raw-read availability is unconfirmed.
- Reporting owns ReportOutputArtifact.exportFileName, persisted in the existing immutable F_02. Infra owns File.originalName. The artifact retains its content hash and file, document version and run references. Audit and Identity retain their historical evidence.

### DM-REV-05 generic topology, facility and product relationships

Topology represents each network with PipelineSystem, Pipeline, PipelineSegment, TopologyNode and directed TopologyConnection records. An edge's optional segment belongs to a pipeline of the selected system. The same mappings support linear and branched graphs. Facility and Equipment configuration belongs to Assets. Fixture names and product codes label test data. The gas and liquid fixtures exercise persistence and exact reference readback.

| Relationship | Cardinality and owner |
|---|---|
| Physical containment | Assets owns Facility.parentFacility. A facility may have zero or one physical parent and a parent may contain multiple facilities. |
| Network association | Topology owns PipelineSystemFacility. Distinct link rows permit many-to-many association between systems and facilities. Facility IDs in those rows are scalar references. |
| System and pipeline product | Reference owns Product identity. Topology owns the optional scalar product ID on PipelineSystem. Pipeline reads its system product. |
| Facility products | Assets owns FacilityProduct. A facility may have multiple product assignments, each unique for its facility and product ID. The product ID remains a scalar reference to Reference. |

Processing, feed and service links require a concrete use case and a defined cardinality and lifecycle. Effective-dated product assignment, batching, composition and product-property revisions remain deferred. Topology owns typed-node and survey deferrals with Engineering as the survey evidence provider. Assets owns installed-unit characteristics, maintenance plans and spares, with Integrity consulted on condition history. Assets and Engineering own source performance curves, with Simulation as consumer.

### DM-REV-06 operational evidence admission

Internal owner validators require an existing transaction. Consumers check the current principal, company and trusted owner permission before reading protected evidence, then verify ownership and exact references. Workflow's generic target contract receives an already-authorized resource scope from its owner. Workflow verifies the current decision actor and permission and can require independence from the initiator. Passing verification does not reconstruct historical authorization or authorize a future write. A state-changing consumer must apply the owning transaction and its concurrency rules.

Infra verifies the exact retained file row, size and SHA-256 against bytes supplied by the authorized owning caller. Topology decodes that published revision's verified UTF-8 membership as KIND:positive-ID lines. Analytics and Reporting match their persisted topology source rows to the exact revision identity, file and digest. Telemetry resolves the raw reading and assessment behind an immutable trusted snapshot and checks the requested purpose against owner-supplied policy. Custody and Simulation also match source subject and basis to their owning scope.

Planning binds approval to the OperationalPlan ID and the exact decimal PlanRevision number. The revision also names the persisted workflow instance and approval actor. Custody validates retained conversion evidence and the recorded method, units and arithmetic under the selected standard-volume contract. Simulation admits retained manifest records and validated boundary series. Its LF-terminated manifest lines use sequence:kind:recordId:revisionKey:fileId:sha256 in persisted sequence order. Topology keys are decimal revision numbers and telemetry keys are exact decimal raw-reading IDs. The simulation input snapshot remains distinct from a run, result or validation. Storage, execution and numerical qualification remain separate.

### Historical Safety evidence and Risk comparison

Documents verifies an exact version, company, target and retained file content before interpreting its versioned JSON envelope. Resolved segment indicators are attributed to HSE for environmental exposure, Integrity for observed corrosion and Risk for method-derived criticality. Topology retains unresolved source evidence and verifies exact segment membership for all historical segment indicators. Original values, source citations, dates, scales and method references remain attributable to the exact source version.

Incident reads the impact's pinned document version and checks its incident, assessment timestamp and affected-target context. The original loss text and reported uncertainty are available even when the source lacks a usable measurement basis. Numeric comparison requires matching persisted loss and unit, a resolved historical Reference metric/unit pair, and equal measurement bases and applicable reference conditions. The domain model continues to pair qualified loss with its unit.

Risk verifies the selected assessment cells, effective and approved matrix versions, retained definitions and predecessor path. Direct comparability requires the same verified matrix version. Each assessment retains its own method, ranks, rating, subject and predecessor evidence. All three services join the caller's transaction and check current company permission. The selected scope is internal and read-only. Retained bytes come from the caller and are verified against persisted metadata.


### P1-04D map classifications and public geographic points

Assets adds FacilityCategory T_30_02_14 with immutable code F_01 (T_30_02_14_UK_01), localized names F_02–F_04 and active F_05. FacilityType appends station F_06 (default false), markerKind F_07, nullable category F_08 (T_30_02_01_FK_01 to T_30_02_14.F_00) and optimistic version A_01. F_00–F_05 retain their existing meanings. No classification rows are seeded.

Reference allocates T_10_03_14 to GeographicMapPoint. T_10_03_13 remains reserved for LocationHorizontalProvenance. F_01 kind is immutable, F_02 state, F_03 priority and F_04 public-source reference. F_05 is the immutable dedicated Location association (T_10_03_14_UK_01 and T_10_03_14_FK_01 to T_10_03_07.F_00). F_06 is the nullable published CITY locality reservation (T_10_03_14_UK_02 and T_10_03_14_FK_02 to T_10_03_06.F_00). A_01 guards competing updates including Location-only amendments. Withdrawal clears F_06 and retains the point, reference location and history. The Location table and both Audit tables retain their existing layouts.

### P1-06.06 core facility management

Facility retains F_00 through F_14 and all existing keys. A_01 is a non-null BIGINT JPA version, initially zero on a fresh schema. A command locks the scoped row, compares expectedVersion and advances the version once on a change, including a current product or party link change. Duplicate, stale, cyclic and unchanged commands conflict. Location replacement inserts a fresh WGS84 point. Assignment requires an existing same-company source and excludes dedicated curated points. Clearing or replacing a reference preserves the old point. Changes and their audit records commit together.

The 16 company-scoped operations under /v1/facilities use decimal string IDs, versions and cursors, ISO dates and decimal string capacity in m³/h. Lists return at most 100 entries with nextAfterId. Full profile, parent and lifecycle replacements require explicit nullable fields. The separate Identity first-manager operation retains numeric grant IDs. Capability manifest v17 supports 63 definitions. Neither facility.read nor facility.manage is a default grant. A single company appointment atomically grants two distinct exact roles to a named eligible HUMAN and records one marker. Revoking the grants does not reset that marker. Ordinary delegation still requires existing grant authority.

### P1-06.07 network management

PipelineSystem retains F_00 through F_10 and adds non-null BIGINT A_01, initially zero. One system version covers the root and every nested command. The authorized writer locks the system and rejects stale versions or any recorded topology revision, including drafts. Current operational reads retain their existing admission rules. A published revision is never rewritten. Coordinates retain stable sequence, WGS84 degrees and nullable recorded elevation in metres and absolute chainage in kilometres. Segment intervals permit gaps and touching boundaries. No inference from geometry or recalculation of recorded length occurs.

### P1-06.08 equipment management

Assets owns the physical Equipment root. T_30_02_05 retains F_00 through F_10 and adds the non-null BIGINT version A_01, initially zero. Code and model are permanent. Each accepted change advances the root version once, including a child-only write. A stale version or a no-op conflicts. The same transaction records masked audit evidence and, for an actual status change, a STATUS_CHANGED event. Serial, batch and text values stay in the owner records. Management reads use repeatable-read snapshots. The existing direct Facility composition and map rules remain in force.

Installation dates form half-open calendar intervals. A removal permits another placement on that date. A dual placement needs a verified segment endpoint. A retained topology revision freezes the graph while allowing an independent Assets placement against it. A host correction checks dependent placements before commit and never rewrites their history. An authorized removal can close legacy history without reconstructing past endpoints.

Attribute values use half-open UTC intervals at microsecond precision. A successor closes an open predecessor at the new start. Required active definitions must continuously cover commissioning from UTC midnight until removal. Numeric values retain the selected domain-compatible unit and decimal precision. No conversion or interpolation is implied. API IDs, versions and engineering decimals travel as strings. The Identity appointment keeps numeric role IDs.


### R05.01 facility type terminal designation

FacilityType alone receives the owner-approved field-order exception: after its existing nullable facilityCategory association F_08 (T_30_02_01_FK_01 to T_30_02_14.F_00), declare terminal F_09, a non-null Boolean with database default false; A_01 remains last and non-null. All other physical identifiers and existing constraints retain their meanings. Hibernate dev update is additive; existing records and legacy inserts that omit F_09 default false, not an inferred terminal classification. Fresh-schema and disposable pre-change update proof are separate acceptance obligations. No general field-order change, seed business assignment, migration or deployment is authorized.

### P1-04E.02 facility graphical symbols

Assets owns GraphicalSymbol T_30_02_15 with immutable normalized code F_01 (UK_01), localized names F_02–F_04, canonical SVG TEXT F_05, active F_06 and optimistic version A_01. FacilityType appends nullable F_10 (FK_02 to T_30_02_15.F_00); existing F_08 category, F_09 terminal and A_01 retained. The bounded standard-library SVG validator rejects unsafe markup and reconstructs canonical geometry. A symbol can be shared by multiple types; retirement is blocked by any reference, even inactive types. Admin capabilities are separate from the existing map-curator grant; no default assignment. Existing admitted projections carry only nullable symbol ID/version; generic authorized catalog read carries canonical geometry without type counts. Writes use live authority, symbol-before-type locks, version checks and digest audit in the transaction. No seed, migration, production deployment or WEB change. Fresh/disposable MySQL, runtime HTTP/OpenAPI and full CI acceptance pending.


### W15-A Facility-to-Facility connectivity

Assets owns FacilityConnection independently of Facility.parentFacility, Pipeline System membership and TopologyX. The owner-approved first version represents one unordered pair of distinct persisted Facilities, regardless of their Facility Types. Both endpoint views reference the same connection identity. Direction, ports, multiple physical paths and installation configuration belong to W15-D; this relationship does not establish a hydraulic flow path or a simulation-ready graph.

The candidate implementation maps FacilityConnection to T_30_02_16: identity F_00, immutable mandatory Facility references F_01 and F_02, and optimistic version A_01. Named foreign keys, pair uniqueness and a check enforcing F_01 > 0 AND F_01 < F_02 protect the canonical ordering. Neither endpoint is cascade-deleted. Historical allocation verification and fresh-schema MySQL constraint proof remain required before acceptance. The existing development Hibernate schema policy is retained; no migration or production deployment is authorized.

The Facility Management API exposes company-scoped GET and POST /v1/facilities/{facilityId}/connections and POST /v1/facilities/{facilityId}/connections/{connectionId}/unlink. Reads return bounded cursor pages of connection identity, version and admitted peer summary. Both endpoints must be admitted before disclosure; denied peer scope prevents partial list disclosure. Link requires the expected origin Facility version; unlink requires the expected connection version. Writes acquire endpoint locks in ascending identity order and revalidate authority and versions within the transaction. The prepared service increments the origin Facility version on either mutation; unlink retains both Facilities and returns a null connection version. These acknowledgement semantics require integration proof. Audit uses the existing mandatory-transaction management contract with actor, company, reason, correlation and endpoint identities, under facility.connection.link and facility.connection.unlink.

This is a candidate implementation description, not acceptance evidence. Existing JPA domain conventions are retained within the authorized scope. Compilation, hosted test discovery, runtime HTTP/OpenAPI, authorization, concurrency, audit and database constraint acceptance remain pending. No new dependency, simulation capability or operational acceptance is implied. W15-A/WEB remains gated by API acceptance.


### W15-D/API Facility physical configuration

Assets owns the physical configuration of a Facility independently of Facility hierarchy, FacilityConnection, Equipment installation placement and TopologyX. A Facility has at most one configuration root; each accepted replacement records an immutable numbered revision. Membership selects existing effective EquipmentInstallation records belonging to that Facility, not Equipment definitions or implicit placements. Hydraulic connections are directed outlet-to-inlet edges between members with matching compatibility keys. Compatible endpoints may be shared for branching and merging; no separate junction is introduced. Mechanical driver-to-driven couplings are independent of hydraulic connectivity. Self edges, duplicate pairs and foreign members are rejected by the candidate business mechanism.

| Table | Owner record | Physical layout |
|---|---|---|
| T_30_02_17 | EquipmentPort | F_00–F_05; immutable catalog entry, unique Equipment/code |
| T_30_02_18 | FacilityPhysicalConfiguration | F_00–F_02; unique Facility association, current revision number, optimistic A_01 |
| T_30_02_19 | FacilityPhysicalConfigurationRevision | F_00–F_07; immutable sequence, completeness, reason, timestamp, effective date, actor and root |
| T_30_02_20 | FacilityConfigurationMember | F_00–F_03; captured port catalog, revision and installation references |
| T_30_02_21 | FacilityHydraulicConnection | F_00–F_04; source/target members and ports |
| T_30_02_22 | FacilityMechanicalCoupling | F_00–F_02; driver/driven members |

The root, revision and port catalog have owner repositories; member and edge records are revision-owned, without independent repositories or destructive cascade to existing assets or earlier revisions. Each member captures its entire declared port catalog in a bounded deterministic versioned textual representation, including unconnected required ports. Historical REST responses decode that captured catalog rather than consult the current port catalog. Port provisioning is explicit and immutable; later additions do not rewrite history. EMPTY means no members; INCOMPLETE means at least one required port lacks its appropriate directed connection; otherwise the nonempty graph is COMPLETE, including a graph with no required ports. Completeness is descriptive, not hydraulic qualification, calibration or operational availability. The current revision is a saved snapshot, not a dynamic calculation as installation dates pass.

Configuration replacement uses a transaction with Equipment root locks in ascending identity order followed by the Facility lock. Requested installations and catalogs are revalidated under locks; a changed discovery set must abort rather than acquire additional Equipment locks after the Facility. The Facility lock serializes first creation, backed by the unique Facility association. Installation removal retains existing placement, chronology, authorization and version checks and uses the same Equipment-before-Facility order; current revision membership blocks removal even without an edge. Historical membership alone does not block removal. A previously scheduled removal can become effective without rewriting a snapshot. The dependency service uses owner repositories, not a reverse service dependency. Existing host and lifecycle constraints remain in force.

Configuration reads require Facility and Equipment read authority; replacement additionally requires Facility write. Port reads require Equipment read; provisioning requires Equipment read and write. Company and resource scope checks precede protected disclosure, including historical membership and pagination. Writes recheck authority and UTC business date under the registered locking protocol. Existing mandatory-transaction audit services record actor, company, target, reason, correlation and revision transition or port definition; audit failure must roll back the change. HTTP admission is explicit and authenticated, with existing deny-by-default behavior; no new permission or automatic grant.

GET and PUT /v1/facilities/{facilityId}/configuration, GET /v1/facilities/{facilityId}/configuration/revisions and GET /v1/facilities/{facilityId}/configuration/revisions/{revisionId} expose current and historical snapshots. GET and POST /v1/equipment/{equipmentId}/ports expose the immutable catalog. IDs, versions and cursors use decimal strings; history and catalog lists are bounded. An unconfigured read returns virtual EMPTY version zero without persistence; first nonempty replacement requires version zero. Canonically unchanged replacements conflict; explicit clearance of a nonempty configuration records an empty revision. Root optimistic version and revision sequence are distinct. Authoritative acknowledgement follows flush.

This section describes the registered candidate architecture and prepared source, not verified runtime behavior. Six new tables bring the expected global entity inventory to 235. Existing HyFlo JPA and MySQL schema policies remain unchanged; no Flyway, new dependency, production migration, WEB implementation or simulation capability is authorized. Fresh-schema constraints, compilation, runtime HTTP/OpenAPI, nondisclosure, atomic audit and concurrency acceptance remain pending exact-SHA CI. W15-D/WEB remains gated by API acceptance.
