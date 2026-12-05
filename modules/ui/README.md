# grant-compliance-ui

Next.js (App Router, TypeScript) UI for the donor grant compliance portal. Sprint S1, item SP-09 only: login, grant
submission form, result view. ADR-001: Next.js UI + Spring Boot API, no BFF. Contract:
`contracts/openapi/grant-compliance-v1.yaml` (v1.0.0). Design: `artifacts/design/2026-12-04-design-brief.md`.

## Run

Requires Node and npm (not installed on the authoring machine; nothing in this module has been run yet).

```
cp .env.example .env.local   # set API_BASE_URL (placeholder only in the example)
npm install
npm run dev                  # UI on http://localhost:3000, /api/* proxied to API_BASE_URL
npm test                     # Vitest + React Testing Library (jsdom)
npm run test:e2e             # Playwright; stack must be running; needs E2E_USER and E2E_PASSWORD in the shell
```

`npm run gen:api-types` is the OpenAPI type-generator entry point. It has not been run: `lib/api/types.ts` and
`lib/api/client.ts` are hand-written to match the contract.

## Layout

```
app/                  App Router: layout, page, globals.css
components/           LoginForm, GrantForm, ResultView, StatusBadge, IconField, icons, PortalApp (client container)
lib/copy.ts           every visible string (BRD terms literal, all else bracketed placeholders)
lib/api/              types.ts (contract schemas), client.ts (typed fetch client)
lib/failedRules.ts    pairs failedRules ids with failedRuleDetails (API encoding: "," and "; ")
tests/unit/           Vitest (TC-UI-001..025, 032..034)
e2e/                  Playwright (TC-UI-026..031)
```

## Wiring trace: UI action -> operationId -> story/BR

| # | UI action | Code path | operationId | HTTP | FR / AC / BR | Outcome handling |
|---|-----------|-----------|-------------|------|--------------|------------------|
| 1 | Click login | LoginForm -> PortalApp.handleLogin -> `login()` | `login` | POST /api/v1/auth/login (no auth) | FR-001, AC-001, AC-011 | 200: token held in memory, grant form shown. Any failure: login failure slot |
| 2 | Click submit | GrantForm -> PortalApp.handleSubmit -> `createGrantSubmission()` | `createGrantSubmission` | POST /api/v1/grant-submissions (Bearer) | FR-002, FR-004, FR-005, FR-006; AC-002, AC-003, AC-012, AC-014; BR-010 | 201: ResultView shows outcome, risk, failed rules as returned. 400/other: field error slot. 401: back to login |

Ordered sequence: `login` -> bearer token -> `createGrantSubmission` with `Authorization: Bearer <token>`.
Request body carries only `amount` (number), `organization`, `purpose`. Not wired in SP-09 (other SP items):
`listGrantSubmissions`, `explainRejection` (SP-10), `extractGrantFields` (SP-11).
The UI applies no business rules: BR-001..BR-004 and risk are computed by the API; the UI displays the response.

## Assumptions and open decisions

| ID | Item |
|----|------|
| ASSUMPTION-UI-01 / DQ-API-10 | The API has no CORS configuration. The browser calls same-origin `/api/*`; `next.config.mjs` rewrites it to `API_BASE_URL` (default `http://localhost:8080`, matching `ui_health_url`/`api_health_url` config). No API change. Owner: Architect |
| ASSUMPTION-UI-02 / DQ-A2 | Opaque bearer token kept in React state only. Not in sessionStorage/localStorage, never logged. Reload returns to login. Session expiry, logout and persistence are unspecified (UIG-06) |
| ASSUMPTION-UI-03 | A 401 on submit returns the user to the login screen (FR-001: log in before using the portal). Not stated in the BRD or contract beyond 401 UNAUTHORIZED |
| ASSUMPTION-UI-04 | The only client check is a schema-boundary check: an empty or non-numeric amount is not sent (contract type `number`) and shows the field error slot. Blank organization/purpose are sent and the API's 400 is shown. No amount sign/zero/length rules (DQ-API-04) |
| ASSUMPTION-UI-05 | Pending state = disabled button + `aria-busy` (no loading copy invented). Result stays on the same screen below the form; no navigation or "new submission" control (UIG-06) |
| DQ-UI-01 (UIG-01) | All copy except Outcome, Risk level, Failed rules, Approved, Rejected, Low, High is a mockup placeholder. Server error messages are not displayed (copy for 400/401 not approved). Page `<title>` reuses the login title placeholder |
| DQ-UI-02 (UIG-03/08) | Font (system stack used), colors and status colors are proposals. Placeholder color darkened from the reference for contrast (see globals.css) |
| DQ-UI-03 (UIG-04, DQ-014) | Amount shown nowhere in the result view and no currency symbol: currency unspecified |

