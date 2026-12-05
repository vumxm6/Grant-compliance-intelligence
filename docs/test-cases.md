# Test cases - S1 whole slice (API SP-01..SP-08, UI SP-09..SP-11 design; BRD v0.4 FR-001..FR-012, BR-001..BR-010, NFR-001..NFR-004)

Designed cases only. Not scripts. Date 2026-12-04. Sources: `artifacts/brd/donor-grant-compliance-portal-BRD-draft.md` v0.4 (FR/BR/AC/NFR), `contracts/openapi/grant-compliance-v1.yaml`, Java under `modules/api/src/main/java/com/grantcompliance/portal`, `artifacts/sprints/S1-plan.md`.

This index is the only matrix. No scripts exist yet; nothing here has been run (no JDK in this environment).

Conventions used by every case:
- Base path `/api/v1`. Protected calls carry `Authorization: Bearer <token>` from `POST /api/v1/auth/login` using the fixture login `test-admin` / `test-fixture-secret` (test properties only; never the real credential).
- Today's date comes from an injected fixed `Clock` (UTC, ASSUMPTION-API-09); ids from a fake `IdGenerator`. No sleeps, no random, no wall-clock in tests.
- Defaults: GuideStar mock lists "Red Cross" (ASSUMPTION-S1-04); political keywords ["Politics"] (ASSUMPTION-S1-05); annual limit 500000; AI provider `stub`.
- Error envelope `{code, message}` (ASSUMPTION-API-08). Currency not stated (DQ-014).
- `execution_layer`: unit cases are layer `api` (no HTTP, class-level) unless noted `IT` (Spring Boot + H2 + MockMvc).

## Index

| case_id | title | rule_ids (FR/BR/NFR) | AC | kind | execution_layer | target class (designed) | status | assumption |
|---------|-------|----------------------|----|------|-----------------|-------------------------|--------|------------|
| TC-API-001 | Amount exactly 25000 passes BR-001 | BR-001 | AC-007 | boundary | api | AmountLimitRule | designed | - |
| TC-API-002 | Amount 25000.01 fails BR-001 | BR-001 | AC-007 | negative | api | AmountLimitRule | designed | - |
| TC-API-003 | Listed organization "Red Cross" passes BR-002 | BR-002 | AC-002 | positive | api | ApprovedOrganizationRule | designed | ASSUMPTION-S1-04 |
| TC-API-004 | Unlisted organization fails BR-002 | BR-002 | AC-003 | negative | api | ApprovedOrganizationRule | designed | ASSUMPTION-S1-04 |
| TC-API-005 | Purpose containing "Politics" fails BR-003 | BR-003 | AC-013 | negative | api | PoliticsKeywordRule | designed | ASSUMPTION-S1-05 |
| TC-API-006 | "geopolitics campaign" (lower case, inside a word) fails BR-003 | BR-003 | AC-013 | negative | api | PoliticsKeywordRule | designed | ASSUMPTION-S1-05, DQ-019 |
| TC-API-007 | Purpose "disaster relief" passes BR-003 | BR-003 | AC-002 | positive | api | PoliticsKeywordRule | designed | - |
| TC-API-008 | Prior approved 400000 + 100000 = 500000 passes BR-004 | BR-004 | AC-010 | boundary | api | AnnualDonorLimitRule | designed | ASSUMPTION-001 |
| TC-API-009 | Prior approved 400000 + 100001 fails BR-004 | BR-004 | AC-010 | negative | api | AnnualDonorLimitRule | designed | ASSUMPTION-001 |
| TC-API-010 | No prior grants passes BR-004 | BR-004 | AC-010 | positive | api | AnnualDonorLimitRule | designed | - |
| TC-API-011 | Prior Rejected grant is not counted | BR-004 | AC-010 | negative | IT | AnnualDonorLimitRule + GrantSubmissionQueryRepository | designed | - |
| TC-API-012 | Previous-year approved grant not counted (calendar year) | BR-004 | AC-010 | boundary | IT | AnnualDonorLimitRule + GrantSubmissionQueryRepository | designed | ASSUMPTION-001, ASSUMPTION-API-09 |
| TC-API-013 | Another donor's approved grants not counted | BR-004 | AC-010 | negative | IT | AnnualDonorLimitRule + GrantSubmissionQueryRepository | designed | - |
| TC-API-014 | All rules pass => Approved | FR-003, FR-004, BR-005 | AC-002 | positive | api | ValidationEngine | designed | - |
| TC-API-015 | Failing rule => Rejected, failed rules with ids and details | FR-004, FR-005 | AC-003 | negative | api | ValidationEngine | designed | - |
| TC-API-016 | All four rules evaluated even when the first fails | FR-003 | AC-003 | negative | api | ValidationEngine | designed | - |
| TC-API-017 | Same input twice => identical outcome and results | NFR-001, BR-006 | AC-009 | positive | api | ValidationEngine | designed | - |
| TC-API-018 | validation package has no dependency on ai package | NFR-001, BR-006, FR-012 | AC-009 | gate | api | validation package (reflection) | designed | - |
| TC-API-019 | AI throws or changes answer => outcome unchanged | BR-006 | AC-009 | negative | api | SubmissionOrchestrator | designed | - |
| TC-API-020 | Approved => Low even if AI would say High | BR-010 | AC-014 | negative | api | RiskAssessmentService | designed | - |
| TC-API-021 | Rejected + AI High => High | FR-006 | AC-003 | positive | api | RiskAssessmentService | designed | ASSUMPTION-API-05/06 |
| TC-API-022 | Rejected + politics keyword => High without AI call | FR-006 | AC-013 | positive | api | RiskAssessmentService | designed | ASSUMPTION-API-06 |
| TC-API-023 | Rejected + AI unavailable => riskLevel absent, outcome Rejected | FR-006, BR-006 | AC-003 | negative | api | RiskAssessmentService | designed | ASSUMPTION-API-02 (DQ-API-02) |
| TC-API-024 | Risk label only Low or High | FR-006, BR-010 | AC-012 | gate | api | RiskLevel / SubmissionOrchestrator | designed | - |
| TC-API-025 | Explanation references each failed rule id | FR-007 | AC-004 | positive | IT | RejectionExplanationController | designed | ASSUMPTION-API-04 |
| TC-API-026 | Explain Approved submission => 409 NOT_REJECTED | FR-007 | AC-004 | negative | IT | RejectionExplanationController | designed | ASSUMPTION-API-08 (DQ-009) |
| TC-API-027 | Explain unknown id => 404 NOT_FOUND | FR-007 | AC-004 | negative | IT | RejectionExplanationController | designed | ASSUMPTION-API-08 |
| TC-API-028 | Explain with AI unavailable => 503 AI_UNAVAILABLE | FR-007 | AC-004 | negative | api | RejectionExplanationService | designed | ASSUMPTION-API-02 |
| TC-API-029 | Extraction of example sentence => 15000 / Red Cross / disaster relief | FR-010 | AC-005 | positive | IT | GrantExtractionController | designed | ASSUMPTION-S1 stub extraction |
| TC-API-030 | Extraction never touches repository, nothing saved | FR-010, BR-008 | AC-006 | negative | IT | GrantExtractionController | designed | - |
| TC-API-031 | Sentence without amount => amount null, 200 | FR-010 | AC-005 | boundary | IT | GrantExtractionController | designed | DQ-010 |
| TC-API-032 | Extracted values submitted => same outcome as manual form | BR-007 | AC-006 | positive | IT | GrantSubmissionController | designed | - |
| TC-API-033 | Approved submission persisted with outcome and rulesApplied | FR-008, BR-009 | AC-008 | positive | IT | GrantSubmissionController | designed | ASSUMPTION-API-03 |
| TC-API-034 | Rejected submission persisted with failedRules and failedRuleDetails | FR-008, BR-009, FR-005 | AC-008 | positive | IT | GrantSubmissionController | designed | ASSUMPTION-API-03 |
| TC-API-035 | History GET returns outcome, riskLevel, failedRules | FR-009 | AC-008 | positive | IT | GrantSubmissionController | designed | DQ-API-09 (DQ-011) |
| TC-API-036 | Missing organization => 400 VALIDATION_ERROR | FR-002 | AC-002 | negative | IT | GrantSubmissionController | designed | ASSUMPTION-API-08 |
| TC-API-037 | Missing amount => 400 VALIDATION_ERROR | FR-002 | AC-002 | negative | IT | GrantSubmissionController | designed | ASSUMPTION-API-08 |
| TC-API-038 | POST 15000 / Red Cross / disaster relief => 201 Approved Low | FR-004, FR-006 | AC-002 | positive | IT | GrantSubmissionController | designed | - |
| TC-API-039 | POST 30000 => 201 Rejected High, failedRules has BR-001 | FR-004, FR-005, FR-006 | AC-003 | negative | IT | GrantSubmissionController | designed | ASSUMPTION-API-05 |
| TC-API-040 | Login success => 200 token | FR-001 | AC-001, AC-011 | positive | IT | AuthController | designed | ASSUMPTION-API-07 |
| TC-API-041 | Wrong credential => 401 UNAUTHORIZED | FR-001 | AC-011 | negative | IT | AuthController | designed | ASSUMPTION-API-07 |
| TC-API-042 | Protected endpoint without token => 401 | FR-001 | AC-011 | negative | IT | AuthenticationFilter | designed | ASSUMPTION-API-07 |
| TC-API-043 | No default credential in AuthProperties or sources | NFR-004 | - | gate | api | AuthProperties | designed | - |
| TC-API-044 | Annual limit read from property (limit 1000 moves boundary) | NFR-002, BR-004 | AC-010 | boundary | IT | AnnualDonorLimitRule + RulesProperties | designed | - |
| TC-API-045 | Added: organization match is exact ("red cross" fails) | BR-002 | AC-003 | negative | api | ApprovedOrganizationRule | designed | ASSUMPTION-API-10 (DQ-017) |
| TC-API-046 | Added: login with blank username => 400 VALIDATION_ERROR | FR-001 | AC-011 | negative | IT | AuthController | designed | ASSUMPTION-API-08 |
| TC-API-047 | Added: extraction with AI unavailable => 503 AI_UNAVAILABLE | FR-010 | AC-005 | negative | api | GrantExtractionService | designed | ASSUMPTION-API-02 |
| TC-API-048 | Added: extraction/explain without token => 401 | FR-001, FR-010, FR-007 | AC-011 | negative | IT | AuthenticationFilter | designed | ASSUMPTION-API-07 |
| TC-API-049 | Added: malformed JSON body => 400 VALIDATION_ERROR | FR-002 | AC-002 | negative | IT | ApiExceptionHandler | designed | ASSUMPTION-API-08 |
| TC-API-050 | Added: Rejected submission with AI unavailable persists riskLevel null | FR-008, FR-006 | AC-008 | negative | IT | SubmissionOrchestrator | designed | ASSUMPTION-API-02 |
| TC-API-051 | Added: missing or blank purpose => 400 VALIDATION_ERROR, nothing saved | FR-002 | AC-002 | negative | IT | GrantSubmissionRequest, ApiExceptionHandler | designed | ASSUMPTION-API-08 |
| TC-API-052 | Added: blank-string organization => 400 VALIDATION_ERROR | FR-002 | AC-002 | negative | IT | GrantSubmissionRequest, ApiExceptionHandler | designed | ASSUMPTION-API-08 |

Counts: 50 cases (44 fixed ids + 6 added). positive 15, negative 27, boundary 5, gate 3.

## Automation map (/run-tests 2026-12-04)

Source: grep of case ids in `modules/api/src/test`, `modules/ui/tests`, `modules/ui/e2e`; results from `artifacts/test-results-2026-12-04.md` Run 4. Rows below are added by the run log; no case body or existing row was changed.

