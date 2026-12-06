# R07.3.2 — Scoped geometry contract assessment

## Decision

Reuse the scoped pipeline list and per-pipeline geometry reads for the R07.3.3 development system map. Two routes fit the existing three-request journey. The 51-pipeline case also fits bounded client loading with two list pages and at most four concurrent geometry reads in the measured environment. A combined geometry API would need evidence from a workload that exceeds these bounds.

The live API leaves both coordinate references unspecified. R07.3.3 can display two synthetic routes together in an explicitly acknowledged approximate preview on the geographic map. Opening the map, switching scope or signing in again must never silently enable that preview. Keep approximate routes visibly identified and the local plot available. Known unsupported references should stay out of the approximate overlay. Verified geographic placement requires an authoritative record linking the applicable horizontal CRS to the actual geometry. The current contract supplies no such link.

## Evidence pins

| Item | Evidence |
|---|---|
| API executable and existing integration proof | [HyFloAPI Build #199](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/47654038781), `bb283d776aad0a9b26cc46c24cb61b97945ed842`, artifact `15989821852`, ZIP SHA-256 `315b2a98272654753590e44116a96dd25e5fe6bdd7655926a8910f9c23f09781` |
| API registration baseline | [Build #205](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/47702131812), `90dcc391fde989a944ecc08a4637027ad1230b1b`. The six commits from the executable pin touch only Markdown under `docs/`. |
| WEB consumer and fixture | [HyFloWEB Build #40](https://github.com/CHOUABBIA-AMINE/HyFloWEB/actions/runs/47700659687), `6c0647c0f2f30784e323171dc0ba08f69c339a5c`. [Build #41](https://github.com/CHOUABBIA-AMINE/HyFloWEB/actions/runs/47701732916) passed on WEB registration baseline `f0ba4e8734c7cb7ce310f68efb1d4976295058aa`. The [paired fixture](https://github.com/CHOUABBIA-AMINE/HyFloWEB/blob/f0ba4e8734c7cb7ce310f68efb1d4976295058aa/.github/ci/r07-live-network-fixture.sql) has Git blob `ed534d23cdff52922833ec963c6c11e8d05ee7a9f`. |

## API semantics and data authority

Use `GET /hyflo/api/v1/network/pipelines?scopeId=…` to discover eligible pipeline summaries. Pass the opaque returned `nextAfterId` as `afterId` with the same scope to continue. Use `GET /hyflo/api/v1/network/pipelines/{pipelineId}/geometry?scopeId=…` for each selected summary, with the same scope. Keep IDs as strings. Both responses carry `Cache-Control: no-store`.

The Network application service requires an authorized pipeline-system scope and company `network.read` permission. It applies eligible operating owners and current lifecycle criteria in Topology queries. It looks up the pipeline through the authorized system before fetching route segments and points. Protected absence and ineligible membership use the same denial contract. The list pages by ID with up to 50 entries. Geometry bounds are 500 segments and 10,000 points per route. An exceeded bound fails the route as a whole.

| Field or behavior | Source and authority | Consumer interpretation |
|---|---|---|
| `latitudeDeg`, `longitudeDeg`, `horizontalReference` | Topology Coordinate stores decimal-degree values in separate named fields. The response mapper currently supplies a null reference for every route. | A null reference is unspecified. GeoJSON may use longitude then latitude only when an explicit supported CRS permits it or the operator has acknowledged an approximate preview for the current scope. The degree values establish neither EPSG:4326 nor survey accuracy. |
| `chainageKm`, `elevationM`, `elevationReference` | Optional point values in kilometres and metres. Segment chainage bounds come from PipelineSegment. The mapper supplies a null vertical reference. | Keep distance and elevation units explicit and keep null readings as gaps. The profile can display recorded elevations with an unspecified vertical reference. |
| `source: CURRENT_RECORDS` | Constant in the response mapper for the current Topology read. Coordinate stores no per-route or per-point survey source or observation timestamp. | Indicates read semantics only. Survey source, observation date and qualification remain unknown. |
| `latestPublishedRevision`, `asOfDate` | Latest published Topology revision for the authorized system as of the service instant, plus the UTC effective date for current-record eligibility. Geometry resolves current records separately. | Treat the revision as system context and the date as read context. Neither identifies a geometry revision or capture date. |
| `segments[*].points` | Segment rows ordered by start chainage, end chainage and ID; sample rows ordered by segment and sequence. Arrays preserve segments with zero or one sample and expose no authoritative coverage percentage. | Draw independent segments only when they have at least two distinct usable locations. Report absent and undersampled segments, and preserve gaps and projection limits. An empty route or scope is a usable empty state. |

Source anchors at the API executable pin are the [controller](https://github.com/CHOUABBIA-AMINE/HyFloAPI/blob/bb283d776aad0a9b26cc46c24cb61b97945ed842/src/main/java/dz/sh/hyflo/modules/engineering/topology/api/controller/NetworkReadController.java), [response mapping](https://github.com/CHOUABBIA-AMINE/HyFloAPI/blob/bb283d776aad0a9b26cc46c24cb61b97945ed842/src/main/java/dz/sh/hyflo/modules/engineering/topology/api/response/NetworkReadResponse.java), [service](https://github.com/CHOUABBIA-AMINE/HyFloAPI/blob/bb283d776aad0a9b26cc46c24cb61b97945ed842/src/main/java/dz/sh/hyflo/modules/engineering/topology/application/service/NetworkReadService.java), [coordinate model](https://github.com/CHOUABBIA-AMINE/HyFloAPI/blob/bb283d776aad0a9b26cc46c24cb61b97945ed842/src/main/java/dz/sh/hyflo/modules/engineering/topology/domain/model/Coordinate.java) and [coordinate repository](https://github.com/CHOUABBIA-AMINE/HyFloAPI/blob/bb283d776aad0a9b26cc46c24cb61b97945ed842/src/main/java/dz/sh/hyflo/modules/engineering/topology/infrastructure/persistence/repository/CoordinateRepository.java).

For a future verified-geometry contract, the missing evidence is a Topology-owned coordinate-reference identifier linked to the applicable geometry, the source and its capture or import time, and a stable geometry revision or engineering input identifier. Record vertical reference independently when supplied. Preserve unknowns for existing records. These fields would support qualification of placement without changing how authorization or read-time system context is derived.

## Measured list and geometry load

The executable ran with Spring Boot 4.2.0 and Corretto 25.0.5.1 on x86-64 Linux against freshly initialized MySQL Community Server 8.4.13 (package update 8.4.13.1), using the API's dev profile and its default 10-connection Hikari pool. The first-use setup and all rows were synthetic. Node 24.22.3 measured HTTP over loopback, with identity encoding, after authentication and scope discovery. Counts and bytes include all list and geometry response bodies in one load. Times include cursor traversal, route request scheduling, body reads and JSON parsing. They exclude authentication, basemap assets, browser rendering and network latency beyond loopback. First observation means the first load for that scenario and concurrency, in table order, in one running process. Each case starts after application startup. Each row records five warmed loads and excludes headers from the byte counts.

| Scenario | Geometry concurrency | List page sizes | Pipelines / segments / points | Total requests | List / geometry / total body bytes | First load (ms) | Warm median (ms) | Warm range (ms) |
|---|---:|---|---|---:|---|---:|---:|---:|
| Empty scope | 1 | 0 | 0 / 0 / 0 | 1 | 116 / 0 / 116 | 70.44 | 44.33 | 43.21–53.81 |
| Two routes | 1 | 2 | 2 / 4 / 8 | 3 | 310 / 2,068 / 2,378 | 148.29 | 110.48 | 93.21–112.60 |
| Two routes | 4 | 2 | 2 / 4 / 8 | 3 | 310 / 2,068 / 2,378 | 60.38 | 66.79 | 62.94–72.07 |
| 51 routes | 1 | 50, 1 | 51 / 53 / 3,144 | 53 | 3,722 / 375,583 / 379,305 | 1547.02 | 1206.41 | 1058.63–1315.70 |
| 51 routes | 4 | 50, 1 | 51 / 53 / 3,144 | 53 | 3,722 / 375,583 / 379,305 | 435.68 | 311.94 | 282.85–429.51 |

### Reproduction

1. Verify the executable ZIP digest above and start its JAR with a fresh, loopback-only MySQL database and the `dev` profile. Configure generated database, signing and setup secrets in the environment. Use the [paired WEB CI runner](https://github.com/CHOUABBIA-AMINE/HyFloWEB/blob/f0ba4e8734c7cb7ce310f68cc4afb1a/.github/ci/run-live-identity.sh) as the setup reference. Set token lifetime long enough for all timed runs and measure after the health check succeeds.
2. Initialize the synthetic company and account through `POST /hyflo/api/v1/setup/initialize`, then apply the pinned SQL fixture. It creates R07 Alpha with one three-segment route (two samples, zero samples, two samples) and R07 Beta as an authorized empty scope.
3. In Alpha, copy the pipeline's endpoint, owner, type, status and system fields into a second synthetic pipeline. Give it one segment and four ordered distinct coordinate samples. For the larger case add 49 similarly eligible pipelines with one segment and 64 ordered samples each to reach 51. Use a fresh code and ID for each pipeline and segment. All rows remain current, use the same eligible owner and contain synthetic geometry. Keep Beta empty.
4. Log in through `POST /hyflo/api/v1/auth/login` and resolve scope IDs via `GET /hyflo/api/v1/me/operating-scopes`. In each timed run, fetch the first list page and follow the returned cursor through completion. Fetch every returned pipeline geometry with the same scope, first serially and then through a four-worker pool. Start a monotonic timer immediately before the first list request and stop after the last response body has been parsed. Sum the UTF-8 response lengths before parsing. Repeat each scenario six times and report the first, then the median and range of the other five.
5. After timing, add a separate eligible pipeline with 501 active segment rows and call its geometry endpoint. Keep the oversized route outside the measurement population.

## Runtime contract and authorization checks

Generated OpenAPI 3.1.0 was captured from `GET /hyflo/api/api-docs` on the same disposable runtime with the dev profile. Both generated operations were present. The field table uses the checked HTTP payload and the explicit response DTO for fields that the generated operation schema leaves generic.

- `GET /v1/network/pipelines` advertises scopeId (query), afterId (query). The generated HTTP 200 response schema is a generic object.
- `GET /v1/network/pipelines/{pipelineId}/geometry` advertises scopeId (query), pipelineId (path). The generated HTTP 200 response schema is a generic object.

Fresh runtime checks returned 401 for both unauthenticated reads. A pipeline from another scope and a nonexistent pipeline each returned 403 with the same `ACCESS_DENIED` problem code. An authorized empty scope returned a successful empty list. The three-segment fixture returned point counts of 2, 0 and 2 with a null elevation sample, and both references were null across all geometry reads. The paged test followed 50 plus 1 results without duplicate IDs. The 501-segment overflow returned 503 `IDENTITY_UNAVAILABLE` with no route segment payload.

The exact-SHA [Build #199 MySQL shard](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/47654038781/job/146096585360) additionally covers wrong operating owner, missing permission, revoked grant, lifecycle exclusions, malformed IDs, an authorized pipeline with no segments, and identical protected denials in `IdentityAuthorizationIT.readsScopedPipelineGeometryAndElevation`. These cases remain integration-test evidence from the executable pin. The fresh measurement harness did not independently recreate each identity fixture.

## R07.3.3 handoff

Use the existing exact contract pin in the WEB live checks. Begin with at most two list pages, up to 51 geometry requests per initial load and at most four in flight. Check the request budget and its partial state independently from API success. A continuation affordance or pipeline drill-down can use the same protected IDs and endpoints. Validate these initial client limits in the WEB envelope using visibly partial UI states for capped loads and failed or undisplayable routes. Treat the benchmark as evidence for this development workload. Dense routes can approach the separate 10,000-point API bound and warrant a rendered-feature budget in the WEB workspace. Keep selected-route and elevation reads available.

Clear map features, selected pipeline, approximate approval and outstanding results when scope or session changes. Keep null geographic references and gaps visible in the legend and route state. Show two simultaneously visible routes only with supported reference data or the user's explicit approximate-preview choice. Test scope switches during a delayed geometry read, a capped or partly unavailable load, and drill-down to the existing selected-route and elevation views.

This assessment supplies the reuse decision and pins for development. Registration of the WEB stage follows acceptance of this evidence and its documentation CI.
