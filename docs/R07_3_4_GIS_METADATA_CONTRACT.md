# R07.3.4 — Scoped facility and pipeline GIS metadata assessment

## Decision

Reuse the Network asset list and detail for scoped discovery, existing inspector IDs and the owner-issued station and terminal codes. The current API omits facility placement even when the facility links to a Reference location with a valid coordinate pair. A nullable location projection on those same reads is the smallest additive change for exposing recorded placement. The source has no horizontal CRS or geometry-specific provenance for those facility locations. A projection of the existing pair alone cannot meet the R07.3.5 verified-marker gate.

Keep pipeline product unknown in the GIS handoff. The synthetic test deliberately assigned one product to the system and a different product to the terminal. The pipeline list and geometry payload retained pipeline identity without an authoritative pipeline product. Keep neutral styling until a pipeline-level business assignment and its effective-date semantics are established.

## Evidence pins

| Item | Evidence |
|---|---|
| API registration | [Build #209](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/47781626526) passed the documentation lane at `0c4eed60690c9fe2e6a324d8ec30246d8932dc52`. |
| API executable | [Build #199](https://github.com/CHOUABBIA-AMINE/HyFloAPI/actions/runs/47654038781), `bb283d776aad0a9b26cc46c24cb61b97945ed842`, executable artifact `15989821852`, ZIP SHA-256 `315b2a98272654753590e44116a96dd25e5fe6bdd7655926a8910f9c23f09781`. The [comparison](https://github.com/CHOUABBIA-AMINE/HyFloAPI/compare/bb283d776aad0a9b26cc46c24cb61b97945ed842...0c4eed60690c9fe2e6a324d8ec30246d8932dc52) shows ten commits confined to Markdown under `docs/`. The earlier full build also passed all three MySQL integration shards. |
| WEB baseline and fixture | [Build #45](https://github.com/CHOUABBIA-AMINE/HyFloWEB/actions/runs/47780274506) passed at `6862e295b2589b37e64d8a07634e2d03c3c0942a`. The pinned [synthetic fixture](https://github.com/CHOUABBIA-AMINE/HyFloWEB/blob/6862e295b2589b37e64d8a07634e2d03c3c0942a/.github/ci/r07-live-network-fixture.sql) has blob `cd6eb0493e5c54971475fd95908e62b0ee14b01d`. |

## Authority and wire behavior

| Field or behavior | Current source and contract |
|---|---|
| Asset membership and ID | Topology builds the selected system's candidate set from its facility links, current eligible pipeline endpoints and eligible connection endpoints. Assets filters candidates by owner and lifecycle. Network returns `facility:<id>` in the scoped list and revalidates the same ID and membership on detail. The company `network.read` permission is resolved on the read. |
| Station and terminal | Assets `FacilityType.code` is returned as `facilityTypeCode`. `STATION` and `TERMINAL` classify those facilities. Other catalog codes remain available and map to a neutral GIS category. Direction is a separate scope-relative role. The Overview service derives inlet from eligible departures and outlet from eligible arrivals. One terminal can have both roles. |
| Location | Assets owns the optional facility-to-location link. Reference owns the stored latitude and longitude in degrees. The existing Network asset response has no location property, coordinate reference or location ID. A valid pair confirms recorded values. Missing or unresolved links supply no usable pair. The latest published system revision is context for the read. |
| Product | Topology owns `PipelineSystem.productId`. Assets owns `FacilityProduct`. Reference owns the product catalog. The current pipeline model and Network reads supply no pipeline-level product assignment. System product, facility product, pipeline type and display labels carry distinct business meanings. |
| Paging and caching | The asset list supports `scopeId`, `q` and `afterId`, returning up to 50 eligible assets ordered by ID. Reuse the returned cursor with the same scope and search. List and detail successes carry `Cache-Control: no-store`. |

Reviewed source includes [NetworkReadService](../src/main/java/dz/sh/hyflo/modules/engineering/topology/application/service/NetworkReadService.java), [NetworkReadResponse](../src/main/java/dz/sh/hyflo/modules/engineering/topology/api/response/NetworkReadResponse.java), [FacilityRepository](../src/main/java/dz/sh/hyflo/modules/engineering/assets/infrastructure/persistence/repository/FacilityRepository.java), [Location](../src/main/java/dz/sh/hyflo/modules/foundation/reference/domain/model/Location.java), [Pipeline](../src/main/java/dz/sh/hyflo/modules/engineering/topology/domain/model/Pipeline.java), [PipelineSystem](../src/main/java/dz/sh/hyflo/modules/engineering/topology/domain/model/PipelineSystem.java) and [FacilityProduct](../src/main/java/dz/sh/hyflo/modules/engineering/assets/domain/model/FacilityProduct.java).

## Disposable runtime evidence

The runnable Java 25 artifact ran with Spring Boot 4.2.0, Corretto 25.0.5.1 and freshly initialized MySQL Community Server 8.4.13. Node 24.22.3 used authenticated HTTP on loopback. Fixture records and accounts were synthetic.

| Check | Observed result |
|---|---|
| Located station and terminal | MySQL stored synthetic degree pairs (35.125, −1.375) for `R07_STATION` and (35.25, −1.5) for `R07_OUTLET`. HTTP returned `facility:1` with `STATION` and `facility:2` with `TERMINAL` in the list. The inspector returned the identical asset object for each ID. The asset keys were `assetId`, `code`, `label` and `facilityTypeCode`. The coordinates and their reference were absent. |
| Unknown location and alternate type | An unlinked facility with catalog type `R0734_OTHER` and a station with a dangling scalar location link both returned their classified asset summaries. Neither supplied placement. An invalid coordinate pair was outside the exercised fixture. Pair validation remains an acceptance case for the proposed projection. |
| Authorization and existence | Anonymous list and detail returned 401 `AUTHENTICATION_REQUIRED`. Removing the company role's `network.read` grant produced 403 for both with the same signed-in session. After restoration, eligible reads succeeded. Foreign scope list and detail, cross-scope detail, foreign owner, nonmember, retired, decommissioned and nonexistent facility checks returned 403 `ACCESS_DENIED` with matching problem bodies after removal of per-request fields. The list excluded all four ineligible fixture assets. |
| List and inspector regressions | The authorized empty system returned 200 with an empty list and null cursor. Exact code search returned the station. The graph retained the two inspector-linked nodes and the asset reads returned `no-store`. Both pipeline geometries retained their scoped identity and null horizontal reference. |
| Product authority | The database confirmed distinct system and terminal product associations. Both pipeline summaries and their embedded geometry summaries exposed only `pipelineId`, `code` and `label`. |
| Generated OpenAPI | OpenAPI 3.1.0 from authenticated `GET /hyflo/api/api-docs` listed both asset operations and both pipeline operations with the expected path and query parameters. The generated success schemas were generic objects. Field-level observations use the actual HTTP payload and DTO. |

### Asset list paging

After checking the four eligible assets, add 47 eligible system-linked assets to the same synthetic system. Follow the cursor on each of six sequential loads with identity encoding. Each load returned **50 + 1** items with 51 unique, ordered IDs, stable page contents and no ineligible facility IDs. Two response bodies totalled **5,712 bytes**. The first load took **84.43 ms**. The five subsequent loads had a median of **61.33 ms** and range **56.98–65.91 ms** on loopback. Time includes HTTP and parsing, excludes authentication and browser work, and characterizes this development fixture. The limit bounds returned assets. The current service can still collect and filter the system's candidate membership before returning each page.

### Reproduction

1. Start the pinned artifact with the dev profile against a freshly initialized, loopback-only MySQL database. Generate disposable database, signing and setup secrets. Run first-use setup and apply the pinned WEB fixture using the [paired runner](https://github.com/CHOUABBIA-AMINE/HyFloWEB/blob/6862e295b2589b37e64d8a07634e2d03c3c0942a/.github/ci/run-live-identity.sh) as the starting point.
2. Add the two Reference locations to `T_10_03_07` with synthetic degree pairs and link them in `T_30_02_04.F_08` to the station and terminal. Add the unlinked alternate type, dangling link, nonmember, retired, decommissioned and foreign-owner fixtures. Keep the second authorized system empty. Add distinct catalog rows and assign one to `T_30_01_06.F_07` and the other through `T_30_02_12` to the terminal. Confirm assignments directly in the disposable database.
3. Sign in with the synthetic account and resolve scope IDs through `GET /hyflo/api/v1/me/operating-scopes`. Read `/hyflo/api/v1/network/assets`, follow the returned inspector IDs, and call the graph and pipeline endpoints in the same scope. Capture the response examples and generated OpenAPI. Compare protected problem bodies before and after revoking and restoring the synthetic company role's Network read grant. Repeat list reads with the second-page population described above.

## Extension and handoff

1. For recorded placement, propose a nullable `location` on Network asset list items and detail. Its bounded Reference read returns `latitudeDeg`, `longitudeDeg` and nullable `horizontalReference` after Topology and Assets have resolved the authorized page or detail. Deduplicate location IDs within a page and leave invalid, missing and unresolved pairs unknown. Confirm actual null serialization and OpenAPI on the implementation. Keep the internal ID private. The initial asset discovery surface remains the paged Network list.
2. For verified markers, require Reference-owned provenance tied to the actual location. The proposed minimum is an explicit horizontal CRS together with a traceable source or engineering input for that coordinate pair. An implementation envelope must specify source authority, how provenance remains tied to the pair, the eligible supported projection and fresh-MySQL acceptance. Existing unknowns remain unknown. A known, supported and provenance-bearing synthetic fixture is needed to exercise a verified marker.
3. Reuse the existing inspector link, type codes and scope isolation. Carry no inferred product in pipeline styling. Record any new pipeline product assignment through its approved owner contract if that capability is selected.

The evidence pins the current read behavior. No new API contract is pinned yet. After this evidence's documentation CI passes, the next selected stage is the R07.3.4 contract disposition and any required implementation envelope for HyFloAPI. Verified placement remains a dependency of the R07.3.5 marker scope. The [registered assessment](API_Roadmap_Details.md#r0734--assess-geolocated-facilities-and-classification) governs that scope.