| case_id | script path (relative to repo) | result |
|---------|--------------------------------|--------|
| TC-API-001 | modules/api/src/test/java/com/grantcompliance/portal/validation/AmountLimitRuleTest.java | pass |
| TC-API-002 | modules/api/src/test/java/com/grantcompliance/portal/validation/AmountLimitRuleTest.java | pass |
| TC-API-003 | modules/api/src/test/java/com/grantcompliance/portal/validation/ApprovedOrganizationRuleTest.java | pass |
| TC-API-004 | modules/api/src/test/java/com/grantcompliance/portal/validation/ApprovedOrganizationRuleTest.java | pass |
| TC-API-005 | modules/api/src/test/java/com/grantcompliance/portal/validation/PoliticsKeywordRuleTest.java | pass |
| TC-API-006 | modules/api/src/test/java/com/grantcompliance/portal/validation/PoliticsKeywordRuleTest.java | pass |
| TC-API-007 | modules/api/src/test/java/com/grantcompliance/portal/validation/PoliticsKeywordRuleTest.java | pass |
| TC-API-008 | modules/api/src/test/java/com/grantcompliance/portal/validation/AnnualDonorLimitRuleTest.java | pass |
| TC-API-009 | modules/api/src/test/java/com/grantcompliance/portal/validation/AnnualDonorLimitRuleTest.java | pass |
| TC-API-010 | modules/api/src/test/java/com/grantcompliance/portal/validation/AnnualDonorLimitRuleTest.java | pass |
| TC-API-011 | modules/api/src/test/java/com/grantcompliance/portal/integration/SubmissionApiIntegrationTest.java | pass |
| TC-API-012 | modules/api/src/test/java/com/grantcompliance/portal/integration/SubmissionApiIntegrationTest.java | pass |
| TC-API-013 | modules/api/src/test/java/com/grantcompliance/portal/integration/SubmissionApiIntegrationTest.java | pass |
| TC-API-014 | modules/api/src/test/java/com/grantcompliance/portal/validation/ValidationEngineTest.java | pass |
| TC-API-015 | modules/api/src/test/java/com/grantcompliance/portal/validation/ValidationEngineTest.java | pass |
| TC-API-016 | modules/api/src/test/java/com/grantcompliance/portal/validation/ValidationEngineTest.java | pass |
| TC-API-017 | modules/api/src/test/java/com/grantcompliance/portal/validation/ValidationEngineTest.java | pass |
| TC-API-018 | modules/api/src/test/java/com/grantcompliance/portal/validation/ValidationPackageIndependenceTest.java | pass |
| TC-API-019 | modules/api/src/test/java/com/grantcompliance/portal/service/SubmissionOrchestratorTest.java | pass |
| TC-API-020 | modules/api/src/test/java/com/grantcompliance/portal/service/RiskAssessmentServiceTest.java | pass |
| TC-API-021 | modules/api/src/test/java/com/grantcompliance/portal/service/RiskAssessmentServiceTest.java | pass |
| TC-API-022 | modules/api/src/test/java/com/grantcompliance/portal/service/RiskAssessmentServiceTest.java | pass |
| TC-API-023 | modules/api/src/test/java/com/grantcompliance/portal/service/RiskAssessmentServiceTest.java | pass |
| TC-API-024 | modules/api/src/test/java/com/grantcompliance/portal/service/SubmissionOrchestratorTest.java | pass |
| TC-API-025 | modules/api/src/test/java/com/grantcompliance/portal/integration/ExplanationExtractionApiIntegrationTest.java | pass |
| TC-API-026 | modules/api/src/test/java/com/grantcompliance/portal/integration/ExplanationExtractionApiIntegrationTest.java | pass |
| TC-API-027 | modules/api/src/test/java/com/grantcompliance/portal/integration/ExplanationExtractionApiIntegrationTest.java | pass |
| TC-API-028 | modules/api/src/test/java/com/grantcompliance/portal/service/RejectionExplanationServiceTest.java | pass |
| TC-API-029 | modules/api/src/test/java/com/grantcompliance/portal/integration/ExplanationExtractionApiIntegrationTest.java | pass |
| TC-API-030 | modules/api/src/test/java/com/grantcompliance/portal/integration/ExplanationExtractionApiIntegrationTest.java | pass |
| TC-API-031 | modules/api/src/test/java/com/grantcompliance/portal/integration/ExplanationExtractionApiIntegrationTest.java | pass |
| TC-API-032 | modules/api/src/test/java/com/grantcompliance/portal/integration/SubmissionApiIntegrationTest.java | pass |
| TC-API-033 | modules/api/src/test/java/com/grantcompliance/portal/service/GrantSubmissionServiceTest.java | pass |
| TC-API-034 | modules/api/src/test/java/com/grantcompliance/portal/service/GrantSubmissionServiceTest.java | pass |
| TC-API-035 | modules/api/src/test/java/com/grantcompliance/portal/controller/GrantSubmissionControllerTest.java | pass |
| TC-API-036 | modules/api/src/test/java/com/grantcompliance/portal/integration/SubmissionApiIntegrationTest.java | pass |
| TC-API-037 | modules/api/src/test/java/com/grantcompliance/portal/integration/SubmissionApiIntegrationTest.java | pass |
| TC-API-038 | modules/api/src/test/java/com/grantcompliance/portal/controller/GrantSubmissionControllerTest.java | pass |
| TC-API-039 | modules/api/src/test/java/com/grantcompliance/portal/controller/GrantSubmissionControllerTest.java | pass |
| TC-API-040 | modules/api/src/test/java/com/grantcompliance/portal/integration/AuthApiIntegrationTest.java | pass |
| TC-API-041 | modules/api/src/test/java/com/grantcompliance/portal/integration/AuthApiIntegrationTest.java | pass |
| TC-API-042 | modules/api/src/test/java/com/grantcompliance/portal/integration/AuthApiIntegrationTest.java | pass |
| TC-API-043 | modules/api/src/test/java/com/grantcompliance/portal/config/AuthPropertiesNoDefaultTest.java | pass |
| TC-API-044 | modules/api/src/test/java/com/grantcompliance/portal/integration/RulesLimitApiIntegrationTest.java | pass |
| TC-API-045 | modules/api/src/test/java/com/grantcompliance/portal/validation/ApprovedOrganizationRuleTest.java | pass |
| TC-API-046 | modules/api/src/test/java/com/grantcompliance/portal/integration/AuthApiIntegrationTest.java | pass |
| TC-API-047 | modules/api/src/test/java/com/grantcompliance/portal/service/GrantExtractionServiceTest.java | pass |
| TC-API-048 | modules/api/src/test/java/com/grantcompliance/portal/integration/AuthApiIntegrationTest.java | pass |
| TC-API-049 | modules/api/src/test/java/com/grantcompliance/portal/integration/SubmissionApiIntegrationTest.java | pass |
| TC-API-050 | modules/api/src/test/java/com/grantcompliance/portal/integration/AiUnavailableApiIntegrationTest.java | pass |
| TC-API-051 | modules/api/src/test/java/com/grantcompliance/portal/integration/SubmissionApiIntegrationTest.java | pass |
| TC-API-052 | modules/api/src/test/java/com/grantcompliance/portal/integration/SubmissionApiIntegrationTest.java | pass |
| TC-API-053 | modules/api/src/test/java/com/grantcompliance/portal/integration/LoginBoundaryApiIntegrationTest.java | pass |
| TC-API-054 | modules/api/src/test/java/com/grantcompliance/portal/integration/SubmissionBoundaryApiIntegrationTest.java | pass |
| TC-API-055 | modules/api/src/test/java/com/grantcompliance/portal/integration/SubmissionBoundaryApiIntegrationTest.java | pass |
| TC-API-056 | modules/api/src/test/java/com/grantcompliance/portal/integration/SubmissionBoundaryApiIntegrationTest.java | pass |
| TC-API-057 | modules/api/src/test/java/com/grantcompliance/portal/integration/ScriptedAiSubmissionApiIntegrationTest.java | pass |
| TC-API-058 | modules/api/src/test/java/com/grantcompliance/portal/integration/SubmissionBoundaryApiIntegrationTest.java | pass |
| TC-API-059 | modules/api/src/test/java/com/grantcompliance/portal/integration/SubmissionBoundaryApiIntegrationTest.java | pass |
| TC-API-060 | modules/api/src/test/java/com/grantcompliance/portal/integration/SubmissionBoundaryApiIntegrationTest.java | pass |
| TC-API-061 | modules/api/src/test/java/com/grantcompliance/portal/integration/SubmissionBoundaryApiIntegrationTest.java | pass |
| TC-API-062 | modules/api/src/test/java/com/grantcompliance/portal/integration/SubmissionBoundaryApiIntegrationTest.java | pass |
| TC-API-063 | modules/api/src/test/java/com/grantcompliance/portal/integration/SubmissionBoundaryApiIntegrationTest.java | pass |
| TC-API-064 | modules/api/src/test/java/com/grantcompliance/portal/integration/AiUnavailableFlowsApiIntegrationTest.java | pass |
| TC-API-065 | modules/api/src/test/java/com/grantcompliance/portal/integration/SubmissionBoundaryApiIntegrationTest.java | pass |
| TC-API-066 | modules/api/src/test/java/com/grantcompliance/portal/integration/ScriptedAiSubmissionApiIntegrationTest.java | pass |
| TC-API-067 | modules/api/src/test/java/com/grantcompliance/portal/config/AnnualLimitYamlDefaultTest.java | pass |
| TC-API-068 | modules/api/src/test/java/com/grantcompliance/portal/integration/LoginBoundaryApiIntegrationTest.java | pass |
| TC-API-069 | modules/api/src/test/java/com/grantcompliance/portal/config/StartupCredentialsTest.java | fail |
| TC-API-070 | modules/api/src/test/java/com/grantcompliance/portal/integration/SubmissionBoundaryApiIntegrationTest.java | pass |
| TC-API-071 | modules/api/src/test/java/com/grantcompliance/portal/integration/ExtractionApiIntegrationTest.java | pass |
| TC-API-072 | modules/api/src/test/java/com/grantcompliance/portal/integration/ExtractionApiIntegrationTest.java | pass |
| TC-API-073 | modules/api/src/test/java/com/grantcompliance/portal/integration/ExtractionApiIntegrationTest.java | pass |
| TC-API-074 | modules/api/src/test/java/com/grantcompliance/portal/integration/AiUnavailableFlowsApiIntegrationTest.java | pass |
| TC-API-075 | modules/api/src/test/java/com/grantcompliance/portal/integration/ExtractionApiIntegrationTest.java | pass |
| TC-API-076 | modules/api/src/test/java/com/grantcompliance/portal/integration/HistoryAndImmutabilityApiIntegrationTest.java | pass |
| TC-API-077 | modules/api/src/test/java/com/grantcompliance/portal/integration/ExtractionApiIntegrationTest.java | pass |
| TC-API-078 | modules/api/src/test/java/com/grantcompliance/portal/integration/ExtractionApiIntegrationTest.java | pass |
| TC-API-079 | modules/api/src/test/java/com/grantcompliance/portal/integration/HistoryAndImmutabilityApiIntegrationTest.java | pass |
| TC-API-080 | modules/api/src/test/java/com/grantcompliance/portal/integration/AiUnavailableFlowsApiIntegrationTest.java | pass |
| TC-UI-001 | modules/ui/tests/unit/copy.test.ts | pass |
| TC-UI-002 | modules/ui/tests/unit/failedRules.test.ts | pass |
| TC-UI-003 | modules/ui/tests/unit/failedRules.test.ts | pass |
| TC-UI-004 | modules/ui/tests/unit/client.test.ts | pass |
| TC-UI-005 | modules/ui/tests/unit/client.test.ts | pass |
| TC-UI-006 | modules/ui/tests/unit/client.test.ts | pass |
| TC-UI-007 | modules/ui/tests/unit/client.test.ts | pass |
| TC-UI-008 | modules/ui/tests/unit/client.test.ts | pass |
| TC-UI-009 | modules/ui/tests/unit/client.test.ts | pass |
| TC-UI-010 | modules/ui/tests/unit/LoginForm.test.tsx | pass |
| TC-UI-011 | modules/ui/tests/unit/LoginForm.test.tsx | pass |
| TC-UI-012 | modules/ui/tests/unit/LoginForm.test.tsx | pass |
| TC-UI-013 | modules/ui/tests/unit/GrantForm.test.tsx | pass |
| TC-UI-014 | modules/ui/tests/unit/GrantForm.test.tsx | pass |
| TC-UI-015 | modules/ui/tests/unit/GrantForm.test.tsx | pass |
| TC-UI-016 | modules/ui/tests/unit/GrantForm.test.tsx | pass |
| TC-UI-017 | modules/ui/tests/unit/ResultView.test.tsx | pass |
| TC-UI-018 | modules/ui/tests/unit/ResultView.test.tsx | pass |
| TC-UI-019 | modules/ui/tests/unit/ResultView.test.tsx | pass |
| TC-UI-020 | modules/ui/tests/unit/PortalApp.test.tsx | pass |
| TC-UI-021 | modules/ui/tests/unit/PortalApp.test.tsx | pass |
| TC-UI-022 | modules/ui/tests/unit/PortalApp.test.tsx | pass |
| TC-UI-023 | modules/ui/tests/unit/PortalApp.test.tsx | pass |
| TC-UI-024 | modules/ui/tests/unit/PortalApp.test.tsx | pass |
| TC-UI-025 | modules/ui/tests/unit/PortalApp.test.tsx | pass |
| TC-UI-026 | modules/ui/e2e/sp09-journey.spec.ts | pass |
| TC-UI-027 | modules/ui/e2e/sp09-journey.spec.ts | pass |
| TC-UI-028 | modules/ui/e2e/sp09-journey.spec.ts | pass |
| TC-UI-029 | modules/ui/e2e/sp09-journey.spec.ts | pass |
| TC-UI-030 | modules/ui/e2e/sp09-journey.spec.ts | pass |
| TC-UI-031 | modules/ui/e2e/sp09-journey.spec.ts | pass |
| TC-UI-032 | modules/ui/tests/unit/PortalApp.test.tsx | pass |
| TC-UI-033 | modules/ui/tests/unit/ResultView.test.tsx | pass |
| TC-UI-034 | modules/ui/tests/unit/credentials.test.ts | pass |
| TC-UI-056 | modules/ui/tests/unit/ResultView.test.tsx | pass |
| TC-UI-057 | modules/ui/e2e/rejection-journeys.spec.ts | pass |
| TC-UI-058 | modules/ui/e2e/rejection-journeys.spec.ts | pass |
| TC-UI-059 | modules/ui/e2e/annual-limit.spec.ts | pass |
| TC-UI-060 | modules/ui/tests/unit/PortalApp.test.tsx | pass |
| TC-NFR-001 | modules/api/src/test/java/com/grantcompliance/portal/architecture/ControllerLayeringTest.java | pass |
| TC-NFR-002 | modules/ui/tests/unit/networkBoundary.test.ts | pass |
| TC-UI-035..055 | none | not executable: no implementation (SP-10/SP-11 UI not built) |
| TC-BLK-001..013 | none | blocked (documentation only) |

## UI index (SP-09, /implement-ui, appended 2026-12-04)

UI cases TC-UI-001..031 document tests already written in `modules/ui` (Vitest + React Testing Library, Playwright). Nothing has been run (Node/npm not installed on the authoring machine; no live stack). Expected results come from BRD v0.4, `contracts/openapi/grant-compliance-v1.yaml` and `modules/ui/README.md`. Visible copy other than the BRD terms (Outcome, Risk level, Failed rules, Approved, Rejected, Low, High) is a bracketed mockup placeholder (DQ-UI-01). Fixture credentials are fake placeholders in `tests/unit/fixtures.ts`; e2e reads `E2E_USER`/`E2E_PASSWORD` from the shell and no value is written here.

| case_id | title | rule_ids (FR/BR/NFR) | AC | type | execution_layer | automation file | status |
|---------|-------|----------------------|----|------|-----------------|-----------------|--------|
| TC-UI-001 | Copy is BRD terms or bracketed placeholders | FR-001 | - | unit | IT | tests/unit/copy.test.ts | designed (test written, not run) |
| TC-UI-002 | Failed-rule ids paired with details in order | FR-005 | AC-003 | unit | IT | tests/unit/failedRules.test.ts | designed |
| TC-UI-003 | No failed rules gives empty list | FR-005 | AC-002 | unit | IT | tests/unit/failedRules.test.ts | designed |
| TC-UI-004 | login request shape, no Authorization header | FR-001 | AC-001, AC-011 | unit | IT | tests/unit/client.test.ts | designed |
| TC-UI-005 | login 401 maps to ApiError UNAUTHORIZED | FR-001 | AC-011 | unit | IT | tests/unit/client.test.ts | designed |
| TC-UI-006 | createGrantSubmission sends Bearer + 3 fields, returns typed record | FR-002, FR-004 | AC-002 | unit | IT | tests/unit/client.test.ts | designed |
| TC-UI-007 | 400 VALIDATION_ERROR maps to ApiError | FR-002 | AC-002 | unit | IT | tests/unit/client.test.ts | designed |
| TC-UI-008 | 401 on protected operation maps to ApiError 401 | FR-001 | AC-011 | unit | IT | tests/unit/client.test.ts | designed |
| TC-UI-009 | Non-JSON 500 and network failure give code null | FR-002 | - | unit | IT | tests/unit/client.test.ts | designed |
| TC-UI-010 | LoginForm fields, button, no checkbox/link | FR-001 | AC-001 | component | IT | tests/unit/LoginForm.test.tsx | designed |
| TC-UI-011 | LoginForm submits entered values | FR-001 | AC-001 | component | IT | tests/unit/LoginForm.test.tsx | designed |
| TC-UI-012 | Login failure slot only after failure | FR-001 | AC-011 | component | IT | tests/unit/LoginForm.test.tsx | designed |
| TC-UI-013 | GrantForm fields, multi-line purpose, submit | FR-002 | - | component | IT | tests/unit/GrantForm.test.tsx | designed |
| TC-UI-014 | GrantForm submits numeric amount + text | FR-002 | AC-002 | component | IT | tests/unit/GrantForm.test.tsx | designed |
| TC-UI-015 | Empty amount: error slot, no submit | FR-002 | - | component | IT | tests/unit/GrantForm.test.tsx | designed |
| TC-UI-016 | Server-failure error slot; submit disabled while pending | FR-002 | - | component | IT | tests/unit/GrantForm.test.tsx | designed |
| TC-UI-017 | Rejected/High + failed rules list | FR-004, FR-005, FR-006 | AC-003, AC-012 | component | IT | tests/unit/ResultView.test.tsx | designed |
| TC-UI-018 | Approved/Low, no failed rules | FR-004, FR-006, BR-010 | AC-002, AC-012, AC-014 | component | IT | tests/unit/ResultView.test.tsx | designed |
| TC-UI-019 | Null/absent risk leaves empty slot, outcome shown | FR-004, FR-006 | AC-012 | component | IT | tests/unit/ResultView.test.tsx | designed |
| TC-UI-020 | Login success shows grant form | FR-001 | AC-001, AC-011 | component | IT | tests/unit/PortalApp.test.tsx | designed |
| TC-UI-021 | Login failure stays on login with slot | FR-001 | AC-011 | component | IT | tests/unit/PortalApp.test.tsx | designed |
| TC-UI-022 | Submit shows Approved/Low then Rejected/High with failed rules, Bearer sent | FR-002, FR-004, FR-005, FR-006 | AC-002, AC-003 | component | IT | tests/unit/PortalApp.test.tsx | designed |
| TC-UI-023 | Server 400 shows field error, no result | FR-002 | - | component | IT | tests/unit/PortalApp.test.tsx | designed |
| TC-UI-024 | 401 on submit returns to login | FR-001 | AC-011 | component | IT | tests/unit/PortalApp.test.tsx | designed (ASSUMPTION-UI-03) |
| TC-UI-025 | Token not rendered, logged or stored | NFR-004 | - | component | IT | tests/unit/PortalApp.test.tsx | designed (ASSUMPTION-UI-02) |
| TC-UI-026 | Valid login shows form | FR-001 | AC-001, AC-011 | e2e | integration | e2e/sp09-journey.spec.ts | designed |
| TC-UI-027 | Wrong credential shows failure slot | FR-001 | AC-011 | e2e | integration | e2e/sp09-journey.spec.ts | designed |
| TC-UI-028 | 15000/Red Cross/disaster relief: Approved, Low | FR-002, FR-004, FR-006, BR-010 | AC-002, AC-014 | e2e | integration | e2e/sp09-journey.spec.ts | designed |
| TC-UI-029 | 30000: Rejected, High, BR-001 listed | FR-004, FR-005, FR-006, BR-001 | AC-003 | e2e | integration | e2e/sp09-journey.spec.ts | designed |
| TC-UI-030 | Exactly 25000: Approved | FR-004, BR-001 | AC-007 | e2e | integration | e2e/sp09-journey.spec.ts | designed |
| TC-UI-031 | Blank organization: field error slot, no result | FR-002 | - | e2e | integration | e2e/sp09-journey.spec.ts | designed |
| TC-UI-032 | Initial render shows login only | FR-001 | AC-001 | component | IT | tests/unit/PortalApp.test.tsx | written, not run |
| TC-UI-033 | Two failed rules render as separate list items | FR-005 | AC-003 | component | IT | tests/unit/ResultView.test.tsx | written, not run |
| TC-UI-034 | No hard-coded credential under modules/ui | NFR-004 | - | gate | IT | tests/unit/credentials.test.ts | written, not run |

UI counts: 34 cases (unit 9, component 18, gate 1, e2e 6). Paths are relative to `modules/ui/`.

## Expand index (/expand-test-coverage, S1 whole slice, 2026-12-04)

Added by the expand run on top of the 86 cases above (TC-API-001..052, TC-UI-001..034), which are unchanged except that UI `execution_layer` values `ui-unit` and `e2e` were normalized to the contract set: in-process Vitest/RTL cases with a stubbed HTTP layer are `IT`, Playwright journeys against the live stack are `integration` (the native tool stays in the `automation file` column). Nothing here has been run, and no script has been written for any case in this section.

Rules for this section:
- BRD v0.4 is `artifacts/brd/donor-grant-compliance-portal-BRD-draft.md`. OAS is `contracts/openapi/grant-compliance-v1.yaml`. `source_path` names the BRD ids and the OAS operation the expected result comes from.
- **SP-10 and SP-11 UI is NOT implemented** (the API side exists from SP-06..SP-08). Every UI case with status `designed, UI not implemented` is a design from the BRD and OAS only. Visible copy other than BRD terms (Outcome, Risk level, Failed rules, Approved, Rejected, Low, High, Explain Rejection, audit history) is a bracketed placeholder (DQ-UI-01).
- Fixtures as in the Conventions above: fixture login `test-admin` (test properties only), fixed UTC `Clock`, fake `IdGenerator`, stub AI, GuideStar mock ["Red Cross"], keywords ["Politics"], limit 500000. Seeding a prior row means saving a `GrantSubmissionEntity` through `GrantSubmissionRepository` with the stated donor, amount, outcome and `submittedOn`.
- `blocked` cases (TC-BLK) are documentation only. They have no executable steps, name an owner, and state what must not be claimed.

### API additions (TC-API-053..080)

