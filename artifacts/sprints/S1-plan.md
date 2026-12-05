# Sprint Plan — Sprint S1

> From `/plan-sprint`. Status: **Approved** 2026-12-04 by the user (midhu.ms), instructed in session. Open gaps G-04 and G-05 still block the implement-* steps named in them.

| Field | Value |
|-------|-------|
| **Sprint** | S1 |
| **Dates** | 2 weeks; start date not given (see G-03) |
| **BRD ref** | `artifacts/brd/donor-grant-compliance-portal-BRD-draft.md` v0.4 — Accepted per `docs/harness/decisions.md` row dated 2026-12-04 (the file header still reads Draft; see G-02) |
| **Status** | Approved (2026-12-04) |
| **Planner** | planner-agent role, run inline by the main session |
| **Iteration** | 1 of 3 |

## Goals

1. Deliver the five-step demo flow end to end on the Java/Spring Boot + Next.js stack: mock login, valid grant → Approved/Low, invalid grant → Rejected/High with failed rules, Explain Rejection, natural language form fill (BRD AC-001..AC-006).
2. Deliver the deterministic Validation Engine for BR-001..BR-004 and the audit trail and history, with AI limited to risk, explanation and extraction (BR-006, BR-010, AC-008, AC-009).

Goal wording is derived from the BRD (ASSUMPTION-S1-01); the original sprint goal text was not restated.

## Sprint backlog

Points are relative estimates (ASSUMPTION-S1-02), not team-calibrated. Total 57.

| SP ID | Title | Points | FR/BR refs | Execute command(s) | Depends on | Owner agent |
|-------|-------|--------|------------|-------------------|------------|-------------|
| SP-01 | OpenAPI v1 contract, Spring Boot skeleton, DB schema (grants, rule results, outcome, risk, explanation, audit) | 5 | FR-002, NFR-003, FR-012 | /implement-api --java | G-04 | api-agent, backend-agent, data-agent |
| SP-02 | Validation Engine core and outcome: amount cap (BR-001), "Politics" keyword rule (BR-003), per-rule pass/fail, Approved/Rejected, failed-rule details; no AI dependency. Built first | 5 | FR-003, FR-004, FR-005, FR-012, BR-001, BR-003, BR-005, BR-006, NFR-001 | /implement-api --java | SP-01 | backend-agent |
| SP-03 | Approved-organization rule against the mock GuideStar (BR-002) and annual donor limit (BR-004): configurable 500000, calendar year, Approved grants only, exactly 500000 allowed | 5 | BR-002, BR-004, NFR-002 | /implement-api --java | SP-02 | backend-agent |
| SP-04 | Mock login API (single admin account; credential from non-committed config) | 2 | FR-001, NFR-004 | /implement-api --java | SP-01 | backend-agent |
| SP-05 | Submission orchestration and audit recorder; audit history API (outcome, risk, failed rules) | 5 | FR-004, FR-008, FR-009, BR-009 | /implement-api --java | SP-02 | backend-agent |
| SP-06 | AI gateway (provider-neutral) and AI risk assessment: POLITICS keyword plus AI reasoning; Low or High only; Approved always Low; AI failure never alters outcome | 5 | FR-006, BR-006, BR-010 | /implement-api --java | SP-02 | backend-agent |
| SP-07 | Explain Rejection API: AI explanation from failed rules | 3 | FR-007 | /implement-api --java | SP-02, SP-06 | backend-agent |
| SP-08 | Natural language extraction API (amount, organization, purpose); no auto-submit; same validation path (P1) | 3 | FR-010, BR-007, BR-008 | /implement-api --java | SP-06 | backend-agent |
| SP-09 | UI: login, grant submission form, result view (outcome, risk, failed rules) | 5 | FR-001, FR-002, FR-004, FR-005, FR-006 | /implement-ui | SP-04, SP-05, SP-06, G-05 | frontend-agent |
| SP-10 | UI: Explain Rejection and audit history view | 3 | FR-007, FR-009 | /implement-ui | SP-07, SP-09 | frontend-agent |
| SP-11 | UI: natural language input, form auto-populate, donor reviews and submits (P1) | 3 | FR-010, FR-011, BR-007, BR-008 | /implement-ui | SP-08, SP-09 | frontend-agent |
| SP-12 | Test package covering every FR/BR/AC (br-coverage) | 5 | FR-001..FR-012, BR-001..BR-010 | /expand-test-coverage | SP-01..SP-11 | test-agent |
| SP-13 | Run unit, integration and E2E tests after the test package is Approved | 3 | FR-001..FR-012, BR-001..BR-010 | /run-tests | SP-12, test-package Approved | quality-agent |
| SP-14 | Run evals, completeness ledger and fix-queue | 2 | FR-001..FR-012, BR-001..BR-010 | /run-eval | SP-13 | quality-agent |
| SP-15 | Review changes against BRD and acceptance criteria | 2 | FR-001..FR-012, BR-001..BR-010 | /review-changes | SP-14, completeness ledger | code-review-agent |
| SP-16 | Application summary | 1 | all | /application-summary | SP-15 | documentation-agent |

