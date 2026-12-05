# Test package review — S1 whole slice (BRD v0.4, API SP-01..SP-08, UI SP-09..SP-11 design)

Human gate after `/expand-test-coverage` coverage PASS. Agents set **Pending Approval** only. Orchestrator **refuses** `/run-tests` until a human sets **Approved** (or a dated waiver exists in `docs/harness/decisions.md`).

| Field | Value |
|-------|-------|
| Scope | Whole BRD v0.4 slice: FR-001..FR-012, BR-001..BR-010, NFR-001..NFR-004, AC-001..AC-014. Plan `artifacts/sprints/S1-plan.md` |
| Date (package) | 2026-12-04 |
| Coverage gate | `docs/test-cases-br-coverage.md` |
| Coverage status | PASS |
| Coverage ratio | 26 / 26 rules (100%); 14 / 14 AC (100%); 83 / 83 covered situations. 11 matrix rows are open decisions documented as blocked cases and are not counted as covered |
| Cases | `docs/test-cases.md` (155 cases: API 80, UI 60, NFR 2, blocked 13) |
| Case index | index tables in `docs/test-cases.md` |
| Intake manifest | N/A (trusted artifacts only; intake scan skipped) |
| **Approval** | **Approved** |
| Approver | User (midhu.ms), instructed in session |
| Approval date | 2026-12-04 |

## Package checklist (agent-filled)

- [x] Coverage Status PASS
- [x] Completeness validator PASS (case bodies)
- [x] Step-quality validator PASS (case bodies)

## What the approver should know

- Nothing has been run. No script exists for any case added in this run. Cases are designs from the BRD, the OpenAPI contract and the Java sources.
- **UI SP-10 and SP-11 do not exist.** TC-UI-035..055 (21 cases) cover Explain Rejection, audit history and natural-language input as designs only. They cannot run until those screens are built. FR-011 has no case that can run today.
- TC-UI-056..060 target the existing SP-09 UI but their scripts are not written yet.
- 13 blocked cases (TC-BLK-001..013) record open decisions with owners. They assert nothing and must not be read as passing.
- E2E cases depend on database state: the annual limit accumulates across runs (see TC-UI-028, 030, and TC-UI-059, which needs a fresh database).
- Findings for the implementation owners are in `artifacts/audit/2026-12-04-expand-test-coverage-S1.md` (F-01..F-08).

## Step quality (replaces the separate metrics file)

| Check | Result | Gate |
|-------|--------|------|
| Denylist phrases | 0 | 0 |
| Cases with fewer than 2 concrete steps (non-blocked) | 0 (7 legacy UI cases fixed during Phase 1c) | 0 |
| Constraint negatives missing the sourced error code | 0 | 0 |
| Titles that are only Verify/Reject plus the rule name | 0 | 0 |
- [x] Untrusted intake clean or skipped (trusted-only): skipped, documented
- [x] Manual UAT catalog was not generated or refreshed

## Human notes

- 2026-12-04: Approved by the user (midhu.ms) in session, after the approver notes above were reported to them. Approved as designed: TC-UI-035..055 (SP-10/SP-11 UI, not built) stay unexecuted, the 13 blocked cases assert nothing, and findings F-01..F-08 are unfixed. Approval only releases `/run-tests`; it does not close those items.