| case_id | title | rule_ids | AC | kind | execution_layer | source_path | status | assumption / DQ |
|---------|-------|----------|----|------|-----------------|-------------|--------|-----------------|
| TC-API-053 | Login with blank password => 400 VALIDATION_ERROR | FR-001 | AC-011 | negative | IT | BRD FR-001, AC-011; OAS login, LoginRequest | designed | ASSUMPTION-API-08 |
| TC-API-054 | Non-numeric amount => 400 Malformed request body | FR-002 | AC-002 | negative | IT | BRD FR-002; OAS createGrantSubmission 400, GrantSubmissionRequest.amount number | designed | ASSUMPTION-API-08 |
| TC-API-055 | All four rules fail => Rejected, four failedRules in order, details joined by "; " | FR-003, FR-005, FR-008, BR-009 | AC-003, AC-008 | negative | IT | BRD FR-003, FR-005, BR-009; OAS GrantSubmissionResponse failedRules, failedRuleDetails | designed | ASSUMPTION-API-03 |
| TC-API-056 | POST unapproved organization => 201 Rejected, High, failedRules BR-002 | BR-002, FR-004, FR-006 | AC-003 | negative | IT | BRD BR-002, AC-003; OAS createGrantSubmission | designed | ASSUMPTION-S1-04, ASSUMPTION-API-05 |
| TC-API-057 | POST purpose containing Politics => 201 Rejected, High, failedRules BR-003 | BR-003, FR-006 | AC-013 | negative | IT | BRD BR-003, AC-013; OAS createGrantSubmission | designed | ASSUMPTION-S1-05, ASSUMPTION-API-06 |
| TC-API-058 | Annual total 500001 end to end => Rejected, failedRules BR-004 | BR-004 | AC-010 | boundary | IT | BRD BR-004, AC-010 | designed | ASSUMPTION-001 |
| TC-API-059 | Annual total exactly 500000 end to end => Approved | BR-004 | AC-010 | boundary | IT | BRD BR-004, AC-010 | designed | ASSUMPTION-001 |
| TC-API-060 | Approved row dated 2026-01-01 counts for a 2026-01-01 submission | BR-004 | AC-010 | boundary | IT | BRD BR-004 (calendar year), ASSUMPTION-001 | designed | ASSUMPTION-001, ASSUMPTION-API-09 |
| TC-API-061 | Approved row dated 2027-01-01 not counted for a 2026-12-31 submission | BR-004 | AC-010 | boundary | IT | BRD BR-004 (calendar year), ASSUMPTION-001 | designed | ASSUMPTION-001, ASSUMPTION-API-09 |
| TC-API-062 | POST exactly 25000 => 201 Approved | BR-001, FR-004 | AC-007 | boundary | IT | BRD BR-001, AC-007 | designed | - |
| TC-API-063 | POST 25001 => 201 Rejected, failedRules BR-001 with exact detail | BR-001, FR-005 | AC-007 | boundary | IT | BRD BR-001, AC-007; OAS rejectedBr001 example | designed | - |
| TC-API-064 | Approved grant with AI unavailable => 201 Approved, riskLevel Low | BR-010, FR-006 | AC-014 | negative | IT | BRD BR-010, AC-014; OAS riskLevel description | designed | ASSUMPTION-API-02 (DQ-API-02) |
| TC-API-065 | Same input submitted twice => identical outcome, rulesApplied, failedRules, details | NFR-001, BR-006 | AC-009 | positive | IT | BRD NFR-001, AC-009 | designed | - |
| TC-API-066 | Different AI risk answers => compliance outcome and failedRules unchanged | BR-006, NFR-001 | AC-009 | negative | IT | BRD BR-006, AC-009; OAS createGrantSubmission description | designed | - |
| TC-API-067 | Annual limit defaults to 500000 when the property is unset | NFR-002, BR-004 | AC-010 | boundary | api | BRD NFR-002, BR-004 | designed | - |
| TC-API-068 | Failed login: 401 body and logs never contain the submitted password | NFR-004 | AC-011 | gate | IT | BRD NFR-004; OAS info.description (errors never carry credentials) | designed | ASSUMPTION-API-07 |
| TC-API-069 | Context start without auth env values fails, no fallback credential | NFR-004 | - | gate | IT | BRD NFR-004, DQ-006 | designed | - |
| TC-API-070 | Client-sent outcome, riskLevel, failedRules are ignored | BR-005, BR-006, FR-002 | AC-009 | negative | IT | BRD BR-005, BR-006; OAS GrantSubmissionRequest readOnly properties | designed | - |
| TC-API-071 | Extracted over-limit values submitted => Rejected BR-001, same as manual | BR-007, BR-001 | AC-006 | negative | IT | BRD BR-007, AC-006; OAS extractGrantFields | designed | - |
| TC-API-072 | Extracted unapproved organization and politics purpose => Rejected BR-002,BR-003 | BR-007, BR-002, BR-003 | AC-006 | negative | IT | BRD BR-007, AC-006 | designed | ASSUMPTION-S1-04, ASSUMPTION-S1-05 |
| TC-API-073 | Extraction response carries only amount, organization, purpose | BR-008, FR-010 | AC-006 | gate | IT | BRD BR-008; OAS ExtractionResponse | designed | - |
| TC-API-074 | Extraction with AI unavailable saves nothing | BR-008, FR-010 | AC-006 | negative | IT | BRD BR-008; OAS extractGrantFields 503 | designed | ASSUMPTION-API-02 |
| TC-API-075 | Blank or whitespace extraction text => 400 VALIDATION_ERROR | FR-010 | AC-005 | negative | IT | BRD FR-010; OAS ExtractionRequest minLength 1, extractGrantFields 400 | designed | ASSUMPTION-API-08 |
| TC-API-076 | NL-entered submission appears in history with outcome and rulesApplied | FR-008, FR-009, BR-009 | AC-008 | positive | IT | BRD AC-008 ("however entered"), BR-009 | designed | - |
| TC-API-077 | Sentence with amount only => organization and purpose null, 200 | FR-010 | AC-005 | boundary | IT | BRD FR-010; OAS ExtractionResponse nullable | designed | DQ-010 |
| TC-API-078 | Sentence with no extractable part => all three null, 200 | FR-010 | AC-005 | boundary | IT | BRD FR-010; OAS ExtractionResponse nullable | designed | DQ-010 |
| TC-API-079 | Stored submission cannot be changed or deleted through the API | BR-009, FR-008 | AC-008 | gate | IT | BRD BR-009; OAS paths (GET, POST only), GrantSubmissionResponse "Immutable once stored" | designed | - |
| TC-API-080 | Explain with AI unavailable (IT) => 503 AI_UNAVAILABLE, submission still Rejected | FR-007, BR-006 | AC-004, AC-009 | negative | IT | BRD FR-007, BR-006; OAS explainRejection 503 | designed | ASSUMPTION-API-02 |

### UI additions (TC-UI-035..060) - UI SP-10 and SP-11 are NOT implemented; SP-09 items are noted

| case_id | title | rule_ids | AC | kind | execution_layer | source_path | status | assumption / DQ |
|---------|-------|----------|----|------|-----------------|-------------|--------|-----------------|
| TC-UI-035 | Rejected result offers the Explain Rejection button | FR-007 | AC-004 | positive | IT | BRD FR-007, J-02 | designed, UI not implemented (SP-10) | DQ-UI-01 |
| TC-UI-036 | Approved result offers no Explain Rejection button | FR-007 | AC-004 | gate | IT | BRD FR-007 ("rejected submission"); OAS explainRejection 409 | designed, UI not implemented (SP-10) | DQ-009 |
| TC-UI-037 | Click Explain Rejection shows an explanation naming every failed rule id; no request before the click | FR-007 | AC-004 | positive | IT | BRD FR-007, AC-004; OAS explainRejection 200 | designed, UI not implemented (SP-10) | ASSUMPTION-API-04 |
| TC-UI-038 | Explanation 503 AI_UNAVAILABLE: no explanation text, outcome and failed rules unchanged | FR-007, BR-006 | AC-004, AC-009 | negative | IT | OAS explainRejection 503; BRD BR-006 | designed, UI not implemented (SP-10) | ASSUMPTION-API-02 |
| TC-UI-039 | Explanation 401 UNAUTHORIZED returns to login | FR-001, FR-007 | AC-011 | negative | IT | OAS explainRejection 401; BRD FR-001 | designed, UI not implemented (SP-10) | ASSUMPTION-UI-03 |
| TC-UI-040 | Journey J-02: invalid grant, Rejected/High, click Explain Rejection, explanation names BR-001 and BR-002 | FR-007, FR-004, FR-005, FR-006 | AC-003, AC-004 | positive | integration | BRD J-02, Demo steps 3-4, DAC 3-4 | designed, UI not implemented (SP-10) | - |
| TC-UI-041 | History view lists each submission with outcome, risk level, failed rules | FR-009 | AC-008 | positive | IT | BRD FR-009, J-04; OAS listGrantSubmissions | designed, UI not implemented (SP-10) | DQ-011 |
| TC-UI-042 | History row with riskLevel null leaves the risk slot empty | FR-009, FR-006 | AC-008, AC-012 | boundary | IT | OAS GrantSubmissionResponse.riskLevel nullable | designed, UI not implemented (SP-10) | DQ-API-02 |
| TC-UI-043 | History request carries Bearer; 401 returns to login | FR-001, FR-009 | AC-011 | negative | IT | OAS listGrantSubmissions 401 | designed, UI not implemented (SP-10) | ASSUMPTION-UI-03 |
| TC-UI-044 | Journey J-04: valid and invalid submission both appear in history | FR-009, FR-008, BR-009 | AC-008 | positive | integration | BRD J-04, AC-008 | designed, UI not implemented (SP-10) | DQ-011 |
| TC-UI-045 | Journey: NL-entered submission appears in history | FR-009, FR-010, BR-009 | AC-008 | positive | integration | BRD AC-008 ("however entered") | designed, UI not implemented (SP-10, SP-11) | - |
| TC-UI-046 | History risk column shows only Low, High or empty | FR-006, FR-009 | AC-012 | gate | integration | BRD FR-006, AC-012; OAS riskLevel enum | designed, UI not implemented (SP-10) | closes GAP-UI-04 |
| TC-UI-047 | NL example sentence auto-populates amount, organization, purpose | FR-010 | AC-005 | positive | IT | BRD FR-010, AC-005; OAS extractGrantFields | designed, UI not implemented (SP-11) | - |
| TC-UI-048 | After auto-population no submission request is sent until the donor submits | FR-011, BR-008 | AC-006 | gate | IT | BRD FR-011, BR-008, AC-006 | designed, UI not implemented (SP-11) | - |
| TC-UI-049 | Donor submits the auto-populated form: same request and result as manual | FR-011, BR-007 | AC-006 | positive | IT | BRD FR-011, BR-007, AC-006 | designed, UI not implemented (SP-11) | - |
| TC-UI-050 | Journey J-03: NL example, review, submit => Approved/Low like manual | FR-010, FR-011, BR-007 | AC-005, AC-006 | positive | integration | BRD J-03, Demo step 5, DAC 5 | designed, UI not implemented (SP-11) | - |
| TC-UI-051 | Journey: NL over-limit sentence, submit => Rejected/High/BR-001 | BR-007, BR-001, FR-011 | AC-006 | negative | integration | BRD BR-007, AC-006 | designed, UI not implemented (SP-11) | - |
| TC-UI-052 | Journey: NL unapproved organization and politics purpose => Rejected, BR-002 and BR-003 listed | BR-007, BR-002, BR-003 | AC-006 | negative | integration | BRD BR-007, AC-006 | designed, UI not implemented (SP-11) | ASSUMPTION-S1-04, ASSUMPTION-S1-05 |
| TC-UI-053 | NL sentence without amount: amount empty, other fields populated, nothing submitted | FR-010, BR-008 | AC-005, AC-006 | boundary | IT | OAS ExtractionResponse nullable | designed, UI not implemented (SP-11) | DQ-010 |
| TC-UI-054 | Extraction 503 AI_UNAVAILABLE: form unchanged, nothing submitted | FR-010, BR-008 | AC-006 | negative | IT | OAS extractGrantFields 503 | designed, UI not implemented (SP-11) | ASSUMPTION-API-02 |
| TC-UI-055 | Extraction 401 UNAUTHORIZED returns to login | FR-001, FR-010 | AC-011 | negative | IT | OAS extractGrantFields 401 | designed, UI not implemented (SP-11) | ASSUMPTION-UI-03 |
| TC-UI-056 | Rejected result with BR-002, BR-003, BR-004 failures renders three list items with exact details | FR-005, BR-002, BR-003, BR-004 | AC-003, AC-010, AC-013 | positive | IT | BRD FR-005; OAS failedRuleDetails; API detail texts | designed (SP-09 UI exists; script not written) | closes GAP-UI-02 |
| TC-UI-057 | Journey: unapproved organization => Rejected, High, BR-002 listed | BR-002, FR-004, FR-005 | AC-003 | negative | integration | BRD AC-003 ("or an unapproved organization") | designed (SP-09 UI exists; script not written) | ASSUMPTION-S1-04; closes GAP-UI-02 |
| TC-UI-058 | Journey: purpose with Politics => Rejected, High, BR-003 listed | BR-003, FR-005 | AC-013 | negative | integration | BRD BR-003, AC-013 | designed (SP-09 UI exists; script not written) | ASSUMPTION-S1-05; closes GAP-UI-02 |
| TC-UI-059 | Journey: 21st submission pushes approved total over 500000 => Rejected, BR-004 listed | BR-004, FR-005 | AC-010 | negative | integration | BRD BR-004, AC-010 | designed (SP-09 UI exists; script not written) | ASSUMPTION-001; closes GAP-UI-02 |
| TC-UI-060 | Submit with HTTP 500 or network failure: error slot, no result, form kept | FR-002 | - | negative | IT | modules/ui/README.md wiring ("400/other: field error slot") | designed (SP-09 UI exists; script not written) | ASSUMPTION-UI-05; closes GAP-UI-07 |

### NFR gates (TC-NFR-001..002)

| case_id | title | rule_ids | AC | kind | execution_layer | source_path | status | assumption / DQ |
|---------|-------|----------|----|------|-----------------|-------------|--------|-----------------|
| TC-NFR-001 | Backend controllers reach rules, AI and database only through services | NFR-003 | - | gate | api | BRD NFR-003 | designed (structural) | - |
| TC-NFR-002 | The UI sends every network request to /api/v1 on the backend through the one client module | NFR-003 | - | gate | api | BRD NFR-003 (Frontend -> Backend) | designed (structural) | - |

### Blocked documentation cases (TC-BLK-001..013)

| case_id | title | rule_ids | AC | kind | execution_layer | source_path | status | owner / DQ |
|---------|-------|----------|----|------|-----------------|-------------|--------|------------|
| TC-BLK-001 | BR-003 keyword match type and field undecided | BR-003 | AC-013 | blocked | blocked | BRD BR-003, DQ-019, R-003 | blocked (documentation) | Compliance Officer, DQ-019 |
| TC-BLK-002 | AI risk details undecided (keywords, inputs, can Rejected be Low) | FR-006, BR-010 | AC-012, AC-014 | blocked | blocked | BRD FR-006, DQ-020, DQ-018 | blocked (documentation) | AI Product Owner / Compliance Officer, DQ-020 |
| TC-BLK-003 | Amount sign, zero and size limits undecided | FR-002, BR-001, BR-004 | AC-002 | blocked | blocked | OAS GrantSubmissionRequest (DQ-API-04) | blocked (documentation) | Architect / Compliance Officer, DQ-API-04 |
| TC-BLK-004 | Behavior when the AI service is unavailable is an assumption | FR-006, FR-007, FR-010 | AC-004, AC-005 | blocked | blocked | OAS ASSUMPTION-API-02, plan G-11 | blocked (documentation) | AI Product Owner, DQ-API-02 |
| TC-BLK-005 | Currency undecided | BR-001, BR-004 | AC-007, AC-010 | blocked | blocked | BRD DQ-014 | blocked (documentation) | Compliance Officer, DQ-014 |
| TC-BLK-006 | Natural language submission sprint scope | FR-010, FR-011 | AC-005, AC-006 | blocked | blocked | BRD DQ-016, plan ASSUMPTION-S1-03 | blocked (documentation) | AI Product Owner, DQ-016 |
| TC-BLK-007 | GuideStar mock matching key and seed data undecided | BR-002 | AC-002, AC-003 | blocked | blocked | BRD DQ-017, plan G-07 | blocked (documentation) | Architect / Compliance Officer, DQ-017 |
| TC-BLK-008 | History visibility, retention and read-only scope undecided | FR-009, BR-009 | AC-008 | blocked | blocked | BRD DQ-011, OAS DQ-API-09 | blocked (documentation) | Donor Operations Manager / Compliance Officer, DQ-011 |
| TC-BLK-009 | NL extraction: ambiguous, unparseable, editable fields and empty input in the UI undecided | FR-010, FR-011 | AC-005, AC-006 | blocked | blocked | BRD DQ-010 | blocked (documentation) | AI Product Owner, DQ-010 |
| TC-BLK-010 | Explain Rejection availability, storage and display timing undecided | FR-007 | AC-004 | blocked | blocked | BRD DQ-009 | blocked (documentation) | AI Product Owner, DQ-009 |
| TC-BLK-011 | Concurrent submissions by one donor against the annual limit undecided | BR-004 | AC-010 | blocked | blocked | BRD BR-004 (silent); implement-api reviewer finding | blocked (documentation) | Architect, DQ-TC-01 (new) |
| TC-BLK-012 | UI behavior for Explain, extraction and history failures other than 401 undecided; accessibility and logout | FR-007, FR-009, FR-010 | AC-004, AC-005, AC-008 | blocked | blocked | OAS error catalog; GAP-UI-06 | blocked (documentation) | AI Product Owner / frontend-agent, DQ-TC-02 (new), DQ-UI-01 |
| TC-BLK-013 | NFR targets not stated: response time, availability, data protection, retention | NFR-004 | - | blocked | blocked | BRD NFR-004, DQ-011, DQ-012, DQ-013 | blocked (documentation) | Business Sponsor / Architect, DQ-012, DQ-013 |

## Case bodies

### TC-API-001 Amount exactly 25000 passes BR-001
- Cites: BR-001, AC-007. Kind boundary. Layer api.
- Steps:
  1. Build `ValidationContext(amount=25000, organization="Red Cross", purpose="disaster relief", donor="test-admin", submittedOn=2026-12-04)`.
  2. Call `AmountLimitRule.evaluate(context)`.
- Expected: `RuleResult.ruleId` = "BR-001", `passed` = true, `detail` = "".

### TC-API-002 Amount 25000.01 fails BR-001
- Cites: BR-001, AC-007. Kind negative. Layer api.
- Steps:
  1. Build context with `amount=25000.01`, other fields as TC-API-001.
  2. Call `AmountLimitRule.evaluate(context)`.
- Expected: `ruleId` = "BR-001", `passed` = false, `detail` = "Grant amount must be less than or equal to 25000".

### TC-API-003 Listed organization passes BR-002
- Cites: BR-002, AC-002. Kind positive. Layer api. ASSUMPTION-S1-04 (mock list).
- Steps:
  1. Construct `ApprovedOrganizationRule` with `MockGuideStarClient` seeded with ["Red Cross"].
  2. Evaluate a context with `organization="Red Cross"`.
- Expected: `ruleId` = "BR-002", `passed` = true, `detail` = "".

