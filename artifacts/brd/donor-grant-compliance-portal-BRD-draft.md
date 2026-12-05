# Business Requirements Document — AI-Powered Donor Grant Compliance Portal

> Status: **Draft — Pending Domain Review** — do not run `/plan-sprint` until **Accepted** or waiver in `docs/harness/decisions.md`.

| Field | Value |
|-------|-------|
| **BRD ID** | BRD-donor-grant-compliance-portal |
| **Version** | 0.4 (v0.1 plus user answers to DQ-001..006 and their follow-ups, incl. DQ-018) |
| **Date** | 2026-12-04 |
| **Author** | requirements-agent |
| **Status** | Draft — Pending Domain Review |
| **Sources** | `Docs-Usecase/ai_factory_workshop_transcript.md`; user answers in session 2026-12-04 (DQ-001..006). The user is not a named transcript participant, so these answers need confirmation by the owning stakeholders at domain review |

Source locators below use `T` = the transcript above, followed by `M1`..`M6` (Meetings 1-6), `Demo` (Final Demo Rehearsal), `KD` (Key Decisions), `OI` (Open Items), `DAC` (Demo Acceptance Criteria).

---

## 1. Purpose

- **Problem statement:** Donor grant requests need significant manual compliance review effort, and every declined grant requires someone to manually write the rejection reason for the requester (T M1).
- **Business outcomes:** Reduce manual review effort; make every rejection explainable without a manual write-up (T M1). Three core capabilities: compliance validation, risk assessment, explainable decisions (T M1).
- **Success metrics:** None quantified in the transcript. Qualitative only: reduced manual review effort; no manual rejection write-ups. Targets registered as DQ-012.

## 2. Scope / out of scope

| In scope | Out of scope |
|----------|--------------|
| Login (T M2, M5) | Anything not named in the transcript. The transcript states no explicit exclusions; none are invented here |
| Grant submission form: amount, grantee organization, purpose (T M1, M2, M5) | AI deciding compliance (excluded by design, T M3, KD) |
| Deterministic rule validation (T M2, M3, M5) | AI submitting a grant on the donor's behalf (T M4, OI) |
| AI risk assessment (T M2, M3, M5) | |
| Explain Rejection (AI-generated, from failed rules) (T M2, M4, Demo) | |
| Audit trail and audit history view (T M2, M5) | |
| Natural language submission: AI extracts amount/organization/purpose and auto-populates the form (T M4, Demo step 5). Whether it belongs in this sprint's six components is DQ-016 | |

## 3. Actors and systems

| Actor | Role | Systems used |
|-------|------|--------------|
| Donor / User | Logs in, types a grant request or fills the form, reviews and submits, views result, clicks Explain Rejection (T M4, Demo). "Donor" and "user" are used interchangeably in the transcript; mapping is DQ-008 | Portal |
| Business Sponsor | Owns the business problem and portal outcome (T Participants) | n/a |
| AI Product Owner | Defines scope, features, product decisions (T Participants) | n/a |
| Donor Operations Manager | Describes grant intake and data captured; requires audit recording (T M1, M2, M5) | Audit history view (as stakeholder; access is DQ-011) |
| Compliance Officer | Owns the fixed compliance rules and rejection handling (T M1, M2) | n/a |
| Architect | Defines the layered design and the AI-vs-rules split (T M3, M5) | n/a |
| QA Lead | Ran the positive and negative scenarios and the demo rehearsal (T M6, Demo) | n/a |

Systems (layered flow, T M3): Next.js Frontend → Spring Boot Backend → Validation Engine → AI Services → Database.

## 4. Glossary

| Term | Definition | Source |
|------|------------|--------|
| Validation Engine | Deterministic component that returns pass or fail for each compliance rule | T M3 |
| AI Services | Performs risk scoring, natural language extraction, explanation generation. Never decides compliance | T M3, KD |
| Failed-rule details | The list of rules a submission failed; feeds Explain Rejection and audit history | T M5, M6 |
| Explain Rejection | Feature that generates an AI explanation of a rejection based on the failed rules | T M2, Demo step 4 |
| Natural language submission | Donor types a sentence; AI extracts fields to pre-fill the form | T M4 |
| Audit trail | Record of every submission with its outcome and applied rules | T M2 |
| Outcome values observed | Approved, Rejected | T M6, DAC |
| Risk values observed | Low Risk, High Risk (full scale unconfirmed, DQ-005) | T M6, DAC |

