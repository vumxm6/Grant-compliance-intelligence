# Test-case BR Coverage — S1 whole slice (BRD v0.4: FR-001..FR-012, BR-001..BR-010, NFR-001..NFR-004, AC-001..AC-014)

> Validates `docs/test-cases.md` against `evals.rule_source` (BRD v0.4). **PASS required before scripts or execution.** Written only by the br-coverage-validator role (run inline by quality-agent in the `/expand-test-coverage` run of 2026-12-04; implementers did not write this file). It scores **design**, not execution: nothing has been run and no script exists for any case added in the expand run.

| Field | Value |
|-------|-------|
| **Scope** | Whole BRD v0.4 slice. API SP-01..SP-08, UI SP-09 (implemented), UI SP-10 and SP-11 (designed, **not implemented**) |
| **Rule source** | `artifacts/brd/donor-grant-compliance-portal-BRD-draft.md` (v0.4; Accepted per `docs/harness/decisions.md` row 2026-12-04, file header still reads Draft, plan gap G-02) |
| **Cases file** | `docs/test-cases.md` (155 cases: TC-API-001..080, TC-UI-001..060, TC-NFR-001..002, TC-BLK-001..013) |
| **Matrix file** | index tables in `docs/test-cases.md` |
| **Scorer** | br-coverage-validator (`pre-script`) |
| **Date** | 2026-12-04 |
| **Iteration** | 1 of 3 for this run (expand run iteration 1 met the gate; the earlier API and SP-09 UI scorings are superseded by this section) |
| **Status (overall)** | **PASS** |
| **Coverage ratio (rules)** | 26 / 26 rules (FR 12, BR 10, NFR 4) have at least one designed case (100%). P0: 24 / 24. P1: 2 / 2 (FR-010, FR-011) |
| **Coverage ratio (AC)** | 14 / 14 acceptance criteria have designed cases (100%) |
| **Coverage ratio (situations)** | 83 / 83 distinct covered situations in the matrix below have a designed case (100%). 11 further matrix rows are open decisions recorded as `blocked` documentation cases (TC-BLK-001..013) and are not counted as covered |
| **Executable now vs design only** | 25 / 26 rules have at least one case that targets code that exists today (API, or the SP-09 UI). FR-011 is designed only (UI SP-11 not implemented); FR-007, FR-009, FR-010 have API cases that can run now and UI cases that cannot (SP-10, SP-11) |
| **Rules covered only by `blocked` cases** | None. The unstated NFR-004 targets (response time, availability, retention) are `blocked` only (TC-BLK-013); the credential half of NFR-004 is covered by designed cases |
| **Human gate** | Coverage PASS does not approve the package. `docs/quality/test-package-review.md` is **Pending Approval**. `/run-tests` stays refused until a human sets Approved |

## Coverage rules

- Every distinct situation named by an in-scope FR/BR has its own case_id or an explicit blocked or gap row. A missing case is a gap. Silence is FAIL.
- P0/P1 gaps cannot be waived by test-agent.
- Blocked rows are documentation: they record the owner and the open question and are never counted as coverage.
- FAIL: expand `docs/test-cases.md`, re-score. No `test-package-review.md`, no scripts, no `/run-tests`.

## Rule classification (before negatives were authored)

