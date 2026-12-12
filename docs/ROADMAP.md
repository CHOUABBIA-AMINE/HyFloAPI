# HyFloAPI active task register

## ORG-DATA-001 — Complete organization and geography business data

Status: IN PROGRESS — owner selected 2026-11-24. Baseline 282a51464af23be6da7b15a8110efebd5479ebf7; HyFloAPI Build [passed](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/45467359751). The previous roadmap blob is empty; this registration does not reconstruct or claim acceptance of other tasks.

Owner scope: Employee.country means nationality; restore birth, address, picture and contact data; create EmployeeType, EmployeeStatus and five remaining proposed support catalogs. No OrganizationUnitKind; OrganizationUnitType remains byte-identical including table T_10_02_01. Reference retains geography and Infra owns File; Employee uses scalar cross-module IDs, not foreign JPA entities. Preserve the single dated assignment and atomic transfer invariant; additional assignment classifications are data, not concurrent assignment support. No seed rows, REST exposure, authorization expansion, production migration, or deployment. Geography adds active and postal code; country code must have ISO alpha-3 shape. Keep user picture distinct from employee picture.

Table order: OrganizationUnitType 01 (unchanged), EmployeeType 02, EmployeeStatus 03, PositionLevel 04, PositionStatus 05, OrganizationUnitStatus 06, AssignmentType 07, AssignmentStatus 08, Employee 09, Position 10, OrganizationUnit 11, EmployeeAssignment 12 (prefix T_10_02_). Owner-approved disposable schema renumbering only; do not run Hibernate update over existing populated tables.

Registration commit: docs(organization): register approved data completeness task

Implementation commit: feat(organization): complete employee and organization data

### Exact implementation allowlist

Create:
- `src/main/java/dz/sh/hyflo/modules/foundation/organization/domain/model/EmployeeType.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/organization/domain/model/EmployeeStatus.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/organization/domain/model/PositionLevel.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/organization/domain/model/PositionStatus.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/organization/domain/model/OrganizationUnitStatus.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/organization/domain/model/AssignmentType.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/organization/domain/model/AssignmentStatus.java`

Update:
- `src/main/java/dz/sh/hyflo/modules/foundation/organization/domain/model/Employee.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/organization/domain/model/Position.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/organization/domain/model/OrganizationUnit.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/organization/domain/model/EmployeeAssignment.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/reference/domain/model/Country.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/reference/domain/model/State.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/reference/domain/model/District.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/reference/domain/model/Locality.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/organization/application/service/EmployeeAssignmentService.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/organization/infrastructure/persistence/repository/EmployeeAssignmentRepository.java`
- `src/test/java/dz/sh/hyflo/HyFloApiIT.java`
- `src/test/java/dz/sh/hyflo/HyFloApiTest.java`
- `docs/ARCHITECTURE.md`

Delete: none.

Acceptance: compile and existing unit tests; synthetic MySQL integration test persists/reloads catalog, profile, nationality IDs, geography and dated assignment data; verify sequential physical columns and named constraints, existing transfer and overlap rejection, finite codes and invalid birth/period/code tests. Exact-SHA HyFloAPI Build must pass before acceptance. Cross-module scalar owner eligibility/FKs and profile read/write authorization require later explicitly selected integration; no runtime proof is claimed by registration.

### ORG-DATA-001 corrective envelope — owner amendment, 2026-11-24

Status: IN PROGRESS. [Build #22 attempt 1](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/45471419353) failed at testCompile on ccc57653e5cd4fe44ad1661e2708ede8c70f3d71. Main compilation succeeded; no integration tests ran. The broad previous test edit changed the unrelated Role constructor at line 206; the Position fixture at line 351 was left on the obsolete signature. Restore Role's original two-argument fixture and pass persisted classification fixtures and descriptions to Position. No test suppression or production Role change.

The owner explicitly supersedes the earlier OrganizationUnitType preservation decision: append descriptionAr/Fr/En and active, exclude kind and OrganizationUnitKind. Preserve T_10_02_01, F_00–F_04, code uniqueness and all other entity tables. New types default active; retirement retains references. Optional descriptions use the existing Position text mapping. Do not seed catalog rows or extend assignment/authorization behavior. Dependencies: existing implemented Organization module and disposable MySQL schema.

Approval/scope amendment commit: docs(organization): record CI failure and approved unit type extension

Corrective implementation commit: fix(organization): repair test fixtures and enrich unit types

Exact corrective allowlist (update only):
- `src/main/java/dz/sh/hyflo/modules/foundation/organization/domain/model/OrganizationUnitType.java`
- `src/test/java/dz/sh/hyflo/HyFloApiIT.java`
- `src/test/java/dz/sh/hyflo/HyFloApiTest.java`
- `docs/ARCHITECTURE.md`

Create/delete: none. Acceptance: exact-SHA HyFloAPI Build must compile tests and pass existing unit and MySQL integration assertions, including corrected Identity fixture, Position persistence, type descriptions/active round-trip, retirement preservation and F_00–F_08 physical columns. Prior scope and evidence remain retained except the explicitly superseded type-field restriction.

### ORG-DATA-001 acceptance — 2026-11-24

Status: COMPLETED — corrective SHA 6a82e3ea1b99fd27060153ac26316ab6d4a116ee, [HyFloAPI Build #23 attempt 1](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/45473527112) success, including 8 MySQL 8.4 integration tests, zero failures/errors/skips, required test and SBOM evidence and verified JAR. Optional security scan skipped. Acceptance is development/software only. Preserve all preceding entries.

## FDN-DATA-001 — Add approved UserType, Language, Location and MeasurementUnit

Status: IN PROGRESS — owner approved the four retained entities and requested implementation on 2026-11-24. Baseline 6a82e3ea1b99fd27060153ac26316ab6d4a116ee, CI #23 passed. Dependencies: accepted ORG-DATA-001; existing Identity and Reference persistence models. Implement the previously proposed dependency-order table allocation on fresh disposable schemas only. The owner excluded Company; preserve Organization and Infra byte-for-byte, AuthorizationScope including companyId, and all existing business behavior. No optional preferredLanguageId on User (not essential and not separately selected), QuantityType, conversions, external identity, seed data, APIs, migrations or deployment.

- UserType: immutable unique code (HUMAN, SERVICE only), trilingual names; User requires explicit same-module userType, no implicit/default persisted type or classification-based authorization.
- Language: unique lowercase two-letter language code shape, trilingual names, nativeName, rightToLeft, active default true/retire. No claim of ISO catalog membership or translation completeness.
- MeasurementUnit: immutable unique uppercase stable code, trilingual names, case-sensitive symbol text (not a unique key), active default true/retire. No unit conversion, quantity classification, reference-condition handling or solver qualification.
- Location: trilingual name (at least one), finite WGS84 latitude/longitude in decimal degrees within physical range, optional finite elevation in metres above mean sea level (survey datum/engineering qualification deferred), optional same-module Locality. No route geometry or extra entity. Optional elevation is not defaulted to zero.
- Localized names follow current 120-character convention with at least one nonblank name; UserType and MeasurementUnit codes max 64; Language code length 2, nativeName max 120; MeasurementUnit symbol max 40, case preserved.
- Identity table order: existing 01–06 unchanged, UserType 07, User 08, Permission 09, LocalCredential 10, LoginSession 11, AuthenticationEvent 12, GroupMembership 13, RolePermission 14, UserRoleGrant 15, GroupRoleGrant 16, RefreshToken 17. User adds F_07 userType (FK_03), preserve F_00–F_06 and A_01.
- Reference table order: Country 01 unchanged, Language 02, MeasurementUnit 03, State 04, District 05, Locality 06, Location 07. Update dependent named constraints, raw SQL tests and inventory. No table ID duplication. AGENTS examples updated only to reflect User's new table number; governance rules unchanged. The prior proposal explicitly presented this renumbering; owner-approved implementation is interpreted to include the published dependency order, not existing-data migration.

Registration commit: docs(foundation): accept organization data and register approved catalogs

Implementation commit: feat(foundation): add approved identity and reference catalogs

Exact implementation allowlist:

Create:
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/domain/model/UserType.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/reference/domain/model/Language.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/reference/domain/model/MeasurementUnit.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/reference/domain/model/Location.java`

Update:
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/domain/model/User.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/domain/model/Permission.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/domain/model/LocalCredential.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/domain/model/LoginSession.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/domain/model/AuthenticationEvent.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/domain/model/GroupMembership.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/domain/model/RolePermission.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/domain/model/UserRoleGrant.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/domain/model/GroupRoleGrant.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/domain/model/RefreshToken.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/reference/domain/model/State.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/reference/domain/model/District.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/reference/domain/model/Locality.java`
- `src/test/java/dz/sh/hyflo/HyFloApiIT.java`
- `src/test/java/dz/sh/hyflo/HyFloApiTest.java`
- `docs/ARCHITECTURE.md`
- `AGENTS.md`

Delete: none.

Acceptance: compile and existing tests pass with explicit UserType fixtures and all old behavior retained; new unit tests reject unsupported user type, missing names, bad language code/symbol/coordinates (including nonfinite elevation); synthetic MySQL integration persists/reloads both account classifications, multilingual language and RTL metadata, measurement symbols and retirement, Location with/without locality and optional elevation, named constraints, sequential columns and updated actor FK targets; verify mandatory UserType FK and optional Location FK. Exact-SHA HyFloAPI Build pass required, no skipped MySQL test accepted. Fresh-schema testing only; do not run Hibernate update against an existing populated or old-mapped database.

### FDN-DATA-001 acceptance — 2026-11-24

Status: COMPLETED — exact implementation SHA 5e333c57a51eebc8354feb8ebaf0fee059011a77, [HyFloAPI Build #24 attempt 1](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/45482369400) success. Surefire: 9 tests; Failsafe: 8 integration tests against real disposable MySQL 8.4; both zero failures, errors or skips. Maven verify, required test/JaCoCo/SBOM evidence and verified JAR upload passed. Optional security scan skipped. Acceptance is development/software only, not production schema migration, complete authentication/authorization, catalog seeding, surveyed engineering coordinates or industrial qualification. Company and AuthorizationScope remain unchanged; companyId ownership semantics are unresolved and require a separate owner decision. No next task is registered or selected. Preserve preceding scope and evidence append-only.

Acceptance documentation commit: docs(foundation): accept approved identity and reference catalogs

## FDN-SCOPE-001 — Represent company boundary by a classified organization unit

Status: IN PROGRESS — owner decision 2026-11-24: Company is a specific case of OrganizationUnit; companyId becomes organizationUnitId and the referenced unit must have the company organization-unit type. Baseline dd84c80bf3d07c068464b1509cef229d6774b2b0, [Build #25](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/45483175416) success. Depends on accepted FDN-DATA-001 and ORG-DATA-001. Supersedes the previously unresolved companyId decision only; no separate Company or OrganizationUnitKind entity, no new tables or columns, no renumbering.

- Keep F_06 required, immutable positive scalar ID in both embedded grant scopes; rename Java field/getter and all factory parameters to organizationUnitId. Existing GLOBAL/REGION/PIPELINE/INFRASTRUCTURE meanings remain company-bounded; F_05 and F_07 unchanged.
- OrganizationUnitType.COMPANY_CODE = "COMPANY" is the stable code, not a translated name or arbitrary root-unit assumption. No new enum or seed data. Organization owns the exact case-sensitive type check of a persisted unit (query returns type code, not entity). Missing and non-company units rejected identically; positive ID required.
- Admit internal OrganizationUnitScopeService.requireCompanyUnit(long) (Organization owner; Identity application consumer; no public HTTP/API; caller must already be authorized to request the grant). Identity AuthorizationScopeService.validateCompanyBoundary(AuthorizationScope) returns the same structurally valid scope after owner validation. Both grant construction paths in the synthetic integration scenario use it. Pure domain scope factories still validate shape only. No claims of universal write interception, database cross-module FK, effective-date/status eligibility, resource ownership or request-time authorization; those require separate selected protected grant/evaluation use cases. The owner check is deliberately type-only as requested.
- Preserve existing table layouts, historical role-grant behavior, audit actors and temporal scope. No cross-module entity/repository imports by Identity, no external identity, migration, seed or deployment.

Registration commit: docs(foundation): register company organization-unit scope decision
Implementation commit: fix(identity): bind authorization scope to company-classified organization units

Create:
- `src/main/java/dz/sh/hyflo/modules/foundation/organization/infrastructure/persistence/repository/OrganizationUnitRepository.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/organization/application/service/OrganizationUnitScopeService.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/application/service/AuthorizationScopeService.java`

Update:
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/domain/model/AuthorizationScope.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/organization/domain/model/OrganizationUnitType.java`
- `src/test/java/dz/sh/hyflo/HyFloApiIT.java`
- `src/test/java/dz/sh/hyflo/HyFloApiTest.java`
- `docs/ARCHITECTURE.md`
- `docs/MODULES.md`

Delete: none.

Acceptance: existing exact-SHA build passes; update all Java scope getters, preserve F_06 and other fields; real MySQL integration creates a persisted COMPANY-typed unit and child with a different type, verifies accepted GLOBAL and specific scopes, rejects missing/non-company references with identical failure, persists/reloads user and group grants using actual company-unit ID, preserves actor and revocation tests. Unit scope tests retain all four shape cases and check renamed accessor; no skipped tests. No production authorization or schema compatibility claim.

### FDN-SCOPE-001 CI #26 correction — 2026-11-24

Status: IN PROGRESS. [Build #26 attempt 1](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/45491336790) at 2b0efe235693e7374eabe8454aa0f0fcdefbd220: production and test compilation passed; Surefire 9/9 passed; MySQL 8.4 Failsafe 8 tests, 0 failures, 1 error, 0 skips. Error at HyFloApiIT.persistsDirectAndGroupRoleGrantsWithIndependentResourceScopes line 241: duplicate ACTIVE code for T_10_02_06_UK_01. The prior committed assignment fixture and the new transactional grant fixture both tried to create the same unique OrganizationUnitStatus row. This is a fixture isolation defect, not permission to relax the catalog constraint.

Corrective scope: reuse the existing ACTIVE catalog row when present, create a synthetic one only when absent, within the existing transactional grant test. Do not depend on test ordering; keep original committed assignment/transfer scenario and all assertions intact. Run expected service rejection checks after successful persistence/readback/revocation assertions, since expected exceptions propagated through participating transaction proxies can mark the test transaction rollback-only. The test is rolled back by Spring; no production transaction semantics are changed. Preserve all model/service/repository code, physical constraints, CI configuration, tests and original task acceptance. No seed, production change or subsequent task.

Correction documentation: docs(foundation): record scope integration test fixture failure
Corrective implementation: test(foundation): reuse organization status fixture in scope integration test

Exact corrective allowlist: update only `src/test/java/dz/sh/hyflo/HyFloApiIT.java`. Create/delete: none.

Acceptance: mandatory exact-SHA CI passes all 9 unit and 8 MySQL integration tests with no errors/failures/skips, retains all existing grant/company validation and assignment tests, and verifies required evidence. No local runtime claim.

### FDN-SCOPE-001 acceptance — 2026-11-25

Status: COMPLETED — corrective SHA ccf1bbf80fd9c81a9084490b6ab868275fa46c88, [HyFloAPI Build #27 attempt 1](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/45491729721) success. Surefire 9 tests, Failsafe 8 tests against MySQL 8.4, zero failures/errors/skips in both. Build and required evidence steps passed; optional security scan skipped. Company classification by OrganizationUnitType code COMPANY and organizationUnitId scope mapping accepted within the registered development scope. No claim of complete authorization, seed data or production readiness. Prior entries retained.

## FDN-REPO-001 — Complete Foundation repository coverage

Status: IN PROGRESS — owner explicitly requests repositories for all created models, at least an empty repository, 2026-11-25. Baseline ccf1bbf80fd9c81a9084490b6ab868275fa46c88, CI #27 success. Dependencies: accepted FDN-SCOPE-001, FDN-DATA-001 and ORG-DATA-001. Source inventory: 37 @Entity classes, all Long identifiers, and one @Embeddable AuthorizationScope. Existing EmployeeRepository, EmployeeAssignmentRepository and OrganizationUnitRepository retain byte-identical methods and mappings. Add 34 empty typed Spring Data Repository<Entity, Long> interfaces in the owning module's infrastructure.persistence.repository package, consistent with existing restricted repository convention. No JpaRepository/CrudRepository inheritance, generic mutation methods, extra queries, services, APIs, cross-module access, model changes, new tables, seed data or deployment. AuthorizationScope is embedded and has no standalone identity/table; no repository for it. This is explicitly selected structural work, not a functional workflow or blanket CRUD authorization. Repository bean discovery/type binding shall be verified in existing real-MySQL application context; no new dependencies or CI changes.

Registration commit: docs(foundation): accept company scope and register repository coverage
Implementation commit: feat(foundation): add missing entity repository interfaces

Create:
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/infrastructure/persistence/repository/ActionRepository.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/infrastructure/persistence/repository/AuthenticationEventRepository.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/infrastructure/persistence/repository/GroupRepository.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/infrastructure/persistence/repository/GroupMembershipRepository.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/infrastructure/persistence/repository/GroupRoleGrantRepository.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/infrastructure/persistence/repository/IdentityProviderRepository.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/infrastructure/persistence/repository/LocalCredentialRepository.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/infrastructure/persistence/repository/LoginSessionRepository.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/infrastructure/persistence/repository/PermissionRepository.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/infrastructure/persistence/repository/RefreshTokenRepository.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/infrastructure/persistence/repository/ResourceTypeRepository.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/infrastructure/persistence/repository/RoleRepository.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/infrastructure/persistence/repository/RolePermissionRepository.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/infrastructure/persistence/repository/UserRepository.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/infrastructure/persistence/repository/UserRoleGrantRepository.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/infrastructure/persistence/repository/UserStatusRepository.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/infrastructure/persistence/repository/UserTypeRepository.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/organization/infrastructure/persistence/repository/AssignmentStatusRepository.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/organization/infrastructure/persistence/repository/AssignmentTypeRepository.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/organization/infrastructure/persistence/repository/EmployeeStatusRepository.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/organization/infrastructure/persistence/repository/EmployeeTypeRepository.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/organization/infrastructure/persistence/repository/OrganizationUnitStatusRepository.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/organization/infrastructure/persistence/repository/OrganizationUnitTypeRepository.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/organization/infrastructure/persistence/repository/PositionRepository.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/organization/infrastructure/persistence/repository/PositionLevelRepository.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/organization/infrastructure/persistence/repository/PositionStatusRepository.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/reference/infrastructure/persistence/repository/CountryRepository.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/reference/infrastructure/persistence/repository/DistrictRepository.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/reference/infrastructure/persistence/repository/LanguageRepository.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/reference/infrastructure/persistence/repository/LocalityRepository.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/reference/infrastructure/persistence/repository/LocationRepository.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/reference/infrastructure/persistence/repository/MeasurementUnitRepository.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/reference/infrastructure/persistence/repository/StateRepository.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/infra/infrastructure/persistence/repository/FileRepository.java`

Update:
- `docs/ARCHITECTURE.md`
- `src/test/java/dz/sh/hyflo/HyFloApiIT.java`

Delete: none.

Acceptance: 37 entity-specific Spring Data repository interfaces, one per Foundation entity, 17 Identity, 12 Organization, 7 Reference, 1 Infra, no repository for embeddable; existing three repositories unchanged; test resolves each managed Foundation entity's repository by Spring Data repository metadata, asserts module-local interface and Long ID binding and verifies the count, excludes SchemaProbe and embeddable; existing unit and real-MySQL integration tests pass with no skips or weakened gates. Exact-SHA HyFloAPI Build must pass before acceptance. No runtime CRUD or production authorization claim.

### FDN-REPO-001 acceptance — 2026-11-25

Status: COMPLETED — exact implementation SHA df4bc14e934f54bee952e9ff3af8610e28112c23, [HyFloAPI Build #28 attempt 1](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/45566373412) success. Surefire 9 tests and Failsafe 9 integration tests against MySQL 8.4, zero failures/errors/skips in both. Spring Data runtime discovered 37 JPA repository interfaces; repository coverage test passed. Required build, test/SBOM evidence and artifact steps passed; optional security scan skipped. Acceptance is structural/development only; no generic CRUD or production authorization claim. Previous entries retained.

## FDN-SVC-001 — Complete Foundation entity application service coverage

Status: IN PROGRESS — owner requests the same structural completion for services, 2026-11-25. Baseline df4bc14e934f54bee952e9ff3af8610e28112c23, CI #28 success. Depends on accepted FDN-REPO-001 and FDN-SCOPE-001. Add one named concrete Spring @Service per existing Foundation entity lacking its own EntityNameService: 36 new classes, each in the owning module's application.service package, with only a private final same-module EntityNameRepository and explicit constructor injection. No methods or transaction annotations until a concrete use case is selected. Keep EmployeeAssignmentService, OrganizationUnitScopeService and AuthorizationScopeService byte-identical. OrganizationUnitService is the entity-specific skeleton, distinct from the existing type-validation contract OrganizationUnitScopeService. AuthorizationScope is an embeddable, not an entity; its existing service remains an internal scope operation. Result: 37 entity-specific services and two existing scope services (39 total), 37 existing repositories, unchanged 37 entities. No generic CRUD/base service, endpoint, new export/contract, additional permission, seed, migration or production behavior. This expressly selected structural task does not establish functional completeness.

Registration commit: docs(foundation): accept repository coverage and register service coverage
Implementation commit: feat(foundation): add missing entity application services

Create:
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/application/service/ActionService.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/application/service/AuthenticationEventService.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/application/service/GroupService.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/application/service/GroupMembershipService.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/application/service/GroupRoleGrantService.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/application/service/IdentityProviderService.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/application/service/LocalCredentialService.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/application/service/LoginSessionService.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/application/service/PermissionService.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/application/service/RefreshTokenService.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/application/service/ResourceTypeService.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/application/service/RoleService.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/application/service/RolePermissionService.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/application/service/UserService.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/application/service/UserRoleGrantService.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/application/service/UserStatusService.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/application/service/UserTypeService.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/organization/application/service/AssignmentStatusService.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/organization/application/service/AssignmentTypeService.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/organization/application/service/EmployeeService.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/organization/application/service/EmployeeStatusService.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/organization/application/service/EmployeeTypeService.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/organization/application/service/OrganizationUnitService.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/organization/application/service/OrganizationUnitStatusService.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/organization/application/service/OrganizationUnitTypeService.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/organization/application/service/PositionService.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/organization/application/service/PositionLevelService.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/organization/application/service/PositionStatusService.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/reference/application/service/CountryService.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/reference/application/service/DistrictService.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/reference/application/service/LanguageService.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/reference/application/service/LocalityService.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/reference/application/service/LocationService.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/reference/application/service/MeasurementUnitService.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/reference/application/service/StateService.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/infra/application/service/FileService.java`

Update:
- `docs/ARCHITECTURE.md`
- `src/test/java/dz/sh/hyflo/HyFloApiIT.java`

Delete: none.

Acceptance: 37 entity-specific service classes registered as unique Spring beans, all 36 skeletons have exactly one constructor taking their corresponding owner repository and no declared business methods, existing EmployeeAssignmentService and both scope services preserved and registered. Test in existing real-MySQL integration context using JPA metamodel and Spring bean lookup, verify 37 entity mappings and repository constructor types; preserve repository discovery and all prior assertions, no new dependencies or CI changes. Exact-SHA build must pass all unit and integration tests without failures, errors or skips; no business functionality or deployment claimed.

### FDN-SVC-001 CI #29 correction — 2026-11-25

Status: IN PROGRESS. [Build #29 attempt 1](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/45566954436) at ae03858c811a41fc88c9b3d8824cc7a7fc3d6c5a: production and test compilation passed, Surefire 9/9 passed, Failsafe 10 tests against MySQL with 1 failure, 0 errors, 0 skips. Repository scanning found 37 interfaces. Failure: HyFloApiIT.registersOneApplicationServiceForEveryFoundationEntity line 158 expected getDeclaredMethods() to be empty, but UserStatusService contains the synthetic private static JaCoCo $jacocoInit method added by the coverage agent. This is an instrumentation-aware reflection assertion defect, not a demonstrated service registration or constructor defect.

Corrective scope: retain the zero-business-method invariant for all 36 new skeletons. Exclude only the synthetic private static method named $jacocoInit from the declared-method assertion; reject every other declared method, including private methods. Preserve unique bean registration, all constructor/repository binding checks, existing tests, production source, JaCoCo instrumentation, Maven configuration and CI gates. Add a service-specific assertion diagnostic. No additional functionality, schema, dependencies or subsequent task.

Correction documentation commit: docs(foundation): record service coverage instrumentation failure
Corrective implementation commit: test(foundation): account for JaCoCo service instrumentation

Exact corrective allowlist: update only `src/test/java/dz/sh/hyflo/HyFloApiIT.java`. Create/delete: none.

Acceptance: exact-SHA HyFloAPI Build passes all 9 unit and 10 integration tests, including repository discovery and service registration with coverage instrumentation enabled; no failures, errors or skips, required test/JaCoCo/SBOM evidence and verified artifact steps pass. No local runtime claim.

### FDN-SVC-001 acceptance — 2026-11-25

Status: COMPLETED — corrective SHA 435f3ea5e48eb4bfabbbe7d1a718f231c27b8d9b, [HyFloAPI Build #30 attempt 1](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/45567475259) success. Surefire 9 tests and Failsafe 10 integration tests against MySQL 8.4, zero failures/errors/skips in both. Runtime repository scan found 37 interfaces; structural service registration test passed with JaCoCo enabled. All mandatory verification, test/JaCoCo/SBOM and application JAR evidence steps passed; optional security scan skipped. Accepted 37 entity-specific services plus two scope services as a structural baseline only. Preserve the previous evidence. When a selected functional task introduces service methods or additional dependencies, explicitly replace the corresponding temporary skeleton assertion with functional and structural evidence; retain the service discovery and ownership checks.

## IDN-01 — Identity initialization and trusted administrator bootstrap (candidate)

Status: BLOCKED — workflow-driven Identity pilot is selected for design by the owner; the next proposed package combines initial reference/catalog initialization and the first trusted administrator. Baseline 435f3ea5e48eb4bfabbbe7d1a718f231c27b8d9b, Build #30 passed. Dependencies: accepted FDN-SVC-001, FDN-REPO-001, FDN-SCOPE-001, Organization company eligibility. No implementation authorization/envelope yet. This is a recorded decision gate, not an executable task. The wider 42-operation / 12-package pilot inventory remains a design proposal until individually registered; no other module selected.

Verified blocker: UserRoleGrant.grantedBy is a required FK to an already persisted User; ordinary grant actors must derive from authenticated context. The empty Identity database has no authenticated granting administrator. The existing OrganizationUnitScopeService validates only the COMPANY type, not current company eligibility. Identity cannot create an Organization unit by itself, and no Organization catalog or company rows have been seeded. A first grant must not use a fabricated authenticated actor, a nullable FK, an ordinary self-grant, a permanent HTTP bootstrap endpoint or a default superuser bypass.

Recommended single owner decision for IDN-01:
- Explicit, opt-in, one-time non-HTTP bootstrap command executed by a trusted deployment operator on a fresh development Identity schema. No automatic startup privilege creation. Credentials supplied externally, hashed using a supported password encoder; no plaintext persistence or logging. Never overwrite existing credentials or re-grant authority on repeated execution.
- Require an already provisioned COMPANY-classified OrganizationUnit, validated through an Organization-owned contract for type, active status and effective dates; missing/ineligible company fails closed. No automatic Company entity or Organization provisioning inside Identity; use synthetic Organization fixtures in tests. Provisioning of an initial company for a clean environment remains an explicit owner prerequisite.
- Use a dedicated persisted UserType SERVICE bootstrap attribution account, permanently DISABLED, no LocalCredential, no LoginSession and no role grants. This is a proposed one-time trusted initialization attribution exception to normal authenticated-actor governance, not a new UserType, a login-capable account, or a claim that a human was authenticated. Capture the trusted operator reference and initialization provenance in the initial grant reason without secrets; attribute the first human admin grant to this technical account. Ordinary later grant paths must still derive an authenticated actor and must not use this exception.
- Initialize LOCAL, HUMAN/SERVICE, PENDING/ACTIVE/SUSPENDED/DISABLED and only explicitly approved action/resource/permission definitions. Proposed initial role IDENTITY_ADMIN is restricted to the supplied company and approved Identity administrative capabilities; no wildcard or engineering permission, no platform-wide GLOBAL, and no implicit privilege from UserType. The initial exact capability manifest must be included in the implementation envelope before code; definitions for later workflows do not authorize HTTP operations until enforced by their selected functional tasks.
- Atomically provision the named HUMAN admin, encoded credential, valid activation, approved role/permission associations and first company-scoped grant. Prove concurrency safety and atomic rollback on failures; concurrent/repeated initialization cannot create another initial admin or restore revoked authority. No login endpoint, JWT, generic CRUD, seed on ordinary startup, new model fields/tables, production migration or deployment as part of this candidate.
- Required acceptance: real disposable MySQL positive initialization/readback, secrets not exposed, technical actor cannot authenticate, exact company and explicit permission scope, missing/invalid company rejection, disabled-by-default invocation, invalid inputs and rollback, duplicate/repeated/concurrent initialization behavior, preservation of constraints and existing tests. Future functional service changes must preserve bean discovery and same-module repository ownership while replacing only superseded empty-skeleton assertions. Exact implementation paths, commit message and approved permission catalog must be registered after the decision and before edits.

No source edits under this decision gate. The next executable package requires explicit approval of the bootstrap attribution exception and a completed registered implementation envelope; no subsequent task may be advanced automatically.

### IDN-01 approved implementation — 2026-11-25

Status: IN PROGRESS — owner explicitly approved the one-time disabled SERVICE attribution account proposal. Baseline 5923bbf58628cf8a7af5293ebb9ec357cd8c08ab; [Build #31](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/45572722929) success. Depends on accepted Foundation baseline and a pre-provisioned eligible Organization company. This entry resolves the preceding decision gate without changing normal authenticated actor rules. No other task selected.

Implementation contract:
- Explicit sole argument `--identity-bootstrap` dispatches from HyFloApi to a non-web Spring context, invokes IdentityBootstrapCommand and closes the context; ordinary startup never invokes initialization. No HTTP or automatic runner. Read only external environment HYFLO_BOOTSTRAP_COMPANY_ID (positive Long), HYFLO_BOOTSTRAP_USERNAME, HYFLO_BOOTSTRAP_EMAIL, HYFLO_BOOTSTRAP_PASSWORD, HYFLO_BOOTSTRAP_OPERATOR (trusted operator reference, bounded safe characters). Reject missing/invalid inputs, reserved bootstrap identity and additional command arguments. Password minimum 15 characters, maximum 72 UTF-8 bytes for bcrypt, no blank secret; shared platform PasswordEncoder bean uses Spring delegating bcrypt encoding. No default or password in arguments/logs/result. Command failure returns nonzero through a sanitized exception. Development schema only, existing DB configuration/profile preserved.
- Organization owner contract requireEligibleCompanyUnit(long, LocalDate) checks exact COMPANY code, active type, ACTIVE unit status and half-open date validity at UTC initialization date. Query the owner entity with fetched type/status and pessimistic read lock; no JPA entity returned to Identity. Keep original classification-only contract unchanged. No Organization seed or creation.
- All initialization in one Identity application transaction via module-owned repositories with only explicit count/save operations; reject any existing independent root (IdentityProvider, UserStatus, UserType, Action, ResourceType, Role, Group), which also excludes dependent Identity rows via existing FKs. Insert the unique LOCAL provider row first, before other identity writes; its unique constraint and transactional insert serialize competing initialization attempts even with different company IDs. Losing attempts fail, no retry/upsert; any failure rolls back the whole initialization. Existing data or repeated invocation fails without mutation; manual out-of-band destructive DB changes not supported.
- Create LOCAL, PENDING/ACTIVE/SUSPENDED/DISABLED, HUMAN/SERVICE. Create reserved username hyflo-bootstrap with reserved non-routable email hyflo-bootstrap@hyflo.invalid, SERVICE, DISABLED, no credential/session/grant. Create supplied HUMAN admin with no employee assumption, encoded credential and valid activation. Initial grant is GLOBAL (supplied company only), with reason containing IDN-01 and externally supplied trusted operator reference (not independent identity proof); grantedBy is the persisted disabled attribution account. No user schema changes or generic actor exception for other workflows.
- Initial explicit capability manifest (resource.action codes, each distinct ResourceType/Action pair) chosen conservatively from the pilot: user.read, user.create, user.activate, user.suspend, user.reactivate, user.disable, credential.initialize, credential.reset, login-session.revoke, role.read, permission.read, user-role-grant.read, user-role-grant.assign, user-role-grant.revoke, identity-catalog.read. Seed only these 15 definitions, their distinct action/resource codes and one IDENTITY_ADMIN role with exactly these associations. Stable technical codes, English display labels and trilingual UserType names. These are reserved definitions for the approved Identity pilot, not implemented HTTP capabilities. No wildcard, global role/group mutations, engineering permissions, security history across companies or platform superuser. Later catalog additions require selected functional tasks and actual scope enforcement. 
- No login/refresh/JWT endpoint, no runtime administrative authorization, no API DTO/controller, no new entity/table/column, no schema migration, no change to existing entity services/structural assertions. Existing temporary Spring Security baseline remains only for existing smoke tests; not an authorization bypass or usable bootstrap administrator login.

Registration commit: docs(identity): approve and register trusted initialization
Implementation commit: feat(identity): implement one-time company administrator bootstrap

Create:
- `src/main/java/dz/sh/hyflo/bootstrap/IdentityBootstrapCommand.java`
- `src/main/java/dz/sh/hyflo/platform/security/PasswordEncodingConfiguration.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/application/service/IdentityBootstrapService.java`
- `src/test/java/dz/sh/hyflo/IdentityBootstrapIT.java`

Update:
- `src/main/java/dz/sh/hyflo/HyFloApi.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/infrastructure/persistence/repository/IdentityProviderRepository.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/infrastructure/persistence/repository/UserStatusRepository.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/infrastructure/persistence/repository/UserTypeRepository.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/infrastructure/persistence/repository/ActionRepository.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/infrastructure/persistence/repository/ResourceTypeRepository.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/infrastructure/persistence/repository/RoleRepository.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/infrastructure/persistence/repository/GroupRepository.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/infrastructure/persistence/repository/UserRepository.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/infrastructure/persistence/repository/LocalCredentialRepository.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/infrastructure/persistence/repository/PermissionRepository.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/infrastructure/persistence/repository/RolePermissionRepository.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/infrastructure/persistence/repository/UserRoleGrantRepository.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/organization/infrastructure/persistence/repository/OrganizationUnitRepository.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/organization/application/service/OrganizationUnitScopeService.java`
- `docs/ARCHITECTURE.md`
- `docs/MODULES.md`

Delete: none.

Acceptance: real isolated MySQL 8.4 integration test invokes the actual command handler in a non-web application context, asserts no automatic initialization and rejects missing opt-in, additional args, invalid input, missing/non-company/inactive/expired/future company, and retired type; forces late DB failure using test-only trigger and proves complete rollback; races two different administrator requests and requires exactly one successful initialization. Verify all exact catalog codes/role associations, admin active HUMAN, one encoded credential, disabled SERVICE attribution account without credential/session/grants, one GLOBAL grant with correct company, persisted actor and provenance. Prove re-invocation after revocation does not change credentials, create a new admin or restore privileges. Retain existing 9 unit/10 integration tests, repository discovery and service skeleton checks; new independent MySQL context, no skipped tests or CI gate changes. Verify exact-SHA build before acceptance. Packaged external command invocation/deployment is not performed in this task; real integration covers its handler and wiring.

### IDN-01 CI #32 correction — 2026-11-25

Status: IN PROGRESS. [Build #32 attempt 1](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/45579718319) at 8ea5a41a9d2c4ffb1582dfb6723944ac667baac9: compilation passed, Surefire 9/9 passed; Failsafe 11 tests, 1 failure, 0 errors, 0 skips. IdentityBootstrapIT passed its full real-MySQL scenario, including synthetic rollback trigger and competing LOCAL insert. HyFloApiIT.openApiRequiresLocalAuthentication line 723 expected 200 but got 401. Security log reports DelegatingPasswordEncoder rejecting the unprefixed password of the existing auto-configured in-memory user after the new global PasswordEncoder bean was registered. This is a regression in temporary HTTP authentication, not a demonstrated bootstrap transaction failure. Shutdown also exceeded the 30-second fork exit timeout while cached contexts attempted schema cleanup after MySQL containers had stopped.

Corrective scope: isolate the persistent Identity encoder behind a typed platform IdentityPasswordEncoder bean that does not implement Spring Security PasswordEncoder; internally delegate to the same PasswordEncoderFactories.createDelegatingPasswordEncoder() for encode/matches. Inject that explicit type in IdentityBootstrapService and its integration test. No global PasswordEncoder bean, no NoOp fallback, no change to temporary account configuration or HTTP security, no weaker bcrypt policy or changed stored format. Assert that no PasswordEncoder bean is globally discoverable in the bootstrap context and retain hash matching and the existing authenticated/unauthenticated HTTP checks. Close both MySQL-backed Spring test contexts after their test classes with DirtiesContext AFTER_CLASS to avoid cached-context cleanup against stopped containers; no timeouts or CI changes. Preserve all original business acceptance scenarios and constraints.

Correction documentation: docs(identity): register bootstrap encoder isolation correction
Corrective implementation: fix(identity): isolate persistent credential encoder from temporary authentication

Exact corrective allowlist — update:
- `src/main/java/dz/sh/hyflo/platform/security/PasswordEncodingConfiguration.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/application/service/IdentityBootstrapService.java`
- `src/test/java/dz/sh/hyflo/IdentityBootstrapIT.java`
- `src/test/java/dz/sh/hyflo/HyFloApiIT.java`
- `docs/ARCHITECTURE.md`

Create/delete: none.

Acceptance: exact-SHA CI passes 9 unit and 11 MySQL integration tests, existing OpenAPI anonymous/wrong password 401 and correct password 200, unchanged bootstrap scope, stored {bcrypt} hash and matching, no global encoder bean, no skipped tests; retain mandatory evidence and artifact gates. Verify actual shutdown evidence, not merely annotations. No subsequent package or runtime login implementation.

### IDN-01 acceptance — 2026-11-25

Status: COMPLETED — corrective SHA b67ac5b2840ad0c4b8bc9c1f37b8c1dc4824ec47, [HyFloAPI Build #33 attempt 1](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/45581326981) success. Surefire 9/9, Failsafe 11/11 against two isolated MySQL 8.4 containers, zero failures/errors/skips. HyFloApiIT and IdentityBootstrapIT passed; existing HTTP authentication assertions retained; synthetic final-insert failure and duplicate LOCAL race exercised, bootstrap hashing and no global PasswordEncoder bean verified. Both Hikari pools logged shutdown completed, graceful servlet shutdown completed, no fork-exit timeout. Mandatory test/JaCoCo/SBOM/artifact gates passed; optional security scan skipped. Accept initialization handler and transactional behavior in development only; no actual packaged-command/deployment execution, company provisioning, login or runtime authorization claim. Preserve all preceding evidence.

## IDN-02 — Local authentication and stateless access-token enforcement

Status: PLANNED — registered next eligible functional package of the owner-selected Identity pilot following IDN-01 acceptance. Baseline b67ac5b2840ad0c4b8bc9c1f37b8c1dc4824ec47; Build #33 passed. Dependencies: IDN-01, FDN-SCOPE-001, FDN-REPO-001, FDN-SVC-001. No implementation in this acceptance/registration commit. Next selects this package after refreshing exact-SHA CI; no subsequent package automatically selected.

Workflow coverage: IDN-W12 local login, IDN-W13 access-token validation, IDN-W40 successful/failed login evidence. Provide minimal own authenticated identity read as prerequisite to later profile operations; IDN-W14/15 refresh rotation/logout and all administrative/scoped authorization operations remain later work. Business owner Identity; User status/provider eligibility, LocalCredential verification, LoginSession validity, initial RefreshToken digest and AuthenticationEvent are existing model responsibilities; no new entities/fields/tables. Platform security owns cryptography, servlet filter chain, bounded technical throttling and safe HTTP security errors. No external provider, HTTP session or generic CRUD.

Contract and invariants:
- POST /hyflo/api/v1/auth/login accepts validated JSON LoginRequest (username and password only; existing username normalization; nonblank bounded input, bcrypt 72 UTF-8 byte maximum). Success 200 TokenResponse with accessToken, tokenType Bearer, accessExpiresAt, opaque refreshToken, sessionExpiresAt; no-store/no-cache. GET /hyflo/api/v1/me returns CurrentIdentityResponse (own user ID, username, session ID; no grants, credential, cross-user or company data). No generic User endpoint; explicit mapper from safe immutable application result records, never entity serialization.
- Resolve LOCAL provider by exact stable code, user by normalized username/provider, current status/provider and own credential. Only ACTIVE eligible HUMAN/SERVICE accounts with valid credential and enabled LOCAL provider; reserved disabled bootstrap actor cannot authenticate. Use existing IdentityPasswordEncoder explicitly, reject unsupported/malformed credential hashes, no plaintext/noop fallback; use a precomputed dummy bcrypt hash for unresolved/ineligible accounts and generic login rejection to reduce enumeration. No credentials, JWTs, refresh values/digests or sensitive request bodies in logs. Malformed HTTP input gets safe 400; valid but rejected credentials get indistinguishable 401; throttling gets generic 429. Server generates correlation ID; no trusting caller actor/source headers.
- Application login transaction: lock matching User row (pessimistic write) and read its credential/provider/status inside the transaction; use same owner lock ordering for future credential/account lifecycle changes. On success persist one LoginSession, one cryptographically random opaque refresh token digest (SHA-256 lowercase hex of 32 random bytes encoded as base64url without padding), LOGIN_SUCCEEDED event; sign access JWT, commit before response. Rejected known/unknown user with existing LOCAL provider records LOGIN_FAILED with optional user ID and returns a rejected application outcome (not an exception that rolls back evidence). Before LOCAL initialization or when audit cannot be persisted, deny without inventing a provider/event; operational readiness failure distinct from success, no sensitive details. Successful login failure injection must rollback all three writes and return no tokens. No rotation/refresh endpoint yet; issued refresh tokens unusable until IDN-04. Session revocation and expiry are enforced now even though the revocation API remains later.
- Signed access JWT HS256 with explicitly selected algorithm, external base64-encoded key of at least 32 random bytes, strict issuer/audience hyflo-api, access token type, subject positive user ID, session ID, jti, iat/exp. Validate signature, algorithm, required claims, issuer/audience, expiry and positive identifiers; token expiration bounded by session expiry. Reject invalid/missing/expired/wrong-session tokens, no client-supplied privilege claims, no role name/permission claim authorization. Defaults proposed for development pilot: access 10 min, absolute session 8 h, configurable positive bounded durations (access max 15 min, session max 24 h, access no longer than session), no hardcoded signing key. Servlet startup fails closed if key/config absent or invalid; non-web bootstrap context must not depend on JWT key or servlet-only components.
- SessionAuthenticationService is the explicit Identity owner contract to platform.security: after signature validation, accept immutable user/session IDs and current server time, return immutable own principal IDs/username only if session is active and belongs to ACTIVE user with enabled LOCAL provider; no JPA model or private repository crosses boundary. Evaluate on every protected request; DB errors fail closed. No claims of permission evaluation, cross-company/resource coverage or stale grant authorization. No cached authorization.
- Replace temporary in-memory HTTP authentication (remove its configuration and disable actual Boot user-details auto-configuration using verified dependency/source) with a servlet-only stateless SecurityFilterChain: no Basic/form/remember-me or cookie auth, no HTTP session or saved request; CSRF disabled only for bearer-only JSON API, CORS not opened globally. Permit POST login and health GET; require live bearer identity for GET /v1/me and existing enabled development OpenAPI/Swagger read surfaces; deny every other route, including engineering/administrative endpoints, until explicitly admitted by IDN-03/later workflows. No authenticated blanket business access. Filter must run once inside chain, not additionally auto-registered as servlet filter. Authentication failures use 401, authenticated disallowed routes 403; safe ProblemDetail with stable code/correlation ID where available, English fallback until localization selected. Keep actuator exposure config; non-health endpoints not admitted.
- Before expensive credential work, apply bounded thread-safe single-process login limiter (global, direct remote IP, normalized username independent limits; no forwarded-header trust). Configurable fixed window default 60s, defaults global 120, IP 20, username 10 attempts; bounded bucket capacity and expired-entry eviction, fail closed if saturated, 429 and Retry-After. Only syntactically valid attempts reach expensive auth; do not expose identity existence. This is development single-instance rate limiting, not distributed attack protection or permanent account lock. No schema change.
- Reuse existing entity services unchanged; implement coherent AuthenticationService workflow and SessionAuthenticationService rather than adding generic repository CRUD. Add only explicit same-owner lookup/save methods to six repositories, preserving IDN-01 count/save methods. Wire servlet-only token/HTTP collaborators without making non-web initialization require signing configuration. Existing 37 entity service skeleton assertions remain valid; new orchestration classes do not replace entity-specific services. Existing password format and bootstrap behavior preserved.
- Update the previous temporary-auth smoke test deliberately: anonymous and wrong/old valid Basic credentials must be 401; replace positive Basic proof with successful persistent login -> authenticated OpenAPI read in the new real-MySQL HTTP integration scenario. Do not make docs public, weaken health/scope checks, or suppress tests. Test-only JWT key is synthetic. No new dependencies, migrations, POM/workflow changes, or deployment.

Implementation commit: feat(identity): implement local login and stateless access authentication

Exact create:
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/application/service/AuthenticationService.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/application/service/SessionAuthenticationService.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/api/controller/AuthenticationController.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/api/request/LoginRequest.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/api/response/TokenResponse.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/api/response/CurrentIdentityResponse.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/api/mapper/AuthenticationMapper.java`
- `src/main/java/dz/sh/hyflo/platform/security/IdentityAuthenticationProperties.java`
- `src/main/java/dz/sh/hyflo/platform/security/JwtTokenService.java`
- `src/main/java/dz/sh/hyflo/platform/security/LoginAttemptLimiter.java`
- `src/main/java/dz/sh/hyflo/platform/security/BearerAuthenticationFilter.java`
- `src/main/java/dz/sh/hyflo/platform/security/IdentitySecurityConfiguration.java`
- `src/main/java/dz/sh/hyflo/platform/exception/AuthenticationProblems.java`
- `src/test/java/dz/sh/hyflo/IdentityAuthenticationIT.java`
- `src/test/java/dz/sh/hyflo/IdentityAuthenticationTest.java`

Exact update:
- `src/main/java/dz/sh/hyflo/HyFloApi.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/infrastructure/persistence/repository/IdentityProviderRepository.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/infrastructure/persistence/repository/UserRepository.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/infrastructure/persistence/repository/LocalCredentialRepository.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/infrastructure/persistence/repository/LoginSessionRepository.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/infrastructure/persistence/repository/RefreshTokenRepository.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/infrastructure/persistence/repository/AuthenticationEventRepository.java`
- `src/main/resources/application.properties`
- `src/test/resources/application-test.properties`
- `src/test/java/dz/sh/hyflo/HyFloApiIT.java`
- `docs/ARCHITECTURE.md`
- `docs/MODULES.md`

Delete: none.

Acceptance:
- Existing 9 unit and 11 integration methods retained (temporary positive Basic expectation replaced with bearer positive proof, not removed without replacement); new IdentityAuthenticationTest exercises JWT validation/config, expiry boundary, bounded limiter and safe response contracts; IdentityAuthenticationIT uses separate MySQL 8.4 disposable context with clean closure, approved bootstrap handler and actual HTTP endpoints.
- Bootstrap admin login with normalized username and real encoded password, exact session/refresh digest/success event readback, JWT claims and lifetime, no plaintext/digest/hash returned except the intended opaque refresh token, no HTTP session cookie, no-store; own identity and enabled OpenAPI read succeed only with a valid live bearer.
- Anonymous, wrong password, unknown username, missing credential, pending/suspended/disabled users, disabled provider, reserved bootstrap account, malformed input, throttle exhaustion, missing/invalid key, expired/tampered/wrong issuer/audience/algorithm/session-owner token, revoked/expired session, inactive account after issuance; generic rejection and failure event persistence where LOCAL exists. Reject Basic even with old correct password, deny unregistered/admin routes even to authenticated admin; do not infer effective grant authorization. Forced DB failure on success path verifies complete rollback and no token response. Verify clean MySQL context shutdown, no skips, exact-SHA mandatory CI and actual runtime OpenAPI, no new claim about deployment, multi-instance throttling, refresh rotation, or downstream authorization.
- IDN-03 remains proposed next (effective permission and company scope); requires separate registration/selection after IDN-02 acceptance.

Registered design choices for owner review: 10-minute access / 8-hour session configurable defaults, symmetric HS256 externally configured secret, opaque initial refresh, bounded single-instance throttling, minimal own identity read, deliberate removal of temporary Basic mechanism. No credentials or secrets seeded by IDN-02. No source edits in this registration.

### IDN-02 acceptance — 2026-11-25

Status: COMPLETED — implementation SHA 6fab6dea44f621b7e57d01a66723a91fec5a2e05, [HyFloAPI Build #35](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/45587335683) success. Surefire 13/13, Failsafe 12/12 across three isolated MySQL 8.4 containers, zero failures/errors/skips. IdentityAuthenticationTest and IdentityAuthenticationIT passed; actual HTTP persistent login, live bearer/session/account checks, old Basic rejection, deny-by-default routing, authenticated runtime OpenAPI, rate-limit and security evidence assertions passed. The synthetic login rollback trigger exercised success/failure event persistence failures. All three Hikari pools logged shutdown completed, both servlet contexts graceful shutdown, no fork-exit timeout. Mandatory test/JaCoCo/SBOM/artifact evidence passed; optional security scan skipped. Accept only the registered development authentication capability; no refresh rotation/logout, permission enforcement, production deployment or distributed rate limiting claim. Preserve prior evidence.

## IDN-03 — Effective permission and company-scoped authorization

Status: PLANNED — registered next eligible package of the selected Identity pilot, baseline 6fab6dea44f621b7e57d01a66723a91fec5a2e05; CI #35 passed. Dependencies: IDN-01, IDN-02, FDN-SCOPE-001 and accepted Foundation model/repository/service baseline. Next selects this package following exact-SHA CI refresh. No implementation or later task selection in this registration.

Workflow coverage: IDN-W36/37 direct effective permission resolution and protected company-level authorization, with a minimal own-scope entitlement consultation (part of IDN-W39) and one actual protected read of the existing initialized Identity catalog. Identity owns grants, roles, permission definitions, account/session eligibility and authorization decisions. Organization owns authoritative company eligibility; platform.security owns authenticated principal and route enforcement. No general authorization-check HTTP oracle, no cross-user search, no grant/role/group changes or seeded permissions.

Scope and semantics:
- Reuse UserRoleGrant, Role, RolePermission, Permission, Action, ResourceType and AuthorizationScope. A GLOBAL grant is company-wide, never application-wide. Match exact requested positive company OrganizationUnit ID; accept only exact GLOBAL with null scopeReferenceId. The request's companyId is the requested boundary, not evidence of access or company membership. The recipient's optional employeeId, username, actor role name, or token claims never confer scope. Only current eligible authenticated user/session with enabled LOCAL provider can receive an authorization decision. Resolve actor from the authenticated CurrentIdentity principal (not an HTTP actor parameter, header or JWT privilege claim) and revalidate using the existing SessionAuthenticationService inside the authorization read transaction. Internal calls accept that trusted principal only, not an arbitrary caller-supplied user ID.
- Use server-selected Instant per decision, UTC company date, half-open validity and revocation rules via existing isActiveAt, enabled roles and actual RolePermission links. Query only the user's grants for the requested company; prefilter candidates by time/role/scope as useful and enforce exact case-sensitive shape and enabled role in Java (MySQL collation cannot define security equality). Resolve exact stable permission code and action/resource pair, validate the code equals resourceType.code + "." + action.code, deduplicate and deterministically sort. An exact permission match is required; no prefix, wildcard, implicit role hierarchy or implicit privilege from grant actor. Never consider grantedBy account eligibility a condition of an otherwise valid grant; approved bootstrap attribution stays disabled.
- IDN-03 implements direct grants only. The earlier pilot package IDN-10 owns group membership/inherited role evaluation; GroupRoleGrant and GroupMembership do not confer runtime authority yet. REGION, PIPELINE, INFRASTRUCTURE grants remain stored but cannot grant access here; even matching scalar IDs or a GLOBAL grant cannot authorize a real engineering resource without an authoritative resource-owner coverage contract. No invented target owner or permissive fallback. User account company ownership and multi-company administrative mutation semantics remain unresolved for IDN-05/08; this task does not infer them or expose account management.
- Introduce Organization-owned isEligibleCompanyUnit(long, LocalDate) read-only boolean contract for Identity authorization. Fetch the unit, type and status through its own repository, check exact COMPANY code, active type, ACTIVE status and half-open validity. No entity crosses module boundary. Preserve the classification-only and initialization-locking contracts. Invoke the new contract only after a matching effective direct permission candidate exists (for a specific protected operation, after the exact required permission matches), so users without authority cannot use Organization lookups to probe protected company existence. Unknown, non-company, inactive, expired, future, retired-type and unauthorized company are indistinguishable at HTTP denial. No company name or other protected metadata returned.
- EffectiveAuthorizationService exposes a trusted internal read decision/require contract for company-level capabilities plus own effective company permission codes. A trusted owner selects the required exact permission; no endpoint accepts arbitrary permission checks or user IDs. Evaluate session, grants, role-permission links and Organization eligibility in one explicit fresh read transaction (repeatable-read consistent snapshot for standalone reads against the current single MySQL database). No persistent/cached entitlements, JWT authorization claims or cross-request permission reuse. For the actual catalog read, authorization and catalog fetch must occur in the same transaction; do not disclose data, counts, existence or query the catalog before the gate. A later protected write must specify its own locking/serialization and revocation race contract and re-evaluate authority in that write transaction; IDN-03 read proof is not authorization atomicity for future mutations. No long-lived decision or historical authorization replay.
- GET /hyflo/api/v1/me/permissions?companyId=<positive-id> returns CompanyPermissionsResponse {companyId, permissionCodes} sorted unique exact definitions only for the requesting principal within an eligible company with at least one effective direct permission. It is an entitlement view, not a promise that every listed operation is implemented or a downstream resource is authorized. Missing/no valid permission or unavailable company returns generic 403 without existence metadata. No caller-supplied actor. GET /hyflo/api/v1/identity/user-statuses?companyId=<positive-id> requires exact identity-catalog.read on that eligible company and returns a deterministic code-sorted list of UserStatusResponse {id, code, displayName}, existing persisted catalog values only. The catalog is shared reference data; company-scoped authority authorizes this specific read, not ownership of the shared catalog or permission to edit it. No new classification seeds or REST CRUD.
- Add explicit AuthorizationController and mapper; use existing safe AuthenticationProblems and response conventions (400 INVALID_REQUEST for missing/nonpositive/malformed companyId, 401 for absent/invalid live authentication, 403 ACCESS_DENIED for missing grant/permission or ineligible company, 503 IDENTITY_UNAVAILABLE for failed persistence/decision). No internal exception or existence disclosure, no-store for protected responses. Admitted GET routes only, preserving all previous login/health/me/docs behavior and deny-all remainder. No business access solely because the route is authenticated; application must gate read before accessing catalog. No blanket /identity/** rule, no roles in SecurityContext or permission claim changes. No generic CRUD.
- Explicit repository additions only: candidate direct grants by user/company and role permission associations for selected role IDs, user status ordered read, Organization eligibility fetch. No generic CrudRepository expansion, model/table changes, new dependencies, migrations, configuration changes or existing scaffold-method test relaxation. Existing authentication, bootstrap and scope contracts remain intact. EffectiveAuthorizationService and IdentityCatalogService are focused workflow orchestration, not replacements for entity-specific skeletons.
- Do not duplicate Audit ownership or extend AuthenticationEvent (login events only). This read stage supplies safe request-local decisions and correlation in errors; no durable AuthorizationDecision or audit persistence is claimed. Audit/evidence for sensitive mutations and security-history access must be registered with their respective packages. No actual production operation, industrial resource authority or deployment.

Implementation commit: feat(identity): enforce effective company-scoped direct permissions

Exact create:
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/application/service/EffectiveAuthorizationService.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/application/service/IdentityCatalogService.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/api/controller/AuthorizationController.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/api/response/CompanyPermissionsResponse.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/api/response/UserStatusResponse.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/api/mapper/AuthorizationMapper.java`
- `src/test/java/dz/sh/hyflo/IdentityAuthorizationTest.java`
- `src/test/java/dz/sh/hyflo/IdentityAuthorizationIT.java`

Exact update:
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/infrastructure/persistence/repository/UserRoleGrantRepository.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/infrastructure/persistence/repository/RolePermissionRepository.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/infrastructure/persistence/repository/UserStatusRepository.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/organization/infrastructure/persistence/repository/OrganizationUnitRepository.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/organization/application/service/OrganizationUnitScopeService.java`
- `src/main/java/dz/sh/hyflo/platform/security/IdentitySecurityConfiguration.java`
- `docs/ARCHITECTURE.md`
- `docs/MODULES.md`

Delete: none.

Acceptance:
- Retain all existing 13 unit and 12 real-MySQL integration tests and mandatory CI evidence. New IdentityAuthorizationTest exercises exact-match/duplicate/temporal/scope resolution and verifies that denied/mismatched requests never call company owner or catalog reads (including repository/owner failures fail closed). New IdentityAuthorizationIT runs a separate isolated MySQL 8.4 servlet context, actual bootstrap + login and actual HTTP calls, closes context cleanly.
- Positive: bootstrap admin with exact company GLOBAL grant returns the initial 15 unique sorted permission definitions and can read persisted four UserStatus rows; direct grants can add distinct exact permissions through synthetic fixtures, duplicates collapse; a valid direct grant in another company permits only that company; no need for employee link. No authentication secrets, grants from other companies, actor internals or unrelated catalog data in DTO.
- Negative: anonymous/invalid or revoked session, suspended/disabled user or provider; no grant, wrong company, non-company, unknown, inactive/expired/future/retired type company even with a synthetic grant; wrong permission, case mismatch/malformed code-pair, disabled role, grant future, validTo/revokedAt equality, expired/revoked grant; group-only membership/grant and non-GLOBAL scope never allow. Verify exact code equality independent of DB collation, current permission link removal and role/grant revocation immediately affect subsequent requests with same JWT. Missing, malformed and nonpositive company selector gets safe 400. Unauthorized/nonexistent/ineligible target results have same 403 code/detail; test denied paths never read catalog/owner when no applicable candidate. No admin CRUD, arbitrary authorization oracle or engineering route opens; authenticated existing OpenAPI read still succeeds and runtime OpenAPI contains only newly admitted business paths plus prior contracts.
- Verify transaction scope, same-company query criteria and owner contract, no stale cache, database failure denies without returning partial catalog/entitlement data. Test data is synthetic and any intentionally inconsistent rows are isolated fixtures; no production data assumptions. No extra mandatory test skips, weakening existing gates, or deployment.

Registered design choices for owner review: direct grants only in IDN-03 (inherited evaluation IDN-10), GLOBAL company-only effective read; own permissions and one actual protected catalog read; 403 indistinguishable denial; UTC date/snapshot semantics; unsupported target scopes deny. IDN-04 remains the proposed next package after IDN-03 acceptance (refresh rotation and session revocation). This registration does not execute IDN-03 or IDN-04.

### IDN-03 acceptance — 2026-11-25

Status: COMPLETED — implementation SHA 456a934a378cbee2e14b5299693f9e509a649051, [HyFloAPI Build #37 attempt 1](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/45591762398) success. Verify job 139127488083: Surefire 17/17, Failsafe 13/13 (HyFloApiIT 10, IdentityAuthenticationIT 1, IdentityBootstrapIT 1, IdentityAuthorizationIT 1), zero failures/errors/skips. Mandatory test/JaCoCo/SBOM checks, verification artifact and JAR upload passed; optional security scan skipped. Accept the registered direct company-level read scope only; no resource coverage, inherited grants or protected writes. Prior entries preserved.

## IDN-04 — Refresh rotation and own-session revocation

Status: IN PROGRESS — selected by owner Next (IDN-004 denotes the existing IDN-04 candidate), 2026-11-25. Base 456a934a378cbee2e14b5299693f9e509a649051; Build #37 passed. Dependencies: accepted IDN-01/02/03. One task, no split; reuse existing LoginSession, RefreshToken, AuthenticationEvent and stateless access JWT. No new tables, columns, schema changes, migration, dependencies, external identity, admin session management, or production deployment.

Registration commit: docs(identity): accept direct authorization and register session lifecycle

Implementation commit: feat(identity): rotate refresh tokens and revoke own sessions

Semantics and scope:
- POST /hyflo/api/v1/auth/refresh with explicit JSON RefreshRequest {refreshToken}, no access token required (client must omit Authorization when access expired; existing filter behavior unchanged). Accept only canonical unpadded base64url encoding of 32 bytes, no raw value in logs/DTO toString, persist SHA-256 hex only. Apply existing bounded global and peer-IP authentication limiter budget (shared with login) before database lookup; do not retain token/digest as a limiter key. Preserve login username bucket semantics and existing safe 429 error code for compatibility. Unknown valid-shaped token is generic 401, invalid shape 400; no owner or session disclosure.
- Rotation within one READ_COMMITTED write transaction: use scalar digest lookup for session ID and scalar session owner ID, then pessimistic User -> LoginSession -> RefreshToken locks in that order, check exact digest, owner/session consistency, live eligible LOCAL account and half-open session interval with server time sampled after locks. Never trust a caller actor/session/company ID. Consume old token, insert successor digest, issue signed access JWT with original session expiry (no sliding extension), append REFRESH_SUCCEEDED evidence and return existing TokenResponse only after transaction commits. Keep old consumed rows for replay detection; existing access JWTs remain valid until expiry or session revocation. No new session on rotation. Concurrent login uses the existing User lock; future account lifecycle tasks must follow the same lock ordering; no claim of global atomicity with unimplemented external account/provider changes.
- Strict replay policy: when a consumed known token is presented for a currently active eligible session, revoke that entire session and append one REFRESH_REPLAY event in the same transaction, then return generic 401 as a normal rejected outcome (not an exception that rolls back revocation). Concurrent duplicate refresh yields at most one success; replay may immediately invalidate the successful response's session. Clients must serialize refresh; no grace window or idempotent token reissue. Inactive/expired/unknown requests create no new records, no replay event duplication. Any write/signing/evidence failure rolls back and returns safe 503; no partial credentials or success response.
- POST /hyflo/api/v1/auth/logout with valid live bearer and no target selector. Require CurrentIdentity from authenticated context, recheck same owner and current eligible session under User -> LoginSession locks, revoke current session and append existing LOGOUT event atomically. Return 204/no-store; subsequent bearer and all session refresh tokens denied. An already revoked/expired session or invalid bearer returns 401; other sessions remain unaffected. No cross-user or all-session revocation.
- Keep AuthenticationEvent existing physical schema and stable login codes; add technical REFRESH_SUCCEEDED and REFRESH_REPLAY event constants requiring attributable user; use server correlation IDs, no token data in evidence. Preserve existing DTOs, JWT claim structure, authorization rules, repository/service skeletons and deny-all remainder. No generic CRUD or new permissions. No CSRF change, cookies or server HTTP session. No assumption of distributed rate limiting or production TLS.
- Update architecture/module documentation with the actual implemented boundary only, no claim of global write authorization.

Exact implementation allowlist:

Create:
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/api/request/RefreshRequest.java`

Update:
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/application/service/AuthenticationService.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/api/controller/AuthenticationController.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/domain/model/AuthenticationEvent.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/infrastructure/persistence/repository/UserRepository.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/infrastructure/persistence/repository/LoginSessionRepository.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/infrastructure/persistence/repository/RefreshTokenRepository.java`
- `src/main/java/dz/sh/hyflo/platform/security/LoginAttemptLimiter.java`
- `src/main/java/dz/sh/hyflo/platform/security/IdentitySecurityConfiguration.java`
- `src/test/java/dz/sh/hyflo/IdentityAuthenticationTest.java`
- `src/test/java/dz/sh/hyflo/IdentityAuthenticationIT.java`
- `docs/ARCHITECTURE.md`
- `docs/MODULES.md`

Delete: none.

Acceptance:
- Retain existing 17 unit and 13 real MySQL integration methods, extend existing IdentityAuthenticationTest and IdentityAuthenticationIT (same disposable MySQL 8.4 context; preserve existing checks). Unit: canonical token shape/redacted DTO, global/IP shared budget, existing username limit preserved, finite event codes. Actual HTTP: initial login -> rotate without bearer -> same user/session, distinct successor/digest, unchanged session expiry, original token consumed timestamp, one success event; access JWT bounded by session expiry, no plaintext/digest leakage beyond intended opaque response, no cookies/cache. Unknown/malformed/missing, invalid bearer, suspended/disabled user/provider, expired/revoked sessions denied; no unintended record changes. Verify runtime OpenAPI includes exactly the two admitted authentication additions and prior routes remain protected.
- Real MySQL concurrent duplicate refresh (two simultaneous HTTP requests): one 200 and one 401, exactly one successor and one replay event, revoked parent; all old/new access and refresh credentials denied afterwards. Concurrent refresh/logout: serialized parent mutation, no active session/successful post-revocation refresh, no duplicate successor or logout event, previously issued access denied after commit. Independent session survives. Explicit rollback trigger on evidence insert: rotation preserves unconsumed old token and no successor, replay failure preserves session and no replay event, logout failure preserves live session, all return 503; retry after trigger removal succeeds or denies according to policy. Exercise own-session logout and no arbitrary user/session target; no new authorization surface.
- Exact-SHA HyFloAPI Build mandatory with no skips/failures, real MySQL and retained test/SBOM/JAR evidence. Source inspection is not runtime proof. Optional security scan separate. No acceptance recorded before CI.
- Next candidate after acceptance: IDN-05 (account-management ownership/authorization to be separately registered; do not execute here).

Owner-review design choices: strict session revocation on replay including duplicate concurrent requests; fixed original session lifetime, existing access JWT validity until expiry/revocation, authenticated current-session logout only, shared login/refresh global and IP budget with existing error code. These are bounded implementation decisions, not previously explicit owner security policy or industrial acceptance.

### IDN-04 acceptance — 2026-11-25

Status: COMPLETED — implementation SHA 10daaff19f624d1c70e40d25cd028a07120292d0, [HyFloAPI Build #38 attempt 1](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/45594032744) success. Verify job 139135280786: Surefire 18/18, Failsafe 13/13 (HyFloApiIT 10, IdentityAuthenticationIT 1, IdentityAuthorizationIT 1, IdentityBootstrapIT 1), zero failures/errors/skips. Mandatory build, test/JaCoCo/SBOM evidence checks and verification/JAR uploads passed. Optional security scan skipped. Accept the registered development session lifecycle scope: initial login, refresh rotation, strict replay revocation, current-session logout, concurrent requests and forced evidence-insert rollback assertions in IdentityAuthenticationIT. No production, distributed throttling, global account administration or cross-company mutation authority claim. Preserve all prior entries.

### IDN-05 admission review — 2026-11-25

Disposition: BLOCKED — candidate for protected user registration and lifecycle administration; not selected for executable source changes. IDN-04 prerequisite accepted above. IDN-03 explicitly leaves account ownership and multi-company administrative mutations unresolved. Current User (T_10_01_08) has optional employeeId and no accountable company identity; its status and credential apply to the entire account, not one company. AuthorizationScope on UserRoleGrant identifies the scope of permission, not ownership of the recipient account. EmployeeAssignment is effective-dated and optional from the account perspective; it cannot establish permanent account administration authority, particularly for SERVICE accounts and users without an employee link. EffectiveAuthorizationService.requireCompanyPermission is an admitted company read gate only, not a write-authorization contract. No currently registered policy establishes who may globally suspend, disable, reactivate or reset a multi-company account.

Proposed owner decision (NOT APPROVED): one explicit accountable company per User, referencing the existing COMPANY-classified OrganizationUnit by scalar ID; separate company administration ownership from multi-company scoped access grants. Company-local administrators can administer only accounts owned by their company and only with exact operation permission; employment association remains optional, and grant revocation in a different company does not disable the global account. Other companies may manage their own scoped grants only under separately selected IDN-08 authority. Alternative: shared global identities administered by a distinct explicitly authorized central identity authority, with company admins restricted to their own grants. Do not infer global authority from GLOBAL scope, IDENTITY_ADMIN role name, an employee assignment, or a target user's existing grants.

Before executable registration, the owner must choose the account ownership policy; then specify the creation/lifecycle authority, safe bootstrap and disposable schema mapping if required, account-wide credential/session consequences, actor evidence, and authorization-at-write locking/revalidation contract. No new entity/column, route, permission, source/test change, or later task is authorized by this acceptance checkpoint. No production-data migration assumed. This checkpoint is documentation only.

Checkpoint commit: docs(identity): accept session lifecycle and record account ownership gate

## IDN-05 — Company-owned user registration and account lifecycle

Status: IN PROGRESS — owner explicitly approved Option A (single owning company per User), 2026-11-25, and requested execution subject to CI/registration. Baseline 24b648ad42578e45eea04bbf53c3195f8a116d9f, [Build #39 attempt 1](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/45610651805) success; verify job 139192958788; 18 unit and 13 real MySQL integration tests passed, no failures/errors/skips, optional scan skipped. Dependencies: accepted IDN-01 through IDN-04, Organization company boundary. Supersedes IDN-05 admission blocker only. One whole task.

Registration commit: docs(identity): register company-owned account lifecycle
Implementation commit: feat(identity): enforce company-owned account administration

- User has required immutable positive owningOrganizationUnitId (scalar existing COMPANY-classified OrganizationUnit; no cross-module entity/FK or Company entity). Add F_05 after employeeId/profilePictureFileId, renumber existing provider/status/type to F_06/F_07/F_08 and provider/username UK_01 accordingly, preserve table/other fields, version and named FK identities. Fresh disposable schema only; no migration or reuse of existing schema. Bootstrap attribution and administrator both receive the validated company. Existing raw model fixtures use explicit positive synthetic IDs; runtime fixtures use persisted company references. Company ownership is not operational authorization; no change to multi-company grants, access claims or login. No ownership transfer or employee linkage operation here.
- Admit only GET /v1/identity/users (bounded keyset page afterId default 0, max 100 rows), GET /v1/identity/users/{userId}, POST /v1/identity/users, and POST /v1/identity/users/{userId}/activate, /suspend, /reactivate, /disable, each with explicit companyId selector. No generic patch/delete, credentials, external provider, grant management or public event/history route. Read via exact user.read; create via user.create; transitions via exact respective user.activate/suspend/reactivate/disable. Creation takes username/email/userTypeCode/reason only, LOCAL provider, PENDING, no credential/employee/profile field or implicit grant. Validate reserved bootstrap identity and supported persisted catalog exact codes. Account list/detail include only owned accounts, never reserved bootstrap actor. Authorized read returns explicit id, username, email, companyId, userTypeCode, userStatusCode. No secret or grants. Creation returns 201 with same DTO; transitions 200. Missing/foreign targets indistinguishable 403; self-administration mutations denied, no last-admin policy claim. Global normalized provider/username and email uniqueness remains DB-enforced; conflicting create is generic 409 without field/other account/company metadata. No prelookup across companies. Invalid input 400, missing live auth 401, forbidden 403, rejected transition 409, DB/evidence failure 503, no-store. No caller-supplied actor, owner in body, event time or target status.
- Exact authorized write in READ_COMMITTED transaction: match SecurityContext principal, pessimistically lock actor User and its LoginSession and enabled LOCAL provider, revalidate live eligibility, lock direct candidate grants/roles and actual role-permission links/permission/action/resource rows (pessimistic read joins), match exact GLOBAL company scope, finite permissions, current grant half-open validity and enabled role, then call Organization-owned locked eligibility contract (existing initialization lock query extended by purpose-specific service method). Only after gate query target by both ID and owningOrganizationUnitId with pessimistic write lock; no target lookup before permission and company eligibility. Recheck authority/time after waiting for target lock and immediately before operation. Keep authority rows locked until commit; future grant/role/company mutations must honor same DB row locking and no bulk bypass. Possible reciprocal actor/target deadlock fails closed with 503 and rollback (no blind retry); no global serializability claim. Reads retain IDN-03 repeatable-read snapshot and company gate. Suspension/disable revoke all target unrevoked sessions while holding target User lock, including all companies, so reactivation cannot resurrect tokens. Preserve User -> LoginSession order used by login/refresh/logout. Activation strictly PENDING, reactivation strictly SUSPENDED; both require existing local credential and enabled provider. Disable from PENDING/ACTIVE/SUSPENDED, terminal; repeated disable rejected. Credential provisioning/reset remains separately selected work; synthetic fixture credential proves transition. No last-admin or central authority bypass.
- Identity owns immutable UserLifecycleEvent business transition evidence (not general Audit or AuthenticationEvent): new next dependency-order table T_10_01_18, F_00 id, F_01 eventCode, F_02 occurredAt, F_03 correlationId, F_04 reason, F_05 previousStatusCode (null only creation), F_06 resultingStatusCode, F_07 owningOrganizationUnitId, F_08 target User FK_01, F_09 performedBy User FK_02. Required actor from authenticated context, target ownership snapshot, no password/token data; finite registered transitions; append in same transaction as change and session revocation. No generic audit subsystem or evidence export. New entity-specific repository/service functional; Foundation count 38, preserve all earlier structural checks except replacing its temporary skeleton-method expectation with concrete service contract. Historical allocation check: existing inventory ends at 17; historical pre-correction tree 6763b5d12655fe02404af2a43d1807bb90d2e8fb has no UserLifecycleEvent. No changes to AuthenticationEvent or bootstrap attribution exception.
- Owner-review implementation choices: immutable ownership, LOCAL-only registration without optional employee link at this stage; exclude bootstrap actor and self-administration; bounded keyset read; existing global uniqueness; mandatory reason, separate lifecycle evidence, all-session revocation on suspension/disable; no automatic activation, no credential endpoints, no owner transfer. Development only.

Exact create:
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/domain/model/UserLifecycleEvent.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/infrastructure/persistence/repository/UserLifecycleEventRepository.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/application/service/UserLifecycleEventService.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/application/service/UserAdministrationService.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/api/request/CreateUserRequest.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/api/request/UserLifecycleRequest.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/api/response/UserAccountResponse.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/api/mapper/UserAccountMapper.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/api/controller/UserAdministrationController.java`
Exact update:
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/domain/model/User.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/application/service/IdentityBootstrapService.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/application/service/EffectiveAuthorizationService.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/infrastructure/persistence/repository/UserRepository.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/infrastructure/persistence/repository/UserRoleGrantRepository.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/infrastructure/persistence/repository/RolePermissionRepository.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/infrastructure/persistence/repository/IdentityProviderRepository.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/infrastructure/persistence/repository/LoginSessionRepository.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/infrastructure/persistence/repository/UserStatusRepository.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/infrastructure/persistence/repository/UserTypeRepository.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/organization/application/service/OrganizationUnitScopeService.java`
- `src/main/java/dz/sh/hyflo/platform/security/IdentitySecurityConfiguration.java`
- `src/test/java/dz/sh/hyflo/HyFloApiTest.java`
- `src/test/java/dz/sh/hyflo/HyFloApiIT.java`
- `src/test/java/dz/sh/hyflo/IdentityAuthenticationIT.java`
- `src/test/java/dz/sh/hyflo/IdentityAuthorizationIT.java`
- `src/test/java/dz/sh/hyflo/IdentityBootstrapIT.java`
- `docs/ARCHITECTURE.md`
- `docs/MODULES.md`
Delete: none.

Acceptance: retain all 18 unit / 13 real MySQL integration methods, extend existing model/schema, bootstrap and authorization scenarios. Prove mandatory owner field and renumbered physical columns/constraints/roundtrip, positive ownership, bootstrap company, new lifecycle table and actor/target FKs, repository/service coverage. Actual HTTP from bootstrapped owner admin: create pending HUMAN/SERVICE, bounded owned read/list, generic denied cross-company even if operator has permission there, denied missing permission/anonymous/malformed, target missing indistinguishable, reserved actor/self mutation rejected, exact separate activate/reactivate permissions, no grant automatically created, failed activation without credential, synthetic credential -> activate -> login -> suspend -> old access/refresh denied -> reactivate -> fresh login -> disable -> old/new credentials denied, no status resurrection. Evidence actor/target/company/reason/correlation and before/after persisted; failure trigger on lifecycle event rolls back status/session changes; concurrent transitions serialize under target lock, at most one success for same transition, permission revocation before write denies. Verify runtime OpenAPI new admitted paths and deny-all remainder, no cross-module entity import. Required exact-SHA Build including real MySQL, no skipped mandatory tests. No production or general audit/credential management acceptance.

### IDN-05 CI repair — Build #40 attempt 1

Status: IN PROGRESS — exact implementation SHA 1a732c572a1b461731f2d4450782f2664e0c5989, [HyFloAPI Build #40](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/45614062296), verify job 139204778805 failed. Compilation and 18/18 Surefire tests passed; Failsafe ran 13 tests, 12 passed, one error, zero assertion failures/skips. IdentityAuthorizationIT.evaluatesCompanyPermissionsAndRevocationsWithTheSameLiveJwt stopped at exerciseAccountAdministration line 288 creating the deliberate rollback-injection trigger on T_10_01_18: MySQL SQLSTATE HY000/error 1419 (binary logging enabled, test user lacks SUPER). The new test omitted the container-local trigger setup already used by IdentityAuthenticationIT and IdentityBootstrapIT. Remaining lifecycle assertions did not execute; no IDN-05 acceptance.

Correction scope: update only `src/test/java/dz/sh/hyflo/IdentityAuthorizationIT.java` (apply the existing disposable MySQL 8.4 container command `--log-bin-trust-function-creators=1`) and append this correction record to `docs/ROADMAP.md`. Create/delete none. Dependency: current IDN-05 implementation and exact failed build above. Preserve all tests, rollback trigger and assertions, non-root test user, production application configuration, source, mappings, dependencies and workflow. No database privilege or server setting outside the isolated test container is changed.

Corrective commit: fix(identity): enable lifecycle rollback trigger in isolated MySQL test

Acceptance: new exact-SHA HyFloAPI Build must pass the original IDN-05 gate in full, 18 unit and 13 real MySQL integration methods, zero failures/errors/skips, including execution of lifecycle rollback and subsequent concurrency, permission, session and evidence assertions. Retain required JaCoCo/SBOM/JAR evidence. Do not accept or advance IDN-06 before verification.

### IDN-05 acceptance — 2026-11-25

Status: COMPLETED — exact corrective SHA 46385c66c7807cb9c68cb3f82ddcefbc201eb081, [HyFloAPI Build #41 attempt 1](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/45614961512) success; verify job 139207861523: Surefire 18/18, Failsafe 13/13 (HyFloApiIT 10, IdentityAuthenticationIT 1, IdentityBootstrapIT 1, IdentityAuthorizationIT 1), zero failures/errors/skips. Mandatory build, test/JaCoCo/SBOM verification and artifact/JAR upload succeeded; optional security scan skipped. Accepted the registered fresh-schema company-owned account lifecycle including actual HTTP permission/ownership checks, rollback, concurrent suspension, session invalidation and evidence. No credential provisioning, general audit, last-admin protection, production deployment or operational acceptance. Previous entries preserved.

## IDN-06 — Company-owned local credential initialization and reset

Status: IN PROGRESS — owner Next, 2026-11-25. Baseline 46385c66c7807cb9c68cb3f82ddcefbc201eb081; accepted IDN-01 through IDN-05 and Build #41. One whole task. Reuse existing LocalCredential (T_10_01_10), UserLifecycleEvent (T_10_01_18), exact seeded credential.initialize/credential.reset permissions, LOCAL provider and approved single company ownership. No schema changes, migration, new entity, reference values or permissions.

Registration commit: docs(identity): accept account administration and register credentials
Implementation commit: feat(identity): initialize and reset company-owned local credentials

- POST /v1/identity/users/{userId}/credential/initialize and /credential/reset, each explicit companyId selector, request {password, reason}, return 204/no-store with no credential, token, hash or account data. No public credential reads or generic update, self-service password change/recovery, external identity, email delivery, automatic activation, password history, forced rotation at first login or administrator session-revocation endpoint. Owner-review development design: authorized administrator supplies initial/replacement password directly; separate secure delivery/forced-change workflow is not implemented or claimed. No secrets in logs/DTO toString or evidence; reason is nonsecret mandatory text, reject direct inclusion of the submitted password. Input uses existing bootstrap password policy: at least 15 Unicode code points, nonblank, maximum 72 UTF-8 bytes (bcrypt); no trim/normalization. Use the existing IdentityPasswordEncoder, persist only supported tagged bcrypt. Retain exact current login supported hash format and share its recognition in LocalCredential; no alternate algorithm or noop fallback. Reset rejects a password equal to current supported hash's original password; malformed legacy hash can be replaced, not authenticated. No historic password reuse check.
- Reuse UserAdministrationService.lockAuthority within READ_COMMITTED mutation (same live actor/session/provider/grant/role/permission/company locks). Check exact operation permission before target query, lock target User by id AND owning company; deny self/reserved bootstrap/foreign/unknown identically, recheck after locks and before evidence. LOCAL enabled, exact status required. Initialize only PENDING with no credential, unique User FK and User lock serialize duplicate requests; existing credential is conflict, no implicit reset. Reset only PENDING/ACTIVE/SUSPENDED with existing credential, never DISABLED, update same LocalCredential row via domain operation, retain ownership and nondecreasing passwordChangedAt. No change to target status or grants. Revoke every unrevoked target session on reset, all companies, using existing User -> LoginSession ordering shared by login/refresh/logout; no old session resurrection. No implicit reset on initialization; no arbitrary actor/target company or timestamps in body.
- Append CREDENTIAL_INITIALIZED / CREDENTIAL_RESET finite technical event codes to existing UserLifecycleEvent using same previous/resulting status (PENDING for init, PENDING/ACTIVE/SUSPENDED for reset). Actor/target/company/reason/correlation/time only; never password/hash in event. Persist credential, revocation and evidence atomically, rollback on any failure; no secrets in response. Generic 400 invalid input, 401 live authentication, 403 forbidden, 409 wrong lifecycle/credential state or same password, 503 unavailable. Preserve IDN-05 reads/transitions and default deny. Separate next candidate IDN-07 administrative session revocation; not authorized here.

Exact create:
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/api/request/LocalCredentialRequest.java`
Exact update:
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/domain/model/LocalCredential.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/domain/model/UserLifecycleEvent.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/application/service/AuthenticationService.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/application/service/UserAdministrationService.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/api/controller/UserAdministrationController.java`
- `src/main/java/dz/sh/hyflo/platform/security/IdentitySecurityConfiguration.java`
- `src/test/java/dz/sh/hyflo/HyFloApiTest.java`
- `src/test/java/dz/sh/hyflo/IdentityAuthorizationIT.java`
- `docs/ARCHITECTURE.md`
- `docs/MODULES.md`
Delete: none.

Acceptance: retain all 18 unit / 13 real MySQL integration methods. Extend existing HyFloApiTest for supported hash recognition, named replacement, invalid hash and backward timestamp rejection. Extend IdentityAuthorizationIT (same isolated MySQL 8.4 and rollback trigger configuration) to exercise actual HTTP initialization replacing synthetic credential provisioning in prior lifecycle, concurrent duplicate initialization one 204/409, denied anonymous/wrong permission/self/bootstrap/missing/foreign even with other-company permission, invalid input (short, oversized UTF-8, reason secret), no activation before credential, no implicit status/grants/token, one supported hash and timestamp, duplicate init conflict, reset without credential conflict, PENDING/SUSPENDED/ACTIVE reset preserves status and updates same row, disabled rejects. Verify failed evidence insertion rolls back credential hash/session changes and no event; successful reset rejects old password and old access/refresh tokens, new password login succeeds only if active, distinct session unaffected, same current password conflict, evidence attribution and exact before/after status codes with no secret, runtime OpenAPI two new paths and deny-all remainder. Preserve original account lifecycle/authorization/rollback/concurrency checks, no weakened tests. Exact-SHA mandatory CI and retained test/JaCoCo/SBOM/JAR evidence before acceptance. Development only; no claim of production-grade onboarding or credential recovery.

### IDN-06 acceptance — 2026-11-25

Status: COMPLETED — exact implementation SHA df7d488e8f94b148b2dd96b123818eec0ec6f579, [HyFloAPI Build #42 attempt 1](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/45617049616) success; verify job 139215029753: Surefire 18/18, Failsafe 13/13 (HyFloApiIT 10, IdentityAuthenticationIT 1, IdentityBootstrapIT 1, IdentityAuthorizationIT 1), zero failures/errors/skips. Required build, test/JaCoCo/SBOM verification and evidence/JAR uploads passed; optional security scan skipped. Accept company-owned credential initialization/reset, separate activation, rollback, old-secret/session invalidation and new-password login in the registered development scenario. No production credential delivery, recovery, forced rotation or operational acceptance. Preserve previous entries.

## IDN-07 — Company-owned administrative session revocation

Status: IN PROGRESS — owner Next, 2026-11-25. Baseline df7d488e8f94b148b2dd96b123818eec0ec6f579; accepted IDN-01 through IDN-06, Build #42 success. One whole task. Reuse LoginSession (T_10_01_11), UserLifecycleEvent (T_10_01_18), existing login-session.revoke permission, approved owner company and IDN-05 locked write authority. No entity, schema, seed, dependency or new permission.

Registration commit: docs(identity): accept credential management and register session administration
Implementation commit: feat(identity): revoke company-owned account sessions administratively

- POST /v1/identity/users/{userId}/sessions/revoke with explicit companyId selector and existing UserLifecycleRequest {reason}; 204/no-store on success, no session count, IDs, tokens or other data returned. Owner-review bounded design: revoke all currently live, unrevoked sessions of a target account at the serialized decision time, including all its operating companies; no per-session selection, session list/read, own-all-session endpoint, grant/credential/status changes or general audit export. Existing own-session logout remains unchanged. No implicit session-read capability from login-session.revoke. A subsequent successful login can create a new session; account suspension or disable is a distinct operation.
- Within READ_COMMITTED transaction reuse UserAdministrationService.lockAuthority and exact login-session.revoke, with authenticated live actor, direct company grant and locked company eligibility. Deny self, reserved bootstrap, foreign/unknown account uniformly; target lookup only after gate and by id AND owning company under pessimistic User lock. Recheck authority and target LOCAL provider after lock. Use existing findUnrevokedForUpdate in stable id order under target User lock; recheck authorization after obtaining session locks and sample server time, truncated to micros; revoke only rows still unrevoked and half-open live at that time, leave expired/future/already revoked sessions unchanged. No restriction on target status beyond valid supported persisted status; emergency revocation may clean up an inconsistent live session on an inactive account without reactivating it. If no eligible session, generic 409, no mutation or evidence. Concurrent duplicate all-session revoke at most one success if no intervening login; subsequent sessions are not retroactively revoked. Revalidate authority before evidence; rollback on persistence/lock failure, fail closed 503. Preserve User -> LoginSession ordering with login/refresh/logout and prior account mutations. Account-level evidence SESSIONS_REVOKED in existing UserLifecycleEvent, unchanged previous/resulting status (PENDING/ACTIVE/SUSPENDED/DISABLED), actor/target/company/reason/correlation/time only; no per-session audit precision claim. Event and all revocations atomic. Mandatory nonblank reason max 255, no caller actor/time. Generic 400/401/403/409/503 using existing safe errors.
- No new read or broad route admission. Next candidate IDN-08 direct role grant administration subject to separate registration and security policy review.

Exact create: none.
Exact update:
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/domain/model/UserLifecycleEvent.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/application/service/UserAdministrationService.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/api/controller/UserAdministrationController.java`
- `src/main/java/dz/sh/hyflo/platform/security/IdentitySecurityConfiguration.java`
- `src/test/java/dz/sh/hyflo/IdentityAuthorizationIT.java`
- `docs/ARCHITECTURE.md`
- `docs/MODULES.md`
Delete: none.

Acceptance: retain 18 unit / 13 real MySQL integration methods. Extend IdentityAuthorizationIT with actual HTTP using existing pending SERVICE fixture from IDN-06; activate, issue two independent target sessions, verify owner-only permission, anonymous, malformed reason/company, exact permission removal, self/reserved/unknown/foreign denial even with matching second-company permission, inactive/no-session conflict, preserve unrelated account session. Use synthetic expired unrevoked session and pre-revoked session to prove unchanged rows, failure trigger on T_10_01_18 rolls back all live-session revocations and evidence, concurrent duplicate revoke yields 204 and 409, old access and refresh tokens denied, all eligible target sessions revoked, same credential/status/grants unchanged, new login works, repeat while no live sessions yields 409, exactly one account-level event with actor/target/company/reason/correlation/status, runtime OpenAPI admitted path and deny-all remainder. Existing IDN-05/06 assertions preserved. Explicitly bound test-only login/refresh budget in this isolated scenario to accommodate the increased number of requests, retaining production settings and independent limiter tests. Mandatory exact-SHA Build including MySQL, zero failures/errors/skips, retained verification/JAR evidence before acceptance. Development only.

### IDN-07 CI repair — Build #43 attempt 1

Status: IN PROGRESS — exact implementation SHA 3d7b4254c9d2800a0050077b5818bc77a86d0923, [HyFloAPI Build #43](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/45618740605), verify job 139220922480 failed. Compilation and 18/18 Surefire passed; Failsafe 12/13 passed, one assertion failure, zero errors/skips. IdentityAuthorizationIT.exerciseAccountAdministration line 415 expected HTTP 401 for the second session's old refresh token after successful credential reset, received 200. Access checks immediately before passed. IDN-07 new scenario was not reached. Root cause in earlier AuthenticationService refresh/logout: decision time truncated to seconds while credential reset and administrative revocation persist microsecond revocation instants. Within the same second a committed revocation is later than the truncated decision time, so LoginSession.isActiveAt incorrectly permits refresh. This is a security defect, not a flaky assertion to retry or weaken.

Correction scope: update only `src/main/java/dz/sh/hyflo/modules/foundation/identity/application/service/AuthenticationService.java` (use UTC clock and microsecond precision after locks for refresh/logout, keep existing login and JWT second precision, preserve half-open interval, token/session lock order, consumption/replay and rollback), `src/test/java/dz/sh/hyflo/IdentityAuthenticationTest.java` (fixed-clock service-level regression: revoked halfway through current second, refresh/logout reject and no writes; live unrevoked subsecond-issued token still rotates), and append this record to `docs/ROADMAP.md`. No creates/deletes. Existing HTTP integration assertions and database/application configuration unchanged. Explicit production constructor retains system UTC clock; fixed clock overload supports deterministic testing only. No time-based wait or retry workaround.

Corrective commit: fix(identity): preserve subsecond session revocation precision

Acceptance: exact-SHA Build passes all original IDN-07 gates plus deterministic regression (19 unit tests and 13 real MySQL integration tests, zero failures/errors/skips). Preserve old refresh denial, all administrative revocation tests and required JaCoCo/SBOM/JAR evidence. No IDN-07 acceptance or IDN-08 advancement before verification.

### IDN-07 acceptance — 2026-11-25

Status: COMPLETED — exact corrective SHA 3afdeccbf2573d08587378290665fb1dc49bfff4, [HyFloAPI Build #44 attempt 1](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/45619972714) success; verify job 139225195191: Surefire 19/19, Failsafe 13/13 (HyFloApiIT 10, IdentityAuthenticationIT 1, IdentityBootstrapIT 1, IdentityAuthorizationIT 1), zero failures/errors/skips. Required build, test/JaCoCo/SBOM evidence and verification/JAR uploads passed; optional security scan skipped. Accept the registered company-owned administrative live-session revocation, rollback/concurrency scenario, existing credential-reset/access/refresh denials and fixed-clock subsecond regression. No individual session discovery or production/operational acceptance. Preserve previous entries.

### IDN-08 admission review — 2026-11-25

Disposition: BLOCKED pending explicit owner delegation policy; candidate direct role grant administration, not selected for executable source changes. IDN-07 prerequisite accepted above. IDN-01 seeded only IDENTITY_ADMIN, with all 15 pilot permission definitions including credential.reset, user-role-grant.assign and user-role-grant.revoke. Current Role is a reusable global permission bundle (no company owner or delegation metadata); UserRoleGrant stores recipient, role, company/resource scope, half-open validity, reason, granting/revoking actor and revokedAt. Existing effective authorization accepts direct active enabled GLOBAL company grants and does not condition recipient entitlement on the ongoing authority of grantedBy (IDN-03; preserve bootstrap attribution and no implicit cascading revocation). The existing locked write gate proves an actor's exact operation permission but does not prove entitlement to delegate a role or its validity period. Approved Option A separates single account-owning company from multi-company grant scope; it does not explicitly authorize replication of the sole seeded administrator role or define delegation of account-control privileges to users controlled by another company. Without a decision, implementing assign could grant durable administrative authority, or an owner of a foreign-company account could indirectly exercise the company's delegated administrator rights by resetting that account's credential. No implicit global role hierarchy or central authority is established. Do not treat permission presence or role name as delegation approval.

Proposed owner decision (NOT APPROVED): bounded company-local administrator delegation for this development pilot. Permit assignment of an existing enabled role only with exact user-role-grant.assign, current direct GLOBAL authority for the same role in the same eligible company, valid exact role-permission links and a requested finite grant interval fully covered by that actor's own active grant. No self-assignment/revocation; no implicit scope widening, group or resource-scoped assignment; no role/permission creation or change. Permit administrative role delegation (including IDENTITY_ADMIN) only to a target whose accountable company is the grant company; deny administrative privilege delegation to foreign-owned accounts, including roles with account/credential/session/grant administration capabilities. Ordinary non-administrative roles may be assigned to a foreign-owned recipient by explicit ID under the same role/interval restriction, with no disclosure of its profile or grants in other companies. An eligible company admin may read/revoke grants only in the selected company with exact user-role-grant.read/revoke; administrative revocation authority over existing grants and protection of the initial bootstrap grant must be explicitly specified at executable registration. Grant changes must preserve actor attribution, target locking and lock-based write authority, duplicate/overlap and time checks; no cascading revoke, no global account mutation. Existing seeded administrator remains the trusted starting authority; this decision does not create additional companies' initial administrators or solve general last-admin recovery. Alternative: reserve administrative role assignment to an explicitly admitted trusted provisioning path; runtime assign only non-administrative roles under the same restrictions, requiring ordinary role provisioning before meaningful runtime assignment on the current seed.

Before executable registration, choose whether company-local administrators may delegate the existing administrative role or whether that role remains restricted to trusted provisioning. Exact endpoint/file scope, administrative capability boundary, grant interval and bootstrap protection, grant overlap/revocation/evidence semantics, catalog visibility and acceptance must be registered after the decision. No new entity, permission, seed, route, code/test change or later task authorized by this checkpoint.

Checkpoint commit: docs(identity): accept session administration and record grant delegation gate

## IDN-08 — Direct company role grant administration

Status: IN PROGRESS — owner explicitly approved Option A with proposed restrictions, 2026-11-25. Baseline e9597c06fdfd4d3e1be71e9decfaa67b28609a93, [Build #45 attempt 1](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/45620926296) success, verify job 139228520689, 19 unit and 13 real MySQL integration tests passed without failures/errors/skips; mandatory artifacts retained, optional scan skipped. IDN-01 through IDN-07 accepted. This registration supersedes only IDN-08 admission blocker. One whole task.

Registration commit: docs(identity): register company-local direct role delegation
Implementation commit: feat(identity): administer bounded company direct role grants

- Reuse T_10_01_15 UserRoleGrant, existing role/permission models and embedded AuthorizationScope. No schema/catalog/permission changes. GET and POST /v1/identity/users/{userId}/role-grants, POST /v1/identity/users/{userId}/role-grants/{grantId}/revoke; explicit companyId. Exact user-role-grant.read/assign/revoke respectively. GET bounded keyset afterId default 0, max 100, selected company GLOBAL rows including history; missing or foreign-with-no-grant returns empty, no account lookup/profile, no total count. POST assignment takes roleId, mandatory finite ISO Instant validTo (microsecond-exact, server-selected validFrom at decision, strictly future, max MySQL year 9999), mandatory nonblank reason max255. No caller actor, scope, validFrom or revoke timestamp. Return 201 explicit grant projection; revoke 204/no-store, no request body required. Projection only grant ID, recipient ID, role ID/code, companyId, scopeType, validity/revocation times, original reason and granting/revoking actor IDs. No other-company profile/permissions. Existing grant records themselves provide immutable assignment and revocation actor/time evidence; original reason not overwritten; no separate revocation reason/correlation stored (schema-free limitation). No generic CRUD, resource-scoped read/write, role/permission catalog mutation, group grants, cascading revoke or implicit account mutation.
- Reuse existing locked write gate, READ_COMMITTED, exact selected company operation authority first; lock target User, no self/unknown/reserved bootstrap, target LOCAL provider enabled, PENDING/ACTIVE/SUSPENDED for assignment, disabled denied. For assignment require actor's own currently active direct GLOBAL grant of exact same enabled role covering entire requested interval (single grant; no union, no extension beyond validTo/revokedAt). Lock actual RolePermission links and reject empty/malformed permission bundles. Same-company administrative delegation permitted. Foreign-owned recipient allowed only if every role permission is in the explicit non-administrative pilot catalog-read allowlist identity-catalog.read, role.read, permission.read; unknown or any other permission (including user.read) conservatively treated as privileged. No invented engineering permission classification or role-name based bypass. Future role permission edits must preserve this invariant and lock protocol; not authorized here. Recheck exact authority and coverage at decision time after target and candidate locks. Reject overlaps against existing same target/role/GLOBAL/company effective intervals (including future grants; revoked historical interval ends at min(validTo,revokedAt)). Use target User lock to serialize inserts/revocations; no unique constraint replacing historical intervals. No self-grants. Revoke only exact selected company GLOBAL grant and selected target under locks; no self, reserved attribution account, or grant originally issued by hyflo-bootstrap (initial authority protected); may cancel future or currently live grants, already revoked/expired conflict, no dependency cascade; no requirement to hold revoked role, exact revoke permission suffices. Recheck before change, preserve existing grant reason and grant actor; use micros, no account status/session/credential changes; existing same JWT immediately sees committed effective grant change. Missing/wrong-company/wrong-role authority denied 403, invalid 400, conflict 409, unavailable 503. No full last-administrator or trusted recovery guarantee. 
- Owner-review bounded choices: immediate start only, finite requested expiry, conservative foreign permission classification, GLOBAL-only administration, protected bootstrap-issued grant, existing grant evidence rather than new schema. No new roles seeded, synthetic ordinary catalog role in tests only. Next candidate IDN-09 role/permission catalog consultation; not selected here.

Exact create:
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/api/request/AssignUserRoleGrantRequest.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/api/response/UserRoleGrantResponse.java`
Exact update:
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/domain/model/UserRoleGrant.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/infrastructure/persistence/repository/UserRoleGrantRepository.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/application/service/UserAdministrationService.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/api/controller/UserAdministrationController.java`
- `src/main/java/dz/sh/hyflo/platform/security/IdentitySecurityConfiguration.java`
- `src/test/java/dz/sh/hyflo/IdentityAuthorizationIT.java`
- `docs/ARCHITECTURE.md`
- `docs/MODULES.md`
Delete: none.

Acceptance: retain 19 unit and 13 real MySQL integration methods. Extend IdentityAuthorizationIT with actual HTTP list/assign/revoke, bounded cursor, missing/foreign/no grants empty with no profile, exact permissions, self/reserved/bootstrap protection, cross-company admin denial, allowed foreign catalog role with covering finite grant, reject unknown/nonheld/expired/overlong role authority, overlapping concurrent assignment one success/one conflict, existing actor attribution/interval/reason/role/scope persistence, selected company only, successful delegation to active same-company synthetic SERVICE account with same JWT effective permission gain and immediate loss upon revoke, no status/credential/session change, no cascading grant revocation, rollback from test-only insert/update trigger on T_10_01_15, wrong-company revoke denied, expired/revoked conflict, runtime OpenAPI and default deny. Existing tests preserved. Mandatory exact-SHA Build (Java 25/MySQL, retained test/JaCoCo/SBOM/JAR), no failures/errors/skips. Development only.


## Identity pilot — recovered master package and elementary workflow inventory (2026-11-25)

Owner-requested documentation consolidation. Source: supplied conversation **HyFloAPI — Identity Module: Workflow-Driven Development Pilot**, Parts II (sections 6–12) and V (section 19), originally based on [435f3ea5e48eb4bfabbbe7d1a718f231c27b8d9b](https://github.com/CHOUABBIA-AMINE/HyFloAPI/commit/435f3ea5e48eb4bfabbbe7d1a718f231c27b8d9b) and Build #30. The conversation contains exactly 12 proposed delivery packages and 42 elementary workflows, not 42 independently authorized implementation commits. Preserve original names, workflow IDs and priorities. The workflow-to-package allocation below is a documentation mapping inferred from the source deliverables (the conversation did not explicitly allocate each workflow); one primary design package per workflow, with cross-cutting dependencies noted. Original design package IDs and dependencies are historical labels, not replacement live task IDs or executable dependencies. No task selection, scope expansion, acceptance transition or renumbering is authorized by this inventory.

Reconciliation snapshot: main `42b86a90718904e8e9d85f4abe12beaceebacd9f`, [Build #46](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/45624258694) completed/success. IDN-01–07 have existing COMPLETED records; IDN-08 is registered IN PROGRESS, implemented and CI-passed at this snapshot, pending formal acceptance. IDN-09 is only a role/permission catalog consultation candidate. The earlier design's IDN-07 (role/permission administration) and IDN-09 (groups) conflict with live numbering; retain both original design labels and the live register unchanged. Original IDN-08's dependency on original IDN-07 is historical, not an assertion that role administration was completed. Future executable IDs and dependencies must be registered separately against the actual sequence. All prior roadmap entries are preserved.

Documentation scope: update only `docs/ROADMAP.md`; create/delete none. Commit: `docs(identity): record pilot package and workflow inventory`. Acceptance: 12 distinct original packages, 42 distinct IDN-W01–42 rows with source names/priorities, each assigned once to a primary original package; explicit live ID reconciliation, append-only evidence and exact-SHA applicable CI startup. No runtime behavior change.

### Original 12 delivery packages and reconciliation

| Original design package | Original functional deliverable | Original main dependencies | Primary workflows | Count | Live register reconciliation (snapshot) |
| --- | --- | --- | --- | ---: | --- |
| IDN-01 | Identity initialization and trusted administrator bootstrap | Organization company contract | IDN-W01, IDN-W02 | 2 | IDN-01 accepted; initial seeds also support W20–W22/W24. |
| IDN-02 | Local authentication and access-token enforcement | IDN-01 | IDN-W12, IDN-W13, IDN-W40 | 3 | IDN-02 accepted. |
| IDN-03 | Effective permission and company-scoped authorization | IDN-01, IDN-02 | IDN-W36, IDN-W37, IDN-W39 | 3 | IDN-03 accepted for direct company scope; inherited and resource coverage remain open. |
| IDN-04 | Refresh-token rotation and session revocation | IDN-02 | IDN-W14, IDN-W15, IDN-W16, IDN-W17 | 4 | IDN-04 accepted; IDN-07 accepted account-wide administrative revocation. Own-session listing and individual selection open. |
| IDN-05 | Protected user registration, activation and lifecycle | IDN-03, IDN-04 | IDN-W03, IDN-W05, IDN-W08, IDN-W09, IDN-W10, IDN-W11 | 6 | IDN-05 accepted for company-owned account lifecycle; employee linkage open. |
| IDN-06 | Password change and administrative reset | IDN-04, IDN-05 | IDN-W04, IDN-W18, IDN-W19 | 3 | IDN-06 accepted administrative initialization/reset; own-password change open. |
| IDN-07 | Role and permission administration | IDN-03 | IDN-W20, IDN-W21, IDN-W22, IDN-W23, IDN-W24, IDN-W25, IDN-W26 | 7 | Original IDN-07 is not the registered IDN-07. Initial seeds in IDN-01; live IDN-09 catalog consultation candidate; remaining mutations unregistered. |
| IDN-08 | Direct scoped role grant management | IDN-03, IDN-07 | IDN-W32, IDN-W34, IDN-W38 | 3 | Live IDN-08 implemented, Build #46 passed; formal acceptance pending. GLOBAL only. |
| IDN-09 | Group and membership administration | IDN-08 | IDN-W27, IDN-W28, IDN-W29, IDN-W30, IDN-W31 | 5 | Original IDN-09 is not the live IDN-09 candidate; group work unregistered. |
| IDN-10 | Group grants and inherited authorization | IDN-09 | IDN-W33, IDN-W35 | 2 | Unregistered; group ownership/authorization prerequisites remain. |
| IDN-11 | Profile, account search and security history | Applicable preceding packages | IDN-W06, IDN-W07, IDN-W42 | 3 | Partial via IDN-02 own identity and IDN-05 account list/detail; remaining scope unregistered. |
| IDN-12 | Integrated Identity acceptance and security hardening | IDN-01–11 | IDN-W41 | 1 | Unregistered; cross-cutting evidence required in every delivery, not deferred to final gate. |
| **Total** | **12 packages** | | | **42** | |

### All 42 elementary workflows

P0 = essential security functionality; P1 = subsequent administration/usability. Coverage labels are documentation observations of the bounded registered scopes, not new task statuses. Accepted means only the indicated registered development scope, Partial means the original workflow is broader than accepted coverage, Open means no applicable completed executable workflow was established, and CI-passed/acceptance pending does not mean COMPLETED. No production or operational acceptance is implied.

| Workflow ID | Original elementary workflow | Priority | Primary original design package | Live task / reference | Coverage at snapshot |
| --- | --- | --- | --- | --- | --- |
| IDN-W01 | Initialize identity reference catalogs | P0 | IDN-01 | IDN-01 | Accepted — approved initial catalogs |
| IDN-W02 | Initialize the first authorized administrator | P0 | IDN-01 | IDN-01 | Accepted — trusted bootstrap handler; packaged execution not established |
| IDN-W03 | Register a user account | P0 | IDN-05 | IDN-05 | Accepted — company-owned LOCAL/PENDING |
| IDN-W04 | Initialize local credentials | P0 | IDN-06 | IDN-06 | Accepted — one-time initialization |
| IDN-W05 | Activate a pending account | P0 | IDN-05 | IDN-05 | Accepted — explicit transition |
| IDN-W06 | Consult and search user accounts | P1 | IDN-11 | IDN-05 | Partial — bounded owner list/detail; richer search not established |
| IDN-W07 | Manage own account profile | P1 | IDN-11 | IDN-02 (read baseline) | Partial — own identity read only; profile management not registered |
| IDN-W08 | Suspend an account | P0 | IDN-05 | IDN-05 | Accepted — owner-scoped |
| IDN-W09 | Reactivate a suspended account | P1 | IDN-05 | IDN-05 | Accepted — owner-scoped |
| IDN-W10 | Permanently disable an account | P0 | IDN-05 | IDN-05 | Accepted — owner-scoped |
| IDN-W11 | Associate an account with an employee | P1 | IDN-05 | Unregistered | Open — Organization owner validation needed |
| IDN-W12 | Authenticate a local user | P0 | IDN-02 | IDN-02 | Accepted — LOCAL |
| IDN-W13 | Validate an access token | P0 | IDN-02 | IDN-02 | Accepted — live session/account check |
| IDN-W14 | Renew access through refresh-token rotation | P0 | IDN-04 | IDN-04 | Accepted — replay protection |
| IDN-W15 | Log out and revoke a session | P0 | IDN-04 | IDN-04 | Accepted — current session |
| IDN-W16 | Consult own active sessions | P1 | IDN-04 | Unregistered | Open — own-session listing not admitted |
| IDN-W17 | Revoke another active session | P1 | IDN-04 | IDN-07 | Partial — accepted administrative account-wide revocation; no individual session selection |
| IDN-W18 | Change own password | P0 | IDN-06 | Unregistered | Open — IDN-06 excludes self |
| IDN-W19 | Administratively reset a password | P1 | IDN-06 | IDN-06 | Accepted — company-owned reset |
| IDN-W20 | Manage supported action definitions | P0 | IDN-07 | IDN-01 (initialization) | Partial — approved initial seeds only; ongoing registration not admitted |
| IDN-W21 | Manage resource type definitions | P0 | IDN-07 | IDN-01 (initialization) | Partial — approved initial seeds only |
| IDN-W22 | Define and consult permissions | P0 | IDN-07 | IDN-01; IDN-09 candidate | Partial — initial definitions; general catalog consultation and future definition changes open |
| IDN-W23 | Create and rename roles | P1 | IDN-07 | Unregistered | Open — role creation/rename not admitted |
| IDN-W24 | Associate permissions with roles | P0 | IDN-07 | IDN-01 (initialization) | Partial — bootstrap associations only; administrative changes open |
| IDN-W25 | Remove permissions from roles | P1 | IDN-07 | Unregistered | Open |
| IDN-W26 | Retire roles | P1 | IDN-07 | Unregistered | Open |
| IDN-W27 | Create and rename groups | P1 | IDN-09 | Unregistered | Open |
| IDN-W28 | Assign users to groups | P1 | IDN-09 | Unregistered | Open |
| IDN-W29 | Revoke group membership | P1 | IDN-09 | Unregistered | Open |
| IDN-W30 | Consult effective and historical memberships | P1 | IDN-09 | Unregistered | Open |
| IDN-W31 | Retire groups | P1 | IDN-09 | Unregistered | Open |
| IDN-W32 | Grant a scoped role to a user | P0 | IDN-08 | IDN-08 | CI-passed, acceptance pending — GLOBAL only; resource scope open |
| IDN-W33 | Grant a scoped role to a group | P1 | IDN-10 | Unregistered | Open |
| IDN-W34 | Revoke a direct user role grant | P0 | IDN-08 | IDN-08 | CI-passed, acceptance pending — GLOBAL only; bootstrap protection |
| IDN-W35 | Revoke a group role grant | P1 | IDN-10 | Unregistered | Open |
| IDN-W36 | Resolve effective permissions | P0 | IDN-03 | IDN-03; inherited follow-up unregistered | Partial — direct company GLOBAL accepted; inherited grants open |
| IDN-W37 | Evaluate access to a protected resource | P0 | IDN-03 | IDN-03; IDN-05–08 | Partial — company Identity operations only; engineering resource coverage open |
| IDN-W38 | Consult authorization grant history | P1 | IDN-08 | IDN-08; group follow-up unregistered | CI-passed, acceptance pending — direct GLOBAL history only |
| IDN-W39 | Consult own effective access | P1 | IDN-03 | IDN-03 | Partial — direct company permission view; inherited/resource coverage open |
| IDN-W40 | Record authentication success and failure | P0 | IDN-02 | IDN-02; IDN-04 | Accepted — registered authentication/session event scope |
| IDN-W41 | Record security-sensitive administrative operations | P0 | IDN-12 | IDN-01; IDN-05–08; cross-cutting | Partial — bootstrap attribution, lifecycle evidence and direct grant metadata; future operations need own evidence |
| IDN-W42 | Consult authorized security event history | P1 | IDN-11 | Unregistered | Open — no general history endpoint |

**Inventory check:** 42 workflows (22 P0, 20 P1), grouped by the source's seven business areas: initialization 2; account management 9; authentication/session management 8; permissions/roles 7; groups 5; authorization 8; traceability 3. Each workflow appears once in the primary design allocation. W04 is allocated to original IDN-06 because the actual credential workflow is registered there; W17 is allocated to original session lifecycle IDN-04 but live IDN-07 covers only administrative account-wide revocation. W38 is allocated to original direct grant package with group history still open. W41 is tracked under the final integrated gate for inventory counting only: evidence remains mandatory in each individual package. IDN-W36/W37/W39 span later inherited and real resource authorization; never infer owner coverage from scope shape alone. Local-only authentication, deny-by-default, actor/temporal traceability, explicit company boundaries, no generic CRUD or arbitrary capability creation, and no industrial or production acceptance remain in force.

This reference table does not register the missing executable envelopes or advance the next task. The preceding register remains authoritative for exact scope, dependencies, acceptance, messages and next selection.


### IDN-08 acceptance — 2026-11-25

Status: COMPLETED — exact implementation SHA 42b86a90718904e8e9d85f4abe12beaceebacd9f, [HyFloAPI Build #46 attempt 1](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/45624258694) success; verify job 139240186473 logs confirm Surefire 19/19 and Failsafe 13/13 (HyFloApiIT 10, IdentityAuthenticationIT 1, IdentityBootstrapIT 1, IdentityAuthorizationIT 1), zero failures/errors/skips; mandatory build, test/JaCoCo/SBOM evidence and JAR uploads passed, optional security scan skipped. Subsequent documentation-only main f91e2318171e5bfb9dddf81f65a678837630f422, [Build #47](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/45627182112), verify job 139250371723, also passed 19/19 and 13/13 without failures/errors/skips. Accept direct GLOBAL company-scoped grant listing, finite bounded same-role delegation and revocation, including registered rollback/concurrency and same-token permission changes. W32/W34/W38 now accepted only within direct GLOBAL scope; resource/group grant coverage and broader security history remain open. Preserve prior records and original 12-package/42-workflow snapshot. No production or operational acceptance.

## IDN-09 — Role and permission catalog consultation

Status: IN PROGRESS — owner Next, 2026-11-25. Baseline f91e2318171e5bfb9dddf81f65a678837630f422, Build #47 success, IDN-01–08 accepted. Implements the consultation portion of original design package IDN-07 / IDN-W22; live IDN-09 is not the original group package. Dependencies: IDN-01 existing definitions and IDN-03 company read authority; IDN-08 accepted delegation prerequisite. One whole task; no mutation of role bundles, permission definitions or grants.

Registration commit: docs(identity): accept direct grants and register catalog consultation
Implementation commit: feat(identity): expose authorized role and permission catalogs

- Admit only GET /v1/identity/roles, GET /v1/identity/permissions, GET /v1/identity/roles/{roleId}/permissions with required positive companyId selector. Each is a shared catalog definition read (not company-owned role definitions, membership, grants, actors, account data or effective entitlements). Exact role.read for role list; permission.read for permission list; both for role bundle consultation. No assumption that holding a role confers read authority or that reading a role permits delegation. Reuse existing live-principal/direct GLOBAL company gate in the same read-only REPEATABLE_READ transaction as the catalog query; check required authority before any catalog fetch, no cross-company grant lookup or target existence disclosure. No new seed, permission, entity, schema, localization, write route, group grant or resource-owner coverage.
- Fixed maximum 100 rows per query, ascending positive ID keyset afterId (default 0); no totals or offset. Role projection id/code/displayName/enabled includes retired definitions as metadata, not authorization. Permission projection id/code/displayName/actionCode/resourceTypeCode/validDefinition; validDefinition uses existing exact resource.action validation, not route availability or effective access. Include malformed persisted definitions only as non-valid metadata; never grant access from this projection. Role bundle query returns only linked definitions, including historical retired role definitions, empty when no links or unknown role; both permissions required before query. Explicit DTOs/mapper, no entity serialization. Generic safe 400 for invalid selector/cursor/role ID, 401/403/503 via existing read adapter, no-store. No generic CRUD or arbitrary capability creation.
- Exact create:
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/api/response/RoleCatalogResponse.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/api/response/PermissionCatalogResponse.java`
- Exact update:
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/application/service/IdentityCatalogService.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/api/controller/AuthorizationController.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/api/mapper/AuthorizationMapper.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/infrastructure/persistence/repository/RoleRepository.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/infrastructure/persistence/repository/PermissionRepository.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/infrastructure/persistence/repository/RolePermissionRepository.java`
- `src/main/java/dz/sh/hyflo/platform/security/IdentitySecurityConfiguration.java`
- `src/test/java/dz/sh/hyflo/IdentityAuthorizationIT.java`
- `docs/ARCHITECTURE.md`
- `docs/MODULES.md`
- Delete: none. Roadmap registration documentation only; preserve prior records.
- Acceptance: retain 19 unit / 13 real MySQL integration methods; extend existing IdentityAuthorizationIT actual HTTP scenario to verify persisted role/permission/bundle definitions, explicit metadata shape, retired/malformed rows, exact permission isolation and same-JWT revocation, unauthorized/anonymous/malformed/wrong company/unknown role behavior, bounded cursor/order/100-row ceiling, no-store, generic failed catalog lookup, new OpenAPI paths, and default denial of writes. Replace only the prior denial assertion for the newly admitted role GET route with positive/negative coverage. Existing Identity authorization, grant, account and session assertions preserved. No local runtime claim; mandatory exact-SHA HyFloAPI Build, zero failures/errors/skips and retained test/JaCoCo/SBOM/JAR evidence before acceptance. Original W22 remains partial until controlled definition changes are separately admitted; future role changes must preserve IDN-08 foreign-recipient delegation invariant.


### IDN-09 CI #48 corrective envelope — 2026-11-25

Status: IN PROGRESS — [Build #48 attempt 1](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/45629729802) failed on exact SHA 17406648f7eb5ceec67b18f701ab32ea83c85615, verify job 139259361853. Main compilation (504 Java sources) succeeded; testCompile failed at IdentityAuthorizationTest.java:71 because its existing two-argument IdentityCatalogService construction was not updated when IDN-09 added three catalog repository dependencies. No unit or MySQL integration tests executed in this run. Mandatory acceptance remains unmet. This is an implementation-envelope omission, not an infrastructure retry or evidence of successful runtime behavior.

Corrective commit: `fix(identity): align catalog authorization test dependencies`. Exact update: `src/test/java/dz/sh/hyflo/IdentityAuthorizationTest.java` (add mocks for RoleRepository, PermissionRepository and the catalog RolePermissionRepository; inject all five dependencies; retain existing assertions and extend the existing denial-order test to ensure no catalog data read without exact permission); `docs/ROADMAP.md` (this correction and owner-requested residual workflow clarification). Create/delete none. No runtime code, database, seed, dependency, CI configuration or scope changes. Retain 19 unit and 13 real MySQL integration methods and the entire IDN-09 registered acceptance envelope; require exact corrective-SHA CI and all mandatory evidence before acceptance. No test bypass or reduction. Prior records preserved.

### Identity residual workflow reconciliation — owner observation, 2026-11-25

The 12 original packages and 42 workflows are the functional target inventory; COMPLETED on a live implementation task means only that its explicitly registered scope passed acceptance, not that every original workflow in that design package is complete. The original design IDN-07 (role and permission administration) is distinct from live IDN-07 (administrative session revocation). Keep prior task acceptance and original snapshot append-only. Do not mark open or partial workflow coverage complete on the strength of a previous narrower CI pass.

The following residuals are candidate follow-up scopes, not registered executable tasks. Existing workflow IDs are the traceability keys; no new live task IDs, dependencies that bypass prerequisites, or executable envelopes are authorized by this clarification.

| Original workflow | Priority | Live accepted baseline / design owner | Residual scope and dependency |
| --- | --- | --- | --- |
| IDN-W36 | P0 | IDN-03 / original IDN-03 | Group-derived effective permissions: depends on group membership and group role grants (W27–W35 as applicable); live validity and revocation, deny-by-default. |
| IDN-W37 | P0 | IDN-03, IDN-05–08 / original IDN-03 | Actual engineering resource authorization through authoritative Organization, Topology and Assets coverage contracts; fail closed until owner contracts and resource tests exist. |
| IDN-W39 | P1 | IDN-03 / original IDN-03 | Extend own effective-access view to inherited grants and supported resource coverage after W36/W37; no invented resource ownership. |
| IDN-W16 | P1 | IDN-04 / original IDN-04 | Own active-session consultation: safe bounded projection, own-user scope, live session validity, no token secrets/digests. |
| IDN-W17 | P1 | IDN-04 current logout; IDN-07 administrative all-live-session revoke / original IDN-04 | Select and revoke another own active session individually, without revoking unrelated sessions; depends on W16 and existing lock/traceability contract. Any individual administrative session selection is separately scoped. |
| IDN-W06 | P1 | IDN-05 / original IDN-11 | Richer company-owned account search (beyond bounded list/detail); controlled filters and stable pagination without cross-company discovery. |
| IDN-W11 | P1 | IDN-05 / original IDN-05 | Optional employee association; authoritative Organization eligibility/company ownership contract, uniqueness/cardinality and change evidence must be decided before registration. |
| IDN-W18 | P0 | IDN-06 / original IDN-06 | Own-password change; verify current credential, enforce approved policy, define current/other session treatment and atomic audit; administrative reset is not a substitute. |
| IDN-W41 | P0 | IDN-01, IDN-05–08 / original IDN-12 | Security-sensitive operation evidence across every subsequent workflow; grant revocation reason/correlation limitations and general Audit ownership remain explicit. History consultation W42 is separate. |
| IDN-W20, W21 | P0 | IDN-01 seeds / original IDN-07 | Controlled registration of supported actions/resource types; no arbitrary executable capabilities. |
| IDN-W22 | P0 | IDN-01 seeds, live IDN-09 in progress / original IDN-07 | Catalog consultation under IDN-09; controlled definition changes remain separate. |
| IDN-W23, W24, W25, W26 | P1, P0, P1, P1 | IDN-01 initial role/links / original IDN-07 | Role creation/rename, permission association/removal and retirement; preserve IDN-08 foreign-recipient catalog-only invariant, lock protocol, live authorization and traceability; no generic CRUD. |

Recommended sequencing after IDN-09 acceptance (proposal, not selection): prioritize W18 as an independent P0 residual; complete W16/W17 together only through a coherent registered scope; then W06 and W11 when their respective rules are resolved. Role definition/administration and group workflows remain prerequisite-driven; W36/W39 inherited coverage follows group membership and group grants, W37 waits on authoritative resource-owner contracts. W41 is cross-cutting, never postponed solely to the final integrated gate. Preserve original W07, W27–W35 and W42 residuals already tracked elsewhere in the inventory. No additional implementation task has been selected by this CI repair.



### IDN-09 acceptance — 2026-11-25

Status: COMPLETED — exact corrective SHA 02484521b6020e151e183d16412df944b4c52da9, [HyFloAPI Build #49 attempt 1](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/45630789105), verify job 139263092003 success; logs confirm Surefire 19/19 and Failsafe 13/13 real MySQL integration methods, zero failures/errors/skips; required build/test/JaCoCo/SBOM evidence and verified JAR uploads passed; optional security scan skipped. Accept only the registered shared role/permission/bundle consultation with exact authorization, bounded projections and default deny. W22 remains Partial: controlled definition changes are not admitted. Prior evidence and residual inventory preserved.

## IDN-10 — Own local password change (IDN-W18)

Status: IN PROGRESS — owner Next, 2026-11-25; baseline 02484521b6020e151e183d16412df944b4c52da9, Build #49 success. Next sequential live ID, not the original design IDN-10 (group grants/inherited authorization); that design package remains open. Completes W18 residual of original IDN-06, with W41 self-service evidence. Dependencies: accepted IDN-02 authentication, IDN-04 session lifecycle, IDN-06 credential replacement, IDN-09 acceptance sequencing. No group or role changes. One whole task.

Registration commit: docs(identity): accept catalogs and register own password change
Implementation commit: feat(identity): change own password and revoke sessions

- POST /v1/auth/password/change (under /hyflo/api) bearer-only JSON currentPassword/newPassword, no user/company/session/actor selector, no token response. Target exclusively authenticated CurrentIdentity, eligible ACTIVE LOCAL HUMAN or SERVICE; never reserved account. Require live principal and session revalidated within transaction. Both passwords nonblank, max 72 UTF-8 bytes; new password also minimum 15 Unicode code points and same existing DTO 72 UTF-16 unit bound, no trim/normalization. Exact tagged bcrypt only; verify current secret, reject same replacement, store only supported encoded hash; no password history/recovery/forced reset. Reuse shared bounded global/peer/normalized authenticated username attempt limiter (counts valid-shape requests, existing 429/Retry-After); no password/token keys, no distributed limiter claim. Invalid shape/policy 400, invalid live identity/current secret/same password generic 401, persistence/lock/evidence failure 503, success 204 no-store. No client-supplied attribution or passwords in logs/DTO diagnostics. Existing error contracts preserved.
- READ_COMMITTED application transaction, verify SecurityContext equality; lock User first, then current LoginSession and credential owned by User; existing login/refresh/admin reset share User lock. Recheck exact current session ownership, principal username, eligibility and active interval at decision after credential verification and locking all unrevoked account sessions. Replace same LocalCredential via named domain method at server microsecond time, revoke all unrevoked sessions including current (future stored sessions revoked at their start, expired rows may be marked revoked consistent with IDN-06); no other account, role, status or grant changes. Old access and refresh credentials rejected on subsequent requests; fresh login required. Concurrent duplicate changes serialized, at most one succeeds with old password/session; login/refresh ordering cannot resurrect pre-change sessions. No promise of canceling in-flight authorized reads.
- Reuse AuthenticationEvent T_10_01_12 for PASSWORD_CHANGED and PASSWORD_CHANGE_FAILED (both fit current 24-character eventCode; attributable User/provider, correlation, server time; no new schema). Success event atomic with hash/session changes; wrong/missing/malformed current stored credential or same password on live eligible account records failure before returning generic rejection; unauthenticated/invalid shape/throttled requests do not append password events. Evidence failure rolls back and fails closed. No general audit export or session listing. Conservative owner-review choice: revoke every session including current and require new login; no silent token renewal. Existing administrative reset unaffected.
- Exact create:
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/api/request/ChangePasswordRequest.java`
- Exact update:
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/domain/model/AuthenticationEvent.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/application/service/AuthenticationService.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/api/controller/AuthenticationController.java`
- `src/main/java/dz/sh/hyflo/platform/security/IdentitySecurityConfiguration.java`
- `src/test/java/dz/sh/hyflo/IdentityAuthenticationIT.java`
- `src/test/java/dz/sh/hyflo/IdentityAuthenticationTest.java`
- `docs/ARCHITECTURE.md`
- `docs/MODULES.md`
- Delete: none. Roadmap registration separately updates only docs/ROADMAP.md; no domain schema, dependency, seed, new permission or workflow configuration changes.
- Acceptance: retain 19 unit / 13 real MySQL integration methods; extend IdentityAuthenticationIT existing scenario with actual HTTP anonymous/invalid/weak/over-byte/wrong/same rejection, safe response and evidence, ordinary account without administrative grant, rollback on forced event insertion failure (hash/time/sessions unchanged), concurrent duplicate change exactly one 204/one 401, persisted supported changed hash and attributable event, all old access/refresh denied, unrelated account remains authenticated, old password rejected/new login succeeds, current status/grants unchanged, runtime OpenAPI. Verify new DTO redaction and event attribution in existing unit test. All prior coverage retained; mandatory exact-SHA Java 25/MySQL Build and artifacts, zero failures/errors/skips. Next candidate W16/W17 own-session consultation and selective revocation; not selected.


### IDN-10 acceptance — 2026-11-25

Status: COMPLETED — implementation SHA a8eda1dd4c14bbc2335b461136df95ec7c80dcdf, [Build #50 attempt 1](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/45632791290), verify job 139270178078 success. Logs: Surefire 19/19, Failsafe 13/13 real MySQL integration methods, zero failures/errors/skips; required test/JaCoCo/SBOM evidence and verified JAR uploads passed. Optional security scan skipped. W18 accepted for current-password verified LOCAL self-service, atomic all-session revocation and security evidence. Original IDN-06 W04/W18/W19 covered within their registered development scopes. Preserve historical inventory and all prior acceptance evidence; no production readiness claim.

## IDN-11 — Own-session consultation and selective revocation (IDN-W16/W17)

Status: IN PROGRESS — owner Next, 2026-11-25; baseline a8eda1dd4c14bbc2335b461136df95ec7c80dcdf, Build #50 success. Next sequential live ID, not the original design IDN-11 profile/search/history package. Original IDN-04 residual W16 and W17; W41 evidence incremental. Dependencies: accepted IDN-02, IDN-04, IDN-07 and IDN-10. One coherent task.

Registration commit: docs(identity): accept password change and register own sessions
Implementation commit: feat(identity): consult and selectively revoke own sessions

- GET /v1/auth/sessions?afterId=0 returns only the authenticated account's currently active unrevoked sessions, ascending ID, max 100, no totals, ID cursor default 0, no caller account/company selector. Explicit DTO sessionId, startedAt, expiresAt, current; no refresh secrets/digests, IP/device inference, credentials or unrelated account data. Reuse exact SecurityContext principal, current-session ownership/eligibility and temporal revalidation within same read-only REPEATABLE_READ transaction before listing. Snapshot semantics, not promise of live state after response. Invalid cursor 400, invalid current identity 401, failure 503, no-store.
- POST /v1/auth/sessions/{sessionId}/revoke, no required body, authenticated self-service only, no admin permission or target-account selector. READ_COMMITTED, User lock then current session lock, validate identity before own-account-scoped target lock, recheck live current and target at microsecond decision, revoke exactly another active unrevoked owned session. Current session target, foreign/missing/expired/future/revoked target uniformly 403; invalid ID 400; stale current identity 401; success 204 no-store; failure 503. Use existing LoginSession.revoke; same User lock serializes login/refresh/logout/password change/admin reset/revoke; concurrent duplicate target at most one success. Do not change credentials/status/grants or other sessions. Target's access and refresh denied on subsequent requests; current logout remains existing endpoint.
- Precise W41 evidence: extend existing AuthenticationEvent T_10_01_12 with nullable immutable same-module LoginSession association named loginSession, F_06, named FK T_10_01_12_FK_03 referencing T_10_01_11.F_00, no cascade. Existing constructors/events remain compatible with null; SESSION_REVOKED requires target session owned by same user and revokedAt equal to event occurredAt, domain-enforced, all other event codes keep null. Actor user/provider, target session, server time and correlation recorded atomically with revocation. No current/actor session reference or general audit history. This is a fresh disposable development schema addition, not migration, no new table or seed. Preserve existing physical identifiers; update schema inventory and MySQL column/FK assertions. Owner-review design choice: explicit target association rather than ambiguous account-only evidence; retain current session and deny selecting it, use logout for current session.
- Exact create:
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/api/response/OwnSessionResponse.java`
- Exact update:
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/domain/model/AuthenticationEvent.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/application/service/AuthenticationService.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/api/controller/AuthenticationController.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/api/mapper/AuthenticationMapper.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/infrastructure/persistence/repository/LoginSessionRepository.java`
- `src/main/java/dz/sh/hyflo/platform/security/IdentitySecurityConfiguration.java`
- `src/test/java/dz/sh/hyflo/IdentityAuthenticationIT.java`
- `src/test/java/dz/sh/hyflo/IdentityAuthenticationTest.java`
- `src/test/java/dz/sh/hyflo/HyFloApiIT.java`
- `docs/ARCHITECTURE.md`
- `docs/MODULES.md`
- Delete none. Roadmap registration separately updates only docs/ROADMAP.md. No dependencies, new permission or workflow config.
- Acceptance: retain 19 unit / 13 real MySQL integration methods. Extend IdentityAuthenticationIT actual HTTP scenario: anonymous and invalid inputs, own active list with current marker and safe exact fields, exclude foreign/expired/future/revoked sessions, 100-row cursor ceiling/order, uniform target rejection including current, event-insert rollback, concurrent duplicate revoke one 204 and one 403, persisted actor/target/time/correlation, target old access/refresh denial, unaffected current and unrelated sessions, runtime OpenAPI and default deny. Extend existing unit event invariant test and HyFloApiIT physical schema/FK proof. Existing acceptance unchanged. Mandatory exact-SHA Build and evidence, zero failures/errors/skips; W16/W17 only accepted after gate. Next candidate W06 company account search; not selected.


### IDN-11 CI #51 corrective envelope — 2026-11-25

Status: IN PROGRESS — [Build #51 attempt 1](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/45634686724) failed on exact SHA 2b096c3f69294b5dda50b83cd27f8de0e2aada7f; verify job 139276870629. Main/test compilation succeeded. Surefire executed 19 methods, 18 passed, one failed, zero errors/skips; Failsafe MySQL integration was not reached. Failure: IdentityAuthenticationTest.refreshShapeAndSharedAttemptBudgetAreBounded line 180 expected IllegalArgumentException for a foreign actor. The test used unstubbed Mockito User.getId() boxed Long values for two distinct mocks; the default zero identities compared equal under the domain's persisted-ID comparison. The fixture did not establish different persistent users. No production invariant change or infrastructure retry is justified by this failure.

Corrective commit: `fix(identity): distinguish session event owner test identities`. Exact update: `src/test/java/dz/sh/hyflo/IdentityAuthenticationTest.java` (explicit distinct positive user identities, retain foreign-owner rejection, add positive same-persisted-ID/different-instance assertion and negative null-ID assertion); `docs/ROADMAP.md` (append this evidence and repair envelope). Create/delete none. No runtime code, schema, permission, dependencies, CI changes or test removal. Preserve all previous assertions and IDN-11 acceptance requirements: 19 unit / 13 real MySQL integration methods, zero failures/errors/skips, verified target-session FK and complete workflow evidence. Accept only after exact corrective-SHA CI. No subsequent task selected.


### IDN-11 acceptance — 2026-11-25

Status: COMPLETED — exact corrective SHA 688cb7ef41a4684c9657c1b6eadb806e0555aba5, [Build #52 attempt 1](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/45635345958), verify job 139279178073 success; Surefire 19/19, Failsafe 13/13 real MySQL integration methods, zero failures/errors/skips; mandatory evidence and JAR upload passed, optional security scan skipped. W16/W17 accepted within own active session listing/selective own revocation scope; original IDN-04 W14–W17 covered within registered development scopes. Target-session FK and rollback/concurrency evidence verified; W41 remains cross-cutting. Prior records preserved.

## IDN-12 — Company-owned account search (IDN-W06)

Status: IN PROGRESS — owner Next, 2026-11-25; baseline 688cb7ef41a4684c9657c1b6eadb806e0555aba5, Build #52 success. Next sequential live task ID, distinct from original IDN-12 integrated acceptance package. Original IDN-11 W06 residual; dependencies accepted IDN-03, IDN-05 and IDN-11 sequencing. One whole task.

Registration commit: docs(identity): accept own sessions and register account search
Implementation commit: feat(identity): filter company-owned account consultation

- Extend existing GET /v1/identity/users, required companyId, afterId default 0, optional usernamePrefix (strip, ASCII letters/digits/dot/hyphen/underscore, 1–20 characters, lowercase ROOT), email (strip, nonblank, max 100 UTF-16 units, non-control/non-whitespace, exact equality under existing database collation), userStatusCode (exact PENDING/ACTIVE/SUSPENDED/DISABLED), userTypeCode (exact HUMAN/SERVICE). Optional filters intersect (AND). Username prefix uses parameterized LOCATE at position 1, underscore/dot literal, no wildcard interpretation or raw SQL interpolation. Unsupported/empty filter, invalid cursor/company selector -> safe 400. No full-text, substring, arbitrary sort, global user lookup, totals, employee or grant search. Do not claim binary email comparison; reuse stored database equality semantics. No filter supplied preserves current list behavior and DTO.
- Same live exact user.read permission and eligible company boundary checked before any account query inside existing read-only REPEATABLE_READ. Repository query always includes owningOrganizationUnitId, reserved bootstrap exclusion, ascending ID keyset, maximum 100 matched rows at database level; no post-filter truncation. Return existing safe Account/UserAccountResponse fields only. Empty result 200 []; no-store, generic 401/403/503 unchanged. No mutation or new endpoint, permission, schema, localization, dependency or audit export. Filters are engineering defaults for owner review.
- Exact update:
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/api/controller/UserAdministrationController.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/application/service/UserAdministrationService.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/infrastructure/persistence/repository/UserRepository.java`
- `src/test/java/dz/sh/hyflo/IdentityAuthorizationIT.java`
- `docs/ARCHITECTURE.md`
- `docs/MODULES.md`
- Create/delete none. Roadmap registration updates only docs/ROADMAP.md.
- Acceptance: retain 19 unit / 13 actual MySQL integration methods. Extend existing IdentityAuthorizationIT HTTP scenario for unfiltered compatibility, normalized literal prefix and underscore, email equality, status/type independently and combined, unknown/empty/malformed filters, no matches, bootstrap/foreign exclusion even with authority in both companies, no permissions from other grants, anonymous/invalid company/cursor, exact permission removal with same JWT, protected repository failure generic 503, matched 100-row ordered pagination and cursor, safe DTO and runtime OpenAPI filter names. Preserve previous assertions; mandatory exact-SHA build, zero failures/errors/skips and required evidence before W06 acceptance. Next candidate W11 employee association subject to authoritative Organization eligibility/ownership/cardinality contract; not selected.


### IDN-12 acceptance — 2026-11-25

Status: COMPLETED — exact implementation SHA 6fe7a9808b4766c0b9df61d29159cf3d84407ed0, [Build #53 attempt 1](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/45637262938), verify job 139285970578 success. Logs confirm Surefire 19/19 and Failsafe 13/13 real MySQL integration methods, zero failures/errors/skips; required build/test/JaCoCo/SBOM evidence and verified JAR uploads passed. Optional security scan skipped. W06 accepted for registered company-owned search/list/detail scope. Original IDN-11 profile and security history workflows W07/W42 remain outstanding. Four of the nine earlier residual workflows (W06, W16, W17, W18) are now accepted. Preserve historical inventory and prior evidence.

### W11 employee association — selection gate, 2026-11-25

Status: BLOCKED (candidate, no live implementation ID assigned). Source assessment at 6fe7a9808b4766c0b9df61d29159cf3d84407ed0:

- Identity User already has nullable scalar employeeId at T_10_01_08.F_03, set by constructor, no controlled association operation, uniqueness constraint or physical employee FK. Account owner (F_05) is immutable; account ownership and operational grants are independent.
- Organization Employee T_10_02_09 has employment dates and status, but no employing-company field. EmployeeAssignment T_10_02_12 records dated position/unit placement and its status; the single effective assignment/atomic transfer invariant is implemented under an Employee lock. A date lookup is historical, not authority. OrganizationUnit has parent, type/status and validity; existing OrganizationUnitScopeService validates an eligible company, not employee ownership or ancestry. The existing assignment lookup returns private Organization entities and is not an Identity public contract. No authoritative employee-to-company ownership rule or transfer-to-account consequence has been approved.
- The current bootstrap permission set contains no employee association mutation permission. Do not reuse user.read, user.create or another unrelated operation as blanket update authority. UserLifecycleEvent currently records status before/after, actor, target, company, time, reason and correlation, not employee association before/after. No arbitrary field changes or direct access to foreign repositories.
- Owner decision required before registration (proposal only): optional association for HUMAN accounts; one employee may have at most one linked account, SERVICE accounts remain unlinked. Require a presently ACTIVE employee within the employment interval and one currently ACTIVE effective assignment whose valid active unit ancestry resolves to the selected account-owning COMPANY, with cycle/ambiguity denial. This is a proposed eligibility-at-link-time rule, not a claim that work placement establishes legal employment ownership. Confirm whether assignment-derived company is the intended authority or whether Organization must model a separate accountable employer/company. Preserve immutable account owner and do not implicitly add/revoke grants, migrate ownership, suspend accounts or unlink upon transfer; if the owner requires continuous eligibility, define the transfer/offboarding contract before implementation. Recommend explicit administrative link/unlink with distinct persisted actor, reason/correlation, before/after employee IDs and dedicated permission; decide whether reassociation is permitted. Maintain module boundaries; scalar cross-owner reference, database uniqueness and physical FK mechanism must be explicitly addressed with fresh-schema proof (no foreign JPA entity coupling or unauthorized Flyway adoption). New permission provisioning must be explicitly admitted under current seed governance.
- Dependencies once policy approved: accepted IDN-03, IDN-05, IDN-12, ORG-DATA-001; authoritative Organization contract and tests, locked Identity mutation/evidence, exact permission provisioning, database constraints and synthetic MySQL acceptance. No employee/person mutation, no production migration, no claim of industrial or production readiness.

Only documentation update `docs/ROADMAP.md` is authorized by this acceptance/selection-gate record. Commit: `docs(identity): accept account search and record employee linkage gate`. No source implementation, new live task ID, approval to seed permissions or automatic alternative task selection. Resolve the decision before registering an exact executable envelope. 


### W11 owner decision — assignment-derived company, 2026-11-25

Owner selected deriving an employee's company from the current assignment rather than adding a separate company reference to Employee, avoiding duplicated ownership data and consistency checks on every assignment. Baseline a1c196d9c7ef0c14e93995d6d54c3fd0f7568388, [Build #54](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/45638465670) completed successfully. This resolves the company-source decision in the preceding W11 selection gate only.

- Organization remains authoritative for employment, effective assignment and unit hierarchy. Resolve company from the single current assignment's OrganizationUnit through its parent chain to a COMPANY-classified unit. No new Employee.companyId or duplicate Company entity. The proposed eligibility contract must validate effective employment/assignment/unit dates, active statuses/types and the selected company; missing, overlapping, cyclic, or otherwise unresolved authority must fail closed. These implementation details remain proposed until the executable envelope is registered.
- The derived company describes present organizational placement for W11 eligibility; it is not an assertion of legal employer identity. User.owningOrganizationUnitId remains a distinct immutable account ownership boundary. No implicit ownership transfer, grant change or session change follows an assignment transfer. Existing employee association is not authorization.
- Remaining owner-review items: optional HUMAN-only one-to-one association (SERVICE unlinked); whether eligibility is required only at linking or continuously following transfer/offboarding; controlled link/unlink/reassociation and dedicated mutation permission provisioning; explicit before/after employee evidence; physical FK and uniqueness under the scalar cross-module-reference convention. Recommendation: validate current company at link time, preserve existing association and account owner on transfer pending a separately authorized review, never derive privileges from employee linkage. No remaining business policy or permission seed approval is inferred from this company-source decision.

W11 is not yet registered for implementation; the preceding BLOCKED candidate record is retained, with its company-source condition resolved. Exact update only `docs/ROADMAP.md`, append-only. Commit: `docs(identity): record assignment-derived employee company decision`. No source/schema/seed changes or new live task ID. Next executable envelope requires the remaining policy and security decisions to be resolved.


### W11 owner approval and IDN-13 registration — 2026-11-25

Owner explicitly approved the remaining rules proposed after assignment-derived company selection. Baseline 82f43acf2ff4a2cd87194fb578f60c5a4aafce1d, [Build #55 attempt 1](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/45669603014), verify job 139400971653 success; 19/19 unit and 13/13 real MySQL integration methods passed, no failures/errors/skips. Optional scan skipped. This resolves W11's policy blocker; retain both earlier decision records.

## IDN-13 — Company-owned employee association (IDN-W11)

Status: PLANNED — approved and registered for next execution, not implemented. Dependencies: accepted ORG-DATA-001, IDN-03, IDN-05, IDN-12. Original IDN-05 W11 residual; W41 incremental evidence. One coherent task. Registration commit: `docs(identity): register approved employee association workflow`. Implementation commit: `feat(identity): manage assignment-validated employee association`.

- Optional single Employee association for HUMAN account only, globally at most one account per employee, including disabled accounts until explicitly unlinked. SERVICE remains unlinked. Current employee company derives from the one effective assignment and nearest COMPANY ancestor, no duplicated Employee or EmployeeAssignment company field. Organization-owned internal boolean contract in EmployeeAssignmentService, not a cross-module entity/repository return: in caller write transaction lock employee, current/future assignment rows under existing employee serialization, lock employee status and every traversed unit/type/status, validate exact ACTIVE statuses, active unit types, half-open employment/assignment/unit dates in UTC, single effective assignment, positive IDs, no cycles/ambiguous or missing path. Lock via existing OrganizationUnitRepository.findForInitialization; extend employee repository with explicit locked eligibility fetch, and assignment repository as required. Validate selected company and final decision date after all locks; fail closed for missing, foreign or ineligible employee. No employee/person mutation or new Organization HTTP surface.
- Account owner is immutable; association is eligibility-at-link-time only. Subsequent transfer, retirement or offboarding does not automatically mutate account, association, grants, status, credentials or sessions. No privileges derived from employeeId. Unlink remains possible after employee transfer or retirement, as cleanup is authorized by existing account owner. Replacement requires explicit unlink then link; no silent overwrite. Link permits PENDING/ACTIVE/SUSPENDED HUMAN, unlink also permits DISABLED HUMAN. Deny reserved/self targets, non-LOCAL/ineligible provider, foreign/missing targets uniformly. Dedicated user-employee.read and user-employee.associate permissions (engineering choice: distinct read and mutation). Add only these two capabilities to existing trusted fresh-schema bootstrap IDENTITY_ADMIN; no runtime automatic grants, no upgrade of populated identity schemas. Preserve foreign-delegation allowlist.
- GET /v1/identity/users/{userId}/employee?companyId=... requires exact user-employee.read in existing read-only REPEATABLE_READ gate; return explicit userId and nullable employeeId only, no employee personal data or global search. POST same path /link (positive employeeId and required nonblank <=255 reason) and /unlink (existing reason DTO) require exact user-employee.associate, 204/no-store; validate authority before target/employee existence, READ_COMMITTED and existing locked write authority, account lock then Organization employee/assignment/hierarchy locks, recheck live authority before change. Duplicate/already-linked or unlinked state generic 409, malformed 400, unauthenticated 401, denied 403, unexpected persistence/evidence failure 503. Concurrent links to same employee serialize via employee lock and DB unique constraint; no raw conflict metadata. Existing W06 DTO unchanged.
- Preserve User.F_03 nullable scalar; domain constructor and named link/unlink methods enforce HUMAN-only, positive reference and state transitions. Named nullable UNIQUE T_10_01_08_UK_03(F_03) and physical FK T_10_01_08_FK_04(F_03 -> T_10_02_09.F_00), no cascade. No foreign JPA entity imports. Concrete mechanism: Identity infrastructure UserEmployeeReferenceConstraint, eager component dependent on entityManagerFactory, JdbcTemplate information_schema exact column/target/constraint verification, fail startup on invalid/missing required constraint. Only explicit dev/update on empty disposable User table or test/create-drop may create missing named FK after Hibernate DDL; verify named UNIQUE and FK afterward, no automatic repair of populated or validate schemas, no Flyway. Test/create-drop teardown drops only this externally managed FK before EMF closes; no default/dev teardown DDL. Test fresh schema and default validation fail closed. This is an explicitly scoped fresh-schema integration mechanism, not production migration.
- Immutable UserEmployeeAssociationEvent T_10_01_19 (next unused table in live Identity inventory; historical roadmap and retrieved prior architecture revisions contain no allocation; verify historical source before implementation): F_00 id, F_01 eventCode (LINKED/UNLINKED), F_02 occurredAt, F_03 correlationId, F_04 reason, F_05 owningOrganizationUnitId, F_06 previousEmployeeId, F_07 resultingEmployeeId, F_08 user FK_01, F_09 performedBy FK_02. Employee IDs are historical scalar snapshots, not mutable associations. Require distinct persisted actor/target, exact before/after shape and agreement with target's resulting employeeId; immutable evidence appended via owner event service in same transaction. No edits to existing lifecycle event identifiers. Add one repository and one corresponding service; no general audit export.
- Exact create:
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/domain/model/UserEmployeeAssociationEvent.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/infrastructure/persistence/repository/UserEmployeeAssociationEventRepository.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/application/service/UserEmployeeAssociationEventService.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/api/request/LinkEmployeeRequest.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/api/response/UserEmployeeAssociationResponse.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/infrastructure/persistence/UserEmployeeReferenceConstraint.java`
- Exact update:
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/domain/model/User.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/infrastructure/persistence/repository/UserRepository.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/application/service/UserAdministrationService.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/application/service/IdentityBootstrapService.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/api/controller/UserAdministrationController.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/organization/application/service/EmployeeAssignmentService.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/organization/infrastructure/persistence/repository/EmployeeAssignmentRepository.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/organization/infrastructure/persistence/repository/EmployeeRepository.java`
- `src/main/java/dz/sh/hyflo/platform/security/IdentitySecurityConfiguration.java`
- `src/test/java/dz/sh/hyflo/HyFloApiIT.java`
- `src/test/java/dz/sh/hyflo/HyFloApiTest.java`
- `src/test/java/dz/sh/hyflo/IdentityAuthorizationIT.java`
- `src/test/java/dz/sh/hyflo/IdentityBootstrapIT.java`
- `docs/ARCHITECTURE.md`
- `docs/MODULES.md`
- Delete none. Registration updates only docs/ROADMAP.md; no dependency or workflow changes. Preserve all existing accepted tests. Inspect exact current source, historical table allocation, schema lifecycle behavior, callers and fixture assumptions before executing.
- Acceptance: retain >=19 unit and >=13 real MySQL integration methods; existing entity/repository/service count changes 38->39 solely due to evidence entity, reflection assertions adjusted precisely for new owner service and published Organization contract. Verify fresh bootstrap exact 17 permissions and no implicit association, no extension of foreign grant allowlist; actual authenticated HTTP GET/link/unlink, independent read/write permission removal same JWT, unauthorized/foreign/self/reserved/service/disabled link denial, missing/expired/inactive employee, future/expired/suspended/ambiguous assignment, nested-company and malformed/cyclic ancestry denial, current direct and descendant assignment success, explicit unlink after transfer, one account per employee under concurrent link attempts, no account owner/status/grant/session/credential mutation, durable before/after actor/time/reason/correlation, rollback on forced event failure, physical FK/UK names and database rejection of dangling/duplicate references, multiple null links allowed, safe error and DTO, runtime OpenAPI, no schema mutation in default validate. Mandatory exact-SHA Build and required artifacts, no failures/errors/skips. Synthetic disposable schema only. No subsequent stage selected.



### IDN-13 acceptance — 2026-11-25

Status: COMPLETED — exact implementation SHA fc18ccd05c671bc8c4c669749a0f792f280cd3f1, [Build #57 attempt 1](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/45674835590), verify job 139419476372 success; Surefire 20/20 and Failsafe 14/14 actual MySQL integration methods, zero failures/errors/skips, required test/JaCoCo/SBOM and verified JAR evidence passed; optional security scan skipped. W11 accepted for registered optional HUMAN association, assignment-derived company at link time, explicit unlink after transfer, unique physical reference, transactional evidence and dedicated permissions; no implicit authorization or transfer effects. W41 remains cross-cutting. Five of nine earlier residual workflows accepted. Preserve prior records.

## IDN-14 — Action and resource-type definition consultation (W20/W21)

Status: IN PROGRESS — owner Next, baseline fc18ccd05c671bc8c4c669749a0f792f280cd3f1, Build #57 success. Dependencies IDN-01, IDN-03, IDN-09, IDN-13. One coherent read-only task; no split of a previously registered implementation. Original W20/W21 remain partial after this task until ongoing controlled registration is separately authorized.

Registration commit: `docs(identity): accept employee association and register definition consultation`
Implementation commit: `feat(identity): expose action and resource type catalogs`

- GET /v1/identity/actions and GET /v1/identity/resource-types, required positive companyId and optional nonnegative afterId default zero. Both require existing exact permission.read (these are permission definition components), live principal, direct GLOBAL company grant and eligible selected company in same read-only REPEATABLE_READ transaction before querying. Shared definition rows are not company-owned; no employee/account/grant data, no totals. Return explicit id/code/displayName metadata, ascending ID keyset, max 100, empty page 200 []; no-store, existing generic 400/401/403/503. Stored definitions do not prove implemented operations or supported resource-owner authorization. No new seed, mutation, permission or schema; POST/PUT/PATCH/DELETE remain default deny.
- Exact create:
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/api/response/DefinitionCatalogResponse.java`
- Exact update:
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/application/service/IdentityCatalogService.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/api/controller/AuthorizationController.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/api/mapper/AuthorizationMapper.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/infrastructure/persistence/repository/ActionRepository.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/infrastructure/persistence/repository/ResourceTypeRepository.java`
- `src/main/java/dz/sh/hyflo/platform/security/IdentitySecurityConfiguration.java`
- `src/test/java/dz/sh/hyflo/IdentityAuthorizationTest.java`
- `src/test/java/dz/sh/hyflo/IdentityAuthorizationIT.java`
- `docs/ARCHITECTURE.md`
- `docs/MODULES.md`
- Delete none. Registration updates only docs/ROADMAP.md.
- Acceptance: retain 20 unit / 14 real MySQL integration methods, zero failures/errors/skips, mandatory evidence. Extend IdentityAuthorizationTest denial-before-repository check and IdentityAuthorizationIT actual HTTP definition consultation: exact initialized distinct action/resource codes and safe DTO; anonymous, wrong company, missing permission (same JWT), malformed cursors/selectors, 100-row keyset page/empty tail, persisted unused synthetic definitions visible without implying capabilities, generic repository failure 503, runtime OpenAPI and default-deny mutations. Preserve all existing tests and assertions. No new dependencies or workflow changes.
- Remaining W20/W21/W22 and role mutations: current GLOBAL means company-wide, not platform-wide. Shared Action, ResourceType, Permission, Role definitions have no owning company. Do not use a company permission as authority to change globally shared metadata or role bundles, nor treat arbitrary inserted codes as executable capabilities. Recommended next decision: trusted explicit non-HTTP capability-registration workflow using owner-approved source manifest, with auditable actor/reason and no automatic grant; separately define authority for global role administration and preserve IDN-08 foreign delegation invariant. No permission seed or mutation authority implied by this consultation stage. Next candidate controlled registration subject to this policy decision.


### IDN-14 acceptance — 2026-11-25

Status: COMPLETED — exact implementation SHA d08eaa65051c7e1ea3f3bfc01509845870595837, [Build #58 attempt 1](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/45676589731), verify job 139425648896 success. Logs confirm Surefire 20/20 and Failsafe 14/14 real MySQL integration methods, zero failures/errors/skips; mandatory build, test/JaCoCo/SBOM evidence and verified JAR uploads passed. Optional security scan skipped. Accept only protected bounded shared Action and ResourceType definition consultation. W20/W21 remain partial pending controlled registration; W22 remains partial pending controlled permission definition changes. No executable capability inferred from catalog presence. All earlier records preserved.

### W20/W21/W22 controlled capability registration — selection gate, 2026-11-25

Status: BLOCKED (candidate IDN-15, not a registered executable task). Source assessment at d08eaa65051c7e1ea3f3bfc01509845870595837: Action and ResourceType have globally shared immutable code and displayName, Permission is a globally unique resource/action pair. IdentityBootstrapService admits the fixed 17 permission definitions through explicit trusted initialization; requireFreshIdentity rejects populated Identity roots. HyFloApi and IdentityBootstrapCommand already support an explicit sole-argument non-web trusted command with operator reference. EffectiveAuthorizationService.validPermission establishes structural code equality, not runtime capability support. Existing GLOBAL grants mean company-wide; no platform-wide administrative authority exists. IDN-08 foreign-recipient catalog-only grant invariant remains binding.

Recommended owner decision (proposal only): admit a separately selected, explicit non-HTTP capability-registration command, using a reviewed source-controlled manifest of exact implemented resource/action pairs and canonical labels. Reconcile additively and idempotently on initialized disposable development schemas, serialize registration transactions on a stable existing Identity root, validate exact code and pair equality independent of collation, fail closed on drift/ambiguity, record immutable operator reference, reason, timestamp, manifest identifier/digest and inserted definitions atomically. Operator reference is attribution supplied by the trusted execution environment, not authenticated human identity proof. No arbitrary caller-supplied permission codes or executable handlers, automatic startup seed, modification/deletion of existing codes, implicit role bundle change, automatic grants or production migration. Current 17 implemented definitions can form the initial reviewed manifest; future entries need explicit scope and proof of supported operations. No invented future permissions merely to demonstrate growth; use synthetic fixtures for growth and rollback tests. Define label change/retirement separately if required. Fresh bootstrap should consume the same reviewed manifest without silently extending the approved initial administrator bundle. Role administration remains separate: recommend defining explicit platform-wide authority for shared role definitions, or an owner-approved company-owned role redesign, before role mutation; never infer platform authority from company GLOBAL grants.

Owner approval required for the non-HTTP trusted registration authority and its additive scope before assigning an executable task ID and exact file envelope. No source/schema/seed changes selected. Only append acceptance and this decision gate to docs/ROADMAP.md. Commit: `docs(identity): accept definition consultation and record registration gate`.


### Owner direction — HTTP-only first-use setup, 2026-11-25

The owner explicitly supersedes the earlier approval of a non-HTTP Identity bootstrap: "No i want it http", following the first-use browser setup proposal, then "Next". Preserve IDN-01's historical acceptance and downstream accepted tasks; its non-web entry mechanism is now selected for replacement, not a failed historical acceptance. A newly installed development instance must be initializable through HTTP from the browser without a separate application, CLI bootstrap, direct SQL or manual company-row seeding. Normal technical deployment (database, application, JWT signing material and installation secret configuration) remains external. This direction does not select deployment or HyFloWEB implementation.

Baseline main c4662e5c65d78780c447b359b8b6bbf1e1912d7e, tree a732e50731f2f3881eecd5cca0ba7e5ca287c274, parent d08eaa65051c7e1ea3f3bfc01509845870595837; [HyFloAPI Build](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/45677505881) completed/success at this exact SHA. Current source: HyFloApi dispatches the sole --identity-bootstrap argument to a non-web context; IdentityBootstrapCommand reads five environment variables; IdentityBootstrapService validates an already-existing eligible COMPANY and initializes the fixed 17 permissions and first administrator in one transaction. No browser company creation or setup endpoint is implemented. Organization owns OrganizationUnit, OrganizationUnitType and OrganizationUnitStatus; the current repositories have no company creation operation. IDN-15 remains BLOCKED, not selected: its separate ongoing shared-capability registration authority and role-administration policy are unresolved. Do not interpret HTTP first-use approval as platform-wide authority or approval for IDN-15's proposed non-HTTP command.

## IDN-01-HTTP — Secured HTTP first-use initialization (IDN-W01/W02 follow-up)

Status: PLANNED — owner-selected direction, registered here for the next implementation execution after exact-SHA registration CI. This is a new corrective workflow referencing accepted IDN-01, not a rewrite or split of that completed task. Dependencies: accepted Organization data/scope foundation, IDN-01/02/03 and subsequent accepted Identity security contracts through IDN-14. Registration commit: `docs(identity): register secured HTTP first-use initialization`. Implementation commit: `feat(identity): replace command bootstrap with secured HTTP setup`.

- HTTP contract: under existing /hyflo/api context, GET /v1/setup/status returns only {available:boolean} (no-store); this one deliberately public readiness bit enables browser setup discovery, not user/company existence, IDs, counts or protected data. Available only when valid setup configuration and fresh Identity plus initial Organization unit/type/status roots permit setup. Nonfresh roots fail closed; do not assert successful initialization from arbitrary existing data. POST /v1/setup/initialize accepts JSON {companyCode,companyNameAr,companyNameFr,companyNameEn,username,email,password}; at least one localized company name, existing field size/normalization and password bounds, no caller-supplied role, scope, actor or company ID. Return 204/no-store on success; safe 400 for invalid inputs, 403 for missing/incorrect secret or disabled configuration, generic 409 for nonfresh/concurrent losing initialization, 503 for unexpected storage failure; never return password, hash, secret, administrator ID or session/token. Only these exact GET/POST routes are admitted to the security allowlist; no broad setup wildcard, no other anonymous business routes, no change to existing JWT authorization. Normal login follows separately.
- Installation trust: externally supplied HYFLO_SETUP_SECRET (base64 of at least 32 random bytes) and HYFLO_SETUP_OPERATOR (existing bounded operator-reference format); absence/invalid configuration disables setup without preventing normal application startup. Require X-Hyflo-Setup-Secret header for POST, strictly bound length and compare decoded secret using constant-time equality; reject missing/duplicate/malformed header, authenticate setup authority before any protected state lookup or write. No default secret, URL/query credential, raw secret logging or persistence; do not log request bodies. Accept only JSON for mutation, never form/cookie credentials. Require trusted HTTPS and restricted installer access in nonlocal deployments; network enforcement is not claimed by application tests. Public status returns only the availability bit. Operator reference is deployment-supplied attribution, not proof of authenticated human identity.
- One atomic cross-owner transaction via a new IdentitySetupService: validate all supplied data and setup authority; require empty Identity independent roots and empty OrganizationUnit/OrganizationUnitType/OrganizationUnitStatus roots for new first-use installation; Organization-owned OrganizationSetupService creates exactly COMPANY type and ACTIVE status using existing catalog entities and one root unit with requested code/names, UTC current validFrom, null validTo and no parent. Only scalar new company ID crosses module boundary. Use named unique constraints on COMPANY/type code, ACTIVE/status code, organization code and existing LOCAL provider as durable serialization gates; force inserts before dependent use, no upsert, no retry of privilege creation. All changes including company, catalogs, disabled non-login bootstrap attribution account, encoded administrator credential and exact existing 17 permission/grant bundle commit together or roll back. Retain IdentityBootstrapService's company eligibility check and original validation, fresh-root gate and existing immutable grant actor/reason/timestamp evidence; change comment/entry admission to HTTP setup service, preserve existing IDN-01 reason prefix and record trusted operator from configuration. No arbitrary seeds, no new schema/table/column, no automatic grants to existing accounts, no automatic initialization on ordinary startup. Subsequent requests, restarts and configuration changes cannot reopen populated Identity/Organization roots; destructive database resets are outside the contract. A pre-populated or partial development schema is not adopted or repaired by setup. Organization's other existing owner contracts and downstream Identity operations are unchanged.
- Remove IdentityBootstrapCommand and the sole-argument non-web dispatch from HyFloApi; no replacement command or startup runner. Remove obsolete bootstrap environment instructions and update current documentation to distinguish historical accepted CLI from replacement implementation. Internal bootstrap application operation remains private by convention to the setup orchestration and synthetic test fixtures; never expose direct company-ID bootstrap as HTTP. Preserve existing test fixtures that exercise company eligibility and downstream workflows through the application service where necessary; end-to-end first-use proof must use actual HTTP on a fresh MySQL schema.
- Exact create:
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/api/controller/IdentitySetupController.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/api/request/IdentitySetupRequest.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/api/response/IdentitySetupStatusResponse.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/application/service/IdentitySetupService.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/organization/application/service/OrganizationSetupService.java`
- Exact update:
- `src/main/java/dz/sh/hyflo/HyFloApi.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/application/service/IdentityBootstrapService.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/organization/infrastructure/persistence/repository/OrganizationUnitRepository.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/organization/infrastructure/persistence/repository/OrganizationUnitTypeRepository.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/organization/infrastructure/persistence/repository/OrganizationUnitStatusRepository.java`
- `src/main/java/dz/sh/hyflo/platform/security/IdentitySecurityConfiguration.java`
- `src/main/resources/application.properties`
- `.env.example`
- `src/test/java/dz/sh/hyflo/IdentityBootstrapIT.java`
- `src/test/java/dz/sh/hyflo/IdentityAuthenticationIT.java`
- `src/test/java/dz/sh/hyflo/IdentityAuthorizationIT.java`
- `src/test/java/dz/sh/hyflo/HyFloApiIT.java`
- `README.md`
- `docs/ARCHITECTURE.md`
- `docs/MODULES.md`
- `docs/ROADMAP.md` (implementation evidence append only)
- Exact delete:
- `src/main/java/dz/sh/hyflo/bootstrap/IdentityBootstrapCommand.java`
- Registration changes only docs/ROADMAP.md, append-only. No dependency, workflow, entity, migration or frontend changes. Engineering choices in this envelope: minimal first-company catalog (COMPANY/ACTIVE), fresh-root-only admission, configuration-backed 256-bit setup secret and operator attribution, one public readiness bit, no auto-login. These are bounded implementation decisions, not new business permissions or platform-wide authority.
- Acceptance: retain >=20 unit and >=14 real MySQL integration test methods and existing security/business coverage. Extend IdentityBootstrapIT to actual servlet HTTP with synthetic secret and uninitialized MySQL schema; assert no automatic seed, public readiness shape/no-store, invalid/absent/duplicate secret rejection before data disclosure, disabled configuration, invalid company/username/email/password, valid first company/admin with exact catalog and 17 permission bundle, no plaintext credential/secret, disabled bootstrap attribution and durable grant evidence, correct company scope, normal HTTP login and live protected permission access; repeat/restart cannot recreate or grant; two concurrent valid HTTP requests with distinct company/admin inputs yield exactly one success and no orphan company/Identity data. Force late insert failure using existing test-only trigger to prove both owner transactions roll back, readiness remains available and a later valid request succeeds. Preserve prior IDN-01 invalid/missing/inactive/non-company/date/retired-type application-service tests, populated-root rejection, downstream authentication/authorization and default denial. Verify runtime OpenAPI contains exactly the two setup routes, no direct-ID or old command exposure. Verify configuration without setup secret still permits normal existing login and disables setup; test-only fixtures may call the internal initialization service but no external caller may. No invented frontend or packaged deployment proof. Mandatory exact-SHA HyFloAPI Build, zero failures/errors/skips and retained test/JaCoCo/SBOM/JAR evidence. Do not mark HTTP first-use accepted until actual test evidence passes. Next after registration acceptance executes this one task; no automatic subsequent selection.


### IDN-01-HTTP implementation — 2026-11-25

Status: IN PROGRESS — selected by owner Next. Registration baseline b666ad585cda96289f22253a322fa22d99a8ddd8, [HyFloAPI Build #60](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/45680452358) completed/success. Implementation replaces the command entry with the two registered setup routes; first-company Organization creation and existing Identity initialization share one transaction, configuration-backed secret and operator, no schema/dependency/permission expansion. Prior accepted IDN-01 business checks and downstream fixtures retained through the internal service. Added actual HTTP/MySQL scenario for readiness, denial, input validation, rollback of both owners, concurrent winners/losers, stored credentials and scoped permissions, normal login, OpenAPI and fresh context against the same validated database with changed installation authority. Missing setup configuration is exercised in existing authentication tests. This is source/test implementation evidence only; local Java 25/Docker runtime verification was not executed. Require exact implementation-SHA HyFloAPI Build and retained reports, zero failures/errors/skips, before acceptance. No subsequent stage selected; IDN-15 remains blocked. Preserve historical records.


### IDN-01-HTTP acceptance — 2026-11-25

Status: COMPLETED — exact implementation SHA d348c3a56452533e66e905f5e35950a9e80d4b5f, parent b666ad585cda96289f22253a322fa22d99a8ddd8, tree da545e7f4286268087971c2617385030e9270f1b; [HyFloAPI Build #61 attempt 1](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/45683057579), verify job 139448342171 success. Logs confirm Surefire 20/20 and Failsafe 15/15 methods (HyFloApiIT 11, IdentityAuthenticationIT 1, IdentityBootstrapIT 2, IdentityAuthorizationIT 1), zero failures/errors/skips. Required build, test/JaCoCo/SBOM and verified JAR upload steps succeeded; both exact-SHA artifacts listed and unexpired. Optional vulnerability scan skipped. Accept registered HTTP setup on isolated development MySQL, including prior company eligibility cases, first-company/admin atomic initialization, rejection of invalid secrets and populated roots, concurrent attempts, rollback of both owners, normal login/permissions, OpenAPI and restart with changed installation authority. The non-HTTP command is removed, existing 17 permissions and subsequent Identity contracts preserved. No frontend implementation, production deployment, network perimeter or industrial acceptance inferred. Preserve all historical IDN-01 and IDN-01-HTTP records.

### IDN-15 selection gate reconciliation — 2026-11-25

Status: BLOCKED — candidate only, not a registered executable task. The earlier recommendation of a non-HTTP capability-registration command conflicts with the owner's revised HTTP-first product direction if applied to subsequent browser operations. IDN-01-HTTP acceptance does not authorize ongoing global capability or role administration. On the accepted SHA, Action, ResourceType and Permission remain shared definitions; IdentityBootstrapService provisions the fixed 17 permissions only on empty roots; IdentitySetupService rejects populated roots; EffectiveAuthorizationService resolves GLOBAL permissions within the selected company only. No platform-wide authority exists. Do not reopen setup, reuse the installation secret, infer global authority from IDENTITY_ADMIN/company GLOBAL grants, or add CLI/SQL workarounds.

Recommended owner decision (proposal, not selected): an explicit protected HTTP capability reconciliation operation against a reviewed source-controlled manifest, additively and idempotently registering only implemented capability definitions. For this narrow operation, authorize a live authenticated active LOCAL HUMAN operator explicitly designated by immutable user ID in external deployment configuration (disabled when absent), independent of company grants; revalidate live session/account and designation before mutation, record persisted actor, reason, timestamp, correlation, manifest identifier/digest and inserted definitions atomically, serialize on the existing Identity root and fail closed on drift. No arbitrary code input, no implicit grants or role bundle changes, no reuse of setup credential, no automatic startup mutation. This would be a narrowly bounded platform maintenance authority, not general platform administrator privileges. Alternative: separately design a persistent platform-scoped authorization model and its initial provisioning before selecting reconciliation. Shared role definition administration remains a separate decision; preserve IDN-08 foreign-recipient delegation restrictions. Owner must explicitly select an authority model before registering IDN-15's exact envelope, including evidence storage and fresh-schema proof as applicable.

Only docs/ROADMAP.md is changed by this acceptance/gate record. Commit: `docs(identity): accept HTTP setup and record capability authority gate`. No new implementation, schema, seed, privilege or subsequent stage selected. Stop after publication and confirmation of applicable exact-SHA CI.


### IDN-15 owner decision — persistent platform authority (Option B), 2026-11-25

The owner explicitly selected Option B (persistent, database-managed platform-level authorization over HTTP), superseding the proposed configuration-designated operator and historical non-HTTP capability-registration proposal. Baseline main e8f1b4162ca0637db83b7e5252902bcefa5d979e, parent d348c3a56452533e66e905f5e35950a9e80d4b5f, tree f1db00cded7c8b3fd5bf8a49cdc4b0e3f94ee6de, [Build #62](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/45684637442) completed/success. This resolves the authority-model choice only; it does not yet authorize a particular initial privileged account, seed bundle or schema alteration. Keep the accepted HTTP setup and existing 17 company-scoped permissions intact until a separately registered amendment.

Source basis: AuthorizationScope requires a positive organizationUnitId for all existing types; GLOBAL is company-wide, not platform-wide. UserRoleGrant and GroupRoleGrant embed this contract; EffectiveAuthorizationService.matchesCompany and UserRoleGrantRepository company queries explicitly select GLOBAL and a company. Role is a globally shared bundle with no authority-level discriminator; Permission is a globally shared action/resource pair. Every User has immutable owningOrganizationUnitId; UserAdministrationService admits company-owned account lifecycle/credential/session mutations. SessionAuthenticationService resolves live LOCAL HUMAN or SERVICE sessions. A platform grant on an account that remains subject to company-admin credential resets or lifecycle mutations would create an indirect cross-company privilege escalation or denial-of-service path. No platform permission resolution or provisioning exists.

Platform authorization prerequisite (design proposal, not an executable envelope):
- Identity owns persistent platform authority. Preserve company GLOBAL and existing regional/resource scope semantics; no fake company ID, wildcard, nullable-company shortcut in existing grants, or inference from role name. Recommend dedicated platform-role grants with temporal validity, persisted grant/revoke actor and reasons, and a distinct authority-level role classification (or separate platform role bundle model if justified by the detailed mapping). Enforce disjoint platform/company grant and permission eligibility in both write and effective-resolution paths; existing company routes cannot create, delegate, revoke, or use platform grants. Keep IDN-08 foreign-recipient restriction intact. Platform grants are not automatic access to company engineering/OT data.
- Use live authenticated ACTIVE LOCAL HUMAN identities, explicit exact platform permission codes, deny-by-default, read/write transaction separation, locked live account/session/provider/grant/role/permission rechecks and durable mutation evidence. No group-derived platform authority, SERVICE platform authority, wildcard permissions, self-escalation, configuration-selected standing privileged account, CLI, direct SQL, or setup-secret reuse after initialization. Never put authoritative permissions solely in JWTs.
- Recommend first platform administrator as a distinct HUMAN account created atomically via the existing secured first-use HTTP setup, with separate credentials and only explicitly approved platform permissions; the company administrator retains its separate existing 17-permission grant. Both accounts may retain the required Organization owner reference without treating it as platform authority. A persisted platform-managed account boundary must prevent ordinary company administrators from resetting its credentials, changing its lifecycle, revoking its sessions, linking its employee, or otherwise taking control, including after platform grant expiry/revocation; enforce this in all applicable current write paths and future group/grant paths. No automatic platform privilege for existing company administrators. Alternative initial provisioning: one initial HUMAN account with explicitly separate platform and company grants and the same protected account boundary; this concentrates privilege and is less desirable. No silent conversion of populated schemas; existing accepted disposable-schema fixtures and fresh-schema setup remain the development basis. Require explicit policy for recovery/last effective platform administrator before admitting platform administration or revocation workflows.
- First implementation prerequisite must establish persistent platform authorization and explicitly authorized first-use provisioning with actual HTTP/MySQL tests, exact permission isolation (including same-JWT revocation and company-admin credential/lifecycle bypass denial), atomic setup rollback/concurrency, constraints and actor attribution. Physical model/table allocation, lock ordering, precise permissions, account management/recovery policy, complete file allowlist and commit message must be registered before source changes. Do not pre-create unused administration endpoints. Capability reconciliation remains a separate subsequent task: reviewed source manifest, additive/idempotent registration, no implicit grant/bundle changes, persisted actor/reason/time/correlation/manifest digest, atomic rollback and drift rejection.
- Remaining material owner decision: select first-use platform administrator provisioning (separate dedicated HUMAN account recommended, or same initial HUMAN account with two independent grants) and approve its protected account boundary and no automatic upgrade of existing company administrators. This is a privilege-provisioning decision, not a request to choose Option B again. Exact initial platform permissions and recovery/last-admin mutation policy must be bounded by the chosen prerequisite scope; role/grant administration beyond it remains separate.

IDN-15 remains BLOCKED on the platform-authority prerequisite; the model direction is APPROVED, initial privileged-account policy and implementation envelope are not yet approved/registered. No new live task ID, table identifier, schema, seed, source change or deployment authorized here. Only docs/ROADMAP.md append-only. Commit: `docs(identity): approve persistent platform authority direction`.


### Owner direction — runtime-configurable Identity and authorization, 2026-11-25

The owner challenged treating runtime administrative configuration as fixed implementation decisions and then selected Next. Preserve approved Option B (persistent platform authorization over HTTP), but supersede the prior requirement for another owner decision about two initial administrator accounts. HyFlo supplies mechanisms, supported application capability definitions and immutable safety/security invariants; authorized installers and runtime administrators configure users, role definitions, groups, permission associations, grant assignments and supported scopes. Do not require owner approval of each ordinary configuration choice or impose a fixed customer role hierarchy or number of administrators. A minimal trusted initial authority is a security prerequisite, not a customer role template. Stable implemented capability codes cannot be invented by a catalog edit, and a role label is never an authorization gate. Preserve existing accepted company behavior and history; no implicit privilege escalation or populated-schema conversion. Baseline 479e4c070a79131dbc86f055e5b2650066a7556b, tree 2b86dae89d8c454e7f393a60493a1f91cf2f06b6, parent e8f1b4162ca0637db83b7e5252902bcefa5d979e, [Build #63](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/45689338285) completed/success. IDN-15 remains a separate candidate behind the persistent authority prerequisite.

## IDN-PLATFORM-01 — Persistent platform authority and runtime role creation

Status: PLANNED — registered for next execution after registration CI. Dependencies: accepted IDN-01-HTTP, IDN-02/03, IDN-05–08, IDN-09–14; approved Option B and runtime configuration direction. One coherent prerequisite with an actual protected read and configuration mutation, not an empty infrastructure stage or a split of IDN-15. Registration commit: `docs(identity): register runtime-configurable platform authorization`. Implementation commit: `feat(identity): establish platform authorization and runtime role creation`.

- Identity owns both authorities. Preserve AuthorizationScope GLOBAL = company-wide, other existing scopes and required positive company IDs. Add immutable technical discriminator Role.platformRole (boolean F_04, default false through existing constructor, no renumbering; named platform factory or explicit constructor for true). Role code and label are data, never permission logic. A RolePermission link must agree with its role authority: reserve case-insensitive platform- resource namespace for platform capabilities; structural exact code = resource.action still required for effective permissions. Company effective read/write and delegation must explicitly reject platform roles and platform-namespaced permissions even if malformed/corrupt rows bypass domain constructors; UserRoleGrant/GroupRoleGrant reject platform role references. Existing shared catalog consultation can retain metadata visibility under current permissions; metadata never conveys platform privilege. Platform resolution accepts only structurally valid, explicitly implemented platform codes, never arbitrary database strings or a role name. No company grant confers platform authority, and platform grants confer no company/resource authority.
- New PlatformRoleGrant (T_10_01_20, next unused candidate following T_10_01_19). F_00 id; F_01 validFrom, F_02 validTo nullable, F_03 revokedAt nullable, F_04 reason, F_05 correlationId, F_06 revocationReason nullable, F_07 revocationCorrelationId nullable; F_08 user (FK_01), F_09 role (FK_02), F_10 grantedBy (FK_03), F_11 revokedBy nullable (FK_04); A_01 version last. Required positive persisted actors/recipient and platform role, HUMAN recipient, half-open validity and revocation evidence; no delete. Initial setup grant may be indefinite; no public runtime grant/revoke endpoint yet. Distinct PlatformRoleGrantRepository, corresponding PlatformRoleGrantService for initialization-only grant provisioning, and PlatformAuthorizationService for exact permission gates. Current architecture inventory and accepted fc18ccd/d08eaa6 snapshots stop at T_10_01_19; current default-branch code and commit-message searches returned no T_10_01_20/21 matches, and historical 6763b5d Identity namespace tree contains only User. Recheck applicable historical mappings before implementation, do not claim exhaustive history search. Reserve T_10_01_20 and T_10_01_21 in the architecture inventory with explicit names, fields and FKs, no Flyway or production migration.
- First-use HTTP: continue accepting the existing company and initial HUMAN account inputs; permit optional initialPlatformRoleCode and initialPlatformRoleName, validated against Role's existing lengths, nonblank bounded stable code and label, no collision with company seed role. Defaults are technical bootstrap suggestions (INITIAL_PLATFORM_ADMIN / Initial platform administrator), not mandatory role names. Create one initial HUMAN chosen by installer with existing separate company grant (17 existing permissions retained) and a separate platform grant. Only the two additional implemented platform permissions platform-role.read and platform-role.create, exact stored resource/action definitions, are seeded and linked to that initial platform role. No arbitrary initial privilege input or second account requirement. Persist initial grant actor as existing disabled SERVICE attribution user, reason with operator reference, timestamp and correlation. No existing initialized company admin is upgraded automatically. Reuse the accepted setup secret and fresh-root checks; extend the actual HTTP orchestration transaction to create both grants atomically; rollback all Organization/Identity roots on failure. Preserve the internal existing company-only initialization operation solely for synthetic accepted downstream fixtures, with no HTTP route for it; the real setup must use the platform-enabled path. No additional standing deployment credential, no re-opening setup.
- Protected account boundary without renumbering User: any account having a persisted PlatformRoleGrant history (including expired/revoked) is platform-managed for company mutation purposes. Company account lifecycle, credential initialize/reset, administrative session revoke, employee link/unlink and company grant assign/revoke must deny uniformly after authority and target User lock but before mutation; use existence lookup on the platform grant repository, never merely current effective permission. Serialize future promotion/grant changes on the same target User lock; platform grant rows are not deletable through any admitted path. Existing own password change/logout remain available. No platform account management endpoint in this prerequisite; future platform-managed account provisioning/transfer, last-admin continuity, grant assignment/revocation and recovery must enforce deterministic anti-escalation and traceability, not fixed runtime account identities. Existing account ownership reference remains distinct. No group-derived platform authority or SERVICE platform authority in this slice.
- PlatformAuthorizationService read gate: exact authenticated CurrentIdentity matching SecurityContext and live eligible ACTIVE LOCAL HUMAN session, persisted direct current platform grants to enabled platform roles, exact implemented permission and actual role-permission link; REPEATABLE_READ read with the catalog query in same transaction. Write gate MANDATORY inside READ_COMMITTED caller: lock actor User, LoginSession and LOCAL provider using existing repository locking contracts, then platform grant/role rows and role-permission/permission/action/resource rows in the existing order; recheck live identity, session and effective grant/permission after locks and before mutation/evidence. Fail closed on missing, wrong authority, retired roles, malformed codes or stale sessions. No cached grants, company selector or fallback to GLOBAL. PlatformRoleGrantRepository supplies bounded actor-specific candidate lookup and pessimistic read lock for mutation plus existence-by-recipient history lookup. No platform authority assumed from bootstrap username or role code.
- Actual HTTP runtime configuration: GET /v1/platform/roles?afterId=... requires exact platform-role.read; bounded ascending ID keyset max 100, lists shared role definitions (platformRole discriminator included), id/code/displayName/enabled, no user/grant data or counts, empty page 200. POST /v1/platform/roles requires exact platform-role.create; JSON {code,displayName,platformRole,reason}, explicit required scope flag, bounded nonblank values, stable caller-chosen code (ASCII letters/digits/underscore/hyphen, 1–64), label <=120, reason <=255; create an enabled empty role for either authority chosen by caller, return 201 with explicit role DTO and no-store. No implicit permission link, grant, privilege or handler creation. Duplicate code generic 409 including database uniqueness conflict; safe 400/401/403/503; authorize before role lookup/disclosure; exact two authenticated routes only. This delivers real runtime role definition creation; role rename/retire, permission associations and grant assignments are separate following workflows, not claimed here.
- RoleDefinitionEvent (T_10_01_21): immutable CREATED evidence, F_00 id; F_01 eventCode, F_02 occurredAt, F_03 correlationId, F_04 reason, F_05 roleCode, F_06 displayName, F_07 platformRole; F_08 role FK_01, F_09 performedBy User FK_02. Validate persisted actor, target and snapshot agreement; RoleDefinitionEventService records event in same transaction, no history export or raw secrets. PlatformRoleAdministrationService coordinates explicit list/create, write gate and audit. Reuse RoleRepository save and bounded page. No generic CRUD. Runtime role creation is independently configurable but does not establish effective authority until supported permission/grant workflows are selected.
- Exact create:
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/domain/model/PlatformRoleGrant.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/domain/model/RoleDefinitionEvent.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/infrastructure/persistence/repository/PlatformRoleGrantRepository.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/infrastructure/persistence/repository/RoleDefinitionEventRepository.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/application/service/PlatformRoleGrantService.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/application/service/PlatformAuthorizationService.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/application/service/RoleDefinitionEventService.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/application/service/PlatformRoleAdministrationService.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/api/controller/PlatformRoleController.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/api/request/CreatePlatformRoleRequest.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/api/response/PlatformRoleResponse.java`
- Exact update:
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/domain/model/Role.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/domain/model/Permission.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/domain/model/RolePermission.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/domain/model/UserRoleGrant.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/domain/model/GroupRoleGrant.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/application/service/EffectiveAuthorizationService.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/application/service/UserAdministrationService.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/application/service/IdentityBootstrapService.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/application/service/IdentitySetupService.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/api/controller/IdentitySetupController.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/api/request/IdentitySetupRequest.java`
- `src/main/java/dz/sh/hyflo/platform/security/IdentitySecurityConfiguration.java`
- `src/test/java/dz/sh/hyflo/HyFloApiIT.java`
- `src/test/java/dz/sh/hyflo/HyFloApiTest.java`
- `src/test/java/dz/sh/hyflo/IdentityAuthorizationTest.java`
- `src/test/java/dz/sh/hyflo/IdentityBootstrapIT.java`
- `src/test/java/dz/sh/hyflo/IdentityAuthorizationIT.java`
- `README.md`
- `docs/ARCHITECTURE.md`
- `docs/MODULES.md`
- `docs/ROADMAP.md` (implementation evidence append only)
- Delete none. Registration changes docs/ROADMAP.md only. No dependency/workflow change, external identity, production migration, frontend or unrelated module. Exact scope 11 creates / 21 updates / 0 deletes; use owner source conventions and preserve 39 existing entity mappings except Role.F_04, add precisely two entities/repositories/services, adjust reflection assertions to 41 and narrow workflow service exceptions. Historical acceptance remains append-only. Engineering choices: single initial trusted HUMAN with two separately scoped grants, configurable initial platform role code/label, technical namespace and disjoint role scope, permanent protection of platform grant history, actual bounded role creation workflow and two exact supported new permissions. These choices establish mechanisms, not customer role assignments.
- Acceptance: retain >=20 unit and >=15 actual MySQL integration methods, zero failures/errors/skips, mandatory exact-SHA Build and retained evidence. Extend actual first-use HTTP scenario with default and installer-defined role values, no second account, exact original 17 company permissions and exactly two additional platform definitions, platform grant evidence, atomic rollback on late platform grant failure and concurrent first-use behavior, no implicit grant/permission on newly created role, normal login/restart and disabled setup behavior. Prove exact runtime GET/POST role APIs with both caller-defined scope types, validation, paging/order/empty tail, generic duplicate conflict including race, immutable role creation evidence and forced event failure rollback. Exercise anonymous/invalid JWT, company-only actor denial, live same-JWT platform grant/permission revocation and role retirement (synthetic test-only changes), malformed/prefix/case mismatches and invalid cross-authority role/permission associations; prove platform-only actor cannot access company APIs without separately assigned company grants and company roles cannot confer platform authority even for injected malformed links. Preserve accepted foreign delegation and all prior HTTP authorization assertions; exercise company-only administrator attempted lifecycle, credential, administrative session, employee and company grant writes against protected platform-managed account including after grant revocation, before any side effect. Verify actual named physical constraints and JPA/readback, old entity/test counts plus exact additions, runtime OpenAPI and default denial of non-admitted routes. No skipped DB proof, no fabricated deployment or recovery acceptance.
- Following sequence (candidates, not executed): IDN-15 controlled HTTP reconciliation of reviewed implemented capabilities with exact platform authority, immutable evidence and additive/idempotent drift checks; runtime role permission association/removal, rename/retirement; platform-managed user provisioning and platform grant assignment/revocation with last-effective-admin and recovery safeguards; runtime groups/membership and resource-scoped authorization through owner contracts. Select/register each bounded workflow in canonical roadmap; do not ask the owner to predefine customer role names, memberships, assignment counts or organizational hierarchy. Existing 17 company permission definitions are accepted implemented capability contracts, not a final customer role template. Full dynamic Identity configuration remains incomplete until those workflows are delivered. IDN-15 remains blocked until this prerequisite passes; no further policy decision requested for ordinary role configuration.


### IDN-PLATFORM-01 implementation — 2026-11-25

Status: IN PROGRESS — selected by owner Next. Registration baseline da91c84bb00348f181d2d4959192a33f7ee8ff73, [Build #64](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/45698227131) completed/success. Rechecked current tree and historical accepted architecture snapshots d08eaa65/fc18ccd: no T_10_01_20/21 allocated there; current registration's earlier source/commit search and historical 6763b5d identity tree evidence preserved (not exhaustive history audit). Implemented exact registered files: independent platform grant, role discriminator and event evidence, two HTTP role definition operations, separate read/write authorization gates, protected target history boundary and fresh setup with configurable platform role. Existing 17 company capability definitions and internal synthetic company-only fixture initialization retained. Added actual HTTP/MySQL setup and role configuration scenario, late cross-owner rollback, uniqueness race, empty roles, bounded page, event rollback/evidence, corrupt cross-authority link/role injection, same-token authority changes, protected account mutation probes after revocation and named JPA physical constraints. Candidate grant query bounded at 1001, deny above 1000. No local Java 25/Docker execution; exact-SHA mandatory CI must validate source compilation, runtime schema, tests and OpenAPI. Status remains IN PROGRESS pending evidence; IDN-15 remains blocked and unselected. No production migration, frontend, recovery workflow or deployment.


### Owner-approved development governance — business configurability and simplicity, 2026-11-25

The owner approved the permanent rule recorded in AGENTS.md: business-configurable runtime mechanisms, simplicity first (KISS/YAGNI/DRY), functional completeness before nonessential optimization, and minimum justified complexity. Essential security, authorization, safety, transaction/concurrency correctness, data integrity, traceability and acceptance remain mandatory during functional development. Ordinary customer configuration is not a source-code approval decision. This applies to future task envelopes and scoped corrective work; no automatic redesign, task renumbering, change to accepted behavior, or deferral of necessary safeguards. Functional development and integration precede measured optimization and separately authorized production preparation; this is a sequencing principle, not a new executable phase register.

Governance-only owner approval; exact scope: update AGENTS.md and append this record to docs/ROADMAP.md, no creates/deletes or runtime changes. Commit: `docs(governance): prioritize runtime business configuration and simplicity`. Baseline e781c45bccf918e1e345e51795e6c425fcaeffdf, parent da91c84bb00348f181d2d4959192a33f7ee8ff73, tree 75efdb936c98ee4b48365ba2cba2f8d20538b2a7. [Build #65](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/45701203797) completed/failure: 22 unit tests, 3 errors (Mockito UnfinishedStubbing in IdentityAuthorizationTest), no MySQL integration execution. IDN-PLATFORM-01 remains IN PROGRESS, acceptance blocked; IDN-15 remains blocked. This explicit governance approval is not a Fail repair or task advancement. Any CI on the documentation commit does not erase the failed implementation evidence. Next execution must repair the responsible failure and establish exact corrective-SHA acceptance before selecting subsequent work.


### IDN-PLATFORM-01 corrective execution — Builds #65 and #66, 2026-11-25

Status: IN PROGRESS — owner requested Next; no successor eligible until failed current stage is repaired. Baseline 283057d12321ed3e31dcc90c3ad4fb5bd878742d, parent e781c45bccf918e1e345e51795e6c425fcaeffdf, tree 3341b88311d139a5506debad4ad60e8fa672df18. [Build #66](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/45703071664), verify job 139517916304, completed/failure, repeats Build #65: compilation succeeded; Surefire 22 methods, 0 failures, 3 errors, 0 skips; Failsafe/MySQL not reached. Logs show Mockito UnfinishedStubbingException in IdentityAuthorizationTest.link (line 208) via RolePermission constructor calling mocked Role.isPlatformRole while outer when(...).thenReturn(...) is unfinished (lines 110, 152, 196).

Corrective envelope (within registered task, no separate feature or approval): update only src/test/java/dz/sh/hyflo/IdentityAuthorizationTest.java and docs/ROADMAP.md (append only); create/delete none. Evaluate each real RolePermission fixture list before starting Mockito stubbing, using doReturn(list).when(links).findForRoles(...) for the four affected declarations. Preserve constructor authority validation, all assertions, grant fixtures, production behavior and all CI checks. Minimum necessary test correction; no runtime configuration change, optimization or refactor. Commit: `fix(identity): avoid nested Mockito authorization stubbing`. Acceptance: exact corrective SHA HyFloAPI Build success, all 22 unit methods and all registered actual MySQL IT methods (at least 15) with zero failures/errors/skips, retained reports, JaCoCo, SBOM and JAR; original IDN-PLATFORM-01 acceptance criteria remain unchanged. Local Java 25/MySQL execution not performed; no claim of pass. IDN-15 remains blocked. Publish once and confirm CI startup, then stop.


### IDN-PLATFORM-01 acceptance — 2026-11-25

Status: COMPLETED — exact corrective SHA c94edee83f12d0209075a20e23d7aa033f57d173, parent 283057d12321ed3e31dcc90c3ad4fb5bd878742d, tree 695789d98be08789aabca48acd6c2bc94424194f. [HyFloAPI Build #67 attempt 1](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/45703749050), verify job 139520244876, completed/success. Logs: Surefire 22/22 (HyFloApiTest 11, IdentityAuthorizationTest 5, IdentityAuthenticationTest 6); Failsafe 16/16 (HyFloApiIT 11, IdentityAuthenticationIT 1, IdentityAuthorizationIT 1, IdentityBootstrapIT 3), zero failures/errors/skips. Mandatory build, report/JaCoCo/SBOM evidence and verified JAR upload steps succeeded; exact-SHA verification and JAR artifacts listed unexpired. Optional vulnerability scan skipped. Accepted registered development scope: separate persistent platform authority, protected account history, HTTP first-use and role definition creation on isolated MySQL. No operational acceptance, production migration, frontend, general role/grant administration or recovery claimed. Preserve failures #65/#66 and their corrective history.

## IDN-15 — Controlled HTTP registration of supported capabilities (W20/W21/W22)

Status: PLANNED — registered for next execution after registration CI. Supersedes the historical non-HTTP selection proposal; owner approved Option B and runtime configuration/simplicity governance. Dependencies: completed IDN-01-HTTP, IDN-03, IDN-08/09/14 and IDN-PLATFORM-01. Registration baseline c94edee83f12d0209075a20e23d7aa033f57d173; Build #67 success as recorded above. Registration commit: `docs(identity): accept platform authority and register capability reconciliation`. Implementation commit: `feat(identity): reconcile supported capabilities through HTTP`.

Business mechanism and simplicity: authorized runtime administrator explicitly invokes synchronization of executable capability definitions supplied by the application, through HTTP. No customer role names, role hierarchies, permissions assigned to roles, or account assignments are prescribed by the reconciliation. Action, ResourceType, Permission remain existing Identity-owned entities. Reuse existing Spring Data/JPA repositories and authorization mechanism; one small static Java manifest, one transactional reconciliation service, one endpoint, one immutable operation event. No plugin framework, reflection scanner, configurable executable handlers, arbitrary catalog CRUD, per-definition event entities, automatic startup reconciliation, new distributed infrastructure or optimization. Runtime business role composition remains a subsequent workflow; a database entry alone cannot implement a business operation.

- Manifest: one source-controlled CapabilityManifest in Identity application/service, with immutable entries for resourceCode/actionCode/permissionCode and canonical labels; deterministic ordering and unique exact resource/action pair and permission code, lowercase ASCII code parts, existing length bounds, code = resource + "." + action. Use a stable manifest identifier and SHA-256 of UTF-8 canonical ordered entries (explicit separators, newline and fixed field order; include codes and labels). Current manifest covers exactly the existing 17 company capabilities and platform-role.read, platform-role.create, plus the new executable platform-capability.reconcile. Match the accepted bootstrap labels byte-for-byte, including "Platform role" and existing generated company labels. No unsupported future entry or caller-supplied manifest. Future code changes extend the reviewed manifest as part of their actual workflow. Fresh bootstrap consumes the same definitions, with explicit initial role permission subsets independent of manifest growth. Preserve internal synthetic company-only fixture initialization with exactly 17 definitions/links. For actual fresh HTTP setup explicitly add only platform-capability.reconcile to the initial platform role (now three platform permissions, 17 company permissions unchanged); this is necessary first-use authority for the new endpoint, not a business role template or an automatic grant on reconciliation. Existing initialized accounts are not upgraded or automatically granted the new permission. Older populated development schemas without that permission/grant cannot use this endpoint; fresh disposable schema is the supported development path, and controlled upgrade/provisioning remains a separately selected prerequisite for future non-disposable installations. Never reopen setup or use CLI/SQL/config-designated operators to bypass it.
- HTTP: POST /v1/platform/capabilities/reconcile; authenticated CurrentIdentity, required exact platform-capability.reconcile, JSON body {reason} (nonblank <=255). No company selector, operator identity, permission codes, manifest data or grant input from caller. 200/no-store response {manifestId,manifestDigest,insertedActionCodes,insertedResourceTypeCodes,insertedPermissionCodes}; arrays sorted, empty for no change. Generic 400/401/403/409 drift/503 storage errors, no internal database details or protected existence before permission. Reject unregistered paths/methods. Extend the existing platform permission allowlist with the exact new implemented code. No fallback from platform-role.create or company GLOBAL authority.
- Transaction: READ_COMMITTED; reuse live actor/session/provider/grant/role/link write gate, adding an exclusive LOCAL provider lock variant for this reconciliation operation only, acquired in the same actor -> session -> provider -> grant/role -> role-permission lock order, no shared-to-exclusive lock upgrade. Existing provider read locks and other authorization workflows stay intact. Serialize capability reconciliation across administrators on the existing LOCAL provider row, validate current authority before catalog access and again before final operation evidence; keep locks through commit. Use the existing unique code/pair constraints. For each manifest definition query by case-normalized code returning candidates (exact Java equality and canonical label required, reject ambiguous/mismatched results regardless of collation); check both permission code and resource/action ID pair, exact relation/code agreement. Reuse exact matching definitions, insert only missing manifest rows, never overwrite/delete/retire or alter role associations/grants. Drift anywhere aborts the entire transaction, including any prior inserts. Unrelated catalog rows are not deleted or adopted; no arbitrary caller additions. No need for a new serialization entity or background job. Future catalog writers must use the same serialization protocol.
- Immutable CapabilityReconciliationEvent (T_10_01_22, next candidate following T_10_01_21): F_00 id; F_01 occurredAt; F_02 correlationId (36); F_03 reason (255); F_04 manifestId (120); F_05 manifestDigest (64 lower-hex); F_06 insertedActionCodes; F_07 insertedResourceTypeCodes; F_08 insertedPermissionCodes (each non-null bounded canonical sorted newline-delimited text, empty string when none, length 8192; code validation excludes newline); F_09 performedBy User FK_01, non-null, immutable. Persist exactly one event per successful call including no-op, with persisted authenticated actor, validated bounded snapshot and UTC instant, in the same transaction as inserts. No history endpoint or extra event per definition. Recheck historical allocations before source changes: current recursive tree has no CapabilityReconciliation/Registration/Manifest files, current code and commit-message T_10_01_22 searches returned no matches, accepted historical d08eaa65/fc18ccd architecture inventories end at T_10_01_19. These are limited checks, not exhaustive history proof. Reserve exact named physical mapping in architecture inventory; no renumbering existing entities, Flyway or production migration.
- Exact create:
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/application/service/CapabilityManifest.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/domain/model/CapabilityReconciliationEvent.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/infrastructure/persistence/repository/CapabilityReconciliationEventRepository.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/application/service/CapabilityReconciliationEventService.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/application/service/CapabilityReconciliationService.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/api/controller/CapabilityReconciliationController.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/api/request/CapabilityReconciliationRequest.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/api/response/CapabilityReconciliationResponse.java`
- Exact update:
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/application/service/IdentityBootstrapService.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/application/service/PlatformAuthorizationService.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/infrastructure/persistence/repository/IdentityProviderRepository.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/infrastructure/persistence/repository/ActionRepository.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/infrastructure/persistence/repository/ResourceTypeRepository.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/infrastructure/persistence/repository/PermissionRepository.java`
- `src/main/java/dz/sh/hyflo/platform/security/IdentitySecurityConfiguration.java`
- `src/test/java/dz/sh/hyflo/HyFloApiIT.java`
- `src/test/java/dz/sh/hyflo/IdentityBootstrapIT.java`
- `README.md`
- `docs/ARCHITECTURE.md`
- `docs/MODULES.md`
- `docs/ROADMAP.md` (implementation evidence append only)
- Delete none. Exact implementation scope 8 creates / 13 updates / 0 deletes. Registration updates docs/ROADMAP.md only. Preserve existing 41 entity mappings and all accepted company and platform behavior; add one entity, repository, event service and precise named FK, update reflection inventory to 42 entities and event service method expectation. No new dependencies or workflow changes.
- Acceptance: preserve all 22 unit and 16 actual MySQL integration methods, add a focused real HTTP/MySQL reconciliation scenario (>=17 IT methods), zero failures/errors/skips. Prove fresh initialization consumes reviewed manifest with exact 17 company/3 platform initial permissions and user-configurable platform role, no new implicit links on reconciliation. Test first normal call/no-op and repeated call stable manifest identifier/digest, actual missing supported definitions restored in synthetic fixture without adding grants/links (remove only fixture links/dependencies as required, never the reconciliation authority), action/resource reuse, exact inserted arrays, unique pairs, unrelated synthetic definition unchanged, no-op evidence; two concurrent authorized requests for same missing definitions yield one inserting and one no-op, no duplicates, both attributed. Synthetic drift probes for case/code/pair/label mismatch and late event insert failure prove full rollback of earlier inserts, no misleading success event. Deny anonymous, invalid/stale JWT, company-only actor, platform role without exact permission, and same-token revoked permission/grant; no protected definitions exposed. Check malformed reason/body, non-admitted methods, no-store/safe errors, runtime OpenAPI, persisted actor/digest/reason/correlation/time and exact named physical columns/FK, actual old regression tests and fresh schema. Existing permission removal/revocation probes remain test-only. No new production handlers or synthetic capabilities registered by production manifest. Mandatory exact-SHA Build, retained reports, JaCoCo, SBOM and JAR before acceptance. No extra optimization or production qualification claimed.
- Following candidate: runtime role-permission association/removal and role lifecycle, using the registered supported definitions and separate exact authority, preserving IDN-08 foreign-recipient restrictions and no privilege escalation. Platform grant/account administration, group workflows, resource-owner authorization, security history and upgrade/recovery remain separate scopes. No subsequent task selected or implemented here.


### IDN-15 implementation — 2026-11-25

Status: IN PROGRESS — owner Next selected the registered envelope. Baseline bb6367de0603308f21b237d36fe96e5292d322e9, parent c94edee83f12d0209075a20e23d7aa033f57d173, tree 32d71c1761ebaaef0e77ea0b90e98b80128f6013; [Build #68](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/45704887224) completed/success. Rechecked current code and commit-message search for T_10_01_22 and accepted historical d08eaa65/fc18ccd architecture snapshots: no conflicting allocation found within these limited checks. Implemented the registered 20 exact executable definitions in one immutable manifest, bootstrap explicit 17/3 grant subsets, one secured POST reconciliation route, existing repository lookups and exclusive LOCAL provider serialization, exact code/label/pair drift detection, additive-only insertion, live recheck and immutable same-transaction evidence. Snapshot columns F_06–F_08 use TEXT with domain 8192-character bounds to avoid oversized utf8mb4 VARCHAR rows. No existing account upgrade, no implicit links/grants, no new customer role hierarchy or nonessential optimization. Extended existing actual HTTP/MySQL tests with fresh setup, no-op/stable digest, missing definitions, reuse, unrelated data preservation, two distinct authorized actors racing, case/code/pair/label drift, late event failure rollback, unauthorized/revoked/stale actor denial, named physical schema and OpenAPI assertions. Existing tests retained. No local Java 25/MySQL execution; compilation, database/runtime acceptance and artifacts remain dependent on exact-SHA CI. No production migration or deployment. Following candidate remains runtime role-permission association/removal and role lifecycle, not selected.


### IDN-15 acceptance — 2026-11-25

Status: COMPLETED — exact implementation SHA 058b5fc9d7dc972a269aba4e235523d84c758737, parent bb6367de0603308f21b237d36fe96e5292d322e9, tree 0f5b70651b6abb27dc9296dcaf5364523ceb41ca. [HyFloAPI Build #69 attempt 1](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/45707753312), verify job 139533974715 completed/success. Surefire 22/22 (IdentityAuthorizationTest 5, HyFloApiTest 11, IdentityAuthenticationTest 6); Failsafe 17/17 (HyFloApiIT 11, IdentityAuthenticationIT 1, IdentityBootstrapIT 4, IdentityAuthorizationIT 1); zero failures/errors/skips. Mandatory build, test/JaCoCo/SBOM evidence and verified JAR upload succeeded; exact-SHA verification and JAR artifacts listed unexpired. Optional security scan skipped. W20/W21/W22 accepted for protected consultation and controlled registration of supported application definitions, not arbitrary handler creation or label editing. Accepted development scope only; no existing-account upgrade, production migration, recovery or deployment acceptance.

## IDN-16 — Runtime role-permission management (W24/W25)

Status: PLANNED — registered for next execution after registration CI. Dependencies: accepted IDN-08, IDN-09, IDN-PLATFORM-01, IDN-15. Baseline 058b5fc9d7dc972a269aba4e235523d84c758737, Build #69 success above. Original design IDN-07 residual W24/W25; new sequential live IDN-16, not a split of a registered implementation. Registration commit: `docs(identity): accept capability registration and register role composition`. Implementation commit: `feat(identity): manage role permissions through HTTP`.

Business mechanism: authorized platform administrators select a runtime-defined role and supported persisted permissions, inspect the catalog and existing bundle, and add/remove a single association. Role names, bundle contents and assignment choices are business data. Reuse Role, Permission, RolePermission, existing role administration service, repository and platform authorization, plus existing immutable RoleDefinitionEvent extended for permission changes. No new entity/table, role template, group or grant creation, bulk operation, generic CRUD, new service layer or optimization. Role rename/retirement (W23/W26 residual) remains a separate subsequent candidate; platform account/grant administration and recovery remain unselected.

- Exact HTTP operations under /v1/platform: GET /permissions?afterId=0 requires platform-permission.read; GET /roles/{roleId}/permissions?afterId=0 requires both platform-role.read and platform-permission.read; POST /roles/{roleId}/permissions/{permissionId}/associate requires platform-role-permission.associate; POST /roles/{roleId}/permissions/{permissionId}/remove requires platform-role-permission.remove. All bearer-only, current principal, no company selector. Read bounded ascending-ID pages max 100, positive target IDs, nonnegative cursor, same transaction as auth, explicit PlatformPermissionResponse {id,code,displayName,actionCode,resourceTypeCode,platformPermission,supported}. Include stored definitions with accurate supported flag (exact manifest code/pair and canonical labels), not only supported rows, so malformed/unsupported rows are visible for diagnosis but cannot be associated. Unknown role in bundle query returns generic 403 after authorization; empty existing bundle 200. Mutation body {reason} nonblank <=255, positive IDs, success 204/no-store, safe 400/401/403/409/503; unknown/unauthorized target generic 403, duplicate/missing link or invalid role state generic 409, no protected existence before operation permission. No caller actor or arbitrary code/handler input; no blanket route allowlist.
- Manifest version hyflo-identity-capabilities-v2 adds only those three executable codes to prior 20, retaining exact previous definitions/labels. Add three constants to PlatformAuthorizationService implemented set and explicit INITIAL_PLATFORM_PERMISSIONS (fresh HTTP setup now 17 company/6 platform, total 23). Preserve 17 company-only synthetic fixture definitions and accepted prior setup/grant behavior. Reconciliation remains additive only, no automatic grant. Existing populated installations lacking new permission links cannot use new operations; supported disposable fresh-schema development path remains, controlled upgrade/provisioning not solved here. No CLI/SQL/setup-secret bypass.
- Mutation transaction READ_COMMITTED: extend existing exclusive LOCAL provider write gate into a narrowly named catalog-write gate accepting only implemented capability-reconciliation/role-permission mutation codes; preserve existing reconciliation wrapper and noncatalog shared provider behavior. Acquire actor User -> LoginSession -> exclusive LOCAL provider -> actor grant/role/link locks, no shared-to-exclusive upgrade. All current company grant writes take shared LOCAL provider lock before reading/assigning role bundles; exclusive lock serializes composition against those writes and reconciliation. After authority, read/lock target role and selected permission/link, check invariants, recheck live exact actor authority immediately before mutation and event; hold locks through commit. No extra locking infrastructure. All future grant/group/catalog writers must participate in same lock protocol. Reuse existing unique role/permission pair, remove only the link (not definitions or grants); no blind delete.
- Domain/invariants: enabled role only, matching platform/company authority for association; permission must exactly match current manifest code, resource/action pair and canonical labels, not merely structurally valid; no arbitrary new executable codes, no implicit user/group grants. Allow removal of an existing unsupported/malformed link on eligible target role as remediation, but never use malformed definition to authorize; event must identify the actual persistent permission. To prevent indirect self-escalation, reject association if caller has any non-ended direct company grant to target role (including future start; validTo/revokedAt null or > now); reject additions to a company role with any non-ended group grant until group administration/inheritance policies exist. Preserve IDN-08: for a company role with a non-ended foreign-recipient direct grant (recipient owningOrganizationUnitId differs from grant scope organizationUnitId), association is allowed only if the entire resulting bundle contains exact supported catalog-only codes identity-catalog.read, role.read, permission.read. This covers future grants and all recorded scopes conservatively, no dependency on recipient current login/status. Use simple existence queries on UserRoleGrantRepository/GroupRoleGrantRepository, protected by exclusive provider lock; no per-recipient locks or scans needed. Keep IDN-08 existing assignment checks unchanged. Remove reduces authority; do not mutate grants or restore permissions implicitly. No global role modification via company authority.
- Interim platform privilege safety: platform roles with any non-ended direct PlatformRoleGrant (including future start) cannot have links added or removed through this slice; unassigned/ended-only platform roles can be composed. This is a conservative temporary guard against self-escalation and loss of administrative continuity, independent of role names or configured number of admins. No runtime platform grant assignment/recovery yet, so the active initial platform role's bundle is not editable through these operations. Full live platform role composition with last-effective-admin/recovery safeguards requires the subsequent platform grant/account management workflow; explicitly do not claim complete W24/W25 across assigned platform roles. Do not make a permanent reserved role or hardcoded customer role. Company role composition is available under above anti-escalation/foreign restrictions. Company administrators may lose a removed permission immediately; platform authority does not automatically supply company business data access. Restore via another appropriately authorized actor where allowed; no hidden recovery.
- Audit: reuse RoleDefinitionEvent T_10_01_21 existing immutable role snapshot, eventCode CREATED retained; add PERMISSION_ASSOCIATED and PERMISSION_REMOVED with required persistent Permission reference, append nullable F_10 permission association FK_03 to existing entity (old CREATED rows null, no renumbering or new table). Constructor/factory validates persisted actor/role/permission, event type and reason/correlation/time; CREATED requires null permission; mutation snapshots reference immutable permission code via FK and stable role fields; removal retains referenced Permission (definitions never deleted by runtime). RoleDefinitionEventService adds one explicit recordPermissionChange method with MANDATORY transaction, same transaction as link insert/delete. No history export or duplicate event per operation. Update architecture inventory and exact physical test incl nullable FK, preserve existing 42 entities. No production migration or Flyway.
- Exact create:
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/api/controller/PlatformRolePermissionController.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/api/request/RolePermissionChangeRequest.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/api/response/PlatformPermissionResponse.java`
- Exact update:
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/domain/model/RoleDefinitionEvent.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/application/service/RoleDefinitionEventService.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/application/service/PlatformRoleAdministrationService.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/application/service/PlatformAuthorizationService.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/application/service/CapabilityManifest.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/application/service/IdentityBootstrapService.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/infrastructure/persistence/repository/RoleRepository.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/infrastructure/persistence/repository/PermissionRepository.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/infrastructure/persistence/repository/RolePermissionRepository.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/infrastructure/persistence/repository/UserRoleGrantRepository.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/infrastructure/persistence/repository/PlatformRoleGrantRepository.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/infrastructure/persistence/repository/GroupRoleGrantRepository.java`
- `src/main/java/dz/sh/hyflo/platform/security/IdentitySecurityConfiguration.java`
- `src/test/java/dz/sh/hyflo/HyFloApiIT.java`
- `src/test/java/dz/sh/hyflo/IdentityBootstrapIT.java`
- `README.md`
- `docs/ARCHITECTURE.md`
- `docs/MODULES.md`
- `docs/ROADMAP.md` (implementation evidence append only)
- Delete none. Exact scope 3 creates / 19 updates / 0 deletes. Registration updates docs/ROADMAP.md only. No dependency/workflow change, new table allocation, or unrelated module. Existing schema mapping preserved except RoleDefinitionEvent nullable F_10/FK_03. Reuse existing domain RolePermission authority constructor, no unrestricted entity mutation. Repository addition for bounded catalog reads and exact link lookup/delete, explicit role/permission lookup, non-ended grant existence checks; do not add generic CRUD. Existing event reflection test adjusted only for added recordPermissionChange method.
- Acceptance: retain all 22 unit and 17 actual MySQL IT methods, add one focused actual HTTP/MySQL role composition scenario (>=18 IT methods). Update previous exact manifest v1/count/setup/OpenAPI assertions only for intentional v2 additions (17/6, 23 supported plus one unrelated fixture =24), retain all prior reconciliation/authority/rollback assertions. Prove both role types on empty bundles, role naming independent, supported catalog paging and exact projection, duplicate/missing conflict, no implicit grant, cross-authority and unsupported/malformed add denial, eligible removal with persisted evidence, rollback on forced event insert failure for both insert/delete, concurrent duplicate add/remove one 204/one 409 and one event, live same JWT gains/loses supported company permission through a different actor's configured bundle, unaffected unrelated grants/roles, denied own-role addition, non-ended future/foreign grant and catalog-only additions, expired/revoked grant behavior, group grant guard, assigned platform role guard including future grant, authorized unassigned platform role editing. Test company grant assignment versus concurrent unsafe bundle expansion: after both outcomes no foreign recipient has noncatalog authority; prove actual provider lock serialization and preserve prior IDN-08 behavior. Deny anonymous/invalid/stale JWT, company-only actor, missing exact read/write permissions and same-JWT revocation, safe errors/no-store, malformed input/non-admitted method and runtime OpenAPI. Verify old CREATED evidence unchanged/null F_10, exact new event code/actor/role/permission/reason/time/correlation and named nullable FK, no events on rejected operation. Mandatory exact-SHA Build with zero failures/errors/skips, retained test/JaCoCo/SBOM/JAR; no operational or production qualification. Next candidates after acceptance: role rename/retirement (W23/W26), then platform account/grant management and continuity, groups and inherited/resource authorization. No subsequent task selected.


### IDN-16 implementation — 2026-11-25

Status: IN PROGRESS — owner Next selected registered envelope. Baseline 2f3ac0cdcfd43dc5ddfd62a22a33ddd9203c1b2f, parent 058b5fc9d7dc972a269aba4e235523d84c758737, tree 7e1bfda8a09764b6f057a4b5d77fde3b16461ba2; [Build #70](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/45708867678) completed/success. Implemented four registered platform HTTP operations, manifest v2 exact 23 definitions with explicit 17/6 initial subsets, bounded catalog projections, supported-only association and remediation removal, existing provider serialization extended to catalog mutations, target role/permission/link locking, live actor recheck, own/foreign/group non-ended grant guards and interim assigned-platform role restriction. Reused existing RoleDefinitionEvent with nullable Permission F_10/FK_03 and immutable PERMISSION_ASSOCIATED/REMOVED attribution; no new table/entity. Added focused real HTTP/MySQL scenario for exact gates, runtime role choice, paging, unsupported/cross-authority rejection, duplicate/missing conflict, same-session company authority gain/loss, rollback and duplicate races, actual company foreign grant versus unsafe composition race, future/ended/revoked and group/platform guards, persisted evidence and runtime OpenAPI. Previous tests preserved except intended manifest/setup/OpenAPI and event mapping updates. Local Java 25/MySQL execution not performed; exact-SHA mandatory CI remains compilation/runtime acceptance. Existing initialized accounts receive no automatic permissions; assigned platform role editing, recovery and full runtime grant management remain incomplete. No production migration or deployment. Following candidate role lifecycle (W23/W26) not selected.


### IDN-16 corrective execution — Build #71, 2026-11-26

Status: IN PROGRESS — owner Fail. Baseline 129a3620757d847c63e142d80e99a31fd2f440c9, parent 2f3ac0cdcfd43dc5ddfd62a22a33ddd9203c1b2f, tree d5c3a3541c31db608373e2e59931b05b164aff8a. [HyFloAPI Build #71](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/45711114609), verify job 139545474030 completed/failure. Compilation passed; Surefire 22/22, Failsafe 18 executed, 17 passed, zero assertion failures, one error, zero skips. IdentityBootstrapIT.configuresRolePermissionsWithLiveAuthorityAndPreservesDelegation line 935 calls createCompositionUser with the 21-character synthetic username composition-delegator, rejected by User.normalizeUsername (3–20 characters). The new scenario did not reach the remaining composition/rollback/delegation checks. Required final evidence and verified JAR steps were not reached.

Corrective envelope: update only src/test/java/dz/sh/hyflo/IdentityBootstrapIT.java and append docs/ROADMAP.md; create/delete none. Replace the two matching fixture creation/login literals with compose-delegator (17 characters); check all literal usernames used by createCompositionUser/loginAccess in the test against the current User format. Preserve production username validation, all test assertions, business configuration, schema, authorization and workflow. No feature, refactor or new approval. Commit: `fix(identity): use valid role composition test username`. Acceptance remains the original IDN-16 gate: exact corrective SHA mandatory Build success, 22 unit and at least 18 real MySQL integration methods, zero failures/errors/skips, required reports/JaCoCo/SBOM and JAR. No local Java 25/MySQL execution; static fixture check only. IDN-17 remains a candidate; do not advance until acceptance.


### IDN-16 acceptance — 2026-11-26

Status: COMPLETED — exact corrective SHA b105a9ea7813bd4b0d6c8ea08798503155085613, parent 129a3620757d847c63e142d80e99a31fd2f440c9, tree 4e660f03249fa8fe52711cd47bf0e5576cfe57d5. [HyFloAPI Build #72 attempt 1](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/45743408793), verify job 139653607903 completed/success. Surefire 22/22 (IdentityAuthorizationTest 5, HyFloApiTest 11, IdentityAuthenticationTest 6); Failsafe 18/18 (HyFloApiIT 11, IdentityAuthenticationIT 1, IdentityBootstrapIT 5, IdentityAuthorizationIT 1), zero failures/errors/skips. Mandatory build, reports/JaCoCo/SBOM evidence and verified JAR upload succeeded; exact-SHA verification and JAR artifacts listed unexpired. Optional security scan skipped. Accepted W24/W25 within registered eligible-role scope, including existing foreign delegation preservation and the temporary assigned-platform/group restrictions. No complete live platform role composition, production provisioning, recovery or operational acceptance claimed. Preserve Build #71 failure and correction history.

## IDN-17 — Runtime role lifecycle management (W23/W26)

Status: PLANNED — registered for next execution after registration CI. Dependencies: accepted IDN-08, IDN-09, IDN-PLATFORM-01, IDN-15 and IDN-16. Baseline b105a9ea7813bd4b0d6c8ea08798503155085613, Build #72 success above. Residual W23 rename and W26 retire; existing role creation accepted under IDN-PLATFORM-01. Registration commit: `docs(identity): accept role composition and register role lifecycle`. Implementation commit: `feat(identity): manage role lifecycle through HTTP`.

Business mechanism: administrators rename the display label of an existing enabled role or permanently retire it, independently of its configured name, without deleting definitions, links or grants. Reuse Role.rename/retire, PlatformRoleAdministrationService, PlatformRoleController, existing authorization and audit model. No new table/entity/service, no generic CRUD, reactivation, bulk edits or optimization. Stable role ID/code and platformRole discriminator remain immutable.

- Exact bearer HTTP operations: POST /v1/platform/roles/{roleId}/rename requires platform-role.rename, JSON {displayName,reason}; POST /v1/platform/roles/{roleId}/retire requires platform-role.retire, JSON {reason}. Positive role ID, nonblank label <=120, nonblank reason <=255; 200/no-store with existing PlatformRoleResponse {id,code,displayName,enabled,platformRole}. Unknown role generic 403 after operation authorization, invalid input 400, unauthenticated 401, unauthorized 403, retired role or unchanged label/repeated retirement 409, storage/evidence failure 503. No company selector or caller actor, code change, authority conversion or other methods; exact allowlist. Preserve GET metadata for retired roles and existing bundle consultation. Harden named Role methods to reject invalid label, unchanged rename, rename after retirement and repeat retirement without changing constructor or mapping. Service maps state conflict to existing RoleChangeRejected and controller safe problem response. Duplicate labels allowed; labels do not determine authority.
- Manifest v3 (hyflo-identity-capabilities-v3) adds only platform-role.rename and platform-role.retire to the prior 23 executable definitions, retaining exact earlier definitions/labels; add two exact constants to implemented set and exclusive catalog-write set. Fresh HTTP initial explicit subset 17 company/8 platform (25 definitions), original internal company-only 17 unchanged. Reconciliation remains additive without grants; no automatic upgrade to initialized accounts, no reopening setup. Existing populated schemas require a separate controlled provisioning mechanism; disposable fresh-schema development only.
- Both mutations READ_COMMITTED, existing exclusive LOCAL provider gate (actor User -> LoginSession -> provider -> actor grant/role/link locks), then target Role findForUpdate. Recheck exact live actor authorization after target lock and immediately before mutation/evidence. Shared provider locking of existing company grant writes serializes against role retirement, as do exclusive catalog mutations; no new locking infrastructure. Rename permitted for any enabled role including assigned platform roles: label-only changes cannot confer/revoke authority. Retirement disables role permanently; existing links/grants/history remain, current effective authorization excludes disabled role, subsequent grant/association rejected; no session revocation or cascading changes. Assigned platform roles with any non-ended direct PlatformRoleGrant (including future starts) cannot be retired until continuity and grant management exist; reuse countNonEndedForRole. To preserve IDN-08 initial grant protection, company retirement also rejects a role with any non-ended direct grant originally issued by the reserved disabled bootstrap attribution actor (exact username hyflo-bootstrap, including future start; no role-name check), using a narrow count query in UserRoleGrantRepository. No fixed protected business role name. Other company roles may retire with non-ended direct or group grants (authority reduced, history retained); group inheritance remains unadmitted. No general last-company-admin/recovery claim; interim initial-grant guard must be revisited with continuity workflows. No reenable or hard delete.
- Audit: reuse T_10_01_21 immutable RoleDefinitionEvent without column/FK changes. RENAMED_FROM and RENAMED are two snapshots of old and new labels, same operation correlation ID, actor, UTC instant and reason, permission null; capture old snapshot before rename, new after, persist both in same transaction. RETIRED one snapshot after disabling, permission null. Use explicit lifecycle factory methods (no arbitrary event code from caller), enforce valid state per event code (CREATED/permission/rename enabled; RETIRED disabled), persisted actor/role and existing evidence bounds; preserve prior permission event rules. Extend existing RoleDefinitionEventService with one explicit recordLifecycle method accepting validated lifecycle events (only three admitted codes, MANDATORY); no new entity or generic audit infrastructure. Two correlated rename snapshots intentionally retain the old label even for setup-created roles without CREATED evidence. Existing event rows unchanged.
- Exact create:
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/api/request/RenameRoleRequest.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/api/request/RetireRoleRequest.java`
- Exact update:
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/domain/model/Role.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/domain/model/RoleDefinitionEvent.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/application/service/RoleDefinitionEventService.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/application/service/PlatformRoleAdministrationService.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/application/service/PlatformAuthorizationService.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/application/service/CapabilityManifest.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/application/service/IdentityBootstrapService.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/infrastructure/persistence/repository/UserRoleGrantRepository.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/api/controller/PlatformRoleController.java`
- `src/main/java/dz/sh/hyflo/platform/security/IdentitySecurityConfiguration.java`
- `src/test/java/dz/sh/hyflo/HyFloApiIT.java`
- `src/test/java/dz/sh/hyflo/IdentityBootstrapIT.java`
- `README.md`
- `docs/ARCHITECTURE.md`
- `docs/MODULES.md`
- `docs/ROADMAP.md` (implementation evidence append only)
- Delete none. Exact implementation scope 2 creates / 16 updates / 0 deletes. Registration updates only docs/ROADMAP.md. All 42 entities and physical mappings unchanged; no new allocation, dependencies, workflow, Flyway or production migration.
- Acceptance: retain 22 unit and 18 real MySQL IT methods; add focused actual HTTP/MySQL lifecycle scenario (>=19 IT), zero failures/errors/skips. Update previous exact manifest/setup/permission-count/paging/OpenAPI assertions only for intentional v3 additions (17/8, 25 supported plus one unrelated fixture =26; catalog page tail 28); update event service reflection contract only for new method. Prove caller-configured labels and duplicate labels permitted, immutable code/scope, rename both company/platform including initial assigned roles without changing grants or effective permissions, unchanged/invalid/retired rename rejection, retirement of unassigned platform role and noninitial assigned company role with live same-JWT authority loss, metadata and permission links/history preserved, retired role cannot be delegated or composed, repeat retirement rejected. Deny retirement of non-ended assigned platform roles including future grant and bootstrap-attributed company role regardless of name; allow ended-only grants where relevant. Prove exact independent permissions, company-only/anonymous/invalid/stale and same-JWT revoked permission denial, unauthorized/unknown target safe response, no-store, malformed body/ID, nonadmitted method, runtime OpenAPI. Verify old and new immutable label snapshots and RETIRED evidence, same actor/correlation/time/reason, null permission, no rejected-operation events. Force event insert failure (including second rename snapshot) and prove full rollback of label/state/evidence; duplicate concurrent retirement yields one 200/one 409, one retirement event. Exercise concurrent company delegation versus retirement under existing provider lock: assignment before retirement may be retained as history but never effective after retirement; assignment after retirement rejected; no new grant to disabled role. Preserve all prior real regression tests and schema checks. Mandatory exact-SHA Build success and retained reports/JaCoCo/SBOM/JAR; no production/operational acceptance.
- Following candidate: platform account and grant administration with continuity and controlled provisioning; then group/membership and inherited/resource authorization. No subsequent task selected.


### IDN-17 implementation submission — 2026-11-26

Status: IN PROGRESS — implementation submitted for exact-SHA CI acceptance. Registration head 2a36c600bf7b490530eda2cf6f7d429b27153872; [HyFloAPI Build #73](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/45745737833) completed successfully on that head (verify job success, mandatory test/SBOM/coverage and JAR steps success; optional security scan skipped). IDN-16 accepted above. Commit message: `feat(identity): manage role lifecycle through HTTP`.

Implemented within the registered 2 create / 16 update / 0 delete envelope: validated role lifecycle DTOs and routes; immutable role identity and named domain transitions; v3 capability definitions and fresh setup subsets; exclusive provider/target locks, live authority rechecks, non-ended platform and bootstrap-attributed company grant guards; atomic old/new and retired evidence. Existing physical mappings, 42 entities, toolchain, configuration and workflows unchanged. No new service/entity, migrations, grant administration or production upgrade. The new IdentityBootstrapIT scenario exercises actual HTTP with disposable MySQL, including permission isolation and same-token loss, independent labels, protected initial/future grants, ended grants, evidence rollback, concurrent retirement/delegation, metadata, retained grants/links and runtime OpenAPI. Previous tests are retained; exact manifest/paging/route/reflection assertions updated for the intentional additions. Expected 22 unit and 19 integration methods; counts and all acceptance results remain pending actual CI. Local environment has Java 21, not the required Java 25, and no Docker/Maven command available; local compile and MySQL execution not performed. Source and scope checks only. No acceptance or further task selected until exact-SHA HyFloAPI Build succeeds with required reports, coverage, SBOM and JAR.


### IDN-17 acceptance — 2026-11-26

Status: COMPLETED — exact implementation SHA 82a0afb67d13364b927774f6e07782a7474396e0, parent 2a36c600bf7b490530eda2cf6f7d429b27153872, tree ea548f7219a2ee7d1c46963c4fa4fb5bc55e89d1. [HyFloAPI Build #74 attempt 1](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/45748374281), verify job 139669868736 completed/success. Actual logs: Surefire 22/22; Failsafe 19/19 (HyFloApiIT 11, IdentityAuthenticationIT 1, IdentityBootstrapIT 6, IdentityAuthorizationIT 1), zero failures/errors/skips. Required test reports, JaCoCo, SBOM and verified JAR steps passed; both exact-SHA artifacts listed unexpired. Optional security scan skipped. W23/W26 accepted within registered role lifecycle scope, including interim protected assigned-role restrictions. Development acceptance only; no production or operational qualification. Preserve previous evidence.

## IDN-18 — Platform role assignment in User Management

Status: PLANNED — owner requested simpler role assignment through User Management and selected Next on 2026-11-26. Baseline 82a0afb67d13364b927774f6e07782a7474396e0, Build #74 success. Dependencies: accepted IDN-08, IDN-PLATFORM-01, IDN-15, IDN-16, IDN-17. Registration commit: `docs(identity): accept role lifecycle and register user role assignment`. Implementation commit: `feat(identity): assign and revoke platform roles in user management`.

Minimum business mechanism: reuse existing User Management controller, PlatformRoleGrantService, User, Role and PlatformRoleGrant (T_10_01_20). Authorized operator selects an existing eligible user and a configured platform role; assigns, lists or revokes that grant. Existing company grant APIs remain unchanged. No new module/entity/table, independent approval process, account model, bulk CRUD, or workflow engine. Account creation and initial activation remain existing company operations before promotion. This is a bounded first completion of platform role assignment, not complete platform account lifecycle. The prior broader proposal to remove assigned-role composition restrictions or add platform account credential/lifecycle recovery is not included in this envelope: preserve all existing company target protections even after last grant revocation and all assigned-platform-role composition/retirement guards. These are explicit residuals to reconcile before claiming complete User Management; avoid silently weakening earlier safety rules. No global user discovery endpoint; the UI can use the already authorized company user selector.

- Exact HTTP additions in UserAdministrationController: GET /v1/identity/users/{userId}/platform-role-grants?afterId=0 (platform-user-role-grant.read); POST /v1/identity/users/{userId}/platform-role-grants JSON {roleId,reason} (platform-user-role-grant.assign); POST /v1/identity/users/{userId}/platform-role-grants/{grantId}/revoke JSON {reason} (platform-user-role-grant.revoke). Use new validated AssignPlatformRoleGrantRequest, existing UserLifecycleRequest for revoke, explicit PlatformRoleGrantResponse DTO with id/userId/roleId/roleCode/validFrom/validTo/revokedAt/reason/correlationId/grantedBy/revocationReason/revocationCorrelationId/revokedBy. No company selector, caller actor, credential data or automatic role assignment. GET 200 bounded stable ascending-ID history page (100), POST 201/204, no-store; existing safe 400/401/403/409/503 policy. Unknown/reserved target or mismatched grant safe 403 after authority. Exact method allowlist, no other route.
- Manifest v4 adds only these three exact implemented permissions to existing v3 (17 company/11 platform =28). Fresh explicit HTTP initial subset grants all 11 platform permissions to installer-configured initial role, retains original company-only bootstrap subset. Reconciliation remains additive without granting permissions; no automatic upgrade/reopening setup, no production migration. Existing initialized-schema provisioning remains a separately admitted residual. Preserve existing provision method and bootstrap-only restriction.
- Existing LOCAL provider exclusive write gate extended to these grant mutations, same actor/session/provider/grant/link lock protocol, then target User and Role/grant locks; retain recipient User lock shared protocol with company writes. Recheck exact live permission and durable delegation at decision instant after any blocking locks. READ_COMMITTED; UTC microsecond instant; atomic commit, fail closed on lock/storage errors (no partial grant/evidence); no new lock infrastructure. Read REPEATABLE_READ, exact permission before target lookup/history. Eligible assignment target ACTIVE LOCAL HUMAN, supported persisted local credential, not reserved attribution actor; deny self assignment. Role enabled platform type, nonempty bundle of valid supported platform permissions only; actor must hold every permission in assigned role plus assign permission through current nonexpiring direct platform grants (not a customer role name); no grant amplification via finite source or unsupported/cross-authority permission. New grants effective immediately, no expiry in this minimum slice (explicit design choice; model retains existing finite/future history). Reject duplicate non-ended target-role grant including future grants. Revoke only matched non-ended grant, with actual actor/reason/correlation/time through existing domain revoke, preserve row and history; permit authorized remediation of future grants, reject already ended/revoked. No need to recheck actor's removed permission after own revocation; recheck before mutation.
- Continuity: a grant mutation must leave at least one eligible active LOCAL HUMAN (not reserved actor) with a supported persisted credential and all implemented platform capabilities through the union of current nonexpiring enabled platform role grants. Use ordinary repository projections/queries and existing platform authorization validity rules, including candidate-bound fail-closed rule; count only users whose actual effective resolver can authorize (not role names, counts of rows, future/finite authority or disabled roles). Check prospective state excluding revoked grant before mutation under exclusive provider gate; also verify assignment cannot make recipient exceed the existing 1000 candidate-history ceiling, including ended history. No mandatory second admin. Existing company mutation guards and assigned platform composition/retirement guards keep continuity against other admitted mutations; own password changes preserve supported credentials. Concurrent operations may be rejected on contention; demonstrate safe serialized outcomes or rolled-back conflict without losing continuity. No claim of recovery from lost passwords, direct DB edits or provider outage. Preserve role events and all existing history.
- Exact create (2):
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/api/request/AssignPlatformRoleGrantRequest.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/api/response/PlatformRoleGrantResponse.java`
- Exact update (13):
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/api/controller/UserAdministrationController.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/application/service/PlatformRoleGrantService.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/application/service/PlatformAuthorizationService.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/application/service/CapabilityManifest.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/application/service/IdentityBootstrapService.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/infrastructure/persistence/repository/PlatformRoleGrantRepository.java`
- `src/main/java/dz/sh/hyflo/platform/security/IdentitySecurityConfiguration.java`
- `src/test/java/dz/sh/hyflo/HyFloApiIT.java`
- `src/test/java/dz/sh/hyflo/IdentityBootstrapIT.java`
- `README.md`
- `docs/ARCHITECTURE.md`
- `docs/MODULES.md`
- `docs/ROADMAP.md`
- Delete none. Registration changes docs/ROADMAP.md only. All 42 entities, mappings, dependencies, CI and configuration unchanged. No schema or production changes.
- Acceptance: retain all 22 unit/19 real MySQL IT methods; add at least one focused HTTP/MySQL scenario (>=20 IT), zero errors/failures/skips. Update exact manifest/permission counts, fresh setup subset, catalog paging and runtime OpenAPI/reflection checks only for intentional new capabilities (28 supported plus prior unrelated fixture =29; recalculate page tail from actual fixtures). Prove assign/read/revoke and immutable grant/revocation evidence using configured roles; current JWT gains/loses exact platform authority without refresh; company-only/stale/anonymous/invalid token and missing independent read/assign/revoke gates denied, no target existence disclosure, cross-authority and self assignment denied, empty/unsupported/retired role and ineligible targets rejected, duplicate/future overlapping grants rejected, expired or repeated revoke rejected, wrong target/grant denied; candidate cap, finite/future/ineligible continuity candidates rejected; sole admin revocation denied, grant second durable administrator with all capabilities then revoke former administrator and prove new administrator still authorized. Verify existing company mutation denial for any platform history, and preserve assigned-role guards. Test concurrent duplicate assignment and competing revocation (one succeeds at most, remaining durable admin and evidence intact), forced persistence failure atomic rollback, no-store, malformed input and exact runtime OpenAPI. Mandatory exact-SHA Build with retained tests/JaCoCo/SBOM/JAR. No local or runtime proof claimed by registration.
- Following candidates (not selected): group and membership management, group grants/inherited permissions, own profile, security history, resource-owner integration and final acceptance; reconcile remaining platform-managed account lifecycle and safe assigned-role composition at the next selection gate. The original 42 workflow inventory is preserved; no future task IDs or broad roadmap rewrite are adopted by this entry.


### IDN-18 implementation submission — 2026-11-26

Status: IN PROGRESS — registration SHA ba9ef89c5e42f4731a77a30deee4270835fca1e0, [Build #75](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/45750050959) completed/success. Implemented within registered 2 create / 13 update / 0 delete envelope. User Management adds exact permission-gated list/assign/revoke endpoints, explicit request/response, existing PlatformRoleGrantService coordinates existing entities and repositories under exclusive provider serialization. Durable delegation, active LOCAL HUMAN/credential eligibility, no self assignment, history cap, non-ended overlap rejection, supported platform bundle and prospective continuity checks; revoke retains evidence. Manifest v4 and fresh setup subset; existing company, role composition and protected account restrictions preserved. Added HTTP/MySQL scenario for permission changes on existing tokens, independent gates, future/finite and ineligible grants, history cap, unsupported role, atomic insert/update failure, duplicate assignment and competing revocations, continuity and runtime OpenAPI. Prior expected catalog/manifest/reflection assertions updated only for intentional scope. All 42 mappings, workflow and toolchain unchanged. Expected 22 unit / at least 20 MySQL IT methods. No local compilation or real MySQL execution established; mandatory exact-SHA CI and retained artifacts pending. Existing initialized schema provisioning, platform-managed account lifecycle and safe assigned-role composition remain residuals; no subsequent task selected.


### IDN-18 acceptance — 2026-11-26

Status: COMPLETED — exact implementation SHA a7030d4f3c7c1fbbf90e9360e1dce3ee9b45c3b9, parent ba9ef89c5e42f4731a77a30deee4270835fca1e0, tree c625b70f9951d16ed9b78f423b362b5ac9847bc4. [HyFloAPI Build #76 attempt 1](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/45750980595), verify job 139678409989 success. Actual logs: Surefire 22/22, Failsafe 20/20 (HyFloApiIT 11, IdentityAuthenticationIT 1, IdentityBootstrapIT 7, IdentityAuthorizationIT 1), zero failures/errors/skips. Mandatory build, test/SBOM/JaCoCo evidence and verified JAR steps successful; both exact-SHA artifacts unexpired. Optional security scan skipped. Accept platform role assignment/revocation/history and continuity within registered scope. Existing initialized-schema provisioning, management of platform-protected accounts and safe composition of assigned platform roles remain residuals. No production or operational qualification.

## IDN-19 — Group management and membership (W27–W31)

Status: PLANNED — owner Next, 2026-11-26. Baseline a7030d4f3c7c1fbbf90e9360e1dce3ee9b45c3b9, Build #76 success. Depends on accepted IDN-03, IDN-08, IDN-PLATFORM-01, IDN-15–18. Registration commit: `docs(identity): accept platform role assignment and register group management`. Implementation commit: `feat(identity): manage groups and user memberships through HTTP`.

Minimum business mechanism: administrators configure named groups and add/remove existing users through one Group Management screen. Reuse Group, GroupMembership, their existing repositories and GroupService/GroupMembershipService; use one GroupAdministrationController and explicit DTOs. Existing Group has a globally unique immutable code and no company owner; preserve this existing model, admit platform-authorized administration only, not company-wide group discovery/mutation. Groups are reusable platform-managed definitions, not platform roles. Group membership grants no permission by itself. No company ownership inference, organization hierarchy change, default groups, nested groups, bulk edit, generic CRUD, workflow engine or group role assignment/effective inheritance in this slice. Future IDN-20 candidate must explicitly preserve company-bound resource and foreign-recipient invariants before enabling inherited access; no arbitrary cross-company authority. Platform account lifecycle, assigned-platform-role composition and controlled provisioning remain separate explicit residuals, not silently resolved by selecting group management.

- Exact bearer endpoints and permissions: GET /v1/platform/groups?afterId=0 and GET /v1/platform/groups/{groupId} (platform-group.read); POST /v1/platform/groups JSON {code,displayName,reason} (platform-group.create); POST /v1/platform/groups/{groupId}/rename JSON {displayName,reason} (platform-group.rename); POST /v1/platform/groups/{groupId}/retire JSON {reason} (platform-group.retire); GET /v1/platform/groups/{groupId}/memberships?afterId=0 (platform-group-membership.read); POST /v1/platform/groups/{groupId}/memberships JSON {userId} (platform-group-membership.assign); POST /v1/platform/groups/{groupId}/memberships/{membershipId}/revoke, no business payload required (platform-group-membership.revoke). No company selector or actor from request. Use existing UserLifecycleRequest for retirement. Positive identifiers and nonnegative cursor, bounded stable ascending-ID pages of 100, no-store. GroupResponse {id,code,displayName,enabled}; GroupMembershipResponse {id,groupId,userId,validFrom,validTo,revokedAt,grantedBy,revokedBy,active}. Active denotes membership validity and enabled group at server evaluation instant, not effective access; retain retired/ended history, do not expose credentials/account details. Exact 200 reads/rename/retire, 201 create/assign, 204 revoke; safe 400/401/403/409/503 consistent with existing controllers. Unknown group/user/mismatched membership safe 403 after exact authority. Only create duplicate unique-key conflict 409, other storage errors 503. Exact method allowlist; no additional endpoints.
- Manifest v5 adds precisely seven permissions above (17 company/18 platform =35 supported definitions). Fresh explicit HTTP initialization adds these to existing installer-selected initial platform role; original internal company-only 17 unchanged; reconciliation additive without granting permissions. No reopening setup or automatic upgrade to already initialized accounts; preserve current IDN-18 continuity definition across all implemented platform capabilities. No production-data migration; disposable fresh-schema development.
- Group named transitions validate immutable code using existing Role code shape [A-Za-z0-9_-]{1,64}, nonblank displayName <=120; duplicate labels allowed, code uniqueness retained, no code rename/reactivation/delete, unchanged/retired rename and repeated retirement rejected. Retire disables group and preserves all membership/grant rows, does not implicitly revoke them; disabled group cannot receive new members. Existing membership revocation allowed even after retirement. Do not claim any authorization effect beyond the registered membership lifecycle.
- Membership assignment immediate, no expiry required in this minimal API (existing temporal model and finite/future history retained). Eligible targets ACTIVE LOCAL HUMAN, excluding reserved attribution actor and accounts with any platform grant history; no self assignment (preserve anti-escalation direction); no implicit membership from company/employee link. Target User lock then Group lock after exclusive LOCAL provider gate, check all non-ended membership intervals for selected user/group including future starts; no duplicate overlapping membership. Reject assignment if group has any non-ended GroupRoleGrant, including future, until future grant/membership anti-escalation is admitted. Revocation permits current/future non-ended selected membership, rejects already revoked or expired, keeps history and original grant actor/time. No new fields required on GroupMembership; existing actor/time/interval attribution is the evidence for member addition/removal (no reason or correlation field claimed). Read repeatable-read with live permission check before data lookup, writes READ_COMMITTED with existing actor/session/provider/grant/link locking protocol, exclusive LOCAL provider gate for all five mutation permissions, target locks and exact permission recheck immediately before mutation/evidence. All mutations atomic; contention may fail closed, no partial evidence. Future group grants and effective resolver must coordinate on same locks. No weakening of existing platform grant, account or role composition guards.
- Group definition lifecycle currently has no persisted actor/time evidence. Add a narrowly scoped immutable GroupDefinitionEvent (one new Identity entity, not a generic audit subsystem) in next free registered table T_10_01_23: F_00 id, F_01 eventCode <=32, F_02 occurredAt UTC, F_03 correlationId <=36, F_04 reason <=255, F_05 groupCode <=64, F_06 displayName <=120, F_07 enabled boolean, F_08 Group FK_01, F_09 performedBy User FK_02; immutable columns, explicit named FKs; no version for immutable insert-only event. Check historical table allocation before implementation, do not renumber existing tables. CREATED and RETIRED one snapshot each, RENAMED_FROM and RENAMED correlated snapshots same actor/time/reason; named factory methods, validate persisted actor/group, state and reason, no arbitrary caller event code, mandatory transaction through GroupDefinitionEventService and save-only repository. No public event history API in this slice (W42 residual). Existing 42 mappings unchanged; new total 43 entities. Explicit design decision: add lifecycle evidence only because no existing group event model; do not add duplicate membership evidence storage.
- Exact create (9):
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/api/controller/GroupAdministrationController.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/api/request/CreateGroupRequest.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/api/request/RenameGroupRequest.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/api/request/AddGroupMemberRequest.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/api/response/GroupResponse.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/api/response/GroupMembershipResponse.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/domain/model/GroupDefinitionEvent.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/infrastructure/persistence/repository/GroupDefinitionEventRepository.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/application/service/GroupDefinitionEventService.java`
- Exact update (16):
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/domain/model/Group.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/application/service/GroupService.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/application/service/GroupMembershipService.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/infrastructure/persistence/repository/GroupRepository.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/infrastructure/persistence/repository/GroupMembershipRepository.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/infrastructure/persistence/repository/GroupRoleGrantRepository.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/application/service/PlatformAuthorizationService.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/application/service/CapabilityManifest.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/application/service/IdentityBootstrapService.java`
- `src/main/java/dz/sh/hyflo/platform/security/IdentitySecurityConfiguration.java`
- `src/test/java/dz/sh/hyflo/HyFloApiIT.java`
- `src/test/java/dz/sh/hyflo/IdentityBootstrapIT.java`
- `README.md`
- `docs/ARCHITECTURE.md`
- `docs/MODULES.md`
- `docs/ROADMAP.md`
- Delete none. Registration updates docs/ROADMAP.md only. No dependency/toolchain/workflow/configuration change, no migrations, no schema renumbering, no production deployment.
- Acceptance: retain all 22 unit and 20 actual MySQL integration methods; add focused HTTP/MySQL group lifecycle and membership scenario (>=21 integration), no failures/errors/skips. Update exact fresh setup manifest lists/counts (35 supported + prior unrelated fixture =36; catalog page tail 38 with existing fixtures), exact platform route inventory/OpenAPI, reflection contracts for changed services, 43 entity/repository/service coverage and named new table/column/FK assertions, include new table in applicable bootstrap empty inventory. No removal of previous assertions except intentional changed expectations. Prove runtime user-chosen code/labels, duplicate code conflict, immutable code, safe reads and stable cursor, old/new rename evidence and retire snapshot, retirement preserving memberships/grants, member assignment/history/revoke with server actor/time and half-open validity, duplicate/future overlap rejection, ended-only reassign, wrong group/member/missing target safe denial, malformed payload/IDs/methods, no-store, independent permissions and same-JWT permission removal, anonymous/invalid/stale/company-only/unauthorized actor denial, ineligible/reserved/platform-managed/self target rejection. Verify non-ended existing group grant guard, no implicit authority from membership (own company permissions unchanged), retired group cannot receive members, revocation after retirement remains possible, no physical deletion or cascade. Exercise concurrent duplicate membership assignment and competing retire/assignment (ordered success or rejection, no new membership after retirement), event insertion failure on create/rename including second rename snapshot/retire rolls back state/evidence, membership insert/update failure rolls back. Preserve earlier platform continuity, company grant, role composition, and employee tests. Required exact-SHA HyFloAPI Build with retained reports/JaCoCo/SBOM/JAR. Runtime evidence pending implementation; no operational claim.
- Following candidate: group role assignment and inherited authorization, subject to company ownership and anti-escalation rules, and explicit reconciliation of outstanding platform administration residuals. No future task selected or registered by this entry.


### IDN-19 implementation submission — 2026-11-26

Status: IN PROGRESS — registration SHA a41a2f2b22b4c7a6e22330cb98d4157dd2d5f239; [HyFloAPI Build #77](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/45754306985) completed/success; mandatory build, test/SBOM and verified JAR steps succeeded; optional scan skipped. Implementation stays within the registered 9 create / 16 update / 0 delete envelope. GroupService and GroupMembershipService implement simple CRUD-like named operations with exact platform authority, existing exclusive LOCAL provider/target locks, no self or platform-managed additions, no overlapping or pre-granted group membership, preserved history and no implicit access. One GroupAdministrationController, explicit DTOs, and one immutable GroupDefinitionEvent table T_10_01_23 (43 total entities); existing physical mappings unchanged. Existing membership attribution is reused. Manifest v5 adds seven platform permissions; fresh setup 17 company/18 platform, no automatic upgrade. New focused HTTP/MySQL scenario exercises lifecycle, authorization, evidence, membership history, rollback, contention, future/ended grants and runtime OpenAPI; prior assertions updated only for intentional manifest, paging, route, reflection and schema changes. Expected 22 unit / 21 integration tests. Local Java 25 compilation and real MySQL execution not established; exact-SHA CI required. No group role assignment/inheritance, workflow engine, production migration or subsequent task selected. Outstanding platform lifecycle/provisioning/composition residuals remain unchanged.


### IDN-19 acceptance — 2026-11-26

Status: COMPLETED — exact implementation SHA bdf58d46ae5f4539d03ebf888c774ac4253c4c86, parent a41a2f2b22b4c7a6e22330cb98d4157dd2d5f239, tree 1f4845c34efdf4c6d5491496e5cbf502b948805e. [HyFloAPI Build #78 attempt 1](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/45774440767), verify job 139754592945 completed/success. Actual logs: Surefire 22/22, Failsafe 21/21 (HyFloApiIT 11, IdentityAuthenticationIT 1, IdentityBootstrapIT 8, IdentityAuthorizationIT 1), zero failures/errors/skips. Mandatory build, reports, coverage, SBOM and verified JAR upload succeeded; both exact-SHA artifacts listed unexpired. Optional security scan skipped. W27–W31 accepted within the registered platform group/membership scope. No operational acceptance. Preserve existing evidence and remaining platform-managed account lifecycle, assigned-role composition and initialized-schema provisioning residuals.

## IDN-20 — Group role assignment and inherited company authorization

Status: PLANNED — owner Next, 2026-11-26. Baseline bdf58d46ae5f4539d03ebf888c774ac4253c4c86, Build #78 success. Dependencies accepted IDN-03, IDN-08, IDN-PLATFORM-01, IDN-15–19. Covers original IDN-W33/W35, inherited GLOBAL portion of W36/W37/W39, group grant history portion of W38. Preserve original IDN-10 group-grant design mapping (live IDN-10 was password change); do not renumber history. Registration message: `docs(identity): accept group management and register inherited authorization`. Implementation message: `feat(identity): assign group roles and resolve inherited company permissions`.

Minimum business mechanism: existing Group Management screen allows selecting an existing company role, company and finite expiry, assigning/revoking it for a group, and consulting the grant history. Membership and group grants combine with direct grants in the existing EffectiveAuthorizationService and current company mutation gate. Reuse GroupRoleGrantService, GroupMembershipService, GroupAdministrationController, Role, GroupMembership, GroupRoleGrant and AuthorizationScope. No new entity/table, scope type, generic permissions engine, workflow or customer role seeds. No platform inheritance or resource-level authorization; no delegation based solely on inherited roles. Existing Group has no company owner; enforce selected company on grant, member and resolver rather than invent ownership or add fields.

- HTTP additions under /v1/platform/groups/{groupId}/role-grants: GET ?companyId={id}&afterId=0 (platform-group-role-grant.read); POST ?companyId={id} JSON {roleId,validTo,reason} (platform-group-role-grant.assign); POST /{grantId}/revoke?companyId={id}, no required payload (platform-group-role-grant.revoke). Exact bearer method allowlist, group/company/role/grant IDs positive, cursor nonnegative, 100-row keyset history page ascending id. Existing GroupAdministrationController safe errors/no-store; 200/201/204, 400/401/403/409/503. Exact permission before lookup, no protected foreign/mismatched grant disclosure, company must be eligible using existing OrganizationUnitScopeService contract. Explicit GroupRoleGrantResponse {id,groupId,roleId,roleCode,companyId,scopeType,validFrom,validTo,revokedAt,reason,grantedBy,revokedBy}; no JPA serialization. Existing actor/time attribution retained, no revocation reason/correlation field claimed. No group CRUD duplication or new API for arbitrary access checks.
- Manifest v6 adds exactly three platform group-grant capabilities to v5 (17 company/21 platform =38). Fresh explicit HTTP setup grants all 21 platform capabilities to installer-selected initial role, original 17 company-only bootstrap unchanged. Reconciliation adds definitions only, no automatic grant, setup reopening or initialized-schema upgrade. Preserve continuity definition across all implemented platform permissions and existing assigned-platform-role protections.
- Assign immediate UTC microsecond start, finite ISO Instant expiry using existing IDN-08 bounds and precision, nonblank reason <=255; enabled group, enabled company role, nonempty actual bundle of supported structurally valid company permissions (never platform). Actor requires independent platform assign permission AND effective direct exact same company GLOBAL role grant individually covering the requested interval, not inherited delegation. Group grants always exact GLOBAL, null target reference. Under existing exclusive LOCAL provider gate and group/role locks, reject non-ended group grants for another company (including future) and malformed/non-GLOBAL grants, reject any non-ended member owned by another company, actor's own non-ended membership, reserved or platform-managed member; current and future membership intervals considered. Existing disabled/suspended same-owner HUMAN membership history does not need deletion; no effective authority while account ineligible. No implicit foreign catalog inheritance in this slice (existing direct foreign catalog-only policy unchanged). Reject overlapping same group/company/role intervals; permit new grant after expiry/revocation. Validate and reuse GroupRoleGrant domain temporal logic. Revocation requires independent platform revoke permission and exact selected eligible company/GLOBAL group/grant, permits remediation of future or current non-ended grant even for retired group/role, reject repeated/expired, preserve original reason/actor/interval and revocation time/actor. No cascade or physical deletion.
- Membership additions after role assignment: replace IDN-19's blanket non-ended-group-grant guard only for supported admitted grants. Keep all target eligibility/self/platform history checks and existing overlap rule. A group with non-ended grants accepts only same-company targets, all grants exact GLOBAL, enabled company roles, currently active finite grants, valid supported nonempty permission bundles, and adding actor holds each exact role through direct GLOBAL authority covering remaining grant interval. Reject future-start, indefinite, malformed, foreign or unsupported non-ended fixture grants until separately admitted; no hidden authority amplification. No group role grant created from membership. Use package-private mandatory-in-transaction validation on existing GroupRoleGrantService, called by GroupMembershipService; no new service. Group with no non-ended grants retains IDN-19 behavior. Preserve membership removal and retirement.
- Effective authorization: combine direct and inherited role IDs/codes deterministically with deduplication. Query actual membership and group grants for authenticated user and selected company; require active half-open membership AND grant, enabled group and company role, exact GLOBAL and null reference, user owned by selected company, eligible LOCAL HUMAN, no reserved actor or any platform grant history. Inherited grants must be finite and effective; exclude invalid/platform permission links and unsupported inherited permission definitions. Keep direct resolver's existing valid-company-permission behavior (including supported previously admitted synthetic extra codes), direct foreign catalog-only delegation behavior and fail-closed company eligibility. No authority from membership alone, role grant alone, future/expired/revoked membership or grant, disabled group/role, foreign-owned member, non-GLOBAL grant, platform role/permission, or platform-managed user. Existing own permissions endpoint returns the sorted union, actual protected company reads use same union. No JWT refresh, role name gate, permission cache, or caller-supplied user. Existing company writes must use the same live union in UserAdministrationService.lockAuthority while preserving direct same-role source grant requirement for direct grant assignment. Existing actor/session locks and shared LOCAL provider gate serialize group changes with company writes; lock actual role permission links for combined candidates, re-evaluate temporal membership/grant/direct authority and account/session/company eligibility after locks and immediately before mutation. For read paths use repeatable-read transaction with exact permission before company owner lookup; for write use READ_COMMITTED. Reuse resolver helper for inherited candidates to avoid duplicating rules. No change to PlatformAuthorizationService platform resolution (new permission admission only). Preserve existing company role composition restriction on adding permissions to roles with any non-ended group grants, including future; removal and role retirement must remove effective inherited permissions using live resolver. No new cross-module private imports.
- Concurrency: all group grants/membership mutations, role composition/retirement and platform promotion use existing exclusive LOCAL provider gate, existing actor/session locks then target User where applicable and Group/Role/grant locks. Existing company mutations retain shared provider lock. Query current candidates after relevant locks; recheck live exact authority and expiry after potential blocking operations; safe rejection/rollback on contention. No stale authorization or weakened guards. Direct grant source is checked at issuance as in IDN-08, not new cascading dependency after source revocation. Group grants cannot be used to acquire platform authority. Existing platform account lifecycle/provisioning/composition residuals remain open; no claim of complete Identity.
- Exact create (2):
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/api/request/AssignGroupRoleGrantRequest.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/api/response/GroupRoleGrantResponse.java`
- Exact update (20):
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/api/controller/GroupAdministrationController.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/application/service/GroupRoleGrantService.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/application/service/GroupMembershipService.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/application/service/EffectiveAuthorizationService.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/application/service/UserAdministrationService.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/application/service/PlatformAuthorizationService.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/application/service/CapabilityManifest.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/application/service/IdentityBootstrapService.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/infrastructure/persistence/repository/GroupRoleGrantRepository.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/infrastructure/persistence/repository/GroupMembershipRepository.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/domain/model/GroupRoleGrant.java`
- `src/main/java/dz/sh/hyflo/platform/security/IdentitySecurityConfiguration.java`
- `src/test/java/dz/sh/hyflo/HyFloApiIT.java`
- `src/test/java/dz/sh/hyflo/IdentityBootstrapIT.java`
- `src/test/java/dz/sh/hyflo/IdentityAuthorizationTest.java`
- `src/test/java/dz/sh/hyflo/IdentityAuthorizationIT.java`
- `README.md`
- `docs/ARCHITECTURE.md`
- `docs/MODULES.md`
- `docs/ROADMAP.md`
- Delete none. Registration changes docs/ROADMAP.md only. All 43 JPA entities and physical mappings preserved. Domain method additions only to GroupRoleGrant. No dependency, configuration, workflow, migrations or production changes.
- Acceptance: retain all 22 unit/21 real MySQL integration methods; add focused HTTP/MySQL group role assignment and inheritance scenario (>=22 integration), no failures/errors/skips. Update manifest v6 exact lists/counts (38 supported plus prior unrelated fixture=39, catalog page tail=41), exact OpenAPI route inventory, GroupRoleGrantService and GroupMembershipService reflection checks, EffectiveAuthorizationService constructor unit fixtures. Existing cross-company synthetic group fixture must remain denied (member owns second company, grant third); preserve previous future-grant membership denial. Prove exact operation permission gates before target discovery, malformed scope/IDs/expiry, safe errors, no-store, assignment and history, wrong group/company/grant denial, role type/bundle validation, same-role direct source coverage, finite interval and overlap, foreign/nonended member/grant and self restrictions, allowed member addition to valid granted group, denied membership addition without bounded direct source, existing direct roles unchanged. Demonstrate actual HTTP protected reads AND company writes with inherited-only permission, direct+inherited union deduplication, same JWT gain/loss after membership/role-grant revocation, group/role retirement, permission removal, expiry, future and cross-company cases; direct delegation still requires direct exact source, platform authority never inherited. Negative fixtures for malformed/platform links and reserved/platform-managed users, wrong scopes, revoked/disabled account/session and organization ineligibility. Test duplicate concurrent group role assignment, group grant vs member addition or retirement, authority revocation vs inherited protected write (serialized outcome or rolled back failure), forced grant insert/update failure atomic rollback and history retention. Test domain half-open boundaries and exact runtime OpenAPI. Required exact-SHA HyFloAPI Build with retained test/JaCoCo/SBOM/JAR evidence. No production or operational qualification.
- Following candidate: own account profile management, then security history consultation and Identity baseline acceptance, with explicit platform administration residual reconciliation and resource-owner dependencies. No subsequent task selected or registered.


### IDN-20 implementation submission — 2026-11-26

Status: IN PROGRESS — registration SHA 36097a35a1719c549dffbf71300c169644eef3fd; [HyFloAPI Build #79](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/45777917661) completed/success, verify job successful, optional scan skipped. Within registered 2 create / 20 update / 0 delete envelope: existing group controller/services, GroupRoleGrant model and repositories support finite GLOBAL company assignment, history and revocation; exact platform gates, direct covering role source, existing provider/target locks, member/company eligibility, no unsupported/platform inheritance. Existing EffectiveAuthorizationService merges live direct and inherited role permissions and UserAdministrationService applies the same eligibility and link rules in provider-locked writes. Preserve direct delegation, existing composition guard, all 43 mappings and bootstrap setup semantics; manifest v6. Added focused HTTP/MySQL scenario for group grants, independent gates, same-JWT inherited reads/writes, direct/inherited union, scope and membership constraints, finite validity, history/rollback, concurrent grant/membership and authority revocation, role/group retirement and platform promotion. Existing constructor, manifest, route and catalog expectations updated only for intended changes; cross-company fixture remains denied. Expected 22 unit / 22 MySQL IT methods. Local Java 25 compilation and real MySQL execution not established. Full registered negative-case and runtime acceptance evidence remains subject to exact-SHA CI and acceptance review; no production or operational claim. Existing initialized-schema provisioning and platform account lifecycle/composition residuals remain open. No subsequent stage selected.

### IDN-20 acceptance-evidence correction — 2026-11-26

Status: IN PROGRESS — owner explicitly approved one additional corrective commit after the green implementation build; no broader exception to the commit limit. Implementation baseline b1489b0a063027ac6097743434d6d9812f92f108, parent 36097a35a1719c549dffbf71300c169644eef3fd, tree befbb12bcafb062b1ca66767899d42cdb004bcbc. [HyFloAPI Build #80 attempt 1](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/45779861113), verify job 139772408496, completed/success. Logs confirm 22/22 Surefire and 22/22 Failsafe methods, real MySQL 8.4 containers, zero failures/errors/skips; required evidence/JAR uploads succeeded, optional OWASP scan skipped. The review identified incomplete isolated acceptance assertions, not an established production-code defect. Do not mark COMPLETED yet.

Approved corrective envelope (one commit): `test(identity): complete inherited authorization acceptance coverage`. Update only `src/test/java/dz/sh/hyflo/IdentityBootstrapIT.java` and `docs/ROADMAP.md`; create/delete none. Preserve all prior assertions and registered behavior. Extend the existing IDN-20 scenario with active-grant/inactive-membership read/write denials and half-open boundaries, malformed/unsupported inherited link exclusion, inherited-only disabled account/company ineligibility/revoked session denials, and the persisted target state/actor-attributed lifecycle event plus grant revocation readback for concurrent revocation/write outcomes. Synthetic fixtures only; no new runtime service, endpoint, permission, entity, schema, configuration, workflow, dependency or deployment change. Same test method count expected (22 unit/22 real MySQL integration); full exact-SHA HyFloAPI Build must pass with no failures/errors/skips and retained evidence. Local Java 25/MySQL execution not established; CI is the runtime gate. No subsequent task selected. IDN-W07 own account profile remains the next candidate after acceptance.

### IDN-20 CI repair — 2026-11-26

Status: IN PROGRESS — [HyFloAPI Build #81 attempt 1](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/45782426783) on 5864b821c9582fbe7e1ed563649cc32eabf45ebd, verify job 139780862566, completed/failure. Failsafe: 22 methods, zero assertion failures, one error, zero skips. IdentityBootstrapIT.assignsGroupRolesAndResolvesLiveInheritedAuthority:1949 / lambda:1957 failed inserting a second Permission with the same action/resource pair, violating T_10_01_09_UK_02 (F_03,F_04). The new test fixture, not the production constraint, is defective. Subsequent assertions in that scenario were not executed to completion. Required verified JAR and evidence gate did not complete.

Registered in-scope CI repair under AGENTS.md: `fix(test): use distinct permission pairs in inheritance probes`; update only `src/test/java/dz/sh/hyflo/IdentityBootstrapIT.java` and append to `docs/ROADMAP.md`; no creates/deletes. Reuse the action but persist a distinct synthetic resource for the malformed permission; its code must still deliberately mismatch the resource/action pair. Retain the unsupported permission, both role links, all prior assertions, cleanup and database uniqueness constraints. No runtime or schema changes. Acceptance requires exact-SHA HyFloAPI Build with all 22 unit and 22 MySQL integration methods passing, zero failures/errors/skips and required evidence; no local execution claimed. No subsequent task selected.

### IDN-20 acceptance — 2026-11-26

Status: COMPLETED — implementation b1489b0a063027ac6097743434d6d9812f92f108, approved acceptance correction 5864b821c9582fbe7e1ed563649cc32eabf45ebd, exact accepted corrective SHA 1e40f4c5c845bd4973a5d6c44851fc4d0b18be6f, parent 5864b821c9582fbe7e1ed563649cc32eabf45ebd, tree 1b7ac9565f15e0716e36e8c6704654a28ce3d82f. [HyFloAPI Build #82 attempt 1](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/45783127003), verify job 139783188078 completed/success. Logs: Surefire 22/22 (5 authorization, 11 baseline, 6 authentication), Failsafe 22/22 (11 HyFloApiIT, 1 IdentityAuthenticationIT, 9 IdentityBootstrapIT, 1 IdentityAuthorizationIT), real MySQL 8.4 containers, zero failures/errors/skips. Mandatory build, test/JaCoCo/SBOM evidence and verified JAR upload passed; exact-SHA artifacts 15099810924 and 15099771138 listed unexpired. Optional OWASP scan skipped. The corrected unique-pair fixture and expanded negative-case and persisted concurrency assertions completed; source review plus CI establish registered group assignment/inheritance scope. Accept W33/W35, inherited GLOBAL portions of W36/W37/W39, group grant history portion of W38 only; retain remaining resource-owner, platform lifecycle/composition and initialized-schema provisioning residuals. No production or operational acceptance.

## IDN-21 — Own account profile consultation and email management

Status: PLANNED — owner Next/continue, 2026-11-26. Baseline 1e40f4c5c845bd4973a5d6c44851fc4d0b18be6f, Build #82 success. Dependencies: accepted IDN-02, IDN-04, IDN-05, IDN-10, IDN-11 and IDN-20 sequencing. Original IDN-11 / IDN-W07 residual, live IDN-21 (not a renumbering of historic design). Registration message: `docs(identity): accept inherited authorization and register own profile`. Implementation message: `feat(identity): consult own profile and change contact email`.

Minimum business mechanism: authenticated account reads its own profile and an eligible HUMAN account updates its own contact email using current local password re-verification. Reuse existing User email F_02, AuthenticationService, AuthenticationController, AuthenticationMapper, AuthenticationEvent, existing password encoder and bounded LoginAttemptLimiter. No new business configuration catalog or customer settings: user chooses contact email at runtime. Username, company, employee linkage, provider, type, status, credentials, roles and grants are not self-editable here. Email remains unverified contact data, never login identity, recovery authority, privilege or proof of mailbox ownership. No new mail delivery/verification or recovery workflow. Existing password/session management stays separate. Preserve /v1/me unchanged.

- File-owner prerequisite explicitly outstanding: User.profilePictureFileId (F_04) is a scalar reference; Foundation Infra File stores metadata/storage key but FileService has no ownership/authorized association or content-access contract. Do not expose an arbitrary file ID setter, file contents, storage key, or unvalidated reference. Profile picture upload/association/removal/readback remains an explicitly registered W07 residual pending selected Infra owner contract and appropriate reference validation/FK integration. No pretend full W07 closure. No cross-module access to Employee profile or modification of Employee email. No new entities, table, columns, cross-module imports or capability manifest changes.
- HTTP: GET /v1/me/profile returns 200 explicit OwnProfileResponse {userId,username,email,companyId,userTypeCode,userStatusCode}, live eligible LOCAL HUMAN or SERVICE account; POST /v1/me/profile/email accepts only {email,currentPassword}, returns 200 same DTO for changed or exact unchanged email. No userId/companyId selector or mass assignment, unknown body fields rejected with 400; no file field. Reject unexpected identity selectors on these operations (no target supplied); exact authenticated method allowlist; derive identity/session from SecurityContext and verify again in application. No company-grant prerequisite for own profile or platform privilege required; SERVICE read permitted, HUMAN only for change (403 otherwise). No reserved bootstrap account. No new permission, token claim or role seed. All responses no-store; safe 400/401/403/409/429/503, no SQL/email-owner/other account data or password in errors or DTO diagnostics. Use generic ACCOUNT_OPERATION_REJECTED for duplicate email only (MySQL duplicate key), 503 for evidence or other persistence failures. Rate-limit current password verification with existing direct peer/user/global budget; no new limiter or credential logs.
- Validate nonblank email, syntax and max 100 characters using existing Bean Validation conventions; reject reserved bootstrap email case-insensitively, whitespace and unsupported malformed request; preserve supplied valid email spelling (no silent normalization or case change), existing DB collation/UK_02 authoritative for collisions. No global email existence probe. Validate nonblank current password and existing bcrypt max 72 UTF-8 bytes before hashing; current supported credential belongs to caller. Same exact email is no-op only after successful password verification, no new success event. Add focused User.changeEmail named domain operation with required/length/reserved/active HUMAN invariants and existing field validation; no generic setter.
- Read transaction REPEATABLE_READ: requireOwnPrincipal, resolve live session/user through existing repository and ownsLiveSession, map safe projection inside transaction. Write READ_COMMITTED: authenticated context, lock User then current LoginSession then existing shared LOCAL provider gate, validate matching principal, live active session/account, provider and HUMAN eligibility before verification and again after potential blocking work; existing account lock serializes password changes, lifecycle, own revocation and concurrent profile updates. Use current credential check and no stale principal. Email update and evidence commit atomically; use DB uniqueness (including concurrent cross-account claim); no premature success on rollback. Preserve session/token validity on successful email update; username/password/hash, employee, picture, roles, grants and all other fields unchanged. Recheck live session immediately before mutation. No new session revocation or authorization widening.
- Existing AuthenticationEvent finite technical codes extend with PROFILE_EMAIL_CHANGED and PROFILE_EMAIL_FAILED (both <=24 characters), actor/user, provider, UTC microsecond timestamp and generated correlation. Record failed password confirmation after live eligibility check without recording submitted email or password; record success only for actual changed email. No previous/new email history stored, explicitly limited evidence; no new event table or generic Audit framework. Constraint/evidence failures roll back update and event; rejected duplicate has no committed success event. Preserve existing event semantics and constructor validation, no target-session FK for profile events.
- Exact create (2):
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/api/request/ChangeOwnEmailRequest.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/api/response/OwnProfileResponse.java`
- Exact update (11):
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/api/controller/AuthenticationController.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/api/mapper/AuthenticationMapper.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/application/service/AuthenticationService.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/domain/model/User.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/domain/model/AuthenticationEvent.java`
- `src/main/java/dz/sh/hyflo/platform/security/IdentitySecurityConfiguration.java`
- `src/test/java/dz/sh/hyflo/IdentityBootstrapIT.java`
- `src/test/java/dz/sh/hyflo/IdentityAuthenticationTest.java`
- `README.md`
- `docs/MODULES.md`
- `docs/ROADMAP.md`
- Delete none. Registration only docs/ROADMAP.md. No changes to schema, all 43 mappings, dependencies, workflows, configuration or existing route semantics. Existing architecture inventory remains accurate (same tables and ownership).
- Acceptance: preserve 22 unit/22 real MySQL integration methods; extend existing unit assertions and add one focused isolated HTTP/MySQL scenario in IdentityBootstrapIT (>=23 IT). Prove exact self projection, unprivileged HUMAN same-JWT read/change/readback, platform HUMAN own profile and SERVICE read-only, no cross-account or selector/body mass assignment, missing/forged/revoked session and ineligible account denial, invalid/reserved/overlong email, invalid/overlong password, wrong password generic 401 and attributed failed event, no-op with valid password, duplicate including foreign-owned account generic 409, same email race across accounts one winner/one conflict, concurrent same-account update serialized, no account/credential/session/grant side effect, successful event attribution/correlation and no personal/secret values, forced user update or event insert failure atomic rollback with unchanged prior email/event count, live authorization after logout/suspension, existing limiter 429, no-store/safe errors, runtime OpenAPI exact two methods and default deny. Retain all existing tests and manifest v6. Exact-SHA HyFloAPI Build must pass zero failures/errors/skips and retained test/JaCoCo/SBOM/JAR evidence. No operational or verified-email claim.
- Following candidate: authorized security history consultation (W42), then reconcile remaining platform lifecycle/composition, resource-owner and W07 picture integration dependencies before Identity baseline acceptance. No further task selected.

### IDN-21 implementation — 2026-11-26

Status: IN PROGRESS — bounded own profile/email implementation on registered baseline a45941ae7612336db7d2a24d08829259fd987802, [Build #83](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/45785929730) success. Two DTOs created; eleven registered paths updated; no deletes, schema, manifest, dependency or workflow changes. Existing `/v1/me` retained. Added focused HTTP/MySQL scenario and extended unit assertions; runtime results pending exact implementation-SHA Build. No local Java 25 or MySQL verification performed. W07 picture integration remains blocked by the Infra File owner contract; W42 history remains unselected.

### IDN-21 acceptance — 2026-11-26

Status: COMPLETED — exact implementation SHA ad94a9a1beedb079f350284acb19d8e510aef067, parent a45941ae7612336db7d2a24d08829259fd987802, tree f6ee20b1010cbff87cc3acb4387075143b2fa4b7. [HyFloAPI Build #84 attempt 1](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/45788013668), verify job 139799640249 completed/success. Logs confirm Surefire 22/22 (11 baseline, 5 authorization, 6 authentication), Failsafe 23/23 (11 HyFloApiIT, 1 IdentityAuthenticationIT, 1 IdentityAuthorizationIT, 10 IdentityBootstrapIT), real MySQL 8.4 containers, zero failures/errors/skips. Required build/test/JaCoCo/SBOM and verified JAR uploads passed; exact-SHA artifacts 15101302422 and 15101916216 unexpired when observed. Optional OWASP security scan skipped. Source and focused HTTP/MySQL scenario establish the registered W07 own-profile/contact-email slice: eligible self reads, password re-verification, same-token readback, SERVICE read-only, platform HUMAN self-service, protected selectors and input, event attribution, duplicate/concurrency, rollback, limiter and live session denial. Preserve profile-picture residual (Infra File owner), verified-email/recovery exclusions, existing manifest v6 and all previous evidence. No production or operational qualification.

## IDN-22 — Authorized Identity security history consultation

Status: PLANNED — selected for registration by owner Next, 2026-11-26. Exact reviewed baseline ad94a9a1beedb079f350284acb19d8e510aef067, Build #84 success. Historical IDN-W42 / original IDN-11 residual; live IDN-22 is new registered execution identity, not historical renumbering. Dependencies: accepted IDN-02/03/05/06/07/08/09/10/11/13, IDN-PLATFORM-01, IDN-15/16/17/18/19/20/21 as applicable to actual persisted evidence and authority. Registration message: `docs(identity): accept own profile and register security history`. Implementation message: `feat(identity): consult authorized security event history`.

Minimum business mechanism: read committed historical Identity security facts through seven explicit, bounded, read-only HTTP collections, separated into company-owned and platform-owned authority. Reuse six existing immutable event models, their save-only repositories (add only specific read methods), current live authorization services and capability registration. User-configurable roles and grants determine authorized readers; no role-name checks, caller actor selectors, universal administrator, new business catalog, search engine, audit entity, event duplication, export, aggregation, count, cross-module access or additional schema. Existing company and platform grant/membership history endpoints remain authoritative for those records, not replicated into a fabricated event stream. General Audit ownership and historical grant-revocation reason/correlation limitations remain separate.

- Company routes (exact GET methods, required positive companyId, optional afterId default 0, fixed ascending 100-row per-family keyset page, bare JSON list): `/v1/identity/security-history/authentication`, `/v1/identity/security-history/account-lifecycle`, `/v1/identity/security-history/employee-associations`. All require exact new company `security-history.read` through EffectiveAuthorizationService.requireCompanyPermission in the same read-only REPEATABLE_READ transaction; resolve live principal and company GLOBAL direct/eligible inherited permission before any history query or company existence disclosure. Use actual persisted event ownership: AuthenticationEvent joins its nonnull User and immutable owningOrganizationUnitId, excludes reserved hyflo-bootstrap; UserLifecycleEvent and UserEmployeeAssociationEvent filter recorded owningOrganizationUnitId AND target User immutable owner equality, exclude reserved bootstrap target; no current target active-state restriction (history survives suspension/disable), no current Employee/Organization private entity lookup, no actor-owner inference. Only the target's selected company history, never another company's records or unattributed logins. Actor ID is historical attribution, not authorization to inspect actor's separate account. No company grant from a platform role; no new foreign-recipient delegation exception.
- Platform routes (exact GET methods, optional afterId only, no companyId or target selector): `/v1/platform/security-history/role-definitions`, `/v1/platform/security-history/group-definitions`, `/v1/platform/security-history/capability-reconciliations`, `/v1/platform/security-history/unattributed-authentication`. Exact new independent `platform-security-history.read` via PlatformAuthorizationService.requireRead in the same read-only REPEATABLE_READ transaction, eligible live direct platform HUMAN authority only. RoleDefinitionEvent includes both platform and company role definition events because both are platform-managed shared definitions; GroupDefinitionEvent and CapabilityReconciliationEvent are platform-owned. Unattributed authentication returns ONLY AuthenticationEvent records with user IS NULL and exact LOGIN_FAILED code; no guessed username, email, account, session or company. No platform-wide read of attributed company authentication/lifecycle/employee events via this permission. Do not repurpose company authority or existing platform catalog read permission as history authorization. Explicit safe 400/401/403/503 and no-store; deny other HTTP methods and unsupported paths. Reject unexpected query selectors, repeated selector values, negative/overflow/malformed cursors before lookup, no request body or caller-supplied actor. Authorization precedes every protected read, even when a page would be empty; query scope in database, never retrieve global results then filter. Authorized empty list is not target-existence evidence. Read transaction snapshot semantics as in existing gates, no instantaneous in-flight cancellation claim.
- Explicit per-family immutable projections inside SecurityHistoryService and corresponding nested response records in SecurityHistoryResponse, mapped by SecurityHistoryMapper, never serialize domain/JPA objects. Common fields id, occurredAt (UTC Instant), correlationId; eventCode only where stored (capability event has no eventCode: fixed typed route, do not invent a stored code). Authentication adds eventCode, userId (known-company only), identityProviderCode, loginSessionId if present; no JWT, refresh secret/digest, username, email or credential metadata. Unattributed variant omits userId/loginSessionId entirely. Lifecycle adds eventCode, companyId, userId, performedByUserId, previousStatusCode, resultingStatusCode. Employee association adds eventCode, companyId, userId, performedByUserId, previousEmployeeId, resultingEmployeeId. Role definition adds eventCode, roleId, roleCode, displayName snapshot, platformRole, performedByUserId, nullable permissionId. Group definition adds eventCode, groupId, groupCode, displayName snapshot, enabled, performedByUserId. Capability reconciliation adds performedByUserId, manifestId, manifestDigest and stored insertedActionCodes/insertedResourceTypeCodes/insertedPermissionCodes as arrays decoded from validated newline-delimited snapshots; preserve historical values rather than recompute against current manifest. Keep null historical values, exact source IDs, UTC precision, correlated rename snapshots and retired definitions. Free-text reason intentionally omitted from the first read surface because it can contain caller-supplied sensitive data; controlled reason disclosure/export is an explicit residual, not claimed as complete forensic history. No raw secrets, login input, profile/contact data, arbitrary payloads or related account/employee details. DTO diagnostics must not print user-supplied labels, correlation or other history contents. Document precise response schema for each route with OpenAPI annotations if needed. No new event write during consultation.
- Repository query contracts: AuthenticationEventRepository.findCompanyPage(companyId,afterId,Pageable) and findUnattributedPage(afterId,Pageable); UserLifecycleEventRepository.findCompanyPage and UserEmployeeAssociationEventRepository.findCompanyPage with the same scoped arguments; RoleDefinitionEventRepository, GroupDefinitionEventRepository and CapabilityReconciliationEventRepository each findHistoryPage(afterId,Pageable). Explicit JPQL predicates and ORDER BY id ascending, PageRequest.of(0,100), no unbounded query/count. Use persisted IDs and event snapshots, map in the transaction; no lazy serialization or open-in-view. Retain all existing save methods, immutable event constructors, domain mappings and writes. No new table, column, association, database index or migration in this task; measurable query tuning deferred.
- Capability manifest v7: add exactly security-history.read and platform-security-history.read (40 total: 18 company, 22 platform), independent resource codes and existing read action, deterministic digest via current manifest mechanism. Add the platform code to implemented READ set, not catalog writes; maintain existing direct platform continuity policy. Add both to corresponding explicit bootstrap initial subsets; internal company-only synthetic setup now 18, fresh HTTP setup 18 company/22 platform. Existing initialized schema: reconciliation inserts definitions only, not role links or grants; no automatic privilege grant, no bypass of assigned platform composition guards, no production migration or recovery. Existing initialized-schema provisioning and continuity implications remain explicit prior residual; no claim of upgrade readiness. Existing direct/group delegation and foreign catalog-only allowlist remain unchanged. Runtime administrators configure eligible role associations/grants through existing authorized mechanisms.
- Exact create (4):
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/api/controller/SecurityHistoryController.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/api/response/SecurityHistoryResponse.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/api/mapper/SecurityHistoryMapper.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/application/service/SecurityHistoryService.java`
- Exact update (15):
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/infrastructure/persistence/repository/AuthenticationEventRepository.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/infrastructure/persistence/repository/UserLifecycleEventRepository.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/infrastructure/persistence/repository/UserEmployeeAssociationEventRepository.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/infrastructure/persistence/repository/RoleDefinitionEventRepository.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/infrastructure/persistence/repository/GroupDefinitionEventRepository.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/infrastructure/persistence/repository/CapabilityReconciliationEventRepository.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/application/service/CapabilityManifest.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/application/service/IdentityBootstrapService.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/application/service/PlatformAuthorizationService.java`
- `src/main/java/dz/sh/hyflo/platform/security/IdentitySecurityConfiguration.java`
- `src/test/java/dz/sh/hyflo/IdentityBootstrapIT.java`
- `README.md`
- `docs/ARCHITECTURE.md`
- `docs/MODULES.md`
- `docs/ROADMAP.md`
- Delete none. Registration changes docs/ROADMAP.md only. Preserve 43 entity mappings, original histories, other modules, Java 25/MySQL configuration, dependencies, CI and existing routes. No domain-model changes. New service/mapper/controller/response file only for history; no generic framework or additional services. Do not split implementation without owner approval.
- Acceptance: retain existing 22 unit and 23 real MySQL IT methods; extend existing manifest/bootstrap/reconciliation and route assertions and add one focused HTTP/MySQL scenario in IdentityBootstrapIT (>=24 IT). Existing exact lists, supported count 40, reconciliation unrelated synthetic definition count 41, catalog page tail 43 where existing fixture counts assume 38/39/41; verify all affected counts and preserve test meaning, not blindly replace constants. Internal bootstrap company-only count 18, fresh HTTP exact 18/22, manifest ID v7, digest, role composition/delegation/continuity checks remain. Verify all seven actual HTTP methods, exact OpenAPI response schemas and allowed parameter lists; default deny other paths/methods. Use synthetic company and foreign company, active direct and inherited authorized company readers, users with no history permission (including catalog/read-only authority), platform authorized and platform without history permission, SERVICE and invalid/revoked/suspended session/principal. Verify absence of permission before any existence/count/empty page disclosure (wrong/nonexistent/ineligible company same safe denial), cross-company row exclusion, platform cannot read company history absent independent company grant, company cannot read platform history, and known/unknown authentication separation including bootstrap exclusion. Seed actual events through existing workflows where available, preserve role rename pairs, retired and disabled target history, selective-revoke session link, previous/result status and employee IDs, capability manifest/digest/inserted snapshots; assert exact persisted per-family projections with no raw reason, secrets, related private records, fabricated event code or diagnostic disclosure. At least one family >100 records with interleaved foreign IDs; verify page sizes, ascending unique cursor, next-page no duplicates and empty tail, malformed/repeated selectors and no count. Verify same-JWT permission gain/loss and membership/grant retirement/revocation through live authorization; company owner eligibility and platform direct grant independently rechecked. Assert event rows and account/credential/grant/session state unchanged by authorized and denied consultations; simulate repository read failure if feasible within existing fixture tooling and require safe 503/no partial data; otherwise explicitly record missing proof and do not claim it. Exact-SHA HyFloAPI Build must pass zero failures/errors/skips with retained real MySQL/test/JaCoCo/SBOM/JAR evidence. No local or runtime implementation claimed by registration.
- Following candidate: reconcile remaining Identity baseline blockers (platform-managed account lifecycle, safe assigned-platform role composition and initialized-schema capability provisioning, resource-owner authorization and W07 picture ownership; controlled reason disclosure only if separately admitted). Do not select baseline acceptance while these remain unresolved. No next task selected.

### IDN-22 implementation-envelope correction — 2026-11-26

Status: PLANNED — owner explicitly approved the bounded correction on 2026-11-26. Registered baseline 1aa467a38ce1d8ca716c3ce21935e2d578fbbdf5, parent ad94a9a1beedb079f350284acb19d8e510aef067, tree b8ef4a22e9194c30184a06fad5fef7cdd0ffc6ff; [HyFloAPI Build #85](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/45789574287) completed/success. Source review at the exact baseline found that IdentityAuthorizationIT.EXPECTED explicitly enumerates the existing 17 company permissions and is reused by nine acceptance assertions, including effective permissions, catalog pagination and direct delegation. The original IDN-22 update allowlist inadvertently omitted this file; manifest v7 would otherwise invalidate these expectations.

Approved additional implementation update: `src/test/java/dz/sh/hyflo/IdentityAuthorizationIT.java`. Add `security-history.read` in the correct sorted position in EXPECTED and adjust only dependent assertions if necessary to reflect the intended 18-company-permission baseline; preserve all existing authorization, foreign-recipient, pagination and delegation tests and their security meaning. No production-code expansion, new tests outside registered scope, changes to test execution, or weakening of assertions. Corrected implementation envelope: original 4 creates / original 15 updates plus this one update (16 total) / 0 deletes, 20 files total. Original registered implementation commit message, dependencies, all other acceptance requirements, 43 JPA mappings and existing exclusions remain unchanged. This is the one owner-approved correction/approval commit; update only docs/ROADMAP.md, append-only, message `docs(identity): approve security history test envelope correction`. No implementation in this approval commit; proceed with IDN-22 implementation only after this exact-SHA registration correction Build succeeds and owner selects Next. No subsequent task selected.


### IDN-22 implementation submission — 2026-11-26

Status: IN PROGRESS — owner-selected Next after approved envelope correction 7753a00af0e2acf8f39e4b8f953b7cb703f4b1bc, [HyFloAPI Build #86](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/45801928800) completed/success. Implemented registered seven read-only scoped collections, two independent permissions and manifest v7, existing event repositories and explicit safe response projections; 4 creates / 16 updates / 0 deletes, no changes to 43 domain mappings, schema, dependencies, workflows or configuration. Extended existing exact inventory assertions and added focused HTTP/MySQL security-history scenario, including synthetic interleaved history, real workflow evidence, explicit DTO/OpenAPI, scope denial, same-token revocation and read-only state checks. A malformed persisted snapshot probes safe 503; repository transport/read failure injection is not established. No local Java 25 compilation or MySQL execution claimed; exact-SHA CI and full acceptance review remain required. Existing initialized-schema provisioning, platform account lifecycle/composition, resource-owner and W07 picture residuals remain outstanding. No subsequent task selected.

### IDN-22 acceptance — 2026-11-26

Status: COMPLETED — exact implementation SHA c1cf897d57db56e89f6c8f948f864e9ff2fd01b2, parent 7753a00af0e2acf8f39e4b8f953b7cb703f4b1bc, tree 406f766f8e785ae3a177655b38f6ca3d39b528f4. [HyFloAPI Build #87 attempt 1](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/45803712977), verify job 139853295094 completed/success. Actual logs: Surefire 22/22 (11 baseline, 5 authorization, 6 authentication), Failsafe 24/24 (11 HyFloApiIT, 1 IdentityAuthenticationIT, 11 IdentityBootstrapIT, 1 IdentityAuthorizationIT); real MySQL 8.4 containers, zero failures/errors/skips. Mandatory build, test/JaCoCo/SBOM evidence and verified JAR uploads passed, artifacts 15107843443 and 15107418931 unexpired when observed. Optional OWASP scan skipped. Source review and focused passing HTTP/MySQL scenario establish W42 for the seven registered collections, dedicated live company/platform gates, interleaved foreign-row exclusion, historical and unattributed projections, keyset pagination, exact OpenAPI fields and parameters, same-token permission changes, unchanged persisted state, safe errors and malformed-snapshot 503. Employee association and interleaved event fixtures are synthetic; direct repository read-failure injection was not established (conditional probe in registration), and group retirement history was demonstrated after membership revocation rather than as an isolated history-access loss probe (existing IDN-20 verifies independent inheritance retirement behavior). No claim of complete forensic history, controlled reason disclosure, deployment or operational acceptance. Preserve all prior records and the remaining W07, W37/W39 resource-owner, platform lifecycle/composition and initialized-schema provisioning residuals.

### Identity baseline residual reconciliation — 2026-11-26

W42 is accepted within IDN-22. Do not declare all 42 original workflows complete: W07 picture management still depends on an authorized Infra File contract; W37/W39 engineering resource authorization still depends on actual Organization/Topology/Assets owner contracts; W41 remains cross-cutting and general Audit ownership and historical grant-revocation evidence limitations remain explicit. Company lifecycle excludes accounts with any platform grant history; platform-account lifecycle/reset/session revocation requires a dedicated scope and continuity protection. Assigned platform role composition and retirement currently use a blanket non-ended grant prohibition (PlatformRoleAdministrationService), even where an independent durable administrator and bounded delegation would make a change safe. IDN-18 already has prospective grant-revocation continuity under the exclusive LOCAL provider gate. Select safe assigned-platform role composition/retirement first, reusing that authority mechanism, without introducing a new permission or an upgrade escape hatch. Then separately address controlled initialized-schema provisioning and protected account lifecycle (sequence subject to next source/acceptance review). Reconciliation inserts definitions only; an already initialized older manifest may have no principal holding newly implemented capabilities and may be blocked by the full continuity requirement. Do not silently grant missing rights, reopen setup, relax continuity or invent recovery. Trusted provisioning/recovery requires a separately authorized design. Resource-owner and file-owner tasks remain dependency-gated. No final Identity baseline acceptance selected.

## IDN-23 — Safe assigned-platform role composition and retirement

Status: PLANNED — owner Next selects registration, 2026-11-26. Exact baseline c1cf897d57db56e89f6c8f948f864e9ff2fd01b2, Build #87 success. Dependencies: accepted IDN-PLATFORM-01, IDN-15/16/17/18 and IDN-19/20/22 as applicable; preserve existing role, grant, company and group contracts. Registration message: `docs(identity): accept security history and register safe platform role changes`. Implementation message: `feat(identity): safely change assigned platform roles`. Historical W24/W25/W26 residual; live IDN-23 does not renumber original packages.

Minimum business mechanism: permit authorized runtime administrators to add/remove supported permissions and retire enabled platform roles with existing non-ended platform grants only when delegation and prospective administrator continuity are demonstrably safe. Roles and their bundles remain runtime configurable. Reuse existing three POST routes, Role, RolePermission, PlatformRoleGrant, immutable RoleDefinitionEvent, existing exact permissions and provider-serialized transactions. No new endpoint, permission, DTO, entity, schema, migration, generic policy framework or production upgrade. Manifest v7 remains 40 (18 company/22 platform). Keep existing unassigned role behavior, company role composition/retirement guards, direct grant assignment/revocation, role rename, resource scope and membership behavior unchanged.

- Existing routes: POST /v1/platform/roles/{roleId}/permissions/{permissionId}/associate, /remove, and POST /v1/platform/roles/{roleId}/retire. Exact independent permissions platform-role-permission.associate, platform-role-permission.remove, platform-role.retire before selected role/permission discovery; existing safe 400/401/403/409/503/no-store and success 204/204/200, existing explicit DTOs/reason and lifecycle evidence. No new routes or capability definitions. Role discriminator and code immutable; only enabled role may change; duplicate association/missing removal/repeated retire remain conflicts.
- Reuse PlatformAuthorizationService.requireCatalogWrite, READ_COMMITTED and existing actor User -> current LoginSession -> exclusive LOCAL provider -> actor grants/roles/permission links -> target Role and selected Permission/link locks. Keep exclusive provider across decision, write and evidence. It serializes admitted catalog/reconciliation/platform grant mutations and company writes; protected account lifecycle remains prohibited, own password change only replaces a supported hash with another supported hash (does not remove credential or disable user). Do not introduce locks on unrelated candidate User rows after provider acquisition; avoid inversion with existing actor/account lock order. Validate exact live actor/session and operation again after blocking locks and immediately before mutation; evaluate current microsecond UTC instant for grant validity/continuity; re-evaluate prospective conditions at final decision. If contention or evidence/persistence failure, safe rollback. No stale JWT roles or name-based administrators.
- If platform role has no non-ended grants retain existing role editing semantics. If it has any non-ended grant (future starts included; ended or revoked history alone does not restrict), require actor's durable exact operation under active nonexpiring direct platform grants with eligible LOCAL HUMAN user and supported credential; finite/future/ended/revoked/disabled/over-cap histories do not contribute. Association additionally requires actor already holds the exact added supported platform capability through durable authority before mutation, not prospective authority; no privilege amplification, including self/other grant holders. Reject non-ended future-start/finite/revoked-in-future synthetic/unsupported temporal grants for addition until separately admitted (existing future-grant denial retained). Add repository count query on selected role for non-ended grants whose validFrom > now, validTo is nonnull, or revokedAt is nonnull; no global grant scan or new data model. Existing associated bundle must not contain malformed, unsupported or company links when expanding an assigned platform role; empty bundle after legitimate removal can be repaired. Removals of malformed/unsupported links remain possible for remediation subject to operation and continuity; never delete the Permission definition. Retirement preserves all role permission links and grants/history. No physical role deletion or cascade.
- Prospective continuity: refactor existing PlatformAuthorizationService.durablePermissions into one shared calculation with optional excluded grant ID, excluded role ID (retirement) or exact excluded role/permission link (removal); retain existing 1000-candidate guard, live user/role checks, direct nonexpiring effective grant validity and structural permission validation for grant operations. Filter by exact link identity, not permission code globally; the same permission through another eligible role still counts. Exclude entire target role only for retirement. Reuse existing PlatformRoleGrantService credential-qualified durable administrator candidate search via package-private boolean helper used by existing assign/revoke continuity and PlatformRoleAdministrationService; preserve existing grant behavior and exception semantics. No new service or generic abstraction. Require an eligible supported-credential HUMAN with all 22 implemented platform permissions after the proposed removal/retirement; for assigned-role addition require existing continuity (addition of already-held supported capability cannot reduce it). No combination of partial users, group/company grants, retired/expired/future/finite/revoked candidates or unsupported credentials counts. For assigned-role removal/retirement actor must still possess the operation through prospective durable authority, preventing self-lockout of the authorizing operation; actor may deliberately lose other permissions provided continuity survives. Retain existing post-retirement live operation recheck and add equivalent post-mutation check for assigned role changes if needed, without allowing authority from the new link to authorize its own insertion. Evaluate before writes rather than depending on stale persistence context or implicit flush to simulate prospective state. Existing full-continuity requirement is not relaxed for old initialized manifests: no missing-capability bootstrap/recovery in this task.
- Preserve current company role rules exactly, including own/non-ended group addition restrictions, foreign catalog-only allowance, bootstrap-role retirement restriction; no company-to-platform or group-to-platform authority. Preserve current platform grant assignment bound and revocation evidence. Atomic link insertion/deletion or role retirement and RoleDefinitionEvent record with current actor/time/correlation/reason and selected permission where applicable; history reads (IDN-22) continue to expose immutable existing snapshots. No new event code/table. Existing legacy assigned-role conflict tests remain where continuity/unsupported temporal rules still deny; change only the specific old blanket-guard expectation for safe limited assigned-role removal in IdentityBootstrapIT.managesPlatformRoleGrants... to assert actual 204, same-JWT loss of platform-role.read, then safe reassociation and same-JWT restoration before original grant revocation rollback/continuity checks. Do not weaken prior negative cases.
- Exact create (0), update (9), delete (0):
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/application/service/PlatformRoleAdministrationService.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/application/service/PlatformAuthorizationService.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/application/service/PlatformRoleGrantService.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/infrastructure/persistence/repository/PlatformRoleGrantRepository.java`
- `src/test/java/dz/sh/hyflo/IdentityBootstrapIT.java`
- `README.md`
- `docs/ARCHITECTURE.md`
- `docs/MODULES.md`
- `docs/ROADMAP.md`
- Registration updates docs/ROADMAP.md only. No new JPA mappings (43), configuration, manifest, dependency, workflow, controller/DTO, new service or production changes. Existing PlatformRoleAdministrationService constructor adds only the existing PlatformRoleGrantService collaborator; no cyclic dependency. Reuse PlatformRoleGrantService existing credentials repository and candidate query. All related source and test inventory reviewed at baseline; no other test references to these service constructors found in inspected IdentityAuthorizationTest/IT and HyFloApiIT.
- Acceptance: retain 22 unit and 24 real MySQL IT methods, add one focused HTTP/MySQL scenario in IdentityBootstrapIT (>=25 IT) and adjust the single superseded blanket restriction as described; retain exact manifest, route, 43-entity and historical assertions. Demonstrate independently gated operations, invalid/missing IDs, duplicate/missing association, company/platform link separation, malformed/unsupported link rejection and safe removal, ordinary unassigned behavior unchanged. Assigned enabled role with active direct grant: authorized addition/removal changes actual protected read/write availability on unchanged JWT; actor without durable added permission denied even with associate capability, actor with only finite operation denied, self-amplification rejected, future/finite fixture expansion denied, ended/revoked-only history not a blocker. Prospective continuity: sole full admin cannot remove required permission or retire role; multiple partial users cannot satisfy; finite/future/disabled/revoked/unsupported-credential/over-cap candidate cannot substitute; same permission through another durable role counts; independent full durable admin survives allowed removal/retirement; actor cannot remove its only durable authorization for the operation; legitimate retirement revokes effective role authority without altering grant/link history. Preserve existing grant assignment/revocation continuity and company/group/foreign delegation tests. Verify two competing destructive changes on different roles with different actors cannot eliminate final full durable administrator (one succeeds, other safely rejects/rolls back; persisted continuity, links/roles/grants and attributable events read back); duplicate concurrent changes and grant assignment/revocation versus composition/retirement serialize safely, no newly issued grant against stale role bundle. Force link insert/delete, role update or event insert failure as applicable; assert rollback and unchanged history plus same-JWT authority. Test live session expiry/revocation/permission removal and no secret errors, actual IDN-22 evidence of actor/permission/correlated event, exact OpenAPI remains unchanged. Required exact-SHA HyFloAPI Build with all tests passing zero failures/errors/skips and retained test/JaCoCo/SBOM/JAR; no local or runtime claim by registration. No later task selected.
- Following candidate: controlled initialized-schema capability provisioning and platform-account lifecycle residual design; reconcile current authority and owner dependencies before registration. Do not execute automatically.


### IDN-23 implementation submission — 2026-11-26

Status: IN PROGRESS — owner Next after exact registration SHA bbd6100b6283c247a76abee15d97e5848b7e0a29, [HyFloAPI Build #88](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/45805310958) completed/success. Implemented prospective durable platform authority exclusions, shared credential-qualified continuity evaluation, temporal-grant query, assigned-role addition/removal/retirement checks and retained provider serialization/evidence. Exact 0 create / 9 update / 0 delete envelope; 43 mappings, manifest v7 (40 permissions), routes, company/group guards, workflows and toolchain unchanged. Updated prior superseded safe-removal assertion and added focused HTTP/MySQL scenario for live gates, finite/future/ended/revoked grants, no escalation, invalid/disabled/over-cap candidates, exact-link union, same-token read/write changes, atomic link/event/role failure, duplicate and competing destructive changes, assignment/retirement ordering and history. No local Java 25 compilation or MySQL execution established. Full acceptance and any missing concurrency, temporal, error and OpenAPI proof subject to exact-SHA CI and acceptance review; no production or operational claim. Initialized-schema provisioning, platform account lifecycle and resource/file-owner dependencies remain outstanding. No subsequent task selected.


### IDN-23 CI repair — 2026-11-26

Status: IN PROGRESS — owner Fail; exact implementation d19cf06e6255e9e36859ac2ca07004c66a232a84, parent bbd6100b6283c247a76abee15d97e5848b7e0a29, tree 24483b4913c0442061c26fe081a38e5d666cbbed. [HyFloAPI Build #89 attempt 1](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/45808123255), verify job 139868624350 failed at Failsafe: 25 IT, 1 failure, 0 errors/skips. IdentityBootstrapIT.managesRoleLifecycleWithLiveAuthorityAndAtomicEvidence:1265 expected 409 but received 200 when retiring a platform role with a future synthetic grant. This legacy blanket prohibition was superseded by IDN-23's registered prospective retirement policy: future grants count as non-ended, but temporal fixture rejection applies to addition, not retirement with durable actor operation and complete surviving administrator. The old test expectation was overlooked during implementation. Preserve the future company bootstrap-role retirement conflict, sole-administrator denial and assigned-role temporal addition denial. Corrective commit message: `fix(identity): align future-grant retirement acceptance with IDN-23`. Exact in-scope repair: 0 creates / 2 updates / 0 deletes (src/test/java/dz/sh/hyflo/IdentityBootstrapIT.java and append-only docs/ROADMAP.md). Replace the stale assertion with positive retirement, persisted disabled state, unchanged complete future grant row and role-link count, exactly one lifecycle event, repeated retirement conflict without extra evidence, continued actor read authority, and explicit temporal addition conflict before retirement. All other test cases and production code, mappings, manifest, workflows and configuration remain unchanged. Source-level checks only; exact corrective-SHA Build remains required for acceptance. No subsequent task selected.


### IDN-23 acceptance — 2026-11-26

Status: COMPLETED — exact corrective SHA b0133c1e562d0882a92abb718bae276e355a76b6, parent d19cf06e6255e9e36859ac2ca07004c66a232a84, tree 941a98820de741ba76f4fe7b1be9910e71732dad. [HyFloAPI Build #90 attempt 1](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/45809928389), verify job 139874808319 completed/success. Actual logs: Surefire 22/22 (11 baseline, 5 authorization, 6 authentication); Failsafe 25/25 (11 HyFloApiIT, 1 IdentityAuthenticationIT, 12 IdentityBootstrapIT, 1 IdentityAuthorizationIT); zero failures/errors/skips. Mandatory verification, POM/dependency metadata, test/JaCoCo/SBOM and JAR steps passed; verification artifact 15112546478 and JAR 15112701392 unexpired when observed; optional OWASP scan skipped. Source and focused HTTP/MySQL acceptance cover durable pre-existing operation/added capability, prospective exact-link/role exclusion, single complete administrator, temporal expansion denial, safe future-grant retirement with unchanged grant rows, same-token authority, rollback of link/event/role writes, duplicate and competing destructive changes, assignment versus retirement, and runtime OpenAPI. The existing grant-revocation race test and shared exclusive LOCAL gate support serialization; a dedicated mixed revocation-versus-composition race and session-expiry-during-blocking-lock scenario were not independently observed. This is bounded software acceptance of IDN-23, not certification of every concurrency interleaving, initialized-schema upgrade, production deployment, or operational acceptance. Preserve the 43 mappings, v7 manifest, company/group authorization, and remaining Identity obligations.

## IDN-24 — Controlled initialized-schema capability provisioning (decision gate)

Status: BLOCKED — candidate selected for preflight by owner Next on 2026-11-26, not an executable implementation envelope. Baseline b0133c1e562d0882a92abb718bae276e355a76b6, Build #90 success. Depends on accepted IDN-PLATFORM-01, IDN-15/16/18/23, and existing approved persistent platform authority (Option B). IDN-24 is the next unused sequential Identity task ID; original W-workflow mappings remain unchanged.

Source-backed conflict: CapabilityReconciliationService.reconcile inserts exact manifest definitions and reconciliation evidence only; PlatformRoleAdministrationService.validateAssignedChange requires durable pre-existing added permission and existing complete administrator continuity for assigned-role additions; PlatformRoleGrantService.assign likewise requires durable authority over the target bundle and existing complete continuity. PlatformAuthorizationService.implementedPermissions currently includes all 22 platform capabilities, irrespective of when an initialized installation was created. Older initialized schemas lacking even one newly implemented platform permission can therefore have no complete administrator; older installations may also lack reconciliation authority itself. IdentitySetupService.initialize rejects populated roots and PlatformRoleGrantService.provision is bootstrap-only. Reconciliation is not grant provisioning. Existing role names, company GLOBAL, setup secrets, attribution actor, configuration-designated standing authority, CLI/SQL and automatic startup elevation are not approved alternatives under Option B and the retained decisions. No actual populated installation or production data has been reported; this is a software contract gap, not an observed production incident.

Owner decision required before implementation registration:
- Recommended development-first disposition: explicitly defer initialized-schema capability upgrades/recovery to production preparation; continue using only owner-authorized disposable fresh-schema fixtures/first-use HTTP initialization for functional validation. No database reset is authorized by this record. Preserve fail-closed behavior and register protected platform-account lifecycle separately after the owner disposition, with fresh-schema manifest/continuity proof. Do not claim upgrade readiness or support existing populated installations.
- Alternative: authorize a distinct persistent, HTTP-based planned-upgrade authority design. Specify which pre-upgrade eligible platform principal(s) may approve the exact manifest delta, which persistent pre-upgrade authority evidence is trusted, recipient/role selection, independent approval if required, expiry/replay protection, and immutable actor/decision/grant evidence. This is an explicit privilege-provisioning exception, not automatic reconciliation or ordinary self-escalation. A planned upgrade must retain a complete qualified administrator in the resulting manifest and never grant arbitrary/company permissions. Installations without a pre-authorized live eligible authority remain blocked; separate lost-authority recovery requires explicit owner decision. No setup-secret reuse or configuration-standing privileged identity. No implementation path or schema change selected until the policy is approved and an exact create/update/delete allowlist, commit message and real MySQL acceptance matrix are registered.

Any subsequently authorized implementation must preserve disjoint platform/company scope, existing grant histories, durable actor/session/credential checks, provider serialization, exact manifest identity/digest, safe denial of unauthorized or replayed provisioning, atomic evidence and rollback, and prospective administrator continuity. Validate with synthetic prior-version and current-version schemas; never require real production data. No recovery or lifecycle permission added by this preflight. Protected platform-account lifecycle/reset/session revocation remains the following candidate; W07, W37/W39, general Audit/W41 residuals remain dependency-gated. No subsequent task selected.

Registration/acceptance gate commit: `docs(identity): accept safe role changes and record provisioning authority gate`. Exact scope 0 creates / 1 update / 0 deletes: append-only docs/ROADMAP.md. No implementation, migration, manifest, permission, route or workflow change. Stop after exact-SHA CI startup.


### IDN-24 owner disposition — 2026-11-26

Status: DEFERRED to production preparation — owner explicitly approved Option A and requested protected platform-account lifecycle registration after CI verification. Exact decision-gate baseline 4ba9dc3472e07d8f605c8b470d9a2b0160fdc737, parent b0133c1e562d0882a92abb718bae276e355a76b6, tree 137768b828cbaffb663b1ddec56233f6a2c82338. [HyFloAPI Build #91 attempt 1](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/45811181232), verify job 139879166948 completed/success. Actual logs: 22 Surefire and 25 Failsafe tests, zero failures/errors/skips; mandatory verification, metadata, test/JaCoCo/SBOM and JAR steps passed, artifacts 15112882684 and 15114630246 unexpired when observed; optional scan skipped. Preserve IDN-23 acceptance. Functional development uses only authorized disposable fresh schemas and existing secured first-use HTTP setup; no reset of existing data, setup reopening, automatic privilege expansion, migration, release or deployment authorized. Initialized-schema upgrade and lost-authority recovery require explicit production-preparation policy and implementation before production adoption; existing reconciliation remains definition-only and continuity remains fail closed. The previous blocked record is historical, not deleted.

## IDN-25 — Protected platform-account lifecycle management

Status: PLANNED — owner approved registration only, 2026-11-26. Dependencies: accepted IDN-05/06/07 (account lifecycle, credentials, session revocation), IDN-PLATFORM-01, IDN-18, IDN-22 and IDN-23; IDN-24 explicitly deferred. Baseline 4ba9dc3472e07d8f605c8b470d9a2b0160fdc737, Build #91 success. Registration message: `docs(identity): defer upgrade provisioning and register protected account lifecycle`. Implementation message: `feat(identity): manage protected platform account lifecycle`. Preserve historical W-workflow IDs; this is the next unused sequential IDN identity, not a new baseline acceptance.

Minimum business mechanism: in the existing User Management screen/API, an independently authorized platform operator selects an existing protected account and suspends, reactivates, disables, resets an eligible existing credential, or revokes live sessions. Protected means any persisted PlatformRoleGrant history, including ended/revoked-only; no reclassification or return to company administrative control. Reuse User, UserStatus, LocalCredential, LoginSession, UserLifecycleEvent, UserAdministrationService and Controller, PlatformAuthorizationService and PlatformRoleGrantService; add no entity, DTO, new service, separate account registry, fixed role, workflow engine or upgrade escape hatch. Existing company-owned user selection/read and platform grant history remain unchanged; no global account discovery, new create/activate path, arbitrary employee/company transfer, permission/grant mutation or platform access to engineering/company data. Runtime administrators configure role permissions and select recipients. Promotion remains through accepted IDN-18, after ordinary account activation.

- Five independent bearer-only POST routes within existing UserAdministrationController: /v1/identity/users/{userId}/platform-account/suspend, /reactivate, /disable (UserLifecycleRequest, UserAccountResponse 200 via existing mapper); /platform-account/credential/reset (LocalCredentialRequest, 204); /platform-account/sessions/revoke (UserLifecycleRequest, 204). Exact corresponding permissions platform-user.suspend, platform-user.reactivate, platform-user.disable, platform-credential.reset, platform-login-session.revoke. No company selector, caller-controlled actor, token, role or status parameter. Existing error/no-store/ProblemDetail contract and exact method allowlist, 400 invalid request, 401 unauthenticated, 403 missing authority/unknown or ineligible target, 409 lifecycle/continuity conflict, 503 storage/lock/evidence failure. Reuse current controller execute/transition mapping and rejection classes. Reject secrets in reason, never echo password/hash/token. Add exact routes to IdentitySecurityConfiguration; do not relax default deny or existing company guards.
- Manifest v8 adds only these five implemented capabilities (45 total: 18 company/27 platform); add exact constants to PlatformAuthorizationService implemented and exclusive catalog-write sets, and explicit fresh HTTP bootstrap platform subset. Preserve existing 18 company-only synthetic initialization, all 40 previous definitions, labels/digest convention, reconciliation without grants and no changes to older initialized schemas. No new business status or new permission for general recovery. Initial role remains installer-configured and is not an authorization rule.
- Write READ_COMMITTED: exact live permission before protected target lookup; require eligible LOCAL HUMAN actor, supported credential and exact durable operation from direct current nonexpiring grants, not finite/group/company authority. Reuse exclusive LOCAL provider gate and actor User -> actor LoginSession -> LOCAL provider -> actor grant/role/link locks, then selected target User lock; recheck live session, exact operation and durable authority after blocking work, including password encoding, before mutation/evidence. Reuse current target user/session writer serialization against login, refresh, own password change, company writes, role/grant/membership mutation; safe rollback on lock inversion/contention rather than weakening locks. Do not lock unrelated candidate users after provider acquisition. Target must be distinct persisted nonreserved LOCAL HUMAN with actual platform grant history and enabled provider. Deny ordinary company-only accounts, SERVICE, reserved actor and self; retain all company mutation prohibitions for any platform history. Status rules: ACTIVE -> SUSPENDED, SUSPENDED -> ACTIVE only with supported existing credential, ACTIVE/SUSPENDED -> DISABLED terminal; no pending promotion/recovery. Reset existing credential only for ACTIVE/SUSPENDED (including unsupported existing hash repair with valid replacement); no credential initialization, same-password replacement, disabled target reset or status change. Reuse existing length/UTF-8/reason checks and encoder; suspend, disable and reset revoke every unrevoked target session under existing account lock (including expired unrevoked rows as existing policy); standalone revoke only actual live sessions, reject no live sessions, keep status unchanged. Refresh tokens cannot revive revoked sessions; no physical deletion of session/token/grant rows.
- Continuity: extend existing package-private PlatformRoleGrantService.hasDurableAdministrator helper with optional excluded user ID, filtering that identity before the same supported-credential/direct-nonexpiring complete-authority calculation; keep old overload and existing callers unchanged. Suspend/disable and credential reset require a complete eligible administrator other than target (all 27 platform permissions, actual effective resolver and 1000-history cap); reactivation/session revoke require existing complete administrator and no upgrade/recovery loophole. Exclude whole target identity before mutation, not individual role, and re-evaluate under provider lock before status/hash/session mutation. Reset also requires actor's existing supported credential and durable operation; administrative knowledge of target password is privileged, not ordinary platform scope.
- Credential-reset anti-amplification boundary (conservative engineering choice): actor must have direct active nonexpiring, nonrevoked grant of every enabled platform role in target's non-ended grant history, including future/finite rows; deny malformed/unsupported/cross-authority bundles and over-cap history, require exact role identity and supported bundle rather than role-name/permission-count comparison. This intentionally prevents a reset-only operator acquiring a more privileged principal. For every non-ended company grant of the target (including future grants), require GLOBAL scope with null resource ref, enabled supported company role, actor and target both owned by that exact company, and actor already holds the same direct company role in that company through active nonexpiring nonrevoked authority; require eligible company under existing owner contract and structurally valid supported company links. Reject unsupported resource/foreign/malformed authority or unproved coverage; no company inheritance is available to a platform-history target under current EffectiveAuthorizationService. Add one bounded query in UserRoleGrantRepository for target non-ended company grant rows across all scopes/companies (max 1001, fail closed above 1000); use existing per-company candidate query for actor, and existing bounded PlatformRoleGrantRepository.findCandidates and RolePermissionRepository.findForRoles. Never ignore future grants or infer equality from labels. Revalidate the coverage at final decision under exclusive provider/target locks. This deliberately blocks resetting an initial administrator whose unique nonexpiring company role cannot be covered by the actor, and does not permit an operator to obtain new company authority via reset. Preserve legitimate own-password change; do not invent an exception to grant restrictions. Reuse existing trusted administrator-supplied password handover semantics; this is not independent target identity proof, secret delivery, forced-password-change, credential recovery when no complete administrator exists, or a guarantee against a trusted operator retaining a supplied secret. Stronger target-controlled recovery and uncovered privileged resets remain separately admitted security/production-preparation residuals. Do not broaden company reset semantics or introduce a new recovery token workflow here.
- Evidence: reuse existing immutable UserLifecycleEvent SUSPENDED/REACTIVATED/DISABLED/CREDENTIAL_RESET/SESSIONS_REVOKED, actual target owner snapshot, previous/resulting status, authenticated distinct actor, UTC time, reason and correlation, one event in same transaction. No new event type or schema. Existing company-scoped IDN-22 history retains target company attribution; no new platform history export. Roll back target status, credential hash/time, sessions and event together on failure. Keep role/grant/group histories untouched; no automatic deletion or revocation of grants on suspension/disable. No new account transfer, credential retrieval, notification or out-of-band identity proof.
- Exact implementation create (0), update (13), delete (0):
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/application/service/UserAdministrationService.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/api/controller/UserAdministrationController.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/application/service/PlatformAuthorizationService.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/application/service/PlatformRoleGrantService.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/infrastructure/persistence/repository/UserRoleGrantRepository.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/application/service/CapabilityManifest.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/application/service/IdentityBootstrapService.java`
- `src/main/java/dz/sh/hyflo/platform/security/IdentitySecurityConfiguration.java`
- `src/test/java/dz/sh/hyflo/IdentityBootstrapIT.java`
- `README.md`
- `docs/ARCHITECTURE.md`
- `docs/MODULES.md`
- `docs/ROADMAP.md`
- Existing helpers/model/repositories/DTO/mapper reused without edits outside above allowlist. No change to 43 JPA mappings, configuration, dependencies, workflows or migration policy. UserAdministrationService constructor may inject only existing PlatformAuthorizationService and PlatformRoleGrantService; no cyclic dependency. New continuity helper is package-private (existing HyFloApiIT checks PlatformRoleGrantService's six constructor args and four public business methods). Source preflight reviewed all seven active test classes: manifest v7/40/41 counts and explicit fresh platform permission lists are in IdentityBootstrapIT; company-only expected lists remain 18. Update exact intended manifest/capability/count/route assertions only (45 supported, 46 with unrelated fixture); do not loosen existing regression tests. Recheck actual source and exact allowlist before implementation.
- Acceptance: retain all 22 unit and 25 real MySQL IT methods, add at least one focused HTTP/MySQL lifecycle scenario in IdentityBootstrapIT (>=26 integration); use separate cases within it or additional methods as necessary. Verify all five exact routes/permissions (independent limited actors, anonymous/invalid/revoked/expired JWT, finite operation, self, reserved, company-only and missing IDs, unauthorized before existence; invalid status and body, safe errors/no-store and exact OpenAPI request/response/no other methods). Positive suspend/reactivate/disable, supported credential requirement, terminal status, successful constrained reset (same shared platform role and no unproved company authority), reject higher-authority/future/uncovered/foreign/resource-scope/malformed/over-cap credential reset including initial admin unique company grant; prove permitted covered company grant with synthetic exact durable counterpart, and preserve no-reset-to-self. Prove old password, old access and refresh unusable after reset, new login succeeds only with valid status; same-token rejection after suspension/disable/revoke, reactivation requires fresh login, no implicit restoration of sessions/grants. Assert reset password/hash absent from response/history, same-password/weak/unsupported replacement and reason-secret rejection. History-only protected targets remain protected from company operations; role/grant/group row identities and fields unchanged; same-target existing company mutation tests retained. Sole complete administrator cannot be suspended/disabled/reset by partial operator; multiple incomplete users, finite/future/disabled/revoked/unsupported-credential/over-cap candidates cannot substitute; another complete eligible admin enables permitted operation; prove actual surviving authority on HTTP. Competing destructive actions against different complete admins and lifecycle versus grant revocation/retirement must serialize or safely roll back with at least one complete surviving admin, no stale JWT success; session mutation versus login/refresh must not leave pre-change sessions usable. Include at least one deterministic session-expiry-after-blocking-lock or live-authority recheck probe where feasible; explicitly report any uncovered interleaving. Force target status update, credential update, session update and lifecycle event insert failure on applicable paths; assert unchanged persisted state/hash/time/session evidence, no extra event and actual old authority; repeated/conflicting changes produce no extra history. Verify actual IDN-22 company-filtered evidence, actor/target/reason/correlation/time/status snapshots and no secret disclosure. Preserve existing IDN-23 prospective continuity tests and all prior module regressions. Exact-SHA HyFloAPI Build with 22 unit and >=26 real MySQL IT, zero failures/errors/skips, retained verification/JaCoCo/SBOM/JAR; runtime OpenAPI from the executing application. No local test result claimed by registration. No production upgrade/recovery, deployment or industrial acceptance.
- Following candidate: reconcile residual Identity workflows and owner dependencies (W07 Infra File, W37/W39 Organization/Topology/Assets resource authority, W41 general Audit, stronger credential recovery/upgrade deferred to production preparation). Do not claim final Identity acceptance or select later implementation automatically.

Registration publication: docs/ROADMAP.md only, append-only, 0 creates / 1 update / 0 deletes. No source, permission, schema or test change in this registration commit. Proceed with IDN-25 implementation only after exact registration-SHA Build succeeds and owner selects Next.


### IDN-25 implementation submission — 2026-11-26

Status: IN PROGRESS — owner Next/continue after exact registration SHA 9a01651fecf0061c72423de34a4f54773bfae502, [HyFloAPI Build #92](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/45813074998) completed/success, verify job 139885669353. Actual logs: 22 Surefire and 25 Failsafe, zero failures/errors/skips; mandatory verification and retained evidence/JAR steps passed; optional security scan skipped. Implementation within exact 0 create / 13 update / 0 delete registered scope. Five independently gated account mutations, manifest v8 (18 company/27 platform), fresh setup subset, target-history boundary, exclusive LOCAL provider/actor/target/session locks and supported durable authority, target-excluded continuity and bounded exact role/company scope reset coverage, existing lifecycle evidence, no new mappings (43), DTOs, dependencies or configuration/workflow changes. Updated existing exact manifest, catalog pagination and fresh setup expectations; preserved other regression assertions. Added focused HTTP/MySQL scenario exercising separate permissions, finite/ordinary/self/reserved/missing target denial, ended history, sole-admin protection, constrained same-role reset including covered company grant and uncovered initial admin/future/foreign/resource grants, password validation, supported credential reactivation, old access/refresh/password denial, standalone revoke, suspension/reactivation/terminal disable, rollback on credential/session/status/event failures, two competing suspensions and surviving authority, grant/link preservation, scoped history and runtime OpenAPI. Expected 22 unit / 26 integration methods. Local compilation/MySQL execution not established; full acceptance pending exact-SHA CI. Dedicated mixed lifecycle-versus-grant-revocation/retirement and login/refresh concurrency, expiry during blocking locks, explicit over-cap reset and all invalid candidate combinations have not been independently demonstrated by this new scenario; shared existing IDN-18/23 regression coverage does not by itself establish these specific interleavings. No production recovery, upgrade, deployment or final Identity acceptance claimed; no later task selected.


### IDN-25 exact-SHA verification checkpoint — 2026-11-26

Status: IN PROGRESS — implementation CI PASSED; full registered acceptance remains OPEN. Exact implementation SHA efe7794c8c2da0a9ab5e748c6c1878cc64d33117, parent 9a01651fecf0061c72423de34a4f54773bfae502, tree b2a371fbef8e386a14e1b99cfa1753fa302b7be6. [HyFloAPI Build #93 attempt 1](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/45820188428), verify job 139910161470 completed/success. Actual logs: Surefire 22/22 (11 baseline, 5 authorization, 6 authentication); Failsafe 26/26 (11 HyFloApiIT, 1 IdentityAuthenticationIT, 13 IdentityBootstrapIT, 1 IdentityAuthorizationIT), real MySQL 8.4 containers, zero failures/errors/skips. Mandatory Maven verify, test/JaCoCo/SBOM evidence and JAR steps passed; artifacts 15118121453 and 15117378233 unexpired when observed; optional security scan skipped. The existing focused HTTP/MySQL scenario and source establish the submitted bounded cases, including the five POST routes, fresh manifest v8, covered and denied reset cases, terminal lifecycle, atomic rollback, competing suspensions and surviving authority, historical grant preservation and runtime OpenAPI. Do not infer complete registered acceptance from the green suite.

Open evidence against the unchanged IDN-25 acceptance matrix: dedicated competing lifecycle versus platform grant revocation and role retirement; session mutation versus login/refresh; deterministic expiry after blocking lock or equivalent live-authority recheck probe where feasible; explicit 1001-row reset history rejection and malformed bundle rejection; independent continuity rejection for incomplete, future/finite, disabled, revoked, unsupported-credential and over-cap candidate combinations (existing finite operation and suspended sole-alternative tests are not the full matrix); protected mutation with expired/revoked bearer and positive independent limited-actor cases as applicable. The actual service checks reason nonblank/length and rejects the submitted replacement password in the reset reason; broader secret-bearing reason rejection is not established by source/tests. History responses omit reasons, but this does not prove safe persisted reason contents. Do not claim complete secret detection or silently invent one. Source-visible provider and account locks, rechecks and caps do not substitute for the missing execution evidence.

Recommended next scope (proposal, NOT SELECTED): close IDN-25 within the existing behavior and acceptance criteria, initially by expanding the existing IdentityBootstrapIT.java synthetic HTTP/MySQL cases only; review and explicitly register any necessary production correction discovered by those tests before editing it. Preserve all existing cases, 43 mappings, v8 capabilities, default deny, provider/account locking and continuity rules. No new production feature, entity, DTO, migration, release or deployment. Because the registered implementation commit has already been published and CI did not fail, the AGENTS.md one-implementation-commit rule does not automatically authorize a second implementation or an A/B/C split. Owner authorization for a bounded acceptance-completion corrective commit (and its precise envelope/message), without lowering the registered acceptance bar, is required before source/test mutation. No next Identity task is eligible for implementation until that gate is resolved. The following candidate remains residual Identity workflow and owner-dependency reconciliation (W07 Infra File, W37/W39 resource authority, W41 general Audit; IDN-24 upgrade/recovery deferred). No final Identity acceptance.

Checkpoint publication: `docs(identity): record protected account lifecycle verification and open acceptance gate`. Exact scope: 0 creates / 1 update / 0 deletes, append-only docs/ROADMAP.md. All preceding bytes retained; no executable, test, schema, capability or workflow change. Observe exact-SHA Build startup and stop.


### IDN-25 owner-approved acceptance completion — 2026-11-26

Status: IN PROGRESS — owner approved the one additional bounded corrective commit requested at the preceding checkpoint. Baseline 79145c103181a679670d6805915316ee129d2352, parent efe7794c8c2da0a9ab5e748c6c1878cc64d33117, tree 6ced44a11b497b7e853bcc62280367f072c00ab8; [HyFloAPI Build #94 attempt 1](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/45821808779), verify job 139915699795 completed/success, logs 22 Surefire and 26 real MySQL Failsafe, zero failures/errors/skips, mandatory evidence and JAR steps passed, optional scan skipped. Existing dependencies, functionality and original IDN-25 acceptance remain unchanged. Exact corrective commit: `test(identity): complete protected account lifecycle acceptance probes`. Exact allowlist: create 0, update 2 (`src/test/java/dz/sh/hyflo/IdentityBootstrapIT.java`, `docs/ROADMAP.md`), delete 0. The owner approval and bounded envelope are recorded in this append-only entry together with the corrective submission to avoid a second approval-only publication. No new production behavior, mappings, permissions, configuration, workflow, production migration, recovery or deployment. Runtime roles remain administrator-configured; synthetic fixtures only. Reuse existing HTTP/MySQL tests and locks, without changing any prior assertion.

Acceptance additions: explicit partial-operator and invalid individual continuity candidates (finite, future, disabled, revoked, unsupported credential, over-cap, multiple incomplete); bounded reset rejects over-cap and unsupported bundle with unchanged credential/session/event evidence; individually permitted actors with unrelated-operation denial, revoked and expired bearer denial, actual reset reason/password rejection and complete lifecycle event snapshots; competing suspension against grant revocation and independent-role retirement, with live surviving authority and rejected stale authority; reset against concurrent old-password login and refresh, with no usable pre-change session; deterministic blocking target-row/actor-session observation followed by expiry and rollback. Preserve the original 22 unit and 26 integration tests; six additional MySQL integration methods expected (32 total), no failures/errors/skips and retained verification evidence. The exact source must be reviewed for any discovered production defect; no unregistered production edit is authorized by this test-only envelope. Arbitrary secrets embedded in free-text reasons cannot be inferred from the replacement-password check; broader reason-secret policy is still open and must not be claimed verified. No relaxation of original criteria or final Identity acceptance.


Corrective submission: six new test methods in the existing IdentityBootstrapIT; existing test bytes and all production code unchanged. Added independent positive/negative operation probes, invalid administrator/cap/bundle fixtures, two mixed continuity races, credential reset/login/refresh race and observed blocking-lock expiry. The session race allows a genuine 503 rollback and one post-race reset retry, requiring exactly one lifecycle event and invalidation of every old or concurrently issued token; it does not claim that all scheduler interleavings were exercised. Synthetic direct database fixtures are not new public write capabilities. Exact-SHA hosted compilation and MySQL validation pending; no local Java 25/Docker verification claimed. Broader arbitrary free-text secret detection remains unproved and requires explicit supported policy or bounded remediation; this commit does not change reason semantics or close IDN-25. No later task selected.


### IDN-25 acceptance and owner simplicity direction — 2026-11-26

Status: COMPLETED for the bounded protected-account lifecycle development scope — exact corrective SHA dd26f05d33adfb37390221aebe4d0d6dc30d4218, parent 79145c103181a679670d6805915316ee129d2352, tree fc275d72de783ecda2bfec675387677416b1a894. [HyFloAPI Build #95 attempt 1](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/45824458498), verify job 139924914934 completed/success. Actual logs: Surefire 22/22 (11 baseline, 5 authorization, 6 authentication); Failsafe 32/32 (11 HyFloApiIT, 1 IdentityAuthenticationIT, 19 IdentityBootstrapIT, 1 IdentityAuthorizationIT), real MySQL 8.4, zero failures/errors/skips. Mandatory Maven verification, test/JaCoCo/SBOM and verified JAR upload succeeded; artifacts 15120470948 and 15120366094 unexpired when observed; optional OWASP scan skipped. The original focused IDN-25 test and six new methods pass: combined invalid continuity alternatives, excessive history and unsupported reset bundle, independent operation grants, expired/revoked bearer rejection, event snapshots, suspension versus grant revocation/role retirement, reset versus concurrent login/refresh and observed session expiry while the target lock is blocked. The combined candidate matrix is not proof of every independent combination or scheduler interleaving. No new production behavior was introduced in the corrective commit.

Retain the registered known replacement-password-in-reason rejection and protected projections; arbitrary free-text secret detection is not established and is not represented as accepted. Under the owner's current simplicity/production-value instruction, skip speculative general-purpose secret classification in functional development; retain the security residual for a concrete production audit-input policy, without weakening existing validation or confidentiality. The concurrent login/reset passing test does not eliminate the source-level isolation concern described below; this is a real production-security risk, not a justification for more speculative Identity functionality. Do not claim final production Identity acceptance. IDN-24 upgrade and lost-authority recovery remain explicitly deferred. No deployment or industrial acceptance.

### Identity residual disposition and next business dependency — 2026-11-26

Owner Next: keep the implementation simple; skip work without production/business value. Apply existing KISS/YAGNI/DRY governance, use existing data and services, and do not create generic frameworks or expand scope merely to achieve nominal module completion. Preserve the original workflow IDs and acceptance history. W07 profile-picture editing is nonessential to current operational workflows; DEFERRED, not a gate to Organization/Engineering development (Infra File remains the future owner for required document/equipment evidence). W37/W39 resource authorization is essential when real protected resources exist; BLOCKED on owner contracts, implement with actual Organization/Topology/Assets workflows, never infer or allow unproved ownership. W41 existing Identity-local evidence remains preserved; general Audit integration is DEFERRED until the Audit owner's first concrete cross-module requirement, not waived for security-sensitive actions. No new identity discovery, recovery, speculative secret scanner, additional abstract security layer, or cosmetic profile feature selected. Existing security and transactional invariants remain mandatory.

Current source inventory: Organization already has persisted units, types/statuses, employees, positions and assignment models, repositories and application services, plus company setup and owner eligibility checks; Organization API/controller contains package-info only. Topology, Assets and general Audit contain package skeletons only. After the narrow login correction below, prioritize a simple Organization management workflow (runtime unit classifications, authorized company hierarchy creation and reads; then employees/positions/assignments as needed), before introducing engineering resource APIs. Exact Organization task, manifest extension, owner contract, scope and acceptance must be registered against its then-current accepted HEAD. This is a priority candidate, NOT SELECTED; no generic CRUD, new company entity, hardcoded customer hierarchy, or speculative cross-module authorization engine.

## IDN-26 — Ensure current credentials at the login serialization boundary

Status: PLANNED — selected for registration by owner Next, 2026-11-26. Dependency: IDN-02, IDN-04, IDN-10/11, IDN-25 bounded acceptance; baseline dd26f05d33adfb37390221aebe4d0d6dc30d4218, Build #95 success. This is a small security-correctness correction, not a new business workflow. Current AuthenticationService.login uses default @Transactional, first performs an ordinary IdentityProviderRepository.findByCode read, then UserRepository.findForAuthentication (PESSIMISTIC_WRITE), then ordinary LocalCredentialRepository.findByUser_Id. On MySQL default REPEATABLE READ the initial consistent read can establish a snapshot before a concurrent reset commits; acquiring the User lock does not advance that snapshot. Thus an old credential hash may be read after the reset's session revocation transaction. Build #95 concurrent scenario passed but did not force that particular snapshot ordering. No runtime exploitation or failed test claimed. Preserve the existing User-lock serialization and all existing local authentication, bcrypt, limiter, session/refresh, status, error and event semantics. Minimum correction: explicitly use @Transactional(isolation = Isolation.READ_COMMITTED) for login, matching the established refresh/password-change transaction pattern; no datasource-wide isolation override, extra locks, new permission, table, DTO, endpoint, dependency or generic framework. Keep ordinary authorization and business configuration unchanged.

Registration/acceptance commit: `docs(identity): accept lifecycle verification and register login consistency correction`. Exact registration scope 0 creates / 1 update (`docs/ROADMAP.md`) / 0 deletes. Implementation commit: `fix(identity): read current credential after login account lock`. Exact implementation scope 0 creates / 3 updates / 0 deletes:
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/application/service/AuthenticationService.java` — login transaction isolation only (existing Isolation import); preserve every other method and all locks.
- `src/test/java/dz/sh/hyflo/IdentityBootstrapIT.java` — one focused real MySQL regression, use existing setup, password encoder, TransactionTemplate and actual protected reset route. Deterministically establish an ordinary provider read in a test transaction using the login method's declared Spring transaction isolation, commit an actual authorized password reset on another connection via HTTP, then invoke the actual login service in the first transaction. Assert old password rejected, no newly issued session/refresh token, retained reset evidence, and successful fresh HTTP login with replacement. The transaction is synthetic ordering instrumentation (not a claim of a forced HTTP row-lock waiter); the real existing HTTP concurrent login/refresh/reset scenario remains unchanged. Verify actual isolation and no false acceptance on DB errors. Use exact existing test helpers and no timing-only sleeps, external grants, root DB access, production test hooks or additional test frameworks. If the proposed deterministic method cannot be implemented with existing tooling, report that limitation and retain acceptance pending rather than substituting source inspection for MySQL evidence.
- `docs/ROADMAP.md` — append-only implementation submission and evidence limitations.

Acceptance: preserve all 22 unit and 32 real MySQL integration methods; add one regression (expected 33 IT), zero failures/errors/skips, existing login/refresh/reset/rollback/expiry cases pass; exact-SHA HyFloAPI Build, retained tests/JaCoCo/SBOM/JAR. No requirement for additional production security features or full threat-model expansion. No production-schema upgrade, deployment or release. Next business candidate after acceptance: Organization management. Execute implementation only from accepted registration HEAD on owner Next. Stop after observing applicable registration CI startup.

### IDN-26 implementation submission — 2026-11-26

Status: IN PROGRESS — submitted for exact-SHA hosted acceptance from registration ac218a9b8515430fd306fec777b2183f263f6db3 ([HyFloAPI Build #96](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/45826661829), completed/success). Login now explicitly uses READ_COMMITTED, preserving the existing User pessimistic-write lock, credential lookup, event and token semantics. The single new IdentityBootstrapIT method uses the declared login isolation in a TransactionTemplate, an ordinary provider lookup, actual authorized HTTP reset on another connection, and then the actual login service in the earlier transaction. It asserts actual MySQL transaction isolation, old-password rejection without new session or refresh rows, failed-login and reset evidence, revocation of old tokens and successful fresh HTTP login. This is deterministic ordering instrumentation, not a forced HTTP lock-waiter or exhaustive concurrency proof. Existing tests and all other production code are preserved. Source-level scope review only; local Java 21, no Maven/Docker executable, so Java 25 compilation and real MySQL verification remain pending. Expected suite: 22 unit and 33 integration tests, zero failures/errors/skips, retained verification artifacts and JAR. No acceptance, schema change, release or deployment claimed. Organization management remains the next priority candidate, not selected.

### IDN-26 corrective submission — fixture username constraints, 2026-11-26

Status: IN PROGRESS. Exact failed SHA 32380d20600d1d8992218005221e83d42912b815; [HyFloAPI Build #97 attempt 1](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/45828099236), verify job 139937404168, Build and verify failed. Hosted Java 25 compilation succeeded; Failsafe executed 33 tests, 1 failure, 0 errors, 0 skipped. Only IdentityBootstrapIT.loginReadsCurrentCredentialAfterEarlierProviderRead failed at initial setup (line 2253, expected HTTP 204, actual 400). User.normalizeUsername requires 3–20 characters: the new administrator and target usernames contained 21 and 22 characters respectively. The initial fixture was invalid; the transaction-isolation assertion was not reached. In-scope corrective commit `test(identity): correct login isolation fixture usernames` (0 creates, 2 updates: IdentityBootstrapIT.java and docs/ROADMAP.md, 0 deletes) replaces only those two synthetic usernames, including matching lookup/login strings, with iso-admin and iso-target. No production source, validation, test assertions, other test methods, workflow, or acceptance criteria changed. Local source/diff validation only; Java 21 is available but Maven and Docker executables are absent. Exact-SHA hosted acceptance remains pending: 22 unit and 33 MySQL integration tests, zero failures/errors/skips and retained verification artifacts/JAR. No next task selected.

### IDN-26 acceptance and standalone Identity functional closure — 2026-11-26

Status: COMPLETED — accepted within the registered development scope on exact corrective SHA 3898c17c90d44de71b73f548f277e73f1586b4dd, [HyFloAPI Build #98 attempt 1](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/45830502731), completed/success. Verify job 139945703303: Java 25, Surefire 22/22, Failsafe 33/33 (HyFloApiIT 11, IdentityAuthenticationIT 1, IdentityBootstrapIT 20, IdentityAuthorizationIT 1), zero failures/errors/skips; required test/SBOM evidence and verified JAR steps passed. Retained artifacts hyflo-verification-3898c17c90d44de71b73f548f277e73f1586b4dd-1 and hyflo-jar-3898c17c90d44de71b73f548f277e73f1586b4dd are present and unexpired. Optional security-scan skipped; no production security certification or deployment acceptance. IDN-26 regression passed under the registered deterministic MySQL ordering; no claim of exhaustive concurrency proof. End standalone Identity functional development for now. Preserve IDN-24/lost-authority recovery and W07 deferrals, W37/W39 resource-owner dependency and W41 audit integration disposition; do not mark deferred/blocked capabilities implemented. Existing Identity contracts and accepted behaviors are protected.

## Owner-approved delivery sequence — Global Data Model First (Option A), 2026-11-26

Owner explicitly selected Option A and continued with Next/continue. This supersedes the previous unselected Organization vertical-management priority, not any accepted task or owner constraint. Horizontal first: establish initial business data models and typed owner repositories for C1 Foundation, C2 Coordination, C3 Engineering, C4 Operation, C5 Safety, C6 Intelligence, then global consistency review; resume vertical business workflows only after the horizontal gate. The six existing sets and 26 modules, modular layered Java 25/MySQL/JPA architecture, historic numeric physical identifiers, single roadmap authority and accepted Identity implementation remain unchanged. AGENTS.md's business workflow guidance governs the later vertical phase; this approved initial horizontal phase delivers persistence foundations, not functional API completion.

| Proposed stage | Scope | Status |
|---|---|---|
| DM-C1 | Foundation data-model assessment and necessary completion | COMPLETED — assessment and MeasurementDomain accepted |
| DM-C2 | Coordination: configuration, audit, workflow, notification, integration | COMPLETED — Build #104 passed |
| DM-C3 | Engineering: topology, assets, party | COMPLETED — Build #107 passed; final review deferred to DM-REV |
| DM-C4 | Operation: telemetry, monitoring, planning, custody, documents, reporting | COMPLETED — Build #110 passed for persistence |
| DM-C5 | Safety: alarm, incident, integrity, leakdetection, hse | COMPLETED — Build #113 passed for persistence |
| DM-C6 | Intelligence: analytics, risk, simulation data contracts only | COMPLETED — Build #116 passed for persistence |
| DM-REV | Global ownership, relationships, schema and dependency consistency review | IN PROGRESS — DM-REV-01 design record submitted |
| Vertical development | Usable authorized business workflows through application and REST | PLANNED — after horizontal acceptance |
| Optimization / production preparation | Separately selected performance, migration and operational readiness | DEFERRED |

Each Circle requires operational-field inventory, historical HyFloAPI and relevant HidraAPI comparison at recorded exact revisions, disposition of differences by business meaning, owner boundaries, types/units/requiredness/constraints, lifecycle dates, references/cardinalities, numeric table/column allocation and persistence acceptance. Reference sources are evidence, not automatic import mandates. Preserve module-local JPA associations and scalar cross-module IDs; identify actual FK versus deferred owner validation; no foreign entity or repository dependency. Register only coherent, concrete exact-file implementation envelopes once data decisions are resolved. Business classifications remain persisted owner catalogs; synthetic fixtures only. No new generic CRUD, application-service skeletons, REST DTOs/controllers, role expansion, seed data, Flyway, solver or deployment in horizontal scope. Necessary entity invariants and constraints are not deferred. Existing code and tests remain intact. Each implemented package requires exact-SHA Java 25/MySQL verification, relevant persistence round-trip and rejection tests, no regressions or silent skips. Future phases are sequencing only, not executable envelopes; no A/B/C split without owner approval.

## DM-C1 — Foundation data-model assessment

Status: PLANNED — selected assessment/registration only by owner Next/continue. Baseline 3898c17c90d44de71b73f548f277e73f1586b4dd, Build #98 accepted above. Dependencies: accepted ORG-DATA-001, FDN-DATA-001, FDN-SCOPE-001, FDN-REPO-001 and bounded Identity development including IDN-26. Current source inventory: 43 entity classes and one embeddable across Foundation (Identity 23 entities plus AuthorizationScope; Organization 12; Reference 7; Infra 1). Infra File T_10_00_01 already owns storage key, original name, media type, byte size and creation instant. Employee T_10_02_09 already includes employment dates, Arabic/Latin names, birth date/place, address, email/phone, locality IDs, nationality country ID, picture ID and type/status. OrganizationUnit T_10_02_11 already includes multilingual names, validity dates, parent, type and status; EmployeeAssignment T_10_02_12 includes dated employee/position/unit assignment, type and status. MeasurementUnit T_10_03_03 already has stable code, multilingual labels, symbol and active state. These are inspected baseline fields, not final completeness or a full field-by-field comparative assessment. No evidence yet justifies a particular new field or table.

Registration/acceptance commit: `docs(roadmap): accept identity and select global data model first`. Exact registration scope: 0 creates / 1 update (docs/ROADMAP.md) / 0 deletes. Selected assessment deliverable (next owner Next after registration CI): append a complete Foundation current entity/field and physical mapping inventory, comparison with exact historical HyFloAPI and relevant HidraAPI refs, equivalence/partial/missing dispositions and business justification, ownership/reference/constraint gaps, preserved prior owner exclusions, recommended minimal additions or explicit no-change conclusions, and exact candidate implementation envelope(s) only for evidence-supported gaps. Assessment commit: `docs(foundation): assess initial foundation data model`. Exact assessment scope: 0 creates / 1 update (docs/ROADMAP.md) / 0 deletes. Read-only source/reference review; no Java, test, config, workflow or schema modification. Assessment acceptance: all four modules covered, inherited/embedded persistent operational fields included, explicit provenance and limitations, no invented requirements, preserve previously accepted behavior and append-only history; exact-SHA mandatory build. Any subsequent schema implementation requires its own registered envelope and owner Next; no automatic advancement. The assessment itself does not claim Foundation data-model completeness. Stop after registration CI startup.

### DM-C1 — Foundation assessment submission, 2026-11-26

Status: IN PROGRESS — submitted for exact-SHA hosted acceptance. The registered assessment and inventory are delivered by this entry. Scope is 0 creates, 1 update (`docs/ROADMAP.md`), 0 deletes. The assessment recommends no immediate Foundation schema package. The concrete gaps below depend on a future owner workflow, policy, or engineering input. The next sequenced Circle is DM-C2 (Coordination), planned and unselected. It requires DM-C1 acceptance and owner selection before work begins.

#### Evidence and scope

| Source | Pinned revision | Evidence used |
|---|---|---|
| HyFloAPI current | [main at efd83b92382c53838ba355229e20c952c6cfc809](https://github.com/CHOUABBIA-AMINE/HyFloAPI/tree/efd83b92382c53838ba355229e20c952c6cfc809) | Registration parent `3898c17c90d44de71b73f548f277e73f1586b4dd`, tree `5cb6cd9058b1a88301c317fc84df4c1c6c9a63e6`. [HyFloAPI Build #99 attempt 1](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/45837558758) completed successfully on that exact SHA. Inspected governing docs, owner models, repositories, relevant services and persistence tests, schema settings and build workflow. |
| HyFloAPI historical | [HyFLoAPI-Model at ed68fdb1399c6e78c24909032d1cea58c8d941f8](https://github.com/CHOUABBIA-AMINE/HyFloAPI/tree/ed68fdb1399c6e78c24909032d1cea58c8d941f8/src/main/java/dz/sh/trc/hyflo) | Legacy `core/general` geography, organization and types, `core/system` security, auth and utility, and `platform/kernel/GenericModel.java`. Used as the prior business-field and numeric naming reference. |
| HidraAPI comparison | [main at d72fc3a7e0b1b3c288e01b731b4bf0032f160410](https://github.com/CHOUABBIA-AMINE/HidraAPI/tree/d72fc3a7e0b1b3c288e01b731b4bf0032f160410) | Identity and Organization JPA mappings, administrative geography and document storage/version mappings. Relevant SQL includes `V20261103_002__foundation_identity_lifecycle.sql`, `V20261103_004__foundation_organization_lifecycle.sql`, `V20260928_001__add_employee_birth_data.sql` and `V20261117_005__t24_controlled_document_history.sql`. Reference only. HyFloAPI follows its own AGENTS.md, Java 25, MySQL, layered JPA architecture and active task register. |

#### Current persistent fields and physical allocation

The source inventory covers 43 entities (Identity 23, Organization 12, Reference 7, Infra 1), 43 typed owner repositories and 320 physical column placements including keys and versions. Each model is in `modules.foundation.<owner>.domain.model` and each repository is in the corresponding `infrastructure.persistence.repository` package. All 43 tables declare an identity-generated `Long id` at `F_00`. The current entity classes declare their own mappings without mapped superclass inheritance. Historical `GenericModel` provided `F_00 id` and `A_01 version` to the models that extended it, and the legacy joined `Employee` inherited the operational fields of `Person`. Both current uses of the `AuthorizationScope` embeddable are expanded in the grant rows.

Column numbers in the table denote `F_NN` unless shown in full as `A_01`, the optimistic-lock column. `!` indicates mapping requiredness, `?` indicates nullable, and `*` indicates the JPA mapping marks the column non-updatable. `String(n)` reports the declared length and bracketed text reports an explicit SQL type. `#NN` indicates a named same-module FK (`<table>_FK_NN`) from the listed column to the Java target entity's `F_00`. These are to-one links with many-to-one cardinality unless uniqueness on the referencing column limits it to one. Unique keys use `<table>_UK_NN`, with their column numbers listed in parentheses. Individual nullable localized names can be subject to the stronger constructor requirement that at least one valid name is supplied. Scalar owner references and the additional SQL-managed FK are detailed after the tables.

#### Identity

| Table | Owner entity | Columns after F_00, with type and nullability | Unique keys |
|---|---|---|---|
| `T_10_01_01` | `IdentityProvider` | 01 code: String(32)!*; 02 displayName: String(100)!; 03 enabled: boolean! | 01 (01) |
| `T_10_01_02` | `UserStatus` | 01 code: String(16)!*; 02 displayName: String(100)! | 01 (01) |
| `T_10_01_03` | `Group` | 01 code: String(64)!*; 02 displayName: String(120)!; 03 enabled: boolean!; A_01 version: Long! | 01 (01) |
| `T_10_01_04` | `Role` | 01 code: String(64)!*; 02 displayName: String(120)!; 03 enabled: boolean!; 04 platformRole: boolean!*; A_01 version: Long! | 01 (01) |
| `T_10_01_05` | `Action` | 01 code: String(64)!*; 02 displayName: String(120)! | 01 (01) |
| `T_10_01_06` | `ResourceType` | 01 code: String(64)!*; 02 displayName: String(120)! | 01 (01) |
| `T_10_01_07` | `UserType` | 01 code: String(64)!*; 02 nameAr: String(120)?; 03 nameFr: String(120)?; 04 nameEn: String(120)? | 01 (01) |
| `T_10_01_08` | `User` | 01 username: String(20)!; 02 email: String(100)!; 03 employeeId: Long?; 04 profilePictureFileId: Long?; 05 owningOrganizationUnitId: long!*; 06 identityProvider: IdentityProvider #01!*; 07 userStatus: UserStatus #02!; 08 userType: UserType #03!*; A_01 version: Long! | 01 (06, 01), 02 (02), 03 (03) |
| `T_10_01_09` | `Permission` | 01 code: String(120)!*; 02 displayName: String(120)!; 03 action: Action #01!*; 04 resourceType: ResourceType #02!* | 01 (01), 02 (03, 04) |
| `T_10_01_10` | `LocalCredential` | 01 passwordHash: String(255)!; 02 passwordChangedAt: Instant!; 03 user: User #01!* | 01 (03) |
| `T_10_01_11` | `LoginSession` | 01 startedAt: Instant!*; 02 expiresAt: Instant!*; 03 revokedAt: Instant?; 04 user: User #01!*; A_01 version: Long! | — |
| `T_10_01_12` | `AuthenticationEvent` | 01 eventCode: String(24)!*; 02 occurredAt: Instant!*; 03 correlationId: String(100)!*; 04 identityProvider: IdentityProvider #01!*; 05 user: User #02?*; 06 loginSession: LoginSession #03?* | — |
| `T_10_01_13` | `GroupMembership` | 01 validFrom: Instant!*; 02 validTo: Instant?*; 03 revokedAt: Instant?; 04 grantedBy: User #03!*; 05 revokedBy: User #04?; 06 user: User #01!*; 07 group: Group #02!*; A_01 version: Long! | — |
| `T_10_01_14` | `RolePermission` | 01 role: Role #01!*; 02 permission: Permission #02!* | 01 (01, 02) |
| `T_10_01_15` | `UserRoleGrant` | 01 validFrom: Instant!*; 02 validTo: Instant?*; 03 revokedAt: Instant?; 04 reason: String(255)!*; 05 authorizationScope.scopeType: String(16)!*; 06 authorizationScope.organizationUnitId: long!*; 07 authorizationScope.scopeReferenceId: Long?*; 08 user: User #01!*; 09 role: Role #02!*; 10 grantedBy: User #03!*; 11 revokedBy: User #04?; A_01 version: Long! | — |
| `T_10_01_16` | `GroupRoleGrant` | 01 validFrom: Instant!*; 02 validTo: Instant?*; 03 revokedAt: Instant?; 04 reason: String(255)!*; 05 authorizationScope.scopeType: String(16)!*; 06 authorizationScope.organizationUnitId: long!*; 07 authorizationScope.scopeReferenceId: Long?*; 08 group: Group #01!*; 09 role: Role #02!*; 10 grantedBy: User #03!*; 11 revokedBy: User #04?; A_01 version: Long! | — |
| `T_10_01_17` | `RefreshToken` | 01 tokenDigest: String(64)!*; 02 issuedAt: Instant!*; 03 consumedAt: Instant?; 04 loginSession: LoginSession #01!*; A_01 version: Long! | 01 (01) |
| `T_10_01_18` | `UserLifecycleEvent` | 01 eventCode: String(24)!*; 02 occurredAt: Instant!*; 03 correlationId: String(100)!*; 04 reason: String(255)!*; 05 previousStatusCode: String(32)?*; 06 resultingStatusCode: String(32)!*; 07 owningOrganizationUnitId: long!*; 08 user: User #01!*; 09 performedBy: User #02!* | — |
| `T_10_01_19` | `UserEmployeeAssociationEvent` | 01 eventCode: String(24)!*; 02 occurredAt: Instant!*; 03 correlationId: String(100)!*; 04 reason: String(255)!*; 05 owningOrganizationUnitId: long!*; 06 previousEmployeeId: Long?*; 07 resultingEmployeeId: Long?*; 08 user: User #01!*; 09 performedBy: User #02!* | — |
| `T_10_01_20` | `PlatformRoleGrant` | 01 validFrom: Instant!*; 02 validTo: Instant?*; 03 revokedAt: Instant?; 04 reason: String(255)!*; 05 correlationId: String(36)!*; 06 revocationReason: String(255)?; 07 revocationCorrelationId: String(36)?; 08 user: User #01!*; 09 role: Role #02!*; 10 grantedBy: User #03!*; 11 revokedBy: User #04?; A_01 version: Long! | — |
| `T_10_01_21` | `RoleDefinitionEvent` | 01 eventCode: String(32)!*; 02 occurredAt: Instant!*; 03 correlationId: String(36)!*; 04 reason: String(255)!*; 05 roleCode: String(64)!*; 06 displayName: String(120)!*; 07 platformRole: boolean!*; 08 role: Role #01!*; 09 performedBy: User #02!*; 10 permission: Permission #03?* | — |
| `T_10_01_22` | `CapabilityReconciliationEvent` | 01 occurredAt: Instant!*; 02 correlationId: String(36)!*; 03 reason: String(255)!*; 04 manifestId: String(120)!*; 05 manifestDigest: String(64)!*; 06 insertedActionCodes: String(8192)[TEXT]!*; 07 insertedResourceTypeCodes: String(8192)[TEXT]!*; 08 insertedPermissionCodes: String(8192)[TEXT]!*; 09 performedBy: User #01!* | — |
| `T_10_01_23` | `GroupDefinitionEvent` | 01 eventCode: String(32)!*; 02 occurredAt: Instant!*; 03 correlationId: String(36)!*; 04 reason: String(255)!*; 05 groupCode: String(64)!*; 06 displayName: String(120)!*; 07 enabled: boolean!*; 08 group: Group #01!*; 09 performedBy: User #02!* | — |

#### Organization

| Table | Owner entity | Columns after F_00, with type and nullability | Unique keys |
|---|---|---|---|
| `T_10_02_01` | `OrganizationUnitType` | 01 code: String(64)!*; 02 nameAr: String(120)?; 03 nameFr: String(120)?; 04 nameEn: String(120)?; 05 descriptionAr: String[text]?; 06 descriptionFr: String[text]?; 07 descriptionEn: String[text]?; 08 active: boolean! | 01 (01) |
| `T_10_02_02` | `EmployeeType` | 01 code: String(64)!*; 02 nameAr: String(120)?; 03 nameFr: String(120)?; 04 nameEn: String(120)? | 01 (01) |
| `T_10_02_03` | `EmployeeStatus` | 01 code: String(64)!*; 02 nameAr: String(120)?; 03 nameFr: String(120)?; 04 nameEn: String(120)? | 01 (01) |
| `T_10_02_04` | `PositionLevel` | 01 code: String(64)!*; 02 nameAr: String(120)?; 03 nameFr: String(120)?; 04 nameEn: String(120)? | 01 (01) |
| `T_10_02_05` | `PositionStatus` | 01 code: String(64)!*; 02 nameAr: String(120)?; 03 nameFr: String(120)?; 04 nameEn: String(120)? | 01 (01) |
| `T_10_02_06` | `OrganizationUnitStatus` | 01 code: String(64)!*; 02 nameAr: String(120)?; 03 nameFr: String(120)?; 04 nameEn: String(120)? | 01 (01) |
| `T_10_02_07` | `AssignmentType` | 01 code: String(64)!*; 02 nameAr: String(120)?; 03 nameFr: String(120)?; 04 nameEn: String(120)? | 01 (01) |
| `T_10_02_08` | `AssignmentStatus` | 01 code: String(64)!*; 02 nameAr: String(120)?; 03 nameFr: String(120)?; 04 nameEn: String(120)? | 01 (01) |
| `T_10_02_09` | `Employee` | 01 employeeNumber: String(64)!*; 02 firstNameAr: String(120)?; 03 lastNameAr: String(120)?; 04 firstNameLt: String(120)?; 05 lastNameLt: String(120)?; 06 hiredOn: LocalDate!*; 07 employmentEndsOn: LocalDate?*; 08 birthDate: LocalDate?; 09 birthPlaceAr: String(255)?; 10 birthPlaceLt: String(255)?; 11 addressAr: String(255)?; 12 addressLt: String(255)?; 13 email: String(254)?; 14 phone: String(80)?; 15 birthLocalityId: Long?; 16 addressLocalityId: Long?; 17 nationalityCountryId: Long?; 18 pictureFileId: Long?; 19 employeeType: EmployeeType #01!; 20 employeeStatus: EmployeeStatus #02! | 01 (01) |
| `T_10_02_10` | `Position` | 01 code: String(64)!*; 02 titleAr: String(120)?; 03 titleFr: String(120)?; 04 titleEn: String(120)?; 05 descriptionAr: String[text]?; 06 descriptionFr: String[text]?; 07 descriptionEn: String[text]?; 08 positionLevel: PositionLevel #01!; 09 positionStatus: PositionStatus #02! | 01 (01) |
| `T_10_02_11` | `OrganizationUnit` | 01 code: String(64)!*; 02 nameAr: String(120)?; 03 nameFr: String(120)?; 04 nameEn: String(120)?; 05 validFrom: LocalDate!*; 06 validTo: LocalDate?; 07 organizationUnitType: OrganizationUnitType #01!*; 08 organizationUnit: OrganizationUnit #02?*; 09 organizationUnitStatus: OrganizationUnitStatus #03! | 01 (01) |
| `T_10_02_12` | `EmployeeAssignment` | 01 validFrom: LocalDate!*; 02 validTo: LocalDate?; 03 organizationUnit: OrganizationUnit #01!*; 04 position: Position #02!*; 05 employee: Employee #03!*; 06 assignmentType: AssignmentType #04!*; 07 assignmentStatus: AssignmentStatus #05!; A_01 version: Long! | 01 (05, 01) |

#### Reference

| Table | Owner entity | Columns after F_00, with type and nullability | Unique keys |
|---|---|---|---|
| `T_10_03_01` | `Country` | 01 code: String(3)!*; 02 nameAr: String(120)?; 03 nameFr: String(120)?; 04 nameEn: String(120)?; 05 active: boolean! | 01 (01) |
| `T_10_03_02` | `Language` | 01 code: String(2)!*; 02 nameAr: String(120)?; 03 nameFr: String(120)?; 04 nameEn: String(120)?; 05 nativeName: String(120)!; 06 rightToLeft: boolean!; 07 active: boolean! | 01 (01) |
| `T_10_03_03` | `MeasurementUnit` | 01 code: String(64)!*; 02 nameAr: String(120)?; 03 nameFr: String(120)?; 04 nameEn: String(120)?; 05 symbol: String(40)!; 06 active: boolean! | 01 (01) |
| `T_10_03_04` | `State` | 01 code: String(64)!*; 02 nameAr: String(120)?; 03 nameFr: String(120)?; 04 nameEn: String(120)?; 05 active: boolean!; 06 country: Country #01!* | 01 (06, 01) |
| `T_10_03_05` | `District` | 01 code: String(64)!*; 02 nameAr: String(120)?; 03 nameFr: String(120)?; 04 nameEn: String(120)?; 05 active: boolean!; 06 state: State #01!* | 01 (06, 01) |
| `T_10_03_06` | `Locality` | 01 code: String(64)!*; 02 nameAr: String(120)?; 03 nameFr: String(120)?; 04 nameEn: String(120)?; 05 active: boolean!; 06 postalCode: String(40)?; 07 district: District #01!* | 01 (07, 01) |
| `T_10_03_07` | `Location` | 01 nameAr: String(120)?; 02 nameFr: String(120)?; 03 nameEn: String(120)?; 04 latitude: Double!; 05 longitude: Double!; 06 elevation: Double?; 07 locality: Locality #01? | — |

#### Infra

| Table | Owner entity | Columns after F_00, with type and nullability | Unique keys |
|---|---|---|---|
| `T_10_00_01` | `File` | 01 storageKey: String(255)!*; 02 originalName: String(255)!*; 03 mediaType: String(127)!*; 04 sizeBytes: long!*; 05 createdAt: Instant!* | 01 (01) |

#### Owner references and persistence constraints

| Owner boundary or invariant | Current source evidence and disposition |
|---|---|
| Identity account → employee | `User.F_03` is an optional scalar with one-account-per-employee uniqueness (`T_10_01_08_UK_03`). `UserEmployeeReferenceConstraint` additionally manages/verifies the real restrictive MySQL `T_10_01_08_FK_04` to `T_10_02_09.F_00`. The selected Organization owner contract applies assignment/company eligibility for protected association. The persisted event's previous and resulting employee IDs are historical scalar evidence, with no FK. |
| Identity company and resource boundaries | `User.F_05`, company grants' `F_06` and lifecycle/association event company IDs are scalar. A COMPANY-classified OrganizationUnit supplies the company boundary; the admitted Organization service checks the company classification for scope, with the protected workflows applying their registered eligibility. These scalar mappings have no physical company FK. Grant `F_07` is absent for company-wide GLOBAL and holds a positive scalar for REGION/PIPELINE/INFRASTRUCTURE. External resource registration and company-ownership proof remain W37/W39 dependencies. Preserve separate platform role grants and the accepted fail-closed behavior. |
| Employee → Reference and Infra | `Employee.F_15/F_16` are optional Locality IDs, `F_17` an optional Country ID for nationality and `F_18` an optional Infra File ID. Current profile mapping requires positive IDs when supplied, with no database FK to those owners. Resolve owner existence and eligibility before exposing writes. `User.F_04` is a distinct optional profile File ID with no mapped FK. W07 remains deferred pending the Infra file workflow. |
| Organization hierarchy and assignment | A unit has one optional parent and required type/status. One employee can have dated assignment history. Each assignment belongs to one employee, one unit and one position with required type/status. The unique employee/start-date tuple prevents duplicate starts. Employee locking and overlap checking in the assignment service enforce the one-effective-assignment rule beyond the database unique key. Start is inclusive and end exclusive at `LocalDate` granularity; open end is allowed and employment dates bound assignment. Position reuse across units is intentional. |
| Reference geography and units | Country code uniqueness is global; State, District and Locality codes are unique within their required parents. Geography, Language and MeasurementUnit persist active state. Location has required finite WGS84 latitude and longitude in decimal degrees, optional finite elevation in metres above mean sea level and an optional Locality. Unit code is a stable unique key and symbol is case-sensitive display data. No certified survey datum or unit-conversion semantics are inferred. |
| Identity lifecycles and evidence | Required/optional JPA mappings above coexist with model rules and service checks for statuses, validity windows, enabled flags, revocation, token rotation and transaction isolation. Login and event instants are `Instant`; account transition dates are represented in attributable lifecycle events rather than repeated status date fields on User. The application histories have bounded Identity semantics. W41 still owns general Audit integration. |
| Infra metadata | Files store a unique opaque key, original filename, media type, size in bytes (at least zero) and creation instant. Physical presence, content integrity and resource permission need the owning content workflow. |

#### Comparison and disposition

| Area | Historical HyFloAPI | HidraAPI reference | DM-C1 disposition |
|---|---|---|---|
| Employee and inherited Person | `Employee.registrationNumber` maps to `employeeNumber`. `Person` supplied Arabic/Latin names, birth date and places, addresses, localities, country and picture. Those fields are on the current Employee, with nationality explicit and employment dates, contact data and type/status added. | `Employee` has equivalent core identity/contact data and hire/termination instants. It also has separate display names and FR/EN birthplace slots. `EmployeeAddress` stores dated typed address rows, street lines, postal snapshot and primary address. | Equivalent core profile. Partial for structured/address history, separately curated display labels and translated birthplace variants. Keep one Arabic/Latin profile and day-level employment dates. Keep nationality and employee picture. Require a concrete profile/address workflow before adding a new aggregate or timezone/instant semantics. |
| Organization unit and position | `Structure`, `StructureType`, and `Job` map by business meaning to OrganizationUnit, OrganizationUnitType and Position. Parent, stable codes and labels are retained. Earlier job-to-structure and employee-to-job links are expressed through dated assignments. | Equivalent unit hierarchy, position levels, statuses and localized descriptions; HidraAPI adds a separate unit kind and uses instant validity. | Preserve COMPANY as an OrganizationUnitType code. A separate Company entity and OrganizationUnitKind stay excluded. Preserve current date precision under the one-effective-assignment rule. Keep appointed position distinct from Identity role. |
| Appointment, responsibility and shift | The earlier direct job assignment did not carry current dated transfer history. The old Employee.role association did not distinguish posts from access grants. | `EmployeeAssignment` adds appointment version, binding/policy IDs and revisions and event ID. Reporting lines, contact points, snapshots, operational scopes, shifts, responsibilities and delegations have separate records. | Equivalent basic employee/unit/position assignment, richer governed appointment and shift models absent. Preserve the accepted atomic transfer. Admit those records only with a selected business workflow, approval policy, and accepted owner boundaries. |
| Local account and credential | Earlier User records held login, email, password and account flags; Employee was linked directly. Current User/LocalCredential and statuses separate those responsibilities. | Equivalent core account, local hash and change time. HidraAPI stores display name, login counters and lock/time fields, and independent activation/suspension/disable instants. Session and authentication records also carry last-seen, IP/client, protocol and failure/risk fields. | Equivalent accepted LOCAL use cases. Partial for persistent lock counters, device/evidence enrichment and additional account projections. Preserve state and session histories, eligible actor checks and the registered lost-authority/credential deferrals. Revisit further evidence only with a privacy and retention purpose. |
| Roles, groups and authorization | Code/name catalogs, resource/action permissions and many-to-many role/group links precede current associations. Current RolePermission, GroupMembership and scoped role grants carry explicit links and lifecycle evidence. Legacy standalone Resource, catalog descriptions and resource-type active/protected markers have no one-to-one equivalents. | Role/group and permission definitions, direct/inherited grants and scoped membership overlap. Additional policy versions, expressions, direct permissions, delegation/approval references, external mappings and per-decision evidence have different authority semantics. | Partial by design. Retain the accepted capability manifest, supported resource types, temporal role grants and local provider. Missing external identity, policy ABAC data and approval-backed delegation are outside the selected scope. Future resource registration belongs with its owning modules. Retain the current label models pending the selected localization scope. |
| Geography and point locations | Country, State, District, Locality and Location map by meaning. The current required Country→State hierarchy and active/postal data extend the legacy catalog. Historical Zone and the ordered infrastructure Coordinate sequence have no direct Foundation equivalent. | AdministrativeState/District/Locality overlap on names, local codes, parent hierarchy, status and postal code. HidraAPI organization geography does not establish a global Country catalog or a shared Location contract. | Keep the Reference-owned Country and point Location contract. Extents, ordered alignment coordinates and route geometry require an Engineering owner. Do not treat historical Zone as a new geography or authorization scope without its business definition. |
| Languages and engineering units | No standalone equivalent catalog was identified in the selected legacy Foundation packages. | Document versions carry a language code. Engineering and operational mappings carry contextual unit declarations, which are separate from a shared catalog with conversions. | Keep the accepted Language and MeasurementUnit models. No User preferredLanguageId, QuantityType, conversion engine or reference-condition fields in this assessment. Later owner inputs must specify where engineering quantities and base conditions are authoritative. |
| File metadata and controlled document content | Legacy File stored extension, size, path and file type. Current opaque key, original filename, byte size and media type cover the metadata use. An extension can be obtained from an original name when present; no standalone extension column is needed for the current use. | `DocumentStorageObject` has provider/container, key/URI, size/type, encryption, checksum and verification state. `DocumentVersion` adds original filename, extension, language, uploader, lifecycle and approval evidence. | Partial overlap at metadata level. Preserve the Infra storage boundary and distinct document-version ownership. Revisit content integrity/hash verification once an Infra storage contract or controlled Documents workflow requires it. No upload, retrieval, revision or W07 acceptance inferred. |

#### Assessment decision and validation

- No new fields, tables or schema-only implementation envelope are supported by the selected Foundation workflows. Cross-owner existence/eligibility, protected appointment controls, file content integrity and richer security audit evidence need their corresponding owner contracts. Register the exact files and acceptance when an owner selects a concrete workflow. For any new relation, state requiredness, whether and where a physical FK is supported, lifecycle/deletion policy and positive and negative persistence scenarios. Preserve existing classifications, immutable evidence, accepted Identity outcomes, owner exclusions and historical numeric identifiers.
- Current allocations are `T_10_00_01`, `T_10_01_01–23`, `T_10_02_01–12` and `T_10_03_01–07`. The static inventory found 43 unique current table codes, consecutive business columns within each table and no collision with identifiers in the inspected legacy branch's Java tree. No allocation or renumbering is proposed. `A_01` is technical concurrency data and is shown only to reconcile the mapping.
- `HyFloApiIT` has a MySQL metamodel/repository check for all 43 entities, assignment transfer and overlap cases, geography/point/unit/file metadata readback, scoped-grant evidence and a dedicated scalar employee FK verifier. `HyFloApiTest` checks model rejection cases. Identity-focused ITs cover accepted flows and the IDN-26 regression. Existing source settings use default schema validation and disposable test `create-drop`; dev update is separate. No Flyway migration or runtime OpenAPI change is in this scope. Source inventory and static checks do not independently establish every physical constraint at runtime. Local environment provides Java 21 and lacks Docker. Hosted HyFloAPI Build on the assessment SHA remains the mandatory acceptance gate.

### DM-C1 assessment acceptance — 2026-11-26

Status: COMPLETED for the assessment scope. Exact assessment SHA `17f6a36512d86cd506083a7f43f6924c7626d1f4`, [HyFloAPI Build #100 attempt 1](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/45840248497), completed/success. Verify job `139979693459` passed Java 25, Maven clean verify, required test/JaCoCo/SBOM evidence and verified JAR upload. Optional dependency scan skipped. This accepts the delivered assessment. The owner subsequently named the proposed Reference entity `MeasurementDomain`; its schema change has no registered implementation envelope and is independent of C2.

## DM-C2 — Initial Coordination data model

Status: PLANNED — owner selected entity implementation following the five-module abstract design. This commit registers the single implementation envelope. Implement on owner Next after the exact-SHA registration build passes. Dependencies: DM-C1 assessment acceptance and unchanged existing Foundation contracts. Registration baseline `17f6a36512d86cd506083a7f43f6924c7626d1f4`, parent `efd83b92382c53838ba355229e20c952c6cfc809`, tree `90abd823b039f20f736d188bfaec26e98d672891`. Primary references: current HyFloAPI module ownership and historical HyFloAPI `HyFLoAPI-Model` at `ed68fdb1399c6e78c24909032d1cea58c8d941f8` (Parameter, Audited, WorkflowInstance/State/TargetType, Notification/NotificationType). Complement: HidraAPI main at `d72fc3a7e0b1b3c288e01b731b4bf0032f160410`, matching Configuration, Audit, Workflow, Notification and Integration persistence models. Current HyFloAPI C2 consists of package declarations. The following is the proposed schema allocation, to record in ARCHITECTURE.md as implemented only with the implementation.

Registration commit: `docs(coordination): register initial coordination data model`. Registration scope: update `docs/ROADMAP.md` only, no creates or deletes.

Implementation commit: `feat(coordination): add initial coordination data model`.

### Logical fields and physical table allocation

Every entity has an identity-generated Long PK `F_00`. Within each row, map fields in the shown order starting at `F_01`, with `?` denoting optional. Use explicit named unique constraints and restrictive same-module to-one FKs to `F_00` in their listed order, following AGENTS.md. Cross-module IDs remain positive scalars and do not establish a physical FK or public owner contract. Business instants use `Instant`. Suffix mutable FeatureFlag, WorkflowInstance, WorkflowTask, NotificationMessage and IntegrationRejectedRecord with optimistic-lock version `A_01`. Business catalogs are owner-persisted rows. Lifecycle facts such as definition publication and task completion are represented by timestamps. Technical primitive formats, transport channels, directions and processing outcomes can use validated technical codes. No Java business enums.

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
| T_20_04_03 | NotificationRequest | sourceModule, sourceEventId, targetReference?, requestedAt, notificationType | — |
| T_20_04_04 | NotificationMessage | channelCode, renderedSubject, renderedBody, readAt?, recipientUserId, notificationRequest, notificationTemplate? | notificationRequest + recipientUserId + channelCode |
| T_20_04_05 | NotificationDeliveryAttempt | attemptNumber, attemptedAt, outcome, failureCode?, notificationMessage | notificationMessage + attemptNumber |
| T_20_05_01 | ExternalSystem | code, nameAr?, nameFr?, nameEn?, enabled, ownerOrganizationUnitId | code |
| T_20_05_02 | IntegrationJobRun | operationCode, direction, startedAt, completedAt?, outcome?, triggeredByActorId?, externalSystem | — |
| T_20_05_03 | IntegrationExchangeMessage | direction, externalMessageId?, payloadReference?, payloadHash?, exchangedAt, correlationId, externalSystem, integrationJobRun? | externalSystem + direction + externalMessageId when present |
| T_20_05_04 | IntegrationRejectedRecord | recordReference, targetModule, failureStage, reasonCode, rejectedAt, resolvedAt?, integrationExchangeMessage | — |

Allocation checked against current main and the historical Model, Stable, NoAI and pre-reset main `a425a748f8e2dbfafcd0ff9b0387a499084e59b1` Java/SQL trees. No existing T_20_01 through T_20_05 allocation was found. Workflow's from/to fields qualify the common target type by role. New entity constructors require stable bounded codes and enforce optionality, positive foreign IDs and revision/sequence numbers, chronological bounds, at least one label per localized catalog row, and same-owner graph consistency. Apply storage and Bean Validation bounds to persisted text and identifiers. Avoid write-capable generic repository surfaces. Defined relationships are restrictive and use no cascading entity removal.

### Invariants and scope boundaries

- **Configuration.** Parameter definition sets the supported scalar format (text, integer, decimal or boolean). Validate each stored value against its definition and disallow invalid dates. Store effective revisions immutably apart from controlled window closure. A future write use case must serialize per-parameter history changes and reject overlapping windows, including simultaneous writes. Until then no public value lookup or mutation is exposed. Feature flags represent a current business switch. Secrets, override hierarchy, dynamic expressions and engineering-input substitution are outside this package.
- **Audit.** Store attributed action, target and time, bounded outcome evidence, and separately attributed protected-access evidence. An explicitly system-originated event may omit actorId. When masked, persist no raw before/after values. Keep evidence insert-oriented, with immutable fields after creation and no deletion or merge surface. Sanitization policy, general Audit wiring and export approval/support require their own selected owner uses.
- **Workflow.** Each instance pins a published, eligible definition revision and the exact owner target revision reference, with its current state belonging to that definition. Record every applied decision with actor, decision time, sequence and the exact transition. Transitions cannot connect states from distinct revisions, and history task context must belong to that instance and source state. Task assignments require at least one eligible assignee indication at model level (actor ID or role ID). No task permission resolution, workflow execution service or final owner mutation is in scope. Publication-time graph completeness/hard eligibility checks and transactional application of a decision and history must be proved when the Workflow use case is selected. Definition and transition data admitted for an instance must preserve interpretation of historical decisions. Keep correction history through the appropriate owner workflow.
- **Notification.** Store request provenance, recipient/channel-specific rendered messages and distinct delivery attempts. Template revisions are pinned when used. Reading timestamps and attempted delivery are independent. Store technical results with bounded failure codes. No transport, acknowledgment of alarm or workflow, scheduling, dispatch, recipient authority resolution or delivery success is implied.
- **Integration.** Messages identify an external system and may reference a run for the same system and direction. A rejected record points to the original message and failed item and can retain resolution time. Store only controlled opaque references/digests for payload evidence, with no credentials or inline payload body. No connectors, jobs executing on startup, import admission, retry orchestration or live OT connectivity.

### Exact implementation allowlist

Create the entity and typed `Repository<Entity, Long>` for every row, plus the two test classes listed below. The repositories provide type binding only.

- `src/main/java/dz/sh/hyflo/modules/coordination/configuration/domain/model/Parameter.java`
- `src/main/java/dz/sh/hyflo/modules/coordination/configuration/infrastructure/persistence/repository/ParameterRepository.java`
- `src/main/java/dz/sh/hyflo/modules/coordination/configuration/domain/model/ParameterValue.java`
- `src/main/java/dz/sh/hyflo/modules/coordination/configuration/infrastructure/persistence/repository/ParameterValueRepository.java`
- `src/main/java/dz/sh/hyflo/modules/coordination/configuration/domain/model/FeatureFlag.java`
- `src/main/java/dz/sh/hyflo/modules/coordination/configuration/infrastructure/persistence/repository/FeatureFlagRepository.java`
- `src/main/java/dz/sh/hyflo/modules/coordination/audit/domain/model/AuditEvent.java`
- `src/main/java/dz/sh/hyflo/modules/coordination/audit/infrastructure/persistence/repository/AuditEventRepository.java`
- `src/main/java/dz/sh/hyflo/modules/coordination/audit/domain/model/AuditFieldChange.java`
- `src/main/java/dz/sh/hyflo/modules/coordination/audit/infrastructure/persistence/repository/AuditFieldChangeRepository.java`
- `src/main/java/dz/sh/hyflo/modules/coordination/audit/domain/model/AuditAccessRecord.java`
- `src/main/java/dz/sh/hyflo/modules/coordination/audit/infrastructure/persistence/repository/AuditAccessRecordRepository.java`
- `src/main/java/dz/sh/hyflo/modules/coordination/workflow/domain/model/WorkflowTargetType.java`
- `src/main/java/dz/sh/hyflo/modules/coordination/workflow/infrastructure/persistence/repository/WorkflowTargetTypeRepository.java`
- `src/main/java/dz/sh/hyflo/modules/coordination/workflow/domain/model/WorkflowDecisionType.java`
- `src/main/java/dz/sh/hyflo/modules/coordination/workflow/infrastructure/persistence/repository/WorkflowDecisionTypeRepository.java`
- `src/main/java/dz/sh/hyflo/modules/coordination/workflow/domain/model/WorkflowDefinition.java`
- `src/main/java/dz/sh/hyflo/modules/coordination/workflow/infrastructure/persistence/repository/WorkflowDefinitionRepository.java`
- `src/main/java/dz/sh/hyflo/modules/coordination/workflow/domain/model/WorkflowState.java`
- `src/main/java/dz/sh/hyflo/modules/coordination/workflow/infrastructure/persistence/repository/WorkflowStateRepository.java`
- `src/main/java/dz/sh/hyflo/modules/coordination/workflow/domain/model/WorkflowTransition.java`
- `src/main/java/dz/sh/hyflo/modules/coordination/workflow/infrastructure/persistence/repository/WorkflowTransitionRepository.java`
- `src/main/java/dz/sh/hyflo/modules/coordination/workflow/domain/model/WorkflowInstance.java`
- `src/main/java/dz/sh/hyflo/modules/coordination/workflow/infrastructure/persistence/repository/WorkflowInstanceRepository.java`
- `src/main/java/dz/sh/hyflo/modules/coordination/workflow/domain/model/WorkflowTask.java`
- `src/main/java/dz/sh/hyflo/modules/coordination/workflow/infrastructure/persistence/repository/WorkflowTaskRepository.java`
- `src/main/java/dz/sh/hyflo/modules/coordination/workflow/domain/model/WorkflowStateHistory.java`
- `src/main/java/dz/sh/hyflo/modules/coordination/workflow/infrastructure/persistence/repository/WorkflowStateHistoryRepository.java`
- `src/main/java/dz/sh/hyflo/modules/coordination/notification/domain/model/NotificationType.java`
- `src/main/java/dz/sh/hyflo/modules/coordination/notification/infrastructure/persistence/repository/NotificationTypeRepository.java`
- `src/main/java/dz/sh/hyflo/modules/coordination/notification/domain/model/NotificationTemplate.java`
- `src/main/java/dz/sh/hyflo/modules/coordination/notification/infrastructure/persistence/repository/NotificationTemplateRepository.java`
- `src/main/java/dz/sh/hyflo/modules/coordination/notification/domain/model/NotificationRequest.java`
- `src/main/java/dz/sh/hyflo/modules/coordination/notification/infrastructure/persistence/repository/NotificationRequestRepository.java`
- `src/main/java/dz/sh/hyflo/modules/coordination/notification/domain/model/NotificationMessage.java`
- `src/main/java/dz/sh/hyflo/modules/coordination/notification/infrastructure/persistence/repository/NotificationMessageRepository.java`
- `src/main/java/dz/sh/hyflo/modules/coordination/notification/domain/model/NotificationDeliveryAttempt.java`
- `src/main/java/dz/sh/hyflo/modules/coordination/notification/infrastructure/persistence/repository/NotificationDeliveryAttemptRepository.java`
- `src/main/java/dz/sh/hyflo/modules/coordination/integration/domain/model/ExternalSystem.java`
- `src/main/java/dz/sh/hyflo/modules/coordination/integration/infrastructure/persistence/repository/ExternalSystemRepository.java`
- `src/main/java/dz/sh/hyflo/modules/coordination/integration/domain/model/IntegrationJobRun.java`
- `src/main/java/dz/sh/hyflo/modules/coordination/integration/infrastructure/persistence/repository/IntegrationJobRunRepository.java`
- `src/main/java/dz/sh/hyflo/modules/coordination/integration/domain/model/IntegrationExchangeMessage.java`
- `src/main/java/dz/sh/hyflo/modules/coordination/integration/infrastructure/persistence/repository/IntegrationExchangeMessageRepository.java`
- `src/main/java/dz/sh/hyflo/modules/coordination/integration/domain/model/IntegrationRejectedRecord.java`
- `src/main/java/dz/sh/hyflo/modules/coordination/integration/infrastructure/persistence/repository/IntegrationRejectedRecordRepository.java`
- `src/test/java/dz/sh/hyflo/CoordinationModelTest.java`
- `src/test/java/dz/sh/hyflo/CoordinationPersistenceIT.java`

Update:
- `docs/ARCHITECTURE.md` — record actual table, field, key and owner inventory.
- `docs/ROADMAP.md` — append implementation evidence and exact-SHA acceptance state.

Delete: none. Total: 48 creates, 2 updates, 0 deletes.

### Implementation acceptance

- Focused model tests cover scalar typing and validity ordering, masked audit evidence, exact workflow revision and task/transition membership, actor attribution and reason requirements, and integration message/run ownership checks. Enforce the registered constraints on normal construction paths.
- Disposable MySQL 8.4 integration test verifies the JPA metamodel and Spring Data discovery for all 23 new entities, exact named physical columns/keys and FK targets, and one synthetic round-trip in each of the five modules. Exercise database rejection of a representative duplicate and dangling same-module FK, with isolated transactions for the rejected writes. Demonstrate frozen workflow links and separate read/delivery fields through round-trip. Keep current Foundation and Identity tests intact.
- Mandatory exact-SHA HyFloAPI Build with Java 25, full Surefire and real MySQL Failsafe, zero failures/errors/skips, retained verification evidence and JAR. This is the persistence layer only. The owner workflow packages must establish authorization, transactional concurrency, owner reference resolution and REST behavior when they are selected.
- Stop after the registration build is created or starts. Next executes the single DM-C2 implementation after registration acceptance. DM-C3 stays unselected.

## DM-C1-MEASUREMENT-DOMAIN — Classify measurement units by domain

Status: PLANNED — owner requested start on 2026-11-27. This stage registers the C1 Reference implementation envelope from Dataroad. Dependencies: accepted DM-C1 assessment and existing FDN-DATA-001, FDN-REPO-001 and FDN-SVC-001 Foundation contracts. Registration baseline `ce7b5559cda5eb068c6cb0201cedd0e5287387b0`, parent `17f6a36512d86cd506083a7f43f6924c7626d1f4`, tree `204026d1f7c092950a0db61588a0a55d4553737f`; [HyFloAPI Build #101 attempt 1](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/45843306622) completed/success on that exact baseline. Current HyFloAPI Reference is the mapping authority. Its unit model has no measurement domain, and the current and historical Java/SQL trees inspected do not allocate `T_10_03_08`.

- Add Reference-owned `MeasurementDomain` at `T_10_03_08`: generated Long ID `F_00`, canonical uppercase unique stable code `F_01` (64 characters maximum), Arabic `F_02`, French `F_03` and English `F_04` names (120 characters each, with at least one nonblank name). Use `T_10_03_08_UK_01` on code. The domain may have zero or many units; a reverse collection is unnecessary.
- Keep `MeasurementUnit` at `T_10_03_03` and preserve `F_00–F_06`, global unit-code uniqueness, case-sensitive symbols and retirement behavior. Add a required lazy to-one `measurementDomain` field on non-updatable `F_07`, with `T_10_03_03_FK_01` to `T_10_03_08.F_00`. Require the domain in the ordinary constructor and preserve the reference on retirement. Use restrictive deletion. For example, cubic metres and litres share VOLUME; cubic metres per hour belongs to VOLUMETRIC_FLOW_RATE.
- Use only disposable test schemas and synthetic fixtures. No seed catalog, conversions, reference conditions, HTTP, production migrations or existing-data backfill. A constructor-only service binding meets the existing Foundation discovery contract and exposes no application operation. This task is independent of the registered C2 scope, which remains pending diagram review and owner selection.

Registration commit: `docs(reference): register measurement domain schema`. Registration scope: update `docs/ROADMAP.md` only, with zero creates or deletes.

Implementation commit: `feat(reference): classify measurement units by domain`.

### Exact implementation allowlist

Create:
- `src/main/java/dz/sh/hyflo/modules/foundation/reference/domain/model/MeasurementDomain.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/reference/infrastructure/persistence/repository/MeasurementDomainRepository.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/reference/application/service/MeasurementDomainService.java`

Update:
- `src/main/java/dz/sh/hyflo/modules/foundation/reference/domain/model/MeasurementUnit.java`
- `src/test/java/dz/sh/hyflo/HyFloApiTest.java`
- `src/test/java/dz/sh/hyflo/HyFloApiIT.java`
- `docs/ARCHITECTURE.md`
- `docs/ROADMAP.md`

Delete: none. Total: 3 creates, 5 updates, 0 deletes.

### Implementation acceptance

- Verify stable code canonicalization and rejection of invalid codes, invalid localized names and a missing unit domain in the model.
- Verify the entity, its typed owner repository and constructor-only service in the existing Foundation discovery tests, with counts updated to 44. On disposable MySQL 8.4, verify the exact columns, named unique and FK constraints and required unit association. Round-trip two distinct units in one domain and confirm a retired unit retains that domain. Demonstrate rejection of duplicate domain codes, a null unit domain and a dangling FK, using isolated transactions for rejected writes.
- Require mandatory exact-SHA HyFloAPI Build with Java 25 and real MySQL Failsafe, zero failures/errors/skips, and existing Reference and Identity behavior preserved. Retain CI evidence and the verified JAR. Stop after registration CI starts. The next registered stage for this task is implementation after registration CI passes and the owner selects it.

### DM-C1-MEASUREMENT-DOMAIN implementation submission — 2026-11-27

Status: IN PROGRESS — implemented within the registered allowlist and submitted for hosted acceptance. Registration SHA `fd0854cc65f45a7a03c36fb0095b801920766f7d` passed [HyFloAPI Build #102](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/46031241105). The Reference catalog and required unit FK follow the registered mapping. Foundation discovery checks now expect 44 entities. The synthetic model and MySQL tests cover a shared domain, a retired unit retaining its domain, and duplicate, null and dangling-reference rejection. Local diff and allowlist checks passed. Local Maven stopped before compilation because Maven Central could not be resolved; the workspace has Java 21 and no Docker. Exact implementation CI and MySQL execution remain the acceptance gate. No subsequent task is selected.


### DM-C2 implementation submission — 2026-11-27

The owner approved the C2 class diagram. Implementation baseline `6402e29aa46665e19e73865a8af955d5f743d95a` (parent `fd0854cc65f45a7a03c36fb0095b801920766f7d`, tree `254e09bb296874960717ba1c7d2539cba5c1f111`). Exact-SHA [HyFloAPI Build #103](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/46033730570) completed successfully on the MeasurementDomain implementation, with the verification evidence and JAR retained. The registered C2 baseline build #101 also passed.

Status: IN PROGRESS — 23 Coordination entities, 23 typed owner repositories and two test classes submitted with the registered architecture inventory. Scope: 48 creates, 2 updates, 0 deletes. Static checks covered the complete file allowlist and Java syntax. Local Maven stopped before compilation because Maven Central could not be resolved. Mandatory hosted Java 25 and MySQL 8.4 verification on the implementation SHA is the acceptance gate. DM-C3 remains unselected.

### DM-C1-MEASUREMENT-DOMAIN and DM-C2 acceptance — 2026-11-28

Status: COMPLETED for both registered persistence scopes. MeasurementDomain implementation SHA `6402e29aa46665e19e73865a8af955d5f743d95a`: [HyFloAPI Build #103 attempt 1](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/46033730570), completed/success. Coordination implementation SHA `bbf0d002bc9e05f96dfbc23d4c59f9ab51bb9815`: [HyFloAPI Build #104 attempt 1](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/46035413971), completed/success. Both exact-SHA verify jobs passed Java 25 toolchain, build and verify, required test/SBOM evidence and verified JAR upload; optional security-scan job skipped. C2 verification and JAR artifacts are retained. C1 now has 44 entities; C2 adds 23 entities and 23 typed repositories. Acceptance is horizontal persistence only, not functional workflow, authorization, production migration or deployment acceptance.

## DM-C3 — Engineering data-model assessment

Status: IN PROGRESS — owner selected Next on 2026-11-28 following the proposed C2 closure and Engineering assessment. Dependencies: accepted DM-C1 and DM-C2; existing Foundation contracts. Baseline `bbf0d002bc9e05f96dfbc23d4c59f9ab51bb9815`, parent `6402e29aa46665e19e73865a8af955d5f743d95a`, tree `f91f3e2149e28b18be9e5c8b75273dc4a192968d`, Build #104 passed. Current Topology, Assets and Party contain package declarations only.

Primary source: current HyFloAPI and historical HyFloAPI HyFLoAPI-Model at `ed68fdb1399c6e78c24909032d1cea58c8d941f8`. Complementary source: HidraAPI at `d72fc3a7e0b1b3c288e01b731b4bf0032f160410` (previously recorded comparison baseline; refresh relevant newer source before final design). Preserve HyFlo business meaning and ownership in MODULES.md; do not automatically import Hidra schema.

Initial inventory from historical HyFlo Java models:
- Infrastructure inherits code, name, installation/commissioning/decommissioning dates, operational status and owner. Pipeline adds nominal diameter/thickness, length, roughness, design and operating minimum/maximum service pressures, design/operating capacity, material and coatings, system, departure/arrival terminals, manager and vendor set. PipelineSegment includes actual diameter, thickness, length, roughness, start/end chainage, material/coatings, endpoints, coordinates, terrain, environmental sensitivity, corrosion index and criticality. Preserve these operational meanings; determine units, precision, authoritative owner and classification versus measured value before mapping.
- PipelineSystem has product, status and structure. Facility has vendor, location and equipment; Station has type/system/pipeline links; Terminal has type and pipeline/facility links; ProcessingPlant and ProductionField have capacity, products, partners and respective links. Equipment has model/serial numbers, manufacturer, facility, operational status and manufacturing/installation/commissioning/last-maintenance/decommissioning dates.
- Partner and Vendor have name, short name, country and type. Alloy, Product and OperationalStatus plus historical type catalogs must be accounted for. Preserve historical table identifiers as applicable and check collisions before assigning new numbers.
- Topology owns network/pipe records and physical/hydraulic connectivity; Assets owns physical stations, installations and equipment; Party owns external identities and business roles. Preserve supplier of pipe explicitly, distinguish manufacturer from supplier, and avoid duplicate physical equipment masters. Do not require typed topology nodes at this stage merely to mirror Hidra. Use scalar IDs for cross-module references; no foreign entity dependencies. Review historic safety/condition fields for correct owner; do not discard them or treat them as live operational values.
- Complementary Hidra inventory includes graph nodes/connections, physical network revisions, survey route profiles, facility/equipment and installed-unit models, and Party role assignments/profile/qualification models. Review field-level equivalence and adopt only justified gaps; no wholesale import.

Assessment registration allowlist: create none; update `docs/ROADMAP.md` only; delete none. Commit: `docs(engineering): accept prior schemas and select C3 assessment`.

Assessment deliverable: full C3 operational-field inventory (including inherited fields), historical/current HyFlo and relevant Hidra exact-revision comparison, proposed module-local entity catalog, complete class diagram for all three modules, relationships/cardinalities, cross-module references, data types/units/requiredness, lifecycle and validation rules, physical numeric mapping and explicit dispositions for missing/duplicate/deferred fields. Present diagram to owner before any implementation. Then register an exact implementation allowlist and focused model/MySQL acceptance tests; no Java implementation, REST, seed data, live OT, migrations or solver in this registration. DM-C4 remains unselected. Stop after registration CI is created/queued/started.

### DM-C3 — Owner-approved accelerated horizontal execution and implementation envelope — 2026-11-28

Status: PLANNED — implementation registered following owner agreement to defer detailed model discussion to DM-REV and Next. This supersedes the separate per-circle design discussion/approval gate only; it does not waive explicit task selection, exact file scope, validation, safety, data integrity, ownership or CI. For C3–C6, propose the whole-circle diagram and record provisional design decisions, register exact implementation envelope, implement after the next explicit Next and passing registration CI, then accept on exact-SHA hosted evidence. DM-REV resolves all deferred decisions, checks cross-circle consistency and registers any corrections before vertical development. Do not treat provisional choices as production approval.

Baseline `54263a328459795ec8ee222f31dff9f17afb38c5`, parent `bbf0d002bc9e05f96dfbc23d4c59f9ab51bb9815`, tree `64d514086f59678c9966d7f927a8a82bf717fee0`, [Build #105 attempt 1](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/46170801435) completed/success. Historical HyFloAPI `ed68fdb1399c6e78c24909032d1cea58c8d941f8` primary; HidraAPI main `d72fc3a7e0b1b3c288e01b731b4bf0032f160410` complementary; current main contains no C3 entities. Scope: 34 Engineering entities plus two Reference prerequisites Product and Alloy. This is one task, not separate C1 or C3 subtasks.

Historical field disposition: preserve nominal diameter and thickness designation separately from numeric physical geometry; retain pipeline/segment material, coatings, endpoints, length, roughness, pressure/capacity, ownership, manager, lifecycle and ordered coordinates. Preserve generic Facility with classification instead of historical joined station/terminal/plant/field inheritance; parent facility and product/party associations represent containment and partners, system-facility association represents network participation. ProcessingPlant/ProductionField processing relation is represented as a provisional parentFacility only where actually containment; non-containment process relationship is deferred to DM-REV, not silently inferred. Vendor/Partner types map to Party roles; CompanyType maps to PartyType where legal classification is intended. Manufacturer versus supplier is distinct. Equipment model and installation history represent model/serial/manufacturing/installation/commissioning; completed maintenance orders represent last maintenance (legacy date without evidence requires later migration treatment). Terrain stored on segment; historical environmental sensitivity, corrosion index and criticality deferred explicitly to C5 Safety/DM-REV. Shared Product retains historical properties with optional reference conditions (not an EOS); Alloy is provisional historical material/coating catalog. No historical unit or reference basis is inferred. Hidra comparison adopts graph, system lifecycle, role history, installation, attribute values, work orders and revision evidence; defers typed nodes, full graph authoring/publication, detailed survey/installed-unit characteristic contracts, qualification/legal history, condition records, maintenance plans/spares and performance curves to relevant later tasks or DM-REV. No duplicate physical master. The prior diagrams are the logical design; the ordered inventory below refines omissions (material IDs, pressure basis, endpoints and lifecycle fields). 

### Physical mapping and invariants

All generated Long IDs F_00; ordered fields below occupy F_01 onward. '?' optional; otherwise required. CAT catalogs have uppercase stable code max 64, at least one localized name max 120 and active. Ordinary codes bounded 64, names 160, descriptions/reasons 1000, external refs 160, contact value 254, hash 64 lowercase hex. IDs positive. LocalDate for calendar lifecycle and date values; Instant UTC for events and revision/effective instants. Sequence and revision positive int. Numeric engineering quantities BigDecimal precision 19 scale 6, latitude/longitude precision 10 scale 7, sulfur fraction 0..1; booleans Boolean where nullable, boolean otherwise. Product density kg/m³, dynamic viscosity Pa·s, flash point °C, temperature K, pressure bar absolute; values optional, no default zero; reference conditions when known. Length/chainage/elevation m; diameter/thickness/roughness mm; pressure bar absolute, conversion from gauge is an explicit later ingestion concern. Capacities use one explicit unit per record (both pipeline capacities share it), reference temperature/absolute pressure paired for standard gas volumetric flow when qualified. Unit domain checks, gas basis verification and external reference eligibility require owner application contracts before operational admission; no arbitrary default unit or pressure basis. No physical cross-module FK claim in this slice. Same-module associations lazy, named restrictive FK to F_00, numbered in association order; UKs numbered in listed order. Cross-module IDs scalar. No cascade deletion, orphan removal or generic CRUD. No new Java business enums; persisted catalogs above, technical value type strings NUMERIC/TEXT/BOOLEAN/DATE are code-enforced. Other provisional classification codes (terrain, maintenance status, lifecycle event and contact type) are bounded canonical strings pending catalog ownership review; do not hardcode customer values or treat them as validated business eligibility. 

Enforce ordinary construction and mutation invariants: positive diameter/thickness/length, twice thickness less than OD; roughness nonnegative; nonnegative absolute pressure, min ≤ max, operating max ≤ design max and operating min ≥ design min when known; capacity positive if present and paired with unit, reference conditions paired and positive; lifecycle dates ordered when present; segment end > start and within parent's length, no invented route geometry; latitude/longitude bounds, nonnegative chainage, unique ordered sequence; connection endpoints distinct and optional segment belongs to system; supplier segment belongs to supplied pipeline; publication evidence immutable, publishedAt/workflowInstanceId/publishedByActorId all present together, content SHA-256; facility parent cannot be self, broader hierarchy cycles later owner transaction; installation requires facility or segment and ordered dates, not both forbidden, no overlapping active installations to be enforced transactionally in later workflow; equipment model type agrees with equipment, manufacturer agrees if both known; attribute type agreement and exactly one populated value, numeric requires unit, nonnumeric no unit, effective intervals ordered; asset lifecycle event exactly one equipment/facility, resulting status and actor/reason required; maintenance dates ordered; role validity half-open and ordered. Overlap checks requiring multiple persisted rows, actor authentication, workflow decision semantics, reference owner resolution and authorization explicitly remain later service gates; no claim they are enforced by storage alone. Use no live operational data.

Current architecture ranges use T_10/T_20; the historical primary model uses T_02 for network and T_01 for geography. Five nonempty historical SQL dumps inspected contained no proposed T_30_01/02/03 or T_10_03_09/10 identifiers; two fetched SQL files returned empty and data-only dump was not inspected. Check complete historical Java mapping and remaining SQL before implementation; stop on actual collision, do not silently reallocate. Numeric allocations provisional until that check; retain existing accepted tables. 

#### foundation/reference

| Table | Entity | Ordered fields after F_00 | Unique keys |
|---|---|---|---|
| T_10_03_09 | Product | code, nameAr?, nameFr?, nameEn?, density?, dynamicViscosity?, flashPoint?, sulfurMassFraction?, hazardous?, active, propertyTemperatureK?, propertyPressureBarAbsolute? | code |
| T_10_03_10 | Alloy | code, nameAr?, nameFr?, nameEn?, descriptionAr?, descriptionFr?, descriptionEn?, active | code |

#### engineering/topology

| Table | Entity | Ordered fields after F_00 | Unique keys |
|---|---|---|---|
| T_30_01_01 | PipelineSystemType | code, nameAr?, nameFr?, nameEn?, active | code |
| T_30_01_02 | PipelineType | code, nameAr?, nameFr?, nameEn?, active | code |
| T_30_01_03 | OperationalStatus | code, nameAr?, nameFr?, nameEn?, active | code |
| T_30_01_04 | ConnectionType | code, nameAr?, nameFr?, nameEn?, active | code |
| T_30_01_05 | FlowDirection | code, nameAr?, nameFr?, nameEn?, active | code |
| T_30_01_06 | PipelineSystem | code, nameAr?, nameFr?, nameEn?, commissioningDate?, retirementDate?, productId?, ownerOrganizationUnitId, pipelineSystemType, operationalStatus | code |
| T_30_01_07 | Pipeline | code, name, nominalDiameter, nominalThicknessDesignation?, outsideDiameterMm, wallThicknessMm, lengthM, roughnessMm?, designMaxPressureBarAbsolute?, designMinPressureBarAbsolute?, operatingMaxPressureBarAbsolute?, operatingMinPressureBarAbsolute?, designCapacity?, operatingCapacity?, capacityReferenceTemperatureK?, capacityReferencePressureBarAbsolute?, installationDate?, commissioningDate?, decommissioningDate?, retirementDate?, ownerOrganizationUnitId, managerOrganizationUnitId?, productId?, capacityUnitId?, constructionMaterialId?, exteriorCoatingId?, interiorCoatingId?, departureFacilityId?, arrivalFacilityId?, pipelineSystem, pipelineType, operationalStatus | code |
| T_30_01_08 | PipelineSegment | code, name, outsideDiameterMm, wallThicknessMm, lengthM, roughnessMm?, startPointM, endPointM, installationDate?, commissioningDate?, decommissioningDate?, retirementDate?, terrainType?, ownerOrganizationUnitId, constructionMaterialId?, exteriorCoatingId?, interiorCoatingId?, departureFacilityId?, arrivalFacilityId?, pipeline, operationalStatus | pipeline+code |
| T_30_01_09 | Coordinate | sequence, latitude, longitude, elevationM?, chainageM?, pipelineSegment | pipelineSegment+sequence |
| T_30_01_10 | TopologyNode | code, name, locationId?, facilityId?, operationalStatus | code |
| T_30_01_11 | TopologyConnection | code, nominalCapacity?, capacityUnitId?, pipelineSystem, fromTopologyNode, toTopologyNode, pipelineSegment?, connectionType, flowDirection, operationalStatus | pipelineSystem+code |
| T_30_01_12 | PipelineSupplier | supplyDate?, contractReference?, batchReference?, partyId, pipeline, pipelineSegment? | none |
| T_30_01_13 | PipelineSystemFacility | facilityId, pipelineSystem | pipelineSystem+facilityId |
| T_30_01_14 | TopologyRevision | revisionNumber, contentHash, publishedAt?, snapshotFileId, workflowInstanceId?, publishedByActorId?, pipelineSystem | pipelineSystem+revisionNumber |

#### engineering/assets

| Table | Entity | Ordered fields after F_00 | Unique keys |
|---|---|---|---|
| T_30_02_01 | FacilityType | code, nameAr?, nameFr?, nameEn?, active | code |
| T_30_02_02 | EquipmentType | code, nameAr?, nameFr?, nameEn?, active | code |
| T_30_02_03 | AssetStatus | code, nameAr?, nameFr?, nameEn?, active | code |
| T_30_02_04 | Facility | code, name, capacity?, installationDate?, commissioningDate?, decommissioningDate?, retirementDate?, capacityUnitId?, locationId?, ownerOrganizationUnitId, supplierPartyId?, facilityType, assetStatus, parentFacility? | code |
| T_30_02_05 | Equipment | code, name, serialNumber?, batchNumber?, modelNumber?, manufacturingDate?, decommissioningDate?, retirementDate?, manufacturerPartyId?, ownerOrganizationUnitId, equipmentType, equipmentModel?, assetStatus | code |
| T_30_02_06 | EquipmentModel | code, name, modelNumber, technicalDescription?, manufacturerPartyId, equipmentType | manufacturerPartyId+code |
| T_30_02_07 | EquipmentInstallation | installationDate, commissioningDate?, removalDate?, pipelineSegmentId?, installerPartyId?, evidenceFileId?, equipment, facility? | equipment+installationDate |
| T_30_02_08 | EquipmentAttributeDefinition | code, nameAr?, nameFr?, nameEn?, valueType, required, active, measurementDomainId?, equipmentType | equipmentType+code |
| T_30_02_09 | EquipmentAttributeValue | numericValue?, textValue?, booleanValue?, dateValue?, effectiveFrom, effectiveTo?, measurementUnitId?, equipment, equipmentAttributeDefinition | equipment+equipmentAttributeDefinition+effectiveFrom |
| T_30_02_10 | AssetLifecycleEvent | eventCode, occurredAt, reason, actorId, equipment?, facility?, previousAssetStatus?, resultingAssetStatus | none |
| T_30_02_11 | MaintenanceWorkOrder | code, description, plannedAt?, startedAt?, completedAt?, statusCode, assignedOrganizationUnitId?, assignedActorId?, workflowInstanceId?, equipment | code |
| T_30_02_12 | FacilityProduct | productId, facility | facility+productId |
| T_30_02_13 | FacilityParty | partyId, partyRoleId, facility | facility+partyId+partyRoleId |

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


### Exact implementation allowlist

Create (76):
- `src/main/java/dz/sh/hyflo/modules/foundation/reference/domain/model/Product.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/reference/infrastructure/persistence/repository/ProductRepository.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/reference/application/service/ProductService.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/reference/domain/model/Alloy.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/reference/infrastructure/persistence/repository/AlloyRepository.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/reference/application/service/AlloyService.java`
- `src/main/java/dz/sh/hyflo/modules/engineering/topology/domain/model/PipelineSystemType.java`
- `src/main/java/dz/sh/hyflo/modules/engineering/topology/infrastructure/persistence/repository/PipelineSystemTypeRepository.java`
- `src/main/java/dz/sh/hyflo/modules/engineering/topology/domain/model/PipelineType.java`
- `src/main/java/dz/sh/hyflo/modules/engineering/topology/infrastructure/persistence/repository/PipelineTypeRepository.java`
- `src/main/java/dz/sh/hyflo/modules/engineering/topology/domain/model/OperationalStatus.java`
- `src/main/java/dz/sh/hyflo/modules/engineering/topology/infrastructure/persistence/repository/OperationalStatusRepository.java`
- `src/main/java/dz/sh/hyflo/modules/engineering/topology/domain/model/ConnectionType.java`
- `src/main/java/dz/sh/hyflo/modules/engineering/topology/infrastructure/persistence/repository/ConnectionTypeRepository.java`
- `src/main/java/dz/sh/hyflo/modules/engineering/topology/domain/model/FlowDirection.java`
- `src/main/java/dz/sh/hyflo/modules/engineering/topology/infrastructure/persistence/repository/FlowDirectionRepository.java`
- `src/main/java/dz/sh/hyflo/modules/engineering/topology/domain/model/PipelineSystem.java`
- `src/main/java/dz/sh/hyflo/modules/engineering/topology/infrastructure/persistence/repository/PipelineSystemRepository.java`
- `src/main/java/dz/sh/hyflo/modules/engineering/topology/domain/model/Pipeline.java`
- `src/main/java/dz/sh/hyflo/modules/engineering/topology/infrastructure/persistence/repository/PipelineRepository.java`
- `src/main/java/dz/sh/hyflo/modules/engineering/topology/domain/model/PipelineSegment.java`
- `src/main/java/dz/sh/hyflo/modules/engineering/topology/infrastructure/persistence/repository/PipelineSegmentRepository.java`
- `src/main/java/dz/sh/hyflo/modules/engineering/topology/domain/model/Coordinate.java`
- `src/main/java/dz/sh/hyflo/modules/engineering/topology/infrastructure/persistence/repository/CoordinateRepository.java`
- `src/main/java/dz/sh/hyflo/modules/engineering/topology/domain/model/TopologyNode.java`
- `src/main/java/dz/sh/hyflo/modules/engineering/topology/infrastructure/persistence/repository/TopologyNodeRepository.java`
- `src/main/java/dz/sh/hyflo/modules/engineering/topology/domain/model/TopologyConnection.java`
- `src/main/java/dz/sh/hyflo/modules/engineering/topology/infrastructure/persistence/repository/TopologyConnectionRepository.java`
- `src/main/java/dz/sh/hyflo/modules/engineering/topology/domain/model/PipelineSupplier.java`
- `src/main/java/dz/sh/hyflo/modules/engineering/topology/infrastructure/persistence/repository/PipelineSupplierRepository.java`
- `src/main/java/dz/sh/hyflo/modules/engineering/topology/domain/model/PipelineSystemFacility.java`
- `src/main/java/dz/sh/hyflo/modules/engineering/topology/infrastructure/persistence/repository/PipelineSystemFacilityRepository.java`
- `src/main/java/dz/sh/hyflo/modules/engineering/topology/domain/model/TopologyRevision.java`
- `src/main/java/dz/sh/hyflo/modules/engineering/topology/infrastructure/persistence/repository/TopologyRevisionRepository.java`
- `src/main/java/dz/sh/hyflo/modules/engineering/assets/domain/model/FacilityType.java`
- `src/main/java/dz/sh/hyflo/modules/engineering/assets/infrastructure/persistence/repository/FacilityTypeRepository.java`
- `src/main/java/dz/sh/hyflo/modules/engineering/assets/domain/model/EquipmentType.java`
- `src/main/java/dz/sh/hyflo/modules/engineering/assets/infrastructure/persistence/repository/EquipmentTypeRepository.java`
- `src/main/java/dz/sh/hyflo/modules/engineering/assets/domain/model/AssetStatus.java`
- `src/main/java/dz/sh/hyflo/modules/engineering/assets/infrastructure/persistence/repository/AssetStatusRepository.java`
- `src/main/java/dz/sh/hyflo/modules/engineering/assets/domain/model/Facility.java`
- `src/main/java/dz/sh/hyflo/modules/engineering/assets/infrastructure/persistence/repository/FacilityRepository.java`
- `src/main/java/dz/sh/hyflo/modules/engineering/assets/domain/model/Equipment.java`
- `src/main/java/dz/sh/hyflo/modules/engineering/assets/infrastructure/persistence/repository/EquipmentRepository.java`
- `src/main/java/dz/sh/hyflo/modules/engineering/assets/domain/model/EquipmentModel.java`
- `src/main/java/dz/sh/hyflo/modules/engineering/assets/infrastructure/persistence/repository/EquipmentModelRepository.java`
- `src/main/java/dz/sh/hyflo/modules/engineering/assets/domain/model/EquipmentInstallation.java`
- `src/main/java/dz/sh/hyflo/modules/engineering/assets/infrastructure/persistence/repository/EquipmentInstallationRepository.java`
- `src/main/java/dz/sh/hyflo/modules/engineering/assets/domain/model/EquipmentAttributeDefinition.java`
- `src/main/java/dz/sh/hyflo/modules/engineering/assets/infrastructure/persistence/repository/EquipmentAttributeDefinitionRepository.java`
- `src/main/java/dz/sh/hyflo/modules/engineering/assets/domain/model/EquipmentAttributeValue.java`
- `src/main/java/dz/sh/hyflo/modules/engineering/assets/infrastructure/persistence/repository/EquipmentAttributeValueRepository.java`
- `src/main/java/dz/sh/hyflo/modules/engineering/assets/domain/model/AssetLifecycleEvent.java`
- `src/main/java/dz/sh/hyflo/modules/engineering/assets/infrastructure/persistence/repository/AssetLifecycleEventRepository.java`
- `src/main/java/dz/sh/hyflo/modules/engineering/assets/domain/model/MaintenanceWorkOrder.java`
- `src/main/java/dz/sh/hyflo/modules/engineering/assets/infrastructure/persistence/repository/MaintenanceWorkOrderRepository.java`
- `src/main/java/dz/sh/hyflo/modules/engineering/assets/domain/model/FacilityProduct.java`
- `src/main/java/dz/sh/hyflo/modules/engineering/assets/infrastructure/persistence/repository/FacilityProductRepository.java`
- `src/main/java/dz/sh/hyflo/modules/engineering/assets/domain/model/FacilityParty.java`
- `src/main/java/dz/sh/hyflo/modules/engineering/assets/infrastructure/persistence/repository/FacilityPartyRepository.java`
- `src/main/java/dz/sh/hyflo/modules/engineering/party/domain/model/PartyType.java`
- `src/main/java/dz/sh/hyflo/modules/engineering/party/infrastructure/persistence/repository/PartyTypeRepository.java`
- `src/main/java/dz/sh/hyflo/modules/engineering/party/domain/model/PartyStatus.java`
- `src/main/java/dz/sh/hyflo/modules/engineering/party/infrastructure/persistence/repository/PartyStatusRepository.java`
- `src/main/java/dz/sh/hyflo/modules/engineering/party/domain/model/PartyRole.java`
- `src/main/java/dz/sh/hyflo/modules/engineering/party/infrastructure/persistence/repository/PartyRoleRepository.java`
- `src/main/java/dz/sh/hyflo/modules/engineering/party/domain/model/Party.java`
- `src/main/java/dz/sh/hyflo/modules/engineering/party/infrastructure/persistence/repository/PartyRepository.java`
- `src/main/java/dz/sh/hyflo/modules/engineering/party/domain/model/PartyRoleAssignment.java`
- `src/main/java/dz/sh/hyflo/modules/engineering/party/infrastructure/persistence/repository/PartyRoleAssignmentRepository.java`
- `src/main/java/dz/sh/hyflo/modules/engineering/party/domain/model/PartyAddress.java`
- `src/main/java/dz/sh/hyflo/modules/engineering/party/infrastructure/persistence/repository/PartyAddressRepository.java`
- `src/main/java/dz/sh/hyflo/modules/engineering/party/domain/model/PartyContactPoint.java`
- `src/main/java/dz/sh/hyflo/modules/engineering/party/infrastructure/persistence/repository/PartyContactPointRepository.java`
- `src/test/java/dz/sh/hyflo/EngineeringModelTest.java`
- `src/test/java/dz/sh/hyflo/EngineeringPersistenceIT.java`

Update (3):
- `src/test/java/dz/sh/hyflo/HyFloApiIT.java` — change the two Foundation entity discovery counts from 44 to 46, preserve existing cases.
- `docs/ARCHITECTURE.md` — actual mapping and ownership inventory, record deferred gaps.
- `docs/ROADMAP.md` — submission and acceptance evidence.

Delete: none. Total 76 creates, 3 updates, 0 deletes. No C3 services (typed repository binding only); two Reference constructor-only services preserve existing Foundation contract. Registration updates ROADMAP only; no source edits. Registration commit: `docs(engineering): register C3 schema and deferred review`. Implementation commit: `feat(engineering): add initial engineering data model`.

### Acceptance

- Exact allowlist; model tests exercise geometry, pressure/units pairing, date/chainage/order, supplier membership, endpoint/system ownership, publication evidence, installation/model consistency, typed attribute exclusivity, lifecycle attribution and role intervals; reject invalid ordinary model paths, preserve existing checks.
- MySQL 8.4 IT verifies all 36 new entity/repository bindings, exact columns/UK/FK target and nullability, two Reference services and 46 Foundation discovery count; round-trip synthetic product/alloy, pipeline/segment/coordinate, two nodes and connection, supplier and revision, facility/equipment/model/installation/attribute, lifecycle/work order, party/roles/address/contact. Check representative duplicate and dangling same-module FK with isolated transactions; no test suppression. Confirm cross-module references retained as IDs, not falsely claimed foreign keys. Existing C1/C2 and Identity suites unchanged except discovery counts.
- Required exact-SHA Java 25 Maven clean verify with Surefire and real MySQL Failsafe, zero errors/failures/skips, evidence and JAR retained. Optional security scan separate. No REST, seeds, migrations, deployment, solver or production qualification. Stop after registration CI created/queued/started. Next selects the registered implementation after successful CI. DM-C4 remains unselected.

### DM-C3 implementation submission — 2026-11-28

Status: IN PROGRESS — implemented the registered 36 entities (34 C3 + Product and Alloy), 36 typed owner repositories, two Reference constructor-only services and two focused test classes. Updated two Foundation discovery assertions to 46 and registered actual physical inventory in ARCHITECTURE.md. Scope 76 creates, 3 updates, 0 deletes. Exact baseline `d8afc024478f1e671e33ee495f78781158d7fd58`; [Build #106 attempt 1](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/46183871441) completed/success. Historical primary model table identifiers and all eight historical SQL dumps checked against proposed ranges, no collision found (the two large SQL dumps were retrieved via blob). Current C3 packages were empty and Reference T_10_03_09/10 unallocated. Generated source matches exact registered allowlist and field order; hosted Java 25 compile and MySQL verification are pending, not claimed passed. No local toolchain execution through the repository connector. All cross-owner reference eligibility and deferred DM-REV design discussions remain recorded. No REST, seeds, migration, solver, deployment, or production qualification. DM-C4 remains unselected.

### DM-C3 acceptance — 2026-11-28

Status: COMPLETED for the registered horizontal persistence scope. Implementation SHA `8b0e1c942fe3f822b1d0f8d9cc691161faf42f24`, parent `d8afc024478f1e671e33ee495f78781158d7fd58`, tree `0c8fbc7b5e0bafb9d8a4fc5c96818e749b680e75`. [HyFloAPI Build #107 attempt 1](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/46185401853) completed/success, verify job 141104061689 passed Java 25 toolchain, Maven build/verify, required test and SBOM evidence and verified JAR upload. Verification and JAR artifacts retained; optional security scan skipped. Exact allowlist 76 creates, 3 updates, 0 deletes. 46 Foundation + 23 Coordination + 34 Engineering = 103 implemented business entities. This accepts initial persistence only, not operational admission, owner eligibility, safety qualification or production deployment. Deferred decisions remain in DM-REV; no re-opening C3 by default.

## DM-C4 — Operation data-model assessment

Status: IN PROGRESS — selected by owner Next, 2026-11-28. Dependencies: accepted DM-C1, DM-C2 and DM-C3. Baseline `8b0e1c942fe3f822b1d0f8d9cc691161faf42f24`, parent `d8afc024478f1e671e33ee495f78781158d7fd58`, tree `0c8fbc7b5e0bafb9d8a4fc5c96818e749b680e75`, Build #107 passed. All six Operation domain model packages contain only package-info.java. Sources: current HyFloAPI as mapping/ownership authority; historical HyFloAPI HyFLoAPI-Model `ed68fdb1399c6e78c24909032d1cea58c8d941f8` as primary business-schema reference; complementary HidraAPI main `d72fc3a7e0b1b3c288e01b731b4bf0032f160410`, confirmed live. Follow accelerated horizontal strategy: design complete circle, register assumptions and exact implementation allowlist, no separate per-circle discussion approval; global review in DM-REV.

Initial source-derived operational inventory and candidate boundaries (not yet final entity list):
- Telemetry: historical FlowReading (date, volume m3 and Mscf, inlet/outlet pressure, temperature, notes, submission/validation/recording times, pipeline, status, workflow, data source, reading slot, recorded/validated employee), FlowVolumeReading (volume, infrastructure, product, operation type, actor/times and workflow), SegmentFlowReading (pressure, temperature, flow rate, contained volume, calculation time/method, source reading, data source, slot, segment, validation status). Separate immutable raw evidence, qualified measurement and derived estimates; preserve actor, method, source and time basis; do not mislabel simulated or calculated values as measured. Complementary Hidra source/point/binding, device, ingestion batch, quality assessment, trusted reading and quarantine models. Units owned by Reference; no duplicate TelemetryUnit master. Record standard gas reference conditions and pressure basis explicitly; no assumption of historical gauge/absolute or volume reference conditions.
- Monitoring: historical FlowThreshold (pressure/temperature/flow/contained-volume ranges, tolerance, active, pipeline), FlowDeviation (metric, actual, expected, absolute/relative difference, baseline, date, reading and plan), FlowAnomaly (type, severity/confidence, model, explanation, time, reading/segment). Adopt configurable metric-specific rules/thresholds, evaluations and plan-actual deviation evidence, preserve observed value and exact target revision. Historical FlowAlert acknowledgement/resolution and notification provenance allocated to C5 Alarm and C2 Notification; FlowIncident to C5 Incident. ML model results and confidence ownership reviewed for C6 Analytics; monitoring must retain evidence references without duplicating authoritative insights. Complementary Hidra MonitoringRule, MonitoringThreshold, MonitoringEvaluation, OperationalState, PlanActualDeviation, alert candidates.
- Planning: historical FlowPlan (day, volume m3 and Mscf, inlet/outlet pressure, temperature, pipeline, status, scenario, notes, submission and approval actors/time, revision predecessor) and FlowForecast (date, predicted/adjusted/actual volume, accuracy, adjustment reason, infrastructure, product, operation type, supervisor). Adopt period, plan/revision, explicit metric targets, constraints and nominations, with immutable approved revisions and workflow/actor references. Forecast series/point vs C6 prediction ownership to resolve; no silent replacement of original forecast with adjusted values. Preserve observed actual evidence by reference. Complementary Hidra plan/revision/target/nomination/forecast models.
- Custody: no equivalent full historical custody ledger established from reviewed models; FlowVolumeReading is relevant source evidence, not commercial transfer proof. Complementary Hidra agreement/parties, transfer point, metering system, measurement period, measurement snapshot, ticket/lines, quantity calculation, correction factors, quality sample/certificate, discrepancy and reconciliation. Choose minimum initial traceable custody schema, preserve parties, product, unit and reference conditions; measured and corrected quantities distinct; no certified fiscal metering or automatic settlement.
- Documents: reuse Foundation Infra File identity/storage, C2 workflow and audit. Complementary Hidra document, version, target link, review reference, storage object, access grant/retention/extraction models. Avoid duplicate file master and avoid claiming access-control enforcement from data shape. Preserve version provenance and target ownership.
- Reporting: complementary Hidra definition, template/version, request/run, parameters, data-source bindings, input snapshot, output artifact and publication models. Initial report definition/revision, request/run, input and output metadata; no arbitrary SQL execution, report engine, automated distribution or generic access bypass. Documents owns controlled document versions; Analytics owns analytical results.

Assessment registration scope: update `docs/ROADMAP.md` only; 0 creates, 1 update, 0 deletes. Commit `docs(operation): accept C3 and select C4 assessment`.

Next deliverable: compare relevant historical flow catalogs and inherited fields, complementary Hidra exact field mappings, propose complete C4 class diagram and concrete entity inventory across six modules, preserve actor/time/source/measurement provenance, enforce requiredness and units, avoid C2/C3/C5/C6 duplicate ownership, identify deferred decisions for DM-REV and register exact implementation envelope. Physical ranges provisionally T_40_01 through T_40_06 in module order, subject to actual historical collision check. No Java implementation in this registration. No REST, seed data, live telemetry/SCADA, migrations, production calculations, reporting execution or deployment. DM-C5 remains unselected. Stop after registration CI created/queued/started.

### DM-C4 — Complete initial schema and implementation envelope — 2026-11-28

Status: PLANNED — registered for implementation on next owner Next after passing registration CI. Prior assessment exact SHA `b93bc5989ad4c60e05074f1e42f28ee0176aa2a0`, parent `8b0e1c942fe3f822b1d0f8d9cc691161faf42f24`, tree `bc3a1d406aac05ce782ed65d538ff0d0c6d445ce`; [Build #108](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/46186219472) completed/success, mandatory verify passed, optional security scan skipped. Historical HyFloAPI `ed68fdb1399c6e78c24909032d1cea58c8d941f8` primary, complementary HidraAPI `d72fc3a7e0b1b3c288e01b731b4bf0032f160410` (live main), current HyFloAPI ownership and physical convention authoritative. All 8 historical SQL dumps checked for T_40_01–06 collisions: none. Prior C3 historical Java model inventory found T_00–05 allocations; no proposed range evidenced in current architecture. Complete remaining current/historical source allocation check before implementation; stop on actual collision. 59 initial entities and typed repositories across six owners; no new Foundation entities. All source facts represented at business-meaning level or explicitly deferred below, not a claim of full field-by-field parity with all complementary Hidra models.

Source dispositions:
- Historical FlowReading and FlowVolumeReading split into metric-specific TelemetryReading records with correlation, date/slot and observation period, explicit source binding, actor and employee provenance, raw unit/basis, notes, product and operation classification; volumeM3 and volumeMscf can be separate same-period records, not implicit equivalent conversions. Inlet/outlet pressure, temperature, volume and segment flow/contained volume represented by MeasurementMetric; points and bindings identify engineering target and source. Segment calculation time/method and source reading preserved via self reference, not classified as measured. Validation status and assessor actor/time/workflow in TelemetryQualityAssessment, accepted measurement snapshot in TrustedTelemetryReading. Source nature, DataSource multilingual labels/descriptions, ReadingSlot local times/order, QualityFlag severity, ValidationStatus and OperationType preserved. GenericModel technical id/version is not business data; avoid new versions on immutable records. No duplicate TelemetryUnit. Hidra devices/endpoints/tag mapping/quarantine raw details and batch execution deferred to telemetry ingestion workflows; retain count/provenance, no live acquisition.
- Historical FlowThreshold → metric-specific MonitoringThreshold revisions (bounds/tolerance, effective interval, unit/basis). FlowDeviation → PlanActualDeviation (actual, expected, difference and percent, baseline, exact reading/target). FlowAnomaly model/confidence/explanation to C6 Analytics with source evidence; FlowAlert lifecycle to C5 Alarm, notification to C2; FlowIncident to C5 Incident. Alert candidate is not an alarm or acknowledgement. Evaluation outcome and severity are separate catalogs. Hidra state snapshots represented as immutable OperationalState records rather than overwrite current state. No executable expressions or evaluation engine.
- Historical FlowPlan → OperationalPlan + PlanRevision + PlanTarget per metric, with scenario code, notes, submitted/approved actor/time, previous revision and workflow. Date represented by period and target intervals. Employee identity resolved through Identity association when workflow enabled; actor IDs not user-supplied assertions. Historical FlowForecast → ForecastSeries/Point, original and adjustment retained, actual value evidence reference, accuracy optional, supervisor employee and product/operation type; C6 owns computational model outputs, Planning owns forecast adoption and adjustment. No auto-forecast or nomination acceptance. Plan constraints and nomination adopted from Hidra; advanced schedule/scenario and approval governance deferred.
- Custody complementary Hidra agreement/party, transfer point, metering system, period, snapshot, quantity calculation, ticket/line, reconciliation/discrepancy, quality sample. Quality certificates and calibration evidence reference DocumentVersion. Gross/standard/net/mass quantities can have separate explicitly identified records/units; detailed multi-basis calculation components, batch/meter-run snapshots, correction-factor catalogs and settlement deferred. No conversion or official fiscal result implied.
- Documents complementary document/version/target link with type/classification/status; Foundation File owns storage metadata, hash pinned in version; C2 Workflow owns review decision. No duplicate storage object, grants, retention/extraction workflow or API. Reporting complementary definition and revision (template metadata combined), parameters, request, run, input snapshot, output artifact. Report generation, scheduling, publication/distribution and rich output tables/charts deferred; controlled published documents remain Documents-owned. No arbitrary SQL or executable template engine.
- Historical AlertStatus/EventStatus/EventType/Severity belong C5, not C4; PlanStatus, QualityFlag, ValidationStatus retained. No new module dependencies through JPA. Cross-module ID fields preserve meaning and later owner eligibility; no physical cross-module FKs claimed.

Physical contract: generated Long id F_00; ordered list occupies F_01 onward; ? nullable; required otherwise; same-owner association names (including sourceTelemetryReading and previousPlanRevision) map to lazy ManyToOne, restrictive named FK to F_00, sequential FK numbers; UK per listed columns, in listed order; no cascade delete. Ordinary scalar ID Long positive; dates readingDate/documentDate/dateValue LocalDate; slot startTime/endTime LocalTime; time suffix At, Timestamp, periodStart/End, effectiveFrom/To, validFrom/To and instantValue UTC Instant; all other fields typed as shown in diagrams. Numeric quantities BigDecimal(24,9), reference temperature K and pressure bar absolute; no implicit basis, unit conversion or historical unit inference. Integer counts nonnegative, sequence/revision/line/run/version positive; recordCount Long nonnegative. Boolean primitives when required, wrappers when nullable. Catalog code canonical uppercase max 64 and at least one localized name (120); descriptions/notes/reasons max 1000, ordinary names/title max 160 (localized title 120), bounded other strings max 160 except purpose/summary/textValue max 1000, content hash lowercase 64 hex, correlation max 160. Codes stable; scoped status code+scopeCode required and validated to correct record kind (scope is technical discriminator, not configurable business value). Source, outcome, severity, status, metric and role catalogs are persisted; technical discriminators valueType NUMERIC/TEXT/BOOLEAN/DATE/INSTANT only as supported by record, pressureBasis ABSOLUTE/GAUGE/DIFFERENTIAL, volumeBasis ACTUAL/STANDARD, targetTypeCode and owner-module vocabulary checked by later owner contracts. No hardcoded customer classifications, seeds, generic CRUD, application service skeletons, REST or foreign entities.

Essential construction and persistence invariants:
- All paired periods strictly ordered (slot may cross midnight but not zero duration); source timestamps may precede receipt; require recordedAt and receivedAt not earlier than sourceTimestamp for normal historical evidence (clock-quality quarantine deferred); observation timestamp within provided half-open observation interval only when representing instantaneous observation, period-total may be recorded at period end. Require both period endpoints or neither; source and calculation evidence distinct, calculatedAt and method paired, sourceTelemetryReading required for derived records; no source self-reference. Point type agrees with exactly one raw or trusted typed value; numeric unit required, nonnumeric unit absent. Pin raw unit and source binding, qualification assessment belongs to same reading, trusted value type compatible; qualified unit explicit, no silent numeric conversion; raw and trusted remain immutable. Binding and batch source match and reading within binding period; counts sum to received at completed batch, no negative counts. Basis and reference conditions paired, positive standard reference conditions required for STANDARD, pressure basis explicit for pressure metrics at operational admission; nonnumeric no basis. Cross-owner domain and unit verification remains a later gate.
- Monitoring threshold low or high required, low <= high, tolerance nonnegative; evaluation holds exact threshold, matching unit and basis, observedAt <= evaluatedAt; do not compute or infer qualified trust. Deviation expected and actual/difference consistent (actual - expected), percent optional when expected nonzero, null for zero; same unit as evaluation, same trusted reading, plan target required for PLAN baseline; nonplan reference semantics recorded, no alarm side effect. State and candidates link evaluation; candidate deviation belongs to evaluation and expiry later than creation.
- Planning period valid IANA time zone, intervals inside period, revisions numbered and predecessor belongs to plan with lower number; submitted actor/time pair, approved actor/time/workflow together after submission; targets and constraints fit period, tolerance nonnegative and bounds ordered; plan approval is immutable evidence, target set freeze/transactional revision publication belongs to later service. Nomination positive quantity, optional positive rate paired with unit, distinct source and destination, period inside plan, paired positive standard reference conditions when recorded. Forecast point interval inside series period, confidence and accuracy fractions 0..1 when known (legacy accuracy basis unresolved), adjustment value/reason/actor together, actual value and trusted reading reference together. No simulated data qualified automatically.
- Custody agreement period ordered and contained in transfer-point validity when known; agreement party and measurement period inside agreement, snapshot metering system belongs to agreement transfer point and measuredAt lies in period (end instant permitted for period totals); raw observed and corrected distinct, corrected value/unit paired, positive reference conditions paired; no invented correction. Calculation references period; ticket calculation belongs to same period; issue and approval evidence paired and ordered; ticket lines positive quantities, positive reference conditions paired; reconciliation difference = ticket - measured, percent null at zero denominator, approval paired; discrepancy resolution actor/time/text together, quality sample date within period. Status scope checks for AGREEMENT/PERIOD/TICKET/RECONCILIATION/DISCREPANCY. No fiscal certification, contractual eligibility, external reference resolution or approval authority claim.
- Document owner scope and localized title, version content hash, version number, file ID and immutable upload evidence; effective intervals valid, approval paired with actor/workflow and not before upload; document link version belongs to document, unlink after link, preserve history. Status scope DOCUMENT/VERSION. Report revision content hash, valid activation/retirement order; request pinned to revision, parameter definition belongs to request revision, exactly one typed parameter value agrees with definition; run times coherent, failure reason paired with failedAt, completion/failure mutually exclusive, recordCount nonnegative; input/output hashes and source/file references immutable, capture/generation chronology, expiry after generation. Status scope REQUEST/RUN. Scope permissions, transactional completeness, cross-row overlaps, unit conversion, publication, source eligibility and workflow actor authentication are later owner-service gates, not falsely claimed by initial persistence. Model constructors reject invalid ordinary paths; no blanket setters.

### Exact physical inventory

#### operation/telemetry

| Table | Entity | Ordered fields after F_00 | Unique keys |
|---|---|---|---|
| T_40_01_01 | ReadingSourceNature | code, nameAr?, nameFr?, nameEn?, descriptionAr?, descriptionFr?, descriptionEn?, active | code |
| T_40_01_02 | DataSource | code, nameAr?, nameFr?, nameEn?, descriptionAr?, descriptionFr?, descriptionEn?, active, ownerOrganizationUnitId, externalSystemId?, readingSourceNature | code |
| T_40_01_03 | ReadingSlot | code, nameAr?, nameFr?, nameEn?, startTime, endTime, displayOrder, active | code |
| T_40_01_04 | QualityFlag | code, nameAr?, nameFr?, nameEn?, descriptionAr?, descriptionFr?, descriptionEn?, active, severityLevel | code |
| T_40_01_05 | ValidationStatus | code, nameAr?, nameFr?, nameEn?, descriptionAr?, descriptionFr?, descriptionEn?, active | code |
| T_40_01_06 | OperationType | code, nameAr?, nameFr?, nameEn?, descriptionAr?, descriptionFr?, descriptionEn?, active | code |
| T_40_01_07 | MeasurementMetric | code, nameAr?, nameFr?, nameEn?, descriptionAr?, descriptionFr?, descriptionEn?, active, measurementDomainId? | code |
| T_40_01_08 | TelemetryPoint | code, nameAr?, nameFr?, nameEn?, valueType, samplingPeriodSeconds?, active, measurementUnitId?, measurementMetric | code |
| T_40_01_09 | TelemetryPointBinding | targetTypeCode, effectiveFrom, effectiveTo?, targetId, topologyRevisionId?, telemetryPoint, dataSource | telemetryPoint+effectiveFrom |
| T_40_01_10 | TelemetryIngestionBatch | correlationId, startedAt, completedAt?, receivedCount, acceptedCount, rejectedCount, duplicateCount, quarantinedCount, triggeredByActorId?, dataSource | dataSource+correlationId |
| T_40_01_11 | TelemetryReading | readingDate, sourceTimestamp, recordedAt, receivedAt, periodStart?, periodEnd?, sourceSequenceNumber?, correlationId, numericValue?, textValue?, booleanValue?, pressureBasis?, volumeBasis?, referenceTemperatureK?, referencePressureBarAbsolute?, notes?, calculationMethod?, calculatedAt?, measurementUnitId?, productId?, recordedByActorId?, recordedByEmployeeId?, telemetryPointBinding, telemetryIngestionBatch?, readingSlot?, qualityFlag?, operationType?, sourceTelemetryReading? | none |
| T_40_01_12 | TelemetryQualityAssessment | submittedAt?, assessedAt, reason?, assessedByActorId, assessedByEmployeeId?, workflowInstanceId?, telemetryReading, validationStatus, qualityFlag | none |
| T_40_01_13 | TrustedTelemetryReading | trustedAt, numericValue?, textValue?, booleanValue?, pressureBasis?, volumeBasis?, referenceTemperatureK?, referencePressureBarAbsolute?, measurementUnitId?, telemetryReading, telemetryQualityAssessment | telemetryQualityAssessment |

#### operation/monitoring

| Table | Entity | Ordered fields after F_00 | Unique keys |
|---|---|---|---|
| T_40_02_01 | MonitoringSeverity | code, nameAr?, nameFr?, nameEn?, descriptionAr?, descriptionFr?, descriptionEn?, active | code |
| T_40_02_02 | MonitoringOutcome | code, nameAr?, nameFr?, nameEn?, descriptionAr?, descriptionFr?, descriptionEn?, active | code |
| T_40_02_03 | MonitoringRule | code, nameAr?, nameFr?, nameEn?, targetTypeCode, metricCode, active, createdByActorId, targetId, telemetryPointId? | code |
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
| T_40_03_05 | PlanTarget | targetTypeCode, metricCode, targetValue, toleranceLow?, toleranceHigh?, validFrom, validTo, pressureBasis?, volumeBasis?, referenceTemperatureK?, referencePressureBarAbsolute?, targetId, telemetryPointId?, measurementUnitId, planRevision | none |
| T_40_03_06 | PlanConstraint | constraintCode, targetTypeCode, description, lowValue?, highValue?, blocking, validFrom, validTo, targetId, measurementUnitId?, planRevision | none |
| T_40_03_07 | Nomination | code, periodStart, periodEnd, quantity, rate?, priority?, sourceTypeCode, destinationTypeCode, referenceTemperatureK?, referencePressureBarAbsolute?, productId, quantityUnitId, rateUnitId?, sourceId, destinationId, shipperPartyId, counterpartyId?, planRevision | planRevision+code |
| T_40_03_08 | ForecastSeries | code, targetTypeCode, generatedAt, methodCode, targetId, productId?, operationTypeId?, supervisorEmployeeId?, analyticsResultId?, planningPeriod | code |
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
| T_40_04_08 | CustodyMeasurementSnapshot | metricCode, measuredAt, observedValue, correctedValue?, referenceTemperatureK?, referencePressureBarAbsolute?, acceptedForCustody, qualityCodeSnapshot, observedUnitId, correctedUnitId?, trustedTelemetryReadingId, custodyMeasurementPeriod, custodyMeteringSystem | none |
| T_40_04_09 | CustodyQuantityCalculation | calculationNumber, methodCode, calculatedAt, observedQuantity, correctedQuantity?, correctionFactor?, referenceTemperatureK?, referencePressureBarAbsolute?, evidenceFileId?, observedUnitId, correctedUnitId?, calculatedByActorId, custodyMeasurementPeriod | calculationNumber |
| T_40_04_10 | CustodyTransferTicket | ticketNumber, issuedAt, approvedAt?, issuedByActorId, approvedByActorId?, workflowInstanceId?, custodyMeasurementPeriod, custodyQuantityCalculation, custodyStatus | ticketNumber |
| T_40_04_11 | CustodyTicketLine | lineNumber, quantity, referenceTemperatureK?, referencePressureBarAbsolute?, description?, productId, measurementUnitId, custodyTransferTicket | custodyTransferTicket+lineNumber |
| T_40_04_12 | CustodyReconciliation | reconciliationNumber, totalTicketQuantity, totalMeasuredQuantity, differenceQuantity, differencePercent?, reconciledAt, approvedAt?, measurementUnitId, reconciledByActorId, approvedByActorId?, workflowInstanceId?, custodyMeasurementPeriod, custodyStatus | reconciliationNumber |
| T_40_04_13 | CustodyDiscrepancy | discrepancyNumber, differenceQuantity, description, rootCause?, resolution?, openedAt, resolvedAt?, measurementUnitId, assignedActorId?, resolvedByActorId?, custodyReconciliation, custodyStatus | discrepancyNumber |
| T_40_04_14 | CustodyQualitySample | sampleCode, sampledAt, metricCode, measuredValue, measurementUnitId, certificateDocumentVersionId?, sampledByActorId, custodyMeasurementPeriod | custodyMeasurementPeriod+sampleCode+metricCode |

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
| T_40_06_09 | ReportOutputArtifact | formatCode, fileName, contentHash, generatedAt, expiresAt?, fileId, documentVersionId?, reportRun | none |


### Complete logical class diagrams

All six module diagrams below contain the registered entity set and same-module cardinalities; scalar IDs represent cross-owner links without JPA foreign associations. Optional scalar fields indicated in inventory. The diagrams omit technical repository classes.

#### telemetry class diagram

```mermaid
classDiagram
direction LR
class ReadingSourceNature {
    Long id
    String code
    String nameAr
    String nameFr
    String nameEn
    String descriptionAr
    String descriptionFr
    String descriptionEn
    Boolean active
}
class DataSource {
    Long id
    String code
    String nameAr
    String nameFr
    String nameEn
    String descriptionAr
    String descriptionFr
    String descriptionEn
    Boolean active
    Long ownerOrganizationUnitId
    Long externalSystemId
}
class ReadingSlot {
    Long id
    String code
    String nameAr
    String nameFr
    String nameEn
    LocalTime startTime
    LocalTime endTime
    Integer displayOrder
    Boolean active
}
class QualityFlag {
    Long id
    String code
    String nameAr
    String nameFr
    String nameEn
    String descriptionAr
    String descriptionFr
    String descriptionEn
    Boolean active
    String severityLevel
}
class ValidationStatus {
    Long id
    String code
    String nameAr
    String nameFr
    String nameEn
    String descriptionAr
    String descriptionFr
    String descriptionEn
    Boolean active
}
class OperationType {
    Long id
    String code
    String nameAr
    String nameFr
    String nameEn
    String descriptionAr
    String descriptionFr
    String descriptionEn
    Boolean active
}
class MeasurementMetric {
    Long id
    String code
    String nameAr
    String nameFr
    String nameEn
    String descriptionAr
    String descriptionFr
    String descriptionEn
    Boolean active
    Long measurementDomainId
}
class TelemetryPoint {
    Long id
    String code
    String nameAr
    String nameFr
    String nameEn
    String valueType
    Integer samplingPeriodSeconds
    Boolean active
    Long measurementUnitId
}
class TelemetryPointBinding {
    Long id
    String targetTypeCode
    Instant effectiveFrom
    Instant effectiveTo
    Long targetId
    Long topologyRevisionId
}
class TelemetryIngestionBatch {
    Long id
    Long correlationId
    Instant startedAt
    Instant completedAt
    Integer receivedCount
    Integer acceptedCount
    Integer rejectedCount
    Integer duplicateCount
    Integer quarantinedCount
    Long triggeredByActorId
}
class TelemetryReading {
    Long id
    LocalDate readingDate
    Instant sourceTimestamp
    Instant recordedAt
    Instant receivedAt
    Instant periodStart
    Instant periodEnd
    String sourceSequenceNumber
    Long correlationId
    BigDecimal numericValue
    String textValue
    Boolean booleanValue
    String pressureBasis
    String volumeBasis
    BigDecimal referenceTemperatureK
    BigDecimal referencePressureBarAbsolute
    String notes
    String calculationMethod
    Instant calculatedAt
    Long measurementUnitId
    Long productId
    Long recordedByActorId
    Long recordedByEmployeeId
}
class TelemetryQualityAssessment {
    Long id
    Instant submittedAt
    Instant assessedAt
    String reason
    Long assessedByActorId
    Long assessedByEmployeeId
    Long workflowInstanceId
}
class TrustedTelemetryReading {
    Long id
    Instant trustedAt
    BigDecimal numericValue
    String textValue
    Boolean booleanValue
    String pressureBasis
    String volumeBasis
    BigDecimal referenceTemperatureK
    BigDecimal referencePressureBarAbsolute
    Long measurementUnitId
}
ReadingSourceNature "1" -- "0..*" DataSource : readingSourceNature
MeasurementMetric "1" -- "0..*" TelemetryPoint : measurementMetric
TelemetryPoint "1" -- "0..*" TelemetryPointBinding : telemetryPoint
DataSource "1" -- "0..*" TelemetryPointBinding : dataSource
DataSource "1" -- "0..*" TelemetryIngestionBatch : dataSource
TelemetryPointBinding "1" -- "0..*" TelemetryReading : telemetryPointBinding
TelemetryIngestionBatch "0..1" -- "0..*" TelemetryReading : telemetryIngestionBatch
ReadingSlot "0..1" -- "0..*" TelemetryReading : readingSlot
QualityFlag "0..1" -- "0..*" TelemetryReading : qualityFlag
OperationType "0..1" -- "0..*" TelemetryReading : operationType
TelemetryReading "0..1" -- "0..*" TelemetryReading : sourceTelemetryReading
TelemetryReading "1" -- "0..*" TelemetryQualityAssessment : telemetryReading
ValidationStatus "1" -- "0..*" TelemetryQualityAssessment : validationStatus
QualityFlag "1" -- "0..*" TelemetryQualityAssessment : qualityFlag
TelemetryReading "1" -- "0..*" TrustedTelemetryReading : telemetryReading
TelemetryQualityAssessment "1" -- "0..*" TrustedTelemetryReading : telemetryQualityAssessment
```

#### monitoring class diagram

```mermaid
classDiagram
direction LR
class MonitoringSeverity {
    Long id
    String code
    String nameAr
    String nameFr
    String nameEn
    String descriptionAr
    String descriptionFr
    String descriptionEn
    Boolean active
}
class MonitoringOutcome {
    Long id
    String code
    String nameAr
    String nameFr
    String nameEn
    String descriptionAr
    String descriptionFr
    String descriptionEn
    Boolean active
}
class MonitoringRule {
    Long id
    String code
    String nameAr
    String nameFr
    String nameEn
    String targetTypeCode
    String metricCode
    Boolean active
    Long createdByActorId
    Long targetId
    Long telemetryPointId
}
class MonitoringThreshold {
    Long id
    Integer revisionNumber
    BigDecimal lowValue
    BigDecimal highValue
    BigDecimal tolerance
    String pressureBasis
    String volumeBasis
    BigDecimal referenceTemperatureK
    BigDecimal referencePressureBarAbsolute
    Instant validFrom
    Instant validTo
    Long measurementUnitId
}
class MonitoringEvaluation {
    Long id
    Instant evaluatedAt
    Instant observedAt
    BigDecimal actualValue
    String pressureBasis
    String volumeBasis
    BigDecimal referenceTemperatureK
    BigDecimal referencePressureBarAbsolute
    Long correlationId
    Long measurementUnitId
    Long trustedTelemetryReadingId
    Long planRevisionId
}
class PlanActualDeviation {
    Long id
    Instant detectedAt
    BigDecimal actualValue
    BigDecimal expectedValue
    BigDecimal differenceValue
    BigDecimal differencePercent
    String reason
    String baselineCode
    Long measurementUnitId
    Long planTargetId
    Long trustedTelemetryReadingId
}
class OperationalState {
    Long id
    Instant stateAt
    String targetTypeCode
    Long targetId
    Long telemetryPointId
}
class MonitoringAlertCandidate {
    Long id
    String candidateCode
    Instant createdAt
    Instant expiresAt
    String summary
}
MonitoringRule "1" -- "0..*" MonitoringThreshold : monitoringRule
MonitoringSeverity "1" -- "0..*" MonitoringThreshold : monitoringSeverity
MonitoringThreshold "1" -- "0..*" MonitoringEvaluation : monitoringThreshold
MonitoringOutcome "1" -- "0..*" MonitoringEvaluation : monitoringOutcome
MonitoringEvaluation "1" -- "0..*" PlanActualDeviation : monitoringEvaluation
MonitoringSeverity "1" -- "0..*" PlanActualDeviation : monitoringSeverity
MonitoringEvaluation "1" -- "0..*" OperationalState : monitoringEvaluation
MonitoringOutcome "1" -- "0..*" OperationalState : monitoringOutcome
MonitoringEvaluation "1" -- "0..*" MonitoringAlertCandidate : monitoringEvaluation
PlanActualDeviation "0..1" -- "0..*" MonitoringAlertCandidate : planActualDeviation
MonitoringSeverity "1" -- "0..*" MonitoringAlertCandidate : monitoringSeverity
```

#### planning class diagram

```mermaid
classDiagram
direction LR
class PlanStatus {
    Long id
    String code
    String nameAr
    String nameFr
    String nameEn
    String descriptionAr
    String descriptionFr
    String descriptionEn
    Boolean active
}
class PlanningPeriod {
    Long id
    String code
    String nameAr
    String nameFr
    String nameEn
    Instant periodStart
    Instant periodEnd
    String timeZone
    Long ownerOrganizationUnitId
}
class OperationalPlan {
    Long id
    String code
    String nameAr
    String nameFr
    String nameEn
    String targetTypeCode
    Instant createdAt
    Long productId
    Long targetId
    Long ownerOrganizationUnitId
    Long createdByActorId
}
class PlanRevision {
    Long id
    Integer revisionNumber
    String scenarioCode
    String notes
    String changeReason
    Instant createdAt
    Instant submittedAt
    Instant approvedAt
    Long createdByActorId
    Long submittedByActorId
    Long approvedByActorId
    Long workflowInstanceId
}
class PlanTarget {
    Long id
    String targetTypeCode
    String metricCode
    BigDecimal targetValue
    BigDecimal toleranceLow
    BigDecimal toleranceHigh
    Instant validFrom
    Instant validTo
    String pressureBasis
    String volumeBasis
    BigDecimal referenceTemperatureK
    BigDecimal referencePressureBarAbsolute
    Long targetId
    Long telemetryPointId
    Long measurementUnitId
}
class PlanConstraint {
    Long id
    String constraintCode
    String targetTypeCode
    String description
    BigDecimal lowValue
    BigDecimal highValue
    Boolean blocking
    Instant validFrom
    Instant validTo
    Long targetId
    Long measurementUnitId
}
class Nomination {
    Long id
    String code
    Instant periodStart
    Instant periodEnd
    BigDecimal quantity
    BigDecimal rate
    Integer priority
    String sourceTypeCode
    String destinationTypeCode
    BigDecimal referenceTemperatureK
    BigDecimal referencePressureBarAbsolute
    Long productId
    Long quantityUnitId
    Long rateUnitId
    Long sourceId
    Long destinationId
    Long shipperPartyId
    Long counterpartyId
}
class ForecastSeries {
    Long id
    String code
    String targetTypeCode
    Instant generatedAt
    String methodCode
    Long targetId
    Long productId
    Long operationTypeId
    Long supervisorEmployeeId
    Long analyticsResultId
}
class ForecastPoint {
    Long id
    Instant forecastAt
    Instant validFrom
    Instant validTo
    BigDecimal predictedValue
    BigDecimal adjustedValue
    String adjustmentNotes
    BigDecimal confidence
    BigDecimal actualValue
    BigDecimal accuracy
    Long measurementUnitId
    Long trustedTelemetryReadingId
    Long adjustedByActorId
}
PlanningPeriod "1" -- "0..*" OperationalPlan : planningPeriod
OperationalPlan "1" -- "0..*" PlanRevision : operationalPlan
PlanStatus "1" -- "0..*" PlanRevision : planStatus
PlanRevision "0..1" -- "0..*" PlanRevision : previousPlanRevision
PlanRevision "1" -- "0..*" PlanTarget : planRevision
PlanRevision "1" -- "0..*" PlanConstraint : planRevision
PlanRevision "1" -- "0..*" Nomination : planRevision
PlanningPeriod "1" -- "0..*" ForecastSeries : planningPeriod
ForecastSeries "1" -- "0..*" ForecastPoint : forecastSeries
```

#### custody class diagram

```mermaid
classDiagram
direction LR
class CustodyStatus {
    Long id
    String scopeCode
    String code
    String nameAr
    String nameFr
    String nameEn
    String descriptionAr
    String descriptionFr
    String descriptionEn
    Boolean active
}
class CustodyDirection {
    Long id
    String code
    String nameAr
    String nameFr
    String nameEn
    String descriptionAr
    String descriptionFr
    String descriptionEn
    Boolean active
}
class CustodyTransferPoint {
    Long id
    String code
    String nameAr
    String nameFr
    String nameEn
    String targetTypeCode
    Instant validFrom
    Instant validTo
    Long targetId
    Long productId
    Long ownerOrganizationUnitId
}
class CustodyAgreement {
    Long id
    String agreementNumber
    String title
    String description
    Instant validFrom
    Instant validTo
    Long documentVersionId
    Long createdByActorId
}
class CustodyAgreementParty {
    Long id
    Instant validFrom
    Instant validTo
    Long partyId
    Long partyRoleId
}
class CustodyMeteringSystem {
    Long id
    String code
    String name
    Instant validFrom
    Instant validTo
    Long equipmentId
    Long calibrationDocumentVersionId
}
class CustodyMeasurementPeriod {
    Long id
    String periodCode
    Instant periodStart
    Instant periodEnd
    Instant lockedAt
    Instant approvedAt
    Long lockedByActorId
    Long approvedByActorId
    Long workflowInstanceId
}
class CustodyMeasurementSnapshot {
    Long id
    String metricCode
    Instant measuredAt
    BigDecimal observedValue
    BigDecimal correctedValue
    BigDecimal referenceTemperatureK
    BigDecimal referencePressureBarAbsolute
    Boolean acceptedForCustody
    String qualityCodeSnapshot
    Long observedUnitId
    Long correctedUnitId
    Long trustedTelemetryReadingId
}
class CustodyQuantityCalculation {
    Long id
    String calculationNumber
    String methodCode
    Instant calculatedAt
    BigDecimal observedQuantity
    BigDecimal correctedQuantity
    BigDecimal correctionFactor
    BigDecimal referenceTemperatureK
    BigDecimal referencePressureBarAbsolute
    Long evidenceFileId
    Long observedUnitId
    Long correctedUnitId
    Long calculatedByActorId
}
class CustodyTransferTicket {
    Long id
    String ticketNumber
    Instant issuedAt
    Instant approvedAt
    Long issuedByActorId
    Long approvedByActorId
    Long workflowInstanceId
}
class CustodyTicketLine {
    Long id
    Integer lineNumber
    BigDecimal quantity
    BigDecimal referenceTemperatureK
    BigDecimal referencePressureBarAbsolute
    String description
    Long productId
    Long measurementUnitId
}
class CustodyReconciliation {
    Long id
    String reconciliationNumber
    BigDecimal totalTicketQuantity
    BigDecimal totalMeasuredQuantity
    BigDecimal differenceQuantity
    BigDecimal differencePercent
    Instant reconciledAt
    Instant approvedAt
    Long measurementUnitId
    Long reconciledByActorId
    Long approvedByActorId
    Long workflowInstanceId
}
class CustodyDiscrepancy {
    Long id
    String discrepancyNumber
    BigDecimal differenceQuantity
    String description
    String rootCause
    String resolution
    Instant openedAt
    Instant resolvedAt
    Long measurementUnitId
    Long assignedActorId
    Long resolvedByActorId
}
class CustodyQualitySample {
    Long id
    String sampleCode
    Instant sampledAt
    String metricCode
    BigDecimal measuredValue
    Long measurementUnitId
    Long certificateDocumentVersionId
    Long sampledByActorId
}
CustodyDirection "1" -- "0..*" CustodyTransferPoint : custodyDirection
CustodyTransferPoint "1" -- "0..*" CustodyAgreement : custodyTransferPoint
CustodyStatus "1" -- "0..*" CustodyAgreement : custodyStatus
CustodyAgreement "1" -- "0..*" CustodyAgreementParty : custodyAgreement
CustodyTransferPoint "1" -- "0..*" CustodyMeteringSystem : custodyTransferPoint
CustodyAgreement "1" -- "0..*" CustodyMeasurementPeriod : custodyAgreement
CustodyStatus "1" -- "0..*" CustodyMeasurementPeriod : custodyStatus
CustodyMeasurementPeriod "1" -- "0..*" CustodyMeasurementSnapshot : custodyMeasurementPeriod
CustodyMeteringSystem "1" -- "0..*" CustodyMeasurementSnapshot : custodyMeteringSystem
CustodyMeasurementPeriod "1" -- "0..*" CustodyQuantityCalculation : custodyMeasurementPeriod
CustodyMeasurementPeriod "1" -- "0..*" CustodyTransferTicket : custodyMeasurementPeriod
CustodyQuantityCalculation "1" -- "0..*" CustodyTransferTicket : custodyQuantityCalculation
CustodyStatus "1" -- "0..*" CustodyTransferTicket : custodyStatus
CustodyTransferTicket "1" -- "0..*" CustodyTicketLine : custodyTransferTicket
CustodyMeasurementPeriod "1" -- "0..*" CustodyReconciliation : custodyMeasurementPeriod
CustodyStatus "1" -- "0..*" CustodyReconciliation : custodyStatus
CustodyReconciliation "1" -- "0..*" CustodyDiscrepancy : custodyReconciliation
CustodyStatus "1" -- "0..*" CustodyDiscrepancy : custodyStatus
CustodyMeasurementPeriod "1" -- "0..*" CustodyQualitySample : custodyMeasurementPeriod
```

#### documents class diagram

```mermaid
classDiagram
direction LR
class DocumentType {
    Long id
    String code
    String nameAr
    String nameFr
    String nameEn
    String descriptionAr
    String descriptionFr
    String descriptionEn
    Boolean active
}
class DocumentClassification {
    Long id
    String code
    String nameAr
    String nameFr
    String nameEn
    String descriptionAr
    String descriptionFr
    String descriptionEn
    Boolean active
}
class DocumentStatus {
    Long id
    String scopeCode
    String code
    String nameAr
    String nameFr
    String nameEn
    String descriptionAr
    String descriptionFr
    String descriptionEn
    Boolean active
}
class Document {
    Long id
    String code
    String titleAr
    String titleFr
    String titleEn
    String ownerModule
    String ownerTargetTypeCode
    Instant createdAt
    Instant archivedAt
    Long ownerTargetId
    Long ownerOrganizationUnitId
    Long createdByActorId
}
class DocumentVersion {
    Long id
    Integer versionNumber
    String titleAr
    String titleFr
    String titleEn
    String description
    LocalDate documentDate
    Instant effectiveFrom
    Instant effectiveTo
    Instant uploadedAt
    Instant approvedAt
    String contentHash
    Long fileId
    Long languageId
    Long uploadedByActorId
    Long approvedByActorId
    Long workflowInstanceId
}
class DocumentTargetLink {
    Long id
    String targetModule
    String targetTypeCode
    String linkRoleCode
    Boolean primaryLink
    Instant linkedAt
    Instant unlinkedAt
    Long targetId
    Long linkedByActorId
}
DocumentType "1" -- "0..*" Document : documentType
DocumentClassification "1" -- "0..*" Document : documentClassification
DocumentStatus "1" -- "0..*" Document : documentStatus
Document "1" -- "0..*" DocumentVersion : document
DocumentStatus "1" -- "0..*" DocumentVersion : documentStatus
Document "1" -- "0..*" DocumentTargetLink : document
DocumentVersion "0..1" -- "0..*" DocumentTargetLink : documentVersion
```

#### reporting class diagram

```mermaid
classDiagram
direction LR
class ReportStatus {
    Long id
    String scopeCode
    String code
    String nameAr
    String nameFr
    String nameEn
    String descriptionAr
    String descriptionFr
    String descriptionEn
    Boolean active
}
class ReportDefinition {
    Long id
    String code
    String nameAr
    String nameFr
    String nameEn
    String description
    String ownerModule
    Boolean active
    Long ownerOrganizationUnitId
}
class ReportDefinitionRevision {
    Long id
    Integer revisionNumber
    String contentHash
    Instant createdAt
    Instant activatedAt
    Instant retiredAt
    Boolean requiresApproval
    Boolean restricted
    Long templateFileId
    Long createdByActorId
}
class ReportParameterDefinition {
    Long id
    String code
    String nameAr
    String nameFr
    String nameEn
    String valueType
    Boolean required
    Integer displayOrder
}
class ReportRequest {
    Long id
    String purpose
    Long correlationId
    Instant requestedAt
    Long requestedByActorId
    Long organizationUnitId
    Long workflowInstanceId
}
class ReportParameterValue {
    Long id
    String textValue
    BigDecimal numericValue
    Boolean booleanValue
    LocalDate dateValue
    Instant instantValue
}
class ReportRun {
    Long id
    Integer runNumber
    Instant queuedAt
    Instant startedAt
    Instant completedAt
    Instant failedAt
    String failureReason
    Long recordCount
}
class ReportInputSnapshot {
    Long id
    String sourceModule
    String sourceTypeCode
    String sourceRevision
    String contentHash
    Instant capturedAt
    Long sourceId
    Long evidenceFileId
}
class ReportOutputArtifact {
    Long id
    String formatCode
    String fileName
    String contentHash
    Instant generatedAt
    Instant expiresAt
    Long fileId
    Long documentVersionId
}
ReportDefinition "1" -- "0..*" ReportDefinitionRevision : reportDefinition
ReportDefinitionRevision "1" -- "0..*" ReportParameterDefinition : reportDefinitionRevision
ReportDefinitionRevision "1" -- "0..*" ReportRequest : reportDefinitionRevision
ReportStatus "1" -- "0..*" ReportRequest : reportStatus
ReportRequest "1" -- "0..*" ReportParameterValue : reportRequest
ReportParameterDefinition "1" -- "0..*" ReportParameterValue : reportParameterDefinition
ReportRequest "1" -- "0..*" ReportRun : reportRequest
ReportStatus "1" -- "0..*" ReportRun : reportStatus
ReportRun "1" -- "0..*" ReportInputSnapshot : reportRun
ReportRun "1" -- "0..*" ReportOutputArtifact : reportRun
```


### Cross-module reference map

TelemetryPoint.metric/measurementUnit → Reference MeasurementDomain/MeasurementUnit through owner IDs; TelemetryPointBinding → C3 target + TopologyRevision, DataSource → Organization and Integration, TelemetryReading → Product/Identity/Employee, assessment → Workflow. MonitoringEvaluation/Deviation → Telemetry trusted reading, Planning revision/target and Reference unit; MonitoringAlertCandidate → later Alarm consumption. Planning → C3 target/Party, Reference Product/Unit, Telemetry point/trusted reading, Workflow/Identity; ForecastSeries → C6 Analytics evidence. Custody → C3 target/equipment/Party, C1 Product/Unit, Telemetry trusted reading, Documents version, Workflow/Identity. Documents → Infra File, Reference Language, Identity/Organization, Workflow, governed targets. Reporting → Infra File, Documents version, scoped owner evidence and Workflow. IDs not proof of physical FK or eligibility.

### Exact implementation allowlist

Create (120):
- `src/main/java/dz/sh/hyflo/modules/operation/telemetry/domain/model/ReadingSourceNature.java`
- `src/main/java/dz/sh/hyflo/modules/operation/telemetry/infrastructure/persistence/repository/ReadingSourceNatureRepository.java`
- `src/main/java/dz/sh/hyflo/modules/operation/telemetry/domain/model/DataSource.java`
- `src/main/java/dz/sh/hyflo/modules/operation/telemetry/infrastructure/persistence/repository/DataSourceRepository.java`
- `src/main/java/dz/sh/hyflo/modules/operation/telemetry/domain/model/ReadingSlot.java`
- `src/main/java/dz/sh/hyflo/modules/operation/telemetry/infrastructure/persistence/repository/ReadingSlotRepository.java`
- `src/main/java/dz/sh/hyflo/modules/operation/telemetry/domain/model/QualityFlag.java`
- `src/main/java/dz/sh/hyflo/modules/operation/telemetry/infrastructure/persistence/repository/QualityFlagRepository.java`
- `src/main/java/dz/sh/hyflo/modules/operation/telemetry/domain/model/ValidationStatus.java`
- `src/main/java/dz/sh/hyflo/modules/operation/telemetry/infrastructure/persistence/repository/ValidationStatusRepository.java`
- `src/main/java/dz/sh/hyflo/modules/operation/telemetry/domain/model/OperationType.java`
- `src/main/java/dz/sh/hyflo/modules/operation/telemetry/infrastructure/persistence/repository/OperationTypeRepository.java`
- `src/main/java/dz/sh/hyflo/modules/operation/telemetry/domain/model/MeasurementMetric.java`
- `src/main/java/dz/sh/hyflo/modules/operation/telemetry/infrastructure/persistence/repository/MeasurementMetricRepository.java`
- `src/main/java/dz/sh/hyflo/modules/operation/telemetry/domain/model/TelemetryPoint.java`
- `src/main/java/dz/sh/hyflo/modules/operation/telemetry/infrastructure/persistence/repository/TelemetryPointRepository.java`
- `src/main/java/dz/sh/hyflo/modules/operation/telemetry/domain/model/TelemetryPointBinding.java`
- `src/main/java/dz/sh/hyflo/modules/operation/telemetry/infrastructure/persistence/repository/TelemetryPointBindingRepository.java`
- `src/main/java/dz/sh/hyflo/modules/operation/telemetry/domain/model/TelemetryIngestionBatch.java`
- `src/main/java/dz/sh/hyflo/modules/operation/telemetry/infrastructure/persistence/repository/TelemetryIngestionBatchRepository.java`
- `src/main/java/dz/sh/hyflo/modules/operation/telemetry/domain/model/TelemetryReading.java`
- `src/main/java/dz/sh/hyflo/modules/operation/telemetry/infrastructure/persistence/repository/TelemetryReadingRepository.java`
- `src/main/java/dz/sh/hyflo/modules/operation/telemetry/domain/model/TelemetryQualityAssessment.java`
- `src/main/java/dz/sh/hyflo/modules/operation/telemetry/infrastructure/persistence/repository/TelemetryQualityAssessmentRepository.java`
- `src/main/java/dz/sh/hyflo/modules/operation/telemetry/domain/model/TrustedTelemetryReading.java`
- `src/main/java/dz/sh/hyflo/modules/operation/telemetry/infrastructure/persistence/repository/TrustedTelemetryReadingRepository.java`
- `src/main/java/dz/sh/hyflo/modules/operation/monitoring/domain/model/MonitoringSeverity.java`
- `src/main/java/dz/sh/hyflo/modules/operation/monitoring/infrastructure/persistence/repository/MonitoringSeverityRepository.java`
- `src/main/java/dz/sh/hyflo/modules/operation/monitoring/domain/model/MonitoringOutcome.java`
- `src/main/java/dz/sh/hyflo/modules/operation/monitoring/infrastructure/persistence/repository/MonitoringOutcomeRepository.java`
- `src/main/java/dz/sh/hyflo/modules/operation/monitoring/domain/model/MonitoringRule.java`
- `src/main/java/dz/sh/hyflo/modules/operation/monitoring/infrastructure/persistence/repository/MonitoringRuleRepository.java`
- `src/main/java/dz/sh/hyflo/modules/operation/monitoring/domain/model/MonitoringThreshold.java`
- `src/main/java/dz/sh/hyflo/modules/operation/monitoring/infrastructure/persistence/repository/MonitoringThresholdRepository.java`
- `src/main/java/dz/sh/hyflo/modules/operation/monitoring/domain/model/MonitoringEvaluation.java`
- `src/main/java/dz/sh/hyflo/modules/operation/monitoring/infrastructure/persistence/repository/MonitoringEvaluationRepository.java`
- `src/main/java/dz/sh/hyflo/modules/operation/monitoring/domain/model/PlanActualDeviation.java`
- `src/main/java/dz/sh/hyflo/modules/operation/monitoring/infrastructure/persistence/repository/PlanActualDeviationRepository.java`
- `src/main/java/dz/sh/hyflo/modules/operation/monitoring/domain/model/OperationalState.java`
- `src/main/java/dz/sh/hyflo/modules/operation/monitoring/infrastructure/persistence/repository/OperationalStateRepository.java`
- `src/main/java/dz/sh/hyflo/modules/operation/monitoring/domain/model/MonitoringAlertCandidate.java`
- `src/main/java/dz/sh/hyflo/modules/operation/monitoring/infrastructure/persistence/repository/MonitoringAlertCandidateRepository.java`
- `src/main/java/dz/sh/hyflo/modules/operation/planning/domain/model/PlanStatus.java`
- `src/main/java/dz/sh/hyflo/modules/operation/planning/infrastructure/persistence/repository/PlanStatusRepository.java`
- `src/main/java/dz/sh/hyflo/modules/operation/planning/domain/model/PlanningPeriod.java`
- `src/main/java/dz/sh/hyflo/modules/operation/planning/infrastructure/persistence/repository/PlanningPeriodRepository.java`
- `src/main/java/dz/sh/hyflo/modules/operation/planning/domain/model/OperationalPlan.java`
- `src/main/java/dz/sh/hyflo/modules/operation/planning/infrastructure/persistence/repository/OperationalPlanRepository.java`
- `src/main/java/dz/sh/hyflo/modules/operation/planning/domain/model/PlanRevision.java`
- `src/main/java/dz/sh/hyflo/modules/operation/planning/infrastructure/persistence/repository/PlanRevisionRepository.java`
- `src/main/java/dz/sh/hyflo/modules/operation/planning/domain/model/PlanTarget.java`
- `src/main/java/dz/sh/hyflo/modules/operation/planning/infrastructure/persistence/repository/PlanTargetRepository.java`
- `src/main/java/dz/sh/hyflo/modules/operation/planning/domain/model/PlanConstraint.java`
- `src/main/java/dz/sh/hyflo/modules/operation/planning/infrastructure/persistence/repository/PlanConstraintRepository.java`
- `src/main/java/dz/sh/hyflo/modules/operation/planning/domain/model/Nomination.java`
- `src/main/java/dz/sh/hyflo/modules/operation/planning/infrastructure/persistence/repository/NominationRepository.java`
- `src/main/java/dz/sh/hyflo/modules/operation/planning/domain/model/ForecastSeries.java`
- `src/main/java/dz/sh/hyflo/modules/operation/planning/infrastructure/persistence/repository/ForecastSeriesRepository.java`
- `src/main/java/dz/sh/hyflo/modules/operation/planning/domain/model/ForecastPoint.java`
- `src/main/java/dz/sh/hyflo/modules/operation/planning/infrastructure/persistence/repository/ForecastPointRepository.java`
- `src/main/java/dz/sh/hyflo/modules/operation/custody/domain/model/CustodyStatus.java`
- `src/main/java/dz/sh/hyflo/modules/operation/custody/infrastructure/persistence/repository/CustodyStatusRepository.java`
- `src/main/java/dz/sh/hyflo/modules/operation/custody/domain/model/CustodyDirection.java`
- `src/main/java/dz/sh/hyflo/modules/operation/custody/infrastructure/persistence/repository/CustodyDirectionRepository.java`
- `src/main/java/dz/sh/hyflo/modules/operation/custody/domain/model/CustodyTransferPoint.java`
- `src/main/java/dz/sh/hyflo/modules/operation/custody/infrastructure/persistence/repository/CustodyTransferPointRepository.java`
- `src/main/java/dz/sh/hyflo/modules/operation/custody/domain/model/CustodyAgreement.java`
- `src/main/java/dz/sh/hyflo/modules/operation/custody/infrastructure/persistence/repository/CustodyAgreementRepository.java`
- `src/main/java/dz/sh/hyflo/modules/operation/custody/domain/model/CustodyAgreementParty.java`
- `src/main/java/dz/sh/hyflo/modules/operation/custody/infrastructure/persistence/repository/CustodyAgreementPartyRepository.java`
- `src/main/java/dz/sh/hyflo/modules/operation/custody/domain/model/CustodyMeteringSystem.java`
- `src/main/java/dz/sh/hyflo/modules/operation/custody/infrastructure/persistence/repository/CustodyMeteringSystemRepository.java`
- `src/main/java/dz/sh/hyflo/modules/operation/custody/domain/model/CustodyMeasurementPeriod.java`
- `src/main/java/dz/sh/hyflo/modules/operation/custody/infrastructure/persistence/repository/CustodyMeasurementPeriodRepository.java`
- `src/main/java/dz/sh/hyflo/modules/operation/custody/domain/model/CustodyMeasurementSnapshot.java`
- `src/main/java/dz/sh/hyflo/modules/operation/custody/infrastructure/persistence/repository/CustodyMeasurementSnapshotRepository.java`
- `src/main/java/dz/sh/hyflo/modules/operation/custody/domain/model/CustodyQuantityCalculation.java`
- `src/main/java/dz/sh/hyflo/modules/operation/custody/infrastructure/persistence/repository/CustodyQuantityCalculationRepository.java`
- `src/main/java/dz/sh/hyflo/modules/operation/custody/domain/model/CustodyTransferTicket.java`
- `src/main/java/dz/sh/hyflo/modules/operation/custody/infrastructure/persistence/repository/CustodyTransferTicketRepository.java`
- `src/main/java/dz/sh/hyflo/modules/operation/custody/domain/model/CustodyTicketLine.java`
- `src/main/java/dz/sh/hyflo/modules/operation/custody/infrastructure/persistence/repository/CustodyTicketLineRepository.java`
- `src/main/java/dz/sh/hyflo/modules/operation/custody/domain/model/CustodyReconciliation.java`
- `src/main/java/dz/sh/hyflo/modules/operation/custody/infrastructure/persistence/repository/CustodyReconciliationRepository.java`
- `src/main/java/dz/sh/hyflo/modules/operation/custody/domain/model/CustodyDiscrepancy.java`
- `src/main/java/dz/sh/hyflo/modules/operation/custody/infrastructure/persistence/repository/CustodyDiscrepancyRepository.java`
- `src/main/java/dz/sh/hyflo/modules/operation/custody/domain/model/CustodyQualitySample.java`
- `src/main/java/dz/sh/hyflo/modules/operation/custody/infrastructure/persistence/repository/CustodyQualitySampleRepository.java`
- `src/main/java/dz/sh/hyflo/modules/operation/documents/domain/model/DocumentType.java`
- `src/main/java/dz/sh/hyflo/modules/operation/documents/infrastructure/persistence/repository/DocumentTypeRepository.java`
- `src/main/java/dz/sh/hyflo/modules/operation/documents/domain/model/DocumentClassification.java`
- `src/main/java/dz/sh/hyflo/modules/operation/documents/infrastructure/persistence/repository/DocumentClassificationRepository.java`
- `src/main/java/dz/sh/hyflo/modules/operation/documents/domain/model/DocumentStatus.java`
- `src/main/java/dz/sh/hyflo/modules/operation/documents/infrastructure/persistence/repository/DocumentStatusRepository.java`
- `src/main/java/dz/sh/hyflo/modules/operation/documents/domain/model/Document.java`
- `src/main/java/dz/sh/hyflo/modules/operation/documents/infrastructure/persistence/repository/DocumentRepository.java`
- `src/main/java/dz/sh/hyflo/modules/operation/documents/domain/model/DocumentVersion.java`
- `src/main/java/dz/sh/hyflo/modules/operation/documents/infrastructure/persistence/repository/DocumentVersionRepository.java`
- `src/main/java/dz/sh/hyflo/modules/operation/documents/domain/model/DocumentTargetLink.java`
- `src/main/java/dz/sh/hyflo/modules/operation/documents/infrastructure/persistence/repository/DocumentTargetLinkRepository.java`
- `src/main/java/dz/sh/hyflo/modules/operation/reporting/domain/model/ReportStatus.java`
- `src/main/java/dz/sh/hyflo/modules/operation/reporting/infrastructure/persistence/repository/ReportStatusRepository.java`
- `src/main/java/dz/sh/hyflo/modules/operation/reporting/domain/model/ReportDefinition.java`
- `src/main/java/dz/sh/hyflo/modules/operation/reporting/infrastructure/persistence/repository/ReportDefinitionRepository.java`
- `src/main/java/dz/sh/hyflo/modules/operation/reporting/domain/model/ReportDefinitionRevision.java`
- `src/main/java/dz/sh/hyflo/modules/operation/reporting/infrastructure/persistence/repository/ReportDefinitionRevisionRepository.java`
- `src/main/java/dz/sh/hyflo/modules/operation/reporting/domain/model/ReportParameterDefinition.java`
- `src/main/java/dz/sh/hyflo/modules/operation/reporting/infrastructure/persistence/repository/ReportParameterDefinitionRepository.java`
- `src/main/java/dz/sh/hyflo/modules/operation/reporting/domain/model/ReportRequest.java`
- `src/main/java/dz/sh/hyflo/modules/operation/reporting/infrastructure/persistence/repository/ReportRequestRepository.java`
- `src/main/java/dz/sh/hyflo/modules/operation/reporting/domain/model/ReportParameterValue.java`
- `src/main/java/dz/sh/hyflo/modules/operation/reporting/infrastructure/persistence/repository/ReportParameterValueRepository.java`
- `src/main/java/dz/sh/hyflo/modules/operation/reporting/domain/model/ReportRun.java`
- `src/main/java/dz/sh/hyflo/modules/operation/reporting/infrastructure/persistence/repository/ReportRunRepository.java`
- `src/main/java/dz/sh/hyflo/modules/operation/reporting/domain/model/ReportInputSnapshot.java`
- `src/main/java/dz/sh/hyflo/modules/operation/reporting/infrastructure/persistence/repository/ReportInputSnapshotRepository.java`
- `src/main/java/dz/sh/hyflo/modules/operation/reporting/domain/model/ReportOutputArtifact.java`
- `src/main/java/dz/sh/hyflo/modules/operation/reporting/infrastructure/persistence/repository/ReportOutputArtifactRepository.java`
- `src/test/java/dz/sh/hyflo/OperationModelTest.java`
- `src/test/java/dz/sh/hyflo/OperationPersistenceIT.java`

Update (2):
- `docs/ARCHITECTURE.md` — record actual physical inventory and ownership.
- `docs/ROADMAP.md` — submission and acceptance evidence.

Delete: none. Total 120 creates, 2 updates, 0 deletes. No existing Foundation/Coordination/Engineering tests modified. Registration modifies ROADMAP only. Commit `docs(operation): register C4 data model and implementation envelope`. Implementation commit `feat(operation): add initial operation data model`.

Acceptance: verify exact registered file and column order, model constructors reject invalid basis/units, provenance, membership, periods, typed values, threshold bounds, deviation math, revision/approval, nomination and forecast adjustments, custody calculations/relationships, document links and report request/run evidence. MySQL 8.4 IT verifies all 59 entity mappings, typed owner repository discovery, exact named UK/FKs/columns and nullability, representative duplicate and dangling same-owner FK rejection in isolated transactions, synthetic round-trip of all six module aggregates including raw/qualified distinction, plan target and forecast, custody measured/corrected quantities, document version and report inputs/outputs. Preserve all existing C1–C3/Identity checks. Mandatory exact-SHA Java 25 clean verify, Surefire and real MySQL Failsafe zero failures/errors/skips, retained evidence and JAR. No production calculations, seed, API, deployment or live telemetry. Stop after registration CI begins; Next selects whole implementation after successful CI. DM-C5 unselected. Final design decisions deferred to DM-REV.

### DM-C4 implementation submission — 2026-11-29

Status: IN PROGRESS — registered initial Operation models submitted: 59 entities, 59 typed repositories, OperationModelTest and OperationPersistenceIT, 120 creates, 2 documentation updates, no deletes. Baseline `1a088a7f79fd1c970dc26aad074e93aa234fbaab`, [Build #109 attempt 1](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/46190002298) completed/success, verify passed, optional security scan skipped. Prior complete historical Java table inventory T_00–05 and eight historical SQL dumps checked at registration; current accepted mapping inventory and empty Operation packages checked again, no T_40_01–06 allocation collision identified. Exact allowlist/physical column order statically checked; local Java 25 compile and MySQL tests not run via connector; mandatory hosted acceptance pending. 103 previously accepted business entities unchanged. MeasurementMetric is retained under Telemetry as registered; owner discussion identified possible central Reference ownership. Record for DM-REV: assess placement, dimension/quantity-kind versus operational role, replace free metric codes with canonical references where justified and preserve stable identities; no scope change authorized in this turn. Remaining owner eligibility, unit/basis conversion, workflow, cross-row completeness, source trust, business classifications, correction components and report execution remain deferred as registered. No live data, seeds, migrations, REST, deployment or solver. DM-C5 remains unselected.

Implementation clarification: correlationId is an opaque bounded String (160) in TelemetryIngestionBatch, TelemetryReading, MonitoringEvaluation and ReportRequest, not a foreign-owner Long ID. The earlier generated diagrams mislabeled the type; the explicitly registered correlation length controls. No field, table or allowlist change. Numerical reference-condition comparison uses numeric equivalence rather than BigDecimal scale equality. Source and actual owner eligibility checks remain deferred.

### DM-C4 acceptance — 2026-11-29

Status: COMPLETED for the registered horizontal persistence scope. Implementation SHA `8609afcb00b3e6c6bdfad4c16b37c142ae560453`, parent `1a088a7f79fd1c970dc26aad074e93aa234fbaab`, tree `827d5621b58090bdae8960a6b6c74e7e3c594a62`. [HyFloAPI Build #110 attempt 1](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/46237094888) completed successfully. Verify job 141265424354 passed Java 25 toolchain, Maven clean verify, required test and SBOM evidence and verified JAR upload. The retained verification archive matches its published SHA-256. Surefire executed 28 tests and Failsafe executed 43 integration tests, with zero failures, errors or skips, including 1 OperationModelTest and 3 OperationPersistenceIT tests on MySQL 8.4. Verification and JAR artifacts were retained. The optional security scan was skipped. Exact implementation scope: 120 creates, 2 updates, 0 deletes, with 59 entity/repository pairs and sequential Operation business columns. C1–C4 now contain 162 business entities. This acceptance covers initial persistence with synthetic data. C4 deferred decisions, including MeasurementMetric ownership, remain recorded for DM-REV.

## DM-C5 — Safety data-model assessment

Status: IN PROGRESS — owner requested continued horizontal data-layer design on 2026-11-29. Dependencies: accepted DM-C1 through DM-C4. Baseline `8609afcb00b3e6c6bdfad4c16b37c142ae560453`, parent `1a088a7f79fd1c970dc26aad074e93aa234fbaab`, tree `827d5621b58090bdae8960a6b6c74e7e3c594a62`. All five current Safety model packages contain only package-info.java. Current HyFloAPI supplies ownership and mapping conventions. Historical HyFloAPI model `ed68fdb1399c6e78c24909032d1cea58c8d941f8` is the primary schema reference. HidraAPI main `d72fc3a7e0b1b3c288e01b731b4bf0032f160410` supplies complementary models. Initial dispositions are provisional until the complete C5 design, with final cross-circle decisions deferred to DM-REV.

- Alarm. Historical FlowAlert records observed and threshold values, timestamps, message, status, acknowledgment and resolution actors, and notification metadata. Preserve the source observation and threshold through C4 evidence references and record Alarm-owned acknowledgment, closure, shelving, suppression and deduplication evidence. Coordination Notification owns delivery. Compare complementary Alarm, lifecycle, acknowledgment, closure, shelving, suppression and evidence models.
- Incident. Historical Incident and FlowIncident record severity, status, location, times, reporting employee, action and related alert/reading. IncidentImpact records affected pipelines and segments, estimated loss, downtime and impact level. Retain impact quantity with explicit unit and only assign a historical unit where evidence establishes it. Preserve related cases, response, investigation and closure. Create an incident from Safety or Operation evidence only through explicit escalation. Compare complementary Incident, impact, timeline, response, investigation and closure.
- Integrity. Historical PipelineSegment carries environmental sensitivity, corrosion index and criticality. Preserve their business meanings as assessment candidates with method, effective time and subject provenance. Confirm ownership where environmental sensitivity and criticality overlap with HSE and C6 Risk. Reuse Engineering asset and topology identifiers and revision context. Integrity owns inspections, findings, defects, assessments and recommendations. Assets retains maintenance execution. Compare complementary InspectionCampaign, InspectionRun, PipelineDefect, DefectMeasurement, IntegrityAssessment and IntegrityCase.
- Leak detection. Preserve the boundary between C4 Monitoring evidence and a C5 suspected leak. Assess candidate, case, detection method, localization interval, evidence and disposition. Connect qualified inputs to topology revision and record actor/time/reason for verification or escalation. Complementary models include LeakCandidate, LeakDetectionCase, LeakLocalizationEstimate and LeakEvidenceLink. Detection execution, qualification and autonomous response are outside the persistence scope.
- HSE. Assess HSE cases, corrective and preventive actions, verification and closure, compliance records, and permit-to-work evidence. Use typed references to related incidents, documents, assets and workflows. Compare complementary HseCase, HseCorrectivePreventiveAction, permit and compliance models. C6 Risk owns quantitative risk assessment.

Assessment registration scope: update `docs/ROADMAP.md` only, 0 creates, 1 update, 0 deletes. Commit `docs(safety): accept C4 and select C5 assessment`.

Next registered stage: document the complete C5 class diagram and exact implementation allowlist for all five Safety modules after the assessment registration build passes. Include source-field dispositions, cardinalities, owner references, types and units, checked physical allocations, mandatory invariants, synthetic MySQL acceptance and unresolved DM-REV decisions. C5 Java implementation follows the registered design and its successful build on an explicit Next. C6 remains unselected.

### DM-C5 assessment acceptance — 2026-11-29

The assessment registration at `13e9bfc81359d8400f2a25f64c7b877b1e8ff023` passed [HyFloAPI Build #111 attempt 1](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/46237683317). Verify job 141267224796 passed Java 25, Maven clean verify, the test/SBOM evidence check and verified JAR upload. Both verification and JAR artifacts are retained. The optional dependency scan was skipped. This accepts the assessment registration and the existing baseline. The C5 implementation remains a separate stage.

### DM-C5 — Safety data model and implementation envelope — 2026-11-29

Status: PLANNED — whole C5 persistence implementation registered for explicit Next after this design commit passes CI. Dependencies: C1–C4 accepted and exact-SHA C5 assessment acceptance above. Design baseline `13e9bfc81359d8400f2a25f64c7b877b1e8ff023`, parent `8609afcb00b3e6c6bdfad4c16b37c142ae560453`, tree `cfebfe57f53e04f96629507623d4f7eec9dec4cd`. Current HyFloAPI owns mapping and boundaries. Historical HyFloAPI `ed68fdb1399c6e78c24909032d1cea58c8d941f8` is primary for business field dispositions. Complementary HidraAPI main verified at `d72fc3a7e0b1b3c288e01b731b4bf0032f160410`. The five current model packages contain package declarations only. Checked 801 current Java paths, 604 historical Java paths and all eight historical SQL files at those HyFloAPI revisions for the proposed T_50_01–05 ranges. No collision found.

Registration commit: `docs(safety): register C5 data model and implementation envelope`. Scope: update `docs/ROADMAP.md` only. Implementation commit: `feat(safety): add initial safety data model`.

#### Source-field disposition and business ownership

| Owner | Historical HyFloAPI disposition | Complementary HidraAPI evidence and scope |
|---|---|---|
| Alarm | FlowAlert time, message and status map to Alarm and its lifecycle events. Acknowledgment and resolution times and employee attribution map to lifecycle and closure actor/time. Source values and thresholds remain on C4 owner evidence, with links from Alarm to the admitted candidate. Notification sent/time remain Coordination delivery evidence. Preserve legacy employee attribution as an Identity/Organization resolution issue if evidence is incomplete. | Alarm, lifecycle event, acknowledgment, shelving, suppression and closure. Use one ordered lifecycle trail and one bounded restriction record for shelving/suppression, with one closure per alarm. Keep delivery and incident creation in their owners. |
| Incident | Incident and FlowIncident number/title/detail, occurrence and reporting times, location, reporting employee, related alert and reading map to the case plus owner references. Severity codes and rank remain configurable. Resolution/action maps to response and closure. IncidentImpact becomes one row per affected target with separately attributed estimate and downtime. Unqualified legacy loss values require source evidence before assignment of any unit. | Incident, related incident, impact assessment, response, root cause and closure. Use a revisioned investigation and an explicit escalation source with deduplication. Keep incident and HSE records linked where both business processes apply. |
| Integrity | Historical segment environmental sensitivity, corrosion index and criticality remain open dispositions. Keep inspection observations and defects attributable to an exact segment and revision. Use versioned assessment methods for supported findings. Defer interpretation and ownership of legacy ratings to DM-REV across Integrity, HSE and Risk. | Program, campaign, run, finding, defect, typed measurement, assessment, recommendation and case. Separate observed finding, tracked defect and engineering recommendation. Assets retains maintenance execution. Specialized inspection and degradation subtypes follow selected engineering workflows. |
| Leak detection | No independent leak case master was established from the historical FlowAlert/FlowIncident models. Preserve related observations, alert and incident provenance through typed references. | Leak candidate, evidence, localization, case and decision. Store method and revision, chainage interval and explicit escalation. The design represents evidence from an authorized source. Detection rules, profiles, runs, calibration and score generation are deferred. |
| HSE | Historical crisis data provides incident context. A direct historical permit, compliance or corrective-action master was not established from the compared models. | HSE case, corrective/preventive action, independent verification, closure, compliance obligation/revision and assessment, and permit. HSE owns obligation and permit evidence. Approvals use Workflow with an exact target revision. Keep drill/training, detailed hazard and compliance libraries, and permit execution for selected workflows. |

#### Cross-owner references and admission

| Safety consumer | Authoritative owner references | Later admission proof |
|---|---|---|
| Alarm | MonitoringAlertCandidate or LeakCandidate, optional Engineering subject and TopologyRevision, Organization responsible unit, Identity actor, Workflow evidence. | Resolve one source and stable event key, check source eligibility and enforce deduplication within a write transaction. Monitoring’s trusted-reading chain must be verified by its owner. |
| Incident | Alarm or a trusted Telemetry reading when applicable, Engineering subject and revision, Identity/Organization, Workflow and Documents. | Require explicit authorized escalation for a sourced case. Resolve both source and subject within scope and enforce agreement between the claimed source and evidence. |
| Integrity | Engineering PipelineSegment, TopologyRevision and optional Assets work order, Reference unit, Telemetry metric identity pending DM-REV, Documents, Organization, Identity and Workflow. | Resolve segment membership on the exact published topology snapshot, metric–unit compatibility and document version. No maintenance write through Integrity. |
| Leak detection | Engineering PipelineSegment and TopologyRevision, trusted Telemetry or Monitoring evidence, optional Documents, Alarm/Incident escalation result, Identity and Organization. | Require positive qualification from Telemetry and evidence of scope, time and basis compatibility. Reports and operator observations have separate source types and do not become qualified telemetry. Require compatible observations before any finding relies on them. |
| HSE | Optional Incident and Engineering subject references, Organization, Identity, Documents and Workflow. | Resolve permit and closure authorities, exact owner target and revision, independent verification, effective permit interval and authorization before permit use. |

For evidence-dependent reads and writes, Telemetry must resolve a trusted record and demonstrate that the assessment outcome authorizes its use. Reject absent, rejected or unqualified assessment evidence. Engineering must resolve a published TopologyRevision, fetch its retained snapshot and verify the hash and subject membership at the pinned revision. Correction to the C1–C4 audit: current TopologyRevision already requires a positive snapshotFileId in Java and a non-null column. The remaining gap is actual owner resolution, availability, integrity and revision membership. Retain immutable owner IDs and evidence references. No foreign JPA ownership or cross-owner physical FK is introduced by C5. Synthetic persistence fixtures prove local shape only. No use of a positive scalar as proof of qualification, approval or authorization.

#### Mapping and model rules

- Generated Long identity `F_00`. Ordered fields start at `F_01`; question mark denotes nullable. Ordinary scalars precede external IDs and local associations. All local associations are lazy to-one with named restrictive sequential FK to `F_00`; explicit role names distinguish multiple associations to the same local class, following C3 and C4 precedent. Unique keys use named sequential UKs and the shown column order. No delete cascade or public CRUD. Keep the initial model insert-oriented with no setters. Existing repositories and physical allocations stay intact.
- Every field ending in Id is a positive Long owner reference, except the generated local id. At and From/To times use UTC Instant, including planned/effective/valid intervals, startsAt and endsAt. Sequence and revisionNumber are positive int; downtimeMinutes is a nullable nonnegative Long. Rank is a nullable nonnegative Integer, allowed for ordered classifications. Quantities, confidence and chainage are BigDecimal(24,9); chainage is metres on the cited segment, confidence is 0..1, and estimated loss requires a Reference unit. No implicit conversion, unknown-unit inference, or invented legacy date. Active is boolean.
- Codes, numbers used as business identifiers, and classification scopes use stable uppercase values of up to 64 characters. Required labels/titles up to 160, localized names up to 120 with at least one required per catalog row, evidence keys/references and method revisions up to 160, narratives up to 1000. correlationId is an opaque nonblank String(160); controlled bridges with C2 must preserve correlation without truncation. sourceEventKey is opaque, case-preserving and case-sensitive, with the matching MySQL unique-key semantics. Same technical lifecycle and source discriminator values across compatible uses have explicit allowlists. Catalog business rows are operator-configured later through authorized owner use cases.
- Scope checks on catalog associations are mandatory. Alarm TYPE/SEVERITY/STATUS; Incident TYPE/SEVERITY/STATUS/LINK_TYPE/IMPACT_LEVEL; Integrity PROGRAM_TYPE/FINDING_TYPE/DEFECT_TYPE/ASSESSMENT_TYPE/ASSESSMENT_OUTCOME/CASE_STATUS; Leak METHOD/CASE_STATUS; HSE CASE_TYPE/SEVERITY/OBLIGATION_TYPE/COMPLIANCE_OUTCOME/PERMIT_TYPE/PERMIT_STATUS. These scope codes are technical discriminators. Titles and display labels do not determine behavior.
- Paired intervals are half-open and end strictly after start. Dates within known parent windows and chronology use the relevant occurrence, observation, assessment, decision and closure instants. Require positive approval IDs and paired time/actor/workflow fields where listed together. Where workflow approval is required, actor/time/workflow together form recorded evidence, with decision binding left to owner admission. Use synthetic fixtures exclusively.

- Subject and target types on Alarm, Incident, IncidentImpact, HseCase and PermitToWork use PIPELINE_SYSTEM, PIPELINE, PIPELINE_SEGMENT, TOPOLOGY_NODE, FACILITY or EQUIPMENT as applicable to their owning Engineering contract. Require a topology revision with a present topology subject for Alarm, Incident, IncidentImpact and HseCase. PermitToWork conveys a requested Engineering work target; its workflow must resolve the exact controlled scope prior to use. Documents are referenced by version. Actor IDs represent Identity actors, with an optional legacy reporting Employee ID where the schema lists it.

#### Owner-local invariants

- **Alarm.** Technical sourceKind MONITORING or LEAK, exactly one corresponding source ID and a stable source event key. First detection precedes or equals raise. Subject type/ID paired, with revision required when the subject relies on topology. Lifecycle event kinds RAISED, ACKNOWLEDGED, CLEARED and CLOSED. ACKNOWLEDGED/CLEARED/CLOSED require actor; a system raise may omit actor. Record effective restrictions as SHELVING or SUPPRESSION, with reason, authorization, expiry and approval no later than start. One closure with actor, workflow and reason; clear/close ordered after raise. Transactional event sequencing, synchronization of lifecycle and closure, overlap checks and cancellation history belong to a later owner workflow.
- **Incident.** Technical sourceKind MANUAL, ALARM or TELEMETRY. MANUAL can carry related admitted reading evidence and no source-event key or alarm source; sourced case requires stable event key and its matching source reference. ALARM may also preserve related reading. Occurrence precedes report, and detection when present lies within that window. Pair typed subject and affected-target references, including pinned topology for topology-dependent evidence. Estimated loss and unit are paired, quantity nonnegative. Incident link must connect distinct cases. Action completion requires actor, time and summary; investigation revisions have stable numbers; optional closure investigation belongs to the same incident. Closure follows report and resolution and records the accountable workflow decision. Related-case authorization and transactionality remain owner-service gates.
- **Integrity.** Program effective dates, campaign planned dates and run timestamps are distinct. Campaign falls inside its program's known window. Findings belong to their run, with valid observed timestamps and nonnegative chainage. Defect detection must follow or coincide with finding observation. Measurements require a metric, unit, method, time and actor; the quantity may be signed according to its metric. An assessment referencing a defect must match the defect's segment and pinned revision, with optional approval complete and ordered. Case closure requires reason, time, actor and workflow together. Chainage upper bounds and unit compatibility require later owner resolution.
- **Leak detection.** Candidate and estimates pin one segment/revision through the local candidate relationship. First evidence precedes or equals suspicion. Evidence sourceKind TRUSTED_TELEMETRY, MONITORING_EVALUATION or DOCUMENT_VERSION; evidenceRole QUALIFYING or SUPPORTING, and document evidence may be SUPPORTING only. Localization lower ≤ estimate ≤ upper, all nonnegative, optional confidence in [0,1], estimated time at or after suspicion. Case opens after the suspicion and is unique per candidate. Decisions record time, actor, reason and resulting catalog status. Technical decisionKind VERIFY, DISMISS, ESCALATE or CLOSE; escalation requires exactly one Alarm or Incident result and workflow, CLOSE and DISMISS require workflow, and non-escalation decisions cannot carry escalation result IDs. Qualification, sufficient evidence, cross-owner escalation and allowed transitions are future transactional checks.
- **HSE.** Corrective/preventive action kind CORRECTIVE or PREVENTIVE, paired completion evidence, and ordered verification by an actor different from the completer with evidence and summary. HSE closure requires actor, reason and workflow; requiring all relevant actions to be complete and verified is a later multi-row invariant. Compliance assessment pins obligation revision and valid assessment time and records evidence, actor and outcome. Permit has one typed target and bounded validity interval. Approval time/actor/workflow are jointly present or absent. Approving actor differs from requester and approval can only take effect from the later of validity start and decision time. Requests, assessment records and permit references preserve attribution. Authorization, eligibility, conflicts and enforcement are owner-service gates.

#### Exact physical inventory and class diagrams

Each local association on the inventory identifies its entity type after a colon. A nullable association is marked beside its field name. The diagrams show the whole circle in five owner views. Each view includes its own tables and local cardinalities. The cross-owner table above supplies the relationships represented by scalar IDs.

##### alarm

| Table | Entity | Ordered fields after F_00 | Unique keys |
|---|---|---|---|
| T_50_01_01 | AlarmClassification | scopeCode, code, nameAr?, nameFr?, nameEn?, description?, rank?, active | scopeCode + code |
| T_50_01_02 | Alarm | alarmNumber, title, description?, sourceKind, sourceEventKey, raisedAt, firstDetectedAt, correlationId, ownerOrganizationUnitId, monitoringAlertCandidateId?, leakCandidateId?, topologyRevisionId?, subjectTypeCode?, subjectId?, typeAlarmClassification:AlarmClassification, severityAlarmClassification:AlarmClassification | alarmNumber; sourceKind + sourceEventKey |
| T_50_01_03 | AlarmLifecycleEvent | sequence, eventKind, occurredAt, reason?, actorId?, resultingStatusAlarmClassification:AlarmClassification, alarm:Alarm | alarm + sequence |
| T_50_01_04 | AlarmRestriction | restrictionKind, reason, startsAt, endsAt, authorizedAt, actorId, workflowInstanceId, alarm:Alarm | alarm + restrictionKind + startsAt |
| T_50_01_05 | AlarmClosure | clearedAt?, closedAt, reason, closedByActorId, workflowInstanceId, alarm:Alarm | alarm |

```mermaid
classDiagram
direction TB
class AlarmClassification {
    Long id
    String scopeCode
    String code
    String nameAr
    String nameFr
    String nameEn
    String description
    Integer rank
    boolean active
}
class Alarm {
    Long id
    String alarmNumber
    String title
    String description
    String sourceKind
    String sourceEventKey
    Instant raisedAt
    Instant firstDetectedAt
    Long correlationId
    Long ownerOrganizationUnitId
    Long monitoringAlertCandidateId
    Long leakCandidateId
    Long topologyRevisionId
    String subjectTypeCode
    Long subjectId
}
class AlarmLifecycleEvent {
    Long id
    int sequence
    String eventKind
    Instant occurredAt
    String reason
    Long actorId
}
class AlarmRestriction {
    Long id
    String restrictionKind
    String reason
    Instant startsAt
    Instant endsAt
    Instant authorizedAt
    Long actorId
    Long workflowInstanceId
}
class AlarmClosure {
    Long id
    Instant clearedAt
    Instant closedAt
    String reason
    Long closedByActorId
    Long workflowInstanceId
}
Alarm "0..*" --> "1" AlarmClassification : typeAlarmClassification
Alarm "0..*" --> "1" AlarmClassification : severityAlarmClassification
AlarmLifecycleEvent "0..*" --> "1" AlarmClassification : resultingStatusAlarmClassification
AlarmLifecycleEvent "0..*" --> "1" Alarm : alarm
AlarmRestriction "0..*" --> "1" Alarm : alarm
AlarmClosure "0..1" --> "1" Alarm : alarm
```

##### incident

| Table | Entity | Ordered fields after F_00 | Unique keys |
|---|---|---|---|
| T_50_02_01 | IncidentClassification | scopeCode, code, nameAr?, nameFr?, nameEn?, description?, rank?, active | scopeCode + code |
| T_50_02_02 | Incident | incidentNumber, title, description?, sourceKind, sourceEventKey?, occurredAt, detectedAt?, reportedAt, locationDescription?, correlationId, reportedByActorId, reportedByEmployeeId?, responsibleOrganizationUnitId, subjectTypeCode?, subjectId?, topologyRevisionId?, alarmId?, trustedTelemetryReadingId?, typeIncidentClassification:IncidentClassification, severityIncidentClassification:IncidentClassification, initialStatusIncidentClassification:IncidentClassification | incidentNumber; sourceKind + sourceEventKey |
| T_50_02_03 | IncidentLink | linkedAt, reason, linkedByActorId, incident:Incident, relatedIncident:Incident, linkTypeIncidentClassification:IncidentClassification | incident + relatedIncident + linkTypeIncidentClassification |
| T_50_02_04 | IncidentImpact | affectedTargetTypeCode?, estimatedLoss?, downtimeMinutes?, description?, assessedAt, affectedTargetId?, topologyRevisionId?, lossUnitId?, evidenceDocumentVersionId?, assessedByActorId, incident:Incident, impactLevelIncidentClassification:IncidentClassification | — |
| T_50_02_05 | IncidentResponseAction | sequence, description, assignedAt, dueAt?, completedAt?, completionSummary?, assignedActorId, assignedByActorId, completedByActorId?, incident:Incident | incident + sequence |
| T_50_02_06 | IncidentInvestigation | revisionNumber, findings, rootCause?, recordedAt, recordedByActorId, documentVersionId?, incident:Incident | incident + revisionNumber |
| T_50_02_07 | IncidentClosure | containedAt?, resolvedAt, closedAt, reason, closedByActorId, workflowInstanceId, incident:Incident, incidentInvestigation?:IncidentInvestigation | incident |

```mermaid
classDiagram
direction TB
class IncidentClassification {
    Long id
    String scopeCode
    String code
    String nameAr
    String nameFr
    String nameEn
    String description
    Integer rank
    boolean active
}
class Incident {
    Long id
    String incidentNumber
    String title
    String description
    String sourceKind
    String sourceEventKey
    Instant occurredAt
    Instant detectedAt
    Instant reportedAt
    String locationDescription
    Long correlationId
    Long reportedByActorId
    Long reportedByEmployeeId
    Long responsibleOrganizationUnitId
    String subjectTypeCode
    Long subjectId
    Long topologyRevisionId
    Long alarmId
    Long trustedTelemetryReadingId
}
class IncidentLink {
    Long id
    Instant linkedAt
    String reason
    Long linkedByActorId
}
class IncidentImpact {
    Long id
    String affectedTargetTypeCode
    BigDecimal estimatedLoss
    Long downtimeMinutes
    String description
    Instant assessedAt
    Long affectedTargetId
    Long topologyRevisionId
    Long lossUnitId
    Long evidenceDocumentVersionId
    Long assessedByActorId
}
class IncidentResponseAction {
    Long id
    int sequence
    String description
    Instant assignedAt
    Instant dueAt
    Instant completedAt
    String completionSummary
    Long assignedActorId
    Long assignedByActorId
    Long completedByActorId
}
class IncidentInvestigation {
    Long id
    int revisionNumber
    String findings
    String rootCause
    Instant recordedAt
    Long recordedByActorId
    Long documentVersionId
}
class IncidentClosure {
    Long id
    Instant containedAt
    Instant resolvedAt
    Instant closedAt
    String reason
    Long closedByActorId
    Long workflowInstanceId
}
Incident "0..*" --> "1" IncidentClassification : typeIncidentClassification
Incident "0..*" --> "1" IncidentClassification : severityIncidentClassification
Incident "0..*" --> "1" IncidentClassification : initialStatusIncidentClassification
IncidentLink "0..*" --> "1" Incident : incident
IncidentLink "0..*" --> "1" Incident : relatedIncident
IncidentLink "0..*" --> "1" IncidentClassification : linkTypeIncidentClassification
IncidentImpact "0..*" --> "1" Incident : incident
IncidentImpact "0..*" --> "1" IncidentClassification : impactLevelIncidentClassification
IncidentResponseAction "0..*" --> "1" Incident : incident
IncidentInvestigation "0..*" --> "1" Incident : incident
IncidentClosure "0..1" --> "1" Incident : incident
IncidentClosure "0..*" --> "0..1" IncidentInvestigation : incidentInvestigation
```

##### integrity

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

```mermaid
classDiagram
direction TB
class IntegrityClassification {
    Long id
    String scopeCode
    String code
    String nameAr
    String nameFr
    String nameEn
    String description
    Integer rank
    boolean active
}
class IntegrityProgram {
    Long id
    String code
    String title
    String description
    Instant effectiveFrom
    Instant effectiveTo
    Long ownerOrganizationUnitId
}
class InspectionCampaign {
    Long id
    String campaignNumber
    String title
    Instant plannedFrom
    Instant plannedTo
    Long ownerOrganizationUnitId
}
class InspectionRun {
    Long id
    String runNumber
    Instant startedAt
    Instant completedAt
    String methodCode
    String toolReference
    Long inspectorActorId
    Long pipelineSegmentId
    Long topologyRevisionId
    Long reportDocumentVersionId
}
class InspectionFinding {
    Long id
    int sequence
    Instant observedAt
    BigDecimal chainageM
    String description
    Long recordedByActorId
    Long evidenceDocumentVersionId
}
class PipelineDefect {
    Long id
    String defectNumber
    Instant detectedAt
    String description
}
class DefectMeasurement {
    Long id
    int sequence
    Instant measuredAt
    BigDecimal measuredValue
    String methodCode
    Long measurementUnitId
    Long measurementMetricId
    Long recordedByActorId
    Long evidenceDocumentVersionId
}
class IntegrityAssessment {
    Long id
    String assessmentNumber
    String methodCode
    String methodRevision
    String summary
    Instant assessedAt
    Instant approvedAt
    Long assessedByActorId
    Long approvedByActorId
    Long workflowInstanceId
    Long evidenceDocumentVersionId
    Long pipelineSegmentId
    Long topologyRevisionId
}
class IntegrityRecommendation {
    Long id
    int sequence
    String recommendation
    Instant recordedAt
    Instant dueAt
    Long recordedByActorId
    Long maintenanceWorkOrderId
}
class IntegrityCase {
    Long id
    String caseNumber
    String title
    Instant openedAt
    Instant closedAt
    String closureReason
    Long openedByActorId
    Long closedByActorId
    Long workflowInstanceId
}
IntegrityProgram "0..*" --> "1" IntegrityClassification : integrityClassification
InspectionCampaign "0..*" --> "1" IntegrityProgram : integrityProgram
InspectionRun "0..*" --> "1" InspectionCampaign : inspectionCampaign
InspectionFinding "0..*" --> "1" InspectionRun : inspectionRun
InspectionFinding "0..*" --> "1" IntegrityClassification : integrityClassification
PipelineDefect "0..1" --> "1" InspectionFinding : inspectionFinding
PipelineDefect "0..*" --> "1" IntegrityClassification : integrityClassification
DefectMeasurement "0..*" --> "1" PipelineDefect : pipelineDefect
IntegrityAssessment "0..*" --> "1" IntegrityProgram : integrityProgram
IntegrityAssessment "0..*" --> "0..1" PipelineDefect : pipelineDefect
IntegrityAssessment "0..*" --> "1" IntegrityClassification : typeIntegrityClassification
IntegrityAssessment "0..*" --> "1" IntegrityClassification : outcomeIntegrityClassification
IntegrityRecommendation "0..*" --> "1" IntegrityAssessment : integrityAssessment
IntegrityCase "0..*" --> "1" IntegrityAssessment : integrityAssessment
IntegrityCase "0..*" --> "1" IntegrityClassification : integrityClassification
```

##### leakdetection

| Table | Entity | Ordered fields after F_00 | Unique keys |
|---|---|---|---|
| T_50_04_01 | LeakClassification | scopeCode, code, nameAr?, nameFr?, nameEn?, description?, rank?, active | scopeCode + code |
| T_50_04_02 | LeakCandidate | candidateNumber, suspectedAt, firstEvidenceAt, correlationId, summary?, methodRevision, pipelineSegmentId, topologyRevisionId, recordedByActorId, leakClassification:LeakClassification | candidateNumber |
| T_50_04_03 | LeakEvidenceLink | sequence, linkedAt, evidenceRole, sourceKind, sourceId, linkedByActorId, leakCandidate:LeakCandidate | leakCandidate + sequence; leakCandidate + sourceKind + sourceId + evidenceRole |
| T_50_04_04 | LeakLocalizationEstimate | sequence, estimatedAt, lowerChainageM, estimatedChainageM, upperChainageM, confidenceFraction?, notes?, estimatedByActorId, leakCandidate:LeakCandidate | leakCandidate + sequence |
| T_50_04_05 | LeakDetectionCase | caseNumber, openedAt, summary, openedByActorId, responsibleOrganizationUnitId, leakCandidate:LeakCandidate | caseNumber; leakCandidate |
| T_50_04_06 | LeakCaseDecision | sequence, decidedAt, reason, decisionKind, decidedByActorId, workflowInstanceId?, alarmId?, incidentId?, evidenceDocumentVersionId?, leakDetectionCase:LeakDetectionCase, leakClassification:LeakClassification | leakDetectionCase + sequence |

```mermaid
classDiagram
direction TB
class LeakClassification {
    Long id
    String scopeCode
    String code
    String nameAr
    String nameFr
    String nameEn
    String description
    Integer rank
    boolean active
}
class LeakCandidate {
    Long id
    String candidateNumber
    Instant suspectedAt
    Instant firstEvidenceAt
    Long correlationId
    String summary
    String methodRevision
    Long pipelineSegmentId
    Long topologyRevisionId
    Long recordedByActorId
}
class LeakEvidenceLink {
    Long id
    int sequence
    Instant linkedAt
    String evidenceRole
    String sourceKind
    Long sourceId
    Long linkedByActorId
}
class LeakLocalizationEstimate {
    Long id
    int sequence
    Instant estimatedAt
    BigDecimal lowerChainageM
    BigDecimal estimatedChainageM
    BigDecimal upperChainageM
    BigDecimal confidenceFraction
    String notes
    Long estimatedByActorId
}
class LeakDetectionCase {
    Long id
    String caseNumber
    Instant openedAt
    String summary
    Long openedByActorId
    Long responsibleOrganizationUnitId
}
class LeakCaseDecision {
    Long id
    int sequence
    Instant decidedAt
    String reason
    String decisionKind
    Long decidedByActorId
    Long workflowInstanceId
    Long alarmId
    Long incidentId
    Long evidenceDocumentVersionId
}
LeakCandidate "0..*" --> "1" LeakClassification : leakClassification
LeakEvidenceLink "0..*" --> "1" LeakCandidate : leakCandidate
LeakLocalizationEstimate "0..*" --> "1" LeakCandidate : leakCandidate
LeakDetectionCase "0..1" --> "1" LeakCandidate : leakCandidate
LeakCaseDecision "0..*" --> "1" LeakDetectionCase : leakDetectionCase
LeakCaseDecision "0..*" --> "1" LeakClassification : leakClassification
```

##### hse

| Table | Entity | Ordered fields after F_00 | Unique keys |
|---|---|---|---|
| T_50_05_01 | HseClassification | scopeCode, code, nameAr?, nameFr?, nameEn?, description?, rank?, active | scopeCode + code |
| T_50_05_02 | HseCase | caseNumber, title, description?, occurredAt, reportedAt, correlationId, reportedByActorId, responsibleOrganizationUnitId, incidentId?, subjectTypeCode?, subjectId?, topologyRevisionId?, typeHseClassification:HseClassification, severityHseClassification:HseClassification | caseNumber |
| T_50_05_03 | HseCorrectivePreventiveAction | sequence, actionKind, description, assignedAt, dueAt?, completedAt?, verifiedAt?, verificationSummary?, assignedActorId, completedByActorId?, verifiedByActorId?, verificationDocumentVersionId?, hseCase:HseCase | hseCase + sequence |
| T_50_05_04 | HseClosure | closedAt, reason, closedByActorId, workflowInstanceId, closureDocumentVersionId?, hseCase:HseCase | hseCase |
| T_50_05_05 | ComplianceObligation | code, revisionNumber, title, authorityReference, effectiveFrom, effectiveTo?, ownerOrganizationUnitId, sourceDocumentVersionId, hseClassification:HseClassification | code + revisionNumber |
| T_50_05_06 | ComplianceAssessment | assessmentNumber, assessedAt, nextAssessmentDueAt?, summary, assessedByActorId, evidenceDocumentVersionId, complianceObligation:ComplianceObligation, hseClassification:HseClassification, hseCase?:HseCase | assessmentNumber |
| T_50_05_07 | PermitToWork | permitNumber, title, workDescription, targetTypeCode, requestedAt, validFrom, validTo, approvedAt?, targetId, requestedByActorId, approvedByActorId?, workflowInstanceId?, evidenceDocumentVersionId?, typeHseClassification:HseClassification, statusHseClassification:HseClassification, hseCase?:HseCase | permitNumber |

```mermaid
classDiagram
direction TB
class HseClassification {
    Long id
    String scopeCode
    String code
    String nameAr
    String nameFr
    String nameEn
    String description
    Integer rank
    boolean active
}
class HseCase {
    Long id
    String caseNumber
    String title
    String description
    Instant occurredAt
    Instant reportedAt
    Long correlationId
    Long reportedByActorId
    Long responsibleOrganizationUnitId
    Long incidentId
    String subjectTypeCode
    Long subjectId
    Long topologyRevisionId
}
class HseCorrectivePreventiveAction {
    Long id
    int sequence
    String actionKind
    String description
    Instant assignedAt
    Instant dueAt
    Instant completedAt
    Instant verifiedAt
    String verificationSummary
    Long assignedActorId
    Long completedByActorId
    Long verifiedByActorId
    Long verificationDocumentVersionId
}
class HseClosure {
    Long id
    Instant closedAt
    String reason
    Long closedByActorId
    Long workflowInstanceId
    Long closureDocumentVersionId
}
class ComplianceObligation {
    Long id
    String code
    int revisionNumber
    String title
    String authorityReference
    Instant effectiveFrom
    Instant effectiveTo
    Long ownerOrganizationUnitId
    Long sourceDocumentVersionId
}
class ComplianceAssessment {
    Long id
    String assessmentNumber
    Instant assessedAt
    Instant nextAssessmentDueAt
    String summary
    Long assessedByActorId
    Long evidenceDocumentVersionId
}
class PermitToWork {
    Long id
    String permitNumber
    String title
    String workDescription
    String targetTypeCode
    Instant requestedAt
    Instant validFrom
    Instant validTo
    Instant approvedAt
    Long targetId
    Long requestedByActorId
    Long approvedByActorId
    Long workflowInstanceId
    Long evidenceDocumentVersionId
}
HseCase "0..*" --> "1" HseClassification : typeHseClassification
HseCase "0..*" --> "1" HseClassification : severityHseClassification
HseCorrectivePreventiveAction "0..*" --> "1" HseCase : hseCase
HseClosure "0..1" --> "1" HseCase : hseCase
ComplianceObligation "0..*" --> "1" HseClassification : hseClassification
ComplianceAssessment "0..*" --> "1" ComplianceObligation : complianceObligation
ComplianceAssessment "0..*" --> "1" HseClassification : hseClassification
ComplianceAssessment "0..*" --> "0..1" HseCase : hseCase
PermitToWork "0..*" --> "1" HseClassification : typeHseClassification
PermitToWork "0..*" --> "1" HseClassification : statusHseClassification
PermitToWork "0..*" --> "0..1" HseCase : hseCase
```

#### Exact implementation allowlist

Create (72):

- `src/main/java/dz/sh/hyflo/modules/safety/alarm/domain/model/AlarmClassification.java`
- `src/main/java/dz/sh/hyflo/modules/safety/alarm/infrastructure/persistence/repository/AlarmClassificationRepository.java`
- `src/main/java/dz/sh/hyflo/modules/safety/alarm/domain/model/Alarm.java`
- `src/main/java/dz/sh/hyflo/modules/safety/alarm/infrastructure/persistence/repository/AlarmRepository.java`
- `src/main/java/dz/sh/hyflo/modules/safety/alarm/domain/model/AlarmLifecycleEvent.java`
- `src/main/java/dz/sh/hyflo/modules/safety/alarm/infrastructure/persistence/repository/AlarmLifecycleEventRepository.java`
- `src/main/java/dz/sh/hyflo/modules/safety/alarm/domain/model/AlarmRestriction.java`
- `src/main/java/dz/sh/hyflo/modules/safety/alarm/infrastructure/persistence/repository/AlarmRestrictionRepository.java`
- `src/main/java/dz/sh/hyflo/modules/safety/alarm/domain/model/AlarmClosure.java`
- `src/main/java/dz/sh/hyflo/modules/safety/alarm/infrastructure/persistence/repository/AlarmClosureRepository.java`
- `src/main/java/dz/sh/hyflo/modules/safety/incident/domain/model/IncidentClassification.java`
- `src/main/java/dz/sh/hyflo/modules/safety/incident/infrastructure/persistence/repository/IncidentClassificationRepository.java`
- `src/main/java/dz/sh/hyflo/modules/safety/incident/domain/model/Incident.java`
- `src/main/java/dz/sh/hyflo/modules/safety/incident/infrastructure/persistence/repository/IncidentRepository.java`
- `src/main/java/dz/sh/hyflo/modules/safety/incident/domain/model/IncidentLink.java`
- `src/main/java/dz/sh/hyflo/modules/safety/incident/infrastructure/persistence/repository/IncidentLinkRepository.java`
- `src/main/java/dz/sh/hyflo/modules/safety/incident/domain/model/IncidentImpact.java`
- `src/main/java/dz/sh/hyflo/modules/safety/incident/infrastructure/persistence/repository/IncidentImpactRepository.java`
- `src/main/java/dz/sh/hyflo/modules/safety/incident/domain/model/IncidentResponseAction.java`
- `src/main/java/dz/sh/hyflo/modules/safety/incident/infrastructure/persistence/repository/IncidentResponseActionRepository.java`
- `src/main/java/dz/sh/hyflo/modules/safety/incident/domain/model/IncidentInvestigation.java`
- `src/main/java/dz/sh/hyflo/modules/safety/incident/infrastructure/persistence/repository/IncidentInvestigationRepository.java`
- `src/main/java/dz/sh/hyflo/modules/safety/incident/domain/model/IncidentClosure.java`
- `src/main/java/dz/sh/hyflo/modules/safety/incident/infrastructure/persistence/repository/IncidentClosureRepository.java`
- `src/main/java/dz/sh/hyflo/modules/safety/integrity/domain/model/IntegrityClassification.java`
- `src/main/java/dz/sh/hyflo/modules/safety/integrity/infrastructure/persistence/repository/IntegrityClassificationRepository.java`
- `src/main/java/dz/sh/hyflo/modules/safety/integrity/domain/model/IntegrityProgram.java`
- `src/main/java/dz/sh/hyflo/modules/safety/integrity/infrastructure/persistence/repository/IntegrityProgramRepository.java`
- `src/main/java/dz/sh/hyflo/modules/safety/integrity/domain/model/InspectionCampaign.java`
- `src/main/java/dz/sh/hyflo/modules/safety/integrity/infrastructure/persistence/repository/InspectionCampaignRepository.java`
- `src/main/java/dz/sh/hyflo/modules/safety/integrity/domain/model/InspectionRun.java`
- `src/main/java/dz/sh/hyflo/modules/safety/integrity/infrastructure/persistence/repository/InspectionRunRepository.java`
- `src/main/java/dz/sh/hyflo/modules/safety/integrity/domain/model/InspectionFinding.java`
- `src/main/java/dz/sh/hyflo/modules/safety/integrity/infrastructure/persistence/repository/InspectionFindingRepository.java`
- `src/main/java/dz/sh/hyflo/modules/safety/integrity/domain/model/PipelineDefect.java`
- `src/main/java/dz/sh/hyflo/modules/safety/integrity/infrastructure/persistence/repository/PipelineDefectRepository.java`
- `src/main/java/dz/sh/hyflo/modules/safety/integrity/domain/model/DefectMeasurement.java`
- `src/main/java/dz/sh/hyflo/modules/safety/integrity/infrastructure/persistence/repository/DefectMeasurementRepository.java`
- `src/main/java/dz/sh/hyflo/modules/safety/integrity/domain/model/IntegrityAssessment.java`
- `src/main/java/dz/sh/hyflo/modules/safety/integrity/infrastructure/persistence/repository/IntegrityAssessmentRepository.java`
- `src/main/java/dz/sh/hyflo/modules/safety/integrity/domain/model/IntegrityRecommendation.java`
- `src/main/java/dz/sh/hyflo/modules/safety/integrity/infrastructure/persistence/repository/IntegrityRecommendationRepository.java`
- `src/main/java/dz/sh/hyflo/modules/safety/integrity/domain/model/IntegrityCase.java`
- `src/main/java/dz/sh/hyflo/modules/safety/integrity/infrastructure/persistence/repository/IntegrityCaseRepository.java`
- `src/main/java/dz/sh/hyflo/modules/safety/leakdetection/domain/model/LeakClassification.java`
- `src/main/java/dz/sh/hyflo/modules/safety/leakdetection/infrastructure/persistence/repository/LeakClassificationRepository.java`
- `src/main/java/dz/sh/hyflo/modules/safety/leakdetection/domain/model/LeakCandidate.java`
- `src/main/java/dz/sh/hyflo/modules/safety/leakdetection/infrastructure/persistence/repository/LeakCandidateRepository.java`
- `src/main/java/dz/sh/hyflo/modules/safety/leakdetection/domain/model/LeakEvidenceLink.java`
- `src/main/java/dz/sh/hyflo/modules/safety/leakdetection/infrastructure/persistence/repository/LeakEvidenceLinkRepository.java`
- `src/main/java/dz/sh/hyflo/modules/safety/leakdetection/domain/model/LeakLocalizationEstimate.java`
- `src/main/java/dz/sh/hyflo/modules/safety/leakdetection/infrastructure/persistence/repository/LeakLocalizationEstimateRepository.java`
- `src/main/java/dz/sh/hyflo/modules/safety/leakdetection/domain/model/LeakDetectionCase.java`
- `src/main/java/dz/sh/hyflo/modules/safety/leakdetection/infrastructure/persistence/repository/LeakDetectionCaseRepository.java`
- `src/main/java/dz/sh/hyflo/modules/safety/leakdetection/domain/model/LeakCaseDecision.java`
- `src/main/java/dz/sh/hyflo/modules/safety/leakdetection/infrastructure/persistence/repository/LeakCaseDecisionRepository.java`
- `src/main/java/dz/sh/hyflo/modules/safety/hse/domain/model/HseClassification.java`
- `src/main/java/dz/sh/hyflo/modules/safety/hse/infrastructure/persistence/repository/HseClassificationRepository.java`
- `src/main/java/dz/sh/hyflo/modules/safety/hse/domain/model/HseCase.java`
- `src/main/java/dz/sh/hyflo/modules/safety/hse/infrastructure/persistence/repository/HseCaseRepository.java`
- `src/main/java/dz/sh/hyflo/modules/safety/hse/domain/model/HseCorrectivePreventiveAction.java`
- `src/main/java/dz/sh/hyflo/modules/safety/hse/infrastructure/persistence/repository/HseCorrectivePreventiveActionRepository.java`
- `src/main/java/dz/sh/hyflo/modules/safety/hse/domain/model/HseClosure.java`
- `src/main/java/dz/sh/hyflo/modules/safety/hse/infrastructure/persistence/repository/HseClosureRepository.java`
- `src/main/java/dz/sh/hyflo/modules/safety/hse/domain/model/ComplianceObligation.java`
- `src/main/java/dz/sh/hyflo/modules/safety/hse/infrastructure/persistence/repository/ComplianceObligationRepository.java`
- `src/main/java/dz/sh/hyflo/modules/safety/hse/domain/model/ComplianceAssessment.java`
- `src/main/java/dz/sh/hyflo/modules/safety/hse/infrastructure/persistence/repository/ComplianceAssessmentRepository.java`
- `src/main/java/dz/sh/hyflo/modules/safety/hse/domain/model/PermitToWork.java`
- `src/main/java/dz/sh/hyflo/modules/safety/hse/infrastructure/persistence/repository/PermitToWorkRepository.java`
- `src/test/java/dz/sh/hyflo/SafetyModelTest.java`
- `src/test/java/dz/sh/hyflo/SafetyPersistenceIT.java`

Update (2):

- `docs/ARCHITECTURE.md` — record physical inventory and cross-owner references.
- `docs/ROADMAP.md` — append implementation submission and preserve acceptance evidence.

Delete: none. Total 72 creates, 2 updates, 0 deletes. One model and one typed repository per entity, plus two C5 test classes. Preserve all existing C1–C4 source, test, workflow and configuration files. Use the existing Spring Data repository conventions. Retain the narrower owner repository surface for evidence records.

#### Acceptance and review

1. Match the exact path allowlist and build under Java 25. Model tests exercise source exclusivity and deduplication keys, chronology, paired typed references, actor and scope checks, incident investigation membership, defect context and measurements, leak evidence role and localization bounds, approval/workflow pairings, independent verification, and invalid permit periods. Include positive and negative cases for each module's local invariants.
2. Use MySQL 8.4 in a fresh disposable Testcontainers schema. Verify all 35 mappings, declared column types/lengths/precision and nullability, named UKs and FKs, and discovery of all typed repositories. Round-trip meaningful synthetic data for each owner, including alarm event and restriction evidence, incident impact and closure linkage, defect measurement and assessment revision context, leak interval and disposition, and HSE verification, compliance revision and permit evidence. In isolated transactions reject duplicate Alarm source keys, case/evidence unique violations and representative dangling local FKs. Prove case-sensitive identity behavior for opaque source keys and preserve C1–C4 and Identity tests.
3. Require exact implementation-SHA HyFloAPI Build with Java 25 Maven clean verify, real Surefire and Failsafe execution with zero failures/errors/skips, retained verification evidence and a verified JAR. C5 persistence acceptance does not establish actual source qualification, approval authority, calibrated detection, asset integrity fitness, permit execution or regulatory compliance. Those have distinct owner-workflow or engineering gates.
4. DM-REV retains metric identity/compatibility, shared trace correlation, equipment model number consistency, plant processing relationships, historical environmental sensitivity/corrosion index/criticality ownership, historical impact units, and published evidence retrieval. C5 adds no live data/OT access, operational alarms, automatic escalation/control, detection execution, numerical solver, REST/CRUD, seed, migration or deployment. C6 remains unselected.

Next registered stage: implement the whole C5 persistence package on explicit Next after the registration CI succeeds. Stop once this registration commit's CI is confirmed created, queued or started.

### DM-C5 implementation submission — 2026-11-29

Status: IN PROGRESS — implemented the registered Safety persistence package and submitted for exact-SHA hosted acceptance. Registration baseline `f59aee4600d5eb17380c64058ac530f212175936`, parent `13e9bfc81359d8400f2a25f64c7b877b1e8ff023`, tree `3342e7614b7a2d13199469d88e931d54076cfc79`. [HyFloAPI Build #112 attempt 1](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/46238525210) passed its mandatory verify job. The optional dependency scan was skipped.

Scope: 72 creates (35 entities, 35 typed owner repositories, two Safety test classes), two documentation updates, zero deletes. Alarm contributes 5 entities, Incident 7, Integrity 10, Leak Detection 6 and HSE 7. Exact file allowlist, field order, nullability, named associations and keys were checked against the registered inventory. The implementation uses String(160) for the four Safety correlationId fields, as specified by the registered mapping rules. The earlier generated class diagrams label these fields Long. Source event keys are case-sensitive opaque text. The MySQL integration test includes both case-distinct keys and same-key duplicate rejection.

Focused local compilation of the 35 models, 35 repositories and both new test classes used Eclipse Compiler, Java 21 and dependencies pinned to the baseline build. All five Safety model tests passed using JUnit. Hosted Java 25 Maven clean verify and actual MySQL 8.4 Testcontainers execution remain the acceptance gate. The integration fixtures use synthetic scalar references. Telemetry qualification, topology snapshot resolution and membership, cross-owner approvals and actual operating authority remain owner-service gates. DM-REV retains the registered reconciliation topics. C6 remains unselected.

### DM-C5 acceptance — 2026-11-29

Status: COMPLETED for the registered horizontal Safety persistence scope. Implementation SHA `7dddc0c903eae8c5dd3070f4092c610bf5622ee9`, parent `f59aee4600d5eb17380c64058ac530f212175936`, tree `46082cd3106ab023cd30c82c4db54ed0a5a35b6d`. [HyFloAPI Build #113 attempt 1](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/46243697734) completed successfully. Verify job 141285973337 passed Java 25, Maven clean verify, required test and SBOM checks, and verified JAR upload. The retained verification archive matched its published SHA-256. Surefire executed 33 tests including five Safety model tests. Failsafe executed 47 integration tests including four Safety persistence tests on MySQL 8.4. Both suites had zero failures, errors or skips. The optional security scan was skipped. Scope was 72 creates, two documentation updates and zero deletes. HyFloAPI now has 197 business entities across C1–C5. This accepts persistence on synthetic data. Source admission, topology snapshot retrieval, authority checks and the cross-circle issues registered for DM-REV remain separate gates.

## DM-C6 — Intelligence data-model assessment

Status: IN PROGRESS — owner selected the assessment on 2026-11-29. Dependencies: accepted C1–C5. Baseline `7dddc0c903eae8c5dd3070f4092c610bf5622ee9`, parent `f59aee4600d5eb17380c64058ac530f212175936`, tree `46082cd3106ab023cd30c82c4db54ed0a5a35b6d` and Build #113 as above. The current Analytics, Risk and Simulation packages contain package declarations only. Current HyFloAPI owns module boundaries and mappings. Historical HyFloAPI `ed68fdb1399c6e78c24909032d1cea58c8d941f8` is the primary business-schema reference. HidraAPI main `d72fc3a7e0b1b3c288e01b731b4bf0032f160410` is complementary.

- **Analytics.** Historical FlowAnomaly carries type, severity/confidence, model name, explanation, detection time and reading/segment provenance. Preserve these meanings when assessing insight and analytical run records. Historical FlowForecast carries predicted, adjusted and actual volume, accuracy, adjustment notes, product, operation type and supervisor. Planning remains the owner of adopted forecasts and adjustments. Assess how an analytic run links to a planning forecast without duplicating it. Compare Hidra dataset versions and lineage, metric runs, projections, insights and readiness records. Pin source version or snapshot, quality and unit context for qualified inputs. Identify result evidence and limitations.
- **Risk.** Assess a risk register, asset or scope references, versioned likelihood/consequence matrix, assessment, evidence links and treatment or acceptance decision references. Use Hidra RiskMatrix and related assessment, evidence and treatment models as candidates. C5 retains incident, HSE and integrity records. Assess cross-owner links and exact evidence versions. Risk owns the assessment and rationale. Workflow holds the accountable decision evidence. Method and thresholds must be configurable and versioned. No deployment threshold or industrial risk result is assumed.
- **Simulation.** Assess versioned model and scenario, assumption and boundary-condition data, immutable input manifest and run/result provenance for the gas-first GZ2 synthetic context. Compare Hidra input snapshots and model, scenario, run and validation record families. Pin published Engineering topology revision and retrievable snapshot, qualified Telemetry and relevant Planning revision, with explicit units and pressure/volume basis. Distinguish scenario preparation, run metadata, recorded result, validation evidence and any later recommendation or decision. Initial scope is data contracts. Implementation of the internal or external numerical engines, live control and industrial qualification remains deferred.

Assessment registration scope: update `docs/ROADMAP.md` only. Zero creates and zero deletes. Commit `docs(intelligence): accept C5 and select C6 assessment`.

Next registered stage: after successful exact-SHA CI for this assessment registration, produce the whole-circle C6 class diagrams and register the exact implementation allowlist, owner references, data types, integrity rules, verified physical allocations and synthetic persistence acceptance. Record unresolved cross-circle dispositions for DM-REV. C6 Java implementation follows successful design registration and explicit Next.

### DM-C6 — Intelligence data model and implementation envelope — 2026-11-29

Status: PLANNED — the whole C6 implementation package is registered for explicit Next after the design commit passes CI. Dependencies: accepted C1–C5 and successful C6 assessment registration. Assessment baseline `a6a6fdd1eea5c97300278a54b86ce60aead7c3e6`, parent `7dddc0c903eae8c5dd3070f4092c610bf5622ee9`, tree `6b334ecd1722c7d00bbaebff5a26e70f07c5f412`. [HyFloAPI Build #114 attempt 1](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/46244499091) passed the mandatory verify job 141288461313, including Java 25, Maven clean verify, evidence checks and verified JAR upload. The optional security scan was skipped. This accepts the assessment registration and existing baseline.

Current HyFloAPI owns module boundaries and mapping conventions. Historical HyFloAPI `ed68fdb1399c6e78c24909032d1cea58c8d941f8` is primary for business field dispositions. HidraAPI main `d72fc3a7e0b1b3c288e01b731b4bf0032f160410) is complementary. The three Intelligence model packages contain package declarations only. The proposed ranges T_60_01–03 were checked against 887 current Java paths, 604 historical Java paths and all eight historical SQL files, with no identifier collisions found.

Design registration modifies `docs/ROADMAP.md` only. Zero creates and deletes. Commit `docs(intelligence): register C6 data model and implementation envelope`. Implementation commit `feat(intelligence): add initial intelligence data model`.

#### Source dispositions and owner contracts

| Owner | Historical/complementary evidence and retained scope | Owner references and application gates |
|---|---|---|
| Analytics | Historical FlowAnomaly type, severity/confidence, explanation and detected time map to Insight. Model name maps to an exact analytical definition version. Reading, segment and topology context are qualified source and subject references. Legacy score scales are unresolved and require source evidence before conversion. Historical FlowForecast actual/adopted/adjusted values, accuracy, supervisor and adjustment remain Planning records. When applicable, retain a reference to the adopting plan revision. Compare Hidra dataset versions/lineage, metric definitions/runs/values, projection runs and insights. Initial scope uses a versioned common analytical definition, run, metric values and insights. Feature stores, model training and a separate readiness subsystem are deferred. | Telemetry qualifies inputs, Engineering owns topology membership, Planning owns adopted forecasts, Safety owns its source evidence, and Infra owns retained files. Analytics must resolve owner source revision and hash/quality before relying on it. An insight is advisory. |
| Risk | The C5 assessment disposition leaves legacy environmental sensitivity, corrosion index and criticality open for DM-REV with Integrity and HSE. Do not silently translate legacy values into risk ranks. Complementary Hidra RiskRegister, RiskMatrix, RiskMatrixCell, RiskAssessment, evidence, treatment and acceptance records support a small versioned register. Residual assessment preserves its predecessor. Risk records a proposal or decision rationale and retains a Workflow reference for binding decisions. | Engineering owns asset identity and revision, Safety owns incidents, defects and HSE evidence, Assets owns execution of maintenance, and Workflow owns exact approval decisions. Authorization and exact decision/target/revision resolution apply before reliance. No default industrial threshold or automatic risk acceptance. |
| Simulation | There is no accepted HyFlo C1–C5 simulation persistence slice. Hidra model/version, scenario/assumption, input snapshots, run/results, and validation findings inform the contract. Preserve independent model and scenario revisions, explicit boundary conditions, recorded runs and evidence files. A run retains its input snapshot and engine identity if execution is claimed. A validation finding is separate from a recorded result. Optimization candidates, recommendations and operator decisions are later deliveries. | Engineering owns the published topology revision and snapshot. Telemetry qualifies readings, Planning owns plan revisions, and Reference owns engineering units. Each simulation input manifest must resolve required sources, exact hashes and topology membership before later execution. Persistence adds no numerical engine, engine adapter, runner, industrial qualification or live control. |

#### Mapping and data types

- Each entity has an identity-generated Long id in `F_00`. Ordered fields begin at `F_01`. A question mark marks a nullable column. A colon gives the type of a same-owner lazy to-one association. Use restrictive named and sequential FKs to `F_00`, named sequential UKs in the shown order and no delete cascade. Use the existing immutable-field and typed owner repository conventions. Restrict evidence repositories to their narrow owner surface.
- IDs are positive Long values, except `correlationId`, which is opaque case-preserving String(160). Cross-owner IDs remain scalar. A suffix At or From/To or a window Start/End is UTC Instant. Revisions, sequence and ranks are positive int. `rowCount` is nonnegative Long. Numeric values are BigDecimal(24,9), with bounds and storage precision checked before persistence. Known confidence and severity values are normalized to [0,1]. Severity of a different scale requires explicit conversion evidence.
- Business identifiers, stable codes and contract discriminators are uppercase String(64). Titles, methodVersion, engineVersion, sourceRevisionKey, and mediaType are bounded String(160). Source revision keys, engine/method versions and correlations preserve case, and revision-key UK comparisons are case-sensitive. Content and evidence hashes are 64 lowercase SHA-256 hex characters. Narratives, summaries and scenarioPurpose are String(1000). Require nonblank supplied values. Reject negative row counts, zero/negative ranks, malformed hashes and unbounded inputs. Runtime business values such as matrix ratings, methods, metrics and study assumptions remain configurable. The technical code sets in this section constrain the data shape only.
- Target kinds for subject types are PIPELINE_SYSTEM, PIPELINE, PIPELINE_SEGMENT, TOPOLOGY_NODE, FACILITY and EQUIPMENT. Analytics source kinds include TRUSTED_TELEMETRY, PLAN_REVISION, MONITORING_EVALUATION, TOPOLOGY_REVISION and DOCUMENT_VERSION. Risk evidence kinds include INCIDENT, INTEGRITY_ASSESSMENT, HSE_CASE, TOPOLOGY_REVISION and DOCUMENT_VERSION. Simulation input kinds include TOPOLOGY_REVISION, TRUSTED_TELEMETRY, PLAN_REVISION, INTEGRITY_ASSESSMENT and DOCUMENT_VERSION. For sources with no natural revision, sourceRevisionKey identifies a retained immutable snapshot. The associated evidence file/hash is mandatory. Source kind and ID are interpreted by the owning contract, with scope, time and content verification deferred to use cases.
- Shared numeric basis fields are explicit where applicable. Pressure basis accepts ABSOLUTE, GAUGE or DIFFERENTIAL. Volume basis accepts ACTUAL or STANDARD. Reference conditions are a complete positive pair, temperature K and pressure Pa absolute, required only for STANDARD volume. Store no implicit unit or conversion. For Simulation boundary kinds PRESSURE, TEMPERATURE, MASS_FLOW and VOLUMETRIC_FLOW, require ABSOLUTE pressure basis for PRESSURE, explicit volume basis for VOLUMETRIC_FLOW and prohibit unrelated basis fields. Absolute pressure and temperature boundary values must be positive, and signed flows are allowed with sign determined by the later input contract. Reference owner verifies metric/unit dimensions and conversions during admission. This persistence slice adds no new unit master.
- `lifecycleState` is a technical record discriminator for AnalyticsRun and SimulationRun: REQUESTED, RUNNING, SUCCEEDED, FAILED or CANCELLED. REQUESTED has no start or end, RUNNING has start only, SUCCEEDED and FAILED have ordered start/end, CANCELLED has end and may have a start. Failure reason is mandatory only for FAILED. Timestamps cannot predate the request. All timestamps and owner revisions in a dependent evidence record must remain immutable. Completion transactions and operational state transitions are later use cases.

#### Model invariants and deferred controls

- **Analytics.** A dataset version has a strict observation window, valid nonnegative row count, required schema/data hashes, data file and quality summary. Capture is no earlier than the window end. A published version has publication time and actor, with publication at or after capture. Source windows lie inside the dataset window and lineage is unique per source identity/revision. Runs pin a published dataset version and immutable definition version, both available by request time. A metric value or insight requires a successful run. Keep occurrence time for observations and a detection timestamp for insights at or after run start. Unit and stated basis are preserved. Insight subject type and ID are paired, with topology revision required when a subject is present. Subject/evidence admission and Planning adoption verification remain owner gates.
- **Risk.** Matrix approval pairs actor, time and workflow with an effective interval. Assessments select a cell from a matrix version approved and effective at the assessment time. Cells have unique likelihood/consequence coordinates and rank and rating are data, independent of displayed labels. Risk subject uses the typed Engineering scope and a topology revision when the subject is topology-dependent. BASELINE begins at revision one. RESIDUAL requires a predecessor for the same register, assessment number and subject, with consecutive revision and later time. Model tests cover invalid predecessor membership and cell effective dates. Evidence links and proposed treatment follow the assessment. Decision kinds ACCEPT, REJECT or DEFER require rationale and actor, with workflow mandatory for ACCEPT/REJECT. Decision authority, matrix coverage, revision immutability under concurrent writes and residual comparability across changed methods are later transactional or engineering gates.
- **Simulation.** Model versions retain specification hash, file and topology revision. Scenario version pins the exact model version, regime STEADY or TRANSIENT, and a named purpose. Scenario assumption provenance and boundary units are mandatory. Effective time is absent for steady boundary records and mandatory for transient records. The unique sequence covers every boundary record. The nullable time key also guards duplicate transient node/quantity/time rows. Duplicate steady node/quantity pairs must be rejected by the later scenario-admission transaction. Input snapshot pins one scenario revision and a manifest hash/file. Its typed topology input must match the scenario model revision's topology ID. A complete manifest must be verified against all declared inputs and file hashes before use. Lifecycle transitions and required manifest completeness are later owner-service gates. Engine code/version are an all-or-none pair and required for RUNNING, SUCCEEDED and FAILED. A result is one immutable file/hash per successful run, recorded no earlier than run end. A validation finding verifies one result at or after its recording time. Findings use PASS, FAIL or INCONCLUSIVE and preserve method/version and evidence. A positive finding in synthetic persistence fixtures establishes neither a functioning solver nor an applicable engineering validation protocol.

#### Exact physical inventory and class diagrams

The three diagrams cover every local entity and association. The owner-contract table above supplies the cross-module relationships carried by scalar IDs.

##### analytics

| Table | Entity | Ordered fields after F_00 | Unique keys |
|---|---|---|---|
| T_60_01_01 | AnalyticsDataset | code, title, description?, createdAt, ownerOrganizationUnitId, createdByActorId | code |
| T_60_01_02 | AnalyticsDatasetVersion | revisionNumber, schemaHash, dataHash, capturedAt, windowStart, windowEnd, rowCount, qualitySummary, publishedAt?, dataFileId, createdByActorId, publishedByActorId?, analyticsDataset:AnalyticsDataset | analyticsDataset + revisionNumber |
| T_60_01_03 | AnalyticsDatasetSource | sequence, sourceKind, sourceRevisionKey, evidenceHash, observedFrom, observedTo, sourceRecordId, evidenceFileId, analyticsDatasetVersion:AnalyticsDatasetVersion | analyticsDatasetVersion + sequence; analyticsDatasetVersion + sourceKind + sourceRecordId + sourceRevisionKey |
| T_60_01_04 | AnalyticsDefinition | code, title, description?, analysisKind, createdAt, ownerOrganizationUnitId, createdByActorId | code |
| T_60_01_05 | AnalyticsDefinitionVersion | revisionNumber, methodCode, methodVersion, contentHash, createdAt, definitionFileId, createdByActorId, analyticsDefinition:AnalyticsDefinition | analyticsDefinition + revisionNumber |
| T_60_01_06 | AnalyticsRun | runNumber, lifecycleState, requestedAt, startedAt?, endedAt?, failureReason?, correlationId, requestedByActorId, analyticsDefinitionVersion:AnalyticsDefinitionVersion, analyticsDatasetVersion:AnalyticsDatasetVersion | runNumber |
| T_60_01_07 | AnalyticsMetricValue | sequence, observedAt, metricCode, numericValue, pressureBasis?, volumeBasis?, referenceTemperatureK?, referencePressurePaAbsolute?, measurementUnitId, analyticsRun:AnalyticsRun | analyticsRun + sequence |
| T_60_01_08 | AnalyticsInsight | sequence, insightTypeCode, title, explanation, severityScore?, confidenceScore?, detectedAt, limitations?, evidenceHash, subjectTypeCode?, evidenceFileId, subjectId?, topologyRevisionId?, adoptedPlanRevisionId?, analyticsRun:AnalyticsRun | analyticsRun + sequence |

```mermaid
classDiagram
direction TB
class AnalyticsDataset {
    Long id
    String code
    String title
    String description
    Instant createdAt
    Long ownerOrganizationUnitId
    Long createdByActorId
}
class AnalyticsDatasetVersion {
    Long id
    int revisionNumber
    String schemaHash
    String dataHash
    Instant capturedAt
    Instant windowStart
    Instant windowEnd
    Long rowCount
    String qualitySummary
    Instant publishedAt
    Long dataFileId
    Long createdByActorId
    Long publishedByActorId
}
class AnalyticsDatasetSource {
    Long id
    int sequence
    String sourceKind
    String sourceRevisionKey
    String evidenceHash
    Instant observedFrom
    Instant observedTo
    Long sourceRecordId
    Long evidenceFileId
}
class AnalyticsDefinition {
    Long id
    String code
    String title
    String description
    String analysisKind
    Instant createdAt
    Long ownerOrganizationUnitId
    Long createdByActorId
}
class AnalyticsDefinitionVersion {
    Long id
    int revisionNumber
    String methodCode
    String methodVersion
    String contentHash
    Instant createdAt
    Long definitionFileId
    Long createdByActorId
}
class AnalyticsRun {
    Long id
    String runNumber
    String lifecycleState
    Instant requestedAt
    Instant startedAt
    Instant endedAt
    String failureReason
    String correlationId
    Long requestedByActorId
}
class AnalyticsMetricValue {
    Long id
    int sequence
    Instant observedAt
    String metricCode
    BigDecimal numericValue
    String pressureBasis
    String volumeBasis
    BigDecimal referenceTemperatureK
    BigDecimal referencePressurePaAbsolute
    Long measurementUnitId
}
class AnalyticsInsight {
    Long id
    int sequence
    String insightTypeCode
    String title
    String explanation
    BigDecimal severityScore
    BigDecimal confidenceScore
    Instant detectedAt
    String limitations
    String evidenceHash
    String subjectTypeCode
    Long evidenceFileId
    Long subjectId
    Long topologyRevisionId
    Long adoptedPlanRevisionId
}
AnalyticsDatasetVersion "0..*" --> "1" AnalyticsDataset : analyticsDataset
AnalyticsDatasetSource "0..*" --> "1" AnalyticsDatasetVersion : analyticsDatasetVersion
AnalyticsDefinitionVersion "0..*" --> "1" AnalyticsDefinition : analyticsDefinition
AnalyticsRun "0..*" --> "1" AnalyticsDefinitionVersion : analyticsDefinitionVersion
AnalyticsRun "0..*" --> "1" AnalyticsDatasetVersion : analyticsDatasetVersion
AnalyticsMetricValue "0..*" --> "1" AnalyticsRun : analyticsRun
AnalyticsInsight "0..*" --> "1" AnalyticsRun : analyticsRun
```

##### risk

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

```mermaid
classDiagram
direction TB
class RiskRegister {
    Long id
    String code
    String title
    String description
    Instant createdAt
    Long ownerOrganizationUnitId
    Long createdByActorId
}
class RiskMatrix {
    Long id
    String code
    String title
    String description
    Instant createdAt
    Long ownerOrganizationUnitId
    Long createdByActorId
}
class RiskMatrixVersion {
    Long id
    int revisionNumber
    String methodCode
    String methodVersion
    String definitionHash
    Instant effectiveFrom
    Instant effectiveTo
    Instant approvedAt
    Long definitionFileId
    Long createdByActorId
    Long approvedByActorId
    Long workflowInstanceId
}
class RiskMatrixCell {
    Long id
    int likelihoodRank
    int consequenceRank
    String ratingCode
    int priorityRank
    String criteria
}
class RiskAssessment {
    Long id
    String assessmentNumber
    int revisionNumber
    String assessmentKind
    String subjectTypeCode
    Instant assessedAt
    String rationale
    Long subjectId
    Long topologyRevisionId
    Long assessedByActorId
}
class RiskEvidenceLink {
    Long id
    int sequence
    String sourceKind
    String sourceRevisionKey
    String evidenceHash
    Instant linkedAt
    Long sourceRecordId
    Long evidenceFileId
    Long linkedByActorId
}
class RiskTreatmentAction {
    Long id
    int sequence
    String actionSummary
    Instant proposedAt
    Instant dueAt
    Long proposedByActorId
    Long responsibleOrganizationUnitId
    Long maintenanceWorkOrderId
}
class RiskDecision {
    Long id
    int sequence
    String decisionKind
    String rationale
    Instant decidedAt
    Long decidedByActorId
    Long workflowInstanceId
}
RiskMatrixVersion "0..*" --> "1" RiskMatrix : riskMatrix
RiskMatrixCell "0..*" --> "1" RiskMatrixVersion : riskMatrixVersion
RiskAssessment "0..*" --> "1" RiskRegister : riskRegister
RiskAssessment "0..*" --> "1" RiskMatrixCell : riskMatrixCell
RiskAssessment "0..*" --> "0..1" RiskAssessment : previousRiskAssessment
RiskEvidenceLink "0..*" --> "1" RiskAssessment : riskAssessment
RiskTreatmentAction "0..*" --> "1" RiskAssessment : riskAssessment
RiskDecision "0..*" --> "1" RiskAssessment : riskAssessment
```

##### simulation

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

```mermaid
classDiagram
direction TB
class SimulationModel {
    Long id
    String code
    String title
    String description
    Instant createdAt
    Long ownerOrganizationUnitId
    Long createdByActorId
}
class SimulationModelVersion {
    Long id
    int revisionNumber
    String specificationHash
    Instant declaredAt
    Long topologyRevisionId
    Long specificationFileId
    Long declaredByActorId
}
class SimulationScenario {
    Long id
    String code
    String title
    String description
    Instant createdAt
    Long ownerOrganizationUnitId
    Long createdByActorId
}
class SimulationScenarioVersion {
    Long id
    int revisionNumber
    String regime
    String scenarioPurpose
    Instant declaredAt
}
class SimulationScenarioAssumption {
    Long id
    int sequence
    String assumptionCode
    String statement
    String justification
    Instant recordedAt
    Long recordedByActorId
    Long evidenceFileId
}
class SimulationBoundaryCondition {
    Long id
    int sequence
    String quantityCode
    BigDecimal value
    Instant effectiveAt
    String pressureBasis
    String volumeBasis
    BigDecimal referenceTemperatureK
    BigDecimal referencePressurePaAbsolute
    Long topologyNodeId
    Long measurementUnitId
}
class SimulationInputSnapshot {
    Long id
    String snapshotNumber
    String manifestHash
    Instant capturedAt
    Long manifestFileId
    Long capturedByActorId
}
class SimulationInputReference {
    Long id
    int sequence
    String sourceKind
    String sourceRevisionKey
    String evidenceHash
    Long sourceRecordId
    Long evidenceFileId
}
class SimulationRun {
    Long id
    String runNumber
    String lifecycleState
    Instant requestedAt
    Instant startedAt
    Instant endedAt
    String failureReason
    String correlationId
    String engineCode
    String engineVersion
    Long requestedByActorId
}
class SimulationResult {
    Long id
    String resultHash
    String mediaType
    Instant recordedAt
    String limitations
    Long resultFileId
    Long recordedByActorId
}
class SimulationValidationFinding {
    Long id
    int sequence
    String validationMethod
    String methodVersion
    String outcomeCode
    String explanation
    Instant verifiedAt
    String evidenceHash
    Long evidenceFileId
    Long verifiedByActorId
}
SimulationModelVersion "0..*" --> "1" SimulationModel : simulationModel
SimulationScenarioVersion "0..*" --> "1" SimulationScenario : simulationScenario
SimulationScenarioVersion "0..*" --> "1" SimulationModelVersion : simulationModelVersion
SimulationScenarioAssumption "0..*" --> "1" SimulationScenarioVersion : simulationScenarioVersion
SimulationBoundaryCondition "0..*" --> "1" SimulationScenarioVersion : simulationScenarioVersion
SimulationInputSnapshot "0..*" --> "1" SimulationScenarioVersion : simulationScenarioVersion
SimulationInputReference "0..*" --> "1" SimulationInputSnapshot : simulationInputSnapshot
SimulationRun "0..*" --> "1" SimulationInputSnapshot : simulationInputSnapshot
SimulationResult "0..1" --> "1" SimulationRun : simulationRun
SimulationValidationFinding "0..*" --> "1" SimulationResult : simulationResult
```

#### Exact implementation allowlist

Create (56):

- `src/main/java/dz/sh/hyflo/modules/intelligence/analytics/domain/model/AnalyticsDataset.java`
- `src/main/java/dz/sh/hyflo/modules/intelligence/analytics/infrastructure/persistence/repository/AnalyticsDatasetRepository.java`
- `src/main/java/dz/sh/hyflo/modules/intelligence/analytics/domain/model/AnalyticsDatasetVersion.java`
- `src/main/java/dz/sh/hyflo/modules/intelligence/analytics/infrastructure/persistence/repository/AnalyticsDatasetVersionRepository.java`
- `src/main/java/dz/sh/hyflo/modules/intelligence/analytics/domain/model/AnalyticsDatasetSource.java`
- `src/main/java/dz/sh/hyflo/modules/intelligence/analytics/infrastructure/persistence/repository/AnalyticsDatasetSourceRepository.java`
- `src/main/java/dz/sh/hyflo/modules/intelligence/analytics/domain/model/AnalyticsDefinition.java`
- `src/main/java/dz/sh/hyflo/modules/intelligence/analytics/infrastructure/persistence/repository/AnalyticsDefinitionRepository.java`
- `src/main/java/dz/sh/hyflo/modules/intelligence/analytics/domain/model/AnalyticsDefinitionVersion.java`
- `src/main/java/dz/sh/hyflo/modules/intelligence/analytics/infrastructure/persistence/repository/AnalyticsDefinitionVersionRepository.java`
- `src/main/java/dz/sh/hyflo/modules/intelligence/analytics/domain/model/AnalyticsRun.java`
- `src/main/java/dz/sh/hyflo/modules/intelligence/analytics/infrastructure/persistence/repository/AnalyticsRunRepository.java`
- `src/main/java/dz/sh/hyflo/modules/intelligence/analytics/domain/model/AnalyticsMetricValue.java`
- `src/main/java/dz/sh/hyflo/modules/intelligence/analytics/infrastructure/persistence/repository/AnalyticsMetricValueRepository.java`
- `src/main/java/dz/sh/hyflo/modules/intelligence/analytics/domain/model/AnalyticsInsight.java`
- `src/main/java/dz/sh/hyflo/modules/intelligence/analytics/infrastructure/persistence/repository/AnalyticsInsightRepository.java`
- `src/main/java/dz/sh/hyflo/modules/intelligence/risk/domain/model/RiskRegister.java`
- `src/main/java/dz/sh/hyflo/modules/intelligence/risk/infrastructure/persistence/repository/RiskRegisterRepository.java`
- `src/main/java/dz/sh/hyflo/modules/intelligence/risk/domain/model/RiskMatrix.java`
- `src/main/java/dz/sh/hyflo/modules/intelligence/risk/infrastructure/persistence/repository/RiskMatrixRepository.java`
- `src/main/java/dz/sh/hyflo/modules/intelligence/risk/domain/model/RiskMatrixVersion.java`
- `src/main/java/dz/sh/hyflo/modules/intelligence/risk/infrastructure/persistence/repository/RiskMatrixVersionRepository.java`
- `src/main/java/dz/sh/hyflo/modules/intelligence/risk/domain/model/RiskMatrixCell.java`
- `src/main/java/dz/sh/hyflo/modules/intelligence/risk/infrastructure/persistence/repository/RiskMatrixCellRepository.java`
- `src/main/java/dz/sh/hyflo/modules/intelligence/risk/domain/model/RiskAssessment.java`
- `src/main/java/dz/sh/hyflo/modules/intelligence/risk/infrastructure/persistence/repository/RiskAssessmentRepository.java`
- `src/main/java/dz/sh/hyflo/modules/intelligence/risk/domain/model/RiskEvidenceLink.java`
- `src/main/java/dz/sh/hyflo/modules/intelligence/risk/infrastructure/persistence/repository/RiskEvidenceLinkRepository.java`
- `src/main/java/dz/sh/hyflo/modules/intelligence/risk/domain/model/RiskTreatmentAction.java`
- `src/main/java/dz/sh/hyflo/modules/intelligence/risk/infrastructure/persistence/repository/RiskTreatmentActionRepository.java`
- `src/main/java/dz/sh/hyflo/modules/intelligence/risk/domain/model/RiskDecision.java`
- `src/main/java/dz/sh/hyflo/modules/intelligence/risk/infrastructure/persistence/repository/RiskDecisionRepository.java`
- `src/main/java/dz/sh/hyflo/modules/intelligence/simulation/domain/model/SimulationModel.java`
- `src/main/java/dz/sh/hyflo/modules/intelligence/simulation/infrastructure/persistence/repository/SimulationModelRepository.java`
- `src/main/java/dz/sh/hyflo/modules/intelligence/simulation/domain/model/SimulationModelVersion.java`
- `src/main/java/dz/sh/hyflo/modules/intelligence/simulation/infrastructure/persistence/repository/SimulationModelVersionRepository.java`
- `src/main/java/dz/sh/hyflo/modules/intelligence/simulation/domain/model/SimulationScenario.java`
- `src/main/java/dz/sh/hyflo/modules/intelligence/simulation/infrastructure/persistence/repository/SimulationScenarioRepository.java`
- `src/main/java/dz/sh/hyflo/modules/intelligence/simulation/domain/model/SimulationScenarioVersion.java`
- `src/main/java/dz/sh/hyflo/modules/intelligence/simulation/infrastructure/persistence/repository/SimulationScenarioVersionRepository.java`
- `src/main/java/dz/sh/hyflo/modules/intelligence/simulation/domain/model/SimulationScenarioAssumption.java`
- `src/main/java/dz/sh/hyflo/modules/intelligence/simulation/infrastructure/persistence/repository/SimulationScenarioAssumptionRepository.java`
- `src/main/java/dz/sh/hyflo/modules/intelligence/simulation/domain/model/SimulationBoundaryCondition.java`
- `src/main/java/dz/sh/hyflo/modules/intelligence/simulation/infrastructure/persistence/repository/SimulationBoundaryConditionRepository.java`
- `src/main/java/dz/sh/hyflo/modules/intelligence/simulation/domain/model/SimulationInputSnapshot.java`
- `src/main/java/dz/sh/hyflo/modules/intelligence/simulation/infrastructure/persistence/repository/SimulationInputSnapshotRepository.java`
- `src/main/java/dz/sh/hyflo/modules/intelligence/simulation/domain/model/SimulationInputReference.java`
- `src/main/java/dz/sh/hyflo/modules/intelligence/simulation/infrastructure/persistence/repository/SimulationInputReferenceRepository.java`
- `src/main/java/dz/sh/hyflo/modules/intelligence/simulation/domain/model/SimulationRun.java`
- `src/main/java/dz/sh/hyflo/modules/intelligence/simulation/infrastructure/persistence/repository/SimulationRunRepository.java`
- `src/main/java/dz/sh/hyflo/modules/intelligence/simulation/domain/model/SimulationResult.java`
- `src/main/java/dz/sh/hyflo/modules/intelligence/simulation/infrastructure/persistence/repository/SimulationResultRepository.java`
- `src/main/java/dz/sh/hyflo/modules/intelligence/simulation/domain/model/SimulationValidationFinding.java`
- `src/main/java/dz/sh/hyflo/modules/intelligence/simulation/infrastructure/persistence/repository/SimulationValidationFindingRepository.java`
- `src/test/java/dz/sh/hyflo/IntelligenceModelTest.java`
- `src/test/java/dz/sh/hyflo/IntelligencePersistenceIT.java`

Update (2):

- `docs/ARCHITECTURE.md` — record the implemented physical inventory and owner boundaries.
- `docs/ROADMAP.md` — record implementation submission and preserve acceptance evidence.

Delete: none. Total 56 creates, two updates and zero deletes. Each entity has one typed owner repository. Preserve C1–C5 mappings, tests and configuration.

#### Acceptance and review

1. Validate allowlist, Java packages, physical IDs, same-owner relationships, named constraints and no dependency changes. Model tests cover incomplete publication, invalid source, target or lifecycle shapes, lineage/window bounds, version and subject membership, risk cell effective dates and decision evidence, pressure and volume basis pairs, steady/transient timestamps, snapshot topology agreement, run lifecycle and result/validation ownership.
2. Under MySQL 8.4 Testcontainers on a fresh isolated schema, attest all 27 entity mappings and 27 typed repositories, ordered columns, nullable types, numeric precision, named UKs/FKs and repository discovery. Round-trip one complete synthetic graph per owner: dataset lineage and analytics run, matrix and decision provenance, scenario, model and snapshot inputs plus a recorded synthetic result and its validation finding. In isolated transactions show duplicate version/cell/input coordinates and dangling same-owner references are rejected. Confirm case-sensitive revision keys and preserve C1–C5 tests. Validate synthetic fixtures as storage evidence only.
3. Require exact implementation-SHA HyFloAPI Build with Java 25 Maven clean verify, executed Surefire and Failsafe suites with zero failures, errors or skips, retained verification reports/SBOM and verified JAR. No REST APIs, production data, seed, migration, numerical solver implementation or live operation is in this package.
4. DM-REV retains C1–C5 findings and adds C6 metric identity and basis semantics, catalog and correlation alignment, owner source resolution, topology/content retrievability, Risk matrix methods and residual comparability, and scenario completeness. Do not apply global changes in the C6 slice.

Next registered stage: implement the entire C6 horizontal persistence package on explicit Next after the design registration CI passes. DM-REV follows exact-SHA acceptance of C6.

### DM-C6 implementation submission — 2026-11-29

Status: IN PROGRESS — implemented the registered Intelligence persistence package and submitted for exact-SHA hosted acceptance. Registration baseline `2103d7f7455a4acde32dcbb58aca8f958503deb8`, parent `a6a6fdd1eea5c97300278a54b86ce60aead7c3e6`, tree `9abea5981c2cb4f6ec704db07136167bacab6a01`. [HyFloAPI Build #115 attempt 1](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/46245374648) passed the mandatory verify job 141291207995. The optional dependency scan was skipped.

Scope: 56 creates (27 entities, 27 typed owner repositories and two Intelligence test classes), two documentation updates, and zero deletes. Analytics contributes eight entities, Risk eight and Simulation eleven. Static checks matched ordered physical columns, types and nullability, named constraint declarations, typed repositories and the exact allowed creation paths. Source revision keys retain case-sensitive storage. Cross-owner links retain scalar IDs and hashes with validation by their owners reserved for application use cases.

Focused local compilation of all new source and tests used Eclipse Compiler, Java 21 and the pinned repository dependency versions. All four Intelligence model tests passed in JUnit. Hosted Java 25 Maven clean verify and real MySQL 8.4 integration execution remain the acceptance gate. The Simulation model stores scenarios and recorded evidence. Solver execution, source admission, engineering validation and actual decisions require separately authorized workflows. DM-REV remains the next registered stage after C6 acceptance.

### DM-C6 acceptance — 2026-11-29

Status: COMPLETED for the registered horizontal Intelligence persistence scope. Implementation SHA `0ab8ae3d81057b155b940457c90d463b1d9189e4`, parent `2103d7f7455a4acde32dcbb58aca8f958503deb8`, tree `7f51b4c53912405ddd90ca9e194e0564cbf68494`. [HyFloAPI Build #116 attempt 1](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/46246652274) completed successfully. Verify job 141295205870 passed Java 25, Maven clean verify, required test and SBOM checks, and verified JAR upload. The retained verification archive matched the published SHA-256. Surefire executed 37 unit tests including four Intelligence model tests, and Failsafe executed 51 MySQL 8.4 integration tests including four Intelligence persistence tests. Both suites had zero failures, errors or skips. The optional security scan was skipped.

Scope: 56 creates, two documentation updates, and zero deletes. HyFloAPI has 224 business entities across C1–C6. Acceptance covers initial persistence with synthetic data. Cross-owner qualification, numerical execution and operational authority remain governed by their registered application and engineering gates.

Acceptance registration scope: update `docs/ROADMAP.md` only. Zero creates and deletes. Commit `docs(intelligence): record C6 persistence acceptance`. DM-REV is eligible for explicit Next.

### DM-REV reconciliation task proposals — 2026-11-29

Status: PLANNED. The owner requested a discussion after Build #117 and a roadmap task set consolidating its findings. Review and follow-on corrections require explicit owner selection. Baseline `809470cb47c3f7f9839c363df8bb1d18714b43a9`, parent `0ab8ae3d81057b155b940457c90d463b1d9189e4`, tree `955836f0790532a969d7ab40c606254ecbec399f`. [HyFloAPI Build #117](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/46247801913) passed on the baseline. All six circles are accepted for initial persistence with synthetic data. Current HyFloAPI is authoritative for implemented behavior. Historical HyFloAPI is the primary business-schema reference. HidraAPI is complementary.

This registration updates `docs/ROADMAP.md` only, with zero creates and deletes. Commit `docs(roadmap): register DM-REV reconciliation task proposals`. These are planning identifiers. Before a correction is executable, register the approved disposition, exact paths to create/update/delete, commit message, compatibility implications and acceptance tests.

| Task ID | Dependency | Circle(s) | Priority | Status | Review issues |
|---|---|---|---|---|---|
| DM-REV-01 | C1–C6 acceptance and explicit owner selection | C1–C6 | P0 | In progress — CI pending | Decisions on 1–26 |
| DM-REV-02 | DM-REV-01 | C1, C3–C6 | P0 | Proposed | 1–5 |
| DM-REV-03 | DM-REV-01 and applicable DM-REV-02 catalog and target decisions | C1–C6 | P0 | Proposed | 6–8, 13 |
| DM-REV-04 | DM-REV-01 and applicable DM-REV-03 reference rules | C1–C5 | P1 | Proposed | 9–12 |
| DM-REV-05 | DM-REV-01 and applicable DM-REV-02/03 contracts | C3–C6 | P1 | Proposed | 15–18 |
| DM-REV-06 | DM-REV-01 and applicable DM-REV-02/03 measurement and reference contracts | C2–C6 | P0 | Proposed | 19–23 |
| DM-REV-07 | DM-REV-01 and applicable DM-REV-06 evidence and decision rules | C3, C5, C6 | P1 | Proposed | 24–26 |
| DM-REV-08 | Decisions recorded and evidence available for all selected corrections | C1–C6 | P1 | Proposed | 14 and final verification of 1–26 |

#### DM-REV-01 — Record cross-circle design decisions

Update the roadmap with evidence, accountable owner, affected consumers, decision and disposition for each of the 26 findings. Distinguish schema corrections, owner-contract validation, retained evidence and deferred work. Draw proposed class diagrams for each affected circle at the close of its discussion and show cross-owner relationships. Register the exact implementation scope for the first approved correction. This task is documentation-only.

Acceptance: all findings have a reasoned disposition or a precise unresolved owner decision. No correction begins without an explicitly selected, executable scope.

#### DM-REV-02 — Unify measurement and shared catalogs

1. Keep MeasurementDomain, MeasurementUnit and MeasurementMetric distinct for quantity kind, unit and operational meaning.
2. Move MeasurementMetric to Reference if approved, preserving identity. Replace equivalent free metric codes with shared IDs. Keep Simulation boundary quantity codes and document their mappings.
3. Enforce numeric metric–unit compatibility. Preserve original value, unit and basis. Define pressure and volume basis, standard reference conditions and explicit conversions such as bar/Pa.
4. Move OperationType to Reference if its meaning is shared by Telemetry and Planning. Review other shared catalogs individually. Workflow, access, asset and Safety/Risk classifications with owner-specific rules stay with their owners.
5. Define one Engineering target-kind vocabulary. Engineering resolves targets and revision membership. Each consumer declares the kinds it supports.

Acceptance: one authoritative owner per shared definition, explicit compatibility disposition before moving catalogs, and tests for equal bar/Pa meaning, incompatible units, missing basis or conditions, and unsupported target kinds.

#### DM-REV-03 — Normalize internal references and integrity

6. Preserve the 224 audited Long PKs. Review the 12 declared primitive long references and embedded references. Use boxed Long for true internal reference fields where approved, preserving requiredness.
7. Classify String IDs as trace, external or internal. Clarify NotificationRequest.sourceEventId as a typed internal reference or opaque sourceEventKey. Align correlation format and length while preserving trace continuity.
8. Inventory each cross-owner reference by target, owner, optionality and deletion rule. Use named restrictive database FKs for approved stable single-target links and typed owner resolution for polymorphic links.
13. Define the exact Analytics source a ForecastSeries may cite. Pin its run or revision. Planning owns forecast adoption and adjustment. Monitoring owns observed deviations.

Acceptance: the reference matrix identifies FKs and owner validation separately. Test dangling reference rejection, wrong polymorphic kind, requiredness and exact forecast source. Preserve module boundaries.

#### DM-REV-04 — Resolve copies and preserve evidence

9. Make EquipmentModel authoritative for linked model facts. Retain a separate equipment model marking or fallback only with distinct semantics.
10. Validate pipeline membership for segment-level supply. Preserve whole-pipeline supply and distinguish supplier from manufacturer.
11. Derive identical trusted values from immutable raw telemetry where retention permits. Keep a separate qualified snapshot for an approved transformation or retention requirement, with decision provenance.
12. Retain audit snapshots and meaningful revision, hash and external references. Distinguish a report export filename from the file's original name. Remove redundant live copies where both fields represent the same fact.

Acceptance: one authority per live fact and documented reasons for snapshots. Cover conflicting equipment facts, invalid supplier membership and historical evidence readback.

#### DM-REV-05 — Verify generic topology, assets and products

15. Prove two different synthetic topologies and equipment configurations use the same models without GZ2 or SC1 code branches.
16. Separate physical containment from processing, feed and service. Add a typed facility link only for an approved business need.
17. Keep shared Product identity and prove gas and liquid portability. Select effective-dated assignments, batch or composition and property revisions only with a demonstrated requirement.
18. Record ownership and deferral for typed-node details, surveys and installed-unit characteristics, condition history, maintenance plans, spares and performance curves.

Acceptance: two configurable synthetic networks and gas/liquid products, with no site or commodity literals driving entity behavior. Document cardinality and lifecycle for any added relationship.

#### DM-REV-06 — Pin evidence, qualification and approval

19. Resolve exact topology and source revisions with retained files and hashes. Verify subject membership. Apply this to Analytics lineage, report inputs and retained results.
20. Require Telemetry owner qualification for intended use. Reject missing, rejected, mismatched or ineligible evidence.
21. Bind Workflow decisions to exact target type, record ID, revision, authorized actor and outcome. Cover Engineering and Planning publication, Safety decisions and binding Risk decisions.
22. Define owning contracts and transactions for plan and nomination eligibility, custody corrections and permitted source links. Pin custody conversion method, basis and evidence. Keep report execution separate.
23. Define Simulation input completeness, topology and basis checks. Reject duplicate steady boundaries and invalid transient timing. Preserve scenario, inputs, run, result and validation provenance separately. Numerical execution remains deferred.

Acceptance: synthetic evidence traces to exact source and authorized decision. Cover wrong revision, hash, topology membership, qualification, workflow target and incomplete scenario. Register affected owner-service tests before implementation.

#### DM-REV-07 — Resolve historical Safety and Risk semantics

24. Assign environmental sensitivity, corrosion index and criticality by business meaning. Proposed owners are HSE for environmental exposure, Integrity for condition and corrosion evidence, and Risk for method-derived criticality. Preserve original source, scale and date.
25. Preserve historical impact values and uncertainty. Attach unit and basis only when source evidence supports them. Exclude unqualified values from quantitative comparison.
26. Pin matrix, cell, method and predecessor for baseline and residual risk. Compare compatible methods or an explicit documented mapping. Present incompatible assessments separately.

Acceptance: source, owner and units or scale are documented where supported. Test handling of unknown units and incompatible risk methods.

#### DM-REV-08 — Reconcile documentation and verify closure

14. Correct the known C4/C5 correlation type discrepancies in diagrams. Reconcile class diagrams and inventories with actual types, optionality, cardinality, keys and owner references.

Acceptance: all 26 decisions trace to current evidence, with synthetic MySQL and exact-SHA CI evidence for selected corrections. Deferred work retains an owner and rationale. Record remaining gates for vertical development. This registration authorizes no solver, production migration, release or deployment.

### DM-REV-01 cross-circle design decision record — 2026-11-29

Status: IN PROGRESS — documentation submitted for exact-SHA hosted acceptance. Owner selected DM-REV-01. Baseline `30fe97c93ee71c0dfcc31509744ff66c53909711`, parent `809470cb47c3f7f9839c363df8bb1d18714b43a9`, tree `949077762a22282e1b7d138c75884ec6b3dba030`. [HyFloAPI Build #118 attempt 1](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/46251223787) passed mandatory verify. Optional security scan skipped. C1–C6 persistence acceptance remains the baseline.

Scope: update `docs/ROADMAP.md` only. Zero creates and deletes. Commit `docs(roadmap): record DM-REV cross-circle design decisions`. The dispositions below are technical proposals supported by the audited baseline. Statements requiring owner decisions remain pending. The diagrams show affected relationships. Dashed links denote proposed or logical evidence references.

#### Decision register

| Issue | Accountable owner | Affected consumers | Disposition | Decision or unresolved question | Baseline evidence |
|---|---|---|---|---|---|
| 1 | Reference | Telemetry, Integrity, Monitoring, Planning, Custody, Analytics, Simulation | Design decision | Keep MeasurementDomain, MeasurementUnit and MeasurementMetric distinct. A domain supplies a quantity kind, a unit represents a value, and a metric describes an observation or comparison. A point or subject supplies location. | Architecture reference and Telemetry mappings |
| 2 | Reference, with Telemetry as current owner | Telemetry, Integrity, Monitoring, Planning, Custody, Analytics | Schema proposal requiring approval | Move MeasurementMetric with its identity and immutable code. Replace metricCode with measurementMetricId only where an approved mapping proves equivalent meaning. Scope-generic Simulation boundary quantity codes keep their technical role and use an explicit mapping where needed. | T_40_01_07, DefectMeasurement, five metricCode consumers |
| 3 | Reference for dimensions and fixed conversion rules, each consuming owner for use | Telemetry, Monitoring, Planning, Custody, Analytics, Simulation | Owner validation and contract | Preserve original value/unit/basis. Require compatible domains and a complete standard reference-condition pair. Use Pa absolute and K in the proposed shared calculation contract. Convert fixed bar/Pa units at the consumer boundary. Change gauge/absolute or actual/standard basis only with qualified inputs. Preserve historical representations and do not silently reinterpret values. | TrustedTelemetryReading and AnalyticsMetricValue reference fields |
| 4 | Reference, with Telemetry as current owner | Telemetry, Planning | Schema proposal requiring approval | Move OperationType where existing Planning references mean the same thing. Preserve current IDs and codes. Leave owner-specific classifications and permissions with their owners. Admit additional shared catalogs only when ownership, meaning and lifecycle match. | T_40_01_06 and ForecastSeries.operationTypeId |
| 5 | Engineering | Alarm, Incident, HSE, Risk, Analytics and other users of Engineering subjects | Owner validation and contract | One published Engineering target-kind vocabulary. Each consumer retains its permitted kinds. Engineering validates target identity and exact revision membership. Preserve existing accepted kinds and their meaning. | Repeated engineering target predicates in Safety and Intelligence |
| 6 | Each declaring module | All circles | Mapping proposal requiring approval | Preserve all 224 Long primary keys. Normalize genuine primitive internal references to boxed Long in the approved set, including embedded fields if applicable. Preserve NOT NULL, positive-value guards and optionality. Keep opaque identifiers separate. | Source audit: 224 PKs, 12 directly declared primitive reference fields |
| 7 | Coordination, with Platform/Identity and source owners | Workflow, Audit, Notification, Integration, Operation, Safety, Intelligence | Contract and one unresolved decision | Keep correlation, manifest and external message keys opaque. Propose a shared maximum 160 characters for new cross-circle trace keys after checking compatibility. Existing evidence stays byte-exact. Inspect actual notification producers before deciding whether sourceEventId is an internal typed reference or an opaque sourceEventKey. | NotificationRequest and differing correlation column lengths |
| 8 | Every reference target owner, with the referencing owner | All circles | Schema and owner validation | Classify targets by kind, owner, nullability and deletion policy. Select named restrictive physical FKs for stable single-owner relationships with a compatible lifecycle. Use typed owner resolution for polymorphic links. Preserve scalar cross-owner IDs and existing constraints. | 272 named mapped join columns, scalar references and User/Employee DB constraint |
| 9 | Assets | Engineering and equipment consumers | Schema proposal requiring approval | EquipmentModel is the default authority for model number, manufacturer and type when linked. Exception: explicitly named as-marked identity or documented fallback for unidentified equipment. Require owner agreement on that exception before dropping any equipment field. | Equipment validation and EquipmentModel fields |
| 10 | Topology, with Party owning supplier identity | Engineering and supply history users | Retain relationship and validate | Keep pipeline-level supply and optional segment detail. The segment's owning pipeline governs membership. Preserve the existing mismatch rejection and distinct supplier/manufacturer roles. | PipelineSupplier constructor and two local links |
| 11 | Telemetry | Monitoring, Custody, Safety, Analytics and Simulation | Retention decision required | Prefer deriving unchanged trusted payload fields from immutable raw evidence. Keep the qualified snapshot where approved retention or transformation requires it. Decide raw-read availability and qualified-value retention before removing any fields. Preserve qualification and attribution evidence. | TrustedTelemetryReading enforces equality to the raw payload |
| 12 | Audit and Identity for events, Reporting and Infra for files | Evidence readers and report consumers | Retain historical evidence; contract clarification | Preserve actor/role/group snapshots, content hashes and revision references. Clarify report fileName as export name versus Infra originalName. Keep a distinct export name, otherwise derive it from File. | AuditEvent, RoleDefinitionEvent, GroupDefinitionEvent and ReportOutputArtifact |
| 13 | Analytics and Planning | Planning, Monitoring | Exact source decision required | Planning retains adoption and adjustment, and Monitoring retains observed deviations. Choose a typed Analytics source contract carrying the exact artifact and run or revision. Confirm approved producer semantics before replacing ForecastSeries.analyticsResultId. | ForecastSeries.analyticsResultId and versioned Analytics outputs |
| 14 | Each circle owner | All circles and documentation readers | Documentation correction | Update affected diagrams from actual nullable types, named keys, cardinalities and references. Include the C4/C5 correlation String(160) diagram discrepancies. Keep accepted physical mappings as evidence. | C4 and C5 design and implementation submissions |
| 15 | Topology and Assets | Operation, Safety and Intelligence | Regression proof | Retain generic asset and topology configuration. Add evidence using two different synthetic network structures and equipment configurations. Site labels remain fixture data. | Production entity scan and GZ2 test fixture |
| 16 | Topology and Assets | Facility, Product and operational planning users | Separate use-case decision | Keep physical containment in parentFacility. Register a separate typed process, feed or service link only after a real relationship and its lifecycle have been confirmed. | C3 processing-plant and production-field disposition |
| 17 | Reference for product identity; Topology/Operation for assignments | Custody, Analytics and Simulation | Regression proof and optional extensions | Keep Product as shared identity, prove gas and liquid portability, and leave effective-dated assignment, batching, composition, and property revisions to selected needs. Existing single product links retain their current semantics. | Product, Pipeline and PipelineSystem mappings |
| 18 | Engineering and Assets | Integrity, Safety and Simulation | Deferred by use case | Retain generic facilities and configurable attributes. Record typed nodes, survey/installed-unit characteristics, condition history, maintenance plans, spares and performance curves for targeted future design when required. | C3 recorded deferrals |
| 19 | Topology and Infra, with each source owner | Safety, Analytics, Reporting, Simulation | Owner validation and contract | Resolve exact owner record and published revision, retrieve snapshot/file, verify content hash and subject membership. Pin the source lineage and keep retrieval failure explicit. | TopologyRevision snapshotFileId and evidence references |
| 20 | Telemetry | Monitoring, Custody, Alarm, Leak Detection, Analytics, Simulation | Owner validation | Check the relevant persisted assessment authorizes the intended purpose and belongs to the reading and scope. Reject missing, rejected, mismatched or ineligible evidence. | TrustedTelemetryReading and TelemetryQualityAssessment |
| 21 | Workflow and authorizing business owner | Topology, Planning, Safety and Risk | Owner validation | Verify target kind, ID, exact revision, decision and actor authority within the relevant owner transaction. Retain independent approvals where required. A generic Workflow instance ID supplies a lookup key. | WorkflowInstance target revision and publication/approval fields |
| 22 | Planning, Custody and each source owner | Operation and its authorized consumers | Owner transactions; execution deferred | Enforce cross-row eligibility and completeness in owning transactions. Custody conversion requires method, basis and source evidence. Report execution and other workflow execution remain separate selections. | C4 deferred admission, conversion and workflow checks |
| 23 | Simulation, with Engineering and Telemetry as source owners | Analytics, Planning and later engine adapters | Owner validation; computation deferred | Check complete manifest, revision membership, qualification and measurement basis. Reject duplicate steady node/quantity pairs and invalid transient timing during admission. Keep scenario version, input, run, result and validation evidence separately traceable. | C6 SimulationInputSnapshot, SimulationBoundaryCondition and evidence classes |
| 24 | Integrity, HSE and Risk by fact meaning | Engineering, Safety and Risk | Historical classification decision | Route observed corrosion to Integrity, environmental exposure to HSE where applicable, and method-derived criticality to Risk. Keep unresolved legacy meanings and source scales in evidence pending owner confirmation. | C3/C5 environmental sensitivity, corrosion index and criticality dispositions |
| 25 | Incident/Safety evidence owner | Risk and Analytics | Retain unqualified history and validate use | Keep source values and uncertainty. Assign units and basis only with evidence. Block quantitative comparisons until the value is qualified. | C5 historical impact-unit disposition |
| 26 | Risk | Safety and authorized risk consumers | Owner validation and contract | Pin matrix, cell, method revision and predecessor. Allow direct comparison when semantics match or an approved mapping establishes comparability. Preserve both results separately otherwise. | C6 RiskMatrixVersion, RiskMatrixCell and residual assessments |

#### Proposed class diagrams by circle

##### C1

Proposed Reference catalog relationships after ownership approval.

```mermaid
classDiagram
direction TB
class MeasurementDomain
class MeasurementUnit
class MeasurementMetric
class OperationType
MeasurementDomain "1" <-- "0..*" MeasurementUnit : domain
MeasurementDomain "0..1" <-- "0..*" MeasurementMetric : numeric metric domain
```

##### C2

Workflow binds authorized actions to exact targets.

```mermaid
classDiagram
direction TB
class WorkflowDefinition
class WorkflowInstance
class WorkflowStateHistory
class NotificationRequest
class AuditEvent
WorkflowDefinition "1" <-- "0..*" WorkflowInstance : pinned definition
WorkflowInstance "1" <-- "0..*" WorkflowStateHistory : accountable event
NotificationRequest ..> WorkflowStateHistory : proposed typed source when applicable
AuditEvent ..> WorkflowInstance : typed target when applicable
```

##### C3

Engineering ownership and authoritative linked equipment facts. A distinct process link awaits confirmation.

```mermaid
classDiagram
direction TB
class Pipeline
class PipelineSegment
class PipelineSupplier
class Equipment
class EquipmentModel
class Facility
Pipeline "1" <-- "0..*" PipelineSegment : parent pipeline
Pipeline "1" <-- "0..*" PipelineSupplier : supply scope
PipelineSegment "0..1" <-- "0..*" PipelineSupplier : segment detail
EquipmentModel "0..1" <-- "0..*" Equipment : linked model facts
Facility "0..1" <-- "0..*" Facility : containment
```

##### C4

Retain raw and qualification provenance. Qualified payload retention and Analytics adoption rules await confirmation.

```mermaid
classDiagram
direction TB
class TelemetryReading
class TelemetryQualityAssessment
class TrustedTelemetryReading
class ForecastSeries
class PlanRevision
TelemetryReading "1" <-- "0..*" TelemetryQualityAssessment : source reading
TelemetryReading "1" <-- "0..*" TrustedTelemetryReading : immutable source
TelemetryQualityAssessment "1" <-- "0..1" TrustedTelemetryReading : recorded assessment
PlanRevision ..> ForecastSeries : proposed adoption provenance where required
```

##### C5

Module-owned Safety facts and explicit escalation links.

```mermaid
classDiagram
direction TB
class Alarm
class Incident
class DefectMeasurement
class PipelineDefect
class HseCase
Alarm ..> Incident : explicit escalation provenance
DefectMeasurement "0..*" --> "1" PipelineDefect : observed defect
HseCase ..> Incident : scoped incident evidence
```

##### C6

Versioned Risk and Simulation evidence.

```mermaid
classDiagram
direction TB
class RiskMatrixVersion
class RiskMatrixCell
class RiskAssessment
class RiskDecision
class SimulationScenarioVersion
class SimulationInputSnapshot
class SimulationRun
class SimulationResult
class SimulationValidationFinding
RiskMatrixVersion "1" <-- "0..*" RiskMatrixCell : versioned cell
RiskMatrixCell "1" <-- "0..*" RiskAssessment : assessed cell
RiskAssessment "1" <-- "0..*" RiskDecision : recorded rationale
RiskAssessment "0..1" <-- "0..*" RiskAssessment : predecessor
SimulationScenarioVersion "1" <-- "0..*" SimulationInputSnapshot : scenario revision
SimulationInputSnapshot "1" <-- "0..*" SimulationRun : pinned manifest
SimulationRun "1" <-- "0..1" SimulationResult : recorded result
SimulationResult "1" <-- "0..*" SimulationValidationFinding : result evidence
```

##### Cross-owner evidence and shared vocabulary

```mermaid
flowchart TB
  Reference["Reference catalogs"] --> Telemetry["Telemetry records"]
  Reference --> Analytics["Analytics datasets and runs"]
  Reference --> Scenario["Simulation scenarios and manifests"]
  Engineering["Engineering topology revision"] --> Safety["Safety records"]
  Engineering --> Scenario
  Telemetry --> Safety
  Telemetry --> Analytics
  Telemetry --> Scenario
  Analytics --> Planning["Planning adoption"]
  Safety --> Risk["Risk assessments"]
  Workflow["Workflow decisions"] --> Risk
  Workflow --> Safety
  Workflow --> Planning
  Infra["Infra files and hashes"] --> Analytics
  Infra --> Scenario
```

Arrows show the source owner and consuming owner. Cross-owner scalar references resolve through published owner contracts. Workflow checks qualify the actor, target and exact revision.

#### First proposed correction envelope

Candidate: DM-REV-02, measurement and shared catalogs. Proposed commit `feat(reference): reconcile shared measurement and operation catalogs`. Before selection, confirm Reference ownership of MeasurementMetric and OperationType, approve source-to-metric equivalences and the unit/basis contract, and confirm publication of the shared Engineering target-kind vocabulary. No correction has owner approval yet. Record existing-row compatibility before replacing codes. Proposed approach preserves existing catalog IDs, codes and physical T_40_01_06 and T_40_01_07 table identifiers, documenting their new owner. A consumer code with no unique approved equivalent retains its current meaning pending resolution. Keep legacy representations available where needed for history. Runtime configuration covers shared metric and operation catalog rows. Unit physics, stable IDs, and per-consumer target eligibility remain enforced constraints.

Candidate creates:

- `src/main/java/dz/sh/hyflo/modules/foundation/reference/domain/model/MeasurementMetric.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/reference/infrastructure/persistence/repository/MeasurementMetricRepository.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/reference/domain/model/OperationType.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/reference/infrastructure/persistence/repository/OperationTypeRepository.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/reference/application/service/MeasurementReferenceService.java`
- `src/main/java/dz/sh/hyflo/modules/engineering/topology/application/contract/EngineeringTargetKind.java`
- `src/test/java/dz/sh/hyflo/MeasurementReferenceTest.java`

Candidate updates:

- `src/main/java/dz/sh/hyflo/modules/intelligence/analytics/domain/model/AnalyticsMetricValue.java`
- `src/main/java/dz/sh/hyflo/modules/operation/custody/domain/model/CustodyMeasurementSnapshot.java`
- `src/main/java/dz/sh/hyflo/modules/operation/custody/domain/model/CustodyQualitySample.java`
- `src/main/java/dz/sh/hyflo/modules/operation/monitoring/domain/model/MonitoringRule.java`
- `src/main/java/dz/sh/hyflo/modules/operation/planning/domain/model/PlanTarget.java`
- `src/main/java/dz/sh/hyflo/modules/operation/telemetry/domain/model/TelemetryPoint.java`
- `src/main/java/dz/sh/hyflo/modules/operation/telemetry/domain/model/TelemetryReading.java`
- `src/main/java/dz/sh/hyflo/modules/operation/planning/domain/model/ForecastSeries.java`
- `src/main/java/dz/sh/hyflo/modules/safety/integrity/domain/model/DefectMeasurement.java`
- `src/main/java/dz/sh/hyflo/modules/intelligence/simulation/domain/model/SimulationBoundaryCondition.java`
- `src/main/java/dz/sh/hyflo/modules/intelligence/analytics/domain/model/AnalyticsInsight.java`
- `src/main/java/dz/sh/hyflo/modules/intelligence/risk/domain/model/RiskAssessment.java`
- `src/main/java/dz/sh/hyflo/modules/safety/alarm/domain/model/Alarm.java`
- `src/main/java/dz/sh/hyflo/modules/safety/hse/domain/model/HseCase.java`
- `src/main/java/dz/sh/hyflo/modules/safety/hse/domain/model/PermitToWork.java`
- `src/main/java/dz/sh/hyflo/modules/safety/incident/domain/model/Incident.java`
- `src/main/java/dz/sh/hyflo/modules/safety/incident/domain/model/IncidentImpact.java`
- `src/test/java/dz/sh/hyflo/HyFloApiIT.java`
- `src/test/java/dz/sh/hyflo/OperationModelTest.java`
- `src/test/java/dz/sh/hyflo/OperationPersistenceIT.java`
- `src/test/java/dz/sh/hyflo/SafetyModelTest.java`
- `src/test/java/dz/sh/hyflo/SafetyPersistenceIT.java`
- `src/test/java/dz/sh/hyflo/IntelligenceModelTest.java`
- `src/test/java/dz/sh/hyflo/IntelligencePersistenceIT.java`
- `docs/ARCHITECTURE.md`
- `docs/MODULES.md`
- `docs/ROADMAP.md`

Candidate deletes after moves:

- `src/main/java/dz/sh/hyflo/modules/operation/telemetry/domain/model/MeasurementMetric.java`
- `src/main/java/dz/sh/hyflo/modules/operation/telemetry/infrastructure/persistence/repository/MeasurementMetricRepository.java`
- `src/main/java/dz/sh/hyflo/modules/operation/telemetry/domain/model/OperationType.java`
- `src/main/java/dz/sh/hyflo/modules/operation/telemetry/infrastructure/persistence/repository/OperationTypeRepository.java`

Acceptance proposal: one Reference-owned definition per shared metric and operation type, identity preserved, consumer IDs matched against approved meaning, supported unit/basis conversions preserve original evidence, wrong domains and incomplete basis reject, and the Engineering vocabulary preserves each module's current eligibility subset. Use existing Reference, Operation, Safety and Intelligence model/MySQL fixtures and focused measurement cases. Verify named keys, FK compatibility and preserved physical identifiers on synthetic MySQL 8.4, followed by exact-SHA Java 25 Maven clean verify. Cross-owner FK rollout remains DM-REV-03. Defer operational admission workflows, seeds, production migration, solver and deployment.

Remaining decisions for later tasks: notification source-event semantics, exact ForecastSeries source, equipment identity fallback, qualified telemetry retention, report export naming, need for a facility process link, and unresolved historical field meanings. DM-REV-02 remains the next proposed correction after DM-REV-01 acceptance and owner approval of its envelope.


### DM-REV-01 acceptance and DM-REV-02 preflight — 2026-11-29

DM-REV-01: COMPLETED for the registered documentation/design decision record. Implementation SHA `f44029c6872b8cd2ffe3d059a3cb34aadee0dd60`, parent `30fe97c93ee71c0dfcc31509744ff66c53909711`, tree `1c529a4789b373575bf686eea57982861fbc6180`. [HyFloAPI Build #119](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/46254600446) completed successfully on that exact SHA; mandatory verify, Java 25 Maven clean verify, required test/SBOM evidence checks and verified JAR upload succeeded. Optional dependency scan skipped. No raw test-count claim is made here. This accepts the decision record, not the unresolved design proposals as implemented changes.

DM-REV-02: BLOCKED for implementation — explicitly requested by the owner (Next DM-REV-02); predecessor CI accepted. The first proposed correction envelope above is not yet an approved executable envelope. The following source-backed preflight narrows the outstanding decisions. The owner need not supply live plant data or runtime catalog rows.

| Concern | Verified source at the baseline | Recommended disposition (not implemented) |
|---|---|---|
| Measurement identity | Reference MeasurementDomain T_10_03_08 and MeasurementUnit T_10_03_03 already exist; Telemetry MeasurementMetric T_40_01_07 carries a nullable scalar measurementDomainId. | Approve Reference as owner of MeasurementMetric, preserve its ID/code/table, and use a nullable same-owner association to MeasurementDomain with an explicit named FK. Numeric metrics require a domain and nonnumeric metrics must not pretend to have a physical unit. |
| Operation identity | Telemetry OperationType T_40_01_06 is a local association on TelemetryReading; Planning ForecastSeries has a nullable scalar operationTypeId. | Approve Reference ownership with original table/ID/code preserved; retain optionality of Planning reference and confirm equivalent operation semantics; no duplicate operation catalog. |
| Existing relationship integrity | TelemetryPoint has a mandatory named FK to MeasurementMetric, and TelemetryReading has a JPA association to OperationType. Moving their classes across module boundaries changes local associations to cross-owner scalar references under AGENTS.md. | Do not silently lose existing physical FK guarantees. Explicitly authorize a bounded exception to the DM-REV-03 sequencing for preserving these existing named restrictive FKs, or register an equivalent tested mechanism before implementation. Do not introduce cross-module JPA imports. Recheck every dependent getter, constraint and fixture. |
| Metric identities | AnalyticsMetricValue, CustodyMeasurementSnapshot, CustodyQualitySample, MonitoringRule and PlanTarget use free metricCode; DefectMeasurement already uses measurementMetricId. Operation tests use unrelated SYNTHETIC_* labels, not authoritative mappings. | Approve explicit owner-validated metric ID mappings for equivalent meanings only. Keep unqualified legacy codes where no equivalence is established, with no inferred mapping from names or unit alone. Actual business catalog rows and mappings remain runtime configuration, not owner-supplied plant prerequisites. |
| Unit/basis | MeasurementUnit explicitly has no conversion semantics. TelemetryReading and PlanTarget use referencePressureBarAbsolute; CustodyMeasurementSnapshot also uses bar; AnalyticsMetricValue and SimulationBoundaryCondition use Pa. Existing basis checks are not unit-domain resolution. | Approve domain-compatible numeric measurements and a Pa absolute/K calculation contract without changing original stored values/basis. Fixed bar/Pa scale conversion only; no gauge/absolute or actual/standard conversion without qualified inputs. Preserve optionality of nonnumeric and historical evidence. Define supported unit identities/conversion metadata and fail closed on unsupported conversion. |
| Engineering target kinds | Alarm, Incident, IncidentImpact, HseCase, PermitToWork, RiskAssessment and AnalyticsInsight each check the six existing codes PIPELINE_SYSTEM, PIPELINE, PIPELINE_SEGMENT, TOPOLOGY_NODE, FACILITY, EQUIPMENT; RiskAssessment has additional revision requirements. | Approve one Engineering-owned published vocabulary with consumer-specific eligibility unchanged. The candidate application/contract class must not become a foreign application dependency from domain models contrary to AGENTS.md. Use an approved owner application boundary and preserve local invariant checks until an explicit compatible shared-contract arrangement is registered. Exact owner/revision resolution remains a later selected gate. |

The earlier candidate paths and commit message remain proposals; no implementation allowlist has been silently expanded. Before implementation, confirm the above shared ownership and semantic contracts, preservation mechanism for existing named Telemetry FKs and the compatible publication boundary for Engineering target kinds. Register the exact final create/update/delete paths and acceptance, including all impacted model/fixture references, wrong domain, missing basis/conditions, equal bar/Pa, rejected unsupported targets, named FK preservation and fresh MySQL 8.4 validation. No seed rows, production migration, solver, new REST operations or deployment.

This acceptance/preflight changes only `docs/ROADMAP.md` (0 creates, 1 update, 0 deletes), appending to the existing historical record. Commit: `docs(roadmap): record DM-REV-01 acceptance and DM-REV-02 preflight`. Source inspection and append-only/path checks are the local evidence for this documentation submission; no new local Java/MySQL execution is claimed. Mandatory HyFloAPI Build on the resulting SHA remains pending. Stop after CI creation/start; do not select DM-REV-03.


### DM-REV-02 consolidated owner approval and implementation registration — 2026-11-29

Status: IN PROGRESS — owner approved D01–D09 and explicitly selected Next. This single approval/registration commit removes the design-approval blocker in the preceding preflight. No second approval is needed. Baseline `d43aac4451351ce9ce48c47f4c70b287a5a3cae9`, parent `f44029c6872b8cd2ffe3d059a3cb34aadee0dd60`, tree `58eaa159ed578db6f6439d7cf21bffddeb078021`. [HyFloAPI Build #120](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/46255783871) completed successfully on the baseline, including required verification; optional scan skipped. This is not implementation acceptance.

**Approved design.** Reference owns MeasurementDomain, MeasurementUnit, MeasurementMetric and OperationType. D04 expressly supersedes the proposed retention of old table names: OperationType moves from T_40_01_06 to T_10_03_11, MeasurementMetric from T_40_01_07 to T_10_03_12. Product T_10_03_09 and Alloy T_10_03_10 are occupied and unchanged. Keep stable code/Long identity semantics, not a claim of preserved row IDs across a new empty schema. No duplicate old-table mappings. Renumber affected constraints/columns where needed; keep other entity tables unchanged (including gaps in the Telemetry table sequence resulting from the move). Use only a new disposable schema; no in-place rename/backfill, migration, or production reset. Checked current architecture inventory, current code search for both new identifiers and eight SQL files at historical HyFLoAPI-Model `ed68fdb1399c6e78c24909032d1cea58c8d941f8` (data_only, v01, v03 SDR, v03.1, v03, ws_01, hyflo_db, iaas_db; last two read by exact blob). No collision found. Historical Java mapping coverage for these identifiers is not exhaustive in this registration: finish historical Java check before mutating implementation, stop on a genuine collision and record it. No second owner approval for routine implementation details.

**Exact implementation contract.**

- Move both classes and repositories (delete original classes/repositories). Keep catalog code, localized names/descriptions, active/retirement invariants and physical fields F_00–F_08. MeasurementMetric F_09 becomes a nullable local association named measurementDomain, T_10_03_12_FK_01 to T_10_03_08.F_00. Unit/domain remain independent; the same domain admits many units and many distinct metrics. New Reference owner services satisfy existing Foundation repository/service discovery (48 entities; Operation 57; total 224). No general CRUD or seed rows.
- Preserve TelemetryPoint F_09 as a required immutable Long measurementMetricId. TelemetryReading moves optional immutable Long operationTypeId to F_23 before local associations; F_24–F_27 become pointBinding/batch/slot/qualityFlag, F_28 remains source reading. Preserve the six named restrictive FKs on the reading table (FK_01 for operation type, FK_02–05 for shifted associations, FK_06 for source reading); TelemetryPoint FK_01 points to new metric table. No foreign entity imports. Implement the two scalar physical FKs in TelemetryReferenceConstraints following existing UserEmployeeReferenceConstraint precedent: verify actual table/column, named single-column target and restrictive actions; only create absent keys in dev/update or test/create-drop on empty source tables; default validate fails closed, malformed definitions never silently repaired, test teardown removes managed keys before Hibernate drop. No DDL against an existing populated schema, no production schema migration. This is the approved bounded exception to DM-REV-03 sequencing, not blanket cross-owner FK rollout. Preserve all other existing keys.
- Register the narrow, framework-independent public contracts foundation.reference.contract.MeasurementReference (immutable scalar measurement descriptor/validation contract, not JPA) and engineering.topology.contract.EngineeringTargetKind (technical discriminator vocabulary, no Java enum catalog, no foreign entities/repositories/application implementations). Owner services use repositories privately; consumers may use these explicitly exported pure contracts in domain checks. No general dependency exception. Engineering owns six existing kinds PIPELINE_SYSTEM, PIPELINE, PIPELINE_SEGMENT, TOPOLOGY_NODE, FACILITY, EQUIPMENT. Replace repeated six-kind predicates in the seven listed Safety/Intelligence models with the same contract, retaining each model's exact nullable/revision requirements, including Risk's stricter topology revision rule. No new target kind, no newly narrowed Planning or Monitoring generic target codes; actual target/revision membership resolution remains DM-REV-03/06.
- MeasurementReferenceService loads actual persisted metric, unit and domain with read-only owner repository methods. Resolve ID to an immutable descriptor; require positive IDs, matching domain for numeric metric/unit, no physical unit for a nonnumeric metric, active eligibility for new admitted selections; historical lookup does not retire existing evidence. TelemetryPoint retains original numeric/nonnumeric shape guard using the resolved descriptor without storing a duplicated domain ID. For TelemetryReading and numeric consumer creation with a resolved metric, check supplied unit/domain and applicable pressure/volume basis using the descriptor/owner contract; do not claim arbitrary direct repository writes enforce all semantic eligibility. Future protected owner admission paths must call the service in their transaction; no new REST here. For DefectMeasurement retain existing metric ID optionality and required unit. For SimulationBoundaryCondition retain quantityCode technical semantics, explicitly map supported PRESSURE, TEMPERATURE, MASS_FLOW, VOLUMETRIC_FLOW to quantity domains; validate resolved unit domain without changing solver scope or numerical admissibility. ForecastSeries already has scalar operationTypeId; no Java change required; its Reference-owned meaning is recorded, owner resolution deferred until its admission workflow.
- Five free metricCode consumers (AnalyticsMetricValue, CustodyMeasurementSnapshot, CustodyQualitySample, MonitoringRule, PlanTarget) support canonical Long measurementMetricId for approved/resolved meanings. Retain legacy metricCode only for unqualified historical representations without an established equivalent; require exactly one identity form, never persist a redundant code for the same canonical ID. Do not invent mappings from labels, units, or SYNTHETIC_* fixture strings. New qualified fixture paths use persisted Reference identities and explicit units; legacy test paths remain to prove preservation and do not imply qualified business use. Keep metricCode nullable, add scalar ID before local associations and renumber only affected columns/keys in declaration order. CustodyQualitySample must preserve uniqueness for both alternatives with two named unique keys (period/sampleCode/metricCode and period/sampleCode/measurementMetricId), and reject both/neither identity; AnalyticsMetricValue retains run/sequence uniqueness after shifting the run column. Preserve original values and precision. No newly invented accepted industrial catalog or product-specific field.
- Reference validates domain/basis in the supported calculation contract: pressure requires explicit ABSOLUTE, GAUGE or DIFFERENTIAL; volume/volumetric flow requires ACTUAL or STANDARD, and STANDARD requires both positive reference temperature K and absolute reference pressure Pa. Basis is prohibited for unrelated/nonphysical quantities; unknown domain semantics do not establish conversion eligibility. Existing persisted bar-absolute reference-condition fields remain bar, explicitly converted to Pa at the contract boundary; Analytics and Simulation remain Pa. Implement exact BigDecimal fixed scale BAR↔PA using 100000 only for supported pressure-unit identities and matching domain, preserve original basis/value/unit, reject unsupported unit conversions and missing/invalid conditions. No gauge-to-absolute, actual-to-standard, gas EOS, calibration or conversion of historical evidence by assumption. Custody observed/corrected values retain distinct units and their original bar reference conditions; no acceptance or correction-method inference.
- Runtime-configurable catalog rows remain data, not seeded code. Stable supported physical/discriminator codes express executable capability only. No changes to Identity authority, business workflow, generic CRUD, Flyway, security policy, engine, release or deployment. The existing candidate application/contract target path is superseded by the pure exported contract above; two catalog service classes, scalar FK component and unit repository read contract are explicitly added for the approved implementation. No speculative extra scope.

Approval/registration commit: `docs(roadmap): approve and register DM-REV-02 measurement reconciliation`.
Implementation commit (unchanged): `feat(reference): reconcile shared measurement and operation catalogs`.

#### Exact implementation allowlist — supersedes candidate list

Create (11):
- `src/main/java/dz/sh/hyflo/modules/foundation/reference/domain/model/MeasurementMetric.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/reference/infrastructure/persistence/repository/MeasurementMetricRepository.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/reference/application/service/MeasurementMetricService.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/reference/domain/model/OperationType.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/reference/infrastructure/persistence/repository/OperationTypeRepository.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/reference/application/service/OperationTypeService.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/reference/contract/MeasurementReference.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/reference/application/service/MeasurementReferenceService.java`
- `src/main/java/dz/sh/hyflo/modules/engineering/topology/contract/EngineeringTargetKind.java`
- `src/main/java/dz/sh/hyflo/modules/operation/telemetry/infrastructure/persistence/TelemetryReferenceConstraints.java`
- `src/test/java/dz/sh/hyflo/MeasurementReferenceTest.java`

Update (27):
- `src/main/java/dz/sh/hyflo/modules/foundation/reference/infrastructure/persistence/repository/MeasurementUnitRepository.java`
- `src/main/java/dz/sh/hyflo/modules/intelligence/analytics/domain/model/AnalyticsMetricValue.java`
- `src/main/java/dz/sh/hyflo/modules/operation/custody/domain/model/CustodyMeasurementSnapshot.java`
- `src/main/java/dz/sh/hyflo/modules/operation/custody/domain/model/CustodyQualitySample.java`
- `src/main/java/dz/sh/hyflo/modules/operation/monitoring/domain/model/MonitoringRule.java`
- `src/main/java/dz/sh/hyflo/modules/operation/planning/domain/model/PlanTarget.java`
- `src/main/java/dz/sh/hyflo/modules/operation/telemetry/domain/model/TelemetryPoint.java`
- `src/main/java/dz/sh/hyflo/modules/operation/telemetry/domain/model/TelemetryReading.java`
- `src/main/java/dz/sh/hyflo/modules/safety/integrity/domain/model/DefectMeasurement.java`
- `src/main/java/dz/sh/hyflo/modules/intelligence/simulation/domain/model/SimulationBoundaryCondition.java`
- `src/main/java/dz/sh/hyflo/modules/intelligence/analytics/domain/model/AnalyticsInsight.java`
- `src/main/java/dz/sh/hyflo/modules/intelligence/risk/domain/model/RiskAssessment.java`
- `src/main/java/dz/sh/hyflo/modules/safety/alarm/domain/model/Alarm.java`
- `src/main/java/dz/sh/hyflo/modules/safety/hse/domain/model/HseCase.java`
- `src/main/java/dz/sh/hyflo/modules/safety/hse/domain/model/PermitToWork.java`
- `src/main/java/dz/sh/hyflo/modules/safety/incident/domain/model/Incident.java`
- `src/main/java/dz/sh/hyflo/modules/safety/incident/domain/model/IncidentImpact.java`
- `src/test/java/dz/sh/hyflo/HyFloApiIT.java`
- `src/test/java/dz/sh/hyflo/OperationModelTest.java`
- `src/test/java/dz/sh/hyflo/OperationPersistenceIT.java`
- `src/test/java/dz/sh/hyflo/SafetyModelTest.java`
- `src/test/java/dz/sh/hyflo/SafetyPersistenceIT.java`
- `src/test/java/dz/sh/hyflo/IntelligenceModelTest.java`
- `src/test/java/dz/sh/hyflo/IntelligencePersistenceIT.java`
- `docs/ARCHITECTURE.md`
- `docs/MODULES.md`
- `docs/ROADMAP.md`

Delete (4):
- `src/main/java/dz/sh/hyflo/modules/operation/telemetry/domain/model/MeasurementMetric.java`
- `src/main/java/dz/sh/hyflo/modules/operation/telemetry/infrastructure/persistence/repository/MeasurementMetricRepository.java`
- `src/main/java/dz/sh/hyflo/modules/operation/telemetry/domain/model/OperationType.java`
- `src/main/java/dz/sh/hyflo/modules/operation/telemetry/infrastructure/persistence/repository/OperationTypeRepository.java`

#### Acceptance and execution gate

All files in the allowlist verified present/absent as appropriate at registration. Before source mutation, refresh registration HEAD, exact-SHA CI and historical collision check. Execute one whole DM-REV-02 implementation with the registered message, no new task split. Test Foundation 48 and Operation 57 owner entities, total 224, one typed owner repository per entity and existing service binding. Test local metric/domain FK, both restrictive scalar Telemetry FKs including missing-target rejection and optional operation type, preserved remaining named FKs, sequential columns, no old catalog tables in isolated fresh MySQL 8.4, and no foreign JPA coupling. OperationPersistenceIT must explicitly account for scalar FKs in physical verification rather than dropping the assertion. Test persisted metrics/units and legacy-vs-canonical identity, duplicate custody coordinates for each identity form, matching domain, mismatched unit, numeric/nonnumeric pairing, retired catalog eligibility, 1 bar = 100000 Pa, explicit basis and missing/invalid standard conditions, unchanged source evidence, supported/unsupported Engineering targets and preserved revision invariants. Reuse existing Operation/Safety/Intelligence tests; do not weaken accepted rejection coverage. Run applicable local checks if available and exact-SHA Java 25 Maven clean verify with actual Surefire/Failsafe MySQL, zero failures/errors/skips and required SBOM/JAR evidence. No local Java/MySQL execution is claimed for this registration. DM-REV-03 remains unselected until DM-REV-02 implementation acceptance.

Registration publication scope: only docs/ROADMAP.md, append-only, no source or schema changes. Stop after observing mandatory build creation/start on this registration commit. Next after green registration executes the approved whole implementation; no additional approval cycle.


### DM-REV-02 implementation submission — 2026-11-29

Status: IN PROGRESS — whole approved implementation submitted for exact-SHA hosted acceptance. Registration SHA `5bf05cdf059e870fc5ac07010a43f20169cfcbe0`, parent `d43aac4451351ce9ce48c47f4c70b287a5a3cae9`, tree `b6dc69931f036e662b8eef25c5d43491c6be9f8b`. [Build #121](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/46257451354) completed/success, mandatory verify job 141329239995 successful, optional scan skipped. Historical HyFLoAPI-Model `ed68fdb1399c6e78c24909032d1cea58c8d941f8`: inspected all 83 candidate model/domain/kernel Java files (all fetched blob identities matched the pinned tree; neither proposed identifier occurred) in addition to the eight earlier SQL files. No collision found. This is an allocation check, not production schema compatibility.

Implementation: Reference owns OperationType T_10_03_11 and MeasurementMetric T_10_03_12 (nullable local domain FK). Original Telemetry entity/repository paths removed; Telemetry stores scalar IDs with two guarded named restrictive cross-owner FKs. Reading associations retain named restrictive constraints with updated F_23–F_28 ordering. Five canonical metric consumers retain unqualified legacy codes only as an alternative; exclusive-identity checks and both custody uniqueness keys are declared. Pure scalar Reference contract and owner resolution implement numeric/nonnumeric unit compatibility, explicit pressure/volume basis and exact BAR/PA scale conversion, preserving original evidence. Custody snapshot explicitly represents same-basis observed/corrected measurements; differing bases and unresolved source eligibility are not qualified. Seven Safety/Intelligence models consume the Engineering-owned pure target-kind vocabulary. Source-required DefectMeasurement metric ID remains non-null (registration's optionality wording was inaccurate); basis-dependent values cannot be qualified in quality/defect shapes lacking basis fields. ID-only historical constructors remain storage contracts, not authorized or qualified writes. No production migration, seeds, API expansion, solver, deployment, or general FK rollout. No actual industrial measurements or calibration asserted.

The exact registered scope is 11 creates, 27 updates, 4 deletes, no other paths. Tests updated for 48 Foundation and 57 Operation entities, total 224, real persisted Reference descriptors, new FK target and column mappings, nullable operation type, invalid references/deletes, both custody uniqueness forms and exclusive identity, original values/basis, unit/domain mismatch, retirement/history, target-kind and existing invariant regressions. All hosted test assertions are pending execution. Local environment lacks Java 25, Maven dependency cache and repository clone access; no local Java 25 Maven/MySQL run is claimed. Static source and path verification do not establish database or runtime acceptance. Commit `feat(reference): reconcile shared measurement and operation catalogs`. Stop after confirming exact implementation-SHA build startup; DM-REV-03 remains unselected pending acceptance.


### DM-REV-02 CI #122 correction — 2026-11-29

Status: IN PROGRESS, CI repair only. Failed exact implementation SHA `91567f54f7928e368d9aefebbdd64e7d8fcdbeec`, parent `5bf05cdf059e870fc5ac07010a43f20169cfcbe0`, tree `345ca6f51d8210768b678db06b406ba395a0505f`. [Build #122](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/46259760017), verify job 141336509410, failed during Maven clean verify; required evidence gate and verified JAR upload did not run, optional security scan skipped. Raw job log exceeded the connector decode limit; downloaded exact-run verification artifact 15310275266 and inspected all 18 Surefire/Failsafe suite text reports and Failsafe summary. 41 unit tests passed, 51 integration tests executed (50 passed, 1 failed), no errors or skipped tests. Failure in OperationPersistenceIT.roundTripsAllOperationModelsUsingSyntheticEvidence line 656: MySQL correctly rejected missing metric identity with SQLState HY000, vendor error 3819, named CHECK T_40_04_14_CK_01; Spring raised UncategorizedSQLException instead of the expected DataIntegrityViolationException. The second, dual-identity rejection was not reached.

Corrective envelope (0 creates, 2 updates, 0 deletes): `src/test/java/dz/sh/hyflo/OperationPersistenceIT.java`, `docs/ROADMAP.md`. Message: `fix(test): assert MySQL metric identity check violations`. Keep both invalid SQL writes, require the observed JDBC exception type and exact SQLState, vendor error and constraint name for both. Do not alter the CHECK, its exclusive alternatives, uniqueness/FK checks, application behavior, build workflow, or unrelated tests. Retain the original registered task scope; this correction is not a feature or another approval. Acceptance: exact new SHA hosted Java 25 Maven clean verify with all required unit and isolated MySQL integration tests, both rejection checks and remaining round-trip assertions reached, no failures/errors/skips, required SBOM/test/verified JAR gates. Local test execution not performed; exact-run artifact diagnosis and source/path inspection only. Stop after confirming the corrective build starts. DM-REV-03 remains unselected.


### DM-REV-02 acceptance and DM-REV-03 preflight — 2026-11-29

DM-REV-02: COMPLETED for the approved horizontal data-model correction and its in-scope test repair. Accepted corrective SHA `5a60eed093ad1016a68893d7ea91f0bfd9144401`, parent `91567f54f7928e368d9aefebbdd64e7d8fcdbeec`, tree `3b22b5827aa152a5e2d2f9babfc603e0313c6381`. [HyFloAPI Build #123](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/46262015370) completed successfully on this exact SHA. Mandatory verify job 141343606797 passed Java 25 Maven clean verify, test/SBOM evidence and verified JAR upload. Independently inspected verification artifact 15310892211: ZIP integrity valid; 9 Surefire XML suites (41 tests) and 9 Failsafe XML suites (51 tests), all passing, zero failures/errors/skips; Failsafe summary confirms 51 completed and zero flakes. OperationPersistenceIT passed all three tests, including the corrected MySQL CHECK rejection assertions (HY000/3819/T_40_04_14_CK_01) without relaxing the constraints. JAR artifact 15311146142 exists; optional security scan skipped. This is development/software and isolated MySQL schema acceptance, not live data, industrial qualification, production migration, deployment or operational acceptance. Retain all original registration/submission/repair evidence.

DM-REV-03: BLOCKED for source implementation — owner requested Next; DM-REV-02 dependency is accepted. The original proposal covers issues 6–8 and 13, but no approved executable create/update/delete envelope exists. Exact-SHA preflight narrows the unresolved dispositions:

| Concern | Current source evidence | Proposed decision (not approved by this entry) |
|---|---|---|
| Internal ID types | Prior DM-REV audit records 224 Long PKs and 12 declared primitive reference fields; the historical Identity inventory includes UserLifecycleEvent and UserEmployeeAssociationEvent owningOrganizationUnitId as primitive long and embedded AuthorizationScope. | Preserve all Long PKs; normalize only genuine persistent internal reference fields to Long, preserving NOT NULL and positive checks. Do not change primitive counters, sequence/rank, public method arguments or opaque keys merely for consistency. Refresh exact field and call-site inventory before registration. |
| Notification source | NotificationRequest T_20_04_03.F_02 is immutable required String(255) sourceEventId; F_03 optional String(255) targetReference. CoordinationPersistenceIT uses sourceModule workflow and event-1. Notification API/service packages contain package-info only at this baseline. No executable producer semantics established. | Retain opaque, case-preserving sourceEventKey semantics and 255-character compatibility unless a real typed source contract is selected. Prefer a logical Java rename only after exact consumers are inventoried; do not infer a Long FK or change historical bytes. |
| Trace correlation | Earlier Identity inventory includes 36- and 100-character correlation fields; C4–C6 use up to 160. | Keep existing Identity UUID/trace restrictions and original evidence; propose a 160-character maximum for new cross-circle trace contracts only, with no truncation, normalization, or blanket column rewrite. Explicitly approve any existing-field change. |
| Stable cross-owner references | Existing User employee FK and the two Telemetry scalar FKs are guarded and restrictive; other scalar IDs are not proof of physical integrity. Reference now owns metric/unit/operation catalogs. | Prefer named restrictive FK for verified stable single-target identities with compatible lifecycle; preserve scalar JPA mapping, historical references, nullability and existing constraints. Distinguish polymorphic target/actor kinds, evidence snapshots and external keys; require typed owner resolution for polymorphic links, and separate eligibility/authorization from FK existence. No indiscriminate FK rollout. |
| Forecast provenance | ForecastSeries T_40_03_08.F_09 is optional immutable Long analyticsResultId; the OperationPersistenceIT fixture leaves it null. Analytics has AnalyticsRun, AnalyticsMetricValue and AnalyticsInsight (both outputs reference a run), definition and dataset versions; no generic AnalyticsResult entity or forecast-producing service is present in the inspected Analytics tree. | Keep the optional legacy reference unqualified until a source contract is selected. Recommend explicit AnalyticsRun identity for series-level provenance (plus definition and dataset revisions resolved from that run), and a typed immutable forecast artifact reference only when a real producer/series artifact contract is defined. A single metric or insight is not automatically a forecast series. Planning owns adoption/adjustment; Monitoring owns observed deviations. Decide whether to support run-level provenance only or an explicit produced forecast artifact before replacing F_09. |

Before implementation, confirm the approved internal-ID normalization scope, opaque Notification source-key semantics and trace compatibility rule, stable physical-FK versus typed-resolution policy, and exact ForecastSeries source contract. Then inventory each affected field against exact current source (owner, target, nullability, physical column, deletion/retention rule, existing key and consumer); register exact file/test allowlist and message, dependency/compatibility effects and acceptance. Test Long requiredness, null/zero rejection, missing targets and restrictive deletion, wrong polymorphic kind, preserved trace bytes, exact forecast run/artifact lineage and unchanged prior constraints on synthetic MySQL 8.4. No raw data, catalog seed, production migration, new public API, solver, release or deployment is selected. Do not claim a complete reference matrix or executable DM-REV-03 envelope from this preflight.

Acceptance/preflight publication: update `docs/ROADMAP.md` only (0 creates, 1 update, 0 deletes), append-only. Commit `docs(roadmap): record DM-REV-02 acceptance and DM-REV-03 preflight`. Local evidence: exact-SHA CI artifact inspection and focused source/governance review; no new local Java/MySQL execution. Require exact new SHA HyFloAPI Build, then stop after startup observation. DM-REV-04 is not selected.

### DM-REV-03 implementation envelope — 2026-11-29

Status: IN PROGRESS — implementation envelope registered for exact-SHA documentation CI. The owner selected registration and Next. This publication is the registration stage only. Source implementation is the next stage after this SHA passes the mandatory build. Preserve the prior preflight and acceptance entries above.

Baseline `8c50c6822bfe331f45db37f63cd7c2eb771fdd3d`, parent `5a60eed093ad1016a68893d7ea91f0bfd9144401`, tree `a90cfd430af5535c131b765271209bf808627bb8`. [HyFloAPI Build #124, attempt 1](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/46263385757) passed mandatory verify on that exact SHA, including Java 25 Maven clean verify and the required evidence/JAR steps. Optional security scan skipped. DM-REV-01 and DM-REV-02 are accepted dependencies. The DM-REV-03 [field-level reference matrix](DM-REV-03-REFERENCE-MATRIX.md) specifies current mappings, target owners, optionality, retention, existing keys and per-field dispositions. It is the supporting inventory for issues 6–8 and 13.

Registration scope: create `docs/DM-REV-03-REFERENCE-MATRIX.md`, append to `docs/ROADMAP.md`, delete nothing. Commit `docs(roadmap): register DM-REV-03 reference integrity envelope`. Verify matrix coverage against the exact entity source, the registered paths and append-only history. Stop after observing the exact registration SHA's build.

#### Issue 6 — Internal references

- Box the 12 declared entity references and the one embedded reference identified by “Box” in the matrix. `AuthorizationScope.organizationUnitId` affects both UserRoleGrant and GroupRoleGrant. All 14 physical columns remain required BIGINTs. Preserve immutable and mutable mappings, constructors, primitive public getter signatures for these existing persistence models, validation, comparisons by numeric value, named keys and event snapshots. Use an explicit primitive getter to preserve the current signature where Lombok generated it before boxing. Add non-null and positive Bean Validation to the newly boxed fields, retaining existing fail-fast domain guards. Do not reinterpret a missing value as zero. Keep all 224 Long primary keys, numeric counters, sequences and public parameter signatures.
- Actor and target IDs in Workflow, Audit and Configuration retain their current business meanings and historic snapshots. Box their numeric persistence representation without inferring actor ownership or eligibility. Preserve Identity's existing COMPANY type check and event ownership snapshots. Scope-specific authorization still follows the existing authorization path.

#### Issue 7 — Notification and trace

- Rename only the Java field and accessor `NotificationRequest.sourceEventId` to `sourceEventKey`. The constructor keeps its argument types and order. Its only located construction is in CoordinationPersistenceIT. The Notification API and service trees have no executable producer/contract at the baseline. `T_20_04_03.F_02` remains required and immutable VARCHAR(255). Key identity is scoped by `sourceModule` and retains case and bytes. Do not parse numeric-looking keys, normalize case, trim, add a FK, unique key, or treat optional `targetReference` as a typed ID.
- Preserve every current correlation column and model validation rule, including Identity's 36/100-character forms, Coordination's 255-character forms and Operation/Safety/Intelligence's 160-character forms. Preserve exact bytes after existing acceptance rules. Use an opaque, case-preserving maximum of 160 only for a newly defined cross-circle correlation contract where each participating channel supports it. This stage introduces no new trace value or field, and does not extend existing producer contracts.

#### Issue 8 — Stable and polymorphic target integrity

- Preserve Identity User employee FK `T_10_01_08_FK_04` and both DM-REV-02 Telemetry-to-Reference FKs `T_40_01_08_FK_01` and `T_40_01_11_FK_01`. Add only the Planning-to-Analytics FK named below. The matrix records where stable candidates require lifecycle confirmation, actor identities are untyped, historical snapshots are retained, and source/subject type and revision must be resolved. DB existence, authorized scope and business eligibility are separate checks.
- Register published internal owner services `TopologyTargetReferenceService.requireExistingTarget(String, long)` for PIPELINE_SYSTEM, PIPELINE, PIPELINE_SEGMENT and TOPOLOGY_NODE, and `AssetTargetReferenceService.requireExistingTarget(String, long)` for FACILITY and EQUIPMENT. Use the existing EngineeringTargetKind vocabulary and the exact owner's existing repository for the selected class. Reject unsupported or wrong-owner kinds, nonpositive or absent target IDs uniformly. Never fall back to a different class on a numeric match. No entity/repository crosses an owner boundary. These services validate identity for an already-authorized internal caller. Authorization, target eligibility, pinned topology snapshot membership and revision-dependent decisions remain obligations of the applicable workflow.
- The new internal Planning registration path uses the target owner check for the existing six Engineering kinds before inserting. Normalize the discriminator under ForecastSeries's existing model rules. Preserve generic Planning target codes and their existing shape/optionality. For a generic code this stage supplies no verified owner resolution. No polymorphic FK or universal registry. The remaining discriminator-specific workflow paths remain deferred as described in the matrix.

#### Issue 13 — Exact Analytics lineage

- Select optional AnalyticsRun **run-level provenance** for ForecastSeries. Rename `analyticsResultId` to `analyticsRunId` on the same optional immutable BIGINT `T_40_03_08.F_09`. Only a fresh disposable schema is supported by this change. No untyped prior value is inferred, rewritten or matched to a run. Preserve `F_10` and `T_40_03_08_FK_01` for PlanningPeriod. Add `T_40_03_08_FK_02` from `F_09` to `T_60_01_06.F_00`, single-column, restrictive on update and delete. Keep AnalyticsRun definition and dataset lineage through its existing `F_09/F_10` local associations, including the two named keys. No duplicated version or artifact identity on ForecastSeries.
- Register Analytics's published internal `AnalyticsRunProvenanceService.requireCompletedRun(long, Instant)` and its nested immutable scalar `RunProvenance` response (run ID, definition version ID, dataset version ID, endedAt). Use AnalyticsRunRepository inside Analytics. In the caller's transaction, reject a missing, invalid or non-SUCCEEDED run, or a run ended after ForecastSeries.generatedAt. Resolve immutable version IDs from that exact run, never from latest revisions or from a metric/insight primary key. A missing lineage reference fails the existing run-side constraints.
- Register Planning's `ForecastSeriesRegistrationService.register(ForecastSeries)` as an internal persistence admission seam for an already-authorized caller with a write transaction (MANDATORY). Validate the canonical target kind as above, resolve run provenance when supplied, then persist through ForecastSeriesRepository. The model accepts null for non-Analytics forecasts and rejects zero/negative run IDs. Domain entities stay owner-local. Direct SQL/JPA database constraints prove existence and retention; application admission proves kind and run eligibility. No public resource, new authorizer or API OpenAPI change. Analytics pins its evidence, Planning retains forecast adoption/adjustment, Monitoring retains observed deviations. A qualified forecast-series artifact, actual producer, confidence/quality validation and adoption workflow require a separately selected feature.
- Use the existing scalar FK lifecycle pattern in a dedicated Planning constraint component. Check exact signed BIGINT and nullability of source and exact target primary key, constraint name, source/target columns, current referenced schema and RESTRICT or NO ACTION for both directions. Accept a correct existing definition. Add a missing key only with an empty ForecastSeries table in explicitly paired dev/update or isolated test/create-drop. Default validate performs no DDL and fails closed on absent or malformed constraints. Refuse a conflicting same-name definition or any attempt to upgrade a populated legacy source. Drop only the verified managed key during isolated test teardown before Hibernate drops tables. No production migration or cross-module JPA mapping.

#### Implementation allowlist

Implementation commit `feat(data): reconcile scalar references and forecast provenance`. Six creates, 17 updates, zero deletes. Paths are relative to repository root. No additional overrides, workflows, build, OpenAPI, module inventory, SQL migration or runtime configuration files.

Create:

- `src/main/java/dz/sh/hyflo/modules/engineering/topology/application/service/TopologyTargetReferenceService.java` — exact owner resolution for the four Topology kinds.
- `src/main/java/dz/sh/hyflo/modules/engineering/assets/application/service/AssetTargetReferenceService.java` — exact owner resolution for the two Assets kinds.
- `src/main/java/dz/sh/hyflo/modules/intelligence/analytics/application/service/AnalyticsRunProvenanceService.java` — exact run and immutable version provenance.
- `src/main/java/dz/sh/hyflo/modules/operation/planning/application/service/ForecastSeriesRegistrationService.java` — internal transaction-bound admission and persistence.
- `src/main/java/dz/sh/hyflo/modules/operation/planning/infrastructure/persistence/PlanningReferenceConstraints.java` — physical FK verification and disposable-schema lifecycle.
- `src/test/java/dz/sh/hyflo/ReferenceIntegrityTest.java` — focused Java mapping, constructor, transaction/owner dispatch and schema guard unit evidence.

Update:

- `docs/ROADMAP.md` — append execution scope and measured evidence.
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/domain/model/AuthorizationScope.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/domain/model/User.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/domain/model/UserLifecycleEvent.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/identity/domain/model/UserEmployeeAssociationEvent.java`
- `src/main/java/dz/sh/hyflo/modules/coordination/audit/domain/model/AuditAccessRecord.java`
- `src/main/java/dz/sh/hyflo/modules/coordination/audit/domain/model/AuditEvent.java`
- `src/main/java/dz/sh/hyflo/modules/coordination/configuration/domain/model/FeatureFlag.java`
- `src/main/java/dz/sh/hyflo/modules/coordination/configuration/domain/model/ParameterValue.java`
- `src/main/java/dz/sh/hyflo/modules/coordination/integration/domain/model/ExternalSystem.java`
- `src/main/java/dz/sh/hyflo/modules/coordination/notification/domain/model/NotificationMessage.java`
- `src/main/java/dz/sh/hyflo/modules/coordination/notification/domain/model/NotificationRequest.java`
- `src/main/java/dz/sh/hyflo/modules/coordination/workflow/domain/model/WorkflowInstance.java`
- `src/main/java/dz/sh/hyflo/modules/coordination/workflow/domain/model/WorkflowStateHistory.java`
- `src/main/java/dz/sh/hyflo/modules/operation/planning/domain/model/ForecastSeries.java`
- `src/test/java/dz/sh/hyflo/CoordinationPersistenceIT.java`
- `src/test/java/dz/sh/hyflo/OperationPersistenceIT.java`

#### Exact acceptance cases

| Test method | Fixtures and assertions |
|---|---|
| `ReferenceIntegrityTest.boxesRequiredReferencesAndPreservesPrimitiveAccessors` | Enumerate the 13 matrix fields including the embedded declaration. Assert Long type, explicit column identity/nullability/updateability, Bean Validation rejects null and zero, each prior getter retains primitive long. Verify `File.sizeBytes` remains primitive and JPA IDs and version fields are outside this conversion. Run existing Identity grant and history tests to verify checked numerical comparisons and snapshots. |
| `ReferenceIntegrityTest.keepsNotificationKeysOpaqueAndBounded` | Verify 255-character mixed-case leading/trailing-space key, including non-ASCII content, remains exact under the renamed accessor. Accept numeric-looking key as String; reject null, blank and 256-character key. Preserve null and present target hint. |
| `ReferenceIntegrityTest.dispatchesAllEngineeringKindsToExactlyOneOwnerRepository` | Assert the four Topology and two Assets kinds each invoke only their exact repository. Reject unknown and other-owner kinds before query, null/invalid kind and zero IDs. With a synthetic ID known only to Pipeline, a PipelineSegment request fails with the same error as a missing segment and never queries Pipeline. |
| `ReferenceIntegrityTest.planningConstraintFailsClosedOutsideAnEmptyDisposableSchema` | Existing exact key succeeds with no DDL. Default validate refuses missing or malformed key with no DDL. Test/create-drop and dev/update admit absent key only on empty source, with exact restrictive DDL and subsequent verification. Reject wrong target/column/action, same-name or composite key, populated source and mismatched profile/DDL mode. Teardown removes only the test-managed exact key. |
| `CoordinationPersistenceIT.roundTripsOpaqueNotificationAndCorrelationBytes` | Fresh MySQL 8.4; persist NotificationRequest with exact mixed-case, multibyte and space-bearing source key and optional target hint, then clear and read via JPA plus compare raw `HEX(F_02)` to the original UTF-8 bytes. Verify 255 max and inherited nullability/immutability. Round-trip 255-character Workflow/Audit correlation with exact bytes and keep the pre-existing Coordination fixtures and tests. |
| `OperationPersistenceIT.registersForecastWithExactAnalyticsRunAndPinnedVersions` | Use the injected Planning registration service inside a transaction, synthetic Engineering targets and two distinct published Analytics versions for each lineage dimension. Register against the earlier succeeded run and read back its exact immutable ID and version IDs through the Analytics owner. With two runs, ensure selection never advances to the later run. Assert equality boundary `endedAt == generatedAt` passes, non-Analytics null passes, and prior generic target shape remains accepted. Verify a 160-character Operation correlation and preserve original values/unit/basis regressions. |
| `OperationPersistenceIT.rejectsWrongForecastKindRunAndTimeWithoutPersisting` | Positive reference to a Pipeline and failure with that same ID under PIPELINE_SEGMENT, with disjoint actual target IDs, plus missing target under a supported kind. Uniform failure for missing/wrong target; no creation. Test missing run, zero/negative run ID, existing REQUESTED/RUNNING/FAILED/CANCELLED runs and succeeded run ended after generatedAt. Call without transaction and assert MANDATORY rejection. Use separate transactions and assert no ForecastSeries row after each rejected registration. |
| `OperationPersistenceIT.enforcesForecastRunForeignKeyAndPreservesExistingKeys` | Query information_schema for exact `T_40_03_08.F_09 -> T_60_01_06.F_00`, one column, signed nullable BIGINT and restrictive delete/update. Raw write with missing run fails MySQL 1452/23000 naming FK_02; delete or rekey the cited run fails 1451/23000 naming FK_02; null run is admitted. For each of the 14 boxed physical columns, assert required BIGINT metadata; raw null challenge on representative embedded and Coordination rows fails 1048/23000 with their exact column. Include the named scalar FK in the existing Operation mapping assertion and preserve previously tested User Employee, Telemetry, Analytics lineage, Planning period and Custody constraints. |
| Hosted acceptance | Exact implementation SHA `HyFloAPI Build` on Java 25, `./mvnw --batch-mode --no-transfer-progress clean verify`, Surefire plus real Failsafe MySQL 8.4 with each named case present and zero failures/errors/skips, existing suites preserved, JaCoCo XML, CycloneDX SBOM and verified JAR present. Validate cross-owner imports against the explicitly approved owner services and the pure Engineering vocabulary. Individual test totals come from run evidence. No skipped database test qualifies as proof. |

Runtime business configuration stays with existing catalog, Planning and Analytics owners. This envelope introduces no seed, production or populated-schema migration, live OT access, raw operational data, public API, automatic adoption, solver, release or deployment. After implementation CI acceptance, the next proposed task is DM-REV-04. It requires separate selection and an executable envelope.

### DM-REV-03 source implementation submission — 2026-11-29

Status: IN PROGRESS — source implementation submitted for hosted acceptance. The owner selected this stage with Next. The registration is commit `fa9702b5d259c108ebf8a9e40032de536965646e`, parent `8c50c6822bfe331f45db37f63cd7c2eb771fdd3d`, tree `6fbce90307d7078014210837bb960d444fb3078f`. [HyFloAPI Build #125](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/46271019584) passed mandatory verify on the exact registration SHA. The optional security scan was skipped.

Applied the registered allowlist (6 creates, 17 updates, 0 deletes). Boxed 13 reference declarations spanning 14 required BIGINT columns and preserved primitive accessors. Notification source keys remain opaque on the existing column. Added six-kind dispatch through the two Engineering owners and write-transaction admission for ForecastSeries. A cited AnalyticsRun must be the exact succeeded run available by forecast generation. Its two version IDs come from the Analytics owner. The nullable scalar FK restricts update and deletion of cited runs. Existing trace limits and same-owner mappings were preserved.

Added the eight registered acceptance cases and extended the existing Workflow and Operation round trips for byte-exact correlation. Local evidence covers Java source parsing, allowlist, import boundaries, baseline evidence preservation and Git diff checks. Local Java is 21, Maven dependency retrieval was unavailable and Docker was absent. No local Maven, Spring runtime or MySQL result is claimed. Exact implementation-SHA Build must verify the registered tests and artifacts before this task can be accepted. DM-REV-04 remains proposed and requires an executable envelope.

### DM-REV-03 compiler correction — 2026-11-29

Status: IN PROGRESS — CI repair. [HyFloAPI Build #126](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/46272771081), attempt 1, failed in Maven compilation on exact SHA `e12f1477d757c9ca25fd547281d7320a2f02d7a7`, parent `fa9702b5d259c108ebf8a9e40032de536965646e`, tree `3daa131182cf2ffe794f4e47339ab190313c3a9c`. The verify log reported eight unresolved calls. The owner repositories extend Spring Data's marker Repository and these methods were missing from their typed interfaces. Surefire, Failsafe and the verified JAR step were not reached.

Corrective commit `fix(data): declare owner repository methods for reference integrity`. Scope is nine updates, zero creates and zero deletes. Append this evidence to `docs/ROADMAP.md` and add one exact method in each of these eight existing owner repositories.

- `src/main/java/dz/sh/hyflo/modules/engineering/topology/infrastructure/persistence/repository/PipelineSystemRepository.java` — `boolean existsById(Long id);`
- `src/main/java/dz/sh/hyflo/modules/engineering/topology/infrastructure/persistence/repository/PipelineRepository.java` — `boolean existsById(Long id);`
- `src/main/java/dz/sh/hyflo/modules/engineering/topology/infrastructure/persistence/repository/PipelineSegmentRepository.java` — `boolean existsById(Long id);`
- `src/main/java/dz/sh/hyflo/modules/engineering/topology/infrastructure/persistence/repository/TopologyNodeRepository.java` — `boolean existsById(Long id);`
- `src/main/java/dz/sh/hyflo/modules/engineering/assets/infrastructure/persistence/repository/FacilityRepository.java` — `boolean existsById(Long id);`
- `src/main/java/dz/sh/hyflo/modules/engineering/assets/infrastructure/persistence/repository/EquipmentRepository.java` — `boolean existsById(Long id);`
- `src/main/java/dz/sh/hyflo/modules/intelligence/analytics/infrastructure/persistence/repository/AnalyticsRunRepository.java` — `Optional<AnalyticsRun> findById(Long id);`
- `src/main/java/dz/sh/hyflo/modules/operation/planning/infrastructure/persistence/repository/ForecastSeriesRepository.java` — `ForecastSeries save(ForecastSeries series);`

Keep the repository marker base, model mappings, services, transaction boundaries, foreign keys and all tests intact. This correction completes the existing DM-REV-03 owner bindings. Exact-SHA acceptance remains the registered Java 25 Maven clean verify, including all eight named cases, real MySQL 8.4, zero failures/errors/skips and mandatory verification artifacts. Local verification is limited to changed-source parsing, the typed repository signatures, scope and Git diff. Stop after observing CI startup on the corrective commit.

### DM-REV-03 acceptance and DM-REV-04 preflight — 2026-11-29

DM-REV-03: COMPLETED for development and isolated MySQL 8.4 persistence acceptance. Accepted corrective SHA `7820c4e10f76de4001702a5ba8251cc5bfbc5dca`, parent `e12f1477d757c9ca25fd547281d7320a2f02d7a7`, tree `fd4c59104c9acb08959f0e3b00192fef4e06cbac`. [HyFloAPI Build #127 attempt 1](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/46273573188) passed mandatory verify job 141379670475 on that exact SHA. Verified the SHA-256 and ZIP integrity of verification artifact 15315581828, then read the XML reports. Surefire: 45 tests in 10 suites. Failsafe: 55 tests in 9 suites. Both had zero failures, errors and skips; Failsafe reported zero flakes. All eight named DM-REV-03 cases are present and passed. JaCoCo XML and CycloneDX SBOM are present; verified JAR artifact 15315447308 was published. Optional security scan skipped. This is software acceptance for the registered reference, trace and run-lineage scope under synthetic fixtures. Preserve the original submission and compiler-correction evidence.

DM-REV-04: BLOCKED for source implementation. DM-REV-01 and applicable DM-REV-03 evidence is accepted. The roadmap lists issues 9–12 as a proposal. The following exact-source observations support preflight and do not replace the required owner decisions and executable allowlist.

| Issue | Baseline and preflight disposition |
|---|---|
| 9 — Assets | `Equipment` T_30_02_05 stores optional modelNumber F_05, optional manufacturerPartyId F_09, required EquipmentType F_11 and optional EquipmentModel F_12. `EquipmentModel` T_30_02_06 owns required modelNumber F_03, manufacturerPartyId F_05 and EquipmentType F_06. The Equipment constructor already rejects conflicting type or manufacturer, while the model-number field remains independent and lacks a matching guard. Propose model authority for all three facts when linked. Owner decision required on explicit as-marked evidence versus a fallback for equipment with no model. Test linked canonical values, conflicting claims, approved fallback and persisted readback before removing any field. |
| 10 — Topology | `PipelineSupplier` T_30_01_12 uses required scalar Party F_04, required pipeline FK_01/F_05 and optional segment FK_02/F_06. Constructor rejects a segment from another pipeline. The separate FKs prove existence, while the model checks membership. Preserve whole-pipeline supply, explicit segment supply and distinct supplier/manufacturer roles. Add a schema-level membership mechanism only if selected with an exact key/constraint design and acceptance scope. Retain constructor rejection and prove successful whole-pipeline and segment readback. |
| 11 — Telemetry | `TrustedTelemetryReading` T_40_01_13 duplicates value, unit, basis and reference conditions at F_02–F_09. Required F_10/F_11 point to raw reading and quality assessment. The constructor checks matching assessment, chronology, unchanged measurement and unchanged basis/unit. Owner decision required on raw-read availability for the entire trusted-record retention period and whether consumers require a retained qualified snapshot after raw access expires. Propose derivation only where equivalent values and read access are guaranteed. Preserve assessment, timestamps and provenance. Any selected transformation needs explicit qualified-value semantics. |
| 12 — Audit, Identity, Reporting and Infra | Preserve recorded actor, role and group snapshots, exact hashes, revision IDs and opaque external references. `ReportOutputArtifact` T_40_06_09 stores required immutable fileName F_02 (160 characters), hash F_03 and scalar fileId F_06. `File` T_10_00_01 stores required immutable originalName F_02 (255 characters). Propose naming the reporting field exportFileName only if it has independent user-facing meaning. If both names represent the same fact, use the Infra owner contract and register missing-file and historical readback behavior before removal. Existing Operation fixtures provide a scalar file ID and do not prove the names share semantics. |

Before source mutation, record equipment fallback, telemetry retention and export-name dispositions, confirm supplier-integrity scope, and register exact create/update/delete paths, test methods, commit message and compatibility rules. Keep audit and historical evidence intact. Run the selected acceptance cases on synthetic MySQL 8.4 with exact-SHA hosted verification. No production migration or live data is selected.

Acceptance/preflight publication: append to `docs/ROADMAP.md` only (0 creates, 1 update, 0 deletes). Commit `docs(roadmap): record DM-REV-03 acceptance and DM-REV-04 preflight`. Verify evidence and append-only scope, then stop after observing the exact documentation SHA's build startup.


### DM-REV-04 implementation registration - 2026-11-29

Status: IN PROGRESS - implementation envelope registered, with source implementation gated on this registration's exact-SHA build and a subsequent Next. The owner repeated Next after the four proposed defaults were presented. This selects the registration stage using those defaults. DM-REV-03 remains accepted. Baseline `35ad15c7e43d4233132393f3497c62bce8fbc4ff`, parent `7820c4e10f76de4001702a5ba8251cc5bfbc5dca`, tree `206c181be324abc2a863cbc010a0be045ad9a884`. [HyFloAPI Build #128](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/46274589483) passed mandatory verify on that baseline. Optional security scan skipped.

| Issue | Registered implementation contract |
|---|---|
| 9 - Assets | For linked Equipment, derive canonical model number, manufacturer ID and type from the exact associated EquipmentModel. Preserve the constructor signature. Preserve the current type identity check and the manufacturer guard, and reject a supplied non-null model number that differs from the model number using exact string equality. New linked instances store null in optional F_05/F_09 fallback columns, while F_11 remains a required, constructor-validated mirror for the existing FK. Unlinked instances retain the supplied optional model number and manufacturer ID and required type. Separate these by behavior using explicit existing getters. Legacy linked fallback values remain stored, with reads resolving canonical facts from EquipmentModel. Preserve physical mappings, F_11/F_12 named FKs, lifecycle, chronology and serial/batch evidence. |
| 10 - Topology | Preserve the existing PipelineSupplier constructor membership check and the two named keys. Test the existing domain guard and verify whole-pipeline and segment-level supplier readback. Supplier Party identity remains distinct from model/equipment manufacturer identity. A database composite membership key and Party FK are outside this envelope. |
| 11 - Telemetry | Retain the immutable qualified snapshot, exact original value/unit/basis and reference conditions, raw-reading and assessment links, qualification time and attribution. The snapshot remains retained while full-period raw-read availability is unconfirmed. Do not introduce new transformation or retention policies. Exercise existing invariants and prove persisted evidence readback. |
| 12 - Reporting, Infra, Audit and Identity | Rename the Reporting Java field to exportFileName and provide getExportFileName. Retain getFileName as a compatibility delegate for existing Java callers. Keep T_40_06_09.F_02 required, immutable and 160 characters, with its existing validation and constructor parameter position. Preserve File.originalName under Infra, exact hash and file/document/run lineage. Keep existing audit and identity proof and evidence fields. |

Registration publication: append only to `docs/ROADMAP.md` (0 creates, 1 update, 0 deletes). Commit `docs(roadmap): register DM-REV-04 evidence preservation envelope`. This stage validates scope and roadmap preservation. Stop after observing the exact registration SHA's build startup.

#### DM-REV-04 implementation allowlist

Commit `feat(data): reconcile equipment facts and preserve evidence`. 0 creates, 8 updates, 0 deletes. Update only the following paths.

- `docs/ROADMAP.md` - append submission and exact validation evidence.
- `docs/ARCHITECTURE.md` - record canonical Equipment access and unlinked fallback, the F_11 compatibility mirror, domain-only supplier membership, retained telemetry snapshot and export filename ownership. Update the Reporting inventory's logical field name and keep physical inventories accurate.
- `src/main/java/dz/sh/hyflo/modules/engineering/assets/domain/model/Equipment.java` - implement the linked authority and fallback contract.
- `src/main/java/dz/sh/hyflo/modules/operation/reporting/domain/model/ReportOutputArtifact.java` - implement explicit export naming and compatibility access.
- `src/test/java/dz/sh/hyflo/EngineeringModelTest.java` - verify linked authority, unlinked fallback and supplier membership.
- `src/test/java/dz/sh/hyflo/EngineeringPersistenceIT.java` - verify linked/unlinked persisted equipment and pipeline/segment supplier evidence.
- `src/test/java/dz/sh/hyflo/OperationModelTest.java` - verify export name contract and retain telemetry qualification rejections.
- `src/test/java/dz/sh/hyflo/OperationPersistenceIT.java` - verify distinct persisted report/file names and trusted evidence readback.

#### DM-REV-04 acceptance

| Exact case | Required evidence |
|---|---|
| `EngineeringModelTest.enforcesRegisteredEngineeringInvariants` | Linked equipment reads model number, manufacturer and type from its exact model with matching or omitted optional claims. Reject a conflicting model number, manufacturer or type. Unlinked equipment reads its own supplied fallback and preserves optional nulls. Accept supplier construction for a whole pipeline and for a segment of that pipeline. Reject a segment of a second pipeline while preserving existing checks. |
| `EngineeringPersistenceIT.roundTripsSyntheticEngineeringRecords` | Flush, clear and reload linked and unlinked Equipment on MySQL 8.4. Verify canonical linked getters and unlinked fallback. Query linked F_05/F_09 for null and F_11/F_12 for exact IDs. Verify whole-pipeline supply with null segment and segment supply with the exact parent link, Party, contract and batch evidence. Use distinct supplier and manufacturer Party IDs. |
| `EngineeringPersistenceIT.mapsEveryEngineeringTableConstraintAndOwnerRepository` | Preserve exact existing tables, columns, requiredness, named keys and owner repositories. |
| `OperationModelTest.enforcesRegisteredOperationInvariants` | Export name round-trips in the model and both accessors agree. Preserve exact nonblank input up to 160 characters and reject blank or 161 characters. Retain raw value, unit, time and mismatched assessment rejection coverage. |
| `OperationPersistenceIT.roundTripsAllOperationModelsUsingSyntheticEvidence` | Persist a synthetic Infra File with originalName distinct from the report export name. After flush/clear verify both names, file/document/run identity and content hash. Read back the exact qualified Telemetry payload, unit, basis, applicable reference conditions and raw/assessment links. Use a synthetic standard-volume reading to verify the condition pair if the existing pressure fixture cannot prove it. Retain pre-existing Operation and forecast assertions. |
| Existing evidence suites | Require `CoordinationPersistenceIT.roundTripsSyntheticRecordsAcrossAllFiveOwners`, `IdentityBootstrapIT.managesRoleLifecycleWithLiveAuthorityAndAtomicEvidence` and `IdentityBootstrapIT.consultsAuthorizedSecurityHistoryWithoutDisclosingOtherScopes` to pass alongside the full existing suites. |
| Hosted gate | Require `HyFloAPI Build` on the exact implementation SHA using Java 25 Maven clean verify, Surefire and Failsafe with real isolated MySQL 8.4, zero failures/errors/skips, and mandatory report/SBOM/JAR evidence. Confirm the registered named cases are present in the reports. |

Equipment linking and fallback data remain owner-configured. The qualified snapshot and report export name keep their owner-specific meanings. Schema migrations, FK expansion, raw retention policy, new external APIs, deployment, and DM-REV-05 are outside this implementation.

### DM-REV-04 source implementation submission - 2026-11-29

Status: IN PROGRESS - implementation submitted for hosted acceptance. The owner selected this stage with Next. Registration `7f739736310ee5dfeed23f3733f8805fde716357`, parent `35ad15c7e43d4233132393f3497c62bce8fbc4ff`, tree `00b59ce8fb11183550d52072a1fd5c7802f2f496`. [HyFloAPI Build #129](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/46289433118) passed mandatory verify on the exact registration SHA. Optional security scan skipped.

Applied the eight registered updates. Linked Equipment reads model number, manufacturer and type through EquipmentModel. Conflicting constructor claims are rejected. New linked rows leave the optional fallback columns empty and retain the validated type FK. Unlinked equipment preserves its fallback. Reporting stores the export name in the existing physical column and retains the Java compatibility accessor. Extended the named Engineering and Operation tests for linked/unlinked facts, whole-pipeline and segment-level supply, independent report/file names, and qualified pressure and standard-volume evidence with attribution. Supplier membership remains a domain invariant with the existing physical foreign keys. The trusted snapshot and audit history remain preserved.

Verified the exact allowlist, byte-preserved roadmap prefix, unchanged JPA mappings for both edited models and Java syntax parsing of all six changed Java files. The local Maven wrapper reports Java 21, and Docker is unavailable. Java 25 compilation, synthetic MySQL 8.4 behavior, the registered acceptance cases and mandatory artifacts await exact-SHA hosted verification. DM-REV-05 remains proposed.

### DM-REV-04 acceptance and DM-REV-05 preflight - 2026-11-29

DM-REV-04: COMPLETED for development and isolated MySQL 8.4 persistence acceptance. Accepted implementation SHA `af4c72eef42a18b7f2a760946f0bf2b107b80e5a`, parent `7f739736310ee5dfeed23f3733f8805fde716357`, tree `4b2d9103c6fd2ecf244cbb8574e471a0785943cc`. [HyFloAPI Build #130 attempt 1](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/46291126953) passed mandatory verify job 141434747521 on that SHA. Verified the SHA-256 and ZIP integrity of verification artifact 15322047302 and inspected the XML reports. Surefire passed 45 tests in 10 suites. Failsafe passed 55 tests in 9 suites. Both reported zero failures, errors and skips. All eight registered cases were present and passed. JaCoCo and CycloneDX evidence is present. Verified JAR artifact 15322316737 was published. Optional security scan skipped.

Acceptance covers linked EquipmentModel authority and persisted unlinked fallbacks, whole-pipeline and segment-level supplier evidence with domain membership enforcement, immutable qualified telemetry including standard-volume reference conditions, and independent report export and Infra original names with preserved evidence references. It applies to the registered synthetic software and persistence scope.

DM-REV-05 remains PROPOSED. The existing Engineering round trip performs a single synthetic topology and product exercise. Exact source uses generic PipelineSystem, Pipeline, PipelineSegment, TopologyNode, TopologyConnection, Facility and Equipment mappings. Reference owns Product in T_10_03_09. PipelineSystem and Pipeline use scalar product IDs, and Assets associates Facility with product through FacilityProduct. The preflight found no GZ2 or SC1 literals under src/main/java. Facility.parentFacility represents physical containment and PipelineSystemFacility associates a facility with a network. A defined processing, feed or service lifecycle remains a separate use case.

Proposed next registration for issues 15-18: retain the accepted model and add isolated MySQL 8.4 proof for two synthetic networks with different graph structures, configurations and Product IDs. Use a linear gas network and a branched liquid network, with differing facility containment and linked/unlinked Equipment configuration. After flush/clear, verify exact graph edges and counts for each network, segment membership, stored Product IDs at system/pipeline/facility level, physical parentage independently of network association, equipment/type readback and fixture isolation. Cases should verify persistence portability without claiming phase, fluid properties or capacity qualification. Document owners and deferrals for typed nodes and survey evidence (Topology/Engineering), installed-unit characteristics, condition history, maintenance plans and spares (Assets with Integrity for condition evidence), and performance curves (Assets/Engineering as source with Simulation as consumer). Defer new processing/feed/service links, product assignments with effective dates, batching, composition and property revisions until a concrete use case selects their semantics and lifecycle.

Candidate implementation scope is update-only: `src/test/java/dz/sh/hyflo/EngineeringPersistenceIT.java` for a focused two-network case, `docs/ARCHITECTURE.md` for ownership and relationship semantics, and `docs/ROADMAP.md` for submission evidence. Before implementation, separately register exact fixtures, test name, acceptance and commit message. DM-REV-05 source work is unselected.

Acceptance/preflight publication: append to `docs/ROADMAP.md` only. Commit `docs(roadmap): record DM-REV-04 acceptance and DM-REV-05 preflight`. Validate append-only scope and stop after exact-SHA build startup.

### DM-REV-05 implementation registration - 2026-11-29

Status: IN PROGRESS - implementation envelope registered after owner Next. Source work is gated on this registration's exact-SHA build and a subsequent Next. Baseline `0e78ee86f3cab0905f5c9d12dfe6c9959f10fb14`, parent `af4c72eef42a18b7f2a760946f0bf2b107b80e5a`, tree `832fddd8166c3edfddfff3c4659d7efdae0b6e53`. [HyFloAPI Build #131](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/46292505997) passed mandatory verify on the exact baseline. Optional security scan skipped. DM-REV-01 and applicable DM-REV-02/03 contracts remain accepted prerequisites. Use the DM-REV-04 accepted equipment model authority as the baseline.

Registration publication: append only to `docs/ROADMAP.md` (0 creates, 1 update, 0 deletes). Commit `docs(roadmap): register DM-REV-05 synthetic network verification envelope`. Verify append-only scope and stop after exact-SHA CI startup.

#### DM-REV-05 implementation allowlist

Commit `test(engineering): verify generic gas and liquid networks`. 0 creates, 3 updates, 0 deletes.

- `src/test/java/dz/sh/hyflo/EngineeringPersistenceIT.java` - add transactional `roundTripsDistinctGasAndLiquidNetworksUsingSharedModels` using the existing MySQL 8.4 container and EntityManager.
- `docs/ARCHITECTURE.md` - explain existing physical containment, network association and Product reference semantics. Record ownership and deferred use cases for issues 16-18.
- `docs/ROADMAP.md` - append implementation submission, registered scope and measured evidence.

#### Registered fixtures and evidence

| Fixture | Topology | Facilities and equipment | Product |
|---|---|---|---|
| `REV05_GAS` | Three nodes and two directed edges, S -> M and M -> T. One pipeline and two distinct contiguous segments, one per edge. | Two facilities, a root and its contained child. Persist a PipelineSystemFacility association to the root only and a FacilityProduct association at the child. Install one linked Equipment at the child with canonical EquipmentModel facts. | Persist Reference Product `REV05_GAS_PRODUCT` and use its generated ID consistently at system, pipeline and child facility assignment. |
| `REV05_LIQUID` | Four nodes and three directed edges, S -> J, J -> E and J -> W. Three pipelines with one segment each, one per edge. | Two independent root facilities with null parentFacility. Associate both with the network, and add FacilityProduct at one of them. Install one unlinked Equipment at the other, with an alternative equipment type and explicit model number and manufacturer fallback. | Persist Reference Product `REV05_LIQUID_PRODUCT` and use its generated ID at system, all three pipelines and the selected facility assignment. |

Use distinct fixture codes with the registered prefixes, actual persisted IDs for tested scalar links and valid synthetic catalog/status rows. Reuse the same production entities and mappings for both fixtures. Supply no production process values, real site data, or phase/flow calculations.

| Exact case | Acceptance |
|---|---|
| `EngineeringPersistenceIT.roundTripsDistinctGasAndLiquidNetworksUsingSharedModels` | Flush and clear once both fixtures are persisted. Query connections and pipelines by the exact system IDs and assert four properties for each network: exact directed endpoint pairs and edge/node counts; matching segment IDs and each segment's owning pipeline/system; exact system/pipeline product IDs and facility product membership; exact facility membership, independent parentage and equipment installation with linked canonical or unlinked fallback readback. Assert the Liquid junction has two outgoing edges and all loaded endpoint, segment, facility and product IDs belong to the selected fixture. Confirm the two product IDs and network inventories are distinct. Use an explicit sort or order-independent set assertions. |
| `EngineeringPersistenceIT.mapsEveryEngineeringTableConstraintAndOwnerRepository` and `EngineeringPersistenceIT.roundTripsSyntheticEngineeringRecords` | Preserve and rerun the existing mapping, owner repository and DM-REV-04 evidence checks. |
| Scope and ownership | Production Java, schema and workflow paths are excluded. Verify the diff and scan production Java for pilot-site literals driving model behavior. Record that Facility.parentFacility is an optional physical parent per facility and that PipelineSystemFacility supplies many-to-many association across systems/facilities through distinct link rows. Document the single optional product per system/pipeline and multiple FacilityProduct assignments. Scalar IDs retain existing semantics. These fixtures prove persistence portability. |
| Hosted gate | Exact implementation-SHA HyFloAPI Build with Java 25, Maven clean verify, Surefire and real MySQL 8.4 Failsafe. Require the named cases and zero failures, errors and skips plus mandatory report, SBOM and JAR evidence. |

Topology owns typed-node and survey deferrals, with Engineering providing survey evidence. Assets owns installed-unit data, maintenance plans and spares, with Integrity consulted on condition history. Assets and Engineering own source performance curves, with Simulation as consumer. Reference owns Product identity; Topology and Assets own their assignments. Processing/feed/service links, effective-dated product assignments, batching, composition and property revision contracts remain deferred until a concrete use case selects cardinality and lifecycle. No new entities, classification enums, APIs, migration or operational calibration are selected.

### DM-REV-05 implementation submission - 2026-11-29

Status: IN PROGRESS - implementation submitted for hosted acceptance after owner Next. Registration SHA `1cdf9f82b91fe93510445a6fefeffd38fc058953`, parent `0e78ee86f3cab0905f5c9d12dfe6c9959f10fb14`, tree `85b6946454e1d63867e86fe1a557808bb71a31cb`. [HyFloAPI Build #132](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/46294404949) completed successfully on the exact registration SHA.

Applied the three registered updates. The added `EngineeringPersistenceIT.roundTripsDistinctGasAndLiquidNetworksUsingSharedModels` covers the linear two-edge gas fixture and the branched three-edge liquid fixture with the existing persistence model. It checks exact edge endpoints, segment and pipeline ownership, shared Product identity and per-network assignments, physical containment and network associations, and linked canonical versus unlinked fallback equipment. The fixture values are synthetic. Architecture records current cardinalities, model ownership and deferred lifecycle decisions.

Local checks passed: Java syntax parsing, fixture constructor argument counts, diff and roadmap scope, and production Java literal scan for GZ2 and SC1. Local Java 21 and the absence of Docker limit verification to these checks. Java 25 Maven verification and execution of the MySQL 8.4 acceptance cases remain pending on the exact implementation SHA. DM-REV-06 remains proposed.

### DM-REV-05 acceptance and DM-REV-06 preflight - 2026-11-29

DM-REV-05: COMPLETED for synthetic persistence portability. Accepted implementation SHA `54553b2760536fc9e300810cf8de71975c68d7bc`, parent `1cdf9f82b91fe93510445a6fefeffd38fc058953`, tree `37f455df826278a06775fda360fc40c7fd0ee3e0`. [HyFloAPI Build #133 attempt 1](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/46295735544) passed mandatory verify job 141449163140 on that SHA. Verified the SHA-256 and ZIP integrity of artifact 15324063427 and inspected its XML reports. Surefire passed 45 tests in 10 suites. Failsafe passed 56 tests in 9 suites. Both reported zero failures, errors and skips. The new `EngineeringPersistenceIT.roundTripsDistinctGasAndLiquidNetworksUsingSharedModels` and the two registered Engineering regressions are present and passed. JaCoCo and CycloneDX evidence is present. Verified JAR artifact 15324486907 was published. Optional security scan skipped.

The accepted test covers directed edge and segment ownership, Product references, physical facility containment, network membership and installed equipment for the two synthetic networks using the same models. It establishes persistence portability on isolated MySQL 8.4. Engineering qualification, phase behavior and production calibration remain outside this acceptance.

DM-REV-06 remains PROPOSED for issues 19-23. DM-REV-01 and applicable DM-REV-02/03 contracts are accepted. The baseline source inspect identified the following registration inputs. Existing persisted fields provide anchors for the proposed checks.

| Issue | Baseline and registration input |
|---|---|
| 19 - Exact revisions and source evidence | TopologyRevision stores revision, pipeline system, snapshot file ID and hash. The current TopologyTargetReferenceService resolves live target existence. Define a Topology-owned published revision and subject membership contract plus an Infra file/content verification boundary. Register exact revision identity, supported subject types, digest and missing/mismatched evidence behavior before selecting Analytics, Reporting and Simulation consumers. |
| 20 - Intended use qualification | TelemetryQualityAssessment stores the reading, validation status, quality flag, assessed time and actor. TrustedTelemetryReading stores the immutable snapshot and assessment link. Define the Telemetry-owned purpose eligibility contract and approved status interpretation. Acceptance must distinguish absent, rejected, wrong-reading and purpose-ineligible evidence. Preserve the snapshot and historical attribution. |
| 21 - Exact authorized Workflow decision | WorkflowInstance stores target ID, revision reference and definition. WorkflowStateHistory records the transition, actor and decision time. Register the exact target kind/ID/revision binding, outcome and live issuer authority checks with Workflow and each consumer. Preserve independent approval requirements and test wrong target, revision, actor and outcome within the owning transaction. |
| 22 - Planning and Custody eligibility | PlanRevision stores predecessor, status, approval actor and workflow reference. CustodyQuantityCalculation records method, quantities, units, reference conditions and evidence file ID. Register owner-specific admission and permitted source links, including the calculation method, basis and proof of conversion. Keep report execution separately selected. |
| 23 - Simulation input admission | SimulationInputSnapshot stores the manifest hash, file and scenario version. SimulationBoundaryCondition stores node, quantity, value, basis and effective time. Define complete inputs for steady and transient admission with exact revision membership, duplicate steady-boundary detection and transient ordering. Keep input, run, result and validation provenance distinct. Numerical execution stays deferred. |

Before implementation, separately register the selected owner-service signatures, transaction and authorization rules, exact create/update/delete paths, fixtures, acceptance methods and commit message. Register the task as one coherent implementation unless the owner explicitly approves a split. This stage records acceptance and preflight only.

Publication: append to `docs/ROADMAP.md` only (0 creates, 1 update, 0 deletes). Commit `docs(roadmap): record DM-REV-05 acceptance and DM-REV-06 preflight`. Verify append-only scope and stop after exact-SHA build startup.


### DM-REV-06 implementation registration - 2026-11-29

Status: IN PROGRESS - prepare one coherent internal evidence admission implementation for issues 19-23. Owner Next selects registration. Source implementation requires this registration's exact-SHA verify and a subsequent Next. Registration basis `3bd40aed5a30b8ea5793be7595d99b14f7e98628`, parent `54553b2760536fc9e300810cf8de71975c68d7bc`, tree `37461ee47edefdd21c29438aca099c45ef0a4feb`. [HyFloAPI Build #134](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/46298428989) passed. DM-REV-01, applicable DM-REV-02/03 contracts and DM-REV-05 persistence evidence are accepted.

The implementation introduces internal, read-only validators for selected persisted evidence. Existing model creation and table mappings stay intact. An owning command can compose the validators in its own transaction before any state change. No external endpoint, approval issuance, scheduler, report generation or solver is selected. The named service methods below take immutable scalar request/result records nested in the owning service. Calls run with MANDATORY transaction propagation. Consumers check current company and resource authority before exposing existence. They supply the authenticated CurrentIdentity and an exact permission from trusted owner policy to EffectiveAuthorizationService. Consumer services resolve company and subject constraints from persisted owner records or an already-authorized owner scope, never from a client assertion. Deny missing/foreign references uniformly at the owner boundary. Low-level FileService is internal to qualified consumers and receives an exact file ID from trusted owner context. Never use model types as intermodule evidence DTOs.

| Issue | Exact service contract and selected behavior |
|---|---|
| 19 - Infra and Topology | `FileService.verifyContent(long fileId, String sha256, byte[] retainedBytes)` returns scalar file ID, size and verified digest. Require a persisted File row, nonempty retained bytes of that size and a matching lowercase SHA-256 of original bytes. No storage adapter is selected: the authorized owning caller supplies retained bytes and absence fails closed. `TopologyRevisionEvidenceService.requirePublished(RevisionRequest)` takes principal, company, permission, system ID, exact revision-row ID and revision number, snapshot bytes, and an exact subject set. Resolve that published TopologyRevision, scope by system owner, and verify its exact file and digest through Infra. For this internal snapshot contract decode UTF-8 lines of KIND:positive-ID, one entry per line, with LF or final EOF. Accept the four Topology kinds only. Reject malformed, duplicate or unsupported entries. Require the exact system entry and requested subject membership in the verified bytes, even when the subject exists in live topology. Return the revision number, row ID, system ID, file ID, digest and immutable members. No fallback to current/live topology. |
| 19 - Analytics and Reporting | `AnalyticsSourceEvidenceService.requireTopologySource(long datasetSourceId, RevisionRequest revision)` and `ReportInputEvidenceService.requireTopologySource(long reportInputId, RevisionRequest revision)` verify the exact persisted source record against that verified Topology revision. This first admitted kind uses TOPOLOGY_REVISION for both consumers and topology as Reporting sourceModule. IDs denote the exact TopologyRevision row, revision strings are its decimal revision number, and file ID/hash must equal the verified revision. Analytics requires the dataset owner company and Reporting requires the report request company. Each consumer gates source disclosure using its owner permission context. Preserve existing run/result lineage. Other source adapters and report execution remain separately scoped. |
| 20 - Telemetry | `TelemetryQualificationService.requireQualified(QualificationRequest)` takes principal, company, permission, trusted reading ID, exact raw reading ID, requested purpose, and owner-configured allowed validation/quality code pairs for that purpose. Resolve the immutable qualified row, raw reading, assessment and DataSource owner. Require the exact matching reading on the assessment and the permitted code pair for the requested purpose. Missing rules, rejected or retired codes, foreign or wrong-reading evidence fail. Return scalar IDs, assessment time, original payload, unit and basis. Use exact configured codes from trusted owner policy, with no global default or external configuration endpoint. |
| 21 - Workflow | `WorkflowDecisionEvidenceService.requireDecision(DecisionRequest)` accepts a principal, authorized company and action permission from the consuming owner, instance ID, exact owning module, target kind/ID/revision, decision code, and independent-approval flag. Read exact history by instance ID ordered by sequence, require the latest recorded decision to reach the instance's completed terminal state, and verify the definition's target kind/module, target ID, byte-exact revision and decision code. The present authenticated user must match the recorded decision actor and pass a fresh permission check for that action. Require actor distinct from the initiator when the consuming owner requires independent approval. This checks an exact prior decision for an actor who still has authority in the current transaction. There is no historical-authority reconstruction. Register Engineering publication, Planning approval, Safety decision and binding Risk test contexts using persisted definition, state, transition and history. This is a contract for authorized consumers, outside a public approval workflow. |
| 22 - Planning | `PlanningEvidenceAdmissionService.requireNomination(NominationRequest)` takes principal, company, permission, nomination ID, verified topology revision request, and exact Workflow decision request. Resolve the nomination and its PlanRevision, OperationalPlan and PlanningPeriod under that company. Require the approved revision actor/instance to match the approval evidence, the nomination interval to fit the half-open plan period, matching product, and the two distinct TOPOLOGY_NODE endpoints to be members of the pinned published topology. Check quantity/rate unit domains using Reference and reject incompatible units. Admit this selected topology-node nomination contract only. Preserve the existing forecast registration path. |
| 22 - Custody | `CustodyEvidenceAdmissionService.requireCalculation(CalculationRequest)` takes principal, company, permission, calculation and custody snapshot IDs, exact Telemetry qualification request, an owner-selected method code, expected digest and retained conversion bytes. Require same custody period, transfer-point owner, a snapshot accepted for custody and in period, and exact qualified raw source and snapshot value, unit and basis. The first selected numeric contract verifies the pinned evidence file, paired standard-volume reference conditions, Reference-compatible volume units, exact method code and observed/corrected quantities. Verify corrected quantity equals observed quantity times the recorded correction factor at the persisted scale with explicit HALF_UP rounding. Validate evidence and method selection without implementing an engine or modifying recorded quantities. |
| 23 - Simulation | `SimulationInputAdmissionService.requireComplete(InputRequest)` takes principal, company, permission, exact snapshot ID, topology revision request, manifest bytes and per-reference evidence requests. Require the snapshot, scenario and model version in the same authorized scope and the exact topology revision from that model version. Verify the retained manifest file/hash through Infra and require every persisted input reference for this snapshot to be represented once. First admit TOPOLOGY_REVISION and TRUSTED_TELEMETRY with exact owner validation above and at least one of each. Use canonical UTF-8, LF-terminated manifest records in sequence order as sequence:kind:recordId:revisionKey:fileId:sha256, with colon and LF excluded from revisionKey. Require byte equality against persisted reference rows. For topology, revisionKey is the decimal revision number and the verified snapshot file/digest are used. For telemetry, revisionKey is the decimal raw-reading ID, exact qualified source is required and the evidence file/digest is checked with Infra. Validate all persisted boundaries for the scenario version, their node membership, quantity/unit-domain and basis. STEADY requires at least one boundary, no effectiveAt and one per node/quantity. TRANSIENT requires each sequence to have a time, ordered strictly by time per node/quantity with at least two values per series. Return snapshot, scenario version, topology revision, manifest digest and verified reference IDs. No solver capability or industrial input completeness is implied. |

Use exact opaque references where already persisted. Historic rows remain unchanged. For bounded verified inputs, use retained byte arrays within the authorized transaction. Intake, storage and distribution of files remain separate. The workflow, telemetry and measurement policy inputs come from owners, with synthetic codes and permission grants only in tests. All admission results are read-only and do not confer authorization by themselves. A later state-changing consumer must establish the same validation and applicable locking in its owning transaction.

#### DM-REV-06 implementation allowlist

Commit `feat(data): validate pinned operational evidence`. 9 creates, 16 updates, 0 deletes.

Create:

- `src/main/java/dz/sh/hyflo/modules/engineering/topology/application/service/TopologyRevisionEvidenceService.java`
- `src/main/java/dz/sh/hyflo/modules/operation/telemetry/application/service/TelemetryQualificationService.java`
- `src/main/java/dz/sh/hyflo/modules/coordination/workflow/application/service/WorkflowDecisionEvidenceService.java`
- `src/main/java/dz/sh/hyflo/modules/operation/planning/application/service/PlanningEvidenceAdmissionService.java`
- `src/main/java/dz/sh/hyflo/modules/operation/custody/application/service/CustodyEvidenceAdmissionService.java`
- `src/main/java/dz/sh/hyflo/modules/intelligence/simulation/application/service/SimulationInputAdmissionService.java`
- `src/main/java/dz/sh/hyflo/modules/intelligence/analytics/application/service/AnalyticsSourceEvidenceService.java`
- `src/main/java/dz/sh/hyflo/modules/operation/reporting/application/service/ReportInputEvidenceService.java`
- `src/test/java/dz/sh/hyflo/EvidenceAdmissionIT.java`

Update:

- `src/main/java/dz/sh/hyflo/modules/foundation/infra/infrastructure/persistence/repository/FileRepository.java`
- `src/main/java/dz/sh/hyflo/modules/engineering/topology/infrastructure/persistence/repository/TopologyRevisionRepository.java`
- `src/main/java/dz/sh/hyflo/modules/operation/telemetry/infrastructure/persistence/repository/TrustedTelemetryReadingRepository.java`
- `src/main/java/dz/sh/hyflo/modules/coordination/workflow/infrastructure/persistence/repository/WorkflowStateHistoryRepository.java`
- `src/main/java/dz/sh/hyflo/modules/operation/planning/infrastructure/persistence/repository/PlanRevisionRepository.java`
- `src/main/java/dz/sh/hyflo/modules/operation/planning/infrastructure/persistence/repository/NominationRepository.java`
- `src/main/java/dz/sh/hyflo/modules/operation/custody/infrastructure/persistence/repository/CustodyQuantityCalculationRepository.java`
- `src/main/java/dz/sh/hyflo/modules/operation/custody/infrastructure/persistence/repository/CustodyMeasurementSnapshotRepository.java`
- `src/main/java/dz/sh/hyflo/modules/intelligence/simulation/infrastructure/persistence/repository/SimulationInputSnapshotRepository.java`
- `src/main/java/dz/sh/hyflo/modules/intelligence/simulation/infrastructure/persistence/repository/SimulationBoundaryConditionRepository.java`
- `src/main/java/dz/sh/hyflo/modules/intelligence/simulation/infrastructure/persistence/repository/SimulationInputReferenceRepository.java`
- `src/main/java/dz/sh/hyflo/modules/intelligence/analytics/infrastructure/persistence/repository/AnalyticsDatasetSourceRepository.java`
- `src/main/java/dz/sh/hyflo/modules/operation/reporting/infrastructure/persistence/repository/ReportInputSnapshotRepository.java`
- `src/main/java/dz/sh/hyflo/modules/foundation/infra/application/service/FileService.java`
- `docs/ARCHITECTURE.md`
- `docs/ROADMAP.md`

Repository changes are restricted to typed findById for selected exact lookups, Workflow history by instance and sequence, and Simulation boundaries/references by scenario version/snapshot and sequence. Use no cross-module repositories. Architecture documents owner boundaries, evidence formats and the read-only claim. Roadmap updates are append-only.

#### Exact acceptance tests

| Test method in EvidenceAdmissionIT | Required proof |
|---|---|
| `verifiesExactRetainedTopologyAndConsumerSources` | Persist two published revisions of one system, a second company/system, exact Infra file metadata and independently hashed synthetic membership bytes. Validate the earlier revision and its exact Analytics and Reporting references. Reject wrong revision number/row, wrong file ID, missing bytes, byte/hash mismatch, malformed or duplicate membership, live-only member and cross-company access. Prove accepted lineage pins the earlier revision. |
| `qualifiesTelemetryOnlyForTheSelectedPurpose` | Persist raw/trusted pairs and assessed-by attribution. The configured accepted pair works for one purpose. Reject missing/rejected/retired assessment code, wrong raw record, incompatible purpose and foreign company. Verify returned measurement and lineage match the immutable snapshot. |
| `bindsWorkflowDecisionsToExactTargetsAndCurrentAuthority` | Use existing Identity permission mechanisms with synthetic grants. Exercise Engineering publication, Planning approval, Safety and Risk target shapes, and reject wrong target type, record, revision, terminal outcome or issuer and revoked/missing permission. Reject self-approval when independence is requested. Assert unauthorized checks fail before evidence disclosure. |
| `checksNominationAndCustodyAgainstOwningEvidence` | Read back an eligible nomination and a standard-volume custody calculation. Reject out-of-period data, wrong scope, unsupported endpoint/kind, approval mismatch, wrong product, wrong period/snapshot/source, mismatched method, basis, unit, factor or evidence hash. |
| `checksSteadyAndTransientSimulationInputsBeforeAdmission` | Build two exact versioned synthetic manifests with pinned topology and qualified telemetry. Admit complete steady and strictly ordered transient fixtures. Reject absent or unexpected references, wrong version/bytes/hash, disallowed source, missing/wrong member, wrong unit or basis, duplicate steady key, unexpected steady time, missing transient time and unordered/duplicate transient time. Confirm a caller outside a transaction is rejected. |

Use the existing isolated MySQL 8.4 test patterns with synthetic fixtures, fresh grants and persisted round trips. Run the Java 25 Maven clean verify in HyFloAPI Build on the exact implementation SHA. Require all five tests and existing suites with zero failures, errors or skips and mandatory verification artifacts. No production files, policies, migrations, external routes or numerical execution are selected.

Registration publication: append only to `docs/ROADMAP.md` (0 creates, 1 update, 0 deletes). Commit `docs(roadmap): register DM-REV-06 evidence admission envelope`. Verify parent, tree, paths and append-only scope. Stop after the exact registration SHA's build starts.

### DM-REV-06 implementation submission - 2026-11-29

Status: IN PROGRESS - implementation submitted for exact-SHA hosted acceptance after owner Next. Registration SHA `eae4be0052811a90e257bf44d9b041a206841df4`, parent `3bd40aed5a30b8ea5793be7595d99b14f7e98628`, tree `bda194220fcb9bb59d6346bc814eab280a23803f`. [HyFloAPI Build #135](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/46301587843) passed on that registration SHA.

Applied the registered 9 creates and 16 updates. The internal transaction-bound evidence services verify retained files, exact topology membership, consumer references, purpose-specific telemetry qualification, current actor authority on exact Workflow decisions, and Planning, Custody and Simulation input admission. Planning uses the owning plan ID and exact revision number to bind approval while preserving the model's workflow reference ordering. All five registered cases are present in EvidenceAdmissionIT. Fixture cases use persisted synthetic permissions and source records, including legacy drift inputs for guards already enforced by constructors.

Local Java syntax parsing, constructor argument counts, owner repository scope, exact allowlist and append-only preservation were checked. Maven test-compile could not resolve the Spring Boot parent because Maven Central DNS resolution failed. Java 25 compilation and MySQL 8.4 acceptance are pending hosted verification. No acceptance or workflow execution is claimed.

### DM-REV-06 Build #136 correction - 2026-11-29

Status: IN PROGRESS. [HyFloAPI Build #136](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/46304327924) failed on implementation SHA `7bf53ff3872b850cf7aa0716aa1f6f9f36e3fcbb`, parent `eae4be0052811a90e257bf44d9b041a206841df4`, tree `c77d26178acd172c799d89500331a2ae4ba2ef5e`. Verification artifact 15326759095 reports 61 MySQL integration tests, with one assertion failure, one error and no skips. The transient duplicate timestamp fixture failed at insertion on `T_60_03_06_UK_02` before admission assertions ran. The Foundation bean registration test still expected FileService to be an empty service shell.

Corrective envelope (0 creates, 3 updates, 0 deletes): `src/test/java/dz/sh/hyflo/EvidenceAdmissionIT.java`, `src/test/java/dz/sh/hyflo/HyFloApiIT.java`, and append-only `docs/ROADMAP.md`. Commit `fix(test): align DM-REV-06 assertions with evidence contracts`. Assert the duplicate transient time through a JDBC write against the accepted persisted fixture and require the exact MySQL unique key, SQLState and vendor error. Keep the service-level unordered transient and duplicate steady rejection cases. Require exactly the registered public FileService method with its parameter and return types alongside existing Foundation bean and repository checks. Production code, database constraints and workflow are preserved. Require exact-SHA Java 25 Maven clean verify with all five evidence cases and the existing unit and MySQL suites passing, no failures, errors or skips, and mandatory verification artifacts. Stop after the corrective build starts. DM-REV-06 acceptance remains pending.

### DM-REV-06 acceptance and DM-REV-07 preflight - 2026-11-29

DM-REV-06: COMPLETED for the registered synthetic software and persistence scope. Accepted corrective SHA `375c53836c7c16ce8c6a5f8bb4c9a98eb99a602a`, parent `7bf53ff3872b850cf7aa0716aa1f6f9f36e3fcbb`, tree `7d7a74adabfd7b80b6fa721d5ac6bc630e1f91d8`. [HyFloAPI Build #137 attempt 1](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/46306336751) passed mandatory Java 25 Maven clean verify, test/SBOM evidence and verified JAR upload in job 141482413125. The SHA-256 digest and ZIP integrity of verification artifact 15328895568 matched. Surefire passed 45 tests in 10 suites. Failsafe passed 61 tests in 10 isolated MySQL 8.4 suites. Both reported zero failures, errors and skips. Failsafe also reported zero flakes. All five exact EvidenceAdmissionIT cases and the Foundation wiring regression passed. JaCoCo and CycloneDX evidence is present. Verified JAR artifact 15328212475 is available. The optional security scan skipped.

Acceptance covers synthetic exact source and topology lineage, purpose-qualified telemetry, binding to exact Workflow evidence with current authority, Planning and Custody admission, and steady/transient Simulation input checks. The transient duplicate timestamp was rejected by MySQL's named uniqueness constraint and unordered time by the admission service. The acceptance is for internal evidence admission and synthetic persistence. Operational qualification and numerical execution remain deferred.

DM-REV-07 remains PROPOSED for issues 24–26. DM-REV-01 and the applicable DM-REV-06 evidence and decision rules are available as dependencies.

| Issue | Verified baseline and registration input |
|---|---|
| 24 - Historical Safety and Risk meaning | C3 explicitly deferred the segment fields. HSE has case and compliance records, Integrity has inspection findings, defect measurements and method-revision assessments, and Risk has pinned assessments and cells. These anchors do not establish the source semantics of the three legacy indicators. Define ownership by meaning, retain raw source, scale and effective date when evidenced, and document unresolved values. Keep engineering segment identity and exact revision as context. |
| 25 - Historical impact and uncertainty | IncidentImpact retains an assessment timestamp, actor, optional source document version, estimated loss and loss unit. Its ordinary constructor requires the loss and unit together. Register a way to preserve the historical raw value and any known uncertainty without supplying an invented unit or relaxing the qualified-loss invariant. Demonstrate that an unknown unit or unsupported basis excludes the value from quantitative comparison and that original evidence remains retrievable. |
| 26 - Risk method comparability | RiskAssessment pins the cell and predecessor and checks the predecessor's register, subject, sequence and time. The cell points to an approved/effective RiskMatrixVersion with method code, method version, definition file and hash. Register a Risk-owned comparability check using these exact records. Preserve incompatible baseline and residual assessments as separate results. Specify any approved mapping and its evidence before permitting cross-method comparison. Use the DM-REV-06 Workflow contract for any binding decision included in the selected envelope. |

Before implementation, register the exact owner contracts, allowed evidence mappings, file scope and executable acceptance cases. Use synthetic MySQL data for retained unqualified values, qualified comparisons and incompatible risk methods. No production history conversion or industrial default ratings are selected.

Publication: append to `docs/ROADMAP.md` only (0 creates, 1 update, 0 deletes). Commit `docs(roadmap): record DM-REV-06 acceptance and DM-REV-07 preflight`. Verify append-only scope and stop after the exact documentation SHA's build starts.

### DM-REV-07 implementation registration - 2026-11-29

Status: IN PROGRESS for the registration stage. Scope: issues 24–26, one implementation. Baseline `83f72d1a58b0dca02e8ba7df743b1425e985b0d7`, parent `375c53836c7c16ce8c6a5f8bb4c9a98eb99a602a`, tree `7625a2f681f4da2bc3a2b681a9f6c6ac4c9f0e41`. Dependencies: accepted DM-REV-01 decisions, the DM-REV-02 Reference contract, and DM-REV-06 authorization, topology and Infra evidence validation. The preflight gate is [HyFloAPI Build #138](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/46308693317) on the exact baseline. Implementation requires this registration SHA's green build and a subsequent Next. Implementation commit `feat(safety): qualify historical evidence and risk comparisons`.

#### Owner contracts and field-level reference matrix

| Issue and fields | Authoritative source and contract |
|---|---|
| 24 — `sourceField`, `rawValue`, `sourceCitation`, `sourceScale`, `observedAt`, `meaning`, `targetId`, `topologyRevisionId` | Store the raw historical payload through existing Documents version and Infra file references. On read, `HistoricalDocumentEvidenceService.requireSegmentIndicator(SegmentIndicatorRequest)` returns original evidence plus its exact revision, segment and attributable owner. Require exact segment membership in the supplied DM-REV-06 published topology. The registered source-field and meaning pairs are `ENVIRONMENTAL_SENSITIVITY` + `ENVIRONMENTAL_EXPOSURE` owned by `hse`, `CORROSION_INDEX` + `OBSERVED_CORROSION` owned by `integrity`, and `CRITICALITY` + `METHOD_DERIVED_CRITICALITY` owned by `risk`. A resolved pair requires nonblank source scale, observation timestamp, and source citation that identifies the interpretation. A method-derived criticality indicator also requires the source method citation. Any of the three fields may retain `UNRESOLVED` meaning under `topology` for historical reference only. A historical label or numeric rank alone cannot establish a mapping, a live segment property, a defect measurement or a Risk cell. |
| 25 — original loss and uncertainty | `IncidentImpact.evidenceDocumentVersionId` pins the exact version. The document must be owned by `incident`, target `INCIDENT`, and identify the impact’s owning incident. The versioned payload repeats the exact `assessedAt` and affected-target type, ID and topology revision when present. The impact pins the version by ID. This allows the document to be retained before the immutable impact row is inserted. `HistoricalImpactEvidenceService.read(ImpactRequest)` returns raw loss text, optional uncertainty, source citation, capture date and the qualified fields only when supported. A persisted impact with null `estimatedLoss` and `lossUnitId` may retain unresolved loss and uncertainty through its exact document. Preserve the ordinary loss/unit pairing invariant. The comparison contract does not derive quantities from arbitrary raw text. |
| 25 — qualified `decimalValue`, `metricId`, `unitId`, `pressureBasis`, `volumeBasis`, `referenceTemperatureK`, `referencePressurePaAbsolute` | Validate the evidence's decimal loss and unit against the persisted `estimatedLoss` and `lossUnitId`. Use Reference's historical resolution and `requireNumeric` for matching measurement domain and explicit basis/conditions. Unsupported, absent or unresolved unit/basis leaves the raw evidence readable and ineligible for comparison. `HistoricalImpactEvidenceService.compare(ImpactComparisonRequest)` returns both records and eligibility only for equal metric, unit, basis and applicable reference conditions. Compare decimals numerically, preserve original lexical value and uncertainty, and use no guessed conversion or default condition. Incompatible results remain available separately. |
| 26 — `riskMatrixCell`, `riskMatrixVersion`, `methodCode`, `methodVersion`, `definitionHash`, `previousRiskAssessment` | `RiskAssessmentComparisonService.compare(ComparisonRequest)` first authorizes the action and verifies both exact assessment IDs and their owning register and matrix company. Resolve the predecessor chain to the requested baseline, enforcing exact register, subject identity, strictly increasing revision/time and the existing baseline/residual shape. Verify each selected cell's matrix version was approved and effective at its assessment, and verify retained definition bytes against the stored file ID and hash via Infra. Return immutable views for both assessments with IDs, subject and topology revision, exact predecessor, matrix/version/cell, method code/version/hash, likelihood/consequence ranks and rating. Direct comparison is admitted only on the same verified matrix version. A different version returns separate results with an explicit incompatibility reason, even with equal display ratings or method labels. Cross-version mappings and binding decisions remain separately selectable. |

#### Evidence and admission details

- Every operation joins the caller’s active transaction and performs read-only checks (`Propagation.MANDATORY`, `readOnly=true`). Requests carry `CurrentIdentity`, authorized company ID and owner-selected permission. Verify fresh company permission before dependent lookups. Use exact company ownership on Documents, Incident responsible unit, and Risk register and matrix for this boundary. On segment evidence require the same principal, company and permission on the topology request and check the pinned revision's exact segment membership. A foreign or mismatched record fails without disclosing existence or raw content. Callers supply exact record IDs and retained bytes, with defensive copies for byte-bearing requests. Callers do not supply an independent owner, unit default, approved mapping, or Risk score.
- `HistoricalDocumentEvidenceService.requireIncidentImpact(ImpactDocumentRequest)` checks exact document version ID, positive expected version number, exact owner kind/incident/company, retained file bytes and hash, and exact envelope shape. The Incident service compares the version payload’s assessment timestamp and target tuple to the impact row. `SegmentIndicatorRequest` supplies document version ID and number, expected segment ID, retained bytes and a DM-REV-06 topology request. The segment document's target kind is `PIPELINE_SEGMENT`. `ImpactRequest` supplies impact ID, expected linked document version number and retained bytes. `ImpactComparisonRequest` supplies the two requests with the same security context. `ComparisonRequest` supplies baseline/residual IDs and retained definition bytes for both selected records. Do not use latest-version fallback. Preserve old versions.
- Use a single strict UTF-8 JSON object per retained document with `schemaVersion` 1, `kind` (`SEGMENT_INDICATOR` or `INCIDENT_IMPACT`), `targetId`, `rawValue` (string), and `sourceCitation` (nonblank string). Segment records also carry `sourceField`, `meaning`, `topologyRevisionId` and optional `sourceScale`, `observedAt` (ISO-8601 instant) and `methodCitation` as above. Impact records also carry `assessedAt` (required ISO-8601 instant), the optional all-or-none affected-target tuple `affectedTargetTypeCode`, `affectedTargetId` and `topologyRevisionId`, `observedAt` (optional ISO-8601 instant), `uncertainty` (optional verbatim string), and the optional typed qualification fields in the matrix. Decimal fields are base-10 strings, reference IDs are positive integers, and absent optional values remain unknown. Reject malformed UTF-8/JSON, duplicate or unexpected keys, wrong field types, unsupported schema and wrong target. Retain well-formed raw evidence when quantitative qualification fails. The exact DocumentVersion and File metadata are persistent anchors. The selected read contract verifies supplied retained bytes through Infra and does not add a content-store implementation.
- Risk responses identify comparability and retain both views. An ordinal rank is retained as evidence. No cross-method arithmetic, automatic risk decision or industrial threshold is selected. Configurable values remain in source documents, Reference catalogs and approved Risk matrix revisions. Preserve all physical identifiers, existing models, constraints, endpoint inventory and toolchain.

#### Exact implementation scope

| Operation | Path |
|---|---|
| Create | `src/main/java/dz/sh/hyflo/modules/operation/documents/application/service/HistoricalDocumentEvidenceService.java` |
| Create | `src/main/java/dz/sh/hyflo/modules/safety/incident/application/service/HistoricalImpactEvidenceService.java` |
| Create | `src/main/java/dz/sh/hyflo/modules/intelligence/risk/application/service/RiskAssessmentComparisonService.java` |
| Create | `src/test/java/dz/sh/hyflo/HistoricalSafetyRiskEvidenceIT.java` |
| Update | `src/main/java/dz/sh/hyflo/modules/operation/documents/infrastructure/persistence/repository/DocumentVersionRepository.java` |
| Update | `src/main/java/dz/sh/hyflo/modules/safety/incident/infrastructure/persistence/repository/IncidentImpactRepository.java` |
| Update | `src/main/java/dz/sh/hyflo/modules/intelligence/risk/infrastructure/persistence/repository/RiskAssessmentRepository.java` |
| Update | `docs/ARCHITECTURE.md` |
| Update | `docs/ROADMAP.md` |

Total: 4 creates, 5 updates, 0 deletes. Repository additions are typed exact-ID reads by their owner services. Keep contract records with the respective services. Architecture updates document owner boundaries and interpretation. Preserve prior roadmap entries.

#### Exact acceptance tests

| Method in HistoricalSafetyRiskEvidenceIT | Required MySQL 8.4 proof |
|---|---|
| `routesHistoricalSegmentIndicatorsByDocumentedMeaning` | Persist exact earlier and later synthetic topology revisions, owner-tagged Document and DocumentVersion records, versions and matching File metadata for all three resolved pairs and one unresolved indicator. Flush and clear. Read the earlier version and assert raw value, source citation, scale, date, owner and segment/revision are preserved. Reject mismatched owner and meaning, unsubstantiated resolved meaning, missing method citation for criticality, wrong document/revision/hash, malformed or duplicate JSON key and a segment absent from the pinned snapshot. The unresolved indicator remains readable without an assigned rating or scale. |
| `preservesUnqualifiedIncidentImpactWithoutInventingUnits` | Persist an IncidentImpact with both qualified fields null and a pinned source document containing a loss value and uncertainty but no known unit. Flush and clear. Assert exact raw and uncertainty evidence round-trips and is excluded from comparison. Reject a wrong owning incident, mismatched assessment timestamp or affected-target tuple, mismatched version and bytes. Preserve the ordinary model's quantity/unit equality requirement. |
| `comparesOnlyQualifiedIncidentImpactsWithEquivalentBasis` | Persist two impacts and source documents with a matching Reference metric, unit and standard-volume conditions. Assert comparability and both original values and uncertainties. Exercise unknown unit ID, wrong metric domain, mismatched persisted value, unknown basis, missing standard conditions, and distinct supported reference conditions. Assert ineligibility while preserving readable source evidence. |
| `comparesRiskOnlyWithinTheVerifiedMatrixVersion` | Persist approved matrix versions with distinct definitions, exact cells and a baseline with residual revisions. Read after flush and clear. Assert same-version comparability, walking to the requested baseline through a prior residual, exact lineage and evidence fields. Assert a different version remains separately readable as incompatible even with equal method labels and rating. Reject an unrelated baseline, altered definition bytes and wrong ownership. |
| `rejectsUnauthorizedHistoricalEvidenceBeforeDisclosure` | Use real synthetic grants and a second company. Assert valid current permission admits one record from each service; missing/revoked permission for known and unknown IDs fails uniformly before disclosure. Foreign company and mismatched nested security context fail. Assert transaction-free invocation fails on the three services. |

Use synthetic fixtures and the existing isolated MySQL 8.4 and real grant patterns. Exact implementation-SHA Java 25 Maven clean verify must execute all five cases and existing suites with zero failures, errors or skips, and retain test, SBOM and verified JAR artifacts. Industrial qualification, production imports and deployments remain separate.

Registration publication: append to `docs/ROADMAP.md` only (0 creates, 1 update, 0 deletes), commit `docs(roadmap): register DM-REV-07 historical safety and risk envelope`. Verify append-only scope, parent, tree and blob. Stop after observing the registration SHA's build startup.

### DM-REV-07 implementation submission - 2026-11-29

Status: IN PROGRESS. Implementation submitted against registration SHA `3f0bda157a7f8decc8e16991400a1df6ac01a731`, parent `83f72d1a58b0dca02e8ba7df743b1425e985b0d7`, tree `907aa6489e7323c91567073c4b849bd9e768a3a5`. [HyFloAPI Build #139](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/46309770192) passed on that exact SHA.

Applied the registered scope of four creates and five updates. Documents verifies retained JSON evidence and attributes resolved segment observations by meaning. Incident keeps original values and uncertainty readable while admitting comparison only for qualified values with matching measurement context. Risk preserves separate assessment views and compares only within a verified matrix version and exact assessment lineage. All five registered HistoricalSafetyRiskEvidenceIT methods use isolated MySQL fixtures. No schema or REST contract changes are included.

Local Java syntax, fixture constructor arities, exact file scope and append-only preservation were checked. Local Maven could not resolve the Spring Boot parent because of DNS failure. Hosted Java 25 Maven clean verify and execution of MySQL acceptance cases remain pending. DM-REV-08 remains unselected.

### DM-REV-07 Build #140 correction - 2026-11-29

Status: IN PROGRESS. [HyFloAPI Build #140](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/46312121946) failed on `8ea616523beb1719421a008dfb80c2b6388daeb3`, parent `3f0bda157a7f8decc8e16991400a1df6ac01a731`, tree `4e5bd5f84aac7458f716d8a44e227cffeda400d0`. Verify job 141500643476 stopped during Java 25 main compilation because the Documents evidence service imported `tools.jackson.core.JsonFactory`, which does not exist in the pinned Jackson version. Unit and MySQL tests were not reached.

Corrective envelope (0 creates, 2 updates, 0 deletes): `src/main/java/dz/sh/hyflo/modules/operation/documents/application/service/HistoricalDocumentEvidenceService.java` and append-only `docs/ROADMAP.md`. Commit `fix(documents): initialize historical evidence parser with Jackson 3`. Configure the existing Jackson 3 mapper builder directly and preserve duplicate-key detection, trailing-token rejection, existing evidence contracts and registered tests. Require exact repair-SHA Java 25 Maven clean verify with all five historical evidence cases and existing test suites, zero failures/errors/skips and mandatory verification artifacts. Stop after the repair build starts. DM-REV-07 acceptance remains pending.

### DM-REV-07 acceptance and DM-REV-08 preflight - 2026-11-30

DM-REV-07: COMPLETED for the registered internal evidence and synthetic persistence scope. Accepted repair SHA `7d9796173559b237d359229eb79815ad6ac75989`, parent `8ea616523beb1719421a008dfb80c2b6388daeb3`, tree `1cd03dd52aa3836492c600eb6b71a112a2a65e6e`. [HyFloAPI Build #141 attempt 1](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/46312445241) passed on that SHA. Mandatory verify job 141501711368 ran Java 25 Maven clean verify and published test, JaCoCo, CycloneDX and verified JAR evidence. The optional security scan was skipped.

Verified the SHA-256 digest and ZIP integrity of artifact 15330648378 and inspected its XML reports. Surefire passed 45 tests across 10 suites. Failsafe passed 66 tests across 11 isolated MySQL integration suites. Both reported zero failures, errors and skips. Failsafe also reported zero flakes. All five named HistoricalSafetyRiskEvidenceIT methods passed, covering exact version and owner routing, preservation of unqualified impact evidence, compatible impact basis, verified Risk matrix and lineage, and authorization before disclosure. Verified JAR artifact 15331080844 was published. This acceptance applies to the software and synthetic MySQL 8.4 scope. Operational qualification and cross-version Risk mappings remain deferred.

DM-REV-08 remains PROPOSED for item 14 and final review of all 26 decisions. The accepted source confirms the following diagram-label discrepancies. Each listed source field is an opaque, required, non-updatable `String` with JPA length 160. The earlier class diagrams show `Long correlationId`.

| Circle | Class | Physical column |
|---|---|---|
| C4 | TelemetryIngestionBatch | F_01 |
| C4 | TelemetryReading | F_08 |
| C4 | MonitoringEvaluation | F_08 |
| C4 | ReportRequest | F_02 |
| C5 | Alarm | F_08 |
| C5 | Incident | F_10 |
| C5 | LeakCandidate | F_04 |
| C5 | HseCase | F_06 |

Registration input for DM-REV-08: preserve historical roadmap entries and register how the corrected diagrams and inventories will supersede them. Trace decisions 1–26 to current source and accepted exact-SHA evidence. Reconcile type, nullability, cardinality, keys and owner references, distinguishing scalar references from physical foreign keys. Record each deferred item's owner, rationale and remaining gate. This preflight identifies discrepancies and closure requirements. DM-REV-08 registration and closure are separate stages.

Publication: append to `docs/ROADMAP.md` only (0 creates, 1 update, 0 deletes). Commit `docs(roadmap): record DM-REV-07 acceptance and DM-REV-08 preflight`. Verify append-only scope, parent, tree and blob, then stop after exact-SHA build startup.

### DM-REV-08 implementation registration - 2026-11-30

Status: IN PROGRESS for registration. The selected scope is the documentation correction for item 14 and the evidence review of decisions 1–26. Source baseline `3f6b6f77ab1989f3ae6862f9f78d6b7c3f548e2c`, parent `7d9796173559b237d359229eb79815ad6ac75989`, tree `752b2adfdb5c86399bccc9735bd6eee91ae9e30a`. [HyFloAPI Build #142](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/46333832329) passed mandatory verify job 141569490322 on that exact SHA. The accepted DM-REV-01–07 roadmap entries and the DM-REV-03 reference matrix are dependencies. Implementation requires a green build on this registration commit and a subsequent Next. Implementation commit `docs(architecture): reconcile data-model decisions and closure evidence`.

#### Exact implementation scope

| Operation | Path | Deliverable |
|---|---|---|
| Create | `docs/DM-REV-08-CLOSURE.md` | Current C4/C5 diagrams and mapping reconciliation, a 26-row decision matrix, and outstanding gates. |
| Update | `docs/ARCHITECTURE.md` | Link the current reconciliation from the C4/C5 inventories and correct any conflicting inventory assertions for the eight entities and DM-REV-02–07 mapping changes. Preserve historical context. |
| Update | `docs/ROADMAP.md` | Append the submission and link to the closure evidence. Preserve all earlier decisions and historic diagrams byte-for-byte. |

Total: one create, two updates, zero deletes. The closure report is supporting evidence. The roadmap remains the task register. Build workflow, source, schema, tests, and release configuration are outside the allowlist.

#### Exact acceptance checks

| Check | Required proof |
|---|---|
| C4/C5 diagram reconciliation | Publish current Mermaid extracts covering TelemetryIngestionBatch, TelemetryReading, MonitoringEvaluation, ReportRequest, Alarm, Incident, LeakCandidate and HseCase. Each shows required opaque `String correlationId` with mapping length 160, physical column and updateability in the accompanying inventory. Verify exactly eight current entries against source and identify the historical sketches they supersede. |
| Mapping semantics | For those eight entities and the persistence mappings changed under accepted DM-REV-02–07, compare source annotations with diagrams and inventory. Record logical type, physical names, nullability, cardinality, named keys and owner reference semantics for affected mappings. Distinguish JPA associations, named database-only constraints, scalar IDs, polymorphic references and internal service validation. Cite source, accepted MySQL assertions or the existing DM-REV-03 matrix for each applicable category. Mark any unresolved mismatch with an owner and verification gate. |
| Decision coverage | Require exactly one row for each integer 1–26, in order. Each row records the original decision reference, declaring owner, disposition, source or documentation anchor, and exact accepted commit/run/test evidence where applicable. Preserve the difference between a design decision, a tested implementation and a deferred or partially evidenced behavior. For item 14, identify the current documentation diff and leave its CI evidence pending until the exact submission build finishes. |
| Outstanding gates | Record an owner, rationale and prerequisite for every identified deferred or partially evidenced decision before dependent vertical development. Preserve scoped exclusions such as cross-version Risk mappings, unresolved historical evidence, execution/integration and industrial qualification. Summarize technical and operational gates without approving or selecting downstream work. |
| Publication and verification | Check all relative links and named evidence anchors used in the new reconciliation, eight source mappings, 26 unique decision IDs, allowed paths, and appendix-only roadmap diff. Inspect the recorded accepted exact-SHA CI artifacts and MySQL tests for selected claims. Require the existing Java 25 Maven clean verify, isolated synthetic MySQL 8.4 suites, and mandatory evidence outputs on the exact documentation implementation SHA before acceptance. |

Registration publication: append to `docs/ROADMAP.md` only (zero creates, one update, zero deletes). Commit `docs(roadmap): register DM-REV-08 closure envelope`. Verify append-only scope, parent, tree and blob. Stop after the registration SHA build starts.

### DM-REV-08 implementation submission - 2026-11-30

Status: IN PROGRESS pending exact submission-SHA acceptance. Registration SHA `d80b20630fe8c7421edeb5118c5a7b64c4edea26`, parent `3f6b6f77ab1989f3ae6862f9f78d6b7c3f548e2c`, tree `a4767396abb465cbc9dbf1f5bc5af89d9bbe3eda`. [HyFloAPI Build #143](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/46335191098) passed on that exact registration SHA.

Published the documentation reconciliation for item 14 and the decision-by-decision evidence review for decisions 1–26 in [DM-REV-08 closure evidence](DM-REV-08-CLOSURE.md). Current Operation and Safety diagram extracts and mapped columns supersede the historical correlation labels. Architecture now records the current Notification source key and ForecastSeries provenance field and links both C4/C5 inventories to the reconciliation. The closure evidence distinguishes physical constraints from service validation and records owners and prerequisites for remaining vertical and qualification work.

The scope is one create, two updates and zero deletes. Local verification covers eight exact correlation mappings, source and evidence anchors, all 26 distinct decision IDs, verification archive digests and XML results, documentation links and append-only history. Hosted acceptance on this documentation submission SHA remains pending. No downstream task, solver, release or deployment is selected.

### DM-REV-08 acceptance and DM-REV closure - 2026-11-30

DM-REV-08: COMPLETED for the registered documentation reconciliation and decision evidence review. Accepted submission SHA `3ce65b6db2fec3a993b90174d7f23a66b983f085`, parent `d80b20630fe8c7421edeb5118c5a7b64c4edea26`, tree `351751eac69597d36b1ffcb032ff43c4f1086191`. [HyFloAPI Build #144 attempt 1](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/46337009650) passed mandatory verify job 141579556654 on that exact SHA. This result resolves the pending submission-SHA CI entry for decision 14 in the [closure report](DM-REV-08-CLOSURE.md#decision-by-decision-disposition).

Verified the SHA-256 digest and ZIP integrity of verification artifact 15341256317 and inspected its XML reports. Java 25 Maven clean verify passed with 45 Surefire tests in 10 suites and 66 Failsafe tests in 11 isolated MySQL 8.4 suites, zero failures, errors, skips or reported flakes. JaCoCo and CycloneDX evidence was present. Verified JAR artifact 15341131610 was published. The optional security scan was skipped.

The registered three-file submission matches its scope. Rechecked eight correlation mappings against source, the 26 ordered decision IDs, relative documentation links and named archived test evidence. The prior roadmap and historical diagrams are preserved. DM-REV-01–08 are closed within their registered design, documentation and synthetic software verification scopes. The [remaining owner prerequisites](DM-REV-08-CLOSURE.md#gates-before-dependent-vertical-development) govern any dependent vertical work. Industrial qualification, a production or operational release and deployment remain separate decisions. No downstream vertical task is selected here.

Acceptance publication: append to `docs/ROADMAP.md` only (zero creates, one update, zero deletes). Commit `docs(roadmap): record DM-REV-08 acceptance and close reconciliation`. Verify append-only scope, parent, tree and blob, then stop after exact-SHA build startup.

### CI-01 verification split and integration sharding registration - 2026-11-30

Status: IN PROGRESS for registration. Owner request: review CI cost, test removal candidates and parallel execution, and separate documentation from code verification before selecting a vertical task. Baseline `b574ef137ac74e40ecfd49be645871c8e9b7caaa`, parent `3ce65b6db2fec3a993b90174d7f23a66b983f085`, tree `5f8e2f7acafd47e00dfc677d8e0a9ecaf0a8b223`. [Build #144](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/46337009650) accepted the identical executable tree. [Build #145](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/46338210009) was running on the roadmap-only baseline during the audit.

#### Measured baseline and test disposition

| Build | Verify job | Maven build step | MySQL XML suite time | Unit XML suite time |
|---|---:|---:|---:|---:|
| #141 | 9m 36s | 9m 12s | 8m 35s | 5.28s |
| #142 | 9m 33s | 9m 12s | — | — |
| #143 | 13m 06s | 12m 44s | 12m 11s | 4.79s |
| #144 | 10m 37s | 10m 18s | 9m 47s | 4.48s |

Verify and Maven durations are GitHub job/step wall times, exclusive of queue delays. XML totals are summed suite times. Builds #142–144 were documentation-only. Build #144 retained 45 unit and 66 integration cases. Its largest class, IdentityBootstrapIT, accounted for 316.374s across 20 cases. Its summed method times were 105.20s, leaving about 211.17s of class-level overhead, consistent with the Spring context rebuild and fresh-schema isolation used for each method. HyFloApiIT was the next largest at 52.88s.

Retain all cases. Model and persistence suites exercise different invariants and physical mappings. IdentityAuthenticationIT tests the live session and credential lifecycle. IdentityAuthorizationIT tests company authority, revocation and delegation with the same JWT. IdentityBootstrapIT exercises initialization, authority continuity, rollback, concurrency and history. Shared setup and common denial assertions do not establish redundancy. Keep per-method database isolation and the registered security, persistence and workflow checks.

#### Three-runner starting partition

Balance whole integration classes and distribute the 20 IdentityBootstrapIT methods across runners. Each matrix job gets a distinct GitHub-hosted runner, JVM and MySQL 8.4 Testcontainer lifecycle. Keep the existing test fixtures and Spring context reset rules. The following weights are modelled from Build #144 XML times, distributing the Bootstrap suite overhead equally across its methods. They are not hosted benchmark results.

| Runner | Whole classes | IdentityBootstrapIT methods | Estimated test load |
|---|---|---|---:|
| A | HyFloApiIT, EngineeringPersistenceIT, HistoricalSafetyRiskEvidenceIT | safelyChangesAssignedPlatformRolesWithProspectiveContinuity, consultsAuthorizedSecurityHistoryWithoutDisclosingOtherScopes, consultsOwnProfileAndChangesOnlyContactEmailWithLiveEvidence, managesPlatformRolesInUserManagementWithContinuity, createsRuntimeRoleDefinitionsAndEnforcesIndependentLiveAuthority, protectedSuspensionSerializesWithPlatformGrantRevocation, initializesExactlyOnceWithCompanyScopeAndAtomicRollback | 205s |
| B | IdentityAuthenticationIT, EvidenceAdmissionIT, OperationPersistenceIT, IntelligencePersistenceIT | reconcilesOnlySupportedDefinitionsThroughAuthorizedHttp, protectedLifecycleRejectsInvalidContinuityCandidatesAndBoundedReset, initializesFreshCompanyThroughHttpAndCannotReopen, configuresRolePermissionsWithLiveAuthorityAndPreservesDelegation, managesRoleLifecycleWithLiveAuthorityAndAtomicEvidence, protectedSuspensionSerializesWithPlatformRoleRetirement | 192s |
| C | IdentityAuthorizationIT, CoordinationPersistenceIT, SafetyPersistenceIT | protectedLifecycleRechecksSessionExpiryAfterBlockingTargetLock, assignsGroupRolesAndResolvesLiveInheritedAuthority, managesProtectedPlatformAccountsWithContinuityAndBoundedReset, managesGroupsAndMembershipsThroughHttp, protectedLifecyclePermitsIndependentOperatorsAndRejectsStaleBearer, protectedResetSerializesWithOldPasswordLoginAndRefresh, loginReadsCurrentCredentialAfterEarlierProviderRead | 191s |

#### Execution scope and acceptance

Implementation commit `ci: separate docs checks and shard MySQL verification`. Five updates/creates plus the roadmap, with zero deletes. Update `.github/workflows/build.yml`, `pom.xml` and `docs/ROADMAP.md`. Create `.github/ci/integration-shards.json`, `.github/ci/verify.py` and `docs/CI-VERIFICATION.md`. The GitHub workflow owns routing and job dependencies. The POM adds the scoped CI coverage aggregation configuration. The manifest owns shard selectors. The script checks routing, Markdown changes and XML case accounting. The CI guide documents execution and evidence. No production code, test method, database profile, dependency version or release configuration change.

- Use one push workflow. A push changing only regular Markdown files under `docs/` or root `README.md` runs lightweight documentation checks for affected files and relative links. Mixed changes, including workflow, POM, source, tests, configuration, scripts, AGENTS.md, or an unverifiable before/after diff, run full Java verification. Manual dispatch runs full verification, with optional OWASP behavior preserved and a documented branch/exact-SHA check. A documentation result never supplies Java/MySQL acceptance evidence. When a roadmap stage requires exact-SHA Java/MySQL proof for a Markdown-only change, dispatch full verification at that SHA while it is current and confirm the run's head SHA. Keep the workflow and aggregate gate discoverable under their existing names. Record the lane and actual evidence in the summary.
- Run the unit and package lane once. Run three Failsafe shards in parallel without repeating unit execution. Use the same source SHA, pinned Java/Maven and code compilation settings. Fail on an empty, failed, skipped or missing shard and retain shard reports on failure. Compare XML test identities to the source-side configured selectors and checked discovery inventory and verify full coverage exactly once across the shards. A test addition, removal or rename must update routing or fail the coverage check. Do not silently omit new integration tests. Preserve all 45 current unit and 66 current integration method identities in the first full run and in the baseline comparison.
- Merge JaCoCo execution data from unit and integration jobs against the same compiled class inputs. Preserve the combined report, effective POM, dependency tree, CycloneDX SBOM and verified JAR evidence. Publish the verified JAR only after successful full aggregation. Preserve the current permissions, pinned actions and optional dependency scan. The local unsharded Maven command remains available.
- Before claiming acceptance, prove docs-only, mixed and unavailable-diff routes, plus manual full dispatch. Verify a documentation-only run uses no Java/MySQL job and a full run retains the same test identities and mandatory evidence. Prove missing and duplicate XML cases fail aggregation and assert a shard failure prevents verified JAR publication. Record queue, job and step durations and aggregate runner time. Compare the full critical path with #141/#143/#144 and label speed estimates separately from observed results.

Registration publication: append to `docs/ROADMAP.md` only (zero creates, one update, zero deletes), commit `docs(roadmap): register CI-01 verification split`. Confirm the exact registration SHA's build starts and stop. Workflow implementation requires a subsequent Next and successful registration CI. Vertical development remains unselected.

### CI-01 implementation submission - 2026-11-30

Status: IN PROGRESS. Registration SHA `9e16dd7d81e7ff8a4fa72c377ecc1e12b64b79fe`, parent `b574ef137ac74e40ecfd49be645871c8e9b7caaa`, tree `58aa61fe0cd1fe78df45d911e1e034c381f5bfe8`. [Build #146](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/46338829146) passed on that exact registration SHA. Baseline [Build #145](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/46338210009) also passed.

Implemented the registered three creates and three updates. The push workflow routes verified Markdown-only changes to documentation checks, with full verification for code, mixed or uncertain changes and manual dispatch. The unit/package job builds the candidate and compiled inputs once. Three isolated MySQL jobs use those same inputs, and the aggregate gate requires exact report coverage, successful jobs and combined coverage before releasing verified JAR evidence. See [CI verification](CI-VERIFICATION.md) for exact-SHA dispatch and report layout.

Local checks passed: actionlint, workflow topology and POM XML, Markdown link checks, and routing fixtures for Markdown-only, mixed, unavailable ancestry, initial push, symlink and manual cases. Replay of Build #144 reports accounted for all 45 unit and 66 integration cases via contributions of 28, 22 and 16 integration cases. Missing, duplicate and failed report cases were rejected. Hosted end-to-end Maven/MySQL, merged coverage execution, docs-only and manual full runs, and measured savings remain acceptance gates. Vertical development remains unselected.

### CI-01 full-run verification and documentation-lane probe - 2026-11-30

Status: IN PROGRESS. [Build #147 attempt 1](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/46340602316) passed full verification on implementation SHA `502318ec97f489a4dc4e02a8335971d620a18f3b`, parent `9e16dd7d81e7ff8a4fa72c377ecc1e12b64b79fe`, tree `2957d37b2a8750d3020aa2caebf9b407c15e2923`. Route, unit/package, all three simultaneously scheduled integration jobs and aggregate verify succeeded. Documentation and the optional security scan were skipped.

Verified the SHA-256 digest and ZIP integrity of aggregate artifact 15342512228. Its XML cases match the exact 45 unit and 66 integration case identities in Build #144, each exactly once. Shards A, B and C passed 28, 22 and 16 cases respectively, with zero failures, errors, skips or reported flakes. Merged JaCoCo, CycloneDX SBOM, effective POM and dependency tree were present. Verified JAR artifact 15342512240 was published.

| Build #147 timing | Observed duration |
|---|---:|
| Run creation to route job start | 3s |
| Route job | 6s |
| Unit and package job (Maven step) | 68s (42s) |
| MySQL A job (shard step) | 266s (255s) |
| MySQL B job (shard step) | 303s (287s) |
| MySQL C job (shard step) | 211s (197s) |
| Aggregate verify job (case accounting and coverage step) | 20s (5s) |
| Critical path from route start to verify completion | 405s (6m 45s) |
| Sum of non-skipped job wall durations | 874s (14m 34s) |

The full critical path was 171s shorter than serial #141 (576s, 30%), 381s shorter than #143 (786s, 48%) and 232s shorter than #144 (637s, 36%). Summed job time increased by 237s versus #144. These are observed comparisons for one full sharded push.

This roadmap-only publication is the hosted documentation-lane probe. Scope: zero creates, one append-only update to `docs/ROADMAP.md`, zero deletes. Commit `docs(roadmap): record CI-01 full-run evidence and exercise docs lane`. On its exact SHA require route, documentation and aggregate verify success, unit/package and all integration jobs skipped, and no verified JAR or full reports. Stop after observing the push build start. A subsequent exact-SHA manual full dispatch and acceptance review remain pending. Vertical development remains unselected.

### CI-01 acceptance and closure - 2026-11-30

Status: COMPLETED for the registered CI routing, sharding and artifact gate. Accepted workflow implementation SHA `502318ec97f489a4dc4e02a8335971d620a18f3b` passed full push Build #147. The remaining two routes passed on exact probe SHA `20f13234bab0310cdf7f10bf4886f72dcba29b48`, parent `502318ec97f489a4dc4e02a8335971d620a18f3b`, tree `2ccb380f04e4a82bc23a39fa3490cee09b9cd6dc`.

| Route | Hosted evidence | Observed timing |
|---|---|---|
| Documentation push | [Build #148](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/46341506867) passed route, documentation and aggregate verify. Unit/package and integration were skipped. The run published zero artifacts. | 21s from run creation to completion, 18s from route start to verify completion. |
| Manual full | [Build #150](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/46342109580) completed successfully with event `workflow_dispatch` on the exact probe SHA. Unit/package, all three MySQL jobs and aggregate verify passed. Documentation and the optional security scan were skipped. Earlier manual Build #149 was cancelled and supplies no acceptance evidence. | 6m 08s from route start to verify completion, 42% shorter than serial Build #144. Non-skipped jobs totalled 13m 07s. |

The Build #150 verification archive 15342657721 matched its recorded SHA-256 digest and passed ZIP integrity verification. Compared against serial Build #144, all 45 unit and 66 MySQL integration case identities matched and ran exactly once. Shards A/B/C passed 28/22/16 cases with zero failures, errors, skips or reported flakes. The archive contained merged JaCoCo, CycloneDX SBOM, effective POM and dependency tree. Verified application JAR artifact 15342444451 was published. Build #147 and #150 observed critical paths were 6m 45s and 6m 08s, against 10m 37s for serial #144. The corresponding summed runner times were 14m 34s and 13m 07s, against 10m 37s for #144.

Mixed, unavailable-diff and malformed/missing/duplicated report behavior was checked in the registered local cases. The aggregate workflow requires successful full-lane jobs and successful evidence verification before the verified JAR step. Failure handling was checked by local negative fixtures and workflow inspection. No intentionally failing hosted run was dispatched for that check.

Acceptance publication: append to `docs/ROADMAP.md` only (zero creates, one update, zero deletes). Commit `docs(roadmap): accept CI-01 verification routes`. Verify append-only scope and observe the resulting documentation-lane build start. The next project stage is vertical task selection using the prerequisites in [DM-REV-08](DM-REV-08-CLOSURE.md#gates-before-dependent-vertical-development).

### DEV-01 native Windows MySQL metadata compatibility registration - 2026-11-30

Status: IN PROGRESS for registration. Owner's local development instance uses native Windows MySQL without Docker. The schema was freshly created with no application data. The operator verified `@@lower_case_table_names=1` and one unique index entry for `t_10_01_08.T_10_01_08_UK_03` on `F_03`. The Identity startup guard misses this existing index when it applies a binary comparison against the uppercase table name. Source inspection confirmed the same assumption in the Telemetry and Planning metadata queries.

Baseline `48d5552334b0c3ac1c48fda255b2bac1846e1c00`, parent `20f13234bab0310cdf7f10bf4886f72dcba29b48`, tree `dc58c2a4c0e4ace2cab78b76fb18567f9338c876`. [Documentation Build #151](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/46343331903) passed on the baseline. The accepted manual full run [Build #150](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/46342109580) proved the executable baseline on the existing MySQL CI configuration.

Implementation commit: `fix(persistence): honor MySQL table metadata casing`. Keep the uppercase identifiers declared in JPA, existing SQL DDL, constraint names and all shape and lifecycle checks. For metadata table-name comparisons use the server's canonical expectation: lowercase the expected identifier only for `@@lower_case_table_names=1`, and compare exact bytes against the returned name. Preserve exact matching on case-sensitive servers. Apply this to both source and referenced table names and to the former-catalog discovery check. Preserve current-database restrictions and all checks for index uniqueness and column nullability, FK targets and actions, and repair eligibility. Preserve Flyway deferral and existing schema/data.

| Operation | Exact path |
|---|---|
| Update | `src/main/java/dz/sh/hyflo/modules/foundation/identity/infrastructure/persistence/UserEmployeeReferenceConstraint.java` |
| Update | `src/main/java/dz/sh/hyflo/modules/operation/planning/infrastructure/persistence/PlanningReferenceConstraints.java` |
| Update | `src/main/java/dz/sh/hyflo/modules/operation/telemetry/infrastructure/persistence/TelemetryReferenceConstraints.java` |
| Create | `src/test/java/dz/sh/hyflo/MySqlMetadataCaseIT.java` |
| Update | `.github/ci/integration-shards.json` |
| Update | `docs/ROADMAP.md` |

Acceptance: full exact-SHA Build, including case-sensitive existing suites and `MySqlMetadataCaseIT.startsOnFreshLowercaseMetadataAndPreservesRequiredConstraints` registered in shard C. New test starts an isolated MySQL 8.4 initialized with `--lower-case-table-names=1` and an empty synthetic schema. Boot with the dev schema setting and assert successful schema checks, real lowercase table metadata and the exact Identity unique/FK, Telemetry FKs and Planning FK. Recheck the guards against altered metadata in a disposable fixture and confirm a missing or wrong uniqueness definition, wrong FK target/actions, and retired Telemetry catalogs are still rejected. Verify the expected XML case identities, evidence and JAR. Hosted lower-case semantics proof does not substitute for a startup observation on the owner's Windows instance.

Registration publication: append to `docs/ROADMAP.md` only, commit `docs(roadmap): register DEV-01 MySQL metadata casing fix`. Verify append-only scope and registration CI startup, then stop. Source implementation follows successful registration CI and Next.

### DEV-01 implementation submission - 2026-11-30

Status: IN PROGRESS. [Registration Build #152](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/46391344669) passed on `f070952beecdff2564b74407819f90ed50efe3a0`, parent `48d5552334b0c3ac1c48fda255b2bac1846e1c00`, tree `00d0f2eabc45f8c493d05add0398b31371928d71`.

Applied the registered one create and five updates. Identity, Telemetry and Planning normalize only expected metadata table names on MySQL mode 1, including referenced tables and retired catalog detection. Existing model names, DDL and constraint rules are preserved. Added the fresh lowercase-metadata dev startup and negative constraint test to shard C.

Local Java syntax parsing, shard inventory, changed path checks and roadmap preservation passed. Full Java 25 and MySQL execution remains pending hosted verification. No local Windows server was accessed or changed.

### DEV-01 hosted acceptance - 2026-11-30

Status: COMPLETED for the registered code and hosted compatibility scope. [HyFloAPI Build #153](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/46391992072) passed full verification on implementation SHA `e9e71733d2e7ad4a637545918826a184cbd245f3`, parent `f070952beecdff2564b74407819f90ed50efe3a0`, tree `6dded0f409ec03dc7387a9f11ec546cab8fcc097`. All three MySQL jobs and aggregate verify job 141759437169 passed. The optional security scan was skipped.

Verified the digest and XML evidence of artifact 15364222019. All 45 unit tests and 67 integration cases ran once with no failures, errors or skips. Shards A/B/C ran 28/22/17 cases with zero reported flakes. Shard C passed `MySqlMetadataCaseIT.startsOnFreshLowercaseMetadataAndPreservesRequiredConstraints` against isolated MySQL 8.4 initialized with `lower_case_table_names=1`. It exercised startup using the dev profile, Identity uniqueness and nullability, the four exact foreign keys, and rejection of missing or nonunique indexes, a wrong foreign-key target, a cascading deletion rule and a retired Telemetry catalog. JaCoCo, CycloneDX SBOM, effective POM and dependency tree were present. Verified JAR artifact 15363837553 was published.

Owner-side confirmation remains a clean start on the existing native Windows MySQL `hyflo_dev` schema and a successful application health response. The owner database was not accessed during verification. No database reset or migration is part of DEV-01. Vertical task selection remains separate.

Acceptance publication: append to `docs/ROADMAP.md` only. Commit `docs(roadmap): record DEV-01 hosted acceptance`. Verify append-only scope and observe the documentation-lane build start.

### DM-REV-09 equipment catalog ownership registration - 2026-12-01

Status: IN PROGRESS for registration. The owner requested removal of redundant manufacturer and equipment-type fields from the equipment record and its dependent sources. This task supersedes the optional unlinked-equipment fallback delivered under DM-REV-04, issue 9. Historical acceptance remains evidence for the behavior that was delivered at that point.

Baseline main `3ac7f3e359d2f46ac7f5dc03c2803e394d79aa8c`, parent `e9e71733d2e7ad4a637545918826a184cbd245f3`, tree `c8f5a53583b4435f4e3ce75f383fdc97977e7999`. Exact-SHA [HyFloAPI Build #154](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/46393230234) completed successfully. The DEV-01 acceptance entry records the full MySQL baseline. Current Engineering source stores equipment type directly, stores manufacturer and model number for the unlinked fallback, and delegates the three read accessors to the model when linked. The current Assets module has no Equipment HTTP contract to modify.

#### DM-REV-09 implementation scope

- EquipmentModel is the sole stored authority for EquipmentType, manufacturerPartyId and modelNumber. Equipment requires a model on construction and through a non-null restrictive same-module foreign key. Remove the three persistent Equipment fields and corresponding constructor arguments and compatibility checks. Retain read accessors for callers that derive those values from the model. Catalog definitions and manufacturer references remain business-configured in their current owners. Equipment attribute definitions retain their own equipment-type association because they apply across models.
- Keep Equipment table `T_30_02_05`. After `F_00`, use `F_01` code, `F_02` name, `F_03` serial number, `F_04` batch number, `F_05` manufacturing date, `F_06` decommissioning date, `F_07` retirement date, `F_08` owning organization, `F_09` required model (`T_30_02_05_FK_01` to `T_30_02_06.F_00`) and `F_10` required asset status (`T_30_02_05_FK_02` to `T_30_02_03.F_00`). Keep the unique code constraint, lifecycle checks, owner, serial and batch data, and downstream Equipment IDs. Use a fresh development schema for the renumbered mapping. A pre-change schema or populated dataset needs separately selected handling. No data conversion, reset or Flyway change is authorized here.
- Update the active architecture inventory and explain that source rows lacking an identified catalog model need reconciliation before Equipment creation. The baseline reference matrix and closure report remain historical snapshots. No public contract, seed data, workbook, CI or unrelated model changes are included.

Implementation commit `refactor(assets): make equipment model the catalog authority`. Exact allowlist (zero creates, four updates, zero deletes):

| Operation | Exact path |
|---|---|
| Update | `src/main/java/dz/sh/hyflo/modules/engineering/assets/domain/model/Equipment.java` |
| Update | `src/test/java/dz/sh/hyflo/EngineeringModelTest.java` |
| Update | `src/test/java/dz/sh/hyflo/EngineeringPersistenceIT.java` |
| Update | `docs/ARCHITECTURE.md` |

#### DM-REV-09 acceptance

- `EngineeringModelTest.enforcesRegisteredEngineeringInvariants` exercises required model rejection and derives manufacturer, type and model number through the linked catalog. Retain existing owner, status, chronology and other engineering invariants. Change assertions for duplicate inputs and unlinked Equipment to assertions for the new required association.
- `EngineeringPersistenceIT.mapsEveryEngineeringTableConstraintAndOwnerRepository` verifies the exact Equipment columns and the two named same-owner foreign keys against fresh MySQL. Assert that the model column is non-null, the target is exact and the schema has no direct Equipment type FK or legacy extra columns.
- `EngineeringPersistenceIT.roundTripsSyntheticEngineeringRecords` persists and reloads separately identified equipment instances sharing one model. Verify model-derived values, separate instance data, and continued resolution through EquipmentInstallation and EquipmentAttributeValue. `EngineeringPersistenceIT.roundTripsDistinctGasAndLiquidNetworksUsingSharedModels` keeps both scenarios, each with a catalog model, and retains existing topology and association assertions. Keep the existing test identities and shard routing. Full exact-SHA HyFloAPI Build with successful unit and all three MySQL jobs, aggregate verification and no new skips is required for acceptance.

Registration publication: append to `docs/ROADMAP.md` only (zero creates, one update, zero deletes). Commit `docs(roadmap): register DM-REV-09 equipment catalog ownership`. Verify append-only scope and exact-SHA registration CI startup. Source implementation follows successful registration CI and the next authorized implementation stage.

### DM-REV-10 Pipeline nominal dimensions and capacity storage registration - 2026-12-01

Status: IN PROGRESS for registration. The owner requested this topology amendment before source implementation. Remove Pipeline.outsideDiameterMm, Pipeline.wallThicknessMm and Pipeline.capacityUnitId, and rename Pipeline.nominalThicknessDesignation to Pipeline.nominalThickness. DM-REV-09 remains registered as the preceding implementation task. This registration selects no source changes.

Baseline main `a166b25765288ef1cca6eebbc63f93b80c3ef470`, parent `3ac7f3e359d2f46ac7f5dc03c2803e394d79aa8c`, tree `df001a25c1ba993e96fe9ad10f8336dd3d30e235`. Exact-SHA [HyFloAPI Build #155](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/46658228625) completed successfully for the DM-REV-09 registration. DM-REV-10 supersedes the Pipeline-level storage decision in the historical Topology envelope. Read the current mapping in [Architecture](ARCHITECTURE.md). Existing source has no Pipeline HTTP write or read contract.

#### DM-REV-10 implementation scope

- Keep required nominalDiameter and optional nominalThickness as designation strings with their existing length and blank validation. Remove the two Pipeline-level physical dimension arguments, columns and dependent checks. Physical dimensions still belong to PipelineSegment and continue to enforce the positive diameter and thickness and the internal-bore checks. A nominal designation does not supply a measured geometry value. Do not derive numeric segment geometry from a nominal label or alter simulation inputs.
- Store Pipeline.designCapacity and Pipeline.operatingCapacity as volumetric flow in the single system storage unit m³/h. Use the existing reference vocabulary `CUBIC_METRE_PER_HOUR` exercised in HyFloApiIT, exposed as a named constant in the Pipeline contract and documented as the unit for both amounts. Pipeline constructors accept amounts already expressed in that unit. Future import or API boundaries must normalize inputs before construction. No per-row unit selector or unit FK, no conversion or reinterpretation of existing data, and no change to capacity storage in other entities. Retain positive values, numeric precision and scale, and paired positive reference temperature and absolute pressure when provided. Reference conditions require at least one capacity amount. Preserve existing basis metadata without inferring gas reference conditions or liquid measurement conditions.
- On a fresh development schema, keep table `T_30_01_07` and conserve the code unique constraint and named foreign keys. Map `F_01–F_04` to code, name, nominalDiameter, nominalThickness. Map `F_05–F_06` to lengthM and roughnessMm, `F_07–F_10` to the existing four pressure fields in order, `F_11–F_12` to designCapacity and operatingCapacity, `F_13–F_14` to the two reference conditions in order, `F_15–F_18` to lifecycle dates in order, `F_19–F_21` to owner, manager and product IDs, `F_22–F_26` to material, exterior and interior coatings, departure and arrival IDs, and `F_27–F_29` to pipelineSystem, pipelineType and operationalStatus. Preserve same-entity downstream IDs and business validation outside the removed fields. A pre-change schema or dataset needs separately selected handling before use with the new field allocation.
- Update dependent test fixture constructors and the active architecture inventory. The historical baseline reference matrix remains an exact-SHA snapshot. No workbook, API, seed, workflow or migration edits are in scope.

Implementation commit `refactor(topology): simplify pipeline dimensions and capacity`. Dependencies: accepted Topology foundation and DM-REV-03 reference classification, then DM-REV-09 implementation and successful exact-SHA registration CI. Reconfirm the shared test files against live main before implementation. Exact allowlist (zero creates, six updates, zero deletes):

| Operation | Exact path |
|---|---|
| Update | `src/main/java/dz/sh/hyflo/modules/engineering/topology/domain/model/Pipeline.java` |
| Update | `src/test/java/dz/sh/hyflo/EngineeringModelTest.java` |
| Update | `src/test/java/dz/sh/hyflo/EngineeringPersistenceIT.java` |
| Update | `src/test/java/dz/sh/hyflo/HistoricalSafetyRiskEvidenceIT.java` |
| Update | `src/test/java/dz/sh/hyflo/OperationPersistenceIT.java` |
| Update | `docs/ARCHITECTURE.md` |

#### DM-REV-10 acceptance

- `EngineeringModelTest.enforcesRegisteredEngineeringInvariants`: verify required nominal diameter, optional and bounded nominal thickness, the fixed storage unit, capacities with valid optional paired reference conditions, rejection of zero or negative capacity and missing counterpart or orphan reference conditions, and remaining pressure and date invariants. Exercise the physical thickness versus diameter guard on PipelineSegment.
- `EngineeringPersistenceIT.mapsEveryEngineeringTableConstraintAndOwnerRepository`: verify fresh MySQL Pipeline columns and named FK targets, including absence of `F_30–F_32`, and preservation of PipelineSegment physical dimension mappings. `EngineeringPersistenceIT.roundTripsSyntheticEngineeringRecords` and `EngineeringPersistenceIT.roundTripsDistinctGasAndLiquidNetworksUsingSharedModels`: reload both nominal designations, exact capacity amounts and applicable reference conditions, and continue to verify segment geometry and existing relationships. Preserve the historical safety evidence and operation persistence fixture assertions.
- Require the full exact implementation-SHA build with successful unit, three MySQL and aggregate lanes, existing case identities retained, and zero new failures or skips. No local database reset or conversion is authorized by this registration.

Registration publication: append only to `docs/ROADMAP.md` (zero creates, one update, zero deletes). Commit `docs(roadmap): register DM-REV-10 pipeline catalog fields`. Verify the expected-head publication and exact-SHA documentation CI startup, then stop before implementation.

### DM-REV-11 pipeline length and system product ownership registration - 2026-12-01

Status: IN PROGRESS for registration. The owner requested removal of Pipeline.capacityReferenceTemperatureK, Pipeline.capacityReferencePressureBarAbsolute and Pipeline.productId, and replacement of Pipeline.lengthM with Pipeline.lengthKm. This follow-up supersedes the affected parts of DM-REV-10. Baseline main `35344beac31353624eb9ce96d3528e0c11b0d8ef`, parent `2cbd101ed553831af6c97237520434accda369d9`, tree `2a5f034b2a1f64c8425c4d25926069bf263b41a2`. Exact-SHA [HyFloAPI Build #157](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/46662810449) succeeded in unit/package, all three MySQL shards and aggregate verification on the combined DM-REV-09/10 implementation. See the current [Architecture](ARCHITECTURE.md) inventory.

#### DM-REV-11 implementation scope

- Pipeline stores required positive lengthKm as DECIMAL(19,6). Constructors receive actual kilometre values. Convert existing synthetic test fixtures from metres to kilometres. Keep PipelineSegment lengths and start/end chainage in metres. Compare segment end chainage to pipeline length multiplied by 1,000 with exact BigDecimal scaling and preserve the existing start/end ordering. A segment ending exactly at the pipeline limit is valid.
- PipelineSystem owns the optional product reference. Remove Pipeline's duplicate field and constructor argument and resolve product reads through the required PipelineSystem association. Remove the two capacity reference condition fields, constructor arguments and their dependent validation from Pipeline. Keep design and operating capacity positivity, decimal precision, and the fixed m³/h storage convention. This model does not infer or convert gas volume reference conditions. Leave fields and rules on other entities alone.
- Keep table `T_30_01_07`, `F_00` and the named code unique constraint. Keep `F_01–F_12` in their current order with `F_05` mapped to lengthKm. Map `F_13–F_16` to lifecycle dates, `F_17–F_18` to owner and manager, `F_19–F_23` to material, exterior and interior coatings, departure and arrival, and `F_24–F_26` to pipelineSystem, pipelineType and operationalStatus with their existing FK names. Preserve downstream pipeline IDs, segment geometry, pressure validations and lifecycle invariants. The renumbered mapping is for fresh development schemas. A prior schema, imported workbook or populated dataset requires separate handling. No database reset or migration is part of this scope.

Implementation commit `refactor(topology): store pipeline length in kilometres and inherit system product`. Depends on this registration's successful CI and the accepted DM-REV-10 implementation baseline. Exact allowlist (zero creates, seven updates, zero deletes):

| Operation | Exact path |
|---|---|
| Update | `src/main/java/dz/sh/hyflo/modules/engineering/topology/domain/model/Pipeline.java` |
| Update | `src/main/java/dz/sh/hyflo/modules/engineering/topology/domain/model/PipelineSegment.java` |
| Update | `src/test/java/dz/sh/hyflo/EngineeringModelTest.java` |
| Update | `src/test/java/dz/sh/hyflo/EngineeringPersistenceIT.java` |
| Update | `src/test/java/dz/sh/hyflo/HistoricalSafetyRiskEvidenceIT.java` |
| Update | `src/test/java/dz/sh/hyflo/OperationPersistenceIT.java` |
| Update | `docs/ARCHITECTURE.md` |

#### DM-REV-11 acceptance

- `EngineeringModelTest.enforcesRegisteredEngineeringInvariants` verifies positive fractional kilometre storage and rejection of absent, zero, negative or over-precision length. Verify a segment reaches the exact converted limit and rejection one metre beyond it and when end is at or before start. Preserve physical dimension, nominal designation, capacity, pressure and lifecycle checks.
- `EngineeringPersistenceIT.mapsEveryEngineeringTableConstraintAndOwnerRepository` checks the exact fresh MySQL columns `F_00–F_26` and the three named FK targets. The synthetic engineering and separate gas/liquid round trips verify kilometre values, exact metre-based segment chainage, capacities in the fixed unit, and product identity through each pipeline's system. Preserve the historical safety and operation fixture assertions. Require successful full exact-SHA Java/MySQL CI with the existing case identities and no new skips. Update the live architecture inventory and retain historical reference snapshots.

Registration publication: append only to `docs/ROADMAP.md`. Commit `docs(roadmap): register DM-REV-11 pipeline length and product ownership`. Confirm exact-SHA documentation CI startup and stop before source implementation.

### DM-REV-12 segment chainage and operational responsibility registration - 2026-12-02

Status: IN PROGRESS for registration. Owner selected the discussed Pipeline and PipelineSegment changes with Next. Baseline main `57e9199ee833bb48f46d0925e5de71d83ff30685`, parent `d1ec13e951c30c41bac2d851b34dcbb6fb9cf6af`, tree `fbe2588c6bf87b1df2131d6d5881825a335c9f97`. Exact-SHA [HyFloAPI Build #159](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/46669497038) completed successfully in unit/package, all three MySQL shards and aggregate verification, satisfying the hosted DM-REV-11 gate. This task supersedes its metre-based segment comparison. See the current [Architecture](ARCHITECTURE.md) inventory.

#### DM-REV-12 implementation scope

- In PipelineSegment rename lengthM, startPointM and endPointM to lengthKm, startPointKm and endPointKm. Retain DECIMAL(19,6), positive length and the invariant `0 ≤ startPointKm < endPointKm ≤ pipeline.lengthKm`. Keep physical segment length independent of the difference between chainage endpoints. Convert affected test fixtures to the new units. Coordinate.chainageM stays in metres. Compare it to segment bounds converted exactly from kilometres to metres and preserve the inclusive boundary checks.
- Pipeline owns the organization-unit owner reference. Remove PipelineSegment.ownerOrganizationUnitId and resolve segment ownership through Pipeline. Remove Pipeline.managerOrganizationUnitId. Add nullable PipelineSegment.managerOrganizationUnitId as a scalar Organization reference and reject nonpositive IDs when supplied. Distinct segments may name different managers, and several segments can share a manager. Leave unassigned draft managers null. The requirement for a manager on each published segment belongs to a future topology publishing workflow. The current revision evidence reader is outside this scope. Do not infer a manager from the owner or introduce a cross-module JPA association or scalar FK in this task.
- Rename Pipeline.roughnessMm to nominalRoughness. Retain decimal storage, millimetres, optionality and nonnegative validation. Keep PipelineSegment.roughnessMm as its own segment-level value.
- On a fresh development schema, keep Pipeline table `T_30_01_07`, map nominalRoughness to `F_06`, retain the owner at `F_17`, and remove the manager mapping. Map `F_18–F_22` to the existing material, exterior and interior coating, departure and arrival references in order, and `F_23–F_25` to pipelineSystem, pipelineType and operationalStatus with the existing named FKs. Keep PipelineSegment table `T_30_01_08`, map lengthKm, startPointKm and endPointKm to `F_05`, `F_07` and `F_08`, and replace the segment owner mapping at `F_14` with nullable managerOrganizationUnitId. Preserve the other segment mappings, unique keys, identities and association targets. Existing metre-valued data requires separate handling before use with these mappings. No migration, schema reset, workbook edit or API contract expansion is in scope.

Implementation commit `refactor(topology): store segment chainage in kilometres and segment management`. Dependencies: the DM-REV-11 implementation baseline and successful exact-SHA registration CI. Exact allowlist (zero creates, eight updates, zero deletes):

| Operation | Exact path |
|---|---|
| Update | `src/main/java/dz/sh/hyflo/modules/engineering/topology/domain/model/Pipeline.java` |
| Update | `src/main/java/dz/sh/hyflo/modules/engineering/topology/domain/model/PipelineSegment.java` |
| Update | `src/main/java/dz/sh/hyflo/modules/engineering/topology/domain/model/Coordinate.java` |
| Update | `src/test/java/dz/sh/hyflo/EngineeringModelTest.java` |
| Update | `src/test/java/dz/sh/hyflo/EngineeringPersistenceIT.java` |
| Update | `src/test/java/dz/sh/hyflo/HistoricalSafetyRiskEvidenceIT.java` |
| Update | `src/test/java/dz/sh/hyflo/OperationPersistenceIT.java` |
| Update | `docs/ARCHITECTURE.md` |

#### DM-REV-12 acceptance

- `EngineeringModelTest.enforcesRegisteredEngineeringInvariants`: exercise fractional kilometre storage, exact pipeline boundary, rejection beyond it and rejection of reversed or equal bounds. Confirm a segment length can differ from chainage span. Check coordinate bounds from a nonzero segment start, including exact metre equivalents and positions immediately outside them. Confirm nullable draft manager and rejection of zero or negative IDs. Verify retained pressure, roughness and geometry checks and the new nominal roughness getter.
- `EngineeringPersistenceIT.mapsEveryEngineeringTableConstraintAndOwnerRepository`: assert exact Pipeline columns `F_00–F_25` and named FK targets, exact PipelineSegment columns `F_00–F_21` and nullable manager at `F_14`. The existing synthetic and gas/liquid round trips must reload precise kilometre lengths and bounds, metre coordinates, nominal and segment roughness, and multiple segments on one pipeline with different managers and a shared owner resolved through Pipeline. Preserve historical safety and operation persistence assertion coverage and all test identities. Require full exact-SHA Java/MySQL CI and aggregate verification with no new skips.

Registration publication: append only to `docs/ROADMAP.md`. Commit `docs(roadmap): register DM-REV-12 segment chainage and management`. Verify exact-SHA CI startup and stop before source implementation.

#### DM-REV-12 owner correction before implementation - 2026-12-02

The owner corrected two scope items. This amendment supersedes the earlier coordinate-unit and Pipeline roughness-type decisions. Baseline registration `96daeb51969826be7889396e334323a58669add7`, parent `57e9199ee833bb48f46d0925e5de71d83ff30685`, tree `975b582a2238228152cd25a73cc0dad51072fdd6`. Exact-SHA [HyFloAPI Build #160](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/46840305841) passed.

- Coordinate: rename `chainageM` to `chainageKm`. Keep `T_30_01_09.F_05` nullable `DECIMAL(19,6)`. Validate nonnegative supplied chainage against the inclusive segment start and end in kilometres directly. Convert coordinate fixtures from metres to kilometres. Retain latitude, longitude and elevation semantics, including metre-based `elevationM`.
- Pipeline: map optional `nominalRoughness` as Java `String` and `VARCHAR(160)` at `T_30_01_07.F_06`. Reject blank or overlength text when supplied, consistent with other Pipeline designations. Accept descriptive values without numeric parsing or a field-level unit assumption. Segment `roughnessMm` retains its numeric mapping and validation.
- Replace the earlier coordinate and nominal-roughness acceptance checks with fractional kilometre readback, exact inclusive bounds and rejection immediately outside them, preservation of null chainage, text and null roughness readback, and rejection of blank and overlength roughness. Confirm physical column types and retain the segment management, ownership and geometry checks.

Implementation retains the registered eight-path allowlist and commit message. Publish this owner correction as an append-only roadmap commit `docs(roadmap): correct DM-REV-12 coordinate units and roughness type`. Confirm exact-SHA CI startup and stop before source implementation. The corrected registration must pass before the next implementation stage.

### DM-REV-13 graph identity and facility capacity registration - 2026-12-02

The owner directed that nodes and connections represent topology, with business data owned by Facility, Pipeline and PipelineSegment. The owner also requested Facility.nominalCapacity, removal of Facility.capacityUnitId, and addition of Facility.managerOrganizationUnitId.

Baseline main `6c057a719b3ff31e0168939dfcde09468cc2e275`, parent `7a365c418d08376d8eeb6b230f66607b831ef0bf`, tree `ba9d49279104516149cb0156c621ded5984ef5eb`. Exact-SHA [HyFloAPI Build #162](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/46841460822) succeeded in unit/package, all three MySQL shards and aggregate verification. The hosted DM-REV-12 acceptance gate is satisfied.

#### Implementation scope

- TopologyNode retains its primary key, stable code, graph label and optional Facility reference. Remove the duplicated location and operational status fields. A linked Facility owns site attributes. A standalone node retains its graph identity. Keep the existing node ID and target vocabulary used by published revision evidence, planning nominations and simulation input validation.
- TopologyConnection retains its code, system membership, endpoint IDs, optional segment reference, connection type and flow direction. Type and direction define how the edge participates in the graph. Remove nominalCapacity, capacityUnitId and operationalStatus. Keep the no-self-loop and same-system segment validation, and allow logical edges without segments. Engineering and operating attributes stay on Facility, Pipeline and PipelineSegment. Revision membership and accepted evidence readers retain their current contracts.
- Rename Facility.capacity to optional nominalCapacity, retain positive DECIMAL(19,6) validation, and remove capacityUnitId and the paired validation. Define the value as nominal volumetric throughput with the system storage unit m³/h, using the same `CUBIC_METRE_PER_HOUR` convention as Pipeline. Storage volume has a different dimension and is outside this field's contract. Input values must have the stated unit before construction. Do not infer or convert any existing values. Preserve the required owner and add an independent nullable manager scalar OrganizationUnit reference, rejecting nonpositive IDs when supplied. Keep the existing cross-module scalar reference convention. The manager does not default to the owner.
- Fresh-schema physical mappings. Node `T_30_01_10` uses `F_00–F_03` for ID, code, name and Facility ID, with the existing unique code and zero same-module FKs. Connection `T_30_01_11` keeps ID and code at `F_00–F_01`, and uses `F_02–F_07` for system, from-node, to-node, optional segment, connection type and flow direction. Keep FK names 01–06 and change the existing unique constraint columns to `F_02,F_01`. Facility `T_30_02_04` uses `F_03` for nominalCapacity, `F_08–F_11` for location, required owner, optional manager and supplier, and retains all other mappings and names. This is a fresh development schema change. No migration or reset, supplier redesign, workbook edits or endpoint expansion is selected.

Implementation commit `refactor(engineering): separate topology graph from facility business data`. Execute after the exact registration SHA passes CI. Exact allowlist (zero creates, seven updates, zero deletes):

| Operation | Exact path |
|---|---|
| Update | `src/main/java/dz/sh/hyflo/modules/engineering/topology/domain/model/TopologyNode.java` |
| Update | `src/main/java/dz/sh/hyflo/modules/engineering/topology/domain/model/TopologyConnection.java` |
| Update | `src/main/java/dz/sh/hyflo/modules/engineering/assets/domain/model/Facility.java` |
| Update | `src/test/java/dz/sh/hyflo/EngineeringModelTest.java` |
| Update | `src/test/java/dz/sh/hyflo/EngineeringPersistenceIT.java` |
| Update | `src/test/java/dz/sh/hyflo/EvidenceAdmissionIT.java` |
| Update | `docs/ARCHITECTURE.md` |

#### Acceptance

- Extend existing engineering model and persistence cases to check a Facility with nominal throughput and distinct manager and owner, null manager and capacity, rejection of nonpositive manager or capacity, a Facility-backed node and a standalone node, and a physical edge and a logical edge. Keep graph invariants and verify the declared exact columns, key ordering and FK targets on fresh MySQL. Verify gas/liquid round-trip connectivity, segment links and direction.
- Update node fixture constructors in EvidenceAdmissionIT. Retain exact node identity, published membership, authority and negative evidence assertions. Preserve all existing verification case identities and require exact-SHA full Java and MySQL CI with no new skips. Update active architecture and preserve historical snapshots.

Registration publication appends only to `docs/ROADMAP.md`. Commit `docs(roadmap): register DM-REV-13 topology and facility boundaries`. Confirm exact-SHA CI startup and stop before source implementation.

### DM-REV-14 nominal pipeline material and segment coatings registration - 2026-12-02

The owner requested an optional nominal material description on Pipeline and segment-specific material and coating references. Baseline main `b9f1e4198deb323d1ea8076fa7719f71e8db9c1b`, parent `73d16142c2ef21809f9e35dbda91e5a5973b7e23`, tree `fca85d61b5b12dae9feb21e816316b30dfaf128e`. Exact-SHA [HyFloAPI Build #164](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/46845687435) succeeded in the unit/package, three MySQL and aggregate verification lanes, satisfying the hosted DM-REV-13 gate.

- Replace Pipeline.constructionMaterialId with optional String nominalConstructionMaterial. Use VARCHAR(160), and reject blank or longer supplied values consistently with the other Pipeline designations. This is a pipeline-level description. Remove Pipeline.exteriorCoatingId and Pipeline.interiorCoatingId. PipelineSegment retains its three independently assigned ID references and their existing validation. Do not infer or populate segment material or coatings from the nominal description.
- Fresh-schema mapping for `T_30_01_07`: retain `F_00–F_16`; map nominalConstructionMaterial to `F_17`, ownerOrganizationUnitId to `F_18`, departureFacilityId and arrivalFacilityId to `F_19–F_20`, and pipelineSystem, pipelineType and operationalStatus to `F_21–F_23` with their existing FK names. Retain primary and unique keys and existing invariants. Preserve PipelineSegment mappings and historical evidence. A previous development schema needs separate handling. No workbook, migration, database reset or API expansion is selected.

Implementation commit `refactor(topology): keep nominal pipeline material and segment coatings`. Exact allowlist (zero creates, six updates, zero deletes):

| Operation | Exact path |
|---|---|
| Update | `src/main/java/dz/sh/hyflo/modules/engineering/topology/domain/model/Pipeline.java` |
| Update | `src/test/java/dz/sh/hyflo/EngineeringModelTest.java` |
| Update | `src/test/java/dz/sh/hyflo/EngineeringPersistenceIT.java` |
| Update | `src/test/java/dz/sh/hyflo/HistoricalSafetyRiskEvidenceIT.java` |
| Update | `src/test/java/dz/sh/hyflo/OperationPersistenceIT.java` |
| Update | `docs/ARCHITECTURE.md` |

Acceptance uses existing case identities. The model test accepts a description and null and rejects blank and overlength text. The persistence tests verify the exact Pipeline columns `F_00–F_23`, VARCHAR(160) nullability, unchanged named FK targets and unique code, and independently assigned segment material and coatings on two segments of one pipeline. Round-trip the nominal text and null. Preserve topology, historical safety and operation evidence assertions. Require full exact-SHA Java and MySQL CI with all existing verification cases. Update the active architecture inventory and preserve historical reference snapshots.

Publish registration as an append-only change to `docs/ROADMAP.md` using `docs(roadmap): register DM-REV-14 nominal pipeline material`. Observe exact-SHA CI startup and stop. Source implementation follows successful registration CI.

### DM-REV-15 Facility code slash separator registration - 2026-12-02

The owner requested that Facility validation accept the code `SP1-OZ1/OZ2`. Baseline main `867757d3b819e8dec91781a0cb909a0b85370df5`, parent `62f7e5919bf4fd77d1e0716835f316b9882cdf3a`, tree `1ee2c84be7dd9aa65b46446a17d60cbb5bae2eba`. Exact-SHA [HyFloAPI Build #166](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/46852802234) passed unit/package, all three MySQL integration shards and aggregate verification. The optional security scan was skipped.

Facility owns its immutable code. Extend its existing constructor rule to recognize slash-separated components, preserving the first-letter rule, existing characters in legacy codes, trim and uppercase normalization and the 64-character maximum for the entire code. Each component after a slash starts with an ASCII letter or digit. Reject a leading, trailing or repeated slash, internal whitespace and punctuation outside the permitted set. Preserve `T_30_02_04.F_01`, its unique key, relationships and authorization boundaries. This change needs no schema migration. There is no current Assets Facility HTTP controller or request validator. The registered scope is Facility only.

Implementation commit `fix(assets): allow slash-separated facility codes`. Exact allowlist (zero creates, three updates, zero deletes):

| Operation | Exact path |
|---|---|
| Update | `src/main/java/dz/sh/hyflo/modules/engineering/assets/domain/model/Facility.java` |
| Update | `src/test/java/dz/sh/hyflo/EngineeringModelTest.java` |
| Update | `src/test/java/dz/sh/hyflo/EngineeringPersistenceIT.java` |

Extend `enforcesRegisteredEngineeringInvariants` to accept `SP1-OZ1/OZ2` and its trimmed lowercase input, preserving the slash in the normalized code. Accept the existing legacy fixture and a valid 64-character composite code. Reject a 65-character code, a numeric first character, leading/trailing/doubled slashes, internal spaces and unsupported punctuation. Extend `roundTripsSyntheticEngineeringRecords` to persist and reload the exact slash-containing code on fresh MySQL. Retain the existing physical mapping, key and relationship assertions, test case identities and verification inventory. Acceptance requires successful exact-SHA HyFloAPI Build unit/package, all three MySQL integration shards and aggregate verification.

Registration appends only to `docs/ROADMAP.md` with commit `docs(roadmap): register DM-REV-15 facility code validation`. Confirm exact-SHA CI startup and stop. Source implementation follows successful registration CI.

### DM-REV-16 Topology code slash separator registration - 2026-12-02

The owner requested the same slash-separated code rule as DM-REV-15 for Pipeline, PipelineSystem and PipelineSegment. Baseline main `3540f95bd0a1c53d6c2fe235b0731060f3b9681b`, parent `ef545a30a9372cd34b336d2676d421ef18e17077`, tree `1262308a9d0f1aa20d63a06c1402767fb395b9c8`. Exact-SHA [HyFloAPI Build #168](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/46899376998) passed unit/package, all three MySQL integration shards and aggregate verification. This satisfies the technical acceptance gate for the DM-REV-15 Facility change. The optional security scan was skipped.

Apply the Facility code grammar to the three Topology constructors. Preserve trim and uppercase normalization, a first ASCII letter, the legacy character set and a maximum of 64 characters across the entire normalized code. Allow slash-separated components, each subsequent component starting with an ASCII letter or digit. Reject leading, trailing or repeated slashes, internal whitespace and punctuation outside the allowed set. Preserve the slash verbatim after normalization. Keep the existing code columns and unique keys, including PipelineSegment uniqueness within its parent Pipeline. This is a domain validation change with no schema migration, workbook change, new API or change to other code validators.

Implementation commit `fix(topology): allow slash-separated pipeline codes`. Exact allowlist (zero creates, five updates, zero deletes):

| Operation | Exact path |
|---|---|
| Update | `src/main/java/dz/sh/hyflo/modules/engineering/topology/domain/model/Pipeline.java` |
| Update | `src/main/java/dz/sh/hyflo/modules/engineering/topology/domain/model/PipelineSystem.java` |
| Update | `src/main/java/dz/sh/hyflo/modules/engineering/topology/domain/model/PipelineSegment.java` |
| Update | `src/test/java/dz/sh/hyflo/EngineeringModelTest.java` |
| Update | `src/test/java/dz/sh/hyflo/EngineeringPersistenceIT.java` |

Extend `enforcesRegisteredEngineeringInvariants` for each of the three models. Accept `OZ1/OZ2` for PipelineSystem and Pipeline and `S01-OZ1/OZ2` for PipelineSegment. Verify normalization from trimmed lowercase input, legacy codes, letter or digit starts after a slash, and a valid composite at 64 characters. Reject a 65-character code, a nonletter first character, leading/trailing or doubled slashes, a punctuation-led component, internal spaces and unsupported punctuation. Extend `roundTripsSyntheticEngineeringRecords` to persist and reload all three slash-containing codes exactly from fresh MySQL and verify their existing associations. Preserve the existing physical mapping, uniqueness and verification cases. Acceptance requires exact-SHA HyFloAPI Build success in unit/package, all three MySQL integration shards and aggregate verification.

Registration appends only to `docs/ROADMAP.md` with commit `docs(roadmap): register DM-REV-16 topology code validation`. Confirm exact-SHA CI startup and stop. Source implementation follows successful registration CI.

### DM-REV-17 EquipmentModel code slash separator registration - 2026-12-03

The owner requested slash support for Assets codes. The current Facility validator already accepts slash-separated components. EquipmentModel is the affected validator for codes including `LM2500/PGT25`, `PCL603/2`, and `DVDS12x14x14.1/2R/H`. Baseline main `342ff6291a8f6c285e26c128e2cbd8195d7ecd00`, parent `20e35aa14e54cea2bfb86385cc7eb9bde7d008c5`, tree `49503b5260c95eab8c0289d3935458ea5dc2946a`. Exact-SHA [HyFloAPI Build #170](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/46901402954) passed unit/package, all three MySQL integration shards and aggregate verification. This satisfies the technical CI gate for DM-REV-16. The optional security scan was skipped.

Apply the existing Facility code grammar to the EquipmentModel constructor. Preserve trim and uppercase normalization, the initial ASCII letter, the existing characters within components, and the 64-character maximum across the complete normalized code. A slash separates components and the next component begins with an ASCII letter or digit. Preserve slash characters after normalization. Reject leading, trailing or repeated slashes, internal whitespace, disallowed punctuation and numeric-leading codes such as `12/16LPLD19`. Preserve `T_30_02_06.F_01`, manufacturer-scoped uniqueness `T_30_02_06_UK_01`, modelNumber and Equipment's model reference. This is an EquipmentModel domain validation change. There is no current EquipmentModel HTTP controller or request validator. No schema migration, workbook edit or change to another code validator is needed.

Implementation commit `fix(assets): allow slash-separated equipment model codes`. Exact allowlist (zero creates, three updates, zero deletes):

| Operation | Exact path |
|---|---|
| Update | `src/main/java/dz/sh/hyflo/modules/engineering/assets/domain/model/EquipmentModel.java` |
| Update | `src/test/java/dz/sh/hyflo/EngineeringModelTest.java` |
| Update | `src/test/java/dz/sh/hyflo/EngineeringPersistenceIT.java` |

Extend `enforcesRegisteredEngineeringInvariants` to accept the representative codes above with an initial letter, a trimmed lowercase form, a legacy code, and a 64-character composite code. The numeric-leading example remains rejected, along with a 65-character code, malformed slashes, a component beginning with punctuation, internal whitespace and unsupported punctuation. Extend `roundTripsSyntheticEngineeringRecords` to persist and reload a slash-containing EquipmentModel code exactly from fresh MySQL and verify the existing manufacturer and Equipment associations and model designation. Preserve physical mapping, unique keys and verification case identities. Acceptance requires exact-SHA HyFloAPI Build success in unit/package, all three MySQL integration shards and aggregate verification.

Registration appends only to `docs/ROADMAP.md` with commit `docs(roadmap): register DM-REV-17 equipment model code validation`. Confirm exact-SHA CI startup and stop. Source implementation follows successful registration CI.

### DM-REV-18 Digit-leading EquipmentModel codes registration - 2026-12-03

The owner approved digit-leading Assets equipment model codes after `T_30_02_06` rows 33, 35 and 36 exposed the first-character restriction. Baseline main `363c58935778c6ca49c27d610499efe143ddc338`, parent `1cff6cd2a72b53fddf0070bdd2023b8409120ad5`, tree `59145c3d78b4863fc8177fbafe087749d83fef30`. Exact-SHA [HyFloAPI Build #172](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/47073273646) passed unit/package, all three MySQL integration shards and aggregate verification, satisfying the technical CI gate for DM-REV-17. The approved synthetic corrections to `T_30_02_09` are a separate workbook deliverable.

In the EquipmentModel constructor, allow an ASCII letter or digit at the start of the normalized code. Preserve trimming, uppercase normalization, the existing slash component grammar, allowed characters and the 64-character maximum across the full code. Keep `T_30_02_06.F_01`, manufacturer-scoped uniqueness `T_30_02_06_UK_01`, modelNumber and Equipment's model association. No schema or API change is required.

Implementation commit `fix(assets): allow digit-leading equipment model codes`. Exact allowlist (zero creates, three updates, zero deletes):

| Operation | Exact path |
|---|---|
| Update | `src/main/java/dz/sh/hyflo/modules/engineering/assets/domain/model/EquipmentModel.java` |
| Update | `src/test/java/dz/sh/hyflo/EngineeringModelTest.java` |
| Update | `src/test/java/dz/sh/hyflo/EngineeringPersistenceIT.java` |

Extend `enforcesRegisteredEngineeringInvariants` to accept `12/16LPLD19`, `20x20x38KXHOH-25` (stored as `20X20X38KXHOH-25`), `18QLC25`, a three-digit code, and a digit-leading 64-character code. Keep the existing letter-led and slash examples. Reject `/12`, `12/`, `12//16`, `12/-16`, `12 16`, `12@16`, and a digit-leading 65-character code. Extend `roundTripsSyntheticEngineeringRecords` to persist and reload `12/16LPLD19` from fresh MySQL and verify its exact code, modelNumber, manufacturer and Equipment association. Preserve existing key and association checks. Acceptance requires exact-SHA HyFloAPI Build success in unit/package, all three MySQL integration shards and aggregate verification.

Registration appends only to `docs/ROADMAP.md` with commit `docs(roadmap): register DM-REV-18 digit-leading equipment model codes`. Confirm exact-SHA CI startup and stop. Source implementation follows successful registration CI.

### DM-REV-19 Numeric PartyAddress postal codes registration - 2026-12-03

The owner requested support for numeric-only PartyAddress postal codes and approved the rest of the Party workbook scope. The reviewed workbook has 86 synthetic addresses and 94 synthetic contact points. This approval leaves the five previously flagged country mappings unchanged and does not constitute database import acceptance. Baseline main `59ec29f3742777f1ecdb2f9ad6b0ad6f59a543f3`, parent `dff3b17b6a87e9796a988e7af74632fe8699fa7e`, tree `d3e161db3fdcfb08a501690a93637d63cb767941`. Exact-SHA [HyFloAPI Build #174](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/47076432552) passed unit/package, all three MySQL integration shards and aggregate verification, satisfying the technical CI gate for DM-REV-18.

Extend `PartyAddress.postalCode` to also accept ASCII digit-only strings after existing normalization. Preserve letter-led formats, optional null, trimming, uppercase normalization, a maximum of 64 characters, and the current rejection of blank strings and punctuation outside the legacy rule. Preserve leading zeroes through the existing string mapping to `T_30_03_06.F_02` and keep all PartyAddress relationships. This stage has no schema, API, other validator or workbook changes.

Implementation commit `fix(party): accept numeric postal codes`. Exact allowlist (zero creates, three updates, zero deletes):

| Operation | Exact path |
|---|---|
| Update | `src/main/java/dz/sh/hyflo/modules/engineering/party/domain/model/PartyAddress.java` |
| Update | `src/test/java/dz/sh/hyflo/EngineeringModelTest.java` |
| Update | `src/test/java/dz/sh/hyflo/EngineeringPersistenceIT.java` |

Extend `enforcesRegisteredEngineeringInvariants` to accept and retain `16000`, `01000`, the trimmed input ` 01000 `, a 64-character digit-only string, optional null, and ` ab-12 ` normalized to `AB-12`. Reject blanks, 65 digits, embedded whitespace, `16000/1234`, `-16000`, and non-ASCII digits. Extend `roundTripsSyntheticEngineeringRecords` to persist and reload `01000` from fresh MySQL and verify its exact string and linked Party. Preserve existing test identities and mapping checks. Acceptance requires exact-SHA HyFloAPI Build success in unit/package, all three MySQL integration shards and aggregate verification.

Registration appends only to `docs/ROADMAP.md` with commit `docs(roadmap): register DM-REV-19 numeric postal codes`. Confirm exact-SHA CI startup and stop. Source implementation follows successful registration CI.

### R01 — C1–C3 test seed acceptance registration - 2026-12-03

Status: IN PROGRESS for registration. Owner `Next` selected the registration stage after [Build #178](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/47107852978) passed on `571c5f9fdd38cd422dd2f88ee9fcf2a0c229bab1`. Register the [R01 implementation envelope](API_Roadmap_Details.md#r01--validate-the-c1c3-seed-on-fresh-mysql) for fresh MySQL seed verification. Proceed to implementation only on a subsequent `Next` after registration CI succeeds.

### R01 — C1–C3 test seed acceptance - 2026-12-03

Status: COMPLETED for the isolated synthetic scenario. [Build #180](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/47110278606) passed on `405159b80e4f8df681c1d8441052a28890e3161f`. Acceptance and its boundaries are recorded in the [R01 envelope](API_Roadmap_Details.md#r01-acceptance--2026-12-03). The next delivery item is HyFloWEB R02 envelope registration.

### R03 — Authorized operating scope list registration - 2026-12-05

Status: IN PROGRESS for registration. Owner `Next` selected the [R03 implementation envelope](API_Roadmap_Details.md#r03--list-authorized-operating-scopes) after the API baseline and WEB-CI-01 closure checks passed. Proceed to implementation only on a subsequent `Next` after registration CI succeeds.

### R03 — Authorized operating scope list acceptance - 2026-12-06

Status: COMPLETED for API development acceptance. [HyFloAPI Build #185](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/47538695067) passed on `f69d56f4e25ce05d9d5955e6d2f091410de56698` with unit/package, all three MySQL integration shards and aggregate verification. The [R03 acceptance record](API_Roadmap_Details.md#r03-acceptance--2026-12-06) records the evidence and limits. The next delivery stage is HyFloWEB R04 envelope registration for the operating scope selector.

### R05 — Scoped Overview inventory registration - 2026-12-06

Status: IN PROGRESS for registration. Owner `Next` selected the [R05 implementation envelope](API_Roadmap_Details.md#r05--return-scoped-overview-inventory-counts) after [HyFloAPI Build #187](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/47633178652) and [HyFloWEB Build #21](https://github.com/CHOUABBIA-AMINE/HyFloWEB/actions/runs/47633176486) passed on the R04 closure heads. Proceed to implementation only on a subsequent `Next` after registration CI succeeds.

### R05 — Scoped Overview inventory acceptance - 2026-12-06

Status: COMPLETED for API development acceptance. [HyFloAPI Build #189](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/47637836636) passed on `dda008f6ea447f53fc174f4b4c89428b9d2392e4` with unit/package, all three MySQL integration shards and aggregate verification. The [R05 acceptance record](API_Roadmap_Details.md#r05-acceptance--2026-12-06) records the verified scope. The next delivery stage is R06 envelope registration for the scoped Network graph and asset reads.

### R06 — Scoped Network graph and asset reads registration - 2026-12-06

Status: IN PROGRESS for registration. Owner `Next` selected the [R06 implementation envelope](API_Roadmap_Details.md#r06--return-the-scoped-network-graph-and-asset-reads) after [HyFloAPI Build #190](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/47638533180) and [HyFloWEB Build #22](https://github.com/CHOUABBIA-AMINE/HyFloWEB/actions/runs/47638536002) passed on the R05 closure heads. The graph reads current Topology records and reports the latest published system revision as a separate reference. Historical graph reconstruction remains open. Proceed on a subsequent `Next` after registration CI succeeds.

### R06 — Scoped Network graph and asset reads acceptance - 2026-12-06

Status: COMPLETED for API development acceptance. [HyFloAPI Build #192](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/47639395466) passed on `9fa04b8246108b7a9c5ee004ef1f71010a2f4c43` with unit/package, all three MySQL integration shards and aggregate verification. See the [R06 acceptance record](API_Roadmap_Details.md#r06-acceptance--2026-12-06) for verified behavior and the publication reference boundary. The next delivery stage is HyFloWEB R07 envelope registration.

### R07.2.1 — Scoped route geometry and elevation registration - 2026-12-06

Status: IN PROGRESS for registration. Owner `Next` selected the [R07.2.1 implementation envelope](API_Roadmap_Details.md#r0721--read-scoped-route-geometry-and-elevation) after [HyFloAPI Build #197](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/47652779342) and [HyFloWEB Build #30](https://github.com/CHOUABBIA-AMINE/HyFloWEB/actions/runs/47652776675) passed. The selected scope covers the protected pipeline selector and the shared read for the Network map and elevation profile. Proceed to implementation on a subsequent `Next` after registration CI succeeds.

### R07.2.1 — Scoped route geometry and elevation acceptance - 2026-12-06

Status: COMPLETED for API development acceptance. [HyFloAPI Build #199](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/47654038781) passed on `bb283d776aad0a9b26cc46c24cb61b97945ed842` with unit/package, all three MySQL integration shards and aggregate verification. The [R07.2.1 acceptance record](API_Roadmap_Details.md#r0721-acceptance--2026-12-06) records the verified HTTP evidence and the contract pin for the map and elevation profile. The next Network stage is HyFloWEB R07.2.2 envelope registration after the acceptance documentation checks pass.

### R07.3.2 — Coordinate provenance and scoped geometry registration - 2026-12-06

Status: IN PROGRESS for registration. Owner `Next` selected the [R07.3.2 assessment envelope](API_Roadmap_Details.md#r0732--assess-coordinate-provenance-and-scoped-geometry) after [HyFloAPI Build #204](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/47701735609) and [HyFloWEB Build #41](https://github.com/CHOUABBIA-AMINE/HyFloWEB/actions/runs/47701732916) passed on the R07.3.1 closure heads. The assessment will establish provenance semantics and measure the existing scoped list and geometry reads for the first system map. Execute the assessment on a subsequent owner `Next` after registration CI succeeds.

### R07.3.2 — Coordinate provenance and scoped geometry acceptance - 2026-12-07

Status: COMPLETED for development acceptance. [Build #206](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/47703137810) passed on assessment commit `57992fb539bb7912b32c6ea127412c7c9ae713da`. The [R07.3.2 acceptance record](API_Roadmap_Details.md#r0732-acceptance--2026-12-07) pins the existing scoped reads and records the reuse decision, MySQL evidence and the limitation on geographic placement with unspecified coordinate reference. After both acceptance documentation checks pass, the next owner `Next` selects R07.3.3 WEB envelope registration.

### R07.3.4 — Geolocated facilities and classification registration - 2026-12-07

Status: IN PROGRESS for registration. Owner `approved next` selected the [R07.3.4 assessment envelope](API_Roadmap_Details.md#r0734--assess-geolocated-facilities-and-classification) after [HyFloAPI Build #208](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/47780278941) and [HyFloWEB Build #45](https://github.com/CHOUABBIA-AMINE/HyFloWEB/actions/runs/47780274506) passed on the R07.3.3 closure heads. Assess protected facility coordinates, station and terminal classification, existing inspector IDs and pipeline product authority. Execute the assessment on a subsequent owner `Next` after registration CI succeeds.

### R07.3.4 — GIS metadata contract disposition and implementation envelope - 2026-12-07

Status: IN PROGRESS. Owner `Next` selected the contract disposition after [Build #210](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/47783546948) passed on [the assessment](R07_3_4_GIS_METADATA_CONTRACT.md). Reuse protected inspector IDs and classification and retain unknown pipeline product. The [implementation envelope](API_Roadmap_Details.md#r0734--implement-protected-facility-location-and-reference) registers one additive facility-location read with Reference-owned horizontal provenance. Execute only after this documentation check passes and the owner explicitly approves the registered Reference schema scope. R07.3.4 stays open pending implementation evidence and acceptance.

### R07.3.4 — Simplified facility map display scope - 2026-12-07

Status: IN PROGRESS. The owner narrowed this increment to displaying pipelines and assets. The [revised implementation envelope](API_Roadmap_Details.md#r0734--expose-recorded-facility-coordinates-for-map-display) supersedes the proposed provenance schema and approval gate. Expose existing recorded facility coordinates as a nullable pair using the existing protected asset reads. Use WGS 84 as the map display convention. The existing schema and Location write semantics remain unchanged. A subsequent owner `Next` selects the implementation after both revised roadmap documentation checks pass.

### R07.3.4 — Facility coordinates for map display acceptance - 2026-12-07

Status: COMPLETED for development acceptance. [Build #214](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/47793991596) passed unit/package, all three fresh MySQL integration shards and aggregate verification on `74ce20a3c145fdd65cd05870da660643ed25a0a6`. The [acceptance record](API_Roadmap_Details.md#r0734-acceptance--2026-12-07) pins the existing scoped asset list and inspector reads with nullable recorded coordinates for the WEB. After both acceptance documentation checks pass, the next owner `Next` selects R07.3.5 WEB envelope registration.


### R07.4 — Company-wide Operational Workspace admission — 2026-12-07

Status: PLANNED / NOT SELECTED. Owner approved the company workspace with independent, explicitly granted `network.global-read` and `overview-inventory.global-read` permissions. The [shared roadmap](WEB_API_ROADMAP.md#r074--company-wide-operational-workspace-owner-approved-2026-12-07) admits R07.4.1 company scope/authorization, R07.4.2 company inventory, R07.4.3 company Network reads, WEB R07.4.4–R07.4.5 and paired R07.4.6 acceptance. Require current company GLOBAL authority and the base scope/operation permissions in addition to the dedicated global operation permission; no implicit aggregation from ordinary GLOBAL grants or platform administration. Preserve existing individual reads; verify restricted system membership and exact resource grant mapping before asserting narrower authority. Region/facility grants are not presumed implemented. No automatic role grant, new table, SQL seed or source implementation is selected.

Admission baseline: API main `d4dbfce816de70ce56db579858827a2ad5df7b9d`, parent `4f2f9fd4e9a369cfcb11554be870fd1f414f7b85`, tree `df528e07788e0044310e0b16c7a28edb014a14e3`, [Build #217](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/47803973384) success; WEB main `069b2e815aadd12ed7082054d3851bbe5b21f9d4`, parent `ebb93c93c53458895588a3d3014b3b1a24d48bbf`, tree `08a03b83371967ab005eee15ae396ba2deab4f23`, [Build #57](https://github.com/CHOUABBIA-AMINE/HyFloWEB/actions/runs/47816581655) success. Both are documentation checks. Registration message: `docs(roadmap): register R07.4 company-wide operating workspace`. Update only docs/WEB_API_ROADMAP.md in both repositories and append this admission to docs/ROADMAP.md in API. Register each separately selected task's exact implementation envelope in [API_Roadmap_Details.md](API_Roadmap_Details.md) or WEB details before source changes. Complete R07.3 corrections and parent acceptance, then R07.4 before R08 unless explicitly reprioritized. The next stage remains the registered WEB GIS correction after both admission checks pass. Prior acceptance records are preserved.



### R07.4.1 — Company scope and authorization selection — 2026-12-08

Status: IN PROGRESS — documentation registration selected. The owner directed that R07.3.7 remain open while R07.4.1 proceeds. Owner GIS acceptance remains pending. The [implementation envelope](API_Roadmap_Details.md#r0741--company-operating-scopes-and-restricted-system-authority) records the exact mechanism, paths and acceptance tests. Publication message: `docs(roadmap): register R07.4.1 company scope and authorization`. Update only `docs/ROADMAP.md` and `docs/API_Roadmap_Details.md`. The next selection is implementation after documentation CI passes.


### R07.5 — Network representation extensions admission — 2026-12-08

**Status: PLANNED / NOT SELECTED.** Owner requested five extensions after R07.4.6: R07.5.1 regional camera bounds, R07.5.2 consolidated Map/Schematic/Elevation, R07.5.3 pipeline-system elevation, R07.5.4 1D and R07.5.5 2D connected-facility representations at pipeline and system levels. The [shared roadmap](WEB_API_ROADMAP.md#r075--network-representation-extensions-owner-requested-2026-12-08) records scope, dependencies and acceptance. R08 follows R07.5; its technical prerequisites are unchanged. Preserve open R07.3.7 and the registered R07.4.1 sequencing exception. No implementation, schema change or release is selected.

**Registration baseline.** API main `c8c8325d8676c88952496e866ed318c738d7c0c6`, [Build #219](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/48031520840) success; WEB main `8f59e976950b1d7d1b987d83a5237fecf0d4004d`, [Build #74](https://github.com/CHOUABBIA-AMINE/HyFloWEB/actions/runs/48030599058) success. Both documentation checks. Registration message: `docs(roadmap): register R07.5 network representation extensions`. Update only shared roadmap in both repositories and append this admission to API `docs/ROADMAP.md` and WEB `docs/WEB_Roadmap_Details.md`. Register exact implementation envelopes separately at selection; no assumed API changes for R07.5.3–R07.5.5.


### R07.4.1 — Capability regression envelope correction — 2026-12-08

**Status: IN PROGRESS — owner-approved documentation correction.** During implementation preparation, source inspection found that `src/test/java/dz/sh/hyflo/IdentityBootstrapIT.java` pins manifest v11 and the 48 supported-definition count, but was omitted from the original allowlist. The owner approved adding that single test file and one additional documentation commit. The [corrected envelope](API_Roadmap_Details.md#r0741--company-operating-scopes-and-restricted-system-authority) authorizes 19 existing-file updates, zero creates/deletes, v12 with 50 supported permissions, and explicit non-assignment regression coverage. No production code, schema, permission grants or acceptance status change in this correction.

Baseline: API main `6f84287b166d85c3d0a31be12713e618d4b8a794`, parent `c8c8325d8676c88952496e866ed318c738d7c0c6`, tree `23e044f3c0ef5ac24197bbbd3edd2c8ef1fee28c`, [Build #220](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/48033799067) success; WEB main `cd377b398a4976540268b5a20e2576c05b8e4213`, [Build #75](https://github.com/CHOUABBIA-AMINE/HyFloWEB/actions/runs/48033805743) success. Both baseline builds are documentation checks. Publication message: `docs(roadmap): correct R07.4.1 capability regression scope`. Update only `docs/API_Roadmap_Details.md` and `docs/ROADMAP.md`; preserve shared roadmap, open R07.3.7, and R07.5. The next selection is the original R07.4.1 implementation after correction CI passes, using `feat(identity): authorize company and restricted operating scopes`.


### R07.4.1 — Company scope and authorization acceptance — 2026-12-08

Status: COMPLETED for API development acceptance. [HyFloAPI Build #225](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/48042001915) passed on `4082cdf9b835e45fd0c33b3c0fb0f3fa241ad506` with 48 unit and 73 exactly-once MySQL integration cases (A: 28, B: 22, C: 23), packaging and aggregate verification. Optional security scan skipped. The [acceptance record](API_Roadmap_Details.md#r0741-acceptance--2026-12-08) retains the implementation and three bounded CI repairs, runtime OpenAPI assertions, independent company capability and restricted-system evidence, and limitations. No company aggregation or WEB acceptance is claimed. Keep R07.3 and R07.3.7 open; the sequencing exception was specific to R07.4.1. R07.4.2 is the next API candidate only after the GIS gate is accepted or an explicit owner exception, and both acceptance documentation checks pass. No subsequent task selected.


### R07.4.2–R07.4.4 — Owner-approved sequencing exception — 2026-12-08

**Status: APPROVED — sequencing only; implementation tasks remain PLANNED / NOT SELECTED.** The owner explicitly approved allowing R07.4.2–R07.4.4 to proceed while keeping R07.3.7 open and preserving GIS acceptance as a prerequisite for R07.4.5 and R07.4.6. The [shared roadmap](WEB_API_ROADMAP.md#r074-approved-authorization-and-delivery-rules) records this extension of the R07.4.1 exception. R07.4.2 (API company Overview), R07.4.3 (API company Network reads) and R07.4.4 (WEB company selector and Overview) may each be separately selected and accepted in registered order, subject to their existing technical prerequisites and acceptance criteria. Company GIS is not delivered by R07.4.4. R07.3 and R07.3.7 remain open until the owner walkthrough is accepted. No selection or implementation of R07.4.5 or R07.4.6 before that acceptance; no bypass of R07.5 or R08 delivery gates. This supersedes only the narrower sequencing restriction in the preceding acceptance record, not its historical evidence or any security/technical requirement.

**Verified baseline.** API main `c198c3cdd30531a5f0c1e4f8ab9cf4fe9092bc29`, parent `4082cdf9b835e45fd0c33b3c0fb0f3fa241ad506`, tree `0c1e332ff54965fd11e580399e6a7a4c1492f4d9`, [Build #226](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/48044185712) success; WEB main `e1691aed107c89fd759c2d05941499e23dc7d976`, parent `cd377b398a4976540268b5a20e2576c05b8e4213`, tree `b96d9614e86359de843894c36f7873d914e94e84`, [Build #76](https://github.com/CHOUABBIA-AMINE/HyFloWEB/actions/runs/48044194331) success. Both are documentation acceptance checks; API runtime acceptance remains Build #225. Shared roadmap blob `7ce296917ee2b77188ad9bd138b5ee2a73c45435` matches before amendment.

**Publication scope.** `docs(roadmap): extend R07.4 sequencing exception`. Update only `docs/WEB_API_ROADMAP.md` in both repositories and append this decision to API `docs/ROADMAP.md`; preserve all existing implementation envelopes and acceptance status rows. No code, schema, permissions, tests or deployment changes. After both exact-SHA documentation checks pass, the next owner `Next` selects R07.4.2 envelope registration. No implementation task selected in this approval stage.


### R07.4.2 — Company-wide Overview inventory selection — 2026-12-08

**Status: IN PROGRESS — documentation registration selected.** R05 and R07.4.1 accepted; the owner-approved sequencing exception permits R07.4.2 while R07.3.7 remains open. The [implementation envelope](API_Roadmap_Details.md#r0742--company-wide-overview-inventory) records the existing endpoint extension, distinct membership/counting semantics, protected company guard, lifecycle rules, exact six-file update allowlist including CI inventory, and fresh MySQL HTTP acceptance. Baseline API `4767ed1620b055e2cdc83d10ea864ba95ec66bf7` / [Build #227](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/48045332128) and WEB `d5c2ef714f0fc6e6573f5bc79ff5d3a06e662bda` / [Build #77](https://github.com/CHOUABBIA-AMINE/HyFloWEB/actions/runs/48045338903) passed documentation checks. Implementation is not yet selected. Registration message: `docs(roadmap): register R07.4.2 company Overview inventory`. Append only to `docs/ROADMAP.md` and `docs/API_Roadmap_Details.md`; preserve shared roadmap, all prior records and R07.3.7 gate. Next owner selection after registration CI passes: `feat(topology): expose company-wide Overview inventory`.


### R07.4.2 — Company-wide Overview inventory acceptance — 2026-12-08

**Status: COMPLETED for API development acceptance.** [HyFloAPI Build #229](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/48047188553) passed on `c313d1156aa1da5cee31ceacd50d5aa7f00408bf` with 48 unit and 74 exactly-once MySQL integration cases (A: 28, B: 22, C: 24), packaging and aggregate verification. Optional security scan skipped. The [acceptance record](API_Roadmap_Details.md#r0742-acceptance--2026-12-08) retains the exact six-file implementation comparison, runtime HTTP/OpenAPI, distinct company totals including the 501-system boundary, live authorization and missing-source evidence, artifacts and limits. WEB company integration remains R07.4.4. Keep R07.3 and R07.3.7 open. Next candidate R07.4.3 requires both acceptance documentation checks to pass and separate envelope registration under the approved exception. No subsequent task selected. Publication message: `docs(roadmap): record R07.4.2 acceptance`; append only to this register and API_Roadmap_Details.md and update only the R07.4.2 status row in the identical shared roadmaps.


### R07.4.3 — Company-wide Network reads selection — 2026-12-08

**Status: IN PROGRESS — documentation registration selected.** R07.4.1 and R07.4.2 accepted; R06/R07.2.1/R07.3.4 accepted system contracts preserved. The [implementation envelope](API_Roadmap_Details.md#r0743--company-wide-network-reads) records four company-scope extensions, distinct pipeline/facility membership and per-system revision context, protected graph exclusion, exact nine-file update allowlist including CI inventory, and fresh MySQL HTTP acceptance with bounded workload measurements. Baseline API `37c23a2337c769dca7b36e8a62e24241bae4bd03` / [Build #230](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/48048840694) and WEB `789cdebf91c2e2330e35d407eb0bf20c1b11a502` / [Build #78](https://github.com/CHOUABBIA-AMINE/HyFloWEB/actions/runs/48048846871) passed documentation checks. R07.3.7 stays open under the registered exception; R07.4.5 and R07.4.6 remain gated. No implementation selected. Registration message: `docs(roadmap): register R07.4.3 company Network reads`. Append only to `docs/ROADMAP.md` and `docs/API_Roadmap_Details.md`; preserve shared roadmap and all prior records. Next owner selection after registration CI passes: `feat(topology): expose company-wide Network reads`.


### R07.4.3 — Company-wide Network reads acceptance — 2026-12-08

**Status: COMPLETED for API development acceptance.** [Build #232](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/48051567171) passed on `a89da1b174b5e3b97c4ce9c0a857433c948e51e4`: 48 unit and 75 exactly-once MySQL integration cases (A 28, B 22, C 25), packaging and verification. [Acceptance record](API_Roadmap_Details.md#r0743-acceptance--2026-12-08) retains exact nine-file comparison, passing scenario XML and synthetic measurements (53 pipelines, 59 facilities, 501 systems), security and membership evidence, artifact references and limitations. Optional security scan skipped; no prepared-statement measurements or production performance claim. R07.4.4 next candidate after both acceptance documentation checks pass and separate WEB envelope registration. Keep R07.3.7 and parent R07.3 open; R07.4.5–R07.4.6 still require GIS acceptance. Publication message: `docs(roadmap): record R07.4.3 acceptance`; append only to this register and API_Roadmap_Details.md and update only R07.4.3 status in identical shared roadmaps.


### R07.4.5 — Owner-approved sequencing amendment — 2026-12-08

**Status: APPROVED — sequencing only; R07.4.5 remains PLANNED / NOT SELECTED.** Owner instruction: “Keep R07.3.7 open and explicitly extend the sequencing exception to R07.4.5 only. Register the governance amendment.” The [shared roadmap](WEB_API_ROADMAP.md#r074-approved-authorization-and-delivery-rules) extends the previous R07.4.1–R07.4.4 exception to R07.4.5 alone. R07.4.5 may be registered, individually selected, implemented and accepted for its own development scope while R07.3.7 and parent R07.3 remain open. Retain accepted R07.3.1–R07.3.6 and corrected GIS behavior, the R07.4.3/R07.4.4 prerequisites, all company authorization, functional and security invariants, exact implementation envelope and workload/CI acceptance requirements. No implicit company GIS capability or technical change is authorized in this approval stage.

**Non-waived gates.** R07.3.7 retains the real imagery/provider and operator walkthrough acceptance; R07.3 closes only with all seven children accepted. R07.4.6 still requires accepted R07.3 including R07.3.7 and R07.4.1–R07.4.5; R07.5 and R08 keep their existing sequence and technical prerequisites. No bypass, completion, code change, new permission, schema change, release or deployment is selected. This supersedes only the prior restriction on R07.4.5 sequencing, including the historical R07.4.4 acceptance gate; all earlier records remain intact.

**Verified baseline.** API main `a819ccdcc758b1bd31306eb09dddc814145dfe1a`, parent `5b682da20d8dc9e5136929e6ba0f686052c2545a`, tree `3afc0e4a9e752894605e1f773aa2ff0282346a37`, [Build #234](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/48058088421) success. WEB main `3ac014655eb64cecc2321125f955dfbbf883e639`, parent `2c8195659f81ff04ad9ab02bf04d789bfcda96e5`, tree `2f4da3e5184fa8ebdcf3da2656e10dfed253ba12`, [Build #82](https://github.com/CHOUABBIA-AMINE/HyFloWEB/actions/runs/48058080539) success. These are documentation acceptance checks; R07.4.4 runtime acceptance remains [WEB Build #81](https://github.com/CHOUABBIA-AMINE/HyFloWEB/actions/runs/48056736365) and API contract evidence remains [API Build #232](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/48051567171). Identical pre-amendment shared roadmap blob `e7fc095b0b3a59e992bf6658c759321e1c384282`.

**Publication scope.** `docs(roadmap): extend sequencing exception to R07.4.5`. Update only `docs/WEB_API_ROADMAP.md` in both repositories and append this decision to API `docs/ROADMAP.md`, following the earlier sequencing-amendment publication pattern. Synchronize active sequencing references and the R07.4.5 dependency cell; correct the stale R07.4 completion prose to match accepted status rows. Preserve every task status, all other task descriptions/dependencies, historical envelopes and acceptance records. After both exact-SHA documentation checks pass, the next owner Next selects R07.4.5 WEB envelope registration only; implementation selection is separate.


### R07.4.5 closure and R07.5.6 verification scheduling — 2026-12-08

**R07.4.5: COMPLETED for WEB development acceptance.** [HyFloWEB Build #88](https://github.com/CHOUABBIA-AMINE/HyFloWEB/actions/runs/48066030524) passed on `281f62d6e05615971442b6bdd71606aa29268ae7` with 66 controlled browser cases and 13 live executions against API `a89da1b174b5e3b97c4ce9c0a857433c948e51e4` and disposable MySQL. The exact API pin passed [Build #232](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/48051567171). Detailed coverage and workload evidence is in the HyFloWEB task record.

**Owner sequencing decision.** This entry supersedes the prior R07.4.5-only sequencing limit and the R07.5 admission order. R07.3.7 stays open and R07.4.6 stays gated. Execute both under [R07.5.6](WEB_API_ROADMAP.md#r075--network-representation-extensions-owner-requested-2026-12-08) after R07.5.1–R07.5.5, retaining their original IDs, requirements and separate acceptance dispositions. Run and accept the remaining system GIS verification and close R07.3 before the company integration gate. R07.5.6 also covers the combined regression for the R07.5 network representations. R08 follows that verification and keeps its technical prerequisites. This is a documentation and sequencing stage. R07.5.1 is the next candidate after both documentation checks and separate selection.

**Publication.** Append this entry and synchronize `docs/WEB_API_ROADMAP.md` across API and WEB. WEB also appends the development acceptance evidence to `docs/WEB_Roadmap_Details.md`. Use `docs(roadmap): close R07.4.5 and schedule integrated verification` in both repositories.


### R07.5.6 — GIS gap plan and acceptance sequencing — 2026-12-08

**Status: PLANNED.** The owner directs that uncovered company Network, facility display and map usability gaps be scheduled under R07.5.6 and acceptance run last. R07.5.3–R07.5.5 remain the preceding delivery sequence. The shared roadmap and WEB task details record the coverage review and planned work.

**API preflight at selection.** Verify the deployed development capability catalog and effective company scope using synthetic fixtures. Company Network requires `operating-scope.read`, `network.read` and `network.global-read` through eligible same-company grants. Reconcile catalog entries through the governed capability flow and authorize any minimum grant separately. Verify the existing company inventory and geometry contracts, recorded facility type, membership and coordinates, and the provenance of any product and engineering fields required for inspection. Register bounded API contract work only for confirmed gaps.

**Acceptance order.** Complete gap remediation before running R07.3.7, R07.4.6 and combined R07.5 verification on exact API and WEB pins. Preserve the R07.3.7 and R07.3 acceptance prerequisite to R07.4.6 and record their separate dispositions. R08 follows the final integrated acceptance and retains its technical prerequisites. This registration selects no implementation or access changes.

**Publication.** Update only `docs/WEB_API_ROADMAP.md` in both repositories, append this decision to API `docs/ROADMAP.md` and append the gap review to WEB `docs/WEB_Roadmap_Details.md`. Commit message in both repositories: `docs(roadmap): plan R07.5.6 GIS gap remediation`.


### R07.5.4 — Connected-facility schematic contract registration — 2026-12-08

**Status: IN PROGRESS — API contract registration selected by owner Next.** Both R07.5.3 closure documentation checks passed, [HyFloWEB #102](https://github.com/CHOUABBIA-AMINE/HyFloWEB/actions/runs/48086494292) and [HyFloAPI #240](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/48086498306). The [registered API envelope](API_Roadmap_Details.md#r0754--protected-connected-facility-schematic-read) records the source review, exact paths, scoped HTTP contract, authorization and MySQL acceptance. Current reads do not expose the pipeline attribution and endpoint declarations necessary to show distinct pipeline subsets. The protected schematic contract reuses existing recorded topology, pipeline and asset ownership. It distinguishes graph edges, node attachments, and pipeline endpoint declarations.

**Publication and gate.** Append the API envelope and this selection only, with `docs(roadmap): register R07.5.4 scoped schematic contract`. Once registration CI passes, owner Next selects `feat(topology): expose scoped connected-facility schematics`. WEB envelope registration requires accepted API evidence and an executable API pin. R07.5.4 remains open until WEB acceptance. Integrated acceptance stays scheduled under R07.5.6.


### R07.5.4 — API schematic acceptance — 2026-12-08

**Status: ACCEPTED for API development.** [HyFloAPI Build #242](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/48088370222) passed on `761d23199d04a2fd93b1c4b3eb8f01df6df6b0f8`. The [acceptance evidence](API_Roadmap_Details.md#r0754-api-acceptance--2026-12-08) records the eight-path verification, 48 passing unit tests and 76 passing MySQL cases, including the protected connected-facility schematic. R07.5.4 remains open pending WEB development acceptance.

**Publication and gate.** Append to this register and the API details using `docs(roadmap): record R07.5.4 API schematic acceptance`. After this documentation check passes, the next owner Next registers the WEB envelope using the accepted API executable SHA above. Integrated acceptance remains under R07.5.6.


### R07.5.5 — Owner disposition — 2026-12-08

**Status: SKIPPED.** The owner confirmed the geographic Map already provides the required 2D representation. The shared roadmap records the omission of the standalone R07.5.5 extension and removes it as a prerequisite for R07.5.6. The existing Map remains within the registered integrated GIS verification. R07.5.6 is the next candidate after documentation CI and separate owner selection.


### Map-first Phase 1 — Owner-approved roadmap revision — 2026-12-08

The owner approved publication of the rewritten [Phase 1 Geographic Network Map](WEB_API_ROADMAP.md#1-geographic-network-map) in both repositories. P1-01–P1-07 replace the prior active Phase 1 sequence. Retain earlier evidence, accepted API contracts and existing downstream technical dependencies. Carry the outstanding system and company GIS acceptance dispositions into P1-07. P1-01 is the next contract and scope review candidate after documentation CI and separate owner selection.


### P1-01 — Full-area company map contract review — 2026-12-08

Owner Next selected the [P1-01 scope and contract review](API_Roadmap_Details.md#p1-01--full-area-company-map-contract-review). The existing company Network reads require global detail authority and carry fields beyond the shared map. The direction is a narrow own-company projection with live authorization and a server-enforced shared field allowlist. After documentation CI, a separate owner selection registers the exact API implementation envelope.


### P1-01 — API company map envelope — 2026-12-08

Owner Next selected the [exact API implementation envelope](API_Roadmap_Details.md#p1-01--api-implementation-envelope--2026-12-08) after [HyFloAPI #247](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/48156160773) and [HyFloWEB #109](https://github.com/CHOUABBIA-AMINE/HyFloWEB/actions/runs/48156155569) passed. It defines own-company session resolution, an explicit feature publication policy, three no-store reads, and the shared field allowlist. P1-01 remains planned at delivery level. After documentation CI, the next owner Next selects the bounded API implementation. The WEB implementation envelope follows API development acceptance and pinning.


### P1-01 — API company map acceptance — 2026-12-09

**Status: ACCEPTED for API development.** [HyFloAPI Build #249](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/48243940979) passed on `dcb8ff634fc85b336bcb338766d83dcde1b5db35`. The [acceptance record](API_Roadmap_Details.md#p1-01-api-acceptance--2026-12-09) confirms the exact nine-file scope, 48 passing unit tests and 77 passing MySQL integration cases. P1-01 remains planned at shared delivery level pending WEB development acceptance.

**Publication and gate.** Record API acceptance with `docs(roadmap): record P1-01 API company map acceptance`. After documentation CI passes, the next owner `Next` selects registration of the WEB envelope against the API executable SHA above.


### Phase 1 — Geographic map landing and asset selection decision — 2026-12-09

The owner superseded the Overview-first entry in the [shared Phase 1 roadmap](WEB_API_ROADMAP.md#1-geographic-network-map). P1-01 WEB opens the company map after ordinary sign-in and at the authenticated workspace root. Overview remains available from navigation. P1-04 makes map features the primary asset selection targets and retains live server authorization on open. P1-07 validates the sign-in-to-map journey. The accepted API executable remains `dcb8ff634fc85b336bcb338766d83dcde1b5db35` from [HyFloAPI Build #249](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/48243940979). The API acceptance documentation passed [Build #250](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/48245360737).

Publish this decision as `docs(roadmap): make the geographic map the default landing page` in both repositories. The next owner `Next` registers the exact WEB envelope after both documentation builds pass.


### P1-01 — Company map development closure — 2026-12-09

**Status: COMPLETED for development.** [HyFloWEB Build #112](https://github.com/CHOUABBIA-AMINE/HyFloWEB/actions/runs/48252663163) passed on `98f1700b5147a077de6dc16dde9558f834888dca`. The [WEB acceptance record](https://github.com/CHOUABBIA-AMINE/HyFloWEB/blob/main/docs/WEB_Roadmap_Details.md#p1-01-web-acceptance--2026-12-09) gives the intercepted and live browser evidence. Live browser validation used the accepted HyFloAPI executable `dcb8ff634fc85b336bcb338766d83dcde1b5db35` against synthetic data on disposable MySQL 8.4. The shared roadmap records P1-01 as completed. Integrated GIS and operator acceptance remain under P1-07.

**Publication and next selection.** Publish `docs(roadmap): close P1-01 company map development` in both repositories. After both closure documentation checks pass, owner `Next` selects the P1-02 product and type layers scope and contract review.


### P1-02 — Product and type layers scope and contract review — 2026-12-09

Owner `Next` selected the [P1-02 scope and contract review](API_Roadmap_Details.md#p1-02--product-and-type-layers-scope-and-contract-review--2026-12-09). P1-01 is accepted. Topology owns pipeline types, Assets owns facility types and facility products, and Reference owns product codes. PipelineSystem carries a product assignment and Pipeline has no direct product assignment. The review records the distinction, recommends a direct assignment for pipeline-specific classification, and records the schema-free system-product option with distinct labeling. Existing types and facility products can be delivered independently after an exact API envelope is selected. P1-02 stays planned.

Publish the scope review as `docs(roadmap): record P1-02 map classification scope review` in both repositories. The next owner selection can register the exact API envelope for recorded types and facility products. A pipeline product projection requires the owner to select its meaning first.


### P1-01 — Owner correction to company map eligibility — 2026-12-09

The owner superseded the startup publication lists with automatic company membership and recorded pipeline-to-facility connectivity. [Contract decision](API_Roadmap_Details.md#p1-01--owner-correction-to-company-map-eligibility--2026-12-09). P1-01 is reopened. Keep the previous development evidence as historical and verify the corrected behavior without publication arguments. The recorded P1-02 scope review remains valid. Its implementation selection follows the corrected P1-01 contract acceptance.

Publish this decision as `docs(roadmap): derive company map from network records` in both repositories. After both documentation checks pass, owner `Next` selects registration of the exact API correction envelope.


### P1-01 — API correction envelope registration — 2026-12-09

**Status: IN PROGRESS.** Owner `Next` selected [registration of the API correction envelope](API_Roadmap_Details.md#p1-01--api-correction-implementation-envelope--2026-12-09) after [HyFloAPI Build #254](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/48258396630) and [HyFloWEB Build #115](https://github.com/CHOUABBIA-AMINE/HyFloWEB/actions/runs/48258401080) passed on the owner-correction commits. The registered API change derives the signed-in company's current pipelines and their recorded connected facilities from existing records and removes startup publication lists. Existing protected reads retain their authorization. The original implementation and evidence remain in the history.

**Publication and next selection.** Append only to this register and `docs/API_Roadmap_Details.md` with `docs(roadmap): register P1-01 API map correction envelope`. After exact-SHA documentation CI passes, owner `Next` selects `fix(topology): derive company map from recorded network` within the envelope. API development acceptance and a separate paired WEB validation follow implementation.


### P1-01 — API correction development acceptance — 2026-12-09

**Status: ACCEPTED for API development.** Owner `Next` selected the [API correction acceptance](API_Roadmap_Details.md#p1-01--api-correction-development-acceptance--2026-12-09) after [HyFloAPI Build #256](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/48260415239) passed on `96dcc7bd3991405e276f486a52cc6a01d96e500d`. Exact-SHA CI passed 48 unit and 77 real MySQL integration cases. The corrected company-map contract now derives pipelines and connected facilities from owner records. The shared roadmap remains `in_progress` for paired WEB development acceptance.

**Publication and next selection.** Append this acceptance and its detailed evidence with `docs(roadmap): accept P1-01 record-based API map`. After exact-SHA documentation CI passes, owner `Next` selects HyFloWEB correction envelope registration against the API executable SHA above. P1-02 implementation remains gated on corrected P1-01 development acceptance.


### P1-01 — Corrected company map development closure — 2026-12-09

**Status: COMPLETED for development.** The owner selected verification and closure of the reopened P1-01. [HyFloAPI Build #256](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/48260415239) on executable `96dcc7bd3991405e276f486a52cc6a01d96e500d` and [HyFloWEB Build #117](https://github.com/CHOUABBIA-AMINE/HyFloWEB/actions/runs/48263498824) on executable `b9d7c3442827df7e79c7456078431d390f04c246` passed. [API acceptance documentation Build #257](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/48261854783) passed at `8c8a27dd259b3bc812e94147220231cf2fb77bc6`. The original configuration-based acceptance remains historical; the record-based contract supersedes it.

**Scope and evidence.** The API executable matches the registered six updates and one deletion; the WEB executable matches its five updates and one creation. API CI passed 48 unit and 77 disposable MySQL integration cases, including `IdentityAuthorizationIT.readsRecordedCompanyMapWithoutGrantingDetailAccess` and runtime OpenAPI checks. WEB [build and intercepted browser job](https://github.com/CHOUABBIA-AMINE/HyFloWEB/actions/runs/48263498824/job/148163042525) passed the bundle build and 79 Playwright cases. The [live browser job](https://github.com/CHOUABBIA-AMINE/HyFloWEB/actions/runs/48263498824/job/148163042576) passed 15 test executions against the exact accepted API executable and disposable MySQL 8.4. The source and runner were checked for the accepted pin, no startup publication arguments, empty company before fixture loading, two recorded pipeline routes, deduplicated station/outlet markers, attributed terminal with missing location, excluded system-only facility, protected detail denials and retained regressions. The controlled browser tests distinguish empty, missing-geography and coverage-limited states and exercise the list and whole-route point budgets. The API acceptance record supplies cross-company, pagination and authorization evidence.

**Limits and next gate.** This closes bounded synthetic development acceptance only. Each list loads at most 20 pages of 50 items, geometry responses retain their 500-segment and 10,000-point bounds, and the WEB route budget is 20,000 points. Limited or unavailable coverage remains explicit. No full-network scale, production, SITE, or independent security-scan acceptance is claimed; the optional API scan was skipped. Integrated GIS and operator acceptance, including R07.3.7 and R07.4.6, remain under P1-07. P1-02 remains Planned and unselected for implementation; discuss product classification before registering its next envelope. R08 remains gated on P1-07.

**Publication.** Synchronize the shared roadmap in both repositories and append this closure evidence using `docs(roadmap): close P1-01 company map development`. Verify exact-SHA documentation CI startup and stop.


### P1-02 — API product and type layers implementation envelope — 2026-12-09

**Status: REGISTERED — implementation not started.** Owner Next selected the [exact API implementation envelope](API_Roadmap_Details.md#p1-02--api-product-and-type-layers-implementation-envelope--2026-12-09) after [API Build #258](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/48266409797) and [WEB Build #118](https://github.com/CHOUABBIA-AMINE/HyFloWEB/actions/runs/48266417116) passed. Owner clarified that all pipelines in a PipelineSystem transport its assigned product; inherit classification from the existing PipelineSystem.productId instead of adding a Pipeline product field. The eight-path read-only API envelope preserves P1-01 authority and membership, adds product and type codes to shared list DTOs, and retains the existing MySQL test inventory. This supersedes the earlier proposed direct assignment without rewriting historical evidence. Facility product associations remain Assets-owned. No schema or WEB implementation is selected.

**Next selection.** Publish `docs(roadmap): register P1-02 API classification envelope`. After exact-SHA documentation CI passes, owner Next selects `feat(topology): expose company map product and type classifications` within the registered allowlist. The shared roadmap remains Planned until implementation starts. API acceptance and a separately selected WEB envelope follow; no automatic advancement.


### P1-02 — API classification development acceptance — 2026-12-09

**Status: ACCEPTED for API development.** Owner `Next` selected the [API classification acceptance](API_Roadmap_Details.md#p1-02--api-classification-development-acceptance--2026-12-09). [HyFloAPI Build #261](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/48275530566) passed on `27b1ffac27adc0cbad5b3de629e29fb36e5232f7`, including all three disposable MySQL shards and aggregate accounting of 77 integration cases run exactly once. The registered eight-path implementation and one-file in-scope service inventory correction are verified. Pipeline classification uses the assigned system product; facility classification uses independently recorded active product associations. The shared roadmap is `in_progress`; WEB implementation is not yet selected.

**Publication and next selection.** Publish `docs(roadmap): accept P1-02 API classifications` and synchronize the shared roadmap with HyFloWEB. After both documentation checks pass, owner `Next` selects the WEB implementation envelope against the accepted API executable above. P1-02 remains open until paired WEB acceptance and closure. No P1-03 advancement.


### P1-02 — Paired product and type layers development closure — 2026-12-09

**Status: COMPLETED for development.** Owner `Next` selects paired acceptance and closure only. HyFloAPI main is `7f1dca189ea75aa9431dfc64d3289ab77d30b2d6`, parent `27b1ffac27adc0cbad5b3de629e29fb36e5232f7`, tree `6c4f8688dc08af84fb3446a00bffa27d030a1276`; [API Build #262](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/48279452623) passed the API acceptance documentation. [API Build #261](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/48275530566) passed the accepted executable `27b1ffac27adc0cbad5b3de629e29fb36e5232f7` (unit/package, all three disposable MySQL integration shards, aggregate accounting of 77 integration cases run exactly once). HyFloWEB main is `131616eac2edb64e3ff560d2377e51200158d0ce`, parent `c95456517389c6dd896d189d2a2e137feb7b5093`, tree `de90d496853e7b2e25a9c5330373e8b122cfd65b`. [WEB Build #126](https://github.com/CHOUABBIA-AMINE/HyFloWEB/actions/runs/48289919102) passed both full verification lanes on that exact SHA; the live log explicitly identifies the accepted API executable. The pre-closure shared roadmap blob `3afea83486db8f30225ba73f3a71717007ac594e` is identical in both repositories.

**Verified implementation and corrections.** The registered WEB implementation [ccead27](https://github.com/CHOUABBIA-AMINE/HyFloWEB/commit/ccead27ff0841724fbcbad6dfaa0a6da527752dd) changed exactly eleven existing files and added the two registered modules. [f1c85d6](https://github.com/CHOUABBIA-AMINE/HyFloWEB/commit/f1c85d63c670399d2c581ad3857bec876933bba1) corrected the failed Arabic layer-panel transition in ApiCompanyMap and its controlled test, retaining parent filter selections. [4b56fdb](https://github.com/CHOUABBIA-AMINE/HyFloWEB/commit/4b56fdb1dd882ae4183c9cad0f02377844906b53) isolated CI authentication windows and captured login status in the live GIS test after the response timeout; rate-limit exhaustion was the strongly supported diagnosis, not a captured HTTP 429. The actual security limits and revocation assertions were preserved. [Build #124](https://github.com/CHOUABBIA-AMINE/HyFloWEB/actions/runs/48287470652) passed. [c954565](https://github.com/CHOUABBIA-AMINE/HyFloWEB/commit/c95456517389c6dd896d189d2a2e137feb7b5093) added a single renderer-specific controlled test without weakening existing tests. [131616e](https://github.com/CHOUABBIA-AMINE/HyFloWEB/commit/131616eac2edb64e3ff560d2377e51200158d0ce) repaired the owner-reported Windows TS2305/TS1261/TS1149 module-resolution collision: rename `src/companyMapLayers.ts` to `src/companyMapLayerRules.ts` with unchanged blob, and change only the matching imports in ApiCompanyMap, CompanyMapLayers and NetworkGisMap. The distinct helper name supersedes the original envelope filename for this bounded compatibility correction; no TypeScript checks, dependencies or logic were weakened. Candidate tree had no remaining case-insensitive module stem collision. All five successive commit scopes were checked against their immediate parents.

**Accepted contract and controlled evidence.** Pipelines use the active product assigned to the PipelineSystem and the recorded pipeline type; facilities use their independently recorded active FacilityProduct codes and facility type. Unresolved values remain unclassified; no browser inference, additional catalog lookup or authorization expansion. [WEB verify job](https://github.com/CHOUABBIA-AMINE/HyFloWEB/actions/runs/48289919102/job/148254461655) completed build/typecheck and 84 Playwright cases. Reviewed the registered classification tests, including known and unknown products, null/empty classifications, namespaced types, eligible undrawable records, product palette and facility symbols, multi-product accents, combined OR/AND filtering, reset, empty versus hidden and partial states, retry and session clearing, localized panel, pointer/keyboard/touch interaction and no extra business reads. The supplementary browser test samples actual rendered red solid and green dashed line pixels, checks the two solid segments and their intervening gap, relative width, removal of the filtered line with unchanged endpoint positions, and explicit fit to visible routes. This is automated synthetic renderer evidence, not an independent manual visual or operator inspection. Existing map, scope, identity, satellite and coverage regressions remain in the suite.

**Paired live evidence.** [WEB live-identity job](https://github.com/CHOUABBIA-AMINE/HyFloWEB/actions/runs/48289919102/job/148254461706) passed 15 executions on disposable MySQL 8.4, including the four initial Identity tests, @p101-empty, @r07, @p101-records, five company capability modes, and three company GIS modes including revocation. The classified ordinary-member case verifies exact recorded API fields and IDs, two routes, two located markers, one unlocated connected facility and exclusion of a system-only facility, geometry gaps, classification legend and multi-product styling, local filter intersections and reset without extra map reads, no scope parameter/no-store and protected geometry/facility denials. The subsequent representative company workload and revocation cases passed with peak four concurrent geometry reads. API development acceptance retains company isolation, pagination, active product resolution, runtime OpenAPI schema and protected-detail evidence. The optional API security scan was skipped.

**Limits and next gate.** Development acceptance is bounded to the tested synthetic records and exact pair; native Windows build confirmation on the owner's workstation is still outstanding. Linux CI and the checked filename correction do not establish native Windows execution. No full-network-scale, production deployment, actual catalog population, engineering qualification, SITE acceptance or independent security scan is claimed. The existing 20 pages of 50 items, four geometry workers, 500 segments and 10,000 points per response, and 20,000-point total route budget remain unchanged. Integrated visual and operator acceptance and R07.3.7/R07.4.6 remain P1-07 responsibilities; R08 stays gated. P1-03 remains Planned: a separate Basemap icon beside Layers, Standard default, explicit Online Satellite with provider disclosure, Local Satellite, preserved camera/assets/filters and usable fallback. The next owner `Next` after both closure documentation checks pass selects registration of the P1-03 WEB implementation envelope, not implementation now.

**Publication.** Append this closure evidence to the API register and both details files; synchronize the shared roadmap in both repositories with `docs(roadmap): close P1-02 product and type layers development`. Update only these existing documentation paths, create/delete none. Preserve all prior evidence and executable sources. Confirm applicable exact-SHA documentation CI startup and stop.


### P1-04 — Map asset selection scope and contract review — 2026-12-09

Owner `Next` selected the [P1-04 scope and contract review](API_Roadmap_Details.md#p1-04--map-asset-selection-scope-and-contract-review--2026-12-09) after [HyFloAPI Build #264](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/48295601477) and [HyFloWEB Build #130](https://github.com/CHOUABBIA-AMINE/HyFloWEB/actions/runs/48295596418) passed. The review proposes adding the recorded business code to the two eligible shared-map item DTOs for in-map search and reusing live protected Network reads for detail admission. P1-04 remains Planned. P1-05 owns tabbed asset pages.

Publish `docs(roadmap): review P1-04 map asset selection contracts` in both repositories. After both documentation checks pass, owner `Next` selects registration of the exact API envelope for the shared code fields.


### P1-04 — API map asset codes envelope registration — 2026-12-09

Owner `Next` selected [API envelope registration](API_Roadmap_Details.md#p1-04--api-implementation-envelope-for-map-asset-codes--2026-12-09) after [HyFloAPI Build #265](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/48296169469) and [HyFloWEB Build #131](https://github.com/CHOUABBIA-AMINE/HyFloWEB/actions/runs/48296166000) passed. The four-path envelope adds the recorded `code` to each eligible pipeline and facility map-list item for later WEB search. Existing protected-read admission remains the authority for opening details. P1-04 stays Planned at registration.

Publish only this entry and its API envelope with `docs(roadmap): register P1-04 API map asset codes envelope`. After exact-SHA documentation CI passes, owner `Next` selects `feat(network): expose company map asset codes`.


### P1-04 — API map asset codes development acceptance — 2026-12-09

**Status: ACCEPTED for API development.** Owner `Next` selected the [API acceptance record](API_Roadmap_Details.md#p1-04--api-map-asset-codes-development-acceptance--2026-12-09). [HyFloAPI Build #267](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/48297436214) passed on `092677b54cc8df3fdbbb84ef44e801c6f56ff7a4` with 48 passing unit cases and all 77 MySQL integration cases exactly once. The four-path implementation is verified. Both eligible map-list items now carry the persisted required string code; protected details and membership remain unchanged. The shared roadmap records P1-04 as `in_progress`, not paired completion.

**Publication and next selection.** Publish `docs(roadmap): accept P1-04 API map asset codes` in both repositories. After both documentation checks pass, owner `Next` selects the WEB implementation envelope pinned to the accepted API executable above. No WEB implementation or P1-05 advancement is selected here.

### P1-04A — API pipeline status envelope registration — 2026-12-09

Owner `Next` selected [registration of the P1-04A API implementation envelope](API_Roadmap_Details.md#p1-04a--api-implementation-envelope-for-company-map-pipeline-status--2026-12-09) after [HyFloAPI Build #269](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/48316434837) and [HyFloWEB Build #137](https://github.com/CHOUABBIA-AMINE/HyFloWEB/actions/runs/48316429182) passed on the P1-04 paired closure commits. The envelope projects the recorded pipeline operational status code through the existing eligible company-map list and specifies the four implementation files and exact MySQL and runtime OpenAPI acceptance.

Publish the API details and this register entry with `docs(roadmap): register P1-04A API pipeline status envelope`. After its documentation check passes, owner `Next` selects `feat(network): expose company map pipeline operational status`. The accepted API executable is required before the WEB presentation envelope. P1-05 follows P1-04A acceptance.

### P1-04A — API pipeline status and paired development acceptance — 2026-12-09

**Status: COMPLETED for development.** Owner Next selects [acceptance](API_Roadmap_Details.md#p1-04a--api-pipeline-status-and-paired-development-acceptance--2026-12-09). [API Build #271](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/48319804828) on `e13cc9ae4ca3b45288d4eeb8d52901e49d953a81` passed 48 unit and 77 MySQL cases; [WEB Build #140](https://github.com/CHOUABBIA-AMINE/HyFloWEB/actions/runs/48330785374) on `d789b2c5273259f1ef20ebf54c56fc53f180e5d9` passed 99 controlled and 17 live browser executions. The four-path API implementation, 17-path WEB implementation and one-file typing repair stay within registered scope. Shared roadmap records paired development closure. Native Windows and P1-07 operator acceptance remain outstanding.

Publish this append-only entry, API details and shared roadmap with `docs(roadmap): close P1-04A company map presentation development`. After both documentation checks pass, owner Next selects P1-05 scope and contract review.

### P1-04B — Automatic resource authorization context follow-up registration — 2026-12-09

**Status: PLANNED.** Owner approved asset-centric navigation and complete operating scope selector removal before P1-05. [API follow-up](API_Roadmap_Details.md#p1-04b--automatic-resource-authorization-context-follow-up--2026-12-09) records security invariants, acceptance targets and selection gates. P1-04A closure checks [API #272](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/48344701889) and [WEB #141](https://github.com/CHOUABBIA-AMINE/HyFloWEB/actions/runs/48344689055) passed. The new selection supersedes the prior next-stage P1-05 instruction while preserving historical records. Operating scopes remain internal authorization and administrative configuration, not a user navigation prerequisite.

Publish registration with `docs(roadmap): register P1-04B asset-centric authorization follow-up` in both repositories. After both documentation checks pass, owner Next selects joint P1-04B scope and contract review. Exact implementation envelopes and separate selections remain required. P1-05 is gated until paired P1-04B acceptance.

### P1-04B — Joint scope and contract review — 2026-12-09

**Status: IN PROGRESS (contract review recorded; not implemented).** Owner Next selected joint review after [API #273](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/48399955204) and [WEB #142](https://github.com/CHOUABBIA-AMINE/HyFloWEB/actions/runs/48399948330) passed. [API review](API_Roadmap_Details.md#p1-04b--joint-scope-and-contract-review-api--2026-12-09) records verified current guards and additive resource-addressed contract direction. Preserve global-read gates: no company aggregation reconstructed from system grants; explicit resource views and per-system inventory otherwise. Complete selector removal includes demo and global preference state; administrative configuration and discovery remain. Existing protected scoped contracts remain compatible. No executable change or invented runtime evidence.

Publish the API review, this append-only entry and synchronized shared roadmap with `docs(roadmap): review P1-04B asset-centric authorization contracts`. After both documentation checks pass, owner Next selects the exact P1-04B API implementation envelope. P1-05 remains gated.

### P1-04B — API asset-centric authorization envelope registration — 2026-12-10

**Status: IN PROGRESS (API envelope registered; implementation not selected).** Owner Next selects [the exact API implementation envelope](API_Roadmap_Details.md#p1-04b--api-implementation-envelope-for-asset-centric-authorization--2026-12-10) after [API #274](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/48402366130) and [WEB #143](https://github.com/CHOUABBIA-AMINE/HyFloWEB/actions/runs/48402360075) passed on the joint review heads. Four additive workspace GET contracts, nine update-only paths and four existing MySQL case extensions are registered. Preserve live operation-specific authorization, owner/system pairing, old scoped contracts, shared map publication and independent global aggregate gates. No schema, runtime code or WEB change in this stage.

Publish this append-only record and API details with `docs(roadmap): register P1-04B API asset-centric authorization envelope`. After exact-SHA documentation CI passes, owner Next selects `feat(network): resolve workspace reads by authorized resource`. API executable acceptance precedes WEB envelope; P1-05 remains gated. Shared roadmap remains unchanged and synchronized.

### P1-04B — API asset-centric authorization development acceptance — 2026-12-10

**Status: ACCEPTED for API development; parent IN PROGRESS.** Owner Next selects [API development acceptance](API_Roadmap_Details.md#p1-04b--api-asset-centric-authorization-development-acceptance--2026-12-10). [Build #276](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/48495794320) on `96d49569b98dda400c9d66ceab8928601a327107` passed 48 unit and 77 MySQL integration cases exactly once, with the nine registered implementation paths verified and runtime OpenAPI assertions in the successful suite. Four resource-addressed workspace GET contracts are available for the later WEB stage. Acceptance limitations and source/test distinction are retained in the detail entry. Shared roadmap remains unchanged and identical; no WEB code or documentation selected.

Publish `docs(roadmap): accept P1-04B API asset-centric authorization`. After exact-SHA documentation CI passes, owner Next selects P1-04B WEB implementation envelope registration pinned to the accepted API executable. P1-05 remains gated until paired P1-04B development acceptance.

### P1-04B — Paired asset-centric authorization development closure — 2026-12-10

**Status: COMPLETED for paired development.** Owner Next selects [paired closure](API_Roadmap_Details.md#p1-04b--paired-asset-centric-authorization-development-closure--2026-12-10). [API #276](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/48495794320) at `96d49569b98dda400c9d66ceab8928601a327107` passed 48 unit and 77 MySQL cases; [WEB #147](https://github.com/CHOUABBIA-AMINE/HyFloWEB/actions/runs/48510956784) at `891048ccab822657dcd169d991bee6efbc0a3bee` passed 101 controlled Chromium and 17 live browser executions against that API pin. Failed #146 and the one-file repair are retained in the detail record. No executable or schema changes. Shared roadmap records completed; P1-05 scope and contract review follows both closure documentation checks and a new owner Next. P1-07 retains outstanding Windows, imagery and integrated operator/GIS gates.

Publish with `docs(roadmap): close P1-04B asset-centric authorization development`.

### P1-04C / P1-04D and expanded P1-06 — Owner roadmap update — 2026-12-10

**Status: PLANNED.** Owner approved updating the roadmaps with [P1-04C, P1-04D and expanded P1-06](API_Roadmap_Details.md#p1-04c--p1-04d-and-expanded-p1-06--owner-roadmap-update--2026-12-10) following passed P1-04B closure [API #279](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/48513197766) and [WEB #148](https://github.com/CHOUABBIA-AMINE/HyFloWEB/actions/runs/48513203395). New WEB map presentation refinement and paired facility/geography follow-up precede P1-05. P1-06 expands to explicitly bounded C1 Foundation, C2 Coordination and C3 Engineering management interfaces under existing owners and lifecycle/authorization constraints. This supersedes the previous next-stage P1-05 instruction and prior narrow Phase 1 maintenance scope, not accepted evidence. No runtime or schema change; after both registration documentation checks pass, owner Next selects P1-04C WEB implementation envelope registration. P1-04D review follows P1-04C acceptance; P1-05 follows paired P1-04D acceptance; P1-06 inventory/packages follow P1-05; P1-07 retains integrated acceptance.

Publish with `docs(roadmap): register map refinements and C1-C3 management scope` in both repositories.

### P1-04C — Cartographic refinement development closure — 2026-12-10

**Status: COMPLETED (development).** [WEB Build #154](https://github.com/CHOUABBIA-AMINE/HyFloWEB/actions/runs/48532063727) at `6f5a93ae7565eb221fd95a21f3507db5833f073f` passed 102 controlled Chromium and 17 live browser executions against unchanged API pin `96d49569b98dda400c9d66ceab8928601a327107` ([API #276](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/48495794320)). The registered cartographic geometry checks and full browser lanes are evidenced; both corrective commits remain within the twelve-path WEB envelope. See [closure evidence](API_Roadmap_Details.md#p1-04c--cartographic-refinement-development-closure--2026-12-10). No API executable/schema changes. After both documentation CI checks pass, owner Next selects P1-04D joint API–WEB scope and contract review. P1-05 remains gated by P1-04D paired acceptance; P1-07 retains operational/GIS dispositions.

Publish with `docs(roadmap): close P1-04C cartographic refinement development` in both repositories.

### P1-04D — Joint API–WEB scope and contract review — 2026-12-10

**Status: IN PROGRESS (contract review only).** Owner Next selected the joint review after [API #281](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/48534006041) and [WEB #155](https://github.com/CHOUABBIA-AMINE/HyFloWEB/actions/runs/48534009786) passed. [Reviewed P1-04D scope and contracts](API_Roadmap_Details.md#p1-04d--joint-apiweb-scope-and-contract-review--2026-12-10) retain connected current own-company facility publication and independent detail authorization, add database-managed Assets facility categories and station grouping and explicitly curated Reference-owned city/interest-point publication using Location, and require narrow authorized runtime configuration, traceability and fresh MySQL/paired WEB acceptance. No arbitrary location enumeration, protected point publication, disconnected facility eligibility expansion, generic CRUD, schema or runtime changes selected by this review. API envelope registration follows both exact-SHA documentation checks; implementation/acceptance and WEB stages are separately selected. P1-05 remains gated by P1-04D paired acceptance.

Publish with `docs(roadmap): review P1-04D facility and geographic map contracts` in both repositories.

### P1-04D — API implementation envelope registration — 2026-12-10

**Status: IN PROGRESS (envelope registration only).** Owner Next selected the [P1-04D API implementation envelope](API_Roadmap_Details.md#p1-04d--api-implementation-envelope-for-facility-classification-and-geographic-reference-points--2026-12-10) following passed joint-review checks [API #282](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/48535925993) and [WEB #156](https://github.com/CHOUABBIA-AMINE/HyFloWEB/actions/runs/48535931850). The envelope fixes the runtime read and configuration contracts, exact file scope, table allocations, permission manifest, transactional audit and fresh MySQL acceptance. Publish on API main with `docs(roadmap): register P1-04D API implementation envelope`. Shared roadmap remains identical in both repositories. After exact-SHA documentation CI passes, owner Next selects `feat(map): configure facility classification and publish geographic references`. API acceptance, WEB delivery and paired closing remain separately selected.

### P1-04D — Audit repository allowlist amendment — 2026-12-10

**Status: IN PROGRESS (implementation scope amendment).** [API Build #283](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/48537111073) passed. At implementation entry, the existing AuditEvent and AuditFieldChange repositories had no write methods. The [bounded envelope amendment](API_Roadmap_Details.md#p1-04d--api-implementation-envelope-amendment-for-audit-repositories--2026-12-10) adds those two paths to the existing allowlist to support the approved transactional audit. Publish the documentation as `docs(roadmap): amend P1-04D API audit repository scope`. The original implementation and acceptance gates still apply after this documentation check.

### P1-04D — First curator grant policy amendment — 2026-12-10

**Status: IN PROGRESS (owner-approved Identity amendment).** The existing platform delegate must already possess every permission being granted. Because P1-04D leaves the curator permissions unassigned at setup, the owner selected the [one-time, audited first curator appointment](API_Roadmap_Details.md#p1-04d--api-implementation-envelope-amendment-for-the-first-curator-grant--2026-12-10) with unchanged setup defaults and ordinary delegation. Publish with `docs(roadmap): register P1-04D first curator grant policy`. After exact-SHA documentation CI passes, the next selection resumes the same API implementation under the amended allowlist.

### P1-04D — API implementation CI correction — 2026-12-10

**Status: IN PROGRESS (CI repair; acceptance pending).** [API Build #286](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/48542388456) failed at `e7721da4911af7f0e73b3e3a4c6318ef5801ac7d`. The retained MySQL reports establish outdated exact OpenAPI inventory, outdated global metamodel count and missing synthetic FacilityType optimistic version. Owner Fail selects the [bounded regression correction](API_Roadmap_Details.md#p1-04d--api-implementation-ci-correction--2026-12-10) with `fix(map): align P1-04D regression fixtures with registered contracts`. Preserve business implementation, tests and gates; full exact-SHA API Build must pass before API acceptance. Shared roadmap and WEB remain unchanged; do not advance automatically.

### P1-04D — API facility classification and geographic map development acceptance — 2026-12-10

**Status: ACCEPTED for API development; parent IN PROGRESS.** Owner Next selects [API development acceptance](API_Roadmap_Details.md#p1-04d--api-facility-classification-and-geographic-map-development-acceptance--2026-12-10). [API Build #287](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/48544631822) at `6eee68538f54f9c80b8cbd9cb5dc97e7707af257` passed 48 unit and 81 MySQL integration cases exactly once. The 36-path implementation and five-path correction match the registered scopes. Runtime OpenAPI assertions, configured facility classifications, curated geographic references, live curator authority, one-time appointment, concurrency and transactional audit rollback are evidenced within the retained synthetic suite. Preserve failed #286 and its correction history. No executable, schema, shared-roadmap or WEB change. Publish `docs(roadmap): accept P1-04D API facility and geographic map contracts`. After exact-SHA documentation CI passes, owner Next selects P1-04D WEB implementation envelope registration pinned to this accepted API executable; P1-05 remains gated by paired development acceptance.

### P1-04D — Paired facility and geographic map development closure — 2026-12-10

**Status: COMPLETED (development).** [API #287](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/48544631822) at `6eee68538f54f9c80b8cbd9cb5dc97e7707af257` passed 48 unit and 81 MySQL integration cases; [API #288](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/48547068306) passed API acceptance documentation. [WEB #160](https://github.com/CHOUABBIA-AMINE/HyFloWEB/actions/runs/48554942652) at `8202f39a60f17587ca0a0dbd3431037a9d115517` passed 104 controlled Chromium tests, 17 live browser executions, synthetic HTTP curator configuration and runtime OpenAPI on that exact API pin. Both corrective histories are preserved. See [paired closure evidence](API_Roadmap_Details.md#p1-04d--paired-facility-and-geographic-map-development-closure--2026-12-10). Documentation only; shared roadmap P1-04D completed, P1-05 Planned. After both closure CI checks pass, owner Next selects P1-05 joint API–WEB scope/contract review. P1-07 retains integrated operator/GIS dispositions.

Publish with `docs(roadmap): close P1-04D paired facility and geographic map development` in both repositories.

### P1-05 — Joint API–WEB scope and contract review — 2026-12-10

**Status: IN PROGRESS (contract review only).** Owner Next selected [P1-05 review](API_Roadmap_Details.md#p1-05--joint-apiweb-scope-and-contract-review--2026-12-10) following passed [API #289](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/48577068539) and [WEB #161](https://github.com/CHOUABBIA-AMINE/HyFloWEB/actions/runs/48577060549). Reuse live protected asset information/geometry and scoped schematic mechanics; register proposed scope-free selected-pipeline schematic, recorded current facility composition and read-only exact-subject Alarm-owned pages with independent live alarm authorization, no inferred lifecycle or broader C5/R08 workflow. WEB direct-linkable tabs and same-session map presentation restoration are reviewed, not implemented. Exact DTO, authorization provisioning, temporal and test scope require the next API envelope. Publish `docs(roadmap): review P1-05 asset page contracts` in both repositories; shared roadmap P1-05 in_progress. No runtime/schema/workflow changes. After both documentation checks pass, owner Next selects API implementation envelope registration, not implementation. P1-06 remains Planned; P1-07 retains integrated acceptance.

### P1-05 — Owner amendment: disabled Telemetry tabs — 2026-12-10

**Status: IN PROGRESS (scope amendment only).** Owner adds a visible disabled Telemetry tab to both pipeline and facility pages, pending C4/C5 unblocking and separately accepted telemetry capability. [API #290](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/48620687346) and [WEB #162](https://github.com/CHOUABBIA-AMINE/HyFloWEB/actions/runs/48620694691) passed. [Amendment](API_Roadmap_Details.md#p1-05--owner-amendment-disabled-telemetry-tabs--2026-12-10) requires no telemetry navigation, requests, endpoints, permissions or data delivery in P1-05; carry disabled UI and regression assertions into the later WEB envelope. Preserve Information default, all existing enabled tabs and C4/C5 gates. Documentation only; shared roadmap status unchanged. Publish `docs(roadmap): add deferred telemetry tabs to P1-05` in both repositories. After both documentation checks pass, owner Next selects P1-05 API implementation envelope registration.

### P1-05 — API implementation envelope and approved first alarm-reader appointment — 2026-12-10

**Status: IN PROGRESS (envelope registration only).** Owner Next and subsequent explicit Approved select the [P1-05 API envelope](API_Roadmap_Details.md#p1-05--api-implementation-envelope-authorized-asset-pages-and-first-alarm-reader-appointment--2026-12-10). [API #291](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/48624224976) and [WEB #163](https://github.com/CHOUABBIA-AMINE/HyFloWEB/actions/runs/48624232037) passed. Owner-approved one-time audited company first alarm reader uses existing role/grant models, no setup permission defaults or ordinary delegation changes. Exact information/schematic/composition and asset-specific alarm read DTOs, current admission plus alarm.read, recorded (not historically certified) revision attribution, 4 create/20 update scope and synthetic MySQL acceptance registered. No telemetry API or C4/C5 workflow unblocking. Publish `docs(roadmap): register P1-05 API asset page envelope` on API main only. Shared roadmap and WEB unchanged. After documentation CI passes, owner Next selects `feat(workspace): expose authorized asset information schematic composition and alarms`. Subsequent API acceptance and WEB stages are separately selected.

### P1-05 — API integration inventory allowlist amendment — 2026-12-10

**Status: IN PROGRESS (implementation scope amendment).** [API Build #292](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/48640459992) passed. The unchanged CI selector rejects adding the two required IdentityAuthorizationIT methods unless their exact names are added to the existing shard manifest. The [bounded envelope amendment](API_Roadmap_Details.md#p1-05--api-implementation-envelope-amendment-for-mysql-test-accounting--2026-12-10) admits that one path and preserves the 83-case acceptance requirement, existing workflows and executable scope otherwise. Publish `docs(roadmap): register P1-05 API integration inventory scope`. Resume the same API implementation after the exact-SHA documentation check.

### P1-05 — API asset page development acceptance — 2026-12-11

**Status: ACCEPTED for API development; parent IN PROGRESS.** Owner Next selects [API development acceptance](API_Roadmap_Details.md#p1-05--api-asset-page-development-acceptance--2026-12-11). [API Build #294](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/48652009078) at `3efafa5172e9c6e37dcc8095f32569e29298a367` passed 48 unit and 83 MySQL integration cases exactly once; all 25 paths match the amended envelope. Authorized information/schematic/composition, recorded asset alarm pages, live denial/revocation, first-reader appointment, transactional audit rollback, concurrency and runtime OpenAPI are evidenced within the synthetic suite. Optional security scan skipped. No executable, schema, shared-roadmap or WEB changes. Publish `docs(roadmap): accept P1-05 API asset page contracts`. After exact-SHA documentation CI passes, owner Next selects P1-05 WEB implementation envelope registration pinned to this accepted API executable. P1-05 remains in_progress pending paired acceptance; P1-06 remains Planned.

### P1-05 — Paired asset page development closure — 2026-12-11

**Status: COMPLETED (development).** [API #294](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/48652009078) at `3efafa5172e9c6e37dcc8095f32569e29298a367` passed 48 unit and 83 MySQL integration cases; [API #295](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/48719323135) passed API acceptance documentation. [WEB #166](https://github.com/CHOUABBIA-AMINE/HyFloWEB/actions/runs/48730858456) at `2dd7c79f6ac7742bcedd286313c997490bbf28f1` passed 105 controlled Chromium tests and 18 live browser executions against that exact API pin. All 14 registered WEB executable paths match; failed #165 and its one-path localized response assertion correction are retained in [paired closure evidence](API_Roadmap_Details.md#p1-05--paired-asset-page-development-closure--2026-12-11). Documentation only; shared roadmap P1-05 completed, P1-06 Planned. After both closure CI checks pass, owner Next selects P1-06 C1–C3 management/CRUD inventory and bounded package registration. Disabled Telemetry remains deferred; P1-07 retains integrated operator/GIS dispositions. Publish with `docs(roadmap): close P1-05 paired asset page development` in both repositories.

### P1-06 — C1–C3 management inventory and bounded delivery packages — 2026-12-11

**Status: IN PROGRESS (inventory and registration only).** [API #296](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/48744864230) and [WEB #167](https://github.com/CHOUABBIA-AMINE/HyFloWEB/actions/runs/48744866784) passed P1-05 paired closure. [Inventory and package register](API_Roadmap_Details.md#p1-06--c1c3-management-inventory-and-bounded-delivery-packages--2026-12-11) records 107 C1–C3 model source classes across 12 owner modules, actual existing public management/read mappings, missing operations, explicit unsupported lifecycle/evidence operations and thirteen bounded planned packages P1-06.01–.13 with dependencies and functional acceptance. First geography/location management, then remaining reference, organization, Identity administration, Party, Facility, Topology, Equipment and Coordination configuration/workflow/notification/integration/audit. Existing APIs are reused; no generic table CRUD, universal write authority, hard delete of protected records or C4–C6 activation. No executable work selected; each package requires exact envelope and owner selection. Publish `docs(roadmap): register P1-06 management inventory and packages` in both repositories; shared roadmap P1-06 in_progress. After both documentation CI checks pass, owner Next selects P1-06.01 API scope/envelope registration only. P1-07 remains Planned.

### P1-06 — Owner scope amendment: dynamic business data and core engineering assets — 2026-12-11

**Status: IN PROGRESS (scope amendment only).** [API #297](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/48751472493) and [WEB #168](https://github.com/CHOUABBIA-AMINE/HyFloWEB/actions/runs/48751477980) passed. Owner excludes standalone static/moderate data management interfaces but explicitly includes PipelineSystem, Pipeline, PipelineSegment, Coordinate, Facility and Equipment as core HyFlo value. [Amended scope and dispositions](API_Roadmap_Details.md#p1-06--owner-scope-amendment-dynamic-business-data-and-core-engineering-assets--2026-12-11) retain source inventory and historic IDs, narrow active implementation to .03 Organization, .04 Identity, .05 Party, .06 Facility, .07 Topology, .08 Equipment, with required relationships and minimal read/lookup or facility Location support; .13 becomes documentation-only closure. Standalone .01/.02/.09–.12 and Audit UI are deferred; existing APIs and audit/security obligations remain intact. Shared roadmap wording amended, status unchanged. No executable work or package implementation selected. Publish `docs(roadmap): narrow P1-06 to dynamic and core engineering management` in both repositories. After both exact-SHA documentation CI checks pass, owner Next selects P1-06.03 Organization API envelope registration; supersedes previous .01 selection. P1-07 remains Planned.

### P1-06.03 — Organization API implementation envelope and first-manager authorization — 2026-12-11

**Status: IN PROGRESS (API envelope registered; implementation not yet selected).** Owner approved the revised P1-06 scope and the explicit first-manager authorization policy. [API #298](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/48757541243) and [WEB #169](https://github.com/CHOUABBIA-AMINE/HyFloWEB/actions/runs/48757547286) passed. [Registered Organization API envelope](API_Roadmap_Details.md#p1-0603--organization-api-implementation-envelope-and-first-manager-authorization--2026-12-11) specifies company-owned unit/employee/assignment workflows, shared position management, assignment-derived ownership, four capabilities without setup grants, two narrowly audited one-time appointments, 8 create/25 update implementation paths, transactional evidence and two focused real HTTP/MySQL scenarios (85 expected integration cases). No root creation/reparenting, mixed-company employee adoption, cross-company transfers, arbitrary historic mutations or standalone catalog edits; preserve Identity links, protected references and ordinary delegation. Registration changes only this register and the API detail register; shared roadmap and WEB unchanged. Publish `docs(roadmap): register P1-06.03 organization API envelope`. After exact-SHA documentation CI passes, owner Next selects `feat(organization): deliver authorized organization and position management`; API acceptance and WEB handoff remain separate. P1-06 stays in_progress.

### P1-06.03 — Approved shared position lock allowlist correction — 2026-12-11

**Status: IN PROGRESS (scope correction).** [API Build #299](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/48770145426) passed on the registered envelope. The owner approved adding only `src/main/java/dz/sh/hyflo/modules/foundation/organization/application/service/EmployeeAssignmentService.java` to the implementation allowlist so existing assignment creation and transfer take the same target position lock as deactivation. See the [approved scope correction](API_Roadmap_Details.md#p1-0603--approved-assignment-lock-scope-correction--2026-12-11). The implementation scope now permits 8 creations and 26 updates. The existing concurrency scenario and expected 85-case MySQL inventory remain the gate. Publish `docs(roadmap): authorize P1-06.03 assignment position locking`, then resume the selected implementation after exact-SHA documentation CI passes.

### P1-06.03 — API CI correction for the first position-manager appointment — 2026-12-11

**Status: IN PROGRESS (CI correction).** [Build #301](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/48784411287) passed unit/package and MySQL shards B and C. Shard A failed an existing reflection assertion for PlatformRoleGrantService. The [bounded correction](API_Roadmap_Details.md#p1-0603--correct-the-platformrolegrant-service-regression-assertion--2026-12-11) adds the registered audit dependency and position-manager appointment to the assertions in HyFloApiIT. Update that test and the two append-only API registers with `fix(test): align platform grant assertions with organization appointment`. API acceptance remains gated on full CI at the corrected SHA.

### P1-06.03 — API development acceptance review and bounded authorization correction — 2026-12-11

**Status: BLOCKED for API acceptance (P1-06 remains IN PROGRESS).** [API Build #302](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/48787959564) succeeded at `9b8f810c282079eb288f1aa3f794a6dae899c3f3`: 48 unit tests and 85 MySQL cases exactly once, all required jobs passed. The 34 implementation paths and three registered CI-repair paths match their envelopes. The [acceptance review and bounded correction](API_Roadmap_Details.md#p1-0603--api-development-acceptance-review-and-bounded-authorization-correction--2026-12-11) identifies one source-confirmed mismatch: company Organization reads omit the registered HUMAN-only admission despite ordinary direct grants being available to SERVICE accounts. Green CI does not establish that missing requirement. Register a two-path correction (Identity OrganizationManagementAuthorizationService and IdentityAuthorizationIT only), reuse the live profile gate, close the specific existing scenario evidence gaps without adding test cases, and preserve grant semantics and the 48/85 full gate. Publish `docs(roadmap): record P1-06.03 API acceptance blocker` append-only in the two API registers; no shared roadmap or WEB changes. After documentation CI passes, owner Next selects `fix(organization): enforce human-only company management reads`. API acceptance and WEB handoff remain gated on the corrected exact-SHA evidence; no additional owner policy approval.

### P1-06.03 — Organization API development acceptance — 2026-12-11

**Status: ACCEPTED for API development (P1-06 remains IN PROGRESS).** [API Build #304](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/48823693636) passed on executable `955b2edc900ea80962339d67d00a4c06cc5fa7f6`: 48 unit tests, 85 MySQL integration cases run exactly once, required jobs and aggregate verification succeeded. [Acceptance evidence and boundary](API_Roadmap_Details.md#p1-0603--organization-api-development-acceptance--2026-12-11) close the registered HUMAN-only company management read blocker and the two existing scenario evidence gaps. Exactly two correction paths, unchanged grant/default semantics and no new test cases. The accepted API pin is the corrected executable, not this documentation commit. Publish `docs(roadmap): accept P1-06.03 organization API for development` append-only in the two API registers. After exact-SHA documentation CI passes, owner Next selects P1-06.03 WEB envelope registration against the accepted API pin; WEB implementation and paired closure remain separately selected. No shared roadmap or WEB change, no advance to P1-06.04.

### P1-06.03 — Paired Organization development closure — 2026-12-11

**Status: COMPLETED (paired synthetic development; P1-06 remains IN PROGRESS).** [API #304](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/48823693636) on executable `955b2edc900ea80962339d67d00a4c06cc5fa7f6` passed 48 unit and 85 MySQL cases exactly once; [WEB #171](https://github.com/CHOUABBIA-AMINE/HyFloWEB/actions/runs/48885495855) on executable `a7a151ce0d6d4977415d808146f3ea1181591266` passed 107 controlled Chromium and 19 live browser executions against the exact API pin. Independent acceptance documentation [API #305](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/48833419317) and [WEB #172](https://github.com/CHOUABBIA-AMINE/HyFloWEB/actions/runs/48887837882) passed. [Paired closure evidence and limitations](API_Roadmap_Details.md#p1-0603--paired-organization-development-closure--2026-12-11) close the registered Organization package for development, preserving the accepted executable pair and prior evidence. Append only the API and WEB detail registers and this register with `docs(roadmap): close P1-06.03 paired organization development`; shared roadmap unchanged. After both exact-SHA closure documentation checks pass, owner Next selects P1-06.04 Identity contract review/envelope registration (WEB first where existing APIs suffice; identify material gaps only). No new executable work, no P1-06 phase completion or P1-07 advancement.

### P1-06.04 — Paired Identity development closure — 2026-12-12

**Status: COMPLETED (paired synthetic development; P1-06 remains IN PROGRESS).** Existing API [Build #304](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/48823693636) at `955b2edc900ea80962339d67d00a4c06cc5fa7f6` passed 48 unit and 85 MySQL integration cases exactly once. Corrected WEB [Build #178](https://github.com/CHOUABBIA-AMINE/HyFloWEB/actions/runs/48951902285) at `07a4cad3d947b4b8dd6d36dec3e99e69d12705e1` passed 109 controlled Chromium tests and 20 live executions against that exact API pin. Prerequisite documentation [API #306](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/48888386905) and [WEB #179](https://github.com/CHOUABBIA-AMINE/HyFloWEB/actions/runs/48952827768) passed. [Paired closure evidence and limitations](API_Roadmap_Details.md#p1-0604--paired-identity-development-closure--2026-12-12) record reuse of existing Identity APIs, corrected database-driven selectors and protected browser workflow. Append only the two API registers and WEB detail register with `docs(roadmap): close P1-06.04 paired identity development`; both shared roadmap copies unchanged. After both exact-SHA closure documentation checks pass, owner Next selects P1-06.05 External counterparties scope and contract review/envelope registration. No new API implementation, P1-06 completion, P1-07 advancement or production acceptance.

### P1-06.05 — External counterparties scope and contract review — 2026-12-12

**Status: IN PROGRESS (contract review completed; authorization policy approval required).** Prerequisite paired Identity closure [API #307](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/48954025417) and [WEB #180](https://github.com/CHOUABBIA-AMINE/HyFloWEB/actions/runs/48954028704) passed. [P1-06.05 review and proposed boundary](API_Roadmap_Details.md#p1-0605--external-counterparties-scope-and-contract-review--2026-12-12) establishes that Party has seven persistence models and marker repositories but no executable management API; API first. Party has global code and no company owner. Proposed shared platform master with independent unassigned platform-party.read/manage definitions and a separate audited one-time first Party manager appointment; ordinary delegation cannot assign the first holder without an approved bootstrap exception. Preserve existing Organization/Party distinction and initial grants. Owner approval of shared exposure and first appointment required before exact API envelope registration. No executable change, shared roadmap change, new table, permission/grant or catalog seed. After both review documentation checks pass and policy approval, select the bounded API envelope registration; WEB implementation and P1-06.06 onward unselected.

### P1-06.05 — External counterparties API implementation envelope — 2026-12-12

**Status: IN PROGRESS (API implementation registered, not executed).** Owner approved all four proposed P1-06.05 decisions and selected this registration. [API #308](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/48954642673) and [WEB #181](https://github.com/CHOUABBIA-AMINE/HyFloWEB/actions/runs/48954645350) passed on exact review heads. [Executable envelope](API_Roadmap_Details.md#p1-0605--external-counterparties-api-implementation-envelope--2026-12-12) registers shared Party master, independent optional manifest v16 permissions, distinct audited one-time first-manager appointment, bounded Party/profile/status/address/contact/role commands and owner geography lookups, unchanged tables and references. 8 create/23 update/0 delete paths; two new focused MySQL cases expected 48 unit/87 integration, no new unit case or CI gate weakening. Existing configured status classification only (no invented status taxonomy/consumer lifecycle); subordinate deletion deferred. Append only both API registers with `docs(roadmap): register P1-06.05 external counterparties API envelope`. After exact-SHA documentation CI passes, owner Next selects `feat(party): deliver authorized external counterparty management`. WEB/shared roadmap unchanged; no executable work, later stages or production acceptance selected.

### P1-06.05 — External counterparties API development acceptance — 2026-12-12

**Status: ACCEPTED for API development (P1-06 remains IN PROGRESS).** [API #311](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/48967163065) passed on corrected executable `cf4281f6b024d00625f6339412c01d375ef38363`: 48 unit and 87 real MySQL integration cases run exactly once. [Acceptance evidence and boundary](API_Roadmap_Details.md#p1-0605--external-counterparties-api-development-acceptance--2026-12-12) records all 31 implementation paths matching the registered envelope, failed #310 and one-path test-only permission-catalog/pagination correction, live authorization, audited first appointment, profile/status/address/contact/role and geography, concurrent role interval and atomic audit rollback, selected runtime OpenAPI and limitations. No executable edits here; optional security scan skipped. Publish `docs(roadmap): accept P1-06.05 external counterparties API for development` append-only in the two API registers. After exact-SHA documentation CI passes, owner Next selects P1-06.05 WEB envelope registration pinned to the corrected executable; no shared-roadmap or WEB change, paired acceptance and later stages remain unselected.

### P1-06.05 — Paired external counterparties development closure — 2026-12-12

**Status: COMPLETED (paired synthetic development; P1-06 remains IN PROGRESS).** Corrected API [Build #311](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/48967163065) at `cf4281f6b024d00625f6339412c01d375ef38363` passed 48 unit and 87 MySQL integration cases exactly once. WEB [Build #183](https://github.com/CHOUABBIA-AMINE/HyFloWEB/actions/runs/48971379659) at `ed52e6b48b539b0110e9e198458d32c272c8f529` passed production build, 111 controlled Chromium tests and 21 live executions against that exact API pin. Prerequisite acceptance documentation [API #312](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/48969034772) and [WEB #184](https://github.com/CHOUABBIA-AMINE/HyFloWEB/actions/runs/48976471532) passed. [Paired closure evidence and limitations](API_Roadmap_Details.md#p1-0605--paired-external-counterparties-development-closure--2026-12-12) preserve shared Party master, independent permissions and audited appointment, profile/status/address/contact/role and geography workflow, real reader delegation and same-bearer revocation. Append only the two API registers and WEB detail register with `docs(roadmap): close P1-06.05 paired external counterparties development`; shared roadmap unchanged. After both exact-SHA closure documentation checks pass, owner Next selects P1-06.06 Core facilities scope and contract review/envelope registration only. No new executable work, P1-06 completion, P1-07 advancement, SITE or production acceptance.

### P1-06.06 — Core facilities scope and contract review — 2026-12-12

**Status: IN PROGRESS (contract review; API first; policy approval required).** Prerequisite paired Party closure [API #313](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/48976857000) and [WEB #185](https://github.com/CHOUABBIA-AMINE/HyFloWEB/actions/runs/48976861212) passed. [P1-06.06 review and proposed boundary](API_Roadmap_Details.md#p1-0606--core-facilities-scope-and-contract-review--2026-12-12) records the existing Facility/FacilityProduct/FacilityParty models and missing management API, owner-scoped access, proposed optional independent GLOBAL permissions and named first manager appointment (ordinary exact-role delegation cannot provision first holder), existing classification selectors, Reference copy-on-write location correction, explicit same-company hierarchy/lifecycle and association unlink policy. Preserve connected-only map admission and existing owner APIs. No executable work, new grant, schema or shared-roadmap edit. Append only the two API registers and WEB detail register with `docs(roadmap): review P1-06.06 core facilities contracts`. After both review documentation gates pass and owner approves proposed policies, select exact API implementation envelope registration; WEB implementation and later stages remain unselected.

### P1-06.06 — Core facilities API implementation envelope — 2026-12-12

**Status: IN PROGRESS (owner approved; API implementation registered, not executed).** Owner approved all recommendations including atomic separate read-role/manage-role first-manager appointment. Review [API #314](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/48978192872) and [WEB #186](https://github.com/CHOUABBIA-AMINE/HyFloWEB/actions/runs/48978196386) passed on exact heads. [Executable envelope](API_Roadmap_Details.md#p1-0606--core-facilities-api-implementation-envelope--2026-12-12) fixes 17 method/path pairs, manifest v17 (63 definitions, no default grant changes), two-role per-company audited initialization preserving ordinary exact-role delegation, Facility version A_01 and controlled owner/profile/status/parent/lifecycle/Location commands, audited current product/party unlink, owner reference contracts and existing connected-only map publication. 10 create/25 update/0 delete paths; two focused new MySQL cases expected 48 unit/89 integration with preserved gates. Append only both API registers with `docs(roadmap): register P1-06.06 core facilities API envelope`. After exact-SHA documentation CI passes, owner Next selects `feat(assets): deliver authorized core facility management`. No executable or schema change now, WEB/shared roadmap unchanged, later stages remain unselected.

### P1-06.06 — API implementation selection and reconciliation — 2026-12-12

**IN PROGRESS.** [Registered scope reconciliation](API_Roadmap_Details.md#p1-0606--bounded-implementation-reconciliation--2026-12-12) adds exact authenticated routing and Reference service contract assertions plus both register entries to the selected implementation. Preserve all acceptance gates. No acceptance or WEB advancement here.

### P1-06.06 — Core facilities API development acceptance — 2026-12-12

**Status: API accepted for synthetic development; paired P1-06.06 and parent P1-06 remain IN PROGRESS.** Exact executable `793cebe91b1967f831c540b49bd29110e3164e1a` [Build #316](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/48983666970) passed 48 unit and 89 real MySQL cases exactly once (A28/B22/C39). [Acceptance evidence and limitations](API_Roadmap_Details.md#p1-0606--core-facilities-api-development-acceptance--2026-12-12) verify 10 creations/29 updates/0 deletions within reconciled scope, independent permissions and atomic two-role first appointment, live authorization and delegation, versioned Facility commands, Reference-owned copy-on-write and audited links, connected map/readback, competing hierarchy and rollback, runtime OpenAPI representative checks. Positive ownership/status command source reviewed but not independently HTTP-tested in new scenarios; optional security scan skipped. No new executable work or SITE/production acceptance. Append only both registers with `docs(roadmap): accept P1-06.06 core facilities API for development`. After exact-SHA documentation CI passes, owner Next selects WEB implementation envelope registration pinned to the accepted executable and accounts for mandatory Facility A_01 in synthetic SQL; no later stage selected.


### P1-06.06 — Paired core facilities development closure — 2026-12-12

**Status: COMPLETED (paired synthetic development; parent P1-06 remains IN PROGRESS).** API [Build #316](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/48983666970) at `793cebe91b1967f831c540b49bd29110e3164e1a` passed 48 unit and 89 real MySQL integration cases exactly once. WEB [Build #188](https://github.com/CHOUABBIA-AMINE/HyFloWEB/actions/runs/48990231442) at `5decaf3a92054e67bb898e296e644184e904f906` passed production build, 113 controlled Chromium tests and 22 live executions against the exact API pin. Prerequisite acceptance documentation [API #317](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/48985417842) and [WEB #189](https://github.com/CHOUABBIA-AMINE/HyFloWEB/actions/runs/49022397470) passed. [Paired closure evidence and limits](API_Roadmap_Details.md#p1-0606--paired-core-facilities-development-closure--2026-12-12) records authorized versioned Facility maintenance, independent atomic manager appointment, Reference copy-on-write location, audited association changes, positive ownership/status browser evidence, connected map and asset readback and revocation. Append only both API registers and WEB detail register with `docs(roadmap): close P1-06.06 paired core facilities development`; shared roadmap unchanged. After both exact-SHA closure documentation checks pass, owner Next selects P1-06.07 Core network scope and contract review/envelope registration only. No new executable work, parent completion, P1-07 advancement or operational acceptance.


### P1-06.07 — Core network scope and contract review — 2026-12-12

**Status: IN PROGRESS (contract review; API first; owner policy approval required).** Prerequisite paired Facility closure [API #318](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/49023725836) and [WEB #190](https://github.com/CHOUABBIA-AMINE/HyFloWEB/actions/runs/49023729304) passed. [P1-06.07 review and proposed contract boundary](API_Roadmap_Details.md#p1-0607--core-network-scope-and-contract-review--2026-12-12) records the eight current Topology entities, missing management API, independent proposed company GLOBAL topology.read/manage and named atomic first appointment, revision evidence freeze proposal, connection-scoped node ownership, units/chainage/dependency and current relationship boundaries, owner selectors and existing map/geometry/schematic readback. No executable work, new grant, schema or shared roadmap change. Append only the two API registers and WEB detail register with `docs(roadmap): review P1-06.07 core network contracts`. After both review documentation gates pass and owner approves proposed policies, select exact API implementation envelope registration. WEB implementation and later stages remain unselected.
