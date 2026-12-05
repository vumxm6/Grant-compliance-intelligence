# grant-compliance-api

Spring Boot 3.3.5 / Java 21 API for the donor grant compliance portal (Sprint S1).
Generated under `/implement-api --java`; see `artifacts/sprints/S1-plan.md` and `contracts/openapi/grant-compliance-v1.yaml`.

## Configuration (environment)

| Variable | Required | Purpose |
|---|---|---|
| `GRANT_AUTH_USERNAME` | yes | Mock login username (no default; startup fails when unset) |
| `GRANT_AUTH_PASSWORD` | yes | Mock login password (no default; startup fails when unset) |
| `GRANT_DB_URL` | no | JDBC URL; default in-memory H2 (ASSUMPTION-API-01) |

Copy `.env.example` to `.env` (git-ignored), set values locally, and export them into your shell. Do not commit values.

Other properties (`application.yml`): `grantcompliance.rules.annual-donor-limit` (500000), `grantcompliance.rules.political-keywords`,
`grantcompliance.guidestar.mock.organizations`, `grantcompliance.ai.provider` (`stub`; real provider is open, DQ-013).

## Build and test

Requires JDK 21 and Maven. `mvn test` runs unit tests; `mvn verify` also enforces JaCoCo LINE coverage >= 0.70.
Tests supply their own fixture auth values via test properties.

## Open decisions this module depends on

DQ-API-01 DB product, DQ-API-02 AI-unavailable behavior, DQ-API-03 mock session, DQ-API-04 field limits, DQ-API-05 error envelope,
DQ-API-06 UTC calendar year, DQ-API-08 organization matching, DQ-013 AI provider, DQ-014 currency, DQ-007 audit storage,
DQ-009 explanation persistence, DQ-010 partial extraction, DQ-011 history visibility, DQ-020 risk rules.
