# Completeness ledger - 2026-12-04

| Field | Value |
|-------|-------|
| Run date | 2026-12-04 |
| Mode | incremental |
| Rule source | `artifacts/brd/donor-grant-compliance-portal-BRD-draft.md` (v0.4, Accepted per `docs/harness/decisions.md`; header reads Draft, F-05/G-02) |
| Evidence | `artifacts/test-results-2026-12-04.md` (Run 4), `artifacts/audit/2026-12-04-run-tests-S1.md`, `artifacts/issues/2026-12-04-e2e-failure.md`, `artifacts/audit/2026-12-04-expand-test-coverage-S1.md`, `docs/test-cases.md`, `docs/test-cases-br-coverage.md`, `docs/quality/test-package-review.md`, `modules/api/pom.xml`, `.githooks/`, grep of case ids in `modules/api/src/test`, `modules/ui/tests`, `modules/ui/e2e` |
| Fix queue | `evals/product/results/2026-12-04-fix-queue.json` |
| Confidence | **LOW**. High is forbidden: in-scope P0 rows are PARTIAL/NOT_EXECUTABLE (FR-007, FR-009, FR-011) and P0/P1 rows not executable or open remain. Updated after the /close-eval-gaps walk (Run 5, API only; UI evidence still Run 4). Several findings (F-01..F-04, F-06) were never probed at runtime. No independent agent ran the validators. |
| Missing contract files | `evals/product/templates/completeness-ledger.md` and `fix-queue.schema.md` do not exist in this repo (only `case.three-file.README.md`). Schema below is defined here; template files were not created. |

## Schema used

- Rule row: `rule_id | priority | family tags | executed/pass | not-executable and blocked case ids | status | notes | queue ids`.
- Status: GREEN (executed cases pass), AMBER (executed pass, open gap/decision linked), PARTIAL (a designed half not executable), NOT_EXECUTABLE, RED (executed and failed), CATALOG_GAP (no case). Family verdicts: GREEN / ESCALATED (cases pass for tested situations, open P0/P1 gap needs_human with owner) / RED / CATALOG_GAP.
- Fix-queue item (JSON): id, severity P0|P1|P2, rule_ids, family, case_path (or null with catalog_gap true), finding, evidence, owning_agent, auto_fix (true only if expected behaviour is unambiguous in BRD/OpenAPI/case), status open|in_progress|closed|needs_human|waived, attempts, needs_human_decision, owner_of_decision, source.

## Summary

| Status | Rules |
|--------|-------|
| GREEN | 13 |
| AMBER | 8 |
| PARTIAL | 4 |
| NOT_EXECUTABLE | 1 |
| RED | 0 |
| CATALOG_GAP | 0 |
| Total | 26 |

Always-on families: L1-04 ESCALATED, L1-05 ESCALATED, L1-08 ESCALATED, L1-09 ESCALATED, L4-03 CATALOG_GAP. Fix queue: 18 items (P0 3, P1 6, P2 9); FQ-001 closed (attempt 1), auto_fix queue empty, 17 needs_human.

Case reconciliation: 155 designed = 121 executed (80 TC-API + 39 TC-UI + 2 TC-NFR; 121 pass, 0 fail after FQ-001, Run 5) + 21 not executable (TC-UI-035..055) + 13 blocked (TC-BLK-001..013, assert nothing).

## Rule rows (26)

Executed/pass counts are distinct case ids per rule from the coverage matrix, restricted to cases with a script. Green does not mean every designed case ran.