| BR | Type (per `br-tc-taxonomy.md`) | Negatives and boundaries authored from |
|----|--------------------------------|----------------------------------------|
| BR-001 | Constraint, limit 25000 inclusive | 25000 passes, 25001 and 25000.01 fail, code BR-001 + exact detail |
| BR-002 | Constraint, set membership | listed passes, unlisted fails, exact-match (assumption), code BR-002 |
| BR-003 | Constraint, keyword | keyword fails, non-keyword passes; match type blocked (DQ-019), code BR-003 |
| BR-004 | Constraint, limit 500000 inclusive, calendar year, Approved only | 500000 passes, 500001 fails, Rejected not counted, other donor, previous and next year, first and last day, configurable, code BR-004 |
| BR-005 | Guideline (fixed rules, exact text) | positive plus client cannot override outcome |
| BR-006 | Invariant (AI never decides) | AI varies, AI fails, package independence, client-sent outcome ignored |
| BR-007 | Invariant (single path) | extracted and manual give identical results, including failing values |
| BR-008 | Invariant (no auto-submit) | extraction saves nothing (success and 503), response has no outcome, UI sends no submit |
| BR-009 | Invariant (audit every submission) | persisted Approved and Rejected, NL-entered, immutability gate, invalid input not stored |
| BR-010 | Invariant (Approved always Low, Low or High only) | AI would say High, AI unavailable, label set |

## Coverage matrix: rules and situations

