# Business Rules

Catalog of compliance rules for the Grant Compliance Intelligence Platform.

> **Disclaimer:** Rules and thresholds below are **illustrative placeholders** modeled on common DAF practice. They are not a statement of Vanguard Charitable's actual policy and are not legal advice. Each rule requires validation and sign-off by Compliance/Legal (see `owner`).

## 1. Rule Conventions

- **ID format:** `BR-<CATEGORY>-<NNN>`
- **Outcomes:**
  - `REJECT`: grant cannot proceed.
  - `ESCALATE`: route to a Reviewer.
  - `WARN`: proceed, but add to risk score and audit trail.
  - `PASS`: condition satisfied.
- **Authority:** `REG` (regulatory/tax law) or `POL` (internal policy).
- **Parameters** in `{braces}` are configurable and effective-dated.
- A request is auto-approved only if **no** rule yields `REJECT` or `ESCALATE` and risk score ≤ `{AUTO_APPROVE_MAX_RISK}`.

## 2. Fund Rules

| ID | Rule | Condition | Outcome | Auth |
|----|------|-----------|---------|------|
| BR-FND-001 | Fund must be active | `Fund.status ≠ ACTIVE` | REJECT | POL |
| BR-FND-002 | Sufficient balance | `GrantRequest.amount > Fund.availableBalance` | REJECT | POL |
| BR-FND-003 | Minimum grant amount | `amount < {MIN_GRANT_AMOUNT}` | REJECT | POL |
| BR-FND-004 | Dormant fund review | `Fund.lastActivityDate` older than `{DORMANCY_MONTHS}` | ESCALATE | POL |
| BR-FND-005 | Fund-level restriction | Grant conflicts with `Fund.restrictions` | REJECT | POL |

## 3. Donor Rules

| ID | Rule | Condition | Outcome | Auth |
|----|------|-----------|---------|------|
| BR-DNR-001 | Donor in good standing | `Donor.standingStatus = SUSPENDED` | REJECT | POL |
| BR-DNR-002 | Restricted donor | `standingStatus = RESTRICTED` | ESCALATE | POL |
| BR-DNR-003 | Advisory privileges | Donor lacks privileges on `Fund` | REJECT | POL |
| BR-DNR-004 | Donor screening current | `lastScreenedAt` older than `{DONOR_SCREEN_DAYS}` | ESCALATE | POL |
| BR-DNR-005 | High-risk donor | `riskTier = HIGH` | ESCALATE | POL |

## 4. Charity Eligibility Rules

| ID | Rule | Condition | Outcome | Auth |
|----|------|-----------|---------|------|
| BR-CHR-001 | Eligible tax-exempt status | `taxExemptStatus ∈ {NOT_ELIGIBLE, REVOKED}` | REJECT | REG |
| BR-CHR-002 | Unknown status | `taxExemptStatus = UNKNOWN` | ESCALATE | REG |
| BR-CHR-003 | Private foundation recipient | `taxExemptStatus = PRIVATE_FOUNDATION` | ESCALATE | REG |
| BR-CHR-004 | Eligibility data freshness | `eligibilityVerifiedAt` older than `{CHARITY_VERIFY_DAYS}` | ESCALATE | POL |
| BR-CHR-005 | Foreign organization | `organizationType = FOREIGN` | ESCALATE | REG |
| BR-CHR-006 | Fiscally sponsored project | `organizationType = FISCALLY_SPONSORED` | ESCALATE | POL |
| BR-CHR-007 | Governmental unit | `organizationType = GOVERNMENTAL` | ESCALATE | REG |
| BR-CHR-008 | Internal watchlist | `watchlistFlags` non-empty | ESCALATE | POL |

## 5. Grant Rules

| ID | Rule | Condition | Outcome | Auth |
|----|------|-----------|---------|------|
| BR-GRT-001 | No grants to individuals | Recipient is not an organization | REJECT | REG |
| BR-GRT-002 | Large grant review | `amount ≥ {LARGE_GRANT_THRESHOLD}` | ESCALATE | POL |
| BR-GRT-003 | Velocity | Donor's grants to the same charity exceed `{VELOCITY_COUNT}` in `{VELOCITY_DAYS}` days | WARN | POL |
| BR-GRT-004 | Unusual amount | Amount far above donor/fund history (`> {ANOMALY_MULTIPLE}` × median) | WARN | POL |
| BR-GRT-005 | First-time charity | `historicalGrantCount = 0` and `amount ≥ {NEW_CHARITY_REVIEW_AMOUNT}` | ESCALATE | POL |
| BR-GRT-006 | Recurring grant re-verification | Recurring request and charity re-verification due | ESCALATE | POL |