## 5. Functional requirements (FR-xxx)

Priority basis: P0 = in the Meeting 2 confirmed feature list and the Meeting 5 sprint scope. P1 = discussed and demo-accepted but not in either list (priority itself is not stated in the transcript; see DQ-016).

| FR ID | Statement | Priority | source_path | source_locator |
|-------|-----------|----------|-------------|----------------|
| FR-001 | The portal provides a login; the user must log in successfully before using it. Current scope uses a mock login with a single admin account (user answer to DQ-006, 2026-12-04). | P0 | Docs-Usecase/ai_factory_workshop_transcript.md | M2 feature 1; M5 "Login page"; DAC 1 |
| FR-002 | The portal provides a grant submission form capturing grant amount, grantee organization, and purpose. | P0 | same | M1 (data captured); M2 feature 2; M5 "Grant submission form" |
| FR-003 | On submission, the system runs every compliance rule (BR-001..BR-004) and records a pass or fail result per rule. | P0 | same | M2 feature 3; M3 |
| FR-004 | The system sets the outcome to **Approved** for a valid request and **Rejected** for an invalid request, and shows it to the user. | P0 | same | M6 scenarios; Demo steps 2-3; DAC 2-3 |
| FR-005 | For a Rejected submission the system lists the failed-rule details. | P0 | same | M6; DAC 3 |
| FR-006 | The system performs an AI risk assessment per submission and shows the risk level (Low Risk for the valid example, High Risk for the invalid example). The assessment checks for a keyword such as POLITICS and uses AI reasoning; scale is Low or High only (user answers to DQ-005/DQ-018, 2026-12-04; details DQ-020). | P0 | same | M2 feature 4; M3; M5 "AI risk assessment service"; M6; DAC 2-3 |
| FR-007 | The user can click **Explain Rejection** on a rejected submission; the AI generates an explanation based on the failed rules, replacing the manual write-up. | P0 | same | M1; M2 feature 5; M5; Demo step 4; DAC 4 |
| FR-008 | The system records every submission in the audit trail, including its outcome and the rules that were applied. | P0 | same | M2 feature 6 and Donor Ops statement; KD |
| FR-009 | The audit history view shows each submission, its outcome, its risk level, and the rules that failed. | P0 | same | M5 "Audit history view" and Donor Ops statement |
| FR-010 | The user can enter a request in plain language (example: "I want to donate $15,000 to Red Cross for disaster relief."); AI extracts amount, organization, and purpose and auto-populates the grant form. | P1 | same | M4; Demo step 5; DAC 5 |
| FR-011 | After auto-population the donor reviews the form and submits it; nothing is submitted automatically. | P1 | same | M4; OI |
| FR-012 | Build order: the validation service is built first because other components depend on its results; Explain Rejection consumes the failed-rule details it produces. | P0 (delivery constraint) | same | M5 (Architect) |

## 6. Business rules (BR-xxx)