### TC-API-004 Unlisted organization fails BR-002
- Cites: BR-002, AC-003. Kind negative. Layer api. ASSUMPTION-S1-04.
- Steps:
  1. Same rule and mock client as TC-API-003.
  2. Evaluate a context with `organization="Unknown Charity"`.
- Expected: `passed` = false, `detail` = "Only approved organizations may receive grants".

### TC-API-005 Purpose containing "Politics" fails BR-003
- Cites: BR-003, AC-013. Kind negative. Layer api. ASSUMPTION-S1-05.
- Steps:
  1. Construct `PoliticsKeywordRule` with `RulesProperties` keywords ["Politics"].
  2. Evaluate a context with `purpose="Politics fundraising event"`.
- Expected: `ruleId` = "BR-003", `passed` = false, `detail` = "Grants may not fund political activities".

### TC-API-006 Lower-case "geopolitics campaign" fails BR-003
- Cites: BR-003, AC-013. Kind negative. Layer api. ASSUMPTION-S1-05 (case-insensitive substring), DQ-019 open.
- Steps:
  1. Same rule as TC-API-005.
  2. Evaluate a context with `purpose="geopolitics campaign"`.
- Expected: `passed` = false for "BR-003" (substring match after `toLowerCase(Locale.ROOT)`).

### TC-API-007 Purpose "disaster relief" passes BR-003
- Cites: BR-003, AC-002. Kind positive. Layer api.
- Steps:
  1. Same rule as TC-API-005.
  2. Evaluate a context with `purpose="disaster relief"`.
- Expected: `ruleId` = "BR-003", `passed` = true, `detail` = "".

### TC-API-008 Prior approved 400000 + 100000 passes BR-004
- Cites: BR-004, AC-010. Kind boundary. Layer api. ASSUMPTION-001 (calendar year).
- Steps:
  1. Construct `AnnualDonorLimitRule` with a stubbed `GrantSubmissionQueryRepository` returning 400000 for donor "test-admin", outcome "Approved", range 2026-01-01 (inclusive) to 2027-01-01 (exclusive); limit 500000.
  2. Evaluate a context with `amount=100000`, `submittedOn=2026-12-04`.
- Expected: `ruleId` = "BR-004", `passed` = true (total exactly 500000), `detail` = "".

### TC-API-009 Prior approved 400000 + 100001 fails BR-004
- Cites: BR-004, AC-010. Kind negative. Layer api.
- Steps:
  1. Same stubbed repository as TC-API-008 (returns 400000).
  2. Evaluate a context with `amount=100001`.
- Expected: `passed` = false, `detail` = "Annual donor limit of 500000 would be exceeded".

### TC-API-010 No prior grants passes BR-004
- Cites: BR-004, AC-010. Kind positive. Layer api.
- Steps:
  1. Stub the repository to return null (SQL `sum` over no rows).
  2. Evaluate a context with `amount=20000`.
- Expected: `passed` = true (null treated as zero), no exception.

### TC-API-011 Prior Rejected grant not counted
- Cites: BR-004, AC-010. Kind negative. Layer IT (H2, Flyway V1).
- Steps:
  1. Insert via repository a row for donor "test-admin", amount 490000, outcome "Rejected", submittedOn 2026-03-01.
  2. POST `/api/v1/grant-submissions` `{"amount":20000,"organization":"Red Cross","purpose":"disaster relief"}` with a bearer token (fixed clock 2026-12-04).
- Expected: HTTP 201, `outcome` = "Approved", `failedRules` = "" (rejected row not summed).

### TC-API-012 Previous-year approved grant not counted
- Cites: BR-004, AC-010. Kind boundary. Layer IT. ASSUMPTION-001, ASSUMPTION-API-09.
- Steps:
  1. Insert an approved row for "test-admin", amount 490000, submittedOn 2025-12-31.
  2. POST a 20000 submission for Red Cross / disaster relief with fixed clock 2026-01-01.
- Expected: HTTP 201, `outcome` = "Approved" (2025 row outside [2026-01-01, 2027-01-01)).

### TC-API-013 Another donor's approved grants not counted
- Cites: BR-004, AC-010. Kind negative. Layer IT.
- Steps:
  1. Insert an approved row with `donorUsername="other-donor"`, amount 490000, submittedOn 2026-06-01.
  2. POST a 20000 submission as "test-admin" for Red Cross / disaster relief.
- Expected: HTTP 201, `outcome` = "Approved".

### TC-API-014 All rules pass => Approved
- Cites: FR-003, FR-004, BR-005, AC-002. Kind positive. Layer api.
- Steps:
  1. Build `ValidationEngine` with the four real rules (GuideStar mock "Red Cross", repository stub returning null).
  2. Call `validate` with 15000 / "Red Cross" / "disaster relief".
- Expected: `outcome()` = `Outcome.APPROVED` (label "Approved"), four results with `passed` = true, `appliedRuleIds()` = ["BR-001","BR-002","BR-003","BR-004"].

### TC-API-015 Failing rule => Rejected with ids and details
- Cites: FR-004, FR-005, AC-003. Kind negative. Layer api.
- Steps:
  1. Same engine as TC-API-014.
  2. Call `validate` with 30000 / "Red Cross" / "disaster relief".
- Expected: `outcome()` label "Rejected"; `failedRules()` has one entry, `ruleId` "BR-001", `detail` "Grant amount must be less than or equal to 25000".

### TC-API-016 All four rules evaluated even when the first fails
- Cites: FR-003. Kind negative. Layer api.
- Steps:
  1. Same engine; context 30000 / "Unknown Charity" / "Politics rally" with the stub repository returning prior approved total 480000 (480000 + 30000 = 510000 exceeds 500000).
  2. Call `validate`.
- Expected: `results()` size 4 in order BR-001..BR-004; `failedRules()` ids = BR-001, BR-002, BR-003, BR-004; label "Rejected".

### TC-API-017 Same input twice => identical outcome
- Cites: NFR-001, BR-006, AC-009. Kind positive. Layer api.
- Steps:
  1. Call `validate` twice with 30000 / "Unknown Charity" / "disaster relief" and the same stub repository.
  2. Compare the two `ValidationOutcome` values.
- Expected: both equal (same `outcome()` label and same `results()` list incl. details).

### TC-API-018 validation package has no dependency on ai package
- Cites: NFR-001, BR-006, FR-012, AC-009. Kind gate. Layer api.
- Steps:
  1. Load every class in `com.grantcompliance.portal.validation` (`ValidationEngine`, the four rules, `ValidationRule`, the records, `Outcome`) by reflection.
  2. Collect field types, constructor and method parameter and return types, and superinterfaces.
- Expected: no type whose package name starts with `com.grantcompliance.portal.ai`; assertion fails naming the offending class otherwise. This also evidences FR-012 ordering (validation built independent of AI).

### TC-API-019 AI throws or changes answer => outcome unchanged
- Cites: BR-006, AC-009. Kind negative. Layer api.
- Steps:
  1. Run `SubmissionOrchestrator.submit` for 30000 / "Red Cross" / "disaster relief" with a fake `AiGateway` returning Low, then again with a fake returning High, then again with a fake throwing `AiGatewayException`.
  2. Read `outcome` of each saved entity.
- Expected: `outcome` = "Rejected" and `failedRules` = "BR-001" in all three runs.

### TC-API-020 Approved => Low even if AI would say High
- Cites: BR-010, AC-014. Kind negative. Layer api.
- Steps:
  1. Fake `AiGateway` whose `assessRisk` returns `RiskLevel.HIGH` (and records calls).
  2. Call `RiskAssessmentService.assess(Outcome.APPROVED, context, emptyList)`.
- Expected: `Optional.of(RiskLevel.LOW)`; the fake recorded 0 calls.

### TC-API-021 Rejected + AI High => High
- Cites: FR-006, AC-003. Kind positive. Layer api. ASSUMPTION-API-05/06.
- Steps:
  1. Fake `AiGateway.assessRisk` returns `RiskLevel.HIGH`.
  2. Call `assess(Outcome.REJECTED, context(amount 30000, purpose "disaster relief"), [BR-001 failure])`.
- Expected: `Optional.of(RiskLevel.HIGH)`; the gateway received `failedRuleIds` = ["BR-001"].

### TC-API-022 Rejected + politics keyword => High without AI
- Cites: FR-006, AC-013. Kind positive. Layer api. ASSUMPTION-API-06.
- Steps:
  1. Fake `AiGateway` that fails the test if called.
  2. Call `assess(Outcome.REJECTED, context(purpose "Politics fundraising event"), [BR-003 failure])`.
- Expected: `Optional.of(RiskLevel.HIGH)`; gateway call count 0.

### TC-API-023 Rejected + AI unavailable => riskLevel absent
- Cites: FR-006, BR-006, AC-003. Kind negative. Layer api. ASSUMPTION-API-02 (DQ-API-02).
- Steps:
  1. Fake `AiGateway.assessRisk` throws `AiGatewayException`.
  2. Call `assess(Outcome.REJECTED, context(amount 30000, purpose "disaster relief"), [BR-001 failure])`.
- Expected: `Optional.empty()`; no exception; the outcome supplied (Rejected) is not modified by the service.

### TC-API-024 Risk label only Low or High
- Cites: FR-006, BR-010, AC-012. Kind gate. Layer api.
- Steps:
  1. Enumerate `RiskLevel.values()` and read `label()`.
  2. Run submissions 15000 (Approved) and 30000 (Rejected, stub AI) through `SubmissionOrchestrator` and read `riskLevel`.
- Expected: labels are exactly {"Low","High"}; saved `riskLevel` values are "Low" and "High" respectively, never any other string.

### TC-API-025 Explanation references each failed rule id
- Cites: FR-007, AC-004. Kind positive. Layer IT. ASSUMPTION-API-04 (not persisted).
- Steps:
  1. POST `/api/v1/grant-submissions` with 30000 / "Unknown Charity" / "disaster relief"; capture `id` (rejected with BR-001, BR-002).
  2. POST `/api/v1/grant-submissions/{id}/explanation` with the bearer token.
- Expected: HTTP 200; body `submissionId` = captured id; `explanation` contains "BR-001" and "BR-002" (stub text "This grant was rejected because it failed: ...").

### TC-API-026 Explain Approved submission => 409
- Cites: FR-007, AC-004. Kind negative. Layer IT. DQ-009 open.
- Steps:
  1. POST a 15000 / "Red Cross" / "disaster relief" submission; capture `id` (Approved).
  2. POST `/api/v1/grant-submissions/{id}/explanation`.
- Expected: HTTP 409, body `code` = "NOT_REJECTED", `message` = "Only rejected submissions can be explained".

### TC-API-027 Explain unknown id => 404
- Cites: FR-007, AC-004. Kind negative. Layer IT.
- Steps:
  1. Log in and obtain token.
  2. POST `/api/v1/grant-submissions/does-not-exist/explanation`.
- Expected: HTTP 404, `code` = "NOT_FOUND", `message` = "Submission not found".

### TC-API-028 Explain with AI unavailable => 503
- Cites: FR-007, AC-004. Kind negative. Layer api. ASSUMPTION-API-02.
- Steps:
  1. Repository mock returns a Rejected entity (`failedRules`="BR-001", `failedRuleDetails`="Grant amount must be less than or equal to 25000"); fake `AiGateway.explainRejection` throws `AiGatewayException`.
  2. Call `RejectionExplanationService.explain("s-1")`.
- Expected: throws `ApiException` with status 503, `code` = "AI_UNAVAILABLE", `message` = "AI service unavailable".

### TC-API-029 Extraction of example sentence
- Cites: FR-010, AC-005. Kind positive. Layer IT.
- Steps:
  1. Log in; get token.
  2. POST `/api/v1/grant-extractions` `{"text":"I want to donate $15,000 to Red Cross for disaster relief."}`.
- Expected: HTTP 200; `amount` = 15000, `organization` = "Red Cross", `purpose` = "disaster relief".

### TC-API-030 Extraction never saves anything
- Cites: FR-010, BR-008, AC-006. Kind negative. Layer IT.
- Steps:
  1. Count rows via `GrantSubmissionRepository.count()` (expect baseline N); POST `/api/v1/grant-extractions` with the example sentence.
  2. Call `GET /api/v1/grant-submissions` and count again.
- Expected: HTTP 200 on extraction; `count()` still N and the GET array length unchanged (no submission created automatically).

### TC-API-031 Sentence without amount => null amount
- Cites: FR-010, AC-005. Kind boundary. Layer IT. DQ-010 open.
- Steps:
  1. POST `/api/v1/grant-extractions` `{"text":"I want to donate to Red Cross for disaster relief."}`.
  2. Read the JSON body.
- Expected: HTTP 200 (no error); `amount` = null, `organization` = "Red Cross", `purpose` = "disaster relief".

### TC-API-032 Extracted values submitted => same outcome as manual
- Cites: BR-007, AC-006. Kind positive. Layer IT.
- Steps:
  1. POST `/api/v1/grant-extractions` with the example sentence, and POST `/api/v1/grant-submissions` with the returned amount/organization/purpose.
  2. POST `/api/v1/grant-submissions` again with manually typed `{"amount":15000,"organization":"Red Cross","purpose":"disaster relief"}`.
- Expected: both 201 with identical `outcome` ("Approved"), `rulesApplied` ("BR-001,BR-002,BR-003,BR-004"), `riskLevel` ("Low").

### TC-API-033 Approved submission persisted
- Cites: FR-008, BR-009, AC-008. Kind positive. Layer IT. ASSUMPTION-API-03.
- Steps:
  1. POST 15000 / "Red Cross" / "disaster relief" with fixed clock 2026-12-04 and fake id "id-1".
  2. Load row `id-1` from `GrantSubmissionRepository`.
- Expected: row `outcome` = "Approved", `rulesApplied` = "BR-001,BR-002,BR-003,BR-004", `failedRules` = "", `donorUsername` = "test-admin", `submittedOn` = 2026-12-04.

### TC-API-034 Rejected submission persisted
- Cites: FR-008, BR-009, FR-005, AC-008. Kind positive. Layer IT. ASSUMPTION-API-03.
- Steps:
  1. POST 30000 / "Red Cross" / "disaster relief" with fake id "id-2".
  2. Load row `id-2`.
- Expected: `outcome` = "Rejected", `failedRules` = "BR-001", `failedRuleDetails` = "Grant amount must be less than or equal to 25000", `rulesApplied` = "BR-001,BR-002,BR-003,BR-004".

### TC-API-035 History returns outcome, riskLevel, failedRules
- Cites: FR-009, AC-008. Kind positive. Layer IT. DQ-API-09 (all submissions returned).
- Steps:
  1. POST a 15000 Red Cross submission and a 30000 Red Cross submission.
  2. GET `/api/v1/grant-submissions` with the bearer token.
- Expected: HTTP 200, array of 2; entry for 15000 has `outcome` "Approved", `riskLevel` "Low", `failedRules` ""; entry for 30000 has `outcome` "Rejected", `riskLevel` "High", `failedRules` "BR-001".

### TC-API-036 Missing organization => 400
- Cites: FR-002, AC-002. Kind negative. Layer IT. ASSUMPTION-API-08.
- Steps:
  1. POST `/api/v1/grant-submissions` `{"amount":15000,"purpose":"disaster relief"}` with token.
  2. Read response body.
- Expected: HTTP 400, `code` = "VALIDATION_ERROR", `message` contains "organization"; no row saved.

### TC-API-037 Missing amount => 400
- Cites: FR-002, AC-002. Kind negative. Layer IT. ASSUMPTION-API-08.
- Steps:
  1. POST `{"organization":"Red Cross","purpose":"disaster relief"}` with token.
  2. Read response body.
- Expected: HTTP 400, `code` = "VALIDATION_ERROR", `message` = "amount is required"; no row saved.

### TC-API-038 POST valid grant => 201 Approved Low
- Cites: FR-004, FR-006, AC-002. Kind positive. Layer IT.
- Steps:
  1. Log in, then POST `{"amount":15000,"organization":"Red Cross","purpose":"disaster relief"}`.
  2. Read the body.
- Expected: HTTP 201; `outcome` = "Approved", `riskLevel` = "Low", `failedRules` = "".

### TC-API-039 POST 30000 => 201 Rejected High
- Cites: FR-004, FR-005, FR-006, AC-003. Kind negative. Layer IT. ASSUMPTION-API-05.
- Steps:
  1. POST `{"amount":30000,"organization":"Red Cross","purpose":"disaster relief"}` with token.
  2. Read the body.
- Expected: HTTP 201; `outcome` = "Rejected", `riskLevel` = "High", `failedRules` contains "BR-001".

### TC-API-040 Login success => 200 token
- Cites: FR-001, AC-001, AC-011. Kind positive. Layer IT. ASSUMPTION-API-07.
- Steps:
  1. Start context with `grantcompliance.auth.username=test-admin`, `password=test-fixture-secret`.
  2. POST `/api/v1/auth/login` `{"username":"test-admin","password":"test-fixture-secret"}`.
- Expected: HTTP 200; `token` is a non-blank string and works as bearer on GET `/api/v1/grant-submissions` (200).

### TC-API-041 Wrong credential => 401
- Cites: FR-001, AC-011. Kind negative. Layer IT.
- Steps:
  1. POST `/api/v1/auth/login` `{"username":"test-admin","password":"wrong-value"}`.
  2. Read body.
- Expected: HTTP 401, `code` = "UNAUTHORIZED", `message` = "Invalid credentials"; no `token` field.

### TC-API-042 Protected endpoint without token => 401
- Cites: FR-001, AC-011. Kind negative. Layer IT.
- Steps:
  1. GET `/api/v1/grant-submissions` with no Authorization header.
  2. GET `/api/v1/grant-submissions` with `Authorization: Bearer not-a-real-token`.
- Expected: both HTTP 401, body `{"code":"UNAUTHORIZED","message":"Authentication required"}`.

### TC-API-043 No default credential
- Cites: NFR-004. Kind gate. Layer api.
- Steps:
  1. Instantiate `new AuthProperties()` and read `getUsername()` and `getPassword()`.
  2. Read `src/main/resources/application.yml` and scan `modules/api/src/main` for a literal assignment to either key other than the placeholders `${GRANT_AUTH_USERNAME}` / `${GRANT_AUTH_PASSWORD}`.
