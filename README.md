# Grant Compliance Intelligence Platform

An ontology-driven platform that supports compliance review of Donor-Advised Fund (DAF) grant recommendations, modeled on the Vanguard Charitable grant approval process.

> **Status:** Initial scaffold. Rules and thresholds are illustrative and must be validated by Compliance and Legal before any production use.

## Purpose

Donors recommend grants from their funds to charities. Before money moves, each request must be checked against IRS requirements, internal policy, and sanctions/risk screens. Today much of this is manual and inconsistent. This project defines a shared domain model and a transparent rule set so that checks are automated where safe, and explained and routed to human reviewers where not.

## Project Documents

| File | Contents |
|------|----------|
| [problem-statement.md](problem-statement.md) | Business context, pain points, goals, scope, success metrics |
| [ontology.md](ontology.md) | Entities, attributes, relationships, enumerations, lifecycle states |
| [business-rules.md](business-rules.md) | Catalog of compliance rules with IDs, conditions, outcomes, severity |

## Core Entities

`Donor` · `Fund` · `GrantRequest` · `Charity` · `ComplianceRule` · `Reviewer`

## High-Level Flow

```
Donor submits GrantRequest
        │
        ▼
Validate Fund & Donor standing ──► Verify Charity eligibility
        │                                   │
        └──────────────┬────────────────────┘
                       ▼
          Evaluate ComplianceRules
        ┌──────────────┼───────────────┐
        ▼              ▼               ▼
   Auto-approve   Route to Reviewer   Auto-reject
        │              │               │
        └──────► Decision + audit trail ◄┘
                       │
                       ▼
                Payment released
```

## Planned Structure

```
grant-compliance-intelligence-platform/
├── README.md
├── problem-statement.md
├── ontology.md
├── business-rules.md
├── data/            # sample/synthetic data only (future)
├── rules-engine/    # machine-readable rule definitions (future)
└── docs/            # architecture, decisions (future)
```

## Guiding Principles

1. **Explainability:** every decision cites the rules that produced it.
2. **Human in the loop:** ambiguous or high-risk cases always go to a Reviewer.
3. **Auditability:** immutable record of inputs, rule versions, and outcomes.
4. **Data minimization:** no government IDs, card numbers, or similar sensitive identifiers in this platform's data model or sample data. Use synthetic data only during development.
5. **Rules as data:** rules are versioned and effective-dated, not hard-coded.

## Next Steps

- [ ] Validate rule catalog with Compliance/Legal
- [ ] Define data sources (charity eligibility, sanctions lists)
- [ ] Draft machine-readable rule schema
- [ ] Build synthetic dataset and first rule-evaluation prototype
- [ ] Design reviewer workbench and audit log
