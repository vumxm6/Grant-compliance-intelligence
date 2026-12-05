package com.grantcompliance.portal.controller;

import org.junit.jupiter.api.Test;

/** Story S1-API. One method per controller situation. */
class GrantSubmissionControllerTest {


    /** TC-API-035 positive FR-009 expected list of 2 entries carrying outcome, riskLevel and failedRules */
    @Test
    void tc_api_035_history_returns_outcome_risk_level_failed_rules() {
        // path: GET /api/v1/grant-submissions (plain controller call, in-memory repository)
        // input: two submissions: 15000 Red Cross and 30000 Red Cross, both disaster relief
        // === AGENT-OWNED TEST ===
        // TC-API-035
        java.util.List<com.grantcompliance.portal.dto.GrantSubmissionResponse> history =
                com.grantcompliance.portal.support.RegistryScenarios.postTwoThenList();
        org.assertj.core.api.Assertions.assertThat(history).hasSize(2);
        com.grantcompliance.portal.dto.GrantSubmissionResponse approved = history.stream()
                .filter(entry -> entry.getAmount().compareTo(new java.math.BigDecimal("15000")) == 0)
                .findFirst().orElseThrow();
        com.grantcompliance.portal.dto.GrantSubmissionResponse rejected = history.stream()
                .filter(entry -> entry.getAmount().compareTo(new java.math.BigDecimal("30000")) == 0)
                .findFirst().orElseThrow();
        org.assertj.core.api.Assertions.assertThat(approved.getOutcome()).isEqualTo("Approved");
        org.assertj.core.api.Assertions.assertThat(approved.getRiskLevel()).isEqualTo("Low");
        org.assertj.core.api.Assertions.assertThat(approved.getFailedRules()).isEmpty();
        org.assertj.core.api.Assertions.assertThat(rejected.getOutcome()).isEqualTo("Rejected");
        org.assertj.core.api.Assertions.assertThat(rejected.getRiskLevel()).isEqualTo("High");
        org.assertj.core.api.Assertions.assertThat(rejected.getFailedRules()).isEqualTo("BR-001");
        // === END AGENT-OWNED TEST ===
    }


    /** TC-API-038 positive FR-004 expected status 201, outcome Approved, riskLevel Low, failedRules empty */
    @Test
    void tc_api_038_post_valid_grant_returns_201_approved_low() {
        // path: POST /api/v1/grant-submissions (plain controller call, in-memory repository)
        // input: amount 15000, organization Red Cross, purpose disaster relief
        // === AGENT-OWNED TEST ===
        // TC-API-038
        org.springframework.http.ResponseEntity<com.grantcompliance.portal.dto.GrantSubmissionResponse> response =
                com.grantcompliance.portal.support.RegistryScenarios.post("15000", "Red Cross", "disaster relief");
        org.assertj.core.api.Assertions.assertThat(response.getStatusCode().value()).isEqualTo(201);
        org.assertj.core.api.Assertions.assertThat(response.getBody().getOutcome()).isEqualTo("Approved");
        org.assertj.core.api.Assertions.assertThat(response.getBody().getRiskLevel()).isEqualTo("Low");
        org.assertj.core.api.Assertions.assertThat(response.getBody().getFailedRules()).isEmpty();
        // === END AGENT-OWNED TEST ===
    }


    /** TC-API-039 negative FR-005 expected status 201, outcome Rejected, riskLevel High, failedRules contains BR-001 */
    @Test
    void tc_api_039_post_30000_returns_201_rejected_high() {
        // path: POST /api/v1/grant-submissions (plain controller call, in-memory repository)
        // input: amount 30000, organization Red Cross, purpose disaster relief
        // === AGENT-OWNED TEST ===
        // TC-API-039
        org.springframework.http.ResponseEntity<com.grantcompliance.portal.dto.GrantSubmissionResponse> response =
                com.grantcompliance.portal.support.RegistryScenarios.post("30000", "Red Cross", "disaster relief");
        org.assertj.core.api.Assertions.assertThat(response.getStatusCode().value()).isEqualTo(201);
        org.assertj.core.api.Assertions.assertThat(response.getBody().getOutcome()).isEqualTo("Rejected");
        org.assertj.core.api.Assertions.assertThat(response.getBody().getRiskLevel()).isEqualTo("High");
        org.assertj.core.api.Assertions.assertThat(response.getBody().getFailedRules()).contains("BR-001");
        // === END AGENT-OWNED TEST ===
    }

}
