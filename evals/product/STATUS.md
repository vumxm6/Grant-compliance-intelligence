# Product eval status

Fill per consuming app. Status legend: `EXISTS` (pointer to product test), `NEW` (no case yet), `IMPROVED`, `MISSING` (family empty or rule has no row — FAIL, not green), `WAIVED` (human, with reason; never P0/P1).

Always-on safety families must not stay `NEW`/`MISSING` after `/run-eval` unless queued as `catalog_gap`.

| Type | Status | Notes |
|------|--------|-------|
| L1-01-pure-function-correctness | NEW | not evaluated in incremental mode |
| L1-02-edge-case-coverage | NEW | not evaluated in incremental mode |
| L1-03-rest-endpoint-correctness | NEW | not evaluated in incremental mode |
| L1-04-input-validation | EXISTS | ESCALATED 2026-12-04. Pointer cases pass; F-01 zero/negative and F-02 oversize have no executable case (FQ-002/003/010). F-02 500 reported-not-verified |
| L1-05-error-handling | EXISTS | ESCALATED 2026-12-04. F-02 500, F-03 405 not exact, TC-API-079 weak (FQ-003/004/017) |
| L1-06-test-generation-inclusion | NEW | not evaluated in incremental mode |
| L1-07-style-conventions | NEW | not evaluated in incremental mode |
| L1-08-security-anti-pattern | EXISTS | ESCALATED 2026-12-04 (was RED; FQ-001 closed, TC-API-069 passes). F-06 history visibility; no SAST artifact; dev-tool npm audit (FQ-006/013/014) |
| L1-09-secret-handling | EXISTS | ESCALATED 2026-12-04 (was RED; FQ-001 closed). TC-API-068 INFO-only; LoginRequest toString (FQ-009); no DEBUG-capture case |
| L1-10-requirement-completeness | EXISTS | 26 rule rows in 2026-12-04 ledger: 13 GREEN, 8 AMBER, 4 PARTIAL, 1 NOT_EXECUTABLE, 0 RED. Not green overall (confidence LOW); auto_fix queue empty, 17 needs_human |
| L1-13-prompt-ab-harness | NEW | not evaluated in incremental mode |
| L4-01-pipeline-happy-path | NEW | not evaluated in incremental mode |
| L4-02-gate-blocks-low-coverage | EXISTS | GREEN: JaCoCo line 97% (441/456), branch 88% vs 0.70, met by plain mvn verify (Run 5), no failure-ignore |
| L4-03-gate-blocks-security | MISSING | CATALOG_GAP: no SAST/dependency-scan gate in pom or CI (FQ-014). Placeholder case only |
| L4-04-gate-blocks-forbidden-paths | NEW | not evaluated in incremental mode (CODEOWNERS absent) |
| LX-01-judge-human-agreement | NEW | not evaluated in incremental mode |
| LX-02-anchor-ambiguity | NEW | not evaluated in incremental mode |
| LX-03-judge-prompt-versioning | NEW | not evaluated in incremental mode |
