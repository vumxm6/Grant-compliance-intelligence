# Test Results - S1 API slice (SP-01..SP-08, /implement-api --java)

> Normalized log from test-agent. Real counts only.
>
> **Run 2 (2026-12-04, later the same day) supersedes the "NOT RUN" status below.** The user installed Java and Maven. `mvn -B -ntp verify` in `modules/api` finished **BUILD SUCCESS**: **78 tests run, 0 failures, 0 errors, 0 skipped** (23 classes), JaCoCo check passed. Coverage from `target/site/jacoco/jacoco.csv`: line 426/456 = 93.4% (gate 0.70), branch 81/92 = 88.0% (target 0.70), instruction 95.4%.
>
> Environment for Run 2: OpenLogic OpenJDK 22.0.2 (a JDK with javac; the project targets Java 21) and Maven 3.9.11, set only for that process via JAVA_HOME and PATH. Maven Central is behind Zscaler TLS inspection, so Java was pointed at a private copy of its truststore (kept outside the repo) with the two Zscaler root CAs that Windows already trusts added. JDK 21 itself has not been used; rerun on JDK 21 to confirm. Not run: real OpenAPI lint, the real `render_check` libraries (jinja2/PyYAML), UI and E2E tests. The reviewer findings listed in the implement-api audit are still unfixed.
>
> The sections below are the original Run 1 log, kept as written.

| Field | Value |
|-------|-------|
| **Run ID** | TR-20261204-s1-api-java-written-not-run |
| **Timestamp (UTC)** | 2026-12-04 (date only; no run time exists because nothing ran) |
| **Environment** | local Windows workstation; no JDK 21, no Maven, no Node installed; software not installed by the agent |
| **Branch / commit** | main / b44421f (working tree, changes uncommitted) |
| **Command** | /implement-api --java (steps 4c scripts, 4d record) |
| **Agent** | test-agent (acting as spring-test-generator and api-test-runner) |

## Status

Tests are WRITTEN. Tests are NOT RUN. Pass, fail and skip counts are therefore not available and are not stated.

Reason: the environment has no JDK 21 and no Maven, so `mvn test` cannot start and nothing was compiled. Every Java file was reviewed by reading only (imports, generics, record accessors, jakarta.* packages, checked exceptions). A compile error is possible until a real build is done.

Gates satisfied before scripting: `docs/test-cases-br-coverage.md` Status PASS; `docs/test-cases.md` holds TC-API-001..052 with full bodies.

## Summary

| Suite | Command | Total | Pass | Fail | Skip | Duration | Verdict |
|-------|---------|-------|------|------|------|----------|---------|
| API unit (plain JUnit 5, AssertJ, Mockito) | `cd modules/api && mvn test` | 56 methods written | not run | not run | not run | not run | NOT RUN |
| API IT (@SpringBootTest, MockMvc, H2, Flyway) | `cd modules/api && mvn test` (named *IntegrationTest so the default surefire pattern picks them up; no failsafe plugin is configured) | 22 methods written | not run | not run | not run | not run | NOT RUN |
| JaCoCo gate (line >= 0.70) | `cd modules/api && mvn verify` | n/a | n/a | n/a | n/a | n/a | NOT RUN |
| UI / E2E | out of this slice | - | - | - | - | - | - |

Written inventory: 23 test classes containing 78 `@Test` methods (52 case methods, one per TC-API id, plus 26 supporting methods that cite FR/BR ids and no TC id). Plus 8 helper or config source files without test methods: support package (Fixtures, MutableClock, RegistryScenarios, ScriptedAiGateway, SequenceIdGenerator, SubmissionFixture) and integration package (AbstractApiIntegrationTest, TestSupportConfig).

## Coverage

Not collected. JaCoCo has not run, so there is no line percentage to report. The floor is 70 percent line (config `quality_gates.api_unit_line_coverage_min`) and is enforced by `mvn verify` (jacoco `check`, BUNDLE, LINE, COVEREDRATIO). Report would be written to `modules/api/target/site/jacoco/`.

## Failures

None recorded. No run happened.

## Registry templates and render check