## Execute spine (locked)

```text
/implement-api → /implement-ui → /expand-test-coverage → [test-package Approved] → /run-tests → /run-eval → /close-eval-gaps (loop until fix-queue clear) → /review-changes → /application-summary
```

`/close-eval-gaps` follows the repo spine in `CLAUDE.md` and has no SP row.

## Requirement traceability (FR/BR/NFR → SP)

| Requirement | SPs |
|-------------|-----|
| FR-001 | SP-04, SP-09 |
| FR-002 | SP-01, SP-09 |
| FR-003 | SP-02 |
| FR-004 | SP-02, SP-05, SP-09 |
| FR-005 | SP-02, SP-09 |
| FR-006 | SP-06, SP-09 |
| FR-007 | SP-07, SP-10 |
| FR-008 | SP-05 |
| FR-009 | SP-05, SP-10 |
| FR-010 | SP-08, SP-11 |
| FR-011 | SP-11 |
| FR-012 | SP-01, SP-02 |
| BR-001 | SP-02 |
| BR-002 | SP-03 |
| BR-003 | SP-02 |
| BR-004 | SP-03 |
| BR-005 | SP-02 |
| BR-006 | SP-02, SP-06 |
| BR-007 | SP-08, SP-11 |
| BR-008 | SP-08, SP-11 |
| BR-009 | SP-05 |
| BR-010 | SP-06 |
| NFR-001 | SP-02 |
| NFR-002 | SP-03 |
| NFR-003 | SP-01 |
| NFR-004 | SP-04 |

All 12 FR, 10 BR and 4 NFR map to at least one SP; every SP maps to FR/BR.

## Workspace bindings (proposed, not yet in config)

From ADR-001 in the architecture proposal (Proposed): `modules.api_language: java`, `modules.api: modules/api`, `modules.ui: modules/ui`, `modules.openapi: contracts/openapi/grant-compliance-v1.yaml`. The paths come from ASSUMPTION-A6 there and need approval. `.claude/config.yaml` still holds `<api-module-root>` and `<ui-module-root>` placeholders and `evals.rule_source` should point at the Accepted BRD (see G-04).

## Technical dependencies

| Dependency | Type | Status | Blocker for |
|------------|------|--------|-------------|
| `.claude/config.yaml` module bindings | config | pending (placeholders) | SP-01 onward |
| OpenAPI contract | API contract | pending (authored in SP-01) | SP-09..SP-11 |
| UI mockup / design | UI design | none found in repo | SP-09..SP-11 |
| Mock GuideStar data | mock API | pending (key and seed data, DQ-017) | SP-03 |
| AI service / model | external | provider not chosen (DQ-013) | SP-06..SP-08 real runs |
| Database product | infra | not chosen (architecture DQ-012) | SP-01 schema |
| Mock login credential | secret | held by user; never committed | SP-04 |

## Assumptions

