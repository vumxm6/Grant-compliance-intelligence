# Architecture Proposal — AI-Powered Donor Grant Compliance Portal

> From `/propose-architecture`. Status **Proposed — Pending Architecture Review** until a human accepts or waives in review.

| Field | Value |
|-------|-------|
| **Proposal ID** | AP-2026-12-04 |
| **Date** | 2026-12-04 |
| **Author** | documentation-agent (mode `architecture`) |
| **Sources** | `artifacts/brd/Donor Grant Compliance Portal BRD (Draft v0.4).docx` (BRD-donor-grant-compliance-portal v0.4, Draft — Pending Domain Review); `.claude/config.yaml`; `docs/architecture/stack-conventions.md` |
| **Status** | Proposed — Pending Architecture Review |
| **Iteration** | 1 of 3 |

## Executive summary

- **Recommended pattern:** Modular monolith. One Spring Boot API with a deterministic validation module, an AI-gateway module, and persistence, fronted by a Next.js UI. No BFF, no microservices, no micro-frontend.
- **One-line rationale:** The BRD names exactly this layering (Next.js → Spring Boot → Validation engine / AI services / Database; BRD §8, Meeting 3), and BR-005 requires rule outcomes to stay in a deterministic engine separate from AI.
- **Stack:** Java + Next.js, i.e. `/implement-api --java`. This is cited by the BRD (§3, §8), so no Q&A round was needed; the Recommended default and the BRD agree.

## Drivers

| ID | Driver | Source | Locator |
|----|--------|--------|---------|
| BRD-ARCH | Next.js frontend, Spring Boot backend, validation engine, AI services, database | BRD v0.4 | §3, §8 diagram (Meeting 3) |
| BR-005 | Rule pass/fail decided only by deterministic engine; AI is advisory (risk level never affects decision, DQ-007) | BRD v0.4 | §6 |
| FR-003/004 | Every submission validated against BR-001..BR-004, decision Approved/Rejected | BRD v0.4 | §5 |
| FR-005/007/008 | AI risk (Low/High), Explain Rejection, natural-language form fill | BRD v0.4 | §5 |
| FR-009, NFR-002 | Audit trail and history of submissions and decisions | BRD v0.4 | §5, §10 |
| NFR-004 | OAuth2 login; single role Donor; donor isolation (BR-007) | BRD v0.4 | §10, DQ-002/003/015 |
| BR-004 | Annual limit 5,000,000 counts approved grants only (DQ-020/021) | BRD v0.4 | §6 |
| NFR-005 | Donor and grantee data retained indefinitely | BRD v0.4 | §10, DQ-015 |
| BR-002 | Approved-org list owned by Candid; mock flow in current scope | BRD v0.4 | §6, DQ-004 |

## Context map

| Context | Relationship | Neighbor | Integration style | Contract ref |
|---------|--------------|----------|-------------------|--------------|
| Grant Compliance API | upstream of UI | Next.js UI | sync REST (ASSUMPTION-A1) | OpenAPI (to be authored by `/implement-api`) |
| Validation engine | internal module | API | in-process call | internal interface |
| AI gateway | downstream | AI service/model (DQ-012) | outbound sync call | provider-neutral interface; provider TBD |
| Approved-organization source | upstream | Candid (mock now) | mock data store now; future integration | TBD (BRD R-003) |
| Identity provider | upstream | OAuth2 provider (TBD) | OAuth2 / OIDC | provider TBD |

## Logical topology

```mermaid
flowchart LR
  U[Donor browser] -->|HTTPS| FE[Next.js UI]
  FE -->|REST/JSON + OAuth2 bearer, ASSUMPTION-A1| API[Spring Boot API]
  U -.->|OAuth2 login redirect| IDP[OAuth2 provider - TBD]
  API -->|token validation| IDP
  subgraph MOD[Modular monolith]
    API -->|in-process| VE[Validation engine BR-001..BR-004]
    API -->|in-process| AIG[AI gateway]
    API -->|in-process| AUD[Audit recorder]
  end
  VE -->|JDBC: donor annual totals, approved orgs| DB[(Relational DB - TBD)]
  AUD -->|JDBC: append-only audit records| DB
  API -->|JDBC: grants, results| DB
  AIG -->|HTTPS: risk, explain, NL extract| AI[AI service/model - TBD]
```

| Component | Role | Notes |
|-----------|------|-------|
| Next.js UI | UI (login, grant form, NL input, result, Explain Rejection, audit history) | Journeys J-01..J-03 |
| Spring Boot API | Application layer | Owns authorization (BR-006/007) |
| Validation engine | Deterministic rules BR-001..BR-004 | No AI calls inside; sole source of pass/fail (BR-005) |
| AI gateway | Single outbound seam to AI | Risk level, rejection explanation, NL extraction; failures must not alter decisions |
| Audit recorder | Writes submission/decision records | Event list open (DQ-011) |
| Database | Grants, rule results, decisions, risk, explanations, audit, approved orgs, annual totals | Product open (DQ-012) |