- Vars: `artifacts/templates/grant-submission-vars.yaml` (story_id S1-API plus 5 situations).
- Rendered registry shells: `modules/api/src/test/java/com/grantcompliance/portal/controller/GrantSubmissionControllerTest.java` (TC-API-035, 038, 039) and `.../service/GrantSubmissionServiceTest.java` (TC-API-033, 034). Only the AGENT-OWNED TEST regions were edited.
- Render check: `py -I rc_posix.py --lang java --vars artifacts/templates/grant-submission-vars.yaml --check both` printed `PASS` (report `artifacts/templates/2026-12-04-render-check.md`). This is shim-based evidence (jinja2 and PyYAML are not installed). A real run needs `pip install -r tools/templates/requirements.txt` and `python tools/templates/render_check.py --lang java --vars artifacts/templates/grant-submission-vars.yaml --check both`.
- Forbidden tokens (`Thread.sleep(`, `new Random(`, `LocalDateTime.now(`, `UUID.randomUUID(`) searched under `modules/api/src/test`: no hits.

## Deviations and assumptions

1. Registry cases TC-API-033, 034, 035, 038, 039 are designed at layer IT but the registry templates carry no Spring annotations, so they run as plain calls to the real controller and service with an in-memory Mockito repository, fixed Clock and sequential ids (RegistryScenarios). The HTTP path for the same behaviour is exercised by the other integration cases (036, 037, 040..042, 049..052), not by these five.
2. TC-API-043 reads `src/main` relative to the working directory, so it needs Maven run from `modules/api` (the stated command does this).
3. TC-API-018 reflects over the compiled classes found next to `ValidationEngine` and also reads the validation sources when `src/main/java` is present.
4. Integration tests use fixture credentials set through `@TestPropertySource` only. The production credential is not referenced anywhere.
5. Supporting tests (FailedRuleCodec, StubAiGateway, AuthService, security components, config defaults, extra orchestrator and explanation paths) were added for behaviour that the cases do not exercise directly; they cite FR/BR ids only.

## Traceability

| TC ID | rule_ids | Automated test path (under modules/api/src/test/java/com/grantcompliance/portal) | Result |
|-------|----------|------------------------------------------------------------------------------|--------|
| TC-API-001, 002 | BR-001 | validation/AmountLimitRuleTest | not run |
| TC-API-003, 004, 045 | BR-002 | validation/ApprovedOrganizationRuleTest | not run |
| TC-API-005, 006, 007 | BR-003 | validation/PoliticsKeywordRuleTest | not run |
| TC-API-008, 009, 010 | BR-004 | validation/AnnualDonorLimitRuleTest | not run |
| TC-API-011, 012, 013 | BR-004 | integration/SubmissionApiIntegrationTest | not run |
| TC-API-014, 015, 016, 017 | FR-003, FR-004, FR-005, NFR-001, BR-005, BR-006 | validation/ValidationEngineTest | not run |
| TC-API-018 | NFR-001, BR-006, FR-012 | validation/ValidationPackageIndependenceTest | not run |
| TC-API-019, 024 | BR-006, FR-006, BR-010 | service/SubmissionOrchestratorTest | not run |
| TC-API-020, 021, 022, 023 | BR-010, FR-006 | service/RiskAssessmentServiceTest | not run |
| TC-API-025, 026, 027, 029, 030, 031 | FR-007, FR-010, BR-008 | integration/ExplanationExtractionApiIntegrationTest | not run |
| TC-API-028 | FR-007 | service/RejectionExplanationServiceTest | not run |
| TC-API-032, 036, 037, 049, 051, 052 | BR-007, FR-002 | integration/SubmissionApiIntegrationTest | not run |
| TC-API-033, 034 | FR-008, BR-009, FR-005 | service/GrantSubmissionServiceTest (registry) | not run |
| TC-API-035, 038, 039 | FR-009, FR-004, FR-005, FR-006 | controller/GrantSubmissionControllerTest (registry) | not run |
| TC-API-040, 041, 042, 046, 048 | FR-001, FR-007, FR-010 | integration/AuthApiIntegrationTest | not run |
| TC-API-043 | NFR-004 | config/AuthPropertiesNoDefaultTest | not run |
| TC-API-044 | NFR-002, BR-004 | integration/RulesLimitApiIntegrationTest | not run |
| TC-API-047 | FR-010 | service/GrantExtractionServiceTest | not run |
| TC-API-050 | FR-006, FR-008 | integration/AiUnavailableApiIntegrationTest | not run |