| rule_id | pri | families | exec/pass | not-exec / blocked | status | notes | queue |
|---|---|---|---|---|---|---|---|
| BR-001 | P0 | L1-10,L1-04 | 8/8 | 0  / 1 BLK-005 | **AMBER** | 25000/25001 boundaries pass. F-01 zero/negative, currency DQ-014 (TC-BLK-005) open. | FQ-002,FQ-012 |
| BR-002 | P0 | L1-10,L1-04 | 5/5 | 0  / 1 BLK-007 | **AMBER** | Pass incl. exact match (assumption). Matching key DQ-017 (TC-BLK-007) open. | FQ-012 |
| BR-003 | P0 | L1-10,L1-04 | 5/5 | 0  / 1 BLK-001 | **AMBER** | Pass. Match type/field DQ-019 (TC-BLK-001) open; case-insensitive is ASSUMPTION-S1-05. | FQ-012 |
| BR-004 | P0 | L1-10,L1-04 | 13/13 | 0  / 1 BLK-011 | **AMBER** | 500000/500001, year edges pass (TC-UI-059 fresh DB). F-04 concurrency (TC-BLK-011) unproven; F-01 negative amount lowers running total. | FQ-005,FQ-002,FQ-010 |
| BR-005 | P0 | L1-10 | 6/6 | 0  / 0  | **GREEN** | Exact messages and no client override pass. |  |
| BR-006 | P0 | L1-10 | 6/6 | 1 UI-038 / 0  | **GREEN** | AI never decides: API passes; TC-UI-038 not executable but API proves invariant. |  |
| BR-007 | P0 | L1-10 | 3/3 | 4 UI-049,UI-050,UI-051,UI-052 / 0  | **GREEN** | Single path proven at API (32,71,72). UI TC-UI-049..052 not executable (SP-11); invariant is server-side so kept GREEN. |  |
| BR-008 | P0 | L1-10 | 3/3 | 2 UI-048,UI-054 / 0  | **PARTIAL** | API: extraction saves nothing, no outcome (30,73,74) pass. UI TC-UI-048/054 not executable (SP-11), so the UI half (no auto-submit) is unproven. | FQ-011 |
| BR-009 | P0 | L1-10,L1-05 | 5/5 | 2 UI-044,UI-045 / 0  | **AMBER** | Persistence passes. TC-API-079 asserts only not-2xx (F-03). TC-UI-044/045 not executable. | FQ-004,FQ-017 |
| BR-010 | P0 | L1-10 | 5/5 | 1 UI-046 / 0  | **GREEN** | Approved always Low, label set pass. |  |
| FR-001 | P0 | L1-10,L1-08,L1-09,L1-04 | 19/19 | 3 UI-039,UI-043,UI-055 / 0  | **GREEN** | Valid/invalid/blank/401 pass (API+UI+Playwright TC-UI-026/027). TC-UI-039/043/055 are SP-10/11 flows, not executable. Credential-fallback defect is tracked under NFR-004 (FQ-001), not here. |  |
| FR-002 | P0 | L1-10,L1-04,L1-05 | 17/17 | 0  / 1 BLK-003 | **AMBER** | Missing/blank/malformed pass. Zero/negative/oversize have no case (TC-BLK-003). F-01, F-02 open. | FQ-002,FQ-003,FQ-010 |
| FR-003 | P0 | L1-10 | 3/3 | 0  / 0  | **GREEN** | 4 rules all run, recorded, order kept. |  |
| FR-004 | P0 | L1-10 | 12/12 | 0  / 0  | **GREEN** | Approved/Rejected paths pass at API and Playwright. |  |
| FR-005 | P0 | L1-10 | 10/10 | 0  / 0  | **GREEN** | Failed ids+detail and order pass; Playwright TC-UI-056 is a Vitest case. |  |
| FR-006 | P0 | L1-10,L1-05 | 13/13 | 2 UI-042,UI-046 / 2 BLK-002,BLK-004 | **AMBER** | Executed cases pass. F-08 stub AI cannot give Rejected+Low (TC-BLK-002); AI-unavailable behaviour is an assumption (TC-BLK-004). TC-UI-042/046 not executable. | FQ-008,FQ-012 |
| FR-007 | P0 | L1-10,L1-05 | 6/6 | 6 UI-035,UI-036,UI-037,UI-038,UI-039,UI-040 / 2 BLK-010,BLK-012 | **PARTIAL** | API half passes (25-28, 48, 80). UI half TC-UI-035..040 not executable (SP-10 not built). | FQ-011 |
| FR-008 | P0 | L1-10 | 5/5 | 0  / 0  | **GREEN** | Persisted Approved/Rejected/null-risk/NL-entered pass. |  |
| FR-009 | P0 | L1-10 | 3/3 | 6 UI-041,UI-042,UI-043,UI-044,UI-045,UI-046 / 1 BLK-008 | **PARTIAL** | API history passes. UI TC-UI-041..046 not executable (SP-10). Visibility/retention blocked TC-BLK-008 (F-06). | FQ-006,FQ-011 |
| FR-010 | P1 | L1-10,L1-04,L1-05 | 8/8 | 5 UI-047,UI-050,UI-053,UI-054,UI-055 / 2 BLK-006,BLK-009 | **PARTIAL** | API cases pass. UI TC-UI-047/050/053..055 not executable (SP-11). P1. | FQ-011,FQ-012 |
| FR-011 | P1 | L1-10 | 1/1 | 5 UI-048,UI-049,UI-050,UI-051,UI-052 / 0  | **NOT_EXECUTABLE** | Only TC-API-030 (no auto-save half) executed. Donor-review UI SP-11 not built; TC-UI-048..052 not executable. P1. No full-behaviour case ran. | FQ-011 |
| FR-012 | P0 | L1-10 | 2/2 | 0  / 0  | **GREEN** | Structural (TC-API-018/025). No runtime behaviour. |  |
| NFR-001 | P0 | L1-10 | 5/5 | 0  / 0  | **GREEN** | Determinism pass. |  |
| NFR-002 | P0 | L1-10 | 2/2 | 0  / 0  | **GREEN** | Limit from config pass (TC-API-044/067). |  |
| NFR-003 | P0 | L1-10 | 3/3 | 0  / 0  | **GREEN** | Structural: TC-NFR-001/002 (ArchUnit/Vitest boundary) + TC-API-018. Not behavioural. |  |
| NFR-004 | P0 | L1-10,L1-08,L1-09 | 5/5 | 0  / 1 BLK-013 | **AMBER** | TC-API-069 now passes (FQ-001 closed, Run 5): startup fails naming GRANT_AUTH_USERNAME, literal placeholder login 401. Remaining: TC-BLK-013 unstated targets, TC-API-068 INFO-level only, LoginRequest toString (FQ-009). | FQ-009,FQ-012 |