## Test ids (for test-agent)

| ID | Layer | Intent | FR / BR / AC |
|----|-------|--------|--------------|
| TC-UI-001 | unit | Copy is BRD terms or bracketed placeholders; no remember-me/forgot copy | FR-001; DQ-006 |
| TC-UI-002 | unit | Failed-rule ids paired with details in order | FR-005 |
| TC-UI-003 | unit | No failed rules gives empty list | FR-005 |
| TC-UI-004 | unit | login request shape, no Authorization header | FR-001, AC-011 |
| TC-UI-005 | unit | login 401 maps to ApiError UNAUTHORIZED | FR-001, AC-011 |
| TC-UI-006 | unit | createGrantSubmission sends Bearer + 3 fields, returns typed record | FR-002, FR-004 |
| TC-UI-007 | unit | 400 VALIDATION_ERROR maps to ApiError | FR-002 |
| TC-UI-008 | unit | 401 on protected operation maps to ApiError 401 | FR-001, AC-011 |
| TC-UI-009 | unit | Non-JSON 500 and network failure give code null | FR-002 |
| TC-UI-010 | unit | LoginForm fields, button, no checkbox/link | FR-001, AC-001; DQ-006 |
| TC-UI-011 | unit | LoginForm submits entered values | FR-001, AC-001 |
| TC-UI-012 | unit | Login failure slot only after failure | AC-011 |
| TC-UI-013 | unit | GrantForm fields, multi-line purpose, submit | FR-002 |
| TC-UI-014 | unit | GrantForm submits numeric amount + text | FR-002 |
| TC-UI-015 | unit | Empty amount: error slot, no submit | FR-002 |
| TC-UI-016 | unit | Server-failure error slot; submit disabled while pending | FR-002 |
| TC-UI-017 | unit | Rejected/High + failed rules list | FR-004, FR-005, FR-006; AC-003 |
| TC-UI-018 | unit | Approved/Low, no failed rules | FR-004, FR-006; AC-002, AC-014, AC-012; BR-010 |
| TC-UI-019 | unit | Null/absent risk leaves empty slot, outcome shown | FR-004, FR-006; DQ-API-02 |
| TC-UI-020 | unit | Login success shows grant form | FR-001, AC-001, AC-011 |
| TC-UI-021 | unit | Login failure stays on login with slot | FR-001, AC-011 |
| TC-UI-022 | unit | Submit shows Approved/Low then Rejected/High with failed rules, Bearer sent | FR-002, FR-004..006; AC-002, AC-003 |
| TC-UI-023 | unit | Server 400 shows field error, no result | FR-002 |
| TC-UI-024 | unit | 401 on submit returns to login | FR-001 (ASSUMPTION-UI-03) |
| TC-UI-025 | unit | Token not rendered, logged or stored | NFR security (rule 02) |
| TC-UI-032 | unit | Initial render shows login form, not grant form or result (closes GAP-UI-01) | FR-001, AC-001 |
| TC-UI-033 | unit | 2+ failed rules render as separate list items with id and detail (closes GAP-UI-03) | FR-005, AC-003 |
| TC-UI-034 | unit | No hard-coded credential literal in modules/ui other than the fake marker (credentials.test.ts) | NFR-004 (rule 02) |
| TC-UI-026 | e2e | Valid login shows form | FR-001, AC-001, AC-011 |
| TC-UI-027 | e2e | Wrong credential shows failure slot | FR-001, AC-011 |
| TC-UI-028 | e2e | 15000/Red Cross/disaster relief: Approved, Low | FR-002, FR-004, FR-006; AC-002, AC-014; BR-010 |
| TC-UI-029 | e2e | 30000: Rejected, High, BR-001 listed | FR-004..006; AC-003; BR-001 |
| TC-UI-030 | e2e | Exactly 25000: Approved | AC-007; BR-001 |
| TC-UI-031 | e2e | Blank organization: field error slot, no result | FR-002 |

## Accessibility (rule 04, UIG-08)

Real `<label>` for every control (visually hidden on the login frame, which shows placeholders only); visible
`:focus-visible` outline; errors use `role="alert"`; result uses `aria-live="polite"`; badges carry text, not color only;
native browser validation messages are off (`noValidate`) so no unapproved copy appears. Contrast estimates are in
`app/globals.css`; not measured with a tool.
