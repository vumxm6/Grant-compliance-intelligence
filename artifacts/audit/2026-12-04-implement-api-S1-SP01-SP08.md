# Audit — /implement-api --java — S1 SP-01..SP-08

Date 2026-12-04 | Iteration 1 of 3 (plus one Refine on the br-coverage gap) | Status: **ESCALATED, DoD item "tests actually run" UNMET** (no JDK 21 / Maven on this machine)

## What
API slice for SP-01..SP-08: Flyway V1, OpenAPI v1, Spring Boot module `modules/api`, validation engine (BR-001..BR-004), mock GuideStar, provider-neutral AI gateway with deterministic stub, submission orchestration + audit row, history, Explain Rejection, NL extraction, mock login. No UI files. `docs/harness/**` not written.

## Why
Approved plan `artifacts/sprints/S1-plan.md`; BRD v0.4 Accepted per `docs/harness/decisions.md` (file header still Draft = gap G-02). Only ADR-001/ADR-002 used. BRD v0.4 wins over the stale architecture proposal (G-01).

## How (roles ran as nested agents)
data-agent (+schema-migration-generator role) -> api-agent gate 1 -> backend-agent part 1 (+spring-module-generator, validation-chain-generator roles) -> backend-agent part 2 -> test-agent design (test-case-generator) -> quality-agent (br-coverage-validator) FAIL -> test-agent expand (TC-API-051/052) -> br-coverage PASS -> test-agent scripts (spring-test-generator) -> code-review-agent (read-only compile desk check) -> api-agent gate 2 verify.

## Validation
- api-agent contract verify recorded: gate 2 result CHANGED (example texts and 400 catalog row aligned to Java; no shape change). Lint was NOT a real OpenAPI linter (none installed); stdlib structural check only.
- br-coverage: `docs/test-cases-br-coverage.md` Status **PASS** (rules 25/25, API-level AC 14/14); iteration 1 was FAIL (FR-002 purpose gap), fixed by TC-API-051/052. FR-011 and AC-006 UI half out of slice (SP-11).
- render_check: real `tools/templates/render_check.py` logic run through a jinja2/PyYAML **shim** (the real libraries are not installed and software installs were prohibited). Shim validated by `--self-test --lang java` = SELF-TEST PASS. Result: `PASS` for `--lang java --vars artifacts/templates/grant-submission-vars.yaml --check both`. This is emulation evidence; the real run still needs `pip install -r tools/templates/requirements.txt`.
- Windows finding: `render_check.py check_layer` fails with doubled paths on Windows (backslash vs forward-slash prefix strip). Tool not edited; a scratchpad wrapper normalized paths. Needs a fix in `tools/templates` or run on Linux/macOS.
- Tests: 23 classes, 78 @Test methods, TC-API-001..052 each present once. **WRITTEN, NOT RUN.** Reason: no JDK 21 / Maven. No pass/fail counts, no JaCoCo numbers exist. Commands: `cd modules/api && mvn test`, `cd modules/api && mvn verify` (JaCoCo line >= 0.70 check). Forbidden-token grep over tests: no hits.
- Desk compile review (code-review-agent): no blockers found; not a substitute for a compiler.

## Stack conventions compliance
Selected `--lang java`. Packages com.grantcompliance.portal.{controller,service,repository,dto,entity}; extra cited packages validation, ai, guidestar, security, config, exception. Layering controller -> service -> repository held. Flyway at `db/migration`, no ddl-auto create. OpenAPI DTO names/properties match. Registry tests cite TC ids.

## Deviations from templates
1. Templates are single-resource CRUD. Login, explain, extract controllers and services are hand-written (cited FR/BR) outside the registry.
2. Template service constructor takes only the repository, so `create` reaches `SubmissionOrchestrator` through the static `ApplicationBeans` bridge inside the AGENT-OWNED DOMAIN region (reviewer finding: fragile with cached test contexts; recommend a template change to inject collaborators).
3. Template DTOs are flat: the request class carries server-owned fields (readOnly in OpenAPI, ignored by server).
4. No separate rule_result / explanation / audit tables (SP-01 wording); denormalized immutable `grant_submission` row (ASSUMPTION-API-03/04).
5. StubAiGateway extraction regex prefixed to pick the last "to ... for ..." (ASSUMPTION-API-12).
6. Tests for cases designed at IT layer 033/034/035/038/039 run as plain calls in the registry classes; HTTP IT sit in `*IntegrationTest` classes.

## Assumptions applied
ASSUMPTION-S1-04, S1-05, 001; ASSUMPTION-API-01..12 (H2/Flyway; AI-unavailable behavior; audit denormalized; explanation not persisted; stub risk; risk combination; opaque bearer token; error envelope; UTC; exact org match; UUID ids; extraction regex).

## Open items
Open DQ with owners: DQ-API-01 DB product (Architect); DQ-API-02 AI unavailable behavior (AI Product Owner); DQ-API-03 session/token expiry (Architect); DQ-API-04 field lengths, zero/negative amount (Compliance Officer / Donor Ops); DQ-API-05 error envelope/codes (Architect); DQ-API-06 time zone (Compliance Officer); DQ-API-07 AI timeout budget (Architect); DQ-API-08 org name matching (Compliance Officer); DQ-API-09 history visibility/pagination (Donor Ops Manager); DQ-API-10 CORS/UI wiring (frontend-agent/Architect). Pre-existing: DQ-007, 009, 010, 011, 013, 014, 017, 019, 020.
Reviewer findings carried, not fixed (no BR meaning change without confirmation): negative/zero amounts bypass annual limit (major, DQ-API-04); no @Size/@Digits so oversize input gives 500 (major); static ApplicationBeans; no per-donor lock on limit check; catch RuntimeException should be AiGatewayException; FailedRuleCodec "; " separator; token map unbounded; JDK 24+ Mockito risk; Javadoc nit.
Unmet DoD: tests actually run; real render_check run; real OpenAPI lint.

## Next command
Install JDK 21 + Maven, run `cd modules/api && mvn verify`, fix any failure, then `/implement-ui` (needs G-05 UI design/waiver) ; then `/expand-test-coverage`. Harness update needed (phase-changing): `/implement-api` row = In progress / escalated, with the unmet items above.