| BR ID | Statement | Priority | source_path | source_locator |
|-------|-----------|----------|-------------|----------------|
| BR-001 | The grant amount must be less than or equal to $25,000. | P0 | Docs-Usecase/ai_factory_workshop_transcript.md | M2 (Compliance Officer); DAC 3 |
| BR-002 | Only approved organizations may receive grants. An organization listed in GuideStar is approved; GuideStar is a mock API for now (user answers to DQ-003/DQ-017, 2026-12-04; matching key DQ-017). | P0 | same | M2; DAC 3 |
| BR-003 | Grants may not fund political activities. Clarified: grants meant for political advocacy are not allowed, enforced by a keyword search for "Politics" (user answers to DQ-004, 2026-12-04; field/case/match type DQ-019). | P0 | same | M2 |
| BR-004 | Annual donor limit checks must be applied per donor, where the donor is the logged-in user. The limit is **500000**, held as a configurable rule. The period is the calendar year; only Approved grants count (Rejected do not); a total of exactly 500000 is allowed, so the grant passes when prior approved total in the year plus this amount is at most 500000 (user answers to DQ-001/DQ-002, 2026-12-04; year of submission assumed, ASSUMPTION-001). | P0 | same + user answer in session | M2; OI; DQ-001, DQ-002 |
| BR-005 | The compliance rules are fixed and enforced exactly as written. | P0 | same | M2 (Compliance Officer) |
| BR-006 | Compliance outcomes are determined only by the deterministic Validation Engine. AI never decides whether a grant is compliant; AI handles risk scoring, extraction, and explanations only. | P0 | same | M3 (Architect, Compliance Officer); KD |
| BR-007 | One validation path serves every submission. Values extracted by AI from natural language pass through the same rules as a manually typed form. | P0 | same | M4 (Compliance Officer, AI Product Owner); KD |
| BR-008 | The AI service must never submit a grant automatically; the donor always reviews and confirms the form. | P0 | same | M4; OI |
| BR-009 | Every submission is recorded in the audit trail with its outcome and the rules applied. | P0 | same | M2 (Donor Ops); KD |
| BR-010 | An Approved grant is always assessed Low Risk; it can never be High. The risk level is only Low or High. | P0 | user answer in session | DQ-005, DQ-018 (2026-12-04) |

## 7. Data

| Entity | Description | Source |
|--------|-------------|--------|
| Grant request | Grant amount, grantee organization, purpose | T M1 |
| Rule result | Pass or fail per compliance rule, per submission | T M3 |
| Outcome | Approved or Rejected | T M6 |
| Risk assessment | Risk level per submission (values Low, High observed) | T M5, M6 |
| Rejection explanation | AI-generated text based on failed rules | T M2, Demo |
| Audit record | Submission, outcome, risk level, applied and failed rules | T M2, M5 |
| Annual donor limit rule | Configurable rule; value unconfirmed | T M2, OI |

The transcript says the database stores the rule results "and" something ("both"); exact entities stored are DQ-007. No fields, types, or keys are specified in the transcript, so none are defined here.

## 8. Integrations

The transcript names only internal layers (Frontend, Backend, Validation Engine, AI Services, Database, T M3). The user later named GuideStar as the source of approved organizations (DQ-003 answer, 2026-12-04). The AI Services provider, hosting, and data-handling constraints are not stated (DQ-013).

| System | Direction | Protocol | Notes |
|--------|-----------|----------|-------|
| GuideStar | outbound from backend (assumed; mode is DQ-017) | not stated | determines approved organizations (BR-002) |
| AI Services | internal call from backend | not stated | risk scoring, extraction, explanation (T M3) |
| Validation Engine | internal call from backend | not stated | returns pass/fail per rule (T M3) |

## 9. UX / journeys

| Journey | Actor | Steps summary | UX source |
|---------|-------|---------------|-----------|
| J-01 Valid grant | Donor | Log in; submit a valid grant (e.g. $15,000 to an approved organization for a permitted purpose); see Approved, Low Risk | Demo steps 1-2; DAC 1-2 |
| J-02 Invalid grant and explanation | Donor | Submit an invalid grant (amount above $25,000 or unapproved organization); see Rejected, High Risk, failed rules; click Explain Rejection; see AI explanation referencing failed rules | Demo steps 3-4; DAC 3-4 |
| J-03 Natural language submission | Donor | Type a sentence; form auto-populates amount, organization, purpose; donor reviews and submits; same validation applies | Demo step 5; M4 |
| J-04 Audit history | Donor Ops stakeholder (viewer role is DQ-011) | View submissions with outcome, risk level, failed rules | M5 |

