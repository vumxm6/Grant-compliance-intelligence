# Business Requirements Document — Regulatory Change Implementation Accelerator (Pilot)

> Status: **Draft — Pending Domain Review** — do not run `/plan-sprint` until **Accepted** or waiver in `docs/harness/decisions.md`.

| Field | Value |
|-------|-------|
| **BRD ID** | BRD-regulatory-change-accelerator |
| **Version** | 0.1 |
| **Date** | 2026-12-03 |
| **Author** | requirements-agent |
| **Status** | Draft — Pending Domain Review |
| **Sources** | `docs_Usecase/README.md`, `product-requirements.md`, `business-requirements.md`, `functional-specification.md`, `architecture.md`, `governance-and-risk.md`, `requirements-workshop-notes.md` (blank template — no content) |
| **Intake mode** | **Specs-only. No meeting transcript exists.** Chosen by the user (option 3) on 2026-12-03. Every requirement below restates an existing spec; nothing is evidenced by a stakeholder discussion. See DQ-001. |
| **Intake-safety scan** | `scripts/intake-safety-scan.py docs_Usecase` → exit 0, CLEAN (7 files, 0 injection hits, 0 PII hits) |

**Reading notes**
- Priority: **P0 = Must, P1 = Should, P2 = Could** (MoSCoW from `product-requirements.md` §6).
- BRD IDs (FR-001…) are new. The original requirement IDs (FR-01…FR-28, NFR-01…08, DR-, IR-, AC-) are cited in `source_locator`. The original requirements document is **not** in the source set, so the exact FR-nn → statement split is only known where the specs state it (DQ-002).
- Bare `BR-0n` / `C-nn` / `T-nn` / `R-nn` / `DP-n` / `AD-n` / `OI-n` / `Qn` in locators are the source documents' own IDs.

---

## 1. Purpose

- **Problem statement:** Regulatory circulars (RBI, SEBI, IRDAI, tax authority and others) arrive continuously. Each must be interpreted, assessed against systems, implemented, tested and evidenced before its effective date. Today this takes two to four weeks of analysis per circular, relies on a few senior engineers, produces unstructured and sometimes inconsistent interpretations, gives weak clause-to-change-to-test-to-report traceability (audit findings), and, under short effective dates, leads to rushed changes with incomplete regression coverage. *(business-requirements §1; product-requirements §1–2)*
- **Business outcomes:** *(business-requirements §2)*
  - BO-1 Shorten time from circular receipt to an approved impact assessment.
  - BO-2 Improve consistency of interpretation (obligations stored with source reference and SME approval).
  - BO-3 Strengthen audit readiness (evidence packs without manual assembly).
  - BO-4 Reduce regulatory change defects.
  - BO-5 Keep control with accountable people (every output has a recorded human decision).
- **Success metrics:** *(product-requirements §7 — proposals, committed only after baseline is measured)*
  - Impact analysis elapsed time reduced ≥ 50% vs manual baseline.
  - ≥ 90% of SME-approved obligations found without material change.
  - Impact link recall: target agreed at kickoff (**TBD** — DQ-009).
  - 100% of change items linked to clause, test and approval.
  - Evidence pack generated without manual assembly for every pilot circular.
- **Principle:** The platform proposes; named people decide. *(governance §2)*

## 2. Scope / out of scope

| In scope (pilot) | Out of scope |
|----------|--------------|
| One domain: KYC and AML *(PRD §5)* | Other regulatory domains — go to backlog *(PRD §3; R-09)* |
| Ingest and version 2–3 recent (replayed) circulars | Regulator feed monitoring (FR-04) — Could, post-pilot *(PRD §6)* |
| Obligation extraction with source reference and confidence; SME review | Automatic deployment of any change to production *(PRD §3)* |
| Map obligations to a pilot inventory (APIs, data tables, business rules, reports, journeys, test cases) | Filing or submitting regulatory returns *(PRD §3)* |
| Draft gap analysis, user stories, API/rule change proposals, test scenarios | Replacing legal interpretation — legal review stays human *(PRD §3)* |
| Record every reviewer decision (user, time, reason) | Live write-back to Jira, ServiceNow, Git or test tools; read-only + manual export only *(PRD §5; AD-5)* |
| Evidence pack per circular | Production customer data; synthetic or masked only *(PRD §5)* |
| Measure extraction and impact accuracy against labelled examples | Multi-language circulars; English only *(PRD §5)* |
| Dashboard, alerts, CSV export for ticketing | Automatic ticket synchronisation and two-way test-tool integration — post-pilot *(FS §4.9; architecture §7)* |

Pilot length ≈ nine weeks with a go/no-go at the end *(business-requirements §6)* — but see DQ-005 (phase plan sums to ten weeks).

## 3. Actors and systems

