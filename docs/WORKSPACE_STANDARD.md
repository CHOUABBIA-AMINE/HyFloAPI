# HyFlo Common Workspace Design and Interaction Standard

**Status:** Owner-directed adoption, 2026-12-23; effective upon publication.

**Scope:** HyFloWEB asset workspaces and HyFloAPI contract handoff. Pipeline is the reference implementation (W13, build #387). Same layout, design and interaction principles; different business responsibilities. The standard does not authorize new implementation stages, API changes or reopening W13. Existing accepted behavior and security invariants take precedence over cosmetic uniformity.

## Normative rules

### Workspace header

| ID | Mandatory rule |
| --- | --- |
| WS-01 | Use the asset name as the primary heading.                 |
| WS-02 | Avoid redundant prefixes such as “Pipeline Information”.   |
| WS-03 | Place contextual navigation immediately below the heading. |
| WS-04 | Preserve the originating map, register or parent context.  |
| WS-05 | Use the existing `WorkspaceLayout` component.              |
| WS-06 | Do not duplicate the asset identity unnecessarily.         |

### Tabs and navigation

| ID | Mandatory rule |
| --- | --- |
| WS-07 | Information is the default tab.                                                  |
| WS-08 | Use `WorkspaceTabs` for consistent navigation.                                   |
| WS-09 | Organize tabs according to business meaning.                                     |
| WS-10 | Do not create a separate tab for Management.                                     |
| WS-11 | Integrate subordinate records into their owning context.                         |
| WS-12 | Disable unfinished capabilities and prevent direct-route bypass.                 |
| WS-13 | Protect navigation against unsaved or pending changes.                           |
| WS-14 | Preserve valid legacy URLs through guarded compatibility routes where necessary. |

### Information panels

| ID | Mandatory rule |
| --- | --- |
| WS-15 | Group information by business meaning.                             |
| WS-16 | Give every section a clear, concise heading.                       |
| WS-17 | Use one contextual edit control per editable section.              |
| WS-18 | Align labels and values consistently.                              |
| WS-19 | Use tables for comparable multidimensional information.            |
| WS-20 | Maintain a responsive layout.                                      |
| WS-21 | Display unavailable values explicitly, never as invented defaults. |
| WS-22 | Avoid empty decorative panels and unnecessary nested cards.        |

### Inline editing

| ID | Mandatory rule |
| --- | --- |
| WS-23 | Open every workspace in read-only mode.                                    |
| WS-24 | Display editing controls only when the applicable operation is authorized. |
| WS-25 | Edit fields directly in their existing display positions.                  |
| WS-26 | Do not duplicate labels when replacing values with input controls.         |
| WS-27 | Keep non-editable fields visible during editing.                           |
| WS-28 | Allow only one active editing context at a time.                           |
| WS-29 | Require a modification reason where the API command requires it.           |
| WS-30 | Provide explicit Save and Cancel controls.                                 |
| WS-31 | Cancel must discard the draft without issuing a mutation.                  |
| WS-32 | Prevent concurrent submissions and accidental duplicate commands.          |
| WS-33 | Use existing business commands rather than generic unrestricted updates.   |

### Save and readback

| ID | Mandatory rule |
| --- | --- |
| WS-34 | Do not present an unverified local draft as persisted information.   |
| WS-35 | Refresh the authoritative record after successful mutation.          |
| WS-36 | Preserve concurrency and engineering revision guarantees.            |
| WS-37 | Detect stale records and require appropriate refresh or recovery.    |
| WS-38 | Distinguish loading, denied, failed and unavailable states.          |
| WS-39 | Distinguish command acknowledgment from confirmed readback.          |
| WS-40 | Invalidate affected map or other presentation caches when necessary. |

### Child records

| ID | Mandatory rule |
| --- | --- |
| WS-41 | Keep child records within their appropriate parent context.          |
| WS-42 | Preserve the parent asset identity during child navigation.          |
| WS-43 | Use previous/next controls where ordered navigation is meaningful.   |
| WS-44 | Display current position and total only when authoritative.          |
| WS-45 | Disable navigation at the first and last record.                     |
| WS-46 | Never infer neighboring records from database identifiers.           |
| WS-47 | Provide contextual creation controls when authorized.                |
| WS-48 | Use aligned inline rows for compact subordinate records.             |
| WS-49 | Use collapsible sections for secondary information.                  |
| WS-50 | Propagate child editing state to parent navigation guards.           |
| WS-51 | Preserve exact parent-child relationships in every read and command. |

### Physical diagrams

| ID | Mandatory rule |
| --- | --- |
| WS-52 | Represent actual engineering relationships, not decorative connections.    |
| WS-53 | Use the existing graphical symbol catalogue.                               |
| WS-54 | Display concise asset codes inside diagrams.                               |
| WS-55 | Avoid repeating long asset names in crowded graphical views.               |
| WS-56 | Provide an accessible Fit control.                                         |
| WS-57 | Preserve zoom, selection and navigation behavior.                          |
| WS-58 | Allow navigation to related asset workspaces where supported.              |
| WS-59 | Keep graphical representation separate from engineering data modification. |
| WS-60 | Never invent missing topology relationships.                               |

### Elevation profiles

| ID | Mandatory rule |
| --- | --- |
| WS-61 | Use authoritative engineering coordinates and chainage.                  |
| WS-62 | Display measurement units explicitly.                                    |
| WS-63 | Separate graphical precision from stored engineering precision.          |
| WS-64 | Provide independent facility-type visibility filters.                    |
| WS-65 | Enable available facility types initially.                               |
| WS-66 | Filtering annotations must not modify the underlying curve.              |
| WS-67 | Do not extrapolate missing elevation data.                               |
| WS-68 | Distinguish pipeline-profile elevation from surveyed facility elevation. |

### Architecture, security and acceptance

| ID | Mandatory rule |
| --- | --- |
| WS-69 | Reuse common presentation components.                                            |
| WS-70 | Preserve business-specific module ownership.                                     |
| WS-71 | Maintain a single canonical workspace per asset identity.                        |
| WS-72 | Do not duplicate an asset editor inside another workspace.                       |
| WS-73 | Use semantic, reusable CSS rather than copying pipeline-specific selectors.      |
| WS-74 | Preserve localization and bidirectional text support.                            |
| WS-75 | Use accessible names for icon-only controls.                                     |
| WS-76 | Preserve keyboard navigation and visible focus indicators.                       |
| WS-77 | Use authorized API-backed reference selectors.                                   |
| WS-78 | Display human-readable reference labels without unnecessary code duplication.    |
| WS-79 | Preserve exact identifiers and engineering precision in commands.                |
| WS-80 | Keep business-configurable attributes and classifications configurable.          |
| WS-81 | Enforce authorization server-side for every protected operation.                 |
| WS-82 | Do not disclose protected records, counts or relationships before authorization. |
| WS-83 | Preserve temporal, lifecycle and concurrency semantics.                          |
| WS-84 | Preserve existing audit and modification-reason requirements.                    |
| WS-85 | Keep demo data explicitly separate from API data.                                |
| WS-86 | Do not introduce new dependencies or frameworks without approval.                |
| WS-87 | Do not invent unsupported API operations.                                        |
| WS-88 | Preserve existing accepted functionality during consolidation.                   |
| WS-89 | Separate visual acceptance from technical CI acceptance.                         |
| WS-90 | Apply changes incrementally through registered implementation envelopes.         |

## Visual grammar and implementation guidance

Use full-width vertically stacked sections with responsive field grids, labels above values, muted labels and primary values (reference weight 650), existing theme, spacing, typography and icon conventions. Pipeline reference grids use four summary columns, three physical-characteristic columns and two endpoint columns at wide widths, reducing responsively; other assets may vary density. Use logical CSS properties and `bdi` for bidirectional content. Use compact accessible pencil controls, existing secondary navigation and selected-tab styling. Show localized human-readable status, explicit units and consistent precision. No new visual theme or framework.

Reuse `src/components/workspace/WorkspaceLayout.tsx`, `WorkspaceTabs.tsx` and `InformationFields.tsx`. Compose asset-specific workspaces in `src/processes/workspace/`; keep business commands in owning topology/assets modules. Avoid generic CRUD engines, duplicated editors, pipeline-specific CSS copies, order-sensitive selectors and unnecessary growth of mixed-responsibility files. Extract shared styles only in approved scope. Use API-supported pagination, authoritative ordering and only necessary reads; never invent totals or neighbors. Preserve legacy routes until replacement parity.

For elevation, place departure/arrival facility markers at segment start/end chainage and the existing plotted profile elevation at that chainage. Interpolate only within valid plotted coverage; do not retrieve facility locations for this purpose or claim surveyed facility elevation. Preserve independent type filters, curve and measured-branch reference restrictions.

## Asset-specific application (guidance, not implementation envelopes)

| Workspace | Candidate content and ownership |
| --- | --- |
| Pipeline (W13 reference) | Information, Segments, Elevation, Schematic; coordinates and suppliers in segment context; preserve disabled unfinished capabilities. |
| Pipeline System (W14) | Information, Pipelines, Facilities, Elevation, Schematic as supported; navigate to canonical Pipeline workspace, not a duplicate editor. Preserve node/connection ownership and actual contracts. |
| Facility (W15) | Information, Equipment, Composition, Telemetry and Alarms as supported; preserve existing alarm/composition behavior. Profile, ownership, status, parent, lifecycle, location, product and party associations retain existing command and unlink semantics. |
| Equipment (W16) | Information, Attributes, Installations, Telemetry and Alarms as supported; configurable attributes by classification; preserve installation commissioning/removal and attribute supersession/ending temporal semantics. |
| Navigation (W17) | Canonical asset identity from map, overview, registers and parent contexts, with originating context preserved. |

Exact fields, tabs, commands, permissions and file scopes remain subject to admitted contracts and registered envelopes. Do not assume aggregate ownership from UI nesting. Preserve W9B → API-F2 → W9C and the topology architecture/UX review gate, all independent Phase 1 gates and simulation deferral.

## Acceptance checklist

Record evidence or justified not-applicable for each item; no pre-certified items. CI and owner visual/functional acceptance are separate. Existing W13 gaps and design changes are deferred to Phase 1 consolidation; this does not waive security or engineering invariants for new work.


### Layout and design

- [ ] Asset name used as the workspace heading
- [ ] Contextual navigation preserved
- [ ] Consistent tabs and active-tab styling
- [ ] Full-width information sections
- [ ] Responsive and aligned field grids
- [ ] Consistent typography, spacing and icons
- [ ] No unnecessary label or value duplication

### Functional behavior

- [ ] Read-only consultation by default
- [ ] Contextual inline editing
- [ ] One active editing context
- [ ] Save and Cancel behavior
- [ ] Applicable modification reason
- [ ] Authoritative command readback
- [ ] Correct child-record navigation
- [ ] Unsaved-change and pending-command guards

### Security and engineering

- [ ] Server-side authorization preserved
- [ ] Company and resource scope preserved
- [ ] Concurrency and revision guarantees preserved
- [ ] Engineering precision and units preserved
- [ ] Existing lifecycle and temporal semantics preserved
- [ ] No fabricated information or relationships

### Architecture and acceptance

- [ ] Existing shared components reused
- [ ] Business module ownership preserved
- [ ] No duplicated asset editor
- [ ] No unauthorized dependencies
- [ ] Legacy functionality preserved
- [ ] Exact-SHA CI evidence obtained
- [ ] Owner visual and functional acceptance obtained

## Governance

This is the central rule source, mirrored byte-for-byte in both repositories. Changes require owner approval and synchronized publication. AGENTS and shared roadmap refer here; task registers retain exact scope, dependencies and acceptance evidence. HyFloAPI retains its existing modular layered architecture, MySQL and schema policy. No new API operation or dependency is implied.