| rule_id | situation | priority | case_ids | status | notes |
|---------|-----------|----------|----------|--------|-------|
| FR-001 | Valid login succeeds | P0 | TC-API-040; TC-UI-004, 010, 011, 020, 026 | covered | |
| FR-001 | Wrong credential fails (401) | P0 | TC-API-041, 068; TC-UI-005, 012, 021, 027 | covered | |
| FR-001 | Blank username or password (400) | P0 | TC-API-046, 053 | covered | |
| FR-001 | Protected call without or with bad token (401), UI returns to login | P0 | TC-API-042, 048; TC-UI-008, 024, 039, 043, 055 | covered | ASSUMPTION-UI-03 |
| FR-001 | Must log in before using the portal | P0 | TC-UI-032 | covered | |
| FR-002 | Form captures amount, organization, purpose; submits typed values | P0 | TC-API-038; TC-UI-006, 013, 014 | covered | |
| FR-002 | Missing organization, blank organization | P0 | TC-API-036, 052; TC-UI-031 | covered | |
| FR-002 | Missing amount | P0 | TC-API-037; TC-UI-015 | covered | |
| FR-002 | Missing or blank purpose | P0 | TC-API-051 | covered | |
| FR-002 | Malformed body, non-numeric amount | P0 | TC-API-049, 054; TC-UI-007 | covered | |
| FR-002 | Server error or network failure in the UI | P0 | TC-UI-009, 016, 023, 060 | covered | |
| FR-002 | Zero, negative, oversize values | P0 | TC-BLK-003 | blocked (documentation) | DQ-API-04; BRD and OAS state no rule |
| FR-003 | Every rule runs and has a recorded result | P0 | TC-API-014, 016 | covered | |
| FR-003 | All four rules fail together, order preserved | P0 | TC-API-055 | covered | |
| FR-004 | Valid request is Approved | P0 | TC-API-014, 038, 062; TC-UI-018, 028, 030 | covered | |
| FR-004 | Invalid request is Rejected | P0 | TC-API-015, 039, 063; TC-UI-017, 022, 029 | covered | |
| FR-005 | Failed rule id and detail returned | P0 | TC-API-015, 034, 039, 063 | covered | |
| FR-005 | Several failed rules in order | P0 | TC-API-055; TC-UI-002, 033, 056 | covered | |
| FR-005 | None failed gives empty list | P0 | TC-UI-003, 018 | covered | |
| FR-006 | Valid grant Low, invalid grant High | P0 | TC-API-021, 038, 039; TC-UI-017, 018, 028, 029 | covered | |
| FR-006 | Keyword hit gives High without AI | P0 | TC-API-022, 057 | covered | ASSUMPTION-API-06 |
| FR-006 | AI unavailable: risk absent, outcome kept | P0 | TC-API-023, 050; TC-UI-019, 042 | covered | DQ-API-02 |
| FR-006 | Risk label set only Low or High | P0 | TC-API-024; TC-UI-019, 046 | covered | |
| FR-006 | AI reasoning details, Rejected with Low | P0 | TC-BLK-002 | blocked (documentation) | DQ-020 |
| FR-006 | AI-unavailable behavior (risk absent, 503) is an assumption, not a decision | P0 | TC-BLK-004 | blocked (documentation) | DQ-API-02, plan G-11 |
| FR-007 | Explanation names every failed rule id | P0 | TC-API-025; TC-UI-037, 040 | covered | |
| FR-007 | Not Rejected gives 409 NOT_REJECTED; UI offers button only on Rejected | P0 | TC-API-026; TC-UI-035, 036 | covered | DQ-009 assumption |
| FR-007 | Unknown id gives 404 NOT_FOUND | P0 | TC-API-027 | covered | |
| FR-007 | AI unavailable gives 503, outcome unchanged | P0 | TC-API-028, 080; TC-UI-038 | covered | |
| FR-007 | No token gives 401, UI returns to login | P0 | TC-API-048; TC-UI-039 | covered | |
| FR-007 | Storage, display timing, UI messages for 404/409/500 | P0 | TC-BLK-010, 012 | blocked (documentation) | DQ-009, DQ-TC-02 |
| FR-008 | Approved and Rejected submissions persisted | P0 | TC-API-033, 034, 055 | covered | |
| FR-008 | Rejected with AI unavailable persisted with null risk | P0 | TC-API-050 | covered | |
| FR-008 | NL-entered submission persisted | P0 | TC-API-076 | covered | |
| FR-009 | History shows outcome, risk, failed rules (API) | P0 | TC-API-035, 050, 076 | covered | |
| FR-009 | History view in the UI, rows, null risk, 401 | P0 | TC-UI-041, 042, 043, 044, 045, 046 | covered (design; UI not implemented, SP-10) | |
| FR-009 | Visibility, retention | P0 | TC-BLK-008 | blocked (documentation) | DQ-011 |
| FR-010 | Example sentence extracts three fields | P1 | TC-API-029; TC-UI-047, 050 | covered | UI part not implemented (SP-11) |
| FR-010 | Missing or unextractable parts are null with 200 | P1 | TC-API-031, 077, 078; TC-UI-053 | covered | DQ-010 assumption |
| FR-010 | Blank text gives 400 | P1 | TC-API-075 | covered | |
| FR-010 | AI unavailable gives 503; no token gives 401 | P1 | TC-API-047, 048, 074; TC-UI-054, 055 | covered | |
| FR-010 | Ambiguous text, editable fields, scope | P1 | TC-BLK-006, 009 | blocked (documentation) | DQ-016, DQ-010 |
| FR-011 | Nothing auto-submitted after auto-population | P1 | TC-UI-048; TC-API-030 | covered (design; UI not implemented, SP-11) | No case is executable until SP-11 exists |
| FR-011 | Donor reviews then submits; same validation | P1 | TC-UI-049, 050, 051, 052 | covered (design; UI not implemented, SP-11) | |
| FR-012 | Validation first, explanation consumes its output | P0 | TC-API-018, 025 | covered (structural) | Delivery constraint; no runtime behavior to add |
| BR-001 | 25000 passes (unit and POST) | P0 | TC-API-001, 062; TC-UI-030 | covered | |
| BR-001 | Above 25000 fails with code BR-001 and exact detail | P0 | TC-API-002, 015, 039, 063; TC-UI-029 | covered | |
| BR-001 | Currency | P0 | TC-BLK-005 | blocked (documentation) | DQ-014 |
| BR-002 | Listed organization passes | P0 | TC-API-003 | covered | ASSUMPTION-S1-04 |
| BR-002 | Unlisted organization fails with code BR-002 | P0 | TC-API-004, 056; TC-UI-057 | covered | |
| BR-002 | Match is exact | P0 | TC-API-045 | covered | ASSUMPTION-API-10 |
| BR-002 | Matching key, seed data | P0 | TC-BLK-007 | blocked (documentation) | DQ-017 |
| BR-003 | Purpose with Politics fails with code BR-003 | P0 | TC-API-005, 057; TC-UI-058 | covered | |
| BR-003 | Non-keyword purpose passes | P0 | TC-API-007 | covered | |
| BR-003 | Lower case or inside a word | P0 | TC-API-006 | covered (assumption) | ASSUMPTION-S1-05 |
| BR-003 | Match type and field | P0 | TC-BLK-001 | blocked (documentation) | DQ-019 |
| BR-004 | Total exactly 500000 passes (unit and end to end) | P0 | TC-API-008, 059 | covered | |
| BR-004 | Total 500001 fails with code BR-004 | P0 | TC-API-009, 058; TC-UI-059 | covered | |
| BR-004 | No prior grants passes | P0 | TC-API-010 | covered | |
| BR-004 | Rejected grants not counted | P0 | TC-API-011 | covered | |
| BR-004 | Other donor not counted | P0 | TC-API-013 | covered | |
| BR-004 | Previous year not counted, 2026-01-01 counts, next January 1 not counted | P0 | TC-API-012, 060, 061 | covered | ASSUMPTION-001 |
| BR-004 | Limit configurable, default 500000 | P0 | TC-API-044, 067 | covered | |
| BR-004 | Concurrent submissions by one donor | P0 | TC-BLK-011 | blocked (documentation) | DQ-TC-01 (new) |
| BR-005 | Rules enforced exactly as written (exact messages) | P0 | TC-API-014, 002, 004, 005, 009 | covered | |
| BR-005 | Request cannot override outcome or risk | P0 | TC-API-070 | covered | |
| BR-006 | Outcome independent of AI output, AI failure | P0 | TC-API-017, 019, 023, 066, 080; TC-UI-038 | covered | |
| BR-006 | Validation package has no AI dependency | P0 | TC-API-018 | covered | |
| BR-007 | Extracted and manual values give identical results | P0 | TC-API-032; TC-UI-049, 050 | covered | |
| BR-007 | Extracted values that violate rules are rejected | P0 | TC-API-071, 072; TC-UI-051, 052 | covered | |
| BR-008 | Extraction saves nothing | P0 | TC-API-030, 074; TC-UI-048, 054 | covered | |
| BR-008 | Extraction response has no outcome or id | P0 | TC-API-073 | covered | |
| BR-009 | Every submission recorded with outcome and rules applied | P0 | TC-API-033, 034, 055, 076; TC-UI-044, 045 | covered | |
| BR-009 | Record cannot be changed or deleted | P0 | TC-API-079 | covered | Status code not asserted (finding F-03) |
| BR-010 | Approved is Low even if AI says High | P0 | TC-API-020; TC-UI-018, 028 | covered | |
| BR-010 | Approved is Low when AI is unavailable | P0 | TC-API-064 | covered | |
| BR-010 | Only Low or High | P0 | TC-API-024; TC-UI-046 | covered | |
| NFR-001 | Same input gives the same outcome | P0 | TC-API-017, 065 | covered | |
| NFR-001 | Outcome independent of a model | P0 | TC-API-018, 019, 066 | covered | |
| NFR-002 | Annual limit comes from configuration | P0 | TC-API-044, 067 | covered | |
| NFR-003 | Layered flow | P0 | TC-API-018; TC-NFR-001, 002 | covered (structural) | Architecture constraint, no runtime behavior |
| NFR-004 | No default or hard-coded credential | P0 | TC-API-043, 069; TC-UI-034 | covered | |
| NFR-004 | Token and password never rendered, logged or stored | P0 | TC-API-068; TC-UI-025 | covered | |
| NFR-004 | Response time, availability, data protection, retention | P0 | TC-BLK-013 | blocked (documentation) | BRD states none; DQ-012, DQ-013 |