| Actor | Role | Systems used |
|-------|------|--------------|
| Compliance SME | Approves, edits, rejects obligations; moves circular to reviewed (DP-1, DP-2) | Review workspace |
| Compliance head | Accountable for obligation approval; owns interpretation, SME time, prompt/model change (DP-6) | Review workspace, prompt changelog |
| Regulatory change manager | Owns pilot backlog and baseline; watches deadlines | Dashboard, alerts |
| Solution architect | Confirms/removes/adds impact links (DP-3); owns impact map | Review workspace, inventory store |
| Business analyst | Responsible for accepting change packages (RACI) | Review workspace |
| Engineering lead | Accountable for accepting change packages (DP-4) | Review workspace |
| QA lead | Approves test scenarios (DP-5); owns regression scope | Review workspace, test repository exports |
| Internal audit | Reads evidence store only; releases/reviews evidence pack (DP-7) | Evidence store |
| Data protection officer | Approves data handling | — (review of controls) |
| IT security | Approves model deployment, data terms, network paths | — |
| Executive sponsor (CCO or equivalent) | Pilot go/no-go | Dashboard (assumed) |
| Operator | Notified on model failure *(FS §5)* | Review workspace / operational channel (**TBD**, DQ-014) |

| System | Role |
|--------|------|
| Accelerator core (intake, versioning, extraction, retrieval, impact, change, evidence services) | Pilot application *(architecture §3)* |
| Approved Claude model deployment | Extraction, impact, change-package generation |
| Inventory sources (API catalogue, schema metadata, rule repository, report definitions, test repository) | Read-only inputs via export files |
| Identity provider (institution's) | Sign-in; role mapping |
| Secrets vault, key management service | Credentials, keys |
| Ticketing (Jira / ServiceNow), test management tool | CSV export / manual import only in pilot |

## 4. Glossary

| Term | Definition | Source |
|------|------------|--------|
| Circular | Regulatory document identified by regulator and number, containing directions | FS §2 |
| Clause | Numbered directive within a circular | FS §2 |
| Obligation | One directive extracted from a clause, with action type, value, applicability | FS §2 |
| Action type | add, change, remove, report, communicate | FS §2 |
| Inventory item | API, data table, business rule, report, journey or test case | FS §2 |
| Impact link | Relationship between an approved obligation and an inventory item with reason and score | FS §2 |
| Change package | Draft set of user stories, API changes, rule changes and test scenarios for one approved obligation | FS §2 |
| Decision | Recorded reviewer action (approve/edit/reject…) with user, time, reason | FS §2 |
| Evidence pack | Exported record for one circular: documents, obligations, decisions, links, versions, change status | FS §2 |
| Readiness score | Share of obligations reviewed, links confirmed and change packages accepted, shown with components | FS §4.9 (weights TBD — OI-2) |
| Prompt changelog | Versioned record of prompt changes with evaluation result | architecture §5; governance §6.4 |

## 5. Functional requirements (FR-xxx)

| FR ID | Statement | Priority | source_path | source_locator |
|-------|-----------|----------|-------------|----------------|
| FR-001 | The system shall accept a circular file (PDF, DOCX or HTML) with metadata, store the original unchanged, and record metadata. Metadata missing from the file is entered by the user and marked user-entered. A record is created in state `received`. | P0 | docs_Usecase/functional-specification.md | §4.1; PRD §6 (FR-01, FR-02) |
| FR-002 | The system shall extract text from the circular, running OCR first for scanned PDFs, and compute a SHA-256 content hash of the source text. | P0 | docs_Usecase/functional-specification.md | §3.1, §4.1; architecture §3 (FR-01, FR-02) |
| FR-003 | The system shall reject a file whose content hash duplicates an existing circular, with a message naming the existing circular, and shall prevent progression past `received` while mandatory metadata is missing. | P0 | docs_Usecase/functional-specification.md | §4.1 Rules, §5 |
| FR-004 | When a new circular's title or number matches an existing circular, the system shall compare clause text with the previous version clause by clause, mark each clause unchanged / changed / new, create a new version linked to the previous one, and send only changed clauses for re-extraction. | P1 | docs_Usecase/functional-specification.md | §4.2; PRD §6 (FR-03) |
| FR-005 | The system shall send the circular text and the current versioned extraction prompt to the approved model deployment, parse the response as a JSON array, validate each item against the obligation schema, reject and log items that fail (with reason), and store valid items as obligations in state `proposed` with clause reference, source quote, action type, value, applicability and confidence. | P0 | docs_Usecase/functional-specification.md | §3.2, §4.3 (FR-05, FR-06) |
| FR-006 | The system shall reject any obligation without a source quote or with an action type outside {add, change, remove, report, communicate}. If a source quote is not found in the circular text, the obligation shall be marked `low` confidence and flagged. | P0 | docs_Usecase/functional-specification.md | §4.3 Rules, §5 |
| FR-007 | If the model returns invalid JSON, the system shall retry once; on a second failure it shall set the circular to `awaiting_review` with an error and notify the operator. | P0 | docs_Usecase/functional-specification.md | §5 |
| FR-008 | A reviewer shall be able to approve, edit (text, value, action type, applicability), reject (reason required), split, merge, and add a free-text note to an obligation. Each action and each newly created record is logged; edits log before and after values. | P0 | docs_Usecase/functional-specification.md | §4.4 (FR-07, FR-09) |
| FR-009 | Obligations with confidence `low` shall be flagged for review before any others. | P1 | docs_Usecase/functional-specification.md | §4.4 Rules (FR-08); PRD §6 |
| FR-010 | A circular shall not move to `reviewed` while any obligation is `proposed`. A rejected obligation cannot be approved; the reviewer must edit and approve a new version. | P0 | docs_Usecase/functional-specification.md | §4.4 Rules, §5; DP-2 |
| FR-011 | The system shall hold an inventory (APIs, data tables, business rules, reports, journeys, test cases) loaded from exports, with relationships and a last-refresh date; if a source is unavailable it shall use the last loaded inventory version and show its date on the dashboard. | P0 | docs_Usecase/architecture.md | §3 Inventory store, §7, §12; FS §5 (FR-10…FR-14) |
| FR-012 | For an approved obligation, the retrieval service shall shortlist inventory candidates by domain tags and keyword match. *(Method not final — OI-1 / AD-2.)* | P0 | docs_Usecase/functional-specification.md | §4.5 step 1; architecture §3, AD-2 |
| FR-013 | The system shall send the approved obligation and shortlist to the model, receive links with a one-sentence reason (referring to the obligation text) and an impact score 1–5, validate each against the impact-link schema, reject any link without a reason, and store valid links as `proposed`. | P0 | docs_Usecase/functional-specification.md | §3.3, §4.5 (FR-10…FR-13) |
| FR-014 | An architect shall be able to confirm a link, remove a link (reason required), or add a link manually (origin `added_by_architect`). Only inventory items in the current inventory version can be linked. | P0 | docs_Usecase/functional-specification.md | §4.5 Architect actions, Rules |
| FR-015 | Where an inventory item feeds another (e.g. rule → report), the system shall show downstream items as a secondary list; these are not confirmed links until an architect confirms them. | P1 | docs_Usecase/functional-specification.md | §4.5 Transitive impact (FR-14) |
| FR-016 | For each approved obligation with confirmed links, the system shall produce a gap analysis: current behaviour (from inventory descriptions/rule definitions), required behaviour (from obligation text), and delta citing inventory items. Where current behaviour is absent the field reads "not found in inventory" and the item appears in the package's open questions. | P0 | docs_Usecase/functional-specification.md | §4.6 (FR-15) |
| FR-017 | The system shall draft a change package in state `draft` containing user stories with acceptance criteria, API change proposals, rule change proposals (from/to values), and open questions. Every user story links to its obligation. | P0 | docs_Usecase/functional-specification.md | §3.4, §4.7 (FR-16, FR-17) |
| FR-018 | Where a report is impacted, the change package shall include a report modification specification. | P1 | docs_Usecase/functional-specification.md | §4.7; PRD §6 (FR-18) |
| FR-019 | The system shall generate a traceability matrix from the links (clause → requirement → inventory item → test scenario → report) and show any missing link as a gap. | P0 | docs_Usecase/functional-specification.md | §4.7 Rules (FR-19) |
| FR-020 | The system shall generate one or more given-when-then test scenarios per acceptance criterion, stored as `draft`. | P0 | docs_Usecase/functional-specification.md | §4.8 (FR-20, FR-21) |
| FR-021 | The system shall match inventory test cases that overlap the confirmed impact links and list impacted items with no matching test case, as a regression scope list. | P0 | docs_Usecase/functional-specification.md | §4.8 steps 2–3 (FR-20…FR-23; exact FR-nn split unknown — DQ-002) |
| FR-022 | Test scenarios shall be exported manually during the pilot and pushed to a test management tool only after QA approval. | P1 | docs_Usecase/functional-specification.md | §4.8 Rules (FR-22) |
| FR-023 | The dashboard shall show circulars grouped by state, effective date, readiness score (with visible components) and open items per team. | P0 | docs_Usecase/functional-specification.md | §4.9 (FR-24) |
| FR-024 | The system shall raise an alert when a circular's effective date is within a configured number of days and readiness is below the configured target. Thresholds are set in configuration. | P1 | docs_Usecase/functional-specification.md | §4.9 (FR-25); architecture §3 Configuration |
| FR-025 | During the pilot, change items shall be exportable as CSV for import into ticketing. Automatic synchronisation is post-pilot. | P1 | docs_Usecase/functional-specification.md | §4.9 (FR-26); architecture §7 |
| FR-026 | Each object type shall have a named approver role; delegation is recorded as a separate decision-log entry. | P0 | docs_Usecase/functional-specification.md | §4.9 (FR-27); governance §3–4 |
| FR-027 | The system shall export an evidence pack per circular: a PDF summary (circular, obligations with decisions, links, change packages, test scenarios, open items); CSVs for obligations, links, decisions and traceability; and a manifest of file hashes, prompt and model version per step, and decision-log entries. | P0 | docs_Usecase/functional-specification.md | §4.10 (FR-28) |
| FR-028 | The system shall write every human decision (approve, edit, reject, add, remove) to an append-only decision log with decision id, object type/id, action, authenticated reviewer, reason (required for reject and edit), UTC timestamp, and before/after values for edits. Entries are never updated or deleted. | P0 | docs_Usecase/functional-specification.md | §3.5; BR-05; C-05 |
| FR-029 | Every stored model-derived output shall record the prompt version, model version and input hash. | P0 | docs_Usecase/functional-specification.md | §6; architecture §1(3), §4; T-06 (NFR-04, NFR-07) |
| FR-030 | The system shall measure precision, recall and F1 (overall and by action type) for obligations and impact links against a labelled set, for each prompt or model version before use on live circulars, and record the result in the prompt changelog. | P0 | docs_Usecase/architecture.md | §5 Evaluation; governance §6.2; PRD §5 |
| FR-031 | Regulator feed monitoring (automatic circular discovery). | P2 | docs_Usecase/product-requirements.md | §6 (FR-04) — **post-pilot, not in pilot scope** |

## 6. Business rules (BR-xxx)

| BR ID | Statement | Priority | source_path | source_locator |
|-------|-----------|----------|-------------|----------------|
| BR-001 | No obligation is used for impact analysis or change work until an authorised SME has approved it. | P0 | docs_Usecase/business-requirements.md | §5 BR-01; C-01 |
| BR-002 | No impact link is used for build work until an architect has confirmed it. | P0 | docs_Usecase/business-requirements.md | §5 BR-02; C-02 |
| BR-003 | Every AI-generated output carries its source reference (clause, quote or inventory item) and a confidence or impact score. | P0 | docs_Usecase/business-requirements.md | §5 BR-03; C-03 |
| BR-004 | An AI-generated change package is "draft" until the accountable owner accepts it. | P0 | docs_Usecase/business-requirements.md | §5 BR-04; C-07 |
| BR-005 | Reviewers can edit or reject any AI output; each action is recorded with user, time and reason. | P0 | docs_Usecase/business-requirements.md | §5 BR-05; C-04 |
| BR-006 | The system never writes to production or source systems during the pilot; no write path exists. | P0 | docs_Usecase/business-requirements.md | §5 BR-06; AD-5; FS §7 |
| BR-007 | Customer personal data and personal identifiers are not sent to any model and are not stored in outputs. | P0 | docs_Usecase/business-requirements.md | §5 BR-07; governance §7; T-02 |
| BR-008 | Circulars and evidence are retained per the institution's record retention policy. | P0 | docs_Usecase/business-requirements.md | §5 BR-08 (period not stated — DQ-012) |
| BR-009 | Only synthetic or masked data is used until the data protection officer records sign-off. | P0 | docs_Usecase/business-requirements.md | §6 Data protection; governance §7 |
| BR-010 | Only an approved Claude deployment is used; no live circular is processed until IT security and compliance confirm the deployment and data terms in writing. | P0 | docs_Usecase/business-requirements.md | §6 Model deployment; R-10 |
| BR-011 | The pilot must not reduce the number of human approvals required by policy. | P0 | docs_Usecase/business-requirements.md | §6 Accountability |
| BR-012 | A change to prompt, model version, shortlist rules or validation rules requires a written reason in the prompt changelog, re-measurement on the labelled set, approval by compliance head and engineering lead (DP-6), and a note to internal audit. | P0 | docs_Usecase/governance-and-risk.md | §6.4; DP-6 |
| BR-013 | No object may skip a decision point (DP-1…DP-7); the state machine enforces this. | P0 | docs_Usecase/governance-and-risk.md | §4 |

## 7. Data

| Entity | Description | Source |
|--------|-------------|--------|
| Circular | circular_id, regulator, title, issue_date, effective_date, source_file, content_hash, version, state (received, extracting, awaiting_review, reviewed, archived) | FS §3.1 |
| Obligation | obligation_id, circular_id, clause_ref, obligation_text, source_quote, applies_to, parameter, value, action_type, confidence (high/medium/low), state (proposed, approved, edited, rejected), model_version, prompt_version | FS §3.2 |
| Impact link | link_id, obligation_id, item_id, category (apis, db_tables, business_rules, reports, journeys, test_cases), reason, impact_score 1–5, origin (proposed_by_model, added_by_architect), state (proposed, confirmed, removed) | FS §3.3 |
| Change package | package_id, obligation_id, user_stories, api_changes, rule_changes, test_scenarios, open_questions, status (draft, accepted_with_edits, accepted, rejected) | FS §3.4 |
| Decision log entry | decision_id, object_type, object_id, action, reviewer, reason, timestamp, before, after — append-only | FS §3.5 |
| Inventory item + relationships + last refresh date | Metadata only; no row-level data | architecture §3, §6 |
| Evidence pack + manifest | PDF, CSVs, manifest with hashes | FS §4.10 |
| Prompt changelog, configuration | Version-controlled | architecture §3, §5 |

Data classification: no personal data stored except reviewer identity in the decision log *(architecture §6)*. Row-level data and customer records are excluded.

## 8. Integrations

| System | Direction | Protocol | Notes |
|--------|-----------|----------|-------|
| Regulator sources | inbound | Manual file upload | Feed monitoring post-pilot (FR-031) |
| API catalogue | inbound | Export file (pilot) | Scheduled read post-pilot *(architecture §7)* |
| Database metadata | inbound | Export of table/column metadata | Metadata only |
| Rule repository | inbound | Export of rule definitions | |
| Report definitions | inbound | Export | |
| Test repository | inbound / outbound | Export; manual import of drafts | Two-way after QA approval, post-pilot |
| Ticketing (Jira or ServiceNow) | outbound | CSV import | Two-way post-pilot; **which tools** — Q4 |
| Source control | outbound | Not used in pilot | PR creation post-pilot |
| Approved Claude deployment | outbound | Approved network path only | JSON in/out, schema-validated; model identifier in configuration |
| Identity provider | inbound | Institution IdP (protocol **TBD**) | Role mapping to approver roles |
| Secrets vault / key management service | internal | — | No secrets in source, logs or prompts |

## 9. UX / journeys

UX source: no mockups or UI copy exist in the source set. Screen layouts, labels and copy **must not be invented**; they await `/generate-ui-design` (and AD-1).

| Journey | Actor | Steps summary | UX source |
|---------|-------|---------------|-----------|
| Circular intake | Operator / SME | Upload → hash → extract → metadata → `received` | FS §4.1 |
| Obligation review | Compliance SME | Review proposals (low confidence first) → approve / edit / reject / split / merge / note → mark reviewed | FS §4.4 |
| Impact confirmation | Architect | Review ranked links and reasons → confirm / remove / add; view transitive list | FS §4.5 |
| Change package review | BA, engineering lead, QA lead | Review drafts → accept / edit / reject; approve tests | FS §4.7–4.8; governance §4 |
| Monitoring | Regulatory change manager | Dashboard, alerts, CSV export | FS §4.9 |
| Audit | Internal audit | Export evidence pack, verify manifest hashes | FS §4.10 |

```mermaid
flowchart TD
  A[Upload circular] --> B[Store original + hash + extract text]
  B --> C[Model proposes obligations: proposed]
  C --> D{SME decision DP-1}
  D -->|approve/edit| E[Approved obligation]
  D -->|reject + reason| X[Rejected]
  E --> F[DP-2 circular reviewed]
  E --> G[Shortlist + model proposes impact links]
  G --> H{Architect DP-3}
  H -->|confirm| I[Confirmed links]
  H -->|remove + reason| Y[Removed]
  I --> J[Gap analysis + draft change package + draft tests]
  J --> K{Owners DP-4 / QA DP-5}
  K --> L[Traceability matrix + test scope]
  L --> M[Evidence pack export DP-7]
```

*(Flow from FS §4 and architecture §4; every step also writes the decision log.)*

## 10. NFRs (security, audit, performance)

| NFR ID | Category | Requirement | Target | Source |
|--------|----------|-------------|--------|--------|
| NFR-001 | performance | Extraction time for a 100-page circular | ≤ 15 minutes | architecture §10 (NFR-01) |
| NFR-002 | performance | Dashboard response | p95 ≤ 3 s at pilot load (pilot load **TBD**, DQ-010) | architecture §10 (NFR-02) |
| NFR-003 | availability | Availability | 99.5% in business hours (hours **TBD**, DQ-010) | architecture §10 (NFR-03) |
| NFR-004 | explainability | Source and model version shown for each output | 100% of outputs | architecture §10 (NFR-04); BR-003 |
| NFR-005 | accessibility | Any web interface meets WCAG 2.1 AA | AA | architecture §10 (NFR-05) |
| NFR-006 | reproducibility | Same input and versions give comparable output, checked by evaluation; same input run three times, differences recorded | Comparable (threshold **TBD**, DQ-010) | architecture §10 (NFR-04, NFR-07); governance §6.2 |
| NFR-007 | security | Sign-in via institution IdP; role-based, least-privilege access (SMEs approve obligations; architects confirm links; engineers/BAs accept packages; QA approves tests; auditors read evidence store only); quarterly access review | RBAC enforced | architecture §8; governance T-05 |
| NFR-008 | security | Encryption at rest and in transit; keys in institution KMS | — | architecture §8 |
| NFR-009 | security | Model API keys and connector credentials in a secrets vault; never in source control, logs or prompts; secret scanning in source control | — | architecture §8; T-04 |
| NFR-010 | security | Model endpoint reached only via approved network paths; outbound traffic limited to the approved deployment | — | architecture §8; T-03 |
| NFR-011 | security | Penetration test completed before any non-synthetic data is loaded | Report on file | architecture §8; T-07 |
| NFR-012 | audit | Access and actions logged with identity, timestamp, object and before/after values; retained per policy | 100% of actions | architecture §8; FS §6 (NFR-07) |
| NFR-013 | integrity | Decision log append-only (no update/delete rights); export hashes in evidence manifest; manifest hashes match exported files | Hash check passes | governance C-05, C-06; FS §7 |
| NFR-014 | data protection | Personal identifiers (government IDs, tax IDs, card numbers, patient records) removed or masked before any model call; sample audit of prompts | 0 identifiers in prompts | governance §7, T-02 |
| NFR-015 | integrity | Model output validated against JSON schema before storage; invalid output rejected | 100% | architecture AD-4; T-01 |
| NFR-016 | maintainability | Model provider, inventory connectors and ticketing integration sit behind interfaces; model identifiers and thresholds in version-controlled configuration | — | architecture §1(5), §3 |
| NFR-017 | stability | Model version pinned; re-measured before any change | — | governance R-06, §6.4 |

Original NFR-06 and NFR-08 are referenced in the specs but not described → DQ-010.

## 11. Assumptions

| ID | Assumption | Owner |
|----|------------|-------|
| ASSUMPTION-001 | Read access exists to API specs, schema metadata, rule definitions, report definitions and test repositories (stated in PRD §8). Carried as an assumption, not a fact. | Architecture lead |
| ASSUMPTION-002 | Circulars are available as text or PDF; scanned documents are converted/OCR'd (PRD §8). | Compliance head |
| ASSUMPTION-003 | SMEs are available during the pilot (PRD §8). | Compliance head |
| ASSUMPTION-004 | IT security and compliance approve the Claude deployment and data terms before any non-synthetic data (PRD §8). | IT security |
| ASSUMPTION-005 | Model risk tier (High/High/Medium/Medium) is proposed only; confirmed by the model risk function before pilot start (governance §6.1). | Model risk function |
| ASSUMPTION-006 | Success-measure targets are proposals, committed only after baselining (PRD §7). | Regulatory change manager |

## 12. Risks

Source: governance §9 (L, I rated 1–5; scores ≥ 12 escalate to the executive sponsor).

| ID | Risk | Likelihood | Impact | Mitigation |
|----|------|------------|--------|------------|
| R-01 | Model misreads a circular and the error passes SME review (score 15) | 3 | 5 | Source-quote check, confidence flag, SME review, evaluation |
| R-02 | Impact link missed, so a change omits a system (12) | 3 | 4 | Measure recall; architect review; manual addition |
| R-03 | Personal data sent to the model (10) | 2 | 5 | Masking; synthetic data; prompt sample audit |
| R-04 | Reviewers accept drafts without proper review (12) | 3 | 4 | Draft status; decision reasons; rejection-rate monitoring |
| R-05 | Inventory export out of date (12) | 4 | 3 | Show refresh date; block links to items absent from current version |
| R-06 | Model update changes output without notice (8) | 2 | 4 | Version pinning; re-measure before change |
| R-07 | Decision log altered or lost (5) | 1 | 5 | Append-only storage; backups; hash check |
| R-08 | Low SME adoption (9) | 3 | 3 | Time committed before kickoff; short sessions; measure review time |
| R-09 | Scope grows beyond pilot domain (6) | 3 | 2 | Scope locked; backlog |
| R-10 | Unapproved model deployment or data terms (10) | 2 | 5 | No live circular before sign-off |

Business-level risks (wrong interpretation accepted, over-reliance on drafts, data leakage, low adoption) map to R-01, R-04, R-03, R-08 *(business-requirements §8)*. Architecture risks (stale inventory, model format change, retrieval miss, log tampering) map to R-05, R-06, R-02, R-07 *(architecture §12)*.

## 13. Discussion coverage matrix

**No transcript exists.** Rows below map each topic in the source documents (not a discussion) to the BRD section where it landed. The blank workshop-notes template contributed no topics.

| Source topic | Source | BRD section(s) |
|--------------|--------|----------------|
| Business problems, objectives, stakeholders | business-requirements §1–3 | §1, §3 |
| As-is / to-be process, process changes | business-requirements §4 | §1, §9, §5 |
| Business rules BR-01…08 | business-requirements §5 | §6 (BR-001…008) |
| Constraints (data, model, accountability, timeline, resources) | business-requirements §6 | §6 (BR-009…011), §2, DQ-005 |
| Benefits and cost considerations | business-requirements §7 | §1; costs not estimated → DQ-013 |
| Pilot goals / non-goals / scope | product-requirements §3, §5 | §1, §2 |
| Features and MoSCoW priorities | product-requirements §6 | §5 priorities |
| Success measures | product-requirements §7 | §1, §15 |
| Assumptions, dependencies | product-requirements §8–9 | §11; dependencies → DQ-006 |
| Release plan (4 phases) | product-requirements §10 | §2, DQ-005 |
| Open questions Q1–Q6 | product-requirements §11 | §14 |
| Data objects | FS §3 | §7 |
| Capabilities 4.1–4.10 | FS §4 | §5 |
| Errors and edge cases | FS §5 | §5 (FR-003, 006, 007, 010, 011) |
| Acceptance criteria / capability tests | FS §7 | §15 |
| Open items OI-1…3 | FS §8 | §14 |
| Components, data flow, model usage | architecture §3–5 | §5, §8, §10 |
| Integrations | architecture §7 | §8 |
| Security and access | architecture §8 | §10 |
| Deployment environments | architecture §9 | DQ-004 |
| Architecture decisions AD-1…5 | architecture §11 | §14, §6 (BR-006), §10 |
| RACI, decision points, controls | governance §3–5 | §3, §6, §10 |
| Model risk management | governance §6 | §5 (FR-030), §6 (BR-012), §10 |
| Data protection | governance §7 | §6, §10 |
| Internal audit deliverables | governance §8 | §5 (FR-027), §3 |
| Risk register | governance §9 | §12 |
| Approvals | business-requirements §9; governance §10 | §14 (DQ-007) |

## 14. Open questions (DQ-xxx)

Blocking = must be resolved before `/plan-sprint` (or before the named gate).

| DQ ID | Question | Owner | Blocking |
|-------|----------|-------|----------|
| DQ-001 | **No transcript.** This BRD restates specs and has no stakeholder-discussion evidence. Does domain review accept specs-only intake, or should the workshop be held and this BRD re-baselined? Record the choice in `docs/harness/decisions.md`. | Compliance head / product owner | **yes** |
| DQ-002 | The original requirements document (source of FR-01…FR-28, NFR-01…08, DR-, IR-, AC-01…06) is not in the source set. Provide it so each BRD FR can carry its exact original ID and statement; confirm the FR-20…FR-23 split (FR-021 regulatory scope vs FR-23 "Could"). | Product owner | **yes** |
| DQ-003 | Pilot domain circulars (Q1): which 2–3 KYC/AML circulars form the replay set, and who supplies labelled obligations and impact links for evaluation? | Compliance head | **yes** |
| DQ-004 | **AD-1:** Is the review workspace a web application or a controlled spreadsheet/file workflow for weeks 1–3? Architecture recommends the controlled workflow first, yet FR-023 (dashboard), NFR-002 (p95 3 s) and NFR-005 (WCAG) assume a web UI. Open-ended; also AD-2 (tags vs keywords vs semantic) and technology stack/language (`.claude/config.yaml` placeholders unfilled). | Solution architect / engineering lead | **yes** |
| DQ-005 | Duration conflict: business-requirements says "about nine weeks"; product-requirements phases sum to 10 weeks (2+3+3+2). Which is authoritative? | Product owner | no |
| DQ-006 | Dependencies needed at week 1 (inventory source access, SME time) — are they confirmed? Which sources are authoritative (Q2)? | Architecture lead; compliance head | **yes** |
| DQ-007 | Approvals all show Pending: BRD (compliance head), data handling (DPO), model deployment and terms (IT security + compliance), governance framework, model risk tier and validation plan. Any non-synthetic data/live circular remains blocked until recorded. | Respective approvers | no (blocks live data only) |
| DQ-008 | Q3: what accuracy threshold triggers lighter SME review? (Note: BR-001 and BR-011 say approvals are not reduced — confirm "lighter" does not conflict.) | Compliance head with SMEs | no |
| DQ-009 | Impact link recall target (PRD §7: "agreed at kickoff") and Q6 manual-baseline measurement method for the ≥ 50% time-reduction claim. | Regulatory change manager; compliance head | no |
| DQ-010 | NFR gaps: NFR-06 and NFR-08 undescribed; define "pilot load", "business hours", and comparability threshold for reproducibility. | Solution architect | no |
| DQ-011 | OI-2: readiness-score components and weights. OI-3 / Q5: file formats and metadata internal audit requires in the evidence pack. OI-1: shortlist method. | Regulatory change manager; internal audit; solution architect | no |
| DQ-012 | BR-008: retention period and scope for circulars and evidence (and whether the append-only log blocks deletion at expiry). | Compliance / records management | no |
| DQ-013 | Costs (model usage, SME/architect time, integration, governance) to be estimated before go/no-go — owner and date unset. | Executive sponsor / change manager | no |
| DQ-014 | Who is the "operator" notified on model failure, and via what channel? Which roles may *upload* circulars? | Product owner | no |
| DQ-015 | An `edited` obligation "is treated as approved once the reviewer confirms it" (FS §4.4). Is there a separate confirm step/state, and do downstream services accept `edited` or only `approved`? Does an edited-after-split/merge record require its own approval? | Compliance head | no |
| DQ-016 | Roles: governance shows internal audit as "Responsible and Accountable" for exporting/reviewing the evidence pack (and DP-7 says released to audit), but NFR-007 says auditors read the evidence store only. Who triggers export and who releases to audit? Delegation rules (FR-026) unspecified. | Internal audit | no |
| DQ-017 | Q4: which ticketing and test tools need integration, and in what CSV format? | Engineering lead | no |
| DQ-018 | Whether the model risk tier/validation plan (governance §6) is a *precondition* to build or only to live circulars; confirm who is the "product owner (to be named)". | Model risk function / sponsor | no |

## 15. Testable acceptance criteria

The source AC-01…AC-06 are referenced but not defined (DQ-002); only AC-02, AC-04 and AC-05 can be inferred from PRD §7. Criteria below derive from FS §7 and PRD §7.

| AC ID | Criterion | Maps to FR/BR |
|-------|-----------|---------------|
| AC-001 | A duplicate file is rejected with a message naming the existing circular; the stored original is byte-identical to the upload. | FR-001, FR-003 |
| AC-002 | Every stored obligation has a source quote that appears in the circular text; an item lacking one is rejected. | FR-005, FR-006, BR-003 |
| AC-003 | A circular cannot be set `reviewed` while any obligation is `proposed`; a rejected obligation cannot be approved. | FR-010, BR-001 |
| AC-004 | Every stored impact link references an existing inventory item in the current version and carries a reason; a link without a reason is rejected. | FR-013, FR-014 |
| AC-005 | No change package can be sent to a source system; no write path exists. | FR-017, BR-004, BR-006 |
| AC-006 | Every acceptance criterion has ≥ 1 test scenario, or a stated reason. | FR-020 |
| AC-007 | Decision-log entries are append-only; an attempt to edit or delete an entry fails. | FR-028, NFR-013 |
| AC-008 | The evidence-pack manifest hashes match the exported files. | FR-027, NFR-013 |
| AC-009 | 100% of change items are linked to a clause, a test and an approval (automated check on the traceability matrix). | FR-019, FR-021 |
| AC-010 | Invalid model JSON triggers one retry, then `awaiting_review` with an error and operator notice; one invalid item does not discard valid items. | FR-007, FR-005 |
| AC-011 | Obligation extraction accuracy: ≥ 90% of SME-approved obligations found without material change on the labelled set (proposal, per ASSUMPTION-006). | FR-030 |
| AC-012 | Every stored output records prompt version, model version and input hash. | FR-029, NFR-004 |
| AC-013 | No personal identifier appears in any sampled model prompt. | BR-007, NFR-014 |
| AC-014 | A 100-page circular completes extraction within 15 minutes. | NFR-001 |
| AC-015 | Evidence pack for each pilot circular is generated without manual assembly. | FR-027 |
| AC-016 | Edit and reject actions without a reason are refused. | FR-008, FR-014, BR-005 |
| AC-017 | When an inventory source is unavailable, the last loaded version is used and its date is shown. | FR-011 |

## 16. Traceability to sources

| Artifact | Path | Version/date |
|----------|------|--------------|
| Transcript | **None — specs-only intake (DQ-001)** | — |
| Workshop notes | `docs_Usecase/requirements-workshop-notes.md` | Blank template; no content |
| Product requirements | `docs_Usecase/product-requirements.md` | v0.1 draft |
| Business requirements | `docs_Usecase/business-requirements.md` | v0.1 draft |
| Functional specification | `docs_Usecase/functional-specification.md` | v0.1 draft |
| Architecture | `docs_Usecase/architecture.md` | v0.1 draft |
| Governance and risk | `docs_Usecase/governance-and-risk.md` | v0.1 draft |
| Index | `docs_Usecase/README.md` | v0.1 draft |

### 16A. Test strategy (outline)

| Level | Scope | Maps to |
|-------|-------|---------|
| Unit | Schema validators (obligation, link, change package), state machines, hash/amendment diff, decision-log append-only guard | FR-003, 005, 006, 010, 028; AC-001…004, 007 |
| Integration | Model call with stubbed responses (valid, invalid JSON, schema-failing items), inventory load, evidence export + manifest hash check | FR-005, 007, 011, 027; AC-008, 010, 017 |
| E2E | Intake → SME review → architect confirmation → change package → evidence pack on synthetic circulars | AC-001…009, 015 |
| Evaluation | Precision/recall/F1 on labelled set, 3-run stability, error classification | FR-030; AC-011; NFR-006 |
| Non-functional | Extraction timing, dashboard p95, accessibility (if web), pen test, prompt PII audit | NFR-001, 002, 005, 011, 014; AC-013, 014 |

Test data: synthetic or masked only (BR-009, DR-03).

---

## Governance

- Every FR/BR carries `source_path` + `source_locator`. No inferences are registered as requirements; ambiguities are DQs.
- Not **Accepted**. Requires domain review (compliance head per business-requirements §9).
- Conflicts registered, not resolved: DQ-004 (workspace form vs dashboard NFRs), DQ-005 (9 vs 10 weeks), DQ-015, DQ-016.
- No FR from silence: UI copy, screens, API field names beyond FS §3, technology stack and deployment topology are deliberately unspecified.

**Output path:** `artifacts/brd/regulatory-change-accelerator-BRD-draft.md`

**Next command after Accepted:** `/plan-sprint`
