# Audit: /expand-test-coverage S1 whole slice (full run, phases 1 to 2b)

- Date: 2026-12-04. Agents: quality-agent role with test-agent (generate, design only), automation-companion-author, tc-traceability-mapper, tc-completeness-validator, tc-step-quality-validator, br-coverage-validator (`pre-script`), audit-trail-writer. **Nested agents were not spawned. The orchestrator-agent performed every role inline, in the contract order,** because the specialist briefs are short and a hand-off would have copied the same inputs. The validators were run as read-only checks (grep and awk counts over `docs/test-cases.md`); no generator script wrote any case.
- Rule source: `artifacts/brd/donor-grant-compliance-portal-BRD-draft.md` v0.4 (Accepted per `docs/harness/decisions.md` row 2026-12-04; file header still Draft, gap G-02, not a blocker). Plan `artifacts/sprints/S1-plan.md`.
- Inputs read: BRD, plan, OpenAPI `contracts/openapi/grant-compliance-v1.yaml`, `docs/test-cases.md`, `docs/test-cases-br-coverage.md`, the implement-api and SP-09 coverage audits, and these Java sources under `modules/api`: StubAiGateway, SubmissionOrchestrator, RiskAssessmentService, RejectionExplanationService, GrantExtractionService, GrantSubmissionService, FailedRuleCodec, DTOs, ApiExceptionHandler, AnnualDonorLimitRule, PoliticsKeywordRule, application.yml, controller imports. `modules/ui` was inspected only for file layout and `fetch(` usage.
- **Intake:** skipped. No untrusted input was supplied; all inputs are trusted factory artifacts (BRD, plan, OpenAPI, prior cases), which are not scanned by contract. No manifest written.
- Scope respected: no edit under `modules/api` or `modules/ui`, none to the BRD or plan, no `docs/harness/**` write, no `docs/test/manual/**`, no test run, no eval. No credential value was written anywhere (fixtures `test-admin` / `test-fixture-secret` were already in the case file; the real mock login is not recorded).

## Outputs

| File | Change |
|------|--------|
| `docs/test-cases.md` | Extended from 86 to 155 cases with full bodies and an "Expand index"; legacy UI `execution_layer` values normalized; 7 legacy single-step UI cases given a second step; gap rows and out-of-slice tables annotated |
| `docs/test-cases-br-coverage.md` | Rewritten over the whole BRD slice by the br-coverage-validator role. Status PASS |
| `docs/quality/test-package-review.md` | Written, Approval = **Pending Approval** (not approved by any agent) |
| This audit and `artifacts/audit/2026-12-04-orchestrator-agent-expand-test-coverage.md` | Written |

## Case counts

| Prefix | Before | Added | After |
|--------|--------|-------|-------|
| TC-API | 52 | 28 (053..080) | 80 |
| TC-UI | 34 | 26 (035..060) | 60 |
| TC-NFR | 0 | 2 | 2 |
| TC-BLK | 0 | 13 | 13 |
| **Total** | **86** | **69** | **155** |

| execution_layer | Before | After |
|-----------------|--------|-------|
| api | 25 | 28 (API 26, NFR 2) |
| IT | 55 (API 27, UI 28) | 98 (API 54, UI 44) |
| integration | 6 | 16 |
| uat | 0 | 0 |
| blocked | 0 | 13 |

Before, the 34 legacy UI rows used `ui-unit` (28) and `e2e` (6), which are not in the allowed set {api, IT, uat, integration, blocked}. They were normalized: in-process Vitest and React Testing Library cases with stubbed HTTP are `IT`, Playwright journeys against the live stack are `integration`. The native tool remains in the `automation file` column. `uat` is unused because the manual UAT catalog is out of scope.

## Quality metrics

| Check | Result | Gate |
|-------|--------|------|
| Denylist phrases in steps or expected | 0 | 0 |
| Non-blocked cases with fewer than 2 concrete steps | 0 (first pass found 7: TC-UI-002, 003, 010, 013, 017, 018, 027; each now has two steps) | 0 |
| Constraint negatives missing the sourced error code and field | 0 (BR-001 `BR-001`, BR-002 `BR-002`, BR-003 `BR-003`, BR-004 `BR-004`, each with the exact detail text) | 0 |
| Titles that are only Verify or Reject plus a rule name | 0 | 0 |
| Index ids equal body ids | 155 = 155 | equal |
| Blocked cases with executable steps | 0 (13 documentation-only, owner and DQ named) | 0 |
| Cases with Automated and no source locator | 0 (every new row has `source_path`, every body a `Source`) | 0 |
| Heuristic generation script used | No | No |
| Manual UAT catalog created | No | No |
| Cases marked UI NOT IMPLEMENTED | 21 (TC-UI-035..055) | all flagged |

## Validators

| Validator | Result |
|-----------|--------|
| tc-completeness-validator | PASS after iteration 2. First pass finding: 34 UI rows had non-contract `execution_layer` values. Fixed by normalization |
| tc-step-quality-validator | PASS after iteration 2. First pass finding: 7 single-step UI cases. Fixed |
| br-coverage-validator (`pre-script`) | PASS on first scoring: 26 / 26 rules, 14 / 14 AC, 83 / 83 covered situations; 11 rows blocked documentation only |

## Iteration history

