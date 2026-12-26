# HyFloAPI Functional Module Register

**Status:** ADOPTED package classification and ownership design, 2026-11-24.
**Implementation reality:** all 25 roots and four internal layers exist as package-info documentation only at [e513487](https://github.com/CHOUABBIA-AMINE/HyFloAPI/commit/e5134870a11469a77eb5bf0e1d81fb2455ef3e74); no business lifecycle is implemented. This register describes intended ownership, not a current entity or API inventory.

## 1. Six functional sets

| Ring | Set | Modules | Count |
|---|---|---|---:|
| C1 | Foundation | infra, identity, organization, reference | 4 |
| C2 | Coordination | configuration, audit, workflow, notification, integration | 5 |
| C3 | Engineering | topology, assets, party | 3 |
| C4 | Operation | telemetry, monitoring, planning, custody, documents, reporting | 6 |
| C5 | Safety | alarm, incident, integrity, leakdetection, hse | 5 |
| C6 | Intelligence | analytics, risk, simulation | 3 |
| | Total | | 26 |

The exact Java package pattern is `dz.sh.hyflo.modules.<set>.<module>`. Set names are lowercase singular. Preserve existing assets/documents spellings; no rename has been selected. Each root follows [ARCHITECTURE.md](ARCHITECTURE.md). A ring is not a dependency graph or deployment boundary.

## 2. Module responsibility and exclusions

### C1 — Foundation

| Module/package suffix | Authoritative responsibilities | Ownership boundary |
|---|---|---|
| [foundation/infra](../src/main/java/dz/sh/hyflo/modules/foundation/infra) | Shared file identity, metadata and storage references. | Identity, Party, Topology and Documents refer to files by stable ID. |
| [foundation/identity](https://github.com/CHOUABBIA-AMINE/HyFloAPI/tree/e5134870a11469a77eb5bf0e1d81fb2455ef3e74/src/main/java/dz/sh/hyflo/modules/foundation/identity) | Local users, credentials, principals, roles, permissions, grants and authorization evidence. | Organization supplies employee/company scope; platform.security implements enforcement. No external identity provider. |
| [foundation/organization](https://github.com/CHOUABBIA-AMINE/HyFloAPI/tree/e5134870a11469a77eb5bf0e1d81fb2455ef3e74/src/main/java/dz/sh/hyflo/modules/foundation/organization) | Organizational units (including companies classified by OrganizationUnitType code COMPANY), employees, positions, assignments, hierarchy and responsibilities/operational scope. | Owns internal organization; uses Reference for shared geography, not identity credentials or external party profiles. |
| [foundation/reference](https://github.com/CHOUABBIA-AMINE/HyFloAPI/tree/e5134870a11469a77eb5bf0e1d81fb2455ef3e74/src/main/java/dz/sh/hyflo/modules/foundation/reference) | Shared countries/geography, languages, MeasurementDomain, MeasurementUnit, MeasurementMetric, OperationType, common catalogs and localized reference labels. | HyFlo-specific additional module; owns only shared catalogs. Module-specific classifications remain in their owner; platform.localization resolves application messages. |

### C2 — Coordination

| Module/package suffix | Authoritative responsibilities | Ownership boundary |
|---|---|---|
| [coordination/configuration](https://github.com/CHOUABBIA-AMINE/HyFloAPI/tree/e5134870a11469a77eb5bf0e1d81fb2455ef3e74/src/main/java/dz/sh/hyflo/modules/coordination/configuration) | Typed business settings, definitions, values, effective versions and feature flags. | No secrets or Spring wiring; settings cannot silently change historical engineering inputs. |
| [coordination/audit](https://github.com/CHOUABBIA-AMINE/HyFloAPI/tree/e5134870a11469a77eb5bf0e1d81fb2455ef3e74/src/main/java/dz/sh/hyflo/modules/coordination/audit) | Audit events, access records, before/after evidence, actor/time and audit export. | Workflow owns process transitions; audit does not authorize or mutate owner records. |
| [coordination/workflow](https://github.com/CHOUABBIA-AMINE/HyFloAPI/tree/e5134870a11469a77eb5bf0e1d81fb2455ef3e74/src/main/java/dz/sh/hyflo/modules/coordination/workflow) | Workflow definitions, steps, assignments, tasks, controlled transitions, decisions and state history. | Records participant and exact revision; owning module enforces final business invariant; audit retains cross-cutting evidence. |
| [coordination/notification](https://github.com/CHOUABBIA-AMINE/HyFloAPI/tree/e5134870a11469a77eb5bf0e1d81fb2455ef3e74/src/main/java/dz/sh/hyflo/modules/coordination/notification) | Templates, notification requests, messages, recipients, delivery attempts and acknowledgments. | Delivery status is not workflow approval or alarm acknowledgment; no external delivery claim without proof. |
| [coordination/integration](https://github.com/CHOUABBIA-AMINE/HyFloAPI/tree/e5134870a11469a77eb5bf0e1d81fb2455ef3e74/src/main/java/dz/sh/hyflo/modules/coordination/integration) | External-system registration, exchanges, import/export jobs and rejected/dead-letter records. | Technical connectivity belongs to platform.integration; owners validate ingested business data. No live OT assumption. |

### C3 — Engineering

| Module/package suffix | Authoritative responsibilities | Ownership boundary |
|---|---|---|
| [engineering/topology](https://github.com/CHOUABBIA-AMINE/HyFloAPI/tree/e5134870a11469a77eb5bf0e1d81fb2455ef3e74/src/main/java/dz/sh/hyflo/modules/engineering/topology) | Pipeline systems, pipelines, segments, nodes, supply/delivery connectivity and versioned hydraulic network definition. | Owns network identity and connectivity; references Party supplier/receiver and Assets physical installation IDs. No duplicate equipment master. |
| [engineering/assets](https://github.com/CHOUABBIA-AMINE/HyFloAPI/tree/e5134870a11469a77eb5bf0e1d81fb2455ef3e74/src/main/java/dz/sh/hyflo/modules/engineering/assets) | Physical installations/stations, equipment, specifications, lifecycle, maintainable assets, condition records and work orders. | HyFlo-specific ownership of physical asset records; topology owns network projection, Integrity owns defect assessment, no direct foreign work-order creation. |
| [engineering/party](https://github.com/CHOUABBIA-AMINE/HyFloAPI/tree/e5134870a11469a77eb5bf0e1d81fb2455ef3e74/src/main/java/dz/sh/hyflo/modules/engineering/party) | External suppliers, customers, shippers, contractors, party identity/profile and role assignments. | Distinct from operator organization/employee identity; references from topology and custody identify accountable counterparties. |

### C4 — Operation

| Module/package suffix | Authoritative responsibilities | Ownership boundary |
|---|---|---|
| [operation/telemetry](https://github.com/CHOUABBIA-AMINE/HyFloAPI/tree/e5134870a11469a77eb5bf0e1d81fb2455ef3e74/src/main/java/dz/sh/hyflo/modules/operation/telemetry) | Sources, points, effective bindings, raw readings, qualified readings, Reference-owned metric/unit/operation IDs, timestamps and data quality. | Topology/assets provide source context; preserve raw provenance and qualification. No monitoring rule ownership. |
| [operation/monitoring](https://github.com/CHOUABBIA-AMINE/HyFloAPI/tree/e5134870a11469a77eb5bf0e1d81fb2455ef3e74/src/main/java/dz/sh/hyflo/modules/operation/monitoring) | Operating rules, limits/evaluations, plan-versus-actual deviation evidence. | Consume approved targets and trusted observations; do not overwrite telemetry or automatically actuate equipment. |
| [operation/planning](https://github.com/CHOUABBIA-AMINE/HyFloAPI/tree/e5134870a11469a77eb5bf0e1d81fb2455ef3e74/src/main/java/dz/sh/hyflo/modules/operation/planning) | Planning periods, operational plans, revisions, targets and nominations. | Owns authorized targets and historical versions; Workflow approves exact revision, Monitoring consumes accepted target. |
| [operation/custody](https://github.com/CHOUABBIA-AMINE/HyFloAPI/tree/e5134870a11469a77eb5bf0e1d81fb2455ef3e74/src/main/java/dz/sh/hyflo/modules/operation/custody) | Custody measurement periods, transfer tickets, quantities, discrepancy and reconciliation records. | References metering/party and evidence; does not replace raw telemetry. Classified Operation, not Safety. |
| [operation/documents](https://github.com/CHOUABBIA-AMINE/HyFloAPI/tree/e5134870a11469a77eb5bf0e1d81fb2455ef3e74/src/main/java/dz/sh/hyflo/modules/operation/documents) | Documents, versions and governed target links. | Owns document revisions and access scope. References Foundation Infra file IDs and Workflow decisions. |
| [operation/reporting](https://github.com/CHOUABBIA-AMINE/HyFloAPI/tree/e5134870a11469a77eb5bf0e1d81fb2455ef3e74/src/main/java/dz/sh/hyflo/modules/operation/reporting) | Report definitions, requests, runs and generated output-artifact metadata. | Uses scoped owner evidence; Analytics owns computed insights and Documents owns controlled document versions. |

### C5 — Safety

| Module/package suffix | Authoritative responsibilities | Ownership boundary |
|---|---|---|
| [safety/alarm](https://github.com/CHOUABBIA-AMINE/HyFloAPI/tree/e5134870a11469a77eb5bf0e1d81fb2455ef3e74/src/main/java/dz/sh/hyflo/modules/safety/alarm) | Alarm lifecycle, severity, acknowledgment, closure, shelving and suppression evidence. | Consumes admitted monitoring or leak evidence; deduplicate and preserve actor authority; no direct OT control. |
| [safety/incident](https://github.com/CHOUABBIA-AMINE/HyFloAPI/tree/e5134870a11469a77eb5bf0e1d81fb2455ef3e74/src/main/java/dz/sh/hyflo/modules/safety/incident) | Incident lifecycle, related cases, response actions, investigation and closure evidence. | Not every alarm is an incident; explicit escalation and authorized closure. |
| [safety/integrity](https://github.com/CHOUABBIA-AMINE/HyFloAPI/tree/e5134870a11469a77eb5bf0e1d81fb2455ef3e74/src/main/java/dz/sh/hyflo/modules/safety/integrity) | Integrity programs, assessments, inspection evidence, pipeline defects, degradation and integrity cases. | References asset/topology identity; Assets owns maintenance work orders, Integrity owns assessment and recommendations. |
| [safety/leakdetection](https://github.com/CHOUABBIA-AMINE/HyFloAPI/tree/e5134870a11469a77eb5bf0e1d81fb2455ef3e74/src/main/java/dz/sh/hyflo/modules/safety/leakdetection) | Suspected leak candidates, localization evidence, detection cases and escalation links. | Consumes eligible telemetry/monitoring and topology context; no certified detection or autonomous response inferred. |
| [safety/hse](https://github.com/CHOUABBIA-AMINE/HyFloAPI/tree/e5134870a11469a77eb5bf0e1d81fb2455ef3e74/src/main/java/dz/sh/hyflo/modules/safety/hse) | HSE cases, corrective/preventive actions, closure, compliance and permit-to-work records. | Owns HSE lifecycle, not general asset records or quantitative risk model; no safety-system certification. |

### C6 — Intelligence

| Module/package suffix | Authoritative responsibilities | Ownership boundary |
|---|---|---|
| [intelligence/analytics](https://github.com/CHOUABBIA-AMINE/HyFloAPI/tree/e5134870a11469a77eb5bf0e1d81fb2455ef3e74/src/main/java/dz/sh/hyflo/modules/intelligence/analytics) | Curated datasets, metric/projection runs, trends, insights and digital-twin readiness evidence. | Consumes qualified owner data; does not mutate measurements, plans or asset truth; disclose assumptions and quality. |
| [intelligence/risk](https://github.com/CHOUABBIA-AMINE/HyFloAPI/tree/e5134870a11469a77eb5bf0e1d81fb2455ef3e74/src/main/java/dz/sh/hyflo/modules/intelligence/risk) | Risk registers, assessments, matrix cells, evidence links, likelihood/consequence and prioritization. | Version method and evidence; HSE owns cases, Integrity owns defects; no invented risk thresholds. |
| [intelligence/simulation](https://github.com/CHOUABBIA-AMINE/HyFloAPI/tree/e5134870a11469a77eb5bf0e1d81fb2455ef3e74/src/main/java/dz/sh/hyflo/modules/intelligence/simulation) | Versioned models/scenarios, run provenance, optimization candidates and human-facing recommendations. | Scenario preparation initially only; internal numerical engine and external solver adapters deferred until explicit selection. No live control. |


## 3. High-risk ownership decisions

| Boundary | Decision |
|---|---|
| Identity / Organization | Account identity and credentials versus employment, scope and organizational responsibilities. Users need not be employees; grants must be explicitly scoped. |
| Reference / Configuration | Catalog identity and translations versus typed effective business settings. Changing labels never changes behavior; changing setting versions never rewrites history. |
| Organization / Party | Operator's organizational responsibility versus external commercial/operational actor. Do not duplicate a company merely to represent a party role without explicit identity mapping. |
| Topology / Assets | Topology owns connectivity and network/pipe records; Assets owns physical station and equipment technical identity. Use stable links rather than two independent masters. Exact ownership of any historical field must be checked against its meaning before import. |
| Telemetry / Monitoring | Raw/qualified observation versus rule evaluation/deviation. Monitoring must cite actual qualified evidence and applicable approved target/limit. |
| Audit / Workflow | General action/decision provenance versus process definition and controlled state transition; Workflow must record who decided. |
| Alarm / LeakDetection / Incident | Alarm lifecycle versus suspected leak case versus actual incident investigation; explicit escalation, no implicit equivalence. |
| Assets / Integrity / HSE | Physical asset and maintenance versus condition/defect assessment versus HSE case/permit. |
| Custody / Telemetry | Governed transfer accounting versus source measurement; retain references and uncertainty, not competing raw truth. |
| Documents / Reporting / Analytics | Controlled document versions versus report execution/output metadata versus dataset/metric/insight. |
| Risk / Simulation | Risk evaluation versus scenario, run and recommendation; neither owns operational control. |

## 4. Candidate collaboration sequence

These are proposed consumers, not implemented exported contracts or a universal dependency allowlist.

| Consumer | Owner prerequisites / contract intent |
|---|---|
| Identity | Organization scope/employee eligibility, Reference language |
| Topology | Organization ownership, Party supply/delivery counterparty, Assets physical references |
| Assets | Organization ownership, Party manufacturer/supplier, topology linkage by stable ID |
| Planning | Topology/Assets eligible resource, Party nomination counterparty, Workflow approval |
| Telemetry | Topology/Assets point association, Reference unit, Integration optional ingestion |
| Monitoring | Planning target, Telemetry qualified observation, engineering baseline |
| Alarm / LeakDetection | Monitoring evaluation, eligible observation and topology; authorized escalation to Incident |
| Integrity / HSE | Assets and Topology references; Workflow decisions and Incident links where applicable |
| Custody | Party, Telemetry and governed measurement period |
| Reporting | Approved owner reads, Documents artifact link, Analytics metrics where applicable |
| Analytics / Risk | Approved owner evidence and versioned engineering context |
| Simulation | Published topology/asset inputs, qualified measurements, planning targets and explicit scenario inputs |
| Workflow / Audit / Notification | Explicit target/actor contracts; avoid cyclic service graphs and private repository access |

FDN-SCOPE-001 admits the Organization-owned OrganizationUnitScopeService.requireCompanyUnit(long organizationUnitId) contract to Identity application only. It returns normally for a persisted unit whose type code is exactly COMPANY and throws the same IllegalArgumentException for missing, invalid or non-company IDs. No JPA entities are exchanged, no HTTP exposure; the invoking use case must independently authorize the caller before using this internal check. Identity's AuthorizationScopeService validates the boundary with that contract. Full protected grant operations and resource-ownership evaluation remain deferred.

IDN-01 admits OrganizationUnitScopeService.requireEligibleCompanyUnit(long organizationUnitId, LocalDate effectiveDate) for the trusted Identity initialization transaction only. Organization locks/reads its own unit and checks exact COMPANY type, active type, ACTIVE status and half-open date validity; no entity crosses the module boundary. Historically the non-HTTP deployment operator command was the trust boundary, not an authenticated User; IDN-01-HTTP supersedes that entry point. It fails closed for missing or ineligible units and never provisions Organization data. Identity owns the atomic initialization transaction and the narrowly approved disabled SERVICE attribution exception. No normal grant operation may use this exception.

IDN-01-HTTP admits the Organization-owned OrganizationSetupService.isFresh() and createFirstCompany(code, nameAr, nameFr, nameEn, date) only to the installation orchestration transaction. The latter creates the first root COMPANY with existing type/status models and returns its scalar ID, no foreign entity/repository exposure. IdentitySetupService checks deployment installation authority before protected lookups, requires fresh roots of both owners, calls the Organization contract and then the internal IdentityBootstrapService in one transaction; the existing locked eligibility check and 17-permission initial company grant remain. No other Organization mutation, platform-wide grant, login token, schema change or general catalog administration is admitted. The setup secret is deployment configuration, not a persisted user credential; the operator reference is trusted installation attribution, not authenticated human proof. The setup entry is HTTP only and the previous command is deleted.

IDN-02 admits Identity-owned SessionAuthenticationService.resolve(long userId, long sessionId, Instant now) to platform.security after cryptographic verification. It returns an immutable CurrentIdentity (own user ID, username, session ID) only for a live session of an active eligible LOCAL account, otherwise empty; database failure denies access. No JPA entity, repository, credential or grant is exchanged. The contract is a per-request authentication check, not effective permission or company/resource authorization. Platform security owns signing, verification, technical throttling and request enforcement; Identity owns the login transaction and security evidence. No other module or endpoint gains authority through this contract.

IDN-03 admits Organization-owned OrganizationUnitScopeService.isEligibleCompanyUnit(long organizationUnitId, LocalDate effectiveDate) to Identity's direct company read authorization only. It must join the existing authorization transaction, returns boolean for exact COMPANY classification, active type, ACTIVE status and half-open effective dates; no entity crosses the boundary. Identity calls it only after finding an applicable exact permission (or at least one effective permission for the caller's own entitlement view). No company existence disclosure, resource coverage claim or bootstrap mutation. EffectiveAuthorizationService.requireCompanyPermission(CurrentIdentity principal, long companyId, String requiredPermission) is the internal Identity read gate: the trusted principal must match the authenticated context and a live session, and the caller selects a fixed company-level permission. It denies or fails closed; it is not a public authorization oracle or a grant-management contract. IdentityCatalogService keeps the gate and read in one transaction. No additional owner consumer admitted for engineering resources or writes.

IDN-05 admits Organization-owned OrganizationUnitScopeService.lockEligibleCompanyForIdentityWrite(long organizationUnitId, LocalDate effectiveDate) to the already-authorized Identity account administration write transaction. It holds the authoritative company/type/status lock through commit and returns a boolean, not an Organization entity. Identity must resolve exact direct GLOBAL permission first and re-evaluate temporal authority after target lock acquisition. Identity owns each User's single immutable accountable company (scalar owningOrganizationUnitId), separate from multi-company operational grants. Its bounded user.read and user.create/activate/suspend/reactivate/disable workflows are company-owned; the reserved bootstrap attribution account is not administrable via HTTP. Company-local grants in other companies confer no authority over this account unless the selector equals its owning company. UserLifecycleEvent records the account transition, actor, target, reason, time, correlation and ownership in the same transaction; general Audit remains owner of cross-cutting audit and exports. Credential initialization/reset, grant administration, owner transfer and organizational employee linking are not admitted here.

IDN-06 extends Identity-owned UserAdministrationService with company-owned credential initialization and reset. It reuses IDN-05 locked authority, target owner and live actor/session checks, exact credential.initialize/credential.reset permissions and platform's existing IdentityPasswordEncoder. LocalCredential owns supported hash recognition and named replacement; Identity serializes password replacement and all-session revocation under the target User lock and appends UserLifecycleEvent with unchanged account status. No cross-module JPA models, new tables, credential read surface, self-service recovery, forced change, owner transfer or secret delivery.

IDN-07 extends Identity-owned UserAdministrationService with account-wide administrative live-session revocation for an owned account. The existing login-session.revoke capability is a company-scoped write, not a session discovery/read permission. It uses IDN-05 locked authority and User -> LoginSession serialization, and records SESSIONS_REVOKED in UserLifecycleEvent. No cross-module contract or schema changes; no secret, count, session listing or individual session selection. Subsequent eligible login remains possible.

IDN-08 extends Identity's company-scoped direct role grant workflow with bounded GLOBAL grant consultation, finite same-role delegation and exact selected grant revocation. UserRoleGrant owns half-open interval coverage and overlap logic; actor and recipient User locks serialize assignment/revocation with existing authorization. Administrative roles may be delegated only to accounts owned by the selected company; foreign recipients are restricted to explicitly classified catalog-read roles. Bootstrap-issued grant is protected, no self-mutation, no cascading revoke or cross-company account lifecycle change. Existing grant actor/time evidence is preserved without new schema. Role/permission definitions and resource/group scope changes remain separate.

A real contract is admitted per task with exact owner, consumer, inputs, result, authorization, scope and failure behavior. Never expose an unrestricted generic entity API. Owner module remains authoritative and validates mutations.

## 5. Source basis and intentional adaptations

Reference source: HidraAPI commit 007d2d246b244deb4afe9258ab66d19dc7ff2d6c, [domain ownership](https://github.com/CHOUABBIA-AMINE/HidraAPI/blob/007d2d246b244deb4afe9258ab66d19dc7ff2d6c/doc/domain/DOMAIN_OWNERSHIP.md), [bounded contexts](https://github.com/CHOUABBIA-AMINE/HidraAPI/blob/007d2d246b244deb4afe9258ab66d19dc7ff2d6c/doc/architecture/BOUNDED_CONTEXT_MAP.md), and per-module responsibility sections:
- [identity](https://github.com/CHOUABBIA-AMINE/HidraAPI/blob/007d2d246b244deb4afe9258ab66d19dc7ff2d6c/doc/modules/identity.md)
- [organization](https://github.com/CHOUABBIA-AMINE/HidraAPI/blob/007d2d246b244deb4afe9258ab66d19dc7ff2d6c/doc/modules/organization.md)
- [configuration](https://github.com/CHOUABBIA-AMINE/HidraAPI/blob/007d2d246b244deb4afe9258ab66d19dc7ff2d6c/doc/modules/configuration.md)
- [audit](https://github.com/CHOUABBIA-AMINE/HidraAPI/blob/007d2d246b244deb4afe9258ab66d19dc7ff2d6c/doc/modules/audit.md)
- [workflow](https://github.com/CHOUABBIA-AMINE/HidraAPI/blob/007d2d246b244deb4afe9258ab66d19dc7ff2d6c/doc/modules/workflow.md)
- [notification](https://github.com/CHOUABBIA-AMINE/HidraAPI/blob/007d2d246b244deb4afe9258ab66d19dc7ff2d6c/doc/modules/notification.md)
- [integration](https://github.com/CHOUABBIA-AMINE/HidraAPI/blob/007d2d246b244deb4afe9258ab66d19dc7ff2d6c/doc/modules/integration.md)
- [topology](https://github.com/CHOUABBIA-AMINE/HidraAPI/blob/007d2d246b244deb4afe9258ab66d19dc7ff2d6c/doc/modules/topology.md)
- [assets](https://github.com/CHOUABBIA-AMINE/HidraAPI/blob/007d2d246b244deb4afe9258ab66d19dc7ff2d6c/doc/modules/assets.md)
- [party](https://github.com/CHOUABBIA-AMINE/HidraAPI/blob/007d2d246b244deb4afe9258ab66d19dc7ff2d6c/doc/modules/party.md)
- [telemetry](https://github.com/CHOUABBIA-AMINE/HidraAPI/blob/007d2d246b244deb4afe9258ab66d19dc7ff2d6c/doc/modules/telemetry.md)
- [monitoring](https://github.com/CHOUABBIA-AMINE/HidraAPI/blob/007d2d246b244deb4afe9258ab66d19dc7ff2d6c/doc/modules/monitoring.md)
- [planning](https://github.com/CHOUABBIA-AMINE/HidraAPI/blob/007d2d246b244deb4afe9258ab66d19dc7ff2d6c/doc/modules/planning.md)
- [custody](https://github.com/CHOUABBIA-AMINE/HidraAPI/blob/007d2d246b244deb4afe9258ab66d19dc7ff2d6c/doc/modules/custody.md)
- [documents](https://github.com/CHOUABBIA-AMINE/HidraAPI/blob/007d2d246b244deb4afe9258ab66d19dc7ff2d6c/doc/modules/documents.md)
- [reporting](https://github.com/CHOUABBIA-AMINE/HidraAPI/blob/007d2d246b244deb4afe9258ab66d19dc7ff2d6c/doc/modules/reporting.md)
- [alarm](https://github.com/CHOUABBIA-AMINE/HidraAPI/blob/007d2d246b244deb4afe9258ab66d19dc7ff2d6c/doc/modules/alarm.md)
- [incident](https://github.com/CHOUABBIA-AMINE/HidraAPI/blob/007d2d246b244deb4afe9258ab66d19dc7ff2d6c/doc/modules/incident.md)
- [integrity](https://github.com/CHOUABBIA-AMINE/HidraAPI/blob/007d2d246b244deb4afe9258ab66d19dc7ff2d6c/doc/modules/integrity.md)
- [leakdetection](https://github.com/CHOUABBIA-AMINE/HidraAPI/blob/007d2d246b244deb4afe9258ab66d19dc7ff2d6c/doc/modules/leakdetection.md)
- [hse](https://github.com/CHOUABBIA-AMINE/HidraAPI/blob/007d2d246b244deb4afe9258ab66d19dc7ff2d6c/doc/modules/hse.md)
- [analytics](https://github.com/CHOUABBIA-AMINE/HidraAPI/blob/007d2d246b244deb4afe9258ab66d19dc7ff2d6c/doc/modules/analytics.md)
- [risk](https://github.com/CHOUABBIA-AMINE/HidraAPI/blob/007d2d246b244deb4afe9258ab66d19dc7ff2d6c/doc/modules/risk.md)
- [simulation](https://github.com/CHOUABBIA-AMINE/HidraAPI/blob/007d2d246b244deb4afe9258ab66d19dc7ff2d6c/doc/modules/simulation.md)

HyFlo-specific decisions: new Reference module for shared server-localized catalogs (Hidra places administrative geography in Organization); Topology/Assets boundary assigns physical station/equipment records to Assets rather than copying Hidra's Topology physical identity ownership; Custody is in Operation; local-only Identity; physical set nesting and simplified layered internals. Source-derived ownership anchors are not automatic class/table/endpoint prescriptions. Historical HyFlo data model reuse, units, nullability, constraints and exact field ownership must be reviewed before selected implementation. No unsupported operational values are invented.

IDN-04 extends the Identity-owned AuthenticationService with refresh rotation and own-session logout using the same persisted LoginSession and RefreshToken models and existing platform token signing and live bearer verification. Refresh is a credential exchange, not a company permission check; logout derives the target exclusively from CurrentIdentity and revalidates under lock. No new cross-module contracts or foreign entities. Technical REFRESH_SUCCEEDED, REFRESH_REPLAY and LOGOUT events retain user/provider/correlation/time without token secrets. Strict replay revocation, original session expiry, transaction rollback and concurrency acceptance follow ROADMAP.md.


IDN-09 extends Identity-owned IdentityCatalogService and AuthorizationController with protected shared role, permission and role-bundle definition reads. Reuses the existing EffectiveAuthorizationService company gate before any definition query; bundle consultation requires both exact role.read and permission.read. No cross-module ownership changes, repository exposure, grant/member/actor projection, new permission, or mutation contract. Structural permission validity is not proof of route availability or effective access.


IDN-10 extends Identity-owned AuthenticationService and AuthenticationController with self-service local password change (original W18). The live CurrentIdentity is the exclusive subject; no selected company or administrative grant confers access to another credential. LocalCredential's existing named replacement and LoginSession revocation operations retain ownership and temporal invariants under the User serialization lock. Existing AuthenticationEvent stores attributable password-change success/failure evidence. No cross-module contract, role/grant mutation, new catalog or secret exposure.


IDN-11 extends Identity-owned AuthenticationService, AuthenticationController and LoginSessionRepository for own-session consultation and selective revocation (W16/W17). CurrentIdentity remains the exclusive subject; an administrative grant never authorizes selecting a foreign account's session here. AuthenticationEvent links selective revocation to the exact owned target LoginSession with the same revocation timestamp. No new cross-module contract, permission, account or grant mutation. Existing administrative all-session revocation and current-session logout are unchanged.


IDN-12 extends the existing Identity-owned UserAdministrationService, UserAdministrationController and UserRepository account list for W06. Optional literal username prefix, email equality, status and type filters intersect within the selected immutable owning company; existing direct GLOBAL user.read and eligible company contract are unchanged. No additional Organization contract, write operation, grant or employee discovery.


IDN-13 admits the Organization-owned boolean EmployeeAssignmentService.lockEligibleEmployeeForIdentity(employeeId, companyId, date) to an already-authorized Identity write transaction. Organization owns and locks employment/assignment/hierarchy eligibility; no private model or repository is exposed across modules. Identity owns optional HUMAN account association and immutable UserEmployeeAssociationEvent (actor, target, company, before/after employee IDs, reason, correlation, time). Separate read/associate permissions, current-placement eligibility at link time, explicit unlink even after transfer, no implicit privilege or account ownership changes. The existing scalar User.employeeId retains its module boundary and receives a named database unique constraint and physical FK to Organization Employee; the dedicated schema integrity component is limited to disposable development initialization and verification. No Organization REST or general audit history.


IDN-14 extends IdentityCatalogService for protected action/resource-type definition consultation. Identity owns the shared definitions; permission.read authorizes their consultation in the selected company, not platform-wide mutation. No grant, account, permission definition or resource-owner changes. W20/W21 controlled registration remains open.


IDN-PLATFORM-01: Identity owns persisted direct PlatformRoleGrant, Role.platformRole, reserved platform permission namespace and RoleDefinitionEvent. PlatformAuthorizationService requires the exact implemented permission and current eligible LOCAL HUMAN principal; write callers hold READ_COMMITTED transaction and actor/session/provider/grant/role/link locks through mutation and evidence. PlatformRoleAdministrationService coordinates the two runtime role definition operations; its roles have caller-selected codes and labels and no implicit permission/grant. The company authority gate does not recognize platform roles or platform permissions. Company administrative writes reject platform-managed targets (any platform grant history) after locking the target account, including after revocation. The setup installation path initializes one HUMAN with separate company and platform grants, only two extra implemented platform capabilities, user-selected platform role name/code and disabled SERVICE attribution. No Organization owner changes or new cross-module private entity dependency. No standing setup credential for platform administration; no role association or grant management endpoint in this slice. Further runtime configuration, last-admin continuity and recovery require separately admitted workflows.


IDN-15: Identity owns CapabilityManifest, CapabilityReconciliationService and CapabilityReconciliationEvent. The authorized HTTP caller supplies only a reason; the application manifest supplies reviewed executable definitions. Reuse Action, ResourceType and Permission, existing unique code/pair constraints and platform authorization, with an exclusive LOCAL provider lock for this operation. Exact definitions are reused, missing definitions inserted, and drift rejects the transaction. Persist one attributed event per success including no-op. No implicit role links or grants, no unrelated module dependency, no arbitrary capability handlers or startup seeding. Fresh setup explicitly includes platform-capability.reconcile; initialized accounts receive no automatic new authority. Business role assignments remain runtime configuration in later admitted workflows.


IDN-16: Identity owns role composition through existing PlatformRoleAdministrationService, RolePermission and RoleDefinitionEvent. Catalog reads require exact platform read permissions; association/removal use exact separate platform write permissions and exclusive LOCAL provider serialization. Runtime administrators choose supported role/permission IDs; role name is not a gate. Company bundle additions protect against own-grant escalation, non-ended group grants and foreign-recipient noncatalog authority. Existing company grant checks are preserved. Assigned platform roles are temporarily protected until platform grant administration/continuity is delivered; unassigned or ended-only roles are editable. Same-transaction role event references the persistent Permission. No new table, module dependency, automatic grant, arbitrary handler or production provisioning.


IDN-17: Identity owns role rename and retirement through the existing platform role service, Role domain operations and immutable RoleDefinitionEvent. Business labels remain runtime-configurable; identity code/scope and grant history are preserved. Exact live independent permissions, shared/exclusive provider serialization, target role locking and interim non-ended initial-grant protection apply. Rename preserves two correlated snapshots and retirement records one; all evidence commits with the mutation. No new entity, cross-module dependency, automatic grant or production provisioning.

### IDN-18 — Platform role assignment in User Management

Existing user management adds bearer-only GET/POST `/v1/identity/users/{userId}/platform-role-grants` and POST `/v1/identity/users/{userId}/platform-role-grants/{grantId}/revoke`. Exact permissions: `platform-user-role-grant.read`, `platform-user-role-grant.assign`, `platform-user-role-grant.revoke`. Existing company role grants are unchanged. New direct platform grants are immediate and nonexpiring for eligible active LOCAL HUMAN users with supported credentials. Assignment denies self, duplicate non-ended grants, unsupported/empty role bundles and delegation beyond the actor's durable authority. History is cursor-paged; revocation retains actor, reason, time and correlation. Exclusive LOCAL provider serialization and target locks protect against concurrent privilege changes. A grant mutation requires at least one durable eligible administrator holding all implemented platform capabilities through effective grants; finite/future grants and over-cap histories do not count. Fresh HTTP setup admits manifest v4 (17 company, 11 platform); no automatic upgrade of an initialized schema. Existing platform-managed account protections and assigned-role composition/retirement restrictions remain. No new entity/table, workflow engine, production migration or recovery workflow. Exact-SHA CI acceptance pending.

### IDN-19 — Group management and membership

Group Management uses existing Group and GroupMembership models and services, plus GroupDefinitionEvent for immutable definition lifecycle evidence. Bearer-only /v1/platform/groups and /{groupId} reads; POST create, /{groupId}/rename, /{groupId}/retire; GET/POST /{groupId}/memberships and POST /{groupId}/memberships/{membershipId}/revoke. Manifest v5 admits seven exact platform group/membership capabilities (17 company, 18 platform), with fresh explicit HTTP setup only. Groups have configurable stable codes and names, no company owner or inherent authority. Only eligible active LOCAL HUMAN users without platform grant history can be added, no self assignment, overlapping non-ended membership or addition to retired groups or groups with non-ended role grants. Retire preserves history, revocation remains possible, all changes use existing exclusive provider and target locks. No inheritance, group role administration, new workflow framework, production migration or automatic initialized-schema upgrade. Membership actor/time evidence is already persisted; no duplicate membership audit records. Development CI pending.

### IDN-20 — Group role assignment and inherited company authorization

Identity reuses GroupRoleGrant and the existing group administration controller to assign, list and revoke finite company GLOBAL group grants. Manifest v6 (17 company/21 platform) adds platform-group-role-grant.read/assign/revoke to fresh explicit setup only. Assignments require independent platform authority and a covering direct same-company role grant; group membership must respect the selected company and cannot amplify delegated authority. Existing GroupMembershipService admits additions to valid already-granted groups only under the same covering direct role checks. EffectiveAuthorizationService combines direct and eligible inherited company role permissions in both protected reads and company mutation decisions, retaining direct-source delegation rules. Active membership, finite effective grant, enabled group and company role, same owner, eligible LOCAL HUMAN and absence of platform grant history are required for inheritance. Exact scope and supported inherited permission checks; no JWT cache, platform inheritance, nested groups, resource authorization, new table or workflow. Exclusive provider serialization protects group changes against shared provider company writes; history and existing role composition guards retained. No automatic upgrade of initialized schemas. Exact-SHA development acceptance pending.

IDN-21 extends Identity's AuthenticationService and AuthenticationController with a live-session own-profile projection and password-confirmed HUMAN contact email change. The User lock, current session and shared LOCAL provider gate protect the transaction; existing AuthenticationEvent records success/failure without old/new email or password. No company grant is required for own access, no new permission or schema, and SERVICE accounts are read-only. W07 profile picture association remains gated on the Infra File owner contract. Exact-SHA development acceptance pending.


### IDN-22 — Authorized Identity security history consultation

Seven bounded GET collections reuse the six existing immutable Identity event models: /v1/identity/security-history/{authentication,account-lifecycle,employee-associations} requires security-history.read and explicit companyId; /v1/platform/security-history/{role-definitions,group-definitions,capability-reconciliations,unattributed-authentication} requires platform-security-history.read and no company selector. Optional afterId, fixed 100 rows ordered by ID, no counts or exports. Live authorization precedes owner-filtered database reads within read-only REPEATABLE_READ; safe explicit projections omit reason, secrets and private account/employee details, preserve stored event attribution, time, correlation and snapshots. Unattributed failed logins are isolated from company-owned records. Manifest v7 defines 18 company and 22 platform capabilities for fresh explicit setup; no automatic grants to existing initialized schemas. Grant/membership history remains on existing owner routes. No schema or event-write changes; 43 mappings preserved. Runtime acceptance pending exact-SHA CI.


### IDN-23 — Safe assigned-platform role composition and retirement

Existing platform role association, removal and retirement routes now allow changes to assigned roles only under the existing exclusive LOCAL provider gate, independent live operation permission, durable credential-qualified actor authority and prospective continuity. Addition requires pre-existing durable authority for the added supported platform capability and rejects non-ended temporal grant fixtures or unsupported bundles; removal excludes only the exact role/permission link, retirement excludes the entire role. At least one eligible direct nonexpiring HUMAN administrator retains all 22 platform capabilities; actor must retain the authorizing operation after destructive changes. Existing company role guards and grant assignment/revocation semantics remain. Links/grant history and atomic RoleDefinitionEvent evidence retained on retirement. No new routes, permissions, mappings or initialized-schema upgrade/recovery. Manifest v7 remains 40 capabilities. Runtime acceptance pending exact-SHA CI.


### IDN-25 — Protected platform-account lifecycle

Existing User Management now admits five independent bearer-only POST operations under `/v1/identity/users/{userId}/platform-account`: `/suspend`, `/reactivate`, `/disable`, `/credential/reset` and `/sessions/revoke`, gated respectively by platform-user.suspend, platform-user.reactivate, platform-user.disable, platform-credential.reset and platform-login-session.revoke. Manifest v8 defines 45 capabilities (18 company, 27 platform); only fresh explicit setup supplies the expanded initial role, with initialized-schema upgrade deferred by IDN-24. Protected targets are distinct LOCAL HUMAN accounts with any platform grant history, including ended/revoked history. Existing company mutation exclusions remain. Reuse existing User lifecycle transitions, supported LocalCredential hashes, LoginSession and immutable UserLifecycleEvent. Under existing exclusive LOCAL provider/actor/target locks require live exact durable operation authority, a complete credential-qualified administrator (exclude target for suspend/disable/reset), and for credential reset exact durable shared-role coverage of enabled non-ended platform grants and all non-ended same-company GLOBAL direct company grants, including future grants; reject unproved, unsupported, foreign/resource-scoped and over-cap target authority. Suspend/disable/reset revoke target sessions, standalone revocation affects live sessions; reactivation requires supported credential and does not revive old sessions. No new entity/DTO/table, global account discovery, privilege expansion, role/grant mutation or automatic upgrade. Existing actor/target/owner/previous/result status/reason/correlation/time evidence persists atomically. Trusted administrator-supplied password handover remains a bounded development mechanism, not independent target-controlled recovery. Exact-SHA runtime acceptance pending.


### DM-REV-02 — Shared catalog and pure contract ownership

Reference owns MeasurementDomain, MeasurementUnit, MeasurementMetric and OperationType. Telemetry and Planning refer to Reference operation type by ID; Telemetry, Monitoring, Planning, Custody, Integrity, Analytics and Simulation use Reference measurement semantics. Reference's public immutable `foundation.reference.contract.MeasurementReference` and owner service `foundation.reference.application.service.MeasurementReferenceService` expose scalar identities, domains, compatible units and basis validation; no JPA model crosses the boundary. Numeric admission must resolve through the owner in its applicable transaction. Legacy unqualified metric codes are preserved without silently mapping them; canonical IDs and legacy codes are mutually exclusive. Owner catalog retirement preserves historical lookups; no seeds, secured catalog CRUD or source authorization is introduced by the horizontal model correction.

Topology publishes the pure `engineering.topology.contract.EngineeringTargetKind` vocabulary for existing Safety and Intelligence domain checks; this is a specifically admitted framework-independent contract, not a cross-module private model or application implementation import. It preserves the six existing kinds and consumer-specific revision constraints. Target/revision resolution remains a later gate. Telemetry's two formerly local FK relationships remain named restrictive cross-owner database constraints with scalar JPA IDs; other cross-owner FK decisions remain DM-REV-03.


### P1-04D map configuration and geographic publication contracts

Assets owns FacilityCategory and atomic assignments on FacilityType. Topology calls FacilityNetworkReadService.recordedClassifications with a bounded set of type codes from the already eligible facility page and a validated language. The service returns typed classification labels and presentation hints without traversing another owner's entities or exposing the catalog. Existing connected-record publication and workspace detail authority continue independently.

Reference owns GeographicMapPoint and its dedicated Location. Topology calls GeographicMapPointService.published only inside the shared map's authorized read transaction. Reference returns the bounded public projection and evaluates recorded active Algerian locality context. Withdrawn points stay in the configuration register. No generic Location lookup or facility association is exposed.

The two configuration owners call Identity's MapConfigurationAuthorizationService for operation-specific live platform access. The locked write guard returns scalar actor attribution. Each owner writes field evidence through Coordination Audit’s MapConfigurationAuditService in the same transaction. Audit owns its repositories, field deltas, timestamp and correlation. Network grants and shared map visibility convey no configuration permission.

Identity owns the one-time first curator appointment under its locked platform grant service. It requires an existing platform role containing exactly the four curator capabilities. Coordination Audit records and checks the global appointment marker and attributed grant evidence within the same transaction. Setup and ordinary role delegation retain their existing authority.

### P1-05 workspace asset reads

- Topology admits exact pipeline and facility IDs against the caller's current authorized workspace systems. Its scalar admission contract gives Safety only the admitted asset ID, company ID, eligible owner IDs, admitted systems and read date/time. Topology also classifies recorded revision metadata against this admission.
- Assets supplies owner-scoped facility information, direct child facilities and current direct equipment installations. Foundation Reference resolves recorded active product codes.
- Safety reads only recorded alarms for the admitted subject and independently requires `alarm.read` in its company. The revision check qualifies recorded metadata against currently admitted systems. Historical subject membership remains unqualified.
- Identity performs the audited first company alarm-reader appointment through the existing grant model. Audit owns its permanent company marker and field changes in the same transaction.

### Organization management

Organization owns the company unit and employee workflows and the shared position catalog. Company employee ownership derives from all recorded assignments. Assignment creation and transfer lock the target position before writing, and position deactivation checks open and future assignments under the same row lock.

Identity's Organization management authorization service uses current company and platform permissions and returns only scalar actor evidence. It checks account links for Organization under the employee lock. Audit records Organization changes and first-manager markers in the writer's transaction, with masked evidence for personal details.

### P1-06.06 facility management dependencies

Assets owns Facility, physical containment and current FacilityProduct and FacilityParty links. FacilityManagementService may use the following owner contracts after company authorization.

| Owner | Admitted use by Assets |
|---|---|
| Identity | FacilityManagementAuthorizationService checks independent company read and manage permissions. Identity alone provisions the first manager. |
| Organization | OrganizationUnitScopeService supplies eligible unit pages and locks owner and manager paths to the selected company. |
| Reference | ProductService provides product selections and active checks. LocationService projects admitted points, checks sharing and creates replacement points. PartyGeographyService supplies eligible countries and localities. |
| Party | PartyFacilityReferenceService supplies minimal party and role projections and validates selected keys. A supplier reference is independent of role links. |
| Audit | FacilityManagementAuditService records transactional changes and the Identity appointment marker. |

These contracts grant no general access to another module's repositories. Physical parentage does not imply hydraulic connectivity. Network and workspace read admission stays with its existing owners.

### P1-06.07 network management

Topology owns system, pipeline, segment, coordinate, node, connection, supplier and system–facility changes. Identity checks independent company GLOBAL topology.read and topology.manage through TopologyManagementAuthorizationService. Manifest v18 supports 65 definitions with unchanged defaults. The first network manager receives two exact roles in one audited appointment.

After authorization, Topology consumes OrganizationUnitScopeService for owner and manager paths, FacilityTopologyReferenceService for scoped facility labels and current eligibility, ProductService for system products and PartyFacilityReferenceService for supplier identity. These scalar contracts grant no access to private profiles or other modules' repositories. TopologyManagementAuditService records changes and Identity appointment evidence in the caller transaction. Network consultation, publication and equipment remain separate.

### P1-06.08 equipment management

Manifest v19 provides 67 capabilities. Identity keeps equipment.read and equipment.manage independent, GLOBAL and initially unassigned. EquipmentManagementAuthorizationService verifies same-company HUMAN access. An authorized appointer can initialize one named LOCAL equipment manager with two exact roles in a single transaction. EquipmentManagementAuditService owns the permanent marker and records changes for Assets in the caller transaction.

EquipmentManagementService calls OrganizationUnitScopeService, PartyFacilityReferenceService, MeasurementReferenceService and the Topology-owned EquipmentPlacementReferenceService. The latter uses only Organization scope and its own system, pipeline, segment and revision repositories. It returns scalar placement ancestry and locks the selected system without advancing its version.

FacilityManagementService and TopologyManagementService call the Assets-owned EquipmentPlacementDependencyService before relevant host changes. That service depends only on EquipmentInstallationRepository. Neither narrow service calls back into a management service. All three writer families use the existing exclusive LOCAL provider gate before aggregate selection. This preserves ordering across owners without adding a lock table or introducing a constructor cycle.

### W6D Organization field contracts

Organization accepts optional typeId and statusId on UnitAmend. Unspecified values stay unchanged. COMPANY roots retain their type and status. An active non-root unit can become INACTIVE only when it has no children, unended placements or protected operating references. Position creation defaults to ACTIVE and also accepts explicit INACTIVE. Position amendment and separate deactivation share the locked vacancy check. Unit and position reads include statusId and statusCode.

OrganizationUnitScopeService declares three mandatory scalar contracts. EquipmentManagementService implements AssetDependencies for facility owners and managers and equipment owners. TopologyManagementService implements TopologyDependencies for system and pipeline owners and segment managers. AlarmReadService implements AlarmDependencies for alarm owners regardless of subject ownership. Each referencesUnit method checks retained records in its own module within the caller's transaction. Organization takes the exclusive unit lock before checking dependencies and returns a generic conflict. Operating admissions lock the unit and check current scalar eligibility after any earlier hierarchy traversal. Any future alarm writer must serialize admission against this lock.

OrganizationManagementAuthorizationService.readPersonalDetails requires a live HUMAN with organization.manage for the requested company. GET /v1/organization/employees/{employeeId}/personal-details also checks employee ownership. Directory reads remain separate. GET /v1/organization/lookups/{catalog} admits countries and localities under the same management permission. PartyGeographyService.eligibleCountries, eligibleLocalities and validateIndependentSelections supply international scalar choices and locked validation of changed references. Nationality, birth and residence are independent. Localized choices use the existing afterId cursor. Preserve an unavailable historical ID and show its label as unavailable when it cannot be resolved.

EmployeeCreate and EmployeeAmend accept an optional personalDetails object. On amendment omit it or send null to preserve the record. A supplied object replaces all eight fields, clearing omitted or null values. WEB must first load authorized detail and preserve unchanged values. Never infer a clear from an unavailable response. Keep private data out of reasons. Audit fields are masked. Stored picture references remain untouched and private. Photo access requires a separate owner contract.


### W6F Organization dependent geography lookup contract

The existing manager-scoped GET /v1/organization/lookups/{catalog} admits countries, states, districts and localities after OrganizationManagementAuthorizationService.readPersonalDetails. Optional search is a trimmed, case-insensitive literal prefix over code or localized names (120 characters maximum, escaped LIKE); districts require stateId for collection; localities accept districtId and optional matching stateId. The legacy unfiltered locality collection remains supported. selectedId resolves at most one eligible choice and cannot be combined with cursor, search or parent filters. Fixed 100-row ascending-ID pages retain nextAfterId from the 101-row probe. Country/state/district ancestry IDs and localized labels are additive optional LookupEntry fields; unrelated catalog fields are unchanged. Ineligible/missing historical references yield an empty exact-ID page; no replacement is inferred.

Reference-owned PartyGeographyService.geography returns only scalar GeographyEntry and GeographyName records, with active ancestor admission and parent consistency; it uses the existing four Reference repositories. No Organization access to Reference JPA entities, new tables, permission, write contract or schema change. Existing Party/Facility methods and locked independent nationality/birth/residence validation remain unchanged. Nationality does not constrain locality. WEB must use parent-filtered choices and exact-ID hydration, preserve unavailable saved IDs and suppress manual geographic pagination controls after W6G. No photo contract or operational acceptance.


### P1-01.01 company-wide facility publication

Supersedes only the P1-01/P1-04D shared Company Map connected-record admission rule. Topology resolves the live authenticated HUMAN company and eligible operating owner IDs at the existing UTC date within its read-only repeatable-read transaction, then calls Assets' `FacilityNetworkReadService.currentCompanyMapFacilities`. Assets owns the direct Facility owner/lifecycle query and scalar `FacilityPage` contract; fetch 51 ordered persistent IDs, return at most 50 and use the last returned ID as continuation only when another eligible row exists. Standalone, system-only and connected records qualify equally, including companies without pipelines. Keep existing nullable location and classification/product enrichment, no-store and independent authorization for scoped details and composition. No schema, wire DTO, pipeline, geometry, protected workspace or R05.01 inventory changes. The API has no 1,000-row traversal ceiling; P1-07 must verify the existing WEB loader limit separately.


### R05.01 configuration-based Overview facility inventory

Assets owns FacilityType's independent terminal flag and the existing protected catalog command. Omitted/null terminal preserves the locked value for a classified type; explicit false removes it; valid unclassification clears category, station, terminal and marker. The generic Audit delta includes terminal. Effective station requires active type, active TRANSPORT category and station flag; effective terminal requires active type, any active assigned category and terminal flag. No literal facility-type codes or marker styles determine counts.

Assets' FacilityInventoryService.currentClassifications resolves all referenced IDs in bounded batches before applying owner and UTC lifecycle eligibility; missing references fail closed. Its countCurrentCompanyStations reads the distinct eligible company Facilities directly with no topology/location prerequisite. Topology's OverviewInventoryService calls both in its existing authorized repeatable-read inventory transaction: company stations include standalone records, system stations use the explicit system-facility/eligible pipeline endpoint union, and distinct inlets/outlets use recorded eligible departures/arrivals with the terminal flag in both contexts. A system-only terminal contributes neither role. Company counts cannot mask dangling references. The existing Overview and Company Map wire shapes and independent permissions remain unchanged.


## R08 — Manual Telemetry owner contracts

Telemetry owns runtime source/point configuration, raw observation capture, terminal quality assessment and immutable qualified snapshot. Identity's TelemetryAuthorizationService supplies current same-company human authorization, exact capability and operating-system admission; its write contract retains current session/provider/grant/company locks. The four company permissions telemetry.read, telemetry.configure, telemetry.capture and telemetry.qualify are independent. A bounded audited first appointment per company/capability creates an ordinary revocable grant only for a named eligible human and a sole-permission role; existing setup and ordinary delegation remain unchanged. Audit owns TelemetryAppointmentAuditService and TelemetryOperationAuditService, which participate in the caller's transaction and record scoped actor, target and decision lineage without duplicating measurement values. TopologyOperatingScopeService.lockTelemetrySystem supplies current owner/lifecycle lock after admission, without engineering mutation. Reference's MeasurementReferenceService supplies exact locked metric/unit and bounded scalar catalog projections; no cross-owner entity or repository is exposed. ManualTelemetryService owns the business transaction and its own repositories; explicit DTO mapping stays at the HTTP boundary. This contract admits only company-owned MANUAL numeric instantaneous measurements bound to a currently admitted PIPELINE_SYSTEM with no inferred topology revision. Capture replay returns the original entry projection (PENDING at capture), not a later independent assessor's decision; use authorized observation consultation for current qualification. The point lock and exact binding/submission replay query serialize admitted R08 writers; no global uniqueness constraint, direct-SQL or future-ingestion concurrency claim. TelemetryQualificationService's existing purpose-specific admission contract and immutable raw/snapshot retention remain unchanged. Automated SCADA acquisition, independent machine identity, overlapping multi-source binding arbitration, correction/requalification, global catalog management and telemetry asset-tab activation remain separate scopes. Runtime acceptance is pending exact-SHA CI.


### R10 — Scoped threshold monitoring and alarm admission

Monitoring owns configurable pressure rules, immutable finite threshold revisions, exact-unit/basis evaluation and alert candidates. R10 rules explicitly pin company, system, point and binding; unpinned historical rules remain outside the R10 workflow. Identity owns independent `monitoring.configure` and `monitoring.evaluate` capabilities, first-holder appointments and current human/company/system admission; evaluation additionally requires independently locked `telemetry.read`. TelemetryQualificationService supplies scoped R10 pressure-point and purpose-qualified reading projections only; it retains its prior purpose-based admission surface, validates exact R08 raw/assessment/trusted lineage, MANUAL numeric observations and ACCEPTED/GOOD, and uses Reference's locked canonical metric/unit/basis contract. No Telemetry entity or private repository crosses to Monitoring. Topology's current system/owner lock is reused without engineering mutation. MonitoringAlertCandidate is persisted only for BELOW_LIMIT/ABOVE_LIMIT and passes internal scalar breach evidence to Safety's MonitoringAlarmAdmissionService in the same transaction. Safety owns Alarm, exact active classification mapping, unique source-event key and first RAISED lifecycle event. The system link is candidate -> evaluation -> rule, not an invented topology revision or asset subject; existing asset-scoped alarm reads stay unchanged. Audit owns first-appointment and operation evidence, including exact replay verification of the original recorded reason and lineage. Rule lock and existing uniqueness constraints serialize admitted R10 evaluation/replay; current authority rechecked after locks and flush. No cross-owner JPA association or new physical foreign key, scheduler, automatic ingestion, conversion, alarm acknowledgment or production readiness claim. Runtime acceptance pending exact-SHA CI.

## R11 — personal alarms (implementation submission, 2026-12-20)

Safety Alarm owns selected-system My Alarms, active lifecycle interpretation, acknowledgment command and explicit transport projection. Identity owns live named-human responsibility, current company alarm.read + telemetry.read and R03 system admission; independent alarm.acknowledge is manifest v23, unassigned by default, with audited singleton first appointment. Monitoring implements the Safety-owned retained evidence projection through its owner repositories. Telemetry supplies only recorded manual numeric accepted/good raw, assessment and trusted evidence under current scope. Audit owns acknowledgment appointment, transaction evidence and replay verification. No new table or cross-owner JPA relation. RAISED and ACKNOWLEDGED remain active, CLEARED/CLOSED excluded. Count and keyset list share a read-only snapshot and bounded scan (20 batches of 51); insufficient evidence returns generic unavailable, never a partial count. Existing R10 evaluation/raise admission and asset alarm read surfaces remain separate. CI and engineering acceptance pending.


### W15-C/API — Facility Equipment composition (candidate, 2026-12-26)

Assets retains Equipment identity and characteristics in Equipment and placement history in EquipmentInstallation. Facility composition is a direct effective-date projection of installations, not a new association aggregate. GET `/v1/facilities/{facilityId}/equipment` requires companyId and explicit asOfDate, with ascending installation-ID cursor and limit 1–100. Membership is installationDate <= asOfDate and removalDate absent or > asOfDate. Return explicit scalar DTOs with lossless string identifiers, Equipment version and cursor, code, name, localized type and installation dates. Require independent facility.read and equipment.read and current company/owner admission; deny the complete effective-date composition if any member is outside authorized owner scope before returning records or cursor. Preserve existing operational projection contracts.

Identity owns independent `equipment-installation.manage` (owner-approved two-part naming, superseding the earlier proposed `equipment.installation.manage`). Manifest v24 targets 78 capabilities; the new permission is initially unassigned. Equipment creation and profile management retain `equipment.manage`; installation create, commission and remove use EquipmentManagementAuthorizationService.writeInstallation, delegating to UserAdministrationService under the existing mandatory transaction and exclusive LOCAL provider lock. Preserve current HUMAN/company admission, resource checks, version, overlap, lifecycle, authorization rechecks and audit evidence. Existing manager appointment is not expanded. No automatic installation or transfer on Equipment creation; explicit dates and association commands preserve history. Facility-only placement introduces no TopologyX dependency. No new schema, entity or dependency. Parallel/series configuration and Physical Diagram remain W15-D/E. Runtime security, persistence and HTTP/OpenAPI acceptance remain pending exact-SHA CI; this candidate contract is not operational acceptance.


### W15-D/API — Facility physical configuration (candidate, 2026-12-26)

Assets owns EquipmentPort (T_30_02_17), FacilityPhysicalConfiguration (T_30_02_18), FacilityPhysicalConfigurationRevision (T_30_02_19), FacilityConfigurationMember (T_30_02_20), FacilityHydraulicConnection (T_30_02_21) and FacilityMechanicalCoupling (T_30_02_22). EquipmentPortRepository, FacilityPhysicalConfigurationRepository and FacilityPhysicalConfigurationRevisionRepository are owner repositories; members and edges are revision-owned and have no independent repositories. Membership references existing effective EquipmentInstallation records, not implicit placements. Facility hierarchy, FacilityConnection and installation composition remain independent. No TopologyX dependency.

FacilityPhysicalConfigurationService owns current, replace, history and revision use cases, with explicit Scope, Replacement, Graph, Snapshot and Page records. EquipmentManagementService owns equipmentPortPage and portCreate using its existing command/version/audit conventions. FacilityConfigurationDependencyService checks current revision membership through owner repositories before installation removal; it does not depend on EquipmentManagementService. Preserve existing installation authorization, chronology and host constraints. Configuration replacement locks Equipment roots in ascending ID order before Facility, revalidates membership and port catalog under locks, and rejects changed discovery rather than acquiring additional Equipment locks. Historical membership alone does not block removal. A previously scheduled removal can become effective without rewriting the saved graph.

Identity supplies existing Facility and Equipment authorization services: configuration reads require both read permissions; replacement additionally requires Facility write; port reads require Equipment read and provisioning additionally requires Equipment write. Organization supplies existing eligible owner scope and unit locking contracts. Check current company and all referenced resource scopes before disclosure, including historical members and pagination; recheck authority and UTC date under write locks. Audit supplies existing mandatory-transaction FacilityManagementAuditService and EquipmentManagementAuditService; record actor, company, target, reason, correlation and revision transition or port definition atomically. No new capability, grant or cross-owner repository access is introduced by this contract.

| Method | Public REST contract |
|---|---|
| GET | `/v1/facilities/{facilityId}/configuration` |
| PUT | `/v1/facilities/{facilityId}/configuration` |
| GET | `/v1/facilities/{facilityId}/configuration/revisions` |
| GET | `/v1/facilities/{facilityId}/configuration/revisions/{revisionId}` |
| GET | `/v1/equipment/{equipmentId}/ports` |
| POST | `/v1/equipment/{equipmentId}/ports` |

FacilityPhysicalConfigurationController and EquipmentManagementController use explicit request/response records and mappers; no persistence entity is a wire DTO. Require companyId, decimal-string IDs and versions, bounded cursor lists, mandatory reason and expected version for writes. Virtual EMPTY version zero has no persisted revision; first nonempty replacement creates the root and revision, unchanged replacements conflict, and explicit clearance records an empty revision. Port creation is explicit and immutable. Historical graph responses decode the captured complete port catalog, not the current catalog. Directed compatible hydraulic connections allow branching and merging; mechanical couplings are independent. EMPTY means no members, INCOMPLETE means an unconnected required port, and COMPLETE is descriptive only, including nonempty graphs without required ports. No simulation, operational availability or engineering qualification is inferred.

The six tables bring the expected global JPA inventory to 235 under existing HyFlo MySQL schema conventions. No new dependency, migration framework, WEB implementation or production-data operation is introduced. This is the registered candidate source contract; compilation, fresh-schema constraints, HTTP/OpenAPI, scope nondisclosure, atomic audit and concurrency remain pending exact-SHA CI and owner acceptance. W15-D/WEB remains gated by API acceptance.
