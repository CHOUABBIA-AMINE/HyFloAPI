# HyFloAPI verification

[HyFloAPI Build](../.github/workflows/build.yml) runs on pushes to `main` and manual dispatch. Its `verify` job reports the selected lane and preserves one stable aggregate check. Read the lane summary before using the result as acceptance evidence.

| Lane | Selection | Evidence |
|---|---|---|
| Documentation | Every changed path is a regular Markdown file under `docs/` or the root `README.md`, and Git can verify the push range. | UTF-8, fenced-block and relative-file-link checks for changed Markdown files. Deleted Markdown files have no content to check. No Java/MySQL or verified JAR evidence is produced. |
| Full | Code, tests, workflow, configuration, root governance, mixed and uncertain push ranges, plus manual dispatch. | Java 25 units, seven isolated MySQL 8.4 shards, exact case accounting, merged JaCoCo, CycloneDX SBOM, effective POM, dependency tree and verified application JAR. |

## Manual exact-commit verification

In GitHub Actions, open **HyFloAPI Build → Run workflow**, choose `main`, and enter the intended 40-character SHA in **Expected main SHA for exact-commit verification**. GitHub starts the run at the branch snapshot it resolves when dispatch is requested. The route job fails if the workflow SHA differs from the supplied SHA. Confirm the run's `head_sha` matches the acceptance commit. Use this for Markdown milestones that explicitly require Java/MySQL acceptance. The optional security scan remains separately selectable and requires its configured secret.

## Full verification jobs

The unit and package job compiles main and test classes once, runs Surefire, and prepares the candidate and Java 25 class inputs. Each shard downloads the same compiled classes, starts its own Testcontainers instances on an independent runner and invokes Failsafe for its selectors. `IdentityAuthorizationIT` and `IdentityBootstrapIT` keep the existing per-method fresh context and database lifecycle. Their 26 and 20 methods are partitioned across seven runners; every other integration class runs intact. CI-02 initially assigns 8/12/12/10/19/15/17 cases to A–G (93 total), balancing expensive context initializations rather than raw case counts.

The aggregate gate checks each XML report and Failsafe summary against [the checked-in manifest](../.github/ci/integration-shards.json). Coverage data from the unit and seven integration jobs is merged against the same classes. The combined verification archive keeps Failsafe reports in A–G directories because Identity XML appears in more than one shard. A failed or missing job, empty report, failed or skipped case, or missing or repeated case prevents verified JAR publication. Each shard uploads its available diagnostic evidence on failure. Only the final `hyflo-jar-<SHA>` artifact carries verification status.

When adding, renaming or removing an integration case, update the manifest deliberately and use `python3 .github/ci/verify.py inventory` to inspect recognized source cases. Discovery checks the existing Maven Failsafe class naming conventions and the current plain JUnit `@Test` structure. Extend the verifier when adopting a different test shape. Use `python3 .github/ci/verify.py select A` (or B–G) to check the resulting partition.

The ordinary unsharded local command remains `./mvnw --batch-mode --no-transfer-progress clean verify`. It requires Java 25 and a working Testcontainers-compatible Docker environment for the MySQL tests.

## Timing and evidence comparison

Use the run's job API or Actions timestamps to record queue delay, wall duration of each job and step, full critical path from route start to aggregate completion, and summed runner time. Compare passing full runs against serial Builds #141, #143 and #144. Record whether artifact transfer, setup and dependency caching alter the modelled shard benefit. CI-01 acceptance also requires observed docs-only and manual full runs.

CI-02 compares against full Build #387 (A 4m13s, B 5m06s, C 10m47s). Acceptance requires all seven integration jobs below four minutes across five consecutive successful full runs with unchanged case coverage and evidence; record elapsed and total runner time separately. The integration timeout stays at 20 minutes. The initial distribution is a hypothesis until hosted measurements establish it.
