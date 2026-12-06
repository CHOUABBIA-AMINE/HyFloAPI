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