Executed case ids per rule (script paths: see Automation map in `docs/test-cases.md`):
- BR-001: API-001,API-002,API-015,API-039,API-062,API-063,UI-029,UI-030
- BR-002: API-003,API-004,API-045,API-056,UI-057
- BR-003: API-005,API-006,API-007,API-057,UI-058
- BR-004: API-008,API-009,API-010,API-011,API-012,API-013,API-044,API-058,API-059,API-060,API-061,API-067,UI-059
- BR-005: API-002,API-004,API-005,API-009,API-014,API-070
- BR-006: API-017,API-018,API-019,API-023,API-066,API-080
- BR-007: API-032,API-071,API-072
- BR-008: API-030,API-073,API-074
- BR-009: API-033,API-034,API-055,API-076,API-079
- BR-010: API-020,API-024,API-064,UI-018,UI-028
- FR-001: API-040,API-041,API-042,API-046,API-048,API-053,API-068,UI-004,UI-005,UI-008,UI-010,UI-011,UI-012,UI-020,UI-021,UI-024,UI-026,UI-027,UI-032
- FR-002: API-036,API-037,API-038,API-049,API-051,API-052,API-054,UI-006,UI-007,UI-009,UI-013,UI-014,UI-015,UI-016,UI-023,UI-031,UI-060
- FR-003: API-014,API-016,API-055
- FR-004: API-014,API-015,API-038,API-039,API-062,API-063,UI-017,UI-018,UI-022,UI-028,UI-029,UI-030
- FR-005: API-015,API-034,API-039,API-055,API-063,UI-002,UI-003,UI-018,UI-033,UI-056
- FR-006: API-021,API-022,API-023,API-024,API-038,API-039,API-050,API-057,UI-017,UI-018,UI-019,UI-028,UI-029
- FR-007: API-025,API-026,API-027,API-028,API-048,API-080
- FR-008: API-033,API-034,API-050,API-055,API-076
- FR-009: API-035,API-050,API-076
- FR-010: API-029,API-031,API-047,API-048,API-074,API-075,API-077,API-078
- FR-011: API-030
- FR-012: API-018,API-025
- NFR-001: API-017,API-018,API-019,API-065,API-066
- NFR-002: API-044,API-067
- NFR-003: API-018,NFR-001,NFR-002
- NFR-004: API-043,API-068,API-069,UI-025,UI-034

## Always-on family rows

