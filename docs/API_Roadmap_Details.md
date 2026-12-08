# HyFloAPI Roadmap Details

[WEB_API_ROADMAP.md](WEB_API_ROADMAP.md) holds shared delivery status and dependencies. This file holds the implementation envelopes for API tasks. Add one envelope for each selected task before implementation. Use its shared roadmap ID and record any existing repository task ID as a cross-reference.

[docs/ROADMAP.md](ROADMAP.md) records API selection and acceptance with a link to the envelope here. Existing API entries and evidence retain their recorded scope.

## Required fields for each implementation envelope

| Field | What to record |
|---|---|
| Task and baseline | Shared roadmap ID and title, repository task ID if assigned, owner selection, target branch and exact starting commit. |
| Outcome and boundaries | Minimum usable result, intended user or caller, supported scope, what is configurable, and work deferred to another task. |
| Dependencies and contracts | Required task IDs, pinned source or contract revisions, interface or behavior changes, and known readiness gates. |
| File allowlist | Exact repository-relative files to create, update or delete, with a short purpose for each. Write `None` for empty groups. |
| Implementation | Owning modules, endpoint and DTO changes, migrations or constraints if required, authorization, evidence, and applicable transaction or retry behavior. |
| Acceptance | Concrete positive and negative cases, existing checks to rerun, final evidence needed and known limitations. |
| Publication and result | Exact proposed commit message. After publication, record result commit, exact-SHA CI link and observed state, and acceptance evidence. |

## Current envelope register

No new task envelope is approved by the creation of this file. R01 has started with a draft seed and a reported import blocker. Define exact repository changes and acceptance before the next implementation stage.

## R01 — Validate the C1–C3 seed on fresh MySQL