- Expected: both getters return null; `application.yml` auth values are exactly the two placeholders with no `:default` suffix; no credential literal found.

### TC-API-044 Annual limit read from property
- Cites: NFR-002, BR-004, AC-010. Kind boundary. Layer IT.
- Steps:
  1. Start context with `grantcompliance.rules.annual-donor-limit=1000`; POST 1000 / "Red Cross" / "disaster relief".
  2. POST a second submission of 1 for the same donor.
- Expected: first 201 `outcome` "Approved"; second 201 `outcome` "Rejected", `failedRules` = "BR-004", `failedRuleDetails` = "Annual donor limit of 1000 would be exceeded".

### TC-API-045 Added: organization match is exact
- Cites: BR-002, AC-003. Kind negative. Layer api. ASSUMPTION-API-10 (DQ-017/DQ-API-08).
- Steps:
  1. `ApprovedOrganizationRule` with mock list ["Red Cross"].
  2. Evaluate contexts with `organization="red cross"` then `" Red Cross"` (leading space).
- Expected: both `passed` = false, `ruleId` "BR-002".

### TC-API-046 Added: blank username => 400
- Cites: FR-001, AC-011. Kind negative. Layer IT. ASSUMPTION-API-08.
- Steps:
  1. POST `/api/v1/auth/login` `{"username":"","password":"test-fixture-secret"}`.
  2. Read body.
- Expected: HTTP 400, `code` = "VALIDATION_ERROR", `message` = "Invalid fields: username".

### TC-API-047 Added: extraction with AI unavailable => 503
- Cites: FR-010, AC-005. Kind negative. Layer api. ASSUMPTION-API-02.
- Steps:
  1. Fake `AiGateway.extractGrantFields` throws `AiGatewayException`.
  2. Call `GrantExtractionService.extract("I want to donate $15,000 to Red Cross for disaster relief.")`.
- Expected: `ApiException` status 503, `code` "AI_UNAVAILABLE".

### TC-API-048 Added: extraction and explanation without token => 401
- Cites: FR-001, FR-007, FR-010, AC-011. Kind negative. Layer IT. ASSUMPTION-API-07.
- Steps:
  1. POST `/api/v1/grant-extractions` with the example sentence and no Authorization header.
  2. POST `/api/v1/grant-submissions/any-id/explanation` with no Authorization header.
- Expected: both HTTP 401 with `code` "UNAUTHORIZED"; no repository access occurs.

### TC-API-049 Added: malformed JSON body => 400
- Cites: FR-002, AC-002. Kind negative. Layer IT. ASSUMPTION-API-08.
- Steps:
  1. POST `/api/v1/grant-submissions` with body `{"amount":` and content-type application/json plus token.
  2. Read body.
- Expected: HTTP 400, `code` = "VALIDATION_ERROR", `message` = "Malformed request body".

### TC-API-050 Added: Rejected with AI unavailable persists null risk
- Cites: FR-006, FR-008, AC-008. Kind negative. Layer IT. ASSUMPTION-API-02 (DQ-API-02).
- Steps:
  1. Test config replaces `AiGateway` with a fake throwing `AiGatewayException` on `assessRisk`; POST 30000 / "Red Cross" / "disaster relief".
  2. Load the saved row and GET `/api/v1/grant-submissions`.
- Expected: HTTP 201 with `outcome` "Rejected", `riskLevel` null; saved row `risk_level` is null; history entry shows `riskLevel` null.

### TC-API-051 Added: missing or blank purpose => 400
- Cites: FR-002, AC-002. Kind negative. Layer IT. ASSUMPTION-API-08.
- Steps:
  1. POST `/api/v1/grant-submissions` `{"amount":15000,"organization":"Red Cross"}` (purpose absent) with token.
  2. POST the same body with `"purpose":"   "` (whitespace only) with token.
  3. Read each response body and count rows in the submissions table.
- Expected: both HTTP 400, `code` = "VALIDATION_ERROR", `message` = "Invalid fields: purpose" (`@NotBlank` on `purpose`); table row count unchanged, nothing saved and no rule or AI call made.

### TC-API-052 Added: blank-string organization => 400
- Cites: FR-002, AC-002. Kind negative. Layer IT. ASSUMPTION-API-08.
- Steps:
  1. POST `/api/v1/grant-submissions` `{"amount":15000,"organization":"","purpose":"disaster relief"}` with token.
  2. POST the same body with `"organization":"   "`.
  3. Read each response body and count rows in the submissions table.
- Expected: both HTTP 400, `code` = "VALIDATION_ERROR", `message` = "Invalid fields: organization" (`@NotBlank` on `organization`); table row count unchanged, nothing saved.

## Out-of-slice and constraint items (not silently dropped)

Expand run update: FR-011 and the UI half of AC-006 are now designed in TC-UI-048, 049, 050 (UI not implemented). NFR-003 now also has TC-NFR-001 and TC-NFR-002. FR-012 is unchanged (structural).

| item | disposition |
|------|-------------|
| FR-011 / AC-006 UI part (donor reviews the auto-populated form; nothing auto-submitted by the screen) | UI slice SP-11 (/implement-ui). API half of AC-006 is covered by TC-API-030 and TC-API-032. |
| FR-012 (validation service built first; Explain Rejection consumes its output) | Ordering/delivery constraint, not a runtime behavior. Evidenced by TC-API-018 (validation package independent of ai package), TC-API-025 (explanation derived from persisted validation output) and the S1 plan SP ordering. |
| NFR-003 (layered flow Frontend -> Backend -> Validation Engine -> AI -> DB) | Architecture constraint. Evidenced by package structure and TC-API-018; no runtime test beyond that. Marked structural in the coverage doc. |

## Open assumptions and DQs referenced

ASSUMPTION-001, ASSUMPTION-S1-04, ASSUMPTION-S1-05, ASSUMPTION-API-02..-10; DQ-API-02, DQ-API-08, DQ-API-09, DQ-009, DQ-010, DQ-011, DQ-017, DQ-019, DQ-020, DQ-014. Cases do not resolve these; expected values follow the current Java and design contract.

---

# UI case bodies (SP-09, TC-UI-001..031)

Common to all UI cases: priority P0 unless noted (FR/AC P0 in BRD). Source of expected results is cited per case; none invented. Paths relative to `modules/ui/`. Unit/component cases use jsdom with `fetch` stubbed (fake fixture values from `tests/unit/fixtures.ts`). E2E cases need the running stack and `E2E_USER`/`E2E_PASSWORD` in the environment (no value recorded). OpenAPI = `contracts/openapi/grant-compliance-v1.yaml`.

### TC-UI-001 Copy is BRD terms or bracketed placeholders
- Cites: FR-001; DQ-006 (no remember-me/forgot). Priority P1. Type unit. File `tests/unit/copy.test.ts`.
- Steps: 1. Iterate every entry of `copy`. 2. Check each value is `[...]` or one of `BRD_TERMS`. 3. Check no key contains "remember" or "forgot".
- Expected: all values pass; no such keys. Source: BRD terms Outcome, Risk level, Failed rules, Approved, Rejected, Low, High; README DQ-UI-01.

### TC-UI-002 Failed-rule ids paired with details in order
- Cites: FR-005, AC-003. P0. unit. File `tests/unit/failedRules.test.ts`.
- Steps: 1. `parseFailedRules("BR-001,BR-003","first detail; second detail")`. 2. Read the returned array of `{id, detail}` objects in order.
- Expected: `[{id:"BR-001",detail:"first detail"},{id:"BR-003",detail:"second detail"}]`. Source: OpenAPI failedRules/failedRuleDetails encoding (README `lib/failedRules.ts`).

### TC-UI-003 No failed rules gives empty list
- Cites: FR-005, AC-002. P0. unit. File `tests/unit/failedRules.test.ts`.
- Steps: 1. `parseFailedRules("","")`. 2. Read the returned array and its length.
- Expected: `[]`. Source: OpenAPI (Approved response has empty failedRules).

### TC-UI-004 login request shape, no Authorization header
- Cites: FR-001, AC-001, AC-011. P0. unit. File `tests/unit/client.test.ts`.
- Steps: 1. Stub fetch 200 `{token}`. 2. Call `login({username,password})` with fixture values. 3. Inspect the fetch call.
- Expected: returns `{token}`; URL `/api/v1/auth/login`; method POST; JSON body equals the credentials; no `Authorization` header. Source: OpenAPI `login` (security none).

### TC-UI-005 login 401 maps to ApiError UNAUTHORIZED
- Cites: FR-001, AC-011. P0. unit. File `tests/unit/client.test.ts`.
- Steps: 1. Stub fetch 401 `{code:"UNAUTHORIZED",message:"x"}`. 2. Call `login` with a wrong password.
- Expected: rejects with ApiError `status` 401, `code` "UNAUTHORIZED". Source: OpenAPI ErrorResponse; AC-011 (wrong credential fails).

### TC-UI-006 createGrantSubmission sends Bearer + 3 fields, returns typed record
- Cites: FR-002, FR-004, AC-002. P0. unit. File `tests/unit/client.test.ts`.
- Steps: 1. Stub fetch 201 with approved record. 2. Call `createGrantSubmission(token,{amount:15000,organization:"Red Cross",purpose:"disaster relief"})`.
- Expected: returns the record; URL `/api/v1/grant-submissions`; `Authorization` = `Bearer <token>`; body equals exactly the three fields. Source: OpenAPI `createGrantSubmission` (bearerAuth, GrantSubmissionRequest).

### TC-UI-007 400 VALIDATION_ERROR maps to ApiError
- Cites: FR-002, AC-002. P0. unit. File `tests/unit/client.test.ts`.
- Steps: 1. Stub 400 `{code:"VALIDATION_ERROR",message:"Invalid fields: organization"}`. 2. Call `createGrantSubmission`.
- Expected: rejects with `status` 400, `code` "VALIDATION_ERROR". Source: OpenAPI 400 response; TC-API-036/052.

### TC-UI-008 401 on protected operation maps to ApiError 401
- Cites: FR-001, AC-011. P0. unit. File `tests/unit/client.test.ts`.
- Steps: 1. Stub 401 UNAUTHORIZED. 2. Call `createGrantSubmission`.
- Expected: rejects with `status` 401. Source: OpenAPI 401; TC-API-042.

### TC-UI-009 Non-JSON 500 and network failure give code null
- Cites: FR-002. P1. unit. File `tests/unit/client.test.ts`.
- Steps: 1. Stub fetch returning body `<html>` status 500; call. 2. Stub fetch rejecting with TypeError; call.
- Expected: first: ApiError `status` 500, `code` null. Second: instance of ApiError with `status` 0, `code` null. Source: client design (README wiring: "400/other: field error slot"); no contract code is invented.

### TC-UI-010 LoginForm fields, button, no checkbox/link
- Cites: FR-001, AC-001; DQ-006. P0. component. File `tests/unit/LoginForm.test.tsx`.
- Steps: 1. Render LoginForm (not failed, not pending). 2. Query the DOM for the h1, the username field, the password field, the login button, any checkbox and any link.
- Expected: h1 = `copy.loginTitle`; labelled username field; labelled password field with `type=password`; login button; no checkbox; no link. Source: BRD FR-001 and DQ-006 (mock login, no extras); design brief placeholders.

### TC-UI-011 LoginForm submits entered values
- Cites: FR-001, AC-001. P0. component. File `tests/unit/LoginForm.test.tsx`.
- Steps: 1. Type fixture username and password. 2. Click login.
- Expected: `onSubmit` called with (username, password). Source: README wiring row 1.

### TC-UI-012 Login failure slot only after failure
- Cites: FR-001, AC-011. P0. component. File `tests/unit/LoginForm.test.tsx`.
- Steps: 1. Render with `failed=false`; check slot. 2. Rerender with `failed`.
- Expected: no `login-error` element at first; afterwards an alert with `copy.loginFailed`. Source: AC-011; README wiring.

### TC-UI-013 GrantForm fields, multi-line purpose, submit
- Cites: FR-002. P0. component. File `tests/unit/GrantForm.test.tsx`.
- Steps: 1. Render GrantForm (not failed, not pending). 2. Query the DOM for the three labelled fields, the purpose element type, the submit button and any `field-error` element.
- Expected: labelled grant amount, grantee organization, purpose (a TEXTAREA) and submit button; no `field-error` element. Source: FR-002 (amount, organization, purpose).

### TC-UI-014 GrantForm submits numeric amount + text
- Cites: FR-002, AC-002. P0. component. File `tests/unit/GrantForm.test.tsx`.
- Steps: 1. Type 15000, "Red Cross", "disaster relief". 2. Click submit.
- Expected: `onSubmit({amount:15000,organization:"Red Cross",purpose:"disaster relief"})` with amount of type number. Source: OpenAPI GrantSubmissionRequest (`amount` number).

### TC-UI-015 Empty amount: error slot, no submit
- Cites: FR-002. P1. component. File `tests/unit/GrantForm.test.tsx`.
- Steps: 1. Type organization only. 2. Click submit.
- Expected: `onSubmit` not called; alert with `copy.fieldError`. Source: ASSUMPTION-UI-04 (schema-boundary check only; contract type number). Not a business rule.

### TC-UI-016 Server-failure error slot; submit disabled while pending
- Cites: FR-002. P1. component. File `tests/unit/GrantForm.test.tsx`.
- Steps: 1. Render with `failed`. 2. Rerender with `pending`.
- Expected: alert with `copy.fieldError`; then submit button disabled. Source: ASSUMPTION-UI-05.

### TC-UI-017 Rejected/High + failed rules list
- Cites: FR-004, FR-005, FR-006, AC-003, AC-012. P0. component. File `tests/unit/ResultView.test.tsx`.
- Steps: 1. Render ResultView with Rejected, High, failedRules "BR-001", detail "Grant amount must be less than or equal to 25000". 2. Read the outcome text, risk text, the "Failed rules" heading and the list items inside `failed-rules`.
- Expected: labels Outcome and Risk level; outcome text "Rejected"; risk text "High"; heading "Failed rules"; exactly 1 list item containing "BR-001" and the detail. Source: BRD FR-005/BR-001; OpenAPI example.

### TC-UI-018 Approved/Low, no failed rules
- Cites: FR-004, FR-006, BR-010, AC-002, AC-012, AC-014. P0. component. File `tests/unit/ResultView.test.tsx`.
- Steps: 1. Render ResultView with Approved, Low, empty failed rules. 2. Read the outcome text, risk text and query for `failed-rules` and the text "Failed rules".
- Expected: outcome "Approved"; risk "Low"; no `failed-rules` list and no "Failed rules" text. Source: AC-002, AC-014, BR-010 (UI displays what the API returns).

### TC-UI-019 Null/absent risk leaves empty slot, outcome shown
- Cites: FR-004, FR-006, AC-012; DQ-API-02. P1. component. File `tests/unit/ResultView.test.tsx`.
- Steps: 1. Render Rejected with `riskLevel: null`. 2. Rerender with `riskLevel` omitted.
- Expected: outcome "Rejected" shown; `risk-slot` empty; no `risk-level` element. Source: OpenAPI riskLevel optional/nullable (AI unavailable, TC-API-023/050); no placeholder risk text invented.

### TC-UI-020 Login success shows grant form
- Cites: FR-001, AC-001, AC-011. P0. component. File `tests/unit/PortalApp.test.tsx`.
- Steps: 1. Render PortalApp. 2. Stub login 200. 3. Enter fixture credentials, click login.
- Expected: h1 = `copy.formTitle` appears; username field no longer present. Source: FR-001, AC-001, AC-011 (mock login succeeds).

### TC-UI-021 Login failure stays on login with slot
- Cites: FR-001, AC-011. P0. component. File `tests/unit/PortalApp.test.tsx`.
- Steps: 1. Stub login 401. 2. Enter username and "wrong", click login.
- Expected: alert with `copy.loginFailed`; h1 still `copy.loginTitle`. Source: AC-011.

### TC-UI-022 Submit shows Approved/Low then Rejected/High with failed rules, Bearer sent
- Cites: FR-002, FR-004, FR-005, FR-006, AC-002, AC-003. P0. component. File `tests/unit/PortalApp.test.tsx`.
- Steps: 1. Log in. 2. Stub 201 approved; submit 15000/Red Cross/disaster relief. 3. Stub 201 rejected; change amount to 30000; submit.
- Expected: first outcome "Approved", risk "Low", second call carries `Bearer <token>` and body of three fields; then "Rejected", risk "High", failed rules contain "BR-001". Source: AC-002, AC-003; the UI shows the stubbed server result and applies no rules (README).

### TC-UI-023 Server 400 shows field error, no result
- Cites: FR-002. P0. component. File `tests/unit/PortalApp.test.tsx`.
- Steps: 1. Log in. 2. Stub 400 VALIDATION_ERROR. 3. Fill and submit.
- Expected: alert with `copy.fieldError`; no `result-view`. Source: OpenAPI 400; README wiring row 2.

### TC-UI-024 401 on submit returns to login
- Cites: FR-001, AC-011. P0. component. File `tests/unit/PortalApp.test.tsx`.
- Steps: 1. Log in. 2. Stub submit 401. 3. Fill and submit.
- Expected: h1 `copy.loginTitle` is shown. Source: ASSUMPTION-UI-03 (not stated in BRD beyond FR-001 and OpenAPI 401).

### TC-UI-025 Token not rendered, logged or stored
- Cites: NFR-004; rule 02; ASSUMPTION-UI-02. P0. component. File `tests/unit/PortalApp.test.tsx`.
- Steps: 1. Spy console log/info/warn/error/debug. 2. Log in, submit an approved grant. 3. Inspect DOM, console calls, session/local storage.
- Expected: token string absent from rendered HTML and all console calls; sessionStorage and localStorage length 0. Source: CLAUDE.md prime directive 4; ASSUMPTION-UI-02.

### TC-UI-026 Valid login shows form (e2e)
- Cites: FR-001, AC-001, AC-011. P0. e2e. File `e2e/sp09-journey.spec.ts`.
- Steps: 1. Open `/`. 2. Enter `E2E_USER`/`E2E_PASSWORD` from the environment. 3. Click login.
- Expected: h1 `[Form title]` visible. Source: AC-001, AC-011; contract login 200.

