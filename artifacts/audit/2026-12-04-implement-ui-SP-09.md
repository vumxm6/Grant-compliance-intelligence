# Audit: /implement-ui SP-09 (login, grant submission form, result view)

| Field | Value |
|-------|-------|
| Date | 2026-12-04 |
| Command | /implement-ui, scope SP-09 only |
| Outcome | **ESCALATED, not complete.** DoD items "UI unit/component tests run" and "E2E" are UNMET (nothing could run). |
| Iterations | 2 of 3 (iteration 1 coverage gate FAIL; iteration 2 PASS) |
| Inputs | S1 plan Approved and BRD v0.4 Accepted (decisions.md rows 2026-12-04). mockup `artifacts/design/2026-12-04-sp09-login-grant-form-result-mockup.png`, brief, manifest, reference capture. OpenAPI `contracts/openapi/grant-compliance-v1.yaml`. |

## Roles and execution
Spawned by explicit name: frontend-agent (phases 1-3, mockup-to-component and next-component-generator roles performed inline by it, not spawned), test-agent (test-case-generator + e2e-scenario-writer roles inline), quality-agent (br-coverage-validator role inline). ui-test-runner (phase 4c) was NOT executed: Node/npm absent.

## Wiring gate (verified by reading against OpenAPI and API sources; nothing executed)
| UI action | operationId | HTTP | FR / AC / BR |
|---|---|---|---|
| Login button (LoginForm -> login()) | login | POST /api/v1/auth/login | FR-001, AC-001, AC-011 |
| Submit (GrantForm -> createGrantSubmission()) | createGrantSubmission | POST /api/v1/grant-submissions, Bearer | FR-002, FR-004..006, AC-002, AC-003, AC-012, AC-014, BR-010 |

Sequence: login, token, createGrantSubmission. No business rules in the UI. listGrantSubmissions, explainRejection (SP-10), extractGrantFields (SP-11) not wired.

## Coverage gate
`docs/test-cases-br-coverage.md`: UI slice **PASS** (iteration 2): rules 8/8, AC 7/7, P0 8/8. Iteration 1 FAIL (GAP-UI-01, GAP-UI-03, NFR-004 silent gap) was refined by adding TC-UI-032..034. Open accepted gaps: GAP-UI-02, 04, 05, 06, 07. SP-10/SP-11 out of slice. This scores case design, not execution.

## What ran
Nothing. `npm install`, `npm test`, `npm run typecheck`, `npm run build`, `npm run test:e2e`, and the type generator were NOT run. Node/npm not installed (checked PATH, Program Files, nvm, scoop, volta, user Programs); no software installed. Review was by reading only. Executed count: 0 of 34 TC-UI.
Commands to run: `cd modules/ui && npm install && npm test && npm run build && npm run test:e2e` (set NODE_EXTRA_CA_CERTS to a Zscaler root PEM kept outside the repo; e2e needs E2E_USER / E2E_PASSWORD and a running API). First-run risks: dependency versions chosen from memory (next 15.1.9, react 19.0.1, vitest 2.1.8, @playwright/test 1.49.1) may not resolve; vitest tsconfig `types`; `Response` under jsdom; Playwright `channel: chrome` needs Chrome; repeated e2e runs consume the BR-004 annual limit in the API store.

## Assumptions and Open DQs
- ASSUMPTION-UI-01 (DQ-API-10): Next.js rewrites proxy /api/* to API_BASE_URL; no API CORS change.
- ASSUMPTION-UI-02 (DQ-A2): token in React state only, never logged or stored.
- ASSUMPTION-UI-03: 401 on submit returns to login.
- ASSUMPTION-UI-04: only client check is empty or non-numeric amount; API returns 400 otherwise.
- ASSUMPTION-UI-05: pending state is disabled button plus aria-busy; result shown below the form.
- DQ-UI-01 (UIG-01): all copy is placeholders; server messages not displayed.
- DQ-UI-02 (UIG-03/08): fonts and colors are proposals; contrast ratios estimated, not tool-measured.
- DQ-UI-03: no amount or currency in result (DQ-014).

## Deviations from mockup/brief
Placeholder text darkened for contrast; mockup annotations not rendered; empty-risk state has no label text; visually hidden labels on login inputs; system font stack.

## Security
Mock credential not written in any file by design; TC-UI-034 guards against hard-coded credentials; `.env.example` has empty values. The guard test is itself unrun.

## Scope
No writes to modules/api, docs/harness/**. docs/test-cases-br-coverage.md written only by the quality-agent role. API gaps for backend-agent: none blocking.

## Harness update needed (harness-updater, not run)
progress.md: SP-09 UI code, 34 cases and coverage PASS exist; UI tests NOT RUN (Node absent), command escalated. decisions.md: record ASSUMPTION-UI-01..05 and DQ-UI-01..03; DQ-API-10 handled UI-side.

## Next command
Install Node, run the commands above, then re-validate DoD. After that: `/expand-test-coverage`.