### Acceptance criteria

| AC | case_ids | status |
|----|----------|--------|
| AC-001 | TC-API-040; TC-UI-004, 010, 011, 020, 026, 032 | covered |
| AC-002 | TC-API-003, 007, 014, 038; TC-UI-003, 006, 014, 018, 022, 028 | covered |
| AC-003 | TC-API-004, 015, 021, 039, 055, 056; TC-UI-002, 017, 022, 029, 033, 056, 057 | covered |
| AC-004 | TC-API-025..028, 080; TC-UI-035..040 | covered (UI part design only, SP-10) |
| AC-005 | TC-API-029, 031, 047, 075, 077, 078; TC-UI-047, 050, 053 | covered (UI part design only, SP-11) |
| AC-006 | TC-API-030, 032, 071..074; TC-UI-048..052, 054 | covered (UI part design only, SP-11) |
| AC-007 | TC-API-001, 002, 062, 063; TC-UI-029, 030 | covered |
| AC-008 | TC-API-033, 034, 035, 050, 055, 076, 079; TC-UI-041, 042, 044, 045 | covered (UI part design only, SP-10) |
| AC-009 | TC-API-017, 018, 019, 065, 066, 070, 080; TC-UI-038 | covered |
| AC-010 | TC-API-008..013, 044, 058..061, 067; TC-UI-056, 059 | covered |
| AC-011 | TC-API-040, 041, 042, 046, 048, 053, 068; TC-UI-005, 008, 012, 021, 024, 027, 039, 043, 055 | covered |
| AC-012 | TC-API-024; TC-UI-017, 018, 019, 042, 046 | covered |
| AC-013 | TC-API-005, 006, 016, 022, 057; TC-UI-056, 058 | covered |
| AC-014 | TC-API-020, 038, 064; TC-UI-018, 028 | covered |