### Options considered

| Option | Pros | Cons | Recommendation |
|--------|------|------|----------------|
| A. Modular monolith + Next.js | Matches BRD §8; one deployable API; simplest to keep rules deterministic and auditable; fits `--java` templates | Single scaling unit | **chosen** |
| B. Microservices (validation, AI, audit as services) | Independent scaling | No driver in BRD (NFR-003 performance not stated, DQ-016); more ops; adds failure modes between engine and audit | rejected |
| C. Add a BFF between UI and API | Token handling at the edge | No driver; BRD shows direct frontend → backend | rejected (revisit if DQ-016 or token-handling needs change) |

## Cloud and deployment

| Concern | Choice | Source / ASSUMPTION |
|---------|--------|---------------------|
| Cloud / on-prem | Not decided | DQ-A1 (open); no cloud stated in BRD |
| Regions / DR | Not decided | DQ-A1 |
| Environments | dev / staging / prod | ASSUMPTION-A2 (conventional; not in BRD) |
| Compute | Not decided | DQ-A1 |
| Identity / secrets | OAuth2 provider; secrets by reference name only, never in code | NFR-004; DQ-003 |

## Tech stack

| Layer | Technology | Maps to config binding |
|-------|------------|------------------------|
| API | Java, Spring Boot (layers: controller/service/repository/dto/entity, Flyway migrations per stack-conventions) | `modules.api` |
| UI | Next.js (App Router, typed client generated from OpenAPI) | `modules.ui` |
| Contract | OpenAPI 3 (source of truth) | `modules.openapi` |
| Data | Relational database, product TBD (DQ-012). Flyway-compatible. | n/a |
| Messaging | None. Synchronous only. | n/a |
| Infra | Not decided (DQ-A1) | `modules.infra` |

## Client / server model

| Concern | Decision | Cite |
|---------|----------|------|
| UI rendering | Hybrid (Next.js default); no requirement for SSR specifically | ASSUMPTION-A3 |
| API exposure | Browser → Next.js UI → API directly; no BFF, no gateway | BRD §8; ADR-001 |
| Auth flow | OAuth2 login, Donor role only | NFR-004; DQ-003 |
| Session / token handling | Bearer token validated by API on every call; storage mechanism open | DQ-A2 |

## Integration patterns

| System | Direction | Protocol | Notes |
|--------|-----------|----------|-------|
| Next.js UI → Spring Boot API | outbound from UI | REST/JSON (ASSUMPTION-A1; BRD says "Not stated") | BRD §8 |
| API → Validation engine | internal | in-process | BR-005 |
| API → AI services | outbound | HTTPS request/response (ASSUMPTION-A1) | Provider open (DQ-012) |
| API → Database | outbound | JDBC | Product open (DQ-012) |
| API → OAuth2 provider | outbound | OAuth2/OIDC token validation | DQ-003 |
| Candid approved-org list | inbound (future) | Mock now | DQ-004, R-003 |

## Security and data

| Trust boundary | Controls | Data classification |
|----------------|----------|---------------------|
| Browser ↔ UI/API | OAuth2 authN; HTTPS (ASSUMPTION-A1); API-side authZ so a donor sees only own grant details (BR-007) including lists and audit history (AC-011); grantee data readable by donors (BR-006) | Classification not defined (DQ-015 gap) |
| API ↔ AI service | Send only fields needed (amount, organization, purpose, rule results); no credentials in prompts or logs | Classification not defined; treat donor/grant content as confidential until DQ-015 settled (ASSUMPTION-A4) |
| API ↔ DB | Least-privilege DB account; audit records append-only (ASSUMPTION-A5) | Retained indefinitely (NFR-005) |

## NFR targets

| NFR | Target | Verification | Source |
|-----|--------|--------------|--------|
| NFR-001 explainability | Failed-rule details plus AI explanation for every rejection; adequacy standard not defined | AC-003, AC-004 | BRD §10; DQ-010 |
| NFR-002 audit | Every decision recorded and viewable; event list/retention open | AC-009 | BRD §10; DQ-011 |
| NFR-003 performance | Not stated. No target proposed. | n/a | DQ-016 |
| NFR-004 security | OAuth2; Donor-only; donor isolation | AC-011, AC-012 | BRD §10 |
| NFR-005 retention | Indefinite | n/a | DQ-015 |

## ADR index

| ADR | Title | Status |
|-----|-------|--------|
| ADR-001 | Stack and topology: Java/Spring Boot modular monolith + Next.js | Proposed |
| ADR-002 | AI isolated behind a gateway; deterministic engine decides | Proposed |
| ADR-003 | OAuth2 authentication with API-enforced donor isolation | Proposed |

## ADR-001 — Stack and topology: Java/Spring Boot modular monolith + Next.js

