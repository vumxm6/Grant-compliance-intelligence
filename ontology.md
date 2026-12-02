# Ontology

Domain model for the Grant Compliance Intelligence Platform. Attributes are illustrative and intentionally exclude sensitive identifiers (no government IDs, card numbers, etc.).

## 1. Entity Overview

```
Donor ──owns/advises──► Fund ◄──funds── GrantRequest ──to──► Charity
                                            │
                          evaluated by ─────┤───── reviewed by
                                            ▼               ▼
                                     ComplianceRule      Reviewer
```

## 2. Entities

### 2.1 Donor
The individual or entity that establishes a fund and holds advisory privileges.

| Attribute | Type | Notes |
|-----------|------|-------|
| donorId | string | Internal surrogate key |
| donorType | enum | `INDIVIDUAL`, `FAMILY`, `CORPORATE`, `FOUNDATION` |
| displayName | string | |
| standingStatus | enum | `GOOD_STANDING`, `RESTRICTED`, `SUSPENDED` |
| riskTier | enum | `LOW`, `MEDIUM`, `HIGH` |
| screeningStatus | enum | `CLEAR`, `POTENTIAL_MATCH`, `CONFIRMED_MATCH` |
| lastScreenedAt | datetime | |

### 2.2 Fund
A charitable account (DAF) holding assets, with advisory privileges assigned to one or more donors.

| Attribute | Type | Notes |
|-----------|------|-------|
| fundId | string | |
| fundName | string | |
| status | enum | `ACTIVE`, `DORMANT`, `FROZEN`, `CLOSED` |
| availableBalance | decimal | Net of pending grants |
| currency | string | ISO 4217 |
| openedDate | date | |
| lastActivityDate | date | Used for inactivity policy |
| restrictions | list | Fund-level grant restrictions, if any |

### 2.3 GrantRequest
A donor's recommendation that a fund make a grant to a charity org.

| Attribute | Type | Notes |
|-----------|------|-------|
| grantRequestId | string | |
| fundId | ref | → Fund |
| donorId | ref | → Donor (recommending) |
| charityId | ref | → Charity |
| amount | decimal | |
| currency | string | |
| purpose | enum/text | `GENERAL_SUPPORT`, `PROGRAM`, `CAPITAL`, `OTHER` + free text |
| recognition | enum | `NAMED`, `ANONYMOUS` |
| recurrence | enum | `ONE_TIME`, `RECURRING` |
| donorStatement | text | Any stated intent, e.g. pledge/benefit language (screened) |
| submittedAt | datetime | |
| status | enum | See lifecycle §4 |
| riskScore | decimal | 0–100, derived |
| decision | enum | `APPROVED`, `REJECTED`, `PENDING_INFO`, `ESCALATED` |
| decisionRationale | list | Rule evaluation results |

### 2.4 Charity
The grant recipient organization.

| Attribute | Type | Notes |
|-----------|------|-------|
| charityId | string | Internal key |
| legalName | string | |
| taxExemptStatus | enum | `PUBLIC_CHARITY`, `PRIVATE_FOUNDATION`, `NOT_ELIGIBLE`, `REVOKED`, `UNKNOWN` |
| eligibilityVerifiedAt | datetime | Freshness for rule checks |
| organizationType | enum | `DOMESTIC`, `FOREIGN`, `FISCALLY_SPONSORED`, `RELIGIOUS`, `GOVERNMENTAL` |
| country | string | ISO 3166 |
| sanctionsStatus | enum | `CLEAR`, `POTENTIAL_MATCH`, `CONFIRMED_MATCH` |
| watchlistFlags | list | Internal adverse indicators |
| historicalGrantCount | int | Prior successful grants |

### 2.5 ComplianceRule
A versioned, effective-dated policy check.

| Attribute | Type | Notes |
|-----------|------|-------|
| ruleId | string | e.g. `BR-CHR-001` |
| name | string | |
| category | enum | `FUND`, `DONOR`, `CHARITY`, `GRANT`, `SCREENING`, `PROHIBITED_BENEFIT` |
| description | text | Plain-language statement |
| condition | expression | Machine-evaluable predicate |
| outcome | enum | `PASS`, `FAIL_REJECT`, `FAIL_ESCALATE`, `WARN` |
| severity | enum | `LOW`, `MEDIUM`, `HIGH`, `CRITICAL` |
| authority | enum | `REGULATORY`, `INTERNAL_POLICY` |
| version | string | |
| effectiveFrom / effectiveTo | date | |
| owner | string | Accountable compliance owner (role) |

### 2.6 Reviewer
A person authorized to review and decide on escalated grants.

| Attribute | Type | Notes |
|-----------|------|-------|
| reviewerId | string | |
| displayName | string | |
| role | enum | `GRANT_ANALYST`, `SENIOR_REVIEWER`, `COMPLIANCE_OFFICER` |
| approvalLimit | decimal | Max grant amount they may approve |
| specialties | list | e.g. `FOREIGN`, `SANCTIONS`, `COMPLEX_BENEFIT` |
| active | boolean | |
| currentWorkload | int | Open cases |

## 3. Relationships

| Subject | Predicate | Object | Cardinality |
|---------|-----------|--------|-------------|
| Donor | `hasAdvisoryPrivilegesOn` | Fund | many-to-many |
| Fund | `receives` | GrantRequest | 1 → many |
| Donor | `submits` | GrantRequest | 1 → many |
| GrantRequest | `isAddressedTo` | Charity | many → 1 |
| GrantRequest | `isEvaluatedAgainst` | ComplianceRule | many-to-many (via RuleEvaluation) |
| GrantRequest | `isReviewedBy` | Reviewer | many → 0..many (via ReviewAction) |
| ComplianceRule | `appliesTo` | Entity type | many-to-many |
| Reviewer | `canOverride` | ComplianceRule outcome | per role/policy |

### Association entities

**RuleEvaluation**: `grantRequestId`, `ruleId`, `ruleVersion`, `result`, `evidence`, `evaluatedAt`

**ReviewAction**: `grantRequestId`, `reviewerId`, `action` (`APPROVE`, `REJECT`, `REQUEST_INFO`, `ESCALATE`, `OVERRIDE`), `comment`, `timestamp`

## 4. GrantRequest Lifecycle

```
SUBMITTED → VALIDATING → RULES_EVALUATED ─┬─► AUTO_APPROVED ─┐
                                          ├─► IN_REVIEW ─────┼─► APPROVED → PAID
                                          │        │         │
                                          │        ├─► PENDING_INFO ─► IN_REVIEW
                                          │        └─► ESCALATED
                                          └─► AUTO_REJECTED ─┴─► REJECTED
```

Terminal states: `PAID`, `REJECTED`, `WITHDRAWN`.

## 5. Derived Concepts

- **Risk score:** combines donor risk tier, charity risk indicators, amount relative to norms, and rule warnings.
- **Eligible charity:** `taxExemptStatus = PUBLIC_CHARITY`, verified within freshness window, sanctions `CLEAR`.
- **Prohibited benefit indicator:** any signal that the donor or related party receives goods, services, or an obligation-satisfying benefit from the grant.

## 6. Data Handling Notes

- No SSN, national ID, passport, driver's license, tax ID, or card numbers are modeled. Reference charities and donors by internal IDs.
- Use synthetic data in development.
- All entity changes are audit-logged.