### TC-UI-027 Wrong credential shows failure slot (e2e)
- Cites: FR-001, AC-011. P0. e2e. File `e2e/sp09-journey.spec.ts`.
- Steps: 1. Open `/` and enter `E2E_USER` with the environment password plus suffix "-wrong". 2. Click the login button and read the `login-error` slot and the username field.
- Expected: `login-error` text `[Label: login failed message]`; username field still visible. Source: AC-011; contract login 401.

### TC-UI-028 15000 valid grant => Approved, Low (e2e)
- Cites: FR-002, FR-004, FR-006, BR-010, AC-002, AC-014. P0. e2e. File `e2e/sp09-journey.spec.ts`.
- Steps: 1. Log in. 2. Submit 15000 / Red Cross / disaster relief.
- Expected: outcome "Approved"; risk "Low"; zero `failed-rules` elements. Source: AC-002; OpenAPI valid example; TC-API-038. Note BR-004 accumulation across repeat runs (spec header comment).

### TC-UI-029 30000 => Rejected, High, BR-001 (e2e)
- Cites: FR-004, FR-005, FR-006, BR-001, AC-003. P0. e2e. File `e2e/sp09-journey.spec.ts`.
- Steps: 1. Log in. 2. Submit 30000 / Red Cross / disaster relief.
- Expected: outcome "Rejected"; risk "High"; failed rules contain "BR-001". Source: AC-003, BR-001; TC-API-039 (High per ASSUMPTION-API-05).

### TC-UI-030 Exactly 25000 => Approved (e2e)
- Cites: FR-004, BR-001, AC-007. P0. e2e. File `e2e/sp09-journey.spec.ts`.
- Steps: 1. Log in. 2. Submit 25000 / Red Cross / disaster relief.
- Expected: outcome "Approved". Source: AC-007 (exactly 25000 passes BR-001); TC-API-001. BR-004 history may affect repeated runs (spec header).

### TC-UI-031 Blank organization => field error, no result (e2e)
- Cites: FR-002, AC-002. P0. e2e. File `e2e/sp09-journey.spec.ts`.
- Steps: 1. Log in. 2. Submit 15000 / "" / disaster relief.
- Expected: `field-error` visible; no `result-view`. Source: OpenAPI 400 on blank organization; TC-API-052.

### TC-UI-032 Initial render shows login only
- Cites: FR-001, AC-001. P0. component. File `tests/unit/PortalApp.test.tsx`.
- Steps: 1. Render PortalApp with `fetch` stubbed. 2. Inspect the DOM without any interaction.
- Expected: h1 `copy.loginTitle`, username and password fields and the login button are present; h1 `copy.formTitle`, grant amount field, submit button and `result-view` are absent; `fetch` was not called. Source: FR-001 (log in before using the portal); AC-001.

### TC-UI-033 Two failed rules render as separate list items
- Cites: FR-005, AC-003. P0. component. File `tests/unit/ResultView.test.tsx`.
- Steps: 1. Render ResultView with a rejected result whose failedRules is "BR-001,BR-002" and failedRuleDetails is two semicolon-separated details. 2. Read the list items inside `failed-rules`.
- Expected: exactly 2 list items; item 1 contains "BR-001" and the first detail and not "BR-002"; item 2 contains "BR-002" and the second detail and not "BR-001". Source: FR-005, AC-003; complements TC-UI-017 (one failure) and TC-UI-002 (parsing).

### TC-UI-034 No hard-coded credential under modules/ui
- Cites: NFR-004; rule 02. P0. gate. File `tests/unit/credentials.test.ts`.
- Steps: 1. Walk all text files under `modules/ui` excluding node_modules, .next, lockfile, binaries and the test file itself. 2. Flag E2E_USER or E2E_PASSWORD assigned a non-empty literal, and any password/passwd/pwd/secret key assigned a quoted literal. 3. Allow empty values, the single fake marker from `tests/unit/fixtures.ts`, bracketed copy placeholders, and process.env reads.
- Expected: zero violations; only key names and file:line locations are reported, never values. Source: CLAUDE.md prime directive 4; NFR-004; mirrors TC-API-043.

## UI out-of-slice items (not covered by TC-UI-001..034)

Superseded by the expand run: every row below now has designed cases in TC-UI-035..055 (SP-10 and SP-11 UI still NOT implemented). Rows kept as the SP-09 record.

| item | owner | disposition |
|------|-------|-------------|
| FR-007 / AC-004 Explain Rejection (click, AI explanation shown) | SP-10 | Not covered; `explainRejection` not wired in SP-09. API half: TC-API-025..028 |
| FR-009 / AC-008 history view (outcome, risk level, failed rules); `listGrantSubmissions` | SP-10 | Not covered. API half: TC-API-033..035 |
| FR-010 / AC-005 natural-language input and auto-populate; `extractGrantFields` | SP-11 | Not covered |
| FR-011 / AC-006 UI review before submit; BR-008 | SP-11 | Not covered (consistent with API-section row above) |

## UI gap rows (in-scope situations with no automated case)

| gap_id | situation | status |
|--------|-----------|--------|
| GAP-UI-01 | FR-001 "must log in before using the portal": no test asserts the grant form is not reachable before login (TC-UI-010/013 render components in isolation; TC-UI-024 covers return to login on 401 only). Initial login-first state is implicit in TC-UI-020/021 but not asserted as its own case | Closed by TC-UI-032 (written, not run) |
| GAP-UI-02 | AC-003 second trigger "unapproved organization" (BR-002) and BR-003/BR-004 rejection shown in UI: only BR-001 is exercised (TC-UI-017/022/029) | Closed by design in the expand run: TC-UI-056..059, TC-API-056..058 (UI scripts not written) |
| GAP-UI-03 | FR-005 multiple failed rules rendered as multiple list items: TC-UI-002 covers parsing, but no ResultView case with 2+ failures (TC-UI-017 asserts exactly 1) | Closed by TC-UI-033 (written, not run) |
| GAP-UI-04 | AC-012 "risk only Low or High": tests show Low and High and the empty slot; UI does no mapping, so no case for other values (enforced by API, TC-API-024) | Closed by design in the expand run: TC-UI-046 (history risk column) plus TC-API-024 |
| GAP-UI-05 | NaN/negative/zero amount and DQ-API-04 limits: unspecified; only empty amount is checked (TC-UI-015, ASSUMPTION-UI-04) | Blocked on DQ-API-04: documented in TC-BLK-003 |
| GAP-UI-06 | Accessibility (labels, focus, `aria-live`, contrast) and logout/session expiry (UIG-06) have no cases; copy approval pending DQ-UI-01 | Blocked: documented in TC-BLK-012 (DQ-TC-02, DQ-UI-01) |
| GAP-UI-07 | Network-failure path at UI level (TC-UI-009 is client-level only); no PortalApp case for 500/network showing the field error slot | Closed by design in the expand run: TC-UI-060 (script not written) |

---

# Expand case bodies: API additions (TC-API-053..080)

Common: base path `/api/v1`, bearer token from `POST /api/v1/auth/login` with the fixture login, fixed UTC `Clock` 2026-12-04 unless a case sets another date, stub AI unless a case replaces `AiGateway`, GuideStar mock ["Red Cross"], keywords ["Politics"], limit 500000. Layer `IT` = Spring Boot + H2 + MockMvc (as TC-API-011). Error envelope `{code, message}`. All designed from the BRD v0.4 and the OAS; none has been run.

### TC-API-053 Login with blank password => 400
- Cites: FR-001, AC-011. Kind negative. Layer IT. Source: BRD FR-001; OAS `login`, `LoginRequest` (both fields required, non-blank). ASSUMPTION-API-08.
- Steps:
  1. POST `/api/v1/auth/login` `{"username":"test-admin","password":""}`.
  2. POST `/api/v1/auth/login` `{"username":"test-admin","password":"   "}`; read each body.
- Expected: both HTTP 400, `code` = "VALIDATION_ERROR", `message` = "Invalid fields: password"; no `token` field in either body.

### TC-API-054 Non-numeric amount => 400 Malformed request body
- Cites: FR-002, AC-002. Kind negative. Layer IT. Source: OAS `GrantSubmissionRequest.amount` type number, `createGrantSubmission` 400 (unreadable body). ASSUMPTION-API-08.
- Steps:
  1. POST `/api/v1/grant-submissions` with token and body `{"amount":"abc","organization":"Red Cross","purpose":"disaster relief"}`.
  2. Count rows in the submissions table before and after.
- Expected: HTTP 400, `code` = "VALIDATION_ERROR", `message` = "Malformed request body"; row count unchanged; no rule or AI call made.

### TC-API-055 All four rules fail in one submission
- Cites: FR-003, FR-005, FR-008, BR-009, AC-003, AC-008. Kind negative. Layer IT. Source: BRD FR-003, FR-005, BR-009; OAS `failedRules`, `failedRuleDetails`, `rulesApplied`. ASSUMPTION-API-03.
- Steps:
  1. Seed an Approved row for "test-admin", amount 480000, `submittedOn` 2026-03-01.
  2. POST `/api/v1/grant-submissions` `{"amount":30000,"organization":"Unknown Charity","purpose":"Politics rally"}` with token; capture `id`.
  3. Load the stored row by `id`.
- Expected: HTTP 201; `outcome` = "Rejected"; `rulesApplied` = "BR-001,BR-002,BR-003,BR-004"; `failedRules` = "BR-001,BR-002,BR-003,BR-004"; `failedRuleDetails` = "Grant amount must be less than or equal to 25000; Only approved organizations may receive grants; Grants may not fund political activities; Annual donor limit of 500000 would be exceeded"; the stored row holds the same three values.

### TC-API-056 POST unapproved organization => Rejected, High, BR-002
- Cites: BR-002, FR-004, FR-006, AC-003. Kind negative. Layer IT. Source: BRD BR-002, AC-003 ("or an unapproved organization"). ASSUMPTION-S1-04, ASSUMPTION-API-05.
- Steps:
  1. POST `/api/v1/grant-submissions` `{"amount":15000,"organization":"Unknown Charity","purpose":"disaster relief"}` with token.
  2. Read the body.
- Expected: HTTP 201; `outcome` = "Rejected"; `riskLevel` = "High"; `failedRules` = "BR-002"; `failedRuleDetails` = "Only approved organizations may receive grants".

### TC-API-057 POST purpose with Politics => Rejected, High, BR-003
- Cites: BR-003, FR-006, AC-013. Kind negative. Layer IT. Source: BRD BR-003, AC-013. ASSUMPTION-S1-05, ASSUMPTION-API-06.
- Steps:
  1. Replace `AiGateway` with `ScriptedAiGateway` that records calls.
  2. POST `/api/v1/grant-submissions` `{"amount":15000,"organization":"Red Cross","purpose":"Politics fundraising event"}` with token.
- Expected: HTTP 201; `outcome` = "Rejected"; `failedRules` = "BR-003"; `failedRuleDetails` = "Grants may not fund political activities"; `riskLevel` = "High"; the scripted gateway recorded 0 `assessRisk` calls.

### TC-API-058 Annual total 500001 end to end => Rejected BR-004
- Cites: BR-004, AC-010. Kind boundary. Layer IT. Source: BRD BR-004, AC-010 (500001 fails). ASSUMPTION-001.
- Steps:
  1. Seed an Approved row for "test-admin", amount 475001, `submittedOn` 2026-03-01.
  2. POST `/api/v1/grant-submissions` `{"amount":25000,"organization":"Red Cross","purpose":"disaster relief"}` with token (475001 + 25000 = 500001).
- Expected: HTTP 201; `outcome` = "Rejected"; `failedRules` = "BR-004" (BR-001 passes at exactly 25000); `failedRuleDetails` = "Annual donor limit of 500000 would be exceeded".

### TC-API-059 Annual total exactly 500000 end to end => Approved
- Cites: BR-004, AC-010. Kind boundary. Layer IT. Source: BRD BR-004, AC-010 (exactly 500000 passes). ASSUMPTION-001.
- Steps:
  1. Seed an Approved row for "test-admin", amount 475000, `submittedOn` 2026-03-01.
  2. POST `/api/v1/grant-submissions` `{"amount":25000,"organization":"Red Cross","purpose":"disaster relief"}` with token (total 500000).
- Expected: HTTP 201; `outcome` = "Approved"; `riskLevel` = "Low"; `failedRules` = "".

### TC-API-060 Row dated first day of the year counts
- Cites: BR-004, AC-010. Kind boundary. Layer IT. Source: BRD BR-004 (calendar year), ASSUMPTION-001, ASSUMPTION-API-09.
- Steps:
  1. Set the fixed clock to 2026-01-01. Seed an Approved row for "test-admin", amount 490000, `submittedOn` 2026-01-01.
  2. POST `/api/v1/grant-submissions` `{"amount":20000,"organization":"Red Cross","purpose":"disaster relief"}` with token.
- Expected: HTTP 201; `outcome` = "Rejected"; `failedRules` = "BR-004" (2026-01-01 is inside the range, 490000 + 20000 = 510000).

### TC-API-061 Row dated next January 1 not counted
- Cites: BR-004, AC-010. Kind boundary. Layer IT. Source: BRD BR-004 (calendar year), ASSUMPTION-001, ASSUMPTION-API-09.
- Steps:
  1. Set the fixed clock to 2026-12-31. Seed an Approved row for "test-admin", amount 490000, `submittedOn` 2027-01-01.
  2. POST `/api/v1/grant-submissions` `{"amount":20000,"organization":"Red Cross","purpose":"disaster relief"}` with token.
- Expected: HTTP 201; `outcome` = "Approved" (2027-01-01 is outside [2026-01-01, 2027-01-01)); `failedRules` = "".

### TC-API-062 POST exactly 25000 => Approved
- Cites: BR-001, FR-004, AC-007. Kind boundary. Layer IT. Source: BRD BR-001, AC-007.
- Steps:
  1. Start with an empty submissions table.
  2. POST `/api/v1/grant-submissions` `{"amount":25000,"organization":"Red Cross","purpose":"disaster relief"}` with token.
- Expected: HTTP 201; `outcome` = "Approved"; `riskLevel` = "Low"; `failedRules` = "".

### TC-API-063 POST 25001 => Rejected, BR-001
- Cites: BR-001, FR-005, AC-007. Kind boundary. Layer IT. Source: BRD BR-001, AC-007; OAS `rejectedBr001` example.
- Steps:
  1. Start with an empty submissions table.
  2. POST `/api/v1/grant-submissions` `{"amount":25001,"organization":"Red Cross","purpose":"disaster relief"}` with token.
- Expected: HTTP 201; `outcome` = "Rejected"; `failedRules` = "BR-001"; `failedRuleDetails` = "Grant amount must be less than or equal to 25000".

### TC-API-064 Approved grant with AI unavailable => Low
- Cites: BR-010, FR-006, AC-014. Kind negative. Layer IT. Source: BRD BR-010, AC-014; OAS `riskLevel` description. ASSUMPTION-API-02 (DQ-API-02).
- Steps:
  1. Replace `AiGateway` with a fake that throws `AiGatewayException` on every call.
  2. POST `/api/v1/grant-submissions` `{"amount":15000,"organization":"Red Cross","purpose":"disaster relief"}` with token; load the stored row.
- Expected: HTTP 201; `outcome` = "Approved"; `riskLevel` = "Low"; stored `risk_level` = "Low".

### TC-API-065 Same input twice => identical outcome
- Cites: NFR-001, BR-006, AC-009. Kind positive. Layer IT. Source: BRD NFR-001, AC-009.
- Steps:
  1. POST `/api/v1/grant-submissions` `{"amount":30000,"organization":"Unknown Charity","purpose":"disaster relief"}` with token.
  2. POST the identical body again; compare the two response bodies ignoring `id`.
- Expected: both HTTP 201 with the same `outcome` ("Rejected"), `rulesApplied` ("BR-001,BR-002,BR-003,BR-004"), `failedRules` ("BR-001,BR-002") and `failedRuleDetails`.

### TC-API-066 Different AI risk answers do not change the outcome
- Cites: BR-006, NFR-001, AC-009. Kind negative. Layer IT. Source: BRD BR-006, AC-009; OAS `createGrantSubmission` description.
- Steps:
  1. Replace `AiGateway` with `ScriptedAiGateway` answering `assessRisk` Low on the first call and High on the second.
  2. POST `/api/v1/grant-submissions` `{"amount":30000,"organization":"Red Cross","purpose":"disaster relief"}` twice with token.
- Expected: both HTTP 201 with `outcome` = "Rejected" and `failedRules` = "BR-001"; the assertion covers only `outcome` and `failedRules`, not `riskLevel`.

### TC-API-067 Annual limit defaults to 500000
- Cites: NFR-002, BR-004, AC-010. Kind boundary. Layer api. Source: BRD NFR-002, BR-004.
- Steps:
  1. Load `RulesProperties` bound from `application.yml` with no test override and read `getAnnualDonorLimit()`.
  2. Evaluate `AnnualDonorLimitRule` with a stubbed repository returning 475000 and `amount` 25000, then `amount` 25001.
- Expected: `getAnnualDonorLimit()` compares equal to 500000; first evaluation `passed` = true; second `passed` = false with `detail` = "Annual donor limit of 500000 would be exceeded".

### TC-API-068 Failed login never echoes the password
- Cites: NFR-004, AC-011. Kind gate. Layer IT. Source: BRD NFR-004; OAS info.description ("Errors never carry ... credentials"). ASSUMPTION-API-07.
- Steps:
  1. Attach a log appender to the root logger; POST `/api/v1/auth/login` `{"username":"test-admin","password":"wrong-fixture-value"}`.
  2. Search the response body and every captured log line for "wrong-fixture-value".
- Expected: HTTP 401, `code` = "UNAUTHORIZED", `message` = "Invalid credentials"; the literal "wrong-fixture-value" appears in neither the body nor any log line; the body has no `token`.

### TC-API-069 No credential configured => context does not start
- Cites: NFR-004. Kind gate. Layer IT. Source: BRD NFR-004, DQ-006; `application.yml` placeholders without default.
- Steps:
  1. Start the application context with `GRANT_AUTH_USERNAME` and `GRANT_AUTH_PASSWORD` unset and no `grantcompliance.auth.*` property.
  2. Catch the startup exception and read its message.
