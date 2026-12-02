# Problem Statement

## 1. Context

A donor-advised fund (DAF) sponsor holds charitable assets in funds for donors. Donors have advisory privileges: they *recommend* grants, but the sponsor holds legal control and must ensure every grant complies with tax law and internal policy. For the Vanguard Charitable grant approval process, this means each grant recommendation is reviewed before payment.

## 2. Problem

Grant review combines many checks across disconnected systems: fund balance, donor standing, charity eligibility, prohibited-benefit screening, sanctions/risk screening, and policy limits. Challenges:

- **Manual, inconsistent review:** reviewers apply policy differently; outcomes vary by person and workload.
- **Slow turnaround:** routine grants wait in the same queue as complex ones.
- **Opaque decisions:** it is hard to show *why* a grant was approved, held, or declined.
- **Rules drift:** policy changes are not reliably reflected across tools and training.
- **Weak risk prioritization:** high-risk requests are not reliably surfaced early.
- **Audit burden:** reconstructing a decision for an auditor or regulator is labor-intensive.

## 3. Goals

1. Provide a single, shared domain model (ontology) of the grant process.
2. Express compliance policy as explicit, versioned, testable rules.
3. Auto-approve clearly compliant low-risk grants; auto-reject clearly prohibited ones.
4. Route ambiguous and high-risk grants to the right Reviewer with context and a recommended action.
5. Produce a complete, explainable audit trail for every decision.

## 4. Non-Goals

- Replacing human judgment on complex or high-risk grants.
- Providing legal or tax advice.
- Donor contribution processing, investment management, or tax receipting.
- Storing government identifiers, payment card numbers, or other sensitive personal identifiers.

## 5. Stakeholders

| Stakeholder | Interest |
|-------------|----------|
| Donors / advisors | Fast, predictable grant processing |
| Charities | Timely, correct receipt of funds |
| Reviewers / grant operations | Less rework, clear queues and guidance |
| Compliance & Legal | Consistent policy enforcement, audit readiness |
| Internal Audit / Regulators | Traceable, explainable decisions |
| Technology | Maintainable rules, clean integration points |

## 6. Scope

**In scope:** grant recommendation intake, donor/fund/charity validation, rule evaluation, risk scoring, reviewer routing and decisions, audit logging.

**Out of scope (initially):** payment execution systems, donor-facing UI redesign, international grants requiring expenditure responsibility (flagged and routed to manual handling).

## 7. Key Assumptions

- Grants are generally eligible only to IRS-recognized public charities, subject to policy.
- Charity eligibility and sanctions data are available from authoritative external or internal sources.
- Specific rules and thresholds in this repo are illustrative until validated by Compliance.

## 8. Success Metrics

| Metric | Direction |
|--------|-----------|
| Share of grants decided without manual touch | Increase |
| Median time from request to decision | Decrease |
| Reviewer rework / reopen rate | Decrease |
| Policy-violating grants reaching payment | Zero |
| Time to produce an audit package for a grant | Decrease |
| Decisions with complete rule-level explanation | 100% |

## 9. Risks

| Risk | Mitigation |
|------|------------|
| Incorrect auto-approval | Conservative thresholds, shadow-mode rollout, sampling QA |
| Stale reference data (charity status, sanctions) | Freshness checks; fail to manual review if stale |
| Rule misinterpretation | Compliance sign-off, rule versioning, test cases per rule |
| Model/automation bias in reviewers | Show rule evidence, not just a score |
