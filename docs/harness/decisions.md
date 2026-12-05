# Harness Decisions (append-only)

| Date | Decision | Owner | Notes |
|------|----------|-------|-------|
| 2026-11-08 | No packs overlay. Packs were removed; this starter kit does not ship a packs/ directory. | Workshop kit | Supersedes any row that keeps packs as current policy. |
| 2026-12-04 | BRD `artifacts/brd/donor-grant-compliance-portal-BRD-draft.md` v0.5 Accepted. | User (midhu.ms), instructed in session | Accepted with DQ-023 (annual limit period/boundary) and DQ-024 (risk-level derivation) deferred by user, unanswered. Stakeholder answers carried from v0.4 have no named respondent (DQ-022, non-blocking). |
| 2026-12-04 | BRD `artifacts/brd/donor-grant-compliance-portal-BRD-draft.md` v0.4 (built from `Docs-Usecase/ai_factory_workshop_transcript.md`) Accepted. Supersedes the earlier v0.5 row above, which covered a different, lost BRD. | User (midhu.ms), instructed in session | Accepted with non-blocking DQs open: DQ-014 (currency), DQ-017 (mock GuideStar matching key), DQ-019 (keyword match rules), DQ-020 (AI risk details), plus DQ-007..013, 015, 016. DQ-001..006, 018 resolved by user answers in session; ASSUMPTION-001 (calendar year of submission date) unconfirmed. No named stakeholder confirmed the answers. |
| 2026-12-04 | Sprint plan `artifacts/sprints/S1-plan.md` Approved. | User (midhu.ms), instructed in session | Approved as written, with gaps open: G-04 (config.yaml placeholders) and G-05 (no UI design) block implement-* steps; G-01 (architecture proposal conflicts with BRD v0.4) not resolved; ASSUMPTION-S1-01..05 unconfirmed. |
| 2026-12-04 | Test package `docs/quality/test-package-review.md` (S1 whole slice, 155 cases, coverage PASS 26/26 rules, 14/14 AC) Approved. | User (midhu.ms), instructed in session | Approved with known limits: TC-UI-035..055 cover SP-10/SP-11 UI that is not built and cannot run; 13 blocked cases (TC-BLK-001..013) are open decisions; findings F-01..F-08 unfixed; new DQ-TC-01, DQ-TC-02 not yet in the BRD. Releases `/run-tests` only. |

Do not overwrite prior rows. Supersede with a new row.

Common waivers: BRD Accepted, plan Approved, test-package Approved, intake PII redaction.