- Expected: startup fails; the message names the unresolved placeholder `GRANT_AUTH_USERNAME`; no login endpoint ever answers 200 in this state.

### TC-API-070 Client-sent outcome and risk are ignored
- Cites: BR-005, BR-006, FR-002, AC-009. Kind negative. Layer IT. Source: BRD BR-005, BR-006; OAS `GrantSubmissionRequest` (every property except amount, organization, purpose is readOnly and ignored).
- Steps:
  1. POST `/api/v1/grant-submissions` with token and body `{"amount":30000,"organization":"Red Cross","purpose":"disaster relief","outcome":"Approved","riskLevel":"Low","failedRules":"","rulesApplied":"none","donorUsername":"someone-else","submittedOn":"2020-01-01"}`.
  2. Read the body and load the stored row.
- Expected: HTTP 201; `outcome` = "Rejected"; `failedRules` = "BR-001"; `rulesApplied` = "BR-001,BR-002,BR-003,BR-004"; `donorUsername` = "test-admin"; `submittedOn` = "2026-12-04"; the stored row holds the same values.

### TC-API-071 Extracted over-limit values => Rejected BR-001, same as manual
- Cites: BR-007, BR-001, AC-006. Kind negative. Layer IT. Source: BRD BR-007, AC-006; OAS `extractGrantFields`, `createGrantSubmission`.
- Steps:
  1. POST `/api/v1/grant-extractions` `{"text":"I want to donate $30,000 to Red Cross for disaster relief."}` with token.
  2. POST `/api/v1/grant-submissions` with the returned amount, organization and purpose; then POST `{"amount":30000,"organization":"Red Cross","purpose":"disaster relief"}` typed manually.
- Expected: extraction 200 with `amount` 30000, `organization` "Red Cross", `purpose` "disaster relief"; both submissions HTTP 201 with the same `outcome` ("Rejected"), `failedRules` ("BR-001"), `failedRuleDetails`, `rulesApplied` and `riskLevel`.

### TC-API-072 Extracted unapproved organization and politics purpose
- Cites: BR-007, BR-002, BR-003, AC-006. Kind negative. Layer IT. Source: BRD BR-007, AC-006. ASSUMPTION-S1-04, ASSUMPTION-S1-05.
- Steps:
  1. POST `/api/v1/grant-extractions` `{"text":"I want to donate $15,000 to Unknown Charity for politics rally."}` with token.
  2. POST `/api/v1/grant-submissions` with the returned three values.
- Expected: extraction 200 with `organization` "Unknown Charity" and `purpose` "politics rally"; submission HTTP 201, `outcome` = "Rejected", `failedRules` = "BR-002,BR-003", `riskLevel` = "High".

### TC-API-073 Extraction response carries only the three fields
- Cites: BR-008, FR-010, AC-006. Kind gate. Layer IT. Source: BRD BR-008; OAS `ExtractionResponse`.
- Steps:
  1. POST `/api/v1/grant-extractions` `{"text":"I want to donate $15,000 to Red Cross for disaster relief."}` with token.
  2. Read the set of property names in the JSON body.
- Expected: HTTP 200; property names are exactly `amount`, `organization`, `purpose`; no `id`, `outcome`, `riskLevel`, `rulesApplied` or `failedRules`.

### TC-API-074 Extraction with AI unavailable saves nothing
- Cites: BR-008, FR-010, AC-006. Kind negative. Layer IT. Source: BRD BR-008; OAS `extractGrantFields` 503. ASSUMPTION-API-02.
- Steps:
  1. Replace `AiGateway` with a fake throwing `AiGatewayException` on `extractGrantFields`; count rows (N).
  2. POST `/api/v1/grant-extractions` with the example sentence and token; count rows again.
- Expected: HTTP 503, `code` = "AI_UNAVAILABLE", `message` = "AI service unavailable"; row count still N.

### TC-API-075 Blank extraction text => 400
- Cites: FR-010, AC-005. Kind negative. Layer IT. Source: OAS `ExtractionRequest` (`text` minLength 1), `extractGrantFields` 400. ASSUMPTION-API-08.
- Steps:
  1. POST `/api/v1/grant-extractions` `{"text":""}` with token.
  2. POST `{"text":"   "}`, then POST `{}`; read each body.
- Expected: all three HTTP 400, `code` = "VALIDATION_ERROR", `message` = "Invalid fields: text"; no AI call and no row saved.

### TC-API-076 NL-entered submission appears in history
- Cites: FR-008, FR-009, BR-009, AC-008. Kind positive. Layer IT. Source: BRD AC-008 ("however entered"), BR-009.
- Steps:
  1. POST `/api/v1/grant-extractions` with the example sentence, then POST `/api/v1/grant-submissions` with the returned values.
  2. GET `/api/v1/grant-submissions` with token.
- Expected: history contains one entry with `amount` 15000, `organization` "Red Cross", `purpose` "disaster relief", `outcome` "Approved", `riskLevel` "Low", `rulesApplied` "BR-001,BR-002,BR-003,BR-004", `failedRules` "".

### TC-API-077 Sentence with amount only
- Cites: FR-010, AC-005. Kind boundary. Layer IT. Source: BRD FR-010; OAS `ExtractionResponse` (parts that cannot be extracted are null). DQ-010 open.
- Steps:
  1. POST `/api/v1/grant-extractions` `{"text":"I want to donate $15,000."}` with token.
  2. Read the JSON body.
- Expected: HTTP 200; `amount` = 15000, `organization` = null, `purpose` = null; no error code.

### TC-API-078 Sentence with no extractable part
- Cites: FR-010, AC-005. Kind boundary. Layer IT. Source: BRD FR-010; OAS `ExtractionResponse`. DQ-010 open.
- Steps:
  1. POST `/api/v1/grant-extractions` `{"text":"hello"}` with token.
  2. Read the JSON body.
- Expected: HTTP 200; `amount`, `organization` and `purpose` are all null; no row saved.

### TC-API-079 Stored submission cannot be changed or deleted
- Cites: BR-009, FR-008, AC-008. Kind gate. Layer IT. Source: BRD BR-009; OAS paths (grant-submissions offers GET and POST only), `GrantSubmissionResponse` ("Immutable once stored").
- Steps:
  1. POST a 30000 / "Red Cross" / "disaster relief" submission; capture `id`.
  2. Send `PUT /api/v1/grant-submissions/{id}` with `{"outcome":"Approved"}` and `DELETE /api/v1/grant-submissions/{id}` with token; then GET `/api/v1/grant-submissions`.
- Expected: neither PUT nor DELETE returns a 2xx status; the history entry for `id` still has `outcome` "Rejected", `amount` 30000 and `failedRules` "BR-001". The exact status is not asserted because the OAS does not define it (see audit finding F-03).

### TC-API-080 Explain with AI unavailable (IT) leaves the submission Rejected
- Cites: FR-007, BR-006, AC-004, AC-009. Kind negative. Layer IT. Source: BRD FR-007, BR-006; OAS `explainRejection` 503. ASSUMPTION-API-02.
- Steps:
  1. POST a 30000 / "Red Cross" / "disaster relief" submission; capture `id`; replace `AiGateway` with a fake throwing on `explainRejection`.
  2. POST `/api/v1/grant-submissions/{id}/explanation` with token; then GET `/api/v1/grant-submissions`.
- Expected: explanation HTTP 503, `code` = "AI_UNAVAILABLE", `message` = "AI service unavailable"; the history entry for `id` still has `outcome` "Rejected" and `failedRules` "BR-001".

---

# Expand case bodies: UI additions (TC-UI-035..060)

Common: paths relative to `modules/ui/`. `IT` cases render `PortalApp` with `fetch` stubbed (fake fixture values, as `tests/unit/fixtures.ts`), no live stack. `integration` cases are Playwright journeys against the running stack, with `E2E_USER` and `E2E_PASSWORD` read from the shell (no value recorded anywhere). OAS = `contracts/openapi/grant-compliance-v1.yaml`. Copy other than BRD terms is a bracketed placeholder (DQ-UI-01).

**TC-UI-035..055 describe UI that does not exist.** `explainRejection`, `listGrantSubmissions` and `extractGrantFields` exist in the client only as contract wiring; there is no Explain Rejection button, no audit history view and no natural-language input in `modules/ui` (SP-10 and SP-11 are not implemented). These cases are designs from the BRD and OAS. Their step wording names controls by BRD term or placeholder, and the implementing agent must bind them to real selectors when SP-10 and SP-11 are built. TC-UI-056..060 target the SP-09 UI that exists, and their scripts are not written yet.

### TC-UI-035 Rejected result offers the Explain Rejection button
- Cites: FR-007, AC-004. Priority P0. Kind positive. Layer IT. Source: BRD FR-007, J-02. UI status: NOT IMPLEMENTED (SP-10).
- Steps:
  1. Render PortalApp, stub `POST /api/v1/auth/login` 200, log in, stub `POST /api/v1/grant-submissions` 201 with `outcome` "Rejected", `failedRules` "BR-001".
  2. Fill the grant form with 30000 / Red Cross / disaster relief and click the submit button.
- Expected: the result view shows outcome "Rejected" and a button named "Explain Rejection" is present and enabled.

### TC-UI-036 Approved result offers no Explain Rejection button
- Cites: FR-007, AC-004. P0. Kind gate. Layer IT. Source: BRD FR-007 ("on a rejected submission"); OAS `explainRejection` 409 NOT_REJECTED. UI status: NOT IMPLEMENTED (SP-10). DQ-009.
- Steps:
  1. Render PortalApp, log in with a stubbed 200, stub `POST /api/v1/grant-submissions` 201 with `outcome` "Approved", `riskLevel` "Low", empty `failedRules`.
  2. Fill 15000 / Red Cross / disaster relief and click the submit button.
- Expected: the result view shows outcome "Approved"; no "Explain Rejection" button is rendered; no request to a URL ending `/explanation` was made.

### TC-UI-037 Click shows an explanation naming every failed rule id
- Cites: FR-007, AC-004. P0. Kind positive. Layer IT. Source: BRD FR-007, AC-004; OAS `explainRejection` 200 (`submissionId`, `explanation`). UI status: NOT IMPLEMENTED (SP-10). ASSUMPTION-API-04.
- Steps:
  1. Render a Rejected result with `id` "s-1", `failedRules` "BR-001,BR-002"; stub `POST /api/v1/grant-submissions/s-1/explanation` 200 with an `explanation` containing "BR-001" and "BR-002".
  2. Assert no explanation text and no explanation request exist yet; click the "Explain Rejection" button.
- Expected: before the click, zero `/explanation` requests; after the click exactly one `POST /api/v1/grant-submissions/s-1/explanation` with `Authorization: Bearer <token>` and no body; the explanation text is displayed and contains "BR-001" and "BR-002".

### TC-UI-038 Explanation 503 leaves outcome and failed rules unchanged
- Cites: FR-007, BR-006, AC-004, AC-009. P0. Kind negative. Layer IT. Source: OAS `explainRejection` 503 AI_UNAVAILABLE; BRD BR-006. UI status: NOT IMPLEMENTED (SP-10). ASSUMPTION-API-02.
- Steps:
  1. Render a Rejected result for `id` "s-1" with failed rule "BR-001"; stub the explanation request 503 `{"code":"AI_UNAVAILABLE","message":"AI service unavailable"}`.
  2. Click the "Explain Rejection" button.
- Expected: no explanation text is displayed; outcome still reads "Rejected" and the failed rules list still contains "BR-001"; the user is not returned to login. The message copy is `[Label: explanation unavailable]` (placeholder, DQ-TC-02).

### TC-UI-039 Explanation 401 returns to login
- Cites: FR-001, FR-007, AC-011. P0. Kind negative. Layer IT. Source: OAS `explainRejection` 401; BRD FR-001. UI status: NOT IMPLEMENTED (SP-10). ASSUMPTION-UI-03.
- Steps:
  1. Render a Rejected result for `id` "s-1"; stub the explanation request 401 `{"code":"UNAUTHORIZED","message":"Authentication required"}`.
  2. Click the "Explain Rejection" button.
- Expected: the login screen is shown (h1 `copy.loginTitle`); the result view is gone.

### TC-UI-040 Journey J-02: Rejected, then Explain Rejection
- Cites: FR-007, FR-004, FR-005, FR-006, AC-003, AC-004. P0. Kind positive. Layer integration. Source: BRD J-02, Demo steps 3-4, DAC 3-4. UI status: NOT IMPLEMENTED (SP-10).
- Steps:
  1. Open `/`, log in with `E2E_USER` / `E2E_PASSWORD`, submit 30000 / "Unknown Charity" / disaster relief.
  2. Check outcome, risk level and failed rules, then click the "Explain Rejection" button.
- Expected: outcome "Rejected", risk "High", failed rules contain "BR-001" and "BR-002"; after the click an explanation is displayed that contains "BR-001" and "BR-002".

### TC-UI-041 History view lists each submission with outcome, risk, failed rules
- Cites: FR-009, AC-008. P0. Kind positive. Layer IT. Source: BRD FR-009, J-04; OAS `listGrantSubmissions` 200. UI status: NOT IMPLEMENTED (SP-10). DQ-011.
- Steps:
  1. Stub `GET /api/v1/grant-submissions` 200 with two records: A (15000, Approved, Low, `failedRules` "") and B (30000, Rejected, High, `failedRules` "BR-001", detail "Grant amount must be less than or equal to 25000").
  2. Log in and open the audit history view.
- Expected: two rows; row A shows "Approved", "Low" and no failed rules; row B shows "Rejected", "High" and "BR-001"; the request carries `Authorization: Bearer <token>`.

### TC-UI-042 History row with null risk leaves the risk slot empty
- Cites: FR-009, FR-006, AC-008, AC-012. P1. Kind boundary. Layer IT. Source: OAS `GrantSubmissionResponse.riskLevel` nullable. UI status: NOT IMPLEMENTED (SP-10). DQ-API-02.
- Steps:
  1. Stub `GET /api/v1/grant-submissions` 200 with one Rejected record whose `riskLevel` is null.
  2. Log in and open the audit history view.
- Expected: the row shows outcome "Rejected"; its risk slot is empty; no text "Low" or "High" appears in that row.

### TC-UI-043 History 401 returns to login
- Cites: FR-001, FR-009, AC-011. P0. Kind negative. Layer IT. Source: OAS `listGrantSubmissions` 401. UI status: NOT IMPLEMENTED (SP-10). ASSUMPTION-UI-03.
- Steps:
  1. Log in; stub `GET /api/v1/grant-submissions` 401 `{"code":"UNAUTHORIZED","message":"Authentication required"}`.
  2. Open the audit history view.
- Expected: the login screen is shown (h1 `copy.loginTitle`); no history rows are rendered.

### TC-UI-044 Journey J-04: valid and invalid submission appear in history
- Cites: FR-009, FR-008, BR-009, AC-008. P0. Kind positive. Layer integration. Source: BRD J-04, AC-008. UI status: NOT IMPLEMENTED (SP-10). DQ-011.
- Steps:
  1. Open `/`, log in, submit 15000 / Red Cross / disaster relief, then submit 30000 / Red Cross / disaster relief.
  2. Open the audit history view.
- Expected: the view contains a row for 15000 with "Approved" and "Low" and a row for 30000 with "Rejected", "High" and "BR-001".

### TC-UI-045 Journey: NL-entered submission appears in history
- Cites: FR-009, FR-010, BR-009, AC-008. P0. Kind positive. Layer integration. Source: BRD AC-008 ("however entered"). UI status: NOT IMPLEMENTED (SP-10 and SP-11).
- Steps:
  1. Open `/`, log in, type "I want to donate $15,000 to Red Cross for disaster relief." in the natural-language input, then submit the auto-populated form.
  2. Open the audit history view.
- Expected: a row exists with amount 15000, organization "Red Cross", outcome "Approved" and risk "Low".

### TC-UI-046 History risk column shows only Low, High or empty
- Cites: FR-006, FR-009, AC-012. P0. Kind gate. Layer integration. Source: BRD FR-006, AC-012; OAS `riskLevel` enum. UI status: NOT IMPLEMENTED (SP-10). Closes GAP-UI-04.
- Steps:
  1. Open `/`, log in, submit 15000 / Red Cross / disaster relief and 30000 / Red Cross / disaster relief.
  2. Open the audit history view and read the risk text of every row.
- Expected: every risk text is exactly "Low" or "High", or the slot is empty; no other value is displayed.

### TC-UI-047 NL example sentence auto-populates the form
- Cites: FR-010, AC-005. P1. Kind positive. Layer IT. Source: BRD FR-010, AC-005; OAS `extractGrantFields` 200. UI status: NOT IMPLEMENTED (SP-11).
- Steps:
  1. Log in; stub `POST /api/v1/grant-extractions` 200 `{"amount":15000,"organization":"Red Cross","purpose":"disaster relief"}`.
  2. Type "I want to donate $15,000 to Red Cross for disaster relief." in the natural-language input and click its extract button.
- Expected: one `POST /api/v1/grant-extractions` with `Authorization: Bearer <token>` and body `{"text":"I want to donate $15,000 to Red Cross for disaster relief."}`; the form fields hold 15000, "Red Cross" and "disaster relief".

### TC-UI-048 No submission request until the donor submits
- Cites: FR-011, BR-008, AC-006. P1. Kind gate. Layer IT. Source: BRD FR-011, BR-008, AC-006. UI status: NOT IMPLEMENTED (SP-11).
- Steps:
  1. Perform the extraction of TC-UI-047 with `fetch` recording every call.
  2. Wait for the form to be populated and do not click the submit button.
- Expected: the recorded calls contain the login and extraction calls only; zero calls to `/api/v1/grant-submissions`; no `result-view` is shown.

### TC-UI-049 Submitting the populated form equals a manual submission
- Cites: FR-011, BR-007, AC-006. P1. Kind positive. Layer IT. Source: BRD FR-011, BR-007, AC-006. UI status: NOT IMPLEMENTED (SP-11).
- Steps:
  1. Perform the extraction of TC-UI-047; stub `POST /api/v1/grant-submissions` 201 Approved/Low; click the submit button.
  2. Reload the form, type the same three values by hand, click the submit button, and compare the two requests.