```mermaid
flowchart TD
  A[Login] --> B{Entry mode}
  B -->|Form| C[Fill amount / organization / purpose]
  B -->|Natural language| D[Type sentence] --> E[AI extracts 3 fields, auto-populates form] --> F[Donor reviews form]
  C --> G[Donor submits]
  F --> G
  G --> H[Validation Engine: pass/fail per rule]
  H --> I[AI risk assessment]
  H --> J{All rules pass?}
  J -->|Yes| K[Approved]
  J -->|No| L[Rejected + failed rules]
  L --> M[Explain Rejection: AI explanation]
  K --> N[Audit trail]
  L --> N
  I --> N
  N --> O[Audit history view]
```

No wireframes, layouts, or UI copy are given in the transcript; none are defined here.

## 10. NFRs (security, audit, performance)

| NFR ID | Category | Requirement | Target | Source |
|--------|----------|-------------|--------|--------|
| NFR-001 | audit / determinism | Compliance outcomes must be reproducible and auditable, so they cannot depend on a model's judgment. | Same input and rule configuration yields the same outcome | T M3 (Compliance Officer) |
| NFR-002 | configurability | The annual donor limit is a configurable rule, captured before development starts. | Value 500000 (user answer to DQ-001, 2026-12-04) | T M2, OI; user answer |
| NFR-003 | architecture constraint | Layered flow: Next.js Frontend → Spring Boot Backend → Validation Engine → AI Services → Database. | As stated | T M3 |
| NFR-004 | security / performance | Mock login only in current scope (DQ-006). The mock credential must not be hard-coded in committed code or artifacts. Data protection, response time, availability and retention are not stated. | n/a | DQ-006 answer, DQ-011, DQ-013 |

## 11. Assumptions

| ID | Assumption | Owner |
|----|------------|-------|
| ASSUMPTION-001 | "Calendar year" in BR-004 means the calendar year of the submission date. Not stated by the user; confirm at domain review. | Compliance Officer |

## 12. Risks

| ID | Risk | Likelihood | Impact | Mitigation |
|----|------|------------|--------|------------|
| R-001 | Calendar-year reading in BR-004 is an assumption (ASSUMPTION-001) | Low | Medium | Confirm at domain review |
| R-002 | Mock GuideStar matching key is unstated (DQ-017); real GuideStar behavior will differ from the mock | Medium | Medium | Fix the mock key in the plan; revisit when a real API is in scope |
| R-003 | A single keyword "Politics" is a weak test: it can miss "political advocacy" worded differently, or block legitimate purposes (DQ-019) | High | Medium | Confirm match type with Compliance Officer; accept as current scope |
| R-004 | AI explanation or extraction errors could mislead donors or pre-fill wrong values | Medium | Medium | Rely on BR-007/BR-008: same validation path and donor confirmation |
| R-005 | The six sprint components exclude natural language submission, yet the demo requires it (DQ-016) | Medium | Medium | Confirm scope with AI Product Owner |

## 13. Discussion coverage matrix

| Transcript topic | BRD section(s) |
|------------------|----------------|
| M1 problem: manual compliance reviews, manual rejection write-ups | §1 |
| M1 data captured: amount, organization, purpose | FR-002, §7 |
| M1 three capabilities | §1, FR-003, FR-006, FR-007 |
| M2 six features | FR-001..FR-009 |
| M2 four compliance rules, fixed | BR-001..BR-005 |
| M2 annual limit not confirmed, configurable | BR-004, NFR-002, DQ-001, DQ-002 |
| M2 audit trail for every submission | FR-008, BR-009 |
| M3 layered architecture | NFR-003, §3 |
| M3 AI vs deterministic split | BR-006, NFR-001 |
| M3 AI Services scope; validation returns pass/fail; database stores | FR-003, §7, DQ-007 |
| M4 natural language submission | FR-010, FR-011, BR-007, BR-008 |
| M5 six sprint components; validation first | FR-012, §2 |
| M5 audit history contents | FR-009 |
| M6 positive and negative scenarios | FR-004..FR-006, AC-002, AC-003 |
| Demo rehearsal five steps | §9, AC-001..AC-006 |
| Key decisions | BR-005..BR-009 |
| Open items | DQ-001, DQ-002, BR-008 |

## 14. Open questions (DQ-xxx)