| ID | Assumption | Owner |
|----|------------|-------|
| ASSUMPTION-S1-01 | Sprint goal is derived from the BRD; sprint ID S1 and 2-week duration are carried from the earlier refused run's audit. | AI Product Owner |
| ASSUMPTION-S1-02 | Points are relative estimates; team capacity is unknown. | AI Product Owner |
| ASSUMPTION-S1-03 | Natural language submission (SP-08, SP-11) is planned in, P1, and can be dropped without affecting P0 (DQ-016). | AI Product Owner |
| ASSUMPTION-S1-04 | Mock GuideStar is keyed by organization name as submitted and seeded with "Red Cross", which the demo needs (AC-002, AC-005). Not stated by the user. | Compliance Officer |
| ASSUMPTION-S1-05 | Until DQ-019 is answered, the "Politics" rule searches the purpose field, case-insensitive, substring, with a configurable keyword. Not stated by the user. | Compliance Officer |

## Gaps

Owned gaps only. Blocking means it stops the named SPs from starting; none stops plan approval.

| Gap | Owner | Blocking |
|-----|-------|----------|
| G-01 The architecture proposal (`docs/architecture/2026-12-04-architecture-proposal.md`) was written against the earlier, lost BRD: it cites OAuth2, a Donor-only role with donor isolation, an annual limit of 5,000,000, and DQ numbers that no longer match. BRD v0.4 specifies a mock login, a limit of 500000, and no roles. This plan carries only ADR-001 (Java/Spring Boot modular monolith + Next.js) and ADR-002 (AI behind a gateway; engine decides), both consistent with BRD v0.4. ADR-003 is not carried. Re-run `/propose-architecture` or amend it | Architect | no |
| G-02 BRD file header says Draft — Pending Domain Review while `decisions.md` records v0.4 Accepted. Gate met by the decisions row. Update the header on user direction | User (midhu.ms) | no |
| G-03 Sprint start date, and the original sprint goal text, not provided | User (midhu.ms) | no |
| G-04 `.claude/config.yaml` still holds module placeholders; the factory refuses product code until they are filled (rule 01, CONFIG-CHECKLIST). Fill `modules.api`, `modules.ui`, `modules.openapi`, `evals.rule_source`, test commands and `local_stack.start_script` | User / Architect | yes (SP-01 onward) |
| G-05 No UI mockup or design exists. Run `/generate-ui-design` first (it is in the repo spine) or record a waiver | User / frontend-agent | yes (SP-09..SP-11) |
| G-06 Team capacity unknown; 57 points may exceed 2 weeks | AI Product Owner | no |
| G-07 DQ-017 mock GuideStar key and seed data (ASSUMPTION-S1-04) | Architect / Compliance Officer | no |
| G-08 DQ-019 keyword match rule (ASSUMPTION-S1-05); the BRD notes whole-word "Politics" would miss "political" | Compliance Officer | no |
| G-09 DQ-020 AI risk details: keywords besides POLITICS, input fields, whether a Rejected grant can be Low | AI Product Owner / Compliance Officer | no |
| G-10 AI provider and database product not chosen (DQ-013, architecture DQ-012); the gateway is provider-neutral and tests use a stub, but real AI E2E needs a provider | Architect | no (stub-able); yes for a real-provider demo |
| G-11 Behavior when the AI service is unavailable (architecture DQ-A3) | AI Product Owner | no |
| G-12 DQ-014 currency, DQ-007, DQ-009, DQ-010, DQ-011, DQ-012, DQ-015 from the BRD remain open | per BRD §14 | no |

## Risks

| Risk | Mitigation |
|------|------------|
| Placeholders in config stop all implement-* work | Resolve G-04 before approval |
| 57 points in 2 weeks with unknown capacity | Drop P1 SPs (SP-08, SP-11) first; confirm capacity (G-06) |
| AI output varies between runs | Outcome from the engine only (BR-006); test AC-009 with a stub |
| Single-keyword political rule is weak (BRD R-003) | Configurable keyword list; confirm DQ-019 |
| Mock GuideStar differs from the real service | Isolate behind an interface; revisit when the real API is in scope |
| Mock credential leaks into code or artifacts | Read from non-committed config; scan before commit (NFR-004) |

## Human gate

| Approver | Date | Decision |
|----------|------|----------|
| User (midhu.ms), instructed in session | 2026-12-04 | Approved |

**Output path:** `artifacts/sprints/S1-plan.md`

**Next command after Approved:** `/implement-api --java` (after G-04 is resolved)