All 52 case ids (TC-API-001..052) are implemented in exactly one test class.

## How to run (user step)

```
cd modules/api
mvn test        # all unit and integration tests, JaCoCo report in target/site/jacoco
mvn verify      # same plus the JaCoCo line-coverage check (minimum 0.70)
```

Prerequisites: JDK 21 and Maven installed. The tests set their own fixture credential values; no GRANT_AUTH_* environment variables are needed for the tests.

## Artifacts

| Type | Path |
|------|------|
| Surefire log | modules/api/target/surefire-reports/ (will exist only after a real run) |
| JaCoCo / coverage | modules/api/target/site/jacoco/ (will exist only after `mvn test`) |
| Render check (shim) | artifacts/templates/2026-12-04-render-check.md |
| Vars file | artifacts/templates/grant-submission-vars.yaml |

**Output path:** `artifacts/test-results-2026-12-04.md`

---

# Test Results - SP-09 UI slice (modules/ui)

> **Run 2 (2026-12-04, later the same day) supersedes the "NOT RUN" status of the unit tests and build below.** Node.js v22.23.5 and npm 10.9.9 were installed (user-profile zip, SHA-256 verified). Results:
>
> | Step | Result |
> |------|--------|
> | `npm install --ignore-scripts` | OK, 232 packages (`package-lock.json` created) |
> | `npm run typecheck` | PASS |
> | `npm test` (Vitest) | **8 files, 28 tests, 0 failed.** First run: 27 passed, and `credentials.test.ts` could not start (jsdom `import.meta.url` is not a `file:` URL). Fixed by adding `// @vitest-environment node` to that file; second run: all 28 pass, including TC-UI-034 (no hard-coded credentials) |
> | `npm run build` (Next.js 15.1.9) | PASS; routes `/` and `/_not-found` generated |
> | `npx playwright test` (Run 3, after the Next 16 / Playwright 1.65.2 upgrade) | **6 passed, 0 failed, 0 skipped** (16.3 s): TC-UI-026..031 against the live stack. Stack: API = built jar on JDK 22.0.2, port 8080; UI = `next start` (production build, Next 16.5.0), port 3000, `/api` proxied to the API; browser = the installed Google Chrome (`channel: chrome`, no browser download). Credentials: a random throwaway username/password set only in the environment of that run for both the API (`GRANT_AUTH_*`) and the tests (`E2E_*`); never printed or written to a file, and not the user's mock credential. Both servers were stopped afterwards (ports 8080/3000 free). The in-memory H2 store was fresh, so the BR-004 annual total was not an issue; repeat runs against a long-lived API would accumulate it |
> | `npm audit --omit=dev` (first run, Next 15.1.9 / Playwright 1.49.1) | 5 vulnerabilities (1 critical, 4 high) in next, @playwright/test, playwright, postcss, sharp |
> | **Upgrade (user-approved):** `next` 15.1.9 → **16.5.0**, `@playwright/test` 1.49.1 → **1.65.2** (exact pins) | `npm audit --omit=dev`: **0 vulnerabilities**. Re-run after the upgrade: typecheck PASS, Vitest 8 files / 28 tests PASS, `next build` PASS (Next 16 edited `tsconfig.json`: `jsx: react-jsx`, extra `include`). E2E still not run |
> | `npm audit` including dev tools (after upgrade) | **6 remaining (2 critical, 1 high, 3 moderate), all test tooling:** vitest 2.1.8 (critical, RCE via the Vitest API server when a malicious site is visited; only an issue when a Vitest server is running, not `vitest run`), tinypool (critical), vite (high), esbuild, vite-node, @vitest/mocker. Not fixed: latest vitest is 5.1.2, a 3-major jump that could break the jsdom/plugin-react setup. Needs a decision or a waiver |
>
> Environment: npm traffic went through Zscaler TLS inspection; `NODE_EXTRA_CA_CERTS` pointed at a PEM of the two Zscaler roots kept outside the repo; install used `--ignore-scripts`. No UI coverage measured (`vitest --coverage` not run). The Playwright and UI sections below are the original Run 1 log, kept as written.

