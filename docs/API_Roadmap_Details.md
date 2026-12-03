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