| Field | Value |
|-------|-------|
| **Status** | Proposed |
| **Date** | 2026-12-04 |
| **Deciders** | Solution architect (DQ-012 owner) |
| **Command / trigger** | `/propose-architecture` |

**Context.** BRD §8 and Meeting 3 name Next.js and Spring Boot with a validation engine, AI services, and a database. No scale, performance, or cloud driver exists (NFR-003 / DQ-016).

**Decision.** Single Spring Boot API, internally modular (validation engine, AI gateway, audit recorder, persistence), plus a Next.js UI. Run `/implement-api --java`. The `modules.api_language` binding is `java`.

| Option | Pros | Cons | Rejected because |
|--------|------|------|------------------|
| Python (FastAPI) + Next.js | Valid kit option | Contradicts BRD naming Spring Boot | BRD cites Spring Boot |
| Microservices | Independent scaling | Operational cost with no driver | No cited driver |

**Consequences.** Positive: matches BRD; simplest path through templates. Negative: single scaling unit; module boundaries need discipline. Neutral: can split later behind the same OpenAPI.

## ADR-002 — AI isolated behind a gateway; deterministic engine decides

**Context.** BR-005 and DQ-007: AI never decides rule outcomes and the risk level does not affect Approved/Rejected. Risk R-001: AI output could disagree with rules.

**Decision.** (1) The validation engine has no dependency on the AI gateway. (2) The decision is computed from rule results alone. (3) Risk level, explanation, and NL extraction are produced by the AI gateway and stored as advisory attributes. (4) AI failure or timeout degrades only those features and never blocks or alters a decision; the exact fallback UX is an open gap (DQ-A3). (5) Extracted NL values pass through the same validation as manual input.

**Consequences.** Positive: BR-005/AC-010 are testable by construction. Negative: an extra interface to maintain. Open: risk-level derivation is not specified in the BRD (only Low/High; DQ-008), so no derivation logic is proposed.

## ADR-003 — OAuth2 authentication with API-enforced donor isolation

**Context.** NFR-004: OAuth2, single role Donor. BR-006/BR-007: donors read grantee data, never another donor's grant details, including lists and audit history (AC-011).

**Decision.** The API validates the OAuth2 bearer token on every request and scopes every grant, result, explanation, and audit query to the authenticated donor identity. Isolation is enforced server-side, not in the UI. Provider and token storage are open (DQ-003 provider detail, DQ-A2).

**Consequences.** Positive: isolation holds regardless of UI behavior. Negative: every query path needs owner scoping and tests (AC-011).

## Suggested `config.yaml` bindings (proposal only)

```yaml
modules:
  api: "modules/api"            # ASSUMPTION-A6: path follows stack-conventions.md
  api_language: java            # ADR-001
  ui: "modules/ui"              # ASSUMPTION-A6
  openapi: "contracts/openapi/grant-compliance-v1.yaml"   # ASSUMPTION-A6: name proposed
  infra: ""                     # open until DQ-A1 resolved
```

## Assumptions

| ID | Assumption | Owner |
|----|------------|-------|
| ASSUMPTION-A1 | UI↔API and API↔AI use synchronous HTTPS; BRD §8 protocol "Not stated" | Solution architect |
| ASSUMPTION-A2 | dev/staging/prod environments | Solution architect |
| ASSUMPTION-A3 | Next.js default hybrid rendering | Solution architect |
| ASSUMPTION-A4 | Treat donor/grant content as confidential in the interim | Data protection officer |
| ASSUMPTION-A5 | Audit records are append-only | Compliance Officer |
| ASSUMPTION-A6 | Module paths and OpenAPI filename follow stack-conventions naming | Solution architect |

## Open gaps

| DQ ID | Gap | Owner | Blocking |
|-------|-----|-------|----------|
| DQ-012 (BRD) | Database product and AI service/model not chosen | Solution architect | no |
| DQ-A1 | Cloud target, regions/DR, compute, infra not stated | Solution architect | no |
| DQ-A2 | Token storage and session handling in the Next.js client; OAuth2 provider identity | IT security | no |
| DQ-A3 | Behavior when the AI service is unavailable (risk shown? Explain disabled?) | AI Product Owner | no |
| DQ-011 (BRD) | Audit event list, viewers, retention | Compliance Officer / Internal audit | no |
| DQ-016 (BRD) | Performance and success targets | Business Sponsor | no |
| DQ-015 (BRD) | Data classification and masking not covered | Data protection officer | no |
| DQ-004 / R-003 (BRD) | Real Candid integration vs mock | Compliance Officer | no |

## Implementation bindings (for downstream)

Once Accepted, carry ADR-001 and the config bindings into the sprint plan workspace bindings. The BRD is still Draft, so `/plan-sprint` also waits on BRD acceptance. This proposal does not gate `/plan-sprint` or `/implement-*`.

## Approval

| Reviewer | Date | Status |
|----------|------|--------|
| | | Proposed — Pending Architecture Review |

**Output path:** `docs/architecture/2026-12-04-architecture-proposal.md`