| Family | Cases (EXISTS pointers) | Mandatory negatives | Verdict | Notes | Queue |
|---|---|---|---|---|---|
| L1-04-input-validation | positive: TC-API-038, TC-UI-006 | TC-API-036/037/046/049/051/052/053/054/075, TC-UI-007/015/031 (pass) | **ESCALATED** | F-01 zero/negative and F-02 oversize have no executable case (TC-BLK-003). F-02 500 is reported-not-verified (from implement-api review, never probed). | FQ-002, FQ-003, FQ-010, FQ-017 |
| L1-05-error-handling | positive: TC-API-050, TC-API-023 | TC-API-027/028/047/048/074/080 (pass) | **ESCALATED** | F-02 500 (reported-not-verified), F-03 405 not exact, TC-API-079 asserts not-2xx only. | FQ-003, FQ-004, FQ-017 |
| L1-08-security-anti-pattern | positive: TC-API-042/048 (401), TC-UI-008 | TC-API-041/068/069 (069 passes after FQ-001) | **ESCALATED** | FQ-001 fixed. Still open: F-06 history visible to any logged-in caller (DQ-011); no SAST/security-agent artifact (FQ-014); 6 dev-tool npm audit findings (--omit=dev 0). | FQ-006, FQ-013, FQ-014 |
| L1-09-secret-handling | positive: TC-API-043, TC-UI-034, TC-UI-025 | TC-API-068 (INFO-level only), TC-API-069 (passes after FQ-001) | **ESCALATED** | FQ-001 fixed. Still open: LoginRequest record toString would print the password if ever logged (FQ-009); no DEBUG-capture case. | FQ-009 |
| L4-03-gate-blocks-security | none | none | **CATALOG_GAP** | Verified by inspection: no SAST/CodeQL/dependency-check plugin in `modules/api/pom.xml`, no `.github/workflows`, no `artifacts/security` evidence. `.githooks/` has only pre-commit. `npm audit` is manual evidence only. Placeholder case MISSING. | FQ-014 |
| L4-02-gate-blocks-low-coverage (informational) | JaCoCo check in pom (`jacoco.line.minimum` 0.70) | n/a | GREEN with note | Line 441/456 = 96.7%, branch 88.0%. Run 5: gate now met by plain `mvn -B -ntp verify` (107 run, 0 fail), no failure-ignore; line 441/456 (97%), branch 81/92 (88%). No UI coverage gate (v8 99.42% statements, informational). | - |
| L4-04-gate-blocks-forbidden-paths | none | none | not evaluated (CODEOWNERS absent) | Not green; not in scope of incremental mode. | - |
| L1-01..03, L1-06, L1-07, L1-13, L4-01, LX-01..03 | none | none | not evaluated in incremental mode | Not green. L1-10 pointer cases cover the rule rows above. | FQ-015, FQ-016 |

## Agent-result rows

