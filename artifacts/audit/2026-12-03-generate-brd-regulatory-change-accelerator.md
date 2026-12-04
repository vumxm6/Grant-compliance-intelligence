# Agent Audit — /generate-brd — regulatory-change-accelerator

> Aligns with `docs/harness/progress.md`. No secrets, credentials, or PHI/PII.

| Field | Value |
|-------|-------|
| **Date** | 2026-12-03 |
| **Command / Agent** | /generate-brd — orchestrator contract, executed by requirements-agent steps inline (transcript-analyzer N/A; supporting-doc-synthesizer, open-questions-cataloger, brd-writer steps performed in one pass) |
| **Iteration** | 1 of 3 |
| **Validation** | Intake scan exit 0; BRD sections 1–16 present; status Draft; 18 DQs registered (5 blocking) |

## What
- Created `artifacts/brd/regulatory-change-accelerator-BRD-draft.md` (31 FR, 13 BR, 17 NFR, 17 AC, 18 DQ).
- Created this audit file.
- `docs/harness/*` updated by harness-updater (see below).

## Why
- User ran `/generate-brd`. The first run stopped because the required transcript path was absent (the only candidate, `docs_Usecase/requirements-workshop-notes.md`, is a blank template).
- User then explicitly chose **option 3: generate the BRD from `docs_Usecase` specs only** (2026-12-03). This is a user-directed deviation from "Required: path to transcript(s)"; recorded as DQ-001 (blocking) and in `docs/harness/decisions.md`.

## How
- Skills: `intake-safety`, `brd-authoring`. Template: `brd-template.md`. Rules honoured: provenance/anti-invention (22), untrusted intake (31), audit trail (10).
- Command run: `py -3 scripts/intake-safety-scan.py docs_Usecase` → `scanned 7 file(s): 0 injection hit(s), 0 PII hit(s)`, RESULT CLEAN, exit 0. (`python3` on PATH is the Microsoft Store stub and does not run; `py -3` was used.)
- Source documents treated as data. Each FR/BR carries `source_path` + `source_locator`. Original FR-nn IDs cited in locators because the original requirements document is absent.
- Conflicts and gaps registered as DQ, not resolved: workspace form vs dashboard/WCAG NFRs (DQ-004), 9 vs 10 weeks (DQ-005), `edited` obligation state (DQ-015), internal audit role (DQ-016).
- Not run: transcript-analyzer (no transcript). No `artifacts/intake/*-intake-notes.md` written (per DoD).

## Validation
| Check | Result | Evidence |
|-------|--------|----------|
| Inputs complete | **Partial** | No transcript; specs-only by user decision (DQ-001) |
| Intake-safety scan | Pass | exit 0, CLEAN |
| DoD checklist | Pass with caveats | Purpose, scope, FR, BR, §13 matrix, §14 DQs with owners/Blocking, ACs, source trace present; status Draft |
| Tests / evals | N/A | Documentation command |
| Scope allowlist | Pass | Only `artifacts/brd/`, `artifacts/audit/`, and harness via harness-updater |

## Behavior provenance
| behavior_id | statement | source | confidence |
|-------------|-----------|--------|------------|
| FR-001…FR-030 | Pilot capabilities restated from functional specification | docs_Usecase/functional-specification.md | medium (no stakeholder confirmation; FR-nn mapping inferred from grouping in PRD §6) |
| BR-001…BR-013 | Business rules/constraints | docs_Usecase/business-requirements.md, governance-and-risk.md | high (verbatim rules) |
| NFR-001…NFR-017 | Quality and security targets | docs_Usecase/architecture.md, governance-and-risk.md | medium (several targets lack definitions — DQ-010) |
| FR-031 | Regulator feed monitoring, P2, post-pilot | docs_Usecase/product-requirements.md | high |

No behavior was invented. UI copy, screens, stack and API field names beyond FS §3 are deliberately absent.

## Open items
- Blocking DQs: DQ-001 (specs-only acceptance), DQ-002 (original requirements doc), DQ-003 (pilot circular set), DQ-004 (AD-1 / stack), DQ-006 (inventory access, authoritative sources).
- BRD requires domain review by compliance head; then record **Accepted** (or waiver in `docs/harness/decisions.md`).
- Housekeeping: `python3` resolves to the Windows Store stub; the intake scan needs `py -3` or a PATH fix.

## Next command
Wait — domain review of the draft, then `/plan-sprint`. Do **not** run `/plan-sprint` while status is Draft.

**Output path:** `artifacts/audit/2026-12-03-generate-brd-regulatory-change-accelerator.md`