| DQ ID | Question | Owner | Blocking |
|-------|----------|-------|----------|
| DQ-001 | **RESOLVED 2026-12-04.** Annual donor limit value = **500000**, set as a configurable rule. Source: user answer in session (midhu.ms). Currency still DQ-014. | — | no |
| DQ-002 | **RESOLVED 2026-12-04.** The donor is the user who logs in to the portal; the period is the calendar year; only Approved grants count toward the limit (Rejected do not); a total of exactly 500000 is allowed. Source: user answers in session. | — | no |
| DQ-003 | **PARTIALLY RESOLVED.** Answered: approved organizations are determined by **GuideStar** (user answer, 2026-12-04). Listing in GuideStar means approved; mock API for now. Residual in DQ-017. | — | see DQ-017 |
| DQ-004 | **RESOLVED 2026-12-04, residual in DQ-019.** The rule is about grants meant for political advocacy; the Validation Engine enforces it by a keyword search for "Politics" (user answers in session). Deterministic, not AI (BR-006). | — | see DQ-019 |
| DQ-005 | **PARTIALLY RESOLVED.** Answered: the risk scale is only **Low** and **High** in the current scope (user answer, 2026-12-04). An Approved grant is always Low (DQ-018). **Still open:** derivation, in DQ-018. | — | see DQ-018 |
| DQ-006 | **RESOLVED for current scope 2026-12-04.** Login is a **mock login** with a single admin account; no roles, registration or password reset were requested. The credential value was given by the user in session and is deliberately not recorded in this BRD; it belongs in non-committed local config. Real authentication is out of current scope. Source: user answer in session. | — | no |
| DQ-017 | **PARTIALLY RESOLVED 2026-12-04.** Answered: an organization listed in GuideStar is approved; GuideStar is a **mock API** for now (user answers in session). **Still open:** what key the mock matches on (name or EIN), and whether "Red Cross" (demo) is in the mock data. | Architect / Compliance Officer | no (mock key can be fixed in the plan) |
| DQ-018 | **RESOLVED 2026-12-04, residual in DQ-020.** The AI risk assessment checks for a keyword such as "POLITICS" and uses AI reasoning to assess the risk of a grant; an Approved grant is always Low (user answers in session). Risk is therefore not a fixed function of the outcome. | — | see DQ-020 |
| DQ-019 | Keyword rule for BR-003: which field is searched (purpose is the only free-text field), is the match case-insensitive, and does it match whole word or substring? As stated, "Politics" would not match "political advocacy" under whole-word matching. The same question applies to the keyword check in the AI risk assessment (the user wrote "POLITICS"). | Compliance Officer | no |
| DQ-020 | AI risk assessment details: (a) which keywords besides POLITICS, and does the keyword check use the same rule as BR-003; (b) which submission fields feed the AI reasoning; (c) can a Rejected grant be Low (the demo examples are all High)? (d) Confirm risk never changes the outcome (BR-006). | AI Product Owner / Compliance Officer | no (the demo examples fix the minimum behavior; see AC-003) |
| DQ-007 | M3 says the database stores "both" the rule pass/fail results and a second item. Which entities are persisted (results, risk, explanation)? | Architect | no |
| DQ-008 | Are "donor", "requester", "grantee" and "user" the same person? Who submits, who is the grantee organization, and does the Compliance Officer use the portal? | AI Product Owner | no |
| DQ-009 | Explain Rejection: is it available only on Rejected submissions, is the explanation stored in the audit trail, and does the user see it only on click? | AI Product Owner | no |
| DQ-010 | Natural language extraction: what happens when a field is missing, ambiguous, or unparseable? Are fields editable before submission? | AI Product Owner | no |
| DQ-011 | Audit trail and history: who may view it (own submissions or all), retention period, and is it read-only? | Donor Operations Manager / Compliance Officer | no |
| DQ-012 | What are the measurable targets for "reduce manual review effort"? | Business Sponsor | no |
| DQ-013 | AI Services provider, hosting, and constraints on sending grant data to the AI service. | Architect | no |
| DQ-014 | Currency: "$" is used throughout. Is USD the only currency? | Compliance Officer | no |
| DQ-015 | What does "Approved" mean operationally: compliance cleared, or grant awarded/paid? Is there any later step? | AI Product Owner | no |
| DQ-016 | Is natural language submission part of this sprint's scope? It is not in the M2 feature list or M5 six components, but it is a demo acceptance step (DAC 5). | AI Product Owner | no |