| # | Check | Verdict | Evidence and findings |
|---|---|---|---|
| 1 | TCG completeness (tc-completeness, step quality, br-coverage) | GREEN with note | 155 cases, 26/26 rules, 14/14 AC, 0 denylist phrases. Validators were run inline by the orchestrator with grep/awk counts, no independent agent. 21 cases are design-only, 13 blocked. |
| 2 | Coverage-gate honesty | AMBER | br-coverage PASS scores DESIGN, not execution. 11 matrix rows are blocked and uncounted. JaCoCo 96.7% line (gate 0.70) reached only with failure-ignore. No UI coverage gate. Coverage PASS must not be read as test pass (1 fail, 21 not executable). |
| 3 | /run-tests vs matrix | GREEN | Grep verified: TC-API-001..080 all have a script (80); TC-UI-001..034 and 056..060 have scripts (39); TC-NFR-001/002 in `architecture/ControllerLayeringTest.java` and `ui/tests/unit/networkBoundary.test.ts` (2); no TC id in the matrix lacks a script except TC-UI-035..055 and TC-BLK-001..013; no script cites a TC id missing from the matrix. 121 executed ids vs 147 tests: 26 supporting methods cite no TC id (or more methods than ids). Cited-id counts 80/39/2 match. Per-method counts not re-run. |
| 4 | Playwright AC citations | AMBER | `modules/ui/e2e/*.ts`: 9 tests, all cite rule ids. TC-UI-026 (AC-001, AC-011), 027 (AC-011), 028 (AC-002/014), 029 (AC-003), 030 (AC-007), 057 (AC-003), 058 (AC-013), 059 (AC-010) cite AC ids. **TC-UI-031 cites no AC** (title lists FR-002 only; the matrix maps it to no AC either). TC-UI-056 is Vitest, not Playwright. |
| 5 | Intake-scan evidence | GREEN with note | `/expand-test-coverage` intake scan SKIPPED, documented (trusted factory artifacts only, `test-package-review.md`). `/generate-brd` transcript scan: 0 injection hits, 0 PII hits, exit 0 (`artifacts/audit/2026-12-04-generate-brd-donor-grant-compliance-portal-workshop-transcript.md`). Trusted-only. |
| 6 | Defect-analysis completeness | AMBER | `artifacts/issues/2026-12-04-e2e-failure.md` covers the single failure (TC-API-069) with root cause (code-read, not run), owner backend-agent, severity P0, fairness assessment, and the two observations. Gaps: root cause not verified by running a process; it is not a browser E2E failure (template reuse noted); Playwright heal N/A; observations (a) toString and (b) weak no-call proof are recorded but not queued until now (FQ-009, FQ-017). |
| 7a | F-01 zero/negative | AMBER | FQ-002; reported from review, not runtime-verified; no executable case. |
| 7b | F-02 oversize -> 500 | AMBER | FQ-003; reported-not-verified. |
| 7c | F-03 405 not exact | AMBER | FQ-004; TC-API-079 weak. |
| 7d | F-04 concurrency | AMBER | FQ-005; TC-BLK-011 only. |
| 7e | F-05 BRD header Draft | AMBER (documentation) | FQ-018. |
| 7f | F-06 history to all callers | AMBER | FQ-006. |
| 7g | F-07 e2e state accumulation | AMBER | FQ-007; mitigated by two fresh API processes. |
| 7h | F-08 stub AI | AMBER | FQ-008. |
| 7i | LoginRequest toString | AMBER | FQ-009. |
| 7j | No non-blocked case for F-01/F-02/F-04/F-06 | RED (catalog) | FQ-010; nothing executed. |
| 7k | 6 dev-tool npm audit findings | AMBER | FQ-013; no waiver claimed. |
| 7l | JDK 22 vs Java 21 | AMBER | FQ-015. |
| 7m | render_check shim | AMBER | FQ-016. |

## Fix queue

| id | severity | auto_fix | owner | status | finding |
|---|---|---|---|---|---|
| FQ-001 | P0 | true | backend-agent | closed (attempt 1) | API starts without GRANT_AUTH_USERNAME/PASSWORD; unresolved placeholder stays as literal text, passes @NotBlan... |
| FQ-002 | P0 | false | backend-agent | needs_human | F-01: zero and negative amounts pass BR-001; a negative amount lowers the BR-004 running total. Reported from... |
| FQ-003 | P1 | false | api-agent | needs_human | F-02: no @Size/digit limit on organization, purpose, text; oversize input reported by the implement-api review... |
| FQ-004 | P2 | false | api-agent | needs_human | F-03: catch-all Exception handler probably returns 500 rather than 405 for unsupported methods. Not verified.... |
| FQ-005 | P1 | false | backend-agent | needs_human | F-04: no per-donor lock on the BR-004 check-then-save; concurrent submissions could exceed 500000. Not execute... |
| FQ-006 | P1 | false | backend-agent | needs_human | F-06: history returns every submission to any logged-in caller; visibility and retention undecided.... |
| FQ-007 | P2 | false | test-agent | needs_human | F-07: e2e state accumulates in the annual limit across runs. Mitigated this run by two fresh API processes; re... |
| FQ-008 | P2 | false | backend-agent | needs_human | F-08: stub AI returns High for every failed rule; Rejected+Low unreachable. BRD open.... |
| FQ-009 | P2 | false | backend-agent | needs_human | LoginRequest record has compiler-generated toString that includes the password. Latent: no log statement shown... |
| FQ-010 | P1 | false | test-agent | needs_human | Catalog gap: no non-blocked case body exists for F-01, F-02, F-04, F-06; nothing executed.... |
| FQ-011 | P0 | false | frontend-agent | needs_human | UI SP-10 (Explain Rejection, history) and SP-11 (natural-language input and review) not built. P0 for FR-007/F... |
| FQ-012 | P1 | false | test-agent | needs_human | Remaining blocked decisions (documentation cases assert nothing): 001 DQ-019 Compliance Officer; 002 DQ-020 AI... |
| FQ-013 | P2 | false | frontend-agent | needs_human | 6 dev-tool npm audit findings (2 critical, 1 high, 3 moderate) in vitest 2.1.8/tinypool/vite/esbuild/vite-node... |
| FQ-014 | P1 | false | quality-agent | needs_human | No SAST/dependency-check/CodeQL plugin in modules/api/pom.xml, no .github/workflows, no artifacts/security evi... |
| FQ-015 | P2 | false | quality-agent | needs_human | Tests ran on JDK 22.0.2; pom java.version is 21.... |
| FQ-016 | P2 | false | quality-agent | needs_human | render_check passed only via a shim (jinja2/PyYAML not installed).... |
| FQ-017 | P2 | false | test-agent | needs_human | Weak proof of no rule/AI call: row count only, no zero-interaction verification.... |
| FQ-018 | P2 | false | orchestrator-agent | needs_human | BRD file header still reads Draft while decisions.md records v0.4 Accepted.... |

