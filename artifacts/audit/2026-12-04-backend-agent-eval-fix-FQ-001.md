# Agent Audit — /close-eval-gaps — backend-agent eval fix FQ-001

> Aligns with `docs/harness/progress.md`. No secrets, credentials, or PHI/PII.

| Field | Value |
|-------|-------|
| **Date** | 2026-12-04 |
| **Command / Agent** | /close-eval-gaps (inner loop of /run-eval) / backend-agent |
| **Iteration** | 1 of 3 |
| **Validation** | TC-API-069 passes; full suite 107 run, 0 fail; JaCoCo met; live check pass |

## What
- Modified `modules/api/src/main/java/com/grantcompliance/portal/config/AuthProperties.java`: added `@Pattern` (rejects values starting with `${`) and explicit messages "GRANT_AUTH_USERNAME must be set" / "GRANT_AUTH_PASSWORD must be set" on `@NotBlank`.
- Modified `modules/api/src/main/resources/application.yml`: comment only (clarified how startup fails). Credential lines unchanged.
- No test files, pom.xml, JaCoCo config, or modules/ui touched.

## Why
- FQ-001 (P0): unset env vars left the literal `${GRANT_AUTH_*}` text, which passed `@NotBlank` and worked as a credential. NFR-004 / DQ-006 forbid any fallback credential. Defect: `artifacts/issues/2026-12-04-e2e-failure.md`; failing case TC-API-069.
- An empty default (`${GRANT_AUTH_USERNAME:}`) was tried first and reverted: TC-API-043 (`AuthPropertiesNoDefaultTest`) pins the exact yaml text without a default, and tests must not be changed.

## How
- Validation-only fix in the properties binder. Rejected values are placeholder text or blank, so error output carries no real credential.
- Commands (cwd modules/api): `mvn -B -ntp -Dtest=StartupCredentialsTest test`; `mvn -B -ntp verify`; live run of the built jar on port 8080.

## Validation
| Check | Result | Evidence |
|-------|--------|----------|
| Inputs complete | pass | defect file, failing test read |
| TC-API-069 | before fail, after pass | 1 run, 0 fail |
| Full suite | before 107 run / 1 fail; after 107 run / 0 fail / 0 error / 0 skip | `mvn verify` |
| JaCoCo | check met (line gate 0.70); line 441/456 = 97%, branch 81/92 = 88% | `target/site/jacoco/jacoco.csv` |
| Live (a) unset env | exit 1, message names GRANT_AUTH_USERNAME, never listened | port 8080 |
| Live (b) random env | health 200, login 200, literal-placeholder login 401 | port 8080, then stopped, 8080 free |
| Scope allowlist | pass | only modules/api/** and artifacts/** |

## Behavior provenance
| behavior_id | statement | source | confidence |
|-------------|-----------|--------|------------|
| NFR-004 | No fallback credential; startup fails when credentials unset | `artifacts/brd/donor-grant-compliance-portal-BRD-draft.md` NFR-004 | cited |
| DQ-006 | Credentials via env only, no default | BRD DQ-006; TC-API-069 | cited |
| FR-001 | Mock login uses configured credentials | BRD FR-001 | cited |

## Open items
- None for FQ-001. Other eval findings are not auto-fixable and were not touched.

## Next command
`/run-eval` (re-verify)

**Output path:** `artifacts/audit/2026-12-04-backend-agent-eval-fix-FQ-001.md`