> Normalized log from test-agent. Real counts only. Nothing in this section was executed.

| Field | Value |
|-------|-------|
| **Run ID** | TR-20261204-sp09-ui-written-not-run |
| **Timestamp (UTC)** | 2026-12-04 (date only; no run time exists because nothing ran) |
| **Environment** | local Windows workstation; Node and npm are NOT installed; no software was installed |
| **Branch / commit** | main / b44421f (working tree, changes uncommitted) |
| **Command** | /implement-ui (SP-09), test design and scripts |
| **Agent** | test-agent / frontend-agent |

## Status

UI unit/component tests (34 TC-UI cases, TC-UI-001..034, including e2e cases 026..031) are WRITTEN but NOT RUN. Node/npm is not installed on this machine and no software was installed. Pass, fail and skip counts are not available and are not stated. A compile or lint error is possible until a real build is done.

## Summary

| Suite | Command | Total | Pass | Fail | Skip | Duration | Verdict |
|-------|---------|-------|------|------|------|----------|---------|
| UI unit and component (Vitest) | `npm test` | 28 cases written (TC-UI-001..025, 032..034) | not run | not run | not run | not run | NOT RUN |
| UI build | `npm run build` | n/a | n/a | n/a | n/a | not run | NOT RUN |
| E2E (Playwright) | `npm run test:e2e` | 6 cases written (TC-UI-026..031) | not run | not run | not run | not run | NOT RUN |

Executed: 0.

## Coverage

Not collected. No UI coverage figure exists.

## Failures

None recorded. No run happened.

## Traceability