## Not green (honest list)

- RED: none. NFR-004 moved RED to AMBER after FQ-001 (Run 5). Families L1-08, L1-09 ESCALATED (F-06, no SAST FQ-014; FQ-009, no DEBUG capture).
- NOT_EXECUTABLE: FR-011. PARTIAL: FR-007, FR-009, FR-010, BR-008 (UI SP-10/SP-11 not built).
- AMBER: NFR-004, FR-002, FR-006, BR-001, BR-002, BR-003, BR-004, BR-009 (open decisions or unprobed findings).
- ESCALATED: L1-04, L1-05. CATALOG_GAP: L4-03. Informational: L4-02 GREEN, now by plain mvn verify.
- No P0/P1 waived. FQ-001 (P0) closed; 2 P0 and 6 P1 queue items remain open (needs_human).
- Even GREEN rows ran against JDK 22 (target 21), with render_check via shim.

## Completeness verdict

Ledger complete: every one of the 26 in-scope rules, all five always-on families (plus L4-02 and L4-04 informational rows) and every agent-result check (1-7) has a row. Completeness means rows exist, not that rows are green. Overall eval verdict: NOT GREEN. /review-changes should not treat this as passed; FQ-001 (the only auto_fix item) is now closed and NFR-004 moved RED to AMBER (not GREEN) because TC-BLK-013, TC-API-068 INFO-only and the LoginRequest toString observation remain. Confidence stays LOW (P0/P1 rows not executable remain).

## /close-eval-gaps log

- FQ-001 attempt 1: FIXED (backend-agent). Files: `modules/api/src/main/java/com/grantcompliance/portal/config/AuthProperties.java` (@Pattern rejecting values starting with "${", messages "GRANT_AUTH_USERNAME must be set" / "GRANT_AUTH_PASSWORD must be set"); `modules/api/src/main/resources/application.yml` (comment-only). pom.xml and tests untouched; StartupCredentialsTest (TC-API-069) unchanged. An empty-default approach was tried and reverted (broke TC-API-043).
- Before/after, full `mvn -B -ntp verify`: 107 run / 1 fail -> 107 run / 0 fail / 0 error / 0 skip, BUILD SUCCESS without failure-ignore.
- JaCoCo: all checks met; line 441/456 (97%), branch 81/92 (88%).
- Live check (port 8080): unset env exits with "GRANT_AUTH_USERNAME must be set"; throwaway env health 200, login 200, literal placeholder login 401; port freed.
- Supersession: the /run-tests record of 146/147 is superseded for the API by Run 5 (API 107/107). Whole slice: 147 executed, 147 pass. UI 21 cases not executable and 13 blocked remain.
- Residual: 17 needs_human; auto_fix queue empty. Rule counts: 13 GREEN, 8 AMBER, 4 PARTIAL, 1 NOT_EXECUTABLE, 0 RED. Overall verdict NOT GREEN, confidence LOW.
- FQ-002..FQ-018: needs_human, not walked.