- Expected: both requests are `POST /api/v1/grant-submissions` with `Authorization: Bearer <token>` and body `{"amount":15000,"organization":"Red Cross","purpose":"disaster relief"}`; both results show "Approved" and "Low".

### TC-UI-050 Journey J-03: NL example, review, submit => Approved, Low
- Cites: FR-010, FR-011, BR-007, AC-005, AC-006. P1. Kind positive. Layer integration. Source: BRD J-03, Demo step 5, DAC 5. UI status: NOT IMPLEMENTED (SP-11).
- Steps:
  1. Open `/`, log in, type "I want to donate $15,000 to Red Cross for disaster relief." and trigger the extraction.
  2. Read the form fields, then click the submit button.
- Expected: before the submit click the form holds 15000, "Red Cross", "disaster relief" and no result is shown; after the click outcome "Approved", risk "Low", no failed rules.

### TC-UI-051 Journey: NL over-limit sentence => Rejected, High, BR-001
- Cites: BR-007, BR-001, FR-011, AC-006. P1. Kind negative. Layer integration. Source: BRD BR-007, AC-006. UI status: NOT IMPLEMENTED (SP-11).
- Steps:
  1. Open `/`, log in, type "I want to donate $30,000 to Red Cross for disaster relief." and trigger the extraction.
  2. Click the submit button.
- Expected: the form held 30000 before the submit click; the result shows outcome "Rejected", risk "High", failed rules containing "BR-001" (the same result as TC-UI-029 for a typed form).

### TC-UI-052 Journey: NL unapproved organization and politics purpose
- Cites: BR-007, BR-002, BR-003, AC-006. P1. Kind negative. Layer integration. Source: BRD BR-007, AC-006. UI status: NOT IMPLEMENTED (SP-11). ASSUMPTION-S1-04, ASSUMPTION-S1-05.
- Steps:
  1. Open `/`, log in, type "I want to donate $15,000 to Unknown Charity for politics rally." and trigger the extraction.
  2. Click the submit button.
- Expected: the form held "Unknown Charity" and "politics rally"; the result shows outcome "Rejected", risk "High", and failed rules containing "BR-002" and "BR-003".

### TC-UI-053 NL sentence without amount: amount empty, nothing submitted
- Cites: FR-010, BR-008, AC-005, AC-006. P1. Kind boundary. Layer IT. Source: OAS `ExtractionResponse` (null parts, no error). UI status: NOT IMPLEMENTED (SP-11). DQ-010 open: only what the API returns is asserted.
- Steps:
  1. Log in; stub `POST /api/v1/grant-extractions` 200 `{"amount":null,"organization":"Red Cross","purpose":"disaster relief"}`.
  2. Type "I want to donate to Red Cross for disaster relief." in the natural-language input and click its extract button.
- Expected: the amount field is empty; organization holds "Red Cross" and purpose "disaster relief"; no `field-error` alert is shown; zero calls to `/api/v1/grant-submissions`.

### TC-UI-054 Extraction 503: form unchanged, nothing submitted
- Cites: FR-010, BR-008, AC-006. P1. Kind negative. Layer IT. Source: OAS `extractGrantFields` 503 AI_UNAVAILABLE. UI status: NOT IMPLEMENTED (SP-11). ASSUMPTION-API-02.
- Steps:
  1. Log in; stub the extraction request 503 `{"code":"AI_UNAVAILABLE","message":"AI service unavailable"}`.
  2. Type the example sentence and click the extract button; then type 15000 / Red Cross / disaster relief by hand.
- Expected: the form fields were empty after the 503 response and the user stayed logged in; zero calls to `/api/v1/grant-submissions` before the donor clicks the submit button; the manual form remains usable. The message copy is `[Label: extraction unavailable]` (placeholder, DQ-TC-02).

### TC-UI-055 Extraction 401 returns to login
- Cites: FR-001, FR-010, AC-011. P1. Kind negative. Layer IT. Source: OAS `extractGrantFields` 401. UI status: NOT IMPLEMENTED (SP-11). ASSUMPTION-UI-03.
- Steps:
  1. Log in; stub the extraction request 401 `{"code":"UNAUTHORIZED","message":"Authentication required"}`.
  2. Type the example sentence and click the extract button.
- Expected: the login screen is shown (h1 `copy.loginTitle`).

### TC-UI-056 Three different failed rules render as three items with exact details
- Cites: FR-005, BR-002, BR-003, BR-004, AC-003, AC-010, AC-013. P0. Kind positive. Layer IT. Source: BRD FR-005; OAS `failedRuleDetails` ("; " joined, same order); detail texts from the Validation Engine. UI status: SP-09 UI exists, script not written. Closes GAP-UI-02.
- Steps:
  1. Render ResultView with `outcome` "Rejected", `riskLevel` "High", `failedRules` "BR-002,BR-003,BR-004" and `failedRuleDetails` "Only approved organizations may receive grants; Grants may not fund political activities; Annual donor limit of 500000 would be exceeded".
  2. Read the list items inside `failed-rules`.
- Expected: exactly 3 items; item 1 contains "BR-002" and "Only approved organizations may receive grants"; item 2 contains "BR-003" and "Grants may not fund political activities"; item 3 contains "BR-004" and "Annual donor limit of 500000 would be exceeded".

### TC-UI-057 Journey: unapproved organization => Rejected, High, BR-002
- Cites: BR-002, FR-004, FR-005, AC-003. P0. Kind negative. Layer integration. Source: BRD AC-003 ("or an unapproved organization"). UI status: SP-09 UI exists, script not written. ASSUMPTION-S1-04. Closes GAP-UI-02.
- Steps:
  1. Open `/`, log in with `E2E_USER` / `E2E_PASSWORD`.
  2. Submit 15000 / "Unknown Charity" / disaster relief and click the submit button.
- Expected: outcome "Rejected", risk "High", failed rules contain "BR-002" and not "BR-001".

### TC-UI-058 Journey: purpose with Politics => Rejected, High, BR-003
- Cites: BR-003, FR-005, AC-013. P0. Kind negative. Layer integration. Source: BRD BR-003, AC-013. UI status: SP-09 UI exists, script not written. ASSUMPTION-S1-05. Closes GAP-UI-02.
- Steps:
  1. Open `/`, log in with `E2E_USER` / `E2E_PASSWORD`.
  2. Submit 15000 / Red Cross / "Politics fundraising event" and click the submit button.
- Expected: outcome "Rejected", risk "High", failed rules contain "BR-003" and not "BR-001".

### TC-UI-059 Journey: 21st submission pushes the approved total over 500000
- Cites: BR-004, FR-005, AC-010. P0. Kind negative. Layer integration. Source: BRD BR-004, AC-010 (exactly 500000 passes, 500001 fails, Approved only). UI status: SP-09 UI exists, script not written. ASSUMPTION-001. Closes GAP-UI-02.
- Steps:
  1. Precondition: a fresh database with no submissions for the E2E donor in the current UTC calendar year. Open `/`, log in, and submit 25000 / Red Cross / disaster relief 20 times.
  2. Submit 1 / Red Cross / disaster relief once more.
- Expected: all 20 results show "Approved" (total exactly 500000); the 21st result shows "Rejected" with failed rules containing "BR-004" and not "BR-001".

### TC-UI-060 HTTP 500 or network failure shows the error slot, no result
- Cites: FR-002. P1. Kind negative. Layer IT. Source: `modules/ui/README.md` wiring row 2 ("400/other: field error slot"). UI status: SP-09 UI exists, script not written. ASSUMPTION-UI-05. Closes GAP-UI-07.
- Steps:
  1. Render PortalApp, log in with a stubbed 200; stub `POST /api/v1/grant-submissions` to answer 500 with body `<html>`.
  2. Fill 15000 / Red Cross / disaster relief, click the submit button; then stub `fetch` to reject with a TypeError and click the submit button again.
- Expected: both times an alert with `copy.fieldError` is shown, no `result-view` is rendered, the form fields still hold 15000, "Red Cross" and "disaster relief", and the login screen is not shown.

---

# Expand case bodies: NFR gates (TC-NFR-001..002)

### TC-NFR-001 Controllers reach rules, AI and database only through services
- Cites: NFR-003. Kind gate. Layer api. Source: BRD NFR-003 (Frontend -> Spring Boot Backend -> Validation Engine -> AI Services -> Database). Structural evidence only, not a runtime behavior.
- Steps:
  1. Load every class in `com.grantcompliance.portal.controller` by reflection and collect field, constructor and method parameter and return types.
  2. Compare the package names of those types.
- Expected: no type from `com.grantcompliance.portal.validation`, `com.grantcompliance.portal.ai`, `com.grantcompliance.portal.repository` or `com.grantcompliance.portal.entity`; allowed packages are `dto`, `exception`, `service` and JDK/Spring types; the assertion names the offending class otherwise.

### TC-NFR-002 UI network calls go to /api/v1 through one client module
- Cites: NFR-003. Kind gate. Layer api. Source: BRD NFR-003 (Frontend -> Backend). Structural evidence only.
- Steps:
  1. Scan all `.ts` and `.tsx` files under `modules/ui/app`, `modules/ui/components` and `modules/ui/lib` (excluding tests) for `fetch(` and `XMLHttpRequest`.
  2. Read the URL expression of every match.
- Expected: every network call is in `lib/api/client.ts`; every URL is a path under `/api/v1`; no absolute `http://` or `https://` URL and no reference to a database, AI provider or GuideStar host appears in the UI source.

---

# Expand case bodies: blocked documentation cases (TC-BLK-001..013)

Common: `Automated` = NONE (Blocked); `execution_layer` = blocked. There are no executable steps. Each case records the owner, the open question, what has been assumed and what must not be claimed. A passing result on a neighbouring designed case does not close these.

### TC-BLK-001 BR-003 keyword match type and field undecided
- Cites: BR-003, AC-013. Owner: Compliance Officer. Question: DQ-019 (which field, case rule, whole word or substring); risk R-003.
- Documentation: current behavior is case-insensitive substring on `purpose` (ASSUMPTION-S1-05), exercised by TC-API-005, TC-API-006, TC-API-057. The BRD says only a keyword search for "Politics".
- Must not claim: that "political advocacy" wording variants are rejected, that whole-word matching is implemented, or that the substring behavior is the approved rule. Cases 005/006 assert the assumption, not a decision.

### TC-BLK-002 AI risk details undecided
- Cites: FR-006, BR-010, AC-012, AC-014. Owner: AI Product Owner / Compliance Officer. Question: DQ-020 (keywords other than POLITICS, fields feeding the AI, can a Rejected grant be Low, risk never changes the outcome).
- Documentation: Approved is always Low (BR-010, explicit). For Rejected the Java returns High when any rule failed or a political keyword is present (ASSUMPTION-API-05/06).
- Must not claim: that a Rejected grant can or cannot be Low, that any AI-derived reasoning was tested, or that risk keywords match the BR-003 list. No case may assert a Rejected + Low expected value.

### TC-BLK-003 Amount sign, zero and size limits undecided
- Cites: FR-002, BR-001, BR-004, AC-002. Owner: Architect / Compliance Officer. Question: DQ-API-04 (amount zero or negative, maximum text length, maximum digits). Covers GAP-UI-05 and the implement-api reviewer findings.
- Documentation: the BRD and OAS state no rule. The implementation review reported that a zero or negative amount passes BR-001 and reduces the annual total (BR-004), and that oversized input yields a 500 INTERNAL_ERROR. See audit findings F-01 and F-02.
- Must not claim: that 0, negative or very large amounts are valid or invalid, or what error code they should return. No expected value is defined.

### TC-BLK-004 AI-unavailable behavior is an assumption
- Cites: FR-006, FR-007, FR-010, AC-004, AC-005. Owner: AI Product Owner. Question: DQ-API-02, plan gap G-11.
- Documentation: ASSUMPTION-API-02 (Rejected stored with riskLevel null, Approved Low, explanation and extraction answer 503 AI_UNAVAILABLE) is exercised by TC-API-023, 028, 047, 050, 064, 074, 080 and UI TC-UI-019, 038, 054.
- Must not claim: that this behavior is a confirmed business rule. Timeout budget (DQ-API-07) is undefined; no timeout case exists.

### TC-BLK-005 Currency undecided
- Cites: BR-001, BR-004, AC-007, AC-010. Owner: Compliance Officer. Question: DQ-014 (USD only?).
- Documentation: "$" appears in the BRD examples only; all amounts are plain numbers.
- Must not claim: USD-only behavior, currency validation, or conversion. No currency field exists in the contract.

### TC-BLK-006 Natural language submission sprint scope
- Cites: FR-010, FR-011, AC-005, AC-006. Owner: AI Product Owner. Question: DQ-016 (in this sprint's scope?); plan ASSUMPTION-S1-03 plans it in as P1.
- Documentation: FR-010 and FR-011 are P1; cases TC-API-029..031, 047, 071..078 and TC-UI-047..055 are designed on that plan assumption.
- Must not claim: that these cases are mandatory for the sprint demo if DQ-016 is answered "out of scope"; they can be dropped without affecting P0.

### TC-BLK-007 GuideStar mock key and seed data undecided
- Cites: BR-002, AC-002, AC-003. Owner: Architect / Compliance Officer. Question: DQ-017 (matching key name or EIN, is "Red Cross" in the mock data); plan G-07.
- Documentation: exact name match against the seed ["Red Cross"] (ASSUMPTION-S1-04, ASSUMPTION-API-10), exercised by TC-API-003, 004, 045, 056.
- Must not claim: EIN matching, real GuideStar behavior, case-insensitive or trimmed matching. TC-API-045 asserts exactness only as the current implementation.

### TC-BLK-008 History visibility, retention and read-only scope undecided
- Cites: FR-009, BR-009, AC-008. Owner: Donor Operations Manager / Compliance Officer. Question: DQ-011 (own or all submissions, retention, read-only), DQ-API-09.
- Documentation: the API returns every submission to any logged-in caller; no pagination; no role. Exercised by TC-API-035, 076 and TC-UI-041.
- Must not claim: per-donor isolation, role restrictions, retention or paging behavior. TC-API-079 asserts no change or delete is accepted, which is an OAS statement, not a retention rule.

### TC-BLK-009 NL extraction edge behavior in the UI undecided
- Cites: FR-010, FR-011, AC-005, AC-006. Owner: AI Product Owner. Question: DQ-010 (missing, ambiguous or unparseable fields; are fields editable before submission; empty natural-language input).
- Documentation: the API returns null parts with no error (TC-API-031, 077, 078) and 400 for blank text (TC-API-075). The UI behavior for ambiguous text, editing the populated fields, or an empty input is not stated.
- Must not claim: that populated fields are editable or locked, how ambiguity is surfaced, or what the UI does on empty input. TC-UI-053 asserts only what the API response contains.

### TC-BLK-010 Explain Rejection availability, storage and display timing undecided
- Cites: FR-007, AC-004. Owner: AI Product Owner. Question: DQ-009 (only Rejected? stored in the audit trail? shown only on click?).
- Documentation: the API answers 409 NOT_REJECTED for Approved and does not persist the explanation (ASSUMPTION-API-04). TC-API-026 and TC-UI-036 and TC-UI-037 follow that assumption.
- Must not claim: that explanations are stored, that a second click returns the same text, or that these behaviors are confirmed.

### TC-BLK-011 Concurrent submissions against the annual limit undecided
- Cites: BR-004, AC-010. Owner: Architect. Question: DQ-TC-01 (new): must two simultaneous submissions by one donor be serialized so the approved total cannot exceed 500000? Source: implement-api reviewer finding (no per-donor lock on the check-then-save).
- Documentation: BR-004 states the limit and the counting rules only; it is silent on concurrency. The current check reads the prior total and then saves, without a lock.
- Must not claim: that the limit holds under concurrent requests, or that it must. No concurrency case or expected value is defined.

### TC-BLK-012 UI behavior for non-401 failures of Explain, extraction and history; accessibility; logout
- Cites: FR-007, FR-009, FR-010, AC-004, AC-005, AC-008. Owner: AI Product Owner / frontend-agent. Question: DQ-TC-02 (new): what the UI shows for 404 NOT_FOUND, 409 NOT_REJECTED, 400 on extraction and 500 on these operations; DQ-UI-01 (copy). Covers GAP-UI-06.
- Documentation: the OAS names these codes but no document states the UI behavior. TC-UI-038 and TC-UI-054 fix only that outcome, failed rules and the form are unchanged. Accessibility (labels, focus, live regions, contrast) and logout/session expiry appear in no FR, BR or NFR.
- Must not claim: any message text, any recovery flow, accessibility conformance, or logout behavior.

### TC-BLK-013 NFR targets not stated
- Cites: NFR-004. Owner: Business Sponsor / Architect. Question: DQ-012 (measurable targets), DQ-013 (AI provider and data constraints), DQ-011 (retention).
- Documentation: NFR-004 states that data protection, response time, availability and retention are not stated. No performance, availability, load or retention test is designed.
- Must not claim: any response-time, availability, throughput or retention result.

---

## Disposition after the expand run (2026-12-04)

| item | disposition |
|------|-------------|
| FR-012 (build order) | Delivery constraint. Structural evidence TC-API-018, TC-API-025, TC-NFR-001. No runtime case is possible and none is invented |
| NFR-003 (layered flow) | Structural. TC-API-018, TC-NFR-001, TC-NFR-002 |
| Open DQs registered by this run | DQ-TC-01 (concurrent submissions against BR-004), DQ-TC-02 (UI behavior for non-401 failures of Explain, extraction, history). Owners in TC-BLK-011, TC-BLK-012 |
| Referenced DQs not resolved | DQ-009, DQ-010, DQ-011, DQ-014, DQ-016, DQ-017, DQ-019, DQ-020, DQ-API-02, DQ-API-04, DQ-API-09, DQ-012, DQ-013. Each has a TC-BLK documentation case |
| Not designed (source silent) | Zero or negative amounts, field length limits, concurrency, accessibility, logout, performance targets, pagination, history retention. See TC-BLK-003, 011, 012, 013, 008 |