**Selection.** Owner `Next`, 2026-12-03. Registration only. Shared delivery status is `in_progress`. Starting HyFloAPI `main` is `571c5f9fdd38cd422dd2f88ee9fcf2a0c229bab1`, parent `cee94018e3ec7ae209cf511ceeea3c0a385337c0`, tree `550b73b3010a5f3ac3768c38f9bbb05ea7340e1b`. [HyFloAPI Build #178](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/47107852978) passed full verification on that exact baseline. [HyFloWEB Build #8](https://github.com/CHOUABBIA-AMINE/HyFloWEB/actions/runs/47107851515) passed on `e4df375881b314220d70298314eb3a0de9d0e758`.

**Outcome and boundaries.** Give R02 and R03 a repeatable synthetic C1–C3 fixture with two independently scoped test users and the minimum network inventory they need. Reuse current mappings, reference definitions, Identity initialization rules and MySQL 8.4 Testcontainers. The test owns its disposable schema and obtains synthetic credentials through existing test helpers or generates them inside the test. Keep workbook-derived input and credential records outside Git. No product API, production schema, migration, or reset of an existing database.

**Dependencies and evidence.** Use the checked C1–C3 workbook records and the [seed draft](https://chatgpt.com/library?file_id=libfile_84f57666221c81919c1a0950621563fd&account_id=personal) as reconciliation inputs. The draft declares schema source `99107e40a32ef07dedac92e8dc13961a116faea0`. Line 3403 starts an insert into `T_30_01_07` with columns `F_00`–`F_23`, consistent with the current Pipeline mapping. The reported `F_32` requirement remains unverified on fresh MySQL. Compare the generated table definition and the draft before assigning a cause. If the older schema is available, compare its metadata read-only. The checked seed draft is evidence of the input shape, not proof of import or login.

### Implementation allowlist

| Operation | Exact path | Purpose |
|---|---|---|
| Create | `src/test/resources/db/seed/r01-c1-c3-test-seed.sql` | Minimal synthetic, parent-first fixture with table/source-row reconciliation comments and omitted dependent rows flagged. |
| Create | `src/test/java/dz/sh/hyflo/RoadmapSeedIT.java` | Verify fresh MySQL metadata, seed import, startup, health, and scoped Identity behavior using the existing test setup. |
| Update | `.github/ci/integration-shards.json` | Add the R01 integration class and its test method to the existing shard C inventory. |
| Delete | None | Preserve existing source and fixtures. |

**Implementation.** Pin the SQL column list to Hibernate-generated metadata. Keep foreign-key enforcement active, insert targets first and stop on errors. Record unresolved and invalid references by source table and row, including dependent rows withheld and logical scalar references without physical FKs. Verify those logical references using the appropriate owner information. Use scoped fixture records sufficient for both test users and the first network read workflow, including representative C2 and C3 data. Place only the bounded synthetic acceptance scenario in the repository. Keep any revised workbook-derived import or reconciliation report separate and identify which portions were actually tested. Use the current application health and Identity permission surfaces for acceptance. Scope selection and protected topology reads belong to R03–R06.

**Acceptance.** On fresh MySQL 8.4 generated by the current application mappings, record the Pipeline column metadata for `F_23` and `F_32`. Apply the synthetic seed with constraints enabled and no ignored SQL error. Verify required records and foreign keys, the omission of a flagged row and its dependent, and rejection of a dangling reference by the applicable check. Start the application against the seeded database, verify health and successful authentication, and prove distinct allowed company scope and denied cross-scope access through existing Identity behavior. Run exact-SHA HyFloAPI Build with the new case executed in shard C and all mandatory verification jobs passing. Record environment and evidence. This proof does not establish import success on the user's existing MySQL schema.

**Publication.** Registration commit `docs(roadmap): register R01 seed acceptance envelope` updates only `docs/ROADMAP.md` and `docs/API_Roadmap_Details.md`. The subsequent implementation commit is `test(seed): verify C1-C3 fixture on fresh MySQL` and uses the allowlist above. After registration CI passes, the next owner `Next` selects the implementation stage. Capture implementation acceptance separately after the applicable checks finish.

### R01 acceptance — 2026-12-03

**Result.** Accepted on implementation commit [`405159b80e4f8df681c1d8441052a28890e3161f`](https://github.com/CHOUABBIA-AMINE/HyFloAPI/commit/405159b80e4f8df681c1d8441052a28890e3161f). [HyFloAPI Build #180](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/47110278606) completed successfully on that exact SHA. Unit/package, all three MySQL shards and aggregate verification passed. Aggregate verification reported 45 passing unit tests and 68 MySQL integration cases run exactly once. The optional security scan was skipped.

**Verified scenario.** Shard C includes `RoadmapSeedIT.importsSyntheticC1C3SeedAndEnforcesCompanyScopesAfterRestart`. Its successful assertions establish that the freshly generated MySQL 8.4 Pipeline table has `F_23` and lacks `F_32`. The bounded synthetic fixture imported with foreign-key checks enabled. The test verified the network references, the designated omissions and rejection of a dangling segment reference. The restarted API passed health and authenticated both synthetic accounts. Each account received its own company permissions and HTTP 403 for the other company.

**Boundary.** Acceptance covers only the repository's bounded synthetic seed on fresh MySQL. The origin of the `F_32` requirement in the user's existing schema and import of the full workbook-derived draft remain unverified. The next delivery item is R02 envelope registration in HyFloWEB. The live browser smoke test remains open.

## R03 — List authorized operating scopes

**Selection.** Owner `Next`, 2026-12-05. Registration only. HyFloAPI baseline `0575faf05ea896709a2e4ba99041d1ebdc9b00fd`, parent `38e4965904e4f59e0ce26d7e636d6751e3e75600`, tree `e7485f02edea871a02846f3b64c15f53b47c1240`. [HyFloAPI Build #182](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/47114277575) passed on the exact API baseline. [HyFloWEB Build #11](https://github.com/CHOUABBIA-AMINE/HyFloWEB/actions/runs/47113431604) accepted R02, and [HyFloWEB Build #16](https://github.com/CHOUABBIA-AMINE/HyFloWEB/actions/runs/47518396172) passed on WEB-CI-01 closure SHA `b6ca65042dbc36774a3eba2cd69b8fa634e21cad`. R01's [full MySQL baseline](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/47110278606) supplies the synthetic fixture evidence.

**Outcome and contract.** Add authenticated `GET /v1/me/operating-scopes` under the existing `/hyflo/api` context. The caller is the live Identity principal. Return a page of selectable pipeline systems with `scopeId` as a stable opaque-form string (`pipeline-system:<decimal id>`) and `label`. Resolve the label from the first nonblank English, French or Arabic system name, then the system code. Sort by immutable numeric system ID, deduplicate and return at most 100 items plus a nullable `nextAfterId` decimal string derived from the last emitted authorized item when another authorized row exists. Accept only an optional positive decimal `afterId` in the supported ID range. Return an empty page for a valid caller with no selectable scope and use the existing authentication, invalid-request and dependency-failure responses. Send `Cache-Control: no-store`. The page carries no aggregate totals, excluded scopes, organization hierarchy or role metadata. R04 consumes the stable IDs and labels.

**Authority and owner boundaries.** Add the exact company capability `operating-scope.read` to the Identity capability manifest and advance its version. Use existing setup, reconciliation, and runtime role provisioning paths. Company administrators configure grants through existing Identity controls. Existing assignments do not gain the capability automatically. Derive candidate companies from the current user's direct company grants and qualifying inherited company context. Reuse live session, enabled roles, grant dates, revocation, group membership, supported inherited permissions, and eligible company checks in EffectiveAuthorizationService. Existing `GLOBAL` company semantics apply. Platform authority, non-company grant kinds and resource-scoped grants do not imply company scope access. Evaluate a single read snapshot and re-evaluate on the next request.

Organization owns effective company and unit hierarchy eligibility. For a company that passes the capability check, resolve the owning company and eligible descendant unit IDs through an Organization service. Exclude missing, inactive, out-of-date or cyclic owner chains and stop at another company boundary. Through its application service, Topology owns the query for selectable pipeline-system IDs and label fields, using the authorized owner IDs and excluding retired systems as of the decision date. Use owner-filtered reads and a bounded page; do not look up caller-selected system existence before authorization. The current PipelineSystem has an owner field and no management field. Segment and facility management links supply no authority over their parent system. Keep R03 at the evidenced system scope, with any future management-based scope expansion requiring an explicit owner contract.

Provide an internal scoped lookup that re-evaluates authority and resolves a selected system within the authorized set before a consumer can read records or totals. Use one indistinguishable denial for an absent or unauthorized selected scope. A consumer still checks its own operation permission. Implementations of Overview counts, graph and asset reads remain with R05 and R06. Keep cross-module dependencies on owner application contracts and scalar IDs. No schema, migration, product UI or bypass of existing authorization controls.

### Implementation allowlist

| Operation | Exact path |
|---|---|
| Create | `src/main/java/dz/sh/hyflo/modules/foundation/identity/api/response/OperatingScopePageResponse.java` |
| Create | `src/main/java/dz/sh/hyflo/modules/foundation/identity/application/service/OperatingScopeQueryService.java` |
| Create | `src/main/java/dz/sh/hyflo/modules/engineering/topology/application/service/TopologyOperatingScopeService.java` |
| Update | `src/main/java/dz/sh/hyflo/modules/foundation/identity/api/controller/AuthorizationController.java` |
| Update | `src/main/java/dz/sh/hyflo/modules/foundation/identity/application/service/EffectiveAuthorizationService.java` |
| Update | `src/main/java/dz/sh/hyflo/modules/foundation/identity/application/service/CapabilityManifest.java` |
| Update | `src/main/java/dz/sh/hyflo/modules/foundation/identity/infrastructure/persistence/repository/UserRoleGrantRepository.java` |
| Update | `src/main/java/dz/sh/hyflo/modules/foundation/organization/application/service/OrganizationUnitScopeService.java` |
| Update | `src/main/java/dz/sh/hyflo/modules/foundation/organization/infrastructure/persistence/repository/OrganizationUnitRepository.java` |
| Update | `src/main/java/dz/sh/hyflo/modules/engineering/topology/infrastructure/persistence/repository/PipelineSystemRepository.java` |
| Update | `src/main/java/dz/sh/hyflo/platform/security/IdentitySecurityConfiguration.java` |
| Update | `src/test/java/dz/sh/hyflo/IdentityAuthorizationIT.java` |
| Update | `src/test/java/dz/sh/hyflo/IdentityBootstrapIT.java` |
| Update | `.github/ci/integration-shards.json` |
| Delete | None |

**Acceptance.** Add a named MySQL-backed test to `IdentityAuthorizationIT` and its existing shard entry. Exercise the authenticated HTTP path with two company boundaries, an authorized direct company grant, an eligible inherited role, duplicate grants, a descendant owner, and unauthorized, inactive, expired or retired targets. Prove the server returns only the authorized stable IDs and labels, with deterministic pagination and no count disclosure. Verify malformed cursors, missing authentication, empty authorized results, same-session grant revocation, and the uniform scoped lookup denial for unknown and foreign IDs. Verify the new manifest entry is supported by existing provisioning and update only the affected manifest assertions in `IdentityBootstrapIT`. Run exact-SHA full CI with all MySQL shards passing.

**Publication.** Registration commit `docs(roadmap): register R03 operating scope authorization` appends only to `docs/API_Roadmap_Details.md` and `docs/ROADMAP.md`. After registration CI passes, the next owner `Next` selects implementation commit `feat(authorization): expose authorized operating scopes` within the allowlist above.

### R03 acceptance — 2026-12-06

**Status.** Completed for API development acceptance. The implementation landed in [`caa071c`](https://github.com/CHOUABBIA-AMINE/HyFloAPI/commit/caa071cfd4299d9de7ba517ef9afcbb51ccc133e). [HyFloAPI Build #184](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/47524356945) failed on the bootstrap catalog assertion. Commit `f69d56f` added the registered `operating-scope.read` capability to that assertion. [HyFloAPI Build #185](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/47538695067) passed on the corrected SHA `f69d56f4e25ce05d9d5955e6d2f091410de56698` with unit/package, all three MySQL integration shards and aggregate verification.

**Verified scenario.** MySQL shard C includes `IdentityAuthorizationIT.listsOnlyLiveAuthorizedOperatingScopesWithoutCountDisclosure`. It exercises the authenticated `GET /hyflo/api/v1/me/operating-scopes` contract with company and owner boundaries, stable IDs and labels, deterministic pagination, grant revocation in the same session, empty results, request validation and uniform denial for unknown and unauthorized scope IDs in the internal lookup. The response carries no count.

**Scope.** Acceptance covers pipeline-system ownership and eligible descendant organization units with synthetic data. R04 delivers the browser selector. R05 and R06 deliver the scoped inventory and network reads.

## R05 — Return scoped Overview inventory counts

**Selection.** Owner `Next`, 2026-12-06. Register the envelope in HyFloAPI. API baseline `ebe98763eb9e8b0d92733dbd17017a302b8bb1c3`, parent `6195e5164baf118e1f1d251ee9e05c5b9ea886d4`, tree `b966d4a990b61e62b3770e70edddcef9238656cd`. [HyFloAPI Build #187](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/47633178652) passed on that SHA. R03 was accepted on [HyFloAPI Build #185](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/47538695067). R04 was accepted on [HyFloWEB Build #20](https://github.com/CHOUABBIA-AMINE/HyFloWEB/actions/runs/47632490889) and its closure passed [HyFloWEB Build #21](https://github.com/CHOUABBIA-AMINE/HyFloWEB/actions/runs/47633176486) on `3b8bf40a12486bf37b9e1b09b7d554da31af5231`.

**Outcome and contract.** Add authenticated `GET /hyflo/api/v1/overview/inventory?scopeId=pipeline-system%3A<id>` for one R03 selection. On success return `scopeId`, `asOfDate` in ISO UTC calendar format, and nonnegative integer counts `pipelineSystems`, `pipelines`, `stations`, `inletTerminals` and `outletTerminals`. The selected pipeline system contributes one. Zero in a category is the result of a successful read under the rules below. Respond with a generic HTTP 503 problem and no partial counts if the source query fails or an in-scope topology reference targets a missing facility. Use `Cache-Control: no-store` and the existing HTTP 401 and 403 problem behavior. Missing, malformed, unknown, retired and foreign scope selectors receive the same scope denial. Use existing error helpers and keep internal identifiers out of problem details. Only R07 wires these values into the WEB Overview.

**Ownership and authority.** Topology owns the controller and query service for its inventory. Resolve the selection through R03 with the live Identity principal. Check the separate company capability `overview-inventory.read` for the company returned by R03 before reading inventory. Use one read-only repeatable-read transaction for scope lookup, operation permission and source queries. Reuse Organization's eligible company and descendant owner IDs to qualify member pipeline and facility owners. Management links and unrelated company grants confer no additional inventory access. Add the capability to the reviewed Identity manifest as v10. Reuse existing bootstrap, reconciliation and company role setup. Existing role grants require explicit permission assignment through the supported Identity workflow.

**Counting rules.** Scope membership comes from `Pipeline.pipelineSystem`. A pipeline is counted once by persistent ID if its owner is eligible and its retirement and decommissioning dates are both absent or later than the UTC inventory date. Facility membership is the union of explicit `PipelineSystemFacility` links for this system and non-null departure and arrival references of its counted pipelines. Assets resolves those IDs in batches through its own application service and repository, verifies that each referenced record exists, and provides only the fields needed to count eligible current facilities. Apply the same retirement and decommissioning cutoff to facilities. Classify facilities using the stored stable type codes `STATION` and `TERMINAL`. A station is counted once regardless of how many links or endpoints reference it. A terminal at a counted pipeline's departure enters the inlet set, and a terminal at arrival enters the outlet set. Deduplicate each set individually. One facility can appear in both sets if the stored endpoint roles support both. A terminal with a membership link alone has no counted direction. Other facility types are outside these categories. This is an inventory of recorded endpoint roles and current membership. Measured flow, topology revisions, engineering search and operating status filters belong to their own workflows. Facility type assignment and endpoint links remain data-driven. The endpoint requires no schema change, customer-specific configuration or reference-data backfill.

### R05 implementation allowlist

| Operation | Exact path | Purpose |
|---|---|---|
| Create | `src/main/java/dz/sh/hyflo/modules/engineering/topology/api/controller/OverviewInventoryController.java` | Expose the authenticated inventory read and map controlled errors. |
| Create | `src/main/java/dz/sh/hyflo/modules/engineering/topology/api/response/OverviewInventoryResponse.java` | Carry the scope, UTC date and five counts. |
| Create | `src/main/java/dz/sh/hyflo/modules/engineering/topology/application/service/OverviewInventoryService.java` | Coordinate live scope authorization and aggregate the owner records. |
| Create | `src/main/java/dz/sh/hyflo/modules/engineering/assets/application/service/FacilityInventoryService.java` | Resolve facility references through Assets and return eligible scalar classification records. |
| Update | `src/main/java/dz/sh/hyflo/modules/engineering/topology/infrastructure/persistence/repository/PipelineRepository.java` | Project scoped pipeline IDs and departure/arrival facility IDs. |
| Update | `src/main/java/dz/sh/hyflo/modules/engineering/topology/infrastructure/persistence/repository/PipelineSystemFacilityRepository.java` | Read explicit facility membership IDs for one system. |
| Update | `src/main/java/dz/sh/hyflo/modules/engineering/assets/infrastructure/persistence/repository/FacilityRepository.java` | Project referenced facility IDs, owner IDs, type codes and lifecycle dates. |
| Update | `src/main/java/dz/sh/hyflo/modules/foundation/identity/application/service/CapabilityManifest.java` | Register the company read capability and advance the manifest. |
| Update | `src/main/java/dz/sh/hyflo/platform/security/IdentitySecurityConfiguration.java` | Authenticate the exact inventory GET route. |
| Update | `src/test/java/dz/sh/hyflo/IdentityAuthorizationIT.java` | Exercise the secured inventory workflow and counts on MySQL. |
| Update | `src/test/java/dz/sh/hyflo/IdentityBootstrapIT.java` | Update the affected fresh catalog, manifest ID and supported-definition assertions. |
| Update | `.github/ci/integration-shards.json` | Add the named inventory scenario to the existing Identity authorization shard. |
| Delete | None | |

**Acceptance.** Add `countsAuthorizedOverviewInventoryFromOwnerRecords` to `IdentityAuthorizationIT` and its shard inventory. Use two synthetic companies and at least two systems within the same company. For the chosen system, verify one system, three current pipelines, one station, two inlet terminals and two outlet terminals from explicit fixture relationships. Duplicate station and terminal references, a terminal used in both directions, another system's links, excluded foreign-owned records, retired and decommissioned records, and a directionless terminal must exercise the documented rules. An authorized empty system returns one system and four zeros. A dangling reference in the authorized fixture returns 503 without numeric data. Exercise unauthenticated 401 and indistinguishable 403 responses for absent, invalid and foreign selections and callers with R03 access only. Verify revocation of the R05 capability on the same session. Verify fresh bootstrap and manifest support. Require exact-SHA full CI including all three MySQL shards and aggregate verification. R07 provides browser verification of live inventory switching.

**Publication.** Registration commit `docs(roadmap): register R05 scoped Overview inventory` appends only to `docs/ROADMAP.md` and `docs/API_Roadmap_Details.md`. After the registration check passes, the next owner `Next` selects `feat(topology): expose scoped Overview inventory` within the allowlist above.

### R05 acceptance — 2026-12-06

**Status.** Completed for API development acceptance. [HyFloAPI Build #189](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/47637836636) passed on implementation SHA `dda008f6ea447f53fc174f4b4c89428b9d2392e4` with unit/package, MySQL shards A, B and C, and aggregate verification.

**Verified scenario.** `IdentityAuthorizationIT.countsAuthorizedOverviewInventoryFromOwnerRecords` in shard C verified the authenticated HTTP read. The synthetic selected scope returned one system, three pipelines, one station, two inlet terminals and two outlet terminals. The fixture exercised shared facilities, multiple endpoint roles, exclusion of foreign-owned and retired and decommissioned inventory, and a terminal without a recorded direction. A confirmed empty system returned one system and four zero counts. A dangling facility reference returned 503 without counts. The scenario also verified uniform scope denial, separate inventory authority and same-session revocation. The full build included the updated capability catalog and fresh bootstrap checks.

**Scope.** The numbers describe recorded membership and endpoints. R06 delivers the graph and asset reads. R07 connects the WEB Overview and verifies the first live operational scope switch.

## R06 — Return the scoped Network graph and asset reads

**Selection.** Owner `Next`, 2026-12-06. Register the envelope in HyFloAPI. API baseline `4290eddb0127d0918fca019a111a017b72307ed0`, parent `dda008f6ea447f53fc174f4b4c89428b9d2392e4`, tree `f386880a342a1cb1ef28ea44b31a9ea2c17c9711`. [HyFloAPI Build #190](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/47638533180) passed on that SHA. [HyFloWEB Build #22](https://github.com/CHOUABBIA-AMINE/HyFloWEB/actions/runs/47638536002) passed on `d35fc94847da326260807850757611097df8d58d`. R03 supplies live scope authorization. R05 supplies current eligible pipeline queries and facility membership conventions.

**Source and revision boundary.** Topology owns current connections, their endpoint nodes and system membership. Assets owns facility classification, lifecycle and display fields. A published `TopologyRevision` has publication metadata, a hash and a file reference. The existing evidence service verifies bytes supplied by its caller. The retained membership format lists subject IDs and has neither connection rows nor inspectable facility attributes. R06 reads the current records for the workspace and provides the latest published revision of the selected system as a separate contextual reference. It cannot reconstruct the published graph from current rows. If a future requirement needs historical reconstruction, it depends on an owner-managed retrievable snapshot that captures graph and facility associations. R06 leaves existing evidence bytes and publication rules intact.

**HTTP contract.** All three authenticated GETs take the R03 selection as `scopeId`. Each returns that scope ID, `asOfDate` as an ISO UTC date, and a nullable `latestPublishedRevision` object with string `revisionId`, integer `revisionNumber` and ISO `publishedAt`. Select only already published records for that system, ordered by publication time descending, then revision number and persistent ID descending. A missing publication returns null. The reference is system context and carries no assertion about the historical facility record. Responses omit file storage keys, hashes, workflow IDs and publishing actors.

| Path under `/hyflo/api/v1` | Additional response and input |
|---|---|
| `/network/graph` | `source: "CURRENT_RECORDS"`, `nodes[]` of `nodeId, code, label, assetId` and `connections[]` of `connectionId, code, fromNodeId, toNodeId, connectionTypeCode, flowDirectionCode`. Node and connection IDs are decimal strings. `assetId` is null for a node without a facility. An authorized empty graph returns two empty arrays. |
| `/network/assets` | `items[]` of `assetId, code, label, facilityTypeCode` and nullable decimal-string `nextAfterId`. Asset IDs use `facility:<decimal id>`. Optional `q` is a trimmed literal code or name substring, case-insensitive under `Locale.ROOT`, at most 100 characters. Optional `afterId` is a positive decimal cursor. Return at most 50 matching items ordered by persistent facility ID and the last emitted ID as a cursor only when another eligible match exists. |
| `/network/assets/{assetId}` | Return the scoped asset with the same fields as the list. A foreign, missing, malformed, retired or decommissioned asset ID receives the same 403 problem. |

**Authority and read construction.** Topology coordinates the reads inside one read-only repeatable-read transaction per request. Use R03 to resolve the live scope, then separately require company capability `network.read` for the resolved company before reading records or revision metadata. Keep the allowlist explicit in Spring Security. Add the capability to Identity manifest v11 and use existing reconciliation and role provisioning. Existing assignments require explicit permission assignment. Use Organization's eligible company and descendant owner IDs. Company scope used for discovery does not grant access to foreign-owned assets. Return the same 403 for missing, malformed, retired, foreign or unauthorized scope selectors. Validate search and cursor syntax after authorization and return 400 for invalid input. Use the existing 401, 403 and generic 503 problem format, with `Cache-Control: no-store`. No record IDs appear in error details.

**Graph and search rules.** Read connections from the selected system. For a segment-backed connection require its pipeline to belong to the selected system, have an eligible owner and satisfy the R05 pipeline date cutoffs. Keep segmentless connections within their declared system. Build node membership from the endpoints of eligible connections because `TopologyNode` has no system foreign key. Deduplicate nodes by ID. Omit a node attached to a facility unavailable to the company and omit its incident edges. Preserve recorded from/to orientation and return stored type and flow-direction codes. Bound the graph query to 501 eligible source rows. More than 500 means a generic 503 with no partial graph. Facility search and detail use the union of explicit system links, endpoints of current eligible pipelines, and facility IDs from eligible connection endpoints. Fetch connection facility IDs with scoped projections independently of the graph limit. Reuse Assets reads in bounded candidate batches. Include only eligible facilities with retirement and decommissioning dates absent or after the UTC read date. A nonmember asset ID must be denied before loading its detail. Future asset types and isolated node membership require their own owner-defined contracts. No database schema or customer data changes.

### R06 implementation allowlist

| Operation | Exact path | Purpose |
|---|---|---|
| Create | `src/main/java/dz/sh/hyflo/modules/engineering/topology/api/controller/NetworkReadController.java` | Expose the three authenticated GET routes and controlled errors. |
| Create | `src/main/java/dz/sh/hyflo/modules/engineering/topology/api/response/NetworkReadResponse.java` | Define graph, revision, page and facility response records. |
| Create | `src/main/java/dz/sh/hyflo/modules/engineering/topology/application/service/NetworkReadService.java` | Resolve scope, authorize, compose owner reads and apply limits. |
| Create | `src/main/java/dz/sh/hyflo/modules/engineering/assets/application/service/FacilityNetworkReadService.java` | Resolve eligible current facility records through Assets. |
| Update | `src/main/java/dz/sh/hyflo/modules/engineering/topology/infrastructure/persistence/repository/TopologyConnectionRepository.java` | Project scoped candidate edges and endpoint facility IDs. |
| Update | `src/main/java/dz/sh/hyflo/modules/engineering/topology/infrastructure/persistence/repository/TopologyRevisionRepository.java` | Read the latest published system reference. |
| Update | `src/main/java/dz/sh/hyflo/modules/engineering/assets/infrastructure/persistence/repository/FacilityRepository.java` | Project the current facility display and classification fields for eligible candidates. |
| Update | `src/main/java/dz/sh/hyflo/modules/foundation/identity/application/service/CapabilityManifest.java` | Register the company read capability and advance the manifest. |
| Update | `src/main/java/dz/sh/hyflo/platform/security/IdentitySecurityConfiguration.java` | Authenticate the exact Network routes. |
| Update | `src/test/java/dz/sh/hyflo/IdentityAuthorizationIT.java` | Verify scope protection, graph, revision context, search and detail on MySQL. |
| Update | `src/test/java/dz/sh/hyflo/IdentityBootstrapIT.java` | Update the bootstrap and capability catalog assertions. |
| Update | `.github/ci/integration-shards.json` | Register the Network scenario in the Identity authorization shard. |
| Delete | None | |

**Acceptance.** Add `readsScopedNetworkGraphAndFacilityDetails` to `IdentityAuthorizationIT` and the shard inventory. Use two companies and sibling systems. Verify an authorized graph with two connected nodes and an authorized facility, correct endpoint orientation and stored codes, and no duplicate node. Verify exclusion of a foreign-owned linked facility, its attached node and incident edge, and a foreign-owned pipeline segment. Show an empty graph for an empty authorized system. Verify 503 without a truncated graph above the documented limit. Verify the latest published metadata for the selected system, exclusion of a newer draft and a sibling publication, and null revision where absent. Exercise literal search, a second page, deterministic ordering, cursor handling, and facility detail for a graph-linked item. Exercise missing authentication, missing operation grant, uniform scope and facility denial, same-session permission revocation and unsuccessful reads without protected data. Run the exact implementation SHA through unit/package, all three MySQL shards and aggregate verification. R07 delivers the WEB graph and asset inspector.

**Publication.** Registration commit `docs(roadmap): register R06 scoped Network reads` appends only to `docs/ROADMAP.md` and `docs/API_Roadmap_Details.md`. After registration CI passes, the next owner `Next` selects `feat(topology): expose scoped Network reads` within the allowlist.

### R06 acceptance — 2026-12-06

**Status.** Completed for API development acceptance. [HyFloAPI Build #192](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/47639395466) passed on implementation SHA `9fa04b8246108b7a9c5ee004ef1f71010a2f4c43` with unit/package, MySQL shards A, B and C, and aggregate verification.

**Verified scenario.** `IdentityAuthorizationIT.readsScopedNetworkGraphAndFacilityDetails` in shard C exercised the graph, search and detail routes against synthetic MySQL records. It verified directed connections and unique nodes, exclusion of foreign-owned facilities and segments, an empty graph, and a generic 503 when the graph exceeds the supported limit. It verified deterministic search pagination, literal matching, inspection of a graph-linked facility, and denial of missing, foreign and unauthorized assets and scopes. The same session lost Network access after its operation grant was revoked.

**Revision reference.** The graph reports `CURRENT_RECORDS`. The routes return the latest published system revision separately. The scenario excluded newer drafts, publications scheduled in the future and sibling-system publications. It also verified null when the selected system had no published revision. Historical reconstruction remains open. R07 connects R05 inventory and R06 Network reads to the WEB workspace in one browser workflow.

## R07.2.1 — Read scoped route geometry and elevation

**Selection.** Owner `Next`, 2026-12-06. Register the API envelope for R07.2.1, formerly proposed as R39.2. Dependencies are R03 live scope resolution and R06 protected Network reads. HyFloAPI baseline `bf25c28004d6cfa16af2808f47e791c6c8ef679e`, parent `ac5779bb6db92b48332096559af4b08d2949a18b`, tree `c59a624e4a70d35294a22c51de5f8ff869055a6a`. [HyFloAPI Build #197](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/47652779342) and [HyFloWEB Build #30](https://github.com/CHOUABBIA-AMINE/HyFloWEB/actions/runs/47652776675) passed on the exact shared-roadmap heads. The browser map and elevation profile are separate consumers under R07.2.2 and R07.2.3. R08 is independent.

**Outcome and ownership.** Engineering Topology owns `Pipeline`, `PipelineSegment` and `Coordinate`. Their existing persisted relationships establish system, pipeline and segment membership. Coordinate sequence is unique within each segment, latitude and longitude are required, and chainage and elevation are independently nullable. Preserve the existing model, schema and business invariants. Use current owner records in a read-only repeatable-read transaction with the existing Network scope, permission, organization and revision context. Authorized scope and pipeline IDs select the data at runtime.

### R07.2.1 HTTP contract

Both authenticated GETs take the R03 `scopeId`. Both return `scopeId`, UTC ISO date `asOfDate`, and nullable `latestPublishedRevision` with the existing R06 shape and semantics.

| Path under `/hyflo/api/v1` | Input and result |
|---|---|
| `/network/pipelines` | Optional positive decimal `afterId`. Return `items[]` of `pipelineId, code, label` and nullable `nextAfterId`. Use the stored pipeline name for the label. Order by persistent pipeline ID and read at most 51 eligible rows. Return at most 50 items and emit the last returned decimal ID as the cursor only when a further row exists. An authorized scope with no eligible pipelines returns an empty page. |
| `/network/pipelines/{pipelineId}/geometry` | Use the selected pipeline's stable positive decimal ID. Return `pipeline` with the same fields as the list, `source: "CURRENT_RECORDS"`, nullable `horizontalReference` and `elevationReference`, and `segments[]` of `segmentId, code, label, startChainageKm, endChainageKm, points`. Points contain `sequence, latitudeDeg, longitudeDeg, chainageKm, elevationM`. Return all IDs as decimal strings, numeric samples and bounds as JSON numbers from persisted decimals, and missing chainage or elevation as explicit null. |

**Authority and limits.** Resolve live scope and require company `network.read` before pipeline lookup, revision reads or selector validation. Both pipeline operations use the same selected system, current eligible owner IDs and pipeline retirement and decommissioning cutoffs as R06. A malformed, missing, sibling, foreign or ineligible pipeline selector in the geometry path gets the same generic 403. Return the existing generic 403 for invalid or denied scope, 401 for absent authentication, and 400 for an invalid pagination cursor after authority succeeds. Preserve `Cache-Control: no-store` and the existing Network problem format. Read at most 501 eligible segments and 10,001 samples for the selected pipeline using capped queries. Return generic 503 without partial results or record details if either usable limit of 500 segments or 10,000 samples is exceeded or a required read fails. These protocol limits bound the first development delivery.

**Ordering and coverage.** After pipeline authorization, include only its segments whose retirement and decommissioning dates are absent or later than the UTC read date. Order segments by start chainage, end chainage and ID. Order each segment's samples by recorded sequence and do not reorder them by chainage. Retain segment boundaries, segments with zero or one point and the independently missing values. An eligible pipeline with no current segments returns an empty segment list. This lets clients recognize incomplete data without interpolation or cross-segment joins. The inspected current schema has no horizontal datum or vertical reference for these samples. Return null for both reference fields. This contract exposes recorded geographic degrees and elevation values with an unspecified reference. It makes no alignment, georeferencing or survey accuracy claim. The latest published revision remains separate context for current records.

### R07.2.1 implementation allowlist

| Operation | Exact path | Purpose |
|---|---|---|
| Update | `src/main/java/dz/sh/hyflo/modules/engineering/topology/api/controller/NetworkReadController.java` | Expose the two GETs through the existing Network response and problem handling. |
| Update | `src/main/java/dz/sh/hyflo/modules/engineering/topology/api/response/NetworkReadResponse.java` | Define and map the pipeline page and geometry records. |
| Update | `src/main/java/dz/sh/hyflo/modules/engineering/topology/application/service/NetworkReadService.java` | Authorize, apply membership, order and enforce request bounds. |
| Update | `src/main/java/dz/sh/hyflo/modules/engineering/topology/infrastructure/persistence/repository/PipelineRepository.java` | Read the current scoped pipeline page and selected pipeline summary. |
| Update | `src/main/java/dz/sh/hyflo/modules/engineering/topology/infrastructure/persistence/repository/PipelineSegmentRepository.java` | Project eligible segment bounds and labels, including segments without coordinates. |
| Update | `src/main/java/dz/sh/hyflo/modules/engineering/topology/infrastructure/persistence/repository/CoordinateRepository.java` | Read recorded samples in stable order with one bounded query. |
| Update | `src/main/java/dz/sh/hyflo/platform/security/IdentitySecurityConfiguration.java` | Add the two authenticated GET patterns to the existing allowlist. |
| Update | `src/test/java/dz/sh/hyflo/IdentityAuthorizationIT.java` | Exercise live authenticated HTTP reads backed by fresh MySQL fixtures. |
| Update | `.github/ci/integration-shards.json` | Register the dedicated IdentityAuthorizationIT case in the existing shard C inventory. |

**Acceptance.** Add `IdentityAuthorizationIT.readsScopedPipelineGeometryAndElevation` to the shard C inventory. Exercise the real HTTP routes with authenticated synthetic records on fresh MySQL. Verify official route matching, no-store, pagination and stable IDs, retrieval of a selected pipeline, segment and point order even when insertion order differs, exact numeric values and nullable samples and references. Include a segment without points, an eligible pipeline with no segments, and a scope with no eligible pipelines. Prove denial of unauthenticated or ungranted reads, malformed or missing identifiers, sibling-system and foreign-owned pipelines, and use of a revoked grant with the same session. Verify excluded lifecycle records and a generic over-limit response without partial data. Run the full exact-SHA HyFloAPI Build with the new case executed in shard C and preserve the existing R03, R05 and R06 cases. Record the implemented contract and exact API SHA for the two WEB consumers.

**Publication.** The registration commit `docs(roadmap): register R07.2.1 scoped route geometry envelope` appends only to `docs/ROADMAP.md` and `docs/API_Roadmap_Details.md`. After documentation CI passes, the next owner `Next` selects implementation commit `feat(topology): expose scoped pipeline geometry and elevation` within the allowlist.

### R07.2.1 acceptance — 2026-12-06

**Status.** Completed for API development acceptance. [HyFloAPI Build #199](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/47654038781) passed unit/package, MySQL shards A, B and C, and aggregate verification on implementation SHA [`bb283d776aad0a9b26cc46c24cb61b97945ed842`](https://github.com/CHOUABBIA-AMINE/HyFloAPI/commit/bb283d776aad0a9b26cc46c24cb61b97945ed842). Aggregate verification reported 72 cases run exactly once.

**MySQL evidence.** The [shard C job](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/47654038781/job/146096585360) produced artifact 15989808022. Its SHA-256 digest matched GitHub's recorded digest, the ZIP integrity check passed, and its JUnit XML recorded `IdentityAuthorizationIT.readsScopedPipelineGeometryAndElevation` with zero failures, errors or skips. The authenticated HTTP scenario exercised pipeline paging, segment and sample order, recorded numeric values, absent samples and references, empty scopes and routes, and the no-store policy. It checked access denial across scopes, owners, lifecycle states and a revoked grant. The 501-segment fixture returned generic HTTP 503 without a partial route.

**WEB handoff.** Both consumers use the accepted SHA above. `GET /hyflo/api/v1/network/pipelines` lists eligible pipelines for the selected scope. `GET /hyflo/api/v1/network/pipelines/{pipelineId}/geometry` supplies the shared route samples and coverage. The response reports current records and leaves horizontal and elevation references unspecified where the source has no datum. The next Network stage is HyFloWEB R07.2.2 map envelope registration after the documentation checks for this acceptance. R07.2.3 depends on the same API contract and can proceed independently of the map.

## R07.3.2 — Assess coordinate provenance and scoped geometry

**Selection.** Owner `Next`, 2026-12-06. This commit registers the assessment. [HyFloAPI Build #204](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/47701735609) passed the documentation lane on API main `74e2e8729865622391ae5ecdd85b9985cc4afb1a` (parent `6c1b46461a1a5ab94acfc15deca949d962ba3f55`, tree `1fa9acc4ac0cada8f82dc614d93e203c9cb4b2aa`). [HyFloWEB Build #41](https://github.com/CHOUABBIA-AMINE/HyFloWEB/actions/runs/47701732916) passed the documentation lane on WEB main `f0ba4e8734c7cb7ce310f68efb1d4976295058aa` (parent `6c0647c0f2f30784e323171dc0ba08f69c339a5c`, tree `a85c53f1715b69eacdb244a116acd7e2805e5650`). Both shared roadmaps match. R03, R06 and R07.2.1 are the API prerequisites. R07.3.3 depends on the accepted contract decision.

**Business outcome and ownership.** Give HyFloWEB a defensible way to display the eligible pipeline routes in the selected operating scope and to drill down using the existing pipeline ID. Topology owns current pipeline, segment and coordinate data. Identity and Organization provide scope, company permission and eligible operating-owner authority through their existing contracts. A single client-selected scope governs every read. The assessment covers the first system map and preserves the single-route and elevation use cases.

**Source baseline.** At the API SHA above, `NetworkReadController` exposes `GET /hyflo/api/v1/network/pipelines?scopeId=…` and `GET /hyflo/api/v1/network/pipelines/{pipelineId}/geometry?scopeId=…`. The list uses an ID cursor and pages of up to 50. The protected per-pipeline read applies limits of 500 segments and 10,000 points and rejects an oversized route without returning it partially. `NetworkReadResponse.geometry` reports `CURRENT_RECORDS`, null horizontal and elevation references, and a separate latest published system revision. Coordinate rows store ordered latitude and longitude plus optional chainage and elevation; those values alone supply no datum, survey source or geometry revision. The R07.2.1 HTTP/MySQL acceptance is pinned to `bb283d776aad0a9b26cc46c24cb61b97945ed842`. The controller and DTO establish the source contract; capture generated OpenAPI from the isolated runtime and check it against actual responses during the assessment.

**Assessment.** Trace the controller, DTO, application service, repository projections, coordinate model, published Topology revision, test schema configuration and existing `IdentityAuthorizationIT.readsScopedPipelineGeometryAndElevation` fixture. Record a field-level source and authority table for horizontal CRS and axis order, vertical reference and units, capture source, revision linkage, observation date and coverage. Distinguish a reported system revision from a revision of the actual geometry. Define what the consumer can infer for empty or partially sampled routes and for an unspecified or unsupported reference, including the existing approximate-preview limitation. Preserve unknown values and segment boundaries. Any future authoritative provenance must come from the owning record or a traceable engineering input associated with the applicable geometry, with scope and revision identified. Operating-scope selection and data remain runtime inputs. Published references, datum and source are never inferred from pipeline codes, coordinate ranges or display settings.

**Measurement and decision.** Use disposable MySQL 8.4 and synthetic data with the pinned API. Reuse the paired R07 synthetic fixture where suitable. Measure a selected scope with two drawable routes, an authorized empty scope, and a bounded synthetic case that exercises a second pipeline page. Use ephemeral fixture or runner changes if the existing fixture lacks the larger case. Record pipeline, segment and point counts, authorized list page count, per-route requests, total requests, response-body bytes and elapsed time for the complete list-plus-geometry load. Report first-run and five warmed results separately with median and range for the latter, plus build SHA, runtime configuration, concurrency, payload encoding and environment. Compare serial loading to one explicitly recorded bounded concurrency setting when more than one route is eligible. Treat round-trip measurements as development observations. Keep proposed browser request and concurrency bounds grounded in observed counts, payload size and behavior. Include reproducible commands or fixture construction, without credentials, in the assessment evidence.

**Acceptance.** Produce a reuse-or-extension decision supported by the source and runtime contract table, exact API and WEB pins, measurements, and existing or fresh test evidence. For the measured contract, verify unauthenticated denial, authenticated scope/owner denial with protected existence, eligible paging, empty/partial route behavior, unspecified references, and oversized-route behavior. Record which checks were rerun and which use exact-SHA evidence. If existing reads meet the first system-map need, freeze their pin, describe bounded loading and the unknown-reference presentation for R07.3.3. If a required provenance field or measured load prevents reuse, record the specific gap and minimum contract change, with the exact proposed paths, API behavior and MySQL acceptance needed before R07.3.3. Register that scope under R07.3.2 before editing API behavior. Any changed contract needs fresh MySQL and exact-SHA CI evidence, including authorization, protected existence, empty/partial data, bounds/paging and unknown-reference cases. The assessment does not qualify industrial coordinates or operational capacity.

| Stage | Create | Update | Delete | Commit message |
|---|---|---|---|---|
| Registration | None | `docs/ROADMAP.md`, `docs/API_Roadmap_Details.md` (append only) | None | `docs(roadmap): register R07.3.2 scoped geometry assessment` |
| Assessment evidence | `docs/R07_3_2_GEOMETRY_CONTRACT.md` | None | None | `docs(topology): record R07.3.2 scoped geometry assessment` |

**Publication gate.** Run the documentation check for the registration and use a subsequent owner `Next` to execute the assessment after registration CI passes. Assessment work uses a disposable environment, and publishes the evidence file in the assessment commit. No production records are needed. A contract decision and contract pin are required before WEB R07.3.3 can be selected.

## R07.3.2 acceptance — 2026-12-07

**Status.** Completed for development acceptance. The [R07.3.2 assessment](https://github.com/CHOUABBIA-AMINE/HyFloAPI/blob/57992fb539bb7912b32c6ea127412c7c9ae713da/docs/R07_3_2_GEOMETRY_CONTRACT.md) was published at HyFloAPI `57992fb539bb7912b32c6ea127412c7c9ae713da`. [Build #206](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/47703137810) passed the documentation lane on that exact SHA. The runtime evidence comes from the assessment on fresh disposable MySQL 8.4.13 and the existing [Build #199 MySQL integration case](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/47654038781/job/146096585360).

**Accepted contract.** Reuse the protected pipeline list and per-pipeline geometry reads at HyFloAPI `bb283d776aad0a9b26cc46c24cb61b97945ed842` with HyFloWEB handoff baseline `f0ba4e8734c7cb7ce310f68efb1d4976295058aa`. The synthetic two-route load required 3 requests and 2,378 response-body bytes. The 51-route load traversed two list pages and required 53 requests and 379,305 bytes. With up to four concurrent geometry requests, warmed medians were 66.79 ms and 311.94 ms on loopback. Fresh runtime evidence covered authorization, protected existence, cursor paging, empty scope, a route with gaps, unspecified references and rejection of 501 segments. The documented initial client bounds apply to the development workload.

**WEB handoff.** Unknown horizontal reference requires explicit approximate-preview opt-in for geographic placement. Preserve scope isolation, unknown-reference labels and the existing selected-route and elevation workflow. The API reports a published system revision as context for current-record geometry. Authoritative placement requires coordinate provenance tied to the actual geometry. The next stage is R07.3.3 WEB envelope registration after both acceptance documentation builds pass.

## R07.3.4 — Assess geolocated facilities and classification

**Selection.** Owner `approved next`, 2026-12-07. This commit registers the assessment. A subsequent owner `Next` selects assessment execution after exact-SHA registration documentation CI passes.

### Outcome and dependencies

Give the Network map a protected source for facility placement, station and terminal classification, existing inspector links, and the authority of any available pipeline product metadata. Establish which existing reads meet that need and define the smallest extension for confirmed gaps. R06 and R07.3.2 are the registered technical prerequisites. R07.3.3 is development-accepted and the preceding documentation gate has passed. R07.3.5 consumes the accepted result for markers, labels and the inspector.

| Repository | Reviewed main | Exact-commit CI |
|---|---|---|
| HyFloAPI | [`8c7e5c903ecf1fcd30c7dd8f88de8478fee4a29e`](https://github.com/CHOUABBIA-AMINE/HyFloAPI/commit/8c7e5c903ecf1fcd30c7dd8f88de8478fee4a29e) | [Build #208](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/47780278941) passed the documentation gate. |
| HyFloWEB | [`6862e295b2589b37e64d8a07634e2d03c3c0942a`](https://github.com/CHOUABBIA-AMINE/HyFloWEB/commit/6862e295b2589b37e64d8a07634e2d03c3c0942a) | [Build #45](https://github.com/CHOUABBIA-AMINE/HyFloWEB/actions/runs/47780274506) passed the documentation gate. |

### Source and authority

| Field or decision | Verified source | R07.3.4 treatment |
|---|---|---|
| Facility membership and inspector identity | Topology `NetworkReadService` resolves membership from system-facility links, eligible pipeline endpoints and eligible topology connections. Assets checks current facility ownership and lifecycle. The Network asset list and detail expose `facility:<id>`. | Reuse the existing asset ID verbatim and preserve list/detail eligibility. Fetch reference data only for facilities that survive those checks. |
| Station and terminal classification | Assets owns `Facility.facilityType`. Network exposes `facilityTypeCode`. Overview uses the stable `STATION` and `TERMINAL` codes. | Reuse the owner code. Treat other catalog codes as neutral for the station/terminal GIS grouping. Keep localized labels out of classification rules. |
| Terminal inlet and outlet | Overview derives inlet from eligible pipeline departures and outlet from arrivals. One terminal can satisfy both in a selected scope. | Preserve `TERMINAL` as the facility type. If direction becomes a GIS requirement, register its scope-relative derivation, including both directions and unknown. |
| Facility location | Assets owns the optional scalar `Facility.locationId`. Reference owns `Location.latitude` and `Location.longitude` in degrees. Existing location fields carry no horizontal CRS, survey source or revision. `LocationService` supplies no current bounded read contract. | Treat a complete, valid pair as recorded coordinates. Preserve unknown CRS. A verified marker requires traceable horizontal reference associated with the location and coordinates supported by the map projection. |
| Pipeline product | Topology `Pipeline` and the Network pipeline DTO expose no direct product field. `PipelineSystem.productId` identifies a system-level Reference `Product`; Assets `FacilityProduct` describes a facility association. | Treat pipeline product as unknown at the reviewed baseline. Keep system product and facility associations in their own scope. Record their semantics in the assessment and use neutral pipeline styling until an authoritative pipeline assignment is evidenced. |

Sources at the reviewed API SHA include [NetworkReadService](https://github.com/CHOUABBIA-AMINE/HyFloAPI/blob/8c7e5c903ecf1fcd30c7dd8f88de8478fee4a29e/src/main/java/dz/sh/hyflo/modules/engineering/topology/application/service/NetworkReadService.java), [NetworkReadResponse](https://github.com/CHOUABBIA-AMINE/HyFloAPI/blob/8c7e5c903ecf1fcd30c7dd8f88de8478fee4a29e/src/main/java/dz/sh/hyflo/modules/engineering/topology/api/response/NetworkReadResponse.java), [Location](https://github.com/CHOUABBIA-AMINE/HyFloAPI/blob/8c7e5c903ecf1fcd30c7dd8f88de8478fee4a29e/src/main/java/dz/sh/hyflo/modules/foundation/reference/domain/model/Location.java) and [PipelineSystem](https://github.com/CHOUABBIA-AMINE/HyFloAPI/blob/8c7e5c903ecf1fcd30c7dd8f88de8478fee4a29e/src/main/java/dz/sh/hyflo/modules/engineering/topology/domain/model/PipelineSystem.java).

### Contract to assess and pin

Reuse the session-protected `GET /hyflo/api/v1/network/assets?scopeId=…` and `GET /hyflo/api/v1/network/assets/{assetId}?scopeId=…`. Preserve the list search and cursor, stable IDs, response scope, revision context, authorization before existence checks and existing no-store policy. Reuse the current pipeline list and geometry contract for route identity.

If recorded facility coordinates are needed, propose an additive nullable `location` projection on Network asset items, shared by list and detail. The proposed fields are `latitudeDeg`, `longitudeDeg` and nullable `horizontalReference`. A missing or unresolved link or invalid coordinate pair yields `location: null`. A valid recorded pair without a known CRS carries `horizontalReference: null`. Verify the exact JSON null representation against runtime serialization and OpenAPI. Keep internal location IDs and reference records out of the wire shape. Keep the published system revision as context for the current read. Use per-page deduplication and a bounded Reference lookup for returned, authorized rows. The existing asset list is the initial discovery surface. Measure its paging behavior with synthetic data before considering a separate map read.

Keep `facilityTypeCode` as the classification field. The proposed initial projection contains no inferred pipeline product field. If an authoritative assignment is found, define its owner, effective-date and precedence rules, stable public code, unknown behavior, and protected lookup in a separately authorized contract change. If the assessment confirms that verified facility placement needs persisted provenance, record the smallest Reference-owned change and its acceptance cases for owner selection.

### Execution scope and publication

| Stage | Create | Update | Commit message |
|---|---|---|---|
| Registration | None | Append to `docs/ROADMAP.md` and `docs/API_Roadmap_Details.md` | `docs(roadmap): register R07.3.4 scoped GIS metadata assessment` |
| Assessment evidence | `docs/R07_3_4_GIS_METADATA_CONTRACT.md` | None | `docs(topology): record R07.3.4 scoped GIS metadata assessment` |

Both stages have zero deletions. The assessment uses pinned source, existing CI evidence and a disposable MySQL fixture. It records owner lineage, runtime OpenAPI and HTTP observations, the reuse or extension decision, remaining gaps and the accepted API pin or the exact changes needed before pinning. Execute after registration documentation CI passes and a subsequent owner selection.

If the assessment confirms the additive recorded-location projection, the proposed implementation allowlist contains only the files below. Confirm the allowlist and exact implementation message in an owner-selected stage before editing code. Any authority or schema extension requires its own approved scope.

| Exact proposed update path | Responsibility |
|---|---|
| `src/main/java/dz/sh/hyflo/modules/engineering/assets/infrastructure/persistence/repository/FacilityRepository.java` | Add the scalar location ID to the existing owner-filtered facility projection. |
| `src/main/java/dz/sh/hyflo/modules/engineering/assets/application/service/FacilityNetworkReadService.java` | Carry the scalar ID in the published Assets read record. |
| `src/main/java/dz/sh/hyflo/modules/foundation/reference/infrastructure/persistence/repository/LocationRepository.java` | Read coordinate pairs in one bounded ID batch. |
| `src/main/java/dz/sh/hyflo/modules/foundation/reference/application/service/LocationService.java` | Publish the narrow Reference read contract and return valid coordinate pairs through a DTO or record. |
| `src/main/java/dz/sh/hyflo/modules/engineering/topology/application/service/NetworkReadService.java` | Enrich only the authorized returned page and the eligible asset detail. Preserve existing eligibility, cursor and graph behavior. |
| `src/main/java/dz/sh/hyflo/modules/engineering/topology/api/response/NetworkReadResponse.java` | Map the optional location DTO without exposing the internal ID. |
| `src/test/java/dz/sh/hyflo/IdentityAuthorizationIT.java` | Extend the existing real-HTTP/MySQL Network scenario with location, authorization and response-shape cases. |

Proposed implementation message `feat(topology): expose recorded locations for scoped Network assets`. The optional projection requires no new route, permission, table or WEB change.

### Acceptance evidence

| Case | Required evidence |
|---|---|
| Located station and terminal | A synthetic authorized station and terminal return their existing IDs and owner type codes. For a valid linked location, reconcile the returned coordinates against the Reference fixture if the extension is selected. Follow the exact list ID into the existing detail and compare the same classification and location. |
| Missing and ambiguous data | Exercise an asset with no location, an unresolved location reference where the schema permits it, and an alternate facility type. Verify unknown placement and neutral classification. Check that a stored pair without CRS remains unverified. If an invalid stored pair can be provisioned safely, verify it yields no location projection. |
| Facility access boundary | Verify anonymous denial, an authenticated user without `NETWORK_READ`, an unauthorized scope, and foreign, nonmember and retired or decommissioned facilities. Compare inaccessible and nonexistent protected detail responses. Confirm unauthorized IDs, locations, classifications and counts are absent from the list and error bodies. Check no-store behavior and the existing problem shape. |
| Scope, bounds and regressions | Verify an authorized empty scope, deterministic cursor paging, stable identities and no duplicates. Confirm location resolution is bounded to the returned eligible rows and preserves the existing graph, search, inspector and geometry behavior. |
| Product provenance | Use a selected pipeline whose parent system has a catalog product and whose terminal has a facility product. Confirm the pipeline remains unclassified in the GIS handoff unless an authoritative pipeline assignment is evidenced. Document the reason against the actual source and runtime contract. |
| Runtime and publication | Use a fresh disposable MySQL schema and synthetic data. Capture authenticated response examples and generated OpenAPI with secret-free commands and exact source SHAs. For an API extension require exact implementation-SHA CI with successful unit/package, applicable MySQL integration shards and aggregate verification. A reuse decision can cite verified prior tests with a clear account of what was exercised in the fresh assessment. |

Close R07.3.4 only after the evidence and contract disposition are recorded. The R07.3.5 handoff identifies which fixtures can exercise verified placement, which remain unlocated or unverified, and which pipelines must use neutral styling. The [shared roadmap](https://github.com/CHOUABBIA-AMINE/HyFloAPI/blob/8c7e5c903ecf1fcd30c7dd8f88de8478fee4a29e/docs/WEB_API_ROADMAP.md#r073--interactive-gis-network-registered-2026-12-06) retains the broader GIS acceptance gate.

## R07.3.4 — Implement protected facility location and reference

**Contract disposition and selection.** Owner `Next`, 2026-12-07, selected this registration after [HyFloAPI Build #210](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/47783546948) passed on the [assessment](R07_3_4_GIS_METADATA_CONTRACT.md) at `0cf322dc285a104d20d8970103002353258e5d8c`, parent `0c4eed60690c9fe2e6a324d8ec30246d8932dc52`, tree `11c340291364221fe120fd8f5e828863e698edaf`. [HyFloWEB Build #45](https://github.com/CHOUABBIA-AMINE/HyFloWEB/actions/runs/47780274506) passed at `6862e295b2589b37e64d8a07634e2d03c3c0942a`. This records the decision and the complete proposed implementation scope under the existing task ID. Execution requires explicit owner approval of the Reference schema scope below and green documentation CI on this registration commit. A subsequent owner selection executes one implementation commit.

### Scope and business authority

Reuse scoped discovery, the `facility:<id>` inspector key and owner-managed `facilityTypeCode`. Use the existing paged Network asset list and detail for one additive `location` projection. Implement recorded coordinates and the minimum Reference-owned horizontal provenance together so the API can supply the verified-reference case required by R07.3.5. Assets owns the facility-to-location link and type, Reference owns the location and provenance, and Topology owns membership and orchestration under the existing Identity and Organization checks. Keep terminal direction in the accepted Overview rules and keep pipeline product unknown for this handoff. A system or facility product assignment provides no pipeline-level product authority. Runtime scope, type and location records determine the response.

### Reference schema and placement rules

- Add one optional `LocationHorizontalProvenance` row per existing Reference `Location`. Reserve `T_10_03_13` for this entity with `F_00` as the generated primary key, `F_01` as the required immutable horizontal reference code (up to 32 characters), `F_02` as the required immutable opaque source reference (up to 160 characters), and `F_03` as the required immutable one-to-one location join. Use `T_10_03_13_UK_01` for unique `F_03` and `T_10_03_13_FK_01` referencing `T_10_03_07.F_00`. Avoid cascading deletion or creation. Current Reference assignments end at `T_10_03_12`; searchable history and current code yielded no `T_10_03_13` match. Recheck the allocation at implementation entry and register it in the Architecture inventory.
- Preserve every existing Location column identifier and its constructor. Make its existing latitude and longitude JPA columns insert-only so provenance remains tied to the same point. The separate row preserves the existing Location field order and optional Locality join. Any future correction to a referenced coordinate pair requires a new Location and its own source assignment through an approved owner workflow. This development increment uses trusted synthetic provisioning and introduces no location CRUD, integration feed, compatibility backfill or Flyway migration.
- Accept `EPSG:4326` as the supported horizontal reference for this degree-pair contract. The Reference constructor requires this canonical code and a nonblank, bounded source reference that identifies the originating synthetic fixture or trusted engineering input. Neither field is inferred from labels or coordinate ranges. Unknown, incomplete or unsupported metadata yields a null horizontal reference in the read. A valid Reference code and source support a verified-reference synthetic marker on a projectable point. The source reference stays internal and conveys no survey-accuracy claim. Map projection limits and coordinate order remain explicit WEB responsibilities.

### Read contract

| Element | Registered behavior |
|---|---|
| Operations | Reuse `GET /hyflo/api/v1/network/assets?scopeId=…` and `GET /hyflo/api/v1/network/assets/{assetId}?scopeId=…`. Preserve scoped search, cursor, 50-item page, revision context, owner and lifecycle filters, response status/problem semantics and no-store. |
| Valid pair | Add `location: {latitudeDeg, longitudeDeg, horizontalReference}` to the existing asset DTO. A complete finite pair inside geographic degree bounds is present. With admissible provenance return `horizontalReference: "EPSG:4326"`; otherwise return `horizontalReference: null`. |
| No usable pair | Return `location: null` for an absent link, unresolved ID, or incomplete, nonfinite or out-of-range pair. Keep asset identity and classification usable. Use explicit JSON nulls. |
| Authorization and lookup | Preserve the existing repeatable-read transaction, membership and effective `network.read` enforcement before location lookup. Topology collects distinct positive Location IDs only from the final authorized returned page or the eligible detail. Perform one bounded Reference projection of up to 50 IDs, skipping empty input. Keep graph and pipeline reads outside location enrichment. Never expose Location IDs, raw source references or protected nonmember counts. |

### Exact implementation allowlist

| Operation | Exact path | Responsibility |
|---|---|---|
| Create | `src/main/java/dz/sh/hyflo/modules/foundation/reference/domain/model/LocationHorizontalProvenance.java` | Own the provenance and its location binding. |
| Update | `src/main/java/dz/sh/hyflo/modules/foundation/reference/domain/model/Location.java` | Bind evidence to a stable point with insert-only latitude and longitude. |
| Update | `src/main/java/dz/sh/hyflo/modules/foundation/reference/infrastructure/persistence/repository/LocationRepository.java` | Return one bounded scalar location and provenance projection. |
| Update | `src/main/java/dz/sh/hyflo/modules/foundation/reference/application/service/LocationService.java` | Publish the Reference owner read contract with bounded IDs and normalized eligibility. |
| Update | `src/main/java/dz/sh/hyflo/modules/engineering/assets/infrastructure/persistence/repository/FacilityRepository.java` | Include the scalar location link in the authorized facility projection. |
| Update | `src/main/java/dz/sh/hyflo/modules/engineering/assets/application/service/FacilityNetworkReadService.java` | Carry the scalar link in the Assets owner read record. |
| Update | `src/main/java/dz/sh/hyflo/modules/engineering/topology/application/service/NetworkReadService.java` | Enrich the final authorized asset page and eligible detail. |
| Update | `src/main/java/dz/sh/hyflo/modules/engineering/topology/api/response/NetworkReadResponse.java` | Return explicit location DTO and null states. |
| Update | `src/test/java/dz/sh/hyflo/IdentityAuthorizationIT.java` | Exercise fresh MySQL constraints and the existing real HTTP Network journey with located and unknown fixtures. |
| Update | `docs/ARCHITECTURE.md` | Register the physical table and the narrow Reference-to-Topology owner read. |

Zero deletions. Implementation commit message `feat(topology): expose scoped facility locations with horizontal provenance`.

### Acceptance and handoff

1. Start with a fresh MySQL test schema. Verify the new table, nullability, unique location binding and named FK, and prove duplicate and dangling provenance are rejected. Round-trip a located station with explicit EPSG:4326 and source, a terminal with a valid pair and no provenance, and a facility with no usable pair. Preserve unknown behavior for dangling or invalid fixture coordinates where the schema permits those inputs. Verify incomplete or unsupported provenance cannot produce verified placement.
2. Through authenticated Network HTTP, verify the list and detail use the same asset IDs, type codes and location shapes. Check the explicit CRS null for recorded-only placement, the explicit location null for unusable pairs, and absence of internal location ID and source reference. Exercise case-sensitive code handling where applicable and validate the response through the runtime mapper and generated OpenAPI, recording any generic success schema.
3. Preserve anonymous denial, missing and revoked permission, protected existence equivalence, foreign owner/scope, nonmembership and lifecycle exclusions. Test empty scope, unchanged search and stable paging beyond 50 assets. Verify the Reference projection is limited to distinct IDs on the returned page or eligible detail. Preserve graph, Overview and pipeline geometry regressions, including the absence of an inferred product field.
4. Require exact implementation-SHA HyFloAPI Build success for unit/package, the applicable fresh MySQL integration suite and aggregate verification. Pin the accepted API commit before selecting the WEB envelope. R07.3.5 can use the synthetic explicit-reference fixture for verified placement, the known inspector ID for navigation, no marker for missing placement, and neutral style for unknown pipeline product. Coordinate qualification for industrial use remains outside this development scope.

## R07.3.4 — Expose recorded facility coordinates for map display

**Owner scope revision, 2026-12-07.** This envelope supersedes the previous R07.3.4 implementation envelope and its schema approval gate. The owner limited this increment to displaying pipelines and assets. The facility-location read uses existing records and requires zero schema changes. The location provenance table, source and per-location CRS fields, and proposed insert-only change are withdrawn from this increment. The [assessment](R07_3_4_GIS_METADATA_CONTRACT.md) remains evidence for the current reads. Its earlier provenance requirement for markers is superseded by this owner decision. [Build #211](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/47784642490) passed on the previous API registration `de8e94a048c2dd9b0dadfb8eef70095a0083eaf2`. [HyFloWEB Build #45](https://github.com/CHOUABBIA-AMINE/HyFloWEB/actions/runs/47780274506) passed at `6862e295b2589b37e64d8a07634e2d03c3c0942a`. A subsequent owner `Next` selects the API implementation after the documentation checks on both revised roadmap heads pass.

### Contract and handoff

- Reuse the existing session-protected `GET /hyflo/api/v1/network/assets?scopeId=…` and `GET /hyflo/api/v1/network/assets/{assetId}?scopeId=…`. Preserve their IDs, owner-issued facility classifications, search, cursor, 50-item page, lifecycle filters, revision context, no-store and protected denial semantics.
- Add one nullable `location` object to the existing Network asset DTO. It contains only numeric `latitudeDeg` and `longitudeDeg` from the existing Reference Location linked by Assets. Return explicit `location: null` for a missing or unresolved link, an incomplete pair, a nonfinite value, or a latitude outside −90 to 90 or longitude outside −180 to 180 degrees. An asset without a usable pair remains available in the inspector and list.
- Topology authorizes the read and resolves the final eligible page or asset before requesting coordinates. Reference supplies one bounded scalar projection for up to 50 distinct positive IDs. Skip an empty lookup. Keep internal Location IDs out of the wire response and leave graph and pipeline reads independent of the lookup. Preserve the current read-only, repeatable-read transaction.
- Use WGS 84 degree pairs as the map display convention for this increment. R07.3.5 renders an authorized station or terminal marker when the recorded pair can be projected on the map. Marker selection opens the existing protected asset inspector. This convention supports display of recorded positions and makes no claim about their survey accuracy. Preserve the accepted pipeline-map preview behavior and neutral styling when product is unknown.

### Exact implementation allowlist

| Operation | Exact path | Responsibility |
|---|---|---|
| Update | `src/main/java/dz/sh/hyflo/modules/foundation/reference/infrastructure/persistence/repository/LocationRepository.java` | Read existing latitude and longitude through a bounded scalar projection. |
| Update | `src/main/java/dz/sh/hyflo/modules/foundation/reference/application/service/LocationService.java` | Publish the Reference read contract and filter unusable pairs. |
| Update | `src/main/java/dz/sh/hyflo/modules/engineering/assets/infrastructure/persistence/repository/FacilityRepository.java` | Carry the scalar location link in the existing eligible facility projection. |
| Update | `src/main/java/dz/sh/hyflo/modules/engineering/assets/application/service/FacilityNetworkReadService.java` | Pass the location link through the Assets owner read record. |
| Update | `src/main/java/dz/sh/hyflo/modules/engineering/topology/application/service/NetworkReadService.java` | Enrich the final page and authorized detail. |
| Update | `src/main/java/dz/sh/hyflo/modules/engineering/topology/api/response/NetworkReadResponse.java` | Map the nullable degree pair into the existing asset DTO. |
| Update | `src/test/java/dz/sh/hyflo/IdentityAuthorizationIT.java` | Exercise located and unknown facilities through the existing real HTTP and fresh MySQL Network scenario. |

Zero creates and deletes. Implementation commit message `feat(topology): expose recorded locations for scoped Network assets`.

### Acceptance

1. On fresh disposable MySQL, a synthetic station and terminal with valid recorded pairs return the same existing IDs, type codes and locations in the list and matching detail. Exercise absent and unresolved location links and invalid coordinates with synthetic fixtures where supported. Unknown coordinates remain null and the asset remains inspectable. Confirm the wire shape carries a coordinate pair only.
2. Verify anonymous denial, missing permission, protected nonexistence equivalence, foreign owner or scope, and existing lifecycle and membership exclusions. Preserve no-store and empty scope, stable paging and search behavior. Verify location lookups are bounded to the authorized returned page or detail. Preserve graph and existing pipeline geometry behavior.
3. Require exact implementation-SHA `HyFloAPI Build` success with unit/package, applicable MySQL integration and aggregate verification. Pin the accepted API SHA for the R07.3.5 browser work, which exercises a station and terminal marker, inspector selection, absence of a marker for missing or unprojectable coordinates, and clearing on scope change.

### R07.3.4 acceptance — 2026-12-07

**Status.** Completed for development acceptance. [HyFloAPI Build #214](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/47793991596) passed at the accepted API pin [`74ce20a3c145fdd65cd05870da660643ed25a0a6`](https://github.com/CHOUABBIA-AMINE/HyFloAPI/commit/74ce20a3c145fdd65cd05870da660643ed25a0a6). Unit/package and aggregate verification passed. The fresh-MySQL reports recorded 28, 22 and 22 integration cases in shards A, B and C, respectively, with zero failures, errors or skips. [Shard C](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/47793991596/job/146543747094) passed the scoped Network asset and pipeline geometry cases. [Shard A](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/47793991596/job/146543747110) passed the Foundation service guard after the test-only correction admitted exactly the registered public coordinate read. The production code was published at [`95166abb7ca6767d8397b5213684287b3583fc27`](https://github.com/CHOUABBIA-AMINE/HyFloAPI/commit/95166abb7ca6767d8397b5213684287b3583fc27).

**Pinned contract.** Reuse `GET /hyflo/api/v1/network/assets?scopeId=…` and `GET /hyflo/api/v1/network/assets/{assetId}?scopeId=…`. The list and corresponding detail expose the same existing `assetId`, `code`, `label` and `facilityTypeCode`, plus a nullable `location` with numeric `latitudeDeg` and `longitudeDeg`. Missing, unresolved or unusable pairs return explicit `location: null`; the asset remains inspectable. Authorization, eligible membership, the ID cursor, the 50-item page and no-store still govern these reads. Resolve only distinct locations from the returned page or eligible detail. The response exposes the recorded pair without internal location IDs and the change requires no schema update.

**Runtime evidence.** The separate fresh MySQL 8.4 HTTP check used the implementation code before the test-only guard correction. It verified matching coordinates and classifications in the list and inspector for a synthetic station and terminal, explicit null for absent, unresolved and out-of-range coordinates, permission denial, protected existence, empty scope, and stable 50-plus-1 paging across 51 eligible facilities. Generated OpenAPI 3.1.0 contained the asset operations with generic success schemas. Use the explicit DTO and verified HTTP shape for field-level integration.

**WEB handoff.** Use the accepted API SHA above for R07.3.5 live development validation. Use WGS 84 as the display convention, render markers for authorized assets with projectable recorded coordinates, open the existing inspector by `assetId`, and clear marker state on a scope change. Omit missing or unprojectable markers and keep neutral pipeline styling when product is unknown. Retain the accepted pipeline preview behavior. This acceptance covers synthetic development display. After the two documentation checks pass, a subsequent owner `Next` selects R07.3.5 WEB envelope registration.



### R07.4.1 — Company operating scopes and restricted system authority

**Owner selection, 8 December 2026.** Start R07.4.1 while R07.3.7 remains open for the GIS walkthrough. This changes the sequencing for this selected API stage. R07.3 and R07.3.7 acceptance remain open. Company aggregation is assigned to R07.4.2 and R07.4.3.

**Verified baseline.** API main `9fea6eea639e282fea4faffa8ba4606fdc3cceaa`, parent `d4dbfce816de70ce56db579858827a2ad5df7b9d`, tree `cc48c941b9af1e1e5bfe57e8937acdac9c8abc47`, passed [HyFloAPI Build #218](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/47821302160). WEB main `8f59e976950b1d7d1b987d83a5237fecf0d4004d` passed [HyFloWEB Build #74](https://github.com/CHOUABBIA-AMINE/HyFloWEB/actions/runs/48030599058). Current system discovery uses Topology's owner-filtered directory and current eligible GLOBAL company authority. The existing `PIPELINE` grant reference identifies an individual pipeline and confers no pipeline-system membership.

**Company contract.** Preserve `GET /hyflo/api/v1/me/operating-scopes` and its system-ID cursor and wire shape. Add authenticated `GET /hyflo/api/v1/me/company-operating-scopes` with its own bounded ascending company-ID cursor. Return a server-issued `company:<id>` selector, the Organization-owned label using EN, FR, AR then code fallback, and independent Network and Overview capability flags. Discover a company only when eligible current GLOBAL authority in that company includes `operating-scope.read` and at least one complete pair: `network.read` with `network.global-read`, or `overview-inventory.read` with `overview-inventory.global-read`. Re-evaluate the complete pair on every corresponding company read through the Identity guard. Current system-only Network and Inventory endpoints continue accepting only system selectors until their respective aggregation stages. Use the capability manifest and runtime role configuration. Reconciliation must not assign permissions to roles automatically.

**Restricted system contract.** Reuse the existing direct grant table `T_10_01_15`, with scope type `PIPELINE_SYSTEM` in `F_05`, company organization-unit ID in `F_06`, and authoritative Topology pipeline-system ID in `F_07`. Preserve the separate `PIPELINE`, `REGION` and `INFRASTRUCTURE` meanings. Use the existing protected user role-grant list, assign and revoke routes with an optional positive decimal `pipelineSystemId` query parameter. A missing parameter preserves the GLOBAL administration path and response. A present parameter restricts all three operations to the exact company and system and includes the reference as a decimal string in restricted grant projections. Reuse existing exact-role delegation, finite expiry, target locks, reason and attribution rules. Under the target lock, reject interval overlap for the same company, scope type, reference and role. After actor authorization, validate same-company target and eligible system ownership through Organization and Topology contracts. Permit ordinary scope, Network and Overview read permissions on this grant type. Filter effective rights to those same codes at read time, including after any role edit.

**Authorization invariant.** Resolve current applicable GLOBAL and exact-system direct grants for each requested system. Require scope and the matching ordinary operation permission within the same eligible company before protected reads. Scope discovery merges existing globally authorized systems and explicit system grants in deterministic system-ID order, deduplicating and filtering owner and lifecycle before pagination. Recheck system ownership and eligibility when using a stored grant. System grants confer no company capability. Preserve existing GLOBAL direct grants, restricted platform-holder inheritance and the existing denial/no-store policy. No new schema, seed, group grant type, or authorization for region or individual facilities is in scope.

**Exact implementation envelope.** After registration CI passes, a subsequent owner selection authorizes `feat(identity): authorize company and restricted operating scopes`. Updates only. Creates and deletes: none.

| Exact path | Responsibility |
|---|---|
| `src/main/java/dz/sh/hyflo/modules/foundation/identity/domain/model/AuthorizationScope.java` | Add the system-scope factory to the existing embedded value. |
| `src/main/java/dz/sh/hyflo/modules/foundation/identity/application/service/CapabilityManifest.java` | Register the two dedicated company capabilities. |
| `src/main/java/dz/sh/hyflo/modules/foundation/identity/application/service/EffectiveAuthorizationService.java` | Resolve independent GLOBAL combinations and exact-system ordinary authority. |
| `src/main/java/dz/sh/hyflo/modules/foundation/identity/application/service/OperatingScopeQueryService.java` | Separate discovery and guards for company and system scopes and provide the grant administration boundary check. |
| `src/main/java/dz/sh/hyflo/modules/foundation/identity/infrastructure/persistence/repository/UserRoleGrantRepository.java` | Resolve exact-system candidates and grant pages. |
| `src/main/java/dz/sh/hyflo/modules/foundation/identity/application/service/UserAdministrationService.java` | Extend grant administration while preserving write authority, locks and attribution. |
| `src/main/java/dz/sh/hyflo/modules/foundation/identity/api/controller/UserAdministrationController.java` | Accept the explicit optional system selector on grant operations. |
| `src/main/java/dz/sh/hyflo/modules/foundation/identity/api/response/UserRoleGrantResponse.java` | Include the system ID on restricted grant projections. |
| `src/main/java/dz/sh/hyflo/modules/foundation/identity/api/controller/AuthorizationController.java` | Expose authenticated company scope discovery. |
| `src/main/java/dz/sh/hyflo/modules/foundation/identity/api/response/OperatingScopePageResponse.java` | Define the distinct company page and per-operation capabilities. |
| `src/main/java/dz/sh/hyflo/modules/foundation/organization/application/service/OrganizationUnitScopeService.java` | Supply the label of an authorized eligible company. |
| `src/main/java/dz/sh/hyflo/modules/engineering/topology/application/service/TopologyOperatingScopeService.java` | Add owner-filtered lookup for explicit restricted system IDs. |
| `src/main/java/dz/sh/hyflo/modules/engineering/topology/infrastructure/persistence/repository/PipelineSystemRepository.java` | Filter restricted IDs and eligibility before ordered pagination. |
| `src/main/java/dz/sh/hyflo/modules/engineering/topology/application/service/NetworkReadService.java` | Use the operation-aware system guard before Network data reads. |
| `src/main/java/dz/sh/hyflo/modules/engineering/topology/application/service/OverviewInventoryService.java` | Use the independent operation-aware system guard before Inventory reads. |
| `src/main/java/dz/sh/hyflo/platform/security/IdentitySecurityConfiguration.java` | Allow the authenticated company discovery GET. |
| `src/test/java/dz/sh/hyflo/IdentityAuthorizationTest.java` | Verify permission composition and non-escalation. |
| `src/test/java/dz/sh/hyflo/IdentityAuthorizationIT.java` | Verify protected discovery, grant administration, current authorization and legacy responses on MySQL. |

**Acceptance.** Exercise two companies and multiple systems, ordinary-only and platform-only users, both independent GLOBAL pairs and their combination, missing base authority, revoked and expired grants, and existing inheritance restrictions. Verify company capability discovery and server guard results without any implicit role grant. Assign, list, revoke and read back one exact-system grant through authenticated HTTP. Verify the eligible system read and matching generic denial for other, absent, retired and cross-company systems. Exercise overlapping intervals, current scope membership, role edits, cursor boundaries and legacy GLOBAL requests. Verify runtime OpenAPI, explicit scope contracts, and full exact-SHA CI with unit and fresh MySQL integration evidence. R07.4.2 is the next task after R07.4.1 acceptance.