| Iteration | Phase | Result | Action |
|-----------|-------|--------|--------|
| 1 | 1 cases (69 added), 1b index, 1c validators | FAIL (8 findings: layer values on 34 rows counted as one finding, 7 single-step cases) | Refine from findings only |
| 2 | 1c re-validate | PASS | No further case changes |
| 2 | 2 coverage gate | PASS, first scoring | 26 / 26 rules |
| 2 | 2b package | Written, Pending Approval | Not approved by an agent |

Ceiling 3, used 2. Iteration 3 not needed.

## Blocked rules (documentation cases, owners)

| Case | Rule | DQ | Owner |
|------|------|----|-------|
| TC-BLK-001 | BR-003 match type and field | DQ-019 | Compliance Officer |
| TC-BLK-002 | FR-006 AI risk details | DQ-020 | AI Product Owner / Compliance Officer |
| TC-BLK-003 | amount sign, zero, size | DQ-API-04 | Architect / Compliance Officer |
| TC-BLK-004 | AI unavailable | DQ-API-02, G-11 | AI Product Owner |
| TC-BLK-005 | currency | DQ-014 | Compliance Officer |
| TC-BLK-006 | NL submission scope | DQ-016 | AI Product Owner |
| TC-BLK-007 | GuideStar key | DQ-017 | Architect / Compliance Officer |
| TC-BLK-008 | history visibility, retention | DQ-011 | Donor Operations Manager / Compliance Officer |
| TC-BLK-009 | NL edge behavior in UI | DQ-010 | AI Product Owner |
| TC-BLK-010 | Explain availability, storage | DQ-009 | AI Product Owner |
| TC-BLK-011 | concurrency on BR-004 | DQ-TC-01 (new) | Architect |
| TC-BLK-012 | UI non-401 failures, accessibility, logout | DQ-TC-02 (new), DQ-UI-01 | AI Product Owner / frontend-agent |
| TC-BLK-013 | unstated NFR targets | DQ-012, DQ-013 | Business Sponsor / Architect |

New Open DQs registered by this run: **DQ-TC-01** (must simultaneous submissions by one donor be serialized against the 500000 limit) and **DQ-TC-02** (UI behavior for 404, 409, 400 and 500 on Explain, extraction and history). They are not yet in the BRD; the BRD was not edited.

## Findings for implementation owners (not changed here)

| id | Finding | Owner |
|----|---------|-------|
| F-01 | Zero and negative amounts pass BR-001 and a negative amount lowers the BR-004 running total (from the implement-api review and `AnnualDonorLimitRule`/`AmountLimitRule` as read). No rule states the intended behavior, so no expected value was designed (TC-BLK-003) | Architect / Compliance Officer decide (DQ-API-04); backend-agent implements |
| F-02 | No `@Size` or digit limit on `organization`, `purpose`, `text`; oversize input is reported by the review as a 500 INTERNAL_ERROR instead of a 400 | backend-agent / api-agent |
| F-03 | `ApiExceptionHandler` has a catch-all `Exception` handler, so unsupported methods (for example PUT or DELETE on `/api/v1/grant-submissions/{id}`) probably return 500 INTERNAL_ERROR rather than 405. Not verified (nothing was run). TC-API-079 asserts only "not 2xx" | backend-agent / api-agent |
| F-04 | No per-donor lock on the BR-004 check-then-save (TC-BLK-011, DQ-TC-01) | Architect / backend-agent |
| F-05 | BRD file header still reads Draft while `decisions.md` records v0.4 Accepted (plan G-02) | User |
| F-06 | History returns every submission to any logged-in caller (DQ-011, TC-BLK-008) | Donor Operations Manager / Compliance Officer |
| F-07 | E2E cases depend on accumulated state: BR-004 totals persist across runs, so TC-UI-028, 030 and 059 need a fresh database or a per-run donor. Risk for `/run-tests` | test-agent / frontend-agent |
| F-08 | The stub AI returns High for every failed rule, so Rejected with Low is unreachable with the stub; the BRD leaves this open (DQ-020c). Any future Rejected + Low expectation needs a decision first | AI Product Owner |

## Not done

- No script written (JUnit, Vitest or Playwright), no suite run, no eval, no `/close-eval-gaps`.
- No manual UAT catalog.
- No test case for undecided behavior; those are TC-BLK documentation cases.
- No edit to the BRD, plan, `modules/api` or `modules/ui`.
- UI SP-10 and SP-11 are not implemented, so TC-UI-035..055 are design only.
- `docs/harness/**` was not written (only harness-updater writes it).

## Harness update needed (for harness-updater, phase-changing)

Record in `docs/harness/progress.md`: `/expand-test-coverage` S1 whole slice complete, 155 cases, coverage PASS (26 / 26), package Pending Approval, 21 UI cases design-only (SP-10, SP-11 not built), DQ-TC-01 and DQ-TC-02 opened, findings F-01..F-08. `decisions.md`: no row needed until a human approves the package or grants a waiver.

## Next command

Human sets `docs/quality/test-package-review.md` Approval to Approved. Then `/run-tests`. Because SP-10 and SP-11 UI are not built, consider `/implement-ui` for SP-10 and SP-11 first, or approve the package knowing TC-UI-035..055 will stay unexecuted.