## 6. Prohibited Benefit Rules

Grants must not provide the donor or related parties with a more-than-incidental benefit or satisfy a legal obligation.

| ID | Rule | Condition | Outcome | Auth |
|----|------|-----------|---------|------|
| BR-PRB-001 | Pledge fulfillment | `donorStatement` indicates satisfying a pledge or binding obligation | REJECT | REG |
| BR-PRB-002 | Goods/services in return | Statement or attributes indicate tickets, dinners, memberships, auctions, or similar return benefit | ESCALATE | REG |
| BR-PRB-003 | Donor-affiliated charity | Donor or related party is an officer/employee/board member of the charity | ESCALATE | REG |
| BR-PRB-004 | Scholarship to named individual | Purpose targets a specific person (e.g., a relative) | REJECT | REG |
| BR-PRB-005 | Benefit-language detection | Free-text contains benefit/obligation indicators (model-assisted) | ESCALATE | REG |

## 7. Screening Rules

| ID | Rule | Condition | Outcome | Auth |
|----|------|-----------|---------|------|
| BR-SCR-001 | Sanctions confirmed match | Donor or Charity `sanctionsStatus = CONFIRMED_MATCH` | REJECT | REG |
| BR-SCR-002 | Sanctions potential match | `sanctionsStatus = POTENTIAL_MATCH` | ESCALATE | REG |
| BR-SCR-003 | High-risk jurisdiction | `Charity.country` in `{HIGH_RISK_COUNTRIES}` | ESCALATE | REG |
| BR-SCR-004 | Screening data unavailable | Screening service failed or stale | ESCALATE | POL |

## 8. Routing & Authority Rules

| ID | Rule | Logic |
|----|------|-------|
| BR-RTE-001 | Reviewer authority | Assign only to a Reviewer where `approvalLimit ≥ amount` |
| BR-RTE-002 | Specialty match | Foreign → `FOREIGN`; sanctions → `SANCTIONS`; benefit → `COMPLEX_BENEFIT` |
| BR-RTE-003 | Four-eyes | `CRITICAL` severity or amount ≥ `{DUAL_APPROVAL_AMOUNT}` requires two distinct approvers |
| BR-RTE-004 | Segregation of duties | Reviewer must not be the Donor, related party, or have a declared conflict |
| BR-RTE-005 | Overrides | Only `COMPLIANCE_OFFICER` may override an `ESCALATE`; `REJECT` on `REG` rules is non-overridable |
| BR-RTE-006 | SLA | Escalated cases assigned within `{ASSIGN_SLA_HOURS}`; breach alerts supervisor |

## 9. Decision Logic

```
1. Evaluate all active rules (effective-dated) → RuleEvaluation records
2. If any REJECT                → status = AUTO_REJECTED (cite rules)
3. Else if any ESCALATE         → status = IN_REVIEW, route per BR-RTE-*
4. Else compute riskScore from WARNs and entity risk
     riskScore ≤ {AUTO_APPROVE_MAX_RISK} → AUTO_APPROVED
     otherwise                           → IN_REVIEW
5. Log inputs, rule versions, results, and rationale (immutable)
```

## 10. Audit & Governance

- Every decision stores rule IDs, versions, evidence, and timestamps.
- Rule changes require Compliance approval and are effective-dated; prior decisions remain reproducible against the rule version in force.
- Each rule must ship with test cases (pass, fail, edge).
- Periodic QA sampling of auto-approved grants.

## 11. Parameter Registry (to be defined)

`MIN_GRANT_AMOUNT`, `DORMANCY_MONTHS`, `DONOR_SCREEN_DAYS`, `CHARITY_VERIFY_DAYS`, `LARGE_GRANT_THRESHOLD`, `VELOCITY_COUNT`, `VELOCITY_DAYS`, `ANOMALY_MULTIPLE`, `NEW_CHARITY_REVIEW_AMOUNT`, `HIGH_RISK_COUNTRIES`, `DUAL_APPROVAL_AMOUNT`, `ASSIGN_SLA_HOURS`, `AUTO_APPROVE_MAX_RISK`

## 12. Open Questions for Compliance

1. Actual minimum grant and large-grant thresholds?
2. Policy on fiscally sponsored projects and foreign grants (expenditure responsibility)?
3. Source and refresh cadence of charity eligibility and sanctions data?
4. Which rules, if any, may reviewers override, and who approves overrides?
5. Handling of donor-recognition and event-related grants?