## Roll-up

| Priority | Total rules | Covered | Gaps | Coverage % |
|----------|-------------|---------|------|------------|
| P0 | 24 | 24 | 0 | 100% |
| P1 | 2 (FR-010, FR-011) | 2 | 0 | 100% |
| P2 | 0 | 0 | 0 | n/a |
| **All in-scope rules** | 26 | 26 | 0 | 100% |
| Acceptance criteria | 14 | 14 | 0 | 100% |
| Blocked residuals (not counted as covered) | 11 matrix rows | 0 | 13 documentation cases (TC-BLK-001..013) | n/a |

## Gaps requiring action

| rule_id | gap reason | Owner | Blocking scripts |
|---------|------------|-------|------------------|
| none | No in-scope situation lacks a case or a blocked row. Open decisions are in TC-BLK-001..013 with owners | - | no |

## Prior gap verdicts (GAP-UI-01..07)

| gap_id | verdict |
|--------|---------|
| GAP-UI-01, 03 | Closed in the SP-09 scoring (TC-UI-032, 033) |
| GAP-UI-02 | Closed by design: TC-UI-056..059, TC-API-056..058 |
| GAP-UI-04 | Closed by design: TC-UI-046 plus TC-API-024 |
| GAP-UI-05 | Blocked, documented: TC-BLK-003 (DQ-API-04) |
| GAP-UI-06 | Blocked, documented: TC-BLK-012 |
| GAP-UI-07 | Closed by design: TC-UI-060 |

## Validator attestation

| Check | Result |
|-------|--------|
| All P0 covered or blocked with owner | PASS (24 / 24 covered; residual open decisions documented) |
| All P1 covered or documented gap | PASS (FR-010, FR-011 covered; FR-011 design only until SP-11) |
| case_ids exist in `docs/test-cases.md` | PASS (every id above was checked against the 155 case headings) |
| No orphan cases without rule_ids | PASS |
| Blocked cases are documentation only (no executable steps, owner named) | PASS |
| Rules covered only by blocked cases | None |
| Heuristic bulk generation | None. Cases were authored by hand from BRD, OAS and Java |
| Notes | Design is scored, not execution. SP-10 and SP-11 UI does not exist; TC-UI-035..055 are designs from BRD and OAS. TC-UI-056..060 target the existing SP-09 UI but have no script yet. Open DQs are carried as assumptions in the cases and do not change scoring |