## 15. Testable acceptance criteria

| AC ID | Criterion | Maps to FR/BR |
|-------|-----------|---------------|
| AC-001 | A user logs in and login succeeds. | FR-001 |
| AC-002 | A valid grant (e.g. $15,000 to an approved organization for a permitted purpose) results in Approved and Low Risk. | FR-004, FR-006, BR-001..BR-003 |
| AC-003 | An invalid grant (e.g. amount above $25,000, or an unapproved organization) results in Rejected and High Risk, with the failed rules listed. | FR-004, FR-005, FR-006, BR-001, BR-002 |
| AC-004 | Clicking Explain Rejection on a rejected grant shows an AI-generated explanation referencing the failed rules. | FR-007 |
| AC-005 | Entering "I want to donate $15,000 to Red Cross for disaster relief." auto-populates amount, organization, and purpose. | FR-010 |
| AC-006 | After auto-population nothing is submitted until the donor reviews and submits; the submission then passes through the same validation as a manual one. | FR-011, BR-007, BR-008 |
| AC-007 | A grant of exactly $25,000 passes BR-001; a grant above $25,000 fails it. | BR-001 |
| AC-008 | Every submission, however entered, has an audit record with outcome and applied rules; the history view shows outcome, risk level, and failed rules. | FR-008, FR-009, BR-009 |
| AC-009 | The same input under the same rule configuration yields the same compliance outcome on repeat; the outcome does not change when AI output changes. | BR-006, NFR-001 |
| AC-010 | The annual donor limit check uses the configured value 500000 per logged-in user, counting only Approved grants in the calendar year. A total of exactly 500000 passes; 500001 fails; a prior Rejected grant does not count. | BR-004 |
| AC-013 | A purpose containing the keyword "Politics" fails BR-003 and the submission is Rejected. Case and match type are pending DQ-019. | BR-003 |
| AC-014 | An Approved grant always shows Low Risk. | FR-006 |
| AC-011 | A mock login with the single admin account succeeds; a wrong credential fails. | FR-001 |
| AC-012 | The risk level shown is only Low or High. | FR-006 |

## 16. Traceability to sources

| Artifact | Path | Version/date |
|----------|------|--------------|
| Transcript | Docs-Usecase/ai_factory_workshop_transcript.md | as read 2026-12-04 (6,982 bytes) |
| Stakeholder answers | User (midhu.ms), session message 2026-12-04, DQ-001..006 | 2026-12-04 |
| Legacy doc | none supplied | n/a. An earlier BRD at this path was built from different sources (`Grant Compliance Intelligence Transcript.docx`, a v0.4 requirements docx) and is no longer present. Nothing was carried over from it |

### Test strategy (module level)

| Level | Coverage |
|-------|----------|
| Unit | Each rule in the Validation Engine (BR-001..BR-004), boundary at $25,000, rule-result outcome mapping (FR-003, FR-004) |
| Integration | Frontend → Backend → Validation Engine → AI Services → Database; audit record written per submission (FR-008); validation path identical for form and NL entry (BR-007) |
| E2E | The five demo steps, AC-001..AC-006 |
| AI-specific | Explanation references failed rules (AC-004); extraction of the three fields (AC-005); AI output never changes compliance outcome (AC-009) |

---

## Governance

- Every FR/BR needs `source_path` + `source_locator`. Inferences need DQ-ids.
- Do not mark **Accepted** without domain review.
- Conflicts: register `BLOCKED_CONFLICT` and escalate. None found within the transcript.

**Output path:** `artifacts/brd/donor-grant-compliance-portal-BRD-draft.md`

**Next command after Accepted:** `/plan-sprint`