| TC ID | rule_ids | Automated test path (under modules/ui) | Result |
|-------|----------|----------------------------------------|--------|
| TC-UI-001..025 | FR-001..FR-006, NFR-004 | tests/unit/* | not run |
| TC-UI-026..031 | FR-001, FR-002, FR-004, FR-005, FR-006, BR-001, BR-010 | e2e/sp09-journey.spec.ts | not run |
| TC-UI-032 | FR-001 (AC-001) | tests/unit/PortalApp.test.tsx | not run |
| TC-UI-033 | FR-005 (AC-003) | tests/unit/ResultView.test.tsx | not run |
| TC-UI-034 | NFR-004 | tests/unit/credentials.test.ts | not run |

## How to run (user step)

```
cd modules/ui && npm install && npm test && npm run build && npm run test:e2e
```

- E2E needs the `E2E_USER` and `E2E_PASSWORD` environment variables set, and a running API. Do not commit these values.
- npm behind Zscaler TLS inspection needs `NODE_EXTRA_CA_CERTS` pointing to a CA bundle that includes the Zscaler roots.

## Artifacts

| Type | Path |
|------|------|
| Vitest log / coverage | not produced (no run) |
| Playwright report | not produced (no run) |


---

# Run 4 - /run-tests S1 (whole slice, 2026-12-04)

> Normalized log from test-agent. Real counts only. Runs 1-3 above are unchanged.

| Field | Value |
|-------|-------|
| **Run ID** | TR-20261204-s1-run-tests-run4 |
| **Date** | 2026-12-04 |
| **Command** | /run-tests S1 |
| **Gate** | `docs/test-cases-br-coverage.md` PASS (26/26 rules, 14/14 AC); test package Approved by user midhu.ms on 2026-12-04; matching row in `docs/harness/decisions.md` |
| **Order** | JUnit/IT -> Vitest -> Playwright (honored) |
| **Agent** | test-agent (logging); backend-agent (Java tests); frontend-agent (Vitest, Playwright); execution and coverage analysis by the orchestrator |

## Summary

| Suite | Total | Pass | Fail | Error | Skip | Duration | Verdict |
|-------|-------|------|------|-------|------|----------|---------|
| API unit + IT (JUnit 5, Maven) | 107 | 106 | 1 | 0 | 0 | 40 s | FAIL (1 product defect, TC-API-069) |
| UI unit/component (Vitest) | 31 | 31 | 0 | - | 0 | 22.2 s | PASS |
| E2E Playwright, phase A (fresh API, `@fresh-db` excluded) | 8 | 8 | 0 | - | 0 | 15.9 s | PASS |
| E2E Playwright, phase B (new fresh API, `@fresh-db` only) | 1 | 1 | 0 | - | 0 | 8.0 s | PASS |
| **Total executed** | **147** | **146** | **1** | 0 | **0** | - | **1 genuine defect** |

## Commands

API (`cd modules/api`; JDK 22.0.2 OpenLogic, Maven 3.9.11, Zscaler truststore via `MAVEN_OPTS`):

```
mvn -B -ntp verify "-Dmaven.test.failure.ignore=true"
```

The first plain `mvn -B -ntp verify` stopped at the failing test before the JaCoCo phase (BUILD FAILURE, 107 run, 1 fail). The ignore flag only lets the build reach JaCoCo; `pom.xml` and the gates are untouched. JaCoCo check: "All coverage checks have been met" (line gate 0.70).

Vitest (`cd modules/ui`; Node 22.23.5, `NODE_EXTRA_CA_CERTS`):

```
npx vitest run --coverage
```

Playwright (1.65.2, installed Chrome channel, `--workers=1`):

```
npm run build
npx playwright test --workers=1 --grep-invert "@fresh-db"     (phase A)
npx playwright test --workers=1 --grep "@fresh-db"            (phase B, after restarting the API)
```

## Coverage

| Scope | Measure | Value |
|-------|---------|-------|
| API (jacoco.csv) | line | 441/456 = 96.7% (gate 0.70; Run 2 was 93.4% on 78 tests) |
| API | branch | 81/92 = 88.0% |
| API | instruction | 97.6% |
| UI (v8, `lib/**` and `components/**`) | statements / lines | 99.42% / 99.42% |
| UI | branches / functions | 96.05% / 100% |

UI detail: `PortalApp.tsx` 95.83% (lines 36-37 uncovered); `lib/failedRules.ts` branches 71.42%; `lib/api/types.ts` is types only. No UI coverage gate exists in the contract.

## Failure

| Field | Value |
|-------|-------|
| Test | `config/StartupCredentialsTest#tcApi069ContextDoesNotStartWithoutCredentials` (TC-API-069) |
| Message | "Expecting Started application ... to have failed but context started successfully" |
| Root cause | `modules/api/src/main/resources/application.yml` lines 17-18 use `${GRANT_AUTH_USERNAME}` / `${GRANT_AUTH_PASSWORD}` with no default. The `@ConfigurationProperties` binder leaves them as literal text, which passes `@NotBlank` in `AuthProperties.java` lines 18-22. The app therefore starts with the literal placeholder strings as credentials, contradicting NFR-004 / DQ-006 |
| Confidence | high |
| Owner | backend-agent via `/close-eval-gaps`; defect file `artifacts/issues/2026-12-04-e2e-failure.md` is written separately by backend-agent |
| Test status | kept unchanged |

## Not executed

- TC-UI-035..055 (21 cases): no implementation (SP-10 Explain Rejection UI, audit history UI, natural-language UI; FR-011 UI not built).
- TC-BLK-001..013 (13 cases): blocked, documentation only, assert nothing.
- Situations F-01 (zero/negative amount), F-02 (oversize input), F-04 (concurrency) and F-06 (history visibility) have no approved non-blocked case body (TC-BLK-003, 008, 011 are blocked), so none was run. F-03 is covered by TC-API-079 (passed; no exact status asserted).

## Case counts (155 total)

| Group | Count |
|-------|-------|
| TC-API executed | 80 |
| TC-UI executed (001..034 + 056..060) | 39 |
| TC-NFR executed | 2 |
| Executable and run | 121 |
| Not executable (no implementation) | 21 |
| Blocked | 13 |
| Total | 155 (80 + 39 + 2 + 21 + 13) |

Of the 121, 120 pass and 1 fails (TC-API-069). The 147 tests executed exceed 121 because supporting methods (FR/BR-only tests and a few shared methods) cite no TC id.

## New tests this run

- API: 29 test methods in 9 classes under `modules/api/src/test/java/com/grantcompliance/portal`: `integration/LoginBoundaryApiIntegrationTest` (TC-API-053, 068), `integration/SubmissionBoundaryApiIntegrationTest` (054, 055, 056, 058, 059, 060, 061, 062, 063, 065, 070), `integration/ScriptedAiSubmissionApiIntegrationTest` (057, 066), `integration/AiUnavailableFlowsApiIntegrationTest` (064, 074, 080), `integration/ExtractionApiIntegrationTest` (071, 072, 073, 075, 077, 078), `integration/HistoryAndImmutabilityApiIntegrationTest` (076, 079), `config/StartupCredentialsTest` (069), `config/AnnualLimitYamlDefaultTest` (067), `architecture/ControllerLayeringTest` (TC-NFR-001).
- Vitest: `tests/unit/ResultView.test.tsx` (TC-UI-056), `tests/unit/PortalApp.test.tsx` (TC-UI-060), `tests/unit/networkBoundary.test.ts` (TC-NFR-002). The first scanner pattern flagged `${BASE_PATH}${path}` as a false positive; the test (not production code) was corrected without weakening it. The scan found no violation.
- Playwright: `e2e/sp09-journey.spec.ts` (TC-UI-026..031), `e2e/rejection-journeys.spec.ts` (TC-UI-057, 058), `e2e/annual-limit.spec.ts` (TC-UI-059, `@fresh-db`). Page objects `e2e/pages/{LoginPage,GrantFormPage,ResultPage}.ts`, fixture `e2e/fixtures/auth.ts`, data `e2e/data/scenarios.json`.
- Notes: TC-API-054 and 075 check "no rule/AI call" only through an unchanged row count. TC-API-068 uses the default INFO root level.

## Environment notes

- Windows. `scripts/run-local-stack.sh` (bash, mvn/npm dev servers) was NOT used. Instead: `npm run build` (exit 0, 15 s, Next 16.5.0); API = `java -jar modules/api/target/grant-compliance-api-0.1.0-SNAPSHOT.jar --server.port=8080`; UI = `node node_modules/next/dist/bin/next start -p 3000`. Both started hidden, logs kept in the scratchpad. `http://localhost:8080/actuator/health` and `http://localhost:3000` returned 200 before each run.
- E2E needed two API processes: BR-004 accumulates per calendar year for the single account, so TC-UI-059 needs a fresh in-memory H2. Phase A ran on a fresh API; the API was stopped, a new fresh API started, health OK, then phase B ran.
- Throwaway random credentials per run, set in process environment only (`GRANT_AUTH_*`, `E2E_USER`, `E2E_PASSWORD`); never printed or written. API tests use fixture credentials only. Both process trees were stopped with `taskkill /T /F`; ports 8080 and 3000 confirmed free.
- PowerShell script execution is disabled: commands used `npm.cmd` / `npx.cmd` and `Invoke-Expression` of script text. No policy was changed.
- `@vitest/coverage-v8` added as devDependency at exact 2.1.8 (`npm install --save-dev --save-exact --ignore-scripts`); only `package.json` and `package-lock.json` changed; no `npm audit fix`. Vitest took 22.2 s (28 s earlier).
- JDK 22.0.2 was used; the project targets Java 21 (not run on JDK 21).
- Stack conventions: forbidden-token grep (`Thread.sleep`, `new Random`, `LocalDateTime.now`, `UUID.randomUUID`) under `modules/api/src/test` = 0 hits; no `@Disabled`. Registry template files were not changed, so `render_check` was not re-run (Run 1 shim PASS stands; real jinja2/PyYAML still not installed).
- No environment FAIL; 0 skipped journeys. Locator heal file `artifacts/issues/2026-12-04-locator-heal.md` is N/A (no locator failure).

## Traceability (TC id -> script -> result)

Full per-case map: `docs/test-cases.md`, section "Automation map (/run-tests 2026-12-04)". Summary by script, all paths relative to the repo:

| TC ids | Script path | Result |
|--------|-------------|--------|
| TC-API-001..052 (except 069 below) | `modules/api/src/test/java/com/grantcompliance/portal/{validation,service,controller,config,integration}/*` (see Run 1 table above) | pass |
| TC-API-053, 068 | `.../integration/LoginBoundaryApiIntegrationTest.java` | pass |
| TC-API-054, 055, 056, 058, 059, 060, 061, 062, 063, 065, 070 | `.../integration/SubmissionBoundaryApiIntegrationTest.java` | pass |
| TC-API-057, 066 | `.../integration/ScriptedAiSubmissionApiIntegrationTest.java` | pass |
| TC-API-064, 074, 080 | `.../integration/AiUnavailableFlowsApiIntegrationTest.java` | pass |
| TC-API-071, 072, 073, 075, 077, 078 | `.../integration/ExtractionApiIntegrationTest.java` | pass |
| TC-API-076, 079 | `.../integration/HistoryAndImmutabilityApiIntegrationTest.java` | pass |
| TC-API-067 | `.../config/AnnualLimitYamlDefaultTest.java` | pass |
| **TC-API-069** | `.../config/StartupCredentialsTest.java` | **fail** |
| TC-NFR-001 | `.../architecture/ControllerLayeringTest.java` | pass |
| TC-UI-001..025, 032..034 | `modules/ui/tests/unit/*` | pass |
| TC-UI-026..031 | `modules/ui/e2e/sp09-journey.spec.ts` | pass |
| TC-UI-056 | `modules/ui/tests/unit/ResultView.test.tsx` | pass |
| TC-UI-057, 058 | `modules/ui/e2e/rejection-journeys.spec.ts` | pass |
| TC-UI-059 | `modules/ui/e2e/annual-limit.spec.ts` | pass |
| TC-UI-060 | `modules/ui/tests/unit/PortalApp.test.tsx` | pass |
| TC-NFR-002 | `modules/ui/tests/unit/networkBoundary.test.ts` | pass |
| TC-UI-035..055 | none | not executable: no implementation |
| TC-BLK-001..013 | none | blocked (documentation only) |

## Artifacts

| Type | Path |
|------|------|
| Surefire reports | `modules/api/target/surefire-reports/` |
| JaCoCo | `modules/api/target/site/jacoco/` |
| Vitest coverage | `modules/ui/coverage/` (if written by the v8 provider default) |
| Defect file (written by backend-agent) | `artifacts/issues/2026-12-04-e2e-failure.md` |

**Output path:** `artifacts/test-results-2026-12-04.md`

## Run 5 - /close-eval-gaps FQ-001 re-run

- Fix: `AuthProperties` now rejects blank values and unresolved `${...}` placeholder text with "GRANT_AUTH_USERNAME must be set" / "GRANT_AUTH_PASSWORD must be set" (NFR-004, DQ-006). `application.yml` credential lines unchanged (TC-API-043 pins them).
- Command: `mvn -B -ntp -Dtest=StartupCredentialsTest test` (cwd `modules/api`): 1 run, 0 fail. TC-API-069 passes.
- Command: `mvn -B -ntp verify` (cwd `modules/api`): 107 run, 0 fail, 0 error, 0 skipped (before: 107 run, 1 fail). JaCoCo check (line gate 0.70) met. jacoco.csv: line 441/456 = 97%, branch 81/92 = 88%.
- Live check, port 8080, built jar: unset GRANT_AUTH_* exited 1 naming GRANT_AUTH_USERNAME, never listened. Throwaway random values: /actuator/health 200, login 200; login with literal `${GRANT_AUTH_USERNAME}`/`${GRANT_AUTH_PASSWORD}` 401. Process tree stopped, 8080 confirmed free.
- Env notes: JAVA_HOME OpenLogic JRE 22, Maven 3.9.11, zscaler trust store (TLS verification on). Ports 8081/3100 untouched. No credentials printed or written.
